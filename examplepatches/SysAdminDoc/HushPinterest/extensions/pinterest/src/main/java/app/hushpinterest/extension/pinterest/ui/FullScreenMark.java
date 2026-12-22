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
 * Four drawn corners on a dark disc, the usual mark for full screen, sized and painted like the pin
 * page arrows beside it (#48). A plain one leaves the disc out and gives the corners a soft shadow,
 * the way a plain arrow does.
 */
final class FullScreenMark extends View {
    private final Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint corners = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float density;
    private boolean plain;

    FullScreenMark(Context context, float density) {
        super(context);
        this.density = density;
        disc.setColor(0x99000000);
        corners.setColor(Color.WHITE);
        corners.setStyle(Paint.Style.STROKE);
        corners.setStrokeWidth(2.5f * density);
        corners.setStrokeCap(Paint.Cap.ROUND);
        corners.setStrokeJoin(Paint.Join.ROUND);
        setClickable(true);
        setFocusable(true);
    }

    /** Draws the corners alone, without their disc. */
    void setPlain(boolean plain) {
        if (this.plain == plain) return;
        this.plain = plain;
        if (plain) corners.setShadowLayer(3f * density, 0, 0, 0xCC000000);
        else corners.clearShadowLayer();
        invalidate();
    }

    boolean plain() {
        return plain;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight(), r = Math.min(w, h) / 2;
        if (!plain) canvas.drawCircle(w / 2, h / 2, r, disc);
        float reach = r * (plain ? 0.5f : 0.38f), arm = reach * 0.5f;
        path.reset();
        for (int across = -1; across <= 1; across += 2) {
            for (int down = -1; down <= 1; down += 2) {
                float x = w / 2 + across * reach, y = h / 2 + down * reach;
                path.moveTo(x, y - down * arm);
                path.lineTo(x, y);
                path.lineTo(x - across * arm, y);
            }
        }
        canvas.drawPath(path, corners);
    }
}
