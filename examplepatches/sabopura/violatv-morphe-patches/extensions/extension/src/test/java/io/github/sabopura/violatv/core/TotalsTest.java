package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Field;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** The counts of what ViolaTV stopped: one more for each, kept in their own file, and shown as one line. */
public class TotalsTest {
    private final Context context = mock(Context.class);
    private final SharedPreferences stored = mock(SharedPreferences.class);
    private final SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class, RETURNS_SELF);

    @Before
    public void start() {
        when(context.getSharedPreferences(Totals.FILE, Context.MODE_PRIVATE)).thenReturn(stored);
        when(stored.edit()).thenReturn(editor);
        appContext(context);
    }

    @After
    public void stop() {
        appContext(null);
    }

    private static void appContext(Context context) {
        try {
            Field field = App.class.getDeclaredField("context");
            field.setAccessible(true);
            field.set(null, context);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    private void counts(long skipped, long covered, long requests, long reports) {
        when(stored.getLong("ads_skipped", 0)).thenReturn(skipped);
        when(stored.getLong("ads_covered", 0)).thenReturn(covered);
        when(stored.getLong("ad_requests", 0)).thenReturn(requests);
        when(stored.getLong("reports", 0)).thenReturn(reports);
    }

    @Test
    public void addingCountsOneMoreOfThatKindInTheTotalsFile() {
        counts(4, 0, 0, 0);
        Totals.add(Totals.ADS_SKIPPED);
        verify(editor).putLong("ads_skipped", 5);
        verify(editor).apply();
        Totals.add(Totals.REPORTS);
        verify(editor).putLong("reports", 1);
    }

    @Test
    public void beforeTheAppStartsNothingIsCounted() {
        appContext(null);
        Totals.add(Totals.AD_REQUESTS);
        verify(editor, never()).putLong(anyString(), anyLong());
    }

    @Test
    public void aCountThatCantBeWrittenIsLostWithoutStoppingTheFeature() {
        when(context.getSharedPreferences(anyString(), anyInt())).thenThrow(new IllegalStateException("locked"));
        Totals.add(Totals.ADS_COVERED);
        doReturn(stored).when(context).getSharedPreferences(anyString(), anyInt());
        when(stored.edit()).thenThrow(new IllegalStateException("full"));
        Totals.add(Totals.ADS_COVERED);
    }

    @Test
    public void aCountIsReadFromTheTotalsFile() {
        counts(0, 7, 0, 0);
        assertEquals(7, Totals.get(context, Totals.ADS_COVERED));
        assertEquals(0, Totals.get(context, Totals.ADS_SKIPPED));
    }

    @Test
    public void nothingStoppedYetShowsNoLine() {
        counts(0, 0, 0, 0);
        assertNull(Totals.line(context, false));
        assertNull(Totals.line(context, true));
    }

    @Test
    public void theLineNamesOnlyTheCountsAboveZero() {
        counts(3, 0, 12, 1);
        assertEquals("Ad breaks skipped 3 · Ad requests stopped 12 · Usage reports not sent 1", Totals.line(context, false));
        assertEquals("飛ばした広告 3 回、止めた広告の要求 12 件、送らなかった利用状況の報告 1 件", Totals.line(context, true));
        counts(0, 2, 0, 0);
        assertEquals("Ad breaks covered 2", Totals.line(context, false));
        assertEquals("隠した広告 2 回", Totals.line(context, true));
    }
}
