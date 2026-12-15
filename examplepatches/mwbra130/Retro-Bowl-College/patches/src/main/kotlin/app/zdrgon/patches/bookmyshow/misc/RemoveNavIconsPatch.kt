package app.zdrgon.patches.bookmyshow.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zdrgon.patches.bookmyshow.shared.Constants.COMPATIBILITY_BOOK_MY_SHOW
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_DESCRIPTION
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_FINGERPRINT_NOT_MATCHED
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_LAYOUT_NOT_FOUND
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_LE_ACTIVITIES
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_LE_EVENTS
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_LE_PLAYS
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_LE_SPECIAL
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_LE_SPORTS
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_LOG
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_LOUNGE_HOST
import app.zdrgon.patches.bookmyshow.shared.Strings.REMOVE_NAV_ICONS_NAME
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private object NavTabsFingerprint : Fingerprint(
    definingClass = "Lcom/movie/bms/ui/screens/main/tabs/BottomBarDataManager;",
    name = "a",
    returnType = "V",
)

@Suppress("unused")
val removeNavIconsPatch = bytecodePatch(
    name = REMOVE_NAV_ICONS_NAME,
    description = REMOVE_NAV_ICONS_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_BOOK_MY_SHOW)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val method = NavTabsFingerprint.method
        val instructions = method.instructions
        val addCall = instructions.getOrNull(192)
        val addReference = (addCall as? ReferenceInstruction)?.reference as? MethodReference
        if (addCall?.opcode != Opcode.INVOKE_INTERFACE ||
            addReference?.definingClass != "Ljava/util/Collection;" ||
            addReference.name != "add"
        ) {
            throw PatchException(REMOVE_NAV_ICONS_LAYOUT_NOT_FOUND)
        }
        if (instructions.getOrNull(193)?.opcode != Opcode.MOVE_FROM16) {
            throw PatchException(REMOVE_NAV_ICONS_LAYOUT_NOT_FOUND)
        }
        val tooltipCall = instructions.getOrNull(188)
        val tooltipReference = (tooltipCall as? ReferenceInstruction)?.reference as? MethodReference
        if (tooltipCall?.opcode != Opcode.INVOKE_VIRTUAL ||
            tooltipReference?.definingClass != "Lcom/movie/bms/ui/screens/main/tabs/MainActivityBottomBarTabModel;" ||
            tooltipReference.name != "j0"
        ) {
            throw PatchException(REMOVE_NAV_ICONS_LAYOUT_NOT_FOUND)
        }

        try {
            method.addInstructionsWithLabels(
                188,
                """
                    move-object/from16 v3, v27
                    if-eqz v3, :keep_tab
                    invoke-virtual {v3}, Lcom/bms/models/cta/CTAModel;->getUrl()Ljava/lang/String;
                    move-result-object v3
                    if-eqz v3, :keep_tab
                    const-string v5, "$REMOVE_NAV_ICONS_LOUNGE_HOST"
                    invoke-virtual {v3, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v5
                    if-eqz v5, :check_events
                    goto :skip_tab
                    :check_events
                    nop
                    const-string v5, "$REMOVE_NAV_ICONS_LE_EVENTS"
                    invoke-virtual {v3, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v5
                    if-eqz v5, :check_plays
                    goto :skip_tab
                    :check_plays
                    nop
                    const-string v5, "$REMOVE_NAV_ICONS_LE_PLAYS"
                    invoke-virtual {v3, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v5
                    if-eqz v5, :check_activities
                    goto :skip_tab
                    :check_activities
                    nop
                    const-string v5, "$REMOVE_NAV_ICONS_LE_ACTIVITIES"
                    invoke-virtual {v3, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v5
                    if-eqz v5, :check_sports
                    goto :skip_tab
                    :check_sports
                    nop
                    const-string v5, "$REMOVE_NAV_ICONS_LE_SPORTS"
                    invoke-virtual {v3, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v5
                    if-eqz v5, :check_special
                    goto :skip_tab
                    :check_special
                    nop
                    const-string v5, "$REMOVE_NAV_ICONS_LE_SPECIAL"
                    invoke-virtual {v3, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                    move-result v5
                    if-eqz v5, :keep_tab
                    goto :skip_tab
                    :keep_tab
                    nop
                """.trimIndent(),
                ExternalLabel("skip_tab", instructions[193]),
            )
        } catch (e: Exception) {
            logger.warning(REMOVE_NAV_ICONS_FINGERPRINT_NOT_MATCHED)
            throw PatchException(REMOVE_NAV_ICONS_LAYOUT_NOT_FOUND, e)
        }
        logger.info(REMOVE_NAV_ICONS_LOG)
    }
}
