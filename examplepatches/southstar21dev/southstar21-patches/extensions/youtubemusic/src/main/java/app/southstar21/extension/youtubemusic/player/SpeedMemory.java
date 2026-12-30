package app.southstar21.extension.youtubemusic.player;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** The playback speeds picked for single songs, in percent, by the song's id. The oldest go first once it's full. */
final class SpeedMemory {
    static final int MAX = 300;
    /** YouTube Music's own speed. */
    static final int NORMAL = 100;
    private static final int SLOWEST = 25, FASTEST = 400;

    private final Map<String, Integer> speeds = new LinkedHashMap<>();

    /** Reads what {@link #stored} wrote. Lines that make no sense are left out. */
    static SpeedMemory of(String stored) {
        SpeedMemory memory = new SpeedMemory();
        if (stored == null) return memory;
        for (String line : stored.split("\n")) {
            int space = line.lastIndexOf(' ');
            if (space <= 0) continue;
            try {
                memory.put(line.substring(0, space), Integer.parseInt(line.substring(space + 1)));
            } catch (NumberFormatException ignored) {
                // The rest still counts.
            }
        }
        return memory;
    }

    /** One line per song: its id and its speed. */
    String stored() {
        StringBuilder lines = new StringBuilder();
        for (Map.Entry<String, Integer> song : speeds.entrySet()) {
            if (lines.length() > 0) lines.append('\n');
            lines.append(song.getKey()).append(' ').append(song.getValue());
        }
        return lines.toString();
    }

    /** The song's speed, or the normal one. */
    int get(String song) {
        Integer speed = song == null ? null : speeds.get(song);
        return speed == null ? NORMAL : speed;
    }

    /** Notes the song's speed; the normal one needs no note. */
    void put(String song, int percent) {
        if (song == null || song.isEmpty() || song.indexOf('\n') >= 0) return;
        speeds.remove(song);
        if (percent == NORMAL || percent < SLOWEST || percent > FASTEST) return;
        speeds.put(song, percent);
        Iterator<String> oldest = speeds.keySet().iterator();
        while (speeds.size() > MAX && oldest.hasNext()) {
            oldest.next();
            oldest.remove();
        }
    }

    /** "1×", "1.5×" or "1.25×". */
    static String label(int percent) {
        String number = percent % 100 == 0 ? String.valueOf(percent / 100)
                : percent % 10 == 0 ? percent / 100 + "." + percent / 10 % 10
                : percent / 100 + "." + (percent % 100 < 10 ? "0" : "") + percent % 100;
        return number + "×";
    }
}
