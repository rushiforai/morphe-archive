/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.text.format.Formatter;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.mix.extension.syncforreddit.Fragments;
import app.morphe.extension.shared.Utils;

/** The Translation screen's rows for the phone's languages, which can be downloaded or removed, and for the cache. */
@SuppressWarnings("unused")
public final class TranslationSettingsUi {
    private static final String TAG = "MixTranslate";
    private static final String MODELS_KEY = "morphe_translate_models";
    private static final String CACHE_KEY = "morphe_translate_cache";
    // Where the translator keeps each language's model, in a folder named after its pair with English,
    // such as "en_es". English itself needs no model.
    private static final String MODELS_DIR = "com.google.mlkit.translate.models";
    private static final String ENGLISH = "en";
    private static final long DOWNLOAD_MS = 10 * 60_000;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private static WeakReference<Object> owner = new WeakReference<>(null);

    private TranslationSettingsUi() {
    }

    public static class PreferenceClickListener {
    }

    public static void remember(Object fragment) {
        owner = new WeakReference<>(fragment);
    }

    public static boolean clickKey(String key) {
        if (CACHE_KEY.equals(key)) {
            WORKER.execute(() -> {
                TranslationCache.clear();
                toast("Translation cache cleared");
                refresh();
            });
            return true;
        }
        if (!MODELS_KEY.equals(key) && !Translation.SKIP_KEY.equals(key)) return false;
        Object fragment = owner.get();
        Activity activity = fragment == null ? null : Fragments.activity(fragment);
        if (activity == null) return true;
        if (MODELS_KEY.equals(key)) showLanguages(activity);
        else showSkipped(activity);
        return true;
    }

    /** The summary of the row [key]. */
    public static String status(String key) {
        if (CACHE_KEY.equals(key)) return "Saved Google translations · " + bytes(TranslationCache.size());
        if (Translation.SKIP_KEY.equals(key)) return skippedStatus();
        return languagesStatus();
    }

    /** The languages auto-translate leaves alone, for the row's summary. */
    private static String skippedStatus() {
        List<String> names = new ArrayList<>();
        for (String code : Translation.skipped()) names.add(Translation.name(Utils.getContext(), code));
        return names.isEmpty() ? "None" : String.join(", ", names);
    }

    private static void showSkipped(Activity activity) {
        String[][] languages = languages(false);
        String[] codes = languages[1];
        Set<String> skipped = Translation.skipped();
        boolean[] chosen = new boolean[codes.length];
        for (int i = 0; i < codes.length; i++) chosen[i] = skipped.contains(codes[i]);
        new AlertDialog.Builder(activity)
                .setTitle("Don't auto-translate")
                .setMultiChoiceItems(languages[0], chosen, (dialog, which, checked) -> chosen[which] = checked)
                .setPositiveButton("Save", (dialog, which) -> {
                    Set<String> picked = new LinkedHashSet<>();
                    for (int i = 0; i < codes.length; i++) if (chosen[i]) picked.add(codes[i]);
                    Translation.setSkipped(picked);
                    AutoTranslation.redrawAll();
                    refresh();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** The downloaded languages, for the row's summary. */
    private static String languagesStatus() {
        List<String> names = new ArrayList<>();
        long bytes = 0;
        String[][] languages = languages(true);
        for (int i = 0; i < languages[0].length; i++) {
            File folder = folder(languages[1][i]);
            if (folder == null) continue;
            names.add(languages[0][i]);
            bytes += size(folder);
        }
        if (names.isEmpty()) return "None";
        return String.join(", ", names) + " · " + bytes(bytes);
    }

    private static void showLanguages(Activity activity) {
        String[][] languages = languages(true);
        String[] names = languages[0];
        String[] codes = languages[1];
        boolean[] downloaded = new boolean[codes.length];
        String[] labels = new String[codes.length];
        for (int i = 0; i < codes.length; i++) {
            File folder = folder(codes[i]);
            downloaded[i] = folder != null;
            labels[i] = folder == null ? names[i] : names[i] + " · " + bytes(size(folder));
        }
        boolean[] chosen = downloaded.clone();
        new AlertDialog.Builder(activity)
                .setTitle("Downloaded languages")
                .setMultiChoiceItems(labels, chosen, (dialog, which, checked) -> chosen[which] = checked)
                .setPositiveButton("Save", (dialog, which) -> {
                    for (int i = 0; i < codes.length; i++) {
                        if (chosen[i] && !downloaded[i]) download(codes[i], names[i]);
                        else if (!chosen[i] && downloaded[i]) remove(codes[i], names[i]);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static void download(String code, String name) {
        toast("Downloading " + name);
        WORKER.execute(() -> {
            try {
                Object client = TranslatorBridge.client(code, ENGLISH);
                TaskResult.await(TranslatorBridge.download(client), DOWNLOAD_MS, "download");
                toast(name + " downloaded");
            } catch (Exception error) {
                Log.w(TAG, "Language download failed: " + AutoTranslation.describe(error));
                toast("Couldn't download " + name);
            }
            refresh();
        });
    }

    private static void remove(String code, String name) {
        WORKER.execute(() -> {
            File folder = folder(code);
            if (folder != null) delete(folder);
            HtmlTranslator.forget(code);
            toast(name + " removed");
            refresh();
        });
    }

    private static void refresh() {
        Utils.runOnMainThread(() -> {
            Object fragment = owner.get();
            if (fragment != null) refreshNative(fragment);
        });
    }

    private static String bytes(long size) {
        return Formatter.formatShortFileSize(Utils.getContext(), size);
    }

    private static void toast(String text) {
        Utils.runOnMainThread(() -> Toast.makeText(Utils.getContext(), text, Toast.LENGTH_SHORT).show());
    }

    /** The names and codes of the languages listed under Translate to, only those needing a model when [needModel]. */
    private static String[][] languages(boolean needModel) {
        Context context = Utils.getContext();
        String[] names = Translation.array(context, Translation.LANGUAGE_NAMES);
        String[] codes = Translation.array(context, Translation.LANGUAGE_CODES);
        List<String> keptNames = new ArrayList<>();
        List<String> keptCodes = new ArrayList<>();
        for (int i = 0; i < codes.length; i++) {
            // The phone's language entry, and English, which needs no model.
            if (codes[i].isEmpty() || needModel && codes[i].equals(ENGLISH)) continue;
            keptNames.add(names[i]);
            keptCodes.add(codes[i]);
        }
        return new String[][]{keptNames.toArray(new String[0]), keptCodes.toArray(new String[0])};
    }

    /** The folder of the language [code]'s model, or null when it isn't downloaded. */
    private static File folder(String code) {
        File[] folders = new File(Utils.getContext().getNoBackupFilesDir(), MODELS_DIR).listFiles();
        if (folders == null) return null;
        String pair = ENGLISH + '_' + code;
        String reversed = code + '_' + ENGLISH;
        for (File folder : folders) {
            String name = folder.getName().toLowerCase(Locale.ROOT);
            if (folder.isDirectory() && (name.equals(pair) || name.equals(reversed)) && size(folder) > 0) return folder;
        }
        return null;
    }

    private static long size(File file) {
        if (file.isFile()) return file.length();
        File[] children = file.listFiles();
        long total = 0;
        if (children != null) for (File child : children) total += size(child);
        return total;
    }

    private static void delete(File file) {
        File[] children = file.listFiles();
        if (children != null) for (File child : children) delete(child);
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    public static void refreshNative(Object fragment) {
        throw new UnsupportedOperationException();
    }
}
