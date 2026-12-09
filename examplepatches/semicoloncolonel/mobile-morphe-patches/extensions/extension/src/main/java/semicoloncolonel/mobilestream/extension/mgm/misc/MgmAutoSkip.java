package semicoloncolonel.mobilestream.extension.mgm.misc;

import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import semicoloncolonel.mobilestream.extension.shared.misc.AutoSkip;

/**
 * Auto-skip for MGM+. The Amazon player's state carries the title's skip
 * intro and skip recap windows, and the screen shows each Skip button while
 * the feature is playing inside its window. A tap sends the SkipIntro or
 * SkipRecap action to AmazonPlayerViewModel.handleViewAction, which seeks to
 * the end of the window.
 *
 * {@link #setViewModel} keeps the latest view model. Every new player state
 * passes through {@link #onState}, which applies the screen's own test and
 * sends the same action when a window the user chose is on screen.
 */
@SuppressWarnings("unused")
public final class MgmAutoSkip {
    private static final String TAG = "MSP-MgmAutoSkip";
    private static final String ACTION = "com.epix.presentation.amazonPlayer.AmazonPlayerContract$AmazonPlayerAction$";

    private static volatile WeakReference<Object> viewModel = new WeakReference<>(null);

    private MgmAutoSkip() {
    }

    public static void setViewModel(Object model) {
        viewModel = new WeakReference<>(model);
    }

    /** Called with every new AmazonPlayerState. */
    public static void onState(Object state) {
        try {
            Object model = viewModel.get();
            if (model == null || !featurePlaying(state)) return;
            long position = (Long) read(state, "contentPosition");
            check(model, read(state, "skipIntro"), position, false);
            check(model, read(state, "skipRecap"), position, true);
        } catch (Throwable t) {
            Log.w(TAG, "onState failed", t);
        }
    }

    // The screen's test: start <= position <= start + eventTimer, or the end
    // of the window when there is no event timer.
    private static void check(Object model, Object window, long position, boolean recap) throws Exception {
        if (window == null || !AutoSkip.wants(recap)) return;
        long start = (Long) read(window, "startTimeMs");
        long timer = (Long) read(window, "eventTimerMs");
        Long end = (Long) read(window, "endTimeMs");
        long last;
        if (timer > 0) last = start + timer;
        else if (end != null) last = end;
        else return;
        if (position < start || position > last) return;
        if (!AutoSkip.claim(model, window)) return;
        String name = ACTION + (recap ? "SkipRecap" : "SkipIntro");
        AutoSkip.post(() -> send(model, name));
    }

    private static void send(Object model, String actionName) {
        try {
            ClassLoader loader = model.getClass().getClassLoader();
            Object action = Class.forName(actionName, true, loader).getField("INSTANCE").get(null);
            for (Class<?> c = model.getClass(); c != null; c = c.getSuperclass()) {
                for (Method method : c.getDeclaredMethods()) {
                    if (method.getName().equals("handleViewAction") && method.getParameterTypes().length == 1) {
                        method.setAccessible(true);
                        method.invoke(model, action);
                        Log.i(TAG, "sent " + actionName);
                        return;
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "send failed", t);
        }
    }

    private static boolean featurePlaying(Object state) {
        try {
            Method method = state.getClass().getMethod("isFeaturePlaying");
            if (!(Boolean) method.invoke(state)) return false;
            Method hides = state.getClass().getMethod("getHidesFullScreenUi");
            return !(Boolean) hides.invoke(state);
        } catch (Throwable t) {
            return false;
        }
    }

    private static Object read(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }
}
