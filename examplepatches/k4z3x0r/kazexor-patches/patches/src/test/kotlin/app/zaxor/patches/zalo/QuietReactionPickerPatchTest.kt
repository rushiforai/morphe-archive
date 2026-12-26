/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.SupportedAbi

import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.io.File
import java.security.MessageDigest
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class QuietReactionPickerPatchTest {
    @Test fun optInWithoutDependencies() {
        assertFalse(quietReactionPickerPatch.default)
        assertTrue(quietReactionPickerPatch.dependencies.isEmpty())
        val targets = checkNotNull(quietReactionPickerPatch.compatibility).single().targets
        assertEquals(3, targets.size)
        assertEquals(32, targets.single { it.version == "26.12.01" }.minSdk)
        val preview = targets.single { it.version == "26.12.02" }
        assertEquals(29, preview.minSdk)
        assertTrue(preview.isExperimental)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 261202903), preview.versionCodes)
        val r1 = targets.single { it.version == "26.12.02.r1" }
        assertEquals(24, r1.minSdk)
        assertTrue(r1.isExperimental)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 261202911), r1.versionCodes)
    }

    @Test fun playDexHasOneMatchAndDriftFailsBeforeMutation() {
        val path = System.getenv("KZX_ZALO_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_STOCK_APK to verified 261201901 Play base")
        verifyStockDex(File(checkNotNull(path)), "ed05c24edb0fc3ce3e752a9cf3ebe0bd6d89ab1bbbde47467f0b3857b5fa6b20")
    }

    @Test fun previewDexSupportsBothHintOptions() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to verified 261202903 base")
        verifyStockDex(File(checkNotNull(path)), "2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444")
    }

    private fun verifyStockDex(apk: File, expectedSha: String) {
        val sha = MessageDigest.getInstance("SHA-256")
        apk.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val size = input.read(buffer)
                if (size < 0) break
                sha.update(buffer, 0, size)
            }
        }
        assertEquals(expectedSha, sha.digest().joinToString("") { "%02x".format(it) })
        val dex = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault())
        val candidate = dex.dexEntryNames.asSequence().flatMap { dex.getEntry(it)!!.dexFile.classes.asSequence() }
            .filter { it.type == "Lcom/zing/zalo/ui/widget/reaction/bottomsheet/ExpandReactionPickerBottomSheet;" }
            .flatMap { it.methods.asSequence() }.mapNotNull { it.implementation }
            .filter { findReactionTipGate(it) != null }.single()
        val body = MutableMethodImplementation(candidate)
        val original = body.instructions.toList()
        val index = checkNotNull(findReactionTipGate(body))
        suppressReactionTips(body)
        assertEquals(index, original.indices.single { original[it] !== body.instructions[it] })
        assertEquals(original.size, body.instructions.size)
        assertSame((original[index] as BuilderInstruction21t).target,
            (body.instructions[index] as BuilderInstruction30t).target)

        val keepFavorites = MutableMethodImplementation(candidate)
        val beforeSelective = keepFavorites.instructions.toList()
        val chooseGate = checkNotNull(findChooseTipGate(keepFavorites))
        val chooseBranch = beforeSelective[chooseGate] as BuilderInstruction21t
        val adapterAt = chooseBranch.target.location.index
        suppressChooseTip(keepFavorites)
        assertEquals(chooseGate, beforeSelective.indices.single { beforeSelective[it] !== keepFavorites.instructions[it] })
        assertSame(chooseBranch.target, (keepFavorites.instructions[chooseGate] as BuilderInstruction30t).target)
        assertSame(beforeSelective[adapterAt], keepFavorites.instructions[adapterAt])
        assertEquals(index, findReactionTipGate(keepFavorites))

        val changedAdapter = MutableMethodImplementation(candidate)
        changedAdapter.replaceInstruction(adapterAt, BuilderInstruction10x(Opcode.NOP))
        val beforeDrift = changedAdapter.instructions.toList()
        assertFailsWith<IllegalArgumentException> { suppressChooseTip(changedAdapter) }
        assertEquals(beforeDrift, changedAdapter.instructions)

        for (token in listOf(CHOOSE_TIP, FAVORITES_TIP, REACTION_TIP_FLAG)) {
            val changed = MutableMethodImplementation(candidate)
            changed.addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(token)))
            val before = changed.instructions.toList()
            assertFailsWith<IllegalArgumentException> { suppressReactionTips(changed) }
            assertEquals(before, changed.instructions)
        }
    }
}
