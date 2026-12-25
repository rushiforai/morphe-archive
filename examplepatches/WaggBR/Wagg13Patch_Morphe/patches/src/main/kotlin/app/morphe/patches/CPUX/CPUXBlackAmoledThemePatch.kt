package app.morphe.patches.cpux

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ============================================================================
// VERSÃO SUPORTADA: 4.1.8 (versionCode 418).
//
// Adiciona "Black AMOLED" à seleção de tema do app (Definições > Tema), ao lado
// de Light / Dark / System Default. O valor gravado é "b":
//  - SettingsActivity$a.onSharedPreferenceChanged: "b" é convertido para "d" só
//    no switch de modo noturno (UiModeManager / AppCompatDelegate); o valor "b"
//    permanece gravado em pref_theme.
//  - x8.e case 6: fluxo de tema no boot (API < 31) também vê "b" como "d".
//  - androidx.fragment.app.x.onCreate: extensão aplica o estilo
//    Theme.CPUX_new.BlackAmoled (views XML) somente quando "b" está ativo.
//  - ni7.a / ni7.b (Theme composables): extensão troca o ColorScheme escuro
//    (Lyu0, Material 3) por preto absoluto só quando "b" está ativo.
//  - "Dark" e "Light" não mudam.
// ============================================================================

private const val EXTENSION = "Lapp/morphe/extension/cpux/AmoledTheme;"
private const val COLOR_SCHEME = "Lyu0;"

private object FragmentActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Landroidx/fragment/app/x;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object ThemePickerFingerprint : Fingerprint(
    definingClass = "Lcom/abs/cpu_z_advance/activity/SettingsActivity\$a;",
    name = "onSharedPreferenceChanged",
    returnType = "V",
    parameters = listOf("Landroid/content/SharedPreferences;", "Ljava/lang/String;"),
    filters = listOf(
        string("pref_theme"),
        methodCall(definingClass = "Lji4;", name = "B"),
    ),
)

private object StartupThemeFlowFingerprint : Fingerprint(
    definingClass = "Lx8;",
    name = "e",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lg71;"),
    filters = listOf(
        fieldAccess(definingClass = "Lji1;", name = "h", opcode = Opcode.SGET_OBJECT),
        string("s"),
    ),
)

private object AppThemeComposableAFingerprint : Fingerprint(
    definingClass = "Lni7;",
    name = "a",
    returnType = "V",
    parameters = listOf("Z", "Lbz0;", "Li01;", "I"),
    filters = listOf(methodCall(definingClass = "Lyi4;", name = "b")),
)

private object AppThemeComposableBFingerprint : Fingerprint(
    definingClass = "Lni7;",
    name = "b",
    returnType = "V",
    parameters = listOf("Z", "Lbz0;", "Li01;", "I"),
    filters = listOf(methodCall(definingClass = "Lyi4;", name = "b")),
)

@Suppress("unused")
val cpuXBlackAmoledThemePatch = bytecodePatch(
    name = "Black AMOLED theme",
    description = "Adds a \"Black AMOLED\" option to Settings > Theme: pure black backgrounds " +
        "and near-black cards on every screen, while Light and Dark stay unchanged.",
    default = true,
) {
    dependsOn(cpuxDisableLicenseCheckPatch, cpuXBlackAmoledResourcesPatch)
    compatibleWith(CPUXCompatibility.CPUX)
    extendWith("extensions/extension.mpe")

    execute {
        // 1) Estilo XML antes de qualquer view ser inflada ------------------------------------
        val fragmentActivityOnCreate = FragmentActivityOnCreateFingerprint.method
        if (fragmentActivityOnCreate.getInstruction(0).opcode != Opcode.INVOKE_SUPER) {
            throw PatchException("CPU X: androidx.fragment.app.x.onCreate não começa com invoke-super")
        }
        fragmentActivityOnCreate.addInstructions(
            0,
            "invoke-static {p0}, $EXTENSION->applyActivityTheme(Landroid/app/Activity;)V",
        )

        // 2) Seletor de tema: "b" entra no modo noturno como "d" + recria ao trocar ---------
        val themePicker = ThemePickerFingerprint.match()
        val hashIndex = themePicker.method.implementation!!.instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                ((instruction as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Ljava/lang/String;" && ref.name == "hashCode"
                } == true
        }
        if (hashIndex < 0) {
            throw PatchException("CPU X: String.hashCode() não encontrado em onSharedPreferenceChanged")
        }
        themePicker.method.addInstructionsWithLabels(
            hashIndex,
            """
                const-string v5, "b"
                invoke-virtual {v0, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v5
                if-eqz v5, :not_black
                const-string v0, "d"
            """.trimIndent(),
            ExternalLabel("not_black", themePicker.method.getInstruction(hashIndex)),
        )

        val prefLanguageIndex = themePicker.method.implementation!!.instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.CONST_STRING &&
                ((instruction as ReferenceInstruction).reference as? StringReference)?.string == "pref_language"
        }
        if (prefLanguageIndex < 0) {
            throw PatchException("CPU X: const-string pref_language não encontrado em onSharedPreferenceChanged")
        }
        themePicker.method.addInstructions(
            prefLanguageIndex + 1,
            """
                invoke-virtual {p0}, Landroidx/fragment/app/s;->requireContext()Landroid/content/Context;
                move-result-object v7
                invoke-static {v7}, $EXTENSION->onThemeChanged(Landroid/content/Context;)V
            """.trimIndent(),
        )

        // 3) Boot < API 31: o fluxo da preferência de tema traduz "b" para "d" ---------------
        val themeFlow = StartupThemeFlowFingerprint.match()
        val defaultStringIndex = themeFlow.instructionMatches.last().index
        val emitIndex = (defaultStringIndex + 1 until defaultStringIndex + 8).firstOrNull { index ->
            val instruction = themeFlow.method.getInstruction(index)
            instruction.opcode == Opcode.IPUT &&
                ((instruction as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                    ref.definingClass == "Lii1;" && ref.name == "b"
                } == true
        } ?: throw PatchException("CPU X: ponto de emissão do fluxo de tema não encontrado")
        // O :cond_7 aponta para o iput; injetar logo depois dele (fall-through).
        themeFlow.method.addInstructions(
            emitIndex + 1,
            """
                invoke-static {p0}, $EXTENSION->startupTheme(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p0
            """.trimIndent(),
        )

        // 4) Compose: ColorScheme AMOLED antes de MaterialTheme(...) em ambos os temas -------
        listOf(AppThemeComposableAFingerprint, AppThemeComposableBFingerprint).forEach { fingerprint ->
            val match = fingerprint.match()
            val materialThemeIndex = match.instructionMatches.single().index
            val call = match.method.getInstruction(materialThemeIndex) as RegisterRangeInstruction
            val schemeRegister = call.startRegister
            val ref = (call as ReferenceInstruction).reference as MethodReference
            if (ref.definingClass != "Lyi4;" || ref.name != "b" || schemeRegister > 15) {
                throw PatchException("CPU X: chamada MaterialTheme inesperada em ${match.method.name}")
            }
            match.method.addInstructions(
                materialThemeIndex,
                """
                    invoke-static {v$schemeRegister, p0}, $EXTENSION->applyScheme(Ljava/lang/Object;Z)Ljava/lang/Object;
                    move-result-object v$schemeRegister
                    check-cast v$schemeRegister, $COLOR_SCHEME
                """.trimIndent(),
            )
        }
    }
}
