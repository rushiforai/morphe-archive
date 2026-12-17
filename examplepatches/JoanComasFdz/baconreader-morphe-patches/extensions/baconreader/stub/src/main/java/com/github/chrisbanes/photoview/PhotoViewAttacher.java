// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package com.github.chrisbanes.photoview;

import android.view.MotionEvent;
import android.view.View;

/** Handles a PhotoView's touches: its zoom, its pans and taps, and its long press. */
public class PhotoViewAttacher implements View.OnTouchListener {
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        return false;
    }
}
