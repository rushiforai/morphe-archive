package app.morphe.patches.youtube.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.keepViewHidden
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val COMPACT_YPC_OFFER_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/app/red/presenter/CompactYpcOfferModuleView;"
private const val APP_PROMO_PROPERTY = " appPromoEnabled"

internal object VideoAdTriggerFilterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    strings = listOf("TriggerBundle doesn't have the required metadata specified by the trigger "),
)

internal object AdBreakSlotLayoutFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Lj$/util/Optional;",
    custom = { method, classDef ->
        method.parameterTypes.size == 3 &&
            classDef.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.CONST_STRING &&
                        (insn as? ReferenceInstruction)
                            ?.reference?.toString()?.contains("unsupported layout type") == true
                } == true
            }
    },
)

internal object TimelyShelfAllowAdsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("player_overlay_timely_shelf"),
)

internal object InterstitialOverlayShowFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", "Landroid/util/Pair;"),
    strings = listOf("overlay_controller_param"),
)

internal object FullscreenInterstitialDialogFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, classDef ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0] == "[B" &&
            classDef.fields.any { it.type == "Landroid/app/Activity;" }
    },
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Activity;",
            name = "isDestroyed",
        ),
    ),
)

internal object AdSlotExtractorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.returnType == method.parameterTypes[0].toString()
    },
    strings = listOf(
        "InFeedAdLayoutRenderer can not be found from AdSlotRenderer for SLOT_TYPE_IN_FEED.",
        "BelowPlayerImmersiveAdLayoutRenderer can not be found from AdSlotRenderer for SLOT_TYPE_BELOW_PLAYER_IMMERSIVE.",
    ),
)

internal object CompactYpcOfferViewCtorFingerprint : Fingerprint(
    definingClass = COMPACT_YPC_OFFER_DESCRIPTOR,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object EngagementPanelShowFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    custom = { method, _ -> method.parameterTypes.size == 4 },
    strings = listOf("EngagementPanelController: cannot show EngagementPanel before EngagementPanelController.init() has been called."),
)

internal object AdAttributionBadgeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(0x7f0b00bfL),
    ),
)

internal object EndScreenStoreBannerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(0x7f0b089bL),
    ),
)

internal object AdOverlayStateBuilderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    strings = listOf(APP_PROMO_PROPERTY, " activeButton", "Missing required properties:"),
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Blocks video ads, Shorts/feed sponsored cards, shopping panels, fullscreen ad dialogs, " +
        "ad WebViews, brand/CTA overlays, and in-player app install promos while keeping all normal player " +
        "and miniplayer controls intact.",
    default = true,
) {
    category("Ads")
    compatibleWith(*AppCompatibilities.youtube())
    extendWith(::adsBlockHelperDex)

    execute {
        // 1. Strip non-6 (ad) triggers from incoming trigger lists before ad slot scheduling.
        VideoAdTriggerFilterFingerprint.let { match ->
            val cls = match.classDef
            val insns = match.method.instructions.toList()
            val castIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.CHECK_CAST &&
                    insn.getReference<TypeReference>()?.type?.let { t ->
                        t != "Ljava/util/List;" && !t.startsWith("Ljava/")
                    } == true
            }
            if (castIdx < 0) throw PatchException("Could not find trigger item cast in ${cls.type}")
            val triggerType = insns[castIdx].getReference<TypeReference>()!!.type
            val kindField = insns.drop(castIdx + 1)
                .firstOrNull {
                    it.opcode == Opcode.IGET &&
                        it.getReference<FieldReference>()?.definingClass == triggerType &&
                        it.getReference<FieldReference>()?.type == "I"
                }
                ?.getReference<FieldReference>()
                ?: throw PatchException("Could not find trigger kind int field on $triggerType")

            val helperName = "patchlab_filterNonAdTriggers"
            cls.methods.add(
                ImmutableMethod(
                    cls.type,
                    helperName,
                    listOf(ImmutableMethodParameter("Ljava/util/List;", null, null)),
                    "V",
                    AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    MutableMethodImplementation(5),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            :try_start
                            if-nez p0, :loop_setup
                            return-void
                            :loop_setup
                            invoke-interface { p0 }, Ljava/util/List;->iterator()Ljava/util/Iterator;
                            move-result-object v0
                            :loop
                            invoke-interface { v0 }, Ljava/util/Iterator;->hasNext()Z
                            move-result v1
                            if-eqz v1, :done
                            invoke-interface { v0 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                            move-result-object v1
                            instance-of v2, v1, $triggerType
                            if-eqz v2, :loop
                            check-cast v1, $triggerType
                            iget v2, v1, $triggerType->${kindField.name}:I
                            const/4 v3, 0x6
                            if-eq v2, v3, :loop
                            invoke-interface { v0 }, Ljava/util/Iterator;->remove()V
                            goto :loop
                            :try_end
                            .catchall { :try_start .. :try_end } :done
                            :done
                            return-void
                        """.trimIndent(),
                    )
                },
            )
            match.method.addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, ${cls.type}->$helperName(Ljava/util/List;)V",
            )
        }

        // 2. Skip registering and entering ad-break slots cleanly.
        AdBreakSlotLayoutFingerprint.let { match ->
            match.method.addInstructions(
                0,
                """
                    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
            match.classDef.methods.firstOrNull {
                it.returnType == "V" && it.parameterTypes.size == 1 &&
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.name != "<init>"
            }?.returnEarly()
        }

        // 2b. Prevent in-feed (Home) and below-player/recommended (WatchNext) AdSlotRenderers from creating ad slots.
        AdSlotExtractorFingerprint.let { match ->
            val m = match.method
            val insns = m.instructions.toList()
            val sizeCallIdx = insns.indexOfFirst { insn ->
                (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                    insn.getReference<MethodReference>()?.name == "size" &&
                    insn.getReference<MethodReference>()?.returnType == "I"
            }
            if (sizeCallIdx < 0 || sizeCallIdx + 1 >= insns.size || insns[sizeCallIdx + 1].opcode != Opcode.MOVE_RESULT) {
                throw PatchException("Could not find slot list size() in ${m.definingClass}->${m.name}")
            }
            val sizeReg = (insns[sizeCallIdx + 1] as OneRegisterInstruction).registerA
            m.addInstruction(sizeCallIdx + 2, "const/4 v$sizeReg, 0x0")
        }

        // 3. Disable ad timely-shelf prompts and fullscreen interstitial overlays/dialogs.
        TimelyShelfAllowAdsFingerprint.method.returnEarly(false)
        InterstitialOverlayShowFingerprint.method.returnEarly()
        val dialogMatches = FullscreenInterstitialDialogFingerprint.matchAll()
        if (dialogMatches.isEmpty()) throw PatchException("FullscreenInterstitialDialogFingerprint matched no methods")
        dialogMatches.forEach { dialogMatch ->
            dialogMatch.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $ADS_BLOCK_HELPER_DESCRIPTOR->isFullscreenInterstitialAd([B)Z
                    move-result v0
                    if-eqz v0, :allow_dialog
                    return-void
                    :allow_dialog
                    nop
                """.trimIndent(),
            )
        }

        // 4. Litho sponsored component blocker returning EmptyComponent for ads (zero-alloc path scan).
        installLithoComponentFilter(
            helperMethodName = "patchlab_filterSponsoredComponent",
            predicateDescriptor = ADS_BLOCK_HELPER_DESCRIPTOR,
            predicateMethodName = "isSponsoredLithoComponent",
        )

        // 5. Block shopping/product engagement panels (PAproduct/PAshopping).
        EngagementPanelShowFingerprint.let { match ->
            val insns = match.method.instructions.toList()
            val initCallIdx = insns.indexOfFirst { insn ->
                (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                    insn.getReference<MethodReference>()?.let { mr ->
                        mr.name == "<init>" &&
                            mr.parameterTypes.size == 3 &&
                            mr.parameterTypes[1].toString() == "Ljava/lang/String;"
                    } == true
            }
            if (initCallIdx > 0) {
                val initRef = insns[initCallIdx].getReference<MethodReference>()!!
                val newInstIdx = (initCallIdx - 1 downTo 0).firstOrNull { idx ->
                    insns[idx].opcode == Opcode.NEW_INSTANCE &&
                        insns[idx].getReference<TypeReference>()?.type == initRef.definingClass
                } ?: throw PatchException("Missing NEW_INSTANCE for ${initRef.definingClass}")
                val scratchReg = (insns[newInstIdx] as OneRegisterInstruction).registerA
                val idReg = (insns[initCallIdx] as FiveRegisterInstruction).registerE
                val moveCmd = if (scratchReg <= 15 && idReg <= 15) {
                    "move-object v$scratchReg, v$idReg"
                } else {
                    "move-object/from16 v$scratchReg, v$idReg"
                }
                match.method.addInstructionsWithLabels(
                    newInstIdx,
                    """
                        $moveCmd
                        check-cast v$scratchReg, Ljava/lang/String;
                        invoke-static/range { v$scratchReg .. v$scratchReg }, $ADS_BLOCK_HELPER_DESCRIPTOR->shouldHideEngagementPanel(Ljava/lang/String;)Z
                        move-result v$scratchReg
                        if-eqz v$scratchReg, :allow_panel
                        const/4 v0, 0x0
                        return-object v0
                        :allow_panel
                        nop
                    """.trimIndent(),
                )
            }
        }

        // 6. Hide paid promotion / ad attribution badge inside players (`id/ad_attribution`).
        AdAttributionBadgeFingerprint.let { match ->
            val insns = match.method.instructions.toList()
            val visIdx = insns.indexOfLast { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    insn.getReference<MethodReference>()?.parameterTypes?.let {
                        it.size == 2 && it[0].toString() == "Landroid/view/View;" && it[1].toString() == "Z"
                    } == true
            }
            if (visIdx < 0) throw PatchException("Missing visibility call in ${match.method.name}")
            val call = insns[visIdx] as FiveRegisterInstruction
            match.method.addInstructions(visIdx, "const/4 v${call.registerD}, 0x0")
        }

        // 7. Skip populating end-screen ad / store banner container right after clearing old views.
        EndScreenStoreBannerFingerprint.let { match ->
            val clearIdx = match.method.instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_VIRTUAL && it.getReference<MethodReference>()?.name == "clear"
            }
            if (clearIdx >= 0) {
                match.method.addInstructions(clearIdx + 1, "return-void")
            }
        }

        // 8. Keep residual ad player UI, brand/CTA overlays, upsell cards, and ad WebViews hidden.
        CompactYpcOfferViewCtorFingerprint.classDef.keepViewHidden()
        AdHighlightCtorFingerprint.classDef.keepViewHidden()
        AdCountdownCtorFingerprint.classDef.keepViewHidden()
        AdProgressCtorFingerprint.classDef.keepViewHidden()
        AdDisclosureCtorFingerprint.classDef.keepViewHidden()
        BrandInteractionCtorFingerprint.classDef.keepViewHidden()
        InfoChipCtorFingerprint.classDef.keepViewHidden()
        AdCountdownTextViewCtorFingerprint.classDef.keepViewHidden()
        AdProgressTextViewCtorFingerprint.classDef.keepViewHidden()
        AdsWebViewContextCtorFingerprint.classDef.keepViewHidden()
        AdsWebViewAttachFingerprint.let {
            it.method.addInstruction(it.instructionMatches.first().index + 1, "return-void")
        }
        PlayableAdWebViewCtorFingerprint.classDef.keepViewHidden()

        // 9. Turn off `appPromoEnabled` on the in-player ad overlay AutoValue builder.
        val build = AdOverlayStateBuilderFingerprint.method
        val propertyIndex = build.indexOfFirstStringInstructionOrThrow(APP_PROMO_PROPERTY)
        val buildInstructions = build.instructions
        val bit = (propertyIndex downTo 0)
            .map { buildInstructions[it] }
            .firstOrNull { it.opcode == Opcode.AND_INT_LIT8 }
            ?.let { (it as NarrowLiteralInstruction).narrowLiteral }
            ?: throw PatchException("The set flag of appPromoEnabled was not found in ${build.definingClass}")
        val setters = AdOverlayStateBuilderFingerprint.classDef.methods.filter { method ->
            method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf("Z") &&
                method.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.OR_INT_LIT8 &&
                        (instruction as NarrowLiteralInstruction).narrowLiteral == bit
                } == true
        }
        val setter = setters.singleOrNull() ?: throw PatchException(
            "Expected one appPromoEnabled setter in ${build.definingClass}, found ${setters.size}",
        )
        setter.addInstruction(0, "const/4 p1, 0x0")
    }
}
