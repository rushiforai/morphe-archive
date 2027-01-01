package dev.abotmaker.ramblerenhancements.patches

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RamblerLiveThemesPatchTest {
    private fun makePressEffectClass(
        type: String = "Lpun;",
        includePlay: Boolean = true,
        includeTap: Boolean = true,
    ) = dexMutableClass(
        type,
        methods = buildList {
            if (includePlay) {
                add(
                    dexMethod(
                        type, "g", listOf(TYPE_VIEW, "I"), "V", DEX_PUB_FINAL, regs = 5,
                        smali = """
                            const-string v0, "com/google/android/libraries/inputmethod/keypresseffect/module/PressEffectPlayerImpl"
                            const-string v1, "PressEffectPlayerImpl.playSound"
                            invoke-virtual {p0, p1, p2}, $type->d(Landroid/view/View;I)V
                            return-void
                        """.trimIndent(),
                    ),
                )
            }
            if (includeTap) {
                add(
                    dexMethod(
                        type, "d", listOf(TYPE_VIEW, "I"), "V", DEX_PUB_FINAL, regs = 5,
                        smali = """
                            const-string v0, "PressEffectPlayerImpl.performBasicTapEffect"
                            return-void
                        """.trimIndent(),
                    ),
                )
            }
        },
    )

    @Test
    fun resolveAndWrapPressEffectPlayerImplHooksCleanlyAndIdempotently() {
        val decoy = dexMutableClass(
            "Lfgy;",
            methods = listOf(
                dexMethod(
                    "Lfgy;", "gb", listOf("Ljava/lang/Object;", "Ljava/lang/String;"), "V", DEX_PUB_FINAL, regs = 4,
                    smali = """
                        const-string v0, "com/google/android/libraries/inputmethod/keypresseffect/module/PressEffectPlayerImpl"
                        return-void
                    """.trimIndent(),
                ),
            ),
        )
        val cls = makePressEffectClass()
        val classes = listOf(decoy, cls)
        val targets = RamblerDynamicResolver.resolvePressEffectTargets({ emit -> classes.forEach(emit) }) { t ->
            classes.single { it.type == t }
        }
        assertEquals("Lpun;", targets.playerClass.type)
        assertEquals("g", targets.playSoundMethod.name)
        assertEquals("d", targets.basicTapMethod.name)

        repeat(2) { installPressEffectHooks(targets) }

        assertTrue(cls.methods.any { it.name == "morpheRamblerStockPlayPressEffect" && it.isPrivate })
        assertTrue(cls.methods.any { it.name == "morpheRamblerStockBasicTapEffect" && it.isPrivate })

        val wrappedSound = cls.methods.single { it.name == "g" }
        val wrappedTap = cls.methods.single { it.name == "d" }
        assertEquals(4, wrappedSound.implementation!!.registerCount)
        assertEquals(4, wrappedTap.implementation!!.registerCount)

        val soundRefs = wrappedSound.insns.filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? MethodReference }
        assertEquals(1, soundRefs.count { it.definingClass == LIVE_THEMES_RUNTIME_TYPE && it.name == "onPressEffectSound" })
        assertEquals(1, soundRefs.count { it.definingClass == "Lpun;" && it.name == "d" })
        assertEquals(1, soundRefs.count { it.definingClass == "Lpun;" && it.name == "morpheRamblerStockPlayPressEffect" })
        assertTrue(wrappedSound.insns.any { it.opcode == Opcode.INVOKE_VIRTUAL })

        val tapRefs = wrappedTap.insns.filterIsInstance<ReferenceInstruction>()
            .mapNotNull { it.reference as? MethodReference }
        assertEquals(1, tapRefs.count { it.definingClass == LIVE_THEMES_RUNTIME_TYPE && it.name == "onPressEffectHaptic" })
        assertEquals(1, tapRefs.count { it.definingClass == "Lpun;" && it.name == "morpheRamblerStockBasicTapEffect" })

        val badBranches = dexVerifyBranches(cls)
        assertTrue(badBranches["g"].orEmpty().isNotEmpty())
        assertTrue(badBranches["d"].orEmpty().isNotEmpty())
    }

    @Test
    fun resolvePressEffectTargetsFailsClosedWhenMissingOrAmbiguous() {
        assertPatchThrows("Missing PressEffectPlayerImpl must fail closed") {
            RamblerDynamicResolver.resolvePressEffectTargets({ }) { error("unused") }
        }

        val dupA = makePressEffectClass("La;")
        val dupB = makePressEffectClass("Lb;")
        assertPatchThrows("Duplicate PressEffectPlayerImpl must fail closed") {
            RamblerDynamicResolver.resolvePressEffectTargets({ emit -> emit(dupA); emit(dupB) }) { dupA }
        }

        val missingTap = makePressEffectClass("Lpun;", includePlay = true, includeTap = false)
        assertPatchThrows("Missing performBasicTapEffect must fail closed") {
            RamblerDynamicResolver.resolvePressEffectTargets({ emit -> emit(missingTap) }) { missingTap }
        }
    }
}
