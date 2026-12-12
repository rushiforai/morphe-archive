/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.util.SparseArray;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;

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

    /** The conversation a ChatInfo list belongs to. */
    public static final class Chat {
        private final Object builder;
        /** Conversation uid: a user id or {@code group_<id>}. */
        public final String uid;
        /** {@link ChatInfoBridge#chatType}: 1 user, 2 group, 3 OA, 4 My Documents, 6 disbanded group, -1 unknown. */
        public final int type;

        Chat(Object builder, String uid, int type) {
            this.builder = builder;
            this.uid = uid;
            this.type = type;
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
    private static boolean installed;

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
            List<Row> rows = new ArrayList<>();
            for (Feature feature : FEATURES) {
                try {
                    feature.addRows(chat, rows);
                } catch (RuntimeException | LinkageError failure) {
                    ZaxorLog.swallowedOnce(feature.patch(), TAG, "rows of a ChatInfo feature failed", failure);
                }
            }
            if (rows.isEmpty()) return;
            List<Object> built = new ArrayList<>(rows.size());
            for (Row row : rows) {
                Object item = ChatInfoBridge.newRow(row.id, row.icon, row.tintAttr, row.title, row.subtitle,
                    row.switchOn != null, row.switchOn != null && row.switchOn);
                if (item != null) built.add(item);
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
        Feature feature;
        synchronized (BY_ID) {
            feature = BY_ID.get(id);
        }
        if (feature == null) return false;
        try {
            Object conversation = builder == null ? null : ChatInfoBridge.conversation(builder);
            String uid = conversation == null ? null : ChatInfoBridge.conversationId(conversation);
            if (uid == null || uid.isEmpty()) return true;
            Chat chat = new Chat(builder, uid, ChatInfoBridge.chatType(builder));
            if (feature.onClick(id, chat)) ChatInfoBridge.refresh(builder);
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.w(feature.patch(), TAG, "ChatInfo row click failed", failure);
        }
        return true;
    }
}
