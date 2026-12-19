package app.trackerneutralizer.patches.all

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import java.util.logging.Logger

private val logger = Logger.getLogger("TrackerNeutralizer")

private const val JOB_SERVICE = "Landroid/app/job/JobService;"

/** Component tags the patch looks at. Activities are reported, never removed. */
private val COMPONENT_TAGS = setOf("activity", "service", "receiver", "provider")

private val reportOnlyOption = booleanOption(
    key = "reportOnly",
    default = false,
    title = "Report only",
    description = "Only log which trackers the app contains; do not remove anything.",
)

private class TrackerReport(val name: String, val onRemovalList: Boolean) {
    var classes = 0
    val removed = mutableListOf<String>()
    val kept = mutableListOf<String>()
}

@Suppress("unused")
val removeTrackerComponentsPatch = patch(
    name = "Remove tracker components",
    description = "Removes the services, receivers and providers of analytics, attribution, " +
        "crash reporting and advertising SDKs from the manifest, and logs which trackers " +
        "the app contains and which of them are still active.",
    // Morphe requires universal patches (no compatibleWith) to be off by default.
    default = false,
) {
    reportOnlyOption()

    execute {
        val reportOnly = reportOnlyOption.value == true
        val started = System.currentTimeMillis()
        val signatures = Signatures.all
        logger.info("Tracker signatures loaded: ${signatures.size} (${signatures.count { it.remove }} on the removal list)")

        // 1. Code: which trackers have classes in the app, and each class's superclass
        //    (to recognize JobScheduler services).
        val reports = linkedMapOf<String, TrackerReport>()
        fun report(s: Signature) = reports.getOrPut(s.tracker) { TrackerReport(s.tracker, s.remove) }

        val superclassOf = HashMap<String, String?>()
        var classCount = 0
        classDefForEach { classDef ->
            classCount++
            superclassOf[classDef.type] = classDef.superclass
            Signatures.match(classDef.type.dottedClassName())?.let { report(it).classes++ }
        }
        logger.info("Scanned $classCount classes in ${System.currentTimeMillis() - started} ms")

        fun isJobService(type: String): Boolean {
            var current: String? = type
            repeat(32) {
                if (current == JOB_SERVICE) return true
                current = superclassOf[current ?: return false]
            }
            return false
        }

        // 2. Manifest: remove the components of trackers on the removal list.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val packageName = manifest.root.attribute("package") ?: packageMetadata.packageName
            val application = manifest.root.children("application").firstOrNull()
                ?: return@use logger.warning("No <application> in the manifest")

            for (element in application.children.toList()) {
                if (element.tag !in COMPONENT_TAGS) continue
                val rawName = element.attribute("android:name") ?: continue
                val className = when {
                    rawName.startsWith(".") -> packageName + rawName
                    '.' !in rawName -> "$packageName.$rawName"
                    else -> rawName
                }
                val signature = Signatures.match(className) ?: continue
                val tracker = report(signature)
                val label = "${element.tag} $className"

                val keepReason = when {
                    !signature.remove -> "not on the removal list"
                    reportOnly -> "report only"
                    // The app or the SDK may start it with startActivity: removing it can crash.
                    element.tag == "activity" -> "activity, may be started from code"
                    // JobScheduler.schedule() throws for a missing service.
                    element.tag == "service" && isJobService(className.classType()) ->
                        "JobScheduler service, scheduling it would crash"
                    else -> null
                }

                if (keepReason == null) {
                    element.remove()
                    tracker.removed += label
                } else {
                    tracker.kept += "$label ($keepReason)"
                }
            }
        }

        // 3. Report.
        val found = reports.values.filter { it.classes > 0 || it.removed.isNotEmpty() || it.kept.isNotEmpty() }
        val lines = mutableListOf<String>()
        lines += "== Tracker report${if (reportOnly) " (report only, nothing removed)" else ""} =="
        if (found.isEmpty()) lines += "No known trackers found."
        for (t in found.sortedByDescending { it.classes }) {
            val status = when {
                !t.onRemovalList -> "reported only (not on the removal list)"
                t.removed.isNotEmpty() && t.classes > 0 && t.name in trackersHandledBySdkPatch ->
                    "${t.removed.size} component(s) removed; its in-app code is turned off by \"Disable tracker SDKs\""
                t.removed.isNotEmpty() && t.classes > 0 ->
                    "${t.removed.size} component(s) removed; its code can still run inside the app"
                t.removed.isNotEmpty() -> "${t.removed.size} component(s) removed"
                reportOnly -> "would be handled by removing components"
                t.name in trackersHandledBySdkPatch ->
                    "no component to remove; runs inside the app, turned off by \"Disable tracker SDKs\""
                else -> "STILL ACTIVE: runs inside the app, no component to remove"
            }
            lines += "${t.name}: ${t.classes} classes - $status"
            t.removed.forEach { lines += "    removed $it" }
            t.kept.forEach { lines += "    kept    $it" }
        }
        val removedTotal = found.sumOf { it.removed.size }
        lines += "Removed $removedTotal component(s) of ${found.count { it.removed.isNotEmpty() }} tracker(s); " +
            "${found.size} tracker(s) found in ${System.currentTimeMillis() - started} ms."
        lines.forEach(logger::info)
    }
}
