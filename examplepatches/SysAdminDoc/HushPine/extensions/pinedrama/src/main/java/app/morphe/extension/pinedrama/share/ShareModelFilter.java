/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.share;

import app.morphe.extension.pinedrama.blockauthor.Reflect;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.diagnostics.HookStatus;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Runs before the share panel builds its rows. Never mutates the builder's lists.
 *
 * <p>These three run inside the share model's own constructor, so anything that escapes here
 * escapes into PineDrama: the model never finishes building, the sheet never opens, and the
 * next throw on the main thread takes the process with it. So each entry point catches for
 * itself and hands back exactly what PineDrama passed in, and the export names which hook gave
 * up.
 *
 * <p>Actions HushPine adds itself (Save cover, Make sticker) go into the finished row after
 * these run, so hiding PineDrama's actions row leaves them be.
 */
public final class ShareModelFilter {
    static final String FAMILY = "share sheet";
    /** PineDrama's key for its Not interested action, as ShareActionCatalog.canonical spells it. */
    private static final String NOT_INTERESTED = "dislike";
    /** Repost's key on a video, a LIVE and a comment, as ShareActionCatalog.canonical spells them. */
    private static final Set<String> REPOST_KEYS = new HashSet<>(Arrays.asList("repost", "live repost", "comment repost"));

    private ShareModelFilter() {}

    /** The Share via row: the apps, Repost and Copy link. */
    public static List<?> channels(List<?> items) {
        try {
            if (items == null) return null;
            if (!Settings.HIDE_SHARE_CHANNELS.get()) return items;
            List<?> kept = Settings.KEEP_SHARE_REPOST.get() ? reposts(items) : new ArrayList<>();
            HookStatus.bound(FAMILY, "channels");
            Logger.printDebug(() -> "Share sheet model channels: " + items.size() + " in " + keys(items)
                    + ", " + kept.size() + " kept");
            return kept;
        } catch (Throwable ex) {
            HookStatus.threw(FAMILY, "channels", ex);
            Logger.printException(() -> "Could not filter the share channels row", ex);
            return items;
        }
    }

    /** PineDrama's actions row: Report, Not interested, Save video and the rest. */
    public static List<?> actions(List<?> items) {
        try {
            if (items == null) return null;
            if (Settings.HIDE_SHARE_ACTIONS.get()) {
                HookStatus.bound(FAMILY, "actions");
                return new ArrayList<>();
            }
            if (!Settings.HIDE_SHARE_NOT_INTERESTED.get()) return items;
            List<Object> kept = new ArrayList<>(items.size());
            for (Object item : items) {
                if (!NOT_INTERESTED.equals(ShareActionCatalog.canonical(Reflect.string(item, "key", "key")))) {
                    kept.add(item);
                }
            }
            HookStatus.bound(FAMILY, "actions");
            Logger.printDebug(() -> "Share sheet model actions: " + items.size() + " in " + keys(items)
                    + ", " + kept.size() + " kept");
            return kept.size() == items.size() ? items : kept;
        } catch (Throwable ex) {
            HookStatus.threw(FAMILY, "actions", ex);
            Logger.printException(() -> "Could not filter the share actions row", ex);
            return items;
        }
    }

    /**
     * Whether the Send to row shows. PineDrama's own flag comes in as an int, non-zero for yes,
     * and goes back as a boolean so the snapshot can store or test it as before.
     */
    public static boolean contacts(int original) {
        try {
            return original != 0 && !Settings.HIDE_SHARE_CONTACTS.get();
        } catch (Throwable ex) {
            HookStatus.threw(FAMILY, "contacts", ex);
            Logger.printException(() -> "Could not read the Send to row setting", ex);
            return original != 0;
        }
    }

    /** The Share via row's Repost, in a new list, for a hidden row that keeps it. */
    private static List<?> reposts(List<?> items) {
        List<Object> kept = new ArrayList<>();
        for (Object item : items) {
            String key = Reflect.string(item, "key", "key");
            if (key != null && REPOST_KEYS.contains(ShareActionCatalog.canonical(key))) kept.add(item);
        }
        return kept;
    }

    private static String keys(List<?> items) {
        List<String> keys = new ArrayList<>(items.size());
        for (Object item : items) {
            String key = Reflect.string(item, "key", "key");
            keys.add(key == null ? "?" : key);
        }
        return keys.toString();
    }
}
