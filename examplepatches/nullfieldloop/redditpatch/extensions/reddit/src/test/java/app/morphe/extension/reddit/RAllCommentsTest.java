/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class RAllCommentsTest {

    private static RAllComments.CommentItem c(int depth) {
        RAllComments.CommentItem item = new RAllComments.CommentItem();
        item.depth = depth;
        return item;
    }

    @Test
    public void collapsingHidesDescendantsOnly() {
        List<RAllComments.CommentItem> list = new ArrayList<>();
        list.add(c(0)); // 0 top (collapsed)
        list.add(c(1)); // 1 reply
        list.add(c(2)); // 2 nested reply
        list.add(c(0)); // 3 next top-level
        list.add(c(1)); // 4 its reply
        list.get(0).collapsed = true;
        assertFalse(RAllComments.isHidden(list, 0));
        assertTrue(RAllComments.isHidden(list, 1));
        assertTrue(RAllComments.isHidden(list, 2));
        assertFalse(RAllComments.isHidden(list, 3));
        assertFalse(RAllComments.isHidden(list, 4));
    }

    @Test
    public void nestedCollapseHidesOnlyItsSubtree() {
        List<RAllComments.CommentItem> list = new ArrayList<>();
        list.add(c(0));
        list.add(c(1)); // collapsed
        list.add(c(2));
        list.add(c(1));
        list.get(1).collapsed = true;
        assertFalse(RAllComments.isHidden(list, 1));
        assertTrue(RAllComments.isHidden(list, 2));
        assertFalse(RAllComments.isHidden(list, 3));
    }

    @Test
    public void jumpsBetweenTopLevelComments() {
        //               0  1  2  3  4  5
        int[] depths = {0, 1, 2, 0, 1, 0};
        // From the post header (-1) the first top-level comment is next.
        org.junit.Assert.assertEquals(0, RAllComments.nextTopLevelIndex(depths, -1, true));
        org.junit.Assert.assertEquals(3, RAllComments.nextTopLevelIndex(depths, 0, true));
        org.junit.Assert.assertEquals(3, RAllComments.nextTopLevelIndex(depths, 1, true));
        org.junit.Assert.assertEquals(5, RAllComments.nextTopLevelIndex(depths, 3, true));
        org.junit.Assert.assertEquals(-1, RAllComments.nextTopLevelIndex(depths, 5, true));
        // Backwards.
        org.junit.Assert.assertEquals(3, RAllComments.nextTopLevelIndex(depths, 5, false));
        org.junit.Assert.assertEquals(3, RAllComments.nextTopLevelIndex(depths, 4, false));
        org.junit.Assert.assertEquals(0, RAllComments.nextTopLevelIndex(depths, 3, false));
        org.junit.Assert.assertEquals(-1, RAllComments.nextTopLevelIndex(depths, 0, false));
        org.junit.Assert.assertEquals(-1, RAllComments.nextTopLevelIndex(new int[0], -1, true));
        org.junit.Assert.assertEquals(-1, RAllComments.nextTopLevelIndex(null, 0, true));
    }
}
