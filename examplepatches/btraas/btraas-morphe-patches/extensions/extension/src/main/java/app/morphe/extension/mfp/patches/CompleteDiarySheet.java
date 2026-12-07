package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

import app.morphe.extension.shared.Logger;

/**
 * The app's own "Diary complete!" sheet, as Today's Complete diary button shows it. The sheet
 * loads today's calories and the 5-week weight prediction itself, with the app's view model.
 * It is a Compose function, shown here in a ComposeView over the screen.
 */
@SuppressWarnings("unused")
final class CompleteDiarySheet {
    private static final String COMPOSE_VIEW = "androidx.compose.ui.platform.ComposeView";
    private static final String FUNCTION_0 = "kotlin.jvm.functions.Function0";
    private static final String FUNCTION_2 = "kotlin.jvm.functions.Function2";
    private static final String PROGRESS_ACTIVITY = "com.myfitnesspal.feature.progress.ui.activity.ProgressActivity";

    /**
     * The sheet's Compose function as "class,method":
     * sheet(onDismiss: Function0, onViewProgress: Function0, modifier, composer, changed).
     * Modified during patching.
     */
    static String sheetFunction() {
        return "";
    }

    /**
     * @param onClosed Run when the sheet is closed. May be null.
     * @return If the sheet was shown.
     */
    static boolean show(Activity activity, Runnable onClosed) {
        try {
            String[] names = sheetFunction().split(",");
            if (names.length != 2) return false;
            ClassLoader loader = activity.getClassLoader();
            Method sheet = null;
            for (Method method : Class.forName(names[0], true, loader).getDeclaredMethods()) {
                if (method.getName().equals(names[1]) && method.getParameterTypes().length == 5) sheet = method;
            }
            if (sheet == null) return false;
            sheet.setAccessible(true);
            Method content = sheet;

            ViewGroup parent = activity.findViewById(android.R.id.content);
            Class<?> composeViewClass = Class.forName(COMPOSE_VIEW, true, loader);
            View view = (View) composeViewClass.getConstructor(android.content.Context.class).newInstance(activity);
            Object unit = kotlinUnit(loader);

            Runnable close = () -> view.post(() -> {
                parent.removeView(view);
                if (onClosed != null) onClosed.run();
            });
            Object onDismiss = function(loader, FUNCTION_0, args -> {
                close.run();
                return unit;
            });
            Object onViewProgress = function(loader, FUNCTION_0, args -> {
                close.run();
                openProgress(activity);
                return unit;
            });
            Object composable = function(loader, FUNCTION_2, args -> {
                content.invoke(null, onDismiss, onViewProgress, null, args[0], 0);
                return unit;
            });
            composeViewClass.getMethod("setContent", Class.forName(FUNCTION_2, true, loader))
                    .invoke(view, composable);
            parent.addView(view, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "CompleteDiarySheet show failure", ex);
            return false;
        }
    }

    private static void openProgress(Activity activity) {
        try {
            Intent intent = new Intent();
            intent.setClassName(activity, PROGRESS_ACTIVITY);
            Bundle extras = new Bundle();
            extras.putString("measurementType", "Weight");
            intent.putExtras(extras);
            activity.startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "CompleteDiarySheet openProgress failure", ex);
        }
    }

    interface Body {
        Object call(Object[] args) throws Exception;
    }

    /** A kotlin function (FunctionN) that runs the body when invoked. */
    private static Object function(ClassLoader loader, String type, Body body) throws ClassNotFoundException {
        Class<?> function = Class.forName(type, true, loader);
        return Proxy.newProxyInstance(function.getClassLoader(), new Class<?>[]{function}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "invoke":
                    return body.call(args);
                case "equals":
                    return proxy == args[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                default:
                    return "CompleteDiarySheet";
            }
        });
    }

    /** kotlin.Unit's single instance. Its field name is obfuscated. */
    static Object kotlinUnit(ClassLoader loader) throws Exception {
        Class<?> unitClass = Class.forName("kotlin.Unit", true, loader);
        for (Field field : unitClass.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == unitClass) {
                field.setAccessible(true);
                return field.get(null);
            }
        }
        throw new IllegalStateException("kotlin.Unit instance not found");
    }
}
