/*
 * SPDX-FileCopyrightText: 2014-2015 The CyanogenMod Project
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom.statusbar;

import static com.android.settings.custom.CustomUtils.isBatteryRingSupported;
import static com.android.settings.custom.CustomUtils.isRtlMode;

import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.os.BatteryManager;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.format.DateFormat;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;

import com.android.settings.R;
import com.android.settings.custom.CustomDashboardFragment;
import com.android.settings.custom.CustomUtils;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

import java.util.Arrays;

/** Status bar and quick settings options, from LineageParts. */
@SearchIndexable
public class StatusBarSettings extends CustomDashboardFragment {

    private static final String BATTERY_RING_SETTINGS = "battery_ring_settings";
    private static final String KEY_BATTERY_RING = "lineage_battery_ring";
    private static final String KEY_BATTERY_RING_REPLACES_ICON =
            "lineage_battery_ring_replace_icon";
    private static final int STATUS_BAR_BATTERY_STYLE_HIDDEN = 4;
    private static final String CATEGORY_BATTERY = "status_bar_battery_key";
    private static final String CATEGORY_CLOCK = "status_bar_clock_key";
    private static final String STATUS_BAR_ICONS = "status_bar_icons";

    private static final String ICON_BLACKLIST = "icon_blacklist";

    private static final String QS_BRIGHTNESS_SLIDER_POSITION = "qs_brightness_slider_position";
    private static final String QS_SHOW_AUTO_BRIGHTNESS = "qs_show_auto_brightness";
    private static final String QS_SHOW_BRIGHTNESS_SLIDER = "qs_show_brightness_slider";

    private static final String STATUS_BAR_CLOCK_STYLE = "status_bar_clock";
    private static final String STATUS_BAR_AM_PM = "status_bar_am_pm";
    private static final String STATUS_BAR_BATTERY_STYLE = "status_bar_battery_style";
    private static final String STATUS_BAR_SHOW_BATTERY_PERCENT = "status_bar_show_battery_percent";
    private static final String STATUS_BAR_QUICK_QS_PULLDOWN = "qs_quick_pulldown";

    private static final String NETWORK_TRAFFIC_MODE = "network_traffic_mode";
    private static final String NETWORK_TRAFFIC_POSITION = "network_traffic_position";

    private static final int STATUS_BAR_BATTERY_STYLE_TEXT = 2;

    private static final int QS_BRIGHTNESS_SLIDER_HIDDEN = 0;

    private static final int PULLDOWN_DIR_NONE = 0;
    private static final int PULLDOWN_DIR_RIGHT = 1;
    private static final int PULLDOWN_DIR_LEFT = 2;

    private ListPreference mQsBrightnessSliderPosition;
    private Preference mQsShowAutoBrightness;
    private ListPreference mQuickPulldown;
    private ListPreference mStatusBarClock;
    private ListPreference mStatusBarAmPm;
    private ListPreference mStatusBarBatteryShowPercent;

    private PreferenceCategory mStatusBarBatteryCategory;
    private PreferenceCategory mStatusBarClockCategory;

    private boolean mBatteryPresent = true;

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.custom_status_bar_settings;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mStatusBarAmPm = findPreference(STATUS_BAR_AM_PM);
        mStatusBarClock = findPreference(STATUS_BAR_CLOCK_STYLE);

        mStatusBarClockCategory = findPreference(CATEGORY_CLOCK);

        // The System UI tuner may not be there
        final Preference icons = findPreference(STATUS_BAR_ICONS);
        if (icons != null && (icons.getIntent() == null || icons.getIntent()
                .resolveActivity(getContext().getPackageManager()) == null)) {
            icons.setVisible(false);
        }

        mStatusBarBatteryShowPercent = findPreference(STATUS_BAR_SHOW_BATTERY_PERCENT);
        final ListPreference statusBarBattery = findPreference(STATUS_BAR_BATTERY_STYLE);
        if (isBatteryRingSupported()) {
            // Hidden battery: the ring around the camera always shows the level
            final int count = statusBarBattery.getEntries().length;
            final CharSequence[] entries = Arrays.copyOf(statusBarBattery.getEntries(), count + 1);
            final CharSequence[] values =
                    Arrays.copyOf(statusBarBattery.getEntryValues(), count + 1);
            entries[count] = getString(R.string.status_bar_battery_style_hidden_ring);
            values[count] = String.valueOf(STATUS_BAR_BATTERY_STYLE_HIDDEN);
            statusBarBattery.setEntries(entries);
            statusBarBattery.setEntryValues(values);
        }
        final int currentStyle = getBatteryIconStyle(getIntValue(statusBarBattery, 0));
        if (isBatteryRingSupported()) {
            // "Hidden" lives in its own setting, the battery style keeps its last icon: store the
            // value from the listener only
            statusBarBattery.setPersistent(false);
            statusBarBattery.setValue(String.valueOf(currentStyle));
        }
        statusBarBattery.setOnPreferenceChangeListener((preference, newValue) -> {
            final int style = Integer.parseInt((String) newValue);
            if (isBatteryRingSupported()) {
                final boolean hidden = style == STATUS_BAR_BATTERY_STYLE_HIDDEN;
                if (hidden) {
                    Settings.Secure.putInt(getContentResolver(), KEY_BATTERY_RING, 1);
                } else {
                    Settings.System.putInt(getContentResolver(), STATUS_BAR_BATTERY_STYLE, style);
                }
                Settings.Secure.putInt(getContentResolver(), KEY_BATTERY_RING_REPLACES_ICON,
                        hidden ? 1 : 0);
            }
            enableStatusBarBatteryDependents(style);
            return true;
        });
        enableStatusBarBatteryDependents(currentStyle);

        final Intent intent = getContext().registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (intent != null) {
            mBatteryPresent = intent.getBooleanExtra(BatteryManager.EXTRA_PRESENT, true);
        }
        mStatusBarBatteryCategory = findPreference(CATEGORY_BATTERY);
        // The battery ring around the camera is enabled per device
        if (!isBatteryRingSupported()) {
            final Preference batteryRing = findPreference(BATTERY_RING_SETTINGS);
            if (batteryRing != null) {
                batteryRing.setVisible(false);
            }
        }

        mQsShowAutoBrightness = findPreference(QS_SHOW_AUTO_BRIGHTNESS);
        if (!getResources().getBoolean(
                com.android.internal.R.bool.config_automatic_brightness_available)) {
            mQsShowAutoBrightness.setVisible(false);
        }
        mQsBrightnessSliderPosition = findPreference(QS_BRIGHTNESS_SLIDER_POSITION);
        final ListPreference qsShowBrightnessSlider = findPreference(QS_SHOW_BRIGHTNESS_SLIDER);
        qsShowBrightnessSlider.setOnPreferenceChangeListener((preference, newValue) -> {
            enableQuickSettingsBrightnessSliderDependents(Integer.parseInt((String) newValue));
            return true;
        });
        enableQuickSettingsBrightnessSliderDependents(getIntValue(qsShowBrightnessSlider, 1));

        mQuickPulldown = findPreference(STATUS_BAR_QUICK_QS_PULLDOWN);
        mQuickPulldown.setSummaryProvider(preference -> {
            final int value = getIntValue((ListPreference) preference, PULLDOWN_DIR_NONE);
            final Resources res = preference.getContext().getResources();

            switch (value) {
                case PULLDOWN_DIR_NONE:
                    return res.getString(R.string.status_bar_quick_qs_pulldown_off);
                case PULLDOWN_DIR_LEFT:
                case PULLDOWN_DIR_RIGHT:
                    int side = (value == PULLDOWN_DIR_LEFT) ^ isRtlMode(res)
                            ? R.string.status_bar_quick_qs_pulldown_summary_left
                            : R.string.status_bar_quick_qs_pulldown_summary_right;

                    return res.getString(R.string.status_bar_quick_qs_pulldown_summary,
                            res.getString(side));
            }
            return "";
        });
    }

    @Override
    public void onResume() {
        super.onResume();

        final String curIconBlacklist = Settings.Secure.getString(getContentResolver(),
                ICON_BLACKLIST);

        mStatusBarClockCategory.setVisible(
                !TextUtils.delimitedStringContains(curIconBlacklist, ',', "clock"));
        mStatusBarBatteryCategory.setVisible(mBatteryPresent
                && !TextUtils.delimitedStringContains(curIconBlacklist, ',', "battery"));

        if (DateFormat.is24HourFormat(getActivity())) {
            mStatusBarAmPm.setEnabled(false);
            mStatusBarAmPm.setSummaryProvider(preference -> preference.getContext()
                    .getString(R.string.status_bar_am_pm_info));
        }

        final boolean disallowCenteredClock = CustomUtils.hasCenteredCutout(getActivity())
                || getNetworkTrafficStatus() != 0;

        // Adjust status bar preferences for RTL
        if (isRtlMode(getResources())) {
            if (disallowCenteredClock) {
                mStatusBarClock.setEntries(R.array.status_bar_clock_position_entries_notch_rtl);
                mStatusBarClock.setEntryValues(R.array.status_bar_clock_position_values_notch);
            } else {
                mStatusBarClock.setEntries(R.array.status_bar_clock_position_entries_rtl);
                mStatusBarClock.setEntryValues(R.array.status_bar_clock_position_values);
            }
            mQuickPulldown.setEntries(R.array.status_bar_quick_qs_pulldown_entries_rtl);
        } else {
            if (disallowCenteredClock) {
                mStatusBarClock.setEntries(R.array.status_bar_clock_position_entries_notch);
                mStatusBarClock.setEntryValues(R.array.status_bar_clock_position_values_notch);
            } else {
                mStatusBarClock.setEntries(R.array.status_bar_clock_position_entries);
                mStatusBarClock.setEntryValues(R.array.status_bar_clock_position_values);
            }
            mQuickPulldown.setEntries(R.array.status_bar_quick_qs_pulldown_entries);
        }
    }

    private static int getIntValue(ListPreference preference, int defValue) {
        try {
            return preference.getValue() == null
                    ? defValue : Integer.parseInt(preference.getValue());
        } catch (NumberFormatException e) {
            return defValue;
        }
    }

    private void enableQuickSettingsBrightnessSliderDependents(int showBrightnessSlider) {
        final boolean enabled = showBrightnessSlider != QS_BRIGHTNESS_SLIDER_HIDDEN;

        mQsBrightnessSliderPosition.setEnabled(enabled);
        mQsShowAutoBrightness.setEnabled(enabled);
    }

    private void enableStatusBarBatteryDependents(int batteryIconStyle) {
        mStatusBarBatteryShowPercent.setEnabled(batteryIconStyle != STATUS_BAR_BATTERY_STYLE_TEXT
                && batteryIconStyle != STATUS_BAR_BATTERY_STYLE_HIDDEN);
    }

    /** The battery style shown, "Hidden" when the ring replaces the status bar battery. */
    private int getBatteryIconStyle(int style) {
        if (isBatteryRingSupported() && Settings.Secure.getInt(getContentResolver(),
                KEY_BATTERY_RING_REPLACES_ICON, 0) != 0) {
            return STATUS_BAR_BATTERY_STYLE_HIDDEN;
        }
        return style;
    }

    private int getNetworkTrafficStatus() {
        final int mode = Settings.Secure.getInt(getContentResolver(), NETWORK_TRAFFIC_MODE, 0);
        final int position = Settings.Secure.getInt(getContentResolver(),
                NETWORK_TRAFFIC_POSITION, /* Center */ 1);
        return mode != 0 && position == 1 ? 1 : 0;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.custom_status_bar_settings);
}
