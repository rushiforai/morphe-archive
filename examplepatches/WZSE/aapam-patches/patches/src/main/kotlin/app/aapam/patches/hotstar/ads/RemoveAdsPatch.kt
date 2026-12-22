package app.aapam.patches.hotstar.ads

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val HOTSTAR_SETTINGS =
    "Lapp/aapam/extension/hotstar/HotstarSettings;"
private const val AD_BREAK_INTERVENTION_SOURCE =
    "Lcom/hotstar/ui/model/feature/intervention/AdBreakInterventionSource;"
private const val COROUTINE_SINGLETONS =
    "Lkotlin/coroutines/intrinsics/CoroutineSingletons;"
private const val BILLBOARD_FRAGMENT =
    "Lcom/hotstar/page/landing/billboard/BillBoardFragment;"
private const val BILLBOARD_VIEW_MODEL =
    "Lcom/hotstar/page/landing/billboard/BillBoardViewModel;"
private const val BILLBOARD_ACTION_BASE =
    "Lcom/hotstar/page/landing/billboard/a;"
private const val HIDE_BILLBOARD_ACTION =
    "Lcom/hotstar/page/landing/billboard/a\$a;"

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes pre-roll, mid-roll, live-match, and billboard ads.",
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    extendWith("extensions/extension.mpe")

    execute {
        val adMetaCtor = AdMetadataConstructorFingerprint.method
        val adMetaOverrides = buildString {
            appendLine("invoke-static {}, $HOTSTAR_SETTINGS->isRemoveAdsEnabled()Z")
            appendLine("move-result v0")
            appendLine("if-eqz v0, :skip_ad_meta")
            adMetaCtor.parameterTypes.forEachIndexed { idx, type ->
                val p = idx + 1
                when {
                    idx < 2 && type == "Z" -> appendLine("const/4 p$p, 0x1")
                    idx < 5 && type == "Z" -> appendLine("const/4 p$p, 0x0")
                    type == "Ljava/lang/String;" -> appendLine("const-string p$p, \"\"")
                }
            }
            appendLine(":skip_ad_meta")
            append("nop")
        }
        adMetaCtor.addInstructions(0, adMetaOverrides)

        WatchLiveAdsInitDataFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOTSTAR_SETTINGS->isRemoveAdsEnabled()Z
                move-result v0
                if-eqz v0, :skip_live_ads_data
                return-void
                :skip_live_ads_data
                nop
            """,
        )
        WatchLiveAdsInitSgaiFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                invoke-static {}, $HOTSTAR_SETTINGS->isRemoveAdsEnabled()Z
                move-result v0
                if-eqz v0, :skip_live_ads_sgai
                return-void
                :skip_live_ads_sgai
                nop
            """,
        )

        val displayAdMethod = DisplayAdComposableFingerprint.method
        // Locate the boolean billboard-ad gate helper called right before "DisplayAd" without
        // hardcoding its R8-obfuscated class/method name.
        val displayAdInsns = displayAdMethod.instructions
        val displayAdStringIndex = displayAdInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.CONST_STRING &&
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "DisplayAd"
        }
        if (displayAdStringIndex > 0) {
            val gateRef = displayAdInsns.subList(0, displayAdStringIndex)
                .asReversed()
                .firstNotNullOfOrNull { insn ->
                    if (insn.opcode != Opcode.INVOKE_STATIC) return@firstNotNullOfOrNull null
                    val ref = (insn as ReferenceInstruction).reference as? MethodReference
                    if (ref?.returnType == "Z" && ref.parameterTypes.size == 1) ref else null
                }
            if (gateRef != null) {
                mutableClassDefBy(gateRef.definingClass).methods
                    .first { it.name == gateRef.name && it.parameterTypes == gateRef.parameterTypes }
                    .addInstructions(
                        0,
                        """
                            invoke-static {}, $HOTSTAR_SETTINGS->isRemoveAdsEnabled()Z
                            move-result v0
                            if-eqz v0, :skip_billboard_gate
                            const/4 v0, 0x0
                            return v0
                            :skip_billboard_gate
                            nop
                        """,
                    )
            }
        }
        // Collapse the billboard container (HideBillBoard(focusDown = true)) instead of leaving a
        // blank/black space when ads are blocked.
        val billboardFrag = mutableClassDefBy(BILLBOARD_FRAGMENT)
        val billboardVm = mutableClassDefBy(BILLBOARD_VIEW_MODEL)
        val getVmMethod = billboardFrag.methods.firstOrNull {
            it.returnType == BILLBOARD_VIEW_MODEL && it.parameterTypes.isEmpty()
        }
        val dispatchMethod = billboardVm.methods.firstOrNull {
            it.returnType == "V" && it.parameterTypes == listOf(BILLBOARD_ACTION_BASE)
        }
        if (getVmMethod != null && dispatchMethod != null) {
            displayAdMethod.addInstructions(
                0,
                """
                    invoke-static {}, $HOTSTAR_SETTINGS->isRemoveAdsEnabled()Z
                    move-result v0
                    if-eqz v0, :skip_hide_billboard
                    invoke-virtual { p0 }, $BILLBOARD_FRAGMENT->${getVmMethod.name}()$BILLBOARD_VIEW_MODEL
                    move-result-object v0
                    new-instance v1, $HIDE_BILLBOARD_ACTION
                    const/4 v2, 0x1
                    invoke-direct { v1, v2 }, $HIDE_BILLBOARD_ACTION-><init>(Z)V
                    invoke-virtual { v0, v1 }, $BILLBOARD_VIEW_MODEL->${dispatchMethod.name}($BILLBOARD_ACTION_BASE)V
                    return-void
                    :skip_hide_billboard
                    nop
                """,
            )
        } else {
            displayAdMethod.addInstructions(
                0,
                """
                    invoke-static {}, $HOTSTAR_SETTINGS->isRemoveAdsEnabled()Z
                    move-result v0
                    if-eqz v0, :skip_display_ad
                    return-void
                    :skip_display_ad
                    nop
                """,
            )
        }

        SgaiPrefetcherGetAdFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                invoke-static {}, $HOTSTAR_SETTINGS->isRemoveAdsEnabled()Z
                move-result v0
                if-eqz v0, :skip_sgai_prefetch
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
                :skip_sgai_prefetch
                nop
            """,
        )

        LiveAdsManagerProcessFingerprint.matchOrNull()?.method?.let { method ->
            // Resolve the R8-renamed Kotlin Unit singleton field dynamically from the method's own
            // `sget-object` (where definingClass == type) instead of hardcoding Lkotlin/Unit;->a.
            val unitField = method.instructions.lastOrNull { insn ->
                if (insn.opcode != Opcode.SGET_OBJECT) return@lastOrNull false
                val ref = (insn as ReferenceInstruction).reference as? FieldReference ?: return@lastOrNull false
                ref.definingClass == ref.type && ref.definingClass != COROUTINE_SINGLETONS
            }?.let { (it as ReferenceInstruction).reference as FieldReference }

            if (unitField != null) {
                method.addInstructions(
                    0,
                    """
                        invoke-static {}, $HOTSTAR_SETTINGS->isRemoveAdsEnabled()Z
                        move-result v0
                        if-eqz v0, :skip_live_ads_mgr
                        sget-object v0, ${unitField.definingClass}->${unitField.name}:${unitField.type}
                        return-object v0
                        :skip_live_ads_mgr
                        nop
                    """,
                )
            } else {
                method.addInstructions(
                    0,
                    """
                        invoke-static {}, $HOTSTAR_SETTINGS->isRemoveAdsEnabled()Z
                        move-result v0
                        if-eqz v0, :skip_live_ads_mgr
                        const/4 v0, 0x0
                        return-object v0
                        :skip_live_ads_mgr
                        nop
                    """,
                )
            }
        }

        // Force PauseAdManager state changes to treat playback as active when Remove ads is enabled,
        // canceling any pending pause-ad coroutine and preventing INSTREAM_DISPLAY requests.
        PauseAdStateChangeFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                invoke-static {}, $HOTSTAR_SETTINGS->isRemoveAdsEnabled()Z
                move-result v0
                if-eqz v0, :skip_pause_ad_block
                const/4 p1, 0x1
                :skip_pause_ad_block
                nop
            """,
        )

        val cuePoints = AdCuePointsConverterFingerprint.matchOrNull()?.method ?: return@execute
        val cueInsns = cuePoints.instructions
        val fetchIndex = cueInsns.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == AD_BREAK_INTERVENTION_SOURCE && ref.name == "getCuePointsList"
        }
        if (fetchIndex >= 0) {
            val resultIndex = (fetchIndex + 1..minOf(fetchIndex + 3, cueInsns.lastIndex))
                .firstOrNull { cueInsns[it].opcode == Opcode.MOVE_RESULT_OBJECT }
            if (resultIndex != null) {
                val listRegister = cuePoints.getInstruction<OneRegisterInstruction>(resultIndex).registerA
                cuePoints.addInstructions(
                    resultIndex + 1,
                    """
                        invoke-static { v$listRegister }, $HOTSTAR_SETTINGS->maybeEmptyList(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$listRegister
                    """,
                )
            }
        }
    }
}
