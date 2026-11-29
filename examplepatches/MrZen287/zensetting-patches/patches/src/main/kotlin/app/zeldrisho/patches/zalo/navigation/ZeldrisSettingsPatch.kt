package app.zeldrisho.patches.zalo.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.zalo.attachNezumiSettings
import app.template.patches.zalo.installChatAvatarComet
import app.zeldrisho.patches.shared.Constants.COMPATIBILITY_ZALO_261002_AND_EXPERIMENTAL

/** Registers the Zeldris controls in the shared Pro Setting screen. */
internal val zeldrisSettingsPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_ZALO_261002_AND_EXPERIMENTAL)
    extendWith("extensions/extension.mpe")

    execute {
        attachNezumiSettings("attachProSetting")
        if (packageMetadata.versionName == "26.11.01") installChatAvatarComet()
    }
}

internal object ZaloMainViewCreate261101 : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;", name = "j5",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"), filters = listOf(string("onCreate")),
)

internal object ZaloMainViewCreate261002 : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;", name = "h5",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"), filters = listOf(string("onCreate")),
)
