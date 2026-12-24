package io.github.wertos97.extension.hudview;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * HUD button integrated into Waze's native Button Pack item list.
 *
 * The patch appends a marker item to the native list returned by af.j only when that
 * list is non-empty, and intercepts the native ShareDrive button renderer for that
 * marker. As a result visibility, ordering, collapse animation, offsets and theming
 * are all driven by Waze's own Button Pack system: HUD appears only when the adjacent
 * Waze buttons are visible, and hides with them.
 *
 * The icon is plain "HUD" text (no badge): dark text in Waze's light theme, white text
 * in Waze's dark/night theme, matching the old simple look while staying visible in both.
 */
public final class HudPackButton {
    private static final String TAG = "HudView";

    private static Object clickAction;
    private static Object longClickAction;
    private static Object modifierCompanion;
    private static Method packButton;
    private static boolean initialized;
    private static boolean failed;
    private static Context appContext;

    private static final Object ITEM_LOCK = new Object();
    private static Object hudProxy;
    private static Object hudItem;
    private static boolean itemFailed;

    private static Object iconStateLight;
    private static Object iconStateDark;

    private HudPackButton() {
    }

    static void setContext(Context context) {
        appContext = context;
    }

    /**
     * Called from patched af.j after Waze builds its native active-button list.
     * Adds the HUD marker only when native buttons exist, so it is hidden wherever
     * share/music/sound buttons are absent (home/search/overview screens).
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List withHudItem(List list) {
        try {
            if (list == null || list.isEmpty()) return list;
            if (!NavStore.get().isNavigating()) return list;
            Object existing = hudItem;
            if (existing != null) {
                for (Object item : list) {
                    if (item == existing) return list;
                }
            }
            Object item = ensureHudItem();
            if (item == null) return list;
            List out = new ArrayList(list.size() + 1);
            out.addAll(list);
            out.add(item);
            return out;
        } catch (Throwable t) {
            Log.e(TAG, "withHudItem failed", t);
            return list;
        }
    }

    /**
     * Called at the start of patched ShareDrive button composable.
     * Returns true and renders the HUD button when the holder is our marker proxy.
     */
    public static boolean renderItem(Object holder, Object modifier, Object composer) {
        if (holder == null || hudProxy == null || holder != hudProxy) return false;
        try {
            if (failed) return true;
            if (!initialized) init();
            boolean night = HudController.isHudOpen() || HudNightMode.isWazeNightUi();
            Object iconState = getIconState(night);
            Object mod = modifier != null ? modifier : modifierCompanion;
            // Same native ButtonPackButton composable Waze uses for its own buttons.
            packButton.invoke(null, iconState, mod, null, 0L,
                    clickAction, longClickAction, null, composer, 0, 76);
        } catch (Throwable t) {
            failed = true;
            Log.e(TAG, "HudPackButton.renderItem failed", t);
            try {
                if (appContext != null) {
                    Toast.makeText(appContext, "HudView pack ERR: " + t.getClass().getSimpleName(),
                            Toast.LENGTH_LONG).show();
                }
            } catch (Throwable ignored) {
            }
        }
        return true;
    }

    private static Object ensureHudItem() {
        synchronized (ITEM_LOCK) {
            if (hudItem != null) return hudItem;
            if (itemFailed) return null;
            try {
                Class<?> holderIface = Class.forName("com.waze.main_screen.b.c.r");
                hudProxy = Proxy.newProxyInstance(holderIface.getClassLoader(),
                        new Class<?>[]{holderIface}, new InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) {
                                String name = method.getName();
                                if ("toString".equals(name)) return "HudButtonHolder";
                                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                                if ("equals".equals(name)) return proxy == (args == null ? null : args[0]);
                                return defaultValue(method.getReturnType());
                            }
                        });
                Class<?> itemCls = Class.forName("com.waze.main_screen.b.n");
                Constructor<?> ctor = itemCls.getConstructor(holderIface);
                ctor.setAccessible(true);
                hudItem = ctor.newInstance(hudProxy);
                return hudItem;
            } catch (Throwable t) {
                itemFailed = true;
                Log.e(TAG, "HudPackButton marker item failed", t);
                return null;
            }
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) return Boolean.FALSE;
        if (type == byte.class) return Byte.valueOf((byte) 0);
        if (type == short.class) return Short.valueOf((short) 0);
        if (type == int.class) return Integer.valueOf(0);
        if (type == long.class) return Long.valueOf(0L);
        if (type == float.class) return Float.valueOf(0f);
        if (type == double.class) return Double.valueOf(0d);
        if (type == char.class) return Character.valueOf((char) 0);
        return null;
    }

    private static void init() throws Exception {
        Class<?> fn0 = Class.forName("g.h.a.a");
        clickAction = Proxy.newProxyInstance(fn0.getClassLoader(), new Class<?>[]{fn0}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                String name = method.getName();
                if ("invoke".equals(name)) {
                    Hud.toggleHud();
                    return null;
                }
                if ("toString".equals(name)) return "HudToggleAction";
                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                if ("equals".equals(name)) return proxy == (args == null ? null : args[0]);
                return null;
            }
        });
        longClickAction = Proxy.newProxyInstance(fn0.getClassLoader(), new Class<?>[]{fn0}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                String name = method.getName();
                if ("toString".equals(name)) return "HudNoOpAction";
                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                if ("equals".equals(name)) return proxy == (args == null ? null : args[0]);
                return null;
            }
        });

        Class<?> modifierCls = Class.forName("androidx.compose.ui.Modifier");
        Field companionField = modifierCls.getField("Companion");
        modifierCompanion = companionField.get(null);

        Class<?> iconBaseCls = Class.forName("com.waze.ui.d.r");
        Class<?> stateCls = Class.forName("com.waze.ui.d.aa");
        Class<?> collapseCls = Class.forName("com.waze.ui.d.x");
        Class<?> fn2 = Class.forName("g.h.a.q");
        Class<?> composerCls = Class.forName("androidx.compose.runtime.Composer");
        Class<?> packCls = Class.forName("com.waze.ui.d.y");
        packButton = packCls.getMethod("f",
                stateCls, modifierCls, collapseCls, long.class,
                fn0, fn0, fn2, composerCls, int.class, int.class);
        packButton.setAccessible(true);
        // Touch the icon base class so a bad Waze build fails early with a clear toast.
        iconBaseCls.getName();
        initialized = true;
        Log.i(TAG, "native ButtonPack bridge ready (plain HUD text icon)");
    }

    private static Object getIconState(boolean night) throws Exception {
        if (night && iconStateDark != null) return iconStateDark;
        if (!night && iconStateLight != null) return iconStateLight;
        Object imageBitmap = makeHudTextBitmap(night ? 0xFFFFFFFF : 0xFF111111);
        Class<?> iconBaseCls = Class.forName("com.waze.ui.d.r");
        Class<?> bitmapIconCls = Class.forName("com.waze.ui.d.p");
        Constructor<?> bitmapIconCtor = bitmapIconCls.getConstructor(
                Class.forName("androidx.compose.ui.graphics.ImageBitmap"));
        bitmapIconCtor.setAccessible(true);
        Object icon = bitmapIconCtor.newInstance(imageBitmap);

        Class<?> stateCls = Class.forName("com.waze.ui.d.aa");
        Constructor<?> stateCtor = stateCls.getDeclaredConstructor(iconBaseCls);
        stateCtor.setAccessible(true);
        Object state = stateCtor.newInstance(icon);
        if (night) iconStateDark = state;
        else iconStateLight = state;
        return state;
    }

    /** Transparent 128x128 bitmap with only the bold "HUD" text in the theme colour. */
    private static Object makeHudTextBitmap(int color) throws Exception {
        Bitmap bitmap = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setSubpixelText(true);
        paint.setTextSize(52f);
        float width = paint.measureText("HUD");
        float maxWidth = 102f;
        if (width > maxWidth) {
            paint.setTextSize(paint.getTextSize() * maxWidth / width);
        }
        Rect bounds = new Rect();
        paint.getTextBounds("HUD", 0, 3, bounds);
        float baseline = 64f - (bounds.top + bounds.bottom) / 2f;
        canvas.drawText("HUD", 64f, baseline, paint);

        Class<?> bridge = Class.forName("androidx.compose.ui.graphics.AndroidImageBitmap_androidKt");
        Method asImageBitmap = bridge.getMethod("asImageBitmap", Bitmap.class);
        return asImageBitmap.invoke(null, bitmap);
    }
}
