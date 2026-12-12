package semicoloncolonel.mobilestream.patches.netflix.misc

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.netflix.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// Netflix reads two autoplay preferences from the signed-in profile:
//
//   disableVideoMerchAutoPlay -> auto-play preview trailers while browsing
//   isAutoPlayEnabled         -> auto-advance to the next episode
//
// They are no-argument boolean getters on the UserProfile model. These are
// normally account settings behind Netflix's website; the patch makes them
// local toggles in the app instead.
//
// Two shapes, both handled so every target keeps working:
//   - 9.92/9.93: the profile keeps readable method names, so the getters are
//     forced on every class that declares `disableVideoMerchAutoPlay()Z` or
//     `isAutoPlayEnabled()Z`.
//   - 9.94+: R8 renames the getters (e()Z, r()Z) and the UserProfile interface,
//     so they cannot be matched by name. Each profile serializes itself to JSON
//     and the JSON keys are kept: the getter whose result is written under
//     "disableVideoMerchAutoPlay" / "autoPlayOn" is the one to force, and it is
//     then forced on every class implementing the interface that declares it.

private fun isGetter(name: String): (Method) -> Boolean = { method ->
    method.name == name &&
        method.returnType == "Z" &&
        method.parameterTypes.isEmpty() &&
        method.implementation != null
}

private fun Method.isNoArgBoolean() = returnType == "Z" && parameterTypes.isEmpty()

/**
 * Forces the obfuscated no-argument boolean getter whose result is serialized
 * under [jsonKey] (through JSONObject.put) to run [smali], on every class
 * implementing the interface that declares it. Returns how many methods were
 * forced. Used for builds that have renamed the getters past matching by name.
 */
private fun BytecodePatchContext.forceSerializedGetter(jsonKey: String, smali: String): Int {
    var getterName: String? = null
    var ownerType: String? = null

    classDefForEach outer@{ classDef ->
        if (getterName != null) return@outer
        classDef.methods.forEach methods@{ method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@methods
            val keyIndex = instructions.indexOfFirst {
                (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ((it as ReferenceInstruction).reference as? StringReference)?.string == jsonKey
            }
            if (keyIndex < 0) return@methods
            // The getter is the nearest no-argument ()Z method invoked before
            // the key is pushed (invoke, move-result, const-string, put).
            for (i in keyIndex - 1 downTo 0) {
                val reference = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                if (reference != null && reference.returnType == "Z" && reference.parameterTypes.isEmpty()) {
                    getterName = reference.name
                    ownerType = reference.definingClass
                    return@outer
                }
            }
        }
    }

    val name = getterName ?: return 0
    val owner = ownerType!!

    // Prefer the declaring interface so every profile implementation is forced;
    // fall back to the serializer's own class if no interface declares it.
    val interfaces = classDefByOrNull(owner)?.interfaces?.filter { interfaceType ->
        classDefByOrNull(interfaceType)?.methods?.any { it.name == name && it.isNoArgBoolean() } == true
    }.orEmpty()

    val classFilter: (ClassDef) -> Boolean =
        if (interfaces.isNotEmpty()) {
            { classDef -> classDef.interfaces.any { it in interfaces } }
        } else {
            { classDef -> classDef.type == owner }
        }

    return forEachMatchingMethod(classFilter, isGetter(name)) { it.returnEarly(smali) }
}

@Suppress("unused")
val disableAutoplayPatch = bytecodePatch(
    name = "Disable autoplay",
    description = "Stops Netflix from auto-playing preview trailers while you browse, and from " +
        "auto-advancing to the next episode. Each can be turned off on its own.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    val disablePreviews by booleanOption(
        key = "disablePreviews",
        default = true,
        title = "Stop preview autoplay",
        description = "Stops the preview trailers that play by themselves on the browse screen.",
        required = true,
    )
    val disableNextEpisode by booleanOption(
        key = "disableNextEpisode",
        default = true,
        title = "Stop next-episode autoplay",
        description = "Stops the next episode from starting on its own when one ends.",
        required = true,
    )

    execute {
        if (disablePreviews != true && disableNextEpisode != true) {
            throw PatchException("Enable at least one of the Disable autoplay options.")
        }

        // disableVideoMerchAutoPlay() == true means "do not auto-play previews".
        if (disablePreviews == true) {
            val on = "const/4 v0, 0x1\nreturn v0"
            var count = forEachMatchingMethod(
                classFilter = { true },
                methodFilter = isGetter("disableVideoMerchAutoPlay"),
            ) { it.returnEarly(on) }
            if (count == 0) count = forceSerializedGetter("disableVideoMerchAutoPlay", on)
            if (count == 0) throw PatchException("disableVideoMerchAutoPlay getter not found")
        }

        // isAutoPlayEnabled() == false means "do not auto-advance episodes".
        // On newer builds this getter is serialized under the key "autoPlayOn".
        if (disableNextEpisode == true) {
            val off = "const/4 v0, 0x0\nreturn v0"
            var count = forEachMatchingMethod(
                classFilter = { true },
                methodFilter = isGetter("isAutoPlayEnabled"),
            ) { it.returnEarly(off) }
            if (count == 0) count = forceSerializedGetter("autoPlayOn", off)
            if (count == 0) throw PatchException("isAutoPlayEnabled getter not found")
        }
    }
}
