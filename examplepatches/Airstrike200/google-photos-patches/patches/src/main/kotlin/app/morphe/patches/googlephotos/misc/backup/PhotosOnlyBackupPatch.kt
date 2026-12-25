package app.morphe.patches.googlephotos.misc.backup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.flags.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findMutableMethodOf
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private const val FILTER_CLASS = "Lapp/morphe/extension/shared/patches/PhotosOnlyBackupFilter;"

/**
 * The video half of upstream's removed "Backup folder control" patch. That patch also took the
 * camera folder out of automatic backup; this one leaves which folders are backed up alone.
 */
@Suppress("unused")
val photosOnlyBackupPatch = bytecodePatch(
    name = "Back up photos only",
    description = "Adds a switch in Morphe Settings that makes automatic backup skip videos. " +
        "Off until you turn it on. Backing up a video by hand and Free up storage still work.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(settingsPatch)

    execute {
        val logger = Logger.getLogger("PhotosOnlyBackup")
        // The first parameter names the table the query reads; the filter needs it.
        val found = BackupEligibilityQueryFingerprint.methodOrNull?.takeIf {
            it.parameterTypes.firstOrNull()?.toString()?.startsWith("L") == true
        }

        if (found == null) {
            // Without the hook the switch would do nothing, so it is not offered.
            logger.warning("Automatic backup query not found: the photos only switch is left out")
        } else {
            val method = mutableClassDefBy(found.definingClass).findMutableMethodOf(found)
            val implementation = method.implementation!!

            // Every exit hands its finished WHERE clause to the filter. Last first, so the earlier
            // indices stay valid; at the control flow label, so a branch to the return counts too.
            val exits = implementation.instructions.toList()
                .withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index to (it.value as OneRegisterInstruction).registerA }
            check(exits.isNotEmpty()) { "Backup query method has no return-object" }
            exits.asReversed().forEach { (index, register) ->
                method.addInstructionsAtControlFlowLabel(
                    index,
                    """
                    invoke-static/range { v$register .. v$register }, $FILTER_CLASS->applyPhotosOnlyFilter(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                    """.trimIndent(),
                )
            }

            val thisRegisters = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
            val wideParameters = method.parameterTypes.count { it.toString() in listOf("J", "D") }
            val inRegisters = thisRegisters + method.parameterTypes.size + wideParameters
            val firstParameter = implementation.registerCount - inRegisters + thisRegisters
            method.addInstructions(
                0,
                "invoke-static/range { v$firstParameter .. v$firstParameter }, " +
                    "$FILTER_CLASS->onBackupQueryStart(Ljava/lang/Object;)V",
            )

            setExtensionIsPatchIncluded(FILTER_CLASS)
            logger.info("Bound automatic backup query (${method.definingClass}->${method.name})")
        }
    }
}
