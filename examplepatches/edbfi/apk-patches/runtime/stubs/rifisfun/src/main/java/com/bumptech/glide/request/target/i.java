// SPDX-License-Identifier: AGPL-3.0-or-later
package com.bumptech.glide.request.target;

import android.graphics.drawable.Drawable;
import com.bumptech.glide.manager.m;
import r6.e;
import s6.b;

/** Compile-only shape of Glide's {@code Target}. */
public interface i<R> extends m {
    void onLoadStarted(Drawable placeholder);

    void onLoadFailed(Drawable placeholder);

    void onResourceReady(R resource, b<? super R> transition);

    void onLoadCleared(Drawable placeholder);

    void getSize(h ready);

    void removeCallback(h ready);

    void setRequest(e request);

    e getRequest();
}
