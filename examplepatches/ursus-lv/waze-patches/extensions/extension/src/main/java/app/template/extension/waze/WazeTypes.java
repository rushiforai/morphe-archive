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
 * Reflection is used because these names are minified and differ between Waze versions. The patches
 * write the ones of the patched version into {@link WazeNames}.
 */
final class WazeTypes {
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
        Class<?> type = WazeNames.type("Continuation");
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
        return WazeNames.type("Continuation").getMethod("getContext").invoke(continuation);
    }

    static void resume(Object continuation, Object result) {
        try {
            WazeNames.type("Continuation").getMethod("resumeWith", Object.class).invoke(continuation, result);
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
        return result == staticField("Suspended");
    }

    static Object unit() throws Exception {
        return staticField("Unit");
    }

    static Object box(Object result) {
        try {
            return WazeNames.type("Result").getMethod(WazeNames.get("Result.box"), Object.class).invoke(null, result);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Returns anything that is not boxed as it is. */
    static Object unbox(Object result) throws Exception {
        if (result == null || !result.getClass().getName().equals(WazeNames.get("Result"))) return result;
        return call(result, WazeNames.get("Result.unbox"));
    }

    static boolean isFailure(Object result) {
        return result != null && result.getClass().getName().equals(WazeNames.get("Failure"));
    }

    /** Null if the call succeeded. */
    static Throwable failure(Object result) {
        if (!isFailure(result)) return null;
        try {
            return (Throwable) WazeNames.type("Result")
                    .getMethod(WazeNames.get("Result.failure"), Object.class).invoke(null, result);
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
                .getMethod(WazeNames.get("Source.describe"), String.class, String.class, String.class,
                        WazeNames.type("Continuation"))
                .invoke(source, keys[0], keys[1], keys[2], continuation);
        return isSuspended(result) ? result : mapper.apply(unbox(result));
    }

    /** Must be called on the main thread. */
    static void describeForSaving(String[] keys, Callback callback) throws Exception {
        Object result = WazeNames.type("Repository")
                .getMethod(WazeNames.get("Repository.describe"), String.class, String.class, String.class,
                        WazeNames.type("Continuation"))
                .invoke(injected(WazeNames.get("Repository")), keys[0], keys[1], keys[2],
                        continuation(mainContext(), callback));
        if (!isSuspended(result)) callback.accept(unbox(result));
    }

    /** Must be called on the main thread. */
    static void select(String[] keys, Callback callback) throws Exception {
        // In the order of ThemePacks.TYPES.
        Object[] types = {enumValue("SelectionType", "CAR"), enumValue("SelectionType", "MOOD"),
                enumValue("SelectionType", "VOICE")};
        Object select = enumValue("SelectionOperation", "SELECT");
        Constructor<?> constructor = WazeNames.type("CopilotSelection").getConstructor(
                WazeNames.type("SelectionType"), WazeNames.type("SelectionOperation"), String.class);
        List<Object> selections = new ArrayList<>();
        for (int i = 0; i < keys.length; i++) {
            if (keys[i] != null) selections.add(constructor.newInstance(types[i], select, keys[i]));
        }
        Object result = WazeNames.type("SelectItems")
                .getMethod(WazeNames.get("SelectItems.run"), List.class, String.class,
                        WazeNames.type("Continuation"))
                .invoke(injected(WazeNames.get("SelectItems")), selections, null,
                        continuation(mainContext(), callback));
        if (!isSuspended(result)) callback.accept(unbox(result));
    }

    /** The items in use, without the ones that every Waze has. */
    static String[] keysInUse() throws Exception {
        Object inUse = WazeNames.type("ItemsInUse")
                .getMethod(WazeNames.get("ItemsInUse.get"), boolean.class)
                .invoke(injected(WazeNames.get("ItemsInUse")), true);
        String[] keys = {(String) property(inUse, "CopilotUserSelections.carId"),
                (String) property(inUse, "CopilotUserSelections.moodId"),
                (String) property(inUse, "CopilotUserSelections.voiceId")};
        if (keys[0] != null && keys[0].endsWith("Arrow")) keys[0] = null;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i] != null && (keys[i].isEmpty() || keys[i].equals("EMPTY"))) keys[i] = null;
        }
        return keys;
    }

    /** The class must have its real name. */
    static Object injected(String type) throws Exception {
        return WazeNames.type("Injection").getMethod(WazeNames.get("Injection.get"), Class.class)
                .invoke(null, Class.forName(type));
    }

    // endregion

    // region Items

    /** The boxed results for the items, in the order of ThemePacks.TYPES. */
    static Object[] items(Object descriptions) throws Exception {
        return new Object[]{property(descriptions, "CopilotAssetsMetaData.carResult"),
                property(descriptions, "CopilotAssetsMetaData.moodResult"),
                property(descriptions, "CopilotAssetsMetaData.voiceResult")};
    }

    static Object descriptions(Object[] boxedItems) throws Exception {
        Class<?> result = WazeNames.type("Result");
        return WazeNames.type("CopilotAssetsMetaData").getConstructor(result, result, result).newInstance(boxedItems);
    }

    static JSONObject toJson(String type, Object item) throws Exception {
        JSONObject json = new JSONObject();
        switch (type) {
            case "car": {
                json.put("id", String.valueOf(property(item, "CarAsset.id"))).put("name", property(item, "CarAsset.name"));
                putPreview(json, property(item, "CarAsset.preview"));
                Object info = property(item, "CarAsset.car3DInfo");
                if (info != null) {
                    JSONObject model = new JSONObject()
                            .put("normal", property(info, "MapCar3DInfo.hasNormalTexture"))
                            .put("taxi", property(info, "MapCar3DInfo.hasTaxiTexture"))
                            .put("share", property(info, "MapCar3DInfo.hasShareTexture"))
                            .put("scale", ((Float) property(info, "MapCar3DInfo.scale")).doubleValue());
                    Object light = property(info, "MapCar3DInfo.lighting");
                    if (light != null) {
                        model.put("ambient", ((Float) property(light, "MapCar3DLighting.ambientIntensity")).doubleValue());
                        Float diffuse = (Float) property(light, "MapCar3DLighting.diffuseIntensity");
                        if (diffuse != null) model.put("diffuse", diffuse.doubleValue());
                    }
                    json.put("model", model);
                }
                break;
            }
            case "mood": {
                json.put("id", String.valueOf(property(item, "MoodAsset.id")))
                        .put("name", property(item, "MoodAsset.name"))
                        .put("ads", property(item, "MoodAsset.isAds"))
                        .put("hidden", property(item, "MoodAsset.isHidden"));
                putPreview(json, property(item, "MoodAsset.preview"));
                break;
            }
            default: {
                json.put("id", property(item, "VoiceAsset.id"))
                        .put("version", property(item, "VoiceAsset.version"))
                        .put("name", property(item, "VoiceAsset.name"))
                        .put("description", property(item, "VoiceAsset.description"))
                        .put("lang", property(item, "VoiceAsset.lang"))
                        .put("locale", property(item, "VoiceAsset.locale"))
                        .put("type", ((Enum<?>) property(item, "VoiceAsset.voiceType")).ordinal())
                        .put("fallback", property(item, "VoiceAsset.isFallback"));
                putPreview(json, property(item, "VoiceAsset.preview"));
            }
        }
        Object files = property(item, dataClass(type) + ".downloadable");
        return json.put("changed", property(files, "AssetDownloadable.lastChangedTimeStampSec"))
                .put("zip", property(files, "AssetDownloadable.assetZipUrl"));
    }

    private static String dataClass(String type) {
        return type.equals("car") ? "CarAsset" : type.equals("mood") ? "MoodAsset" : "VoiceAsset";
    }

    static Object fromJson(String type, JSONObject json) throws Exception {
        Class<?> filesType = WazeNames.type("AssetDownloadable");
        Object files = filesType.getConstructor(long.class, String.class)
                .newInstance(json.getLong("changed"), json.getString("zip"));
        Class<?> previewType = WazeNames.type("AssetPreview");
        Object preview = previewType.getConstructor(String.class)
                .newInstance(json.has("preview") ? json.getString("preview") : null);
        switch (type) {
            case "car": {
                Class<?> infoType = WazeNames.type("MapCar3DInfo");
                Object info = null;
                JSONObject model = json.optJSONObject("model");
                if (model != null) {
                    Class<?> lightType = WazeNames.type("MapCar3DLighting");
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
                return WazeNames.type("CarAsset")
                        .getConstructor(long.class, String.class, infoType, filesType, previewType)
                        .newInstance(Long.parseLong(json.getString("id")), json.getString("name"),
                                info, files, preview);
            }
            case "mood":
                return WazeNames.type("MoodAsset")
                        .getConstructor(int.class, String.class, filesType, previewType,
                                boolean.class, boolean.class)
                        .newInstance(Integer.parseInt(json.getString("id")), json.getString("name"),
                                files, preview, json.getBoolean("hidden"), json.getBoolean("ads"));
            default: {
                Class<?> voiceType = WazeNames.type("VoiceType");
                return WazeNames.type("VoiceAsset")
                        .getConstructor(String.class, int.class, String.class, String.class,
                                String.class, String.class, filesType, previewType, voiceType,
                                boolean.class)
                        .newInstance(json.getString("id"), json.getInt("version"),
                                json.getString("name"), json.getString("description"),
                                json.getString("lang"), json.getString("locale"), files, preview,
                                enumValues("VoiceType")[json.getInt("type")],
                                json.getBoolean("fallback"));
            }
        }
    }

    private static float number(JSONObject json, String name) throws JSONException {
        return (float) json.getDouble(name);
    }

    private static void putPreview(JSONObject json, Object preview) throws Exception {
        Object url = preview == null ? null : property(preview, "AssetPreview.previewImageUrl");
        if (url != null) json.put("preview", url);
    }

    // endregion

    static Object call(Object target, String method) throws Exception {
        Method found = target.getClass().getMethod(method);
        found.setAccessible(true);
        return found.invoke(target);
    }

    /** A property of one of Waze's data classes, such as "CarAsset.id". */
    static Object property(Object target, String key) throws Exception {
        // A subclass can have another field with the same name.
        String owner = key.substring(0, key.indexOf('.'));
        Class<?> type = WazeNames.has(owner) ? WazeNames.type(owner) : target.getClass();
        return field(target, type, WazeNames.get(key));
    }

    /** Also reads private fields, and those of a superclass. */
    static Object field(Object target, String name) throws Exception {
        return field(target, target.getClass(), name);
    }

    private static Object field(Object target, Class<?> start, String name) throws Exception {
        for (Class<?> type = start; type != null; type = type.getSuperclass()) {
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
        return WazeNames.type(type).getField(WazeNames.get(type + ".INSTANCE")).get(null);
    }

    private static Object[] enumValues(String type) throws Exception {
        return (Object[]) WazeNames.type(type).getMethod("values").invoke(null);
    }

    /** The names of constants are not minified. */
    static Object enumValue(String type, String name) throws Exception {
        for (Object value : enumValues(type)) {
            if (((Enum<?>) value).name().equals(name)) return value;
        }
        throw new NoSuchFieldException(type + "." + name);
    }
}
