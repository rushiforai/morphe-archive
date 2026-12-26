package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.jar.Manifest

// Shared plumbing behind Nezumi's Settings. Every patch with a settings row calls
// attachNezumiSettings, so whatever the page always needs (the bundle version, the update checker)
// is set up here, once per patching run, however many patches are selected.

private const val MAIN_APPLICATION = "Lcom/zing/zalo/MainApplication;"
private const val UPDATE_CHECKER_INSTALL = "$UPDATE_CHECKER->install(Landroid/content/Context;)V"
private const val NEZUMI_LOG_INSTALL = "$NEZUMI_LOG->install(Landroid/content/Context;)V"

/** Adds the Nezumi's Settings entry for the feature behind [methodName] to Zalo's settings screen. */
internal fun attachNezumiSettings(methodName: String) {
    installNezumiCore()
    // Which settings rows exist in this build; the search index only lists rows of applied features.
    bakeAppliedFeature(methodName)
    check(ZaloSettingsFingerprint.matchAll(1..1).size == 1)
    val settings = ZaloSettingsFingerprint.method
    if (settings.implementation!!.instructions.any {
        (it as? ReferenceInstruction)?.reference?.toString() ==
            "$NEZUMI_SETTINGS->$methodName(Landroid/view/View;Landroid/view/View;)V"
    }) return
    val privacyIndex = settings.implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.SGET &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "itemPrivacy"
    }
    check(privacyIndex >= 0)
    val lookup = settings.getInstruction<FiveRegisterInstruction>(privacyIndex + 1)
    check(lookup.opcode == Opcode.INVOKE_STATIC && lookup.registerCount == 2)
    val privacy = settings.getInstruction<OneRegisterInstruction>(privacyIndex + 2)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 2).opcode == Opcode.MOVE_RESULT_OBJECT)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 3).opcode == Opcode.CHECK_CAST)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 4).opcode == Opcode.IF_EQZ)
    check(settings.getInstruction<OneRegisterInstruction>(privacyIndex + 4).registerA == privacy.registerA)
    settings.addInstructions(privacyIndex + 5, "invoke-static {v${lookup.registerC}, v${privacy.registerA}}, $NEZUMI_SETTINGS->$methodName(Landroid/view/View;Landroid/view/View;)V")
    // Shared by every patch with a settings row, so attributed to shared code rather than one patch.
    registerTouched(PatchId.CORE, settings)
}

/**
 * Once per patching run (the injected call doubles as the marker): bakes the bundle version into
 * `NezumiBuildInfo.version()`, starts the update checker from `MainApplication.attachBaseContext`,
 * adds the browser `<queries>` the page's links need and the Hugeicons drawables its rows use, and
 * serves Google Maps from microG.
 */
internal fun installNezumiCore() {
    val attach = mainApplicationAttachBaseContext()
    if (attach.implementation!!.instructions.any {
        (it as? ReferenceInstruction)?.reference?.toString() == UPDATE_CHECKER_INSTALL
    }) return

    bakeStringStub(NEZUMI_BUILD_INFO, "version", nezumiBundleVersion())
    bakeStringStub(NEZUMI_BUILD_INFO, "releaseNotes", nezumiReleaseNotes())
    // The page's GitHub/report links and the update dialog open pages through Browser.open.
    // Done here rather than as a dependsOn of every settings-row patch; idempotent like browserQueriesPatch.
    addBrowserQueries()
    // The Hugeicons the page draws its rows with; same reasoning: once here, not per settings-row patch.
    addNezumiIcons()
    installMicroGMaps()
    // Nezumi's rows in Zalo's own Settings search; skipped as a whole (with a warning) when Zalo's search code differs.
    installNezumiSearch()

    // Right after the super call; after the bug log's install when that is already there, so
    // anything the checker logs at startup goes straight to the log file.
    var index = attachBaseContextSuperIndex(attach) + 1
    if ((attach.implementation!!.instructions.getOrNull(index) as? ReferenceInstruction)?.reference?.toString() == NEZUMI_LOG_INSTALL) {
        index++
    }
    attach.addInstructions(index, "invoke-static {p0}, $UPDATE_CHECKER_INSTALL")
    registerTouched(PatchId.CORE, attach)
}

/** `MainApplication.attachBaseContext(Context)`, where Nezumi's startup hooks go. */
internal fun mainApplicationAttachBaseContext(): MutableMethod =
    mutableClassDefBy(MAIN_APPLICATION).methods.single {
        it.name == "attachBaseContext" && it.parameterTypes == listOf("Landroid/content/Context;") && it.returnType == "V"
    }

/** Index of the `invoke-super ...attachBaseContext` call in [attach]. */
internal fun attachBaseContextSuperIndex(attach: MutableMethod): Int {
    val superIndex = attach.implementation!!.instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_SUPER &&
            ((instruction as ReferenceInstruction).reference as? MethodReference)?.name == "attachBaseContext"
    }
    check(superIndex >= 0) { "MainApplication.attachBaseContext super call not found" }
    return superIndex
}

/** Reads the bundle version from this patch bundle's own jar manifest. */
private fun nezumiBundleVersion(): String = runCatching {
    val loader = NezumiCoreMarker::class.java.classLoader
    loader.getResources("META-INF/MANIFEST.MF").toList().firstNotNullOfOrNull { url ->
        url.openStream().use { stream ->
            Manifest(stream).mainAttributes.takeIf { it.getValue("Name") == "Nezumi Patches" }?.getValue("Version")
        }
    }
}.getOrNull() ?: "unknown"

/** This bundle version's release notes (markdown), bundled by the releaseNotes Gradle task; empty when absent. */
private fun nezumiReleaseNotes(): String = runCatching {
    NezumiCoreMarker::class.java.getResourceAsStream("/nezumi/release-notes.md")?.use { it.readBytes().toString(Charsets.UTF_8) }
}.getOrNull().orEmpty()

private object NezumiCoreMarker
