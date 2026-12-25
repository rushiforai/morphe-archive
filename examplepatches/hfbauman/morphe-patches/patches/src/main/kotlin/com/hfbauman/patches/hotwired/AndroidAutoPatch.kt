package com.hfbauman.patches.hotwired

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import com.hfbauman.patches.hotwired.HotWiredConstants.COMPATIBILITY_HOTWIRED
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val CAR_APP_SERVICE_CLASS = "com.hfbauman.morphe.extension.hotwired.HotWiredCarAppService"
private const val META_CAR_APP = "com.google.android.gms.car.application"
private const val META_MIN_CAR_API = "androidx.car.app.minCarApiLevel"

private val AppInfoCreateFingerprint = fingerprint {
    returns("Landroidx/car/app/AppInfo;")
    parameters("Landroid/content/Context;")
    custom { method, classDef ->
        classDef.type == "Landroidx/car/app/AppInfo;" && method.name == "create"
    }
}

@Suppress("DEPRECATION")
private val androidAutoResourcePatch = resourcePatch {
    execute {
        // 1. Write res/xml/automotive_app_desc.xml declaring template support for Android Auto.
        val xmlDir = get("res/xml", true)
        if (!xmlDir.exists()) {
            xmlDir.mkdirs()
        }
        val descFile = get("res/xml/automotive_app_desc.xml", true)
        descFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <automotiveApp>
                <uses name="template" />
            </automotiveApp>
            """.trimIndent() + "\n"
        )

        // 2. Register CarAppService and Android Auto metadata in AndroidManifest.xml.
        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element
                ?: error("AndroidManifest.xml is missing <application>")

            ensureMetaData(doc, appNode, META_CAR_APP, "android:resource", "@xml/automotive_app_desc")
            ensureMetaData(doc, appNode, META_MIN_CAR_API, "android:value", "1")
            ensureCarAppService(doc, appNode)
        }
    }
}

@Suppress("unused")
val androidAutoPatch = patch(
    name = "Android Auto support",
    description = "Adds an Android Auto IoT CarAppService to control paired HotWired heated gear zones (Off, Low, Med, High, Max, and -1/+1 steps) directly from your Android Auto head unit.",
    default = true
) {
    compatibleWith(COMPATIBILITY_HOTWIRED)

    dependsOn(androidAutoResourcePatch)
    extendWith("extensions/hotwired.mpe")

    execute {
        // Avoid Resources.NotFoundException on R.string.car_app_library_version (extension R IDs
        // are not in com.hotwired.mec's resources.arsc) by returning AppInfo directly.
        AppInfoCreateFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Landroidx/car/app/AppInfo;
                const/4 v1, 0x1
                invoke-static {}, Landroidx/car/app/versioning/CarAppApiLevels;->getLatest()I
                move-result v2
                const-string v3, "1.2.0"
                invoke-direct {v0, v1, v2, v3}, Landroidx/car/app/AppInfo;-><init>(IILjava/lang/String;)V
                return-object v0
            """
        )
    }
}

private fun ensureMetaData(
    doc: Document,
    appNode: Element,
    name: String,
    valueAttr: String,
    value: String
) {
    val existing = appNode.getElementsByTagName("meta-data")
    for (i in 0 until existing.length) {
        val el = existing.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") == name) {
            el.setAttribute(valueAttr, value)
            return
        }
    }
    val meta = doc.createElement("meta-data")
    meta.setAttribute("android:name", name)
    meta.setAttribute(valueAttr, value)
    appNode.appendChild(meta)
}

private fun ensureCarAppService(doc: Document, appNode: Element) {
    val services = appNode.getElementsByTagName("service")
    for (i in 0 until services.length) {
        val el = services.item(i) as? Element ?: continue
        if (el.getAttribute("android:name") == CAR_APP_SERVICE_CLASS) {
            return
        }
    }

    val service = doc.createElement("service")
    service.setAttribute("android:name", CAR_APP_SERVICE_CLASS)
    service.setAttribute("android:exported", "true")

    val intentFilter = doc.createElement("intent-filter")

    val action = doc.createElement("action")
    action.setAttribute("android:name", "androidx.car.app.CarAppService")
    intentFilter.appendChild(action)

    val category = doc.createElement("category")
    category.setAttribute("android:name", "androidx.car.app.category.IOT")
    intentFilter.appendChild(category)

    service.appendChild(intentFilter)
    appNode.appendChild(service)
}
