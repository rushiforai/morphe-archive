package app.template.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import android.graphics.Canvas;
import android.graphics.RectF;

import org.junit.Test;

public class RecallFadeTest {
    /** Tracks the save stack only. */
    private static final class Stack extends Canvas {
        int count = 1;
        int layers;

        @Override public int save() { return count++; }

        @Override public int saveLayerAlpha(RectF bounds, int alpha) {
            layers++;
            return count++;
        }

        @Override public void restoreToCount(int saveCount) { count = saveCount; }

        @Override public int getSaveCount() { return count; }
    }

    @Test
    public void pauseLeavesTheLayerAndResumeReopensIt() {
        Stack canvas = new Stack();
        RecalledMessages.openFadeLayer(canvas);
        assertEquals(2, canvas.count);
        RecalledMessages.pauseFade(canvas);
        assertEquals(1, canvas.count);
        RecalledMessages.resumeFade(canvas);
        assertEquals(2, canvas.count);
        assertEquals(2, canvas.layers);
        RecalledMessages.endFade(canvas);
        assertEquals(1, canvas.count);
    }

    @Test
    public void nestedSaveIsNotDropped() {
        Stack canvas = new Stack();
        RecalledMessages.openFadeLayer(canvas);
        canvas.save();
        RecalledMessages.pauseFade(canvas);
        RecalledMessages.resumeFade(canvas);
        assertEquals(3, canvas.count);
        assertEquals(1, canvas.layers);
        RecalledMessages.endFade(canvas);
        assertEquals(1, canvas.count);
    }

    @Test
    public void rowsWithoutALayerAreUntouched() {
        Stack canvas = new Stack();
        RecalledMessages.beginFade(null, canvas);
        RecalledMessages.pauseFade(canvas);
        RecalledMessages.resumeFade(canvas);
        RecalledMessages.endFade(canvas);
        assertEquals(1, canvas.count);
        assertEquals(0, canvas.layers);
    }
}
