// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/CustomTextSizePatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraChoiceSpec
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraSubOptionSpec
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private const val PATCH_NAME = "Custom text size"
internal val VALID_TEXT_SCALES = setOf("0.85", "1", "1.15", "1.3", "system")

private val TEXT_ZOOM_EFFECT_REGEX = Regex(
    """(function\(\)\{)(if\(!($IDENT)\.Capacitor\.isNativePlatform\(\)\|\|"ios"!==\3\.Capacitor\.getPlatform\(\)\)return\(\)=>\{\};let $IDENT=async\(\)=>\{try\{let\{value:$IDENT\}=await ($IDENT)\.getPreferred\(\);await \4\.set\(\{value:Math\.min\($IDENT,1\.2\)\}\)\}catch\($IDENT\)\{console\.warn\("\[TextZoom\] failed to apply cap",$IDENT\)\}\};[\s\S]{0,240}?removeEventListener\("visibilitychange",$IDENT\)\}\})(\(\))""",
)

internal fun isValidTextScale(value: String?): Boolean =
    value?.trim() in VALID_TEXT_SCALES

internal fun customTextSizeToggle(defaultScale: String = "1.15"): AkiraToggleSpec {
    val safeScale = if (defaultScale in VALID_TEXT_SCALES) defaultScale else "1.15"
    return AkiraToggleSpec(
        key = AkiraRuntime.KEY_CUSTOM_TEXT_SIZE,
        title = "Custom text size",
        description = "Scale WebView text natively via Android TextZoom",
        category = CATEGORY_INTERFACE,
        defaultEnabled = true,
        subOptions = listOf(
            AkiraSubOptionSpec(
                key = AkiraRuntime.SUBKEY_CUSTOM_TEXT_SCALE,
                title = "Text scale",
                defaultValue = safeScale,
                choices = listOf(
                    AkiraChoiceSpec("85%", "0.85"),
                    AkiraChoiceSpec("100%", "1"),
                    AkiraChoiceSpec("115%", "1.15"),
                    AkiraChoiceSpec("130%", "1.3"),
                    AkiraChoiceSpec("System", "system"),
                ),
            ),
        ),
    )
}

internal val CUSTOM_TEXT_SIZE_TOGGLE: AkiraToggleSpec = customTextSizeToggle("1.15")

internal fun customTextSizeRules(defaultScale: String = "1.15"): List<ChunkRule> {
    val safeScale = if (defaultScale in VALID_TEXT_SCALES) defaultScale else "1.15"
    val enabledCheck = AkiraRuntime.enabledExpr(
        AkiraRuntime.KEY_CUSTOM_TEXT_SIZE,
        defaultEnabled = true,
    )
    val scaleExpr = AkiraRuntime.stringExpr(
        AkiraRuntime.SUBKEY_CUSTOM_TEXT_SCALE,
        safeScale,
    )
    return listOf(
        ChunkRule(
            id = "CustomTextSize.nativeTextZoom",
            prefilter = { it.contains("[TextZoom] failed to apply cap") },
            regex = TEXT_ZOOM_EFFECT_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                val capMod = match.groupValues[3]
                val tzPlugin = match.groupValues[4]
                val fallbackNum = if (safeScale == "system") "1" else safeScale
                "function(){" +
                    "if(!$capMod.Capacitor.isNativePlatform())return()=>{};" +
                    "let __p=$capMod.Capacitor.getPlatform()," +
                    "__apply=async()=>{" +
                    "try{" +
                    "if(!$enabledCheck){" +
                    "if(\"ios\"===__p){let{value:__v}=await $tzPlugin.getPreferred();await $tzPlugin.set({value:Math.min(__v,1.2)})}" +
                    "else await $tzPlugin.set({value:1});" +
                    "return}" +
                    "let __sc=String($scaleExpr);" +
                    "if(\"system\"===__sc){let{value:__v}=await $tzPlugin.getPreferred();await $tzPlugin.set({value:__v});return}" +
                    "let __n=Number(__sc);" +
                    "await $tzPlugin.set({value:Number.isFinite(__n)&&__n>=.75&&__n<=1.5?__n:$fallbackNum})" +
                    "}catch(__e){console.warn(\"[TextZoom] failed to apply scale\",__e)}" +
                    "};" +
                    "__apply();" +
                    "let __vis=()=>{\"visible\"===document.visibilityState&&__apply()}," +
                    "__unsub=globalThis.${AkiraRuntime.HELPER_GLOBAL}?.sub(__apply);" +
                    "return document.addEventListener(\"visibilitychange\",__vis)," +
                    "()=>{document.removeEventListener(\"visibilitychange\",__vis),__unsub?.()}" +
                    "}()"
            },
        ),
    )
}

@Suppress("unused")
val customTextSizePatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Enables Android's native Capacitor TextZoom plugin (85%, 100%, 115%, 130%, or System font size) with live switching in Settings -> W3Schools patches. Note: fixed-height pixel buttons may clip at 130%.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val textScale by stringOption(
        key = "textScale",
        default = "1.15",
        values = mapOf(
            "85% (Compact)" to "0.85",
            "100% (Default)" to "1",
            "115% (Large)" to "1.15",
            "130% (Extra large)" to "1.3",
            "System font size" to "system",
        ),
        title = "Text scale",
        description = "Initial WebView text scale (can also be adjusted live in Settings -> W3Schools patches).",
        validator = { isValidTextScale(it) },
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val resolvedScale = textScale?.trim()?.takeIf { it in VALID_TEXT_SCALES } ?: "1.15"
        JsChunkWorkspace.registerToggle(customTextSizeToggle(resolvedScale))
        JsChunkWorkspace.registerRules(PATCH_NAME, customTextSizeRules(resolvedScale))
    }
}
