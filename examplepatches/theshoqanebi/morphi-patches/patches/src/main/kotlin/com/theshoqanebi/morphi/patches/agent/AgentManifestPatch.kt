package com.theshoqanebi.morphi.patches.agent

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import org.w3c.dom.Node

internal const val AGENT = "com.theshoqanebi.morphi.agent"

/** The app's own component factory, which the agent passes everything on to. */
internal var originalFactory: String? = null
    private set

/**
 * Sockets need INTERNET, even on 127.0.0.1. From Android 17, two apps can only
 * talk over 127.0.0.1 if both declare the second one.
 */
private val permissions = listOf("android.permission.INTERNET", "android.permission.USE_LOOPBACK_INTERFACE")

internal val agentManifestPatch = resourcePatch {
    execute {
        originalFactory = null
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val app = manifest.children("application").singleOrNull()
                ?: throw PatchException("This app has no <application>, so there is nothing to start")
            if (app.children("provider").any { it.getAttribute("android:name") == "$AGENT.AgentProvider" }) {
                throw PatchException("This app already contains the agent. Patch the original APK instead")
            }
            val packageName = manifest.getAttribute("package")

            for (permission in permissions) {
                // One that is limited to old Android versions does not help here.
                val present = manifest.children("uses-permission").any {
                    it.getAttribute("android:name") == permission && !it.hasAttribute("android:maxSdkVersion")
                }
                if (!present) {
                    val element = document.createElement("uses-permission")
                    element.setAttribute("android:name", permission)
                    manifest.insertBefore(element, app)
                }
            }
            if (app.getAttribute("android:hasCode") == "false") app.setAttribute("android:hasCode", "true")

            app.add("provider", "android:name" to "$AGENT.AgentProvider", "android:exported" to "false") {
                setAttribute("android:authorities", "$packageName.morphi.agent")
                add("meta-data", "android:name" to "morphi.writable", "android:value" to "${allowChanges.value == true}")
            }
            val certificate = explorerCertificate.value
            if (!certificate.isNullOrEmpty()) {
                originalFactory = app.getAttribute("android:appComponentFactory").ifEmpty { null }?.let {
                    if (it.startsWith(".")) packageName + it else it
                }
                addWaking(app, packageName, certificate)
            }
        }
    }
}

/**
 * Lets Data Explorer start the agent alone, also for ZArchiver, in a process
 * without the app's own code.
 */
private fun addWaking(app: Element, packageName: String, certificate: String) {
    app.setAttribute("android:appComponentFactory", "$AGENT.AgentFactory")

    fun component(tag: String, name: String, action: String, more: Element.() -> Unit = {}) =
        app.add(
            tag,
            "android:name" to "$AGENT.$name",
            "android:exported" to "true",
            "android:process" to ":morphi",
        ) {
            // Otherwise a permission set for the whole app would apply.
            if (app.hasAttribute("android:permission")) setAttribute("android:permission", "")
            add("intent-filter") {
                add("action", "android:name" to "com.morphi.agent.action.$action")
                add("category", "android:name" to "android.intent.category.DEFAULT")
            }
            more()
        }

    component("activity", "WakeActivity", "WAKE") {
        setAttribute("android:theme", "@android:style/Theme.NoDisplay")
        setAttribute("android:excludeFromRecents", "true")
        add("meta-data", "android:name" to "morphi.explorer", "android:value" to certificate)
    }
    component("service", "KeepAliveService", "KEEP_ALIVE")
    component("provider", "FilesProvider", "FILES") {
        setAttribute("android:authorities", "$packageName.morphi.files")
    }
}

private fun Element.children(tag: String): List<Element> =
    (0 until childNodes.length).map(childNodes::item)
        .filter { it.nodeType == Node.ELEMENT_NODE && it.nodeName == tag }
        .map { it as Element }

private fun Element.add(tag: String, vararg attributes: Pair<String, String>, content: Element.() -> Unit = {}) {
    val element = ownerDocument.createElement(tag)
    for ((name, value) in attributes) element.setAttribute(name, value)
    appendChild(element)
    element.content()
}
