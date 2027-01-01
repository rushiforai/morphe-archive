/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.camera;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.os.Build;
import java.util.Map;
import java.util.WeakHashMap;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;

/**
 * Shows the chosen camera style on the review screen. Only the picture on screen changes: the
 * photo file stays as captured, and Locket's own writers apply the style when it is sent or saved.
 */
public final class LocketReviewFilter {

    private static final String TAG = "LocketReviewFilter";
    /** Same size the sent photo is graded at, so grain and sharpening look alike. */
    private static final int MAX_EDGE = 1080;

    private static final Map<Bitmap, Bitmap> GRADED = new WeakHashMap<>();
    private static String gradedStyle = "";

    private LocketReviewFilter() {}

    /** Hook: the picture given to the review screen. */
    public static Bitmap picture(Bitmap source) {
        try {
            return source == null || !isWanted() ? source : graded(source);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Photo shown without its style", error);
            return source;
        }
    }

    /** Hook: the camera frame ({@code Lw4c;}) shown until the picture is ready. */
    public static Object frame(Object source) {
        try {
            if (source == null || !isWanted()) {
                return source;
            }
            Bitmap bitmap = (Bitmap) LocketDraftReflect.readField(source, "a");
            Bitmap graded = graded(bitmap);
            if (graded == bitmap) {
                return source;
            }
            Matrix matrix = new Matrix((Matrix) LocketDraftReflect.readField(source, "b"));
            matrix.preScale(bitmap.getWidth() / (float) graded.getWidth(),
                    bitmap.getHeight() / (float) graded.getHeight());
            ReflectConstructor constructor = Reflect.constructor(source.getClass(), Bitmap.class, Matrix.class, int.class, int.class);
            return constructor.newInstance(graded, matrix, LocketDraftReflect.readField(source, "c"),
                    LocketDraftReflect.readField(source, "d"));
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Camera frame shown without its style", error);
            return source;
        }
    }

    private static boolean isWanted() {
        return LocketSettings.isCameraFilmStyleActive() && !LocketCaptureBridge.isVideoUnderReview();
    }

    private static synchronized Bitmap graded(Bitmap source) {
        String style = LocketSettings.getCameraFilmStyle();
        if (!style.equals(gradedStyle)) {
            GRADED.clear();
            gradedStyle = style;
        }
        Bitmap known = GRADED.get(source);
        if (known != null && !known.isRecycled()) {
            return known;
        }
        Bitmap input = source;
        if (Build.VERSION.SDK_INT >= 26 && source.getConfig() == Bitmap.Config.HARDWARE) {
            input = source.copy(Bitmap.Config.ARGB_8888, false);
        }
        int[] size = fit(input.getWidth(), input.getHeight(), MAX_EDGE);
        if (size[0] != input.getWidth() || size[1] != input.getHeight()) {
            input = Bitmap.createScaledBitmap(input, size[0], size[1], true);
        }
        Bitmap result = LocketSettings.applyCameraFilmStyle(input);
        if (result == input) {
            // Grading failed; it has been logged already.
            return source;
        }
        GRADED.put(source, result);
        return result;
    }

    static int[] fit(int width, int height, int maxEdge) {
        int edge = Math.max(width, height);
        if (edge <= maxEdge) {
            return new int[] {width, height};
        }
        return new int[] {Math.max(1, Math.round(width * (float) maxEdge / edge)),
                Math.max(1, Math.round(height * (float) maxEdge / edge))};
    }
}
