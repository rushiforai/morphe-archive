package app.southstar21.extension.x.settings;

import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.southstar21.extension.x.Safe;
import app.southstar21.extension.x.XHooks;
import kotlin.jvm.functions.Function0;

/**
 * Our card at the top of X's own Settings, called by the settings row patch. X has a row of its own kind for it
 * in its list, which shows should the card fail.
 */
@SuppressWarnings("unused")
public final class SettingsRow {
    private SettingsRow() {
    }

    /** X's settings, a list of sections, with ours before them. */
    public static List<?> sections(List<?> theirs) {
        try {
            row = newRow("southstar21 Patches", "Navigation bar", OPEN);
            Object section = newSection(Collections.singletonList(row));
            if (section == null) return theirs;
            List<Object> all = new ArrayList<>(theirs.size() + 1);
            all.add(section);
            all.addAll(theirs);
            return all;
        } catch (Throwable t) {
            Log.e(XHooks.TAG, "Settings row failed", t);
            return theirs;
        }
    }

    /** The row X was last given for us. */
    private static volatile Object row;

    /**
     * X is about to compose a section of a settings page.
     *
     * @return true when it's ours and the card stands there, and X has to leave the section out
     */
    public static boolean card(Object section, Object content, Object composer, int changed) {
        try {
            if (row == null) return false;
            List<?> rows = rows(section);
            if (rows == null || rows.size() != 1 || !row.equals(rows.get(0))) return false;
        } catch (Throwable t) {
            CardGuard.SETTINGS.failed(t);
            return false;
        }
        return MenuCard.compose(composer);
    }

    private static final Function0<Object> OPEN = () -> {
        MenuCard.open(null);
        return Safe.nothing();
    };

    /** The rows of one of X's sections. The patch gives this and the two below their bodies. */
    public static List<?> rows(Object section) {
        return null;
    }

    /** One of X's settings rows. */
    public static Object newRow(String title, String description, Function0<?> onClick) {
        return null;
    }

    public static Object newSection(List<?> rows) {
        return null;
    }
}
