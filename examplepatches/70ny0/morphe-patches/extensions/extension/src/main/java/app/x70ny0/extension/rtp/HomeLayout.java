package app.x70ny0.extension.rtp;

import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

// Small home-layout helper. RTP's mobile home layout places the continue-watching row far down the
// list, while the TV layout keeps it near the top. This moves that one row to the front of the raw
// shelf array the home fragment parses, so it renders at the top. The row and its data are
// untouched, only its position. Server JSON keys are plain text, so this works regardless of how
// the app's classes are named.
@SuppressWarnings("unused")
public final class HomeLayout {
    private static final String CONTINUE_WATCHING = "continuar_a_ver";

    private HomeLayout() {}

    // Called with the shelf array fetched from the app config, before the home fragment iterates it.
    // Moves the continue-watching shelf to index 0, in place, preserving the order of the rest.
    public static void reorderShelves(JSONArray shelfs) {
        try {
            if (shelfs == null || shelfs.length() < 2) {
                return;
            }
            int found = -1;
            for (int i = 0; i < shelfs.length(); i++) {
                JSONObject shelf = shelfs.optJSONObject(i);
                if (shelf != null && CONTINUE_WATCHING.equals(shelf.optString("type", ""))) {
                    found = i;
                    break;
                }
            }
            if (found <= 0) {
                return;
            }
            ArrayList<Object> ordered = new ArrayList<>(shelfs.length());
            ordered.add(shelfs.get(found));
            for (int i = 0; i < shelfs.length(); i++) {
                if (i != found) {
                    ordered.add(shelfs.get(i));
                }
            }
            for (int i = shelfs.length() - 1; i >= 0; i--) {
                shelfs.remove(i);
            }
            for (int i = 0; i < ordered.size(); i++) {
                shelfs.put(ordered.get(i));
            }
        } catch (Throwable t) {
            // Leave the order unchanged on any failure.
        }
    }
}
