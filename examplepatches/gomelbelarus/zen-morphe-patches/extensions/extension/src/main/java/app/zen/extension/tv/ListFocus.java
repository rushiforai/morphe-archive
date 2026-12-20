package app.zen.extension.tv;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Карточки в лентах «Дзена» (Главное, Подписки, Видео…) рисуются целиком и реагируют только на касания,
 * поэтому пульт не может их выбрать. На телевизоре элементы списков (RecyclerView) становятся
 * фокусируемыми: стрелки переходят от карточки к карточке (список прокручивается сам), вокруг выбранной
 * рисуется рамка, а ОК превращается в касание по карточке (см. {@link RemoteKeys}).
 *
 * Не трогаются: «Ролики» (полноэкранный пейджер), страницы пейджеров и элементы, внутри которых уже есть
 * крупные фокусируемые части (Compose, кнопки на всю карточку).
 */
final class ListFocus {
    private static final String RECYCLER_VIEW = "androidx.recyclerview.widget.RecyclerView";
    private static final String SHORTS_VIEWER =
            "com.yandex.zenkit.shortvideo.base.presentation.viewer.ViewerRecyclerView";

    /** Списки, к которым уже подключён слушатель новых элементов. */
    private static final Map<View, Boolean> LISTS = new WeakHashMap<>();
    private static final Map<Class<?>, Boolean> IS_RECYCLER = new WeakHashMap<>();
    private static final Map<View, Boolean> PENDING = new WeakHashMap<>();
    private static boolean loggedOnce;

    private ListFocus() {}

    /** Из слушателя разметки окна; сама работа — не чаще раза в кадр. */
    static void sync(final View decor) {
        if (PENDING.containsKey(decor)) return;
        PENDING.put(decor, Boolean.TRUE);
        TvMode.MAIN.postDelayed(new Runnable() {
            @Override public void run() {
                PENDING.remove(decor);
                try {
                    walk(decor);
                } catch (Throwable t) {
                    Log.e(TvMode.TAG, "list focus", t);
                }
            }
        }, 120);
    }

    private static void walk(View v) {
        if (v.getVisibility() != View.VISIBLE) return;
        if (isRecycler(v.getClass())) {
            if (!SHORTS_VIEWER.equals(v.getClass().getName())) attach((ViewGroup) v);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) walk(g.getChildAt(i));
        }
    }

    private static void attach(final ViewGroup list) {
        for (int i = 0; i < list.getChildCount(); i++) prepare(list, list.getChildAt(i));
        if (LISTS.containsKey(list)) return;
        LISTS.put(list, Boolean.TRUE);
        try {
            // RecyclerView.addOnChildAttachStateChangeListener: имя интерфейса обфусцировано, берём его из сигнатуры.
            Method add = null;
            for (Class<?> c = list.getClass(); c != null && add == null; c = c.getSuperclass()) {
                if (!RECYCLER_VIEW.equals(c.getName())) continue;
                for (Method m : c.getDeclaredMethods()) {
                    if (m.getName().equals("addOnChildAttachStateChangeListener") && m.getParameterTypes().length == 1) {
                        add = m;
                    }
                }
            }
            if (add == null) return;
            Class<?> listener = add.getParameterTypes()[0];
            Object proxy = Proxy.newProxyInstance(listener.getClassLoader(), new Class<?>[]{listener},
                    new InvocationHandler() {
                        @Override public Object invoke(Object p, Method m, Object[] args) {
                            if (m.getDeclaringClass() == Object.class) {
                                if ("equals".equals(m.getName())) return p == args[0];
                                if ("hashCode".equals(m.getName())) return System.identityHashCode(p);
                                return "ListFocus";
                            }
                            if (args != null && args.length == 1 && args[0] instanceof View) {
                                try {
                                    prepare(list, (View) args[0]);
                                } catch (Throwable t) {
                                    Log.w(TvMode.TAG, "list item", t);
                                }
                            }
                            return null;
                        }
                    });
            add.setAccessible(true);
            add.invoke(list, proxy);
            if (!loggedOnce) {
                loggedOnce = true;
                TvLog.add("Списки: карточки выбираются пультом (" + list.getClass().getSimpleName() + ")");
            }
        } catch (Throwable t) {
            Log.w(TvMode.TAG, "list listener", t);
        }
    }

    /** Делает элемент списка фокусируемым, если пульт иначе не может его выбрать. */
    static void prepare(ViewGroup list, View item) {
        if (item.isFocusable()) return;
        int w = item.getWidth(), h = item.getHeight();
        boolean laidOut = w > 0 && h > 0;
        // Страница пейджера (на весь список) — не карточка.
        if (laidOut && list.getWidth() > 0 && w >= list.getWidth() * 0.95f && h >= list.getHeight() * 0.95f) return;
        ArrayList<View> inner = new ArrayList<>();
        item.addFocusables(inner, View.FOCUS_DOWN, View.FOCUSABLES_ALL);
        inner.remove(item);
        if (!inner.isEmpty()) {
            if (!laidOut) return; // решим после разметки
            long area = (long) w * h;
            for (View f : inner) {
                if ((long) f.getWidth() * f.getHeight() >= area * 0.4f) return; // крупный фокусируемый элемент внутри
            }
        }
        item.setFocusable(true);
    }

    static boolean isRecycler(Class<?> cls) {
        Boolean cached = IS_RECYCLER.get(cls);
        if (cached != null) return cached;
        boolean r = false;
        for (Class<?> c = cls; c != null && c != View.class; c = c.getSuperclass()) {
            if (RECYCLER_VIEW.equals(c.getName())) { r = true; break; }
        }
        IS_RECYCLER.put(cls, r);
        return r;
    }
}
