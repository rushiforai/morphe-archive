package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import app.voidhack.extension.applemusic.shared.LibraryStrings;
import app.voidhack.extension.applemusic.shared.MusicLibrary;

import android.app.Activity;
import android.app.Dialog;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistBackupArchive.BackupBundle;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistBackupArchive.RemapResult;

@SuppressWarnings("deprecation")
public final class SmartPlaylistBackup extends Fragment {
    private static final String TAG = "VoidhackSmartPlaylistBackup";
    private static final int EXPORT = 0x5644, IMPORT = 0x5645;
    private static final Executor WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private int pending;
    private Runnable pendingChanged;

    static void exportAll(Activity activity) {
        if (!alive(activity)) return;
        if (SmartPlaylistStore.saved(activity).isEmpty()) {
            toast(activity, "empty");
            return;
        }
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm", Locale.ROOT));
        launch(activity, EXPORT, new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .setType("application/zip").putExtra(Intent.EXTRA_TITLE, "nich87-smart-playlists-" + date + ".zip"), null);
    }

    static void importBackup(Activity activity, Runnable changed) {
        if (!alive(activity)) return;
        launch(activity, IMPORT, new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                        "application/zip", "application/octet-stream", "application/json"}), changed);
    }

    private static boolean alive(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private static void launch(Activity activity, int request, Intent intent, Runnable changed) {
        FragmentManager manager = activity.getFragmentManager();
        SmartPlaylistBackup picker = (SmartPlaylistBackup) manager.findFragmentByTag(TAG);
        if (picker == null) picker = new SmartPlaylistBackup();
        if (picker.pending != 0) return;
        try {
            if (!picker.isAdded()) manager.beginTransaction().add(picker, TAG).commitNow();
            picker.pending = request;
            picker.pendingChanged = changed;
            picker.startActivityForResult(intent.addCategory(Intent.CATEGORY_OPENABLE), request);
        } catch (RuntimeException error) {
            picker.pending = 0;
            picker.pendingChanged = null;
            failed(activity, request, error);
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) pending = state.getInt("request");
    }

    @Override public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("request", pending);
    }

    @Override public void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (pending == 0 || request != pending) return;
        Runnable changed = pendingChanged;
        pending = 0;
        pendingChanged = null;
        Activity activity = getActivity();
        if (!alive(activity) || result != Activity.RESULT_OK) return;
        Context context = activity.getApplicationContext();
        Uri uri = data == null ? null : data.getData();
        if (uri == null || !ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            failed(context, request, new IOException("Missing backup document"));
            return;
        }
        WORKER.execute(() -> {
            try {
                if (request == EXPORT) export(context, uri);
                else prepare(context, activity, uri, changed);
            } catch (IOException | RuntimeException | OutOfMemoryError error) {
                MAIN.post(() -> failed(context, request, error));
            }
        });
    }

    private static Map<Long, String> sources() {
        try {
            return SmartPlaylistLibrary.sources(new MusicLibrary(new AtomicBoolean()));
        } catch (IOException | ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return Collections.emptyMap();
        }
    }

    private static Map<Long, String> referencedSources(List<SmartPlaylist> rules) {
        Map<Long, String> all = sources();
        Set<Long> referenced = new HashSet<>();
        for (SmartPlaylist rule : rules) referenced.addAll(rule.referencedPlaylistPids());
        all.keySet().retainAll(referenced);
        return all;
    }

    private static void export(Context context, Uri uri) throws IOException {
        List<SmartPlaylist> rules = SmartPlaylistStore.saved(context);
        if (rules.isEmpty()) {
            MAIN.post(() -> toast(context, "empty"));
            return;
        }
        List<String> pins = SmartPlaylistStore.pinnedOrder(context);
        Map<String, byte[]> images = new LinkedHashMap<>();
        long remaining = SmartPlaylistBackupArchive.MAX_TOTAL_BYTES;
        for (SmartPlaylist rule : rules) {
            File file = SmartPlaylistArtwork.file(context, rule.id);
            if (file == null) continue;
            if (file.length() > Math.min(remaining, SmartPlaylistBackupArchive.MAX_ARTWORK_BYTES)) {
                throw new IOException("Artwork exceeds backup limit");
            }
            byte[] image = Files.readAllBytes(file.toPath());
            remaining -= image.length;
            images.put(rule.id, image);
        }
        SmartPlaylistStore.writeBackup(context, uri,
                new BackupBundle(System.currentTimeMillis(), rules, pins, referencedSources(rules), images));
        int count = rules.size(), covers = images.size();
        MAIN.post(() -> toast(context, "exported", count, covers));
    }

    private static void prepare(Context context, Activity activity, Uri uri, Runnable changed) throws IOException {
        BackupBundle bundle = SmartPlaylistStore.readBackup(context, uri);
        if (bundle.playlists.isEmpty()) throw new IOException("Empty backup");
        RemapResult remapped = SmartPlaylistBackupArchive.remapSources(bundle.playlists, bundle.sourcePlaylists, sources());
        Restore restore = new Restore(remapped, bundle.pinnedIds);
        boolean posted = false;
        try {
            for (SmartPlaylist rule : remapped.playlists) {
                byte[] image = bundle.artworkBytes.get(rule.id);
                if (image == null && rule.cover != null) image = render(rule, context);
                if (image != null) restore.staged.put(rule.id, SmartPlaylistArtwork.stageEncodedImage(context, image));
            }
            posted = MAIN.post(() -> {
                if (!alive(activity)) {
                    restore.cleanup();
                    return;
                }
                try {
                    restore.confirm(activity, changed);
                } catch (RuntimeException error) {
                    restore.cleanup();
                    failed(context, IMPORT, error);
                }
            });
        } finally {
            if (!posted) restore.cleanup();
        }
    }

    private static byte[] render(SmartPlaylist rule, Context context) throws IOException {
        Bitmap bitmap = SmartPlaylistCoverRenderer.render(context, rule.cover.expression, rule.cover.colors,
                rule.name, 1024);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            // Use a lossless intermediate. stageEncodedImage writes the final 1024px JPEG.
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) throw new IOException("Cover encoding failed");
            return out.toByteArray();
        } finally {
            bitmap.recycle();
        }
    }

    // Retain only validated rules and staged files while the sheet is open, never the archive bytes.
    private static final class Restore {
        final RemapResult result;
        final List<String> pins;
        final Map<String, File> staged = new LinkedHashMap<>();

        Restore(RemapResult result, List<String> pins) {
            this.result = result;
            this.pins = pins;
        }

        void cleanup() {
            for (File file : staged.values()) file.delete();
            staged.clear();
        }

        private String notes(Context context, boolean restored) {
            String notes = "";
            if (result.remappedReferences > 0) {
                notes += "\n" + label(context, "confirm_remapped", result.remappedReferences);
            }
            if (result.unresolvedReferences > 0) {
                notes += "\n" + label(context, restored ? "restored_unresolved" : "confirm_unresolved",
                        result.unresolvedReferences);
            }
            return notes;
        }

        void confirm(Activity activity, Runnable changed) {
            SmartPlaylistStyle ui = new SmartPlaylistStyle(activity);
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);
            ScrollView scroll = new ScrollView(activity);
            if (Build.VERSION.SDK_INT >= 29) scroll.setForceDarkAllowed(false);
            int inset = ui.dp(12);
            scroll.setPadding(inset, inset, inset, inset);
            LinearLayout card = ui.group(true);
            card.setBackground(ui.shape(ui.card, 24, ui.rim));
            card.setPadding(ui.dp(18), ui.dp(22), ui.dp(18), ui.dp(14));
            scroll.addView(card);
            card.addView(ui.label(label(activity, "confirm_title"), 19, ui.primary, true));
            boolean existing = !SmartPlaylistStore.saved(activity).isEmpty();
            String summary = label(activity, "confirm_summary", result.playlists.size(), staged.size(), pins.size())
                    + notes(activity, false);
            if (existing) summary += "\n\n" + label(activity, "options");
            TextView detail = ui.label(summary, 14, ui.secondary, false);
            detail.setLineSpacing(0, 1.25f);
            detail.setPadding(0, ui.dp(8), 0, ui.dp(10));
            card.addView(detail);
            button(card, ui, label(activity, existing ? "merge" : "restore"), ui.accent,
                    Color.luminance(ui.accent) > .179 ? Color.BLACK : Color.WHITE,
                    () -> apply(activity, dialog, changed, false));
            if (existing) button(card, ui, label(activity, "replace"), ui.rose, ui.roseText,
                    () -> apply(activity, dialog, changed, true));
            button(card, ui, activity.getString(android.R.string.cancel), ui.divider, ui.primary, dialog::cancel);
            dialog.setContentView(scroll);
            Window window = dialog.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.BOTTOM);
            window.setDimAmount(.6f);
            window.setWindowAnimations(android.R.style.Animation_Dialog);
            dialog.show();
            new SmartPlaylistDialog(activity, dialog, null, this::cleanup);
            window.setLayout(Math.min(ui.dp(500), activity.getResources().getDisplayMetrics().widthPixels), -2);
        }

        private void button(LinearLayout card, SmartPlaylistStyle ui, String title, int fill, int ink, Runnable run) {
            TextView button = ui.label(title, 16, ink, true);
            button.setGravity(Gravity.CENTER);
            button.setMinimumHeight(ui.dp(48));
            button.setBackground(ui.button(fill, 24, 0));
            button.setFocusable(true);
            button.setOnClickListener(v -> run.run());
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.topMargin = ui.dp(10);
            card.addView(button, p);
        }

        private void apply(Activity activity, Dialog dialog, Runnable changed, boolean replaceAll) {
            if (!dialog.isShowing() || !alive(activity)) return;
            Context context = activity.getApplicationContext();
            boolean committed = false;
            try {
                committed = SmartPlaylistStore.applyRestoreAtomic(context, result.playlists, pins, replaceAll, staged);
                if (!committed) return;
                Toast.makeText(context, label(context, "restored", result.playlists.size()) + notes(context, true), Toast.LENGTH_LONG).show();
            } catch (RuntimeException error) {
                failed(context, IMPORT, error);
            } finally {
                cleanup();
                dialog.dismiss();
                if (committed && changed != null && alive(activity)) changed.run();
            }
        }
    }

    private static String label(Context context, String key, Object... args) {
        return LibraryStrings.text(context, "smart_backup_" + key, args);
    }

    private static void toast(Context context, String key, Object... args) {
        Toast.makeText(context, label(context, key, args), Toast.LENGTH_LONG).show();
    }

    private static void failed(Context context, int request, Throwable error) {
        PatchLog.w("SmartPlaylists", "Backup operation failed", error);
        toast(context, request == EXPORT ? "export_failed" : "import_failed");
    }
}
