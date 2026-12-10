package dev.jason.gboardpatches.extension.toprowswipe;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import dev.jason.gboardpatches.extension.quickjs.QuickJsNgBridge;

/**
 * Verifies restored Classic Top-Row Swipe (#138) and QuickJS interactive choice pop-up APIs
 * ({@code showSingleChoice} / {@code showMultiChoice}, #139).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardTopRowSwipeAndChoiceApiTest {
    @After
    public void tearDown() {
        GboardScriptChoiceDialog.setPresenterForTests(null);
        GboardScriptChoiceDialog.dismissActiveAndCancel();
        GboardTopRowSwipeRuntime.clearSettingsSnapshotCache();
        GboardTopRowSwipeRuntime.clearTouchSessionsForTests();
        GboardTopRowSwipeRuntime.setCurrentPage(
                GboardTopRowSwipeRuntime.TopRowLayoutKind.ENGLISH_QWERTY,
                GboardTopRowSwipeRuntime.TopRowPage.STOCK);
        GboardTopRowSwipeRuntime.setCurrentPage(
                GboardTopRowSwipeRuntime.TopRowLayoutKind.ZHUYIN,
                GboardTopRowSwipeRuntime.TopRowPage.STOCK);
    }

    @Test
    public void wrapScriptOnlyInjectsInteractiveChoicePreludeWhenUsed() {
        String plain = GboardQuickJsFeature.wrapScript("return input.toUpperCase();", "hi", "");
        assertEquals("(function(input){\nreturn input.toUpperCase();\n})(\"hi\")", plain);
        assertFalse(GboardQuickJsFeature.usesInteractiveChoiceApi("return input;", ""));
        assertEquals(1_000L, GboardQuickJsFeature.effectiveExecutionTimeoutMs(
                1_000L, "return input;", ""));

        String interactive = GboardQuickJsFeature.wrapScript(
                "const s = showSingleChoice('Pick', ['A', 'B']); return s;", "hi", "");
        assertTrue(GboardQuickJsFeature.usesInteractiveChoiceApi(
                "const s = showSingleChoice('Pick', ['A', 'B']);", ""));
        assertTrue(GboardQuickJsFeature.usesInteractiveChoiceApi(
                "return helper();", "function helper(){ return showMultiChoice('T', ['X']); }"));
        assertTrue(interactive.contains("function showSingleChoice("));
        assertTrue(interactive.contains("function showMultiChoice("));
        assertEquals(GboardQuickJsFeature.INTERACTIVE_SCRIPT_TIMEOUT_MS,
                GboardQuickJsFeature.effectiveExecutionTimeoutMs(
                        1_000L, "return showSingleChoice('T', ['A']);", ""));
    }

    @Test
    public void quickJsBridgeRoutesSingleAndMultiChoiceRequestsWithChainingAndCancel()
            throws Exception {
        AtomicInteger callOrder = new AtomicInteger(0);
        List<String> observedTitles = new ArrayList<>();
        List<int[]> observedMultiDefaults = new ArrayList<>();

        QuickJsNgBridge.HostEnvironment env = new StubHostEnvironment() {
            @Override
            public String showSingleChoice(String title, String[] options, int defaultIndex) {
                observedTitles.add(title);
                int step = callOrder.incrementAndGet();
                if (step == 1) {
                    assertEquals(1, defaultIndex);
                    assertArrayEquals(new String[] {"Summary", "Detailed", "Notes"}, options);
                    return options[2];
                }
                return null; // Simulate cancel on second call
            }

            @Override
            public String[] showMultiChoice(String title, String[] options,
                    int[] defaultSelectedIndices) {
                observedTitles.add(title);
                observedMultiDefaults.add(defaultSelectedIndices);
                int step = callOrder.incrementAndGet();
                if (step == 2) {
                    return new String[] {options[0], options[2]};
                }
                if (step == 4) {
                    return new String[0]; // Confirm with zero items checked
                }
                return null; // Simulate cancel
            }
        };

        // Install ThreadLocal host environment cleanly via reflection (same path nativeEvaluate uses)
        withHostEnvironment(env, () -> {
            // Step 1: single choice pick
            String req1 = QuickJsNgBridge.INTERNAL_UI_CHOICE_PREFIX
                    + new JSONObject()
                    .put("kind", "single")
                    .put("title", "1. Choose Output Style:")
                    .put("options", new JSONArray(Arrays.asList("Summary", "Detailed", "Notes")))
                    .put("defaultIndex", 1)
                    .toString();
            JSONObject res1 = new JSONObject(QuickJsNgBridge.storageGetForScript(req1));
            assertFalse(res1.getBoolean("cancelled"));
            assertEquals("Notes", res1.getString("value"));

            // Step 2: chained multi choice pick
            String req2 = QuickJsNgBridge.INTERNAL_UI_CHOICE_PREFIX
                    + new JSONObject()
                    .put("kind", "multi")
                    .put("title", "2. Include Extras:")
                    .put("options", new JSONArray(Arrays.asList("Definitions", "Examples", "Q&As")))
                    .put("defaultSelected", new JSONArray(Arrays.asList(0, 2)))
                    .toString();
            JSONObject res2 = new JSONObject(QuickJsNgBridge.storageGetForScript(req2));
            assertFalse(res2.getBoolean("cancelled"));
            JSONArray vals2 = res2.getJSONArray("values");
            assertEquals(2, vals2.length());
            assertEquals("Definitions", vals2.getString(0));
            assertEquals("Q&As", vals2.getString(1));

            // Step 3: single choice cancel -> cancelled=true
            String req3 = QuickJsNgBridge.INTERNAL_UI_CHOICE_PREFIX
                    + new JSONObject()
                    .put("kind", "single")
                    .put("title", "Cancel me")
                    .put("options", new JSONArray(Arrays.asList("A", "B")))
                    .toString();
            JSONObject res3 = new JSONObject(QuickJsNgBridge.storageGetForScript(req3));
            assertTrue(res3.getBoolean("cancelled"));

            // Step 4: multi choice confirm empty -> cancelled=false, values=[]
            String req4 = QuickJsNgBridge.INTERNAL_UI_CHOICE_PREFIX
                    + new JSONObject()
                    .put("kind", "multi")
                    .put("title", "Empty confirm")
                    .put("options", new JSONArray(Arrays.asList("X", "Y")))
                    .toString();
            JSONObject res4 = new JSONObject(QuickJsNgBridge.storageGetForScript(req4));
            assertFalse(res4.getBoolean("cancelled"));
            assertEquals(0, res4.getJSONArray("values").length());

            // Step 5: multi choice cancel -> cancelled=true
            JSONObject res5 = new JSONObject(QuickJsNgBridge.storageGetForScript(req4));
            assertTrue(res5.getBoolean("cancelled"));

            // Reserved prefix must never write to or delete user storage
            boolean setRejected = false;
            try {
                QuickJsNgBridge.storageSetForScript(
                        QuickJsNgBridge.INTERNAL_UI_CHOICE_PREFIX + "x", "y");
            } catch (IllegalArgumentException expected) {
                setRejected = true;
            }
            assertTrue(setRejected);
            assertFalse(QuickJsNgBridge.storageRemoveForScript(
                    QuickJsNgBridge.INTERNAL_UI_CHOICE_PREFIX + "x"));
        });

        assertEquals(5, observedTitles.size());
        assertArrayEquals(new int[] {0, 2}, observedMultiDefaults.get(0));
    }

    @Test
    public void scriptChoiceDialogSanitizesInputsAndSupportsTestPresenterChaining() {
        assertEquals("Choose an option", GboardScriptChoiceDialog.sanitizeTitle("   ", "Choose an option"));
        String[] large = new String[150];
        for (int i = 0; i < large.length; i++) {
            large[i] = i == 0 ? null : ("Opt " + i);
        }
        String[] sanitized = GboardScriptChoiceDialog.sanitizeOptions(large);
        assertEquals(GboardScriptChoiceDialog.MAX_OPTIONS, sanitized.length);
        assertEquals("", sanitized[0]);
        assertEquals("Opt 99", sanitized[99]);

        GboardScriptChoiceDialog.setPresenterForTests(new GboardScriptChoiceDialog.Presenter() {
            @Override
            public String showSingleChoice(String title, String[] options, int defaultIndex) {
                assertEquals(1, defaultIndex);
                return options[defaultIndex];
            }

            @Override
            public String[] showMultiChoice(String title, String[] options,
                    int[] defaultSelectedIndices) {
                assertArrayEquals(new int[] {0, 2}, defaultSelectedIndices);
                return new String[] {options[0], options[2]};
            }
        });

        String picked = GboardScriptChoiceDialog.showSingleChoiceSync(
                null, "Style", new String[] {"Short", "Detailed"}, 1, 5_000L);
        assertEquals("Detailed", picked);

        String[] multi = GboardScriptChoiceDialog.showMultiChoiceSync(
                null, "Extras", new String[] {"Defs", "Examples", "Q&As"},
                new int[] {-1, 0, 2, 2, 99}, 5_000L);
        assertArrayEquals(new String[] {"Defs", "Q&As"}, multi);
    }

    @Test
    public void topRowSwipeRuntimeTracksPagesAndRespectsPerLayoutToggles() {
        List<String> displays = Arrays.asList("😀", "😁", "😂", "🤣", "😃", "😄", "😅", "😆", "😉", "😊");
        List<String> commits = new ArrayList<>(displays);
        GboardTopRowSwipeRuntime.SettingsSnapshot englishOnly =
                GboardTopRowSwipeRuntime.settingsSnapshotFromProviderValues(
                        true, false, true, displays, commits, 1_000L);
        assertTrue(englishOnly.available);
        assertTrue(englishOnly.enabled);
        assertTrue(englishOnly.englishQwertyEnabled);
        assertFalse(englishOnly.zhuyinEnabled);

        assertEquals(GboardTopRowSwipeRuntime.TopRowPage.STOCK,
                GboardTopRowSwipeRuntime.currentPage(
                        GboardTopRowSwipeRuntime.TopRowLayoutKind.ENGLISH_QWERTY));
        assertEquals(GboardTopRowSwipeRuntime.TopRowPage.CUSTOM,
                GboardTopRowSwipeRuntime.toggledPage(GboardTopRowSwipeRuntime.TopRowPage.STOCK));

        GboardTopRowSwipeRuntime.setCurrentPage(
                GboardTopRowSwipeRuntime.TopRowLayoutKind.ENGLISH_QWERTY,
                GboardTopRowSwipeRuntime.TopRowPage.CUSTOM);
        assertTrue(GboardTopRowSwipeRuntime.shouldAllowTopRowCustomPatchedDispatch(
                englishOnly, GboardTopRowSwipeRuntime.TopRowLayoutKind.ENGLISH_QWERTY));
        assertFalse(GboardTopRowSwipeRuntime.shouldAllowTopRowCustomPatchedDispatch(
                englishOnly, GboardTopRowSwipeRuntime.TopRowLayoutKind.ZHUYIN));

        GboardTopRowSwipeRuntime.SettingsSnapshot disabled =
                GboardTopRowSwipeRuntime.settingsSnapshotFromProviderValues(
                        false, true, true, displays, commits, 1_000L);
        assertFalse(GboardTopRowSwipeRuntime.shouldAllowTopRowCustomPatchedDispatch(
                disabled, GboardTopRowSwipeRuntime.TopRowLayoutKind.ENGLISH_QWERTY));
    }

    @Test
    public void topRowSwipeRowTitleShowsTopRowBadgeWhenSwipeGestureIsEnabled() {
        GboardTopRowSwipeStrings strings = GboardTopRowSwipeStrings.from(null);
        assertEquals("#1", strings.actionRowTitle(0, "😀", 0, false));
        String badged = strings.actionRowTitle(0, "😀", 0, true);
        assertNotNull(badged);
        assertTrue(badged.startsWith("#1 · "));
        assertEquals("#11", strings.actionRowTitle(10, "Script", 10, true));
    }

    @Test
    public void touchSwipeMoveGeometryAllowsHorizontalFlipWhileYieldingToTapsAndDiagonalGlide() {
        float trigger = 60f;
        float maxDown = 75f;
        float maxUp = 60f;
        float vSlop = 35f;

        // Small tap jitter -> pass through
        assertEquals(GboardTopRowSwipeRuntime.TOUCH_SWIPE_PASS_THROUGH,
                GboardTopRowSwipeRuntime.evaluateTouchSwipeMove(12f, 4f, trigger, maxDown, maxUp, vSlop));
        // Clean horizontal swipe right across top row -> trigger flip
        assertEquals(GboardTopRowSwipeRuntime.TOUCH_SWIPE_TRIGGER_FLIP,
                GboardTopRowSwipeRuntime.evaluateTouchSwipeMove(85f, 8f, trigger, maxDown, maxUp, vSlop));
        // Clean horizontal swipe left across top row -> trigger flip
        assertEquals(GboardTopRowSwipeRuntime.TOUCH_SWIPE_TRIGGER_FLIP,
                GboardTopRowSwipeRuntime.evaluateTouchSwipeMove(-85f, -6f, trigger, maxDown, maxUp, vSlop));
        // Diagonal downward glide typing starting from top row -> disqualify so Glide Typing handles it
        assertEquals(GboardTopRowSwipeRuntime.TOUCH_MOVE_DISQUALIFIED,
                GboardTopRowSwipeRuntime.evaluateTouchSwipeMove(38f, 44f, trigger, maxDown, maxUp, vSlop));
        // Downward drift past row height -> disqualify
        assertEquals(GboardTopRowSwipeRuntime.TOUCH_MOVE_DISQUALIFIED,
                GboardTopRowSwipeRuntime.evaluateTouchSwipeMove(40f, 82f, trigger, maxDown, maxUp, vSlop));
        // Upward flick -> disqualify (preserves English Up-Flick Uppercase)
        assertEquals(GboardTopRowSwipeRuntime.TOUCH_MOVE_DISQUALIFIED,
                GboardTopRowSwipeRuntime.evaluateTouchSwipeMove(10f, -65f, trigger, maxDown, maxUp, vSlop));
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    @SuppressWarnings("unchecked")
    private static void withHostEnvironment(
            QuickJsNgBridge.HostEnvironment env,
            ThrowingRunnable action) throws Exception {
        Field field = QuickJsNgBridge.class.getDeclaredField("CURRENT_HOST");
        field.setAccessible(true);
        ThreadLocal<QuickJsNgBridge.HostEnvironment> local =
                (ThreadLocal<QuickJsNgBridge.HostEnvironment>) field.get(null);
        QuickJsNgBridge.HostEnvironment previous = local.get();
        local.set(env);
        try {
            action.run();
        } finally {
            if (previous != null) {
                local.set(previous);
            } else {
                local.remove();
            }
        }
    }

    private abstract static class StubHostEnvironment implements QuickJsNgBridge.HostEnvironment {
        @Override public String getClipboard() { return ""; }
        @Override public boolean setClipboard(String text) { return false; }
        @Override public String getTextBeforeCursor(int maxChars) { return ""; }
        @Override public String getTextAfterCursor(int maxChars) { return ""; }
        @Override public boolean deleteBeforeCursor(int count) { return false; }
        @Override public boolean deleteAfterCursor(int count) { return false; }
        @Override public boolean moveCursor(int offset) { return false; }
        @Override public boolean commitText(String text) { return false; }
        @Override public String storageGet(String key) { return null; }
        @Override public void storageSet(String key, String value) { }
        @Override public boolean storageRemove(String key) { return false; }
        @Override public void storageClear() { }
        @Override public String[] storageKeys() { return new String[0]; }
        @Override public int[] storageInfo() { return new int[] {0, 0, 0}; }
    }
}
