package app.morphe.patches.speedtest

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import java.io.File

// ============================================================================
// VERSÃO SUPORTADA: 7.1.6 (versionCode 267026), NÃO TESTADO em aparelho.
//
// O Speedtest não tem tema claro: toda a interface é construída sobre uma paleta azul-marinho
// (#0b0c1b de fundo, #26273b em cartões e listas, #373951 em divisores) definida em
// res/values/colors.xml, e o tema base (ThemeImpl) herda de DayNight sem nenhuma lógica de modo
// noturno no código. Por isso o AMOLED é só de recursos:
//   - fundos (janela, splash, barra de navegação, popups)      -> #000000
//   - cartões, listas e painéis                                 -> #121214 (cinza quase preto)
//   - divisores, bordas e fundos elevados                       -> #2a2a30
//   - fundo translúcido de diálogos (#c40b0c1b)                  -> #c4000000
// Os cartões ficam um degrau acima do preto de propósito: sem isso as listas somem no fundo.
//
// Algumas cores aparecem também escritas direto em alguns drawables e layouts (cartões
// "downdetector", pesquisa, pesquisa de satisfação, campos de login); eles são trocados pela
// mesma tabela. O smali só lê essas cores pelo ID de recurso (herdam os valores novos) e não tem
// nenhum literal ARGB da paleta (conferido), então não há patch de bytecode.
// ============================================================================

private const val BLACK = "#ff000000"
private const val SURFACE = "#ff121214"
private const val RAISED = "#ff1b1b20"
private const val LINE = "#ff2a2a30"

/** Cores nomeadas de res/values/colors.xml -> valor AMOLED. */
private val AMOLED_COLORS = mapOf(
    // Fundos
    "ookla_black_blue" to BLACK,
    "colorPrimaryDark" to BLACK,
    "ookla_navy" to BLACK,
    "dialogs_background_color" to "#c4000000",
    // Cartões, listas e painéis
    "ookla_light_navy" to SURFACE,
    "ookla_dark_blue" to SURFACE,
    "ookla_dark_navy" to SURFACE,
    "ookla_midnight_navy" to SURFACE,
    "ookla_server_list_background" to SURFACE,
    // Superfícies elevadas
    "dialog_background" to RAISED,
    "premium_products_section_bg_color" to RAISED,
    // Divisores e bordas
    "ookla_darker_grey" to LINE,
    "ookla_light_navy_1" to LINE,
    "side_menu_result_detail_divider" to LINE,
)

/** Mesmos tons, quando escritos como #RRGGBB direto em drawables e layouts. */
private val AMOLED_LITERALS = mapOf(
    "0b0c1b" to "000000",
    "1a1b2e" to "000000",
    "26273b" to "121214",
    "26263b" to "121214",
    "373950" to "2a2a30",
    "373951" to "2a2a30",
)

private val LITERAL_REGEX = Regex(
    "(#(?:[0-9a-fA-F]{2})?)(${AMOLED_LITERALS.keys.joinToString("|")})\\b",
    RegexOption.IGNORE_CASE,
)

@Suppress("unused")
val speedtestAmoledThemePatch = resourcePatch(
    name = "Speedtest Black AMOLED theme",
    description = "Replaces the navy background and card colors with pure black and near-black, " +
        "so the whole app is AMOLED friendly.",
    default = true,
) {
    compatibleWith(SpeedtestCompatibility.SPEEDTEST)

    execute {
        // 1. Cores nomeadas
        document("res/values/colors.xml").use { doc ->
            val colors = doc.getElementsByTagName("color")
            val found = mutableSetOf<String>()
            for (i in 0 until colors.length) {
                val node = colors.item(i) as Element
                val name = node.getAttribute("name")
                AMOLED_COLORS[name]?.let {
                    node.textContent = it
                    found += name
                }
            }
            val missing = AMOLED_COLORS.keys - found
            if (missing.isNotEmpty()) {
                throw PatchException("Speedtest: cores não encontradas em colors.xml (versão diferente da 7.1.6?): $missing")
            }
        }

        // 2. Cores escritas direto em drawables e layouts
        decode("res/**")
        val resDir = get("res")
        resDir.listFiles { dir -> dir.isDirectory && (dir.name.startsWith("drawable") || dir.name.startsWith("layout")) }
            ?.forEach { dir -> dir.walkTopDown().filter(File::isFile).filter { it.extension == "xml" }.forEach { file ->
                val text = file.readText()
                val replaced = LITERAL_REGEX.replace(text) { match ->
                    match.groupValues[1] + AMOLED_LITERALS.getValue(match.groupValues[2].lowercase())
                }
                if (replaced != text) file.writeText(replaced)
            } }
    }
}
