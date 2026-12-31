package app.lensenhanced;

import static org.junit.Assert.*;
import android.graphics.*;
import android.view.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE, qualifiers = "mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CropTest {
    private CropView crop;
    @Before public void setup() {
        crop = new CropView(RuntimeEnvironment.getApplication());
        crop.layout(0, 0, 400, 600);
        crop.show(Bitmap.createBitmap(800, 800, Bitmap.Config.ARGB_8888));
        crop.draw(new Canvas(Bitmap.createBitmap(400, 600, Bitmap.Config.ARGB_8888)));
    }
    private void touch(int action, float x, float y) {
        MotionEvent e = MotionEvent.obtain(0, 0, action, x, y, 0);
        assertTrue(crop.onTouchEvent(e));
        e.recycle();
    }
    private void drag(int x, int y, int endX, int endY) {
        touch(MotionEvent.ACTION_DOWN, x, y);
        touch(MotionEvent.ACTION_MOVE, endX, endY);
        touch(MotionEvent.ACTION_UP, endX, endY);
    }
    @Test public void handlesMoveClampAndReset() {
        assertEquals(new Rect(0,0,800,800), crop.selection());
        drag(2,102,52,172);
        assertEquals(new Rect(100,140,800,800), crop.selection());
        drag(399,499,319,469);
        assertEquals(new Rect(100,140,640,740), crop.selection());
        drag(160,300,190,320);
        assertEquals(new Rect(160,180,700,780), crop.selection());
        drag(190,320,650,800);
        assertEquals(new Rect(260,200,800,800), crop.selection());
        drag(132,375,192,300);
        assertEquals(new Rect(380,200,800,800), crop.selection());
        crop.reset();
        assertEquals(new Rect(0,0,800,800), crop.selection());
    }
    @Test public void reverseDrawAndCancelledDrag() {
        drag(310,410,110,220);
        Rect drawn = new Rect(220,240,620,620);
        assertEquals(drawn, crop.selection());
        touch(MotionEvent.ACTION_DOWN, 160,300);
        touch(MotionEvent.ACTION_MOVE, 250,340);
        touch(MotionEvent.ACTION_CANCEL, 250,340);
        assertEquals(drawn, crop.selection());
        crop.layout(0,0,800,400);
        assertEquals(drawn, crop.selection());
    }
}
