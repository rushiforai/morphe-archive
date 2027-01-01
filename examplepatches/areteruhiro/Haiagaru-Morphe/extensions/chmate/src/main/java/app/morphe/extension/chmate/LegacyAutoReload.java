package app.morphe.extension.chmate;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/** 241/242 adapter: stock scrolling and stock network reload, without tailing mode. */
public final class LegacyAutoReload {
    static final String KEY = "legacyAutoReload242";
    static final String SOUND = "legacyAutoReloadSound242";
    static final String SOUND_URI = "legacyAutoReloadSoundUri242";
    static final String NO_FOLLOW = "legacyAutoReloadNoFollow242";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Object, Session> SESSIONS = new WeakHashMap<>();
    private static final WeakHashMap<Object, Long> LAST_COMPLETIONS = new WeakHashMap<>();
    private static final WeakHashMap<Object, TitleState> TITLES = new WeakHashMap<>();
    private static Reply reply;
    private LegacyAutoReload() {}

    private static Object model242(Object fragment) throws Exception {
        Object lazy = field(fragment, "t");
        return method(lazy.getClass(), "getValue").invoke(lazy);
    }

    private static String thread242(Object model) throws Exception {
        Object flow = field(model, "af");
        Object info = method(flow.getClass(), "d").invoke(flow);
        return info == null ? null : (String) method(info.getClass(), "A").invoke(info);
    }

    public static void replyCommand242(Object fragment, int command) {
        if (command != 2 && command != 0x7f090119) return;
        if (reply != null && reply.open) return;
        try {
            Object model = model242(fragment);
            Session session = SESSIONS.get(fragment);
            Object controller = null;
            Object nativeState = null;
            if (session == null) {
                controller = field(model, "ac");
                Object flow = field(controller, "h");
                nativeState = method(flow.getClass(), "d").invoke(flow);
                if (nativeState == null || !nativeState.getClass().getName()
                        .equals("o.zzaef$RemoteActionCompatParcelizer")) return;
            }
            String thread = thread242(model);
            if (thread == null) return;
            Reply captured = new Reply(fragment, thread, controller, nativeState);
            reply = captured;
            MAIN.postDelayed(() -> {
                if (reply == captured && !captured.open && captured.returnDeadline == 0) reply = null;
            }, 5000);
        } catch (Exception error) {
            Log.w("HaiagaruAutoReload", "Could not capture reply state", error);
        }
    }

    static void replyEditor242(View root, String thread) {
        Reply captured = reply;
        if (captured == null || captured.open || !root.isAttachedToWindow()
                || !BackgroundPostingUi.sameThread(captured.thread, thread)) return;
        captured.open = true;
        Session session = SESSIONS.get(captured.fragment.get());
        if (session != null) MAIN.removeCallbacks(session);
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {}

            @Override public void onViewDetachedFromWindow(View view) {
                view.removeOnAttachStateChangeListener(this);
                captured.open = false;
                captured.returnDeadline = SystemClock.elapsedRealtime() + 10000;
                MAIN.postDelayed(captured, 250);
            }
        });
    }

    private static boolean replying(Object fragment) {
        return reply != null && reply.fragment.get() == fragment;
    }

    public static void pause(Object fragment) {
        if (!replying(fragment)) stop(fragment);
    }

    private static final class Reply implements Runnable {
        final WeakReference<Object> fragment;
        final WeakReference<Object> controller;
        final Object nativeState;
        final String thread;
        boolean open;
        long returnDeadline;

        Reply(Object fragment, String thread, Object controller, Object nativeState) {
            this.fragment = new WeakReference<>(fragment);
            this.controller = new WeakReference<>(controller);
            this.nativeState = nativeState;
            this.thread = thread;
        }

        @Override public void run() {
            if (reply != this || open) return;
            Object target = fragment.get();
            try {
                if (target == null || !BackgroundPostingUi.sameThread(thread, thread242(model242(target)))) {
                    reply = null;
                    if (target != null) stop(target);
                    return;
                }
                View list = (View) field(target, "n");
                if (Boolean.TRUE.equals(method(target.getClass(), "isResumed").invoke(target))
                        && Boolean.TRUE.equals(method(target.getClass(), "isVisible").invoke(target))
                        && list != null && list.hasWindowFocus()) {
                    reply = null;
                    Session session = SESSIONS.get(target);
                    if (session != null) {
                        session.settleUntil = SystemClock.elapsedRealtime() + 500;
                        session.startScrolling(false);
                        MAIN.removeCallbacks(session);
                        MAIN.postDelayed(session, 250);
                        return;
                    }
                    Object nativeController = controller.get();
                    if (nativeController == null || nativeController != field(model242(target), "ac")) return;
                    Object flow = field(nativeController, "h");
                    Object current = method(flow.getClass(), "d").invoke(flow);
                    if (current != null && current.getClass() == nativeState.getClass()) return;
                    if (current != null && current.getClass().getName().equals("o.zzaef$IconCompatParcelizer"))
                        method(nativeController.getClass(), "d", nativeState.getClass()).invoke(nativeController,
                                field(current, "b"));
                    return;
                }
                if (SystemClock.elapsedRealtime() < returnDeadline) {
                    MAIN.postDelayed(this, 250);
                    return;
                }
            } catch (Exception error) {
                Log.w("HaiagaruAutoReload", "Could not resume after replying", error);
            }
            reply = null;
            if (target != null) stop(target);
        }
    }

    public static boolean supported(Context context) {
        String version = version(context);
        return "0.8.10.241".equals(version) || "0.8.10.242 dev".equals(version);
    }

    static boolean supportsToggle(Context context) {
        return "0.8.10.242 dev".equals(version(context));
    }

    private static String version(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Exception ignored) { return null; }
    }

    public static boolean enabled242() {
        return Haiagaru.legacyAutoReloadEnabled()
                || Haiagaru.autoReloadOption(SOUND) || Haiagaru.autoReloadOption(NO_FOLLOW);
    }

    public static int intervalSeconds() { return Haiagaru.autoReloadIntervalSeconds(); }

    /** Raise the native timer minimum without weakening the board or native limits. */
    public static long nativeMinimumMillis(long nativeMillis) {
        int seconds = intervalSeconds();
        return seconds <= 10 || nativeMillis < 10000 ? nativeMillis : Math.max(nativeMillis, seconds * 1000L);
    }


    public static String soundLabel(Context context) {
        String saved = SettingsProfiles.prefs(context).getString(SOUND_URI, "");
        Uri uri = saved == null || saved.isEmpty()
                ? RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) : Uri.parse(saved);
        try {
            Ringtone ringtone = RingtoneManager.getRingtone(context, uri);
            return ringtone == null ? "端末の標準通知音" : ringtone.getTitle(context);
        } catch (RuntimeException ignored) { return "端末の標準通知音"; }
    }

    public static void chooseSound(Activity activity) {
        RingtoneManager manager = new RingtoneManager(activity);
        manager.setType(RingtoneManager.TYPE_NOTIFICATION);
        List<Uri> uris = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        uris.add(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
        labels.add("端末の標準通知音");
        try (Cursor cursor = manager.getCursor()) {
            for (int index = 0; cursor != null && index < cursor.getCount(); index++) {
                Uri uri = manager.getRingtoneUri(index);
                if (uri == null) continue;
                Ringtone ringtone = RingtoneManager.getRingtone(activity, uri);
                uris.add(uri);
                labels.add(ringtone == null ? "通知音 " + (index + 1) : ringtone.getTitle(activity));
            }
        } catch (RuntimeException error) {
            Log.w("HaiagaruAutoReload", "Unable to list notification sounds", error);
        }
        String current = SettingsProfiles.prefs(activity).getString(SOUND_URI, "");
        int selected = 0;
        for (int index = 1; index < uris.size(); index++)
            if (uris.get(index).toString().equals(current)) { selected = index; break; }
        new AlertDialog.Builder(activity).setTitle("自動リロードの通知音")
                .setSingleChoiceItems(labels.toArray(new String[0]), selected, (dialog, which) -> {
                    SettingsProfiles.prefs(activity).edit().putString(SOUND_URI,
                            which == 0 ? "" : uris.get(which).toString()).apply();
                    dialog.dismiss();
                }).setNeutralButton("音声ファイルを選ぶ", (dialog, which) ->
                        SettingsImportActivity.chooseReloadSound(activity))
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    /** Called only on the stock CLIENT_MIN_RELOAD_SEC branch; nonpositive values
     * are rejected by ChMate before this call. Do not weaken the board's limit. */
    public static int intervalForBoard(int seconds, int ignoredMin, int ignoredMax) {
        return Math.max(intervalSeconds(), Math.max(10, Math.min(60, seconds)));
    }

    public static boolean stopLongPress(Object fragment, View button) {
        if (button == null || button.getId() != 3 || !SESSIONS.containsKey(fragment)) return false;
        stop(fragment);
        Toast.makeText(button.getContext(), "自動リロードを停止しました", Toast.LENGTH_SHORT).show();
        return true;
    }

    /** The patched stock start site supplies its already validated minimum. */
    public static void start(Object fragment, long encodedMinimum) {
        Activity activity = null;
        try {
            activity = (Activity) fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (activity == null) return;
            for (Object other : new ArrayList<>(SESSIONS.keySet())) stop(other);
            Session session = new Session(fragment, activity,
                    LegacyAutoReloadTiming.durationMillis(encodedMinimum));
            SESSIONS.put(fragment, session);
            Long last = LAST_COMPLETIONS.get(fragment);
            session.timing.start(SystemClock.elapsedRealtime(), last == null ? -1 : last);
            session.startScrolling(false);
            session.updateTitle();
            MAIN.postDelayed(session, 250);
            Toast.makeText(activity, "自動リロードを開始しました", Toast.LENGTH_SHORT).show();
        } catch (Exception error) {
            stop(fragment);
            Log.e("HaiagaruAutoReload", "Unable to start auto reload", error);
            if (activity != null) Toast.makeText(activity, "自動リロードを開始できませんでした", Toast.LENGTH_LONG).show();
        }
    }

    public static void stop(Object fragment) {
        if (replying(fragment)) reply = null;
        Session session = SESSIONS.remove(fragment);
        if (session == null) return;
        MAIN.removeCallbacks(session);
        session.cancelViewportGuard();
        updateTitleInterval(session.titleBar.get(), 0);
        try {
            session.stopScroll.invoke(fragment);
        } catch (Exception error) {
            Log.w("HaiagaruAutoReload", "Unable to stop scrolling", error);
        }
        View view = session.list.get();
        if (view != null) view.setKeepScreenOn(false);
    }

    public static void activeTab(Object fragment, boolean active) {
        if (!active) pause(fragment);
    }

    /** Hooked only into the native 241/242 title-bar display setter. */
    public static String displayTitle(Object bar, String title) {
        TitleState state = TITLES.get(bar);
        if (state == null) {
            state = new TitleState();
            TITLES.put(bar, state);
        }
        if (!state.updating) state.original = title;
        return AutoReloadTitle.format(state.original, state.intervalMillis);
    }

    private static final class TitleState {
        String original;
        long intervalMillis;
        boolean updating;
    }

    private static void updateTitleInterval(Object bar, long intervalMillis) {
        if (bar == null) return;
        TitleState state = TITLES.get(bar);
        // The setter hook captures the title when the screen is first bound.
        // Never infer the title from other text fields or replace it with an empty string.
        if (state == null || state.intervalMillis == intervalMillis) return;
        state.intervalMillis = intervalMillis;
        state.updating = true;
        try {
            bar.getClass().getMethod("setTitle", String.class).invoke(bar, state.original);
        } catch (Exception error) {
            Log.w("HaiagaruAutoReload", "Unable to update title indicator", error);
        } finally { state.updating = false; }
    }

    public static void scrollState(Object fragment, boolean scrolling) {
        Session session = SESSIONS.get(fragment);
        if (session == null || replying(fragment)) return;
        session.scrolling = scrolling;
        View list = session.list.get();
        // A manual interruption above the bottom is not a reason to keep polling.
        if (!scrolling && list != null && list.canScrollVertically(1)
                && !session.timing.isLoading() && !session.starting
                && !session.awaitingLayout && !session.keepPosition()) stop(fragment);
    }

    public static void event(Object fragment, Object event) {
        if (event == null) return;
        String kind = event.getClass().getName();
        // The native timer records completed loads even before auto reload is
        // enabled. Reuse that time when the user starts the long press action.
        if (kind.equals("o.zzacz$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ")
                || kind.equals("o.zzacz$read") || kind.equals("o.zzacz$write"))
            LAST_COMPLETIONS.put(fragment, SystemClock.elapsedRealtime());
        Session session = SESSIONS.get(fragment);
        if (session == null) return;
        if (kind.equals(session.startEvent)) {
            session.timing.loading();
            session.loadingSince = SystemClock.elapsedRealtime();
        } else if (kind.equals(session.successEvent)) {
            if (session.v241) session.completed(true, true);
            else if (session.timing.isLoading()) {
                // The response StateFlow and the visible differ can still lag
                // the result event. Compare after the native load has settled.
                session.pendingNetworkSuccess = !Boolean.TRUE.equals(readCacheFlag(event));
                session.completed(false, true);
            }
        } else if (kind.equals(session.emptyEvent) || kind.equals(session.errorEvent)) {
            session.completed(false, false);
        } else if (kind.equals(session.finishedEvent) || kind.equals(session.invalidEvent)) {
            stop(fragment);
        }
    }

    private static Object readCacheFlag(Object event) {
        try { return field(event, "b"); }
        catch (Exception unavailable) { return null; }
    }

    private static Method method(Class<?> type, String name, Class<?>... arguments) throws Exception {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name, arguments);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) { }
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    private static Object field(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    private static final class Session implements Runnable {
        android.view.ViewTreeObserver.OnPreDrawListener viewportGuard;
        final WeakReference<Object> fragment;
        final WeakReference<View> list;
        final WeakReference<Object> titleBar;
        final Method startScroll, stopScroll, reload, resumed, visible, busyValue, adapter, itemCount;
        final Object busyFlow;
        final Object responseFlow;
        final Method responseValue;
        final Object threadInfoFlow;
        final Method threadInfoValue;
        final Method boardLimit;
        final WeakReference<Object> model;
        final LegacyAutoReloadTiming timing;
        final String startEvent, successEvent, emptyEvent, errorEvent, finishedEvent, invalidEvent;
        final boolean v241;
        boolean scrolling, starting, polling, awaitingLayout, playAfterLayout;
        boolean pendingNetworkSuccess;
        long settleUntil, loadingSince;
        int beforeReloadCount, beforeReloadNumber;
        int beforeReloadVisibleNumber, beforeReloadVisibleOffset;

        Session(Object target, Activity activity, long minimumMillis) throws Exception {
            v241 = "0.8.10.241".equals(version(activity));
            fragment = new WeakReference<>(target);
            View recycler = (View) field(target, v241 ? "m" : "n");
            if (recycler == null) throw new IllegalStateException("Response list is not ready");
            list = new WeakReference<>(recycler);
            Class<?> base = Class.forName("jp.syoboi.a2chMate.fragment.RoidonListFragment", false,
                    target.getClass().getClassLoader());
            Object bar = null;
            try {
                Field holderField = base.getDeclaredField(v241 ? "f" : "a");
                holderField.setAccessible(true);
                Object holder = holderField.get(target);
                if (holder != null) for (Field holderMember : holder.getClass().getDeclaredFields()) {
                    if (!holderMember.getType().getName().equals(v241 ? "o.ShowFirstParty" : "o.zzaK")) continue;
                    holderMember.setAccessible(true);
                    bar = holderMember.get(holder);
                    break;
                }
            } catch (Exception error) { Log.w("HaiagaruAutoReload", "Title bar not ready", error); }
            titleBar = new WeakReference<>(bar);
            startScroll = method(base, v241 ? "q" : "r");
            stopScroll = method(base, "p");
            Object lazy = field(target, v241 ? "s" : "t");
            Object nativeModel = method(lazy.getClass(), "getValue").invoke(lazy);
            model = new WeakReference<>(nativeModel);
            // i() only emits a navigation request. That request can be ignored,
            // leaving us waiting for a reload event that will never be emitted.
            reload = method(nativeModel.getClass(), "b", boolean.class);
            busyFlow = field(nativeModel, v241 ? "al" : "ai");
            busyValue = method(busyFlow.getClass(), v241 ? "b" : "d");
            responseFlow = v241 ? null : field(nativeModel, "l");
            responseValue = v241 ? null : method(responseFlow.getClass(), "d");
            if (v241) {
                threadInfoFlow = null;
                threadInfoValue = null;
                boardLimit = null;
            } else {
                // The stock long-press reads the current thread from the ViewModel's af flow.
                threadInfoFlow = field(nativeModel, "af");
                threadInfoValue = method(threadInfoFlow.getClass(), "d");
                Class<?> limits = Class.forName("o.kUGNk$write", false, target.getClass().getClassLoader());
                Class<?> boardType = Class.forName("jp.syoboi.a2chMate.client.BBSUrlInfo", false,
                        target.getClass().getClassLoader());
                boardLimit = method(limits, "b", Context.class, boardType);
            }
            adapter = method(recycler.getClass(), "getAdapter");
            Object nativeAdapter = adapter.invoke(recycler);
            if (nativeAdapter == null) throw new IllegalStateException("Response adapter is not ready");
            itemCount = method(nativeAdapter.getClass(), "getItemCount");
            resumed = target.getClass().getMethod("isResumed");
            visible = target.getClass().getMethod("isVisible");
            timing = new LegacyAutoReloadTiming(minimumMillis, v241);
            String root = v241 ? "o.honorsDebugCertificates$" : "o.zzacz$";
            startEvent = root + (v241 ? "write" : "RemoteActionCompatParcelizer");
            successEvent = root + (v241 ? "_init_lambda2" : "r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ");
            emptyEvent = root + (v241 ? "IconCompatParcelizer" : "read");
            errorEvent = root + (v241 ? "ComponentActivity" : "write");
            finishedEvent = root + (v241 ? "read" : "ComponentActivity");
            invalidEvent = root + (v241 ? "RemoteActionCompatParcelizer" : "IconCompatParcelizer");
        }

        void startScrolling(boolean afterUpdate) throws Exception {
            Object target = fragment.get();
            View view = list.get();
            if (target == null || view == null) return;
            timing.reading();
            starting = true;
            try {
                if (afterUpdate || view.canScrollVertically(1)) {
                    startScroll.invoke(target);
                    scrolling = true;
                }
                // Keep the display on while waiting too, not just while scrolling.
                view.setKeepScreenOn(true);
            } finally { starting = false; }
        }

        void updateTitle() {
            updateTitleInterval(titleBar.get(), timing.intervalMillis());
        }

        void completed(boolean hasNew, boolean refreshLayout) {
            if (!timing.isLoading()) return;
            timing.completed(hasNew, SystemClock.elapsedRealtime());
            settleUntil = SystemClock.elapsedRealtime() + 500;
            awaitingLayout = !v241 && refreshLayout;
            if (!awaitingLayout) cancelViewportGuard();
            playAfterLayout = !v241 && polling && hasNew;
        }

        private List<?> responses() throws Exception {
            if (responseValue == null) return null;
            Object state = responseValue.invoke(responseFlow);
            Object rows = state == null ? null : field(state, "c");
            return rows instanceof List<?> ? (List<?>) rows : null;
        }

        private int latestResponseNumber(List<?> rows) throws Exception {
            if (rows == null || rows.isEmpty()) return 0;
            Object last = rows.get(rows.size() - 1);
            return NativeFields.find(last.getClass(), "o").getInt(last);
        }

        private int displayedCount() throws Exception {
            View view = list.get();
            Object currentAdapter = view == null ? null : adapter.invoke(view);
            return currentAdapter == null ? 0 : ((Number) itemCount.invoke(currentAdapter)).intValue();
        }

        // 191/226 stop polling when the native board response limit is reached.
        private boolean atBoardLimit(Object target, View view) throws Exception {
            if (boardLimit == null) return false;
            Object board = threadInfoValue.invoke(threadInfoFlow);
            List<?> rows = responses();
            if (board == null || rows == null) return false;
            int limit = ((Number) boardLimit.invoke(null, view.getContext(), board)).intValue();
            return rows.size() >= limit;
        }

        private void captureBeforeReload() throws Exception {
            beforeReloadCount = displayedCount();
            beforeReloadNumber = 0;
            beforeReloadVisibleNumber = 0;
            try { beforeReloadNumber = latestResponseNumber(responses()); }
            catch (Exception unavailable) {
                Log.w("HaiagaruAutoReload", "Last response number unavailable", unavailable);
            }
            if (v241) return;
            View view = list.get();
            if (!(view instanceof ViewGroup)) return;
            try {
                ViewGroup container = (ViewGroup) view;
                Object rows = adapter.invoke(view);
                if (rows == null) return;
                Method item = FilterPosition.findItem(rows);
                Method position = method(view.getClass(), "getChildAdapterPosition", View.class);
                for (int index = 0; index < container.getChildCount(); index++) {
                    View child = container.getChildAt(index);
                    if (child.getBottom() <= view.getPaddingTop()) continue;
                    if (child.getTop() >= view.getHeight() - view.getPaddingBottom()) break;
                    int row = (Integer) position.invoke(view, child);
                    if (row < 0 || row >= beforeReloadCount) continue;
                    int number = ReadingPosition.number(ReadingPosition.response(item.invoke(rows, row)));
                    if (number <= 0) continue;
                    beforeReloadVisibleNumber = number;
                    beforeReloadVisibleOffset = child.getTop() - view.getPaddingTop();
                    return;
                }
            } catch (Exception unavailable) {
                Log.w("HaiagaruAutoReload", "Previous viewport unavailable", unavailable);
            }
        }

        private boolean restoreBeforeReload(View view) {
            int number = beforeReloadVisibleNumber;
            beforeReloadVisibleNumber = 0;
            if (number <= 0) return false;
            try {
                return FilterPosition.jumpToResponse(view, number, beforeReloadVisibleOffset);
            } catch (Exception unavailable) {
                Log.w("HaiagaruAutoReload", "Could not restore previous viewport", unavailable);
                return false;
            }
        }

        private void guardViewport() {
            View view = list.get();
            if (view == null || beforeReloadVisibleNumber <= 0 || viewportGuard != null) return;
            viewportGuard = () -> {
                if (!keepPosition() || !view.isAttachedToWindow()) {
                    cancelViewportGuard();
                    return true;
                }
                try {
                    if (displayedCount() <= beforeReloadCount) return true;
                    cancelViewportGuard();
                    if (restoreBeforeReload(view)) {
                        awaitingLayout = false;
                        return false;
                    }
                } catch (Exception unavailable) {
                    cancelViewportGuard();
                }
                return true;
            };
            view.getViewTreeObserver().addOnPreDrawListener(viewportGuard);
        }

        void cancelViewportGuard() {
            View view = list.get();
            if (viewportGuard != null && view != null && view.getViewTreeObserver().isAlive())
                view.getViewTreeObserver().removeOnPreDrawListener(viewportGuard);
            viewportGuard = null;
        }

        boolean hasNewReplies() {
            try {
                int current = latestResponseNumber(responses());
                return beforeReloadNumber > 0 && current > 0
                        ? current > beforeReloadNumber : displayedCount() > beforeReloadCount;
            } catch (Exception unavailable) {
                Log.w("HaiagaruAutoReload", "New responses unavailable", unavailable);
                return false;
            }
        }

        boolean keepPosition() {
            return !v241 && polling && Haiagaru.autoReloadOption(NO_FOLLOW);
        }

        void playNotification(View view) {
            if (!Haiagaru.autoReloadOption(SOUND)) return;
            try {
                Context context = view.getContext();
                AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                if (audio == null || audio.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) return;
                Ringtone ringtone = RingtoneManager.getRingtone(context,
                        notificationSound(context));
                if (ringtone != null) ringtone.play();
            } catch (RuntimeException error) {
                Log.w("HaiagaruAutoReload", "Notification sound unavailable", error);
            }
        }

        private Uri notificationSound(Context context) {
            String saved = SettingsProfiles.prefs(context).getString(SOUND_URI, "");
            if (saved != null && !saved.isEmpty()) {
                try {
                    Uri uri = Uri.parse(saved);
                    if ("content".equals(uri.getScheme())) return uri;
                } catch (RuntimeException ignored) { }
            }
            return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        }

        @Override public void run() {
            Object target = fragment.get();
            if (target == null || SESSIONS.get(target) != this) return;
            if (replying(target)) {
                if (!reply.open) MAIN.postDelayed(this, 250);
                return;
            }
            try {
                View view = list.get();
                if ((!v241 && !enabled242()) || view == null || !Boolean.TRUE.equals(resumed.invoke(target))
                        || !Boolean.TRUE.equals(visible.invoke(target)) || !view.hasWindowFocus()) {
                    stop(target);
                    return;
                }
                long now = SystemClock.elapsedRealtime();
                boolean nativeBusy = Boolean.TRUE.equals(busyValue.invoke(busyFlow));
                // Result flows can be missed while a collector changes lifecycle.
                // Native loading state is the final authority; never get stuck and
                // never issue a second request while its client is still running.
                if (timing.isLoading() && !nativeBusy && now - loadingSince >= 1000) {
                    boolean hasNew = hasNewReplies();
                    completed(hasNew, hasNew);
                }
                if (!timing.isLoading() && !nativeBusy && now >= settleUntil) {
                    if (pendingNetworkSuccess) {
                        pendingNetworkSuccess = false;
                        if (hasNewReplies()) {
                            timing.correctLastCompletion();
                            awaitingLayout = !v241;
                            playAfterLayout = polling;
                        }
                    }
                    if (playAfterLayout) {
                        playAfterLayout = false;
                        playNotification(view);
                    }
                    boolean keepPosition = keepPosition();
                    if (awaitingLayout) {
                        cancelViewportGuard();
                        // Native refresh can put the unread marker at the top.
                        // Resume from the viewport at the previous end instead.
                        if (restoreBeforeReload(view)) {
                            MAIN.postDelayed(this, 250);
                            return;
                        }
                        awaitingLayout = false;
                        if (!keepPosition) {
                            // Restart the native scroller after each new layout, even for short lists.
                            startScrolling(true);
                            updateTitle();
                            MAIN.postDelayed(this, 250);
                            return;
                        }
                    }
                    if (!keepPosition && view.canScrollVertically(1)) {
                        timing.reading();
                        if (!scrolling) startScrolling(false);
                    } else {
                        if (scrolling) {
                            scrolling = false;
                            stopScroll.invoke(target);
                        }
                        view.setKeepScreenOn(true);
                        timing.bottom(now);
                    }
                    // Like 191/226, reload on the timer even while scrolling.
                    if (timing.due(now)) {
                            if (atBoardLimit(target, view)) {
                                stop(target);
                                return;
                            }
                            Object nativeModel = model.get();
                            if (nativeModel == null) { stop(target); return; }
                            captureBeforeReload();
                            pendingNetworkSuccess = false;
                            loadingSince = now;
                            timing.loading();
                            polling = true;
                            // The stock list can consume the new rows before the
                            // result event. Guard its first new frame as well.
                            if (keepPosition()) guardViewport();
                            // Match the stock refresh button's force flag. false
                            // may only reuse the cached list after initial loading.
                            boolean accepted = Boolean.TRUE.equals(reload.invoke(nativeModel, true));
                            if (!accepted) {
                                completed(false, false);
                            }
                    }
                }
                updateTitle();
                MAIN.postDelayed(this, 250);
            } catch (Exception error) {
                stop(target);
                Log.e("HaiagaruAutoReload", "Auto reload stopped after an error", error);
            }
        }
    }
}
