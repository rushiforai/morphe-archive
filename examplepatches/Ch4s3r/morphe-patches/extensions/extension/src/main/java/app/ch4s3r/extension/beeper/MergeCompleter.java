package app.ch4s3r.extension.beeper;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class MergeCompleter {
    private static final String LOG_TAG = "MergeCompleter";
    private static final String DATABASE_NAME = "beeper-db";
    private static final String SIGNAL_ROOM_MARKER = "-signal.";
    private static final long SWEEP_INTERVAL_MILLIS = 4000L;

    private static final AtomicBoolean watcherStarted = new AtomicBoolean(false);

    private MergeCompleter() {
    }

    public static void startMergeWatcher(Context context) {
        if (!watcherStarted.compareAndSet(false, true)) {
            return;
        }
        final Context applicationContext = context.getApplicationContext();
        Thread watcher = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(SWEEP_INTERVAL_MILLIS);
                    completePendingMerges(applicationContext);
                } catch (InterruptedException interrupted) {
                    return;
                } catch (Throwable error) {
                    Log.w(LOG_TAG, "Merge sweep failed", error);
                }
            }
        }, "beeper-merge-completer");
        watcher.setDaemon(true);
        watcher.start();
    }

    private static void completePendingMerges(Context context) {
        File databaseFile = context.getDatabasePath(DATABASE_NAME);
        if (!databaseFile.exists()) {
            return;
        }
        SQLiteDatabase database =
                SQLiteDatabase.openDatabase(databaseFile.getPath(), null, SQLiteDatabase.OPEN_READWRITE);
        try {
            for (String unionRoomId : unionRoomIdsNeedingAttention(database)) {
                enforceMergedDisplay(database, unionRoomId);
            }
        } finally {
            database.close();
        }
    }

    private static List<String> unionRoomIdsNeedingAttention(SQLiteDatabase database) {
        Set<String> unionRoomIds = new LinkedHashSet<>();
        addRows(database, "SELECT roomId FROM RoomUnion WHERE dormant = 1", unionRoomIds);
        addRows(
                database,
                "SELECT spaceRoomId FROM Chat WHERE spaceRoomId LIKE '!%:beeper.local' "
                        + "GROUP BY spaceRoomId HAVING COUNT(*) >= 2",
                unionRoomIds);
        return new ArrayList<>(unionRoomIds);
    }

    private static void addRows(SQLiteDatabase database, String sql, Set<String> target) {
        Cursor cursor = database.rawQuery(sql, null);
        try {
            while (cursor.moveToNext()) {
                String value = cursor.getString(0);
                if (value != null) {
                    target.add(value);
                }
            }
        } finally {
            cursor.close();
        }
    }

    private static void enforceMergedDisplay(SQLiteDatabase database, String unionRoomId) {
        Map<String, MemberChat> membersByRoom = memberChats(database, unionRoomId);
        if (membersByRoom.size() < 2) {
            return;
        }
        String primaryRoomId = selectPrimaryRoom(new ArrayList<>(membersByRoom.keySet()));
        long primaryChatId = membersByRoom.get(primaryRoomId).chatId;
        boolean unionMissing = !unionRowExists(database, unionRoomId);
        boolean dormant = !unionMissing && isUnionDormant(database, unionRoomId);
        boolean spaceChildrenMissing = !allMembersLinked(database, unionRoomId, membersByRoom.keySet());
        if (!unionMissing
                && !spaceChildrenMissing
                && !needsCorrection(dormant, membersByRoom, primaryRoomId, primaryChatId)) {
            return;
        }

        database.beginTransaction();
        try {
            database.execSQL(
                    "INSERT OR IGNORE INTO RoomUnion (roomId, deriveDmSenderNamesEnabled, dormant) "
                            + "VALUES (?, 0, 0)",
                    new Object[] {unionRoomId});
            database.execSQL(
                    "UPDATE RoomUnion SET dormant = 0 WHERE roomId = ?",
                    new Object[] {unionRoomId});
            for (MemberChat member : membersByRoom.values()) {
                boolean isPrimary = member.roomId.equals(primaryRoomId);
                database.execSQL(
                        "INSERT OR IGNORE INTO MatrixSpaceChild "
                                + "(parentRoomId, childRoomId, \"order\", suggested, via, isDeleted, isLocalEcho) "
                                + "VALUES (?, ?, '', 0, '[\"beeper.com\"]', 0, 0)",
                        new Object[] {unionRoomId, member.roomId});
                database.execSQL(
                        "UPDATE MatrixSpaceChild SET isDeleted = 0 "
                                + "WHERE parentRoomId = ? AND childRoomId = ?",
                        new Object[] {unionRoomId, member.roomId});
                database.execSQL(
                        "UPDATE Chat SET spaceRoomId = ? WHERE id = ?",
                        new Object[] {unionRoomId, member.chatId});
                database.execSQL(
                        "UPDATE ChatPreview SET isMergedChat = 1, hideFromInbox = ? WHERE chatId = ?",
                        new Object[] {isPrimary ? 0 : 1, member.chatId});
                database.execSQL(
                        "UPDATE Rooms SET relatedChatId = ? WHERE roomId = ?",
                        new Object[] {primaryChatId, member.roomId});
            }
            database.setTransactionSuccessful();
            Log.i(LOG_TAG, "Enforced merged display for union " + unionRoomId
                    + " with primary " + primaryRoomId + " over " + membersByRoom.size() + " chats");
        } finally {
            database.endTransaction();
        }
    }

    private static boolean unionRowExists(SQLiteDatabase database, String unionRoomId) {
        Cursor cursor = database.rawQuery(
                "SELECT 1 FROM RoomUnion WHERE roomId = ?", new String[] {unionRoomId});
        try {
            return cursor.moveToNext();
        } finally {
            cursor.close();
        }
    }

    private static boolean allMembersLinked(
            SQLiteDatabase database, String unionRoomId, Set<String> memberRoomIds) {
        for (String memberRoomId : memberRoomIds) {
            Cursor cursor = database.rawQuery(
                    "SELECT 1 FROM MatrixSpaceChild "
                            + "WHERE parentRoomId = ? AND childRoomId = ? AND isDeleted = 0",
                    new String[] {unionRoomId, memberRoomId});
            try {
                if (!cursor.moveToNext()) {
                    return false;
                }
            } finally {
                cursor.close();
            }
        }
        return true;
    }

    static boolean needsCorrection(
            boolean dormant,
            Map<String, MemberChat> membersByRoom,
            String primaryRoomId,
            long primaryChatId) {
        if (dormant) {
            return true;
        }
        for (MemberChat member : membersByRoom.values()) {
            boolean isPrimary = member.roomId.equals(primaryRoomId);
            int expectedHidden = isPrimary ? 0 : 1;
            if (member.hiddenFromInbox != expectedHidden
                    || member.isMergedChat != 1
                    || member.relatedChatId != primaryChatId) {
                return true;
            }
        }
        return false;
    }

    private static Map<String, MemberChat> memberChats(SQLiteDatabase database, String unionRoomId) {
        Map<String, MemberChat> membersByRoom = new LinkedHashMap<>();
        String relatedChatIdColumn =
                ", (SELECT r.relatedChatId FROM Rooms r WHERE r.roomId = c.outgoingRoomId) ";
        collectMembers(
                database,
                "SELECT c.outgoingRoomId, c.id, cp.hideFromInbox, cp.isMergedChat" + relatedChatIdColumn
                        + "FROM Chat c JOIN ChatPreview cp ON cp.chatId = c.id WHERE c.spaceRoomId = ?",
                new String[] {unionRoomId},
                membersByRoom);
        collectMembers(
                database,
                "SELECT c.outgoingRoomId, c.id, cp.hideFromInbox, cp.isMergedChat" + relatedChatIdColumn
                        + "FROM Chat c JOIN ChatPreview cp ON cp.chatId = c.id "
                        + "WHERE c.outgoingRoomId IN "
                        + "(SELECT childRoomId FROM MatrixSpaceChild WHERE parentRoomId = ? AND isDeleted = 0)",
                new String[] {unionRoomId},
                membersByRoom);
        return membersByRoom;
    }

    private static void collectMembers(
            SQLiteDatabase database, String sql, String[] args, Map<String, MemberChat> target) {
        Cursor cursor = database.rawQuery(sql, args);
        try {
            while (cursor.moveToNext()) {
                String roomId = cursor.getString(0);
                if (roomId == null || target.containsKey(roomId)) {
                    continue;
                }
                long relatedChatId = cursor.isNull(4) ? UNSET_RELATED_CHAT_ID : cursor.getLong(4);
                target.put(
                        roomId,
                        new MemberChat(
                                roomId, cursor.getLong(1), cursor.getInt(2), cursor.getInt(3), relatedChatId));
            }
        } finally {
            cursor.close();
        }
    }

    private static boolean isUnionDormant(SQLiteDatabase database, String unionRoomId) {
        Cursor cursor = database.rawQuery(
                "SELECT dormant FROM RoomUnion WHERE roomId = ?", new String[] {unionRoomId});
        try {
            return cursor.moveToNext() && cursor.getInt(0) == 1;
        } finally {
            cursor.close();
        }
    }

    static String selectPrimaryRoom(List<String> childRoomIds) {
        for (String childRoomId : childRoomIds) {
            if (childRoomId.contains(SIGNAL_ROOM_MARKER)) {
                return childRoomId;
            }
        }
        return childRoomIds.get(0);
    }

    static final long UNSET_RELATED_CHAT_ID = -1L;

    static final class MemberChat {
        final String roomId;
        final long chatId;
        final int hiddenFromInbox;
        final int isMergedChat;
        final long relatedChatId;

        MemberChat(String roomId, long chatId, int hiddenFromInbox, int isMergedChat, long relatedChatId) {
            this.roomId = roomId;
            this.chatId = chatId;
            this.hiddenFromInbox = hiddenFromInbox;
            this.isMergedChat = isMergedChat;
            this.relatedChatId = relatedChatId;
        }
    }
}
