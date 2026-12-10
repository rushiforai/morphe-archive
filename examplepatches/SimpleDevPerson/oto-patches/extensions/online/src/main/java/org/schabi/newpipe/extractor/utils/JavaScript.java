package org.schabi.newpipe.extractor.utils;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.Function;
import org.mozilla.javascript.ScriptableObject;

/** NewPipe's JavaScript adapter using the Rhino interpreter API supported on Android. */
public final class JavaScript {
    private JavaScript() {}

    public static void compileOrThrow(String script) {
        Context context = enter();
        try {
            context.compileString(script, "youtube", 1, null);
        } finally {
            Context.exit();
        }
    }

    public static String run(String script, String entryPoint, String... arguments) {
        Context context = enter();
        try {
            ScriptableObject scope = context.initSafeStandardObjects();
            context.evaluateString(scope, script, "youtube", 1, null);
            Function function = (Function) scope.get(entryPoint, scope);
            return function.call(context, scope, scope, arguments).toString();
        } finally {
            Context.exit();
        }
    }

    private static Context enter() {
        Context context = Context.enter();
        context.setOptimizationLevel(-1);
        return context;
    }
}
