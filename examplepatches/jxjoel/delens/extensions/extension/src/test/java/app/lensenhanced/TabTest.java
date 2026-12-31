// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import static org.junit.Assert.*;
import android.app.*;
import android.content.*;
import android.graphics.Bitmap;
import android.os.Bundle;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE, qualifiers = "w390dp-h844dp-port-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class TabTest {
    private static final String LINK = "https://yandex.com/images/search?test=synthetic";
    private static final String HEIGHT = "androidx.browser.customtabs.extra.INITIAL_ACTIVITY_HEIGHT_PX";
    private static final String RESIZE = "androidx.browser.customtabs.extra.ACTIVITY_HEIGHT_RESIZE_BEHAVIOR";
    public static class Host extends Activity {
        Intent tab;
        int calls;
        boolean reject;
        @Override public void startActivity(Intent intent, Bundle opts) {
            calls++;
            tab = intent;
            if (reject && intent.hasExtra(HEIGHT)) throw new IllegalArgumentException("Unsupported height");
        }
    }

    @Test public void adjustableAndDarkWithCloseIcon() {
        Host host = Robolectric.buildActivity(Host.class).setup().get();
        ResultTab.open(host, ResultTab.BRAVE, LINK, 0xff202329);
        Intent tab = host.tab;
        assertEquals(1, host.calls);
        assertEquals(ResultTab.BRAVE, tab.getPackage());
        assertEquals(LINK, tab.getDataString());
        assertEquals(0xff202329, tab.getIntExtra("android.support.customtabs.extra.TOOLBAR_COLOR", 0));
        assertEquals(2, tab.getIntExtra("androidx.browser.customtabs.extra.COLOR_SCHEME", 0));
        Bitmap x = tab.getParcelableExtra("android.support.customtabs.extra.CLOSE_BUTTON_ICON");
        assertEquals(24, x.getWidth());
        assertTrue(x.getPixel(12,12) != 0);
        assertEquals(0, x.getPixel(0,0));
        assertEquals(1, tab.getIntExtra(RESIZE, 0));
        int h = tab.getIntExtra(HEIGHT, 0);
        assertTrue(h > 420 && h < 844);
    }

    @Test public void rejectedSheetFallsBackWithinSameBrowser() {
        Host host = Robolectric.buildActivity(Host.class).setup().get();
        host.reject = true;
        ResultTab.open(host, ResultTab.BRAVE, LINK, 0xff000000);
        assertEquals(2, host.calls);
        assertEquals(ResultTab.BRAVE, host.tab.getPackage());
        assertEquals(LINK, host.tab.getDataString());
        assertTrue(host.tab.hasExtra("android.support.customtabs.extra.SESSION"));
        assertFalse(host.tab.hasExtra(HEIGHT));
        assertFalse(host.tab.hasExtra(RESIZE));
        assertEquals(0xff000000, host.tab.getIntExtra("android.support.customtabs.extra.TOOLBAR_COLOR", 0));
    }

    @Test @Config(qualifiers="w844dp-h390dp-land-mdpi") public void landscapeRequestsFullHeight() {
        Host host = Robolectric.buildActivity(Host.class).setup().get();
        ResultTab.open(host, "org.example.default", LINK, 0xff202329);
        assertEquals(1, host.calls);
        assertFalse(host.tab.hasExtra(HEIGHT));
        assertEquals("org.example.default", host.tab.getPackage());
    }
}
