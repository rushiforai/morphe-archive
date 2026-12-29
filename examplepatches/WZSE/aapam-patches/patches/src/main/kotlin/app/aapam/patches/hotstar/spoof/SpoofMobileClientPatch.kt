package app.aapam.patches.hotstar.spoof

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

private const val HEADER_SPOOF_HELPER =
    "Lapp/aapam/extension/hotstar/HeaderSpoofHelper;"
private const val REQUEST_BUILDER_TYPE = "Lokhttp3/Request\$Builder;"
private const val PLAYER_SETTINGS_ADAPTER_TYPE = "Lcom/hotstar/widget/player/g;"
private const val NOT_IMPLEMENTED_ERROR_TYPE = "Lkotlin/NotImplementedError;"
private const val BFF_ACTIONS_TYPE = "Lcom/hotstar/bff/models/common/BffActions;"
private const val BASE_HS_BUTTON_TYPE = "Lcom/hotstar/core/commonui/molecules/BaseHSButton;"
private val HEADER_METHOD_NAMES = setOf("addHeader", "header")

/**
 * Intercepts `OkHttp Request.Builder.addHeader(String, String)` and `header(String, String)` calls
 * in [method] and rewrites TV platform/client headers to mobile client values before they are added.
 */
private fun hookRequestBuilderHeaders(method: MutableMethod) {
    val hookIndices = method.instructions.mapIndexedNotNull { index, instruction ->
        if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@mapIndexedNotNull null
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@mapIndexedNotNull null
        if (ref.definingClass != REQUEST_BUILDER_TYPE ||
            ref.name !in HEADER_METHOD_NAMES ||
            ref.parameterTypes.size != 2
        ) {
            return@mapIndexedNotNull null
        }
        val regs = instruction as? FiveRegisterInstruction ?: return@mapIndexedNotNull null
        index to (regs.registerD to regs.registerE)
    }

    check(hookIndices.isNotEmpty()) {
        "No Request.Builder header calls found in ${method.definingClass}->${method.name}"
    }

    val spoofRef = ImmutableMethodReference(
        HEADER_SPOOF_HELPER,
        "spoofHeaderValue",
        listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        "Ljava/lang/String;",
    )
    for ((index, regs) in hookIndices.asReversed()) {
        val (nameReg, valueReg) = regs
        method.addInstructions(
            index,
            listOf(
                BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, nameReg, valueReg, 0, 0, 0, spoofRef),
                BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, valueReg),
            ),
        )
    }
}

@Suppress("unused")
val spoofMobileClientPatch = patch(
    name = "Pretend as Mobile App",
    description = "Makes the Android TV app appear as the mobile app during playback so mobile-only plans work on TV.",
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    category("Android TV")
    extendWith("extensions/extension.mpe")

    execute {
        val commonIntercept = CommonHeaderInterceptorFingerprint.method
        // Capture current request URL from Chain (p1) before any headers are added.
        commonIntercept.addInstruction(
            0,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                1,
                commonIntercept.p0Register + 1,
                0,
                0,
                0,
                0,
                ImmutableMethodReference(
                    HEADER_SPOOF_HELPER,
                    "setCurrentChain",
                    listOf("Ljava/lang/Object;"),
                    "V",
                ),
            ),
        )
        hookRequestBuilderHeaders(commonIntercept)
        val returnIndices = commonIntercept.instructions.mapIndexedNotNull { index, instruction ->
            if (instruction.opcode == Opcode.RETURN_OBJECT) index else null
        }
        val clearRef = ImmutableMethodReference(
            HEADER_SPOOF_HELPER,
            "clearCurrentUrl",
            listOf("Ljava/lang/Object;"),
            "V",
        )
        for (index in returnIndices.asReversed()) {
            val reg = (commonIntercept.instructions[index] as OneRegisterInstruction).registerA
            val invokeInsn = if (reg < 16) {
                BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, reg, 0, 0, 0, 0, clearRef)
            } else {
                BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, reg, 1, clearRef)
            }
            commonIntercept.addInstruction(index, invokeInsn)
        }
        hookRequestBuilderHeaders(UserAgentInterceptorFingerprint.method)

        // Hide unimplemented mobile-only player setting items (e.g. Speed) that throw NotImplementedError on TV.
        PlayerSettingsKeyListenerFingerprint.matchOrNull()?.method?.let { onKeyMethod ->
            val onKeyInsns = onKeyMethod.instructions
            val notImplIndex = onKeyInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.NEW_INSTANCE &&
                    ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == NOT_IMPLEMENTED_ERROR_TYPE
            }
            val unsupportedItemType = if (notImplIndex > 0) {
                onKeyInsns.subList(0, notImplIndex)
                    .asReversed()
                    .firstNotNullOfOrNull { insn ->
                        if (insn.opcode != Opcode.INSTANCE_OF) return@firstNotNullOfOrNull null
                        ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type
                    }
            } else {
                null
            }

            // Guard unimplemented player bar items (e.g. Episodes) from crashing with NotImplementedError.
            if (notImplIndex >= 0) {
                onKeyMethod.addInstructions(
                    notImplIndex,
                    listOf(
                        BuilderInstruction11n(Opcode.CONST_4, 0, 0),
                        BuilderInstruction11x(Opcode.RETURN, 0),
                    ),
                )
            }

            if (unsupportedItemType != null) {
                mutableClassDefByOrNull(PLAYER_SETTINGS_ADAPTER_TYPE)?.let { adapterClass ->
                    adapterClass.methods.firstOrNull { it.name == "<init>" }?.let { initMethod ->
                        val retIdx = initMethod.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                        if (retIdx >= 0) {
                            initMethod.addInstructions(
                                retIdx,
                                listOf(
                                    BuilderInstruction21c(
                                        Opcode.CONST_CLASS,
                                        0,
                                        ImmutableTypeReference(unsupportedItemType),
                                    ),
                                    BuilderInstruction35c(
                                        Opcode.INVOKE_STATIC,
                                        1,
                                        0,
                                        0,
                                        0,
                                        0,
                                        0,
                                        ImmutableMethodReference(
                                            HEADER_SPOOF_HELPER,
                                            "setUnsupportedPlayerItemClass",
                                            listOf("Ljava/lang/Class;"),
                                            "V",
                                        ),
                                    ),
                                ),
                            )
                        }
                    }

                    val filterRef = ImmutableMethodReference(
                        HEADER_SPOOF_HELPER,
                        "filterUnsupportedPlayerItems",
                        listOf("Ljava/lang/Object;", "Ljava/util/List;"),
                        "Ljava/util/List;",
                    )
                    adapterClass.methods.forEach { method ->
                        val listSubmitIndices = method.instructions.mapIndexedNotNull { index, insn ->
                            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@mapIndexedNotNull null
                            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                                ?: return@mapIndexedNotNull null
                            if (ref.parameterTypes != listOf("Ljava/util/List;", "Ljava/lang/Runnable;")) {
                                return@mapIndexedNotNull null
                            }
                            val regs = insn as? FiveRegisterInstruction ?: return@mapIndexedNotNull null
                            index to regs.registerD
                        }
                        for ((index, listReg) in listSubmitIndices.asReversed()) {
                            method.addInstructions(
                                index,
                                listOf(
                                    BuilderInstruction35c(
                                        Opcode.INVOKE_STATIC,
                                        2,
                                        method.p0Register,
                                        listReg,
                                        0,
                                        0,
                                        0,
                                        filterRef,
                                    ),
                                    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, listReg),
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Redirect "Upgrade to watch" paywall CTAs on DetailPage directly to /v2/pages/watch.
        DetailCtaClickFingerprint.matchOrNull()?.method?.let { ctaMethod ->
            val initIdx = ctaMethod.instructions.indexOfFirst { insn ->
                if (insn.opcode != Opcode.INVOKE_DIRECT) return@indexOfFirst false
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
                ref.definingClass == BFF_ACTIONS_TYPE &&
                    ref.name == "<init>" &&
                    ref.parameterTypes == listOf("Ljava/util/List;")
            }
            if (initIdx >= 0) {
                val regs = ctaMethod.instructions[initIdx] as? FiveRegisterInstruction
                if (regs != null) {
                    val listReg = regs.registerD
                    val rewriteActionsRef = ImmutableMethodReference(
                        HEADER_SPOOF_HELPER,
                        "rewriteDetailCtaActions",
                        listOf("Ljava/util/List;"),
                        "Ljava/util/List;",
                    )
                    val invokeInsn = if (listReg < 16) {
                        BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, listReg, 0, 0, 0, 0, rewriteActionsRef)
                    } else {
                        BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, listReg, 1, rewriteActionsRef)
                    }
                    ctaMethod.addInstructions(
                        initIdx,
                        listOf(
                            invokeInsn,
                            BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, listReg),
                        ),
                    )
                }
            }
        }
        // Update the Detail CTA button label to match the redirected watch action.
        DetailCtaBindFingerprint.matchOrNull()?.method?.let { bindMethod ->
            val setLabelIdx = bindMethod.instructions.indexOfFirst { insn ->
                if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@indexOfFirst false
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
                ref.definingClass == BASE_HS_BUTTON_TYPE &&
                    ref.name == "setTextLabel" &&
                    ref.parameterTypes == listOf("Ljava/lang/String;")
            }
            if (setLabelIdx >= 0) {
                val regs = bindMethod.instructions[setLabelIdx] as? FiveRegisterInstruction
                if (regs != null) {
                    val labelReg = regs.registerD
                    bindMethod.addInstructions(
                        setLabelIdx,
                        listOf(
                            BuilderInstruction35c(
                                Opcode.INVOKE_STATIC,
                                2,
                                bindMethod.p0Register + 1,
                                labelReg,
                                0,
                                0,
                                0,
                                ImmutableMethodReference(
                                    HEADER_SPOOF_HELPER,
                                    "rewriteDetailCtaLabel",
                                    listOf("Ljava/lang/Object;", "Ljava/lang/String;"),
                                    "Ljava/lang/String;",
                                ),
                            ),
                            BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, labelReg),
                        ),
                    )
                }
            }
        }
    }
}
