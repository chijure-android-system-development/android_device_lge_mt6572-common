package com.mediatek.FMRadio;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.AudioSystem;
import android.media.AudioTrack;
import android.media.AudioFormat;
import android.media.MediaRecorder;
import android.os.Binder;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import java.util.Arrays;

/** Owns the tuner. All blocking JNI calls run on one worker thread. */
public class FmService extends Service {
    private static final String TAG = "MtkFmRadio";
    static final int MIN = 875;   // tenths of MHz
    static final int MAX = 1080;
    private static final int RATE = 44100;

    interface Listener {
        void onFmChanged();
    }

    class LocalBinder extends Binder {
        FmService get() {
            return FmService.this;
        }
    }

    private final IBinder mBinder = new LocalBinder();
    private final Handler mUi = new Handler(Looper.getMainLooper());
    private Handler mWorker;
    private AudioManager mAudio;
    private SharedPreferences mPrefs;
    private Listener mListener;

    // UI state, written on the main thread only
    private int mFreq;
    private boolean mOn;
    private boolean mBusy;
    private volatile boolean mSpeaker;
    private boolean mHeadset;
    private int[] mStations = new int[0];
    private int mError;
    private Player mPlayer;
    private String mName = "";
    private boolean mStereo;

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_HEADSET_PLUG.equals(intent.getAction())) {
                mHeadset = intent.getIntExtra("state", 0) != 0;
                if (!mHeadset) {
                    powerOff();
                }
                changed();
            } else if (mOn) {
                applyVolume();
            }
        }
    };

    private final AudioManager.OnAudioFocusChangeListener mFocus =
            new AudioManager.OnAudioFocusChangeListener() {
        @Override
        public void onAudioFocusChange(int change) {
            if (change == AudioManager.AUDIOFOCUS_LOSS) {
                powerOff();
            } else if (change == AudioManager.AUDIOFOCUS_GAIN) {
                if (mOn) {
                    route(true);
                }
            } else if (mOn) {
                route(false);
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        HandlerThread thread = new HandlerThread("fm");
        thread.start();
        mWorker = new Handler(thread.getLooper());
        mAudio = (AudioManager) getSystemService(AUDIO_SERVICE);
        mPrefs = getSharedPreferences("fm", MODE_PRIVATE);
        mFreq = mPrefs.getInt("freq", MIN);
        String saved = mPrefs.getString("stations", "");
        if (saved.length() > 0) {
            String[] parts = saved.split(",");
            mStations = new int[parts.length];
            for (int i = 0; i < parts.length; i++) {
                mStations[i] = Integer.parseInt(parts[i]);
            }
        }
        IntentFilter filter = new IntentFilter(Intent.ACTION_HEADSET_PLUG);
        filter.addAction("android.media.VOLUME_CHANGED_ACTION");
        registerReceiver(mReceiver, filter);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        powerOff();
        unregisterReceiver(mReceiver);
        mWorker.getLooper().quitSafely();
        super.onDestroy();
    }

    void setListener(Listener listener) {
        mListener = listener;
    }

    int frequency() { return mFreq; }
    boolean isOn() { return mOn; }
    boolean isBusy() { return mBusy; }
    boolean isSpeaker() { return mSpeaker; }
    boolean hasHeadset() { return mHeadset; }
    int[] stations() { return mStations; }
    int error() { return mError; }
    String stationName() { return mName; }
    boolean isStereo() { return mStereo; }

    /** Runs on the worker: RDS station name and stereo pilot, once a second. */
    private final Runnable mPoll = new Runnable() {
        private static final int RDS_PROGRAM_NAME = 0x0008;

        @Override
        public void run() {
            final int freq = mTuned;
            String name = null;
            if ((FMRadioNative.readrds() & RDS_PROGRAM_NAME) != 0) {
                byte[] ps = FMRadioNative.getPS();
                if (ps != null) {
                    name = new String(ps).replace('\0', ' ').trim();
                }
            }
            final String found = name;
            final boolean stereo = FMRadioNative.stereoMono();
            mUi.post(new Runnable() {
                @Override
                public void run() {
                    if (!mOn || mBusy || freq != mFreq) {
                        return;
                    }
                    boolean dirty = stereo != mStereo;
                    mStereo = stereo;
                    if (found != null && !found.equals(mName)) {
                        mName = found;
                        dirty = true;
                    }
                    if (dirty) {
                        changed();
                    }
                }
            });
            mWorker.postDelayed(this, 1000);
        }
    };
    private volatile int mTuned;

    private void changed() {
        if (mListener != null) {
            mListener.onFmChanged();
        }
    }

    void powerOn() {
        if (mOn || mBusy) {
            return;
        }
        if (!mHeadset) {
            mError = R.string.need_headset;
            changed();
            return;
        }
        if (mAudio.requestAudioFocus(mFocus, AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            return;
        }
        mBusy = true;
        mError = 0;
        changed();
        final float mhz = mFreq / 10f;
        mWorker.post(new Runnable() {
            @Override
            public void run() {
                boolean ok = FMRadioNative.opendev() && FMRadioNative.powerup(mhz);
                if (ok) {
                    FMRadioNative.tune(mhz);
                    FMRadioNative.setmute(false);
                    FMRadioNative.rdsset(true);
                } else {
                    Log.e(TAG, "power up failed");
                    FMRadioNative.closedev();
                }
                final boolean result = ok;
                mUi.post(new Runnable() {
                    @Override
                    public void run() {
                        mBusy = false;
                        mOn = result;
                        if (result) {
                            startPlayer();
                            route(true);
                            startForeground(1, notification());
                            mTuned = mFreq;
                            mWorker.postDelayed(mPoll, 1000);
                        } else {
                            mError = R.string.tuner_error;
                            mAudio.abandonAudioFocus(mFocus);
                        }
                        changed();
                    }
                });
            }
        });
    }

    void powerOff() {
        if (!mOn) {
            return;
        }
        mOn = false;
        route(false);
        setSpeaker(false);
        stopPlayer();
        mAudio.abandonAudioFocus(mFocus);
        FMRadioNative.stopscan();
        mWorker.removeCallbacks(mPoll);
        mName = "";
        mWorker.post(new Runnable() {
            @Override
            public void run() {
                mWorker.removeCallbacks(mPoll);
                FMRadioNative.rdsset(false);
                FMRadioNative.setmute(true);
                FMRadioNative.powerdown(0);
                FMRadioNative.closedev();
            }
        });
        stopForeground(true);
        stopSelf();
        changed();
    }

    void tune(int freq) {
        if (mBusy) {
            return;
        }
        mFreq = freq < MIN ? MAX : freq > MAX ? MIN : freq;
        mPrefs.edit().putInt("freq", mFreq).apply();
        mTuned = mFreq;
        mName = "";
        if (mOn) {
            final float mhz = mFreq / 10f;
            mWorker.post(new Runnable() {
                @Override
                public void run() {
                    FMRadioNative.tune(mhz);
                }
            });
            startForeground(1, notification());
        }
        changed();
    }

    void seek(final boolean up) {
        if (!mOn || mBusy) {
            return;
        }
        mBusy = true;
        changed();
        final int from = mFreq + (up ? 1 : -1);
        final float mhz = (from < MIN ? MAX : from > MAX ? MIN : from) / 10f;
        mWorker.post(new Runnable() {
            @Override
            public void run() {
                FMRadioNative.setmute(true);
                final int found = Math.round(FMRadioNative.seek(mhz, up) * 10);
                FMRadioNative.setmute(false);
                mUi.post(new Runnable() {
                    @Override
                    public void run() {
                        mBusy = false;
                        if (mOn && found >= MIN && found <= MAX) {
                            tune(found);
                        } else {
                            changed();
                        }
                    }
                });
            }
        });
    }

    void scan() {
        if (!mOn || mBusy) {
            return;
        }
        mBusy = true;
        changed();
        mWorker.post(new Runnable() {
            @Override
            public void run() {
                FMRadioNative.setmute(true);
                final short[] found = FMRadioNative.autoscan();
                FMRadioNative.setmute(false);
                mUi.post(new Runnable() {
                    @Override
                    public void run() {
                        mBusy = false;
                        if (found != null && found.length > 0) {
                            saveStations(found);
                        }
                        if (mOn) {
                            // the scan leaves the chip elsewhere
                            tune(mStations.length > 0 ? mStations[0] : mFreq);
                        } else {
                            changed();
                        }
                    }
                });
            }
        });
    }

    private void saveStations(short[] found) {
        StringBuilder text = new StringBuilder();
        mStations = new int[found.length];
        for (int i = 0; i < found.length; i++) {
            mStations[i] = found[i];
            text.append(i == 0 ? "" : ",").append(found[i]);
        }
        mPrefs.edit().putString("stations", text.toString()).apply();
    }

    void setSpeaker(boolean speaker) {
        mSpeaker = speaker;
        AudioSystem.setForceUse(AudioSystem.FOR_MEDIA,
                speaker ? AudioSystem.FORCE_SPEAKER : AudioSystem.FORCE_NONE);
        if (mOn) {
            route(false);
            route(true);
        }
        changed();
    }

    /**
     * One media stream stays open while the tuner is on. The audio policy only
     * moves the output while a stream is active, and on anything but headphones
     * the HAL has no hardware path from the tuner: we have to copy the audio.
     */
    private class Player extends Thread {
        volatile boolean quit;

        @Override
        public void run() {
            int out = AudioTrack.getMinBufferSize(RATE,
                    AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT);
            int in = AudioRecord.getMinBufferSize(RATE,
                    AudioFormat.CHANNEL_IN_STEREO, AudioFormat.ENCODING_PCM_16BIT);
            AudioTrack track = new AudioTrack(AudioManager.STREAM_MUSIC, RATE,
                    AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT,
                    out, AudioTrack.MODE_STREAM);
            AudioRecord record = null;
            byte[] buffer = new byte[4096];
            track.play();
            while (!quit) {
                if (mSpeaker && record == null) {
                    record = new AudioRecord(MediaRecorder.AudioSource.FM_RX, RATE,
                            AudioFormat.CHANNEL_IN_STEREO,
                            AudioFormat.ENCODING_PCM_16BIT, in * 2);
                    if (record.getState() == AudioRecord.STATE_INITIALIZED) {
                        record.startRecording();
                    } else {
                        Log.e(TAG, "cannot capture FM audio");
                    }
                } else if (!mSpeaker && record != null) {
                    record.release();
                    record = null;
                }
                int count = 0;
                if (record != null) {
                    count = record.read(buffer, 0, buffer.length);
                }
                if (count <= 0) {
                    Arrays.fill(buffer, (byte) 0);
                    count = buffer.length;
                }
                track.write(buffer, 0, count);
            }
            if (record != null) {
                record.release();
            }
            track.release();
        }
    }

    private void startPlayer() {
        mPlayer = new Player();
        mPlayer.start();
    }

    private void stopPlayer() {
        if (mPlayer != null) {
            mPlayer.quit = true;
            mPlayer = null;
        }
    }

    /** The FM to DAC path lives in the MTK audio HAL; no PCM passes through us. */
    private void route(boolean enable) {
        mAudio.setParameters("AudioSetFmDigitalEnable=" + (enable ? 1 : 0));
        if (enable) {
            applyVolume();
        }
    }

    private void applyVolume() {
        float volume = (float) mAudio.getStreamVolume(AudioManager.STREAM_MUSIC)
                / mAudio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        mAudio.setParameters("SetFmVolume=" + volume);
    }

    private Notification notification() {
        PendingIntent open = PendingIntent.getActivity(this, 0,
                new Intent(this, FmActivity.class), 0);
        return new Notification.Builder(this)
                .setSmallIcon(R.drawable.ic_fm)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(FmActivity.format(mFreq) + " MHz")
                .setContentIntent(open)
                .setOngoing(true)
                .build();
    }
}
