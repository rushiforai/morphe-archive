package io.github.jordanwoodson.extension.shared.twitch;

import android.content.res.Configuration;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * The bars around native chat: the live header and message input, or the replay header on a video.
 * Twitch controls visibility and content. Collapsing the container lets messages take its space.
 */
@SuppressWarnings("unused")
public final class TwitchChatBars {
    static final String HIDE_HEADER = "chat_hide_landscape_header";
    /** 0 Twitch's, 1 hidden in landscape, 2 always hidden. */
    static final String HIDE_INPUT = "chat_hide_input";

    private TwitchChatBars() { }

    /** Injection point: the chat view delegate is being made for [root], its inflated layout. */
    public static void attach(View root) {
        attach(root, false);
    }

    /** Replays have no message input. Collapse the padded container, not just its title. */
    public static void attachReplay(View root) {
        attach(root, true);
    }

    private static void attach(View root, boolean replay) {
        try {
            if (root == null) return;
            View header = find(root, replay ? "chomments_header_container" : "chat_header_container");
            View input = replay ? null : find(root, "chat_message_input_view_container");
            if (header == null || (!replay && input == null)) {
                Logger.d("chat bars: unexpected layout");
                return;
            }
            Chat chat = new Chat(root, new Bar(header), input == null ? null : new Bar(input));
            root.addOnAttachStateChangeListener(chat);
            if (root.isAttachedToWindow()) chat.onViewAttachedToWindow(root);
        } catch (RuntimeException e) {
            Logger.w("chat bars", e);
        }
    }

    private static View find(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    /** Whether the header goes: only in landscape, where it holds no Follow or Subscribe button on a phone. */
    static boolean hideHeader(boolean landscape) {
        return landscape && Settings.isEnabled(HIDE_HEADER);
    }

    static boolean hideInput(boolean landscape) {
        int choice = Settings.getInt(HIDE_INPUT);
        return choice == 2 || (choice == 1 && landscape);
    }

    /** A container and the height Twitch's layout gave it, kept while Lurk has set it to 0. */
    static final class Bar {
        private final View view;
        private int height;
        private boolean collapsed;

        Bar(View view) {
            this.view = view;
        }

        void collapse(boolean collapse) {
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params == null) return;
            if (collapse) {
                if (params.height == 0) return;
                // Also after Twitch gave the container new layout parameters.
                height = params.height;
                collapsed = true;
                params.height = 0;
                view.setLayoutParams(params);
            } else if (collapsed) {
                collapsed = false;
                if (params.height != 0) return;
                params.height = height;
                view.setLayoutParams(params);
            }
        }
    }

    /** One chat view: follows the window's layout passes, which rotation and the Lurk switches end up in. */
    static final class Chat implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener {
        private final View root;
        private final Bar header;
        private final Bar input;
        private ViewTreeObserver observed;

        Chat(View root, Bar header, Bar input) {
            this.root = root;
            this.header = header;
            this.input = input;
        }

        @Override
        public void onViewAttachedToWindow(View view) {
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
            try {
                boolean landscape =
                        root.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
                header.collapse(hideHeader(landscape));
                if (input != null) input.collapse(hideInput(landscape));
            } catch (RuntimeException e) {
                Logger.w("chat bars", e);
            }
        }
    }
}
