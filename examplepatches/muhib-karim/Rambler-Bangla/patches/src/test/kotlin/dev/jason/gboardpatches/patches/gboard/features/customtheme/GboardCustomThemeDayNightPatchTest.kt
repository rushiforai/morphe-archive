package dev.jason.gboardpatches.patches.gboard.features.customtheme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.jason.gboardpatches.patches.gboard.registry.gboardCustomThemePatch
import dev.jason.gboardpatches.patches.gboard.shared.isLiteralWrite
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.gboard.shared.semanticShape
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

        val editorInsns = checkNotNull(targets.resolveForEditorMethod.implementation).instructions.toList()
        val resolveSpecRef = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_SPEC).reference
        assertEquals(1, editorInsns.count { it.isMethodReference(resolveSpecRef) })
        assertTrue(editorInsns.any {
            it is ReferenceInstruction && it.reference.toString().contains("__stock_dynamic_light__")
        })
        assertTrue(editorInsns.any {
            it is ReferenceInstruction && it.reference.toString().contains("__stock_system_dark__")
        })

        val contextInsns = checkNotNull(targets.resolveForContextMethod.implementation).instructions.toList()
        val isActiveRef = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE).reference
        assertEquals(1, contextInsns.count { it.isMethodReference(isActiveRef) })

        val editorBefore = editorInsns.map { it.semanticShape() }
        val contextBefore = contextInsns.map { it.semanticShape() }
        hookThemeSpecForEditor(targets)
        hookThemeSpecForContext(targets)
        assertEquals(editorBefore, checkNotNull(targets.resolveForEditorMethod.implementation).instructions.map { it.semanticShape() })
        assertEquals(contextBefore, checkNotNull(targets.resolveForContextMethod.implementation).instructions.map { it.semanticShape() })
    }

    @Test
    fun `hookKeyBorderReader handles 1 force ON, 0 force OFF, and negative fallback without inversion`() {
        val method = staticMethod("Lvec;", "bX", listOf(ctxType), "Z", registerCount = 12).apply {
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }

        hookKeyBorderReader(method)

        val insns = checkNotNull(method.implementation).instructions.toList()
        val borderRef = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_RESOLVE_KEY_BORDER).reference
        assertEquals(1, insns.count { it.isMethodReference(borderRef) })

        val idx = insns.indexOfFirst { it.isMethodReference(borderRef) }
        assertTrue(insns[idx + 1].isOpcode("MOVE_RESULT"))
        assertTrue(insns[idx + 2].isOpcode("IF_LTZ"))
        // Must branch on == 0 (IF_EQZ) to return false; IF_NEZ would invert ON and OFF.
        assertTrue(insns[idx + 3].isOpcode("IF_EQZ"))
        assertFalse(insns.any { it.isOpcode("IF_NEZ") })
        assertTrue(insns[idx + 4].isLiteralWrite(0, 1L))
        assertTrue(insns[idx + 5].isOpcode("RETURN"))

        val falseBranchAddr = (insns[idx + 3] as BuilderOffsetInstruction).target.location.codeAddress
        val falseIdx = insns.indexOfFirst { it.location.codeAddress == falseBranchAddr }
        assertTrue(insns[falseIdx].isLiteralWrite(0, 0L))
        assertTrue(insns[falseIdx + 1].isOpcode("RETURN"))

        val shapeOnce = insns.map { it.semanticShape() }
        hookKeyBorderReader(method)
        assertEquals(shapeOnce, checkNotNull(method.implementation).instructions.map { it.semanticShape() })
    }

    @Test
    fun `hookThemeRequestedByApp handles -1 stock fallback, 0 noop, and 1 immediate reset`() {
        val onEditorChanged = instanceMethod(
            "Lpit;",
            "d",
            listOf(editorType, "Z", "Z"),
            "V",
            registerCount = 8,
        ).apply {
            addInstructions(
                0,
                """
                const/4 v0, 0x0
                return-void
                """.trimIndent(),
            )
        }
        val resetNotify = ImmutableMethod(
            "Lpjh;",
            "a",
            emptyList(),
            "V",
            publicStatic,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(3),
        )

        hookThemeRequestedByApp(
            AppResetTargets(
                onEditorChangedMethod = onEditorChanged,
                contextCallResultReg = 0,
                insertIndex = 1,
                resetNotificationMethod = resetNotify,
            ),
        )

        val insns = checkNotNull(onEditorChanged.implementation).instructions.toList()
        val shouldResetRef = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_SHOULD_RESET).reference
        val idx = insns.indexOfFirst { it.isMethodReference(shouldResetRef) }
        assertTrue(idx > 0)
        assertTrue(insns[idx + 1].isOpcode("MOVE_RESULT"))
        assertTrue(insns[idx + 2].isOpcode("IF_LTZ"))
        assertTrue(insns[idx + 3].isOpcode("IF_EQZ"))
        assertTrue(insns[idx + 4].isMethodReference("Lpjh;->a()V"))
        assertTrue(insns[idx + 5].isOpcode("RETURN_VOID"))

        val noopTarget = (insns[idx + 3] as BuilderOffsetInstruction).target.location.codeAddress
        assertEquals(insns[idx + 5].location.codeAddress, noopTarget)

        val shapeOnce = insns.map { it.semanticShape() }
        hookThemeRequestedByApp(
            AppResetTargets(
                onEditorChangedMethod = onEditorChanged,
                contextCallResultReg = 0,
                insertIndex = 1,
                resetNotificationMethod = resetNotify,
            ),
        )
        assertEquals(shapeOnce, checkNotNull(onEditorChanged.implementation).instructions.map { it.semanticShape() })
    }

    @Test
    fun `hookThemeUtilSupportsDarkMode and register bounds fail closed`() {
        val util = staticMethod("Lrmq;", "e", listOf(ctxType), "Z", registerCount = 3).apply {
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
        hookThemeUtilSupportsDarkMode(util)
        val insns = checkNotNull(util.implementation).instructions.toList()
        val isActiveRef = RuntimeAbiCatalog.abi(RuntimeCallId.CUSTOM_THEME_DAY_NIGHT_IS_ACTIVE).reference
        assertEquals(1, insns.count { it.isMethodReference(isActiveRef) })
        assertTrue(insns.any { it.isOpcode("IF_EQZ") })

        val badEditorTargets = buildThemeSpecTargets(editorRegs = 3, contextRegs = 2)
        assertThrows(PatchException::class.java) { hookThemeSpecForEditor(badEditorTargets) }

        val badBorder = staticMethod("Lvec;", "bX", listOf(ctxType), "Z", registerCount = 1).apply {
            addInstructions(0, "return p0")
        }
        assertThrows(PatchException::class.java) { hookKeyBorderReader(badBorder) }

        assertTrue(gboardCustomThemeDayNightPatch in gboardCustomThemePatch.dependencies)
    }

    @Test
    fun `resolveThemeUtilSupportsDarkModeMethodFromClasses ignores other ThemeUtil string holders and resolves unique target`() {
        val pitDecoy = ImmutableClassDef(
            "Lpit;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                instanceMethod("Lpit;", "d", listOf(editorType, "Z", "Z"), "V", 8).apply {
                    addInstructions(
                        0,
                        """
                        const-string v0, "com/google/android/libraries/inputmethod/theme/core/ThemeUtil"
                        const-string v1, "shouldSwitchDarkMode"
                        const-string v2, "shouldSwitchLightMode"
                        return-void
                        """.trimIndent(),
                    )
                },
            ),
        )
        val rrfDecoy = ImmutableClassDef(
            "Lrrf;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lrrf;",
                    "<clinit>",
                    emptyList(),
                    "V",
                    AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
                    emptySet(),
                    emptySet(),
                    MutableMethodImplementation(2),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                        const-string v0, "system_auto:"
                        const-string v1, "silk:"
                        return-void
                        """.trimIndent(),
                    )
                },
            ),
        )
        val rmqTarget = ImmutableClassDef(
            "Lrmq;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                staticMethod("Lrmq;", "e", listOf(ctxType), "Z", 3).apply {
                    addInstructions(
                        0,
                        """
                        const-string v0, "com/google/android/libraries/inputmethod/theme/core/ThemeUtil"
                        const-string v1, "system_auto:"
                        invoke-static {v1}, Lrmq;->helper(Ljava/lang/String;)Z
                        const-string v1, "silk:"
                        const/4 v0, 0x1
                        return v0
                        """.trimIndent(),
                    )
                },
            ),
        )
        val pjhHelper = ImmutableClassDef(
            "Lpjh;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                staticMethod("Lpjh;", "a", emptyList(), "V", 3).apply {
                    addInstructions(
                        0,
                        """
                        const-string v0, "ResetInputViewNotification.requestResetInputView->NotificationCenter.notify"
                        return-void
                        """.trimIndent(),
                    )
                },
            ),
        )
        val pitReal = ImmutableClassDef(
            "Lpit;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                instanceMethod("Lpit;", "d", listOf(editorType, "Z", "Z"), "V", 8).apply {
                    addInstructions(
                        0,
                        """
                        invoke-virtual {v0}, Lpha;->ad()Landroid/content/Context;
                        move-result-object v0
                        const-string v1, "com/google/android/libraries/inputmethod/theme/core/ThemeUtil"
                        const-string v1, "shouldSwitchDarkMode"
                        const-string v2, "shouldSwitchLightMode"
                        return-void
                        """.trimIndent(),
                    )
                },
            ),
        )
        val ialBuilder = ImmutableClassDef(
            "Lial;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                ImmutableMethod(
                    "Lial;",
                    "<init>",
                    listOf(
                        ImmutableMethodParameter(ctxType, emptySet<ImmutableAnnotation>(), null),
                        ImmutableMethodParameter(specType, emptySet<ImmutableAnnotation>(), null),
                        ImmutableMethodParameter("I", emptySet<ImmutableAnnotation>(), null),
                        ImmutableMethodParameter("Lnyt;", emptySet<ImmutableAnnotation>(), null),
                    ),
                    "V",
                    publicConstructor,
                    emptySet(),
                    emptySet(),
                    MutableMethodImplementation(6),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                        const-string v0, "com/google/android/apps/inputmethod/libs/keyboard/StyledKeyboardThemeBuilder"
                        invoke-static {v0}, Lvec;->bX(Landroid/content/Context;)Z
                        move-result v1
                        invoke-static {v0, v1}, Lvec;->bY(Lrse;Z)Z
                        return-void
                        """.trimIndent(),
                    )
                },
            ),
        )
        val vecHolder = ImmutableClassDef(
            "Lvec;",
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                staticMethod("Lvec;", "bX", listOf(ctxType), "Z", 12).apply {
                    addInstructions(0, "const/4 v0, 0x0\nreturn v0")
                },
            ),
        )

        val classes = listOf(pitReal, rrfDecoy, rmqTarget, pjhHelper, ialBuilder, vecHolder)
        val byType = classes.associateBy { it.type }
        val mutableLookup: (String) -> MutableClass = { type -> byType.getValue(type).toMutable() }

        val resolvedUtil = resolveThemeUtilSupportsDarkModeMethodFromClasses(classes, mutableLookup)
        assertEquals("Lrmq;", resolvedUtil.definingClass)
        assertEquals("e", resolvedUtil.name)

        val resolvedReset = resolveAppResetTargetsFromClasses(classes, mutableLookup)
        assertEquals("Lpit;", resolvedReset.onEditorChangedMethod.definingClass)
        assertEquals(2, resolvedReset.insertIndex)
        assertEquals(0, resolvedReset.contextCallResultReg)
        assertEquals("Lpjh;", resolvedReset.resetNotificationMethod.definingClass)

        val resolvedBorder = resolveKeyBorderReaderMethodFromClasses(classes, specType, mutableLookup)
        assertEquals("Lvec;", resolvedBorder.definingClass)
        assertEquals("bX", resolvedBorder.name)

        assertThrows(PatchException::class.java) {
            resolveThemeUtilSupportsDarkModeMethodFromClasses(listOf(pitDecoy, rrfDecoy), mutableLookup)
        }
        assertThrows(PatchException::class.java) {
            resolveThemeUtilSupportsDarkModeMethodFromClasses(listOf(rmqTarget, rmqTarget), mutableLookup)
        }
    }

    private fun buildThemeSpecTargets(editorRegs: Int, contextRegs: Int): ThemeSpecTargets {
        val resolveEditor = staticMethod(specType, "v", listOf(ctxType, editorType), specType, editorRegs).apply {
            addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        }
        val resolveCtx = staticMethod(specType, "a", listOf(ctxType), specType, contextRegs).apply {
            addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        }
        val dynColor = ImmutableMethod(
            specType, "x", listOf(ImmutableMethodParameter(ctxType, emptySet<ImmutableAnnotation>(), null),
                ImmutableMethodParameter("Z", emptySet<ImmutableAnnotation>(), null)),
            specType, publicStatic, emptySet(), emptySet(), MutableMethodImplementation(3),
        )
        val sysAuto = ImmutableMethod(
            specType, "G", listOf(ImmutableMethodParameter(ctxType, emptySet<ImmutableAnnotation>(), null),
                ImmutableMethodParameter("Z", emptySet<ImmutableAnnotation>(), null)),
            specType, privateStatic, emptySet(), emptySet(), MutableMethodImplementation(2),
        )
        val stringCtor = ImmutableMethod(
            specType, "<init>", listOf(ImmutableMethodParameter("Ljava/lang/String;", emptySet<ImmutableAnnotation>(), null)),
            "V", publicConstructor, emptySet(), emptySet(), MutableMethodImplementation(2),
        )
        val specClass = ImmutableClassDef(
            specType, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", emptyList(), null,
            emptySet(), emptyList(), listOf(stringCtor, dynColor, sysAuto),
        )
        return ThemeSpecTargets(
            specClass = specClass,
            resolveForEditorMethod = resolveEditor,
            resolveForContextMethod = resolveCtx,
            dynamicColorMethod = dynColor,
            systemAutoMethod = sysAuto,
            stringCtor = stringCtor,
        )
    }

    private fun staticMethod(
        owner: String,
        name: String,
        params: List<String>,
        returnType: String,
        registerCount: Int,
    ): MutableMethod = ImmutableMethod(
        owner,
        name,
        params.map { ImmutableMethodParameter(it, emptySet<ImmutableAnnotation>(), null) },
        returnType,
        publicStatic,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(registerCount),
    ).toMutable()

    private fun instanceMethod(
        owner: String,
        name: String,
        params: List<String>,
        returnType: String,
        registerCount: Int,
    ): MutableMethod = ImmutableMethod(
        owner,
        name,
        params.map { ImmutableMethodParameter(it, emptySet<ImmutableAnnotation>(), null) },
        returnType,
        publicFinal,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(registerCount),
    ).toMutable()
}
