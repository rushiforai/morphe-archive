/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.SupportedAbi

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import java.io.File
import java.security.MessageDigest
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CompactBirthdayCardsPatchTest {
    private val image = "Landroidx/appcompat/widget/ZAppCompatImageView;"
    private val item = "Lcom/zing/zalo/zdesign/component/ListItem;"
    private val drawable = "Landroid/graphics/drawable/Drawable;"

    private fun fixture(
        relocated: Boolean = false,
        clearImage: Boolean = true,
        visibilityValue: Int = 8,
        clearValue: Int = 0,
        wrongKey: Boolean = false,
        wrongLayer: Boolean = false,
        wrongComparison: Boolean = false,
    ): MutableMethodImplementation {
        val body = MutableMethodImplementation(16)
        val r = if (relocated) 6 else 0
        fun nop() = body.addInstruction(BuilderInstruction10x(Opcode.NOP))
        fun virtual(cls: String, name: String, args: List<String>, ret: String, vararg registers: Int) {
            val regs = (registers.toList() + List(5) { 0 }).take(5)
            body.addInstruction(BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, registers.size,
                regs[0], regs[1], regs[2], regs[3], regs[4], ImmutableMethodReference(cls, name, args, ret)))
        }
        body.addInstruction(BuilderInstruction21c(Opcode.CHECK_CAST, r, ImmutableTypeReference(image)))
        body.addInstruction(BuilderInstruction21s(Opcode.CONST_16, r + 1, visibilityValue))
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, r + 5, 0))
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, r + 6, clearValue))
        virtual(item, "setSubtitle", listOf("Ljava/lang/CharSequence;"), "V", r + 2, r + 3)
        virtual(item, "getBadgeSubtitle", emptyList(), "Lcom/zing/zalo/zdesign/component/Badge;", r + 2)
        val key = ImmutableStringReference(BIRTHDAY_ART_KEY)
        body.addInstruction(if (relocated) BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, r + 4, key)
            else BuilderInstruction21c(Opcode.CONST_STRING, r + 4, key))
        val pref = ImmutableMethodReference("Lfixture/Config;", "read", listOf("Ljava/lang/String;", "I"), "I")
        if (relocated) {
            nop()
            body.addInstruction(BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, r + 4, 2, pref))
        } else {
            body.addInstruction(BuilderInstruction35c(Opcode.INVOKE_STATIC, 2,
                if (wrongKey) r + 3 else r + 4, r + 5, 0, 0, 0, pref))
        }
        body.addInstruction(BuilderInstruction11x(Opcode.MOVE_RESULT, r + 4))
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, r + 7, 1))
        if (relocated) nop()
        val branchIndex = body.instructions.size
        virtual("Landroid/graphics/drawable/LayerDrawable;", "setDrawableByLayerId", listOf("I", drawable), "Z",
            r + 8, r + 1, r + 3)
        virtual(image, "setImageDrawable", listOf(drawable), "V", r, if (wrongLayer) r + 3 else r + 8)
        virtual("Landroid/view/View;", "setVisibility", listOf("I"), "V", r, r + 5)
        body.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        val cleanupIndex = body.instructions.size
        if (relocated) nop()
        virtual("Landroid/view/View;", "setVisibility", listOf("I"), "V", r, r + 1)
        virtual(image, "setImageDrawable", listOf(drawable), "V", if (clearImage) r else r + 2, r + 6)
        body.addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
        val target = body.newLabelForIndex(cleanupIndex)
        val compareConstant = if (wrongComparison) r + 3 else r + 7
        body.addInstruction(branchIndex, if (relocated) BuilderInstruction22t(Opcode.IF_NE, compareConstant, r + 4, target)
            else BuilderInstruction22t(Opcode.IF_NE, r + 4, compareConstant, target))
        return body
    }

    private fun method(body: MutableMethodImplementation, static: Boolean, param: String = "Lfixture/Row;") =
        ImmutableMethod("Lfixture/Holder;", "bind", listOf(ImmutableMethodParameter(param, emptySet(), null)),
            "V", AccessFlags.PUBLIC.value or if (static) AccessFlags.STATIC.value else 0, emptySet(), emptySet(), body)

    @Test fun catalogEntryIsOptInAndIndependent() {
        assertFalse(compactBirthdayCardsPatch.default)
        assertTrue(compactBirthdayCardsPatch.dependencies.isEmpty())
        val host = checkNotNull(compactBirthdayCardsPatch.compatibility).single()
        assertEquals("com.zing.zalo", host.packageName)
        assertEquals(3, host.targets.size)
        val target = host.targets.single { it.version == "26.12.01" }
        assertEquals("26.12.01", target.version)
        assertEquals(32, target.minSdk)
        val preview = host.targets.single { it.version == "26.12.02" }
        assertEquals(29, preview.minSdk)
        assertTrue(preview.isExperimental)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 261202903), preview.versionCodes)
        val r1 = host.targets.single { it.version == "26.12.02.r1" }
        assertEquals(24, r1.minSdk)
        assertTrue(r1.isExperimental)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 261202911), r1.versionCodes)
    }

    @Test fun onlyRedirectsArtworkToExistingCleanup() {
        for (body in listOf(fixture(), fixture(relocated = true))) {
            val original = body.instructions.toList()
            val index = original.indices.single { original[it].opcode == Opcode.IF_NE }
            val previous = original[index] as BuilderInstruction22t
            assertTrue(isBirthdayArtBinder(method(body, static = false)))
            installCompactBirthdayCards(body)
            val actual = body.instructions
            val jump = actual[index] as BuilderInstruction30t
            assertEquals(Opcode.GOTO_32, jump.opcode)
            assertSame(previous.target, jump.target)
            assertEquals(original.size, actual.size)
            original.indices.filter { it != index }.forEach { assertSame(original[it], actual[it]) }
            assertFalse(isBirthdayArtBinder(method(body, static = false)))
        }
    }

    @Test fun rejectsWrongMethodSignature() {
        assertFalse(isBirthdayArtBinder(method(fixture(), static = true)))
        assertFalse(isBirthdayArtBinder(method(fixture(), static = false, param = "I")))
    }

    @Test fun refusesChangedCleanupAndComparisonWithoutMutation() {
        for (body in listOf(fixture(clearImage = false), fixture(visibilityValue = 4), fixture(clearValue = 1),
            fixture(wrongComparison = true), fixture(wrongKey = true), fixture(wrongLayer = true))) {
            val original = body.instructions.toList()
            assertFalse(isBirthdayArtBinder(method(body, static = false)))
            assertFailsWith<IllegalArgumentException> { installCompactBirthdayCards(body) }
            assertEquals(original, body.instructions)
        }
    }

    @Test fun refusesDuplicatePreferenceAndAlternateEntryWithoutMutation() {
        val duplicate = fixture().apply {
            addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(BIRTHDAY_ART_KEY)))
        }
        val alternateEntry = fixture().apply {
            addInstruction(BuilderInstruction30t(Opcode.GOTO_32, newLabelForIndex(1)))
        }
        for (body in listOf(duplicate, alternateEntry)) {
            val original = body.instructions.toList()
            assertFailsWith<IllegalArgumentException> { installCompactBirthdayCards(body) }
            assertEquals(original, body.instructions)
        }
    }

    @Test fun stockDexHasExactlyOneSemanticMatch() {
        val stockPath = System.getenv("KZX_ZALO_STOCK_APK")
        assumeTrue(!stockPath.isNullOrBlank(), "Set KZX_ZALO_STOCK_APK to the verified 261201901 Play base APK")
        verifyStockDex(File(checkNotNull(stockPath)), "ed05c24edb0fc3ce3e752a9cf3ebe0bd6d89ab1bbbde47467f0b3857b5fa6b20")
    }

    @Test fun previewDexHasExactlyOneSemanticMatch() {
        val stockPath = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!stockPath.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to verified 261202903 base")
        verifyStockDex(File(checkNotNull(stockPath)), "2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444")
    }

    private fun verifyStockDex(apk: File, expectedSha: String) {
        val digest = MessageDigest.getInstance("SHA-256")
        apk.inputStream().buffered().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val size = input.read(buffer)
                if (size < 0) break
                digest.update(buffer, 0, size)
            }
        }
        assertEquals(expectedSha, digest.digest().joinToString("") { "%02x".format(it) })
        val container = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault())
        val matches = container.dexEntryNames.asSequence().flatMap { entry ->
            checkNotNull(container.getEntry(entry)).dexFile.classes.asSequence()
        }.flatMap { it.methods.asSequence() }.filter(::isBirthdayArtBinder).toList()
        assertEquals(1, matches.size)
        val body = MutableMethodImplementation(checkNotNull(matches.single().implementation))
        val original = body.instructions.toList()
        installCompactBirthdayCards(body)
        val patched = body.instructions
        assertEquals(original.size, patched.size)
        val changed = original.indices.single { original[it] !== patched[it] }
        assertEquals(Opcode.IF_NE, original[changed].opcode)
        assertEquals(Opcode.GOTO_32, patched[changed].opcode)
        assertSame((original[changed] as BuilderInstruction22t).target,
            (patched[changed] as BuilderInstruction30t).target)
    }
}
