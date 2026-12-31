package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// "Group notifications by conversation": Zalo's notification builder (myu, a NotificationCompat.Builder
// copy) sets the group key to the channel id, so every chat shares one group and Android bundles them under
// one "Zalo" summary. The builder's prepare method (myu.k0, called first by myu.d) puts the type and sub type
// extras, resolves the channel id and calls the group-key setter (myu.Y, which writes the key only when
// expanded notifications are on). Right after that call we replace the key with a per-conversation one.
// Every reference is resolved at execute time from strings and from the setter's own body.

private const val GROUP_STRING = "Ljava/lang/String;"

private object GroupKeyBuilderFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = emptyList(),
    filters = listOf(
        string("EXTRA_KEY_TYPE"),
        string("EXTRA_KEY_SUB_TYPE"),
        string("legacy_id_unavailable"),
        string("delivery_channel_unavailable"),
    ),
)

// pzu.f(int id, Notification, myu): every app notification is posted through it, with NotificationManagerCompat
// .notify(id, notification) (e7i.d) at one or two sites. A summary is posted right after each.
private object GroupPostFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "Landroid/app/Notification;", "L"),
    filters = listOf(
        string("notify_skipped"),
        string("uid_changed"),
        string("com.zing.zalo.intent.action.DELETE_NOTIFICATION"),
        string("com.zing.zalo.intent.action.OPEN_NOTIFICATION"),
        string("EXTRA_DATA_WRAP_NOTIFICATION_AUTO_CANCEL"),
    ),
)

// pzu.a(int id): Zalo's cancel by id (NotificationManagerCompat.cancel, then its quota bookkeeping).
private object GroupCancelFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I"),
    filters = listOf(string("Cancel notification by app: %s")),
)

private val Instruction.groupFieldRef get() = (this as? ReferenceInstruction)?.reference as? FieldReference
private val Instruction.groupMethodRef get() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun FieldReference.smali() = "$definingClass->$name:$type"

/** The String instance field read by the first iget-object after the const-string [value] (the extra's value). */
private fun List<Instruction>.fieldPutAs(value: String): FieldReference {
    val constIndex = indexOfFirst {
        it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as? StringReference)?.string == value
    }
    check(constIndex >= 0) { "Group notifications: no const-string $value" }
    val get = getOrNull(constIndex + 1)
    check(get != null && get.opcode == Opcode.IGET_OBJECT) { "Group notifications: $value is not followed by iget-object" }
    return get.groupFieldRef!!.also { check(it.type == GROUP_STRING) { "Group notifications: $value field is ${it.type}" } }
}

@Suppress("unused")
val groupNotificationsByConversationPatch = patch(
    name = "Group notifications by conversation",
    description = "Shows every chat as its own notification instead of one shared \"Zalo\" bundle. Can be switched off in Nezumi Settings.",
    default = true,
) {
    category("Notifications")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.GROUP_NOTIFICATIONS_BY_CONVERSATION)

        check(GroupKeyBuilderFingerprint.matchAll(1..1).size == 1)
        val build: MutableMethod = GroupKeyBuilderFingerprint.method
        val instructions = build.implementation!!.instructions.toList()

        // myu.type / myu.subType: the fields put as EXTRA_KEY_TYPE / EXTRA_KEY_SUB_TYPE.
        val typeField = instructions.fieldPutAs("EXTRA_KEY_TYPE")
        val subTypeField = instructions.fieldPutAs("EXTRA_KEY_SUB_TYPE")
        check(typeField.definingClass == build.definingClass && subTypeField.definingClass == build.definingClass)
        check(typeField != subTypeField)

        // The group-key setter call: first (String)V call on this class after the channel id fallback.
        val channelIndex = instructions.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                ((it as ReferenceInstruction).reference as? StringReference)?.string == "delivery_channel_unavailable"
        }
        val setterCallIndex = (channelIndex + 1 until instructions.size).first { index ->
            val call = instructions[index]
            call.opcode == Opcode.INVOKE_VIRTUAL && call.groupMethodRef.let {
                it != null && it.definingClass == build.definingClass && it.returnType == "V" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf(GROUP_STRING)
            }
        }
        check(instructions.count { it.opcode == Opcode.INVOKE_VIRTUAL && it.groupMethodRef == instructions[setterCallIndex].groupMethodRef } == 1) {
            "Group notifications: the group-key setter is called more than once in the builder"
        }
        val setterRef = instructions[setterCallIndex].groupMethodRef!!
        val thisRegister = (instructions[setterCallIndex] as FiveRegisterInstruction).registerC

        // The setter writes the group key to the NotificationCompat.Builder field: its only iput-object.
        val setter = mutableClassDefBy(setterRef.definingClass).methods.single {
            it.name == setterRef.name && it.parameterTypes.map { type -> type.toString() } == listOf(GROUP_STRING)
        }
        val puts = setter.implementation!!.instructions.filter { it.opcode == Opcode.IPUT_OBJECT }
        check(puts.size == 1) { "Group notifications: setter has ${puts.size} iput-object" }
        val groupField = puts.single().groupFieldRef!!
        check(groupField.type == GROUP_STRING && groupField.definingClass != build.definingClass) {
            "Group notifications: unexpected group field ${groupField.smali()}"
        }

        // Two scratch registers: dead right after the setter call (both are overwritten before any read).
        val insertAt = setterCallIndex + 1
        val scratch = (0 until 16).filter { it != thisRegister && build.registerDeadAt(insertAt, setOf(it)) == null }
        check(scratch.size >= 2) { "Group notifications: no two dead registers after the group-key setter" }
        val (a, b) = scratch
        build.addInstructionsWithLabels(insertAt, """
            iget-object v$a, v$thisRegister, ${groupField.smali()}
            if-eqz v$a, :nezumi_group_skip
            iget-object v$a, v$thisRegister, ${typeField.smali()}
            iget-object v$b, v$thisRegister, ${subTypeField.smali()}
            invoke-static {v$a, v$b}, $GROUP_NOTIFICATIONS->groupKey(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$a
            if-eqz v$a, :nezumi_group_skip
            iput-object v$a, v$thisRegister, ${groupField.smali()}
        """.trimIndent(), ExternalLabel("nezumi_group_skip", instructions[insertAt]))

        // Per-conversation summary after every notify(int, Notification) of the poster. Android 16+ puts
        // notifications without a summary of their own into one system "Aggregate" group.
        check(GroupPostFingerprint.matchAll(1..1).size == 1)
        val post = GroupPostFingerprint.method
        val notifyCalls = post.implementation!!.instructions.toList().withIndex().filter { (_, call) ->
            call.opcode == Opcode.INVOKE_VIRTUAL && call.groupMethodRef.let {
                it != null && it.returnType == "V" && it.definingClass != post.definingClass &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("I", "Landroid/app/Notification;")
            }
        }
        check(notifyCalls.isNotEmpty() && notifyCalls.map { it.value.groupMethodRef }.distinct().size == 1) {
            "Group notifications: expected the notify(int, Notification) call, found ${notifyCalls.size}"
        }
        // Bottom-up so earlier indexes stay valid. The notification is the call's third register (after this, id).
        notifyCalls.asReversed().forEach { (index, call) ->
            val notification = (call as FiveRegisterInstruction).registerE
            post.addInstruction(index + 1,
                "invoke-static {v$notification}, $GROUP_NOTIFICATIONS->postSummary(Landroid/app/Notification;)V")
        }

        // Drop a summary whose last child Zalo just cancelled.
        check(GroupCancelFingerprint.matchAll(1..1).size == 1)
        val cancel = GroupCancelFingerprint.method
        cancel.implementation!!.instructions.toList().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .asReversed().forEach { (index, _) ->
                cancel.addInstruction(index, "invoke-static {}, $GROUP_NOTIFICATIONS->sweep()V")
            }

        registerHooks(PatchId.GROUP_NOTIFICATIONS_BY_CONVERSATION, build, post, cancel)
        attachNezumiSettings("attachGroupNotificationsByConversation")
    }
}
