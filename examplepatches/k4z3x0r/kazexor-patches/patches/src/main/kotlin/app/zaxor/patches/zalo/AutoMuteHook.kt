/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MUTE_ITEM = "Lcom/zing/zalo/comm/mutechatsetting/data/model/MuteSettingItem;"

// kpd.h(MuteSettingItem): the notification "mute" action's ViewModel call, which sends and stores the mute.
private object StockMuteSenderFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(MUTE_ITEM),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            call?.name == "<init>" && call.parameterTypes.size == 3 &&
                call.parameterTypes[0].toString() == MUTE_ITEM
        } == true
    },
)

private object FriendManagerFingerprint : Fingerprint(
    filters = listOf(string("ZaloFriendManager-handler")),
)

// Writes a group row; the value put under "tsJoinGroup" names the join-time getter.
private object GroupRowFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("tsJoinGroup")),
    custom = { method, _ ->
        val strings = method.implementation?.instructions?.mapNotNull {
            ((it as? ReferenceInstruction)?.reference)?.toString()
        }.orEmpty()
        "joinQuestion" in strings && "group_info_v6" in strings && "requestCount" in strings
    },
)

private fun Method.ref(name: String) = "${definingClass.removePrefix("L").removeSuffix(";").replace('/', '.')}#$name"

/** Bakes Zalo's obfuscated names into AutoMute and lets it drop a new chat's first notification. */
internal fun hookAutoMuteNewChats() {
    val sender = StockMuteSenderFingerprint.also { check(it.matchAll(1..1).size == 1) }.method
    bakeStringStub(AUTO_MUTE, "bakedMuteSender", sender.ref(sender.name))

    val managerType = FriendManagerFingerprint.also { check(it.matchAll(1..1).size == 1) }.method.definingClass
    val friendList = mutableClassDefBy(managerType).methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/ArrayList;"
    }
    val getters = mutableListOf<Method>()
    classDefForEach { type ->
        type.methods.filterTo(getters) {
            AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                it.parameterTypes.isEmpty() && it.returnType == managerType
        }
    }
    check(getters.isNotEmpty()) { "AutoMute: no static accessor for $managerType" }
    bakeStringStub(AUTO_MUTE, "bakedFriendManagerGetter", getters.first().ref(getters.first().name))
    bakeStringStub(AUTO_MUTE, "bakedFriendList", friendList.name)

    check(GroupRowFingerprint.matchAll(1..1).size == 1)
    val code = GroupRowFingerprint.method.implementation!!.instructions.toList()
    val key = code.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == "tsJoinGroup" }
    val put = (key until code.size).first {
        val call = (code[it] as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == "Landroid/content/ContentValues;" && call.name == "put"
    }
    val valueRegister = (code[put] as FiveRegisterInstruction).registerE
    val result = (put downTo 1).first {
        code[it].opcode == Opcode.MOVE_RESULT_OBJECT && (code[it] as OneRegisterInstruction).registerA == valueRegister
    }
    val joinGetter = (code[result - 1] as ReferenceInstruction).reference as MethodReference
    check(joinGetter.returnType == "Ljava/lang/String;" && joinGetter.parameterTypes.isEmpty())
    val groupType = joinGetter.definingClass
    val groupGetter = mutableClassDefBy(GroupRowFingerprint.method.definingClass).methods.single { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == groupType &&
            method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
            method.implementation!!.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "containsKey"
            }
    }
    bakeStringStub(AUTO_MUTE, "bakedGroupGetter", groupGetter.ref(groupGetter.name))
    bakeStringStub(AUTO_MUTE, "bakedJoinTimeGetter", joinGetter.name)

    check(AutoReplyNotifPosterFingerprint.matchAll(1..1).size == 1)
    val post = AutoReplyNotifPosterFingerprint.method
    bakeStringStub(AUTO_MUTE, "bakedCidGetter", conversationIdGetter(post))
    // v0 must be a local: this + (int, Notification, data) take the four highest registers.
    check(post.implementation!!.registerCount > 4)
    post.addInstructionsWithLabels(
        0,
        """
            invoke-static/range {p3 .. p3}, $AUTO_MUTE->onNotification(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :zaxor_auto_mute_continue
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_auto_mute_continue", post.implementation!!.instructions.first()),
    )
    registerTouched(PatchId.MUTE_ALL_NOTIFICATIONS, post)
}
