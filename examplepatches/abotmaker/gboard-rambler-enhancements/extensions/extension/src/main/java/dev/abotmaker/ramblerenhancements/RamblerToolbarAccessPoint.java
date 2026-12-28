package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Icon;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Registers a native, draggable "Rambler" Access Point inside Gboard's 4-dots toolbar drawer so
 * users can pin it onto Gboard's top suggestion strip and launch Rambler Enhancements in 1 tap.
 *
 * <p>Uses dynamically fingerprinted bindings from {@link RamblerDynamicConfig} (verified on Gboard
 * 18.5.4 and 18.8.0) and stacks safely alongside GboardWu's own Access Point contributions.</p>
 */
public final class RamblerToolbarAccessPoint {
    private static final String TAG = "RamblerEnhancements";
    public static final String TOKEN = "rambler_enhancements";
    public static final String LABEL = "Rambler";
    public static final String QUICK_ACTIONS_TOKEN = "rambler_quick_actions";
    public static final String QUICK_ACTIONS_LABEL = "Quick Actions";
    /** Gboard's own buttons that make room first, because the emoji key leads to them too. */
    private static final String[] MAKE_ROOM_TOKENS = {"gif_search", "sticker"};
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final Map<Object, WeakReference<Context>> CONTROLLERS =
            Collections.synchronizedMap(new WeakHashMap<Object, WeakReference<Context>>());
    /** What the visible toolbar looked like the last time Gboard drew it. */
    private static final Map<Object, Shown> SHOWN =
            Collections.synchronizedMap(new WeakHashMap<Object, Shown>());
    private static volatile Handles cachedHandles;
    private static volatile ClassLoader cachedCopyLoader;
    private static volatile Method cachedCopyMethod;

    private RamblerToolbarAccessPoint() {
    }

    static void clearCacheForTesting() {
        cachedHandles = null;
        cachedCopyLoader = null;
        cachedCopyMethod = null;
        CONTROLLERS.clear();
        SHOWN.clear();
    }

    enum QuickActionsSpot {
        /** On the visible toolbar, or about to be the next time the keyboard opens. */
        ON_TOOLBAR,
        /** Only in the four-dots menu; {@link #addQuickActionsToToolbar} can move it. */
        IN_MENU,
        /** The keyboard is not running, or this Gboard's toolbar could not be read. */
        UNKNOWN
    }

    private static final class Shown {
        /** How many buttons fit, or -1 until the toolbar was on screen once. */
        int count = -1;
        /** Weak, because Gboard's own objects can lead back to the map's key. */
        WeakReference<Object> quickActions = new WeakReference<Object>(null);
    }

    private static Shown shownFor(Object controller) {
        synchronized (SHOWN) {
            Shown shown = SHOWN.get(controller);
            if (shown == null) {
                shown = new Shown();
                SHOWN.put(controller, shown);
            }
            return shown;
        }
    }

    public static Object includeOrderCatalog(Context context, Object original) {
        try {
            if (context == null || !(original instanceof Collection<?> collection)) {
                return original;
            }
            boolean ramblerEnabled = RamblerEnhancementsSettings.readToolbarButtonEnabled(context);
            boolean quickEnabled = RamblerEnhancementsSettings.readPostActionChipsEnabled(context);
            if (!ramblerEnabled && !quickEnabled) {
                return original;
            }
            List<String> values = collectUniqueStrings(collection);
            int beforeSize = values.size();
            if (ramblerEnabled) {
                values = appendToken(values, TOKEN);
            }
            if (quickEnabled) {
                values = appendToken(values, QUICK_ACTIONS_TOKEN);
            }
            if (values.size() == beforeSize) {
                return original;
            }
            ClassLoader loader = original.getClass().getClassLoader();
            if (loader == null) {
                loader = context.getClassLoader();
            }
            Method copyMethod = resolveCatalogCopyMethod(loader);
            if (copyMethod == null) {
                return original;
            }
            Object expanded = copyMethod.invoke(null, values);
            return expanded != null ? expanded : original;
        } catch (Throwable err) {
            logWarningSafely("Failed to include Rambler toolbar access point in catalog", err);
            return original;
        }
    }

    public static void afterControllerCreated(Object controller, Context context) {
        if (controller == null || context == null) {
            return;
        }
        try {
            Context appContext = context.getApplicationContext();
            Context safeContext = appContext != null ? appContext : context;
            CONTROLLERS.put(controller, new WeakReference<Context>(safeContext));
            applyToController(controller, safeContext, false);
        } catch (Throwable err) {
            logWarningSafely("Failed to register Rambler toolbar access point", err);
        }
    }

    /**
     * Called each time Gboard draws the toolbar.
     *
     * @param visibleCount how many buttons fit before the four-dots menu takes over
     */
    public static void onToolbarShown(Object controller, int visibleCount) {
        try {
            WeakReference<Context> ref = controller == null ? null : CONTROLLERS.get(controller);
            Context context = ref == null ? null : ref.get();
            if (context == null) {
                return;
            }
            shownFor(controller).count = visibleCount;
            if (visibleCount > 0
                    && RamblerEnhancementsSettings.isQuickActionsPlacementPending(context)
                    && RamblerEnhancementsSettings.readPostActionChipsEnabled(context)) {
                // Gboard is in the middle of drawing the old order.
                MAIN_HANDLER.post(() -> placeQuickActions(controller, context, false));
            }
        } catch (Throwable err) {
            logWarningSafely("Failed to read the visible toolbar", err);
        }
    }

    private static boolean isQuickActionsVisible(Handles handles, Object controller)
            throws Throwable {
        Shown shown = shownFor(controller);
        Object quickActions = shown.quickActions.get();
        if (quickActions == null
                || !(handles.placement.buttons.invoke(controller) instanceof List<?> buttons)) {
            return false;
        }
        for (int i = 0; i < shown.count && i < buttons.size(); i++) {
            if (buttons.get(i) == quickActions) {
                return true;
            }
        }
        return false;
    }

    /** The first of these buttons that is on the visible toolbar, or null. */
    private static String findVisible(Handles handles, Object controller, String... tokens)
            throws Throwable {
        if (!(handles.placement.buttons.invoke(controller) instanceof List<?> buttons)) {
            return null;
        }
        int count = Math.min(shownFor(controller).count, buttons.size());
        for (String token : tokens) {
            for (int i = 0; i < count; i++) {
                if (hasToken(buttons.get(i), token)) {
                    return token;
                }
            }
        }
        return null;
    }

    private static boolean hasToken(Object button, String token) throws IllegalAccessException {
        for (Field field : button.getClass().getDeclaredFields()) {
            if (field.getType() == String.class && !Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                if (token.equals(field.get(button))) {
                    return true;
                }
            }
        }
        return false;
    }

    static QuickActionsSpot readQuickActionsSpot(Context context) {
        QuickActionsSpot result = QuickActionsSpot.UNKNOWN;
        if (!RamblerEnhancementsSettings.readPostActionChipsEnabled(context)) {
            return result;
        }
        for (Object controller : controllers()) {
            try {
                Handles handles = resolveHandles(controller.getClass().getClassLoader());
                if (handles == null || handles.placement == null) {
                    continue;
                }
                Shown shown = shownFor(controller);
                if (isQuickActionsVisible(handles, controller)
                        || (shown.count < 0
                                && RamblerEnhancementsSettings.isQuickActionsPlacementPending(context)
                                && !handles.isOrderCustomized(controller))) {
                    return QuickActionsSpot.ON_TOOLBAR;
                }
                if (shown.count >= 0) {
                    result = QuickActionsSpot.IN_MENU;
                }
            } catch (Throwable err) {
                logWarningSafely("Failed to look up the Quick Actions button", err);
            }
        }
        return result;
    }

    /** The user asked for it, so this also changes a toolbar they arranged themselves. */
    static boolean addQuickActionsToToolbar(Context context) {
        boolean added = false;
        for (Object controller : controllers()) {
            added |= placeQuickActions(controller, context, true);
        }
        return added;
    }

    /**
     * Puts the button in the last visible spot, the same way Gboard does when it is dragged there.
     * Happens by itself only once, and never on a toolbar the user arranged.
     */
    private static boolean placeQuickActions(Object controller, Context context, boolean asked) {
        try {
            Handles handles = resolveHandles(controller.getClass().getClassLoader());
            if (handles == null || handles.placement == null) {
                return false;
            }
            Shown shown = shownFor(controller);
            boolean arranged = handles.isOrderCustomized(controller);
            if (!asked) {
                if (!RamblerEnhancementsSettings.isQuickActionsPlacementPending(context)) {
                    return false;
                }
                if (isQuickActionsVisible(handles, controller) || arranged) {
                    RamblerEnhancementsSettings.finishQuickActionsPlacement(context);
                    return false;
                }
            }
            if (shown.count < 0 || (shown.count == 0 && !asked)) {
                return false;
            }
            int spot = Math.max(0, shown.count - 1);
            if (!arranged) {
                // The last button is the one that has to go, and by default that is the clipboard.
                String makesRoom = findVisible(handles, controller, MAKE_ROOM_TOKENS);
                if (makesRoom != null) {
                    handles.placement.place.invoke(controller, makesRoom, spot, Boolean.FALSE);
                }
            } else if (handles.placement.storeCount != null) {
                // Dragging buttons off makes the toolbar shorter. Use the free space before moving
                // another button to the menu; Gboard ignores the extra spot if there is none.
                handles.placement.storeCount.invoke(
                        handles.controllerOrderHelperField.get(controller), shown.count + 1);
                shown.count = Math.max(1, shown.count);
            }
            handles.placement.place.invoke(controller, QUICK_ACTIONS_TOKEN, spot, Boolean.FALSE);
            RamblerEnhancementsSettings.finishQuickActionsPlacement(context);
            handles.placement.refresh.invoke(controller);
            return isQuickActionsVisible(handles, controller);
        } catch (Throwable err) {
            // Do not try again on every keyboard opening.
            RamblerEnhancementsSettings.finishQuickActionsPlacement(context);
            logWarningSafely("Failed to put Quick Actions on the toolbar", err);
            return false;
        }
    }

    private static List<Object> controllers() {
        synchronized (CONTROLLERS) {
            return new ArrayList<Object>(CONTROLLERS.keySet());
        }
    }

    public static void refreshRegisteredControllers(Context fallbackContext) {
        List<Map.Entry<Object, WeakReference<Context>>> snapshot;
        synchronized (CONTROLLERS) {
            snapshot = new ArrayList<Map.Entry<Object, WeakReference<Context>>>(
                    CONTROLLERS.entrySet());
        }
        for (Map.Entry<Object, WeakReference<Context>> entry : snapshot) {
            Object controller = entry.getKey();
            Context ctx = entry.getValue() == null ? null : entry.getValue().get();
            if (ctx == null) {
                ctx = fallbackContext;
            }
            if (controller == null || ctx == null) {
                continue;
            }
            try {
                applyToController(controller, ctx, true);
                if (RamblerEnhancementsSettings.readPostActionChipsEnabled(ctx)) {
                    placeQuickActions(controller, ctx, false);
                }
            } catch (Throwable ignored) {
                // Next keyboard session / controller creation will sync.
            }
        }
    }

    /** @param live the toolbar already exists, so changes must reach it now */
    private static void applyToController(Object controller, Context context, boolean live)
            throws Throwable {
        ClassLoader loader = controller.getClass().getClassLoader();
        if (loader == null) {
            loader = context.getClassLoader();
        }
        Handles handles = resolveHandles(loader);
        if (handles == null || !handles.controllerClass.isInstance(controller)) {
            return;
        }

        boolean ramblerEnabled = RamblerEnhancementsSettings.readToolbarButtonEnabled(context);
        boolean quickEnabled = RamblerEnhancementsSettings.readPostActionChipsEnabled(context);
        Object orderHelper = handles.controllerOrderHelperField.get(controller);
        if (orderHelper != null) {
            boolean added = syncOrderHelperCatalog(
                    handles, orderHelper, ramblerEnabled, quickEnabled);
            if (live && added && handles.placement != null && handles.placement.reload != null) {
                // Brings a button that was switched off back to where the user had it.
                handles.placement.reload.invoke(orderHelper);
            }
        }
        if (live && handles.placement != null && handles.placement.remove != null
                && !(ramblerEnabled && quickEnabled)) {
            if (!ramblerEnabled) {
                handles.placement.remove.invoke(controller, TOKEN);
            }
            if (!quickEnabled) {
                handles.placement.remove.invoke(controller, QUICK_ACTIONS_TOKEN);
            }
            handles.placement.refresh.invoke(controller);
        }
        if (ramblerEnabled) {
            Object descriptor = buildDescriptor(
                    handles,
                    TOKEN,
                    LABEL,
                    createRamblerToolbarIcon(context),
                    new OpenRamblerAction(context));
            handles.controllerRegisterMethod.invoke(controller, descriptor, Boolean.FALSE);
        }
        if (quickEnabled) {
            Object descriptor = buildDescriptor(
                    handles,
                    QUICK_ACTIONS_TOKEN,
                    resolveQuickActionsLabel(context),
                    createQuickActionsToolbarIcon(context),
                    new ToggleQuickActionsAction(context));
            // First, because registering can draw the toolbar right away.
            shownFor(controller).quickActions = new WeakReference<Object>(descriptor);
            handles.controllerRegisterMethod.invoke(controller, descriptor, Boolean.FALSE);
        }
    }

    private static Object buildDescriptor(
            Handles handles,
            String token,
            String label,
            Icon icon,
            Runnable action) throws Throwable {
        Object builder = handles.descriptorBuilderFactory.invoke(null);
        handles.builderTokenMethod.invoke(builder, token);
        if (icon != null) {
            handles.builderIconField.set(builder, icon);
        }
        handles.builderLabelField.set(builder, label);
        handles.builderRunnableMethod.invoke(builder, action);
        return handles.builderBuildMethod.invoke(builder);
    }

    private static String resolveQuickActionsLabel(Context context) {
        try {
            String localized = RamblerText.get(context, R.string.rambler_pd_chips_toolbar_label);
            if (localized != null && !localized.trim().isEmpty()) {
                return localized.trim();
            }
        } catch (Throwable ignored) {
            // Fall back to default English label.
        }
        return QUICK_ACTIONS_LABEL;
    }

    /** @return true if a button that was missing from the catalog is now in it */
    private static boolean syncOrderHelperCatalog(
            Handles handles,
            Object orderHelper,
            boolean ramblerPresent,
            boolean quickPresent) throws Throwable {
        Object original = handles.orderHelperCatalogField.get(orderHelper);
        if (!(original instanceof Collection<?> collection)) {
            return false;
        }
        boolean hasRambler = collection.contains(TOKEN);
        boolean hasQuick = collection.contains(QUICK_ACTIONS_TOKEN);
        if (hasRambler == ramblerPresent && hasQuick == quickPresent) {
            return false;
        }
        List<String> updated = collectUniqueStrings(collection);
        updated = ramblerPresent
                ? appendToken(updated, TOKEN)
                : removeToken(updated, TOKEN);
        updated = quickPresent
                ? appendToken(updated, QUICK_ACTIONS_TOKEN)
                : removeToken(updated, QUICK_ACTIONS_TOKEN);
        Object replacement = handles.immutableSetCopyMethod.invoke(null, updated);
        if (!(replacement instanceof Set<?>)) {
            return false;
        }
        handles.orderHelperCatalogField.set(orderHelper, replacement);
        return (ramblerPresent && !hasRambler) || (quickPresent && !hasQuick);
    }

    private static List<String> collectUniqueStrings(Collection<?> original) {
        List<String> result = new ArrayList<String>();
        if (original != null) {
            for (Object value : original) {
                if (value instanceof String str && !result.contains(str)) {
                    result.add(str);
                }
            }
        }
        return result;
    }

    static List<String> appendToken(Collection<?> original) {
        return appendToken(original, TOKEN);
    }

    static List<String> appendToken(Collection<?> original, String token) {
        List<String> result = collectUniqueStrings(original);
        if (token != null && !token.isEmpty() && !result.contains(token)) {
            result.add(token);
        }
        return result;
    }

    static List<String> removeToken(Collection<?> original) {
        return removeToken(original, TOKEN);
    }

    static List<String> removeToken(Collection<?> original, String token) {
        List<String> result = new ArrayList<String>();
        if (original != null) {
            for (Object value : original) {
                if (value instanceof String str
                        && !str.equals(token)
                        && !result.contains(str)) {
                    result.add(str);
                }
            }
        }
        return result;
    }

    /**
     * Draws a crisp 24dp monochrome waveform + Rambler sparkle icon in pure white so Gboard's
     * toolbar ImageView tints it automatically for Light, Dark, and Material You themes.
     */
    static Icon createRamblerToolbarIcon(Context context) {
        try {
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            float density = dm.density > 0f ? dm.density : 2.0f;
            int sizePx = Math.max(24, Math.round(24f * density));
            Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            bitmap.setDensity(dm.densityDpi);

            Canvas canvas = new Canvas(bitmap);
            float scale = sizePx / 24.0f;

            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.FILL);

            // 5 rounded voice-waveform bars balanced nicely inside 24x24dp optical grid
            float barWidth = 2.05f * scale;
            float radius = barWidth * 0.5f;
            float centerY = 13.0f * scale;
            float[] xs = {4.3f, 7.75f, 11.2f, 14.65f, 18.1f};
            float[] heights = {5.2f, 10.6f, 14.6f, 8.6f, 4.8f};
            RectF rect = new RectF();
            for (int i = 0; i < xs.length; i++) {
                float cx = xs[i] * scale;
                float halfH = (heights[i] * 0.5f) * scale;
                rect.set(cx - radius, centerY - halfH, cx + radius, centerY + halfH);
                canvas.drawRoundRect(rect, radius, radius, paint);
            }

            // Crisp 4-point Rambler AI sparkle in top-right corner
            float sx = 18.4f * scale;
            float sy = 5.4f * scale;
            float outerR = 3.3f * scale;
            float innerR = 1.05f * scale;
            Path star = new Path();
            star.moveTo(sx, sy - outerR);
            star.lineTo(sx + innerR, sy - innerR);
            star.lineTo(sx + outerR, sy);
            star.lineTo(sx + innerR, sy + innerR);
            star.lineTo(sx, sy + outerR);
            star.lineTo(sx - innerR, sy + innerR);
            star.lineTo(sx - outerR, sy);
            star.lineTo(sx - innerR, sy - innerR);
            star.close();
            canvas.drawPath(star, paint);

            return Icon.createWithBitmap(bitmap);
        } catch (Throwable err) {
            logWarningSafely("Failed to render Rambler toolbar icon", err);
            return null;
        }
    }

    /**
     * Draws a crisp 24dp monochrome sparkle cluster in pure white so Gboard's toolbar ImageView
     * tints it automatically for Light, Dark, Material You, and custom zip themes.
     */
    static Icon createQuickActionsToolbarIcon(Context context) {
        try {
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            float density = dm.density > 0f ? dm.density : 2.0f;
            int sizePx = Math.max(24, Math.round(24f * density));
            Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            bitmap.setDensity(dm.densityDpi);

            Canvas canvas = new Canvas(bitmap);
            float scale = sizePx / 24.0f;

            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.FILL);

            // Primary 4-point AI sparkle + two smaller accent sparkles balanced on 24x24dp grid
            drawFourPointStar(canvas, paint, 10.2f * scale, 12.6f * scale, 6.8f * scale, 2.05f * scale);
            drawFourPointStar(canvas, paint, 18.2f * scale, 6.6f * scale, 3.3f * scale, 1.0f * scale);
            drawFourPointStar(canvas, paint, 18.5f * scale, 17.5f * scale, 2.15f * scale, 0.7f * scale);

            return Icon.createWithBitmap(bitmap);
        } catch (Throwable err) {
            logWarningSafely("Failed to render Quick Actions toolbar icon", err);
            return null;
        }
    }

    private static void drawFourPointStar(
            Canvas canvas, Paint paint, float cx, float cy, float outerR, float innerR) {
        Path star = new Path();
        star.moveTo(cx, cy - outerR);
        star.lineTo(cx + innerR, cy - innerR);
        star.lineTo(cx + outerR, cy);
        star.lineTo(cx + innerR, cy + innerR);
        star.lineTo(cx, cy + outerR);
        star.lineTo(cx - innerR, cy + innerR);
        star.lineTo(cx - outerR, cy);
        star.lineTo(cx - innerR, cy - innerR);
        star.close();
        canvas.drawPath(star, paint);
    }

    static Intent buildLaunchIntent(Context context) {
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return intent;
    }

    private static final class ToggleQuickActionsAction implements Runnable {
        private final WeakReference<Context> contextRef;

        ToggleQuickActionsAction(Context context) {
            this.contextRef = new WeakReference<Context>(context);
        }

        @Override
        public void run() {
            try {
                final Context context = contextRef.get();
                if (context == null) {
                    return;
                }
                Runnable toggle = () -> RamblerPostDictationByok.toggleFromToolbar(context);
                if (Looper.myLooper() == Looper.getMainLooper()) {
                    toggle.run();
                } else {
                    MAIN_HANDLER.post(toggle);
                }
            } catch (Throwable err) {
                logWarningSafely("Failed to toggle Quick Actions from toolbar", err);
            }
        }
    }

    private static final class OpenRamblerAction implements Runnable {
        private final WeakReference<Context> contextRef;

        OpenRamblerAction(Context context) {
            this.contextRef = new WeakReference<Context>(context);
        }

        @Override
        public void run() {
            try {
                Context context = contextRef.get();
                if (context == null) {
                    return;
                }
                context.startActivity(buildLaunchIntent(context));
            } catch (Throwable err) {
                logWarningSafely("Failed to launch Rambler Enhancements from toolbar", err);
            }
        }
    }

    private static Method resolveCatalogCopyMethod(ClassLoader loader) {
        if (loader == null) {
            return null;
        }
        Method current = cachedCopyMethod;
        if (current != null && cachedCopyLoader == loader) {
            return current;
        }
        synchronized (RamblerToolbarAccessPoint.class) {
            current = cachedCopyMethod;
            if (current != null && cachedCopyLoader == loader) {
                return current;
            }
            try {
                Class<?> setClass = Class.forName(
                        RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS, false, loader);
                Method copy = setClass.getDeclaredMethod(
                        RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD, Collection.class);
                if (!Modifier.isStatic(copy.getModifiers()) || copy.getReturnType() != setClass) {
                    return null;
                }
                copy.setAccessible(true);
                cachedCopyLoader = loader;
                cachedCopyMethod = copy;
                return copy;
            } catch (Throwable err) {
                logWarningSafely("Failed to resolve ImmutableSet copy method", err);
                return null;
            }
        }
    }

    private static Handles resolveHandles(ClassLoader loader) {
        if (loader == null) {
            return null;
        }
        Handles current = cachedHandles;
        if (current != null && current.loader == loader) {
            return current;
        }
        synchronized (RamblerToolbarAccessPoint.class) {
            current = cachedHandles;
            if (current != null && current.loader == loader) {
                return current;
            }
            try {
                Handles resolved = Handles.resolve(loader);
                cachedHandles = resolved;
                return resolved;
            } catch (Throwable err) {
                logWarningSafely("Failed to resolve Gboard Access Point handles", err);
                return null;
            }
        }
    }

    /** Moving buttons on the visible toolbar. Missing when this Gboard's toolbar is unfamiliar. */
    private static final class Placement {
        final Method place;
        final Method refresh;
        final Method buttons;
        final Method remove;
        final Method reload;
        final Method storeCount;
        final Field orderField;
        final Method customized;

        private Placement(Class<?> controllerClass, Class<?> orderHelperClass, ClassLoader loader)
                throws Throwable {
            place = method(controllerClass, RamblerDynamicConfig.AP_CONTROLLER_PLACE_METHOD,
                    String.class, int.class, boolean.class);
            refresh = method(controllerClass, RamblerDynamicConfig.AP_CONTROLLER_REFRESH_METHOD);
            buttons = method(controllerClass, RamblerDynamicConfig.AP_CONTROLLER_BUTTONS_METHOD);
            remove = RamblerDynamicConfig.AP_CONTROLLER_REMOVE_METHOD.isEmpty()
                    ? null
                    : method(controllerClass, RamblerDynamicConfig.AP_CONTROLLER_REMOVE_METHOD,
                            String.class);
            reload = RamblerDynamicConfig.AP_ORDER_HELPER_RELOAD_METHOD.isEmpty()
                    ? null
                    : method(orderHelperClass, RamblerDynamicConfig.AP_ORDER_HELPER_RELOAD_METHOD);
            storeCount = RamblerDynamicConfig.AP_ORDER_HELPER_STORE_COUNT_METHOD.isEmpty()
                    ? null
                    : method(orderHelperClass,
                            RamblerDynamicConfig.AP_ORDER_HELPER_STORE_COUNT_METHOD, int.class);
            orderField = Handles.findField(
                    orderHelperClass, RamblerDynamicConfig.AP_ORDER_HELPER_ORDER_FIELD);
            customized = method(
                    Class.forName(RamblerDynamicConfig.AP_ORDER_CLASS, false, loader),
                    RamblerDynamicConfig.AP_ORDER_CUSTOMIZED_METHOD);
        }

        private static Method method(Class<?> owner, String name, Class<?>... params)
                throws NoSuchMethodException {
            Method method = owner.getDeclaredMethod(name, params);
            method.setAccessible(true);
            return method;
        }

        static Placement resolveOrNull(
                Class<?> controllerClass, Class<?> orderHelperClass, ClassLoader loader) {
            if (RamblerDynamicConfig.AP_CONTROLLER_PLACE_METHOD.isEmpty()) {
                return null;
            }
            try {
                return new Placement(controllerClass, orderHelperClass, loader);
            } catch (Throwable err) {
                logWarningSafely("Toolbar buttons will stay in the 4-dots menu", err);
                return null;
            }
        }
    }

    private static final class Handles {
        final ClassLoader loader;
        final Class<?> controllerClass;
        final Field controllerOrderHelperField;
        final Field orderHelperCatalogField;
        final Method immutableSetCopyMethod;
        final Method descriptorBuilderFactory;
        final Method builderTokenMethod;
        final Method builderRunnableMethod;
        final Method builderBuildMethod;
        final Field builderIconField;
        final Field builderLabelField;
        final Method controllerRegisterMethod;
        final Placement placement;

        Handles(
                ClassLoader loader,
                Class<?> controllerClass,
                Field controllerOrderHelperField,
                Field orderHelperCatalogField,
                Method immutableSetCopyMethod,
                Method descriptorBuilderFactory,
                Method builderTokenMethod,
                Method builderRunnableMethod,
                Method builderBuildMethod,
                Field builderIconField,
                Field builderLabelField,
                Method controllerRegisterMethod,
                Placement placement) {
            this.loader = loader;
            this.controllerClass = controllerClass;
            this.controllerOrderHelperField = controllerOrderHelperField;
            this.orderHelperCatalogField = orderHelperCatalogField;
            this.immutableSetCopyMethod = immutableSetCopyMethod;
            this.descriptorBuilderFactory = descriptorBuilderFactory;
            this.builderTokenMethod = builderTokenMethod;
            this.builderRunnableMethod = builderRunnableMethod;
            this.builderBuildMethod = builderBuildMethod;
            this.builderIconField = builderIconField;
            this.builderLabelField = builderLabelField;
            this.controllerRegisterMethod = controllerRegisterMethod;
            this.placement = placement;
        }

        /** True once buttons were dragged around; false while Gboard picks the order. */
        boolean isOrderCustomized(Object controller) throws Throwable {
            Object orderHelper = controllerOrderHelperField.get(controller);
            Object order = orderHelper == null ? null : placement.orderField.get(orderHelper);
            return order == null || Boolean.TRUE.equals(placement.customized.invoke(order));
        }

        static Handles resolve(ClassLoader loader) throws Throwable {
            Class<?> controllerClass = Class.forName(
                    RamblerDynamicConfig.AP_CONTROLLER_CLASS, false, loader);
            Class<?> orderHelperClass = Class.forName(
                    RamblerDynamicConfig.AP_ORDER_HELPER_CLASS, false, loader);
            Class<?> immutableSetClass = Class.forName(
                    RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS, false, loader);
            Class<?> descriptorClass = Class.forName(
                    RamblerDynamicConfig.AP_DESCRIPTOR_CLASS, false, loader);
            Class<?> builderBaseClass = Class.forName(
                    RamblerDynamicConfig.AP_BUILDER_BASE_CLASS, false, loader);
            Class<?> builderConcreteClass = Class.forName(
                    RamblerDynamicConfig.AP_BUILDER_CONCRETE_CLASS, false, loader);

            Field controllerOrderHelperField = findField(
                    controllerClass, RamblerDynamicConfig.AP_CONTROLLER_ORDER_HELPER_FIELD);
            Field orderHelperCatalogField = findField(
                    orderHelperClass, RamblerDynamicConfig.AP_ORDER_HELPER_CATALOG_FIELD);
            Method immutableSetCopyMethod = immutableSetClass.getDeclaredMethod(
                    RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD, Collection.class);
            Method descriptorBuilderFactory = descriptorClass.getDeclaredMethod(
                    RamblerDynamicConfig.AP_DESCRIPTOR_BUILDER_FACTORY_METHOD);
            Method builderTokenMethod = findMethod(
                    builderConcreteClass,
                    builderBaseClass,
                    RamblerDynamicConfig.AP_BUILDER_TOKEN_METHOD,
                    String.class);
            Method builderRunnableMethod = findMethod(
                    builderBaseClass,
                    builderConcreteClass,
                    RamblerDynamicConfig.AP_BUILDER_RUNNABLE_METHOD,
                    Runnable.class);
            Method builderBuildMethod = findMethod(
                    builderBaseClass,
                    builderConcreteClass,
                    RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD);
            Field builderIconField = findField(
                    builderConcreteClass, RamblerDynamicConfig.AP_BUILDER_ICON_FIELD);
            Field builderLabelField = findField(
                    builderConcreteClass, RamblerDynamicConfig.AP_BUILDER_LABEL_FIELD);
            Method controllerRegisterMethod = controllerClass.getDeclaredMethod(
                    RamblerDynamicConfig.AP_CONTROLLER_REGISTER_METHOD,
                    descriptorClass,
                    boolean.class);

            immutableSetCopyMethod.setAccessible(true);
            descriptorBuilderFactory.setAccessible(true);
            controllerRegisterMethod.setAccessible(true);

            return new Handles(
                    loader,
                    controllerClass,
                    controllerOrderHelperField,
                    orderHelperCatalogField,
                    immutableSetCopyMethod,
                    descriptorBuilderFactory,
                    builderTokenMethod,
                    builderRunnableMethod,
                    builderBuildMethod,
                    builderIconField,
                    builderLabelField,
                    controllerRegisterMethod,
                    Placement.resolveOrNull(controllerClass, orderHelperClass, loader));
        }

        private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
            Class<?> cursor = cls;
            while (cursor != null && cursor != Object.class) {
                try {
                    Field f = cursor.getDeclaredField(name);
                    f.setAccessible(true);
                    return f;
                } catch (NoSuchFieldException ignored) {
                    cursor = cursor.getSuperclass();
                }
            }
            throw new NoSuchFieldException(cls.getName() + "." + name);
        }

        private static Method findMethod(
                Class<?> primary, Class<?> secondary, String name, Class<?>... params)
                throws NoSuchMethodException {
            for (Class<?> owner : new Class<?>[]{primary, secondary}) {
                Class<?> cursor = owner;
                while (cursor != null && cursor != Object.class) {
                    try {
                        Method m = cursor.getDeclaredMethod(name, params);
                        if (!Modifier.isAbstract(m.getModifiers())) {
                            m.setAccessible(true);
                            return m;
                        }
                    } catch (NoSuchMethodException ignored) {
                        // Walk superclass.
                    }
                    cursor = cursor.getSuperclass();
                }
            }
            throw new NoSuchMethodException(primary.getName() + "." + name);
        }
    }

    private static void logWarningSafely(String message, Throwable err) {
        try {
            RamblerLog.w(TAG, message, err);
        } catch (Throwable ignored) {
            // Never propagate logging failures on Gboard's hot toolbar path.
        }
    }
}
