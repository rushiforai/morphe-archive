package app.zen.extension.tv;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Выдвижная боковая панель вкладок для телевизора.
 *
 * <ul>
 *   <li>Нижняя панель «Дзена» (tab_bar_container, ряд вкладок в Compose) на телевизоре убирается за нижний
 *       край экрана отрицательным отступом: она по-прежнему размечена и работает, но не видна и не занимает
 *       место — содержимое растягивается на весь экран.</li>
 *   <li>По стрелке влево (с левого края экрана) поверх содержимого выдвигается панель: крупные
 *       прямоугольные кнопки с закруглёнными углами и названиями вкладок (названия берутся из самой
 *       нижней панели), текущая вкладка отмечена, выбранная пультом кнопка — белая. ОК нажимает
 *       настоящую вкладку.</li>
 *   <li>Панель прячется сама: после выбора вкладки, по стрелке вправо или «Назад», когда фокус уходит
 *       и через несколько секунд без нажатий.</li>
 * </ul>
 *
 * Вкладки (границы, названия, выбранная) читаются из семантики Compose нижней панели. Если прочитать
 * семантику не удалось — панель делится на равные части, а кнопки называются «Вкладка N».
 */
final class SideRail extends View {
    private static final int FALLBACK_TABS = 5;
    private static final int MAX_SCAN_ID = 20000;
    private static final long AUTO_HIDE_MS = 6000;
    private static final float WIDTH_DP = 232;
    /** Последняя кнопка панели — аватарка «Дзена» (профиль и настройки). */
    private static final String PROFILE_LABEL = "Профиль и настройки";

    /** Контейнер вкладок → панель. */
    private static final Map<View, SideRail> RAILS = new WeakHashMap<>();

    /** Вкладка нижней панели: границы (в координатах панели), название, узел семантики. */
    private static final class Tab {
        final Rect bounds;
        String label;
        final int nodeId;
        final boolean selected;

        Tab(Rect bounds, String label, int nodeId, boolean selected) {
            this.bounds = bounds;
            this.label = label;
            this.nodeId = nodeId;
            this.selected = selected;
        }
    }

    /** Узел семантики, прочитанный из нижней панели. */
    private static final class Node {
        final Rect bounds;
        final String text;
        final int id;
        final boolean clickable;
        final boolean selected;

        Node(Rect bounds, String text, int id, boolean clickable, boolean selected) {
            this.bounds = bounds;
            this.text = text;
            this.id = id;
            this.clickable = clickable;
            this.selected = selected;
        }
    }

    private final LinearLayout container;
    private final View bar;
    private final float density;
    private final List<Tab> tabs = new ArrayList<>();
    private final List<RectF> slots = new ArrayList<>();
    private final Paint background = new Paint();
    private final Paint border = new Paint();
    private final Paint button = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint focusRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint title = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final int[] barLoc = new int[2];
    /** Названия вкладок с прошлого раза (если семантика в этот раз не дала текста). */
    private final List<String> knownLabels = new ArrayList<>();
    private int selected;
    private int current = -1;
    private boolean fromSemantics;
    private WeakReference<View> providerHost = new WeakReference<>(null);
    private WeakReference<View> returnFocus = new WeakReference<>(null);

    private final Runnable autoHide = new Runnable() {
        @Override public void run() { close(true); }
    };

    // ---------- установка ----------

    /**
     * Вызывается на каждый проход разметки окна: находит экран вкладок, прячет нижнюю панель и
     * держит наготове выдвижную панель.
     */
    static void sync(View decor) {
        if (TvMode.tabBarId == 0 || TvMode.tabNavContainerId == 0) return;
        View c = decor.findViewById(TvMode.tabNavContainerId);
        if (!(c instanceof LinearLayout)) return;
        LinearLayout container = (LinearLayout) c;
        View bar = container.findViewById(TvMode.tabBarId);
        if (bar == null || bar.getParent() != container) return;

        // Нижняя панель уходит за край: bottomMargin = -высота (размер и вкладки сохраняются).
        if (bar.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) bar.getLayoutParams();
            int h = bar.getHeight();
            if (h > 0 && lp.bottomMargin != -h) {
                lp.bottomMargin = -h;
                bar.setLayoutParams(lp);
            }
        }

        SideRail rail = RAILS.get(container);
        if (rail == null || !rail.isAttachedToWindow()) {
            ViewParent p = container.getParent();
            if (!(p instanceof FrameLayout)) return;
            rail = new SideRail(container.getContext(), container, bar);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    Math.round(WIDTH_DP * rail.density), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.START | Gravity.TOP);
            ((FrameLayout) p).addView(rail, lp);
            RAILS.put(container, rail);
            TvLog.add("Боковая панель готова");
        }
        if (rail.getVisibility() == VISIBLE && !rail.canOpen()) rail.close(false);
    }

    /** Панель для окна с корнем root (если в нём есть экран вкладок). */
    static SideRail forRoot(View root) {
        for (SideRail r : RAILS.values()) {
            if (r != null && r.isAttachedToWindow() && r.getRootView() == root) return r;
        }
        return null;
    }

    private SideRail(Context context, LinearLayout container, View bar) {
        super(context);
        this.container = container;
        this.bar = bar;
        density = getResources().getDisplayMetrics().density;
        setVisibility(GONE);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setElevation(16 * density);

        background.setColor(0xF0141418);
        border.setColor(0x33FFFFFF);
        focusRing.setStyle(Paint.Style.STROKE);
        focusRing.setStrokeWidth(3 * density);
        focusRing.setColor(0xFF2F7BFF);
        text.setTextSize(19 * density);
        text.setTextAlign(Paint.Align.LEFT);
        title.setTextSize(14 * density);
        title.setColor(0x99FFFFFF);
        title.setTextAlign(Paint.Align.LEFT);
    }

    boolean isOpen() {
        return getVisibility() == VISIBLE;
    }

    /** Почему панель сейчас не выдвигается (для журнала). */
    String whyNot() {
        if (!container.isShown()) return "экран вкладок скрыт";
        if (bar.getVisibility() != VISIBLE) return "нижняя панель скрыта";
        if (bar.getWidth() <= 0 || bar.getHeight() <= 0) return "нижняя панель не размечена";
        return "неизвестно";
    }

    private boolean canOpen() {
        return container.isShown() && bar.getVisibility() == VISIBLE && bar.getWidth() > 0 && bar.getHeight() > 0;
    }

    // ---------- открыть / закрыть ----------

    /** Стрелка влево с края экрана. */
    boolean open(View focused) {
        try {
            if (!canOpen()) return false;
            returnFocus = new WeakReference<>(focused);
            scan();
            if (current >= 0) selected = current;
            setVisibility(VISIBLE);
            bringToFront();
            requestFocus();
            restartAutoHide();
            invalidate();
            return true;
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "rail open", t);
            return false;
        }
    }

    void close(boolean restoreFocus) {
        try {
            if (getVisibility() != VISIBLE) return;
            removeCallbacks(autoHide);
            boolean hadFocus = hasFocus();
            setVisibility(GONE);
            if (restoreFocus && hadFocus) {
                View back = returnFocus.get();
                if (back == null || !back.isAttachedToWindow() || !back.isShown() || !back.requestFocus()) {
                    container.requestFocus();
                }
            }
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "rail close", t);
        }
    }

    private void restartAutoHide() {
        removeCallbacks(autoHide);
        postDelayed(autoHide, AUTO_HIDE_MS);
    }

    // ---------- вкладки ----------

    private void scan() {
        List<Tab> found = new ArrayList<>();
        try {
            found = scanSemantics();
        } catch (Throwable t) {
            Log.w(TvMode.TAG, "tab scan", t);
        }
        fromSemantics = !found.isEmpty();
        if (found.isEmpty()) {
            int n = knownLabels.isEmpty() ? FALLBACK_TABS : knownLabels.size();
            int w = bar.getWidth() / n;
            for (int i = 0; i < n; i++) {
                found.add(new Tab(new Rect(i * w, 0, (i + 1) * w, bar.getHeight()), null, Integer.MIN_VALUE, false));
            }
        }
        current = -1;
        for (int i = 0; i < found.size(); i++) {
            Tab t = found.get(i);
            if (t.selected && current < 0) current = i;
            if (TextUtils.isEmpty(t.label)) {
                t.label = i < knownLabels.size() && knownLabels.get(i) != null ? knownLabels.get(i) : "Вкладка " + (i + 1);
            }
        }
        if (fromSemantics) {
            knownLabels.clear();
            for (Tab t : found) knownLabels.add(t.label);
        }
        tabs.clear();
        tabs.addAll(found);
        if (selected > tabs.size()) selected = 0; // tabs.size() — кнопка профиля
        layoutSlots();
        StringBuilder sb = new StringBuilder("Вкладки" + (fromSemantics ? "" : " (без семантики)") + ":");
        for (Tab t : tabs) sb.append(" «").append(t.label).append('»');
        TvLog.add(sb.toString());
    }

    /** Вкладки нижней панели из семантики Compose, слева направо. */
    private List<Tab> scanSemantics() throws Exception {
        List<Tab> result = new ArrayList<>();
        View host = findProviderHost(bar);
        if (host == null) return result;
        AccessibilityNodeProvider provider = host.getAccessibilityNodeProvider();
        if (provider == null) return result;
        providerHost = new WeakReference<>(host);
        bar.getLocationOnScreen(barLoc);
        List<Node> nodes = new ArrayList<>();
        Method getChildId = null;
        try {
            getChildId = AccessibilityNodeInfo.class.getMethod("getChildId", int.class);
        } catch (Throwable ignored) {
        }
        if (getChildId != null) {
            try {
                walk(provider, AccessibilityNodeProvider.HOST_VIEW_ID, getChildId, nodes, 0);
            } catch (Throwable t) {
                nodes.clear();
            }
        }
        boolean anyClickable = false;
        for (Node n : nodes) anyClickable |= n.clickable;
        if (!anyClickable) {
            nodes.clear();
            for (int id = 0; id < MAX_SCAN_ID; id++) {
                AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
                if (info != null) collect(info, id, nodes);
            }
        }
        for (Node n : nodes) n.bounds.offset(-barLoc[0], -barLoc[1]);

        int barW = bar.getWidth(), barH = bar.getHeight();
        List<Node> candidates = new ArrayList<>();
        for (Node n : nodes) {
            Rect r = n.bounds;
            if (!n.clickable) continue;
            if (r.height() < barH * 0.4f || r.width() <= 0 || r.width() > barW * 0.6f) continue;
            if (r.right <= 0 || r.left >= barW || r.bottom <= 0 || r.top >= barH) continue;
            candidates.add(n);
        }
        // «Листья»: если узел содержит другой кликабельный узел, берём внутренний; без дублей.
        List<Node> leaves = new ArrayList<>();
        for (Node n : candidates) {
            boolean containsOther = false;
            for (Node o : candidates) {
                if (o != n && !o.bounds.equals(n.bounds) && n.bounds.contains(o.bounds)) { containsOther = true; break; }
            }
            boolean duplicate = false;
            for (Node l : leaves) if (l.bounds.equals(n.bounds)) duplicate = true;
            if (!containsOther && !duplicate) leaves.add(n);
        }
        if (leaves.size() < 2) return result;
        Collections.sort(leaves, new Comparator<Node>() {
            @Override public int compare(Node a, Node b) { return a.bounds.left - b.bounds.left; }
        });
        for (Node leaf : leaves) {
            String label = leaf.text;
            if (TextUtils.isEmpty(label)) {
                // Название — текст внутри вкладки (подпись под иконкой).
                for (Node n : nodes) {
                    if (n != leaf && !TextUtils.isEmpty(n.text) && leaf.bounds.contains(n.bounds.centerX(), n.bounds.centerY())) {
                        label = n.text;
                        break;
                    }
                }
            }
            boolean sel = leaf.selected;
            if (!sel) {
                for (Node n : nodes) {
                    if (n.selected && leaf.bounds.contains(n.bounds.centerX(), n.bounds.centerY())) { sel = true; break; }
                }
            }
            result.add(new Tab(new Rect(leaf.bounds), clean(label), leaf.id, sel));
        }
        return result;
    }

    private static String clean(String s) {
        if (s == null) return null;
        s = s.replace('\n', ' ').trim();
        // «Подписки, вкладка, 2 из 5» → «Подписки»
        int comma = s.indexOf(',');
        if (comma > 0) s = s.substring(0, comma).trim();
        return s.isEmpty() ? null : s;
    }

    private static void walk(AccessibilityNodeProvider provider, int id, Method getChildId,
                             List<Node> out, int depth) throws Exception {
        if (depth > 30) return;
        AccessibilityNodeInfo info = provider.createAccessibilityNodeInfo(id);
        if (info == null) return;
        collect(info, id, out);
        int count = info.getChildCount();
        for (int i = 0; i < count; i++) {
            long childId = (Long) getChildId.invoke(info, i);
            walk(provider, (int) (childId >> 32), getChildId, out, depth + 1);
        }
    }

    private static void collect(AccessibilityNodeInfo info, int id, List<Node> out) {
        Rect r = new Rect();
        info.getBoundsInScreen(r);
        if (r.isEmpty()) return;
        CharSequence t = info.getText();
        if (TextUtils.isEmpty(t)) t = info.getContentDescription();
        boolean clickable = info.isClickable();
        if (!clickable) {
            for (AccessibilityNodeInfo.AccessibilityAction a : info.getActionList()) {
                if (a.getId() == AccessibilityNodeInfo.ACTION_CLICK) { clickable = true; break; }
            }
        }
        out.add(new Node(r, t == null ? null : t.toString(), id, clickable, info.isSelected() || info.isChecked()));
    }

    private static View findProviderHost(View v) {
        if (v.getAccessibilityNodeProvider() != null) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View h = findProviderHost(g.getChildAt(i));
                if (h != null) return h;
            }
        }
        return null;
    }

    private void layoutSlots() {
        slots.clear();
        int width = getWidth() > 0 ? getWidth() : Math.round(WIDTH_DP * density);
        int height = getHeight() > 0 ? getHeight() : container.getHeight();
        float pad = 14 * density;
        float top = 56 * density;
        float h = 54 * density;
        float gap = 10 * density;
        float available = height - top - 24 * density;
        int count = tabs.size() + 1;
        float total = count * (h + gap) + gap;
        if (total > available && total > 0) {
            float k = available / total;
            h *= k;
            gap *= k;
        }
        for (int i = 0; i < count; i++) {
            if (i == tabs.size()) top += gap; // кнопка профиля чуть отдельно от вкладок
            slots.add(new RectF(pad, top, width - pad, top + h));
            top += h + gap;
        }
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        layoutSlots();
    }

    // ---------- отрисовка ----------

    @Override protected void onDraw(Canvas canvas) {
        try {
            drawRail(canvas);
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "rail draw", t);
        }
    }

    private void drawRail(Canvas canvas) {
        if (slots.size() != tabs.size() + 1) layoutSlots();
        canvas.drawRect(0, 0, getWidth(), getHeight(), background);
        canvas.drawRect(getWidth() - Math.max(1f, density), 0, getWidth(), getHeight(), border);

        title.setTypeface(Typeface.DEFAULT_BOLD);
        canvas.drawText("ДЗЕН", 18 * density, 34 * density, title);

        boolean focused = hasFocus();
        for (int i = 0; i < tabs.size() && i < slots.size(); i++) {
            drawButton(canvas, slots.get(i), tabs.get(i).label, focused && selected == i, i == current);
        }
        if (slots.size() > tabs.size()) {
            drawButton(canvas, slots.get(tabs.size()), PROFILE_LABEL, focused && selected == tabs.size(), false);
        }
    }

    private void drawButton(Canvas canvas, RectF r, String label, boolean cursor, boolean active) {
        float radius = 14 * density;
        if (cursor) {
            button.setColor(0xFFFFFFFF);
            text.setColor(0xFF111111);
        } else if (active) {
            button.setColor(0x47FFFFFF);
            text.setColor(0xFFFFFFFF);
        } else {
            button.setColor(0x24FFFFFF);
            text.setColor(0xFFE6E6E6);
        }
        canvas.drawRoundRect(r, radius, radius, button);
        if (cursor) {
            RectF ring = new RectF(r);
            float o = focusRing.getStrokeWidth() / 2 + 2 * density;
            ring.inset(-o, -o);
            canvas.drawRoundRect(ring, radius + o, radius + o, focusRing);
        }
        // Текущая вкладка отмечается только более светлой кнопкой и жирным шрифтом, без полоски.
        float textLeft = r.left + 18 * density;
        text.setTypeface(active || cursor ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        float size = Math.min(19 * density, r.height() * 0.42f);
        text.setTextSize(size);
        CharSequence fitted = TextUtils.ellipsize(label, text, r.right - 12 * density - textLeft, TextUtils.TruncateAt.END);
        Paint.FontMetrics fm = text.getFontMetrics();
        canvas.drawText(fitted, 0, fitted.length(), textLeft, r.centerY() - (fm.ascent + fm.descent) / 2, text);
    }

    @Override protected void onFocusChanged(boolean gainFocus, int direction, Rect previouslyFocusedRect) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);
        if (!gainFocus) close(false); // фокус ушёл (касание, диалог) — панель прячется
        invalidate();
    }

    // ---------- пульт ----------

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        try {
            return onRailKey(event);
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "rail key", t);
            close(true);
            return true;
        }
    }

    private boolean onRailKey(KeyEvent event) {
        if (getVisibility() != VISIBLE) return false;
        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
        if (down) restartAutoHide();
        switch (event.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_UP:
                if (down) { selected = Math.max(0, selected - 1); invalidate(); }
                return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                if (down) { selected = Math.min(tabs.size(), selected + 1); invalidate(); }
                return true;
            case KeyEvent.KEYCODE_DPAD_LEFT:
                return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_ESCAPE:
                if (!down) close(true);
                return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
                // Долгое нажатие ОК (1,5 с) — журнал TV mode для отчёта об ошибке.
                if (down) {
                    if (event.getRepeatCount() == 0) okDownAt = SystemClock.uptimeMillis();
                    else if (!logShown && SystemClock.uptimeMillis() - okDownAt >= 1500) {
                        logShown = true;
                        close(true);
                        Activity a = TvMode.resumedActivity();
                        if (a != null) TvSettings.showLog(a);
                    }
                } else {
                    if (!logShown) activate();
                    logShown = false;
                }
                return true;
            default:
                return false;
        }
    }

    /** Номер текущей вкладки (−1 — неизвестно). */
    int currentTab() {
        try {
            if (!canOpen()) return -1;
            scan();
            return current;
        } catch (Throwable t) {
            return -1;
        }
    }

    /** Переключиться на вкладку i (для «Назад»: возврат на «Главную»). */
    boolean selectTab(int i) {
        try {
            if (!canOpen()) return false;
            scan();
            if (i < 0 || i >= tabs.size()) return false;
            selected = i;
            View focus = getRootView().findFocus();
            returnFocus = new WeakReference<>(null);
            activate();
            if (focus != null && !focus.isAttachedToWindow()) container.requestFocus();
            return true;
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "select tab", t);
            return false;
        }
    }

    private long okDownAt;
    private boolean logShown;

    private void activate() {
        if (selected == tabs.size()) {
            returnFocus = new WeakReference<>(null);
            close(true);
            final View root = getRootView();
            TvMode.MAIN.postDelayed(new Runnable() {
                @Override public void run() {
                    try {
                        TvProfile.open(root);
                    } catch (Throwable t) {
                        Log.e(TvMode.TAG, "profile", t);
                    }
                }
            }, 150);
            return;
        }
        if (selected < 0 || selected >= tabs.size()) {
            close(true);
            return;
        }
        Tab t = tabs.get(selected);
        returnFocus = new WeakReference<>(null); // после смены вкладки прежний элемент неактуален
        close(true);
        boolean clicked = false;
        View host = providerHost.get();
        if (fromSemantics && t.nodeId != Integer.MIN_VALUE && host != null) {
            try {
                AccessibilityNodeProvider provider = host.getAccessibilityNodeProvider();
                clicked = provider != null && provider.performAction(t.nodeId, AccessibilityNodeInfo.ACTION_CLICK, null);
            } catch (Throwable e) {
                Log.w(TvMode.TAG, "tab click", e);
            }
        }
        if (!clicked) tap(bar, t.bounds.exactCenterX(), t.bounds.exactCenterY());
        TvLog.add("Вкладка «" + t.label + "»: " + (clicked ? "нажата" : "касание"));
    }

    /** Касание в точке (x, y) view. Compose берёт координаты из getRawX/Y, поэтому они экранные. */
    static void tap(View target, float x, float y) {
        int[] loc = new int[2];
        target.getLocationOnScreen(loc);
        float rawX = x + loc[0];
        float rawY = y + loc[1];
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, rawX, rawY, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 60, MotionEvent.ACTION_UP, rawX, rawY, 0);
        down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        down.offsetLocation(-loc[0], -loc[1]);
        up.offsetLocation(-loc[0], -loc[1]);
        try {
            target.dispatchTouchEvent(down);
            target.dispatchTouchEvent(up);
        } finally {
            down.recycle();
            up.recycle();
        }
    }

    /** Касание мышью/указателем по панели. */
    @Override public boolean onTouchEvent(MotionEvent ev) {
        try {
            if (ev.getAction() != MotionEvent.ACTION_UP) return true;
            float x = ev.getX(), y = ev.getY();
            for (int i = 0; i < slots.size(); i++) {
                if (slots.get(i).contains(x, y)) { selected = i; activate(); return true; }
            }
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "rail touch", t);
        }
        return true;
    }
}
