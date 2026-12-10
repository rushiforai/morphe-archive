package com.zax4r0.morphe.patches.instagram.misc.stories

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val EXTENSION_CLASS =
    "Lcom/zax4r0/morphe/extension/instagram/StoryViewerAlerts;"

internal const val USER_MODEL_CLASS = "Lcom/instagram/user/model/User;"
internal const val LIVE_TREE_USER_DICT_CLASS = "Lcom/instagram/user/model/LiveTreeUserDict;"

private val liveTreeStringGetters = setOf("getOptionalStringValueNative", "getOptionalStringValueByHashCode")

internal var userModelClass: String = LIVE_TREE_USER_DICT_CLASS
internal var friendshipStatusClass: String = ""

private fun Method.inUserModel(): Boolean = definingClass == userModelClass

private fun Method.readsLiveTreeStringWithoutLiteralKey(): Boolean {
    val instructions = implementation?.instructions ?: return false
    var readsLiveTreeString = false
    for (instruction in instructions) {
        when {
            instruction.opcode == Opcode.CONST_STRING ||
                instruction.opcode == Opcode.CONST_STRING_JUMBO -> return false
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.name in liveTreeStringGetters ->
                readsLiveTreeString = true
        }
    }
    return readsLiveTreeString
}

internal fun Method.friendshipStatusParameterOrNull(): String? {
    if (!AccessFlags.PUBLIC.isSet(accessFlags) ||
        !AccessFlags.STATIC.isSet(accessFlags) ||
        returnType != "Ljava/util/Map;"
    ) return null
    val statusType = parameterTypes.singleOrNull()?.toString()?.takeIf { it.startsWith("L") } ?: return null
    val implementation = implementation ?: return null
    val instructions = implementation.instructions.toList()
    val statusRegister = implementation.registerCount - 1
    val keys = setOf("blocking", "followed_by", "following", "incoming_request")
    val matchedKeys = instructions.withIndex().mapNotNull { (index, instruction) ->
        val key = instruction.getReference<StringReference>()?.string ?: return@mapNotNull null
        if (key !in keys) return@mapNotNull null
        val getter = instructions.getOrNull(index + 1) ?: return@mapNotNull null
        val reference = getter.getReference<MethodReference>() ?: return@mapNotNull null
        key.takeIf {
            getter.opcode in setOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE) &&
                getter.registersUsed == listOf(statusRegister) &&
                reference.definingClass == statusType &&
                reference.parameterTypes.isEmpty() &&
                reference.returnType == "Ljava/lang/Boolean;"
        }
    }.toSet()
    return statusType.takeIf { matchedKeys == keys }
}

/** Instagram's successful `list_reel_media_viewer` dashboard callback. */
internal object StoryViewerResponseFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("fetched_ig_viewers_count"),
    ),
    custom = { method, _ ->
        val strings = method.implementation?.instructions
            ?.mapNotNull { it.getReference<StringReference>()?.string }
            ?.toSet()
            .orEmpty()
        "total_viewer_count" in strings && "ig_viewer_fetch_end" in strings
    },
)

internal object UserNameLiveTreeUserDictFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    custom = { methodDef, _ ->
        methodDef.inUserModel() && methodDef.readsLiveTreeStringWithoutLiteralKey()
    },
    filters = listOf(
        literal(-265713450),
    ),
)

internal object FriendshipStatusLiveTreeUserDictFingerprint : Fingerprint(
    custom = { methodDef, _ ->
        methodDef.inUserModel() &&
            methodDef.parameterTypes.isEmpty() &&
            methodDef.returnType == friendshipStatusClass
    },
)

// Extension hook fingerprints.
internal object GetAlertAllExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getAlertAll",
)

internal object GetAlertNonFollowersExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getAlertNonFollowers",
)

internal object GetTargetUsernamesExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getTargetUsernames",
)

internal object GetViewerUserFieldNameExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getViewerUserFieldName",
)

internal object GetUserInfoFieldNameExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getUserInfoFieldName",
)

internal object GetUserIdGetterNameExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getUserIdGetterName",
)

internal object GetUsernameGetterNameExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getUsernameGetterName",
)

internal object GetFriendshipStatusGetterNameExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getFriendshipStatusGetterName",
)

internal object GetFriendshipHelperClassNameExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getFriendshipHelperClassName",
)

internal object GetFriendshipHelperMethodNameExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getFriendshipHelperMethodName",
)

internal object GetFriendshipStatusClassNameExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getFriendshipStatusClassName",
)
