/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom.statusbar;

import com.android.settings.R;
import com.android.settings.custom.CustomDashboardFragment;

/** Battery ring around the front camera, stored in Settings.Secure and read by SystemUI. */
public class BatteryRingSettings extends CustomDashboardFragment {

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.custom_battery_ring_settings;
    }
}
