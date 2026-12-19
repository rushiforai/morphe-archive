package app.larptok.patches.custom

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException

private const val PROFILE_FX = "Lapp/larptok/extension/custom/ProfileFx;"
/** The avatar block of your own profile (other profiles use OtherProfileAvatarAssem). */
private const val MY_AVATAR = "Lcom/ss/android/ugc/profile/business/avatar/MyProfileAvatarAssem;"

/** Your own profile's avatar view is handed to ProfileFx when it is created. */
internal fun BytecodePatchContext.hookProfileFx() {
    val method = mutableClassDefBy(MY_AVATAR).methods.firstOrNull {
        it.name == "onViewCreated" && it.returnType == "V" &&
            it.parameterTypes.joinToString("") == "Landroid/view/View;" && it.implementation != null
    } ?: throw PatchException("Customization: MyProfileAvatarAssem has no onViewCreated(View).")
    method.addInstructions(0, "invoke-static/range { p1 .. p1 }, $PROFILE_FX->ownAvatar(Landroid/view/View;)V")
}
