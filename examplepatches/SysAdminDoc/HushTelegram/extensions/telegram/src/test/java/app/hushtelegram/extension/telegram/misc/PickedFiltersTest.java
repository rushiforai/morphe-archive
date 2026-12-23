/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.app.Activity;
import android.os.Looper;
import app.hushtelegram.extension.shared.L10nTablesForTests;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLockForTests;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;

/** Hide stickers and forwards you pick (#128): the menu items, what they leave out, and the list. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {PickedFiltersTest.Menu.class, PickedFiltersTest.Json.class, PickedFiltersTest.Hidden.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class PickedFiltersTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int HIDE_ICON = 0x7f010005;
    private static final long GROUP = -100123L, CHANNEL = -200456L, PERSON = 42L;
    private static final long STICKER = 5512345678901L, PACK = 7712345678901L, GIF = 6612345678901L, PHOTO = 4412345678901L;

    // Telegram's TL classes as far as the filter reads them, under their schema names.
    public static class Peer { public long user_id, chat_id, channel_id; }
    public static class Forward { public Peer from_id; }
    public static class InputStickerSet { public long id, access_hash; }
    public static class TL_documentAttributeSticker { public String alt; public InputStickerSet stickerset; }
    public static class TL_documentAttributeAnimated {}
    public static class TL_documentAttributeVideo { public double duration; }
    public static class Document { public long id; public ArrayList<Object> attributes = new ArrayList<>(); }
    public static class Photo { public long id; }
    public static class Media { public Document document; public Photo photo; }
    public static class TlMessage { public boolean out; public Forward fwd_from; public Media media; }

    /** A message as the open chat holds it, with what Telegram's MessageObject answers for it. */
    static final class Message {
        TlMessage owner = new TlMessage();
        int id;
        long dialog;
        String forwardName;
        String fileName;
        boolean live;
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        static Object selected;
        static Activity activity;
        static ArrayList<Object> album;

        @Implementation protected static Object selected(Object chat) { return selected; }
        @Implementation protected static Activity activity(Object chat) { return activity; }
        @Implementation protected static ArrayList<?> grouped(Object chat) { return album; }
        @Implementation protected static int id(Object message) { return message instanceof Message ? ((Message) message).id : 0; }
        @Implementation protected static long dialog(Object message) { return message instanceof Message ? ((Message) message).dialog : 0L; }
        @Implementation protected static String forwardName(Object message) { return message instanceof Message ? ((Message) message).forwardName : null; }
        @Implementation protected static String documentName(Object message) { return message instanceof Message ? ((Message) message).fileName : null; }
    }

    @Implements(value = ViewJson.class, isInAndroidSdk = false)
    public static class Json {
        @Implementation protected static Object owner(Object message) { return message instanceof Message ? ((Message) message).owner : null; }
    }

    @Implements(value = HiddenMessages.class, isInAndroidSdk = false)
    public static class Hidden {
        static final List<List<Integer>> vanished = new ArrayList<>();
        @Implementation protected static boolean apart(Object message) { return false; }
        @Implementation protected static boolean live(Object message) { return message instanceof Message && ((Message) message).live; }
        @Implementation protected static void vanish(Object message, ArrayList<Integer> ids) { vanished.add(new ArrayList<>(ids)); }
        @Implementation protected static int icon() { return HIDE_ICON; }
    }

    private ActivityController<Activity> controller;

    @Before public void setUp() throws Exception {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.HIDE_FOR_ME, PatchFamily.Capability.VIEW_JSON);
        Settings.HIDE_PICKED.save(true);
        controller = Robolectric.buildActivity(Activity.class).setup();
        Menu.activity = controller.get();
    }

    @After public void restore() throws Exception {
        settle();
        PauseForTests.resume();
        Settings.HIDE_PICKED.resetToDefault();
        Settings.PICKED_FILTERS.resetToDefault();
        SettingsLockForTests.forget();
        Settings.MESSAGE_MENU_HIDE.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        Menu.selected = null;
        Menu.activity = null;
        Menu.album = null;
        Hidden.vanished.clear();
        HookStatus.clear();
        ShadowToast.reset();
        if (controller != null) {
            controller.pause().stop().destroy();
            controller = null;
        }
    }

    private static void settle() throws Exception {
        for (int round = 0; round < 3; round++) {
            Utils.awaitBackgroundTasksForTests();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
    }

    private static Message message(int id, long dialog) {
        Message message = new Message();
        message.id = id;
        message.dialog = dialog;
        return message;
    }

    private static Message sticker(int id, long dialog, long sticker, long pack, String emoji) {
        Message message = message(id, dialog);
        Document document = new Document();
        document.id = sticker;
        TL_documentAttributeSticker attribute = new TL_documentAttributeSticker();
        attribute.alt = emoji;
        if (pack != 0) {
            attribute.stickerset = new InputStickerSet();
            attribute.stickerset.id = pack;
        }
        document.attributes.add(new TL_documentAttributeVideo());
        document.attributes.add(attribute);
        message.owner.media = new Media();
        message.owner.media.document = document;
        return message;
    }

    private static Message gif(int id, long dialog, long file) {
        Message message = message(id, dialog);
        Document document = new Document();
        document.id = file;
        document.attributes.add(new TL_documentAttributeAnimated());
        document.attributes.add(new TL_documentAttributeVideo());
        message.owner.media = new Media();
        message.owner.media.document = document;
        return message;
    }

    private static Message photo(int id, long dialog, long file) {
        Message message = message(id, dialog);
        message.owner.media = new Media();
        message.owner.media.photo = new Photo();
        message.owner.media.photo.id = file;
        return message;
    }

    private static Message forwarded(Message message, String name, long user, long channel) {
        message.owner.fwd_from = new Forward();
        message.owner.fwd_from.from_id = new Peer();
        message.owner.fwd_from.from_id.user_id = user;
        message.owner.fwd_from.from_id.channel_id = channel;
        message.forwardName = name;
        return message;
    }

    /** What the menu ends up holding, Message details last. */
    private static List<Object> offered(Object message, List<Object> items, List<Object> icons) {
        List<Object> options = new ArrayList<>(Collections.singletonList(MessageMenu.DETAILS));
        items.add("Message details");
        icons.add(0);
        MessageMenuTools.offer(new Object(), message, icons, items, options, false);
        return options;
    }

    private static List<Object> offered(Object message) {
        return offered(message, new ArrayList<>(), new ArrayList<>());
    }

    private static int type(Object message) {
        return HiddenMessages.type(message, 13);
    }

    private static void choose(Message message, int option) throws Exception {
        Menu.selected = message;
        MessageMenu.chosen(new Object(), option);
        settle();
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    // ---- The menu -----------------------------------------------------------------------------

    @Test public void theSwitchStartsOffAndNothingIsOfferedOrHidden() {
        Settings.HIDE_PICKED.resetToDefault();
        assertFalse(Settings.HIDE_PICKED.get());
        Settings.PICKED_FILTERS.save("s\t" + STICKER + "\t");
        Message sticker = sticker(7, GROUP, STICKER, PACK, "x");
        assertEquals(Collections.singletonList(MessageMenu.DETAILS), offered(sticker));
        assertEquals("a saved list does nothing with the switch off", 13, type(sticker));
        assertEquals(Settings.HIDE_PICKED, MessageMenuTools.setting(MessageMenuTools.HIDE_MEDIA));
        assertEquals(Settings.HIDE_PICKED, MessageMenuTools.setting(MessageMenuTools.HIDE_PACK));
        assertEquals(Settings.HIDE_PICKED, MessageMenuTools.setting(MessageMenuTools.HIDE_SOURCE));
        for (int option : new int[]{MessageMenuTools.HIDE_MEDIA, MessageMenuTools.HIDE_PACK, MessageMenuTools.HIDE_SOURCE}) {
            assertTrue(MessageMenuTools.owns(option));
        }
    }

    @Test public void aForwardedStickerFromAPackOffersAllThreeBeforeDetails() {
        assertTrue(MessageMenuTools.any());
        List<Object> items = new ArrayList<>(), icons = new ArrayList<>();
        Message sticker = forwarded(sticker(7, GROUP, STICKER, PACK, "x"), "News", 0, 200456);
        assertEquals(Arrays.asList(MessageMenuTools.HIDE_MEDIA, MessageMenuTools.HIDE_PACK, MessageMenuTools.HIDE_SOURCE, MessageMenu.DETAILS),
                offered(sticker, items, icons));
        assertEquals(Arrays.asList("Hide this sticker", "Hide this sticker pack", "Hide forwards from this source", "Message details"), items);
        assertEquals(Arrays.asList(HIDE_ICON, HIDE_ICON, HIDE_ICON, 0), icons);

        items.clear();
        offered(gif(8, CHANNEL, GIF), items, new ArrayList<>());
        assertEquals(Arrays.asList("Hide this GIF", "Message details"), items);
        items.clear();
        offered(photo(9, GROUP, PHOTO), items, new ArrayList<>());
        assertEquals(Arrays.asList("Hide this media", "Message details"), items);
        items.clear();
        offered(sticker(10, GROUP, STICKER, 0, "x"), items, new ArrayList<>());
        assertEquals("a sticker without a pack ID", Arrays.asList("Hide this sticker", "Message details"), items);
        items.clear();
        offered(forwarded(message(11, GROUP), "Ann", PERSON, 0), items, new ArrayList<>());
        assertEquals("a forwarded text", Arrays.asList("Hide forwards from this source", "Message details"), items);
    }

    @Test public void yourOwnMessagesPrivateChatsAndPlainTextOfferNothing() {
        Message own = sticker(7, GROUP, STICKER, PACK, "x");
        own.owner.out = true;
        assertEquals(Collections.singletonList(MessageMenu.DETAILS), offered(own));
        assertEquals("a private chat", Collections.singletonList(MessageMenu.DETAILS), offered(sticker(7, PERSON, STICKER, PACK, "x")));
        assertEquals("a text", Collections.singletonList(MessageMenu.DETAILS), offered(message(7, GROUP)));
        assertEquals("no TL message", Collections.singletonList(MessageMenu.DETAILS), offered(new Object()));
        Message hidden = forwarded(message(7, GROUP), "Someone", 0, 0);
        assertEquals("a forward from someone who hides their account", Collections.singletonList(MessageMenu.DETAILS), offered(hidden));
    }

    @Test public void aBuildWithoutEitherPartOrAPauseOffersNothing() {
        Message sticker = sticker(7, GROUP, STICKER, PACK, "x");
        PatchFamilyForTests.resetCapabilities();
        PatchFamilyForTests.installed(PatchFamily.Capability.HIDE_FOR_ME);
        assertEquals("no View JSON stub", Collections.singletonList(MessageMenu.DETAILS), offered(sticker));
        PatchFamilyForTests.resetCapabilities();
        PatchFamilyForTests.installed(PatchFamily.Capability.VIEW_JSON);
        assertEquals("no Hide for me hook", Collections.singletonList(MessageMenu.DETAILS), offered(sticker));
        PatchFamilyForTests.installed(PatchFamily.Capability.HIDE_FOR_ME, PatchFamily.Capability.VIEW_JSON);
        Settings.PICKED_FILTERS.save("s\t" + STICKER + "\tx");
        PauseForTests.pause(HushTelegramPause.Reason.CRASH_LOOP);
        assertEquals(Collections.singletonList(MessageMenu.DETAILS), offered(sticker));
        assertEquals("paused, it shows", 13, type(sticker));
    }

    // ---- Picking and what it leaves out -------------------------------------------------------

    @Test public void hidingAStickerLeavesItOutOfEveryGroupAndChannel() throws Exception {
        Message picked = sticker(7, GROUP, STICKER, PACK, "x");
        choose(picked, MessageMenuTools.HIDE_MEDIA);
        assertEquals("Hidden on this phone.", ShadowToast.getTextOfLatestToast());
        assertEquals(Collections.singletonList(Collections.singletonList(7)), Hidden.vanished);
        assertEquals("s\t" + STICKER + "\tx", Settings.PICKED_FILTERS.get());
        assertTrue(report(), report().contains("file hidden 1"));

        assertEquals(HiddenMessages.HIDDEN, type(sticker(30, CHANNEL, STICKER, PACK, "x")));
        assertEquals("sent again, forwarded or not", HiddenMessages.HIDDEN, type(forwarded(sticker(31, GROUP, STICKER, 0, ""), "Ann", PERSON, 0)));
        assertEquals("another sticker from the pack", 13, type(sticker(32, GROUP, STICKER + 1, PACK, "y")));
        assertEquals("a private chat", 13, type(sticker(33, PERSON, STICKER, PACK, "x")));
        Message own = sticker(34, GROUP, STICKER, PACK, "x");
        own.owner.out = true;
        assertEquals("your own", 13, type(own));
        assertEquals("a type Telegram already skips", -5, HiddenMessages.type(sticker(35, GROUP, STICKER, PACK, "x"), -5));
        assertTrue(report(), report().contains("picked sticker or source left out 2"));
    }

    @Test public void whileSettingsAreLockedNothingIsAddedAndTheMessageStays() throws Exception {
        assertTrue(SettingsLockForTests.lock());
        choose(sticker(7, GROUP, STICKER, PACK, "x"), MessageMenuTools.HIDE_MEDIA);
        assertEquals("", Settings.PICKED_FILTERS.savedValue());
        assertTrue(Hidden.vanished.isEmpty());
        String said = ShadowToast.getTextOfLatestToast();
        assertTrue(said, said.startsWith("Settings are locked."));
    }

    @Test public void hidingAPackGifPhotoOrSourceLeavesOutWhatMatches() throws Exception {
        choose(sticker(7, GROUP, STICKER, PACK, "x"), MessageMenuTools.HIDE_PACK);
        assertEquals(HiddenMessages.HIDDEN, type(sticker(20, CHANNEL, STICKER + 1, PACK, "y")));
        assertEquals(13, type(sticker(21, CHANNEL, STICKER + 1, PACK + 1, "y")));

        choose(gif(8, GROUP, GIF), MessageMenuTools.HIDE_MEDIA);
        assertEquals(HiddenMessages.HIDDEN, type(gif(22, CHANNEL, GIF)));

        Message picture = photo(9, GROUP, PHOTO);
        picture.fileName = "beach.jpg";
        choose(picture, MessageMenuTools.HIDE_MEDIA);
        assertEquals(HiddenMessages.HIDDEN, type(photo(23, GROUP, PHOTO)));

        choose(forwarded(message(10, GROUP), "News", 0, 200456), MessageMenuTools.HIDE_SOURCE);
        assertEquals(HiddenMessages.HIDDEN, type(forwarded(message(24, CHANNEL), "News", 0, 200456)));
        assertEquals("forwards from someone else", 13, type(forwarded(message(25, CHANNEL), "Ann", PERSON, 0)));
        assertEquals("the source's own posts", 13, type(message(26, -200456L)));

        assertEquals(Arrays.asList("Forwards from News", "Media beach.jpg", "GIF " + GIF, "Sticker pack x"), labels());
        assertEquals("4 entries", PickedFilters.summary());
        assertTrue(report(), report().contains("sticker pack hidden 1"));
        assertTrue(report(), report().contains("forward source hidden 1"));
    }

    @Test public void anAlbumLosesOnlyThePartsThatMatchAndALiveLocationStays() throws Exception {
        Message first = photo(7, GROUP, PHOTO), second = photo(8, GROUP, PHOTO + 1), third = photo(9, GROUP, PHOTO);
        third.live = true;
        Menu.album = new ArrayList<>(Arrays.asList(first, second, third));
        choose(first, MessageMenuTools.HIDE_MEDIA);
        assertEquals(Collections.singletonList(Collections.singletonList(7)), Hidden.vanished);
    }

    @Test public void whatCantBeReadOrSavedSaysSoAndHidesNothing() throws Exception {
        choose(message(7, GROUP), MessageMenuTools.HIDE_MEDIA);
        assertEquals("Couldn't complete that action. Try again.", ShadowToast.getTextOfLatestToast());
        assertEquals("", Settings.PICKED_FILTERS.get());
        assertTrue(Hidden.vanished.isEmpty());

        // A TL message whose media isn't what the filter knows answers nothing rather than throwing.
        Message odd = message(8, GROUP);
        odd.owner = null;
        assertEquals(13, type(odd));
    }

    // ---- The list -----------------------------------------------------------------------------

    private static List<String> labels() {
        List<String> labels = new ArrayList<>();
        for (PickedFilters.Entry entry : PickedFilters.entries()) labels.add(PickedFilters.describe(entry));
        return labels;
    }

    @Test public void theListKeepsTheNewestAndATapShowsOneAgain() throws Exception {
        assertEquals("Nothing hidden yet", PickedFilters.summary());
        for (int i = 1; i <= PickedFilters.LIMIT + 1; i++) {
            assertTrue(PickedFilters.add(new PickedFilters.Entry('s', i, "")));
        }
        List<PickedFilters.Entry> entries = PickedFilters.entries();
        assertEquals(PickedFilters.LIMIT, entries.size());
        assertEquals("the newest first", PickedFilters.LIMIT + 1, entries.get(0).id);
        assertEquals("the oldest went", 2, entries.get(entries.size() - 1).id);
        assertEquals(PickedFilters.LIMIT + " entries", PickedFilters.summary());

        // Picking one again moves it to the top rather than adding it twice.
        assertTrue(PickedFilters.add(new PickedFilters.Entry('s', 5, "x")));
        assertEquals(5, PickedFilters.entries().get(0).id);
        assertEquals(PickedFilters.LIMIT, PickedFilters.entries().size());

        Message five = sticker(40, GROUP, 5, 0, "");
        assertEquals(HiddenMessages.HIDDEN, type(five));
        assertEquals("Shown again", PickedFilters.remove(PickedFilters.entries().get(0)));
        assertEquals(13, type(five));
        assertEquals((PickedFilters.LIMIT - 1) + " entries", PickedFilters.summary());
    }

    @Test public void aFileAPackAndASourceWithTheSameIdAreThreeEntries() {
        PickedFilters.add(new PickedFilters.Entry('s', 9, ""));
        PickedFilters.add(new PickedFilters.Entry('p', 9, ""));
        PickedFilters.add(new PickedFilters.Entry('f', 9, ""));
        PickedFilters.add(new PickedFilters.Entry('g', 9, ""));
        assertEquals("a GIF and a sticker with one file ID are one file", 3, PickedFilters.entries().size());
        assertEquals(Arrays.asList("GIF 9", "Forwards from 9", "Sticker pack 9"), labels());
    }

    @Test public void labelsLoseLineBreaksAndTabsAndStayShort() {
        assertEquals("a b", PickedFilters.label(" a\tb\n"));
        assertEquals("", PickedFilters.label(null));
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 100; i++) longName.append('n');
        assertEquals(PickedFilters.LABEL_CHARS, PickedFilters.label(longName.toString()).length());
        PickedFilters.add(new PickedFilters.Entry('f', -55, PickedFilters.label("Line\none")));
        assertTrue(PickedFilters.allowed(Settings.PICKED_FILTERS.get()));
        assertEquals(Collections.singletonList("Forwards from Line one"), labels());
    }

    @Test public void aSettingsFileHoldsOnlyAListThisWouldWrite() {
        assertTrue(PickedFilters.allowed(""));
        assertTrue(PickedFilters.allowed("s\t1\tx\np\t1\t\nf\t-2\tNews"));
        StringBuilder tooMany = new StringBuilder("s\t1\t");
        for (int i = 2; i <= PickedFilters.LIMIT + 1; i++) tooMany.append("\ns\t").append(i).append('\t');
        for (String bad : new String[]{null, "s\t1\tx\ns\t1\ty", "s\t1\tx\ng\t1\t", "x\t1\t", "s\t0\t", "s\t+1\t", "s\t1", "s\t1\tx\ty",
                "s\t1\tx\n", "\ns\t1\t", "s\t99999999999999999999\t", "s\t1\t a", "s\t-\t", "ss\t1\t", tooMany.toString()}) {
            assertFalse(String.valueOf(bad), PickedFilters.allowed(bad));
        }
        assertEquals(2, PickedFilters.count("s\t1\tx\nf\t-2\tNews"));
        assertEquals(0, PickedFilters.count(null));
    }

    // ---- Toasts -------------------------------------------------------------------------------

    @Test public void everyToastFitsTwoShortLinesInEveryLanguage() {
        for (String toast : new String[]{"Hidden on this phone.", "Shown again", "Nothing hidden yet",
                "Couldn't save that. Try again.", "Couldn't complete that action. Try again."}) {
            assertFitsATwoLineToast("en", toast);
            for (String language : new String[]{"bg", "de", "es", "in", "it", "pt-rbr", "ru", "tr", "zh-hans"}) {
                String row = L10nTablesForTests.of(language).get(toast);
                assertNotNull(language + ": " + toast, row);
                assertFitsATwoLineToast(language, row);
            }
        }
    }

    /**
     * A toast line holds about 34 characters on a small phone; 28 leaves room for wider letters.
     * Chinese breaks between letters, each about as wide as two Latin ones.
     */
    private static void assertFitsATwoLineToast(String language, String text) {
        if (language.equals("zh-hans")) {
            int width = 0;
            for (int i = 0; i < text.length(); i++) width += text.charAt(i) >= 0x2E80 ? 2 : 1;
            assertTrue(language + ": " + text, width <= 56);
            return;
        }
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > 28) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0) lines.add(line.toString());
        assertTrue(language + ": " + text, lines.size() <= 2);
        for (String each : lines) assertTrue(language + ": " + each, each.length() <= 28);
    }

    /** The list can be gone through while paused, and taking one off it keeps the rest. */
    @Test public void theListIsReadAndEditedWhilePaused() {
        String kept = "g\t" + GIF + "\tDancing";
        Settings.PICKED_FILTERS.save("s\t" + STICKER + "\tCat\n" + kept);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals(2, PickedFilters.list().entries.size());
        PickedFilters.remove(PickedFilters.list().entries.get(0));
        assertEquals(kept, Settings.PICKED_FILTERS.savedValue());
    }
}
