package app.morphe.extension.swiftkey;

import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;

import app.morphe.extension.swiftkey.mods.layout.CustomKeyActions;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 35)
public class ModUiIconsTest {

    @Test
    public void everyIconDrawsCleanlyOntoBitmapCanvas() {
        Application app = RuntimeEnvironment.getApplication();
        for (ModUiIcons.Icon icon : ModUiIcons.Icon.values()) {
            Drawable d = ModUiIcons.drawable(app, icon, 24, Color.WHITE);
            assertNotNull("Drawable null for " + icon, d);
            assertTrue("Intrinsic width should be > 0 for " + icon, d.getIntrinsicWidth() > 0);
            Bitmap bmp = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            d.setBounds(0, 0, 24, 24);
            d.draw(canvas);
            bmp.recycle();
        }
    }

    @Test
    public void everyCustomKeyActionSpecHasIcon() {
        for (CustomKeyActions.ActionSpec spec : CustomKeyActions.allSpecs()) {
            ModUiIcons.Icon icon = CustomKeyActions.iconForSpec(spec);
            assertNotNull("Missing icon for action spec " + spec.id, icon);
        }
    }
}
