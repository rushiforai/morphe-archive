package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Intent;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** Tracking parameters leave shared links; everything else, such as a VOD's start time, stays. */
public class CleanLinksTest {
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

    @Test
    public void aStreamLinkLosesItsShareMarker() {
        assertEquals("https://www.twitch.tv/some_channel", CleanLinks.link("https://www.twitch.tv/some_channel?sr=a"));
    }

    @Test
    public void onlyTrackingParametersLeave() {
        assertEquals("https://clips.twitch.tv/Abc?t=12&foo=bar#x",
                CleanLinks.clean("https://clips.twitch.tv/Abc?tt_medium=x&t=12&utm_source=y&foo=bar&tt_content=z#x"));
        assertEquals("https://www.twitch.tv/videos/1", CleanLinks.clean("https://www.twitch.tv/videos/1"));
        assertNull(CleanLinks.clean(null));
    }

    @Test
    public void aVodTextKeepsItsStartTime() {
        // The VOD's text adds "&t=" to its link, which the link hook had already cleaned.
        assertEquals("Watch: https://www.twitch.tv/videos/123?t=30s now",
                CleanLinks.text("Watch: https://www.twitch.tv/videos/123&t=30s now"));
        assertEquals("a https://www.twitch.tv/x and https://m.twitch.tv/y?t=1",
                CleanLinks.text("a https://www.twitch.tv/x?sr=a and https://m.twitch.tv/y?sr=a&t=1"));
        assertEquals("no link here", CleanLinks.text("no link here"));
        assertNull(CleanLinks.cleanText(null));
    }

    @Test
    public void reactNativeShareTextIsCleaned() {
        Intent intent = mock(Intent.class);
        when(intent.putExtra(Intent.EXTRA_TEXT, "https://www.twitch.tv/x")).thenReturn(intent);
        assertSame(intent, CleanLinks.putExtra(intent, Intent.EXTRA_TEXT, "https://www.twitch.tv/x?sr=a"));
        CleanLinks.putExtra(intent, Intent.EXTRA_SUBJECT, "title ?sr=a");
        verify(intent).putExtra(Intent.EXTRA_SUBJECT, "title ?sr=a");
    }

    @Test
    public void offOrFailedLinksStayAsTwitchMadeThem() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PRIVACY_CLEAN_LINKS] = false;
        switches(values);
        assertEquals("https://www.twitch.tv/x?sr=a", CleanLinks.link("https://www.twitch.tv/x?sr=a"));
        assertEquals("https://www.twitch.tv/x?sr=a", CleanLinks.text("https://www.twitch.tv/x?sr=a"));
        Intent intent = mock(Intent.class);
        CleanLinks.putExtra(intent, Intent.EXTRA_TEXT, "https://www.twitch.tv/x?sr=a");
        verify(intent).putExtra(Intent.EXTRA_TEXT, "https://www.twitch.tv/x?sr=a");
        assertTrue(Features.CORE_SELF_REPAIR < Features.PRIVACY_CLEAN_LINKS);
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PRIVACY_CLEAN_LINKS));
        assertEquals("u", CleanLinks.link("u"));
        assertEquals("t", CleanLinks.text("t"));
        CleanLinks.putExtra(intent, Intent.EXTRA_TEXT, "v");
        assertTrue(Guard.failed(Features.PRIVACY_CLEAN_LINKS));
    }
}
