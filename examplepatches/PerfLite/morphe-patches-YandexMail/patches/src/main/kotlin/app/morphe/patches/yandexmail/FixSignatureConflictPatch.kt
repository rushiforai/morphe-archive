package app.morphe.patches.yandexmail

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

@Suppress("unused")
val fixSignatureConflictPatch = resourcePatch(
    name = "Исправление конфликта разрешений Яндекса",
    description = "Удаляет общее разрешение com.yandex.permission.READ_CREDENTIALS и меняет passport_account_type на ru.yandex.mail.pass для установки и входа без конфликта с другими приложениями Яндекса.",
    default = true,
) {
    compatibleWith(YANDEX_MAIL_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            val permissions = document.getElementsByTagName("permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until permissions.length) {
                val perm = permissions.item(i) as Element
                if (perm.getAttribute("android:name") == "com.yandex.permission.READ_CREDENTIALS") {
                    toRemove.add(perm)
                }
            }
            toRemove.forEach { it.parentNode.removeChild(it) }
        }

        document("res/values/strings.xml").use { document ->
            val strings = document.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val node = strings.item(i) as Element
                if (node.getAttribute("name") == "passport_account_type") {
                    node.textContent = "ru.yandex.mail.pass"
                    break
                }
            }
        }
    }
}
