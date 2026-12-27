package com.mediatek.FMRadio;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.IBinder;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

public class FmActivity extends Activity implements FmService.Listener,
        DialView.Listener, View.OnClickListener, View.OnLongClickListener,
        ServiceConnection {
    private static final int PRESETS = 12;
    private static final int MENU_SCAN = 1;
    private static final int MENU_STATIONS = 2;
    private static final int[] CONTROLS = {
        R.id.power, R.id.speaker, R.id.previous, R.id.next, R.id.menu
    };

    private FmService mService;
    private TextView mTitle;
    private TextView mName;
    private TextView mFrequency;
    private TextView mStereo;
    private DialView mDial;
    private SharedPreferences mPrefs;
    private final int[] mPresets = new int[PRESETS];
    private final Button[] mSlots = new Button[PRESETS];

    static String format(int tenths) {
        return (tenths / 10) + "." + (tenths % 10);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.main);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        mTitle = (TextView) findViewById(R.id.tuned);
        mName = (TextView) findViewById(R.id.name);
        mFrequency = (TextView) findViewById(R.id.frequency);
        mStereo = (TextView) findViewById(R.id.stereo);
        mDial = (DialView) findViewById(R.id.dial);
        mDial.setListener(this);
        for (int id : CONTROLS) {
            findViewById(id).setOnClickListener(this);
        }
        findViewById(R.id.previous).setOnLongClickListener(this);
        findViewById(R.id.next).setOnLongClickListener(this);
        buildPresets();
    }

    private void buildPresets() {
        mPrefs = getSharedPreferences("presets", MODE_PRIVATE);
        LinearLayout row = (LinearLayout) findViewById(R.id.presets);
        int width = getResources().getDisplayMetrics().widthPixels / 4;
        for (int i = 0; i < PRESETS; i++) {
            mPresets[i] = mPrefs.getInt("p" + i, 0);
            Button slot = new Button(this);
            slot.setId(i);
            slot.setBackgroundResource(R.drawable.preset);
            slot.setTextColor(0xffffffff);
            slot.setTextSize(15);
            slot.setPadding(0, 0, 0, 0);
            slot.setOnClickListener(mPresetClick);
            slot.setOnLongClickListener(mPresetLongClick);
            row.addView(slot, new LinearLayout.LayoutParams(width,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            mSlots[i] = slot;
            showPreset(i);
        }
    }

    private void showPreset(int slot) {
        mSlots[slot].setText(mPresets[slot] == 0 ? "+" : format(mPresets[slot]));
    }

    private void setPreset(int slot, int tenths) {
        mPresets[slot] = tenths;
        mPrefs.edit().putInt("p" + slot, tenths).apply();
        showPreset(slot);
    }

    private final View.OnClickListener mPresetClick = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            if (mService == null) {
                return;
            }
            if (mPresets[view.getId()] == 0) {
                setPreset(view.getId(), mService.frequency());
            } else {
                mService.tune(mPresets[view.getId()]);
            }
        }
    };

    private final View.OnLongClickListener mPresetLongClick = new View.OnLongClickListener() {
        @Override
        public boolean onLongClick(View view) {
            setPreset(view.getId(), 0);
            return true;
        }
    };

    @Override
    protected void onStart() {
        super.onStart();
        // started as well as bound, so playback survives leaving the screen
        startService(new Intent(this, FmService.class));
        bindService(new Intent(this, FmService.class), this, BIND_AUTO_CREATE);
    }

    @Override
    protected void onStop() {
        if (mService != null) {
            mService.setListener(null);
            if (!mService.isOn() && !mService.isBusy()) {
                stopService(new Intent(this, FmService.class));
            }
        }
        unbindService(this);
        mService = null;
        super.onStop();
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder binder) {
        mService = ((FmService.LocalBinder) binder).get();
        mService.setListener(this);
        onFmChanged();
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        mService = null;
    }

    @Override
    public void onClick(View view) {
        if (mService == null) {
            return;
        }
        switch (view.getId()) {
            case R.id.previous: step(false); break;
            case R.id.next: step(true); break;
            case R.id.speaker: mService.setSpeaker(!mService.isSpeaker()); break;
            case R.id.menu: showMenu(view); break;
            case R.id.power:
                if (mService.isOn()) {
                    mService.powerOff();
                } else {
                    startService(new Intent(this, FmService.class));
                    mService.powerOn();
                }
                break;
        }
    }

    /** A tap looks for the next station; with the tuner off it just steps. */
    private void step(boolean up) {
        if (mService.isOn()) {
            mService.seek(up);
        } else {
            mService.tune(mService.frequency() + (up ? 1 : -1));
        }
    }

    @Override
    public boolean onLongClick(View view) {
        if (mService != null) {
            mService.tune(mService.frequency() + (view.getId() == R.id.next ? 1 : -1));
        }
        return true;
    }

    @Override
    public void onDial(int tenths, boolean done) {
        mFrequency.setText(format(tenths) + "MHz");
        if (done && mService != null) {
            mService.tune(tenths);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // the hardware menu key opens the same popup as the on-screen dots
        View dots = findViewById(R.id.menu);
        if (dots.isEnabled()) {
            showMenu(dots);
        }
        return false;
    }

    private void showMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, MENU_SCAN, 0, R.string.scan)
                .setEnabled(mService != null && mService.isOn());
        popup.getMenu().add(0, MENU_STATIONS, 1, R.string.stations)
                .setEnabled(mService != null && mService.stations().length > 0);
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (mService == null) {
                    return false;
                }
                if (item.getItemId() == MENU_SCAN) {
                    mService.scan();
                } else {
                    showStations();
                }
                return true;
            }
        });
        popup.show();
    }

    private void showStations() {
        final int[] stations = mService.stations();
        CharSequence[] names = new CharSequence[stations.length];
        for (int i = 0; i < stations.length; i++) {
            names[i] = format(stations[i]) + " MHz";
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.stations)
                .setItems(names, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (mService != null) {
                            mService.tune(stations[which]);
                        }
                    }
                })
                .show();
    }

    @Override
    public void onFmChanged() {
        boolean on = mService.isOn();
        boolean busy = mService.isBusy();
        int frequency = mService.frequency();
        mTitle.setText(format(frequency) + " FM");
        mFrequency.setText(format(frequency) + "MHz");
        mDial.setFrequency(frequency);
        mDial.setEnabled(!busy);
        if (busy) {
            mName.setText(R.string.working);
        } else if (!mService.hasHeadset()) {
            mName.setText(R.string.need_headset);
        } else if (mService.error() != 0) {
            mName.setText(mService.error());
        } else {
            mName.setText(mService.stationName());
        }
        for (int id : CONTROLS) {
            findViewById(id).setEnabled(!busy);
        }
        findViewById(R.id.speaker).setEnabled(on && !busy);
        ((IconView) findViewById(R.id.speaker)).setLit(mService.isSpeaker());
        ((IconView) findViewById(R.id.headphones)).setLit(
                mService.hasHeadset() && !mService.isSpeaker());
        findViewById(R.id.light).setSelected(on);
        mStereo.setText(!on ? "" : mService.isStereo() ? "Stereo" : "Mono");
    }
}
