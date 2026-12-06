/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.data.ChatRead;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;
import app.mix.extension.syncforreddit.chat.data.ChatStore;
import app.mix.extension.syncforreddit.web.WebChatBridge;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.view.View;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Unread chat messages and pending chat invites, counted on the Inbox's Chat chip and added to the count
 * Sync's own badge shows on its Inbox navigation item. The badge is red for messages and yellow for
 * invites, mixed in proportion when there are both.
 */
public final class ChatBadges {
    private static final String CHIP_LABEL = "Chat";
    private static final String SIGN_IN_LABEL = "Chat: Sign in to Reddit";
    private static final int MESSAGE_COLOR = 0xFFE53935;
    private static final int INVITE_COLOR = 0xFFFFC107;
    private static final int LIGHT_TEXT = 0xFFFFFFFF;
    private static final int DARK_TEXT = 0xFF000000;
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static volatile int unread;
    private static volatile int invites;
    /** Sync's own Inbox count, as last drawn. */
    private static volatile int inbox;
    /** Whether the selected account has no website login, which chat needs. */
    private static volatile boolean signedOut;
    private static WeakReference<View> navigation = new WeakReference<>(null);
    /** Every Chat chip Sync has built, as each Inbox section has its own. Main thread only. */
    private static final Set<TextView> chips = Collections.newSetFromMap(new WeakHashMap<>());

    private ChatBadges() {}

    /** The Inbox's Chat chip. */
    static void chip(TextView view) {
        if (chips.add(view)) view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View attached) {
                label((TextView) attached);
                // Back from the WebView settings screen, the sign-in may have changed.
                load(attached.getContext());
            }

            @Override
            public void onViewDetachedFromWindow(View detached) {}
        });
        label(view);
        load(view.getContext());
    }

    /** Sync's Inbox [count] plus unread chat messages and invites, for the badge Sync's [navigation] draws. */
    public static int withChat(View view, int count) {
        inbox = count;
        if (navigation.get() != view) {
            navigation = new WeakReference<>(view);
            load(view.getContext());
        }
        return count + unread + invites;
    }

    /**
     * The Inbox badge's colour: Sync's [color] without chat counts, else red and yellow mixed by how many
     * messages, Sync's own included, and invites there are.
     */
    public static int badgeColor(int color) {
        return unread + invites > 0 ? mix(inbox + unread, invites) : color;
    }

    /** The Inbox badge's number colour, readable on [badgeColor]. */
    public static int badgeTextColor(int color) {
        return unread + invites > 0 ? textOn(mix(inbox + unread, invites)) : color;
    }

    /** Red and yellow, mixed by the share of [messages] and [requests]. */
    private static int mix(int messages, int requests) {
        float share = requests / (float) Math.max(1, messages + requests);
        int color = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = MESSAGE_COLOR >> shift & 0xFF;
            int to = INVITE_COLOR >> shift & 0xFF;
            color |= Math.round(from + (to - from) * share) << shift;
        }
        return color;
    }

    private static int textOn(int color) {
        double luminance = 0.299 * (color >> 16 & 0xFF) + 0.587 * (color >> 8 & 0xFF) + 0.114 * (color & 0xFF);
        return luminance > 160 ? DARK_TEXT : LIGHT_TEXT;
    }

    /** Counts unread messages and pending invites in the account's saved chats, off the main thread. */
    public static void load(Context context) {
        count(context, -1);
    }

    /** Chat's list counted [count] unread messages. Invites are counted again from the saved chats. */
    static void update(int count) {
        set(count, invites, signedOut);
        count(app.morphe.extension.shared.Utils.getContext(), count);
    }

    /** Counts from the saved chats, taking [messages] as the unread count when not -1. */
    private static void count(Context context, int messages) {
        String account = CurrentAccount.name();
        if (account == null) return;
        Context app = context.getApplicationContext();
        new Thread(() -> {
            int unreadMessages = 0;
            int requests = 0;
            for (ChatRepository.Room room : ChatStore.rooms(account)) {
                if (ChatRead.newRequest(app, account, room)) requests++;
                // Requests, open or not, have no messages to read yet.
                else if (messages < 0 && !room.isRequest())
                    unreadMessages += Math.max(0, ChatRead.unread(app, account, room));
            }
            boolean out = !WebChatBridge.accounts().contains(account.toLowerCase(Locale.ROOT));
            set(messages < 0 ? unreadMessages : messages, requests, out);
        }, "MixChatBadges").start();
    }

    private static void set(int messages, int requests, boolean out) {
        if (messages == unread && requests == invites && out == signedOut) return;
        unread = messages;
        invites = requests;
        signedOut = out;
        main.post(() -> {
            for (TextView view : chips) label(view);
            View bar = navigation.get();
            if (bar != null) refreshNavigation(bar);
        });
    }

    private static void label(TextView view) {
        SpannableStringBuilder text = new SpannableStringBuilder(signedOut ? SIGN_IN_LABEL : CHIP_LABEL);
        int count = unread + invites;
        if (count > 0) {
            String number = count > 99 ? "99+" : String.valueOf(count);
            text.append(' ');
            int start = text.length();
            text.append(number);
            int color = mix(unread, invites);
            text.setSpan(new CountBadge(color, textOn(color)), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        view.setText(text);
    }

    /** Redraws Sync's navigation badge. Filled in by the patch. */
    private static void refreshNavigation(View navigation) {
        throw new UnsupportedOperationException();
    }
}
