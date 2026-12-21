// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Menus")

package app.bliola.extension.discord.layout

import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityHidden
import app.reseam.discord.phoenix.ui.view

// What's New, in a list of its own, shows the icon of Acknowledgements, which ends the Support list.
private val INFO_ROW = settingsRow(icon("ic_mana_circle_information"))

fun hideFamilyCenterRow(switch: Switch) = hideRow(settingsRow(icon("ic_mana_group")), switch)

fun hideClipsRow(switch: Switch) = hideRow(settingsRow(icon("ic_mana_clips")), switch)

fun hideScanQrCodeRow(switch: Switch) = hideRow(settingsRow(icon("ic_mana_qr_code")), switch)

fun hideSupportRow(switch: Switch) = hideRow(settingsRow(icon("ic_mana_circle_question")), switch)

fun hideAcknowledgementsRow(switch: Switch) = hideRow(view { matching(INFO_ROW); follows(view {}) }, switch)

fun hideWhatsNewRow(switch: Switch) = hideRow(view { matching(INFO_ROW); first() }, switch)

// The App Theme preview, a sample DM list beside the theme swatches, opens with a row of activity cards.
fun hideThemeActivityPreviews(switch: Switch) = switch.gated {
    val swatches = view { accessibilityIdStartingWith("settings.appearance.theme:") }
    val preview = view { kind("scroll"); has(View::accessibilityHidden, true); within(view { contains(swatches) }) }
    Views.hide(view { kind("hscroll"); within(preview) })
}

// Matching ROW too means an action that is not a row hides nothing, where hideRow would find its list without rows
// and hide the whole menu.
private fun hideMessageAction(action: String, switch: Switch) =
    hideRow(view { matching(ROW); accessibilityId("message.actions.$action") }, switch)

fun hideBookmarkAction(switch: Switch) = hideMessageAction("bookmark_save", switch)

fun hideReminderAction(switch: Switch) = hideMessageAction("reminder_create", switch)

fun hideCreateThreadAction(switch: Switch) = hideMessageAction("create_thread", switch)

fun hideForwardAction(switch: Switch) = hideMessageAction("forward", switch)

fun hideAppsAction(switch: Switch) = hideMessageAction("apps", switch)

fun hideMarkUnreadAction(switch: Switch) = hideMessageAction("mark_unread", switch)

fun hideCopyLinkAction(switch: Switch) = hideMessageAction("copy_link", switch)

fun hideMentionAction(switch: Switch) = hideMessageAction("mention", switch)

// An item of the composer's upload menus, its icon its own child. The + button holds its long-press menu and with
// it every item's icon, but none as a child.
private fun uploadItem(iconName: String) = view { on("press"); child(icon(iconName)) }

// The upload bar and the + button's long-press menu both hold Files.
private val UPLOAD_MENU = view { child(uploadItem("ic_mana_attachment")) }

private fun hideUploadItems(switch: Switch, vararg icons: String) = switch.gated {
    icons.forEach { Views.hide(view { matching(uploadItem(it)); within(UPLOAD_MENU) }) }
}

fun hidePollUpload(switch: Switch) = hideUploadItems(switch, "ic_mana_polls")

fun hideThreadUpload(switch: Switch) = hideUploadItems(switch, "ic_mana_thread", "ic_mana_thread_plus")

fun hideAppsUpload(switch: Switch) = hideUploadItems(switch, "ic_mana_apps")
