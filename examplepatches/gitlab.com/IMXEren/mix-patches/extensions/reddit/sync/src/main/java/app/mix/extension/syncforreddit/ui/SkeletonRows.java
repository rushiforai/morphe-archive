/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.ui;

import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

import app.mix.extension.syncforreddit.settings.SyncPreferences;
import app.mix.extension.syncforreddit.ui.SkeletonShape.Type;

/** The outlines of each kind of row, following the sizes of Sync's own rows. Lengths are in dp. */
final class SkeletonRows {
    enum Kind {
        POSTS("recyclerView", null),
        MESSAGES("fragment_messages_recycler", null),
        /** Listed below the post, and above an empty footer. */
        COMMENTS("fragment_comments_recycler_view", "comment_row_base");

        private static final String POST_ID = "description_wrapper";

        private final String listId;
        private final String rowId;

        Kind(String listId, String rowId) {
            this.listId = listId;
            this.rowId = rowId;
        }

        static Kind of(View refresh) {
            for (Kind kind : values()) if (kind.list(refresh) != null) return kind;
            return null;
        }

        ViewGroup list(View refresh) {
            return refresh.findViewById(id(refresh, listId));
        }

        /** Whether the post above the comments is already there. */
        boolean hasPost(ViewGroup list) {
            return rowId != null && post(list) != null;
        }

        /** The rows shown that this kind outlines, from the top, with the post above the comments if [withPost]. */
        List<View> content(ViewGroup list, boolean withPost) {
            List<View> content = new ArrayList<>();
            for (int i = 0; i < list.getChildCount(); i++) {
                View row = list.getChildAt(i);
                if (rowId != null && row.findViewById(id(list, rowId)) == null
                        && !(withPost && row.findViewById(id(list, POST_ID)) != null)) continue;
                int at = content.size();
                while (at > 0 && content.get(at - 1).getTop() > row.getTop()) at--;
                content.add(at, row);
            }
            return content;
        }

        float contentTop(ViewGroup list, boolean withPost) {
            View post = withPost ? null : post(list);
            return post == null ? list.getPaddingTop() : post.getBottom();
        }

        private View post(ViewGroup list) {
            if (rowId == null) return null;
            for (int i = 0; i < list.getChildCount(); i++) {
                if (list.getChildAt(i).findViewById(id(list, POST_ID)) != null) return list.getChildAt(i);
            }
            return null;
        }

        List<List<SkeletonShape>> rows(View refresh, boolean withPost) {
            SkeletonRows rows = new SkeletonRows(refresh);
            int layout = SyncPreferences.active().getInt(LAYOUT_KEY, SLIDES);
            for (int i = 0; rows.top < refresh.getHeight(); i++) {
                rows.current = new ArrayList<>();
                rows.all.add(rows.current);
                if (this == COMMENTS && withPost && i == 0) rows.openedPost();
                else if (this == MESSAGES) rows.message(i);
                else if (this == COMMENTS) rows.comment(i);
                else rows.post(layout);
            }
            return rows.all;
        }

        private static int id(View view, String name) {
            return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
        }
    }

    /** Sync's setting for the post layout, and its values. */
    private static final String LAYOUT_KEY = "ui_mode_new";
    private static final int LIST = 0;
    private static final int SMALLER_CARDS = 2;
    private static final int SMALL_CARDS = 3;
    private static final int CARDS = 4;
    private static final int SLIDES = 5;
    private static final float SIDE = 16;

    private final List<List<SkeletonShape>> all = new ArrayList<>();
    private final float density;
    private final float width;
    private List<SkeletonShape> current;
    /** Where the next row starts, in pixels. */
    private float top;

    private SkeletonRows(View refresh) {
        density = refresh.getResources().getDisplayMetrics().density;
        width = refresh.getWidth() / density;
    }

    private void post(int layout) {
        float right = width - SIDE;
        float inner = right - SIDE;
        if (layout == CARDS) {
            float picture = inner * .5f;
            add(Type.BLOCK, SIDE, 8, inner, picture, 12);
            line(SIDE, picture + 22, inner * .9f, 13);
            line(SIDE, picture + 42, inner * .55f, 13);
            line(SIDE, picture + 64, inner * .4f, 10);
            next(picture + 116);
        } else if (layout == SMALL_CARDS) {
            line(SIDE, 12, inner - 88, 13);
            line(SIDE, 32, inner * .5f, 13);
            line(SIDE, 54, inner * .35f, 10);
            add(Type.BLOCK, right - 64, 8, 64, 64, 12);
            line(SIDE, 100, inner * .25f, 10);
            next(172);
        } else if (layout >= LIST && layout <= SMALLER_CARDS) {
            float edge = layout == LIST ? 0 : SIDE;
            float size = layout == LIST ? 80 : 66;
            float text = edge + size + 12;
            add(Type.BLOCK, edge, 8, size, size, layout == LIST ? 0 : 12);
            line(text, 10, (right - text) * .9f, 12);
            line(text, 29, (right - text) * .6f, 12);
            line(text, 50, (right - text) * .45f, 10);
            next(94);
        } else {
            float picture = inner * .56f;
            line(SIDE, 27, inner * .45f, 10);
            line(SIDE, 48, inner * .92f, 13);
            line(SIDE, 67, inner * .6f, 13);
            add(Type.BLOCK, SIDE, 100, inner, picture, 12);
            float buttons = 100 + picture + 16;
            add(Type.BUTTON, SIDE, buttons, 62, 32, 12);
            add(Type.BUTTON, right - 220, buttons, 32, 32, 12);
            add(Type.BUTTON, right - 180, buttons, 32, 32, 12);
            add(Type.BUTTON, right - 140, buttons, 100, 32, 12);
            add(Type.BUTTON, right - 32, buttons, 32, 32, 12);
            next(buttons + 48);
        }
    }

    /** A post as its own thread shows it, usually with text. */
    private void openedPost() {
        float right = width - SIDE;
        float inner = right - SIDE;
        line(SIDE, 19, inner * .45f, 10);
        line(SIDE, 40, inner * .92f, 13);
        line(SIDE, 59, inner * .6f, 13);
        add(Type.BLOCK, SIDE, 92, inner, 90, 12);
        add(Type.BUTTON, SIDE, 198, 56, 32, 12);
        add(Type.BUTTON, right - 140, 198, 100, 32, 12);
        add(Type.BUTTON, right - 32, 198, 32, 32, 12);
        next(262);
    }

    private void message(int index) {
        boolean longer = index % 3 == 1;
        float text = 60;
        float inner = width - SIDE - text;
        add(Type.BUTTON, SIDE, 22, 28, 28, 14);
        line(text, 24, inner * .75f, 12);
        line(text, 42, inner * .4f, 12);
        line(text, 60, inner * .5f, 10);
        add(Type.BUTTON, width - SIDE - 24, 22, 24, 24, 12);
        line(text, 80, inner * .9f, 12);
        if (longer) line(text, 99, inner * .65f, 12);
        next(longer ? 126 : 108);
    }

    private void comment(int index) {
        int depth = index % 4 == 1 || index % 4 == 2 ? 1 : 0;
        int lines = 1 + (index + 1) % 3;
        float left = SIDE + depth * SIDE;
        float inner = width - SIDE - left;
        add(Type.BUTTON, left, 12, 22, 22, 11);
        line(left + 30, 18, inner * .45f, 10);
        for (int i = 0; i < lines; i++) line(left, 43 + i * 19, inner * (i == lines - 1 ? .55f : .95f), 12);
        next(43 + lines * 19 + 14);
    }

    private void line(float left, float y, float lineWidth, float height) {
        add(Type.LINE, left, y, lineWidth, height, 4);
    }

    private void add(Type type, float left, float y, float shapeWidth, float height, float radius) {
        current.add(new SkeletonShape(type, left * density, top + y * density, (left + shapeWidth) * density,
                top + (y + height) * density, radius * density));
    }

    private void next(float height) {
        top += height * density;
    }
}
