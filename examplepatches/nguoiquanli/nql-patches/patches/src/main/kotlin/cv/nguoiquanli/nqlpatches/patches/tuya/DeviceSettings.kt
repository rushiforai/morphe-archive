package cv.nguoiquanli.nqlpatches.patches.tuya

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.resourceFile

// GZL, WebView and native screens can inherit onCreate or run in a separate process.
// Register once in each process, before any of its activities are launched.
internal fun hookDeviceSettings(action: String) {
    val app = mutableClassDefByOrNull("Lcom/smart/app/SmartApplication;")
    val create = app?.methods?.singleOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    }
    val owner = "Lcv/nguoiquanli/nqlpatches/extension/tuya/DeviceSettings;"
    if (create != null) {
        create.addInstruction(0, "invoke-static/range {p0 .. p0}, $owner->$action(Landroid/app/Application;)V")
    } else {
        // Older variants may use a different application class.
        for (screen in listOf(
            "com/thingclips/smart/device_detail/DeviceDetailActivity",
            "com/thingclips/smart/panel/base/activity/ThingRCTSmartPanelActivity",
            "com/thingclips/smart/panel_webview/activity/SmartDeviceActivity",
            "com/gzl/smart/gzlminiapp/core/view/GZLActivity"
        )) {
            mutableClassDefByOrNull("L$screen;")?.methods?.firstOrNull {
                it.name == "onCreate" && it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
            }?.addInstruction(0, "invoke-static/range {p0 .. p0}, $owner->$action(Landroid/app/Activity;)V")
        }
    }
    val script = "nql-tuya-panel.js"
    val target = resourceFile("assets/$script", false)
    target.parentFile.mkdirs()
    requireNotNull(object {}.javaClass.getResourceAsStream("/tuya/$script")).use { input ->
        target.outputStream().use { input.copyTo(it) }
    }
}
