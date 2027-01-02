/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloAckPacketPolicy.java
// Java / Android API 26+ / KazeXor read/delivery ACK protocol policy engine for Zalo

package app.zaxor.extension.zalo.chat;

import android.content.Context;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

/**
 * protocol classifier and live-toggle policy engine for Zalo outgoing read/delivery ACK packets.
 *
 * <p>Replaces raw Smali command-ID branching previously duplicated across {@code HideReadReceiptsPatch}
 * and {@code HideDeliveryReceiptsPatch} with a single, unit-tested decision state machine.
 */
public final class ZaloAckPacketPolicy {

    /** Allow the original ACK packet method to execute normally. */
    public static final int ACTION_PASS = 0;

    /** Drop the outgoing delivery ACK packet immediately (early return-void). */
    public static final int ACTION_DROP_DELIVERY = 1;

    /** Suppress the outgoing seen ACK and invoke its completion callback with an empty JSON payload. */
    public static final int ACTION_COMPLETE_SEEN = 2;

    /** Downgrade an outgoing seen ACK to a delivery-only ACK (`isSeen = false`). */
    public static final int ACTION_DOWNGRADE_TO_DELIVERY = 3;

    // Zalo socket command IDs (Zalo 26.12.01 RequestPacket protocol)
    public static final int CMD_DIRECT_DELIVERY_A = 0x66;
    public static final int CMD_DIRECT_DELIVERY_B = 0xca;
    public static final int CMD_GROUP_DELIVERY_A = 0x2781;
    public static final int CMD_GROUP_DELIVERY_B = 0x27e5;
    public static final int CMD_SEEN_ONLY_A = 0x6b;
    public static final int CMD_SEEN_ONLY_B = 0xcb;

    public static final int SUBCMD_DIRECT_DELIVERY = 3;
    public static final int SUBCMD_GROUP_DELIVERY = 0;

    public static final int MSG_TYPE_LIST_ACTION = 42;
    public static final int MSG_TYPE_UNDO = 45;
    public static final int MSG_TYPE_DELETE = 47;
    public static final int MSG_TYPE_SYNC_THEME = 54;

    /** Baked by {@code HideDeliveryReceiptsPatch}: integer {@code mt} field on Zalo's ACK item. */
    private static String bakedMsgTypeField() {
        return "";
    }

    private ZaloAckPacketPolicy() {
    }

    /** Pure protocol classification for outgoing delivery ACK suppression (JVM testable). */
    public static int classifyDeliveryPacket(int cmdId, int subCmd, boolean hideDeliveryEnabled) {
        if (!hideDeliveryEnabled) {
            return ACTION_PASS;
        }
        boolean isDirectDelivery =
                (cmdId == CMD_DIRECT_DELIVERY_A || cmdId == CMD_DIRECT_DELIVERY_B)
                        && subCmd == SUBCMD_DIRECT_DELIVERY;
        boolean isGroupDelivery =
                (cmdId == CMD_GROUP_DELIVERY_A || cmdId == CMD_GROUP_DELIVERY_B)
                        && subCmd == SUBCMD_GROUP_DELIVERY;
        return (isDirectDelivery || isGroupDelivery) ? ACTION_DROP_DELIVERY : ACTION_PASS;
    }

    /** Pure protocol classification for outgoing read-receipt suppression (JVM testable). */
    public static int classifyReadReceiptPacket(
            boolean isSeen,
            int cmdId,
            boolean seenBypassActive,
            boolean hideReadReceiptsEnabled
    ) {
        if (!isSeen || seenBypassActive || !hideReadReceiptsEnabled) {
            return ACTION_PASS;
        }
        if (cmdId == CMD_SEEN_ONLY_A || cmdId == CMD_SEEN_ONLY_B) {
            return ACTION_COMPLETE_SEEN;
        }
        return ACTION_DOWNGRADE_TO_DELIVERY;
    }

    /**
     * Returns true for system/group/control ACK items (e.g. {@code group.delete}, {@code group.leave},
     * {@code group.force.leave.v2}, {@code chat.undo}, {@code chat.delete}) that must still be
     * acknowledged to Zalo's sync queue so the server does not replay them on every app launch.
     */
    public static boolean isNonChatControlMsgType(int msgType) {
        return msgType < 0
                || msgType == MSG_TYPE_LIST_ACTION
                || msgType == MSG_TYPE_UNDO
                || msgType == MSG_TYPE_DELETE
                || msgType == MSG_TYPE_SYNC_THEME;
    }

    /**
     * Filters outgoing delivery ACK items when "Hide delivery receipts" is enabled: drops regular
     * chat message receipts while preserving system/group/control ACKs so disbanded/left group
     * notices and recall/delete events are not replayed on every launch.
     */
    public static List<?> filterDeliveryAckList(Context context, List<?> list, int cmdId, int subCmd) {
        return filterDeliveryAckList(
                list,
                cmdId,
                subCmd,
                ChatOptions.isDeliveryReceiptsHidden(context),
                bakedMsgTypeField()
        );
    }

    static List<?> filterDeliveryAckList(
            List<?> list,
            int cmdId,
            int subCmd,
            boolean hideDeliveryEnabled,
            String msgTypeField
    ) {
        if (classifyDeliveryPacket(cmdId, subCmd, hideDeliveryEnabled) != ACTION_DROP_DELIVERY) {
            return list;
        }
        if (list == null || list.isEmpty() || msgTypeField == null || msgTypeField.isEmpty()) {
            return null;
        }
        ArrayList<Object> kept = null;
        for (int i = 0; i < list.size(); i++) {
            Object item = list.get(i);
            if (item == null) {
                continue;
            }
            Object val = ZaloReflectCache.readField(item, msgTypeField);
            if (val instanceof Integer && isNonChatControlMsgType((Integer) val)) {
                if (kept == null) {
                    kept = new ArrayList<>();
                }
                kept.add(item);
            }
        }
        return (kept == null || kept.isEmpty()) ? null : kept;
    }

    /** Runtime entrypoint invoked by `HideDeliveryReceiptsPatch`. */
    public static boolean shouldDropDeliveryAck(Context context, int cmdId, int subCmd) {
        return classifyDeliveryPacket(cmdId, subCmd, ChatOptions.isDeliveryReceiptsHidden(context))
                == ACTION_DROP_DELIVERY;
    }

    /** Runtime entrypoint invoked by `HideReadReceiptsPatch`. */
    public static int evaluateReadReceipt(Context context, boolean isSeen, int cmdId) {
        if (!isSeen || MarkAsRead.isSeenBypass()) {
            return ACTION_PASS;
        }
        return classifyReadReceiptPacket(
                true,
                cmdId,
                false,
                ChatOptions.isReadReceiptsHidden(context)
        );
    }

    /** Allocates a fresh empty JSON payload for locally completed seen ACK callbacks. */
    public static JSONObject emptyAckPayload() {
        return new JSONObject();
    }
}
