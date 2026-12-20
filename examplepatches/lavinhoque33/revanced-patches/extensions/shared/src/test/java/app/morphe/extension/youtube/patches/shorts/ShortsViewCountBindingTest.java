/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.shorts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ShortsViewCountBindingTest {
    private static final int FOOTER_A = 11;
    private static final int FOOTER_B = 22;

    @Test
    public void pageIsOfTheOpenShortOnceShownInFull() {
        ShortsViewCountBinding binding = new ShortsViewCountBinding();

        assertNull(binding.update("open000001", false, FOOTER_A));
        assertEquals("open000001", binding.update("open000001", true, FOOTER_A));
    }

    @Test
    public void pageKeepsItsShortWhileScrolledAwayWithTheSameFooter() {
        ShortsViewCountBinding binding = new ShortsViewCountBinding();
        binding.update("open000001", true, FOOTER_A);

        // The next Short is open now, but this page is on its way out.
        assertEquals("open000001", binding.update("open000002", false, FOOTER_A));
    }

    @Test
    public void pageForgetsItsShortWhenTheFooterShowsAnotherShort() {
        ShortsViewCountBinding binding = new ShortsViewCountBinding();
        binding.update("open000001", true, FOOTER_A);

        // The player reused the page for a Short that is not open yet: it must not show the old count.
        assertNull(binding.update("open000003", false, FOOTER_B));
        assertNull(binding.update("open000003", false, FOOTER_B));
    }

    @Test
    public void pageTakesTheOpenShortWhenShownInFullAfterBeingReused() {
        ShortsViewCountBinding binding = new ShortsViewCountBinding();
        binding.update("open000001", true, FOOTER_A);
        binding.update("open000003", false, FOOTER_B);

        assertEquals("open000003", binding.update("open000003", true, FOOTER_B));
    }

    @Test
    public void unknownOpenShortKeepsThePageUnchanged() {
        ShortsViewCountBinding binding = new ShortsViewCountBinding();
        binding.update("open000001", true, FOOTER_A);

        // Such as a page shown in full that is not a video, whose footer is another one.
        assertEquals("open000001", binding.update(null, true, FOOTER_A));
        assertNull(binding.update(null, true, FOOTER_B));
    }

    @Test
    public void resetForgetsTheShort() {
        ShortsViewCountBinding binding = new ShortsViewCountBinding();
        binding.update("open000001", true, FOOTER_A);

        binding.reset();

        assertNull(binding.update(null, false, FOOTER_A));
    }

    @Test
    public void pageIsShownInFullOnlyWhenNearlyAllOfItIsInView() {
        assertTrue(ShortsViewCountBinding.isShownInFull(1080, 2400, 1080, 2400));
        assertTrue(ShortsViewCountBinding.isShownInFull(1080, 2300, 1080, 2400));
        // Scrolled by a part of a page.
        assertFalse(ShortsViewCountBinding.isShownInFull(1080, 1700, 1080, 2400));
        assertFalse(ShortsViewCountBinding.isShownInFull(0, 0, 1080, 2400));
        // Not laid out yet.
        assertFalse(ShortsViewCountBinding.isShownInFull(0, 0, 0, 0));
    }
}
