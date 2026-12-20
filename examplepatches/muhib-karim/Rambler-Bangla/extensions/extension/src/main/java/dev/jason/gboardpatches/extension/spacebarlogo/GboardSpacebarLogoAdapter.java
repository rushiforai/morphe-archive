package dev.jason.gboardpatches.extension.spacebarlogo;

import android.util.Log;
import android.view.View;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import java.lang.reflect.*;
import java.util.*;

public final class GboardSpacebarLogoAdapter {
    private static final String TAG = "GboardPatches", ACTION_TYPE_CLASS = "qae", ACTION_ENTRY_CLASS = "qbc",
            ACTION_DEF_CLASS = "com.google.android.libraries.inputmethod.metadata.ActionDef";
    private static final int KEYCODE_SPACE = 62;
    public static final int SPACEBAR_VIEW_ID = 0x7f0b05b5, PRIMARY_LABEL_VIEW_ID = 0x7f0b05f5,
            GOOGLE_G_DRAWABLE_ID = 0x7f080467, HEART_DRAWABLE_ID = 0x7f080452, EMOJI_DRAWABLE_ID = 0x7f0804a0;
    private static final GboardSpacebarLogoRuntime.ViewBindings VIEW_BINDINGS =
            new GboardSpacebarLogoRuntime.ViewBindings(SPACEBAR_VIEW_ID, PRIMARY_LABEL_VIEW_ID,
                    GOOGLE_G_DRAWABLE_ID, HEART_DRAWABLE_ID, EMOJI_DRAWABLE_ID);
    private static final Map<ClassLoader, Decoder> DECODERS = new WeakHashMap<>();
    private static final Map<Object, Boolean> INCOMING_SPACE_ACTIONS = new WeakHashMap<>();
    private GboardSpacebarLogoAdapter() {}

    public static void beforeSoftKeyBound(Object receiver, Object metadata) {
        try {
            if (receiver != null) {
                boolean isSpace = metadata != null && decoder(metadata.getClass().getClassLoader()).isSpaceAction(metadata);
                synchronized (INCOMING_SPACE_ACTIONS) { INCOMING_SPACE_ACTIONS.put(receiver, isSpace); }
            }
        } catch (Throwable t) { forgetIncomingSpaceActionSafely(receiver); logWarningSafely("Failed to decode incoming spacebar bind", t); }
        try { if (receiver instanceof View v) GboardSpacebarLogoRuntime.beforeSoftKeyBound(v, VIEW_BINDINGS); }
        catch (Throwable t) { logWarningSafely("Failed to restore spacebar before bind", t); }
    }

    public static void afterSoftKeyBound(Object receiver, Object metadata) {
        if (!(receiver instanceof View view)) return;
        try {
            GboardSpacebarLogoRuntime.afterSoftKeyBound(view, resolveSpaceAction(receiver, metadata),
                    GboardSpacebarLogoSettings.snapshot(view.getContext()), VIEW_BINDINGS);
        } catch (Throwable t) { restoreDisabledAppearanceSafely(view); logWarningSafely("Failed to decode spacebar bind", t); }
    }

    public static int[] iconDrawableResourceIds() { return new int[] {GOOGLE_G_DRAWABLE_ID, HEART_DRAWABLE_ID, EMOJI_DRAWABLE_ID}; }

    private static void forgetIncomingSpaceActionSafely(Object receiver) {
        try { if (receiver != null) synchronized (INCOMING_SPACE_ACTIONS) { INCOMING_SPACE_ACTIONS.remove(receiver); } } catch (Throwable ignored) {}
    }

    private static void restoreDisabledAppearanceSafely(View view) {
        try {
            GboardSpacebarLogoRuntime.afterSoftKeyBound(view, false,
                    new GboardSpacebarLogoRuntime.SettingsSnapshot(false, false, 0, GboardSpacebarLogoContract.DEFAULT_ICON), VIEW_BINDINGS);
        } catch (Throwable ignored) {}
    }

    private static void logWarningSafely(String msg, Throwable t) { try { Log.w(TAG, msg, t); } catch (Throwable ignored) {} }

    private static boolean resolveSpaceAction(Object receiver, Object metadata) throws Throwable {
        Boolean incoming = null;
        if (receiver != null) synchronized (INCOMING_SPACE_ACTIONS) { incoming = INCOMING_SPACE_ACTIONS.remove(receiver); }
        if (incoming != null) return incoming;
        if (receiver == null) return false;
        Decoder d = decoder(receiver.getClass().getClassLoader());
        Object bound = d.boundMetadataField.get(receiver);
        return bound != null && d.isSpaceAction(bound);
    }

    private static Decoder decoder(ClassLoader cl) throws Throwable {
        synchronized (DECODERS) { Decoder d = DECODERS.get(cl); if (d == null) DECODERS.put(cl, d = new Decoder(cl)); return d; }
    }

    private static final class Decoder {
        private final Field boundMetadataField, keycodeField; private final Method pressActionMethod, primaryEntryMethod; private final Object pressActionType;

        @SuppressWarnings({"rawtypes", "unchecked"})
        Decoder(ClassLoader cl) throws Throwable {
            Class<?> metaCls = reqClass("com.google.android.libraries.inputmethod.metadata.SoftKeyDef", cl),
                    typeCls = reqClass(ACTION_TYPE_CLASS, cl), defCls = reqClass(ACTION_DEF_CLASS, cl),
                    entryCls = reqClass(ACTION_ENTRY_CLASS, cl),
                    viewCls = reqClass("com.google.android.libraries.inputmethod.widgets.SoftKeyView", cl);
            boundMetadataField = reqField(viewCls, "e"); pressActionMethod = reqMethod(metaCls, "g", typeCls);
            primaryEntryMethod = reqMethod(defCls, "b"); keycodeField = reqField(entryCls, "c");
            pressActionType = Enum.valueOf((Class<? extends Enum>) typeCls.asSubclass(Enum.class), "PRESS");
        }
        boolean isSpaceAction(Object metadata) throws Throwable {
            Object action = pressActionMethod.invoke(metadata, pressActionType);
            Object entry = action == null ? null : primaryEntryMethod.invoke(action);
            return entry != null && keycodeField.getInt(entry) == KEYCODE_SPACE;
        }
        private static Class<?> reqClass(String n, ClassLoader cl) throws ClassNotFoundException {
            Class<?> c = GboardReflect.classOrNull(n, cl); if (c == null) throw new ClassNotFoundException(n); return c;
        }
        private static Field reqField(Class<?> c, String n) throws NoSuchFieldException {
            Field f = GboardReflect.findField(c, n); if (f == null) throw new NoSuchFieldException(c.getName() + "#" + n); return f;
        }
        private static Method reqMethod(Class<?> c, String n, Class<?>... p) throws NoSuchMethodException {
            Method m = GboardReflect.findMethod(c, n, p); if (m == null) throw new NoSuchMethodException(c.getName() + "#" + n); return m;
        }
    }
}
