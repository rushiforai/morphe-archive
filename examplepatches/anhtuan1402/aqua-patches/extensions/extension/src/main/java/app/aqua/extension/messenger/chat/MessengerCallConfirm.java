package app.aqua.extension.messenger.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.Executor;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import app.aqua.extension.messenger.settings.MessengerPrefs;
import app.aqua.extension.messenger.shared.MessengerEnv;
import app.aqua.extension.messenger.shared.MessengerUi;

/**
 * Intercepts outgoing Messenger voice/video calls and shows a native Messenger-styled confirmation
 * dialog before proceeding. Returns a Guava SettableFuture completed with either the real call
 * outcome (on Confirm) or CallStartOutcome(CALL_ABORTED) (on Cancel).
 */
@SuppressWarnings("unused")
public final class MessengerCallConfirm {
    private static final String TAG = "AquaMsgCall";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ThreadLocal<Boolean> BYPASS = new ThreadLocal<>();
    private static final Executor DIRECT_EXECUTOR = Runnable::run;

    private MessengerCallConfirm() { }

    public static boolean isEnabled(Context context) {
        return MessengerPrefs.bool(
            context,
            MessengerPrefs.CONFIRM_BEFORE_CALLING,
            MessengerPrefs.DEFAULT_CONFIRM_BEFORE_CALLING
        );
    }

    /**
     * Called at the entry of the RTC call-launcher method.
     *
     * @return a SettableFuture if intercepted (caller must return it immediately), or null to let
     *         the original call proceed normally.
     */
    public static Object interceptCall(
        Object launcher,
        Context context,
        Object fbUserSession,
        Object callStartParams,
        String launchMethodName,
        String videoFieldName
    ) {
        if (Boolean.TRUE.equals(BYPASS.get())) return null;
        if (launcher == null || callStartParams == null) return null;
        if (!isEnabled(context)) return null;

        Activity activity = MessengerEnv.activityOf(context);
        if (activity == null) activity = MessengerEnv.currentActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }

        Object settableFuture = createSettableFuture();
        if (settableFuture == null) return null;

        boolean isVideo = readBooleanField(callStartParams, videoFieldName);
        Activity dialogActivity = activity;

        MAIN.post(() -> showConfirmDialog(
            dialogActivity,
            launcher,
            context,
            fbUserSession,
            callStartParams,
            launchMethodName,
            isVideo,
            settableFuture
        ));
        return settableFuture;
    }

    private static void showConfirmDialog(
        Activity activity,
        Object launcher,
        Context context,
        Object fbUserSession,
        Object callStartParams,
        String launchMethodName,
        boolean isVideo,
        Object settableFuture
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            completeCancelled(settableFuture);
            return;
        }

        boolean dark = isMessengerDarkMode(activity);
        boolean vi = MessengerEnv.isVietnamese(activity);

        String title = isVideo
            ? (vi ? "Bắt đầu cuộc gọi video?" : "Start video call?")
            : (vi ? "Bắt đầu cuộc gọi thoại?" : "Start voice call?");
        String message = isVideo
            ? (vi ? "Nhấn Gọi video để bắt đầu cuộc gọi trên Messenger." : "Tap Video call to start this call on Messenger.")
            : (vi ? "Nhấn Gọi để bắt đầu cuộc gọi thoại trên Messenger." : "Tap Call to start this voice call on Messenger.");
        String callLabel = isVideo
            ? (vi ? "Gọi video" : "Video call")
            : (vi ? "Gọi" : "Call");
        String cancelLabel = vi ? "Hủy" : "Cancel";

        AtomicBoolean decided = new AtomicBoolean(false);
        try {
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            int surfaceBg = dark ? 0xFF242526 : 0xFFFFFFFF;
            int surfaceStroke = dark ? 0xFF333538 : 0x0D000000;
            int primaryText = dark ? 0xFFE4E6EB : 0xFF050505;
            int secondaryText = dark ? 0xFFB0B3B8 : 0xFF65676B;
            int primaryBtnBg = dark ? 0xFF2D88FF : 0xFF0084FF;
            int cancelBtnBg = dark ? 0xFF3A3B3C : 0xFFE4E6EB;
            int cancelBtnText = dark ? 0xFFE4E6EB : 0xFF050505;
            int badgeBg = dark ? 0xFF1A2B45 : 0xFFE7F3FF;
            int badgeIcon = dark ? 0xFF4599FF : 0xFF0084FF;

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(
                MessengerUi.dp(activity, 22),
                MessengerUi.dp(activity, 24),
                MessengerUi.dp(activity, 22),
                MessengerUi.dp(activity, 20)
            );
            card.setBackground(MessengerUi.roundedRect(
                surfaceBg,
                MessengerUi.dp(activity, 22),
                Math.max(1, MessengerUi.dp(activity, 0.5f)),
                surfaceStroke
            ));
            card.setElevation(MessengerUi.dp(activity, 14));

            // Messenger circular call/video icon badge
            CallIconBadge iconBadge = new CallIconBadge(activity, isVideo, badgeBg, badgeIcon);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                MessengerUi.dp(activity, 48),
                MessengerUi.dp(activity, 48)
            );
            iconLp.bottomMargin = MessengerUi.dp(activity, 14);
            card.addView(iconBadge, iconLp);

            TextView titleView = new TextView(activity);
            titleView.setText(title);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
            titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            titleView.setTextColor(primaryText);
            titleView.setGravity(Gravity.CENTER);
            card.addView(titleView);

            TextView msgView = new TextView(activity);
            msgView.setText(message);
            msgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            msgView.setTextColor(secondaryText);
            msgView.setGravity(Gravity.CENTER);
            msgView.setLineSpacing(MessengerUi.dp(activity, 2), 1.0f);
            LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            msgLp.topMargin = MessengerUi.dp(activity, 8);
            msgLp.bottomMargin = MessengerUi.dp(activity, 22);
            card.addView(msgView, msgLp);

            // Messenger MDS pill action row
            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            int pillHeight = MessengerUi.dp(activity, 42);
            float pillRadius = MessengerUi.dp(activity, 21);

            TextView cancelBtn = buildPillButton(
                activity,
                cancelLabel,
                cancelBtnBg,
                cancelBtnText,
                dark ? 0x26FFFFFF : 0x16000000,
                pillRadius
            );
            cancelBtn.setOnClickListener(v -> {
                dialog.dismiss();
                if (decided.compareAndSet(false, true)) {
                    completeCancelled(settableFuture);
                }
            });
            LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, pillHeight, 1f);
            cancelLp.rightMargin = MessengerUi.dp(activity, 10);
            actions.addView(cancelBtn, cancelLp);

            TextView callBtn = buildPillButton(
                activity,
                callLabel,
                primaryBtnBg,
                Color.WHITE,
                0x33FFFFFF,
                pillRadius
            );
            callBtn.setOnClickListener(v -> {
                dialog.dismiss();
                if (decided.compareAndSet(false, true)) {
                    proceedCall(launcher, context, fbUserSession, callStartParams, launchMethodName, settableFuture);
                }
            });
            actions.addView(callBtn, new LinearLayout.LayoutParams(0, pillHeight, 1f));

            card.addView(actions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            dialog.setOnCancelListener(d -> {
                if (decided.compareAndSet(false, true)) {
                    completeCancelled(settableFuture);
                }
            });
            dialog.setOnDismissListener(d -> {
                if (decided.compareAndSet(false, true)) {
                    completeCancelled(settableFuture);
                }
            });

            dialog.setContentView(card);
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setWindowAnimations(android.R.style.Animation_Dialog);
                window.setGravity(Gravity.CENTER);
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.setDimAmount(0.52f);
                int width = Math.min(
                    (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.84f),
                    MessengerUi.dp(activity, 326)
                );
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to display call confirmation dialog", failure);
            if (decided.compareAndSet(false, true)) {
                proceedCall(launcher, context, fbUserSession, callStartParams, launchMethodName, settableFuture);
            }
        }
    }

    private static boolean isMessengerDarkMode(Activity activity) {
        if (MessengerEnv.isDarkMode(activity)) return true;
        try {
            TypedValue tv = new TypedValue();
            if (activity.getTheme().resolveAttribute(android.R.attr.colorBackground, tv, true)
                && tv.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                int c = tv.data;
                int lum = (((c >> 16) & 0xFF) * 299 + ((c >> 8) & 0xFF) * 587 + (c & 0xFF) * 114) / 1000;
                return lum < 128;
            }
        } catch (Throwable ignored) {
            // Fall back to config night mode.
        }
        return false;
    }

    private static TextView buildPillButton(
        Context context,
        String text,
        int fillColor,
        int textColor,
        int rippleColor,
        float radiusPx
    ) {
        TextView btn = new TextView(context);
        btn.setText(text);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        GradientDrawable content = new GradientDrawable();
        content.setColor(fillColor);
        content.setCornerRadius(radiusPx);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radiusPx);
        btn.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask));
        return btn;
    }

    /** Crisp vector Messenger phone / video camera glyph inside a soft circular tint badge. */
    private static final class CallIconBadge extends View {
        private final boolean isVideo;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bodyRect = new RectF();
        private final Path lensPath = new Path();
        private final Path phonePath = new Path();

        CallIconBadge(Context context, boolean isVideo, int bgColor, int iconColor) {
            super(context);
            this.isVideo = isVideo;
            bgPaint.setColor(bgColor);
            iconPaint.setColor(iconColor);
            iconPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float cx = w * 0.5f;
            float cy = h * 0.5f;
            canvas.drawCircle(cx, cy, Math.min(w, h) * 0.5f, bgPaint);

            float s = Math.min(w, h) * 0.46f;
            if (isVideo) {
                float left = cx - s * 0.54f;
                float top = cy - s * 0.34f;
                float right = cx + s * 0.16f;
                float bottom = cy + s * 0.34f;
                bodyRect.set(left, top, right, bottom);
                canvas.drawRoundRect(bodyRect, s * 0.14f, s * 0.14f, iconPaint);

                lensPath.reset();
                lensPath.moveTo(right + s * 0.05f, cy - s * 0.13f);
                lensPath.lineTo(cx + s * 0.54f, cy - s * 0.30f);
                lensPath.lineTo(cx + s * 0.54f, cy + s * 0.30f);
                lensPath.lineTo(right + s * 0.05f, cy + s * 0.13f);
                lensPath.close();
                canvas.drawPath(lensPath, iconPaint);
            } else {
                // Clean filled handset silhouette scaled to badge center
                canvas.save();
                canvas.translate(cx - s * 0.5f, cy - s * 0.5f);
                float k = s / 24f;
                phonePath.reset();
                phonePath.moveTo(6.62f * k, 10.79f * k);
                phonePath.cubicTo(8.06f * k, 13.62f * k, 10.38f * k, 15.94f * k, 13.21f * k, 17.38f * k);
                phonePath.lineTo(15.41f * k, 15.18f * k);
                phonePath.cubicTo(15.69f * k, 14.90f * k, 16.08f * k, 14.82f * k, 16.43f * k, 14.93f * k);
                phonePath.cubicTo(17.55f * k, 15.30f * k, 18.75f * k, 15.50f * k, 20.00f * k, 15.50f * k);
                phonePath.cubicTo(20.55f * k, 15.50f * k, 21.00f * k, 15.95f * k, 21.00f * k, 16.50f * k);
                phonePath.lineTo(21.00f * k, 20.00f * k);
                phonePath.cubicTo(21.00f * k, 20.55f * k, 20.55f * k, 21.00f * k, 20.00f * k, 21.00f * k);
                phonePath.cubicTo(10.61f * k, 21.00f * k, 3.00f * k, 13.39f * k, 3.00f * k, 4.00f * k);
                phonePath.cubicTo(3.00f * k, 3.45f * k, 3.45f * k, 3.00f * k, 4.00f * k, 3.00f * k);
                phonePath.lineTo(7.50f * k, 3.00f * k);
                phonePath.cubicTo(8.05f * k, 3.00f * k, 8.50f * k, 3.45f * k, 8.50f * k, 4.00f * k);
                phonePath.cubicTo(8.50f * k, 5.25f * k, 8.70f * k, 6.45f * k, 9.07f * k, 7.57f * k);
                phonePath.cubicTo(9.18f * k, 7.92f * k, 9.10f * k, 8.31f * k, 8.82f * k, 8.59f * k);
                phonePath.close();
                canvas.drawPath(phonePath, iconPaint);
                canvas.restore();
            }
        }
    }

    private static void proceedCall(
        Object launcher,
        Context context,
        Object fbUserSession,
        Object callStartParams,
        String launchMethodName,
        Object settableFuture
    ) {
        try {
            Method target = findLaunchMethod(launcher.getClass(), launchMethodName);
            if (target == null) {
                completeCancelled(settableFuture);
                return;
            }
            Object realFuture;
            BYPASS.set(Boolean.TRUE);
            try {
                realFuture = target.invoke(launcher, context, fbUserSession, callStartParams);
            } finally {
                BYPASS.remove();
            }
            forwardFuture(realFuture, settableFuture);
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to re-invoke call launcher", failure);
            completeCancelled(settableFuture);
        }
    }

    private static Method findLaunchMethod(Class<?> cls, String name) {
        for (Method m : cls.getDeclaredMethods()) {
            if (!m.getName().equals(name)) continue;
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 3
                && Context.class.isAssignableFrom(params[0])
                && params[2].getName().equals("com.facebook.rtc.interfaces.RtcCallStartParams")) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    private static void forwardFuture(Object realFuture, Object settableFuture) {
        if (realFuture == null) {
            completeCancelled(settableFuture);
            return;
        }
        try {
            Method addListener = realFuture.getClass().getMethod("addListener", Runnable.class, Executor.class);
            Runnable relay = () -> {
                try {
                    Object value = ((Future<?>) realFuture).get();
                    setFutureValue(settableFuture, value);
                } catch (Throwable t) {
                    setFutureException(settableFuture, t);
                }
            };
            addListener.invoke(realFuture, relay, DIRECT_EXECUTOR);
        } catch (Throwable failure) {
            completeCancelled(settableFuture);
        }
    }

    private static Object createSettableFuture() {
        try {
            Class<?> cls = Class.forName("com.google.common.util.concurrent.SettableFuture");
            Method create = cls.getMethod("create");
            return create.invoke(null);
        } catch (Throwable failure) {
            Log.w(TAG, "SettableFuture unavailable", failure);
            return null;
        }
    }

    private static void completeCancelled(Object settableFuture) {
        Object outcome = createAbortedOutcome();
        setFutureValue(settableFuture, outcome);
    }

    private static Object createAbortedOutcome() {
        try {
            Class<?> outcomeCls = Class.forName("com.facebook.rtc.launch.CallStartOutcome");
            for (Constructor<?> ctor : outcomeCls.getDeclaredConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 2 && params[0].isEnum() && params[1] == String.class) {
                    Object[] constants = params[0].getEnumConstants();
                    Object aborted = null;
                    if (constants != null) {
                        for (Object c : constants) {
                            String n = ((Enum<?>) c).name();
                            if ("CALL_ABORTED".equals(n) || n.contains("ABORT")) {
                                aborted = c;
                                break;
                            }
                        }
                        if (aborted == null && constants.length > 0) {
                            aborted = constants[constants.length - 1];
                        }
                    }
                    ctor.setAccessible(true);
                    return ctor.newInstance(aborted, "aqua_cancelled");
                }
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Unable to construct CallStartOutcome(CALL_ABORTED)", failure);
        }
        return null;
    }

    private static void setFutureValue(Object settableFuture, Object value) {
        try {
            Method set = settableFuture.getClass().getMethod("set", Object.class);
            set.invoke(settableFuture, value);
        } catch (Throwable ignored) {
            // Already completed.
        }
    }

    private static void setFutureException(Object settableFuture, Throwable t) {
        try {
            Method setEx = settableFuture.getClass().getMethod("setException", Throwable.class);
            setEx.invoke(settableFuture, t);
        } catch (Throwable ignored) {
            // Already completed.
        }
    }

    private static boolean readBooleanField(Object target, String fieldName) {
        if (target == null || fieldName == null || fieldName.isEmpty()) return false;
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.getBoolean(target);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
