package app.morphe.extension.mfp.patches;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import app.morphe.extension.shared.Logger;

/**
 * The Goals screen refreshes today's goals on the main thread. When they are not saved on
 * the phone yet, the refresh downloads them, and Android stops the app for using the network
 * on the main thread. This runs the refresh on the background dispatcher that the app's goals
 * code uses for its own database work.
 */
@SuppressWarnings("unused")
public final class FixGoalsScreenCrashPatch {
    private static final String GOALS_INTERACTOR = "com.myfitnesspal.feature.goals.GoalsInteractor";
    private static final String COROUTINE_CONTEXT = "kotlin.coroutines.CoroutineContext";

    /**
     * Injection point.
     *
     * @return The goals' background dispatcher (a kotlin CoroutineContext),
     *         or null to keep the app's default.
     */
    public static Object backgroundContext(Object goalsViewModel) {
        try {
            Object interactor = fieldOfType(goalsViewModel, GOALS_INTERACTOR);
            if (interactor == null) return null;
            Class<?> coroutineContext = Class.forName(COROUTINE_CONTEXT, false,
                    interactor.getClass().getClassLoader());
            for (Field field : interactor.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object value = field.get(interactor);
                if (coroutineContext.isInstance(value)) return value;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "backgroundContext failure", ex);
        }
        return null;
    }

    /**
     * Injection point.
     *
     * @return The launch defaults mask, without the "default context" bit if a context was found.
     */
    public static int launchMask(Object context, int mask) {
        return context == null ? mask : mask & ~1;
    }

    private static Object fieldOfType(Object object, String className) throws IllegalAccessException {
        for (Field field : object.getClass().getDeclaredFields()) {
            if (field.getType().getName().equals(className)) {
                field.setAccessible(true);
                return field.get(object);
            }
        }
        return null;
    }
}
