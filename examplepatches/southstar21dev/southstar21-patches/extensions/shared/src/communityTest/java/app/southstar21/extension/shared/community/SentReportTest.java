package app.southstar21.extension.shared.community;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** What leaves the phone, by kind: a suggestion never more than what was typed and the two versions. */
public class SentReportTest {
    @Before
    public void app() {
        CommunityApp.init(new TestCommunity("reddit", "Reddit"));
    }

    @After
    public void none() {
        CommunityApp.init(null);
    }

    /** A draft with everything in it, whichever kind it's sent as. */
    private static Bugs.Draft full(Kind kind) {
        Bugs.Draft d = new Bugs.Draft();
        d.kind = kind;
        d.patch = "Navigation bar";
        d.title = "Swipe between the tabs";
        d.what = "Swiping on the bar should change the tab.";
        d.steps = "One hand is enough then.";
        d.phone = new Diagnostics.Phone();
        d.phone.app = "Reddit 2026.40.0";
        d.phone.patches = "v1.9.0";
        d.phone.model = "Galaxy S26 Ultra";
        d.phone.android = "Android 16";
        d.settings = Collections.singletonList(new String[]{"Haptics", "On"});
        d.patches = Collections.singletonList("Custom logo");
        Diagnostics.OtherSet sent = new Diagnostics.OtherSet("Morphe Patches",
                Collections.singletonList(new String[]{"Glass navigation bar", "On", "clash"}));
        sent.sent = true;
        d.others = Collections.singletonList(sent);
        d.stopped = Collections.singletonList(new Diagnostics.Stopped("Bar", "Navigation bar", "NullPointerException",
                Collections.singletonList("a.b.c(D.java:1)"), false));
        return d;
    }

    private static Set<String> keys(String... keys) {
        return new LinkedHashSet<>(Arrays.asList(keys));
    }

    @Test
    public void aSuggestionSendsNothingMore() throws Exception {
        Map<String, Object> body = Bugs.body(full(Kind.SUGGESTION));
        assertEquals(keys("install", "app", "kind", "patch", "title", "what", "steps", "mention", "phone"), body.keySet());
        assertEquals("reddit", body.get("app"));
        assertEquals("suggestion", body.get("kind"));
        assertEquals(keys("app", "patches"), Json.map(body.get("phone")).keySet());
        String all = body.toString();
        for (String never : new String[]{"Galaxy", "Android", "Haptics", "Custom logo", "Morphe", "NullPointer", "a.b.c"}) {
            assertFalse(never, all.contains(never));
        }
    }

    @Test
    public void aSuggestionNeedsNoPatchAndNoReason() throws Exception {
        Bugs.Draft d = full(Kind.SUGGESTION);
        d.patch = null;
        d.steps = null;
        Map<String, Object> body = Bugs.body(d);
        assertFalse(body.containsKey("patch"));
        assertEquals("", body.get("steps"));
    }

    @Test
    public void aBugSendsWhatIsOn() throws Exception {
        Map<String, Object> body = Bugs.body(full(Kind.BUG));
        assertEquals("bug", body.get("kind"));
        assertEquals(keys("app", "patches", "model", "android"), Json.map(body.get("phone")).keySet());
        assertEquals("[[Haptics, On]]", body.get("settings").toString());
        assertEquals("[Custom logo]", body.get("patches").toString());
        assertEquals("[{name=Morphe Patches, sent=true, settings=[[Glass navigation bar, On, true]]}]",
                body.get("others").toString());
        assertEquals(1, Json.list(body.get("stopped")).size());
    }

    @Test
    public void whatIsSwitchedOffIsNotSent() throws Exception {
        Bugs.Draft d = full(Kind.BUG);
        d.phone = null;
        d.settings = null;
        d.patches = null;
        d.stopped = null;
        d.others.get(0).sent = false;
        Map<String, Object> body = Bugs.body(d);
        for (String key : new String[]{"phone", "settings", "patches", "stopped"}) assertNull(key, body.get(key));
        assertEquals("[{name=Morphe Patches, sent=false, settings=[]}]", body.get("others").toString());
    }

    @Test
    public void bothSayEnoughFirst() {
        refused(Kind.BUG, d -> d.patch = "");
        for (Kind kind : Kind.values()) {
            refused(kind, d -> d.title = "Tabs");
            refused(kind, d -> d.what = "short");
        }
    }

    private interface Change {
        void to(Bugs.Draft draft);
    }

    private static void refused(Kind kind, Change change) {
        Bugs.Draft d = full(kind);
        change.to(d);
        try {
            Bugs.body(d);
        } catch (Api.Failure expected) {
            return;
        }
        fail(kind + " went through");
    }

    @Test
    public void theTitlesPrefixIsTheServers() {
        assertEquals("Swipe between the tabs", Bugs.plainTitle(Kind.SUGGESTION, "feat: Bug: Swipe between the tabs"));
        assertEquals("feat: Swipe between the tabs", Bugs.plainTitle(Kind.BUG, "bug: feat: Swipe between the tabs"));
    }

    @Test
    public void nothingCountsAsAgreedWithoutThePatch() {
        assertFalse(CommunityPatch.isIncluded());
        assertFalse(Api.consented());
    }

    @Test
    public void whatChangedSinceAnyOlderPolicyIsSaid() {
        List<String[]> changes = Privacy.changesSince(Privacy.VERSION - 1);
        assertTrue(changes.size() > 0);
        assertEquals(Privacy.VERSION - 1, Privacy.CHANGES.length);
        assertEquals(0, Privacy.changesSince(Privacy.VERSION).size());
    }
}
