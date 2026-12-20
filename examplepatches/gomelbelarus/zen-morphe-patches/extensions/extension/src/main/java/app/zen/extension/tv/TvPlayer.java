package app.zen.extension.tv;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Locale;

/**
 * Встроенный плеер «Дзена» на телевизоре — управление пультом, как в YouTube для Android TV.
 *
 * Патч вызывает {@link #onPlayWhenReady(Object, boolean)} из ExoPlayerImpl.setPlayWhenReady, так что
 * здесь известен плеер, который сейчас играет. Методы плеера (seekTo, setPlaybackSpeed, getCurrentMediaItem)
 * переименованы обфускатором, поэтому ищутся по сигнатуре в BasePlayer (классе, где объявлены play()/pause()).
 *
 * <ul>
 *   <li>Экран видео открывается во весь экран.</li>
 *   <li>ОК — пауза/воспроизведение и панель управления ({@link PlayerPanel}).</li>
 *   <li>←/→ — перемотка на 10 с (при удержании — по 30 с).</li>
 *   <li>↑ — панель с кнопками: перемотка, пауза, скорость, качество и субтитры (меню самого «Дзена»),
 *       рекомендации.</li>
 *   <li>↓ — рекомендации (видео под плеером); «Назад» оттуда возвращает к видео во весь экран.</li>
 *   <li>«Назад» — скрыть панель, затем закрыть плеер.</li>
 *   <li>Кнопки ⏯ / ⏪ / ⏩ на пульте тоже работают.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class TvPlayer {
    private static final String SHORTS_VIEWER =
            "com.yandex.zenkit.shortvideo.base.presentation.viewer.ViewerRecyclerView";
    private static final String VIDEO_COMPONENT = "com.yandex.zenkit.component.video.VideoLayeredComponentView";
    static final long SEEK_STEP_MS = 10_000;
    private static final long SEEK_FAST_STEP_MS = 30_000;
    static final float[] SPEEDS = {1f, 1.25f, 1.5f, 2f, 0.5f, 0.75f};

    private static WeakReference<Object> active = new WeakReference<>(null);
    private static Handler playerHandler;
    static volatile boolean playWhenReady;
    static volatile long position;
    static volatile long duration;
    static volatile float speed = 1f;
    static volatile String title;
    private static volatile long lastPlayAt;

    private static Method seekTo, setSpeed, currentMediaItem, getParameters;
    private static Method getPosition, getDuration, pauseMethod, playMethod;
    private static Class<?> reflectedClass;
    private static Object titleFor;

    private static Object fullscreenDoneFor;
    private static boolean viewerWasOpen;
    private static long lastSeekAt;
    private static long pendingSeekTarget = -1;

    /** Открыты рекомендации под видео (↓): клавиши идут в обычную навигацию по списку. */
    private static boolean browsing;
    private static WeakReference<Object> browsingPlayer = new WeakReference<>(null);

    /** Экраны VideoFeedRootScreen «Дзена» (переключают видео во весь экран по смене ориентации). */
    private static final java.util.List<WeakReference<Object>> videoRoots = new java.util.ArrayList<>();
    private static Method rootConfigMethod;

    private TvPlayer() {}

    /** Из конструктора VideoFeedRootScreen. */
    public static void onVideoRoot(Object screen) {
        try {
            synchronized (videoRoots) {
                for (int i = videoRoots.size() - 1; i >= 0; i--) {
                    if (videoRoots.get(i).get() == null) videoRoots.remove(i);
                }
                videoRoots.add(new WeakReference<>(screen));
                while (videoRoots.size() > 6) videoRoots.remove(0);
            }
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "video root", t);
        }
    }

    /** Открыт экран видео (слот video_viewer_container с крупным видео). */
    static boolean isViewerOpen(View root) {
        return viewerWasOpen && largestVideo(root, null) >= 0.2f;
    }

    // ---------- вызывается из байткода ExoPlayerImpl ----------

    /** ExoPlayerImpl.setPlayWhenReady(play). Возвращает значение, с которым продолжить (без изменений). */
    public static boolean onPlayWhenReady(Object player, boolean play) {
        try {
            if (!TvMode.isTvDevice()) return play;
            if (play) {
                boolean other = active.get() != player;
                active = new WeakReference<>(player);
                if (other) speed = 1f;
                Looper looper = Looper.myLooper();
                if (looper != null && (playerHandler == null || playerHandler.getLooper() != looper)) {
                    playerHandler = new Handler(looper);
                }
                lastPlayAt = SystemClock.uptimeMillis();
                pendingSeekTarget = -1;
                if (browsing && browsingPlayer.get() == player) {
                    // Из рекомендаций выбрано новое видео — снова во весь экран.
                    browsing = false;
                    fullscreenDoneFor = null;
                }
                scheduleFullscreen(player);
            }
            if (active.get() == player) {
                playWhenReady = play;
                TvMode.MAIN.post(new Runnable() {
                    @Override public void run() { PlayerPanel.refresh(); }
                });
            }
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "player hook", t);
        }
        return play;
    }

    // ---------- рефлексия ----------

    private static synchronized void reflect(Class<?> playerClass) {
        if (reflectedClass == playerClass) return;
        reflectedClass = playerClass;
        seekTo = currentMediaItem = setSpeed = null;
        getPosition = method(playerClass, "getCurrentPosition");
        getDuration = method(playerClass, "getDuration");
        getParameters = method(playerClass, "getPlaybackParameters");
        pauseMethod = method(playerClass, "pause");
        playMethod = method(playerClass, "play");
        for (Class<?> c = playerClass; c != null && c != Object.class; c = c.getSuperclass()) {
            if (!declares(c, "play") || !declares(c, "pause")) continue;
            for (Method m : c.getDeclaredMethods()) {
                if (Modifier.isAbstract(m.getModifiers()) || Modifier.isStatic(m.getModifiers())) continue;
                Class<?>[] p = m.getParameterTypes();
                if (seekTo == null && p.length == 1 && p[0] == long.class && m.getReturnType() == void.class) {
                    m.setAccessible(true);
                    seekTo = m;
                }
                if (setSpeed == null && p.length == 1 && p[0] == float.class && m.getReturnType() == void.class) {
                    m.setAccessible(true);
                    setSpeed = m; // BasePlayer.setPlaybackSpeed(float)
                }
                if (currentMediaItem == null && p.length == 0 && !m.getReturnType().isPrimitive()
                        && !m.getReturnType().getName().startsWith("java.")) {
                    m.setAccessible(true);
                    currentMediaItem = m;
                }
            }
            break;
        }
        TvLog.add("Плеер: перемотка " + (seekTo != null ? "есть" : "нет") + ", скорость " + (setSpeed != null ? "есть" : "нет"));
    }

    private static boolean declares(Class<?> c, String name) {
        try {
            c.getDeclaredMethod(name);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static Method method(Class<?> c, String name) {
        try {
            Method m = c.getMethod(name);
            m.setAccessible(true);
            return m;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Обновляет позицию, длительность, скорость и название на потоке плеера. */
    private static void refreshOnPlayerThread(Object player) {
        try {
            reflect(player.getClass());
            if (getPosition != null) position = (Long) getPosition.invoke(player);
            if (getDuration != null) duration = (Long) getDuration.invoke(player);
            if (getParameters != null) {
                Object params = getParameters.invoke(player);
                Float s = firstFloat(params);
                if (s != null && s > 0.05f && s < 8f) speed = s;
            }
            if (currentMediaItem != null) {
                Object item = currentMediaItem.invoke(player);
                if (item != titleFor) {
                    titleFor = item;
                    title = findTitle(item);
                }
            }
        } catch (Throwable t) {
            Log.w(TvMode.TAG, "player refresh", t);
        }
    }

    private static Float firstFloat(Object o) throws IllegalAccessException {
        if (o == null) return null;
        for (Field f : o.getClass().getDeclaredFields()) {
            if (f.getType() == float.class && !Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                return f.getFloat(o);
            }
        }
        return null;
    }

    /** Название видео: MediaItem.mediaMetadata.title (первый непустой текст в объекте с метаданными). */
    private static String findTitle(Object item) {
        if (item == null) return null;
        try {
            for (Field f : item.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                f.setAccessible(true);
                Object meta = f.get(item);
                if (meta == null || meta instanceof CharSequence || meta.getClass().getName().startsWith("java.")) continue;
                int texts = 0;
                CharSequence first = null;
                for (Field g : meta.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(g.getModifiers()) || g.getType() != CharSequence.class) continue;
                    texts++;
                    g.setAccessible(true);
                    Object v = g.get(meta);
                    if (first == null && v instanceof CharSequence && ((CharSequence) v).length() > 0) first = (CharSequence) v;
                }
                if (texts >= 5) return first == null ? null : first.toString();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Свежие значения: сразу, если плеер на главном потоке, иначе — чуть позже. */
    static void syncRefresh() {
        final Object player = active.get();
        Handler h = playerHandler;
        if (player == null || h == null) return;
        if (Looper.myLooper() == h.getLooper()) {
            refreshOnPlayerThread(player);
        } else {
            h.post(new Runnable() {
                @Override public void run() { refreshOnPlayerThread(player); }
            });
        }
    }

    private static void onPlayer(final Runnable r) {
        Handler h = playerHandler;
        if (h == null) return;
        if (Looper.myLooper() == h.getLooper()) r.run(); else h.post(r);
    }

    private static void invoke(Method m, Object target, Object... args) {
        if (m == null || target == null) return;
        try {
            m.invoke(target, args);
        } catch (Throwable t) {
            Log.w(TvMode.TAG, "invoke " + m.getName(), t);
        }
    }

    // ---------- действия ----------

    static void togglePause() {
        final Object player = active.get();
        if (player == null) return;
        final boolean pause = playWhenReady;
        onPlayer(new Runnable() {
            @Override public void run() {
                refreshOnPlayerThread(player);
                invoke(pause ? pauseMethod : playMethod, player);
            }
        });
        playWhenReady = !pause;
    }

    static void play(boolean play) {
        if (playWhenReady != play) togglePause();
    }

    /** Перемотка на step мс (со знаком); повторные нажатия складываются, пока плеер не догнал. */
    static long seekBy(long step) {
        final Object player = active.get();
        if (player == null) return position;
        long now = SystemClock.uptimeMillis();
        long base = pendingSeekTarget >= 0 && now - lastSeekAt < 1500 ? pendingSeekTarget : position;
        lastSeekAt = now;
        long target = Math.max(0, base + step);
        if (duration > 0) target = Math.min(target, Math.max(0, duration - 1000));
        pendingSeekTarget = target;
        position = target;
        final long seek = target;
        onPlayer(new Runnable() {
            @Override public void run() {
                reflect(player.getClass());
                invoke(seekTo, player, seek);
            }
        });
        return target;
    }

    /** Следующая скорость из {@link #SPEEDS}. */
    static float nextSpeed() {
        final Object player = active.get();
        int i = 0;
        for (int k = 0; k < SPEEDS.length; k++) if (Math.abs(SPEEDS[k] - speed) < 0.01f) i = k;
        final float next = SPEEDS[(i + 1) % SPEEDS.length];
        speed = next;
        if (player != null) onPlayer(new Runnable() {
            @Override public void run() {
                reflect(player.getClass());
                if (setSpeed == null) TvLog.add("Плеер: метод скорости не найден");
                invoke(setSpeed, player, next);
            }
        });
        return next;
    }

    /** Меню качества/субтитров самого «Дзена» (шестерёнка на видео). */
    static boolean openVideoSettings(View root) {
        int id = root.getResources().getIdentifier("iv_video_settings", "id", root.getContext().getPackageName());
        View scope = videoScope(root);
        View best = null;
        if (id != 0 && scope != null) best = findById(scope, id);
        if (best == null) {
            TvLog.add("Плеер: кнопка настроек видео не найдена");
            Toast.makeText(root.getContext(), "Настройки видео недоступны для этого видео", Toast.LENGTH_SHORT).show();
            return false;
        }
        boolean ok = best.performClick();
        if (!ok) {
            Rect r = new Rect();
            if (best.getGlobalVisibleRect(r)) {
                SideRail.tap(root, r.exactCenterX(), r.exactCenterY());
                ok = true;
            }
        }
        TvLog.add("Плеер: настройки видео — " + (ok ? "открыты" : "не открылись"));
        return ok;
    }

    private static View findById(View v, int id) {
        if (v.getId() == id && v.isAttachedToWindow()) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View f = findById(g.getChildAt(i), id);
                if (f != null) return f;
            }
        }
        return null;
    }

    // ---------- рекомендации ----------

    /** ↓: выйти из полного экрана и перевести фокус на список рекомендаций под видео. */
    static void showRecommendations(final Activity activity, final View root) {
        PlayerPanel.hide();
        browsing = true;
        browsingPlayer = new WeakReference<>(active.get());
        fullscreenDoneFor = null;
        setFullscreen(root, false);
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    if (largestVideo(root, null) >= 0.85f && !activity.isFinishing()) {
                        // Компонент видео не вышел из полного экрана сам — как кнопкой «Назад» в «Дзене».
                        TvLog.add("Рекомендации: выход из полного экрана через «Назад»");
                        activity.onBackPressed();
                    }
                    focusRecommendations(root, 0);
                } catch (Throwable t) {
                    Log.w(TvMode.TAG, "recommendations", t);
                }
            }
        }, 350);
    }

    private static void focusRecommendations(final View root, final int attempt) {
        View scope = videoScope(root);
        View list = scope == null ? null : findList(scope);
        if (list != null) {
            ListFocus.sync(root);
            if (list.requestFocus(View.FOCUS_DOWN) && root.findFocus() != null) {
                TvLog.add("Рекомендации: фокус на списке");
                return;
            }
        }
        if (attempt < 3) {
            TvMode.MAIN.postDelayed(new Runnable() {
                @Override public void run() { focusRecommendations(root, attempt + 1); }
            }, 300);
            return;
        }
        TvLog.add("Рекомендации: список не найден");
        Toast.makeText(root.getContext(), "Рекомендации не найдены", Toast.LENGTH_SHORT).show();
        returnToVideo(root);
    }

    private static View findList(View v) {
        if (!v.isShown()) return null;
        if (ListFocus.isRecycler(v.getClass()) && !SHORTS_VIEWER.equals(v.getClass().getName())
                && ((ViewGroup) v).getChildCount() > 0) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View f = findList(g.getChildAt(i));
                if (f != null) return f;
            }
        }
        return null;
    }

    /** «Назад» в рекомендациях: обратно к видео во весь экран. */
    static boolean onBrowsingBack(View root, KeyEvent event) {
        if (!browsing) return false;
        if (videoScope(root) == null || largestVideo(root, null) < 0.05f) {
            browsing = false;
            return false;
        }
        if (event.getAction() == KeyEvent.ACTION_UP) returnToVideo(root);
        return true;
    }

    private static void returnToVideo(View root) {
        browsing = false;
        fullscreenDoneFor = null;
        View focus = root.findFocus();
        if (focus != null) focus.clearFocus();
        setFullscreen(root, true);
        Object p = active.get();
        if (p != null) fullscreenDoneFor = p;
    }

    // ---------- полный экран ----------

    private static void scheduleFullscreen(final Object player) {
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    if (active.get() == player && playWhenReady) maybeFullscreen(player);
                } catch (Throwable t) {
                    Log.e(TvMode.TAG, "fullscreen", t);
                }
            }
        }, 700);
    }

    /**
     * Из слушателя разметки окна: экран видео открылся (видео может перейти из ленты без нового
     * setPlayWhenReady) — во весь экран; закрылся — панель и рекомендации сбрасываются.
     */
    static void onLayout(final View decor) {
        if (TvMode.videoViewerId == 0) return;
        View slot = decor.findViewById(TvMode.videoViewerId);
        boolean open = false;
        if (slot instanceof ViewGroup && ((ViewGroup) slot).getChildCount() > 0 && slot.isShown()) {
            open = largestVideo(decor, null) >= 0.2f;
        }
        if (PlayerPanel.isShown() && !isPlayerMode(decor)) PlayerPanel.hide();
        if (open == viewerWasOpen) return;
        viewerWasOpen = open;
        if (!open) {
            browsing = false;
            fullscreenDoneFor = null;
            return;
        }
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    if (!viewerWasOpen) return;
                    Object player = active.get();
                    if (player == null) {
                        TvLog.add("Экран видео открыт, плеер ещё не известен");
                        return;
                    }
                    maybeFullscreen(player);
                } catch (Throwable t) {
                    Log.e(TvMode.TAG, "viewer open", t);
                }
            }
        }, 900);
    }

    /** На телевизоре ориентация не меняется, поэтому «Дзен» не переключает видео во весь экран сам. */
    private static void maybeFullscreen(Object player) {
        if (fullscreenDoneFor == player || browsing) return;
        Activity activity = TvMode.resumedActivity();
        if (activity == null) return;
        View decor = activity.getWindow().peekDecorView();
        if (decor == null || largestVideo(decor, null) < 0.2f || shortsIn(videoScope(decor)) != null) return;
        fullscreenDoneFor = player;
        setFullscreen(decor, true);
    }

    /**
     * Во весь экран / обратно. «Дзен» переключает экран видео (вертикальный ↔ горизонтальный во весь экран)
     * в VideoFeedRootScreen.onConfigurationChanged — ему передаётся «поворот» телевизора. Если экран не
     * переключился — кнопка «развернуть» самого плеера (iv_expand).
     */
    private static void setFullscreen(final View decor, final boolean full) {
        Configuration cfg = new Configuration(decor.getResources().getConfiguration());
        cfg.orientation = full ? Configuration.ORIENTATION_LANDSCAPE : Configuration.ORIENTATION_PORTRAIT;
        int roots = rotateVideoRoots(decor, cfg);
        if (roots == 0) dispatchOrientation(decor, cfg, decor.getWidth() * decor.getHeight());
        if (!full) return;
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    if (browsing || !decor.isAttachedToWindow()) return;
                    float share = largestVideo(decor, null);
                    View[] vv = new View[1];
                    largestVideo(decor, vv);
                    Rect vr = new Rect();
                    if (vv[0] != null) vv[0].getGlobalVisibleRect(vr);
                    TvLog.add("Во весь экран: видео " + Math.round(share * 100) + "% " + vr.toShortString()
                            + " окно " + decor.getWidth() + "x" + decor.getHeight()
                            + (vv[0] != null ? " " + vv[0].getClass().getSimpleName() : "")
                            + "; экранов видео: " + roots + "; экран: " + currentScreens());
                    if (share >= 0.85f || share < 0.05f) return;
                    View scope = videoScope(decor);
                    int id = decor.getResources().getIdentifier("iv_expand", "id", decor.getContext().getPackageName());
                    View expand = id != 0 && scope != null ? findById(scope, id) : null;
                    boolean clicked = expand != null && expand.performClick();
                    TvLog.add("Во весь экран: кнопка «развернуть» — " + (expand == null ? "не найдена" : clicked ? "нажата" : "не нажалась"));
                } catch (Throwable t) {
                    Log.w(TvMode.TAG, "fullscreen check", t);
                }
            }
        }, 900);
    }

    /** onConfigurationChanged экранов видео «Дзена», которые сейчас на экране. Возвращает их число. */
    private static int rotateVideoRoots(View decor, Configuration cfg) {
        java.util.List<Object> live = new java.util.ArrayList<>();
        synchronized (videoRoots) {
            for (WeakReference<Object> ref : videoRoots) {
                Object o = ref.get();
                if (o != null) live.add(o);
            }
        }
        java.util.List<Object> shown = new java.util.ArrayList<>();
        for (Object o : live) if (screenShown(o, decor)) shown.add(o);
        if (shown.isEmpty() && !live.isEmpty()) shown.add(live.get(live.size() - 1));
        int n = 0;
        for (Object screen : shown) {
            try {
                Method m = rootConfigMethod;
                if (m == null || m.getDeclaringClass() != screen.getClass()) {
                    m = null;
                    for (Method x : screen.getClass().getDeclaredMethods()) {
                        Class<?>[] p = x.getParameterTypes();
                        if (p.length == 1 && p[0] == Configuration.class && x.getReturnType() == void.class
                                && !Modifier.isStatic(x.getModifiers())) {
                            m = x;
                            break;
                        }
                    }
                    if (m == null) continue;
                    m.setAccessible(true);
                    rootConfigMethod = m;
                }
                m.invoke(screen, cfg);
                n++;
            } catch (Throwable t) {
                Log.w(TvMode.TAG, "video root rotate", t);
                TvLog.add("Экран видео: ошибка поворота — " + t.getClass().getSimpleName());
            }
        }
        return n;
    }

    /** Какие экраны сейчас внутри экранов видео «Дзена» (для журнала): имя из x() экрана. */
    private static String currentScreens() {
        StringBuilder sb = new StringBuilder();
        java.util.List<Object> live = new java.util.ArrayList<>();
        synchronized (videoRoots) {
            for (WeakReference<Object> ref : videoRoots) {
                Object o = ref.get();
                if (o != null) live.add(o);
            }
        }
        for (Object root : live) {
            Object inner = null;
            try {
                for (Field f : root.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                    f.setAccessible(true);
                    Object holder = f.get(root);
                    if (holder == null || holder.getClass().getName().startsWith("android.")) continue;
                    for (Field g : holder.getClass().getDeclaredFields()) {
                        if (!g.getType().getName().endsWith("SimpleObservable")) continue;
                        g.setAccessible(true);
                        Object obs = g.get(holder);
                        if (obs == null) continue;
                        Method get = obs.getClass().getMethod("getValue");
                        inner = get.invoke(obs);
                        if (inner != null) break;
                    }
                    if (inner != null) break;
                }
            } catch (Throwable ignored) {
            }
            if (sb.length() > 0) sb.append(", ");
            sb.append(screenName(root)).append('/').append(inner == null ? "?" : screenName(inner));
        }
        return sb.length() == 0 ? "нет" : sb.toString();
    }

    private static String screenName(Object screen) {
        try {
            for (Method m : screen.getClass().getDeclaredMethods()) {
                if (m.getParameterTypes().length == 0 && m.getReturnType() == String.class
                        && !Modifier.isStatic(m.getModifiers()) && !"toString".equals(m.getName())) {
                    m.setAccessible(true);
                    Object s = m.invoke(screen);
                    if (s instanceof String && !((String) s).isEmpty()) return (String) s;
                }
            }
        } catch (Throwable ignored) {
        }
        return screen.getClass().getSimpleName();
    }

    /** У экрана «Дзена» есть view, которая сейчас показана в этом окне. */
    private static boolean screenShown(Object screen, View decor) {
        for (Class<?> c = screen.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || !View.class.isAssignableFrom(f.getType())) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(screen);
                    if (v instanceof View && ((View) v).isShown() && ((View) v).getRootView() == decor) return true;
                } catch (Throwable ignored) {
                }
            }
        }
        return false;
    }

    private static void dispatchOrientation(View v, Configuration cfg, int windowArea) {
        if (!v.isShown()) return;
        if (VIDEO_COMPONENT.equals(v.getClass().getName())) {
            if ((long) v.getWidth() * v.getHeight() >= windowArea * 0.3f) {
                try {
                    v.dispatchConfigurationChanged(cfg);
                } catch (Throwable t) {
                    Log.w(TvMode.TAG, "fullscreen", t);
                }
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) dispatchOrientation(g.getChildAt(i), cfg, windowArea);
        }
    }

    // ---------- пульт ----------

    private static long playerModeAt;
    private static boolean playerModeValue;
    private static WeakReference<View> playerModeRoot = new WeakReference<>(null);

    /** {@link #isPlayerMode(View)} не чаще раза в 250 мс (для отрисовки рамки фокуса). */
    static boolean isPlayerModeCached(View root) {
        long now = SystemClock.uptimeMillis();
        if (playerModeRoot.get() != root || now - playerModeAt > 250) {
            playerModeRoot = new WeakReference<>(root);
            playerModeAt = now;
            try {
                playerModeValue = isPlayerMode(root);
            } catch (Throwable t) {
                playerModeValue = false;
            }
        }
        return playerModeValue;
    }

    /** Открыт плеер: крупное видео на экране видео, не «Ролики» и не список рекомендаций. */
    static boolean isPlayerMode(View root) {
        Object player = active.get();
        if (player == null) return false;
        if (browsing && browsingPlayer.get() == player) return false;
        if (!playWhenReady && SystemClock.uptimeMillis() - lastPlayAt > 30 * 60_000L) return false;
        if (largestVideo(root, null) < 0.45f) return false;
        return shortsIn(videoScope(root)) == null;
    }

    /** Кнопки пульта в открытом плеере. Возвращает true, если кнопка обработана. */
    static boolean onKey(Activity activity, View root, KeyEvent event) {
        if (active.get() == null) return false;
        syncRefresh();
        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
        int code = event.getKeyCode();

        if (PlayerPanel.isFull()) {
            Boolean handled = PlayerPanel.onKey(activity, root, event);
            if (handled != null) return handled;
        }

        switch (code) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
            case KeyEvent.KEYCODE_MEDIA_REWIND:
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD: {
                if (!down) return true;
                long now = SystemClock.uptimeMillis();
                if (event.getRepeatCount() > 0 && now - lastSeekAt < 200) return true;
                boolean forward = code == KeyEvent.KEYCODE_DPAD_RIGHT || code == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD;
                long step = event.getRepeatCount() > 3 ? SEEK_FAST_STEP_MS : SEEK_STEP_MS;
                seekBy(forward ? step : -step);
                PlayerPanel.showCompact(root, forward ? "\u23E9" : "\u23EA");
                return true;
            }
            case KeyEvent.KEYCODE_DPAD_UP:
                if (down && event.getRepeatCount() == 0) PlayerPanel.showFull(root, PlayerPanel.BUTTON_PLAY);
                return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                if (down && event.getRepeatCount() == 0) showRecommendations(activity, root);
                return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
                if (event.getAction() == KeyEvent.ACTION_UP) {
                    togglePause();
                    PlayerPanel.showFull(root, PlayerPanel.BUTTON_PLAY);
                }
                return true;
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
            case KeyEvent.KEYCODE_MEDIA_PLAY:
            case KeyEvent.KEYCODE_MEDIA_PAUSE:
                if (event.getAction() == KeyEvent.ACTION_UP) {
                    if (code == KeyEvent.KEYCODE_MEDIA_PLAY) play(true);
                    else if (code == KeyEvent.KEYCODE_MEDIA_PAUSE) play(false);
                    else togglePause();
                    PlayerPanel.showCompact(root, playWhenReady ? "\u25B6" : "\u23F8");
                }
                return true;
            case KeyEvent.KEYCODE_BACK: {
                if (PlayerPanel.isShown()) {
                    if (event.getAction() == KeyEvent.ACTION_UP) PlayerPanel.hide();
                    return true;
                }
                if (event.getAction() != KeyEvent.ACTION_UP) return false;
                // Сначала «Назад» обрабатывает приложение (выход из полного экрана), затем, если
                // плеер ещё открыт, — ещё раз, чтобы закрыть его. Закрытое видео ставится на паузу.
                closeAfterBack(activity, active.get(), 2);
                return false;
            }
            default:
                return false;
        }
    }

    private static void closeAfterBack(final Activity activity, final Object player, final int attempts) {
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    View root = activity.getWindow().peekDecorView();
                    boolean open = root != null && !activity.isFinishing() && isPlayerMode(root);
                    if (open && attempts > 0 && TvMode.resumedActivity() == activity) {
                        activity.onBackPressed();
                        closeAfterBack(activity, player, attempts - 1);
                        return;
                    }
                    if (!open) stopClosed(player);
                } catch (Throwable t) {
                    Log.w(TvMode.TAG, "back", t);
                }
            }
        }, 650);
    }

    /** Плеер закрыт «Назад», а видео продолжает играть (мини-плеер, фон) — пауза. */
    private static void stopClosed(final Object player) {
        if (player == null) return;
        browsing = false;
        fullscreenDoneFor = null;
        PlayerPanel.hide();
        onPlayer(new Runnable() {
            @Override public void run() {
                reflect(player.getClass());
                invoke(pauseMethod, player);
            }
        });
        if (active.get() == player) playWhenReady = false;
        TvLog.add("Плеер закрыт — видео остановлено");
    }

    // ---------- поиск view ----------

    static View findShown(View v, String className) {
        if (!v.isShown()) return null;
        if (className.equals(v.getClass().getName())) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View f = findShown(g.getChildAt(i), className);
                if (f != null) return f;
            }
        }
        return null;
    }

    /** «Ролики» внутри view (null — нет). */
    static View shortsIn(View scope) {
        return scope == null ? null : findShown(scope, SHORTS_VIEWER);
    }

    /** Доля окна, которую занимает видимая часть view. */
    static float shareOf(View root, View v) {
        if (v == null) return 0f;
        Rect r = new Rect();
        if (!v.getGlobalVisibleRect(r)) return 0f;
        float area = (float) root.getWidth() * root.getHeight();
        return area <= 0 ? 0f : r.width() * (float) r.height() / area;
    }

    /**
     * Где искать открытый плеер: экран видео «Дзена» открывается в слоте video_viewer_container поверх
     * вкладок. Видео в лентах (внутри вкладок) плеером не считаются. В других активити — всё окно.
     */
    static View videoScope(View root) {
        if (TvMode.videoViewerId != 0) {
            View v = root.findViewById(TvMode.videoViewerId);
            if (v != null) return v;
        }
        if (TvMode.tabNavContainerId != 0 && root.findViewById(TvMode.tabNavContainerId) != null) return null;
        return root;
    }

    /** Доля окна, которую занимает самый большой видимый SurfaceView/TextureView открытого плеера. */
    static float largestVideo(View root, View[] out) {
        View scope = videoScope(root);
        if (scope == null) return 0f;
        View v = largestVideoView(scope);
        if (out != null && out.length > 0) out[0] = v;
        return shareOf(root, v);
    }

    static View largestVideoView(View root) {
        View[] best = new View[1];
        long[] bestArea = new long[1];
        findVideo(root, best, bestArea, new Rect());
        return best[0];
    }

    private static void findVideo(View v, View[] best, long[] bestArea, Rect r) {
        if (!v.isShown()) return;
        if ((v instanceof SurfaceView || v instanceof TextureView) && v.getGlobalVisibleRect(r)) {
            long a = (long) r.width() * r.height();
            if (a > bestArea[0]) {
                bestArea[0] = a;
                best[0] = v;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) findVideo(g.getChildAt(i), best, bestArea, r);
        }
    }

    static String time(long ms) {
        long s = Math.max(0, ms / 1000);
        long h = s / 3600, m = (s % 3600) / 60, sec = s % 60;
        return h > 0 ? String.format(Locale.US, "%d:%02d:%02d", h, m, sec) : String.format(Locale.US, "%d:%02d", m, sec);
    }

    static String speedLabel(float s) {
        if (Math.abs(s - Math.round(s)) < 0.01f) return Math.round(s) + "\u00D7";
        return String.format(Locale.US, "%.2f", s).replaceAll("0+$", "").replace('.', ',') + "\u00D7";
    }
}
