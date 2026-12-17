package app.template.patches.movinglife

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.MOVINGLIFE_COMPATIBILITY
import org.w3c.dom.Element

/**
 * Disables MovingLife's third-party telemetry and analytics SDKs (Umeng, Tencent Bugly,
 * and Facebook auto-initialization) while keeping BLE/Wi-Fi scales and local features intact.
 */
@Suppress("unused")
val movingLifeDisableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry & trackers",
    description = "Disables Umeng analytics, Tencent Bugly crash reporting, and Facebook auto-initialization in MovingLife.",
    default = true,
) {
    compatibleWith(MOVINGLIFE_COMPATIBILITY)

    dependsOn(
        resourcePatch {
            execute {
                document("AndroidManifest.xml").use { doc ->
                    val providers = doc.getElementsByTagName("provider")
                    for (i in 0 until providers.length) {
                        val el = providers.item(i) as? Element ?: continue
                        if (el.getAttribute("android:name") == "com.facebook.internal.FacebookInitProvider") {
                            el.setAttribute("android:enabled", "false")
                        }
                    }
                }
            }
        },
    )

    execute {
        val targetClasses = setOf(
            "Lcom/umeng/commonsdk/UMConfigure;",
            "Lcom/tencent/bugly/crashreport/CrashReport;",
        )
        val targetMethods = setOf("init", "preInit", "initCrashReport")

        targetClasses.forEach { type ->
            val mutableClass = mutableClassDefByOrNull(type) ?: return@forEach
            mutableClass.methods.forEach { method ->
                if (method.name in targetMethods && method.returnType == "V" && method.implementation != null) {
                    method.addInstruction(0, "return-void")
                }
            }
        }
    }
}
