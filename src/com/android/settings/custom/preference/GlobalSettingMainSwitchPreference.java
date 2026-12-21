/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom.preference;

import android.content.Context;
import android.util.AttributeSet;

import com.android.settingslib.widget.MainSwitchPreference;

/** {@link MainSwitchPreference} stored in the setting named by its key. */
public class GlobalSettingMainSwitchPreference extends MainSwitchPreference {

    public GlobalSettingMainSwitchPreference(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        setPreferenceDataStore(new SettingsDataStore(context, SettingsDataStore.GLOBAL));
    }

    public GlobalSettingMainSwitchPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setPreferenceDataStore(new SettingsDataStore(context, SettingsDataStore.GLOBAL));
    }

    public GlobalSettingMainSwitchPreference(Context context) {
        super(context);
        setPreferenceDataStore(new SettingsDataStore(context, SettingsDataStore.GLOBAL));
    }
}
