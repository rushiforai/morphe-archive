/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.ContextWrapper;
import android.content.pm.PackageInfo;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.widget.ImageView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, instrumentedPackages = "player.glass.fixture")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class GlassPlayerControlsPatchTest {
    @Before
    public void install() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.45.90";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(new ContextWrapper(app));
    }

    @Test
    public void glassKeepsRippleAndIconAndCopiesTheFullscreenFillForOtherControls() {
        var button = new ImageView(RuntimeEnvironment.getApplication());
        var icon = new ColorDrawable(Color.YELLOW);
        button.setImageDrawable(icon);
        var fill = new GradientDrawable();
        fill.setShape(GradientDrawable.OVAL);
        fill.setColor(0x66000000);
        var ripple = new RippleDrawable(ColorStateList.valueOf(Color.WHITE), fill, null);
        button.setBackground(ripple);
        var clicks = new AtomicInteger();
        button.setOnClickListener(view -> clicks.incrementAndGet());

        Drawable glass = new GlassPlayerControlsPatch.GlassBackground(ripple, true, false);
        GlassPlayerControlsPatch.install(button, glass);
        assertSame(glass, ripple.getCallback());
        assertSame(icon, button.getDrawable());
        assertTrue(button.performClick());
        assertEquals(1, clicks.get());

        Drawable copy = glass.getConstantState().newDrawable();
        assertNotSame(glass, copy);
        copy.setBounds(0, 0, 40, 40);
        var bitmap = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888);
        copy.draw(new Canvas(bitmap));
        assertEquals(0x66000000, bitmap.getPixel(20, 20));
        assertEquals(Color.TRANSPARENT, bitmap.getPixel(0, 0));
    }

    @Test
    public void invalidOrTransparentTintDoesNotTurnIntoAnOpaqueScrim() {
        assertEquals(Color.TRANSPARENT, GlassPlayerControlsPatch.parseTint("#00FFFFFF", 90));
        assertEquals(Color.TRANSPARENT, GlassPlayerControlsPatch.parseTint("#broken", 35));
        assertEquals(Color.TRANSPARENT, GlassPlayerControlsPatch.parseTint("#ABCDEF", -4));
        assertEquals(0x80ABCDEF, GlassPlayerControlsPatch.parseTint("#ABCDEF", 50));
        assertEquals(0xFFABCDEF, GlassPlayerControlsPatch.parseTint("#ABCDEF", 120));
    }

    @Test
    public void seekGraphAndBaseStayVisibleOnSoftwareCanvases() {
        var bitmap = Bitmap.createBitmap(30, 30, Bitmap.Config.ARGB_8888);
        var canvas = new Canvas(bitmap);
        var shape = new Path();
        shape.moveTo(0, 20);
        shape.lineTo(15, 0);
        shape.lineTo(30, 20);
        shape.close();
        var paint = new Paint();
        paint.setColor(Color.CYAN);
        GlassPlayerControlsPatch.drawHeatmapShape(canvas, shape, paint);
        GlassPlayerControlsPatch.drawHeatmapBase(canvas, 0, 20, 30, 30, paint);

        assertEquals(Color.CYAN, bitmap.getPixel(15, 8));
        assertEquals(Color.TRANSPARENT, bitmap.getPixel(1, 1));
        assertEquals(Color.CYAN, bitmap.getPixel(15, 25));
    }
}
