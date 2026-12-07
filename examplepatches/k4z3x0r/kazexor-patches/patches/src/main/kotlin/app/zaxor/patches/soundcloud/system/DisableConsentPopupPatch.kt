// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/DisableConsentPopupPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Skip OneTrust consent popup via SoundCloud's NoopPrivacyConsentController
// Portions derived from V4n1X/morphe-patches & 2kshoka/morphe-patches (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableConsentPopupPatch = patch(
    name = "Disable OneTrust consent popup",
    description = "Routes SoundCloud to its built-in NoopPrivacyConsentController when enabled and collapses the OneTrust consent banner layout.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DISABLE_CONSENT_POPUP)

        val legislationOps = "${SC_ROOT}privacy/legislation/LegislationOperations;"
        exactMethodOrNull(
            "${SC_ROOT}privacy/consent/main/PrivacyConsentControllerModule\$Companion;",
            name = "a",
            returnType = "${SC_ROOT}privacy/consent/base/PrivacyConsentController;",
            parameters = listOf(legislationOps, "Ldagger/Lazy;"),
        )?.let { method ->
            // Hook right after `LegislationOperations.d()Z` + `move-result vX` so 0 extra local registers are needed
            // and Lazy.get() (OneTrust init) is skipped cleanly when disable_consent_popup is active.
            val checkIdx = method.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_INTERFACE &&
                    insn.methodRefOrNull()?.let { ref ->
                        ref.definingClass == legislationOps && ref.returnType == "Z"
                    } == true
            }
            if (checkIdx >= 0 && checkIdx + 1 < method.instructions.count()) {
                val moveInsn = method.getInstruction(checkIdx + 1)
                if (moveInsn.opcode == Opcode.MOVE_RESULT && moveInsn is OneRegisterInstruction) {
                    val reg = moveInsn.registerA
                    method.addInstructions(
                        checkIdx + 2,
                        """
                            invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->shouldUseRealConsent(Z)Z
                            move-result v$reg
                        """.trimIndent(),
                    )
                }
            }
        }

        runCatching {
            document("res/layout/fragment_ot_banner.xml").use { doc ->
                val root = doc.documentElement
                root.setAttribute("android:layout_width", "0dp")
                root.setAttribute("android:layout_height", "0dp")
                root.setAttribute("android:visibility", "gone")
            }
        }
    }
}
