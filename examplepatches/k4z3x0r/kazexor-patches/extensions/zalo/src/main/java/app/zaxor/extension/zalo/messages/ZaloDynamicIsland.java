/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/ZaloDynamicIsland.java
// Java / Android API 26+ / Clean-room Dynamic Island & Magic Capsule notification bridge (Issues #217, #222)

package app.zaxor.extension.zalo.messages;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraMotion;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Clean-room Dynamic Island / Magic Capsule notification enhancer for Zalo (Issues #217, #222).
 *
 * <p>When enabled in Zaxor Settings (opt-in, default OFF):
 * <ol>
 *   <li>Populates Android 16/17 Live Updates / Promoted Ongoing metadata
 *       ({@code android.requestPromotedOngoing}, {@code android.shortCriticalText}) paired with
 *       manifest {@code POST_PROMOTED_NOTIFICATIONS} so Honor MagicOS Magic Capsule, Samsung Now Bar,
 *       and Android 16+ Live Updates list Zalo in system Settings and display capsule notifications
 *       even when Zalo is in the background.</li>
 *   <li>Docks a sleek, spring-animated Obsidian Dynamic Island capsule flush with the camera
 *       punch-hole cutout whenever Zalo is in the foreground, automatically dismissing stale call
 *       capsules across Activity transitions so notifications never stick on screen.</li>
 * </ol>
 */
public final class ZaloDynamicIsland {

    public static final String PREF_KEY = "zaxor_dynamic_island_notif";
    private static final String EXTRA_REQUEST_PROMOTED_ONGOING = "android.requestPromotedOngoing";
    private static final String EXTRA_SHORT_CRITICAL_TEXT = "android.shortCriticalText";
    private static final String ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS =
            "android.settings.APP_NOTIFICATION_PROMOTION_SETTINGS";
    private static final String CAPSULE_TAG = "zaxor_zalo_dynamic_island_pill";
    private static final long MSG_DISPLAY_MS = 4000L;
    private static final long CALL_DISPLAY_MS = 3200L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile WeakReference<View> activePillRef = new WeakReference<>(null);
    private static volatile String lastCapsuleKey = "";
    private static volatile long lastCapsuleAtMs = 0L;

    private ZaloDynamicIsland() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        try {
            return ZaxorPrefs.bool(context, PREF_KEY, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Dismisses any active in-app Dynamic Island capsule immediately when Master Pause is enabled. */
    public static void onMasterPauseChanged(boolean paused) {
        if (paused) {
            try {
                lastCapsuleKey = "";
                MAIN.post(ZaloDynamicIsland::dismissActiveCapsuleNow);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        try {
            ZaxorPrefs.of(context).edit().putBoolean(PREF_KEY, enabled).apply();
            if (!enabled) {
                MAIN.post(ZaloDynamicIsland::dismissActiveCapsuleNow);
            } else if (Build.VERSION.SDK_INT >= 36 && !Api36LiveUpdate.canPostPromoted(context)) {
                openPromotedNotificationSettings(context);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Opens Android 16/17 Live Updates / Magic Capsule permission screen for Zalo when needed. */
    public static void openPromotedNotificationSettings(Context context) {
        if (context == null) return;
        try {
            MAIN.post(ZaloDynamicIsland::dismissActiveCapsuleNow);
            Intent intent = new Intent(ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS);
            if (intent.resolveActivity(context.getPackageManager()) == null) {
                intent.setAction(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            }
            intent.putExtra("android.provider.extra.APP_PACKAGE", context.getPackageName());
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(intent);
                Toast.makeText(
                        context,
                        "Bật quyền Live Updates / Magic Capsule cho Zalo để hiện Đảo Động ngoài app",
                        Toast.LENGTH_LONG
                ).show();
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean hasInlineReply(Notification notification) {
        if (notification.actions == null) return false;
        for (Notification.Action action : notification.actions) {
            if (action == null) continue;
            android.app.RemoteInput[] inputs = action.getRemoteInputs();
            if (inputs != null && inputs.length > 0) return true;
        }
        return false;
    }

    /**
     * Enhances an outgoing Zalo {@link Notification} with Dynamic Island / Magic Capsule metadata
     * and docks the in-app frosted capsule pill onto the camera cutout when Zalo is foregrounded.
     */
    public static Notification enhanceNotification(Context context, Notification notification, boolean stealthMasked) {
        if (context == null || notification == null || !isEnabled(context)) {
            return notification;
        }
        try {
            // #242: Leave the original call and the system permission prompt untouched.
            if (Build.VERSION.SDK_INT >= 36 && !Api36LiveUpdate.canPostPromoted(context)) {
                MAIN.post(ZaloDynamicIsland::dismissActiveCapsuleNow);
                return notification;
            }
            Bundle extras = notification.extras;
            if (extras == null) {
                extras = new Bundle();
                notification.extras = extras;
            }
            boolean isCall = Notification.CATEGORY_CALL.equals(notification.category)
                    || notification.fullScreenIntent != null;
            CharSequence rawTitle = extras.getCharSequence(Notification.EXTRA_TITLE);
            CharSequence rawText = extras.getCharSequence(Notification.EXTRA_TEXT);
            CharSequence rawBigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
            String title = stealthMasked ? "Zalo" : safeTrim(rawTitle, "Zalo");
            String body = stealthMasked
                    ? (isCall ? "Incoming call" : "New message")
                    : safeTrim(rawText != null && rawText.length() > 0 ? rawText : rawBigText,
                            isCall ? "Incoming call" : "New message");

            // Issue #222: If this notification signals an ended/cancelled call, immediately
            // dismiss any lingering in-app call capsule instead of leaving it stuck on screen.
            // Issue #242: Missed-call notifications (including Vietnamese "bỏ lỡ cuộc gọi" /
            // "cuộc gọi thoại nhỡ" / "cuộc gọi video nhỡ" / "gọi nhỡ") are allowed back into the
            // Dynamic Island capsule as a promoted notification (never ringing).
            String channelId = Build.VERSION.SDK_INT >= 26 ? notification.getChannelId() : "";
            boolean isMissedCall = isMissedCallText(title, body)
                    || isMissedCallText(title, rawBigText != null ? rawBigText.toString() : "")
                    || isMissedCallChannel(channelId);
            if (isCallEndedText(title, body)) {
                MAIN.post(ZaloDynamicIsland::dismissActiveCapsuleNow);
                return notification;
            }

            // #242: Keep ringing incoming calls untouched (never attach promoted metadata or
            // in-app capsule during ringing) so MagicOS never pops a touch-locked permission prompt
            // over full-screen incoming call UIs.
            boolean isRingingCall = !isMissedCall && isCall && (notification.fullScreenIntent != null
                    || !isOngoingCallStatus(notification, title, body));
            if (isRingingCall) {
                MAIN.post(ZaloDynamicIsland::dismissActiveCapsuleNow);
                return notification;
            }

            // #242: Never attach promoted-ongoing metadata or FLAG_ONGOING_EVENT to message
            // notifications that carry Inline Reply (RemoteInput) actions, because MagicOS /
            // Android 16+ Live Update templates strip Quick Reply buttons from promoted notifications.
            boolean inlineReply = hasInlineReply(notification);
            if (!inlineReply || isMissedCall) {
                extras.putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, true);
                extras.putCharSequence(EXTRA_SHORT_CRITICAL_TEXT, buildShortCriticalText(title, isCall || isMissedCall));
                if (isMissedCall) {
                    notification.flags |= Notification.FLAG_ONGOING_EVENT;
                }
                if (notification.tickerText == null || notification.tickerText.length() == 0) {
                    notification.tickerText = title + ": " + body;
                }
            }

            // Issue #222: Once the user picks up a call (ZmInCallActivity / GroupCallActivity) or
            // Zalo posts an ongoing call status/timer notification, dismiss any in-app capsule
            // immediately and never show a redundant "Ongoing call" pill over the call screen.
            Activity act = ZaloEnv.resumedActivity(context);
            if (isCall && (isInCallActivity(act) || isOngoingCallStatus(notification, title, body))) {
                MAIN.post(ZaloDynamicIsland::dismissActiveCapsuleNow);
                return notification;
            }

            // Deduplicate rapid duplicate posts within 1.2s for the exact same title+body.
            long now = System.currentTimeMillis();
            String key = title + "|" + body + "|" + isCall;
            if (key.equals(lastCapsuleKey) && (now - lastCapsuleAtMs) < 1200L) {
                return notification;
            }
            lastCapsuleKey = key;
            lastCapsuleAtMs = now;

            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                final PendingIntent action = notification.contentIntent;
                MAIN.post(() -> showInAppCapsule(act, title, body, isCall, action));
            }
        } catch (Throwable ignored) {
        }
        return notification;
    }

    static boolean isInCallActivity(Activity activity) {
        if (activity == null) return false;
        String name = activity.getClass().getName();
        return name.contains("ZmInCallActivity")
                || name.contains("GroupCallActivity")
                || name.contains("VoipInCall");
    }

    static boolean isOngoingCallStatus(Notification notification, String title, String body) {
        if (body != null && body.matches("^\\d{1,2}:\\d{2}(:\\d{2})?$")) {
            return true;
        }
        boolean ongoingFlag = notification != null && (notification.flags & Notification.FLAG_ONGOING_EVENT) != 0;
        String combined = ((title != null ? title : "") + " " + (body != null ? body : "")).toLowerCase(Locale.ROOT);
        boolean looksIncoming = combined.contains("cuộc gọi đến")
                || combined.contains("đang đổ chuông")
                || combined.contains("incoming call")
                || combined.contains("ringing");
        if (looksIncoming) return false;
        if (combined.contains("đang gọi")
                || combined.contains("trong cuộc gọi")
                || combined.contains("cuộc gọi đang diễn ra")
                || combined.contains("ongoing call")
                || combined.contains("call in progress")
                || combined.contains("tap to return to call")
                || combined.contains("chạm để quay lại cuộc gọi")) {
            return true;
        }
        return ongoingFlag && notification.fullScreenIntent == null;
    }

    static boolean isMissedCallChannel(String channelId) {
        if (channelId == null || channelId.isEmpty()) return false;
        String low = channelId.toLowerCase(Locale.ROOT);
        return low.contains("miss_call") || low.contains("missed") || low.contains("miss");
    }

    static boolean isMissedCallText(String title, String body) {
        String combined = ((title != null ? title : "") + " " + (body != null ? body : "")).toLowerCase(Locale.ROOT);
        return combined.contains("cuộc gọi nhỡ")
                || combined.contains("gọi nhỡ")
                || combined.contains("bỏ lỡ cuộc gọi")
                || combined.contains("bỏ lỡ một cuộc gọi")
                || combined.contains("nhỡ cuộc gọi")
                || combined.contains("cuộc gọi thoại nhỡ")
                || combined.contains("cuộc gọi video nhỡ")
                || combined.contains("missed call")
                || combined.contains("missed a call")
                || combined.contains("missed voice call")
                || combined.contains("missed video call");
    }

    static boolean isCallEndedText(String title, String body) {
        String combined = ((title != null ? title : "") + " " + (body != null ? body : "")).toLowerCase(Locale.ROOT);
        return combined.contains("đã kết thúc")
                || combined.contains("kết thúc cuộc gọi")
                || combined.contains("call ended")
                || combined.contains("ended call")
                || combined.contains("declined");
    }

    static String buildShortCriticalText(String title, boolean isCall) {
        String clean = (title == null || title.trim().isEmpty()) ? "Zalo" : title.trim();
        String prefix = isCall ? "📞 " : "Zalo · ";
        String joined = prefix + clean;
        if (joined.length() > 24) {
            return joined.substring(0, 23) + "…";
        }
        return joined;
    }

    private static String safeTrim(CharSequence cs, String fallback) {
        if (cs == null) return fallback;
        String s = cs.toString().trim();
        return s.isEmpty() ? fallback : s;
    }

    /** Immediately removes any active Dynamic Island pill from whichever Activity DecorView hosts it. */
    public static void dismissActiveCapsuleNow() {
        try {
            View prev = activePillRef.get();
            activePillRef = new WeakReference<>(null);
            if (prev != null) {
                prev.animate().cancel();
                ViewParent p = prev.getParent();
                if (p instanceof ViewGroup) {
                    ((ViewGroup) p).removeView(prev);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static void showInAppCapsule(
            final Activity activity,
            final String title,
            final String body,
            final boolean isCall,
            final PendingIntent contentIntent
    ) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null
                    || !isEnabled(activity)) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 36 && (!activity.hasWindowFocus()
                    || !Api36LiveUpdate.canPostPromoted(activity))) {
                dismissActiveCapsuleNow();
                return;
            }
            if (isCall && isInCallActivity(activity)) {
                dismissActiveCapsuleNow();
                return;
            }
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final ViewGroup root = (ViewGroup) decor;

            // Always remove any previous pill (even if attached to another Activity's DecorView)
            // so a call capsule can NEVER stay orphaned/stuck after hanging up (#222).
            dismissActiveCapsuleNow();
            View existing = root.findViewWithTag(CAPSULE_TAG);
            if (existing != null) {
                root.removeView(existing);
            }

            float d = activity.getResources().getDisplayMetrics().density;
            final LinearLayout pill = new LinearLayout(activity);
            pill.setTag(CAPSULE_TAG);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            int padH = Math.round(14f * d);
            int padV = Math.round(8f * d);
            pill.setPadding(padH, padV, padH, padV);

            // True Dynamic Island obsidian capsule flush with the camera cutout (#222).
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFA000000);
            bg.setCornerRadius(24f * d);
            bg.setStroke(Math.max(1, Math.round(1f * d)), isCall ? 0xCC34D399 : 0x5560A5FA);
            pill.setBackground(bg);
            pill.setElevation(16f * d);

            TextView badge = new TextView(activity);
            badge.setText(isCall ? "📞" : "💬");
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.rightMargin = Math.round(8f * d);
            pill.addView(badge, badgeLp);

            LinearLayout textCol = new LinearLayout(activity);
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView tvTitle = new TextView(activity);
            tvTitle.setText(title);
            tvTitle.setTextColor(Color.WHITE);
            tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
            tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvTitle.setSingleLine(true);
            tvTitle.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(tvTitle);

            TextView tvBody = new TextView(activity);
            tvBody.setText(body);
            tvBody.setTextColor(0xCCCBD5E1);
            tvBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);
            tvBody.setSingleLine(true);
            tvBody.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(tvBody);

            pill.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView closeBtn = new TextView(activity);
            closeBtn.setText("✕");
            closeBtn.setTextColor(0x99CBD5E1);
            closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            closeBtn.setPadding(Math.round(8f * d), Math.round(2f * d), Math.round(2f * d), Math.round(2f * d));
            closeBtn.setOnClickListener(v -> dismissCapsule(pill));
            pill.addView(closeBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Issue #222: Position cleanly below the status bar / camera cutout bottom edge so the
            // in-app capsule never overlaps the system clock, Wi-Fi, or battery indicators.
            int topMargin = Math.round(36f * d);
            int statusBarHeight = getStatusBarHeight(activity);
            if (statusBarHeight > 0) {
                topMargin = statusBarHeight + Math.round(6f * d);
            }
            if (Build.VERSION.SDK_INT >= 28) {
                int cutoutBottom = Api28Cutout.cutoutBottomEdge(decor);
                if (cutoutBottom > 0) {
                    topMargin = Math.max(topMargin, cutoutBottom + Math.round(6f * d));
                }
            }
            int maxWidth = Math.min(
                    Math.round(296f * d),
                    activity.getResources().getDisplayMetrics().widthPixels - Math.round(32f * d));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    maxWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.topMargin = topMargin;
            pill.setLayoutParams(lp);

            pill.setOnClickListener(v -> {
                dismissCapsule(pill);
                if (contentIntent != null) {
                    try {
                        contentIntent.send();
                    } catch (Throwable ignored) {
                    }
                }
            });

            pill.setAlpha(0f);
            pill.setTranslationY(-18f * d);
            pill.setScaleX(0.84f);
            pill.setScaleY(0.84f);
            root.addView(pill);
            activePillRef = new WeakReference<>(pill);

            pill.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(240L)
                    .setInterpolator(AuroraMotion.SPRING_EXPRESSIVE)
                    .start();

            // Per-view self-timed dismissal so changing Activities can never orphan or stick a capsule (#222).
            final Runnable selfDismiss = () -> dismissCapsule(pill);
            pill.postDelayed(selfDismiss, isCall ? CALL_DISPLAY_MS : MSG_DISPLAY_MS);
            pill.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) { }
                @Override public void onViewDetachedFromWindow(View v) {
                    v.removeCallbacks(selfDismiss);
                    if (activePillRef.get() == v) {
                        activePillRef = new WeakReference<>(null);
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void dismissCapsule(final View pill) {
        if (pill == null) return;
        try {
            ViewParent parent = pill.getParent();
            if (!(parent instanceof ViewGroup)) return;
            final ViewGroup root = (ViewGroup) parent;
            if (activePillRef.get() == pill) {
                activePillRef = new WeakReference<>(null);
            }
            pill.animate()
                    .alpha(0f)
                    .translationY(-16f * pill.getResources().getDisplayMetrics().density)
                    .scaleX(0.88f)
                    .scaleY(0.88f)
                    .setDuration(170L)
                    .withEndAction(() -> {
                        try {
                            root.removeView(pill);
                        } catch (Throwable ignored) {
                        }
                    })
                    .start();
        } catch (Throwable ignored) {
        }
    }

    private static int getStatusBarHeight(Context context) {
        try {
            int resId = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
            return resId > 0 ? context.getResources().getDimensionPixelSize(resId) : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Outlined API 28+ DisplayCutout helper so AnimalSniffer API 26 verification stays 100% clean. */
    private static final class Api28Cutout {
        @TargetApi(28)
        static int cutoutBottomEdge(View decor) {
            try {
                WindowInsets insets = decor.getRootWindowInsets();
                if (insets == null) return -1;
                DisplayCutout cutout = insets.getDisplayCutout();
                if (cutout == null) return -1;
                int maxBottom = cutout.getSafeInsetTop();
                List<Rect> rects = cutout.getBoundingRects();
                if (rects != null) {
                    for (Rect r : rects) {
                        if (r != null && r.top >= 0 && r.bottom > maxBottom) {
                            maxBottom = r.bottom;
                        }
                    }
                }
                return maxBottom;
            } catch (Throwable ignored) {
                return -1;
            }
        }
    }

    /** Outlined API 36+ Live Updates / Promoted Notification helper (AnimalSniffer API 26 safe). */
    private static final class Api36LiveUpdate {
        @TargetApi(36)
        static boolean canPostPromoted(Context context) {
            try {
                NotificationManager nm = context.getSystemService(NotificationManager.class);
                if (nm == null) return false;
                Object res = nm.getClass().getMethod("canPostPromotedNotifications").invoke(nm);
                return Boolean.TRUE.equals(res);
            } catch (Throwable ignored) {
                return false;
            }
        }
    }
}
