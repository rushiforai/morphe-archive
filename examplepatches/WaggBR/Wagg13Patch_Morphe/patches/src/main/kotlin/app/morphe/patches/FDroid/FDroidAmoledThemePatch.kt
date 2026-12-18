package app.morphe.patches.fdroid

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ============================================================================
// VERSÃO SUPORTADA: 2.0.3 (versionCode 2000053).
// STATUS: escrito e conferido contra o smali; NÃO compilado e NÃO testado em aparelho.
//
// Como o tema funciona no app (Compose):
//  - A preferência "theme" guarda "light" | "dark" | "followSystem" (SettingsConstants).
//  - UiUtilsKt.applyNewTheme(String) vira AppCompatDelegate.setDefaultNightMode (boot e a cada troca).
//  - ThemeKt.FDroidContent(darkTheme, dynamicColor, ...) escolhe o ColorScheme e chama MaterialTheme.
//  - O seletor da tela de Configurações usa uma lista de valores e uma lambda de rótulos.
//
// O patch acrescenta o valor "black" sem mexer em nenhum outro lugar:
//  1) lista de valores do seletor ........ "black" entre "dark" e "followSystem"
//  2) lambda de rótulos ................... "black" -> texto (sem recurso novo; ver AmoledTheme.label)
//  3) applyNewTheme ....................... "black" chega ao AppCompat como "dark"
//  4) FDroidContent ....................... ColorScheme escuro -> versão AMOLED, antes do MaterialTheme
//  5) App.onCreate ........................ callbacks de Activity (fundo da janela preto)
// ============================================================================

private const val EXTENSION = "Lapp/morphe/extension/fdroid/AmoledTheme;"
private const val MATERIAL_THEME = "Landroidx/compose/material3/MaterialThemeKt;"
private const val ANNOTATED_STRING = "Landroidx/compose/ui/text/AnnotatedString;"

private fun MutableMethod.stringAt(index: Int): Pair<Int, String>? {
    val instruction = implementation!!.instructions[index]
    if (instruction.opcode != Opcode.CONST_STRING) return null
    val text = ((instruction as ReferenceInstruction).reference as StringReference).string
    return (instruction as OneRegisterInstruction).registerA to text
}

private fun MutableMethod.methodRef(index: Int): MethodReference? =
    (implementation!!.instructions[index] as? ReferenceInstruction)?.reference as? MethodReference

@Suppress("unused")
val fdroidAmoledThemePatch = bytecodePatch(
    name = "AMOLED theme",
    description = "Adds a \"Black (AMOLED)\" option to the Theme setting: pure black backgrounds " +
        "on every screen, with slightly lifted cards, bars and dialogs so layers stay readable. " +
        "Works with Material You colors. Pick it in Settings > Theme.",
    default = true,
) {
    compatibleWith(FDroidCompatibility.FDROID)

    extendWith("extensions/extension.mpe")

    execute {
        // 1) Lista de valores do seletor de tema -----------------------------------------------
        ThemeOptionsFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val array = instructions.indexOfFirst { it.opcode == Opcode.FILLED_NEW_ARRAY }
            if (array < 0) throw PatchException("F-Droid: filled-new-array do seletor de tema não encontrado")

            val regs = instructions[array] as FiveRegisterInstruction
            if (regs.registerCount != 3) {
                throw PatchException("F-Droid: lista de temas tem ${regs.registerCount} valores (esperado 3)")
            }

            // As três const-string logo antes devem ser light/dark/followSystem, na ordem em que
            // entram no array: {light, dark, followSystem}.
            val byRegister = (maxOf(0, array - 6) until array)
                .mapNotNull { stringAt(it) }
                .toMap()
            val order = listOf(regs.registerC, regs.registerD, regs.registerE).map { byRegister[it] }
            if (order != listOf("light", "dark", "followSystem")) {
                throw PatchException("F-Droid: ordem inesperada da lista de temas: $order")
            }

            // v7 está morto aqui: a próxima escrita é o move-result-object v7 do getLambda() e
            // nada lê v7 entre o array e essa escrita. Confere a forma exata do trecho.
            val tail = (1..5).map { instructions[array + it] }
            val tailOk = tail.map { it.opcode } == listOf(
                Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT,
                Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
            ) && (tail[4] as OneRegisterInstruction).registerA == FREE_REGISTER
            if (!tailOk) throw PatchException("F-Droid: trecho após a lista de temas mudou; revisar v$FREE_REGISTER")

            // Troca primeiro (não muda índices) e só depois insere a const-string.
            replaceInstruction(
                array,
                "filled-new-array {v${regs.registerC}, v${regs.registerD}, v$FREE_REGISTER, v${regs.registerE}}, [Ljava/lang/String;",
            )
            addInstructions(array, "const-string v$FREE_REGISTER, \"black\"")
        }

        // 2) Rótulo da opção --------------------------------------------------------------------
        ThemeLabelFingerprint.method.apply {
            val instructions = implementation!!.instructions

            // Ponto de injeção: o hashCode() do valor, logo depois do new-instance AnnotatedString
            // (fall-through; não é alvo de branch).
            val hash = instructions.indices.firstOrNull { methodRef(it)?.name == "hashCode" } ?: -1
            if (hash < 0) throw PatchException("F-Droid: hashCode() não encontrado na lambda de rótulos")

            // Ponto de junção: o getClass() de p0 que precede o construtor do AnnotatedString
            // (getClass, const/4, const/4, invoke-direct). É onde o texto já está em p0.
            val init = instructions.indices.firstOrNull {
                val ref = methodRef(it)
                instructions[it].opcode == Opcode.INVOKE_DIRECT &&
                    ref?.definingClass == ANNOTATED_STRING && ref.name == "<init>"
            } ?: -1
            if (init < 3) throw PatchException("F-Droid: construtor de AnnotatedString não encontrado")
            val join = init - 3
            if (methodRef(join)?.name != "getClass") {
                throw PatchException("F-Droid: junção inesperada na lambda de rótulos (índice $join)")
            }

            addInstructionsWithLabels(
                hash,
                """
                    const-string v0, "black"
                    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :not_black
                    invoke-static {p0}, $EXTENSION->label(Landroid/content/res/Resources;)Ljava/lang/String;
                    move-result-object p0
                    goto :label_ready
                """,
                ExternalLabel("not_black", getInstruction(hash)),
                ExternalLabel("label_ready", getInstruction(join)),
            )
        }

        // 3) applyNewTheme: "black" chega ao AppCompat como "dark" -----------------------------
        ApplyNewThemeFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $EXTENSION->onThemeChanged(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p0
            """,
        )

        // 4) FDroidContent: ColorScheme AMOLED logo antes de MaterialTheme(colorScheme, ...) ----
        FDroidContentFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val calls = instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    ((instruction as ReferenceInstruction).reference as? MethodReference)
                        ?.let { it.definingClass == MATERIAL_THEME && it.name == "MaterialTheme" } == true
            }
            if (calls.size != 1) throw PatchException("F-Droid: esperado 1 MaterialTheme(...) em FDroidContent, achei ${calls.size}")

            val (index, call) = calls.single()
            val scheme = (call as RegisterRangeInstruction).startRegister
            // p0 = darkTheme (parâmetro 0). Só trocamos o esquema quando ele é o escuro.
            addInstructions(
                index,
                """
                    invoke-static {v$scheme, p0}, $EXTENSION->applyScheme(Ljava/lang/Object;Z)Ljava/lang/Object;
                    move-result-object v$scheme
                    check-cast v$scheme, Landroidx/compose/material3/ColorScheme;
                """,
            )
        }

        // 5) App.onCreate: acompanha Activities (fundo da janela preto, recriação ao trocar) ----
        AppOnCreateFingerprint.method.apply {
            if (implementation!!.instructions[0].opcode != Opcode.INVOKE_SUPER) {
                throw PatchException("F-Droid: App.onCreate não começa com invoke-super")
            }
            addInstructions(1, "invoke-static {p0}, $EXTENSION->init(Landroid/app/Application;)V")
        }
    }
}

// Registrador morto no ponto do filled-new-array do seletor de tema (conferido no smali 2.0.3).
private const val FREE_REGISTER = 7
