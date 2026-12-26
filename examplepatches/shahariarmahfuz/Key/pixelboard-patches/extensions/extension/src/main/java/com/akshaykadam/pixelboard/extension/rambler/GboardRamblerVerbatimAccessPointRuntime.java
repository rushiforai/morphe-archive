/**
 * PixelBoard - Gboard Enhancement Mod
 *
 * Maintained and customized by Akshay Kadam (@Akshayykadam)
 * Repository: https://github.com/Akshayykadam/PixelBoard
 * Licensed under the GNU General Public License v3.0 (GPLv3)
 */
package com.akshaykadam.pixelboard.extension.rambler;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;

/**
 * Publishes and syncs a quick toggle button for Verbatim Dictation Mode inside Gboard's
 * keyboard features menu ({@code AccessPointsPanel}).
 */
public final class GboardRamblerVerbatimAccessPointRuntime {
    private static final String TAG = "PixelBoardVerbatim";
    static final String ACCESS_POINT_ID = "jetson_feedback";
    static final String LABEL_SHORT = "Verbatim";
    static final String SCRIPT_ACCESS_POINT_ID = "pixelboard_indic_script";
    static final String SCRIPT_LABEL_NATIVE = "\u09AC\u09BE\u0982\u09B2\u09BE";
    static final String SCRIPT_LABEL_BANGLISH = "Avro";
    static final String QUICK_PASTE_ACCESS_POINT_ID = "vixa_quick_paste";
    static final String QUICK_PASTE_LABEL = "Paste";
    private static final int MENU_HOLDER_ID_1883 = 0x7f0b2a6b;
    private static final int DEFAULT_MENU_HOLDER_ID_18610 = 0x7f0b2a2f;

    private static final String[][] ACCESS_POINT_TARGETS = new String[][]{
            {"mvd", "muy", "mvp"}, // Gboard 18.8.3
            {"pzl", "pzg", "pzw"}, // Gboard 18.6.10
            {"mmm", "mmh", "mmw"}, // Gboard 18.6.3
            {"mtr", "mtm", "mub"}, // Gboard 18.5.3
    };

    private static volatile Icon cachedIcon;
    private static volatile Icon cachedNativeScriptIcon;
    private static volatile Icon cachedBanglishIcon;
    private static volatile Icon cachedPasteIcon;
    private static volatile ResolvedClasses cachedClasses;
    private static volatile boolean resolutionAttempted;

    private static final class ResolvedClasses {
        final Class<?> defClass;
        final Class<?> builderClass;
        final Class<?> notifyClass;
        final Method builderFactory;
        final Method setId;
        final Method setExtra;
        final Method setOnClick;
        final Method build;
        final Method notifyUpdate;
        final Field builderIconField;
        final Field[] builderStringFields;

        ResolvedClasses(
                Class<?> defClass,
                Class<?> builderClass,
                Class<?> notifyClass,
                Method builderFactory,
                Method setId,
                Method setExtra,
                Method setOnClick,
                Method build,
                Method notifyUpdate,
                Field builderIconField,
                Field[] builderStringFields) {
            this.defClass = defClass;
            this.builderClass = builderClass;
            this.notifyClass = notifyClass;
            this.builderFactory = builderFactory;
            this.setId = setId;
            this.setExtra = setExtra;
            this.setOnClick = setOnClick;
            this.build = build;
            this.notifyUpdate = notifyUpdate;
            this.builderIconField = builderIconField;
            this.builderStringFields = builderStringFields;
        }
    }

    private GboardRamblerVerbatimAccessPointRuntime() {
    }

    public static void syncAccessPoint(Context context) {
        if (context == null) {
            return;
        }
        try {
            Context appContext = context.getApplicationContext();
            if (appContext == null) {
                appContext = context;
            }
            ResolvedClasses classes = resolveClasses(appContext.getClassLoader());
            if (classes == null) {
                Log.w(TAG, "resolveClasses returned null");
                return;
            }
            int holderId = resolveMenuHolderId(appContext, classes.defClass);
            boolean enabled = GboardRamblerSettings.isVerbatimModeEnabled(appContext);
            Object accessPointDef = buildAccessPointDef(appContext, classes, enabled);
            if (accessPointDef == null) {
                Log.w(TAG, "buildAccessPointDef returned null");
                return;
            }
            classes.notifyUpdate.invoke(null, accessPointDef, Boolean.FALSE, new int[]{0, holderId});
            syncIndicScriptAccessPoint(appContext, classes, holderId);
            syncQuickPasteAccessPoint(appContext, classes, holderId);
        } catch (Throwable t) {
            Log.e(TAG, "syncAccessPoint failed", t);
        }
    }

    private static void syncIndicScriptAccessPoint(
            final Context appContext,
            ResolvedClasses classes,
            int holderId) {
        try {
            boolean bnStandard = GboardRamblerSettings.isBnNativeStandardVoiceEnabled(appContext);
            String label = bnStandard ? SCRIPT_LABEL_NATIVE : SCRIPT_LABEL_BANGLISH;
            Icon icon = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                    ? getOrCreateScriptIcon(bnStandard)
                    : null;
            Object scriptDef = buildAccessPointDef(
                    appContext,
                    classes,
                    SCRIPT_ACCESS_POINT_ID,
                    label,
                    icon,
                    bnStandard,
                    new Runnable() {
                        @Override
                        public void run() {
                            toggleIndicScriptFromMenu(appContext);
                        }
                    });
            if (scriptDef != null) {
                classes.notifyUpdate.invoke(null, scriptDef, Boolean.FALSE, new int[]{0, holderId});
            }
        } catch (Throwable t) {
            Log.w(TAG, "syncIndicScriptAccessPoint failed", t);
        }
    }

    private static void syncQuickPasteAccessPoint(
            final Context appContext,
            ResolvedClasses classes,
            int holderId) {
        try {
            Icon icon = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                    ? getOrCreatePasteIcon()
                    : null;
            Object pasteDef = buildAccessPointDef(
                    appContext,
                    classes,
                    QUICK_PASTE_ACCESS_POINT_ID,
                    QUICK_PASTE_LABEL,
                    icon,
                    false,
                    new Runnable() {
                        @Override
                        public void run() {
                            com.akshaykadam.pixelboard.extension.keyboard.VixaQuickPasteRuntime
                                    .pasteFromToolbar(appContext);
                        }
                    });
            if (pasteDef != null) {
                classes.notifyUpdate.invoke(null, pasteDef, Boolean.FALSE, new int[]{0, holderId});
            }
        } catch (Throwable t) {
            Log.w(TAG, "syncQuickPasteAccessPoint failed", t);
        }
    }

    static void toggleFromMenu(Context context) {
        if (context == null) {
            return;
        }
        Context appContext = context.getApplicationContext();
        if (appContext == null) {
            appContext = context;
        }
        boolean next = !GboardRamblerSettings.isVerbatimModeEnabled(appContext);
        GboardRamblerSettings.writeVerbatimModeEnabled(appContext, next);
        syncAccessPoint(appContext);
        showStatusToast(appContext, next);
    }

    static void toggleIndicScriptFromMenu(Context context) {
        if (context == null) {
            return;
        }
        Context appContext = context.getApplicationContext();
        if (appContext == null) {
            appContext = context;
        }
        boolean next = !GboardRamblerSettings.isBnNativeStandardVoiceEnabled(appContext);
        GboardRamblerSettings.writeBnNativeStandardVoiceEnabled(appContext, next);
        syncAccessPoint(appContext);
        showToastMessage(
                appContext,
                next
                        ? "Bangla Voice: \u09AC\u09BE\u0982\u09B2\u09BE (Standard)"
                        : "Bangla Voice: Avro (Rambler)");
    }

    private static void showStatusToast(final Context context, final boolean enabled) {
        final String message = enabled
                ? "Verbatim Dictation: ON"
                : "Verbatim Dictation: OFF";
        showToastMessage(context, message);
    }

    private static void showToastMessage(final Context context, final String message) {
        Runnable show = new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            show.run();
        } else {
            new Handler(Looper.getMainLooper()).post(show);
        }
    }

    private static Object buildAccessPointDef(
            final Context appContext,
            ResolvedClasses classes,
            boolean enabled) throws Exception {
        Icon icon = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? getOrCreateIcon() : null;
        return buildAccessPointDef(
                appContext,
                classes,
                ACCESS_POINT_ID,
                LABEL_SHORT,
                icon,
                enabled,
                new Runnable() {
                    @Override
                    public void run() {
                        toggleFromMenu(appContext);
                    }
                });
    }

    private static Object buildAccessPointDef(
            final Context appContext,
            ResolvedClasses classes,
            String id,
            String label,
            Icon icon,
            boolean highlighted,
            Runnable onClick) throws Exception {
        Object builder = classes.builderFactory.invoke(null);
        classes.setId.invoke(builder, id);
        for (Field stringField : classes.builderStringFields) {
            if (!id.equals(stringField.get(builder))) {
                stringField.set(builder, label);
                break;
            }
        }
        if (classes.builderIconField != null && icon != null) {
            classes.builderIconField.set(builder, icon);
        }
        classes.setExtra.invoke(builder, "highlighted", Boolean.valueOf(highlighted));
        classes.setExtra.invoke(builder, "not_close_more_access_points", Boolean.TRUE);
        invokeEnableExpandIcon(builder, classes);
        try {
            Class<?> widgetModesClass = resolveWidgetModesEnum(appContext.getClassLoader());
            Object[] constants = widgetModesClass != null ? widgetModesClass.getEnumConstants() : null;
            if (constants != null && constants.length > 0) {
                classes.setExtra.invoke(builder, "widget_modes", new HashSet<Object>(Arrays.asList(constants)));
            }
        } catch (Throwable t) {
            Log.w(TAG, "widget_modes setup failed", t);
        }
        classes.setOnClick.invoke(builder, onClick);
        return classes.build.invoke(builder);
    }

    static void invokeEnableExpandIcon(Object builder, ResolvedClasses classes) {
        if (builder == null) {
            return;
        }
        try {
            Method n = builder.getClass().getDeclaredMethod("n");
            if (n.getReturnType() == void.class) {
                n.setAccessible(true);
                n.invoke(builder);
                return;
            }
        } catch (Throwable ignored) {
        }
        if (classes == null) {
            return;
        }
        try {
            classes.setExtra.invoke(builder, "enable_expand_icon", Boolean.TRUE);
        } catch (Throwable ignored) {
        }
    }

    private static final String[] WIDGET_MODES_ENUM_CANDIDATES = new String[]{
            "msa", // Gboard 18.8.3
            "pwu", // Older Gboard releases
    };

    static Class<?> resolveWidgetModesEnum(ClassLoader classLoader) {
        if (classLoader == null) {
            return null;
        }
        for (String name : WIDGET_MODES_ENUM_CANDIDATES) {
            try {
                Class<?> candidate = Class.forName(name, false, classLoader);
                if (candidate.isEnum()) {
                    return candidate;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static int resolveMenuHolderId(Context context, Class<?> definitionClass) {
        try {
            int resolved = context.getResources().getIdentifier(
                    "access_points_menu", "id", context.getPackageName());
            if (resolved != 0) {
                return resolved;
            }
        } catch (Throwable ignored) {
        }
        return "mvd".equals(definitionClass.getName()) ? MENU_HOLDER_ID_1883 : DEFAULT_MENU_HOLDER_ID_18610;
    }

    private static ResolvedClasses resolveClasses(ClassLoader classLoader) {
        if (cachedClasses != null) {
            return cachedClasses;
        }
        if (resolutionAttempted || classLoader == null) {
            return null;
        }
        resolutionAttempted = true;
        for (String[] target : ACCESS_POINT_TARGETS) {
            try {
                Class<?> defClass = Class.forName(target[0], false, classLoader);
                Class<?> builderClass = Class.forName(target[1], false, classLoader);
                Class<?> notifyClass = Class.forName(target[2], false, classLoader);

                Method builderFactory = findNoArgStaticMethod(defClass, builderClass);
                Method build = findNoArgMethod(builderClass, defClass);
                Method setId = findMethod(builderClass, String.class);
                Method setExtra = findMethod(builderClass, String.class, Object.class);
                Method setOnClick = findMethod(builderClass, Runnable.class);
                Method notifyUpdate = findStaticNotifyMethod(notifyClass, defClass);

                if (builderFactory == null || build == null || setId == null
                        || setExtra == null || setOnClick == null || notifyUpdate == null) {
                    continue;
                }

                Field[] iconFields = findFieldsByType(builderClass, Icon.class);
                Field iconField = iconFields.length > 0 ? iconFields[0] : null;
                Field[] stringFields = findFieldsByType(builderClass, String.class);

                ResolvedClasses resolved = new ResolvedClasses(
                        defClass,
                        builderClass,
                        notifyClass,
                        builderFactory,
                        setId,
                        setExtra,
                        setOnClick,
                        build,
                        notifyUpdate,
                        iconField,
                        stringFields);
                cachedClasses = resolved;
                return resolved;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Method findNoArgStaticMethod(Class<?> owner, Class<?> returnType) {
        for (Method m : owner.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers())
                    && m.getParameterTypes().length == 0
                    && m.getReturnType() == returnType) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> owner, Class<?> returnType) {
        for (Method m : owner.getDeclaredMethods()) {
            if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())
                    && m.getParameterTypes().length == 0
                    && m.getReturnType() == returnType) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> owner, Class<?>... paramTypes) {
        for (Method m : owner.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers())
                    || m.getReturnType() != void.class) {
                continue;
            }
            Class<?>[] params = m.getParameterTypes();
            if (params.length != paramTypes.length) {
                continue;
            }
            boolean match = true;
            for (int i = 0; i < params.length; i++) {
                if (params[i] != paramTypes[i]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    private static Method findStaticNotifyMethod(Class<?> notifyClass, Class<?> defClass) {
        for (Method m : notifyClass.getDeclaredMethods()) {
            if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())
                    || m.getReturnType() != void.class) {
                continue;
            }
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 3
                    && params[0] == defClass
                    && params[1] == boolean.class
                    && params[2] == int[].class) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    private static Field[] findFieldsByType(Class<?> owner, Class<?> fieldType) {
        java.util.List<Field> matches = new java.util.ArrayList<Field>();
        for (Field f : owner.getDeclaredFields()) {
            if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && f.getType() == fieldType) {
                f.setAccessible(true);
                matches.add(f);
            }
        }
        return matches.toArray(new Field[0]);
    }

    private static Icon getOrCreateIcon() {
        Icon existing = cachedIcon;
        if (existing != null) {
            return existing;
        }
        Bitmap bitmap = Bitmap.createBitmap(72, 72, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(Color.WHITE);
        fillPaint.setStyle(Paint.Style.FILL);

        // Draw crisp Material-style verbatim quotation marks ("")
        drawQuoteMark(canvas, fillPaint, 16f, 20f);
        drawQuoteMark(canvas, fillPaint, 39f, 20f);

        Icon created = Icon.createWithBitmap(bitmap);
        cachedIcon = created;
        return created;
    }

    private static void drawQuoteMark(Canvas canvas, Paint paint, float left, float top) {
        float boxSize = 17f;
        canvas.drawRoundRect(new RectF(left, top, left + boxSize, top + boxSize), 4f, 4f, paint);
        Path tail = new Path();
        tail.moveTo(left + boxSize, top + boxSize * 0.55f);
        tail.lineTo(left + boxSize, top + 27f);
        tail.lineTo(left + boxSize - 10f, top + 32f);
        tail.lineTo(left + boxSize - 12f, top + 27f);
        tail.lineTo(left + boxSize - 6f, top + boxSize - 1f);
        tail.close();
        canvas.drawPath(tail, paint);
    }

    private static Icon getOrCreateScriptIcon(boolean nativeScript) {
        Icon existing = nativeScript ? cachedNativeScriptIcon : cachedBanglishIcon;
        if (existing != null) {
            return existing;
        }
        Bitmap bitmap = Bitmap.createBitmap(72, 72, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(true);
        paint.setTextSize(nativeScript ? 40f : 34f);
        String glyph = nativeScript ? "\u09AC\u09BE" : "Ab";
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float baseline = 36f - ((metrics.ascent + metrics.descent) / 2f);
        canvas.drawText(glyph, 36f, baseline, paint);

        Icon created = Icon.createWithBitmap(bitmap);
        if (nativeScript) {
            cachedNativeScriptIcon = created;
        } else {
            cachedBanglishIcon = created;
        }
        return created;
    }

    private static Icon getOrCreatePasteIcon() {
        Icon existing = cachedPasteIcon;
        if (existing != null) {
            return existing;
        }
        Bitmap bitmap = Bitmap.createBitmap(72, 72, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setColor(Color.WHITE);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(4.5f);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        // Clipboard body
        canvas.drawRoundRect(new RectF(17f, 18f, 55f, 60f), 6f, 6f, stroke);
        // Top clip bar
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(Color.WHITE);
        fill.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(new RectF(27f, 11f, 45f, 22f), 4f, 4f, fill);
        // Inner lines
        canvas.drawRoundRect(new RectF(26f, 33f, 46f, 37f), 2f, 2f, fill);
        canvas.drawRoundRect(new RectF(26f, 44f, 41f, 48f), 2f, 2f, fill);

        Icon created = Icon.createWithBitmap(bitmap);
        cachedPasteIcon = created;
        return created;
    }

    static void resetForTesting() {
        cachedIcon = null;
        cachedNativeScriptIcon = null;
        cachedBanglishIcon = null;
        cachedPasteIcon = null;
        cachedClasses = null;
        resolutionAttempted = false;
    }
}
