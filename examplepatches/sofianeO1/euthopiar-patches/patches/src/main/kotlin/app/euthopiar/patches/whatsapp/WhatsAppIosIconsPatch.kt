package app.euthopiar.patches.whatsapp

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement

private const val STYLES = "res/values/styles.xml"

// Stile del pulsante "altre opzioni" (i tre puntini) in WhatsApp 2.26.47.82.
private const val KNOWN_OVERFLOW_BUTTON_STYLE = "style_0x7f1506a9"

// Icona della fotocamera nella barra in alto: WhatsApp la imposta dal codice con questo nome.
private const val CAMERA_ICON = "ic_photo_camera_white"
private const val MORE_ICON = "sf_ic_more_circle"

private fun XmlElement.item(name: String) = children("item").firstOrNull { it.attribute("name") == name }

private fun writeResource(path: String, content: String) =
    resourceFile(path, false).apply {
        parentFile.mkdirs()
        writeText(content.trimIndent())
    }

@Suppress("unused")
val whatsAppIosIconsPatch = patch(
    name = "iOS icons",
    description = "Icone della barra in alto in stile iPhone: fotocamera a linee sottili e tre puntini dentro un cerchio. " +
        "Le icone prendono il colore del tema. Funziona anche con l'installazione montata (root).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)

    execute {
        // Fotocamera a linee. "anydpi" vince sulle immagini per densità (anche quelle degli split),
        // quindi sostituisce la fotocamera ovunque WhatsApp usi questa icona. Il colore lo mette WhatsApp.
        writeResource(
            "res/drawable-anydpi/$CAMERA_ICON.xml",
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="28dp" android:height="28dp"
                android:viewportWidth="24" android:viewportHeight="24">
                <path
                    android:fillColor="#00000000"
                    android:strokeColor="#FFFFFFFF"
                    android:strokeWidth="1.6"
                    android:strokeLineJoin="round"
                    android:pathData="M5.5,7 H8 L9.2,5.2 Q9.5,4.8 10,4.8 H14 Q14.5,4.8 14.8,5.2 L16,7 H18.5 A2.5,2.5 0 0 1 21,9.5 V16.5 A2.5,2.5 0 0 1 18.5,19 H5.5 A2.5,2.5 0 0 1 3,16.5 V9.5 A2.5,2.5 0 0 1 5.5,7 Z" />
                <path
                    android:fillColor="#00000000"
                    android:strokeColor="#FFFFFFFF"
                    android:strokeWidth="1.6"
                    android:pathData="M8.4,12.9 a3.6,3.6 0 1 0 7.2,0 a3.6,3.6 0 1 0 -7.2,0" />
            </vector>
            """,
        )

        // Tre puntini dentro un cerchio (come "..." di WhatsApp per iPhone). La barra lo colora come le altre icone.
        writeResource(
            "res/drawable/$MORE_ICON.xml",
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="28dp" android:height="28dp"
                android:viewportWidth="24" android:viewportHeight="24"
                android:tint="?android:attr/colorControlNormal">
                <path
                    android:fillColor="#00000000"
                    android:strokeColor="#FFFFFFFF"
                    android:strokeWidth="1.6"
                    android:pathData="M2.8,12 a9.2,9.2 0 1 0 18.4,0 a9.2,9.2 0 1 0 -18.4,0" />
                <path
                    android:fillColor="#FFFFFFFF"
                    android:pathData="M6.7,12 a1.3,1.3 0 1 0 2.6,0 a1.3,1.3 0 1 0 -2.6,0 M10.7,12 a1.3,1.3 0 1 0 2.6,0 a1.3,1.3 0 1 0 -2.6,0 M14.7,12 a1.3,1.3 0 1 0 2.6,0 a1.3,1.3 0 1 0 -2.6,0" />
            </vector>
            """,
        )

        resourceXml(STYLES).use { styles ->
            val all = styles.root.children("style")
            fun isOverflow(style: XmlElement) = style.item("android:id")?.text?.endsWith("menuitem_overflow") == true

            val overflow = all.firstOrNull { it.attribute("name") == KNOWN_OVERFLOW_BUTTON_STYLE }?.takeIf(::isOverflow)
                ?: all.firstOrNull(::isOverflow)
                ?: throw IllegalStateException("Pulsante dei tre puntini non trovato in questa versione di WhatsApp.")

            overflow.item("android:src")?.remove()
            overflow.appendChild("item") {
                setAttribute("name", "android:src")
                text = "@drawable/$MORE_ICON"
            }
        }
    }
}
