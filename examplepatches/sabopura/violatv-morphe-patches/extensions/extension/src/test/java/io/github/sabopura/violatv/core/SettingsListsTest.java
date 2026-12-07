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
        // A line of full-width spaces alone is no word: once kept, every message held it (QA 1.1.0, R2-02).
        assertArrayEquals(new String[] {"ネタバレ"}, Settings.split("　　\n　ネタバレ　"));
    }

    @Test
    public void aLineOfAnyUnicodeSpaceIsNoWord() {
        // The no-break spaces of copied text and phone keyboards turn into a plain space under NFKC, so a line of them
        // alone hid every message with a space; the zero-width ones are invisible on the screen (QA 1.1.0, Q6-V4).
        for (String space : new String[] {" ", " ", " ", " ", " ", " ", " ", "\u0085", "​", "﻿", "⁠"}) {
            assertArrayEquals(space, new String[0], Settings.split(space + space + "\n" + space));
            assertArrayEquals(space, new String[] {"ネタバレ"}, Settings.split(space + "ネタバレ" + space));
            assertTrue(space, Settings.space(space.codePointAt(0)));
        }
        assertFalse(Settings.space('a'));
        assertFalse(Settings.space(0x200D));  // the joiner inside an emoji is no space
        assertEquals("a b c", Settings.oneSpace(" a 　 b \nc​"));
        assertEquals("", Settings.oneSpace(null));
        assertEquals("", Settings.trim(null));
        assertEquals("😀", Settings.trim(" 😀　"));
        assertArrayEquals(new String[] {"a", "b"}, Settings.SPACES.split("a 　b"));
    }

    @Test
    public void aValueStoredAsAnotherTypeReadsAsItsDefault() {
        // Android throws on such a read, and the start's read of the settings stopped there (QA 1.1.0, R3-4).
        MemoryPreferences stored = new MemoryPreferences();
        stored.values.put(Features.KEYS[Features.DANMAKU_CHAT], "yes");
        stored.values.put(Features.CHOICE_KEYS[0], Boolean.TRUE);
        stored.values.put(Features.LIST_KEYS[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS], 7);
        stored.values.put(Features.CHECK_KEYS[0], "no");
        stored.values.put(Settings.PAUSED, "on");
        assertEquals(Features.DEFAULT_ON[Features.DANMAKU_CHAT], Settings.read(stored)[Features.DANMAKU_CHAT]);
        assertEquals(Features.CHOICE_DEFAULT[0], Settings.readChoices(stored)[0]);
        assertArrayEquals(new String[0], Settings.readLists(stored)[Features.LIST_CHAT_FILTERS_HIDDEN_WORDS]);
        assertEquals(Features.CHECK_DEFAULT[0], Settings.readChecks(stored)[0]);
        assertFalse(Settings.bool(stored, Settings.PAUSED, false));
    }

    @Test
    public void theStartsReadOfEverySettingGoesPastAValueStoredAsAnotherType() throws ReflectiveOperationException {
        // Q6-V10: the read of the pause alone through Settings.bool passed while load() still read it plainly, and its
        // throw stopped the start's read of every setting (QA 1.1.0, R3-4).
        MemoryPreferences stored = new MemoryPreferences();
        stored.values.put(Settings.PAUSED, "on");
        stored.values.put(Features.KEYS[Features.DANMAKU_CHAT], !Features.DEFAULT_ON[Features.DANMAKU_CHAT]);
        Context context = mock(Context.class);
        when(context.getSharedPreferences(Settings.FILE, Context.MODE_PRIVATE)).thenReturn(stored);
        Field preferences = Settings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        Object before = preferences.get(null);
        preferences.set(null, null);
        try {
            Settings.load(context);
            assertFalse(Settings.paused());
            assertEquals(!Features.DEFAULT_ON[Features.DANMAKU_CHAT], Settings.switched(Features.DANMAKU_CHAT));
        } finally {
            preferences.set(null, before);
            Switches.reset();
        }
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
