/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.notification;

import android.content.Context;
import android.ext.power.BatteryChargeLimit;
import android.media.Ringtone;
import android.net.Uri;

import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;
import com.android.settingslib.utils.ThreadUtils;

/** "Battery charged" sound under Other sounds. */
public class ChargingCompleteSoundPreferenceController extends BasePreferenceController {

    public ChargingCompleteSoundPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return AVAILABLE;
    }

    @Override
    public void updateState(Preference preference) {
        super.updateState(preference);
        ThreadUtils.postOnBackgroundThread(() -> {
            final Uri uri = ChargingCompleteSoundPreference.getSoundUri(mContext);
            CharSequence title;
            if (uri == null) {
                title = mContext.getString(R.string.charging_complete_sound_silent);
            } else {
                try {
                    title = Ringtone.getTitle(mContext, uri, false /* followSettingsUri */,
                            true /* allowRemote */);
                } catch (IllegalArgumentException e) {
                    title = null;
                }
            }
            final String when = BatteryChargeLimit.isChargeLimitEnabled(mContext)
                    ? mContext.getString(R.string.charging_complete_sound_when_limit,
                            BatteryChargeLimit.getLevel(mContext))
                    : mContext.getString(R.string.charging_complete_sound_when_full);
            final CharSequence summary = title != null ? title + " · " + when : when;
            ThreadUtils.postOnMainThread(() -> preference.setSummary(summary));
        });
    }
}
