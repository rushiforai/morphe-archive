/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.profile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FOLLOW_STATUS_CLASS = "Lapp/morphe/extension/pinedrama/profile/FollowStatus;"
internal const val BASE_UI_COMPONENT = "Lcom/ss/android/ugc/profile/platform/base/component/BaseUIComponent;"
internal const val PROFILE_COMMON_INFO = "Lcom/ss/android/ugc/profile/platform/base/data/ProfileCommonInfo;"
internal const val HEADER_TEXT_ITEM =
    "Lcom/ss/android/ugc/profile/platform/business/header/business/info/business/userinfo/base/CommonInfoBaseUIComponent;"
/** The @username item of the newer profile header, and the base class every item there has. */
internal const val USERNAME_ITEM = "Lcom/ss/android/ugc/profile/business/ur/platform/AccountUserNameProtocol;"
internal const val PROFILE_ITEM = "Lcom/ss/android/ugc/profile/platform/standard/protocol/ProfilePlatformProtocol;"
internal const val RELATION_USER_CELL =
    "Lcom/ss/android/ugc/profile/business/ur/following/ui/viewholder/assem/RelationUserCellAssem;"
internal const val REUSED_SLOT_ASSEM = "Lcom/bytedance/assem/arch/reused/ReusedUISlotAssem;"
private const val ANDROID_VIEW = "Landroid/view/View;"

/**
 * The bind of each text item PineDrama's server lays a profile header out with: the @username,
 * the name, labels and the rest all go through it. On 48.2.3 it is `UF`, the one public,
 * non-final, no-argument method of the item besides onCreate, and the one that sets the item's
 * text (the item's view is the base class's one View field).
 */
internal object ProfileHeaderTextBindFingerprint : Fingerprint(
    definingClass = HEADER_TEXT_ITEM,
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
    custom = { method, _ -> method.name != "onCreate" && method.setsText() },
)

/**
 * The bind of the newer header's @username item (`LLFII` on 48.3.3), which sets the text of the
 * item's view. PineDrama lays a profile out with these items or with the ones above.
 */
internal object UsernameItemBindFingerprint : Fingerprint(
    definingClass = USERNAME_ITEM,
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, _ -> method.setsText() },
)

/**
 * The bind of a follower or following list cell, handed the list item that holds the account
 * (`LLLLLJIL` on 48.2.3, whose item keeps the account in a field of PineDrama's User type). It
 * casts its argument first thing.
 */
internal object RelationCellBindFingerprint : Fingerprint(
    definingClass = RELATION_USER_CELL,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, _ -> method.implementation?.instructions?.firstOrNull()?.opcode == Opcode.CHECK_CAST },
)

internal fun Method.setsText() = implementation?.instructions?.any { instruction ->
    instruction.getReference<MethodReference>()?.let {
        it.definingClass == "Landroid/widget/TextView;" && it.name == "setText" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;")
    } == true
} == true

/** The header item's way to its profile's common info: the one no-argument getter of that type. */
internal fun ClassDef.commonInfoGetter(): Method? = methods.singleOrNull {
    !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == PROFILE_COMMON_INFO
}

/** The view a header item draws in: the one View field of the item's base class. */
internal fun ClassDef.itemViewField(): Field? = fields.singleOrNull {
    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == ANDROID_VIEW
}

/** The view the newer @username item draws in: the one View field of the item's base class its bind reads. */
internal fun Method.boundViewField(): String? = implementation?.instructions
    ?.mapNotNull { it.getReference<FieldReference>() }
    ?.filter { it.definingClass == PROFILE_ITEM && it.type == ANDROID_VIEW }
    ?.map { it.name }?.distinct()?.singleOrNull()

/** Hands a header item's view and its profile's common info over as the item binds. */
private fun MutableMethod.handOverHeaderText(owner: String, commonInfo: String, view: String) {
    if (implementation!!.registerCount < 3) {
        throw PatchException("Show follow status: the text bind of $definingClass has no two free registers.")
    }
    // p0 can sit above v15, so it is copied down before the 4-bit instructions.
    addInstructions(
        0,
        """
            move-object/from16 v0, p0
            invoke-virtual { v0 }, $owner->$commonInfo()$PROFILE_COMMON_INFO
            move-result-object v1
            iget-object v0, v0, $owner->$view:$ANDROID_VIEW
            invoke-static { v0, v1 }, $FOLLOW_STATUS_CLASS->onHeaderText(${ANDROID_VIEW}Ljava/lang/Object;)V
        """,
    )
}

@Suppress("unused")
val showFollowStatusPatch = bytecodePatch(
    name = "Show follow status",
    description = "Shows on a profile whether that person follows you back, and marks " +
        "accounts in your follow lists that don't. Starts off. Turn it on in HushPine " +
        "settings > App.",
) {
    category("Interaction")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        val base = classDefBy(BASE_UI_COMPONENT)
        val commonInfo = base.commonInfoGetter()
            ?: throw PatchException("Show follow status: $BASE_UI_COMPONENT has no single profile info getter.")
        val itemView = base.itemViewField()
            ?: throw PatchException("Show follow status: $BASE_UI_COMPONENT has no single view field.")
        ProfileHeaderTextBindFingerprint.method.handOverHeaderText(BASE_UI_COMPONENT, commonInfo.name, itemView.name)

        val itemInfo = classDefBy(PROFILE_ITEM).commonInfoGetter()
            ?: throw PatchException("Show follow status: $PROFILE_ITEM has no single profile info getter.")
        UsernameItemBindFingerprint.method.apply {
            val view = boundViewField()
                ?: throw PatchException("Show follow status: the @username item reads no single view field.")
            handOverHeaderText(PROFILE_ITEM, itemInfo.name, view)
        }
        RelationCellBindFingerprint.method.apply {
            if (implementation!!.registerCount < 3) {
                throw PatchException("Show follow status: the follow list cell bind has no free register.")
            }
            addInstructions(
                0,
                """
                    invoke-virtual { p0 }, $REUSED_SLOT_ASSEM->getContentView()$ANDROID_VIEW
                    move-result-object v0
                    invoke-static { v0, p1 }, $FOLLOW_STATUS_CLASS->onRelationCell(${ANDROID_VIEW}Ljava/lang/Object;)V
                """,
            )
        }

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableFollowStatus()V",
        )
    }
}
