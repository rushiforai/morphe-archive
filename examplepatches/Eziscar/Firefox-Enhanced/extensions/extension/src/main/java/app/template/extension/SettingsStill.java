package app.template.extension;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/** Stops settings rows from animating as their sizes are filled in. */
public final class SettingsStill {
    private SettingsStill() {}

    /** One listener per window: a theme change can keep the window of the old activity. */
    private static final WeakHashMap<View,
            WeakReference<ViewTreeObserver.OnGlobalLayoutListener>> WATCHING = new WeakHashMap<>();

    public static void install(Activity activity) {
        // Post: touching the window before Firefox has set it up can crash the activity.
        new Handler(Looper.getMainLooper()).post(() -> {
            View root = activity.getWindow().getDecorView();
            ViewTreeObserver observer = root.getViewTreeObserver();
            WeakReference<ViewTreeObserver.OnGlobalLayoutListener> old = WATCHING.get(root);
            if (old != null && old.get() != null) {
                observer.removeOnGlobalLayoutListener(old.get());
            }
            ViewTreeObserver.OnGlobalLayoutListener listener = () -> still(root, false);
            observer.addOnGlobalLayoutListener(listener);
            WATCHING.put(root, new WeakReference<>(listener));
        });
    }

    private static void still(View view, boolean inSettings) {
        if (!(view instanceof ViewGroup)) return;
        for (Class<?> type = view.getClass(); inSettings && type != null; type = type.getSuperclass()) {
            if (!type.getName().equals("androidx.recyclerview.widget.RecyclerView")) continue;
            for (Method method : type.getMethods()) {
                if (!method.getName().equals("setItemAnimator")) continue;
                try {
                    method.invoke(view, new Object[] {null});
                } catch (Exception ignored) {
                    // The list then keeps its animation.
                }
            }
            return;
        }
        ViewGroup group = (ViewGroup) view;
        boolean settings = inSettings || group.getId() == android.R.id.list_container;
        for (int i = 0; i < group.getChildCount(); i++) still(group.getChildAt(i), settings);
    }
}
