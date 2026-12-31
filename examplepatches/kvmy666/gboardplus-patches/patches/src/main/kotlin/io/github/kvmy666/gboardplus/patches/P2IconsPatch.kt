package io.github.kvmy666.gboardplus.patches

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.kvmy666.gboardplus.patches.shared.Constants
import io.github.kvmy666.gboardplus.patches.shared.IconResources
import java.util.logging.Logger

private val logger = Logger.getLogger("GboardPlus.P2Icons")

/** The directory inside the patch bundle that carries the copied drawables. */
private const val BUNDLED_DIR = "gbp_icons"

/**
 * Injects the 78 drawables into Gboard under the `gbp_` prefix: 39 static vectors (38 Lucide plus
 * the Gboard+ settings entry mark), their 38 one-shot AVDs, and the Gboard+ launcher monochrome PNG.
 *
 * The extension resolves them by name (`gbp_ic_*`, `gbp_avd_ic_*`) through Gboard's own resource
 * table, so no resource id is compiled into the patch. Every file is written as a raw archive
 * entry (`resourceFile(..., false)`) and read back to prove it landed; a missing or empty target
 * fails the patch closed instead of shipping a half-populated icon set.
 */
val p2IconsPatch: Patch = patch(
    name = null,
    description = "Adds the Gboard+ Lucide icon and animated-vector drawables, plus the Gboard+ " +
        "settings entry vector and launcher icon, to Gboard's resource table under the gbp_ " +
        "prefix. Icon mode stays off; the emoji rendering is unchanged.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(p0SignatureBypassPatch)

    execute {
        val loader = IconResources::class.java.classLoader

        for (name in IconResources.NAMES) {
            val bytes = loader.getResourceAsStream("$BUNDLED_DIR/$name")?.use { it.readBytes() }
                ?: throw PatchException("Bundled drawable $BUNDLED_DIR/$name is missing from the patch jar")

            val target = resourceFile("res/drawable/$name", false)
            target.parentFile?.mkdirs()
            target.writeBytes(bytes)

            if (!target.isFile || target.length() == 0L) {
                throw PatchException("Failed to write res/drawable/$name")
            }
        }

        logger.info("icons: injected ${IconResources.NAMES.size} drawables into res/drawable")
    }
}
