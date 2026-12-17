/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Clean-room runtime engine for KazeXor Messenger X0R Wave B A-Tier features:
 * <ol>
 *   <li>Scheduled Dispatch Queue ({@code x0r_scheduled_dispatch})</li>
 *   <li>Thread Time-Machine Jump ({@code x0r_thread_time_jump})</li>
 *   <li>E2EE Pinned Message Banner ({@code x0r_e2ee_pinned_banner})</li>
 *   <li>Universal View-Once Composer ({@code x0r_universal_view_once})</li>
 *   <li>Inline Floating Video Player ({@code x0r_inline_video_pip})</li>
 *   <li>Clipboard Image Paste Bridge ({@code x0r_clipboard_image_paste})</li>
 *   <li>Native Camera &amp; Longer Story Bridge ({@code x0r_native_camera_story})</li>
 *   <li>Clean Inbox Subtabs &amp; Anti-Spinner ({@code x0r_clean_inbox_subtabs})</li>
 * </ol>
 * 100% Non-Root, Android API 26 compile-clean, zero hardcoded obfuscated DEX symbols.
 */
@SuppressWarnings("unused")
public final class MessengerWave8Helpers {
    private static final String SCHEDULED_CHANNEL_ID = "zaxor_scheduled_dispatch";
    private static final String PIN_BANNER_TAG = "zaxor_e2ee_pin_banner";
    private static final int MAX_SCHEDULED_ITEMS = 50;
    private static final int MAX_PINNED_THREADS = 120;
    private static final long EXTENDED_STORY_MAX_MS = 300_000L;

    private static final ScheduledExecutorService SCHEDULER =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "X0R-Scheduler");
                t.setDaemon(true);
                return t;
            });

    private static final Map<Activity, Boolean> ANTI_SPINNER_ATTACHED =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile Map<String, String> cachedPins;

    public static final class ScheduledItem {
        public final String id;
        public final String threadKey;
        public final String recipient;
        public final String message;
        public final long triggerAtMs;

        public ScheduledItem(String id, String threadKey, String recipient, String message, long triggerAtMs) {
            this.id = id != null ? id : "";
            this.threadKey = threadKey != null ? threadKey : "";
            this.recipient = recipient != null ? recipient : "";
            this.message = message != null ? message : "";
            this.triggerAtMs = triggerAtMs;
        }
    }

    private MessengerWave8Helpers() {}

    // ── 1. Scheduled Dispatch Queue ─────────────────────────────────────────

    public static List<ScheduledItem> getScheduledQueue() {
        List<ScheduledItem> out = new ArrayList<>();
        String raw = MessengerSettings.getScheduledQueueJson();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_SCHEDULED_ITEMS; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String id = o.optString("id", "").trim();
                String msg = o.optString("msg", "").trim();
                long at = o.optLong("at", 0L);
                if (!id.isEmpty() && !msg.isEmpty() && at > 0L) {
                    out.add(new ScheduledItem(id, o.optString("tk", ""), o.optString("to", ""), msg, at));
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static ScheduledItem enqueueScheduledMessage(String threadKey, String recipient, String message, long triggerAtMs) {
        if (message == null || message.trim().isEmpty() || triggerAtMs <= 0L) return null;
        List<ScheduledItem> list = getScheduledQueue();
        while (list.size() >= MAX_SCHEDULED_ITEMS) {
            list.remove(0);
        }
        ScheduledItem item = new ScheduledItem(
                UUID.randomUUID().toString().substring(0, 8),
                threadKey != null ? threadKey.trim() : "",
                recipient != null ? recipient.trim() : "",
                message.trim(),
                triggerAtMs);
        list.add(item);
        saveScheduledQueue(list);
        scheduleTimerForItem(item);
        return item;
    }

    public static boolean cancelScheduledMessage(String id) {
        if (id == null || id.isEmpty()) return false;
        List<ScheduledItem> list = getScheduledQueue();
        boolean removed = false;
        Iterator<ScheduledItem> it = list.iterator();
        while (it.hasNext()) {
            if (id.equals(it.next().id)) {
                it.remove();
                removed = true;
            }
        }
        if (removed) saveScheduledQueue(list);
        return removed;
    }

    private static void saveScheduledQueue(List<ScheduledItem> list) {
        try {
            JSONArray arr = new JSONArray();
            for (ScheduledItem s : list) {
                JSONObject o = new JSONObject();
                o.put("id", s.id);
                o.put("tk", s.threadKey);
                o.put("to", s.recipient);
                o.put("msg", s.message);
                o.put("at", s.triggerAtMs);
                arr.put(o);
            }
            MessengerSettings.setScheduledQueueJson(arr.toString());
        } catch (Throwable ignored) {}
    }

    public static void armPendingScheduledItems() {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SCHEDULED_DISPATCH)) return;
        for (ScheduledItem item : getScheduledQueue()) {
            scheduleTimerForItem(item);
        }
    }

    private static void scheduleTimerForItem(final ScheduledItem item) {
        long delayMs = Math.max(250L, item.triggerAtMs - System.currentTimeMillis());
        SCHEDULER.schedule(() -> fireScheduledNotification(item), delayMs, TimeUnit.MILLISECONDS);
    }

    private static void fireScheduledNotification(final ScheduledItem item) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SCHEDULED_DISPATCH)) return;
        boolean stillPending = false;
        for (ScheduledItem s : getScheduledQueue()) {
            if (item.id.equals(s.id)) {
                stillPending = true;
                break;
            }
        }
        if (!stillPending) return;

        try {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx == null) return;
            if (Build.VERSION.SDK_INT >= 33
                    && ctx.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(
                        SCHEDULED_CHANNEL_ID,
                        MessengerI18n.t("Hẹn giờ gửi tin nhắn (X0R)", "Scheduled Dispatch (X0R)"),
                        NotificationManager.IMPORTANCE_HIGH);
                nm.createNotificationChannel(ch);
            }
            Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = launch != null ? PendingIntent.getActivity(ctx, item.id.hashCode(), launch, flags) : null;

            String title = MessengerI18n.t("Đến giờ gửi tin", "Scheduled message ready");
            String body = MessengerI18n.t("Mở Messenger để xem lại và gửi.", "Open Messenger to review and send.");

            Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(ctx, SCHEDULED_CHANNEL_ID)
                    : new Notification.Builder(ctx);
            int icon = ctx.getApplicationInfo().icon != 0 ? ctx.getApplicationInfo().icon : android.R.drawable.ic_dialog_info;
            nb.setSmallIcon(icon)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setVisibility(Notification.VISIBILITY_SECRET)
                    .setAutoCancel(true);
            if (pi != null) nb.setContentIntent(pi);
            nm.notify(0x5A0B0000 | (Math.abs(item.id.hashCode()) & 0xFFFF), nb.build());
            if (!cancelScheduledMessage(item.id)) return;
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm == null) return;
                    ClipData clip = ClipData.newPlainText("X0R Scheduled Message", item.message);
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                    cm.setPrimaryClip(clip);
                } catch (RuntimeException ignored) { }
            });
        } catch (Throwable t) {
            MessengerLogger.w("fireScheduledNotification skipped: " + t.getMessage());
        }
    }

    // ── 2. Thread Time-Machine Jump ─────────────────────────────────────────

    /**
     * Scrolls the active conversation's {@code RecyclerView} directly to the oldest loaded message
     * (top of reversed message list). Returns {@code true} if a scrollable message list was found.
     */
    public static boolean jumpToOldestLoadedMessage(Activity activity) {
        if (activity == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_THREAD_TIME_JUMP)) {
            return false;
        }
        try {
            View decor = activity.getWindow().getDecorView();
            View bestRv = findLargestRecyclerView(decor);
            if (bestRv == null) return false;
            Method getAdapter = bestRv.getClass().getMethod("getAdapter");
            Object adapter = getAdapter.invoke(bestRv);
            if (adapter == null) return false;
            Method getItemCount = adapter.getClass().getMethod("getItemCount");
            int count = (Integer) getItemCount.invoke(adapter);
            if (count <= 1) return false;
            Method scrollToPos = bestRv.getClass().getMethod("scrollToPosition", int.class);
            scrollToPos.invoke(bestRv, count - 1);
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("jumpToOldestLoadedMessage skipped: " + t.getMessage());
            return false;
        }
    }

    private static View findLargestRecyclerView(View root) {
        if (root == null) return null;
        View best = null;
        int bestArea = 0;
        List<View> queue = new ArrayList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            View v = queue.remove(0);
            if (v.getVisibility() != View.VISIBLE) continue;
            if (isRecyclerView(v)) {
                int area = v.getWidth() * v.getHeight();
                if (area > bestArea) {
                    bestArea = area;
                    best = v;
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    queue.add(vg.getChildAt(i));
                }
            }
        }
        return best;
    }

    private static boolean isRecyclerView(View v) {
        Class<?> c = v.getClass();
        while (c != null && c != Object.class) {
            if ("androidx.recyclerview.widget.RecyclerView".equals(c.getName())) return true;
            c = c.getSuperclass();
        }
        return false;
    }

    // ── 3. E2EE Pinned Message Banner ───────────────────────────────────────

    public static Map<String, String> getAllPinnedMessages() {
        Map<String, String> c = cachedPins;
        if (c != null) return c;
        Map<String, String> parsed = parsePinsJson(MessengerSettings.getE2eePinsJson());
        cachedPins = parsed;
        return parsed;
    }

    public static String getPinnedMessageForThread(String threadKey) {
        if (threadKey == null || threadKey.trim().isEmpty()) return "";
        String v = getAllPinnedMessages().get(threadKey.trim());
        return v != null ? v : "";
    }

    public static void setPinnedMessageForThread(String threadKey, String text) {
        if (threadKey == null || threadKey.trim().isEmpty()) return;
        String key = threadKey.trim();
        Map<String, String> next = new LinkedHashMap<>(getAllPinnedMessages());
        if (text == null || text.trim().isEmpty()) {
            next.remove(key);
        } else {
            if (next.size() >= MAX_PINNED_THREADS && !next.containsKey(key)) {
                String oldest = next.keySet().iterator().next();
                next.remove(oldest);
            }
            next.put(key, text.trim());
        }
        cachedPins = Collections.unmodifiableMap(next);
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, String> e : next.entrySet()) {
                obj.put(e.getKey(), e.getValue());
            }
            MessengerSettings.setE2eePinsJson(obj.toString());
        } catch (Throwable ignored) {}
    }

    static Map<String, String> parsePinsJson(String raw) {
        Map<String, String> out = new LinkedHashMap<>();
        if (raw == null || raw.trim().isEmpty()) return Collections.unmodifiableMap(out);
        try {
            JSONObject obj = new JSONObject(raw);
            Iterator<String> it = obj.keys();
            while (it.hasNext() && out.size() < MAX_PINNED_THREADS) {
                String k = it.next();
                String v = obj.optString(k, "").trim();
                if (!k.trim().isEmpty() && !v.isEmpty()) out.put(k.trim(), v);
            }
        } catch (Throwable ignored) {}
        return Collections.unmodifiableMap(out);
    }

    public static void maybeShowPinnedBannerForThread(final String threadKey) {
        if (threadKey == null || threadKey.trim().isEmpty()) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_E2EE_PINNED_BANNER)) return;
        final String pinned = getPinnedMessageForThread(threadKey);
        new Handler(Looper.getMainLooper()).post(() -> {
            Activity act = MessengerRuntime.getCurrentActivity();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            try {
                ViewGroup decor = (ViewGroup) act.getWindow().getDecorView();
                View existing = decor.findViewWithTag(PIN_BANNER_TAG);
                if (existing != null) decor.removeView(existing);
                if (pinned.isEmpty()) return;

                float d = act.getResources().getDisplayMetrics().density;
                LinearLayout bar = new LinearLayout(act);
                bar.setTag(PIN_BANNER_TAG);
                bar.setOrientation(LinearLayout.HORIZONTAL);
                bar.setGravity(Gravity.CENTER_VERTICAL);
                bar.setBackgroundColor(0xE81E293B);
                bar.setPadding((int) (14 * d), (int) (8 * d), (int) (12 * d), (int) (8 * d));
                bar.setElevation(8f * d);

                TextView tv = new TextView(act);
                tv.setText("📌 " + pinned);
                tv.setTextColor(0xFFF8FAFC);
                tv.setTextSize(13f);
                tv.setMaxLines(1);
                tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                bar.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView close = new TextView(act);
                close.setText("✕");
                close.setTextColor(0xFF94A3B8);
                close.setTextSize(14f);
                close.setPadding((int) (10 * d), (int) (2 * d), (int) (4 * d), (int) (2 * d));
                close.setOnClickListener(v -> decor.removeView(bar));
                bar.addView(close);

                bar.setOnClickListener(v -> {
                    MessengerSettingsUi ui = new MessengerSettingsUi(act, MessengerSettings.resolveUiLight(act));
                    android.widget.LinearLayout col = ui.column();
                    ui.add(col, ui.notice(pinned, false), 0);
                    final android.app.Dialog[] dlgRef = new android.app.Dialog[1];
                    android.widget.Button unpinBtn = ui.destructiveButton(MessengerI18n.t("Bỏ ghim tin này", "Unpin message"));
                    unpinBtn.setOnClickListener(uv -> {
                        if (dlgRef[0] != null) dlgRef[0].dismiss();
                        setPinnedMessageForThread(threadKey, "");
                        decor.removeView(bar);
                    });
                    ui.add(col, unpinBtn, 10);
                    dlgRef[0] = MessengerSettingsDialog.showAuroraSheetDialog(
                            act, ui,
                            MessengerI18n.t("📌 Tin nhắn đã ghim", "📌 Pinned Message"),
                            null, col,
                            MessengerI18n.t("Sao chép", "Copy"),
                            () -> {
                                try {
                                    ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("X0R Pin", pinned));
                                    Toast.makeText(act, MessengerI18n.t("Đã sao chép!", "Copied!"), Toast.LENGTH_SHORT).show();
                                } catch (Throwable ignored) {}
                            },
                            MessengerI18n.t("Đóng", "Close"));
                });

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
                lp.topMargin = (int) (88 * d);
                lp.leftMargin = (int) (12 * d);
                lp.rightMargin = (int) (12 * d);
                decor.addView(bar, lp);
            } catch (Throwable ignored) {}
        });
    }

    // ── 4. Universal View-Once Composer ─────────────────────────────────────

    public static boolean shouldForceViewOnceAvailable() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_UNIVERSAL_VIEW_ONCE);
    }

    // ── 5. Inline Floating Video Player (PiP) ───────────────────────────────

    public static boolean isSupportedInlineVideoUrl(String url) {
        if (url == null || url.length() > 8192) return false;
        try {
            java.net.URI parsed = new java.net.URI(url);
            if (!"https".equalsIgnoreCase(parsed.getScheme()) || parsed.getHost() == null
                    || parsed.getRawUserInfo() != null || (parsed.getPort() != -1 && parsed.getPort() != 443)) return false;
            String host = parsed.getHost().toLowerCase(Locale.ROOT);
            String path = parsed.getRawPath();
            if (path == null || path.isEmpty()) return false;
            if (host.startsWith("www.")) host = host.substring(4);
            else if (host.startsWith("m.")) host = host.substring(2);
            if ("youtube.com".equals(host)) return "/watch".equals(path) || path.startsWith("/shorts/");
            if ("instagram.com".equals(host)) return path.startsWith("/reel/");
            if ("facebook.com".equals(host)) return "/watch".equals(path) || path.startsWith("/watch/")
                    || path.startsWith("/reel/");
            return path.length() > 1 && ("youtu.be".equals(host) || "fb.watch".equals(host)
                    || "tiktok.com".equals(host) || "vm.tiktok.com".equals(host) || "vt.tiktok.com".equals(host));
        } catch (java.net.URISyntaxException ignored) {
            return false;
        }
    }

    /**
     * Intercepts supported video links when Inline Floating Video Player is enabled and displays
     * them inside an in-app floating WebView dialog over Messenger.
     */
    @SuppressLint("SetJavaScriptEnabled")
    public static boolean maybeOpenFloatingVideoPlayer(final String url) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_INLINE_VIDEO_PIP)) return false;
        if (!isSupportedInlineVideoUrl(url)) return false;
        final Activity act = MessengerRuntime.getCurrentActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return false;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                float d = act.getResources().getDisplayMetrics().density;
                final Dialog dlg = new Dialog(act);
                dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);

                LinearLayout root = new LinearLayout(act);
                root.setOrientation(LinearLayout.VERTICAL);
                root.setBackgroundColor(0xFF0F172A);

                LinearLayout top = new LinearLayout(act);
                top.setOrientation(LinearLayout.HORIZONTAL);
                top.setGravity(Gravity.CENTER_VERTICAL);
                top.setPadding((int) (14 * d), (int) (10 * d), (int) (10 * d), (int) (10 * d));
                TextView title = new TextView(act);
                title.setText(MessengerI18n.t("▶ Trình phát video nổi X0R", "▶ X0R Floating Video Player"));
                title.setTextColor(0xFFF8FAFC);
                title.setTextSize(14f);
                top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView extBtn = new TextView(act);
                extBtn.setText(MessengerI18n.t("Mở ngoài", "External"));
                extBtn.setTextColor(0xFF38BDF8);
                extBtn.setTextSize(13f);
                extBtn.setPadding((int) (10 * d), (int) (4 * d), (int) (10 * d), (int) (4 * d));
                extBtn.setOnClickListener(v -> {
                    dlg.dismiss();
                    try {
                        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        act.startActivity(i);
                    } catch (Throwable ignored) {}
                });
                top.addView(extBtn);

                TextView closeBtn = new TextView(act);
                closeBtn.setText("✕");
                closeBtn.setTextColor(0xFFE2E8F0);
                closeBtn.setTextSize(16f);
                closeBtn.setPadding((int) (10 * d), (int) (4 * d), (int) (6 * d), (int) (4 * d));
                closeBtn.setOnClickListener(v -> dlg.dismiss());
                top.addView(closeBtn);
                root.addView(top);

                final WebView wv = new WebView(act);
                WebSettings ws = wv.getSettings();
                ws.setAllowFileAccess(false);
                ws.setAllowContentAccess(false);
                ws.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
                ws.setJavaScriptEnabled(true);
                ws.setDomStorageEnabled(true);
                ws.setMediaPlaybackRequiresUserGesture(true);
                wv.setWebChromeClient(new WebChromeClient());
                wv.setWebViewClient(new WebViewClient() {
                    @Override public boolean shouldOverrideUrlLoading(WebView view, android.webkit.WebResourceRequest request) {
                        return request.isForMainFrame() && !isSupportedInlineVideoUrl(request.getUrl().toString());
                    }
                    @Override public boolean shouldOverrideUrlLoading(WebView view, String target) {
                        return !isSupportedInlineVideoUrl(target);
                    }
                });
                wv.loadUrl(url);
                root.addView(wv, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, (int) (440 * d)));

                dlg.setOnDismissListener(di -> {
                    try {
                        wv.onPause();
                        wv.loadUrl("about:blank");
                        wv.destroy();
                    } catch (Throwable ignored) {}
                });
                dlg.setContentView(root);
                Window w = dlg.getWindow();
                if (w != null) {
                    w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                }
                dlg.show();
            } catch (Throwable t) {
                MessengerLogger.w("maybeOpenFloatingVideoPlayer failed: " + t.getMessage());
            }
        });
        return true;
    }

    // ── 6. Clipboard Image Paste Bridge ─────────────────────────────────────

    public static boolean shareClipboardImageToMessenger(Activity activity) {
        if (activity == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_CLIPBOARD_IMAGE_PASTE)) {
            return false;
        }
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return false;
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return false;
            Uri uri = clip.getItemAt(0).getUri();
            if (uri == null) return false;
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("image/*");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.setPackage(activity.getPackageName());
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(share);
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("shareClipboardImageToMessenger skipped: " + t.getMessage());
            return false;
        }
    }

    // ── 7. Native Camera & Longer Story Bridge ──────────────────────────────

    public static long overrideStoryMaxDurationMs(long stockMs) {
        if (MessengerSettings.isActive(MessengerPatchFeature.X0R_NATIVE_CAMERA_STORY)
                && stockMs > 0L && stockMs < EXTENDED_STORY_MAX_MS) {
            return EXTENDED_STORY_MAX_MS;
        }
        return stockMs;
    }

    public static boolean launchSystemCamera(Activity activity, boolean videoMode) {
        if (activity == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_NATIVE_CAMERA_STORY)) {
            return false;
        }
        try {
            Intent intent = new Intent(videoMode
                    ? MediaStore.ACTION_VIDEO_CAPTURE
                    : MediaStore.ACTION_IMAGE_CAPTURE);
            activity.startActivity(intent);
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("launchSystemCamera skipped: " + t.getMessage());
            return false;
        }
    }

    // ── 8. Clean Inbox Subtabs & Anti-Spinner ───────────────────────────────

    public static boolean shouldHideInboxSubtabs() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_CLEAN_INBOX_SUBTABS);
    }

    /**
     * Attaches a lightweight layout observer on {@code MainActivity} that collapses Messenger's
     * stuck {@code "Đang tải thêm đoạn chat"} / {@code "Loading more chats"} pagination footer
     * spinner when {@code X0R_CLEAN_INBOX_SUBTABS} is active.
     */
    public static void attachInboxAntiSpinner(final Activity activity) {
        if (activity == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_CLEAN_INBOX_SUBTABS)) {
            return;
        }
        if (Boolean.TRUE.equals(ANTI_SPINNER_ATTACHED.put(activity, Boolean.TRUE))) {
            sweepStuckInboxSpinner(activity.getWindow().getDecorView());
            return;
        }
        try {
            final View decor = activity.getWindow().getDecorView();
            decor.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_CLEAN_INBOX_SUBTABS)) return;
                    sweepStuckInboxSpinner(decor);
                }
            });
            sweepStuckInboxSpinner(decor);
        } catch (Throwable ignored) {}
    }

    static boolean isStuckInboxSpinnerDescription(CharSequence desc) {
        if (desc == null || desc.length() == 0) return false;
        String low = desc.toString().toLowerCase(Locale.ROOT);
        return low.contains("đang tải thêm đoạn chat")
                || low.contains("loading more chats")
                || low.contains("loading more messages");
    }

    private static void sweepStuckInboxSpinner(View root) {
        if (root == null) return;
        if (isStuckInboxSpinnerDescription(root.getContentDescription())) {
            if (root.getVisibility() != View.GONE) {
                root.setVisibility(View.GONE);
            }
            return;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                sweepStuckInboxSpinner(vg.getChildAt(i));
            }
        }
    }

    public static void resetCaches() {
        cachedPins = null;
    }

    public static void clearTestState() {
        cachedPins = null;
    }
}
