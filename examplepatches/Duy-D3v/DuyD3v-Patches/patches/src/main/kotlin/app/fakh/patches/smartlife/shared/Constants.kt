/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.smartlife.shared

import app.fakh.patches.shared.Feature
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SMARTLIFE = Compatibility(
        name = "Smart Life",
        packageName = "com.tuya.smartlife",
        signatures = setOf("0fc361999cc0c35ba8aca57daa5593a20cf55727702ea85ad7b3228949f888fe"),
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF5A1F,
        targets = listOf(
            AppTarget(version = "7.12.3", versionCode = 877),
            AppTarget(version = "7.12.6", versionCode = 880),
            AppTarget(version = "7.14.0", versionCode = 891),
            AppTarget(version = "7.14.3", versionCode = 894),
        ),
    )

    // The switches of the Fakh Patches page, in the order it lists them, grouped by where they act.
    val HIDE_PLUS = Feature("fakh_hide_plus", "Hide Plus button", "Home")
    val HIDE_RECOMMENDED = Feature("fakh_hide_recommended", "Hide Recommended for you", "Home")
    val HIDE_AI_BAR = Feature("fakh_hide_ai_bar", "Hide AI ask bar", "Home")
    val HIDE_NEARBY_POPUP = Feature(
        "fakh_hide_nearby_popup", "Hide Nearby Devices popup", "Home", restart = false, default = false,
        description = "Opens a device without asking for the nearby devices permission.",
    )
    val HIDE_EXPLORE = Feature("fakh_hide_explore", "Hide Explore tab", "Navigation bar")
    val HIDE_TAB_LABELS = Feature("fakh_hide_tab_labels", "Hide tab labels", "Navigation bar", default = false)
    val SWIPE_TABS = Feature("fakh_swipe_tabs", "Swipe between tabs", "Navigation bar")
    val HIDE_REWARDS = Feature("fakh_hide_rewards", "Hide Rewards Hub", "Me")
    val HIDE_ORDERS = Feature("fakh_hide_orders", "Hide My Orders", "Me")
    val HIDE_AI_WEB = Feature("fakh_hide_ai_web", "Hide Tuya AI Web Version", "Me")
    val LIQUID_GLASS = Feature("fakh_liquid_glass", "Liquid Glass", "Appearance")
    val DARK_PANELS = Feature(
        "fakh_dark_panels", "Dark Device Panels", "Appearance", restart = false, default = false,
        description = "Force dark on device control panels that have no dark mode. Applies when you open a panel, and only in dark mode.",
    )
    val HIDE_ADS = Feature("fakh_hide_ads", "Hide ads", "Ads")
    val ROLLING_DOOR_WIDGET = Feature(
        "fakh_rolling_door_widget", "Rolling Door Widget", "Widget", restart = false, default = true,
        description = "Control your rolling door (Close / Pause / Open) from Home or Lock Screen without opening Smart Life.",
    )
}
