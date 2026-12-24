// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.enableultra

import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.isCallTo
import app.edbfi.patches.shared.one
import app.edbfi.patches.shared.prototype
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.smali
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SETTINGS_SEARCH = "$EXTENSION/SettingsSearch;"

/**
 * Makes Settings Search leave out retired rows, and rows hidden in their layout or in a hidden category: the key it checks
 * each row by comes from the extension. It reads each screen's layout without the screen's own code, so only the layout's
 * visibility counts. [setVisible] is `Preference.setVisible`; the getter of the flag it writes is `isVisible`, renamed by
 * R8 like `getParent`.
 */
internal fun skipRowsInSearch(
    method: MutableMethod,
    searchable: MethodReference,
    setVisible: MethodReference,
): List<Edit> {
    val preference = classDefByOrNull(PREFERENCE) ?: throw PatchException("No class $PREFERENCE")
    val setter = preference.methods.singleOrNull { isCallTo(setVisible, it) } ?: throw PatchException("No ${setVisible.smali()}")
    val flags = setter.implementation?.instructions?.filter { it.opcode == Opcode.IPUT_BOOLEAN }?.mapNotNull { it.getReference<FieldReference>() }
    val flag = flags?.distinct()?.singleOrNull()?.takeIf { it.definingClass == PREFERENCE }
        ?: throw PatchException("${setVisible.smali()} doesn't write one flag of a preference")
    val getters = preference.methods.filter { method ->
        val code = method.implementation?.instructions?.toList()
        AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) && method.prototype == "()Z" &&
            code?.map { it.opcode } == listOf(Opcode.IGET_BOOLEAN, Opcode.RETURN) &&
            code[0].getReference<FieldReference>().let { it?.name == flag.name && it.definingClass == flag.definingClass && it.type == flag.type }
    }
    val isVisible = getters.one("getter of a preference's visibility")
    val parents = preference.methods.filter {
        AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.prototype == "()Landroidx/preference/PreferenceGroup;"
    }
    val getParent = parents.one("getter of a preference's group")

    // `if (searchable(row.getKey()))`, once for each row of the screen and once for each row of a category.
    val code = method.instructions
    val calls = code.indices.filter { isCallTo(code[it].getReference<MethodReference>(), searchable) }
    if (calls.size != 2) throw PatchException("Expected two Settings Search key checks in ${method.name}, found ${calls.size}")
    val reads = calls.map { call ->
        val read = code.getOrNull(call - 2) as? FiveRegisterInstruction
        val getKey = read?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.getReference<MethodReference>()
        val key = code.getOrNull(call - 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
        if (getKey?.definingClass != PREFERENCE || getKey.prototype != "()Ljava/lang/String;" || (code[call] as? FiveRegisterInstruction)?.registerD != key?.registerA || key == null) {
            throw PatchException("${method.name} doesn't check a row's key before listing it")
        }
        Triple(call - 2, read.registerC, getKey)
    }
    return reads.map { (index, row) ->
        method.replace(index, "invoke-static { v$row }, $SETTINGS_SEARCH->key(Ljava/lang/Object;)Ljava/lang/String;")
    } + listOf(
        fillStandIn(
            "$SETTINGS_SEARCH->rowKey(Ljava/lang/Object;)Ljava/lang/String;",
            locals = 0,
            """
                check-cast p0, $PREFERENCE
                invoke-virtual { p0 }, ${reads.map { it.third }.distinct().one("getter of a row's key").smali()}
                move-result-object p0
                return-object p0
            """,
        ),
        fillStandIn(
            "$SETTINGS_SEARCH->isShown(Ljava/lang/Object;)Z",
            locals = 1,
            """
                check-cast p0, $PREFERENCE
                invoke-virtual { p0 }, ${isVisible.smali()}
                move-result v0
                if-eqz v0, :shown
                invoke-virtual { p0 }, ${getParent.smali()}
                move-result-object p0
                if-eqz p0, :shown
                invoke-virtual { p0 }, ${isVisible.smali()}
                move-result v0
                :shown
                return v0
            """,
        ),
    )
}
