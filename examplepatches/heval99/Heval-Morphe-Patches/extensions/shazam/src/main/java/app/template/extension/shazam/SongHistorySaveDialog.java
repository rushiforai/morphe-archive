package app.template.extension.shazam;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Opens Android's save dialog for {@link SongHistoryExport} and receives the answer. A fragment without a view, so no
 * activity has to be added to the manifest. Android makes it again by its name when the app was killed while the dialog
 * was open, so the answer still arrives: the class and its constructor are public, and it keeps no state.
 */
@SuppressWarnings("deprecation") // the app's own fragment class has other names in every version
public final class SongHistorySaveDialog extends Fragment {
    private static final String TAG = "heval_song_history_export";
    private static final int SAVE = 1;

    public SongHistorySaveDialog() {
    }

    static void open(Activity activity) {
        Context app = activity.getApplicationContext();
        try {
            FragmentManager fragments = activity.getFragmentManager();
            FragmentTransaction change = fragments.beginTransaction();
            Fragment old = fragments.findFragmentByTag(TAG);
            if (old != null) change.remove(old);
            SongHistorySaveDialog dialog = new SongHistorySaveDialog();
            change.add(dialog, TAG).commitAllowingStateLoss();
            fragments.executePendingTransactions();
            String day = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
            // Started here, not in onCreate, so a fragment made again after a kill does not ask a second time.
            dialog.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("text/csv")
                    .putExtra(Intent.EXTRA_TITLE, "Shazam history " + day + ".csv"), SAVE);
        } catch (ActivityNotFoundException e) {
            SongHistoryExport.show(app, "This phone has no app to save files with");
        } catch (RuntimeException e) {
            Log.e("Morphe-Shazam", "Could not open the save dialog", e);
            SongHistoryExport.show(app, "The save dialog could not be opened");
        }
    }

    @Override
    public void onActivityResult(int request, int result, Intent data) {
        if (request != SAVE) return;
        Context app = getActivity().getApplicationContext();
        getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
        Uri file = result == Activity.RESULT_OK && data != null ? data.getData() : null;
        if (file == null) {
            SongHistoryExport.show(app, "Export cancelled");
        } else {
            SongHistoryExport.save(app, file);
        }
    }
}
