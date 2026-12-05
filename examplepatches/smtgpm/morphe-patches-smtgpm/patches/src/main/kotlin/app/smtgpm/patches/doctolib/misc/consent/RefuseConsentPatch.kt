/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.doctolib.misc.consent

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.doctolib.shared.Constants.COMPATIBILITY_DOCTOLIB
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DIDOMI = "Lio/didomi/sdk/Didomi;"

/**
 * The cookie and consent notice is Didomi's native notice, started by the JavaScript code through
 * the `DidomiModule` React Native module: `initialize`, then `setupUI`, which shows the notice
 * once the SDK is ready if consent still has to be collected.
 *
 * Right after `Didomi.initialize`, the patch registers a ready callback (before the notice's own)
 * that refuses all purposes and vendors when consent has to be collected, as the "Reject" button
 * does. The notice then has nothing to ask, the JavaScript code receives the refusal through
 * Didomi's events, and the web pages opened by the app get it with Didomi's WebView consent.
 * The choice can still be changed in the app's privacy settings; it is refused again only when
 * Didomi asks for consent anew (new vendors, expiry).
 */
@Suppress("unused")
val refuseConsentPatch = bytecodePatch(
    name = "Refuse cookies and consent",
    description = "Refuses all cookies and data sharing purposes automatically, " +
        "without showing the consent notice.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DOCTOLIB)

    extendWith("extensions/extension.mpe")

    execute {
        val initialize = mutableClassDefBy("Lcom/reactnativedidomi/DidomiModule;").methods
            .firstOrNull { it.name == "initialize" && it.parameterTypes.lastOrNull()?.toString() == "Lcom/facebook/react/bridge/Promise;" }
            ?: throw PatchException("DidomiModule.initialize not found")

        val index = initialize.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == DIDOMI && ref.name == "initialize"
                }
        }
        if (index < 0) throw PatchException("Didomi.initialize call not found")

        initialize.addInstruction(
            index + 1,
            "invoke-static {}, Lapp/smtgpm/extension/doctolib/ConsentRefusal;->refuseWhenReady()V",
        )
    }
}
