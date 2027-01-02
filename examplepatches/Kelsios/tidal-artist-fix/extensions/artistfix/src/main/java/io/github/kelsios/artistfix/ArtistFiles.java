package io.github.kelsios.artistfix;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Lets the user pick a file with Android's own dialog and writes the choices or the log to it, or reads the
 * choices. This way no permission is needed, and any place works, a cloud folder as well.
 *
 * <p>Android's own fragments receive the answer without any help of the activity, and TIDAL does not use
 * them. The class and its constructor have to be public, because Android creates it again after the app
 * was closed in the background.
 */
@SuppressWarnings("deprecation")
public final class ArtistFiles extends Fragment {

    private static final String TAG = "TidalArtistFix";
    private static final int EXPORT = 1;
    private static final int IMPORT = 2;
    private static final int LOG = 3;

    public ArtistFiles() {
    }

    static void exportChoices(Activity activity) {
        ArtistBook book = ArtistFixInterceptor.book();
        if (book == null || book.choices().isEmpty()) {
            tell(activity, Look.text("You have not chosen anything yet", "Du hast noch nichts ausgewählt"));
            return;
        }
        ask(activity, EXPORT, newFile("application/json", "tidal-artist-fix-" + now("yyyy-MM-dd") + ".json"));
    }

    static void saveLog(Activity activity) {
        ask(activity, LOG, newFile("text/plain", "tidal-artist-fix-log-" + now("yyyy-MM-dd-HHmm") + ".txt"));
    }

    private static String now(String pattern) {
        return new SimpleDateFormat(pattern, Locale.ROOT).format(new Date());
    }

    private static Intent newFile(String type, String name) {
        return new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(type)
                .putExtra(Intent.EXTRA_TITLE, name);
    }

    static void importChoices(Activity activity) {
        // Many apps do not know that these files are JSON.
        ask(activity, IMPORT, new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*"));
    }

    private static void ask(Activity activity, int what, Intent intent) {
        try {
            FragmentManager manager = activity.getFragmentManager();
            Fragment files = manager.findFragmentByTag(TAG);
            if (files == null) {
                files = new ArtistFiles();
                manager.beginTransaction().add(files, TAG).commitAllowingStateLoss();
                manager.executePendingTransactions();
            }
            files.startActivityForResult(intent, what);
        } catch (ActivityNotFoundException noDialog) {
            tell(activity, Look.text("This device has no file dialog", "Dieses Gerät hat keinen Dateidialog"));
        } catch (RuntimeException e) {
            Log.w(TAG, "Could not ask for a file", e);
        }
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        setRetainInstance(true);
    }

    @Override
    public void onActivityResult(int what, int result, Intent data) {
        Uri file = result == Activity.RESULT_OK && data != null ? data.getData() : null;
        Activity activity = getActivity();
        if (file == null || activity == null) {
            return;
        }
        Context app = activity.getApplicationContext();
        new Thread(() -> {
            String message;
            try {
                message = what == EXPORT ? write(app, file) : what == LOG ? writeLog(app, file) : read(app, file);
            } catch (IllegalArgumentException wrong) {
                message = Look.text("This is not a file with artist choices", "Das ist keine Datei mit einer Künstlerauswahl");
            } catch (Exception e) {
                Log.w(TAG, "Could not use the file", e);
                message = Look.text("The file could not be read or written", "Die Datei konnte nicht gelesen oder geschrieben werden");
            }
            tell(app, message);
            if (what != LOG) {
                ArtistSettings.refresh();
            }
        }, "TidalArtistFix-Files").start();
    }

    private static String write(Context context, Uri file) throws IOException {
        List<ArtistChoices.Kept> choices = ArtistFixInterceptor.book().choices();
        SimpleDateFormat now = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        now.setTimeZone(TimeZone.getTimeZone("UTC"));
        byte[] bytes = ArtistChoices.write(choices, Prefs.all(), now.format(new Date())).getBytes(StandardCharsets.UTF_8);
        // "wt" cuts off what a longer file had there before.
        try (OutputStream out = context.getContentResolver().openOutputStream(file, "wt")) {
            if (out == null) {
                throw new IOException("No file");
            }
            out.write(bytes);
        }
        Trace.i("Exported the choices for " + choices.size() + " artists");
        return Look.text("Saved your choices for " + choices.size() + " artists",
                "Deine Auswahl für " + choices.size() + " Künstler ist gespeichert");
    }

    /**
     * Android keeps the log, not this patch, and lets every app read what the app itself has written there. What
     * is saved with it is what one needs to know to make sense of it.
     */
    private static String writeLog(Context context, Uri file) throws IOException {
        String app = "";
        try {
            app = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Exception unknown) {
            // Then it stays empty.
        }
        String about = "TIDAL " + app + ", Android " + Build.VERSION.RELEASE + ", " + Build.MANUFACTURER + " " + Build.MODEL
                + "\nSwitches: " + Prefs.all() + ", detailed log " + (Trace.isOn() ? "on" : "off") + "\n\n";
        Process logcat = new ProcessBuilder("logcat", "-d", "-v", "threadtime", "-s", TAG).redirectErrorStream(true).start();
        try (InputStream in = logcat.getInputStream();
             OutputStream out = context.getContentResolver().openOutputStream(file, "wt")) {
            if (out == null) {
                throw new IOException("No file");
            }
            out.write(about.getBytes(StandardCharsets.UTF_8));
            byte[] part = new byte[16 * 1024];
            for (int n = in.read(part); n >= 0; n = in.read(part)) {
                out.write(part, 0, n);
            }
        } finally {
            logcat.destroy();
        }
        return Trace.isOn() ? Look.text("Log saved", "Protokoll gespeichert")
                : Look.text("Log saved. It only has problems in it, because the detailed log is off.",
                "Protokoll gespeichert. Es enthält nur Probleme, weil das ausführliche Protokoll aus ist.");
    }

    private static String read(Context context, Uri file) throws IOException {
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        try (InputStream in = context.getContentResolver().openInputStream(file)) {
            if (in == null) {
                throw new IOException("No file");
            }
            byte[] part = new byte[16 * 1024];
            for (int n = in.read(part); n >= 0; n = in.read(part)) {
                text.write(part, 0, n);
                if (text.size() > ArtistChoices.MOST_CHARACTERS) {
                    throw new IllegalArgumentException("Too long");
                }
            }
        }
        ArtistChoices choices = ArtistChoices.read(new String(text.toByteArray(), StandardCharsets.UTF_8));
        int changed = ArtistFixInterceptor.importChoices(choices);
        Trace.i("Imported choices for " + choices.artists.size() + " artists, " + changed + " of them new or different");
        return changed == 0
                ? Look.text("Everything in this file is here already", "Alles aus dieser Datei ist schon da")
                : Look.text("Took over your choices for " + changed + " artists. Their pages are completed one after the other.",
                "Auswahl für " + changed + " Künstler übernommen. Ihre Seiten werden nach und nach vervollständigt.");
    }

    private static void tell(Context context, String message) {
        Look.MAIN.post(() -> Toast.makeText(context, message, Toast.LENGTH_LONG).show());
    }
}
