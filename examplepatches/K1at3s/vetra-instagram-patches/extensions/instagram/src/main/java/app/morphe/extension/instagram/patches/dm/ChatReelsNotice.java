/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.morphe.extension.instagram.patches.dm;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.instagram.utils.IgStr;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;

/**
 * Helper for "Messages after a reel", under Swipe through a chat's reels.
 *
 * <p>Notes each chat's messages as the chat loads and shows a pill banner over a chat's reels
 * viewer whenever the other person sent a message after the reel currently on screen (before the
 * next chained reel). Tapping the banner navigates back to the chat and scrolls to that message.
 */
@SuppressWarnings("unused")
public final class ChatReelsNotice {
    static final int NOTES_KEPT = 2_000;
    static final int SHOW_TRIES = 10;
    static final int BACK_TRIES = 30;
    static final long TRY_MS = 100;
    static final int TOP_DP = 64;

    static final class Note {
        final String id;
        final long millis;
        final boolean viewer;
        final boolean reel;
        @Nullable final String media;

        Note(String id, long millis, boolean viewer, boolean reel, @Nullable String media) {
            this.id = id;
            this.millis = millis;
            this.viewer = viewer;
            this.reel = reel;
            this.media = media;
        }
    }

    private static final class ChatNotes {
        final WeakReference<Object> chat;
        final Map<String, Note> notes = new LinkedHashMap<String, Note>() {
            @Override protected boolean removeEldestEntry(Map.Entry<String, Note> eldest) {
                return size() > NOTES_KEPT;
            }
        };

        ChatNotes(Object chat) {
            this.chat = new WeakReference<>(chat);
        }
    }

    private static final List<ChatNotes> CHATS = new ArrayList<>();

    @Nullable private static volatile WeakReference<View> bubble;
    @Nullable private static Banner banner;
    private static volatile int pages;
    @Nullable private static Handler handler;

    static final ChatListScrollHelper.Reader READER = new ChatListScrollHelper.Reader() {
        @Override public boolean isMessage(Object candidate) {
            return ChatReelsNotice.isMessage(candidate);
        }

        @Override public String id(Object message) {
            return ChatReels.itemId(message);
        }

        @Override public String time(Object message) {
            return timeOf(message);
        }

        @Override public boolean sentByViewer(Object message) {
            return ChatReels.sentByViewer(message);
        }
    };

    private ChatReelsNotice() {
    }

    static boolean on() {
        return Pref.swipeChatReels() && Pref.messagesAfterChatReels();
    }

    static void note(@Nullable Object message, @Nullable Object wrapper, @Nullable Object chat) {
        try {
            if (message == null || chat == null || !on()) return;
            Object reel = wrapper == null ? null : ChatReels.reel(wrapper);
            remember(
                    chat,
                    ChatReels.itemId(message),
                    ChatListScrollHelper.millis(timeOf(message)),
                    ChatReels.isViewers(message, wrapper),
                    reel != null,
                    reel == null ? null : ChatReels.mediaId(reel)
            );
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReelsNotice note failure", failure);
        }
    }

    static void remember(Object chat, @Nullable String id, long millis, boolean viewer, boolean reel, @Nullable String media) {
        if (id == null || id.isEmpty() || millis <= 0) return;
        synchronized (CHATS) {
            Map<String, Note> notes = notesOf(chat).notes;
            notes.remove(id);
            notes.put(id, new Note(id, millis, viewer, reel, media));
        }
    }

    private static ChatNotes notesOf(Object chat) {
        ChatNotes found = null;
        for (int i = CHATS.size() - 1; i >= 0; i--) {
            Object held = CHATS.get(i).chat.get();
            if (held != null && held != chat) continue;
            ChatNotes notes = CHATS.remove(i);
            if (held != null) found = notes;
        }
        if (found == null) found = new ChatNotes(chat);
        CHATS.add(found);
        while (CHATS.size() > ChatReels.CHATS_KEPT) CHATS.remove(0);
        return found;
    }

    @Nullable
    private static ChatNotes viewersNotes(@Nullable Object viewers) {
        if (viewers == null) return CHATS.isEmpty() ? null : CHATS.get(CHATS.size() - 1);
        for (ChatNotes notes : CHATS) {
            if (notes.chat.get() == viewers) return notes;
        }
        return null;
    }

    @Nullable
    static Note after(@Nullable String media) {
        return after(media, Pref.onlyReceivedChatReels());
    }

    @Nullable
    static Note after(@Nullable String media, boolean onlyReceived) {
        if (media == null) return null;
        Object viewers = ChatReels.viewersChat();
        List<Note> notes;
        synchronized (CHATS) {
            ChatNotes chat = viewersNotes(viewers);
            if (chat == null || chat.notes.isEmpty()) return null;
            notes = new ArrayList<>(chat.notes.values());
        }
        Collections.sort(notes, (a, b) -> Long.compare(a.millis, b.millis));
        boolean past = false;
        for (Note note : notes) {
            if (note.reel) {
                if (media.equals(note.media)) past = true;
                else if (!note.viewer || !onlyReceived) past = false;
            } else if (past && !note.viewer) {
                return note;
            }
        }
        return null;
    }

    static void forget() {
        synchronized (CHATS) {
            CHATS.clear();
        }
    }

    static void opened(@Nullable View view) {
        bubble = view == null ? null : new WeakReference<>(view);
    }

    public static void page(@Nullable Object controller, int position) {
        try {
            point(controller == null || position < 0 || !on() ? null : target(controller, position));
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReelsNotice page failure", failure);
        }
    }

    static void point(@Nullable Note target) {
        int token = ++pages;
        if (target == null && banner == null) return;
        handler().post(() -> show(target, token, SHOW_TRIES));
    }

    @Nullable
    private static Note target(Object controller, int position) {
        if (!ChatReels.viewsChat(configOf(controller))) return null;
        Object adapter = adapterOf(controller);
        if (adapter == null || position >= ChatReels.count(adapter)) return null;
        Object item = ChatReels.item(adapter, position);
        return item == null ? null : after(ChatReels.mediaId(item));
    }

    static void show(@Nullable Note target, int token, int tries) {
        try {
            if (token != pages) return;
            if (target == null) {
                hide();
                return;
            }
            View pager = ChatReelsExit.shownPager();
            Activity owner = pager == null ? null : ChatReelsExit.ownerOf(pager);
            View content = owner == null ? null : owner.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) {
                if (tries > 1) handler().postDelayed(() -> show(target, token, tries - 1), TRY_MS);
                return;
            }
            Banner up = banner;
            if (up != null && (up.content != content || up.pager.get() != pager)) {
                hide();
                up = null;
            }
            if (up == null) {
                up = new Banner(pager, (FrameLayout) content);
                banner = up;
            }
            up.target = target;
            up.place();
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReelsNotice show failure", failure);
        }
    }

    static void hide() {
        Banner up = banner;
        banner = null;
        if (up != null) up.remove();
    }

    @Nullable
    static TextView shownBanner() {
        Banner up = banner;
        return up == null ? null : up.view;
    }

    @SuppressWarnings("deprecation")
    private static void tapped(Banner tapped) {
        try {
            Note target = tapped.target;
            View pager = tapped.pager.get();
            pages++;
            hide();
            Activity owner = pager == null ? null : ChatReelsExit.ownerOf(pager);
            if (target == null || owner == null || owner.isFinishing() || owner.isDestroyed()) return;
            owner.onBackPressed();
            WeakReference<Activity> left = new WeakReference<>(owner);
            handler().postDelayed(() -> goTo(target, left, BACK_TRIES), TRY_MS);
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReelsNotice tap failure", failure);
        }
    }

    static void goTo(Note target, WeakReference<Activity> left, int tries) {
        try {
            View list = chatList(left.get());
            if (list == null) {
                if (tries > 1) handler().postDelayed(() -> goTo(target, left, tries - 1), TRY_MS);
                return;
            }
            ChatListScrollHelper.ListSource source = new ChatListScrollHelper.ListSource(list, READER);
            int position = positionOf(source.entries(), target.id);
            if (position < 0) return;
            source.scrollTo(position);
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReelsNotice goTo failure", failure);
        }
    }

    static int positionOf(@Nullable List<ChatListScrollHelper.Entry> entries, @Nullable String id) {
        if (entries == null || id == null) return -1;
        for (ChatListScrollHelper.Entry entry : entries) {
            if (entry.position >= 0 && id.equals(entry.id)) return entry.position;
        }
        return -1;
    }

    @Nullable
    static View chatList(@Nullable Activity left) {
        WeakReference<View> tapped = bubble;
        View at = tapped == null ? null : tapped.get();
        for (; at != null; at = at.getParent() instanceof View ? (View) at.getParent() : null) {
            if (ChatListScrollHelper.isType(at.getClass(), ChatReelsExit.LIST_TYPE)) {
                if (usable(at)) return at;
                break;
            }
        }
        View decor = left == null || left.getWindow() == null ? null : left.getWindow().peekDecorView();
        if (decor == null) return null;
        List<View> lists = new ArrayList<>();
        collect(decor, lists);
        View best = null;
        for (View list : lists) {
            if (!usable(list)) continue;
            if (best == null || list.getHeight() * list.getWidth() > best.getHeight() * best.getWidth()) best = list;
        }
        return best;
    }

    private static void collect(View view, List<View> found) {
        if (ChatReelsExit.isChatPager(view)) return;
        if (ChatListScrollHelper.isType(view.getClass(), ChatReelsExit.LIST_TYPE)) found.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), found);
        }
    }

    private static boolean usable(View list) {
        if (!list.isShown()) return false;
        for (Object at = list; at instanceof View; at = ((View) at).getParent()) {
            if (ChatReelsExit.isChatPager((View) at)) return false;
        }
        return true;
    }

    private static Handler handler() {
        Looper main = Looper.getMainLooper();
        if (handler == null || handler.getLooper() != main) handler = new Handler(main);
        return handler;
    }

    private static String uiText(String key, String fallback) {
        String resolved = IgStr.str(key);
        return key.equals(resolved) ? fallback : resolved;
    }

    static void resetForTests() {
        hide();
        bubble = null;
        pages++;
        forget();
    }

    @Nullable public static String timeOf(Object message) { return null; }
    public static boolean isMessage(Object candidate) { return false; }
    @Nullable public static Object configOf(Object controller) { return null; }
    @Nullable public static Object adapterOf(Object controller) { return null; }

    private static final class Banner implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        final WeakReference<View> pager;
        final FrameLayout content;
        final TextView view;
        @Nullable Note target;

        Banner(View pager, FrameLayout content) {
            this.pager = new WeakReference<>(pager);
            this.content = content;
            Context context = content.getContext();
            float density = context.getResources().getDisplayMetrics().density;
            view = new Button(context);
            view.setText(uiText("piko_chat_reels_new_message_banner", "New message after this reel"));
            stylePill(view, density);
            view.setElevation(6 * density);
            view.setFocusable(true);
            view.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            view.setOnClickListener(tap -> tapped(this));
            content.addView(view, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL
            ));
            pager.addOnAttachStateChangeListener(this);
            content.getViewTreeObserver().addOnPreDrawListener(this);
        }

        private static void stylePill(TextView button, float density) {
            GradientDrawable fill = new GradientDrawable();
            fill.setColor(0xD91A1C20);
            fill.setCornerRadius(24 * density);
            fill.setStroke(Math.max(1, Math.round(density)), 0x44FFFFFF);
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), fill, null));
            button.setTextColor(0xFFFFFFFF);
            button.setAllCaps(false);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            int padH = Math.round(16 * density);
            int padV = Math.round(8 * density);
            button.setPadding(padH, padV, padH, padV);
            button.setMinHeight(0);
            button.setMinimumHeight(0);
        }

        @SuppressWarnings("deprecation")
        void place() {
            WindowInsets insets = content.getRootWindowInsets();
            int bar = insets == null ? 0 : insets.getSystemWindowInsetTop();
            int margin = Math.round(TOP_DP * content.getResources().getDisplayMetrics().density) + bar;
            ViewGroup.LayoutParams place = view.getLayoutParams();
            if (place instanceof ViewGroup.MarginLayoutParams && ((ViewGroup.MarginLayoutParams) place).topMargin != margin) {
                ((ViewGroup.MarginLayoutParams) place).topMargin = margin;
                view.setLayoutParams(place);
            }
        }

        @Override public boolean onPreDraw() {
            View at = pager.get();
            if (at == null || !at.isShown()) handler().post(this::leave);
            return true;
        }

        @Override public void onViewDetachedFromWindow(@NonNull View v) {
            handler().post(this::leave);
        }

        @Override public void onViewAttachedToWindow(@NonNull View v) {
        }

        private void leave() {
            if (banner == this) hide();
            else remove();
        }

        void remove() {
            try {
                View at = pager.get();
                if (at != null) at.removeOnAttachStateChangeListener(this);
                ViewTreeObserver observer = content.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(this);
                if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
            } catch (Throwable failure) {
                Logger.printException(() -> "ChatReelsNotice banner remove failure", failure);
            }
        }
    }
}
