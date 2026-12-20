package app.ghostknow.patches.vpncat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_VPNCATMASTER

/**
 * Unlock Premium servers without watching a rewarded ad.
 *
 * The server list is fetched from the OneConnect API with `type=free` and
 * `type=pro`; each `OneConnectServer` already carries the full OpenVPN config
 * (`ovpnConfiguration`) plus username/password. However, tapping a Premium
 * server opens `showPremiumDialog`, which only returns the selection
 * (`setResult(RESULT_OK, Intent{"selectedServer"})` + `finish()`) after a
 * rewarded video ad finishes — the "premium" state is otherwise not persisted
 * anywhere (the app has no billing at all).
 *
 * This patch replaces the dialog with the reward-success path: the tapped
 * server is selected immediately and the activity finishes, so MainActivity
 * connects to the real premium server right away.
 */
@Suppress("unused")
val unlockProServersPatch = patch(
    name = "Unlock pro servers",
    description = "Selects a Premium server immediately when tapped, skipping the premium dialog and the rewarded-ad unlock gate.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VPNCATMASTER)
    execute {
        ShowPremiumDialogFingerprint.method.addInstructions(
            0,
            """
            new-instance v0, Landroid/content/Intent;
            invoke-direct {v0}, Landroid/content/Intent;-><init>()V
            const-string v1, "selectedServer"
            invoke-virtual {v0, v1, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;
            invoke-virtual {p0}, Lcom/vpncat/master/safesecure/fragments/ProServersFragment;->requireActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v1
            const/4 p0, -0x1
            invoke-virtual {v1, p0, v0}, Landroidx/fragment/app/FragmentActivity;->setResult(ILandroid/content/Intent;)V
            invoke-virtual {v1}, Landroidx/fragment/app/FragmentActivity;->finish()V
            return-void
            """.trimIndent(),
        )
    }
}
