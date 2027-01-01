package app.voidhack.extension.applemusic.glass;

import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;
import android.view.ViewOutlineProvider;

/** Keeps Apple Music's mini-player blur under the moving sheet until the player fill covers it. */
final class NativePlayerBlur extends ViewOutlineProvider {
    private final View blur;
    private final View mini;
    private final Rect resting = new Rect();
    private final int[] location = new int[2];
    private ViewOutlineProvider outline;
    private boolean clipped;
    private Drawable original;
    private int originalAlpha;
    private LayerDrawable material;
    private float radius;

    NativePlayerBlur(View blur, View mini) {
        this.blur = blur;
        this.mini = mini;
    }

    static LayerDrawable copyMaterial(View view) {
        if (!(view.getBackground() instanceof LayerDrawable layers) || layers.getConstantState() == null
                || !(layers.getConstantState().newDrawable(view.getResources()).mutate() instanceof LayerDrawable copy)) {
            return null;
        }
        // The host retints each layer on album and playlist pages. ConstantState
        // alone does not preserve the runtime opacity and artwork color filter.
        for (int i = 0; i < layers.getNumberOfLayers(); i++) {
            Drawable layer = layers.getDrawable(i);
            copy.getDrawable(i).setAlpha(layer.getAlpha());
            copy.getDrawable(i).setColorFilter(layer.getColorFilter());
        }
        return copy;
    }

    boolean begin() {
        if (!blur.isShown()) return false;
        if (material != null) return true;
        material = copyMaterial(mini);
        if (material == null) return false;
        original = mini.getBackground();
        originalAlpha = original.getAlpha();
        radius = -1f;
        original.setAlpha(0);
        resting.set(blur.getLeft(), blur.getTop(), blur.getRight(), blur.getBottom());
        outline = blur.getOutlineProvider();
        clipped = blur.getClipToOutline();
        blur.setOutlineProvider(this);
        blur.setClipToOutline(true);
        blur.getOverlay().add(material);
        return true;
    }

    @Override public void getOutline(View view, Outline result) {
        result.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
    }

    void position(View player, Rect clip, float cornerRadius) {
        if (material == null) return;
        // The blur is a sibling of the coordinator. Include its translation,
        // the sheet's drag and any dip of the returning mini-player.
        player.getLocationOnScreen(location);
        int left = location[0] + clip.left;
        int top = location[1] + clip.top;
        blur.getLocationOnScreen(location);
        left += blur.getLeft() - location[0];
        top += blur.getTop() - location[1];
        if (left != blur.getLeft() || top != blur.getTop()
                || clip.width() != blur.getWidth() || clip.height() != blur.getHeight()) {
            blur.layout(left, top, left + clip.width(), top + clip.height());
        }
        blur.setAlpha(1f);
        material.setBounds(0, 0, clip.width(), clip.height());
        if (radius != cornerRadius) {
            radius = cornerRadius;
            for (int i = 0; i < material.getNumberOfLayers(); i++) {
                if (material.getDrawable(i) instanceof GradientDrawable layer) layer.setCornerRadius(radius);
            }
            blur.invalidateOutline();
        }
    }

    void restore() {
        if (material == null) return;
        blur.getOverlay().remove(material);
        material = null;
        original.setAlpha(originalAlpha);
        original = null;
        blur.setOutlineProvider(outline);
        blur.setClipToOutline(clipped);
        blur.layout(resting.left, resting.top, resting.right, resting.bottom);
        // Apple Music fades these siblings together in its slide callback.
        if (mini.getParent() instanceof View panel) blur.setAlpha(panel.getAlpha());
    }
}
