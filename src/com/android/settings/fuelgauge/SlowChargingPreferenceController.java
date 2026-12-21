/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.fuelgauge;

import android.content.Context;
import android.os.SystemProperties;

import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.core.TogglePreferenceController;

/**
 * Slow (5V only) charging, the GrapheneOS replacement of the LineageHealth charging speed.
 * The device's init applies persist.sys.slow_charge to the charger; unset means slow, as the
 * kernel starts in 5V only mode. The charging speed QS tile writes the same property.
 */
public class SlowChargingPreferenceController extends TogglePreferenceController {

    static final String PROP_SLOW_CHARGE = "persist.sys.slow_charge";

    private Preference mCurrentPreference;

    public SlowChargingPreferenceController(Context context, String key) {
        super(context, key);
    }

    static boolean isSupported(Context context) {
        return context.getResources().getBoolean(R.bool.config_show_slow_charging);
    }

    static boolean isChargingSlowly() {
        return SystemProperties.getInt(PROP_SLOW_CHARGE, 1) == 1;
    }

    @Override
    public int getAvailabilityStatus() {
        return isSupported(mContext) ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);
        mCurrentPreference = screen.findPreference(SlowChargingCurrentPreferenceController.KEY);
    }

    @Override
    public boolean isChecked() {
        return isChargingSlowly();
    }

    @Override
    public boolean setChecked(boolean isChecked) {
        SystemProperties.set(PROP_SLOW_CHARGE, isChecked ? "1" : "0");
        if (mCurrentPreference != null) {
            mCurrentPreference.setVisible(isChecked);
        }
        return true;
    }

    @Override
    public int getSliceHighlightMenuRes() {
        return R.string.menu_key_battery;
    }
}
