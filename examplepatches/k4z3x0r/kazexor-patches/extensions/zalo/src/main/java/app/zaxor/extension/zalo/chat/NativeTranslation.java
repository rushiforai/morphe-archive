/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Feeds Google results into the host's own translation cache, then re-runs the host's translate
 * entry so the host renders them in the bubble. Any failure falls back to the host's translator.
 */
public final class NativeTranslation {
    private static final String TAG = "NativeTranslation";
    // Main thread only.
    private static final Set<Object> PENDING = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Object> BYPASS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private NativeTranslation() { }

    /** Baked by the patch: the message field holding the host's cached translations. */
    public static String bakedHolderField() {
        return "";
    }

    /** Baked by the patch: the binary name of one cached translation. */
    public static String bakedEntryClass() {
        return "";
    }

    /** Replaces the host's "translated by" line while its translate entry is routed to Google. */
    public static String brand(String host) {
        try {
            Context context = ZaloEnv.appContext(Patch.INLINE_MESSAGE_TRANSLATOR);
            if (context == null || !MessageTranslator.isEnabled(context)) return host;
            return ZaloEnv.isVietnamese(Patch.INLINE_MESSAGE_TRANSLATOR, context) ? "Google Dịch" : "Google Translate";
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INLINE_MESSAGE_TRANSLATOR, TAG, "label failed", failure);
            return host;
        }
    }

    /** Hooked at the top of the host's translate entry; true means this call is taken over. */
    public static boolean intercept(Object manager, Object message, String target, String trigger, boolean force) {
        try {
            if (manager == null || message == null || BYPASS.remove(message)) return false;
            Context context = ZaloEnv.appContext(Patch.INLINE_MESSAGE_TRANSLATOR);
            if (context == null || !MessageTranslator.isEnabled(context)) return false;
            String wanted = target != null ? target
                : MessageTranslator.targetLang(context, MessageMenuRegistry.extractConvId(message, null));
            String lang = MessageTranslator.normalizeLang(wanted);
            // A language we do not offer stays with the host rather than being cached as another one.
            if (!lang.equalsIgnoreCase(wanted) || cached(message, bakedHolderField(), lang)) return false;
            Method entry = translateEntry(manager.getClass(), message);
            Object text = textSource(manager.getClass(), entry.getParameterTypes()[0]).invoke(null, message);
            if (!(text instanceof String) || ((String) text).trim().isEmpty()) return false;
            if (!PENDING.add(message)) return true;
            Handler main = new Handler(Looper.getMainLooper());
            String owner = ZaloEnv.currentAccount(Patch.INLINE_MESSAGE_TRANSLATOR);
            EXECUTOR.execute(() -> {
                MessageTranslator.TranslationResult result =
                    MessageTranslator.fetchTranslation((String) text, lang);
                main.post(() -> {
                    PENDING.remove(message);
                    if (owner == null || !owner.equals(ZaloEnv.currentAccount(Patch.INLINE_MESSAGE_TRANSLATOR))) return;
                    try {
                        if (result != null) {
                            install(message, bakedHolderField(), bakedEntryClass(), lang, result);
                        } else {
                            BYPASS.add(message);
                        }
                        entry.invoke(manager, message, result != null ? lang : target, trigger, force);
                    } catch (Throwable failure) {
                        ZaxorLog.swallowedOnce(Patch.INLINE_MESSAGE_TRANSLATOR, TAG, "native render failed", failure);
                    }
                });
            });
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INLINE_MESSAGE_TRANSLATOR, TAG, "intercept failed", failure);
            return false;
        }
    }

    static boolean cached(Object message, String holderField, String lang) throws Exception {
        Object holder = MessageMenuRegistry.findField(message.getClass(), holderField).get(message);
        return holder != null && ((HashMap<?, ?>) mapField(holder.getClass()).get(holder)).containsKey(lang);
    }

    /** Replaces the holder so its "current language" follows the new entry. */
    @SuppressWarnings("unchecked")
    static void install(Object message, String holderField, String entryClass, String lang,
            MessageTranslator.TranslationResult result) throws Exception {
        Field slot = MessageMenuRegistry.findField(message.getClass(), holderField);
        Class<?> holderClass = slot.getType();
        Object old = slot.get(message);
        HashMap<Object, Object> map = new HashMap<>();
        if (old != null) map.putAll((HashMap<Object, Object>) mapField(holderClass).get(old));
        Constructor<?> entry = Class.forName(entryClass, false, holderClass.getClassLoader())
            .getDeclaredConstructor(String.class, String.class);
        entry.setAccessible(true);
        map.put(lang, entry.newInstance(result.text, null));
        Constructor<?> holder = holderClass.getDeclaredConstructor(
            String.class, String.class, boolean.class, HashMap.class);
        holder.setAccessible(true);
        slot.set(message, holder.newInstance(result.detectedSource, lang, true, map));
    }

    private static Field mapField(Class<?> holder) throws NoSuchFieldException {
        for (Field field : holder.getDeclaredFields()) {
            if (field.getType() == HashMap.class && !Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new NoSuchFieldException("translation map");
    }

    private static Method translateEntry(Class<?> manager, Object message) throws NoSuchMethodException {
        for (Method method : manager.getDeclaredMethods()) {
            Class<?>[] p = method.getParameterTypes();
            if (method.getReturnType() == void.class && p.length == 4 && p[0].isInstance(message)
                    && p[1] == String.class && p[2] == String.class && p[3] == boolean.class) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException("translate entry");
    }

    private static Method textSource(Class<?> manager, Class<?> message) throws NoSuchMethodException {
        for (Method method : manager.getDeclaredMethods()) {
            Class<?>[] p = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers()) && method.getReturnType() == String.class
                    && p.length == 1 && p[0] == message) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException("translatable text");
    }
}
