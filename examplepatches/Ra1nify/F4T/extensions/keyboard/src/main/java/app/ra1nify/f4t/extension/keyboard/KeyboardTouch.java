package app.ra1nify.f4t.extension.keyboard;

import android.view.MotionEvent;
import android.view.View;

/**
 * Single touch entry injected into the keyboard body view. Dispatches each key press to the
 * key effects and the key sound engine; both fail closed to untouched input handling.
 */
public final class KeyboardTouch {

    private KeyboardTouch() {
    }

    /** Entry point called from the patched keyboard body onTouchEvent. */
    public static void onKeyboardTouch(View view, MotionEvent event) {
        if (view == null || event == null) return;
        PerKeyBounds.Target target = null;
        int action = event.getActionMasked();
        if ((action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN)
                && view.getWidth() > 0 && view.getHeight() > 0
                && (KeyEffects.isEnabled() || KeyboardSounds.isEnabled())) {
            float y = event.getY(event.getActionIndex());
            if (y >= 0f && y <= view.getHeight()) {
                target = PerKeyBounds.targetFor(view, event.getX(event.getActionIndex()), y);
            }
        }
        KeyEffects.onKeyboardTouch(view, event, target);
        KeyboardSounds.onKeyboardTouch(view, event, target != null ? target.bounds : null);
    }

    /** Called from the patched per-key draw head. */
    public static void beginKeyDraw(android.graphics.Canvas canvas, Object entity, View view) {
        KeyEffects.beginKeyDraw(canvas, entity, view);
    }

    /** Called before every return of the patched per-key draw. */
    public static void endKeyDraw(android.graphics.Canvas canvas) {
        KeyEffects.endKeyDraw(canvas);
    }

    /**
     * True when this per-key draw is the buffer bake for a motion-active key: the host body
     * is skipped (mirroring the realOS around-hook) and the transformed face is painted by
     * the screen-space overlay redraw instead, so no at-rest ghost remains in the buffer.
     */
    public static boolean shouldSkipBake(Object entity) {
        return KeyEffects.shouldSkipBake(entity);
    }

    /** Called at the head of a patched native shadow pass. */
    public static java.util.List<Object> beginShadowPass(android.graphics.Canvas canvas,
                                                           java.util.List<Object> entities,
                                                           boolean enabled, boolean isOverlay) {
        return KeyEffects.beginShadowPass(canvas, entities, enabled, isOverlay);
    }

    /** Called before every return of a patched native shadow pass. */
    public static void endShadowPass(android.graphics.Canvas canvas, boolean enabled, int isOverlay,
                                       String className, String methodName) {
        KeyEffects.endShadowPass(canvas, enabled, isOverlay, className, methodName);
    }

    /** Called at the end of the patched body onDraw, clearing the motion frame snapshot. */
    public static void endDrawFrame() {
        KeyEffects.endDrawFrame();
    }
}
