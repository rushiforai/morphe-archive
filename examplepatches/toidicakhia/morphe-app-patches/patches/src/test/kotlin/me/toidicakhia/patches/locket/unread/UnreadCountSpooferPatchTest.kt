package me.toidicakhia.patches.locket.unread

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.smali.Smali
import com.android.tools.smali.smali.SmaliOptions
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class UnreadCountSpooferPatchTest {
    private val evidence = File("/tmp/bloomcode/locket262")
    private val patch = File("src/main/kotlin/me/toidicakhia/patches/locket/unread/UnreadCountSpooferPatch.kt").readText()
    private val logic = File("../extensions/extension/src/main/java/me/toidicakhia/extension/locket/unread/UnreadCountSpoofer.java").readText()
    private val settings = File("../extensions/extension/src/main/java/me/toidicakhia/extension/locket/unread/LocketUnreadSettings.java").readText()

    init {
        val metadata = evidence.resolve("manifest.json").readText()
        require("com.locket.Locket" in metadata && "\"2.6.2\"" in metadata) {
            "Exact decoded Locket 2.6.2 evidence must be mounted"
        }
    }

    @Test fun `exact native unread plural consumer is matched`() {
        val temp = Files.createTempDirectory("locket-unread-du7-").toFile()
        try {
            val match = nativeUnreadCountMethod(assemble(evidence.resolve("smali/classes/du7.smali"), temp))
            assertEquals("b(IILso6;La5a;)V", match.descriptor())
            assertTrue(match.instructions().any {
                (it as? ReferenceInstruction)?.reference.toString() ==
                    "Lpf7;->O(II[Ljava/lang/Object;Lso6;)Ljava/lang/String;"
            })
            assertEquals(1, match.instructions().count {
                it.opcode == Opcode.IF_GTZ
            })
            assertEquals(1, match.instructions().count {
                (it as? WideLiteralInstruction)?.wideLiteral == 0x7f0f0003L
            })
        } finally {
            temp.deleteRecursively()
        }
    }

    @Test fun `only the count argument is changed before the untouched stock rendering`() {
        val temp = Files.createTempDirectory("locket-unread-hook-").toFile()
        try {
            val method = nativeUnreadCountMethod(assemble(
                evidence.resolve("smali/classes/du7.smali"), temp)).toMutable()
            val original = method.instructions.toList()
            method.addInstruction(0, "invoke-static {}, Lme/toidicakhia/extension/locket/unread/LocketUnreadSettings;->markApplied()V")
            method.addInstruction(1, "invoke-static { p0 }, Lme/toidicakhia/extension/locket/unread/LocketUnreadSettings;->spoofCount(I)I")
            method.addInstruction(2, "move-result p0")
            val modified = method.instructions.toList()
            assertEquals(original, modified.drop(3))
            assertEquals("Lme/toidicakhia/extension/locket/unread/LocketUnreadSettings;->spoofCount(I)I",
                (modified[1] as ReferenceInstruction).reference.toString())
            assertEquals(34, (original.first() as TwoRegisterInstruction).registerB)
            assertFalse(patch.contains("move-result p1"))
            assertFalse(patch.contains("->sendMessage"))
            assertFalse(patch.contains("->markAsRead"))
        } finally {
            temp.deleteRecursively()
        }
    }

    @Test fun `opt in defaults off and never accesses read or server state`() {
        assertFalse(locketUnreadCountSpoofPatch.default)
        assertEquals(setOf("2.6.2"), locketUnreadCountSpoofPatch.compatibility.orEmpty()
            .flatMap { it.targets.orEmpty() }.mapNotNull { it.version }.toSet())
        assertContains(settings, "\"locket_unread_count_spoof\", false, LocketPreferences.PROVIDER")
        assertContains(settings, "\"locket_unread_count\", 0, 0, UnreadCountSpoofer.MAX_COUNT")
        assertContains(settings, "UNREAD_COUNT_SPOOF.isActive()")
        val code = (logic + settings).replace(Regex("(?s)/\\*.*?\\*/|//[^\\r\\n]*"), "")
        for (forbidden in listOf("readAt", "markAsRead", "markMoment", "sendMessage", "updateConversation")) {
            assertFalse(forbidden in code, "Unread spoofer must not access $forbidden")
        }
        assertFalse(".set(" in settings)
    }

    private fun Method.instructions() = implementation!!.instructions
    private fun nativeUnreadCountMethod(classDef: ClassDef) = classDef.methods.single {
        it.name == "b" && it.parameterTypes == listOf("I", "I", "Lso6;", "La5a;") &&
            it.returnType == "V" && com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(it.accessFlags)
    }
    private fun Method.descriptor() = "$name(${parameterTypes.joinToString("")})$returnType"

    private fun assemble(smali: File, directory: File): ClassDef {
        val output = directory.resolve("input.dex")
        val options = SmaliOptions().apply { apiLevel = 27; outputDexFile = output.absolutePath; verboseErrors = true }
        assertTrue(Smali.assemble(options, smali.absolutePath), "Smali assembly failed for ${smali.path}")
        return DexFileFactory.loadDexFile(directory.resolve("input.dex"), Opcodes.forApi(27)).classes.single()
    }
}
