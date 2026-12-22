/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.fakh.patches.apkpure.shared.hideAppCardOnBind
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** Binds the "APKPure Channel" Telegram card wherever the server places it (home, app pages, lists). */
private val telegramCardBindFingerprint = Fingerprint(
    definingClass = "Lcom/apkpure/aegon/app/newcard/impl/TelegramEnterCard;",
    name = "g",
)

internal val telegramCardPatch = bytecodePatch {
    execute {
        hideAppCardOnBind(telegramCardBindFingerprint, collapse = true)
    }
}

/** The Me page's own Telegram channel card, which the page may show again in code, so it is also given no height. */
private val meTelegramCardPatch = resourcePatch {
    execute {
        listOf("res/layout/fragment_main_myseif.xml", "res/layout-v22/fragment_main_myseif.xml").forEach { path ->
            decode(path)
            document(path).use { xml ->
                val nodes = xml.getElementsByTagName("*")
                val card = (0 until nodes.length).map { nodes.item(it) as Element }
                    .singleOrNull { it.getAttribute("android:id") == "@id/telegram_enter_card" }
                    ?: throw PatchException("APKPure: @id/telegram_enter_card was not found in $path.")
                card.setAttribute("android:visibility", "gone")
                card.setAttribute("android:layout_height", "0dp")
            }
        }
    }
}

@Suppress("unused")
val hideTelegramChannelPatch = patch(
    name = "Hide Telegram channel",
    description = "Removes the APKPure Telegram channel card from every page and the Telegram button in the app detail toolbar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Ads")
    dependsOn(telegramCardPatch, meTelegramCardPatch, hideToolbarTelegramPatch)
}
