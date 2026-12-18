package app.spicetify.extension.spotify.extensions;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.os.Looper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

/** How the information ports write dates, and the helpers their tests run actions with. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class InfoSheetTest {
    private static final int CEILING_SECONDS = 10;

    @Test
    public void writesAReleaseDateAsPreciselyAsItComes() {
        assertEquals("May 21, 1997", InfoSheet.date("1997-05-21", "day"));
        assertEquals("May 1997", InfoSheet.date("1997-05", "month"));
        assertEquals("1997", InfoSheet.date("1997", "year"));
        assertEquals("a date that can't be read stays as it is", "soon", InfoSheet.date("soon", "day"));
    }

    /**
     * Runs {@code action} against a Web API that gives {@code answers} in turn, and returns the
     * addresses it asked for.
     */
    static List<String> answer(Port.Action action, Activity activity, String... answers) throws InterruptedException {
        PlayerBridgeTest.FakeRouter router = new PlayerBridgeTest.FakeRouter();
        PlayerBridge.attach(router);
        BlockingQueue<String> asked = new LinkedBlockingQueue<>();
        Queue<String> left = new ConcurrentLinkedQueue<>(Arrays.asList(answers));
        Links.http = (url, token) -> {
            asked.add(url);
            return left.remove();
        };
        List<String> urls = new ArrayList<>();
        try {
            action.run.accept(activity);
            for (int i = 0; i < answers.length; i++) {
                int token = i;
                // A later request is only made once the answer before it reaches the main thread.
                await(() -> tokens(router).size() > token);
                tokens(router).get(i).callback.onResponse(200, "{\"accessToken\":\"abc\"}".getBytes(UTF_8));
                urls.add(asked.poll(CEILING_SECONDS, TimeUnit.SECONDS));
            }
        } finally {
            Links.http = WebApi.HTTP;
        }
        return urls;
    }

    private static List<PlayerBridgeTest.FakeRequest> tokens(PlayerBridgeTest.FakeRouter router) {
        return router.requests.stream().filter(request -> WebApi.TOKEN_URI.equals(request.uri))
                .collect(Collectors.toList());
    }

    /** The info sheet, once it shows. */
    static Dialog sheet() throws InterruptedException {
        await(() -> ShadowDialog.getLatestDialog() != null && ShadowDialog.getLatestDialog().isShowing());
        return ShadowDialog.getLatestDialog();
    }

    /** Runs the main looper until {@code done}. */
    private static void await(BooleanSupplier done) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(CEILING_SECONDS);
        while (true) {
            shadowOf(Looper.getMainLooper()).idle();
            if (done.getAsBoolean()) return;
            assertTrue("not within " + CEILING_SECONDS + " s", System.nanoTime() < deadline);
            Thread.sleep(10);
        }
    }
}
