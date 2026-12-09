package oto.album;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

public final class MissingTrackLinks {
    private static final String IMAGE_SETTINGS = "\u0585\u0614";
    private static final String PREFS = "oto_album_links";
    private static final String DESTINATION = "missing_track_destination";
    private static final String[] FLAC_PACKAGES = {"com.zarz.spotiflac", "com.zarz.mornye"};
    private static final int SETTINGS_ACTION = 0x7f0d00b3;
    private static final int ROW_TITLE = 0x7f0a03c5;
    private static final int ROW_SUMMARY = 0x7f0a03c2;
    private static final int ROW_VALUE = 0x7f0a03c7;
    private static final int SETTINGS_MARGIN = 0x7f070047;

    private enum Destination {
        ASK("", "", ""),
        SPOTIFY("Spotify", "com.spotify.music", "https://open.spotify.com/search/"),
        DEEZER("Deezer", "deezer.android.app", "https://www.deezer.com/search/"),
        QOBUZ("Qobuz", "com.qobuz.music", "https://www.qobuz.com/search?q="),
        TIDAL("TIDAL", "com.aspiro.tidal", "https://listen.tidal.com/search?q="),
        SPOTIFLAC("SpotiFLAC", "", "");

        final String label, packageName, search;

        Destination(String label, String packageName, String search) {
            this.label = label;
            this.packageName = packageName;
            this.search = search;
        }

        String label(Context context) {
            return this == ASK ? localized(context, "Chiedi ogni volta", "Ask every time") : label;
        }
    }

    private MissingTrackLinks() {}

    public static void addSettings(LinearLayout page, Object fragment) {
        if (!IMAGE_SETTINGS.equals(fragment.getClass().getName())) return;
        Context context = page.getContext();
        View row = LayoutInflater.from(context).inflate(SETTINGS_ACTION, page, false);
        TextView title = row.findViewById(ROW_TITLE);
        title.setText(localized(context, "Apri brani non disponibili", "Open unavailable tracks"));
        row.findViewById(ROW_SUMMARY).setVisibility(View.GONE);
        TextView value = row.findViewById(ROW_VALUE);
        value.setText(selected(context).label(context));
        row.setOnClickListener(anchor -> {
            PopupMenu menu = new PopupMenu(context, anchor);
            Destination current = selected(context);
            for (Destination destination : Destination.values()) {
                menu.getMenu().add(0, destination.ordinal(), destination.ordinal(), destination.label(context))
                        .setCheckable(true).setChecked(destination == current);
            }
            menu.getMenu().setGroupCheckable(0, true, true);
            menu.setOnMenuItemClickListener(item -> {
                Destination destination = Destination.values()[item.getItemId()];
                prefs(context).edit().putString(DESTINATION, destination.name()).apply();
                value.setText(destination.label(context));
                return true;
            });
            menu.show();
        });
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) row.getLayoutParams();
        int margin = context.getResources().getDimensionPixelSize(SETTINGS_MARGIN);
        params.setMarginStart(margin);
        params.setMarginEnd(margin);
        page.addView(row, params);
    }

    static void open(View row, Tracklist.CatalogTrack track) {
        Context context = row.getContext();
        String query = (track.title + " " + track.artist).trim();
        Destination destination = selected(context);
        if (destination != Destination.ASK) {
            open(context, query, destination);
            return;
        }
        PopupMenu menu = new PopupMenu(context, row);
        for (Destination option : Destination.values()) {
            if (option != Destination.ASK) menu.getMenu().add(0, option.ordinal(), option.ordinal(), option.label);
        }
        menu.setOnMenuItemClickListener(item -> {
            open(context, query, Destination.values()[item.getItemId()]);
            return true;
        });
        menu.show();
    }

    private static void open(Context context, String query, Destination destination) {
        if (destination == Destination.SPOTIFLAC) {
            openSpotiFlac(context, query);
            return;
        }
        Intent link = new Intent(Intent.ACTION_VIEW, Uri.parse(destination.search + Uri.encode(query)))
                .addCategory(Intent.CATEGORY_BROWSABLE);
        if (start(context, new Intent(link).setPackage(destination.packageName)) || start(context, link)) return;
        message(context, "Nessuna app può aprire il link", "No app can open the link");
    }

    private static void openSpotiFlac(Context context, String query) {
        for (String packageName : FLAC_PACKAGES) {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch == null) continue;
            ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
            // These apps accept streaming URLs on share, but this row only has title and artist.
            if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("Oto Music", query));
            if (start(context, launch)) {
                if (clipboard != null) {
                    message(context, "Titolo e artista copiati. Incollali nella ricerca.",
                            "Title and artist copied. Paste them into search.");
                }
                return;
            }
        }
        message(context, "SpotiFLAC o Mornye non risultano installati", "SpotiFLAC or Mornye is not installed");
    }

    private static boolean start(Context context, Intent intent) {
        try {
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException ignored) {
            return false;
        }
    }

    private static Destination selected(Context context) {
        try {
            return Destination.valueOf(prefs(context).getString(DESTINATION, Destination.ASK.name()));
        } catch (IllegalArgumentException | ClassCastException ignored) {
            return Destination.ASK;
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void message(Context context, String italian, String english) {
        Toast.makeText(context, localized(context, italian, english), Toast.LENGTH_SHORT).show();
    }

    private static String localized(Context context, String italian, String english) {
        return "it".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage()) ? italian : english;
    }
}
