package dev.syrup.tekelsilen.vodafone.settings

import app.reseam.patch.settings.Choice
import app.reseam.patch.settings.SettingsGroup
import app.reseam.patch.settings.Slider
import app.reseam.patch.settings.Vector
import app.reseam.patch.settings.choice
import app.reseam.patch.settings.note
import app.reseam.patch.settings.number
import app.reseam.patch.settings.text
import app.reseam.patch.settings.toggle

object HomeSettings : SettingsGroup(VodafoneStrings) {
    val usageOnHome by toggle(default = true, key = "usage_on_home", icon = Vector.lucide("gauge"))
    val wheelOnHome by toggle(default = true, key = "wheel_on_home", icon = Vector.lucide("ferris-wheel"))
    val hideHomePromotions by toggle(default = true, key = "hide_home_promotions", icon = Vector.lucide("megaphone-off"))
    val hideCategories by toggle(default = true, key = "hide_categories", icon = Vector.lucide("layout-grid"))
}

object AdSettings : SettingsGroup(VodafoneStrings) {
    val disablePopups by toggle(default = true, key = "disable_popups", icon = Vector.lucide("app-window"))
    val hideAccountPromotions by toggle(default = true, key = "hide_account_promotions", icon = Vector.lucide("user"))
    val hideTariffBanners by toggle(default = true, key = "hide_tariff_banners", icon = Vector.lucide("receipt"))
    val hideUsageBanner by toggle(default = true, key = "hide_usage_banner", icon = Vector.lucide("chart-pie"))
}

object MenuSettings : SettingsGroup(VodafoneStrings) {
    val hideAdvantages by toggle(default = true, key = "hide_advantages", icon = Vector.lucide("gift"))
    val hideDigitalServices by toggle(default = true, key = "hide_digital_services", icon = Vector.lucide("tv"))
    val cleanShortcuts by toggle(default = true, key = "clean_shortcuts", icon = Vector.lucide("square-arrow-out-up-right"))
}

object OtherSettings : SettingsGroup(VodafoneStrings) {
    val usedAmounts by toggle(default = true, key = "used_amounts", icon = Vector.lucide("chart-no-axes-column"))
    val hideTobi by toggle(default = true, key = "hide_tobi", icon = Vector.lucide("bot-off"))
    val tariffNotifications by toggle(default = true, key = "tariff_notifications", icon = Vector.lucide("bell"))
    val skipHappyAnimation by toggle(default = true, key = "skip_happy_animation", icon = Vector.lucide("fast-forward"))
    val usageColors by toggle(default = true, key = "usage_colors", icon = Vector.lucide("palette"))
}

object WidgetSettings : SettingsGroup(VodafoneStrings) {
    /** The patch adds a background for each step. */
    const val OPACITY_STEP = 10

    /** How solid the background of every widget is. */
    val widgetOpacity by number(
        default = 100.0,
        slider = Slider(0.0, 100.0, OPACITY_STEP.toDouble(), "%"),
        key = "widget_opacity",
        icon = Vector.lucide("blend"),
    )
    val widgetInternet by toggle(default = true, key = "widget_internet", icon = Vector.lucide("globe"))
    val widgetMinutes by toggle(default = true, key = "widget_minutes", icon = Vector.lucide("phone"))
    val widgetSms by toggle(default = true, key = "widget_sms", icon = Vector.lucide("message-square"))
    val widgetAddOns by toggle(default = true, key = "widget_add_ons", icon = Vector.lucide("package-plus"))

    /** A toggle for each add-on package of the line, which the patch draws. */
    val widgetAddOnList by note(key = "widget_add_on_list")

    /** Whether widgets that are one row high fill up like tanks instead of showing rings. */
    val widgetFilled by toggle(default = false, key = "widget_filled", icon = Vector.lucide("droplet"))

    /** The add-on packages that are turned off, one product id per line. New packages are on. */
    val widgetHiddenAddOns by text(default = "", multiline = true, key = "widget_hidden_add_ons")
}

object PrivacySettings : SettingsGroup(VodafoneStrings) {
    val blockTrackers by toggle(default = true, key = "block_trackers", icon = Vector.lucide("shield"))
}

object AppearanceSettings : SettingsGroup(VodafoneStrings) {
    const val SYSTEM = "system"
    const val LIGHT = "light"
    const val DARK = "dark"

    val darkMode by choice(
        default = SYSTEM,
        choices = listOf(
            Choice(SYSTEM, VodafoneStrings.darkModeSystem),
            Choice(LIGHT, VodafoneStrings.darkModeLight),
            Choice(DARK, VodafoneStrings.darkModeDark),
        ),
        key = "dark_mode",
        icon = Vector.lucide("moon"),
    )
}
