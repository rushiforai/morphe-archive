/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.ui.Dim;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Floating Search and Media buttons in a chat (#161), each behind its own switch. They sit on the
 * right edge above the message field, or above the bar that takes its place in a channel you only
 * read, and above Telegram's own round buttons (scroll down, mentions, reactions), moving with them
 * as they come and go. They step aside while the keyboard, an emoji or bot keyboard panel, a
 * selection or the in-chat search is up. Search runs Telegram's own in-chat search, the one its
 * menu opens, and Media opens Telegram's own shared media screen for the chat.
 */
public final class ChatButtons {
    private ChatButtons() {}

    /** The column of buttons each chat screen got, by the screen's own layout. */
    private static final Map<ViewGroup, Column> COLUMNS = new WeakHashMap<>();

    /** Telegram's side of the buttons, through the stubs below; tests swap it. */
    interface Host {
        Object chatOf(View enterView);
        View screenOf(Object chat);
        boolean selectingIn(Object chat);
        boolean searchingIn(Object chat);
        void searchIn(Object chat);
        long dialogOf(Object chat);
        void mediaOf(Object chat, Bundle args);
    }

    static final Host TELEGRAM = new Host() {
        @Override public Object chatOf(View enterView) {
            return chat(enterView);
        }

        @Override public View screenOf(Object chat) {
            return screen(chat);
        }

        @Override public boolean selectingIn(Object chat) {
            return selectingNow(chat) != 0;
        }

        @Override public boolean searchingIn(Object chat) {
            return searchingNow(chat) != 0;
        }

        @Override public void searchIn(Object chat) {
            search(chat);
        }

        @Override public long dialogOf(Object chat) {
            return dialog(chat);
        }

        @Override public void mediaOf(Object chat, Bundle args) {
            media(chat, args);
        }
    };

    static Host host = TELEGRAM;

    /**
     * Injection point: the first thing Telegram's message field does when it's attached to the
     * window, which it is each time its chat screen comes up.
     */
    public static void attached(View enterView) {
        try {
            if (!PatchFamily.Capability.CHAT_BUTTONS.installed()) return;
            boolean search = MessageMenu.on(Settings.CHAT_SEARCH_BUTTON);
            boolean media = MessageMenu.on(Settings.CHAT_MEDIA_BUTTON);
            if (!search && !media) {
                if (!COLUMNS.isEmpty()) {
                    Object chat = host.chatOf(enterView);
                    FrameLayout screen = screenFor(enterView, chat);
                    Column column = screen != null ? COLUMNS.get(screen) : null;
                    if (column != null) column.show(false, false);
                }
                return;
            }
            Object chat = host.chatOf(enterView);
            if (chat == null) return;
            FrameLayout screen = screenFor(enterView, chat);
            if (screen == null) return;
            Column column = COLUMNS.get(screen);
            if (column == null) {
                column = new Column(screen);
                COLUMNS.put(screen, column);
            }
            column.bind(enterView, chat);
            column.show(search, media);
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "chat buttons shown");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "chat buttons", failure);
        }
    }

    /**
     * Full-screen chat container for the floating column: the chat fragment's root view (13.4+
     * nests the message field inside {@code inputIslandBubbleContainer}, #174), falling back to
     * the message field's immediate parent when the root view isn't a FrameLayout.
     */
    private static FrameLayout screenFor(View enterView, Object chat) {
        if (chat != null) {
            View root = host.screenOf(chat);
            if (root instanceof FrameLayout) return (FrameLayout) root;
        }
        ViewParent parent = enterView.getParent();
        return parent instanceof FrameLayout ? (FrameLayout) parent : null;
    }

    /** Clears every chat's column; for tests. */
    static void forget() {
        COLUMNS.clear();
    }

    /** The column a chat screen got, or null; for tests. */
    static View columnIn(ViewGroup screen) {
        Column column = COLUMNS.get(screen);
        return column == null ? null : column.view;
    }

    /** Lays the column out again right now; for tests, which draw no frames. */
    static void placeNow(ViewGroup screen) {
        Column column = COLUMNS.get(screen);
        if (column != null) column.place();
    }

    static void openSearch(Object chat) {
        try {
            if (chat == null) return;
            host.searchIn(chat);
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "chat search opened");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "chat search", failure);
        }
    }

    static void openMedia(Object chat) {
        try {
            if (chat == null) return;
            long dialog = host.dialogOf(chat);
            if (dialog == 0) return;
            Bundle args = new Bundle();
            args.putLong("dialog_id", dialog);
            host.mediaOf(chat, args);
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "chat media opened");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "chat media", failure);
        }
    }

    // Stubs: the patch writes each body from the build's own names; unpatched they do nothing.

    /** The chat screen a message field belongs to, or null for one outside a chat. */
    public static Object chat(View enterView) {
        return null;
    }

    /** The chat screen's root fragment view, or null. */
    public static View screen(Object chat) {
        return null;
    }

    /** Non-zero while the chat's top bar shows its selection actions. */
    public static int selectingNow(Object chat) {
        return 0;
    }

    /** Non-zero while the chat's in-chat search is open. */
    public static int searchingNow(Object chat) {
        return 0;
    }

    /** Opens the chat's in-chat search, as the chat's menu does. */
    public static void search(Object chat) {}

    /** The chat's dialog id. */
    public static long dialog(Object chat) {
        return 0;
    }

    /** Opens Telegram's shared media screen with [args] over the chat. */
    public static void media(Object chat, Bundle args) {}

    /** How far from the right edge Telegram keeps its own round buttons' centers. */
    private static final int STOCK_CENTER = Dim.dp(33);
    private static final int SIZE = Dim.dp(40);
    private static final int GAP = Dim.dp(8);
    /** A view this narrow, against the right edge, just above the bottom bar, is one of Telegram's round buttons. */
    private static final int ROUND_MAX = Dim.dp(80);
    private static final int ROUND_EDGE = Dim.dp(40);
    private static final int ROUND_REACH = Dim.dp(320);
    private static final int KEYBOARD_MIN = Dim.dp(120);

    private static final class Column implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        final FrameLayout screen;
        final LinearLayout view;
        final ImageView search;
        final ImageView media;
        WeakReference<View> enterView = new WeakReference<>(null);
        WeakReference<Object> chat = new WeakReference<>(null);
        boolean searchOn;
        boolean mediaOn;
        Boolean dark;

        Column(FrameLayout screen) {
            this.screen = screen;
            Context context = screen.getContext();
            view = new LinearLayout(context);
            view.setOrientation(LinearLayout.VERTICAL);
            search = button(context, "msg_search", L10n.t("Search this chat"), () -> openSearch(chat.get()));
            media = button(context, "msg_media", L10n.t("This chat's media"), () -> openMedia(chat.get()));
            LinearLayout.LayoutParams first = new LinearLayout.LayoutParams(SIZE, SIZE);
            LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(SIZE, SIZE);
            second.topMargin = GAP;
            view.addView(search, first);
            view.addView(media, second);
            view.setVisibility(View.GONE);
            view.addOnAttachStateChangeListener(this);
            screen.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT));
            if (view.isAttachedToWindow()) view.getViewTreeObserver().addOnPreDrawListener(this);
        }

        void bind(View enterView, Object chat) {
            this.enterView = new WeakReference<>(enterView);
            this.chat = new WeakReference<>(chat);
        }

        void show(boolean search, boolean media) {
            searchOn = search;
            mediaOn = media;
            this.search.setVisibility(search ? View.VISIBLE : View.GONE);
            this.media.setVisibility(media ? View.VISIBLE : View.GONE);
            ((LinearLayout.LayoutParams) this.media.getLayoutParams()).topMargin = search ? GAP : 0;
            dark = null;
            place();
        }

        @Override public void onViewAttachedToWindow(View v) {
            v.getViewTreeObserver().addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View v) {
            v.getViewTreeObserver().removeOnPreDrawListener(this);
        }

        @Override public boolean onPreDraw() {
            try {
                place();
            } catch (Throwable failure) {
                view.setVisibility(View.GONE);
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "chat buttons", failure);
            }
            return true;
        }

        void place() {
            int width = screen.getWidth();
            int height = screen.getHeight();
            Object open = chat.get();
            float barTop = barTop(width, height);
            boolean hidden = (!searchOn && !mediaOn) || open == null || width == 0 || height == 0
                    || barTop < height * 0.6f || keyboardUp() || host.selectingIn(open) || host.searchingIn(open);
            if (hidden) {
                if (view.getVisibility() != View.GONE) view.setVisibility(View.GONE);
                return;
            }
            if (view.getVisibility() != View.VISIBLE) view.setVisibility(View.VISIBLE);
            colors();
            if (view.getMeasuredWidth() == 0 || view.isLayoutRequested()) {
                view.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
            }
            float top = barTop;
            float center = width - STOCK_CENTER;
            for (int i = 0; i < screen.getChildCount(); i++) {
                View child = screen.getChildAt(i);
                if (child == view) continue;
                if (holdsRounds(child, width)) {
                    // Centered on their column even while it's empty, so ours only moves up and down.
                    ViewGroup rounds = (ViewGroup) child;
                    float rise = topOfRounds(rounds, barTop);
                    if (rise <= top) {
                        top = rise;
                        View first = rounds.getChildAt(0);
                        center = rounds.getX() + (first == null ? rounds.getWidth() : first.getLeft() * 2 + first.getWidth()) / 2f;
                    }
                    continue;
                }
                if (!isRound(child, width, barTop)) continue;
                if (child.getY() < top) {
                    top = child.getY();
                    center = child.getX() + child.getWidth() / 2f;
                }
            }
            float x = center - view.getMeasuredWidth() / 2f - view.getLeft();
            float y = top - GAP - view.getMeasuredHeight() - view.getTop();
            if (view.getTranslationX() != x) view.setTranslationX(x);
            if (view.getTranslationY() != y) view.setTranslationY(y);
        }

        /**
         * The top of the bar along the bottom in {@link #screen}'s coordinates: the message field
         * while it shows (walking through any 13.4+ bottom wrapper containers, #174), else the
         * widest visible bar resting on the bottom edge (such as a channel's Mute bar), else the
         * screen's bottom.
         */
        private float barTop(int width, int height) {
            View field = enterView.get();
            float fieldTop = topInScreen(field);
            if (!Float.isNaN(fieldTop)) return fieldTop;
            float top = height;
            View skip = field;
            ViewParent parent = field != null ? field.getParent() : screen;
            boolean reachedScreen = false;
            while (parent instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) parent;
                top = scanBottomBars(group, skip, width, height, top);
                if (group == screen) {
                    reachedScreen = true;
                    break;
                }
                skip = group;
                parent = group.getParent();
            }
            if (!reachedScreen) top = scanBottomBars(screen, null, width, height, top);
            return top;
        }

        /** Top Y of [target] in {@link #screen}'s coordinates, or NaN if hidden or outside {@link #screen}. */
        private float topInScreen(View target) {
            if (target == null) return Float.NaN;
            float y = 0f;
            View current = target;
            while (current != screen) {
                if (current.getVisibility() != View.VISIBLE || current.getAlpha() <= 0.5f) return Float.NaN;
                y += current.getY();
                ViewParent parent = current.getParent();
                if (!(parent instanceof View)) return Float.NaN;
                current = (View) parent;
            }
            return y;
        }

        private float scanBottomBars(ViewGroup container, View skip, int width, int height, float top) {
            for (int i = 0; i < container.getChildCount(); i++) {
                View child = container.getChildAt(i);
                if (child == view || child == skip) continue;
                if (child.getWidth() < width * 0.9f || child.getHeight() > height * 0.4f) continue;
                float childTop = topInScreen(child);
                if (Float.isNaN(childTop)) continue;
                if (childTop + child.getHeight() < height - Dim.dp(2)) continue;
                top = Math.min(top, childTop);
            }
            return top;
        }

        /**
         * Whether [child] is the narrow column along the right edge that 13.4 keeps its round
         * buttons in, stacked from its bottom up. It's there, and taller than any button, while none
         * of them shows (#174).
         */
        private boolean holdsRounds(View child, int width) {
            if (!(child instanceof ViewGroup) || child.getVisibility() != View.VISIBLE || child.getAlpha() <= 0.01f) return false;
            return child.getWidth() > 0 && child.getWidth() <= ROUND_MAX && child.getHeight() > ROUND_MAX
                    && child.getX() + child.getWidth() >= width - ROUND_EDGE;
        }

        /**
         * The top of the highest button showing in [rounds], or [barTop] with none. A button slides
         * up from under the bar, so its own top is followed from the bar on.
         */
        private float topOfRounds(ViewGroup rounds, float barTop) {
            float top = barTop;
            for (int i = 0; i < rounds.getChildCount(); i++) {
                View button = rounds.getChildAt(i);
                if (button.getVisibility() != View.VISIBLE || button.getAlpha() <= 0.01f) continue;
                if (button.getWidth() == 0 || button.getWidth() > ROUND_MAX || button.getHeight() > ROUND_MAX) continue;
                float y = rounds.getY() + button.getY();
                if (y >= barTop - ROUND_REACH) top = Math.min(top, y);
            }
            return top;
        }

        private boolean isRound(View child, int width, float barTop) {
            if (child.getVisibility() != View.VISIBLE || child.getAlpha() <= 0.01f) return false;
            if (child.getWidth() == 0 || child.getWidth() > ROUND_MAX || child.getHeight() > ROUND_MAX) return false;
            if (child.getX() + child.getWidth() < width - ROUND_EDGE) return false;
            float bottom = child.getY() + child.getHeight();
            return bottom <= barTop + Dim.dp(1) && child.getY() >= barTop - ROUND_REACH;
        }

        private boolean keyboardUp() {
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsets insets = screen.getRootWindowInsets();
                return insets != null && insets.isVisible(WindowInsets.Type.ime());
            }
            View root = screen.getRootView();
            Rect visible = new Rect();
            screen.getWindowVisibleDisplayFrame(visible);
            return root.getHeight() - visible.bottom > KEYBOARD_MIN;
        }

        private void colors() {
            boolean now = Utils.isDarkModeEnabled();
            if (dark != null && dark == now) return;
            dark = now;
            int fill = now ? 0xD92B3138 : 0xE6FFFFFF;
            int icon = now ? 0xFFD3D9DF : 0xFF707A84;
            for (ImageView button : new ImageView[]{search, media}) {
                GradientDrawable round = new GradientDrawable();
                round.setShape(GradientDrawable.OVAL);
                round.setColor(fill);
                button.setBackground(round);
                button.setColorFilter(new PorterDuffColorFilter(icon, PorterDuff.Mode.SRC_IN));
            }
        }
    }

    private static ImageView button(Context context, String icon, String label, Runnable action) {
        ImageView button = new ImageView(context);
        int id = context.getResources().getIdentifier(icon, "drawable", context.getPackageName());
        if (id != 0) {
            Drawable drawable = context.getDrawable(id);
            button.setImageDrawable(drawable);
        }
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setContentDescription(label);
        button.setElevation(Dim.dp(2));
        button.setOnClickListener(v -> action.run());
        return button;
    }
}
