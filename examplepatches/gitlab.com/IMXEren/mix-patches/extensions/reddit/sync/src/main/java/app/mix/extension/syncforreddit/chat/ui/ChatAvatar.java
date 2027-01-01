/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.List;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.chat.data.ChatAvatars;
import app.mix.extension.syncforreddit.media.SnooAvatars;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;
import app.mix.extension.syncforreddit.media.apng.Avatars;
import app.mix.extension.syncforreddit.ui.Shimmer;

/**
 * A round avatar. Without a picture of its own it shows one of Reddit's coloured default Snoos, picked
 * from the name so the same person always gets the same one. Safe to rebind when recycled.
 */
final class ChatAvatar extends FrameLayout {
    private static final float GROUP_SCALE = 0.68f;

    private final ImageView photo;
    private final int sizeDp;
    private ChatAvatar back;
    private ChatAvatar front;
    private Object binding;
    /** The picture shown, kept while a rebind resolves to the same one so scrolling doesn't blank it. */
    private String shown;
    private boolean single = true;

    ChatAvatar(Context context, int sizeDp) {
        super(context);
        this.sizeDp = sizeDp;
        setBackground(Chat.oval(Chat.raised(context)));
        setClipToOutline(true);
        photo = new ImageView(context);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        addView(photo, new LayoutParams(-1, -1));
        setLayoutParams(new LayoutParams(Chat.dp(context, sizeDp), Chat.dp(context, sizeDp)));
    }

    void bind(String name, String avatar) {
        bind(name, avatar, null, false);
    }

    void bind(String name, String avatar, String userId) {
        bind(name, avatar, userId, false);
    }

    /**
     * Without a room or message avatar, falls back to [userId]'s profile picture, or to the Reddit
     * profile of [name] itself when [nameIsUser] says it is one person's username.
     */
    void bind(String name, String avatar, String userId, boolean nameIsUser) {
        Object token = new Object();
        binding = token;
        showSingle(true);
        String plain = name == null ? "" : name.replaceFirst("(?i)^u/", "");
        String fallback = SnooAvatars.defaultFor(plain);
        String account = CurrentAccount.name();
        if ((avatar == null || avatar.isEmpty()) && (userId != null || nameIsUser) && account != null) {
            boolean[] answered = {false};
            ChatRepository.profileAvatar(account, userId, plain, (profile, error) -> {
                answered[0] = true;
                if (binding == token) show(profile, fallback, token);
            });
            // Still waiting for whose picture this is: nothing from the previous binding stays.
            if (!answered[0] && binding == token) clear(true);
        } else show(avatar, fallback, token);
    }

    /** Shows no picture: the loading shimmer while one is coming, else the plain circle. */
    private void clear(boolean loading) {
        shown = null;
        photo.setImageDrawable(null);
        Avatars.bind(photo, null);
        photo.setVisibility(View.GONE);
        if (single) setBackground(loading ? Shimmer.oval(Chat.primaryText(getContext())) : Chat.oval(Chat.raised(getContext())));
    }

    /** A group without its own picture shows two of its members, overlapping, as Reddit does. */
    void bindGroup(String name, String avatar, List<String> people) {
        if ((avatar != null && !avatar.isEmpty()) || people.size() < 2) {
            bind(name, avatar);
            return;
        }
        binding = new Object();
        if (back == null) {
            int small = Math.round(sizeDp * GROUP_SCALE);
            back = new ChatAvatar(getContext(), small);
            front = new ChatAvatar(getContext(), small);
            android.graphics.drawable.GradientDrawable ring = Chat.oval(android.graphics.Color.TRANSPARENT);
            ring.setStroke(Chat.dp(getContext(), 2), Chat.background(getContext()));
            front.setForeground(ring);
            addView(back, new LayoutParams(Chat.dp(getContext(), small), Chat.dp(getContext(), small),
                    Gravity.TOP | Gravity.START));
            addView(front, new LayoutParams(Chat.dp(getContext(), small), Chat.dp(getContext(), small),
                    Gravity.BOTTOM | Gravity.END));
        }
        showSingle(false);
        back.bind(name, null, people.get(0));
        front.bind(name, null, people.get(1));
    }

    private void showSingle(boolean single) {
        if (this.single != single) {
            this.single = single;
            setBackground(single ? Chat.oval(Chat.raised(getContext())) : null);
            setClipToOutline(single);
        }
        if (back != null) {
            back.setVisibility(single ? View.GONE : View.VISIBLE);
            front.setVisibility(single ? View.GONE : View.VISIBLE);
        }
        if (!single) clear(false);
    }

    /** Shows [avatar], or the [fallback] default when there is none or it doesn't load. */
    private void show(String avatar, String fallback, Object token) {
        String url = ChatRepository.thumbnailUrl(avatar);
        if (url == null) {
            if (fallback != null) show(fallback, null, token);
            else clear(false);
            return;
        }
        if (url.equals(shown)) return;
        int size = Chat.dp(getContext(), sizeDp);
        // A picture not loaded yet replaces the previous binding's only once it arrives, or at once with nothing.
        if (ChatAvatars.cached(url, size) == null) clear(true);
        ChatAvatars.load(url, size, bitmap -> {
            if (binding != token) return;
            if (bitmap == null) {
                if (fallback != null) show(fallback, null, token);
                else clear(false);
                return;
            }
            shown = url;
            setBackground(Chat.oval(Chat.raised(getContext())));
            photo.setImageBitmap(bitmap);
            photo.setVisibility(View.VISIBLE);
            // Plays the picture if it is animated.
            Avatars.bind(photo, url);
        });
    }
}
