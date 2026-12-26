package io.github.wunderwungiel.patches.flame

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.util.AppArchive
import java.security.MessageDigest
import kotlin.test.*
import org.junit.jupiter.api.Assumptions.assumeTrue

class FlamePatchTest {
    @Test
    fun `compatibility accepts only analyzed Flame 1_16_3 ARM64 and ARMv7 metadata`() {
        val target = FlameBuild.compatibility.targets.single()
        assertEquals("1.16.3", target.version)
        assertEquals(mapOf(SupportedAbi.ARM64_V8A to 103, SupportedAbi.ARMEABI_V7A to 103), target.versionCodes)
        assertEquals(32, target.minSdk)
        assertFalse(target.isExperimental)
        assertNull(target.description)

        fun metadata(packageName: String, version: String, code: String): PackageMetadata =
            PackageMetadata::class.java.declaredConstructors.single()
                .newInstance(packageName, version, code, null) as PackageMetadata

        FlameBuild.validate(metadata("com.aura.streaktracker", "1.16.3", "103"))
        for ((version, code) in listOf("1.16.2" to "100", "1.16.3" to "100", "1.16.2" to "103")) {
            assertFailsWith<PatchException> { FlameBuild.validate(metadata("com.aura.streaktracker", version, code)) }
        }
    }

    @Test
    fun `patch metadata is concise`() {
        assertEquals("Unlock premium", unlockPremiumPatch.name)
        assertEquals("Unlocks premium features and removes paywall restrictions.", unlockPremiumPatch.description)
        assertTrue(unlockPremiumPatch.default)
    }

    @Test
    fun `unknown and truncated assets fail closed`() {
        for (bytes in listOf(byteArrayOf(), ByteArray(128), ByteArray(7_051_512))) {
            assertFailsWith<PatchException> { PremiumEdits.apply(bytes) }
            assertFailsWith<PatchException> { SigningCompatibility.apply(bytes) }
        }
    }

    @Test
    fun `integration - exact Hermes edits preserve all unrelated bytes and checksum`() {
        val path = System.getProperty("flame.test.archive")
        assumeTrue(!path.isNullOrBlank(), "Set FLAME_TEST_ARCHIVE to the authorized original")
        val original = AppArchive(path!!).use { it.read(FlameBuild.assetPath) }
        val patched = PremiumEdits.apply(original)
        assertEquals(FlameBuild.patchedSha256, NativePatcher.sha256(patched))
        assertEquals(original.size, patched.size)
        val edits = PremiumEdits.edits.sortedBy { it.offset }
        var previousEnd = 0
        for (edit in edits) {
            assertTrue(edit.offset >= previousEnd)
            assertContentEquals(original.copyOfRange(previousEnd, edit.offset), patched.copyOfRange(previousEnd, edit.offset))
            assertContentEquals(edit.after, patched.copyOfRange(edit.offset, edit.offset + edit.after.size))
            previousEnd = edit.offset + edit.after.size
        }
        assertContentEquals(original.copyOfRange(previousEnd, original.size - 20), patched.copyOfRange(previousEnd, patched.size - 20))
        assertContentEquals(MessageDigest.getInstance("SHA-1").digest(patched.copyOfRange(0, patched.size - 20)),
            patched.copyOfRange(patched.size - 20, patched.size))
        // Execute the small selector bodies with either persisted state.
        for (state in listOf(false, true)) {
            assertTrue(runSelector(patched, 0x4db33f, state))
            assertTrue(runSelector(patched, 0x4e73aa, state))
            assertFalse(runSelector(patched, 0x4f2c20, state))
            assertFalse(runSelector(patched, 0x4dcf15, state))
            assertTrue(runSelector(patched, 0x3e4dd5, state))
        }
        assertFailsWith<PatchException> { PremiumEdits.apply(patched) }
        val altered = original.copyOf().also { it[1000] = (it[1000].toInt() xor 1).toByte() }
        assertFailsWith<PatchException> { PremiumEdits.apply(altered) }
    }

    @Test
    fun `integration - licensing entry point returns without altering other DEX code`() {
        val path = System.getProperty("flame.test.archive")
        assumeTrue(!path.isNullOrBlank(), "Set FLAME_TEST_ARCHIVE to the authorized original")
        val original = AppArchive(path!!).use { it.read(SigningCompatibility.dexPath) }
        val patched = SigningCompatibility.apply(original)
        assertEquals(SigningCompatibility.patchedSha256, NativePatcher.sha256(patched))
        assertContentEquals(original.copyOfRange(32, SigningCompatibility.offset),
            patched.copyOfRange(32, SigningCompatibility.offset))
        assertContentEquals(original.copyOfRange(SigningCompatibility.offset + 4, original.size),
            patched.copyOfRange(SigningCompatibility.offset + 4, patched.size))
        assertContentEquals(MessageDigest.getInstance("SHA-1").digest(patched.copyOfRange(32, patched.size)),
            patched.copyOfRange(12, 32))
        val dex = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), patched.inputStream())
        val client = dex.classes.single { it.type == "Lcom/pairip/licensecheck/LicenseClient;" }
        val method = client.methods.single { it.name == "checkLicense" }
        assertEquals(listOf("Landroid/content/Context;"), method.parameterTypes.map { it.toString() })
        assertEquals("V", method.returnType)
        assertEquals(Opcode.RETURN_VOID, method.implementation!!.instructions.first().opcode)
        assertFailsWith<PatchException> { SigningCompatibility.apply(patched) }
    }

    private fun runSelector(bytes: ByteArray, start: Int, state: Boolean): Boolean {
        val registers = arrayOfNulls<Any>(4)
        var pc = start
        repeat(20) {
            val instructionStart = pc
            when (val opcode = bytes[pc++].toInt() and 255) {
                0x89 -> { // LoadParam (the original selector's state argument)
                    registers[bytes[pc++].toInt() and 255] = state
                    assertEquals(1, bytes[pc++].toInt())
                }
                0x95 -> registers[bytes[pc++].toInt() and 255] = true
                0x17, 0x19 -> { // StrictEq and StrictNeq
                    val destination = bytes[pc++].toInt() and 255
                    val left = bytes[pc++].toInt() and 255
                    val right = bytes[pc++].toInt() and 255
                    registers[destination] = (registers[left] == registers[right]) == (opcode == 0x17)
                }
                0xb3 -> { // JmpFalse
                    val relative = bytes[pc++].toInt() and 255
                    val condition = registers[bytes[pc++].toInt() and 255] as Boolean
                    if (!condition) pc = instructionStart + relative
                }
                0x76 -> return registers[bytes[pc].toInt() and 255] as Boolean
                else -> error("Unexpected selector opcode $opcode")
            }
        }
        error("Selector did not return")
    }
}
