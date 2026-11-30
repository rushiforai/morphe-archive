package app.template.patches.sktech

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.Document
import org.w3c.dom.Element

/**
 * Look up a resource the way an obfuscated build demands: by KEY, through the patcher's own table.
 *
 * SK Tech TV 2.8 is AndResGuard-obfuscated. `res/layout/activity_player.xml` no longer exists - the
 * player layout is `res/zQ.xml`, a name that changes every build - and there is no
 * `res/values/public.xml` to read ids from. The resource KEYS survive (`activity_player`,
 * `player_view`, `player_controller`), and so do the ids in the table; only the file names and the
 * `@id/name` spelling inside the XML do not.
 *
 * So: ids come from `context.resourceIds` (the patcher's own `resources.arsc` reader - do not
 * re-implement that; an earlier hand-rolled ARSC parser here produced plausible garbage), and a
 * layout's path is found by scanning the decoded layouts for the tree the caller describes.
 */

/**
 * Every spelling a resource reference can take in a decoded layout.
 *
 * The Morph/APKTool decoders this runs behind print the SYMBOLIC name - `@id/player_view`,
 * `@layout/player_controller` - even when the APK stores a bare id, which is what an
 * AndResGuard-obfuscated build does. A raw id reader (`@0x7f0a0244`, `@0x7f0d00b1`) is accepted
 * too, because that is the other thing the same attribute can legitimately say. Comparing only one
 * of the two spellings is what made this patch report "layout not found" on a layout that was
 * right there.
 */
internal fun resRefs(id: Long, type: String, name: String): Set<String> = setOf(
    "@$type/$name",
    "@0x" + java.lang.Long.toHexString(id),
    "@0x" + String.format("%08x", id),
)

internal fun matchesRef(value: String?, refs: Set<String>): Boolean =
    value != null && refs.any { it.equals(value, ignoreCase = true) }

internal object Res {

    /** Resource id for `type/name`, or null when the key is absent from this build. */
    fun idOrNull(context: ResourcePatchContext, type: ResourceType, name: String): Long? =
        runCatching { context.resourceIds.getOrNull(type, name) }.getOrNull()

    /** Resource id for `type/name`; refuses to continue when the key is missing. */
    fun id(context: ResourcePatchContext, type: ResourceType, name: String): Long =
        idOrNull(context, type, name)
            ?: error("Could not resolve $type/$name in resources.arsc; refusing to patch.")

    /**
     * Find the one layout that contains an element `tag` whose `android:id` is `idRes`.
     *
     * The search is over the APK's own entry names (`listApkEntries`), so it works whether or not
     * resources have been decoded yet; each candidate is pulled through `document()`, which decodes
     * on first use.
     *
     * `accept` disambiguates the layouts that legitimately share a view id: SK Tech 2.8 has TWO
     * PlayerViews with `android:id="@id/player_view"` - the main one in `res/zQ.xml` (controller
     * `player_controller`) and the floating one in `res/ad.xml` (controller
     * `player_floating_controls`). Without it the scan returns whichever sorts first.
     *
     * @param files APK entry paths to search (see [layoutCandidates]).
     */
    fun findLayout(
        context: ResourcePatchContext,
        files: List<String>,
        tag: String,
        idRefs: Set<String>,
        accept: (Element) -> Boolean = { true },
    ): Pair<Document, Element>? {
        val androidNs = "http://schemas.android.com/apk/res/android"
        for (path in files) {
            val doc = runCatching { context.document(path) }.getOrNull() ?: continue
            val nodes = doc.getElementsByTagName(tag)
            val hits = (0 until nodes.length)
                .map { nodes.item(it) as Element }
                .filter { matchesRef(it.getAttributeNS(androidNs, "id"), idRefs) && accept(it) }
            if (hits.size == 1) return doc to hits.single()
            doc.close()
        }
        return null
    }

    /** Does the decoded layout at [path] contain any element with `android:id == idRes`? */
    fun containsId(context: ResourcePatchContext, path: String, idRefs: Set<String>): Boolean {
        val androidNs = "http://schemas.android.com/apk/res/android"
        val doc = runCatching { context.document(path) }.getOrNull() ?: return false
        return try {
            val nodes = doc.getElementsByTagName("*")
            (0 until nodes.length).any {
                matchesRef((nodes.item(it) as Element).getAttributeNS(androidNs, "id"), idRefs)
            }
        } finally {
            doc.close()
        }
    }

    // Every XML entry under res/ - the obfuscated builds keep the layouts flat in res/.
    // (Written as a line comment on purpose: `res/*.xml` inside a KDoc opens a NESTED block
    // comment in Kotlin, which silently swallows the rest of the file.)
    fun layoutCandidates(context: ResourcePatchContext): List<String> =
        context.listApkEntries("res/").filter { it.endsWith(".xml") }
}
