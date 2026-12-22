/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.httpmock

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.HTTPMOCK_COMPATIBILITY
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val EXTRA_ACTIVITY_CLASS = "me.toidicakhia.extension.httpmock.HttpMockExtraActivity"
private const val EXTRA_PROVIDER_CLASS = "me.toidicakhia.extension.httpmock.HttpMockExtraInitializer"
private const val EXTRA_PROVIDER_AUTHORITY = "com.anetcapture.mock.httpmock.extra"
private const val EXTRA_DEEP_LINK_SCHEME = "httpsniffer"
private const val EXTRA_DEEP_LINK_HOST = "extra"
private const val EXTRA_DEEP_LINK_PATH = "/open"

private object ExtraPanelSession {
    private val lock = Any()

    @Volatile
    private var _manifestRequested: Boolean = false

    var manifestRequested: Boolean
        get() = synchronized(lock) { _manifestRequested }
        set(value) = synchronized(lock) { _manifestRequested = value }

    fun reset() = synchronized(lock) {
        _manifestRequested = false
    }
}

private fun Element.setAndroidAttr(localName: String, value: String) {
    val root = ownerDocument?.documentElement
    val useNamespace = root?.lookupNamespaceURI("android") == ANDROID_NS ||
        hasAttributeNS(ANDROID_NS, localName)
    if (useNamespace) {
        setAttributeNS(ANDROID_NS, "android:$localName", value)
    } else {
        setAttribute("android:$localName", value)
    }
}

private fun Element.androidAttr(localName: String): String {
    val prefixed = getAttribute("android:$localName")
    if (prefixed.isNotEmpty()) return prefixed
    return getAttributeNS(ANDROID_NS, localName)
}

private fun Element.findDirectChild(tagName: String, androidName: String): Element? {
    for (index in 0 until childNodes.length) {
        val child = childNodes.item(index) as? Element ?: continue
        if (child.tagName == tagName && child.androidAttr("name") == androidName) {
            return child
        }
    }
    return null
}

internal fun applyExtraPanelManifest(document: Document) {
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("HTTP Sniffer Extra: AndroidManifest.xml has no application element")

    if (application.findDirectChild("activity", EXTRA_ACTIVITY_CLASS) == null) {
        val activity = document.createElement("activity").apply {
            setAndroidAttr("name", EXTRA_ACTIVITY_CLASS)
            setAndroidAttr("exported", "true")
            setAndroidAttr("excludeFromRecents", "true")
            setAndroidAttr("launchMode", "singleTop")
            setAndroidAttr("taskAffinity", "")
            setAndroidAttr("theme", "@android:style/Theme.Translucent.NoTitleBar")
        }
        val intentFilter = document.createElement("intent-filter")
        intentFilter.appendChild(document.createElement("action").apply {
            setAndroidAttr("name", "android.intent.action.VIEW")
        })
        intentFilter.appendChild(document.createElement("category").apply {
            setAndroidAttr("name", "android.intent.category.DEFAULT")
        })
        intentFilter.appendChild(document.createElement("category").apply {
            setAndroidAttr("name", "android.intent.category.BROWSABLE")
        })
        intentFilter.appendChild(document.createElement("data").apply {
            setAndroidAttr("scheme", EXTRA_DEEP_LINK_SCHEME)
            setAndroidAttr("host", EXTRA_DEEP_LINK_HOST)
            setAndroidAttr("path", EXTRA_DEEP_LINK_PATH)
        })
        activity.appendChild(intentFilter)
        application.appendChild(activity)
    }

    val hasProvider = (0 until application.childNodes.length).any { index ->
        val child = application.childNodes.item(index) as? Element ?: return@any false
        child.tagName == "provider" &&
            (child.androidAttr("name") == EXTRA_PROVIDER_CLASS ||
                child.androidAttr("authorities") == EXTRA_PROVIDER_AUTHORITY)
    }
    if (!hasProvider) {
        val provider = document.createElement("provider").apply {
            setAndroidAttr("name", EXTRA_PROVIDER_CLASS)
            setAndroidAttr("authorities", EXTRA_PROVIDER_AUTHORITY)
            setAndroidAttr("exported", "false")
            setAndroidAttr("enabled", "true")
        }
        application.appendChild(provider)
    }
}

internal val httpMockExtraManifestPatch = patch {
    compatibleWith(HTTPMOCK_COMPATIBILITY)

    execute {
        ExtraPanelSession.reset()
    }

    finalize {
        try {
            if (!ExtraPanelSession.manifestRequested) return@finalize
            document("AndroidManifest.xml").use(::applyExtraPanelManifest)
        } finally {
            ExtraPanelSession.reset()
        }
    }
}

@Suppress("unused")
val extraPanelPatch = patch(
    name = "Extra panel",
    description = "Adds an HTTP Sniffer Extra panel (More-page row and httpsniffer://extra/open deep link) " +
        "with runtime switches for ads, pro features, AI Professional and themes.",
    default = true,
) {
    compatibleWith(HTTPMOCK_COMPATIBILITY)
    dependsOn(bypassPairIpPatch)
    dependsOn(httpMockPayloadWorkspacePatch)
    dependsOn(httpMockExtraManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        ExtraPanelSession.manifestRequested = true
        HttpMockPayloadWorkspace.enableExtraPanel()
    }
}
