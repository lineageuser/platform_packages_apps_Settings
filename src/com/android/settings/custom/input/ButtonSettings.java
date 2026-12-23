/*
 * SPDX-FileCopyrightText: 2016 The CyanogenMod project
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom.input;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.view.WindowManagerPolicyConstants;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.custom.CustomDashboardFragment;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settingslib.search.SearchIndexable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Button and gesture options from LineageParts ButtonSettings that apply to phones without
 * hardware navigation keys. Settings.System/Secure keys as in LineageSettings.
 */
@SearchIndexable
public class ButtonSettings extends CustomDashboardFragment {

    private static final String KEY_EDGE_LONG_SWIPE = "key_edge_long_swipe_action";
    private static final String KEY_QUICK_TAP_ACTION = "key_quick_tap_action";
    private static final String KEY_QUICK_TAP_SENSITIVITY = "quick_tap_sensitivity";
    private static final String KEY_TORCH_LONG_PRESS_POWER_GESTURE =
            "torch_long_press_power_gesture";
    private static final String KEY_TORCH_LONG_PRESS_POWER_TIMEOUT =
            "torch_long_press_power_timeout";
    private static final String KEY_VOLUME_ANSWER_CALL = "volume_answer_call";

    private static final String KEY_HOME_LONG_PRESS = "key_home_long_press_action";
    private static final String[] NAVIGATION_BUTTON_KEYS = {
            "key_back_long_press_action",
            KEY_HOME_LONG_PRESS,
            "key_home_double_tap_action",
            "key_app_switch_long_press_action",
    };

    /** ColumbusService detects the back taps. */
    private static final String QUICK_TAP_PACKAGE = "org.protonaosp.columbus";

    /** DeviceKeysConstants.Action.NOTHING / SPLIT_SCREEN */
    private static final String ACTION_NOTHING = "0";
    /** The home button keeps the behavior of the system */
    private static final String ACTION_DEFAULT = "-1";
    private static final String ACTION_SPLIT_SCREEN = "9";

    private Preference mQuickTapSensitivity;

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.custom_button_settings;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final Context context = requireContext();

        // Split screen doesn't work as an action, as in LineageParts
        removeSplitScreen(findPreference(KEY_EDGE_LONG_SWIPE));
        final ListPreference quickTapAction = findPreference(KEY_QUICK_TAP_ACTION);
        removeSplitScreen(quickTapAction);

        setUpNavigationButtons(context);

        mQuickTapSensitivity = findPreference(KEY_QUICK_TAP_SENSITIVITY);
        if (hasQuickTap(context)) {
            updateQuickTapSensitivityVisibility(quickTapAction.getValue());
            quickTapAction.setOnPreferenceChangeListener((preference, newValue) -> {
                updateQuickTapSensitivityVisibility((String) newValue);
                return true;
            });
        } else {
            quickTapAction.setVisible(false);
            mQuickTapSensitivity.setVisible(false);
        }

        if (!context.getResources().getBoolean(
                com.android.internal.R.bool.config_supportLongPressPowerWhenNonInteractive)) {
            findPreference(KEY_TORCH_LONG_PRESS_POWER_GESTURE).setVisible(false);
            findPreference(KEY_TORCH_LONG_PRESS_POWER_TIMEOUT).setVisible(false);
        }

        final TelephonyManager tm = context.getSystemService(TelephonyManager.class);
        if (tm == null || !tm.isVoiceCapable()) {
            findPreference(KEY_VOLUME_ANSWER_CALL).setVisible(false);
        }
    }

    private void setUpNavigationButtons(Context context) {
        final boolean threeButton = context.getResources().getInteger(
                com.android.internal.R.integer.config_navBarInteractionMode)
                == WindowManagerPolicyConstants.NAV_BAR_MODE_3BUTTON;
        for (String key : NAVIGATION_BUTTON_KEYS) {
            final ListPreference preference = findPreference(key);
            removeSplitScreen(preference);
            if (KEY_HOME_LONG_PRESS.equals(key)) {
                final List<CharSequence> entries =
                        new ArrayList<>(Arrays.asList(preference.getEntries()));
                final List<CharSequence> values =
                        new ArrayList<>(Arrays.asList(preference.getEntryValues()));
                entries.add(0, context.getText(R.string.hardware_keys_action_default));
                values.add(0, ACTION_DEFAULT);
                preference.setEntries(entries.toArray(new CharSequence[0]));
                preference.setEntryValues(values.toArray(new CharSequence[0]));
            }
            if (!threeButton) {
                // There are no buttons with gesture navigation
                preference.setEnabled(false);
                preference.setSummaryProvider(null);
                preference.setSummary(R.string.navigation_buttons_gesture_mode);
            }
        }
    }

    private static void removeSplitScreen(ListPreference preference) {
        if (preference == null) {
            return;
        }
        final List<CharSequence> entries = new ArrayList<>(Arrays.asList(preference.getEntries()));
        final List<CharSequence> values =
                new ArrayList<>(Arrays.asList(preference.getEntryValues()));
        final int index = values.indexOf(ACTION_SPLIT_SCREEN);
        if (index >= 0) {
            entries.remove(index);
            values.remove(index);
        }
        preference.setEntries(entries.toArray(new CharSequence[0]));
        preference.setEntryValues(values.toArray(new CharSequence[0]));
    }

    private void updateQuickTapSensitivityVisibility(String action) {
        mQuickTapSensitivity.setVisible(action != null && !ACTION_NOTHING.equals(action));
    }

    static boolean hasQuickTap(Context context) {
        try {
            context.getPackageManager().getApplicationInfo(QUICK_TAP_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER =
            new BaseSearchIndexProvider(R.xml.custom_button_settings) {
                @Override
                public List<String> getNonIndexableKeys(Context context) {
                    final List<String> keys = super.getNonIndexableKeys(context);
                    if (!hasQuickTap(context)) {
                        keys.add(KEY_QUICK_TAP_ACTION);
                        keys.add(KEY_QUICK_TAP_SENSITIVITY);
                    }
                    return keys;
                }
            };
}
