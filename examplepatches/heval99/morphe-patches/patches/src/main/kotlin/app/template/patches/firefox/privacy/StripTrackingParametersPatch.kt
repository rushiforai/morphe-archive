package app.template.patches.firefox.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX_FOCUS
import app.template.patches.shared.misc.links.CLEAN_LINKS_EXTENSION
import app.template.patches.shared.misc.links.cleanCopiedLinks
import app.template.patches.shared.misc.links.cleanSharedLinks
import app.template.patches.shared.misc.links.copiesAClip
import app.template.patches.shared.misc.links.putsATextExtra
import app.template.patches.shared.samsung.EXTENSION_CLASS_PREFIX
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Copies that are no page links: saved logins, the profiler's own upload link and AndroidX' "copy this setting's text". */
internal val COPIES_LEFT_ALONE = listOf(
    "Lorg/mozilla/fenix/settings/logins/",
    "Lorg/mozilla/fenix/perf/",
    "Landroidx/preference/",
)

private fun Method.copiesAClip() = COPIES_LEFT_ALONE.none { definingClass.startsWith(it) } &&
    implementation?.instructions?.any { it.copiesAClip() } == true

/** Builds an ACTION_SEND intent with a text; not a handler that is given an intent (Focus reads the texts sent to it). */
internal fun Method.sharesText(): Boolean {
    if (parameterTypes.any { it.toString() == "Landroid/content/Intent;" }) return false
    val code = implementation?.instructions ?: return false
    if (code.none { it.putsATextExtra() }) return false
    val strings = code.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
    return "android.intent.action.SEND" in strings && "android.intent.extra.TEXT" in strings
}

// Both apps copy and share from several places (page menu, long-press menu, address bar, text selection), so the calls
// are found by the Android API they use. No class or method name is needed.
@Suppress("unused")
val stripTrackingParametersPatch = bytecodePatch(
    name = "Strip tracking parameters",
    description = "Removes tracking parameters from links you copy or share.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX, COMPATIBILITY_FIREFOX_FOCUS)

    extendWith(CLEAN_LINKS_EXTENSION)

    execute {
        val copies = mutableListOf<Method>()
        val shares = mutableListOf<Method>()
        classDefForEach { c ->
            if (c.type.startsWith(EXTENSION_CLASS_PREFIX)) return@classDefForEach
            for (m in c.methods) {
                if (m.copiesAClip()) copies += m
                if (m.sharesText()) shares += m
            }
        }
        if (copies.isEmpty() || shares.isEmpty()) {
            throw PatchException("Strip tracking parameters: ${copies.size} methods copy and ${shares.size} share text")
        }
        fun Method.mutable() = mutableClassDefBy(definingClass).methods.first {
            it.name == name && it.parameterTypes == parameterTypes && it.returnType == returnType
        }
        copies.forEach { it.mutable().cleanCopiedLinks() }
        shares.forEach { it.mutable().cleanSharedLinks() }
    }
}
