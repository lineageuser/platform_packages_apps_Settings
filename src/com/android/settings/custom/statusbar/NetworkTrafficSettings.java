/*
 * SPDX-FileCopyrightText: 2017-2023 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom.statusbar;

import static com.android.settings.custom.CustomUtils.isRtlMode;

import android.content.ContentResolver;
import android.os.Bundle;
import android.provider.Settings;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.custom.CustomDashboardFragment;
import com.android.settings.custom.CustomUtils;

/** Network traffic monitor in the status bar. Settings.Secure keys as in LineageSettings. */
public class NetworkTrafficSettings extends CustomDashboardFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String STATUS_BAR_CLOCK_STYLE = "status_bar_clock";

    private static final String NETWORK_TRAFFIC_MODE = "network_traffic_mode";
    private static final String NETWORK_TRAFFIC_POSITION = "network_traffic_position";
    private static final String NETWORK_TRAFFIC_AUTOHIDE = "network_traffic_autohide";
    private static final String NETWORK_TRAFFIC_HIDE_ARROWS = "network_traffic_hide_arrows";
    private static final String NETWORK_TRAFFIC_UNITS = "network_traffic_units";
    private static final String NETWORK_TRAFFIC_SHOW_UNITS = "network_traffic_show_units";

    private static final int POSITION_CENTER = 1;
    private static final int POSITION_END = 2;

    private static final int UNITS_KILOBYTES = 2;
    private static final int UNITS_MEGABYTES = 3;
    private static final int UNITS_AUTOBYTES = 4;

    private static final int SHOW_UNITS_OFF = 0;
    private static final int SHOW_UNITS_ON = 1;
    private static final int SHOW_UNITS_COMPACT = 2;

    private ListPreference mNetTrafficMode;
    private ListPreference mNetTrafficPosition;
    private Preference mNetTrafficAutohide;
    private Preference mNetTrafficHideArrows;
    private ListPreference mNetTrafficUnits;
    private ListPreference mNetTrafficShowUnits;

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.custom_network_traffic_settings;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final ContentResolver resolver = getContentResolver();

        mNetTrafficMode = findPreference(NETWORK_TRAFFIC_MODE);
        mNetTrafficMode.setOnPreferenceChangeListener(this);
        final int mode = Settings.Secure.getInt(resolver, NETWORK_TRAFFIC_MODE, 0);
        mNetTrafficMode.setValue(String.valueOf(mode));

        final boolean disallowCenteredTraffic = CustomUtils.hasCenteredCutout(getActivity())
                || getClockPosition() == 1;

        mNetTrafficPosition = findPreference(NETWORK_TRAFFIC_POSITION);
        mNetTrafficPosition.setOnPreferenceChangeListener(this);

        // Adjust network traffic preferences for RTL
        if (isRtlMode(getResources())) {
            if (disallowCenteredTraffic) {
                mNetTrafficPosition.setEntries(R.array.network_traffic_position_entries_notch_rtl);
                mNetTrafficPosition.setEntryValues(R.array.network_traffic_position_values_notch);
            } else {
                mNetTrafficPosition.setEntries(R.array.network_traffic_position_entries_rtl);
                mNetTrafficPosition.setEntryValues(R.array.network_traffic_position_values);
            }
        } else {
            if (disallowCenteredTraffic) {
                mNetTrafficPosition.setEntries(R.array.network_traffic_position_entries_notch);
                mNetTrafficPosition.setEntryValues(R.array.network_traffic_position_values_notch);
            } else {
                mNetTrafficPosition.setEntries(R.array.network_traffic_position_entries);
                mNetTrafficPosition.setEntryValues(R.array.network_traffic_position_values);
            }
        }

        int position = Settings.Secure.getInt(resolver, NETWORK_TRAFFIC_POSITION,
                POSITION_CENTER);
        if (disallowCenteredTraffic && position == POSITION_CENTER) {
            position = POSITION_END;
            Settings.Secure.putInt(resolver, NETWORK_TRAFFIC_POSITION, position);
        }
        mNetTrafficPosition.setValue(String.valueOf(position));

        mNetTrafficAutohide = findPreference(NETWORK_TRAFFIC_AUTOHIDE);
        mNetTrafficHideArrows = findPreference(NETWORK_TRAFFIC_HIDE_ARROWS);

        mNetTrafficUnits = findPreference(NETWORK_TRAFFIC_UNITS);
        mNetTrafficUnits.setOnPreferenceChangeListener(this);
        final int units = Settings.Secure.getInt(resolver, NETWORK_TRAFFIC_UNITS,
                UNITS_KILOBYTES);
        mNetTrafficUnits.setValue(String.valueOf(units));

        mNetTrafficShowUnits = findPreference(NETWORK_TRAFFIC_SHOW_UNITS);
        mNetTrafficShowUnits.setOnPreferenceChangeListener(this);
        adjustShowUnitsState(units, resolver);

        updateEnabledStates(mode);
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final ContentResolver resolver = getContentResolver();
        final int value = Integer.parseInt((String) newValue);
        if (preference == mNetTrafficMode) {
            Settings.Secure.putInt(resolver, NETWORK_TRAFFIC_MODE, value);
            updateEnabledStates(value);
        } else if (preference == mNetTrafficPosition) {
            Settings.Secure.putInt(resolver, NETWORK_TRAFFIC_POSITION, value);
        } else if (preference == mNetTrafficUnits) {
            Settings.Secure.putInt(resolver, NETWORK_TRAFFIC_UNITS, value);
            adjustShowUnitsState(value, resolver);
        } else if (preference == mNetTrafficShowUnits) {
            Settings.Secure.putInt(resolver, NETWORK_TRAFFIC_SHOW_UNITS, value);
        }
        return true;
    }

    private void adjustShowUnitsState(int units, ContentResolver resolver) {
        int showUnits = Settings.Secure.getInt(resolver, NETWORK_TRAFFIC_SHOW_UNITS,
                SHOW_UNITS_ON);
        if (units == UNITS_KILOBYTES || units == UNITS_MEGABYTES) {
            // off, on, compact
            mNetTrafficShowUnits.setEntries(R.array.network_traffic_show_units_entries);
            mNetTrafficShowUnits.setEntryValues(R.array.network_traffic_show_units_values);
        } else {
            boolean putShowUnits = false;
            if (units == UNITS_AUTOBYTES) {
                if (showUnits == SHOW_UNITS_OFF) {
                    showUnits = SHOW_UNITS_COMPACT;
                    putShowUnits = true;
                }
                // on, compact
                mNetTrafficShowUnits.setEntries(R.array.network_traffic_show_units_entries_auto);
                mNetTrafficShowUnits.setEntryValues(R.array.network_traffic_show_units_values_auto);
            } else {
                if (showUnits == SHOW_UNITS_COMPACT) {
                    showUnits = SHOW_UNITS_ON;
                    putShowUnits = true;
                }
                // off, on
                mNetTrafficShowUnits.setEntries(R.array.network_traffic_show_units_entries_bits);
                mNetTrafficShowUnits.setEntryValues(R.array.network_traffic_show_units_values_bits);
            }
            if (putShowUnits) {
                Settings.Secure.putInt(resolver, NETWORK_TRAFFIC_SHOW_UNITS, showUnits);
            }
        }
        mNetTrafficShowUnits.setValue(String.valueOf(showUnits));
    }

    private void updateEnabledStates(int mode) {
        final boolean enabled = mode != 0;
        mNetTrafficPosition.setEnabled(enabled);
        mNetTrafficAutohide.setEnabled(enabled);
        mNetTrafficHideArrows.setEnabled(enabled);
        mNetTrafficUnits.setEnabled(enabled);
        mNetTrafficShowUnits.setEnabled(enabled);
    }

    private int getClockPosition() {
        return Settings.System.getInt(getContentResolver(), STATUS_BAR_CLOCK_STYLE, 2);
    }
}
