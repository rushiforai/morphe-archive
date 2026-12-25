package io.github.relationblip.patches.yandexweather

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import io.github.relationblip.patches.shared.Constants.COMPATIBILITY_YANDEX_WEATHER
import org.w3c.dom.Element

@Suppress("unused")
val fixLoginPatch = patch(
    name = "Fix login",
    description = "Uses an isolated Yandex Passport account type so login works alongside official Yandex apps.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YANDEX_WEATHER)

    execute {
        document("res/values/strings.xml").use { document ->
            val strings = document.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val element = strings.item(i) as? Element ?: continue
                if (element.getAttribute("name") == "passport_account_type") {
                    element.textContent = "com.yandex.passport.wl.weather"
                    break
                }
            }
        }
    }
}
