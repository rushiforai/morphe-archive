/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.PatchFamilyForTests;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * The list filter both feed patches share, against stand-in models whose fields carry their JSON
 * names the way Pinterest's obfuscated Gson annotation does: an annotation with a String value().
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class FeedFilterTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Json {
        String value();

        String[] alternate() default {};
    }

    /** Shaped like Pinterest's pin: boxed flags, a promotion id, an ad payload, the AI labels and its own words. */
    static final class Pin {
        @Json("id") String id;
        @Json("is_promoted") Boolean promoted;
        @Json("is_third_party_ad") Boolean thirdParty;
        @Json("pin_promotion_id") String promotionId;
        @Json("ad_data") Object adData;
        @Json("ai_disclosures") List<Integer> aiDisclosures;
        @Json("digital_media_source_type") SourceType sourceType;
        @Json("digital_media_source_type_label") String sourceLabel;
        @Json("title") String title;
        @Json("grid_title") String gridTitle;
        @Json("description") String description;
        @Json("domain") String domain;
        @Json("is_owned_by_viewer") Boolean owned;
        @Json("pinner") User pinner;
        @Json("board") OwnedBoard board;

        Pin(String id) {
            this.id = id;
        }

        @Override public String toString() {
            return id;
        }
    }

    /** 14.45.0's user (rt0), as a pin's pinner and a board's owner carry it. */
    static final class User {
        @Json("id") String id;

        User(String id) {
            this.id = id;
        }
    }

    /** 14.45.0's board (x4) as a pin on a board carries it: its owner and whether you collaborate on it. */
    static final class OwnedBoard {
        @Json("id") String id = "want";
        @Json("owner") User owner;
        @Json("collaborated_by_me") Boolean collaborating;

        OwnedBoard(User owner, Boolean collaborating) {
            this.owner = owner;
            this.collaborating = collaborating;
        }
    }

    /** 14.41.0's board (n1): a name and description like a pin's words, but no grid title. */
    static final class Board {
        @Json("id") String id = "board";
        @Json("name") String name = "AI art";
        @Json("title") String title = "Midjourney favorites";
        @Json("description") String description = "My #aiart, made with AI";

        @Override public String toString() {
            return id;
        }
    }

    /** 14.45.0's featured placement details (wf), which say whether the board is paid for. */
    static final class FeaturedDetails {
        @Json("is_sponsored_content") Boolean sponsored;

        FeaturedDetails(Boolean sponsored) {
            this.sponsored = sponsored;
        }
    }

    /** 14.45.0's board (x4) as the featured boards row on Search carries it. */
    static final class FeaturedBoard {
        @Json("id") String id;
        @Json("featured_board_metadata") Object featured;

        FeaturedBoard(String id, Object featured) {
            this.id = id;
            this.featured = featured;
        }

        @Override public String toString() {
            return id;
        }
    }

    /** A pin whose words came back as something other than text. */
    static final class OddPin {
        @Json("id") String id = "odd";
        @Json("title") Object title = 42;
        @Json("grid_title") Object gridTitle = Arrays.asList("ai art");
        @Json("description") Object description = new Object();
        @Json("domain") Object domain = 7;

        @Override public String toString() {
            return id;
        }
    }

    /** 14.40.0's pe$b: the kinds of AI media a pin's digital_media_source_type names. */
    enum SourceType { TRAINED_ALGORITHMIC_MEDIA, DETECTED_TRAINED_ALGORITHMIC_MEDIA, SYNTHETIC_PERFORMER }

    /** A feed story, which is an ad when Pinterest says it's a shopping spotlight. */
    static final class Story {
        @Json("id") String id;
        @Json("story_type") String storyType;

        Story(String id, String storyType) {
            this.id = id;
            this.storyType = storyType;
        }

        @Override public String toString() {
            return id;
        }
    }

    /** Pinterest's typed story kinds, as one story model keeps them (an enum, not the JSON text). */
    enum StoryKind { SHOPPING_SPOTLIGHT, IDEAS_FOR_YOU, SOMETHING_NEWER }

    /** The story model whose story_type is Pinterest's enum. */
    static final class TypedStory {
        @Json("id") String id;
        @Json("story_type") StoryKind storyType;

        TypedStory(String id, StoryKind storyType) {
            this.id = id;
            this.storyType = storyType;
        }

        @Override public String toString() {
            return id;
        }
    }

    /**
     * A feed module like Pinterest's dynamic story: its pins in a list with no JSON name, which is
     * what its renderers read, and its preview image addresses in another.
     */
    static final class Module {
        @Json("id") String id;
        @Json("story_type") String storyType;
        List<Object> objects;
        ArrayList<String> images = new ArrayList<>(Arrays.asList("a.jpg", "b.jpg"));

        Module(String id, Object... objects) {
            this.id = id;
            this.storyType = "ideas_for_you";
            this.objects = Arrays.asList(objects);
        }

        @Override public String toString() {
            return id;
        }
    }

    /** A search filter chip like 14.39.0's q8: no JSON names, only text and lists. */
    static final class Chip {
        final String id = "chip";
        final String label = "Curly";
        final List<String> values = Arrays.asList("3a", "3b");
    }

    /** A dynamic story that also carries search chips (z5.V), which no renderer draws as the module's row. */
    static final class ChipModule {
        @Json("id") String id = "chips";
        @Json("story_type") String storyType = "search_results";
        List<Object> objects;
        ArrayList<Chip> chips = new ArrayList<>(Arrays.asList(new Chip()));

        ChipModule(Object... objects) {
            this.objects = Arrays.asList(objects);
        }

        @Override public String toString() {
            return id;
        }
    }

    /** The story model that names its list and wraps each entry, holding one model and no JSON names. */
    static final class Wrapper {
        final Pin pin;
        final Story story;
        final int position;

        Wrapper(Pin pin, Story story) {
            this.pin = pin;
            this.story = story;
            this.position = 3;
        }

        @Override public String toString() {
            return String.valueOf(pin != null ? pin : story);
        }
    }

    static final class WrappedModule {
        @Json("id") String id = "wrapped";
        @Json("story_type") StoryKind storyType = StoryKind.IDEAS_FOR_YOU;
        @Json("objects") List<Wrapper> objects;
        @Json("content_ids") List<String> contentIds = Arrays.asList("1", "2", "3");

        @Override public String toString() {
            return id;
        }
    }

    /** Shaped like 14.47.0's PinItem and StructuredFeedCarouselItemVMState: a newer screen's own object around what it draws. */
    static final class ScreenItem {
        final boolean saved = false;
        final Object model;

        ScreenItem(Object model) {
            this.model = model;
        }

        @Override public String toString() {
            return "item " + model;
        }
    }

    /** A newer page of [models], each in the screen's own object. */
    private static List<Object> screen(Object... models) {
        List<Object> items = new ArrayList<>();
        for (Object model : models) items.add(new ScreenItem(model));
        return items;
    }

    /** A module whose list can't be swapped for a copy. */
    static final class FixedModule {
        @Json("story_type") String storyType = "ideas_for_you";
        final List<Object> objects;

        FixedModule(Object... objects) {
            this.objects = Arrays.asList(objects);
        }

        @Override public String toString() {
            return "fixed";
        }
    }

    /** 14.39.0's pin, which keeps its promotion and campaign as reformatted ids. */
    static final class ReformattedPin {
        @Json("id") String id = "reformatted";
        @Json("pin_promotion_id_reformatted") String promotion;
        @Json("campaign_id_reformatted") String campaign;
    }

    private final Pin plain = new Pin("plain");
    private final Pin promoted = new Pin("promoted");
    private final Pin thirdParty = new Pin("thirdParty");
    private final Pin promotionId = new Pin("promotionId");
    private final Pin adData = new Pin("adData");
    private final Pin labeled = new Pin("labeled");
    private final Pin emptyLabels = new Pin("emptyLabels");
    private final Story spotlight = new Story("spotlight", "shopping_spotlight");
    private final Story ideas = new Story("ideas", "ideas_for_you");

    @Before
    public void shapeTheModels() {
        promoted.promoted = true;
        thirdParty.thirdParty = true;
        promotionId.promotionId = "123";
        adData.adData = new Object();
        labeled.aiDisclosures = Arrays.asList(1);
        emptyLabels.aiDisclosures = Collections.emptyList();
        plain.promoted = false;
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_ADS, PatchFamily.Capability.FEED_AI_PINS));
    }

    @After
    public void restore() {
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Settings.HIDE_ADS.resetToDefault();
        Settings.HIDE_AI_PINS.resetToDefault();
        Settings.HIDE_AI_SELF_DESCRIBED.resetToDefault();
        Settings.HIDE_SHOPPING.resetToDefault();
        ModelFields.clearForTests();
        ModuleItems.clearForTests();
        FeedFilter.clearForTests();
        HookStatus.clear();
        signedIn(null);
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    /** Writes [id] where Pinterest keeps the signed-in account's id, or clears it for null. */
    private static void signedIn(String id) {
        SharedPreferences.Editor editor = RuntimeEnvironment.getApplication()
                .getSharedPreferences(YourPins.PREFERENCES, Context.MODE_PRIVATE).edit();
        (id == null ? editor.remove(YourPins.MY_ID) : editor.putString(YourPins.MY_ID, id)).commit();
    }

    /** An AI-labeled pin on [board], with Hide AI-labeled pins (off by default) on so it would go. */
    private static Pin labeledOn(String id, OwnedBoard board) {
        Settings.HIDE_AI_PINS.save(true);
        Pin pin = new Pin(id);
        pin.aiDisclosures = Arrays.asList(1);
        pin.board = board;
        return pin;
    }

    @Test
    public void aPinOnYourOwnBoardStaysAndOnlyAnAdGoes() {
        signedIn("me");
        OwnedBoard mine = new OwnedBoard(new User("me"), false);
        Pin minePromoted = labeledOn("minePromoted", mine);
        minePromoted.promoted = true;
        List<Object> board = new ArrayList<>(Arrays.asList(labeledOn("mine", mine),
                labeledOn("theirs", new OwnedBoard(new User("someone"), false)), minePromoted));
        assertEquals("[mine]", FeedFilter.filter(board).toString());
        assertTrue(report(), report().contains("pin of yours left in"));
        assertTrue(report(), report().contains("AI-labeled pin removed"));
        assertTrue(report(), report().contains("promoted pin removed"));
    }

    @Test
    public void aPinYouSavedOrOwnStaysWhereverItShows() {
        signedIn("me");
        Pin saved = labeledOn("saved", new OwnedBoard(new User("someone"), false));
        saved.pinner = new User("me");
        Pin owned = labeledOn("owned", null);
        owned.owned = true;
        Pin theirs = labeledOn("theirs", null);
        theirs.pinner = new User("someone");
        assertEquals("[saved, owned]", FeedFilter.filter(new ArrayList<Object>(Arrays.asList(saved, owned, theirs))).toString());
    }

    @Test
    public void aBoardYouCollaborateOnCountsAsYours() {
        signedIn("me");
        Pin shared = labeledOn("shared", new OwnedBoard(new User("someone"), true));
        assertEquals("[shared]", FeedFilter.filter(new ArrayList<Object>(Arrays.asList(shared))).toString());
    }

    @Test
    public void withNoSignedInAccountOnlyPinterestsOwnFlagsCount() {
        Pin onBoard = labeledOn("onBoard", new OwnedBoard(new User("me"), false));
        onBoard.pinner = new User("me");
        Pin owned = labeledOn("owned", null);
        owned.owned = true;
        assertEquals("[owned]", FeedFilter.filter(new ArrayList<Object>(Arrays.asList(onBoard, owned))).toString());
    }

    @Test
    public void aPinOfYoursStillGoesWhenItIsAnAd() {
        signedIn("me");
        Pin promoted = labeledOn("promoted", null);
        promoted.owned = true;
        promoted.promoted = true;
        assertEquals("[]", FeedFilter.filter(new ArrayList<Object>(Arrays.asList(promoted))).toString());
        assertTrue(report(), report().contains("promoted pin removed"));
    }

    private List<Object> page() {
        return new ArrayList<>(Arrays.asList(plain, promoted, labeled, thirdParty, promotionId, emptyLabels, adData,
                spotlight, ideas));
    }

    @Test
    public void hideAdsAloneTakesEveryKindOfAdAndKeepsTheOrder() {
        Settings.HIDE_AI_PINS.save(false);
        List<?> kept = FeedFilter.filter(page());
        assertEquals("[plain, labeled, emptyLabels, ideas]", kept.toString());
        assertTrue(String.join("\n", HookStatus.report()), String.join("\n", HookStatus.report()).contains("promoted pin removed"));
    }

    private static Module featuredRow() {
        return new Module("row",
                new FeaturedBoard("paid", new FeaturedDetails(true)),
                new FeaturedBoard("picked", new FeaturedDetails(false)),
                new FeaturedBoard("unmarked", new FeaturedDetails(null)));
    }

    @Test
    public void aSponsoredBoardLeavesTheFeaturedRowAndPinterestsPicksStay() {
        Settings.HIDE_AI_PINS.save(false);
        Module row = featuredRow();
        assertEquals("[row]", FeedFilter.filter(new ArrayList<Object>(Arrays.asList(row))).toString());
        assertEquals("[picked, unmarked]", row.objects.toString());
    }

    @Test
    public void aFeaturedRowOfOnlySponsoredBoardsGoesWhole() {
        Settings.HIDE_AI_PINS.save(false);
        Module row = new Module("row", new FeaturedBoard("paid", new FeaturedDetails(true)));
        assertEquals("[plain]", FeedFilter.filter(new ArrayList<Object>(Arrays.asList(plain, row))).toString());
    }

    @Test
    public void sponsoredBoardsStayWithHideAdsOff() {
        Settings.HIDE_ADS.save(false);
        Settings.HIDE_AI_PINS.save(false);
        Module row = featuredRow();
        FeedFilter.filter(new ArrayList<Object>(Arrays.asList(row)));
        assertEquals("[paid, picked, unmarked]", row.objects.toString());
    }

    /**
     * A list that can't be read all the way through is shown as it was, so the report must not
     * count the ad the loop had already found: nothing was taken out of what Pinterest shows.
     */
    @Test
    public void aListThatFailsPartwayIsShownAsItWasAndCountsNoRemoval() {
        Settings.HIDE_AI_PINS.save(false);
        List<Object> page = new ArrayList<Object>(Arrays.asList(plain, promoted, labeled, ideas)) {
            @Override public Object get(int index) {
                if (index == 2) throw new IllegalStateException("unreadable");
                return super.get(index);
            }
        };
        assertSame(page, FeedFilter.filter(page));
        assertEquals("[plain, promoted, labeled, ideas]", new ArrayList<>(page).toString());
        assertFalse(report(), report().contains("promoted pin removed"));
        assertTrue(report(), report().contains("list filter"));
    }

    @Test
    public void bothSwitchesTakeTheLabeledPinsToo() {
        Settings.HIDE_AI_PINS.save(true);
        assertEquals("[plain, emptyLabels, ideas]", FeedFilter.filter(page()).toString());
    }

    /**
     * 14.40.0 labels AI pins through digital_media_source_type and its label text, leaving
     * ai_disclosures empty, so a pin with either goes. A blank label with no type is no label.
     */
    @Test
    public void theSourceTypeOrItsLabelMarksAnAiPinWithoutDisclosures() {
        Settings.HIDE_ADS.save(false);
        Settings.HIDE_AI_PINS.save(true);
        Pin detected = new Pin("detected");
        detected.sourceType = SourceType.DETECTED_TRAINED_ALGORITHMIC_MEDIA;
        detected.aiDisclosures = Collections.emptyList();
        Pin labelOnly = new Pin("labelOnly");
        labelOnly.sourceLabel = "AI modified";
        Pin blankLabel = new Pin("blankLabel");
        blankLabel.sourceLabel = "  ";
        List<Object> page = new ArrayList<>(Arrays.asList(plain, detected, emptyLabels, labelOnly, blankLabel, labeled, ideas));
        assertEquals("[plain, emptyLabels, blankLabel, ideas]", FeedFilter.filter(page).toString());
        assertTrue(report(), report().contains("AI-labeled pin removed"));
        Settings.HIDE_AI_PINS.save(false);
        assertSame(page, FeedFilter.filter(page));
    }

    private static Pin worded(String id, String title, String gridTitle, String description, String domain) {
        Pin pin = new Pin(id);
        pin.title = title;
        pin.gridTitle = gridTitle;
        pin.description = description;
        pin.domain = domain;
        return pin;
    }

    /** The report's line for [family], or "" when it has none. */
    private static String line(String family) {
        for (String line : HookStatus.report()) {
            if (line.startsWith(family + ":")) return line;
        }
        return "";
    }

    /**
     * The second switch takes a pin Pinterest doesn't mark when its own words or site say it's AI,
     * one case per kind of phrase, and Hide AI-labeled pins counts it apart from the labeled ones.
     */
    @Test
    public void aPinThatSaysItIsAiGoesWithTheSecondSwitchAndCountsApart() {
        Settings.HIDE_ADS.save(false);
        Settings.HIDE_AI_SELF_DESCRIBED.save(true);
        List<Object> page = new ArrayList<>(Arrays.asList(plain,
                worded("phrase", "minime567 AI Art | PixAI", null, null, null),
                worded("hyphen", null, "AI-Generated portrait", null, null),
                labeled,
                worded("hashtag", null, null, "sunset vibes#AIart #digital", null),
                worded("spaced", null, null, "AI  generated\nwallpaper", null),
                worded("madeWith", "Made with AI", null, null, null),
                worded("tool", null, "Midjourney v6 prompt", null, null),
                worded("dalle", null, null, "dall-e 3, upscaled", null),
                worded("generator", null, null, "made by PixAi", null),
                worded("site", "minime567", null, null, "pixai.art"),
                worded("subdomain", null, null, null, "WWW.Civitai.com"),
                ideas));
        assertEquals("[plain, labeled, ideas]", FeedFilter.filter(page).toString());
        String ai = line(FamilyNames.HIDE_AI_PINS);
        assertTrue(report(), ai.contains("self-described AI pin removed 10"));
        assertFalse(report(), ai.contains("AI-labeled pin removed"));
        assertEquals(report(), "", line(AiPins.SELF_DESCRIBED));
    }

    /**
     * Words that only look like the list stay: a name, Portuguese "aí" written both ways, a phrase
     * inside a longer word, retail AI product names, a bare "AI", an ordinary caption, sites that only
     * end or start like a listed one, and a board, which has no grid title.
     */
    @Test
    public void wordsThatOnlyLookLikeTheListStay() {
        Settings.HIDE_ADS.save(false);
        Settings.HIDE_AI_SELF_DESCRIBED.save(true);
        List<Object> page = new ArrayList<>(Arrays.asList(
                worded("weiwei", "Ai Weiwei installation", null, null, null),
                worded("portuguese", null, null, "Vem aí art festival", null),
                worded("combining", null, "Vem aí art festival", null, null),
                worded("inside", "Thai artist sketchbook", "AI artist portfolio", "#aiartwork #pixaiworks", null),
                worded("retail", "Galaxy AI phone case", null, "AI-powered robot vacuum", null),
                worded("bare", "AI", null, "ai", null),
                worded("caption", "A cozy reading nook", null, "Soft light and a good book", "example.com"),
                worded("lookalike", null, null, null, "notpixai.art"),
                worded("prefix", null, null, null, "pixai.art.example.com"),
                new Board(), plain, ideas));
        assertSame(page, FeedFilter.filter(page));
        assertFalse(report(), report().contains("self-described"));
    }

    @Test
    public void aPinWhoseWordsArentTextStays() {
        Settings.HIDE_AI_SELF_DESCRIBED.save(true);
        List<Object> page = new ArrayList<>(Arrays.asList(new OddPin(), plain, emptyLabels));
        assertSame(page, FeedFilter.filter(page));
    }

    /**
     * With both switches on, a pin with Pinterest's label counts as labeled even when its words say
     * AI too, and what the words take out of a module counts apart, a module they leave empty included.
     */
    @Test
    public void withBothSwitchesTheLabelComesFirstAndModulesCountApart() {
        Settings.HIDE_ADS.save(false);
        Settings.HIDE_AI_PINS.save(true);
        Settings.HIDE_AI_SELF_DESCRIBED.save(true);
        Pin both = worded("both", "AI art", null, null, null);
        both.sourceLabel = "AI modified";
        Module module = new Module("module", plain, worded("inModule", null, null, "#aigenerated", null));
        Module emptied = new Module("emptied", worded("only", null, null, null, "openart.ai"));
        assertEquals("[module, ideas]", FeedFilter.filter(new ArrayList<>(Arrays.asList(both, module, emptied, ideas))).toString());
        assertEquals("[plain]", module.objects.toString());
        String ai = line(FamilyNames.HIDE_AI_PINS);
        assertTrue(report(), ai.contains("AI-labeled pin removed 1"));
        assertTrue(report(), ai.contains("self-described AI pin removed from a module 2"));
        assertTrue(report(), ai.contains("module left empty removed 1"));
        assertFalse(report(), ai.contains("self-described AI pin removed 1"));
        assertEquals(report(), "", line(AiPins.SELF_DESCRIBED));
    }

    @Test
    public void theSecondSwitchOffPausedOrWithoutItsHookKeepsEveryPin() {
        Settings.HIDE_ADS.save(false);
        List<Object> page = new ArrayList<>(Arrays.asList(plain, worded("says", "AI art", null, null, null), ideas));
        assertSame(page, FeedFilter.filter(page));
        Settings.HIDE_AI_SELF_DESCRIBED.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertSame(page, FeedFilter.filter(page));
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_ADS));
        assertSame(page, FeedFilter.filter(page));
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_AI_PINS));
        assertEquals("[plain, ideas]", FeedFilter.filter(page).toString());
    }

    /** The matcher Muted words will share: case, spaces and Turkish İ read alike, accents never folded. */
    @Test
    public void theMatcherReadsCaseSpacesAndTurkishIButNeverFoldsAccents() {
        for (String phrase : AiPins.PHRASES) assertEquals(phrase, PinWords.normalize(phrase));
        assertEquals("istanbul ai art", PinWords.normalize("  İSTANBUL\tAI  Art "));
        assertTrue(PinWords.contains(PinWords.normalize("İstanbul"), "istanbul"));
        assertTrue(PinWords.contains("ai art", "ai art"));
        assertFalse(PinWords.contains("aí art", "ai art"));
        assertFalse(PinWords.contains("ai art́", "ai art"));
        assertFalse(PinWords.contains("ai art", ""));
    }

    /** Debug logging's line for a kept pin names its AI labels next to its ad fields, with the codes. */
    @Test
    public void theDebugMarkersShowAiLabelsAndDisclosureCodes() {
        Pin pin = new Pin("marked");
        pin.promoted = true;
        pin.aiDisclosures = Arrays.asList(1, 2);
        pin.sourceType = SourceType.DETECTED_TRAINED_ALGORITHMIC_MEDIA;
        pin.sourceLabel = "AI modified";
        assertEquals("[ai_disclosures=[1, 2],digital_media_source_type=DETECTED_TRAINED_ALGORITHMIC_MEDIA,"
                + "digital_media_source_type_label=set,is_promoted=true]", ModuleItems.markers(pin));
        assertEquals("", ModuleItems.markers(plain));
    }

    /** 14.41.0's pin fields that could say the viewer saved it, for the Hide pins you've already saved trace. */
    static final class SavedPin {
        @Json("id") String id = "saved";
        @Json("pinned_to_board") Object pinnedToBoard = new Board();
        @Json("new_repin_id") String newRepinId = "1234567890";
        @Json("is_repin") Boolean repin = true;
        @Json("is_owned_by_viewer") Boolean owned = false;
        @Json("pinned_to_profile") Boolean pinnedToProfile = true;
    }

    /** Debug logging names the saved fields a kept pin carries, but never the board or the repin's id. */
    @Test
    public void theDebugMarkersShowSavedFieldsWithoutTheirValues() {
        assertEquals("[is_repin=true,new_repin_id=set,pinned_to_board=set,pinned_to_profile=true]", ModuleItems.markers(new SavedPin()));
    }

    @Test
    public void aiAloneLeavesTheAds() {
        Settings.HIDE_ADS.save(false);
        Settings.HIDE_AI_PINS.save(true);
        assertEquals("[plain, promoted, thirdParty, promotionId, emptyLabels, adData, spotlight, ideas]",
                FeedFilter.filter(page()).toString());
    }

    @Test
    public void aListWithNothingToTakeComesBackAsItself() {
        List<Object> clean = new ArrayList<>(Arrays.asList(plain, ideas, emptyLabels));
        assertSame(clean, FeedFilter.filter(clean));
        List<Object> empty = new ArrayList<>();
        assertSame(empty, FeedFilter.filter(empty));
        assertNull(FeedFilter.filter(null));
    }

    @Test
    public void anItemThatCantBeReadStaysAndTheRestOfThePageIsStillFiltered() {
        Settings.HIDE_AI_PINS.save(true);
        Pin broken = new Pin("broken");
        broken.aiDisclosures = new ArrayList<Integer>() {
            @Override public boolean isEmpty() {
                throw new IllegalStateException("host list changed while it was read");
            }
        };
        List<Object> page = new ArrayList<>(Arrays.asList(plain, promoted, broken, labeled, ideas));
        assertEquals("[plain, broken, ideas]", FeedFilter.filter(page).toString());
        assertTrue(report(), report().contains("item filter"));
        assertTrue(report(), report().contains("java.lang.IllegalStateException"));
    }

    @Test
    public void pauseLeavesEveryItem() {
        Settings.HIDE_AI_PINS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        List<Object> page = page();
        assertSame(page, FeedFilter.filter(page));
    }

    @Test
    public void aCapabilityThisBuildLacksIsNeverApplied() {
        Settings.HIDE_AI_PINS.save(true);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_AI_PINS));
        assertEquals("[plain, promoted, thirdParty, promotionId, emptyLabels, adData, spotlight, ideas]",
                FeedFilter.filter(page()).toString());
    }

    @Test
    public void itemsOfOtherShapesStay() {
        List<Object> mixed = new ArrayList<>(Arrays.asList("a string", 42, plain, promoted));
        assertEquals("[a string, 42, plain]", FeedFilter.filter(mixed).toString());
    }

    private List<Object> typedStories() {
        return new ArrayList<>(Arrays.asList(new TypedStory("typedSpotlight", StoryKind.SHOPPING_SPOTLIGHT),
                new TypedStory("typedIdeas", StoryKind.IDEAS_FOR_YOU), new TypedStory("typedNewer", StoryKind.SOMETHING_NEWER),
                new TypedStory("typedNone", null), spotlight, ideas));
    }

    /** 14.45.0's search adapter draws these story types as modules that hold nothing but ads (#48). */
    @Test
    public void hideAdsTakesSearchModulesThatOnlyHoldAdsAndKeepsTheRest() {
        Settings.HIDE_AI_PINS.save(false);
        List<Object> page = new ArrayList<>(Arrays.asList(new Story("sponsoredRow", "search_sta_ads_module"),
                new Story("ownAds", "search_1p_ad_only_module"), new Story("partnerAds", "search_3p_ad_only_module"),
                new Story("brandAds", "search_branded_ads_only_module"),
                new Story("merchantAds", "SEARCH_PREMIUM_MERCHANT_ADS_ONLY_MODULE"),
                new Story("gridAds", "search_grid_ads_only_module"),
                new Story("relatedAds", "related_pins_premium_merchant_ads_only_module"),
                new Story("articles", "search_article_landing_page_header"), new Story("products",
                        "search_1p_related_products_module"), new Story("loads", "search_ads_loader"), ideas));
        assertEquals("[articles, products, loads, ideas]", FeedFilter.filter(page).toString());
        Settings.HIDE_ADS.save(false);
        List<Object> off = new ArrayList<>(Arrays.asList(new Story("partnerAds", "search_3p_ad_only_module"), ideas));
        assertSame(off, FeedFilter.filter(off));
    }

    /**
     * 14.46.0 draws these under a pin, a pin opened from Search included, with the same ads-only
     * module as Search's ad rows, or loads them as the shop-the-ad rows around the pin (#48).
     */
    @Test
    public void hideAdsTakesTheAdOnlyModulesUnderAPinAndKeepsItsOtherRows() {
        Settings.HIDE_AI_PINS.save(false);
        List<Object> page = new ArrayList<>(Arrays.asList(new Story("ownAds", "related_pins_1p_ads_module"),
                new Story("partnerAds", "related_pins_3p_ads_module"),
                new Story("partnerCarousel", "related_pins_3p_ads_module_qcm"),
                new Story("gridAds", "RELATED_PINS_GRID_ADS_ONLY_MODULE"),
                new Story("shopTheAd", "related_pins_sta_ads_module"),
                new Story("shopTheAdAbove", "related_pins_sta_above_pin_ads_module"),
                new Story("shopTheAdOver", "related_pins_sta_overlay_ads_module"),
                new Story("shopTheLookAds", "closeup_stl_3p_ads_only_module"),
                new Story("searches", "related_searches"), new Story("hashtags", "hashtag_pins_story"), ideas));
        assertEquals("[searches, hashtags, ideas]", FeedFilter.filter(page).toString());
        Settings.HIDE_ADS.save(false);
        List<Object> off = new ArrayList<>(Arrays.asList(new Story("partnerAds", "related_pins_3p_ads_module"), ideas));
        assertSame(off, FeedFilter.filter(off));
    }

    /** The product modules Search shows for a query like running shoes go with Hide shopping (#48). */
    @Test
    public void hideShoppingTakesSearchsProductModulesAndKeepsArticles() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_ADS, PatchFamily.Capability.FEED_SHOPPING));
        Settings.HIDE_ADS.save(false);
        Settings.HIDE_AI_PINS.save(false);
        Settings.HIDE_SHOPPING.save(true);
        List<Object> page = new ArrayList<>(Arrays.asList(new Story("products", "search_1p_related_products_module"),
                new Story("shopArticle", "shop_article_story"), new Story("closeupProducts", "feed_product_module_story"),
                new Story("articles", "search_article_landing_page_header"), ideas));
        assertEquals("[articles, ideas]", FeedFilter.filter(page).toString());
    }

    @Test
    public void hideAdsAloneTakesATypedSpotlightLikeItsTextAndKeepsOtherTypedStories() {
        Settings.HIDE_AI_PINS.save(false);
        assertFalse(Settings.HIDE_SHOPPING.get());
        assertEquals("[typedIdeas, typedNewer, typedNone, ideas]", FeedFilter.filter(typedStories()).toString());
        assertTrue(Ads.isSpotlight(StoryKind.SHOPPING_SPOTLIGHT));
        assertTrue(Ads.isSpotlight("shopping_spotlight"));
        assertFalse(Ads.isSpotlight(StoryKind.IDEAS_FOR_YOU));
        assertFalse(Ads.isSpotlight(null));
    }

    @Test
    public void aTypedSpotlightStaysWithHideAdsOffOrPaused() {
        Settings.HIDE_ADS.save(false);
        List<Object> off = typedStories();
        assertSame(off, FeedFilter.filter(off));
        Settings.HIDE_ADS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        List<Object> paused = typedStories();
        assertSame(paused, FeedFilter.filter(paused));
    }

    @Test
    public void hideShoppingStillTakesTheTypedSpotlightOnItsOwn() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_ADS, PatchFamily.Capability.FEED_SHOPPING));
        Settings.HIDE_ADS.save(false);
        Settings.HIDE_SHOPPING.save(true);
        List<Object> page = new ArrayList<>(Arrays.asList(new TypedStory("typedSpotlight", StoryKind.SHOPPING_SPOTLIGHT),
                new TypedStory("typedIdeas", StoryKind.IDEAS_FOR_YOU)));
        assertEquals("[typedIdeas]", FeedFilter.filter(page).toString());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("shopping placement removed"));
        assertFalse(report, report.contains("promoted pin removed"));
    }

    @Test
    public void anAdOnlyViewStaysGoneAndSizelessWhileTheSwitchIsOn() {
        assertEquals(View.GONE, Ads.adViewVisibility(View.VISIBLE));
        assertEquals(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.EXACTLY),
                Ads.adViewMeasureSpec(View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.AT_MOST)));

        Settings.HIDE_ADS.save(false);
        assertEquals(View.VISIBLE, Ads.adViewVisibility(View.VISIBLE));
        int spec = View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.AT_MOST);
        assertEquals(spec, Ads.adViewMeasureSpec(spec));

        Settings.HIDE_ADS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(View.INVISIBLE, Ads.adViewVisibility(View.INVISIBLE));
        assertEquals(spec, Ads.adViewMeasureSpec(spec));
    }

    /** Pinterest's consent vendors, shaped like its enum: the check is asked about one at a time. */
    private enum ConsentVendor { APPSFLYER, GOOGLE_MOBILE_ADS, META_AUDIENCE_NETWORK }

    /**
     * Pinterest 14.43.0 loads Meta's Audience Network for ad slots once its consent check says yes.
     * With Hide ads on, the check is answered no for Meta alone, so Pinterest takes its own revoked
     * consent path; every other vendor, and anything that isn't a vendor, gets Pinterest's answer.
     */
    @Test
    public void hideAdsWithholdsConsentFromMetasAdSdkOnly() {
        assertTrue(Ads.skipMetaConsent(ConsentVendor.META_AUDIENCE_NETWORK));
        assertFalse(Ads.skipMetaConsent(ConsentVendor.GOOGLE_MOBILE_ADS));
        assertFalse(Ads.skipMetaConsent(ConsentVendor.APPSFLYER));
        assertFalse(Ads.skipMetaConsent("META_AUDIENCE_NETWORK"));
        assertFalse(Ads.skipMetaConsent(null));
        assertTrue(report(), report().contains("Meta ad SDK consent withheld"));

        Settings.HIDE_ADS.save(false);
        assertFalse(Ads.skipMetaConsent(ConsentVendor.META_AUDIENCE_NETWORK));

        Settings.HIDE_ADS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(Ads.skipMetaConsent(ConsentVendor.META_AUDIENCE_NETWORK));
    }

    /**
     * Pinterest 14.44.0 can show a full-screen ad when a pin is tapped. With Hide ads on, its
     * killswitch read answers that interstitials are off and its experiment check answers no, so the
     * pin opens at once; off or paused, both questions get Pinterest's own answer.
     */
    @Test
    public void hideAdsAnswersBothInterstitialQuestionsOnlyWhileOn() {
        assertTrue(Ads.killInterstitials());
        assertTrue(Ads.skipInterstitials());
        String report = report();
        assertTrue(report, report.contains("Interstitial killswitch read as on"));
        assertTrue(report, report.contains("Interstitial experiment answered no"));

        Settings.HIDE_ADS.save(false);
        assertFalse(Ads.killInterstitials());
        assertFalse(Ads.skipInterstitials());

        Settings.HIDE_ADS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(Ads.killInterstitials());
        assertFalse(Ads.skipInterstitials());
    }

    @Test
    public void hideAdsTakesTheAdsOutOfAModuleThatStays() {
        Settings.HIDE_AI_PINS.save(false);
        Module module = new Module("module", plain, promoted, labeled, "a note", adData, promotionId);
        List<Object> page = new ArrayList<>(Arrays.asList(plain, module, ideas));
        assertSame(page, FeedFilter.filter(page));
        assertEquals("[plain, labeled, a note]", module.objects.toString());
        assertEquals("[a.jpg, b.jpg]", module.images.toString());
        assertTrue(report(), report().contains("promoted pin removed from a module"));
        assertFalse(report(), report().contains("module left empty removed"));
    }

    @Test
    public void aModuleOfNothingButAdsGoesWithThem() {
        Module module = new Module("allAds", promoted, thirdParty);
        assertEquals("[plain, ideas]", FeedFilter.filter(new ArrayList<>(Arrays.asList(plain, module, ideas))).toString());
        assertEquals("[]", module.objects.toString());
        assertTrue(report(), report().contains("module left empty removed"));
    }

    @Test
    public void searchChipsDontKeepAModuleWhosePinsAreGone() {
        ChipModule module = new ChipModule(promoted, thirdParty);
        assertEquals("[plain, ideas]", FeedFilter.filter(new ArrayList<>(Arrays.asList(plain, module, ideas))).toString());
        assertEquals(1, module.chips.size());
        assertTrue(report(), report().contains("module left empty removed"));
    }

    @Test
    public void bothSwitchesTakeLabeledPinsOutOfAModuleToo() {
        Settings.HIDE_AI_PINS.save(true);
        Module module = new Module("module", plain, labeled, promoted, emptyLabels);
        FeedFilter.filter(new ArrayList<>(Arrays.asList(module)));
        assertEquals("[plain, emptyLabels]", module.objects.toString());
        assertTrue(report(), report().contains("AI-labeled pin removed from a module"));
    }

    @Test
    public void aWrappedPinIsJudgedByThePinItHolds() {
        WrappedModule module = new WrappedModule();
        module.objects = Arrays.asList(new Wrapper(plain, null), new Wrapper(promoted, null), new Wrapper(null, spotlight),
                new Wrapper(null, ideas), new Wrapper(null, null));
        assertEquals("[wrapped]", FeedFilter.filter(new ArrayList<>(Arrays.asList(module))).toString());
        assertEquals("[plain, ideas, null]", module.objects.toString());
        assertEquals("[1, 2, 3]", module.contentIds.toString());
    }

    /** Visual search holds each pin and module in an object of its own, so what's judged is the model inside it. */
    @Test
    public void aNewerPageIsJudgedByThePinOrModuleInsideEachItem() {
        Module row = new Module("row", promoted, plain);
        List<Object> items = screen(thirdParty, plain, spotlight, row, adData, ideas, promotionId);
        items.add(2, "a heading");
        items.add(null);
        List<?> kept = FeedFilter.filterPage(items);
        assertEquals("[item plain, a heading, item row, item ideas, null]", kept.toString());
        assertSame("the screen's own object stays, not the pin inside it", items.get(1), kept.get(0));
        assertEquals("[plain]", row.objects.toString());
        assertTrue(report(), report().contains("promoted pin removed 4"));
        assertTrue(report(), report().contains("promoted pin removed from a module 1"));
    }

    @Test
    public void aNewerPageWithNothingToTakeOrHideAdsOffOrPausedComesBackAsItself() {
        Settings.HIDE_AI_PINS.save(false);
        List<Object> clean = screen(plain, labeled, ideas);
        assertSame(clean, FeedFilter.filterPage(clean));
        List<Object> none = new ArrayList<>();
        assertSame(none, FeedFilter.filterPage(none));
        assertNull(FeedFilter.filterPage(null));

        List<Object> ads = screen(promoted, plain);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertSame(ads, FeedFilter.filterPage(ads));
        PauseForTests.resume();
        Settings.HIDE_ADS.save(false);
        assertSame(ads, FeedFilter.filterPage(ads));
        Settings.HIDE_ADS.save(true);
        assertEquals("[item plain]", FeedFilter.filterPage(ads).toString());
    }

    @Test
    public void aNewerPageOfNothingButAdsComesBackEmpty() {
        assertEquals("[]", FeedFilter.filterPage(screen(promoted, adData)).toString());
    }

    /** Half of the newer pages are made from a list that already went through, so nothing on it is counted twice. */
    @Test
    public void aNewerPageLeavesWhatAnotherListAlreadyJudged() {
        signedIn("me");
        Pin mine = labeledOn("mine", new OwnedBoard(new User("me"), false));
        List<?> judged = FeedFilter.filter(new ArrayList<Object>(Arrays.asList(mine, promoted, plain)));
        assertEquals("[mine, plain]", judged.toString());
        assertTrue(report(), report().contains("pin of yours left in 1"));

        List<Object> items = screen(judged.toArray());
        assertSame(items, FeedFilter.filterPage(items));
        assertTrue(report(), report().contains("pin of yours left in 1"));
        assertTrue(report(), report().contains("promoted pin removed 1"));
        // A pin the first list never saw is judged beside them.
        items.add(1, new ScreenItem(adData));
        assertEquals("[item mine, item plain]", FeedFilter.filterPage(items).toString());
        assertTrue(report(), report().contains("pin of yours left in 1"));
        assertTrue(report(), report().contains("promoted pin removed 2"));
    }

    /** The ones a module kept count too, since a newer page can be made from a module's own pins. */
    @Test
    public void aNewerPageMadeFromAModulesPinsCountsThemOnce() {
        signedIn("me");
        Pin mine = labeledOn("mine", new OwnedBoard(new User("me"), false));
        FeedFilter.filter(new ArrayList<Object>(Arrays.asList(new Module("row", mine, promoted))));
        assertTrue(report(), report().contains("pin of yours left in 1"));
        List<Object> items = screen(mine);
        assertSame(items, FeedFilter.filterPage(items));
        assertTrue(report(), report().contains("pin of yours left in 1"));
    }

    /** A module inside another is never opened, so a newer page that shows it on its own still opens it. */
    @Test
    public void aNewerPageOpensAModuleAnotherModuleHeld() {
        signedIn("me");
        Pin mine = labeledOn("mine", new OwnedBoard(new User("me"), false));
        Module inner = new Module("inner", promoted, plain, mine);
        FeedFilter.filter(new ArrayList<Object>(Arrays.asList(new Module("outer", plain, inner))));
        assertEquals("[promoted, plain, mine]", inner.objects.toString());
        List<Object> items = screen(inner);
        assertSame(items, FeedFilter.filterPage(items));
        assertEquals("[plain, mine]", inner.objects.toString());
        assertTrue(report(), report().contains("promoted pin removed from a module 1"));
        assertTrue(report(), report().contains("pin of yours left in 1"));
        // Opened now, so a second page of it opens nothing again and counts nothing more.
        FeedFilter.filterPage(screen(inner));
        assertTrue(report(), report().contains("promoted pin removed from a module 1"));
        assertTrue(report(), report().contains("pin of yours left in 1"));
    }

    /** A module Pinterest was changing while it was read keeps its ads that once, and the next page tries again. */
    @Test
    public void aModuleThatCouldNotBeReadIsOpenedByTheNextNewerPage() {
        Module module = new Module("module");
        boolean[] changing = {true};
        module.objects = new ArrayList<Object>(Arrays.asList(plain, promoted)) {
            @Override public Object get(int index) {
                if (changing[0]) throw new IndexOutOfBoundsException("changed while read");
                return super.get(index);
            }
        };
        List<Object> list = new ArrayList<>(Arrays.asList(module, plain));
        assertSame(list, FeedFilter.filter(list));
        assertTrue(report(), report().contains("module filter"));
        changing[0] = false;
        FeedFilter.filterPage(screen(module, plain));
        assertEquals("[plain]", module.objects.toString());
    }

    /** A pin left in for being yours isn't yours on the next account. */
    @Test
    public void aPinOfYoursIsJudgedAgainOnAnotherAccount() {
        signedIn("me");
        Pin mine = labeledOn("mine", new OwnedBoard(new User("me"), false));
        FeedFilter.filter(new ArrayList<Object>(Arrays.asList(mine, plain)));
        assertEquals("[item mine, item plain]", FeedFilter.filterPage(screen(mine, plain)).toString());
        signedIn("someone else");
        assertEquals("[item plain]", FeedFilter.filterPage(screen(mine, plain)).toString());
    }

    /** What another list kept holds only for the switches it was kept under, and only for the last pages. */
    @Test
    public void aKeptPinIsJudgedAgainAfterASwitchChangesOrManyPagesLater() {
        Settings.HIDE_AI_PINS.save(false);
        FeedFilter.filter(new ArrayList<Object>(Arrays.asList(labeled, plain)));
        assertEquals("[item labeled, item plain]", FeedFilter.filterPage(screen(labeled, plain)).toString());
        Settings.HIDE_AI_PINS.save(true);
        assertEquals("[item plain]", FeedFilter.filterPage(screen(labeled, plain)).toString());

        signedIn("me");
        Pin mine = labeledOn("mine", new OwnedBoard(new User("me"), false));
        FeedFilter.filter(new ArrayList<Object>(Arrays.asList(mine)));
        FeedFilter.filterPage(screen(mine));
        assertTrue(report(), report().contains("pin of yours left in 1"));
        List<Object> later = new ArrayList<>();
        for (int i = 0; i < FeedFilter.JUDGED_LIMIT; i++) later.add(new Pin("later" + i));
        FeedFilter.filter(later);
        FeedFilter.filterPage(screen(mine));
        assertTrue(report(), report().contains("pin of yours left in 2"));
    }

    @Test
    public void hideShoppingTakesAProductStoryOffANewerPage() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_ADS, PatchFamily.Capability.FEED_SHOPPING));
        List<Object> items = screen(new Story("products", "search_1p_related_products_module"),
                new Story("articles", "search_article_landing_page_header"), plain);
        assertSame(items, FeedFilter.filterPage(items));
        Settings.HIDE_SHOPPING.save(true);
        assertEquals("[item articles, item plain]", FeedFilter.filterPage(items).toString());
    }

    @Test
    public void aNewerPageThatFailsPartwayIsShownAsItWas() {
        List<Object> items = new ArrayList<Object>(screen(plain, promoted, adData)) {
            @Override public Object get(int index) {
                if (index == 2) throw new IllegalStateException("unreadable");
                return super.get(index);
            }
        };
        assertSame(items, FeedFilter.filterPage(items));
        assertFalse(report(), report().contains("promoted pin removed"));
        assertTrue(report(), report().contains("page filter"));
    }

    @Test
    public void aModuleInsideAModuleIsJudgedButNotOpened() {
        Module inner = new Module("inner", promoted);
        Module outer = new Module("outer", plain, inner);
        FeedFilter.filter(new ArrayList<>(Arrays.asList(outer)));
        assertEquals("[plain, inner]", outer.objects.toString());
        assertEquals("[promoted]", inner.objects.toString());
    }

    @Test
    public void aListThatCantBeSwappedStaysAndCountsNothing() {
        FixedModule module = new FixedModule(promoted, plain);
        assertEquals("[fixed]", FeedFilter.filter(new ArrayList<>(Arrays.asList(module))).toString());
        assertEquals("[promoted, plain]", module.objects.toString());
        assertFalse(report(), report().contains("from a module"));
    }

    @Test
    public void aModuleKeepsEverythingWithHideAdsOffOrPaused() {
        Settings.HIDE_ADS.save(false);
        Module off = new Module("off", plain, promoted);
        List<Object> page = new ArrayList<>(Arrays.asList(off));
        assertSame(page, FeedFilter.filter(page));
        assertEquals("[plain, promoted]", off.objects.toString());

        Settings.HIDE_ADS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        Module paused = new Module("paused", plain, promoted);
        FeedFilter.filter(new ArrayList<>(Arrays.asList(paused)));
        assertEquals("[plain, promoted]", paused.objects.toString());
    }

    @Test
    public void theDebugLineSaysWhatAModuleHoldsAndWhichAdFieldsAreSet() {
        Module module = new Module("module", plain, promoted, "a note", adData);
        String line = ModuleItems.describe(module);
        assertTrue(line, line.startsWith("Module ideas_for_you; "));
        assertTrue(line, line.contains("objects 4: Pin Pin[is_promoted=true] (java.lang.String) Pin[ad_data=set]"));
        assertTrue(line, line.contains("images 2: (java.lang.String) (java.lang.String)"));
        assertFalse("an entry's own text stays out: " + line, line.contains("a note") || line.contains("a.jpg"));
        assertFalse("a promotion id's value stays out: " + line, ModuleItems.describe(new Module("ids", promotionId)).contains("123"));
    }

    /** #67: Search's holiday promos carry no ad mark, only where they came from, on the story or in its link. */
    @Test
    public void aSeasonalSearchPromoLeavesByItsSourceOrItsLink() {
        String[] bySource = {"slp_rec_seasonal", null};
        String[] byLink = {null, "https://www.pinterest.com/search/pins/?q=winter&rs=slp_rec_seasonal"};
        String[] byBlankSource = {" ", "pinterest://search/pins/?rs=slp_rec_seasonal&q=winter"};
        List<Object> stay = Arrays.asList(
                new String[]{"slp_rec", null},
                new String[]{"slp_rec_seasonal_recent", "pinterest://search/pins/?q=slp_rec_seasonal"},
                new String[]{null, "pinterest://search/pins/?rs=slp_rec_seasonal_2"},
                new String[]{null, "mailto:slp_rec_seasonal?rs=slp_rec_seasonal"},
                new String[]{null, null},
                plain);
        List<Object> page = new ArrayList<>(Arrays.asList(bySource, byLink, byBlankSource));
        page.addAll(1, stay);

        Settings.HIDE_ADS.save(false);
        assertSame("off", page, FeedFilter.filter(page));
        Settings.HIDE_ADS.save(true);
        assertEquals(stay, FeedFilter.filter(page));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertSame("paused", page, FeedFilter.filter(page));
    }

    @Test
    public void aReformattedPromotionOrCampaignIdMarksAnAd() {
        ReformattedPin pin = new ReformattedPin();
        assertFalse(Ads.isAd(pin));
        pin.promotion = " ";
        assertFalse(Ads.isAd(pin));
        pin.promotion = "1234";
        assertTrue(Ads.isAd(pin));
        pin.promotion = null;
        pin.campaign = "5678";
        assertTrue(Ads.isAd(pin));
    }
}
