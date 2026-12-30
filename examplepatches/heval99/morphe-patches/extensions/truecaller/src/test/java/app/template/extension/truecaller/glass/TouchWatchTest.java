package app.template.extension.truecaller.glass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

import android.view.Window;

import org.junit.Test;

/** The window callback Hide on scroll puts in front of the app's (#260) must change nothing for the app. */
public class TouchWatchTest {

    /** Every callback the platform has, including ones with an empty default, reaches the app once with its answer. */
    @Test
    public void everyCallReachesTheAppAndItsAnswerComesBack() throws Exception {
        for (final boolean answer : new boolean[] { true, false }) {
            final List<String> seen = new ArrayList<>();
            final Window.Callback app = (Window.Callback) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[] { Window.Callback.class }, (proxy, method, arguments) -> {
                        seen.add(signature(method));
                        return (method.getReturnType() == boolean.class) ? (Object) answer : null;
                    });
            final TouchWatch watch = new TouchWatch(app, null);
            int calls = 0;
            for (Method method : Window.Callback.class.getMethods()) {
                if (Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                seen.clear();
                final Object result = method.invoke(watch, blankArguments(method));
                assertEquals(Arrays.asList(signature(method)), seen);
                if (method.getReturnType() == boolean.class) {
                    assertEquals(signature(method), answer, result);
                }
                calls++;
            }
            assertTrue("Window.Callback not read", calls > 20);
        }
    }

    private static String signature(Method method) {
        return method.getName() + Arrays.asList(method.getParameterTypes());
    }

    private static Object[] blankArguments(Method method) {
        final Class<?>[] types = method.getParameterTypes();
        final Object[] arguments = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            arguments[i] = (types[i] == int.class) ? (Object) 0 : (types[i] == boolean.class) ? (Object) false : null;
        }
        return arguments;
    }
}
