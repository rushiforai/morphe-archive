/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.morphe.extension.youtube.patches.ForceAnimationsPatch.AnimationsMode;

public class ForceAnimationsFloatingMenuTest {
    @Test
    public void floatingMenusAnimateOnlyWhenTheAnimationsAreAlwaysOnAndTheSystemAllowsAnimators() {
        assertTrue(ForceAnimationsPatch.animatesFloatingMenus(AnimationsMode.ALWAYS_ON, true));

        // The reduced motion setting of the system wins over the setting of the app.
        assertFalse(ForceAnimationsPatch.animatesFloatingMenus(AnimationsMode.ALWAYS_ON, false));
    }

    @Test
    public void floatingMenusStayAsTheAppMadeThemWithDefaultOrAlwaysOffAnimations() {
        assertFalse(ForceAnimationsPatch.animatesFloatingMenus(AnimationsMode.DEFAULT, true));
        assertFalse(ForceAnimationsPatch.animatesFloatingMenus(AnimationsMode.ALWAYS_OFF, true));
        assertFalse(ForceAnimationsPatch.animatesFloatingMenus(AnimationsMode.DEFAULT, false));
        assertFalse(ForceAnimationsPatch.animatesFloatingMenus(AnimationsMode.ALWAYS_OFF, false));
    }
}
