package fr.josselinonduty.snapchat;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class UiChatList {
    private UiChatList() {}

    public static final int MY_AI = 1;
    public static final int GAMES = 4;

    // Shortcuts enabled by the patches present in the build.
    private static volatile int enabled;

    // The shortcut model's toString() starts with "Shortcut(id=<id>,".
    private static final Pattern SHORTCUT_ID = Pattern.compile("^Shortcut\\(id=([^,]*),");

    public static void enable(int mask) {
        enabled |= mask;
    }

    /** Drops the shortcuts of the bar above the Chat list that a switch hides. */
    public static List<?> filterShortcuts(List<?> shortcuts) {
        if (shortcuts == null || enabled == 0) return shortcuts;
        List<Object> kept = new ArrayList<>(shortcuts.size());
        for (Object shortcut : shortcuts) {
            if (!hiddenShortcut(String.valueOf(shortcut))) kept.add(shortcut);
        }
        return kept.size() == shortcuts.size() ? shortcuts : kept;
    }

    private static boolean hiddenShortcut(String shortcut) {
        Matcher id = SHORTCUT_ID.matcher(shortcut);
        if (!id.find()) return false;
        switch (id.group(1)) {
            case "my_ai-list-id":
                return (enabled & MY_AI) != 0 && Features.isOn(Features.MY_AI);
            case "games-chat-list-id":
                return (enabled & GAMES) != 0 && Features.isOn(Features.HIDE_GAMES);
            default:
                return false;
        }
    }
}
