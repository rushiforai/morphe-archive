/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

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
}
