package app.morphe.patches.zarchiver

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 1.0.10 (versionCode 101035), NÃO TESTADO em aparelho.
//
// O ZArchiver já tem o tema Black (AppTheme.Dark.Amoled), mas ele só é preto na lista de arquivos
// (backgroundColorFileList = #000000). Todo o resto do tema usa duas cores cinza #202020:
//   - background_windows_amoled          -> fundo de janela (telas de Configurações, Sobre, editor,
//                                           visualizador), diálogos, menus popup, bottom sheet
//                                           (android:colorBackground / colorBackgroundFloating)
//   - ab_background_material_dark_amoled -> barra de ações e barra de status
// Os 21 estilos do Black (base, Dynamic e 19 acentos) herdam dessas duas cores, e não há cinza fixo no
// smali nem em layouts/drawables (conferido), então trocar as duas cores para #000000 deixa TODAS as telas
// em preto puro.
//
// Também:
//   - o manifest declara @style/AppTheme.Dark no <application> e em 5 activities (ZArchiver, SettingsDlg, AboutDlg, InstallApkDlg, ZSelectFile). As telas que chamam
//     setTheme(s0.b.c()) trocam depois, mas a janela inicial (antes do setTheme) e a InstallApkDlg
//     (que nunca chama setTheme) ficariam cinza. Apontamos todas para AppTheme.Dark.Amoled.
//   - torna o Black o tema PADRÃO: em s0.b.m o valor de "iTheme" é lido com Lb/d;->i0(I, String)
//     (parseInt com valor padrão no 1º argumento, hoje o registrador v6 = 0 = Dark). Sem preferência
//     salva (instalação nova), passamos a usar 3 = Black. Quem já escolheu um tema à mão continua com ele.
//
// v13 é livre nesse ponto: logo depois do i0 ele é reescrito (const/4 v13, 0x6) antes de qualquer leitura.
// Depende de "Unlock themes": sem ele o app descarta qualquer tema que não seja E Ink.
//
// Efeito colateral aceito: diálogos, menus e bottom sheets ficam pretos sobre preto (sem o contraste do
// cinza), e o tema Dark comum continua cinza. As cores são compartilhadas, então só o Black muda.
// ============================================================================

private const val BLACK_THEME_VALUE = "3"
private const val THEME_PREFERENCE_KEY = "iTheme"
private const val PARSE_INT_WITH_DEFAULT = "Lb/d;->i0(ILjava/lang/String;)I"
private const val PURE_BLACK = "#ff000000"
private const val DARK_MANIFEST_THEME = "@style/AppTheme.Dark"
private const val AMOLED_MANIFEST_THEME = "@style/AppTheme.Dark.Amoled"
private val GRAY_AMOLED_COLORS = setOf("background_windows_amoled", "ab_background_material_dark_amoled")

/** Troca os dois cinzas #202020 do tema Black por preto puro (janelas, diálogos, menus, barra de ações e de status). */
private val zarchiverPureBlackSurfacesResourcePatch = resourcePatch {
    execute {
        document("res/values/colors.xml").use { doc ->
            val colors = doc.getElementsByTagName("color")
            val updated = (0 until colors.length)
                .map { colors.item(it) as Element }
                .filter { it.getAttribute("name") in GRAY_AMOLED_COLORS }
                .onEach { it.textContent = PURE_BLACK }
            if (updated.size != GRAY_AMOLED_COLORS.size) {
                throw PatchException("ZArchiver: cores do tema Black não encontradas em colors.xml (versão diferente da 1.0.10?)")
            }
        }

        document("AndroidManifest.xml").use { doc ->
            for (tag in listOf("application", "activity")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val element = nodes.item(i) as Element
                    if (element.getAttribute("android:theme") == DARK_MANIFEST_THEME) {
                        element.setAttribute("android:theme", AMOLED_MANIFEST_THEME)
                    }
                }
            }
        }
    }
}

/** A caixa de escolha de tema mostra "Black" como selecionado quando nada foi salvo. */
private val zarchiverBlackDefaultResourcePatch = resourcePatch {
    execute {
        for (directory in listOf("xml", "xml-v33")) {
            document("res/$directory/pref_gui.xml").use { doc ->
                val all = doc.getElementsByTagName("*")
                val preference = (0 until all.length)
                    .map { all.item(it) as Element }
                    .firstOrNull { it.getAttribute("android:key") == THEME_PREFERENCE_KEY }
                    ?: throw PatchException("ZArchiver: preferência '$THEME_PREFERENCE_KEY' não encontrada em $directory/pref_gui.xml")
                preference.setAttribute("android:defaultValue", BLACK_THEME_VALUE)
            }
        }
    }
}

private fun themeParseCallIndex(method: MutableMethod): Int {
    val instructions = method.instructions.toList()
    val keyIndex = instructions.indexOfFirst {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as? StringReference)?.string == THEME_PREFERENCE_KEY
    }
    if (keyIndex < 0) throw PatchException("ZArchiver: string '$THEME_PREFERENCE_KEY' não encontrada em s0.b.m (versão diferente da 1.0.10?)")
    return (keyIndex + 1 until minOf(keyIndex + 6, instructions.size)).firstOrNull {
        val instruction = instructions[it]
        instruction.opcode == Opcode.INVOKE_STATIC &&
            ((instruction as ReferenceInstruction).reference as? MethodReference)
                ?.let { ref -> "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" } == PARSE_INT_WITH_DEFAULT
    } ?: throw PatchException("ZArchiver: chamada $PARSE_INT_WITH_DEFAULT não encontrada logo após '$THEME_PREFERENCE_KEY'")
}

@Suppress("unused")
val zarchiverAmoledThemeExtendedPatch = bytecodePatch(
    name = "AMOLED theme Extended",
    description = "Makes the Black theme truly black on every screen (settings, about, editor, dialogs, " +
        "menus, toolbar and status bar) and the default on a fresh install. A theme you already picked is kept.",
    default = true,
) {
    compatibleWith(ZArchiverCompatibility.ZARCHIVER)
    dependsOn(zarchiverUnlockThemesPatch, zarchiverBlackDefaultResourcePatch, zarchiverPureBlackSurfacesResourcePatch)

    execute {
        val load = ThemeLoadFingerprint.method
        val call = themeParseCallIndex(load)
        // Primeiro troca o argumento (v6 -> v13), depois insere o valor: assim o índice não se desloca.
        load.replaceInstruction(call, "invoke-static {v13, v8}, $PARSE_INT_WITH_DEFAULT")
        load.addInstructions(call, "const/4 v13, $BLACK_THEME_VALUE")
    }
}
