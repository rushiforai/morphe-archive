package app.morphe.extension.syncforreddit.http;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;

import app.morphe.extension.syncforreddit.ui.feedback.record.ReportSettings;
import app.morphe.extension.syncforreddit.ui.feedback.record.Scrub;

/**
 * What a recorded log and a report's settings may carry, checked against planted values.
 *
 * <p>Every secret the bundle knows of is planted under a distinctive value, run through the same
 * code the app runs, and the result is searched for each value. A value that survives is a value
 * that would have been posted to a public issue.
 */
public final class ReportScrubTest {
    private static int failures;

    public static void main(String[] args) {
        scrubsWhatTheCopyHolds();
        scrubsWhatHasAShape();
        leavesOrdinaryLogsAlone();
        findsHosts();
        editsWhatIsOnTheScreen();
        cleansSettings();
        if (failures > 0) {
            throw new AssertionError(failures + " report scrubbing checks failed");
        }
        System.out.println("ReportScrubTest: all passed");
    }

    private static Scrub planted() {
        return new Scrub(
                Arrays.asList("CANARY-DEEPL-1234:fx", "CANARYCLIENTID22CHARSX", "canary-s3-secret",
                        "canary-refresh-token-abcdef", "canary-mirror-password"),
                Arrays.asList("CanaryReader", "second_account"),
                Arrays.asList("kittygram.canary.example", "rimgo.home.canary"));
    }

    private static void scrubsWhatTheCopyHolds() {
        String log = "12-08 14:00:00.000 1 2 I morphe: asking with CANARY-DEEPL-1234:fx\n"
                + "D Volley: GET https://oauth.reddit.com/user/canaryreader/overview.json\n"
                + "I morphe: client canaryclientid22charsx in lower case\n"
                + "I morphe: archive for CanaryReader and Second_Account\n"
                + "I morphe: asking https://kittygram.canary.example/p/abc?json=true\n"
                + "I morphe: rimgo at RIMGO.HOME.CANARY answered 200\n"
                + "W morphe: s3 said canary-s3-secret and canary-refresh-token-abcdef\n"
                + "I morphe: password canary-mirror-password\n";
        String clean = planted().clean(log);
        for (String gone : new String[]{"CANARY-DEEPL", "canaryclientid", "CANARYCLIENTID",
                "canaryreader", "CanaryReader", "Second_Account", "kittygram.canary",
                "RIMGO.HOME.CANARY", "canary-s3-secret", "canary-refresh-token",
                "canary-mirror-password"}) {
            check(!clean.contains(gone), "still holds " + gone + ":\n" + clean);
        }
        check(clean.contains("/user/[you]/overview.json"), "the name is not marked as yours");
        check(clean.contains("https://[your server]/p/abc"), "the server is not marked");
    }

    private static void scrubsWhatHasAShape() {
        Scrub nothing = new Scrub(Collections.<String>emptyList(),
                Collections.<String>emptyList(), Collections.<String>emptyList());
        String log = "Authorization: bearer abcdefghijklmnop123\n"
                + "headers={Authorization=Basic Q0FOQVJZOnNlY3JldA==}\n"
                + "Cookie: reddit_session=abc; token_v2=def\n"
                + "DeepL-Auth-Key 1234567890abcdef:fx\n"
                + "GET https://translation.googleapis.com/v2?key=AIzaCANARYGOOGLEKEY&q=x\n"
                + "POST https://www.reddit.com/api/v1/access_token?code=CANARYCODE123&state=s\n"
                + "{\"access_token\": \"CANARYJSONTOKEN\", \"refresh_token\":\"CANARYREFRESH\"}\n"
                + "proxy at http://user:CANARYPROXYPW@proxy.example:3128/\n"
                + "-----BEGIN PRIVATE KEY-----\nMIICANARYKEYBODY\n-----END PRIVATE KEY-----\n"
                + "mail canary.person@example.com\n"
                + "server at 192.168.1.20:3900 and 10.0.0.5 and 172.17.0.2 and 100.100.1.1\n"
                + "fcm token cAnArY12345:APA91bCANARYPUSHTOKENVALUE1234567890\n";
        String clean = nothing.clean(log);
        for (String gone : new String[]{"abcdefghijklmnop123", "Q0FOQVJZOnNlY3JldA",
                "reddit_session=abc", "1234567890abcdef", "AIzaCANARYGOOGLEKEY", "CANARYCODE123",
                "CANARYJSONTOKEN", "CANARYREFRESH", "CANARYPROXYPW", "MIICANARYKEYBODY",
                "canary.person@example.com", "192.168.1.20", "10.0.0.5", "172.17.0.2",
                "100.100.1.1", "APA91bCANARYPUSHTOKEN"}) {
            check(!clean.contains(gone), "still holds " + gone + ":\n" + clean);
        }
        check(clean.contains("q=x"), "an ordinary parameter was taken out with the key");
    }

    private static void leavesOrdinaryLogsAlone() {
        String log = "D Volley: GET https://oauth.reddit.com/r/pics/comments/l77fdv/_/.json\n"
                + "I morphe: Serving 25 archived overview by somebody_else\n"
                + "E AndroidRuntime: java.lang.NullPointerException at a.b.c(SourceFile:12)\n"
                + "I morphe: dangerous words about dan and pin\n"
                + "For an instance behind something asking for one (HTTP Basic authentication)\n"
                + "A bearer of good news\n";
        String clean = new Scrub(Arrays.asList("short"), Arrays.asList("dan"),
                Collections.<String>emptyList()).clean(log);
        check(clean.contains("r/pics/comments/l77fdv"), "an ordinary address was changed");
        check(clean.contains("somebody_else"), "someone else's name was taken out");
        check(clean.contains("NullPointerException at a.b.c(SourceFile:12)"),
                "a stack trace was changed");
        check(clean.contains("dangerous"), "a word containing the name was changed");
        check(clean.contains("about [you] and"), "the name itself was not");
        check(clean.contains("(HTTP Basic authentication)"), "prose about Basic was taken out");
        check(clean.contains("A bearer of good news"), "prose about a bearer was taken out");
    }

    private static void editsWhatIsOnTheScreen() {
        Scrub scrub = planted();
        String shown = "u/CanaryReader • 4h • posted by canaryreader to r/pics, "
                + "see https://kittygram.canary.example/p/1 and danger";
        java.util.List<Scrub.Edit> edits = scrub.edits(shown);
        StringBuilder after = new StringBuilder(shown);
        for (int at = edits.size() - 1; at >= 0; at--) {
            Scrub.Edit edit = edits.get(at);
            after.replace(edit.start, edit.end, edit.with);
        }
        String result = after.toString();
        check(result.equals("u/[you] • 4h • posted by [you] to r/pics, "
                + "see https://[your server]/p/1 and danger"), "screen edits: " + result);
        check(scrub.edits("an ordinary title about pics").isEmpty(),
                "an ordinary title was edited");
        check(scrub.edits("mail canary.person@example.com").isEmpty(),
                "the screen was edited by shape, which only a log should be");
    }

    private static void findsHosts() {
        check(Scrub.hostOf("https://User:pw@Rimgo.Home.Example:8443/a?b").equals("rimgo.home.example"),
                "host with credentials and port");
        check(Scrub.hostOf("kittygram.example").equals("kittygram.example"), "bare host");
        check(Scrub.hostOf("http://[::1]:80/").equals("[::1]:80"), "ipv6 is left alone");
    }

    private static void cleansSettings() {
        Map<String, Object> in = new HashMap<>();
        in.put("sync_up_translate_deepl_key", "CANARY-DEEPL-1234:fx");
        in.put("piracy-salt", "8 54 -93");
        in.put("some_api_token", "CANARYAPITOKEN");
        in.put("sync_up_x_mtls", Boolean.TRUE);
        in.put("primary_color_key", "#ffffff");
        in.put("user_tags", new LinkedHashSet<>(Arrays.asList("a###USER_TAG###x",
                "b###USER_TAG###y")));
        in.put("filter_user", new HashSet<>(Arrays.asList("someone")));
        in.put("filter_subreddit", new HashSet<String>());
        in.put("filters_content_nsfw", Boolean.TRUE);
        in.put("editor_drafts", new HashSet<>(Arrays.asList("my unsent words")));
        in.put("per_sub_views", "all###3,pics###2");
        in.put("visited", new HashSet<>(Arrays.asList("pics", "news", "mine")));
        in.put("header_image", "/storage/emulated/0/Pictures/header");
        in.put("country", "United Kingdom");
        in.put("default_sub", "MyPrivateSub");
        in.put("sync_up_translate_deepl_instructions", "Translate formally for my mum");
        in.put("some_address", "https://rimgo.home.canary/");
        in.put("ui_mode_new", 5);
        in.put("fab", Boolean.TRUE);
        in.put("sync_up_had_deepl", Boolean.TRUE);

        Map<String, Object> out = ReportSettings.clean(in,
                key -> key.equals("sync_up_translate_deepl_key"));
        String all = out.toString();
        for (String gone : new String[]{"CANARY-DEEPL", "8 54 -93", "CANARYAPITOKEN",
                "USER_TAG", "someone", "my unsent words", "pics", "news", "/storage",
                "United Kingdom", "MyPrivateSub", "for my mum", "rimgo.home.canary"}) {
            check(!all.contains(gone), "settings still hold " + gone + ": " + all);
        }
        check(Boolean.TRUE.equals(out.get("sync_up_x_mtls")), "a switch named like a secret");
        check("#ffffff".equals(out.get("primary_color_key")), "a colour named like a key");
        check("2 entries".equals(out.get("user_tags")), "tags are not counted: " + out);
        check("1 entry".equals(out.get("filter_user")), "filters are not counted");
        check("0 entries".equals(out.get("filter_subreddit")), "empty list is not counted");
        check(Boolean.TRUE.equals(out.get("filters_content_nsfw")), "a filter switch was counted");
        check("2 entries".equals(out.get("per_sub_views")), "per-sub views are not counted");
        check("set".equals(out.get("header_image")), "a path is not said to be set");
        check("set".equals(out.get("country")), "the country is not said to be set");
        check("a subreddit".equals(out.get("default_sub")), "the default feed is named");
        check("set".equals(out.get("some_address")), "an address is not said to be set");
        check(Integer.valueOf(5).equals(out.get("ui_mode_new")), "an ordinary setting changed");
        check(Boolean.TRUE.equals(out.get("sync_up_had_deepl")), "a restore marker went");

        Map<String, Object> ordinary = new HashMap<>();
        ordinary.put("default_sub", "All");
        check("All".equals(ReportSettings.clean(ordinary, null).get("default_sub")),
                "an ordinary feed was hidden");
    }

    private static void check(boolean holds, String what) {
        if (!holds) {
            failures++;
            System.out.println("FAIL: " + what);
        }
    }
}
