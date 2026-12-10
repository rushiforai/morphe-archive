package app.morphe.patches.snaptube

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

// Config.o4() é a flag "key.is_upgrade_enabled" (padrão true, e o servidor pode ligar). Só o
// CheckSelfUpgradeManager a consulta. Sem ela o app não baixa nem oferece a versão oficial,
// que apagaria as correções.
// Sem `name`: dependência interna. O loader só lista patches com nome, então este some da
// seleção; os patches visíveis fazem dependsOn nele (AGENTS.md, "Patch selection").
@Suppress("unused")
val snaptubeDisableUpdatesPatch = bytecodePatch {
    compatibleWith(SNAPTUBE_COMPATIBILITY)

    dependsOn(snaptubeSpoofOfficialPatch)
    dependsOn(snaptubeDisableCrackScreenPatch)

    execute {
        SelfUpgradeEnabledFingerprint.method.addInstructions(0, RETURN_FALSE)
    }
}
