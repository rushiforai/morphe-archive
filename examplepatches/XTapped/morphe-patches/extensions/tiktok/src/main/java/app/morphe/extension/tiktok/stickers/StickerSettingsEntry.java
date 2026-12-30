package app.morphe.extension.tiktok.stickers;

import android.content.Context;
import android.content.ContextWrapper;
import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Compose entry point for the Stickers settings row.
 *
 * <p>TikTok's Compose runtime and obfuscated classes are reached reflectively so the extension is
 * framework-only Java and never compiles against app-internal types.
 */
public final class StickerSettingsEntry {
    private static final String TAG = "MorpheStickers";
    private static final int ICON_STICKER_ROUND = 2130775010;
    private static final int STICKERS_ROW_GROUP_KEY = 0x4d6f7270;
    private static final int ROW_DEFAULT_MASK = 0xfbe6ed;

    private StickerSettingsEntry() {}

    /**
     * Replacement for the {@code LX/18Ro;->LIZJ(LX/18Z2;ZZLX/008l;I)V} cache-cell dispatch in
     * {@code LX/18Rv;->invoke}.
     */
    public static void renderCacheRow(Object item, boolean first, boolean last, Object composer, int changed) {
        try {
            Class<?> itemClass = Class.forName("X.18Z2");
            Class<?> composerClass = Class.forName("X.008l");
            Method renderCell = Class.forName("X.18Ro").getDeclaredMethod(
                    "LIZJ", itemClass, boolean.class, boolean.class, composerClass, int.class);

            // When this is the final cache cell, keep its top styling but let the new row own the
            // rounded bottom edge and divider.
            renderCell.invoke(null, item, first, false, composer, changed);
            if (!last) return;

            Method startGroup = composerClass.getMethod("LJJIJL", int.class);
            Method endGroup = composerClass.getMethod("LIZJ");
            startGroup.invoke(composer, STICKERS_ROW_GROUP_KEY);
            try {
                renderStickersRow(composer);
            } finally {
                endGroup.invoke(composer);
            }
        } catch (Throwable throwable) {
            Log.e(TAG, "Unable to render Stickers settings row", throwable);
        }
    }

    private static void renderStickersRow(Object composer) throws Exception {
        Class<?> composerClass = Class.forName("X.008l");
        Class<?> iconClass = Class.forName("X.0BjU");
        Constructor<?> iconConstructor = iconClass.getConstructor(int.class);
        Object icon = iconConstructor.newInstance(ICON_STICKER_ROUND);
        Method iconPainterMethod = Class.forName("X.0vdn").getDeclaredMethod(
                "LJFF", iconClass, composerClass);
        Object iconPainter = iconPainterMethod.invoke(null, icon, composer);

        Field chevronField = Class.forName("X.189q").getDeclaredField("LIZ");
        chevronField.setAccessible(true);
        Object chevron = chevronField.get(null);

        Context context = resolveLocalContext(composer, composerClass);
        Object click = createClickAction(context);

        Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0");
        Class<?> function1 = Class.forName("kotlin.jvm.functions.Function1");
        Class<?> function2 = Class.forName("kotlin.jvm.functions.Function2");

        Method row = Class.forName("X.18YK").getDeclaredMethod(
                "LIZIZ",
                Class.forName("X.009Q"),
                String.class,
                int.class,
                String.class,
                boolean.class,
                boolean.class,
                Class.forName("X.18YQ"),
                boolean.class,
                Class.forName("X.00bV"),
                boolean.class,
                Class.forName("X.18YL"),
                boolean.class,
                boolean.class,
                String.class,
                String.class,
                String.class,
                String.class,
                Class.forName("X.01Np"),
                function0,
                function0,
                function0,
                function1,
                function2,
                boolean.class,
                function2,
                composerClass,
                int.class,
                int.class,
                int.class,
                int.class);

        row.invoke(
                null,
                null,                       // modifier
                "Stickers",                 // title
                0,                          // title resource id
                null,                       // subtitle
                false,                      // badge visible
                false,                      // unused boolean
                null,                       // padding
                false,                      // unused boolean
                iconPainter,                // leading icon painter
                false,                      // unused boolean
                null,                       // style override
                false,                      // first
                true,                       // last (final cell of Cache & mobile)
                null, null, null, null,     // optional strings
                null,                       // optional normal-content override
                click,                      // onClick
                null, null,                 // optional Function0s
                null,                       // optional Function1
                null,                       // optional Function2
                false,                      // unused boolean
                chevron,                    // trailing chevron
                composer,
                0x3fffffff,
                0x3fffffff,
                0x3fffffff,
                ROW_DEFAULT_MASK);
    }

    private static Context resolveLocalContext(Object composer, Class<?> composerClass) throws Exception {
        Class<?> locals = Class.forName("androidx.compose.ui.platform.AndroidCompositionLocals_androidKt");
        Field localContextField = locals.getDeclaredField("LIZIZ");
        localContextField.setAccessible(true);
        Object localContext = localContextField.get(null);
        Class<?> compositionLocal = Class.forName("X.01ZE");
        Method current = composerClass.getMethod("LJIJJ", compositionLocal);
        Object context = current.invoke(composer, localContext);
        return context instanceof Context ? (Context) context : null;
    }

    private static Object createClickAction(final Context context) throws Exception {
        Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0");
        Field unitField = Class.forName("kotlin.Unit").getField("LIZ");
        final Object unit = unitField.get(null);
        return Proxy.newProxyInstance(
                function0.getClassLoader(),
                new Class<?>[]{function0},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        switch (method.getName()) {
                            case "invoke":
                                if (context != null) openStickersPage(context);
                                return unit;
                            case "toString":
                                return "StickerSettingsEntryClick";
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "equals":
                                return args != null && args.length == 1 && proxy == args[0];
                            default:
                                Class<?> declaring = method.getDeclaringClass();
                                if (declaring == Object.class) {
                                    throw new UnsupportedOperationException(method.getName());
                                }
                                return null;
                        }
                    }
                });
    }

    private static void openStickersPage(Context context) {
        try {
            Context launchContext = unwrapContext(context);
            Intent intent = new Intent();
            intent.setClassName(context.getPackageName(),
                    "app.morphe.extension.tiktok.stickers.StickersSubpageActivity");
            intent.setAction("app.morphe.extension.tiktok.MORPHE_STICKERS");
            if (!(launchContext instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            if (launchContext != null) {
                launchContext.startActivity(intent);
            } else {
                context.startActivity(intent);
            }
        } catch (Throwable throwable) {
            Log.e(TAG, "Unable to open Stickers page", throwable);
        }
    }

    private static Context unwrapContext(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == null || base == current) break;
            if (current instanceof Activity) return current;
            current = base;
        }
        return context;
    }
}
