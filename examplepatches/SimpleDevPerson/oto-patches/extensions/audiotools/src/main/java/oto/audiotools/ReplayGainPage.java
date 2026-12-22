package oto.audiotools;

import android.app.Dialog;
import android.content.ContentUris;
import android.content.Intent;
import android.content.IntentSender;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.OperationCanceledException;
import android.os.SystemClock;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;
import android.provider.MediaStore;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import oto.settings.OtoDialogs;

import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public final class ReplayGainPage extends ToolPage {
    private static final int PICK = 1, FOLDER = 2, RECOVER = 3, AUTHORIZE = 4, ROWS = 40, MAX_GRANTS = 2000;
    private static final Pattern AUDIO_EXTENSION =
            Pattern.compile("\\.(flac|mp3|m4a|aac|ogg|opus|wav|aiff?|ape|wma|wv)$", Pattern.CASE_INSENSITIVE);
    private static final long UPDATE_INTERVAL_MS = 150;
    private final List<Track> tracks = new ArrayList<>();
    private CancellationSignal operation;
    private int first;
    private String progress = "Seleziona i file audio o una cartella della raccolta.";
    private TextView progressTitle;
    private TextView progressDetail;
    private ProgressBar progressBar;
    private View cancelButton;
    private long lastUpdate;
    private List<Track> pendingWrite;
    private final ArrayDeque<Uri> pendingGrants = new ArrayDeque<>();

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (GainResults.file(this).getBaseFile().exists()) {
            start("Caricamento dei risultati salvati…", false, cancellation -> {
                List<Track> saved = GainResults.load(this);
                showResults(saved);
                return saved.size() + " brani nell’ultima scansione";
            });
        }
    }

    @Override String title() {
        return "Tag ReplayGain";
    }

    @Override void render() {
        page.removeAllViews();
        LinearLayout selection = section(page, "File audio");
        if (operation != null) {
            View status = row(selection, "Elaborazione in corso", progress, null);
            progressTitle = status.findViewById(0x7f0a03c5);
            progressDetail = status.findViewById(0x7f0a03c2);
            progressDetail.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setIndeterminate(true);
            progressBar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams barLayout = new LinearLayout.LayoutParams(-1, dp(this, 12));
            barLayout.setMarginStart(dp(this, 16));
            barLayout.setMarginEnd(dp(this, 16));
            selection.addView(progressBar, barLayout);
            cancelButton = row(selection, "Interrompi", null, view -> cancelOperation());
            return;
        }
        progressTitle = null;
        progressDetail = null;
        progressBar = null;
        cancelButton = null;
        row(selection, "Stato", progress, null);
        if (GainFiles.hasBackup(this)) {
            row(selection, "Esporta copia di sicurezza", "Disponibile dopo una scrittura interrotta.", view -> {
                String name = getSharedPreferences("oto_gain_backup", 0).getString("name", "brano");
                createFile(RECOVER, "application/octet-stream", "backup-" + name);
            });
        }
        row(selection, "Scansiona la libreria di Oto", "Usa i brani delle cartelle attive nel lettore.",
                view -> start("Lettura della libreria di Oto…", true, this::inspectLibrary));
        row(selection, "Seleziona brani", "Puoi selezionare più file.", view -> pickAudio(PICK, true, true));
        row(selection, "Seleziona cartella", "Include le sottocartelle.", view -> openPicker(
                new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION), FOLDER));

        long missing = tracks.stream().filter(Track::missing).count();
        if (missing > 0) {
            LinearLayout actions = section(page, "Scrittura");
            row(actions, "Aggiungi i tag mancanti", missing + " brani senza gain del brano", view -> confirm(null));
        }
        if (tracks.isEmpty()) return;
        LinearLayout results = section(page, "Tag esistenti");
        if (first > 0) row(results, "Pagina precedente", null, view -> paginate(-ROWS));
        int end = Math.min(first + ROWS, tracks.size());
        for (int i = first; i < end; i++) {
            Track track = tracks.get(i);
            String details = track.tags == null ? "" : track.tags.details();
            if (track.message != null) details = details.isEmpty() ? track.message : track.message + "\n" + details;
            row(results, track.name, details, track.missing() ? view -> confirm(track) : null);
        }
        if (end < tracks.size()) row(results, "Pagina successiva", end + " di " + tracks.size(), view -> paginate(ROWS));
    }

    private void paginate(int direction) {
        first += direction;
        render();
        page.requestRectangleOnScreen(new android.graphics.Rect(0, 0, page.getWidth(), 1), true);
    }

    private void confirm(Track track) {
        if (GainFiles.hasBackup(this)) {
            toast(this, "Esporta la copia di sicurezza prima di continuare.");
            return;
        }
        Dialog dialog = OtoDialogs.show(this, track == null ? "Aggiungere il ReplayGain?" : track.name,
                "Scrive gain e picco nei metadati dei file originali. I tag ReplayGain esistenti vengono conservati.",
                null, "Annulla", null, "Scrivi tag");
        dialog.findViewById(android.R.id.button1).setOnClickListener(view -> {
            dialog.dismiss();
            authorizeWrite(track);
        });
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == AUTHORIZE) {
            if (pendingWrite == null) return;
            if (result == RESULT_OK) requestWriteAccess();
            else {
                pendingWrite = null;
                pendingGrants.clear();
                toast(this, "Modifica dei file annullata");
            }
            return;
        }
        if (result != RESULT_OK || data == null || operation != null) return;
        if (request == RECOVER && data.getData() != null) {
            start("Esportazione della copia di sicurezza…", false, cancellation -> {
                GainFiles.exportBackup(this, data.getData());
                return "Copia di sicurezza esportata.";
            });
        } else if (request == PICK || request == FOLDER) {
            rememberAccess(data);
            start(request == FOLDER ? "Apertura della cartella…" : "Apertura dei file…", true,
                    cancellation -> inspect(data, request == FOLDER, cancellation));
        }
    }

    private void rememberAccess(Intent data) {
        int flags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        if (flags == 0) return;
        for (Uri uri : selected(data)) {
            try {
                getContentResolver().takePersistableUriPermission(uri, flags);
            } catch (SecurityException ignored) {
                // Some document providers only grant access for the current visit.
            }
        }
    }

    private String inspectLibrary(CancellationSignal cancellation) throws Exception {
        List<Track> files = new ArrayList<>();
        for (OtoLibrary.Song song : OtoLibrary.snapshot(cancellation)) {
            files.add(new Track(song.uri, song.title, song.path));
        }
        return inspectFiles(files, cancellation);
    }

    private String inspect(Intent data, boolean folder, CancellationSignal cancellation) throws Exception {
        List<Track> files = new ArrayList<>();
        try {
            if (folder) scanFolder(data.getData(), files, cancellation);
            else for (Uri file : selected(data)) files.add(new Track(file, null));
        } catch (OperationCanceledException error) {
            if (!cancellation.isCanceled()) throw error;
        }
        return inspectFiles(files, cancellation);
    }

    private String inspectFiles(List<Track> files, CancellationSignal cancellation) throws Exception {
        GainFiles gain = new GainFiles(this);
        List<Track> found = new ArrayList<>();
        int failures = 0;
        try {
            for (Track file : files) {
                cancellation.throwIfCanceled();
                Track track = file.name == null
                        ? new Track(file.file, AudioDocuments.name(getContentResolver(), file.file, cancellation)) : file;
                update(cancellation, "Lettura dei tag", counts(found.size(), files.size(), failures) + "\n" + track.name,
                        found.size(), files.size(), found.isEmpty());
                try {
                    track.tags = gain.read(track.file, cancellation);
                } catch (OperationCanceledException error) {
                    throw error;
                } catch (Exception error) {
                    track.message = description(error, "Impossibile leggere i tag");
                    failures++;
                }
                found.add(track);
            }
        } catch (OperationCanceledException error) {
            if (!cancellation.isCanceled()) throw error;
        }
        String summary = counts(found.size(), files.size(), failures) + (cancellation.isCanceled() ? " · ricerca interrotta" : "");
        if (found.isEmpty() && cancellation.isCanceled()) return summary;
        boolean saved = saveResults(found);
        showResults(found);
        return summary + (saved ? "" : " · salvataggio non riuscito");
    }

    private void showResults(List<Track> results) {
        ui(() -> {
            tracks.clear();
            tracks.addAll(results);
            first = 0;
        });
    }

    private boolean saveResults(List<Track> results) {
        try {
            GainResults.save(this, results);
            return true;
        } catch (IOException | RuntimeException error) {
            return false;
        }
    }

    private void scanFolder(Uri tree, List<Track> files, CancellationSignal cancellation) throws IOException {
        if (tree == null) throw new IOException("Cartella non disponibile");
        Set<String> visited = new HashSet<>();
        Set<String> audioIds = new HashSet<>();
        ArrayDeque<Folder> pending = new ArrayDeque<>();
        pending.add(new Folder(DocumentsContract.getTreeDocumentId(tree), "Cartella selezionata"));
        String[] columns = {Document.COLUMN_DOCUMENT_ID, Document.COLUMN_MIME_TYPE, Document.COLUMN_DISPLAY_NAME};
        while (!pending.isEmpty()) {
            cancellation.throwIfCanceled();
            Folder parent = pending.remove();
            if (!visited.add(parent.id)) continue;
            discovery(cancellation, files.size(), visited.size(), parent.name, visited.size() == 1);
            Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, parent.id);
            try (Cursor cursor = getContentResolver().query(children, columns, null, null, null, cancellation)) {
                if (cursor == null) throw new IOException("Impossibile leggere la cartella");
                while (cursor.moveToNext()) {
                    cancellation.throwIfCanceled();
                    String id = cursor.getString(0);
                    String type = cursor.getString(1);
                    String name = cursor.getString(2);
                    if (id == null) continue;
                    if (Document.MIME_TYPE_DIR.equals(type)) pending.add(new Folder(id, name));
                    else if (isAudio(type, name) && audioIds.add(id)) {
                        files.add(new Track(DocumentsContract.buildDocumentUriUsingTree(tree, id),
                                name == null ? "Brano" : name));
                        discovery(cancellation, files.size(), visited.size(), parent.name, files.size() == 1);
                    }
                }
            }
        }
    }

    private void discovery(CancellationSignal cancellation, int files, int folders, String folder, boolean force) {
        update(cancellation, "Ricerca dei file audio",
                files + " brani trovati · " + folders + " cartelle visitate" + (folder == null ? "" : "\n" + folder),
                0, 0, force);
    }

    private static boolean isAudio(String mime, String name) {
        return (mime != null && mime.startsWith("audio/"))
                || (name != null && AUDIO_EXTENSION.matcher(name).find());
    }

    private void authorizeWrite(Track only) {
        List<Track> pending = new ArrayList<>();
        for (Track track : tracks) {
            if ((only == null || only == track) && track.missing()) pending.add(track);
        }
        if (Build.VERSION.SDK_INT < 30 && pending.stream().anyMatch(track -> track.path != null)) {
            toast(this, "Per modificare questi brani su questa versione di Android, seleziona la loro cartella.");
            return;
        }
        try {
            pendingGrants.clear();
            for (Track track : pending) if (track.path != null) pendingGrants.add(writeUri(track));
            pendingWrite = pending;
            requestWriteAccess();
        } catch (RuntimeException error) {
            pendingGrants.clear();
            pendingWrite = null;
            toast(this, "Impossibile richiedere l’accesso in scrittura ai file");
        }
    }

    private Uri writeUri(Track track) {
        if (track.path == null || Build.VERSION.SDK_INT < 30) return track.file;
        StorageVolume volume = getSystemService(StorageManager.class).getStorageVolume(new File(track.path));
        String name = volume == null ? null : volume.getMediaStoreVolumeName();
        return name == null ? track.file : ContentUris.withAppendedId(
                MediaStore.Audio.Media.getContentUri(name), ContentUris.parseId(track.file));
    }

    private void requestWriteAccess() {
        if (pendingGrants.isEmpty()) {
            List<Track> pending = pendingWrite;
            pendingWrite = null;
            if (pending != null && !pending.isEmpty()) writeMissing(pending);
            return;
        }
        if (Build.VERSION.SDK_INT < 30) return;
        List<Uri> batch = new ArrayList<>();
        while (!pendingGrants.isEmpty() && batch.size() < MAX_GRANTS) batch.add(pendingGrants.remove());
        try {
            IntentSender request = MediaStore.createWriteRequest(getContentResolver(), batch).getIntentSender();
            startIntentSenderForResult(request, AUTHORIZE, null, 0, 0, 0);
        } catch (IntentSender.SendIntentException | RuntimeException error) {
            pendingWrite = null;
            pendingGrants.clear();
            toast(this, "Impossibile richiedere l’accesso in scrittura ai file");
        }
    }

    private void writeMissing(List<Track> pending) {
        start("Analisi del volume…", true, cancellation -> {
            GainFiles gain = new GainFiles(this);
            Map<Uri, String> current = new HashMap<>();
            if (pending.get(0).path != null) {
                for (OtoLibrary.Song song : OtoLibrary.snapshot(cancellation)) current.put(song.uri, song.path);
            }
            int written = 0;
            int errors = 0;
            for (Track track : pending) {
                if (cancellation.isCanceled() || GainFiles.hasBackup(this)) break;
                update(cancellation, "Analisi e scrittura dei tag",
                        counts(written + errors, pending.size(), errors) + "\n" + track.name,
                        written + errors, pending.size(), true);
                try {
                    if (track.path != null && !track.path.equals(current.get(track.file))) {
                        throw new IOException("Brano assente dalla libreria attiva. Ripeti la scansione.");
                    }
                    track.tags = gain.add(writeUri(track), track.name);
                    track.message = null;
                    written++;
                } catch (Exception error) {
                    track.message = description(error, "Impossibile scrivere i tag");
                    errors++;
                }
            }
            boolean saved = saveResults(tracks);
            return written + " brani con gain · " + errors + " errori"
                    + (written + errors < pending.size() ? " · elaborazione interrotta" : "")
                    + (saved ? "" : " · salvataggio non riuscito");
        });
    }

    private static String counts(int completed, int total, int failures) {
        return completed + " di " + total + " brani elaborati" + (failures == 0 ? "" : " · " + failures + " errori");
    }

    private void update(CancellationSignal cancellation, String title, String message, int completed, int total, boolean force) {
        long now = SystemClock.elapsedRealtime();
        if (!force && now - lastUpdate < UPDATE_INTERVAL_MS) return;
        lastUpdate = now;
        ui(() -> {
            if (operation != cancellation || cancellation.isCanceled()) return;
            progressTitle.setText(title);
            progressDetail.setText(message);
            progressBar.setIndeterminate(total <= 0);
            if (total > 0) {
                progressBar.setMax(total);
                progressBar.setProgress(completed);
            }
        });
    }

    private void cancelOperation() {
        CancellationSignal cancellation = operation;
        if (cancellation == null || cancellation.isCanceled()) return;
        progressTitle.setText("Interruzione in corso");
        progressDetail.setText("Attendo la fine dell’operazione sul file corrente.");
        cancelButton.setEnabled(false);
        cancellation.cancel();
    }

    private void start(String message, boolean cancellable, Work task) {
        CancellationSignal cancellation = new CancellationSignal();
        operation = cancellation;
        progress = message;
        render();
        cancelButton.setVisibility(cancellable ? View.VISIBLE : View.GONE);
        worker.execute(() -> {
            lastUpdate = 0;
            String result;
            try {
                result = task.run(cancellation);
            } catch (Exception | LinkageError error) {
                result = cancellation.isCanceled() ? "Elaborazione interrotta" : description(error, "Operazione non riuscita");
            }
            String summary = result;
            ui(() -> {
                progress = summary;
                operation = null;
                render();
            });
        });
    }

    private static String description(Throwable error, String fallback) {
        return error instanceof IOException && error.getMessage() != null ? error.getMessage() : fallback;
    }

    @Override protected void onDestroy() {
        if (operation != null) operation.cancel();
        super.onDestroy();
    }

    private interface Work {
        String run(CancellationSignal cancellation) throws Exception;
    }

    private static final class Folder {
        final String id;
        final String name;

        Folder(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    static final class Track {
        final Uri file;
        final String name;
        final String path;
        GainFiles.Tags tags;
        String message;

        Track(Uri file, String name) {
            this(file, name, null);
        }

        Track(Uri file, String name, String path) {
            this.file = file;
            this.name = name;
            this.path = path;
        }

        boolean missing() {
            return tags != null && !tags.hasTrackGain();
        }
    }
}
