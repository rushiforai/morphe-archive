package app.zen.extension.tv;

import android.util.Log;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Профиль и настройки «Дзена» на телевизоре. Аватарка в шапке ленты — элемент Compose, который пульт не
 * нажимает. Патч запоминает обработчики шапки (BunHeaderActionHandler вкладок) в {@link #onHandler(Object)},
 * а {@link #callProfile(Object)} вызывает у обработчика то же действие, что и касание аватарки
 * (onProfileClick). Если обработчиков нет — касание аватарки ({@link VirtualFocus#openProfile(View)}).
 */
@SuppressWarnings("unused")
public final class TvProfile {
    private static final List<WeakReference<Object>> HANDLERS = new ArrayList<>();

    private TvProfile() {}

    /** Из конструктора обработчика шапки. */
    public static void onHandler(Object handler) {
        try {
            synchronized (HANDLERS) {
                for (int i = HANDLERS.size() - 1; i >= 0; i--) {
                    Object o = HANDLERS.get(i).get();
                    if (o == null || o == handler) HANDLERS.remove(i);
                }
                HANDLERS.add(new WeakReference<>(handler));
                while (HANDLERS.size() > 16) HANDLERS.remove(0);
            }
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "profile handler", t);
        }
    }

    /** Тело заменяет патч: handler.onProfileClick(); return true. */
    public static boolean callProfile(Object handler) {
        return false;
    }

    /** Кнопка «Профиль и настройки» боковой панели. */
    static void open(View root) {
        List<Object> live = new ArrayList<>();
        synchronized (HANDLERS) {
            for (int i = HANDLERS.size() - 1; i >= 0; i--) { // сначала созданные последними
                Object o = HANDLERS.get(i).get();
                if (o != null) live.add(o);
            }
        }
        // Сначала обработчики вкладок (ThematicTab, VideoTab…), остальные (статья, просмотр) — потом.
        List<Object> ordered = new ArrayList<>();
        for (Object o : live) if (isTabHandler(o)) ordered.add(o);
        for (Object o : live) if (!isTabHandler(o)) ordered.add(o);
        for (Object handler : ordered) {
            try {
                if (callProfile(handler)) {
                    TvLog.add("Профиль: открыт через " + handler.getClass().getName());
                    return;
                }
            } catch (Throwable t) {
                Log.w(TvMode.TAG, "profile call", t);
                TvLog.add("Профиль: ошибка " + t.getClass().getSimpleName() + " в " + handler.getClass().getName());
            }
        }
        TvLog.add("Профиль: обработчиков шапки нет (" + live.size() + "), касание аватарки");
        VirtualFocus.openProfile(root);
    }

    private static boolean isTabHandler(Object o) {
        // Имена классов обфусцированы; обработчики вкладок держат ссылку на контроллер ленты «Дзена».
        for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                String n = f.getType().getName();
                if (n.equals("com.yandex.zenkit.feed.E")) return true;
            }
        }
        return false;
    }
}
