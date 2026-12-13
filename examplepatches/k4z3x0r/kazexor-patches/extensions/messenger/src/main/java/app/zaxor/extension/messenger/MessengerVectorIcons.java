/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;

import java.util.Locale;

/**
 * Pure Canvas-drawn vector outline icons + custom flagship Messenger X0R squircle logo.
 * Resolution-independent across 320-640dpi, zero external APK resources, auto-dimmed when disabled.
 */
final class MessengerVectorIcons {
    private MessengerVectorIcons() {}

    static final int BACK = 1;
    static final int SEARCH = 2;
    static final int CLOSE = 3;
    static final int MENU_LIST = 4;
    static final int CATEGORIES = 5;
    static final int PAUSE = 6;
    static final int CHEVRON_RIGHT = 7;
    static final int CHEVRON_DOWN = 8;
    static final int SHIELD = 9;
    static final int EYE_OFF = 10;
    static final int SPARKLES = 11;
    static final int INBOX = 12;
    static final int CAMERA = 13;
    static final int CHAT = 14;
    static final int PALETTE = 15;
    static final int NETWORK = 16;
    static final int SLIDERS = 17;
    static final int LOCK = 18;
    static final int PHONE = 19;
    static final int BELL = 20;
    static final int CLOCK = 21;
    static final int DOWNLOAD = 22;
    static final int SUN_MOON = 23;
    static final int GLOBE = 24;
    static final int HISTORY = 25;
    static final int REFRESH = 26;
    static final int INFO = 27;
    static final int TRASH = 28;
    static final int USER = 29;
    static final int LINK = 30;
    static final int TAB_BAR = 31;
    static final int STORIES = 32;
    static final int WRENCH = 33;
    static final int DEVICE = 34;
    static final int HOME_BENTO = 35;
    static final int BOLT = 36;
    static final int SUN = 37;
    static final int VAULT = 38;
    static final int UPLOAD = 39;
    static final int PLAY = 40;
    static final int DOUBLE_CHECK_OFF = 41;
    static final int TYPING_OFF = 42;
    static final int PRESENCE_OFF = 43;
    static final int HEX_COG = 44;

    static Drawable icon(Context ctx, int kind, int color) {
        return new VectorGlyphDrawable(ctx, kind, color);
    }

    static Drawable chevron(int color, float strokePx, int direction) {
        return new ChevronDrawable(color, strokePx, direction);
    }

    static Drawable createLogoDrawable(Context ctx) {
        return new LogoDrawable(ctx);
    }

    static int forSection(MessengerPatchFeature.Section section) {
        if (section == null) return SLIDERS;
        switch (section) {
            case PRIVACY: return SHIELD;
            case ADS_AI: return SPARKLES;
            case DECLUTTER: return INBOX;
            case MEDIA: return CAMERA;
            case CONVERSATIONS: return CHAT;
            case APPEARANCE: return PALETTE;
            case TRACKING: return NETWORK;
            case SETUP: return SLIDERS;
            default: return SLIDERS;
        }
    }

    static int forFeature(MessengerPatchFeature f) {
        if (f == null) return SLIDERS;
        String id = f.id.toLowerCase(Locale.ROOT);
        if (id.contains("call") || id.contains("ring") && id.contains("call")) return PHONE;
        if (id.contains("delivery")) return DOUBLE_CHECK_OFF;
        if (id.contains("typing")) return TYPING_OFF;
        if (id.contains("offline")) return PRESENCE_OFF;
        if (id.contains("anonymous") && id.contains("stor")) return STORIES;
        if (id.contains("read_receipt") || id.contains("anonymous") || id.contains("ghost")) return EYE_OFF;
        if (id.contains("lock") || id.contains("secure") || id.contains("screenshot") || id.contains("passkey")) return LOCK;
        if (id.contains("recalled") || id.contains("log") || id.contains("unsent") || id.contains("deleted")) return HISTORY;
        if (id.contains("popups") || id.contains("quiet") || id.contains("notif") || id.contains("badge") || id.contains("sound")) return BELL;
        if (id.contains("clone") || id.contains("spoof") || id.contains("install") || id.contains("trust") || id.contains("gms")) return SHIELD;
        if (id.contains("android_auto") || id.contains("car")) return CHAT;
        if (id.contains("open_settings") || id.contains("menu_item")) return MENU_LIST;
        if (id.contains("schedul") || id.contains("date") || id.contains("timer")) return CLOCK;
        if (id.contains("save") || id.contains("download") || id.contains("voice")) return DOWNLOAD;
        if (id.contains("quicksnap") || id.contains("camera") || id.contains("gallery")
                || id.contains("photo") || id.contains("video") || id.contains("media")) return CAMERA;
        if (id.contains("story") || id.contains("stories")) return STORIES;
        if (id.contains("tab") || id.contains("nav")) return TAB_BAR;
        if (id.contains("link") || id.contains("browser") || id.contains("url") || id.contains("tracking_param")) return LINK;
        if (id.contains("friend") || id.contains("people") || id.contains("contact") || id.contains("profile") || id.contains("avatar")) return USER;
        if (id.contains("ai") || id.contains("ad") || id.contains("sponsor") || id.contains("promo")) return SPARKLES;
        if (id.contains("theme") || id.contains("amoled") || id.contains("font") || id.contains("glass")
                || id.contains("material") || id.contains("color") || id.contains("refresh")) return PALETTE;
        if (id.contains("mqtt") || id.contains("telemetry") || id.contains("analytics") || id.contains("metric")) return NETWORK;
        if (id.contains("search")) return SEARCH;
        return forSection(f.section);
    }

    /** Crisp 24x24 viewport outline vector drawable. */
    private static final class VectorGlyphDrawable extends Drawable {
        private final int kind;
        private final int baseColor;
        private final ColorStateList colors;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF oval = new RectF();
        private final int intrinsicPx;

        VectorGlyphDrawable(Context ctx, int kind, int color) {
            this.kind = kind;
            this.baseColor = color;
            this.colors = MessengerSettingsUi.dimmedWhenDisabled(color);
            float d = ctx.getResources().getDisplayMetrics().density;
            this.intrinsicPx = Math.round(24f * d);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(color);
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(color);
        }

        @Override public int getIntrinsicWidth() { return intrinsicPx; }
        @Override public int getIntrinsicHeight() { return intrinsicPx; }
        @Override public boolean isAutoMirrored() { return kind == BACK || kind == CHEVRON_RIGHT; }
        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            int next = colors.getColorForState(state, baseColor);
            if (next == paint.getColor()) return false;
            paint.setColor(next);
            fillPaint.setColor(next);
            invalidateSelf();
            return true;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float size = Math.min(b.width(), b.height());
            float ox = b.left + (b.width() - size) * 0.5f;
            float oy = b.top + (b.height() - size) * 0.5f;
            float s = size / 24f;
            paint.setStrokeWidth(Math.max(1.5f, 1.85f * s));

            canvas.save();
            canvas.translate(ox, oy);
            if (isAutoMirrored() && getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
                canvas.translate(size, 0f);
                canvas.scale(-1f, 1f);
            }
            path.rewind();

            switch (kind) {
                case BACK:
                    path.moveTo(19f * s, 12f * s);
                    path.lineTo(5f * s, 12f * s);
                    path.moveTo(11f * s, 6f * s);
                    path.lineTo(5f * s, 12f * s);
                    path.lineTo(11f * s, 18f * s);
                    canvas.drawPath(path, paint);
                    break;

                case SEARCH:
                    canvas.drawCircle(10.5f * s, 10.5f * s, 6.2f * s, paint);
                    path.moveTo(15.2f * s, 15.2f * s);
                    path.lineTo(20f * s, 20f * s);
                    canvas.drawPath(path, paint);
                    break;

                case CLOSE:
                    path.moveTo(6f * s, 6f * s);
                    path.lineTo(18f * s, 18f * s);
                    path.moveTo(18f * s, 6f * s);
                    path.lineTo(6f * s, 18f * s);
                    canvas.drawPath(path, paint);
                    break;

                case MENU_LIST:
                    path.moveTo(4f * s, 7f * s); path.lineTo(20f * s, 7f * s);
                    path.moveTo(4f * s, 12f * s); path.lineTo(20f * s, 12f * s);
                    path.moveTo(4f * s, 17f * s); path.lineTo(20f * s, 17f * s);
                    canvas.drawPath(path, paint);
                    break;

                case CATEGORIES:
                    oval.set(4f * s, 4f * s, 20f * s, 10.5f * s);
                    canvas.drawRoundRect(oval, 2f * s, 2f * s, paint);
                    oval.set(4f * s, 13.5f * s, 20f * s, 20f * s);
                    canvas.drawRoundRect(oval, 2f * s, 2f * s, paint);
                    break;

                case PAUSE:
                    canvas.drawCircle(12f * s, 12f * s, 9f * s, paint);
                    path.moveTo(9.8f * s, 8.8f * s); path.lineTo(9.8f * s, 15.2f * s);
                    path.moveTo(14.2f * s, 8.8f * s); path.lineTo(14.2f * s, 15.2f * s);
                    canvas.drawPath(path, paint);
                    break;

                case CHEVRON_RIGHT:
                    path.moveTo(9.5f * s, 6.5f * s);
                    path.lineTo(15f * s, 12f * s);
                    path.lineTo(9.5f * s, 17.5f * s);
                    canvas.drawPath(path, paint);
                    break;

                case CHEVRON_DOWN:
                    path.moveTo(6.5f * s, 9.5f * s);
                    path.lineTo(12f * s, 15f * s);
                    path.lineTo(17.5f * s, 9.5f * s);
                    canvas.drawPath(path, paint);
                    break;

                case SHIELD:
                    path.moveTo(12f * s, 3f * s);
                    path.lineTo(19f * s, 6f * s);
                    path.lineTo(19f * s, 11.5f * s);
                    path.cubicTo(19f * s, 16.2f * s, 15.8f * s, 19.6f * s, 12f * s, 21f * s);
                    path.cubicTo(8.2f * s, 19.6f * s, 5f * s, 16.2f * s, 5f * s, 11.5f * s);
                    path.lineTo(5f * s, 6f * s);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;

                case EYE_OFF:
                    path.moveTo(3f * s, 12f * s);
                    path.quadTo(12f * s, 4.5f * s, 21f * s, 12f * s);
                    path.quadTo(12f * s, 19.5f * s, 3f * s, 12f * s);
                    canvas.drawPath(path, paint);
                    canvas.drawCircle(12f * s, 12f * s, 2.7f * s, paint);
                    path.rewind();
                    path.moveTo(4f * s, 4f * s);
                    path.lineTo(20f * s, 20f * s);
                    canvas.drawPath(path, paint);
                    break;

                case SPARKLES:
                    path.moveTo(12f * s, 3f * s);
                    path.quadTo(12.8f * s, 11.2f * s, 21f * s, 12f * s);
                    path.quadTo(12.8f * s, 12.8f * s, 12f * s, 21f * s);
                    path.quadTo(11.2f * s, 12.8f * s, 3f * s, 12f * s);
                    path.quadTo(11.2f * s, 11.2f * s, 12f * s, 3f * s);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;

                case INBOX:
                    oval.set(4f * s, 4.5f * s, 20f * s, 19.5f * s);
                    canvas.drawRoundRect(oval, 2.5f * s, 2.5f * s, paint);
                    path.moveTo(4f * s, 13.5f * s);
                    path.lineTo(8.5f * s, 13.5f * s);
                    path.lineTo(10f * s, 15.8f * s);
                    path.lineTo(14f * s, 15.8f * s);
                    path.lineTo(15.5f * s, 13.5f * s);
                    path.lineTo(20f * s, 13.5f * s);
                    canvas.drawPath(path, paint);
                    break;

                case CAMERA:
                    oval.set(3.5f * s, 7f * s, 20.5f * s, 19.5f * s);
                    canvas.drawRoundRect(oval, 2.5f * s, 2.5f * s, paint);
                    path.moveTo(8f * s, 7f * s);
                    path.lineTo(9.4f * s, 4.8f * s);
                    path.lineTo(14.6f * s, 4.8f * s);
                    path.lineTo(16f * s, 7f * s);
                    canvas.drawPath(path, paint);
                    canvas.drawCircle(12f * s, 13.2f * s, 3.2f * s, paint);
                    break;

                case CHAT:
                    oval.set(4f * s, 4.5f * s, 20f * s, 17f * s);
                    canvas.drawRoundRect(oval, 3f * s, 3f * s, paint);
                    path.moveTo(8f * s, 17f * s);
                    path.lineTo(6f * s, 20.5f * s);
                    path.lineTo(11.5f * s, 17f * s);
                    canvas.drawPath(path, paint);
                    break;

                case PALETTE:
                    oval.set(3.5f * s, 3.5f * s, 20.5f * s, 20.5f * s);
                    canvas.drawArc(oval, 105f, 305f, false, paint);
                    path.moveTo(19.8f * s, 14.5f * s);
                    path.quadTo(15.5f * s, 14.5f * s, 15.2f * s, 17.5f * s);
                    path.quadTo(15f * s, 20.2f * s, 9.8f * s, 20.2f * s);
                    canvas.drawPath(path, paint);
                    canvas.drawCircle(8.5f * s, 10.5f * s, 1.15f * s, fillPaint);
                    canvas.drawCircle(11.8f * s, 7.6f * s, 1.15f * s, fillPaint);
                    canvas.drawCircle(15.6f * s, 9.6f * s, 1.15f * s, fillPaint);
                    break;

                case DEVICE:
                    oval.set(6.5f * s, 3.5f * s, 17.5f * s, 20.5f * s);
                    canvas.drawRoundRect(oval, 2.2f * s, 2.2f * s, paint);
                    path.moveTo(10.5f * s, 17.5f * s);
                    path.lineTo(13.5f * s, 17.5f * s);
                    canvas.drawPath(path, paint);
                    break;

                case HOME_BENTO:
                    oval.set(4f * s, 4f * s, 10.8f * s, 10.8f * s);
                    canvas.drawRoundRect(oval, 2f * s, 2f * s, paint);
                    oval.set(13.2f * s, 4f * s, 20f * s, 10.8f * s);
                    canvas.drawRoundRect(oval, 2f * s, 2f * s, paint);
                    oval.set(4f * s, 13.2f * s, 10.8f * s, 20f * s);
                    canvas.drawRoundRect(oval, 2f * s, 2f * s, paint);
                    oval.set(13.2f * s, 13.2f * s, 20f * s, 20f * s);
                    canvas.drawRoundRect(oval, 2f * s, 2f * s, paint);
                    break;

                case BOLT:
                    path.moveTo(13.2f * s, 3.5f * s);
                    path.lineTo(5.8f * s, 13.2f * s);
                    path.lineTo(11.6f * s, 13.2f * s);
                    path.lineTo(10.8f * s, 20.5f * s);
                    path.lineTo(18.2f * s, 10.8f * s);
                    path.lineTo(12.4f * s, 10.8f * s);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;

                case SUN:
                    canvas.drawCircle(12f * s, 12f * s, 4.2f * s, paint);
                    for (int a = 0; a < 360; a += 45) {
                        double rad = Math.toRadians(a);
                        path.moveTo((12f + (float) (Math.cos(rad) * 6.8)) * s, (12f + (float) (Math.sin(rad) * 6.8)) * s);
                        path.lineTo((12f + (float) (Math.cos(rad) * 9.0)) * s, (12f + (float) (Math.sin(rad) * 9.0)) * s);
                    }
                    canvas.drawPath(path, paint);
                    break;

                case VAULT:
                    oval.set(3.5f * s, 5f * s, 20.5f * s, 19.5f * s);
                    canvas.drawRoundRect(oval, 2.5f * s, 2.5f * s, paint);
                    path.moveTo(3.5f * s, 9.8f * s);
                    path.lineTo(20.5f * s, 9.8f * s);
                    path.moveTo(9.5f * s, 13.8f * s);
                    path.lineTo(14.5f * s, 13.8f * s);
                    canvas.drawPath(path, paint);
                    break;

                case UPLOAD:
                    path.moveTo(12f * s, 15.2f * s); path.lineTo(12f * s, 4.8f * s);
                    path.moveTo(8f * s, 8.8f * s); path.lineTo(12f * s, 4.8f * s); path.lineTo(16f * s, 8.8f * s);
                    path.moveTo(5f * s, 19f * s); path.lineTo(19f * s, 19f * s);
                    canvas.drawPath(path, paint);
                    break;

                case PLAY:
                    path.moveTo(8.5f * s, 5.5f * s);
                    path.lineTo(18.5f * s, 12f * s);
                    path.lineTo(8.5f * s, 18.5f * s);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;

                case DOUBLE_CHECK_OFF:
                    path.moveTo(3.5f * s, 12.8f * s);
                    path.lineTo(7.2f * s, 16.5f * s);
                    path.lineTo(14.5f * s, 8.2f * s);
                    path.moveTo(11.5f * s, 16.5f * s);
                    path.lineTo(19.8f * s, 7.5f * s);
                    path.moveTo(4f * s, 4.5f * s);
                    path.lineTo(20f * s, 19.5f * s);
                    canvas.drawPath(path, paint);
                    break;

                case TYPING_OFF:
                    oval.set(3.8f * s, 5f * s, 20.2f * s, 16.8f * s);
                    canvas.drawRoundRect(oval, 3f * s, 3f * s, paint);
                    canvas.drawCircle(9f * s, 11f * s, 1.15f * s, fillPaint);
                    canvas.drawCircle(12f * s, 11f * s, 1.15f * s, fillPaint);
                    canvas.drawCircle(15f * s, 11f * s, 1.15f * s, fillPaint);
                    path.moveTo(4.2f * s, 4.2f * s);
                    path.lineTo(19.8f * s, 19.8f * s);
                    canvas.drawPath(path, paint);
                    break;

                case PRESENCE_OFF:
                    canvas.drawCircle(12f * s, 12f * s, 4.5f * s, paint);
                    oval.set(4.5f * s, 4.5f * s, 19.5f * s, 19.5f * s);
                    canvas.drawArc(oval, -35f, 110f, false, paint);
                    canvas.drawArc(oval, 145f, 110f, false, paint);
                    path.moveTo(4.5f * s, 4.5f * s);
                    path.lineTo(19.5f * s, 19.5f * s);
                    canvas.drawPath(path, paint);
                    break;

                case HEX_COG:
                    // Crisp hexagonal nut + inner ring — unmistakably "System/Settings" (never looks like a Sun)
                    path.moveTo(12f * s, 3.2f * s);
                    path.lineTo(19.6f * s, 7.6f * s);
                    path.lineTo(19.6f * s, 16.4f * s);
                    path.lineTo(12f * s, 20.8f * s);
                    path.lineTo(4.4f * s, 16.4f * s);
                    path.lineTo(4.4f * s, 7.6f * s);
                    path.close();
                    canvas.drawPath(path, paint);
                    canvas.drawCircle(12f * s, 12f * s, 3.3f * s, paint);
                    break;

                case NETWORK:
                    canvas.drawCircle(12f * s, 12f * s, 8.5f * s, paint);
                    oval.set(8.2f * s, 3.5f * s, 15.8f * s, 20.5f * s);
                    canvas.drawOval(oval, paint);
                    path.moveTo(4f * s, 12f * s); path.lineTo(20f * s, 12f * s);
                    canvas.drawPath(path, paint);
                    break;

                case SLIDERS:
                    path.moveTo(4f * s, 7f * s); path.lineTo(20f * s, 7f * s);
                    path.moveTo(4f * s, 12f * s); path.lineTo(20f * s, 12f * s);
                    path.moveTo(4f * s, 17f * s); path.lineTo(20f * s, 17f * s);
                    canvas.drawPath(path, paint);
                    canvas.drawCircle(9f * s, 7f * s, 2f * s, fillPaint);
                    canvas.drawCircle(15.5f * s, 12f * s, 2f * s, fillPaint);
                    canvas.drawCircle(10.5f * s, 17f * s, 2f * s, fillPaint);
                    break;

                case LOCK:
                    oval.set(5.5f * s, 10.5f * s, 18.5f * s, 20f * s);
                    canvas.drawRoundRect(oval, 2.2f * s, 2.2f * s, paint);
                    oval.set(8.5f * s, 4.5f * s, 15.5f * s, 13.5f * s);
                    canvas.drawArc(oval, 180f, 180f, false, paint);
                    canvas.drawCircle(12f * s, 15.2f * s, 1.2f * s, fillPaint);
                    break;

                case PHONE:
                    path.moveTo(6.5f * s, 4.5f * s);
                    path.lineTo(9.5f * s, 4.5f * s);
                    path.lineTo(10.8f * s, 8.8f * s);
                    path.lineTo(8.5f * s, 10.5f * s);
                    path.quadTo(10.2f * s, 13.8f * s, 13.5f * s, 15.5f * s);
                    path.lineTo(15.2f * s, 13.2f * s);
                    path.lineTo(19.5f * s, 14.5f * s);
                    path.lineTo(19.5f * s, 17.5f * s);
                    path.quadTo(19.5f * s, 19.5f * s, 17f * s, 19.5f * s);
                    path.quadTo(6.5f * s, 18f * s, 4.5f * s, 7f * s);
                    path.quadTo(4.5f * s, 4.5f * s, 6.5f * s, 4.5f * s);
                    canvas.drawPath(path, paint);
                    break;

                case BELL:
                    path.moveTo(6f * s, 16f * s);
                    path.lineTo(18f * s, 16f * s);
                    path.lineTo(16.8f * s, 14f * s);
                    path.lineTo(16.8f * s, 10f * s);
                    oval.set(7.2f * s, 5.2f * s, 16.8f * s, 14.8f * s);
                    path.arcTo(oval, 0f, -180f, false);
                    path.lineTo(7.2f * s, 14f * s);
                    path.close();
                    canvas.drawPath(path, paint);
                    path.rewind();
                    path.moveTo(10.2f * s, 18.8f * s);
                    path.quadTo(12f * s, 20.5f * s, 13.8f * s, 18.8f * s);
                    canvas.drawPath(path, paint);
                    break;

                case CLOCK:
                    canvas.drawCircle(12f * s, 12f * s, 8.5f * s, paint);
                    path.moveTo(12f * s, 7.2f * s);
                    path.lineTo(12f * s, 12.2f * s);
                    path.lineTo(15.8f * s, 14.2f * s);
                    canvas.drawPath(path, paint);
                    break;

                case DOWNLOAD:
                    path.moveTo(12f * s, 4.5f * s); path.lineTo(12f * s, 15f * s);
                    path.moveTo(8f * s, 11.2f * s); path.lineTo(12f * s, 15.2f * s); path.lineTo(16f * s, 11.2f * s);
                    path.moveTo(5f * s, 19f * s); path.lineTo(19f * s, 19f * s);
                    canvas.drawPath(path, paint);
                    break;

                case SUN_MOON:
                    path.moveTo(15.5f * s, 4.8f * s);
                    path.cubicTo(9.5f * s, 4.5f * s, 5.2f * s, 9.2f * s, 5.8f * s, 14.8f * s);
                    path.cubicTo(6.4f * s, 19.6f * s, 12.2f * s, 21.5f * s, 17.5f * s, 18.5f * s);
                    path.cubicTo(12.8f * s, 18.2f * s, 10.6f * s, 14f * s, 11.6f * s, 9.5f * s);
                    path.cubicTo(12.2f * s, 7f * s, 13.8f * s, 5.5f * s, 15.5f * s, 4.8f * s);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;

                case GLOBE:
                    canvas.drawCircle(12f * s, 12f * s, 8.5f * s, paint);
                    path.moveTo(3.8f * s, 12f * s); path.lineTo(20.2f * s, 12f * s);
                    path.moveTo(12f * s, 3.5f * s); path.lineTo(12f * s, 20.5f * s);
                    canvas.drawPath(path, paint);
                    oval.set(7.8f * s, 3.8f * s, 16.2f * s, 20.2f * s);
                    canvas.drawOval(oval, paint);
                    break;

                case HISTORY:
                    oval.set(4.5f * s, 4.5f * s, 19.5f * s, 19.5f * s);
                    canvas.drawArc(oval, -60f, 300f, false, paint);
                    path.moveTo(5f * s, 5.5f * s);
                    path.lineTo(5f * s, 9.5f * s);
                    path.lineTo(9f * s, 9.5f * s);
                    path.moveTo(12f * s, 8.2f * s);
                    path.lineTo(12f * s, 12.2f * s);
                    path.lineTo(15f * s, 14f * s);
                    canvas.drawPath(path, paint);
                    break;

                case REFRESH:
                    oval.set(4.5f * s, 4.5f * s, 19.5f * s, 19.5f * s);
                    canvas.drawArc(oval, 35f, 290f, false, paint);
                    path.moveTo(16f * s, 4.5f * s);
                    path.lineTo(19.5f * s, 5.5f * s);
                    path.lineTo(18.5f * s, 9.2f * s);
                    canvas.drawPath(path, paint);
                    break;

                case INFO:
                    canvas.drawCircle(12f * s, 12f * s, 8.5f * s, paint);
                    canvas.drawCircle(12f * s, 8.2f * s, 1.1f * s, fillPaint);
                    path.moveTo(12f * s, 11.2f * s); path.lineTo(12f * s, 16.5f * s);
                    canvas.drawPath(path, paint);
                    break;

                case TRASH:
                    path.moveTo(5f * s, 7f * s); path.lineTo(19f * s, 7f * s);
                    path.moveTo(9f * s, 7f * s); path.lineTo(9.8f * s, 4.8f * s);
                    path.lineTo(14.2f * s, 4.8f * s); path.lineTo(15f * s, 7f * s);
                    path.moveTo(7f * s, 7f * s); path.lineTo(8f * s, 19.5f * s);
                    path.lineTo(16f * s, 19.5f * s); path.lineTo(17f * s, 7f * s);
                    canvas.drawPath(path, paint);
                    break;

                case USER:
                    canvas.drawCircle(12f * s, 8.5f * s, 3.6f * s, paint);
                    path.moveTo(5.2f * s, 19.5f * s);
                    path.cubicTo(5.5f * s, 15.2f * s, 8.5f * s, 14f * s, 12f * s, 14f * s);
                    path.cubicTo(15.5f * s, 14f * s, 18.5f * s, 15.2f * s, 18.8f * s, 19.5f * s);
                    canvas.drawPath(path, paint);
                    break;

                case LINK:
                    oval.set(3.5f * s, 9f * s, 13f * s, 15f * s);
                    canvas.drawRoundRect(oval, 3f * s, 3f * s, paint);
                    oval.set(11f * s, 9f * s, 20.5f * s, 15f * s);
                    canvas.drawRoundRect(oval, 3f * s, 3f * s, paint);
                    break;

                case TAB_BAR:
                    oval.set(3.5f * s, 5f * s, 20.5f * s, 19f * s);
                    canvas.drawRoundRect(oval, 2.5f * s, 2.5f * s, paint);
                    path.moveTo(3.5f * s, 14.5f * s); path.lineTo(20.5f * s, 14.5f * s);
                    canvas.drawPath(path, paint);
                    break;

                case STORIES:
                    canvas.drawCircle(12f * s, 12f * s, 8.5f * s, paint);
                    canvas.drawCircle(12f * s, 12f * s, 5.2f * s, paint);
                    break;

                case WRENCH:
                default:
                    canvas.drawCircle(12f * s, 12f * s, 4f * s, paint);
                    for (int a = 0; a < 360; a += 45) {
                        double rad = Math.toRadians(a);
                        float x1 = 12f + (float) (Math.cos(rad) * 6.2);
                        float y1 = 12f + (float) (Math.sin(rad) * 6.2);
                        float x2 = 12f + (float) (Math.cos(rad) * 8.6);
                        float y2 = 12f + (float) (Math.sin(rad) * 8.6);
                        path.moveTo(x1 * s, y1 * s);
                        path.lineTo(x2 * s, y2 * s);
                    }
                    canvas.drawPath(path, paint);
                    break;
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); fillPaint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); fillPaint.setColorFilter(cf); invalidateSelf(); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Crisp geometric chevron (right/up/down), mirrors automatically in RTL. */
    private static final class ChevronDrawable extends Drawable {
        private final int baseColor;
        private final int direction;
        private final ColorStateList colors;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        ChevronDrawable(int color, float strokePx, int direction) {
            this.baseColor = color;
            this.direction = direction;
            this.colors = MessengerSettingsUi.dimmedWhenDisabled(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokePx);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(color);
        }

        @Override public boolean isAutoMirrored() { return direction == 0; }
        @Override public boolean isStateful() { return true; }

        @Override
        protected boolean onStateChange(int[] state) {
            int next = colors.getColorForState(state, baseColor);
            if (next == paint.getColor()) return false;
            paint.setColor(next);
            invalidateSelf();
            return true;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float half = Math.min(b.width(), b.height()) * (direction == 0 ? 0.25f : 0.20f);
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            path.rewind();
            if (direction != 0) {
                float tip = half * 0.55f * direction;
                path.moveTo(cx - half, cy - tip);
                path.lineTo(cx, cy + tip);
                path.lineTo(cx + half, cy - tip);
            } else {
                float reach = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? -half * 0.55f : half * 0.55f;
                path.moveTo(cx - reach, cy - half);
                path.lineTo(cx + reach, cy);
                path.lineTo(cx - reach, cy + half);
            }
            canvas.drawPath(path, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); invalidateSelf(); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /**
     * Custom flagship Messenger X0R squircle badge: cached Messenger blue-to-cyan-to-indigo gradient,
     * subtle translucent rim, smooth white chat-bubble emblem with geometric X0R monogram & cyan bridge.
     */
    private static final class LogoDrawable extends Drawable {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint whitePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint xPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sparkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF bubbleOval = new RectF();
        private final Path tailPath = new Path();
        private final Path xPath = new Path();
        private final int sizePx;

        LogoDrawable(Context ctx) {
            float d = ctx.getResources().getDisplayMetrics().density;
            this.sizePx = Math.round(64f * d);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(1f, 1.25f * d));
            rimPaint.setColor(0x38FFFFFF);

            whitePaint.setStyle(Paint.Style.FILL);
            whitePaint.setColor(Color.WHITE);

            xPaint.setStyle(Paint.Style.STROKE);
            xPaint.setStrokeCap(Paint.Cap.ROUND);
            xPaint.setStrokeJoin(Paint.Join.ROUND);

            sparkPaint.setStyle(Paint.Style.FILL);
            sparkPaint.setColor(0xFF00C6FF);
        }

        @Override public int getIntrinsicWidth() { return sizePx; }
        @Override public int getIntrinsicHeight() { return sizePx; }

        @Override
        protected void onBoundsChange(Rect b) {
            super.onBoundsChange(b);
            if (b.isEmpty()) return;
            float w = b.width();
            float h = b.height();
            float s = Math.min(w, h);
            float ox = b.left + (w - s) * 0.5f;
            float oy = b.top + (h - s) * 0.5f;
            bgPaint.setShader(new LinearGradient(
                    ox, oy, ox + s, oy + s,
                    new int[]{0xFF00C6FF, 0xFF0866FF, 0xFF5B4DFF},
                    new float[]{0f, 0.52f, 1f},
                    Shader.TileMode.CLAMP));
            float cx = ox + s * 0.5f;
            float cy = oy + s * 0.47f;
            float rx = s * 0.30f;
            float ry = s * 0.27f;
            xPaint.setShader(new LinearGradient(
                    cx - rx, cy - ry, cx + rx, cy + ry,
                    new int[]{0xFF00A8FF, 0xFF0866FF, 0xFF5B4DFF},
                    null,
                    Shader.TileMode.CLAMP));
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float w = b.width();
            float h = b.height();
            float s = Math.min(w, h);
            float ox = b.left + (w - s) * 0.5f;
            float oy = b.top + (h - s) * 0.5f;

            rect.set(ox, oy, ox + s, oy + s);
            float radius = s * 0.25f;
            canvas.drawRoundRect(rect, radius, radius, bgPaint);

            // Subtle inner glass rim
            rect.inset(s * 0.015f, s * 0.015f);
            canvas.drawRoundRect(rect, radius * 0.96f, radius * 0.96f, rimPaint);

            // Smooth white Messenger chat bubble with curved tail
            float cx = ox + s * 0.5f;
            float cy = oy + s * 0.465f;
            float rx = s * 0.305f;
            float ry = s * 0.272f;
            bubbleOval.set(cx - rx, cy - ry, cx + rx, cy + ry);
            canvas.drawOval(bubbleOval, whitePaint);

            tailPath.rewind();
            tailPath.moveTo(cx - rx * 0.58f, cy + ry * 0.66f);
            tailPath.quadTo(cx - rx * 0.72f, cy + ry * 1.05f, cx - rx * 0.66f, cy + ry * 1.24f);
            tailPath.quadTo(cx - rx * 0.34f, cy + ry * 1.12f, cx - rx * 0.08f, cy + ry * 0.92f);
            tailPath.close();
            canvas.drawPath(tailPath, whitePaint);

            // Stylized interlocking X0R chevron-bolt mark (distinctive brand emblem, never reads as "cancel")
            xPaint.setStrokeWidth(s * 0.068f);
            float dx = s * 0.13f;
            float dy = s * 0.105f;
            xPath.rewind();
            // Left chevron '>'
            xPath.moveTo(cx - dx, cy - dy);
            xPath.lineTo(cx - s * 0.032f, cy);
            xPath.lineTo(cx - dx, cy + dy);
            // Right chevron '<'
            xPath.moveTo(cx + dx, cy - dy);
            xPath.lineTo(cx + s * 0.032f, cy);
            xPath.lineTo(cx + dx, cy + dy);
            canvas.drawPath(xPath, xPaint);

            // Center cyan precision bridge dot (the '0' spark in X0R)
            canvas.drawCircle(cx, cy, s * 0.036f, sparkPaint);
        }

        @Override public void setAlpha(int alpha) { bgPaint.setAlpha(alpha); whitePaint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter cf) { bgPaint.setColorFilter(cf); invalidateSelf(); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
