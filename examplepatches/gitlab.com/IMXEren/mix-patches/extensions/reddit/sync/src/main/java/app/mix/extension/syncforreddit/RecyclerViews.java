/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/**
 * Sync's own RecyclerView for extension screens. The patch makes [Adapter] and [Holder] Sync's renamed
 * adapter and view holder, and fills the methods below with Sync's renamed calls.
 */
@SuppressWarnings("unused")
public final class RecyclerViews {
    private RecyclerViews() {
    }

    /** The rows a list shows. */
    public interface Rows {
        int count();

        int type(int position);

        View create(ViewGroup parent, int type);

        void bind(View view, int position);
    }

    /** Sync's adapter, passing each call to its [Rows]. */
    public static class Adapter {
        private final Rows rows;

        public Adapter(Rows rows) {
            this.rows = rows;
        }

        public int count() {
            return rows.count();
        }

        public int type(int position) {
            return rows.type(position);
        }

        public Object holder(ViewGroup parent, int type) {
            View view = rows.create(parent, type);
            // Rows fill the list's width.
            if (view.getLayoutParams() == null) view.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return new Holder(view);
        }

        public void bind(Object holder, int position) {
            rows.bind(((Holder) holder).view, position);
        }
    }

    /** Sync's view holder. */
    public static class Holder {
        public final View view;

        public Holder(View view) {
            this.view = view;
        }
    }

    /** A vertical layout, filling from the bottom up when [fromEnd], as chats do. */
    public static Object layout(Context context, boolean fromEnd) {
        throw new UnsupportedOperationException();
    }

    /** Switches [layout] between filling from the top and from the bottom up. */
    public static void fromEnd(Object layout, boolean fromEnd) {
        throw new UnsupportedOperationException();
    }

    public static ViewGroup list(Context context, Object layout, Adapter adapter) {
        throw new UnsupportedOperationException();
    }

    /** Shows the rows again after they changed. */
    public static void changed(Adapter adapter) {
        throw new UnsupportedOperationException();
    }

    /**
     * Shows [position] [offset] pixels below the list's top padding. Gaps are closed, so the last
     * position with no offset rests at the bottom.
     */
    public static void scrollTo(Object layout, int position, int offset) {
        throw new UnsupportedOperationException();
    }
}
