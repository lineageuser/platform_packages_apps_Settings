/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.notification;

import android.content.ContentResolver;
import android.content.Context;
import android.media.Ringtone;
import android.net.Uri;

import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;
import com.android.settingslib.utils.ThreadUtils;

/** Shows the name of the sound played when a charger is connected or disconnected. */
public class ChargingStartedSoundPreferenceController extends BasePreferenceController {

    public ChargingStartedSoundPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return mContext.getResources().getBoolean(R.bool.config_show_charging_sounds)
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public void updateState(Preference preference) {
        super.updateState(preference);
        ThreadUtils.postOnBackgroundThread(() -> {
            final CharSequence summary = getSoundTitle();
            ThreadUtils.postOnMainThread(() -> preference.setSummary(summary));
        });
    }

    private CharSequence getSoundTitle() {
        final Uri uri = ChargingStartedSoundPreference.getSoundUri(mContext, getPreferenceKey());
        if (uri == null) {
            return mContext.getString(R.string.charging_complete_sound_silent);
        }
        if (uri.equals(ChargingStartedSoundPreference.getDefaultUri(getPreferenceKey()))) {
            return mContext.getString(R.string.charging_started_sound_default);
        }
        if (ContentResolver.SCHEME_FILE.equals(uri.getScheme())) {
            return uri.getLastPathSegment();
        }
        try {
            return Ringtone.getTitle(mContext, uri, false /* followSettingsUri */,
                    true /* allowRemote */);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
