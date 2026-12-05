package app.template.extension.zalo.update;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.ui.UnreadGlow;
import app.template.extension.zalo.ui.ZaloUi;

public final class ZenUpdateNotice {
    private static final String REPOSITORY = "MrZen287/zensetting-patches";
    private static final String METADATA = "https://raw.githubusercontent.com/" + REPOSITORY + "/main/patches-bundle.json";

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
            private String update;
            private ObjectAnimator rocking;

            void applyAttention(boolean active) {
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

            void run() {
                if (checking || installed == null) return;
                checking = true;
                new Thread(() -> {
                    String version = latestVersion();
                    Version available = Version.parse(version);
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        checking = false;
                        if (!bell.isAttachedToWindow()) return;
                        verified = available != null;
                        if (!verified) return;
                        update = installed.compareTo(available) < 0 ? version : null;
                        applyAttention(update != null);
                        bell.setContentDescription(update == null ? label : label + " · Zen " + update);
                    });
                }, "Zen patch update").start();
            }

            @Override public void onViewAttachedToWindow(View view) {
                applyAttention(update != null);
                run();
            }
            @Override public void onViewDetachedFromWindow(View view) { stopRocking(); }

            void open() {
                if (update != null) {
                    Uri page = Uri.parse("https://github.com/" + REPOSITORY + "/releases/tag/v" + update);
                    try { context.startActivity(new Intent(Intent.ACTION_VIEW, page)); }
                    catch (android.content.ActivityNotFoundException ignored) {}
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

    private static String latestVersion() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(METADATA).openConnection();
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(4000);
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream result = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (result.size() + count > 64 * 1024) return null;
                    result.write(buffer, 0, count);
                }
                String version = new JSONObject(new String(result.toByteArray(), StandardCharsets.UTF_8)).optString("version");
                return version.matches("[0-9]+\\.[0-9]+\\.[0-9]+") ? version : null;
            }
        } catch (Exception ignored) {
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
