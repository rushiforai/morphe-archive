package app.polishapps.extension.yanosik;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Drops the "Enable PRO" tiles from the home screen's service grid.
 *
 * The grid is filled from a server list. A tile is recognised by the app view it opens, read from the
 * model's {@code toString}, because the model's class and field names are obfuscated. The grid also
 * holds containers of tiles (folders, and the one-tile wrappers the home screen draws).
 */
@SuppressWarnings("unused")
public final class ProTiles {
    private static final String TAG = "ProTiles";

    /** App views that open the PRO paywall (68) and the PRO screen (70). */
    private static final String[] PRO_APP_VIEWS = {", appView=68,", ", appView=70,"};

    private ProTiles() {
    }

    /** Returns [items] without the PRO tiles and without containers that held nothing else. */
    public static List<Object> remove(List<?> items) {
        List<Object> kept = new ArrayList<>(items.size());
        for (Object item : items) {
            String description = String.valueOf(item);
            if (description.startsWith("GridService(")) {
                if (opensPro(description)) continue;
            } else if (item != null && emptiedContainer(item)) {
                continue;
            }
            kept.add(item);
        }
        return kept;
    }

    private static boolean opensPro(String description) {
        for (String appView : PRO_APP_VIEWS) {
            if (description.contains(appView)) return true;
        }
        return false;
    }

    /** Filters the tiles a container holds in its list field; true when that left it empty. */
    private static boolean emptiedContainer(Object container) {
        boolean emptied = false;
        try {
            for (Field field : container.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != List.class) continue;
                field.setAccessible(true);
                List<?> tiles = (List<?>) field.get(container);
                if (tiles == null) continue;
                List<Object> kept = remove(tiles);
                if (kept.size() == tiles.size()) continue;
                field.set(container, kept);
                emptied |= kept.isEmpty();
            }
        } catch (ReflectiveOperationException exception) {
            Log.w(TAG, "Could not filter a tile container", exception);
        }
        return emptied;
    }
}
