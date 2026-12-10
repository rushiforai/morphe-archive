package com.zax4r0.morphe.patches.instagram.misc.stories

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.zax4r0.morphe.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM

private fun smaliTypeToJavaClassName(descriptor: String): String =
    descriptor.removePrefix("L").removeSuffix(";").replace('/', '.')

@Suppress("unused")
val storyViewerAlertsPatch = patch(
    name = "Story viewer alerts",
    description = "Locally alerts via Android notification when Instagram refreshes your story " +
        "list with a new viewer (no data leaves your device).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    extendWith("extensions/instagram.mpe")

    val alertAllOption = booleanOption(
        key = "alertAll",
        default = false,
        title = "Alert on all new viewers",
        description = "Send a local notification for every new viewer on your stories.",
    )

    val alertNonFollowersOption = booleanOption(
        key = "alertNonFollowers",
        default = true,
        title = "Alert on non-followers",
        description = "Send a local notification when someone who does not follow you views your story.",
    )

    val targetUsernamesOption = stringOption(
        key = "targetUsernames",
        default = "",
        title = "Target usernames",
        description = "Comma-separated list of usernames to always alert on (e.g. alice,bob).",
    )

    execute {
        // 1. Resolve User model & LiveTreeUserDict getter names.
        val userClass = classDefBy(USER_MODEL_CLASS)
        userModelClass =
            if (classDefByOrNull(LIVE_TREE_USER_DICT_CLASS) != null) {
                LIVE_TREE_USER_DICT_CLASS
            } else {
                USER_MODEL_CLASS
            }

        val userInfoFieldName = if (userModelClass == USER_MODEL_CLASS) {
            ""
        } else {
            val fields = userClass.fields.filter {
                it.type == userModelClass && !AccessFlags.STATIC.isSet(it.accessFlags)
            }
            fields.singleOrNull()?.name
                ?: throw PatchException("Expected one user info field on User, found ${fields.size}")
        }

        val idGetterName = userClass.methods.singleOrNull {
            it.name == "getId" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        }?.name ?: userClass.methods.flatMap { method ->
            val code = method.implementation?.instructions?.toList().orEmpty()
            code.mapIndexedNotNull { index, instruction ->
                if (instruction.getReference<StringReference>()?.string != "strong_id__") {
                    return@mapIndexedNotNull null
                }
                val call = code.getOrNull(index + 1) ?: return@mapIndexedNotNull null
                call.getReference<MethodReference>()?.takeIf {
                    call.opcode == Opcode.INVOKE_VIRTUAL &&
                        it.definingClass == USER_MODEL_CLASS &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType == "Ljava/lang/String;"
                }?.name
            }
        }.distinct().singleOrNull() ?: throw PatchException("Expected one native user ID getter")

        val usernameGetterName = UserNameLiveTreeUserDictFingerprint.method.name

        // 2. Resolve friendship status mapper ("followed_by").
        val mappings = classDefByStrings("followed_by")
            .flatMap { it.methods }
            .filter { it.friendshipStatusParameterOrNull() != null }
        val mappingMethod = mappings.singleOrNull()
            ?: throw PatchException("Expected one friendship status mapping method, found ${mappings.size}")
        friendshipStatusClass = mappingMethod.friendshipStatusParameterOrNull()!!
        if (!AccessFlags.INTERFACE.isSet(classDefBy(friendshipStatusClass).accessFlags)) {
            throw PatchException("Expected a friendship status interface: $friendshipStatusClass")
        }
        val friendshipStatusGetterName = FriendshipStatusLiveTreeUserDictFingerprint.method.name

        // 3. Inject options and resolved symbols into the extension class.
        GetAlertAllExtensionFingerprint.method.returnEarly(alertAllOption.value == true)
        GetAlertNonFollowersExtensionFingerprint.method.returnEarly(alertNonFollowersOption.value != false)
        GetTargetUsernamesExtensionFingerprint.method.returnEarly(targetUsernamesOption.value.orEmpty())

        GetUserInfoFieldNameExtensionFingerprint.method.returnEarly(userInfoFieldName)
        GetUserIdGetterNameExtensionFingerprint.method.returnEarly(idGetterName)
        GetUsernameGetterNameExtensionFingerprint.method.returnEarly(usernameGetterName)
        GetFriendshipStatusGetterNameExtensionFingerprint.method.returnEarly(friendshipStatusGetterName)
        GetFriendshipHelperClassNameExtensionFingerprint.method.returnEarly(
            smaliTypeToJavaClassName(mappingMethod.definingClass),
        )
        GetFriendshipHelperMethodNameExtensionFingerprint.method.returnEarly(mappingMethod.name)
        GetFriendshipStatusClassNameExtensionFingerprint.method.returnEarly(
            smaliTypeToJavaClassName(friendshipStatusClass),
        )

        val viewerUserField = classDefByStrings("XDTViewerFeedbackDict")
            .flatMap { it.instanceFields }
            .singleOrNull { it.type == USER_MODEL_CLASS }
            ?: throw PatchException("Expected one user field on the story viewer record")
        GetViewerUserFieldNameExtensionFingerprint.method.returnEarly(viewerUserField.name)

        // Instagram reads the story ID and viewer list together to log fetched_ig_viewers_count.
        val callback = StoryViewerResponseFingerprint.method
        val code = callback.implementation!!
        val (storyId, viewers) = code.instructions.windowed(3).mapNotNull { (id, list, size) ->
            val idField = id.getReference<FieldReference>()
            val listField = list.getReference<FieldReference>()
            val count = size.getReference<MethodReference>()
            if (id.opcode == Opcode.IGET_OBJECT && idField?.definingClass == callback.definingClass &&
                idField.type == "Ljava/lang/String;" && list.opcode == Opcode.IGET_OBJECT &&
                listField?.type == "Ljava/util/List;" && count?.definingClass == listField.type &&
                count.name == "size" && size.registersUsed.singleOrNull() == list.registersUsed.first()
            ) idField to listField else null
        }.singleOrNull() ?: throw PatchException("Could not identify the counted Instagram viewer list")

        if (code.registerCount < 4) throw PatchException("Expected two local registers in viewer callback")
        callback.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, $storyId
                move-object/from16 v1, p1
                check-cast v1, ${viewers.definingClass}
                iget-object v1, v1, $viewers
                invoke-static {v0, v1}, $EXTENSION_CLASS->onViewerResponse(Ljava/lang/String;Ljava/util/List;)V
            """,
        )
    }
}
