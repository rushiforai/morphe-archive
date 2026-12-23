/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.tumblr.rumblr.model.TimelineObject;
import com.tumblr.rumblr.model.TimelineObjectType;
import com.tumblr.rumblr.model.post.blocks.ImageBlock;
import com.tumblr.rumblr.model.post.blocks.TextBlock;
import com.tumblr.rumblr.model.post.blocks.VideoBlock;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.HiddenWords;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.tumblr.settings.TextSettings;

/** What the post switches take out of a page: reblogs, posts by kind, and posts with a hidden word. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PostRulesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void everyPatchIsIn() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        Settings.HIDE_ADS.save(false);
    }

    @After
    public void restore() {
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.HIDE_ADS.resetToDefault();
        Settings.HIDE_REBLOGS.resetToDefault();
        Settings.HIDE_OWN_REBLOGS.resetToDefault();
        Settings.HIDE_LIKED_POSTS.resetToDefault();
        Settings.KEEP_TAGGED_REBLOGS.resetToDefault();
        Settings.KEEP_REBLOGS_WITH_CONTENT.resetToDefault();
        Settings.KEEP_COMMUNITY_REBLOGS.resetToDefault();
        Settings.HIDE_VIDEO_POSTS.resetToDefault();
        Settings.HIDE_PHOTO_POSTS.resetToDefault();
        Settings.HIDE_TEXT_POSTS.resetToDefault();
        Settings.HIDE_POSTS_WITH_WORDS.resetToDefault();
        Settings.WORDS_CURRENT_TEXT.resetToDefault();
        Settings.WORDS_REBLOG_TRAIL.resetToDefault();
        Settings.WORDS_TAGS.resetToDefault();
        Settings.WORDS_SUMMARY.resetToDefault();
        Settings.HIDE_FILTERED_POSTS.resetToDefault();
        TextSettings.HIDDEN_WORDS.resetToDefault();
        TextSettings.ALLOWED_WORDS.resetToDefault();
        TextSettings.REBLOG_ALLOWED_BLOGS.resetToDefault();
        HookStatus.clear();
    }

    private static final TimelineObject TEXT = TimelineItems.postWith(new TextBlock("hello"));
    private static final TimelineObject PHOTO = TimelineItems.postWith(new ImageBlock(), new TextBlock("caption"));
    private static final TimelineObject VIDEO = TimelineItems.postWith(new ImageBlock(), new VideoBlock());
    private static final TimelineObject YOUTUBE = TimelineItems.postWith(new VideoBlock.YouTube());

    private static List<?> shown(Object... items) {
        return TimelineFilter.filter(Arrays.asList(items));
    }

    @Test
    public void withEverySwitchOffEveryPostStays() {
        List<Object> page = Arrays.asList(TEXT, PHOTO, VIDEO,
                TimelineItems.filteredPost(Collections.singletonList("spoilers"), null));
        assertSame(page, TimelineFilter.filter(page));
    }

    /** A post Tumblr covers for a filtered tag or word goes, and one with an empty note stays. */
    @Test
    public void hideFilteredPostsTakesOutWhatTumblrWouldCover() {
        Settings.HIDE_FILTERED_POSTS.save(true);
        TimelineObject tagged = TimelineItems.filteredPost(Collections.singletonList("spoilers"), Collections.emptyList(),
                new TextBlock("covered"));
        TimelineObject worded = TimelineItems.filteredPost(null, Collections.singletonList("finale"), new ImageBlock());
        TimelineObject empty = TimelineItems.filteredPost(Collections.emptyList(), Collections.singletonList(null));
        HookStatus.clear();
        assertEquals(Arrays.asList(TEXT, empty, PHOTO), shown(TEXT, tagged, empty, worded, PHOTO));
        String report = String.join(" | ", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.HIDE_FILTERED_POSTS) && report.contains("post removed 2"));
    }

    /** Without the bridge's capability the switch does nothing, even when it's on. */
    @Test
    public void hideFilteredPostsNeedsItsBridge() {
        Settings.HIDE_FILTERED_POSTS.save(true);
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.FILTERED_POSTS)));
        List<Object> page = Arrays.asList(TEXT, TimelineItems.filteredPost(Collections.singletonList("spoilers"), null));
        assertSame(page, TimelineFilter.filter(page));
    }

    /** Any video makes a video post, pictures without one a photo post, and anything else is text. */
    @Test
    public void aPostsKindComesFromAllItsBlocks() {
        Settings.HIDE_VIDEO_POSTS.save(true);
        assertEquals(Arrays.asList(TEXT, PHOTO), shown(TEXT, PHOTO, VIDEO, YOUTUBE));
        Settings.HIDE_VIDEO_POSTS.save(false);
        Settings.HIDE_PHOTO_POSTS.save(true);
        assertEquals(Arrays.asList(TEXT, VIDEO, YOUTUBE), shown(TEXT, PHOTO, VIDEO, YOUTUBE));
        Settings.HIDE_PHOTO_POSTS.save(false);
        Settings.HIDE_TEXT_POSTS.save(true);
        HookStatus.clear();
        assertEquals(Arrays.asList(PHOTO, VIDEO, YOUTUBE), shown(TEXT, PHOTO, VIDEO, YOUTUBE));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.HIDE_TEXT_POSTS) && report.contains("post removed 1"));
    }

    /** A reblog's kind includes the post it reblogs, so a text comment on a video is a video post. */
    @Test
    public void aReblogsTrailCountsTowardItsKind() {
        Settings.HIDE_VIDEO_POSTS.save(true);
        TimelineObject reblog = TimelineItems.reblogOf(Collections.singletonList(new VideoBlock()), new TextBlock("lol"));
        assertEquals(Collections.singletonList(TEXT), shown(reblog, TEXT));
    }

    @Test
    public void aPostWithNoBlocksHasNoKindAndStays() {
        Settings.HIDE_TEXT_POSTS.save(true);
        TimelineObject empty = TimelineItems.postWith();
        assertEquals(Collections.singletonList(empty), shown(empty));
    }

    @Test
    public void hideReblogsTakesOutReblogsAndLeavesOriginalPosts() {
        Settings.HIDE_REBLOGS.save(true);
        TimelineObject reblog = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("first")));
        assertEquals(Arrays.asList(TEXT, PHOTO), shown(TEXT, reblog, PHOTO));
    }

    @Test
    public void taggedReblogExceptionStartsOffAndOnlyTheCurrentPostsTagsCanKeepIt() {
        assertFalse(Settings.KEEP_TAGGED_REBLOGS.get());
        Settings.HIDE_REBLOGS.save(true);
        List<?> taggedTrail = Arrays.asList(new Object(), new HushTrail() {
            @Override public List<?> hushContent() { return Collections.singletonList(new TextBlock("original")); }
            public List<String> tags() { return Collections.singletonList("original authors tag"); }
        });
        TimelineObject tagged = new TimelineObject(new TimelineItems.Post(null, taggedTrail,
                Collections.singletonList("my comment"), null, "100"), false);
        TimelineObject ancestorTagsOnly = new TimelineObject(new TimelineItems.Post(null, taggedTrail, null, null, "100"), false);
        TimelineObject whitespace = new TimelineObject(new TimelineItems.Post(null, taggedTrail,
                Arrays.asList(null, "", " \t\n", "\u00a0\u2003", new Object()), null, "100"), false);
        assertEquals(Collections.singletonList(TEXT), shown(tagged, ancestorTagsOnly, whitespace, TEXT));
        Settings.KEEP_TAGGED_REBLOGS.save(true);
        assertEquals(Arrays.asList(tagged, TEXT), shown(tagged, ancestorTagsOnly, whitespace, TEXT));
    }

    @Test
    public void retainingATaggedReblogStillAppliesAdsPostKindsAndWordRules() {
        Settings.HIDE_REBLOGS.save(true);
        Settings.KEEP_TAGGED_REBLOGS.save(true);
        HushTrail trail = () -> Collections.singletonList(new TextBlock("original"));
        TimelineItems.Post photo = new TimelineItems.Post(Collections.singletonList(new ImageBlock()),
                Collections.singletonList(trail), Collections.singletonList("my tag"), null, "100");
        TimelineObject taggedPhoto = new TimelineObject(photo, false);
        TimelineObject paidPhoto = new TimelineObject(photo, true);
        Settings.HIDE_ADS.save(true);
        assertEquals(Arrays.asList(taggedPhoto, TEXT), shown(taggedPhoto, paidPhoto, TEXT));
        Settings.HIDE_PHOTO_POSTS.save(true);
        assertEquals(Collections.singletonList(TEXT), shown(taggedPhoto, TEXT));
        Settings.HIDE_PHOTO_POSTS.save(false);
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("original");
        assertEquals(Collections.singletonList(TEXT), shown(taggedPhoto, TEXT));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        try {
            List<Object> page = Arrays.asList(taggedPhoto, paidPhoto, TEXT);
            assertSame(page, TimelineFilter.filter(page));
        } finally {
            PauseForTests.resume();
        }
    }

    @Test
    public void aTaggedReblogExceptionDoesNotActivateTheRuleByItself() {
        Settings.KEEP_TAGGED_REBLOGS.save(true);
        List<Object> page = Arrays.asList(TEXT, TimelineItems.reblogOf(Collections.singletonList(new TextBlock("original"))));
        assertSame(page, TimelineFilter.filter(page));
    }

    @Test
    public void addedContentExceptionStartsOffAndOnlyTheCurrentPostsOwnBlocksCanKeepIt() {
        assertFalse(Settings.KEEP_REBLOGS_WITH_CONTENT.defaultValue);
        assertFalse(Settings.KEEP_REBLOGS_WITH_CONTENT.get());
        Settings.HIDE_REBLOGS.save(true);
        List<HushTrail> trail = Collections.singletonList(() -> Collections.singletonList(new TextBlock("original")));
        TimelineObject added = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("original")),
                new TextBlock("my comment"));
        TimelineObject addedWithoutATrail = new TimelineObject(new TimelineItems.Post(
                Collections.singletonList(new ImageBlock()), null, null, null, "100"), false);
        TimelineObject trailOnly = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("original")));
        TimelineObject noContent = new TimelineObject(new TimelineItems.Post(null, trail, null, null, "100"), false);
        TimelineObject nullBlocks = new TimelineObject(new TimelineItems.Post(Arrays.asList((Object) null, null),
                trail, null, null, "100"), false);
        TimelineObject taggedOnly = new TimelineObject(new TimelineItems.Post(Collections.emptyList(), trail,
                Collections.singletonList("my tag"), null, "100"), false);
        assertEquals(Collections.singletonList(TEXT),
                shown(added, addedWithoutATrail, trailOnly, noContent, nullBlocks, taggedOnly, TEXT));
        Settings.KEEP_REBLOGS_WITH_CONTENT.save(true);
        assertEquals(Arrays.asList(added, addedWithoutATrail, TEXT),
                shown(added, addedWithoutATrail, trailOnly, noContent, nullBlocks, taggedOnly, TEXT));
        // Each exception keeps its own reblogs, and neither widens the other.
        Settings.KEEP_TAGGED_REBLOGS.save(true);
        assertEquals(Arrays.asList(added, addedWithoutATrail, taggedOnly, TEXT),
                shown(added, addedWithoutATrail, trailOnly, noContent, nullBlocks, taggedOnly, TEXT));
        Settings.KEEP_REBLOGS_WITH_CONTENT.save(false);
        assertEquals(Arrays.asList(taggedOnly, TEXT),
                shown(added, addedWithoutATrail, trailOnly, noContent, nullBlocks, taggedOnly, TEXT));
    }

    @Test
    public void keepingAReblogWithAddedContentStillAppliesAdsPostKindsAndWordRules() {
        Settings.HIDE_REBLOGS.save(true);
        Settings.KEEP_REBLOGS_WITH_CONTENT.save(true);
        List<HushTrail> trail = Collections.singletonList(() -> Collections.singletonList(new TextBlock("original")));
        TimelineItems.Post photo = new TimelineItems.Post(Collections.singletonList(new ImageBlock()), trail, null, null, "100");
        TimelineItems.Post video = new TimelineItems.Post(Collections.singletonList(new VideoBlock()), trail, null, null, "100");
        TimelineItems.Post text = new TimelineItems.Post(Collections.singletonList(new TextBlock("mine")), trail, null, null, "100");
        for (TimelineItems.Post kept : Arrays.asList(photo, video, text)) assertNull(PostRules.now().removes(kept));
        TimelineObject keptPhoto = new TimelineObject(photo, false);
        TimelineObject paidPhoto = new TimelineObject(photo, true);
        Settings.HIDE_ADS.save(true);
        assertEquals(Arrays.asList(keptPhoto, TEXT), shown(keptPhoto, paidPhoto, TEXT));
        Settings.HIDE_PHOTO_POSTS.save(true);
        Settings.HIDE_VIDEO_POSTS.save(true);
        Settings.HIDE_TEXT_POSTS.save(true);
        assertEquals(FamilyNames.HIDE_PHOTO_POSTS, PostRules.now().removes(photo));
        assertEquals(FamilyNames.HIDE_VIDEO_POSTS, PostRules.now().removes(video));
        assertEquals(FamilyNames.HIDE_TEXT_POSTS, PostRules.now().removes(text));
        Settings.HIDE_PHOTO_POSTS.save(false);
        Settings.HIDE_VIDEO_POSTS.save(false);
        Settings.HIDE_TEXT_POSTS.save(false);
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("original");
        assertEquals(FamilyNames.HIDE_POSTS_WITH_WORDS, PostRules.now().removes(photo));
        assertEquals(Collections.singletonList(TEXT), shown(keptPhoto, TEXT));
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        try {
            List<Object> page = Arrays.asList(keptPhoto, paidPhoto, TEXT);
            assertSame(page, TimelineFilter.filter(page));
        } finally {
            PauseForTests.resume();
        }
    }

    @Test
    public void anAddedContentExceptionDoesNotActivateTheRuleByItself() {
        Settings.KEEP_REBLOGS_WITH_CONTENT.save(true);
        assertNull(PostRules.now());
        List<Object> page = Arrays.asList(TEXT, TimelineItems.reblogOf(Collections.singletonList(new TextBlock("original")),
                new TextBlock("mine")));
        assertSame(page, TimelineFilter.filter(page));
    }

    /** #18: a community's page is mostly plain reblogs, and Hide reblogs left it nearly empty. */
    @Test
    public void communityExceptionStartsOffAndKeepsOnlyReblogsSharedToACommunity() {
        assertFalse(Settings.KEEP_COMMUNITY_REBLOGS.defaultValue);
        assertFalse(Settings.KEEP_COMMUNITY_REBLOGS.get());
        Settings.HIDE_REBLOGS.save(true);
        TimelineObject shared = TimelineItems.communityReblogOf(Collections.singletonList(new TextBlock("original")));
        TimelineObject regular = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("original")));
        assertEquals(Collections.singletonList(TEXT), shown(shared, regular, TEXT));
        Settings.KEEP_COMMUNITY_REBLOGS.save(true);
        assertEquals(Arrays.asList(shared, TEXT), shown(shared, regular, TEXT));
    }

    @Test
    public void keepingACommunityReblogStillAppliesTheOtherPostFilters() {
        Settings.HIDE_REBLOGS.save(true);
        Settings.KEEP_COMMUNITY_REBLOGS.save(true);
        TimelineObject shared = TimelineItems.communityReblogOf(Collections.singletonList(new TextBlock("original")));
        assertNull(PostRules.now().removes(shared.getData()));
        Settings.HIDE_TEXT_POSTS.save(true);
        assertEquals(FamilyNames.HIDE_TEXT_POSTS, PostRules.now().removes(shared.getData()));
        Settings.HIDE_TEXT_POSTS.save(false);
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("original");
        assertEquals(FamilyNames.HIDE_POSTS_WITH_WORDS, PostRules.now().removes(shared.getData()));
    }

    @Test
    public void aCommunityExceptionDoesNotActivateTheRuleByItself() {
        Settings.KEEP_COMMUNITY_REBLOGS.save(true);
        assertNull(PostRules.now());
    }

    @Test
    public void withoutTheReblogHookTheCommunityExceptionIsOffToo() {
        Settings.HIDE_REBLOGS.save(true);
        Settings.KEEP_COMMUNITY_REBLOGS.save(true);
        Settings.HIDE_TEXT_POSTS.save(true);
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.REBLOG_POSTS)));
        PostRules rules = PostRules.now();
        assertFalse(rules.keepCommunityReblogs);
    }

    /** Without the reblog hook in the build, Hide reblogs and its exceptions answer off together. */
    @Test
    public void withoutTheReblogHookTheAddedContentExceptionIsOffToo() {
        Settings.HIDE_REBLOGS.save(true);
        Settings.KEEP_REBLOGS_WITH_CONTENT.save(true);
        Settings.HIDE_TEXT_POSTS.save(true);
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.REBLOG_POSTS)));
        PostRules rules = PostRules.now();
        assertFalse(rules.reblogs);
        assertFalse(rules.keepReblogsWithContent);
        TimelineObject photoReblog = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("original")), new ImageBlock());
        TimelineObject textReblog = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("original")), new TextBlock("mine"));
        assertNull(rules.removes(photoReblog.getData()));
        assertEquals(FamilyNames.HIDE_TEXT_POSTS, rules.removes(textReblog.getData()));
    }

    /**
     * A campaign in your own Blaze dashboard carries your post, but it isn't a post in a feed, so no
     * post switch takes it out. The same posts in a feed go, as the control.
     */
    @Test
    public void aBlazeCampaignIsLeftAloneByThePostSwitches() {
        Settings.HIDE_REBLOGS.save(true);
        Settings.HIDE_VIDEO_POSTS.save(true);
        Settings.HIDE_TEXT_POSTS.save(true);
        TimelineObject reblog = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("first")));
        TimelineObject campaign = TimelineItems.blazed(VIDEO);
        TimelineObject reblogCampaign = TimelineItems.blazed(reblog);
        TimelineObject textCampaign = TimelineItems.blazed(TEXT);
        assertEquals(Arrays.asList(campaign, reblogCampaign, textCampaign),
                shown(campaign, VIDEO, reblogCampaign, reblog, textCampaign, TEXT));
    }

    @Test
    public void wordsMatchWholeWordsIgnoringCaseInTextTrailTagsAndSummary() {
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("Cat\n  big news , ");
        TimelineObject inText = TimelineItems.postWith(new TextBlock("My CAT, again."));
        TimelineObject inTrail = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("BIG NEWS: soon")),
                new TextBlock("lol"));
        TimelineObject inTag = TimelineItems.postTagged(null, "cat");
        TimelineObject inSummary = TimelineItems.postTagged("a cat");
        TimelineObject partOfAWord = TimelineItems.postWith(new TextBlock("category concatenate"));
        assertEquals(Collections.singletonList(partOfAWord), shown(inText, inTrail, inTag, inSummary, partOfAWord));
    }

    @Test
    public void anEmptyWordListHidesNothing() {
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save(" ,\n ");
        List<Object> page = Arrays.asList(TEXT, PHOTO);
        assertSame(page, TimelineFilter.filter(page));
    }

    @Test
    public void theWordListIsOneEntryALineOrByCommasTrimmedAndOnce() {
        assertEquals(Arrays.asList("cat", "big news", "dog"), PostRules.wordList("Cat\r\n big news,dog, CAT,,"));
        assertTrue(PostRules.wordList("").isEmpty());
        assertTrue(PostRules.containsWord("#cat pics", "cat"));
        assertTrue(PostRules.containsWord("cat", "cat"));
        assertFalse(PostRules.containsWord("cats", "cat"));
        assertFalse(PostRules.containsWord("bobcat", "cat"));
    }

    /** Chinese, Japanese and Thai have no space to find a word by, and Korean hangs particles on one. */
    @Test @Config(sdk = {26, 36, 37})
    public void aWordIsFoundInLanguagesThatPutNoSpacesBetweenWords() {
        assertTrue(PostRules.containsWord("这里有剧透内容", "剧透"));
        assertTrue(PostRules.containsWord("最新話のネタバレです", "ネタバレ"));
        assertTrue(PostRules.containsWord("ネタバレー注意", "ネタバレー"));
        assertTrue(PostRules.containsWord("ระวังสปอยล์หนัง", "สปอยล์"));
        assertTrue(PostRules.containsWord("결말 스포일러를 봤어요", "스포일러"));
        assertFalse("a Korean word starts after a space", PostRules.containsWord("호수박물관", "수박"));
        // A word of a spaced script still has to be whole beside one that isn't.
        assertTrue(PostRules.containsWord("我的cat照片", "cat"));
        assertTrue(PostRules.containsWord("귀여운cat을", "cat"));
        assertFalse(PostRules.containsWord("我的cats照片", "cat"));
        // A tone mark changes the letter it sits on.
        assertFalse(PostRules.containsWord("กา" + (char) 0x0E48, "กา"));
    }

    @Test
    public void theCommasOfEastAsianKeyboardsSplitAListToo() {
        assertEquals(Arrays.asList("剧透", "广告", "cat"), PostRules.wordList("剧透，广告、Cat"));
        assertEquals("art-blog\ncurator", PostRules.validateBlogList("art-blog，@curator、"));
        assertEquals(Arrays.asList("art-blog", "curator"), PostRules.blogList("art-blog、curator"));
        assertEquals("tag two hides", WordPreview.Outcome.HIDDEN,
                WordPreview.of("猫", "", EnumSet.of(PostRules.WordField.TAGS), example("", "", "犬、猫", "")).outcome);
        assertNull("one entry can't hold a comma", HiddenWords.entry("犬、猫"));
    }

    @Test @Config(sdk = {26, 36, 37})
    public void canonicallyEquivalentWordsMatchAndShareOneParsedRule() {
        String saved = "Caf\u00e9, CAFE\u0301";
        List<String> words = PostRules.wordList(saved);
        assertEquals(Collections.singletonList("caf\u00e9"), words);
        assertSame(words, PostRules.wordList(saved));
        assertTrue(PostRules.matches("a CAF\u00c9.", words));
        assertTrue(PostRules.matches("a CAFE\u0301.", words));
        assertFalse(PostRules.matches("cafe", words));
        assertFalse(PostRules.matches("\uff43\uff41\uff46\uff45\u0301", words));
        assertFalse(PostRules.matches("caf\u00e9", PostRules.wordList("cafe")));
    }

    /**
     * Text already in NFC and lower case comes back as it is, and any other text comes out as the
     * full normalize, lower case, normalize again gives it: a decomposed accent, a capital that
     * lowers to a precomposed letter, a dotted capital I and the Angstrom sign.
     */
    @Test @Config(sdk = {26, 36, 37})
    public void matchingTextSkipsANormalizationThatChangesNothing() {
        String plain = "my cat pics";
        assertSame(plain, PostRules.matchingText(plain));
        for (String text : Arrays.asList(plain, "A CAFE" + (char) 0x0301, "CAF" + (char) 0x00C9,
                "caf" + (char) 0x00E9, (char) 0x0130 + "stanbul", (char) 0x212B + "ngstr" + (char) 0x00F6 + "m")) {
            String full = Normalizer.normalize(Normalizer.normalize(text, Normalizer.Form.NFC).toLowerCase(Locale.ROOT),
                    Normalizer.Form.NFC);
            assertEquals(text, full, PostRules.matchingText(text));
        }
    }

    /**
     * The feed's word rule gives the answer the preview's two lookups give, wherever the hidden and
     * allowed words sit among the selected fields, and reads each text block once doing it.
     */
    @Test
    public void hiddenAndAllowedWordsAreCheckedInOnePassWithThePreviewsAnswer() {
        List<String> hidden = PostRules.wordList("cat"), allowed = PostRules.wordList("kitten");
        PostRules rules = new PostRules(false, false, false, false, false, false, false,
                hidden, allowed, true, true, true, true, false);
        for (int h = -1; h < 4; h++) {
            for (int a = -1; a < 4; a++) {
                String[] fields = {"dog", "dog", "dog", "dog"};
                if (h >= 0) fields[h] = "a cat";
                if (a >= 0) fields[a] = fields[a] + " and a kitten";
                int[] reads = new int[1];
                HushText text = () -> {
                    reads[0]++;
                    return fields[0];
                };
                HushText trailText = () -> {
                    reads[0]++;
                    return fields[1];
                };
                HushTrail entry = () -> Collections.singletonList(trailText);
                List<?> trail = Collections.singletonList(entry);
                TimelineItems.Post post = new TimelineItems.Post(Collections.singletonList(text), trail,
                        Collections.singletonList(fields[2]), fields[3], null);
                String where = "hidden in " + h + ", allowed in " + a;
                boolean expected = rules.wordHit(post, trail, hidden) != null && rules.wordHit(post, trail, allowed) == null;
                assertEquals(where, h >= 0 && a < 0, expected);
                reads[0] = 0;
                assertEquals(where, expected ? FamilyNames.HIDE_POSTS_WITH_WORDS : null, rules.removes(post));
                assertTrue(where + ": " + reads[0] + " reads", reads[0] <= 2);
            }
        }
    }

    @Test @Config(sdk = {26, 36, 37})
    public void codePointBoundariesIncludeMarksAndConnectorsAndLeaveEmojiAsSeparators() {
        List<String> words = PostRules.wordList("cat, big news");
        for (String text : Arrays.asList("category", "bobcat", "cat2", "2cat", "cat\u0661",
                "cat\u0338", "\u0338cat", "cat\u0903", "\u20ddcat", "cat_", "_cat", "cat\u203f",
                "cat\ud801\udc00", "\ud801\udc00cat", "big news\ud801\udc00", "\ud801\udc00big news")) {
            assertFalse(text, PostRules.matches(text, words));
        }
        for (String text : Arrays.asList("Cat pics", "my cat.", "(cat)", "#cat", "cat-dog",
                "cat/dog", "\ud83d\ude3acat\ud83d\ude3a", "\ud83d\ude3abig news!")) {
            assertTrue(text, PostRules.matches(text, words));
        }
        assertFalse(PostRules.containsWord("cat", ""));
        assertFalse(PostRules.containsWord("", ""));
        assertFalse(PostRules.matches(null, words));
        assertFalse(PostRules.matches("", words));
    }

    @Test @Config(sdk = {26, 36, 37})
    public void canonicalWordsAndCodePointBoundariesApplyToReblogTrailsToo() {
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("caf\u00e9, cat");
        TimelineObject matching = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("CAFE\u0301!")));
        TimelineObject adjacentLetter = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("cat\ud801\udc00")));
        TimelineObject adjacentMark = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("cat\u0338")));
        assertEquals(Arrays.asList(adjacentLetter, adjacentMark), shown(matching, adjacentLetter, adjacentMark));
    }

    @Test
    public void wordFieldsDistinguishCurrentTextTrailTagsAndSummary() {
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("cat");
        TimelineObject own = TimelineItems.postWith(new TextBlock("cat"));
        TimelineObject trail = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("cat")), new TextBlock("hello"));
        TimelineObject tag = TimelineItems.postTagged(null, "cat");
        TimelineObject summary = TimelineItems.postTagged("cat");
        Settings.WORDS_CURRENT_TEXT.save(false);
        assertEquals(Collections.singletonList(own), shown(own, trail, tag, summary));
        Settings.WORDS_REBLOG_TRAIL.save(false);
        assertEquals(Arrays.asList(own, trail), shown(own, trail, tag, summary));
        Settings.WORDS_TAGS.save(false);
        assertEquals(Arrays.asList(own, trail, tag), shown(own, trail, tag, summary));
        Settings.WORDS_SUMMARY.save(false);
        List<Object> page = Arrays.asList(own, trail, tag, summary);
        assertSame(page, TimelineFilter.filter(page));
        Settings.WORDS_CURRENT_TEXT.save(true);
        assertEquals(Arrays.asList(trail, tag, summary), shown(own, trail, tag, summary));
    }

    @Test
    public void missingWordFieldsStayAndUnselectedFieldsAreNeverRead() {
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("cat");
        TimelineObject missing = new TimelineObject(new TimelineItems.Post(null, Arrays.asList(null, new Object()), null, null, null), false);
        assertEquals(Collections.singletonList(missing), shown(missing));
        Settings.WORDS_REBLOG_TRAIL.save(false);
        Settings.WORDS_TAGS.save(false);
        Settings.WORDS_SUMMARY.save(false);
        TimelineObject readable = new TimelineObject(new TimelineItems.Post(Collections.singletonList(new TextBlock("cat")), null, null, null, null) {
            @Override public List<?> hushTrail() { throw new AssertionError("unselected trail"); }
            @Override public List<?> hushTags() { throw new AssertionError("unselected tags"); }
            @Override public String hushSummary() { throw new AssertionError("unselected summary"); }
        }, false);
        assertTrue(shown(readable).isEmpty());
    }

    @Test @Config(sdk = {26, 36, 37})
    public void allowedWordsUseSelectedFieldsAndCanonicalWholeWordMatching() {
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("cat");
        TextSettings.ALLOWED_WORDS.save("CAF\u00c9");
        TimelineObject kept = TimelineItems.postWith(new TextBlock("cat CAFE\u0301"));
        TimelineObject accent = TimelineItems.postWith(new TextBlock("cat cafe"));
        TimelineObject suffix = TimelineItems.postWith(new TextBlock("cat caf\u00e9_"));
        TimelineObject compatibility = TimelineItems.postWith(new TextBlock("cat \uff43\uff41\uff46\uff45\u0301"));
        TimelineObject tag = new TimelineObject(new TimelineItems.Post(Collections.singletonList(new TextBlock("cat")), null,
                Collections.singletonList("caf\u00e9"), null, null), false);
        assertEquals(Arrays.asList(kept, tag), shown(kept, accent, suffix, compatibility, tag));
        Settings.WORDS_TAGS.save(false);
        assertEquals(Collections.singletonList(kept), shown(kept, tag));
        TextSettings.ALLOWED_WORDS.save("cat");
        assertEquals(Arrays.asList(kept, accent), shown(kept, accent));
        PostRules first = PostRules.now(), second = PostRules.now();
        assertSame(first.words, second.words);
        assertSame(first.allowedWords, second.allowedWords);
    }

    private static final Set<PostRules.WordField> EVERY_FIELD = EnumSet.allOf(PostRules.WordField.class);

    private static Map<PostRules.WordField, String> example(String text, String trail, String tags, String summary) {
        Map<PostRules.WordField, String> example = new EnumMap<>(PostRules.WordField.class);
        example.put(PostRules.WordField.CURRENT_TEXT, text);
        example.put(PostRules.WordField.REBLOG_TRAIL, trail);
        example.put(PostRules.WordField.TAGS, tags);
        example.put(PostRules.WordField.SUMMARY, summary);
        return example;
    }

    @Test @Config(sdk = {26, 36, 37})
    public void aPreviewNamesTheFieldAndWordThatHideAnExampleAsTheFeedReadsThem() {
        String hidden = "Cat\n big news, café";
        WordPreview tag = WordPreview.of(hidden, "", EVERY_FIELD, example("category", "", "#Cats, my cat pics", ""));
        assertEquals(WordPreview.Outcome.HIDDEN, tag.outcome);
        assertEquals(PostRules.WordField.TAGS, tag.hiddenIn);
        assertEquals("cat", tag.hiddenBy);
        WordPreview summary = WordPreview.of(hidden, "", EVERY_FIELD, example("", "", "", "BIG NEWS!"));
        assertEquals(PostRules.WordField.SUMMARY, summary.hiddenIn);
        assertEquals("big news", summary.hiddenBy);
        WordPreview trail = WordPreview.of(hidden, "", EVERY_FIELD, example("", "a CAFÉ trip", "", ""));
        assertEquals(PostRules.WordField.REBLOG_TRAIL, trail.hiddenIn);
        assertEquals("café", trail.hiddenBy);
        // Fields are read in the feed's order, so the post text names a word found in both.
        WordPreview both = WordPreview.of(hidden, "", EVERY_FIELD, example("my cat", "", "big news", ""));
        assertEquals(PostRules.WordField.CURRENT_TEXT, both.hiddenIn);
        for (String kept : Arrays.asList("category", "bobcat", "cat_", "cat" + (char) 0x0338, "cafe", "big newsroom")) {
            WordPreview preview = WordPreview.of(hidden, "", EVERY_FIELD, example(kept, kept, kept, kept));
            assertEquals(kept, WordPreview.Outcome.KEPT, preview.outcome);
            assertNull(preview.hiddenBy);
        }
        // The feed takes out the posts the preview says it hides, and keeps the rest.
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save(hidden);
        for (String text : Arrays.asList("my cat", "category", "a CAFÉ trip", "cafe", "BIG NEWS!", "big newsroom")) {
            assertEquals(text, hides(hidden, example(text, "", "", "")),
                    shown(TimelineItems.postWith(new TextBlock(text))).isEmpty());
            assertEquals(text, hides(hidden, example("", text, "", "")),
                    shown(TimelineItems.reblogOf(Collections.singletonList(new TextBlock(text)))).isEmpty());
            assertEquals(text, hides(hidden, example("", "", text, "")), shown(TimelineItems.postTagged("", text)).isEmpty());
            assertEquals(text, hides(hidden, example("", "", "", text)), shown(TimelineItems.postTagged(text)).isEmpty());
        }
        // Tags typed the way a post shows them, each after a #, are the tags Tumblr keeps, without it.
        TextSettings.HIDDEN_WORDS.save("#nsfw");
        assertFalse(hides("#nsfw", example("", "", "#art #nsfw", "")));
        // Any kind of space before a # starts a tag, a no-break or ideographic one too.
        for (char space : new char[]{(char) 0xA0, (char) 0x3000}) {
            assertFalse(Integer.toHexString(space), hides("#nsfw", example("", "", "#art" + space + "#nsfw", "")));
        }
        assertEquals(1, shown(TimelineItems.postTagged("", "art", "nsfw")).size());
        TextSettings.HIDDEN_WORDS.save("art nsfw");
        assertFalse(hides("art nsfw", example("", "", "#art #nsfw", "")));
        assertEquals(1, shown(TimelineItems.postTagged("", "art", "nsfw")).size());
        TextSettings.HIDDEN_WORDS.save("nsfw");
        assertTrue(hides("nsfw", example("", "", "#art #nsfw", "")));
        assertTrue(shown(TimelineItems.postTagged("", "art", "nsfw")).isEmpty());
        // A # inside a tag stays part of it.
        TextSettings.HIDDEN_WORDS.save("c#");
        assertTrue(hides("c#", example("", "", "#c# #art", "")));
        assertTrue(shown(TimelineItems.postTagged("", "c#", "art")).isEmpty());
    }

    private static boolean hides(String hidden, Map<PostRules.WordField, String> example) {
        return WordPreview.of(hidden, "", EVERY_FIELD, example).outcome == WordPreview.Outcome.HIDDEN;
    }

    @Test
    public void aPreviewReadsOnlyTheSelectedFields() {
        Map<PostRules.WordField, String> everywhere = example("cat", "cat", "cat", "cat");
        for (PostRules.WordField only : PostRules.WordField.values()) {
            WordPreview preview = WordPreview.of("cat", "", EnumSet.of(only), everywhere);
            assertEquals(only.name(), WordPreview.Outcome.HIDDEN, preview.outcome);
            assertEquals(only, preview.hiddenIn);
            Set<PostRules.WordField> others = EnumSet.complementOf(EnumSet.of(only));
            Map<PostRules.WordField, String> onlyThere = example("", "", "", "");
            onlyThere.put(only, "cat");
            assertEquals(only.name(), WordPreview.Outcome.EMPTY, WordPreview.of("cat", "", others, onlyThere).outcome);
            onlyThere.put(others.iterator().next(), "dog");
            assertEquals(only.name(), WordPreview.Outcome.KEPT, WordPreview.of("cat", "", others, onlyThere).outcome);
        }
        assertEquals(WordPreview.Outcome.NO_FIELDS,
                WordPreview.of("cat", "", EnumSet.noneOf(PostRules.WordField.class), everywhere).outcome);
        assertEquals(WordPreview.Outcome.NO_WORDS, WordPreview.of(" ,\n ", "", EVERY_FIELD, everywhere).outcome);
        assertEquals(WordPreview.Outcome.NO_WORDS, WordPreview.of(null, "", EVERY_FIELD, everywhere).outcome);
        assertEquals(WordPreview.Outcome.EMPTY, WordPreview.of("cat", "", EVERY_FIELD, example(" ", "", "\n", "")).outcome);
    }

    @Test @Config(sdk = {26, 36, 37})
    public void anAllowedWordInASelectedFieldKeepsTheExampleAndIsNamed() {
        WordPreview kept = WordPreview.of("cat", "CAFÉ, kitten", EVERY_FIELD, example("cat", "", "kitten", ""));
        assertEquals(WordPreview.Outcome.ALLOWED, kept.outcome);
        assertEquals(PostRules.WordField.CURRENT_TEXT, kept.hiddenIn);
        assertEquals("cat", kept.hiddenBy);
        assertEquals(PostRules.WordField.TAGS, kept.allowedIn);
        assertEquals("kitten", kept.allowedBy);
        // A decomposed E with a combining acute is the same allowed word as the one-character form.
        WordPreview accent = WordPreview.of("cat", "caf" + (char) 0x00E9, EVERY_FIELD, example("cat CAFE" + (char) 0x0301, "", "", ""));
        assertEquals(WordPreview.Outcome.ALLOWED, accent.outcome);
        assertEquals("café", accent.allowedBy);
        // Allowed words are whole words too, and read in the selected fields only.
        assertEquals(WordPreview.Outcome.HIDDEN,
                WordPreview.of("cat", "kitten", EVERY_FIELD, example("cat kittens", "", "", "")).outcome);
        assertEquals(WordPreview.Outcome.HIDDEN, WordPreview.of("cat", "kitten",
                EnumSet.of(PostRules.WordField.CURRENT_TEXT), example("cat", "", "kitten", "")).outcome);
        // An allowed word alone doesn't make a match.
        assertEquals(WordPreview.Outcome.KEPT,
                WordPreview.of("cat", "kitten", EVERY_FIELD, example("kitten", "", "", "")).outcome);
    }

    @Test
    public void aPreviewLeavesTheSavedListsCacheAlone() {
        TextSettings.HIDDEN_WORDS.save("cat");
        TextSettings.ALLOWED_WORDS.save("kitten");
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        PostRules before = PostRules.now();
        WordPreview.of("dog, cat", "puppy", EVERY_FIELD, example("dog", "", "", ""));
        PostRules after = PostRules.now();
        assertSame(before.words, after.words);
        assertSame(before.allowedWords, after.allowedWords);
        assertEquals("cat", TextSettings.HIDDEN_WORDS.savedValue());
        assertEquals("kitten", TextSettings.ALLOWED_WORDS.savedValue());
    }

    @Test
    public void wordExceptionsNeverRestoreAdsOrPostsHiddenByAnotherCategory() {
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("cat");
        TextSettings.ALLOWED_WORDS.save("hello");
        TimelineObject text = TimelineItems.postWith(new TextBlock("cat hello"));
        TimelineObject reblog = TimelineItems.reblogOf(Collections.singletonList(new TextBlock("cat hello")));
        TimelineObject photo = TimelineItems.postWith(new ImageBlock(), new TextBlock("cat hello"));
        TimelineObject video = TimelineItems.postWith(new VideoBlock(), new TextBlock("cat hello"));
        TimelineObject ad = new TimelineObject(new TimelineItems.Post(Collections.singletonList(new TextBlock("cat hello")),
                null, null, null, null), true);
        Settings.HIDE_ADS.save(true);
        assertEquals(Arrays.asList(text, reblog, photo, video), shown(text, reblog, photo, video, ad));
        Settings.HIDE_REBLOGS.save(true);
        Settings.HIDE_TEXT_POSTS.save(true);
        Settings.HIDE_PHOTO_POSTS.save(true);
        Settings.HIDE_VIDEO_POSTS.save(true);
        assertTrue(shown(text, reblog, photo, video, ad).isEmpty());
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        try {
            List<Object> page = Arrays.asList(text, reblog, photo, video, ad);
            assertSame(page, TimelineFilter.filter(page));
        } finally {
            PauseForTests.resume();
        }
    }

    /** A heading in front of a post the post switches take out heads the posts after it too. */
    @Test
    public void aHeadingStaysWhenThePostAfterItGoes() {
        Settings.HIDE_TEXT_POSTS.save(true);
        TimelineObject heading = TimelineItems.of(TimelineObjectType.TITLE);
        assertEquals(Arrays.asList(heading, PHOTO), shown(heading, TEXT, PHOTO));
    }

    @Test
    public void whilePausedEveryPostStays() {
        Settings.HIDE_TEXT_POSTS.save(true);
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("hello");
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        try {
            List<Object> page = Arrays.asList(TEXT, PHOTO);
            assertSame(page, TimelineFilter.filter(page));
        } finally {
            PauseForTests.resume();
        }
    }

    @Test
    public void aPostThatThrowsIsKeptAndReported() {
        Settings.HIDE_TEXT_POSTS.save(true);
        TimelineObject broken = new TimelineObject(new TimelineItems.Post(null, null, null, null, null) {
            @Override public List<?> hushContent() { throw new IllegalStateException("unreadable"); }
        }, false);
        assertEquals(Collections.singletonList(broken), shown(broken));
        assertEquals(Collections.singletonList("a working 'timeline post' hook (it threw java.lang.IllegalStateException)"),
                HookStatus.missing(FamilyNames.HIDE_TEXT_POSTS));
    }

    private enum FakePostState { DRAFT, QUEUED, SUBMISSION, TRANSCODING, DISABLED, PUBLISHED, PRIVATE, UNKNOWN }

    /**
     * #35: Drafts, Queue, Inbox submissions, processing and review posts come through the same
     * timeline constructors as feeds. Feed post filters leave unpublished posts alone while still
     * filtering published, private, unknown and stateless posts.
     */
    @Test
    public void unpublishedPostsStayEvenWhenPostFiltersMatch() {
        Settings.HIDE_REBLOGS.save(true);
        Settings.HIDE_TEXT_POSTS.save(true);
        Settings.HIDE_PHOTO_POSTS.save(true);
        Settings.HIDE_VIDEO_POSTS.save(true);
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        Settings.HIDE_FILTERED_POSTS.save(true);
        TextSettings.HIDDEN_WORDS.save("spoiler");

        for (FakePostState unpublished : new FakePostState[] {
                FakePostState.DRAFT, FakePostState.QUEUED, FakePostState.SUBMISSION,
                FakePostState.TRANSCODING, FakePostState.DISABLED}) {
            TimelineObject post = new TimelineObject(new TimelineItems.Post(
                    Collections.singletonList(new TextBlock("spoiler")),
                    Collections.singletonList((HushTrail) () -> Collections.singletonList(new TextBlock("orig"))),
                    Collections.singletonList("spoiler"), "spoiler", "100") {
                @Override public Object hushState() { return unpublished; }
                @Override public Object hushFiltered() {
                    return new HushFiltered() {
                        @Override public List<?> hushFilteredTags() { return Collections.singletonList("spoiler"); }
                        @Override public List<?> hushFilteredContent() { return null; }
                    };
                }
            }, false);
            assertEquals("kept for " + unpublished, Collections.singletonList(post), shown(post));
        }

        for (FakePostState published : new FakePostState[] {
                FakePostState.PUBLISHED, FakePostState.PRIVATE, FakePostState.UNKNOWN, null}) {
            TimelineObject post = new TimelineObject(new TimelineItems.Post(
                    Collections.singletonList(new TextBlock("hello")), null, null, null, "100") {
                @Override public Object hushState() { return published; }
            }, false);
            assertTrue("filtered for " + published, shown(post).isEmpty());
        }
    }

    @Test
    public void unpublishedFilteredPostStaysWithoutFullPostBridge() {
        Settings.HIDE_FILTERED_POSTS.save(true);
        class StateFilteredOnly extends TimelineItems.Item implements HushPostState, HushFilteredPost {
            private final Object state;
            StateFilteredOnly(Object state) {
                super(com.tumblr.rumblr.model.TimelineObjectType.POST);
                this.state = state;
            }
            @Override public Object hushState() { return state; }
            @Override public Object hushReplyPreview() { return null; }
            @Override public Object hushFiltered() {
                return new HushFiltered() {
                    @Override public List<?> hushFilteredTags() { return Collections.singletonList("spoiler"); }
                    @Override public List<?> hushFilteredContent() { return null; }
                };
            }
        }
        TimelineObject draft = new TimelineObject(new StateFilteredOnly(FakePostState.DRAFT), false);
        TimelineObject published = new TimelineObject(new StateFilteredOnly(FakePostState.PUBLISHED), false);
        assertEquals(Collections.singletonList(draft), shown(draft, published));
    }

    @Test
    public void commentTabPostsStayEvenWhenPostFiltersMatch() {
        Settings.HIDE_REBLOGS.save(true);
        Settings.HIDE_TEXT_POSTS.save(true);
        Settings.HIDE_PHOTO_POSTS.save(true);
        Settings.HIDE_VIDEO_POSTS.save(true);
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        Settings.HIDE_FILTERED_POSTS.save(true);
        Settings.HIDE_OWN_REBLOGS.save(true);
        TextSettings.HIDDEN_WORDS.save("spoiler");

        TimelineObject commentedReblog = new TimelineObject(new TimelineItems.Post(
                Collections.singletonList(new TextBlock("spoiler")),
                Collections.singletonList((HushTrail) () -> Collections.singletonList(new TextBlock("orig"))),
                Collections.singletonList("spoiler"), "spoiler", "100") {
            @Override public Object hushState() { return FakePostState.PUBLISHED; }
            @Override public Object hushReplyPreview() { return new Object(); }
            @Override public boolean hushCanEdit() { return true; }
            @Override public Object hushFiltered() {
                return new HushFiltered() {
                    @Override public List<?> hushFilteredTags() { return Collections.singletonList("spoiler"); }
                    @Override public List<?> hushFilteredContent() { return null; }
                };
            }
        }, false);
        TimelineObject normalFeedReblog = new TimelineObject(new TimelineItems.Post(
                Collections.singletonList(new TextBlock("hello")), null, null, null, "100") {
            @Override public Object hushState() { return FakePostState.PUBLISHED; }
        }, false);

        assertEquals(Collections.singletonList(commentedReblog),
                TimelineItems.onBlogComments(Arrays.asList(commentedReblog, normalFeedReblog)));
        // Hide your own reblogs acts on the dashboard only, leaving a blog's Comments tab fragment alone.
        Object commentsFragment = new Object();
        assertEquals(Collections.singletonList(commentedReblog),
                DashboardPosts.page(commentsFragment, Collections.singletonList(commentedReblog)));
    }

    @Test
    public void reblogAllowedBlogsKeepsListedBlogsCaseInsensitivelyWithPrecedenceAndValidation() {
        assertEquals("art-blog", PostRules.normalizeBlogName("  @Art-Blog.tumblr.com "));
        assertNull(PostRules.normalizeBlogName(""));
        assertNull(PostRules.normalizeBlogName("bad blog"));
        assertNull(PostRules.normalizeBlogName("-leading"));
        assertNull(PostRules.normalizeBlogName("trailing-"));
        assertNull(PostRules.normalizeBlogName("a".repeat(65)));
        assertNull(PostRules.validateBlogList("good-blog\nnot a valid blog!"));
        assertEquals("art-blog\ncurator", PostRules.validateBlogList(" Art-Blog, @curator.tumblr.com\nart-blog "));
        assertEquals(Arrays.asList("art-blog", "curator"),
                PostRules.blogList("Art-Blog\nbad blog!\n@curator.tumblr.com\n-invalid"));

        Settings.HIDE_REBLOGS.save(true);
        TextSettings.REBLOG_ALLOWED_BLOGS.save("  @Art-Blog.tumblr.com \nCURATOR\ninvalid blog!");

        TimelineObject allowedPhotoReblog = new TimelineObject(new TimelineItems.Post(
                Collections.singletonList(new ImageBlock()),
                Collections.singletonList((HushTrail) () -> Collections.singletonList(new TextBlock("orig"))),
                null, null, "100") {
            @Override public String hushBlogName() { return "ART-BLOG"; }
        }, false);
        TimelineObject allowedWordMatchReblog = new TimelineObject(new TimelineItems.Post(
                Collections.singletonList(new TextBlock("contains spoiler")),
                Collections.singletonList((HushTrail) () -> Collections.singletonList(new TextBlock("orig"))),
                null, null, "101") {
            @Override public String hushBlogName() { return "curator"; }
        }, false);
        TimelineObject otherReblog = new TimelineObject(new TimelineItems.Post(
                Collections.singletonList(new TextBlock("hello")),
                Collections.singletonList((HushTrail) () -> Collections.singletonList(new TextBlock("orig"))),
                null, null, "102") {
            @Override public String hushBlogName() { return "someone-else"; }
        }, false);
        TimelineObject nullBlogReblog = new TimelineObject(new TimelineItems.Post(
                Collections.singletonList(new TextBlock("hello")),
                Collections.singletonList((HushTrail) () -> Collections.singletonList(new TextBlock("orig"))),
                null, null, "103"), false);

        assertEquals(Arrays.asList(allowedPhotoReblog, allowedWordMatchReblog),
                shown(allowedPhotoReblog, allowedWordMatchReblog, otherReblog, nullBlogReblog));

        // Precedence: other post filters still hide an allowed blog's reblog.
        Settings.HIDE_PHOTO_POSTS.save(true);
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        TextSettings.HIDDEN_WORDS.save("spoiler");
        assertTrue(shown(allowedPhotoReblog, allowedWordMatchReblog).isEmpty());
    }
}
