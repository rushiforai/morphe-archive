// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package com.onelouder.baconreader.imageutils;

import android.content.Context;

public class ImageHelper {
    public static boolean resolve(Context context, String url, String thumbnail, ImageHelperListener listener) {
        return false;
    }

    public enum ContentType {
        VIDEO
    }

    public static class ResolvedUrl {
        public final ContentType type = null;
        public final String url = null;
    }

    public abstract static class ImageHelperListener {
        public ImageHelperListener() {
        }

        public abstract void onCancel(String message);

        public void onQueued() {
        }

        public abstract void onResolved(ResolvedUrl resolved);
    }
}
