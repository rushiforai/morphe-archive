package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

private const val MAIN_ACTIVITY_CLASS = "Lcom/lantern/launcher/ui/MainActivityICS;"
private const val REMOVE_SYNC_HELPER_NAME = "akiraRemoveLegacySync"
private const val ACCOUNT_TYPE = "Landroid/accounts/Account;"
private const val STRING_TYPE = "Ljava/lang/String;"

internal val CANCEL_ALL_JOBS_SMALI =
    """
    const-string v0, "jobscheduler"
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/app/job/JobScheduler;
    invoke-virtual {v0}, Landroid/app/job/JobScheduler;->cancelAll()V
    """.trimIndent()

internal val REMOVE_SYNC_SMALI =
    """
    sget-object v0, Landroid/os/Bundle;->EMPTY:Landroid/os/Bundle;
    invoke-static {p0, p1, v0}, Landroid/content/ContentResolver;->removePeriodicSync(Landroid/accounts/Account;Ljava/lang/String;Landroid/os/Bundle;)V
    const/4 v0, 0x0
    invoke-static {p0, p1, v0}, Landroid/content/ContentResolver;->setSyncAutomatically(Landroid/accounts/Account;Ljava/lang/String;Z)V
    return-void
    """.trimIndent()

private fun MutableClass.injectRemoveSyncHelperIfAbsent() {
    val exists = methods.any { method ->
        method.name == REMOVE_SYNC_HELPER_NAME &&
            method.parameterTypes.size == 2 &&
            method.returnType == "V"
    }
    if (exists) return
    val helper = ImmutableMethod(
        type,
        REMOVE_SYNC_HELPER_NAME,
        listOf(
            ImmutableMethodParameter(ACCOUNT_TYPE, null, null),
            ImmutableMethodParameter(STRING_TYPE, null, null),
        ),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(4),
    ).toMutable()
    helper.addInstructions(0, REMOVE_SYNC_SMALI)
    methods.add(helper)
}

@Suppress("unused")
val wifiKeyDisableDaemonPatch = patch(
    name = "Disable background daemon",
    description = "Stops the native keep-alive daemon, the persistent foreground service process, JobScheduler content jobs, Firebase job registration and the background account sync that keep the app process alive, and cancels any of those jobs left behind by an earlier installation.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    execute {
        WiFiKeyDaemonConfEnableFingerprint.matchSingle().method.returnEarly(false)
        WiFiKeyDaemonStartFingerprint.matchSingle().method.returnEarly()
        WiFiKeyDaemonJobsFingerprint.matchSingle().method.returnEarly()

        // MsgService.onCreate starts PERSISTENT_SERVICE (and so the separate
        // :persistent process hosting PersistentService) when DaemonPConf
        // reports persistent=true source config.
        WiFiKeyDaemonPersistentConfFingerprint.matchSingle().method.returnEarly(false)

        // Content-observer jobs (media/contacts/blocked-number) scheduled from
        // WifiApp init and the service entry point. The scheduling methods are
        // stubbed and every process start cancels persisted jobs left behind
        // by a previous install of the app.
        WiFiKeyContentJobSchedulerFingerprint.matchSingle().method.returnEarly()
        WiFiKeyContentJobScheduleFingerprint.matchSingle().method.returnEarly()
        WiFiKeyAppOnCreateFingerprint.matchSingle().method.addInstructions(0, CANCEL_ALL_JOBS_SMALI)

        // MainActivityICS.onCreate adds a sync account and registers a 6-hour
        // periodic SyncManager job. Replace the registration with cleanup so
        // periodic sync configured by an earlier installation is removed too.
        val onCreate = WiFiKeyMainActivityOnCreateFingerprint.matchSingle().method
        val instructions = onCreate.implementation?.instructions?.toList()
            ?: throw PatchException("MainActivityICS.onCreate has no implementation")
        var setSyncIndex = -1
        var addPeriodicIndex = -1
        for (index in instructions.indices) {
            val method = ((instructions[index] as? ReferenceInstruction)?.reference as? MethodReference)
            if (method?.definingClass != "Landroid/content/ContentResolver;") continue
            when (method.name) {
                "setSyncAutomatically" -> setSyncIndex = index
                "addPeriodicSync" -> addPeriodicIndex = index
            }
        }
        if (setSyncIndex == -1 || addPeriodicIndex == -1) {
            throw PatchException("Could not find both ContentResolver sync calls in MainActivityICS.onCreate")
        }
        // Work from the later index first so the earlier index stays valid.
        onCreate.replaceInstruction(addPeriodicIndex, BuilderInstruction10x(Opcode.NOP))
        /* The helper takes the same Account/authority registers the stock call
           already loads, and also calls setSyncAutomatically(false). */
        onCreate.addInstructions(
            setSyncIndex,
            "invoke-static {v13, v0}, $MAIN_ACTIVITY_CLASS->$REMOVE_SYNC_HELPER_NAME($ACCOUNT_TYPE$STRING_TYPE)V",
        )
        onCreate.replaceInstruction(setSyncIndex + 1, BuilderInstruction10x(Opcode.NOP))
        mutableClassDefBy(MAIN_ACTIVITY_CLASS).injectRemoveSyncHelperIfAbsent()
    }
}
