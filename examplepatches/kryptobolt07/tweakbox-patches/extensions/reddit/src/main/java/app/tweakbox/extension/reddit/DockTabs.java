package app.tweakbox.extension.reddit;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import kotlin.jvm.functions.Function2;

/** Builds Reddit tab models that Reddit's own tab list no longer includes, from the shape of the ones it does. */
final class DockTabs {
    private static final String TAG = "Tweakbox";
    private static final int CHAT_ICON_KEY = 0x7b0c4a71;
    private static volatile Object chatIcon;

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

    /** A Chat tab model, made like Reddit's other tab models with Reddit's Chat icon. */
    static Object chat(Context context, Object sample) throws ReflectiveOperationException {
        Class<?> modelType = sample.getClass();
        Class<? extends Enum> tabType = tab(sample).getDeclaringClass();
        @SuppressWarnings("unchecked")
        Object chatTab = Enum.valueOf(tabType, "Chat");
        for (Constructor<?> constructor : modelType.getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length != 4 || types[0] != tabType || types[1] != int.class || types[2] != int.class) continue;
            constructor.setAccessible(true);
            Object icon = icon(types[3]);
            return constructor.newInstance(chatTab, string(context, "label"), string(context, "action"), icon);
        }
        throw new IllegalStateException("No tab model constructor in " + modelType);
    }

    private static int string(Context context, String suffix) {
        return ChatSearchUi.resource(context, "string", "tweakbox_reddit_dock_chat_" + suffix);
    }

    private static Object icon(Class<?> lambdaType) throws ReflectiveOperationException {
        Object cached = chatIcon;
        if (cached != null) return cached;
        Function2<Object, Integer, Object> draw = (composer, flags) -> {
            try {
                RedditCompose.renderIcon(iconVector(composer), composer);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                Log.w(TAG, "Could not draw the Chat tab icon", failure);
            }
            return RedditCompose.unit();
        };
        for (Constructor<?> constructor : lambdaType.getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length == 3 && types[0] == int.class && types[1] == boolean.class
                    && types[2].isInstance(draw)) {
                constructor.setAccessible(true);
                return chatIcon = constructor.newInstance(CHAT_ICON_KEY, false, draw);
            }
        }
        throw new IllegalStateException("No composable lambda constructor in " + lambdaType);
    }

    /** Reddit's Chat icon, outlined or filled as the tab's state asks. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object iconVector(Object composer) throws ReflectiveOperationException {
        Class<? extends Enum> icons = (Class<? extends Enum>) Class.forName("com.reddit.ui.compose.icons.IconEnum");
        Object chat = Enum.valueOf(icons, "Chat");
        Field field = icons.getDeclaredField("icon");
        field.setAccessible(true);
        return ((Function2<Object, Integer, Object>) field.get(chat)).invoke(composer, 0);
    }
}
