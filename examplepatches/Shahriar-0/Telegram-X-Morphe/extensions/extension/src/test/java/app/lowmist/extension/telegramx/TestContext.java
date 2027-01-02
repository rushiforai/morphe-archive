package app.lowmist.extension.telegramx;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.BaseSettings;

/**
 * Lets unit tests use settings. They are only kept in memory.
 */
public final class TestContext extends ContextWrapper {

    private final Map<String, Object> values = new HashMap<>();

    private TestContext() {
        super(null);
    }

    public static void install() {
        if (Utils.isContextSet()) return;
        Utils.setContext(new TestContext());
        // There is no main thread that could show it.
        BaseSettings.DEBUG_TOAST_ON_ERROR.save(false);
    }

    /**
     * There are no resources. The name of a text is used instead of the text.
     */
    @Override
    public Resources getResources() {
        return new Resources(null, null, null) {
            @Override
            public Configuration getConfiguration() {
                Configuration configuration = new Configuration();
                configuration.locale = Locale.ENGLISH;
                return configuration;
            }
        };
    }

    @Override
    public Context getApplicationContext() {
        return this;
    }

    @Override
    public SharedPreferences getSharedPreferences(String name, int mode) {
        SharedPreferences.Editor editor = create(SharedPreferences.Editor.class);
        return (SharedPreferences) Proxy.newProxyInstance(
                TestContext.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "edit" -> editor;
                    case "contains" -> values.containsKey((String) arguments[0]);
                    default -> values.getOrDefault((String) arguments[0], arguments[1]);
                }
        );
    }

    @SuppressWarnings("unchecked")
    private <T> T create(Class<T> editorClass) {
        return (T) Proxy.newProxyInstance(
                TestContext.class.getClassLoader(), new Class<?>[]{editorClass},
                (proxy, method, arguments) -> {
                    if (method.getName().startsWith("put")) values.put((String) arguments[0], arguments[1]);
                    if (method.getName().equals("remove")) values.remove((String) arguments[0]);
                    return switch (method.getName()) {
                        case "commit" -> true;
                        case "apply" -> null;
                        default -> proxy;
                    };
                }
        );
    }
}
