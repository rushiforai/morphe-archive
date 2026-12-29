/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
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
// Pure-Java builder, serializer, and WCAG auto-contrast helper for Custom Captions Studio.

package me.toidicakhia.extension.locket.captions;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Pure-Java payload generator and sanitizer for user-defined {@code ⭐ Custom} gradient caption
 * cards merged into Locket's {@code overlay_items} remote-config catalog.
 *
 * <p>Adapted from {@code ryuuseiakira/locket-patches} / {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketCaptionPresets {

    private static final String LOG_TAG = "LocketCaptionPresets";

    public static final int MAX_CUSTOM_CARDS = 16;
    public static final int MAX_EMOJI_LENGTH = 12;
    public static final int MAX_TEXT_LENGTH = 48;
    public static final String CUSTOM_SECTION_TITLE = "\u2B50 Custom";
    public static final String DEFAULT_TEXT_COLOR = "#FFFFFFE6";
    public static final String AUTO_DARK_TEXT_COLOR = "#101010E6";

    // Verified in Locket 2.5.2 Ln3e.a(...) (22 params):
    // bit 17 (0x020000) = q:List<Lze2>, bit 18 (0x040000) = r:String selectedCaptionId.
    // All other bits (0..21) set to 1 -> 0x3fffff & ~(0x020000 | 0x040000) = 0x39ffff.
    private static final int SEND_UI_COPY_MASK_SECTIONS_AND_SELECTED = 0x39ffff;
    private static final int SEND_UI_COPY_PARAM_COUNT = 22;

    private static volatile String patchCustomPresetsSpec = "";
    private static volatile WeakReference<Object> sendViewModelRef = new WeakReference<>(null);

    private static volatile boolean nativeLiveHandlesResolved;
    private static volatile Method cachedCaptionFactoryMethod;
    private static volatile Constructor<?> cachedSectionCtor;
    private static volatile Constructor<?> cachedCaptionItemCtor;
    private static volatile Constructor<?> cachedStyleCtor;
    private static volatile Object cachedDecorativeKind;
    private static volatile Method cachedSendUiCopyMethod;

    public static final class CustomCard {
        public final String emoji;
        public final String text;
        public final String fromHex;
        public final String midHex;
        public final String toHex;
        public final String textColorHex;

        public CustomCard(String emoji, String text, String fromHex, String toHex) {
            this(emoji, text, fromHex, "", toHex, DEFAULT_TEXT_COLOR);
        }

        public CustomCard(String emoji, String text, String fromHex, String midHex, String toHex, String textColorHex) {
            this.emoji = sanitizeCaptionField(emoji, MAX_EMOJI_LENGTH);
            this.text = sanitizeCaptionField(text, MAX_TEXT_LENGTH);
            this.fromHex = isHexColor(fromHex) ? fromHex.trim() : "#232526";
            this.midHex = isHexColor(midHex) ? midHex.trim() : "";
            this.toHex = isHexColor(toHex) ? toHex.trim() : "#414345";
            this.textColorHex = isHexColor(textColorHex) ? textColorHex.trim() : DEFAULT_TEXT_COLOR;
        }

        /**
         * Returns {@code true} when this card displays a leading emoji icon.
         */
        public boolean hasEmoji() {
            return !emoji.isEmpty();
        }

        /**
         * Returns 2 ARGB ints for 2-stop cards or 3 ARGB ints for 3-stop cards.
         */
        public int[] toGradientColors() {
            int start = parseCssColorInt(fromHex, 0xFF232526);
            int end = parseCssColorInt(toHex, 0xFF414345);
            if (midHex != null && !midHex.isEmpty()) {
                int mid = parseCssColorInt(midHex, start);
                return new int[] {start, mid, end};
            }
            return new int[] {start, end};
        }

        /**
         * Returns the parsed Android ARGB int for {@link #textColorHex}.
         */
        public int toTextColorInt() {
            return parseCssColorInt(textColorHex, 0xE6FFFFFF);
        }
    }

    private LocketCaptionPresets() {}

    /**
     * Called from {@code LocketApplication.onCreate} when patch-time custom cards are provided.
     */
    public static void setPatchCustomPresets(String spec) {
        patchCustomPresetsSpec = sanitizeCustomSpec(spec);
    }

    public static String getPatchCustomPresets() {
        return patchCustomPresetsSpec;
    }

    /**
     * Captures the live Locket 2.5.2 SendViewModel ({@code Ld1e}) instance on constructor return
     * so Custom Captions Studio can push updated {@code ⭐ Custom} sections into
     * {@code Ld1e.i:Liue} ({@code MutableStateFlow<Ln3e>}) without requiring an app restart.
     */
    public static void captureSendViewModel(Object sendViewModel) {
        if (sendViewModel == null) {
            sendViewModelRef = new WeakReference<>(null);
            return;
        }
        sendViewModelRef = new WeakReference<>(sendViewModel);
    }

    /**
     * Returns {@code true} when a live {@code Ld1e} SendViewModel is retained and its
     * {@code MutableStateFlow<Ln3e>} holds a populated caption sections list ({@code Ln3e.q}).
     */
    public static boolean isLiveSyncAvailable() {
        Object vm = sendViewModelRef.get();
        if (vm == null) {
            return false;
        }
        try {
            Object stateFlow = readField(vm, "i");
            if (stateFlow == null) {
                return false;
            }
            Object currentState = invokeGetValue(stateFlow);
            if (currentState == null) {
                return false;
            }
            Object sectionsObj = readField(currentState, "q");
            return sectionsObj instanceof List && !((List<?>) sectionsObj).isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Pure-JVM helper that returns a new list containing every element of {@code existing} except
     * any prior {@link #CUSTOM_SECTION_TITLE} section, preserving index 0 ({@code "General"}) and
     * all stock section order, and appends {@code newCustomSection} at the END when non-null.
     */
    public static <T> List<T> replaceCustomSectionInList(
            List<T> existing, Function<T, String> titleFn, T newCustomSection) {
        int capacity = (existing == null ? 0 : existing.size()) + (newCustomSection != null ? 1 : 0);
        List<T> out = new ArrayList<>(capacity);
        if (existing != null) {
            for (T entry : existing) {
                if (entry == null) {
                    continue;
                }
                String title = null;
                if (titleFn != null) {
                    try {
                        title = titleFn.apply(entry);
                    } catch (Throwable ignored) {
                    }
                }
                if (CUSTOM_SECTION_TITLE.equals(title)) {
                    continue;
                }
                out.add(entry);
            }
        }
        if (newCustomSection != null) {
            out.add(newCustomSection);
        }
        return out;
    }

    /**
     * Rebuilds the native {@code Lze2("⭐ Custom", items)} section from the current settings and
     * emits an updated {@code Ln3e} into {@code Ld1e.i:Liue} via {@code Ln3e.a(..., 0x39ffff)} +
     * {@code Liue.m(null, updated)}, refreshing both the Capture Review caption pager and the
     * Captions picker bottom sheet live without touching index 0 ({@code "General"}).
     *
     * @return {@code true} if live state was updated, or {@code false} if {@code Ld1e} is absent,
     *         uninitialized, or GC'd (caller should show the restart fallback notice).
     */
    public static boolean pushLiveCustomCaptions() {
        Object vm = sendViewModelRef.get();
        if (vm == null) {
            return false;
        }
        try {
            Object stateFlow = readField(vm, "i");
            if (stateFlow == null) {
                return false;
            }
            Object currentState = invokeGetValue(stateFlow);
            if (currentState == null) {
                return false;
            }
            Object rawSections = readField(currentState, "q");
            if (!(rawSections instanceof List)) {
                return false;
            }
            @SuppressWarnings("unchecked")
            List<Object> existingSections = (List<Object>) rawSections;
            if (existingSections.isEmpty()) {
                // Stock caption sections ("General", etc.) have not loaded yet; never emit a
                // partial list that would place "⭐ Custom" at index 0.
                return false;
            }

            List<Object> updatedSections = mergeCustomSection(existingSections,
                    LocketCaptionPresets::buildNativeCustomSection, LocketCaptionPresets::readNativeSectionTitle);
            if (updatedSections == null) {
                return false;
            }

            Object selectedObj = readField(currentState, "r");
            String currentSelected = selectedObj instanceof String ? (String) selectedObj : null;
            String resolvedSelected = resolveSelectedCaptionId(updatedSections, currentSelected);

            Object updatedState = invokeSendUiCopy(currentState, updatedSections, resolvedSelected);
            if (updatedState == null) {
                return false;
            }
            return emitStateFlowValue(stateFlow, updatedState);
        } catch (Throwable error) {
            LocketLogger.w(LOG_TAG, "Failed to push live custom captions to SendViewModel", error);
            return false;
        }
    }

    /**
     * Hooked where Locket stores each caption section list it emits, so the list always carries
     * the currently saved cards. Returns {@code sections} unchanged when they cannot be merged.
     */
    public static List<?> mergeCustomSection(List<?> sections) {
        if (sections == null || sections.isEmpty()) {
            return sections;
        }
        try {
            @SuppressWarnings("unchecked")
            List<Object> existing = (List<Object>) sections;
            List<Object> merged = mergeCustomSection(existing,
                    LocketCaptionPresets::buildNativeCustomSection, LocketCaptionPresets::readNativeSectionTitle);
            return merged == null ? sections : merged;
        } catch (Throwable error) {
            LocketLogger.w(LOG_TAG, "Failed to merge custom captions into emitted sections", error);
            return sections;
        }
    }

    /**
     * Returns {@code existing} with its custom section rebuilt from current settings, or
     * {@code null} when saved cards exist but the section could not be built.
     */
    static List<Object> mergeCustomSection(List<Object> existing,
            Function<List<CustomCard>, Object> sectionBuilder, Function<Object, String> titleFn) {
        Object newCustomSection = null;
        List<CustomCard> cards = shownCards();
        if (!cards.isEmpty()) {
            newCustomSection = sectionBuilder.apply(cards);
            if (newCustomSection == null) {
                return null;
            }
        }
        return replaceCustomSectionInList(existing, titleFn, newCustomSection);
    }

    /** Studio cards, then the ready-made battery card when it is on. */
    private static List<CustomCard> shownCards() {
        List<CustomCard> cards = new ArrayList<>();
        if (LocketSettings.isPaused()) {
            return cards;
        }
        if (LocketSettings.CUSTOM_CAPTIONS_STUDIO.isActive()) {
            cards.addAll(parseCustomCards(resolveEffectiveCustomPresets(LocketSettings.CUSTOM_CAPTIONS_SPEC.get())));
        }
        if (LocketSettings.BATTERY_TAG.isActive()) {
            cards.add(new CustomCard("\uD83D\uDD0B", LocketBatteryTag.PLACEHOLDER, "#1D976C", "#43B581"));
        }
        return cards;
    }

    /** Updates the review screen's captions if any of them shows the battery level. */
    static void refreshBattery() {
        for (CustomCard card : shownCards()) {
            if (card.text.contains(LocketBatteryTag.PLACEHOLDER)) {
                pushLiveCustomCaptions();
                return;
            }
        }
    }

    private static Object buildNativeCustomSection(List<CustomCard> cards) {
        ensureNativeLiveHandlesResolved();
        Method captionFactory = cachedCaptionFactoryMethod;
        Constructor<?> sectionCtor = cachedSectionCtor;
        if (captionFactory == null || sectionCtor == null || cachedCaptionItemCtor == null
                || cachedDecorativeKind == null || cachedStyleCtor == null) {
            return null;
        }
        try {
            List<Object> items = new ArrayList<>(cards.size());
            for (int idx = 0; idx < cards.size(); idx++) {
                CustomCard card = cards.get(idx);
                Object item = buildNativeCustomItem(captionFactory, idx, card);
                if (item != null) {
                    items.add(item);
                }
            }
            if (items.isEmpty()) {
                return null;
            }
            return sectionCtor.newInstance(CUSTOM_SECTION_TITLE, items);
        } catch (Throwable error) {
            LocketLogger.w(LOG_TAG, "Failed to construct native ⭐ Custom Lze2 section", error);
            return null;
        }
    }

    private static Object buildNativeCustomItem(Method captionFactory, int idx, CustomCard card) throws Exception {
        List<String> colors = new ArrayList<>(3);
        colors.add(card.fromHex);
        if (card.midHex != null && !card.midHex.isEmpty()) {
            colors.add(card.midHex);
        }
        colors.add(card.toHex);

        String idSuffix = "custom_" + idx;
        if (!card.hasEmoji()
                && cachedCaptionItemCtor != null
                && cachedStyleCtor != null
                && cachedDecorativeKind != null) {
            Object style = cachedStyleCtor.newInstance(LocketBatteryTag.fill(card.text), card.textColorHex, 1.0d, colors, null, null, null);
            return cachedCaptionItemCtor.newInstance("caption:" + idSuffix, cachedDecorativeKind, style, null);
        }
        // Lmn9.Z(String idSuffix, String text, String emoji, List<String> gradientColors,
        //        String textColorHex) prefixes "caption:" onto idSuffix.
        return captionFactory.invoke(null, idSuffix, LocketBatteryTag.fill(card.text), card.emoji, colors, card.textColorHex);
    }

    private static String resolveSelectedCaptionId(List<Object> sections, String currentSelected) {
        String firstId = null;
        Set<String> availableIds = new HashSet<>();
        for (Object section : sections) {
            if (section == null) {
                continue;
            }
            Object rawItems = readField(section, "b");
            if (!(rawItems instanceof List)) {
                continue;
            }
            for (Object item : (List<?>) rawItems) {
                if (item == null) {
                    continue;
                }
                Object idObj = readField(item, "a");
                if (idObj instanceof String) {
                    String id = (String) idObj;
                    if (firstId == null) {
                        firstId = id;
                    }
                    availableIds.add(id);
                }
            }
        }
        if (currentSelected != null && availableIds.contains(currentSelected)) {
            return currentSelected;
        }
        return firstId;
    }

    private static Object invokeSendUiCopy(Object currentState, List<Object> updatedSections, String resolvedSelectedId)
            throws Exception {
        Method copyMethod = resolveSendUiCopyMethod(currentState.getClass());
        if (copyMethod == null) {
            return null;
        }
        Object[] args = new Object[] {
            currentState, // 0: Ln3e
            null, // 1: List
            null, // 2: Set
            Boolean.FALSE, // 3: Z
            Boolean.FALSE, // 4: Z
            Boolean.FALSE, // 5: Z
            Boolean.FALSE, // 6: Z
            Boolean.FALSE, // 7: Z
            Boolean.FALSE, // 8: Z
            null, // 9: String
            0, // 10: I
            0, // 11: I
            0L, // 12: J
            null, // 13: LocalDate
            null, // 14: Lt3d
            null, // 15: Lznb
            Boolean.FALSE, // 16: Z
            updatedSections, // 17: List<Lze2> (q, bit 0x020000)
            resolvedSelectedId, // 18: String (r, bit 0x040000)
            null, // 19: List
            null, // 20: String
            SEND_UI_COPY_MASK_SECTIONS_AND_SELECTED // 21: I (0x39ffff)
        };
        return copyMethod.invoke(null, args);
    }

    private static Method resolveSendUiCopyMethod(Class<?> stateClass) {
        Method cached = cachedSendUiCopyMethod;
        if (cached != null && cached.getDeclaringClass() == stateClass) {
            return cached;
        }
        for (Method method : stateClass.getDeclaredMethods()) {
            if (!"a".equals(method.getName())) {
                continue;
            }
            if (!Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (method.getParameterCount() != SEND_UI_COPY_PARAM_COUNT) {
                continue;
            }
            if (method.getReturnType() != stateClass) {
                continue;
            }
            Class<?>[] params = method.getParameterTypes();
            if (params[0] == stateClass
                    && params[17] == List.class
                    && params[18] == String.class
                    && params[21] == int.class) {
                method.setAccessible(true);
                cachedSendUiCopyMethod = method;
                return method;
            }
        }
        return null;
    }

    private static Object invokeGetValue(Object stateFlow) throws Exception {
        Method getValue = stateFlow.getClass().getMethod("getValue");
        getValue.setAccessible(true);
        return getValue.invoke(stateFlow);
    }

    private static boolean emitStateFlowValue(Object stateFlow, Object updatedState) throws Exception {
        Class<?> flowClass = stateFlow.getClass();
        try {
            Method emit = flowClass.getMethod("m", Object.class, Object.class);
            emit.setAccessible(true);
            emit.invoke(stateFlow, null, updatedState);
            return true;
        } catch (NoSuchMethodException ignored) {
        }
        for (String name : new String[] {"l", "setValue"}) {
            try {
                Method setter = flowClass.getMethod(name, Object.class);
                setter.setAccessible(true);
                setter.invoke(stateFlow, updatedState);
                return true;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return false;
    }

    private static String readNativeSectionTitle(Object section) {
        Object value = readField(section, "a");
        return value instanceof String ? (String) value : null;
    }

    private static Object readField(Object target, String fieldName) {
        if (target == null || fieldName == null) {
            return null;
        }
        for (Class<?> current = target.getClass();
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            try {
                Field f = current.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
            } catch (IllegalAccessException ignored) {
                return null;
            }
        }
        return null;
    }

    private static void ensureNativeLiveHandlesResolved() {
        if (nativeLiveHandlesResolved) {
            return;
        }
        synchronized (LocketCaptionPresets.class) {
            if (nativeLiveHandlesResolved) {
                return;
            }
            try {
                Class<?> factoryClass = Class.forName("jo9");
                Method factoryMethod = factoryClass.getDeclaredMethod("Z", String.class, String.class, String.class,
                        List.class, String.class);
                factoryMethod.setAccessible(true);
                Class<?> sectionClass = Class.forName("qf2");
                Constructor<?> sectionCtor = sectionClass.getDeclaredConstructor(String.class, List.class);
                sectionCtor.setAccessible(true);
                cachedCaptionFactoryMethod = factoryMethod;
                cachedSectionCtor = sectionCtor;
            } catch (Throwable error) {
                LocketLogger.w(LOG_TAG, "Unable to resolve Lmn9.Z / Lze2 live caption builders", error);
            }
            try {
                Class<?> fe2Class = Class.forName("ve2");
                Class<?> qd2Class = Class.forName("ge2");
                Class<?> wz3Class = Class.forName("m04");
                Class<?> zz3Class = Class.forName("p04");
                Class<?> xz3Class = Class.forName("n04");
                Field decorativeField = qd2Class.getDeclaredField("c");
                decorativeField.setAccessible(true);
                Object decorativeKind = decorativeField.get(null);
                Constructor<?> styleCtor = wz3Class.getDeclaredConstructor(String.class, String.class, double.class,
                        List.class, zz3Class, xz3Class, String.class);
                styleCtor.setAccessible(true);
                Constructor<?> itemCtor =
                        fe2Class.getDeclaredConstructor(String.class, qd2Class, wz3Class, String.class);
                itemCtor.setAccessible(true);
                cachedDecorativeKind = decorativeKind;
                cachedStyleCtor = styleCtor;
                cachedCaptionItemCtor = itemCtor;
            } catch (Throwable ignored) {
                // Optional no-emoji path; falls back to Lmn9.Z with empty emoji string.
            }
            nativeLiveHandlesResolved = true;
        }
    }

    /**
     * Sanitizes and normalizes a semicolon-separated custom caption spec under all safety caps.
     */
    public static String sanitizeCustomSpec(String rawSpec) {
        return serializeCustomCards(parseCustomCards(rawSpec));
    }

    /**
     * Merges user-saved studio cards with patch-time custom cards (capped cleanly at 16 on parse).
     */
    public static String resolveEffectiveCustomPresets(String userSavedSpec) {
        String patchSpec = patchCustomPresetsSpec;
        String userSpec = userSavedSpec == null ? "" : userSavedSpec.trim();
        if (userSpec.isEmpty()) {
            return patchSpec == null ? "" : patchSpec;
        }
        if (patchSpec == null || patchSpec.isEmpty()) {
            return userSpec;
        }
        return userSpec + ";" + patchSpec;
    }

    /**
     * Parses a semicolon-separated custom caption spec into structured {@link CustomCard} objects.
     */
    public static List<CustomCard> parseCustomCards(String customSpec) {
        List<CustomCard> out = new ArrayList<>();
        if (customSpec == null || customSpec.trim().isEmpty()) {
            return out;
        }
        String[] entries = customSpec.split(";");
        for (String raw : entries) {
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = trimmed.split("\\|", -1);
            String emoji;
            String text;
            String fromHex = "#232526";
            String toHex = "#414345";
            String midHex = "";
            String textColorHex = DEFAULT_TEXT_COLOR;
            if (parts.length >= 2) {
                emoji = parts[0].trim();
                text = parts[1].trim();
                if (parts.length >= 4 && isHexColor(parts[2].trim()) && isHexColor(parts[3].trim())) {
                    fromHex = parts[2].trim();
                    toHex = parts[3].trim();
                }
                if (parts.length >= 5) {
                    String candidateMid = parts[4].trim();
                    if (isHexColor(candidateMid)) {
                        midHex = candidateMid;
                    }
                }
                if (parts.length >= 6) {
                    String candidateText = parts[5].trim();
                    if (isHexColor(candidateText)) {
                        textColorHex = candidateText;
                    }
                }
            } else {
                emoji = "\u2728";
                text = trimmed;
            }
            if (text.isEmpty()) {
                continue;
            }
            CustomCard card = new CustomCard(emoji, text, fromHex, midHex, toHex, textColorHex);
            if (!card.text.isEmpty()) {
                out.add(card);
            }
            if (out.size() >= MAX_CUSTOM_CARDS) {
                break;
            }
        }
        return out;
    }

    /**
     * Serializes a {@link CustomCard} list back to the compact semicolon-separated spec string.
     */
    public static String serializeCustomCards(List<CustomCard> cards) {
        if (cards == null || cards.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(256);
        int written = 0;
        for (CustomCard c : cards) {
            if (c == null || c.text == null || c.text.trim().isEmpty()) {
                continue;
            }
            String cleanEmoji = sanitizeCaptionField(c.emoji, MAX_EMOJI_LENGTH);
            String cleanText = sanitizeCaptionField(c.text, MAX_TEXT_LENGTH);
            if (cleanText.isEmpty()) {
                continue;
            }
            if (written > 0) {
                sb.append(';');
            }
            String cleanFrom = isHexColor(c.fromHex) ? c.fromHex.trim() : "#232526";
            String cleanTo = isHexColor(c.toHex) ? c.toHex.trim() : "#414345";
            String cleanMid = isHexColor(c.midHex) ? c.midHex.trim() : "";
            String cleanTextColor = isHexColor(c.textColorHex) ? c.textColorHex.trim() : DEFAULT_TEXT_COLOR;
            boolean hasMid = !cleanMid.isEmpty();
            boolean hasCustomTextColor = !DEFAULT_TEXT_COLOR.equalsIgnoreCase(cleanTextColor);

            sb.append(cleanEmoji)
                    .append('|')
                    .append(cleanText)
                    .append('|')
                    .append(cleanFrom)
                    .append('|')
                    .append(cleanTo);
            if (hasMid || hasCustomTextColor) {
                sb.append('|').append(cleanMid);
                if (hasCustomTextColor) {
                    sb.append('|').append(cleanTextColor);
                }
            }
            written++;
            if (written >= MAX_CUSTOM_CARDS) {
                break;
            }
        }
        return sb.toString();
    }

    /**
     * Picks high-contrast caption text color ({@link #AUTO_DARK_TEXT_COLOR} on bright gradients,
     * {@link #DEFAULT_TEXT_COLOR} on dark or saturated gradients) using WCAG relative luminance
     * averaged across the active 2 or 3 gradient stops.
     */
    public static String pickAutoTextColor(String fromHex, String midHex, String toHex) {
        double sum = 0.0d;
        int count = 0;
        if (isHexColor(fromHex)) {
            sum += relativeLuminance(parseCssColorInt(fromHex, 0xFF232526));
            count++;
        }
        if (isHexColor(midHex)) {
            sum += relativeLuminance(parseCssColorInt(midHex, 0xFF232526));
            count++;
        }
        if (isHexColor(toHex)) {
            sum += relativeLuminance(parseCssColorInt(toHex, 0xFF414345));
            count++;
        }
        if (count == 0) {
            return DEFAULT_TEXT_COLOR;
        }
        double avgLum = sum / count;
        return avgLum >= 0.45d ? AUTO_DARK_TEXT_COLOR : DEFAULT_TEXT_COLOR;
    }

    /**
     * Pure-Java CSS hex parser supporting {@code #RRGGBB} and {@code #RRGGBBAA} (alpha last,
     * matching Locket's {@code text_color} convention such as {@code #FFFFFFE6} and
     * {@code #101010E6}) without relying on Android's {@code Color.parseColor}.
     */
    public static int parseCssColorInt(String hex, int fallback) {
        if (!isHexColor(hex)) {
            return fallback;
        }
        String t = hex.trim();
        try {
            if (t.length() == 7) {
                int rgb = Integer.parseInt(t.substring(1, 7), 16);
                return 0xFF000000 | rgb;
            }
            int rgb = Integer.parseInt(t.substring(1, 7), 16);
            int alpha = Integer.parseInt(t.substring(7, 9), 16);
            return (alpha << 24) | rgb;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /**
     * Builds the Locket 2.5.1 {@code overlay_items} section object for {@code customSpec}, or
     * returns {@code null} when {@code customSpec} yields 0 valid cards.
     */
    public static JSONObject buildCustomSection(String customSpec) {
        return buildSection(parseCustomCards(customSpec));
    }

    /** The section for every custom card that is switched on right now, or {@code null}. */
    public static JSONObject buildShownSection() {
        return buildSection(shownCards());
    }

    private static JSONObject buildSection(List<CustomCard> customCards) {
        if (customCards.isEmpty()) {
            return null;
        }
        try {
            JSONArray customItems = new JSONArray();
            for (int idx = 0; idx < customCards.size(); idx++) {
                CustomCard c = customCards.get(idx);
                JSONArray colors = new JSONArray();
                colors.put(c.fromHex);
                if (c.midHex != null && !c.midHex.isEmpty()) {
                    colors.put(c.midHex);
                }
                colors.put(c.toHex);

                JSONObject background = new JSONObject();
                background.put("colors", colors);

                JSONObject caption = new JSONObject();
                caption.put("background", background);
                if (c.hasEmoji()) {
                    JSONObject icon = new JSONObject();
                    icon.put("data", c.emoji);
                    icon.put("type", "emoji");
                    caption.put("icon", icon);
                }
                caption.put("max_lines", 1);
                caption.put("text", LocketBatteryTag.fill(c.text));
                caption.put("text_color", c.textColorHex);
                caption.put("type", "static_content");

                JSONObject card = new JSONObject();
                card.put("overlay_id", "caption:custom_" + idx);
                card.put("source", "remote");
                card.put("caption", caption);
                customItems.put(card);
            }
            JSONObject section = new JSONObject();
            section.put("section", CUSTOM_SECTION_TITLE);
            section.put("items", customItems);
            return section;
        } catch (JSONException ignored) {
            return null;
        }
    }

    /**
     * Returns a new {@link JSONArray} containing every element of {@code catalog} except sections
     * whose {@code "section"} title equals {@code sectionTitle}.
     */
    public static JSONArray removeSectionByTitle(JSONArray catalog, String sectionTitle) {
        JSONArray out = new JSONArray();
        if (catalog == null) {
            return out;
        }
        for (int i = 0; i < catalog.length(); i++) {
            Object entry = catalog.opt(i);
            if (entry instanceof JSONObject) {
                JSONObject obj = (JSONObject) entry;
                if (sectionTitle != null && sectionTitle.equals(obj.optString("section", ""))) {
                    continue;
                }
            }
            if (entry != null) {
                out.put(entry);
            }
        }
        return out;
    }

    private static double relativeLuminance(int argb) {
        double r = linearizeChannel((argb >> 16) & 0xFF);
        double g = linearizeChannel((argb >> 8) & 0xFF);
        double b = linearizeChannel(argb & 0xFF);
        return 0.2126d * r + 0.7152d * g + 0.0722d * b;
    }

    private static double linearizeChannel(int channel) {
        double s = channel / 255.0d;
        return s <= 0.03928d ? (s / 12.92d) : Math.pow((s + 0.055d) / 1.055d, 2.4d);
    }

    private static boolean isHexColor(String s) {
        if (s == null) {
            return false;
        }
        String t = s.trim();
        if ((t.length() != 7 && t.length() != 9) || t.charAt(0) != '#') {
            return false;
        }
        for (int i = 1; i < t.length(); i++) {
            char ch = t.charAt(i);
            boolean hex = (ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'f') || (ch >= 'A' && ch <= 'F');
            if (!hex) {
                return false;
            }
        }
        return true;
    }

    private static String sanitizeCaptionField(String raw, int maxLen) {
        if (raw == null || maxLen <= 0) {
            return "";
        }
        String trimmed = raw.trim();
        StringBuilder sb = new StringBuilder(Math.min(trimmed.length(), maxLen));
        for (int i = 0; i < trimmed.length() && sb.length() < maxLen; i++) {
            char c = trimmed.charAt(i);
            if (c == '|' || c == ';' || c < 0x20) {
                continue;
            }
            if (Character.isHighSurrogate(c)) {
                if (i + 1 < trimmed.length() && Character.isLowSurrogate(trimmed.charAt(i + 1))) {
                    if (sb.length() + 2 > maxLen) {
                        break;
                    }
                    sb.append(c);
                    sb.append(trimmed.charAt(i + 1));
                    i++;
                }
                continue;
            }
            if (Character.isLowSurrogate(c)) {
                continue;
            }
            sb.append(c);
        }
        return sb.toString().trim();
    }
}
