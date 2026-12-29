package community.prism.vaporgram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction

internal object InterstitialRequest : Fingerprint(
    isStatic = false,
    parameters = listOf("L"),
    returnType = "V",
    filters = listOf(
        methodCall(smali = "Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z"),
        literal(0x7f100002), // ADMOB_INTERSTITIAL on version code 200.
        methodCall(smali = "${ADS}interstitial/InterstitialAd;->load(" +
            "Landroid/content/Context;Ljava/lang/String;${ADS}AdRequest;" +
            "${ADS}interstitial/InterstitialAdLoadCallback;)V")
    )
)

@Suppress("unused")
val skipInterstitial = patch(
    name = "Skip photo and video export interstitials",
    description = "Use the built-in no-ad continuation after saving photos and videos.",
    default = true
) {
    compatibleWith(vaporgram)
    execute {
        requireSupportedVersion()
        skipExports("PhotoEditorActivity", "VideoEditorActivity")
    }
}

@Suppress("unused")
val skipCreativeExports = patch(
    name = "Skip GIF and artwork export interstitials",
    description = "Continue directly after saving GIFs and artwork.",
    default = false
) {
    compatibleWith(vaporgram)
    execute {
        requireSupportedVersion()
        skipExports("ArtworkActivity", "GIFEditorActivity")
    }
}

private fun skipExports(imageEditor: String, animationEditor: String) {
    val loader = InterstitialRequest.matchAll(1..1).single().method
    val uri = "Landroid/net/Uri;"
    val exports = mapOf(imageEditor to listOf(uri, "Z"), animationEditor to listOf(uri))
    for ((activity, args) in exports) {
        val owner = "L${PACKAGE.replace('.', '/')}/ui/activities/editors/$activity;"
        val export = object : Fingerprint(
            isStatic = false,
            parameters = args,
            returnType = "V",
            filters = listOf(
                methodCall(definingClass = loader.definingClass, name = loader.name,
                    parameters = loader.parameterTypes.map { it.toString() }, returnType = "V"),
                methodCall(definingClass = owner, parameters = args, returnType = "V")
            )
        ) {}
        val method = export.matchAll(1..1).single().method
        val code = checkNotNull(method.implementation).instructions
        // The activity is already loaded at the null check. Reuse its exact branch target.
        check(code.size == 10 && code[0].opcode == Opcode.IGET_OBJECT &&
            code[1].opcode == Opcode.IGET_OBJECT && code[2].opcode == Opcode.IF_EQZ &&
            code[6].opcode == Opcode.INVOKE_VIRTUAL && code[7].opcode == Opcode.RETURN_VOID &&
            code[8].opcode == Opcode.INVOKE_VIRTUAL && code[9].opcode == Opcode.RETURN_VOID)
        check((code[2] as OffsetInstruction).codeOffset == code.subList(2, 8).sumOf { it.codeUnits })
        check((code[6] as Instruction35c).reference == loader)
        method.addInstructions(2, "goto/16 :afterSave", ExternalLabel("afterSave", code[8]))
    }
}
