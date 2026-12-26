/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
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
 * Filter feed's Muted words on the shared list hook, against stand-ins shaped like 14.41.0's pin
 * (pe) and a board, each field named the way Pinterest's renamed Gson annotation names it.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class MutedWordsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Json {
        String value();

        String[] alternate() default {};
    }

    static final class Pin {
        @Json("id") String id;
        @Json("title") String title = "";
        @Json("grid_title") String gridTitle = "";
        @Json("description") String description = "";
        @Json("domain") String domain;
        @Json("is_video") Boolean video;
        @Json("pinner") User pinner;
        @Json("native_creator") User nativeCreator;
        @Json("origin_pinner") User originPinner;

        Pin(String id) {
            this.id = id;
        }

        @Override public String toString() {
            return id;
        }
    }

    /** Who saved, made or first pinned a pin, by username. */
    static final class User {
        @Json("username") String username;

        User(String username) {
            this.username = username;
        }
    }

    /** A board: a title and a description, but no grid title, so it isn't a pin. */
    static final class Board {
        @Json("id") String id = "board";
        @Json("title") String title = "Cake ideas";
        @Json("description") String description = "Every cake I like";

        @Override public String toString() {
            return id;
        }
    }

    /** A feed module the way FeedFilterTest's is: its pins in a list with no JSON name. */
    static final class Module {
        @Json("id") String id;
        @Json("story_type") String storyType = "ideas_for_you";
        List<Object> objects;

        Module(String id, Object... objects) {
            this.id = id;
            this.objects = Arrays.asList(objects);
        }

        @Override public String toString() {
            return id;
        }
    }

    private static Pin titled(String id, String title) {
        Pin pin = new Pin(id);
        pin.title = title;
        return pin;
    }

    @Before
    public void install() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_ADS, PatchFamily.Capability.FEED_MUTED_WORDS));
        Settings.HIDE_ADS.save(false);
    }

    @After
    public void restore() {
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        Settings.HIDE_ADS.resetToDefault();
        Settings.HIDE_VIDEO_PINS.resetToDefault();
        Settings.BLUR_MUTED_PINS.resetToDefault();
        Settings.MUTED_WORDS.resetToDefault();
        ModelFields.clearForTests();
        ModuleItems.clearForTests();
        HookStatus.clear();
    }

    /** The report's line for [family], or "" when it has none. */
    private static String line(String family) {
        for (String line : HookStatus.report()) {
            if (line.startsWith(family + ":")) return line;
        }
        return "";
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    @Test
    public void anEmptyListTakesNothing() {
        assertEquals("", Settings.MUTED_WORDS.get());
        List<Object> page = new ArrayList<>(Arrays.asList(titled("cake", "Wedding cake"), new Board()));
        assertSame(page, FeedFilter.filter(page));
    }

    /**
     * Title, grid title and description are read, whatever their case and spacing, and an entry
     * only counts as whole words: "cake" isn't in "cupcakes" or "weddingcake", and "wedding dress"
     * isn't in "wedding guest dress". A board named after a muted word stays.
     */
    @Test
    public void aWordOrPhraseTakesThePinsThatSayItAsWholeWords() {
        Settings.MUTED_WORDS.save("cake, wedding dress");
        Pin cake = titled("cake", "Wedding Cake Ideas");
        Pin cupcakes = titled("cupcakes", "Easy cupcakes");
        Pin joined = new Pin("joined");
        joined.gridTitle = "weddingcake topper";
        Pin dress = new Pin("dress");
        dress.description = "Lace WEDDING\n   dress for spring";
        Pin guest = titled("guest", "Wedding guest dress");
        Pin tagged = new Pin("tagged");
        tagged.description = "so good #cake";
        Pin photo = titled("photo", "Sunset");
        List<Object> page = new ArrayList<>(Arrays.asList(cake, cupcakes, joined, dress, guest, tagged, photo, new Board()));
        assertEquals("[cupcakes, joined, guest, photo, board]", FeedFilter.filter(page).toString());
        assertTrue(report(), line(FamilyNames.FILTER_FEED).contains("muted word pin removed 3"));
    }

    /** Turkish İ and ı read as a plain i, so either spelling of a muted word finds the other. */
    @Test
    public void dottedAndDotlessIReadAsOne() {
        Settings.MUTED_WORDS.save("kırmızı\nİstanbul");
        Pin upper = titled("upper", "KIRMIZI elbise");
        Pin plain = titled("plain", "Kirmizi ruj");
        Pin city = titled("city", "istanbul sokakları");
        Pin longer = titled("longer", "Kırmızıbiber salçası");
        List<Object> page = new ArrayList<>(Arrays.asList(upper, plain, city, longer));
        assertEquals("[longer]", FeedFilter.filter(page).toString());
    }

    /** A title's curly apostrophe matches the straight one a keyboard types. */
    @Test
    public void aCurlyApostropheReadsAsAStraightOne() {
        Settings.MUTED_WORDS.save("mom's kitchen");
        Pin curly = titled("curly", "Mom’s Kitchen Tour");
        Pin moms = titled("moms", "Moms kitchen");
        List<Object> page = new ArrayList<>(Arrays.asList(curly, moms));
        assertEquals("[moms]", FeedFilter.filter(page).toString());
    }

    /**
     * Chinese, Japanese and Thai put no spaces between words, so a muted word there counts inside a
     * run of text, and one of their letters next to a Latin word is a boundary for it. A spaced
     * script keeps its boundary, and a tone mark on the phrase's last letter makes it another word.
     */
    @Test
    public void aScriptWithoutSpacesMatchesInsideARun() {
        Settings.MUTED_WORDS.save("蛋糕\nケーキ\nเค้ก\ncake");
        Pin chinese = titled("chinese", "生日蛋糕食谱");
        Pin japanese = titled("japanese", "誕生日ケーキの作り方");
        Pin thai = titled("thai", "สูตรเค้กวันเกิด");
        Pin mixed = titled("mixed", "生日cake");
        Pin cupcakes = titled("cupcakes", "Mini cupcakes");
        List<Object> page = new ArrayList<>(Arrays.asList(chinese, japanese, thai, mixed, cupcakes));
        assertEquals("[cupcakes]", FeedFilter.filter(page).toString());

        // "เค" with the tone mark ้ after it is the start of "เค้ก", not the word "เค".
        Settings.MUTED_WORDS.save("เค");
        List<Object> marked = new ArrayList<>(Arrays.asList(titled("thai", "สูตรเค้กวันเกิด")));
        assertEquals("[thai]", FeedFilter.filter(marked).toString());

        // A word ending in the long vowel mark ー is still Japanese, so the 2 after it doesn't join it.
        Settings.MUTED_WORDS.save("コーヒー");
        List<Object> counted = new ArrayList<>(Arrays.asList(titled("coffee", "コーヒー2杯の淹れ方"), titled("tea", "紅茶")));
        assertEquals("[tea]", FeedFilter.filter(counted).toString());
    }

    // One letter, two encodings: é as one code point or as e plus the combining acute accent, and the
    // Korean word for cake as three syllables or as the six jamo they're built from.
    static final String E_ACUTE = String.valueOf((char) 0x00E9);
    static final String COMBINING_ACUTE = String.valueOf((char) 0x0301);
    static final String I_ACUTE = String.valueOf((char) 0x00ED);
    /** "crème brûlée" with each accented letter as one code point, and with each as a letter and a mark. */
    static final String CREME_BRULEE = new String(new int[]{'c', 'r', 0x00E8, 'm', 'e', ' ', 'b', 'r', 0x00FB, 'l', 0x00E9, 'e'}, 0, 12);
    static final String CREME_BRULEE_MARKED = new String(new int[]{'c', 'r', 'e', 0x0300, 'm', 'e', ' ', 'b', 'r', 'u', 0x0302, 'l', 'e', 0x0301, 'e'}, 0, 15);
    static final String CAKE_KO = new String(new int[]{0xCF00, 0xC774, 0xD06C}, 0, 3);
    static final String CAKE_KO_JAMO = new String(new int[]{0x110F, 0x1166, 0x110B, 0x1175, 0x110F, 0x1173}, 0, 6);

    private static String nfc(String text) {
        return java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFC);
    }

    /**
     * A muted word typed one way finds a title written the other way, accented Latin and Korean
     * alike, but nothing folds accents away: "ai" still doesn't find "aí" in either encoding, and
     * "café" doesn't find "cafe". The list keeps what was typed.
     */
    @Test
    public void composedAndDecomposedLettersReadAsOne() {
        assertFalse(CREME_BRULEE.equals(CREME_BRULEE_MARKED));
        assertEquals(CREME_BRULEE, nfc(CREME_BRULEE_MARKED));
        assertFalse(CAKE_KO.equals(CAKE_KO_JAMO));
        assertEquals(CAKE_KO, nfc(CAKE_KO_JAMO));

        String typed = "cafe" + COMBINING_ACUTE + "\n" + CREME_BRULEE + "\n" + CAKE_KO_JAMO + "\nai";
        Settings.MUTED_WORDS.save(typed);
        Pin cafe = titled("cafe", "Caf" + E_ACUTE + " au lait");
        Pin creme = new Pin("creme");
        creme.description = "Easy " + CREME_BRULEE_MARKED.toUpperCase(java.util.Locale.ROOT) + " for two";
        Pin korean = titled("korean", CAKE_KO + " " + CAKE_KO);
        Pin plain = titled("plain", "Cafe sign");
        Pin composedAi = titled("composedAi", "Vem a" + I_ACUTE);
        Pin decomposedAi = titled("decomposedAi", "Vem ai" + COMBINING_ACUTE);
        List<Object> page = new ArrayList<>(Arrays.asList(cafe, creme, korean, plain, composedAi, decomposedAi));
        assertEquals("[plain, composedAi, decomposedAi]", FeedFilter.filter(page).toString());
        assertTrue(report(), line(FamilyNames.FILTER_FEED).contains("muted word pin removed 3"));
        assertEquals("the list stays as it was typed", typed, Settings.MUTED_WORDS.savedValue());
    }

    @Test
    public void mutedPinsLeaveAModuleAndAModuleOfOnlyMutedPinsGoes() {
        Settings.MUTED_WORDS.save("cake");
        Pin photo = titled("photo", "Sunset");
        Module mixed = new Module("mixed", photo, titled("cake1", "Cake"));
        Module muted = new Module("muted", titled("cake2", "Lemon cake"));
        assertEquals("[mixed]", FeedFilter.filter(new ArrayList<>(Arrays.asList(mixed, muted))).toString());
        assertEquals("[photo]", mixed.objects.toString());
        String filterFeed = line(FamilyNames.FILTER_FEED);
        assertTrue(report(), filterFeed.contains("muted word pin removed from a module 2"));
        assertTrue(report(), filterFeed.contains("module left empty removed 1"));
    }

    /** With Hide video pins on too, a muted video counts as a video, the earlier one in the order. */
    @Test
    public void aMutedVideoCountsAsAVideoWhenBothAreOn() {
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_ADS,
                PatchFamily.Capability.FEED_VIDEO_PINS, PatchFamily.Capability.FEED_MUTED_WORDS));
        Settings.HIDE_VIDEO_PINS.save(true);
        Settings.MUTED_WORDS.save("cake");
        Pin video = titled("video", "Cake decorating");
        video.video = true;
        assertEquals("[photo]", FeedFilter.filter(new ArrayList<>(Arrays.asList(titled("photo", "Sunset"), video))).toString());
        String filterFeed = line(FamilyNames.FILTER_FEED);
        assertTrue(report(), filterFeed.contains("video pin removed 1"));
        assertFalse(report(), filterFeed.contains("muted word pin removed"));
    }

    @Test
    public void pauseOrAMissingCapabilityKeepsEveryPin() {
        Settings.MUTED_WORDS.save("cake");
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        List<Object> paused = new ArrayList<>(Collections.singletonList(titled("cake", "Cake")));
        assertSame(paused, FeedFilter.filter(paused));
        assertEquals("cake", Settings.MUTED_WORDS.savedValue());
        PauseForTests.resume();
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_ADS));
        List<Object> missing = new ArrayList<>(Collections.singletonList(titled("cake", "Cake")));
        assertSame(missing, FeedFilter.filter(missing));
    }

    @Test
    public void aListIsNormalizedOnceAndReadAgainOnlyWhenItChanges() {
        List<String> first = MutedWords.phrasesOf("Cake\nWedding Dress");
        assertEquals(Arrays.asList("cake", "wedding dress"), first);
        assertSame(first, MutedWords.phrasesOf("Cake\nWedding Dress"));
        assertEquals(Collections.singletonList("kirmizi"), MutedWords.phrasesOf("Kırmızı"));
        assertEquals(Collections.emptyList(), MutedWords.phrasesOf(""));
        assertFalse(MutedWords.isMuted(new Board(), MutedWords.phrasesOf("cake"), Collections.emptyList()));
        assertFalse(MutedWords.isMuted(null, MutedWords.phrasesOf("cake"), Collections.emptyList()));
    }

    /**
     * #65: an entry that's an {@code @} and then a username names an account: up to 30 letters,
     * digits, underscores, dots or hyphens, in any case. A space after the {@code @}, an address or a
     * lone {@code @} stays a plain phrase.
     */
    @Test
    public void anAtUsernameEntryNamesAnAccount() {
        assertEquals("cake_lover", MutedWords.username("@cake_lover"));
        assertEquals("a.b-c_1", MutedWords.username("@a.b-c_1"));
        assertEquals(null, MutedWords.username("@"));
        assertEquals(null, MutedWords.username("@ cake"));
        assertEquals(null, MutedWords.username("me@home"));
        assertEquals(null, MutedWords.username("@cake!"));
        StringBuilder thirty = new StringBuilder("@");
        for (int i = 0; i < MutedWords.MAX_USERNAME; i++) thirty.append('x');
        assertEquals(MutedWords.MAX_USERNAME, MutedWords.username(thirty.toString()).length());
        assertEquals(null, MutedWords.username(thirty.append('x').toString()));
        assertEquals(new HashSet<>(Collections.singletonList("cake_lover")), MutedWords.usernamesOf("@Cake_Lover, @ cake, me@home, cake"));
        assertEquals(Collections.emptySet(), MutedWords.usernamesOf("cake"));
    }

    /**
     * #65: a muted account's pins leave whether it saved, made or first pinned them, matched on the
     * username whatever its case, and count as muted words. The entry still finds its text in a title.
     * A page of only that account's pins is its own profile or board, opened on purpose, so it stays.
     */
    @Test
    public void anAtUsernameEntryTakesThatAccountsPins() {
        Settings.MUTED_WORDS.save("@Cake_Lover, @ cake");
        Pin saved = new Pin("saved");
        saved.pinner = new User("CAKE_LOVER");
        Pin made = new Pin("made");
        made.pinner = new User("baker");
        made.nativeCreator = new User("cake_lover");
        Pin first = new Pin("first");
        first.pinner = new User("baker");
        first.originPinner = new User("Cake_Lover");
        Pin named = titled("named", "Recipes from @cake_lover");
        named.pinner = new User("baker");
        Pin plain = titled("plain", "Cake");
        plain.pinner = new User("baker");
        List<Object> page = new ArrayList<>(Arrays.asList(saved, made, first, named, plain, new Board()));
        assertEquals("[plain, board]", FeedFilter.filter(page).toString());
        assertTrue(report(), line(FamilyNames.FILTER_FEED).contains("muted word pin removed 4"));

        Pin other = new Pin("other");
        other.pinner = new User("cake_lover");
        List<Object> theirs = new ArrayList<>(Arrays.asList(saved, other));
        assertSame(theirs, FeedFilter.filter(theirs));
    }

    private static Pin from(String id, String domain) {
        Pin pin = titled(id, "Sunday dinner");
        pin.domain = domain;
        return pin;
    }

    private static List<Object> sitePage() {
        return new ArrayList<>(Arrays.asList(from("site", "example.com"), from("subdomain", "Recipes.Example.com"),
                from("lookalike", "notexample.com"), from("longer", "example.com.au"), from("uploaded", "Uploaded by user"),
                from("none", null), new Board()));
    }

    /** A website entry takes the pins that link to it or to a subdomain of it, or keeps them blurred with that switch on. */
    @Test
    public void aWebsiteEntryTakesThatSitesPins() {
        Settings.MUTED_WORDS.save("Example.com");
        assertEquals("[lookalike, longer, uploaded, none, board]", FeedFilter.filter(sitePage()).toString());
        assertTrue(report(), line(FamilyNames.FILTER_FEED).contains("muted word pin removed 2"));

        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.FEED_MUTED_WORDS,
                PatchFamily.Capability.BLUR_FILTERED_PINS));
        Settings.BLUR_MUTED_PINS.save(true);
        List<Object> page = sitePage();
        assertSame(page, FeedFilter.filter(page));
        assertTrue(report(), line(FamilyNames.FILTER_FEED).contains("muted word pin blurred 2"));
    }

    /** Only an entry shaped like a host name is a website. Anything else, a dot or not, is still a phrase. */
    @Test
    public void aPhraseWithASpaceOrWithoutADotIsNoWebsite() {
        for (String site : new String[]{"example.com", "www.example.com", "https://www.example.com/", "http://example.com"}) {
            assertEquals(site, "example.com", MutedWords.site(site));
        }
        assertEquals("shop.my-site.co.uk", MutedWords.site("shop.my-site.co.uk"));
        for (String phrase : new String[]{"cake", "example com", "visit example.com", "st. patrick", "3.5", "e.g.", "p.s", ".com",
                "example..com", "-example.com", "@example.com", "example.com/cakes", ""}) {
            assertEquals(phrase, null, MutedWords.site(phrase));
        }
        Settings.MUTED_WORDS.save("example\nvisit example.com");
        List<Object> page = sitePage();
        page.add(titled("said", "Visit Example.com today"));
        assertEquals("[site, subdomain, lookalike, longer, uploaded, none, board]", FeedFilter.filter(page).toString());
    }
}
