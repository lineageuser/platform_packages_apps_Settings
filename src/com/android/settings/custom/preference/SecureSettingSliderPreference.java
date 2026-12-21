/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom.preference;

import android.content.Context;
import android.util.AttributeSet;

import com.android.settingslib.widget.SliderPreference;

/** {@link SliderPreference} stored in the setting named by its key. */
public class SecureSettingSliderPreference extends SliderPreference {

    public SecureSettingSliderPreference(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        setPreferenceDataStore(new SettingsDataStore(context, SettingsDataStore.SECURE));
    }

    public SecureSettingSliderPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setPreferenceDataStore(new SettingsDataStore(context, SettingsDataStore.SECURE));
    }

    public SecureSettingSliderPreference(Context context) {
        super(context);
        setPreferenceDataStore(new SettingsDataStore(context, SettingsDataStore.SECURE));
    }
}
