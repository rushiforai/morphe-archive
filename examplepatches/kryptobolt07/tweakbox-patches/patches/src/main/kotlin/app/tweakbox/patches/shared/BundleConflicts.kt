package app.tweakbox.patches.shared

import app.morphe.patcher.patch.classDefForEach
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val OURS = "app.tweakbox"

/** Bundles built from Morphe's or ReVanced's template keep their runtime code in `app.<bundle>.extension`. */
private val EXTENSION = Regex("^L(app/[^/]+)/extension/")

/** The bundle that owns an extension class, such as `app.morphe`, or null for the app's own classes. */
internal fun bundleOf(type: String): String? = EXTENSION.find(type)?.groupValues?.get(1)?.replace('/', '.')

/** Other bundles whose extension classes are in this app, with one class each. */
internal fun otherBundles(): Map<String, String> = buildMap {
    classDefForEach { classDef ->
        bundleOf(classDef.type)?.takeIf { it != OURS }?.let { putIfAbsent(it, classDef.type) }
    }
}

/** The extension classes this method calls, by bundle, such as `app.morphe` to `NavigationBarPatch`. */
internal fun extensionCalls(method: Method): Map<String, Set<String>> =
    (method.implementation?.instructions ?: emptyList()).mapNotNull { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass
    }.filter { bundleOf(it) != null }
        .groupBy({ bundleOf(it)!! }, { it.substringAfterLast('/').substringBefore('$').removeSuffix(";") })
        .mapValues { (_, classes) -> classes.toSortedSet() }

/**
 * Lists the app methods that both Tweakbox and another bundle hook, in one warning. Call it from `finalize`, once
 * every patch of the run has made its edits, so the order in which the bundles ran does not matter.
 */
internal fun warnAboutSharedHooks() {
    if (otherBundles().isEmpty()) return
    val shared = sortedSetOf<String>()
    classDefForEach { classDef -> shared += sharedHooks(classDef) }
    if (shared.isEmpty()) return
    Logger.getLogger("Tweakbox").warning(
        "Tweakbox and another patch source both change ${shared.size} places in this app. That often works. If one of " +
            "these features misbehaves, patch again with only one of the two:\n" + shared.joinToString("\n") { "  $it" },
    )
}

/** One line per hook shared with another bundle, naming the code on both sides and the app method. */
internal fun sharedHooks(classDef: ClassDef): List<String> {
    if (bundleOf(classDef.type) != null) return emptyList()
    return classDef.methods.mapNotNull { method ->
        val calls = extensionCalls(method)
        val ours = calls[OURS] ?: return@mapNotNull null
        val others = (calls - OURS).map { (bundle, classes) -> "$bundle ${classes.joinToString()}" }
        if (others.isEmpty()) null
        else "Tweakbox ${ours.joinToString()} and ${others.joinToString(" and ")} in ${classDef.type}->${method.name}"
    }
}
