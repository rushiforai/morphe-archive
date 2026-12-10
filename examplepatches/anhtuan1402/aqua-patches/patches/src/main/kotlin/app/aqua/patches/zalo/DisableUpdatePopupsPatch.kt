package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val ZALO_LAUNCHER_ACTIVITY = "Lcom/zing/zalo/ui/ZaloLauncherActivity;"

private object LauncherOnStartFingerprint : Fingerprint(
    definingClass = ZALO_LAUNCHER_ACTIVITY,
    name = "onStart",
    returnType = "V",
    parameters = emptyList(),
)

private object RemoteUpdateConfigFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lorg/json/JSONObject;"),
    filters = listOf(
        string("version_code"),
        string("version_name"),
        string("use_inapp_update"),
        string("whatnews"),
    ),
)

private object UpdateNotifyTriggerFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("yyyy/MM/dd"),
        string("GMT+7:00"),
        string("TIMESTAMP_PUSH_NOTI_UPDATE_VERSION"),
    ),
)

@Suppress("unused")
val disableUpdatePopupsPatch = patch(
    name = "Disable update popups",
    description = "Block Zalo's Google Play in-app update prompts, remote update nags, and new-version " +
        "notifications so patched installs are not nagged to overwrite themselves.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Suppress Google Play In-App Update check in ZaloLauncherActivity.onStart().
        check(LauncherOnStartFingerprint.matchAll(1..1).size == 1)
        val onStart = LauncherOnStartFingerprint.method
        val onStartInsns = onStart.implementation!!.instructions.toList()
        val updateMgrReadIdx = onStartInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.SGET_OBJECT &&
                ((insn as ReferenceInstruction).reference as? FieldReference)?.definingClass == ZALO_LAUNCHER_ACTIVITY
        }
        check(updateMgrReadIdx >= 0) { "Could not locate AppUpdateManager static read in ZaloLauncherActivity.onStart" }
        val readInsn = onStartInsns[updateMgrReadIdx]
        val managerReg = (readInsn as OneRegisterInstruction).registerA
        val managerType = ((readInsn as ReferenceInstruction).reference as FieldReference).type
        check(managerReg < 16)
        onStart.addInstructions(
            updateMgrReadIdx + 1,
            """
                invoke-static {v$managerReg}, $UPDATE_BLOCKER->filterAppUpdateManager(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$managerReg
                check-cast v$managerReg, $managerType
            """.trimIndent(),
        )

        // 2. Ignore remote app-update metadata payload when blocking update prompts.
        check(RemoteUpdateConfigFingerprint.matchAll(1..1).size == 1)
        RemoteUpdateConfigFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $UPDATE_BLOCKER->isUpdatePopupDisabled()Z
                move-result v0
                if-eqz v0, :allow_update_config
                return-void
                :allow_update_config
                nop
            """.trimIndent(),
        )

        // 3. Block Zalo's scheduled "new version available" push notification.
        check(UpdateNotifyTriggerFingerprint.matchAll(1..1).size == 1)
        UpdateNotifyTriggerFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $UPDATE_BLOCKER->isUpdatePopupDisabled()Z
                move-result v0
                if-eqz v0, :allow_update_notify
                return-void
                :allow_update_notify
                nop
            """.trimIndent(),
        )

        attachAquaSettings("attachDisableUpdatePopups")
    }
}
