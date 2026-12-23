/*
 * SPDX-FileCopyrightText: murikbmx
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.fuelgauge;

import android.content.Context;
import android.ext.power.BatteryChargeLimit;
import android.provider.Settings;

import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

/** Entry of the charging schedule on the battery page. */
public class ChargingSchedulePreferenceController extends BasePreferenceController {

    public ChargingSchedulePreferenceController(Context context, String key) {
        super(context, key);
    }

    static boolean isSupported(Context context) {
        // Needs the same charger thresholds as the levels of the limit
        return BatteryChargeLimit.isGoogleDevice()
                && context.getResources().getBoolean(R.bool.config_show_charge_limit_level);
    }

    @Override
    public int getAvailabilityStatus() {
        return isSupported(mContext) ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public void updateState(Preference preference) {
        super.updateState(preference);
        preference.setEnabled(!BatteryChargeLimit.isChargeLimitEnabled(mContext));
    }

    @Override
    public CharSequence getSummary() {
        if (BatteryChargeLimit.isChargeLimitEnabled(mContext)) {
            return mContext.getString(R.string.charging_schedule_limit_on);
        }
        switch (Settings.Global.getInt(mContext.getContentResolver(),
                ChargingScheduleSettings.KEY_MODE, 0)) {
            case ChargingScheduleSettings.MODE_ALARM:
                return mContext.getString(R.string.charging_schedule_mode_alarm);
            case ChargingScheduleSettings.MODE_CUSTOM:
                return mContext.getString(R.string.charging_schedule_summary_custom,
                        ChargingScheduleSettings.formatTime(mContext,
                                ChargingScheduleSettings.KEY_TARGET));
            default:
                return mContext.getString(R.string.charging_schedule_mode_off);
        }
    }
}
