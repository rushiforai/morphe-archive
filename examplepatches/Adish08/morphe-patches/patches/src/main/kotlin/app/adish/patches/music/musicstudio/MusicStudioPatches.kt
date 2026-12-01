package app.adish.patches.music.musicstudio

import app.adish.patches.shared.Constants.COMPATIBILITY_MUSIC_STUDIO
import app.adish.patches.shared.createGmsCoreSupportPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SPOOFED_SIGNATURE_SHA1 = "fa57921802ae452e8e41965916fd8a5fb0298cb3"

private object MusicStudioOnCreateFingerprint : Fingerprint(
    definingClass = "Lsofeh/android/MainActivity;",
    strings = listOf("android.intent.action.HEADSET_PLUG", "android.hardware.usb.action.USB_DEVICE_ATTACHED"),
)

@Suppress("unused")
val unlockMusicStudioPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks ms_premium, ms_data, ms_usbmidi, and ms_microphone in ORG 2026 / Music Studio.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MUSIC_STUDIO)

    execute {
        MusicStudioOnCreateFingerprint.method.apply {
            val v6LoadIndex = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                        ref.definingClass == "Lsofeh/android/MainActivity;" && ref.name == "V6"
                    } == true
            }
            if (v6LoadIndex < 0) {
                throw PatchException("Could not find MainActivity.V6 load in onCreate")
            }

            val aputIndex = (v6LoadIndex until instructions.size).firstOrNull { i ->
                instructions[i].opcode == Opcode.APUT_BOOLEAN
            } ?: throw PatchException("Could not find APUT_BOOLEAN for MainActivity.V6")

            val valueReg = getInstruction<OneRegisterInstruction>(aputIndex).registerA
            addInstruction(aputIndex, "const/4 v$valueReg, 0x1")
        }
    }
}

@Suppress("unused")
val musicStudioGmsCorePatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_MUSIC_STUDIO,
    spoofedSignatureSha1 = SPOOFED_SIGNATURE_SHA1,
)
