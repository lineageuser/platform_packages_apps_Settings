/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.notification;

import android.content.Context;
import android.provider.Settings;

import com.android.settings.R;
import com.android.settings.core.TogglePreferenceController;

/** Whether to vibrate and play the charging sound also when a charger is disconnected. */
public class ChargingDisconnectPreferenceController extends TogglePreferenceController {

    // Read by PowerManagerService/Notifier
    private static final String CHARGING_DISCONNECT_FEEDBACK = "charging_disconnect_feedback";

    public ChargingDisconnectPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return mContext.getResources().getBoolean(R.bool.config_show_charging_sounds)
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public boolean isChecked() {
        return Settings.Global.getInt(mContext.getContentResolver(),
                CHARGING_DISCONNECT_FEEDBACK, 1) != 0;
    }

    @Override
    public boolean setChecked(boolean isChecked) {
        return Settings.Global.putInt(mContext.getContentResolver(),
                CHARGING_DISCONNECT_FEEDBACK, isChecked ? 1 : 0);
    }

    @Override
    public int getSliceHighlightMenuRes() {
        return R.string.menu_key_sound;
    }
}
