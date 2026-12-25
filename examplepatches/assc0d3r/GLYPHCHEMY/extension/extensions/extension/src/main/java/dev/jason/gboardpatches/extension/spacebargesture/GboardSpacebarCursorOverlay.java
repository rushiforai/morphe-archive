package dev.jason.gboardpatches.extension.spacebargesture;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Purely visual Samsung One UI-style dimmed overlay shown while our existing 2D spacebar
 * CURSOR_MODE is active. Intercepts zero touch events and modifies zero layout bounds.
 *
 * Displays:
 *  - Translucent dark scrim strictly clipped to the keyboard panel bounds
 *  - Minimalist white One UI I-beam + pointing hand vector icon (no arrows)
 *  - Layout-aware localized "Cursor control" label (active keyboard layout language first,
 *    falling back to device system language)
 */
public final class GboardSpacebarCursorOverlay {
    private static final String OVERLAY_TAG = "gboard_patches_cursor_control_overlay";
    private static volatile WeakReference<CursorOverlayView> overlayRef = new WeakReference<>(null);

    private GboardSpacebarCursorOverlay() {
    }

    public static void show(View holder, InputMethodService service) {
        if (holder == null || service == null) {
            return;
        }
        try {
            Dialog dialog = service.getWindow();
            if (dialog == null || dialog.getWindow() == null) {
                return;
            }
            View decor = dialog.getWindow().getDecorView();
            if (!(decor instanceof FrameLayout decorFrame)) {
                return;
            }
            View area = resolveKeyboardBoundsView(decorFrame, holder);
            if (area == null || area.getWidth() <= 0 || area.getHeight() <= 0) {
                return;
            }
            int[] decorLoc = new int[2];
            int[] areaLoc = new int[2];
            decorFrame.getLocationOnScreen(decorLoc);
            area.getLocationOnScreen(areaLoc);

            int left = areaLoc[0] - decorLoc[0];
            int top = areaLoc[1] - decorLoc[1];
            int right = left + area.getWidth();
            int areaBottom = top + area.getHeight();
            int decorHeight = decorFrame.getHeight();
            int maxNavExtension = Math.round(
                    96f * decorFrame.getResources().getDisplayMetrics().density);
            int scrimBottom = (decorHeight > areaBottom
                    && (decorHeight - areaBottom) <= maxNavExtension)
                    ? decorHeight
                    : areaBottom;

            CursorOverlayView overlay = ensureOverlay(decorFrame, service);
            String label = resolveLayoutAwareLabel(service, holder);
            overlay.showAt(left, top, right, areaBottom, scrimBottom, label);
        } catch (Throwable ignored) {
        }
    }

    public static void hide() {
        try {
            CursorOverlayView overlay = overlayRef.get();
            if (overlay != null) {
                overlay.hideSmoothly();
            }
        } catch (Throwable ignored) {
        }
    }

    private static String resolveLayoutAwareLabel(InputMethodService service, View holder) {
        try {
            String tag = GboardSpacebarLanguageNavigator.resolveCurrentLanguageTag(service);
            if (tag != null && !tag.isEmpty()) {
                String localized = GboardSettingsText.getInLanguage(
                        R.string.gboard_patches_cursor_control_label, tag);
                if (localized != null && !localized.isEmpty()) {
                    return localized;
                }
            }
        } catch (Throwable ignored) {
        }
        return GboardSettingsText.get(service, R.string.gboard_patches_cursor_control_label);
    }

    private static View resolveKeyboardBoundsView(View decor, View fallback) {
        View baseArea = findKeyboardBaseArea(decor);
        if (baseArea != null && baseArea.isShown() && baseArea.getWidth() > 0 && baseArea.getHeight() > 0) {
            return baseArea;
        }
        return fallback;
    }

    private static View findKeyboardBaseArea(View view) {
        if (view == null) return null;
        Object tag = view.getTag();
        if (tag instanceof String s && s.contains("keyboard-base-area")) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = findKeyboardBaseArea(group.getChildAt(i));
                if (match != null) return match;
            }
        }
        return null;
    }

    private static CursorOverlayView ensureOverlay(FrameLayout decorFrame, Context context) {
        CursorOverlayView existing = overlayRef.get();
        if (existing != null && existing.getParent() == decorFrame) {
            existing.bringToFront();
            return existing;
        }
        for (int i = 0; i < decorFrame.getChildCount(); i++) {
            View child = decorFrame.getChildAt(i);
            if (child instanceof CursorOverlayView ov) {
                overlayRef = new WeakReference<>(ov);
                ov.bringToFront();
                return ov;
            }
        }
        CursorOverlayView created = new CursorOverlayView(context);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        decorFrame.addView(created, lp);
        created.bringToFront();
        overlayRef = new WeakReference<>(created);
        return created;
    }

    private static final class CursorOverlayView extends View {
        private final float density;
        private final Rect areaRect = new Rect();
        private final Rect scrimRect = new Rect();
        private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path handPath = new Path();
        private String label = "";

        CursorOverlayView(Context context) {
            super(context);
            this.density = context.getResources().getDisplayMetrics().density;
            setTag(OVERLAY_TAG);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            setVisibility(GONE);
            setAlpha(0f);

            scrimPaint.setStyle(Paint.Style.FILL);
            scrimPaint.setColor(0xC2000000);

            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeWidth(2.1f * density);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);
            iconPaint.setColor(0xF2FFFFFF);

            textPaint.setColor(0xF5FFFFFF);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            textPaint.setTextSize(16.5f * density);
        }

        void showAt(int left, int top, int right, int areaBottom, int scrimBottom, String text) {
            areaRect.set(left, top, right, areaBottom);
            scrimRect.set(left, top, right, scrimBottom);
            label = text == null ? "" : text;
            animate().cancel();
            setVisibility(VISIBLE);
            bringToFront();
            invalidate();
            animate()
                    .alpha(1f)
                    .setDuration(140L)
                    .withEndAction(null)
                    .start();
        }

        void hideSmoothly() {
            if (getVisibility() != VISIBLE) {
                return;
            }
            animate().cancel();
            animate()
                    .alpha(0f)
                    .setDuration(100L)
                    .withEndAction(() -> setVisibility(GONE))
                    .start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (areaRect.isEmpty() || scrimRect.isEmpty()) {
                return;
            }
            canvas.drawRect(scrimRect, scrimPaint);

            float cx = areaRect.exactCenterX();
            float cy = areaRect.exactCenterY() - 8f * density;
            float d = density;

            // Minimalist One UI I-beam cursor (left of hand)
            float ibeamX = cx - 10f * d;
            float ibeamTop = cy - 22f * d;
            float ibeamBot = cy - 4f * d;
            canvas.drawLine(ibeamX, ibeamTop, ibeamX, ibeamBot, iconPaint);
            canvas.drawLine(ibeamX - 3.5f * d, ibeamTop, ibeamX + 3.5f * d, ibeamTop, iconPaint);
            canvas.drawLine(ibeamX - 3.5f * d, ibeamBot, ibeamX + 3.5f * d, ibeamBot, iconPaint);

            // Minimalist One UI pointing hand silhouette touching the I-beam (matches Samsung screenshot)
            handPath.reset();
            float hx = cx - 3f * d;
            float hy = cy - 13f * d;
            // Index finger pointing toward I-beam
            handPath.moveTo(hx - 2.5f * d, hy - 3f * d);
            handPath.lineTo(hx + 3.5f * d, hy + 4.5f * d);
            // Middle finger bump
            handPath.lineTo(hx + 6.5f * d, hy + 2.5f * d);
            handPath.lineTo(hx + 9.5f * d, hy + 6.5f * d);
            // Ring finger bump
            handPath.lineTo(hx + 12f * d, hy + 5f * d);
            handPath.lineTo(hx + 15f * d, hy + 9.5f * d);
            // Outer palm curve down
            handPath.quadTo(hx + 17.5f * d, hy + 14.5f * d, hx + 12.5f * d, hy + 18.5f * d);
            // Thumb / inner palm return
            handPath.moveTo(hx - 2.5f * d, hy - 3f * d);
            handPath.quadTo(hx - 4.5f * d, hy - 0.5f * d, hx - 2f * d, hy + 2.5f * d);
            handPath.lineTo(hx + 2.5f * d, hy + 9.5f * d);
            handPath.lineTo(hx - 1.5f * d, hy + 9.5f * d);
            handPath.quadTo(hx - 4.5f * d, hy + 10.5f * d, hx - 2.5f * d, hy + 13.5f * d);
            handPath.lineTo(hx + 3f * d, hy + 19f * d);
            canvas.drawPath(handPath, iconPaint);

            // Centered localized label below icon
            if (!label.isEmpty()) {
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float textY = cy + 28f * d - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(label, cx, textY, textPaint);
            }
        }
    }
}
