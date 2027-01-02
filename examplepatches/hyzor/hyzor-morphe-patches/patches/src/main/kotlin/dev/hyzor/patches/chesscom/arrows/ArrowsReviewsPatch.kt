/*
 * Copyright 2026 Showshin
 * https://github.com/Showshin/Showshin-Patches
 *
 * Ported into hyzor's chess.com patches (GPL-3.0).
 */

package dev.hyzor.patches.chesscom.arrows

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.hyzor.patches.chesscom.misc.settings.settingsPatch
import dev.hyzor.patches.chesscom.shared.Constants
import dev.hyzor.patches.chesscom.shared.addArrowsState
import dev.hyzor.patches.chesscom.shared.markFeaturePatched
import dev.hyzor.patches.chesscom.shared.mutableStateFactory
import dev.hyzor.patches.chesscom.shared.returnString
import dev.hyzor.patches.chesscom.shared.toBinaryName

private const val ARROWS_CHIP = "${Constants.EXTENSION_PACKAGE}/arrows/ArrowsChip;"

/** The Game Review bottom bar's Compose label; its class also builds the action list. */
private const val REVIEW_ACTIONS_LABEL = "GameReviewBottomActions"

/**
 * Game Review's own bottom bar draws a list of actions, so Arrows and Clear go in as two more of
 * them instead of floating over the board.
 */
@Suppress("unused")
val arrowsReviewsPatch = patch(
    name = "Arrows in reviews",
    description = "Adds Arrows and Clear to Game Review's bottom bar. While Arrows is on, " +
        "dragging on the board draws an arrow and tapping marks a square, as on the website, and " +
        "pieces don't move. Clear joins Arrows while drawing and folds away when it is switched off, " +
        "so the bar keeps its space.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, arrowsCorePatch)

    execute {
        markFeaturePatched("arrowsReviewsPatched")

        // The review bar's button composable: (buttons, action, modifier, location, enabled,
        // composer, changed, defaults). 4.10.31 dropped the badge count; 4.10.42 uses 8 params.
        val actionConstructor = listOf(
            "Ljava/lang/String;",
            "Ljava/lang/Integer;",
            "Lkotlin/jvm/functions/Function0;",
            "Lkotlin/jvm/functions/Function1;",
            "Z",
            "Z",
            "I",
        )
        val modifier = "Landroidx/compose/ui/b;"
        class ActionsCall(
            val type: String,
            val name: String,
            val parameters: String,
            val index: Int,
            val register: Int,
            val isRange: Boolean,
            val barType: String,
        )
        val calls = mutableListOf<ActionsCall>()
        classDefByStrings(REVIEW_ACTIONS_LABEL).forEach { classDef ->
            classDef.methods.forEach { method ->
                method.implementation?.instructions?.toList()?.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.INVOKE_STATIC &&
                        instruction.opcode != Opcode.INVOKE_STATIC_RANGE
                    ) {
                        return@forEachIndexed
                    }
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        ?: return@forEachIndexed
                    val types = reference.parameterTypes.map(CharSequence::toString)
                    val barCall = when {
                        types.size == 9 &&
                            types[2] == modifier &&
                            types[4] == "Ljava/lang/Integer;" &&
                            types[5] == "Z" &&
                            types[7] == "I" &&
                            types[8] == "I" -> true
                        types.size == 8 &&
                            types[2] == modifier &&
                            types[4] == "Z" &&
                            types[6] == "I" &&
                            types[7] == "I" -> true
                        else -> false
                    }
                    if (!barCall) return@forEachIndexed
                    val register = when (instruction) {
                        is RegisterRangeInstruction -> instruction.startRegister
                        is FiveRegisterInstruction -> instruction.registerC
                        else -> return@forEachIndexed
                    }
                    calls += ActionsCall(
                        classDef.type,
                        method.name,
                        method.parameterTypes.joinToString(""),
                        index,
                        register,
                        instruction is RegisterRangeInstruction,
                        types[0],
                    )
                }
            }
        }
        if (calls.isEmpty()) {
            throw PatchException(
                "Game Review's bottom bar was not found in $REVIEW_ACTIONS_LABEL; the bar call shape moved in this build",
            )
        }

        // The action class sits beside the bar's state class: it is the one with the bar's action constructor.
        val barPackage = calls.first().barType.substringBeforeLast('/') + "/"
        val actionTypes = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(barPackage) &&
                classDef.methods.any { method ->
                    method.name == "<init>" &&
                        method.parameterTypes.map(CharSequence::toString) == actionConstructor
                }
            ) {
                actionTypes += classDef.type
            }
        }
        if (actionTypes.size != 1) {
            throw PatchException("Expected one Game Review bar action class in $barPackage, found ${actionTypes.size}")
        }
        val actionType = actionTypes.single()
        mutableClassDefBy(ARROWS_CHIP).methods.first { it.name == "actionType" }
            .returnString(actionType.toBinaryName())

        // A State of ours for the review bar: it reads it, so Clear appears and folds away when
        // drawing starts and stops.
        val stateFactory = mutableStateFactory()
            ?: throw PatchException("Compose mutableStateOf was not found for the review bar")

        val stateMethods = mutableSetOf<String>()
        calls.groupBy { Triple(it.type, it.name, it.parameters) }.forEach { (key, group) ->
            val method = mutableClassDefBy(key.first).methods.firstOrNull {
                it.name == key.second &&
                    it.parameterTypes.joinToString("") == key.third &&
                    it.implementation != null
            } ?: throw PatchException("The review bar method was not found in ${key.first}")
            group.sortedByDescending { it.index }.forEach { call ->
                val invoke = if (call.isRange) {
                    "invoke-static/range { v${call.register} .. v${call.register} }, " +
                        "$ARROWS_CHIP->addActions(Ljava/lang/Object;)V"
                } else {
                    "invoke-static { v${call.register} }, $ARROWS_CHIP->addActions(Ljava/lang/Object;)V"
                }
                method.addInstructions(call.index, invoke)
            }
            if (stateMethods.add(key.first + "->" + key.second + key.third)) {
                try {
                    method.addArrowsState(stateFactory)
                } catch (throwable: Throwable) {
                    throw PatchException("The arrows state failed in ${key.first}->${key.second}: $throwable")
                }
            }
        }
    }
}
