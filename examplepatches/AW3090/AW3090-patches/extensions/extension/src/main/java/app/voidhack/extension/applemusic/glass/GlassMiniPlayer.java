package app.voidhack.extension.applemusic.glass;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.TextView;

import java.util.function.Function;
import java.util.function.IntConsumer;

final class GlassMiniPlayer implements View.OnAttachStateChangeListener,
        ViewTreeObserver.OnPreDrawListener {
    // This resource ID exists in the host APK and is stable for the life of the process.
    private static int playerSheetId = View.NO_ID;
    private static final String[] CONTROL_NAMES = {
            "button_shuffle",
            "mini_player_back_btn",
            "mini_player_play_btn",
            "mini_player_next_btn",
            "button_repeat",
            "overflow_button",
            "lyrics_button",
            "queue_button",
    };

    private final View root;
    private final View target;
    private final Function<View, LiquidGlass.Backdrop> backdrop;
    private final IntConsumer onSwipe;
    private final GlassBlurSuppression blur;
    private final ViewGroup sheet;
    private final int contentId;
    private final GlassPlayerControlsTouch controlsTouch;
    private final int[] location = new int[2];
    private final View[] controls = new View[CONTROL_NAMES.length];
    private int screenX = Integer.MIN_VALUE;
    private int screenY = Integer.MIN_VALUE;
    private ViewTreeObserver observer;
    private View content;
    private Drawable originalMiniBackground;
    private TextView title;
    private GlassDrawable material;
    private GlassSurfaceMotion motion;
    private GlassMiniTouch touch;
    private GlassPlayerTransition transition;
    private ViewGroup transitionPlayer;
    private final View.OnLayoutChangeListener transitionLayout =
            (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> framePending = true;
    private float slideProgress = Float.NaN;
    private boolean framePending;
    private View decor;

    GlassMiniPlayer(View root, View target) {
        this(root, target, content -> LiquidGlass.backdrop(target, content), null);
    }

    GlassMiniPlayer(View root, View target, Function<View, LiquidGlass.Backdrop> backdrop, IntConsumer onSwipe) {
        this.root = root;
        this.target = target;
        this.backdrop = backdrop;
        this.onSwipe = onSwipe;
        blur = new GlassBlurSuppression(LiquidGlass.find(root, "mini_player_blur"));
        View sheetView = LiquidGlass.find(root, "player_sheet_container");
        sheet = sheetView instanceof ViewGroup ? (ViewGroup) sheetView : null;
        controlsTouch = sheet == null ? null : new GlassPlayerControlsTouch(sheet);
        contentId = root.getResources().getIdentifier("mini_player_content", "id", root.getContext().getPackageName());
    }

    void attach() {
        if (observer != null) return;
        observer = root.getViewTreeObserver();
        observer.addOnPreDrawListener(this);
        if (sheet != null) {
            playerSheetId = sheet.getId();
            sheet.setTag(playerSheetId, this);
            decor = sheet.getRootView();
            decor.setTag(playerSheetId, this);
        }
        onPreDraw();
    }

    void onPlayerSlide(float progress) {
        if (!(progress >= 0f) || slideProgress == progress) return;
        slideProgress = Math.min(1f, progress);
        framePending = true;
        if (transition != null && !root.isLayoutRequested() && !sheet.isLayoutRequested()
                && !content.isLayoutRequested()) {
            updateTransition();
        } else if (GlassPlayerMorph.isIntermediate(slideProgress) || (transition != null && transition.isRunning())) {
            // A sheet offset can move cached display lists without redrawing
            // them. Schedule a draw even if the host changed only its position.
            sheet.invalidate();
        }
    }

    boolean ownsControlTouch() { return controlsTouch != null && controlsTouch.ownsStream(); }

    static boolean onControlTouch(Window window, MotionEvent event) {
        View decor = window.peekDecorView();
        return decor != null && playerSheetId != View.NO_ID
                && decor.getTag(playerSheetId) instanceof GlassMiniPlayer mini
                && mini.controlsTouch.onTouch(window, event);
    }

    @Override public void onViewAttachedToWindow(View view) { attach(); }

    @Override public void onViewDetachedFromWindow(View view) {
        if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
        observer = null;
        if (sheet != null) {
            if (sheet.getTag(playerSheetId) == this) sheet.setTag(playerSheetId, null);
            if (decor != null && decor.getTag(playerSheetId) == this) decor.setTag(playerSheetId, null);
            decor = null;
            controlsTouch.reset();
        }
        slideProgress = Float.NaN;
        release();
    }

    @Override public boolean onPreDraw() {
        View current = content;
        if (contentId != 0 && (current == null || !current.isAttachedToWindow())) {
            current = (sheet == null ? root : sheet).findViewById(contentId);
        }
        if (current != content) {
            release();
            content = current;
            if (content != null) {
                for (ViewParent parent = content.getParent(); parent instanceof ViewGroup group; parent = parent.getParent()) {
                    group.setClipChildren(false);
                    group.setClipToPadding(false);
                    if (parent == root) break;
                }
                material = new GlassDrawable(content, backdrop.apply(content));
                if (material.backdrop != null) {
                    content.setClipToOutline(false);
                    content.setElevation(0f);
                }
                originalMiniBackground = content.getBackground();
                content.setBackground(material);
                motion = new GlassSurfaceMotion(content, material);
                touch = new GlassMiniTouch(content, motion, onSwipe);
                content.setOnTouchListener(touch);
                for (int i = 0; i < CONTROL_NAMES.length; i++) {
                    View control = LiquidGlass.find(content, CONTROL_NAMES[i]);
                    controls[i] = control;
                    if (control != null) control.setOnTouchListener(touch);
                }
                View label = LiquidGlass.find(content, "mini_player_title");
                title = label instanceof TextView ? (TextView) label : null;
                View player = sheet == null ? null : LiquidGlass.find(sheet, "player_root");
                if (player instanceof ViewGroup group && player.findViewById(contentId) == content) {
                    transitionPlayer = group;
                    transition = new GlassPlayerTransition(sheet, group, content, target);
                    player.addOnLayoutChangeListener(transitionLayout);
                    content.addOnLayoutChangeListener(transitionLayout);
                    framePending = true;
                }
            }
        }
        if (material != null) {
            content.getLocationOnScreen(location);
            if (screenX != location[0] || screenY != location[1]) {
                screenX = location[0];
                screenY = location[1];
                material.invalidateSelf();
            }
            if (title != null) {
                boolean dark = Color.luminance(title.getCurrentTextColor()) > 0.5f;
                if (material.dark != dark) {
                    material.dark = dark;
                    material.invalidateSelf();
                    framePending = true;
                }
            }
            boolean liveGlass = material.backdrop != null && content.getBackground() == material;
            blur.setActive(liveGlass);
            if (liveGlass) material.backdrop.refreshIfDirty();
            if (transition != null && framePending) updateTransition();
            if (transition == null || !transition.isRunning()) {
                boolean hovering = content.isShown() && content.isHovered();
                if (content.isShown() && !hovering) {
                    for (View control : controls) {
                        if (control != null && control.isHovered()) {
                            hovering = true;
                            break;
                        }
                    }
                }
                motion.hover(hovering);
                if (!content.isShown()) touch.cancel();
            }
        }
        return true;
    }

    private void updateTransition() {
        float progress = slideProgress;
        if (Float.isNaN(progress)) {
            if (!sheet.isLaidOut() || !(sheet.getLayoutParams() instanceof GlassPlayerSheet playerSheet)) return;
            int expanded = playerSheet.glassPlayerTop(sheet, GlassPlayerSheet.EXPANDED);
            int collapsed = playerSheet.glassPlayerTop(sheet, GlassPlayerSheet.COLLAPSED);
            progress = GlassPlayerMorph.progressAt(sheet.getTop(), expanded, collapsed);
        }
        framePending = false;
        boolean running = transition.isRunning();
        if (!running && transition.canAnimate(progress)) {
            touch.cancel();
            motion.stop();
        }
        transition.update(progress, material);
        if (running || transition.isRunning()) transition.invalidate();
    }

    private void release() {
        blur.setActive(false);
        if (transition != null) {
            transitionPlayer.removeOnLayoutChangeListener(transitionLayout);
            content.removeOnLayoutChangeListener(transitionLayout);
            transition.release(material);
        }
        if (touch != null) touch.cancel();
        if (motion != null) motion.stop();
        if (material != null && material.backdrop != null) material.backdrop.release();
        if (content != null && content.getBackground() == material) content.setBackground(originalMiniBackground);
        for (int i = 0; i < controls.length; i++) {
            if (controls[i] != null) controls[i].setOnTouchListener(null);
            controls[i] = null;
        }
        content = null;
        originalMiniBackground = null;
        title = null;
        material = null;
        motion = null;
        touch = null;
        transition = null;
        transitionPlayer = null;
        framePending = false;
        screenX = screenY = Integer.MIN_VALUE;
    }
}
