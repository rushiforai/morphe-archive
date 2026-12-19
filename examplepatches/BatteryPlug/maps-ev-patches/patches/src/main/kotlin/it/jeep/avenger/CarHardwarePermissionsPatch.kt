package it.jeep.avenger

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/** Car App Library hardware data (EnergyLevel, Mileage) needs these: the AA host checks them on the app. */
internal val carHardwarePermissionsPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            val nodes = doc.getElementsByTagName("uses-permission")
            val have = (0 until nodes.length).map { (nodes.item(it) as Element).getAttributeNS(ANDROID_NS, "name") }.toSet() +
                (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("android:name") }.toSet()
            for (p in listOf("com.google.android.gms.permission.CAR_FUEL", "com.google.android.gms.permission.CAR_MILEAGE")) {
                if (p !in have) root.appendChild(doc.createElement("uses-permission").apply { setAttributeNS(ANDROID_NS, "android:name", p) })
            }
        }
    }
}
