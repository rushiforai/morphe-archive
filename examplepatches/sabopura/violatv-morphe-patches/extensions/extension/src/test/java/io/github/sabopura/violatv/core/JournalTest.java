package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

/** ViolaTV's log: kept across starts, the newest lines only, with no address's query in it. */
public class JournalTest {
    @org.junit.Before
    @After
    public void forget() throws ReflectiveOperationException {
        Journal.clear();
        Field store = Journal.class.getDeclaredField("store");
        store.setAccessible(true);
        store.set(null, null);
    }

    @Test
    public void linesAreKeptAcrossStartsAndTheOldestGoFirst() {
        MemoryPreferences stored = new MemoryPreferences();
        stored.values.put(Journal.LINES, "11-26 20:00:00 started; 69 features patched\n");
        Context context = mock(Context.class);
        when(context.getSharedPreferences(eq(Journal.FILE), anyInt())).thenReturn(stored);
        Journal.attach(context);
        Journal.info("started");
        Journal.warn("the app closed right after starting");
        Journal.error("danmaku.chat failed", new IllegalStateException("no player"));
        List<String> lines = Journal.lines();
        assertEquals(4, lines.size());
        assertTrue(lines.get(0).endsWith("69 features patched"));
        assertTrue(lines.get(3).contains("danmaku.chat failed: java.lang.IllegalStateException: no player at "));
        assertTrue(((String) stored.values.get(Journal.LINES)).contains("no player"));
        for (int i = 0; i < Journal.KEEP + 5; i++) Journal.info("line " + i);
        assertEquals(Journal.KEEP, Journal.lines().size());
        assertTrue(Journal.lines().get(Journal.KEEP - 1).endsWith("line " + (Journal.KEEP + 4)));
        Journal.clear();
        assertTrue(Journal.lines().isEmpty());
        assertFalse(stored.values.containsKey(Journal.LINES));
    }

    @Test
    public void aCrashIsWrittenAtOnce() {
        SharedPreferences stored = mock(SharedPreferences.class);
        SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class, org.mockito.Mockito.RETURNS_SELF);
        when(stored.getString(eq(Journal.LINES), any())).thenReturn("");
        when(stored.edit()).thenReturn(editor);
        Context context = mock(Context.class);
        when(context.getSharedPreferences(eq(Journal.FILE), anyInt())).thenReturn(stored);
        Journal.attach(context);
        Journal.crash("main", new IllegalStateException("no view"));
        assertTrue(Journal.lines().get(0).contains(" crash in main: java.lang.IllegalStateException: no view at "));
        verify(editor).commit();
        verify(editor, never()).apply();
    }

    @Test
    public void aLineHoldsNoQueryAndAnErrorWithoutAMessageStillReads() {
        assertEquals("fetch https://usher.ttvnw.net/api/channel/hls/x.m3u8?… failed",
                Journal.clean("fetch https://usher.ttvnw.net/api/channel/hls/x.m3u8?token=secret&sig=1 failed"));
        assertEquals("one two", Journal.clean("one\ntwo"));
        Throwable bare = new NullPointerException();
        bare.setStackTrace(new StackTraceElement[0]);
        assertEquals("java.lang.NullPointerException", Journal.summary(bare));
        // Before the app's start hands over a context, lines are kept in memory only.
        Journal.info("early");
        assertTrue(Journal.lines().get(0).endsWith("early"));
    }
}
