/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.fuelgauge;

import android.content.Context;
import android.os.SystemProperties;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.core.TogglePreferenceController;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

/**
 * Slow (5V only) charging, the GrapheneOS replacement of the LineageHealth charging speed.
 * The device's init applies persist.sys.slow_charge to the charger; unset means slow, as the
 * kernel starts in 5V only mode. The charging speed QS tile writes the same property.
 */
public class SlowChargingPreferenceController extends TogglePreferenceController {

    static final String PROP_SLOW_CHARGE = "persist.sys.slow_charge";

    private static final String[] BACKUP_PROPS = {
            PROP_SLOW_CHARGE,
            SlowChargingCurrentPreferenceController.PROP_CURRENT_MA,
    };

    private Preference mCurrentPreference;

    public SlowChargingPreferenceController(Context context, String key) {
        super(context, key);
    }

    static boolean isSupported(Context context) {
        return context.getResources().getBoolean(R.bool.config_show_slow_charging);
    }

    static boolean isChargingSlowly() {
        return SystemProperties.getInt(PROP_SLOW_CHARGE, 1) == 1;
    }

    /** Returns the slow charging properties that are set, for the settings backup. */
    public static JSONObject save(Context context) throws JSONException {
        final JSONObject saved = new JSONObject();
        if (isSupported(context)) {
            for (String prop : BACKUP_PROPS) {
                final String value = SystemProperties.get(prop);
                if (!value.isEmpty()) {
                    saved.put(prop, value);
                }
            }
        }
        return saved;
    }

    /** Applies the properties from {@link #save}. Returns the number of changed ones. */
    public static int restore(Context context, @Nullable JSONObject saved) {
        if (saved == null || !isSupported(context)) {
            return 0;
        }
        int changed = 0;
        for (String prop : BACKUP_PROPS) {
            final String value = saved.optString(prop);
            final List<String> allowed = PROP_SLOW_CHARGE.equals(prop) ? List.of("0", "1")
                    : List.of(context.getResources().getStringArray(
                            R.array.slow_charging_current_values));
            // init writes the values to the charger, so only take the ones offered in Settings
            if (allowed.contains(value) && !value.equals(SystemProperties.get(prop))) {
                SystemProperties.set(prop, value);
                changed++;
            }
        }
        return changed;
    }

    @Override
    public int getAvailabilityStatus() {
        return isSupported(mContext) ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public void displayPreference(PreferenceScreen screen) {
        super.displayPreference(screen);
        mCurrentPreference = screen.findPreference(SlowChargingCurrentPreferenceController.KEY);
    }

    @Override
    public boolean isChecked() {
        return isChargingSlowly();
    }

    @Override
    public boolean setChecked(boolean isChecked) {
        SystemProperties.set(PROP_SLOW_CHARGE, isChecked ? "1" : "0");
        if (mCurrentPreference != null) {
            mCurrentPreference.setVisible(isChecked);
        }
        return true;
    }

    @Override
    public int getSliceHighlightMenuRes() {
        return R.string.menu_key_battery;
    }
}
