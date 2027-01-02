package me.toidicakhia.patches.util

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val NETWORK_SECURITY_CONFIG = "network_security_config.xml"

private fun Element.directChildElements(tagName: String): List<Element> = (0 until childNodes.length)
    .mapNotNull { childNodes.item(it) as? Element }
    .filter { it.tagName == tagName }

/** Adds or updates a `<meta-data>` value under the manifest's application element. */
internal fun Document.addMetaData(name: String, value: String) {
    val application = getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("$ANDROID_MANIFEST has no application element")

    for (node in application.directChildElements("meta-data")) {
        if (node.attributes?.getNamedItem("android:name")?.nodeValue == name) {
            node.removeAttribute("android:resource")
            node.setAttribute("android:value", value)
            return
        }
    }

    val metaData = createElement("meta-data")
    metaData.setAttribute("android:name", name)
    metaData.setAttribute("android:value", value)
    application.appendChild(metaData)
}

/**
 * Registers an `<activity>` under `<application>` unless a direct `<activity>` child with
 * [name] is already declared.
 */
internal fun Document.addActivity(
    name: String,
    exported: Boolean = false,
    theme: String? = null,
    label: String? = null,
    screenOrientation: String? = null,
) {
    val application = getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("$ANDROID_MANIFEST has no application element")
    for (child in application.directChildElements("activity")) {
        if (child.getAttribute("android:name") == name ||
            child.getAttributeNS(ANDROID_NS, "name") == name
        ) {
            return
        }
    }
    val useNs = documentElement?.lookupNamespaceURI("android") == ANDROID_NS
    fun Element.setAndroidAttr(attr: String, value: String) {
        if (useNs) {
            setAttributeNS(ANDROID_NS, "android:$attr", value)
        } else {
            setAttribute("android:$attr", value)
        }
    }
    val activity = createElement("activity").apply {
        setAndroidAttr("name", name)
        setAndroidAttr("exported", exported.toString())
        if (label != null) setAndroidAttr("label", label)
        if (screenOrientation != null) setAndroidAttr("screenOrientation", screenOrientation)
        if (theme != null) setAndroidAttr("theme", theme)
    }
    application.appendChild(activity)
}

/**
 * Ensures [block] has direct `<trust-anchors>` element(s) trusting user-added CAs with
 * `overridePins="true"`. Preserves stock `<certificates src="system"/>` when `<trust-anchors>`
 * is newly created or has no non-`user` certificates (e.g., empty or user-only), without
 * widening explicit pinned blocks such as `@raw/...` to trust system CAs.
 * Returns the number of `<trust-anchors>` elements updated (or created when [createIfMissing] is `true`).
 */
internal fun Document.ensureBlockTrustAnchors(block: Element, createIfMissing: Boolean = true): Int {
    val existingAnchors = block.directChildElements("trust-anchors")
    val createdNew = existingAnchors.isEmpty() && createIfMissing
    val targetAnchors = if (existingAnchors.isNotEmpty()) {
        existingAnchors
    } else if (createIfMissing) {
        val created = createElement("trust-anchors")
        block.appendChild(created)
        listOf(created)
    } else {
        emptyList()
    }

    for (anchors in targetAnchors) {
        val certs = anchors.directChildElements("certificates")
        val hasNonUserCert = certs.any {
            val src = it.getAttribute("src")
            src.isNotBlank() && src != "user"
        }
        if (createdNew || !hasNonUserCert) {
            val systemCert = createElement("certificates").apply {
                setAttribute("src", "system")
            }
            val firstChild = anchors.firstChild
            if (firstChild != null) {
                anchors.insertBefore(systemCert, firstChild)
            } else {
                anchors.appendChild(systemCert)
            }
        }
        val userCert = certs
            .firstOrNull { it.getAttribute("src") == "user" }
            ?: createElement("certificates").also {
                it.setAttribute("src", "user")
                anchors.appendChild(it)
            }
        userCert.setAttribute("overridePins", "true")
    }
    return targetAnchors.size
}

/**
 * Ensures `<base-config>` and `<domain-config>` blocks trust user-added CAs with `overridePins="true"`.
 * When [createIfMissing] is `true`, creates missing direct `<trust-anchors>` children with
 * `<certificates src="system"/>` before `<certificates src="user" overridePins="true"/>`.
 */
internal fun Document.addUserTrustAnchors(createIfMissing: Boolean = true) {
    val root = documentElement
        ?: throw PatchException("$NETWORK_SECURITY_CONFIG has no root element")

    val configBlocks = buildList {
        for (tag in listOf("base-config", "domain-config")) {
            val nodes = root.getElementsByTagName(tag)
            for (index in 0 until nodes.length) {
                (nodes.item(index) as? Element)?.let(::add)
            }
        }
    }
    if (configBlocks.isEmpty()) {
        throw PatchException("$NETWORK_SECURITY_CONFIG has no base-config or domain-config element")
    }

    var anchorCount = 0
    for (block in configBlocks) {
        anchorCount += ensureBlockTrustAnchors(block, createIfMissing)
    }

    if (!createIfMissing && anchorCount == 0) {
        throw PatchException("$NETWORK_SECURITY_CONFIG has no trust-anchors element")
    }
}

/**
 * Configures the app's network security config to trust user-added CAs with `overridePins="true"`.
 * Updates an existing `@xml/...` config referenced by the manifest (or an existing
 * `res/xml/[defaultConfigName].xml`) via [addUserTrustAnchors], or creates
 * `res/xml/[defaultConfigName].xml` and points `AndroidManifest.xml` at it while preserving
 * `android:usesCleartextTraffic` (falling back to [fallbackCleartext] or `false` when unset).
 */
internal fun trustUserCertificatesConfig(defaultConfigName: String,
    fallbackCleartext: Boolean? = null) {
    var configPath: String? = null
    var cleartextPermitted = false

    document(ANDROID_MANIFEST).use { manifest ->
        val application = manifest.getElementsByTagName("application").item(0) as? Element
            ?: throw PatchException("$ANDROID_MANIFEST has no application element")
        cleartextPermitted = when (application.getAttribute("android:usesCleartextTraffic").trim()) {
            "true" -> true
            "false" -> false
            else -> fallbackCleartext ?: false
        }

        val existingAttr = application.getAttribute("android:networkSecurityConfig").trim()
        if (existingAttr.startsWith("@xml/")) {
            val existingPath = "res/xml/${existingAttr.removePrefix("@xml/")}.xml"
            if (resourceFile(existingPath).exists()) {
                configPath = existingPath
            }
        }
        if (configPath == null) {
            application.setAttribute("android:networkSecurityConfig", "@xml/$defaultConfigName")
        }
    }

    val targetPath = configPath ?: "res/xml/$defaultConfigName.xml"
    val targetFile = resourceFile(targetPath)
    if (targetFile.exists()) {
        document(targetPath).use { config ->
            config.addUserTrustAnchors(createIfMissing = true)
        }
    } else {
        targetFile.parentFile?.mkdirs()
        targetFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <network-security-config>
                <base-config cleartextTrafficPermitted="$cleartextPermitted">
                    <trust-anchors>
                        <certificates src="system" />
                        <certificates src="user" overridePins="true" />
                    </trust-anchors>
                </base-config>
            </network-security-config>
            """.trimIndent() + "\n",
        )
    }
}

/** Adds a `uses-permission` entry unless one with [name] already exists. */
internal fun Document.addPermission(name: String) {
    val permissions = getElementsByTagName("uses-permission")
    for (index in 0 until permissions.length) {
        val permission = permissions.item(index)
        if (permission.attributes?.getNamedItem("android:name")?.nodeValue == name) {
            return
        }
    }

    val rooted = documentElement ?: throw PatchException("$ANDROID_MANIFEST has no root element")
    val usesPermission = createElement("uses-permission")
    usesPermission.setAttribute("android:name", name)
    val application = getElementsByTagName("application").item(0)
    if (application != null) {
        rooted.insertBefore(usesPermission, application)
    } else {
        rooted.appendChild(usesPermission)
    }
}

/** Removes the `uses-permission` entries named in [names]. */
internal fun Document.removePermissions(names: Set<String>) {
    val permissions = getElementsByTagName("uses-permission")
    for (index in permissions.length - 1 downTo 0) {
        val permission = permissions.item(index)
        if (permission.attributes?.getNamedItem("android:name")?.nodeValue in names) {
            permission.parentNode.removeChild(permission)
        }
    }
}
