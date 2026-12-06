/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.shared.patches.glassmenus;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Outline;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewOutlineProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class ContentClipTest {
    private static final float RADIUS = 36f;

    private static boolean isWanted(GlassSurface.Shape shape, Rect panel, float radius, boolean roundBottom) {
        return ContentClip.isWanted(shape, panel, 577, 284, radius, roundBottom);
    }

    @Test
    public void aRoundedPanelThatFillsItsViewClipsTheSquareFillsOfItsRows() {
        Rect panel = new Rect(0, 0, 577, 284);

        assertTrue(isWanted(GlassSurface.Shape.POPUP, panel, RADIUS, true));
        assertTrue(isWanted(GlassSurface.Shape.ROUNDED, panel, RADIUS, true));
        assertTrue(isWanted(GlassSurface.Shape.BOTTOM_SHEET, panel, RADIUS, true));
    }

    @Test
    public void aViewThatShowsMoreThanThePanelIsNeverClippedToIt() {
        // A clip to the panel would cut off whatever else the view draws around it.
        assertFalse(isWanted(GlassSurface.Shape.POPUP, new Rect(0, 40, 577, 284), RADIUS, true));
        assertFalse(isWanted(GlassSurface.Shape.POPUP, new Rect(12, 0, 577, 284), RADIUS, true));
        assertFalse(isWanted(GlassSurface.Shape.POPUP, new Rect(0, 0, 577, 250), RADIUS, true));
        assertFalse(isWanted(GlassSurface.Shape.POPUP, new Rect(), RADIUS, true));
    }

    @Test
    public void onlyAPanelWithFourRoundCornersCanBeClippedByItsView() {
        Rect panel = new Rect(0, 0, 577, 284);

        // A sheet at the bottom of the screen has square bottom corners, an outline that Android 12 cannot clip to.
        assertFalse(isWanted(GlassSurface.Shape.BOTTOM_SHEET, panel, RADIUS, false));
        assertFalse(isWanted(GlassSurface.Shape.POPUP, panel, 0f, true));
    }

    @Test
    public void panelsThatOwnTheirOutlineOrAreNotMenusOfTheirOwnAreLeftAlone() {
        Rect panel = new Rect(0, 0, 577, 284);

        assertFalse(isWanted(GlassSurface.Shape.WINDOW_PANEL, panel, RADIUS, true));
        assertFalse(isWanted(GlassSurface.Shape.LANDSCAPE_PLAYER, panel, RADIUS, true));
        assertFalse(isWanted(GlassSurface.Shape.SNACKBAR, panel, RADIUS, true));
        assertFalse(isWanted(GlassSurface.Shape.PLAYLIST_LIST, panel, RADIUS, true));
        assertFalse(isWanted(GlassSurface.Shape.FLAT, panel, RADIUS, true));
    }

    @Test
    public void theViewClipsOnlyWhileTheGlassIsOnAndThenIsAsItWas() {
        View view = new View(context());
        ContentClip clip = new ContentClip(view);
        assertFalse(view.getClipToOutline());

        clip.update(true);
        assertTrue(view.getClipToOutline());

        clip.update(false);
        assertFalse(view.getClipToOutline());

        clip.update(true);
        clip.release();
        assertFalse(view.getClipToOutline());
    }

    @Test
    public void aViewThatClipsToAnOutlineOfItsOwnKeepsItsClip() {
        View clipping = new View(context());
        clipping.setClipToOutline(true);
        ContentClip clip = new ContentClip(clipping);
        clip.update(true);
        clip.update(false);
        assertTrue("the stock clip stays", clipping.getClipToOutline());

        View ownOutline = new View(context());
        ownOutline.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, 10, 10);
            }
        });
        new ContentClip(ownOutline).update(true);
        assertFalse("an outline of its own is not replaced", ownOutline.getClipToOutline());
    }

    private static Context context() {
        return RuntimeEnvironment.getApplication();
    }
}
