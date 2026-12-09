// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/widget/CleanMinimalWidgetPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Minimalist Home-Screen Widget customizer & Privacy Blur + Quick Settings Tile patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (AppWidgetManager.updateAppWidget RemoteViews cleaner & Quick Settings Widget Blur tile concept)

package io.github.ryuuseiakira.locket.patches.locket.widget

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_WIDGETS_SYSTEM
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_CLEAN_WIDGET_CLASS
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_WIDGET_BLUR_TILE_SERVICE_NAME
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.containsCallToMethod
import io.github.ryuuseiakira.locket.patches.shared.ensureQuickSettingsTileService
import io.github.ryuuseiakira.locket.patches.shared.findDeadLocalRegister
import io.github.ryuuseiakira.locket.patches.shared.hookBeforeInstructionPreservingLabels
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.smaliRegisterName

private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val REMOTE_VIEWS_TYPE = "Landroid/widget/RemoteViews;"
private const val APP_WIDGET_MANAGER_TYPE = "Landroid/appwidget/AppWidgetManager;"
private const val BITMAP_TYPE = "Landroid/graphics/Bitmap;"
private const val SET_IMAGE_VIEW_BITMAP_BRIDGE_NAME = "lp\$setImageViewBitmap"

private val widgetUpdateApplyFingerprint = Fingerprint(
    returnType = BITMAP_TYPE,
    filters = listOf(
        methodCall(
            definingClass = REMOTE_VIEWS_TYPE,
            name = "setOnClickPendingIntent",
        ),
        methodCall(
            definingClass = APP_WIDGET_MANAGER_TYPE,
            name = "updateAppWidget",
        ),
    ),
)

/**
 * Attachment:
 * - Locket's widget update method (`widgetUpdateApplyFingerprint`) and its renderer class
 *   (`RemoteViews.setImageViewBitmap` + `AppWidgetManager.updateAppWidget`).
 * - `AndroidManifest.xml` (`LocketWidgetBlurTileService` Quick Settings tile).
 * Mechanism:
 * 1. Calls `LocketCleanWidget.apply(Context, RemoteViews)` right before `updateAppWidget` to
 *    selectively hide captions, sender avatar, unread/streak badges, or decorative frames.
 * 2. Hooks `RemoteViews.setImageViewBitmap(int, Bitmap)` inside the widget renderer pipeline via
 *    `LocketCleanWidget.maybeBlurBitmap(int, Bitmap)` so Privacy Blur frosts Locket's live widget
 *    photo bitmap (`locket_image_view`) on demand from Settings or the "Locket Blur" Quick Settings tile.
 * Constraint: Zero hardcoded R8 names or resource IDs; live toggleable with instant widget refresh.
 */
@Suppress("unused")
val cleanMinimalWidgetPatch = patch(
    name = "Minimalist home-screen widget",
    description = "Turns Locket's home-screen widget into a clean minimalist photo frame (hide captions, avatar, badges, or frame) and adds 1-tap Widget Privacy Blur + a Quick Settings 'Locket Blur' tile. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGETS_SYSTEM)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val hideCaptions by booleanOption(
        key = "hideCaptions",
        default = true,
        title = "Hide widget captions & overlays",
        description = "Hides text, music, weather, location, and review overlays on the home-screen widget.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val hideSenderAvatar by booleanOption(
        key = "hideSenderAvatar",
        default = false,
        title = "Hide sender avatar badge",
        description = "Hides the sender's circular profile photo in the bottom-left corner of the widget.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val hideBadges by booleanOption(
        key = "hideBadges",
        default = true,
        title = "Hide unread & streak badges",
        description = "Hides the top-right unread count pill and top-left streak flame badge on the widget.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val hideFrame by booleanOption(
        key = "hideFrame",
        default = false,
        title = "Hide decorative widget frame",
        description = "Strips decorative seasonal/Gold borders around the home-screen widget photo.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val privacyBlur by booleanOption(
        key = "privacyBlur",
        default = false,
        title = "Enable Widget Privacy Blur",
        description = "Blurs the live home-screen widget photo and hides captions/avatar (also toggleable via Quick Settings 'Locket Blur' tile).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val privacyBlurStrength by intOption(
        key = "privacyBlurStrength",
        default = 75,
        values = mapOf(
            "Soft (40%)" to 40,
            "Strong (75% - Default)" to 75,
            "Maximum Frost (100%)" to 100,
        ),
        title = "Widget Privacy Blur strength (%)",
        description = "Frost intensity applied to the home-screen widget photo when Privacy Blur is active (20-100%).",
        required = false,
    ) { value -> value == null || value in 20..100 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CLEAN_MINIMAL_WIDGET)

        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_HIDE_CAPTIONS,
            (hideCaptions ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_HIDE_SENDER_AVATAR,
            (hideSenderAvatar ?: false).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_HIDE_BADGES,
            (hideBadges ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_HIDE_FRAME,
            (hideFrame ?: false).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_PRIVACY_BLUR,
            (privacyBlur ?: false).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_BLUR_STRENGTH,
            (privacyBlurStrength ?: 75).coerceIn(20, 100).toString(),
        )

        // Register non-root Quick Settings "Locket Blur" tile in AndroidManifest.xml.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureQuickSettingsTileService(
                serviceName = LOCKET_WIDGET_BLUR_TILE_SERVICE_NAME,
                label = "Locket Blur",
                iconRes = "@drawable/media3_icon_heart_filled",
            )
        }

        // Dynamically locate the Locket widget update helper calling renderer->render(..., RemoteViews, I, I)V
        // immediately before AppWidgetManager.updateAppWidget(I, RemoteViews)V.
        val mutableMethod = widgetUpdateApplyFingerprint.method
        val insns = mutableMethod.instructions
        val updateIdx = insns.indexOfFirst { isUpdateAppWidget(it) }
        if (updateIdx <= 0) {
            throw PatchException(
                "Could not locate AppWidgetManager.updateAppWidget call in ${mutableMethod.definingClass}->${mutableMethod.name}.",
            )
        }
        val prevInsn = insns[updateIdx - 1]
        val prevRef = (prevInsn as? ReferenceInstruction)?.reference as? MethodReference
            ?: throw PatchException("Missing renderer call before AppWidgetManager.updateAppWidget.")
        if (prevInsn.opcode != Opcode.INVOKE_VIRTUAL || prevInsn !is FiveRegisterInstruction) {
            throw PatchException("Unexpected widget renderer instruction opcode: ${prevInsn.opcode}.")
        }
        if (prevRef.parameterTypes.size != 4 || prevRef.parameterTypes[1].toString() != REMOTE_VIEWS_TYPE) {
            throw PatchException("Unexpected widget renderer signature: $prevRef.")
        }

        val updateInsn = insns[updateIdx] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected AppWidgetManager.updateAppWidget instruction format.")
        val rvReg = updateInsn.registerE
        val rendererReg = prevInsn.registerC
        val rendererClass = mutableClassDefBy(prevRef.definingClass)
        val ctxField = rendererClass.fields.firstOrNull { it.type == CONTEXT_TYPE }
            ?: throw PatchException("Could not locate Context field on widget renderer ${prevRef.definingClass}.")

        if (rvReg > 15 || rendererReg > 15) {
            throw PatchException("Widget registers exceed 4-bit invoke limit (rv=$rvReg, renderer=$rendererReg).")
        }

        // 1. Hook RemoteViews.setImageViewBitmap(I, Bitmap)V across the widget update method and
        //    its renderer class so Privacy Blur frosts the live widget photo bitmap dynamically
        //    without mutating caller Bitmap registers or consuming any caller scratch registers.
        var blurredSites = 0
        val updateOwnerClass = mutableClassDefBy(mutableMethod.definingClass)
        blurredSites += hookSetImageViewBitmapInMethod(updateOwnerClass, mutableMethod)
        for (rendererMethod in rendererClass.methods.toList()) {
            val hits = hookSetImageViewBitmapInMethod(rendererClass, rendererMethod)
            if (hits > 0) {
                blurredSites += hits
                if (!AccessFlags.STATIC.isSet(rendererMethod.accessFlags) &&
                    rendererMethod.name != "<init>" &&
                    rendererMethod.localRegisterCount() >= 1 &&
                    !rendererMethod.containsCallToMethod(LOCKET_CLEAN_WIDGET_CLASS, "primeContext")
                ) {
                    val p0Raw = rendererMethod.localRegisterCount()
                    if (p0Raw <= 15) {
                        rendererMethod.addInstructions(
                            0,
                            """
                                iget-object v0, p0, ${prevRef.definingClass}->${ctxField.name}:$CONTEXT_TYPE
                                invoke-static {v0}, $LOCKET_CLEAN_WIDGET_CLASS->primeContext($CONTEXT_TYPE)V
                            """.trimIndent(),
                        )
                    } else {
                        rendererMethod.addInstructions(
                            0,
                            """
                                move-object/from16 v0, p0
                                iget-object v0, v0, ${prevRef.definingClass}->${ctxField.name}:$CONTEXT_TYPE
                                invoke-static {v0}, $LOCKET_CLEAN_WIDGET_CLASS->primeContext($CONTEXT_TYPE)V
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
        if (blurredSites == 0) {
            throw PatchException(
                "Could not locate any RemoteViews.setImageViewBitmap(int, Bitmap) hook sites in " +
                    "${mutableMethod.definingClass}->${mutableMethod.name} or ${rendererClass.type}.",
            )
        }

        // Re-locate updateAppWidget and renderer->render after hookSetImageViewBitmapInMethod
        // because any hooked setImageViewBitmap in mutableMethod shifts subsequent indices.
        val updatedUpdateIdx = mutableMethod.instructions.indexOfFirst { isUpdateAppWidget(it) }
        if (updatedUpdateIdx <= 0) {
            throw PatchException("Lost AppWidgetManager.updateAppWidget after bitmap hook.")
        }
        val updatedRenderIdx = updatedUpdateIdx - 1
        val updatedRenderInsn = mutableMethod.instructions[updatedRenderIdx] as? FiveRegisterInstruction
            ?: throw PatchException("Lost widget renderer call before AppWidgetManager.updateAppWidget.")
        val updatedUpdateInsn = mutableMethod.instructions[updatedUpdateIdx] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected AppWidgetManager.updateAppWidget instruction format after bitmap hook.")

        val rvName = mutableMethod.smaliRegisterName(rvReg)
        val rendererName = mutableMethod.smaliRegisterName(rendererReg)

        // 2. Choose verified-dead local registers (< 16) at both post-hook insertion points before
        //    mutating mutableMethod, then insert apply() at updatedUpdateIdx first so primeIdx
        //    (<= updatedRenderIdx < updatedUpdateIdx) stays exact.
        val applyExcludedRegs = fiveRegOperands(updatedUpdateInsn) + rendererReg
        val applyScratchReg = mutableMethod.findDeadLocalRegister(
            startIndex = updatedUpdateIdx,
            excludedRegs = applyExcludedRegs,
            maxRegisterExclusive = 16,
        ) ?: throw PatchException(
            "No verified-dead local register < 16 available before updateAppWidget in ${mutableMethod.definingClass}->${mutableMethod.name}.",
        )
        val applyScratchName = mutableMethod.smaliRegisterName(applyScratchReg)

        val primeInsertions = mutableListOf<Pair<Int, String>>()
        if (!mutableMethod.containsCallToMethod(LOCKET_CLEAN_WIDGET_CLASS, "primeContext")) {
            val firstBlurIdx = mutableMethod.instructions.indexOfFirst { isMaybeBlurBitmapCall(it) }
            val hasEarlierBlur = firstBlurIdx in 0 until updatedRenderIdx
            val baseExcluded = buildSet {
                add(rendererReg)
                addAll(fiveRegOperands(updatedRenderInsn))
                addAll(fiveRegOperands(updatedUpdateInsn))
            }

            val ctxParamRaw = if (hasEarlierBlur) findContextParameterRawRegister(mutableMethod) else null
            if (ctxParamRaw != null) {
                val ctxParamName = mutableMethod.smaliRegisterName(ctxParamRaw)
                primeInsertions.add(
                    0 to "invoke-static {$ctxParamName}, $LOCKET_CLEAN_WIDGET_CLASS->primeContext($CONTEXT_TYPE)V",
                )
            } else {
                var earlyPrimed = false
                if (hasEarlierBlur && isRendererReadyAt(mutableMethod, rendererReg, firstBlurIdx, updatedRenderIdx)) {
                    val earlyExcluded = buildSet {
                        addAll(baseExcluded)
                        (mutableMethod.instructions[firstBlurIdx] as? FiveRegisterInstruction)?.let {
                            addAll(fiveRegOperands(it))
                        }
                    }
                    val earlyScratchReg = mutableMethod.findDeadLocalRegister(
                        startIndex = firstBlurIdx,
                        excludedRegs = earlyExcluded,
                        maxRegisterExclusive = 16,
                    )
                    if (earlyScratchReg != null) {
                        val earlyScratchName = mutableMethod.smaliRegisterName(earlyScratchReg)
                        primeInsertions.add(
                            firstBlurIdx to """
                                iget-object $earlyScratchName, $rendererName, ${prevRef.definingClass}->${ctxField.name}:$CONTEXT_TYPE
                                invoke-static {$earlyScratchName}, $LOCKET_CLEAN_WIDGET_CLASS->primeContext($CONTEXT_TYPE)V
                            """.trimIndent(),
                        )
                        earlyPrimed = true
                    }
                }

                // Always prime right before renderer->render(...) unless an unconditional entry-level
                // prime already covers every path reaching updatedRenderIdx.
                val renderScratchReg = mutableMethod.findDeadLocalRegister(
                    startIndex = updatedRenderIdx,
                    excludedRegs = baseExcluded,
                    maxRegisterExclusive = 16,
                )
                if (renderScratchReg != null) {
                    val renderScratchName = mutableMethod.smaliRegisterName(renderScratchReg)
                    primeInsertions.add(
                        updatedRenderIdx to """
                            iget-object $renderScratchName, $rendererName, ${prevRef.definingClass}->${ctxField.name}:$CONTEXT_TYPE
                            invoke-static {$renderScratchName}, $LOCKET_CLEAN_WIDGET_CLASS->primeContext($CONTEXT_TYPE)V
                        """.trimIndent(),
                    )
                } else if (!earlyPrimed) {
                    throw PatchException(
                        "No verified-dead local register < 16 available before widget renderer call in ${mutableMethod.definingClass}->${mutableMethod.name}.",
                    )
                }
            }
        }

        // 3. Apply minimalist widget visibility mask right before AppWidgetManager.updateAppWidget (label-safe).
        mutableMethod.hookBeforeInstructionPreservingLabels(
            updatedUpdateIdx,
            """
                iget-object $applyScratchName, $rendererName, ${prevRef.definingClass}->${ctxField.name}:$CONTEXT_TYPE
                invoke-static {$applyScratchName, $rvName}, $LOCKET_CLEAN_WIDGET_CLASS->apply($CONTEXT_TYPE$REMOTE_VIEWS_TYPE)V
            """.trimIndent(),
        )

        // 4. Prime Context in descending index order so earlier insertion indices stay exact.
        for ((insertIdx, smali) in primeInsertions.sortedByDescending { it.first }) {
            if (insertIdx == 0) {
                mutableMethod.addInstructions(0, smali)
            } else {
                mutableMethod.hookBeforeInstructionPreservingLabels(insertIdx, smali)
            }
        }
    }
}

private fun ensureSetImageViewBitmapBridge(ownerClass: MutableClass) {
    if (ownerClass.methods.any { it.name == SET_IMAGE_VIEW_BITMAP_BRIDGE_NAME }) {
        return
    }
    val bridge = ImmutableMethod(
        ownerClass.type,
        SET_IMAGE_VIEW_BITMAP_BRIDGE_NAME,
        listOf(
            ImmutableMethodParameter(REMOTE_VIEWS_TYPE, null, null),
            ImmutableMethodParameter("I", null, null),
            ImmutableMethodParameter(BITMAP_TYPE, null, null),
        ),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null,
        null,
        MutableMethodImplementation(4), // v0 (blurred Bitmap), p0 (RemoteViews), p1 (int viewId), p2 (Bitmap)
    ).toMutable()
    bridge.addInstructions(
        0,
        """
            invoke-static {p1, p2}, $LOCKET_CLEAN_WIDGET_CLASS->maybeBlurBitmap(I$BITMAP_TYPE)$BITMAP_TYPE
            move-result-object v0
            invoke-virtual {p0, p1, v0}, $REMOTE_VIEWS_TYPE->setImageViewBitmap(I$BITMAP_TYPE)V
            return-void
        """.trimIndent(),
    )
    ownerClass.methods.add(bridge)
}

private fun hookSetImageViewBitmapInMethod(ownerClass: MutableClass, method: MutableMethod): Int {
    if (method.implementation == null ||
        method.name == SET_IMAGE_VIEW_BITMAP_BRIDGE_NAME ||
        method.containsCallToMethod(LOCKET_CLEAN_WIDGET_CLASS, "maybeBlurBitmap") ||
        method.containsCallToMethod(ownerClass.type, SET_IMAGE_VIEW_BITMAP_BRIDGE_NAME)
    ) {
        return 0
    }
    val insns = method.instructions
    val replacements = ArrayList<Pair<Int, String>>()
    for (i in insns.indices) {
        val insn = insns[i]
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.definingClass != REMOTE_VIEWS_TYPE ||
            ref.name != "setImageViewBitmap" ||
            ref.parameterTypes.size != 2 ||
            ref.parameterTypes[0].toString() != "I" ||
            ref.parameterTypes[1].toString() != BITMAP_TYPE
        ) {
            continue
        }
        val bridgeSig = "${ownerClass.type}->$SET_IMAGE_VIEW_BITMAP_BRIDGE_NAME($REMOTE_VIEWS_TYPE${"I"}$BITMAP_TYPE)V"
        when {
            insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction -> {
                val rvName = method.smaliRegisterName(insn.registerC)
                val idName = method.smaliRegisterName(insn.registerD)
                val bmpName = method.smaliRegisterName(insn.registerE)
                replacements.add(i to "invoke-static {$rvName, $idName, $bmpName}, $bridgeSig")
            }
            insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 3 -> {
                val startName = method.smaliRegisterName(insn.startRegister)
                val endName = method.smaliRegisterName(insn.startRegister + 2)
                replacements.add(i to "invoke-static/range {$startName .. $endName}, $bridgeSig")
            }
        }
    }
    if (replacements.isEmpty()) {
        return 0
    }
    ensureSetImageViewBitmapBridge(ownerClass)
    // 1-for-1 in-place replacement preserves all incoming branch labels, try-block boundaries,
    // instruction indices, and caller Bitmap registers without requiring any scratch register.
    for ((idx, smali) in replacements.asReversed()) {
        method.replaceInstruction(idx, smali)
    }
    return replacements.size
}

private fun isUpdateAppWidget(insn: Instruction): Boolean {
    if (insn.opcode != Opcode.INVOKE_VIRTUAL) return false
    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == APP_WIDGET_MANAGER_TYPE &&
        ref.name == "updateAppWidget" &&
        ref.parameterTypes.size == 2 &&
        ref.parameterTypes[0].toString() == "I" &&
        ref.parameterTypes[1].toString() == REMOTE_VIEWS_TYPE
}

private fun isMaybeBlurBitmapCall(insn: Instruction): Boolean {
    if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    if (ref.name == SET_IMAGE_VIEW_BITMAP_BRIDGE_NAME &&
        ref.parameterTypes.size == 3 &&
        ref.parameterTypes[0].toString() == REMOTE_VIEWS_TYPE &&
        ref.parameterTypes[1].toString() == "I" &&
        ref.parameterTypes[2].toString() == BITMAP_TYPE &&
        ref.returnType == "V"
    ) {
        return true
    }
    return ref.definingClass == LOCKET_CLEAN_WIDGET_CLASS &&
        ref.name == "maybeBlurBitmap" &&
        ref.parameterTypes.size == 2 &&
        ref.parameterTypes[0].toString() == "I" &&
        ref.parameterTypes[1].toString() == BITMAP_TYPE &&
        ref.returnType == BITMAP_TYPE
}

private fun fiveRegOperands(insn: FiveRegisterInstruction): Set<Int> = buildSet {
    val count = insn.registerCount
    if (count >= 1) add(insn.registerC)
    if (count >= 2) add(insn.registerD)
    if (count >= 3) add(insn.registerE)
    if (count >= 4) add(insn.registerF)
    if (count >= 5) add(insn.registerG)
}

private fun writesOrNarrowsRegister(insn: Instruction, reg: Int): Boolean {
    if (insn !is OneRegisterInstruction) return false
    val op = insn.opcode
    if (op == Opcode.CHECK_CAST) return insn.registerA == reg
    if (op.setsWideRegister()) return insn.registerA == reg || insn.registerA + 1 == reg
    if (op.setsRegister()) return insn.registerA == reg
    return false
}

private fun isControlFlowTransfer(op: Opcode): Boolean = when (op) {
    Opcode.RETURN_VOID,
    Opcode.RETURN,
    Opcode.RETURN_WIDE,
    Opcode.RETURN_OBJECT,
    Opcode.THROW,
    Opcode.GOTO,
    Opcode.GOTO_16,
    Opcode.GOTO_32,
    Opcode.PACKED_SWITCH,
    Opcode.SPARSE_SWITCH,
    Opcode.IF_EQ,
    Opcode.IF_NE,
    Opcode.IF_LT,
    Opcode.IF_GE,
    Opcode.IF_GT,
    Opcode.IF_LE,
    Opcode.IF_EQZ,
    Opcode.IF_NEZ,
    Opcode.IF_LTZ,
    Opcode.IF_GEZ,
    Opcode.IF_GTZ,
    Opcode.IF_LEZ,
    -> true
    else -> false
}

private fun isRendererReadyAt(
    method: MutableMethod,
    rendererReg: Int,
    targetIdx: Int,
    renderIdx: Int,
): Boolean {
    val insns = method.instructions
    if (targetIdx !in 0 until renderIdx) return false
    for (i in targetIdx until renderIdx) {
        if (writesOrNarrowsRegister(insns[i], rendererReg) || isControlFlowTransfer(insns[i].opcode)) {
            return false
        }
    }
    if (rendererReg >= method.localRegisterCount()) {
        return true
    }
    for (i in 0 until targetIdx) {
        if (writesOrNarrowsRegister(insns[i], rendererReg)) {
            return true
        }
    }
    return false
}

private fun findContextParameterRawRegister(method: MutableMethod): Int? {
    var slot = method.localRegisterCount() + if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    for (paramType in method.parameterTypes) {
        val typeStr = paramType.toString()
        if (typeStr == CONTEXT_TYPE) {
            return if (slot <= 15) slot else null
        }
        slot += if (typeStr == "J" || typeStr == "D") 2 else 1
    }
    return null
}
