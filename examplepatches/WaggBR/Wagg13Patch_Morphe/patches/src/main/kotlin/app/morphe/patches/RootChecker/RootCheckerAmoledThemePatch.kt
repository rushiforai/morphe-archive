package app.morphe.patches.rootchecker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 6.5.13 (versionCode 212), NÃO TESTADO em aparelho.
//
// O app já tem um tema escuro ("Dark Theme", preferência prefCBKeyDarkThemePaid), mas ele é um cinza
// médio (#79797a) com texto claro, e só liga com o Bundle comprado (Unlock premium resolve isso).
// Quem aplica o tema:
//   - fundos e listas: o código pinta com cores de recurso. windowBackgroundDark (9 classes: NewView,
//     MainActivity, z22, pf0, GlobalRootStatsViewv2, ...) e cardview_dark_background (lista do Settings).
//     Nenhum XML as usa, então trocar o valor só afeta o tema escuro.
//   - barra, abas e popup: colorPrimaryInverse; barra de status: colorPrimaryDarkInverse.
//   - textos: atributos ?android:textColor*Inverse, que o tema escuro já mapeia para branco/cinza claro.
//
// Trocar as quatro cores por #000000 deixa tudo preto, mas o custom.Theme.Dark foi desenhado para fundo
// cinza e tem itens que somem no preto:
//   colorAccent = preto (indicador das abas)          -> azul da marca (colorPrimary)
//   colorControlNormal = preto (caixas desmarcadas)    -> cinza claro (textColorSecondary)
//   colorControlHighlight = colorPrimaryInverse (ripple) -> branco translúcido
//   android:textColorPrimary = preto (diálogos, listas)  -> branco
//   android:textColorSecondary = #58585a                 -> cinza claro (grey500)
//   android:windowBackground = cinza do AppCompat        -> preto (bordas, teclado, transições)
// No Settings (custom.Theme.Settings.Dark/Green) colorAccent era colorPrimaryDarkInverse, que agora é
// preto: vira colorPrimary também.
//
// Padrão ligado: i91.static() lê getBoolean(chave, false). O patch troca o padrão para true e a
// preferência também (defaultValue). Quem desligar no Settings volta ao tema claro.
// Limite: a janela de lançamento (custom.Theme.Launcher, launch_screen) continua clara; ela é anterior
// ao setTheme em código e não dá para condicioná-la à preferência por recurso.
// ============================================================================

private const val BLACK = "#ff000000"
private const val DARK_THEME_PREF_KEY = "@string/prefCBKeyDarkThemePaid"

private val BLACK_COLORS = listOf(
    "windowBackgroundDark",
    "cardview_dark_background",
    "colorPrimaryInverse",
    "colorPrimaryDarkInverse",
)

// Itens a trocar/inserir em cada estilo escuro (nome do item -> valor).
private val DARK_STYLE_ITEMS = mapOf(
    "custom.Theme.Dark" to linkedMapOf(
        "android:windowBackground" to "@color/black",
        "android:textColorPrimary" to "@color/white",
        "android:textColorSecondary" to "@color/grey500",
        "colorAccent" to "@color/colorPrimary",
        "colorControlNormal" to "@color/textColorSecondary",
        "colorControlHighlight" to "#33ffffff",
    ),
    "custom.Theme.Settings.Dark" to linkedMapOf("colorAccent" to "@color/colorPrimary"),
    "custom.Theme.Settings.Green" to linkedMapOf("colorAccent" to "@color/colorPrimary"),
)

private fun Document.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

private fun Element.setStyleItem(doc: Document, itemName: String, value: String) {
    val existing = (0 until childNodes.length).map { childNodes.item(it) }
        .filterIsInstance<Element>()
        .firstOrNull { it.tagName == "item" && it.getAttribute("name") == itemName }
    if (existing != null) {
        existing.textContent = value
    } else {
        appendChild(doc.createElement("item").apply {
            setAttribute("name", itemName)
            textContent = value
        })
    }
}

internal val rootCheckerAmoledResourcePatch = resourcePatch {
    execute {
        document("res/values/colors.xml").use { doc ->
            val colors = doc.elements("color").associateBy { it.getAttribute("name") }
            BLACK_COLORS.forEach { name ->
                (colors[name] ?: throw PatchException("Root Checker: cor $name não encontrada em colors.xml"))
                    .textContent = BLACK
            }
            listOf("black", "white", "grey500", "colorPrimary", "textColorSecondary").forEach {
                if (it !in colors) throw PatchException("Root Checker: cor $it não encontrada em colors.xml")
            }
        }

        document("res/values/styles.xml").use { doc ->
            val styles = doc.elements("style").associateBy { it.getAttribute("name") }
            DARK_STYLE_ITEMS.forEach { (style, items) ->
                val element = styles[style] ?: throw PatchException("Root Checker: estilo $style não encontrado")
                items.forEach { (item, value) -> element.setStyleItem(doc, item, value) }
            }
        }

        document("res/xml/preferences.xml").use { doc ->
            val dark = doc.elements("CheckBoxPreference").firstOrNull {
                it.getAttribute("android:key") == DARK_THEME_PREF_KEY
            } ?: throw PatchException("Root Checker: CheckBoxPreference prefCBKeyDarkThemePaid não encontrada")
            dark.setAttribute("android:defaultValue", "true")
            dark.setAttribute("android:summary", "Pure black background for OLED screens")
        }
    }
}

/** Li91;->static()Z: "tema escuro ligado?". Âncora: a chave da preferência (o R8 não troca literais). */
private object DarkThemeEnabledFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("settingsDarkThemePaid"),
)

@Suppress("unused")
val rootCheckerAmoledThemePatch = bytecodePatch(
    name = "AMOLED theme",
    description = "Turns the Dark Theme into pure black for OLED screens (backgrounds, toolbar, tabs, status bar and settings) and enables it by default. You can still switch it off in Settings.",
    default = true,
) {
    compatibleWith(RootCheckerCompatibility.ROOT_CHECKER)

    // O tema escuro só existe com o Bundle (isBundleLoaded).
    dependsOn(rootCheckerUnlockPremiumPatch, rootCheckerAmoledResourcePatch)

    execute {
        val method = DarkThemeEnabledFingerprint.method
        val instructions = method.instructions.toList()

        // ... getBoolean(chave, v1) ; move-result v0 ; if-eqz v0, :false ...  (v1 == false, e o
        // `return v1` do caminho "desligado" depende disso)
        val get = instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_INTERFACE &&
                ((it as ReferenceInstruction).reference as? MethodReference)?.name == "getBoolean"
        }
        if (get < 1 ||
            instructions.getOrNull(get + 1)?.opcode != Opcode.MOVE_RESULT ||
            instructions.getOrNull(get + 2)?.opcode != Opcode.IF_EQZ
        ) {
            throw PatchException("Root Checker: padrão getBoolean/move-result/if-eqz não encontrado em static()")
        }

        // Do maior índice para o menor (patcher-notes §3.5). Os dois pontos são fall-through.
        method.addInstructions(get + 2, "const/4 v1, 0x0")
        method.addInstructions(get, "const/4 v1, 0x1")
    }
}
