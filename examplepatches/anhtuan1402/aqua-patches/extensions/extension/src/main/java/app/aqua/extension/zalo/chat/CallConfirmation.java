package app.aqua.extension.zalo.chat;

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
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Method;

import app.aqua.extension.zalo.shared.ZaloEnv;
import app.aqua.extension.zalo.ui.ZaloUi;

/**
 * Intercepts voice, video, and group call taps in ChatView's header bar and asks the user
 * to confirm before placing the call using a native Zalo ZDS-styled modal dialog.
 */
@SuppressWarnings("unused")
public final class CallConfirmation {
    private static final String TAG = "AquaCallConfirm";

    private static volatile boolean bypassing;

    private CallConfirmation() { }

    // Populated by ConfirmBeforeCallingPatch with ChatView's obfuscated header-action dispatcher.
    private static String dispatchMethodName() {
        return "";
    }

    /**
     * Returns true if the tap was intercepted to display a confirmation dialog; false to proceed.
     */
    public static boolean interceptChatHeaderClick(Object chatView, Object buttonEnum) {
        if (bypassing || chatView == null || !(buttonEnum instanceof Enum<?>)) return false;
        String actionName = ((Enum<?>) buttonEnum).name();
        final boolean isVoice = "BTN_VOICE_CALL".equals(actionName);
        final boolean isVideo = "BTN_VIDEO_CALL".equals(actionName);
        final boolean isGroup = "BTN_GROUP_CALL".equals(actionName);
        if (!isVoice && !isVideo && !isGroup) return false;

        try {
            Context context = resolveContext(chatView);
            if (!ChatOptions.isCallConfirmationEnabled(context)) return false;

            Activity activity = ZaloEnv.activityOf(context);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;

            String methodName = dispatchMethodName();
            if (methodName.isEmpty()) return false;

            Method dispatcher = findDispatcher(chatView.getClass(), methodName, buttonEnum.getClass());
            if (dispatcher == null) return false;

            View refView = chatView instanceof View ? (View) chatView : null;
            showConfirmDialog(activity, refView, isVideo, isGroup, () -> {
                bypassing = true;
                try {
                    dispatcher.invoke(chatView, buttonEnum);
                } catch (Throwable failure) {
                    Log.e(TAG, "Failed to resume confirmed call", failure);
                } finally {
                    bypassing = false;
                }
            });
            return true;
        } catch (Throwable failure) {
            Log.e(TAG, "Call confirmation failed, allowing call", failure);
            return false;
        }
    }

    private static Context resolveContext(Object chatView) {
        try {
            Object ctx = chatView.getClass().getMethod("getContext").invoke(chatView);
            if (ctx instanceof Context) return (Context) ctx;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Fall back to app context below.
        }
        return ZaloEnv.appContext();
    }

    private static Method findDispatcher(Class<?> owner, String methodName, Class<?> paramType) {
        Class<?> current = owner;
        while (current != null && current != Object.class) {
            try {
                Method method = current.getDeclaredMethod(methodName, paramType);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private static void showConfirmDialog(
        Activity activity,
        View referenceView,
        boolean isVideo,
        boolean isGroup,
        Runnable onConfirm
    ) {
        boolean darkMode = referenceView != null
            ? ZaloUi.isDarkMode(activity, referenceView)
            : ZaloUi.isDarkMode(activity);
        boolean vietnamese = ZaloEnv.isVietnamese(activity);

        String title;
        String message;
        String confirmText;
        if (isGroup) {
            title = vietnamese ? "Gọi nhóm" : "Group call";
            message = vietnamese
                ? "Bạn có muốn bắt đầu cuộc gọi nhóm này không?"
                : "Do you want to start this group call?";
            confirmText = vietnamese ? "Gọi nhóm" : "Call";
        } else if (isVideo) {
            title = vietnamese ? "Gọi video" : "Video call";
            message = vietnamese
                ? "Bạn có muốn thực hiện cuộc gọi video này không?"
                : "Do you want to start this video call?";
            confirmText = vietnamese ? "Gọi video" : "Call";
        } else {
            title = vietnamese ? "Gọi thoại" : "Voice call";
            message = vietnamese
                ? "Bạn có muốn thực hiện cuộc gọi thoại này không?"
                : "Do you want to start this voice call?";
            confirmText = vietnamese ? "Gọi" : "Call";
        }

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        int bgColor = darkMode ? 0xFF222428 : 0xFFFFFFFF;
        int strokeColor = darkMode ? 0xFF32353B : 0x10000000;
        int primaryText = darkMode ? 0xFFF2F4F7 : 0xFF141415;
        int secondaryText = darkMode ? 0xFFA4ACB6 : 0xFF5E6670;
        int dividerColor = darkMode ? 0xFF33363D : 0xFFE6E8EC;
        int accentBlue = ZaloUi.accentColor(darkMode);
        int badgeBg = darkMode ? 0xFF182A44 : 0xFFE8F1FF;
        int cancelText = darkMode ? 0xFFD6DAE0 : 0xFF141415;
        int rippleColor = darkMode ? 0x24FFFFFF : 0x14000000;
        float radius = ZaloUi.dp(activity, 16);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(bgColor);
        cardBg.setCornerRadius(radius);
        cardBg.setStroke(Math.max(1, Math.round(activity.getResources().getDisplayMetrics().density * 0.5f)), strokeColor);
        card.setBackground(cardBg);
        card.setElevation(ZaloUi.dp(activity, 12));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            card.setOutlineAmbientShadowColor(darkMode ? 0x88000000 : 0x24001A40);
            card.setOutlineSpotShadowColor(darkMode ? 0xAA000000 : 0x36001A40);
        }

        // Zalo native ZDS modal body: soft blue icon badge + centered title & subtitle
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(
            ZaloUi.dp(activity, 22),
            ZaloUi.dp(activity, 24),
            ZaloUi.dp(activity, 22),
            ZaloUi.dp(activity, 20)
        );

        View iconBadge = buildCallIconBadge(activity, isVideo, badgeBg, accentBlue);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
            ZaloUi.dp(activity, 48), ZaloUi.dp(activity, 48));
        badgeLp.bottomMargin = ZaloUi.dp(activity, 14);
        content.addView(iconBadge, badgeLp);

        TextView titleView = ZaloUi.label(activity, title, darkMode);
        titleView.setTextColor(primaryText);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        titleView.setGravity(Gravity.CENTER);
        content.addView(titleView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView messageView = ZaloUi.label(activity, message, darkMode);
        messageView.setTextColor(secondaryText);
        messageView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        messageView.setGravity(Gravity.CENTER);
        messageView.setLineSpacing(ZaloUi.dp(activity, 2), 1.0f);
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        msgLp.topMargin = ZaloUi.dp(activity, 8);
        content.addView(messageView, msgLp);

        card.addView(content, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Crisp hairline divider matching Zalo's native alert dialogs
        int hairline = Math.max(1, Math.round(activity.getResources().getDisplayMetrics().density * 0.6f));
        View hDivider = new View(activity);
        hDivider.setBackgroundColor(dividerColor);
        card.addView(hDivider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, hairline));

        // Split 2-button bottom bar: [ Hủy | Gọi ]
        LinearLayout buttons = new LinearLayout(activity);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        int btnHeight = ZaloUi.dp(activity, 50);

        TextView cancelBtn = buildSplitActionButton(
            vietnamese ? "Hủy" : "Cancel",
            cancelText,
            Typeface.create("sans-serif-medium", Typeface.NORMAL),
            rippleColor,
            new float[]{0f, 0f, 0f, 0f, 0f, 0f, radius, radius},
            activity,
            darkMode
        );
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        buttons.addView(cancelBtn, new LinearLayout.LayoutParams(0, btnHeight, 1f));

        View vDivider = new View(activity);
        vDivider.setBackgroundColor(dividerColor);
        buttons.addView(vDivider, new LinearLayout.LayoutParams(hairline, btnHeight));

        TextView confirmBtn = buildSplitActionButton(
            confirmText,
            accentBlue,
            Typeface.create("sans-serif-medium", Typeface.BOLD),
            rippleColor,
            new float[]{0f, 0f, 0f, 0f, radius, radius, 0f, 0f},
            activity,
            darkMode
        );
        confirmBtn.setOnClickListener(v -> {
            dialog.dismiss();
            onConfirm.run();
        });
        buttons.addView(confirmBtn, new LinearLayout.LayoutParams(0, btnHeight, 1f));

        card.addView(buttons, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, btnHeight));

        dialog.setContentView(card);
        dialog.show();

        // Must configure Window layout & transparent frame AFTER dialog.show() so Android doesn't
        // override our width with the default dialog theme inset.
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setWindowAnimations(android.R.style.Animation_Dialog);
            window.setGravity(Gravity.CENTER);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.48f);
            int width = Math.min(
                (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.84f),
                ZaloUi.dp(activity, 316)
            );
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static View buildCallIconBadge(Context context, boolean isVideo, int bgColor, int iconColor) {
        Drawable zdsIcon = ZaloUi.zdsIconTinted(context, isVideo ? "video" : "call", iconColor);
        if (zdsIcon == null && isVideo) {
            zdsIcon = ZaloUi.zdsIconTinted(context, "video_call", iconColor);
        }
        if (zdsIcon != null) {
            FrameLayout circle = new FrameLayout(context);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(bgColor);
            circle.setBackground(bg);

            View glyph = new View(context);
            glyph.setBackground(zdsIcon);
            int iconSize = ZaloUi.dp(context, 24);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER);
            circle.addView(glyph, lp);
            return circle;
        }
        return new FallbackCallIconBadge(context, isVideo, bgColor, iconColor);
    }

    private static TextView buildSplitActionButton(
        String text,
        int textColor,
        Typeface typeface,
        int rippleColor,
        float[] cornerRadii,
        Context context,
        boolean darkMode
    ) {
        TextView btn = ZaloUi.label(context, text, darkMode);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        btn.setTypeface(typeface);
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadii(cornerRadii);
        btn.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask));
        return btn;
    }

    /** Crisp vector handset / video camera glyph used only if the ZDS drawable name is absent. */
    private static final class FallbackCallIconBadge extends View {
        private final boolean isVideo;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bodyRect = new RectF();
        private final Path path = new Path();

        FallbackCallIconBadge(Context context, boolean isVideo, int bgColor, int iconColor) {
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

                path.reset();
                path.moveTo(right + s * 0.05f, cy - s * 0.13f);
                path.lineTo(cx + s * 0.54f, cy - s * 0.30f);
                path.lineTo(cx + s * 0.54f, cy + s * 0.30f);
                path.lineTo(right + s * 0.05f, cy + s * 0.13f);
                path.close();
                canvas.drawPath(path, iconPaint);
            } else {
                canvas.save();
                canvas.translate(cx - s * 0.5f, cy - s * 0.5f);
                float k = s / 24f;
                path.reset();
                path.moveTo(6.62f * k, 10.79f * k);
                path.cubicTo(8.06f * k, 13.62f * k, 10.38f * k, 15.94f * k, 13.21f * k, 17.38f * k);
                path.lineTo(15.41f * k, 15.18f * k);
                path.cubicTo(15.69f * k, 14.90f * k, 16.08f * k, 14.82f * k, 16.43f * k, 14.93f * k);
                path.cubicTo(17.55f * k, 15.30f * k, 18.75f * k, 15.50f * k, 20.00f * k, 15.50f * k);
                path.cubicTo(20.55f * k, 15.50f * k, 21.00f * k, 15.95f * k, 21.00f * k, 16.50f * k);
                path.lineTo(21.00f * k, 20.00f * k);
                path.cubicTo(21.00f * k, 20.55f * k, 20.55f * k, 21.00f * k, 20.00f * k, 21.00f * k);
                path.cubicTo(10.61f * k, 21.00f * k, 3.00f * k, 13.39f * k, 3.00f * k, 4.00f * k);
                path.cubicTo(3.00f * k, 3.45f * k, 3.45f * k, 3.00f * k, 4.00f * k, 3.00f * k);
                path.lineTo(7.50f * k, 3.00f * k);
                path.cubicTo(8.05f * k, 3.00f * k, 8.50f * k, 3.45f * k, 8.50f * k, 4.00f * k);
                path.cubicTo(8.50f * k, 5.25f * k, 8.70f * k, 6.45f * k, 9.07f * k, 7.57f * k);
                path.cubicTo(9.18f * k, 7.92f * k, 9.10f * k, 8.31f * k, 8.82f * k, 8.59f * k);
                path.close();
                canvas.drawPath(path, iconPaint);
                canvas.restore();
            }
        }
    }
}
