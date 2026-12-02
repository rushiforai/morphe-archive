package app.mightymorphing.extension.joey;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.widget.Toast;

import java.io.InputStream;

/**
 * Picks a font file (.ttf or .otf) from the device with Android's file picker and hands it to
 * ModernFonts, which checks it and keeps it in Joey's own font folder. Like ThemeFiles, it borrows
 * no screen: a view-less fragment asks for the file, takes the answer and removes itself.
 */
final class FontFiles {
    interface Done {
        void imported(String name);
    }

    private static final int REQUEST = 48161;

    private FontFiles() {
    }

    static void pick(Activity from, Done done) {
        Picker picker = new Picker();
        picker.done = done;
        try {
            FragmentManager manager = from.getFragmentManager();
            manager.beginTransaction().add(picker, "mighty_morphing_font_file").commitAllowingStateLoss();
            manager.executePendingTransactions();
            picker.begin();
        } catch (Throwable t) {
            Toast.makeText(from.getApplicationContext(), "Could not open the file picker", Toast.LENGTH_SHORT).show();
        }
    }

    public static final class Picker extends Fragment {
        Done done;

        void begin() {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("*/*");
            startActivityForResult(pick, REQUEST);
        }

        @Override
        public void onActivityResult(int request, int result, Intent data) {
            Activity activity = getActivity();
            try {
                if (request != REQUEST || activity == null) return;
                Uri uri = result == Activity.RESULT_OK && data != null ? data.getData() : null;
                if (uri == null) return;
                String name = ModernFonts.keep(activity, displayName(activity, uri), open(activity, uri));
                if (name == null) {
                    say(activity, "That is not a usable .ttf or .otf font");
                } else if (done != null) {
                    say(activity, "Font added");
                    done.imported(name);
                }
            } catch (Throwable t) {
                if (activity != null) say(activity, "Could not add that font");
            } finally {
                try {
                    if (activity != null) activity.getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
                } catch (Throwable ignored) {
                }
            }
        }

        private static InputStream open(Activity activity, Uri uri) throws Exception {
            return activity.getContentResolver().openInputStream(uri);
        }

        private static String displayName(Activity activity, Uri uri) {
            try (Cursor cursor = activity.getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (column >= 0) return cursor.getString(column);
                }
            } catch (Throwable ignored) {
            }
            String last = uri.getLastPathSegment();
            return last == null ? "" : last;
        }

        private static void say(Activity activity, String message) {
            Toast.makeText(activity.getApplicationContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}
