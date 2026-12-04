package app.d0nj.extension.onlyoffice;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.List;

public final class CustomAi {

    private static final String PREFS = "ai_custom";
    private static final String KEY_URL = "url";
    private static final String KEY_PROTOCOL = "protocol";
    private static final String KEY_MODEL = "model";

    private static volatile boolean active;
    private static Context cachedContext;

    private CustomAi() {
    }

    public static void setActive(boolean value) {
        active = value;
    }

    public static boolean isCustom(Object provider) {
        return provider instanceof Enum && "CUSTOM".equals(((Enum<?>) provider).name());
    }

    public static boolean forceResponses() {
        if (!active) return false;
        Context context = application();
        return context != null && "responses".equals(protocol(context));
    }

    public static void onProviderSelected(Object provider) {
        if (!isCustom(provider)) return;
        Context context = application();
        if (context == null) return;
        Intent intent = new Intent();
        intent.setClassName(context.getPackageName(), CustomAiActivity.class.getName());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    public static Object create(String openAiClass, String anthropicClass, String googleClass) {
        Context context = application();
        String protocol = context == null ? "chat" : protocol(context);
        String baseUrl = normalize(context == null ? "" : setting(context, KEY_URL), protocol);
        String className = protocol.equals("messages")
            ? anthropicClass
            : protocol.equals("gemini") ? googleClass : openAiClass;
        try {
            ClassLoader loader = CustomAi.class.getClassLoader();
            Class<?> delegateClass = Class.forName(className, false, loader);
            Constructor<?> constructor = delegateClass.getConstructor(
                Class.forName("tx.z", false, loader),
                Class.forName("kotlinx.serialization.json.Json", false, loader),
                String.class,
                int.class,
                Class.forName("kotlin.jvm.internal.k", false, loader)
            );
            Object delegate = constructor.newInstance(null, null, baseUrl, 3, null);
            Class<?> providerInterface = Class.forName("gn.a", false, loader);
            return Proxy.newProxyInstance(loader, new Class<?>[] { providerInterface }, new Delegate(delegate, loader));
        } catch (Throwable throwable) {
            return brokenProvider(throwable);
        }
    }

    private static Object brokenProvider(Throwable cause) {
        try {
            ClassLoader loader = CustomAi.class.getClassLoader();
            Class<?> providerInterface = Class.forName("gn.a", false, loader);
            InvocationHandler handler = (proxy, method, args) -> {
                if (method.getDeclaringClass() == Object.class) {
                    if (method.getName().equals("equals")) return proxy == args[0];
                    if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                    return "CustomAiProvider";
                }
                throw new IllegalStateException("Custom AI provider is not configured", cause);
            };
            return Proxy.newProxyInstance(loader, new Class<?>[] { providerInterface }, handler);
        } catch (Throwable ignored) {
            throw new IllegalStateException("Custom AI provider is not configured", cause);
        }
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String protocol(Context context) {
        return prefs(context).getString(KEY_PROTOCOL, "chat");
    }

    private static String setting(Context context, String key) {
        String value = prefs(context).getString(key, "");
        return value == null ? "" : value;
    }

    static Context application() {
        Context context = cachedContext;
        if (context != null) return context;
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Method currentApplication = activityThread.getMethod("currentApplication");
            Object application = currentApplication.invoke(null);
            if (application instanceof Context) {
                cachedContext = (Context) application;
                return cachedContext;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static String normalize(String raw, String protocol) {
        String url = raw == null ? "" : raw.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        String path = protocol.equals("messages")
            ? "/v1/messages"
            : protocol.equals("gemini") ? "/v1beta/models"
            : protocol.equals("responses") ? "/v1/responses" : "/v1/chat/completions";
        if (url.endsWith(path)) {
            return url.substring(0, url.length() - path.length());
        }
        if (protocol.equals("gemini")) {
            if (url.endsWith("/v1beta")) return url.substring(0, url.length() - 7);
        } else if (url.endsWith("/v1")) {
            return url.substring(0, url.length() - 3);
        }
        return url;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Object customProvider(Class<?> providerClass) {
        return Enum.valueOf((Class) providerClass, "CUSTOM");
    }

    static List<?> fallbackModels(ClassLoader loader) throws Exception {
        Context context = application();
        String model = context == null ? "" : setting(context, KEY_MODEL);
        if (model.isEmpty()) return null;
        Class<?> modelClass = Class.forName("com.onlyoffice.ai.core.model.AiModel", false, loader);
        Class<?> providerClass = Class.forName("com.onlyoffice.ai.core.model.AiProvider", false, loader);
        Object provider = customProvider(providerClass);
        Constructor<?> constructor = modelClass.getConstructor(
            String.class,
            String.class,
            providerClass,
            boolean.class,
            boolean.class,
            boolean.class,
            Integer.class
        );
        Object instance = constructor.newInstance(model, model, provider, true, true, true, null);
        return Collections.singletonList(instance);
    }

    private static final class Delegate implements InvocationHandler {
        private final Object delegate;
        private final ClassLoader loader;

        Delegate(Object delegate, ClassLoader loader) {
            this.delegate = delegate;
            this.loader = loader;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if (name.equals("j") && method.getParameterTypes().length == 2 && args != null && args.length == 2 && args[1] != null) {
                return listModels(method, args);
            }
            if (method.getDeclaringClass() == Object.class) {
                if (name.equals("equals")) return proxy == args[0];
                if (name.equals("hashCode")) return System.identityHashCode(proxy);
                return "CustomAiProvider";
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException exception) {
                throw exception.getCause();
            }
        }

        private Object listModels(Method method, Object[] args) throws Throwable {
            Object[] forwarded = args.clone();
            forwarded[1] = Proxy.newProxyInstance(
                loader,
                new Class<?>[] { method.getParameterTypes()[1] },
                new ModelListFallback(args[1], loader)
            );
            try {
                return method.invoke(delegate, forwarded);
            } catch (InvocationTargetException exception) {
                throw exception.getCause();
            }
        }
    }

    private static final class ModelListFallback implements InvocationHandler {

        private final Object original;
        private final ClassLoader loader;

        ModelListFallback(Object original, ClassLoader loader) {
            this.original = original;
            this.loader = loader;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if (method.getDeclaringClass() == Object.class) {
                if (name.equals("equals")) return original == args[0];
                if (name.equals("hashCode")) return System.identityHashCode(original);
                return String.valueOf(original);
            }
            if (name.equals("resumeWith")) {
                Object result = args[0];
                if (needsFallback(result)) {
                    List<?> fallback = CustomAi.fallbackModels(loader);
                    if (fallback != null) {
                        resume(fallback);
                        return null;
                    }
                }
            }
            return method.invoke(original, args);
        }

        private boolean needsFallback(Object result) {
            if (failureOf(result) != null) return true;
            return result instanceof List && ((List<?>) result).isEmpty();
        }

        private static Object failureOf(Object result) {
            if (result == null || !result.getClass().getName().equals("kotlin.Result$Failure")) {
                return null;
            }
            try {
                return result.getClass().getDeclaredField("value").get(result);
            } catch (Throwable ignored) {
                return new RuntimeException(String.valueOf(result));
            }
        }

        private void resume(Object value) throws Exception {
            Method resumeWith = original.getClass().getMethod("resumeWith", Object.class);
            resumeWith.setAccessible(true);
            resumeWith.invoke(original, value);
        }
    }
}
