package io.github.ayushtnm.microg.sdk34

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourceFile
import io.github.ayushtnm.microg.core.COMPONENT_TAGS
import io.github.ayushtnm.microg.core.MANIFEST
import io.github.ayushtnm.microg.core.attributeOrNull
import io.github.ayushtnm.microg.core.childElements
import io.github.ayushtnm.microg.core.sha256
import io.github.ayushtnm.microg.core.since19
import org.w3c.dom.Document

private const val NAME = "android:name"
private const val GROUP = "android:permissionGroup"
private const val EXPORTED = "android:exported"
private const val SPECIAL = "android.permission.FOREGROUND_SERVICE_SPECIAL_USE"
private const val TYPE = "android:foregroundServiceType"
private const val MEDIA = "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"

/** The push connection and the services it starts. Android 14 has no closer type for a push client. */
private val pushServices =
    listOf(
        "org.microg.gms.checkin.CheckinService",
        "org.microg.gms.gcm.McsService",
        "org.microg.gms.gcm.GcmInGmsService",
        "org.microg.gms.findmydevice.gcm.GcmReceiverService",
        "org.microg.gms.auth.gcm.GcmReceiverService",
    )
private val legacyGroups =
    mapOf(
        "app.revanced.android.c2dm.permission.RECEIVE" to "android.permission-group.NETWORK",
        "app.revanced.android.c2dm.permission.SEND" to "android.permission-group.NETWORK",
        "app.revanced.android.gtalkservice.permission.GTALK_SERVICE" to "android.permission-group.MESSAGES",
    )

/** The exact decoded manifest before this stage, including every filter, guard and private entry. */
internal fun checkIntermediate(bytes: ByteArray) {
    val hash = sha256(bytes)
    val expected = since19("db26c4f46d784759979ef1d3e9dcffded408ce784ebfd352d66aaebe31c91ea5", "6814ad46541a39f2c4f94543b815679cb44d09a5be522f31d8f4e86309b72ec9")
    require(hash == expected) { "Unexpected pre-migration manifest $hash" }
}

/** Targets Android 14. Every edit is resolved before the first write. */
internal fun updateTargetSdk() {
    checkIntermediate(resourceFile(MANIFEST).readBytes())
    val edit = runtimePlan()
    document(MANIFEST).use { manifest ->
        val apply = manifestPlan(manifest)
        edit()
        apply()
    }
}

/** Pin the exact sorted bytes of the version's missing-exports.txt in the inventory without requiring a class-loader resource on Android. */
internal fun checkedExportKeys(keys: Set<String>): List<String> {
    require(keys.size == since19(66, 65))
    val sorted = keys.sorted()
    val ledger = sorted.joinToString("\n", postfix = "\n").encodeToByteArray()
    require(sha256(ledger) == since19("f72dc4143209318f6043ac3e70b32bb3061b94f0d89e4a27e46c1d6e932a84ca", "7c8dc37db80dc9df6dcca6f80c27cb3e34ca63fc9096426d9feaa346c4fa6278"))
    return sorted
}

/** Resolve all writes first. Even the permission addition is anchored to the single existing general request. */
internal fun manifestPlan(manifest: Document): () -> Unit {
    val root = manifest.documentElement
    val sdk = root.childElements("uses-sdk").single()
    require(sdk.getAttribute("android:minSdkVersion") == "19" && sdk.getAttribute("android:targetSdkVersion") == "29")
    val app = root.childElements("application").single()
    val components = app.childElements().filter { it.tagName in COMPONENT_TAGS }
    require(components.size == since19(227, 228) && components.distinctBy { it.tagName to it.getAttribute(NAME) }.size == components.size)
    val missing = components.filter { it.tagName != "provider" && it.attributeOrNull(EXPORTED) == null && it.childElements("intent-filter").isNotEmpty() }
    val writes =
        missing.associateBy {
            "${it.tagName} ${it.getAttribute(NAME)} ${it.childElements("intent-filter").size}"
        }
    val keys = checkedExportKeys(writes.keys)
    val groups =
        legacyGroups.map { (name, value) ->
            root.childElements("permission").single { it.getAttribute(NAME) == name }.also { require(it.getAttribute(GROUP) == value) }
        }
    val requests = root.childElements("uses-permission")
    require(requests.none { it.getAttribute(NAME) == MEDIA || it.getAttribute(NAME) == SPECIAL })
    val push =
        pushServices.map { name ->
            components.single { it.tagName == "service" && it.getAttribute(NAME) == name }.also { require(it.attributeOrNull(TYPE) == null) }
        }
    val foreground = requests.single { it.getAttribute(NAME) == "android.permission.FOREGROUND_SERVICE" }
    return {
        sdk.setAttribute("android:targetSdkVersion", "34")
        keys.forEach { writes.getValue(it).setAttribute(EXPORTED, "true") }
        groups.forEach { it.removeAttribute(GROUP) }
        push.forEach { it.setAttribute(TYPE, "specialUse") }
        for (name in listOf(MEDIA, SPECIAL)) {
            val permission = manifest.createElement("uses-permission")
            permission.setAttribute(NAME, name)
            root.insertBefore(permission, foreground.nextSibling)
        }
    }
}
