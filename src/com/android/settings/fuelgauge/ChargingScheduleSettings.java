/*
 * SPDX-FileCopyrightText: murikbmx
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.fuelgauge;

import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.provider.Settings;
import android.text.format.DateFormat;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.custom.CustomDashboardFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

import java.util.Calendar;

/** Charging on a schedule, done by ChargingScheduleController in the system server. */
@SearchIndexable
public class ChargingScheduleSettings extends CustomDashboardFragment {

    // Settings.Global keys, the times are in seconds of the day
    static final String KEY_MODE = "charging_schedule_mode";
    static final String KEY_START = "charging_schedule_start";
    static final String KEY_TARGET = "charging_schedule_target";

    static final int MODE_ALARM = 1;
    static final int MODE_CUSTOM = 2;

    // Same as in ChargingScheduleController
    private static final int DEFAULT_START = 22 * 60 * 60;
    private static final int DEFAULT_TARGET = 6 * 60 * 60;

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.charging_schedule_settings;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final ListPreference mode = findPreference(KEY_MODE);
        updateTimeVisibility(mode.getValue());
        mode.setOnPreferenceChangeListener((preference, newValue) -> {
            updateTimeVisibility((String) newValue);
            return true;
        });
        setUpTime(KEY_START);
        setUpTime(KEY_TARGET);
    }

    private void updateTimeVisibility(String mode) {
        final boolean custom = Integer.toString(MODE_CUSTOM).equals(mode);
        findPreference(KEY_START).setVisible(custom);
        findPreference(KEY_TARGET).setVisible(custom);
    }

    private void setUpTime(String key) {
        final Preference preference = findPreference(key);
        preference.setSummary(formatTime(requireContext(), key));
        preference.setOnPreferenceClickListener(p -> {
            final Context context = requireContext();
            final int time = getTime(context, key);
            new TimePickerDialog(context, (view, hour, minute) -> {
                Settings.Global.putInt(context.getContentResolver(), key,
                        (hour * 60 + minute) * 60);
                p.setSummary(formatTime(context, key));
            }, time / 3600, time / 60 % 60, DateFormat.is24HourFormat(context)).show();
            return true;
        });
    }

    private static int getTime(Context context, String key) {
        return Settings.Global.getInt(context.getContentResolver(), key,
                KEY_START.equals(key) ? DEFAULT_START : DEFAULT_TARGET);
    }

    static String formatTime(Context context, String key) {
        final int time = getTime(context, key);
        final Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, time / 3600);
        calendar.set(Calendar.MINUTE, time / 60 % 60);
        return DateFormat.getTimeFormat(context).format(calendar.getTime());
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.charging_schedule_settings) {
                @Override
                protected boolean isPageSearchEnabled(Context context) {
                    return ChargingSchedulePreferenceController.isSupported(context);
                }
            };
}
