/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket

import app.zaxor.patches.locket.appearance.applyLocketLauncherLabel
import app.zaxor.patches.locket.settings.requireUnpatchedLocket
import app.zaxor.patches.locket.shared.LocketConstants.SETTINGS_ACTIVITY_CLASS
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LocketLauncherManifestTest {
    private val pkg = "com.locket.Locket"
    private fun manifest() = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
        """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="$pkg">
            <application android:label="Locket">
                <provider android:authorities="$pkg.photos"/>
                <activity-alias android:name="$pkg.MainActivityDefault" android:label="Locket">
                    <intent-filter><category android:name="android.intent.category.LAUNCHER"/></intent-filter>
                </activity-alias>
                <activity-alias android:name="$pkg.DeepLink" android:label="Other"/>
            </application>
        </manifest>""".byteInputStream()
    )

    @Test fun rejectExistingHubBeforeAddingAnotherExtension() {
        val doc = manifest()
        val app = doc.getElementsByTagName("application").item(0) as Element
        fun addActivity(name: String) {
            val activity = doc.createElement("activity")
            activity.setAttribute("android:name", name)
            app.appendChild(activity)
        }
        addActivity("com.locket.app.MainActivity")
        addActivity("com.locket.app.LocketSettingsActivity")
        requireUnpatchedLocket(app)
        addActivity(SETTINGS_ACTIVITY_CLASS)
        val error = assertFailsWith<IllegalArgumentException> { requireUnpatchedLocket(app) }
        kotlin.test.assertTrue(error.message.orEmpty().contains("original"))
        assertEquals(3, app.getElementsByTagName("activity").length)
    }

    @Test fun labelLeavesPackageAndComponentIdentitiesAlone() {
        val doc = manifest()
        applyLocketLauncherLabel(doc, "Locket X0R", pkg, false)
        assertEquals(pkg, doc.documentElement.getAttribute("package"))
        fun attr(tag: String, key: String, i: Int = 0) =
            doc.getElementsByTagName(tag).item(i).attributes.getNamedItem("android:$key").nodeValue
        assertEquals("Locket X0R", attr("application", "label"))
        assertEquals("Locket X0R", attr("activity-alias", "label"))
        assertEquals("Other", attr("activity-alias", "label", 1))
        assertEquals("$pkg.MainActivityDefault", attr("activity-alias", "name"))
        assertEquals("$pkg.photos", attr("provider", "authorities"))
    }

    @Test fun staleCloneConfigCannotSilentlyCreateBrokenLoginOrOverwriteStock() {
        val doc = manifest()
        val error = assertFailsWith<IllegalArgumentException> {
            applyLocketLauncherLabel(doc, "X0R", "$pkg.x0r", false)
        }
        kotlin.test.assertTrue(error.message.orEmpty().contains("sign-in"))
        assertEquals(pkg, doc.documentElement.getAttribute("package"))
        assertEquals("Locket", doc.getElementsByTagName("application").item(0)
            .attributes.getNamedItem("android:label").nodeValue)
    }

    @Test fun diagnosticsRemainIsolatedAndRequireExplicitConsent() {
        val doc = manifest()
        applyLocketLauncherLabel(doc, "QA", "$pkg.x0r", true)
        assertEquals("$pkg.x0r", doc.documentElement.getAttribute("package"))
        assertEquals("$pkg.x0r.photos", doc.getElementsByTagName("provider").item(0)
            .attributes.getNamedItem("android:authorities").nodeValue)
        assertFailsWith<IllegalArgumentException> {
            applyLocketLauncherLabel(manifest(), "QA", "other", true)
        }
    }
}
