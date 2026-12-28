/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Modified by lavinhoque33, 2026-11-25.
 * Modified by lavin33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.patches.shared.misc.request

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import java.lang.ref.WeakReference

private lateinit var buildRequestMethod: WeakReference<MutableMethod>
private var builderIndex = -1
private var firstHookIndex = -1
private var urlRegister = -1
private var mapRegister = -1
private var bodyRegister = -1
private var freeRegister = -1

internal val buildRequestPatch = bytecodePatch(
    description = "buildRequestPatch",
) {
    execute {
        getBuildRequestFingerprint().let {
            it.method.apply {
                val builderMatch = it.instructionMatches.first()
                builderIndex = builderMatch.index
                firstHookIndex = builderIndex
                urlRegister = builderMatch.instruction.registersUsed[1]
                bodyRegister = it.instructionMatches[1].instruction.registersUsed[0]
                mapRegister = it.instructionMatches[2].instruction.registersUsed[0]
                freeRegister = findFreeRegister(builderIndex, urlRegister, mapRegister, bodyRegister)
                buildRequestMethod = WeakReference(this)
            }
        }
    }
}

/**
 * Hooks an InnerTube request after its URL and headers have been assembled.
 *
 * Header hooks replace the map so callers can atomically update related values such as
 * cold-config data and its matching hash.
 */
internal fun hookBuildRequest(
    descriptor: String,
    hookHeader: Boolean = false,
    includeBody: Boolean = false,
    first: Boolean = false,
    bodyFromHeaders: String? = null,
) {
    val index = if (first) firstHookIndex else builderIndex
    val registers = if (includeBody) "v$urlRegister, v$mapRegister, v$bodyRegister" else "v$urlRegister, v$mapRegister"
    val call = "invoke-static { $registers }, $descriptor"
    buildRequestMethod.get()!!.addInstructions(
        index,
        if (hookHeader) "$call\nmove-result-object v$mapRegister" else call
    )
    val count = if (hookHeader) 2 else 1
    builderIndex += count
    if (bodyFromHeaders != null) {
        require(hookHeader && includeBody)
        buildRequestMethod.get()!!.addInstructions(
            index + count,
            """
                invoke-static { v$mapRegister, v$bodyRegister }, $bodyFromHeaders
                move-result-object v$bodyRegister
            """
        )
        builderIndex += 2
    }
}

internal fun hookBuildRequestUrl(descriptor: String) {
    buildRequestMethod.get()!!.addInstructions(
        builderIndex,
        """
            invoke-static { v$urlRegister }, $descriptor
            move-result-object v$urlRegister
        """
    )
    builderIndex += 2
}

internal fun hookBuildRequestBody(descriptor: String) {
    buildRequestMethod.get()!!.addInstructions(
        builderIndex,
        """
            move-object/from16 v$freeRegister, p2
            invoke-static { v$urlRegister, v$freeRegister }, $descriptor
            move-result-object v$freeRegister
            move-object/from16 p2, v$freeRegister
        """
    )
    builderIndex += 4
}
