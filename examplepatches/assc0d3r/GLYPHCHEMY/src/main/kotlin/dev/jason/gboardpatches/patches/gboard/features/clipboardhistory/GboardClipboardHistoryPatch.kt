package dev.jason.gboardpatches.patches.gboard.features.clipboardhistory

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.shared.isPatchOwned

/**
 * How long Gboard keeps an unpinned clipboard item.
 *
 * Gboard asks `ClipboardContentProviderUtils.getUnpinnedItemTimeLimitInMilliSeconds(Context)` for
 * that retention window and then deletes everything older, both in its cleanup pass and in the
 * query cutoff at the head of the clipboard loader. Rewriting that one method therefore moves the
 * retention of the history and the window the clipboard lists in one place; every other limit the
 * loader applies (Gboard's own 100-item budget, the "delete only what the list hides" watermark)
 * stays as Gboard wrote it.
 *
 * Ported from Noams-Morphe-Patches (MIT) `ClipboardHistory.keepMillis`. That project's
 * `recentCopies` and `deleteBefore` hooks are not carried over: on 18.8.1 the per-timestamp display
 * cap reuses the register that also sizes the SQL argument array, and the "hidden before" deletion
 * guard is already inside the loader as `Math.max(now - limit, watermark)`.
 */
internal val gboardClipboardHistoryPatch = bytecodePatch(
    description = "How long Gboard's clipboard history keeps an item before it is deleted.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    val keep by stringOption(
        key = "clipboardKeep",
        title = "Keep clipboard items",
        default = "forever",
        description = "\"forever\" keeps every item until Gboard's own 100-item limit, \"stock\" " +
            "leaves Gboard's one hour, or a whole number of hours from 1 to 8760.",
    ) { value -> retentionMillis(value) != null }

    execute {
        val millis = retentionMillis(keep)
            ?: throw PatchException(
                "FAIL-CLOSED: unusable clipboard retention '$keep': use \"stock\", " +
                    "\"forever\", or 1-8760 hours",
            )
        if (keep?.trim()?.lowercase() == "stock") return@execute
        replaceRetentionBody(resolveRetentionMethod(), millis)
    }
}

/**
 * Returns the retention window in milliseconds, or null when [value] is not a window this patch
 * understands.
 */
internal fun retentionMillis(value: String?): Long? {
    val text = value?.trim()?.lowercase() ?: return null
    if (text == "forever") return KEEP_FOREVER_MILLIS
    if (text == "stock") return STOCK_RETENTION_MILLIS
    val hours = text.toLongOrNull() ?: return null
    return if (hours in 1..MAX_KEEP_HOURS) hours * MILLIS_PER_HOUR else null
}

/**
 * Gboard's own retention method: a `(Context)J` whose body names the method, so the tag survives
 * the class rename every release.
 */
private fun BytecodePatchContext.resolveRetentionMethod(): MutableMethod {
    val matches = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        if (isPatchOwned(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.returnType.toString() != "J") return@forEach
            if (method.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;")) {
                return@forEach
            }
            val namesTheMethod = method.implementation?.instructions?.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                    ?.string == RETENTION_TAG
            } == true
            if (namesTheMethod) matches += classDef.type to method.name
        }
    }
    val (owner, name) = matches.singleOrNull()
        ?: throw PatchException(
            "FAIL-CLOSED: expected exactly one (Context)J method naming $RETENTION_TAG, " +
                "found ${matches.size}",
        )
    return mutableClass(owner).methods.single { method ->
        method.name == name &&
            method.returnType.toString() == "J" &&
            method.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;")
    }
}

/**
 * Replaces the whole method with the window.
 *
 * The stock body parses a Phenotype string inside a try block; keeping the old handlers while the
 * instructions they cover are gone would point them at nothing, so the method is rebuilt instead
 * of amended: a two-register body that returns the window.
 */
private fun BytecodePatchContext.replaceRetentionBody(method: MutableMethod, millis: Long) {
    val owner = mutableClass(method.definingClass)
    val replacement = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        null,
        null,
        MutableMethodImplementation(2),
    ).toMutable()
    replacement.addInstructions(0, "const-wide v0, 0x${millis.toString(16)}L\nreturn-wide v0")
    owner.methods.remove(method)
    owner.methods.add(replacement)
}

private const val RETENTION_TAG = "getUnpinnedItemTimeLimitInMilliSeconds"
private const val MILLIS_PER_HOUR = 3_600_000L
private const val MAX_KEEP_HOURS = 8_760L
private const val STOCK_RETENTION_MILLIS = MILLIS_PER_HOUR

// 100 years: Gboard deletes on cleanup and the loader's cutoff is now - window, so a century is
// "never" for a clipboard while staying a real, comparable long.
private const val KEEP_FOREVER_MILLIS = 100L * 365 * 24 * MILLIS_PER_HOUR

