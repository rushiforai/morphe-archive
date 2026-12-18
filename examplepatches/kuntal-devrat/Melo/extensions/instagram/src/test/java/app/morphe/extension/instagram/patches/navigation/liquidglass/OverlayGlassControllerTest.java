package app.morphe.extension.instagram.patches.navigation.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {35}, manifest = Config.NONE)
public class OverlayGlassControllerTest {

    @Test
    public void composeThreadListTakesPrecedenceOverLegacyListAndBg() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        View legacy = new View(activity);
        legacy.setVisibility(View.GONE);
        legacy.layout(0, 0, 400, 800);

        View compose = new View(activity);
        compose.setVisibility(View.VISIBLE);
        compose.layout(0, 0, 400, 800);

        View bg = new View(activity);
        bg.setVisibility(View.VISIBLE);
        bg.layout(0, 0, 400, 800);

        assertSame(compose, OverlayGlassController.resolveDmMessageSource(legacy, compose, bg));

        compose.setVisibility(View.GONE);
        legacy.setVisibility(View.VISIBLE);
        assertSame(legacy, OverlayGlassController.resolveDmMessageSource(legacy, compose, bg));

        legacy.setVisibility(View.GONE);
        assertSame(bg, OverlayGlassController.resolveDmMessageSource(legacy, compose, bg));
    }

    @Test
    public void composeTopClearanceChecksChildScrollSemanticsAndComputesShift() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        FrameLayout composeHost = new FrameLayout(activity);
        final boolean[] canScrollUp = {false};
        final boolean[] canScrollDown = {true};
        View composeContent = new View(activity) {
            @Override
            public boolean canScrollVertically(int direction) {
                return direction < 0 ? canScrollUp[0] : canScrollDown[0];
            }
        };
        composeHost.addView(composeContent);

        assertTrue(OverlayGlassController.isComposeListAtTop(composeHost));
        assertEquals(208f, OverlayGlassController.computeComposeTopTarget(true, 200f, 0f, 8f), 0.01f);

        canScrollUp[0] = true;
        assertFalse(OverlayGlassController.isComposeListAtTop(composeHost));
        assertEquals(0f, OverlayGlassController.computeComposeTopTarget(false, 200f, 0f, 8f), 0.01f);

        // Short conversation that fits completely (cannot scroll either way) stays put.
        canScrollUp[0] = false;
        canScrollDown[0] = false;
        assertFalse(OverlayGlassController.isComposeListAtTop(composeHost));
    }

    @Test
    public void directShareButtonOnlyStyledInsideDmThreadNotReelsViewer() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        final int threadId = 1001;
        final int clipsId = 1002;

        FrameLayout threadRoot = new FrameLayout(activity);
        threadRoot.setId(threadId);
        View dmForwardBtn = new View(activity);
        threadRoot.addView(dmForwardBtn);

        FrameLayout clipsInsideActivity = new FrameLayout(activity);
        clipsInsideActivity.setId(clipsId);
        View reelsShareBtn = new View(activity);
        clipsInsideActivity.addView(reelsShareBtn);
        threadRoot.addView(clipsInsideActivity);

        assertTrue(OverlayGlassController.isDirectThreadShareDisc(dmForwardBtn, threadId, clipsId));
        assertFalse(OverlayGlassController.isDirectThreadShareDisc(reelsShareBtn, threadId, clipsId));
    }
}
