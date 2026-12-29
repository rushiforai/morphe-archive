package app.template.extension.waze;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * Waze's own classes that theme packs are made of, and the calls to its Kotlin suspend functions.
 *
 * Reflection is used because these names are minified and differ between Waze versions.
 * The names below are for Waze 5.29.5.0.
 */
final class WazeTypes {
    /** Kotlin's Continuation. Its methods are not minified. */
    private static final String CONTINUATION = "g.d.e";
    /** Kotlin's COROUTINE_SUSPENDED is the field a. */
    private static final String SUSPENDED = "g.d.a.a";
    /** Kotlin's Result. d(Object) boxes, b() unboxes. */
    private static final String RESULT = "g.m";
    /** Kotlin's Result.Failure. */
    private static final String FAILURE = "g.l";
    /** Kotlin's Unit is the field a. */
    private static final String UNIT = "g.ab";
    /** e(Class) returns an instance from Waze's dependency injection. */
    private static final String INJECTION = "d.c.a.d";

    private static final String DATA = "com.waze.copilot.data.";
    private static final String CAR = DATA + "c";
    private static final String CAR_INFO = DATA + "ac";
    private static final String CAR_LIGHT = DATA + "ad";
    private static final String MOOD = DATA + "ae";
    private static final String VOICE = DATA + "af";
    private static final String VOICE_TYPE = DATA + "ag";
    private static final String DOWNLOADABLE = DATA + "a";
    private static final String PREVIEW = DATA + "b";
    /** Results for a car, a mood and a voice: a(), b() and c(). */
    private static final String DESCRIPTIONS = DATA + "a.g";
    /** a(car, mood, voice, continuation) describes items. */
    private static final String REPOSITORY = DATA + "b.h";
    private static final String SELECTION = DATA + "b.o";
    private static final String SELECTION_TYPE = DATA + "b.p";
    private static final String SELECTION_OPERATION = DATA + "b.g";
    /** a(List, campaign ID, continuation) downloads and uses items. */
    private static final String SELECT_ITEMS = "com.waze.copilot.a.au";
    /** a(boolean) returns the IDs of the items in use: a(), b() and c(). */
    private static final String ITEMS_IN_USE = "com.waze.copilot.a.al";

    private WazeTypes() {
    }

    interface Callback {
        void accept(Object result);
    }

    interface Mapper {
        Object apply(Object result) throws Exception;
    }

    // region Coroutines

    /** The callback gets the result, or a failure. */
    static Object continuation(Object context, Callback callback) throws Exception {
        Class<?> type = Class.forName(CONTINUATION);
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "getContext":
                    return context;
                case "resumeWith":
                    callback.accept(unbox(args[0]));
                    return null;
                case "equals":
                    return proxy == args[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return "ThemePacksContinuation";
                default:
                    return null;
            }
        });
    }

    static Object contextOf(Object continuation) throws Exception {
        return Class.forName(CONTINUATION).getMethod("getContext").invoke(continuation);
    }

    static void resume(Object continuation, Object result) {
        try {
            Class.forName(CONTINUATION).getMethod("resumeWith", Object.class).invoke(continuation, result);
        } catch (InvocationTargetException e) {
            // Not caught by Waze either, if it continues the call itself.
            if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
            throw new IllegalStateException(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The main thread, where Waze runs these calls too. */
    private static Object mainContext() throws Exception {
        Object scope = Class.forName("androidx.lifecycle.viewmodel.internal.CloseableCoroutineScopeKt")
                .getMethod("createViewModelScope").invoke(null);
        return scope.getClass().getMethod("getCoroutineContext").invoke(scope);
    }

    private static boolean isSuspended(Object result) throws Exception {
        return result == staticField(SUSPENDED);
    }

    static Object unit() throws Exception {
        return staticField(UNIT);
    }

    static Object box(Object result) {
        try {
            return Class.forName(RESULT).getMethod("d", Object.class).invoke(null, result);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Returns anything that is not boxed as it is. */
    static Object unbox(Object result) throws Exception {
        if (result == null || !result.getClass().getName().equals(RESULT)) return result;
        return call(result, "b");
    }

    static boolean isFailure(Object result) {
        return result != null && result.getClass().getName().equals(FAILURE);
    }

    /** Null if the call succeeded. */
    static Throwable failure(Object result) {
        if (!isFailure(result)) return null;
        try {
            return (Throwable) Class.forName(RESULT).getMethod("c", Object.class).invoke(null, result);
        } catch (ReflectiveOperationException e) {
            return e;
        }
    }

    // endregion

    // region Calls

    /** Calls the method that the patch changes. The mapper is used if it returns a result at once. */
    static Object describe(Object source, String[] keys, Object continuation, Mapper mapper)
            throws Exception {
        Object result = source.getClass()
                .getMethod("a", String.class, String.class, String.class, Class.forName(CONTINUATION))
                .invoke(source, keys[0], keys[1], keys[2], continuation);
        return isSuspended(result) ? result : mapper.apply(unbox(result));
    }

    /** Must be called on the main thread. */
    static void describeForSaving(String[] keys, Callback callback) throws Exception {
        Object result = Class.forName(REPOSITORY)
                .getMethod("a", String.class, String.class, String.class, Class.forName(CONTINUATION))
                .invoke(injected(REPOSITORY), keys[0], keys[1], keys[2],
                        continuation(mainContext(), callback));
        if (!isSuspended(result)) callback.accept(unbox(result));
    }

    /** Must be called on the main thread. */
    static void select(String[] keys, Callback callback) throws Exception {
        Object[] types = enumValues(SELECTION_TYPE);
        Object select = enumValues(SELECTION_OPERATION)[0];
        Constructor<?> constructor = Class.forName(SELECTION).getConstructor(
                Class.forName(SELECTION_TYPE), Class.forName(SELECTION_OPERATION), String.class);
        List<Object> selections = new ArrayList<>();
        for (int i = 0; i < keys.length; i++) {
            if (keys[i] != null) selections.add(constructor.newInstance(types[i], select, keys[i]));
        }
        Object result = Class.forName(SELECT_ITEMS)
                .getMethod("a", List.class, String.class, Class.forName(CONTINUATION))
                .invoke(injected(SELECT_ITEMS), selections, null, continuation(mainContext(), callback));
        if (!isSuspended(result)) callback.accept(unbox(result));
    }

    /** The items in use, without the ones that every Waze has. */
    static String[] keysInUse() throws Exception {
        Object inUse = Class.forName(ITEMS_IN_USE).getMethod("a", boolean.class)
                .invoke(injected(ITEMS_IN_USE), true);
        String[] keys = {(String) call(inUse, "a"), (String) call(inUse, "b"), (String) call(inUse, "c")};
        if (keys[0] != null && keys[0].endsWith("Arrow")) keys[0] = null;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i] != null && (keys[i].isEmpty() || keys[i].equals("EMPTY"))) keys[i] = null;
        }
        return keys;
    }

    static Object injected(String type) throws Exception {
        return Class.forName(INJECTION).getMethod("e", Class.class).invoke(null, Class.forName(type));
    }

    // endregion

    // region Items

    /** The boxed results for the items, in the order of ThemePacks.TYPES. */
    static Object[] items(Object descriptions) throws Exception {
        return new Object[]{call(descriptions, "a"), call(descriptions, "b"), call(descriptions, "c")};
    }

    static Object descriptions(Object[] boxedItems) throws Exception {
        Class<?> result = Class.forName(RESULT);
        return Class.forName(DESCRIPTIONS).getConstructor(result, result, result).newInstance(boxedItems);
    }

    static JSONObject toJson(String type, Object item) throws Exception {
        JSONObject json = new JSONObject();
        switch (type) {
            case "car": {
                json.put("id", String.valueOf(call(item, "a"))).put("name", call(item, "e"));
                putPreview(json, call(item, "c"));
                Object info = call(item, "d");
                if (info != null) {
                    JSONObject model = new JSONObject()
                            .put("normal", call(info, "c"))
                            .put("taxi", call(info, "e"))
                            .put("share", call(info, "d"))
                            .put("scale", ((Float) call(info, "a")).doubleValue());
                    Object light = call(info, "b");
                    if (light != null) {
                        model.put("ambient", ((Float) call(light, "a")).doubleValue());
                        Float diffuse = (Float) call(light, "b");
                        if (diffuse != null) model.put("diffuse", diffuse.doubleValue());
                    }
                    json.put("model", model);
                }
                break;
            }
            case "mood": {
                json.put("id", String.valueOf(call(item, "a")))
                        .put("name", call(item, "c"))
                        .put("ads", call(item, "d"))
                        .put("hidden", call(item, "e"));
                // Has no method that returns the preview.
                java.lang.reflect.Field preview = item.getClass().getDeclaredField("d");
                preview.setAccessible(true);
                putPreview(json, preview.get(item));
                break;
            }
            default: {
                json.put("id", call(item, "f"))
                        .put("version", call(item, "a"))
                        .put("name", call(item, "i"))
                        .put("description", call(item, "e"))
                        .put("lang", call(item, "g"))
                        .put("locale", call(item, "h"))
                        .put("type", ((Enum<?>) call(item, "d")).ordinal())
                        .put("fallback", call(item, "j"));
                putPreview(json, call(item, "c"));
            }
        }
        Object files = call(item, "b");
        return json.put("changed", call(files, "a")).put("zip", call(files, "b"));
    }

    static Object fromJson(String type, JSONObject json) throws Exception {
        Class<?> filesType = Class.forName(DOWNLOADABLE);
        Object files = filesType.getConstructor(long.class, String.class)
                .newInstance(json.getLong("changed"), json.getString("zip"));
        Class<?> previewType = Class.forName(PREVIEW);
        Object preview = previewType.getConstructor(String.class)
                .newInstance(json.has("preview") ? json.getString("preview") : null);
        switch (type) {
            case "car": {
                Class<?> infoType = Class.forName(CAR_INFO);
                Object info = null;
                JSONObject model = json.optJSONObject("model");
                if (model != null) {
                    Class<?> lightType = Class.forName(CAR_LIGHT);
                    Object light = null;
                    if (model.has("ambient")) {
                        light = lightType.getConstructor(float.class, Float.class).newInstance(
                                number(model, "ambient"),
                                model.has("diffuse") ? (Float) number(model, "diffuse") : null);
                    }
                    info = infoType.getConstructor(boolean.class, boolean.class, boolean.class,
                                    float.class, lightType)
                            .newInstance(model.getBoolean("normal"), model.getBoolean("taxi"),
                                    model.getBoolean("share"), number(model, "scale"), light);
                }
                return Class.forName(CAR)
                        .getConstructor(long.class, String.class, infoType, filesType, previewType)
                        .newInstance(Long.parseLong(json.getString("id")), json.getString("name"),
                                info, files, preview);
            }
            case "mood":
                return Class.forName(MOOD)
                        .getConstructor(int.class, String.class, filesType, previewType,
                                boolean.class, boolean.class)
                        .newInstance(Integer.parseInt(json.getString("id")), json.getString("name"),
                                files, preview, json.getBoolean("hidden"), json.getBoolean("ads"));
            default: {
                Class<?> voiceType = Class.forName(VOICE_TYPE);
                return Class.forName(VOICE)
                        .getConstructor(String.class, int.class, String.class, String.class,
                                String.class, String.class, filesType, previewType, voiceType,
                                boolean.class)
                        .newInstance(json.getString("id"), json.getInt("version"),
                                json.getString("name"), json.getString("description"),
                                json.getString("lang"), json.getString("locale"), files, preview,
                                enumValues(VOICE_TYPE)[json.getInt("type")],
                                json.getBoolean("fallback"));
            }
        }
    }

    private static float number(JSONObject json, String name) throws JSONException {
        return (float) json.getDouble(name);
    }

    private static void putPreview(JSONObject json, Object preview) throws Exception {
        Object url = preview == null ? null : call(preview, "a");
        if (url != null) json.put("preview", url);
    }

    // endregion

    static Object call(Object target, String method) throws Exception {
        Method found = target.getClass().getMethod(method);
        found.setAccessible(true);
        return found.invoke(target);
    }

    /** Also reads private fields, and those of a superclass. */
    static Object field(Object target, String name) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                java.lang.reflect.Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
                // Can be in the superclass.
            }
        }
        throw new NoSuchFieldException(target.getClass().getName() + "." + name);
    }

    private static Object staticField(String type) throws Exception {
        return Class.forName(type).getField("a").get(null);
    }

    private static Object[] enumValues(String type) throws Exception {
        return (Object[]) Class.forName(type).getMethod("values").invoke(null);
    }
}
