package dev.jason.gboardpatches.extension.clipboard;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Injects a floating Samsung-style Backspace button in the bottom-right corner of Gboard's
 * Clipboard panel. Supports single tap and hold-to-repeat deletion.
 */
final class GboardClipboardBackspaceButton {
    static final String BUTTON_TAG = "gboard_patches_clipboard_backspace_btn";
    private static final int BUTTON_SIZE_DP = 52;
    private static final int MARGIN_DP = 16;
    private static final int ICON_PADDING_DP = 14;
    private static final long INITIAL_REPEAT_DELAY_MS = 400L;
    private static final long REPEAT_INTERVAL_MS = 55L;

    private GboardClipboardBackspaceButton() {
    }

    static void sync(View recycler, Context context, boolean enabled) {
        if (recycler == null || context == null) {
            return;
        }
        try {
            FrameLayout host = findOverlayHost(recycler);
            if (host == null) {
                return;
            }
            // Remove any stale button that may have been left on a shared ancestor.
            removeStaleButtonsAbove(host);
            View existing = findDirectChildByTag(host, BUTTON_TAG);
            if (!enabled || !shouldKeepVisible(recycler)) {
                if (existing != null) {
                    removeFromParent(existing);
                }
                return;
            }
            boolean dark = isKeyboardDarkTheme(host, context);
            int bgColor = dark ? 0xFF2B2D33 : 0xFFFFFFFF;
            int strokeColor = dark ? 0x24FFFFFF : 0x1A000000;
            int iconColor = dark ? 0xFFF1F3F4 : 0xFF1C1B1F;
            if (existing instanceof BackspaceFab button) {
                updateButtonAppearance(button, bgColor, strokeColor, iconColor);
                button.bindTargetRecycler(recycler);
                button.setVisibility(View.VISIBLE);
                button.bringToFront();
                return;
            }
            if (existing != null) {
                removeFromParent(existing);
            }
            BackspaceFab button = createButton(context, bgColor, strokeColor, iconColor);
            button.bindTargetRecycler(recycler);
            attachButton(host, button);
        } catch (Throwable ignored) {
            // Never disrupt Gboard's stock clipboard layout.
        }
    }

    static boolean shouldKeepVisible(View recycler) {
        return recycler != null && recycler.isAttachedToWindow() && recycler.isShown();
    }

    /**
     * Picks the innermost FrameLayout ancestor inside the Clipboard panel rather than climbing
     * to the shared keyboard-base-area container (which stays visible on QWERTY).
     */
    static FrameLayout findOverlayHost(View recycler) {
        View current = recycler;
        FrameLayout sharedFallback = null;
        for (int depth = 0; depth < 8 && current != null; depth++) {
            if (current.getParent() instanceof ViewGroup parent) {
                if (parent instanceof FrameLayout frame) {
                    if (isSharedKeyboardContainer(frame)) {
                        if (sharedFallback == null) {
                            sharedFallback = frame;
                        }
                        break;
                    }
                    return frame;
                }
                current = parent;
            } else {
                break;
            }
        }
        return sharedFallback;
    }

    static boolean isSharedKeyboardContainer(View view) {
        Object tag = view == null ? null : view.getTag();
        if (!(tag instanceof String s)) {
            return false;
        }
        return s.contains("keyboard-base-area") || s.contains("keyboard-outline");
    }

    private static void removeStaleButtonsAbove(View host) {
        View current = host;
        for (int depth = 0; depth < 6 && current != null; depth++) {
            if (current.getParent() instanceof ViewGroup parent) {
                View stale = findDirectChildByTag(parent, BUTTON_TAG);
                if (stale != null) {
                    parent.removeView(stale);
                }
                current = parent;
            } else {
                break;
            }
        }
    }

    private static View findDirectChildByTag(ViewGroup parent, String tag) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (tag.equals(child.getTag())) {
                return child;
            }
        }
        return null;
    }

    private static void removeFromParent(View view) {
        if (view != null && view.getParent() instanceof ViewGroup parent) {
            parent.removeView(view);
        }
    }

    private static BackspaceFab createButton(Context context, int bgColor, int strokeColor, int iconColor) {
        BackspaceFab button = new BackspaceFab(context);
        button.setTag(BUTTON_TAG);
        button.setContentDescription(isRussian(context) ? "Удалить символ" : "Backspace");
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int padPx = dpToPx(context, ICON_PADDING_DP);
        button.setPadding(padPx, padPx, padPx, padPx);
        button.setElevation(dpToPx(context, 4));
        updateButtonAppearance(button, bgColor, strokeColor, iconColor);
        installTouchRepeatHandler(button);
        return button;
    }

    private static void updateButtonAppearance(ImageButton button, int bgColor, int strokeColor, int iconColor) {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(bgColor);
        circle.setStroke(dpToPx(button.getContext(), 1), strokeColor);
        button.setBackground(circle);
        if (button.getDrawable() instanceof BackspaceIconDrawable icon) {
            icon.setColor(iconColor);
            button.invalidate();
        } else {
            button.setImageDrawable(new BackspaceIconDrawable(iconColor));
        }
    }

    private static void attachButton(FrameLayout host, ImageButton button) {
        Context context = host.getContext();
        int sizePx = dpToPx(context, BUTTON_SIZE_DP);
        int marginPx = dpToPx(context, MARGIN_DP);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                sizePx, sizePx, Gravity.BOTTOM | Gravity.END);
        params.setMargins(0, 0, marginPx, marginPx);
        host.addView(button, params);
        button.bringToFront();
    }

    private static void installTouchRepeatHandler(ImageButton button) {
        Handler handler = new Handler(Looper.getMainLooper());
        final boolean[] pressed = new boolean[1];
        Runnable repeatRunnable = new Runnable() {
            @Override
            public void run() {
                if (!pressed[0] || !button.isAttachedToWindow()) {
                    return;
                }
                dispatchBackspace(button);
                handler.postDelayed(this, REPEAT_INTERVAL_MS);
            }
        };
        button.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pressed[0] = true;
                    v.setPressed(true);
                    v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(70).start();
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    dispatchBackspace(v);
                    handler.removeCallbacks(repeatRunnable);
                    handler.postDelayed(repeatRunnable, INITIAL_REPEAT_DELAY_MS);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    pressed[0] = false;
                    v.setPressed(false);
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(90).start();
                    handler.removeCallbacks(repeatRunnable);
                    return true;
                default:
                    return false;
            }
        });
    }

    static void dispatchBackspace(View view) {
        try {
            InputMethodService service = resolveInputMethodService(view);
            if (service != null) {
                service.sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
            }
        } catch (Throwable ignored) {
            // Never crash IME on dispatch failure.
        }
    }

    private static InputMethodService resolveInputMethodService(View view) {
        Context context = view == null ? null : view.getContext();
        for (int depth = 0; depth < 12 && context != null; depth++) {
            if (context instanceof InputMethodService ims) {
                return ims;
            }
            if (context instanceof ContextWrapper wrapper) {
                context = wrapper.getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    private static boolean isKeyboardDarkTheme(View host, Context context) {
        View current = host;
        for (int depth = 0; depth < 6 && current != null; depth++) {
            Drawable bg = current.getBackground();
            if (bg instanceof ColorDrawable colorDrawable) {
                int c = colorDrawable.getColor();
                if (Color.alpha(c) > 128) {
                    return Color.luminance(c) < 0.45f;
                }
            }
            if (current.getParent() instanceof View parent) {
                current = parent;
            } else {
                break;
            }
        }
        TextView sample = findSampleTextView(host);
        if (sample != null) {
            int tc = sample.getCurrentTextColor();
            if (Color.alpha(tc) > 128) {
                return Color.luminance(tc) > 0.5f;
            }
        }
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static TextView findSampleTextView(View view) {
        if (view instanceof TextView tv && tv.getVisibility() == View.VISIBLE
                && tv.getText() != null && tv.getText().length() > 0) {
            return tv;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findSampleTextView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean isRussian(Context context) {
        Locale locale = context.getResources().getConfiguration().getLocales().isEmpty()
                ? Locale.getDefault()
                : context.getResources().getConfiguration().getLocales().get(0);
        return locale != null && "ru".equalsIgnoreCase(locale.getLanguage());
    }

    private static int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.max(1, Math.round(dp * density));
    }

    /**
     * Self-policing FAB that automatically removes itself the instant the Clipboard RecyclerView
     * is hidden, detached, or replaced by the main QWERTY layout.
     */
    private static final class BackspaceFab extends ImageButton {
        private WeakReference<View> targetRecyclerRef = new WeakReference<>(null);
        private final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            if (!shouldKeepVisible(targetRecyclerRef.get())) {
                setVisibility(View.GONE);
                post(() -> removeFromParent(BackspaceFab.this));
                return false;
            }
            return true;
        };

        BackspaceFab(Context context) {
            super(context);
        }

        void bindTargetRecycler(View recycler) {
            targetRecyclerRef = new WeakReference<>(recycler);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ViewTreeObserver vto = getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(preDrawListener);
                vto.addOnPreDrawListener(preDrawListener);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            ViewTreeObserver vto = getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(preDrawListener);
            }
            super.onDetachedFromWindow();
        }
    }

    /** Crisp Material-style Backspace vector icon drawn directly via Canvas. */
    static final class BackspaceIconDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path outline = new Path();

        BackspaceIconDrawable(int color) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setColor(int color) {
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float w = b.width();
            float h = b.height();
            float s = Math.min(w, h);
            float ox = b.left + (w - s) * 0.5f;
            float oy = b.top + (h - s) * 0.5f;
            paint.setStrokeWidth(Math.max(1.8f, s * 0.085f));

            outline.reset();
            outline.moveTo(ox + s * 0.34f, oy + s * 0.22f);
            outline.lineTo(ox + s * 0.86f, oy + s * 0.22f);
            outline.lineTo(ox + s * 0.86f, oy + s * 0.78f);
            outline.lineTo(ox + s * 0.34f, oy + s * 0.78f);
            outline.lineTo(ox + s * 0.12f, oy + s * 0.50f);
            outline.close();
            canvas.drawPath(outline, paint);

            canvas.drawLine(ox + s * 0.48f, oy + s * 0.38f, ox + s * 0.70f, oy + s * 0.62f, paint);
            canvas.drawLine(ox + s * 0.70f, oy + s * 0.38f, ox + s * 0.48f, oy + s * 0.62f, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
