package dev.zioyre.ramblercustomendpoint.ui;

import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.Toast;

import dev.zioyre.ramblercustomendpoint.bridge.RamblerEnhancementsBridge;

/**
 * Small "Listening / Processing" pill drawn on top of the keyboard while a custom-endpoint
 * dictation runs, and a high-visibility red error banner when dictation fails (since Android
 * frequently suppresses {@link Toast}s posted from an {@link InputMethodService}).
 * Hosts Rambler Enhancements' Hex waveform when that pack is installed, otherwise draws its own
 * RMS level bars. Falls back to Toasts when the host is not an {@link InputMethodService}.
 */
public final class StatusOverlay {
    public enum Mode { HIDDEN, CONNECTING, LISTENING, PROCESSING, MESSAGE, ERROR }

    private final Context context;
    private final Handler main = new Handler(Looper.getMainLooper());
    private PillView view;
    private final Runnable autoHide = this::hide;

    public StatusOverlay(Context context) {
        this.context = context;
    }

    public void show(Mode mode, String label) {
        showInternal(mode, label, true);
    }

    private boolean showInternal(Mode mode, String label, boolean toastFallback) {
        main.removeCallbacks(autoHide);
        PillView v = ensureView();
        if (v == null) {
            if (toastFallback
                    && (mode == Mode.ERROR || mode == Mode.MESSAGE
                            || mode == Mode.LISTENING || mode == Mode.PROCESSING)
                    && !TextUtils.isEmpty(label)) {
                toast(label);
            }
            return false;
        }
        boolean dismissible = mode == Mode.ERROR || mode == Mode.MESSAGE;
        v.setClickable(dismissible);
        v.setOnClickListener(dismissible ? clicked -> hide() : null);
        repositionToKeyboardTop(v, mode);
        v.setMode(mode, label);
        v.setVisibility(View.VISIBLE);
        v.bringToFront();
        return true;
    }

    public void setLevel(int level) {
        PillView v = view;
        if (v != null) {
            v.setLevel(level);
        }
    }

    public void setPreview(String text) {
        PillView v = view;
        if (v != null) {
            v.setPreview(text);
        }
    }

    /** Shows a transient neutral notice and hides after {@code ms}. */
    public void flash(String message, long ms) {
        if (showInternal(Mode.MESSAGE, message, true)) {
            main.postDelayed(autoHide, ms);
        }
    }

    /**
     * Shows a transient neutral notice inside Gboard's IME window (no Toast fallback).
     *
     * @return {@code true} if shown inside the IME window, {@code false} if unavailable.
     */
    public boolean flashNotice(String message, long ms) {
        if (!showInternal(Mode.MESSAGE, message, false)) {
            return false;
        }
        main.postDelayed(autoHide, ms);
        return true;
    }

    /**
     * Shows a high-visibility red error banner inside Gboard's IME window (tap to dismiss, auto-hides
     * after {@code ms}). Does not show a Toast itself so callers control fallback behavior.
     *
     * @return {@code true} if shown inside the IME window, {@code false} if unavailable.
     */
    public boolean flashError(String message, long ms) {
        if (!showInternal(Mode.ERROR, message, false)) {
            return false;
        }
        main.postDelayed(autoHide, ms);
        return true;
    }

    /** Current overlay mode (for tests). */
    public Mode currentModeForTesting() {
        PillView v = view;
        return v == null || v.getVisibility() != View.VISIBLE ? Mode.HIDDEN : v.mode;
    }

    /** Current overlay label text (for tests). */
    public String currentLabelForTesting() {
        PillView v = view;
        return v == null ? "" : v.label;
    }

    public void hide() {
        main.removeCallbacks(autoHide);
        PillView v = view;
        if (v != null) {
            v.setMode(Mode.HIDDEN, null);
            v.setVisibility(View.GONE);
        }
    }

    public void detach() {
        hide();
        PillView v = view;
        view = null;
        if (v != null && v.getParent() instanceof ViewGroup) {
            ((ViewGroup) v.getParent()).removeView(v);
        }
    }

    private void toast(String message) {
        try {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // No window token / looper; nothing else to do.
        }
    }

    private PillView ensureView() {
        if (view != null && view.isAttachedToWindow()) {
            return view;
        }
        ViewGroup decor = findDecor(context);
        if (decor == null) {
            return null;
        }
        PillView v = new PillView(decor.getContext());
        int h = dp(decor.getContext(), 44);
        int margin = dp(decor.getContext(), 8);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, h,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.setMargins(margin, 0, margin, dp(decor.getContext(), 280));
        try {
            decor.addView(v, lp);
        } catch (Throwable t) {
            return null;
        }
        view = v;
        repositionToKeyboardTop(v, Mode.CONNECTING);
        return v;
    }

    /**
     * Positions the pill directly over Gboard's top header/suggestion strip (matching where
     * native Rambler's light bar sits) by measuring the topmost visible SoftKeyboardView inside
     * the IME decor window. Never anchors at y=0 behind the status bar.
     */
    private void repositionToKeyboardTop(PillView v, Mode mode) {
        if (!(v.getParent() instanceof ViewGroup)
                || !(v.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
            return;
        }
        ViewGroup decor = (ViewGroup) v.getParent();
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) v.getLayoutParams();
        int margin = dp(decor.getContext(), 8);
        lp.height = dp(decor.getContext(), mode == Mode.ERROR ? 56 : (mode == Mode.MESSAGE ? 48 : 44));
        int kbTop = findKeyboardTopInDecor(decor);
        if (kbTop > 0) {
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.setMargins(margin, kbTop + dp(decor.getContext(), 2), margin, 0);
        } else {
            lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            lp.setMargins(margin, 0, margin, dp(decor.getContext(), 280));
        }
        v.setLayoutParams(lp);
    }

    private static int findKeyboardTopInDecor(ViewGroup decor) {
        int decorHeight = decor.getHeight();
        int[] decorLoc = new int[2];
        decor.getLocationInWindow(decorLoc);

        int[] best = {Integer.MAX_VALUE};
        findSoftKeyboardTop(decor, decorLoc[1], decorHeight, best);
        if (best[0] != Integer.MAX_VALUE) {
            return best[0];
        }
        // Fallback: android.R.id.inputArea if it's shorter than the full window.
        View inputArea = decor.findViewById(android.R.id.inputArea);
        if (inputArea != null && inputArea.getVisibility() == View.VISIBLE
                && inputArea.getHeight() > 0
                && (decorHeight <= 0 || inputArea.getHeight() < decorHeight - 40)) {
            int[] loc = new int[2];
            inputArea.getLocationInWindow(loc);
            int relY = loc[1] - decorLoc[1];
            if (relY > 0) {
                return relY;
            }
        }
        return -1;
    }

    private static void findSoftKeyboardTop(
            View node, int decorY, int decorHeight, int[] bestTop) {
        if (node == null || node.getVisibility() != View.VISIBLE) {
            return;
        }
        int h = node.getHeight();
        String cls = node.getClass().getSimpleName();
        if (h > 0 && ("SoftKeyboardView".equals(cls) || cls.endsWith("KeyboardView"))) {
            int[] loc = new int[2];
            node.getLocationInWindow(loc);
            int relY = loc[1] - decorY;
            if (relY > 0 && (decorHeight <= 0 || relY < decorHeight)) {
                if (relY < bestTop[0]) {
                    bestTop[0] = relY;
                }
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                findSoftKeyboardTop(vg.getChildAt(i), decorY, decorHeight, bestTop);
            }
        }
    }

    private static ViewGroup findDecor(Context context) {
        InputMethodService ime = unwrapIme(context);
        if (ime == null) {
            return null;
        }
        try {
            Dialog dialog = ime.getWindow();
            Window window = dialog == null ? null : dialog.getWindow();
            View decor = window == null ? null : window.getDecorView();
            return decor instanceof FrameLayout ? (ViewGroup) decor : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static InputMethodService unwrapIme(Context context) {
        Context cursor = context;
        while (cursor != null) {
            if (cursor instanceof InputMethodService) {
                return (InputMethodService) cursor;
            }
            cursor = cursor instanceof ContextWrapper ? ((ContextWrapper) cursor).getBaseContext() : null;
        }
        return null;
    }

    static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    /** Bounds-only drawable whose identity keys Rambler Enhancements' waveform session. */
    static final class WaveHostDrawable extends Drawable {
        @Override
        public void draw(Canvas canvas) {
            // Content drawn by RamblerWaveformRuntime.maybeDraw or PillView fallback.
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static final class PillView extends View {
        private static final int BARS = 24;
        private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint errorBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint errorBadge = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint errorText = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeGlyph = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float[] history = new float[BARS];
        private final WaveHostDrawable waveHost = new WaveHostDrawable();
        private final float density;
        private Mode mode = Mode.HIDDEN;
        private String label = "";
        private String preview = "";
        private int level;
        private int historyPos;

        PillView(Context c) {
            super(c);
            density = c.getResources().getDisplayMetrics().density;
            boolean dark = (c.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            bg.setColor(dark ? 0xE6202124 : 0xF2FFFFFF);
            errorBg.setColor(0xF5B3261E);
            errorBadge.setColor(0xFFFFFFFF);
            fg.setColor(0xFF1A73E8);
            text.setColor(dark ? 0xFFE8EAED : 0xFF202124);
            text.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 13, c.getResources().getDisplayMetrics()));
            errorText.setColor(0xFFFFFFFF);
            errorText.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 12.5f, c.getResources().getDisplayMetrics()));
            badgeGlyph.setColor(0xFFB3261E);
            badgeGlyph.setTextAlign(Paint.Align.CENTER);
            badgeGlyph.setFakeBoldText(true);
            badgeGlyph.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 12, c.getResources().getDisplayMetrics()));
            setElevation(dp(c, 6));
            setClickable(false);
            setFocusable(false);
        }

        void setMode(Mode m, String l) {
            mode = m;
            label = l == null ? "" : l;
            if (m != Mode.LISTENING && m != Mode.PROCESSING) {
                preview = "";
            }
            postInvalidateOnAnimation();
        }

        void setLevel(int l) {
            level = Math.max(0, Math.min(100, l));
            history[historyPos] = level / 100f;
            historyPos = (historyPos + 1) % BARS;
            if (RamblerEnhancementsBridge.hasWaveform()) {
                RamblerEnhancementsBridge.onSpeechLevel(level, waveHost, this);
            }
            postInvalidateOnAnimation();
        }

        void setPreview(String p) {
            preview = p == null ? "" : p;
            postInvalidateOnAnimation();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (mode == Mode.HIDDEN) {
                return;
            }
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            if (mode == Mode.ERROR) {
                drawErrorBanner(canvas, w, h);
                return;
            }
            float r = h / 2f;
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, r, r, bg);

            float pad = r * 0.6f;
            if (mode == Mode.MESSAGE) {
                drawWrappedText(canvas, label, text, pad, w - pad * 2, h, 2);
                return;
            }
            float waveLeft = w * 0.58f;
            float waveRight = w - pad;
            String shown = !TextUtils.isEmpty(preview) ? preview : label;
            float textWidth = Math.max(0, waveLeft - pad * 2);
            CharSequence ellipsized = TextUtils.ellipsize(shown, text,
                    textWidth, TextUtils.TruncateAt.START);
            float baseline = h / 2f - (text.descent() + text.ascent()) / 2f;
            canvas.drawText(ellipsized.toString(), pad, baseline, text);

            long now = SystemClock.uptimeMillis();
            if (mode == Mode.LISTENING) {
                drawBars(canvas, waveLeft, waveRight, h);
                postInvalidateOnAnimation();
            } else if (mode == Mode.PROCESSING || mode == Mode.CONNECTING) {
                drawPulse(canvas, waveLeft, waveRight, h, now);
                postInvalidateOnAnimation();
            }
        }

        private void drawErrorBanner(Canvas canvas, float w, float h) {
            float corner = 14f * density;
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, corner, corner, errorBg);

            float pad = 12f * density;
            float badgeRadius = 9f * density;
            float badgeCx = pad + badgeRadius;
            float badgeCy = h / 2f;
            canvas.drawCircle(badgeCx, badgeCy, badgeRadius, errorBadge);
            float glyphY = badgeCy - (badgeGlyph.descent() + badgeGlyph.ascent()) / 2f;
            canvas.drawText("!", badgeCx, glyphY, badgeGlyph);

            float textLeft = badgeCx + badgeRadius + 10f * density;
            float textWidth = Math.max(0, w - textLeft - pad);
            drawWrappedText(canvas, label, errorText, textLeft, textWidth, h, 2);
        }

        private static void drawWrappedText(Canvas canvas, String content, TextPaint paint,
                float left, float maxWidth, float height, int maxLines) {
            int widthPx = Math.max(1, Math.round(maxWidth));
            String safe = content == null ? "" : content;
            StaticLayout layout = StaticLayout.Builder.obtain(safe, 0, safe.length(), paint, widthPx)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setMaxLines(maxLines)
                    .setEllipsize(TextUtils.TruncateAt.END)
                    .setIncludePad(false)
                    .build();
            float top = Math.max(0f, (height - layout.getHeight()) / 2f);
            canvas.save();
            canvas.translate(left, top);
            layout.draw(canvas);
            canvas.restore();
        }

        private void drawBars(Canvas canvas, float left, float right, float h) {
            float slot = (right - left) / BARS;
            float barW = slot * 0.55f;
            float mid = h / 2f;
            for (int i = 0; i < BARS; i++) {
                float v = history[(historyPos + i) % BARS];
                float bh = Math.max(h * 0.08f, v * h * 0.7f);
                float x = left + i * slot + (slot - barW) / 2f;
                rect.set(x, mid - bh / 2f, x + barW, mid + bh / 2f);
                canvas.drawRoundRect(rect, barW / 2f, barW / 2f, fg);
            }
        }

        private void drawPulse(Canvas canvas, float left, float right, float h, long now) {
            float mid = h / 2f;
            int dots = 5;
            float slot = (right - left) / dots;
            for (int i = 0; i < dots; i++) {
                double phase = (now / 180.0) - i * 0.7;
                float s = (float) (0.35 + 0.65 * (0.5 + 0.5 * Math.sin(phase)));
                float radius = h * 0.12f * s;
                canvas.drawCircle(left + slot * (i + 0.5f), mid, radius, fg);
            }
        }
    }
}
