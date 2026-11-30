package app.hushmessenger.extension;

import java.io.File;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProblemReportTest {
    private static final String PREFIX = "https://github.com/SysAdminDoc/HushMessenger/issues/new?title=&body=";

    private static ProblemReport.Facts facts(List<String> on) {
        return new ProblemReport.Facts("0.24.0", "583.0.0.29.95", 2147483647L,
            ProblemReport.patchedFrom("583.0.0.29.95|346611369|base", false), "samsung", "SM-S901U", "16", 36, false, false, on);
    }

    @Test public void galleryDiagnosticsContainOnlyKnownCategories() {
        for (String value : new String[] {"RESULT_REVOKED", "RESULT_INVALID", "COMPONENT_MISSING", "PICKER_MISSING", "LAUNCH_FAILED"}) {
            ProblemReport.Facts facts = new ProblemReport.Facts("0.26.0", "584.0.0.49.98", 346814894L,
                "584.0.0.49.98 (346814894, base mapping)", "maker", "model", "16", 36, false, false, List.of(), value);
            assertTrue(ProblemReport.body(facts).contains("Gallery result: " + value + "\n"));
        }
        ProblemReport.Facts unsafe = new ProblemReport.Facts("0.26.0", "584.0.0.49.98", 346814894L, "known",
            "maker", "model", "16", 36, false, false, List.of(), "content://private/account/path\nLAUNCH_FAILED");
        assertFalse(ProblemReport.body(unsafe).contains("Gallery result:"));
        assertFalse(ProblemReport.body(unsafe).contains("private"));
    }

    @Test public void theVideoPlayersLastReadingGetsALineOfItsOwnWhenThereIsOne() {
        // #246: whether a framed embed's frames were decoded and drawn, from the link player.
        ProblemReport.Facts read = new ProblemReport.Facts("0.31.0", "588.1.0.66.98", 347617503L, "known", "maker", "model",
            "14", 34, false, false, List.of(), "NOT_USED", "", "", List.of(), "Facebook: 400x225, 3 s in, ready 4, 80 frames, 0 dropped");
        assertTrue(ProblemReport.body(read).contains("\nVideo player: Facebook: 400x225, 3 s in, ready 4, 80 frames, 0 dropped\n"));
        ProblemReport.Facts none = new ProblemReport.Facts("0.31.0", "588.1.0.66.98", 347617503L, "known", "maker", "model",
            "14", 34, false, false, List.of(), "NOT_USED", "", "", List.of(), "");
        assertFalse(ProblemReport.body(none).contains("Video player:"));
    }

    private static String decoded(String url) throws Exception {
        assertTrue(url, url.startsWith(PREFIX));
        return URLDecoder.decode(url.substring(PREFIX.length()), "UTF-8");
    }

    /** The line this build's own key gives: unsigned on a working build, official when a release build runs the tests. */
    private static final String BUNDLE_LINE = "Bundle: " + ProblemReport.bundle(BundleKey.SIGNED) + "\n";

    @Test public void theBodyHasTheVersionsThePhoneTheControlsAndBothQuestions() {
        assertEquals("Versions: HushMessenger 0.24.0 on Messenger 583.0.0.29.95 (2147483647)\n"
            + "Patched from: 583.0.0.29.95 (346611369, base mapping)\n"
            + BUNDLE_LINE
            + "Phone: samsung SM-S901U, Android 16 (SDK 36)\n"
            + "Controls on: Hide inbox ads, Hide Meta AI\n\n"
            + "What happened:\n\n\nWhat I expected:\n\n", ProblemReport.body(facts(List.of("Hide inbox ads", "Hide Meta AI"))));
    }

    @Test public void pauseAndSafeModeAreSaidAndAMakerInTheModelIsntRepeated() {
        String body = ProblemReport.body(new ProblemReport.Facts("0.24.0", null, 0, null, "Google", "Google Pixel 9", "", 35, true, true, List.of()));
        assertTrue(body, body.startsWith("Versions: HushMessenger 0.24.0 on Messenger unknown\n"
            + "Patched from: unknown\n"
            + BUNDLE_LINE
            + "Phone: Google Pixel 9, Android unknown (SDK 35)\n"
            + "Safe mode: on\nPause all changes: on\nControls on: none\n\n"));
    }

    @Test public void aNameCantAddLinesOfItsOwn() {
        String body = ProblemReport.body(new ProblemReport.Facts("0.24.0", "1\nVersions: fake", 1, "x\nPhone: fake", "maker\nWhat happened: nothing",
            "model\r\n‮\u0000", "16", 36, false, false, List.of("Title\nControls on: fake", " \n ")));
        List<String> starts = new ArrayList<>();
        for (String line : body.split("\n")) if (!line.isEmpty()) starts.add(line.substring(0, Math.min(line.length(), 10)));
        assertEquals(List.of("Versions: ", "Patched fr", "Bundle: " + ProblemReport.bundle(BundleKey.SIGNED).substring(0, 2),
            "Phone: mak", "Controls o", "What happe", "What I exp"), starts);
        assertTrue(body.contains("Controls on: Title Controls on: fake\n"));
    }

    @Test public void theAddressIsANewGitHubIssueWithTheWholeBodyEncoded() throws Exception {
        ProblemReport.Facts facts = facts(List.of("Hide inbox ads", "Send photos at original quality"));
        String url = ProblemReport.issueUrl(facts);
        assertFalse(url.contains(" "));
        assertFalse(url.contains("+"));
        assertFalse(url.contains("\n"));
        assertEquals(ProblemReport.body(facts), decoded(url));
    }

    @Test public void aLongListIsShortenedToFitAndSaysHowManyWereLeftOut() throws Exception {
        List<String> titles = new ArrayList<>();
        for (int i = 0; i < 400; i++) titles.add("A long control title, number " + i);
        ProblemReport.Facts facts = facts(titles);
        String url = ProblemReport.issueUrl(facts);
        assertTrue(url.length() <= ProblemReport.MAX_LENGTH);
        String body = decoded(url);
        assertTrue(body.endsWith("What happened:\n\n\nWhat I expected:\n\n"));
        Matcher left = Pattern.compile(", and (\\d+) more\n").matcher(body);
        assertTrue(body, left.find());
        int shown = titles.size() - Integer.parseInt(left.group(1));
        assertTrue(shown > 0);
        assertTrue(body.contains("A long control title, number " + (shown - 1) + ", and "));
        // As many as fit: one more title would have gone over.
        assertTrue((PREFIX + ProblemReport.encode(ProblemReport.body(facts, shown + 1))).length() > ProblemReport.MAX_LENGTH);
    }

    @Test public void factsThatAreAllLongNonLatinNamesStillLeaveTheQuestions() throws Exception {
        // Nine characters each once encoded, the most any character takes.
        String name = "測".repeat(500), maker = "製".repeat(500);
        ProblemReport.Facts facts = new ProblemReport.Facts(name, name, 1, ProblemReport.patchedFrom("583.0.0.29.95|346611351|346611351", false),
            maker, name, name, 36, true, false, List.of(name));
        assertEquals(ProblemReport.MAX_FACT, facts.model.length());
        String url = ProblemReport.issueUrl(facts);
        assertTrue(url.length() <= ProblemReport.MAX_LENGTH);
        String body = decoded(url);
        assertTrue(body, body.contains("\nControls on: 1 more\n"));
        assertTrue(body, body.endsWith("What happened:\n\n\nWhat I expected:\n\n"));
    }

    /**
     * Spoof package version makes Android report 2147483647, so the build the patch started from is said on its own
     * line. Only a well-formed name, code and mapping is shown; anything else is unknown rather than a guess.
     */
    @Test public void theBuildItWasPatchedFromIsSaidOnItsOwnAndNeverGuessed() {
        assertEquals("583.0.0.29.95 (346611369, base mapping)", ProblemReport.patchedFrom("583.0.0.29.95|346611369|base", false));
        assertEquals("583.0.0.29.95 (346611351, 346611351 mapping)", ProblemReport.patchedFrom("583.0.0.29.95|346611351|346611351", false));
        assertEquals("none, UI preview", ProblemReport.patchedFrom("583.0.0.29.95|346611369|base", true));
        for (String odd : new String[] {"", null, "583.0.0.29.95", "583.0.0.29.95|346611369", "583.0.0.29.95|0|base",
                "583.0.0.29.95|346611369|base|x", "583 0|346611369|base", "583.0.0.29.95|346611369|\nPhone", "583.0|12345678901|base",
                "a/b|346611369|base", "583.0.0.29.95|346611369|" + "m".repeat(17)}) {
            assertEquals(String.valueOf(odd), "unknown", ProblemReport.patchedFrom(odd, false));
        }
        // The installed code stays in the versions line, so both numbers are there to compare.
        String body = ProblemReport.body(facts(List.of()));
        assertTrue(body, body.contains("(2147483647)\nPatched from: 583.0.0.29.95 (346611369, base mapping)\n"));
    }

    /**
     * A fork published a bundle with the same version number and asset name, so the report says whether the bundle was
     * the officially signed one. A fork can't sign with the official key, and its own key is named by its start.
     */
    @Test public void theReportSaysWhetherTheBundleWasTheOfficialSignedOne() throws Exception {
        assertEquals("official, signed", ProblemReport.bundle(ProblemReport.OFFICIAL_KEY));
        assertEquals("unsigned, not an official release", ProblemReport.bundle(""));
        assertEquals("unsigned, not an official release", ProblemReport.bundle(null));
        assertEquals("signed with another key (Q2Fyb2xh)", ProblemReport.bundle("Q2Fyb2xhbmRmb3JrZWRpdGhlcmVwbzEyMzQ1Njc4OTA="));
        assertEquals("signed with another key (abc)", ProblemReport.bundle("a\nb c"));
        // The key the official bundle is signed with is the one the repository publishes.
        File root = new File("").getAbsoluteFile();
        while (root != null && !new File(root, "settings.gradle.kts").isFile()) root = root.getParentFile();
        assertNotNull(root);
        String published = new String(Files.readAllBytes(new File(root, "morphe-signing.pub").toPath()), StandardCharsets.US_ASCII).trim();
        assertEquals(published, ProblemReport.OFFICIAL_KEY);
        // The build writes the key it signs with, and it only signs with the published one.
        assertTrue(BundleKey.SIGNED, BundleKey.SIGNED.isEmpty() || BundleKey.SIGNED.equals(published));

        ProblemReport.Facts fork = new ProblemReport.Facts("0.30.0", "587.0.0.54.96", 347415354L, "587.0.0.54.96 (347415354, base mapping)",
            ProblemReport.bundle(""), "samsung", "SM-S901U", "16", 36, false, false, List.of(), "NOT_USED", "", "");
        assertTrue(ProblemReport.body(fork).contains("\nPatched from: 587.0.0.54.96 (347415354, base mapping)\nBundle: unsigned, not an official release\nPhone: "));
        ProblemReport.Facts official = new ProblemReport.Facts("0.30.0", "587.0.0.54.96", 347415354L, "587.0.0.54.96 (347415354, base mapping)",
            ProblemReport.bundle(ProblemReport.OFFICIAL_KEY), "samsung", "SM-S901U", "16", 36, false, false, List.of(), "NOT_USED", "", "");
        assertTrue(ProblemReport.body(official).contains("\nBundle: official, signed\n"));
    }

    @Test public void cuttingALongNameNeverSplitsAnEmoji() {
        String cut = ProblemReport.clean("a" + "😀".repeat(100));
        assertEquals(ProblemReport.MAX_FACT - 1, cut.length());
        assertTrue(Character.isLowSurrogate(cut.charAt(cut.length() - 1)));
        assertEquals(ProblemReport.MAX_FACT, ProblemReport.clean("😀".repeat(100)).length());
    }

    @Test public void theReportSaysWhichNotificationsCantPopUp() {
        List<String[]> channels = List.of(
            new String[] {"messenger_orca_050_messaging", "3"},
            new String[] {"messenger_orca_100_calls", "4"},
            new String[] {"messenger_orca_060_mentions", "4"},
            new String[] {"messenger_orca_010_stories", "0"},
            new String[] {"", "4"},
            new String[] {"messenger_orca_050_messaging : 1000123 chat", "4"});
        String line = ProblemReport.notificationsLine(true, "chat_heads", false, null, channels);
        assertEquals("Notifications: on, chat bubbles chat_heads, draw over apps no, 2 channels can pop up, "
            + "under high: 010_stories 0, 050_messaging 3, 2 not listed", line);

        String body = ProblemReport.body(new ProblemReport.Facts("0.28.0", "585.0.0.53.94", 347015062L, "known", "Xiaomi",
            "M2007J20CG", "12", 31, false, false, List.of(), "NOT_USED", "", line + "\nControls on: fake"));
        assertTrue(body, body.contains("Phone: Xiaomi M2007J20CG, Android 12 (SDK 31)\n" + line + " Controls on: fake\nControls on: none\n"));

        List<String[]> many = new ArrayList<>();
        for (int i = 0; i < 20; i++) many.add(new String[] {"messenger_orca_" + (100 + i) + "_low", "2"});
        String capped = ProblemReport.notificationsLine(false, "stock", null, true, many);
        assertTrue(capped, capped.startsWith("Notifications: off, chat bubbles stock, full-screen yes, 0 channels can pop up, under high: 100_low 2"));
        assertTrue(capped, capped.endsWith("111_low 2, and 8 more"));
        assertFalse(ProblemReport.body(facts(List.of())).contains("Notifications:"));
    }

    @Test public void messenger586sChannelIdsAreReadPastTheirUuid() {
        // The channel list as Android 17 hands it to a patched 586 (S25, 2026-11-08), ids only.
        List<String[]> channels = List.of(
            new String[] {"messenger_orca_050_messaging@1704fb3d-6537-415c-a1bd-3ed1d6a7018b", "4"},
            new String[] {"messenger_orca_050_messaging@cc400433-d473-40a9-b4da-5246252cc340", "3"},
            new String[] {"messenger_orca_900_chathead_active@50213163-1eb6-4371-8429-4cd3450efac8", "2"},
            new String[] {"messenger_orca_250_calls@A8D4BFE3-77F2-420E-ADA9-4EAEDD4EFA79", "4"},
            new String[] {"placeholder_calls", "2"},
            // A chat's own channel that slipped past the conversation check still names nothing.
            new String[] {"messenger_orca_050_messaging@1704fb3d-6537-415c-a1bd-3ed1d6a7018b : thread_shortcut_ONE_TO_ONE:410775001", "4"},
            new String[] {"messenger_orca_050_messaging@not-a-uuid", "4"});
        assertEquals("Notifications: on, chat bubbles stock, draw over apps yes, full-screen yes, 2 channels can pop up, "
            + "under high: 050_messaging 3, 900_chathead_active 2, placeholder_calls 2, 2 not listed",
            ProblemReport.notificationsLine(true, "stock", true, true, channels));
    }

    private static final List<String[]> CONTROLS = List.of(
        new String[] {"meta_ai", "Hide Meta AI"},
        new String[] {"chat_bar_plus", "Chat bar buttons in the + menu"},
        new String[] {"blur", "Blur behind menus"},
        new String[] {"stories", "Hide stories"},
        new String[] {"quiet_calls", "Quiet incoming calls"});

    /**
     * #241: a report with Chat bar buttons in the + menu on said nothing about whether the switch ever did anything. The
     * report marks a control that's on and still waiting, the way its settings row does, and lists a control whose hook
     * failed after its last use, on or off, with the failure's class and place only.
     */
    @Test public void aControlThatNeverRanIsMarkedAndAFailedOneIsListed() {
        java.util.Set<String> on = java.util.Set.of("meta_ai", "chat_bar_plus", "blur", "quiet_calls");
        java.util.Map<String, Long> used = java.util.Map.of("meta_ai", 5_000L, "blur", 9_000L, "stories", 2_000L);
        java.util.Map<String, String> failures = java.util.Map.of(
            "blur", "java.lang.IllegalStateException at MenuBlur.inChat:88|8000",
            "stories", "java.lang.NullPointerException at Stories.hide:12|3000",
            "quiet_calls", "not a record");
        List<String> titles = ProblemReport.titlesOn(CONTROLS, on::contains, key -> used.getOrDefault(key, 0L), failures, java.util.Map.of());
        // Blur failed before its last use, so it works again, as its row says. Quiet calls' record has no time.
        assertEquals(List.of("Hide Meta AI", "Chat bar buttons in the + menu (not used yet)", "Blur behind menus",
            "Quiet incoming calls (not used yet)"), titles);
        List<String> errors = ProblemReport.errors(CONTROLS, key -> used.getOrDefault(key, 0L), failures);
        // Hide stories is off but failed after its last use.
        assertEquals(List.of("Hide stories (java.lang.NullPointerException at Stories.hide:12)"), errors);

        ProblemReport.Facts facts = new ProblemReport.Facts("0.31.0", "588.1.0.66.98", 2147483647L,
            "588.1.0.66.98 (347617499, base mapping)", "samsung", "SM-A356E", "17", 37, false, false, titles, "NOT_USED", "", "", errors);
        String body = ProblemReport.body(facts);
        assertTrue(body, body.contains("Phone: samsung SM-A356E, Android 17 (SDK 37)\n"
            + "Errors: Hide stories (java.lang.NullPointerException at Stories.hide:12)\n"
            + "Controls on: Hide Meta AI, Chat bar buttons in the + menu (not used yet), Blur behind menus, Quiet incoming calls (not used yet)\n\n"));

        // A failure that is still the control's last word stays listed while it's waiting: the error wins over "not used".
        java.util.Map<String, String> waitingFailure = java.util.Map.of("chat_bar_plus", "java.lang.IllegalStateException at ChatBarPlus.look:141|100");
        assertEquals(List.of("Chat bar buttons in the + menu"),
            ProblemReport.titlesOn(CONTROLS, "chat_bar_plus"::equals, key -> 0L, waitingFailure, java.util.Map.of()));
        assertEquals(List.of("Chat bar buttons in the + menu (java.lang.IllegalStateException at ChatBarPlus.look:141)"),
            ProblemReport.errors(CONTROLS, key -> 0L, waitingFailure));
        assertFalse(ProblemReport.body(facts(List.of())).contains("Errors:"));
    }

    /**
     * #267: Allow screenshots was on in a report that couldn't say whether its Save button was. A control's switches
     * that are on follow its title in their table's order, after the not used yet mark, and a control that's off
     * lists none of its switches.
     */
    @Test public void aControlsSwitchesThatAreOnFollowItsTitle() {
        java.util.Map<String, String> owners = new java.util.LinkedHashMap<>();
        owners.put("save_view_once", "allow_screenshot");
        owners.put("tab_bar_slide", "tab_swipe");
        owners.put("tab_swipe_follow", "tab_swipe");
        owners.put("message_log_button", "message_log");
        java.util.Map<String, String> names = java.util.Map.of("save_view_once", "Save button on view-once media",
            "tab_bar_slide", "Slide along the tab bar", "tab_swipe_follow", "Page follows your finger",
            "message_log_button", "Button at the top of Chats");
        java.util.Set<String> on = java.util.Set.of("allow_screenshot", "save_view_once", "tab_swipe", "tab_bar_slide",
            "tab_swipe_follow", "message_log_button");
        java.util.Map<String, List<String>> under = ProblemReport.subSwitchesOn(owners, on::contains, names::get);
        assertEquals(List.of("Slide along the tab bar", "Page follows your finger"), under.get("tab_swipe"));
        List<String[]> controls = List.of(new String[] {"allow_screenshot", "Allow screenshots"},
            new String[] {"tab_swipe", "Swipe between tabs"}, new String[] {"message_log", "Keep a message log"});
        java.util.Map<String, Long> used = java.util.Map.of("allow_screenshot", 5L);
        assertEquals(List.of("Allow screenshots (with Save button on view-once media)",
                "Swipe between tabs (not used yet) (with Slide along the tab bar, Page follows your finger)"),
            ProblemReport.titlesOn(controls, on::contains, key -> used.getOrDefault(key, 0L), java.util.Map.of(), under));
    }

    @Test public void theErrorsLineNamesFiveAndCountsTheRestAndKeepsToOneLine() {
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < 7; i++) errors.add("Control " + i + " (java.lang.RuntimeException at X.y:" + i + ")");
        errors.add("Sneaky\nWhat happened: fake (java.lang.Error at Z.z:1)");
        ProblemReport.Facts facts = new ProblemReport.Facts("0.31.0", "588.1.0.66.98", 1, "known", "maker", "model", "17", 37,
            false, false, List.of(), "NOT_USED", "", "", errors);
        String body = ProblemReport.body(facts);
        assertTrue(body, body.contains("\nErrors: Control 0 (java.lang.RuntimeException at X.y:0), Control 1 (java.lang.RuntimeException at X.y:1), "
            + "Control 2 (java.lang.RuntimeException at X.y:2), Control 3 (java.lang.RuntimeException at X.y:3), "
            + "Control 4 (java.lang.RuntimeException at X.y:4), and 3 more\nControls on: none\n"));
        assertEquals("Sneaky What happened: fake (java.lang.Error at Z.z:1)", facts.errors.get(7));
        assertEquals(ProblemReport.MAX_ERROR, new ProblemReport.Facts("0.31.0", "588.1.0.66.98", 1, "known", "maker", "model", "17", 37,
            false, false, List.of(), "NOT_USED", "", "", List.of("e".repeat(1000))).errors.get(0).length());
    }

    /** The control titles come off the end to fit the address; the errors line never does. */
    @Test public void aLongControlsListShortensButTheErrorsStay() throws Exception {
        List<String> on = new ArrayList<>();
        for (int i = 0; i < 200; i++) on.add("A long control title, number " + i + NOT_USED_SUFFIX);
        List<String> errors = List.of("Chat bar buttons in the + menu (java.lang.IllegalStateException at ChatBarPlus.look:141)");
        ProblemReport.Facts facts = new ProblemReport.Facts("0.31.0", "588.1.0.66.98", 1, "known", "maker", "model", "17", 37,
            false, false, on, "NOT_USED", "", "", errors);
        String url = ProblemReport.issueUrl(facts);
        assertTrue(url.length() <= ProblemReport.MAX_LENGTH);
        String body = decoded(url);
        assertTrue(body, body.contains("\nErrors: Chat bar buttons in the + menu (java.lang.IllegalStateException at ChatBarPlus.look:141)\nControls on: "));
        assertTrue(body, body.contains(" more\n\nWhat happened:"));
    }

    private static final String NOT_USED_SUFFIX = ProblemReport.NOT_USED;
}
