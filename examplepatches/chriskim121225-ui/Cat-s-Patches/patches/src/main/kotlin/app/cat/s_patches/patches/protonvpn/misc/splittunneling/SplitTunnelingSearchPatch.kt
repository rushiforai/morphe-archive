package app.cat.s_patches.patches.protonvpn.misc.splittunneling

import app.cat.s_patches.patches.shared.compat.AppCompatibilities
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.patch

private const val HOOK_CLASS = "Lapp/template/extension/extension/SplitTunnelingSearchHook;"
private const val ATTACH_OVERLAY = "$HOOK_CLASS->attachSearchOverlay(Landroid/app/Activity;)V"
private const val ON_RENDER_STATE = "$HOOK_CLASS->onRenderSplitTunnelState(Ljava/lang/Object;Ljava/lang/Object;)V"

internal val splitTunnelingActivityOnCreateFingerprint = fingerprint {
    returns("V")
    parameters("Landroid/os/Bundle;")
    custom { method, classDef ->
        classDef.type.endsWith("/SettingsSplitTunnelAppsActivity;") && method.name == "onCreate"
    }
}

internal val splitTunnelingRenderComposableFingerprint = fingerprint {
    returns("V")
    parameters("Lii9;", "Lth9;", "Lsc5;", "Lkn3;", "Lkn3;", "Lzm3;", "Ld26;", "Lcf1;", "I")
    custom { method, classDef ->
        classDef.type == "Lot4;" && method.name == "p"
    }
}

@Suppress("unused")
val splitTunnelingSearchPatch = patch(
    name = "Split tunneling search",
    description = "Adds a search bar overlay to filter apps by name or package in split tunneling settings.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    extendWith("extensions/extension.mpe")

    execute {
        val activityMethod = splitTunnelingActivityOnCreateFingerprint.method
        if (activityMethod.implementation?.instructions?.isNotEmpty() == true) {
            activityMethod.addInstruction(
                0,
                "invoke-static {p0}, $ATTACH_OVERLAY",
            )
        }

        val renderMethod = splitTunnelingRenderComposableFingerprint.method
        if (renderMethod.implementation?.instructions?.isNotEmpty() == true) {
            renderMethod.addInstructions(
                0,
                """
                    move-object/from16 v0, p1
                    move-object/from16 v1, p5
                    invoke-static {v0, v1}, $ON_RENDER_STATE
                """.trimIndent(),
            )
        }
    }
}