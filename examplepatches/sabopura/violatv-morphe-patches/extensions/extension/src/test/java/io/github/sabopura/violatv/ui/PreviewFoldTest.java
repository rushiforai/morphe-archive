package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.view.MotionEvent;

import org.junit.Test;

/**
 * A preview pinned over a page folds in step with the scroll without relayouting, and lets touches below its folded
 * edge reach the rows underneath (QA 1.1.0, DESIGN-1, Q22-1).
 */
public class PreviewFoldTest {
    private HomePreview preview() {
        Resources resources = mock(Resources.class);
        DisplayMetrics metrics = new DisplayMetrics();
        metrics.density = 2f;
        when(resources.getDisplayMetrics()).thenReturn(metrics);
        when(resources.getConfiguration()).thenReturn(new Configuration());
        Context context = mock(Context.class);
        when(context.getResources()).thenReturn(resources);
        when(context.getApplicationInfo()).thenReturn(new ApplicationInfo());
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        HomePreview preview = spy(new HomePreview(context, Palette.of(context), TwitchStyle.of(context), false, true));
        doReturn(resources).when(preview).getResources();
        return preview;
    }

    @Test
    public void itFoldsInStepWithScrollWithoutRequestingLayout() {
        HomePreview preview = preview();
        // Before measure (open == 0), scrolling is safe and does nothing.
        preview.foldFor(40);
        assertEquals(0, preview.shownHeight());

        preview.onMeasure(0, 0);
        int open = (188 + 32) * 2;
        int travel = Math.round(open * (1 - PreviewFrame.FOLDED));
        assertEquals(open, preview.open());
        assertEquals(travel, preview.foldsBy());
        assertEquals(open, preview.shownHeight());
        assertEquals(0, preview.passedUnder(0));

        // Halfway through folding: shown height shrinks by the exact scroll distance, nothing has passed under yet.
        int half = travel / 2;
        preview.foldFor(half);
        assertEquals(open - half, preview.shownHeight());
        assertEquals(0, preview.passedUnder(half));
        verify(preview, times(1)).invalidate();
        verify(preview, never()).requestLayout();

        // Scrolled past the fold travel: clamps to folded height, further scroll does not invalidate again.
        preview.foldFor(travel + 40);
        assertEquals(open - travel, preview.shownHeight());
        assertEquals(40, preview.passedUnder(travel + 40));
        verify(preview, times(2)).invalidate();
        preview.foldFor(travel + 120);
        assertEquals(open - travel, preview.shownHeight());
        assertEquals(120, preview.passedUnder(travel + 120));
        verify(preview, times(2)).invalidate();

        // Touches on the visible folded preview are absorbed; touches below pass through to the scrolled rows.
        int shown = preview.shownHeight();
        MotionEvent onPreview = mock(MotionEvent.class);
        when(onPreview.getY()).thenReturn((float) (shown - 1));
        MotionEvent belowPreview = mock(MotionEvent.class);
        when(belowPreview.getY()).thenReturn((float) shown);
        assertTrue(preview.onTouchEvent(onPreview));
        assertFalse(preview.onTouchEvent(belowPreview));
        assertFalse(preview.onTouchEvent(null));

        // Back to top (and overscroll below 0): opens back to full height without relayouting.
        preview.foldFor(-10);
        assertEquals(open, preview.shownHeight());
        assertEquals(0, preview.passedUnder(0));
        verify(preview, times(3)).invalidate();
        verify(preview, never()).requestLayout();
    }
}
