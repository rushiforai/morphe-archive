package io.github.sabopura.violatv.fix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.net.Uri;
import android.net.http.SslError;
import android.webkit.WebView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** Certificate errors: another site's leave the page open while on; the page's own still close it. */
public class WebPagesTest {
    private static final String PAGE = "https://clips.twitch.tv/create";

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    private static SslError error(String url) {
        SslError error = mock(SslError.class);
        when(error.getUrl()).thenReturn(url);
        return error;
    }

    /** The failing addresses whose errors reach the page, on [page], for errors from [failed]. */
    private static List<String> closing(String page, String... failed) {
        List<String> out = new ArrayList<>();
        WebView view = mock(WebView.class);
        when(view.getUrl()).thenReturn(page);
        try (MockedStatic<WebPages> pages = mockStatic(WebPages.class, CALLS_REAL_METHODS);
             MockedStatic<Uri> uris = mockStatic(Uri.class)) {
            uris.when(() -> Uri.parse(any())).thenAnswer(call -> {
                java.net.URI parsed = java.net.URI.create(call.getArgument(0));
                Uri uri = mock(Uri.class);
                when(uri.getHost()).thenReturn(parsed.getHost());
                return uri;
            });
            pages.when(() -> WebPages.close(any(), any(), any())).thenAnswer(call -> {
                SslError error = call.getArgument(2);
                return out.add(error == null ? null : error.getUrl());
            });
            for (String url : failed) WebPages.sslError(new Object(), view, url == null ? null : error(url));
        }
        return out;
    }

    @Test
    public void onlyThePagesOwnSiteClosesIt() {
        assertEquals(Arrays.asList("https://www.twitch.tv/x", "https://gql.twitch.tv/gql", "about:blank"),
                closing(PAGE, "https://sentry.io/api", "https://www.twitch.tv/x", "https://gql.twitch.tv/gql", "about:blank"));
        assertEquals(Arrays.asList("https://sentry.io/api"), closing(null, "https://sentry.io/api"));
        assertEquals(Arrays.asList((String) null), closing(PAGE, (String) null));
    }

    @Test
    public void offOrAfterAFailureEveryErrorClosesThePage() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.FIX_WEB_PAGE_ERRORS] = false;
        switches(values);
        assertEquals(Arrays.asList("https://sentry.io/api"), closing(PAGE, "https://sentry.io/api"));
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.FIX_WEB_PAGE_ERRORS));
        assertEquals(Arrays.asList("https://sentry.io/api"), closing(PAGE, "https://sentry.io/api"));
        assertTrue(Guard.failed(Features.FIX_WEB_PAGE_ERRORS));
    }

    @Test
    public void sitesAreTheLastTwoLabels() {
        try (MockedStatic<Uri> uris = mockStatic(Uri.class)) {
            uris.when(() -> Uri.parse(any())).thenAnswer(call -> {
                Uri uri = mock(Uri.class);
                when(uri.getHost()).thenReturn(java.net.URI.create(call.getArgument(0)).getHost());
                return uri;
            });
            assertTrue(WebPages.sameSite("https://CLIPS.twitch.tv/a", "https://static.twitchcdn.net.twitch.tv/b"));
            assertFalse(WebPages.sameSite("https://clips.twitch.tv/a", "https://static.twitchcdn.net/b"));
            assertTrue(WebPages.sameSite("https://localhost/a", "https://localhost/b"));
            assertFalse(WebPages.sameSite("https://localhost/a", "https://sentry.io/b"));
        }
    }
}
