/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.profile

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.czyeru.util.addInstructions
import app.czyeru.util.findMutableMethodOf
import app.czyeru.util.getReference
import app.czyeru.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LOCAL_OTHER_PROFILES = "Lapp/czyeru/extension/tiktok/profile/LocalOtherProfiles;"
private const val OTHER_PROFILES = "Local edits on other profiles"
internal const val PROFILE_AVATAR_ASSEM = "Lcom/ss/android/ugc/profile/business/avatar/ProfileAvatarAssem;"
internal const val AVATAR_COMPONENT_VIEW = "Lcom/ss/android/ugc/aweme/avatar/AvatarComponentView;"
internal const val PROFILE_USER = "Lcom/ss/android/ugc/aweme/profile/model/User;"
internal const val PROFILE_BACKGROUND_COMPONENT =
    "Lcom/ss/android/ugc/profile/platform/business/background/ProfileBackgroundComponent;"
internal const val PROFILE_BG_INFO = "Lcom/ss/android/ugc/profile/platform/base/data/ProfileBgInfo;"
internal const val SMART_IMAGE_VIEW = "Lcom/bytedance/lighten/loader/SmartImageView;"
private const val IMAGE_VIEW = "Landroid/widget/ImageView;"
private const val VIEW = "Landroid/view/View;"
private const val OBJECT = "Ljava/lang/Object;"

/**
 * The bind of the avatar at the top of a profile (`Fs` on 48.0.2): ProfileAvatarAssem's one
 * instance method handed the profile's User and returning nothing. MyProfileAvatarAssem extends
 * it for your own profile, which the extension leaves alone.
 */
internal fun ClassDef.headerAvatarBind(): Method? = methods.singleOrNull {
    !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.implementation != null &&
        it.parameterTypes.map(CharSequence::toString) == listOf(PROFILE_USER)
}

/** The AvatarComponentView the avatar bind loads into: the one such field of its own class it reads. */
internal fun Method.avatarComponentField(): FieldReference? = implementation?.instructions
    ?.filter { it.opcode == Opcode.IGET_OBJECT }
    ?.mapNotNull { it.getReference<FieldReference>() }
    ?.filter { it.definingClass == definingClass && it.type == AVATAR_COMPONENT_VIEW }
    ?.distinctBy { it.name }
    ?.singleOrNull()

/**
 * The bind of a picture background (`Os` on 48.0.2): ProfileBackgroundComponent's one instance
 * method handed a ProfileBgInfo that reads its image list. The video background's bind takes the
 * same argument and never reads that list.
 */
internal fun ClassDef.backgroundImageBind(): Method? = methods.singleOrNull { method ->
    !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
        method.parameterTypes.map(CharSequence::toString) == listOf(PROFILE_BG_INFO) &&
        method.implementation?.instructions?.any { instruction ->
            instruction.getReference<MethodReference>()?.let {
                it.definingClass == PROFILE_BG_INFO && it.name == "getImageUrlList"
            } == true
        } == true
}

/**
 * The image view the picture background loads into: the SmartImageView field of its own class
 * read just before the bind sets that view's scale type.
 */
internal fun Method.backgroundImageField(): FieldReference? {
    val instructions = implementation?.instructions?.toList() ?: return null
    return instructions.indices.filter { index ->
        instructions[index].getReference<MethodReference>()?.let {
            it.definingClass == IMAGE_VIEW && it.name == "setScaleType"
        } == true
    }.mapNotNull { call ->
        // The view's last write before the call: 48.3.2 reads a flag and branches in between.
        val view = (instructions[call] as? FiveRegisterInstruction)?.registerC ?: return@mapNotNull null
        (call - 1 downTo 0).map { instructions[it] }.firstOrNull {
            it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == view
        }?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.getReference<FieldReference>()
    }.filter { it.definingClass == definingClass && it.type == SMART_IMAGE_VIEW }
        .distinctBy { it.name }
        .singleOrNull()
}

/**
 * Local edits on other profiles (#549): hands the profile avatar's view and the picture
 * background's image view to the extension at the top of each bind, with the account they're
 * bound to. The extension draws a kept picture over them and leaves TikTok's own loading alone.
 * The counts go through the count bridge [hookLocalProfileCounts] already adds.
 */
internal fun BytecodePatchContext.hookLocalOtherProfiles(commonInfo: Method) {
    val avatarOwner = classDefBy(PROFILE_AVATAR_ASSEM)
    val avatarBind = avatarOwner.headerAvatarBind()
        ?: throw PatchException("$OTHER_PROFILES: $PROFILE_AVATAR_ASSEM has no single (User) bind.")
    val avatarField = avatarBind.avatarComponentField()
        ?: throw PatchException("$OTHER_PROFILES: the avatar bind reads no single AvatarComponentView.")
    mutableClassDefBy(PROFILE_AVATAR_ASSEM).findMutableMethodOf(avatarBind).addAvatarHook(avatarField)

    val backgroundOwner = classDefBy(PROFILE_BACKGROUND_COMPONENT)
    val backgroundBind = backgroundOwner.backgroundImageBind()
        ?: throw PatchException("$OTHER_PROFILES: $PROFILE_BACKGROUND_COMPONENT has no single picture background bind.")
    val imageField = backgroundBind.backgroundImageField()
        ?: throw PatchException("$OTHER_PROFILES: the picture background bind sets no single SmartImageView.")
    mutableClassDefBy(PROFILE_BACKGROUND_COMPONENT).findMutableMethodOf(backgroundBind).addCoverHook(imageField, commonInfo)
}

/** Two locals free at entry, below v16, so the hook's 4-bit instructions can use v0 and v1. */
private fun MutableMethod.requireTwoLocals(what: String) {
    if (implementation!!.registerCount - numberOfParameterRegisters < 2) {
        throw PatchException("$OTHER_PROFILES: the $what has no two free registers.")
    }
}

/** At the top of the avatar bind: the avatar's view and the User it's bound to, read from p0 and p1 before anything reuses them. */
internal fun MutableMethod.addAvatarHook(avatarField: FieldReference) {
    requireTwoLocals("avatar bind")
    addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, $PROFILE_AVATAR_ASSEM->${avatarField.name}:$AVATAR_COMPONENT_VIEW
            move-object/from16 v1, p1
            invoke-static { v0, v1 }, $LOCAL_OTHER_PROFILES->onHeaderAvatar($VIEW$OBJECT)V
        """,
    )
}

/** At the top of the picture background bind: its image view and the profile's common info. */
internal fun MutableMethod.addCoverHook(imageField: FieldReference, commonInfo: Method) {
    requireTwoLocals("picture background bind")
    addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget-object v1, v0, $PROFILE_BACKGROUND_COMPONENT->${imageField.name}:$SMART_IMAGE_VIEW
            invoke-virtual { v0 }, $BASE_UI_COMPONENT->${commonInfo.name}()$PROFILE_COMMON_INFO
            move-result-object v0
            invoke-static { v1, v0 }, $LOCAL_OTHER_PROFILES->onCover($VIEW$OBJECT)V
        """,
    )
}
