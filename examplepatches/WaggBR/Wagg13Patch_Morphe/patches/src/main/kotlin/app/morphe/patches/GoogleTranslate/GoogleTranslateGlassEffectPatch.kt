/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.googletranslate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Document
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 10.47.83 (versionCode 701187762).
// STATUS (verificado em aparelho, Moto G6 Play/Android 13): a tela principal é feita de Views
// (MaterialButtons), então o vidro vai como background dos botões (GlassButtonDrawable +
// LiquidGlassBackdrop, adaptados de amfakh-fakh-patches) — visual conferido contra a foto de
// referência. A Activity não tinha android:theme no manifest (passo 3 corrige a janela);
// sem blur de janela (supports_background_blur=0) a extensão deixa o fundo transparente.
// O gancho em qsh.c é só complementar: sonda provou que ele não executa no caminho principal
// (as cores do Compose, de outra fonte, não são o caminho deste efeito).
//
// "Expo glass effect": o expo-glass-effect é o GlassView do iOS 26 (Liquid Glass), que não existe no
// Android. Aqui o vidro é emulado com três camadas:
//
//  1) SUPERFÍCIES TRANSLÚCIDAS (este arquivo, parte de recursos)
//     O tema da TranslateActivity lê as cores M3 (colorSurface, colorSurfaceContainer*...) por
//     atributo de tema, e o Compose do app é ofuscado, então não dá para tocar nele por bytecode.
//     Trocamos esses atributos por res/color/glass_*.xml: um ColorStateList com android:alpha sobre
//     a MESMA cor original (@color/gm3_default_color_*). Como o alias aponta para a cor original
//     (que já varia entre claro/escuro e cores dinâmicas), nada é duplicado e não há laço.
//     Quanto mais "alto" o container, mais opaco (lowest .55 ... highest .82): mantém a hierarquia.
//
//  2) FUNDO DA JANELA DESFOCADO (tema + extensão)
//     windowIsTranslucent + windowShowWallpaper deixam o papel de parede atrás da janela; a extensão
//     liga Window.setBackgroundBlurRadius (API 31+) e põe uma tinta com a cor de fundo do app.
//     Sem desfoque disponível, a extensão pinta o fundo sólido original (nunca fica ilegível).
//
//  3) BRILHO DE BORDA (extensão)
//     Fio de luz degradê no topo da barra de navegação inferior (ViewOverlay).
//
// Só a TranslateActivityTheme é alterada: Configurações, seletor de idioma e diálogos continuam
// sólidos. TranslateActivityTheme existe em values/ E em values-v29/ (esta vence no API 29+), então
// os dois são editados.
//
// APARELHOS SEM BLUR DE JANELA (ro.surface_flinger.supports_background_blur=0, ex.: Moto G6 Play):
// o caminho 2 nunca liga; a extensão deixa o fundo transparente para o papel de parede aparecer
// através das superfícies translúcidas do caminho 1 (sem desfoque, só transparência).
// ============================================================================

private const val EXTENSION = "Lapp/morphe/extension/googletranslate/GlassEffect;"
private const val THEME = "TranslateActivityTheme"

/** Arquivo em res/color -> (cor original por configuração, alpha). */
private val GLASS_COLORS = linkedMapOf(
    "glass_background" to ("gm3_default_color_background" to "0.60"),
    "glass_surface" to ("gm3_default_color_surface" to "0.66"),
    "glass_surface_container_lowest" to ("gm3_default_color_surface_container_lowest" to "0.55"),
    "glass_surface_container_low" to ("gm3_default_color_surface_container_low" to "0.62"),
    "glass_surface_container" to ("gm3_default_color_surface_container" to "0.70"),
    "glass_surface_container_high" to ("gm3_default_color_surface_container_high" to "0.76"),
    "glass_surface_container_highest" to ("gm3_default_color_surface_container_highest" to "0.82"),
)

/** Itens do tema (nome -> valor). */
private val THEME_ITEMS = linkedMapOf(
    // Janela translúcida sobre o papel de parede; a extensão põe o fundo (tinta + desfoque).
    "android:windowIsTranslucent" to "true",
    "android:windowShowWallpaper" to "true",
    "android:windowBackground" to "@android:color/transparent",
    "android:colorBackground" to "@color/glass_background",
    "colorSurface" to "@color/glass_surface",
    "colorSurfaceContainerLowest" to "@color/glass_surface_container_lowest",
    "colorSurfaceContainerLow" to "@color/glass_surface_container_low",
    "colorSurfaceContainer" to "@color/glass_surface_container",
    "colorSurfaceContainerHigh" to "@color/glass_surface_container_high",
    "colorSurfaceContainerHighest" to "@color/glass_surface_container_highest",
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

internal val googleTranslateGlassResourcePatch = resourcePatch {
    execute {
        // 1) res/color/glass_*.xml: a cor original com alpha. O arquivo não tem qualificador de
        //    propósito: a referência já resolve por configuração (claro/escuro/dinâmico).
        GLASS_COLORS.forEach { (file, spec) ->
            val (base, alpha) = spec
            get("res/color/$file.xml").apply {
                parentFile?.mkdirs()
                writeText(
                    """
                    <?xml version="1.0" encoding="utf-8"?>
                    <selector xmlns:android="http://schemas.android.com/apk/res/android">
                        <item android:color="@color/$base" android:alpha="$alpha" />
                    </selector>
                    """.trimIndent() + "\n",
                )
            }
        }

        // 2) Tema da tela principal. values/ é obrigatório; values-v29/ sobrescreve no API 29+.
        var patched = 0
        listOf("values", "values-v29").forEach { dir ->
            val path = "res/$dir/styles.xml"
            if (!get(path).exists()) {
                if (dir == "values") throw PatchException("Google Translate: $path não encontrado.")
                return@forEach
            }
            document(path).use { doc ->
                val style = doc.elements("style").firstOrNull { it.getAttribute("name") == THEME }
                if (style == null) {
                    if (dir == "values") throw PatchException("Google Translate: estilo $THEME não encontrado em $path.")
                    return@use
                }
                THEME_ITEMS.forEach { (item, value) -> style.setStyleItem(doc, item, value) }
                patched++
            }
        }
        if (patched == 0) throw PatchException("Google Translate: nenhum estilo $THEME foi alterado.")

        // 3) A TranslateActivity NÃO tem android:theme no manifest (herda o AppTheme da
        //    aplicação, opaco), então o estilo acima nunca era aplicado a ela: sem isto a
        //    janela continua opaca e o papel de parede nunca aparece, mesmo com a extensão
        //    limpando o fundo. Apontar a Activity para o tema patcheado.
        document("AndroidManifest.xml").use { doc ->
            val androidNs = "http://schemas.android.com/apk/res/android"
            val activity = doc.elements("activity").firstOrNull {
                it.getAttributeNS(androidNs, "name") == "com.google.android.apps.translate.TranslateActivity" ||
                    it.getAttribute("android:name") == "com.google.android.apps.translate.TranslateActivity"
            } ?: throw PatchException("Google Translate: TranslateActivity não encontrada no manifest.")
            activity.setAttributeNS(androidNs, "android:theme", "@style/$THEME")
        }
    }
}

@Suppress("unused")
val googleTranslateGlassEffectPatch = bytecodePatch(
    name = "Glass effect",
    description = "Gives the main screen a frosted-glass look: see-through cards and bars over the " +
        "wallpaper, plus a soft light edge on the bottom bar. Settings and dialogs stay solid. " +
        "With window blur (Android 12+) the wallpaper is also blurred; without it the surfaces " +
        "stay translucent over the sharp wallpaper. " +
        "WARNING: online translation will not work in patched builds. Morphe re-signs the APK " +
        "and Google's servers reject re-signed apps (HTTP 400, 'check your connection' error, " +
        "spatula app-credential check against the Google signing certificate). This affects " +
        "every re-signed build, patched or not; use the original APK for online translation.",
    default = true,
) {
    compatibleWith(GoogleTranslateCompatibility.GOOGLE_TRANSLATE)

    dependsOn(googleTranslateGlassResourcePatch, googleTranslateSpoofSignaturePatch)

    // OBRIGATÓRIO: leva a classe GlassEffect para o APK.
    extendWith("extensions/extension.mpe")

    execute {
        // Fim de TranslateActivity.onCreate (depois de setContentView/Compose). p0 = this; o range
        // evita o limite de 4 bits do invoke-static comum quando p0 cai acima de v15.
        TranslateActivityOnCreateFingerprint.method.apply {
            val last = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (last < 0) {
                throw PatchException("Google Translate: return-void não encontrado em TranslateActivity.onCreate.")
            }
            addInstructions(
                last,
                "invoke-static/range { p0 .. p0 }, $EXTENSION->apply(Landroid/app/Activity;)V",
            )
        }

        // Fim de qsh.c: escala o alpha das superfícies no mapa do resolvedor de cores.
        // É ESTE mapa que o Compose usa (tema do contexto da aplicação); sem isto as
        // superfícies ficam opacas mesmo com o tema claro, como a sonda em aparelho provou
        // (colorSurface resolvia alpha=255 com o tema da Activity já patcheado).
        TranslateColorSchemeFingerprint.method.apply {
            val last = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (last < 0) {
                throw PatchException("Google Translate: return-void não encontrado em qsh.c.")
            }
            addInstructions(
                last,
                "invoke-static/range { p0 .. p0 }, $EXTENSION->scaleSchemeColors(Ljava/lang/Object;)V",
            )
        }
    }
}
