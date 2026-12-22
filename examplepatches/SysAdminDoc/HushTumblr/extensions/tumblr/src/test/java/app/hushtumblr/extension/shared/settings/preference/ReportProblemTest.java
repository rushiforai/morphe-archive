/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at 44fb933 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushtumblr.extension.shared.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The Report a problem link, built from a fixed install rather than the phone running the test. */
public class ReportProblemTest {
    private static final ReportProblem.Form FORM = new ReportProblem.Form("SysAdminDoc/HushTumblr", "bug_report.yml",
            "versions", "device", "bug_description", "additional_context");

    private static ReportProblem.Facts facts(List<String> switchesOn) {
        return new ReportProblem.Facts("HushTumblr", "0.0.5", "Tumblr", "46.5.0.109", 1460500109L,
                "samsung", "SM-S901U", "16", 36, switchesOn);
    }

    @Test
    public void theBodySaysTheVersionsThePhoneAndTheSwitchesThenAsks() {
        ReportProblem.Facts facts = facts(Arrays.asList("Hide ads", "Hide advertising ID"));
        assertEquals("Versions: HushTumblr 0.0.5 on Tumblr 46.5.0.109 (1460500109)\n"
                + "Phone: samsung SM-S901U, Android 16 (SDK 36)\n"
                + "Switches on: Hide ads, Hide advertising ID\n"
                + "\n"
                + "What happened:\n\n\n"
                + "What I expected:\n\n", ReportProblem.body(facts));
        // A model that already names its maker isn't given the maker twice.
        assertEquals("Google Pixel 8, Android 15 (SDK 35)", ReportProblem.deviceLine(new ReportProblem.Facts(
                "HushTumblr", "0.0.5", "Tumblr", "46.5.0.109", 1, "Google", "Google Pixel 8", "15", 35, null)));
        // Nothing known reads as unknown rather than as a blank, and no switch on says so.
        ReportProblem.Facts bare = new ReportProblem.Facts("HushTumblr", null, "Tumblr", "", 0, null, null, null, 29, null);
        assertEquals("HushTumblr unknown on Tumblr unknown", ReportProblem.versionsLine(bare));
        assertEquals("unknown phone, Android unknown (SDK 29)", ReportProblem.deviceLine(bare));
        assertTrue(ReportProblem.body(bare).contains("Switches on: none\n"));
    }

    @Test
    public void theLinkFillsTheFormsFieldsByTheirIds() throws Exception {
        String url = ReportProblem.issueUrl(FORM, facts(Arrays.asList("Hide ads", "Hide advertising ID")));
        assertTrue(url, url.startsWith("https://github.com/SysAdminDoc/HushTumblr/issues/new?template=bug_report.yml&"));
        assertFalse("a space went out as a plus, which GitHub keeps", url.contains("+"));
        Map<String, String> fields = query(url);
        assertEquals(Arrays.asList("template", "versions", "device", "bug_description", "additional_context"),
                new ArrayList<>(fields.keySet()));
        assertEquals("HushTumblr 0.0.5 on Tumblr 46.5.0.109 (1460500109)", fields.get("versions"));
        assertEquals("samsung SM-S901U, Android 16 (SDK 36)", fields.get("device"));
        assertEquals("What happened:\n\n\nWhat I expected:\n\n", fields.get("bug_description"));
        assertEquals("Switches on: Hide ads, Hide advertising ID", fields.get("additional_context"));

        // A repository without a form gets the whole text as the body.
        ReportProblem.Form plain = new ReportProblem.Form("owner/app", null, null, null, null, null);
        Map<String, String> body = query(ReportProblem.issueUrl(plain, facts(Arrays.asList("Hide ads"))));
        assertEquals(Arrays.asList("body"), new ArrayList<>(body.keySet()));
        assertEquals(ReportProblem.body(facts(Arrays.asList("Hide ads"))), body.get("body"));
    }

    @Test
    public void aTitleOrModelCannotAddLinesOrBreakTheQuery() throws Exception {
        ReportProblem.Facts facts = new ReportProblem.Facts("HushTumblr", "0.0.5", "Tumblr", "46.5.0.109", 1,
                "Acme", "Phone&x=1\nSecond line", "16", 36, Arrays.asList("Hide\nads", "A+B #1", "  "));
        Map<String, String> fields = query(ReportProblem.issueUrl(FORM, facts));
        assertEquals("Acme Phone&x=1 Second line, Android 16 (SDK 36)", fields.get("device"));
        assertEquals("Switches on: Hide ads, A+B #1", fields.get("additional_context"));
        assertFalse(fields.containsKey("x"));
        assertEquals("a%20b%2Bc%26d%3D%23", ReportProblem.encode("a b+c&d=#"));
    }

    @Test
    public void aLongListOfSwitchesIsCutSoTheLinkFitsAndTheQuestionsSurvive() throws Exception {
        List<String> many = new ArrayList<>();
        for (int i = 0; i < 600; i++) many.add("A switch with a fairly long title number " + i);
        String url = ReportProblem.issueUrl(FORM, facts(many));
        assertTrue("the link is " + url.length() + " characters", url.length() <= ReportProblem.MAX_LENGTH);
        Map<String, String> fields = query(url);
        assertEquals("What happened:\n\n\nWhat I expected:\n\n", fields.get("bug_description"));
        String switches = fields.get("additional_context");
        assertTrue(switches, switches.startsWith("Switches on: A switch with a fairly long title number 0, "));
        assertTrue(switches, switches.matches(".*, and \\d+ more"));
        int kept = switches.split(", ").length - 1;
        int left = Integer.parseInt(switches.replaceAll(".*, and (\\d+) more", "$1"));
        assertEquals(many.size(), kept + left);
        // The list is cut no further than it has to be.
        assertTrue("only " + kept + " titles fit", kept > 50);

        // A phone whose names alone run past the limit still gets a link that fits.
        StringBuilder huge = new StringBuilder();
        for (int i = 0; i < 7000; i++) huge.append('m');
        ReportProblem.Facts odd = new ReportProblem.Facts("HushTumblr", "0.0.5", "Tumblr", "46.5.0.109", 1,
                "Acme", huge.toString(), "16", 36, many);
        String cut = ReportProblem.issueUrl(FORM, odd);
        assertTrue(cut.length() <= ReportProblem.MAX_LENGTH);
        assertTrue(query(cut).get("bug_description").startsWith("What happened:"));
    }

    /**
     * The list is cut to the same length as trying every length from the whole list down would
     * cut it, with and without a form, for short and long titles, emoji among them, and for a
     * whole list a short last title leaves shorter than the one that names how many are left.
     */
    @Test
    public void theListIsCutWhereTryingEveryLengthFromTheTopWouldCutIt() {
        ReportProblem.Form plain = new ReportProblem.Form("owner/app", null, null, null, null, null);
        java.util.Random random = new java.util.Random(47);
        String emoji = new String(Character.toChars(0x1F600));
        for (int round = 0; round < 40; round++) {
            List<String> titles = new ArrayList<>();
            int count = random.nextInt(300);
            for (int i = 0; i < count; i++) {
                StringBuilder title = new StringBuilder("Switch " + i + " ");
                int extra = random.nextInt(round % 3 == 0 ? 8 : 90);
                for (int c = 0; c < extra; c++) title.append(c % 7 == 0 ? emoji : "x");
                titles.add(title.toString());
            }
            for (ReportProblem.Form form : Arrays.asList(FORM, plain)) {
                ReportProblem.Facts facts = facts(titles);
                assertEquals("round " + round, everyLengthFromTheTop(form, facts), ReportProblem.issueUrl(form, facts));
            }
        }
        // A whole list ending in a one-letter title is shorter than the list that says "and 1 more".
        List<String> edge = new ArrayList<>();
        for (int i = 0; edge.size() < 1000; i++) {
            edge.add("A switch title of some length " + i);
            List<String> whole = new ArrayList<>(edge);
            whole.add("Z");
            if (ReportProblem.url(FORM, ReportProblem.fields(FORM, facts(whole), whole.size())).length()
                    > ReportProblem.MAX_LENGTH - 4) {
                assertEquals(everyLengthFromTheTop(FORM, facts(whole)), ReportProblem.issueUrl(FORM, facts(whole)));
                break;
            }
        }
    }

    /** What the link was before it was found by halving: every length tried from the whole list down. */
    private static String everyLengthFromTheTop(ReportProblem.Form form, ReportProblem.Facts facts) {
        for (int shown = facts.switchesOn.size(); shown >= 0; shown--) {
            String url = ReportProblem.url(form, ReportProblem.fields(form, facts, shown));
            if (url.length() <= ReportProblem.MAX_LENGTH) return url;
        }
        return null;
    }

    /** A part cut short to fit never ends in half of a character, which would go out as a question mark. */
    @Test
    public void aCutNeverSplitsACharacterInTwo() throws Exception {
        String emoji = new String(Character.toChars(0x1F600));
        StringBuilder model = new StringBuilder();
        for (int i = 0; i < 3500; i++) model.append(emoji);
        ReportProblem.Facts odd = new ReportProblem.Facts("HushTumblr", "0.0.5", "Tumblr", "46.5.0.109", 1,
                "Acme", model.toString(), "16", 36, null);
        String url = ReportProblem.issueUrl(FORM, odd);
        assertTrue(url.length() <= ReportProblem.MAX_LENGTH);
        String device = query(url).get("device");
        assertTrue(device, device.startsWith("Acme " + emoji));
        assertFalse(device, device.contains("?"));
        assertFalse(device, Character.isHighSurrogate(device.charAt(device.length() - 1)));

        assertEquals("ab", ReportProblem.head("ab" + emoji, 3));
        assertEquals("ab" + emoji, ReportProblem.head("ab" + emoji + "c", 4));
        assertEquals("abc", ReportProblem.head("abc", 5));
    }

    /** The query's parameters in order, decoded. */
    private static Map<String, String> query(String url) throws UnsupportedEncodingException {
        Map<String, String> fields = new LinkedHashMap<>();
        for (String pair : url.substring(url.indexOf('?') + 1).split("&")) {
            int equals = pair.indexOf('=');
            fields.put(URLDecoder.decode(pair.substring(0, equals), "UTF-8"), URLDecoder.decode(pair.substring(equals + 1), "UTF-8"));
        }
        return fields;
    }
}
