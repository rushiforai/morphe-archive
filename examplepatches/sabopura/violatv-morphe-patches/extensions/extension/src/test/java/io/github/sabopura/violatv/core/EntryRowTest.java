package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;

import android.content.res.Resources;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.ui.OpenSettings;
import io.github.sabopura.violatv.ui.SettingsRow;

/**
 * ViolaTV's row in Twitch's settings runs only signed in on a phone, so its logic runs here with
 * stand-ins for Android's Context and Resources. (The drawing itself is a bridge, empty on the JVM.)
 */
public class EntryRowTest {
    private static final int MOON = 5;

    private Context context;
    private Resources resources;

    @Before
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        Field preferences = SettingsRow.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        preferences.set(null, null);
        context = mock(Context.class);
        resources = mock(Resources.class);
        when(context.getApplicationContext()).thenReturn(context);
        when(context.getResources()).thenReturn(resources);
        when(resources.getResourcePackageName(MOON)).thenReturn("tv.twitch.android.app");
        when(resources.getIdentifier("extensions", "drawable", "tv.twitch.android.app")).thenReturn(77);
        when(resources.getIdentifier("preferences", "string", "tv.twitch.android.app")).thenReturn(88);
        when(resources.getString(88)).thenReturn("お好み設定");
        App.set(context);
    }

    @Test
    public void everyRowIsDrawnAndPreferencesIsRecognisedOnce() {
        SettingsRow.row("アカウント", "プロフィール", null, 1, null, null, 0, 0);
        SettingsRow.row("お好み設定", "ダークモード", null, MOON, null, null, 0, 0);
        verify(resources, times(1)).getString(88);
        assertFalse(Guard.failed(Features.CORE_SETTINGS_ROW));
    }

    @Test
    public void aChangeOfLanguageWhileTheAppRunsIsFollowed() {
        // The title once stayed in the language of the first read, so the row went after a change (QA 1.1.0, R3-60).
        java.util.Locale before = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(java.util.Locale.JAPAN);
            SettingsRow.row("お好み設定", "ダークモード", null, MOON, null, null, 0, 0);
            SettingsRow.row("お好み設定", "ダークモード", null, MOON, null, null, 0, 0);
            verify(resources, times(1)).getString(88);
            java.util.Locale.setDefault(java.util.Locale.US);
            when(resources.getString(88)).thenReturn("Preferences");
            SettingsRow.row("Preferences", "Dark mode", null, MOON, null, null, 0, 0);
            verify(resources, times(2)).getString(88);
            assertFalse(Guard.failed(Features.CORE_SETTINGS_ROW));
        } finally {
            java.util.Locale.setDefault(before);
        }
    }

    @Test
    public void withoutTwitchsIconViolaTVsRowIsNotDrawn() {
        when(resources.getIdentifier("extensions", "drawable", "tv.twitch.android.app")).thenReturn(0);
        SettingsRow.row("お好み設定", "ダークモード", null, MOON, null, null, 0, 0);
        assertFalse(Guard.failed(Features.CORE_SETTINGS_ROW));
    }

    @Test
    public void aFailureStopsTheRowButNotTwitchsRows() {
        when(resources.getResourcePackageName(MOON)).thenThrow(new Resources.NotFoundException("gone"));
        SettingsRow.row("お好み設定", "ダークモード", null, MOON, null, null, 0, 0);
        assertTrue(Guard.failed(Features.CORE_SETTINGS_ROW));
        SettingsRow.row("お好み設定", "ダークモード", null, MOON, null, null, 0, 0);
    }

    @Test
    public void tappingTheRowOpensViolaTVsSettings() {
        assertNull(new OpenSettings().invoke());
        verify(context).startActivity(any());
        doThrow(new IllegalStateException("no activity")).when(context).startActivity(any());
        new OpenSettings().invoke();
        assertTrue(Guard.failed(Features.CORE_SETTINGS_ROW));
        assertEquals(context, App.context());
    }
}
