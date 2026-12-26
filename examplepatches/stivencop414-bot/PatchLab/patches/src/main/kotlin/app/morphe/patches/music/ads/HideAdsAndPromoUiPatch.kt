package app.morphe.patches.music.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addCatchAllToMoveException
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.localRegisterCount
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal object MusicShowVideoAdsFingerprint : Fingerprint(
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.INVOKE_VIRTUAL,
        Opcode.IGET_OBJECT,
    ),
    strings = listOf("maybeRegenerateCpnAndStatsClient called unexpectedly, but no error."),
)

internal object MusicVideoAdTriggerFilterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    strings = listOf("TriggerBundle doesn't have the required metadata specified by the trigger "),
)

internal object MusicAdBreakSlotLayoutBuildFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 1 },
    strings = listOf("Unable to create a layout due to the unsupported layout type."),
)

internal object MusicAdSlotExtractorFingerprint : Fingerprint(
    // 9.50.51 is `public final`; 9.51.51 R8-narrowed it to `protected final`, so match any access flags.
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.returnType == method.parameterTypes[0].toString()
    },
    strings = listOf(
        "InFeedAdLayoutRenderer can not be found from AdSlotRenderer for SLOT_TYPE_IN_FEED.",
    ),
)

internal object MusicAdOverlayInflateFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "default_ad_overlay"),
        methodCall(name = "inflate"),
        resourceLiteral(ResourceType.ID, "skip_ad_button"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "findViewById",
            returnType = "Landroid/view/View;",
        ),
    ),
)

internal object MusicInterstitialsContainerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "interstitials_container"),
    ),
    strings = listOf("overlay_controller_param"),
)

internal object MusicFullscreenDialogFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("[B", "L"),
    filters = listOf(
        resourceLiteral(ResourceType.STYLE, "SlidingDialogAnimation"),
    ),
)

internal object MusicFloatingLayoutFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/music/activities/MusicActivity;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/view/View;",
    parameters = emptyList(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "floating_layout"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "findViewById",
            returnType = "Landroid/view/View;",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
    ),
)

internal object MusicEmptyComponentCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("EmptyComponent"),
)

internal object MusicConversionContextRootTemplateFingerprint : Fingerprint(
    strings = listOf("Elements.toComponent:eml=", ":rooteml="),
)

internal object MusicLithoComponentCreateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.parameterTypes.size == 6 &&
            method.parameterTypes[3] == "Ljava/util/List;" &&
            method.parameterTypes[5] == "Z" &&
            method.returnType.startsWith("L")
    },
    filters = listOf(
        methodCall(name = "d", returnType = "Ljava/lang/String;"),
        methodCall(name = "c"),
    ),
)

internal object AdDisclosureBannerCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/youtube/ads/player/ui/AdDisclosureBannerView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

internal object AdProgressTextViewCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/youtube/ads/player/ui/AdProgressTextView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

internal object AdCountdownTextViewCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/youtube/ads/player/ui/AdCountdownTextView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

internal object MusicPivotTabBuilderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "image_with_text_tab"),
        methodCall(
            definingClass = "Lcom/google/android/material/tabs/TabLayout;",
            returnType = "V",
        ),
    ),
)

internal object MusicAccountUnlimitedPanelFingerprint : Fingerprint(
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "unlimited_panel"),
        resourceLiteral(ResourceType.ID, "upgrade_unlimited_button"),
    ),
)

internal object MusicUpgradeButtonCardFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "upgrade_button"),
    ),
)

internal object MusicUpgradeDialogFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "upgrade_dialog"),
    ),
)

internal object MusicMealbarOnFinishInflateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/music/ui/components/mealbar/MusicMealbar\$MealbarLayout;",
    name = "onFinishInflate",
    returnType = "V",
    parameters = emptyList(),
)

@Suppress("unused")
val hideMusicAdsAndPromoUiPatch = patch(
    name = "Hide ads and promotional UI",
    description = "Blocks in-stream audio and video ads, ad triggers and break slots, ad overlays, " +
        "fullscreen promotional interstitials, MusicMealbar upsells, and sponsored Litho components " +
        "with runtime toggles in PatchLab Music Settings.",
    default = true,
) {
    category("Ads")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch)

    execute {
        // 1. Block in-stream video/audio ads flag before player ad controller schedules breaks.
        MusicShowVideoAdsFingerprint.instructionMatches[1].getMethodCalled().addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->allowVideoAds(Z)Z
                move-result p1
            """.trimIndent(),
        )

        // 2. Strip non-6 (ad) triggers from incoming trigger lists before ad slot scheduling.
        MusicVideoAdTriggerFilterFingerprint.let { match ->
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

            val helperName = "patchlab_filterMusicNonAdTriggers"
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
                            invoke-static {}, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isBlockMusicAds()Z
                            move-result v0
                            if-eqz v0, :done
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
                            :catch_all
                            move-exception v0
                            :done
                            return-void
                        """.trimIndent(),
                    )
                    addCatchAllToMoveException()
                },
            )
            match.method.addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, ${cls.type}->$helperName(Ljava/util/List;)V",
            )
        }

        // 3. Skip building ad-break slot layouts.
        MusicAdBreakSlotLayoutBuildFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isBlockMusicAds()Z
                    move-result v0
                    if-eqz v0, :allow_ad_break_slot
                    return-void
                    :allow_ad_break_slot
                    nop
                """.trimIndent(),
            )
        }

        // 4. Prevent AdSlotRenderer extraction from creating in-feed/player ad slots.
        MusicAdSlotExtractorFingerprint.let { match ->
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
            m.addInstructions(
                sizeCallIdx + 2,
                """
                    invoke-static/range { v$sizeReg .. v$sizeReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->filterAdSlotCount(I)I
                    move-result v$sizeReg
                """.trimIndent(),
            )
        }

        // 5. Hide inflated default_ad_overlay children (including cast ad overlays).
        MusicAdOverlayInflateFingerprint.let { match ->
            val findViewByIdIdx = match.instructionMatches.last().index
            val overlayRootReg =
                (match.method.instructions.elementAt(findViewByIdIdx) as FiveRegisterInstruction).registerC
            match.method.addInstructions(
                findViewByIdIdx,
                "invoke-static/range { v$overlayRootReg .. v$overlayRootReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->hideAdOverlayGroup(Landroid/view/ViewGroup;)V",
            )
        }

        // 6. Suppress fullscreen interstitial promos and upsell dialogs.
        MusicInterstitialsContainerFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isHideMealbarPromos()Z
                    move-result v0
                    if-eqz v0, :allow_interstitial
                    return-void
                    :allow_interstitial
                    nop
                """.trimIndent(),
            )
        }

        MusicFullscreenDialogFingerprint.methodOrNull?.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isFullscreenPromoDialog([B)Z
                    move-result v0
                    if-eqz v0, :allow_dialog
                    return-void
                    :allow_dialog
                    nop
                """.trimIndent(),
            )
        }

        // 7. Suppress floating bottom-sheet Premium promotional mealbars.
        MusicFloatingLayoutFingerprint.let { match ->
            val moveIdx = match.instructionMatches.last().index
            val viewReg = (match.method.instructions.elementAt(moveIdx) as OneRegisterInstruction).registerA
            match.method.addInstructions(
                moveIdx + 1,
                "invoke-static/range { v$viewReg .. v$viewReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->hidePremiumBottomSheet(Landroid/view/View;)V",
            )
        }

        // 8. Filter sponsored & Premium promotional Litho components to EmptyComponent.
        installMusicLithoAdFilter()

        // 9. Client-side ad player views & MusicMealbar fallback hiding.
        listOf(
            AdDisclosureBannerCtorFingerprint,
            AdProgressTextViewCtorFingerprint,
            AdCountdownTextViewCtorFingerprint,
        ).forEach { fp ->
            fp.methodOrNull?.apply {
                val superCtorIdx = indexOfFirstInstructionOrThrow {
                    (opcode == Opcode.INVOKE_DIRECT || opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                        getReference<MethodReference>()?.name == "<init>"
                }
                addInstructions(
                    superCtorIdx + 1,
                    "invoke-static/range { p0 .. p0 }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->hideAdView(Landroid/view/View;)V",
                )
            }
        }

        MusicMealbarOnFinishInflateFingerprint.method.apply {
            val retIdx = indexOfFirstInstructionReversedOrThrow { opcode == Opcode.RETURN_VOID }
            addInstructions(
                retIdx,
                "invoke-static/range { p0 .. p0 }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->hideMealbarView(Landroid/view/View;)V",
            )
        }

        // 10. Hide bottom navigation bar "Upgrade / Actualizar" tab (SPunlimited) cleanly.
        MusicPivotTabBuilderFingerprint.methodOrNull?.apply {
            val insns = instructions.toList()
            val addTabIdx = insns.indexOfFirst { insn ->
                val ref = insn.getReference<MethodReference>()
                ref != null && ref.definingClass == "Lcom/google/android/material/tabs/TabLayout;" &&
                    ref.parameterTypes.size == 3 && ref.parameterTypes[1].toString() == "I" &&
                    ref.parameterTypes[2].toString() == "Z"
            }
            if (addTabIdx >= 0) {
                val tabIdIdx = ((addTabIdx + 1) until minOf(insns.size, addTabIdx + 10)).firstOrNull { i ->
                    insns[i].opcode == Opcode.IGET_OBJECT &&
                        insns[i].getReference<FieldReference>()?.type == "Ljava/lang/String;"
                }
                val tabViewGetIdx = ((addTabIdx + 1) until minOf(insns.size, addTabIdx + 24)).firstOrNull { i ->
                    insns[i].opcode == Opcode.IGET_OBJECT &&
                        i + 2 < insns.size &&
                        insns[i + 1].opcode == Opcode.IF_EQZ &&
                        insns[i + 2].getReference<MethodReference>()?.name == "getVisibility"
                }
                if (tabViewGetIdx != null) {
                    val viewReg = (insns[tabViewGetIdx] as TwoRegisterInstruction).registerA
                    addInstructions(
                        tabViewGetIdx + 2,
                        "invoke-static/range { v$viewReg .. v$viewReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->hideUpgradePivotTab(Landroid/view/View;)V",
                    )
                }
                if (tabIdIdx != null) {
                    val idReg = (insns[tabIdIdx] as TwoRegisterInstruction).registerA
                    addInstructions(
                        tabIdIdx + 1,
                        "invoke-static/range { v$idReg .. v$idReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->recordPivotTabId(Ljava/lang/String;)V",
                    )
                }
            }
        }

        // 11. Hide Account Menu "Get Music Premium / Obtener Music Premium" panel (id/unlimited_panel).
        MusicAccountUnlimitedPanelFingerprint.let { match ->
            val onCreateView = match.method
            val insns = onCreateView.instructions.toList()
            val panelConstIdx = match.instructionMatches.first().index
            val panelField = ((panelConstIdx + 1) until minOf(insns.size, panelConstIdx + 8))
                .firstNotNullOfOrNull { i ->
                    if (insns[i].opcode == Opcode.IPUT_OBJECT) {
                        insns[i].getReference<FieldReference>()?.takeIf {
                            it.definingClass == match.classDef.type && it.type == "Landroid/view/View;"
                        }
                    } else null
                }
            if (panelField != null) {
                val panelPutIdx = ((panelConstIdx + 1) until minOf(insns.size, panelConstIdx + 8))
                    .firstOrNull { i ->
                        insns[i].opcode == Opcode.IPUT_OBJECT &&
                            insns[i].getReference<FieldReference>()?.name == panelField.name
                    }
                if (panelPutIdx != null) {
                    val putReg = (insns[panelPutIdx] as TwoRegisterInstruction).registerA
                    onCreateView.addInstructions(
                        panelPutIdx + 1,
                        "invoke-static/range { v$putReg .. v$putReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->hideMealbarView(Landroid/view/View;)V",
                    )
                }
                val accountCls = mutableClassDefBy(match.classDef.type)
                accountCls.methods.forEach { m ->
                    val mInsns = m.instructions.toList()
                    val hookSites = mutableListOf<Pair<Int, Int>>()
                    for (i in 0 until mInsns.size - 1) {
                        if (mInsns[i].opcode == Opcode.IGET_OBJECT &&
                            mInsns[i].getReference<FieldReference>()?.let {
                                it.definingClass == match.classDef.type && it.name == panelField.name
                            } == true
                        ) {
                            val vReg = (mInsns[i] as TwoRegisterInstruction).registerA
                            for (j in (i + 1) until minOf(mInsns.size, i + 6)) {
                                val ref = mInsns[j].getReference<MethodReference>()
                                if (ref != null && ref.definingClass == "Landroid/view/View;" && ref.name == "setVisibility") {
                                    hookSites += (j + 1) to vReg
                                    break
                                }
                            }
                        }
                    }
                    hookSites.sortedByDescending { it.first }.forEach { (idx, reg) ->
                        m.addInstructions(
                            idx,
                            "invoke-static/range { v$reg .. v$reg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->hideMealbarView(Landroid/view/View;)V",
                        )
                    }
                }
            }
        }

        // 12. Hide Upgrade cards (id/upgrade_button) and Upgrade dialogs (layout/upgrade_dialog).
        listOf(
            MusicUpgradeButtonCardFingerprint,
            MusicUpgradeDialogFingerprint,
        ).forEach { fp ->
            val clsDef = fp.classDefOrNull ?: return@forEach
            val mutableCls = mutableClassDefBy(clsDef.type)
            val rootViewMethod = mutableCls.methods.firstOrNull {
                it.returnType == "Landroid/view/View;" && it.parameterTypes.isEmpty()
            } ?: return@forEach
            val insns = rootViewMethod.instructions.toList()
            val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (retIdx >= 0) {
                val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
                rootViewMethod.addInstructions(
                    retIdx,
                    "invoke-static/range { v$retReg .. v$retReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->hideMealbarView(Landroid/view/View;)V",
                )
            }
        }
    }
}

private fun installMusicLithoAdFilter() {
    val emptyCls = MusicEmptyComponentCtorFingerprint.classDef
    val emptyCreatorMethod = emptyCls.methods.firstOrNull {
        AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.size == 1 &&
            it.returnType.startsWith("L")
    } ?: throw PatchException("No static EmptyComponent builder method on ${emptyCls.type}")

    val builderClass = classDefByOrNull(emptyCreatorMethod.returnType)
        ?: throw PatchException("Class not found: ${emptyCreatorMethod.returnType}")
    val emptyBuildMethod = builderClass.methods.firstOrNull {
        it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
    } ?: throw PatchException("No EmptyComponent build() method on ${builderClass.type}")

    MusicLithoComponentCreateFingerprint.let { match ->
        val cls = match.classDef
        val m = match.method
        val componentRetType = emptyBuildMethod.returnType
        val hmmType = emptyCreatorMethod.parameterTypes.first().toString()
        val ctxType = m.parameterTypes[1].toString()
        val elType = m.parameterTypes[2].toString()

        val ctxClass = classDefByOrNull(ctxType)
            ?: throw PatchException("Class not found: $ctxType")
        val pathBuilderField = ctxClass.fields.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/StringBuilder;"
        } ?: throw PatchException("Could not find path StringBuilder on $ctxType")

        val rootTemplateField = MusicConversionContextRootTemplateFingerprint.method.let { tm ->
            val tmInsns = tm.instructions.toList()
            val rootIdx = tm.indexOfFirstStringInstructionOrThrow(":rooteml=")
            tmInsns.drop(rootIdx + 1).firstOrNull { insn ->
                insn.opcode == Opcode.IGET_OBJECT &&
                    insn.getReference<FieldReference>()?.definingClass == ctxType &&
                    insn.getReference<FieldReference>()?.type == "Ljava/lang/String;"
            }?.getReference<FieldReference>()
        }

        val idCall = m.instructions.firstOrNull {
            (it.opcode == Opcode.INVOKE_INTERFACE || it.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                it.getReference<MethodReference>()?.definingClass == elType &&
                it.getReference<MethodReference>()?.returnType == "Ljava/lang/String;" &&
                it.getReference<MethodReference>()?.parameterTypes?.isEmpty() == true
        }?.getReference<MethodReference>()
            ?: throw PatchException("Could not find element identifier getter on $elType")

        val rootReadSmali = if (rootTemplateField != null) {
            "iget-object v2, p2, $ctxType->${rootTemplateField.name}:Ljava/lang/String;"
        } else {
            "const/4 v2, 0x0"
        }

        val helperMethodName = "patchlab_filterMusicPromoComponent"
        cls.methods.add(
            ImmutableMethod(
                cls.type,
                helperMethodName,
                listOf(
                    ImmutableMethodParameter(componentRetType, null, null),
                    ImmutableMethodParameter(hmmType, null, null),
                    ImmutableMethodParameter(ctxType, null, null),
                    ImmutableMethodParameter(elType, null, null),
                ),
                componentRetType,
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(7),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        :try_start
                        if-eqz p3, :pass
                        invoke-static {}, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isBlockMusicAds()Z
                        move-result v0
                        if-nez v0, :check_enabled
                        invoke-static {}, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isHideMealbarPromos()Z
                        move-result v0
                        if-eqz v0, :pass
                        :check_enabled
                        invoke-interface { p3 }, ${idCall.definingClass}->${idCall.name}()Ljava/lang/String;
                        move-result-object v0
                        if-eqz p2, :no_sb
                        iget-object v1, p2, $ctxType->${pathBuilderField.name}:Ljava/lang/StringBuilder;
                        $rootReadSmali
                        goto :check_filter
                        :no_sb
                        const/4 v1, 0x0
                        const/4 v2, 0x0
                        :check_filter
                        invoke-static { v0, v1, v2 }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isSponsoredOrPromoLitho(Ljava/lang/String;Ljava/lang/StringBuilder;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :pass
                        invoke-static { p1 }, ${emptyCreatorMethod.definingClass}->${emptyCreatorMethod.name}($hmmType)${emptyCreatorMethod.returnType}
                        move-result-object v0
                        invoke-virtual { v0 }, ${emptyBuildMethod.definingClass}->${emptyBuildMethod.name}()$componentRetType
                        move-result-object v0
                        return-object v0
                        :catch_all
                        move-exception v0
                        :pass
                        return-object p0
                    """.trimIndent(),
                )
                addCatchAllToMoveException()
            },
        )

        val locals = m.localRegisterCount()
        val hookParameterRegisters = (locals + 1)..(locals + 3)
        val parametersKept = m.instructions.none { insn ->
            if (!insn.opcode.setsRegister()) return@none false
            val written = (insn as? OneRegisterInstruction)?.registerA ?: return@none false
            written in hookParameterRegisters ||
                (insn.opcode.setsWideRegister() && written + 1 in hookParameterRegisters)
        }

        val retInsns = m.instructions.withIndex()
            .filter { (_, i) -> i.opcode == Opcode.RETURN_OBJECT }
            .asReversed()
        for ((retIdx, retInsn) in retInsns) {
            val reg = (retInsn as OneRegisterInstruction).registerA
            val moveOrig = if (reg != 0) "move-object/from16 v0, v$reg\n" else ""
            val hook = """
                ${moveOrig}move-object/from16 v1, p1
                move-object/from16 v2, p2
                move-object/from16 v3, p3
                invoke-static { v0, v1, v2, v3 }, ${cls.type}->$helperMethodName($componentRetType$hmmType$ctxType$elType)$componentRetType
                move-result-object v$reg
            """.trimIndent()
            if (parametersKept) {
                m.addInstructionsAtControlFlowLabel(retIdx, hook)
            } else {
                m.addInstructions(retIdx, hook)
            }
        }
    }
}
