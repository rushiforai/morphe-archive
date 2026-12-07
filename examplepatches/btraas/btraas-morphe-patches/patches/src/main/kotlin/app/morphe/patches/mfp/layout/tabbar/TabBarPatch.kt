package app.morphe.patches.mfp.layout.tabbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.mfp.misc.settings.settingsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.patches.mfp.shared.Constants.TAB_BAR_VIEW
import app.morphe.patcher.util.findFreeRegister
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/TabBarPatch;"

private const val MAIN_ACTIVITY =
    "Lcom/myfitnesspal/feature/main/ui/MainActivity;"

private const val TAB_LISTENER_INTERFACE =
    "Lcom/myfitnesspal/feature/main/ui/bottomNav/BottomNavWithAddButtonView\$a;"

/**
 * Constructor of the Coach bottom tab, which is reused as the Diary tab.
 */
internal object CoachTabConstructorFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("coach"),
        string("Coach"),
    )
)

/**
 * Bottom tab bar listener, called when a tab is tapped.
 */
internal object TabTappedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    custom = { _, classDef ->
        classDef.interfaces.contains(TAB_LISTENER_INTERFACE)
    }
)

private const val DIARY_TAB_EXTENSION =
    "Lapp/morphe/extension/mfp/patches/DiaryTabPatch;"

internal object DiaryActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/myfitnesspal/feature/diary/ui/diaryV2/DiaryV2Activity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * The diary back arrow: an icon button composable called with the test tag "DiaryV2Back".
 */
internal object DiaryBackButtonFingerprint : Fingerprint(
    filters = listOf(
        string("DiaryV2Back"),
        anyInstruction(
            opcode(Opcode.INVOKE_STATIC),
            opcode(Opcode.INVOKE_STATIC_RANGE),
            location = MatchAfterWithin(25)
        ),
    )
)

@Suppress("unused")
val tabBarPatch = bytecodePatch(
    name = "Customize tab bar",
    description = "Adds options to show or hide tab bar items, and a Diary tab that opens the full diary."
) {
    compatibleWith(COMPATIBILITY_MFP)

    dependsOn(settingsPatch)

    execute {
        // The extension finds the tab bar view by its class name.
        if (classDefByOrNull(TAB_BAR_VIEW) == null) throw PatchException("Tab bar view $TAB_BAR_VIEW not found")

        val coachTabType = CoachTabConstructorFingerprint.originalClassDef.type
        val coachTabField = CoachTabConstructorFingerprint.originalClassDef.fields.first {
            it.type == coachTabType && AccessFlags.STATIC.isSet(it.accessFlags)
        }.name

        // Customize the tab list where the tab bar state is built.
        Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            parameters = listOf("Z", "Z", "Z"),
            filters = listOf(
                fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = coachTabType)
            )
        ).method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val stateRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            val coachRegister = findFreeRegister(returnIndex, stateRegister)

            addInstructions(
                returnIndex,
                """
                    sget-object v$coachRegister, $coachTabType->$coachTabField:$coachTabType
                    invoke-static { v$stateRegister, v$coachRegister }, $EXTENSION_CLASS->customizeTabs(Ljava/lang/Object;Ljava/lang/Object;)V
                """
            )
        }

        // Open the diary when the Diary tab is tapped.
        TabTappedFingerprint.method.apply {
            val activityField = TabTappedFingerprint.originalClassDef.fields.first {
                it.type == MAIN_ACTIVITY
            }.name

            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $definingClass->$activityField:$MAIN_ACTIVITY
                    invoke-static { p1, v0, p0 }, $EXTENSION_CLASS->onTabTapped(Ljava/lang/Object;Landroid/app/Activity;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                    :original
                    nop
                """
            )
        }

        // Diary tab: tab bar in the diary screen, added after its content is set.
        DiaryActivityOnCreateFingerprint.method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstructions(
                returnIndex,
                "invoke-static { p0 }, $DIARY_TAB_EXTENSION->onDiaryCreated(Landroid/app/Activity;)V"
            )
        }

        // Diary tab: hide the diary back arrow. The arrow is a shared icon button
        // composable called with the test tag "DiaryV2Back". Returning before the
        // composable starts its group is safe.
        DiaryBackButtonFingerprint.let {
            val iconButtonReference = it.instructionMatches.last()
                .getInstruction<ReferenceInstruction>().reference as MethodReference

            Fingerprint(
                definingClass = iconButtonReference.definingClass,
                name = iconButtonReference.name,
                returnType = "V",
                parameters = iconButtonReference.parameterTypes.map { type -> type.toString() },
            ).method.apply {
                // Static method: the test tag is the 5th parameter.
                val testTagRegister = "p4"
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { $testTagRegister .. $testTagRegister }, $DIARY_TAB_EXTENSION->hideIconButton(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :show
                        return-void
                        :show
                        nop
                    """
                )
            }
        }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
