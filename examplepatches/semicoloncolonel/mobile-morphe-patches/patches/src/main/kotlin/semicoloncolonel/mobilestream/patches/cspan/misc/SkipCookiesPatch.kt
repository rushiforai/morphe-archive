package semicoloncolonel.mobilestream.patches.cspan.misc

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.cspan.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod

// C-SPAN Now 1.25.0 asks about cookies on the first launch, and again after its
// data is cleared, through OneTrust's headless SDK. The app asks the SDK
// shouldShowBanner() and, when the banner is due, shows OneTrust's banner with
// setupUI/showBannerUI. This patch answers the banner with "Reject all" the
// moment the app would show it, so analytics stay off and the screen never
// appears. The in-app privacy controls, which use a different OneTrust call,
// still work.

private const val SDK = "Lcom/onetrust/otpublishers/headless/Public/OTPublishersHeadlessSDK;"
private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/cspan/CookieConsent;"
private const val ONETRUST_PACKAGE = "Lcom/onetrust/"
private const val EXTENSION_PACKAGE = "Lsemicoloncolonel/mobilestream/extension/"

// The SDK methods the app uses to show the banner, and the check that gates it.
private val SHOW_METHODS = setOf("setupUI", "showBannerUI")
private const val GATE_METHOD = "shouldShowBanner"

@Suppress("unused")
val skipCookiesPatch = bytecodePatch(
    name = "Skip cookies",
    description = "Rejects the optional cookies without showing the cookie screen on the first launch.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        // Only the app's own call sites, never OneTrust's internals: the
        // extension itself calls shouldShowBanner on the SDK by reflection.
        var shows = 0
        var gates = 0
        forEachMatchingMethod(
            { !it.type.startsWith(ONETRUST_PACKAGE) && !it.type.startsWith(EXTENSION_PACKAGE) },
            { method ->
                method.implementation?.instructions?.any {
                    val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.definingClass == SDK &&
                        (reference.name in SHOW_METHODS || reference.name == GATE_METHOD)
                } == true
            },
        ) { method ->
            // Snapshot: replaceInstruction mutates the live list, and each
            // replacement is one instruction for one, so indices stay valid.
            method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.INVOKE_VIRTUAL && instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                    return@forEachIndexed
                }
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@forEachIndexed
                if (reference.definingClass != SDK) return@forEachIndexed

                // The SDK instance is the call's first register.
                val register = when (instruction) {
                    is FiveRegisterInstruction -> instruction.registerC
                    is RegisterRangeInstruction -> instruction.startRegister
                    else -> return@forEachIndexed
                }

                when (reference.name) {
                    in SHOW_METHODS -> {
                        method.replaceInstruction(
                            index,
                            "invoke-static { v$register }, $EXTENSION->rejectAll(Ljava/lang/Object;)V",
                        )
                        shows++
                    }
                    // shouldShowBanner returns Z; the following move-result keeps it.
                    GATE_METHOD -> {
                        method.replaceInstruction(
                            index,
                            "invoke-static { v$register }, $EXTENSION->rejectAndSuppress(Ljava/lang/Object;)Z",
                        )
                        gates++
                    }
                }
            }
        }
        if (shows == 0) throw PatchException("OneTrust banner show calls (setupUI, showBannerUI) not found")
    }
}
