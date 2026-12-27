package com.mediatek.FMTransmitter;

/** Unused. libfmjni.so also registers this class when it is loaded. */
final class FMTransmitterNative {
    static native boolean opendev();
    static native boolean closedev();
    static native boolean powerup(float mhz);
    static native boolean powerdown(int type);
    static native boolean tune(float mhz);
    static native float seek(float mhz, boolean up);
    static native short[] autoscan();
    static native boolean stopscan();
    static native int rdsset(boolean on);
    static native short readrds();
    static native byte[] getPS();
    static native byte[] getLRText();
    static native short activeAF();
    static native short activeTA();
    static native short deactiveTA();
    static native int setmute(boolean mute);
    static native int isRDSsupport();
    static native int isTXSupport();
    static native boolean powerupTX(float mhz);
    static native short[] getTXFreqList(float mhz, int direction, int count);
    static native int isRDSTXSupport();
    static native boolean setRDSTXEnabled(boolean on);
    static native boolean setRDSTX(short pi, char[] ps, short[] rds, int count);
    static native boolean tuneTX(float mhz);
}
