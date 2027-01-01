package me.toidicakhia.extension.locket.chat;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.Arrays;
import java.util.List;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.chat.LocketChatWallpaper.Mode;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.Test;

class LocketChatWallpaperTest {
    @Test
    void savingWithoutAnOptionalRefreshCallbackDoesNotCrash() {
        assertDoesNotThrow(() -> LocketChatWallpaper.notifySaved(null));
    }

    @Test
    void storedChoiceSurvivesPauseAndRequiresAnAppliedPatch() throws Exception {
        var preferences = new InMemorySharedPreferences();
        ReflectField cache = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        Object previous = cache.get(null);
        String featureId = LocketChatWallpaper.FEATURE.featureId();
        boolean wasApplied = LocketChatWallpaper.FEATURE.isApplied();
        cache.set(null, preferences);
        try {
            LocketSettings.unmarkApplied(featureId);
            assertEquals(Mode.STOCK, LocketChatWallpaper.savedMode());
            preferences.edit().putInt("locket_extra_chat_wallpaper_mode", 2).apply();
            assertEquals(Mode.AMOLED, LocketChatWallpaper.savedMode());
            assertEquals(Mode.STOCK, LocketChatWallpaper.activeMode());
            Object modifier = new Object();
            assertSame(modifier, LocketChatWallpaper.background(modifier, null));

            LocketChatWallpaper.markApplied();
            assertEquals(Mode.AMOLED, LocketChatWallpaper.activeMode());
            LocketSettings.PAUSED.set(preferences, true);
            assertEquals(Mode.STOCK, LocketChatWallpaper.activeMode());
            assertEquals(Mode.AMOLED, LocketChatWallpaper.savedMode());
            LocketSettings.PAUSED.set(preferences, false);
            assertEquals(Mode.AMOLED, LocketChatWallpaper.activeMode());

            preferences.edit().putInt("locket_extra_chat_wallpaper_mode", -1).apply();
            assertEquals(Mode.STOCK, LocketChatWallpaper.activeMode());
        } finally {
            if (!wasApplied) LocketSettings.unmarkApplied(featureId);
            cache.set(null, previous);
        }
    }

    @Test
    void selectsTheNewestUsableSnapInTheSuppliedConversation() throws Exception {
        ReflectConstructor message = Reflect.constructor(Reflect.loadClass("l47"), long.class, String.class);
        String oldest = "https://storage.googleapis.com/locket/older.jpg";
        String latest = "https://firebasestorage.googleapis.com/locket/new.jpg";
        var oldSnap = message.newInstance(200L, oldest);
        var newSnap = message.newInstance(400L, latest);
        var text = message.newInstance(500L, null);
        var unusable = message.newInstance(600L, "https://example.org/image.jpg");

        assertEquals(latest, LocketChatWallpaper.newestThumbnail(
                Arrays.asList(oldSnap, null, text, newSnap, unusable)));
        assertEquals(oldest, LocketChatWallpaper.newestThumbnail(List.of(oldSnap)));
        assertNull(LocketChatWallpaper.newestThumbnail(List.of(text, unusable, new Object())));
        assertNull(LocketChatWallpaper.newestThumbnail(List.of()));
    }

    @Test
    void blurAveragesChannelsAndKeepsUniformColors() {
        assertArrayEquals(new int[] {0xFF7F007F, 0xFF7F007F},
                LocketChatWallpaper.blur(new int[] {0xFFFF0000, 0xFF0000FF}, 2, 1));
        assertArrayEquals(new int[] {0xFF215C9D, 0xFF215C9D},
                LocketChatWallpaper.blur(new int[] {0xFF215C9D, 0xFF215C9D}, 1, 2));
    }

    @Test
    void centerCropCoversPortraitAndLandscapeMessageLists() {
        assertEquals(3f, LocketChatWallpaper.coverScale(100, 300, 200, 100));
        assertEquals(3f, LocketChatWallpaper.coverScale(300, 100, 100, 200));
    }
}
