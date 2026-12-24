/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.qconcursos.anki

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.qconcursos.shared.ANKI_EXPORTER_EXTENSION_CLASS
import app.morphe.patches.qconcursos.shared.BRIDGE_EXTENSION_CLASS
import app.morphe.patches.qconcursos.shared.Constants.COMPATIBILITY_QCONCURSOS
import app.morphe.patches.qconcursos.shared.flutterSemanticsHookPatch
import app.morphe.util.returnEarly
import org.w3c.dom.Element

private const val ANKI_PERMISSION = "com.ichi2.anki.permission.READ_WRITE_DATABASE"
private const val ANKI_PACKAGE = "com.ichi2.anki"

private const val DEFAULT_DECK = "TEC-Tools"
private const val DEFAULT_MODEL = "Básico"

private const val DEFAULT_FRONT_TEMPLATE =
    "<h3>{{materia}}</h3>\n" +
        "<h4>{{assunto}}</h4>\n" +
        "<p><strong>Questão:</strong> {{id}} ({{banca}} / {{ano}} - {{orgao}})</p>\n" +
        "<div class=\"enunciado\">{{enunciado}}</div>\n" +
        "<hr>\n" +
        "<div class=\"alternativas\">{{alternativas}}</div>"

private const val DEFAULT_BACK_TEMPLATE =
    "<h3>Gabarito: {{gabarito}}</h3>\n" +
        "<div class=\"gabarito-texto\">{{gabarito_texto}}</div>\n" +
        "<hr>\n" +
        "<p><small><a href=\"{{url}}\">Ver no QConcursos</a></small></p>"

internal val ankiDroidManifestPatch = resourcePatch(
    description = "Adds AnkiDroid READ_WRITE_DATABASE permission and package query to AndroidManifest.xml."
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement

            val perms = manifest.getElementsByTagName("uses-permission")
            var hasPerm = false
            for (i in 0 until perms.length) {
                val el = perms.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == ANKI_PERMISSION) {
                    hasPerm = true
                    break
                }
            }
            if (!hasPerm) {
                val permEl = document.createElement("uses-permission")
                permEl.setAttribute("android:name", ANKI_PERMISSION)
                manifest.appendChild(permEl)
            }

            val queriesList = manifest.getElementsByTagName("queries")
            val queriesEl: Element = if (queriesList.length > 0) {
                queriesList.item(0) as Element
            } else {
                document.createElement("queries").also { manifest.appendChild(it) }
            }

            val pkgs = queriesEl.getElementsByTagName("package")
            var hasAnkiPkg = false
            for (i in 0 until pkgs.length) {
                val el = pkgs.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == ANKI_PACKAGE) {
                    hasAnkiPkg = true
                    break
                }
            }
            if (!hasAnkiPkg) {
                val pkgEl = document.createElement("package")
                pkgEl.setAttribute("android:name", ANKI_PACKAGE)
                queriesEl.appendChild(pkgEl)
            }
        }
    }
}

@Suppress("unused")
val ankiDroidPatch = bytecodePatch(
    name = "Send question to AnkiDroid",
    description = "Adds a button on the question resolution screen to add the current question directly to AnkiDroid via the AnkiDroid ContentProvider API (tec-tools style)."
) {
    compatibleWith(COMPATIBILITY_QCONCURSOS)

    dependsOn(flutterSemanticsHookPatch, ankiDroidManifestPatch)

    val ankiDeck by stringOption(
        key = "ankiDeck",
        default = DEFAULT_DECK,
        title = "AnkiDroid deck name",
        description = "Target deck name in AnkiDroid (default: TEC-Tools).",
        required = false
    )

    val ankiModel by stringOption(
        key = "ankiModel",
        default = DEFAULT_MODEL,
        title = "AnkiDroid note type (model)",
        description = "Target note model name in AnkiDroid (e.g. Básico or Basic).",
        required = false
    )

    val frontTemplate by stringOption(
        key = "frontTemplate",
        default = DEFAULT_FRONT_TEMPLATE,
        title = "Card front HTML template",
        description = "HTML template for the card front. Supports {{id}}, {{materia}}, {{assunto}}, {{banca}}, {{ano}}, {{orgao}}, {{enunciado}}, {{alternativas}}, {{url}}.",
        required = false
    )

    val backTemplate by stringOption(
        key = "backTemplate",
        default = DEFAULT_BACK_TEMPLATE,
        title = "Card back HTML template",
        description = "HTML template for the card back. Supports {{gabarito}}, {{gabarito_texto}}, {{url}}, {{id}}, {{materia}}.",
        required = false
    )

    execute {
        Fingerprint(
            definingClass = BRIDGE_EXTENSION_CLASS,
            name = "isAnkiButtonEnabled",
            returnType = "Z"
        ).method.returnEarly(true)

        val configuredDeck = ankiDeck?.trim().orEmpty()
        if (configuredDeck.isNotEmpty() && configuredDeck != DEFAULT_DECK) {
            Fingerprint(
                definingClass = ANKI_EXPORTER_EXTENSION_CLASS,
                name = "getAnkiDeck",
                returnType = "Ljava/lang/String;"
            ).method.addInstructions(
                0,
                """
                    const-string v0, "${escapeSmaliString(configuredDeck)}"
                    return-object v0
                """
            )
        }

        val configuredModel = ankiModel?.trim().orEmpty()
        if (configuredModel.isNotEmpty() && configuredModel != DEFAULT_MODEL) {
            Fingerprint(
                definingClass = ANKI_EXPORTER_EXTENSION_CLASS,
                name = "getAnkiModel",
                returnType = "Ljava/lang/String;"
            ).method.addInstructions(
                0,
                """
                    const-string v0, "${escapeSmaliString(configuredModel)}"
                    return-object v0
                """
            )
        }

        val configuredFront = frontTemplate?.trim().orEmpty()
        if (configuredFront.isNotEmpty() && configuredFront != DEFAULT_FRONT_TEMPLATE) {
            Fingerprint(
                definingClass = ANKI_EXPORTER_EXTENSION_CLASS,
                name = "getFrontTemplate",
                returnType = "Ljava/lang/String;"
            ).method.addInstructions(
                0,
                """
                    const-string v0, "${escapeSmaliString(configuredFront)}"
                    return-object v0
                """
            )
        }

        val configuredBack = backTemplate?.trim().orEmpty()
        if (configuredBack.isNotEmpty() && configuredBack != DEFAULT_BACK_TEMPLATE) {
            Fingerprint(
                definingClass = ANKI_EXPORTER_EXTENSION_CLASS,
                name = "getBackTemplate",
                returnType = "Ljava/lang/String;"
            ).method.addInstructions(
                0,
                """
                    const-string v0, "${escapeSmaliString(configuredBack)}"
                    return-object v0
                """
            )
        }
    }
}

private fun escapeSmaliString(value: String): String = value
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")
    .replace("\n", "\\n")
    .replace("\r", "\\r")
    .replace("\t", "\\t")
