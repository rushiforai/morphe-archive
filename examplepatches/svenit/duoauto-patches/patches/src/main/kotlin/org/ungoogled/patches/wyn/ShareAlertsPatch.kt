package org.ungoogled.patches.wyn

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private const val PACKAGE = "com.wynauto.wyn"
private const val CALL = "Ltm/p;"
private const val RESULT = "Ltm/r;"
private const val BRIDGE = "Lorg/ungoogled/wyn/WynShareAlerts;"

internal val wynExtensionPatch = bytecodePatch {
    extendWith("extensions/wyn.mpe")
}

internal val wynCompatibility = Compatibility(
    name = "WYN",
    packageName = PACKAGE,
    apkFileType = ApkFileType.APKM,
    targets = listOf(AppTarget(version = "2.3.0", minSdk = 26)),
)

private val wynShareManifest = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0)
            for ((tag, name, actionName) in listOf(
                Triple("service", "ShareAlertsService", "BIND"),
                Triple("activity", "WynShareAlertsActivity", "REQUEST_ACCESS"),
            )) {
                val component = manifest.createElement(tag)
                component.setAttribute("android:name", "org.ungoogled.wyn.$name")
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
val wynShareAlertsPatch = bytecodePatch(
    name = "WYN Share Alerts",
    description = "Shares WYN's speed, speed limit and road alerts from its floating window or Android Auto with Maps Mod after permission is granted.",
    default = false,
) {
    compatibleWith(wynCompatibility)
    dependsOn(wynShareManifest, wynExtensionPatch)

    execute {
        val init = mutableClassDefBy("Lml/c;").methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Lkm/c;", "Landroid/content/Context;")
        } ?: throw PatchException("WYN car channel constructor was not found")
        val handler = mutableClassDefBy("Li4/g;").methods.singleOrNull {
            it.name == "onMethodCall" && it.parameterTypes.map(CharSequence::toString) == listOf(CALL, RESULT)
        } ?: throw PatchException("WYN car channel handler was not found")
        val overlayPlugin = mutableClassDefBy("Lbm/a;")
        val overlayHandler = overlayPlugin.methods.singleOrNull {
            it.name == "b" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/Object;", "Lns/a;")
        } ?: throw PatchException("WYN floating window messenger was not found")
        val call = mutableClassDefBy(CALL)
        if ((handler.implementation?.registerCount ?: 0) < 6 ||
            !call.fields.any { it.name == "a" && it.type == "Ljava/lang/String;" } ||
            !call.fields.any { it.name == "b" && it.type == "Ljava/lang/Object;" }) {
            throw PatchException("Unexpected WYN car channel layout")
        }
        if ((overlayHandler.implementation?.registerCount ?: 0) < 4 ||
            !overlayPlugin.fields.any { it.name == "b" && it.type == "Landroid/content/Context;" }) {
            throw PatchException("Unexpected WYN floating window messenger layout")
        }

        init.addInstructions(0, "invoke-static/range {p2 .. p2}, $BRIDGE->init(Landroid/content/Context;)V")
        handler.addInstructions(0, """
            move-object/from16 v0, p1
            iget-object v1, v0, $CALL->a:Ljava/lang/String;
            iget-object v0, v0, $CALL->b:Ljava/lang/Object;
            invoke-static {v1, v0}, $BRIDGE->onCarUpdate(Ljava/lang/String;Ljava/lang/Object;)V
        """)
        overlayHandler.addInstructions(0, """
            iget-object v0, p0, Lbm/a;->b:Landroid/content/Context;
            invoke-static {v0, p1}, $BRIDGE->onOverlayUpdate(Landroid/content/Context;Ljava/lang/Object;)V
        """)
    }
}
