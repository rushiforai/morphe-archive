/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.ToggleButton;

import androidx.annotation.Nullable;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLock;

/**
 * A leaf on the chat list's top bar that turns {@link UltraLite} on and off with one tap (#138).
 * It follows the Ghost mode and read receipts buttons, drawn in the bar's icon color, filled while
 * the mode is on and an outline while it's off. Like them, it steps aside while the bar's search is
 * open and while HushTelegram is paused.
 */
public final class UltraLiteButton {
    private UltraLiteButton() {}

    static final String SHOWN = "ultra lite mode button added to the chat list";
    static final String SWITCHED = "ultra lite mode switched from the chat list";

    /** Called with the chat list's top bar right after {@link ReadsButton#attach}, whose checks it follows. */
    public static void attach(@Nullable View bar) {
        if (!(bar instanceof ViewGroup)) return;
        try {
            if (!PatchFamily.Capability.ULTRA_LITE.installed()) return;
            bar.post(() -> place((ViewGroup) bar));
        } catch (Throwable failure) {
            HookStatus.threw(UltraLite.FAMILY, "ultra lite mode button", failure);
        }
    }

    /** Puts the leaf after our other buttons, or first among the bar's without them, once per bar. */
    static void place(ViewGroup bar) {
        try {
            LinearLayout menu = GhostButton.menu(bar);
            if (menu == null || find(menu) != null) return;
            Context context = menu.getContext();
            View ours = ReadsButton.find(menu);
            if (ours == null) ours = GhostButton.find(menu);
            int at = ours != null ? menu.indexOfChild(ours) + 1 : GhostButton.firstButton(menu);
            View like = at < menu.getChildCount() ? menu.getChildAt(at) : ours;
            int width = like != null && like.getLayoutParams() != null && like.getLayoutParams().width > 0
                    ? like.getLayoutParams().width : GhostButton.dp(context, GhostButton.WIDTH_DP);
            menu.addView(new Leaf(context, menu), at, new LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.MATCH_PARENT));
            HookStatus.counted(UltraLite.FAMILY, SHOWN);
        } catch (Throwable failure) {
            HookStatus.threw(UltraLite.FAMILY, "ultra lite mode button", failure);
        }
    }

    /** The leaf already in [menu], if it has one. */
    @Nullable
    static Leaf find(ViewGroup menu) {
        for (int i = 0; i < menu.getChildCount(); i++) {
            if (menu.getChildAt(i) instanceof Leaf) return (Leaf) menu.getChildAt(i);
        }
        return null;
    }

    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.ULTRA_LITE_BUTTON.get();
        } catch (Throwable failure) {
            HookStatus.threw(UltraLite.FAMILY, "ultra lite mode button switch read", failure);
            return false;
        }
    }

    /** A tap on the leaf, as if the switch had been: answers whether the mode is now on. */
    static boolean tap() {
        boolean now = !UltraLite.on();
        if (SettingsLock.refuses()) return !now;
        if (!Settings.ULTRA_LITE.save(now)) {
            Utils.showToastShort(L10n.t("Couldn't save that. It's back to the saved value. Try again."));
            return !now;
        }
        UltraLite.switched();
        HookStatus.counted(UltraLite.FAMILY, SWITCHED);
        Utils.showToastShort(now ? L10n.t("Ultra lite mode on") : L10n.t("Ultra lite mode off"));
        return now;
    }

    /** A leaf with its tip at the top right, drawn on a 24 by 24 grid. */
    static Path leaf() {
        Path path = new Path();
        path.moveTo(20.5f, 3.5f);
        path.cubicTo(20.8f, 13f, 17f, 19.5f, 10.5f, 19.5f);
        path.cubicTo(6.8f, 19.5f, 4.5f, 17f, 4.5f, 13.5f);
        path.cubicTo(4.5f, 7f, 11f, 3.6f, 20.5f, 3.5f);
        path.close();
        return path;
    }

    /** The leaf's vein, from inside the leaf down past its edge as a stem. */
    static Path vein() {
        Path path = new Path();
        path.moveTo(14.5f, 9.5f);
        path.lineTo(3.5f, 20.5f);
        return path;
    }

    static final class Leaf extends View {
        private final LinearLayout menu;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path leaf = leaf();
        private final Path vein = vein();
        /** The filled leaf with its vein cut out. */
        private final Path solid = new Path();
        private final ViewTreeObserver.OnPreDrawListener follow = this::follow;
        private boolean lite;
        @Nullable private ColorFilter color;

        Leaf(Context context, LinearLayout menu) {
            super(context);
            this.menu = menu;
            paint.setStrokeWidth(1.7f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStyle(Paint.Style.STROKE);
            Path cut = new Path();
            paint.getFillPath(vein, cut);
            solid.op(leaf, cut, Path.Op.DIFFERENCE);
            setBackground(new RippleDrawable(ColorStateList.valueOf(0x26808080), null, null));
            setContentDescription(L10n.t(context, "Ultra lite mode"));
            setOnClickListener(clicked -> {
                try {
                    tap();
                    refresh();
                } catch (Throwable failure) {
                    HookStatus.threw(UltraLite.FAMILY, "ultra lite mode button tap", failure);
                }
            });
            lite = UltraLite.on();
            color = GhostButton.iconColor(menu, this);
            setVisibility(shown() ? VISIBLE : GONE);
        }

        boolean lite() {
            return lite;
        }

        @Nullable
        ColorFilter color() {
            return color;
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnPreDrawListener(follow);
        }

        @Override
        protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnPreDrawListener(follow);
            super.onDetachedFromWindow();
        }

        private boolean shown() {
            return on() && !GhostButton.searching(menu);
        }

        /** Before each frame, as the ghost does: show with its switch, hide for search, follow the mode and the bar's color. */
        boolean follow() {
            try {
                int shown = shown() ? VISIBLE : GONE;
                boolean resized = getVisibility() != shown;
                if (resized) setVisibility(shown);
                refresh();
                return !resized;
            } catch (Throwable failure) {
                HookStatus.threw(UltraLite.FAMILY, "ultra lite mode button follow", failure);
                return true;
            }
        }

        void refresh() {
            boolean now = UltraLite.on();
            ColorFilter tint = GhostButton.iconColor(menu, this);
            if (now == lite && tint == color) return;
            lite = now;
            color = tint;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float size = GhostButton.dp(getContext(), GhostButton.ICON_DP);
            int saved = canvas.save();
            canvas.translate((getWidth() - size) / 2f, (getHeight() - size) / 2f);
            canvas.scale(size / 24f, size / 24f);
            paint.setColor(color != null ? 0xFFFFFFFF : GhostButton.FALLBACK_COLOR);
            paint.setColorFilter(color);
            paint.setStyle(lite ? Paint.Style.FILL : Paint.Style.STROKE);
            canvas.drawPath(lite ? solid : leaf, paint);
            if (!lite) canvas.drawPath(vein, paint);
            canvas.restoreToCount(saved);
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName(ToggleButton.class.getName());
            info.setCheckable(true);
            info.setChecked(lite);
        }
    }
}
