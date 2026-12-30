package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val UNLOCK = "Lapp/template/extension/MenuUnlock;"

private val FIREFOX_MENU = Compatibility(
    name = "Firefox",
    packageName = "org.mozilla.firefox",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF7139,
    targets = listOf(
        AppTarget(version = "162.0.3", isExperimental = true),
        AppTarget(version = "161.0.1", isExperimental = true),
    ),
)

@Suppress("unused")
val unlockMenuPatch = patch(
    name = "Unlock menu customization",
    description = "Lets every menu section be hidden, including Settings. On Firefox versions with " +
        "the pencil button, also lets the icon rows be edited.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    extendWith("extensions/extension.mpe")

    execute {
        var hooks = 0
        classDefByStrings("accounts_and_settings").toList().forEach { found ->
            mutableClassDefBy(found.type).methods
                .filter { it.name == "<clinit>" }
                .forEach methods@{ method ->
                    val code = method.instructionsOrNull?.toList() ?: return@methods
                    for (index in code.indices.reversed()) {
                        val instruction = code[index]
                        if (instruction.opcode != Opcode.SPUT_OBJECT) continue
                        val field = (instruction as ReferenceInstruction).reference as FieldReference
                        if (field.type != "Ljava/util/Set;") continue
                        val register = (instruction as OneRegisterInstruction).registerA
                        method.addInstructions(
                            index,
                            """
                                invoke-static/range { v$register .. v$register }, $UNLOCK->adjust(Ljava/util/Set;)Ljava/util/Set;
                                move-result-object v$register
                            """,
                        )
                        hooks++
                    }
                }
        }
        if (hooks == 0) throw PatchException("Menu section lists not found.")
    }
}
