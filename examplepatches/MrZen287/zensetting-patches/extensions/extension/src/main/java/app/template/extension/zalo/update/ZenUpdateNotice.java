package app.template.extension.zalo.update;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.ui.UnreadGlow;
import app.template.extension.zalo.ui.ZaloUi;

// [Antigravity 2026-12-06] Removed dead METADATA/latestVersion() after unifying on ZenReleaseCheck
public final class ZenUpdateNotice {
    private static final String REPOSITORY = "MrZen287/zensetting-patches";

    private ZenUpdateNotice() {}

    public static void attachBell(LinearLayout toolbar, Context context, boolean dark, boolean vietnamese) {
        float density = context.getResources().getDisplayMetrics().density;
        int tapSize = Math.round(44 * density);
        int iconSize = Math.round(24 * density);
        FrameLayout bell = new FrameLayout(context);
        bell.setFocusable(true);
        final String label = vietnamese ? "Cập nhật Zen Setting" : "Zen Setting updates";
        bell.setContentDescription(label);
        android.util.TypedValue ripple = new android.util.TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true)) {
            bell.setBackgroundResource(ripple.resourceId);
        }
        ImageView icon = new ImageView(context);
        Drawable drawable = ZaloUi.zdsIcon(context, "notif", dark);
        if (drawable == null) drawable = context.getDrawable(android.R.drawable.ic_popup_reminder);
        icon.setImageDrawable(drawable);
        icon.setColorFilter(0xFFFFFFFF);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        bell.addView(icon, new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER));
        View badge = new View(context);
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(0xFFFB4D58);
        dot.setStroke(Math.max(1, Math.round(density)), 0xFFFFFFFF);
        badge.setBackground(dot);
        badge.setVisibility(View.GONE);
        int badgeSize = Math.round(9 * density);
        FrameLayout.LayoutParams badgePosition = new FrameLayout.LayoutParams(badgeSize, badgeSize,
            Gravity.TOP | Gravity.END);
        badgePosition.topMargin = Math.round(7 * density);
        badgePosition.setMarginEnd(Math.round(7 * density));
        UnreadGlow badgeGlow = new UnreadGlow();
        View halo = new View(context) {
            @Override protected void onDraw(android.graphics.Canvas canvas) {
                float center = getWidth() / 2f;
                badgeGlow.setBounds(center, center, center * .83f);
                badgeGlow.draw(canvas);
            }
        };
        halo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        halo.setVisibility(View.GONE);
        int haloSize = Math.round(23 * density);
        bell.addView(halo, new FrameLayout.LayoutParams(haloSize, haloSize, Gravity.TOP | Gravity.END));
        bell.addView(badge, badgePosition);
        LinearLayout.LayoutParams position = new LinearLayout.LayoutParams(tapSize, tapSize);
        position.setMarginEnd(Math.round(6 * density));
        toolbar.addView(bell, position);

        Version installed = Version.parse(ZenLog.bundleVersion());
        final class Check implements View.OnAttachStateChangeListener {
            private boolean checking;
            private boolean verified;
            private ZenReleaseCheck.Release update;
            private ObjectAnimator rocking;

            void applyAttention(boolean active) {
                icon.setColorFilter(active ? 0xFFFB4D58 : 0xFFFFFFFF);
                badge.setVisibility(active ? View.VISIBLE : View.GONE);
                halo.setVisibility(active ? View.VISIBLE : View.GONE);
                if (!active || !ValueAnimator.areAnimatorsEnabled()) {
                    stopRocking();
                    return;
                }
                if (rocking != null) return;
                rocking = ObjectAnimator.ofFloat(icon, View.ROTATION, 0f, -13f, 13f, -9f, 9f, 0f);
                rocking.setDuration(850L);
                rocking.setRepeatCount(ValueAnimator.INFINITE);
                rocking.addUpdateListener(animation -> halo.invalidate());
                rocking.start();
            }

            void stopRocking() {
                if (rocking != null) {
                    rocking.cancel();
                    rocking = null;
                }
                icon.setRotation(0f);
            }

            // [Antigravity 2026-12-06] Share ZenReleaseCheck so toolbar bell agrees with dock gear & update panel
            void run() {
                if (checking || installed == null) return;
                checking = true;
                ZenReleaseCheck.check(context, false, (release, success) -> {
                    checking = false;
                    if (!bell.isAttachedToWindow()) return;
                    verified = success;
                    if (!verified && release == null) return;
                    update = release;
                    applyAttention(update != null);
                    bell.setContentDescription(update == null ? label : label + " · Zen " + update.version());
                });
            }

            @Override public void onViewAttachedToWindow(View view) {
                applyAttention(update != null);
                run();
            }
            @Override public void onViewDetachedFromWindow(View view) { stopRocking(); }

            void open() {
                if (update != null) {
                    ZenUpdatePanel.showUpdateDialog(context, dark, vietnamese, update);
                    return;
                }
                String message;
                if (checking) message = vietnamese ? "Đang kiểm tra cập nhật…" : "Checking for updates…";
                else if (verified) message = vietnamese ? "Bạn đang dùng bản mới nhất" : "You’re up to date";
                else message = vietnamese ? "Chưa kiểm tra được phiên bản Zen" : "Could not check the Zen version";
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                if (!verified) run();
            }
        }
        Check check = new Check();
        bell.addOnAttachStateChangeListener(check);
        bell.setOnClickListener(view -> check.open());
        if (bell.isAttachedToWindow()) check.run();
    }
}
