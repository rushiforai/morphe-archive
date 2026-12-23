/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Collections;

import app.morphe.extension.shared.SettingsContextRule;
import app.morphe.extension.shared.diagnostics.HookStatus;

/** What counts as a website in the box, and which links open on it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ShareDomainTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String POST = "https://www.threads.com/@some.one_1/post/DAbc-12_x";

    @After
    public void restore() {
        ShareDomain.DOMAIN.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void aPastedAddressComesDownToItsHost() {
        String[] typed = {
                "example.com", "  example.com \n", "EXAMPLE.Com", "https://example.com", "http://example.com/",
                "https://example.com/@someone/post/abc?x=1#top", "example.com?x=1", "example.com#top",
        };
        for (String one : typed) assertEquals(one, "example.com", ShareDomain.clean(one));
        assertEquals("a-b.example.co.uk", ShareDomain.clean("a-b.example.co.uk"));
        assertEquals("1.example.com", ShareDomain.clean("1.example.com"));
    }

    @Test
    public void aNameInAnotherScriptComesBackTheWayDnsWritesIt() {
        String umlaut = "b" + Character.toChars(0xFC)[0] + "cher.example";
        assertEquals("xn--bcher-kva.example", ShareDomain.clean(umlaut));
        assertEquals("xn--bcher-kva.example", ShareDomain.clean("xn--bcher-kva.example"));
        // The full stop a Chinese or Japanese keyboard types.
        assertEquals("example.com", ShareDomain.clean("example" + Character.toChars(0x3002)[0] + "com"));
    }

    @Test
    public void whatIsNotAWebsiteIsRefused() {
        String[] typed = {
                null, "", "   ", "https://", "/", "example", "localhost", ".com", "example.", "example..com",
                "example.com.", "-a.com", "a-.com", "a_b.com", "a b.com", "example.com:8080", "me@example.com",
                "https://me:secret@example.com/", "127.0.0.1", "1.2", "[::1]", "%1$s.com", "a.com,b.com",
                "a".repeat(64) + ".com", ("a".repeat(60) + ".").repeat(5) + "com",
        };
        for (String one : typed) assertEquals(String.valueOf(one), "", ShareDomain.clean(one));
        String longest = "a".repeat(63) + ".com";
        assertEquals(longest, ShareDomain.clean(longest));
    }

    @Test
    public void cleaningTwiceChangesNothing() {
        for (String typed : new String[]{"https://EXAMPLE.com/a", "b" + Character.toChars(0xFC)[0] + "cher.example", "nope"}) {
            String once = ShareDomain.clean(typed);
            assertEquals(once, ShareDomain.clean(once));
        }
    }

    @Test
    public void threadsOwnAddressesAreNotAnotherWebsite() {
        for (String host : new String[]{"threads.com", "www.threads.com", "threads.net", "www.threads.net"}) {
            assertTrue(host, ShareDomain.isThreads(host));
        }
        for (String host : new String[]{"", "example.com", "notthreads.com", "threads.com.example.org"}) {
            assertFalse(host, ShareDomain.isThreads(host));
        }
    }

    @Test
    public void onlyTheHostOfAPostsOwnLinkChanges() {
        assertEquals("https://example.com/@some.one_1/post/DAbc-12_x", ShareDomain.swap(POST, "example.com"));
        assertEquals("http://example.com/@a/post/b/?x=1#top", ShareDomain.swap("http://threads.net/@a/post/b/?x=1#top", "example.com"));
        String[] kept = {
                "https://www.threads.com/@someone", "https://www.threads.com/", "https://www.threads.com",
                "https://www.threads.com/share/abc", "https://www.threads.com/@a/post/b/media", "https://www.threads.com/@a/post/",
                "https://www.threads.com/x/@a/post/b", "https://www.threads.com:8443/@a/post/b",
                "https://me@www.threads.com/@a/post/b", "https://www.threads.com.example.org/@a/post/b",
                "https://www.instagram.com/p/abc/", "https://example.org/@a/post/b", "threads.com/@a/post/b", "",
        };
        for (String one : kept) assertSame(one, one, ShareDomain.swap(one, "example.com"));
        String moved = ShareDomain.swap(POST, "example.com");
        assertSame(moved, ShareDomain.swap(moved, "example.com"));
    }

    @Test
    public void aLinkMovesOnlyToAWebsiteThatIsNotThreads() {
        assertSame(POST, ShareDomain.moved(POST));
        // A setting from a file or an older build can hold anything, so it's read the way it's typed.
        for (String saved : new String[]{"not a website", "www.threads.com"}) {
            ShareDomain.DOMAIN.save(saved);
            assertSame(saved, POST, ShareDomain.moved(POST));
        }
        assertTrue(HookStatus.report().isEmpty());

        ShareDomain.DOMAIN.save("https://Example.com/");
        assertEquals("https://example.com/@some.one_1/post/DAbc-12_x", ShareDomain.moved(POST));
        // Threads' tracking keys go with Threads' address, since the site would only pass them on.
        assertEquals("https://example.com/@some.one_1/post/DAbc-12_x", ShareDomain.moved(POST + "?xmt=private-marker"));
        String profile = "https://www.threads.com/@someone";
        assertSame(profile, ShareDomain.moved(profile));
        assertEquals(Collections.singletonList("Sanitize sharing links: invoked 0, 0 found, 0 missing. "
                + "Counted: links moved to your website 2"), HookStatus.report());
    }
}
