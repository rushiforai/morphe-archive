/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.Window;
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

    public static final class FailingWindowActivity extends Activity {
        @Override public Window getWindow() {
            throw new IllegalStateException("Synthetic unavailable window");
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
    public void resumeHookDoesNotPropagateAnUnavailableWindow() {
        VoiceModeAccessibility.attachToActivity(null);
        VoiceModeAccessibility.attachToActivity(new FailingWindowActivity());
    }

    @Test
    public void resumeHookEnhancesAnExistingDecorTree() {
        FakeVoiceBoardView voiceBoard = new FakeVoiceBoardView(activity);
        View button = new View(activity);
        button.setClickable(true);
        voiceBoard.addView(button);
        activity.setContentView(voiceBoard);
        voiceBoard.layout(0, 0, 300, 120);
        button.layout(0, 0, 24, 24);

        VoiceModeAccessibility.attachToActivity(activity);

        assertNotNull(button.getContentDescription());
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

    @Test
    public void talkBackActionClickActivatesTouchOnlyAndParentHandledVoiceModeSwitchers() {
        // Case 1: Custom OnTouchListener-only VoiceBoard switcher (zero OnClickListener) — Issue #270
        FakeVoiceBoardView voiceBoard = new FakeVoiceBoardView(activity);
        View touchOnlySwitch = new View(activity);
        touchOnlySwitch.setClickable(true);
        final boolean[] touchUpReceived = new boolean[] { false };
        touchOnlySwitch.setOnTouchListener((v, ev) -> {
            if (ev.getAction() == android.view.MotionEvent.ACTION_UP) {
                touchUpReceived[0] = true;
            }
            return true;
        });
        voiceBoard.addView(touchOnlySwitch);
        voiceBoard.layout(0, 0, 300, 120);
        touchOnlySwitch.layout(0, 0, 24, 24);

        VoiceModeAccessibility.enhanceTree(voiceBoard);
        assertTrue(
                "TalkBack ACTION_CLICK must dispatch synthetic tap to touch-only Zalo voice switch",
                touchOnlySwitch.performAccessibilityAction(
                        android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, null));
        assertTrue("Expected ACTION_UP touch event to fire on custom voice switcher", touchUpReceived[0]);

        // Case 2: Child icon with no listener inside clickable parent tab
        FrameLayout parentTab = new FrameLayout(activity);
        final boolean[] parentClicked = new boolean[] { false };
        parentTab.setOnClickListener(v -> parentClicked[0] = true);
        View iconChild = new View(activity);
        iconChild.setClickable(true);
        parentTab.addView(iconChild);
        voiceBoard.addView(parentTab);
        parentTab.layout(40, 0, 120, 48);
        iconChild.layout(0, 0, 24, 24);

        VoiceModeAccessibility.enhanceTree(voiceBoard);
        assertTrue(
                "TalkBack ACTION_CLICK on child icon must activate clickable parent tab",
                iconChild.performAccessibilityAction(
                        android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, null));
        assertTrue("Expected parent OnClickListener to fire", parentClicked[0]);
    }

    public static final class VoiceRecordSwitchModeView extends View {
        float slider;
        boolean dragging;
        int taps;
        public VoiceRecordSwitchModeView(Context context) { super(context); }
        public int getMSliderWidth() { return getWidth() / 2; }
        public float getMSliderX() { return slider; }
        public boolean getMIsDragging() { return dragging; }
        @Override public boolean onTouchEvent(android.view.MotionEvent event) {
            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                taps++;
                if (event.getX() < getMSliderWidth()) slider = 0;
                if (event.getX() > getMSliderWidth()) slider = getMSliderWidth();
            }
            return true;
        }
    }

    @Test public void customSwitchTargetsOppositeSegmentWithoutParentClicks() {
        FrameLayout parent = new FrameLayout(activity);
        parent.setOnClickListener(v -> { throw new AssertionError("Unexpected parent click"); });
        VoiceRecordSwitchModeView control = new VoiceRecordSwitchModeView(activity);
        parent.addView(control);
        parent.layout(0, 0, 320, 120);
        control.layout(0, 0, 240, 80);
        VoiceModeAccessibility.enhanceTree(parent);
        int click = android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK;
        assertTrue(control.performAccessibilityAction(click, null));
        assertEquals(120f, control.slider, 0f);
        assertTrue(control.performAccessibilityAction(click, null));
        assertEquals(0f, control.slider, 0f);
        control.slider = 60f;
        assertFalse(control.performAccessibilityAction(click, null));
        control.slider = 0f;
        control.dragging = true;
        assertFalse(control.performAccessibilityAction(click, null));
        control.dragging = false;
        control.setEnabled(false);
        assertFalse(control.performAccessibilityAction(click, null));
        assertEquals(2, control.taps);
    }
}
