package app.zen.extension.tv;

import android.app.Activity;
import android.os.SystemClock;
import android.util.Log;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.WebView;
import android.widget.AbsListView;
import android.widget.TextView;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Кнопки пульта. Обёртка над Window.Callback окна: сначала кнопку обрабатывает приложение и
 * обычная навигация фокуса Android, а этот класс включается только там, где они ничего не делают.
 *
 * <ul>
 *   <li>Стрелка, которой некуда перевести фокус → прокрутка ближайшего списка, статьи или веб-страницы
 *       (в «Роликах» и других списках с постраничной прокруткой — переход к следующей странице).</li>
 *   <li>Стрелка влево, когда слева ничего нет → выдвигается боковая панель вкладок ({@link SideRail}).</li>
 *   <li>Веб-страницы и статьи: ↑/↓ прокручивают страницу; если прокрутить нечем — «пальцем».</li>
 *   <li>Открытый плеер — кнопки обрабатывает {@link TvPlayer}.</li>
 *   <li>ОК на элементе, который реагирует только на касания (карточки лент, видео в «Роликах») → касание
 *       в центре элемента.</li>
 *   <li>Ничего не выбрано — стрелка выбирает первый элемент экрана; в фокусе сам список — его элемент.</li>
 * </ul>
 */
final class RemoteKeys implements InvocationHandler {
    private static final String RECYCLER_VIEW = "androidx.recyclerview.widget.RecyclerView";

    private final Window window;
    private final Window.Callback original;
    /** ОК был нажат на элементе, который его не обработал: на отпускание делаем касание. */
    private boolean pendingTap;

    private RemoteKeys(Window window, Window.Callback original) {
        this.window = window;
        this.original = original;
    }

    static void wrap(Window window) {
        Window.Callback callback = window.getCallback();
        if (callback == null) return;
        if (Proxy.isProxyClass(callback.getClass())
                && Proxy.getInvocationHandler(callback) instanceof RemoteKeys) return;
        Object proxy = Proxy.newProxyInstance(Window.Callback.class.getClassLoader(),
                new Class<?>[]{Window.Callback.class}, new RemoteKeys(window, callback));
        window.setCallback((Window.Callback) proxy);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (args != null && args.length == 1 && args[0] instanceof KeyEvent
                && "dispatchKeyEvent".equals(method.getName())) {
            KeyEvent event = (KeyEvent) args[0];
            final int dir = arrowDirection(event);
            android.graphics.Rect before = null;
            try {
                if (beforeApp(event)) return true;
                if (dir != 0 && TvMode.isTvDevice()) {
                    View root = window.peekDecorView();
                    if (root != null) {
                        before = focusRect(root);
                        if (preferCompose(root, dir, before)) return true;
                    }
                }
            } catch (Throwable t) {
                Log.e(TvMode.TAG, "key (before)", t);
            }
            boolean handled = (Boolean) call(method, args);
            if (!handled) {
                try {
                    handled = onUnhandledKey(event);
                } catch (Throwable t) {
                    Log.e(TvMode.TAG, "key", t);
                }
            }
            if (dir != 0 && TvMode.isTvDevice()) splitAfterMove(dir, before);
            return handled;
        }
        if (method.getDeclaringClass() == Object.class) {
            if ("equals".equals(method.getName())) return proxy == args[0];
            if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
        }
        return call(method, args);
    }

    private static int arrowDirection(KeyEvent event) {
        if (event.getAction() != KeyEvent.ACTION_DOWN) return 0;
        switch (event.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_UP: return View.FOCUS_UP;
            case KeyEvent.KEYCODE_DPAD_DOWN: return View.FOCUS_DOWN;
            case KeyEvent.KEYCODE_DPAD_LEFT: return View.FOCUS_LEFT;
            case KeyEvent.KEYCODE_DPAD_RIGHT: return View.FOCUS_RIGHT;
            default: return 0;
        }
    }

    /** Прямоугольник элемента в фокусе в координатах корня (null — ничего не выбрано). */
    static android.graphics.Rect focusRect(View root) {
        android.graphics.Rect r = new android.graphics.Rect();
        if (VirtualFocus.rect(root, r)) return r;
        View f = root.findFocus();
        if (f == null || f == root) return null;
        if (f instanceof TextView) f.getDrawingRect(r); else f.getFocusedRect(r);
        r.offset(-f.getScrollX(), -f.getScrollY());
        int[] loc = new int[2];
        int[] rootLoc = new int[2];
        f.getLocationInWindow(loc);
        root.getLocationInWindow(rootLoc);
        r.offset(loc[0] - rootLoc[0], loc[1] - rootLoc[1]);
        return r;
    }

    /**
     * Перед обычной навигацией: если в нужной стороне ближе обычного следующего элемента есть элемент Compose,
     * который пульт сам не выбирает (рубрики «Видео» и «Статей», строки блока новостей), — выбрать его.
     * Внутри Compose с собственным фокусом навигацию оставляем приложению.
     */
    private boolean preferCompose(View root, int dir, android.graphics.Rect from) {
        if (from == null || VirtualFocus.isActive(root)) return false;
        View f = root.findFocus();
        if (f == null || f instanceof SideRail || TvPlayer.isPlayerMode(root)) return false;
        for (View v = f; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (VirtualFocus.isComposeRoot(v)) return false;
        }
        View next = f.focusSearch(dir);
        if (next == null || next == f || !next.isShown()) return false; // это решит onUnhandledKey
        return VirtualFocus.tryEnterFrom(root, from, dir, next);
    }

    /**
     * После перехода: в фокусе оказался целый блок (карточка со списком новостей, экран Compose без выбранного
     * элемента) — выбираем его строку, ближайшую к прежнему положению.
     */
    private void splitAfterMove(final int dir, final android.graphics.Rect before) {
        final View root = window.peekDecorView();
        if (root == null) return;
        TvMode.MAIN.post(new Runnable() {
            @Override public void run() {
                try {
                    if (VirtualFocus.isActive(root) || root.isInTouchMode()) return;
                    View f = root.findFocus();
                    if (f == null || f == root || f instanceof SideRail || TvPlayer.isPlayerMode(root)) return;
                    VirtualFocus.splitFocused(root, f, before, dir);
                } catch (Throwable t) {
                    Log.w(TvMode.TAG, "split", t);
                }
            }
        });
    }

    private Object call(Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(original, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    /**
     * Кнопки, которые нужно перехватить раньше приложения:
     * открытый плеер (перемотка, интерфейс, пауза, «Назад») и веб-страницы/статьи (прокрутка ↑/↓).
     */
    private boolean beforeApp(KeyEvent event) {
        if (!TvMode.isTvDevice()) return false;
        View root = window.peekDecorView();
        if (root == null) return false;
        int code = event.getKeyCode();
        if (isPlayerKey(code) && TvPlayer.isPlayerMode(root)) {
            Activity activity = TvMode.resumedActivity();
            if (activity != null && activity.getWindow() == window) {
                return TvPlayer.onKey(activity, root, event);
            }
        }
        if (code == KeyEvent.KEYCODE_BACK && TvPlayer.onBrowsingBack(root, event)) return true;
        if (code == KeyEvent.KEYCODE_DPAD_LEFT) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                leftOpenedRail = event.getRepeatCount() == 0 && openRailFromEdge(root);
                if (leftOpenedRail) return true;
            } else if (event.getAction() == KeyEvent.ACTION_UP && leftOpenedRail) {
                leftOpenedRail = false;
                return true;
            }
        }
        if (VirtualFocus.onKey(root, event)) return true;
        if (code == KeyEvent.KEYCODE_BACK && onBack(root, event)) return true;
        if (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN) {
            View focused = root.findFocus();
            View web = focused != null && isWebView(focused) ? focused : null;
            if (web == null && focused == null) web = largestWebView(root);
            if (web != null) {
                if (event.getAction() == KeyEvent.ACTION_DOWN) {
                    swipe(web, code == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1, 0, web.getWidth());
                }
                return true;
            }
        }
        return false;
    }

    /** Стрелка влево открыла боковую панель: отпускание тоже поглощаем. */
    private boolean leftOpenedRail;

    /**
     * Стрелка влево у левого края экрана (или когда ничего не выбрано) сразу выдвигает боковую панель —
     * раньше приложения и выбора элементов Compose, которые иначе забирают нажатие (верх ленты).
     * Карусель, которую ещё можно прокрутить влево, прокручивается как раньше.
     */
    private static boolean openRailFromEdge(View root) {
        SideRail rail = SideRail.forRoot(root);
        if (rail == null || rail.isOpen()) return false;
        View focused = root.findFocus();
        if (focused instanceof SideRail || TvPlayer.isViewerOpen(root)) return false;
        android.graphics.Rect r = focusRect(root);
        if (r != null) {
            float density = root.getResources().getDisplayMetrics().density;
            float edge = Math.max(64 * density, root.getWidth() * 0.12f);
            if (r.left > edge) return false;
            if (!VirtualFocus.isActive(root) && focused != null
                    && scrollableAncestor(focused, false, -1, root.getWidth() * 0.9f) != null) return false;
        }
        if (rail.open(focused)) {
            VirtualFocus.clear();
            return true;
        }
        TvLog.add("Боковая панель не выдвинулась: " + rail.whyNot());
        return false;
    }

    private static boolean isPlayerKey(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_DPAD_DOWN:
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_MEDIA_REWIND:
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
            case KeyEvent.KEYCODE_MEDIA_PLAY:
            case KeyEvent.KEYCODE_MEDIA_PAUSE:
                return true;
            default:
                return false;
        }
    }

    private static boolean isWebView(View v) {
        for (Class<?> c = v.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
            if (c == WebView.class) return true;
        }
        return false;
    }

    private static View largestWebView(View root) {
        View[] best = new View[1];
        long[] bestArea = new long[1];
        findWeb(root, best, bestArea, new android.graphics.Rect());
        if (best[0] == null) return null;
        long window = (long) root.getWidth() * root.getHeight();
        return bestArea[0] >= window * 0.3f ? best[0] : null;
    }

    private static void findWeb(View v, View[] best, long[] bestArea, android.graphics.Rect r) {
        if (!v.isShown()) return;
        if (isWebView(v) && v.getGlobalVisibleRect(r)) {
            long a = (long) r.width() * r.height();
            if (a > bestArea[0]) { bestArea[0] = a; best[0] = v; }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) findWeb(g.getChildAt(i), best, bestArea, r);
        }
    }

    /**
     * Прокрутка «пальцем»: медленное перетаскивание без броска по view (координаты локальные,
     * getRaw — экранные, как у настоящего касания; Compose и WebView понимают оба варианта).
     * События идут прямо во view, мимо ViewRootImpl, поэтому окно не переходит в режим касаний.
     */
    static void swipe(View target, int sign, float left, float right) {
        int h = target.getHeight();
        if (h <= 0) return;
        int[] loc = new int[2];
        target.getLocationOnScreen(loc);
        float x = (left + right) / 2f;
        float from = sign > 0 ? h * 0.78f : h * 0.22f;
        float to = sign > 0 ? h * 0.22f : h * 0.78f;
        long t0 = SystemClock.uptimeMillis();
        int steps = 12;
        dispatch(target, t0, t0, MotionEvent.ACTION_DOWN, x, from, loc);
        for (int i = 1; i <= steps; i++) {
            float y = from + (to - from) * i / steps;
            dispatch(target, t0, t0 + i * 16L, MotionEvent.ACTION_MOVE, x, y, loc);
        }
        // Пауза в конце — скорость ~0, чтобы список не «улетал» броском.
        dispatch(target, t0, t0 + steps * 16L + 120, MotionEvent.ACTION_MOVE, x, to, loc);
        dispatch(target, t0, t0 + steps * 16L + 130, MotionEvent.ACTION_UP, x, to, loc);
    }

    private static void dispatch(View target, long downTime, long time, int action, float x, float y, int[] loc) {
        MotionEvent e = MotionEvent.obtain(downTime, time, action, x + loc[0], y + loc[1], 0);
        e.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        e.offsetLocation(-loc[0], -loc[1]);
        target.dispatchTouchEvent(e);
        e.recycle();
    }

    /** Прокрутка содержимого «пальцем» в центре окна. */
    private static boolean swipeContent(View root, int sign) {
        swipe(root, sign, 0, root.getWidth());
        return true;
    }

    private boolean onUnhandledKey(KeyEvent event) {
        View root = window.peekDecorView();
        if (root == null) return false;
        int code = event.getKeyCode();

        if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            return onCenter(root, event);
        }

        int direction;
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_UP: direction = View.FOCUS_UP; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: direction = View.FOCUS_DOWN; break;
            case KeyEvent.KEYCODE_DPAD_LEFT: direction = View.FOCUS_LEFT; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: direction = View.FOCUS_RIGHT; break;
            default: return false;
        }
        if (event.getAction() != KeyEvent.ACTION_DOWN) return false;

        boolean vertical = direction == View.FOCUS_UP || direction == View.FOCUS_DOWN;
        int sign = direction == View.FOCUS_DOWN || direction == View.FOCUS_RIGHT ? 1 : -1;

        View focused = root.findFocus();
        if (focused == null && TvMode.isTvDevice() && root instanceof ViewGroup) {
            // Ничего не выбрано (только что открылся экран): выбираем первый элемент.
            try {
                if (((ViewGroup) root).requestFocus(direction) && root.findFocus() != null) return true;
            } catch (Throwable ignored) {
            }
        }
        if (focused == null) {
            if (TvMode.isTvDevice() && enterComposeInsteadOfScroll(root, null, direction, vertical, sign)) return true;
            // Фокусироваться не на чем (например, открытая статья): просто прокручиваем.
            if (direction == View.FOCUS_LEFT && focusTabBar(root, null)) return true;
            if (!vertical) return false;
            View target = largestScrollable(root, true, sign);
            if (target != null) return scroll(target, true, sign);
            return TvMode.isTvDevice() && swipeContent(root, sign);
        }
        View next = focused.focusSearch(direction);
        if (next != null && next != focused && next.isShown() && canTakeFocus(next)) {
            return false; // фокус переведёт обычная навигация Android
        }
        // В фокусе сам список (элементы стали выбираемыми позже) — переходим к его элементам.
        if (focused instanceof ViewGroup && ListFocus.isRecycler(focused.getClass()) && hasFocusableChild((ViewGroup) focused)) {
            if (((ViewGroup) focused).requestFocus(direction) && root.findFocus() != focused) return true;
        }
        if (TvMode.isTvDevice() && enterComposeInsteadOfScroll(root, focused, direction, vertical, sign)) return true;

        if (direction == View.FOCUS_LEFT) {
            // Карусель внутри экрана прокручиваем, а с края экрана переходим на панель вкладок.
            View carousel = scrollableAncestor(focused, false, sign, root.getWidth() * 0.9f);
            if (carousel != null) return scroll(carousel, false, sign);
            if (focusTabBar(root, focused)) return true;
        }

        View target = scrollableAncestor(focused, vertical, sign, Float.MAX_VALUE);
        if (target == null) target = largestScrollable(root, vertical, sign);
        if (target != null) return scroll(target, vertical, sign);
        // Compose-списки и статьи не сообщают, что их можно прокрутить: прокручиваем «пальцем».
        if (vertical && TvMode.isTvDevice()) return swipeContent(root, sign);
        return false;
    }

    /**
     * Обычной навигации некуда идти. Элемент Compose в этой стороне выбираем, если он внутри того, что
     * прокручивалось бы (строки внутри ленты), или если прокручивать уже нечего (рубрики над лентой).
     */
    private static boolean enterComposeInsteadOfScroll(View root, View focused, int dir, boolean vertical, int sign) {
        android.graphics.Rect from = focusRect(root);
        if (from == null) {
            // Ничего не выбрано: первый элемент Compose от края экрана.
            from = new android.graphics.Rect(0, 0, root.getWidth(), 0);
            if (dir == View.FOCUS_UP) from.set(0, root.getHeight(), root.getWidth(), root.getHeight());
            else if (dir != View.FOCUS_DOWN) return false;
        }
        VirtualFocus.Target t = VirtualFocus.best(root, from, dir, null, null);
        if (t == null) return false;
        View scroller = focused != null ? scrollableAncestor(focused, vertical, sign, Float.MAX_VALUE) : null;
        if (scroller == null) scroller = largestScrollable(root, vertical, sign);
        if (scroller != null) {
            android.graphics.Rect s = new android.graphics.Rect();
            if (!scroller.getGlobalVisibleRect(s)) return false;
            if (!s.contains(t.rect.centerX(), t.rect.centerY())) return false;
            // Далеко внизу (за пределами экрана, но в списке) — сначала прокрутка.
            if (vertical && VirtualFocus.score(from, t.rect, dir) > 13L * root.getHeight() * root.getHeight()) return false;
        }
        return VirtualFocus.select(root, t);
    }

    // ---------- «Назад» ----------

    private boolean backWouldExit;
    private static long exitArmedAt;

    /**
     * «Назад» на телевизоре не закрывает приложение сразу. Если у «Дзена» нет своего обработчика (экран —
     * корень вкладки) и «Назад» закрыл бы приложение: с другой вкладки — переход на «Главную», на «Главной» —
     * подсказка «нажмите ещё раз», и только второе нажатие выходит.
     */
    private boolean onBack(View root, KeyEvent event) {
        Activity activity = TvMode.resumedActivity();
        if (activity == null || activity.getWindow() != window || !activity.isTaskRoot()) return false;
        long now = SystemClock.uptimeMillis();
        boolean armed = now - exitArmedAt < 2500;
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() == 0) backWouldExit = !armed && wouldExit(activity);
            return backWouldExit;
        }
        if (event.getAction() != KeyEvent.ACTION_UP || !backWouldExit) return false;
        backWouldExit = false;
        SideRail rail = SideRail.forRoot(root);
        int current = rail != null ? rail.currentTab() : -1;
        if (current > 0 && rail.selectTab(0)) {
            TvLog.add("«Назад»: корень вкладки — переход на первую вкладку");
            return true;
        }
        exitArmedAt = now;
        android.widget.Toast.makeText(activity, "Нажмите «Назад» ещё раз, чтобы выйти", android.widget.Toast.LENGTH_SHORT).show();
        return true;
    }

    /** У OnBackPressedDispatcher нет включённых обработчиков — «Назад» завершит активити. */
    private static boolean wouldExit(Activity activity) {
        try {
            Method get = null;
            for (Class<?> c = activity.getClass(); c != null && get == null; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    if ("getOnBackPressedDispatcher".equals(m.getName()) && m.getParameterTypes().length == 0) { get = m; break; }
                }
            }
            if (get == null) return false;
            get.setAccessible(true);
            Object dispatcher = get.invoke(activity);
            if (dispatcher == null) return false;
            boolean foundList = false;
            for (java.lang.reflect.Field f : dispatcher.getClass().getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(dispatcher);
                if (!(v instanceof Iterable)) continue;
                foundList = true;
                for (Object cb : (Iterable<?>) v) {
                    if (cb != null && callbackEnabled(cb)) return false;
                }
            }
            return foundList;
        } catch (Throwable t) {
            Log.w(TvMode.TAG, "back check", t);
            return false;
        }
    }

    private static boolean callbackEnabled(Object cb) throws IllegalAccessException {
        Class<?> base = cb.getClass();
        while (base.getSuperclass() != null && base.getSuperclass() != Object.class) base = base.getSuperclass();
        for (java.lang.reflect.Field f : base.getDeclaredFields()) {
            if (f.getType() == boolean.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                return f.getBoolean(cb);
            }
        }
        return true; // неизвестно — считаем, что приложение обработает само
    }

    // ---------- помощники для VirtualFocus ----------

    /** Прокрутить список, в котором лежит host (или самый большой на экране). */
    static boolean scrollFor(View root, View host, int sign) {
        View target = host != null ? scrollableAncestor(host, true, sign, Float.MAX_VALUE) : null;
        if (target == null) target = largestScrollable(root, true, sign);
        if (target != null) return scroll(target, true, sign);
        return swipeContent(root, sign);
    }

    /** Горизонтальная прокрутка «пальцем» по строке y (карусели Compose: рубрики, сюжеты). */
    static void swipeHorizontal(View root, int y, int sign) {
        int w = root.getWidth();
        if (w <= 0) return;
        int[] loc = new int[2];
        root.getLocationOnScreen(loc);
        float from = sign > 0 ? w * 0.7f : w * 0.3f;
        float to = sign > 0 ? w * 0.35f : w * 0.65f;
        long t0 = SystemClock.uptimeMillis();
        int steps = 10;
        dispatchXY(root, t0, t0, MotionEvent.ACTION_DOWN, from, y, loc);
        for (int i = 1; i <= steps; i++) {
            dispatchXY(root, t0, t0 + i * 16L, MotionEvent.ACTION_MOVE, from + (to - from) * i / steps, y, loc);
        }
        dispatchXY(root, t0, t0 + steps * 16L + 120, MotionEvent.ACTION_MOVE, to, y, loc);
        dispatchXY(root, t0, t0 + steps * 16L + 130, MotionEvent.ACTION_UP, to, y, loc);
    }

    private static void dispatchXY(View target, long downTime, long time, int action, float x, float y, int[] loc) {
        MotionEvent e = MotionEvent.obtain(downTime, time, action, x + loc[0], y + loc[1], 0);
        e.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        e.offsetLocation(-loc[0], -loc[1]);
        target.dispatchTouchEvent(e);
        e.recycle();
    }

    /** ОК на элементе, который не обрабатывает нажатие (только жесты касанием) → касание. */
    private boolean onCenter(View root, KeyEvent event) {
        View focused = root.findFocus();
        if (focused == null || focused instanceof TextView && ((TextView) focused).onCheckIsTextEditor()) {
            pendingTap = false;
            return false;
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() == 0) pendingTap = !focused.isClickable() && !focused.isLongClickable();
            return pendingTap;
        }
        if (event.getAction() == KeyEvent.ACTION_UP && pendingTap) {
            pendingTap = false;
            tapCenter(root, focused);
            return true;
        }
        return false;
    }

    private static void tapCenter(View root, View focused) {
        // Карточка ленты: касание по заголовку, а не по центру — в центре часто фото, и вместо статьи
        // открывался полноэкранный просмотр картинки.
        TextView title = focused instanceof ViewGroup ? titleIn((ViewGroup) focused, null) : null;
        if (title != null) {
            android.graphics.Rect t = new android.graphics.Rect();
            if (title.getGlobalVisibleRect(t)) {
                SideRail.tap(root, t.exactCenterX(), t.exactCenterY());
                return;
            }
        }
        android.graphics.Rect r = new android.graphics.Rect();
        if (focused instanceof TextView) focused.getDrawingRect(r); else focused.getFocusedRect(r);
        r.offset(-focused.getScrollX(), -focused.getScrollY());
        int[] loc = new int[2];
        int[] rootLoc = new int[2];
        focused.getLocationInWindow(loc);
        root.getLocationInWindow(rootLoc);
        float x = r.exactCenterX() + loc[0] - rootLoc[0];
        float y = r.exactCenterY() + loc[1] - rootLoc[1];
        SideRail.tap(root, x, y);
    }

    /** Самый «заголовочный» текст внутри карточки: видимый, длиннее 12 символов, с самым крупным шрифтом. */
    private static TextView titleIn(ViewGroup g, TextView best) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (!c.isShown()) continue;
            if (c instanceof TextView) {
                TextView tv = (TextView) c;
                CharSequence text = tv.getText();
                if (text != null && text.length() >= 12 && (best == null || tv.getTextSize() > best.getTextSize()
                        || tv.getTextSize() == best.getTextSize() && tv.getTop() < best.getTop())) {
                    best = tv;
                }
            } else if (c instanceof ViewGroup) {
                best = titleIn((ViewGroup) c, best);
            }
        }
        return best;
    }

    /** Выдвинуть боковую панель вкладок (или перейти на нижнюю панель, если боковой нет). */
    private static boolean focusTabBar(View root, View focused) {
        SideRail rail = SideRail.forRoot(root);
        if (rail != null) {
            if (focused == rail) return true;
            return rail.open(focused);
        }
        if (TvMode.tabBarId == 0) return false;
        View bar = root.findViewById(TvMode.tabBarId);
        if (bar == null || !bar.isShown() || (focused != null && isDescendant(focused, bar))) return false;
        return bar.requestFocus(View.FOCUS_LEFT);
    }

    private static boolean canTakeFocus(View v) {
        if (v.isFocusable()) return true;
        if (!(v instanceof ViewGroup)) return false;
        java.util.ArrayList<View> list = new java.util.ArrayList<>();
        v.addFocusables(list, View.FOCUS_DOWN);
        return !list.isEmpty();
    }

    private static boolean hasFocusableChild(ViewGroup g) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.isShown() && canTakeFocus(c)) return true;
        }
        return false;
    }

    private static boolean isDescendant(View view, View ancestor) {
        for (View v = view; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (v == ancestor) return true;
        }
        return false;
    }

    private static boolean canScroll(View v, boolean vertical, int sign) {
        return v.isShown() && (vertical ? v.canScrollVertically(sign) : v.canScrollHorizontally(sign));
    }

    private static View scrollableAncestor(View from, boolean vertical, int sign, float maxWidth) {
        for (View v = from; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (canScroll(v, vertical, sign) && v.getWidth() < maxWidth) return v;
        }
        return null;
    }

    /** Самый большой видимый view, который можно прокрутить в нужную сторону. */
    private static View largestScrollable(View root, boolean vertical, int sign) {
        View[] best = new View[1];
        long[] bestArea = new long[1];
        find(root, vertical, sign, best, bestArea, new android.graphics.Rect());
        return best[0];
    }

    private static void find(View v, boolean vertical, int sign, View[] best, long[] bestArea,
                             android.graphics.Rect r) {
        if (!v.isShown()) return;
        if (canScroll(v, vertical, sign) && v.getGlobalVisibleRect(r)) {
            long area = (long) r.width() * r.height();
            if (area > bestArea[0]) {
                bestArea[0] = area;
                best[0] = v;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) find(g.getChildAt(i), vertical, sign, best, bestArea, r);
        }
    }

    private static boolean scroll(View v, boolean vertical, int sign) {
        int size = vertical ? v.getHeight() : v.getWidth();
        int delta = sign * Math.max(1, Math.round(size * 0.6f));
        int dx = vertical ? 0 : delta;
        int dy = vertical ? delta : 0;
        try {
            if (isRecyclerView(v.getClass())) {
                Class<?> c = recyclerViewClass(v.getClass());
                // Постраничный список (PagerSnapHelper: «Ролики», ViewPager2) — к следующей странице.
                Object snap = c.getMethod("getOnFlingListener").invoke(v);
                if (snap != null) {
                    int velocity = ViewConfiguration.get(v.getContext()).getScaledMinimumFlingVelocity() * 6 * sign;
                    Object flung = c.getMethod("fling", int.class, int.class)
                            .invoke(v, vertical ? 0 : velocity, vertical ? velocity : 0);
                    if (Boolean.TRUE.equals(flung)) return done();
                }
                c.getMethod("smoothScrollBy", int.class, int.class).invoke(v, dx, dy);
                return done();
            }
            if (v instanceof AbsListView) {
                if (vertical) ((AbsListView) v).smoothScrollBy(dy, 250); else v.scrollBy(dx, 0);
                return done();
            }
            if (isStandardScroller(v)) {
                Method smooth = findMethod(v.getClass(), "smoothScrollBy");
                if (smooth != null) {
                    smooth.invoke(v, dx, dy); // ScrollView, NestedScrollView, HorizontalScrollView
                    return done();
                }
                v.scrollBy(dx, dy);
                return done();
            }
        } catch (Throwable t) {
            Log.w(TvMode.TAG, "smooth scroll failed: " + v.getClass().getName(), t);
        }
        // Свои контейнеры «Дзена» (шапка с рубриками над лентой, pull-to-refresh) нельзя сдвигать scrollBy:
        // содержимое уезжает за край и экран становится пустым. Прокручиваем «пальцем», как при касании.
        if (vertical) swipe(v, sign, 0, v.getWidth());
        else swipeHorizontal(v, v.getHeight() / 2, sign);
        return done();
    }

    /** Стандартные прокручиваемые view, у которых scrollBy — настоящая прокрутка содержимого. */
    private static boolean isStandardScroller(View v) {
        if (v instanceof android.widget.ScrollView || v instanceof android.widget.HorizontalScrollView
                || v instanceof WebView) return true;
        for (Class<?> c = v.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
            String n = c.getName();
            if (n.equals("androidx.core.widget.NestedScrollView") || n.equals("android.widget.ScrollView")) return true;
        }
        return false;
    }

    /** Рамка фокуса обновится сама на следующем кадре (onPreDraw). */
    private static boolean done() {
        return true;
    }

    private static Method findMethod(Class<?> c, String name) {
        for (; c != null && c != View.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, int.class, int.class);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private static boolean isRecyclerView(Class<?> c) {
        return recyclerViewClass(c) != null;
    }

    private static Class<?> recyclerViewClass(Class<?> c) {
        for (; c != null && c != View.class; c = c.getSuperclass()) {
            if (RECYCLER_VIEW.equals(c.getName())) return c;
        }
        return null;
    }
}
