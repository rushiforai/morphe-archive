package org.ungoogled.patches.maps.search.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.ungoogled.patches.maps.ui.SHAPES
import org.ungoogled.patches.maps.ui.activityContextHookPatch
import org.ungoogled.patches.maps.ui.markPatched
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import org.ungoogled.patches.shared.addInstructionsAtLabel

/** org.ungoogled.ui.HideAds: runtime proto & view-tree filter for sponsored rows. */
private const val HIDE_ADS_EXT = "Lorg/ungoogled/ui/HideAds;"

/** Sponsored-pin request builder. */
private object PromotedPinAdsRequestFingerprint : Fingerprint(
    name = "b",
    returnType = "V",
    parameters = listOf("Lcdsx;", "Lcjlj;", "Z"),
)

/**
 * Navigation's promoted-pin label controller: draws the promoted pins Maps gets with the route while
 * navigating. The class is the only one with this trace label.
 */
private object NavigationAdsLabelControllerFingerprint : Fingerprint(
    filters = listOf(string("NavigationAdsLabelController.onNavigationUiStateChanged")),
)

internal val hideAdsPatch = bytecodePatch(
    description = "Hides promoted map pins -- on the map, in search results and along a route, in directions and navigation -- " +
        "and \"Sponsored\" rows in search results and search suggestions.",
) {
    compatibleWith(COMPATIBILITY_MAPS)

    // Every edit below reads Shapes.HIDE_ADS, so the Customization screen's
    // "Hide sponsored content" switch can turn all of them off again; the
    // extension has to be merged in for that field to exist at all.
    dependsOn(sharedExtensionPatch, activityContextHookPatch)

    execute {
        markPatched("hideAdsPatched")

        /** At method entry v0 is a free local in all guarded methods. */
        fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.leaveEarlyWhenHidingAds(leave: String) {
            addInstructionsWithLabels(
                0,
                """
                    sget-boolean v0, $SHAPES->HIDE_ADS:Z
                    if-eqz v0, :ads_on
                    $leave
                """,
                ExternalLabel("ads_on", implementation!!.instructions.first()),
            )
        }

        // Capture SearchResult's pristine rowsField metadata from ap() BEFORE we prepend leaveEarlyWhenHidingAds().
        val resultClass = mutableClassDefBy(AdsListBuilderFingerprint.classDef.type)
        val adsListMethod = AdsListBuilderFingerprint.method
        val pristineAdsListCode = adsListMethod.implementation!!.instructions.toList()
        val rowsField = run {
            val next = pristineAdsListCode.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { r ->
                    r.definingClass == "Ljava/util/Iterator;" && r.name == "next"
                } == true
            }
            if (next < 0) null
            else (next downTo 0).firstNotNullOfOrNull { i ->
                ((pristineAdsListCode[i] as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                    pristineAdsListCode[i].opcode == Opcode.IGET_OBJECT &&
                        it.definingClass == adsListMethod.parameterTypes[0].toString()
                }
            }
        }

        // Promoted map pins: never request them. Their impression beacons
        // (www.google.com/adview) are fired by the native engine when a pin is
        // drawn, so not requesting the pins also stops those.
        PromotedPinAdsRequestFingerprint.method.leaveEarlyWhenHidingAds("return-void")

        // Promoted pins along a route (issue #64).
        run {
            val navigation = mutableClassDefBy(NavigationAdsLabelControllerFingerprint.method.definingClass)
            fun factoryCall(m: Method) = m.implementation?.instructions
                ?.filter { it.opcode == Opcode.INVOKE_STATIC }
                ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                ?.firstOrNull { r ->
                    m.parameterTypes.size == 1 && r.parameterTypes.size == 5 &&
                        r.parameterTypes[0].toString() == m.parameterTypes[0].toString() &&
                        r.parameterTypes[1].toString() == "I" && r.parameterTypes[2].toString() == "Z"
                }
            val navDrawer = navigation.methods.singleOrNull { it.returnType == "V" && factoryCall(it) != null }
                ?: throw PatchException("navigation's promoted-pin drawer not found")
            val factory = factoryCall(navDrawer)!!
            val listType = navDrawer.parameterTypes[0].toString()
            val drawers = mutableListOf<Pair<String, String>>()
            classDefForEach { c ->
                for (m in c.methods) {
                    if (m.returnType != "V" || m.parameterTypes.map { it.toString() } != listOf(listType)) continue
                    val call = factoryCall(m) ?: continue
                    if (call.definingClass == factory.definingClass && call.name == factory.name) drawers += c.type to m.name
                }
            }
            if (drawers.size != 2) throw PatchException("expected the directions and navigation promoted-pin drawers, found $drawers")
            for ((owner, name) in drawers) {
                val drawer = mutableClassDefBy(owner).methods.single {
                    it.name == name && it.returnType == "V" && it.parameterTypes.map { t -> t.toString() } == listOf(listType)
                }
                if (drawer.implementation!!.registerCount - 2 < 1) throw PatchException("$owner.$name has no free register")
                drawer.leaveEarlyWhenHidingAds("return-void")
            }
        }

        // Promoted pins in search results (issue #71).
        SearchAdPinsDrawerFingerprint.method.leaveEarlyWhenHidingAds("return-void")
        AdPinCalloutFingerprint.method.leaveEarlyWhenHidingAds("sget-object v0, Lbwml;->a:Lbwml;\nreturn-object v0")

        // Sponsored-pin placemark objects: return null instead of building one.
        AdPlacemarkFactoryFingerprint.method.leaveEarlyWhenHidingAds("const/4 v0, 0x0\nreturn-object v0")

        // Sponsored placemarks list, built from a search response: never build it.
        adsListMethod.leaveEarlyWhenHidingAds(
            "sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;\nreturn-object v0",
        )

        // Whether to ALSO merge the response's sponsored placemarks in: force the "don't" path.
        SponsoredPlacemarksGateFingerprint.let { fp ->
            val ifEqzIndex = fp.instructionMatches.last().index
            val skipTo = (fp.method.getInstruction(ifEqzIndex) as BuilderInstruction21t).target
            val skipInstruction = skipTo.location.instruction
                ?: throw PatchException("aj()'s awcl-null branch target has no instruction")
            fp.method.addInstructionsWithLabels(
                ifEqzIndex,
                """
                    sget-boolean v12, $SHAPES->HIDE_ADS:Z
                    if-nez v12, :ua_skip
                """,
                ExternalLabel("ua_skip", skipInstruction),
            )
        }

        // Unified results list: skip chaq.c == 5, ad-tagged chaq protos, and places where place.isAd() is true.
        val loopHead = UnifiedListLoopHeadFingerprint.instructionMatches
        val loopHeadInstruction = UnifiedListLoopHeadFingerprint.method.implementation!!.instructions[loopHead.first().index]
        val gate1InsertAt = loopHead.last().index + 1
        val gate1Continue = UnifiedListLoopHeadFingerprint.method.implementation!!.instructions[gate1InsertAt]

        val fallback = FallbackPlacemarkFingerprint.instructionMatches
        val gate2InsertAt = fallback.last().index + 1
        val gate2Continue = FallbackPlacemarkFingerprint.method.implementation!!.instructions[gate2InsertAt]

        FallbackPlacemarkFingerprint.method.addInstructionsWithLabels(
            gate2InsertAt,
            """
                sget-boolean v5, $SHAPES->HIDE_ADS:Z
                if-eqz v5, :carry_on
                invoke-virtual {v2}, Loku;->cx()Z
                move-result v5
                if-nez v5, :ua_loop_head
            """,
            ExternalLabel("ua_loop_head", loopHeadInstruction),
            ExternalLabel("carry_on", gate2Continue),
        )

        UnifiedListLoopHeadFingerprint.method.addInstructionsWithLabels(
            gate1InsertAt,
            """
                sget-boolean v5, $SHAPES->HIDE_ADS:Z
                if-eqz v5, :carry_on
                iget v5, v2, Lchaq;->c:I
                add-int/lit8 v5, v5, -0x${AD_CASE.toString(16)}
                if-eqz v5, :ua_loop_head
                invoke-static {v2}, $HIDE_ADS_EXT->isSponsoredRow(Ljava/lang/Object;)Z
                move-result v5
                if-nez v5, :ua_loop_head
            """,
            ExternalLabel("ua_loop_head", loopHeadInstruction),
            ExternalLabel("carry_on", gate1Continue),
        )

        // Sponsored search-results ROW in legacy adapter (auwk.v): skip chaq.c == 5 and ad-tagged protos.
        val guardIfEqzIndex = SponsoredRowInsertGuardFingerprint.instructionMatches.first().index
        val skipTarget = (SponsoredRowInsertGuardFingerprint.method
            .getInstruction(guardIfEqzIndex) as BuilderInstruction21t).target
        val skipInstruction = skipTarget.location.instruction
            ?: throw PatchException("auwk.v()'s null-row branch target has no instruction")

        SponsoredRowHandoffFingerprint.let { fp ->
            val insertAt = fp.instructionMatches.last().index + 1
            val rowOn = fp.method.implementation!!.instructions[insertAt]
            fp.method.addInstructionsWithLabels(
                insertAt,
                """
                    sget-boolean v15, $SHAPES->HIDE_ADS:Z
                    if-eqz v15, :row_on
                    iget v15, v12, Lchaq;->c:I
                    add-int/lit8 v15, v15, -0x${AD_CASE.toString(16)}
                    if-eqz v15, :ua_skip_row
                    invoke-static {v12}, $HIDE_ADS_EXT->isSponsoredRow(Ljava/lang/Object;)Z
                    move-result v15
                    if-nez v15, :ua_skip_row
                """,
                ExternalLabel("ua_skip_row", skipInstruction),
                ExternalLabel("row_on", rowOn),
            )
        }

        // SearchResult's kept rows getter (backported from upstream b61e1f8f + enhanced):
        // Ensures EVERY consumer of SearchResult's rows list (including category/restaurant search cards,
        // Elements/Litho renderers, filter views, and map-list sync) drops chaq.c == 5 rows, ad placemarks,
        // and any ad-tagged Elements/proto rows.
        if (rowsField != null) {
            val listTypes = setOf("Ljava/util/List;", "Lcom/google/common/collect/ImmutableList;")
            val keptFields = resultClass.methods.flatMap { m ->
                val code = m.implementation?.instructions?.toList() ?: return@flatMap emptyList()
                code.indices.filter { i ->
                    code[i].opcode == Opcode.IGET_OBJECT && ((code[i] as ReferenceInstruction).reference as FieldReference).let {
                        it.definingClass == rowsField.definingClass && it.name == rowsField.name
                    }
                }.mapNotNull { i ->
                    (i + 1 until minOf(code.size, i + 30)).firstNotNullOfOrNull { j ->
                        ((code[j] as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                            code[j].opcode == Opcode.IPUT_OBJECT &&
                                it.definingClass == resultClass.type &&
                                it.type in listTypes
                        }
                    }
                }
            }.distinctBy { it.name }

            if (keptFields.isNotEmpty()) {
                val keptNames = keptFields.map { it.name }.toSet()
                val getters = resultClass.methods.filter { m ->
                    m.name != "uaDropAds" && m.name != "uaDropAdsImmutable" &&
                        m.parameterTypes.isEmpty() && m.returnType in listTypes &&
                        m.implementation?.instructions?.any { insn ->
                            insn.opcode == Opcode.IGET_OBJECT &&
                                ((insn as ReferenceInstruction).reference as FieldReference).let {
                                    it.definingClass == resultClass.type && it.name in keptNames
                                }
                        } == true
                }

                if (getters.isNotEmpty()) {
                    fun addDropHelper(name: String, paramType: String, retType: String) {
                        if (resultClass.methods.any { it.name == name }) return
                        resultClass.methods.add(
                            ImmutableMethod(
                                resultClass.type,
                                name,
                                listOf(ImmutableMethodParameter(paramType, null, null)),
                                retType,
                                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                                null,
                                null,
                                MutableMethodImplementation(6),
                            ).toMutable().apply {
                                addInstructions(
                                    0,
                                    """
                                        sget-boolean v0, $SHAPES->HIDE_ADS:Z
                                        if-eqz v0, :keep
                                        if-eqz p0, :keep
                                        new-instance v1, Ljava/util/ArrayList;
                                        invoke-direct { v1 }, Ljava/util/ArrayList;-><init>()V
                                        invoke-interface { p0 }, Ljava/util/List;->iterator()Ljava/util/Iterator;
                                        move-result-object v2
                                        :loop
                                        invoke-interface { v2 }, Ljava/util/Iterator;->hasNext()Z
                                        move-result v0
                                        if-eqz v0, :done
                                        invoke-interface { v2 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                                        move-result-object v3
                                        instance-of v0, v3, Lchaq;
                                        if-eqz v0, :check_place
                                        move-object v4, v3
                                        check-cast v4, Lchaq;
                                        iget v0, v4, Lchaq;->c:I
                                        const/4 v4, 0x$AD_CASE
                                        if-eq v0, v4, :loop
                                        invoke-static { v3 }, $HIDE_ADS_EXT->isSponsoredRow(Ljava/lang/Object;)Z
                                        move-result v0
                                        if-nez v0, :loop
                                        goto :add
                                        :check_place
                                        instance-of v0, v3, Loku;
                                        if-eqz v0, :add
                                        move-object v4, v3
                                        check-cast v4, Loku;
                                        invoke-virtual { v4 }, Loku;->cx()Z
                                        move-result v0
                                        if-nez v0, :loop
                                        :add
                                        invoke-interface { v1, v3 }, Ljava/util/List;->add(Ljava/lang/Object;)Z
                                        goto :loop
                                        :done
                                        invoke-static { v1 }, Lcom/google/common/collect/ImmutableList;->copyOf(Ljava/util/Collection;)Lcom/google/common/collect/ImmutableList;
                                        move-result-object v1
                                        return-object v1
                                        :keep
                                        return-object p0
                                    """,
                                )
                            },
                        )
                    }

                    for (getter in getters) {
                        val isImm = getter.returnType == "Lcom/google/common/collect/ImmutableList;"
                        val helperName = if (isImm) "uaDropAdsImmutable" else "uaDropAds"
                        val helperType = if (isImm) "Lcom/google/common/collect/ImmutableList;" else "Ljava/util/List;"
                        addDropHelper(helperName, helperType, helperType)

                        val returns = getter.implementation!!.instructions.withIndex()
                            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                            .map { it.index }
                        for (r in returns.reversed()) {
                            val reg = (getter.implementation!!.instructions[r] as OneRegisterInstruction).registerA
                            getter.addInstructionsAtLabel(
                                r,
                                """
                                    invoke-static/range { v$reg .. v$reg }, ${resultClass.type}->$helperName($helperType)$helperType
                                    move-result-object v$reg
                                """,
                            )
                        }
                    }
                }
            }
        }

        // "Sponsored" rows in the search suggestions, the list under the search box while typing (backported
        // from upstream df37a6ff, issue #230). The list is built in one method (the one that also words Ask
        // Maps' "Try Ask Maps" row), which leaves a suggestion of the ad kind out unless a server flag allows
        // ads there: `if (kind == AD && !flags.ads) skip`. That flag goes through HIDE_ADS so the ad is left
        // out cleanly while typing queries such as "restaurant".
        run {
            if (!hasResourceId(ResourceType.STRING, "ASK_MAPS_SUGGESTION_PREFIX")) return@run
            if (!hasResourceId(ResourceType.STRING, "ABOUT_THIS_AD_CONTENT_DESCRIPTION")) return@run
            val prefix = resourceId(ResourceType.STRING, "ASK_MAPS_SUGGESTION_PREFIX").toLong()
            val builders = mutableListOf<Pair<String, Method>>()
            classDefForEach { c ->
                if (c.type.startsWith("Lorg/ungoogled/")) return@classDefForEach
                for (m in c.methods) {
                    val code = m.implementation?.instructions ?: continue
                    if (code.any { (it as? NarrowLiteralInstruction)?.narrowLiteral?.toLong() == prefix } &&
                        code.any {
                            it.opcode == Opcode.IPUT_OBJECT &&
                                ((it as ReferenceInstruction).reference as FieldReference).type == "Lcom/google/common/collect/ImmutableList;"
                        }
                    ) builders += c.type to m
                }
            }
            val (owner, found) = builders.singleOrNull() ?: return@run
            val builder = mutableClassDefBy(owner).methods.single {
                it.name == found.name && it.returnType == found.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
            }
            val code = builder.implementation!!.instructions
            val sites = code.indices.filter { i ->
                code[i].opcode == Opcode.IGET_BOOLEAN && code.getOrNull(i + 1)?.opcode == Opcode.IF_EQZ &&
                    (code[i + 1] as OneRegisterInstruction).registerA == (code[i] as TwoRegisterInstruction).registerA &&
                    (maxOf(1, i - 8) until i).any { j ->
                        code[j].opcode == Opcode.IF_NE &&
                            (code[j - 1].opcode == Opcode.CONST_16 || code[j - 1].opcode == Opcode.CONST_4)
                    }
            }
            val at = sites.singleOrNull() ?: return@run
            val compare = (maxOf(1, at - 8) until at).last { j ->
                code[j].opcode == Opcode.IF_NE &&
                    (code[j - 1].opcode == Opcode.CONST_16 || code[j - 1].opcode == Opcode.CONST_4)
            }
            val kind = (code[compare - 1] as NarrowLiteralInstruction).narrowLiteral
            val about = resourceId(ResourceType.STRING, "ABOUT_THIS_AD_CONTENT_DESCRIPTION").toLong()
            val aboutTypes = mutableSetOf<String>()
            classDefForEach { c ->
                if (c.methods.any { m ->
                        m.implementation?.instructions?.any {
                            (it as? NarrowLiteralInstruction)?.narrowLiteral?.toLong() == about
                        } == true
                    }
                ) aboutTypes += c.type
            }
            val rows = code.filter { it.opcode == Opcode.INSTANCE_OF }
                .map { ((it as ReferenceInstruction).reference as TypeReference).type }
                .distinct()
            val confirmed = rows.any { row ->
                val rowClass = classDefByOrNull(row) ?: return@any false
                rowClass.methods.filter { it.returnType in aboutTypes && it.parameterTypes.isEmpty() }.any { getter ->
                    getter.implementation?.instructions
                        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                        ?.filter { it.definingClass == row && it.returnType == "Z" }
                        ?.any { test ->
                            rowClass.methods.firstOrNull {
                                it.name == test.name &&
                                    it.parameterTypes.map(CharSequence::toString) == test.parameterTypes.map(CharSequence::toString)
                            }?.implementation?.instructions?.any {
                                (it as? NarrowLiteralInstruction)?.narrowLiteral == kind
                            } == true
                        } == true
                }
            }
            if (!confirmed) return@run
            if (code[at + 1].location.labels.isNotEmpty()) return@run
            val flag = (code[at] as TwoRegisterInstruction).registerA
            builder.addInstructionsWithLabels(
                at + 1,
                """
                    if-eqz v$flag, :suggestion_ads_off
                    sget-boolean v$flag, $SHAPES->HIDE_ADS:Z
                    xor-int/lit8 v$flag, v$flag, 0x1
                """,
                ExternalLabel("suggestion_ads_off", code[at + 1]),
            )
        }
    }
}
