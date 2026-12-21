/*
 * SPDX-FileCopyrightText: 2016 The CyanogenMod Project
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom.display;

import android.database.ContentObserver;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.provider.Settings;

import androidx.preference.CheckBoxPreference;
import androidx.preference.Preference;

import com.android.internal.view.RotationPolicy;
import com.android.settings.R;
import com.android.settings.custom.CustomDashboardFragment;
import com.android.settingslib.widget.MainSwitchPreference;

/**
 * Auto-rotate, lock screen rotation and the allowed rotation angles, as LineageParts
 * DisplayRotation. Settings.System "accelerometer_rotation_angles" (bitmask 1/2/4/8 for
 * 0/90/180/270 degrees, unset = all but 180, or all with config_allowAllRotations) and
 * "lockscreen_rotation".
 */
public class DisplayRotation extends CustomDashboardFragment {

    private static final String KEY_ACCELEROMETER = "accelerometer";
    private static final String KEY_LOCKSCREEN_ROTATION = "lockscreen_rotation";
    private static final String ROTATION_0_PREF = "display_rotation_0";
    private static final String ROTATION_90_PREF = "display_rotation_90";
    private static final String ROTATION_180_PREF = "display_rotation_180";
    private static final String ROTATION_270_PREF = "display_rotation_270";

    /** Settings.System.ACCELEROMETER_ROTATION_ANGLES */
    private static final String ACCELEROMETER_ROTATION_ANGLES = "accelerometer_rotation_angles";

    private static final int ROTATION_0_MODE = 1;
    private static final int ROTATION_90_MODE = 2;
    private static final int ROTATION_180_MODE = 4;
    private static final int ROTATION_270_MODE = 8;

    private MainSwitchPreference mAccelerometer;
    private CheckBoxPreference mRotation0Pref;
    private CheckBoxPreference mRotation90Pref;
    private CheckBoxPreference mRotation180Pref;
    private CheckBoxPreference mRotation270Pref;

    private final ContentObserver mObserver = new ContentObserver(
            new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
            updateAccelerometerRotationSwitch();
        }
    };

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.custom_display_rotation;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAccelerometer = findPreference(KEY_ACCELEROMETER);
        mAccelerometer.addOnSwitchChangeListener((switchView, isChecked) ->
                RotationPolicy.setRotationLockForAccessibility(requireContext(), !isChecked,
                        /* caller= */ "DisplayRotation"));

        if (!getResources().getBoolean(
                com.android.internal.R.bool.config_enableLockScreenRotation)) {
            findPreference(KEY_LOCKSCREEN_ROTATION).setVisible(false);
        }

        mRotation0Pref = findPreference(ROTATION_0_PREF);
        mRotation90Pref = findPreference(ROTATION_90_PREF);
        mRotation180Pref = findPreference(ROTATION_180_PREF);
        mRotation270Pref = findPreference(ROTATION_270_PREF);

        final boolean allowAllRotations = getResources().getBoolean(
                com.android.internal.R.bool.config_allowAllRotations);
        // As RotationPolicy.isRotationAllowed() when the setting is unset
        final int defaultMode = allowAllRotations
                ? ROTATION_0_MODE | ROTATION_90_MODE | ROTATION_180_MODE | ROTATION_270_MODE
                : ROTATION_0_MODE | ROTATION_90_MODE | ROTATION_270_MODE;
        int mode = Settings.System.getIntForUser(getContentResolver(),
                ACCELEROMETER_ROTATION_ANGLES, -1, UserHandle.USER_CURRENT);
        if (mode < 0) {
            mode = defaultMode;
        }

        mRotation0Pref.setChecked((mode & ROTATION_0_MODE) != 0);
        mRotation90Pref.setChecked((mode & ROTATION_90_MODE) != 0);
        mRotation180Pref.setChecked((mode & ROTATION_180_MODE) != 0);
        mRotation270Pref.setChecked((mode & ROTATION_270_MODE) != 0);
    }

    @Override
    public void onStart() {
        super.onStart();
        getContentResolver().registerContentObserver(
                Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION), false,
                mObserver);
    }

    @Override
    public void onStop() {
        getContentResolver().unregisterContentObserver(mObserver);
        super.onStop();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateAccelerometerRotationSwitch();
    }

    private void updateAccelerometerRotationSwitch() {
        mAccelerometer.setChecked(!RotationPolicy.isRotationLocked(requireContext()));
    }

    private int getRotationBitmask() {
        int mode = 0;
        if (mRotation0Pref.isChecked()) {
            mode |= ROTATION_0_MODE;
        }
        if (mRotation90Pref.isChecked()) {
            mode |= ROTATION_90_MODE;
        }
        if (mRotation180Pref.isChecked()) {
            mode |= ROTATION_180_MODE;
        }
        if (mRotation270Pref.isChecked()) {
            mode |= ROTATION_270_MODE;
        }
        return mode;
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        if (preference == mRotation0Pref || preference == mRotation90Pref
                || preference == mRotation180Pref || preference == mRotation270Pref) {
            int mode = getRotationBitmask();
            if (mode == 0) {
                mode |= ROTATION_0_MODE;
                mRotation0Pref.setChecked(true);
            }
            Settings.System.putIntForUser(getContentResolver(),
                    ACCELEROMETER_ROTATION_ANGLES, mode, UserHandle.USER_CURRENT);
            return true;
        }
        return super.onPreferenceTreeClick(preference);
    }
}
