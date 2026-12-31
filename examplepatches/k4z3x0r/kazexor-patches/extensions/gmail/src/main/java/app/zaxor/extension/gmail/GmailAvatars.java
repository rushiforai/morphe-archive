/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailAvatars.java
// Portions derived from https://github.com/bearinmindcat/morphe-patches (GPL-3.0): org.ungoogled.gmail.Avatars
// Modified by https://github.com/k4z3x0r/kazexor-patches
// Upgraded for Gmail X0R with live Settings toggle.

package app.zaxor.extension.gmail;

import android.graphics.Canvas;
import android.graphics.Paint;

@SuppressWarnings("unused")
public final class GmailAvatars {

    private GmailAvatars() {
    }

    /** Replaces Canvas.drawCircle in Gmail's sender picture drawable with rounded squares when enabled live. */
    public static void drawCircle(Canvas canvas, float cx, float cy, float radius, Paint paint) {
        if (canvas == null || paint == null) return;
        if (!GmailSettings.isActive(GmailPatchFeature.SQUARE_AVATARS)) {
            canvas.drawCircle(cx, cy, radius, paint);
            return;
        }
        float corner = radius * 0.14f;
        canvas.drawRoundRect(cx - radius, cy - radius, cx + radius, cy + radius, corner, corner, paint);
    }
}
