/*
 * SPDX-FileCopyrightText: 2014-2015 The CyanogenMod Project
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom.input;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.UserInfo;
import android.os.Bundle;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import android.service.controls.ControlsProviderService;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

import androidx.preference.CheckBoxPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;

import com.android.internal.util.EmergencyAffordanceManager;
import com.android.settings.R;
import com.android.settings.custom.CustomDashboardFragment;
import com.android.settingslib.applications.ServiceListing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Power menu items, as LineageParts PowerMenuActions. Without lineage-sdk the list is kept here
 * the way LineageGlobalActionsService keeps it: Settings.Secure "power_menu_actions", items
 * joined with "|" in the order of PowerMenuConstants, config_globalActionsList when unset.
 */
public class PowerMenuActions extends CustomDashboardFragment {

    /** Settings.Secure.POWER_MENU_ACTIONS */
    private static final String POWER_MENU_ACTIONS = "power_menu_actions";

    private static final String CATEGORY_POWER_MENU_ITEMS = "power_menu_items";

    // PowerMenuConstants
    private static final String ACTION_SCREENSHOT = "screenshot";
    private static final String ACTION_AIRPLANE = "airplane";
    private static final String ACTION_USERS = "users";
    private static final String ACTION_BUGREPORT = "bugreport";
    private static final String ACTION_EMERGENCY = "emergency";
    private static final String ACTION_DEVICECONTROLS = "devicecontrols";

    private static final String[] ALL_ACTIONS = {
        "emergency", "lockdown", "power", "restart", "screenshot", "airplane", "users",
        "settings", "bugreport", "silent", "voiceassist", "assist", "devicecontrols", "logout",
        "system_update", "standby", "lock",
    };

    private PreferenceCategory mPowerMenuItemsCategory;
    private CheckBoxPreference mScreenshotPref;
    private CheckBoxPreference mAirplanePref;
    private CheckBoxPreference mUsersPref;
    private CheckBoxPreference mBugReportPref;
    private CheckBoxPreference mEmergencyPref;
    private CheckBoxPreference mDeviceControlsPref;

    private EmergencyAffordanceManager mEmergencyAffordanceManager;
    private boolean mForceEmergCheck = false;
    private UserManager mUserManager;

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.custom_power_menu_settings;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final Context context = requireContext();
        mUserManager = context.getSystemService(UserManager.class);
        mEmergencyAffordanceManager = new EmergencyAffordanceManager(context);

        mPowerMenuItemsCategory = findPreference(CATEGORY_POWER_MENU_ITEMS);
        mScreenshotPref = findPreference(ACTION_SCREENSHOT);
        mAirplanePref = findPreference(ACTION_AIRPLANE);
        mUsersPref = findPreference(ACTION_USERS);
        mBugReportPref = findPreference(ACTION_BUGREPORT);
        mEmergencyPref = findPreference(ACTION_EMERGENCY);
        mDeviceControlsPref = findPreference(ACTION_DEVICECONTROLS);

        final TelephonyManager tm = context.getSystemService(TelephonyManager.class);
        if (tm == null || !tm.isVoiceCapable()) {
            mPowerMenuItemsCategory.removePreference(mEmergencyPref);
            mEmergencyPref = null;
        }
        if (!UserHandle.MU_ENABLED || !UserManager.supportsMultipleUsers()) {
            mPowerMenuItemsCategory.removePreference(mUsersPref);
            mUsersPref = null;
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        final List<String> config = getUserConfig();

        mScreenshotPref.setChecked(config.contains(ACTION_SCREENSHOT));
        mAirplanePref.setChecked(config.contains(ACTION_AIRPLANE));

        if (mUsersPref != null) {
            final boolean enabled = mUserManager.getUsers().size() > 1;
            mUsersPref.setChecked(config.contains(ACTION_USERS) && enabled);
            mUsersPref.setEnabled(enabled);
        }

        mBugReportPref.setChecked(config.contains(ACTION_BUGREPORT));

        if (mEmergencyPref != null) {
            mForceEmergCheck = mEmergencyAffordanceManager.needsEmergencyAffordance();
            mEmergencyPref.setChecked(config.contains(ACTION_EMERGENCY) || mForceEmergCheck);
            mEmergencyPref.setEnabled(!mForceEmergCheck);
        }

        mDeviceControlsPref.setChecked(config.contains(ACTION_DEVICECONTROLS));
        // Enable the item only if a device controls app is installed
        final ServiceListing serviceListing = new ServiceListing.Builder(requireContext())
                .setIntentAction(ControlsProviderService.SERVICE_CONTROLS)
                .setPermission(Manifest.permission.BIND_CONTROLS)
                .setNoun("Controls Provider")
                .setSetting("controls_providers")
                .setTag("controls_providers")
                .build();
        serviceListing.addCallback(
                services -> mDeviceControlsPref.setEnabled(!services.isEmpty()));
        serviceListing.reload();

        updatePreferences();
    }

    @Override
    public void onResume() {
        super.onResume();
        updatePreferences();
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        final String action;
        if (preference == mScreenshotPref) {
            action = ACTION_SCREENSHOT;
        } else if (preference == mAirplanePref) {
            action = ACTION_AIRPLANE;
        } else if (preference == mUsersPref) {
            action = ACTION_USERS;
        } else if (preference == mBugReportPref) {
            action = ACTION_BUGREPORT;
            Settings.Global.putInt(getContentResolver(),
                    Settings.Global.BUGREPORT_IN_POWER_MENU,
                    mBugReportPref.isChecked() ? 1 : 0);
        } else if (preference == mEmergencyPref) {
            action = ACTION_EMERGENCY;
        } else if (preference == mDeviceControlsPref) {
            action = ACTION_DEVICECONTROLS;
        } else {
            return super.onPreferenceTreeClick(preference);
        }
        updateUserConfig(((CheckBoxPreference) preference).isChecked(), action);
        return true;
    }

    private List<String> getUserConfig() {
        final String saved = Settings.Secure.getString(getContentResolver(), POWER_MENU_ACTIONS);
        final String[] actions = saved == null
                ? getResources().getStringArray(
                        com.android.internal.R.array.config_globalActionsList)
                : saved.split("\\|");
        return new ArrayList<>(Arrays.asList(actions));
    }

    private void updateUserConfig(boolean enabled, String action) {
        final List<String> config = getUserConfig();
        if (enabled) {
            if (!config.contains(action)) {
                config.add(action);
            }
        } else {
            config.remove(action);
        }
        final List<String> ordered = new ArrayList<>();
        for (String a : ALL_ACTIONS) {
            if (config.contains(a)) {
                ordered.add(a);
            }
        }
        final ContentResolver resolver = getContentResolver();
        Settings.Secure.putString(resolver, POWER_MENU_ACTIONS, TextUtils.join("|", ordered));
    }

    private void updatePreferences() {
        final UserInfo currentUser = mUserManager.getUserInfo(UserHandle.myUserId());
        final boolean developmentSettings = Settings.Global.getInt(getContentResolver(),
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1;
        final boolean bugReport = Settings.Global.getInt(getContentResolver(),
                Settings.Global.BUGREPORT_IN_POWER_MENU, 0) == 1;
        final boolean isMainUser = currentUser == null || currentUser.isMain();
        mBugReportPref.setEnabled(developmentSettings && isMainUser);
        if (!developmentSettings) {
            mBugReportPref.setChecked(false);
            mBugReportPref.setSummary(R.string.power_menu_bug_report_devoptions_unavailable);
        } else if (!isMainUser) {
            mBugReportPref.setChecked(false);
            mBugReportPref.setSummary(R.string.power_menu_bug_report_unavailable_for_user);
        } else {
            mBugReportPref.setChecked(bugReport);
            mBugReportPref.setSummary(null);
        }
        if (mEmergencyPref != null) {
            mEmergencyPref.setSummary(mForceEmergCheck
                    ? getString(R.string.power_menu_emergency_affordance_enabled) : null);
        }
    }
}
