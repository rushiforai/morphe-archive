package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.Window;
import android.webkit.ValueCallback;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import org.robolectric.shadows.ShadowSystemClock;

import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.Utils;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, qualifiers = "w400dp-h800dp-night-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class WatchHistoryThemeTest {
    private static final int BG = 0xff06121a;
    private ActivityController<Activity> controller;
    private Window window;
    private FrameLayout frame;
    private WebKitView browser;
    private SparkPanel.Binding binding;

    public static final class WebKitView extends FrameLayout {
        ValueCallback<String> pending;
        String cleanup;

        WebKitView(Context context) { super(context); }

        public void evaluateJavascript(String script, ValueCallback<String> callback) {
            if (callback == null) cleanup = script;
            else pending = callback;
        }
    }

    public static final class GridBrowser extends android.webkit.WebView {
        String script;
        ValueCallback<String> pending;
        VisualStateCallback drawn;

        GridBrowser(Context context) { super(context); }

        @Override public void evaluateJavascript(String javascript, ValueCallback<String> callback) {
            script = javascript;
            pending = callback;
        }

        @Override public void postVisualStateCallback(long id, VisualStateCallback callback) {
            drawn = callback;
        }
    }

    @Before public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        Activity activity = controller.get();
        Utils.setContext(activity);
        ThemeStateStore.saveUserPreset(activity, "arctic_blue");
        window = activity.getWindow();
        frame = new FrameLayout(activity);
        browser = new WebKitView(activity);
        browser.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        frame.addView(browser);
        activity.setContentView(frame);
        assertTrue(browser.isAttachedToWindow());
        binding = new SparkPanel.Binding(frame, window);
        binding.update(window, frame, BG, Color.WHITE);
    }

    @After public void tearDown() {
        if (binding != null) binding.restore(window);
        controller.pause().stop().destroy();
    }

    private ValueCallback<String> probe(WebKitView web) {
        ShadowSystemClock.advanceBy(1, TimeUnit.SECONDS);
        web.pending = null;
        binding.history(web);
        assertNotNull(web.pending);
        return web.pending;
    }

    @Test public void menuAndGridShareOneBrowserWithoutFilteringTheCovers() {
        probe(browser).onReceiveValue("false");
        assertEquals(View.LAYER_TYPE_HARDWARE, frame.getLayerType());
        probe(browser).onReceiveValue("true");
        binding.update(window, frame, BG, Color.WHITE);
        assertEquals(View.LAYER_TYPE_NONE, frame.getLayerType());
        assertEquals(BG, ((ColorDrawable) frame.getBackground()).getColor());
        assertEquals(View.LAYER_TYPE_SOFTWARE, browser.getLayerType());
        probe(browser).onReceiveValue("false");
        assertEquals(View.LAYER_TYPE_HARDWARE, frame.getLayerType());
        assertEquals(Color.WHITE, ((ColorDrawable) frame.getBackground()).getColor());
        assertEquals(View.LAYER_TYPE_SOFTWARE, browser.getLayerType());
    }

    @Test public void onlyRevealTheGridAfterItsDarkStyleHasBeenPainted() {
        GridBrowser grid = new GridBrowser(frame.getContext());
        frame.addView(grid);
        binding.history(grid);
        assertTrue(grid.script.contains("#root:has(#top-banner) #video-list"));
        assertTrue(grid.script.contains("steps(1,end)"));
        assertFalse(grid.script.contains("background-color"));
        grid.pending.onReceiveValue("true");
        assertTrue(grid.script.contains("background-color"));
        assertTrue(grid.script.contains("#video-list"));
        grid.pending.onReceiveValue("true");
        assertEquals(View.LAYER_TYPE_HARDWARE, frame.getLayerType());
        grid.drawn.onComplete(1);
        assertEquals(View.LAYER_TYPE_NONE, frame.getLayerType());
        assertEquals(BG, ((ColorDrawable) frame.getBackground()).getColor());
    }

    @Test public void lateGridAnswerCannotDisableTheReplacementMenusLayer() {
        ValueCallback<String> stale = probe(browser);
        WebKitView replacement = new WebKitView(frame.getContext());
        frame.addView(replacement);
        probe(replacement).onReceiveValue("false");
        stale.onReceiveValue("true");
        assertNotNull(browser.cleanup);
        assertEquals(View.LAYER_TYPE_HARDWARE, frame.getLayerType());
        assertEquals(View.LAYER_TYPE_NONE, replacement.getLayerType());
        assertEquals(View.LAYER_TYPE_SOFTWARE, browser.getLayerType());
    }

    @Test public void restoreClearsStyleAndRejectsLateMenuAnswer() {
        probe(browser).onReceiveValue("true");
        ValueCallback<String> stale = probe(browser);
        binding.restore(window);
        binding = null;
        stale.onReceiveValue("false");
        assertNotNull(browser.cleanup);
        assertTrue(browser.cleanup.contains("remove"));
        assertNull(frame.getBackground());
        assertEquals(View.LAYER_TYPE_NONE, frame.getLayerType());
        assertEquals(View.LAYER_TYPE_SOFTWARE, browser.getLayerType());
    }
}
