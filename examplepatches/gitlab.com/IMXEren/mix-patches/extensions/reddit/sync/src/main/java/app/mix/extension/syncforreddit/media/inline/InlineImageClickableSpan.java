/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.media.inline;

import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.text.style.UpdateAppearance;
import android.view.View;

/** Sync's CustomClickableSpan interface is added to this class when the patch applies. */
@SuppressWarnings("unused")
public final class InlineImageClickableSpan extends CharacterStyle implements UpdateAppearance {
    private final String url;
    private final String caption;

    public InlineImageClickableSpan(String url, String caption) {
        this.url = url;
        this.caption = caption;
    }

    public void onClick(View view) {
        InlineImageCaptionExtension.openImageWithCaption(view.getContext(), url, caption);
    }

    public void onLongClick(View view) {
        longClick(url, view);
    }

    public static void longClick(String url, View view) {
        throw new UnsupportedOperationException("Patched with Sync's link handler");
    }

    @Override
    public void updateDrawState(TextPaint paint) {
        paint.setColor(paint.linkColor);
    }
}
