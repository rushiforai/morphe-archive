package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Icon;
import android.inputmethodservice.InputMethodService;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.accesspoint.GboardAccessPointContributionsRuntime;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardAccessPointCatalogBinding;

/** Puts our sticker panel behind the sticker button in Gboard's menu. */
public final class StickerAccessPoint {
    private static final String TOKEN = "viet_extras_stickers";

    private static GboardAccessPointCatalogBinding binding;
    private static Context lastContext;
    private static Object ours;
    private static Object googleStickers;

    private StickerAccessPoint() {
    }

    /** Needed before the first keyboard is on screen, since the buttons are registered earlier. */
    static void remember(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        lastContext = app == null ? context : app;
    }

    public static Object extendOrderCatalog(Context context, Object original)
            throws ReflectiveOperationException {
        remember(context);
        if (!(original instanceof Set<?>)) return original;
        Class<?> catalog = Class.forName("xaf", false, original.getClass().getClassLoader());
        if (!catalog.isInstance(original)) return original;
        List<String> tokens = new ArrayList<>();
        for (Object token : (Set<?>) original) {
            if (!(token instanceof String) || TOKEN.equals(token)) return original;
            tokens.add((String) token);
        }
        tokens.add(TOKEN);
        return method(catalog, "n", catalog, true, Collection.class).invoke(null, tokens);
    }

    /** Called for every button that Gboard adds to its toolbar and menu. */
    static Object replace(Object controller, Object descriptor)
            throws ReflectiveOperationException {
        Context context = lastContext;
        if (controller == null || descriptor == null || descriptor == ours || context == null
                || !KeyboardHost.has(context, ExtrasSettings.FEATURE_STICKERS)) {
            return descriptor;
        }
        resolve(controller);
        if (!isStickerButton(binding.token(descriptor))) return descriptor;
        ours = buildFor(controller, context, descriptor);
        return ours;
    }

    private static void resolve(Object controller) throws ReflectiveOperationException {
        if (binding == null) {
            binding = GboardAccessPointCatalogBinding.resolve(
                    controller.getClass().getClassLoader());
        }
    }

    private static boolean isStickerButton(String token) {
        return token != null && !TOKEN.equals(token) && token.contains("sticker");
    }

    /** A button that looks like Gboard's own but opens our panel, which links back to Google's. */
    private static Object buildFor(Object controller, Context context, Object stock)
            throws ReflectiveOperationException {
        Object built = build(controller, context, binding.token(stock),
                binding.label(stock, context), binding.iconResId(stock));
        googleStickers = stock;
        return built;
    }

    /** Safety net for buttons that were there before {@link #replace} could act. */
    static void takeOverStickerButton(Context context) {
        try {
            remember(context);
            Object controller = GboardAccessPointContributionsRuntime.activeController();
            if (controller == null) return;
            resolve(controller);
            Object stock = null;
            for (Object descriptor : binding.descriptors(controller)) {
                if (descriptor == ours) return;
                if (isStickerButton(binding.token(descriptor))) stock = descriptor;
            }
            // Gboard adds its button later if the field takes stickers, and replace() sees that.
            if (stock == null) return;
            ours = buildFor(controller, context, stock);
            method(controller.getClass(), "g", void.class, false, ours.getClass(), boolean.class)
                    .invoke(controller, ours, false);
        } catch (Throwable t) {
            Log.w(KeyboardHost.TAG, "Sticker button unavailable", t);
        }
    }

    static boolean hasGoogleStickers() {
        return googleStickers != null;
    }

    /** Gboard's own picture for stickers, or 0. */
    static int googleIcon() {
        try {
            return googleStickers == null ? 0 : binding.iconResId(googleStickers);
        } catch (ReflectiveOperationException e) {
            return 0;
        }
    }

    static void openGoogleStickers() {
        InputMethodService service = KeyboardHost.lastService();
        if (service != null && googleStickers != null) {
            binding.triggerDescriptor(service, googleStickers);
        }
    }

    private static Object build(Object controller, Context context, String token, String label,
            int iconResId) throws ReflectiveOperationException {
        ClassLoader loader = controller.getClass().getClassLoader();
        Class<?> descriptor = Class.forName("mvd", false, loader);
        Class<?> builderClass = Class.forName("muy", false, loader);
        Object builder = method(descriptor, "c", builderClass, true).invoke(null);
        method(builderClass, "l", void.class, false, String.class).invoke(builder, token);
        method(builderClass, "i", void.class, false, int.class).invoke(builder, iconResId);
        if (iconResId == 0) field(builderClass, "c", Icon.class).set(builder, icon(context));
        field(builderClass, "d", String.class).set(builder, label);
        method(builderClass, "q", void.class, false, Runnable.class).invoke(builder,
                (Runnable) () -> KeyboardHost.MAIN.post(() ->
                        KeyboardHost.attempt("sticker button", StickerPanel::openSoon)));
        return method(builderClass, "a", descriptor, false).invoke(builder);
    }

    /** White on transparent, so the toolbar's tint applies. */
    private static Icon icon(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.max(1, Math.round(24 * density));
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        bitmap.setDensity(context.getResources().getDisplayMetrics().densityDpi);
        Canvas canvas = new Canvas(bitmap);
        canvas.scale(size / 24f, size / 24f);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        paint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawRoundRect(new RectF(4, 4, 20, 20), 4.5f, 4.5f, paint);
        canvas.drawArc(new RectF(8, 8, 16, 16), 20, 140, false, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(9.2f, 9.8f, 1.2f, paint);
        canvas.drawCircle(14.8f, 9.8f, 1.2f, paint);
        return Icon.createWithBitmap(bitmap);
    }

    private static Method method(Class<?> owner, String name, Class<?> result, boolean isStatic,
            Class<?>... parameters) throws NoSuchMethodException {
        Method method = owner.getDeclaredMethod(name, parameters);
        if (method.getReturnType() != result
                || Modifier.isStatic(method.getModifiers()) != isStatic) {
            throw new NoSuchMethodException(owner.getName() + "." + name);
        }
        method.setAccessible(true);
        return method;
    }

    private static Field field(Class<?> owner, String name, Class<?> type)
            throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        if (field.getType() != type) throw new NoSuchFieldException(owner.getName() + "." + name);
        field.setAccessible(true);
        return field;
    }
}
