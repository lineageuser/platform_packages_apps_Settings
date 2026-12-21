/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.notification;

import android.content.Context;
import android.net.Uri;
import android.provider.Settings;
import android.util.AttributeSet;

import com.android.settings.RingtonePreference;

/**
 * Sound played when the battery is charged (at the charge limit, if enabled, and at 100%).
 * Stored in Settings.Global "charging_complete_sound", read by PowerManagerService/Notifier:
 * unset means the default notification sound, "silent" means none.
 */
public class ChargingCompleteSoundPreference extends RingtonePreference {

    static final String CHARGING_COMPLETE_SOUND = "charging_complete_sound";
    static final String SILENT = "silent";

    public ChargingCompleteSoundPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onSaveRingtone(Uri ringtoneUri) {
        Settings.Global.putString(getContext().getContentResolver(), CHARGING_COMPLETE_SOUND,
                ringtoneUri != null ? ringtoneUri.toString() : SILENT);
        notifyChanged();
    }

    @Override
    protected Uri onRestoreRingtone() {
        return getSoundUri(getContext());
    }

    /** The chosen sound, null for silent. */
    static Uri getSoundUri(Context context) {
        final String value = Settings.Global.getString(context.getContentResolver(),
                CHARGING_COMPLETE_SOUND);
        if (value == null || value.isEmpty()) {
            return Settings.System.DEFAULT_NOTIFICATION_URI;
        }
        return SILENT.equals(value) ? null : Uri.parse(value);
    }
}
