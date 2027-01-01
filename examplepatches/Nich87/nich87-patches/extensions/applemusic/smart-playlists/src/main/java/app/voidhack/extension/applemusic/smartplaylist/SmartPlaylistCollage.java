package app.voidhack.extension.applemusic.smartplaylist;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Selection survives filtering, switching sources and replacing a single corner. */
final class SmartPlaylistCollage {
    static final class Song {
        final String key, title, subtitle, search, albumKey, content, trackContent, url;

        Song(String key, String title, String artist, String album, String albumKey,
             String content, String trackContent, String url) {
            this.key = key;
            this.title = title;
            subtitle = artist.isEmpty() ? album : album.isEmpty() ? artist : artist + " · " + album;
            search = (title + " " + subtitle).toLowerCase(Locale.ROOT);
            this.albumKey = albumKey;
            this.content = content;
            this.trackContent = trackContent;
            this.url = url;
        }
    }

    private final Song[] slots = new Song[4];
    private int preferred = -1;

    static int[] slotIndices(int count) {
        switch (count) {
            case 1: return new int[]{0};
            case 2: return new int[]{0, 1, 1, 0};
            case 3: return new int[]{0, 1, 2, 0};
            case 4: return new int[]{0, 1, 2, 3};
            default: throw new IllegalArgumentException("Expected 1–4 songs");
        }
    }

    Song at(int index) { return slots[index]; }

    int indexOf(Song song) {
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null && slots[i].key.equals(song.key)) return i;
        }
        return -1;
    }

    void tapSlot(int index) {
        preferred = slots[index] == null ? index : -1;
        slots[index] = null;
    }

    void toggle(Song song) {
        int selected = indexOf(song);
        if (selected >= 0) {
            slots[selected] = null;
            return;
        }
        int index = preferred >= 0 ? preferred : Arrays.asList(slots).indexOf(null);
        if (index >= 0) slots[index] = song;
        preferred = -1;
    }

    void autoPick(List<Song> songs) {
        Arrays.fill(slots, null);
        preferred = -1;
        Set<String> albums = new HashSet<>();
        int next = 0;
        for (Song song : songs) {
            if (indexOf(song) < 0 && albums.add(song.albumKey)) slots[next++] = song;
            if (next == 4) return;
        }
        for (Song song : songs) {
            if (indexOf(song) < 0) slots[next++] = song;
            if (next == 4) return;
        }
    }

    List<Song> selected() {
        List<Song> result = new ArrayList<>(4);
        for (Song song : slots) if (song != null) result.add(song);
        return result;
    }
}
