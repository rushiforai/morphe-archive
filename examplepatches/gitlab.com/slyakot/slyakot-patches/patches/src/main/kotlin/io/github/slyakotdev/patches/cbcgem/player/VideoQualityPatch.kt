package io.github.slyakotdev.patches.cbcgem.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.EXTENSION
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.calls
import io.github.slyakotdev.patches.cbcgem.shared.classFrom
import io.github.slyakotdev.patches.cbcgem.shared.fieldUses
import io.github.slyakotdev.patches.cbcgem.shared.hasLiteral
import io.github.slyakotdev.patches.cbcgem.shared.indexOf
import io.github.slyakotdev.patches.cbcgem.shared.indexOfCall
import io.github.slyakotdev.patches.cbcgem.shared.instructionList
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.registerAt
import io.github.slyakotdev.patches.cbcgem.shared.strings
import io.github.slyakotdev.patches.cbcgem.shared.takes

private const val INTEGER = "Ljava/lang/Integer;"
private const val QUALITY_MANAGER = "VideoPlayerTrackManagerImpl.kt"
private const val VIDEO_QUALITY = "${EXTENSION}VideoQuality;"

@Suppress("unused")
val videoQualityPatch = patch(
    name = "Remember video quality",
    description = "Remembers the quality chosen in CBC Gem's player settings separately for Wi-Fi and " +
        "mobile data. On Wi-Fi a chosen quality is used from the first second instead of starting blurry " +
        "and ramping up; pick Automatic if your connection cannot keep up. The 1080p (High) quality " +
        "appears in the list only with the separate Unlock 1080p and CBC News Network patch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM)
    dependsOn(appCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Applies the saved quality when an item's tracks are known.
        methodFrom(QUALITY_MANAGER, "the saved video quality") {
            returnType == "V" && args.isEmpty() && calls.any { it.name == "intValue" }
        }.apply {
            val cast = indexOf("the saved quality") {
                opcode == Opcode.CHECK_CAST && (this as ReferenceInstruction).reference.toString() == INTEGER
            }
            val saved = registerAt(cast)
            addInstructions(
                cast + 1,
                """
                    invoke-static {v$saved}, $VIDEO_QUALITY->load($INTEGER)$INTEGER
                    move-result-object v$saved
                """,
            )
        }

        // Saves and applies a quality: `getId()` then `move-result`.
        methodFrom(QUALITY_MANAGER, "the video quality setting") { "maxQuality" in strings }.apply {
            val id = indexOfCall("the quality id") { name == "getId" } + 1
            addInstructions(id + 1, "invoke-static {v${registerAt(id)}}, $VIDEO_QUALITY->save(I)V")
        }

        // TrackSelectionParameters.Builder.forceHighestSupportedBitrate has no setter left in the
        // app. It picks the best stream within the limits already set. It is the last switch that
        // the parameters' hashCode() counts; the builder's copy is found through the constructor.
        val trackParameters = classFrom("TrackSelectionParameters.java") {
            methods.any { it.name == "hashCode" } && methods.any { it.name == "<init>" && it.args.size == 1 }
                && instanceFields.count() > 20
        }
        val switch = trackParameters.methods.single { it.name == "hashCode" }.fieldUses.last { it.type == "Z" }
        val copy = trackParameters.methods.single { it.name == "<init>" && it.args.size == 1 }
        val builder = copy.args.single()
        val getter = copy.instructionList.mapNotNull { (it as? ReferenceInstruction)?.reference }.let { references ->
            references[references.indexOfFirst { it is FieldReference && it.name == switch.name && it.type == "Z" } - 1]
        }
        check(getter is MethodReference && getter.definingClass == builder && getter.takes(builder)) {
            "Could not locate the bitrate switch"
        }
        val forceHighest = classDefBy(builder).methods.single { it.name == getter.name && it.args == listOf(builder) }
            .fieldUses.single { it.type == "Z" }
        mutableClassDefBy(builder).fields.single { it.name == forceHighest.name && it.type == "Z" }
            .setAccessFlags(AccessFlags.PUBLIC.value)

        // TrackManager caps the video bitrate at a chosen quality, or removes the cap for Automatic.
        fun MutableMethod.setForceHighest(value: String) {
            val cap = indexOfCall("the bitrate cap") { takes("I") }
            val parameters = getInstruction<FiveRegisterInstruction>(cap).registerC
            addInstructions(cap + 1, "$value\niput-boolean t0, v$parameters, $builder->${forceHighest.name}:Z")
        }
        methodFrom("TrackManager.kt", "the video bitrate cap") {
            returnType == "V" && args == listOf("I") && "buildUponParameters(...)" in strings
        }.setForceHighest("invoke-static {}, $VIDEO_QUALITY->holdChosenQuality()Z\nmove-result t0")
        methodFrom("TrackManager.kt", "the video bitrate cap removal") {
            returnType == "V" && args.isEmpty() && hasLiteral(Int.MAX_VALUE.toLong())
        }.setForceHighest("const/4 t0, 0x0")
    }
}
