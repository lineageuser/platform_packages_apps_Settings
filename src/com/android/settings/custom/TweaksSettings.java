/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom;

import com.android.settings.R;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

/** Top level page of the extra settings ported from LineageOS. */
@SearchIndexable
public class TweaksSettings extends CustomDashboardFragment {

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.tweaks_settings;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.tweaks_settings);
}
