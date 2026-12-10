package app.mapsvoice.extension.nowplaying;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.Button;

/**
 * Maps' Settings → "Now playing card": which card styles a tap on the card goes through (small, large; at least one
 * stays on) and the map centre (beside the open card, or Maps' own). The card listens to both, so it changes at once.
 * The card's side isn't a setting: it keeps away from Maps' own controls (see NowPlayingCard).
 */
@SuppressWarnings("unused")
public final class NowPlayingSettings {
    private static final int THEME = android.R.style.Theme_DeviceDefault_Dialog_Alert;
    private static final String[] LABELS = {
            "Small: title, artist and controls",
            "Large: the tall card, with lyrics",
    };

    /** The driving side setting before 1.14.1 ("left" or "right"): only read, for the card's first side. */
    static final String OLD_DRIVE_KEY = "drive";

    private NowPlayingSettings() {
    }

    // Injection points: the row's title, subtitle and click action.

    public static String getSettingsTitle(Context context) {
        return "Now playing card";
    }

    public static String getSettingsSummary(Context context) {
        try {
            boolean[] on = Styles.enabled(prefs(context));
            StringBuilder text = new StringBuilder("Card styles: ");
            String[] names = {"small", "large"};
            boolean first = true;
            for (int i = 0; i < names.length; i++) {
                if (!on[i]) continue;
                if (!first) text.append(", ");
                text.append(names[i]);
                first = false;
            }
            if (MapCentre.enabled(prefs(context))) text.append(" · map centre beside the card");
            return text.toString();
        } catch (Throwable error) {
            return "";
        }
    }

    public static Runnable getSettingsAction(Context context, View container) {
        return () -> {
            Activity activity = activity(context);
            if (activity == null && container != null) activity = activity(container.getContext());
            if (activity == null || activity.isFinishing()) return;
            showMenu(activity);
        };
    }

    private static void showMenu(Activity host) {
        final SharedPreferences preferences = prefs(host);
        String[] items = {
                "Card styles",
                "Map centre: " + (MapCentre.enabled(preferences) ? "beside the card" : "Maps' own (behind the card)"),
        };
        new AlertDialog.Builder(host, THEME)
                .setTitle("Now playing card")
                .setItems(items, (d, which) -> {
                    if (which == 0) showChooser(host);
                    else showMapCentre(host);
                })
                .setNegativeButton("Close", null)
                .show();
    }

    /** Map centre: beside the open card (the default), or Maps' own centre, which the card can cover. */
    private static void showMapCentre(Activity host) {
        final SharedPreferences preferences = prefs(host);
        String[] labels = {
                "Beside the card: the map and the car stay clear of the open card",
                "Maps' own: the middle of the screen (the card can cover it)",
        };
        new AlertDialog.Builder(host, THEME)
                .setTitle("Map centre")
                .setSingleChoiceItems(labels, MapCentre.enabled(preferences) ? 0 : 1, (d, which) -> {
                    preferences.edit().putBoolean(MapCentre.KEY, which == 0).apply();
                    d.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static void showChooser(Activity host) {
        final SharedPreferences preferences = prefs(host);
        final boolean[] on = Styles.enabled(preferences);
        AlertDialog dialog = new AlertDialog.Builder(host, THEME)
                .setTitle("Card styles")
                .setMultiChoiceItems(LABELS, on, null)
                .setPositiveButton("Save", (d, which) -> Styles.save(preferences, on))
                .setNegativeButton("Cancel", null)
                .create();
        dialog.setOnShowListener(d -> {
            final Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setEnabled(any(on));
            dialog.getListView().setOnItemClickListener((parent, view, position, id) -> {
                on[position] = dialog.getListView().isItemChecked(position);
                save.setEnabled(any(on));   // at least one style
            });
        });
        dialog.show();
    }

    private static boolean any(boolean[] on) {
        for (boolean b : on) if (b) return true;
        return false;
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(NowPlayingCard.PREFERENCES, Context.MODE_PRIVATE);
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** The card styles and which are on (kept in the card's preferences). */
    static final class Styles {
        static final int SMALL = 0, LARGE = 1;
        static final String KEY = "styles";
        private static final String[] NAMES = {"small", "large"};

        private Styles() {
        }

        static boolean[] enabled(SharedPreferences preferences) {
            String saved = preferences.getString(KEY, "small,large");
            boolean[] on = new boolean[NAMES.length];
            boolean any = false;
            for (String part : saved.split(",")) {
                int i = index(part.trim());
                if (i >= 0) {
                    on[i] = true;
                    any = true;
                }
            }
            if (!any) on = new boolean[]{true, true};
            return on;
        }

        static void save(SharedPreferences preferences, boolean[] on) {
            StringBuilder text = new StringBuilder();
            for (int i = 0; i < NAMES.length; i++) {
                if (!on[i]) continue;
                if (text.length() > 0) text.append(',');
                text.append(NAMES[i]);
            }
            preferences.edit().putString(KEY, text.toString()).apply();
        }

        static int index(String name) {
            if ("medium".equals(name)) return LARGE;   // medium was removed (1.12.1)
            for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(name)) return i;
            return -1;
        }

        static String name(int style) {
            return NAMES[style];
        }

        /** [style] if it is on, else the other one. */
        static int allowed(int style, boolean[] on) {
            if (on[style]) return style;
            for (int i = style; i >= 0; i--) if (on[i]) return i;
            for (int i = style; i < on.length; i++) if (on[i]) return i;
            return LARGE;
        }

        /** The style after [style] for a tap: large ↔ small, if the other one is on. */
        static int next(int style, boolean[] on) {
            for (int step = 1; step <= on.length; step++) {
                int i = ((style - step) % on.length + on.length) % on.length;
                if (on[i]) return i;
            }
            return style;
        }
    }
}
