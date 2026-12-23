package io.github.jordanwoodson.extension.shared.twitch;

import android.content.res.Configuration;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;

import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Compact stream info (issue 114): the bar under the native player in landscape (avatar, channel name, title
 * and category, with the Follow, notifications, Gift a Sub and Subscribe buttons in a row of their own below).
 * With the switch on, in landscape, the button row moves up beside the text into the empty container Twitch's
 * layout keeps at the bar's top right, so the bar is one block high. Nothing else about the bar changes, and in
 * portrait or with the switch off the views are where Twitch's layout put them.
 */
@SuppressWarnings("unused")
public final class TwitchStreamInfo {
    static final String COMPACT = "compact_stream_info";
    static final String HIDE_CATEGORY = "compact_stream_info_category";

    private TwitchStreamInfo() { }

    /** Injection point: the stream info bar's view delegate is being made for [root], its inflated layout. */
    public static void attach(View root) {
        try {
            if (root == null || !Settings.isRegistered(COMPACT)) return;
            Bar bar = Bar.of(root);
            if (bar == null) {
                Logger.d("compact stream info: unexpected layout");
                return;
            }
            root.addOnAttachStateChangeListener(bar);
            if (root.isAttachedToWindow()) bar.onViewAttachedToWindow(root);
        } catch (RuntimeException e) {
            Logger.w("compact stream info", e);
        }
    }

    /** One bar's views, and where its button row came from while it sits beside the text. */
    static final class Bar implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener, Runnable {
        private final View root;
        /** The button row (a ComposeView), its parent in Twitch's layout and the empty container at the top right. */
        private final View buttons;
        private final ViewGroup home;
        private final ViewGroup slot;
        /** The text block the buttons sit beside, and its category line. */
        private final View info;
        private final View category;

        /**
         * Holds the button row in the slot. Twitch's row fills the width it is offered and puts its buttons at
         * the end; a HorizontalScrollView offers its child no limit, so the row is as wide as its buttons.
         */
        private HorizontalScrollView holder;
        private int homeIndex;
        private ViewGroup.LayoutParams homeParams;
        private boolean compact;
        private boolean categoryHidden;
        private boolean posted;
        private ViewTreeObserver observed;

        private Bar(View root, View buttons, ViewGroup home, ViewGroup slot, View info, View category) {
            this.root = root;
            this.buttons = buttons;
            this.home = home;
            this.slot = slot;
            this.info = info;
            this.category = category;
        }

        static Bar of(View root) {
            View buttons = find(root, "metadata_buttons_container");
            View slot = find(root, "collapsed_follow_sub_button_container");
            View info = find(root, "metadata_info");
            View category = find(root, "metadata_video_metadata");
            if (buttons == null || info == null || category == null || !(slot instanceof FrameLayout)) return null;
            ViewParent home = buttons.getParent();
            // The slot is a sibling of the row and the text block, and starts out empty.
            if (!(home instanceof ViewGroup) || slot.getParent() != home || info.getParent() != home ||
                    ((ViewGroup) slot).getChildCount() != 0) return null;
            return new Bar(root, buttons, (ViewGroup) home, (ViewGroup) slot, info, category);
        }

        private static View find(View root, String name) {
            int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
            return id == 0 ? null : root.findViewById(id);
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            // Layout passes of the whole window, so the bar is already arranged when the controls show it.
            ViewTreeObserver observer = root.getViewTreeObserver();
            if (observed == observer) return;
            forget();
            observed = observer;
            observer.addOnGlobalLayoutListener(this);
            onGlobalLayout();
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            forget();
        }

        private void forget() {
            if (observed != null && observed.isAlive()) observed.removeOnGlobalLayoutListener(this);
            observed = null;
        }

        @Override
        public void onGlobalLayout() {
            Guarded.run("compact stream info: layout", this::arrange);
        }

        private void arrange() {
            boolean wanted = wanted();
            if (wanted == compact && (wanted && Settings.isEnabled(HIDE_CATEGORY)) == categoryHidden) {
                if (compact) center();
                return;
            }
            // Views can't move during a layout pass.
            if (!posted) {
                posted = true;
                root.post(this);
            }
        }

        private boolean wanted() {
            return Settings.isEnabled(COMPACT) &&
                    root.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        }

        @Override
        public void run() {
            posted = false;
            try {
                boolean wanted = wanted();
                if (wanted && !compact) moveUp();
                else if (!wanted && compact) moveBack();
                hideCategory(compact && Settings.isEnabled(HIDE_CATEGORY));
            } catch (RuntimeException e) {
                Logger.w("compact stream info", e);
            }
        }

        private void moveUp() {
            // Twitch's video player borrows the row for its landscape controls and puts it back later.
            if (buttons.getParent() != home) return;
            homeIndex = home.indexOfChild(buttons);
            homeParams = buttons.getLayoutParams();
            home.removeView(buttons);
            if (holder == null) {
                holder = new HorizontalScrollView(root.getContext());
                holder.setHorizontalScrollBarEnabled(false);
                holder.setOverScrollMode(View.OVER_SCROLL_NEVER);
                holder.setClipToPadding(false);
            }
            holder.addView(buttons, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            slot.addView(holder, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            compact = true;
            Logger.d("compact stream info: buttons beside the text");
        }

        private void moveBack() {
            if (buttons.getParent() != holder) return;
            holder.removeView(buttons);
            slot.removeView(holder);
            slot.setTranslationY(0);
            buttons.setLayoutParams(homeParams);
            home.addView(buttons, Math.min(homeIndex, home.getChildCount()));
            homeParams = null;
            compact = false;
            Logger.d("compact stream info: buttons back in their row");
        }

        /** The category line keeps Twitch's text and visibility; only its height goes. */
        private void hideCategory(boolean hide) {
            if (hide == categoryHidden) return;
            ViewGroup.LayoutParams params = category.getLayoutParams();
            if (params == null) return;
            params.height = hide ? 0 : ViewGroup.LayoutParams.WRAP_CONTENT;
            category.setLayoutParams(params);
            categoryHidden = hide;
        }

        /** The slot is pinned to the bar's top; the buttons go level with the middle of the text. */
        private void center() {
            float offset = Math.max(0, (info.getHeight() - slot.getHeight()) / 2f);
            if (slot.getTranslationY() != offset) slot.setTranslationY(offset);
        }
    }
}
