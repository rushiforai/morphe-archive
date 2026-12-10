package app.morphe.patches.hyperosdownloader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.hyperosdownloader.HyperOSDownloaderCompatibility.HYPEROS_DOWNLOADER
import com.android.tools.smali.dexlib2.Opcode

// ============================================================================
// Pula o onboarding/paywall inicial
// ============================================================================
//
// O app usa a API legada do shared_preferences: main.dart:120 chama
// SharedPreferences.getInstance(). A chave "flutter.hasCompletedOnboarding"
// decide se o onboarding é mostrado. O Unlock Premium injeta entitlements no
// RevenueCat, mas não altera essa flag: numa instalação limpa o onboarding
// ainda termina no paywall ("Ativar PRO" / desconto), mesmo com o Pro ativo.
//
// td1.onAttachedToEngine registra o plugin legado. Antes de retornar, gravamos
// a flag true. Editor.apply() atualiza o mapa em memória de forma síncrona,
// então o getAll() que o Dart chama em seguida já vê o onboarding concluído.
// ============================================================================

private const val LEGACY_PREFS_PLUGIN_CLASS = "Ltd1;"
private const val ONBOARDING_COMPLETED_KEY = "flutter.hasCompletedOnboarding"

@Suppress("unused")
val hyperOSDownloaderSkipOnboardingPatch = bytecodePatch(
    name = "Skip onboarding",
    description = "Skips the first-run setup and its purchase offer.",
    default = true,
) {
    compatibleWith(HYPEROS_DOWNLOADER)
    dependsOn(hyperOSDownloaderDisableProtectionPatch)

    execute {
        val plugin = mutableClassDefBy(classDefBy(LEGACY_PREFS_PLUGIN_CLASS))
        val onAttached = plugin.methods.firstOrNull {
            it.name == "onAttachedToEngine" &&
                it.parameters.map { p -> p.toString() } == listOf("Lgm0;") &&
                it.returnType == "V"
        } ?: throw PatchException(
            "$LEGACY_PREFS_PLUGIN_CLASS->onAttachedToEngine(Lgm0;)V não encontrado."
        )

        val instructions = requireNotNull(onAttached.implementation) {
            "$LEGACY_PREFS_PLUGIN_CLASS->onAttachedToEngine não tem implementação."
        }.instructions
        val normalReturn = instructions.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
        if (normalReturn < 0) {
            throw PatchException("return-void não encontrado em $LEGACY_PREFS_PLUGIN_CLASS->onAttachedToEngine.")
        }

        onAttached.addInstructions(
            normalReturn,
            """
                invoke-virtual {p0}, $LEGACY_PREFS_PLUGIN_CLASS->a()Landroid/content/SharedPreferences;
                move-result-object v0
                invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v0
                const-string v1, "$ONBOARDING_COMPLETED_KEY"
                const/4 v2, 0x1
                invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
            """,
        )
    }
}
