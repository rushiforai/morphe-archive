package app.ra1nify.f4t.extension.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/** Autofill tool item registration and click dispatch. */
public final class AutofillButton {

    private static final String TAG = "F4TAutofillToolbar";
    private static final String KEY_BUTTON_ENABLED = "autofill_button_enabled";
    private static final int AUTOFILL_TOOL_ID = 9999;
    private static final long DEFAULT_TOOLS_CACHE_TTL_MS = 2000L;

    private static WeakReference<InputMethodService> activeIme;
    private static final Set<View> layoutBound =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static volatile boolean defaultToolsCacheValue = true;
    private static volatile long defaultToolsCacheAt;

    private AutofillButton() {
    }

    static boolean isEnabled() {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs == null) return false;
        try {
            return prefs.getBoolean(KEY_BUTTON_ENABLED, true);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void setEnabled(boolean enabled) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putBoolean(KEY_BUTTON_ENABLED, enabled).apply();
    }

    /** Called from the patched IME service onCreateInputView. */
    public static void captureIme(Object imeObject) {
        if (imeObject instanceof InputMethodService) {
            activeIme = new WeakReference<>((InputMethodService) imeObject);
        }
    }

    static InputMethodService activeIme() {
        return activeIme != null ? activeIme.get() : null;
    }

    private static Context appContext() {
        return KeyboardEntry.context();
    }

    // ---- ToolStateManager transform (List, List) -> Pair ----

    public static Object[] prepareTransform(Object list1Object, Object list2Object, String itemClassName) {
        List<Object> list1 = asObjectList(list1Object);
        List<Object> list2 = asObjectList(list2Object);
        Object[] result = {list1Object, list2Object};
        if (list1 == null) return result;
        Context context = appContext();
        boolean enabled = context != null && isEnabled();
        try {
            if (!enabled) {
                List<Object> filtered1 = filterOutAutofill(list1);
                if (filtered1.size() != list1.size()) result[0] = filtered1;
                if (list2 != null) {
                    List<Object> filtered2 = filterOutAutofill(list2);
                    if (filtered2.size() != list2.size()) result[1] = filtered2;
                }
                return result;
            }
            Class<?> itemClass = loadHostClass(itemClassName);
            if (itemClass == null) return result;
            Object item = createAutofillToolItem(itemClass);
            if (item == null) return result;
            if (!containsAutofill(list1)) {
                List<Object> copy = new ArrayList<>(list1);
                copy.add(item);
                result[0] = copy;
            }
            if (list2 != null && !containsAutofill(list2) && isDefaultToolsState(context)) {
                List<Object> copy = new ArrayList<>(list2);
                copy.add(copy.isEmpty() ? 0 : Math.min(1, copy.size()), item);
                result[1] = copy;
            }
        } catch (Throwable t) {
            Log.w(TAG, "prepareTransform failed", t);
        }
        return result;
    }

    // ---- ToolCatalog create (Context) -> catalog ----

    public static Object fixCatalog(Object catalogObject, Object contextObject, String itemClassName) {
        if (catalogObject == null) return null;
        try {
            Context context = contextObject instanceof Context
                    ? (Context) contextObject : appContext();
            boolean enabled = context != null && isEnabled();
            Class<?> catalogClass = catalogObject.getClass();
            Field toolsField = firstFieldOfType(catalogClass, List.class);
            if (toolsField == null) return catalogObject;
            toolsField.setAccessible(true);
            Object toolsValue = toolsField.get(catalogObject);
            List<Object> tools = asObjectList(toolsValue);
            if (tools == null) return catalogObject;

            List<Object> newTools = null;
            if (!enabled) {
                List<Object> filtered = filterOutAutofill(tools);
                if (filtered.size() != tools.size()) newTools = filtered;
            } else if (!containsAutofill(tools)) {
                Class<?> itemClass = loadHostClass(itemClassName);
                Object item = itemClass != null ? createAutofillToolItem(itemClass) : null;
                if (item != null) {
                    newTools = new ArrayList<>(tools);
                    newTools.add(item);
                }
            }
            if (newTools == null) return catalogObject;

            Constructor<?> ctor = null;
            for (Constructor<?> candidate : catalogClass.getDeclaredConstructors()) {
                Class<?>[] params = candidate.getParameterTypes();
                if (params.length == 4 && List.class.isAssignableFrom(params[1])) {
                    ctor = candidate;
                    break;
                }
            }
            if (ctor != null) {
                ctor.setAccessible(true);
                Field[] fields = catalogClass.getDeclaredFields();
                for (Field field : fields) field.setAccessible(true);
                if (fields.length >= 4) {
                    return ctor.newInstance(fields[0].get(catalogObject), newTools,
                            fields[2].get(catalogObject), fields[3].get(catalogObject));
                }
            }
            toolsField.set(catalogObject, newTools);
        } catch (Throwable t) {
            Log.w(TAG, "fixCatalog failed", t);
        }
        return catalogObject;
    }

    /**
     * In-place toolbox list transform for pre-return injection points that are also on
     * fall-through paths: mutating the host ArrayList keeps every register type intact,
     * unlike a returned replacement list which would widen the register to List.
     */
    public static void transformToolboxInPlace(Object listObject, Object viewObject) {
        List<Object> list = asObjectList(listObject);
        if (list == null) return;
        try {
            Object result = transformToolbox(listObject, viewObject);
            if (result != listObject && result instanceof List && listObject instanceof List) {
                List<Object> replacement = asObjectList(result);
                if (replacement != null) {
                    try {
                        @SuppressWarnings("unchecked")
                        List<Object> mutable = (List<Object>) listObject;
                        mutable.clear();
                        mutable.addAll(replacement);
                    } catch (Throwable ignored) {
                        // Unmodifiable list: leave the host list untouched.
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "transformToolboxInPlace failed", t);
        }
    }

    // ---- ToolBoxView.getBoxData() -> List ----

    public static Object transformToolbox(Object listObject, Object viewObject) {
        List<Object> list = asObjectList(listObject);
        if (list == null) return listObject;
        View toolBoxView = viewObject instanceof View ? (View) viewObject : null;
        Context context = toolBoxView != null ? toolBoxView.getContext() : appContext();
        boolean enabled = context != null && isEnabled();
        Object result = listObject;
        try {
            if (!enabled) {
                List<Object> filtered = filterOutAutofillByTitle(list);
                if (filtered.size() != list.size()) result = filtered;
            } else {
                if (!containsAutofillByTitle(list)) {
                    Class<?> itemClass = null;
                    for (Object item : list) {
                        if (item != null) {
                            itemClass = item.getClass();
                            break;
                        }
                    }
                    Object boxData = itemClass != null ? createAutofillBoxData(itemClass) : null;
                    if (boxData != null) {
                        List<Object> copy = new ArrayList<>(list);
                        copy.add(boxData);
                        result = copy;
                    }
                }
                if (toolBoxView instanceof ViewGroup) {
                    ViewGroup group = (ViewGroup) toolBoxView;
                    group.post(() -> bindToolboxView(group));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "transformToolbox failed", t);
        }
        return result;
    }

    // ---- ToolBarView layout (List)V ----

    public static Object prepareLayoutList(Object listObject, Object viewObject, String itemClassName) {
        List<Object> list = asObjectList(listObject);
        if (list == null) return listObject;
        Context context = viewObject instanceof View
                ? ((View) viewObject).getContext() : appContext();
        boolean enabled = context != null && isEnabled();
        try {
            if (!enabled) {
                List<Object> filtered = filterOutAutofill(list);
                return filtered.size() != list.size() ? filtered : listObject;
            }
            if (containsAutofill(list) || !isDefaultToolsState(context)) return listObject;
            Class<?> itemClass = loadHostClass(itemClassName);
            Object item = itemClass != null ? createAutofillToolItem(itemClass) : null;
            if (item == null) return listObject;
            List<Object> copy = new ArrayList<>(list);
            copy.add(copy.isEmpty() ? 0 : Math.min(1, copy.size()), item);
            return copy;
        } catch (Throwable t) {
            Log.w(TAG, "prepareLayoutList failed", t);
            return listObject;
        }
    }

    public static void bindToolbarClicks(Object viewObject) {
        if (!(viewObject instanceof ViewGroup)) return;
        ViewGroup toolbar = (ViewGroup) viewObject;
        toolbar.post(() -> bindAutofillClick(toolbar));
    }

    // ---- icons ----

    public static Drawable iconForItem(Object itemObject) {
        try {
            if (itemObject == null) return null;
            Field idField = firstFieldOfType(itemObject.getClass(), int.class);
            if (idField == null) return null;
            idField.setAccessible(true);
            if (idField.getInt(itemObject) != AUTOFILL_TOOL_ID) return null;
            return adaptiveDrawable(appContext());
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Drawable themeIcon(Object nameObject, Object modeObject) {
        try {
            if (!(nameObject instanceof String)) return null;
            String name = (String) nameObject;
            if (!name.equals("iconToolboxAutofill") && !name.equals("iconHeaderAutofill")) return null;
            if (!isEnabled()) return null;
            return adaptiveDrawable(appContext());
        } catch (Throwable ignored) {
            return null;
        }
    }

    static Drawable adaptiveDrawable(Context context) {
        boolean night = isNightMode(context);
        int color = night ? Color.WHITE : Color.argb(222, 0, 0, 0);
        return new AutofillKeyDrawable(color);
    }

    private static boolean isNightMode(Context context) {
        if (context != null) {
            try {
                SharedPreferences prefs = context.getSharedPreferences(
                        context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
                String mode = prefs.getString("key_day_night_mode", "MODE_FOLLOW_SYS");
                if ("MODE_NIGHT_YES".equals(mode)) return true;
                if ("MODE_NIGHT_NO".equals(mode)) return false;
            } catch (Throwable ignored) {
            }
            int uiMode = context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            if (uiMode == Configuration.UI_MODE_NIGHT_YES) return true;
            if (uiMode == Configuration.UI_MODE_NIGHT_NO) return false;
        }
        int systemMode = android.content.res.Resources.getSystem().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return systemMode == Configuration.UI_MODE_NIGHT_YES;
    }

    // ---- item creation (structural, mirrors the realOS manager) ----

    private static Object createAutofillToolItem(Class<?> itemClass) {
        try {
            ClassLoader loader = itemClass.getClassLoader();
            Object boxSetting = boxSettingEnum(loader);
            Class<?> iconClass = null;
            Constructor<?> iconCtor = null;
            for (Constructor<?> ctor : itemClass.getDeclaredConstructors()) {
                if (ctor.getParameterTypes().length >= 3) {
                    iconClass = ctor.getParameterTypes()[2];
                    break;
                }
            }
            if (iconClass == null) return null;
            for (Constructor<?> ctor : iconClass.getDeclaredConstructors()) {
                if (ctor.getParameterTypes().length == 2) {
                    iconCtor = ctor;
                    break;
                }
            }
            if (iconCtor == null) return null;
            iconCtor.setAccessible(true);
            Object iconInstance = iconCtor.newInstance("iconHeaderAutofill", (Object) null);

            for (Constructor<?> ctor : itemClass.getDeclaredConstructors()) {
                ctor.setAccessible(true);
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 8 && params[0] == int.class && params[1] == String.class) {
                    return ctor.newInstance(AUTOFILL_TOOL_ID, "Autofill", iconInstance,
                            false, "iconToolboxAutofill", true, boxSetting, true);
                }
                if (params.length == 7 && params[0] == int.class && params[1] == String.class
                        && params[6] == int.class) {
                    return ctor.newInstance(AUTOFILL_TOOL_ID, "Autofill", iconInstance,
                            "iconToolboxAutofill", true, boxSetting, 0);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "createAutofillToolItem failed", t);
        }
        return null;
    }

    private static Object createAutofillBoxData(Class<?> itemClass) {
        try {
            Object boxSetting = boxSettingEnum(itemClass.getClassLoader());
            for (Constructor<?> ctor : itemClass.getDeclaredConstructors()) {
                ctor.setAccessible(true);
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 7 && params[0] == String.class) {
                    return ctor.newInstance("Autofill", false, boxSetting, null, null, null, 214);
                }
                if (params.length == 8 && params[0] == String.class) {
                    return ctor.newInstance("Autofill", null, false, boxSetting, null, null, null, true);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "createAutofillBoxData failed", t);
        }
        return null;
    }

    private static Object boxSettingEnum(ClassLoader loader) {
        try {
            Class<?> enums = Class.forName("com.oplus.keyboard.base.enums.BoxEnums", false, loader);
            for (Object constant : enums.getEnumConstants()) {
                if ("BOX_SETTING".equals(((Enum<?>) constant).name())) return constant;
            }
            Object[] constants = enums.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ---- click binding ----

    private static void bindAutofillClick(ViewGroup toolbar) {
        try {
            ViewGroup container = findToolbarContainer(toolbar);
            if (container == null) return;
            for (int i = 0; i < container.getChildCount(); i++) {
                View child = container.getChildAt(i);
                String desc = child.getContentDescription() != null
                        ? child.getContentDescription().toString() : "";
                Object tag = child.getTag();
                boolean target = isAutofillTitle(desc)
                        || "BOX_SETTING".equals(tag) || "BOX_TOOLBAR".equals(tag);
                if (!target) continue;
                if (child instanceof ViewGroup) {
                    ImageView image = findImageView((ViewGroup) child);
                    if (image != null) image.setImageDrawable(adaptiveDrawable(toolbar.getContext()));
                }
                child.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    AutofillStrip.onUserRequestedShow();
                    dispatchAutofill();
                });
                break;
            }
        } catch (Throwable t) {
            Log.w(TAG, "bindAutofillClick failed", t);
        }
    }

    private static void bindToolboxView(ViewGroup toolBoxView) {
        try {
            scanAndBindToolbox(toolBoxView);
            synchronized (layoutBound) {
                if (layoutBound.add(toolBoxView)) {
                    toolBoxView.addOnLayoutChangeListener(
                            (v, l, t, r, b, ol, ot, orr, ob) -> scanAndBindToolbox(toolBoxView));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "bindToolboxView failed", t);
        }
    }

    private static void scanAndBindToolbox(View view) {
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        String desc = group.getContentDescription() != null
                ? group.getContentDescription().toString() : "";
        if (isAutofillTitle(desc)) {
            setupToolboxItem(group);
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof TextView && isAutofillTitle(((TextView) child).getText().toString())) {
                setupToolboxItem(group);
                return;
            }
            if (child instanceof ViewGroup) scanAndBindToolbox(child);
        }
    }

    private static void setupToolboxItem(ViewGroup container) {
        ImageView image = findImageView(container);
        if (image != null) image.setImageDrawable(adaptiveDrawable(container.getContext()));
        container.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            AutofillStrip.onUserRequestedShow();
            dispatchAutofill();
            dismissToolboxPanel(v);
        });
    }

    private static void dispatchAutofill() {
        try {
            InputMethodService ime = activeIme();
            if (ime == null || ime.getCurrentInputConnection() == null) {
                Log.w(TAG, "No active IME input connection for autofill dispatch");
                return;
            }
            boolean dispatched = ime.getCurrentInputConnection()
                    .performContextMenuAction(android.R.id.autofill);
            Log.i(TAG, "Autofill dispatched=" + dispatched);
        } catch (Throwable t) {
            Log.w(TAG, "Autofill dispatch failed", t);
        }
    }

    private static void dismissToolboxPanel(View view) {
        try {
            Object parent = view != null ? view.getParent() : null;
            while (parent instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) parent;
                for (int i = 0; i < group.getChildCount(); i++) {
                    View child = group.getChildAt(i);
                    String desc = child.getContentDescription() != null
                            ? child.getContentDescription().toString() : "";
                    if (desc.contains("返回") || desc.contains("Back") || desc.contains("back")) {
                        child.performClick();
                        return;
                    }
                }
                parent = group.getParent();
            }
        } catch (Throwable ignored) {
        }
    }

    private static ImageView findImageView(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof ImageView) return (ImageView) child;
            if (child instanceof ViewGroup) {
                ImageView found = findImageView((ViewGroup) child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static ViewGroup findToolbarContainer(ViewGroup root) {
        try {
            int id = root.getResources().getIdentifier(
                    "container_toolbar", "id", root.getContext().getPackageName());
            if (id != 0) {
                View found = root.findViewById(id);
                if (found instanceof ViewGroup) return (ViewGroup) found;
            }
        } catch (Throwable ignored) {
        }
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            try {
                if (child.getId() != View.NO_ID
                        && "container_toolbar".equals(root.getResources().getResourceEntryName(child.getId()))
                        && child instanceof ViewGroup) {
                    return (ViewGroup) child;
                }
            } catch (Throwable ignored) {
            }
            if (child instanceof ViewGroup) {
                ViewGroup found = findToolbarContainer((ViewGroup) child);
                if (found != null) return found;
            }
        }
        return null;
    }

    // ---- item identity helpers ----

    private static boolean containsAutofill(List<Object> list) {
        for (Object item : list) if (isAutofillItem(item)) return true;
        return false;
    }

    private static List<Object> filterOutAutofill(List<Object> list) {
        List<Object> copy = new ArrayList<>(list.size());
        for (Object item : list) if (!isAutofillItem(item)) copy.add(item);
        return copy;
    }

    private static boolean containsAutofillByTitle(List<Object> list) {
        for (Object item : list) if (hasAutofillTitle(item)) return true;
        return false;
    }

    private static List<Object> filterOutAutofillByTitle(List<Object> list) {
        List<Object> copy = new ArrayList<>(list.size());
        for (Object item : list) if (!hasAutofillTitle(item)) copy.add(item);
        return copy;
    }

    private static boolean isAutofillItem(Object item) {
        if (item == null) return false;
        try {
            Field idField = firstFieldOfType(item.getClass(), int.class);
            if (idField == null) return false;
            idField.setAccessible(true);
            return idField.getInt(item) == AUTOFILL_TOOL_ID;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasAutofillTitle(Object item) {
        if (item == null) return false;
        try {
            Field titleField = firstFieldOfType(item.getClass(), String.class);
            if (titleField == null) return false;
            titleField.setAccessible(true);
            Object value = titleField.get(item);
            return value instanceof String && isAutofillTitle((String) value);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isAutofillTitle(String raw) {
        return "自动填充".equals(raw) || "Autofill".equals(raw);
    }

    private static boolean isDefaultToolsState(Context context) {
        if (context == null) return true;
        long now = SystemClock.elapsedRealtime();
        if (now - defaultToolsCacheAt < DEFAULT_TOOLS_CACHE_TTL_MS) return defaultToolsCacheValue;
        boolean value = true;
        try {
            SharedPreferences prefs = context.getSharedPreferences(
                    context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
            value = prefs.getBoolean("key_display_default_tools", true);
        } catch (Throwable ignored) {
        }
        defaultToolsCacheValue = value;
        defaultToolsCacheAt = now;
        return value;
    }

    // ---- reflection helpers ----

    @SuppressWarnings("unchecked")
    private static List<Object> asObjectList(Object value) {
        if (value == null) return null;
        if (value instanceof List) return new ArrayList<>((List<Object>) value);
        return null;
    }

    private static Field firstFieldOfType(Class<?> clazz, Class<?> type) {
        for (Field field : clazz.getDeclaredFields()) {
            if (field.getType() == type) return field;
        }
        return null;
    }

    private static Class<?> loadHostClass(String dottedName) {
        try {
            Context context = appContext();
            ClassLoader loader = context != null ? context.getClassLoader()
                    : AutofillButton.class.getClassLoader();
            return Class.forName(dottedName, false, loader);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Pure-code vector key drawable for the autofill tool item. */
    private static final class AutofillKeyDrawable extends Drawable {

        private final Path path = new Path();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int tintColor;
        private ColorFilter colorFilterOverride;

        AutofillKeyDrawable(int tintColor) {
            this.tintColor = tintColor;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.4f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(tintColor);
            path.addCircle(7.2f, 11.0f, 4.2f, Path.Direction.CW);
            path.addCircle(7.2f, 11.0f, 1.8f, Path.Direction.CW);
            path.moveTo(11.4f, 11.0f);
            path.lineTo(19.2f, 11.0f);
            path.moveTo(15.8f, 11.0f);
            path.lineTo(15.8f, 14.8f);
            path.moveTo(18.8f, 11.0f);
            path.lineTo(18.8f, 13.8f);
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect bounds = getBounds();
            float w = bounds.width();
            float h = bounds.height();
            if (w <= 0f || h <= 0f) return;
            int save = canvas.save();
            float scale = Math.min(w / 22.0f, h / 22.0f);
            float dx = bounds.left + (w - 22.0f * scale) / 2.0f;
            float dy = bounds.top + (h - 22.0f * scale) / 2.0f;
            canvas.translate(dx, dy);
            canvas.scale(scale, scale);
            paint.setColor(tintColor);
            paint.setColorFilter(colorFilterOverride);
            canvas.drawPath(path, paint);
            canvas.restoreToCount(save);
        }

        @Override
        public int getIntrinsicWidth() {
            return 22;
        }

        @Override
        public int getIntrinsicHeight() {
            return 22;
        }

        @Override
        public Drawable mutate() {
            return this;
        }

        @Override
        public void setTint(int tintColor) {
            this.tintColor = tintColor;
            paint.setColor(tintColor);
            invalidateSelf();
        }

        @Override
        public void setTintList(ColorStateList tint) {
            if (tint != null) {
                tintColor = tint.getDefaultColor();
                paint.setColor(tintColor);
            }
            invalidateSelf();
        }

        @Override
        public void setTintMode(PorterDuff.Mode tintMode) {
            if (tintMode != null) {
                colorFilterOverride = new PorterDuffColorFilter(paint.getColor(), tintMode);
            }
            invalidateSelf();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            colorFilterOverride = colorFilter;
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
