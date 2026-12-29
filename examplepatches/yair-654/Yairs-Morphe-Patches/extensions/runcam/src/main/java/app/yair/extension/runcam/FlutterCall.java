package app.yair.extension.runcam;

/**
 * Reads Flutter's MethodCall (a request from the Dart code to a Java plugin) without compiling against Flutter.
 * Patches pass the MethodCall as a plain Object.
 */
final class FlutterCall {
    private FlutterCall() {
    }

    /** Answers a Flutter request (MethodChannel.Result.success). */
    static void success(Object result, Object value) {
        try {
            Class.forName("io.flutter.plugin.common.MethodChannel$Result")
                    .getMethod("success", Object.class).invoke(result, value);
        } catch (Throwable error) {
            ConnectionLog.add("Couldn't answer the app: " + error);
        }
    }

    static String method(Object methodCall) {
        try {
            Object value = methodCall.getClass().getField("method").get(methodCall);
            return value instanceof String ? (String) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String argument(Object methodCall, String name) {
        try {
            Object value = methodCall.getClass().getMethod("argument", String.class).invoke(methodCall, name);
            return value instanceof String ? (String) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
