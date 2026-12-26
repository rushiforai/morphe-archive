/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.util.SparseArray;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Extra rows in a conversation's ChatInfo ("Options" / right menu) list, shared by every feature that
 * adds one. One hook adds the rows right after Zalo builds the list (legacy and v2 menus, users,
 * groups, OA, My Documents alike) and one hook routes clicks by row id before Zalo's own handler.
 *
 * <p>Features register from {@link #installFeatures}, whose body each feature patch fills with a call
 * to its {@code registerChatInfoRows()}; a feature whose patch is not applied is never registered.
 */
public final class ChatInfoRows {
    private ChatInfoRows() { }

    private static final String TAG = "ChatInfoRows";
    /** The Mute @All row id (owned by {@link MuteMentionAll}); feature rows go below it. */
    private static final int MUTE_MENTION_ALL_ROW_ID = 0x4e7b;

    /** A feature contributing rows. Ids must be unique; native ids stay below 100. */
    public interface Feature {
        /** The patch logs are attributed to. */
        Patch patch();

        /** Row ids this feature handles clicks for. */
        int[] ids();

        /** Adds this feature's rows for {@code chat}. Runs on Zalo's list builder thread; must not block long. */
        void addRows(Chat chat, List<Row> rows);

        /** Click on one of {@link #ids()} (main thread). Return true to rebuild the list afterwards. */
        boolean onClick(int id, Chat chat);
    }

    /** A setting mutation which requires the exact row, presenter, conversation and account. */
    public interface OriginBoundFeature extends Feature { }

    /** The conversation a ChatInfo list belongs to. */
    public static final class Chat {
        private final Object builder;
        /** Conversation uid: a user id or {@code group_<id>}. */
        public final String uid;
        /** {@link ChatInfoBridge#chatType}: 1 user, 2 group, 3 OA, 4 My Documents, 6 disbanded group, -1 unknown. */
        public final int type;
        final String account;
        private final WeakReference<Object> originConversation;

        Chat(Object builder, String uid, int type) {
            this(builder, uid, type, null, null);
        }

        private Chat(Object builder, String uid, int type, String account, Object originConversation) {
            this.builder = builder;
            this.uid = uid;
            this.type = type;
            this.account = account;
            this.originConversation = new WeakReference<>(originConversation);
        }

        public String originatingAccount() { return account; }

        /** Revalidate an asynchronous confirmation against its original bound conversation. */
        public boolean stillOwnsOrigin(Patch patch) {
            if (account == null || !account.equals(ZaloEnv.currentAccount(patch))) return false;
            try {
                Object origin = originConversation.get();
                return origin != null && conversation() == origin && uid.equals(ChatInfoBridge.conversationId(origin));
            } catch (RuntimeException | LinkageError failure) {
                return false;
            }
        }

        /** Zalo's conversation object ({@code Conversation}), or null. */
        Object conversation() {
            return ChatInfoBridge.conversation(builder);
        }

        /** Rebuilds the ChatInfo list (any thread; Zalo posts the rebuild). */
        public void refresh() {
            try {
                ChatInfoBridge.refresh(builder);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.swallowedOnce(Patch.CORE, TAG, "ChatInfo refresh failed", failure);
            }
        }

        /** Zalo's display name for the conversation (alias-aware for users), or null. */
        public String name() {
            try {
                Object conversation = ChatInfoBridge.conversation(builder);
                return conversation == null ? null : ChatInfoBridge.conversationName(conversation);
            } catch (RuntimeException | LinkageError failure) {
                ZaxorLog.swallowedOnce(Patch.CORE, TAG, "conversation name unavailable", failure);
                return null;
            }
        }
    }

    /** One row; {@code switchOn} null means no switch. Icon and tint attribute are resource ids (0 for none). */
    public static final class Row {
        final int id;
        final int icon;
        final int tintAttr;
        final String title;
        final String subtitle;
        final Boolean switchOn;

        public Row(int id, int icon, int tintAttr, String title, String subtitle, Boolean switchOn) {
            this.id = id;
            this.icon = icon;
            this.tintAttr = tintAttr;
            this.title = title;
            this.subtitle = subtitle == null ? "" : subtitle;
            this.switchOn = switchOn;
        }
    }

    private static final List<Feature> FEATURES = new CopyOnWriteArrayList<>();
    private static final SparseArray<Feature> BY_ID = new SparseArray<>();
    private static final int MAX_BOUND_ROWS = 128;
    private static final List<RowOrigin> ORIGINS = new ArrayList<>();
    private static boolean installed;

    static final class RowOrigin {
        final WeakReference<Object> row;
        private final WeakReference<Object> builder;
        private final WeakReference<Object> conversation;
        private final int id;
        final String account;
        private final String uid;

        RowOrigin(Object row, Object builder, Object conversation, int id, String account, String uid) {
            this.row = new WeakReference<>(row);
            this.builder = new WeakReference<>(builder);
            this.conversation = new WeakReference<>(conversation);
            this.id = id;
            this.account = account;
            this.uid = uid;
        }

        boolean replaces(RowOrigin previous) {
            Object owner = builder.get();
            return owner != null && owner == previous.builder.get() && id == previous.id;
        }

        boolean matches(Object item, Object currentBuilder, Object currentConversation,
                String currentAccount, String currentUid) {
            return item != null && row.get() == item && currentBuilder != null && builder.get() == currentBuilder &&
                currentConversation != null && conversation.get() == currentConversation &&
                account != null && !account.isEmpty() && account.equals(currentAccount) &&
                uid != null && !uid.isEmpty() && uid.equals(currentUid);
        }
    }

    private static boolean rememberOrigin(RowOrigin origin) {
        synchronized (ORIGINS) {
            ORIGINS.removeIf(current -> current.row.get() == null || origin.replaces(current));
            if (ORIGINS.size() >= MAX_BOUND_ROWS) return false;
            ORIGINS.add(origin);
            return true;
        }
    }

    private static RowOrigin takeOrigin(Object item) {
        synchronized (ORIGINS) {
            for (int i = ORIGINS.size() - 1; i >= 0; i--) {
                Object row = ORIGINS.get(i).row.get();
                if (row == item) return ORIGINS.remove(i);
                if (row == null) ORIGINS.remove(i);
            }
            return null;
        }
    }

    private static Feature featureForId(int id) {
        synchronized (BY_ID) {
            return BY_ID.get(id);
        }
    }

    /** Called once from {@link #installFeatures} by each feature. */
    public static void register(Feature feature) {
        if (feature == null) return;
        synchronized (BY_ID) {
            for (int id : feature.ids()) BY_ID.put(id, feature);
        }
        FEATURES.add(feature);
    }

    /** Placeholder the patches fill with one {@code registerChatInfoRows()} call per applied feature. */
    static void installFeatures() {
    }

    private static void ensureInstalled() {
        synchronized (ChatInfoRows.class) {
            if (installed) return;
            installed = true;
        }
        try {
            ChatUidInspector.registerChatInfoRows();
            installFeatures();
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.e(Patch.CORE, TAG, "ChatInfo row features failed to register", failure);
        }
    }

    /**
     * Hook right after Zalo copied the builder's rows into the list it is about to show (background
     * thread). Inserts every feature's rows directly under the action strip (after a Mute @All row there),
     * or at the end when the menu has no strip, and keeps the builder's scroll-to index on the same row.
     */
    @SuppressWarnings("unchecked")
    public static void addRows(Object builder, ArrayList<?> list, String uid) {
        try {
            ensureInstalled();
            if (FEATURES.isEmpty() || builder == null || list == null || uid == null || uid.isEmpty()) return;
            Chat chat = new Chat(builder, uid, ChatInfoBridge.chatType(builder));
            Chat boundChat = null;
            Object originalConversation = null;
            List<Row> rows = new ArrayList<>();
            for (Feature feature : FEATURES) {
                try {
                    if (feature instanceof OriginBoundFeature) {
                        if (boundChat == null) {
                            Object conversation = chat.conversation();
                            String account = ZaloEnv.currentAccount(feature.patch());
                            if (account == null || account.isEmpty() || conversation == null ||
                                    !uid.equals(ChatInfoBridge.conversationId(conversation))) continue;
                            originalConversation = conversation;
                            boundChat = new Chat(builder, uid, chat.type, account, conversation);
                        }
                        feature.addRows(boundChat, rows);
                    } else {
                        feature.addRows(chat, rows);
                    }
                } catch (RuntimeException | LinkageError failure) {
                    ZaxorLog.swallowedOnce(feature.patch(), TAG, "rows of a ChatInfo feature failed", failure);
                }
            }
            if (rows.isEmpty()) return;
            List<Object> built = new ArrayList<>(rows.size());
            for (Row row : rows) {
                Object item = ChatInfoBridge.newRow(row.id, row.icon, row.tintAttr, row.title, row.subtitle,
                    row.switchOn != null, row.switchOn != null && row.switchOn);
                if (item == null) continue;
                Feature owner = featureForId(row.id);
                if (owner instanceof OriginBoundFeature) {
                    if (boundChat == null || chat.conversation() != originalConversation ||
                            !uid.equals(ChatInfoBridge.conversationId(originalConversation)) ||
                            !boundChat.account.equals(ZaloEnv.currentAccount(owner.patch())) ||
                            !rememberOrigin(new RowOrigin(item, builder, originalConversation, row.id,
                                boundChat.account, uid))) {
                        continue;
                    }
                }
                built.add(item);
            }
            if (built.isEmpty()) return;
            int index = insertIndex(list);
            ((ArrayList<Object>) list).addAll(index, built);
            int scroll = ChatInfoBridge.scrollIndex(builder);
            if (scroll >= index) ChatInfoBridge.setScrollIndex(builder, scroll + built.size());
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "unable to add ChatInfo rows", failure);
        }
    }

    private static int insertIndex(List<?> list) {
        for (int index = 0; index < list.size(); index++) {
            if (!ChatInfoBridge.isStrip(list.get(index))) continue;
            int after = index + 1;
            while (after < list.size() && ChatInfoBridge.optionId(list.get(after)) == MUTE_MENTION_ALL_ROW_ID) after++;
            return after;
        }
        return list.size();
    }

    /**
     * Hook before Zalo's ChatInfo click handler ({@code fc1.M(a04)}), main thread. Returns true when the
     * clicked row belongs to a feature (Zalo's handler is then skipped); false keeps native handling.
     */
    public static boolean handleClick(Object builder, Object item) {
        int id;
        try {
            ensureInstalled();
            if (FEATURES.isEmpty() || item == null) return false;
            id = ChatInfoBridge.optionId(item);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CORE, TAG, "ChatInfo option id unavailable", failure);
            return false;
        }
        Feature feature = featureForId(id);
        if (feature == null) return false;
        try {
            Object conversation = builder == null ? null : ChatInfoBridge.conversation(builder);
            String uid = conversation == null ? null : ChatInfoBridge.conversationId(conversation);
            if (uid == null || uid.isEmpty()) return true;
            String account = null;
            if (feature instanceof OriginBoundFeature) {
                RowOrigin origin = takeOrigin(item);
                if (origin == null || !origin.matches(item, builder, conversation,
                        ZaloEnv.currentAccount(feature.patch()), uid)) return true;
                account = origin.account;
            }
            Chat chat = new Chat(builder, uid, ChatInfoBridge.chatType(builder), account,
                account == null ? null : conversation);
            if (feature.onClick(id, chat)) ChatInfoBridge.refresh(builder);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.w(feature.patch(), TAG, "ChatInfo row click failed", failure);
        }
        return true;
    }
}
