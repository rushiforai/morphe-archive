package app.spicetify.extension.spotify.extensions;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Looper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

/** The link ports' shared steps, and the helpers their tests run actions with. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class LinksTest {
    private static final int CEILING_SECONDS = 10;

    @Test
    public void idTakesOnlyACatalogItemOfThatType() {
        assertEquals("4uLU6hMCjMI75M1A2tKUQC", Links.id("spotify:track:4uLU6hMCjMI75M1A2tKUQC", Links.TRACK));
        assertNull(Links.id("spotify:artist:4uLU6hMCjMI75M1A2tKUQC", Links.TRACK));
        assertNull(Links.id("spotify:local:Artist:Album:Title:180", Links.TRACK));
        assertNull(Links.id("spotify:track:", Links.TRACK));
        assertNull(Links.id("spotify:track:a/b", Links.TRACK));
        assertNull(Links.id(Esperanto.LIKED_SONGS, Links.PLAYLIST));
        assertNull(Links.id(null, Links.PLAYLIST));
    }

    @Test
    public void aFailedLookUpOpensNothingAndSaysWhy() throws Exception {
        Activity activity = activity();
        Port.Action action = Links.opens("test_links", "spotify:track:t1", Links.TRACK, "Open",
                item -> "https://example.com").get(0);

        ask(action, activity, null);

        RandomSongTest.awaitStatus("test_links", "Couldn't look it up: the Web API answered HTTP 404");
        RandomSongTest.awaitToast("Couldn't look it up: the Web API answered HTTP 404");
        assertNull(shadowOf(activity).getNextStartedActivity());
    }

    @Test
    public void aLinkNoAppTakesSaysSo() throws Exception {
        shadowOf(RuntimeEnvironment.getApplication()).checkActivities(true);

        Links.open(activity(), "test_links", "https://example.com/x");

        RandomSongTest.awaitStatus("test_links", "Nothing on this phone opens https://example.com/x");
    }

    @Test
    @Config(sdk = 30)
    public void beforeAndroid13ACopyIsAlsoAToast() {
        Links.copy(activity(), "test_links", "abc");
        shadowOf(Looper.getMainLooper()).idle();

        assertEquals("abc", clipboard());
        assertEquals("Copied abc", ShadowToast.getTextOfLatestToast());
    }

    static Activity activity() {
        return Robolectric.buildActivity(Activity.class).setup().get();
    }

    static List<String> titles(List<Port.Action> actions) {
        List<String> titles = new ArrayList<>();
        for (Port.Action action : actions) titles.add(action.title);
        return titles;
    }

    /**
     * Runs {@code action} against a Web API that answers {@code answer}, or HTTP 404 for null, and
     * returns the address it asked for.
     */
    static String ask(Port.Action action, Activity activity, String answer) throws InterruptedException {
        PlayerBridgeTest.FakeRouter router = new PlayerBridgeTest.FakeRouter();
        PlayerBridge.attach(router);
        BlockingQueue<String> asked = new LinkedBlockingQueue<>();
        Links.http = (url, token) -> {
            asked.add(url);
            if (answer == null) throw new IOException("the Web API answered HTTP 404");
            return answer;
        };
        try {
            action.run.accept(activity);
        } finally {
            Links.http = WebApi.HTTP;
        }
        router.next().callback.onResponse(200, "{\"accessToken\":\"abc\"}".getBytes(UTF_8));
        return asked.poll(CEILING_SECONDS, TimeUnit.SECONDS);
    }

    /** Runs the main looper until something is opened, and returns its address. */
    static String opened(Activity activity) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(CEILING_SECONDS);
        Intent started;
        while ((started = shadowOf(activity).getNextStartedActivity()) == null) {
            assertTrue("nothing opened within " + CEILING_SECONDS + " s", System.nanoTime() < deadline);
            Thread.sleep(10);
            shadowOf(Looper.getMainLooper()).idle();
        }
        assertEquals(Intent.ACTION_VIEW, started.getAction());
        return started.getDataString();
    }

    /** Runs the main looper until the clipboard holds {@code text}. */
    static void awaitClipboard(String text) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(CEILING_SECONDS);
        while (!text.equals(clipboard())) {
            assertTrue("the clipboard holds " + clipboard(), System.nanoTime() < deadline);
            Thread.sleep(10);
            shadowOf(Looper.getMainLooper()).idle();
        }
    }

    static String clipboard() {
        ClipData clip = RuntimeEnvironment.getApplication().getSystemService(ClipboardManager.class).getPrimaryClip();
        return clip == null ? null : clip.getItemAt(0).getText().toString();
    }
}
