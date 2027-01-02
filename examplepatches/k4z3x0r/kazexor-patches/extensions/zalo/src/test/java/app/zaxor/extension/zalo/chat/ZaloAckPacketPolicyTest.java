/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public final class ZaloAckPacketPolicyTest {

    @Test
    public void deliveryClassificationMatchesDirectAndGroupCommands() {
        assertEquals(
                ZaloAckPacketPolicy.ACTION_DROP_DELIVERY,
                ZaloAckPacketPolicy.classifyDeliveryPacket(
                        ZaloAckPacketPolicy.CMD_DIRECT_DELIVERY_A,
                        ZaloAckPacketPolicy.SUBCMD_DIRECT_DELIVERY,
                        true));
        assertEquals(
                ZaloAckPacketPolicy.ACTION_DROP_DELIVERY,
                ZaloAckPacketPolicy.classifyDeliveryPacket(
                        ZaloAckPacketPolicy.CMD_DIRECT_DELIVERY_B,
                        ZaloAckPacketPolicy.SUBCMD_DIRECT_DELIVERY,
                        true));
        assertEquals(
                ZaloAckPacketPolicy.ACTION_DROP_DELIVERY,
                ZaloAckPacketPolicy.classifyDeliveryPacket(
                        ZaloAckPacketPolicy.CMD_GROUP_DELIVERY_A,
                        ZaloAckPacketPolicy.SUBCMD_GROUP_DELIVERY,
                        true));
        assertEquals(
                ZaloAckPacketPolicy.ACTION_DROP_DELIVERY,
                ZaloAckPacketPolicy.classifyDeliveryPacket(
                        ZaloAckPacketPolicy.CMD_GROUP_DELIVERY_B,
                        ZaloAckPacketPolicy.SUBCMD_GROUP_DELIVERY,
                        true));

        // Mismatched subCmd or toggle OFF must pass through untouched
        assertEquals(
                ZaloAckPacketPolicy.ACTION_PASS,
                ZaloAckPacketPolicy.classifyDeliveryPacket(ZaloAckPacketPolicy.CMD_DIRECT_DELIVERY_A, 0, true));
        assertEquals(
                ZaloAckPacketPolicy.ACTION_PASS,
                ZaloAckPacketPolicy.classifyDeliveryPacket(ZaloAckPacketPolicy.CMD_GROUP_DELIVERY_A, 3, true));
        assertEquals(
                ZaloAckPacketPolicy.ACTION_PASS,
                ZaloAckPacketPolicy.classifyDeliveryPacket(
                        ZaloAckPacketPolicy.CMD_DIRECT_DELIVERY_A,
                        ZaloAckPacketPolicy.SUBCMD_DIRECT_DELIVERY,
                        false));
    }

    @Test
    public void readReceiptClassificationHandlesBypassSeenOnlyAndDowngrade() {
        assertEquals(
                ZaloAckPacketPolicy.ACTION_COMPLETE_SEEN,
                ZaloAckPacketPolicy.classifyReadReceiptPacket(true, ZaloAckPacketPolicy.CMD_SEEN_ONLY_A, false, true));
        assertEquals(
                ZaloAckPacketPolicy.ACTION_COMPLETE_SEEN,
                ZaloAckPacketPolicy.classifyReadReceiptPacket(true, ZaloAckPacketPolicy.CMD_SEEN_ONLY_B, false, true));
        assertEquals(
                ZaloAckPacketPolicy.ACTION_DOWNGRADE_TO_DELIVERY,
                ZaloAckPacketPolicy.classifyReadReceiptPacket(true, ZaloAckPacketPolicy.CMD_DIRECT_DELIVERY_A, false, true));

        // Manual "Mark as read" bypass, non-seen packets, or setting OFF always pass through
        assertEquals(
                ZaloAckPacketPolicy.ACTION_PASS,
                ZaloAckPacketPolicy.classifyReadReceiptPacket(true, ZaloAckPacketPolicy.CMD_SEEN_ONLY_A, true, true));
        assertEquals(
                ZaloAckPacketPolicy.ACTION_PASS,
                ZaloAckPacketPolicy.classifyReadReceiptPacket(false, ZaloAckPacketPolicy.CMD_SEEN_ONLY_A, false, true));
        assertEquals(
                ZaloAckPacketPolicy.ACTION_PASS,
                ZaloAckPacketPolicy.classifyReadReceiptPacket(true, ZaloAckPacketPolicy.CMD_SEEN_ONLY_A, false, false));
    }

    private static final class FakeAckItem {
        @SuppressWarnings("unused")
        final int mt;

        FakeAckItem(int mt) {
            this.mt = mt;
        }
    }

    @Test
    public void filterDeliveryAckListPreservesGroupAndControlEventsWhileDroppingChatReceipts() {
        assertTrue(ZaloAckPacketPolicy.isNonChatControlMsgType(-1));
        assertTrue(ZaloAckPacketPolicy.isNonChatControlMsgType(ZaloAckPacketPolicy.MSG_TYPE_UNDO));
        assertTrue(ZaloAckPacketPolicy.isNonChatControlMsgType(ZaloAckPacketPolicy.MSG_TYPE_DELETE));
        assertFalse(ZaloAckPacketPolicy.isNonChatControlMsgType(1));
        assertFalse(ZaloAckPacketPolicy.isNonChatControlMsgType(32));

        FakeAckItem textMsg = new FakeAckItem(1);
        FakeAckItem photoMsg = new FakeAckItem(32);
        FakeAckItem groupEvent = new FakeAckItem(-1);
        FakeAckItem undoEvent = new FakeAckItem(ZaloAckPacketPolicy.MSG_TYPE_UNDO);

        // Toggle OFF passes original list untouched
        List<FakeAckItem> mixed = Arrays.asList(textMsg, groupEvent, photoMsg, undoEvent);
        assertSame(
                mixed,
                ZaloAckPacketPolicy.filterDeliveryAckList(
                        mixed,
                        ZaloAckPacketPolicy.CMD_GROUP_DELIVERY_A,
                        ZaloAckPacketPolicy.SUBCMD_GROUP_DELIVERY,
                        false,
                        "mt"));

        // Regular chat messages only -> dropped (returns null)
        assertNull(
                ZaloAckPacketPolicy.filterDeliveryAckList(
                        Arrays.asList(textMsg, photoMsg),
                        ZaloAckPacketPolicy.CMD_GROUP_DELIVERY_A,
                        ZaloAckPacketPolicy.SUBCMD_GROUP_DELIVERY,
                        true,
                        "mt"));

        // Mixed list -> only group/control events are kept for server ACK
        List<?> filtered = ZaloAckPacketPolicy.filterDeliveryAckList(
                mixed,
                ZaloAckPacketPolicy.CMD_GROUP_DELIVERY_A,
                ZaloAckPacketPolicy.SUBCMD_GROUP_DELIVERY,
                true,
                "mt");
        assertEquals(Arrays.asList(groupEvent, undoEvent), filtered);

        // Unbaked field fails closed when hiding delivery receipts
        assertNull(
                ZaloAckPacketPolicy.filterDeliveryAckList(
                        Collections.singletonList(groupEvent),
                        ZaloAckPacketPolicy.CMD_DIRECT_DELIVERY_A,
                        ZaloAckPacketPolicy.SUBCMD_DIRECT_DELIVERY,
                        true,
                        ""));
    }
}
