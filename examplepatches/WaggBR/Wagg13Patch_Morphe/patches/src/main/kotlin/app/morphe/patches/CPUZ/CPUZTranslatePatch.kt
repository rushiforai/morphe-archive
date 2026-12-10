package app.morphe.patches.cpuz

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// ============================================================================
// VERSÃO SUPORTADA: 1.60 (versionCode 60), NÃO TESTADO em aparelho.
//
// POR QUE O APP NÃO TRADUZ: dos ~257 strings de res/values, só as de bibliotecas (appcompat,
// material, play-services) têm values-xx. As do próprio CPU-Z (Settings, About, °C/°F...) e,
// principalmente, TODOS os rótulos da tela principal ("Device", "System", "Battery", "Model",
// "Root Access"...) são literais no código, não recursos.
//
// Três camadas:
//  1) Rótulos/valores em código, traduzidos na hora de DESENHAR (único ponto de leitura):
//       iy.getView        -> cada `iget-object vX, vY, Lly;->a` (rótulo) e `->b` (valor) ganha uma
//                            chamada Translator.label/value logo depois. ly.a só é lido aqui e
//                            nunca entra em lógica (conferido), então não há risco de quebrar
//                            comparações. Traduzir no desenho (e não no construtor de ly) cobre
//                            também os valores atualizados ao vivo.
//       fi0.a(String)     -> título das abas (SoC/Device/System/Battery/Thermal/Sensors/About).
//  2) Recursos do próprio app (Settings, About, °C/°F): patch separado "Translate settings screens"
//     (CPUZTranslateResourcesPatch.kt), que pode ser desmarcado sem afetar este.
//  3) Idioma forçado (opcional): LocaleSupport.apply no início do onCreate das 3 Activities, para
//     os recursos seguirem o idioma escolhido mesmo que o celular esteja em outro.
//
// Sem a opção (padrão "auto") nada é forçado: segue o idioma do celular e a camada 3 nem é injetada.
//
// Pontos de injeção verificados no dex: nenhum `iget` alvo é destino de desvio, registradores < 16.
// ============================================================================

private const val TRANSLATOR = "Lapp/morphe/extension/cpuz/Translator;"
private const val LOCALE_SUPPORT = "Lapp/morphe/extension/cpuz/LocaleSupport;"
private const val ROW_CLASS = "Lly;"

private object ConfiguredLanguageFingerprint : Fingerprint(
    definingClass = TRANSLATOR,
    name = "configuredLanguage",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

private object RowAdapterGetViewFingerprint : Fingerprint(
    definingClass = "Liy;",
    name = "getView",
    returnType = "Landroid/view/View;",
    parameters = listOf("I", "Landroid/view/View;", "Landroid/view/ViewGroup;"),
)

private object TabTitleFingerprint : Fingerprint(
    definingClass = "Lfi0;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

private fun activityOnCreate(activityClass: String) = Fingerprint(
    definingClass = activityClass,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private val mainOnCreateFingerprint = activityOnCreate(CPUZ_MAIN_ACTIVITY)
private val settingOnCreateFingerprint = activityOnCreate("Lcom/cpuid/cpu_z/SettingActivity;")
private val oglOnCreateFingerprint = activityOnCreate("Lcom/cpuid/cpu_z/OGLActivity;")

@Suppress("unused")
val cpuzTranslatePatch = bytecodePatch(
    name = "Translate interface",
    description = "Shows labels like Device, System, Battery and Model in your language instead of English, and translates its tabs. Follows the phone language; set the option to force one.",
    default = true,
) {
    compatibleWith(CPUZCompatibility.CPUZ)
    extendWith("extensions/extension.mpe")

    val language by stringOption(
        key = "language",
        default = "auto",
        title = "Language",
        description = "\"auto\" follows the phone language. Or force one of: " +
            CPUZ_LANGUAGE_TAGS.joinToString(", ") + ".",
        required = true,
    ) { value ->
        val tag = value?.trim()?.replace('_', '-') ?: return@stringOption false
        tag.equals("auto", ignoreCase = true) || CPUZ_LANGUAGE_TAGS.any { it.equals(tag, ignoreCase = true) }
    }

    execute {
        // 1) Row labels and values: translate right after they are read from the row object.
        val getView = RowAdapterGetViewFingerprint.method
        val hits = getView.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
            if (instruction.opcode != Opcode.IGET_OBJECT) return@mapIndexedNotNull null
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                ?: return@mapIndexedNotNull null
            if (field.definingClass != ROW_CLASS || (field.name != "a" && field.name != "b")) {
                return@mapIndexedNotNull null
            }
            Triple(index, (instruction as OneRegisterInstruction).registerA, field.name)
        }

        if (hits.none { it.third == "a" } || hits.none { it.third == "b" }) {
            throw PatchException("CPU-Z: row label/value reads not found in the list adapter (unsupported version)")
        }

        // Back to front so earlier indexes stay valid while inserting.
        for ((index, register, fieldName) in hits.sortedByDescending { it.first }) {
            if (register > 15) throw PatchException("CPU-Z: register v$register out of range for invoke-static")
            val method = if (fieldName == "a") "label" else "value"
            getView.addInstructions(
                index + 1,
                """
                    invoke-static {v$register}, $TRANSLATOR->$method(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }

        // 2) Tab titles. p1 is the title; overwriting a parameter register needs no extra register.
        TabTitleFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $TRANSLATOR->label(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """,
        )

        // 3) Forced language (optional).
        val requested = (language ?: "auto").trim().replace('_', '-')
        if (!requested.equals("auto", ignoreCase = true)) {
            val tag = CPUZ_LANGUAGE_TAGS.first { it.equals(requested, ignoreCase = true) }

            ConfiguredLanguageFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "$tag"
                    return-object v0
                """,
            )

            listOf(mainOnCreateFingerprint, settingOnCreateFingerprint, oglOnCreateFingerprint).forEach {
                it.method.addInstructions(0, "invoke-static {p0}, $LOCALE_SUPPORT->apply(Landroid/app/Activity;)V")
            }
        }
    }
}
