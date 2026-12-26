package dev.jason.gboardpatches.patches.gboard.features.customtheme

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import dev.jason.gboardpatches.patches.gboard.registry.gboardCustomThemePatch
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardCustomThemeDayNightPatchTest {
    private val publicStatic = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
    private val privateStatic = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value
    private val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
    private val publicConstructor = AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value
    private val ctxType = "Landroid/content/Context;"
    private val editorType = "Landroid/view/inputmethod/EditorInfo;"
    private val specType = "Lrmu;"

    @Test
    fun `hookThemeSpecForEditor and hookThemeSpecForContext inject DayNight resolution idempotently`() {
        val targets = buildThemeSpecTargets(editorRegs = 5, contextRegs = 2)
        hookThemeSpecForEditor(targets)
        hookThemeSpecForContext(targets)

        val editorInsns = targets.resolveForEditorMethod.insnsList()
        val resolveSpecRef = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_SPEC).reference
        assertEquals(1, editorInsns.count { it.isMethodReference(resolveSpecRef) })
        assertTrue(editorInsns.any { it is ReferenceInstruction && it.reference.toString().contains("__stock_dynamic_light__") })
        assertTrue(editorInsns.any { it is ReferenceInstruction && it.reference.toString().contains("__stock_system_dark__") })

        val contextInsns = targets.resolveForContextMethod.insnsList()
        val isActiveRef = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE).reference
        assertEquals(1, contextInsns.count { it.isMethodReference(isActiveRef) })

        val editorBefore = editorInsns.map { it.semanticShape() }
        val contextBefore = contextInsns.map { it.semanticShape() }
        hookThemeSpecForEditor(targets)
        hookThemeSpecForContext(targets)
        assertEquals(editorBefore, targets.resolveForEditorMethod.insnsList().map { it.semanticShape() })
        assertEquals(contextBefore, targets.resolveForContextMethod.insnsList().map { it.semanticShape() })
    }

    @Test
    fun `hookKeyBorderReader handles 1 force ON, 0 force OFF, and negative fallback without inversion`() {
        val method = testMethod("Lvec;", "bX", listOf(ctxType), "Z", publicStatic, 12, "const/4 v0, 0x0\nreturn v0")
        hookKeyBorderReader(method)

        val insns = method.insnsList()
        val borderRef = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_KEY_BORDER).reference
        assertEquals(1, insns.count { it.isMethodReference(borderRef) })
        val idx = insns.indexOfFirst { it.isMethodReference(borderRef) }
        assertTrue(insns[idx + 1].isOpcode("MOVE_RESULT"))
        assertTrue(insns[idx + 2].isOpcode("IF_LTZ"))
        assertTrue(insns[idx + 3].isOpcode("IF_EQZ"))
        assertFalse(insns.any { it.isOpcode("IF_NEZ") })
        assertTrue(insns[idx + 4].isLiteralWrite(0, 1L))
        assertTrue(insns[idx + 5].isOpcode("RETURN"))

        val falseBranchAddr = (insns[idx + 3] as BuilderOffsetInstruction).target.location.codeAddress
        val falseIdx = insns.indexOfFirst { (it as BuilderInstruction).location.codeAddress == falseBranchAddr }
        assertTrue(insns[falseIdx].isLiteralWrite(0, 0L))
        assertTrue(insns[falseIdx + 1].isOpcode("RETURN"))

        val shapeOnce = insns.map { it.semanticShape() }
        hookKeyBorderReader(method)
        assertEquals(shapeOnce, method.insnsList().map { it.semanticShape() })
    }

    @Test
    fun `hookThemeRequestedByApp handles -1 stock fallback, 0 noop, and 1 immediate reset`() {
        val onEditorChanged = testMethod("Lpit;", "d", listOf(editorType, "Z", "Z"), "V", publicFinal, 8, "const/4 v0, 0x0\nreturn-void")
        val resetNotify = testMethod("Lpjh;", "a", emptyList(), "V", publicStatic, 3)
        val targets = AppResetTargets(onEditorChanged, contextCallResultReg = 0, insertIndex = 1, resetNotificationMethod = resetNotify)

        hookThemeRequestedByApp(targets)
        val insns = onEditorChanged.insnsList()
        val shouldResetRef = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_SHOULD_RESET).reference
        val idx = insns.indexOfFirst { it.isMethodReference(shouldResetRef) }
        assertTrue(idx > 0)
        assertTrue(insns[idx + 1].isOpcode("MOVE_RESULT"))
        assertTrue(insns[idx + 2].isOpcode("IF_LTZ"))
        assertTrue(insns[idx + 3].isOpcode("IF_EQZ"))
        assertTrue(insns[idx + 4].isMethodReference("Lpjh;->a()V"))
        assertTrue(insns[idx + 5].isOpcode("RETURN_VOID"))
        assertEquals((insns[idx + 5] as BuilderInstruction).location.codeAddress, (insns[idx + 3] as BuilderOffsetInstruction).target.location.codeAddress)

        val shapeOnce = insns.map { it.semanticShape() }
        hookThemeRequestedByApp(targets)
        assertEquals(shapeOnce, onEditorChanged.insnsList().map { it.semanticShape() })
    }

    @Test
    fun `hookThemeUtilSupportsDarkMode and register bounds fail closed`() {
        val util = testMethod("Lrmq;", "e", listOf(ctxType), "Z", publicStatic, 3, "const/4 v0, 0x0\nreturn v0")
        hookThemeUtilSupportsDarkMode(util)
        val insns = util.insnsList()
        val isActiveRef = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE).reference
        assertEquals(1, insns.count { it.isMethodReference(isActiveRef) })
        assertTrue(insns.any { it.isOpcode("IF_EQZ") })

        assertThrows(PatchException::class.java) { hookThemeSpecForEditor(buildThemeSpecTargets(editorRegs = 3, contextRegs = 2)) }
        assertThrows(PatchException::class.java) { hookKeyBorderReader(testMethod("Lvec;", "bX", listOf(ctxType), "Z", publicStatic, 1, "return p0")) }
        assertTrue(gboardCustomThemeDayNightPatch in gboardCustomThemePatch.dependencies)
    }

    @Test
    fun `resolveThemeUtilSupportsDarkModeMethodFromClasses ignores other ThemeUtil string holders and resolves unique target`() {
        val pitDecoy = testClassDef("Lpit;", methods = listOf(testMethod("Lpit;", "d", listOf(editorType, "Z", "Z"), "V", publicFinal, 8, "const-string v0, \"com/google/android/libraries/inputmethod/theme/core/ThemeUtil\"\nconst-string v1, \"shouldSwitchDarkMode\"\nconst-string v2, \"shouldSwitchLightMode\"\nreturn-void")))
        val rrfDecoy = testClassDef("Lrrf;", methods = listOf(testMethod("Lrrf;", "<clinit>", emptyList(), "V", AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value, 2, "const-string v0, \"system_auto:\"\nconst-string v1, \"silk:\"\nreturn-void")))
        val rmqTarget = testClassDef("Lrmq;", methods = listOf(testMethod("Lrmq;", "e", listOf(ctxType), "Z", publicStatic, 3, "const-string v0, \"com/google/android/libraries/inputmethod/theme/core/ThemeUtil\"\nconst-string v1, \"system_auto:\"\ninvoke-static {v1}, Lrmq;->helper(Ljava/lang/String;)Z\nconst-string v1, \"silk:\"\nconst/4 v0, 0x1\nreturn v0")))
        val pjhHelper = testClassDef("Lpjh;", methods = listOf(testMethod("Lpjh;", "a", emptyList(), "V", publicStatic, 3, "const-string v0, \"ResetInputViewNotification.requestResetInputView->NotificationCenter.notify\"\nreturn-void")))
        val pitReal = testClassDef("Lpit;", methods = listOf(testMethod("Lpit;", "d", listOf(editorType, "Z", "Z"), "V", publicFinal, 8, "invoke-virtual {v0}, Lpha;->ad()Landroid/content/Context;\nmove-result-object v0\nconst-string v1, \"com/google/android/libraries/inputmethod/theme/core/ThemeUtil\"\nconst-string v1, \"shouldSwitchDarkMode\"\nconst-string v2, \"shouldSwitchLightMode\"\nreturn-void")))
        val ialBuilder = testClassDef("Lial;", methods = listOf(testMethod("Lial;", "<init>", listOf(ctxType, specType, "I", "Lnyt;"), "V", publicConstructor, 6, "const-string v0, \"com/google/android/apps/inputmethod/libs/keyboard/StyledKeyboardThemeBuilder\"\ninvoke-static {v0}, Lvec;->bX(Landroid/content/Context;)Z\nmove-result v1\ninvoke-static {v0, v1}, Lvec;->bY(Lrse;Z)Z\nreturn-void")))
        val vecHolder = testClassDef("Lvec;", methods = listOf(testMethod("Lvec;", "bX", listOf(ctxType), "Z", publicStatic, 12, "const/4 v0, 0x0\nreturn v0")))

        val classes = listOf(pitReal, rrfDecoy, rmqTarget, pjhHelper, ialBuilder, vecHolder)
        val lookup = gboardLookup(classes)
        val resolvedUtil = resolveThemeUtilSupportsDarkModeMethodFromClasses(classes, lookup)
        assertEquals("Lrmq;", resolvedUtil.definingClass)
        assertEquals("e", resolvedUtil.name)

        val resolvedReset = resolveAppResetTargetsFromClasses(classes, lookup)
        assertEquals("Lpit;", resolvedReset.onEditorChangedMethod.definingClass)
        assertEquals(2, resolvedReset.insertIndex)
        assertEquals(0, resolvedReset.contextCallResultReg)
        assertEquals("Lpjh;", resolvedReset.resetNotificationMethod.definingClass)

        val resolvedBorder = resolveKeyBorderReaderMethodFromClasses(classes, specType, lookup)
        assertEquals("Lvec;", resolvedBorder.definingClass)
        assertEquals("bX", resolvedBorder.name)

        assertThrows(PatchException::class.java) { resolveThemeUtilSupportsDarkModeMethodFromClasses(listOf(pitDecoy, rrfDecoy), lookup) }
        assertThrows(PatchException::class.java) { resolveThemeUtilSupportsDarkModeMethodFromClasses(listOf(rmqTarget, rmqTarget), lookup) }
    }

    @Test
    fun `theme listing current spec hook resolves holder and overrides picker marking`() {
        val holder = testClassDef("Lkij;", methods = listOf(
            testMethod("Lkij;", "k", emptyList(), "Ljava/lang/String;", publicFinal, 4, "const-string v0, \"files:user_theme_\"\nconst-string v1, \"files:downloaded_theme_\"\nreturn-object v0"),
            testMethod("Lkij;", "c", listOf(ctxType), "Lkij;", publicStatic, 4, "const-string v0, \"x\"\ninvoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z\nmove-result v0\nconst/4 v0, 0x0\nreturn-object v0"),
        ))
        val resolved = resolveThemeItemSpecCurrentMethodFromClasses(listOf(holder), gboardLookup(listOf(holder)))
        assertEquals("c", resolved.name)
        hookThemeListingCurrentSpec(resolved)
        val insns = resolved.insnsList()
        val ref = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_PICKER_ITEM).reference
        assertEquals(1, insns.count { it.isMethodReference(ref) })
        assertTrue(insns.any { it.isOpcode("CHECK_CAST") })
        assertTrue(insns.any { it.isOpcode("RETURN_OBJECT") })
        val shape = insns.map { it.semanticShape() }
        hookThemeListingCurrentSpec(resolved)
        assertEquals(shape, resolved.insnsList().map { it.semanticShape() })
        assertThrows(PatchException::class.java) { resolveThemeItemSpecCurrentMethodFromClasses(listOf(holder, holder), gboardLookup(listOf(holder, holder))) }
    }

    private fun buildThemeSpecTargets(editorRegs: Int, contextRegs: Int): ThemeSpecTargets {
        val resolveEditor = testMethod(specType, "v", listOf(ctxType, editorType), specType, publicStatic, editorRegs, "const/4 v0, 0x0\nreturn-object v0")
        val resolveCtx = testMethod(specType, "a", listOf(ctxType), specType, publicStatic, contextRegs, "const/4 v0, 0x0\nreturn-object v0")
        val dynColor = testMethod(specType, "x", listOf(ctxType, "Z"), specType, publicStatic, 3)
        val sysAuto = testMethod(specType, "G", listOf(ctxType, "Z"), specType, privateStatic, 2)
        val stringCtor = testMethod(specType, "<init>", listOf("Ljava/lang/String;"), "V", publicConstructor, 2)
        return ThemeSpecTargets(testClassDef(specType, methods = listOf(stringCtor, dynColor, sysAuto)), resolveEditor, resolveCtx, dynColor, sysAuto, stringCtor)
    }
}
