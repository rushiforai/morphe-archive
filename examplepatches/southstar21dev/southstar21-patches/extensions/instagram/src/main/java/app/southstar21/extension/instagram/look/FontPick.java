package app.southstar21.extension.instagram.look;

import app.southstar21.extension.shared.Background;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Asks the system file picker for a font. The request is made from a small fragment added to the
 * activity, so the answer comes back to the fragment and Instagram's own activity result code
 * never sees it. The fragment stays until the answer comes, also when the activity is made again
 * meanwhile; it then saves the file itself and only calls back into the studio that asked if that
 * studio is still there.
 */
public final class FontPick extends Fragment {
    private static final String TAG = "southstar21/Look";
    private static final String FRAGMENT_TAG = "southstar21_look_font_pick";
    private static final int REQUEST = 0x4c46;
    private static final long MAX_BYTES = 20L * 1024 * 1024;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** The studio's callback and the activity it lives in, while a request is open. */
    private static Runnable pending;
    private static WeakReference<Activity> owner;
    /** A picker is open in this process. */
    private static boolean asking;

    /** Required for a fragment; Android makes it again after a restart. */
    public FontPick() {
    }

    static void start(Activity activity, Runnable onPicked) {
        try {
            FragmentManager fm = activity.getFragmentManager();
            Fragment old = fm.findFragmentByTag(FRAGMENT_TAG);
            if (old != null && asking) return;
            pending = onPicked;
            owner = new WeakReference<>(activity);
            asking = true;
            FragmentTransaction tx = fm.beginTransaction();
            // One left over from a request a restarted process can't answer any more.
            if (old != null) tx.remove(old);
            tx.add(new FontPick(), FRAGMENT_TAG).commitAllowingStateLoss();
        } catch (Throwable t) {
            asking = false;
            Log.w(TAG, "Fonts: the file picker could not start: " + t);
        }
    }

    @Override
    public void onCreate(android.os.Bundle state) {
        super.onCreate(state);
        // Made again with the activity: the picker is still open, its answer comes here.
        if (state != null) return;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                        "font/ttf", "font/otf", "font/sfnt", "application/x-font-ttf", "application/x-font-otf",
                        "application/vnd.ms-opentype", "application/octet-stream"});
        try {
            startActivityForResult(intent, REQUEST);
        } catch (Throwable t) {
            Log.w(TAG, "Fonts: no file picker: " + t);
            asking = false;
            remove();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST) return;
        asking = false;
        Activity activity = getActivity();
        Context context = activity == null ? null : activity.getApplicationContext();
        Uri uri = resultCode == Activity.RESULT_OK && data != null ? data.getData() : null;
        Runnable done = pending;
        Activity asker = owner == null ? null : owner.get();
        pending = null;
        owner = null;
        remove();
        if (context == null || uri == null) return;
        // Cloud providers stream the file, so it is copied off the main thread.
        Background.runLong(() -> {
            int answer;
            try {
                answer = save(context, uri);
            } catch (Throwable e) {
                Log.w(TAG, "Fonts: copying the picked file failed: " + e);
                answer = 2;
            }
            final int result = answer;
            MAIN.post(() -> finish(context, result, done, asker));
        });
    }

    private static void finish(Context context, int result, Runnable done, Activity asker) {
        Background.assertMain("FontPick.finish");
        try {
            if (result != 0) {
                Toast.makeText(context, Tr.t(result == 1 ? "That file is not a font Android can use."
                        : result == 3 ? "That file is over 20 MB, more than Look takes for a font."
                        : "Could not read that file."), Toast.LENGTH_LONG).show();
                return;
            }
            LookFonts.forgetPicked();
            if (done != null && asker != null && !asker.isFinishing() && !asker.isDestroyed()) {
                done.run();
            } else {
                // The studio that asked is gone: the picked file becomes the font for the next start.
                LookSettings.FONT.set(LookSettings.FONT_FILE);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Fonts: the picked file could not be used: " + t);
        }
    }

    private void remove() {
        try {
            if (getActivity() != null) {
                getActivity().getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            }
        } catch (Throwable ignored) {
            // Already gone with the activity.
        }
    }

    /**
     * Copies the file into the app's files folder and checks Android accepts it as a font. Blocks.
     * 0 when it is saved, 1 when it is not a font Android can use, 3 when it is too large.
     */
    private static int save(Context context, Uri uri) throws IOException {
        File target = FontBuild.pickedFile(context);
        File tmp = File.createTempFile(target.getName(), ".part", target.getParentFile());
        try {
            try (InputStream in = context.getContentResolver().openInputStream(uri);
                 FileOutputStream out = new FileOutputStream(tmp)) {
                if (in == null) return 1;
                byte[] buf = new byte[32 * 1024];
                long total = 0;
                int n;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > MAX_BYTES) return 3;
                    out.write(buf, 0, n);
                }
                out.getFD().sync();
            }
            if (!FontFetch.looksLikeFont(tmp)) return 1;
            try {
                new android.graphics.fonts.Font.Builder(tmp).build();
            } catch (Throwable t) {
                return 1;
            }
            if (!tmp.renameTo(target)) return 1;
            // The old font's copy with Instagram's line height goes with it, and the new one's is
            // made here, off the main thread.
            FontMetrics.copyOf(target).delete();
            FontMetrics.lined(target);
            FontFetch.writeSynced(FontBuild.pickedNameFile(context), displayName(context, uri).getBytes("UTF-8"));
            return 0;
        } finally {
            tmp.delete();
        }
    }

    private static String displayName(Context context, Uri uri) {
        try (Cursor c = context.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME},
                null, null, null)) {
            if (c != null && c.moveToFirst() && !c.isNull(0)) return c.getString(0);
        } catch (Throwable ignored) {
            // The last path segment will do.
        }
        String last = uri.getLastPathSegment();
        return last == null ? "Font" : last;
    }
}
