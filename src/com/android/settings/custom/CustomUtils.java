/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.custom;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.SystemProperties;
import android.view.Display;
import android.view.DisplayCutout;
import android.view.Surface;
import android.view.View;

/** Helpers shared by the pages ported from LineageParts. */
public final class CustomUtils {

    private CustomUtils() {}

    public static boolean isRtlMode(Resources res) {
        return res.getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
    }

    /** Whether the display has a cutout in the middle of its top edge. */
    public static boolean hasCenteredCutout(Context context) {
        final Display display = context.getDisplay();
        if (display == null) {
            return false;
        }
        final DisplayCutout cutout = display.getCutout();
        if (cutout == null) {
            return false;
        }
        final Point realSize = new Point();
        display.getRealSize(realSize);

        switch (display.getRotation()) {
            case Surface.ROTATION_0: {
                Rect rect = cutout.getBoundingRectTop();
                return !(rect.left <= 0 || rect.right >= realSize.x);
            }
            case Surface.ROTATION_90: {
                Rect rect = cutout.getBoundingRectLeft();
                return !(rect.top <= 0 || rect.bottom >= realSize.y);
            }
            case Surface.ROTATION_180: {
                Rect rect = cutout.getBoundingRectBottom();
                return !(rect.left <= 0 || rect.right >= realSize.x);
            }
            case Surface.ROTATION_270: {
                Rect rect = cutout.getBoundingRectRight();
                return !(rect.top <= 0 || rect.bottom >= realSize.y);
            }
        }
        return false;
    }

    /** Whether the device draws the battery ring around the front camera. */
    public static boolean isBatteryRingSupported() {
        return SystemProperties.getBoolean("ro.lineage.battery_ring.supported", false);
    }
}
