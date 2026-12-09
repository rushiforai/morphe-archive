// patches/src/main/kotlin/app/zaxor/patches/capcut/editor/CapCutWaveRPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 4 Policy-Clean Wave R Creator Ergonomics Patches for CapCut X0R

package app.zaxor.patches.capcut.editor

import app.morphe.patcher.patch.patch
import app.zaxor.patches.capcut.settings.capcutSettingsMenuPatch
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_DRAFTS
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_EDITOR
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_PRIVACY
import app.zaxor.patches.capcut.shared.CapCutConstants.COMPATIBILITY_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_FILE
import app.zaxor.patches.capcut.shared.CapCutFeatureId
import app.zaxor.patches.capcut.shared.markCapCutFeatureApplied

@Suppress("unused")
val capcutMonochromeLumaCheckPatch = patch(
    name = "B&W luminance contrast check mode",
    description = "Applies a hardware-accelerated grayscale filter inside Editor and Preview screens to inspect exposure balance and luminance contrast (never baked into exports).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.MONOCHROME_LUMA_CHECK) }
}

@Suppress("unused")
val capcutCustomUiFontScalePatch = patch(
    name = "Custom UI font scale for dense timelines",
    description = "Scales CapCut interface typography between 85% and 125% for cleaner multi-track labels on compact screens without changing system font settings.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.CUSTOM_UI_FONT_SCALE) }
}

@Suppress("unused")
val capcutPerAppProxyRouterPatch = patch(
    name = "Per-app HTTP & SOCKS5 proxy router",
    description = "Routes in-app Java HTTP/HTTPS/SOCKS5 requests through a custom proxy host and port while bypassing localhost cleanly without root.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PER_APP_PROXY_ROUTER) }
}

@Suppress("unused")
val capcutRenderSessionLedgerPatch = patch(
    name = "Offline editing & render session ledger",
    description = "Tracks daily offline editing sessions, cumulative timeline minutes, and completed export timings locally inside CapCut X0R with zero telemetry.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.RENDER_SESSION_LEDGER) }
}
