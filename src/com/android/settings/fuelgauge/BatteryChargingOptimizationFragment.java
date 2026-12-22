package com.android.settings.fuelgauge;

import android.content.Context;
import android.ext.power.BatteryChargeLimit;
import android.ext.settings.BoolSetting;
import android.icu.text.NumberFormat;
import android.os.RemoteException;
import android.util.Log;

import androidx.preference.PreferenceScreen;

import com.android.settings.R;
import com.android.settings.ext.BoolSettingFragment;
import com.android.settingslib.widget.FooterPreference;
import com.android.settingslib.widget.SliderPreference;
import com.google.android.settings.fuelgauge.GoogleBattery;

import vendor.google.google_battery.IGoogleBattery;

public class BatteryChargingOptimizationFragment extends BoolSettingFragment {
    private static final String TAG = "BatteryChargingOptimizationFragment";

    @Override
    protected boolean interceptMainSwitchChange(boolean newValue) {
        // block setting update if policy update fails
        return !applyLimit(newValue, BatteryChargeLimit.getLevel(requireContext()));
    }

    private static boolean applyLimit(boolean enabled, int level) {
        int policy = enabled && BatteryChargeLimit.isLongLifeLevel(level) ?
                IGoogleBattery.BatteryChargingPolicy.LONGLIFE :
                IGoogleBattery.BatteryChargingPolicy.DEFAULT;
        if (!setChargingPolicy(policy)) {
            return false;
        }
        BatteryChargeLimit.applyThresholds(enabled, level);
        return true;
    }

    /** Applies the limit that is stored in the settings, after they were changed elsewhere. */
    public static boolean applySavedLimit(Context ctx) {
        return BatteryChargeLimit.isGoogleDevice()
                && applyLimit(BatteryChargeLimit.getSetting().get(ctx),
                        BatteryChargeLimit.getLevel(ctx));
    }

    private SliderPreference levelSlider;

    @Override
    protected void addExtraPrefs(PreferenceScreen screen) {
        Context ctx = requireContext();
        if (!ctx.getResources().getBoolean(R.bool.config_show_charge_limit_level)) {
            return;
        }
        var slider = new SliderPreference(ctx);
        slider.setKey("battery_charge_limit_level");
        slider.setPersistent(false);
        slider.setTitle(R.string.charge_limit_level_title);
        slider.setMax(BatteryChargeLimit.MAX_LEVEL);
        slider.setMin(BatteryChargeLimit.MIN_LEVEL);
        slider.setSliderIncrement(BatteryChargeLimit.LEVEL_STEP);
        slider.setTickVisible(true);
        slider.setLabelFormater(value -> formatLevel(Math.round(value)));
        int current = BatteryChargeLimit.getLevel(ctx);
        slider.setValue(current);
        slider.setSummary(formatLevel(current));
        slider.setVisible(getSetting().get(ctx));
        slider.setOnPreferenceChangeListener((pref, newValue) -> {
            int level = (int) newValue;
            if (!applyLimit(getSetting().get(ctx), level)
                    || !BatteryChargeLimit.getLevelSetting().put(ctx, level)) {
                return false;
            }
            pref.setSummary(formatLevel(level));
            mainSwitch.setTitle(getMainSwitchTitle());
            footer.setTitle(getFooterText());
            return true;
        });
        screen.addPreference(slider);
        levelSlider = slider;
    }

    private static String formatLevel(int level) {
        return NumberFormat.getPercentInstance().format(level / 100f);
    }

    static boolean setChargingPolicy(int policy) {
        IGoogleBattery service = GoogleBattery.getService();
        if (service == null) {
            return false;
        }
        try {
            service.setChargingPolicy(policy);
            Log.d(TAG, "setChargingPolicy to " + policy);
            return true;
        } catch (RemoteException e) {
            Log.e(TAG, "", e);
            return false;
        }
    }

    @Override
    protected BoolSetting getSetting() {
        return BatteryChargeLimit.getSetting();
    }

    @Override
    protected CharSequence getTitle() {
        return getText(R.string.charging_optimization_title);
    }

    @Override
    protected CharSequence getMainSwitchTitle() {
        return requireContext().getString(
                R.string.charging_optimization_entry_summary_charge_limit,
                formatLevel(BatteryChargeLimit.getLevel(requireContext())));
    }

    @Override
    protected void onMainSwitchChanged(boolean state) {
        boolean enabled = getSetting().get(requireContext());
        footer.setVisible(enabled);
        if (levelSlider != null) {
            levelSlider.setVisible(enabled);
        }
    }

    private FooterPreference footer;

    private String getFooterText() {
        return requireContext().getString(
                R.string.charging_optimization_footer_message_charging_limit,
                formatLevel(BatteryChargeLimit.getLevel(requireContext())),
                formatLevel(100));
    }

    @Override
    protected FooterPreference makeFooterPref(FooterPreference.Builder builder) {
        builder.setTitle(getFooterText());

        FooterPreference pref = builder.build();
        pref.setVisible(getSetting().get(requireContext()));
        this.footer = pref;
        return pref;
    }
}
