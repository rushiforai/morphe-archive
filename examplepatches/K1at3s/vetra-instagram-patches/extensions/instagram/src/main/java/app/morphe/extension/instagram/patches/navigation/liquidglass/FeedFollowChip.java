package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * The follow buttons as iOS draws them: a filled grey chip in a feed post's header instead of
 * Instagram's outlined one, and on a reel a faint chip with a hairline border.
 */
final class FeedFollowChip {
    /** The chip on dark surfaces and over media, whose label is white. */
    static final int FILL_DARK = 0xFF262A31;
    /** The chip on a light surface, whose label is dark. */
    static final int FILL_LIGHT = 0xFFEFF1F5;
    private static final float CORNER_DP = 8f;
    private static final int REEL_FILL = 0x1AFFFFFF;
    private static final int REEL_BORDER = 0x59FFFFFF;

    private final int headerId, buttonId;
    private final float radius;
    private final int hairline;

    FeedFollowChip(int headerId, int buttonId, float density) {
        this.headerId = headerId;
        this.buttonId = buttonId;
        this.radius = CORNER_DP * density;
        this.hairline = Math.max(1, Math.round(density));
    }

    private static final class Chip extends GradientDrawable {
        int fill;
    }

    /** The label's color tells what it sits on. */
    static int fillFor(int labelColor) {
        float luminance = (0.299f * Color.red(labelColor) + 0.587f * Color.green(labelColor)
                + 0.114f * Color.blue(labelColor)) / 255f;
        return luminance > 0.5f ? FILL_DARK : FILL_LIGHT;
    }

    /** Restyles the buttons of the posts in the feed. Cheap once they are done. */
    void apply(View list) {
        if (headerId == 0 || buttonId == 0 || !(list instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) list;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            View header = child.getId() == headerId ? child : child.findViewById(headerId);
            if (header == null) continue;
            View button = header.findViewById(buttonId);
            if (button instanceof TextView) fill((TextView) button);
        }
    }

    private void fill(TextView button) {
        ColorStateList colors = button.getTextColors();
        if (colors == null) return;
        chip(button, fillFor(colors.getDefaultColor()), 0);
    }

    /** The follow buttons of the reels under {@code view}: they sit deep in each page's tree. */
    void applyReels(View view) {
        if (view.getId() == buttonId) {
            if (view instanceof TextView) chip((TextView) view, REEL_FILL, REEL_BORDER);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) applyReels(group.getChildAt(i));
        }
    }

    private void chip(TextView button, int fill, int border) {
        // Instagram sets its own background again when it binds the button to another post.
        if (button.getBackground() instanceof Chip && ((Chip) button.getBackground()).fill == fill) return;
        Chip chip = new Chip();
        chip.fill = fill;
        chip.setColor(fill);
        chip.setCornerRadius(radius);
        if (border != 0) chip.setStroke(hairline, border);
        int left = button.getPaddingLeft(), top = button.getPaddingTop();
        int right = button.getPaddingRight(), bottom = button.getPaddingBottom();
        button.setBackground(chip);
        button.setPadding(left, top, right, bottom);
    }
}
