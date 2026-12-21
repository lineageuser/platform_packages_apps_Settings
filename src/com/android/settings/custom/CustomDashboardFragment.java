/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom;

import android.app.settings.SettingsEnums;

import com.android.settings.dashboard.DashboardFragment;

/**
 * Base of the pages ported from LineageParts: a preference screen from XML whose preferences
 * store their values in settings by themselves, controllers come from settings:controller.
 */
public abstract class CustomDashboardFragment extends DashboardFragment {

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.PAGE_UNKNOWN;
    }

    @Override
    protected String getLogTag() {
        return getClass().getSimpleName();
    }
}
