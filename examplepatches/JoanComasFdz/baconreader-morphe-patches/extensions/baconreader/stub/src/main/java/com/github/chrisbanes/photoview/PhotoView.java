// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package com.github.chrisbanes.photoview;

import android.content.Context;
import android.widget.ImageView;

/** PhotoView, the zoomable image view BaconReader bundles. */
public class PhotoView extends ImageView {
    public PhotoView(Context context) {
        super(context);
    }

    /** Handles the view's touches: it is the view's touch listener, and calls its long click listener. */
    public PhotoViewAttacher getAttacher() {
        return null;
    }

    /** Called on a one-finger fling while the image isn't zoomed in. */
    public void setOnSingleFlingListener(OnSingleFlingListener listener) {
    }
}
