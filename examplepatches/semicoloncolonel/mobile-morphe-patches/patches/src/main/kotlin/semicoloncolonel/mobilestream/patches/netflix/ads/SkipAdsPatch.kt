package semicoloncolonel.mobilestream.patches.netflix.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import semicoloncolonel.mobilestream.patches.netflix.shared.Constants

// Ads on Netflix's ad-supported plans are scheduled through a playback config
// object that holds the breaks as two lists, `adBreaks` and `defaultAdBreaks`.
// The breaks are hydrated (fetched) when the player reaches them — the app has
// an AdBreakHydrationRequest for exactly that — rather than being stitched into
// the title's own stream, so clearing the schedule leaves nothing to hydrate
// and the title plays straight through.
//
// The two lists are plain fields on a Kotlin data class with no getters;
// readers read them directly. They are forced to an empty list in the class's
// constructor, so every instance reports no breaks. The class is obfuscated, so
// it is found by the two stable field names rather than by name. The field is
// left empty rather than null so readers that call List methods do not crash.
//
// Experimental: the maintainer's account is ad-free, so this cannot be
// confirmed on the test device. It needs checking on an ad-supported plan.

private val AD_BREAK_FIELDS = setOf("adBreaks", "defaultAdBreaks")
private const val LIST = "Ljava/util/List;"

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads (experimental)",
    description = "Clears the ad breaks scheduled in on-demand videos on ad-supported plans, so a " +
        "title plays without them. Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // The ad schedule class: the one holding both break lists.
        val owners = buildList {
            classDefForEach { classDef ->
                val fieldNames = classDef.fields.filter { it.type == LIST }.map { it.name }.toSet()
                if (fieldNames.containsAll(AD_BREAK_FIELDS)) add(classDef.type)
            }
        }
        if (owners.isEmpty()) throw PatchException("Netflix ad-break schedule not found")

        var forced = 0
        owners.forEach { type ->
            mutableClassDefBy(type).methods
                .filter { it.name == "<init>" && it.implementation != null }
                .forEach { constructor ->
                    val instructions = constructor.implementation!!.instructions.toList()
                    // Edit from the end so earlier indices stay valid.
                    instructions.indices.reversed().forEach { index ->
                        val instruction = instructions[index]
                        if (instruction.opcode == Opcode.IPUT_OBJECT) {
                            val field = (instruction as ReferenceInstruction).reference as? FieldReference
                            if (field != null && field.name in AD_BREAK_FIELDS && field.type == LIST) {
                                val register = (instruction as TwoRegisterInstruction).registerA
                                constructor.addInstructions(
                                    index,
                                    "invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;\n" +
                                        "move-result-object v$register",
                                )
                                forced++
                            }
                        }
                    }
                }
        }
        if (forced == 0) throw PatchException("Netflix ad-break lists are never assigned")
    }
}
