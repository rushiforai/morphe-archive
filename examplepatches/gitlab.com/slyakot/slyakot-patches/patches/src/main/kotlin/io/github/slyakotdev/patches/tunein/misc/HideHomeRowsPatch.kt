package io.github.slyakotdev.patches.tunein.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.slyakotdev.patches.tunein.pro.HomeRowsLoadedFingerprint
import io.github.slyakotdev.patches.tunein.pro.HomeRowsLoadedFingerprint43
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

private const val HOME_ROWS = "Lio/github/slyakotdev/extension/tunein/HomeRows;"
private const val MULTI_SELECT = "Landroidx/preference/MultiSelectListPreference;"

@Suppress("unused")
val hideHomeRowsPatch = patch(
    name = "Hide Home rows",
    description = "Adds a \"Hide Home rows\" list to Settings → Patch settings. Tick any row seen on " +
        "the Home tabs (banners, collections, recommendations) to remove it from Home.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    dependsOn(patchSettingsPatch)

    execute {
        // ViewModelFragment.onLoadFinished: filter the rows before they reach the adapter.
        val loaded = HomeRowsLoadedFingerprint43.matchOrNull() ?: HomeRowsLoadedFingerprint.match()
        loaded.method.apply {
            val instructions = implementation!!.instructions.toList()
            val rowsIndex = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_INTERFACE &&
                    (it as ReferenceInstruction).reference.toString().endsWith("()Ljava/util/List;")
            }
            check(rowsIndex >= 0 && instructions[rowsIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
                "Could not locate the row list in ViewModelFragment"
            }
            val rows = (instructions[rowsIndex + 1] as OneRegisterInstruction).registerA
            addInstructions(
                rowsIndex + 2,
                """
                    invoke-static/range { p0 .. p0 }, $HOME_ROWS->setPage(Ljava/lang/Object;)V
                    invoke-static { v$rows }, $HOME_ROWS->filter(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$rows
                """,
            )
        }

        // The choices are only known at run time. TuneIn has no other multi-select list in use,
        // and the row names double as the saved values.
        val multiSelect = mutableClassDefBy(MULTI_SELECT)
        val arrayFields = multiSelect.fields
            .filter { it.type == "[Ljava/lang/CharSequence;" }.map { it.name }
        check(arrayFields.size == 2) { "Unexpected MultiSelectListPreference fields: $arrayFields" }
        // The constructor that the others call, or the only one.
        multiSelect.methods.filter { it.name == "<init>" }.single { constructor ->
            constructor.implementation!!.instructions.any { it.opcode == Opcode.IPUT_OBJECT }
        }.apply {
            val returnIndex = implementation!!.instructions.toList()
                .indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                returnIndex,
                """
                    invoke-static { }, $HOME_ROWS->choices()[Ljava/lang/CharSequence;
                    move-result-object p1
                    iput-object p1, p0, $MULTI_SELECT->${arrayFields[0]}:[Ljava/lang/CharSequence;
                    iput-object p1, p0, $MULTI_SELECT->${arrayFields[1]}:[Ljava/lang/CharSequence;
                """,
            )
        }

        addPatchRow(
            tag = "MultiSelectListPreference",
            setting = PatchSetting.HIDDEN_HOME_ROWS,
            title = "Hide Home rows",
            summary = "Choose rows to remove from Home. A row is listed here once Home has shown it",
            extraAttributes = "",
        )
    }
}
