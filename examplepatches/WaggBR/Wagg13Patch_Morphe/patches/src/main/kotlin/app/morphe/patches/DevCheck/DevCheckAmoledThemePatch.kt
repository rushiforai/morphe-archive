/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.devcheck

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.devcheck.misc.pairip.restoreVirtualizedMethodsPatch
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 6.68 (versionCode 668), testado no Moto G6 Play (2026-12-10):
// abre normal com o tema preto aplicado (via restoreVirtualizedMethodsPatch).
//
// O tema escuro do DevCheck (AppThemeDark{Aqua,Blue,Custom,Green,Grey,Indigo,Orange,Pink,Red,Yellow}
// e AppThemeMaterial3Dark) não usa nenhum cinza literal: conferido em todo o res/ binário e no dex,
// não existe #17181b, #2a2b2e, #202124, #1d1c1c nem #333333 fora de colors.xml. Os cinzas entram no
// tema só por estes recursos de cor do próprio app (valores originais na 6.68):
//   secondary_background_dark  #17181b  cards e superfícies
//   tertiary_background_dark   #2a2b2e  superfícies elevadas
//   toolbar_dark               #202124  barra superior (drawable round_background_dark)
//   blackDark                  #1d1c1c  fundo do monitor de temperatura (tempmon_layout)
//   cardview_dark_background   #333333  padrão do CardView
//   app_background_dark        #000000  já era preto; reafirmado
// e, para o AppThemeMaterial3Dark, pelos tokens m3_sys_color_dark_* / m3_sys_color_dynamic_dark_*
// (Android 12+ usa a variante dynamic, em values-v31 e values-v34). design_dark_default_color_* e
// background_material_dark cobrem os temas Material Components/AppCompat dos diálogos.
// Só nomes "dark" são alterados, então o tema claro não muda.
//
// Limite conhecido: o APKM de referência chegou com o fim do resources.arsc corrompido, então a
// tabela de estilos não pôde ser lida. Nomes e valores das cores acima estão confirmados; o que não
// foi possível conferir é qual estilo usa qual cor. Por isso as cores do app são OBRIGATÓRIAS
// (PatchException se faltar alguma) e as do Material são opcionais (só se existirem).
// ============================================================================

private const val BLACK = "#FF000000"

// Cores do próprio DevCheck: precisam existir em res/values/colors.xml.
// Pares (preto puro, preto suave).
private val DEVCHECK_SURFACES = mapOf(
    "app_background_dark" to (BLACK to BLACK),
    "secondary_background_dark" to (BLACK to "#FF0C0C0D"),
    "tertiary_background_dark" to ("#FF0E0E10" to "#FF161618"),
    "toolbar_dark" to (BLACK to BLACK),
    "blackDark" to (BLACK to BLACK),
    "cardview_dark_background" to (BLACK to "#FF101011"),
)

// Tokens Material/AppCompat usados pelos temas escuros do Material 3, Material Components e
// diálogos. Opcionais: aplicados onde existirem, em qualquer qualificador de values*.
private val MATERIAL_SURFACES = mapOf(
    "m3_sys_color_dark_background" to (BLACK to BLACK),
    "m3_sys_color_dark_surface" to (BLACK to BLACK),
    "m3_sys_color_dark_surface_dim" to (BLACK to BLACK),
    "m3_sys_color_dark_surface_container_lowest" to (BLACK to BLACK),
    "m3_sys_color_dark_surface_container_low" to (BLACK to "#FF0A0A0B"),
    "m3_sys_color_dark_surface_container" to ("#FF0A0A0B" to "#FF0E0E10"),
    "m3_sys_color_dark_surface_container_high" to ("#FF141416" to "#FF141416"),
    "m3_sys_color_dark_surface_container_highest" to ("#FF1A1A1C" to "#FF1A1A1C"),
    "m3_sys_color_dark_surface_bright" to ("#FF1F1F21" to "#FF1F1F21"),
    "m3_sys_color_dynamic_dark_background" to (BLACK to BLACK),
    "m3_sys_color_dynamic_dark_surface" to (BLACK to BLACK),
    "m3_sys_color_dynamic_dark_surface_dim" to (BLACK to BLACK),
    "m3_sys_color_dynamic_dark_surface_container_lowest" to (BLACK to BLACK),
    "m3_sys_color_dynamic_dark_surface_container_low" to (BLACK to "#FF0A0A0B"),
    "m3_sys_color_dynamic_dark_surface_container" to ("#FF0A0A0B" to "#FF0E0E10"),
    "m3_sys_color_dynamic_dark_surface_container_high" to ("#FF141416" to "#FF141416"),
    "m3_sys_color_dynamic_dark_surface_container_highest" to ("#FF1A1A1C" to "#FF1A1A1C"),
    "m3_sys_color_dynamic_dark_surface_bright" to ("#FF1F1F21" to "#FF1F1F21"),
    "design_dark_default_color_background" to (BLACK to BLACK),
    "design_dark_default_color_surface" to (BLACK to BLACK),
    "background_material_dark" to (BLACK to BLACK),
    "background_floating_material_dark" to ("#FF101012" to "#FF161618"),
    "primary_material_dark" to (BLACK to BLACK),
)

@Suppress("unused")
val devCheckAmoledThemePatch = resourcePatch(
    name = "Black AMOLED theme",
    description = "Makes the dark theme of every accent color truly black (windows, cards, toolbar, " +
        "dialogs and Material 3 surfaces). The light theme is not changed.",
    default = true,
) {
    compatibleWith(DEVCHECK_COMPATIBILITY)
    dependsOn(restoreVirtualizedMethodsPatch)

    val pureBlackCards by booleanOption(
        key = "devCheckPureBlackCards",
        default = true,
        title = "Pure black cards",
        description = "On: windows, cards and the toolbar are #000000 (only raised surfaces such as dialogs " +
            "stay a hair lighter). Off: cards are a barely lighter black so their edges stay visible.",
    )

    execute {
        val pure = pureBlackCards != false
        fun colorFor(pair: Pair<String, String>) = if (pure) pair.first else pair.second

        val appColorsFound = mutableSetOf<String>()
        // Morphe 2.9.0: um diretório só contém os arquivos decodificados até
        // aqui; é preciso decodificar antes de listar res/.
        decode("res/**")
        val valuesDirs = get("res").listFiles { file ->
            file.isDirectory && file.name.startsWith("values") && file.resolve("colors.xml").isFile
        }.orEmpty()

        for (dir in valuesDirs) {
            document("res/${dir.name}/colors.xml").use { doc ->
                val colors = doc.getElementsByTagName("color")
                for (index in 0 until colors.length) {
                    val node = colors.item(index) as? Element ?: continue
                    val name = node.getAttribute("name")
                    val target = DEVCHECK_SURFACES[name] ?: MATERIAL_SURFACES[name] ?: continue
                    node.textContent = colorFor(target)
                    if (dir.name == "values" && name in DEVCHECK_SURFACES) appColorsFound += name
                }
            }
        }

        val missing = DEVCHECK_SURFACES.keys - appColorsFound
        if (missing.isNotEmpty()) {
            throw PatchException(
                "DevCheck: cores do tema escuro não encontradas em res/values/colors.xml: " +
                    "${missing.joinToString()} (versão diferente das suportadas?)",
            )
        }
    }
}
