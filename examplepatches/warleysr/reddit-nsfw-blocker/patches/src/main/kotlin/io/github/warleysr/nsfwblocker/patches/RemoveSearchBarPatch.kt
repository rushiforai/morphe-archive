/*
 * Copyright 2026 warleysr.
 * https://github.com/warleysr/reddit-nsfw-blocker
 *
 * Based on Morphe Patches, Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package io.github.warleysr.nsfwblocker.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getMutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.warleysr.nsfwblocker.patches.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

private const val EXTENSION_CLASS =
    "Lio/github/warleysr/nsfwblocker/extension/RemoveSearchBarPatch;"

/**
 * Revamped Home top app bar composable that renders the pill search bar
 * ("Find anything" / "Ask anything") tagged with "main_top_app_bar_search".
 */
private object HomeRevampTopAppBarFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("home_revamp_m1_app_bar"),
        string("main_top_app_bar_search")
    )
)

/**
 * Classic Main Top App Bar action lambdas rendering the search icon button
 * tagged with "main_top_app_bar_search".
 */
private object MainTopAppBarSearchButtonFingerprint : Fingerprint(
    name = "invoke",
    filters = listOf(
        string("main_top_app_bar_search")
    )
)

@Suppress("unused")
val removeSearchBarPatch = patch(
    name = "Remove search bar",
    description = "Removes the search bar and search icon from the home and main feed top app bar. " +
            "This patch cannot be turned off in the app settings."
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    extendWith("extensions/nsfwblocker.mpe")

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        // 1. Replace the Home Revamp top app bar pill search bar with an empty Compose Spacer
        //    so the Row's weight(1f) layout keeps the drawer icon on the left and avatar on the right.
        val homeTopAppBarMatch = HomeRevampTopAppBarFingerprint.matchOrNull()
        if (homeTopAppBarMatch == null) {
            logger.warning("Could not find Home Revamp top app bar composable")
        } else {
            val topAppBarMethod = homeTopAppBarMatch.method
            val params = topAppBarMethod.parameterTypes.map { it.toString() }
            val modifierType = params.firstOrNull()
            val composerType = params.getOrNull(params.size - 2)

            if (modifierType == null || composerType == null) {
                logger.warning("Unexpected Home Revamp top app bar parameter types: $params")
            } else {
                // Find the pill search bar composable invoked right after "main_top_app_bar_search".
                val instructions = topAppBarMethod.implementation?.instructions?.toList().orEmpty()
                var searchBarMethodRef: MethodReference? = null
                for (i in instructions.indices) {
                    val ins = instructions[i]
                    if (ins is ReferenceInstruction &&
                        (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) &&
                        (ins.reference as? StringReference)?.string == "main_top_app_bar_search"
                    ) {
                        for (j in (i + 1) until minOf(instructions.size, i + 30)) {
                            val next = instructions[j]
                            if (next is ReferenceInstruction &&
                                (next.opcode == Opcode.INVOKE_STATIC || next.opcode == Opcode.INVOKE_STATIC_RANGE)
                            ) {
                                val ref = next.reference as? MethodReference ?: continue
                                val refParams = ref.parameterTypes.map { it.toString() }
                                if (ref.returnType == "V" &&
                                    composerType in refParams &&
                                    modifierType in refParams &&
                                    "Ljava/lang/String;" in refParams
                                ) {
                                    searchBarMethodRef = ref
                                    break
                                }
                            }
                        }
                        if (searchBarMethodRef != null) break
                    }
                }

                // Find Compose Spacer(Composer, Modifier) or Spacer(Modifier, Composer).
                val spacerMethod = Fingerprint(
                    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
                    returnType = "V",
                    parameters = listOf(composerType, modifierType)
                ).matchOrNull()?.originalMethod ?: Fingerprint(
                    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
                    returnType = "V",
                    parameters = listOf(modifierType, composerType)
                ).matchOrNull()?.originalMethod

                if (searchBarMethodRef == null || spacerMethod == null) {
                    logger.warning(
                        "Could not resolve Home Revamp search bar ($searchBarMethodRef) or Spacer ($spacerMethod)"
                    )
                } else {
                    val searchBarMethod = searchBarMethodRef.getMutableMethod()
                    val sbParams = searchBarMethod.parameterTypes.map { it.toString() }
                    var regOffset = 0
                    var composerParamReg = -1
                    var modifierParamReg = -1
                    for (paramType in sbParams) {
                        if (paramType == composerType && composerParamReg == -1) {
                            composerParamReg = regOffset
                        } else if (paramType == modifierType && modifierParamReg == -1) {
                            modifierParamReg = regOffset
                        }
                        regOffset += if (paramType == "J" || paramType == "D") 2 else 1
                    }

                    if (composerParamReg < 0 || modifierParamReg < 0) {
                        logger.warning("Could not locate Composer/Modifier params in $searchBarMethodRef")
                    } else {
                        val spacerFirstIsComposer = spacerMethod.parameterTypes[0].toString() == composerType
                        val firstReg = if (spacerFirstIsComposer) composerParamReg else modifierParamReg
                        val secondReg = if (spacerFirstIsComposer) modifierParamReg else composerParamReg

                        searchBarMethod.addInstructions(
                            0,
                            """
                                invoke-static { }, $EXTENSION_CLASS->shouldHideSearchBar()Z
                                move-result v0
                                if-eqz v0, :show_search_bar
                                move-object/from16 v0, p$firstReg
                                move-object/from16 v1, p$secondReg
                                invoke-static { v0, v1 }, $spacerMethod
                                return-void
                                :show_search_bar
                                nop
                            """
                        )
                    }
                }
            }
        }

        // 2. Remove the classic Main Top App Bar search icon button(s) tagged with "main_top_app_bar_search"
        //    (e.g., Communities / Games / other main feed top app bars).
        var classicRemovedCount = 0
        MainTopAppBarSearchButtonFingerprint.matchAllOrNull().orEmpty().forEach { match ->
            val method = match.method
            val insns = method.implementation?.instructions?.toList().orEmpty()
            val indicesToNop = mutableListOf<Int>()

            for (i in insns.indices) {
                val ins = insns[i]
                if (ins is ReferenceInstruction &&
                    (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) &&
                    (ins.reference as? StringReference)?.string == "main_top_app_bar_search"
                ) {
                    for (j in (i + 1) until minOf(insns.size, i + 25)) {
                        val next = insns[j]
                        if (next is ReferenceInstruction &&
                            (next.opcode == Opcode.INVOKE_STATIC || next.opcode == Opcode.INVOKE_STATIC_RANGE)
                        ) {
                            val ref = next.reference as? MethodReference ?: continue
                            if (ref.returnType == "V" &&
                                ref.definingClass.startsWith("Lcom/reddit/ui/compose/ds/")
                            ) {
                                indicesToNop.add(j)
                                break
                            }
                        }
                    }
                }
            }

            indicesToNop.forEach { idx ->
                method.replaceInstruction(idx, "nop")
            }
            classicRemovedCount += indicesToNop.size
        }

        if (classicRemovedCount == 0) {
            logger.warning("Could not find classic Main Top App Bar search icon button")
        }
    }
}
