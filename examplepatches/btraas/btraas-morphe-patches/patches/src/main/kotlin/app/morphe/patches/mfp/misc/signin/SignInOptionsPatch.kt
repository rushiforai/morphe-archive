package app.morphe.patches.mfp.misc.signin

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.morphe.patches.mfp.misc.extension.sharedExtensionPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/morphe/extension/mfp/patches/SignInOptionsPatch;"
private const val NOTICE_ACTIVITY = "app.morphe.extension.mfp.signin.SignInNoticeActivity"

/** The welcome and sign-in screen's third party buttons (Google, Facebook). */
internal object ThirdPartySignInButtonsFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("ShowGoogleButton"), string("ShowFacebookButton")),
)

/** Compose's Modifier.alpha: a graphics layer with only alpha (and clip) set. */
internal object ModifierAlphaFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L", "F"),
    filters = listOf(literal(1.0f), literal(520187)),
    custom = { method, _ -> method.returnType == method.parameterTypes[0].toString() },
)

private val signInOptionsResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", NOTICE_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@style/Mfp.Theme.TranslucentOverlay")
            })
        }
    }
}

/** Always applied, through the patches that depend on it: not an option. */
val signInOptionsPatch = bytecodePatch(
    description = "Dims Facebook sign-in, which cannot work in a patched app, and Google sign-in " +
            "when GmsCore is not available. Tapping them explains how to sign in with email and password instead.",
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(sharedExtensionPatch, signInOptionsResourcePatch)

    execute {
        val alpha = ModifierAlphaFingerprint.originalMethod
        val alphaClass = alpha.definingClass.let { it.substring(1, it.length - 1).replace('/', '.') }
        mutableClassDefBy(EXTENSION_CLASS).methods.first { it.name == "alphaMethod" }.apply {
            val index = instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const-string v$register, \"$alphaClass,${alpha.name}\"")
        }

        ThirdPartySignInButtonsFingerprint.method.apply {
            // Button(icon, label resource, flags, composer, modifier, label, onClick), called for
            // Google and then Facebook, after the "ShowGoogleButton" and "ShowFacebookButton" tags.
            fun tagIndex(tag: String) = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING && (it as ReferenceInstruction).reference.toString() == tag
            }
            fun buttonCallAfter(start: Int) = (start until instructions.size).first { index ->
                val instruction = getInstruction(index)
                instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == definingClass && ref.returnType == "V" && ref.parameterTypes.size == 7 &&
                            ref.parameterTypes[6].toString() == "Lkotlin/jvm/functions/Function0;"
                    }
            }

            val buttons = listOf(
                "Facebook" to buttonCallAfter(tagIndex("ShowFacebookButton")),
                "Google" to buttonCallAfter(tagIndex("ShowGoogleButton")),
            ).sortedByDescending { it.second }

            buttons.forEach { (name, index) ->
                val call = getInstruction<RegisterRangeInstruction>(index)
                val types = ((call as ReferenceInstruction).reference as MethodReference).parameterTypes
                val modifier = call.startRegister + 4
                val label = call.startRegister + 5
                val click = call.startRegister + 6
                val code = buildString {
                    appendLine("invoke-static/range { v$modifier .. v$modifier }, $EXTENSION_CLASS->${name.lowercase()}Modifier(Ljava/lang/Object;)Ljava/lang/Object;")
                    appendLine("move-result-object v$modifier")
                    appendLine("check-cast v$modifier, ${types[4]}")
                    if (name == "Google") {
                        appendLine("invoke-static/range { v$label .. v$label }, $EXTENSION_CLASS->googleLabel(Ljava/lang/String;)Ljava/lang/String;")
                        appendLine("move-result-object v$label")
                    }
                    appendLine("invoke-static/range { v$click .. v$click }, $EXTENSION_CLASS->${name.lowercase()}Click(Ljava/lang/Object;)Ljava/lang/Object;")
                    appendLine("move-result-object v$click")
                    appendLine("check-cast v$click, Lkotlin/jvm/functions/Function0;")
                }
                addInstructions(index, code)
            }
        }
    }
}
