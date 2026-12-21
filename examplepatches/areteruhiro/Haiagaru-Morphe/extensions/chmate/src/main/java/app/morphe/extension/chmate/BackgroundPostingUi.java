package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.EditText;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Returns to the calling screen while the native ChMate posting task remains alive. */
public final class BackgroundPostingUi {
    static final String ENABLED = "backgroundPostingUi";
    private static final String TAG = "Haiagaru.Posting";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Object, Binding> BINDINGS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, WeakReference<Object>> READERS = new WeakHashMap<>();
    private static final Map<Object, Binding> POST_REFRESH = new WeakHashMap<>();
    private static final Map<Object, Long> POST_CANCEL_NOTICE = new WeakHashMap<>();
    private static final Map<Object, Binding> POST_RELOAD = new WeakHashMap<>();
    private static volatile WeakReference<Activity> lastPaused = new WeakReference<>(null);
    private static WeakReference<Activity> statusToastOwner = new WeakReference<>(null);
    private static android.widget.Toast statusToast;

    private static final class Binding {
        final WeakReference<Object> fragment;
        final WeakReference<Activity> editor;
        final WeakReference<Activity> parent;
        final WeakReference<EditText> body;
        final String version;
        final WeakReference<Object> reader;
        final String thread;
        final String postTarget;
        final boolean keepEditorUntilSuccess;
        Object[] previousTasks;
        int attempt;
        boolean waiting;
        boolean refreshOnSuccess;
        boolean hidden;
        boolean failed;
        boolean succeeded;
        WeakReference<Object> nextReader;
        String submittedBody;

        Binding(Object fragment, Activity editor, Activity parent, String version, String thread,
                String postTarget, EditText body) {
            this.fragment = new WeakReference<>(fragment);
            this.editor = new WeakReference<>(editor);
            this.parent = new WeakReference<>(parent);
            this.body = new WeakReference<>(body);
            this.version = version;
            WeakReference<Object> activeReader = READERS.get(parent);
            this.reader = activeReader == null ? new WeakReference<>(null) : activeReader;
            this.thread = thread;
            this.postTarget = postTarget;
            this.keepEditorUntilSuccess = keepEditorUntilSuccess(postTarget);
        }
    }

    static void activityPaused(Activity activity) {
        if (activity == null || isEditor(activity)) return;
        lastPaused = new WeakReference<>(activity);
    }

    static void bind(Object fragment, Object model) { bind(fragment, model, null, null, null); }

    static void bind(Object fragment, Object model, String thread, EditText body, String postTarget) {
        try {
            Activity editor = (Activity) fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (editor == null || !isEditor(editor)) return;
            String version = editor.getPackageManager().getPackageInfo(editor.getPackageName(), 0).versionName;
            if (!supported(version)) return;
            Activity parent = lastPaused.get();
            if (!validParent(editor, parent)) parent = null;
            Binding existing = BINDINGS.get(fragment);
            if (existing != null && existing.editor.get() == editor && existing.body.get() == body
                    && java.util.Objects.equals(existing.postTarget, postTarget)) return;
            Binding binding = new Binding(fragment, editor, parent, version, thread, postTarget, body);
            binding.previousTasks = taskObjects(fragment, version);
            BINDINGS.put(fragment, binding);
            if (model != fragment) BINDINGS.put(model, binding);
        } catch (Throwable error) {
            android.util.Log.w(TAG, "Background posting binding unavailable", error);
        }
    }

    public static void readerResumed(Object reader) {
        Activity activity = ExternalBoardAuth.activity(reader);
        if (activity != null) READERS.put(activity, new WeakReference<>(reader));
    }

    /** The reader's original post-result path is already issuing its update. */
    public static void nativeReload(Object reader) {
        Binding successful = POST_RELOAD.remove(reader);
        if (successful != null && successful.succeeded) try {
            String opened = NativeThreadContext.url(NativeThreadContext.board(reader, successful.version), successful.version, 1);
            if (sameThread(successful.thread, opened) && readerDownloading(reader, successful.version))
                POST_CANCEL_NOTICE.put(reader, android.os.SystemClock.uptimeMillis() + 5000);
        } catch (Exception ignored) { }
        Binding pending = POST_REFRESH.get(reader);
        if (pending == null) return;
        // The same native result path can run after a backgrounded editor finishes.
        // Keep our fallback only if ChMate would cancel a refresh already in progress.
        try {
            if (!readerDownloading(reader, pending.version)) POST_REFRESH.remove(reader);
        } catch (ReflectiveOperationException ignored) { }
    }

    public static boolean consumePostReloadCancellation(Object reader) {
        Long deadline = POST_CANCEL_NOTICE.remove(reader);
        return deadline != null && android.os.SystemClock.uptimeMillis() <= deadline;
    }

    private static void rememberPostReload(Binding binding) {
        if (!"0.8.10.242 dev".equals(binding.version) || binding.thread == null) return;
        WeakReference<Object> current = READERS.get(binding.parent.get());
        Object reader = current == null ? binding.reader.get() : current.get();
        if (reader == null) return;
        POST_RELOAD.put(reader, binding);
        MAIN.postDelayed(() -> { if (POST_RELOAD.get(reader) == binding) POST_RELOAD.remove(reader); }, 10000);
    }

    static boolean keepEditorUntilSuccess(String url) {
        return HiddenIdRules.fiveCh(url) || GlobalTitleSearchRules.pink(url);
    }

    /** Hide only the rendered progress dialog; keep the native send state and callbacks. */
    public static String visibleProgress(Object owner, String message) {
        if (message == null) return null;
        Binding binding = BINDINGS.get(owner);
        if (binding == null || !binding.keepEditorUntilSuccess || !binding.refreshOnSuccess) return message;
        Activity editor = binding.editor.get();
        if (editor == null || !enabled(editor)) return message;
        int resource = binding.version.contains("191") ? 0x7f1202ca
                : binding.version.contains("226") ? 0x7f1002c0 : 0x7f1002bf;
        return message.equals(editor.getString(resource)) ? null : message;
    }

    public static void nativePosted(Object callback) {
        Object fragment = findFragment(callback, 0);
        Binding binding = BINDINGS.get(fragment);
        if (binding == null) return;
        synchronized (binding) {
            if (binding.succeeded) return;
            binding.succeeded = true;
            binding.waiting = false;
            binding.failed = false;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) rememberPostReload(binding);
        else MAIN.post(() -> rememberPostReload(binding));
        clearStatusToast(binding.parent.get());
        clearSubmittedEdgeDraft(binding);
        if (binding.thread == null || !(binding.hidden || binding.refreshOnSuccess)) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> {
                openNextEditor(binding);
                queueReaderRefresh(binding);
            });
        } else {
            openNextEditor(binding);
            queueReaderRefresh(binding);
        }
    }

    private static void queueReaderRefresh(Binding binding) {
        WeakReference<Object> active = READERS.get(binding.parent.get());
        Object reader = active == null ? binding.reader.get() : active.get();
        if (reader == null) {
            openNextEditor(binding);
            return;
        }
        POST_REFRESH.put(reader, binding);
        refreshAfterPost(reader, binding, 0);
    }

    /** Clear only the submitted Edge reply after native success; preserve edits made while it sent. */
    private static void clearSubmittedEdgeDraft(Binding binding) {
        if (!isEdgeThread(binding.postTarget)) return;
        EditText body = binding.body.get();
        String submitted = binding.submittedBody;
        if (submitted == null) return;
        Runnable clear = () -> {
            if (body != null && (body.getText().length()==0 || submitted.contentEquals(body.getText()))) {
                body.setText("");
                body.setSelection(0);
                Object fragment = binding.fragment.get();
                if (fragment != null) try {
                    fragment.getClass().getMethod("haiagaruSaveExternalDraft").invoke(fragment);
                } catch (ReflectiveOperationException error) {
                    android.util.Log.w(TAG, "Submitted draft persistence unavailable", error);
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) clear.run();
        else MAIN.post(clear);
    }

    private static boolean isEdgeThread(String address) {
        try {
            String host=android.net.Uri.parse(address).getHost();
            return "bbs.eddibb.cc".equalsIgnoreCase(host)||"bbs.eddibb.net".equalsIgnoreCase(host)||"bbs.eddibb.org".equalsIgnoreCase(host);
        } catch (RuntimeException invalid) { return false; }
    }

    private static void refreshAfterPost(Object reader, Binding binding, int attempt) {
        MAIN.postDelayed(() -> {
            if (POST_REFRESH.get(reader) != binding) return;
            Activity parent = binding.parent.get();
            if (parent == null || parent.isFinishing() || parent.isDestroyed()
                    || ExternalBoardAuth.activity(reader) != parent) { POST_REFRESH.remove(reader); return; }
            try {
                String url = NativeThreadContext.url(NativeThreadContext.board(reader, binding.version), binding.version, 1);
                if (!sameThread(binding.thread, url)) { POST_REFRESH.remove(reader); return; }
                if (!Boolean.TRUE.equals(reader.getClass().getMethod("isResumed").invoke(reader))
                        || readerDownloading(reader, binding.version)) {
                    if (attempt < 120) refreshAfterPost(reader, binding, attempt + 1);
                    else {
                        POST_REFRESH.remove(reader);
                        openNextEditor(binding);
                    }
                    return;
                }
                if (OpenTabsRefresh.refreshWatchedFragment(reader)) {
                    POST_REFRESH.remove(reader);
                    android.util.Log.i(TAG, "Post-success reader refresh dispatched");
                    openNextEditor(binding);
                } else if (attempt < 120) {
                    refreshAfterPost(reader, binding, attempt + 1);
                } else {
                    POST_REFRESH.remove(reader);
                    openNextEditor(binding);
                }
            } catch (Exception error) {
                POST_REFRESH.remove(reader);
                android.util.Log.w(TAG, "Post-success reader refresh unavailable", error);
                openNextEditor(binding);
            }
        }, attempt == 0 ? 350 : 250);
    }

    private static boolean readerDownloading(Object reader, String version) throws ReflectiveOperationException {
        if ("0.8.10.242 dev".equals(version)) {
            Object modelDelegate = NativeFields.find(reader.getClass(), "t").get(reader);
            Method getValue = modelDelegate.getClass().getMethod("getValue");
            getValue.setAccessible(true);
            Object model = getValue.invoke(modelDelegate);
            Object job = NativeFields.find(model.getClass(), "aI").get(model);
            if (job == null) return false;
            Class<?> contract = Class.forName("o.zzcma", false, job.getClass().getClassLoader());
            return Boolean.TRUE.equals(contract.getMethod("O_").invoke(job));
        }

        boolean old = "0.8.10.191 dev".equals(version);
        Object task = NativeFields.find(reader.getClass(), old ? "K" : "B").get(reader);
        if (task == null) return false;
        Field status = NativeFields.find(task.getClass(), old ? "g" : "f");
        Field running = status.getType().getDeclaredField(old ? "d" : "b");
        running.setAccessible(true);
        // Native uses this state to decide whether the refresh button cancels.
        return status.get(task) == running.get(null);
    }

    static boolean sameThread(String posted, String opened) {
        if (posted == null || opened == null) return false;
        ThreadWatchRules.Target first = ThreadWatchRules.target(posted);
        ThreadWatchRules.Target second = ThreadWatchRules.target(opened);
        if (first != null && second != null) return first.url.equals(second.url);
        return GlobalTitleSearchRules.key(posted).equals(GlobalTitleSearchRules.key(opened));
    }

    /** Snapshot before native submit mutates its task fields. */
    public static void beforeNativeSubmit(Object owner) {
        Binding binding = BINDINGS.get(owner);
        if (binding == null) return;
        Activity editor = binding.editor.get();
        EditText body = binding.body.get();
        synchronized (binding) {
            binding.succeeded = false;
            binding.nextReader = null;
            binding.submittedBody = body == null ? null : body.getText().toString();
            binding.attempt++;
            binding.waiting = false;
            binding.refreshOnSuccess = false;
            binding.hidden = false;
            binding.failed = false;
            if (editor == null || !enabled(editor) || !validParent(editor, binding.parent.get())) return;
            if (binding.keepEditorUntilSuccess) {
                binding.refreshOnSuccess = true;
                return;
            }
            binding.waiting = true;
            binding.previousTasks = taskObjects(binding.fragment.get(), binding.version);
        }
    }

    /** Called after the unmodified native submit method returns. */
    public static void afterNativeSubmit(Object owner) {
        Binding binding = BINDINGS.get(owner);
        if (binding == null) return;
        synchronized (binding) {
            if (!binding.waiting) return;
        }
        poll(binding, binding.attempt, 0);
    }

    private static void poll(Binding binding, int attempt, int elapsedMs) {
        MAIN.postDelayed(() -> {
            synchronized (binding) {
                if (attempt != binding.attempt || !binding.waiting || binding.failed) return;
            }
            Activity editor = binding.editor.get();
            Object fragment = binding.fragment.get();
            Activity parent = binding.parent.get();
            if (editor == null || fragment == null || editor.isFinishing() || editor.isDestroyed()) return;
            if (!enabled(editor) || !validParent(editor, parent)) {
                synchronized (binding) { binding.waiting = false; }
                return;
            }
            if (hasNewTask(fragment, binding)) {
                boolean moved;
                synchronized (binding) {
                    if (attempt != binding.attempt || !binding.waiting || binding.failed) return;
                    moved = binding.hidden = moveTo(editor, parent);
                    binding.waiting = false;
                }
                if (moved) {
                    android.util.Log.i(TAG, "Native post running behind the calling screen");
                }
                return;
            }
            if (elapsedMs >= 1200) {
                synchronized (binding) { binding.waiting = false; }
                return; // Validation or a board-specific path that was not recognized: keep the editor visible.
            }
            poll(binding, attempt, elapsedMs + 40);
        }, 40);
    }

    private static boolean hasNewTask(Object fragment, Binding binding) {
        Object[] current = taskObjects(fragment, binding.version);
        for (int i = 0; i < current.length; i++) {
            if (current[i] != null && current[i] != binding.previousTasks[i]) return true;
        }
        return false;
    }

    private static Object[] taskObjects(Object fragment, String version) {
        String[] names = version.contains("191") ? new String[]{"B", "R"}
                : version.contains("226") ? new String[]{"m", "w"}
                // 242 stores the new-thread coroutine in q and the reply task in s.
                : new String[]{"q", "s"};
        Object[] values = new Object[names.length];
        if (fragment == null) return values;
        for (int i = 0; i < names.length; i++) {
            try { values[i] = NativeFields.find(fragment.getClass(), names[i]).get(fragment); }
            catch (Throwable ignored) { }
        }
        return values;
    }

    /** ChMate publishes the confirmation to the editor's lifecycle-bound UI, then waits for input. */
    public static void beforeCookiePrompt(Object fragment) {
        Binding binding = BINDINGS.get(fragment);
        if (binding == null) return;
        final int attempt;
        synchronized (binding) {
            if (binding.succeeded || (!binding.waiting && !binding.hidden)) return;
            binding.waiting = false;
            binding.failed = true;
            if (!binding.hidden) return;
            binding.nextReader = null;
            attempt = binding.attempt;
        }
        clearStatusToast(binding.parent.get());
        java.util.concurrent.CountDownLatch ready = new java.util.concurrent.CountDownLatch(1);
        // A return to the reader may already be queued. Get the editor back in front
        // before the native worker emits its one-shot confirmation event.
        MAIN.postDelayed(() -> {
            Activity editor = binding.editor.get();
            Activity parent = binding.parent.get();
            if (!validParent(editor, parent) || !reopen(editor, parent)) {
                ready.countDown();
                return;
            }
            synchronized (binding) { binding.hidden = false; }
            awaitCookiePromptEditor(binding, attempt, ready, 0);
        }, 80);
        if (Looper.myLooper() == Looper.getMainLooper()) return;
        try {
            ready.await(3, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static void awaitCookiePromptEditor(Binding binding, int attempt,
            java.util.concurrent.CountDownLatch ready, int checks) {
        MAIN.postDelayed(() -> {
            Activity editor = binding.editor.get();
            Object fragment = binding.fragment.get();
            if (attempt != binding.attempt || !validParent(editor, binding.parent.get())
                    || fragment == null || checks >= 48) {
                ready.countDown();
                return;
            }
            try {
                if (Boolean.TRUE.equals(fragment.getClass().getMethod("isResumed").invoke(fragment))) {
                    ready.countDown();
                    return;
                }
            } catch (ReflectiveOperationException unavailable) {
                ready.countDown();
                return;
            }
            awaitCookiePromptEditor(binding, attempt, ready, checks + 1);
        }, 50);
    }

    private static final java.util.Map<Object, Integer> CALLBACK_ATTEMPTS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    public static void registerResultCallback(Object callback) {
        Binding binding = BINDINGS.get(findFragment(callback, 0));
        if (binding != null) synchronized (binding) {
            CALLBACK_ATTEMPTS.put(callback, binding.attempt);
        }
    }

    /** Keep the finished task's cleanup, suppress only cancellation of that completed post. */
    public static Object visibleNativeResult(Object callback, Object result) {
        if (!(result instanceof Exception)) return result;
        String message = failureMessage(result);
        if (!isCancellation(result) && !"キャンセルされました".equals(message)) return result;
        Binding binding = BINDINGS.get(findFragment(callback, 0));
        Integer attempt = CALLBACK_ATTEMPTS.get(callback);
        if (binding != null && attempt != null) synchronized (binding) {
            if (attempt > 0 && attempt == binding.attempt && binding.succeeded) return null;
        }
        return result;
    }

    /** Called by narrowly hooked native failure callbacks, before their error state is displayed. */
    public static void nativeResult(Object callback, Object result) {
        try {
            Object fragment = findFragment(callback, 0);
            if (fragment == null) return;
            Binding binding = BINDINGS.get(fragment);
            // ChMate cancels its lifecycle-bound callback after a successful background post.
            // Treating that cleanup as a posting failure caused the false
            // "キャンセルされました" result after "書き込みました".
            if (binding == null || !isError(result, binding.version)) return;
            nativeFailure(fragment, BePostingError.displayMessage(failureMessage(result)));
        } catch (Throwable error) {
            android.util.Log.w(TAG, "Could not restore editor after native post error", error);
        }
    }

    /** New-thread coroutine failures do not use the reply callback classes. */
    public static void nativeFailure(Object fragment, Object reason) {
        if (reason == null || isCancellation(reason)) return;
        nativeFailure(fragment, BePostingError.displayMessage(failureMessage(reason)));
    }

    public static void nativeFailure(Object fragment) {
        nativeFailure(fragment, null);
    }

    /** Native inline errors can arrive without the task's terminal callback. */
    static void nativeErrorMessage(Activity editor, CharSequence message) {
        if (editor == null || message == null || message.toString().trim().isEmpty()) return;
        synchronized (BINDINGS) {
            for (Binding binding : BINDINGS.values()) {
                if (binding.editor.get() != editor) continue;
                synchronized (binding) {
                    if (!binding.hidden || binding.succeeded) continue;
                    binding.failed = true;
                    binding.waiting = false;
                    binding.nextReader = null;
                    binding.hidden = false;
                }
                clearStatusToast(binding.parent.get());
                MAIN.post(() -> reopen(editor, binding.parent.get()));
                return;
            }
        }
    }

    private static void nativeFailure(Object fragment, String detail) {
        Binding binding = BINDINGS.get(fragment);
        if (binding == null) return;
        synchronized (binding) {
            if (binding.succeeded) return;
            FiveChPostingHelp.offer(binding.editor.get(), binding.postTarget, detail);
            if (binding.failed || (!binding.waiting && !binding.hidden)) return;
            binding.failed = true;
            binding.waiting = false;
            binding.nextReader = null;
            if (!binding.hidden) return;
        }
        Activity editor = binding.editor.get();
        Activity parent = binding.parent.get();
        clearStatusToast(parent);
        if (editor != null && validParent(editor, parent)) {
            MAIN.postDelayed(() -> showFailureInReader(binding, detail), 80);
        }
    }

    private static void showFailureInReader(Binding binding, String detail) {
        Activity editor = binding.editor.get();
        Activity parent = binding.parent.get();
        if (!validParent(editor, parent)) return;
        String message = "書き込みに失敗しました。入力内容は保持されています。";
        if (detail != null && !detail.isEmpty()) message += "\n\n" + detail;
        try {
            new android.app.AlertDialog.Builder(parent)
                    .setTitle("書き込みエラー")
                    .setMessage(message)
                    .setNegativeButton("閉じる", null)
                    .setPositiveButton("投稿画面を開く", (dialog, which) -> reopen(editor, parent))
                    .show();
            android.util.Log.i(TAG, "Native post error shown in the reader");
        } catch (Throwable unavailable) {
            android.util.Log.w(TAG, "Could not show post error in the reader", unavailable);
            reopen(editor, parent);
        }
    }

    private static String failureMessage(Object reason) {
        if (!(reason instanceof Throwable)) return null;
        Throwable error = (Throwable) reason;
        String message = error.getLocalizedMessage();
        if (message == null || message.trim().isEmpty()) message = error.getMessage();
        if (message == null) return null;
        message = message.trim().replaceAll("[\\r\\n]+", "\n");
        // Do not put an unbounded server response or HTML document in a UI dialog.
        if (message.length() > 500) message = message.substring(0, 500) + "…";
        return message;
    }

    private static boolean isCancellation(Object reason) {
        if (reason == null) return false;
        for (Class<?> type = reason.getClass(); type != null; type = type.getSuperclass())
            if (type.getName().equals("java.util.concurrent.CancellationException")) return true;
        return false;
    }

    private static Object findFragment(Object object, int depth) {
        if (object == null || depth > 2) return null;
        if (isFragment(object)) return object;
        for (Class<?> type = object.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if ((field.getModifiers() & java.lang.reflect.Modifier.STATIC) != 0) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(object);
                    if (isFragment(value)) return value;
                    if (value != null && value.getClass().getName().startsWith("jp.syoboi.a2chMate.feature.resedit")) {
                        Object found = findFragment(value, depth + 1);
                        if (found != null) return found;
                    }
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    private static boolean isFragment(Object value) {
        if (value == null) return false;
        for (Class<?> type = value.getClass(); type != null; type = type.getSuperclass())
            if (type.getName().equals("androidx.fragment.app.Fragment")) return true;
        return false;
    }

    private static boolean isError(Object result, String version) {
        if (result instanceof Exception) return !isCancellation(result);
        if (result == null) return false;
        String name = result.getClass().getName();
        if (version.contains("226")) return name.endsWith("Jdk8WithJettyBootPlatformCompanion$write");
        if (version.contains("242")) return name.endsWith("TTAdDislikeToast$IconCompatParcelizer");
        if (!name.equals("o.getMediatedNetwork")) return false;
        try {
            boolean success = NativeFields.find(result.getClass(), "b").getBoolean(result);
            String detail = (String) NativeFields.find(result.getClass(), "e").get(result);
            if (success || detail == null) return false;
            Class<?> json = Class.forName("o.getJsonData", false, result.getClass().getClassLoader());
            Method method = json.getDeclaredMethod("j", String.class);
            method.setAccessible(true);
            return !Boolean.TRUE.equals(method.invoke(null, detail));
        } catch (Throwable ignored) {
            return false; // Fail safe: do not raise the editor for an unclassified result.
        }
    }

    static boolean blockEditorWhileSending(Activity parent, Object reader) {
        if (parent == null) return false;
        synchronized (BINDINGS) {
            for (Binding binding : BINDINGS.values()) {
                if (binding.parent.get() != parent) continue;
                synchronized (binding) {
                    Activity editor = binding.editor.get();
                    if (binding.hidden && !binding.succeeded && !binding.failed
                            && validParent(editor, parent)) {
                        // A paused native writer may be waiting for an error/Cookie
                        // dialog rather than sending. Let the user reach that writer;
                        // queuing another composer here can leave both waiting forever.
                        binding.nextReader = null;
                        binding.waiting = false;
                        binding.failed = true;
                        binding.hidden = false;
                        clearStatusToast(parent);
                        reopen(editor, parent);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void openNextEditor(Binding binding) {
        WeakReference<Object> request;
        synchronized (binding) {
            request = binding.nextReader;
            binding.nextReader = null;
        }
        if (request != null) openNextEditorWhenReady(binding, request, 0);
    }

    private static void showStatusToast(Activity activity, String message) {
        if (activity == null) return;
        Runnable show = () -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            Activity previousOwner = statusToastOwner.get();
            if (statusToast != null && (previousOwner == activity || previousOwner == null)) {
                statusToast.cancel();
            }
            statusToastOwner = new WeakReference<>(activity);
            statusToast = android.widget.Toast.makeText(activity, message, android.widget.Toast.LENGTH_SHORT);
            statusToast.show();
        };
        if (Looper.myLooper() == Looper.getMainLooper()) show.run();
        else MAIN.post(show);
    }

    private static void clearStatusToast(Activity activity) {
        Runnable clear = () -> {
            Activity owner = statusToastOwner.get();
            if (activity != null && owner != activity) return;
            if (statusToast != null) statusToast.cancel();
            statusToast = null;
            statusToastOwner = new WeakReference<>(null);
        };
        if (Looper.myLooper() == Looper.getMainLooper()) clear.run();
        else MAIN.post(clear);
    }

    private static void openNextEditorWhenReady(Binding binding, WeakReference<Object> request, int checks) {
        MAIN.postDelayed(() -> {
            Activity parent = binding.parent.get();
            Activity editor = binding.editor.get();
            Object reader = request.get();
            if (reader == null || parent == null || parent.isFinishing() || parent.isDestroyed()
                    || ExternalBoardAuth.activity(reader) != parent) return;
            if (editor != null && !editor.isDestroyed()) {
                if (checks < 300) openNextEditorWhenReady(binding, request, checks + 1);
                return;
            }
            try {
                if (!parent.hasWindowFocus() || !Boolean.TRUE.equals(reader.getClass().getMethod("isResumed").invoke(reader))) return;
                String url = NativeThreadContext.url(NativeThreadContext.board(reader, binding.version), binding.version, 0);
                if (!sameThread(binding.thread, url) || url == null) return;
                Intent intent = new Intent(Intent.ACTION_SENDTO, android.net.Uri.parse(url))
                        .setClassName(parent.getPackageName(), "jp.syoboi.a2chMate.activity.ResEditActivity$Dialog");
                parent.startActivity(intent);
            } catch (Exception error) {
                android.util.Log.w(TAG, "Next post editor unavailable", error);
            }
        }, 100);
    }

    private static boolean moveTo(Activity editor, Activity parent) {
        try {
            if (!validParent(editor, parent)) return false;
            Intent intent = new Intent(editor, parent.getClass()).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            editor.startActivity(intent);
            return true;
        } catch (Throwable error) {
            android.util.Log.w(TAG, "Could not return to the calling screen", error);
            return false;
        }
    }

    private static boolean reopen(Activity editor, Activity parent) {
        try {
            if (!validParent(editor, parent)) return false;
            parent.startActivity(new Intent(parent, editor.getClass()).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
            android.util.Log.i(TAG, "Native post error returned to the editor");
            return true;
        } catch (Throwable error) {
            android.util.Log.w(TAG, "Could not reopen editor after post error", error);
            return false;
        }
    }

    static void migrateSetting(android.content.SharedPreferences preferences) {
        if (preferences.getBoolean("backgroundPostingOptInMigrationV1", false)) return;
        preferences.edit().putBoolean("backgroundPostingOptInMigrationV1", true).apply();
    }

    private static boolean enabled(Activity activity) {
        try { return SettingsProfiles.prefs(activity).getBoolean(ENABLED, false); }
        catch (Throwable ignored) { return false; }
    }

    private static boolean supported(String version) {
        return "0.8.10.191 dev".equals(version) || "0.8.10.226 dev".equals(version)
                || "0.8.10.242 dev".equals(version);
    }

    private static boolean isEditor(Activity activity) {
        return activity.getClass().getName().contains("ResEditActivity");
    }

    private static boolean validParent(Activity editor, Activity parent) {
        if (editor == null || parent == null || editor == parent) return false;
        try {
            return !editor.isFinishing() && !editor.isDestroyed() && !parent.isFinishing()
                    && !parent.isDestroyed() && editor.getTaskId() == parent.getTaskId();
        } catch (Throwable ignored) { return false; }
    }

    private BackgroundPostingUi() { }
}
