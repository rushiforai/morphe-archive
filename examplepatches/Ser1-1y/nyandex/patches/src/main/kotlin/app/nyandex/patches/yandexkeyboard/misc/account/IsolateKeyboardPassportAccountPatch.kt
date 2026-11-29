/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.misc.account

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.nyandex.patches.yandexkeyboard.shared.Constants.COMPATIBILITY_YANDEX_KEYBOARD
import app.nyandex.patches.yandexmusic.util.replaceExactStringConstants
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexKeyboardPassportAccount")

private const val STOCK_ACCOUNT_TYPE = "com.yandex.passport"

/**
 * Its own type, separate from the one the patched Yandex Music uses, so the two patched apps never
 * compete for one authenticator and uninstalling one does not remove the other's account.
 */
private const val ISOLATED_ACCOUNT_TYPE = "com.yandex.passport.morphe.keyboard"

private const val SHARED_PERMISSION_PREFIX = "com.yandex.permission."

/**
 * Same problem and fix as in Yandex Music: once re-signed, the keyboard is outside the Yandex
 * signature group, so Android refuses accounts of the shared `com.yandex.passport` type and refuses
 * to install an app that redeclares another Yandex app's `com.yandex.permission.*` permission
 * (`INSTALL_FAILED_DUPLICATE_PERMISSION`). The account type is renamed in `passport_account_type`
 * (read by the authenticator XML) and in the exact string constants; the shared permission
 * declarations are removed, the `<uses-permission>` requests stay.
 */
val isolateKeyboardPassportAccountPatch = patch(
    name = "Отдельный аккаунт Passport",
    description = "Требуется для работы. Создаёт собственный тип аккаунта Passport, не мешая работе других приложений Яндекс.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_KEYBOARD)
    category("Обязательные")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val declarations = manifest.root.children("permission").filter {
                it.attribute("android:name")?.startsWith(SHARED_PERMISSION_PREFIX) == true
            }
            declarations.forEach { it.remove() }
            logger.info("Removed ${declarations.size} shared permission declarations")
        }

        val stringsFile = resourceFile("res/values/strings.xml")
        val oldEntry = "<string name=\"passport_account_type\">$STOCK_ACCOUNT_TYPE</string>"
        val text = stringsFile.readText()
        if (!text.contains(oldEntry)) {
            throw PatchException("passport_account_type was not found in res/values/strings.xml")
        }
        stringsFile.writeText(
            text.replace(oldEntry, "<string name=\"passport_account_type\">$ISOLATED_ACCOUNT_TYPE</string>"),
        )

        val changed = replaceExactStringConstants(STOCK_ACCOUNT_TYPE, ISOLATED_ACCOUNT_TYPE)
        if (changed == 0) throw PatchException("No \"$STOCK_ACCOUNT_TYPE\" string constants were found")
        logger.info("Renamed the Passport account type ($changed string constants)")
    }
}
