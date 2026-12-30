package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FullscreenSystemBarsHelperTest {
    @Test
    public void forcesHidingOnlyWhenEnabled() {
        assertFalse(FullscreenSystemBarsHelper.shouldHideSystemBars(false, false));
        assertTrue(FullscreenSystemBarsHelper.shouldHideSystemBars(true, false));
        assertTrue(FullscreenSystemBarsHelper.shouldHideSystemBars(false, true));
        assertTrue(FullscreenSystemBarsHelper.shouldHideSystemBars(true, true));
    }

    @Test
    public void usesTransientSwipeBehaviorWhenEnabled() {
        assertEquals(1, FullscreenSystemBarsHelper.resolveSystemBarsBehavior(1, false));
        assertEquals(
                FullscreenSystemBarsHelper.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE,
                FullscreenSystemBarsHelper.resolveSystemBarsBehavior(1, true)
        );
    }

    @Test
    public void actionConfirmDialogMatchesOnlyPositiveActions() {
        assertTrue(ActionConfirmDialog.isPositiveLikeAction("Favorite"));
        assertFalse(ActionConfirmDialog.isPositiveLikeAction("Unfavorite"));
        assertFalse(ActionConfirmDialog.isPositiveLikeAction("Reply"));
        assertFalse(ActionConfirmDialog.isPositiveLikeAction(null));

        assertTrue(ActionConfirmDialog.isPositiveFollowState("Follow"));
        assertTrue(ActionConfirmDialog.isPositiveFollowState("FollowBack"));
        assertTrue(ActionConfirmDialog.isPositiveFollowState("FollowAll"));
        assertFalse(ActionConfirmDialog.isPositiveFollowState("Following"));
        assertFalse(ActionConfirmDialog.isPositiveFollowState("Pending"));
        assertFalse(ActionConfirmDialog.isPositiveFollowState("Blocked"));
        assertFalse(ActionConfirmDialog.isPositiveFollowState("UnfollowAll"));
        assertFalse(ActionConfirmDialog.isPositiveFollowState(null));
    }
}
