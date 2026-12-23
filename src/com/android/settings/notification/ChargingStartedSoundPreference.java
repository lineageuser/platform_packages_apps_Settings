/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.notification;

import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.provider.Settings;
import android.util.AttributeSet;

import com.android.settings.RingtonePreference;

import java.io.File;

/**
 * The sound played when a charger is connected or disconnected. The key of the preference is the
 * Settings.Global key, separate for wired and wireless charging, which holds a file path or an Uri
 * read by PowerManagerService/Notifier.
 */
public class ChargingStartedSoundPreference extends RingtonePreference {

    private static final String SILENT = "silent";

    public ChargingStartedSoundPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void onPrepareRingtonePickerIntent(Intent ringtonePickerIntent) {
        super.onPrepareRingtonePickerIntent(ringtonePickerIntent);
        // The default is the charging sound of the system, not the notification sound
        ringtonePickerIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI,
                getDefaultUri(getKey()));
    }

    @Override
    protected void onSaveRingtone(Uri ringtoneUri) {
        final String value;
        if (ringtoneUri == null) {
            value = SILENT;
        } else if (ringtoneUri.equals(getDefaultUri(getKey()))) {
            value = getDefaultPath(getKey());
        } else {
            value = ringtoneUri.toString();
        }
        Settings.Global.putString(getContext().getContentResolver(), getKey(), value);
        notifyChanged();
    }

    @Override
    protected Uri onRestoreRingtone() {
        return getSoundUri(getContext(), getKey());
    }

    // Same as the defaults of SettingsProvider
    private static String getDefaultPath(String key) {
        return Settings.Global.WIRELESS_CHARGING_STARTED_SOUND.equals(key)
                ? "/product/media/audio/ui/WirelessChargingStarted.ogg"
                : "/product/media/audio/ui/ChargingStarted.ogg";
    }

    static Uri getDefaultUri(String key) {
        return Uri.fromFile(new File(getDefaultPath(key)));
    }

    /** The chosen sound, null for silent. */
    static Uri getSoundUri(Context context, String key) {
        final String value = Settings.Global.getString(context.getContentResolver(), key);
        if (value == null || value.isEmpty() || SILENT.equals(value)) {
            return null;
        }
        final Uri uri = Uri.parse(value);
        return uri.isAbsolute() ? uri : Uri.fromFile(new File(value));
    }
}
