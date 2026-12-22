package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.dex.Opcode
import app.reseam.patch.dex.methodRef
import app.reseam.patch.dex.parameterTypes
import app.reseam.patch.dex.stringValue
import app.reseam.patch.settings.onChange
import app.reseam.patch.settings.section
import dev.syrup.tekelsilen.extension.bindings.DarkMode
import dev.syrup.tekelsilen.vodafone.settings.AppearanceSettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings

private const val PAINT = "Landroid/graphics/Paint;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val WEB_VIEW = "Landroid/webkit/WebView;"

/** How a web page is filled with a text, instead of an address. */
private val loadText = setOf("loadData", "loadDataWithBaseURL")

/** These load pages that are not texts of the app: ads, captchas and the payment pages of banks. */
private val otherPages = listOf("Lcom/netmera/", "Lcom/hcaptcha/", "Lcom/vodafone/selfservis/core/payment/")

/** Part of the page that the video player shows subtitles with. */
private const val SUBTITLES = "-webkit-user-select:none"

/** What is shown while the app starts. */
private const val START_THEME = "AppTheme.App.Starting"
private const val START_COLOR = "tekel_silen_start"

private const val FORCE_DARK = "android:forceDarkAllowed"

/**
 * Xiaomi phones only darken the apps that are turned on in a list in their settings, which a new app is not.
 * With this, they leave it to [FORCE_DARK] like all other phones.
 */
private const val XIAOMI_FORCE_DARK = "force_dark_google"

/** The theme that all light themes of the app are based on. */
private const val LIGHT_THEME = "Platform.AppCompat.Light"

/**
 * Pictures that the app has a night version of. Those are leftovers of a shared library that do not fit the app,
 * like a red background for cards.
 */
private val nightDrawables = listOf(
    "bg_red_button_rounded_corners",
    "bg_secondary_button_with_stroke_selector",
    "bg_tertiary_button_selector",
    "btn_red_primary_txt_color",
    "btn_secondary_stroke_txt_color",
    "ic_arrow_left",
    "ic_arrow_right_group_item",
    "ic_business_account",
    "ic_chevron_right",
    "ic_close",
    "ic_close_circle",
    "ic_personal_account",
    "ic_progress_step_active",
    "ic_progress_step_inactive",
    "ic_progress_step_selected",
    "ic_refresh",
    "ic_remove_user_success",
    "ic_step_active",
    "ic_step_inactive",
    "ic_step_selected",
    "ic_tick_solution_shakefinder_green",
    "ic_tobi_less_default_icon",
    "ic_toggle_off",
    "ic_toggle_on",
    "ic_warning_hi",
    "quick_action_background",
    "sub_tray_background_rounded",
    "sub_tray_locked_background_rounded",
    "vf_waves_red_selector",
)

val darkMode = patch(PatchStrings.darkMode) {
    description(PatchStrings.darkModeDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionAppearance, AppearanceSettings.darkMode))

    execute {
        // Since Android 12 the system keeps the app's own night mode, so a change applies to open screens too.
        onChange(AppearanceSettings.darkMode) { DarkMode.applySetting(activity) }
        resources.styleIn(LIGHT_THEME, "") { this[FORCE_DARK] = "true" }
        // The app turns it off again for most of its own themes.
        val themes = resources.names("style").filter { resources.styleItems(it, "v29")?.containsKey(FORCE_DARK) == true }
        check(themes.isNotEmpty()) { "No $FORCE_DARK found" }
        themes.forEach { resources.styleIn(it, "v29") { this[FORCE_DARK] = "true" } }

        manifest.edit {
            findByTag("application").single().appendChild(
                createElement("meta-data").apply {
                    this["android:name"] = XIAOMI_FORCE_DARK
                    this["android:value"] = "true"
                },
            )
        }

        nightDrawables.forEach { resources.addFile("drawable", it, resources.path("drawable", it), "night") }

        // The background is dark instead of red while the app starts. Afterwards, it shows an animated logo on it.
        resources.add("color", START_COLOR, "@color/red_approx")
        resources.addColor(START_COLOR, "#1b1b1b", "night")
        check("windowSplashScreenBackground" in resources.styleItems(START_THEME).orEmpty()) {
            "$START_THEME has no background"
        }
        resources.styleIn(START_THEME, "") { this["windowSplashScreenBackground"] = "@color/$START_COLOR" }
        val colors =
            startScreen.points("startColor") { field { owner(red.owner); name(red.name); type(Type.Long) } }
        check(colors.all.isNotEmpty()) { "The start screen is not red" }
        colors.forEach {
            captureAs("color").after { capture("color").assign(DarkMode.startColor(capture("color"))) }
        }
        log.info("Dark mode: ${startScreen.descriptor} reads ${red.descriptor} through the extension.")

        // At the start, the app sets the night mode of AppCompat to "always light". The extension decides instead.
        val setNightMode =
            appStart
                .points("setNightMode") { opcode(Opcode.SPUT); field { type(Type.Int) } }.single()
        val nightMode = setNightMode.field()
        setNightMode.after { setStatic(nightMode, DarkMode.watch(thisObject)) }
        log.info("Dark mode: ${appStart.descriptor} sets ${nightMode.descriptor} from the setting.")

        // Compose does not allow darkening, and it would not work well either. The colors are changed while drawing.
        composeCanvases.forEach { adaptPaints(it) }

        // The app shows some texts as small web pages, which Android does not darken either.
        val showTexts =
            methods("showTexts") {
                calls { owner(WEB_VIEW) }
                custom { otherPages.none { owner.startsWith(it) } }
                custom { instructions.none { SUBTITLES in it.stringValue.orEmpty() } }
            }.points("loadText") {
                where { methodRef?.let { it.definingClass == WEB_VIEW && it.name in loadText } == true }
            }
        check(showTexts.all.isNotEmpty()) { "No texts are shown as web pages" }
        showTexts.forEach { captureArgumentAs("page", 0).after { DarkMode.webText(capture("page")) } }
        log.info("Dark mode: ${showTexts.all.size} web texts are darkened.")
    }
}

/** How the extension adapts the paint of a call to Canvas. Null for calls that stay as they are. */
private fun adapter(name: String, parameters: List<String>): ExtMethod? =
    when {
        parameters.lastOrNull() != PAINT -> null
        name.startsWith("drawText") || name == "drawPosText" -> DarkMode.text
        name == "drawBitmap" && parameters.first() == BITMAP -> DarkMode.picture
        name == "drawPath" -> DarkMode.path
        name.startsWith("drawLine") -> DarkMode.line
        name in setOf("drawRect", "drawRoundRect", "drawCircle", "drawOval", "drawArc") -> DarkMode.shape
        else -> null
    }

/** Passes the paint of everything that a class draws through the extension. */
private fun PatchRuntime.adaptPaints(canvas: ClassTarget) {
    val draws =
        canvas.methods { calls { owner(CANVAS) } }.points("draw") {
            where { methodRef?.let { it.definingClass == CANVAS && adapter(it.name, it.parameterTypes) != null } == true }
        }
    check(draws.all.isNotEmpty()) { "${canvas.descriptor} does not draw anything" }
    log.info("Dark mode: ${draws.all.size} draw calls of ${canvas.descriptor} adapt their paint.")
    draws.forEach {
        val call = instruction.methodRef!!
        val adapt = adapter(call.name, call.parameterTypes)!!
        // Some also need to know what is drawn. The canvas itself is argument 0.
        val needsDrawn = adapt == DarkMode.picture || adapt == DarkMode.path
        captureArgumentAs("drawn", 1).captureArgumentAs("paint", call.parameterTypes.size).before {
            val paint = capture("paint")
            paint.assign(if (needsDrawn) adapt(capture("drawn"), paint) else adapt(paint))
        }
    }
}
