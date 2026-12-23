/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.view.View;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The bar under a message Keep edit history has earlier versions of: View 2 edits, in the place and
 * look of Telegram's own comments bar, opening {@link EditHistory}. A bubble that shows Telegram's own
 * bar keeps that one, and the history stays in the message's menu.
 *
 * <p>Telegram lays the bar out, draws it and takes its taps. The patch only answers whether a bubble
 * has one, what it says and what a tap does. Everything here runs on the main thread.
 */
public final class EditBar {
    private EditBar() {}

    /** Telegram's Replies chat, whose bubbles have a bar of their own. */
    private static final long REPLIES = 1271266957L;

    /** The bubbles showing the bar, with how many edits each one says. */
    private static final Map<Object, Integer> SHOWING = Collections.synchronizedMap(new WeakHashMap<>());

    /** The bubbles laid out since the switch went on, so one on screen can be laid out again when its message is edited. */
    private static final Map<Object, Boolean> LAID_OUT = Collections.synchronizedMap(new WeakHashMap<>());

    /** What the bubble whose text Telegram is about to pick says, 0 for Telegram's own. */
    private static int asked;

    /** What a bubble shows, read by name from Telegram's cell. A test stands in for it. */
    interface Cells {
        /** The account, chat and ID of each message in the bubble. */
        List<long[]> messages(Object cell) throws Exception;

        /** Telegram's message objects behind them. */
        List<Object> objects(Object cell) throws Exception;

        /** Whether the bubble's taps go to a chat screen, the one place the bar opens anything. */
        default boolean opens(Object cell) { return chatOpens(cell); }
    }

    static Cells cells = new Telegram();

    /**
     * Asked as a bubble works out whether it has Telegram's comments bar.
     *
     * @param discussion whether the channel has comments
     * @param linked whether this post is one with comments
     * @return non-zero to give it the bar
     */
    public static int offered(Object cell, int discussion, int linked) {
        try {
            KeepEdits.sweepWhenDue();
            SHOWING.remove(cell);
            if (!KeepEdits.on() || discussion != 0 && linked != 0 || !cells.opens(cell)) return 0;
            LAID_OUT.put(cell, Boolean.TRUE);
            int edits = 0;
            for (long[] message : cells.messages(cell)) {
                if (message[1] == REPLIES) return 0;
                edits += KeepEdits.earlier(message[0], message[1], message[2]).size();
            }
            if (edits == 0) return 0;
            SHOWING.put(cell, edits);
            return 1;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "edit history bar", failure);
            return 0;
        }
    }

    /** Asked for the number of comments the bar shows, before its text is picked: none on a bar of ours. */
    public static int count(Object cell, int comments) {
        Integer edits = SHOWING.get(cell);
        asked = edits == null ? 0 : edits;
        return edits == null ? comments : 0;
    }

    /** Asked for the text of a bar without comments. */
    public static String label(String stock) {
        int edits = asked;
        asked = 0;
        return edits == 0 ? stock : L10n.quantity(edits, "View %1$d edit", "View %1$d edits", edits);
    }

    /** Asked first when the bar is tapped. @return non-zero when the tap was ours */
    public static int pressed(Object cell) {
        if (!SHOWING.containsKey(cell)) return 0;
        try {
            EditHistory.open(((View) cell).getContext(), cells.messages(cell));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "opening edit history", failure);
        }
        return 1;
    }

    /** Lays the message's bubble out again when it's on screen, now that it has a version to show. */
    static void kept(KeepEdits.Source source, long owner, long dialog, int id) {
        Utils.runOnMainThread(() -> {
            try {
                List<Object> bubbles;
                synchronized (LAID_OUT) {
                    bubbles = new ArrayList<>(LAID_OUT.keySet());
                }
                for (Object cell : bubbles) {
                    if (!shows(cell, owner, dialog, id)) continue;
                    source.redraw(dialog, new ArrayList<>(cells.objects(cell)));
                    return;
                }
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "edit history bar", failure);
            }
        });
    }

    private static boolean shows(Object cell, long owner, long dialog, int id) throws Exception {
        if (!((View) cell).isAttachedToWindow()) return false;
        for (long[] message : cells.messages(cell)) if (message[0] == owner && message[1] == dialog && message[2] == id) return true;
        return false;
    }

    /** {@link Cells#opens} of Telegram's own bubble. Replaced when patching. */
    public static boolean chatOpens(Object cell) { return false; }

    static void forgetForTests() {
        SHOWING.clear();
        LAID_OUT.clear();
        asked = 0;
    }

    /** Telegram's own cell: an album's bubbles each know the whole album. */
    private static final class Telegram implements Cells {
        @Override public List<long[]> messages(Object cell) throws Exception {
            List<long[]> keys = new ArrayList<>();
            for (Object message : objects(cell)) keys.add(KeepDeletedBridge.keyOf(message));
            return keys;
        }

        @Override public List<Object> objects(Object cell) throws Exception {
            Object group = HostNames.method(cell.getClass(), "getCurrentMessagesGroup").invoke(cell);
            List<?> album = group == null ? null : (List<?>) HostNames.field(group.getClass(), "messages").get(group);
            if (album != null && !album.isEmpty()) return new ArrayList<>(album);
            Object message = HostNames.method(cell.getClass(), "getMessageObject").invoke(cell);
            return message == null ? Collections.emptyList() : Collections.singletonList(message);
        }
    }
}
