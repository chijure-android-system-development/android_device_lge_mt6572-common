package com.mediatek.FMRadio;

/**
 * Bindings for the stock MediaTek libfmjni.so. RegisterNatives fails unless
 * every method of its table is declared here, used or not.
 */
final class FMRadioNative {
    static {
        System.loadLibrary("fmjni");
    }

    static native boolean opendev();
    static native boolean closedev();
    static native boolean powerup(float mhz);
    static native boolean powerdown(int type);
    static native boolean tune(float mhz);
    static native float seek(float mhz, boolean up);
    static native short[] autoscan();
    static native boolean stopscan();
    static native int readRssi();
    static native int rdsset(boolean on);
    static native short readrds();
    static native short getPI();
    static native byte getPTY();
    static native byte[] getPS();
    static native byte[] getLRText();
    static native short activeAF();
    static native short[] getAFList();
    static native short activeTA();
    static native short deactiveTA();
    static native int setmute(boolean mute);
    static native int getchipid();
    static native int isRDSsupport();
    static native int isFMPoweredUp();
    static native boolean setFMViaBTController(boolean on);
    static native int switchAntenna(int antenna);
    static native boolean stereoMono();
    static native short readCapArray();
    static native short readRdsBler();
    static native boolean setStereoMono(boolean mono);
    static native int[] getHardwareVersion();
}
