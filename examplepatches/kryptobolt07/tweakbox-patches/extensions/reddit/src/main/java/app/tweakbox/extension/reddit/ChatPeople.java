package app.tweakbox.extension.reddit;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Member, pin, navigation, and single-slot Glide avatar & media helpers. */
final class ChatPeople {
    private ChatPeople() {}

    /** Words that find a deleted account, whatever name it had. */
    static final String GONE = "[deleted] deleted account";

    static final class Member {
        final String id;
        final String name;
        final String username;
        final String avatar;
        final boolean host;
        final boolean room;
        final boolean group;
        final boolean pinned;
        final String searchable;
        // Rooms only. People keep the defaults.
        final ChatRooms.Type type;
        final ChatRooms.Status status;
        final boolean hidden;
        final boolean denied;
        final boolean readable;
        final boolean unnamed;
        /** No source knows a name. {@link #name} is then only a description. */
        final boolean placeholder;
        final String community;
        /** The other person in a direct chat, or empty. */
        final String partner;
        /** That person deleted their account. {@link #name} can still be the username they had. */
        final boolean gone;
        /** Everyone who is or was in this group, or null when unknown. */
        final java.util.Set<String> people;
        /** Latest known activity in a chat. Zero when unknown. */
        final long active;

        Member(String id, String displayName, String avatar, int level) {
            this(id, displayName, avatar, level, false, false);
        }

        Member(String id, String displayName, String avatar, int level, boolean room, boolean group) {
            this(id, displayName, avatar, level, room, group, false);
        }

        Member(String id, String displayName, String avatar, int level, boolean room, boolean group, boolean pinned) {
            this(id, displayName, avatar, level, room, group, pinned, null, false);
        }

        static Member person(String id, String name, String avatar, boolean gone) {
            return new Member(id, name, avatar, 0, false, false, false, null, gone);
        }

        /** An immutable view of one directory room, whatever its status. */
        Member(ChatRooms.Room room) {
            this(room.id, title(room), room.avatar.isEmpty() ? null : room.avatar, 0, true,
                    room.type() != ChatRooms.Type.DIRECT
                            && (room.type() != ChatRooms.Type.UNKNOWN || room.partner.isEmpty()),
                    room.pinned(), room, room.gone());
        }

        private Member(String id, String displayName, String avatar, int level, boolean room, boolean group,
                       boolean pinned, ChatRooms.Room source, boolean gone) {
            this.pinned = pinned;
            this.room = room;
            this.group = group;
            this.id = id;
            int colon = id.indexOf(':');
            String local = colon > 1 ? id.substring(1, colon) : id;
            name = displayName == null || displayName.isEmpty() ? local : displayName;
            username = name.startsWith("u/") ? name.substring(2) : name;
            this.avatar = avatar;
            host = level >= 100;
            type = source == null ? null : source.type();
            status = source == null ? null : source.status;
            hidden = source != null && source.visibility == 2;
            denied = source != null && source.denied();
            readable = source != null && source.readable();
            // A titled direct chat has a subject, not a username.
            unnamed = source != null && (source.unnamed() || "reddit_titled_direct".equals(source.kind));
            placeholder = source != null && source.unnamed();
            community = source == null ? "" : source.community;
            partner = source == null || source.type() != ChatRooms.Type.DIRECT ? "" : source.partner;
            this.gone = gone;
            active = source == null ? 0 : source.active;
            people = source == null ? null : source.people();
            searchable = ChatSearchIndex.fold(name + "\nu/" + username + "\n" + local
                    + (community.isEmpty() ? "" : "\nr/" + community) + (gone ? "\n" + GONE : ""));
        }

        /** Native can show every room it knows except one the account has left or was refused. */
        boolean openable() {
            return status != ChatRooms.Status.LEFT && status != ChatRooms.Status.BANNED
                    && !(denied && status != ChatRooms.Status.JOINED);
        }

        private static String title(ChatRooms.Room room) {
            if (!room.unnamed()) return room.name;
            switch (room.type()) {
                case DIRECT: return "Username unavailable";
                case GROUP: return "Group chat";
                case MODMAIL: return room.community.isEmpty() ? "Modmail" : "r/" + room.community;
                case COMMUNITY: return room.community.isEmpty() ? "Community chat" : "r/" + room.community;
                default: return "Unnamed chat";
            }
        }
    }

    static List<Member> read(Object model, List<?> source) throws InterruptedException {
        if (model == null || source == null) return Collections.emptyList();
        Object power = levels(model);
        List<Member> people = new ArrayList<>(source.size());
        for (Object item : source) {
            if (Thread.interrupted()) throw new InterruptedException();
            Member member = member(item, power);
            if (member != null) people.add(member);
        }
        people.sort((a, b) -> {
            if (a.host != b.host) return a.host ? -1 : 1;
            return a.name.compareToIgnoreCase(b.name);
        });
        return people;
    }

    static List<?> readPinned(Object model) {
        if (model == null) return null;
        try {
            return pinned(model);
        } catch (RuntimeException exception) {
            ChatSearch.logFailure("Could not read pinned messages", exception);
            return null;
        }
    }

    static void openProfile(Object model, String roomId, Member member) {
        try {
            if (model != null && roomId != null && member != null) {
                profile(model, roomId, member.id);
            }
        } catch (RuntimeException exception) {
            ChatSearch.logFailure("Could not open chat profile", exception);
        }
    }

    static void openFromHome(Object homeScreen, String roomId, String eventId) {
        try {
            if (homeScreen != null && roomId != null) {
                homeConversation(homeScreen, roomId, eventId);
            }
        } catch (RuntimeException exception) {
            ChatSearch.logFailure("Could not open chat result from home", exception);
        }
    }

    /** Creates a single-slot native peeking-Snoovatar / circular avatar view. */
    static ChatAvatarView createAvatarView(Context context) {
        return new ChatAvatarView(context);
    }

    /**
     * Cancels any in-flight Glide request on {@code view} and renders using Reddit's native chat style:
     * - Peeking Snoovatar ({@code /snoovatar/} without {@code -headshot}): {@code TopCrop} +
     *   {@code FullyRoundedBottom} over a bottom-aligned {@code rdt_ds_color_tone5} circle
     * - Circular profile/default avatar: bottom-aligned 40dp circle
     * - Clean circular placeholder icon when unavailable.
     */
    static void bindAvatar(ChatAvatarView view, Object session, String url, boolean group) {
        try {
            clearImage(view);
        } catch (RuntimeException exception) {
            ChatSearch.logFailure("Could not cancel previous avatar load", exception);
        }
        Context ctx = view.getContext();
        if (url == null || url.isEmpty()) {
            view.setPlaceholderMode(group);
            return;
        }
        boolean snoovatar = ChatCache.isSnoovatarUrl(url);
        if (snoovatar) {
            view.setPeekingSnoovatarMode();
        } else {
            view.setCircleMode();
        }
        try {
            int sizePx = ChatSearchUi.dp(ctx, snoovatar ? 72 : 48);
            loadImage(view, session, url, sizePx, 0, false);
        } catch (RuntimeException exception) {
            view.setPlaceholderMode(group);
            ChatSearch.logFailure("Could not bind chat avatar", exception);
        }
    }

    /** Creates a clean rounded skeleton surface matching Reddit's theme for unloaded/missing media. */
    static GradientDrawable createMediaSkeleton(Context ctx, int cornerDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ChatSearchUi.color(ctx, "rdt_field_color"));
        bg.setCornerRadius(ChatSearchUi.dp(ctx, cornerDp));
        bg.setStroke(Math.max(1, ChatSearchUi.dp(ctx, 1) / 2), ChatSearchUi.color(ctx, "rdt_line_color"));
        return bg;
    }

    /**
     * Aspect-ratio-preserving thumbnail sizing adapted from the web extension's {@code fitSize}:
     * defaults to 96×64dp when dimensions are unknown, otherwise scales down inside {@code maxWdp × maxHdp}.
     */
    static int[] fitMediaSize(Context ctx, int width, int height, int maxWdp, int maxHdp) {
        if (width <= 0 || height <= 0 || width > 100000 || height > 100000) {
            return new int[]{
                    ChatSearchUi.dp(ctx, Math.min(96, maxWdp)),
                    ChatSearchUi.dp(ctx, Math.min(64, maxHdp))
            };
        }
        float scale = Math.min(Math.min((float) maxWdp / width, (float) maxHdp / height), 1f);
        int wDp = Math.max(24, Math.round(width * scale));
        int hDp = Math.max(24, Math.round(height * scale));
        return new int[]{ChatSearchUi.dp(ctx, wDp), ChatSearchUi.dp(ctx, hDp)};
    }

    /** Loads a chat media thumbnail into {@code view}, leaving the parent rounded skeleton cleanly visible if absent. */
    static void bindMedia(ImageView view, Object session, String url, int sizePx, ImageView.ScaleType scaleType) {
        try {
            clearImage(view);
        } catch (RuntimeException exception) {
            ChatSearch.logFailure("Could not cancel previous media load", exception);
        }
        view.setImageDrawable(null);
        view.setImageTintList(null);
        if (url == null || url.isEmpty()) {
            view.setScaleType(scaleType);
            return;
        }
        try {
            // Keep Glide in FIT_CENTER during into(ImageView) so it never destructively center-crops
            // to stale recycled bounds; apply the display ScaleType immediately after.
            view.setScaleType(ImageView.ScaleType.FIT_CENTER);
            loadImage(view, session, url, sizePx, 0, false);
            view.setScaleType(scaleType);
        } catch (RuntimeException exception) {
            view.setImageDrawable(null);
            view.setScaleType(scaleType);
            ChatSearch.logFailure("Could not bind media thumbnail", exception);
        }
    }

    /** Loads a round picture. {@link NameIcon} keeps its own default while there is none. */
    static void bindRound(NameIcon image, String url) {
        cancelImage(image);
        image.setImageDrawable(null);
        if (url == null || url.isEmpty()) return;
        try {
            loadImage(image, null, url, 0, 0, true);
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Name icon unavailable", failed);
        }
    }

    /** Runs for every recycled row, so a broken image bridge is logged once and not once per row. */
    private static boolean clearFailureLogged;

    static void cancelImage(ImageView view) {
        try {
            clearImage(view);
        } catch (RuntimeException failed) {
            if (!clearFailureLogged) {
                clearFailureLogged = true;
                ChatFailures.once("Could not clear chat image", failed);
            }
        }
    }

    // Replaced at patch time with the app's room state, navigation, and Glide image bridges.
    static List<?> joined(Object model) { throw new IllegalStateException(); }
    private static List<?> pinned(Object model) { throw new IllegalStateException(); }
    private static Object levels(Object model) { throw new IllegalStateException(); }
    private static Member member(Object summary, Object power) { throw new IllegalStateException(); }
    private static void profile(Object model, String room, String user) { throw new IllegalStateException(); }
    private static void homeConversation(Object screen, String room, String event) { throw new IllegalStateException(); }
    private static void clearImage(ImageView view) { throw new IllegalStateException(); }
    private static void loadImage(ImageView view, Object session, String url, int pixels,
                                  int fallbackResId, boolean circle) { throw new IllegalStateException(); }
}
