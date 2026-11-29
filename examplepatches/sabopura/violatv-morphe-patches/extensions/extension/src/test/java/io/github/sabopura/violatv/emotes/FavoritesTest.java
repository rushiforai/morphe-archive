package io.github.sabopura.violatv.emotes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.Fields;

/** Favorites are read once from their own file, change one name at a time, and are written back in order. */
public class FavoritesTest {
    private final Context context = mock(Context.class);
    private final SharedPreferences preferences = mock(SharedPreferences.class);
    private final SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class);

    @Before
    public void reset() {
        Fields.write(Favorites.class, "names", null);
        when(context.getSharedPreferences("violatv_emote_favorites", Context.MODE_PRIVATE)).thenReturn(preferences);
        when(preferences.edit()).thenReturn(editor);
        when(editor.putString(anyString(), anyString())).thenReturn(editor);
    }

    @Test
    public void nothingSavedIsNoFavorites() {
        when(preferences.getString("names", "")).thenReturn("");
        assertEquals(Collections.emptyList(), Favorites.names(context));
    }

    @Test
    public void favoritesAreReadOnceAndChangeInTheOrderTheyWereAdded() {
        when(preferences.getString("names", "")).thenReturn("KEKW\nWave");
        List<String> first = Favorites.names(context);
        assertEquals(Arrays.asList("KEKW", "Wave"), first);
        assertSame(first, Favorites.names(context));
        verify(preferences, times(1)).getString("names", "");

        assertTrue(Favorites.toggle(context, "Clap"));
        verify(editor).putString("names", "KEKW\nWave\nClap");
        assertFalse(Favorites.toggle(context, "KEKW"));
        verify(editor).putString("names", "Wave\nClap");
        verify(editor, times(2)).apply();
        assertEquals(Arrays.asList("Wave", "Clap"), Favorites.names(context));
    }
}
