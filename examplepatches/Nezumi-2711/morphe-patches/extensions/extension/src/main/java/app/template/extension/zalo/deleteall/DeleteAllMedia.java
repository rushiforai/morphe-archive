package app.template.extension.zalo.deleteall;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.template.extension.zalo.buglog.Hits;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Delete all media: a "Delete all ..." entry in the Media Store's three-dots menu, next to "Select", that deletes
 * every item of the current tab (all pages of the local DB, respecting the Media filter) from the chat for the
 * current user only, in batches, with a confirmation and a cancellable progress dialog.
 *
 * <p>Hooks (all main thread): {@link #onMenuCreated} when the menu is built, {@link #beginMenuSync} and
 * {@link #endMenuSync} around Zalo's menu state update, {@link #onMenuClick} before Zalo handles a menu id,
 * {@link #onScreenClosed} when the Media Store view finishes. Reading the DB and waiting for the deletions run on worker threads.
 */
public final class DeleteAllMedia {
    private DeleteAllMedia() { }

    private static final String TAG = "DeleteAllMedia";
    /** Menu id of the entry; Zalo's own ids are resource ids (0x7f......). */
    static final int MENU_ID = 0x4e8d0001;
    /** Rows per DB read; Zalo itself loads max(100, selection cap + 1) per page. */
    private static final int PAGE_SIZE = 100;
    /** Pages read at most (guards a loader that never stops advancing). */
    private static final int MAX_PAGES = 100_000;
    /** How long one batch may take before the run is treated as failed. */
    private static final long BATCH_WAIT_MS = 30_000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Object, Holder> HOLDERS = Collections.synchronizedMap(new WeakHashMap<>());
    /** The scan or deletion in progress; one at a time. Main thread. */
    private static Job running;

    /** What the patch knows about one MediaStoreView. */
    private static final class Holder {
        TextView item;
    }

    // ---------- menu ----------

    /** Hook: the three-dots menu has just been built (or found built). */
    public static void onMenuCreated(Object view) {
        try {
            Holder holder = HOLDERS.get(view);
            if (holder != null && holder.item != null) return;
            Context context = DeleteAllBridge.contextOf(view);
            if (context == null) return;
            boolean vi = ZaloEnv.isVietnamese(Patch.DELETE_ALL_MEDIA, context);
            Object created = DeleteAllBridge.addMenuItem(view, MENU_ID, DeleteAllText.label(DeleteAllText.Tab.MEDIA, vi));
            if (!(created instanceof TextView)) return;
            TextView item = (TextView) created;
            item.setVisibility(View.GONE);
            Object select = DeleteAllBridge.selectItem(view);
            if (select instanceof View && ((View) select).getParent() == item.getParent()
                && item.getParent() instanceof ViewGroup) {
                // Right under "Select" instead of at the end of the popup.
                ViewGroup popup = (ViewGroup) item.getParent();
                popup.removeView(item);
                popup.addView(item, popup.indexOfChild((View) select) + 1);
            }
            if (holder == null) {
                holder = new Holder();
                HOLDERS.put(view, holder);
            }
            holder.item = item;
        } catch (Throwable failure) {
            NezumiLog.swallowed(Patch.DELETE_ALL_MEDIA, TAG, "menu entry not added", failure);
        }
    }

    /** The view whose menu state Zalo is updating right now (between the two hooks); main thread. */
    private static Object syncing;

    /** Hook: start of Zalo's menu state update, [presenter] being its presenter. */
    public static void beginMenuSync(Object presenter) {
        try {
            syncing = DeleteAllBridge.viewOfPresenter(presenter);
        } catch (Throwable failure) {
            syncing = null;
            NezumiLog.swallowedOnce(Patch.DELETE_ALL_MEDIA, TAG, "menu state update not tracked", failure);
        }
    }

    /** Hook: every return of Zalo's menu state update; Select's visibility and label are final by now. */
    public static void endMenuSync() {
        Object view = syncing;
        syncing = null;
        if (view != null) syncMenu(view);
    }

    /**
     * Shows the entry exactly when "Select" is shown (which is also false in selection mode) and labels it for the
     * tab. No empty-tab check: Zalo syncs the menu before the first page loads, so a count here would hide the
     * entry on first open; an empty tab gets "nothing to delete" on tap instead.
     */
    static void syncMenu(Object view) {
        try {
            Holder holder = HOLDERS.get(view);
            if (holder == null || holder.item == null) return;
            Object select = DeleteAllBridge.selectItem(view);
            boolean show = false;
            Object controller = DeleteAllBridge.controller(view);
            if (controller != null && select instanceof View && ((View) select).getVisibility() == View.VISIBLE
                && running == null) {
                DeleteAllText.Tab tab = DeleteAllText.Tab.ofType(enumName(DeleteAllBridge.mediaType(controller)));
                if (tab != null) {
                    Context context = holder.item.getContext();
                    holder.item.setText(DeleteAllText.label(tab, ZaloEnv.isVietnamese(Patch.DELETE_ALL_MEDIA, context)));
                    show = true;
                }
            }
            holder.item.setVisibility(show ? View.VISIBLE : View.GONE);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.DELETE_ALL_MEDIA, TAG, "menu state not updated", failure);
        }
    }

    /** Hook, first thing in the view's menu click handler: true when [id] is ours and Zalo must not handle it. */
    public static boolean onMenuClick(Object view, int id) {
        if (id != MENU_ID) return false;
        try {
            begin(view);
        } catch (Throwable failure) {
            running = null;
            NezumiLog.w(Patch.DELETE_ALL_MEDIA, TAG, "unable to start", failure);
        }
        return true;
    }

    /** Hook: the Media Store view finished; stops a running deletion after its batch in flight. */
    public static void onScreenClosed(Object view) {
        try {
            HOLDERS.remove(view);
            Job job = running;
            if (job != null && job.view == view) job.stopBecauseScreenClosed();
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.DELETE_ALL_MEDIA, TAG, "screen close not handled", failure);
        }
    }

    private static String enumName(Object value) {
        return value instanceof Enum ? ((Enum<?>) value).name() : null;
    }

    // ---------- flow ----------

    private static void begin(Object view) {
        if (running != null) return;
        Object controller = DeleteAllBridge.controller(view);
        if (controller == null) return;
        Context context = DeleteAllBridge.contextOf(view);
        Activity activity = ZaloEnv.activityOf(context);
        DeleteAllText.Tab tab = DeleteAllText.Tab.ofType(enumName(DeleteAllBridge.mediaType(controller)));
        Object store = DeleteAllBridge.store(controller);
        if (activity == null || tab == null || store == null) return;
        Hits.deleteAllMedia();
        Job job = new Job(view, activity, tab, store, DeleteAllBridge.mediaType(controller),
            enumName(DeleteAllBridge.filter(store)), ZaloEnv.isVietnamese(Patch.DELETE_ALL_MEDIA, context));
        running = job;
        Thread scan = new Thread(job::scan, "nezumi-delete-all-scan");
        scan.setDaemon(true);
        scan.start();
    }

    /** One use of the action: reading the tab, the confirmation, then the deletion. */
    private static final class Job {
        final Object view;
        final WeakReference<Activity> activity;
        final DeleteAllText.Tab tab;
        final Object store;
        final Object mediaType;
        final String filter;
        final boolean vi;
        final DeleteAllRunner runner = new DeleteAllRunner();
        private volatile boolean screenClosed;
        private List<Object> items;
        private AlertDialog dialog;
        private ProgressBar bar;
        private TextView text;

        Job(Object view, Activity activity, DeleteAllText.Tab tab, Object store, Object mediaType, String filter,
            boolean vi) {
            this.view = view;
            this.activity = new WeakReference<>(activity);
            this.tab = tab;
            this.store = store;
            this.mediaType = mediaType;
            this.filter = filter;
            this.vi = vi;
        }

        Activity liveActivity() {
            Activity current = activity.get();
            return current == null || current.isFinishing() || current.isDestroyed() ? null : current;
        }

        /** Worker thread: every item of the tab from the local DB, one entry per chat message. */
        void scan() {
            try {
                Object param = DeleteAllBridge.newParam(mediaType);
                Map<Object, Object> byMessage = new LinkedHashMap<>();
                int offset = 0;
                for (int pages = 0; pages < MAX_PAGES; pages++) {
                    Object page = DeleteAllBridge.loadPage(store, param, offset, PAGE_SIZE);
                    if (page == null) throw new IllegalStateException("no page");
                    int next = DeleteAllBridge.pageOffset(page);
                    Object list = DeleteAllBridge.pageItems(page);
                    if (list instanceof List) {
                        for (Object item : (List<?>) list) {
                            Object id = item == null ? null : DeleteAllBridge.messageId(item);
                            if (id != null && !byMessage.containsKey(id)) byMessage.put(id, item);
                        }
                    }
                    int read = next - offset;
                    offset = next;
                    if (read < PAGE_SIZE) break;
                }
                items = new ArrayList<>(byMessage.values());
                MAIN.post(this::confirm);
            } catch (Throwable failure) {
                NezumiLog.w(Patch.DELETE_ALL_MEDIA, TAG, "reading the tab failed", failure);
                MAIN.post(() -> {
                    toast(DeleteAllText.loadFailed(vi));
                    release();
                });
            }
        }

        /** Main thread. */
        void confirm() {
            Activity current = liveActivity();
            if (current == null || screenClosed) {
                release();
                return;
            }
            if (items.isEmpty()) {
                toast(DeleteAllText.nothingToDelete(vi));
                release();
                return;
            }
            try {
                new AlertDialog.Builder(current)
                    .setTitle(DeleteAllText.confirmTitle(tab, vi))
                    .setMessage(DeleteAllText.confirmMessage(tab, filter, items.size(), vi))
                    .setNegativeButton(DeleteAllText.cancel(vi), null)
                    .setPositiveButton(DeleteAllText.delete(vi), (shown, which) -> startDeleting(current))
                    .setOnCancelListener(shown -> release())
                    .setOnDismissListener(shown -> {
                        if (dialog == null && !started) release();
                    })
                    .show();
            } catch (RuntimeException failure) {
                NezumiLog.w(Patch.DELETE_ALL_MEDIA, TAG, "confirmation dialog failed", failure);
                release();
            }
        }

        private boolean started;

        /** Main thread. */
        void startDeleting(Activity current) {
            started = true;
            try {
                LinearLayout body = new LinearLayout(current);
                body.setOrientation(LinearLayout.VERTICAL);
                float density = current.getResources().getDisplayMetrics().density;
                int pad = (int) (24 * density);
                body.setPadding(pad, pad / 2, pad, 0);
                text = new TextView(current);
                text.setTextSize(16);
                body.addView(text);
                bar = new ProgressBar(current, null, android.R.attr.progressBarStyleHorizontal);
                bar.setMax(items.size());
                body.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
                text.setText(DeleteAllText.progress(0, items.size(), vi));
                dialog = new AlertDialog.Builder(current)
                    .setView(body)
                    .setCancelable(false)
                    .setNegativeButton(DeleteAllText.cancel(vi), null)
                    .create();
                dialog.setCanceledOnTouchOutside(false);
                dialog.show();
                // Replaces the default click (which would dismiss at once) so Cancel only stops the run; the dialog
                // closes with the result.
                dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setOnClickListener(clicked -> {
                    runner.cancel();
                    clicked.setEnabled(false);
                });
            } catch (RuntimeException failure) {
                NezumiLog.w(Patch.DELETE_ALL_MEDIA, TAG, "progress dialog failed", failure);
                dialog = null;
            }
            Thread worker = new Thread(this::delete, "nezumi-delete-all");
            worker.setDaemon(true);
            worker.start();
        }

        /** Worker thread. */
        void delete() {
            DeleteAllRunner.Result result;
            try {
                result = runner.run(items, new ZaloBackend(store, mediaType),
                    (done, total) -> MAIN.post(() -> showProgress(done, total)));
            } catch (Throwable failure) {
                result = new DeleteAllRunner.Result(0, items.size(), DeleteAllRunner.State.FAILED, failure);
            }
            DeleteAllRunner.Result outcome = result;
            MAIN.post(() -> finish(outcome));
        }

        /** Main thread. */
        void showProgress(int done, int total) {
            if (bar == null || text == null) return;
            bar.setProgress(done);
            text.setText(DeleteAllText.progress(done, total, vi));
        }

        /** Main thread. */
        void finish(DeleteAllRunner.Result result) {
            try {
                if (dialog != null && dialog.isShowing()) dialog.dismiss();
            } catch (RuntimeException ignored) {
                // The window is already gone with its activity.
            }
            if (result.failure != null) {
                NezumiLog.w(Patch.DELETE_ALL_MEDIA, TAG, "deletion stopped at " + result.done + "/" + result.total, result.failure);
            }
            toast(result.state == DeleteAllRunner.State.COMPLETED
                ? DeleteAllText.finished(result.total, vi)
                : DeleteAllText.stopped(result.done, result.total, vi));
            release();
        }

        void stopBecauseScreenClosed() {
            screenClosed = true;
            runner.cancel();
            try {
                if (dialog != null && dialog.isShowing()) dialog.dismiss();
            } catch (RuntimeException ignored) {
                // Already gone.
            }
        }

        void toast(String message) {
            Context context = liveActivity();
            if (context == null) context = ZaloEnv.appContext(Patch.DELETE_ALL_MEDIA);
            if (context != null) Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        }

        /** Main thread: ends the job and brings the menu entry up to date (the tab may now be empty). */
        void release() {
            if (running == this) running = null;
            syncMenu(view);
        }
    }

    // ---------- Zalo deletion ----------

    /** Deletes one batch through Zalo's own non-undo "delete for me" path and waits until Zalo reports it done. */
    private static final class ZaloBackend implements DeleteAllRunner.Backend {
        private final Object store;
        private final Object mediaType;

        ZaloBackend(Object store, Object mediaType) {
            this.store = store;
            this.mediaType = mediaType;
        }

        @Override
        public int deleteBatch(List<Object> batch) throws Exception {
            List<Object> wrapped = new ArrayList<>(batch.size());
            for (Object item : batch) wrapped.add(DeleteAllBridge.wrap(item));
            Completion completion = new Completion(batch.size());
            Class<?> type = DeleteAllBridge.callbackType();
            Object callback = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, completion);
            boolean[] started = new boolean[1];
            Throwable[] failure = new Throwable[1];
            CountDownLatch posted = new CountDownLatch(1);
            // Zalo notifies its list from the thread that starts a delete, as when the user taps Delete.
            MAIN.post(() -> {
                try {
                    started[0] = DeleteAllBridge.deleteWrapped(store, mediaType, wrapped, callback);
                } catch (Throwable thrown) {
                    failure[0] = thrown;
                } finally {
                    posted.countDown();
                }
            });
            if (!posted.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("UI thread busy");
            if (failure[0] != null) {
                if (failure[0] instanceof Exception) throw (Exception) failure[0];
                throw new IllegalStateException(failure[0]);
            }
            if (!started[0]) return 0;
            return completion.await(BATCH_WAIT_MS);
        }
    }

    /** The delete callback (Zalo's jhf, proxied): counts the per-message "deleted" notifications. */
    private static final class Completion implements InvocationHandler {
        private final int expected;
        private int deleted;
        private int failed;

        Completion(int expected) {
            this.expected = expected;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    default: return "DeleteAllMedia.Completion";
                }
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 2 && parameters[1] == boolean.class) {
                // (MessageId, boolean): one message is gone, or was not.
                synchronized (this) {
                    if (Boolean.TRUE.equals(args[1])) deleted++; else failed++;
                    notifyAll();
                }
            } else if (parameters.length == 1 && parameters[0] == String.class) {
                // Zalo's error message hook.
                synchronized (this) {
                    failed++;
                    notifyAll();
                }
            }
            return null;
        }

        /** Waits until the whole batch is reported or [timeoutMs] passed; returns how many were deleted. */
        synchronized int await(long timeoutMs) throws InterruptedException {
            long deadline = System.nanoTime() + timeoutMs * 1_000_000L;
            while (deleted + failed < expected) {
                long left = (deadline - System.nanoTime()) / 1_000_000L;
                if (left <= 0) break;
                wait(left);
            }
            return deleted;
        }
    }
}
