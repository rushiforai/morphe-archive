/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package cv.nguoiquanli.nqlpatches.patches.tuya.shared

import cv.nguoiquanli.nqlpatches.patches.tuya.shared.Feature
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TUYA_SMART = Compatibility(
        name = "Tuya Smart",
        packageName = "com.tuya.smart",
        signatures = setOf("93219fc273e2200f4adee5f7191dc656ba2a2d7b2ff5d24cd55c4b6155001e40"),
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF5A1F,
    )

    // The switches of the NQL Patches page, in the order it lists them, grouped by where they act.
    val HIDE_PLUS = Feature("nql_hide_plus", "Hide Plus button", "Home")
    val HIDE_RECOMMENDED = Feature("nql_hide_recommended", "Hide Recommended for you", "Home")
    val HIDE_AI_BAR = Feature("nql_hide_ai_bar", "Hide AI ask bar", "Home")
    val HIDE_NEARBY_POPUP = Feature(
        "nql_hide_nearby_popup", "Hide Nearby Devices popup", "Home", restart = false, default = false,
        description = "Opens a device without asking for the nearby devices permission.",
    )
    val HIDE_APP_CREATION = Feature(
        "nql_hide_app_creation", "Hide app creation", "Smart",
        description = "Hide app templates, My apps and the Create app menu item.",
    )
    val HIDE_EXPLORE = Feature("nql_hide_explore", "Hide Explore tab", "Navigation bar")
    val HIDE_TAB_LABELS = Feature("nql_hide_tab_labels", "Hide tab labels", "Navigation bar", default = false)
    val SWIPE_TABS = Feature("nql_swipe_tabs", "Swipe between tabs", "Navigation bar")
    val HIDE_REWARDS = Feature("nql_hide_rewards", "Hide Rewards Hub", "Me")
    val HIDE_ORDERS = Feature("nql_hide_orders", "Hide My Orders", "Me")
    val HIDE_AI_WEB = Feature("nql_hide_ai_web", "Hide Tuya AI Web Version", "Me")
    val LIQUID_GLASS = Feature("nql_liquid_glass", "Liquid Glass", "Appearance")
    val DARK_PANELS = Feature(
        "nql_dark_panels", "Dark Device Panels", "Appearance", restart = false, default = false,
        description = "Force dark on device control panels that have no dark mode. Applies when you open a panel, and only in dark mode.",
    )
    val HIDE_ADS = Feature("nql_hide_ads", "Hide ads", "Ads")
    val AI_REMINDERS = Feature("nql_ai_reminders", "Hide AI reminders", "Ads", restart = false)
}
