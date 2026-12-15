package app.zdrgon.patches.photoretouch.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.zdrgon.patches.photoretouch.shared.Constants.COMPATIBILITY_PHOTO_RETOUCH
import app.zdrgon.patches.photoretouch.shared.Strings
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

private val SIGNATURE_GATE_SIGNATURE = byteArrayOf(
    0xE0.toByte(), 0x03, 0x40, 0xF9.toByte(), 0x14, 0x00, 0x00, 0x94.toByte(),
    0x1F, 0x1C, 0x00, 0x72, 0x40, 0x01, 0x00, 0x54,
    0x88.toByte(), 0x16, 0x40, 0xF9.toByte(), 0xE9.toByte(), 0x07, 0x40, 0xF9.toByte(),
    0x1F, 0x01, 0x09, 0xEB.toByte(), 0xA1.toByte(), 0x01, 0x00, 0x54,
)

private val NOP_INSTRUCTION = byteArrayOf(0x1F, 0x20, 0x03, 0xD5.toByte())

private val CHK_SIGNATURE = byteArrayOf(
    0xFD.toByte(), 0x7B, 0xBA.toByte(), 0xA9.toByte(), 0xFC.toByte(), 0x6F, 0x01, 0xA9.toByte(),
    0xFD.toByte(), 0x03, 0x00, 0x91.toByte(), 0xFA.toByte(), 0x67, 0x02, 0xA9.toByte(),
    0xF8.toByte(), 0x5F, 0x03, 0xA9.toByte(), 0xF6.toByte(), 0x57, 0x04, 0xA9.toByte(),
    0xF4.toByte(), 0x4F, 0x05, 0xA9.toByte(), 0xFF.toByte(), 0x43, 0x00, 0xD1.toByte(),
)

private val RETURN_ZERO = byteArrayOf(
    0x00, 0x00, 0x80.toByte(), 0x52, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(),
)

private val GPU_SIGNATURE = byteArrayOf(
    0xFD.toByte(), 0x7B, 0xBC.toByte(), 0xA9.toByte(), 0xF7.toByte(), 0x0B, 0x00, 0xF9.toByte(),
    0xF6.toByte(), 0x57, 0x02, 0xA9.toByte(), 0xF4.toByte(), 0x4F, 0x03, 0xA9.toByte(),
    0xFD.toByte(), 0x03, 0x00, 0x91.toByte(), 0x08, 0x00, 0x40, 0xF9.toByte(),
    0xF3.toByte(), 0x03, 0x00, 0xAA.toByte(), 0xF4.toByte(), 0x03, 0x01, 0xAA.toByte(),
)

private val RETURN_ONE = byteArrayOf(
    0x20, 0x00, 0x80.toByte(), 0x52, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(),
)

private val bypassJavaSignatureHelpersPatch = bytecodePatch(
    description = Strings.BYPASS_SIGNATURE_HELPER_DESCRIPTION,
) {
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val holders = mutableListOf<String>()
        classDefForEach { classDef ->
            val matches = classDef.methods.any { method ->
                if (method.name != "b" || method.returnType != "Ljava/lang/String;") return@any false
                if (method.accessFlags != AccessFlags.PUBLIC.value or AccessFlags.STATIC.value) return@any false
                val strings = method.implementation?.instructions?.mapNotNull { insn ->
                    if (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) {
                        ((insn as ReferenceInstruction).reference as StringReference).string
                    } else null
                }?.toSet() ?: emptySet()
                Strings.BYPASS_SIGNATURE_ANCHOR_MPM in strings &&
                    Strings.BYPASS_SIGNATURE_ANCHOR_MYAPP in strings &&
                    Strings.BYPASS_SIGNATURE_ANCHOR_APPLICATION in strings
            }
            if (matches) holders += classDef.type
        }
        if (holders.size != 37) {
            throw PatchException(
                Strings.BYPASS_SIGNATURE_HELPER_COUNT_MISMATCH.format(
                    holders.size.toString(),
                    "37"
                )
            )
        }
        var rewritten = 0
        for (type in holders) {
            for (method in mutableClassDefBy(type).methods) {
                if (method.name != "b" || method.returnType != "Ljava/lang/String;") continue
                val strings = method.implementation?.instructions?.mapNotNull { insn ->
                    if (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) {
                        ((insn as ReferenceInstruction).reference as StringReference).string
                    } else null
                }?.toSet() ?: emptySet()
                if (Strings.BYPASS_SIGNATURE_ANCHOR_MPM !in strings) continue
                method.addInstructions(
                    0,
                    "const-string/jumbo v0, \"${Strings.BYPASS_SIGNATURE_CERT}\"\nreturn-object v0"
                )
                rewritten++
            }
        }
        if (rewritten != 37) {
            throw PatchException(
                Strings.BYPASS_SIGNATURE_HELPER_COUNT_MISMATCH.format(
                    rewritten.toString(),
                    "37"
                )
            )
        }
        logger.info(Strings.BYPASS_SIGNATURE_HELPER_LOG.format(rewritten.toString()))
    }
}

@Suppress("unused")
val bypassSignatureCheckPatch = rawResourcePatch(
    name = Strings.BYPASS_SIGNATURE_NAME,
    description = Strings.BYPASS_SIGNATURE_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTO_RETOUCH)
    dependsOn(bypassJavaSignatureHelpersPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        fun patchLib(path: String, signature: ByteArray, replacementOffset: Int, replacement: ByteArray, label: String) {
            val libFile = get(path)
            if (!libFile.exists()) {
                throw PatchException(Strings.BYPASS_SIGNATURE_LIB_NOT_FOUND)
            }
            val bytes = libFile.readBytes()
            var foundOffset = -1
            var count = 0
            for (i in 0..bytes.size - signature.size) {
                var match = true
                for (j in signature.indices) {
                    if (bytes[i + j] != signature[j]) {
                        match = false
                        break
                    }
                }
                if (match) {
                    count++
                    if (foundOffset == -1) foundOffset = i
                }
            }
            if (count != 1) {
                throw PatchException(
                    Strings.BYPASS_SIGNATURE_MISMATCH.format(label, count.toString())
                )
            }
            val offset = foundOffset + replacementOffset
            for (j in replacement.indices) {
                bytes[offset + j] = replacement[j]
            }
            logger.info(Strings.BYPASS_SIGNATURE_LOG.format(offset.toString()))
            libFile.writeBytes(bytes)
        }

        patchLib(
            Strings.BYPASS_SIGNATURE_LIB_PATH,
            SIGNATURE_GATE_SIGNATURE,
            12,
            NOP_INSTRUCTION,
            Strings.BYPASS_SIGNATURE_GATE_LABEL
        )
        patchLib(
            Strings.BYPASS_SIGNATURE_CHK_LIB_PATH,
            CHK_SIGNATURE,
            0,
            RETURN_ZERO,
            Strings.BYPASS_SIGNATURE_CHK_LABEL
        )
        patchLib(
            Strings.BYPASS_SIGNATURE_GPU_LIB_PATH,
            GPU_SIGNATURE,
            0,
            RETURN_ONE,
            Strings.BYPASS_SIGNATURE_GPU_LABEL
        )
    }
}
