package app.spotifybyd.extension.layout;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

/**
 * "Player location" (Spotify): moves the panel on Spotify's large-screen layout to the other side. In 9.2
 * (large_main.xml) the player and its side panel are on the right, and this is in place with the patch's "Location"
 * option on Left (the default); in 8.9 (adaptive_main.xml) Spotify's side panel is on the left, and this is in place
 * with the option on Right.
 * Ported from BYD Multi Patcher's LhsLayoutHook (MIT, see NOTICE).
 * <p>
 * The patch replaces a FrameLayout of that layout (9.2: display_cutout_placeholder_start) with this class. Once attached,
 * before every frame, it mirrors its parent (Spotify's main layout) left to right and mirrors each child of the main
 * layout back around its own centre: every panel moves to the other side while its content still reads left to right.
 * Spotify's own layout and animations stay as they are.
 */
public final class PlayerLocation extends FrameLayout implements ViewTreeObserver.OnPreDrawListener {
    private ViewGroup mainLayout;

    public PlayerLocation(Context context) {
        super(context);
    }

    public PlayerLocation(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public PlayerLocation(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public PlayerLocation(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewParent parent = getParent();
        if (!(parent instanceof ViewGroup)) return;
        mainLayout = (ViewGroup) parent;
        getViewTreeObserver().addOnPreDrawListener(this);
        apply(mainLayout, true);
    }

    @Override
    protected void onDetachedFromWindow() {
        ViewTreeObserver observer = getViewTreeObserver();
        if (observer.isAlive()) observer.removeOnPreDrawListener(this);
        mainLayout = null;
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onPreDraw() {
        ViewGroup root = mainLayout;
        if (root != null) apply(root, true);
        return true;
    }

    /** Mirrored, or Spotify's own layout. */
    private static void apply(ViewGroup root, boolean mirrored) {
        int width = root.getWidth();
        if (width <= 0) return;
        float scale = mirrored ? -1f : 1f;
        root.setPivotX(width * 0.5f);
        if (root.getScaleX() != scale) root.setScaleX(scale);
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            child.setPivotX(child.getWidth() * 0.5f);
            if (child.getScaleX() != scale) child.setScaleX(scale);
        }
    }
}
