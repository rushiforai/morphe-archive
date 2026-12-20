package app.variablenine.archive.net;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.variablenine.archive.core.FeaturesTesting;
import app.variablenine.archive.core.OwnTesting;
import app.variablenine.archive.core.Switches.Switch;
import app.variablenine.archive.core.SwitchesTesting;
import app.variablenine.archive.gql.ProfileHeader;
import app.variablenine.archive.shift.ShiftTesting;
import okhttp3.Response;

public class ProfileHeadTest {

    private static final String MARK = "\uD83D\uDE48";

    private FakeArchive archive;
    private MiniApp app;

    @Before
    public void setUp() throws Exception {
        archive = new FakeArchive();
        ShiftTesting.pointAt(archive.base());
        Profile.reset();
        app = new MiniApp();
        OwnTesting.signedIn("me");
    }

    @After
    public void tearDown() {
        SwitchesTesting.restore();
        ShiftTesting.restore();
        OwnTesting.restore();
        FeaturesTesting.restore();
        archive.close();
    }

    /** The answer about the top of a profile, with every field the app's reading code insists on. */
    static JSONObject answer(String name, Object title, Object filtered) throws Exception {
        JSONObject profile = new JSONObject().put("__typename", "Profile").put("id", "t5_xyz")
                .put("createdAt", "2020-01-01T00:00:00.000000+0000")
                .put("styles", new JSONObject().put("profileBanner", JSONObject.NULL)).put("entities", JSONObject.NULL)
                .put("title", title).put("isSubscribed", false).put("subscribersCount", 1)
                .put("publicDescriptionText", "desc").put("socialLinks", new org.json.JSONArray()).put("isNsfw", false)
                .put("advertiserRedirectUrl", JSONObject.NULL);
        JSONObject who = new JSONObject().put("__typename", "Redditor").put("id", "t2_abc123").put("name", name)
                .put("prefixedName", "u/" + name).put("sublineText", JSONObject.NULL).put("attributes", JSONObject.NULL)
                .put("icon", new JSONObject().put("url", "https://example.invalid/i.png")).put("isEmployee", false)
                .put("isAcceptingChats", true).put("isAcceptingFollowers", true).put("isBlocked", false)
                .put("profileInfo", profile).put("karma", new JSONObject().put("total", 1))
                .put("contributionStats", new JSONObject().put("postCount", 1).put("commentCount", 2))
                .put("snoovatarIcon", JSONObject.NULL).put("trophyCase", JSONObject.NULL).put("isGilded", false)
                .put("accountType", JSONObject.NULL).put("isProfileContentFiltered", filtered)
                .put("profileExemptedExperiments", new org.json.JSONArray());
        return new JSONObject().put("data", new JSONObject().put("redditorInfoByName", who));
    }

    /** What the app receives when it asks about the top of a profile and Reddit answers this. */
    private String load(String reddit) throws Exception {
        app.reddit.canned = reddit;
        try (Response response = app.client.newCall(app.request("UserProfileDetails",
                new JSONObject().put("username", "someone"))).execute()) {
            assertEquals(200, response.code());
            assertEquals("kept", response.header("x-reddit-something"));
            return response.body().string();
        }
    }

    private static String title(String answer) throws Exception {
        return new JSONObject(answer).getJSONObject("data").getJSONObject("redditorInfoByName")
                .getJSONObject("profileInfo").optString("title", null);
    }

    @Test
    public void aProfileThatKeepsThingsOffItGetsASignBehindTheNameShown() throws Exception {
        JSONObject before = answer("someone", "Some Title ", true);
        String out = load(before.toString());
        MiniApp.sample("profile-header-marked.json", out);
        assertEquals("Some Title " + MARK, title(out));
        // Nothing else is touched.
        JSONObject after = new JSONObject(out);
        after.getJSONObject("data").getJSONObject("redditorInfoByName").getJSONObject("profileInfo").put("title", "Some Title ");
        assertEquals(before.toString(), after.toString());
        // Nobody was asked anything for it.
        assertTrue(archive.asked.isEmpty());

        // Without a title the app shows the user name, so that is what gets the sign.
        assertEquals("someone " + MARK, title(load(answer("someone", JSONObject.NULL, true).toString())));
        assertEquals("someone " + MARK, title(load(answer("someone", "  ", true).toString())));
    }

    @Test
    public void aProfileThatHidesNothingOrIsThePersonsOwnIsLeftAsItIs() throws Exception {
        for (Object filtered : new Object[]{false, JSONObject.NULL, "yes"}) {
            String reddit = answer("someone", "Some Title", filtered).toString();
            assertEquals(reddit, load(reddit));
        }
        // The person's own: the page on which a profile is edited is filled from the same answer.
        String own = answer("Me", "My Title", true).toString();
        assertEquals(own, load(own));
        // Where it cannot be told whose profile it is, it counts as the person's own.
        OwnTesting.unreadable();
        String unknown = answer("someone", "Some Title", true).toString();
        assertEquals(unknown, load(unknown));
    }

    @Test
    public void withoutThePatchForItTheTopOfAProfileIsNotTouched() throws Exception {
        FeaturesTesting.applied(false, true, true);
        String reddit = answer("someone", "Some Title", true).toString();
        assertEquals(reddit, load(reddit));
    }

    @Test
    public void anAnswerThatIsNotAboutAnAccountThatIsThereIsLeftAsItIs() throws Exception {
        for (String reddit : new String[]{
                "{\"data\":{\"redditorInfoByName\":null}}",
                "{\"data\":{\"redditorInfoByName\":{\"__typename\":\"DeletedRedditor\",\"id\":\"t2_x\"}}}",
                "{\"data\":{\"redditorInfoByName\":{\"__typename\":\"UnavailableRedditor\",\"id\":\"t2_x\"}}}",
                "{\"errors\":[{\"message\":\"no\"}],\"data\":null}",
                // An account whose profile Reddit does not hand out has no name to show.
                "{\"data\":{\"redditorInfoByName\":{\"__typename\":\"Redditor\",\"id\":\"t2_x\",\"name\":\"someone\","
                        + "\"isProfileContentFiltered\":true,\"profileInfo\":{\"__typename\":\"UnavailableProfile\","
                        + "\"unavailableReason\":\"UNKNOWN\"}}}}"}) {
            assertEquals(reddit, load(reddit));
        }
        // A title that is no text is not replaced, and a sign is not put on twice.
        assertNull(ProfileHeader.mark(answer("someone", 7, true).toString()));
        assertNull(ProfileHeader.mark(answer("someone", "Some Title " + MARK, true).toString()));
        assertNull(ProfileHeader.hides(answer("not a name!", "T", true).toString()));
    }

    @Test
    public void switchedOffThereIsNoSign() throws Exception {
        SwitchesTesting.off(Switch.PROFILE_MARK);
        String reddit = answer("someone", "Some Title", true).toString();
        assertEquals(reddit, load(reddit));
    }
}
