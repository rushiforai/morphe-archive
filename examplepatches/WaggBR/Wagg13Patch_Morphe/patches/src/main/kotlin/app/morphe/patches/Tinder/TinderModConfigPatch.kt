package app.morphe.patches.tinder.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch

private const val MOD_CONFIG = "Lapp/morphe/extension/tinder/patches/TinderModConfig;"
private const val SETTINGS_ACTIVITY = "Lcom/tinder/settings/activity/SettingsActivity;"

/**
 * Botão "MOD Config" no topo de My Preferences (SettingsActivity hospeda a tela como
 * Fragment; o botão é inserido pela extensão antes do discoverySettingsContainer no
 * linearContainer do scroll, no mesmo alinhamento das linhas de descoberta).
 * Âncora 17.46.1: SettingsActivity mantém o nome legível (binário/R8 não ofusca a
 * Activity declarada no manifest) e o onCreate(Bundle)V é o ponto de instalação;
 * o helper adia a inserção por post até o layout existir.
 */
@Suppress("unused")
val tinderModConfigPatch = bytecodePatch(
    name = "Tinder Mod Config",
    description = "Adds a MOD Config button at the top of My Preferences that opens the mod menu.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val settingsActivity = classDefByOrNull(SETTINGS_ACTIVITY)
            ?: throw PatchException("Tinder Mod Config: SettingsActivity não encontrada")
        val onCreate = mutableClassDefBy(settingsActivity.type).methods.firstOrNull { m ->
            m.name == "onCreate" &&
                m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") &&
                m.implementation != null
        } ?: throw PatchException("Tinder Mod Config: SettingsActivity.onCreate não encontrado")
        onCreate.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $MOD_CONFIG->install(Ljava/lang/Object;)V",
        )
    }
}
