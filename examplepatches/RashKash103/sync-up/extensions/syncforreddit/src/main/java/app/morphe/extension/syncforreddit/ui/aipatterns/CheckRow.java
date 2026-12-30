package app.morphe.extension.syncforreddit.ui.aipatterns;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Map;

import app.morphe.extension.syncforreddit.ui.Ids;
import app.morphe.extension.syncforreddit.ui.ScreenMap;

/**
 * The viewer panel's rows for AI checks: one for the check on the phone and one for an online
 * service where one is chosen. Each says where its check stands and offers the next step:
 * *Check if AI generated*, *Checking…*, *Likely AI Generated*, *Look harder*, and so on.
 *
 * <p>Each is made in the likeness of Sync's own *Extract text* row beside it (its padding, its
 * background, its icon's size and tint, and its words' size, face, and color), so that it reads
 * as one of the panel's rows in every style rather than as something laid over them.
 */
final class CheckRow {

    /** The row for the check on the phone. */
    static final int DEVICE = 0;
    /** The row for the online service. */
    static final int ONLINE = 1;

    /** The rows made for each picture view's page, by slot. */
    private static final Map<View, Row[]> rows = new ScreenMap<>();

    private static final class Row {
        final LinearLayout view;
        final TextView words;

        Row(LinearLayout view, TextView words) {
            this.view = view;
            this.words = words;
        }
    }

    private CheckRow() {}

    /**
     * Shows a row saying `words`, which runs `tapped` when tapped, or takes it away where
     * `words` is null. A row that is working (`busy`) is dimmed and cannot be tapped.
     */
    static void show(View picture, int slot, String words, Runnable tapped, boolean busy) {
        Row[] both = rows.get(picture);
        Row row = both == null ? null : both[slot];
        if (row == null || row.view.getParent() == null) {
            if (words == null) return;
            if (both == null) rows.put(picture, both = new Row[2]);
            row = make(picture, slot, both);
            if (row == null) return;
            both[slot] = row;
        }
        if (words == null) {
            row.view.setVisibility(View.GONE);
            return;
        }
        row.view.setVisibility(View.VISIBLE);
        row.words.setText(words);
        boolean active = tapped != null && !busy;
        row.view.setEnabled(active);
        row.view.setClickable(active);
        row.view.setOnClickListener(active ? v -> tapped.run() : null);
        row.view.setAlpha(busy ? 0.6f : 1f);
    }

    /** Takes both of a picture's rows away. */
    static void hide(View picture) {
        show(picture, DEVICE, null, null, false);
        show(picture, ONLINE, null, null, false);
    }

    /** A copy of the *Extract text* row, put in after it, or after the device row. */
    private static Row make(View picture, int slot, Row[] both) {
        Context context = picture.getContext();
        int extract = Ids.id("image_options_extract_text");
        if (extract == 0) return null;
        View template = null;
        for (View at = picture; at != null && template == null; ) {
            template = at.findViewById(extract);
            Object parent = at.getParent();
            at = parent instanceof View ? (View) parent : null;
        }
        if (!(template instanceof LinearLayout)
                || !(template.getParent() instanceof ViewGroup)) {
            return null;
        }
        LinearLayout like = (LinearLayout) template;
        ImageView likeIcon = null;
        TextView likeWords = null;
        for (int i = 0; i < like.getChildCount(); i++) {
            View child = like.getChildAt(i);
            if (child instanceof ImageView && likeIcon == null) likeIcon = (ImageView) child;
            if (child instanceof TextView && likeWords == null) likeWords = (TextView) child;
        }
        if (likeIcon == null || likeWords == null) return null;

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(like.getPaddingLeft(), like.getPaddingTop(), like.getPaddingRight(),
                like.getPaddingBottom());
        row.setMinimumHeight(like.getMinimumHeight());
        Drawable background = like.getBackground();
        if (background != null && background.getConstantState() != null) {
            row.setBackground(background.getConstantState().newDrawable().mutate());
        }

        ImageView icon = new ImageView(context);
        String drawing = slot == DEVICE ? "sync_up_ai_sparkle" : "sync_up_ai_cloud";
        int id = Ids.drawable(drawing);
        if (id == 0) {
            id = Ids.drawable("outline_info_24");
        }
        if (id != 0) icon.setImageResource(id);
        icon.setScaleType(likeIcon.getScaleType());
        icon.setPadding(likeIcon.getPaddingLeft(), likeIcon.getPaddingTop(),
                likeIcon.getPaddingRight(), likeIcon.getPaddingBottom());
        icon.setImageTintList(likeIcon.getImageTintList());
        if (likeIcon.getColorFilter() != null) icon.setColorFilter(likeIcon.getColorFilter());
        row.addView(icon, new LinearLayout.LayoutParams(
                (LinearLayout.LayoutParams) likeIcon.getLayoutParams()));

        TextView words = new TextView(context);
        words.setTextSize(TypedValue.COMPLEX_UNIT_PX, likeWords.getTextSize());
        words.setTypeface(likeWords.getTypeface());
        words.setTextColor(likeWords.getTextColors());
        words.setGravity(likeWords.getGravity());
        words.setPadding(likeWords.getPaddingLeft(), likeWords.getPaddingTop(),
                likeWords.getPaddingRight(), likeWords.getPaddingBottom());
        row.addView(words, new LinearLayout.LayoutParams(
                (LinearLayout.LayoutParams) likeWords.getLayoutParams()));

        ViewGroup panel = (ViewGroup) like.getParent();
        View after = like;
        Row device = both[DEVICE];
        if (slot == ONLINE && device != null && device.view.getParent() == panel) {
            after = device.view;
        }
        panel.addView(row, panel.indexOfChild(after) + 1,
                like.getLayoutParams() instanceof LinearLayout.LayoutParams
                        ? new LinearLayout.LayoutParams(
                        (LinearLayout.LayoutParams) like.getLayoutParams())
                        : new ViewGroup.LayoutParams(like.getLayoutParams()));
        return new Row(row, words);
    }
}
