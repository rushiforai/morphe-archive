package com.akshaykadam.pixelboard.extension.rambler;

import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.util.AtomicFile;
import android.view.View;
import android.view.inputmethod.*;
import java.io.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.List;
import java.util.concurrent.*;

/** Clipboard Recent | History runtime called by hash-pinned rc4 hooks; swallows all Throwables to stay fail-safe. */
public final class GboardRamblerClipHistory {
    private static final String FILE = "rambler_clip_history";
    private static final int OPT_IN_PREF = 0x7f140911; // "clipboard_opt_in" in pinned rc4 resources
    private static volatile WeakReference<InputMethodService> ime = new WeakReference<>(null);
    private static volatile Handler main;
    private static volatile ExecutorService io;
    private static ClipHistoryStore store; // IO thread only
    private static WeakReference<ClipHistoryPanel> panel = new WeakReference<>(null); // main thread only
    private static final ClipHistoryPolicy.PrivateWindow PRIVATE = new ClipHistoryPolicy.PrivateWindow(); // main thread
    private interface StoreTask { void run(ClipHistoryStore history) throws Exception; }
    private GboardRamblerClipHistory() {}

    public static void start(InputMethodService service, EditorInfo info) {
        try {
            ime = new WeakReference<>(service);
            long now = SystemClock.elapsedRealtime();
            boolean priv = info == null || ClipHistoryPolicy.privateEditor(info.inputType, info.imeOptions) || incognito(service);
            if (priv) PRIVATE.enter(now); else PRIVATE.leave(now);
            if (panel.get() != null && (priv || !showable(service))) closePanel();
        } catch (Throwable ignored) { try { PRIVATE.enter(SystemClock.elapsedRealtime()); } catch (Throwable alsoIgnored) {} closePanel(); }
    }

    public static void finish() {
        try { ime = new WeakReference<>(null); PRIVATE.leave(SystemClock.elapsedRealtime()); closePanel(); }
        catch (Throwable ignored) { closePanel(); }
    }

    public static void capture(Object handler, Object candidate, ClipData data, ClipDescription description) {
        try {
            if (handler == null || candidate == null || data == null || description == null) return;
            if (!handler.getClass().getName().equals("kvw") || !candidate.getClass().getName().equals("ksw")) return;
            ClipDescription embedded = data.getDescription();
            if (embedded == null || data.getItemCount() != 1 || !ClipHistoryPolicy.sameClip(embedded.getTimestamp(), description.getTimestamp())) return;
            final long timestamp = description.getTimestamp();
            if (!ClipHistoryPolicy.fresh(timestamp, System.currentTimeMillis())) return;
            final boolean sensitive = sensitive(embedded) || sensitive(description);
            final boolean masked = (Boolean) method(candidate, "m").invoke(candidate), enabled = (Boolean) method(handler, "v").invoke(handler);
            if (sensitive || masked || !enabled) return;
            CharSequence raw = data.getItemAt(0).getText();
            if (raw == null || raw.length() == 0 || raw.length() > ClipHistoryStore.MAX_TEXT_CHARS) return;
            final String text = raw.toString();
            final ClassLoader loader = handler.getClass().getClassLoader();
            final Context app = ((Context) field(handler, "c")).getApplicationContext();
            main().post(() -> recordOnMain(app, loader, text, timestamp, enabled, sensitive, masked));
        } catch (Throwable ignored) {}
    }

    private static void recordOnMain(Context app, ClassLoader loader, String text, long timestamp, boolean enabled, boolean sensitive, boolean masked) {
        try {
            InputMethodService service = ime.get();
            boolean started = service != null && service.getCurrentInputStarted();
            EditorInfo info = started ? service.getCurrentInputEditorInfo() : null;
            if ((started && info == null) || PRIVATE.covers(timestamp, System.currentTimeMillis(), SystemClock.elapsedRealtime())) return;
            if (!ClipHistoryPolicy.recordClip(started, started ? info.inputType : 0, started ? info.imeOptions : 0,
                    enabled, ClipHistoryGboardPrivacy.incognito(loader), sensitive, masked)) return;
            io().execute(() -> { try { if (store(app).record(text, timestamp, false)) refresh(); } catch (Throwable ignored) {} });
        } catch (Throwable ignored) {}
    }

    public static void attach(Object keyboard) {
        try {
            final View stock = (View) field(keyboard, "i");
            if (stock == null) return;
            stock.post(() -> {
                try {
                    if (field(keyboard, "i") != stock || !stock.isAttachedToWindow()) return;
                    if (!showable(ime.get())) { closePanel(); return; }
                    ClipHistoryPanel old = panel.get();
                    if (old != null && old.stock == stock && old.installed()) { old.recent(); return; }
                    closePanel();
                    ClipHistoryPanel created = new ClipHistoryPanel(stock); panel = new WeakReference<>(created); created.install();
                } catch (Throwable ignored) { closePanel(); }
            });
        } catch (Throwable ignored) { closePanel(); }
    }

    public static void detach(Object keyboard) {
        try { ClipHistoryPanel current = panel.get(); if (current != null && current.stock != field(keyboard, "i")) return; }
        catch (Throwable unknown) {}
        closePanel();
    }

    private static void withStore(StoreTask task) {
        try {
            InputMethodService service = ime.get();
            if (!showable(service)) { closePanel(); return; }
            final Context app = service.getApplicationContext();
            io().execute(() -> { try { task.run(store(app)); } catch (Throwable ignored) { fallback(); } });
        } catch (Throwable ignored) { closePanel(); }
    }

    static void load(ClipHistoryPanel target) {
        withStore(history -> {
            final List<String> rows = history.snapshot(), pinned = history.pinnedSnapshot();
            final boolean canPin = history.canPin();
            main().post(() -> { try { if (panel.get() == target && showable(ime.get())) target.showRows(rows, pinned, canPin); } catch (Throwable ignored) { closePanel(); } });
        });
    }

    static void paste(String text) {
        try {
            InputMethodService service = ime.get();
            if (!showable(service)) { closePanel(); return; }
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) return;
            ic.beginBatchEdit(); try { ic.finishComposingText(); ic.commitText(text, 1); } finally { ic.endBatchEdit(); }
        } catch (Throwable ignored) { closePanel(); }
    }

    static void delete(String text) { withStore(h -> { if (h.delete(text)) refresh(); }); }
    static void pin(String text, boolean pinned) { withStore(h -> { if (h.setPinned(text, pinned)) refresh(); }); }

    private static boolean showable(InputMethodService service) throws Exception {
        if (service == null || !service.isInputViewShown() || !service.getCurrentInputStarted()) return false;
        EditorInfo info = service.getCurrentInputEditorInfo();
        return info != null && ClipHistoryPolicy.showHistory(info.inputType, info.imeOptions, optedIn(service), incognito(service));
    }

    private static boolean incognito(InputMethodService service) { return ClipHistoryGboardPrivacy.incognito(service.getClassLoader()); }

    private static boolean optedIn(InputMethodService service) throws Exception {
        Object prefs = Class.forName("ahbz", false, service.getClassLoader()).getMethod("I", Context.class).invoke(null, service);
        return (Boolean) prefs.getClass().getMethod("x", int.class, boolean.class).invoke(prefs, OPT_IN_PREF, false);
    }

    private static boolean sensitive(ClipDescription d) {
        PersistableBundle extras = d.getExtras(); return extras != null && extras.getBoolean("android.content.extra.IS_SENSITIVE", false);
    }

    private static ClipHistoryStore store(Context app) throws IOException {
        if (store != null) return store;
        UserManager users = app.getSystemService(UserManager.class);
        if (users == null || !users.isUserUnlocked()) throw new IOException("user locked");
        final AtomicFile file = new AtomicFile(new File(app.getNoBackupFilesDir(), FILE));
        return store = new ClipHistoryStore(new ClipHistoryStore.Storage() {
            public byte[] read() throws IOException {
                try {
                    if (file.getBaseFile().length() > 2L * (ClipHistoryStore.LIMIT + ClipHistoryStore.MAX_PINNED) * (ClipHistoryStore.MAX_TEXT_CHARS + 8) + 4096) return null;
                    return file.readFully();
                } catch (FileNotFoundException absent) { return null; }
            }
            public void write(byte[] value) throws IOException {
                FileOutputStream out = file.startWrite();
                try { out.write(value); file.finishWrite(out); } catch (Throwable failure) { file.failWrite(out); throw new IOException(failure); }
            }
        });
    }

    private static void refresh() {
        main().post(() -> { try { ClipHistoryPanel current = panel.get(); if (current != null && current.history) load(current); } catch (Throwable ignored) { closePanel(); } });
    }

    static void fallback() {
        try { if (Looper.myLooper() == Looper.getMainLooper()) closePanel(); else main().post(GboardRamblerClipHistory::closePanel); } catch (Throwable ignored) {}
    }

    static void closePanel() {
        try { ClipHistoryPanel current = panel.get(); panel = new WeakReference<>(null); if (current != null) current.restore(); } catch (Throwable ignored) {}
    }

    private static Handler main() { return main != null ? main : (main = new Handler(Looper.getMainLooper())); }
    private static synchronized ExecutorService io() { return io != null ? io : (io = Executors.newSingleThreadExecutor()); }

    private static Method method(Object target, String name) throws Exception {
        for (Class<?> t = target.getClass(); t != null; t = t.getSuperclass()) {
            try { Method m = t.getDeclaredMethod(name); m.setAccessible(true); return m; } catch (NoSuchMethodException next) {}
        }
        throw new NoSuchMethodException(name);
    }

    private static Object field(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(target);
    }
}
