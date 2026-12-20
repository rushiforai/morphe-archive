package app.zen.extension.tv;

import android.graphics.Rect;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * «Виртуальный фокус» для элементов Compose, которые приложение не делает выбираемыми с пульта
 * (строки блока новостей, рубрики «Красота и стиль», «Спорт»… в «Видео» и «Статьях», кнопки внутри карточек).
 *
 * Элементы берутся из семантики Compose (то же дерево, что видят службы специальных возможностей):
 * кликабельные узлы, а если их нет — текстовые. Стрелки переводят выделение между ними и обычными
 * элементами окна, ОК нажимает элемент (действие «клик» семантики или касание в центре).
 * Рамку рисует {@link FocusHighlighter}.
 */
final class VirtualFocus {
    private static final int MAX_DEPTH = 40;
    private static final float TINY_DP = 64;

    static final class Target {
        final View host;
        final int id;
        final Rect rect; // в координатах корневого view окна
        final boolean clickable;

        Target(View host, int id, Rect rect, boolean clickable) {
            this.host = host;
            this.id = id;
            this.rect = rect;
            this.clickable = clickable;
        }
    }

    private static WeakReference<View> rootRef = new WeakReference<>(null);
    private static WeakReference<View> hostRef = new WeakReference<>(null);
    private static int nodeId;
    private static boolean nodeClickable;
    private static final Rect current = new Rect();
    private static long refreshedAt;
    private static Method getChildId;
    private static boolean getChildIdResolved;
    private static final Map<Class<?>, Boolean> COMPOSE_ROOTS = new WeakHashMap<>();

    private VirtualFocus() {}

    // ---------- состояние ----------

    static boolean isActive(View root) {
        View host = hostRef.get();
        if (rootRef.get() != root || host == null) return false;
        if (!host.isAttachedToWindow() || !host.isShown() || root.isInTouchMode()) {
            clear();
            return false;
        }
        return true;
    }

    static void clear() {
        if (hostRef.get() != null) {
            hostRef = new WeakReference<>(null);
            View root = rootRef.get();
            if (root != null) root.invalidate();
        }
    }

    /** Прямоугольник выделения (в координатах корня) для рамки; обновляет его после прокрутки. */
    static boolean rect(View root, Rect out) {
        if (!isActive(root)) return false;
        long now = SystemClock.uptimeMillis();
        if (now - refreshedAt > 80) {
            refreshedAt = now;
            Rect fresh = bounds(root, hostRef.get(), nodeId);
            if (fresh == null || !visible(root, hostRef.get(), fresh)) {
                clear();
                return false;
            }
            current.set(fresh);
        }
        out.set(current);
        return true;
    }

    private static void set(View root, Target t) {
        rootRef = new WeakReference<>(root);
        hostRef = new WeakReference<>(t.host);
        nodeId = t.id;
        nodeClickable = t.clickable;
        current.set(t.rect);
        refreshedAt = SystemClock.uptimeMillis();
        root.invalidate();
    }

    // ---------- корни Compose ----------

    /** Корневой view Compose (AndroidComposeView; имя класса обфусцировано, но у него свой getFocusedRect). */
    static boolean isComposeRoot(View v) {
        if (!(v instanceof ViewGroup)) return false;
        Class<?> cls = v.getClass();
        Boolean cached = COMPOSE_ROOTS.get(cls);
        if (cached != null) return cached;
        boolean r = false;
        View parent = v.getParent() instanceof View ? (View) v.getParent() : null;
        if (parent != null && parent.getClass().getName().endsWith("ComposeView")) r = true;
        if (!r) {
            try {
                cls.getDeclaredMethod("getFocusedRect", Rect.class);
                r = cls.getName().indexOf("Compose") >= 0 || cls.getSuperclass() == ViewGroup.class;
            } catch (Throwable ignored) {
            }
        }
        COMPOSE_ROOTS.put(cls, r);
        return r;
    }

    /** Внутри Compose ничего не выбрано (рамка была бы вокруг всего view). */
    static boolean hasNoInnerFocus(View compose) {
        Rect r = new Rect();
        compose.getFocusedRect(r);
        return r.width() >= compose.getWidth() * 0.95f && r.height() >= compose.getHeight() * 0.95f;
    }

    private static void composeRoots(View v, List<View> out) {
        if (!v.isShown()) return;
        if (isComposeRoot(v)) {
            out.add(v);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) composeRoots(g.getChildAt(i), out);
        }
    }

    // ---------- семантика ----------

    private static final class Node {
        final int id;
        final Rect rect;
        final boolean clickable;
        final boolean text;
        /** Небольшой узел у правого края шапки экрана (аватарка, погода). */
        boolean headerIcon;

        Node(int id, Rect rect, boolean clickable, boolean text) {
            this.id = id;
            this.rect = rect;
            this.clickable = clickable;
            this.text = text;
        }
    }

    private static Method childIdMethod() {
        if (!getChildIdResolved) {
            getChildIdResolved = true;
            try {
                getChildId = AccessibilityNodeInfo.class.getMethod("getChildId", int.class);
            } catch (Throwable t) {
                TvLog.add("Семантика: getChildId недоступен");
            }
        }
        return getChildId;
    }

    /** Элементы одного view Compose, видимые на экране. */
    static List<Target> targets(View root, View host) {
        List<Target> result = new ArrayList<>();
        try {
            AccessibilityNodeProvider provider = host.getAccessibilityNodeProvider();
            Method m = childIdMethod();
            if (provider == null) return result;
            int[] rootLoc = new int[2];
            root.getLocationOnScreen(rootLoc);
            Rect visibleHost = new Rect();
            if (!host.getGlobalVisibleRect(visibleHost)) return result;
            List<Node> nodes = new ArrayList<>();
            scanW = root.getWidth();
            scanH = root.getHeight();
            scanDensity = root.getResources().getDisplayMetrics().density;
            if (m != null) {
                try {
                    walk(provider, AccessibilityNodeProvider.HOST_VIEW_ID, m, rootLoc, visibleHost, nodes, 0);
                } catch (Throwable t) {
                    nodes.clear();
                    getChildId = null;
                }
            }
            if (getChildId == null) {
                // Без getChildId: перебор номеров узлов семантики.
                for (int id = 0; id < 20000 && nodes.size() < 600; id++) {
                    AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
                    if (info != null) addNode(info, id, rootLoc, visibleHost, nodes);
                }
            }
            float density = host.getResources().getDisplayMetrics().density;
            float tiny = TINY_DP * density;
            boolean anyClickable = false;
            for (Node n : nodes) anyClickable |= n.clickable;
            for (Node n : nodes) {
                if (anyClickable) {
                    if (!n.clickable && !n.headerIcon) continue;
                    // Контейнер, внутри которого есть крупные кликабельные элементы (строки), — не цель.
                    boolean container = false;
                    for (Node o : nodes) {
                        if (o == n || !o.clickable || !n.rect.contains(o.rect) || o.rect.equals(n.rect)) continue;
                        if (o.rect.width() > tiny || o.rect.height() > tiny) { container = true; break; }
                    }
                    if (container) continue;
                } else if (!n.text && !n.headerIcon) {
                    continue;
                }
                if (n.rect.width() >= root.getWidth() * 0.95f && n.rect.height() >= root.getHeight() * 0.8f) continue;
                boolean dup = false;
                for (Target t : result) if (t.rect.equals(n.rect)) { dup = true; break; }
                if (!dup) result.add(new Target(host, n.id, n.rect, n.clickable));
            }
        } catch (Throwable t) {
            Log.w(TvMode.TAG, "semantics", t);
        }
        return result;
    }

    private static void walk(AccessibilityNodeProvider provider, int id, Method m, int[] rootLoc, Rect visibleHost,
                             List<Node> out, int depth) throws Exception {
        if (depth > MAX_DEPTH || out.size() > 600) return;
        AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
        if (info == null) return;
        if (id != AccessibilityNodeProvider.HOST_VIEW_ID) addNode(info, id, rootLoc, visibleHost, out);
        int count = info.getChildCount();
        for (int i = 0; i < count; i++) {
            long childId = (Long) m.invoke(info, i);
            walk(provider, (int) (childId >> 32), m, rootLoc, visibleHost, out, depth + 1);
        }
    }

    private static void addNode(AccessibilityNodeInfo info, int id, int[] rootLoc, Rect visibleHost, List<Node> out) {
        if (info.isVisibleToUser()) {
            Rect r = new Rect();
            info.getBoundsInScreen(r);
            Rect inWindow = new Rect(r);
            inWindow.offset(-rootLoc[0], -rootLoc[1]);
            // getGlobalVisibleRect — в координатах окна; корень окна обычно в (0, 0).
            Rect clipped = new Rect(inWindow);
            if (clipped.intersect(visibleHost)
                    && clipped.width() * (long) clipped.height() >= inWindow.width() * (long) inWindow.height() * 0.5f) {
                boolean clickable = info.isClickable();
                if (!clickable) {
                    for (AccessibilityNodeInfo.AccessibilityAction a : info.getActionList()) {
                        if (a.getId() == AccessibilityNodeInfo.ACTION_CLICK) { clickable = true; break; }
                    }
                }
                boolean text = !TextUtils.isEmpty(info.getText()) && info.getChildCount() == 0;
                boolean header = isHeaderIcon(clipped);
                if (clickable || text || header) {
                    Node n = new Node(id, clipped, clickable, text);
                    n.headerIcon = header;
                    out.add(n);
                }
            }
        }
    }

    private static int scanW, scanH;
    private static float scanDensity = 1f;

    /** Небольшой элемент у правого края шапки экрана (аватарка профиля, погода). */
    private static boolean isHeaderIcon(Rect r) {
        if (scanW <= 0 || scanH <= 0) return false;
        float min = 12 * scanDensity, max = 80 * scanDensity;
        return r.bottom <= scanH * 0.2f && r.centerX() >= scanW * 0.7f
                && r.width() >= min && r.height() >= min && r.width() <= max && r.height() <= max;
    }

    /**
     * Аватарка «Дзена» в правом верхнем углу (профиль, настройки). Ищется в семантике Compose как самый
     * правый небольшой элемент шапки; нажимается действием «клик» или касанием. Если в семантике её нет —
     * касание там, где она нарисована (правый верхний угол шапки).
     */
    static boolean openProfile(View root) {
        List<View> hosts = new ArrayList<>();
        composeRoots(root, hosts);
        Method m = childIdMethod();
        int[] rootLoc = new int[2];
        root.getLocationOnScreen(rootLoc);
        scanW = root.getWidth();
        scanH = root.getHeight();
        scanDensity = root.getResources().getDisplayMetrics().density;
        Node best = null;
        View bestHost = null;
        View headerHost = null;
        Rect headerRect = null;
        for (View host : hosts) {
            Rect vis = new Rect();
            if (!host.getGlobalVisibleRect(vis)) continue;
            if (vis.top <= scanH * 0.2f && vis.right >= scanW * 0.9f
                    && (headerRect == null || vis.top < headerRect.top)) {
                headerHost = host;
                headerRect = vis;
            }
            AccessibilityNodeProvider provider = host.getAccessibilityNodeProvider();
            if (provider == null || m == null) continue;
            List<Node> nodes = new ArrayList<>();
            try {
                walk(provider, AccessibilityNodeProvider.HOST_VIEW_ID, m, rootLoc, vis, nodes, 0);
            } catch (Throwable t) {
                continue;
            }
            for (Node n : nodes) {
                if (!n.headerIcon) continue;
                if (best == null || n.rect.centerX() > best.rect.centerX() + 2
                        || (Math.abs(n.rect.centerX() - best.rect.centerX()) <= 2 && n.clickable && !best.clickable)) {
                    best = n;
                    bestHost = host;
                }
            }
        }
        clear();
        if (best != null) {
            boolean clicked = false;
            if (best.clickable) {
                try {
                    AccessibilityNodeProvider provider = bestHost.getAccessibilityNodeProvider();
                    clicked = provider != null && provider.performAction(best.id, AccessibilityNodeInfo.ACTION_CLICK, null);
                } catch (Throwable t) {
                    Log.w(TvMode.TAG, "profile click", t);
                }
            }
            if (!clicked) SideRail.tap(root, best.rect.exactCenterX(), best.rect.exactCenterY());
            TvLog.add("Профиль: аватарка " + best.rect.toShortString() + " — " + (clicked ? "нажата" : "касание"));
            return true;
        }
        float x, y;
        if (headerRect != null) {
            x = headerRect.right - 22 * scanDensity;
            y = headerRect.top + 26 * scanDensity;
        } else {
            x = scanW - 22 * scanDensity;
            y = 26 * scanDensity;
        }
        SideRail.tap(root, x, y);
        TvLog.add("Профиль: аватарки нет в семантике — касание в углу (" + Math.round(x) + ", " + Math.round(y) + ")"
                + (headerHost == null ? ", шапка не найдена" : ""));
        return headerHost != null;
    }

    private static Rect bounds(View root, View host, int id) {
        try {
            AccessibilityNodeProvider provider = host.getAccessibilityNodeProvider();
            if (provider == null) return null;
            AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
            if (info == null) return null;
            Rect r = new Rect();
            info.getBoundsInScreen(r);
            int[] rootLoc = new int[2];
            root.getLocationOnScreen(rootLoc);
            r.offset(-rootLoc[0], -rootLoc[1]);
            return r;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Видна ли часть r (обрезает r по видимой части host). */
    private static boolean visible(View root, View host, Rect r) {
        Rect vis = new Rect();
        if (!host.getGlobalVisibleRect(vis)) return false;
        Rect c = new Rect(r);
        if (!c.intersect(vis) || c.height() < r.height() * 0.4f) return false;
        r.set(c);
        return true;
    }

    // ---------- выбор следующего ----------

    /** Оценка кандидата dst из src в направлении dir (меньше — лучше), или -1, если он не в той стороне. */
    static long score(Rect src, Rect dst, int dir) {
        int major, minor;
        boolean overlap;
        switch (dir) {
            case View.FOCUS_DOWN:
                if (dst.centerY() <= src.centerY() + 2 || dst.bottom <= src.bottom) return -1;
                major = Math.max(0, dst.top - src.bottom) * 2 + (dst.centerY() - src.centerY());
                minor = Math.abs(dst.centerX() - src.centerX());
                overlap = dst.left < src.right && dst.right > src.left;
                break;
            case View.FOCUS_UP:
                if (dst.centerY() >= src.centerY() - 2 || dst.top >= src.top) return -1;
                major = Math.max(0, src.top - dst.bottom) * 2 + (src.centerY() - dst.centerY());
                minor = Math.abs(dst.centerX() - src.centerX());
                overlap = dst.left < src.right && dst.right > src.left;
                break;
            case View.FOCUS_RIGHT:
                if (dst.centerX() <= src.centerX() + 2 || dst.right <= src.right) return -1;
                major = Math.max(0, dst.left - src.right) * 2 + (dst.centerX() - src.centerX());
                minor = Math.abs(dst.centerY() - src.centerY());
                overlap = dst.top < src.bottom && dst.bottom > src.top;
                break;
            case View.FOCUS_LEFT:
                if (dst.centerX() >= src.centerX() - 2 || dst.left >= src.left) return -1;
                major = Math.max(0, src.left - dst.right) * 2 + (src.centerX() - dst.centerX());
                minor = Math.abs(dst.centerY() - src.centerY());
                overlap = dst.top < src.bottom && dst.bottom > src.top;
                break;
            default:
                return -1;
        }
        long s = 13L * major * major + (long) minor * minor;
        return overlap ? s : s + 4_000_000_000L;
    }

    /** Лучший элемент Compose в направлении dir (из всех view Compose окна, кроме exclude). */
    static Target best(View root, Rect from, int dir, View onlyHost, View exclude) {
        List<View> hosts = new ArrayList<>();
        if (onlyHost != null) hosts.add(onlyHost); else composeRoots(root, hosts);
        Target best = null;
        long bestScore = Long.MAX_VALUE;
        for (View h : hosts) {
            if (h == exclude) continue;
            for (Target t : targets(root, h)) {
                if (t.rect.equals(from)) continue;
                long s = score(from, t.rect, dir);
                if (s >= 0 && s < bestScore) { bestScore = s; best = t; }
            }
        }
        return best;
    }

    /** Ближайший обычный фокусируемый view в направлении dir (кроме host и его потомков). */
    static View nativeBest(View root, Rect from, int dir, View excludeHost, long[] scoreOut) {
        ArrayList<View> focusables = new ArrayList<>();
        root.addFocusables(focusables, dir);
        View best = null;
        long bestScore = Long.MAX_VALUE;
        int[] rootLoc = new int[2];
        root.getLocationInWindow(rootLoc);
        Rect r = new Rect();
        int[] loc = new int[2];
        for (View v : focusables) {
            if (v == root || !v.isShown() || v instanceof SideRail) continue;
            if (excludeHost != null && (isDescendant(v, excludeHost) || isDescendant(excludeHost, v))) continue;
            if (!v.getGlobalVisibleRect(r)) continue;
            long s = score(from, r, dir);
            if (s >= 0 && s < bestScore) { bestScore = s; best = v; }
        }
        if (scoreOut != null) scoreOut[0] = bestScore;
        return best;
    }

    private static boolean isDescendant(View v, View ancestor) {
        for (View p = v; p != null; p = p.getParent() instanceof View ? (View) p.getParent() : null) {
            if (p == ancestor) return true;
        }
        return false;
    }

    /** Войти в элементы view Compose, получившего фокус целиком: элемент, ближайший к from в направлении dir. */
    static boolean enter(View root, View compose, Rect from, int dir) {
        List<Target> list = targets(root, compose);
        if (list.isEmpty()) return false;
        Target best = null;
        long bestScore = Long.MAX_VALUE;
        for (Target t : list) {
            long s = from == null ? edgeScore(t.rect, dir) : score(from, t.rect, dir);
            if (s < 0) s = edgeScore(t.rect, dir) + 8_000_000_000L;
            if (s < bestScore) { bestScore = s; best = t; }
        }
        if (best == null) return false;
        set(root, best);
        log("вход", best);
        return true;
    }

    private static long edgeScore(Rect r, int dir) {
        switch (dir) {
            case View.FOCUS_DOWN: return (long) r.top * 10_000 + r.left;
            case View.FOCUS_UP: return (long) (100_000 - r.bottom) * 10_000 + r.left;
            case View.FOCUS_RIGHT: return (long) r.left * 10_000 + r.top;
            default: return (long) (100_000 - r.right) * 10_000 + r.top;
        }
    }

    /** Из обычного фокуса: есть ли элемент Compose в направлении dir ближе, чем next (или next нет). */
    static boolean tryEnterFrom(View root, Rect from, int dir, View next) {
        Target t = best(root, from, dir, null, null);
        if (t == null) return false;
        if (next != null) {
            Rect nr = new Rect();
            if (next.getGlobalVisibleRect(nr)) {
                long ns = score(from, nr, dir);
                if (ns >= 0 && ns <= score(from, t.rect, dir)) return false;
            }
        }
        set(root, t);
        log("переход", t);
        return true;
    }

    private static long loggedAt;

    static boolean select(View root, Target t) {
        set(root, t);
        log("выбор", t);
        return true;
    }

    /**
     * В фокусе целый блок: view Compose без выбранного внутри элемента или карточка, внутри которой
     * несколько строк Compose (блок «Главное» со списком новостей). Выбирает строку, ближайшую к from.
     */
    static boolean splitFocused(View root, View f, Rect from, int dir) {
        if (isComposeRoot(f)) {
            if (!hasNoInnerFocus(f)) return false;
            return enter(root, f, from, dir);
        }
        if (!(f instanceof ViewGroup)) return false;
        Rect box = new Rect();
        if (!f.getGlobalVisibleRect(box)) return false;
        List<View> hosts = new ArrayList<>();
        composeRoots(f, hosts);
        if (hosts.isEmpty()) return false;
        List<Target> rows = new ArrayList<>();
        for (View h : hosts) {
            for (Target t : targets(root, h)) {
                if (box.contains(t.rect) && t.rect.width() >= box.width() * 0.5f) rows.add(t);
            }
        }
        if (rows.size() < 2) return false;
        Target best = null;
        long bestScore = Long.MAX_VALUE;
        for (Target t : rows) {
            long sc = from == null || from.equals(box) ? edgeScore(t.rect, dir) : score(from, t.rect, dir);
            if (sc < 0) sc = edgeScore(t.rect, dir) + 8_000_000_000L;
            if (sc < bestScore) { bestScore = sc; best = t; }
        }
        if (best == null) return false;
        set(root, best);
        log("строка блока", best);
        return true;
    }

    private static void log(String what, Target t) {
        long now = SystemClock.uptimeMillis();
        if (now - loggedAt < 3000) return; // журнал не засоряем каждым нажатием
        loggedAt = now;
        TvLog.add("Виртуальный фокус (" + what + "): " + t.rect.toShortString() + (t.clickable ? "" : " текст"));
    }

    // ---------- кнопки ----------

    /** Кнопки, пока активен виртуальный фокус. true — обработано. */
    static boolean onKey(final View root, KeyEvent event) {
        if (!isActive(root)) return false;
        int code = event.getKeyCode();
        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
        int dir;
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_UP: dir = View.FOCUS_UP; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: dir = View.FOCUS_DOWN; break;
            case KeyEvent.KEYCODE_DPAD_LEFT: dir = View.FOCUS_LEFT; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: dir = View.FOCUS_RIGHT; break;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
                if (!down && event.getRepeatCount() == 0) click(root);
                return true;
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_ESCAPE:
                clear();
                return false;
            default:
                return false;
        }
        if (!down) return true;
        move(root, dir);
        return true;
    }

    private static void move(final View root, final int dir) {
        move(root, dir, true);
    }

    private static boolean move(final View root, final int dir, boolean allowScroll) {
        Rect from = new Rect();
        if (!rect(root, from)) return false;
        View host = hostRef.get();
        Target inside = best(root, from, dir, host, null);
        long insideScore = inside == null ? Long.MAX_VALUE : score(from, inside.rect, dir);
        Target other = best(root, from, dir, null, host);
        long otherScore = other == null ? Long.MAX_VALUE : score(from, other.rect, dir);
        long[] ns = new long[1];
        View nat = nativeBest(root, from, dir, host, ns);
        long nativeScore = nat == null ? Long.MAX_VALUE : ns[0];

        // Слишком далеко (за краем экрана) — сначала прокрутка, а не прыжок.
        long far = 13L * root.getHeight() * root.getHeight();
        if (allowScroll && (dir == View.FOCUS_UP || dir == View.FOCUS_DOWN)) {
            if (insideScore > far && insideScore != Long.MAX_VALUE) insideScore = Long.MAX_VALUE;
        }
        if (inside != null && insideScore != Long.MAX_VALUE && insideScore <= otherScore && insideScore <= nativeScore) {
            set(root, inside);
            return true;
        }
        if (other != null && otherScore <= nativeScore) {
            set(root, other);
            return true;
        }
        if (nat != null) {
            clear();
            if (nat.requestFocus(dir)) {
                if (isComposeRoot(nat)) enterLater(root, nat, from, dir);
                else {
                    final View n = nat;
                    final Rect f0 = new Rect(from);
                    TvMode.MAIN.post(new Runnable() {
                        @Override public void run() {
                            try {
                                if (root.findFocus() == n) splitFocused(root, n, f0, dir);
                            } catch (Throwable ignored) {
                            }
                        }
                    });
                }
                return true;
            }
            rootRef = new WeakReference<>(root);
            hostRef = new WeakReference<>(host);
        }
        if (!allowScroll) return false;
        // Дальше ничего нет: прокрутка или боковая панель.
        boolean vertical = dir == View.FOCUS_UP || dir == View.FOCUS_DOWN;
        int sign = dir == View.FOCUS_DOWN || dir == View.FOCUS_RIGHT ? 1 : -1;
        if (dir == View.FOCUS_LEFT) {
            if (host != null && host.canScrollHorizontally(-1)) {
                swipeHorizontal(root, from, sign);
                retryAfterScroll(root, dir);
                return true;
            }
            SideRail rail = SideRail.forRoot(root);
            if (rail != null && rail.open(host != null ? host : root.findFocus())) {
                clear();
                return true;
            }
            return false;
        }
        if (!vertical) {
            swipeHorizontal(root, from, sign);
            retryAfterScroll(root, dir);
            return true;
        }
        if (RemoteKeys.scrollFor(root, host, sign)) retryAfterScroll(root, dir);
        return true;
    }

    private static void retryAfterScroll(final View root, final int dir) {
        final Rect before = new Rect(current);
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    Rect now = new Rect();
                    if (!rect(root, now)) {
                        // Выделенный элемент ушёл за край — берём ближайший к прежнему месту.
                        View host = hostRef.get();
                        Target t = best(root, before, dir, null, null);
                        if (t == null && host != null) enter(root, host, null, dir);
                        else if (t != null) set(root, t);
                        return;
                    }
                    move(root, dir, false);
                } catch (Throwable e) {
                    Log.w(TvMode.TAG, "virtual retry", e);
                }
            }
        }, 380);
    }

    /** Фокус перешёл на view Compose целиком: через кадр, если внутри ничего не выбрано, — выбрать элемент. */
    static void enterLater(final View root, final View compose, final Rect from, final int dir) {
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    if (root.findFocus() == compose && hasNoInnerFocus(compose)) enter(root, compose, from, dir);
                } catch (Throwable e) {
                    Log.w(TvMode.TAG, "virtual enter", e);
                }
            }
        }, 60);
    }

    private static void click(View root) {
        View host = hostRef.get();
        if (host == null) return;
        boolean done = false;
        if (nodeClickable) {
            try {
                AccessibilityNodeProvider provider = host.getAccessibilityNodeProvider();
                done = provider != null && provider.performAction(nodeId, AccessibilityNodeInfo.ACTION_CLICK, null);
            } catch (Throwable t) {
                Log.w(TvMode.TAG, "virtual click", t);
            }
        }
        if (!done) SideRail.tap(root, current.exactCenterX(), current.exactCenterY());
        diagnosePagesLater(root);
    }

    /** Через 2 с после нажатия: что показывает страница рубрики (для журнала, если она пустая). */
    private static void diagnosePagesLater(final View root) {
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                try {
                    View pages = findPages(root);
                    if (pages == null) return;
                    ViewGroup g = (ViewGroup) pages;
                    StringBuilder sb = new StringBuilder("Страницы рубрик: ");
                    for (int i = 0; i < g.getChildCount(); i++) {
                        View c = g.getChildAt(i);
                        if (c.getVisibility() != View.VISIBLE) continue;
                        int[] items = new int[1];
                        countItems(c, items);
                        Rect r = new Rect();
                        boolean vis = c.getGlobalVisibleRect(r);
                        sb.append(c.getWidth()).append('x').append(c.getHeight())
                                .append(vis ? " видна " + r.toShortString() : " не видна")
                                .append(", карточек ").append(items[0])
                                .append(", прокрутка ").append(pages.getParent() instanceof View ? ((View) pages.getParent()).getScrollY() : 0)
                                .append("; ");
                    }
                    TvLog.add(sb.toString());
                } catch (Throwable t) {
                    Log.w(TvMode.TAG, "pages", t);
                }
            }
        }, 2000);
    }

    private static View findPages(View v) {
        if (!v.isShown()) return null;
        if (v.getClass().getName().endsWith("PagesHostView") && v.getHeight() > 0) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View f = findPages(g.getChildAt(i));
                if (f != null) return f;
            }
        }
        return null;
    }

    private static void countItems(View v, int[] out) {
        if (ListFocus.isRecycler(v.getClass())) {
            out[0] += ((ViewGroup) v).getChildCount();
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) countItems(g.getChildAt(i), out);
        }
    }

    private static void swipeHorizontal(View root, Rect at, int sign) {
        RemoteKeys.swipeHorizontal(root, at.centerY(), sign);
    }
}
