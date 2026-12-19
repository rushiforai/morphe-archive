package app.larptok.patches.hub

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val WHATS_NEW_CELL_VM =
    "Lcom/ss/android/ugc/aweme/setting/ui/rvmpcompose/group/support/cells/WhatsNewCellVM;"
internal const val WHATS_NEW_TITLE = "What's New"
private const val WHATS_NEW_STATE_TO_STRING = "WhatsNewCellState(eventSink="

private fun Method.hasString(value: String) = implementation?.instructions?.any {
    (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
        it.getReference<StringReference>()?.string == value
} == true

/** Kotlin's sortedWith(Comparator, Iterable): owner and name are obfuscated, the shape is not. */
internal fun MethodReference.isRowsSort() =
    parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Comparator;", "Ljava/lang/Iterable;") &&
        returnType == "Ljava/util/List;"

internal fun Method.rowsSortIndices(): List<Int> =
    implementation?.instructions?.withIndex()?.filter { (_, instruction) ->
        instruction.opcode == Opcode.INVOKE_STATIC && instruction.getReference<MethodReference>()?.isRowsSort() == true
    }?.map { it.index }.orEmpty()

/**
 * The click handler of the hidden "What's New" settings row: the cell VM's one (Context)V method.
 * On release builds it does nothing, because the row is meant for TikTok's internal test channel.
 */
internal object WhatsNewCellClickFingerprint : Fingerprint(
    definingClass = WHATS_NEW_CELL_VM,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * The two-argument constructor of the row's state, which hard-codes the title "What's New".
 * Its class is identified by the label its generated toString() writes.
 */
internal object WhatsNewStateConstructorFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(WHATS_NEW_TITLE),
    custom = { method, classDef ->
        method.name == "<init>" && classDef.methods.any { it.name == "toString" && it.hasString(WHATS_NEW_STATE_TO_STRING) }
    },
)

/** The compose pass of Settings and privacy that sorts every group's rows into the visible list. */
internal object SettingsRowsFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type.endsWith("/SettingsComposeRvmpFragment;") && method.rowsSortIndices().isNotEmpty()
    },
)
