package app.aj.cubes.patches.shared.debuggable

import app.morphe.patcher.patch.resourcePatch

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

@Suppress("unused")
val enableDebuggablePatch = resourcePatch(
    name = "Enable debuggable",
    description = "Sets android:debuggable=\"true\" in AndroidManifest.xml.",
    default = false,
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) ?: return@use
            val attributes = application.attributes
            val attr = attributes.getNamedItemNS(ANDROID_NAMESPACE, "debuggable")
                ?: attributes.getNamedItem("android:debuggable")
                ?: document.createAttributeNS(ANDROID_NAMESPACE, "android:debuggable")
                    .also(attributes::setNamedItemNS)
            attr.nodeValue = "true"
        }
    }
}
