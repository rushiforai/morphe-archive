package dev.jason.gboardpatches.extension.clipboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import dev.jason.gboardpatches.extension.clipboard.header.GboardClipboardHeaderActions;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk = 33) @ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardClipboardHeaderTapTest {
    private static final String SEARCH = "Search clipboard history", SELECT = "Select all";
    private final Object keyboard = new Object();
    private final Harness harness = new Harness();
    private Activity activity;
    private FrameLayout inputArea, header;
    private LinearLayout icons;
    private View anchor, recycler;

    @Before public void setUp() {
        activity = Robolectric.buildActivity(Activity.class).setup().get();
        inputArea = new FrameLayout(activity);
        inputArea.setId(android.R.id.inputArea);
        header = new FrameLayout(activity); icons = new LinearLayout(activity);
        View hideButton = new View(activity);
        hideButton.setClickable(true);
        anchor = new View(activity); icons.addView(anchor); recycler = new View(activity);
        header.addView(hideButton); header.addView(icons); header.addView(recycler);
        inputArea.addView(header); activity.setContentView(inputArea);
        GboardClipboardHeaderActions.attach(keyboard, header, icons, anchor, null, recycler, harness, harness);
        layout();
    }

    @After public void tearDown() {
        GboardClipboardInlineSearch.dismiss(header);
        GboardClipboardHeaderActions.close(keyboard);
        activity.finish();
    }

    @Test public void searchTapOpensInlineClipboardSearchInsideKeyboard() {
        ImageButton search = button(SEARCH);
        assertNotNull("search button must be attached to the header", search);
        assertEquals(View.VISIBLE, search.getVisibility());
        tap(search);
        assertTrue("tapping search must open the in-keyboard search overlay", GboardClipboardInlineSearch.isShowing(header));
        assertNull("tapping search must not open a separate activity", Shadows.shadowOf(activity).getNextStartedActivity());
    }

    @Test public void searchTapStillWorksAfterSelectAllButtonWasCreatedThenHidden() {
        GboardClipboardHeaderActions.stateChanged(keyboard, true);
        layout();
        ImageButton select = button(SELECT);
        assertNotNull(select);
        assertEquals(View.VISIBLE, select.getVisibility());
        GboardClipboardHeaderActions.stateChanged(keyboard, false);
        layout();
        assertEquals(View.GONE, select.getVisibility());
        ImageButton search = button(SEARCH);
        assertNotNull(search);
        tap(search);
        assertTrue("hiding the select-all button during the tap must not cancel the search click",
                GboardClipboardInlineSearch.isShowing(header));
    }

    @Test public void inlineSearchOverlayUsesThePanelSharedByHeaderRowAndList() {
        FrameLayout panel = new FrameLayout(activity);
        FrameLayout headerRow = new FrameLayout(activity);
        View list = new View(activity);
        panel.addView(headerRow); panel.addView(list);
        assertSame(panel, GboardClipboardInlineSearch.findPanelContainer(headerRow, list));
    }

    @Test public void selectAllTapInvokesSelection() {
        GboardClipboardHeaderActions.stateChanged(keyboard, true);
        layout();
        ImageButton select = button(SELECT);
        assertNotNull(select);
        tap(select);
        assertEquals(1, harness.selectAllCalls);
        assertNull(Shadows.shadowOf(activity).getNextStartedActivity());
    }

    private ImageButton button(String description) {
        for (int i = 0; i < icons.getChildCount(); i++) {
            View child = icons.getChildAt(i);
            if (child instanceof ImageButton && description.contentEquals(child.getContentDescription())) return (ImageButton) child;
        }
        return null;
    }

    private void tap(View view) {
        Rect b = new Rect(0, 0, view.getWidth(), view.getHeight());
        header.offsetDescendantRectToMyCoords(view, b);
        assertTrue(b.width() > 0 && b.height() > 0);
        assertTrue(touch(MotionEvent.ACTION_DOWN, b.centerX(), b.centerY()));
        assertTrue(touch(MotionEvent.ACTION_UP, b.centerX(), b.centerY()));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private boolean touch(int action, float x, float y) {
        long time = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(time, time, action, x, y, 0);
        try { return GboardClipboardSelectAllRuntime.interceptTouch(header, event); } finally { event.recycle(); }
    }

    private void layout() {
        header.measure(View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(144, View.MeasureSpec.EXACTLY));
        header.layout(0, 0, 600, 144);
    }

    private final class Harness implements GboardClipboardHeaderActions.Access, GboardClipboardHeaderActions.Selection {
        int selectAllCalls;
        @Override public boolean isCurrent(Object owner, View header) { return owner == keyboard; }
        @Override public GboardClipboardHeaderActions.Settings settings(Context context) {
            return new GboardClipboardHeaderActions.Settings(SELECT, "No clips", false, true, SEARCH);
        }
        @Override public void report(Throwable failure) { throw new AssertionError("unexpected failure", failure); }
        @Override public boolean hasSelectableItems(Object owner, boolean excludePinned) { return true; }
        @Override public void selectAll(Object owner, boolean excludePinned) { selectAllCalls++; }
    }
}
