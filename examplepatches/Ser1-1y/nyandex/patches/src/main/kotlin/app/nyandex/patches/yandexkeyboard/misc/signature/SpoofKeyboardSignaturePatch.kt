/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.misc.signature

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import app.nyandex.patches.yandexkeyboard.shared.Constants.COMPATIBILITY_YANDEX_KEYBOARD

/**
 * The keyboard signs in through Yandex Passport, which compares the app's signature with
 * Yandex's and refuses a re-signed app. The universal spoof makes the app's own `PackageManager`
 * lookups return the original certificate.
 */
val spoofKeyboardSignaturePatch = patch(
    name = "Подменить подпись приложения",
    description = "Нужен для входа. Клавиатура видит свою оригинальную подпись Яндекса, поэтому вход через " +
        "Яндекс ID работает после переподписи APK в Morphe.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_KEYBOARD)
    category("Обязательные")

    dependsOn(spoofSignaturePatch)
}
