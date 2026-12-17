/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerWave17ApexHelpers.java
// Java / Android API 26+ / Clean-Room Wave O: FULL APEX 12-Feature Engine (iOS 27.3 RC + Daily Utility)
package app.zaxor.extension.messenger;

import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.ActivityOptions;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.RemoteInput;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Clean-room non-root Wave O FULL APEX runtime engine (12 features -> 237 total Messenger patches):
 * <ul>
 *   <li>#1 Live Activity ongoing call island (MM:SS ticking pill + 1-tap End/Open)</li>
 *   <li>#2 Liquid Glass iMessage chat bubbles (translucent specular depth)</li>
 *   <li>#3 Liquid Glass reaction context pill (frosted emoji tray + spring pop)</li>
 *   <li>#4 iOS 27 Liquid Glass PIN lock screen (circular frosted passcode keypad)</li>
 *   <li>#5 Aurora gradient Story rings &amp; glass inbox cards</li>
 *   <li>#6 iOS 27 Message Dynamic Island &amp; inline Ghost Quick Reply (RemoteInput)</li>
 *   <li>#7 VIP keyword-only group alert filter (silences noisy groups unless keyword hit)</li>
 *   <li>#8 Stranger &amp; spam call shield + 1-tap callback/busy reply</li>
 *   <li>#9 Driving &amp; gaming auto-responder (Bluetooth/fullscreen detection)</li>
 *   <li>#10 Cross-app floating reference pin (draggable Liquid Glass mini-card)</li>
 *   <li>#11 Sensitive message recall countdown (1m / 5m / 30m local reminder)</li>
 *   <li>#12 On-device storage &amp; chat insights (100% offline cache breakdown)</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class MessengerWave17ApexHelpers {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String GROUP_SILENT_CH = "zaxor_vip_group_silent_min";
    private static final String RECALL_ALERT_CH = "zaxor_recall_timer_alerts";
    private static final AtomicInteger RECALL_NOTIF_SEQ = new AtomicInteger(42000);
    private static final Map<String, Long> DRIVING_LAST_REPLY_MS = new ConcurrentHashMap<>();

    // #1 Live Activity ongoing call pill state
    private static volatile View ongoingPillView;
    private static volatile WindowManager ongoingPillWm;
    private static volatile long ongoingCallStartElapsedMs = 0L;
    private static volatile PendingIntent ongoingHangUpPi;
    private static volatile PendingIntent ongoingContentPi;
    private static volatile TextView ongoingTimerTv;
    private static final Runnable ONGOING_TICK = new Runnable() {
        @Override
        public void run() {
            TextView tv = ongoingTimerTv;
            if (tv == null || ongoingPillView == null) return;
            long sec = Math.max(0L, (SystemClock.elapsedRealtime() - ongoingCallStartElapsedMs) / 1000L);
            tv.setText(formatDurationMmSs(sec));
            MAIN.postDelayed(this, 1000L);
        }
    };

    // #6 Message Dynamic Island state
    private static volatile View msgIslandView;
    private static volatile WindowManager msgIslandWm;
    private static final Runnable MSG_ISLAND_AUTO_HIDE = MessengerWave17ApexHelpers::dismissMessageIsland;

    // #10 Cross-app floating reference pin state
    private static volatile View refPinView;
    private static volatile WindowManager refPinWm;

    private MessengerWave17ApexHelpers() {}

    // ── #1 Live Activity Ongoing Call Island ──────────────────────────────────────────────────

    public static void showOngoingCallLiveActivity(Context ctx, String caller, PendingIntent hangUpPi, PendingIntent contentPi) {
        if (ctx == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_IOS_ONGOING_CALL_PILL)) return;
        if (!Settings.canDrawOverlays(ctx)) return;
        ongoingHangUpPi = hangUpPi;
        ongoingContentPi = contentPi;
        if (ongoingCallStartElapsedMs == 0L) {
            ongoingCallStartElapsedMs = SystemClock.elapsedRealtime();
        }
        final Context appCtx = ctx.getApplicationContext();
        final String label = (caller != null && !caller.trim().isEmpty()) ? caller.trim() : "Messenger";
        MAIN.post(() -> showOngoingPillInternal(appCtx, label));
    }

    public static void dismissOngoingCallLiveActivity() {
        MAIN.removeCallbacks(ONGOING_TICK);
        ongoingCallStartElapsedMs = 0L;
        ongoingTimerTv = null;
        final View v = ongoingPillView;
        final WindowManager wm = ongoingPillWm;
        ongoingPillView = null;
        ongoingPillWm = null;
        if (v != null && wm != null) {
            try { wm.removeViewImmediate(v); } catch (Throwable ignored) {}
        }
    }

    private static void showOngoingPillInternal(final Context ctx, final String caller) {
        try {
            if (ongoingPillView != null) return;
            final WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) return;

            final LinearLayout pill = new LinearLayout(ctx);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setPadding(dp(ctx, 12), dp(ctx, 7), dp(ctx, 10), dp(ctx, 7));
            pill.setElevation(dp(ctx, 18));

            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xEA0B0F17, 0xF5000000}
            );
            bg.setCornerRadius(dp(ctx, 24));
            bg.setStroke(Math.max(2, dp(ctx, 1)), 0x5530D158);
            pill.setBackground(bg);

            TextView dot = new TextView(ctx);
            dot.setText("●");
            dot.setTextColor(0xFF30D158);
            dot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dotLp.rightMargin = dp(ctx, 6);
            pill.addView(dot, dotLp);

            TextView nameTv = new TextView(ctx);
            nameTv.setText(caller);
            nameTv.setTextColor(Color.WHITE);
            nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            nameTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            nameTv.setMaxWidth(dp(ctx, 120));
            nameTv.setSingleLine(true);
            nameTv.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nameLp.rightMargin = dp(ctx, 8);
            pill.addView(nameTv, nameLp);

            TextView timerTv = new TextView(ctx);
            timerTv.setText("00:00");
            timerTv.setTextColor(0xFF86EFAC);
            timerTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            timerTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tLp.rightMargin = dp(ctx, 10);
            pill.addView(timerTv, tLp);
            ongoingTimerTv = timerTv;

            TextView hangBtn = new TextView(ctx);
            hangBtn.setText("✕");
            hangBtn.setTextColor(Color.WHITE);
            hangBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            hangBtn.setTypeface(Typeface.DEFAULT_BOLD);
            hangBtn.setGravity(Gravity.CENTER);
            GradientDrawable hBg = new GradientDrawable();
            hBg.setShape(GradientDrawable.OVAL);
            hBg.setColor(0xFFFF3B30);
            hangBtn.setBackground(hBg);
            hangBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                sendPendingIntentAllowBal(ongoingHangUpPi);
                dismissOngoingCallLiveActivity();
            });
            pill.addView(hangBtn, new LinearLayout.LayoutParams(dp(ctx, 24), dp(ctx, 24)));

            pill.setOnClickListener(v -> sendPendingIntentAllowBal(ongoingContentPi));

            int type = Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    type,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
            );
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.y = dp(ctx, 8);
            if (Build.VERSION.SDK_INT >= 30) Api30Helper.enableCutoutAlways(lp);
            else if (Build.VERSION.SDK_INT >= 28) Api28Helper.enableCutout(lp);
            if (Build.VERSION.SDK_INT >= 31) Api31Helper.applyBlur(lp, dp(ctx, 24));

            wm.addView(pill, lp);
            ongoingPillView = pill;
            ongoingPillWm = wm;
            MAIN.removeCallbacks(ONGOING_TICK);
            MAIN.post(ONGOING_TICK);
        } catch (Throwable t) {
            MessengerLogger.w("Ongoing Live Activity failed: " + t.getMessage());
        }
    }

    // ── #2 Liquid Glass Chat Bubbles, #3 Reaction Pill, #5 Aurora Story Rings ─────────────────

    public static void applyApexVisualPolish(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean bubbles = MessengerSettings.isActive(MessengerPatchFeature.X0R_LIQUID_GLASS_CHAT_BUBBLES);
        boolean reactions = MessengerSettings.isActive(MessengerPatchFeature.X0R_LIQUID_GLASS_REACTION_PILL);
        boolean rings = MessengerSettings.isActive(MessengerPatchFeature.X0R_AURORA_STORY_RINGS);
        if (!bubbles && !reactions && !rings) return;

        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        boolean dark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        decor.post(() -> {
            try {
                polishSubtree((ViewGroup) decor, dark, bubbles, reactions, rings, 0);
            } catch (Throwable ignored) {}
        });
    }

    private static void polishSubtree(
            ViewGroup group, boolean dark, boolean bubbles, boolean reactions, boolean rings, int depth
    ) {
        if (group == null || depth > 14) return;
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            CharSequence cd = child.getContentDescription();
            String desc = cd != null ? cd.toString().toLowerCase(Locale.US) : "";
            String cls = child.getClass().getSimpleName().toLowerCase(Locale.US);

            if (reactions && (desc.contains("reaction") || desc.contains("cảm xúc") || cls.contains("reaction"))) {
                if (child.getBackground() != null && !"zaxor_react_glass".equals(child.getTag())) {
                    child.setTag("zaxor_react_glass");
                    child.setBackground(makeOpticalGlassDrawable(child.getContext(), dark, dp(child.getContext(), 26), 0x38FFFFFF));
                    child.setScaleX(0.85f);
                    child.setScaleY(0.85f);
                    child.animate().scaleX(1f).scaleY(1f).setDuration(240L)
                            .setInterpolator(new OvershootInterpolator(1.2f)).start();
                }
            } else if (rings && (desc.contains("story") || desc.contains("tin của") || cls.contains("montage"))) {
                if (child.getWidth() > 0 && child.getWidth() <= dp(child.getContext(), 92)
                        && Math.abs(child.getWidth() - child.getHeight()) <= dp(child.getContext(), 10)
                        && !"zaxor_aurora_ring".equals(child.getTag())) {
                    child.setTag("zaxor_aurora_ring");
                    GradientDrawable halo = new GradientDrawable(
                            GradientDrawable.Orientation.TL_BR,
                            new int[]{0x4400C6FF, 0x446366F1, 0x44EC4899}
                    );
                    halo.setShape(GradientDrawable.OVAL);
                    halo.setStroke(dp(child.getContext(), 2), 0xCC60A5FA);
                    child.setForeground(halo);
                }
            } else if (bubbles && cls.contains("messagebubble") && !"zaxor_bubble_glass".equals(child.getTag())) {
                child.setTag("zaxor_bubble_glass");
                child.setBackground(makeOpticalGlassDrawable(child.getContext(), dark, dp(child.getContext(), 20), 0x44FFFFFF));
            }

            if (child instanceof ViewGroup) {
                polishSubtree((ViewGroup) child, dark, bubbles, reactions, rings, depth + 1);
            }
        }
    }

    private static Drawable makeOpticalGlassDrawable(Context ctx, boolean dark, int radiusPx, int strokeColor) {
        GradientDrawable base = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                dark ? new int[]{0xB8182030, 0xCC0D121D} : new int[]{0xD8FFFFFF, 0xC8F1F5F9}
        );
        base.setCornerRadius(radiusPx);
        base.setStroke(Math.max(1, dp(ctx, 1)), strokeColor);

        GradientDrawable sheen = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x2EFFFFFF, 0x05FFFFFF, 0x00000000}
        );
        sheen.setCornerRadius(radiusPx);
        return new LayerDrawable(new Drawable[]{base, sheen});
    }

    // ── #4 iOS 27 Liquid Glass PIN Lock Screen ────────────────────────────────────────────────

    public static void showIosGlassPinLockDialog(final Context ctx, final String title, final Runnable onUnlocked) {
        if (ctx == null) return;
        MAIN.post(() -> {
            try {
                final StringBuilder entered = new StringBuilder();
                LinearLayout root = new LinearLayout(ctx);
                root.setOrientation(LinearLayout.VERTICAL);
                root.setGravity(Gravity.CENTER_HORIZONTAL);
                root.setPadding(dp(ctx, 22), dp(ctx, 26), dp(ctx, 22), dp(ctx, 22));
                root.setBackground(makeOpticalGlassDrawable(ctx, true, dp(ctx, 28), 0x44FFFFFF));

                TextView titleTv = new TextView(ctx);
                titleTv.setText(title != null ? title : MessengerI18n.t("Khóa Kính Lỏng iOS 27", "iOS 27 Liquid Glass Lock"));
                titleTv.setTextColor(Color.WHITE);
                titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
                titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                titleTv.setGravity(Gravity.CENTER);
                root.addView(titleTv);

                final TextView dotsTv = new TextView(ctx);
                dotsTv.setText("○  ○  ○  ○");
                dotsTv.setTextColor(0xFF93C5FD);
                dotsTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
                dotsTv.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                dlp.topMargin = dp(ctx, 12);
                dlp.bottomMargin = dp(ctx, 18);
                root.addView(dotsTv, dlp);

                final AlertDialog dlg = new AlertDialog.Builder(ctx).setView(root).create();

                GridLayout pad = new GridLayout(ctx);
                pad.setColumnCount(3);
                pad.setRowCount(4);
                String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "✕", "0", "⌫"};
                int kSize = dp(ctx, 64);
                for (final String k : keys) {
                    TextView btn = new TextView(ctx);
                    btn.setText(k);
                    btn.setTextColor(Color.WHITE);
                    btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
                    btn.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
                    btn.setGravity(Gravity.CENTER);
                    GradientDrawable kBg = new GradientDrawable();
                    kBg.setShape(GradientDrawable.OVAL);
                    kBg.setColor(0x28FFFFFF);
                    kBg.setStroke(dp(ctx, 1), 0x44FFFFFF);
                    btn.setBackground(kBg);
                    GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
                    glp.width = kSize;
                    glp.height = kSize;
                    glp.setMargins(dp(ctx, 8), dp(ctx, 8), dp(ctx, 8), dp(ctx, 8));
                    btn.setOnClickListener(v -> {
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        if ("✕".equals(k)) {
                            dlg.dismiss();
                            return;
                        }
                        if ("⌫".equals(k)) {
                            if (entered.length() > 0) entered.deleteCharAt(entered.length() - 1);
                        } else if (entered.length() < 4) {
                            entered.append(k);
                        }
                        StringBuilder d = new StringBuilder();
                        for (int i = 0; i < 4; i++) {
                            if (i > 0) d.append("  ");
                            d.append(i < entered.length() ? "●" : "○");
                        }
                        dotsTv.setText(d.toString());
                        if (entered.length() == 4) {
                            dlg.dismiss();
                            if (onUnlocked != null) onUnlocked.run();
                            else Toast.makeText(ctx, MessengerI18n.t("✓ Đã mở khóa Kính Lỏng iOS 27", "✓ Unlocked iOS 27 Liquid Glass"), Toast.LENGTH_SHORT).show();
                        }
                    });
                    pad.addView(btn, glp);
                }
                root.addView(pad, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                Window w = dlg.getWindow();
                if (w != null) {
                    w.setBackgroundDrawableResource(android.R.color.transparent);
                    if (Build.VERSION.SDK_INT >= 31) Api31Helper.applyWindowBlur(w, dp(ctx, 36));
                }
                dlg.show();
            } catch (Throwable t) {
                MessengerLogger.w("iOS Glass PIN Lock failed: " + t.getMessage());
            }
        });
    }

    // ── #6 iOS 27 Message Dynamic Island + Inline Ghost Quick Reply ───────────────────────────

    public static void onIncomingMessageNotification(
            Context ctx, String sender, String body, Notification.Action replyAction, PendingIntent contentPi
    ) {
        if (ctx == null || body == null || body.trim().isEmpty()) return;

        // #7 VIP Keyword-Only Group Alert Filter: suppress noisy group chatter unless a VIP keyword matches
        if (MessengerSettings.isActive(MessengerPatchFeature.X0R_VIP_GROUP_KEYWORD_FILTER)) {
            boolean looksLikeGroup = sender != null && (sender.contains(":") || sender.contains("•") || sender.contains(","));
            if (shouldSilenceNoisyGroupMessage(looksLikeGroup, sender, body, MessengerSettings.getKeywordShieldCsv())) {
                return;
            }
        }

        // #9 Driving & Gaming auto-responder check
        if (MessengerSettings.isActive(MessengerPatchFeature.X0R_DRIVING_GAMING_RESPONDER)
                && replyAction != null && isDrivingOrGamingContext(ctx)) {
            dispatchDrivingAutoReply(ctx, sender, replyAction);
        }

        // #6 Message Dynamic Island
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_IOS_MESSAGE_ISLAND)) return;
        if (!Settings.canDrawOverlays(ctx)) return;
        final Context appCtx = ctx.getApplicationContext();
        final String safeSender = (sender != null && !sender.trim().isEmpty()) ? sender.trim() : "Messenger";
        MAIN.post(() -> showMessageIslandInternal(appCtx, safeSender, body.trim(), replyAction, contentPi));
    }

    public static void showMessageIslandPreview(Context ctx) {
        if (ctx == null) return;
        MAIN.post(() -> showMessageIslandInternal(
                ctx.getApplicationContext(),
                MessengerI18n.t("Đại Ca Tú", "Messenger"),
                MessengerI18n.t("Đảo tin nhắn Kính Lỏng iOS 27 • Chạm để trả lời nhanh!", "iOS 27 Message Island • Tap for Ghost Quick Reply!"),
                null, null));
    }

    public static void dismissMessageIsland() {
        MAIN.removeCallbacks(MSG_ISLAND_AUTO_HIDE);
        final View v = msgIslandView;
        final WindowManager wm = msgIslandWm;
        msgIslandView = null;
        msgIslandWm = null;
        if (v != null && wm != null) {
            try { wm.removeViewImmediate(v); } catch (Throwable ignored) {}
        }
    }

    private static void showMessageIslandInternal(
            final Context ctx, final String sender, final String body,
            final Notification.Action replyAction, final PendingIntent contentPi
    ) {
        try {
            if (!Settings.canDrawOverlays(ctx)) return;
            dismissMessageIsland();
            final WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) return;

            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            int width = Math.min(dp(ctx, 384), (int) (dm.widthPixels * 0.93f));

            final LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(dp(ctx, 14), dp(ctx, 10), dp(ctx, 14), dp(ctx, 10));
            root.setElevation(dp(ctx, 22));
            root.setBackground(makeOpticalGlassDrawable(ctx, true, dp(ctx, 30), 0x55FFFFFF));

            LinearLayout topRow = new LinearLayout(ctx);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView av = new TextView(ctx);
            av.setText(sender.substring(0, 1).toUpperCase(Locale.US));
            av.setTextColor(Color.WHITE);
            av.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            av.setTypeface(Typeface.DEFAULT_BOLD);
            av.setGravity(Gravity.CENTER);
            GradientDrawable avBg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, new int[]{0xFF00C6FF, 0xFF006AFF});
            avBg.setShape(GradientDrawable.OVAL);
            av.setBackground(avBg);
            LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(ctx, 38), dp(ctx, 38));
            avLp.rightMargin = dp(ctx, 10);
            topRow.addView(av, avLp);

            LinearLayout col = new LinearLayout(ctx);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView sTv = new TextView(ctx);
            sTv.setText(sender);
            sTv.setTextColor(Color.WHITE);
            sTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            sTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            sTv.setSingleLine(true);
            col.addView(sTv);

            TextView bTv = new TextView(ctx);
            bTv.setText(body);
            bTv.setTextColor(0xFFD1D5DB);
            bTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            bTv.setMaxLines(2);
            bTv.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(bTv);
            topRow.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView closeBtn = new TextView(ctx);
            closeBtn.setText("✕");
            closeBtn.setTextColor(0xAAFFFFFF);
            closeBtn.setPadding(dp(ctx, 8), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));
            closeBtn.setOnClickListener(v -> dismissMessageIsland());
            topRow.addView(closeBtn);
            root.addView(topRow);

            // Inline Ghost Quick-Reply row (revealed on tap!)
            final LinearLayout replyRow = new LinearLayout(ctx);
            replyRow.setOrientation(LinearLayout.HORIZONTAL);
            replyRow.setGravity(Gravity.CENTER_VERTICAL);
            replyRow.setVisibility(View.GONE);
            replyRow.setPadding(0, dp(ctx, 8), 0, 0);

            final EditText input = new EditText(ctx);
            input.setHint(MessengerI18n.t("Trả lời nhanh ẩn đã xem...", "Ghost quick reply..."));
            input.setHintTextColor(0x88CBD5E1);
            input.setTextColor(Color.WHITE);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            input.setSingleLine(true);
            input.setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));
            GradientDrawable inBg = new GradientDrawable();
            inBg.setColor(0x22FFFFFF);
            inBg.setCornerRadius(dp(ctx, 18));
            input.setBackground(inBg);
            LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            inLp.rightMargin = dp(ctx, 8);
            replyRow.addView(input, inLp);

            TextView sendBtn = new TextView(ctx);
            sendBtn.setText("➤");
            sendBtn.setTextColor(Color.WHITE);
            sendBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            sendBtn.setGravity(Gravity.CENTER);
            GradientDrawable sBg = new GradientDrawable();
            sBg.setShape(GradientDrawable.OVAL);
            sBg.setColor(0xFF0084FF);
            sendBtn.setBackground(sBg);
            sendBtn.setOnClickListener(v -> {
                String txt = input.getText().toString().trim();
                if (txt.isEmpty()) return;
                if (replyAction != null) {
                    sendRemoteInputReply(ctx, replyAction, txt);
                } else {
                    Toast.makeText(ctx, MessengerI18n.t("✓ Đã gửi thử: ", "✓ Preview sent: ") + txt, Toast.LENGTH_SHORT).show();
                }
                dismissMessageIsland();
            });
            replyRow.addView(sendBtn, new LinearLayout.LayoutParams(dp(ctx, 36), dp(ctx, 36)));
            root.addView(replyRow);

            int type = Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            final WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    width,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    type,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
            );
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.y = dp(ctx, 34);
            if (Build.VERSION.SDK_INT >= 31) Api31Helper.applyBlur(lp, dp(ctx, 30));

            topRow.setOnClickListener(v -> {
                if (replyRow.getVisibility() == View.GONE) {
                    replyRow.setVisibility(View.VISIBLE);
                    lp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
                    try { wm.updateViewLayout(root, lp); } catch (Throwable ignored) {}
                    input.requestFocus();
                    MAIN.removeCallbacks(MSG_ISLAND_AUTO_HIDE);
                    MAIN.postDelayed(MSG_ISLAND_AUTO_HIDE, 25_000L);
                } else if (contentPi != null) {
                    sendPendingIntentAllowBal(contentPi);
                    dismissMessageIsland();
                }
            });

            root.setScaleX(0.35f);
            root.setScaleY(0.50f);
            root.setAlpha(0f);
            wm.addView(root, lp);
            msgIslandView = root;
            msgIslandWm = wm;
            root.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(300L)
                    .setInterpolator(new OvershootInterpolator(1.1f)).start();

            MAIN.removeCallbacks(MSG_ISLAND_AUTO_HIDE);
            MAIN.postDelayed(MSG_ISLAND_AUTO_HIDE, 6_500L);
        } catch (Throwable t) {
            MessengerLogger.w("Message Dynamic Island failed: " + t.getMessage());
        }
    }

    // ── #7 VIP Keyword-Only Group Alert Filter ────────────────────────────────────────────────

    public static boolean shouldSilenceNoisyGroupMessage(boolean isGroup, String sender, String body, String vipKeywordsCsv) {
        if (!isGroup) return false;
        if (vipKeywordsCsv == null || vipKeywordsCsv.trim().isEmpty()) return false;
        String haystack = ((sender != null ? sender : "") + " " + (body != null ? body : "")).toLowerCase(Locale.US);
        for (String raw : vipKeywordsCsv.split(",")) {
            String kw = raw.trim().toLowerCase(Locale.US);
            if (!kw.isEmpty() && haystack.contains(kw)) {
                return false; // VIP keyword hit -> allow alert!
            }
        }
        return true; // Noisy group chatter -> silence
    }

    // ── #8 Stranger & Spam Call Shield ────────────────────────────────────────────────────────

    public static boolean shouldShieldStrangerCall(String callerName, String vipWhitelistCsv) {
        if (callerName == null || callerName.trim().isEmpty()) return true;
        if (vipWhitelistCsv != null && !vipWhitelistCsv.trim().isEmpty()) {
            String low = callerName.toLowerCase(Locale.US);
            for (String raw : vipWhitelistCsv.split(",")) {
                String k = raw.trim().toLowerCase(Locale.US);
                if (!k.isEmpty() && low.contains(k)) return false;
            }
        }
        String lowCaller = callerName.toLowerCase(Locale.US);
        return lowCaller.contains("người dùng facebook")
                || lowCaller.contains("facebook user")
                || lowCaller.contains("tin nhắn chờ")
                || lowCaller.contains("message request");
    }

    // ── #9 Driving & Gaming Auto-Responder ────────────────────────────────────────────────────

    public static boolean isDrivingOrGamingContext(Context ctx) {
        if (ctx == null) return false;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                AudioDeviceInfo[] devs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
                for (AudioDeviceInfo d : devs) {
                    int t = d.getType();
                    if (t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO) {
                        return true;
                    }
                }
            }
            Configuration cfg = ctx.getResources().getConfiguration();
            if (cfg != null && cfg.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static void dispatchDrivingAutoReply(Context ctx, String sender, Notification.Action replyAction) {
        String key = sender != null ? sender : "unknown";
        long now = System.currentTimeMillis();
        Long prev = DRIVING_LAST_REPLY_MS.get(key);
        if (prev != null && (now - prev) < 180_000L) return;
        DRIVING_LAST_REPLY_MS.put(key, now);
        String msg = MessengerI18n.t(
                "Hiện mình đang lái xe / chơi game, lát mình nhắn lại ngay nhé!",
                "I'm currently driving / gaming and will reply shortly!");
        sendRemoteInputReply(ctx, replyAction, msg);
    }

    // ── #10 Cross-App Floating Reference Pin ──────────────────────────────────────────────────

    public static void showCrossAppReferencePin(Context ctx, String text) {
        if (ctx == null) return;
        String content = text;
        if (content == null || content.trim().isEmpty()) {
            try {
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null
                        && cm.getPrimaryClip().getItemCount() > 0) {
                    CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(ctx);
                    if (cs != null) content = cs.toString();
                }
            } catch (Throwable ignored) {}
        }
        if (content == null || content.trim().isEmpty()) {
            content = MessengerI18n.t("Chưa có nội dung trong bộ nhớ tạm — hãy sao chép STK / địa chỉ trước!", "Clipboard empty — copy an account/address first!");
        }
        final String finalContent = content.trim();
        final Context appCtx = ctx.getApplicationContext();
        MAIN.post(() -> showRefPinInternal(appCtx, finalContent));
    }

    public static void dismissCrossAppReferencePin() {
        final View v = refPinView;
        final WindowManager wm = refPinWm;
        refPinView = null;
        refPinWm = null;
        if (v != null && wm != null) {
            try { wm.removeViewImmediate(v); } catch (Throwable ignored) {}
        }
    }

    private static void showRefPinInternal(final Context ctx, final String text) {
        try {
            if (!Settings.canDrawOverlays(ctx)) {
                Toast.makeText(ctx, MessengerI18n.t("Cần bật quyền Hiển thị trên ứng dụng khác", "Overlay permission required"), Toast.LENGTH_SHORT).show();
                return;
            }
            dismissCrossAppReferencePin();
            final WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) return;

            LinearLayout card = new LinearLayout(ctx);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
            card.setElevation(dp(ctx, 18));
            card.setBackground(makeOpticalGlassDrawable(ctx, true, dp(ctx, 20), 0x5560A5FA));

            LinearLayout header = new LinearLayout(ctx);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);

            TextView title = new TextView(ctx);
            title.setText(MessengerI18n.t("📌 Thẻ ghim xuyên ứng dụng", "📌 Cross-App Pin"));
            title.setTextColor(0xFF93C5FD);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView close = new TextView(ctx);
            close.setText("✕");
            close.setTextColor(Color.WHITE);
            close.setPadding(dp(ctx, 8), 0, dp(ctx, 2), 0);
            close.setOnClickListener(v -> dismissCrossAppReferencePin());
            header.addView(close);
            card.addView(header);

            TextView body = new TextView(ctx);
            body.setText(text);
            body.setTextColor(Color.WHITE);
            body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            body.setMaxLines(4);
            body.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = dp(ctx, 6);
            card.addView(body, blp);

            body.setOnClickListener(v -> {
                try {
                    ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("x0r_pin", text));
                    Toast.makeText(ctx, MessengerI18n.t("✓ Đã sao chép!", "✓ Copied!"), Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {}
            });

            int type = Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            final WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    dp(ctx, 260),
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    type,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_SECURE,
                    PixelFormat.TRANSLUCENT
            );
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.x = dp(ctx, 12);
            lp.y = dp(ctx, 110);
            if (Build.VERSION.SDK_INT >= 31) Api31Helper.applyBlur(lp, dp(ctx, 26));

            final float[] startRaw = new float[2];
            final int[] startPos = new int[2];
            header.setOnTouchListener((v, ev) -> {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        startRaw[0] = ev.getRawX();
                        startRaw[1] = ev.getRawY();
                        startPos[0] = lp.x;
                        startPos[1] = lp.y;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        lp.x = startPos[0] - (int) (ev.getRawX() - startRaw[0]);
                        lp.y = startPos[1] + (int) (ev.getRawY() - startRaw[1]);
                        try { wm.updateViewLayout(card, lp); } catch (Throwable ignored) {}
                        return true;
                    default:
                        return false;
                }
            });

            wm.addView(card, lp);
            refPinView = card;
            refPinWm = wm;
        } catch (Throwable t) {
            MessengerLogger.w("Cross-App Reference Pin failed: " + t.getMessage());
        }
    }

    // ── #11 Sensitive Message Recall Countdown ────────────────────────────────────────────────

    public static void scheduleSensitiveRecallReminder(final Context ctx, final String preview, int delayMinutes) {
        if (ctx == null) return;
        final int mins = Math.max(1, Math.min(180, delayMinutes));
        final Context appCtx = ctx.getApplicationContext();
        final String label = (preview != null && !preview.trim().isEmpty())
                ? preview.trim()
                : MessengerI18n.t("Tin nhắn nhạy cảm vừa gửi", "Sensitive message");
        Toast.makeText(appCtx,
                MessengerI18n.t("⏱ Đã hẹn nhắc thu hồi sau " + mins + " phút", "⏱ Recall reminder set for " + mins + " min"),
                Toast.LENGTH_SHORT).show();
        MAIN.postDelayed(() -> postRecallReminderNotification(appCtx, label), mins * 60_000L);
    }

    private static void postRecallReminderNotification(Context ctx, String label) {
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(RECALL_ALERT_CH) == null) {
                NotificationChannel ch = new NotificationChannel(
                        RECALL_ALERT_CH,
                        MessengerI18n.t("Nhắc thu hồi tin nhắn nhạy cảm", "Sensitive Recall Reminders"),
                        NotificationManager.IMPORTANCE_HIGH
                );
                nm.createNotificationChannel(ch);
            }
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(ctx, RECALL_ALERT_CH)
                    : new Notification.Builder(ctx);
            b.setSmallIcon(android.R.drawable.ic_dialog_alert)
                    .setContentTitle(MessengerI18n.t("⏱ Đến giờ thu hồi tin nhắn nhạy cảm!", "⏱ Time to unsend sensitive message!"))
                    .setContentText(label)
                    .setAutoCancel(true);
            nm.notify(RECALL_NOTIF_SEQ.incrementAndGet(), b.build());
        } catch (Throwable ignored) {}
    }

    // ── #12 On-Device Storage & Chat Insights (100% Offline) ──────────────────────────────────

    public static final class StorageBreakdown {
        public final long imagesBytes;
        public final long videoBytes;
        public final long voiceBytes;
        public final long otherCacheBytes;

        public StorageBreakdown(long imagesBytes, long videoBytes, long voiceBytes, long otherCacheBytes) {
            this.imagesBytes = imagesBytes;
            this.videoBytes = videoBytes;
            this.voiceBytes = voiceBytes;
            this.otherCacheBytes = otherCacheBytes;
        }

        public long totalBytes() {
            return imagesBytes + videoBytes + voiceBytes + otherCacheBytes;
        }
    }

    public static StorageBreakdown computeOfflineStorageBreakdown(Context ctx) {
        if (ctx == null) return new StorageBreakdown(0, 0, 0, 0);
        long[] buckets = new long[4]; // 0=img, 1=vid, 2=voice, 3=other
        scanDir(ctx.getCacheDir(), buckets, 0);
        File extCache = ctx.getExternalCacheDir();
        if (extCache != null) scanDir(extCache, buckets, 0);
        return new StorageBreakdown(buckets[0], buckets[1], buckets[2], buckets[3]);
    }

    private static void scanDir(File dir, long[] buckets, int depth) {
        if (dir == null || !dir.exists() || depth > 6) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                scanDir(f, buckets, depth + 1);
            } else {
                long len = f.length();
                String n = f.getName().toLowerCase(Locale.US);
                if (n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp")) {
                    buckets[0] += len;
                } else if (n.endsWith(".mp4") || n.endsWith(".mkv") || n.endsWith(".mov")) {
                    buckets[1] += len;
                } else if (n.endsWith(".m4a") || n.endsWith(".aac") || n.endsWith(".opus") || n.endsWith(".mp3")) {
                    buckets[2] += len;
                } else {
                    buckets[3] += len;
                }
            }
        }
    }

    public static void showStorageInsightsDialog(final Context ctx) {
        if (ctx == null) return;
        final StorageBreakdown sb = computeOfflineStorageBreakdown(ctx);
        String msg = MessengerI18n.t(
                "📊 Phân tích bộ nhớ cục bộ (100% ngoại tuyến)\n\n"
                        + "• Ảnh đệm: " + formatMb(sb.imagesBytes) + "\n"
                        + "• Video đệm: " + formatMb(sb.videoBytes) + "\n"
                        + "• Ghi âm thoại: " + formatMb(sb.voiceBytes) + "\n"
                        + "• Tệp tạm khác: " + formatMb(sb.otherCacheBytes) + "\n"
                        + "────────────────────\n"
                        + "• Tổng dung lượng đệm: " + formatMb(sb.totalBytes()),
                "📊 On-Device Storage Breakdown (100% Offline)\n\n"
                        + "• Cached Photos: " + formatMb(sb.imagesBytes) + "\n"
                        + "• Cached Videos: " + formatMb(sb.videoBytes) + "\n"
                        + "• Voice Notes: " + formatMb(sb.voiceBytes) + "\n"
                        + "• Other Temp: " + formatMb(sb.otherCacheBytes) + "\n"
                        + "────────────────────\n"
                        + "• Total Cache: " + formatMb(sb.totalBytes())
        );
        MAIN.post(() -> {
            try {
                if (ctx instanceof Activity) {
                    MessengerSettingsDialog.showAuroraConfirmSheet(
                            (Activity) ctx,
                            MessengerI18n.t("📊 Phân tích bộ nhớ & Thống kê", "📊 Storage & Chat Insights"),
                            msg, false, true,
                            MessengerI18n.t("Đóng", "Close"), null, null, null);
                }
            } catch (Throwable ignored) {}
        });
    }

    // ── #13 iOS 27 Taptic Engine Micro-Haptics ────────────────────────────────────────────────

    public static boolean isTapticEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_IOS_TAPTIC_HAPTICS);
    }

    /** Ultra-crisp 10ms Taptic tick for tab switches, PIN keys, and gesture thresholds. */
    public static void tapticTick(Context ctx) {
        if (ctx == null || !isTapticEnabled()) return;
        vibrateSafe(ctx, 0);
    }

    /** Crisp 16ms Taptic pop for Dynamic Island expansion, reaction trays, and action buttons. */
    public static void tapticPop(Context ctx) {
        if (ctx == null || !isTapticEnabled()) return;
        vibrateSafe(ctx, 1);
    }

    /** Double-pulse Apple-style Taptic confirmation for call accept, HD save, and Glass PIN unlock. */
    public static void tapticSuccess(Context ctx) {
        if (ctx == null || !isTapticEnabled()) return;
        vibrateSafe(ctx, 2);
    }

    /** Interactive Taptic demo triggered from Messenger Aurora Hub (fires even before toggling ON). */
    public static void playTapticPreview(Context ctx) {
        if (ctx == null) return;
        vibrateSafe(ctx, 2);
        Toast.makeText(ctx,
                MessengerI18n.t("📳 Đã phát nhịp rung kép Taptic iOS 27!", "📳 Played iOS 27 Taptic double-pulse!"),
                Toast.LENGTH_SHORT).show();
    }

    @SuppressWarnings("deprecation")
    private static void vibrateSafe(Context ctx, int level) {
        try {
            Vibrator vib = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
            if (vib == null || !vib.hasVibrator()) return;
            if (Build.VERSION.SDK_INT >= 29) {
                Api29TapticHelper.vibratePredefined(vib, level);
                return;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                if (level == 2) {
                    vib.vibrate(VibrationEffect.createWaveform(new long[]{0L, 12L, 48L, 16L}, new int[]{0, 140, 0, 210}, -1));
                } else {
                    vib.vibrate(VibrationEffect.createOneShot(level == 0 ? 10L : 16L, level == 0 ? 110 : 185));
                }
            }
        } catch (Throwable ignored) {}
    }

    // ── Pure Utilities ────────────────────────────────────────────────────────────────────────

    public static String formatDurationMmSs(long totalSec) {
        long s = Math.max(0L, totalSec);
        return String.format(Locale.US, "%02d:%02d", s / 60L, s % 60L);
    }

    public static String formatMb(long bytes) {
        return String.format(Locale.US, "%.2f MB", Math.max(0L, bytes) / (1024.0 * 1024.0));
    }

    private static void sendRemoteInputReply(Context ctx, Notification.Action action, String text) {
        if (ctx == null || action == null || action.actionIntent == null) return;
        try {
            RemoteInput[] inputs = action.getRemoteInputs();
            if (inputs == null || inputs.length == 0) return;
            Intent fill = new Intent();
            Bundle res = new Bundle();
            for (RemoteInput ri : inputs) {
                if (ri != null && ri.getResultKey() != null) {
                    res.putCharSequence(ri.getResultKey(), text);
                }
            }
            RemoteInput.addResultsToIntent(inputs, fill, res);
            action.actionIntent.send(ctx, 0, fill);
        } catch (Throwable ignored) {}
    }

    private static void sendPendingIntentAllowBal(PendingIntent pi) {
        if (pi == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                Api34Helper.sendAllowBal(pi);
            } else {
                pi.send();
            }
        } catch (Throwable ignored) {
            try { pi.send(); } catch (Throwable ignored2) {}
        }
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }

    @TargetApi(28)
    private static final class Api28Helper {
        static void enableCutout(WindowManager.LayoutParams lp) {
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
    }

    @TargetApi(29)
    private static final class Api29TapticHelper {
        static void vibratePredefined(Vibrator vib, int level) {
            int effect = (level == 0)
                    ? VibrationEffect.EFFECT_TICK
                    : (level == 1 ? VibrationEffect.EFFECT_CLICK : VibrationEffect.EFFECT_DOUBLE_CLICK);
            vib.vibrate(VibrationEffect.createPredefined(effect));
        }
    }

    @TargetApi(30)
    private static final class Api30Helper {
        static void enableCutoutAlways(WindowManager.LayoutParams lp) {
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }
    }

    @TargetApi(31)
    private static final class Api31Helper {
        static void applyBlur(WindowManager.LayoutParams lp, int radiusPx) {
            try {
                lp.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
                lp.setBlurBehindRadius(radiusPx);
            } catch (Throwable ignored) {}
        }

        static void applyWindowBlur(Window w, int radiusPx) {
            try {
                w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                w.setBackgroundBlurRadius(radiusPx);
            } catch (Throwable ignored) {}
        }
    }

    @TargetApi(34)
    private static final class Api34Helper {
        static void sendAllowBal(PendingIntent pi) throws PendingIntent.CanceledException {
            ActivityOptions opts = ActivityOptions.makeBasic();
            opts.setPendingIntentBackgroundActivityStartMode(
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
            pi.send(opts.toBundle());
        }
    }
}
