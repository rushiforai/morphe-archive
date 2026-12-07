// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/QuicksnapViewOnceReplayPatch.kt
// Kotlin / Morphe Patcher 2.7 / Unlimited replay & anti-seen protection for Quicksnap & View Once (Classic, GraphQL, E2EE)

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.QUICKSNAP_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.QUICKSNAP_CONSUMPTION_REPO_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureEphemeralMediaActionHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectStaticGuard
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val QUICKSNAP_GUARD_METHOD = "shouldKeepQuicksnapAndViewOnce"
private const val RETURN_UNIT = "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0"
private const val MAILBOX_FEATURE_CLASS = "Lcom/facebook/msys/mca/MailboxFeature;"
private val MSYS_EPHEMERAL_PARAMS = listOf(
    "Ljava/lang/Number;",
    "Ljava/lang/Number;",
    "Ljava/lang/Number;",
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "I",
)

@Suppress("unused")
val quicksnapViewOnceReplayPatch = bytecodePatch(
    name = "Keep & replay Quicksnap & View Once",
    description = "Blocks local and server mark-seen / expiration calls for Quicksnap (consumption repo + GraphQL FBQuicksnapMarkSeenMutation) and View Once media across Classic, GraphQL, and E2EE MSYS chats so snaps can be replayed indefinitely without notifying the sender. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.QUICKSNAP_VIEWONCE_REPLAY)

        val quicksnapUnitTargets = LinkedHashSet<Pair<String, String>>()
        val quicksnapVoidTargets = LinkedHashSet<Pair<String, String>>()
        val viewOnceVoidTargets = LinkedHashSet<Pair<String, String>>()
        val viewOnceUnitTargets = LinkedHashSet<Pair<String, String>>()
        val msysEphemeralRefs = LinkedHashSet<MethodReference>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isConsumptionRepo = cls.type == QUICKSNAP_CONSUMPTION_REPO_CLASS

            for (method in cls.methods) {
                val impl = method.implementation ?: continue
                if (method.name == "<init>" || method.name == "<clinit>") continue
                if (method.localRegisterCount() < 1) continue

                val strings = method.stringConstants()

                // 1) Quicksnap local & scheduled mark-seen in MsgrQuicksnapConsumptionRepositoryImpl
                if (isConsumptionRepo) {
                    if (method.returnType == "Ljava/lang/Object;" &&
                        ("msgr_quicksnap_mark_seen_sync_per_snap_" in strings || "seen_updated_at_ms_key" in strings)
                    ) {
                        quicksnapUnitTargets.add(cls.type to method.hookId())
                    } else if (method.returnType == "V" &&
                        method.parameterTypes.size == 2 &&
                        method.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                        impl.instructions.any { it.opcode == Opcode.MONITOR_ENTER }
                    ) {
                        // Soft-seen local recorder A0a(Enum, String)V
                        quicksnapVoidTargets.add(cls.type to method.hookId())
                    }
                }

                // 2) Quicksnap GraphQL mark-seen mutation (FBQuicksnapMarkSeenMutation in X.Lk4.A00)
                if (method.returnType == "Ljava/lang/Object;" && "FBQuicksnapMarkSeenMutation" in strings) {
                    quicksnapUnitTargets.add(cls.type to method.hookId())
                }

                // 3) View Once E2EE / Modern SDK unified sender (SdkViewOnceActionSendBinder)
                if (method.returnType == "V" &&
                    ("SdkViewOnceActionSendBinder" in strings || "sendVisualMessageOpened" in strings)
                ) {
                    viewOnceVoidTargets.add(cls.type to method.hookId())
                    // Also discover direct MSYS MailboxFeature ephemeral media state writer (e.g. X.25u.A0A)
                    for (ins in impl.instructions) {
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (ref.returnType == "V" && ref.parameterTypes.map { it.toString() } == MSYS_EPHEMERAL_PARAMS) {
                            msysEphemeralRefs.add(ref)
                        }
                    }
                }

                // 4) View Once GraphQL direct mutation (UpdateEphemeralMediaStateMutation)
                if (method.returnType == "Ljava/lang/Object;" && "UpdateEphemeralMediaStateMutation" in strings) {
                    viewOnceUnitTargets.add(cls.type to method.hookId())
                }

                // 5) View Once Classic optimistic write helper (EphemeralMediaOptimisticWriteHelper)
                if (method.returnType == "V" &&
                    "updated_attachments_list" in strings &&
                    "updated_view_state" in strings
                ) {
                    viewOnceVoidTargets.add(cls.type to method.hookId())
                }
            }
        }

        // Resolve discovered MSYS MailboxFeature ephemeral state writer (blocks both E2EE & EphemeralMediaViewer paths)
        for (ref in msysEphemeralRefs) {
            val targetCls = classDefByOrNull(ref.definingClass) ?: continue
            if (targetCls.superclass != MAILBOX_FEATURE_CLASS) continue
            for (m in targetCls.methods) {
                if (m.name == ref.name &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == MSYS_EPHEMERAL_PARAMS &&
                    m.localRegisterCount() >= 1
                ) {
                    viewOnceVoidTargets.add(targetCls.type to m.hookId())
                }
            }
        }

        var quicksnapHooked = 0
        for ((clsType, methodId) in quicksnapUnitTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.injectStaticGuard(QUICKSNAP_CLASS, QUICKSNAP_GUARD_METHOD, RETURN_UNIT)
            quicksnapHooked++
        }
        for ((clsType, methodId) in quicksnapVoidTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.injectStaticGuard(QUICKSNAP_CLASS, QUICKSNAP_GUARD_METHOD, "return-void")
            quicksnapHooked++
        }

        var viewOnceHooked = 0
        for ((clsType, methodId) in viewOnceVoidTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.injectStaticGuard(QUICKSNAP_CLASS, QUICKSNAP_GUARD_METHOD, "return-void")
            viewOnceHooked++
        }
        for ((clsType, methodId) in viewOnceUnitTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.injectStaticGuard(QUICKSNAP_CLASS, QUICKSNAP_GUARD_METHOD, RETURN_UNIT)
            viewOnceHooked++
        }
        // 6) View Once GraphQL ExecuteEphemeralMediaAction (SEEN / REPLAY / SCREENSHOT across MediaViewFragment & Classic viewer)
        if (ensureEphemeralMediaActionHooked()) {
            viewOnceHooked++
        }

        if (quicksnapHooked == 0 || viewOnceHooked == 0) {
            throw PatchException(
                "Messenger quicksnapViewOnceReplay: Expected both Quicksnap ($quicksnapHooked) and View Once ($viewOnceHooked) hooks to match",
            )
        }
    }
}
