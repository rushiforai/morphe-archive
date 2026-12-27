package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Shared by the patches that use Shizuku; it runs once however many of them are selected. */
internal val shizukuClient = patch {
    dependsOn(analyzedBuildCheck)
    execute { document("AndroidManifest.xml").use { ShizukuClient.declare(it) } }
}

internal object ShizukuClient {
    const val permission = "moe.shizuku.manager.permission.API_V23"
    const val provider = "rikka.shizuku.ShizukuProvider"
    private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

    /** Declares what an app needs to be a Shizuku client. */
    fun declare(manifest: Document) {
        val application = manifest.getElementsByTagName("application").let { if (it.length == 1) it.item(0) else null }
        val names = listOf("uses-permission", "provider").flatMap { tag ->
            val nodes = manifest.getElementsByTagName(tag)
            (0 until nodes.length).map { (nodes.item(it) as Element).getAttributeNS(ANDROID_NS, "name") }
        }
        if (application == null || permission in names || provider in names) {
            throw PatchException("Unexpected Niagara manifest; the input is not the analyzed original.")
        }
        fun element(tag: String, vararg attributes: Pair<String, String>) = manifest.createElement(tag).apply {
            attributes.forEach { (name, value) -> setAttributeNS(ANDROID_NS, "android:$name", value) }
        }
        manifest.documentElement.insertBefore(
            element("uses-permission", "name" to permission), manifest.documentElement.firstChild,
        )
        application.appendChild(element("meta-data", "name" to "moe.shizuku.client.V3_SUPPORT", "value" to "true"))
        // Only the shell user and the system hold this permission.
        application.appendChild(element(
            "provider",
            "name" to provider,
            "authorities" to "${NiagaraBuild.packageName}.shizuku",
            "enabled" to "true",
            "exported" to "true",
            "multiprocess" to "false",
            "permission" to "android.permission.INTERACT_ACROSS_USERS_FULL",
        ))
    }
}
