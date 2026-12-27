package app.jofslash.patches.speedtest.tracking

import app.jofslash.patches.speedtest.shared.Constants.COMPATIBILITY_SPEEDTEST
import app.jofslash.patches.speedtest.shared.editManifest
import app.jofslash.patches.shared.methodOf
import app.jofslash.patches.shared.methodsWhere
import app.jofslash.patches.shared.returnEarly
import app.jofslash.patches.speedtest.shared.setApplicationMetaData
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

// Both manager classes are in this package, but R8 gives them a new name in each version (7.1.5 q9
// and fa, 7.1.6 s9 and ha), so they are found by their shape. Each shape must match one class, or
// the patch throws.
private const val APP_PACKAGE = "Lcom/ookla/mobile4/app/"

/** Whether [classDef] is a top-level class of [APP_PACKAGE] (not in a subpackage, not nested). */
private fun inAppPackage(classDef: ClassDef): Boolean {
    val name = classDef.type.removePrefix(APP_PACKAGE)
    return name != classDef.type && '/' !in name && '$' !in name
}

private fun Method.hasCode() = implementation != null

/**
 * AppvestorManagerImpl starts the Appvestor monetization/stats SDK in initialize(). It is the class
 * of the package with code in initialize() that also watches the activities (onActivityStarted).
 */
private fun isAppvestorManager(classDef: ClassDef) = inAppPackage(classDef) &&
        classDef.methods.any { it.name == "initialize" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.hasCode() } &&
        classDef.methods.any { it.name == "onActivityStarted" }

/**
 * CellRebelManagerImpl wires up the CellRebel SDK (com.cellrebel.sdk) that collects and sells
 * network/coverage measurements: a(Application, ...) is initializeDefault, b(Observable, ...) is
 * initialize. Its interface has the same methods without code.
 */
private fun isCellRebelWiring(method: Method) = !AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.hasCode() && method.returnType == "V" && method.parameterTypes.size >= 2 && (
        (method.name == "a" && method.parameterTypes.first().toString() == "Landroid/app/Application;") ||
                (method.name == "b" && method.parameterTypes.first().toString() == "Lio/reactivex/Observable;"))

private fun isCellRebelManager(classDef: ClassDef) = inAppPackage(classDef) &&
        classDef.methods.count(::isCellRebelWiring) == 2

/** The one class that [matches], as "Lcom/example/...;". */
private fun BytecodePatchContext.onlyClass(what: String, matches: (ClassDef) -> Boolean): String {
    val found = mutableListOf<String>()
    classDefForEach { if (matches(it)) found += it.type }
    if (found.size != 1) throw PatchException("Expected one $what, found ${found.size}: $found")
    return found.single()
}

private val blockTrackingResourcePatch = resourcePatch {
    execute {
        editManifest { document ->
            // Firebase Analytics is already off in the stock manifest; pin it off for good so nothing
            // can turn it back on, and keep Crashlytics and Sessions off too.
            document.setApplicationMetaData("firebase_analytics_collection_deactivated", "true")
            document.setApplicationMetaData("firebase_analytics_collection_enabled", "false")
            document.setApplicationMetaData("google_analytics_adid_collection_enabled", "false")
            document.setApplicationMetaData("firebase_crashlytics_collection_enabled", "false")
            document.setApplicationMetaData("firebase_sessions_enabled", "false")
        }
    }
}

@Suppress("unused")
val blockTrackingPatch = bytecodePatch(
    name = "Block tracking",
    description = "Stops the third-party trackers: the Appvestor monetization SDK and the CellRebel SDK " +
            "that collects and sells network and coverage measurements. Firebase Analytics and Crashlytics " +
            "stay off (they already ship off). The speed test and your results aren't touched.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_SPEEDTEST)

    dependsOn(blockTrackingResourcePatch)

    execute {
        // Appvestor: initialize() registers the SDK and its lifecycle callbacks. Not started, it
        // sends nothing.
        methodOf(onlyClass("Appvestor manager", ::isAppvestorManager), "initialize", emptyList()).returnEarly()

        // CellRebel: both wiring methods (initialize and initializeDefault) build and start the
        // measurement SDK.
        methodsWhere(onlyClass("CellRebel manager", ::isCellRebelManager), "initialize / initializeDefault") {
            isCellRebelWiring(it)
        }.forEach { it.returnEarly() }
    }
}
