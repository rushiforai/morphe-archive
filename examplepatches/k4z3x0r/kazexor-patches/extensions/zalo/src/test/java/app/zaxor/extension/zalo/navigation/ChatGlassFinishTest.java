/* SPDX-License-Identifier: GPL-3.0-or-later */
package app.zaxor.extension.zalo.navigation;
import static org.junit.Assert.*;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class) @Config(sdk=33) @GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ChatGlassFinishTest {
    @Test public void rimCanBeReappliedWithoutReplacingTheHostBackground() {
        View surface = new View(RuntimeEnvironment.getApplication());
        ColorDrawable stock = new ColorDrawable(Color.WHITE);
        surface.setBackground(stock);
        surface.layout(0, 0, 320, 80);

        ChatGlassFinish first = ChatGlassFinish.attachRim(surface, false, 2f, 40f);
        assertSame(first, ChatGlassFinish.attachRim(surface, false, 2f, 40f));
        ChatGlassFinish dark = ChatGlassFinish.attachRim(surface, true, 2f, 40f);
        assertNotSame(first, dark);
        ChatGlassFinish.remove(surface);
        ChatGlassFinish.remove(surface);
        surface.layout(0, 0, 420, 100);
        assertEquals(new Rect(0, 0, 320, 80), dark.getBounds());
        assertSame(stock, surface.getBackground());
        ChatGlassFinish restored = ChatGlassFinish.attachRim(surface, true, 2f, 40f);
        assertNotSame(dark, restored);
        assertEquals(new Rect(0, 0, 420, 100), restored.getBounds());
        ChatGlassFinish.remove(surface);
    }

    @Test public void capsuleHasBrightTopDarkBodyAndTransparentCorners() {
        for(boolean dark:new boolean[]{true,false}) {
            ChatGlassFinish rim=new ChatGlassFinish(dark,2f,Float.MAX_VALUE);
            Bitmap image=Bitmap.createBitmap(320,80,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(image);
            rim.setBounds(0,0,320,80);rim.draw(c);
            assertEquals(0,image.getPixel(0,0));assertTrue(Color.alpha(image.getPixel(160,40))>0);
            assertTrue(Color.red(image.getPixel(160,2))>Color.red(image.getPixel(160,45)));
            image.eraseColor(0);rim.setAlpha(0);rim.draw(c);assertEquals(0,image.getPixel(160,40));image.recycle();
        }
    }
}
