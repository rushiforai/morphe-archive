package app.zdrgon.patches.vidtv.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.vidtv.shared.Constants.COMPATIBILITY_VID_TV
import java.util.logging.Logger
import org.w3c.dom.Element

/**
 * Internal dependency of [bypassPairIpLicenseCheckPatch] (unnamed,
 * so it never appears as a separate patch): disables PairIP's
 * LicenseActivity in the manifest. With android:enabled="false"
 * the paywall / error-dialog screen cannot be displayed at all,
 * even if some path still fires an intent at it. Hard-fails if
 * the activity declaration is not found exactly once — a build
 * whose manifest differs must not silently ship with the screen
 * still reachable.
 */
@Suppress("unused")
val disableLicenseActivityPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            var found = 0
            for (i in 0 until activities.length) {
                val el = activities.item(i) as Element
                if (el.getAttribute("android:name") == "com.pairip.licensecheck.LicenseActivity") {
                    el.setAttribute("android:enabled", "false")
                    found++
                }
            }
            if (found != 1) {
                throw PatchException(
                    "Vid TV PairIP bypass: expected exactly one " +
                        "com.pairip.licensecheck.LicenseActivity declaration in the " +
                        "manifest, found $found."
                )
            }
        }
    }
}

@Suppress("unused")
val storeRedirectSinkPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val sinkName = "com.abdelmoataztrans.app.StoreRedirectSink"

            for (tag in listOf("activity", "activity-alias")) {
                val elements = doc.getElementsByTagName(tag)
                for (i in 0 until elements.length) {
                    val el = elements.item(i) as Element
                    if (el.getAttribute("android:name") == sinkName) {
                        throw PatchException(
                            "Vid TV PairIP bypass: manifest already declares " +
                                "a component named $sinkName; refusing to add the " +
                                "store redirect sink twice."
                        )
                    }
                }
            }

            val applications = doc.getElementsByTagName("application")
            if (applications.length != 1) {
                throw PatchException(
                    "Vid TV PairIP bypass: expected exactly one <application> " +
                        "element in the manifest, found ${applications.length}."
                )
            }
            val application = applications.item(0) as Element

            fun addStoreIntentFilter(
                alias: Element,
                browsable: Boolean,
                dataAttributes: Map<String, String>,
            ) {
                val filter = doc.createElement("intent-filter")
                val action = doc.createElement("action")
                action.setAttribute("android:name", "android.intent.action.VIEW")
                filter.appendChild(action)
                val defaultCategory = doc.createElement("category")
                defaultCategory.setAttribute(
                    "android:name",
                    "android.intent.category.DEFAULT",
                )
                filter.appendChild(defaultCategory)
                if (browsable) {
                    val browsableCategory = doc.createElement("category")
                    browsableCategory.setAttribute(
                        "android:name",
                        "android.intent.category.BROWSABLE",
                    )
                    filter.appendChild(browsableCategory)
                }
                val data = doc.createElement("data")
                for ((name, value) in dataAttributes) {
                    data.setAttribute(name, value)
                }
                filter.appendChild(data)
                alias.appendChild(filter)
            }

            val alias = doc.createElement("activity-alias")
            alias.setAttribute("android:name", sinkName)
            alias.setAttribute(
                "android:targetActivity",
                "com.abdelmoataztrans.app.MainActivity",
            )
            alias.setAttribute("android:exported", "true")
            addStoreIntentFilter(
                alias,
                browsable = false,
                dataAttributes = mapOf(
                    "android:scheme" to "market",
                    "android:host" to "details",
                ),
            )
            addStoreIntentFilter(
                alias,
                browsable = true,
                dataAttributes = mapOf(
                    "android:scheme" to "https",
                    "android:host" to "play.google.com",
                    "android:pathPrefix" to "/store/apps/details",
                ),
            )
            application.appendChild(alias)
        }
    }
}

@Suppress("unused")
val bypassPairIpLicenseCheckPatch = bytecodePatch(
    name = "Disable PairIP license check",
    description = "Disables PairIP license verification, VM checks, and repeated background checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VID_TV)

    dependsOn(disableLicenseActivityPatch, storeRedirectSinkPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        LicenseCheckFingerprint.method.addInstructions(0, "return-void")
        InitializeLicenseCheckFingerprint.method.addInstructions(0, "return-void")

        PerformLocalInstallerCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
        IsLocalCheckPassedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        StopTrialFingerprint.method.addInstructions(0, "return-void")
        TrialClientStopTrialFingerprint.method.addInstructions(0, "return-void")
        HandleTrialEndFingerprint.method.addInstructions(0, "return-void")

        ProcessResponseFingerprint.method.addInstructions(0, "return-void")
        StartPaywallActivityFingerprint.method.addInstructions(0, "return-void")
        StartErrorDialogActivityFingerprint.method.addInstructions(0, "return-void")

        ScheduleAppShutdownFingerprint.method.addInstructions(0, "return-void")
        ExitActionRunFingerprint.method.addInstructions(0, "return-void")

        LicenseActivityOnStartFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """,
        )

        logger.info("Vid TV: PairIP license-check chain neutralized (entries, installer gate, trial restart, response handler, activity starters, shutdown), LicenseActivity disabled, and the experimental store-redirect sink alias added.")
    }
}
