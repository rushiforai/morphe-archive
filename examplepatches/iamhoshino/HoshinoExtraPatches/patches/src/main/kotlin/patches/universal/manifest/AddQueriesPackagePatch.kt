package patches.universal.manifest

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val addQueriesPackagePatch = resourcePatch(
    name = "Add Queries Package",
    default = false,
) {
    category("Manifest")
    val packageName by stringOption(
        key = "addQueriesPackageName",
        title = "Package name",
        default = "",
        required = true,
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val target = (packageName ?: "").trim()
        if (target.isEmpty()) {
            logger.warning("Add Queries Package: no package name configured. No changes applied.")
            return@execute
        }
        var applied = false
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement ?: return@use
            var queries = root.getElementsByTagName("queries").item(0) as? Element
            if (queries == null) {
                queries = manifest.createElement("queries")
                root.appendChild(queries)
            }
            val entries = queries.getElementsByTagName("package")
            for (i in 0 until entries.length) {
                if ((entries.item(i) as? Element)?.getAttributeNS(NS_ANDROID, "name") == target) return@use
            }
            val entry = manifest.createElement("package")
            entry.setAttributeNS(NS_ANDROID, "android:name", target)
            queries.appendChild(entry)
            applied = true
        }
        if (applied) logger.info("Add Queries Package: added $target")
        else logger.info("Add Queries Package: already present. No changes applied.")
    }
}
