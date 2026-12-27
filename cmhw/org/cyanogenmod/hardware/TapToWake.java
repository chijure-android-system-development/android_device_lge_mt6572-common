/*
 * Copyright (C) 2026 The CyanogenMod Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.cyanogenmod.hardware;

import android.os.SystemProperties;

import java.io.File;

/*
 * KnockON (double tap to wake) on the L50 Synaptics S220x touch panel.
 *
 * Besides enabling LPWG in the driver, something has to turn the driver's
 * uevent into a wake-up; knockd does both. Changing the property makes init
 * restart knockd, which applies the new state.
 */
public class TapToWake {

    private static final String CONTROL_PATH =
            "/sys/devices/virtual/input/lge_touch/lpwg_notify";
    private static final String STATE_PROP = "persist.sys.knock_on";

    public static boolean isSupported() {
        return new File(CONTROL_PATH).exists();
    }

    public static boolean isEnabled() {
        return !"0".equals(SystemProperties.get(STATE_PROP, "1"));
    }

    public static boolean setEnabled(boolean state) {
        SystemProperties.set(STATE_PROP, state ? "1" : "0");
        return true;
    }
}
