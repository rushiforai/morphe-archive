// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.manifest

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import org.w3c.dom.Element

private val AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

private const val AD_SERVICES_LIBRARY = "android.ext.adservices"

private const val OLD_API_KEY = "AIzaSyDn35qaQ9j2WRQC6fdu3VxD1bLfxxNNR3E"
private const val NEW_API_KEY = "AIzaSyBAZZ82P6o66hgAZvg-W_EILYCCt_fr73Y"

private fun org.w3c.dom.Document.elements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).map { nodes.item(it) as Element }
}

@Suppress("unused")
val removeAdPermissionsPatch = patch(
    name = "08 Clean AndroidManifest",
    description = "Удаляет рекламные разрешения (AD_ID, ACCESS_ADSERVICES_*), библиотеку " +
            "android.ext.adservices и заменяет API-ключ Google в манифесте. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    category("Cleaning 🧹")

    execute {
        document("AndroidManifest.xml").use { document ->
            // <uses-permission android:name="..."/>
            document.elements("uses-permission")
                .filter { it.getAttribute("android:name") in AD_PERMISSIONS }
                .forEach { it.parentNode.removeChild(it) }

            // <uses-library android:name="android.ext.adservices" android:required="false"/>
            document.elements("uses-library")
                .filter { it.getAttribute("android:name") == AD_SERVICES_LIBRARY }
                .forEach { it.parentNode.removeChild(it) }

            // android:value="AIzaSyDn35..." -> android:value="AIzaSyBAZZ..."
            document.elements("*")
                .filter { it.getAttribute("android:value") == OLD_API_KEY }
                .forEach { it.setAttribute("android:value", NEW_API_KEY) }
        }
    }
}
