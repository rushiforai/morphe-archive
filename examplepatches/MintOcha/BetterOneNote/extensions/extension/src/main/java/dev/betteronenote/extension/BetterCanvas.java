package dev.betteronenote.extension;

import android.graphics.pdf.PdfRenderer;
import android.view.MotionEvent;
import java.lang.reflect.Field;
import java.util.ArrayDeque;

@SuppressWarnings("unused")
public final class BetterCanvas {
    private static final double TARGET_PDF_SCALE = 2.5d;
    private static final double MAX_PDF_DIM = 3600.0d;
    private static final double MAX_PDF_PIXELS = 7_000_000.0d;

    private static final ThreadLocal<ArrayDeque<Boolean>> STYLUS_PAN_STACK = new ThreadLocal<>();

    private BetterCanvas() {}

    // Hooked at start of ONMPdfToBitmapRenderer.renderPdfPageAsBitmap(int pageIndex, float scale)
    public static float adjustPdfScale(Object renderer, int pageIndex, float scale) {
        if (!BetterSettings.sharperPrintouts() || !Float.isFinite(scale) || scale <= 0f) {
            return scale;
        }
        try {
            Field f = renderer.getClass().getDeclaredField("rendererPage");
            f.setAccessible(true);
            Object pageObj = f.get(renderer);
            if (pageObj instanceof PdfRenderer.Page) {
                PdfRenderer.Page page = (PdfRenderer.Page) pageObj;
                int w = page.getWidth();
                int h = page.getHeight();
                if (w > 0 && h > 0) {
                    double dimCap = MAX_PDF_DIM / Math.max(w, h);
                    double pixCap = Math.sqrt(MAX_PDF_PIXELS / ((double) w * h));
                    double target = Math.min(TARGET_PDF_SCALE, (double) scale * 2.0d);
                    double clamped = Math.min(target, Math.min(dimCap, pixCap));
                    return Math.max(scale, (float) clamped);
                }
            }
        } catch (Throwable ignored) {}
        return scale;
    }

    // Hooked at start of ONMAirspacePageHostWindow.onInterceptTouchEvent(MotionEvent)
    public static void beforeInterceptTouch(MotionEvent event) {
        if (event == null) return;
        int toolType = event.getToolType(event.getActionIndex());
        boolean isStylus = toolType == MotionEvent.TOOL_TYPE_STYLUS || toolType == MotionEvent.TOOL_TYPE_ERASER;
        boolean forcePan = BetterSettings.stylusOnly() && !isStylus;
        if (event.getActionMasked() == MotionEvent.ACTION_UP && BetterRibbon.isDrawModeActive() && !forcePan) {
            BetterPageBridge.onLocalEdit();
        }
        ArrayDeque<Boolean> stack = STYLUS_PAN_STACK.get();
        if (stack == null) {
            stack = new ArrayDeque<>();
            STYLUS_PAN_STACK.set(stack);
        }
        stack.push(forcePan);
    }

    // Hooked before every return of ONMAirspacePageHostWindow.onInterceptTouchEvent(MotionEvent)
    public static void afterInterceptTouch() {
        ArrayDeque<Boolean> stack = STYLUS_PAN_STACK.get();
        if (stack == null || stack.isEmpty()) return;
        stack.pop();
        if (stack.isEmpty()) {
            STYLUS_PAN_STACK.remove();
        }
    }

    // Hooked in activeDigitizerFingerprint: returns true when stylus-only forces finger pan
    public static boolean forceStylusOnlyPan() {
        ArrayDeque<Boolean> stack = STYLUS_PAN_STACK.get();
        return stack != null && Boolean.TRUE.equals(stack.peek());
    }
}
