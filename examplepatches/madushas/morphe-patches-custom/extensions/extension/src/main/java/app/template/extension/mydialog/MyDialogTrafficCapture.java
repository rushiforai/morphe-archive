package app.template.extension.mydialog;

import java.lang.reflect.Method;

/**
 * The response sink for the data viewer. Called from the patched RN networking
 * interceptor (MyDialogTrafficCapturePatch) with the okhttp3 Response as a plain
 * Object — reflection keeps this class free of an okhttp compile dependency (the
 * app bundles its own okhttp), and every failure is swallowed so the app's
 * networking is never disturbed.
 */
public final class MyDialogTrafficCapture {

    private MyDialogTrafficCapture() {
    }

    /** Extracts url + body from an okhttp3.Response-shaped object and records it. */
    public static void record(final Object response) {
        try {
            if (response == null) return;
            final Object request = invoke(response, "request");
            if (request == null) return;
            final Object url = invoke(request, "url");
            final String urlString = url == null ? null : url.toString();
            if (urlString == null) return;
            // peekBody does not consume the caller's stream.
            final Object body = invoke(response, "peekBody", long.class, 8_191L);
            if (body == null) return;
            final Object bodyString = invoke(body, "string");
            if (bodyString == null) return;
            MyDialogTrafficLog.record(urlString, bodyString.toString());
        } catch (Throwable ignored) {
            // Fail open: capture is a viewer convenience, never a behaviour change.
        }
    }

    private static Object invoke(final Object target, final String name) throws Exception {
        final Method method = target.getClass().getMethod(name);
        return method.invoke(target);
    }

    private static Object invoke(final Object target, final String name, final Class<?> type,
            final Object arg) throws Exception {
        final Method method = target.getClass().getMethod(name, type);
        return method.invoke(target, arg);
    }
}