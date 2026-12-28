package app.schweizerle.extension.beeper.settings;

import android.content.Context;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.schweizerle.extension.beeper.Landscape;

import static app.schweizerle.extension.beeper.settings.Options.Draft;

/** A horizontal strip of cards. The chosen one glides into the middle. */
final class Rail extends HorizontalScrollView {
    interface Source {
        /** The draft a card stands for, based on the current one. */
        Draft draft(int index);

        boolean isSelected(int index);

        void onPick(int index);
    }

    private static final long FIRST_PICTURE_MS = 60L, NEXT_PICTURE_MS = 24L;

    private final LinearLayout strip;
    private final List<Swatch> swatches = new ArrayList<>();
    private final Source source;
    private final StageArt art;
    private final Tool tool;
    private final int cardWidth, cardHeight;
    private final Runnable paint = this::paintNext;
    private int selected = -1;

    /** @param tool the part its pictures show, or null for whole looks */
    Rail(Context context, StageArt art, Tool tool, int widthDp, int heightDp, Source source) {
        super(context);
        this.art = art;
        this.tool = tool;
        this.source = source;
        cardWidth = Ui.dp(context, widthDp);
        cardHeight = Ui.dp(context, heightDp);
        strip = Ui.row(context);
        strip.setGravity(Gravity.TOP);
        strip.setPadding(Ui.dp(context, 16), 0, Ui.dp(context, 16), 0);
        setHorizontalScrollBarEnabled(false);
        setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);
        setClipToPadding(false);
        addView(strip);
        // The first layout shows the selection without a movement.
        addOnLayoutChangeListener(new OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (r <= l) return;
                removeOnLayoutChangeListener(this);
                scrollTo(target(), 0);
                postDelayed(paint, FIRST_PICTURE_MS);
            }
        });
    }

    /**
     * Draws one picture per frame, those in view first. Every scene brings a shader that has to be
     * compiled once, and all of them in one frame would be a visible hitch.
     */
    private void paintNext() {
        int left = getScrollX() - cardWidth, right = getScrollX() + getWidth();
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < swatches.size(); i++) {
                int x = strip.getChildAt(i).getLeft();
                if (pass == 0 && (x < left || x > right)) continue;
                if (swatches.get(i).paint()) {
                    postDelayed(paint, NEXT_PICTURE_MS);
                    return;
                }
            }
        }
    }

    View add(String label) {
        int index = swatches.size();
        Context context = getContext();
        LinearLayout card = Ui.column(context);
        Swatch swatch = new Swatch(context, art, tool, source.draft(index), cardHeight > cardWidth ? 18 : 12);
        card.addView(swatch, cardWidth, cardHeight);
        TextView caption = Ui.label(context, label, 12, Palette.MUTED);
        caption.setTypeface(Ui.MEDIUM);
        caption.setGravity(Gravity.CENTER);
        caption.setSingleLine();
        caption.setPadding(0, Ui.dp(context, 6), 0, 0);
        card.addView(caption, cardWidth, LinearLayout.LayoutParams.WRAP_CONTENT);
        card.setContentDescription(label);
        card.setFocusable(true);
        card.setOnClickListener(v -> {
            if (source.isSelected(index)) return;
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            source.onPick(index);
        });
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(cardWidth, LinearLayout.LayoutParams.WRAP_CONTENT);
        if (strip.getChildCount() > 0) size.leftMargin = Ui.dp(context, 10);
        strip.addView(card, size);
        swatches.add(swatch);
        return card;
    }

    /** Follows the draft: selection and, if wanted, the pictures. */
    void refresh(boolean pictures) {
        int before = selected;
        boolean changed = false;
        selected = -1;
        for (int i = 0; i < swatches.size(); i++) {
            boolean on = selected < 0 && source.isSelected(i);
            if (on) selected = i;
            View card = strip.getChildAt(i);
            card.setSelected(on);
            swatches.get(i).setSelected(on);
            ((TextView) ((LinearLayout) card).getChildAt(1)).setTextColor(on ? Palette.ACCENT : Palette.MUTED);
            if (pictures) changed |= swatches.get(i).show(source.draft(i));
        }
        if (changed) {
            removeCallbacks(paint);
            post(paint);
        }
        if (before != selected && before >= 0 && getWidth() > 0) {
            if (Landscape.motion(true)) smoothScrollTo(target(), 0);
            else scrollTo(target(), 0);
        }
    }

    private int target() {
        if (selected < 0) return getScrollX();
        View card = strip.getChildAt(selected);
        return (card.getLeft() + card.getRight() - getWidth()) / 2;
    }
}
