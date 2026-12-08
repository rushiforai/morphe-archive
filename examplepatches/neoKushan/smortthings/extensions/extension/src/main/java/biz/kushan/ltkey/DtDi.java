package biz.kushan.ltkey;

import android.content.Context;

import java.lang.reflect.Method;

/**
 * Resolves the app's live {@code CryptoManager} singleton (the one with its keys already loaded from
 * the AndroidKeyStore) so {@link DtHarvest} can unwrap the IoTivity storage key.
 *
 * <p>{@code CryptoManager} is Dagger/Hilt-injected (constructor {@code CryptoManager(Context, ...)})
 * and has no static accessor, so the live instance must come from the app's Hilt object graph. The
 * graph's class and method names are R8-obfuscated and move every build — observed between 1.8.54.23
 * and 1.8.55.6, the merged SingletonComponent went {@code f4 -> c4} and its CryptoManager getter went
 * {@code X() -> Z()} — which is why a name-pinned lookup silently breaks on each new release (every
 * device then shows "No local key").
 *
 * <p>The primary path is therefore version-robust and anchors only on names that Hilt and the app
 * keep stable across builds:
 * <ol>
 *   <li>{@code application.generatedComponent()} — Hilt retains this method name on the generated
 *       Application base ({@code Hilt_QcApplication}); it returns the merged SingletonComponent.</li>
 *   <li>scan that component for its no-arg getter whose return type is the un-obfuscated
 *       {@code com.samsung.android.oneconnect.base.security.CryptoManager}, and invoke it.</li>
 * </ol>
 * The decrypt call itself ({@code CryptoManager.a(String)} = {@code decryptString}) has kept its name
 * on every target and is invoked by {@link DtHarvest}; it is used here only as a sanity check.
 *
 * <p>A secondary, name-pinned path ({@code sk.b.a(ctx).X()}, confirmed on 1.8.52.23 / 1.8.54.23) is
 * kept as a fallback. Everything is reflective and guarded: any mismatch returns {@code null}
 * (-&gt; no key, no row) and never throws into the host app.
 */
final class DtDi {

    private static final String CRYPTO_MANAGER =
            "com.samsung.android.oneconnect.base.security.CryptoManager";

    static Object cryptoManager(Context ctx) {
        Object cm = viaGeneratedComponent(ctx);
        if (cm != null) return cm;
        return viaPinnedEntryPoint(ctx);
    }

    /**
     * Version-robust path: {@code application.generatedComponent()} yields the Hilt SingletonComponent,
     * which is then scanned for its (obfuscated, per-build) no-arg CryptoManager getter.
     */
    private static Object viaGeneratedComponent(Context ctx) {
        try {
            Context app = ctx.getApplicationContext();
            if (app == null) return null;
            Method generatedComponent = app.getClass().getMethod("generatedComponent");
            Object component = generatedComponent.invoke(app);
            if (component == null) return null;
            for (Method m : component.getClass().getMethods()) {
                if (m.getParameterCount() != 0) continue;
                if (!CRYPTO_MANAGER.equals(m.getReturnType().getName())) continue;
                Object cm = m.invoke(component);
                if (hasDecrypt(cm)) return cm;
            }
        } catch (Throwable t) {
            DtLog.w("cryptoManager() via generatedComponent failed", t);
        }
        return null;
    }

    /** Fallback pinned to 1.8.52.23 / 1.8.54.23: {@code sk.b.a(ctx) -> X()}. */
    private static Object viaPinnedEntryPoint(Context ctx) {
        try {
            Method a = Class.forName("sk.b").getMethod("a", Context.class);
            Object comp = a.invoke(null, ctx);
            if (comp == null) return null;
            Object cm = comp.getClass().getMethod("X").invoke(comp);
            if (hasDecrypt(cm)) return cm;
        } catch (Throwable t) {
            DtLog.w("cryptoManager() via pinned entry point failed", t);
        }
        return null;
    }

    /** True if {@code cm} is a CryptoManager exposing the {@code decryptString}-shaped a(String). */
    private static boolean hasDecrypt(Object cm) {
        if (cm == null) return false;
        try {
            cm.getClass().getMethod("a", String.class);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
