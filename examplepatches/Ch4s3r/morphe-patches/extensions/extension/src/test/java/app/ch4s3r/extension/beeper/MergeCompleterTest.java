package app.ch4s3r.extension.beeper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Test;

public final class MergeCompleterTest {
    private static final String SIGNAL_ROOM =
            "!abc:ba_rjuUPCz1DkVJUnGLZaF40sDzeiE.local-signal.localhost";
    private static final String WHATSAPP_ROOM =
            "!def:ba_UFLTgU3ColitrB2VB32q2EGl9i8.local-whatsapp.localhost";
    private static final long PRIMARY_CHAT_ID = 10L;
    private static final long SECONDARY_CHAT_ID = 11L;

    @Test
    public void picks_the_signal_room_as_the_active_primary_when_present() {
        assertEquals(SIGNAL_ROOM, MergeCompleter.selectPrimaryRoom(Arrays.asList(WHATSAPP_ROOM, SIGNAL_ROOM)));
    }

    @Test
    public void picks_the_signal_room_regardless_of_order() {
        assertEquals(SIGNAL_ROOM, MergeCompleter.selectPrimaryRoom(Arrays.asList(SIGNAL_ROOM, WHATSAPP_ROOM)));
    }

    @Test
    public void falls_back_to_the_first_room_when_no_signal_room_is_merged() {
        String telegramRoom = "!ghi:ba_telegram.local-telegram.localhost";
        assertEquals(WHATSAPP_ROOM, MergeCompleter.selectPrimaryRoom(Arrays.asList(WHATSAPP_ROOM, telegramRoom)));
    }

    @Test
    public void returns_the_only_room_for_a_single_member_list() {
        assertEquals(SIGNAL_ROOM, MergeCompleter.selectPrimaryRoom(Collections.singletonList(SIGNAL_ROOM)));
    }

    @Test
    public void leaves_a_fully_merged_union_untouched_when_both_rooms_feed_the_primary_chat() {
        Map<String, MergeCompleter.MemberChat> members = fullyMerged();
        assertFalse(MergeCompleter.needsCorrection(false, members, SIGNAL_ROOM, PRIMARY_CHAT_ID));
    }

    @Test
    public void re_hides_a_secondary_that_beeper_made_visible_again_after_promotion() {
        Map<String, MergeCompleter.MemberChat> members = new LinkedHashMap<>();
        members.put(SIGNAL_ROOM, member(SIGNAL_ROOM, PRIMARY_CHAT_ID, 0, 1, PRIMARY_CHAT_ID));
        members.put(WHATSAPP_ROOM, member(WHATSAPP_ROOM, SECONDARY_CHAT_ID, 0, 1, PRIMARY_CHAT_ID));
        assertTrue(MergeCompleter.needsCorrection(false, members, SIGNAL_ROOM, PRIMARY_CHAT_ID));
    }

    @Test
    public void corrects_a_still_dormant_union_even_when_display_already_looks_right() {
        Map<String, MergeCompleter.MemberChat> members = fullyMerged();
        assertTrue(MergeCompleter.needsCorrection(true, members, SIGNAL_ROOM, PRIMARY_CHAT_ID));
    }

    @Test
    public void merges_the_timeline_when_a_secondary_room_still_feeds_its_own_chat() {
        Map<String, MergeCompleter.MemberChat> members = new LinkedHashMap<>();
        members.put(SIGNAL_ROOM, member(SIGNAL_ROOM, PRIMARY_CHAT_ID, 0, 1, PRIMARY_CHAT_ID));
        members.put(WHATSAPP_ROOM, member(WHATSAPP_ROOM, SECONDARY_CHAT_ID, 1, 1, SECONDARY_CHAT_ID));
        assertTrue(MergeCompleter.needsCorrection(false, members, SIGNAL_ROOM, PRIMARY_CHAT_ID));
    }

    private static Map<String, MergeCompleter.MemberChat> fullyMerged() {
        Map<String, MergeCompleter.MemberChat> members = new LinkedHashMap<>();
        members.put(SIGNAL_ROOM, member(SIGNAL_ROOM, PRIMARY_CHAT_ID, 0, 1, PRIMARY_CHAT_ID));
        members.put(WHATSAPP_ROOM, member(WHATSAPP_ROOM, SECONDARY_CHAT_ID, 1, 1, PRIMARY_CHAT_ID));
        return members;
    }

    private static MergeCompleter.MemberChat member(
            String roomId, long chatId, int hiddenFromInbox, int isMergedChat, long relatedChatId) {
        return new MergeCompleter.MemberChat(roomId, chatId, hiddenFromInbox, isMergedChat, relatedChatId);
    }
}
