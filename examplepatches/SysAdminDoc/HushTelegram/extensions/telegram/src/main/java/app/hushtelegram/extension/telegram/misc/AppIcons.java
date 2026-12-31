/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.annotation.SuppressLint;
import android.content.Context;
import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.Utils;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * HushTelegram's own icons in Telegram's App icon picker (#157), and Telegram's own paper plane in
 * six colors Telegram doesn't offer (#188). Telegram draws the picker, and switches the launcher,
 * from one list of icons, so the patch adds a launcher entry and pictures for each color and this
 * puts them at the end of that list. Telegram's own icons, and which of them come with Premium, stay
 * as they are.
 *
 * <p>There's no switch and Pause leaves the list alone: with one of these picked, a list without it
 * would have Telegram find no icon in use and turn its own on beside it.
 */
public final class AppIcons {
    private AppIcons() {}

    /** What Telegram answers for a string it has no entry for, its key after this. */
    static final String UNKNOWN = "LOC_ERR:";

    /** Answers a picture's resource id by its name, 0 when the app has none. */
    interface Pictures {
        int id(String name);
    }

    /** Makes one icon for Telegram's list. */
    interface Maker {
        Object make(String constant, int position, String entry, int background, int foreground, int title);
    }

    /**
     * Telegram's icon list with ours after it. {@code icons} is the patch's own list, each color with
     * the id of Telegram's name for it, as in {@code Red:123;Blue:456}, or for a plane icon the number
     * {@link #title} names it by, as in {@code PlaneNavy:-1}. Anything that goes wrong leaves
     * Telegram's list as it was, since the app reads it as it starts.
     */
    public static Object[] withOurs(Object[] stock, String icons) {
        try {
            Context context = Utils.getContext();
            if (context == null) return stock;
            return added(stock, icons, name -> picture(context, name), AppIcons::icon);
        } catch (Throwable failed) {
            Logger.printException(() -> "Telegram's icon list keeps only its own icons", failed);
            return stock;
        }
    }

    /** All of ours or none, so the picker never shows an icon it can't draw. */
    static Object[] added(Object[] stock, String icons, Pictures pictures, Maker maker) {
        List<Object> all = new ArrayList<>(Arrays.asList(stock));
        for (String icon : icons.split(";")) {
            int colon = icon.indexOf(':');
            String color = icon.substring(0, colon);
            String picture = "hush_icon_" + color.toLowerCase(Locale.ROOT);
            int background = pictures.id(picture + "_background");
            int foreground = pictures.id(picture + "_foreground");
            if (background == 0 || foreground == 0) return stock;
            Object made = maker.make("HUSH_" + color.toUpperCase(Locale.ROOT), all.size(), "Hush" + color + "Icon",
                    background, foreground, Integer.parseInt(icon.substring(colon + 1)));
            if (made == null) return stock;
            all.add(made);
        }
        // The same kind of array Telegram keeps, or its own field couldn't hold it.
        return all.toArray((Object[]) Array.newInstance(stock.getClass().getComponentType(), 0));
    }

    /**
     * The name the picker, and the note after a pick, show for a plane icon, in the language Telegram
     * shows. Telegram has no name for these colors, so the patch gives each a negative number no
     * string has, and LocaleController asks here before its own table for any negative one. Anything
     * else gets what Telegram would have shown.
     */
    public static String title(int id, String key) {
        switch (id) {
            case -1: return L10n.t("Navy");
            case -2: return L10n.t("Silver");
            case -3: return L10n.t("Crimson");
            case -4: return L10n.t("Forest");
            case -5: return L10n.t("Ember");
            case -6: return L10n.t("Mocha");
            default: return UNKNOWN + key;
        }
    }

    /** The patch adds the pictures, so their ids are only known once the app is built. */
    @SuppressLint("DiscouragedApi")
    private static int picture(Context context, String name) {
        return context.getResources().getIdentifier(name, "drawable", context.getPackageName());
    }

    /** The patch fills this in with Telegram's own icon class, never as a Premium icon. */
    private static Object icon(String constant, int position, String entry, int background, int foreground, int title) {
        return null;
    }
}
