package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Field;

import org.junit.Test;

/** The lists of words kept in the settings (one entry per line, trimmed, without blanks or repeats), and the checks. */
public class SettingsListsTest {
    @Test
    public void linesBecomeEntries() {
        assertArrayEquals(new String[] {"spoiler", "ネタバレ"}, Settings.split("  spoiler \n\n ネタバレ\nspoiler\n"));
        assertArrayEquals(new String[0], Settings.split(null));
        assertArrayEquals(new String[0], Settings.split(" \n "));
    }

    @Test
    public void storedListsAreReadAndMissingOnesAreEmpty() {
        SharedPreferences stored = mock(SharedPreferences.class);
        when(stored.getString(anyString(), anyString())).thenAnswer(call -> call.getArgument(1));
        when(stored.getString(Features.LIST_KEYS[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS], "")).thenReturn("a\nb");
        String[][] lists = Settings.readLists(stored);
        assertEquals(Features.LIST_COUNT, lists.length);
        assertArrayEquals(new String[] {"a", "b"}, lists[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS]);
        assertArrayEquals(new String[0], lists[Features.LIST_CHAT_FILTERS_HIGHLIGHT_USERS]);
    }

    @Test
    public void storedChecksAreReadAndATickIsSavedAndSeenAtOnce() throws ReflectiveOperationException {
        SharedPreferences stored = mock(SharedPreferences.class);
        when(stored.getBoolean(anyString(), anyBoolean())).thenAnswer(call -> call.getArgument(1));
        when(stored.getBoolean(Features.CHECK_KEYS[Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE], false)).thenReturn(true);
        boolean[] checks = Settings.readChecks(stored);
        assertEquals(Features.CHECK_COUNT, checks.length);
        assertTrue(checks[Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE]);
        assertTrue(checks[Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP]);
        Field preferences = Settings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        Object before = preferences.get(null);
        SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class);
        when(editor.putBoolean(anyString(), anyBoolean())).thenReturn(editor);
        when(stored.edit()).thenReturn(editor);
        preferences.set(null, stored);
        try {
            Settings.tick(mock(Context.class), Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP, false);
            verify(editor).putBoolean(Features.CHECK_KEYS[Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP], false);
            assertFalse(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        } finally {
            preferences.set(null, before);
            Switches.reset();
        }
    }
}
