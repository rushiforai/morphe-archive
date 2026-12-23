// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.runtime.net.http.Http;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.After;
import org.junit.Test;

public class RequestHookTest {
    private static final String INFO = "https://oauth.reddit.com/api/info.json?id=t3_abc";

    /** Stands in for the app's pair class, whose toString() reads like AndroidX's. */
    private static final class Pair {
        final Object first;
        final Object second;

        Pair(Object first, Object second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public String toString() {
            return "Pair{" + first + " " + second + "}";
        }
    }

    private static class Fake extends RequestHook.Handler {
        boolean on = true;
        boolean get;
        RuntimeException rewriteError;
        Exception responseError;
        RequestHook.Request seen;

        @Override
        protected boolean isOn() {
            return on;
        }

        @Override
        protected boolean handles(RequestHook.Request request) {
            return request.appUrl.contains("/api/info.json");
        }

        @Override
        protected void rewrite(RequestHook.Request request) {
            seen = request;
            request.url = "https://oauth.reddit.com/comments/abc.json";
            if (get) request.sendWithoutForm();
            if (rewriteError != null) throw rewriteError;
        }

        @Override
        protected InputStream response(RequestHook.Request request, InputStream body) throws Exception {
            if (responseError != null) throw responseError;
            return stream("changed");
        }
    }

    @After
    public void clearThread() throws IOException {
        // Leaves no claim behind for the next test on this thread.
        RequestHook.response(stream(""));
    }

    @Test
    public void leavesEverythingAloneWithoutHandlers() throws IOException {
        InputStream body = stream("{}");
        assertEquals(INFO, RequestHook.request(null, INFO, "token", null));
        assertTrue(RequestHook.sendsForm());
        assertSame(body, RequestHook.response(body));
    }

    @Test
    public void leavesEverythingAloneWhileTheHandlerIsOff() throws IOException {
        Fake fake = new Fake();
        fake.on = false;
        InputStream body = stream("{}");
        assertEquals(INFO, RequestHook.dispatch(new RequestHook.Handler[] {fake}, null, INFO, null, null));
        assertSame(body, RequestHook.response(body));
        assertNull(fake.seen);
    }

    @Test
    public void rewritesTheRequestAndItsReply() throws IOException {
        Fake fake = new Fake();
        fake.get = true;
        String url = RequestHook.dispatch(new RequestHook.Handler[] {fake}, null, INFO, "token", null);
        assertEquals("https://oauth.reddit.com/comments/abc.json", url);
        assertEquals(INFO, fake.seen.appUrl);
        assertEquals("token", fake.seen.token);
        assertFalse(RequestHook.sendsForm());
        assertEquals("changed", read(RequestHook.response(stream("{}"))));
        // The reply ended the claim: the next reply on this thread passes through.
        InputStream next = stream("{}");
        assertSame(next, RequestHook.response(next));
    }

    @Test
    public void passesOtherRequestsThrough() throws IOException {
        Fake fake = new Fake();
        String other = "https://oauth.reddit.com/r/android/hot.json";
        assertEquals(other, RequestHook.dispatch(new RequestHook.Handler[] {fake}, null, other, null, null));
        assertTrue(RequestHook.sendsForm());
        InputStream body = stream("{}");
        assertSame(body, RequestHook.response(body));
    }

    @Test
    public void aNewRequestDropsAnUnansweredClaim() throws IOException {
        Fake fake = new Fake();
        fake.get = true;
        RequestHook.dispatch(new RequestHook.Handler[] {fake}, null, INFO, null, null);
        // The first request failed before its reply; the next one is the app's own.
        RequestHook.dispatch(new RequestHook.Handler[] {fake}, null, "https://oauth.reddit.com/.json", null, null);
        assertTrue(RequestHook.sendsForm());
        InputStream body = stream("{}");
        assertSame(body, RequestHook.response(body));
    }

    @Test
    public void sendsTheAppsRequestWhenARewriteFails() throws IOException {
        Fake fake = new Fake();
        fake.get = true;
        fake.rewriteError = new IllegalStateException("broken");
        assertEquals(INFO, RequestHook.dispatch(new RequestHook.Handler[] {fake}, null, INFO, null, null));
        assertTrue(RequestHook.sendsForm());
        InputStream body = stream("{}");
        assertSame(body, RequestHook.response(body));
    }

    @Test
    public void failsTheRequestWhenItsReplyCantBeChanged() {
        Fake fake = new Fake();
        fake.responseError = new IllegalStateException("bad JSON");
        RequestHook.dispatch(new RequestHook.Handler[] {fake}, null, INFO, null, null);
        try {
            RequestHook.response(stream("{}"));
            fail("expected an IOException");
        } catch (IOException expected) {
            assertTrue(expected.getCause() instanceof IllegalStateException);
        }
    }

    @Test
    public void keepsTheThreadInterruptedWhenAReplyIsInterrupted() {
        Fake fake = new Fake();
        fake.responseError = new InterruptedException();
        RequestHook.dispatch(new RequestHook.Handler[] {fake}, null, INFO, null, null);
        try {
            RequestHook.response(stream("{}"));
            fail("expected an IOException");
        } catch (IOException expected) {
            // Clears the interrupt for the next test on this thread.
            assertTrue(Thread.interrupted());
        }
    }

    @Test
    public void readsTheFormFromTheAppsPairs() {
        Map<String, String> form = RequestHook.form(new Object[] {
            new Pair("link_id", "t3_abc"), new Pair("children", "c1,c2"), new Pair("text", "two words}"),
        });
        assertEquals("{link_id=t3_abc, children=c1,c2, text=two words}}", form.toString());
    }

    @Test
    public void handsTheFormToTheHandler() {
        Fake fake = new Fake();
        RequestHook.dispatch(new RequestHook.Handler[] {fake}, null, INFO, null, new Object[] {new Pair("api_type", "json")});
        assertEquals("json", fake.seen.form.get("api_type"));
    }

    @Test
    public void leavesTheFormOfOtherRequestsUnread() {
        Object unread = new Object() {
            @Override
            public String toString() {
                throw new AssertionError("Read the form of a request no handler takes");
            }
        };
        String other = "https://oauth.reddit.com/api/comment.json";
        assertEquals(other, RequestHook.dispatch(new RequestHook.Handler[] {new Fake()}, null, other, null, new Object[] {unread}));
    }

    @Test
    public void tellsWhichClassSendsARequest() {
        RequestHook.Request request = new RequestHook.Request(new Pair("a", "b"), INFO, "token", null);
        assertTrue(request.isSentBy("app.edbfi.extension.rifisfun.RequestHookTest$Pair"));
        assertFalse(request.isSentBy("app.edbfi.extension.rifisfun.RequestHookTest"));
        assertFalse(request.isSentBy(""));
        assertFalse(new RequestHook.Request(null, INFO, "token", null).isSentBy(""));
    }

    @Test
    public void readsNoFormFromSomethingElse() {
        assertNull(RequestHook.form(null));
        assertEquals(0, RequestHook.form(new Object[0]).size());
        assertNull(RequestHook.form(new Object[] {"api_type=json"}));
    }

    @Test
    public void getsOnlyRedditApiUrls() {
        assertTrue(RequestHook.isRedditApi("https://oauth.reddit.com/comments/abc.json"));
        assertFalse(RequestHook.isRedditApi("http://oauth.reddit.com/comments/abc.json"));
        assertFalse(RequestHook.isRedditApi("https://i.redd.it/abc.jpg"));
        assertFalse(RequestHook.isRedditApi("https://reddit.com.example.org/r/x.json"));
        assertFalse(RequestHook.isRedditApi("https://oauth.reddit.com/api/v1/access_token"));
        assertFalse(RequestHook.isRedditApi("not a url"));
        assertFalse(RequestHook.isRedditApi(null));
    }

    private static InputStream stream(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    private static String read(InputStream in) throws IOException {
        return new String(Http.read(in, Integer.MAX_VALUE), StandardCharsets.UTF_8);
    }
}
