package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

private const val PATCH = "Turn-off action"
private const val VIEW_MODEL_CLASS = "Lcom/cloudflare/app/presentation/main/maincontrol/MainControlViewModel;"
private const val PAUSE_DIALOG_LOG = "MainControlViewModel: emit new value for preparing pause dialog"
private const val ADVANCED_SETTINGS_CLASS = "Lcom/cloudflare/app/presentation/settings/SettingsActivity;"

@Suppress("unused")
val turnOffActionPatch = patch(
    name = PATCH,
    description = "Adds a Turn-off action row in 1.1.1.1 Settings > Advanced to choose what happens when the VPN is switched off. Choosing Pause for 15 minutes, Pause for 1 hour, Switch to DNS only mode or Until I turn it back on skips the pause dialog and applies that action directly; Ask every time keeps the stock dialog.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    extendWith("extensions/extension.mpe")
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)

    execute {
        // Show the setting in WARP Settings > Advanced, directly above Diagnostics.
        val settingsClass = mutableClassDefBy(ADVANCED_SETTINGS_CLASS)
        val settingsOnCreate = settingsClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: throw PatchException("$PATCH: SettingsActivity.onCreate(Bundle) not found")
        val settingsInstructions = settingsOnCreate.implementation?.instructions
            ?: throw PatchException("$PATCH: SettingsActivity.onCreate(Bundle) has no implementation")
        val settingsReturn = settingsInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (settingsReturn < 0) {
            throw PatchException("$PATCH: SettingsActivity.onCreate(Bundle) return not found")
        }
        settingsOnCreate.addInstructions(
            settingsReturn,
            "invoke-static {p0}, Lme/toidicakhia/extension/warp/WarpTurnOffSettings;->attach(Landroid/app/Activity;)V",
        )

        // MainControlViewModel.f(false) emits the pause dialog event when the user
        // switches the VPN off. Replace that event with the configured turn-off
        // action, or fall through to the stock pause dialog for "Ask every time".
        val viewModelClass = mutableClassDefBy(VIEW_MODEL_CLASS)
        val toggleMethod = viewModelClass.methods.firstOrNull {
            it.name == "f" && it.returnType == "V" && it.parameterTypes == listOf("Z")
        } ?: throw PatchException("$PATCH: MainControlViewModel.f(Z) not found")
        val toggleImpl = toggleMethod.implementation
            ?: throw PatchException("$PATCH: MainControlViewModel.f(Z) has no implementation")
        if (toggleImpl.registerCount - 2 < 4) {
            throw PatchException("$PATCH: MainControlViewModel.f(Z) has too few local registers")
        }
        val toggleInstructions = toggleImpl.instructions
        val pauseLogIndex = toggleInstructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? StringReference)?.string == PAUSE_DIALOG_LOG
        }
        if (pauseLogIndex < 0) {
            throw PatchException("$PATCH: pause dialog event branch not found")
        }
        toggleMethod.addInstructions(
            pauseLogIndex,
            """
                iget-object v1, p0, $VIEW_MODEL_CLASS->f:Lcom/cloudflare/app/vpnservice/servicepause/ServicePauseManager;
                iget-object v1, v1, Lcom/cloudflare/app/vpnservice/servicepause/ServicePauseManager;->d:Landroid/content/Context;
                invoke-static {v1}, Lme/toidicakhia/extension/warp/WarpTurnOffSettings;->getConfiguredAction(Landroid/content/Context;)I
                move-result v1
                if-eqz v1, :warp_turn_off_stock_prompt
                const/4 v2, 0x1
                if-eq v1, v2, :warp_turn_off_15_minutes
                const/4 v2, 0x2
                if-eq v1, v2, :warp_turn_off_1_hour
                const/4 v2, 0x3
                if-eq v1, v2, :warp_turn_off_dns_only
                const/4 v2, 0x4
                if-ne v1, v2, :warp_turn_off_stock_prompt
                iget-object v1, p0, $VIEW_MODEL_CLASS->i:Lcom/cloudflare/app/vpnservice/VpnServiceMediator;
                invoke-virtual {v1}, Lcom/cloudflare/app/vpnservice/VpnServiceMediator;->e()V
                return-void
                :warp_turn_off_15_minutes
                iget-object v1, p0, $VIEW_MODEL_CLASS->f:Lcom/cloudflare/app/vpnservice/servicepause/ServicePauseManager;
                const/16 v2, 0xf
                const/4 v3, 0x1
                invoke-virtual {v1, v2, v3}, Lcom/cloudflare/app/vpnservice/servicepause/ServicePauseManager;->d(IZ)V
                return-void
                :warp_turn_off_1_hour
                iget-object v1, p0, $VIEW_MODEL_CLASS->f:Lcom/cloudflare/app/vpnservice/servicepause/ServicePauseManager;
                const/16 v2, 0x3c
                const/4 v3, 0x1
                invoke-virtual {v1, v2, v3}, Lcom/cloudflare/app/vpnservice/servicepause/ServicePauseManager;->d(IZ)V
                return-void
                :warp_turn_off_dns_only
                iget-object v1, p0, $VIEW_MODEL_CLASS->h:Lcom/cloudflare/app/domain/warp/AppModeStore;
                sget-object v2, Lcom/cloudflare/app/domain/warp/AppMode;->DNS_1111:Lcom/cloudflare/app/domain/warp/AppMode;
                invoke-virtual {v1, v2}, Lcom/cloudflare/app/domain/warp/AppModeStore;->e(Lcom/cloudflare/app/domain/warp/AppMode;)V
                return-void
                :warp_turn_off_stock_prompt
            """.trimIndent(),
        )
    }
}
