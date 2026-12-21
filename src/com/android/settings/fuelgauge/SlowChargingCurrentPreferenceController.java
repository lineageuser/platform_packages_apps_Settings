/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.fuelgauge;

import android.content.Context;
import android.os.SystemProperties;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.settings.core.BasePreferenceController;

/**
 * Input current limit used while charging slowly (5V only), stored in
 * persist.sys.slow_charge_ma. Shown only while slow charging is on; init writes the value to
 * the kernel. The values match the charging speed QS tile.
 */
public class SlowChargingCurrentPreferenceController extends BasePreferenceController
        implements Preference.OnPreferenceChangeListener {

    static final String KEY = "slow_charging_current";

    private static final String PROP_CURRENT_MA = "persist.sys.slow_charge_ma";
    private static final String DEFAULT_CURRENT_MA = "1500";

    public SlowChargingCurrentPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return SlowChargingPreferenceController.isSupported(mContext)
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public void updateState(Preference preference) {
        final ListPreference listPreference = (ListPreference) preference;
        int index = listPreference.findIndexOfValue(
                SystemProperties.get(PROP_CURRENT_MA, DEFAULT_CURRENT_MA));
        if (index < 0) {
            index = listPreference.findIndexOfValue(DEFAULT_CURRENT_MA);
        }
        listPreference.setValueIndex(index);
        preference.setVisible(SlowChargingPreferenceController.isChargingSlowly());
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        SystemProperties.set(PROP_CURRENT_MA, (String) newValue);
        return true;
    }
}
