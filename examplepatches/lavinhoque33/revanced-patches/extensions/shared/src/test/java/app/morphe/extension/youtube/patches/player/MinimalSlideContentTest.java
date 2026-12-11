/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MinimalSlideContentTest {
    private static final int BAR_HEIGHT = 56;

    private final MinimalSlideContent content = new MinimalSlideContent();

    private Context context;
    private FrameLayout container;
    private LinearLayout controls;
    private View player;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();

        container = new FrameLayout(context);
        controls = new LinearLayout(context);
        controls.setPadding(10, 4, 10, 4);
        container.addView(controls, new FrameLayout.LayoutParams(300, BAR_HEIGHT));
        controls.layout(0, 0, 300, BAR_HEIGHT);

        player = new View(context);
        player.layout(0, 0, 200, 120);
    }

    @Test
    public void fadeIsNoneAtTheStartFullAtTheBarAndHeldBeyondBoth() {
        assertEquals(0f, MinimalSlideContent.fadeFor(900f, 900f, 168f), 0f);
        assertEquals(0.5f, MinimalSlideContent.fadeFor(900f, 534f, 168f), 1e-6f);
        assertEquals(1f, MinimalSlideContent.fadeFor(900f, 168f, 168f), 0f);

        assertEquals(0f, MinimalSlideContent.fadeFor(900f, 1200f, 168f), 0f);
        assertEquals(1f, MinimalSlideContent.fadeFor(900f, 100f, 168f), 0f);
    }

    @Test
    public void aPlayerThatStartsNoTallerThanTheBarHasItsContentsFromTheStart() {
        assertEquals(1f, MinimalSlideContent.fadeFor(168f, 168f, 168f), 0f);
        assertEquals(1f, MinimalSlideContent.fadeFor(100f, 500f, 168f), 0f);
    }

    @Test
    public void theSameHeightFadesTheSameWhicheverWayThePlayerMovesSoAReversalRetracesIt() {
        final int start = 900;
        final int bar = 168;

        final float[] collapsing = new float[start - bar + 1];
        float previous = -1f;
        for (int height = start; height >= bar; height--) {
            collapsing[start - height] = MinimalSlideContent.fadeFor(start, height, bar);
            assertTrue(collapsing[start - height] >= previous);
            previous = collapsing[start - height];
        }

        previous = 2f;
        for (int height = bar; height <= start; height++) {
            final float expanding = MinimalSlideContent.fadeFor(start, height, bar);
            assertEquals(collapsing[start - height], expanding, 0f);
            assertTrue(expanding <= previous);
            previous = expanding;
        }
    }

    @Test
    public void type1FadesFromTheVideoGettingNarrowerAndType2FromTheExpandedHeight() {
        assertEquals(324f, MinimalSlideContent.fadeStartHeight(false, 800, 576), 0f);
        assertEquals(324f, MinimalSlideContent.fadeStartHeight(false, 0, 576), 0f);

        assertEquals(800f, MinimalSlideContent.fadeStartHeight(true, 800, 576), 0f);
        assertEquals(324f, MinimalSlideContent.fadeStartHeight(true, 0, 576), 0f);
    }

    @Test
    public void type1ControlsEndWhereThePlayerEndsAndTheirTextBeginsWhereTheVideoEnds() {
        final int playerLeft = 24;
        final int playerWidth = 1000;
        final int videoWidth = 420;
        final int textStart = 110;

        final int width = MinimalSlideContent.controlsWidth(false, playerWidth, videoWidth, textStart);
        final float translation = MinimalSlideContent.translationX(false, playerLeft, playerWidth, 0, width);

        assertEquals(690, width);
        assertEquals(playerLeft + playerWidth, width + translation, 0f);
        assertEquals(playerLeft + videoWidth, translation + textStart, 0f);
    }

    @Test
    public void type1ControlsStartAtThePlayerInARightToLeftLayoutWhereTheVideoIsOnTheRight() {
        final int playerLeft = 24;
        final int playerWidth = 1000;
        final int videoWidth = 420;
        final int textStart = 110;

        final int width = MinimalSlideContent.controlsWidth(false, playerWidth, videoWidth, textStart);
        final float translation = MinimalSlideContent.translationX(true, playerLeft, playerWidth, 0, width);

        assertEquals(playerLeft, translation, 0f);
        // The text begins at the end of the controls, which is where the video begins.
        assertEquals(playerLeft + playerWidth - videoWidth, translation + width - textStart, 0f);
    }

    @Test
    public void aVideoNarrowerThanTheTextStartLeavesType1ControlsAtThePlayerWidth() {
        assertEquals(1000, MinimalSlideContent.controlsWidth(false, 1000, 100, 110));
    }

    @Test
    public void type2ControlsCoverTheWholePlayerAndKeepAtLeastTheBarHeight() {
        assertEquals(1000, MinimalSlideContent.controlsWidth(true, 1000, 420, 110));
        assertEquals(900, MinimalSlideContent.controlsHeight(true, 900, 168));
        assertEquals(168, MinimalSlideContent.controlsHeight(true, 100, 168));

        assertEquals(168, MinimalSlideContent.controlsHeight(false, 900, 168));
    }

    @Test
    public void controlsAreCenteredInThePlayer() {
        assertEquals(62f, MinimalSlideContent.translationY(40f, 120, 56, 10), 0f);
        assertEquals(0f, MinimalSlideContent.translationY(0f, 120, 120, 0), 0f);
    }

    @Test
    public void settleGoesOnFromTheDragAlphaFlatUntilTheVideoIsNarrowAndEndsAtFull() {
        for (float from : new float[]{0f, 0.35f, 0.8f, 1f}) {
            assertEquals(from, MinimalSlideContent.settleAlpha(from, 0f), 0f);
            assertEquals(from, MinimalSlideContent.settleAlpha(from, 0.4f), 1e-6f);
            assertEquals(1f, MinimalSlideContent.settleAlpha(from, 1f), 1e-6f);

            float previous = MinimalSlideContent.settleAlpha(from, 0f);
            for (int step = 1; step <= 20; step++) {
                final float alpha = MinimalSlideContent.settleAlpha(from, step / 20f);
                assertTrue(alpha >= previous);
                previous = alpha;
            }
        }
    }

    @Test
    public void aSettleWithoutADragFadesInAsTheBarAlwaysDid() {
        for (int step = 0; step <= 20; step++) {
            final float fraction = step / 20f;

            assertEquals(Math.max(0f, (fraction - 0.4f) / 0.6f), MinimalSlideContent.settleAlpha(0f, fraction),
                    1e-6f);
        }
    }

    @Test
    public void onlyTheFirstFrameOfASlideSetsTheContentsUp() {
        assertFalse(content.isShown());

        assertTrue(content.show());
        assertFalse(content.show());
        assertTrue(content.isShown());
    }

    @Test
    public void theAlphaStaysBetweenNoneAndFull() {
        content.setAlpha(1.5f);
        assertEquals(1f, content.getAlpha(), 0f);

        content.setAlpha(-0.5f);
        assertEquals(0f, content.getAlpha(), 0f);
    }

    @Test
    public void placingResizesTheControlsOntoThePlayerAndResettingGivesTheBarItsOwnBack() {
        content.show();
        content.place(controls, container, player, 240, 120, BAR_HEIGHT, false);

        assertEquals(240, controls.getLayoutParams().width);
        assertEquals(120, controls.getLayoutParams().height);
        assertEquals(240, controls.getWidth());
        assertEquals(120, controls.getHeight());
        // The extra height is shared above and below the contents of the bar.
        assertEquals(36, controls.getPaddingTop());
        assertEquals(36, controls.getPaddingBottom());
        assertEquals(10, controls.getPaddingLeft());
        assertEquals(-40f, controls.getTranslationX(), 0f);
        assertEquals(0f, controls.getTranslationY(), 0f);

        // The next frame must not take the size of this one as the original.
        content.place(controls, container, player, 260, 130, BAR_HEIGHT, false);
        content.resetPlacement(controls);

        assertBarPlacement();
    }

    @Test
    public void controlsWithoutLayoutParamsAreLeftAlone() {
        LinearLayout detached = new LinearLayout(context);

        content.show();
        content.place(detached, container, player, 240, 120, BAR_HEIGHT, false);

        assertEquals(0f, detached.getTranslationX(), 0f);
        assertEquals(0, detached.getPaddingTop());
    }

    @Test
    public void cancellingHandsBackThePlaceTheControlsAlphaAndTheAlphaYouTubeSetOnTheContainer() {
        container.setAlpha(0f);
        content.rememberNativeAlpha(container);

        content.show();
        content.place(controls, container, player, 240, 120, BAR_HEIGHT, false);
        content.setAlpha(0.6f);
        // Type 2 fades the container, type 1 the controls, and either has to be undone.
        container.setAlpha(0.6f);
        controls.setAlpha(0.4f);

        content.cancel(controls, container);

        assertFalse(content.isShown());
        assertEquals(0f, content.getAlpha(), 0f);
        assertEquals(1f, controls.getAlpha(), 0f);
        assertEquals(0f, container.getAlpha(), 0f);
        assertBarPlacement();
    }

    @Test
    public void aRestingBarShowsItsContainerAndControlsWhateverYouTubeAndTheLastDragLeftThemAs() {
        container.setVisibility(View.GONE);
        container.setAlpha(0f);
        controls.setVisibility(View.GONE);
        controls.setAlpha(0.3f);
        content.show();
        content.place(controls, container, player, 240, 120, BAR_HEIGHT, false);
        content.handOff(controls);
        controls.setTranslationX(-40f);

        assertTrue(content.settleAsBar(controls, container));

        assertEquals(View.VISIBLE, container.getVisibility());
        assertEquals(View.VISIBLE, controls.getVisibility());
        assertEquals(1f, container.getAlpha(), 0f);
        assertEquals(1f, controls.getAlpha(), 0f);
        assertBarPlacement();
    }

    @Test
    public void aBarThatIsAlreadyShownIsLeftAloneSoItsTicksCostNothing() {
        assertFalse(content.settleAsBar(controls, container));
        assertBarPlacement();
    }

    @Test
    public void theNewestAlphaYouTubeSetIsTheOneGivenBack() {
        container.setAlpha(0.2f);
        content.rememberNativeAlpha(container);
        container.setAlpha(0.9f);
        content.rememberNativeAlpha(container);
        container.setAlpha(0.5f);

        content.cancel(controls, container);

        assertEquals(0.9f, container.getAlpha(), 0f);
    }

    @Test
    public void aSlideThatBeginsBeforeYouTubeSetAnAlphaKeepsTheOneItFound() {
        container.setAlpha(0.3f);
        content.rememberNativeAlphaIfUnknown(container);
        container.setAlpha(0.9f);
        content.rememberNativeAlphaIfUnknown(container);

        content.cancel(controls, container);

        assertEquals(0.3f, container.getAlpha(), 0f);
    }

    @Test
    public void cancellingLeavesTheContainerAlphaAloneWhenNothingWasRemembered() {
        container.setAlpha(0.7f);

        content.cancel(controls, container);

        assertEquals(0.7f, container.getAlpha(), 0f);
    }

    @Test
    public void handingOffReturnsTheDragAlphaLeavesItInPlaceAndGivesTheBarItsPlace() {
        content.show();
        content.place(controls, container, player, 240, 120, BAR_HEIGHT, false);
        content.setAlpha(0.7f);
        controls.setAlpha(0.7f);

        assertEquals(0.7f, content.handOff(controls), 0f);

        assertFalse(content.isShown());
        // Nothing jumps: the settle goes on from the alpha the drag left.
        assertEquals(0.7f, controls.getAlpha(), 0f);
        assertBarPlacement();

        // Nothing is left to hand over a second time.
        assertEquals(0f, content.handOff(controls), 0f);
    }

    @Test
    public void aNewLayoutForgetsEverythingOfTheLastOne() {
        container.setAlpha(0.3f);
        content.rememberNativeAlpha(container);
        content.show();
        content.setAlpha(0.8f);

        content.forget();

        assertFalse(content.isShown());
        assertEquals(0f, content.getAlpha(), 0f);

        // The alpha remembered for the old views is gone, and the next slide finds its own.
        container.setAlpha(0.6f);
        content.rememberNativeAlphaIfUnknown(container);
        container.setAlpha(1f);
        content.cancel(controls, container);
        assertEquals(0.6f, container.getAlpha(), 0f);
    }

    private void assertBarPlacement() {
        ViewGroup.LayoutParams params = controls.getLayoutParams();

        assertEquals(300, params.width);
        assertEquals(BAR_HEIGHT, params.height);
        assertEquals(4, controls.getPaddingTop());
        assertEquals(4, controls.getPaddingBottom());
        assertEquals(10, controls.getPaddingLeft());
        assertEquals(10, controls.getPaddingRight());
        assertEquals(0f, controls.getTranslationX(), 0f);
        assertEquals(0f, controls.getTranslationY(), 0f);
    }

    @Test
    public void aBarBehindTheVideoIsBroughtBackOverItButOneAlreadyOverItOrNotFoundIsLeftAlone() {
        assertTrue(MinimalMiniplayerPatch.isBarBehindPlayer(2, 5));
        assertFalse(MinimalMiniplayerPatch.isBarBehindPlayer(5, 2));
        assertFalse(MinimalMiniplayerPatch.isBarBehindPlayer(-1, 2));
        assertFalse(MinimalMiniplayerPatch.isBarBehindPlayer(2, -1));
    }
}
