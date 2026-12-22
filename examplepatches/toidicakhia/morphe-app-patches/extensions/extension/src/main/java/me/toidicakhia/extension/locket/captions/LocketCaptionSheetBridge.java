/*
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Native Captions bottom-sheet shortcut catalog builder and selection interceptor.

package me.toidicakhia.extension.locket.captions;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.extra.LocketExtraEntry;
import me.toidicakhia.extension.locket.spoof.LocketSpoofDialogs;

/**
 * Injects quick-access shortcut cards (Custom Captions Studio + Location/Streak/Time Spoofers)
 * directly into Locket 2.5.2's Compose Captions picker bottom sheet ({@code Lst2.h}) without
 * modifying {@code overlay_items} index 0, and intercepts taps inside {@code Lst2.h} so sentinel
 * IDs open native dialogs instead of attaching to the captured Moment.
 */
@SuppressWarnings("unused")
public final class LocketCaptionSheetBridge {

    private static final String LOG_TAG = "LocketCaptionSheetBridge";

    public static final String SHORTCUT_SECTION_TITLE = "Locket Extra";
    public static final String ID_CUSTOM_CAPTIONS = "caption:extra_custom_captions";
    public static final String ID_SPOOF_LOCATION = "caption:extra_spoof_location";
    public static final String ID_SPOOF_STREAK = "caption:extra_spoof_streak";
    public static final String ID_SPOOF_TIME = "caption:extra_spoof_time";

    private static final String CAPTION_ID_PREFIX = "caption:";
    private static final String SHORTCUT_BG_TOP = "#2C2C2E";
    private static final String SHORTCUT_BG_BOTTOM = "#1F1F22";
    private static final String SHORTCUT_TEXT_GOLD = "#FFB800FF";
    private static final String SHORTCUT_TEXT_WHITE = "#FFFFFFF2";

    private static final String[] OVERLAY_ID_FIELD_CANDIDATES = {"overlay_id", "overlayId", "id", "a"};
    private static final String[] SECTION_TITLE_FIELD_CANDIDATES = {"a", "title", "section"};

    private static final Field NO_FIELD_SENTINEL;
    private static final ConcurrentHashMap<Class<?>, Field> OVERLAY_ID_FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Field> SECTION_TITLE_FIELD_CACHE = new ConcurrentHashMap<>();

    private static volatile boolean nativeBuildersResolved;
    private static volatile Method cachedCaptionFactoryMethod;
    private static volatile Constructor<?> cachedSectionCtor;

    private static volatile Object cachedKotlinUnit;
    private static volatile Handler cachedMainHandler;

    static {
        Field sentinel;
        try {
            sentinel = LocketCaptionSheetBridge.class.getDeclaredField("LOG_TAG");
        } catch (NoSuchFieldException e) {
            throw new ExceptionInInitializerError(e);
        }
        NO_FIELD_SENTINEL = sentinel;
    }

    private LocketCaptionSheetBridge() {}

    /**
     * Hooked at entry of {@code Lst2.h} on {@code p1} ({@code List<Lze2>}, the Captions picker
     * bottom sheet section list — NOT used by the Capture Review pager).
     *
     * <p>Prepends a native {@code Lze2("Locket Extra", items)} section built via Locket 2.5.2's
     * {@code Lmn9.Z} helper. Idempotent across Compose recompositions: if {@code "Locket Extra"}
     * is already present in {@code existingSections}, returns {@code existingSections} unchanged.
     * When paused, strips any previously injected {@code "Locket Extra"} section.
     */
    public static List<?> prependShortcutsSection(List<?> existingSections) {
        return prependShortcutsSection(existingSections,
                LocketCaptionSheetBridge::buildNativeShortcutsSection, LocketCaptionSheetBridge::readSectionTitle);
    }

    static List<?> prependShortcutsSection(
            List<?> existingSections,
            Supplier<Object> shortcutsSectionFactory,
            Function<Object, String> sectionTitleExtractor) {
        if (existingSections == null) {
            return null;
        }
        boolean hasExistingShortcutSection = containsShortcutSection(existingSections, sectionTitleExtractor);
        if (LocketSettings.isPaused()) {
            if (!hasExistingShortcutSection) {
                return existingSections;
            }
            List<Object> stripped = new ArrayList<>(existingSections.size());
            for (Object section : existingSections) {
                if (!SHORTCUT_SECTION_TITLE.equals(extractTitleSafe(section, sectionTitleExtractor))) {
                    stripped.add(section);
                }
            }
            return stripped;
        }
        if (hasExistingShortcutSection) {
            return existingSections;
        }
        Object shortcutsSection = shortcutsSectionFactory == null ? null : shortcutsSectionFactory.get();
        if (shortcutsSection == null) {
            return existingSections;
        }
        List<Object> prepended = new ArrayList<>(existingSections.size() + 1);
        prepended.add(shortcutsSection);
        prepended.addAll(existingSections);
        return prepended;
    }

    private static boolean containsShortcutSection(List<?> sections, Function<Object, String> sectionTitleExtractor) {
        for (Object section : sections) {
            if (SHORTCUT_SECTION_TITLE.equals(extractTitleSafe(section, sectionTitleExtractor))) {
                return true;
            }
        }
        return false;
    }

    private static String extractTitleSafe(Object section, Function<Object, String> sectionTitleExtractor) {
        if (section == null || sectionTitleExtractor == null) {
            return null;
        }
        try {
            return sectionTitleExtractor.apply(section);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object buildNativeShortcutsSection() {
        if (LocketSettings.isPaused()) {
            return null;
        }
        boolean wantCustom = LocketSettings.CUSTOM_CAPTIONS_STUDIO.isApplied();
        boolean wantLocation = LocketSettings.LOCATION_SPOOF_ENABLED.isApplied();
        boolean wantStreak = LocketSettings.STREAK_SPOOF_ENABLED.isApplied();
        boolean wantTime = LocketSettings.TIME_SPOOF_ENABLED.isApplied();
        if (!wantCustom && !wantLocation && !wantStreak && !wantTime) {
            return null;
        }
        try {
            ensureNativeBuildersResolved();
            Method captionFactory = cachedCaptionFactoryMethod;
            Constructor<?> sectionCtor = cachedSectionCtor;
            if (captionFactory == null || sectionCtor == null) {
                return null;
            }
            List<String> bgColors = Arrays.asList(SHORTCUT_BG_TOP, SHORTCUT_BG_BOTTOM);
            List<Object> items = new ArrayList<>(4);
            if (wantCustom) {
                addIfNonNull(
                        items,
                        buildNativeShortcutItem(
                                captionFactory,
                                ID_CUSTOM_CAPTIONS,
                                LocketStrings.t("locket.custom_captions"),
                                "\u2728",
                                bgColors,
                                SHORTCUT_TEXT_GOLD));
            }
            if (wantLocation) {
                addIfNonNull(
                        items,
                        buildNativeShortcutItem(
                                captionFactory,
                                ID_SPOOF_LOCATION,
                                LocketStrings.t("locket.location_spoofer"),
                                "\uD83D\uDCCD",
                                bgColors,
                                SHORTCUT_TEXT_WHITE));
            }
            if (wantStreak) {
                addIfNonNull(
                        items,
                        buildNativeShortcutItem(
                                captionFactory,
                                ID_SPOOF_STREAK,
                                LocketStrings.t("locket.streak_spoofer"),
                                "\uD83D\uDD25",
                                bgColors,
                                SHORTCUT_TEXT_WHITE));
            }
            if (wantTime) {
                addIfNonNull(
                        items,
                        buildNativeShortcutItem(
                                captionFactory,
                                ID_SPOOF_TIME,
                                LocketStrings.t("locket.time_spoofer"),
                                "\u23F0",
                                bgColors,
                                SHORTCUT_TEXT_WHITE));
            }
            if (items.isEmpty()) {
                return null;
            }
            return sectionCtor.newInstance(SHORTCUT_SECTION_TITLE, items);
        } catch (Throwable error) {
            LocketLogger.w(LOG_TAG, "Failed to build native Locket Extra picker section", error);
            return null;
        }
    }

    private static void addIfNonNull(List<Object> items, Object item) {
        if (item != null) {
            items.add(item);
        }
    }

    private static Object buildNativeShortcutItem(Method captionFactory, String fullOverlayId, String label,
            String emoji, List<String> gradientColors, String textColorHex)
            throws Exception {
        // Lmn9.Z(String idSuffix, String text, String emoji, List<String> gradientColors,
        //        String textColorHex) prepends "caption:" to idSuffix.
        String idSuffix = stripCaptionPrefix(fullOverlayId);
        return captionFactory.invoke(null, idSuffix, label, emoji, gradientColors, textColorHex);
    }

    static String stripCaptionPrefix(String overlayId) {
        if (overlayId != null && overlayId.startsWith(CAPTION_ID_PREFIX)) {
            return overlayId.substring(CAPTION_ID_PREFIX.length());
        }
        return overlayId == null ? "" : overlayId;
    }

    private static void ensureNativeBuildersResolved() {
        if (nativeBuildersResolved) {
            return;
        }
        synchronized (LocketCaptionSheetBridge.class) {
            if (nativeBuildersResolved) {
                return;
            }
            try {
                Class<?> factoryClass = Class.forName("jo9");
                Method factoryMethod = factoryClass.getDeclaredMethod("Z", String.class, String.class, String.class,
                        List.class, String.class);
                factoryMethod.setAccessible(true);
                Class<?> sectionClass = Class.forName("qf2");
                Constructor<?> ctor = sectionClass.getDeclaredConstructor(String.class, List.class);
                ctor.setAccessible(true);
                cachedCaptionFactoryMethod = factoryMethod;
                cachedSectionCtor = ctor;
            } catch (Throwable error) {
                LocketLogger.w(LOG_TAG, "Unable to resolve Locket 2.5.2 Lmn9.Z / Lze2 builders", error);
            }
            nativeBuildersResolved = true;
        }
    }

    static String readSectionTitle(Object section) {
        if (section == null) {
            return null;
        }
        Class<?> type = section.getClass();
        Field field = SECTION_TITLE_FIELD_CACHE.get(type);
        if (field == null) {
            field = resolveStringField(type, SECTION_TITLE_FIELD_CANDIDATES);
            SECTION_TITLE_FIELD_CACHE.put(type, field);
        }
        if (field == NO_FIELD_SENTINEL) {
            return null;
        }
        try {
            Object value = field.get(section);
            return value instanceof String ? (String) value : null;
        } catch (IllegalAccessException ignored) {
            return null;
        }
    }

    /**
     * Returns {@code true} if {@code overlayId} is one of our injected shortcut sentinel IDs.
     */
    public static boolean isShortcutId(String overlayId) {
        return ID_CUSTOM_CAPTIONS.equals(overlayId)
                || ID_SPOOF_LOCATION.equals(overlayId)
                || ID_SPOOF_STREAK.equals(overlayId)
                || ID_SPOOF_TIME.equals(overlayId);
    }

    /**
     * Extracts the {@code overlay_id} string from a caption selection argument.
     *
     * <p>In Locket 2.5.2 ({@code Lbf.invoke} case 18), {@code Lst2.h}'s {@code onSelect}
     * {@code Function1} receives {@code Lfe2.a} directly as a {@link String}. For defensive
     * resilience and unit testing, this also supports {@code CaptionOption} objects exposing
     * {@code overlay_id}, {@code overlayId}, {@code id}, or obfuscated {@code a:String}.
     */
    public static String extractOverlayId(Object captionItem) {
        if (captionItem == null) {
            return null;
        }
        if (captionItem instanceof CharSequence) {
            return captionItem.toString();
        }
        Class<?> type = captionItem.getClass();
        Field field = OVERLAY_ID_FIELD_CACHE.get(type);
        if (field == null) {
            field = resolveOverlayIdField(type);
            OVERLAY_ID_FIELD_CACHE.put(type, field);
        }
        if (field == NO_FIELD_SENTINEL) {
            return null;
        }
        try {
            Object value = field.get(captionItem);
            return value instanceof String ? (String) value : null;
        } catch (IllegalAccessException ignored) {
            return null;
        }
    }

    private static Field resolveOverlayIdField(Class<?> type) {
        return resolveStringField(type, OVERLAY_ID_FIELD_CANDIDATES);
    }

    private static Field resolveStringField(Class<?> type, String[] candidates) {
        for (String name : candidates) {
            for (Class<?> current = type;
                    current != null && current != Object.class;
                    current = current.getSuperclass()) {
                try {
                    Field candidate = current.getDeclaredField(name);
                    if (!Modifier.isStatic(candidate.getModifiers()) && candidate.getType() == String.class) {
                        candidate.setAccessible(true);
                        return candidate;
                    }
                } catch (NoSuchFieldException ignored) {
                }
            }
        }
        return NO_FIELD_SENTINEL;
    }

    /**
     * Checks whether {@code selectionArg} is one of our shortcut sentinels; if so, invokes
     * {@code actionDispatcher} (unless paused) and returns {@code true} so the caller never
     * forwards the sentinel to stock Locket state.
     */
    public static boolean tryHandleSelection(Object selectionArg, Consumer<String> actionDispatcher) {
        String overlayId = extractOverlayId(selectionArg);
        if (!isShortcutId(overlayId)) {
            return false;
        }
        if (!LocketSettings.isPaused() && actionDispatcher != null) {
            actionDispatcher.accept(overlayId);
        }
        return true;
    }

    /**
     * Wraps {@code Lst2.h}'s {@code p3} ({@code Function1 onSelect}) so sentinel shortcut taps
     * dismiss the sheet and open the corresponding native dialog instead of forwarding to stock
     * caption selection.
     */
    public static Object wrapOnSelect(Object onSelectFunction1, Object onDismissFunction0) {
        return wrapOnSelect(onSelectFunction1, onDismissFunction0, LocketCaptionSheetBridge::dispatchShortcut);
    }

    static Object wrapOnSelect(Object onSelectFunction1, Object onDismissFunction0, Consumer<String> actionDispatcher) {
        if (onSelectFunction1 == null) {
            return null;
        }
        // Compose recompositions pass the already-wrapped Function1 back into Lst2.h via Lme2.
        // Update onDismiss in place and return the same proxy to avoid nested proxies and
        // preserve Compose reference stability.
        if (Proxy.isProxyClass(onSelectFunction1.getClass())) {
            InvocationHandler existing = Proxy.getInvocationHandler(onSelectFunction1);
            if (existing instanceof OnSelectHandler) {
                OnSelectHandler handler = (OnSelectHandler) existing;
                handler.onDismiss = onDismissFunction0;
                if (actionDispatcher != null) {
                    handler.actionDispatcher = actionDispatcher;
                }
                return onSelectFunction1;
            }
        }
        try {
            Class<?>[] interfaces = collectInterfaces(onSelectFunction1.getClass());
            if (interfaces.length == 0) {
                return onSelectFunction1;
            }
            OnSelectHandler handler = new OnSelectHandler(onSelectFunction1, onDismissFunction0, actionDispatcher);
            return Proxy.newProxyInstance(onSelectFunction1.getClass().getClassLoader(), interfaces, handler);
        } catch (Throwable error) {
            LocketLogger.w(LOG_TAG, "Failed to wrap caption sheet onSelect", error);
            return onSelectFunction1;
        }
    }

    private static Class<?>[] collectInterfaces(Class<?> type) {
        LinkedHashSet<Class<?>> collected = new LinkedHashSet<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Class<?> iface : current.getInterfaces()) {
                collected.add(iface);
            }
        }
        return collected.toArray(new Class<?>[0]);
    }

    private static void invokeDismiss(Object onDismiss) {
        if (onDismiss == null) {
            return;
        }
        try {
            Method invoke = onDismiss.getClass().getMethod("invoke");
            invoke.setAccessible(true);
            invoke.invoke(onDismiss);
        } catch (Throwable ignored) {
        }
    }

    private static void dispatchShortcut(String overlayId) {
        if (overlayId == null || LocketSettings.isPaused()) {
            return;
        }
        Runnable openTask = () -> {
            Activity host = LocketExtraEntry.getResumedActivity();
            if (host == null || host.isFinishing() || host.isDestroyed()) {
                LocketLogger.w(LOG_TAG, "No active Activity to open shortcut: " + overlayId);
                return;
            }
            if (ID_CUSTOM_CAPTIONS.equals(overlayId)) {
                LocketCustomCaptionsDialog.show(host, null);
            } else if (ID_SPOOF_LOCATION.equals(overlayId)) {
                LocketSpoofDialogs.showLocationSpoofer(host, null);
            } else if (ID_SPOOF_STREAK.equals(overlayId)) {
                LocketSpoofDialogs.showStreakSpoofer(host, null);
            } else if (ID_SPOOF_TIME.equals(overlayId)) {
                LocketSpoofDialogs.showTimeSpoofer(host, null);
            }
        };
        try {
            // Post to main looper so Compose finishes dismissing the Captions sheet before the
            // native dark bottom sheet animates in.
            Handler h = cachedMainHandler;
            if (h == null) {
                Looper main = Looper.getMainLooper();
                if (main != null) {
                    h = new Handler(main);
                    cachedMainHandler = h;
                }
            }
            if (h != null) {
                h.post(openTask);
            } else {
                openTask.run();
            }
        } catch (Throwable ignored) {
            openTask.run();
        }
    }

    /**
     * Resolves Kotlin's singleton {@code Unit} instance across both unobfuscated JVM tests
     * ({@code kotlin.Unit.INSTANCE}) and R8-obfuscated Locket 2.5.2 ({@code Lkotlin/Unit;->a}).
     */
    static Object resolveKotlinUnit() {
        Object cached = cachedKotlinUnit;
        if (cached != null) {
            return cached;
        }
        synchronized (LocketCaptionSheetBridge.class) {
            cached = cachedKotlinUnit;
            if (cached != null) {
                return cached;
            }
            Object resolved = null;
            try {
                Class<?> unitClass = Class.forName("kotlin.Unit");
                for (String fieldName : new String[] {"INSTANCE", "a"}) {
                    try {
                        Field f = unitClass.getDeclaredField(fieldName);
                        if (Modifier.isStatic(f.getModifiers()) && unitClass.isAssignableFrom(f.getType())) {
                            f.setAccessible(true);
                            resolved = f.get(null);
                            if (resolved != null) {
                                break;
                            }
                        }
                    } catch (NoSuchFieldException ignored) {
                    }
                }
                if (resolved == null) {
                    for (Field f : unitClass.getDeclaredFields()) {
                        if (Modifier.isStatic(f.getModifiers()) && unitClass.isAssignableFrom(f.getType())) {
                            f.setAccessible(true);
                            resolved = f.get(null);
                            if (resolved != null) {
                                break;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            if (resolved != null) {
                cachedKotlinUnit = resolved;
            }
            return resolved;
        }
    }

    private static final class OnSelectHandler implements InvocationHandler {
        final Object delegate;
        volatile Object onDismiss;
        volatile Consumer<String> actionDispatcher;

        OnSelectHandler(Object delegate, Object onDismiss, Consumer<String> actionDispatcher) {
            this.delegate = delegate;
            this.onDismiss = onDismiss;
            this.actionDispatcher = actionDispatcher;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if ("equals".equals(name) && method.getParameterCount() == 1) {
                Object other = args == null ? null : args[0];
                if (other == proxy) {
                    return true;
                }
                if (other == null) {
                    return false;
                }
                if (Proxy.isProxyClass(other.getClass())) {
                    InvocationHandler otherHandler = Proxy.getInvocationHandler(other);
                    if (otherHandler instanceof OnSelectHandler) {
                        OnSelectHandler that = (OnSelectHandler) otherHandler;
                        return delegate.equals(that.delegate) && Objects.equals(onDismiss, that.onDismiss);
                    }
                }
                return false;
            }
            if ("hashCode".equals(name) && method.getParameterCount() == 0) {
                return delegate.hashCode();
            }
            if ("toString".equals(name) && method.getParameterCount() == 0) {
                return "LocketCaptionSheetOnSelect(" + delegate + ")";
            }
            if ("invoke".equals(name) && args != null && args.length == 1) {
                if (tryHandleSelection(args[0], actionDispatcher)) {
                    invokeDismiss(onDismiss);
                    return resolveKotlinUnit();
                }
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException error) {
                throw error.getTargetException();
            }
        }
    }
}
