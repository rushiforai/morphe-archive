package app.dabrogost.extension.twitch.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import app.dabrogost.extension.twitch.gql.GqlFeedFilter;

import org.junit.Before;
import org.junit.Test;

public class ChatFeaturesTest {

    @Before
    public void setUp() {
        ChatFeaturesStore.clearForTests();
    }

    @Test
    public void suppressesClearMsgAndMatchesRenderedChatLines() {
        ChatFeaturesConfig.Snapshot cfg = new ChatFeaturesConfig.Snapshot(
                true, ChatFeaturesConfig.DeletedMessageStyle.MOD, true, "#9146FF");

        String privmsg = "@display-name=TestUser;id=msg-1;room-id=71092938 "
                + ":testuser!testuser@testuser.tmi.twitch.tv PRIVMSG #xqc :hello peepoGiggles world";
        assertEquals(privmsg, ChatFeaturesStore.processIrcWebSocketFrame(privmsg, cfg));

        String clearMsg = "@login=testuser;room-id=71092938;target-msg-id=msg-1 "
                + ":tmi.twitch.tv CLEARMSG #xqc :hello peepoGiggles world";
        assertNull(ChatFeaturesStore.processIrcWebSocketFrame(clearMsg, cfg));

        // Rendered line has inline emote replaced with \uFFFC
        String rendered = "\u200e\uFFFC\u2068TestUser\u2069: \u2068hello \uFFFC world\u2069 ";
        ChatFeaturesStore.ParsedChatLine parsed = ChatFeaturesStore.parseRenderedChatLine(rendered);
        assertNotNull(parsed);
        assertEquals("testuser", parsed.senderPrimaryLower);
        assertEquals("hello \uFFFC world", parsed.bodyText);

        ChatFeaturesStore.DeletedRecord match =
                ChatFeaturesStore.findDeletedMatch(parsed, System.currentTimeMillis());
        assertNotNull(match);
        assertEquals(ChatFeaturesStore.ModerationKind.DELETE, match.kind);
        assertEquals("Deleted", match.modBadgeLabel());

        // A different message from the same user is not matched as deleted
        ChatFeaturesStore.ParsedChatLine otherMsg = ChatFeaturesStore.parseRenderedChatLine(
                "\u200e\u2068TestUser\u2069: \u2068completely different message\u2069 ");
        assertNull(ChatFeaturesStore.findDeletedMatch(otherMsg, System.currentTimeMillis()));
    }

    @Test
    public void stripsOnlyClearMsgFromMultiLineIrcFrame() {
        ChatFeaturesConfig.Snapshot cfg = new ChatFeaturesConfig.Snapshot(
                true, ChatFeaturesConfig.DeletedMessageStyle.STRIKETHROUGH, false, "#9146FF");

        String privmsg = "@display-name=Alice;id=m2 :alice!a@a.tmi.twitch.tv PRIVMSG #xqc :hi there";
        String clearMsg = "@login=bob;target-msg-id=m1 :tmi.twitch.tv CLEARMSG #xqc :bad msg";
        String combined = privmsg + "\r\n" + clearMsg + "\r\n";

        String result = ChatFeaturesStore.processIrcWebSocketFrame(combined, cfg);
        assertNotNull(result);
        assertTrue(result.contains("PRIVMSG #xqc :hi there"));
        assertFalse(result.contains("CLEARMSG"));
    }

    @Test
    public void suppressesUserTimeoutAndBanWithCutoffTimestamp() {
        ChatFeaturesConfig.Snapshot cfg = new ChatFeaturesConfig.Snapshot(
                true, ChatFeaturesConfig.DeletedMessageStyle.MOD, false, "#9146FF");

        long beforeTimeout = System.currentTimeMillis() - 5_000L;
        String timeoutFrame = "@ban-duration=600;room-id=71092938 :tmi.twitch.tv CLEARCHAT #xqc :badguy";
        assertNull(ChatFeaturesStore.processIrcWebSocketFrame(timeoutFrame, cfg));

        ChatFeaturesStore.ParsedChatLine oldLine = ChatFeaturesStore.parseRenderedChatLine(
                "\u200e\u2068badguy\u2069: \u2068spam message\u2069 ");
        ChatFeaturesStore.DeletedRecord rec = ChatFeaturesStore.findDeletedMatch(oldLine, beforeTimeout);
        assertNotNull(rec);
        assertEquals(ChatFeaturesStore.ModerationKind.TIMEOUT, rec.kind);
        assertEquals("Timed out 10m", rec.modBadgeLabel());

        // Messages sent well AFTER the timeout expired are not falsely styled as deleted
        long later = System.currentTimeMillis() + 60_000L;
        assertNull(ChatFeaturesStore.findDeletedMatch(oldLine, later));

        // Permanent ban (no ban-duration tag)
        String banFrame = "@room-id=71092938 :tmi.twitch.tv CLEARCHAT #xqc :bannedguy";
        assertNull(ChatFeaturesStore.processIrcWebSocketFrame(banFrame, cfg));
        ChatFeaturesStore.ParsedChatLine banLine = ChatFeaturesStore.parseRenderedChatLine(
                "\u200e\u2068bannedguy\u2069: \u2068goodbye\u2069 ");
        ChatFeaturesStore.DeletedRecord banRec = ChatFeaturesStore.findDeletedMatch(banLine, beforeTimeout);
        assertNotNull(banRec);
        assertEquals(ChatFeaturesStore.ModerationKind.BAN, banRec.kind);
        assertEquals("Banned", banRec.modBadgeLabel());

        // Room-wide /clear (no target user) passes through untouched
        String roomClear = "@room-id=71092938 :tmi.twitch.tv CLEARCHAT #xqc";
        assertEquals(roomClear, ChatFeaturesStore.processIrcWebSocketFrame(roomClear, cfg));

        // When disabled, CLEARMSG passes through untouched
        ChatFeaturesConfig.Snapshot disabledCfg = new ChatFeaturesConfig.Snapshot(
                false, ChatFeaturesConfig.DeletedMessageStyle.GREY, false, "#9146FF");
        String clearMsg = "@login=someone;target-msg-id=m9 :tmi.twitch.tv CLEARMSG #xqc :msg";
        assertEquals(clearMsg, ChatFeaturesStore.processIrcWebSocketFrame(clearMsg, disabledCfg));
    }

    @Test
    public void detectsCurrentUserMentionsAndRepliesWithoutSelfHighlight() {
        ChatFeaturesConfig.Snapshot cfg = new ChatFeaturesConfig.Snapshot(
                false, ChatFeaturesConfig.DeletedMessageStyle.MOD, true, "#E91916");

        // Anonymous justinfan login must be ignored
        ChatFeaturesStore.processIrcWebSocketFrame(":tmi.twitch.tv 001 justinfan12345 :Welcome, GLHF!", cfg);
        assertNull(ChatFeaturesStore.getCurrentUserLogin());

        // Real login from 001 + displayName from GLOBALUSERSTATE
        ChatFeaturesStore.processIrcWebSocketFrame(":tmi.twitch.tv 001 dabrogost :Welcome, GLHF!", cfg);
        ChatFeaturesStore.processIrcWebSocketFrame(
                "@display-name=Dabrogost :tmi.twitch.tv GLOBALUSERSTATE", cfg);
        assertEquals("dabrogost", ChatFeaturesStore.getCurrentUserLogin());
        assertEquals("Dabrogost", ChatFeaturesStore.getCurrentUserDisplayName());

        // Direct @mention with punctuation
        ChatFeaturesStore.ParsedChatLine mention1 = ChatFeaturesStore.parseRenderedChatLine(
                "\u200e\u2068SomeChatter\u2069: \u2068yo @Dabrogost, check chat!\u2069 ");
        assertTrue(ChatFeaturesStore.isMentioningCurrentUser(mention1));

        // Plain username mention
        ChatFeaturesStore.ParsedChatLine mention2 = ChatFeaturesStore.parseRenderedChatLine(
                "\u200e\u2068SomeChatter\u2069: \u2068dabrogost what do you think?\u2069 ");
        assertTrue(ChatFeaturesStore.isMentioningCurrentUser(mention2));

        // Partial substring must NOT false-positive
        ChatFeaturesStore.ParsedChatLine nonMention = ChatFeaturesStore.parseRenderedChatLine(
                "\u200e\u2068SomeChatter\u2069: \u2068dabrogost123 is cool\u2069 ");
        assertFalse(ChatFeaturesStore.isMentioningCurrentUser(nonMention));

        // Self-sent message mentioning own name must NOT self-highlight
        ChatFeaturesStore.ParsedChatLine selfMsg = ChatFeaturesStore.parseRenderedChatLine(
                "\u200e\u2068Dabrogost\u2069: \u2068testing @Dabrogost\u2069 ");
        assertFalse(ChatFeaturesStore.isMentioningCurrentUser(selfMsg));

        // Localized username ("Display (login)")
        ChatFeaturesStore.ParsedChatLine localized = ChatFeaturesStore.parseRenderedChatLine(
                "\u200e\u2068几牙 (dabrogost)\u2069: \u2068@Dabrogost\u2069 ");
        assertFalse(ChatFeaturesStore.isMentioningCurrentUser(localized));

        // Direct reply via reply-parent-user-login tag
        String replyPrivmsg = "@display-name=Helper;id=r1;reply-parent-user-login=dabrogost "
                + ":helper!h@h.tmi.twitch.tv PRIVMSG #xqc :yeah totally agree";
        ChatFeaturesStore.processIrcWebSocketFrame(replyPrivmsg, cfg);
        ChatFeaturesStore.ParsedChatLine replyRendered = ChatFeaturesStore.parseRenderedChatLine(
                "\u200e\u2068Helper\u2069: \u2068yeah totally agree\u2069 ");
        assertTrue(ChatFeaturesStore.isMentioningCurrentUser(replyRendered));
    }

    @Test
    public void parsesHexMentionColorsAndDeletedStyles() {
        assertEquals(ChatFeaturesConfig.DeletedMessageStyle.MOD,
                ChatFeaturesConfig.DeletedMessageStyle.fromKey("mod"));
        assertEquals(ChatFeaturesConfig.DeletedMessageStyle.STRIKETHROUGH,
                ChatFeaturesConfig.DeletedMessageStyle.fromKey("strikethrough"));
        assertEquals(ChatFeaturesConfig.DeletedMessageStyle.GREY,
                ChatFeaturesConfig.DeletedMessageStyle.fromKey("gray"));
        assertEquals(ChatFeaturesConfig.DeletedMessageStyle.GREY,
                ChatFeaturesConfig.DeletedMessageStyle.fromKey("grey"));

        assertEquals("#E91916", ChatFeaturesConfig.normalizeHexColor("e91916"));
        assertEquals("#55E91916", ChatFeaturesConfig.normalizeHexColor("#55e91916"));
        assertNull(ChatFeaturesConfig.normalizeHexColor("#12345"));
        assertNull(ChatFeaturesConfig.normalizeHexColor("not-a-color"));

        assertEquals(0x44E91916, ChatFeaturesConfig.deriveRowFillColor("#E91916"));
        assertEquals(0x55E91916, ChatFeaturesConfig.deriveRowFillColor("#55E91916"));
        assertEquals(0xFFE91916, ChatFeaturesConfig.deriveAccentBarColor("#55E91916"));
    }

    @Test
    public void blocksComscoreAndCrashReportingPrivacyHosts() {
        assertTrue(GqlFeedFilter.isBlockedPrivacyRequest(
                "https://sb.scorecardresearch.com/p?c1=2&c2=123", true, false));
        assertTrue(GqlFeedFilter.isBlockedPrivacyRequest(
                "https://events.comscore.com/beacon", true, false));
        assertFalse(GqlFeedFilter.isBlockedPrivacyRequest(
                "https://sb.scorecardresearch.com/p", false, true));

        assertTrue(GqlFeedFilter.isBlockedPrivacyRequest(
                "https://o12345.ingest.sentry.io/api/1/envelope/", false, true));
        assertTrue(GqlFeedFilter.isBlockedPrivacyRequest(
                "https://notify.bugsnag.com/", false, true));
        assertTrue(GqlFeedFilter.isBlockedPrivacyRequest(
                "https://crashlyticsreports-pa.googleapis.com/v1/firelog/legacy/batchlog", false, true));
        assertFalse(GqlFeedFilter.isBlockedPrivacyRequest(
                "https://o12345.ingest.sentry.io/api/1/envelope/", true, false));

        // Normal Twitch endpoints are never blocked
        assertFalse(GqlFeedFilter.isBlockedPrivacyRequest("https://gql.twitch.tv/gql", true, true));
        assertFalse(GqlFeedFilter.isBlockedPrivacyRequest("https://usher.ttvnw.net/api/channel/hls/xqc.m3u8", true, true));
        assertFalse(GqlFeedFilter.isBlockedPrivacyRequest("https://7tv.io/v3/emote-sets/global", true, true));
    }

    @Test
    public void parsesChannelPointsPubSubAndGqlClaims() throws Exception {
        ChannelPointsAutoClaimer.clearForTests();

        // 1. Hermes PubSub envelope for claim-available
        String inner = "{\\\"type\\\":\\\"claim-available\\\",\\\"data\\\":{\\\"claim\\\":{"
                + "\\\"id\\\":\\\"claim-abc-123\\\",\\\"channel_id\\\":\\\"71092938\\\","
                + "\\\"point_gain\\\":{\\\"channel_id\\\":\\\"71092938\\\",\\\"total_points\\\":50}}}}";
        String hermesFrame = "{\"type\":\"notification\",\"notification\":{\"pubsub\":\"" + inner + "\"}}";
        ChannelPointsAutoClaimer.ClaimTarget hermesTarget =
                ChannelPointsAutoClaimer.extractPubSubClaim(hermesFrame);
        assertNotNull(hermesTarget);
        assertEquals("71092938", hermesTarget.channelId);
        assertEquals("claim-abc-123", hermesTarget.claimId);
        assertFalse(hermesTarget.alreadyClaimed);

        // 2. Legacy PubSub envelope for claim-claimed
        String innerClaimed = "{\\\"type\\\":\\\"claim-claimed\\\",\\\"data\\\":{\\\"claim\\\":{"
                + "\\\"id\\\":\\\"claim-abc-123\\\",\\\"channel_id\\\":\\\"71092938\\\"}}}";
        String legacyFrame = "{\"type\":\"MESSAGE\",\"data\":{\"message\":\"" + innerClaimed + "\"}}";
        ChannelPointsAutoClaimer.ClaimTarget claimedTarget =
                ChannelPointsAutoClaimer.extractPubSubClaim(legacyFrame);
        assertNotNull(claimedTarget);
        assertEquals("claim-abc-123", claimedTarget.claimId);
        assertTrue(claimedTarget.alreadyClaimed);

        // 3. GraphQL ChatChannelPoints response with availableClaim
        String gqlResp = "[{\"data\":{\"channel\":{\"id\":\"71092938\",\"self\":{\"communityPoints\":{"
                + "\"balance\":1600,\"availableClaim\":{\"id\":\"claim-xyz-999\"}}}}}}]";
        java.util.List<ChannelPointsAutoClaimer.ClaimTarget> gqlClaims =
                ChannelPointsAutoClaimer.extractGqlAvailableClaims(gqlResp);
        assertEquals(1, gqlClaims.size());
        assertEquals("71092938", gqlClaims.get(0).channelId);
        assertEquals("claim-xyz-999", gqlClaims.get(0).claimId);

        // 4. Null availableClaim returns empty list
        String gqlEmpty = "{\"data\":{\"channel\":{\"id\":\"71092938\",\"self\":{\"communityPoints\":{"
                + "\"balance\":1600,\"availableClaim\":null}}}}}";
        assertTrue(ChannelPointsAutoClaimer.extractGqlAvailableClaims(gqlEmpty).isEmpty());

        // 5. ClaimCommunityPoints mutation payload builder
        String payload = ChannelPointsAutoClaimer.buildClaimMutationPayload("71092938", "claim-xyz-999");
        assertTrue(payload.contains("\"operationName\":\"ClaimCommunityPoints\""));
        assertTrue(payload.contains("\"channelID\":\"71092938\""));
        assertTrue(payload.contains("\"claimID\":\"claim-xyz-999\""));
    }
}
