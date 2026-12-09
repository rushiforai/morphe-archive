/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Keep the search field showing (#147).
 *
 * <p>Telegram's chat list moves its top bar up as the list scrolls, by one offset from 0 (nothing
 * moved) down to minus the bar's full height. The stories row takes the first part of that and the
 * search field the rest, and the folder tabs follow the same offset. With the switch on, the offset
 * stops where the stories row ends, so the stories row still folds away while the search field and
 * the tabs under it stay put and the chats scroll on beneath them. The Downloads button sits in the
 * bar's top row, which never scrolls, so Always show Downloads button works the same either way.
 */
public final class PinnedSearch {
    private PinnedSearch() {}

    /**
     * Each chat list that has moved its top bar, with the offset Telegram last asked for it, so the
     * settings closing can ask again with the switch as it now stands. Only the main thread, where
     * Telegram moves the bar, reads or writes it.
     */
    private static final Map<Object, float[]> asked = new WeakHashMap<>();

    /** Moves a chat list's top bar again. A field so a test can stand in for the patched stub. */
    static BiConsumer<Object, Float> scroll = PinnedSearch::scrollAgain;

    /**
     * Asked as the chat list moves its top bar, before it keeps the offset.
     *
     * @param withoutSearch how far the bar moves before the search field starts to go: the stories
     *                      row's height while there is one, else 0
     * @param screen        the chat list
     * @param offset        the offset Telegram asks for, 0 or less
     * @return the offset the bar moves to
     */
    public static float offset(int withoutSearch, Object screen, float offset) {
        if (screen != null) {
            float[] last = asked.get(screen);
            if (last == null) asked.put(screen, last = new float[1]);
            last[0] = offset;
        }
        HookStatus.invoked(FamilyNames.HIDE_CONTACTS_TAB);
        try {
            if (Utils.settingsReady() && Settings.KEEP_SEARCH_FIELD.get()) {
                float lowest = -Math.max(0, withoutSearch);
                if (offset < lowest) {
                    HookStatus.counted(FamilyNames.HIDE_CONTACTS_TAB, "search field kept");
                    return lowest;
                }
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_CONTACTS_TAB, "Keep the search field showing", failure);
        }
        return offset;
    }

    /**
     * The settings closed: each chat list moves its bar to the offset Telegram last asked for once
     * more, so a switch just turned on brings the search field back, and one just turned off lets it
     * go, without waiting for a scroll.
     */
    public static void settingsClosed() {
        Utils.runOnMainThreadNowOrLater(() -> {
            // Copied with strong references first: the setter writes to the map, and a weak key read
            // later could already be gone.
            List<Object> screens = new ArrayList<>(asked.keySet());
            for (Object screen : screens) {
                float[] last = asked.get(screen);
                if (last == null) continue;
                try {
                    scroll.accept(screen, last[0]);
                    HookStatus.counted(FamilyNames.HIDE_CONTACTS_TAB, "search field placed again");
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.HIDE_CONTACTS_TAB, "search field after the settings", failure);
                }
            }
        });
    }

    /**
     * Has the chat list move its top bar to {@code offset} through its own setter, and so through
     * {@link #offset}. The patch writes the body; as shipped it does nothing.
     */
    public static void scrollAgain(Object screen, float offset) { }

    /** Forgets every chat list and goes back to the stub, for tests. */
    static void clearForTests() {
        asked.clear();
        scroll = PinnedSearch::scrollAgain;
    }
}
