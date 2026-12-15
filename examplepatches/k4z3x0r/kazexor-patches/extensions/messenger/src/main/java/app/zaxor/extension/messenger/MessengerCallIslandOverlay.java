/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerCallIslandOverlay.java
// Java / Android API 26+ / Clean-Room iOS 27.3 RC Expandable Liquid Glass Dynamic Call Island Overlay
package app.zaxor.extension.messenger;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.app.ActivityOptions;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Person;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.provider.Settings;
import android.text.TextUtils;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Clean-room non-root iOS 27.3 RC Expandable Liquid Glass Dynamic Call Island overlay.
 *
 * <p>Replaces the stock Android {@code CallStyle} foreground notification with a minimal
 * {@code IMPORTANCE_MIN} {@code CATEGORY_SERVICE} placeholder (keeping VoIP foreground service
 * alive while completely suppressing the legacy Android/HyperOS call card), and renders an
 * interactive optical Liquid Glass Dynamic Island supporting compact pill mode and swipe-down
 * expanded iOS 27 call card mode.
 */
@SuppressWarnings("unused")
public final class MessengerCallIslandOverlay {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long AUTO_DISMISS_MS = 38_000L;
    private static final long DEDUP_WINDOW_MS = 4_000L;
    private static final long ACTION_COOLDOWN_MS = 6_000L;
    private static final String MIN_ISLAND_CHANNEL_ID = "zaxor_ios_call_island_min";

    private static volatile View activeIslandView;
    private static volatile WindowManager activeWindowManager;
    private static volatile ObjectAnimator activePulseAnimator;
    private static volatile ValueAnimator activeWaveAnimator;
    private static volatile ValueAnimator activeShimmerAnimator;
    private static volatile ValueAnimator activeRippleAnimator;
    private static volatile int activeNotificationId = Integer.MIN_VALUE;
    private static volatile String lastShownCaller = "";
    private static volatile long lastShownMs = 0L;
    private static volatile long lastActionMs = 0L;

    private static final Runnable AUTO_DISMISS_TASK = () -> dismissAnimated(true);

    private MessengerCallIslandOverlay() {}

    /** Hook entrypoint for {@code Service.startForeground(int, Notification[, int])}. */
    public static Notification onForegroundNotification(Object serviceObj, int id, Notification notification) {
        Context ctx = (serviceObj instanceof Context)
                ? ((Context) serviceObj).getApplicationContext()
                : MessengerSettings.getAppContext();
        return handleIncomingNotification(ctx, id, notification);
    }

    /** Hook entrypoint for {@code NotificationManager.notify([String,] int, Notification)}. */
    public static Notification onSystemNotification(int id, Notification notification) {
        return handleIncomingNotification(MessengerSettings.getAppContext(), id, notification);
    }

    /** Hook entrypoint for {@code NotificationManagerCompat.notify(String, int, Notification)}. */
    public static void onNotificationPosted(Context ctx, Notification notification) {
        handleIncomingNotification(ctx != null ? ctx : MessengerSettings.getAppContext(), Integer.MIN_VALUE, notification);
    }

    /** Dismisses the island when Messenger cancels the incoming call notification ID. */
    public static void onNotificationCancelled(int id) {
        if (activeIslandView != null && (activeNotificationId == Integer.MIN_VALUE || activeNotificationId == id)) {
            MAIN.post(() -> dismissAnimated(true));
        }
        if (id == 20002) {
            MessengerWave17ApexHelpers.dismissOngoingCallLiveActivity();
        }
    }

    /** Dismisses the island when a VoIP foreground service stops foreground. */
    public static void onForegroundStopped(Object serviceObj) {
        if (activeIslandView != null && activeNotificationId != Integer.MIN_VALUE) {
            MAIN.post(() -> dismissAnimated(true));
        }
        MessengerWave17ApexHelpers.dismissOngoingCallLiveActivity();
    }

    private static Notification handleIncomingNotification(Context ctx, int notifId, Notification notification) {
        if (ctx == null || notification == null) return notification;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_IOS_CALL_ISLAND)) return notification;
        if (MessengerSettings.isActive(MessengerPatchFeature.X0R_SILENT_INCOMING_CALLS)) return notification;
        // If Messenger transitioned to CALL_TYPE_ONGOING (2), immediately close ringing island & trigger Live Activity pill!
        if (notification.extras != null && notification.extras.getInt("android.callType", 0) == 2) {
            if (activeIslandView != null) {
                MAIN.post(() -> dismissAnimated(true));
            }
            PendingIntent hangPi = getExtraPendingIntent(notification.extras, "android.hangUpIntent");
            MessengerWave17ApexHelpers.showOngoingCallLiveActivity(
                    ctx, extractCallerName(notification), hangPi, notification.contentIntent);
            return notification;
        }
        if (!isIncomingCallNotification(notification)) return notification;
        if (MessengerSettings.isActive(MessengerPatchFeature.X0R_STRANGER_CALL_SHIELD)
                && MessengerWave17ApexHelpers.shouldShieldStrangerCall(extractCallerName(notification), "")) {
            return buildSilentPlaceholderNotification(ctx.getApplicationContext(), notification, extractCallerName(notification));
        }
        if (!Settings.canDrawOverlays(ctx)) {
            MessengerLogger.w("Call Island skipped (fallback to stock banner): SYSTEM_ALERT_WINDOW not granted");
            return notification;
        }

        final String caller = extractCallerName(notification);
        final long now = System.currentTimeMillis();
        // Suppress re-popping during the 6-second transition window right after Accept / Decline!
        if ((now - lastActionMs) < ACTION_COOLDOWN_MS) {
            return buildSilentPlaceholderNotification(ctx.getApplicationContext(), notification, caller);
        }
        if (activeIslandView != null
                && caller.equals(lastShownCaller)
                && (now - lastShownMs) < DEDUP_WINDOW_MS) {
            if (notifId != Integer.MIN_VALUE) {
                activeNotificationId = notifId;
            }
            return buildSilentPlaceholderNotification(ctx.getApplicationContext(), notification, caller);
        }

        final Bundle extras = notification.extras;
        PendingIntent acceptPi = getExtraPendingIntent(extras, "android.answerIntent");
        PendingIntent declinePi = getExtraPendingIntent(extras, "android.declineIntent");

        if ((acceptPi == null || declinePi == null) && notification.actions != null) {
            for (Notification.Action act : notification.actions) {
                if (act == null || act.actionIntent == null) continue;
                String title = act.title != null ? act.title.toString().toLowerCase(Locale.US) : "";
                if (title.contains("answer") || title.contains("accept") || title.contains("trả lời")
                        || title.contains("nghe") || title.contains("chấp nhận") || title.contains("video")) {
                    if (acceptPi == null) acceptPi = act.actionIntent;
                } else if (title.contains("decline") || title.contains("reject") || title.contains("từ chối")
                        || title.contains("bỏ qua") || title.contains("kết thúc")) {
                    if (declinePi == null) declinePi = act.actionIntent;
                }
            }
            if (acceptPi == null && declinePi == null && notification.actions.length >= 2) {
                declinePi = notification.actions[0].actionIntent;
                acceptPi = notification.actions[1].actionIntent;
            }
        }

        final boolean isVideo = extras != null && extras.getBoolean("android.callIsVideo", false);
        final String subtitle = isVideo ? "Messenger Video" : "Messenger";

        final PendingIntent contentPi = notification.contentIntent;
        final PendingIntent finalAccept = acceptPi != null ? acceptPi : contentPi;
        final PendingIntent finalDecline = declinePi;
        final Context appCtx = ctx.getApplicationContext();
        final Bitmap avatarBmp = extractCircularAvatar(appCtx, notification, dp(appCtx, 68));

        activeNotificationId = notifId;
        lastShownCaller = caller;
        lastShownMs = now;

        MAIN.post(() -> showInternal(appCtx, caller, subtitle, isVideo, avatarBmp, finalAccept, finalDecline, contentPi));
        return buildSilentPlaceholderNotification(appCtx, notification, caller);
    }

    /**
     * Replaces the legacy Android {@code CallStyle} notification with a clean {@code IMPORTANCE_MIN}
     * {@code CATEGORY_SERVICE} foreground placeholder so Android keeps the VoIP service alive
     * WITHOUT rendering the old Android/HyperOS call banner in heads-up OR the notification shade.
     */
    private static Notification buildSilentPlaceholderNotification(Context ctx, Notification original, String caller) {
        if (ctx == null || original == null || Build.VERSION.SDK_INT < 26) return original;
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return original;
            if (nm.getNotificationChannel(MIN_ISLAND_CHANNEL_ID) == null) {
                NotificationChannel ch = new NotificationChannel(
                        MIN_ISLAND_CHANNEL_ID,
                        MessengerI18n.t("Đảo cuộc gọi iOS 27 (ẩn nền)", "iOS 27 Call Island (silent bg)"),
                        NotificationManager.IMPORTANCE_MIN
                );
                ch.setSound(null, null);
                ch.enableVibration(false);
                ch.enableLights(false);
                ch.setShowBadge(false);
                ch.setLockscreenVisibility(Notification.VISIBILITY_SECRET);
                nm.createNotificationChannel(ch);
            }
            Notification.Builder b = new Notification.Builder(ctx, MIN_ISLAND_CHANNEL_ID);
            Icon small = original.getSmallIcon();
            if (small != null) {
                b.setSmallIcon(small);
            } else {
                b.setSmallIcon(android.R.drawable.stat_sys_phone_call);
            }
            b.setContentTitle("Messenger • " + caller);
            b.setContentText(MessengerI18n.t("Đang hiển thị trên Đảo Kính Lỏng iOS 27", "Active in iOS 27 Liquid Glass Island"));
            b.setCategory(Notification.CATEGORY_SERVICE);
            b.setOngoing(true);
            b.setOnlyAlertOnce(true);
            b.setLocalOnly(true);
            if (original.contentIntent != null) {
                b.setContentIntent(original.contentIntent);
            }
            return b.build();
        } catch (Throwable t) {
            MessengerLogger.w("Call Island placeholder fallback: " + t.getMessage());
            return original;
        }
    }

    /** Displays an interactive preview of the iOS 27.3 RC Expandable Liquid Glass Call Island from Settings Hub. */
    public static void showPreview(Context ctx) {
        if (ctx == null) return;
        final Context appCtx = ctx.getApplicationContext();
        activeNotificationId = Integer.MIN_VALUE;
        lastShownCaller = "";
        MAIN.post(() -> showInternal(appCtx,
                MessengerI18n.t("Đại Ca Tú", "Messenger Caller"),
                "Messenger",
                false, null, null, null, null));
    }

    private static boolean isIncomingCallNotification(Notification n) {
        if (n == null) return false;
        if (Build.VERSION.SDK_INT >= 26 && MIN_ISLAND_CHANNEL_ID.equals(n.getChannelId())) {
            return false;
        }
        Bundle extras = n.extras;
        String text = extras != null ? String.valueOf(extras.getCharSequence(Notification.EXTRA_TEXT, "")) : "";
        String lowText = text.toLowerCase(Locale.US);
        if (lowText.contains("nhỡ") || lowText.contains("missed") || lowText.contains("ended")
                || lowText.contains("kết thúc") || lowText.contains("đang gọi đi") || lowText.contains("ongoing")) {
            return false;
        }
        if (extras != null) {
            if (extras.getInt("android.callType", 0) == 1) return true;
            if (getExtraPendingIntent(extras, "android.answerIntent") != null) return true;
        }
        boolean hasCallActions = n.actions != null && n.actions.length >= 2;
        if (Notification.CATEGORY_CALL.equals(n.category) && hasCallActions) return true;
        if (n.fullScreenIntent != null && hasCallActions) return true;
        if (Build.VERSION.SDK_INT >= 26) {
            String ch = n.getChannelId();
            if (ch != null && ch.toLowerCase(Locale.US).contains("voip_incoming")) {
                return true;
            }
            if (ch != null && ch.toLowerCase(Locale.US).contains("call") && hasCallActions) {
                return true;
            }
        }
        return false;
    }

    private static PendingIntent getExtraPendingIntent(Bundle extras, String key) {
        if (extras == null) return null;
        try {
            Parcelable p = extras.getParcelable(key);
            if (p instanceof PendingIntent) {
                return (PendingIntent) p;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static String extractCallerName(Notification n) {
        if (n != null && n.extras != null) {
            if (Build.VERSION.SDK_INT >= 28) {
                String personName = Api28CallPersonHelper.extractName(n.extras);
                if (personName != null && !personName.isEmpty()) return personName;
            }
            CharSequence title = n.extras.getCharSequence(Notification.EXTRA_TITLE);
            if (title != null && title.toString().trim().length() > 0) {
                return title.toString().trim();
            }
        }
        return "Messenger";
    }

    private static Bitmap extractCircularAvatar(Context ctx, Notification n, int size) {
        if (ctx == null || n == null) return null;
        try {
            Icon icon = null;
            if (Build.VERSION.SDK_INT >= 28 && n.extras != null) {
                icon = Api28CallPersonHelper.extractIcon(n.extras);
            }
            if (icon == null) {
                icon = n.getLargeIcon();
            }
            if (icon == null) return null;
            Drawable d = icon.loadDrawable(ctx);
            if (d == null) return null;
            Bitmap raw = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(raw);
            d.setBounds(0, 0, size, size);
            d.draw(c);

            Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas outCanvas = new Canvas(out);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setShader(new BitmapShader(raw, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            float r = size / 2f;
            outCanvas.drawCircle(r, r, r, paint);
            raw.recycle();
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void showInternal(
            final Context ctx,
            String callerName,
            String subtitle,
            boolean isVideo,
            Bitmap avatarBmp,
            final PendingIntent acceptPi,
            final PendingIntent declinePi,
            final PendingIntent contentPi
    ) {
        try {
            if (!Settings.canDrawOverlays(ctx)) {
                MessengerLogger.w("Call Island skipped: SYSTEM_ALERT_WINDOW not granted");
                return;
            }
            dismiss();

            final WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) return;

            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            int pillWidth = Math.min(dp(ctx, 394), (int) (dm.widthPixels * 0.945f));
            final int accentTint = isVideo ? 0xFF38BDF8 : 0xFF34D399;

            // Root Optical Liquid Glass Dynamic Island container (VERTICAL so it morphs cleanly on Swipe-Down!)
            final LiquidGlassCapsuleLayout root = new LiquidGlassCapsuleLayout(ctx, accentTint);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(dp(ctx, 13), dp(ctx, 12), dp(ctx, 13), dp(ctx, 10));
            root.setElevation(dp(ctx, 28));
            root.setClipChildren(false);
            root.setClipToPadding(false);

            // ── TOP COMPACT ROW (iOS 27.3 RC Dynamic Island Pill) ──
            final LinearLayout compactRow = new LinearLayout(ctx);
            compactRow.setOrientation(LinearLayout.HORIZONTAL);
            compactRow.setGravity(Gravity.CENTER_VERTICAL);
            compactRow.setClipChildren(false);

            // Avatar + CallKit Messenger mini badge
            int avSize = dp(ctx, 52);
            FrameLayout avatarFrame = buildAvatarWithBadge(ctx, callerName, avatarBmp, avSize, dp(ctx, 18));
            LinearLayout.LayoutParams avFrameLp = new LinearLayout.LayoutParams(avSize, avSize);
            avFrameLp.rightMargin = dp(ctx, 12);
            compactRow.addView(avatarFrame, avFrameLp);

            // Center caller info + 5-bar waveform
            LinearLayout infoCol = new LinearLayout(ctx);
            infoCol.setOrientation(LinearLayout.VERTICAL);

            LinearLayout subRow = new LinearLayout(ctx);
            subRow.setOrientation(LinearLayout.HORIZONTAL);
            subRow.setGravity(Gravity.CENTER_VERTICAL);

            final IosWaveformView waveView = new IosWaveformView(ctx, accentTint);
            LinearLayout.LayoutParams waveLp = new LinearLayout.LayoutParams(dp(ctx, 20), dp(ctx, 12));
            waveLp.rightMargin = dp(ctx, 6);
            subRow.addView(waveView, waveLp);

            TextView subTv = new TextView(ctx);
            subTv.setText(subtitle);
            subTv.setTextColor(0xD6E2E8F0);
            subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            subTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            subTv.setSingleLine(true);
            subTv.setEllipsize(TextUtils.TruncateAt.END);
            subTv.setShadowLayer(4f, 0f, 1f, 0x88000000);
            subRow.addView(subTv);
            infoCol.addView(subRow);

            TextView nameTv = new TextView(ctx);
            nameTv.setText(callerName);
            nameTv.setTextColor(Color.WHITE);
            nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
            nameTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            nameTv.setSingleLine(true);
            nameTv.setEllipsize(TextUtils.TruncateAt.END);
            nameTv.setShadowLayer(6f, 0f, 1.5f, 0xAA000000);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nameLp.topMargin = dp(ctx, 1);
            infoCol.addView(nameTv, nameLp);

            LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            infoLp.rightMargin = dp(ctx, 10);
            compactRow.addView(infoCol, infoLp);

            // Compact Decline & Accept buttons (hidden when expanded into full iOS 27 card)
            final LinearLayout compactActions = new LinearLayout(ctx);
            compactActions.setOrientation(LinearLayout.HORIZONTAL);
            compactActions.setGravity(Gravity.CENTER_VERTICAL);
            compactActions.setClipChildren(false);

            int btnSize = dp(ctx, 48);
            View declineBtn = makeLiquidGlassActionButton(
                    ctx, IosPhoneGlyphView.MODE_DECLINE,
                    0xEEFF453A, 0xF2D70015, 0x66FFA59E
            );
            declineBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                v.animate().scaleX(0.84f).scaleY(0.84f).setDuration(85L).start();
                firePendingIntent(declinePi);
                dismissAnimated(true);
            });
            LinearLayout.LayoutParams decLp = new LinearLayout.LayoutParams(btnSize, btnSize);
            decLp.rightMargin = dp(ctx, 10);
            compactActions.addView(declineBtn, decLp);

            FrameLayout acceptWrapper = new FrameLayout(ctx);
            acceptWrapper.setClipChildren(false);
            final CallRingRippleView rippleView = new CallRingRippleView(ctx, 0xFF30D158);
            acceptWrapper.addView(rippleView, new FrameLayout.LayoutParams(btnSize, btnSize, Gravity.CENTER));

            View acceptBtn = makeLiquidGlassActionButton(
                    ctx,
                    isVideo ? IosPhoneGlyphView.MODE_VIDEO : IosPhoneGlyphView.MODE_ACCEPT,
                    0xEE34E065, 0xF21FA844, 0x7786EFAC
            );
            acceptBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                v.animate().scaleX(0.84f).scaleY(0.84f).setDuration(85L).start();
                firePendingIntent(acceptPi);
                dismissAnimated(true);
            });
            acceptWrapper.addView(acceptBtn, new FrameLayout.LayoutParams(btnSize, btnSize, Gravity.CENTER));
            compactActions.addView(acceptWrapper, new LinearLayout.LayoutParams(btnSize, btnSize));

            compactRow.addView(compactActions);
            root.addView(compactRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // ── EXPANDED SECTION (revealed smoothly when user swipes down on the Island!) ──
            final LinearLayout expandedPanel = new LinearLayout(ctx);
            expandedPanel.setOrientation(LinearLayout.VERTICAL);
            expandedPanel.setVisibility(View.GONE);
            expandedPanel.setPadding(dp(ctx, 4), dp(ctx, 14), dp(ctx, 4), dp(ctx, 4));

            // Subtle glass divider line
            View divider = new View(ctx);
            divider.setBackgroundColor(0x22FFFFFF);
            LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1));
            divLp.bottomMargin = dp(ctx, 12);
            expandedPanel.addView(divider, divLp);

            // Live status pill row
            TextView callMetaTv = new TextView(ctx);
            callMetaTv.setText(isVideo
                    ? MessengerI18n.t("Cuộc gọi video mã hóa đầu cuối • Vuốt lên để thu gọn", "End-to-end encrypted video call • Swipe up to collapse")
                    : MessengerI18n.t("Cuộc gọi thoại Messenger • Vuốt lên để thu gọn", "Messenger voice call • Swipe up to collapse"));
            callMetaTv.setTextColor(0xB8CBD5E1);
            callMetaTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            callMetaTv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            metaLp.bottomMargin = dp(ctx, 14);
            expandedPanel.addView(callMetaTv, metaLp);

            // Expanded 3-action Liquid Glass bar: Decline | Full Screen | Accept
            LinearLayout expBtnRow = new LinearLayout(ctx);
            expBtnRow.setOrientation(LinearLayout.HORIZONTAL);
            expBtnRow.setGravity(Gravity.CENTER);

            View expDecline = makeExpandedPillButton(
                    ctx,
                    MessengerI18n.t("Từ chối", "Decline"),
                    IosPhoneGlyphView.MODE_DECLINE,
                    0xEEFF453A, 0xF2D70015, 0x66FFA59E
            );
            expDecline.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                firePendingIntent(declinePi);
                dismissAnimated(true);
            });
            LinearLayout.LayoutParams expBtnLp1 = new LinearLayout.LayoutParams(0, dp(ctx, 48), 1f);
            expBtnLp1.rightMargin = dp(ctx, 10);
            expBtnRow.addView(expDecline, expBtnLp1);

            View expAccept = makeExpandedPillButton(
                    ctx,
                    MessengerI18n.t("Trả lời", "Accept"),
                    isVideo ? IosPhoneGlyphView.MODE_VIDEO : IosPhoneGlyphView.MODE_ACCEPT,
                    0xEE34E065, 0xF21FA844, 0x7786EFAC
            );
            expAccept.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                firePendingIntent(acceptPi);
                dismissAnimated(true);
            });
            LinearLayout.LayoutParams expBtnLp2 = new LinearLayout.LayoutParams(0, dp(ctx, 48), 1f);
            expBtnRow.addView(expAccept, expBtnLp2);
            expandedPanel.addView(expBtnRow, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            root.addView(expandedPanel, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Subtle iOS Liquid Glass grabber pill at bottom edge (hints swipe-down to expand)
            View grabber = new View(ctx);
            GradientDrawable grabBg = new GradientDrawable();
            grabBg.setColor(0x40FFFFFF);
            grabBg.setCornerRadius(dp(ctx, 2));
            grabber.setBackground(grabBg);
            LinearLayout.LayoutParams grabLp = new LinearLayout.LayoutParams(dp(ctx, 34), dp(ctx, 3));
            grabLp.gravity = Gravity.CENTER_HORIZONTAL;
            grabLp.topMargin = dp(ctx, 6);
            root.addView(grabber, grabLp);

            // Interactive Swipe-Down to Expand & Swipe-Up to Collapse/Dismiss
            final boolean[] isExpanded = new boolean[]{false};
            final float[] downY = new float[1];
            final boolean[] dragging = new boolean[1];

            final Runnable toggleExpand = () -> {
                boolean next = !isExpanded[0];
                isExpanded[0] = next;
                AutoTransition tr = new AutoTransition();
                tr.setDuration(260L);
                tr.setInterpolator(new OvershootInterpolator(0.85f));
                TransitionManager.beginDelayedTransition(root, tr);
                expandedPanel.setVisibility(next ? View.VISIBLE : View.GONE);
                compactActions.setVisibility(next ? View.GONE : View.VISIBLE);
                root.setExpandedMode(next);
            };

            root.setOnTouchListener((v, ev) -> {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downY[0] = ev.getRawY();
                        dragging[0] = false;
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        float dy = ev.getRawY() - downY[0];
                        if (Math.abs(dy) > dp(ctx, 12)) {
                            dragging[0] = true;
                            if (dy < 0 && !isExpanded[0]) {
                                v.setTranslationY(dy);
                                v.setAlpha(Math.max(0.18f, 1f + dy / dp(ctx, 90)));
                            }
                            return true;
                        }
                        return false;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (dragging[0]) {
                            float totalDy = ev.getRawY() - downY[0];
                            if (totalDy > dp(ctx, 26) && !isExpanded[0]) {
                                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                                toggleExpand.run();
                            } else if (totalDy < -dp(ctx, 26)) {
                                if (isExpanded[0]) {
                                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                                    toggleExpand.run();
                                } else {
                                    dismissAnimated(true);
                                }
                            } else {
                                v.animate().translationY(0f).alpha(1f).setDuration(180L).start();
                            }
                            return true;
                        }
                        return false;
                    default:
                        return false;
                }
            });

            root.setOnClickListener(v -> {
                firePendingIntent(contentPi != null ? contentPi : acceptPi);
                dismissAnimated(true);
            });

            int topOffset = Math.max(dp(ctx, 6), getStatusBarHeight(ctx) - dp(ctx, 2));
            int type = Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON;

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    pillWidth,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    type,
                    flags,
                    PixelFormat.TRANSLUCENT
            );
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.y = topOffset;
            if (Build.VERSION.SDK_INT >= 30) {
                Api30WindowHelper.enableCutoutAlways(lp);
            } else if (Build.VERSION.SDK_INT >= 28) {
                Api28WindowHelper.enableCutoutShortEdges(lp);
            }
            if (Build.VERSION.SDK_INT >= 31) {
                Api31BlurHelper.applyBackdropBlur(lp, dp(ctx, 44));
            }

            // iOS 27.3 RC Fluid Spring Morph right out of the top-center cutout
            root.setPivotX(pillWidth / 2f);
            root.setPivotY(0f);
            root.setScaleX(0.20f);
            root.setScaleY(0.32f);
            root.setAlpha(0f);

            wm.addView(root, lp);
            activeWindowManager = wm;
            activeIslandView = root;

            root.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(400L)
                    .setInterpolator(new OvershootInterpolator(1.10f))
                    .start();
            MessengerWave17ApexHelpers.tapticPop(ctx);

            // 1. Subtle breathing pulse on Accept glass button
            ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(
                    acceptBtn,
                    PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.06f, 1f),
                    PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.06f, 1f)
            );
            pulse.setDuration(1200L);
            pulse.setRepeatCount(ValueAnimator.INFINITE);
            pulse.setInterpolator(new AccelerateDecelerateInterpolator());
            pulse.start();
            activePulseAnimator = pulse;

            // 2. Expanding emerald ring ripple around Accept button
            ValueAnimator ripple = ValueAnimator.ofFloat(0f, 1f);
            ripple.setDuration(1400L);
            ripple.setRepeatCount(ValueAnimator.INFINITE);
            ripple.setInterpolator(new LinearInterpolator());
            ripple.addUpdateListener(anim -> rippleView.setProgress((Float) anim.getAnimatedValue()));
            ripple.start();
            activeRippleAnimator = ripple;

            // 3. Symmetric 5-bar live voice waveform
            ValueAnimator wave = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
            wave.setDuration(860L);
            wave.setRepeatCount(ValueAnimator.INFINITE);
            wave.setInterpolator(new LinearInterpolator());
            wave.addUpdateListener(anim -> waveView.setPhase((Float) anim.getAnimatedValue()));
            wave.start();
            activeWaveAnimator = wave;

            // 4. Optical Liquid Glass rotating specular refraction rim
            ValueAnimator shimmer = ValueAnimator.ofFloat(0f, 360f);
            shimmer.setDuration(3600L);
            shimmer.setRepeatCount(ValueAnimator.INFINITE);
            shimmer.setInterpolator(new LinearInterpolator());
            shimmer.addUpdateListener(anim -> root.setSpecularAngle((Float) anim.getAnimatedValue()));
            shimmer.start();
            activeShimmerAnimator = shimmer;

            MAIN.removeCallbacks(AUTO_DISMISS_TASK);
            MAIN.postDelayed(AUTO_DISMISS_TASK, AUTO_DISMISS_MS);
            MessengerLogger.i("iOS 27.3 RC Expandable Liquid Glass Call Island shown for: " + callerName);
        } catch (Throwable t) {
            MessengerLogger.w("Call Island show failed: " + t.getMessage());
        }
    }

    private static FrameLayout buildAvatarWithBadge(
            Context ctx, String callerName, Bitmap avatarBmp, int avSize, int badgeSize
    ) {
        FrameLayout frame = new FrameLayout(ctx);
        frame.setClipChildren(false);
        if (avatarBmp != null) {
            ImageView iv = new ImageView(ctx);
            iv.setImageBitmap(avatarBmp);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            GradientDrawable ring = new GradientDrawable();
            ring.setShape(GradientDrawable.OVAL);
            ring.setStroke(Math.max(2, dp(ctx, 1)), 0x77FFFFFF);
            iv.setBackground(ring);
            iv.setPadding(dp(ctx, 1), dp(ctx, 1), dp(ctx, 1), dp(ctx, 1));
            frame.addView(iv, new FrameLayout.LayoutParams(avSize, avSize));
        } else {
            String initial = (callerName != null && !callerName.isEmpty())
                    ? callerName.substring(0, 1).toUpperCase(Locale.US) : "M";
            TextView avatar = new TextView(ctx);
            avatar.setText(initial);
            avatar.setTextColor(Color.WHITE);
            avatar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            avatar.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            avatar.setGravity(Gravity.CENTER);
            GradientDrawable avBg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{0xFF00B2FF, 0xFF006AFF, 0xFFA033FF}
            );
            avBg.setShape(GradientDrawable.OVAL);
            avBg.setStroke(Math.max(2, dp(ctx, 1)), 0x88FFFFFF);
            avatar.setBackground(avBg);
            frame.addView(avatar, new FrameLayout.LayoutParams(avSize, avSize));
        }
        MessengerMiniBadgeView badge = new MessengerMiniBadgeView(ctx);
        FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(badgeSize, badgeSize, Gravity.BOTTOM | Gravity.END);
        badgeLp.rightMargin = -dp(ctx, 1);
        badgeLp.bottomMargin = -dp(ctx, 1);
        frame.addView(badge, badgeLp);
        return frame;
    }

    private static View makeExpandedPillButton(
            Context ctx, String label, int glyphMode, int topColor, int bottomColor, int rimColor
    ) {
        LinearLayout btn = new LinearLayout(ctx);
        btn.setOrientation(LinearLayout.HORIZONTAL);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(ctx, 14), 0, dp(ctx, 14), 0);

        GradientDrawable body = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{topColor, bottomColor}
        );
        body.setCornerRadius(dp(ctx, 24));
        body.setStroke(Math.max(2, dp(ctx, 1)), rimColor);

        GradientDrawable dome = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x48FFFFFF, 0x0CFFFFFF, 0x00000000}
        );
        dome.setCornerRadius(dp(ctx, 24));

        btn.setBackground(new LayerDrawable(new Drawable[]{body, dome}));
        btn.setElevation(dp(ctx, 5));

        IosPhoneGlyphView glyph = new IosPhoneGlyphView(ctx, glyphMode);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(ctx, 19), dp(ctx, 19));
        glp.rightMargin = dp(ctx, 8);
        btn.addView(glyph, glp);

        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.addView(tv);
        return btn;
    }

    private static void dismissAnimated(boolean animate) {
        MAIN.removeCallbacks(AUTO_DISMISS_TASK);
        final View view = activeIslandView;
        final WindowManager wm = activeWindowManager;
        if (view == null || wm == null) {
            dismiss();
            return;
        }
        if (!animate) {
            dismiss();
            return;
        }
        stopSubAnimations();
        activeIslandView = null;
        activeWindowManager = null;
        activeNotificationId = Integer.MIN_VALUE;
        try {
            view.animate()
                    .scaleX(0.20f)
                    .scaleY(0.32f)
                    .alpha(0f)
                    .setDuration(220L)
                    .setInterpolator(new AccelerateInterpolator(1.35f))
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            try {
                                wm.removeViewImmediate(view);
                            } catch (Throwable ignored) {}
                        }
                    })
                    .start();
        } catch (Throwable ignored) {
            try {
                wm.removeViewImmediate(view);
            } catch (Throwable ignored2) {}
        }
    }

    public static void dismiss() {
        MAIN.removeCallbacks(AUTO_DISMISS_TASK);
        stopSubAnimations();
        final View view = activeIslandView;
        final WindowManager wm = activeWindowManager;
        activeIslandView = null;
        activeWindowManager = null;
        activeNotificationId = Integer.MIN_VALUE;
        if (view != null && wm != null) {
            try {
                wm.removeViewImmediate(view);
            } catch (Throwable ignored) {}
        }
    }

    private static void stopSubAnimations() {
        ObjectAnimator pulse = activePulseAnimator;
        activePulseAnimator = null;
        if (pulse != null) {
            try { pulse.cancel(); } catch (Throwable ignored) {}
        }
        ValueAnimator wave = activeWaveAnimator;
        activeWaveAnimator = null;
        if (wave != null) {
            try { wave.cancel(); } catch (Throwable ignored) {}
        }
        ValueAnimator shimmer = activeShimmerAnimator;
        activeShimmerAnimator = null;
        if (shimmer != null) {
            try { shimmer.cancel(); } catch (Throwable ignored) {}
        }
        ValueAnimator ripple = activeRippleAnimator;
        activeRippleAnimator = null;
        if (ripple != null) {
            try { ripple.cancel(); } catch (Throwable ignored) {}
        }
    }

    private static View makeLiquidGlassActionButton(
            Context ctx, int glyphMode, int topColor, int bottomColor, int rimColor
    ) {
        FrameLayout container = new FrameLayout(ctx);
        GradientDrawable body = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{topColor, bottomColor}
        );
        body.setShape(GradientDrawable.OVAL);
        body.setStroke(Math.max(2, dp(ctx, 1)), rimColor);

        GradientDrawable domeGloss = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x52FFFFFF, 0x0EFFFFFF, 0x00000000}
        );
        domeGloss.setShape(GradientDrawable.OVAL);

        container.setBackground(new LayerDrawable(new Drawable[]{body, domeGloss}));
        container.setElevation(dp(ctx, 6));

        IosPhoneGlyphView glyph = new IosPhoneGlyphView(ctx, glyphMode);
        int iconSize = dp(ctx, 22);
        container.addView(glyph, new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER));
        return container;
    }

    private static void firePendingIntent(PendingIntent pi) {
        lastActionMs = System.currentTimeMillis();
        if (pi == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                Api34PendingIntentHelper.sendAllowBal(pi);
            } else {
                pi.send();
            }
        } catch (Throwable ignored) {
            try {
                pi.send();
            } catch (Throwable ignored2) {}
        }
    }

    private static int getStatusBarHeight(Context ctx) {
        int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return resId > 0 ? ctx.getResources().getDimensionPixelSize(resId) : dp(ctx, 28);
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }

    /**
     * Optical Liquid Glass capsule layout (iOS 27.3 RC aesthetic):
     * adapts corner radius smoothly between full pill (compact) and squircle card (expanded).
     */
    private static final class LiquidGlassCapsuleLayout extends LinearLayout {
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint topSheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private final RectF innerBounds = new RectF();
        private final Matrix sweepMatrix = new Matrix();
        private final int tintColor;
        private final float expandedRadiusPx;
        private SweepGradient rimShader;
        private float specularAngle = 0f;
        private boolean expandedMode = false;
        private int lastW = -1;
        private int lastH = -1;

        LiquidGlassCapsuleLayout(Context ctx, int tintColor) {
            super(ctx);
            this.tintColor = tintColor;
            this.expandedRadiusPx = dp(ctx, 32);
            setWillNotDraw(false);
            bodyPaint.setStyle(Paint.Style.FILL);
            topSheenPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(2.4f, dp(ctx, 1) * 1.35f));
            innerRimPaint.setStyle(Paint.Style.STROKE);
            innerRimPaint.setStrokeWidth(Math.max(1.2f, dp(ctx, 1) * 0.7f));
            innerRimPaint.setColor(0x20FFFFFF);
        }

        void setExpandedMode(boolean expanded) {
            this.expandedMode = expanded;
            invalidate();
        }

        void setSpecularAngle(float deg) {
            this.specularAngle = deg;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                super.onDraw(canvas);
                return;
            }
            float pad = rimPaint.getStrokeWidth() / 2f;
            bounds.set(pad, pad, w - pad, h - pad);
            float radius = expandedMode ? Math.min(expandedRadiusPx, h / 2f) : (h / 2f);

            if (w != lastW || h != lastH) {
                lastW = w;
                lastH = h;
                bodyPaint.setShader(new LinearGradient(
                        0f, 0f, 0f, h,
                        new int[]{0xC8141923, 0xD8080B12, 0xE205070C},
                        new float[]{0f, 0.55f, 1f},
                        Shader.TileMode.CLAMP
                ));
                topSheenPaint.setShader(new LinearGradient(
                        0f, 0f, 0f, h,
                        new int[]{0x38FFFFFF, 0x10FFFFFF, 0x00000000, 0x14FFFFFF},
                        new float[]{0f, 0.24f, 0.62f, 1f},
                        Shader.TileMode.CLAMP
                ));
                int softTint = (tintColor & 0x00FFFFFF) | 0x68000000;
                rimShader = new SweepGradient(
                        w / 2f, h / 2f,
                        new int[]{0x88FFFFFF, 0x22FFFFFF, softTint, 0x1CFFFFFF, 0x7AFFFFFF, 0x26FFFFFF, 0x88FFFFFF},
                        new float[]{0f, 0.18f, 0.34f, 0.52f, 0.70f, 0.86f, 1f}
                );
                rimPaint.setShader(rimShader);
            }

            canvas.drawRoundRect(bounds, radius, radius, bodyPaint);
            canvas.drawRoundRect(bounds, radius, radius, topSheenPaint);

            innerBounds.set(bounds.left + 2f, bounds.top + 2f, bounds.right - 2f, bounds.bottom - 2f);
            canvas.drawRoundRect(innerBounds, Math.max(0f, radius - 2f), Math.max(0f, radius - 2f), innerRimPaint);

            if (rimShader != null) {
                sweepMatrix.reset();
                sweepMatrix.setRotate(specularAngle, w / 2f, h / 2f);
                rimShader.setLocalMatrix(sweepMatrix);
                canvas.drawRoundRect(bounds, radius, radius, rimPaint);
            }
            super.onDraw(canvas);
        }
    }

    /** Expanding soft emerald glass ring ripple around the Accept button. */
    private static final class CallRingRippleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float progress = 0f;

        CallRingRippleView(Context ctx, int color) {
            super(ctx);
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, dp(ctx, 2)));
        }

        void setProgress(float p) {
            this.progress = p;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float baseR = Math.min(cx, cy) * 0.92f;
            float r = baseR + progress * dp(getContext(), 9);
            int alpha = (int) ((1f - progress) * 145f);
            if (alpha > 4) {
                paint.setAlpha(alpha);
                canvas.drawCircle(cx, cy, r, paint);
            }
        }
    }

    /** Mini Messenger lightning-bubble badge placed at bottom-right of caller avatar (CallKit style). */
    private static final class MessengerMiniBadgeView extends View {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint boltPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path bolt = new Path();

        MessengerMiniBadgeView(Context ctx) {
            super(ctx);
            bgPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setColor(0xFF0A0D14);
            rimPaint.setStrokeWidth(Math.max(2f, dp(ctx, 1) * 1.4f));
            boltPaint.setColor(Color.WHITE);
            boltPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float r = Math.min(w, h) / 2f - 1f;
            bgPaint.setShader(new LinearGradient(0f, 0f, w, h, 0xFF00C6FF, 0xFF006AFF, Shader.TileMode.CLAMP));
            canvas.drawCircle(w / 2f, h / 2f, r, bgPaint);
            canvas.drawCircle(w / 2f, h / 2f, r, rimPaint);

            bolt.reset();
            bolt.moveTo(w * 0.28f, h * 0.62f);
            bolt.lineTo(w * 0.46f, h * 0.36f);
            bolt.lineTo(w * 0.56f, h * 0.49f);
            bolt.lineTo(w * 0.72f, h * 0.38f);
            bolt.lineTo(w * 0.54f, h * 0.64f);
            bolt.lineTo(w * 0.44f, h * 0.51f);
            bolt.close();
            canvas.drawPath(bolt, boltPaint);
        }
    }

    /** Crisp anti-aliased vector glyph matching Apple SF Symbols phone.fill / phone.down.fill / video.fill. */
    private static final class IosPhoneGlyphView extends View {
        static final int MODE_ACCEPT = 0;
        static final int MODE_DECLINE = 1;
        static final int MODE_VIDEO = 2;

        private final int mode;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();

        IosPhoneGlyphView(Context ctx, int mode) {
            super(ctx);
            this.mode = mode;
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;

            if (mode == MODE_VIDEO) {
                rect.set(w * 0.08f, h * 0.24f, w * 0.68f, h * 0.76f);
                canvas.drawRoundRect(rect, w * 0.14f, w * 0.14f, paint);
                path.reset();
                path.moveTo(w * 0.71f, h * 0.42f);
                path.lineTo(w * 0.94f, h * 0.27f);
                path.lineTo(w * 0.94f, h * 0.73f);
                path.lineTo(w * 0.71f, h * 0.58f);
                path.close();
                canvas.drawPath(path, paint);
                return;
            }

            canvas.save();
            if (mode == MODE_DECLINE) {
                canvas.rotate(135f, w * 0.5f, h * 0.5f);
            }
            float s = Math.min(w, h) / 24f;
            canvas.scale(s, s);
            path.reset();
            path.moveTo(6.62f, 10.79f);
            path.cubicTo(8.06f, 13.62f, 10.38f, 15.94f, 13.21f, 17.38f);
            path.lineTo(15.41f, 15.18f);
            path.cubicTo(15.69f, 14.90f, 16.08f, 14.82f, 16.43f, 14.93f);
            path.cubicTo(17.55f, 15.30f, 18.75f, 15.50f, 20.0f, 15.50f);
            path.cubicTo(20.55f, 15.50f, 21.0f, 15.95f, 21.0f, 16.50f);
            path.lineTo(21.0f, 20.0f);
            path.cubicTo(21.0f, 20.55f, 20.55f, 21.0f, 20.0f, 21.0f);
            path.cubicTo(10.61f, 21.0f, 3.0f, 13.39f, 3.0f, 4.0f);
            path.cubicTo(3.0f, 3.45f, 3.45f, 3.0f, 4.0f, 3.0f);
            path.lineTo(7.50f, 3.0f);
            path.cubicTo(8.05f, 3.0f, 8.50f, 3.45f, 8.50f, 4.0f);
            path.cubicTo(8.50f, 5.25f, 8.70f, 6.45f, 9.07f, 7.57f);
            path.cubicTo(9.18f, 7.92f, 9.10f, 8.31f, 8.82f, 8.59f);
            path.lineTo(6.62f, 10.79f);
            path.close();
            canvas.drawPath(path, paint);
            canvas.restore();
        }
    }

    /** Symmetric 5-bar iOS 27 Dynamic Island animated voice waveform. */
    private static final class IosWaveformView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private float phase = 0f;

        IosWaveformView(Context ctx, int color) {
            super(ctx);
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
        }

        void setPhase(float p) {
            this.phase = p;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;
            int bars = 5;
            float barW = w / (bars * 2f - 1f);
            float r = barW / 2f;
            float cy = h / 2f;
            float[] envelope = {0.65f, 0.90f, 1.0f, 0.90f, 0.65f};
            for (int i = 0; i < bars; i++) {
                double wave = 0.5 + 0.5 * Math.sin(phase + i * 1.05);
                float bh = (float) (h * envelope[i] * (0.26 + 0.72 * wave));
                float left = i * barW * 2f;
                barRect.set(left, cy - bh / 2f, left + barW, cy + bh / 2f);
                canvas.drawRoundRect(barRect, r, r, paint);
            }
        }
    }

    @TargetApi(28)
    private static final class Api28CallPersonHelper {
        static String extractName(Bundle extras) {
            try {
                Parcelable p = extras.getParcelable("android.callPerson");
                if (p instanceof Person) {
                    CharSequence name = ((Person) p).getName();
                    return name != null ? name.toString().trim() : null;
                }
            } catch (Throwable ignored) {}
            return null;
        }

        static Icon extractIcon(Bundle extras) {
            try {
                Parcelable p = extras.getParcelable("android.callPerson");
                if (p instanceof Person) {
                    return ((Person) p).getIcon();
                }
            } catch (Throwable ignored) {}
            return null;
        }
    }

    @TargetApi(28)
    private static final class Api28WindowHelper {
        static void enableCutoutShortEdges(WindowManager.LayoutParams lp) {
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
    }

    @TargetApi(30)
    private static final class Api30WindowHelper {
        static void enableCutoutAlways(WindowManager.LayoutParams lp) {
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }
    }

    @TargetApi(31)
    private static final class Api31BlurHelper {
        static void applyBackdropBlur(WindowManager.LayoutParams lp, int radiusPx) {
            try {
                lp.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
                lp.setBlurBehindRadius(radiusPx);
            } catch (Throwable ignored) {}
        }
    }

    @TargetApi(34)
    private static final class Api34PendingIntentHelper {
        static void sendAllowBal(PendingIntent pi) throws PendingIntent.CanceledException {
            ActivityOptions opts = ActivityOptions.makeBasic();
            opts.setPendingIntentBackgroundActivityStartMode(
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
            pi.send(opts.toBundle());
        }
    }
}
