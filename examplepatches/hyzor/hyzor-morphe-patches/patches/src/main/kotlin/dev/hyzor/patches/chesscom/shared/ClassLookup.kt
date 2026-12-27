package dev.hyzor.patches.chesscom.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import com.android.tools.smali.dexlib2.iface.ClassDef

/**
 * The one class whose code holds [literal], usually the start of a data class's toString().
 *
 * R8 renames these classes on every release and hands the old name to an unrelated class, so a
 * pinned name can still resolve and be wrong. The printed text has survived every rename so far.
 */
internal fun classHolding(literal: String): ClassDef {
    val found = classDefByStrings(literal)
        .filterNot { it.type.startsWith(Constants.EXTENSION_PACKAGE) }
    return found.singleOrNull()
        ?: throw PatchException("Expected one class with the string \"$literal\", found ${found.map { it.type }}")
}
