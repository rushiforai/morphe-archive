package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

/** A shaped key is filled with the colour Gboard's own key has now, none being a colour too. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class FitColourTest {
    private static final int GRAY = 0xFF888888, WHITE = 0xFFFFFFFF;
    private final Context ctx = RuntimeEnvironment.getApplication();
    private View[] before;

    private static Field keys() throws Exception {
        Field f = FitKeyboard.class.getDeclaredField("keys");
        f.setAccessible(true);
        return f;
    }

    @Before
    public void keep() throws Exception {
        before = ((View[]) keys().get(null)).clone();
    }

    @After
    public void putBack() throws Exception {
        keys().set(null, before);
    }

    private View key(int released) throws Exception {
        StateListDrawable d = new StateListDrawable();
        d.addState(new int[] {android.R.attr.state_pressed}, new ColorDrawable(GRAY));
        d.addState(new int[] {}, new ColorDrawable(released));
        View v = new View(ctx);
        v.setBackground(d);
        v.layout(0, 0, 100, 80);
        d.setBounds(0, 0, 100, 80);
        ((View[]) keys().get(null))[0] = v;
        return v;
    }

    private static int colour(FitKeyboard.Board b) throws Exception {
        Method m = FitKeyboard.Board.class.getDeclaredMethod("colorOf", int.class);
        m.setAccessible(true);
        return (int) m.invoke(b, 0);
    }

    private void press(int released) throws Exception {
        View v = key(released);
        FitKeyboard.Board b = new FitKeyboard.Board(ctx);
        assertEquals("before", released, colour(b));
        for (int i = 0; i < 2; i++) {
            v.setPressed(true);
            assertEquals("pressed", GRAY, colour(b));
            v.setPressed(false);
            assertEquals("let go", released, colour(b));
        }
    }

    @Test
    public void borderlessKeyIsClearAgainWhenLetGo() throws Exception {
        press(Color.TRANSPARENT);
    }

    @Test
    public void borderedKeyHasItsColourAgainWhenLetGo() throws Exception {
        press(WHITE);
    }
}
