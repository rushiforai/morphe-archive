package app.voidhack.extension.applemusic.glass;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import app.voidhack.extension.applemusic.settings.PatchSettings;
import app.voidhack.extension.applemusic.shared.CompactBottomBarRow;

public final class CompactBottomBar implements CompactBottomBarRow {
    private final ViewGroup root;
    private final View navigation;
    private final View coordinator;
    private final View sheet;
    private final View navBlur;
    private View nativeBlurTarget;
    private View miniBlur;
    private final ImageButton leftButton;
    private final ImageButton searchButton;
    private View buttonTarget;
    private final Rect miniBounds = new Rect();
    private final Rect blurBounds = new Rect();
    private final Rect parentBounds = new Rect();
    private final int size;
    private final int gap;
    private View mini;
    private TextView tabLabel;
    private ColorStateList tabColors;
    private View previous;
    private View next;
    private View play;
    private int previousVisibility;
    private int nextVisibility;
    private int playMargin;
    private CompactBarLayout frame;
    private GlassPlayerTransition nativeTransition;
    private boolean transitionPending;
    private float previousAlpha;
    private float nextAlpha;
    private float navAlpha;
    private float blurAlpha;
    private boolean liveNavigation;
    private boolean restoreOverlappingRendering;
    private boolean fadeBlur;
    private float playerOffset;
    private float appliedOffset;
    private float slide;

    public CompactBottomBar(ViewGroup root, View navigation, View coordinator, Runnable left, Runnable search) {
        this.root = root;
        this.navigation = navigation;
        this.coordinator = coordinator;
        sheet = LiquidGlass.find(coordinator, "player_sheet_container");
        navBlur = LiquidGlass.find(root, "bottom_nav_blur");
        size = dp(48);
        gap = dp(14);
        leftButton = createButton(left);
        searchButton = createButton(search);
    }

    private int dp(int value) {
        return Math.round(value * root.getResources().getDisplayMetrics().density);
    }

    private ImageButton createButton(Runnable action) {
        ImageButton button = new ImageButton(root.getContext(), null, 0);
        button.setVisibility(View.INVISIBLE);
        button.setScaleType(ImageView.ScaleType.FIT_CENTER);
        button.setOnClickListener(view -> action.run());
        root.addView(button, size, size);
        return button;
    }

    private boolean configure(ImageButton button, View item, ColorStateList tint) {
        if (!(LiquidGlass.find(item, "navigation_bar_item_icon_view") instanceof ImageView icon)
                || icon.getDrawable() == null || icon.getDrawable().getConstantState() == null) return false;
        Drawable image = icon.getDrawable().getConstantState().newDrawable(root.getResources()).mutate();
        button.setImageDrawable(image);
        button.setSelected(item.isSelected());
        button.setImageState(item.isSelected() ? new int[]{android.R.attr.state_checked} : new int[0], true);
        ColorStateList iconTint = tint != null ? tint : icon.getImageTintList();
        button.setContentDescription(item.isSelected() ? PatchSettings.label(root.getContext(), "expand_bottom_bar")
                : item.getContentDescription());
        button.setStateDescription(item.isSelected() ? item.getContentDescription() : null);
        if (navigation.getBackground() instanceof GlassDrawable material) {
            GlassDrawable circle;
            if (button.getBackground() instanceof GlassDrawable cached) {
                circle = cached;
            } else {
                circle = new GlassDrawable(button,
                        buttonTarget == null ? null : LiquidGlass.backdrop(buttonTarget, button));
                if (circle.backdrop != null) {
                    // An alpha layer bounded by the button would clip the glass shadow.
                    button.forceHasOverlappingRendering(false);
                    button.setClipToOutline(false);
                    button.setElevation(0f);
                    button.setOutlineProvider(null);
                }
                button.setBackground(circle);
            }
            circle.dark = material.dark;
            circle.setAlpha(255);
        } else {
            int drawable = root.getResources().getIdentifier("bg_apple_material", "drawable", root.getContext().getPackageName());
            if (drawable != 0 && !(button.getBackground() instanceof NativeButtonMaterial)) {
                button.setBackground(new NativeButtonMaterial(button, root.getContext().getDrawable(drawable)));
            }
            button.setElevation(navigation.getElevation());
        }
        updateButtonColor(button, iconTint);
        int padding = dp(9);
        button.setPadding(padding, padding, padding, padding);
        return true;
    }

    private final class NativeButtonMaterial extends DrawableWrapper {
        private final ImageButton button;
        private final Path circle = new Path();
        private Drawable material;

        NativeButtonMaterial(ImageButton button, Drawable fallback) {
            super(fallback);
            this.button = button;
            float radius = size * 0.5f;
            circle.addCircle(radius, radius, radius, Path.Direction.CW);
        }

        void updateMaterial() {
            material = NativePlayerBlur.copyMaterial(navigation);
            if (material != null) material.setBounds(0, 0, size, size);
            invalidateSelf();
        }

        @Override public void draw(Canvas canvas) {
            // The original BlurView spans both shortcuts, even when its parent stops drawing it.
            // Draw its local content directly so the button owns the fade and the circular crop.
            if (!fadeBlur || material == null || navBlur == null || navBlur.getParent() != root
                    || !canvas.isHardwareAccelerated()) {
                super.draw(canvas);
                return;
            }
            float x = button.getX() - navBlur.getX();
            float y = button.getY() - navBlur.getY();
            if (x < 0 || y < 0 || x + size > navBlur.getWidth() || y + size > navBlur.getHeight()) {
                super.draw(canvas);
                return;
            }
            int save = canvas.save();
            canvas.clipPath(circle);
            canvas.translate(-x, -y);
            navBlur.draw(canvas);
            canvas.restoreToCount(save);
            material.draw(canvas);
        }
    }

    private ColorStateList iconTint() {
        try {
            return (ColorStateList) navigation.getClass().getMethod("getItemIconTintList").invoke(navigation);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    @Override public void updateColors() {
        // Apple Music retints the hidden tabs when a detail page changes the surface color.
        if (tabLabel == null || tabLabel.getTextColors() == tabColors) return;
        tabColors = tabLabel.getTextColors();
        boolean dark = Color.luminance(tabColors.getDefaultColor()) > 0.5f;
        ColorStateList tint = navigation.getBackground() instanceof GlassDrawable
                ? GlassController.tabColors(GlassController.resolveAccent(navigation, dark), dark)
                : iconTint();
        if (tint == null) tint = tabColors;
        updateButtonColor(leftButton, tint);
        if (frame.search) updateButtonColor(searchButton, tint);
    }

    private static void updateButtonColor(ImageButton button, ColorStateList tint) {
        if (button.getBackground() instanceof NativeButtonMaterial nativeButton) nativeButton.updateMaterial();
        if (tint == null) return;
        button.setImageTintList(tint);
        if (button.getBackground() == null) return;
        boolean dark = Color.luminance(tint.getDefaultColor()) > 0.5f;
        if (button.getBackground() instanceof GlassDrawable circle) {
            circle.dark = dark;
            circle.invalidateSelf();
        } else {
            String color = dark ? "apple_material_background_dark" : "apple_material_background_light";
            int id = button.getResources().getIdentifier(color, "color", button.getContext().getPackageName());
            if (id != 0) button.setBackgroundTintList(button.getContext().getColorStateList(id));
        }
    }

    @Override public boolean begin(View content, View left, View search) {
        if (content == null || left == null || !(content.getParent() instanceof View parent)) return false;
        ColorStateList tint = iconTint();
        LiquidGlass.Backdrop backdrop = content.getBackground() instanceof GlassDrawable material
                ? material.backdrop : null;
        // Keep each button's crop across minimize/restore cycles on the same live source.
        View target = backdrop == null ? null : LiquidGlass.find(root, "blur_target");
        if (buttonTarget != target) {
            release();
            buttonTarget = target;
        }
        if (!configure(leftButton, left, tint)) return false;
        boolean showSearch = search != null && configure(searchButton, search, tint);
        int spare = content.getWidth() - (size + gap) * (showSearch ? 2 : 1) - dp(112);
        if (spare < 0) return false;
        tabLabel = GlassController.visibleLabel(left);
        tabColors = tabLabel == null ? null : tabLabel.getTextColors();
        frame = new CompactBarLayout(content.getWidth(), size, gap, Math.min(dp(7), spare / 2), showSearch);
        mini = content;
        parent.getDrawingRect(parentBounds);
        root.offsetDescendantRectToMyCoords(parent, parentBounds);
        saveBounds(mini, miniBounds);
        miniBlur = backdrop == null ? LiquidGlass.find(root, "mini_player_blur") : null;
        if (miniBlur != null) saveBounds(miniBlur, blurBounds);
        previous = LiquidGlass.find(mini, "mini_player_back_btn");
        next = LiquidGlass.find(mini, "mini_player_next_btn");
        play = LiquidGlass.find(mini, "mini_player_play_btn");
        if (previous != null) {
            previousVisibility = previous.getVisibility();
            previousAlpha = previous.getAlpha();
        }
        if (next != null) {
            nextVisibility = next.getVisibility();
            nextAlpha = next.getAlpha();
        }
        if (play != null && play.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) {
            playMargin = margins.getMarginStart();
        }
        navAlpha = navigation.getAlpha();
        liveNavigation = navigation.getBackground() instanceof GlassDrawable nav && nav.backdrop != null;
        // A group alpha layer clips the glass shadow to the navigation view's bounds.
        restoreOverlappingRendering = liveNavigation && navigation.getHasOverlappingRendering();
        if (restoreOverlappingRendering) navigation.forceHasOverlappingRendering(false);
        fadeBlur = !liveNavigation && navBlur != null && navBlur.getVisibility() == View.VISIBLE;
        if (fadeBlur) blurAlpha = navBlur.getAlpha();
        // Older BlurViews update a bitmap instead of referencing the live target RenderNode.
        if (fadeBlur && Build.VERSION.SDK_INT < 31 && leftButton.getBackground() instanceof NativeButtonMaterial) {
            nativeBlurTarget = LiquidGlass.find(root, "blur_target");
        }
        playerOffset = appliedOffset = coordinator.getTranslationY();
        slide = 0f;
        return true;
    }

    @Override public boolean active() { return mini != null; }

    @Override public boolean hitButton(Rect hit, int touchX, int touchY) {
        return (leftButton.isShown() && leftButton.getGlobalVisibleRect(hit) && hit.contains(touchX, touchY))
                || (searchButton.isShown() && searchButton.getGlobalVisibleRect(hit) && hit.contains(touchX, touchY));
    }

    private static void saveBounds(View view, Rect bounds) {
        bounds.set(view.getLeft(), view.getTop(), view.getRight(), view.getBottom());
    }

    private static void place(View view, int left, int top, int width, int height) {
        if (!view.isLayoutRequested() && view.getLeft() == left && view.getTop() == top
                && view.getWidth() == width && view.getHeight() == height) return;
        if (view.isLayoutRequested() || view.getMeasuredWidth() != width || view.getMeasuredHeight() != height) {
            view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        }
        view.layout(left, top, left + width, top + height);
    }

    private void compactControls(float progress) {
        float alpha = Math.max(0f, 1f - progress / 0.3f);
        boolean compact = alpha == 0f;
        if (previous != null) {
            previous.setAlpha(previousAlpha * alpha);
            previous.setVisibility(compact ? View.GONE : previousVisibility);
        }
        if (next != null) {
            next.setAlpha(nextAlpha * alpha);
            next.setVisibility(compact ? View.GONE : nextVisibility);
        }
        if (previous != null && play != null && play.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins
                && margins.isMarginRelative() && margins.getMarginStart() != (compact ? 0 : playMargin)) {
            margins.setMarginStart(compact ? 0 : playMargin);
            play.setLayoutParams(margins);
        }
    }

    private void showButton(ImageButton button, int left, int top) {
        boolean moved = button.getX() != left || button.getY() != top || button.getScaleX() != frame.buttonScale;
        button.setX(left);
        button.setY(top);
        button.setScaleX(frame.buttonScale);
        button.setScaleY(frame.buttonScale);
        fadeButton(button);
        if (moved && button.isShown()) button.invalidate();
    }

    private void fadeButton(ImageButton button) {
        float alpha = frame.sideAlpha(slide);
        if (button.getBackground() instanceof GlassDrawable circle) {
            circle.setAlpha(255);
            if (circle.backdrop != null && alpha > 0f && alpha < 1f) button.invalidate();
        }
        button.setAlpha(alpha);
        button.setVisibility(alpha > 0f ? View.VISIBLE : View.INVISIBLE);
        button.setEnabled(slide == 0f);
    }

    @Override public void refreshGlass() {
        // The host slides the hidden navigation offscreen with Now Playing.
        // Keep its blur source under the stationary shortcuts until they fade.
        if (fadeBlur && navBlur.getVisibility() == View.INVISIBLE && leftButton.isShown()
                && leftButton.getBackground() instanceof NativeButtonMaterial) {
            navBlur.setTranslationY(0f);
        }
        if (nativeBlurTarget != null && nativeBlurTarget.isDirty() && leftButton.isShown()) {
            leftButton.invalidate();
            if (frame.search) searchButton.invalidate();
        }
        refreshGlass(leftButton);
        if (frame != null && frame.search) refreshGlass(searchButton);
    }

    private static void refreshGlass(ImageButton button) {
        if (button.isShown() && button.getAlpha() > 0f
                && button.getBackground() instanceof GlassDrawable circle && circle.backdrop != null) {
            circle.backdrop.refreshIfDirty();
        }
    }

    @Override public float slideProgress() { return slide; }

    @Override public void slide(float offset) {
        if (!Float.isFinite(offset)) return;
        slide = Math.max(0f, Math.min(1f, offset));
        transitionPending = true;
        if (mini == null) return;
        // The native sheet already moves vertically and morphs from the live mini bounds.
        // Interpolate just the extra distance from the compact row to the normal origin.
        movePlayer();
        fadeButton(leftButton);
        if (frame.search) fadeButton(searchButton);
    }

    @Override public void updateTransition(View content) {
        if (!transitionPending) {
            if (nativeTransition != null) nativeTransition.refreshNativeBlur();
            return;
        }
        transitionPending = false;
        // GlassMiniPlayer owns the same transition when its material is installed.
        if (content == null || content.getBackground() instanceof GlassDrawable) return;
        if (nativeTransition == null && slide > 0f && sheet instanceof ViewGroup group
                && LiquidGlass.find(sheet, "player_root") instanceof ViewGroup player
                && player.findViewById(content.getId()) == content) {
            nativeTransition = new GlassPlayerTransition(group, player, content, null);
        }
        if (nativeTransition != null) nativeTransition.update(slide, null);
    }

    private void movePlayer() {
        appliedOffset = playerOffset + frame.sheetShift(slide);
        coordinator.setTranslationY(appliedOffset);
        // During a slide the blur follows the sheet outline, not the resting row.
        if (slide == 0f && miniBlur != null && miniBlur.getVisibility() == View.VISIBLE) {
            place(miniBlur, parentBounds.left + miniBounds.left + frame.left,
                    parentBounds.top + miniBounds.top + Math.round(frame.sheetShift(slide)),
                    frame.miniWidth, miniBounds.height());
        }
    }

    @Override public void layout(float progress) {
        if (mini == null) return;
        int rowTop = navigation.getTop() + (navigation.getHeight() - size) / 2;
        frame.update(progress, rowTop - parentBounds.top - miniBounds.top);
        int left = miniBounds.left + frame.left;
        compactControls(progress);
        // Move the sheet's touch boundary too. The list must receive touches in the
        // space that the full-width mini-player used to occupy.
        movePlayer();
        place(mini, left, miniBounds.top, frame.miniWidth, miniBounds.height());
        if (slide > 0f) transitionPending = true;
        float navFade = slide > 0f ? 0f : frame.navigationFade;
        navigation.setAlpha(navAlpha * navFade);
        navigation.setVisibility(navFade == 0f ? View.INVISIBLE : View.VISIBLE);
        if (frame.needsNavigationRedraw(liveNavigation)) navigation.invalidate();
        if (fadeBlur) {
            navBlur.setAlpha(blurAlpha * navFade);
            navBlur.setVisibility(navFade == 0f ? View.INVISIBLE : View.VISIBLE);
        }
        showButton(leftButton, parentBounds.left + miniBounds.left + frame.edge, rowTop);
        if (frame.search) {
            showButton(searchButton, parentBounds.left + miniBounds.right - frame.edge - size, rowTop);
        }
    }

    @Override public void restore() {
        if (nativeTransition != null) {
            nativeTransition.release(null);
            nativeTransition = null;
        }
        transitionPending = false;
        if (mini == null) return;
        frame = null;
        // Apple Music independently moves the coordinator offscreen when the queue disappears.
        if (coordinator.getTranslationY() == appliedOffset) coordinator.setTranslationY(playerOffset);
        compactControls(0f);
        place(mini, miniBounds.left, miniBounds.top, miniBounds.width(), miniBounds.height());
        if (miniBlur != null) place(miniBlur, blurBounds.left, blurBounds.top, blurBounds.width(), blurBounds.height());
        navigation.setAlpha(navAlpha);
        if (restoreOverlappingRendering) {
            navigation.forceHasOverlappingRendering(true);
            navigation.invalidate();
        }
        if (navigation.getVisibility() == View.INVISIBLE) navigation.setVisibility(View.VISIBLE);
        if (fadeBlur) {
            if (leftButton.getBackground() instanceof NativeButtonMaterial) {
                navBlur.setTranslationY(navigation.getTranslationY());
            }
            navBlur.setAlpha(blurAlpha);
            if (navBlur.getVisibility() == View.INVISIBLE) navBlur.setVisibility(View.VISIBLE);
        }
        leftButton.setVisibility(View.INVISIBLE);
        searchButton.setVisibility(View.INVISIBLE);
        nativeBlurTarget = null;
        mini = miniBlur = previous = next = play = null;
        tabLabel = null;
        tabColors = null;
    }

    @Override public void release() {
        release(leftButton);
        release(searchButton);
        buttonTarget = null;
    }

    private static void release(ImageButton button) {
        if (button.getBackground() instanceof GlassDrawable circle && circle.backdrop != null) {
            circle.backdrop.release();
            button.forceHasOverlappingRendering(true);
        }
        button.setBackground(null);
        button.setImageDrawable(null);
    }
}
