package dev.jason.gboardpatches.extension.addsymbols;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import org.junit.*;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import static org.junit.Assert.*;
public final class GboardAddSymbolsSoftKeyRuntimeTest {
    @Test public void usesOnlyGboard1853SoftKeyReflectionModel() throws Exception {
        String source = runtimeSource();
        List<String> targetMappings = List.of("\"com.google.android.libraries.inputmethod.metadata.SoftKeyDef\";", "private static final String ACTION_TYPE_CLASS = \"qae\";", "\"com.google.android.libraries.inputmethod.metadata.ActionDef\";", "private static final String ACTION_ENTRY_CLASS = \"qbc\";", "private static final String ACTION_BUILDER_CLASS = \"qaf\";", "private static final String METADATA_BUILDER_CLASS = \"qcv\";", "private static final String INTENTION_CLASS = \"qbb\";", "private static final String KEYBOARD_TYPE_CLASS = \"qch\";");
        for (String mapping : targetMappings) { assertTrue("Missing Gboard 18.5.4 soft-key mapping: " + mapping, source.contains(mapping)); }
        List<String> baselineClasses = List.of("owd", "oth", "otk", "oud", "oti", "ovv", "ouc", "ovf");
        for (String className : baselineClasses) {
            assertFalse("Stale Gboard 18.5.4 soft-key class remains: " + className, source.contains("\"" + className + "\""));
        }
        assertContainsAll(source, "field(actionSetClass, \"h\")", "field(actionSetClass, \"i\")", "method(actionSetClass, \"g\", actionTypeClass)");
        assertContainsAll(source, "field(actionDefClass, \"p\")", "field(actionDefClass, \"q\")");
        assertContainsAll(source, "method(resolve(classLoader, \"qaz\"), \"ag\", Object.class)", "field(keyboardTypeClass, \"m\")");
    }
    @Test public void removesResolvedLayoutAndInjectedDrawableDependencies() throws Exception {
        String source = runtimeSource(); assertContainsNone(source, "0x7f0e05fd", "0x7f080576");
        assertContainsAll(source, "POPUP_LAYOUT_ATTRIBUTE_RES_ID = 0x7f04027f", "handles.popupLayout(action) == 0");
    }
    @Test public void plansReplaceAppendAndNoOpPaths() throws Exception {
        Method plan = requiredMethod(GboardAddSymbolsSoftKeyRuntime.class, "plan", boolean.class, boolean.class, int.class, boolean.class);
        assertEquals("REPLACE", plan.invoke(null, true, true, 2, false).toString());
        assertEquals("APPEND", plan.invoke(null, true, true, -1, false).toString());
        assertEquals("NONE", plan.invoke(null, false, true, 2, false).toString());
        assertEquals("NONE", plan.invoke(null, true, false, 2, false).toString()); assertEquals("NONE", plan.invoke(null, true, true, 2, true).toString());
    }
    @Test public void clonesMetadataAndPreservesTemplateIcons() throws Exception {
        String source = runtimeSource();
        assertContainsAll(source, "copyActionMethod.invoke(builder, template)", "copyMetadataMethod.invoke(builder, metadata)");
        assertContainsAll(source, "replaceAction(builder, handles.longPressActionType", "normalizeIcons(popupIcons(template), entries.length)");
        assertContainsAll(source, "normalizeIcons(popupIcons(template), entries.length + 1)");
        Class<?> handlesClass = Arrays.stream(GboardAddSymbolsSoftKeyRuntime.class.getDeclaredClasses()).filter(type -> type.getSimpleName().equals("ReflectionHandles")).findFirst().orElseThrow(() -> new AssertionError("Missing ReflectionHandles"));
        Method normalizeIcons = requiredMethod(handlesClass, "normalizeIcons", int[].class, int.class);
        assertArrayEquals(new int[] {
            11, 11, 11
        }, (int[]) normalizeIcons.invoke(null, new int[] {
            11
        }, 3));
        assertArrayEquals(new int[] {
            4, 5
        }, (int[]) normalizeIcons.invoke(null, new int[] {
            4, 5
        }, 2));
        assertArrayEquals(new int[] {
            4, 5, 0
        }, (int[]) normalizeIcons.invoke(null, new int[] {
            4, 5
        }, 3));
    }
    @Test public void activeReflectionFailuresUseBoundedThrowableLogging() throws Exception {
        String source = runtimeSource(); String patchMethod = methodSource(source, "patchSoftKeyMetadata");
        String failureLogger = methodSource(source, "logSoftKeyFailure");
        assertContainsAll(patchMethod, "catch (Throwable throwable)", "logSoftKeyFailure(throwable)");
        assertFalse(patchMethod.contains("catch (Throwable ignored)")); assertTrue(source.contains("AtomicInteger ERROR_LOG_COUNT"));
        assertContainsAll(failureLogger, "ERROR_LOG_COUNT.getAndIncrement() < 3", "Log.w(TAG, \"soft-key patch failed\", throwable)");
    }
    private static Method requiredMethod(Class<?> owner, String name, Class<?>... parameterTypes) {
        try {
            Method method = owner.getDeclaredMethod(name, parameterTypes); method.setAccessible(true); return method;
        } catch (NoSuchMethodException exception) { fail("Missing method: " + owner.getName() + "#" + name); return null; }
    }
    private static String runtimeSource() throws Exception {
        Path path = Path.of("src/main/java/dev/jason/gboardpatches/extension/addsymbols/" + "GboardAddSymbolsSoftKeyRuntime.java");
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }
    private static String methodSource(String source, String methodName) {
        int nameIndex = source.indexOf(methodName + "("); assertTrue("Missing method source: " + methodName, nameIndex >= 0);
        int bodyStart = source.indexOf('{', nameIndex);
        assertTrue("Missing method body: " + methodName, bodyStart >= 0); int depth = 0;
        for (int index = bodyStart; index < source.length(); index++) {
            char current = source.charAt(index);
            if (current == '{') {
                depth++;
            } else if (current == '}') {
                depth--;
                if (depth == 0) { return source.substring(bodyStart, index + 1); }
            }
        }
        throw new AssertionError("Unterminated method body: " + methodName);
    }
}
