package app.morphe.extension.tiktok.navigation;

import android.graphics.Bitmap;
import android.graphics.Color;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35,37}, manifest = Config.NONE)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CreateTabArtworkTest {
    @Test public void createPlateAndPlusInvertWhileRailsAndOriginalStayIntact() {
        Bitmap nativeIcon = Bitmap.createBitmap(new int[]{Color.WHITE,Color.BLACK,Color.CYAN,0xffff0050},4,1,Bitmap.Config.ARGB_8888);
        Bitmap active = CreateTabArtwork.inverted(nativeIcon);
        assertEquals(4,active.getWidth()); assertEquals(1,active.getHeight());
        assertEquals(Color.BLACK,active.getPixel(0,0));
        assertEquals(Color.WHITE,active.getPixel(1,0));
        assertEquals(Color.CYAN,active.getPixel(2,0));
        assertEquals(0xffff0050,active.getPixel(3,0));
        assertEquals(Color.WHITE,nativeIcon.getPixel(0,0));
        assertEquals(Color.BLACK,nativeIcon.getPixel(1,0));
        assertFalse(nativeIcon.isRecycled());
    }
}
