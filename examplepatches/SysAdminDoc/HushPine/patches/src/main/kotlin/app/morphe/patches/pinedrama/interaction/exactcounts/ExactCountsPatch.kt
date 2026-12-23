/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.exactcounts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXACT_COUNTS_DESCRIPTOR = "Lapp/morphe/extension/pinedrama/feed/ExactCounts;"

/**
 * PineDrama's count formatters: static, a long in and a string out, rounding at 10,000 to "K",
 * at a million to "M" and at a billion to "B". 48.2.3 has three (X.0JTq->LIZIZ, X.0JTp->LIZ and
 * X.0WWF->LIZ), and all of them carry the "1.0M" and "1.0B" they print at the edge of a unit, in
 * that order.
 */
internal fun Method.isCountFormatter(): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "Ljava/lang/String;" &&
        parameterTypes.map { it.toString() } == listOf("J") &&
        // The hook needs one register below the long's pair.
        (implementation?.registerCount ?: 0) > 2

internal object CountFormatterFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("J"),
    filters = listOf(string("1.0M"), string("1.0B")),
    custom = { method, _ -> method.isCountFormatter() },
)

/** How many count formatters a build may have: three on 48.2.3, and Hushfeed's range around it. */
internal val COUNT_FORMATTERS = 2..4

/**
 * Calls in this method to PineDrama's general number formatter, (Number, style, I, Boolean, I)
 * to text, or with a String after the style as 48.0.x builds take it.
 */
internal fun Method.compactNumberFormatterCalls(): Int =
    implementation?.instructions?.count { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) && reference != null &&
            reference.returnType == "Ljava/lang/CharSequence;" &&
            reference.parameterTypes.map { it.toString() }.let {
                it.firstOrNull() == "Ljava/lang/Number;" &&
                    (it.drop(2) == listOf("I", "Ljava/lang/Boolean;", "I") ||
                        it.drop(2) == listOf("Ljava/lang/String;", "I", "Ljava/lang/Boolean;", "I"))
            }
    } ?: 0

/**
 * The compact count formatters, which print the like, comment, share and save counts on the
 * feed rail. They don't carry "1.0M": each keeps a count under 10,000 whole and hands the rest
 * to the general number formatter, once per style. 48.2.3 has three (X.03Ak, X.0IEY and
 * X.0WUv, each ->LIZ, calling X.0ejg->LIZIZ), where Hushfeed's TikTok builds have four or five.
 */
internal object CompactCountFormatterFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("J"),
    custom = { method, _ ->
        method.isCountFormatter() && method.compactNumberFormatterCalls() == 2 &&
            method.implementation!!.instructions.any { (it as? WideLiteralInstruction)?.wideLiteral == 10_000L }
    },
)

/** How many compact count formatters a build may have. */
internal val COMPACT_COUNT_FORMATTERS = 3..5

/**
 * What the plain count formatters take, with the parameter that holds the count: a number of any
 * kind with a style and a fallback text (a profile's followers and likes), a number alone (a
 * sound's posts), a long given back as a CharSequence (search cards), or an int.
 */
private val PLAIN_COUNT_PARAMETERS = mapOf(
    listOf("I", "Ljava/lang/Number;", "Ljava/lang/String;") to "p1",
    listOf("Ljava/lang/Number;") to "p0",
    listOf("J") to "p0, p1",
    listOf("I") to "p0",
)

private fun Method.plainCountParameters() = parameterTypes.map { it.toString() }

/**
 * The plain count formatters, which hand every count to the general number formatter in its
 * COMPACT style. 48.3.3 has five (X.05jA->LIZ, X.05j9->LIZIZ, X.0JgV->LIZ, X.05ld->LIZ and
 * X.0JgW->LIZ). A long that comes back as a String is one of the two kinds above.
 */
internal object PlainCountFormatterFingerprint : Fingerprint(
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.plainCountParameters() in PLAIN_COUNT_PARAMETERS &&
            (method.returnType == "Ljava/lang/CharSequence;" ||
                method.returnType == "Ljava/lang/String;" && method.plainCountParameters() != listOf("J")) &&
            method.compactNumberFormatterCalls() == 1 &&
            method.implementation!!.instructions.any { it.getReference<FieldReference>()?.name == "COMPACT" }
    },
)

/** How many plain count formatters a build may have. */
internal val PLAIN_COUNT_FORMATTERS = 3..7

@Suppress("unused")
val showExactCountsPatch = bytecodePatch(
    name = "Show exact counts",
    description = "Shows likes, comments and other counts as full numbers, like 1,234,567 " +
        "instead of 1.2M. Starts off. Turn it on in HushPine settings > Feed screen.",
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        val formatters = CountFormatterFingerprint.matchAll()
        if (formatters.size !in COUNT_FORMATTERS) {
            throw PatchException(
                "Show exact counts: ${formatters.size} count formatters: ${formatters.map { it.originalClassDef.type }}",
            )
        }
        val compactFormatters = CompactCountFormatterFingerprint.matchAll()
        if (compactFormatters.size !in COMPACT_COUNT_FORMATTERS) {
            throw PatchException(
                "Show exact counts: ${compactFormatters.size} compact count formatters: " +
                    "${compactFormatters.map { it.originalClassDef.type }}",
            )
        }
        val plainFormatters = PlainCountFormatterFingerprint.matchAll()
        if (plainFormatters.size !in PLAIN_COUNT_FORMATTERS) {
            throw PatchException(
                "Show exact counts: ${plainFormatters.size} plain count formatters: " +
                    "${plainFormatters.map { it.originalClassDef.type }}",
            )
        }
        // LIVE's own counts (gift coins, the supporters list's scores) stay as PineDrama shows
        // them: 48.2.3 has no getDisplayCountByNumberOfDigitsForCoin to find their class by.
        (formatters + compactFormatters).forEach { it.method.hookCountFormatter() }
        plainFormatters.forEach { it.method.hookPlainCountFormatter() }
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableExactCounts()V",
        )
    }
}

/** ExactCounts' answer first in a count formatter, and PineDrama's text when it has none. */
internal fun MutableMethod.hookCountFormatter() = askExactCounts("p0, p1", "J")

/** The same in a plain count formatter, asked with the parameter that holds its count. */
internal fun MutableMethod.hookPlainCountFormatter() {
    val parameters = plainCountParameters()
    askExactCounts(
        PLAIN_COUNT_PARAMETERS.getValue(parameters),
        if ("Ljava/lang/Number;" in parameters) "Ljava/lang/Number;" else parameters.single(),
    )
}

/** [registers] hold the count, of [type]. v0 is a local the method writes before it reads. */
private fun MutableMethod.askExactCounts(registers: String, type: String) {
    addInstructionsWithLabels(
        0,
        """
            invoke-static {$registers}, $EXACT_COUNTS_DESCRIPTOR->format($type)Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :pinedrama
            return-object v0
        """,
        ExternalLabel("pinedrama", getInstruction(0)),
    )
}
