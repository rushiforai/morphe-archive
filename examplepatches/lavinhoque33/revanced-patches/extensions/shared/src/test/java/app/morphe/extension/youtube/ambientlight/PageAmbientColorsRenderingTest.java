/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.ambientlight;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.robolectric.Shadows.shadowOf;
import static org.robolectric.util.ReflectionHelpers.ClassParameter.from;
import static org.robolectric.util.ReflectionHelpers.callConstructor;
import static org.robolectric.util.ReflectionHelpers.callInstanceMethod;
import static org.robolectric.util.ReflectionHelpers.getStaticField;
import static org.robolectric.util.ReflectionHelpers.setStaticField;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowSystemClock;

import java.time.Duration;

import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PageAmbientColorsRenderingTest {
    private static final int WIDTH = 96;
    private static final int HEIGHT = 160;

    @Test
    public void returningHomeGlowWaitsForPageLayoutThenDrawsWithExistingColors() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        var packageManager = context.getPackageManager();
        PackageInfo previousPackage = packageManager.getPackageInfo(context.getPackageName(), 0);
        PackageInfo hostPackage = new PackageInfo();
        hostPackage.packageName = context.getPackageName();
        hostPackage.applicationInfo = context.getApplicationInfo();
        hostPackage.versionName = "21.39.525";
        Context previousContext = getStaticField(Utils.class, "context");

        try {
            shadowOf(packageManager).installPackage(hostPackage);
            setStaticField(Utils.class, "context", context);

            FrameLayout window = new FrameLayout(context);
            View home = new View(context);
            window.addView(home);
            window.layout(0, 0, WIDTH, HEIGHT);
            home.layout(0, 0, 0, HEIGHT);

            Class<?> pageLightClass = Class.forName(PageAmbientColors.class.getName() + "$PageLight");
            Object light = callConstructor(pageLightClass, from(View.class, home));
            // Distinct colors exercise the extra radial gradient, whose radius depends only on page width.
            callInstanceMethod(light, "setColors", from(int.class, 0xFF00B4E0), from(int.class, 0xFFE08000));
            ShadowSystemClock.advanceBy(Duration.ofSeconds(1));

            Bitmap frame = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
            frame.eraseColor(Color.BLACK);
            Canvas canvas = new Canvas(frame);
            Rect bounds = new Rect(0, 0, WIDTH, HEIGHT);

            // A surrounding background can draw while the restored Home view is still waiting for layout.
            drawGlow(light, canvas, bounds);
            assertEquals(Color.BLACK, frame.getPixel(WIDTH / 2, 4));

            home.layout(0, 0, WIDTH, HEIGHT);
            drawGlow(light, canvas, bounds);
            assertNotEquals(Color.BLACK, frame.getPixel(WIDTH / 2, 4));
            assertEquals(Color.BLACK, frame.getPixel(WIDTH / 2, HEIGHT - 1));
        } finally {
            setStaticField(Utils.class, "context", previousContext);
            shadowOf(packageManager).installPackage(previousPackage);
        }
    }

    private static void drawGlow(Object light, Canvas canvas, Rect bounds) {
        callInstanceMethod(light, "drawGlow", from(Canvas.class, canvas), from(Rect.class, bounds),
                from(int.class, 0), from(int.class, 0), from(boolean.class, false));
    }
}
