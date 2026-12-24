package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Asks Gboard's decoder which languages are being typed. */
final class TypingLanguage {
    private static final String FACILITATOR =
            "com.google.android.apps.inputmethod.libs.delight5.Delight5Facilitator";
    private static boolean resolved;
    private static final List<Method> FACTORIES = new ArrayList<>();
    private static final List<Method> LOCALES = new ArrayList<>();
    private static final List<Field> LISTS = new ArrayList<>();

    private TypingLanguage() {
    }

    /** True as well when the language cannot be found out: the user did install this feature. */
    static boolean isVietnamese(Context context) {
        try {
            if (!resolved) resolve(context.getClassLoader());
            resolved = true;
            Object facilitator = null;
            for (Method factory : FACTORIES) {
                facilitator = factory.getParameterCount() == 0
                        ? factory.invoke(null) : factory.invoke(null, context);
                if (facilitator != null) break;
            }
            if (facilitator == null) return true;
            boolean known = false;
            for (Method method : LOCALES) {
                Object locale = method.invoke(facilitator);
                if (locale != null) known = true;
                if (isVietnamese(locale)) return true;
            }
            for (Field field : LISTS) {
                Object list = field.get(facilitator);
                if (!(list instanceof List)) continue;
                for (Object item : (List<?>) list) {
                    if (item instanceof Locale) known = true;
                    if (isVietnamese(item)) return true;
                }
            }
            return !known;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            if (!resolved) Log.w(KeyboardHost.TAG, "Typing language unknown", e);
            resolved = true;
            return true;
        }
    }

    private static void resolve(ClassLoader loader) throws ClassNotFoundException {
        Class<?> type = Class.forName(FACILITATOR, false, loader);
        for (Method method : type.getDeclaredMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers())) {
                if (method.getReturnType() == type && (parameters.length == 0
                        || parameters.length == 1 && parameters[0] == Context.class)) {
                    method.setAccessible(true);
                    FACTORIES.add(method);
                }
            } else if (parameters.length == 0 && method.getReturnType() == Locale.class) {
                method.setAccessible(true);
                LOCALES.add(method);
            }
        }
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())
                    && List.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                LISTS.add(field);
            }
        }
    }

    private static boolean isVietnamese(Object locale) {
        return locale instanceof Locale && "vi".equals(((Locale) locale).getLanguage());
    }
}
