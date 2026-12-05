package org.ungoogled.patches.vietmap

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val MAIN = "Lvn/vietmap/live/MainActivity;"
private const val CALL = "Lio/flutter/plugin/common/i;"
private const val RESULT = "Lio/flutter/plugin/common/j\$d;"
private const val BRIDGE = "Lorg/ungoogled/vietmap/ShareAlertsService;"
private const val NOTICE = "Lorg/ungoogled/vietmap/ShareAlertsActivity;"
private const val PACKAGE = "vn.vietmap.live"

internal val vietmapCompatibility = Compatibility(
    name = "VIETMAP LIVE",
    packageName = PACKAGE,
    apkFileType = ApkFileType.APKM,
    targets = listOf(AppTarget(version = "3.4.5", minSdk = 26)),
)

internal val vietmapExtensionPatch = bytecodePatch {
    extendWith("extensions/vietmap.mpe")
}

private val shareAlertsManifest = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            for ((tag, name, actionName) in listOf(
                Triple("service", "ShareAlertsService", "BIND"),
                Triple("activity", "ShareAlertsActivity", "REQUEST_ACCESS"),
            )) {
                val component = manifest.createElement(tag)
                component.setAttribute("android:name", "org.ungoogled.vietmap.$name")
                component.setAttribute("android:exported", "true")
                if (tag == "activity") {
                    component.setAttribute("android:theme", "@android:style/Theme.Material.Light.NoActionBar")
                    component.setAttribute("android:excludeFromRecents", "true")
                }
                val filter = manifest.createElement("intent-filter")
                filter.appendChild(manifest.createElement("action").apply {
                    setAttribute("android:name", "$PACKAGE.sharealerts.$actionName")
                })
                if (tag == "activity") {
                    filter.appendChild(manifest.createElement("category").apply {
                        setAttribute("android:name", "android.intent.category.DEFAULT")
                    })
                }
                component.appendChild(filter)
                application.appendChild(component)
            }
        }
    }
}

@Suppress("unused")
val vietmapShareAlertsPatch = bytecodePatch(
    name = "VIETMAP LIVE Share Alerts",
    description = "Shares the phone's driving alerts with Maps Mod after the user accepts the notice and grants access. " +
        "Vietmap Live Pro or Plus account required.",
    default = false,
) {
    compatibleWith(vietmapCompatibility)
    dependsOn(shareAlertsManifest, vietmapExtensionPatch)

    execute {
        val activity = mutableClassDefBy(MAIN)
        val handler = activity.methods.singleOrNull {
            it.name == "onMethodCall" && it.parameterTypes.map(CharSequence::toString) == listOf(CALL, RESULT)
        } ?: throw PatchException("VIETMAP LIVE Flutter method handler was not found")
        if ((handler.implementation?.registerCount ?: 0) < 6 ||
            !mutableClassDefBy(CALL).fields.any { it.name == "a" && it.type == "Ljava/lang/String;" } ||
            !mutableClassDefBy(CALL).fields.any { it.name == "b" && it.type == "Ljava/lang/Object;" }) {
            throw PatchException("Unexpected VIETMAP LIVE Flutter call layout")
        }
        handler.addInstructions(0, """
            move-object/from16 v0, p1
            iget-object v1, v0, $CALL->a:Ljava/lang/String;
            iget-object v2, v0, $CALL->b:Ljava/lang/Object;
            move-object/from16 v0, p0
            invoke-static {v0, v1, v2}, $BRIDGE->onPhoneUpdate(Landroid/content/Context;Ljava/lang/String;Ljava/lang/Object;)V
        """)
        val resume = activity.methods.singleOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("VIETMAP LIVE onResume was not found")
        resume.addInstructions(1, "invoke-static/range {p0 .. p0}, $NOTICE->showStartupNotice(Landroid/app/Activity;)V")
    }
}
