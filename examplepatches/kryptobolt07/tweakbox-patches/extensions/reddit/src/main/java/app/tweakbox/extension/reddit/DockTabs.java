package app.tweakbox.extension.reddit;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import kotlin.jvm.functions.Function2;

/** Builds Reddit tab models that Reddit's own tab list no longer includes, from the shape of the ones it does. */
final class DockTabs {
    private static final String TAG = "Tweakbox";
    private static final int ICON_KEY_SEED = 0x7b0c4a71;
    private static final String DUMMY_SHORTCUT_TAB = "MyCommunities";
    private static final Map<String, Object> ICON_CACHE = new HashMap<>();
    // Equal model copies can have different lifetimes. Track each live instance without retaining the screen.
    private static final class Shortcut extends java.lang.ref.WeakReference<Object> {
        final String name;
        Shortcut(Object model, String name) {
            super(model);
            this.name = name;
        }
    }
    private static final java.util.List<Shortcut> SHORTCUT_MODELS = new java.util.ArrayList<>();
    private static volatile boolean hasShortcuts;
    private static volatile Class<?> shortcutModelClass;

    private DockTabs() {}

    /** Reddit's tab enum value of a tab model, by its enum-typed field. */
    static Enum<?> tab(Object model) throws IllegalAccessException {
        for (Field field : model.getClass().getDeclaredFields()) {
            if (field.getType().isEnum()) {
                field.setAccessible(true);
                return (Enum<?>) field.get(model);
            }
        }
        throw new IllegalStateException("Tab model without a tab: " + model.getClass());
    }

    /** Fast check so click hooks do no reflection when no shortcut tabs have been created. */
    static boolean hasShortcuts() {
        return hasShortcuts;
    }

    /** Returns the shortcut tab name if the given model instance was registered as a shortcut tab. */
    static String shortcutName(Object model) {
        if (!hasShortcuts || model == null || model.getClass() != shortcutModelClass) return null;
        synchronized (SHORTCUT_MODELS) {
            for (int i = SHORTCUT_MODELS.size() - 1; i >= 0; i--) {
                Shortcut entry = SHORTCUT_MODELS.get(i);
                Object key = entry.get();
                if (key == null) SHORTCUT_MODELS.remove(i);
                else if (model.equals(key)) return entry.name;
            }
            return null;
        }
    }

    static void registerShortcut(Object model, String name) {
        synchronized (SHORTCUT_MODELS) {
            shortcutModelClass = model.getClass();
            SHORTCUT_MODELS.removeIf(entry -> entry.get() == null || entry.get() == model);
            SHORTCUT_MODELS.add(new Shortcut(model, name));
            hasShortcuts = true;
        }
    }

    /** A Chat tab model, made like Reddit's other tab models with Reddit's Chat icon. */
    static Object chat(Context context, Object sample) throws ReflectiveOperationException {
        return buildModel(sample, "Chat", string(context, "label"), string(context, "action"), "Chat");
    }

    /** A shortcut tab model using the unused MyCommunities enum constant so selection and badges never collide. */
    static Object shortcut(Context context, Object sample, String name) throws ReflectiveOperationException {
        DockShortcuts.Shortcut spec = DockShortcuts.shortcut(name);
        if (spec == null) throw new IllegalArgumentException("Not a shortcut tab: " + name);
        int labelId = DockShortcuts.labelRes(context, name);
        Object model = buildModel(sample, DUMMY_SHORTCUT_TAB, labelId, labelId, spec.iconEnum);
        registerShortcut(model, name);
        return model;
    }

    private static Object buildModel(Object sample, String tabEnumName, int labelRes, int actionRes,
                                     String iconEnumName) throws ReflectiveOperationException {
        Class<?> modelType = sample.getClass();
        Class<? extends Enum> tabType = tab(sample).getDeclaringClass();
        @SuppressWarnings("unchecked")
        Object tabEnum = Enum.valueOf(tabType, tabEnumName);
        for (Constructor<?> constructor : modelType.getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length != 4 || types[0] != tabType || types[1] != int.class || types[2] != int.class) continue;
            constructor.setAccessible(true);
            Object icon = icon(types[3], iconEnumName);
            return constructor.newInstance(tabEnum, labelRes, actionRes, icon);
        }
        throw new IllegalStateException("No tab model constructor in " + modelType);
    }

    private static int string(Context context, String suffix) {
        return ChatSearchUi.resource(context, "string", "tweakbox_reddit_dock_chat_" + suffix);
    }

    private static Object icon(Class<?> lambdaType, String iconEnumName) throws ReflectiveOperationException {
        synchronized (ICON_CACHE) {
            Object cached = ICON_CACHE.get(iconEnumName);
            if (cached != null) return cached;
            Function2<Object, Integer, Object> draw = (composer, flags) -> {
                try {
                    RedditCompose.renderIcon(iconVector(composer, iconEnumName), composer);
                } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                    Log.w(TAG, "Could not draw tab icon " + iconEnumName, failure);
                }
                return RedditCompose.unit();
            };
            int key = ICON_KEY_SEED ^ iconEnumName.hashCode();
            for (Constructor<?> constructor : lambdaType.getDeclaredConstructors()) {
                Class<?>[] types = constructor.getParameterTypes();
                if (types.length == 3 && types[0] == int.class && types[1] == boolean.class
                        && types[2].isInstance(draw)) {
                    constructor.setAccessible(true);
                    Object lambda = constructor.newInstance(key, false, draw);
                    ICON_CACHE.put(iconEnumName, lambda);
                    return lambda;
                }
            }
            throw new IllegalStateException("No composable lambda constructor in " + lambdaType);
        }
    }

    /** Reddit's icon vector from IconEnum, outlined or filled as the tab's state asks. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object iconVector(Object composer, String iconEnumName) throws ReflectiveOperationException {
        Class<? extends Enum> icons = (Class<? extends Enum>) Class.forName("com.reddit.ui.compose.icons.IconEnum");
        Object entry = Enum.valueOf(icons, iconEnumName);
        Field field = icons.getDeclaredField("icon");
        field.setAccessible(true);
        return ((Function2<Object, Integer, Object>) field.get(entry)).invoke(composer, 0);
    }
}
