package app.czyeru.extension.tiktok.playlists;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.preference.Preference;
import android.view.View;

import java.util.List;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.privacy.FavoritesLibrary;
import app.czyeru.extension.tiktok.settings.preference.SettingsUi;

/** Lists the videos of the last scan that are in two or more collections. It only reads. */
@SuppressWarnings("deprecation")
public final class FindDuplicatesPreference extends Preference {
    private static final int DESCRIPTION_LIMIT = 80;

    public FindDuplicatesPreference(Context context) {
        super(context);
        setKey("action_find_duplicates");
        setPersistent(false);
        setTitle("Find duplicates");
        setSummary("List videos that are in two or more collections, from the last favorites scan. Nothing is removed.");
    }

    @Override
    protected void onClick() {
        Context window = getContext();
        Utils.runOnBackgroundThread(() -> {
            FavoritesLibrary.Index index = FavoritesLibrary.load(window);
            if (index == null) {
                Utils.showToastLong("Tap Scan favorites first");
                return;
            }
            List<FavoritesLibrary.Video> videos = FavoritesData.duplicates(index);
            if (videos.isEmpty()) {
                Utils.showToastLong("No video is in two collections");
                return;
            }
            String[] labels = new String[videos.size()];
            for (int at = 0; at < labels.length; at++) labels[at] = label(index, videos.get(at));
            Utils.runOnMainThread(() -> show(window, videos, labels));
        });
    }

    private static String label(FavoritesLibrary.Index index, FavoritesLibrary.Video video) {
        String text = video.description.replace('\n', ' ');
        if (text.length() > DESCRIPTION_LIMIT) text = text.substring(0, DESCRIPTION_LIMIT) + "…";
        String creator = video.creator.isEmpty() ? "Video " + video.id : "@" + video.creator;
        return creator + (text.isEmpty() ? "" : ": " + text)
                + "\nIn: " + String.join(", ", FavoritesData.names(index, video));
    }

    private static void show(Context window, List<FavoritesLibrary.Video> videos, String[] labels) {
        try {
            AlertDialog dialog = new AlertDialog.Builder(window)
                    .setTitle(videos.size() + (videos.size() == 1 ? " duplicate" : " duplicates"))
                    .setItems(labels, (ignored, which) -> open(window, videos.get(which)))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
            SettingsUi.styleStandardAlertDialog(dialog);
        } catch (RuntimeException closed) {
            Logger.printException(() -> "Could not show the duplicates", closed);
        }
    }

    private static void open(Context window, FavoritesLibrary.Video video) {
        try {
            window.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(video.link()))
                    .setPackage(window.getPackageName())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException failure) {
            Logger.printException(() -> "Could not open a duplicate", failure);
            Utils.showToastShort("Could not open the video");
        }
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        app.czyeru.extension.tiktok.Utils.setTitleAndSummaryColor(view);
    }
}
