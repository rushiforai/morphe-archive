package app.template.extension.zalo.vault;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class VaultPhotoStageTest {
    @Test
    public void zoomKeepsThePointUnderTheFingers() {
        assertEquals(0, VaultPhotoStage.keepUnder(0, 0, 2), 0);
        // 100 right of the centre would land at 200, so the picture moves 100 left.
        assertEquals(-100, VaultPhotoStage.keepUnder(0, 100, 2), 0);
        assertEquals(0, VaultPhotoStage.keepUnder(-100, 100, 0.5f), 0);
    }

    @Test
    public void panStopsAtTheEdge() {
        assertEquals(50, VaultPhotoStage.limit(80, 300, 200), 0);
        assertEquals(-50, VaultPhotoStage.limit(-80, 300, 200), 0);
        assertEquals(20, VaultPhotoStage.limit(20, 300, 200), 0);
        assertEquals(0, VaultPhotoStage.limit(80, 100, 200), 0);
    }
}
