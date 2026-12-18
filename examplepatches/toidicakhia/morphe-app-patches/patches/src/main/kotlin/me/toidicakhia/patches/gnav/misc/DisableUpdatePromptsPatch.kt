package me.toidicakhia.patches.gnav.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

private const val MAIN_ACTIVITY_TYPE = "Lcom/gnavigation/mobile/MainActivity;"
private const val SNOOZE_DURATION_MILLIS = 259200000L

internal object AppUpdateSnoozeFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("snoozed_version_code", "snooze_until"),
    custom = { method, _ ->
        val params = method.parameterTypes
        params.size == 2 &&
            params[0].toString() == MAIN_ACTIVITY_TYPE &&
            (method.implementation?.instructions ?: emptyList()).any {
                (it as? WideLiteralInstruction)?.wideLiteral == SNOOZE_DURATION_MILLIS
            }
    },
)

internal object OutdatedWatchPromptMuteFingerprint : Fingerprint(
    parameters = emptyList(),
    strings = listOf(
        "huawei_watch_app_v1",
        "outdated_version",
        "update_prompt_muted_version",
    ),
)

internal object AutoWatchUpdateCheckFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(MAIN_ACTIVITY_TYPE, "Z", "Z"),
    strings = listOf(
        "https://api.gnavigation.men",
        "next_check_at",
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

@Suppress("unused")
val gnavDisableUpdatePromptsPatch = bytecodePatch(
    name = "Disable app & watch update prompts",
    description = "Suppresses in-app update dialogs, outdated watch update popups, and automatic background watch update checks while keeping manual watch update checks working.",
    default = false,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    execute {
        val mainActivityClass = mutableClassDefBy(MAIN_ACTIVITY_TYPE)

        // 1. Suppress the app update dialog StateFlow setter resolved from the update-snooze helper.
        val snoozeMethod = AppUpdateSnoozeFingerprint.method
        val updateInfoType = snoozeMethod.parameterTypes[1].toString()
        val setAppUpdateDialogRef = (snoozeMethod.implementation?.instructions ?: emptyList())
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull { mr ->
                mr.definingClass == MAIN_ACTIVITY_TYPE &&
                    mr.returnType == "V" &&
                    mr.parameterTypes.size == 1 &&
                    mr.parameterTypes[0].toString() == updateInfoType
            } ?: throw PatchException(
            "Failed to resolve app update dialog setter on $MAIN_ACTIVITY_TYPE from ${snoozeMethod.definingClass}->${snoozeMethod.name}",
        )
        val setAppUpdateDialogMethod = mainActivityClass.methods.singleOrNull { m ->
            m.name == setAppUpdateDialogRef.name &&
                m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == updateInfoType
        } ?: throw PatchException(
            "Missing app update dialog setter ${setAppUpdateDialogRef.name}($updateInfoType)V on $MAIN_ACTIVITY_TYPE",
        )
        setAppUpdateDialogMethod.addInstruction(0, "const/4 p1, 0x0")

        // 2. Suppress the outdated watch prompt StateFlow setter resolved right after "update_prompt_muted_version".
        val watchMuteMethod = OutdatedWatchPromptMuteFingerprint.method
        val watchMuteInsns = watchMuteMethod.implementation?.instructions
            ?: throw PatchException("Missing implementation in ${watchMuteMethod.definingClass}->${watchMuteMethod.name}")
        val mutedKeyIdx = watchMuteInsns.indexOfFirst { insn ->
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "update_prompt_muted_version"
        }
        if (mutedKeyIdx < 0) {
            throw PatchException(
                "Missing 'update_prompt_muted_version' string in ${watchMuteMethod.definingClass}->${watchMuteMethod.name}",
            )
        }
        val setWatchPromptRef = watchMuteInsns.drop(mutedKeyIdx + 1)
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull { mr ->
                mr.definingClass == MAIN_ACTIVITY_TYPE &&
                    mr.returnType == "V" &&
                    mr.parameterTypes.size == 1 &&
                    mr.parameterTypes[0].toString() == "Z"
            } ?: throw PatchException(
            "Failed to resolve outdated watch prompt setter on $MAIN_ACTIVITY_TYPE after 'update_prompt_muted_version'",
        )
        val setWatchPromptMethod = mainActivityClass.methods.singleOrNull { m ->
            m.name == setWatchPromptRef.name &&
                m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Z"
        } ?: throw PatchException(
            "Missing outdated watch prompt setter ${setWatchPromptRef.name}(Z)V on $MAIN_ACTIVITY_TYPE",
        )
        setWatchPromptMethod.addInstruction(0, "const/4 p1, 0x0")

        // 3. Skip silent automatic watch update checks (p1 == false) while preserving manual checks (p1 == true).
        AutoWatchUpdateCheckFingerprint.method.addInstructions(
            0,
            """
                if-nez p1, :allow_manual
                return-void
                :allow_manual
            """,
        )
    }
}
