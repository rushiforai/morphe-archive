package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Sync's List, Compact, and Smaller cards drawn the Expressive way, each where its own switch on
 * the style's page is on. The three share one row: a thumbnail, the title and description, and a
 * column holding the expand arrow and the kind of post.
 *
 * <ul>
 *   <li>List and Compact: each post a row of its own on the container color, rounded 16dp and
 *       inset from the sides, a little apart, as Material's list items in a feed are. List's
 *       thumbnail runs to the row's edge and is cut to its corners, the row's full height, where
 *       Sync's 72dp square hung in the corner of any taller row; Compact's is rounded.</li>
 *   <li>Smaller cards: the card rounded 20dp and flat, its thumbnail rounded.</li>
 * </ul>
 *
 * <p>Everything changed is noted per row and put back when the view or the style is off.
 */
final class Rows {
    private Rows() {}

    private static final String WRAPPER = "holder_list_wrapper";
    private static final String CARD = "holder_list_root";
    private static final String THUMBNAIL = "holder_list_preview_wrapper";
    private static final String MORE = "holder_list_more_wrapper";

    private static final int LIST = 0;
    private static final int COMPACT = 1;
    private static final int SMALLER = 2;
    private static final int MESSAGE = 3;

    private static final String MESSAGE_CARD = "holder_message_card";
    private static final String MESSAGES = "fragment_messages_recycler";

    private static final class Kept {
        int kind;
        View dressed;
        Drawable background;
        int[] margins;
        ViewOutlineProvider outline;
        boolean clip;
        float elevation;
        @Nullable View thumbnail;
        ViewOutlineProvider thumbnailOutline;
        boolean thumbnailClip;
        @Nullable GradientDrawable ground;
        int fill;
        /** The row's outer layout, which Sync paints in its card color, and the paint it had. */
        @Nullable View outer;
        @Nullable Drawable outerPaint;
        /** List's thumbnail, run the row's full height: its frame and picture's heights, and scale. */
        @Nullable View tall;
        @Nullable View tallPicture;
        int tallHeight;
        int tallPictureHeight;
        @Nullable android.widget.ImageView.ScaleType tallScale;
    }

    private static final Map<View, Kept> rows = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean nothingWorn() {
        return rows.isEmpty();
    }

    static void dress(View root, boolean on, boolean dark, float density) {
        java.util.List<View> found = new java.util.ArrayList<>(ExpressiveLook.all(root, WRAPPER));
        found.addAll(ExpressiveLook.all(root, MESSAGE_CARD));
        for (View wrapper : found) {
            Kept kept = rows.get(wrapper);
            int kind = wrapper.getId() == ExpressiveLook.id(MESSAGE_CARD)
                    ? (inMessages(wrapper) ? MESSAGE : -1) : kindOf(wrapper);
            boolean wanted = on && kind >= 0 && switchedOn(kind);
            if (!wanted || (kept != null && kept.kind != kind)) {
                if (kept != null) {
                    rows.remove(wrapper);
                    giveBack(kept);
                }
                if (!wanted) continue;
                kept = null;
            }
            try {
                if (kept == null) {
                    kept = dressFirst(wrapper, kind, density);
                    if (kept == null) continue;
                    rows.put(wrapper, kept);
                }
                keep(kept, dark, density);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not draw a row: " + ex);
            }
        }
    }

    private static boolean switchedOn(int kind) {
        switch (kind) {
            case MESSAGE: return ExpressiveConfig.inbox;
            case LIST: return ExpressiveConfig.viewList;
            case COMPACT: return ExpressiveConfig.viewCompact;
            default: return ExpressiveConfig.viewSmallerCards;
        }
    }

    /** Whether a message's card is in the inbox's list, rather than anywhere else it is used. */
    private static boolean inMessages(View card) {
        for (ViewParent up = card.getParent(); up instanceof View; up = up.getParent()) {
            if (((View) up).getId() == ExpressiveLook.id(MESSAGES)) return true;
        }
        return false;
    }

    /** Which view a row belongs to, or -1 where it is not a feed's row. */
    private static int kindOf(View wrapper) {
        View row = wrapper;
        ViewParent parent = wrapper.getParent();
        View card = null;
        while (parent instanceof View && !parent.getClass().getName().endsWith("RecyclerView")) {
            row = (View) parent;
            if (row.getId() == ExpressiveLook.id(CARD)) card = row;
            parent = parent.getParent();
        }
        if (!(parent instanceof View) || !parent.getClass().getName().contains("PostsRecyclerView")) {
            return -1;
        }
        if (card != null) return SMALLER;
        tb.a holder = app.morphe.extension.syncforreddit.ui.navigation.PillTarget.holderOf(row);
        if (holder == null) return -1;
        // List and Compact are drawn by the same holder, CompactHolder, from two layouts: List
        // puts the expand arrow and the kind of post side by side, Compact stacks them.
        View more = wrapper.findViewById(ExpressiveLook.id(MORE));
        return more instanceof android.widget.LinearLayout
                && ((android.widget.LinearLayout) more).getOrientation()
                        == android.widget.LinearLayout.VERTICAL ? COMPACT : LIST;
    }

    @Nullable
    private static Kept dressFirst(View wrapper, int kind, float density) {
        Kept kept = new Kept();
        kept.kind = kind;
        View dressed = wrapper;
        if (kind == SMALLER) {
            for (ViewParent up = wrapper.getParent(); up instanceof View; up = up.getParent()) {
                if (((View) up).getId() == ExpressiveLook.id(CARD)) {
                    dressed = (View) up;
                    break;
                }
            }
        }
        kept.dressed = dressed;
        kept.background = dressed.getBackground();
        kept.outline = dressed.getOutlineProvider();
        kept.clip = dressed.getClipToOutline();
        kept.elevation = dressed.getElevation();
        float corner = (kind == SMALLER ? 20 : 16) * density;
        dressed.setOutlineProvider(rounded(corner));
        dressed.setClipToOutline(true);
        if (kind != SMALLER && dressed.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams at =
                    (ViewGroup.MarginLayoutParams) dressed.getLayoutParams();
            kept.margins = new int[] {at.leftMargin, at.topMargin, at.rightMargin, at.bottomMargin};
            int side = Math.round(12 * density);
            int apart = Math.round(3 * density);
            at.setMargins(side, apart, side, apart);
            dressed.setLayoutParams(at);
        }
        View thumbnail = wrapper.findViewById(ExpressiveLook.id(THUMBNAIL));
        if (thumbnail != null && kind != LIST) {
            kept.thumbnail = thumbnail;
            kept.thumbnailOutline = thumbnail.getOutlineProvider();
            kept.thumbnailClip = thumbnail.getClipToOutline();
            thumbnail.setOutlineProvider(rounded(12 * density));
            thumbnail.setClipToOutline(true);
        }
        return kept;
    }

    /** Each frame: the row's ground, which Sync may paint again as it binds the row. */
    private static void keep(Kept kept, boolean dark, float density) {
        View dressed = kept.dressed;
        if (dressed.getElevation() != 0f) dressed.setElevation(0f);
        if (kept.kind == SMALLER) return;
        if (kept.kind == LIST) runTheHeight(kept, dressed);
        // The layout round a List or Compact row is painted in Sync's card color, as wide as the
        // list, and the rounded row sits inside it with a margin: so it showed as a band behind
        // every row. It is cleared, and cleared again where Sync paints it as it binds the row.
        if ((kept.kind == LIST || kept.kind == COMPACT)
                && dressed.getParent() instanceof View) {
            View outer = (View) dressed.getParent();
            if (!(outer.getParent() instanceof ViewGroup)
                    || !outer.getParent().getClass().getName().endsWith("RecyclerView")) {
                outer = null;
            }
            if (outer != null && outer.getBackground() != null) {
                kept.outer = outer;
                kept.outerPaint = outer.getBackground();
                outer.setBackground(null);
            }
        }
        int fill = Colors.container(dark);
        GradientDrawable ground = kept.ground;
        if (ground == null || dressed.getBackground() != ground) {
            ground = new GradientDrawable();
            ground.setCornerRadius(16 * density);
            ground.setColor(fill);
            kept.ground = ground;
            kept.fill = fill;
            dressed.setBackground(ground);
        }
        if (kept.fill != fill) {
            kept.fill = fill;
            ground.setColor(fill);
        }
    }

    /**
     * List's thumbnail as tall as its row. Sync's is a 72dp square at the top of a frame that
     * grows with the title, so a title of three lines left an empty block under the picture.
     * Asked again each frame, since Sync may size it again as it binds the row.
     */
    private static void runTheHeight(Kept kept, View row) {
        View frame = row.findViewById(ExpressiveLook.id(THUMBNAIL));
        if (frame == null) return;
        View picture = frame instanceof ViewGroup && ((ViewGroup) frame).getChildCount() > 0
                ? ((ViewGroup) frame).getChildAt(0) : null;
        if (kept.tall != frame) {
            kept.tall = frame;
            kept.tallHeight = frame.getLayoutParams().height;
            kept.tallPicture = picture;
            if (picture != null) {
                kept.tallPictureHeight = picture.getLayoutParams().height;
                if (picture instanceof android.widget.ImageView) {
                    kept.tallScale = ((android.widget.ImageView) picture).getScaleType();
                }
            }
        }
        tallen(frame);
        if (picture != null) {
            tallen(picture);
            if (picture instanceof android.widget.ImageView
                    && ((android.widget.ImageView) picture).getScaleType()
                            != android.widget.ImageView.ScaleType.CENTER_CROP) {
                ((android.widget.ImageView) picture).setScaleType(
                        android.widget.ImageView.ScaleType.CENTER_CROP);
            }
        }
    }

    private static void tallen(View view) {
        ViewGroup.LayoutParams at = view.getLayoutParams();
        if (at != null && at.height != ViewGroup.LayoutParams.MATCH_PARENT) {
            at.height = ViewGroup.LayoutParams.MATCH_PARENT;
            view.setLayoutParams(at);
        }
    }

    private static void giveBack(Kept kept) {
        try {
            if (kept.tall != null) {
                kept.tall.getLayoutParams().height = kept.tallHeight;
                kept.tall.requestLayout();
                if (kept.tallPicture != null) {
                    kept.tallPicture.getLayoutParams().height = kept.tallPictureHeight;
                    if (kept.tallScale != null && kept.tallPicture instanceof android.widget.ImageView) {
                        ((android.widget.ImageView) kept.tallPicture).setScaleType(kept.tallScale);
                    }
                    kept.tallPicture.requestLayout();
                }
            }
            View dressed = kept.dressed;
            dressed.setOutlineProvider(kept.outline);
            dressed.setClipToOutline(kept.clip);
            dressed.setElevation(kept.elevation);
            if (kept.kind != SMALLER) dressed.setBackground(kept.background);
            if (kept.outer != null && kept.outer.getBackground() == null) {
                kept.outer.setBackground(kept.outerPaint);
            }
            if (kept.margins != null
                    && dressed.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams at =
                        (ViewGroup.MarginLayoutParams) dressed.getLayoutParams();
                at.setMargins(kept.margins[0], kept.margins[1], kept.margins[2],
                        kept.margins[3]);
                dressed.setLayoutParams(at);
            }
            if (kept.thumbnail != null) {
                kept.thumbnail.setOutlineProvider(kept.thumbnailOutline);
                kept.thumbnail.setClipToOutline(kept.thumbnailClip);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not give a row back: " + ex);
        }
    }

    private static ViewOutlineProvider rounded(float corner) {
        return new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), corner);
            }
        };
    }
}
