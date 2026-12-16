// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/EnablePinchToZoomPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraChoiceSpec
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraSubOptionSpec
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private const val CAPACITOR_CONFIG_PATH = "assets/capacitor.config.json"
internal val VALID_MAX_ZOOM_SCALES = setOf("3", "5", "8", "10")

private object CapacitorZoomJson {
    val existingKeyRegex = Regex(""""zoomEnabled"\s*:\s*(true|false)""")
}

internal fun isValidMaxZoomScale(value: String?): Boolean =
    value?.trim() in VALID_MAX_ZOOM_SCALES

internal fun pinchZoomBootstrapSnippet(defaultMaxScale: String = "5"): String {
    val safeScale = if (defaultMaxScale in VALID_MAX_ZOOM_SCALES) defaultMaxScale else "5"
    return """let a=globalThis.${AkiraRuntime.HELPER_GLOBAL},s="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no, viewport-fit=cover",mo=null,u=()=>{let sc=String(a?.v("${AkiraRuntime.SUBKEY_PINCH_ZOOM_MAX_SCALE}","$safeScale")||"$safeScale"),ms=/^(3|5|8|10)$/.test(sc)?sc:"$safeScale",z="width=device-width, initial-scale=1, maximum-scale="+ms+", user-scalable=yes, viewport-fit=cover",v=a?.g("${AkiraRuntime.KEY_ENABLE_PINCH_ZOOM}",!0)?z:s;try{document.querySelectorAll('meta[name="viewport"]').forEach(m=>{m.content!==v&&(m.content=v)})}finally{mo?.takeRecords?.()}},iv=n=>!!n&&("META"===n.nodeName&&"viewport"===n.name||n.childElementCount>0&&!!n.querySelector?.('meta[name="viewport"]')),hs=l=>{if(l)for(let i=0;i<l.length;i++)if(iv(l[i]))return!0;return!1},o=()=>{u(),!mo&&document.head&&globalThis.MutationObserver&&(mo=new MutationObserver(rs=>{rs.some(r=>"attributes"===r.type?"META"===r.target?.nodeName&&"viewport"===r.target.name:hs(r.addedNodes)||hs(r.removedNodes))&&u()}),mo.observe(document.head,{childList:!0,subtree:!0,attributes:!0,attributeFilter:["content"]}))};${AkiraRuntime.domReadyCall("o")},a?.sub(u)"""
}

internal val PINCH_ZOOM_BOOTSTRAP_SNIPPET: String = pinchZoomBootstrapSnippet("5")

internal fun enablePinchZoomToggle(defaultMaxScale: String = "5"): AkiraToggleSpec {
    val safeScale = if (defaultMaxScale in VALID_MAX_ZOOM_SCALES) defaultMaxScale else "5"
    return AkiraToggleSpec(
        key = AkiraRuntime.KEY_ENABLE_PINCH_ZOOM,
        title = "Pinch-to-zoom",
        description = "Allow two-finger zoom on lessons, code blocks, and quizzes",
        category = CATEGORY_INTERFACE,
        defaultEnabled = true,
        subOptions = listOf(
            AkiraSubOptionSpec(
                key = AkiraRuntime.SUBKEY_PINCH_ZOOM_MAX_SCALE,
                title = "Max zoom scale",
                defaultValue = safeScale,
                choices = listOf(
                    AkiraChoiceSpec("3x", "3"),
                    AkiraChoiceSpec("5x", "5"),
                    AkiraChoiceSpec("8x", "8"),
                    AkiraChoiceSpec("10x", "10"),
                ),
            ),
        ),
    )
}

internal val ENABLE_PINCH_ZOOM_TOGGLE: AkiraToggleSpec = enablePinchZoomToggle("5")

internal fun enableCapacitorZoomJson(rawJson: String): String {
    val trimmed = rawJson.trim()
    if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) {
        throw PatchException("Malformed JSON object in $CAPACITOR_CONFIG_PATH.")
    }
    val existingMatch = CapacitorZoomJson.existingKeyRegex.find(rawJson)
    if (existingMatch != null) {
        return rawJson.replaceRange(existingMatch.range, "\"zoomEnabled\": true")
    }
    val openBraceIdx = rawJson.indexOf('{')
    val separator = if (trimmed.substring(1, trimmed.length - 1).isBlank()) "" else ","
    return buildString(rawJson.length + 32) {
        append(rawJson, 0, openBraceIdx + 1)
        append("\n  \"zoomEnabled\": true")
        append(separator)
        append(rawJson, openBraceIdx + 1, rawJson.length)
    }
}

@Suppress("unused")
val enablePinchToZoomPatch = rawResourcePatch(
    name = "Enable pinch-to-zoom",
    description = "Enables native WebView zoom support in Capacitor and unlocks the HTML viewport meta tag so lessons, code blocks, and quizzes support two-finger pinch-to-zoom. Can be toggled and scaled live in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val maxZoomScale by stringOption(
        key = "maxZoomScale",
        default = "5",
        values = mapOf(
            "3x" to "3",
            "5x (Default)" to "5",
            "8x" to "8",
            "10x" to "10",
        ),
        title = "Max zoom scale",
        description = "Initial maximum zoom multiplier (3x, 5x, 8x, or 10x). Can also be adjusted live in Settings -> W3Schools patches.",
        validator = { isValidMaxZoomScale(it) },
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        if (CAPACITOR_CONFIG_PATH !in listApkEntries("assets/")) {
            throw PatchException("Missing $CAPACITOR_CONFIG_PATH in target APK.")
        }
        val configFile = get(CAPACITOR_CONFIG_PATH)
        val updatedConfig = enableCapacitorZoomJson(configFile.readText())
        configFile.writeText(updatedConfig)

        val resolvedScale = maxZoomScale?.trim()?.takeIf { it in VALID_MAX_ZOOM_SCALES } ?: "5"
        JsChunkWorkspace.registerToggle(enablePinchZoomToggle(resolvedScale))
        JsChunkWorkspace.registerBootstrapSnippet("enablePinchZoom", pinchZoomBootstrapSnippet(resolvedScale))
    }
}
