package app.dabrogost.patches.twitch.player

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.addHelperMethod
import app.dabrogost.patches.twitch.common.ref
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val UI_FILTER_HELPERS_CLASS = "Lapp/dabrogost/extension/twitch/ui/UiFilterHelpers;"
private const val BADGE_CLASS = "Lapp/dabrogost/extension/twitch/ui/ProxyStatusOverlayBadge;"

@Suppress("unused")
val showProxyStatusOverlayPatch = bytecodePatch(
    name = "Show proxy status on player overlay",
    description = "Displays a passive proxy connection status pill on the player controls overlay using real proxied playback traffic with zero extra pings or requests.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(rnPlayerOverlayBasePatch)

    val showWhenDisabledOption = booleanOption(
        key = "show-when-disabled",
        default = true,
        title = "Show badge when proxy is disabled",
        description = "Display a muted \"Proxy Off\" pill on the player overlay when the Twitch proxy is disabled in Settings.",
    )

    execute {
        val showWhenDisabled = showWhenDisabledOption.value ?: true

        // 0. Enable React Native Fabric player overlay badge (PlayerControlsOverlay & SkylineControlsOverlay)
        enableRnOverlayHideFlag("isShowRnProxyStatusEnabled")
        val helpersClass = mutableClassDefBy(UI_FILTER_HELPERS_CLASS)
        val showDisabledLiteral = if (showWhenDisabled) "0x1" else "0x0"
        replaceMethodBody(
            targetClass = helpersClass,
            methodName = "isShowProxyStatusWhenDisabledEnabled",
            localsCount = 1,
            smaliBody = """
                const/4 v0, $showDisabledLiteral
                return v0
            """.trimIndent(),
        )

        // 1. Native live player overlay (LivePlayerOverlayViewDelegate)
        val live = PlayerOverlayResolver.resolveLiveOverlay(this)
        addHelperMethod(
            targetClass = live.overlayClass,
            name = "morpheAttachProxyStatusBadge",
            paramTypes = listOf(live.overlayClass.type),
            returnType = "V",
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            localsCount = 1,
            smaliBody = """
                iget-object v0, p0, ${live.bindingField.ref()}
                iget-object v0, v0, ${live.shareBindingField.definingClass}->${live.shareBindingField.name}:${live.shareBindingField.type}
                check-cast v0, Landroid/view/View;
                invoke-static {v0}, $BADGE_CLASS->attachToNativeOverlayAnchor(Landroid/view/View;)V
                return-void
            """.trimIndent(),
        )
        val liveCtorReturnIdx = live.ctor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (liveCtorReturnIdx < 0) {
            throw PatchException("RETURN_VOID missing in ${live.overlayClass.type}.<init>")
        }
        live.ctor.addInstructions(
            liveCtorReturnIdx,
            "invoke-static/range {p0 .. p0}, ${live.overlayClass.type}->morpheAttachProxyStatusBadge(${live.overlayClass.type})V",
        )
    }
}
