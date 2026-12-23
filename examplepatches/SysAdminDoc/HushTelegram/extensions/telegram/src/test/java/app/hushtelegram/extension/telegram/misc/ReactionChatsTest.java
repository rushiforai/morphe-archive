/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.telegram.messenger.MessageObject;
import org.telegram.tgnet.TLRPC;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Where to hide reactions: the two switches, asked about messages in each kind of chat. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ReactionChatsTest {
    private static final long SUPERGROUP = 11;
    private static final long CHANNEL = 12;
    private static final long UNKNOWN = 13;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() {
        restore();
        Settings.HIDE_REACTION_ROWS.save(true);
        Settings.HIDE_REACTION_PICKER.save(true);
        ReactionChats.channels = chatId -> chatId == CHANNEL ? Boolean.TRUE : chatId == SUPERGROUP ? Boolean.FALSE : null;
    }

    @After public void restore() {
        SettingReadsForTests.mend(Settings.REACTION_CHATS_LEFT_OUT);
        Settings.HIDE_REACTION_ROWS.resetToDefault();
        Settings.HIDE_REACTION_PICKER.resetToDefault();
        Settings.REACTION_CHATS_LEFT_OUT.resetToDefault();
        ReactionChats.channels = ReactionChats.TELEGRAM;
        ReactionChats.take();
        HookStatus.clear();
    }

    private static MessageObject in(TLRPC.Peer peer) {
        MessageObject message = new MessageObject();
        message.messageOwner = new TLRPC.Message();
        message.messageOwner.peer_id = peer;
        message.messageOwner.reactions = new TLRPC.TL_messageReactions();
        return message;
    }

    private static MessageObject inPrivate() {
        TLRPC.Peer peer = new TLRPC.TL_peerUser();
        peer.user_id = 777;
        return in(peer);
    }

    private static MessageObject inGroup() {
        TLRPC.Peer peer = new TLRPC.TL_peerChat();
        peer.chat_id = 5;
        return in(peer);
    }

    private static MessageObject inChannel(long id) {
        TLRPC.Peer peer = new TLRPC.TL_peerChannel();
        peer.channel_id = id;
        return in(peer);
    }

    /** What the row, its effect, TalkBack, the menu and the selection bubble answer; all five have to agree. */
    private static boolean hidden(MessageObject message) {
        boolean row = DoubleTapReactions.rows(message, false, false) == null;
        assertEquals("the effect over the row", row, DoubleTapReactions.hideEffect(message));
        ReactionChats.about(message.messageOwner);
        assertEquals("what TalkBack reads", row, DoubleTapReactions.spoken(message.messageOwner.reactions) == null);
        ReactionChats.about(message);
        assertEquals("the menu's picker", row, !DoubleTapReactions.picker(true));
        List<Object> selected = Collections.singletonList(message);
        assertEquals("the selection bubble", row, DoubleTapReactions.selection(selected).isEmpty());
        return row;
    }

    @Test public void everyKindOfChatStartsTicked() {
        assertEquals("", Settings.REACTION_CHATS_LEFT_OUT.get());
        for (MessageObject message : new MessageObject[]{inPrivate(), inGroup(), inChannel(SUPERGROUP), inChannel(CHANNEL), inChannel(UNKNOWN)}) {
            assertTrue(hidden(message));
        }
    }

    @Test public void eachKindLeftOutKeepsItsReactions() {
        Settings.REACTION_CHATS_LEFT_OUT.save("PRIVATE");
        assertFalse(hidden(inPrivate()));
        assertTrue(hidden(inGroup()));
        assertTrue(hidden(inChannel(SUPERGROUP)));
        assertTrue(hidden(inChannel(CHANNEL)));

        Settings.REACTION_CHATS_LEFT_OUT.save("GROUPS");
        assertTrue(hidden(inPrivate()));
        assertFalse(hidden(inGroup()));
        assertFalse("a supergroup is a group", hidden(inChannel(SUPERGROUP)));
        assertTrue(hidden(inChannel(CHANNEL)));

        Settings.REACTION_CHATS_LEFT_OUT.save("PRIVATE,GROUPS");
        assertFalse(hidden(inPrivate()));
        assertFalse(hidden(inGroup()));
        assertFalse(hidden(inChannel(SUPERGROUP)));
        assertTrue("only channels are left", hidden(inChannel(CHANNEL)));
    }

    /** The choice never hides anything by itself. */
    @Test public void withTheSwitchesOffNothingIsHiddenWhateverIsTicked() {
        Settings.HIDE_REACTION_ROWS.save(false);
        Settings.HIDE_REACTION_PICKER.save(false);
        for (String value : new String[]{"", "PRIVATE", "GROUPS,CHANNELS"}) {
            Settings.REACTION_CHATS_LEFT_OUT.save(value);
            assertFalse(hidden(inPrivate()));
            assertFalse(hidden(inChannel(CHANNEL)));
        }
    }

    /** A row that stays has its own unread flag, so a hidden one before it can't mark it. */
    @Test public void aRowLeftInPlaceKeepsTelegramsUnreadAnswer() {
        Settings.REACTION_CHATS_LEFT_OUT.save("CHANNELS");
        TLRPC.MessagePeerReaction reaction = new TLRPC.MessagePeerReaction();
        reaction.unread = true;
        MessageObject post = inChannel(CHANNEL);
        post.messageOwner.reactions.recent_reactions.add(reaction);
        MessageObject written = inPrivate();
        written.messageOwner.reactions.recent_reactions.add(reaction);
        assertNull(DoubleTapReactions.rows(written, false, false));
        assertSame(post, DoubleTapReactions.rows(post, false, false));
        assertFalse(DoubleTapReactions.unreadRow(0));
        assertTrue(DoubleTapReactions.unreadRow(1));
    }

    /** A message that names no chat, or a channel the phone hasn't loaded, is hidden like before there was a choice. */
    @Test public void aChatThatCantBeToldStillHides() {
        Settings.REACTION_CHATS_LEFT_OUT.save("GROUPS,CHANNELS");
        assertTrue(hidden(inChannel(UNKNOWN)));
        assertTrue(hidden(in(null)));
        assertTrue(hidden(in(new TLRPC.TL_peerChannel())));
        assertTrue(HookStatus.missing(FamilyNames.DISABLE_DOUBLE_TAP_REACTIONS).isEmpty());

        assertNull("no message object", DoubleTapReactions.rows(new Object(), false, false));
        assertFalse("and it's reported", HookStatus.missing(FamilyNames.DISABLE_DOUBLE_TAP_REACTIONS).isEmpty());
        HookStatus.clear();
        ReactionChats.channels = chatId -> { throw new NoSuchFieldException("broadcast"); };
        assertTrue(hidden(inChannel(CHANNEL)));
        assertFalse(HookStatus.missing(FamilyNames.DISABLE_DOUBLE_TAP_REACTIONS).isEmpty());
    }

    /** Each question takes its message with it, so the next one without a message isn't answered for the last chat. */
    @Test public void aQuestionWithNoMessageDoesntUseTheLastOne() {
        Settings.REACTION_CHATS_LEFT_OUT.save("PRIVATE");
        ReactionChats.about(inPrivate());
        assertTrue("left alone in a private chat", DoubleTapReactions.picker(true));
        assertFalse("no message: hidden", DoubleTapReactions.picker(true));
        ReactionChats.about(inPrivate());
        assertFalse("nothing to hide, and the message is gone after it", DoubleTapReactions.picker(false));
        assertNull(ReactionChats.take());

        TLRPC.TL_messageReactions reactions = new TLRPC.TL_messageReactions();
        ReactionChats.about(inPrivate().messageOwner);
        assertSame(reactions, DoubleTapReactions.spoken(reactions));
        assertNull(DoubleTapReactions.spoken(reactions));
        ReactionChats.about(inPrivate().messageOwner);
        assertNull("a message with no reactions", DoubleTapReactions.spoken(null));
        assertNull(ReactionChats.take());
    }

    @Test public void aChoiceThatCantBeReadLeavesTelegramAlone() {
        SettingReadsForTests.breakReads(Settings.REACTION_CHATS_LEFT_OUT);
        assertFalse(hidden(inPrivate()));
        assertFalse(HookStatus.missing(FamilyNames.DISABLE_DOUBLE_TAP_REACTIONS).isEmpty());
    }

    @Test public void theSavedValueKeepsTheListsOrderAndAtLeastOneKind() {
        assertEquals("PRIVATE,CHANNELS", ReactionChats.leftOutValue(EnumSet.of(ReactionChats.Kind.CHANNELS, ReactionChats.Kind.PRIVATE)));
        assertEquals("", ReactionChats.leftOutValue(EnumSet.noneOf(ReactionChats.Kind.class)));
        assertEquals("a kind from a later build is skipped", EnumSet.of(ReactionChats.Kind.GROUPS), ReactionChats.leftOut("TOPICS, GROUPS"));
        for (String good : Arrays.asList("", "PRIVATE", "GROUPS,CHANNELS")) assertTrue(good, ReactionChats.allowedLeftOut(good));
        for (String bad : Arrays.asList("CHANNELS,PRIVATE", "PRIVATE,GROUPS,CHANNELS", "TOPICS", "GROUPS,", "private")) {
            assertFalse(bad, ReactionChats.allowedLeftOut(bad));
        }
    }
}
