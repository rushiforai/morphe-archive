package semicoloncolonel.mobilestream.patches.netflix.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import semicoloncolonel.mobilestream.patches.netflix.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// Netflix can turn picture-in-picture off per device through a server config
// flag, DeviceConfigData.shouldDisablePip. Forcing it to report "not disabled"
// keeps picture-in-picture available even where Netflix switched it off. It is
// a plain boolean read with no DRM or server round trip; picture-in-picture
// itself uses the standard Android APIs.
//
// Two shapes, both handled here so every target keeps working:
//   - 9.92/9.93: DeviceConfigData keeps its name and exposes the flag through
//     a getShouldDisablePip() passthrough. The getter is forced to return 0.
//   - 9.94+: DeviceConfigData is obfuscated to a Kotlin data class with a plain
//     `public final shouldDisablePip:Z` field and no getter; readers read the
//     field directly. The field is identified by its stable name and forced to
//     0 in the constructor, so every instance reports "not disabled".
private object ShouldDisablePipFingerprint : Fingerprint(
    definingClass = "Lcom/netflix/mediaclient/service/webclient/model/leafs/DeviceConfigData;",
    name = "getShouldDisablePip",
    returnType = "Z",
)

private const val PIP_FIELD = "shouldDisablePip"

@Suppress("unused")
val enablePictureInPicturePatch = bytecodePatch(
    name = "Picture-in-Picture always on",
    description = "Keeps picture-in-picture available even when Netflix turns it off for your device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // Old shape: the named getter passthrough.
        val getter = ShouldDisablePipFingerprint.methodOrNull
        if (getter != null) {
            getter.returnEarly("const/4 v0, 0x0\nreturn v0")
            return@execute
        }

        // New shape: force the boolean field to 0 wherever the constructor sets
        // it. The field name survives obfuscation even though the class name
        // does not.
        val owners = buildList {
            classDefForEach { classDef ->
                if (classDef.fields.any { it.name == PIP_FIELD && it.type == "Z" }) add(classDef.type)
            }
        }
        if (owners.isEmpty()) throw PatchException("Netflix shouldDisablePip field not found")

        var forced = 0
        owners.forEach { type ->
            mutableClassDefBy(type).methods
                .filter { it.name == "<init>" && it.implementation != null }
                .forEach { constructor ->
                    val instructions = constructor.implementation!!.instructions.toList()
                    // Edit from the end so earlier indices stay valid.
                    instructions.indices.reversed().forEach { index ->
                        val instruction = instructions[index]
                        if (instruction.opcode == Opcode.IPUT_BOOLEAN) {
                            val field = (instruction as ReferenceInstruction).reference as? FieldReference
                            if (field?.name == PIP_FIELD) {
                                val valueRegister = (instruction as TwoRegisterInstruction).registerA
                                constructor.addInstruction(index, "const/4 v$valueRegister, 0x0")
                                forced++
                            }
                        }
                    }
                }
        }
        if (forced == 0) throw PatchException("Netflix shouldDisablePip field is never assigned")
    }
}
