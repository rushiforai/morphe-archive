/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/**
 * A drawn chevron on a dark disc, pointing the way its pin lies, mirrored right to left. View's
 * full-screen picture and a pin's own page both use it for their previous and next arrows (#48).
 */
public final class ArrowMark extends View {
    private final Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chevron = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final boolean forward;

    public ArrowMark(Context context, float density, boolean forward) {
        super(context);
        this.forward = forward;
        disc.setColor(0x99000000);
        chevron.setColor(Color.WHITE);
        chevron.setStyle(Paint.Style.STROKE);
        chevron.setStrokeWidth(2.5f * density);
        chevron.setStrokeCap(Paint.Cap.ROUND);
        chevron.setStrokeJoin(Paint.Join.ROUND);
        setClickable(true);
        setFocusable(true);
    }

    /** True when the chevron points left: the next pin in a right-to-left layout, or the previous one. */
    public boolean pointsLeft() {
        return forward == (getLayoutDirection() == View.LAYOUT_DIRECTION_RTL);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight(), r = Math.min(w, h) / 2;
        canvas.drawCircle(w / 2, h / 2, r, disc);
        float reach = r * 0.36f, tip = pointsLeft() ? -reach / 2 : reach / 2;
        path.reset();
        path.moveTo(w / 2 - tip, h / 2 - reach);
        path.lineTo(w / 2 + tip, h / 2);
        path.lineTo(w / 2 - tip, h / 2 + reach);
        canvas.drawPath(path, chevron);
    }
}
