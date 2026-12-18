package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TABLET_ACTION_BAR_EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/fullscreen/YouTubeTabletActionBarHelper;"

private const val RESTORE_ACTION_BAR_CLASS =
    "Lapp/morphe/extension/youtube/patches/RestoreOldVideoActionBarPatch;"

private const val RESTORE_ACTION_BAR_LAYOUT_ENUM =
    "Lapp/morphe/extension/youtube/patches/RestoreOldVideoActionBarPatch\$VideoActionBarLayout;"

private object YtTabActionBarRestoreOldActionBarClinitFingerprint : Fingerprint(
    definingClass = RESTORE_ACTION_BAR_CLASS,
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(smali = "Lapp/morphe/extension/shared/Utils;->isTablet()Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately())
    )
)

private object YtTabActionBarFixFlagClinitFingerprint : Fingerprint(
    definingClass = RESTORE_ACTION_BAR_CLASS,
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SPUT_BOOLEAN,
            definingClass = RESTORE_ACTION_BAR_CLASS,
            name = "FIX_VIDEO_ACTION_BAR"
        )
    )
)

private object YtTabActionBarGetTwoRowsSectionFingerprint : Fingerprint(
    definingClass = RESTORE_ACTION_BAR_CLASS,
    name = "getTwoRowsSection",
    returnType = "[B",
    parameters = listOf("Lcom/google/protobuf/MessageLite;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = RESTORE_ACTION_BAR_CLASS,
            type = RESTORE_ACTION_BAR_LAYOUT_ENUM
        )
    )
)

@Suppress("unused")
val tabletVideoActionBarPatch = patch(
    name = "Tablet video action bar layout",
    description = "Allows Morphe's Video action bar layout setting (including the single-row Minimal icon style and Classic one-row) to work on tablets natively without altering the tablet Up Next / More videos layout.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeAddonPreferences(
            targetScreenKey = "morphe_player_screen",
            dedupeKey = "morphe_yt_tablet_action_bar_enabled",
            afterKey = "morphe_video_action_bar_layout"
        ) {
            appendSwitch(
                key = "morphe_yt_tablet_action_bar_enabled",
                title = "Apply video action bar layout on tablets",
                summary = "Use the selected Video action bar layout (such as single-row Minimal icons) on tablets without changing Up Next"
            )
        }
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

        // 1. Keep FIX_VIDEO_ACTION_BAR false on tablets so Morphe never overrides
        //    X-Youtube-Cold-Config-Data or reverts the modern 'More videos' overlay on tablets.
        var fixFlagHooked = false
        YtTabActionBarFixFlagClinitFingerprint.clearMatch()
        runCatching { YtTabActionBarFixFlagClinitFingerprint.matchOrNull() }
            .getOrNull()
            ?.let { match ->
                match.method.apply {
                    val instrs = implementation?.instructions?.toList() ?: return@apply
                    val alreadyHooked = instrs.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                        ref != null
                            && ref.definingClass == TABLET_ACTION_BAR_EXTENSION_CLASS
                            && ref.name == "overrideFixVideoActionBar"
                    }
                    if (alreadyHooked) {
                        fixFlagHooked = true
                        return@apply
                    }

                    val sputIndex = match.instructionMatches[0].index
                    val flagReg = getInstruction<OneRegisterInstruction>(sputIndex).registerA
                    addInstructions(
                        sputIndex,
                        """
                            invoke-static/range { v$flagReg .. v$flagReg }, $TABLET_ACTION_BAR_EXTENSION_CLASS->overrideFixVideoActionBar(Z)Z
                            move-result v$flagReg
                        """
                    )
                    fixFlagHooked = true
                }
            }

        // 2. Unlock Morphe's RestoreOldVideoActionBarPatch.LAYOUT on tablets by overriding its
        //    Utils.isTablet() check in <clinit> when this setting is enabled.
        var isTabletHooked = false
        YtTabActionBarRestoreOldActionBarClinitFingerprint.clearMatch()
        runCatching { YtTabActionBarRestoreOldActionBarClinitFingerprint.matchOrNull() }
            .getOrNull()
            ?.let { match ->
                match.method.apply {
                    val instrs = implementation?.instructions?.toList() ?: return@apply
                    val alreadyHooked = instrs.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                        ref != null
                            && ref.definingClass == TABLET_ACTION_BAR_EXTENSION_CLASS
                            && ref.name == "overrideIsTabletForActionBar"
                    }
                    if (alreadyHooked) {
                        isTabletHooked = true
                        return@apply
                    }

                    val moveResultIndex = match.instructionMatches[1].index
                    val resultReg = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
                    addInstructions(
                        moveResultIndex + 1,
                        """
                            invoke-static/range { v$resultReg .. v$resultReg }, $TABLET_ACTION_BAR_EXTENSION_CLASS->overrideIsTabletForActionBar(Z)Z
                            move-result v$resultReg
                        """
                    )
                    isTabletHooked = true
                }
            }

        // 3. Convert native tablet SlimVideoMetadataSectionRenderer rows
        //    (compact_channel_bar.e + video_action_bar.e) into a single-row
        //    compactify_video_action_bar.e element in place, preserving LARGE_FORM_FACTOR
        //    so tablet Up Next / More videos stays 100% native and untouched.
        var twoRowsHooked = false
        YtTabActionBarGetTwoRowsSectionFingerprint.clearMatch()
        runCatching { YtTabActionBarGetTwoRowsSectionFingerprint.matchOrNull() }
            .getOrNull()
            ?.let { match ->
                match.method.apply {
                    val impl = implementation ?: return@apply
                    if (impl.registerCount < 2) {
                        return@apply
                    }
                    val alreadyHooked = impl.instructions.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                        ref != null
                            && ref.definingClass == TABLET_ACTION_BAR_EXTENSION_CLASS
                            && ref.name == "maybeConvertTabletSection"
                    }
                    if (alreadyHooked) {
                        twoRowsHooked = true
                        return@apply
                    }

                    val layoutField = match.instructionMatches[0].fieldReference
                    val convertCall = if (impl.registerCount > 16) {
                        """
                            move-object/from16 v0, p0
                            sget-object v1, $layoutField
                            invoke-static/range { v0 .. v1 }, $TABLET_ACTION_BAR_EXTENSION_CLASS->maybeConvertTabletSection(Lcom/google/protobuf/MessageLite;Ljava/lang/Enum;)[B
                            move-result-object v0
                            if-eqz v0, :continue_original
                            return-object v0
                            :continue_original
                            nop
                        """
                    } else {
                        """
                            sget-object v0, $layoutField
                            invoke-static { p0, v0 }, $TABLET_ACTION_BAR_EXTENSION_CLASS->maybeConvertTabletSection(Lcom/google/protobuf/MessageLite;Ljava/lang/Enum;)[B
                            move-result-object v0
                            if-eqz v0, :continue_original
                            return-object v0
                            :continue_original
                            nop
                        """
                    }
                    addInstructions(0, convertCall)
                    twoRowsHooked = true
                }
            }

        val hookFlags =
            (if (fixFlagHooked) 1 else 0) or
            (if (isTabletHooked) 2 else 0) or
            (if (twoRowsHooked) 4 else 0)
        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.apply {
                val impl = implementation ?: return@apply
                val alreadyHooked = impl.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.getReference<MethodReference>()
                    ref != null
                        && ref.definingClass == TABLET_ACTION_BAR_EXTENSION_CLASS
                        && ref.name == "onTabletActionBarEnabled"
                }
                if (alreadyHooked) {
                    return@apply
                }
                if (impl.registerCount >= 4) {
                    addInstructions(
                        0,
                        """
                            move-object/from16 v0, p0
                            const/4 v1, $hookFlags
                            invoke-static/range { v0 .. v1 }, $TABLET_ACTION_BAR_EXTENSION_CLASS->onTabletActionBarEnabled(Landroid/app/Activity;I)V
                        """
                    )
                } else {
                    addInstructions(
                        0,
                        "invoke-static/range { p0 .. p0 }, " +
                            "$TABLET_ACTION_BAR_EXTENSION_CLASS->onTabletActionBarEnabled(Landroid/app/Activity;)V"
                    )
                }
            }
        }
    }
}
