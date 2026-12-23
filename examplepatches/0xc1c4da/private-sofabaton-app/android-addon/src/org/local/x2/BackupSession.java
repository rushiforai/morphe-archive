package org.local.x2;

import android.content.ContentResolver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

/** Retained only across configuration changes. No persistable grants or saved jobs. */
final class BackupSession {
    interface Listener { void changed(); }
    static final class Row {
        final String title, detail;
        final String[] choices;
        final int selected;

        Row(Merge.Entry entry) {
            title = (entry.item.activity ? "Activity" : "Device") + " #" + entry.item.id + " · " + entry.item.name();
            detail = entry.action + ": " + entry.reason;
            choices = entry.labels.toArray(new String[0]);
            selected = entry.selected;
        }
    }

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final HubPort port;
    private Listener listener;
    private Merge plan;
    private Uri source;
    private volatile HubBackupAdapter active;
    private volatile boolean closed;
    boolean busy, writing, canApply;
    String status = "";
    List<Row> rows = Collections.emptyList();

    BackupSession() {
        try {
            port = (HubPort)Class.forName("org.local.x2.StockHub").getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing X2 adapter", e);
        }
    }

    boolean connected() { return !closed && port.identity() != null; }
    void listen(Listener l) { listener = l; }
    private void notifyUI() { if (listener != null) listener.changed(); }
    void cancel() {
        HubBackupAdapter adapter = active;
        if (adapter != null) {
            adapter.cancel();
            status = "Stopping after the current operation…";
            notifyUI();
        }
    }
    void close() {
        listener = null;
        closed = true;
        cancel();
        worker.shutdown();
    }

    private static Snapshot read(ContentResolver resolver, Uri uri, char[] password) throws Exception {
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) throw new IOException();
            byte[] clear = Archive.read(in,password);
            try { return Snapshot.decode(clear); }
            finally { Arrays.fill(clear,(byte)0); }
        }
    }

    private static void save(ContentResolver resolver, Uri uri, char[] password, Snapshot snapshot)
            throws Exception {
        String encoded = snapshot.encode();
        byte[] clear = encoded.getBytes(StandardCharsets.UTF_8);
        try (OutputStream out = resolver.openOutputStream(uri,"wt")) {
            if (out == null) throw new IOException();
            Archive.write(out,password,clear);
        } finally {
            Arrays.fill(clear,(byte)0);
        }
        if (!encoded.equals(read(resolver,uri,password).encode())) throw new IOException();
    }

    private void progress(String message) {
        main.post(() -> {
            if (!closed && busy) {
                status = message;
                notifyUI();
            }
        });
    }

    private void finish(Merge next, String message) {
        main.post(() -> {
            active = null;
            if (closed) return;
            plan = next;
            busy = writing = false;
            status = message;
            List<Row> fresh = new ArrayList<>();
            if (next != null) for (Merge.Entry entry : next.entries) fresh.add(new Row(entry));
            rows = fresh;
            canApply = next != null && next.ready();
            notifyUI();
        });
    }

    private enum Task { EXPORT, PREVIEW, APPLY }
    void exportTo(ContentResolver resolver, Uri dst, char[] password) { start(Task.EXPORT,resolver,dst,password); }
    void preview(ContentResolver resolver, Uri src, char[] password) { start(Task.PREVIEW,resolver,src,password); }
    void apply(ContentResolver resolver, Uri dst, char[] password) { start(Task.APPLY,resolver,dst,password); }

    private void start(Task task, ContentResolver resolver, Uri uri, char[] password) {
        if (closed || busy || !FeaturePolicy.enabled("backup") || uri == null
                || !"content".equals(uri.getScheme()) || (task == Task.APPLY && !canApply)) {
            Arrays.fill(password,'\0');
            return;
        }
        if (task == Task.APPLY && uri.equals(source)) {
            Arrays.fill(password,'\0');
            status = "Choose a different safety file. No changes made.";
            notifyUI();
            return;
        }
        HubBackupAdapter adapter;
        try {
            adapter = new HubBackupAdapter(port,main::post,port.identity(),this::progress,30000);
        } catch (IOException e) {
            Arrays.fill(password,'\0');
            status = "X2 busy or disconnected. Reconnect and try again.";
            notifyUI();
            return;
        }
        active = adapter;
        busy = true;
        writing = task == Task.APPLY;
        canApply = false;
        Merge selected = plan;
        plan = null;
        rows = Collections.emptyList();
        if (task == Task.PREVIEW) source = uri;
        status = task == Task.PREVIEW ? "Authenticating backup…" :
                writing ? "Creating and verifying safety copy…" : "Reading X2…";
        notifyUI();
        worker.execute(() -> {
            Merge next = null;
            String message;
            try (HubBackupAdapter job = adapter) {
                job.check();
                if (task == Task.EXPORT) {
                    Snapshot snapshot = job.snapshot();
                    progress("Encrypting and verifying…");
                    save(resolver,uri,password,snapshot);
                    int excluded = 0;
                    for (Snapshot.Item item : snapshot.items.values()) if (item.excluded) excluded++;
                    message = "Verified encrypted backup. Excluded records: " + excluded + ".";
                } else if (task == Task.PREVIEW) {
                    Snapshot file = read(resolver,uri,password);
                    next = new Merge(file,job.snapshot(),Collections.emptyMap());
                    message = next.summary();
                } else {
                    job.apply(selected, snapshot -> save(resolver,uri,password,snapshot));
                    message = "Verified and synchronized. Acknowledged operations: " + job.acknowledged + ".";
                }
            } catch (Exception failure) {
                next = null;
                if (adapter.dispatched) {
                    message = "Merge incomplete. " + adapter.acknowledged + " operation(s) acknowledged; "
                            + "the last change may have taken effect. Reconnect and preview again. No rollback performed.";
                } else if (failure instanceof InterruptedException) {
                    message = "Cancelled. No hub writes.";
                } else if (failure instanceof TimeoutException || failure instanceof ExecutionException) {
                    message = "X2 timed out or returned incomplete data. Reconnect and retry. No hub writes.";
                } else if (task == Task.PREVIEW) {
                    message = "Cannot preview. Check the passphrase, file, format and X2 configuration. No hub writes.";
                } else {
                    message = "Could not verify the file or current X2 configuration. No hub writes. Start again.";
                }
            } finally {
                Arrays.fill(password,'\0');
            }
            finish(next,message);
        });
    }

    void choose(int index, int choice) {
        if (busy || closed || plan == null || index < 0 || index >= rows.size()) return;
        Merge current = plan;
        Merge.Entry entry = current.entries.get(index);
        if (choice < 0 || choice >= entry.options.size() || choice == entry.selected) return;
        Map<Integer,Integer> choices = new HashMap<>(current.choices);
        choices.put(entry.item.id,entry.options.get(choice));
        busy = true;
        canApply = false;
        status = "Checking dependencies…";
        notifyUI();
        worker.execute(() -> {
            try {
                Merge next = new Merge(current.source,current.target,choices);
                finish(next,next.summary());
            } catch (Exception e) {
                finish(null,"Cannot validate this selection. Preview again.");
            }
        });
    }
}
