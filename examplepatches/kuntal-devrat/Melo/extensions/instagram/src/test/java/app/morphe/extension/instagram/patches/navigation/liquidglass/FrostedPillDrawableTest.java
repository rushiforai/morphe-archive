package app.morphe.extension.instagram.patches.navigation.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class FrostedPillDrawableTest {

    @Test
    public void drawsPillAndCircleInDarkAndLightModesWithoutCrashing() {
        Bitmap bmp = Bitmap.createBitmap(240, 96, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        FrostedPillDrawable pill = new FrostedPillDrawable(2f, false, false);
        pill.setBounds(0, 0, 240, 96);
        pill.setDark(true);
        pill.draw(canvas);
        pill.setDark(false);
        pill.draw(canvas);

        FrostedPillDrawable circle = new FrostedPillDrawable(2f, true, true);
        circle.setBounds(0, 0, 96, 96);
        circle.setDiameterPx(80f);
        circle.draw(canvas);

        assertTrue(circle.isStateful());
        assertTrue(circle.setState(new int[]{android.R.attr.state_pressed}));
        assertFalse(circle.setState(new int[]{android.R.attr.state_pressed}));
        circle.draw(canvas);
    }

    @Test
    public void setBackgroundKeepingPaddingPreservesViewPaddingAndOriginalDrawable() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        View view = new View(activity);
        Drawable original = new ColorDrawable(Color.DKGRAY);
        view.setBackground(original);
        view.setPadding(12, 8, 16, 10);

        FrostedPillDrawable pill = new FrostedPillDrawable(2f, false, false);
        pill.setOriginal(original);
        FrostedPillDrawable.setBackgroundKeepingPadding(view, pill);

        assertSame(pill, view.getBackground());
        assertSame(original, pill.original());
        assertEquals(12, view.getPaddingLeft());
        assertEquals(8, view.getPaddingTop());
        assertEquals(16, view.getPaddingRight());
        assertEquals(10, view.getPaddingBottom());
    }
}
