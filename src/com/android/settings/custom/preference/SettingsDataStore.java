/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom.preference;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;

import androidx.annotation.Nullable;
import androidx.preference.PreferenceDataStore;

/**
 * Stores preference values directly in {@link Settings.System}, {@link Settings.Secure} or
 * {@link Settings.Global}, under the preference key. Booleans are stored as 1/0. Defaults are
 * never written: a setting that was never changed keeps using the default of its reader.
 */
public class SettingsDataStore extends PreferenceDataStore {

    public static final int SYSTEM = 0;
    public static final int SECURE = 1;
    public static final int GLOBAL = 2;

    private final ContentResolver mResolver;
    private final int mNamespace;

    public SettingsDataStore(Context context, int namespace) {
        mResolver = context.getContentResolver();
        mNamespace = namespace;
    }

    @Nullable
    private String get(String key) {
        switch (mNamespace) {
            case SECURE:
                return Settings.Secure.getString(mResolver, key);
            case GLOBAL:
                return Settings.Global.getString(mResolver, key);
            default:
                return Settings.System.getString(mResolver, key);
        }
    }

    private void put(String key, @Nullable String value) {
        switch (mNamespace) {
            case SECURE:
                Settings.Secure.putString(mResolver, key, value);
                break;
            case GLOBAL:
                Settings.Global.putString(mResolver, key, value);
                break;
            default:
                Settings.System.putString(mResolver, key, value);
                break;
        }
    }

    /** Whether the setting has a value of its own. */
    public boolean contains(String key) {
        return get(key) != null;
    }

    @Override
    public void putString(String key, @Nullable String value) {
        put(key, value);
    }

    @Override
    @Nullable
    public String getString(String key, @Nullable String defValue) {
        String value = get(key);
        return value != null ? value : defValue;
    }

    @Override
    public void putInt(String key, int value) {
        put(key, Integer.toString(value));
    }

    @Override
    public int getInt(String key, int defValue) {
        String value = get(key);
        if (value == null) {
            return defValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defValue;
        }
    }

    @Override
    public void putLong(String key, long value) {
        put(key, Long.toString(value));
    }

    @Override
    public long getLong(String key, long defValue) {
        String value = get(key);
        if (value == null) {
            return defValue;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return defValue;
        }
    }

    @Override
    public void putBoolean(String key, boolean value) {
        putInt(key, value ? 1 : 0);
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        return getInt(key, defValue ? 1 : 0) != 0;
    }
}
