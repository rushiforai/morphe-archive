package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, qualifiers = "w400dp-h800dp-night-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class RepostSurfaceTest {
    private static final int SURFACE = 0xD90D2636;
    private static final int TEXT = 0xFFF2FBFF;

    @Test
    public void compactPromptUsesOneSurfaceWithoutASecondLabelBox() {
        float[] matrix = FeedOverlayContrast.Repost.palette(SURFACE, TEXT);
        assertEquals(0xFF0D2636, filter(matrix, 0xFFFFFFFF));
        assertEquals(0xFF0D2636, filter(matrix, 0xFF000000));
        assertEquals(0xFF0D2636, filter(matrix, 0xD0BEBEBE));
        assertEquals(TEXT, filter(matrix, 0xFF00FFFF));
        assertEquals(0xFF80919B, filter(matrix, 0xFF7FFFFF)); // half-covered edge
        assertEquals(0, filter(matrix, 0) >>> 24);
    }

    @Test
    public void insetCoversTheA56OutlineAndScalesWithTheRow() {
        float offset = FeedOverlayContrast.Bubble.inset(135, 78);
        assertEquals(25.71f, offset, .01f);
        assertEquals(2 * offset, FeedOverlayContrast.Bubble.inset(270, 156), .01f);
        assertEquals(0f, FeedOverlayContrast.Bubble.inset(78, 78), 0f);
    }

    @Test
    public void expandedLabelKeepsNativeLayersAndDetachesOnRecycle() throws Exception {
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup().visible();
        try {
            Activity activity = controller.get();
            FrameLayout row = new FrameLayout(activity);
            FrameLayout bubble = new FrameLayout(activity);
            TextView label = new TextView(activity);
            row.addView(bubble);
            bubble.addView(label);
            activity.setContentView(row);
            row.layout(0, 0, 702, 78);
            bubble.layout(129, -29, 629, 106);
            label.layout(56, 43, 447, 88);
            bubble.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            label.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            FeedOverlayContrast.Bubble.apply(bubble, label, "arctic_blue");
            Field field = FeedOverlayContrast.class.getDeclaredField("BUBBLES");
            field.setAccessible(true);
            Map<?, ?> overlays = (Map<?, ?>) field.get(null);
            Drawable overlay = (Drawable) overlays.get(bubble);
            assertNotNull(overlay);
            assertEquals(new Rect(0, 0, 500, 135), overlay.getBounds());
            FeedOverlayContrast.Bubble.apply(bubble, label, "arctic_blue");
            assertSame(overlay, overlays.get(bubble));
            assertEquals(View.LAYER_TYPE_SOFTWARE, bubble.getLayerType());
            assertEquals(View.LAYER_TYPE_HARDWARE, label.getLayerType());
            bubble.removeView(label);
            assertNull(overlays.get(bubble));
            assertNull(overlay.getCallback());
        } finally {
            controller.pause().stop().destroy();
        }
    }

    private static int filter(float[] matrix, int argb) {
        int[] channels = new int[4];
        for (int i = 0; i < 4; i++) {
            int row = 5 * i;
            float value = matrix[row] * ((argb >>> 16) & 255)
                    + matrix[row + 1] * ((argb >>> 8) & 255)
                    + matrix[row + 2] * (argb & 255)
                    + matrix[row + 3] * (argb >>> 24) + matrix[row + 4];
            channels[i] = Math.max(0, Math.min(255, Math.round(value)));
        }
        return channels[3] << 24 | channels[0] << 16 | channels[1] << 8 | channels[2];
    }
}
