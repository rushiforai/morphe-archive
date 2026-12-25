/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.ui.ZaloUi;

/** Chat-only optical finish. The overlay belongs to the glass underlay, below text and controls. */
public final class ChatGlassFinish extends Drawable implements View.OnLayoutChangeListener {
    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final boolean dark;
    private final float radiusLimit;

    ChatGlassFinish(boolean dark, float density, float radiusLimit) {
        this.dark = dark;
        this.radiusLimit = radiusLimit;
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Math.max(1f, density * .65f));
    }

    public static void install(View view, float limit) {
        if (view == null || LiquidGlassNav.isAndroid18M3Style(view.getContext())) return;
        float density = view.getResources().getDisplayMetrics().density;
        attachRim(view, ZaloUi.isDarkMode(view.getContext(), view), density, limit);
    }

    // View-thread only. The view owns the overlay; do not retain it through a drawable callback.
    private static final java.util.WeakHashMap<View, java.lang.ref.WeakReference<ChatGlassFinish>> INSTALLED =
        new java.util.WeakHashMap<>();

    /** Visual-only entry point; the caller controls when this surface gets a glass rim. */
    static ChatGlassFinish attachRim(View view, boolean dark, float density, float limit) {
        java.lang.ref.WeakReference<ChatGlassFinish> reference = INSTALLED.get(view);
        ChatGlassFinish existing = reference == null ? null : reference.get();
        if (existing != null) {
            if (existing.dark == dark && existing.radiusLimit == limit
                && existing.rim.getStrokeWidth() == Math.max(1f, density * .65f)) return existing;
            remove(view);
        }
        ChatGlassFinish finish = new ChatGlassFinish(dark, density, limit);
        view.getOverlay().add(finish);
        view.addOnLayoutChangeListener(finish);
        finish.setBounds(0, 0, view.getWidth(), view.getHeight());
        INSTALLED.put(view, new java.lang.ref.WeakReference<>(finish));
        ZaxorLog.i(Patch.CHAT_SCREEN_GLASS, "ChatGlassFinish", "chat rim attached");
        return finish;
    }

    static void remove(View view) {
        java.lang.ref.WeakReference<ChatGlassFinish> reference = INSTALLED.remove(view);
        ChatGlassFinish finish = reference == null ? null : reference.get();
        if (finish == null) return;
        view.removeOnLayoutChangeListener(finish);
        view.getOverlay().remove(finish);
    }

    @Override public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
        setBounds(0, 0, r - l, b - t);
    }

    @Override protected void onBoundsChange(Rect bounds) {
        rect.set(bounds);
        if (bounds.isEmpty()) return;
        float inset = rim.getStrokeWidth() * .5f;
        rect.inset(inset, inset);
        int[] colors = dark ? new int[]{0x70ffffff,0x30273142,0x8710151e,0x9c090d15,0x41465566,0x59d5e6ff}
            : new int[]{0xcbffffff,0x76ffffff,0x33c6d8e9,0x28afc8e4,0x58ffffff,0x8086a0bc};
        body.setShader(new LinearGradient(0,bounds.top,0,bounds.bottom,colors,
            new float[]{0f,.16f,.42f,.72f,.92f,1f},Shader.TileMode.CLAMP));
        rim.setShader(new LinearGradient(bounds.left,bounds.top,bounds.right,bounds.bottom,
            new int[]{0xf2ffffff,0x68ecf4ff, dark ? 0x42a3b8cf : 0x61758ba3,0xcde4efff},
            new float[]{0f,.26f,.63f,1f},Shader.TileMode.CLAMP));
    }

    @Override public void draw(Canvas canvas) {
        if (rect.isEmpty()) return;
        float radius = Math.min(radiusLimit, Math.min(rect.width(), rect.height()) / 2f);
        canvas.drawRoundRect(rect, radius, radius, body);
        canvas.drawRoundRect(rect, radius, radius, rim);
    }
    @Override public void setAlpha(int alpha) { body.setAlpha(alpha); rim.setAlpha(alpha); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter f) { body.setColorFilter(f); rim.setColorFilter(f); invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
