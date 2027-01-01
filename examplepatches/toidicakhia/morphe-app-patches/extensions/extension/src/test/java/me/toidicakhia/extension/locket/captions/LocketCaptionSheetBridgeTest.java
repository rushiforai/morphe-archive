/*
 * Copyright (C) 2026 toidicakhia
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
package me.toidicakhia.extension.locket.captions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketRuntime;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketCaptionSheetBridgeTest {

    private interface FakeFunction1 {
        Object invoke(Object arg);
    }

    private interface FakeFunction0 {
        Object invoke();
    }

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        resetState(prefs);
    }

    @AfterEach
    void tearDown() throws Exception {
        resetState(null);
    }

    @Test
    void addOverlayItemsKeepsGeneralAtIndexZeroDoesNotInjectLocketExtraAndAppendsCustom() throws Exception {
        LocketSettings.markApplied("locationSpoof");
        LocketSettings.markApplied("streakSpoof");
        LocketSettings.markApplied("customCaptionsStudio");
        prefs.edit().putString(
                LocketSettings.CUSTOM_CAPTIONS_SPEC.key(),
                "\u2615|Coffee|#111111|#222222"
        ).apply();

        String stockJson = "[{\"section\":\"General\",\"items\":[{\"overlay_id\":\"caption:standard\"}]}]";
        Map<String, String> values = new HashMap<>();
        values.put("overlay_items", stockJson);

        LocketRuntime.addOverlayItemsConfigConstant(values);
        LocketRuntime.addOverlayItemsConfigConstant(values);

        JSONArray catalog = new JSONArray(values.get("overlay_items"));
        assertEquals(2, catalog.length());
        assertEquals("General", catalog.getJSONObject(0).getString("section"));
        assertEquals(
                "caption:standard",
                catalog.getJSONObject(0).getJSONArray("items").getJSONObject(0).getString("overlay_id")
        );
        assertEquals(LocketCaptionPresets.CUSTOM_SECTION_TITLE, catalog.getJSONObject(1).getString("section"));

        // Verify no "Locket Extra" section was injected anywhere into overlay_items.
        for (int i = 0; i < catalog.length(); i++) {
            assertFalse(
                    LocketCaptionSheetBridge.SHORTCUT_SECTION_TITLE.equals(
                            catalog.getJSONObject(i).optString("section")
                    ),
                    "overlay_items must never contain Locket Extra shortcuts"
            );
        }

        // Even if only spoofer patches are applied (no custom captions / presets / holiday),
        // overlay_items must remain untouched so caption:standard stays at index 0.
        LocketSettings.unmarkApplied("customCaptionsStudio");
        Map<String, String> spoofOnlyValues = new HashMap<>();
        spoofOnlyValues.put("overlay_items", stockJson);
        LocketRuntime.addOverlayItemsConfigConstant(spoofOnlyValues);
        assertEquals(stockJson, spoofOnlyValues.get("overlay_items"));
        LocketSettings.markApplied("customCaptionsStudio");

        // When paused, overlay_items is left untouched.
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        Map<String, String> pausedValues = new HashMap<>();
        pausedValues.put("overlay_items", stockJson);
        LocketRuntime.addOverlayItemsConfigConstant(pausedValues);
        assertEquals(stockJson, pausedValues.get("overlay_items"));
    }

    @Test
    void prependShortcutsSectionIsIdempotentRespectsPauseAndPreservesStockOrder() {
        assertNull(LocketCaptionSheetBridge.prependShortcutsSection(
                null,
                () -> new FakeCaptionSection(LocketCaptionSheetBridge.SHORTCUT_SECTION_TITLE),
                LocketCaptionSheetBridge::readSectionTitle
        ));

        FakeCaptionSection general = new FakeCaptionSection("General");
        FakeCaptionSection decorative = new FakeCaptionSection("Decorative");
        List<FakeCaptionSection> stockSections = Arrays.asList(general, decorative);
        AtomicInteger factoryCalls = new AtomicInteger(0);

        List<?> firstPass = LocketCaptionSheetBridge.prependShortcutsSection(
                stockSections,
                () -> {
                    factoryCalls.incrementAndGet();
                    return new FakeCaptionSection(LocketCaptionSheetBridge.SHORTCUT_SECTION_TITLE);
                },
                LocketCaptionSheetBridge::readSectionTitle
        );
        assertNotNull(firstPass);
        assertEquals(3, firstPass.size());
        assertEquals(1, factoryCalls.get());
        assertEquals(
                LocketCaptionSheetBridge.SHORTCUT_SECTION_TITLE,
                LocketCaptionSheetBridge.readSectionTitle(firstPass.get(0))
        );
        assertSame(general, firstPass.get(1));
        assertSame(decorative, firstPass.get(2));

        // Second pass simulates Compose recomposition passing the already-prepended list back
        // into Lst2.h -> must be idempotent and never duplicate "Locket Extra".
        List<?> secondPass = LocketCaptionSheetBridge.prependShortcutsSection(
                firstPass,
                () -> {
                    factoryCalls.incrementAndGet();
                    return new FakeCaptionSection(LocketCaptionSheetBridge.SHORTCUT_SECTION_TITLE);
                },
                LocketCaptionSheetBridge::readSectionTitle
        );
        assertSame(firstPass, secondPass);
        assertEquals(1, factoryCalls.get(), "Recomposition must not rebuild shortcuts section");

        // When paused, an already-prepended list has "Locket Extra" stripped out, and a stock
        // list is returned untouched.
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        List<?> pausedFromPrepended = LocketCaptionSheetBridge.prependShortcutsSection(
                firstPass,
                () -> new FakeCaptionSection(LocketCaptionSheetBridge.SHORTCUT_SECTION_TITLE),
                LocketCaptionSheetBridge::readSectionTitle
        );
        assertEquals(2, pausedFromPrepended.size());
        assertSame(general, pausedFromPrepended.get(0));
        assertSame(decorative, pausedFromPrepended.get(1));

        List<?> pausedFromStock = LocketCaptionSheetBridge.prependShortcutsSection(
                stockSections,
                () -> new FakeCaptionSection(LocketCaptionSheetBridge.SHORTCUT_SECTION_TITLE),
                LocketCaptionSheetBridge::readSectionTitle
        );
        assertSame(stockSections, pausedFromStock);

        // Verify stripCaptionPrefix helper strips "caption:" for Lmn9.Z idSuffix argument.
        assertEquals(
                "extra_custom_captions",
                LocketCaptionSheetBridge.stripCaptionPrefix(LocketCaptionSheetBridge.ID_CUSTOM_CAPTIONS)
        );
        assertEquals("plain_id", LocketCaptionSheetBridge.stripCaptionPrefix("plain_id"));
    }

    @Test
    void replaceCustomSectionInListPreservesIndexZeroAndAppendsOrReplacesAtEnd() {
        FakeCaptionSection general = new FakeCaptionSection("General");
        FakeCaptionSection holiday = new FakeCaptionSection("Holiday");
        FakeCaptionSection oldCustom = new FakeCaptionSection(LocketCaptionPresets.CUSTOM_SECTION_TITLE);
        FakeCaptionSection newCustom = new FakeCaptionSection(LocketCaptionPresets.CUSTOM_SECTION_TITLE);

        // 1. Append when no prior Custom section exists -> General stays at index 0.
        List<FakeCaptionSection> appended = LocketCaptionPresets.replaceCustomSectionInList(
                Arrays.asList(general, holiday),
                s -> s.a,
                newCustom
        );
        assertEquals(3, appended.size());
        assertSame(general, appended.get(0));
        assertSame(holiday, appended.get(1));
        assertSame(newCustom, appended.get(2));

        // 2. Replace existing Custom section -> old removed, new appended at END, no duplicates.
        List<FakeCaptionSection> replaced = LocketCaptionPresets.replaceCustomSectionInList(
                Arrays.asList(general, oldCustom, holiday, oldCustom),
                s -> s.a,
                newCustom
        );
        assertEquals(3, replaced.size());
        assertSame(general, replaced.get(0));
        assertSame(holiday, replaced.get(1));
        assertSame(newCustom, replaced.get(2));

        // 3. Passing null removes Custom section while keeping index 0 intact.
        List<FakeCaptionSection> removed = LocketCaptionPresets.replaceCustomSectionInList(
                replaced,
                s -> s.a,
                null
        );
        assertEquals(2, removed.size());
        assertSame(general, removed.get(0));
        assertSame(holiday, removed.get(1));
    }

    @Test
    void liveSyncDegradesGracefullyWhenSendViewModelUnavailable() {
        LocketCaptionPresets.captureSendViewModel(null);
        assertFalse(LocketCaptionPresets.isLiveSyncAvailable());
        assertFalse(LocketCaptionPresets.pushLiveCustomCaptions());

        // Captured object without Ld1e.i StateFlow or with empty sections degrades to false.
        LocketCaptionPresets.captureSendViewModel(new Object());
        assertFalse(LocketCaptionPresets.isLiveSyncAvailable());
        assertFalse(LocketCaptionPresets.pushLiveCustomCaptions());

        FakeSendViewModel emptyVm = new FakeSendViewModel(new FakeStateFlow(new FakeSendUiState(Collections.emptyList())));
        LocketCaptionPresets.captureSendViewModel(emptyVm);
        assertFalse(LocketCaptionPresets.isLiveSyncAvailable());
        assertFalse(LocketCaptionPresets.pushLiveCustomCaptions());
    }

    @Test
    void extractOverlayIdSupportsStringsAndCaptionOptionObjects() {
        assertNull(LocketCaptionSheetBridge.extractOverlayId(null));
        assertEquals(
                LocketCaptionSheetBridge.ID_SPOOF_TIME,
                LocketCaptionSheetBridge.extractOverlayId(LocketCaptionSheetBridge.ID_SPOOF_TIME)
        );
        assertEquals(
                LocketCaptionSheetBridge.ID_CUSTOM_CAPTIONS,
                LocketCaptionSheetBridge.extractOverlayId(
                        new FakeCaptionOptionA(LocketCaptionSheetBridge.ID_CUSTOM_CAPTIONS)
                )
        );
        assertEquals(
                LocketCaptionSheetBridge.ID_SPOOF_LOCATION,
                LocketCaptionSheetBridge.extractOverlayId(
                        new FakeCaptionOptionOverlayId(LocketCaptionSheetBridge.ID_SPOOF_LOCATION)
                )
        );
        assertNull(LocketCaptionSheetBridge.extractOverlayId(new Object()));
    }

    @Test
    void interceptSentinelDoesNotForwardToStockOnSelect() {
        AtomicBoolean stockCalled = new AtomicBoolean(false);
        AtomicReference<String> openedAction = new AtomicReference<>();
        FakeFunction1 stockOnSelect = item -> {
            stockCalled.set(true);
            return "stock";
        };
        FakeFunction0 onDismiss = () -> null;
        FakeFunction1 wrapped = (FakeFunction1) LocketCaptionSheetBridge.wrapOnSelect(
                stockOnSelect,
                onDismiss,
                openedAction::set
        );

        wrapped.invoke(LocketCaptionSheetBridge.ID_SPOOF_STREAK);
        assertEquals(LocketCaptionSheetBridge.ID_SPOOF_STREAK, openedAction.get());
        assertFalse(stockCalled.get(), "Sentinel tap must not invoke stock Function1 delegate");

        assertFalse(LocketCaptionSheetBridge.tryHandleSelection("caption:custom_0", openedAction::set));
        assertFalse(LocketCaptionSheetBridge.tryHandleSelection("caption:weather", openedAction::set));
        wrapped.invoke("caption:weather");
        assertTrue(stockCalled.get(), "Non-sentinel caption must invoke stock Function1 delegate");
    }

    @Test
    void wrapOnSelectProxyInterceptsSentinelsInvokesOnDismissAndForwardsNormalCaptions() {
        List<Object> stockReceived = new ArrayList<>();
        AtomicInteger dismissCount = new AtomicInteger(0);
        List<String> dispatchedActions = new ArrayList<>();
        Object stockSentinelReturn = new Object();

        FakeFunction1 stockOnSelect = item -> {
            stockReceived.add(item);
            return stockSentinelReturn;
        };
        FakeFunction0 onDismiss = () -> {
            dismissCount.incrementAndGet();
            return null;
        };

        FakeFunction1 wrapped = (FakeFunction1)
                LocketCaptionSheetBridge.wrapOnSelect(stockOnSelect, onDismiss, dispatchedActions::add);
        assertNotNull(wrapped);

        // 1. Sentinel string tap (2.5.2 Lbf.invoke passes Lfe2.a String)
        Object result1 = wrapped.invoke(LocketCaptionSheetBridge.ID_CUSTOM_CAPTIONS);
        assertSame(LocketCaptionSheetBridge.resolveKotlinUnit(), result1);
        assertEquals(1, dismissCount.get());
        assertEquals(1, dispatchedActions.size());
        assertEquals(LocketCaptionSheetBridge.ID_CUSTOM_CAPTIONS, dispatchedActions.get(0));
        assertTrue(stockReceived.isEmpty(), "Sentinel must never leak to stock onSelect");

        // 2. Sentinel CaptionOption object tap
        Object result2 = wrapped.invoke(new FakeCaptionOptionA(LocketCaptionSheetBridge.ID_SPOOF_LOCATION));
        assertSame(LocketCaptionSheetBridge.resolveKotlinUnit(), result2);
        assertEquals(2, dismissCount.get());
        assertEquals(2, dispatchedActions.size());
        assertEquals(LocketCaptionSheetBridge.ID_SPOOF_LOCATION, dispatchedActions.get(1));
        assertTrue(stockReceived.isEmpty(), "Sentinel object must never leak to stock onSelect");

        // 3. Paused sentinel tap still must NOT leak to stock onSelect
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        Object resultPaused = wrapped.invoke(LocketCaptionSheetBridge.ID_SPOOF_TIME);
        assertSame(LocketCaptionSheetBridge.resolveKotlinUnit(), resultPaused);
        assertEquals(3, dismissCount.get());
        assertEquals(2, dispatchedActions.size(), "Paused sentinel should not open dialog");
        assertTrue(stockReceived.isEmpty(), "Paused sentinel must never leak to stock onSelect");
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), false).apply();

        // 4. Stock caption forwards directly without invoking shortcut dispatcher or extra dismiss
        Object result3 = wrapped.invoke("caption:custom_0");
        assertSame(stockSentinelReturn, result3);
        assertEquals(3, dismissCount.get());
        assertEquals(2, dispatchedActions.size());
        assertEquals(1, stockReceived.size());
        assertEquals("caption:custom_0", stockReceived.get(0));
    }

    @Test
    void wrapOnSelectPreservesComposeStabilityAvoidsDoubleWrappingAndUnwrapsExceptions() {
        FakeFunction1 stockOnSelect = item -> {
            if ("boom".equals(item)) {
                throw new IllegalStateException("stock-error");
            }
            return "ok";
        };
        AtomicInteger firstDismiss = new AtomicInteger(0);
        AtomicInteger secondDismiss = new AtomicInteger(0);
        FakeFunction0 dismiss1 = () -> {
            firstDismiss.incrementAndGet();
            return null;
        };
        FakeFunction0 dismiss2 = () -> {
            secondDismiss.incrementAndGet();
            return null;
        };

        Object wrapped1 = LocketCaptionSheetBridge.wrapOnSelect(stockOnSelect, dismiss1, id -> {});
        Object wrapped2 = LocketCaptionSheetBridge.wrapOnSelect(stockOnSelect, dismiss1, id -> {});
        Object wrappedDifferentDismiss =
                LocketCaptionSheetBridge.wrapOnSelect(stockOnSelect, dismiss2, id -> {});

        // Compose stability & symmetric equals: equal only to self or another OnSelectHandler proxy
        // with equal delegate AND equal onDismiss
        assertEquals(stockOnSelect.hashCode(), wrapped1.hashCode());
        assertTrue(wrapped1.equals(wrapped1));
        assertTrue(wrapped1.equals(wrapped2));
        assertTrue(wrapped2.equals(wrapped1));
        assertFalse(wrapped1.equals(wrappedDifferentDismiss));
        assertFalse(wrappedDifferentDismiss.equals(wrapped1));
        assertFalse(wrapped1.equals(stockOnSelect));
        assertFalse(stockOnSelect.equals(wrapped1));
        assertFalse(wrapped1.equals(null));

        // Recomposition passes already-wrapped proxy back into Lst2.h -> no nested proxies
        Object rewrapped = LocketCaptionSheetBridge.wrapOnSelect(wrapped1, dismiss2, id -> {});
        assertSame(wrapped1, rewrapped);

        ((FakeFunction1) rewrapped).invoke(LocketCaptionSheetBridge.ID_SPOOF_STREAK);
        assertEquals(0, firstDismiss.get());
        assertEquals(1, secondDismiss.get());

        // Exception unwrapping
        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> ((FakeFunction1) wrapped1).invoke("boom")
        );
        assertEquals("stock-error", thrown.getMessage());
    }

    private static final class FakeCaptionOptionA {
        @SuppressWarnings("unused")
        final String a;

        FakeCaptionOptionA(String a) {
            this.a = a;
        }
    }

    private static final class FakeCaptionOptionOverlayId {
        @SuppressWarnings("unused")
        final String overlay_id;

        FakeCaptionOptionOverlayId(String overlayId) {
            this.overlay_id = overlayId;
        }
    }

    private static final class FakeCaptionSection {
        final String a;

        FakeCaptionSection(String title) {
            this.a = title;
        }
    }

    private static final class FakeSendUiState {
        @SuppressWarnings("unused")
        final List<?> q;

        FakeSendUiState(List<?> sections) {
            this.q = sections;
        }
    }

    private static final class FakeStateFlow {
        private final Object value;

        FakeStateFlow(Object value) {
            this.value = value;
        }

        @SuppressWarnings("unused")
        public Object getValue() {
            return value;
        }
    }

    private static final class FakeSendViewModel {
        @SuppressWarnings("unused")
        final FakeStateFlow i;

        FakeSendViewModel(FakeStateFlow i) {
            this.i = i;
        }
    }

    private static void resetState(SharedPreferences mockPrefs) throws Exception {
        LocketCaptionPresets.setPatchCustomPresets("");
        LocketCaptionPresets.captureSendViewModel(null);
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", mockPrefs);
        LocketSettings.unmarkApplied("presetCaptions");
        LocketSettings.unmarkApplied("keepHolidayCaptions");
        LocketSettings.unmarkApplied("customCaptionsStudio");
        LocketSettings.unmarkApplied("locationSpoof");
        LocketSettings.unmarkApplied("streakSpoof");
        LocketSettings.unmarkApplied("timeSpoof");
    }

    private static void setStaticField(String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
        field.set(null, value);
    }
}
