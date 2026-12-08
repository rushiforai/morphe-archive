// patches/src/main/kotlin/app/zaxor/patches/instagram/ads/InstagramAdsAndMetaAiPatches.kt
// Kotlin / Morphe Patcher 2.7 / 10 Ads, Sponsorships & Meta AI removal patches for Instagram X0R

package app.zaxor.patches.instagram.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_AI
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureFeedItemJsonFilterHook
import app.zaxor.patches.instagram.shared.ensurePaidPartnershipAndAiBridges
import app.zaxor.patches.instagram.shared.ensurePandoBooleanHook
import app.zaxor.patches.instagram.shared.ensureParsedFeedItemFilterHook
import app.zaxor.patches.instagram.shared.ensureQuickPromotionFilterHook
import app.zaxor.patches.instagram.shared.ensureReelsPageFilterHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igDirectStrings
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igFindFreeLocalsAt
import app.zaxor.patches.instagram.shared.igIsTypedNonConstAt
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igReadRegs
import app.zaxor.patches.instagram.shared.igReturnFalseIf
import app.zaxor.patches.instagram.shared.igReturnNullIf
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.igWrittenRegs
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.threads.util.RegisterLiveness
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val STRING_EQUALS = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z"

private fun Method.findHatchEqualsMoveResult(): Int? {
    val code = implementation?.instructions?.toList() ?: return null
    val at = code.indices.firstOrNull { i ->
        if (i + 3 >= code.size) return@firstOrNull false
        val c = code[i]
        if ((c.opcode != Opcode.CONST_STRING && c.opcode != Opcode.CONST_STRING_JUMBO) || c.igStringRef() != "hatch") {
            return@firstOrNull false
        }
        val hatchReg = (c as OneRegisterInstruction).registerA
        val call = code[i + 1] as? FiveRegisterInstruction ?: return@firstOrNull false
        val res = code[i + 2] as? OneRegisterInstruction ?: return@firstOrNull false
        val test = code[i + 3] as? OneRegisterInstruction ?: return@firstOrNull false
        code[i + 1].opcode == Opcode.INVOKE_VIRTUAL &&
            code[i + 1].igMethodRef()?.toString() == STRING_EQUALS &&
            call.registerD == hatchReg && call.registerC != hatchReg &&
            code[i + 2].opcode == Opcode.MOVE_RESULT &&
            code[i + 3].opcode == Opcode.IF_EQZ &&
            test.registerA == res.registerA
    }
    return at?.plus(2)
}

// ── 31. Hide Feed & Inline Sponsored Ads ─────────────────────────────────────

@Suppress("unused")
val hideFeedAdsPatch = bytecodePatch(
    name = "Hide Feed and inline sponsored ads",
    description = "Drops sponsored Feed posts and ad pivots cleanly at the JSON-parse, Media codec, and Tigon network layers without blank gaps. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_FEED_ADS)
        ensureFeedItemJsonFilterHook()
        ensureParsedFeedItemFilterHook()
        ensureTigonNetworkBlockedHook()

        // Hook Comment Ads flag ("enable_comment_ads") & Comment Ad/Shop top cards ("ad_card_type", "organic_card_type")
        val putBoolSigs = setOf(
            "Landroid/os/BaseBundle;->putBoolean(Ljava/lang/String;Z)V",
            "Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V",
        )
        val putStrSigs = setOf(
            "Landroid/os/BaseBundle;->putString(Ljava/lang/String;Ljava/lang/String;)V",
            "Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V",
        )
        fun findBundleFields(key: String, puts: Set<String>, readOp: Opcode): Set<FieldReference> {
            val out = LinkedHashSet<FieldReference>()
            classDefForEach { cls ->
                if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                for (m in cls.methods) {
                    if (!m.igLoadsString(key)) continue
                    val code = m.implementation?.instructions?.toList() ?: continue
                    for (at in code.indices) {
                        if (igStringLoadedAt(code, at) != key) continue
                        val keyReg = when (code[at].opcode) {
                            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> (code[at] as OneRegisterInstruction).registerA
                            else -> code.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }
                                ?.let { (it as OneRegisterInstruction).registerA }
                        } ?: continue
                        val callIdx = (at + 1 until code.size).firstOrNull { code[it].igMethodRef() != null } ?: continue
                        if (code[callIdx].igMethodRef().toString() !in puts) continue
                        val put = code[callIdx] as? FiveRegisterInstruction ?: continue
                        if (put.registerD != keyReg) continue
                        val readAt = (callIdx - 1 downTo maxOf(0, callIdx - 8)).firstOrNull { j ->
                            code[j].opcode == readOp && (code[j] as TwoRegisterInstruction).registerA == put.registerE
                        } ?: continue
                        code[readAt].igFieldRef()?.let(out::add)
                    }
                }
            }
            return out
        }

        findBundleFields("enable_comment_ads", putBoolSigs, Opcode.IGET_BOOLEAN).singleOrNull()?.let { flagField ->
            mutableClassDefByOrNull(flagField.definingClass)?.methods?.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                val sites = code.indices.filter {
                    code[it].opcode == Opcode.IPUT_BOOLEAN && code[it].igFieldRef()?.toString() == flagField.toString()
                }
                if (sites.isEmpty()) return@forEach
                val liveness = try {
                    RegisterLiveness.of(m)
                } catch (_: Throwable) {
                    return@forEach
                }
                for (at in sites.reversed()) {
                    val ins = code[at] as TwoRegisterInstruction
                    val valReg = ins.registerA
                    val objReg = ins.registerB
                    val fieldRef = code[at].igFieldRef() ?: continue
                    val liveAfter = if (at + 1 < code.size) liveness.liveInto(at + 1) else emptySet()
                    val scratch = igFindFreeLocalsAt(m, at, 1, except = listOf(valReg, objReg) + liveAfter)?.singleOrNull()
                    if (scratch != null) {
                        m.replaceInstruction(
                            at,
                            "invoke-static/range { v$valReg .. v$valReg }, $NETWORK_FEED_CLASS->filterCommentAdsFlag(Z)Z",
                        )
                        m.addInstructions(
                            at + 1,
                            """
                                move-result v$scratch
                                iput-boolean v$scratch, v$objReg, $fieldRef
                            """.trimIndent(),
                        )
                    } else if (valReg !in liveAfter) {
                        m.igAddInstructionsAtControlFlowLabel(
                            at,
                            """
                                invoke-static/range { v$valReg .. v$valReg }, $NETWORK_FEED_CLASS->filterCommentAdsFlag(Z)Z
                                move-result v$valReg
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
        val cardFields = listOf("ad_card_type", "organic_card_type").mapNotNull { k ->
            findBundleFields(k, putStrSigs, Opcode.IGET_OBJECT).singleOrNull()
        }
        if (cardFields.isNotEmpty()) {
            val owners = cardFields.map { it.definingClass }.distinct()
            if (owners.size == 1) {
                val fieldSet = cardFields.mapTo(HashSet()) { it.toString() }
                mutableClassDefByOrNull(owners.single())?.methods?.forEach { m ->
                    val code = m.implementation?.instructions?.toList() ?: return@forEach
                    val sites = code.indices.filter {
                        code[it].opcode == Opcode.IPUT_OBJECT && code[it].igFieldRef()?.toString() in fieldSet
                    }
                    if (sites.isEmpty()) return@forEach
                    val liveness = try {
                        RegisterLiveness.of(m)
                    } catch (_: Throwable) {
                        return@forEach
                    }
                    for (at in sites.reversed()) {
                        val ins = code[at] as TwoRegisterInstruction
                        val valReg = ins.registerA
                        val objReg = ins.registerB
                        val fieldRef = code[at].igFieldRef() ?: continue
                        val liveAfter = if (at + 1 < code.size) liveness.liveInto(at + 1) else emptySet()
                        val scratch = igFindFreeLocalsAt(m, at, 1, except = listOf(valReg, objReg) + liveAfter)?.singleOrNull()
                        if (scratch != null) {
                            m.replaceInstruction(
                                at,
                                "invoke-static/range { v$valReg .. v$valReg }, $NETWORK_FEED_CLASS->filterCommentCardType(Ljava/lang/String;)Ljava/lang/String;",
                            )
                            m.addInstructions(
                                at + 1,
                                """
                                    move-result-object v$scratch
                                    iput-object v$scratch, v$objReg, $fieldRef
                                """.trimIndent(),
                            )
                        } else if (valReg !in liveAfter) {
                            m.igAddInstructionsAtControlFlowLabel(
                                at,
                                """
                                    invoke-static/range { v$valReg .. v$valReg }, $NETWORK_FEED_CLASS->filterCommentCardType(Ljava/lang/String;)Ljava/lang/String;
                                    move-result-object v$valReg
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── 32. Hide Reels, Stories & Explore Ads ("Is ad pod") ──────────────────────

@Suppress("unused")
val hideReelsStoriesAdsPatch = bytecodePatch(
    name = "Hide Reels, Stories, and Explore ads",
    description = "Stops Instagram's ad-pod injection engine across Reels, Stories, Explore, and contextual feeds. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REELS_STORIES_ADS)
        ensureTigonNetworkBlockedHook()
        Fingerprint(
            returnType = "Z",
            strings = listOf("Is ad pod"),
        ).methodOrNull?.igReturnFalseIf(NETWORK_FEED_CLASS, "isAdPodBlocked")
    }
}

// ── 33. Hide Suggested Posts & Netego Units ──────────────────────────────────

@Suppress("unused")
val hideSuggestedPostsPatch = bytecodePatch(
    name = "Hide suggested posts and netego units",
    description = "Filters suggested accounts, recommended posts, netego shelves, and inline Threads cards out of Home. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_SUGGESTED_POSTS)
        ensureFeedItemJsonFilterHook()
    }
}

// ── 34. Hide Paid Partnership Posts ──────────────────────────────────────────

@Suppress("unused")
val hidePaidPartnershipsPatch = bytecodePatch(
    name = "Hide paid partnership posts",
    description = "Filters branded content and paid-partnership sponsored units from feeds at media parse time. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PAID_PARTNERSHIPS)
        ensureFeedItemJsonFilterHook()
        ensureParsedFeedItemFilterHook()
        ensureReelsPageFilterHook()
        ensurePaidPartnershipAndAiBridges()
    }
}

// ── 35. Remove Meta AI & Muse Everywhere ─────────────────────────────────────

@Suppress("unused")
val hideMetaAiPatch = bytecodePatch(
    name = "Remove Meta AI and Muse everywhere",
    description = "Removes Meta AI and Muse feed units (Vibes/Hatch/MeMu), share-sheet targets, QuickPromotion cards, and 'About this reel' AI summaries. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_META_AI)
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        ensureParsedFeedItemFilterHook()
        ensureQuickPromotionFilterHook()

        // 1) Remove "hatch" Meta AI share target from share sheet
        Fingerprint(
            custom = { m, _ ->
                m.findHatchEqualsMoveResult() != null && m.igDirectStrings().any { it.endsWith("whatsapp_status") }
            },
        ).methodOrNull?.apply {
            val moveIdx = findHatchEqualsMoveResult()!!
            val reg = (getInstruction(moveIdx) as OneRegisterInstruction).registerA
            addInstructions(
                moveIdx + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $NETWORK_FEED_CLASS->filterMetaAiShareTarget(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // 2) Drop "meta_ai"/"hatch" buttons from Home top bar (MainFeedActionBarDelegate:configureActionBar)
        val homeBarMethod = Fingerprint(
            strings = listOf("MainFeedActionBarDelegate:configureActionBar"),
        ).methodOrNull
        if (homeBarMethod != null) {
            val code = homeBarMethod.instructions.toList()
            val castIdx = code.indices.singleOrNull { idx ->
                if (idx < 2 || code[idx].opcode != Opcode.CHECK_CAST) return@singleOrNull false
                val reg = (code[idx] as OneRegisterInstruction).registerA
                val test = code.getOrNull(idx + 1)
                code[idx - 2].igMethodRef()?.toString() == "Ljava/util/Iterator;->next()Ljava/lang/Object;" &&
                    code[idx - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    (code[idx - 1] as OneRegisterInstruction).registerA == reg &&
                    ((code[idx] as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Ljava/lang/String;" &&
                    test?.opcode == Opcode.IF_EQZ && (test as OneRegisterInstruction).registerA == reg &&
                    code.getOrNull(idx + 2)?.igMethodRef()?.toString() == "Ljava/lang/String;->length()I" &&
                    code[idx + 2].igArgRegs() == listOf(reg)
            }
            if (castIdx != null) {
                val reg = (code[castIdx] as OneRegisterInstruction).registerA
                val metaHashes = setOf("meta_ai".hashCode(), "hatch".hashCode())
                val barHashes = setOf("direct".hashCode(), "explore".hashCode())
                val hasHashCode = code.indices.any { code[it].igMethodRef()?.toString() == "Ljava/lang/String;->hashCode()I" }
                val switchKeys = code.filterIsInstance<SwitchPayload>().flatMap { it.switchElements.map { e -> e.key } }.toSet()
                val matchesMetaAi = homeBarMethod.igLoadsString("meta_ai") || homeBarMethod.igLoadsString("hatch") ||
                    (hasHashCode && (metaHashes.any { it in switchKeys } || barHashes.all { it in switchKeys }))
                if (matchesMetaAi) {
                    homeBarMethod.addInstructions(
                        castIdx + 1,
                        """
                            invoke-static/range { v$reg .. v$reg }, $NETWORK_FEED_CLASS->filterHomeBarMetaAiButton(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                }
            }
        }

        // 3) Drop Search results bottom "Ask a follow-up..." bar stub (keyboardHeightChangeDetector / bottomSearchSuggestionPillsHelper)
        var followUpMethod: Method? = null
        classDefForEach { cls ->
            if (followUpMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val strs = m.igDirectStrings()
                if ("keyboardHeightChangeDetector" !in strs) continue
                val hasSecond = "bottomSearchSuggestionPillsHelper" in strs ||
                    m.implementation?.instructions?.mapNotNull { it.igMethodRef() }?.distinct()?.any { r ->
                        r.parameterTypes.isEmpty() && classDefByOrNull(r.definingClass)?.methods?.any { gm ->
                            gm.name == r.name && gm.parameterTypes.isEmpty() && gm.returnType == r.returnType &&
                                (gm.implementation?.instructions?.count() ?: 99) <= 12 &&
                                "bottomSearchSuggestionPillsHelper" in gm.igDirectStrings()
                        } == true
                    } == true
                if (hasSecond) {
                    followUpMethod = m
                    break
                }
            }
        }
        followUpMethod?.let { fm ->
            val mutFm = mutableClassDefBy(fm.definingClass).methods.single {
                it.name == fm.name && it.returnType == fm.returnType &&
                    it.parameterTypes.map(Any::toString) == fm.parameterTypes.map(Any::toString)
            }
            val code = mutFm.instructions.toList()
            val findViewSig = "Landroid/view/View;->findViewById(I)Landroid/view/View;"
            fun inflateAt(find: Int): Int? {
                val res = code.getOrNull(find + 1)
                val test = code.getOrNull(find + 2)
                val searched = code[find].igArgRegs()
                if (code[find].igMethodRef()?.toString() != findViewSig || searched.size != 2) return null
                if (res?.opcode != Opcode.MOVE_RESULT_OBJECT || test?.opcode != Opcode.IF_EQZ) return null
                if ((test as OneRegisterInstruction).registerA != (res as OneRegisterInstruction).registerA) return null
                val inf = (find + 3..minOf(code.lastIndex, find + 6)).firstOrNull { idx ->
                    val r = code[idx].igMethodRef()
                    (code[idx].opcode == Opcode.INVOKE_STATIC || code[idx].opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        r != null && (r.returnType == "Landroid/view/View;" || r.returnType == "Landroid/view/ViewStub;") &&
                        r.parameterTypes.map(Any::toString) == listOf("Landroid/view/View;", "I")
                } ?: return null
                if (code[inf].igArgRegs() != searched || (find + 3 until inf).any { j -> searched.any { it in code[j].igWrittenRegs() } }) {
                    return null
                }
                return inf
            }
            val finds = code.indices.filter { inflateAt(it) != null }
            val plain = finds.filter { f ->
                val inf = inflateAt(f) ?: return@filter false
                code.getOrNull(inf + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT && code.getOrNull(inf + 2)?.opcode == Opcode.IPUT_OBJECT
            }
            val chosen = (plain.ifEmpty { finds }).singleOrNull()
            if (chosen != null && (chosen + 2) !in mutFm.igJumpTargets()) {
                val reg = (code[chosen + 1] as OneRegisterInstruction).registerA
                mutFm.addInstructions(
                    chosen + 2,
                    """
                        invoke-static/range { v$reg .. v$reg }, $NETWORK_FEED_CLASS->filterMetaAiFollowUpView(Landroid/view/View;)Landroid/view/View;
                        move-result-object v$reg
                    """.trimIndent(),
                )
            }
        }
    }
}

// ── 36. Hide AI-Labeled Content ──────────────────────────────────────────────

@Suppress("unused")
val hideAiLabeledContentPatch = bytecodePatch(
    name = "Hide AI-labeled content",
    description = "Filters posts and Reels carrying AI-generated provenance labels at parse time. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_AI_LABELED_CONTENT)
        ensureFeedItemJsonFilterHook()
        ensureParsedFeedItemFilterHook()
        ensureReelsPageFilterHook()
        ensurePaidPartnershipAndAiBridges()
    }
}

// ── 37. Hide "Made with Edits" & Instagram Plus Promos ───────────────────────

@Suppress("unused")
val hideMadeWithEditsPatch = bytecodePatch(
    name = "Hide Edits badges and Plus promos",
    description = "Suppresses Made with Edits attribution promotions and Instagram Plus / Meta Verified upsells. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_MADE_WITH_EDITS)
        ensureQuickPromotionFilterHook()

        // Strip BASEL_* ("Made with Edits") attribution enums from MediaHeaderUiState label list in <init>
        val baselEnums = HashSet<String>()
        classDefForEach { cls ->
            if (cls.superclass == "Ljava/lang/Enum;" && cls.methods.any { it.igLoadsString("BASEL_ATTRIBUTION") }) {
                baselEnums.add(cls.type)
            }
        }
        val headerMethod = Fingerprint(
            strings = listOf("null cannot be cast to non-null type instagram.features.feed.ui.rows.mediaheader.domain.uicontract.MediaHeaderUiState"),
        ).methodOrNull
        if (headerMethod != null && baselEnums.isNotEmpty()) {
            val code = headerMethod.instructions.toList()
            val listField = code.indices.firstNotNullOfOrNull { i ->
                if (code[i].opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
                val f = code[i].igFieldRef() ?: return@firstNotNullOfOrNull null
                if (f.type != "Ljava/util/List;") return@firstNotNullOfOrNull null
                val hasCast = (i + 1 until minOf(i + 28, code.size)).any { j ->
                    code[j].opcode == Opcode.CHECK_CAST &&
                        ((code[j] as? ReferenceInstruction)?.reference as? TypeReference)?.type in baselEnums
                }
                if (hasCast) f else null
            }
            if (listField != null) {
                mutableClassDefByOrNull(listField.definingClass)?.methods?.filter { it.name == "<init>" }?.forEach { ctor ->
                    val cInsns = ctor.implementation?.instructions?.toList() ?: return@forEach
                    val puts = cInsns.indices.filter {
                        cInsns[it].opcode == Opcode.IPUT_OBJECT && cInsns[it].igFieldRef()?.toString() == listField.toString()
                    }
                    for (idx in puts.reversed()) {
                        val valReg = (cInsns[idx] as TwoRegisterInstruction).registerA
                        val isSafeList = cInsns.igIsTypedNonConstAt(ctor, idx, valReg, "Ljava/util/List;")
                        val notReadAfter = (idx + 1 until cInsns.size).none { valReg in cInsns[it].igReadRegs() }
                        if (valReg < 256 && (isSafeList || notReadAfter)) {
                            ctor.igAddInstructionsAtControlFlowLabel(
                                idx,
                                """
                                    invoke-static/range { v$valReg .. v$valReg }, $NETWORK_FEED_CLASS->filterEditsHeaderLabels(Ljava/util/List;)Ljava/util/List;
                                    move-result-object v$valReg
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── 38. Skip Ad-Data & Tracking Consent Reminders ────────────────────────────

@Suppress("unused")
val hideAdDataRemindersPatch = bytecodePatch(
    name = "Skip ad-data consent reminders",
    description = "Suppresses recurring ad-preferences and tracking personalization nag prompts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_AD_DATA_REMINDERS)
        ensureQuickPromotionFilterHook()
    }
}

// ── 39. Hide Shopping Tags & Promotional Banners ─────────────────────────────

@Suppress("unused")
val hideShoppingAndPromosPatch = bytecodePatch(
    name = "Hide shopping tags and promos",
    description = "Hides shopping recommendation units, product overlays, and promotional megaphones. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_SHOPPING_AND_PROMOS)
        ensureFeedItemJsonFilterHook()
        ensureQuickPromotionFilterHook()
        ensureTigonNetworkBlockedHook()
    }
}

// ── 40. Hide Turn-On-Notifications Prompts ───────────────────────────────────

@Suppress("unused")
val hideNotificationPromptsPatch = bytecodePatch(
    name = "Hide turn-on-notifications prompts",
    description = "Suppresses notification opt-in nag promotions structurally across locales without affecting real notifications. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_NOTIFICATION_PROMPTS)
        ensureQuickPromotionFilterHook()
    }
}
