/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package me.toidicakhia.patches.locket.reply

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import me.toidicakhia.patches.locket.LocketActivityResultFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.findDeadLowLocalRegister
import me.toidicakhia.patches.locket.extractArgRegister
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val RUNTIME = "Lme/toidicakhia/extension/locket/reply/LocketReplyToLocketBridge;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/reply/LocketReplySettings;"

/** The parent adds these three independently selectable entries to the existing Locket bundle. */
object LocketReplyToLocketPatch {
    const val RUNTIME_CLASS = RUNTIME
    const val CONSTRAINTS = "Requires selected-original history layout integration. No linked upload."
    const val SWITCH_PARENT = "LocketReplyToLocketBridge.buildSettingsView(Context)"

    @JvmStatic
    fun catalogPatches() = listOf(
        locketReplyToLocketPatch,
        locketReplyCaptureRoutesPatch,
        locketReplyPhotoHandoffPatch,
    )
}

private fun markCatalogApplied(key: String) {
    LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstructions(
        1,
        """
            const-string v0, "$key"
            const/4 v1, 0x1
            invoke-static {v0, v1}, $SETTINGS->applied(Ljava/lang/String;Z)V
        """.trimIndent(),
    )
}

private val locketReplyRuntimePatch = patch(
    description = "Initializes local reference editing and ordinary image handoff support.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static/range {p0 .. p0}, $RUNTIME->initialize(Landroid/content/Context;)V",
        )
        LocketMainActivityOnCreateFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static/range {p0 .. p0}, $RUNTIME->install(Landroid/app/Activity;)V",
        )
        installReplyActivityResultGuard(LocketActivityResultFingerprint.matchSingle().method)
    }
}


internal fun installReplyActivityResultGuard(resultMethod: MutableMethod) {
    requireLocalRegisters(resultMethod, 1, "Reply activity result")
    val superCall = resultMethod.instructions.single {
        (it as? ReferenceInstruction)?.reference?.toString() ==
            "Landroid/app/Activity;->onActivityResult(IILandroid/content/Intent;)V"
    }
    val request = extractArgRegister(superCall, 1, "Reply request")
    val result = extractArgRegister(superCall, 2, "Reply result")
    val data = extractArgRegister(superCall, 3, "Reply data")
    if (request > 15 || result > 15 || data > 15) {
        throw PatchException("Reply result arguments must use proven low native registers")
    }
    resultMethod.addInstructions(0, """
        invoke-static/range {v$request .. v$request}, $RUNTIME->isOwnedRequest(I)Z
        move-result v0
        if-eqz v0, :LocketReply_stock_result
        invoke-static {v$request, v$result, v$data}, $RUNTIME->handleActivityResult(IILandroid/content/Intent;)Z
        move-result v0
        if-eqz v0, :LocketReply_stock_result
        return-void
        :LocketReply_stock_result
    """.trimIndent())
}

@Suppress("unused")
val locketReplyToLocketPatch = patch(
    name = "Reply to Locket reference editor",
    description = "Provides an adjustable local original reference in a native editor, selected through " +
        "Reply by Locket. It is not injection into Locket's proprietary camera and not linked upload. " +
        "The separate in-app switch is off by default.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    extendWith("extensions/extension.mpe")
    dependsOn(locketReplyRuntimePatch, me.toidicakhia.patches.locket.extra.locketExtraMenuPatch)
    execute { markCatalogApplied("locket_reply_reference_editor") }
}

@Suppress("unused")
val locketReplyCaptureRoutesPatch = patch(
    name = "Reply to Locket capture routes",
    description = "Adds standard Android still-camera and gallery routes to the local reference editor. " +
        "Cancellation retains the reference. No proprietary Locket camera methods are assumed. " +
        "The separate in-app switch is off by default; the reference-editor catalog entry is required.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    extendWith("extensions/extension.mpe")
    dependsOn(locketReplyRuntimePatch, me.toidicakhia.patches.locket.extra.locketExtraMenuPatch)
    execute { markCatalogApplied("locket_reply_capture_routes") }
}

@Suppress("unused")
val locketReplyPhotoHandoffPatch = patch(
    name = "Reply to Locket ordinary photo handoff",
    description = "Shares, edits or saves a new photo with standard Android routes. A replyMomentId is " +
        "not required or inferred, and no linked uploader is called. The separate in-app switch is off " +
        "by default; the reference-editor catalog entry is required.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    extendWith("extensions/extension.mpe")
    dependsOn(locketReplyRuntimePatch, me.toidicakhia.patches.locket.extra.locketExtraMenuPatch)
    execute { markCatalogApplied("locket_reply_photo_handoff") }
}
