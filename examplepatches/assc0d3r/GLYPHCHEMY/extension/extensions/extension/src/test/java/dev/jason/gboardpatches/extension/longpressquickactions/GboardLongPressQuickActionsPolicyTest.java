package dev.jason.gboardpatches.extension.longpressquickactions;

import org.junit.Assert;
import org.junit.Test;

public final class GboardLongPressQuickActionsPolicyTest {
    private static final String POLICY_CLASS =
            "dev.jason.gboardpatches.extension.longpressquickactions."
                    + "GboardLongPressQuickActionsPolicy";

    @Test
    public void mapsAllEnglishLowerAndUppercaseTargetKeysToExactActions() throws Exception {
        assertPlan(0x7f0b18d4, "a", -0x2766, 0x102001f, "ic_menu_selectall",
                "Select all", 0x102001f);
        assertPlan(0x7f0b17f7, "A", -0x2766, 0x102001f, "ic_menu_selectall",
                "Select all", 0x102001f);
        assertPlan(0x7f0b1a0d, "z", -0x273d, 0x20000019, "ic_undo",
                "Undo", 0);
        assertPlan(0x7f0b18ad, "Z", -0x273d, 0x20000019, "ic_undo",
                "Undo", 0);
        assertPlan(0x7f0b18e9, "c", -0x2767, 0x1020021, "ic_copy",
                "Copy", 0x1020021);
        assertPlan(0x7f0b1808, "C", -0x2767, 0x1020021, "ic_copy",
                "Copy", 0x1020021);
        assertPlan(0x7f0b1a03, "x", -0x2769, 0x1020020, "ic_cut",
                "Cut", 0x1020020);
        assertPlan(0x7f0b18a8, "X", -0x2769, 0x1020020, "ic_cut",
                "Cut", 0x1020020);
        assertPlan(0x7f0b19fb, "v", -0x2768, 0x20000015, "ic_paste",
                "Paste Plain", 0);
        assertPlan(0x7f0b18a3, "V", -0x2768, 0x20000015, "ic_paste",
                "Paste Plain", 0);
        assertPlan(0x7f0b1a06, "y", -0x27a3, 0x20000018, "ic_redo",
                "Redo", 0);
        assertPlan(0x7f0b18a9, "Y", -0x27a3, 0x20000018, "ic_redo",
                "Redo", 0);
        assertPlan(0x7f0b0001, "f", -0x27b5, 0x20000005, null,
                "Paste Formatted", 0);
        assertPlan(0x7f0b0002, "g", -0x27bf, 0x20000006, null,
                "Gemini Action 1", 0);
        assertPlan(0x7f0b0003, "q", -0x27b6, 0x20000010, null,
                "Gemini Action 2", 0);
        assertPlan(0x7f0b0004, "h", -0x27b0, 0x20000007, null,
                "Line Start", 0);
        assertPlan(0x7f0b0005, "m", -0x27c0, 0x2000000c, null,
                "Casual Message", 0);
    }

    @Test
    public void resolvesLettersByLabelAcrossKeyIds() throws Exception {
        assertPlan(0x7f0b28d1, "a", -0x2766, 0x102001f, "ic_menu_selectall",
                "Select all", 0x102001f);
        assertPlan(0x7f0b28e2, "v", -0x2768, 0x20000015, "ic_paste",
                "Paste Plain", 0);
        assertPlan(0x12345678, "u", -0x27b8, 0x20000014, null,
                "UPPERCASE", 0);
        assertPlan(0x12345679, "U", -0x27b8, 0x20000014, null,
                "UPPERCASE", 0);
    }

    @Test
    public void rejectsMismatchedPayloadsUnknownKeysAndDuplicateActions() throws Exception {
        Assert.assertNull(invokePlan(0x7f0b18d4, null, new int[0]));
        Assert.assertNull(invokePlan(0x7f0b18d4, "1", new int[0]));
        Assert.assertNull(invokePlan(0x7f0b18d4, "a", new int[] {-0x2766}));
        Assert.assertNotNull(invokePlan(0x7f0b28d1, "a", new int[] {-0x2767}));
    }

    @Test
    public void digitSnippetsAreOffUntilConfigured() throws Exception {
        Assert.assertNull(invokePlan(0x7f0b0006, "5", new int[0]));
        Assert.assertNull(GboardLongPressQuickActionsPolicy.snippetRouteForDigit(5));
        Assert.assertSame(GboardEditingShortcutPolicy.Shortcut.SNIPPET_5,
                GboardEditingShortcutPolicy.snippetForDigit('5'));
        Assert.assertEquals(-0x27f5,
                GboardEditingShortcutPolicy.Shortcut.SNIPPET_5.actionCode);
        Assert.assertEquals("\u2605\u2085",
                GboardEditingShortcutPolicy.Shortcut.SNIPPET_5.popupLabel);
    }

    @Test
    public void exposesContextMenuActionsOnlyForExactEligibleLongPressEvents()
            throws Exception {
        Assert.assertEquals(Integer.valueOf(0x102001f),
                contextMenuActionFor(0x7f0b18d4, "a", "LONG_PRESS", -0x2766));
        Assert.assertEquals(Integer.valueOf(0x1020021),
                contextMenuActionFor(0x7f0b1808, "C", "LONG_PRESS", -0x2767));
        Assert.assertEquals(Integer.valueOf(0x1020020),
                contextMenuActionFor(0x7f0b1a03, "x", "LONG_PRESS", -0x2769));
        Assert.assertNull(contextMenuActionFor(
                0x7f0b18a3, "V", "LONG_PRESS", -0x2768));
        Assert.assertNull(contextMenuActionFor(
                0x7f0b1a0d, "z", "LONG_PRESS", -0x273d));
        Assert.assertNull(contextMenuActionFor(
                0x7f0b18d4, "a", "PRESS", -0x2766));
        Assert.assertNull(contextMenuActionFor(
                0x7f0b18d4, "a", "LONG_PRESS", -0x2767));
    }

    @Test
    public void recognizesInjectedActionEvents() throws Exception {
        Assert.assertTrue(isQuickActionEvent(
                0x7f0b18d4, "a", "LONG_PRESS", -0x2766));
        Assert.assertTrue(isQuickActionEvent(
                0x7f0b28c8, "z", "LONG_PRESS", -0x273d));
        Assert.assertTrue(isQuickActionEvent(
                0x7f0b28cb, "c", "LONG_PRESS", -0x2767));
        Assert.assertTrue(isQuickActionEvent(
                0x7f0b1a03, "x", "LONG_PRESS", -0x2769));
        Assert.assertTrue(isQuickActionEvent(
                0x7f0b28e2, "v", "LONG_PRESS", -0x2768));
        Assert.assertTrue(isQuickActionEvent(
                0x7f0b18a9, "Y", "LONG_PRESS", -0x27a3));
        Assert.assertTrue(isQuickActionEvent(
                0x7f0b0002, "g", "LONG_PRESS", -0x27bf));

        Assert.assertFalse(isQuickActionEvent(
                0x7f0b18d4, "a", "PRESS", -0x2766));
        Assert.assertFalse(isQuickActionEvent(
                0x7f0b18d4, "a", "LONG_PRESS", -0x2767));
    }

    @Test
    public void zhuyinRangeAdmissionIsVersionOwnedAndBounded() {
        Assert.assertFalse(GboardLongPressQuickActionsPolicy.isZhuyinKeyId(0x7f0b295d));
        Assert.assertTrue(GboardLongPressQuickActionsPolicy.isZhuyinKeyId(0x7f0b28b9));
        Assert.assertTrue(GboardLongPressQuickActionsPolicy.isZhuyinKeyId(0x7f0b28e5));
        Assert.assertFalse(GboardLongPressQuickActionsPolicy.isZhuyinKeyId(0x7f0b298b));
    }

    @Test
    public void routingBitmasksClassifyDispatchModes() {
        Assert.assertTrue(GboardLongPressQuickActionsPolicy.isRawKeyEventDispatch(0x4000006f));
        Assert.assertTrue(GboardLongPressQuickActionsPolicy.isRawKeyEventDispatch(0x40000070));
        Assert.assertFalse(GboardLongPressQuickActionsPolicy.isRawKeyEventDispatch(0x102001f));
        Assert.assertFalse(GboardLongPressQuickActionsPolicy.isRawKeyEventDispatch(0));

        Assert.assertTrue(GboardLongPressQuickActionsPolicy.isShortcutHelperAction(0x20000001));
        Assert.assertTrue(GboardLongPressQuickActionsPolicy.isShortcutHelperAction(0x20000017));
        Assert.assertFalse(GboardLongPressQuickActionsPolicy.isShortcutHelperAction(0x40000001));
        Assert.assertFalse(GboardLongPressQuickActionsPolicy.isShortcutHelperAction(0x102001f));

        Assert.assertTrue(GboardLongPressQuickActionsPolicy.isSnippetSlot(0x20000100));
        Assert.assertTrue(GboardLongPressQuickActionsPolicy.isSnippetSlot(0x20000109));
        Assert.assertFalse(GboardLongPressQuickActionsPolicy.isSnippetSlot(0x20000001));
        Assert.assertFalse(GboardLongPressQuickActionsPolicy.isSnippetSlot(0x102001f));

        Assert.assertEquals(111, GboardLongPressQuickActionsPolicy.keyCodeFromRawRoute(0x4000006f));
        Assert.assertEquals(112, GboardLongPressQuickActionsPolicy.keyCodeFromRawRoute(0x40000070));
        Assert.assertEquals(1, GboardLongPressQuickActionsPolicy.ordinalFromHelperRoute(0x20000001));
        Assert.assertEquals(0x17, GboardLongPressQuickActionsPolicy.ordinalFromHelperRoute(0x20000017));
        Assert.assertEquals(0, GboardLongPressQuickActionsPolicy.digitFromSnippetRoute(0x20000100));
        Assert.assertEquals(9, GboardLongPressQuickActionsPolicy.digitFromSnippetRoute(0x20000109));
        Assert.assertEquals(-1, GboardLongPressQuickActionsPolicy.digitFromSnippetRoute(0x20000001));
    }

    @Test
    public void latinKeyTableMatchesDedupedSpec() {
        Object[][] expected = {
                {"a", "SELECT_ALL"}, {"b", "DOC_START"}, {"c", "COPY"},
                {"d", "CLEAR_ALL"}, {"e", "DOC_END"}, {"f", "PASTE_FORMATTED"},
                {"g", "GEMINI_ACTION_1"}, {"h", "LINE_START"}, {"i", "TOGGLE_COMMENT"},
                {"j", "LINE_END"}, {"k", "SELECT_LINE"}, {"l", "LOWERCASE"},
                {"m", "CASUAL_MSG"}, {"n", "FIND_NEXT"}, {"o", "REPLACE_ALL"},
                {"p", "FIND_PREV"}, {"q", "GEMINI_ACTION_2"}, {"r", "UNINDENT"},
                {"s", "CAPITALIZE"}, {"t", "INDENT"}, {"u", "UPPERCASE"},
                {"v", "PASTE_PLAIN"}, {"w", "SELECT_WORD"}, {"x", "CUT"},
                {"y", "REDO"}, {"z", "UNDO"}
        };
        for (Object[] row : expected) {
            GboardEditingShortcutPolicy.Shortcut shortcut =
                    GboardEditingShortcutPolicy.resolveLatinKey((String) row[0]);
            Assert.assertNotNull("mapping for " + row[0], shortcut);
            Assert.assertEquals(row[1], shortcut.name());
        }
        Assert.assertNull(GboardEditingShortcutPolicy.resolveLatinKey("1"));
        Assert.assertNull(GboardEditingShortcutPolicy.resolveLatinKey(""));
        Assert.assertNull(GboardEditingShortcutPolicy.resolveLatinKey(null));
    }

    private static void assertPlan(int keyId, String pressText, int actionCode,
            int routeCode, String iconResName, String debugName, int contextMenuActionId)
            throws Exception {
        GboardLongPressQuickActionsPolicy.QuickAction action =
                invokePlan(keyId, pressText, new int[0]);
        Assert.assertNotNull("plan for " + pressText, action);
        Assert.assertEquals(actionCode, action.actionCode);
        Assert.assertEquals(routeCode, action.routeCode);
        Assert.assertEquals(iconResName, action.iconResName);
        Assert.assertEquals(debugName, action.debugName);
        Assert.assertEquals(contextMenuActionId, action.contextMenuActionId);
    }

    private static Integer contextMenuActionFor(int keyId, String pressText,
            String actionTypeName, int selectedCode) throws Exception {
        try {
            Class<?> policy = Class.forName(POLICY_CLASS);
            java.lang.reflect.Method method = policy.getMethod(
                    "contextMenuActionFor",
                    int.class, String.class, String.class, int.class);
            return (Integer) method.invoke(null, Integer.valueOf(keyId), pressText,
                    actionTypeName, Integer.valueOf(selectedCode));
        } catch (ReflectiveOperationException failure) {
            throw unwrap(failure);
        }
    }

    private static boolean isQuickActionEvent(int keyId, String pressText,
            String actionTypeName, int selectedCode) throws Exception {
        try {
            Class<?> policy = Class.forName(POLICY_CLASS);
            java.lang.reflect.Method method = policy.getMethod(
                    "isQuickActionEvent",
                    int.class, String.class, String.class, int.class);
            return ((Boolean) method.invoke(null, Integer.valueOf(keyId), pressText,
                    actionTypeName, Integer.valueOf(selectedCode))).booleanValue();
        } catch (ReflectiveOperationException failure) {
            throw unwrap(failure);
        }
    }

    private static GboardLongPressQuickActionsPolicy.QuickAction invokePlan(
            int keyId, String pressText, int[] existingCodes) throws Exception {
        try {
            Class<?> policy = Class.forName(POLICY_CLASS);
            java.lang.reflect.Method method = policy.getMethod(
                    "plan", int.class, String.class, int[].class);
            return (GboardLongPressQuickActionsPolicy.QuickAction) method.invoke(
                    null, Integer.valueOf(keyId), pressText, existingCodes);
        } catch (ReflectiveOperationException failure) {
            throw unwrap(failure);
        }
    }

    private static Exception unwrap(ReflectiveOperationException failure) {
        if (failure instanceof java.lang.reflect.InvocationTargetException invocation) {
            Throwable target = invocation.getTargetException();
            if (target instanceof Exception exception) {
                return exception;
            }
            if (target instanceof Error error) {
                throw error;
            }
        }
        return (Exception) failure;
    }
}
