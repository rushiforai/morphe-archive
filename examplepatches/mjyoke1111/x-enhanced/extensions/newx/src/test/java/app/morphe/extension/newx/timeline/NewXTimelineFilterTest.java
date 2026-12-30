package app.morphe.extension.newx.timeline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import app.morphe.extension.newx.filteredreplies.FilteredRepliesStore;
import app.morphe.extension.newx.postfilter.PostFilterRule;
import app.morphe.extension.newx.postfilter.PostFilterRuleStore;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class NewXTimelineFilterTest {
    private static final FakeModelAccess MODELS = new FakeModelAccess();
    private static final ThrowingModelAccess THROWING_MODELS = new ThrowingModelAccess();
    private static final UnsupportedDisclosureModelAccess UNSUPPORTED_DISCLOSURE_MODELS =
            new UnsupportedDisclosureModelAccess();

    @Before
    public void setUp() {
        FilteredRepliesStore.shared().clear();
    }

    @Test
    public void disabledFilterReturnsOriginalList() {
        List<Object> items = items(module("who-to-follow-1", item(post("safe"))));
        assertSame(items, NewXTimelineFilter.filterWhoToFollow(items, false, MODELS));
    }

    @Test
    public void unchangedFilterReturnsOriginalList() {
        List<Object> items = items(post("safe"));
        assertSame(items, NewXTimelineFilter.filterPromotedItems(items, true, MODELS));
    }

    @Test
    public void removesWhoToFollowModuleByEntryId() {
        List<Object> filtered = filterWhoToFollow(module("who-to-follow-1", item(post("safe"))));
        assertTrue(filtered.isEmpty());
    }

    @Test
    public void disabledDiscoverMoreFilterReturnsOriginalList() {
        List<Object> items = items(module("tweetdetailrelatedtweets", item(post("recommended"))));
        assertSame(items, NewXTimelineFilter.filterDiscoverMore(items, false, MODELS));
    }

    @Test
    public void removesDiscoverMoreModuleByEntryId() {
        List<Object> filtered = filterDiscoverMore(module("tweetdetailrelatedtweets", item(post("recommended"))));
        assertTrue(filtered.isEmpty());
    }

    @Test
    public void removesDiscoverMoreModuleWithEntryIdSuffix() {
        List<Object> filtered = filterDiscoverMore(module("tweetdetailrelatedtweets-123", item(post("recommended"))));
        assertTrue(filtered.isEmpty());
    }

    @Test
    public void keepsSimilarDiscoverMoreEntryIds() {
        FakeModule module = module("tweetdetailrelatedtweetsx", item(post("kept")));
        List<Object> input = items(module);

        assertSame(input, NewXTimelineFilter.filterDiscoverMore(input, true, MODELS));
    }

    @Test
    public void hidesVideosForYouCarouselOnly() {
        FakeModule videos = module("video-carousel-2127221464624005120", item(post("video")));
        FakeModule whoToFollow = module("who-to-follow-1", item(post("suggested")));
        FakePost plain = post("plain");
        List<Object> input = items(videos, whoToFollow, plain);

        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) NewXTimelineFilter.filterVideosForYou(input, true, MODELS);

        assertEquals(List.of(whoToFollow, plain), filtered);
        assertSame(input, NewXTimelineFilter.filterVideosForYou(input, false, MODELS));
    }

    @Test
    public void removesNestedModuleAndReconstructsParent() {
        FakeModule outer = module(
                "conversationthread-1",
                item(module("who-to-follow-1", item(post("suggested")))),
                item(post("kept"))
        );

        List<Object> filtered = filterWhoToFollow(outer);
        FakeModule filteredOuter = (FakeModule) filtered.get(0);

        assertNotSame(outer, filteredOuter);
        assertEquals(1, filteredOuter.children.size());
        assertEquals("kept", ((FakePost) filteredOuter.children.get(0).item).text);
    }

    @Test
    public void keepsOrdinaryThreePartConversationEntryId() {
        FakeModule conversation = module("conversationthread-123-456", item(post("kept")));
        List<Object> input = items(conversation);

        assertSame(input, NewXTimelineFilter.filterPromotedItems(input, true, MODELS));
    }

    @Test
    public void removesPromotedEntryIdPatterns() {
        FakePost promoted = post("buy now");
        promoted.entryId = "promoted-tweet-123";
        FakePost ad = post("sponsored");
        ad.entryId = "timeline-ad-456";

        Object filtered = NewXTimelineFilter.filterPromotedItems(
                items(promoted, ad, post("kept")),
                true,
                MODELS
        );
        assertEquals(1, ((List<?>) filtered).size());
    }

    @Test
    public void removesPromotedPostAndRtbAd() {
        FakePost promoted = post("buy now");
        promoted.promotedMetadata = new Object();
        List<Object> input = items(promoted, new FakeRtbAd(), post("kept"));

        Object filtered = NewXTimelineFilter.filterPromotedItems(input, true, MODELS);
        assertEquals(List.of(input.get(2)), filtered);
    }

    @Test
    public void removesPromotedTrendsAndPromotedEventSummaries() {
        FakeTrend promotedTrend1 = new FakeTrend();
        promotedTrend1.entryId = "trend-1";
        promotedTrend1.promotedMetadata = new Object();

        FakeTrend promotedTrend2 = new FakeTrend();
        promotedTrend2.entryId = "trend-2";
        promotedTrend2.promotedDescription = "Promoted by Sponsor";

        FakeEventSummary promotedEvent = new FakeEventSummary();
        promotedEvent.entryId = "eventsummary-1";
        promotedEvent.promotedMetadata = new Object();

        FakeTrend organicTrend = new FakeTrend();
        organicTrend.entryId = "trend-3";

        FakeEventSummary organicEvent = new FakeEventSummary();
        organicEvent.entryId = "eventsummary-123";

        List<Object> input = items(promotedTrend1, promotedTrend2, promotedEvent, organicTrend, organicEvent);
        Object filtered = NewXTimelineFilter.filterPromotedItems(input, true, MODELS);
        assertEquals(List.of(organicTrend, organicEvent), filtered);
    }

    @Test
    public void removesFilteredPostIdFromVerticalConversationMetadata() {
        FakePost promoted = post("promoted");
        promoted.id = "post-1";
        promoted.promotedMetadata = new Object();
        FakePost kept = post("kept");
        kept.id = "post-2";
        FakeModule module = module("conversationthread-1", item(promoted), item(kept));
        module.displayType = new FakeVerticalConversation(List.of("post-1", "post-2"));

        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) NewXTimelineFilter.filterPromotedItems(
                items(module),
                true,
                MODELS
        );
        FakeModule filteredModule = (FakeModule) filtered.get(0);
        FakeVerticalConversation displayType = (FakeVerticalConversation) filteredModule.displayType;

        assertEquals(List.of("post-2"), displayType.postIds);
    }

    @Test
    public void removesPromotedClientEventInfo() {
        FakePost promoted = post("buy now");
        promoted.clientEventInfo = "ClientEventInfo(component=promoted_content)";

        Object filtered = NewXTimelineFilter.filterPromotedItems(
                items(promoted, post("kept")),
                true,
                MODELS
        );
        assertEquals(1, ((List<?>) filtered).size());
    }

    @Test
    public void removesMainTextKeywordMatchOnly() {
        List<Object> input = items(post("safe"), post("contains blocked phrase"));
        PostFilterRule rule = new PostFilterRule("content", "blocked", true, false, true);
        PostFilterRuleStore.Snapshot snapshot = PostFilterRuleStore.snapshotOf(List.of(rule));

        Object filtered = NewXTimelineFilter.filterPostsByKeyword(input, true, snapshot, MODELS);
        assertEquals(List.of(input.get(0)), filtered);
    }

    @Test
    public void keepsReplyToUserMatchingContentKeywordWhenBodyIsClean() {
        FakePost reply = reply("@rezero This is a clean take", "steven", "rezero");

        Object filtered = filterByContentKeyword(items(reply), "rezero");
        assertEquals(List.of(reply), filtered);
    }

    @Test
    public void removesPostWithContentKeywordInBody() {
        FakePost body = post("this mentions rezero in the body");

        Object filtered = filterByContentKeyword(items(body), "rezero");
        assertTrue(((List<?>) filtered).isEmpty());
    }

    @Test
    public void removesPostWithMidTextMentionContainingKeyword() {
        FakePost midText = post("hello @rezero world");
        midText.mentions = List.of(new FakeMention(6, 13, "rezero"));

        Object filtered = filterByContentKeyword(items(midText), "rezero");
        assertTrue(((List<?>) filtered).isEmpty());
    }

    @Test
    public void removesPostWhenLeadingMentionIsFollowedByKeywordBody() {
        FakePost reply = reply("@steven rezero is great", "steven", "steven");

        Object filtered = filterByContentKeyword(items(reply), "rezero");
        assertTrue(((List<?>) filtered).isEmpty());
    }

    @Test
    public void removesPostWhenAuthorMatchesUsernameRule() {
        FakePost post = post("clean body");
        post.authorScreenName = "rezero";

        Object filtered = filterByUsernameKeyword(items(post), "rezero");
        assertTrue(((List<?>) filtered).isEmpty());
    }

    @Test
    public void usernameOnlyRuleDoesNotReadPostTextOrMentions() {
        CountingModelAccess models = new CountingModelAccess();
        FakePost post = post("clean body");
        post.authorScreenName = "rezero";
        PostFilterRule rule = new PostFilterRule("username", "rezero", false, true, true);

        Object filtered = NewXTimelineFilter.filterPostsByKeyword(
                items(post),
                true,
                PostFilterRuleStore.snapshotOf(List.of(rule)),
                models
        );

        assertTrue(((List<?>) filtered).isEmpty());
        assertEquals(0, models.postTextReads);
        assertEquals(0, models.postMentionReads);
        assertEquals(1, models.authorScreenNameReads);
    }

    @Test
    public void contentOnlyRuleDoesNotReadAuthorScreenName() {
        CountingModelAccess models = new CountingModelAccess();
        FakePost post = post("clean body");
        post.authorScreenName = "rezero";
        PostFilterRule rule = new PostFilterRule("content", "blocked", true, false, true);

        Object filtered = NewXTimelineFilter.filterPostsByKeyword(
                items(post),
                true,
                PostFilterRuleStore.snapshotOf(List.of(rule)),
                models
        );

        assertEquals(List.of(post), filtered);
        assertEquals(1, models.postTextReads);
        assertEquals(0, models.postMentionReads);
        assertEquals(0, models.authorScreenNameReads);

        CountingModelAccess replyModels = new CountingModelAccess();
        FakePost replyPost = reply("@other clean body", "rezero", "other");
        NewXTimelineFilter.filterPostsByKeyword(
                items(replyPost),
                true,
                PostFilterRuleStore.snapshotOf(List.of(rule)),
                replyModels
        );
        assertEquals(1, replyModels.postMentionReads);
        assertEquals(0, replyModels.authorScreenNameReads);
    }

    @Test
    public void nonReplyPostDoesNotStripLeadingMention() {
        FakePost standalone = post("@rezero is awesome");
        standalone.mentions = List.of(new FakeMention(0, 7, "rezero"));

        Object filtered = filterByContentKeyword(items(standalone), "rezero");
        assertTrue(((List<?>) filtered).isEmpty());
    }

    @Test
    public void keepsReplyToUserMatchingUsernameRuleWhenAuthorDiffers() {
        FakePost reply = reply("@rezero clean body", "steven", "rezero");

        Object filtered = filterByUsernameKeyword(items(reply), "rezero");
        assertEquals(List.of(reply), filtered);
    }

    @Test
    public void stripsAllLeadingMentionsFromMultiTargetReply() {
        FakePost reply = reply("@u1 @u2 body", "steven", "u1", "u2");

        assertEquals(List.of(reply), filterByContentKeyword(items(reply), "u1"));
        assertEquals(List.of(reply), filterByContentKeyword(items(reply), "u2"));
        assertTrue(((List<?>) filterByContentKeyword(items(reply), "body")).isEmpty());
    }

    @Test
    public void handlesNullEmptyAndMentionOnlyPosts() {
        FakePost nullText = post(null);
        FakePost emptyText = post("");
        FakePost mentionsOnly = reply("@u1 @u2", "steven", "u1", "u2");
        List<Object> input = items(nullText, emptyText, mentionsOnly);

        Object filtered = filterByContentKeyword(input, "u1");
        assertEquals(input, filtered);
    }

    @Test
    public void stripsLeadingMentionsWithInterstitialWhitespace() {
        FakePost spaced = reply("@u1  @u2 body", "steven", "u1", "u2");

        Object filtered = filterByContentKeyword(items(spaced), "u2");
        assertEquals(List.of(spaced), filtered);
    }

    @Test
    public void removesSelectedAiDisclosureSource() {
        FakePost userMarked = post("generated");
        userMarked.disclosure = new FakeDisclosure(true, AiSource.UserMarked);
        FakePost autoDetected = post("detected");
        autoDetected.disclosure = new FakeDisclosure(true, AiSource.AutoDetected);

        Object filtered = NewXTimelineFilter.filterAiGeneratedPosts(
                items(userMarked, autoDetected),
                Set.of("UserMarked"),
                MODELS
        );
        assertEquals(List.of(autoDetected), filtered);
    }

    @Test
    public void removesUnclassifiedAiDisclosureWhenSelected() {
        FakePost unclassified = post("generated");
        unclassified.disclosure = new FakeDisclosure(true, null);

        Object filtered = NewXTimelineFilter.filterAiGeneratedPosts(
                items(unclassified),
                Set.of("SourceNotIdentified"),
                MODELS
        );
        assertEquals(List.of(), filtered);
    }

    @Test
    public void preservesPostWhenDisclosureModelVariantIsUnsupported() {
        FakePost tombstone = post("tombstone");
        FakeModule module = module("conversationthread-1", item(tombstone));
        List<Object> input = items(module);

        Object result = NewXTimelineFilter.filterAiGeneratedPosts(
                input,
                Set.of("SourceNotIdentified"),
                UNSUPPORTED_DISCLOSURE_MODELS
        );

        assertSame(input, result);
        FakeModule preserved = (FakeModule) ((List<?>) result).get(0);
        assertSame(tombstone, preserved.children.get(0).item);
    }

    @Test
    public void hidesSelectedVerificationTypeFromDirectPostAndReplyAuthors() {
        FakePost bluePost = verifiedPost("blue post", VerifiedType.User, "blue-id", "blue");
        FakePost blueReply = verifiedPost("blue reply", VerifiedType.User, "blue-id", "blue");
        blueReply.reply = true;
        FakePost replyToBlue = verifiedPost("reply to blue", VerifiedType.NotVerified, "other-id", "other");
        replyToBlue.reply = true;
        FakePost businessPost = verifiedPost("business", VerifiedType.Business, "business-id", "business");

        Object filtered = filterByVerifiedType(
                items(bluePost, blueReply, replyToBlue, businessPost),
                Set.of("User"),
                Set.of()
        );

        assertEquals(List.of(replyToBlue, businessPost), filtered);
    }

    @Test
    public void verifiedOnlyFilterDoesNotReadScreenNameWithoutWhitelist() {
        CountingModelAccess models = new CountingModelAccess();
        FakePost hidden = verifiedPost("hidden", VerifiedType.User, "hidden-id", "hidden");

        Object filtered = NewXTimelineFilter.filterPostsByVerifiedType(
                items(hidden),
                Set.of("User"),
                true,
                false,
                Set.of(),
                models
        );

        assertTrue(((List<?>) filtered).isEmpty());
        assertEquals(0, models.authorScreenNameReads);
    }

    @Test
    public void successfulConversationAuthorshipPrepassAvoidsDuplicateReads() {
        CountingModelAccess models = new CountingModelAccess();
        FakePost child = verifiedPost("child", VerifiedType.NotVerified, "author-id", "author");
        child.id = "child-id";
        FakeModule conversation = module("conversationthread-1", item(child));

        Object filtered = NewXTimelineFilter.filterPostsByVerifiedType(
                items(conversation),
                Set.of("User"),
                false,
                true,
                Set.of(),
                models
        );

        assertSame(conversation, ((List<?>) filtered).get(0));
        assertEquals(1, models.postAuthorIdReads);
        assertEquals(2, models.postIdReads);
        assertEquals(2, models.repliedPostIdReads);
    }

    @Test
    public void failedConversationAuthorshipPrepassRetriesForChild() {
        CountingModelAccess models = new CountingModelAccess();
        models.failFirstModuleItemRead = true;
        FakePost child = verifiedPost("child", VerifiedType.NotVerified, "author-id", "author");
        child.id = "child-id";
        FakeModule conversation = module("conversationthread-1", item(child));

        Object filtered = NewXTimelineFilter.filterPostsByVerifiedType(
                items(conversation),
                Set.of("User"),
                false,
                true,
                Set.of(),
                models
        );

        assertSame(conversation, ((List<?>) filtered).get(0));
        assertEquals(2, models.moduleItemReads);
        assertEquals(1, models.postAuthorIdReads);
        assertEquals(2, models.postIdReads);
        assertEquals(2, models.repliedPostIdReads);

        CountingModelAccess authorshipReadModels = new CountingModelAccess();
        authorshipReadModels.failFirstPostAuthorIdRead = true;
        FakePost authorReadFailureChild = verifiedPost(
                "child",
                VerifiedType.NotVerified,
                "author-id",
                "author"
        );
        authorReadFailureChild.id = "child-author-read-failure-id";
        FakeModule authorReadFailureConversation = module(
                "conversationthread-2",
                item(authorReadFailureChild)
        );

        Object authorReadFailureResult = NewXTimelineFilter.filterPostsByVerifiedType(
                items(authorReadFailureConversation),
                Set.of("User"),
                false,
                true,
                Set.of(),
                authorshipReadModels
        );

        assertSame(authorReadFailureConversation, ((List<?>) authorReadFailureResult).get(0));
        assertEquals(2, authorshipReadModels.moduleItemReads);
        assertEquals(2, authorshipReadModels.postAuthorIdReads);
        assertEquals(3, authorshipReadModels.postIdReads);
        assertEquals(2, authorshipReadModels.repliedPostIdReads);
    }

    @Test
    public void keepsVerifiedPostsWhenBothScopeFiltersAreDisabled() {
        FakePost timelinePost = verifiedPost("timeline", VerifiedType.User, "timeline-id", "timeline");
        FakePost threadPost = verifiedPost("thread", VerifiedType.User, "thread-id", "thread");
        FakeModule conversation = module("conversationthread-1", item(threadPost));
        List<Object> input = items(timelinePost, conversation);

        Object filtered = filterByVerifiedType(input, Set.of("User"), Set.of(), false, false);

        assertSame(input, filtered);
    }

    @Test
    public void timelineScopeDoesNotFilterConversationThreads() {
        FakePost timelinePost = verifiedPost("timeline", VerifiedType.User, "timeline-id", "timeline");
        FakePost threadPost = verifiedPost("thread", VerifiedType.User, "thread-id", "thread");
        FakeModule conversation = module("conversationthread-1", item(threadPost));
        List<Object> input = items(timelinePost, conversation);

        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) filterByVerifiedType(
                input,
                Set.of("User"),
                Set.of(),
                true,
                false
        );

        assertEquals(List.of(conversation), filtered);
        assertSame(threadPost, conversation.children.get(0).item);
        assertTrue(FilteredRepliesStore.shared().getReplies("1").isEmpty());
    }

    @Test
    public void threadScopeDoesNotFilterOrdinaryTimelinePosts() {
        FakePost timelinePost = verifiedPost("timeline", VerifiedType.User, "timeline-id", "timeline");
        FakePost threadPost = verifiedPost("thread", VerifiedType.User, "thread-id", "thread");
        threadPost.id = "thread-id";
        FakePost keptThreadPost = verifiedPost("kept", VerifiedType.NotVerified, "kept-id", "kept");
        FakeModule conversation = module("conversationthread-1", item(threadPost), item(keptThreadPost));
        List<Object> input = items(timelinePost, conversation);

        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) filterByVerifiedType(
                input,
                Set.of("User"),
                Set.of(),
                false,
                true
        );

        assertSame(timelinePost, filtered.get(0));
        FakeModule filteredConversation = (FakeModule) filtered.get(1);
        assertEquals(1, filteredConversation.children.size());
        assertSame(keptThreadPost, filteredConversation.children.get(0).item);
        assertEquals(1, FilteredRepliesStore.shared().getCount("1"));
        assertEquals("thread-id", FilteredRepliesStore.shared().getReplies("1").get(0).getPostId());
    }

    @Test
    public void memoizedPassReusesResultsAndReplaysStoreWrites() {
        CountingModelAccess models = new CountingModelAccess();
        FakePost hidden = verifiedPost("hidden", VerifiedType.User, "hidden-author", "hidden");
        FakePost visible = verifiedPost("visible", VerifiedType.NotVerified, "visible-author", "visible");
        hidden.id = "hidden-id";
        visible.id = "visible-id";
        List<Object> input = items(module("home-conversation-1", item(hidden), item(visible)));
        NewXTimelineFilter.ResultMemo memo = new NewXTimelineFilter.ResultMemo();

        List<?> first = filterVerifiedMemoized(input, Set.of("User"), models, memo);
        int moduleItemReads = models.moduleItemReads;
        int postIdReads = models.postIdReads;
        FilteredRepliesStore.shared().clear();
        List<?> second = filterVerifiedMemoized(input, Set.of("User"), models, memo);

        assertSame(first.get(0), second.get(0));
        assertEquals(moduleItemReads, models.moduleItemReads);
        assertEquals(postIdReads, models.postIdReads);
        assertEquals("hidden-id", FilteredRepliesStore.shared().getReplies("visible-id").get(0).getPostId());
        assertEquals("visible-author", FilteredRepliesStore.shared().authorIdFor("visible-id"));
    }

    @Test
    public void memoizedPassReevaluatesOwnThreadDecisionsAndConfigChanges() {
        FakePost reply = verifiedPost("reply", VerifiedType.User, "author", "author");
        reply.id = "reply-id";
        reply.repliedPostId = "head-id";
        FakePost standalone = verifiedPost("standalone", VerifiedType.User, "other", "other");
        standalone.id = "standalone-id";
        List<Object> input = items(reply, standalone);
        NewXTimelineFilter.ResultMemo memo = new NewXTimelineFilter.ResultMemo();

        assertTrue(filterVerifiedMemoized(input, Set.of("User"), MODELS, memo).isEmpty());
        FilteredRepliesStore.shared().notePostAuthorship("head-id", "author", null);
        List<?> parentLoaded = filterVerifiedMemoized(input, Set.of("User"), MODELS, memo);
        List<?> typesChanged = filterVerifiedMemoized(input, Set.of("Business"), MODELS, memo);

        assertEquals(List.of(reply), parentLoaded);
        assertEquals(List.of(reply, standalone), typesChanged);
    }

    @Test
    public void filtersHomeConversationModulesInThreadScope() {
        FakePost hidden = verifiedPost("hidden", VerifiedType.User, "hidden-id", "hidden");
        FakePost visible = verifiedPost("visible", VerifiedType.NotVerified, "visible-id", "visible");
        hidden.id = "hidden-id";
        visible.id = "visible-id";
        FakeModule conversation = module("home-conversation-1", item(hidden), item(visible));

        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) filterByVerifiedType(
                items(conversation),
                Set.of("User"),
                Set.of(),
                false,
                true
        );

        FakeModule filteredConversation = (FakeModule) filtered.get(0);
        assertEquals(1, filteredConversation.children.size());
        assertSame(visible, filteredConversation.children.get(0).item);
        assertEquals(1, FilteredRepliesStore.shared().getCount("visible-id"));
        assertEquals("hidden-id", FilteredRepliesStore.shared().getReplies("visible-id").get(0).getPostId());
    }

    @Test
    public void groupsFlatDetailRepliesUnderTheFocalPostThroughParentIds() {
        FakePost focal = verifiedPost("focal", VerifiedType.NotVerified, "focal-author", "focal");
        focal.id = "focal-id";
        focal.entryId = "focal-id";

        FakePost visibleParent = verifiedPost(
                "visible parent",
                VerifiedType.NotVerified,
                "parent-author",
                "parent"
        );
        visibleParent.id = "parent-id";
        visibleParent.repliedPostId = "focal-id";

        FakePost hiddenChild = verifiedPost(
                "hidden child",
                VerifiedType.User,
                "hidden-author",
                "hidden"
        );
        hiddenChild.id = "hidden-id";
        hiddenChild.repliedPostId = "parent-id";

        filterByVerifiedType(items(focal), Set.of("User"), Set.of(), false, true);
        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) filterByVerifiedType(
                items(module("conversationthread-parent-id", item(visibleParent), item(hiddenChild))),
                Set.of("User"),
                Set.of(),
                false,
                true
        );

        FakeModule filteredConversation = (FakeModule) filtered.get(0);
        assertEquals(1, filteredConversation.children.size());
        assertSame(visibleParent, filteredConversation.children.get(0).item);
        assertEquals(1, FilteredRepliesStore.shared().getCount("focal-id"));
        assertEquals(
                "hidden-id",
                FilteredRepliesStore.shared().getReplies("focal-id").get(0).getPostId()
        );
    }

    @Test
    public void associatesEveryConversationPostWithRootForMenuLookup() {
        FakePost hidden = verifiedPost("hidden", VerifiedType.User, "hidden-id", "hidden");
        FakePost visible = verifiedPost("visible", VerifiedType.NotVerified, "visible-id", "visible");
        hidden.id = "hidden-id";
        visible.id = "visible-id";
        FakeModule conversation = module("conversationthread-1", item(hidden), item(visible));

        filterByVerifiedType(
                items(conversation),
                Set.of("User"),
                Set.of(),
                false,
                true
        );

        assertEquals(1, FilteredRepliesStore.shared().getCount("visible-id"));
        assertEquals("hidden-id", FilteredRepliesStore.shared().getReplies("visible-id").get(0).getPostId());
    }

    @Test
    public void keepsThreadOwnerFollowupThroughParentChain() {
        FakePost focal = verifiedPost("focal", VerifiedType.User, "op-id", "op");
        focal.id = "focal-id";
        focal.entryId = "focal-id";

        FakePost replier = verifiedPost("reply", VerifiedType.NotVerified, "other-id", "other");
        replier.id = "reply-id";
        replier.repliedPostId = "focal-id";

        FakePost ownerFollowup = verifiedPost("op followup", VerifiedType.User, "op-id", "op");
        ownerFollowup.id = "op-reply-id";
        ownerFollowup.repliedPostId = "reply-id";

        // Timeline scope off mirrors the reported state: the owner's post stays visible.
        filterByVerifiedType(items(focal), Set.of("User"), Set.of(), false, true);

        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) filterByVerifiedType(
                items(module("conversationthread-reply-id", item(replier), item(ownerFollowup))),
                Set.of("User"),
                Set.of(),
                false,
                true
        );

        FakeModule filteredConversation = (FakeModule) filtered.get(0);
        assertEquals(2, filteredConversation.children.size());
        assertSame(replier, filteredConversation.children.get(0).item);
        assertSame(ownerFollowup, filteredConversation.children.get(1).item);
        assertTrue(FilteredRepliesStore.shared().getReplies("focal-id").isEmpty());
    }

    @Test
    public void hidesStrangerReplyInOwnerThread() {
        FakePost focal = verifiedPost("focal", VerifiedType.User, "op-id", "op");
        focal.id = "focal-id";
        focal.entryId = "focal-id";

        FakePost stranger = verifiedPost("stranger reply", VerifiedType.User, "stranger-id", "stranger");
        stranger.id = "stranger-id";
        stranger.repliedPostId = "focal-id";

        filterByVerifiedType(items(focal), Set.of("User"), Set.of(), false, true);

        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) filterByVerifiedType(
                items(module("conversationthread-focal-id", item(stranger))),
                Set.of("User"),
                Set.of(),
                false,
                true
        );

        assertTrue(((List<?>) filtered).isEmpty());
        assertEquals(1, FilteredRepliesStore.shared().getCount("focal-id"));
        assertEquals(
                "stranger-id",
                FilteredRepliesStore.shared().getReplies("focal-id").get(0).getPostId()
        );
    }

    @Test
    public void hidesOwnReplyWhenParentAuthorUnknown() {
        FakePost orphan = verifiedPost("orphan", VerifiedType.User, "op-id", "op");
        orphan.id = "orphan-id";
        orphan.repliedPostId = "ghost-id";

        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) filterByVerifiedType(
                items(module("conversationthread-ghost-id", item(orphan))),
                Set.of("User"),
                Set.of(),
                false,
                true
        );

        assertTrue(((List<?>) filtered).isEmpty());
    }

    @Test
    public void hidesNestedSelfReplyInAnotherAuthorsThread() {
        FakePost focal = verifiedPost("focal", VerifiedType.NotVerified, "op-id", "op");
        focal.id = "focal-id";
        focal.entryId = "focal-id";

        FakePost first = verifiedPost("first", VerifiedType.User, "replier-id", "replier");
        first.id = "first-id";
        first.repliedPostId = "focal-id";

        FakePost nested = verifiedPost("nested", VerifiedType.User, "replier-id", "replier");
        nested.id = "nested-id";
        nested.repliedPostId = "first-id";

        filterByVerifiedType(items(focal), Set.of("User"), Set.of(), false, true);

        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) filterByVerifiedType(
                items(module("conversationthread-first-id", item(first), item(nested))),
                Set.of("User"),
                Set.of(),
                false,
                true
        );

        assertTrue(((List<?>) filtered).isEmpty());
        assertEquals(2, FilteredRepliesStore.shared().getCount("focal-id"));
    }

    @Test
    public void whitelistedAuthorBypassesVerificationTypeFilterByIdOrHandle() {
        FakePost whitelistedById = verifiedPost("keep by id", VerifiedType.User, "favorite-id", "favorite");
        FakePost whitelistedByHandle = verifiedPost("keep by handle", VerifiedType.User, "other-id", "favorite-handle");
        FakePost hidden = verifiedPost("hide", VerifiedType.User, "hidden-id", "hidden");

        Object filtered = filterByVerifiedType(
                items(whitelistedById, whitelistedByHandle, hidden),
                Set.of("User"),
                Set.of("favorite-id", "favorite-handle")
        );

        assertEquals(List.of(whitelistedById, whitelistedByHandle), filtered);
    }

    @Test
    public void filtersNestedVerificationAuthorsAndRepairsConversationIds() {
        FakePost hidden = verifiedPost("hidden", VerifiedType.User, "hidden-id", "hidden");
        FakePost kept = verifiedPost("kept", VerifiedType.NotVerified, "kept-id", "kept");
        hidden.id = "hidden-id";
        kept.id = "kept-id";
        FakeModule conversation = module("conversationthread-1", item(hidden), item(kept));
        conversation.displayType = new FakeVerticalConversation(List.of("hidden-id", "kept-id"));

        @SuppressWarnings("unchecked")
        List<Object> filtered = (List<Object>) filterByVerifiedType(
                items(conversation),
                Set.of("User"),
                Set.of()
        );

        FakeModule filteredConversation = (FakeModule) filtered.get(0);
        assertEquals(1, filteredConversation.children.size());
        assertSame(kept, filteredConversation.children.get(0).item);
        assertEquals(
                List.of("kept-id"),
                ((FakeVerticalConversation) filteredConversation.displayType).postIds
        );

        FilteredRepliesStore store = FilteredRepliesStore.shared();
        assertTrue(store.hasReplies("1"));
        assertEquals(1, store.getCount("1"));
        FilteredRepliesStore.FilteredReply reply = store.getReplies("1").get(0);
        assertEquals("hidden-id", reply.getPostId());
        assertEquals("hidden", reply.getAuthorScreenName());
        assertEquals("hidden", reply.getPostText());
    }

    @Test
    public void preservesMalformedAndUnknownItems() {
        Object unknown = new Object();
        FakeModule mixed = module(
                "conversationthread-1",
                item(post("inner-a")),
                item(unknown),
                item(new FakeRtbAd()),
                item(post("inner-b"))
        );
        List<Object> input = items(post("safe"), unknown, null, mixed, new FakeRtbAd(), post("kept"));

        List<?> result = (List<?>) NewXTimelineFilter.filterPromotedItems(input, true, MODELS);

        assertEquals(5, result.size());
        assertSame(input.get(0), result.get(0));
        assertSame(input.get(1), result.get(1));
        assertNull(result.get(2));

        FakeModule filteredMixed = (FakeModule) result.get(3);
        assertNotSame(mixed, filteredMixed);
        assertEquals(3, filteredMixed.children.size());
        assertSame(mixed.children.get(0), filteredMixed.children.get(0));
        assertSame(mixed.children.get(1), filteredMixed.children.get(1));
        assertSame(mixed.children.get(3), filteredMixed.children.get(2));

        assertSame(input.get(5), result.get(4));
    }

    @Test
    public void keepsItemWhenModelAccessThrows() {
        FakePost throwing = post("throwing");
        FakePost safe = post("safe");
        List<Object> input = items(throwing, new FakeRtbAd(), safe);

        List<?> result = (List<?>) NewXTimelineFilter.filterPromotedItems(input, true, THROWING_MODELS);

        assertEquals(2, result.size());
        assertSame(throwing, result.get(0));
        assertSame(safe, result.get(1));
    }

    @Test
    public void keepsModuleChildWhenModelAccessThrows() {
        FakeModule conversation = module(
                "conversationthread-1",
                item(post("throwing")),
                item(new FakeRtbAd()),
                item(post("ok"))
        );

        List<?> result = (List<?>) NewXTimelineFilter.filterPromotedItems(
                items(conversation),
                true,
                THROWING_MODELS
        );
        FakeModule filtered = (FakeModule) result.get(0);

        assertNotSame(conversation, filtered);
        assertEquals(2, filtered.children.size());
        assertSame(conversation.children.get(0), filtered.children.get(0));
        assertSame(conversation.children.get(2), filtered.children.get(1));
    }

    @Test
    public void preservesIdentityOfUnchangedPrefixAndSuffix() {
        FakePost p0 = post("p0");
        FakePost p1 = post("p1");
        FakePost p2 = post("p2");
        FakePost p3 = post("p3");
        List<Object> input = items(p0, p1, new FakeRtbAd(), p2, p3);

        List<?> result = (List<?>) NewXTimelineFilter.filterPromotedItems(input, true, MODELS);

        assertEquals(4, result.size());
        assertNotSame(input, result);
        assertSame(p0, result.get(0));
        assertSame(p1, result.get(1));
        assertSame(p2, result.get(2));
        assertSame(p3, result.get(3));
    }

    @Test
    public void keepsUnchangedNestedModuleInstance() {
        FakeModule inner = module("conversationthread-1", item(post("a")), item(post("b")));
        FakeModule outer = module("conversationthread-2", item(inner), item(new FakeRtbAd()));

        List<?> result = (List<?>) NewXTimelineFilter.filterPromotedItems(items(outer), true, MODELS);
        FakeModule filteredOuter = (FakeModule) result.get(0);

        assertNotSame(outer, filteredOuter);
        assertEquals(1, filteredOuter.children.size());
        assertSame(inner, filteredOuter.children.get(0).item);
    }

    @Test
    public void unchangedNonListIterableReturnsSameInstance() {
        FakeIterable input = new FakeIterable(items(post("a"), post("b")));

        assertSame(input, NewXTimelineFilter.filterPromotedItems(input, true, MODELS));
    }

    @Test
    public void changedNonListIterableBuildsListInOrder() {
        FakeIterable input = new FakeIterable(items(post("a"), new FakeRtbAd(), post("b"), post("c")));

        Object filtered = NewXTimelineFilter.filterPromotedItems(input, true, MODELS);

        assertTrue(filtered instanceof List);
        List<?> result = (List<?>) filtered;
        assertEquals(3, result.size());
        assertSame(input.values.get(0), result.get(0));
        assertSame(input.values.get(2), result.get(1));
        assertSame(input.values.get(3), result.get(2));
    }

    @Test
    public void filtersRealisticLargeTimeline() {
        List<Object> input = new ArrayList<>();
        int postCount = 0;
        final int total = 5000;
        for (int i = 0; i < total; i++) {
            switch (i % 50) {
                case 5:
                    input.add(new FakeRtbAd());
                    break;
                case 13:
                    input.add(module("who-to-follow-" + i, item(post("suggested-" + i))));
                    break;
                case 29:
                    input.add(module(
                            "conversationthread-" + i,
                            item(post("a-" + i)),
                            item(new FakeRtbAd()),
                            item(post("b-" + i))
                    ));
                    break;
                default:
                    input.add(post("post-" + postCount));
                    postCount++;
                    break;
            }
        }
        assertEquals(4700, postCount);

        Object promotedResult = NewXTimelineFilter.filterPromotedItems(input, true, MODELS);
        assertEquals(4900, ((List<?>) promotedResult).size());

        List<?> result = (List<?>) NewXTimelineFilter.filterWhoToFollow(promotedResult, true, MODELS);
        assertEquals(4800, result.size());
        assertSame(input.get(0), result.get(0));

        int standalonePosts = 0;
        int conversationModules = 0;
        int expectedPostNumber = 0;
        for (Object entry : result) {
            if (entry instanceof FakeModule) {
                FakeModule module = (FakeModule) entry;
                conversationModules++;
                assertTrue(module.entryId.startsWith("conversationthread-"));
                assertEquals(2, module.children.size());
                assertTrue(((FakePost) module.children.get(0).item).text.startsWith("a-"));
                assertTrue(((FakePost) module.children.get(1).item).text.startsWith("b-"));
            } else {
                assertTrue(entry instanceof FakePost);
                assertEquals("post-" + expectedPostNumber, ((FakePost) entry).text);
                expectedPostNumber++;
                standalonePosts++;
            }
        }
        assertEquals(100, conversationModules);
        assertEquals(4700, standalonePosts);
        assertEquals(4700, expectedPostNumber);
    }

    @Test
    public void promotedEntryIdUsesTokenSafeCaseInsensitiveBoundaries() {
        assertFalse(NewXTimelineFilter.isPromotedEntryId("heartbeat-123"));
        assertFalse(NewXTimelineFilter.isPromotedEntryId("thread-12345"));
        assertFalse(NewXTimelineFilter.isPromotedEntryId("unpromoted-post-1"));
        assertFalse(NewXTimelineFilter.isPromotedEntryId("badge-head-read-1"));

        assertTrue(NewXTimelineFilter.isPromotedEntryId("rtb-123"));
        assertTrue(NewXTimelineFilter.isPromotedEntryId("home-rtb-456"));
        assertTrue(NewXTimelineFilter.isPromotedEntryId("PROMOTED-tweet-1"));
        assertTrue(NewXTimelineFilter.isPromotedEntryId("promotedtweet-999"));
        assertTrue(NewXTimelineFilter.isPromotedEntryId("timeline-ad-456"));
        assertTrue(NewXTimelineFilter.isPromotedEntryId("ad-789"));
        assertTrue(NewXTimelineFilter.isPromotedEntryId("SUPERHERO-1"));
    }

    @Test
    public void blankTrendPromotedDescriptionIsNotTreatedAsPromoted() {
        FakeTrend blankDescTrend = new FakeTrend();
        blankDescTrend.entryId = "trend-organic-1";
        blankDescTrend.promotedDescription = "   ";

        List<Object> input = items(blankDescTrend);
        assertSame(input, NewXTimelineFilter.filterPromotedItems(input, true, MODELS));
    }

    @Test
    public void removesPromotedUsersAndPrompts() {
        FakeUser promotedUser = new FakeUser();
        promotedUser.entryId = "user-1";
        promotedUser.promotedMetadata = new Object();

        FakeUser organicUser = new FakeUser();
        organicUser.entryId = "user-2";

        FakePrompt promotedPrompt = new FakePrompt();
        promotedPrompt.entryId = "promoted-prompt-1";

        FakePrompt organicPrompt = new FakePrompt();
        organicPrompt.entryId = "messageprompt-welcome";

        List<Object> input = items(promotedUser, organicUser, promotedPrompt, organicPrompt);
        Object filtered = NewXTimelineFilter.filterPromotedItems(input, true, MODELS);
        assertEquals(List.of(organicUser, organicPrompt), filtered);
    }

    @Test
    public void hidesAllSevenRecommendationModulesWhenSelected() {
        FakeModule stories = module("stories-today-1", item(post("news")));
        FakeModule community = module("community-to-join-1", item(post("comm")));
        FakeModule subscribe = module("who-to-subscribe-1", item(post("sub")));
        FakeModule bookmarked = module("bookmarked-revisit-1", item(post("bm")));
        FakeModule pinned = module("pinned-tweets-1", item(post("pin")));
        FakeModule promptModule = module("messageprompt-promo-1", item(post("promo")));
        FakePrompt promptItem = new FakePrompt();
        promptItem.entryId = "messageprompt-banner-2";
        FakeModule topPeople = module("toptabsrpusermodule-1", item(post("person")));
        FakePost organic = post("organic");

        List<Object> input = items(
                stories, community, subscribe, bookmarked, pinned,
                promptModule, promptItem, topPeople, organic
        );

        Set<String> allSeven = Set.of(
                NewXTimelineFilter.REC_MODULE_STORIES,
                NewXTimelineFilter.REC_MODULE_COMMUNITY_TO_JOIN,
                NewXTimelineFilter.REC_MODULE_WHO_TO_SUBSCRIBE,
                NewXTimelineFilter.REC_MODULE_BOOKMARKED,
                NewXTimelineFilter.REC_MODULE_PINNED_TWEETS,
                NewXTimelineFilter.REC_MODULE_MESSAGE_PROMPT,
                NewXTimelineFilter.REC_MODULE_TOP_PEOPLE_SEARCH
        );
        assertEquals(List.of(organic), NewXTimelineFilter.filterRecommendationModules(input, allSeven, MODELS));
        assertSame(input, NewXTimelineFilter.filterRecommendationModules(input, Set.of(), MODELS));
    }

    @Test
    public void filtersRepostsQuotesAndSocialProofPostTypes() {
        FakePost forYouRepost = post("repost fy");
        forYouRepost.repost = true;
        forYouRepost.clientEventInfo = "ClientEventInfo(section=for_you, component=suggest_ranked_organic_tweet)";

        FakePost followingRepost = post("repost following");
        followingRepost.repost = true;
        followingRepost.clientEventInfo = "ClientEventInfo(section=following)";

        FakePost quotePost = post("quote");
        quotePost.quote = true;

        FakePost socialProofPost = post("liked by bob");
        socialProofPost.socialProof = true;

        FakePost normal = post("normal");
        List<Object> input = items(forYouRepost, followingRepost, quotePost, socialProofPost, normal);

        assertEquals(
                List.of(followingRepost, quotePost, socialProofPost, normal),
                NewXTimelineFilter.filterPostTypes(input, NewXTimelineFilter.HIDE_REPOSTS_FOR_YOU, false, false, MODELS)
        );
        assertEquals(
                List.of(quotePost, socialProofPost, normal),
                NewXTimelineFilter.filterPostTypes(input, NewXTimelineFilter.HIDE_REPOSTS_ALL, false, false, MODELS)
        );
        assertEquals(
                List.of(forYouRepost, followingRepost, normal),
                NewXTimelineFilter.filterPostTypes(input, NewXTimelineFilter.HIDE_REPOSTS_OFF, true, true, MODELS)
        );
    }

    @Test
    public void repostWrapperAndQuotedPostCannotBypassKeywordAiOrVerifiedFilters() {
        FakePost cleanEffective = post("clean effective post");
        cleanEffective.authorScreenName = "cleanuser";
        cleanEffective.authorVerifiedType = VerifiedType.NotVerified;

        FakePost wrapper = post("RT wrapper");
        wrapper.authorScreenName = "blockedreposter";
        wrapper.authorVerifiedType = VerifiedType.User;
        wrapper.disclosure = new FakeDisclosure(true, AiSource.UserMarked);
        cleanEffective.wrapperPost = wrapper;

        FakePost quotedHolder = post("commentary");
        FakePost quoted = post("contains forbidden phrase");
        quoted.disclosure = new FakeDisclosure(true, AiSource.AutoDetected);
        quotedHolder.quotedPost = quoted;

        // Wrapper username rule catches reposts by muted reposter.
        assertTrue(((List<?>) filterByUsernameKeyword(items(cleanEffective), "blockedreposter")).isEmpty());
        // Quoted content rule catches muted phrase inside quoted post.
        assertTrue(((List<?>) filterByContentKeyword(items(quotedHolder), "forbidden")).isEmpty());
        // Wrapper & quoted AI disclosures are both caught.
        assertTrue(((List<?>) NewXTimelineFilter.filterAiGeneratedPosts(
                items(cleanEffective, quotedHolder),
                Set.of("UserMarked", "AutoDetected"),
                MODELS
        )).isEmpty());
        // Verified wrapper catches verified reposter reposting non-verified author.
        assertTrue(((List<?>) filterByVerifiedType(
                items(cleanEffective),
                Set.of("User"),
                Set.of()
        )).isEmpty());
    }

    @Test
    public void verifiedFilterAutoAllowsFollowedAccountsWhenEnabled() {
        FakePost followedBlue = verifiedPost("friend", VerifiedType.User, "f-id", "friend");
        followedBlue.authorFollowed = true;
        FakePost strangerBlue = verifiedPost("stranger", VerifiedType.User, "s-id", "stranger");
        strangerBlue.authorFollowed = false;

        List<Object> input = items(followedBlue, strangerBlue);
        assertEquals(
                List.of(followedBlue),
                NewXTimelineFilter.filterPostsByVerifiedType(
                        input, Set.of("User"), true, true, Set.of(), true, MODELS
                )
        );
        assertEquals(
                List.of(),
                NewXTimelineFilter.filterPostsByVerifiedType(
                        input, Set.of("User"), true, true, Set.of(), false, MODELS
                )
        );
    }

    @Test
    public void keywordAndAiFiltersRunBeforeFilteredRepliesRecording() {
        FakePost keywordMatchedVerified = verifiedPost("contains spam", VerifiedType.User, "v1", "v1");
        keywordMatchedVerified.id = "kw-v1";
        FakePost aiMatchedVerified = verifiedPost("ai text", VerifiedType.User, "v2", "v2");
        aiMatchedVerified.id = "ai-v2";
        aiMatchedVerified.disclosure = new FakeDisclosure(true, AiSource.UserMarked);
        FakePost pureVerified = verifiedPost("normal verified reply", VerifiedType.User, "v3", "v3");
        pureVerified.id = "pure-v3";
        FakePost kept = verifiedPost("kept", VerifiedType.NotVerified, "k1", "k1");
        kept.id = "kept-1";

        FakeModule conversation = module(
                "profile-conversation-555-tweet-1",
                item(keywordMatchedVerified),
                item(aiMatchedVerified),
                item(pureVerified),
                item(kept)
        );

        assertEquals("555", NewXTimelineFilter.extractConversationRootPostId("profile-conversation-555-tweet-1"));

        PostFilterRule spamRule = new PostFilterRule("spam", "spam", true, false, true);
        NewXTimelineFilter.filterTimelineItems(
                items(conversation),
                false,
                false,
                PostFilterRuleStore.snapshotOf(List.of(spamRule)),
                Set.of("UserMarked"),
                false,
                false,
                Set.of("User"),
                Set.of(),
                false,
                true,
                MODELS,
                null
        );

        // Only pureVerified should be recorded into FilteredRepliesStore; keyword & AI removals must not be.
        assertEquals(1, FilteredRepliesStore.shared().getCount("555"));
        assertEquals("pure-v3", FilteredRepliesStore.shared().getReplies("555").get(0).getPostId());
    }

    @Test
    public void postFilterV3FiltersByMediaLanguageHashtagsAndTimelineScope() {
        FakePost forYouVideo = post("check this clip");
        forYouVideo.clientEventInfo = "ClientEventInfo(section=for_you, component=suggest_ranked_organic_tweet)";
        forYouVideo.media = List.of("MediaContentVideo(mediaId=10)");
        forYouVideo.lang = "en";

        FakePost followingVideo = post("check this clip");
        followingVideo.clientEventInfo = "ClientEventInfo(section=following)";
        followingVideo.media = List.of("MediaContentVideo(mediaId=11)");
        followingVideo.lang = "en";

        FakePost japanesePost = post("おはようございます");
        japanesePost.clientEventInfo = "ClientEventInfo(section=for_you)";
        japanesePost.lang = "ja";

        FakePost cardPost = post("read article");
        cardPost.legacyCard = true;
        cardPost.lang = "en";

        FakePost hashtagPost = post("art drop today");
        hashtagPost.hashtags = List.of("drawkun");
        hashtagPost.lang = "en";

        FakePost searchPost = post("spoiler alert");
        searchPost.clientEventInfo = "ClientEventInfo(section=search, component=result)";

        FakePost replySpoiler = post("spoiler in replies");
        FakeModule replyModule = module("conversationthread-999", item(replySpoiler));

        // 1. Standalone VIDEOS rule scoped to FOR_YOU hides only forYouVideo, keeps followingVideo.
        PostFilterRule fyVideos = new PostFilterRule(
                "v3-1", "", false, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.VIDEOS, PostFilterRule.TimelineScope.FOR_YOU, "", 0L, true
        );
        assertEquals(
                List.of(followingVideo),
                NewXTimelineFilter.filterPostsByKeyword(
                        items(forYouVideo, followingVideo),
                        true,
                        PostFilterRuleStore.snapshotOf(List.of(fyVideos)),
                        MODELS
                )
        );

        // 2. Standalone language rule ("ja") hides Japanese post, keeps English post.
        PostFilterRule jaOnly = new PostFilterRule(
                "v3-2", "", false, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "ja", 0L, true
        );
        assertEquals(
                List.of(followingVideo),
                NewXTimelineFilter.filterPostsByKeyword(
                        items(japanesePost, followingVideo),
                        true,
                        PostFilterRuleStore.snapshotOf(List.of(jaOnly)),
                        MODELS
                )
        );

        // 3. Standalone LINKS_OR_CARDS hides legacyCard post, keeps plain hashtagPost.
        PostFilterRule cardsOnly = new PostFilterRule(
                "v3-3", "", false, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.LINKS_OR_CARDS, PostFilterRule.TimelineScope.ALL, "", 0L, true
        );
        assertEquals(
                List.of(hashtagPost),
                NewXTimelineFilter.filterPostsByKeyword(
                        items(cardPost, hashtagPost),
                        true,
                        PostFilterRuleStore.snapshotOf(List.of(cardsOnly)),
                        MODELS
                )
        );

        // 4. Hashtag rule catches explicit HashtagEntity list with leading '#' stripped.
        PostFilterRule hashtagRule = new PostFilterRule(
                "v3-4", "#drawkun", false, false, false, false, true,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.ALL, "", 0L, true
        );
        assertEquals(
                List.of(cardPost),
                NewXTimelineFilter.filterPostsByKeyword(
                        items(hashtagPost, cardPost),
                        true,
                        PostFilterRuleStore.snapshotOf(List.of(hashtagRule)),
                        MODELS
                )
        );

        // 5. Per-timeline SEARCH & REPLIES scopes match only their respective contexts.
        PostFilterRule searchSpoiler = new PostFilterRule(
                "v3-5", "spoiler", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.SEARCH, "", 0L, true
        );
        assertEquals(
                List.of(replyModule),
                NewXTimelineFilter.filterPostsByKeyword(
                        items(searchPost, replyModule),
                        true,
                        PostFilterRuleStore.snapshotOf(List.of(searchSpoiler)),
                        MODELS
                )
        );

        PostFilterRule repliesSpoiler = new PostFilterRule(
                "v3-6", "spoiler", true, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.ANY, PostFilterRule.TimelineScope.REPLIES, "", 0L, true
        );
        assertEquals(
                List.of(searchPost),
                NewXTimelineFilter.filterPostsByKeyword(
                        items(searchPost, replyModule),
                        true,
                        PostFilterRuleStore.snapshotOf(List.of(repliesSpoiler)),
                        MODELS
                )
        );

        // 6. Repost of a photo is NOT falsely hidden by TEXT_ONLY even when wrapper has no media.
        FakePost photoPost = post("look at this photo");
        photoPost.media = List.of("MediaContentImage(mediaId=42)");
        FakePost rtWrapper = post("RT @alice: look at this photo");
        photoPost.wrapperPost = rtWrapper;
        FakePost pureText = post("just words");

        PostFilterRule textOnlyRule = new PostFilterRule(
                "v3-7", "", false, false, false, false, false,
                PostFilterRule.MatchMode.SUBSTRING, false,
                PostFilterRule.MediaFilter.TEXT_ONLY, PostFilterRule.TimelineScope.ALL, "", 0L, true
        );
        assertEquals(
                List.of(photoPost),
                NewXTimelineFilter.filterPostsByKeyword(
                        items(photoPost, pureText),
                        true,
                        PostFilterRuleStore.snapshotOf(List.of(textOnlyRule)),
                        MODELS
                )
        );
    }

    @SuppressWarnings("unchecked")
    private static List<Object> filterDiscoverMore(Object... values) {
        return (List<Object>) NewXTimelineFilter.filterDiscoverMore(items(values), true, MODELS);
    }

    @SuppressWarnings("unchecked")
    private static List<Object> filterWhoToFollow(Object... values) {
        return (List<Object>) NewXTimelineFilter.filterWhoToFollow(items(values), true, MODELS);
    }

    private static List<Object> items(Object... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    private static FakePost post(String text) {
        return new FakePost(text);
    }
    private static FakePost verifiedPost(
            String text,
            VerifiedType verifiedType,
            String authorId,
            String authorScreenName
    ) {
        FakePost post = new FakePost(text);
        post.authorVerifiedType = verifiedType;
        post.authorId = authorId;
        post.authorScreenName = authorScreenName;
        return post;
    }

    private static FakePost reply(String text, String authorScreenName, String... mentionScreenNames) {
        FakePost post = new FakePost(text);
        post.repliedPostId = "replied-parent-id";
        post.authorScreenName = authorScreenName;
        List<FakeMention> mentions = new ArrayList<>();
        int searchFrom = 0;
        for (String screenName : mentionScreenNames) {
            String token = "@" + screenName;
            int start = text.indexOf(token, searchFrom);
            if (start < 0) {
                throw new IllegalArgumentException("Mention " + token + " not found in " + text);
            }
            mentions.add(new FakeMention(start, start + token.length(), screenName));
            searchFrom = start + token.length();
        }
        post.mentions = mentions;
        return post;
    }

    private static Object filterByContentKeyword(List<Object> input, String phrase) {
        PostFilterRule rule = new PostFilterRule("content-" + phrase, phrase, true, false, true);
        return NewXTimelineFilter.filterPostsByKeyword(
                input,
                true,
                PostFilterRuleStore.snapshotOf(List.of(rule)),
                MODELS
        );
    }

    private static Object filterByUsernameKeyword(List<Object> input, String phrase) {
        PostFilterRule rule = new PostFilterRule("username-" + phrase, phrase, false, true, true);
        return NewXTimelineFilter.filterPostsByKeyword(
                input,
                true,
                PostFilterRuleStore.snapshotOf(List.of(rule)),
                MODELS
        );
    }
    private static Object filterByVerifiedType(
            List<Object> input,
            Set<String> typesToHide,
            Set<String> whitelist
    ) {
        return filterByVerifiedType(input, typesToHide, whitelist, true, true);
    }

    private static List<?> filterVerifiedMemoized(
            List<Object> input,
            Set<String> typesToHide,
            FakeModelAccess models,
            NewXTimelineFilter.ResultMemo memo
    ) {
        return (List<?>) NewXTimelineFilter.filterTimelineItems(
                input, false, false, null, Set.of(), false, typesToHide, Set.of(), true, true, models, memo
        );
    }

    private static Object filterByVerifiedType(
            List<Object> input,
            Set<String> typesToHide,
            Set<String> whitelist,
            boolean filterTimeline,
            boolean filterThread
    ) {
        return NewXTimelineFilter.filterPostsByVerifiedType(
                input,
                typesToHide,
                filterTimeline,
                filterThread,
                whitelist,
                MODELS
        );
    }
    private enum VerifiedType {
        Business,
        Government,
        User,
        Unknown,
        NotVerified
    }

    private static FakeModuleItem item(Object value) {
        return new FakeModuleItem(value, false);
    }

    private static FakeModule module(String entryId, FakeModuleItem... children) {
        return new FakeModule(entryId, new ArrayList<>(Arrays.asList(children)));
    }

    private enum AiSource {
        UserMarked,
        AutoDetected
    }

    private static final class FakePost {
        private final String text;
        private String id = "post-id";
        private String entryId = "post-1";
        private String repliedPostId;
        private Object promotedMetadata;
        private Object clientEventInfo;
        private FakeDisclosure disclosure;
        private String authorScreenName;
        private String authorName;
        private String authorId;
        private VerifiedType authorVerifiedType;
        private boolean authorFollowed;
        private List<String> urls;
        private List<Object> media;
        private boolean legacyCard;
        private String lang;
        private List<String> hashtags;
        private FakePost wrapperPost;
        private FakePost quotedPost;
        private boolean repost;
        private boolean quote;
        private boolean socialProof;
        private boolean reply;
        private List<FakeMention> mentions;

        private FakePost(String text) {
            this.text = text;
        }
    }

    private static final class FakeUser {
        private String entryId;
        private Object clientEventInfo;
        private Object promotedMetadata;
    }

    private static final class FakePrompt {
        private String entryId;
        private Object clientEventInfo;
    }

    private static final class FakeMention {
        private final int start;
        private final int end;
        private final String screenName;

        private FakeMention(int start, int end, String screenName) {
            this.start = start;
            this.end = end;
            this.screenName = screenName;
        }
    }

    private static final class FakeRtbAd {
    }

    private static final class FakeDisclosure {
        private final boolean aiGenerated;
        private final AiSource source;

        private FakeDisclosure(boolean aiGenerated, AiSource source) {
            this.aiGenerated = aiGenerated;
            this.source = source;
        }
    }

    private static final class FakeModuleItem {
        private final Object item;
        private final boolean dispensable;

        private FakeModuleItem(Object item, boolean dispensable) {
            this.item = item;
            this.dispensable = dispensable;
        }
    }

    private static final class FakeModule {
        private final String entryId;
        private final List<FakeModuleItem> children;
        private Object displayType;

        private FakeModule(String entryId, List<FakeModuleItem> children) {
            this.entryId = entryId;
            this.children = children;
        }
    }

    private static final class FakeVerticalConversation {
        private final List<?> postIds;

        private FakeVerticalConversation(List<?> postIds) {
            this.postIds = postIds;
        }
    }

    private static final class FakeTrend {
        private String entryId;
        private Object clientEventInfo;
        private Object promotedMetadata;
        private String promotedDescription;
    }

    private static final class FakeEventSummary {
        private String entryId;
        private Object clientEventInfo;
        private Object promotedMetadata;
    }

    private static class FakeModelAccess extends TimelineModelAccess {
        @Override boolean isModuleItem(Object value) { return value instanceof FakeModuleItem; }
        @Override boolean isPost(Object value) { return value instanceof FakePost; }
        @Override boolean isModule(Object value) { return value instanceof FakeModule; }
        @Override boolean isRtbImageAd(Object value) { return value instanceof FakeRtbAd; }
        @Override boolean isTrend(Object value) { return value instanceof FakeTrend; }
        @Override String getTrendEntryId(Object trend) { return ((FakeTrend) trend).entryId; }
        @Override Object getTrendClientEventInfo(Object trend) { return ((FakeTrend) trend).clientEventInfo; }
        @Override Object getTrendPromotedMetadata(Object trend) { return ((FakeTrend) trend).promotedMetadata; }
        @Override String getTrendPromotedDescription(Object trend) { return ((FakeTrend) trend).promotedDescription; }
        @Override boolean isEventSummary(Object value) { return value instanceof FakeEventSummary; }
        @Override String getEventSummaryEntryId(Object eventSummary) { return ((FakeEventSummary) eventSummary).entryId; }
        @Override Object getEventSummaryClientEventInfo(Object eventSummary) { return ((FakeEventSummary) eventSummary).clientEventInfo; }
        @Override Object getEventSummaryPromotedMetadata(Object eventSummary) { return ((FakeEventSummary) eventSummary).promotedMetadata; }
        @Override boolean isUser(Object value) { return value instanceof FakeUser; }
        @Override String getUserEntryId(Object user) { return ((FakeUser) user).entryId; }
        @Override Object getUserClientEventInfo(Object user) { return ((FakeUser) user).clientEventInfo; }
        @Override Object getUserPromotedMetadata(Object user) { return ((FakeUser) user).promotedMetadata; }
        @Override boolean isPrompt(Object value) { return value instanceof FakePrompt; }
        @Override String getPromptEntryId(Object prompt) { return ((FakePrompt) prompt).entryId; }
        @Override Object getPromptClientEventInfo(Object prompt) { return ((FakePrompt) prompt).clientEventInfo; }
        @Override Object getModuleItem(Object wrapper) { return ((FakeModuleItem) wrapper).item; }
        @Override boolean isModuleItemDispensable(Object wrapper) {
            return ((FakeModuleItem) wrapper).dispensable;
        }
        @Override Object copyModuleItem(Object wrapper, Object item, boolean dispensable) {
            return new FakeModuleItem(item, dispensable);
        }
        @Override List<?> getModuleChildren(Object module) { return ((FakeModule) module).children; }
        @Override Object getModuleDisplayType(Object module) { return ((FakeModule) module).displayType; }
        @Override Object copyModule(Object module, List<?> children, Object displayType) {
            List<FakeModuleItem> copied = new ArrayList<>();
            for (Object child : children) copied.add((FakeModuleItem) child);
            FakeModule copy = new FakeModule(((FakeModule) module).entryId, copied);
            copy.displayType = displayType;
            return copy;
        }
        @Override Object getPostId(Object post) { return ((FakePost) post).id; }
        @Override Object getPostRepliedPostId(Object post) {
            return ((FakePost) post).repliedPostId;
        }
        @Override boolean isVerticalConversation(Object displayType) {
            return displayType instanceof FakeVerticalConversation;
        }
        @Override List<?> getVerticalConversationPostIds(Object displayType) {
            return ((FakeVerticalConversation) displayType).postIds;
        }
        @Override Object copyVerticalConversation(Object displayType, List<?> postIds) {
            return new FakeVerticalConversation(postIds);
        }
        @Override String getModuleEntryId(Object module) { return ((FakeModule) module).entryId; }
        @Override String getPostEntryId(Object post) { return ((FakePost) post).entryId; }
        @Override Object getPostPromotedMetadata(Object post) {
            return ((FakePost) post).promotedMetadata;
        }
        @Override Object getPostClientEventInfo(Object post) {
            return ((FakePost) post).clientEventInfo;
        }
        @Override String getPostText(Object post) { return ((FakePost) post).text; }
        @Override List<?> getPostMentions(Object post) { return ((FakePost) post).mentions; }
        @Override int getMentionStartIdx(Object mention) { return ((FakeMention) mention).start; }
        @Override int getMentionEndIdx(Object mention) { return ((FakeMention) mention).end; }
        @Override String getMentionScreenName(Object mention) {
            return ((FakeMention) mention).screenName;
        }
        @Override String getPostAuthorScreenName(Object post) {
            return ((FakePost) post).authorScreenName;
        }
        @Override Object getPostAuthorVerifiedType(Object post) {
            return ((FakePost) post).authorVerifiedType;
        }
        @Override String getPostAuthorId(Object post) {
            return ((FakePost) post).authorId;
        }
        @Override Object getEffectiveCanonicalPost(Object post) { return post; }
        @Override Object getWrapperCanonicalPost(Object post) { return ((FakePost) post).wrapperPost; }
        @Override Object getQuotedCanonicalPost(Object post) { return ((FakePost) post).quotedPost; }
        @Override String getCanonicalPostText(Object canonicalPost) { return ((FakePost) canonicalPost).text; }
        @Override String getCanonicalPostAuthorScreenName(Object canonicalPost) {
            return ((FakePost) canonicalPost).authorScreenName;
        }
        @Override String getCanonicalPostAuthorName(Object canonicalPost) {
            return ((FakePost) canonicalPost).authorName;
        }
        @Override Object getCanonicalPostAuthorVerifiedType(Object canonicalPost) {
            return ((FakePost) canonicalPost).authorVerifiedType;
        }
        @Override String getCanonicalPostAuthorId(Object canonicalPost) {
            return ((FakePost) canonicalPost).authorId;
        }
        @Override boolean isCanonicalPostAuthorFollowed(Object canonicalPost) {
            return ((FakePost) canonicalPost).authorFollowed;
        }
        @Override List<?> getCanonicalPostUrls(Object canonicalPost) {
            return ((FakePost) canonicalPost).urls;
        }
        @Override Iterable<?> getCanonicalPostMedia(Object canonicalPost) {
            return ((FakePost) canonicalPost).media;
        }
        @Override boolean hasCanonicalPostLegacyCard(Object canonicalPost) {
            return ((FakePost) canonicalPost).legacyCard;
        }
        @Override String getCanonicalPostLang(Object canonicalPost) {
            return ((FakePost) canonicalPost).lang;
        }
        @Override List<?> getCanonicalPostHashtags(Object canonicalPost) {
            return ((FakePost) canonicalPost).hashtags;
        }
        @Override boolean isPostRepost(Object post) { return ((FakePost) post).repost; }
        @Override boolean isPostQuote(Object post) { return ((FakePost) post).quote; }
        @Override boolean isPostSocialProof(Object post) { return ((FakePost) post).socialProof; }
        @Override Object getContentDisclosure(Object post) { return ((FakePost) post).disclosure; }
        @Override Object getWrapperContentDisclosure(Object post) {
            FakePost wrapper = ((FakePost) post).wrapperPost;
            return wrapper != null ? wrapper.disclosure : null;
        }
        @Override Object getQuotedContentDisclosure(Object post) {
            FakePost quoted = ((FakePost) post).quotedPost;
            return quoted != null ? quoted.disclosure : null;
        }
        @Override boolean hasAiGeneratedDisclosure(Object disclosure) {
            return ((FakeDisclosure) disclosure).aiGenerated;
        }
        @Override Object getAiDetectionSource(Object disclosure) {
            return ((FakeDisclosure) disclosure).source;
        }
    }

    private static final class CountingModelAccess extends FakeModelAccess {
        private int postTextReads;
        private int postMentionReads;
        private int authorScreenNameReads;
        private int postIdReads;
        private int postAuthorIdReads;
        private int repliedPostIdReads;
        private int moduleItemReads;
        private boolean failFirstModuleItemRead;
        private boolean failFirstPostAuthorIdRead;

        @Override Object getModuleItem(Object wrapper) {
            moduleItemReads++;
            if (failFirstModuleItemRead && moduleItemReads == 1) {
                throw new IllegalStateException("module child unavailable during authorship prepass");
            }
            return super.getModuleItem(wrapper);
        }

        @Override Object getPostId(Object post) {
            postIdReads++;
            return super.getPostId(post);
        }

        @Override Object getPostRepliedPostId(Object post) {
            repliedPostIdReads++;
            return super.getPostRepliedPostId(post);
        }

        @Override String getPostAuthorId(Object post) {
            postAuthorIdReads++;
            if (failFirstPostAuthorIdRead && postAuthorIdReads == 1) {
                throw new IllegalStateException("post author unavailable during authorship prepass");
            }
            return super.getPostAuthorId(post);
        }

        @Override String getPostText(Object post) {
            postTextReads++;
            return super.getPostText(post);
        }

        @Override List<?> getPostMentions(Object post) {
            postMentionReads++;
            return super.getPostMentions(post);
        }

        @Override String getPostAuthorScreenName(Object post) {
            authorScreenNameReads++;
            return super.getPostAuthorScreenName(post);
        }
    }

    private static final class UnsupportedDisclosureModelAccess extends FakeModelAccess {
        @Override
        Object getContentDisclosure(Object post) {
            throw new ClassCastException("unsupported post-result variant");
        }
    }

    private static final class FakeIterable implements Iterable<Object> {
        private final List<Object> values;

        private FakeIterable(List<Object> values) {
            this.values = values;
        }

        @Override
        public Iterator<Object> iterator() {
            return values.iterator();
        }
    }

    private static final class ThrowingModelAccess extends FakeModelAccess {
        @Override
        String getPostEntryId(Object post) {
            if (post instanceof FakePost) {
                FakePost fake = (FakePost) post;
                if ("throwing".equals(fake.text)) {
                    throw new IllegalStateException("entry id unavailable");
                }
            }
            return super.getPostEntryId(post);
        }
    }
}
