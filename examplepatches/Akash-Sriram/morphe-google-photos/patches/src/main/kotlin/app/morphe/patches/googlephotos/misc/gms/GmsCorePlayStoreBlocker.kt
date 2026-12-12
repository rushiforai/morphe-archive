package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.shared.misc.gms.PackageNameConfig
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.util.matchAllMethodIndicesForEach
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import java.util.logging.Logger

private const val EXTENSION_CLASS = "Lapp/morphe/extension/shared/patches/DisablePlayStoreUpdatesPatch;"

/**
 * Injects bytecode hooks to return the original version code when [PackageNameConfig.useOfficialPackageName] is enabled,
 * preventing internal Google Photos version logic from being confused by the Integer.MAX_VALUE manifest version code.
 */
internal fun BytecodePatchContext.applyGmsCorePlayStoreBlockerFinalize() {
    if (!PackageNameConfig.useOfficialPackageName) return

    val originalVersionCode = PackageNameConfig.originalVersionCode
    if (originalVersionCode <= 0) return

    Fingerprint(
        definingClass = EXTENSION_CLASS,
        name = "originalVersionCode",
    ).method.returnEarly(originalVersionCode)

    val logger by lazy { Logger.getLogger("GmsCorePlayStoreBlocker") }
    val extensionClassPrefix = EXTENSION_CLASS.removeSuffix(";")

    Fingerprint(
        filters = listOf(
            fieldAccess(
                opcode = Opcode.IGET,
                smali = "Landroid/content/pm/PackageInfo;->versionCode:I",
            ),
        ),
        custom = { _, classDef ->
            !classDef.type.startsWith(extensionClassPrefix)
        },
    ).matchAllMethodIndicesForEach(requireMatches = false) { index ->
        val instruction = this.getInstruction<TwoRegisterInstruction>(index)
        val moveResultRegister = instruction.registerA
        val packageInfoRegister = instruction.registerB
        val moveResultIndex = index + 1

        if (moveResultRegister >= 16) {
            val provider = getFreeRegisterProvider(
                moveResultIndex,
                1,
                moveResultRegister,
                packageInfoRegister,
            )
            if (!provider.hasFreeRegisters()) {
                logger.warning("Method does not have enough free registers, version code may not be overridden for: $this")
                return@matchAllMethodIndicesForEach
            }
            val free = provider.getFreeRegister()
            if (free >= 16) {
                logger.warning("No 4-bit register available, version code may not be overridden for: $this")
                return@matchAllMethodIndicesForEach
            }

            addInstructions(
                moveResultIndex,
                """
                    move-result v$free
                    move/from16 v$moveResultRegister, v$free
                """.trimIndent(),
            )
        } else {
            addInstruction(
                moveResultIndex,
                "move-result v$moveResultRegister",
            )
        }

        replaceInstruction(
            index,
            "invoke-static/range { v$packageInfoRegister .. v$packageInfoRegister }, " +
                "$EXTENSION_CLASS->getVersionCode(Landroid/content/pm/PackageInfo;)I",
        )
    }

    Fingerprint(
        filters = listOf(
            methodCall(
                opcode = Opcode.INVOKE_VIRTUAL,
                smali = "Landroid/content/pm/PackageInfo;->getLongVersionCode()J",
            ),
        ),
        custom = { _, classDef ->
            !classDef.type.startsWith(extensionClassPrefix)
        },
    ).matchAllMethodIndicesForEach(requireMatches = false) { index ->
        if (getInstruction(index + 1).opcode != Opcode.MOVE_RESULT_WIDE) {
            return@matchAllMethodIndicesForEach
        }
        val register = getInstruction<FiveRegisterInstruction>(index).registerC

        replaceInstruction(
            index,
            "invoke-static/range { v$register .. v$register }, " +
                "$EXTENSION_CLASS->getVersionCodeLong(Landroid/content/pm/PackageInfo;)J",
        )
    }
}
