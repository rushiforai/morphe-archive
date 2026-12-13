/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

/**
 * Regression test for Issue #141: verifies {@link VoiceModeAccessibility#enhanceTree(View)}
 * uses an application-specific tag key ({@code 0x7E4E5A71}, top byte >= 2) rather than
 * {@code android.R.id.hint} ({@code 0x01020005}) which threw
 * {@link IllegalArgumentException} inside {@link View#setTag(int, Object)} when opening Zalo ChatView.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class VoiceModeAccessibilityRobolectricTest {

    /** Simulates Zalo's VoiceBoardView container matched by class simple name. */
    public static final class FakeVoiceBoardView extends FrameLayout {
        public FakeVoiceBoardView(Context context) {
            super(context);
        }
    }

    private ActivityController<Activity> controller;
    private Activity activity;

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).create().start().resume();
        activity = controller.get();
    }

    @After
    public void tearDown() {
        if (controller != null) {
            controller.pause().stop().destroy();
        }
    }

    @Test
    public void enhanceTreeNeverThrowsIllegalArgumentExceptionOnViewSetTag() {
        FakeVoiceBoardView voiceBoard = new FakeVoiceBoardView(activity);
        View tinyButton = new View(activity);
        tinyButton.setClickable(true);
        voiceBoard.addView(tinyButton);
        voiceBoard.layout(0, 0, 300, 120);
        tinyButton.layout(0, 0, 24, 24);

        int enhanced = VoiceModeAccessibility.enhanceTree(voiceBoard);
        assertTrue("Expected unlabeled voice control to be enhanced", enhanced >= 1);
        assertNotNull("Expected TalkBack contentDescription to be set", tinyButton.getContentDescription());

        // Second pass must remain idempotent and never crash.
        VoiceModeAccessibility.enhanceTree(voiceBoard);
    }
}
