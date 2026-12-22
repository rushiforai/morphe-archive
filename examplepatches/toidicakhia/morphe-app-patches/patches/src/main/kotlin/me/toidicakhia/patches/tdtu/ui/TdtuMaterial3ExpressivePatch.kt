package me.toidicakhia.patches.tdtu.ui

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.shared.option.choiceOption
import me.toidicakhia.patches.tdtu.TDTU_BIT_M3E_UI
import me.toidicakhia.patches.tdtu.TDTU_M3E_HOST_TYPE
import me.toidicakhia.patches.tdtu.TDTU_MAIN_ACTIVITY_TYPE
import me.toidicakhia.patches.tdtu.addM3eOnBackPressedOverride
import me.toidicakhia.patches.tdtu.findFlutterFragmentActivityClass
import me.toidicakhia.patches.tdtu.findMethodOnClass
import me.toidicakhia.patches.tdtu.hookBeforeAllReturnVoid
import me.toidicakhia.patches.tdtu.setTdtuAppliedPatchBit
import me.toidicakhia.patches.tdtu.setTdtuConfigBoolean
import me.toidicakhia.patches.tdtu.setTdtuConfigInt
import me.toidicakhia.patches.tdtu.setTdtuConfigString
import me.toidicakhia.patches.tdtu.tdtuPrefsHookPatch
import me.toidicakhia.patches.tdtu.tdtuPrefsSetStringHookPatch
import me.toidicakhia.patches.tdtu.tdtuRuntimeConfigPatch
import me.toidicakhia.patches.tdtu.tdtuWindowHookPatch
import me.toidicakhia.patches.tdtu.validateInstanceVoidHook

internal fun hookM3eOnPostResume(method: MutableMethod) {
    validateInstanceVoidHook(method, emptyList(), "onPostResume")
    hookBeforeAllReturnVoid(
        method,
        "invoke-static/range {p0 .. p0}, $TDTU_M3E_HOST_TYPE->attachOrSync(Landroid/app/Activity;)V",
    )
}

internal fun hookM3eOnNewIntent(method: MutableMethod) {
    validateInstanceVoidHook(method, listOf("Landroid/content/Intent;"), "onNewIntent")
    hookBeforeAllReturnVoid(
        method,
        "invoke-static/range {p0 .. p1}, $TDTU_M3E_HOST_TYPE->onNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
    )
}

internal fun hookM3eOnActivityResult(method: MutableMethod) {
    validateInstanceVoidHook(method, listOf("I", "I", "Landroid/content/Intent;"), "onActivityResult")
    hookBeforeAllReturnVoid(
        method,
        "invoke-static/range {p0 .. p3}, $TDTU_M3E_HOST_TYPE->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)V",
    )
}

internal fun hookM3eOnRequestPermissionsResult(method: MutableMethod) {
    validateInstanceVoidHook(method, listOf("I", "[Ljava/lang/String;", "[I"), "onRequestPermissionsResult")
    hookBeforeAllReturnVoid(
        method,
        "invoke-static/range {p0 .. p3}, $TDTU_M3E_HOST_TYPE->onRequestPermissionsResult(Landroid/app/Activity;I[Ljava/lang/String;[I)V",
    )
}

@Suppress("unused")
val tdtuMaterial3ExpressivePatch = patch(
    name = "Material 3 Expressive UI",
    description = "Replaces the TDTU Student interface with a full native Android Material 3 Expressive redesign (floating pill nav, morphing FAB menu, expressive shapes, spring motion, dynamic/custom palettes, live schedule hero, barcode/QR Student ID wallet pass) with one-tap switch to Classic Flutter UI.",
    default = true,
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(
        tdtuRuntimeConfigPatch,
        tdtuWindowHookPatch,
        tdtuPrefsHookPatch,
        tdtuPrefsSetStringHookPatch,
    )

    val colorScheme by choiceOption(
        key = "colorScheme",
        default = "tdtu_expressive",
        values = linkedMapOf(
            "Dynamic (Material You)" to "dynamic",
            "TDTU Expressive" to "tdtu_expressive",
            "Botanical Sage" to "botanical_sage",
            "Sunset Iris" to "sunset_iris",
        ),
        title = "Color palette",
        description = "Material 3 Expressive tonal palette used across native surfaces, accents, and shapes.",
    )

    val themeMode by choiceOption(
        key = "themeMode",
        default = "follow_system",
        values = linkedMapOf(
            "Follow system" to "follow_system",
            "Dark" to "dark",
            "Light" to "light",
        ),
        title = "Theme mode",
        description = "Choose whether the expressive UI follows Android system dark mode or stays dark/light.",
    )

    val expressiveMotion by booleanOption(
        key = "expressiveMotion",
        default = true,
        title = "Expressive spring motion",
        description = "Enable damped spring animations, morphing shapes, and tactile corner-radius press feedback.",
    )

    val startInExpressiveUi by booleanOption(
        key = "startInExpressiveUi",
        default = true,
        title = "Start in Expressive UI",
        description = "Launch directly into the native Material 3 Expressive interface. You can switch to Classic Flutter UI anytime.",
    )

    val refreshIntervalMinutes by choiceOption(
        key = "refreshIntervalMinutes",
        default = "60",
        values = linkedMapOf(
            "15 minutes" to "15",
            "30 minutes" to "30",
            "1 hour (Default)" to "60",
            "3 hours" to "180",
            "6 hours" to "360",
            "24 hours" to "1440",
            "Manual only" to "0",
        ),
        title = "API refresh interval",
        description = "How often cached student data refreshes automatically in the background (default 1 hour). App launch always performs a non-destructive refresh.",
    )

    execute {
        val activityClass = findFlutterFragmentActivityClass()
        val onPostResumeMethod = findMethodOnClass(activityClass, "onPostResume", emptyList(), "V")
        val onNewIntentMethod = findMethodOnClass(
            activityClass,
            "onNewIntent",
            listOf("Landroid/content/Intent;"),
            "V",
        )
        val onActivityResultMethod = findMethodOnClass(
            activityClass,
            "onActivityResult",
            listOf("I", "I", "Landroid/content/Intent;"),
            "V",
        )
        val onRequestPermissionsResultMethod = findMethodOnClass(
            activityClass,
            "onRequestPermissionsResult",
            listOf("I", "[Ljava/lang/String;", "[I"),
            "V",
        )

        val mainActivityClass = mutableClassDefBy(TDTU_MAIN_ACTIVITY_TYPE)

        val allowedRefreshIntervals = setOf(0, 15, 30, 60, 180, 360, 1440)
        val parsedMinutes = refreshIntervalMinutes.toIntOrNull()?.takeIf { it in allowedRefreshIntervals } ?: 60

        setTdtuConfigBoolean("m3eUiEnabled", true)
        setTdtuConfigString("m3eColorScheme", colorScheme)
        setTdtuConfigString("m3eThemeMode", themeMode)
        setTdtuConfigBoolean("m3eExpressiveMotion", expressiveMotion == true)
        setTdtuConfigBoolean("m3eStartInExpressiveUi", startInExpressiveUi == true)
        setTdtuConfigInt("m3eRefreshIntervalMinutes", parsedMinutes)
        setTdtuAppliedPatchBit(TDTU_BIT_M3E_UI)

        hookM3eOnPostResume(onPostResumeMethod)
        hookM3eOnNewIntent(onNewIntentMethod)
        hookM3eOnActivityResult(onActivityResultMethod)
        hookM3eOnRequestPermissionsResult(onRequestPermissionsResultMethod)
        addM3eOnBackPressedOverride(mainActivityClass)
    }
}
