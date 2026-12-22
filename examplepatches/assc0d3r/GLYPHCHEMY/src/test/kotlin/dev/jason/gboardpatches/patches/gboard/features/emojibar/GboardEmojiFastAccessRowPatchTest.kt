package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import dev.jason.gboardpatches.patches.gboard.features.emojibar.gboardEmojiFastAccessRowBytecodePatch
import dev.jason.gboardpatches.patches.gboard.registry.GboardPublishedPatchCatalog
import dev.jason.gboardpatches.patches.gboard.registry.gboardEmojiFastAccessRowPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.invokeRegisters
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.opcodeName
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.gboard.shared.semanticShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardEmojiFastAccessRowPatchTest {
    private val peerType = "Ljlh;"
    private val releaseControllerType = "Ljlb;"
    private val syntheticControllerType = "Ljlc;"
    private val keyboardViewType =
        "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
    private val publicFinal = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value
    private val runtimeDescriptor = RuntimeAbiCatalog
        .abi(RuntimeCallId.EMOJI_FAST_ACCESS_ROW_RUNTIME_CLOSE_UNLESS_KEYBOARD_VISIBLE)
        .reference

    @Test
    fun `release stock close is replaced by the guarded runtime collapse`() {
        val method = buildReleaseStockMethod()

        method.applyStableRowClose()

        val instructions = checkNotNull(method.implementation).instructions.toList()
        val runtimeIndices = instructions.indices.filter { index ->
            instructions[index].isMethodReference(runtimeDescriptor)
        }
        assertEquals(1, runtimeIndices.size)
        val delegateIndex = runtimeIndices.single()
        assertTrue(
            instructions.none { instruction ->
                instruction.isMethodReference("$releaseControllerType->close()V")
            },
        )
        val keyboardRead = instructions[delegateIndex - 1]
        assertEquals("IGET_OBJECT", keyboardRead.opcodeName())
        val keyboardField = (keyboardRead as ReferenceInstruction).reference as FieldReference
        assertEquals(
            "$peerType->r:$keyboardViewType",
            keyboardField.toString(),
        )
        val keyboardRegisters = keyboardRead as TwoRegisterInstruction
        val runtimeRegisterList = checkNotNull(
            instructions[delegateIndex].invokeRegisters(runtimeDescriptor),
        )
        assertEquals(listOf(0, 1), runtimeRegisterList)
        assertEquals(runtimeRegisterList[1], keyboardRegisters.registerA)
        assertEquals(2, keyboardRegisters.registerB)
        val nullReset = instructions[delegateIndex + 1]
        assertEquals("CONST_4", nullReset.opcodeName())
        assertEquals(runtimeRegisterList[1], (nullReset as OneRegisterInstruction).registerA)
        assertEquals(0, (nullReset as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(3, checkNotNull(method.implementation).registerCount)
        // The stock controller reset and the trailing teardown are preserved after the guard.
        val postReset = delegateIndex + 2
        val postResetInstruction = instructions[postReset]
        val postResetField =
            (postResetInstruction as? ReferenceInstruction)?.reference as? FieldReference
        assertEquals("IPUT_OBJECT", postResetInstruction.opcodeName())
        assertEquals("$peerType->i:$releaseControllerType", postResetField.toString())
        assertEquals(instructions.size, method.implementation!!.instructions.size)
    }

    @Test
    fun `stated stock order with synthetic controller is accepted`() {
        val method = buildSyntheticStockMethod()

        method.applyStableRowClose()

        val instructions = checkNotNull(method.implementation).instructions.toList()
        assertEquals(1, instructions.count { it.isMethodReference(runtimeDescriptor) })
        assertTrue(
            instructions.none { instruction ->
                instruction.isMethodReference("$syntheticControllerType->close()V")
            },
        )
    }

    @Test
    fun `dynamic register extraction follows the stock controller and null registers`() {
        val method = buildStockCloseMethod(
            controllerType = releaseControllerType,
            controllerRegister = 1,
            nullRegister = 0,
        )

        method.applyStableRowClose()

        val instructions = checkNotNull(method.implementation).instructions.toList()
        val delegateIndex = instructions.indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        assertTrue(delegateIndex > 0)
        val runtimeRegisters = instructions[delegateIndex].invokeRegisters(runtimeDescriptor)
        assertEquals(listOf(1, 0), runtimeRegisters)
        val keyboardRead = instructions[delegateIndex - 1] as TwoRegisterInstruction
        assertEquals(0, keyboardRead.registerA)
        assertEquals(2, keyboardRead.registerB)
        val nullReset = instructions[delegateIndex + 1]
        assertEquals("CONST_4", nullReset.opcodeName())
        assertEquals(0, (nullReset as OneRegisterInstruction).registerA)
        assertEquals(0, (nullReset as NarrowLiteralInstruction).narrowLiteral)
    }

    @Test
    fun `reapplying the transformation is idempotent`() {
        val method = buildReleaseStockMethod()

        method.applyStableRowClose()
        val once = checkNotNull(method.implementation).instructions.toList()
        method.applyStableRowClose()
        val twice = checkNotNull(method.implementation).instructions.toList()

        assertEquals(once.size, twice.size)
        assertEquals(
            once.map { instruction -> instruction.semanticShape() },
            twice.map { instruction -> instruction.semanticShape() },
        )
        assertEquals(1, twice.count { it.isMethodReference(runtimeDescriptor) })
    }

    @Test
    fun `double stock close is refused instead of patched`() {
        val method = buildReleaseStockMethod()
        method.addInstructions(2, "invoke-virtual {v0}, $releaseControllerType->close()V")

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `other row controller invocation is refused`() {
        val method = buildReleaseStockMethod()
        method.addInstructions(2, "invoke-virtual {v0}, $releaseControllerType->toString()Ljava/lang/String;")

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `missing const literal is refused`() {
        val method = buildStockCloseMethod(
            controllerType = releaseControllerType,
            includeNullConst = false,
        )

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `malformed const literal is refused`() {
        val method = buildStockCloseMethod(
            controllerType = releaseControllerType,
            nullLiteral = 1,
        )

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `const literal to the wrong register is refused`() {
        val method = buildStockCloseMethod(
            controllerType = releaseControllerType,
            nullRegister = 1,
        )
        method.replaceInstruction(1, "const/4 v0, 0x0")

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `unexpected register count is refused`() {
        val method = buildStockCloseMethod(registerCount = 4)

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `unexpected instruction inside the stock close sequence is refused`() {
        val method = buildSyntheticStockMethod()
        method.addInstructions(2, "nop")

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `try blocks are refused`() {
        val method = buildReleaseStockMethod()
        val implementation = checkNotNull(method.implementation)
        val start = implementation.newLabelForIndex(1)
        val end = implementation.newLabelForIndex(4)
        val handler = implementation.newLabelForIndex(implementation.instructions.size - 1)
        implementation.addCatch(start, end, handler)

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `wrong signature and non-target methods are refused`() {
        val nonTargetName = ImmutableMethod(
            peerType,
            "e",
            emptyList(),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(3),
        ).toMutable()
        nonTargetName.addInstructions(0, "return-void")
        assertThrows(IllegalStateException::class.java) { nonTargetName.applyStableRowClose() }

        val nonTargetReturn = ImmutableMethod(
            peerType,
            "h",
            emptyList(),
            "I",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(3),
        ).toMutable()
        nonTargetReturn.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        assertThrows(IllegalStateException::class.java) { nonTargetReturn.applyStableRowClose() }

        val nonTargetParameters = ImmutableMethod(
            peerType,
            "h",
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                    "I",
                    null,
                    null,
                ),
            ),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(4),
        ).toMutable()
        nonTargetParameters.addInstructions(0, "return-void")
        assertThrows(IllegalStateException::class.java) { nonTargetParameters.applyStableRowClose() }
    }

    @Test
    fun `malformed patched sequence is refused`() {
        val method = buildReleaseStockMethod()
        method.applyStableRowClose()
        val instructions = checkNotNull(method.implementation).instructions
        val delegateIndex = instructions.indexOfFirst { it.isMethodReference(runtimeDescriptor) }
        method.replaceInstruction(delegateIndex + 1, "nop")

        assertThrows(IllegalStateException::class.java) { method.applyStableRowClose() }
    }

    @Test
    fun `stable emoji fast-access row patch is wired to the release target only`() {
        val patch = gboardEmojiFastAccessRowPatch
        assertEquals("Stable Emoji Fast-Access Row", patch.name)
        assertTrue(patch.default)
        assertEquals(
            listOf(
                gboardPatchesSettingsPatch,
                gboardEmojiFastAccessRowFeatureMarkerPatch,
                gboardEmojiFastAccessRowBytecodePatch,
            ),
            patch.dependencies.toList(),
        )
        assertSame(
            patch,
            GboardPublishedPatchCatalog.morpheRegistrations.single {
                it.name == "Stable Emoji Fast-Access Row"
            },
        )
        assertEquals(
            "dev.jason.gboardpatches.feature.emoji_fast_access_row",
            EMOJI_FAST_ACCESS_ROW_FEATURE_MARKER,
        )
        assertEquals(
            "Ldev/jason/gboardpatches/extension/emojibar/GboardEmojiFastAccessRowRuntime;" +
                "->closeUnlessKeyboardVisible(Ljava/lang/Object;Landroid/view/View;)V",
            runtimeDescriptor,
        )
        assertEquals(
            listOf(gboardPatchesExtensionCarrierPatch),
            gboardEmojiFastAccessRowBytecodePatch.dependencies.toList(),
        )
        assertTrue(
            gboardEmojiFastAccessRowBytecodePatch.dependencies.contains(
                gboardPatchesExtensionCarrierPatch,
            ),
        )
        for (targetedPatch in listOf(
            patch,
            gboardEmojiFastAccessRowFeatureMarkerPatch,
            gboardEmojiFastAccessRowBytecodePatch,
        )) {
            val targets = targetedPatch.compatibility.orEmpty()
                .flatMap { compatibility -> compatibility.targets }
            assertEquals(
                listOf("18.8.3.1022711984-release-arm64-v8a"),
                targets.map { target -> target.version },
            )
            assertTrue(targets.none { target -> target.isExperimental })
        }
    }

    private fun buildReleaseStockMethod(): MutableMethod = buildStockCloseMethod(
        controllerType = releaseControllerType,
        includeLeadingTeardown = true,
        includeTrailingTeardown = true,
    )

    private fun buildSyntheticStockMethod(): MutableMethod = buildStockCloseMethod(
        controllerType = syntheticControllerType,
        constBeforeControllerRead = true,
    )

    private fun buildStockCloseMethod(
        controllerType: String = releaseControllerType,
        registerCount: Int = 3,
        controllerRegister: Int = 0,
        nullRegister: Int = 1,
        nullLiteral: Int = 0,
        includeNullConst: Boolean = true,
        constBeforeControllerRead: Boolean = false,
        includeLeadingTeardown: Boolean = false,
        includeTrailingTeardown: Boolean = false,
    ): MutableMethod {
        val method = ImmutableMethod(
            peerType,
            "h",
            emptyList(),
            "V",
            publicFinal,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(registerCount),
        ).toMutable()
        val controllerField = "$peerType->i:$controllerType"
        val body = buildString {
            if (includeLeadingTeardown) {
                appendLine("invoke-virtual {p0}, $peerType->e()V")
            }
            if (constBeforeControllerRead) {
                if (includeNullConst) {
                    appendLine("const/4 v$nullRegister, 0x${nullLiteral.toString(16)}")
                }
                appendLine("iget-object v$controllerRegister, p0, $controllerField")
            } else {
                appendLine("iget-object v$controllerRegister, p0, $controllerField")
                if (includeNullConst) {
                    appendLine("const/4 v$nullRegister, 0x${nullLiteral.toString(16)}")
                }
            }
            appendLine("if-eqz v$controllerRegister, :cond_0")
            appendLine("invoke-virtual {v$controllerRegister}, $controllerType->close()V")
            appendLine("iput-object v$nullRegister, p0, $controllerField")
            appendLine(":cond_0")
            if (includeTrailingTeardown) {
                appendLine("iget-object v0, p0, $peerType->v:Lorm;")
                appendLine("invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V")
            }
            append("return-void")
        }
        method.addInstructions(0, body)
        return method
    }
}
