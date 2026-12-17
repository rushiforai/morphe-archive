/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditPowerToolsEngine.java

package app.zaxor.extension.reddit;

import android.app.Activity;
import android.app.Dialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraReflectCache;
import app.zaxor.aurora.AuroraTokens;

/**
 * Clean-room Reddit 2026.50.0 Power Tools Engine:
 * - Deleted/Removed Comment LRU Vault
 * - Rainbow Comment Depth Guide Bars
 * - Floating Parent-Comment Jumper (↑/↓)
 * - Hands-Free Feed Auto-Scroll with Speed Control
 * - Volume-Key Feed/Comment Stepper
 * - High-Importance Notification Channel & Phone Link Tuner
 * - Custom HTTP/SOCKS Proxy & Power Studio Dialog
 */
public final class RedditPowerToolsEngine {

    private static final int[] RAINBOW_COLORS = new int[]{
            0xFFFF4500, // Reddit Orange
            0xFFF59E0B, // Amber
            0xFF10B981, // Emerald
            0xFF38BDF8, // Sky
            0xFF8B5CF6, // Violet
            0xFFEC4899  // Pink
    };

    private static final String TAG_JUMPER_BOX = "zaxor_rd_parent_jumper";
    private static final String TAG_AUTOSCROLL_BOX = "zaxor_rd_autoscroll_box";
    private static final String TAG_RAINBOW_APPLIED = "zaxor_rd_rainbow_bar";

    private static final int MAX_CACHED_BODIES = 300;
    private static final Map<String, String> COMMENT_BODY_VAULT = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > MAX_CACHED_BODIES;
                }
            }
    );

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile boolean autoScrollRunning = false;
    private static volatile Runnable autoScrollTick;
    private static volatile boolean proxyInstalled = false;

    private RedditPowerToolsEngine() {}

    public static String cacheAndRecoverCommentBody(String commentId, String body) {
        if (body == null) return null;
        String trimmed = body.trim();
        boolean isDeleted = "[deleted]".equalsIgnoreCase(trimmed)
                || "[removed]".equalsIgnoreCase(trimmed)
                || "[removed by reddit]".equalsIgnoreCase(trimmed);
        if (commentId != null && !commentId.isEmpty()) {
            if (!isDeleted && !trimmed.isEmpty()) {
                COMMENT_BODY_VAULT.put(commentId, body);
                return body;
            }
            if (isDeleted && RedditSettings.isActive(RedditPatchFeature.RECOVER_DELETED_CONTENT)) {
                String cached = COMMENT_BODY_VAULT.get(commentId);
                if (cached != null && !cached.isEmpty()) {
                    return "[Restored · KazeXor Vault]\n" + cached;
                }
            }
        }
        return body;
    }

    public static int getVaultSize() {
        return COMMENT_BODY_VAULT.size();
    }

    public static void applyRainbowIndentIfApplicable(View view, int depthHint) {
        if (view == null || !RedditSettings.isActive(RedditPatchFeature.COMMENT_RAINBOW_INDENT)) return;
        if (TAG_RAINBOW_APPLIED.equals(view.getTag())) return;
        int color = RAINBOW_COLORS[Math.abs(depthHint) % RAINBOW_COLORS.length];
        GradientDrawable bar = new GradientDrawable();
        bar.setColor(color);
        bar.setCornerRadius(3f);
        view.setBackground(bar);
        view.setTag(TAG_RAINBOW_APPLIED);
    }

    public static void syncParentCommentJumper(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_JUMPER_BOX);
        String cls = activity.getClass().getName();
        boolean isDetail = cls.contains("PostDetail") || cls.contains("Comment") || cls.contains("Detail");
        if (!isDetail || !RedditSettings.isActive(RedditPatchFeature.PARENT_COMMENT_JUMPER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;

        float d = activity.getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(activity);
        box.setTag(TAG_JUMPER_BOX);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC111827);
        bg.setCornerRadius(18f * d);
        bg.setStroke(Math.round(1f * d), 0x44FFFFFF);
        box.setBackground(bg);
        int pad = Math.round(6 * d);
        box.setPadding(pad, pad, pad, pad);

        TextView upBtn = makeMiniPillButton(activity, "▲", v -> scrollFeedBy(root, -Math.round(520 * d)));
        TextView downBtn = makeMiniPillButton(activity, "▼", v -> scrollFeedBy(root, Math.round(520 * d)));
        box.addView(upBtn);
        box.addView(downBtn);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END
        );
        lp.bottomMargin = Math.round(92 * d);
        lp.rightMargin = Math.round(14 * d);
        root.addView(box, lp);
    }

    public static void syncFeedAutoScrollOverlay(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        final ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_AUTOSCROLL_BOX);
        if (!RedditSettings.isActive(RedditPatchFeature.FEED_AUTO_SCROLL)) {
            stopAutoScroll();
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;

        float d = activity.getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(activity);
        box.setTag(TAG_AUTOSCROLL_BOX);
        box.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC1E293B);
        bg.setCornerRadius(20f * d);
        bg.setStroke(Math.round(1f * d), 0x55FF4500);
        box.setBackground(bg);
        int pH = Math.round(8 * d);
        int pV = Math.round(4 * d);
        box.setPadding(pH, pV, pH, pV);

        final TextView toggleBtn = makeMiniPillButton(activity, autoScrollRunning ? "⏸" : "▶", null);
        final TextView speedBtn = makeMiniPillButton(activity, RedditSettings.getAutoScrollSpeed() + "x", null);
        toggleBtn.setOnClickListener(v -> {
            if (autoScrollRunning) {
                stopAutoScroll();
                toggleBtn.setText("▶");
            } else {
                startAutoScroll(activity, root);
                toggleBtn.setText("⏸");
            }
        });
        speedBtn.setOnClickListener(v -> {
            int next = (RedditSettings.getAutoScrollSpeed() % 5) + 1;
            RedditSettings.setAutoScrollSpeed(next);
            speedBtn.setText(next + "x");
        });
        box.addView(toggleBtn);
        box.addView(speedBtn);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.START
        );
        lp.bottomMargin = Math.round(92 * d);
        lp.leftMargin = Math.round(14 * d);
        root.addView(box, lp);
    }

    private static void startAutoScroll(final Activity activity, final ViewGroup root) {
        stopAutoScroll();
        autoScrollRunning = true;
        autoScrollTick = new Runnable() {
            @Override
            public void run() {
                if (!autoScrollRunning || activity.isFinishing() || activity.isDestroyed()) {
                    autoScrollRunning = false;
                    return;
                }
                int px = Math.max(2, RedditSettings.getAutoScrollSpeed() * 3);
                scrollFeedBy(root, px);
                MAIN_HANDLER.postDelayed(this, 16L);
            }
        };
        MAIN_HANDLER.post(autoScrollTick);
    }

    public static void stopAutoScroll() {
        autoScrollRunning = false;
        if (autoScrollTick != null) {
            MAIN_HANDLER.removeCallbacks(autoScrollTick);
            autoScrollTick = null;
        }
    }

    public static boolean handleVolumeKeyNavigation(Activity activity, KeyEvent event) {
        if (activity == null || event == null) return false;
        if (!RedditSettings.isActive(RedditPatchFeature.VOLUME_KEY_NAV)) return false;
        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) {
            return false;
        }
        if (event.getAction() != KeyEvent.ACTION_DOWN) return true;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return false;
        float d = activity.getResources().getDisplayMetrics().density;
        int delta = Math.round(420 * d) * (code == KeyEvent.KEYCODE_VOLUME_DOWN ? 1 : -1);
        return scrollFeedBy((ViewGroup) decor, delta);
    }

    public static boolean scrollFeedBy(View v, int dy) {
        if (v == null || v.getVisibility() != View.VISIBLE) return false;
        if (v instanceof ScrollView) {
            ((ScrollView) v).smoothScrollBy(0, dy);
            return true;
        }
        if (v.getClass().getName().contains("RecyclerView")) {
            try {
                Method m = AuroraReflectCache.findPublicMethod(v.getClass(), "smoothScrollBy", int.class, int.class);
                if (m != null) {
                    m.invoke(v, Integer.valueOf(0), Integer.valueOf(dy));
                    return true;
                }
            } catch (Throwable ignored) {}
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (scrollFeedBy(vg.getChildAt(i), dy)) return true;
            }
        }
        return false;
    }

    public static void copyCleanText(Context ctx, String text) {
        if (ctx == null || text == null || text.isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Reddit", text));
                Toast.makeText(ctx,
                        RedditSettings.isVietnamese() ? "Đã sao chép nội dung sạch" : "Copied clean text",
                        Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {}
    }

    public static void upgradeNotificationChannels(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < 26) return;
        if (!RedditSettings.isActive(RedditPatchFeature.NOTIFICATION_PHONELINK_FIX)) return;
        try {
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm == null) return;
            List<NotificationChannel> channels = nm.getNotificationChannels();
            if (channels == null) return;
            for (NotificationChannel ch : channels) {
                if (ch != null && ch.getImportance() < NotificationManager.IMPORTANCE_HIGH
                        && ch.getImportance() != NotificationManager.IMPORTANCE_NONE) {
                    ch.setImportance(NotificationManager.IMPORTANCE_HIGH);
                    nm.createNotificationChannel(ch);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void applyNetworkProxyPolicy() {
        if (proxyInstalled || !RedditSettings.isActive(RedditPatchFeature.NETWORK_PROXY_AND_QUIC)) return;
        String spec = RedditSettings.getProxySpec();
        if (spec == null || !spec.contains(":")) return;
        int colon = spec.lastIndexOf(':');
        String host = spec.substring(0, colon).trim();
        int port;
        try {
            port = Integer.parseInt(spec.substring(colon + 1).trim());
        } catch (Throwable ignored) {
            return;
        }
        if (host.isEmpty() || port <= 0 || port > 65535) return;
        try {
            final Proxy customProxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(host, port));
            final ProxySelector fallback = ProxySelector.getDefault();
            ProxySelector.setDefault(new ProxySelector() {
                @Override
                public List<Proxy> select(URI uri) {
                    if (uri != null && uri.getHost() != null
                            && uri.getHost().toLowerCase(Locale.US).contains("reddit")) {
                        return Collections.singletonList(customProxy);
                    }
                    return fallback != null ? fallback.select(uri) : Collections.singletonList(Proxy.NO_PROXY);
                }

                @Override
                public void connectFailed(URI uri, SocketAddress sa, java.io.IOException ioe) {
                    if (fallback != null) fallback.connectFailed(uri, sa, ioe);
                }
            });
            proxyInstalled = true;
        } catch (Throwable ignored) {}
    }

    private static TextView makeMiniPillButton(Context ctx, String label, View.OnClickListener listener) {
        float d = ctx.getResources().getDisplayMetrics().density;
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        int pH = Math.round(10 * d);
        int pV = Math.round(6 * d);
        tv.setPadding(pH, pV, pH, pV);
        tv.setGravity(Gravity.CENTER);
        if (listener != null) tv.setOnClickListener(listener);
        return tv;
    }

    public static void showPowerStudio(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        RedditSettings.init(activity);
        final AuroraTokens.BrandSpec brand = RedditSettingsDialog.brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = RedditSettings.isVietnamese();

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, AuroraI18n.getActiveLanguageMode());
        dialog.setContentView(host);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 16);
        content.setPadding(pad, pad, pad, pad * 2);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView header = new TextView(activity);
        header.setText(vi ? "⚡ Reddit Power & Navigation Studio" : "⚡ Reddit Power & Navigation Studio");
        header.setTextColor(p.textPrimary);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        content.addView(header);

        final EditText navTabsInput = makeStyledField(activity, p,
                vi ? "Tab thanh dưới muốn ẩn (vd: answers,games,create,chat)"
                        : "Hidden bottom nav tabs (e.g. answers,games,create,chat)",
                RedditSettings.getHiddenNavTabs());
        final EditText launchTabInput = makeStyledField(activity, p,
                vi ? "Tab mở đầu (home / popular / latest / all)"
                        : "Startup launch tab (home / popular / latest / all)",
                RedditSettings.getLaunchTab());
        final EditText textScaleInput = makeStyledField(activity, p,
                vi ? "Tỷ lệ cỡ chữ % (75 - 140, mặc định 100)"
                        : "Text scale % (75 - 140, default 100)",
                String.valueOf(RedditSettings.getTextScalePct()));
        final EditText mediaHeightInput = makeStyledField(activity, p,
                vi ? "Chiều cao tối đa ảnh Feed dp (0 = không giới hạn)"
                        : "Feed media max height dp (0 = unlimited)",
                String.valueOf(RedditSettings.getFeedMediaMaxDp()));
        final EditText proxyInput = makeStyledField(activity, p,
                vi ? "Proxy HTTP (host:port, để trống nếu tắt)"
                        : "HTTP Proxy (host:port, blank to disable)",
                RedditSettings.getProxySpec());
        final EditText apiRerouteInput = makeStyledField(activity, p,
                vi ? "Đổi Host API (để trống nếu dùng mặc định)"
                        : "Custom API Reroute Host (blank = default)",
                RedditSettings.getApiRerouteHost());

        content.addView(navTabsInput);
        content.addView(launchTabInput);
        content.addView(textScaleInput);
        content.addView(mediaHeightInput);
        content.addView(proxyInput);
        content.addView(apiRerouteInput);

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "💾 Lưu Cấu Hình Power Studio" : "💾 Save Power Studio Settings",
                0,
                v -> {
                    RedditSettings.setHiddenNavTabs(navTabsInput.getText().toString().trim());
                    RedditSettings.setLaunchTab(launchTabInput.getText().toString().trim().toLowerCase(Locale.ROOT));
                    try {
                        RedditSettings.setTextScalePct(Integer.parseInt(textScaleInput.getText().toString().trim()));
                    } catch (Throwable ignored) {}
                    try {
                        RedditSettings.setFeedMediaMaxDp(Integer.parseInt(mediaHeightInput.getText().toString().trim()));
                    } catch (Throwable ignored) {}
                    RedditSettings.setProxySpec(proxyInput.getText().toString().trim());
                    RedditSettings.setApiRerouteHost(apiRerouteInput.getText().toString().trim());
                    applyNetworkProxyPolicy();
                    RedditRuntime.applyPolicies(activity);
                    Toast.makeText(activity,
                            vi ? "Đã lưu cấu hình Power Studio" : "Power Studio settings saved",
                            Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "Đóng" : "Close", 1, v -> dialog.dismiss()));

        dialog.show();
    }

    private static EditText makeStyledField(Activity activity, AuroraTokens.AuroraPalette p, String hint, String value) {
        EditText et = new EditText(activity);
        et.setHint(hint);
        et.setText(value != null ? value : "");
        et.setTextColor(p.textPrimary);
        et.setHintTextColor(p.textSecondary);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        et.setSingleLine(true);
        int pad = AuroraMotion.dp(activity, 12);
        et.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = AuroraMotion.dp(activity, 10);
        et.setLayoutParams(lp);
        return et;
    }
}
