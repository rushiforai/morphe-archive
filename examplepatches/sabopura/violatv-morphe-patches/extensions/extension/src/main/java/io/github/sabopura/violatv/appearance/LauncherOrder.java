package io.github.sabopura.violatv.appearance;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.playback.Tools;

/** One ordered list. A hidden tool keeps its position. Empty storage means the adaptive factory layout. */
final class LauncherOrder {
    static final int KEY = Features.LIST_PLAYBACK_GESTURES_LAUNCHER;
    static final int LIMIT = 5;
    final List<String> order = new ArrayList<>();
    final Set<String> enabled = new HashSet<>();

    static LauncherOrder load() {
        return new LauncherOrder(Settings.words(KEY));
    }

    LauncherOrder(String[] saved) {
        List<String> remaining = new ArrayList<>(java.util.Arrays.asList(Tools.ALL));
        for (String entry : saved) {
            boolean hidden = entry.startsWith("-");
            String tool = hidden ? entry.substring(1) : entry;
            if (!remaining.remove(tool)) continue;
            order.add(tool);
            if (!hidden && enabled.size() < LIMIT) enabled.add(tool);
        }
        if (order.isEmpty()) {
            for (String tool : new String[]{Tools.MUTE, Tools.DANMAKU, Tools.SPEED, Tools.QUALITY, Tools.SLEEP, Tools.RELOAD}) {
                if (enabled.size() == LIMIT) break;
                // Opening settings outside a stream must edit exactly the layout used in the theatre.
                if (Tools.MUTE.equals(tool) && !Settings.switched(Features.PLAYBACK_MUTE_LOCK)) continue;
                if (Tools.SPEED.equals(tool) && !Settings.switched(Features.PLAYBACK_SPEED)) continue;
                enabled.add(tool);
                order.add(tool);
                remaining.remove(tool);
            }
            if (order.remove(Tools.SPEED)) order.add((order.size() + 1) / 2, Tools.SPEED);
        }
        order.addAll(remaining);
    }

    List<String> visible() {
        List<String> result = new ArrayList<>();
        for (String tool : order) if (enabled.contains(tool) && Tools.available(tool)) result.add(tool);
        return result;
    }

    String encode() {
        List<String> entries = new ArrayList<>();
        for (String tool : order) entries.add(enabled.contains(tool) ? tool : "-" + tool);
        return String.join("\n", entries);
    }
}
