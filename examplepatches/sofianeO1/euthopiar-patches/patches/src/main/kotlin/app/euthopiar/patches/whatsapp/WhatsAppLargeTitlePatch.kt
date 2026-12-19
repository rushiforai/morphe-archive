package app.euthopiar.patches.whatsapp

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

// Il titolo "WhatsApp" in alto nella schermata Chat è un layout con questo id come radice.
private const val TITLE_ID = "@id/toolbar_logo_text"

// Nome del layout in WhatsApp 2.26.47.82: si prova per primo, così non serve cercare.
private const val KNOWN_TITLE_LAYOUT = "res/layout/layout_0x7f0e0b5b.xml"

@Suppress("unused")
val whatsAppLargeTitlePatch = patch(
    name = "Large title",
    description = "Titolo grande in alto nella schermata Chat, come su iPhone (\"Chats\" al posto di \"WhatsApp\"). " +
        "Funziona anche con l'installazione montata (root).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)

    val titleSize by intOption(
        key = "titleSize",
        default = 32,
        values = mapOf(
            "Originale (23)" to 23,
            "Grande (28)" to 28,
            "Molto grande (32)" to 32,
            "Come iPhone (34)" to 34,
        ),
        title = "Dimensione titolo",
        description = "Dimensione del titolo in sp.",
    ) { it == null || it in 12..48 }

    val titleText by stringOption(
        key = "titleText",
        default = "Chats",
        title = "Testo del titolo",
        description = "Il testo al posto di \"WhatsApp\" in alto, come su iPhone. Lascia vuoto per tenere \"WhatsApp\".",
    )

    execute {
        val size = titleSize ?: 32
        val titleValue = titleText?.trim().orEmpty()

        fun isTitleLayout(path: String) =
            resourceXml(path).use { it.root.attribute("android:id")?.substringAfter("/") == TITLE_ID.substringAfter("/") }

        // Prima il nome noto, poi (se WhatsApp è un'altra versione) tutti i layout.
        val path = KNOWN_TITLE_LAYOUT.takeIf { it in listDecodableFiles(it) && isTitleLayout(it) }
            ?: listDecodableFiles("res/layout/*.xml").firstOrNull { isTitleLayout(it) }
            ?: throw IllegalStateException("Titolo della schermata Chat non trovato in questa versione di WhatsApp.")

        resourceXml(path).use { layout ->
            layout.root.setAttribute("android:textSize", "${size}sp")
            layout.root.setAttribute("android:textStyle", "bold")
            if (titleValue.isNotEmpty()) layout.root.setAttribute("android:text", titleValue)
        }

        // Anche come risorsa: la patch "iOS header" lo rimette sul titolo dopo che WhatsApp lo ha creato.
        if (titleValue.isNotEmpty()) {
            resourceXml("res/values/strings.xml", copy = false).use { strings ->
                strings.root.appendChild("string") {
                    setAttribute("name", "sf_title_text")
                    text = titleValue
                }
            }
        }
    }
}
