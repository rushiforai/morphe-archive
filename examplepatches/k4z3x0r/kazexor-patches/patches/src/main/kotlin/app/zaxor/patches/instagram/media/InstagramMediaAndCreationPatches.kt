// patches/src/main/kotlin/app/zaxor/patches/instagram/media/InstagramMediaAndCreationPatches.kt
// Kotlin / Morphe Patcher 2.7 / 9 Media Download, Instants & Creation patches for Instagram X0R

package app.zaxor.patches.instagram.media

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_MEDIA
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.FRAGMENT_ACTIVITY
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_OPTION
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.IG_MEDIA_EXT
import app.zaxor.patches.instagram.shared.IG_REEL_ITEM
import app.zaxor.patches.instagram.shared.ensureBitmapCompressBridge
import app.zaxor.patches.instagram.shared.ensureMediaBridges
import app.zaxor.patches.instagram.shared.ensureStoryItemMediaBridge
import app.zaxor.patches.instagram.shared.ensureUserBridges
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igBranchTarget
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igFindFreeLocalsAt
import app.zaxor.patches.instagram.shared.igHookReturnedObject
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igPandoGetter
import app.zaxor.patches.instagram.shared.igParamPReg
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igParamWordCount
import app.zaxor.patches.instagram.shared.igRedexOriginalName
import app.zaxor.patches.instagram.shared.igRegisterList
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.igWrittenRegs
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.threads.util.ControlFlow
import app.zaxor.patches.threads.util.RegisterLiveness
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// ── 77. HD Media Downloader (Feed, Carousels, Reels, Stories — Zero Watermark) ──

@Suppress("unused")
val downloadMediaHdPatch = bytecodePatch(
    name = "Download Posts, Reels, and Stories HD",
    description = "Adds native watermark-free Download actions across posts, carousels, Reels, and Stories backed by non-root MediaStore saving to Pictures/Instagram X0R & Movies/Instagram X0R. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DOWNLOAD_MEDIA_HD)

        // 1) Populate real Pando bytecode bridges (Media video_versions, image_versions2, carousel_media, User)
        ensureMediaBridges()
        ensureUserBridges()
        val reelItemMediaField = ensureStoryItemMediaBridge()

        val downloadConstRef = "$MEDIA_OPTION->DOWNLOAD:$MEDIA_OPTION"
        val staticCallOps = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
        val gotoOps = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
        val branchOps = setOf(
            Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
            Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
        )
        val zeroLoadOps = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)
        val payloadReadOps = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)
        fun Instruction.isJump(): Boolean = this is OffsetInstruction && opcode !in payloadReadOps
        fun MethodReference.matchesMethod(m: com.android.tools.smali.dexlib2.iface.Method): Boolean =
            definingClass == m.definingClass && name == m.name && returnType == m.returnType &&
                parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
        fun Instruction.callsMethod(m: com.android.tools.smali.dexlib2.iface.Method): Boolean =
            igMethodRef()?.matchesMethod(m) == true
        fun lookupMethod(ref: MethodReference): com.android.tools.smali.dexlib2.iface.Method? =
            classDefByOrNull(ref.definingClass)?.methods?.firstOrNull { ref.matchesMethod(it) }
        fun Instruction.readsLabelRes(): Boolean {
            val ref = igMethodRef() ?: return false
            if (ref.toString() == "Landroid/content/res/Resources;->getString(I)Ljava/lang/String;") return true
            if (opcode !in staticCallOps || ref.returnType != "Ljava/lang/String;" ||
                ref.parameterTypes.map(Any::toString) != listOf("Landroid/content/res/Resources;", "I")
            ) return false
            val body = lookupMethod(ref) ?: return false
            val code = body.implementation?.instructions?.filter { it.opcode != Opcode.NOP }.orEmpty()
            return AccessFlags.STATIC.isSet(body.accessFlags) &&
                code.any { it.igMethodRef()?.toString() == "Landroid/content/res/Resources;->getString(I)Ljava/lang/String;" }
        }

        // 2) Locate Reels/Feed download eligibility check ("clips/item/check_third_party_downloads_eligibility/")
        var eligMethod: com.android.tools.smali.dexlib2.iface.Method? = null
        classDefForEach { cls ->
            if (eligMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!m.igLoadsString("clips/item/check_third_party_downloads_eligibility/")) continue
                val checkRef = m.implementation?.instructions?.mapNotNull { it.igMethodRef() }?.firstOrNull { r ->
                    r.definingClass == cls.type && r.returnType == "Z" && r.parameterTypes.size == 2 &&
                        USER_SESSION in r.parameterTypes.map(Any::toString)
                }
                if (checkRef != null) {
                    eligMethod = cls.methods.singleOrNull { checkRef.matchesMethod(it) }
                    break
                }
            }
        }
        eligMethod?.let { found ->
            val mut = mutableClassDefBy(found.definingClass).methods.single {
                it.name == found.name && it.returnType == found.returnType &&
                    it.parameterTypes.map(Any::toString) == found.parameterTypes.map(Any::toString)
            }
            val code = mut.instructions.toList()
            for (idx in code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed()) {
                val reg = (code[idx] as OneRegisterInstruction).registerA
                mut.replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $MEDIA_CLASS->shouldAllowClipsDownload(Z)Z")
                mut.addInstructions(idx + 1, "move-result v$reg\nreturn v$reg")
            }
        }

        // 3) Allow DOWNLOAD option through non-owner short feed menu whitelist
        Fingerprint(
            returnType = "Ljava/util/List;",
            parameters = listOf("Z"),
            custom = { m, _ ->
                val names = m.implementation?.instructions
                    ?.mapNotNull { it.igFieldRef()?.takeIf { f -> f.type == MEDIA_OPTION }?.name }
                    .orEmpty()
                AccessFlags.STATIC.isSet(m.accessFlags) && "REPORT" in names && "HIDE_OPTIONS" in names && "SEE_MORE" in names
            },
        ).methodOrNull?.igHookReturnedObject("$MEDIA_CLASS->allowInMenu(Ljava/util/List;)Ljava/util/List;")

        // 4) Feed post overflow click handler, active carousel index & non-owner Download row (MediaOptionsOverflowHelper)
        val feedClickMatch = Fingerprint(
            returnType = "V",
            parameters = listOf(MEDIA_OPTION),
            custom = { m, cls ->
                !AccessFlags.STATIC.isSet(m.accessFlags) && cls.igRedexOriginalName() == "MediaOptionsOverflowHelper"
            },
        ).matchOrNull()
        if (feedClickMatch != null) {
            val helper = feedClickMatch.classDef
            val helperType = helper.type
            val actField = helper.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == FRAGMENT_ACTIVITY }
            val mediaGetter = helper.methods.filter { gm ->
                AccessFlags.STATIC.isSet(gm.accessFlags) && gm.returnType == MEDIA_CLASS_IG &&
                    gm.parameterTypes.map(Any::toString) == listOf(helperType) &&
                    gm.implementation?.instructions?.any { it.igFieldRef()?.definingClass == helperType } == true
            }.singleOrNull() ?: helper.methods.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == MEDIA_CLASS_IG &&
                    it.parameterTypes.map(Any::toString) == listOf(helperType)
            }

            // 4a) Discover active carousel index field via MediaExtKt(Media, I) -> Media calling carousel_media getter
            val carouselGetter = igPandoGetter(MEDIA_CLASS_IG, "carousel_media", "Ljava/util/List;")
            val mediaExtLookup = if (carouselGetter != null) {
                classDefByOrNull(IG_MEDIA_EXT)?.methods?.singleOrNull { m ->
                    AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == MEDIA_CLASS_IG &&
                        m.parameterTypes.map(Any::toString) == listOf(MEDIA_CLASS_IG, "I") &&
                        m.implementation?.instructions?.any { it.callsMethod(carouselGetter) } == true
                }
            } else null

            var menuStateField: FieldReference? = null
            var carouselIndexField: FieldReference? = null
            if (mediaExtLookup != null) {
                val pageFieldCounts = LinkedHashMap<String, Pair<FieldReference, Int>>()
                classDefForEach { cls ->
                    if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                    for (m in cls.methods) {
                        val code = m.implementation?.instructions?.toList() ?: continue
                        for (at in code.indices) {
                            val ref = code[at].igMethodRef() ?: continue
                            if (code[at].opcode !in staticCallOps || !ref.matchesMethod(mediaExtLookup)) continue
                            val idxReg = code[at].igArgRegs().getOrNull(1) ?: continue
                            val read = (at - 1 downTo maxOf(0, at - 4)).firstOrNull { idxReg in code[it].igWrittenRegs() }
                                ?.let { code[it].takeIf { ins -> ins.opcode == Opcode.IGET }?.igFieldRef() } ?: continue
                            if (read.type == "I" && helper.fields.count { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == read.definingClass } == 1) {
                                val k = read.toString()
                                pageFieldCounts[k] = read to ((pageFieldCounts[k]?.second ?: 0) + 1)
                            }
                        }
                    }
                }
                val ranked = pageFieldCounts.values.sortedByDescending { it.second }
                val top = ranked.firstOrNull()
                val second = ranked.getOrNull(1)
                if (top != null && (second == null || top.second >= 2 * second.second)) {
                    carouselIndexField = top.first
                    menuStateField = helper.fields.singleOrNull {
                        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == carouselIndexField.definingClass
                    }
                }
            }

            if (mediaGetter != null && igMakeMethodPublic(mediaGetter)) {
                igMakeClassPublic(helperType)
                igRewriteStaticStub(
                    MEDIA_CLASS, "feedMenuMedia", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", 1,
                    """
                        instance-of v0, p0, $helperType
                        if-eqz v0, :null_ret
                        check-cast p0, $helperType
                        invoke-static { p0 }, $mediaGetter
                        move-result-object v0
                        return-object v0
                        :null_ret
                        const/4 v0, 0x0
                        return-object v0
                    """,
                )
            }
            if (menuStateField != null && carouselIndexField != null) {
                igMakeClassPublic(helperType)
                igMakeFieldPublic(menuStateField)
                igMakeFieldPublic(carouselIndexField)
                igRewriteStaticStub(
                    MEDIA_CLASS, "feedMenuItemState", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", 1,
                    """
                        instance-of v0, p0, $helperType
                        if-eqz v0, :null_ret
                        check-cast p0, $helperType
                        iget-object v0, p0, $menuStateField
                        return-object v0
                        :null_ret
                        const/4 v0, 0x0
                        return-object v0
                    """,
                )
                igRewriteStaticStub(
                    MEDIA_CLASS, "carouselIndexOfState", listOf("Ljava/lang/Object;"), "I", 1,
                    """
                        instance-of v0, p0, ${carouselIndexField.definingClass}
                        if-eqz v0, :neg_ret
                        check-cast p0, ${carouselIndexField.definingClass}
                        iget v0, p0, $carouselIndexField
                        return v0
                        :neg_ret
                        const/4 v0, -0x1
                        return v0
                    """,
                )
            }

            // 4b) Hook Feed click handler with live carousel state
            val m = feedClickMatch.method
            if (actField != null && mediaGetter != null && m.igLocalCount() >= 4) {
                val loadState = if (menuStateField != null) {
                    "iget-object v3, v0, $menuStateField"
                } else {
                    "const/4 v3, 0x0"
                }
                m.addInstructionsWithLabels(
                    0,
                    """
                        move-object/from16 v0, p1
                        invoke-static { v0 }, $MEDIA_CLASS->isOurs(Ljava/lang/Object;)Z
                        move-result v1
                        if-eqz v1, :ig_orig_feed_click
                        move-object/from16 v0, p0
                        iget-object v1, v0, $actField
                        invoke-static { v0 }, $mediaGetter
                        move-result-object v2
                        $loadState
                        move-object/from16 v0, p1
                        invoke-static { v0, v1, v2, v3 }, $MEDIA_CLASS->feedClickWithState(Ljava/lang/Object;Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;)V
                        return-void
                    """.trimIndent(),
                    ExternalLabel("ig_orig_feed_click", m.getInstruction(0)),
                )
            }

            // 4c) Non-owner Feed menu Download row injection (MediaOptionsOverflowHelper builder)
            if (eligMethod != null && mediaGetter != null) {
                val helperFieldTypes = helper.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.mapTo(HashSet()) { it.type }
                val feedBuilders = ArrayList<com.android.tools.smali.dexlib2.iface.Method>()
                classDefForEach { cls ->
                    if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                    for (bm in cls.methods) {
                        val code = bm.implementation?.instructions?.toList() ?: continue
                        val loadsDl = code.any { it.opcode == Opcode.SGET_OBJECT && it.igFieldRef()?.toString() == downloadConstRef }
                        if (!loadsDl) continue
                        val callsCheck = code.any { it.callsMethod(eligMethod!!) }
                        if (!callsCheck) continue
                        val addsStateRow = code.any { ins ->
                            val r = ins.igMethodRef() ?: return@any false
                            val pt = r.parameterTypes.map(Any::toString)
                            ins.opcode in staticCallOps && r.returnType == "V" && r.definingClass in helperFieldTypes &&
                                r.definingClass in pt && MEDIA_OPTION in pt &&
                                "Ljava/lang/CharSequence;" in pt && "Ljava/util/ArrayList;" in pt
                        }
                        if (addsStateRow) feedBuilders += bm
                    }
                }
                val builder = feedBuilders.singleOrNull()
                if (builder != null) {
                    val mutBuilder = mutableClassDefBy(builder.definingClass).methods.single {
                        it.name == builder.name && it.returnType == builder.returnType &&
                            it.parameterTypes.map(Any::toString) == builder.parameterTypes.map(Any::toString)
                    }
                    val code = mutBuilder.instructions.toList()
                    val rowIdx = code.indices.singleOrNull { code[it].opcode == Opcode.SGET_OBJECT && code[it].igFieldRef()?.toString() == downloadConstRef }
                    val checkIdx = code.indices.singleOrNull { code[it].callsMethod(eligMethod!!) }
                    val addIdx = if (rowIdx != null) {
                        (rowIdx + 1 until code.size).firstOrNull { idx ->
                            val r = code[idx].igMethodRef() ?: return@firstOrNull false
                            val pt = r.parameterTypes.map(Any::toString)
                            code[idx].opcode in staticCallOps && r.returnType == "V" &&
                                MEDIA_OPTION in pt && "Ljava/lang/CharSequence;" in pt &&
                                "Ljava/util/ArrayList;" in pt && r.definingClass in pt
                        }
                    } else null

                    if (rowIdx != null && checkIdx != null && addIdx != null) {
                        val adderRef = code[addIdx].igMethodRef()!!
                        val stateType = adderRef.definingClass
                        val adderParams = adderRef.parameterTypes.map(Any::toString)
                        val othersAt = if (code.getOrNull(addIdx + 1)?.opcode in gotoOps) {
                            addIdx + 2
                        } else {
                            val ownerSkip = (checkIdx - 1 downTo 0).firstOrNull { idx ->
                                code[idx].isJump() && code.igBranchTarget(idx) > addIdx
                            }
                            if (ownerSkip != null) code.igBranchTarget(ownerSkip) else -1
                        }
                        val block = rowIdx..addIdx
                        val kindField = block.mapNotNull { idx ->
                            code[idx].takeIf { it.opcode == Opcode.SGET_OBJECT }?.igFieldRef()
                        }.filter { it.type in adderParams && it.type != MEDIA_OPTION }.singleOrNull()
                        val ctxField = block.mapNotNull { idx ->
                            code[idx].takeIf { it.opcode == Opcode.IGET_OBJECT }?.igFieldRef()
                        }.filter { it.definingClass == stateType && it.type == "Landroid/content/Context;" }.singleOrNull()
                        val labelReadIdx = block.singleOrNull { code[it].readsLabelRes() }
                        val labelResId = if (labelReadIdx != null) {
                            val idReg = code[labelReadIdx].igArgRegs().getOrNull(1) ?: -1
                            (labelReadIdx - 1 downTo rowIdx).firstOrNull { idReg in code[it].igWrittenRegs() }
                                ?.let { code[it] as? NarrowLiteralInstruction }?.narrowLiteral
                        } else null
                        val useIdx = if (othersAt in code.indices) {
                            (othersAt until code.size).firstOrNull { idx ->
                                val pt = code[idx].igMethodRef()?.parameterTypes?.map(Any::toString) ?: return@firstOrNull false
                                code[idx].opcode in staticCallOps && stateType in pt && "Ljava/util/ArrayList;" in pt
                            }
                        } else null
                        val rowsReg = if (useIdx != null) {
                            val pt = code[useIdx].igMethodRef()!!.parameterTypes.map(Any::toString)
                            code[useIdx].igArgRegs().getOrNull(pt.indexOf("Ljava/util/ArrayList;")) ?: -1
                        } else -1
                        val rowsSafe = rowsReg in 0..15 && useIdx != null && (othersAt until useIdx).none { rowsReg in code[it].igWrittenRegs() }

                        // Locate lambda -> helper final field & lambda register
                        val isStaticBuilder = AccessFlags.STATIC.isSet(mutBuilder.accessFlags)
                        val lambdaType = if (isStaticBuilder) mutBuilder.parameterTypes.firstOrNull()?.toString() else mutBuilder.definingClass
                        val lambdaReg = mutBuilder.implementation!!.registerCount - mutBuilder.igParamWordCount()
                        val lambdaHelperField = code.indices.mapNotNull { idx ->
                            val prev = code.getOrNull(idx - 1) ?: return@mapNotNull null
                            val f = prev.igFieldRef() ?: return@mapNotNull null
                            if (code[idx].opcode == Opcode.CHECK_CAST &&
                                ((code[idx] as? ReferenceInstruction)?.reference as? TypeReference)?.type == helperType &&
                                prev.opcode == Opcode.IGET_OBJECT && f.definingClass == lambdaType &&
                                (prev as TwoRegisterInstruction).registerA == (code[idx] as OneRegisterInstruction).registerA
                            ) f else null
                        }.distinctBy { it.toString() }.singleOrNull()

                        val helperStateField = helper.fields.singleOrNull {
                            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == stateType
                        }

                        // Parse RowShape from adder body
                        val adderBody = lookupMethod(adderRef)?.implementation?.instructions?.toList()
                        val addCallIdx = adderBody?.indices?.firstOrNull { idx ->
                            (adderBody[idx].opcode == Opcode.INVOKE_VIRTUAL || adderBody[idx].opcode == Opcode.INVOKE_INTERFACE) &&
                                adderBody[idx].igMethodRef()?.let { it.name == "add" && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;") } == true
                        }
                        val rowRegInAdder = if (adderBody != null && addCallIdx != null) adderBody[addCallIdx].igArgRegs().getOrNull(1) else null
                        val madeIdx = if (adderBody != null && addCallIdx != null && rowRegInAdder != null) {
                            (addCallIdx - 1 downTo 0).firstOrNull { rowRegInAdder in adderBody[it].igWrittenRegs() }
                                ?.takeIf { adderBody[it].opcode == Opcode.NEW_INSTANCE }
                        } else null
                        val rowType = if (adderBody != null && madeIdx != null) {
                            ((adderBody[madeIdx] as? ReferenceInstruction)?.reference as? TypeReference)?.type
                        } else null
                        val rowCtor = if (adderBody != null && madeIdx != null && rowRegInAdder != null) {
                            adderBody.getOrNull(madeIdx + 1)?.takeIf {
                                it.opcode == Opcode.INVOKE_DIRECT && it.igArgRegs() == listOf(rowRegInAdder) &&
                                    it.igMethodRef()?.let { r -> r.name == "<init>" && r.parameterTypes.isEmpty() } == true
                            }?.igMethodRef()
                        } else null
                        val rowSets = if (adderBody != null && madeIdx != null && addCallIdx != null && rowRegInAdder != null && rowType != null) {
                            (madeIdx + 2 until addCallIdx).mapNotNull { idx ->
                                val ins = adderBody[idx]
                                if ((ins.opcode == Opcode.IPUT_OBJECT || ins.opcode == Opcode.IPUT_BOOLEAN) &&
                                    (ins as TwoRegisterInstruction).registerB == rowRegInAdder
                                ) {
                                    ins.igFieldRef()?.takeIf { it.definingClass == rowType }
                                } else null
                            }
                        } else emptyList()
                        val rowOptF = rowSets.singleOrNull { it.type == MEDIA_OPTION }
                        val rowLblF = rowSets.singleOrNull { it.type == "Ljava/lang/CharSequence;" }
                        val rowKindF = if (kindField != null) rowSets.singleOrNull { it.type == kindField.type } else null
                        val rowFlagF = rowSets.singleOrNull { it.type == "Z" }
                        val rowFenceIdx = if (adderBody != null && madeIdx != null && addCallIdx != null) {
                            (madeIdx + 2 until addCallIdx).filter { adderBody[it].opcode == Opcode.SPUT }.singleOrNull()
                        } else null
                        val rowFenceField = if (adderBody != null && rowFenceIdx != null) adderBody[rowFenceIdx].igFieldRef() else null
                        val rowFenceVal = if (adderBody != null && rowFenceIdx != null && madeIdx != null) {
                            val fReg = (adderBody[rowFenceIdx] as OneRegisterInstruction).registerA
                            (rowFenceIdx - 1 downTo madeIdx).firstOrNull { fReg in adderBody[it].igWrittenRegs() }
                                ?.let { adderBody[it] as? NarrowLiteralInstruction }?.narrowLiteral
                        } else 0

                        // Check lambdaReg is never overwritten along any CFG path reaching any hooked site
                        val lambdaClobberReached: BooleanArray? = try {
                            val flow = ControlFlow.of(mutBuilder)
                            val reached = BooleanArray(code.size)
                            val q = ArrayDeque<Int>()
                            code.indices.filter { lambdaReg in code[it].igWrittenRegs() }.forEach {
                                q += flow.normal[it] + flow.exceptional[it]
                            }
                            while (q.isNotEmpty()) {
                                val next = q.removeFirst()
                                if (next in reached.indices && !reached[next]) {
                                    reached[next] = true
                                    q += flow.normal[next] + flow.exceptional[next]
                                }
                            }
                            reached
                        } catch (_: Throwable) {
                            null
                        }
                        val lambdaReachableClobber = lambdaClobberReached == null ||
                            othersAt !in lambdaClobberReached.indices || lambdaClobberReached[othersAt]

                        if (!lambdaReachableClobber && rowsSafe && lambdaHelperField != null && helperStateField != null &&
                            kindField != null && ctxField != null && labelResId != null &&
                            adderBody != null && addCallIdx != null && rowType != null && rowCtor != null &&
                            rowOptF != null && rowLblF != null && rowKindF != null && rowFlagF != null &&
                            (rowFenceField == null || rowFenceVal != null) &&
                            (rowCtor.definingClass == "Ljava/lang/Object;" || igMakeMethodPublic(rowCtor))
                        ) {
                            val freeReg = igFindFreeLocalsAt(mutBuilder, othersAt, 1, except = listOf(rowsReg, lambdaReg))?.singleOrNull()
                            if (freeReg != null) {
                                igMakeClassPublic(helperType)
                                igMakeClassPublic(rowType)
                                igMakeFieldPublic(helperStateField)
                                igMakeFieldPublic(ctxField)
                                igMakeFieldPublic(kindField)
                                igMakeFieldPublic(rowOptF)
                                igMakeFieldPublic(rowLblF)
                                igMakeFieldPublic(rowKindF)
                                igMakeFieldPublic(rowFlagF)
                                rowFenceField?.let { igMakeFieldPublic(it) }
                                val addRef = adderBody[addCallIdx].igMethodRef()!!
                                val addInvokeOp = if (adderBody[addCallIdx].opcode == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"
                                val fenceSmali = if (rowFenceField != null) {
                                    "const v2, $rowFenceVal\nsput v2, $rowFenceField"
                                } else ""
                                igRewriteStaticStub(
                                    MEDIA_CLASS,
                                    "addFeedDownloadRow",
                                    listOf("Ljava/lang/Object;", "Ljava/util/ArrayList;"),
                                    "V",
                                    4,
                                    """
                                        instance-of v0, p0, $helperType
                                        if-eqz v0, :ig_done_row
                                        check-cast p0, $helperType
                                        iget-object v0, p0, $helperStateField
                                        if-eqz v0, :ig_done_row
                                        iget-object v2, v0, $ctxField
                                        if-eqz v2, :ig_done_row
                                        new-instance v1, $rowType
                                        invoke-direct { v1 }, $rowCtor
                                        sget-object v3, $downloadConstRef
                                        iput-object v3, v1, $rowOptF
                                        invoke-virtual { v2 }, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
                                        move-result-object v2
                                        const v3, $labelResId
                                        invoke-virtual { v2, v3 }, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;
                                        move-result-object v2
                                        iput-object v2, v1, $rowLblF
                                        sget-object v2, $kindField
                                        iput-object v2, v1, $rowKindF
                                        const/4 v2, 0x0
                                        iput-boolean v2, v1, $rowFlagF
                                        $fenceSmali
                                        $addInvokeOp { p1, v1 }, $addRef
                                        :ig_done_row
                                        return-void
                                    """,
                                )

                                // Also check own-post gates (result + 1, gate + 1) BEFORE injecting othersAt (highest index first)
                                val resultIdx = checkIdx + 1
                                val ownHooks = ArrayList<Pair<Int, String>>()
                                if (code.getOrNull(resultIdx)?.opcode == Opcode.MOVE_RESULT &&
                                    code.getOrNull(resultIdx + 1)?.opcode == Opcode.IF_EQZ
                                ) {
                                    val ansReg = (code[resultIdx] as OneRegisterInstruction).registerA
                                    val gateIdx = (resultIdx + 2 until code.size).firstOrNull { idx ->
                                        code[idx] is OffsetInstruction ||
                                            (code[idx].opcode == Opcode.IGET_BOOLEAN && code[idx].igFieldRef()?.definingClass == stateType)
                                    }?.takeIf { code[it].opcode == Opcode.IGET_BOOLEAN }
                                    val flagReg = gateIdx?.let { (code[it] as TwoRegisterInstruction).registerA }
                                    val keepSet = listOfNotNull(rowsReg, ansReg, flagReg, lambdaReg)
                                    val ansSiteOk = (resultIdx + 1) in lambdaClobberReached!!.indices && !lambdaClobberReached[resultIdx + 1]
                                    if (ansSiteOk && ansReg in 0..15) {
                                        igFindFreeLocalsAt(mutBuilder, resultIdx + 1, 1, except = keepSet)?.singleOrNull()?.let { fAns ->
                                            ownHooks += (resultIdx + 1) to """
                                                move-object/from16 v$fAns, v$lambdaReg
                                                iget-object v$fAns, v$fAns, $lambdaHelperField
                                                invoke-static { v$ansReg, v$fAns }, $MEDIA_CLASS->ownPostDownloadAllowed(ZLjava/lang/Object;)Z
                                                move-result v$ansReg
                                            """.trimIndent()
                                        }
                                    }
                                    val gateSiteOk = gateIdx != null && (gateIdx + 1) in lambdaClobberReached.indices && !lambdaClobberReached[gateIdx + 1]
                                    if (gateSiteOk && flagReg != null && flagReg in 0..15) {
                                        igFindFreeLocalsAt(mutBuilder, gateIdx + 1, 1, except = keepSet)?.singleOrNull()?.let { fGate ->
                                            ownHooks += (gateIdx + 1) to """
                                                move-object/from16 v$fGate, v$lambdaReg
                                                iget-object v$fGate, v$fGate, $lambdaHelperField
                                                invoke-static { v$flagReg, v$fGate }, $MEDIA_CLASS->ownPostKeepDownloadRow(ZLjava/lang/Object;)Z
                                                move-result v$flagReg
                                            """.trimIndent()
                                        }
                                    }
                                }
                                // Inject highest index first so earlier indices never shift!
                                val allSites = (ownHooks.map { Triple(it.first, false, it.second) } +
                                    Triple(
                                        othersAt,
                                        true,
                                        """
                                            move-object/from16 v$freeReg, v$lambdaReg
                                            iget-object v$freeReg, v$freeReg, $lambdaHelperField
                                            invoke-static { v$freeReg, v$rowsReg }, $MEDIA_CLASS->offerFeedDownloadRow(Ljava/lang/Object;Ljava/util/ArrayList;)V
                                        """.trimIndent(),
                                    )).sortedByDescending { it.first }
                                for ((siteIdx, atLabel, smali) in allSites) {
                                    if (atLabel) {
                                        mutBuilder.igAddInstructionsAtControlFlowLabel(siteIdx, smali)
                                    } else {
                                        mutBuilder.addInstructions(siteIdx, smali)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5) Stories & Highlights overflow menu (ReelOptionsOverflowHelper)
        var storyCls: com.android.tools.smali.dexlib2.iface.ClassDef? = null
        classDefForEach { cls ->
            if (storyCls == null && cls.igRedexOriginalName() == "ReelOptionsOverflowHelper") {
                storyCls = cls
            }
        }
        storyCls?.let { sc ->
            val storyType = sc.type
            val storyReelField = sc.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == IG_REEL_ITEM }
            if (storyReelField != null && reelItemMediaField != null) {
                igMakeClassPublic(storyType)
                igMakeFieldPublic(storyReelField)
                igMakeFieldPublic(reelItemMediaField)
                igRewriteStaticStub(
                    MEDIA_CLASS, "storyHelperMedia", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", 1,
                    """
                        instance-of v0, p0, $storyType
                        if-eqz v0, :null_ret
                        check-cast p0, $storyType
                        iget-object v0, p0, $storyReelField
                        if-eqz v0, :null_ret
                        iget-object v0, v0, $reelItemMediaField
                        return-object v0
                        :null_ret
                        const/4 v0, 0x0
                        return-object v0
                    """,
                )
            }

            val dismissType = "Landroid/content/DialogInterface\$OnDismissListener;"
            mutableClassDefBy(sc).methods.forEach { method ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.implementation == null) return@forEach
                val params = method.parameterTypes.map(Any::toString)
                when {
                    method.returnType == "[Ljava/lang/CharSequence;" && storyType in params -> {
                        method.igHookReturnedObject("$MEDIA_CLASS->addStoryItem([Ljava/lang/CharSequence;)[Ljava/lang/CharSequence;")
                    }
                    method.returnType == "Ljava/util/ArrayList;" && storyType in params -> {
                        val code = method.instructions.toList()
                        // Only hook ArrayList<CharSequence/String> menu label builders (never model lists)
                        val buildsStringLabels = code.any { ins ->
                            ins.readsLabelRes() || ins.igMethodRef()?.let { r ->
                                (r.name == "getString" && r.returnType == "Ljava/lang/String;") ||
                                    (r.definingClass == storyType && r.returnType == "V" &&
                                        "Landroid/content/res/Resources;" in r.parameterTypes.map(Any::toString) &&
                                        "I" in r.parameterTypes.map(Any::toString) &&
                                        r.parameterTypes.any { pt -> pt.toString().startsWith("Ljava/util/") })
                            } == true
                        }
                        if (buildsStringLabels) {
                            for (idx in code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.reversed()) {
                                val reg = (code[idx] as OneRegisterInstruction).registerA
                                if (reg >= 256) continue
                                method.replaceInstruction(
                                    idx,
                                    "invoke-static/range { v$reg .. v$reg }, $MEDIA_CLASS->addStoryListItem(Ljava/util/List;)V",
                                )
                                method.addInstructions(idx + 1, "return-object v$reg")
                            }
                        }
                    }
                    method.returnType == "V" && params.lastOrNull() == "Ljava/lang/CharSequence;" &&
                        storyType in params && method.igLocalCount() >= 2 -> {
                        val helperP = method.igParamPReg(params.indexOf(storyType))
                        val labelP = method.igParamPReg(params.size - 1)
                        val dismissIdx = params.indexOf(dismissType)
                        val resumeStory = if (dismissIdx >= 0) {
                            val dismissP = method.igParamPReg(dismissIdx)
                            """
                                move-object/from16 v0, p$dismissP
                                invoke-static { v0 }, $MEDIA_CLASS->onStoryMenuDismissed(Ljava/lang/Object;)V
                            """.trimIndent()
                        } else ""
                        method.addInstructionsWithLabels(
                            0,
                            """
                                move-object/from16 v0, p$helperP
                                move-object/from16 v1, p$labelP
                                invoke-static { v0, v1 }, $MEDIA_CLASS->storyClick(Ljava/lang/Object;Ljava/lang/CharSequence;)Z
                                move-result v0
                                if-eqz v0, :ig_orig_story_click
                                $resumeStory
                                return-void
                            """.trimIndent(),
                            ExternalLabel("ig_orig_story_click", method.getInstruction(0)),
                        )
                    }
                }
            }
        }

        // 6) Reels viewer overflow option handler ("ClipsEditingToolsQuery") + Reels download gates
        var reelClickMethod: com.android.tools.smali.dexlib2.iface.Method? = null
        classDefForEach { cls ->
            if (reelClickMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.map(Any::toString) == listOf(MEDIA_OPTION) &&
                    m.igLoadsString("ClipsEditingToolsQuery")
                ) {
                    reelClickMethod = m
                    break
                }
            }
        }
        reelClickMethod?.let { found ->
            val reelHelperType = found.definingClass
            val mutCls = mutableClassDefBy(reelHelperType)
            val m = mutCls.methods.single {
                it.name == found.name && it.parameterTypes == found.parameterTypes && it.returnType == found.returnType
            }
            val actField = mutCls.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == FRAGMENT_ACTIVITY }
            val mediaField = mutCls.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == MEDIA_CLASS_IG }
            val staticMediaGetter = mutCls.methods.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == MEDIA_CLASS_IG &&
                    it.parameterTypes.map(Any::toString) == listOf(mutCls.type)
            }
            if (actField != null && (mediaField != null || staticMediaGetter != null) && m.igLocalCount() >= 3) {
                val loadMedia = if (mediaField != null) {
                    "iget-object v2, v0, $mediaField"
                } else {
                    "invoke-static { v0 }, $staticMediaGetter\nmove-result-object v2"
                }
                m.addInstructionsWithLabels(
                    0,
                    """
                        move-object/from16 v0, p0
                        iget-object v1, v0, $actField
                        $loadMedia
                        move-object/from16 v0, p1
                        invoke-static { v1, v2, v0 }, $MEDIA_CLASS->clipsOption(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :ig_orig_clips_opt
                        return-void
                    """.trimIndent(),
                    ExternalLabel("ig_orig_clips_opt", m.getInstruction(0)),
                )
            }

            // Override Reels menu builder withholding gates (IF_EQZ after eligMethod & IF_NEZ flags before DOWNLOAD)
            eligMethod?.let { elig ->
                val reelBuilders = ArrayList<com.android.tools.smali.dexlib2.iface.Method>()
                classDefForEach { cls ->
                    if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                    for (bm in cls.methods) {
                        val code = bm.implementation?.instructions?.toList() ?: continue
                        val hasDl = code.any { it.opcode == Opcode.SGET_OBJECT && it.igFieldRef()?.toString() == downloadConstRef }
                        if (!hasDl) continue
                        val hasCheck = code.any { it.callsMethod(elig) }
                        if (!hasCheck) continue
                        val touchesHelper = bm.definingClass == reelHelperType || code.any { ins ->
                            ins.igFieldRef()?.definingClass == reelHelperType || ins.igMethodRef()?.definingClass == reelHelperType
                        }
                        if (touchesHelper) reelBuilders += bm
                    }
                }
                for (rb in reelBuilders) {
                    val mutRb = mutableClassDefBy(rb.definingClass).methods.single {
                        it.name == rb.name && it.returnType == rb.returnType &&
                            it.parameterTypes.map(Any::toString) == rb.parameterTypes.map(Any::toString)
                    }
                    val code = mutRb.instructions.toList()
                    val rowIdx = code.indices.singleOrNull { code[it].opcode == Opcode.SGET_OBJECT && code[it].igFieldRef()?.toString() == downloadConstRef } ?: continue
                    val checkIdx = code.indices.singleOrNull { code[it].callsMethod(elig) } ?: continue
                    if (checkIdx >= rowIdx) continue
                    val gates = LinkedHashMap<Int, String>()
                    val rbLiveness = try {
                        RegisterLiveness.of(mutRb)
                    } catch (_: Throwable) {
                        null
                    }
                    for (idx in (checkIdx + 1 until rowIdx)) {
                        val ins = code[idx]
                        if (ins.opcode !in branchOps) continue
                        if (code.igBranchTarget(idx) <= rowIdx) continue
                        val reg = (ins as OneRegisterInstruction).registerA
                        if (reg >= 256) continue
                        val setIdx = (idx - 1 downTo checkIdx + 1).firstOrNull { reg in code[it].igWrittenRegs() } ?: continue
                        val prevCall = code.getOrNull(setIdx - 1)
                        if (code[setIdx].opcode != Opcode.MOVE_RESULT || prevCall?.igMethodRef()?.returnType != "Z") continue
                        val liveAfterBranch = rbLiveness?.let { if (idx + 1 < code.size) it.liveInto(idx + 1) else emptySet() }
                        if (liveAfterBranch == null || reg in liveAfterBranch) continue
                        val fromCheck = prevCall.callsMethod(elig)
                        val hook = when {
                            fromCheck && ins.opcode == Opcode.IF_EQZ -> "$MEDIA_CLASS->offerClipsDownload(I)Z"
                            !fromCheck && ins.opcode == Opcode.IF_NEZ -> "$MEDIA_CLASS->withholdClipsDownload(I)Z"
                            else -> null
                        } ?: continue
                        val call = if (reg > 15) "invoke-static/range { v$reg .. v$reg }" else "invoke-static { v$reg }"
                        gates.putIfAbsent(setIdx + 1, "$call, $hook\nmove-result v$reg")
                    }
                    for ((at, smali) in gates.entries.sortedByDescending { it.key }) {
                        mutRb.addInstructions(at, smali)
                    }
                }
            }
        }

        // 7) Reels reduced overflow menu ("ReducedOptionsOverflowBottomSheet" -> append MediaOption$Option.DOWNLOAD)
        var reducedOwner: com.android.tools.smali.dexlib2.iface.ClassDef? = null
        var reducedListRef: MethodReference? = null
        classDefForEach { cls ->
            if (reducedListRef != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!m.igLoadsString("ReducedOptionsOverflowBottomSheet")) continue
                val listCall = m.implementation?.instructions?.mapNotNull { it.igMethodRef() }?.firstOrNull { r ->
                    r.definingClass == cls.type && r.returnType == "Ljava/util/ArrayList;"
                }
                if (listCall != null) {
                    reducedOwner = cls
                    reducedListRef = listCall
                    break
                }
            }
        }
        if (reducedOwner != null && reducedListRef != null) {
            val mut = mutableClassDefBy(reducedOwner!!).methods.singleOrNull {
                it.name == reducedListRef!!.name && it.returnType == "Ljava/util/ArrayList;" &&
                    it.parameterTypes.map(Any::toString) == reducedListRef!!.parameterTypes.map(Any::toString)
            }
            if (mut != null && mut.igLocalCount() >= 2) {
                val code = mut.instructions.toList()
                for (idx in code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.reversed()) {
                    val retReg = (code[idx] as OneRegisterInstruction).registerA
                    val scratch = if (retReg == 0) 1 else 0
                    if (retReg < 16 && scratch < 16) {
                        mut.replaceInstruction(idx, "sget-object v$scratch, $downloadConstRef")
                        mut.addInstructions(
                            idx + 1,
                            """
                                invoke-static { v$retReg, v$scratch }, $MEDIA_CLASS->addDownloadToList(Ljava/util/List;Ljava/lang/Object;)V
                                return-object v$retReg
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }
}

// ── 78. View & Save HD Profile Pictures ──────────────────────────────────────

@Suppress("unused")
val saveProfilePicturePatch = bytecodePatch(
    name = "View and save HD profile pictures",
    description = "Long-press any profile avatar to download the full-resolution HD profile picture directly to gallery (zero MobileConfig IDs). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SAVE_PROFILE_PICTURE)
        ensureUserBridges()

        // Hook UserDetailFragment user loaded callback to cache the active profile User
        Fingerprint(
            strings = listOf("UserDetailFragment.onUserUpdatedFromNetworkCallback"),
            custom = { m, _ ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.firstOrNull()?.toString()?.startsWith("L") == true
            },
        ).methodOrNull?.apply {
            addInstructions(
                0,
                "invoke-static/range { p0 .. p1 }, $MEDIA_CLASS->onProfileUserLoaded(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }

        // Hook profile avatar long-press ("hasPrideMediaReel")
        Fingerprint(
            returnType = "V",
            strings = listOf("hasPrideMediaReel"),
            custom = { m, _ ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.size == 3 &&
                    m.parameterTypes[0].toString().startsWith("L") &&
                    m.parameterTypes[2].toString() == "Lkotlin/jvm/functions/Function0;"
            },
        ).methodOrNull?.apply {
            val getUserId = instructions.firstOrNull {
                it.igMethodRef()?.let { r ->
                    r.name == "getUserId" && r.parameterTypes.isEmpty() && r.returnType == "Ljava/lang/String;" &&
                        (r.definingClass == parameterTypes[0].toString() || it.opcode == Opcode.INVOKE_INTERFACE)
                } == true
            }
            val sessionField = classDefByOrNull(definingClass)?.fields?.singleOrNull { it.type == USER_SESSION }
            if (getUserId != null && sessionField != null && igLocalCount() >= 2) {
                val invokeOp = if (getUserId.opcode == Opcode.INVOKE_INTERFACE || getUserId.opcode == Opcode.INVOKE_INTERFACE_RANGE) {
                    "invoke-interface"
                } else {
                    "invoke-virtual"
                }
                addInstructionsWithLabels(
                    0,
                    """
                        move-object/from16 v0, p1
                        if-eqz v0, :ig_orig_avatar_lp
                        $invokeOp { v0 }, ${getUserId.igMethodRef()}
                        move-result-object v0
                        move-object/from16 v1, p0
                        iget-object v1, v1, $sessionField
                        invoke-static { v1, v0 }, $MEDIA_CLASS->profileAvatarLongPress(Ljava/lang/Object;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :ig_orig_avatar_lp
                        return-void
                    """.trimIndent(),
                    ExternalLabel("ig_orig_avatar_lp", getInstruction(0)),
                )
            }
        }
    }
}

// ── 79. Save Instants (QuickSnaps) to Gallery & Vault ────────────────────────

@Suppress("unused")
val saveInstantsMediaPatch = bytecodePatch(
    name = "Save Instants to gallery and vault",
    description = "Captures viewed QuickSnaps structurally and saves them to local storage inside Instagram X0R. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SAVE_INSTANTS_MEDIA)
        ensureMediaBridges()

        // 1) Hook kept QuickSnapRoomDbAccessor methods storing or returning QuickSnap lists/items (verified in IG 457)
        var hooked = false
        mutableClassDefByOrNull("Lcom/instagram/quicksnap/data/persistence/QuickSnapRoomDbAccessor;")?.methods?.forEach { m ->
            if (m.implementation == null) return@forEach
            val listParamIdx = m.parameterTypes.indexOfFirst { it.toString() == "Ljava/util/List;" }
            if (listParamIdx >= 0) {
                val p = m.igParamPReg(listParamIdx)
                m.addInstructions(0, "invoke-static/range { p$p .. p$p }, $MEDIA_CLASS->noteInstantMedia(Ljava/lang/Object;)V")
                hooked = true
            }
        }

        // 2) Also hook any QuickSnap/Instants model constructor taking Media
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isQuickSnap = cls.type.contains("quicksnap", ignoreCase = true) ||
                cls.methods.any { it.igLoadsString("NUX_VIDEO") }
            if (!isQuickSnap) return@classDefForEach
            val ctor = cls.methods.firstOrNull { m ->
                m.name == "<init>" && m.implementation != null &&
                    m.parameterTypes.any { it.toString() == MEDIA_CLASS_IG }
            } ?: return@classDefForEach
            val mutCtor = mutableClassDefBy(cls).methods.single {
                it.name == ctor.name && it.parameterTypes == ctor.parameterTypes
            }
            val mediaIdx = mutCtor.parameterTypes.indexOfFirst { it.toString() == MEDIA_CLASS_IG }
            val p = mutCtor.igParamPReg(mediaIdx)
            mutCtor.addInstructions(0, "invoke-static/range { p$p .. p$p }, $MEDIA_CLASS->noteInstantMedia(Ljava/lang/Object;)V")
            hooked = true
        }
        if (!hooked) {
            // Fallback: QuickSnapRoomDbAccessor$loadCachedResponse$2 return hook
            mutableClassDefByOrNull("Lcom/instagram/quicksnap/data/persistence/QuickSnapRoomDbAccessor\$loadCachedResponse\$2;")
                ?.methods?.firstOrNull { it.name == "invokeSuspend" && it.implementation != null }
                ?.let { m ->
                    val code = m.instructions.toList()
                    for (idx in code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.reversed()) {
                        val reg = (code[idx] as OneRegisterInstruction).registerA
                        m.addInstructions(idx, "invoke-static/range { v$reg .. v$reg }, $MEDIA_CLASS->noteInstantMedia(Ljava/lang/Object;)V")
                    }
                }
        }
    }
}

// ── 69. External Downloader Handoff (Seal / yt-dlp) ──────────────────────────

@Suppress("unused")
val externalDownloaderHandoffPatch = bytecodePatch(
    name = "External downloader handoff",
    description = "Routes Download actions across Posts, Reels, and Stories directly to installed external downloaders like Seal or yt-dlp. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch, downloadMediaHdPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.EXTERNAL_DOWNLOADER_HANDOFF)
    }
}

// ── 70. High-Quality Photo & Story Uploads (Bitmap.compress + Upload Quality) ─

@Suppress("unused")
val fullResolutionUploadsPatch = bytecodePatch(
    name = "High-quality photo and Story uploads",
    description = "Routes Bitmap.compress across all DEX classes (including Redex classes) to 100% JPEG quality and unlocks Instagram's high_quality_media_upload preference gate. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FULL_RESOLUTION_UPLOADS)
        ensureBitmapCompressBridge()

        // Also hook high_quality_media_upload preference reader (static (1 arg)Z calling getInt(String, I))
        var hqMethod: com.android.tools.smali.dexlib2.iface.Method? = null
        classDefForEach { cls ->
            if (hqMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Z" && m.parameterTypes.size == 1 &&
                    m.igLoadsString("high_quality_media_upload") &&
                    m.implementation?.instructions?.any {
                        it.igMethodRef()?.let { r ->
                            r.name == "getInt" && r.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;", "I")
                        } == true
                    } == true
                ) {
                    hqMethod = m
                    break
                }
            }
        }
        hqMethod?.let { found ->
            val mut = mutableClassDefBy(found.definingClass).methods.single {
                it.name == found.name && it.parameterTypes == found.parameterTypes && it.returnType == found.returnType
            }
            if (mut.igLocalCount() >= 1 && !mut.igBranchesToEntry()) {
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $MEDIA_CLASS->shouldForceHighQualityUpload()Z
                        move-result v0
                        if-eqz v0, :ig_orig_hq
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("ig_orig_hq", mut.getInstruction(0)),
                )
            }
        }
    }
}

// ── 83. Preserve Post Caption Draft Fix (Compose Bug Fix) ────────────────────

@Suppress("unused")
val preservePostCaptionPatch = bytecodePatch(
    name = "Preserve post caption draft fix",
    description = "Syncs Compose post caption edits directly to the draft model before music or story navigation can discard them. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.PRESERVE_POST_CAPTION)

        val captionCls = Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            strings = listOf("captionInputTextView"),
            custom = { _, cls -> cls.fields.any { it.type == "Landroidx/compose/runtime/MutableState;" } },
        ).classDefOrNull ?: return@execute

        val captionType = captionCls.type
        val saveSites = ArrayList<Triple<FieldReference, MethodReference, Opcode>>()
        classDefForEach { cls ->
            cls.methods.filter { it.name == "emit" }.forEach { m ->
                val body = m.implementation?.instructions?.toList().orEmpty()
                body.forEachIndexed { idx, ins ->
                    if (ins.opcode != Opcode.IGET_OBJECT) return@forEachIndexed
                    val field = ins.igFieldRef() ?: return@forEachIndexed
                    if (field.definingClass != captionType) return@forEachIndexed
                    val call = body.getOrNull(idx + 1) as? FiveRegisterInstruction ?: return@forEachIndexed
                    if (call.opcode != Opcode.INVOKE_VIRTUAL && call.opcode != Opcode.INVOKE_INTERFACE) return@forEachIndexed
                    val ref = call.igMethodRef() ?: return@forEachIndexed
                    if (ref.definingClass == field.type && ref.returnType == "V" &&
                        ref.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;") &&
                        call.registerC == (ins as TwoRegisterInstruction).registerA
                    ) {
                        saveSites += Triple(field, ref, call.opcode)
                    }
                }
            }
        }
        val (draftField, saveRef, saveOp) = saveSites.distinctBy { "${it.first}:${it.second}" }.singleOrNull() ?: return@execute
        val saveInvoke = if (saveOp == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"

        val mutCaption = mutableClassDefBy(captionType)
        val events = mutCaption.methods.flatMap { m ->
            val list = m.implementation?.instructions?.toList().orEmpty()
            list.withIndex().mapNotNull { (idx, ins) ->
                if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
                val field = ins.igFieldRef() ?: return@mapNotNull null
                if (field.definingClass != captionType) return@mapNotNull null
                list.drop(idx + 1).take(8).firstNotNullOfOrNull { next ->
                    next.igMethodRef()?.takeIf { ref ->
                        next.opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == field.type &&
                            ref.returnType == "Z" && ref.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;")
                    }
                }?.let { field to it }
            }
        }.distinctBy { "${it.first}:${it.second}" }
        val (eventField, emitRef) = events.singleOrNull() ?: return@execute

        val bridge = ImmutableMethod(
            captionType,
            "zaxorSaveCaption",
            listOf(
                ImmutableMethodParameter("Ljava/lang/Object;", null, null),
                ImmutableMethodParameter("Ljava/lang/Object;", null, null),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable()
        bridge.addInstructions(
            0,
            """
                if-eqz p0, :done
                instance-of v0, p0, $captionType
                if-eqz v0, :done
                instance-of v0, p1, Ljava/lang/String;
                if-eqz v0, :done
                sget-object v0, Lapp/zaxor/extension/instagram/InstagramPatchFeature;->PRESERVE_POST_CAPTION:Lapp/zaxor/extension/instagram/InstagramPatchFeature;
                invoke-static { v0 }, Lapp/zaxor/extension/instagram/InstagramSettings;->isActive(Lapp/zaxor/extension/instagram/InstagramPatchFeature;)Z
                move-result v0
                if-eqz v0, :done
                check-cast p0, $captionType
                check-cast p1, Ljava/lang/String;
                iget-object v0, p0, $captionType->${draftField.name}:${draftField.type}
                if-eqz v0, :done
                $saveInvoke { v0, p1 }, ${saveRef.definingClass}->${saveRef.name}(Ljava/lang/String;)V
                :done
                return-void
            """.trimIndent(),
        )
        mutCaption.methods.add(bridge)

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.IGET_OBJECT && it.igFieldRef()?.toString() == eventField.toString()
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val list = m.implementation?.instructions?.toList() ?: return@forEach
                val loads = list.indices.filter {
                    list[it].opcode == Opcode.IGET_OBJECT && list[it].igFieldRef()?.toString() == eventField.toString()
                }
                for (lIdx in loads.reversed()) {
                    val callIdx = (lIdx + 1 until minOf(lIdx + 9, list.size)).firstOrNull {
                        list[it].opcode == Opcode.INVOKE_VIRTUAL && list[it].igMethodRef()?.toString() == emitRef.toString()
                    } ?: continue
                    val loadInsn = list[lIdx] as TwoRegisterInstruction
                    val ownerReg = loadInsn.registerB
                    // Verify ownerReg is NEVER clobbered between lIdx and callIdx (including loadInsn.registerA == ownerReg)
                    val ownerClobbered = (lIdx until callIdx).any { j ->
                        val step = list[j]
                        step.opcode.setsRegister() && step is OneRegisterInstruction &&
                            (step.registerA == ownerReg || (step.opcode.setsWideRegister() && step.registerA + 1 == ownerReg))
                    }
                    if (ownerClobbered) continue
                    val textReg = (list[callIdx] as FiveRegisterInstruction).registerD
                    if (ownerReg < 16 && textReg < 16) {
                        m.addInstructions(
                            callIdx,
                            "invoke-static { v$ownerReg, v$textReg }, $captionType->zaxorSaveCaption(Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                    }
                }
            }
        }
    }
}

// ── 72. Passive Zero-API Follower / Unfollower Snapshot Tracker ──────────────

@Suppress("unused")
val passiveFollowerTrackerPatch = bytecodePatch(
    name = "Passive follower snapshot tracker",
    description = "Passively records scrolled Followers rows after FollowRowState check-cast to compute unfollowers locally with zero extra API requests. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.PASSIVE_FOLLOWER_TRACKER)
        ensureUserBridges()

        val bindFp = Fingerprint(
            strings = listOf("null cannot be cast to non-null type com.instagram.user.userlist.adapter.FollowRowState"),
        ).methodOrNull
        if (bindFp != null) {
            val insns = bindFp.instructions.toList()
            // bindView(int, View, Object user, Object followRowState) casts the User parameter directly!
            val userCastIdx = insns.indices.firstOrNull { i ->
                insns[i].opcode == Opcode.CHECK_CAST &&
                    ((insns[i] as? ReferenceInstruction)?.reference as? TypeReference)?.type == USER_CLASS_IG
            } ?: -1
            if (userCastIdx >= 0) {
                val userReg = (insns[userCastIdx] as OneRegisterInstruction).registerA
                bindFp.addInstructions(
                    userCastIdx + 1,
                    "invoke-static/range { v$userReg .. v$userReg }, $MEDIA_CLASS->onFollowRowBound(Ljava/lang/Object;)V",
                )
            }
        }
    }
}

// ── 73. Download DM Voice Notes & Chat Media ─────────────────────────────────

@Suppress("unused")
val downloadDmVoiceAndMediaPatch = bytecodePatch(
    name = "Download DM voice notes and media",
    description = "Enables the native Save action on Direct chat voice messages and plain photos/videos, saving voice notes to Music/Instagram X0R via Scoped Storage MediaStore. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DOWNLOAD_DM_VOICE_AND_MEDIA)

        // 1) Discover messageType via "DirectThreadFragment.showMessageActionDialog"
        val dialogMethod = Fingerprint(
            strings = listOf("DirectThreadFragment.showMessageActionDialog"),
        ).methodOrNull ?: return@execute
        val dCode = dialogMethod.instructions.toList()
        val dStrIdx = dCode.indices.singleOrNull { igStringLoadedAt(dCode, it) == "DirectThreadFragment.showMessageActionDialog" } ?: return@execute
        val nameReg: Int
        var lookupAt: Int
        if (dCode[dStrIdx].opcode == Opcode.INVOKE_STATIC && dCode.getOrNull(dStrIdx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
            nameReg = (dCode[dStrIdx + 1] as OneRegisterInstruction).registerA
            lookupAt = dStrIdx + 2
        } else if (dCode[dStrIdx] is OneRegisterInstruction) {
            nameReg = (dCode[dStrIdx] as OneRegisterInstruction).registerA
            lookupAt = dStrIdx + 1
        } else {
            return@execute
        }
        val copyOps = setOf(
            Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
        )
        while (dCode.getOrNull(lookupAt)?.let { it.opcode in copyOps && (it as OneRegisterInstruction).registerA != nameReg } == true) {
            lookupAt++
        }
        val lookupIns = dCode.getOrNull(lookupAt)
        val messageType = lookupIns?.takeIf { nameReg in it.igArgRegs() }?.igMethodRef()?.returnType
            ?.takeIf { it.startsWith("L") && dCode.getOrNull(lookupAt + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT }
            ?: return@execute

        // 2) Intersect ALL "SaveMedia" singletons with SGET_OBJECT inside dialogMethod to pinpoint exact model flag
        val saveNamedTypes = HashSet<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.fields.any { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == cls.type } &&
                cls.methods.any { it.name == "toString" && it.returnType == "Ljava/lang/String;" && it.igLoadsString("SaveMedia") }
            ) {
                saveNamedTypes += cls.type
            }
        }
        val sgetSites = dCode.indices.filter { idx ->
            dCode[idx].opcode == Opcode.SGET_OBJECT &&
                dCode[idx].igFieldRef()?.let { it.definingClass == it.type && it.type in saveNamedTypes } == true
        }
        val dialogParamTypes = dialogMethod.parameterTypes.mapTo(HashSet()) { it.toString() }
        val actionType = sgetSites.mapTo(HashSet()) { dCode[it].igFieldRef()!!.type }.singleOrNull()
        val modelFlag: FieldReference? = if (actionType != null) {
            val flagRefs = LinkedHashMap<String, FieldReference>()
            for (site in sgetSites.filter { dCode[it].igFieldRef()!!.type == actionType }) {
                var cursor = site - 1
                while (cursor >= 0 && (dCode[cursor].opcode == Opcode.IF_EQZ || dCode[cursor].opcode == Opcode.IF_NEZ)) {
                    cursor--
                }
                val read = dCode.getOrNull(cursor)
                val f = read?.igFieldRef()
                if (read?.opcode == Opcode.IGET_BOOLEAN && f != null && f.definingClass in dialogParamTypes) {
                    flagRefs[f.toString()] = f
                }
            }
            flagRefs.values.singleOrNull()
        } else null

        if (modelFlag != null) {
            val modelCls = classDefByOrNull(modelFlag.definingClass)
            val ctorStore = modelCls?.methods?.filter { it.name == "<init>" }?.flatMap { init ->
                val c = init.implementation?.instructions?.toList().orEmpty()
                c.indices.filter { c[it].opcode == Opcode.IPUT_BOOLEAN && c[it].igFieldRef()?.toString() == modelFlag.toString() }
                    .map { init to it }
            }?.singleOrNull()
            if (ctorStore != null) {
                val (initMethod, storeIdx) = ctorStore
                val initCode = initMethod.implementation!!.instructions.toList()
                var trackReg = (initCode[storeIdx] as TwoRegisterInstruction).registerA
                val moveOps = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)
                for (k in storeIdx - 1 downTo 0) {
                    val ins = initCode[k]
                    val written = (ins as? OneRegisterInstruction)?.registerA ?: continue
                    if (!ins.opcode.setsRegister() || written != trackReg) continue
                    if (ins.opcode in moveOps) {
                        trackReg = (ins as TwoRegisterInstruction).registerB
                    } else {
                        trackReg = -1
                        break
                    }
                }
                val paramIdx = initMethod.parameterTypes.indices.firstOrNull { initMethod.igParamVReg(it) == trackReg }
                if (paramIdx != null && initMethod.parameterTypes[paramIdx].toString() == "Z") {
                    val slot = initMethod.igParamPReg(paramIdx)
                    val initParams = initMethod.parameterTypes.map(Any::toString)
                    fun Instruction.setsLit(reg: Int, value: Int): Boolean =
                        (opcode == Opcode.CONST_4 || opcode == Opcode.CONST_16 || opcode == Opcode.CONST) &&
                            (this as OneRegisterInstruction).registerA == reg &&
                            (this as NarrowLiteralInstruction).narrowLiteral == value

                    var offerHooked = false
                    classDefForEach { cls ->
                        if (offerHooked || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                        val matching = ArrayList<Pair<com.android.tools.smali.dexlib2.iface.Method, Int>>()
                        for (m in cls.methods) {
                            val code = m.implementation?.instructions?.toList() ?: continue
                            for (at in code.indices) {
                                val call = code[at].igMethodRef() ?: continue
                                if ((code[at].opcode != Opcode.INVOKE_DIRECT && code[at].opcode != Opcode.INVOKE_DIRECT_RANGE) ||
                                    call.definingClass != modelCls.type || call.name != "<init>" ||
                                    call.parameterTypes.map(Any::toString) != initParams
                                ) continue
                                val flagReg = code[at].igArgRegs().getOrNull(slot) ?: continue
                                val setOneIdx = code.indices.singleOrNull { code[it].setsLit(flagReg, 1) } ?: continue
                                val askIdx = (0 until setOneIdx).lastOrNull { i ->
                                    code[i].opcode == Opcode.INVOKE_INTERFACE && code[i].igMethodRef()?.let { r ->
                                        r.returnType == "Z" && r.parameterTypes.map(Any::toString) == listOf(USER_SESSION, messageType)
                                    } == true
                                } ?: continue
                                val resIns = code.getOrNull(askIdx + 1)
                                val tstIns = code.getOrNull(askIdx + 2)
                                if (resIns?.opcode != Opcode.MOVE_RESULT || tstIns?.opcode != Opcode.IF_EQZ) continue
                                if ((tstIns as OneRegisterInstruction).registerA != (resIns as OneRegisterInstruction).registerA) continue
                                val noTarget = code.igBranchTarget(askIdx + 2)
                                if (noTarget !in code.indices || !code[noTarget].setsLit(flagReg, 0)) continue
                                matching += m to (askIdx + 2)
                            }
                        }
                        if (matching.isEmpty()) return@classDefForEach
                        val mutCls = mutableClassDefBy(cls)
                        for ((m, hookAt) in matching.distinct().sortedByDescending { it.second }) {
                            val mut = mutCls.methods.single { it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType }
                            val code = mut.instructions.toList()
                            val ansReg = (code[hookAt] as OneRegisterInstruction).registerA
                            val msgReg = code[hookAt - 2].igArgRegs().getOrNull(2) ?: -1
                            if (ansReg in 0..15 && msgReg in 0..15 && ansReg != msgReg) {
                                mut.addInstructions(
                                    hookAt,
                                    """
                                        invoke-static { v$ansReg, v$msgReg }, $MEDIA_CLASS->offerDirectSave(ZLjava/lang/Object;)Z
                                        move-result v$ansReg
                                    """.trimIndent(),
                                )
                                offerHooked = true
                            }
                        }
                    }
                }
            }
        }

        // 3) Wire Voice audio URL & view_mode bridges ("prepare audio source link")
        var audioPrepMethod: com.android.tools.smali.dexlib2.iface.Method? = null
        classDefForEach { cls ->
            if (audioPrepMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.igLoadsString("prepare audio source link")) {
                    audioPrepMethod = m
                    break
                }
            }
        }
        audioPrepMethod?.let { ap ->
            val code = ap.implementation?.instructions?.toList().orEmpty()
            val strIdx = code.indices.firstOrNull { igStringLoadedAt(code, it) == "prepare audio source link" } ?: -1
            if (strIdx >= 0) {
                val voiceAt = (strIdx + 1..minOf(strIdx + 8, code.lastIndex)).firstOrNull { i ->
                    code[i].opcode == Opcode.IGET_OBJECT && code[i].igFieldRef()?.let {
                        it.definingClass == messageType && it.type.startsWith("L")
                    } == true
                } ?: -1
                val voiceField = if (voiceAt >= 0) code[voiceAt].igFieldRef() else null
                val voiceHeld = if (voiceAt >= 0) (code[voiceAt] as TwoRegisterInstruction).registerA else -1
                val mediaAt = if (voiceField != null) {
                    (voiceAt + 1..minOf(voiceAt + 40, code.lastIndex)).firstOrNull { i ->
                        code[i].opcode == Opcode.IGET_OBJECT &&
                            (code[i] as TwoRegisterInstruction).registerB == voiceHeld &&
                            code[i].igFieldRef()?.let { it.definingClass == voiceField.type && it.type == MEDIA_CLASS_IG } == true
                    } ?: -1
                } else -1
                val mediaField = if (mediaAt >= 0) code[mediaAt].igFieldRef() else null
                if (voiceField != null && mediaField != null) {
                    val mediaHeld = (code[mediaAt] as TwoRegisterInstruction).registerA
                    fun Instruction.isTreeVirtual(from: Int): Boolean {
                        val r = igMethodRef() ?: return false
                        return opcode == Opcode.INVOKE_VIRTUAL && r.definingClass == MEDIA_CLASS_IG &&
                            r.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;", "I") &&
                            r.returnType.startsWith("L") && igArgRegs().firstOrNull() == from
                    }
                    fun Instruction.isTreeHelper(from: Int): Boolean {
                        val r = igMethodRef() ?: return false
                        return opcode == Opcode.INVOKE_STATIC &&
                            r.parameterTypes.map(Any::toString) == listOf(MEDIA_CLASS_IG, "I", "I") &&
                            r.returnType.startsWith("L") && igArgRegs().firstOrNull() == from
                    }
                    fun List<Instruction>.lastWriteReg(after: Int, before: Int, reg: Int): Instruction? =
                        (after + 1 until before).lastOrNull { idx ->
                            val ins = this[idx]
                            ins is OneRegisterInstruction && ins.registerA == reg && ins.opcode.setsRegister()
                        }?.let { this[it] }

                    val treeAt = (mediaAt + 1..minOf(mediaAt + 8, code.lastIndex)).firstOrNull { i ->
                        val ins = code[i]
                        val isDirectStatic = ins.opcode == Opcode.INVOKE_STATIC &&
                            ins.igArgRegs() == listOf(mediaHeld) &&
                            ins.igMethodRef()?.returnType?.startsWith("L") == true
                        (isDirectStatic || ins.isTreeVirtual(mediaHeld) || ins.isTreeHelper(mediaHeld)) &&
                            code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
                    } ?: -1
                    val treeHeld = if (treeAt >= 0) (code[treeAt + 1] as OneRegisterInstruction).registerA else -1
                    val audioAt = if (treeAt >= 0) {
                        (treeAt + 2..minOf(treeAt + 8, code.lastIndex)).firstOrNull { i ->
                            code[i].opcode == Opcode.INVOKE_STATIC &&
                                code[i].igArgRegs() == listOf(treeHeld) &&
                                code[i].igMethodRef()?.returnType?.startsWith("L") == true &&
                                code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
                        } ?: -1
                    } else -1
                    if (treeAt >= 0 && audioAt >= 0) {
                        val audioRef = code[audioAt].igMethodRef()!!
                        val audioType = audioRef.returnType
                        val audioHeld = (code[audioAt + 1] as OneRegisterInstruction).registerA
                        // Pending clip path & media audio converge at source read (may sit before OR after audioAt in DEX order)
                        val sourceAt = (voiceAt + 1..minOf(audioAt + 16, code.lastIndex)).firstOrNull { i ->
                            code[i].opcode == Opcode.IGET_OBJECT &&
                                (code[i] as TwoRegisterInstruction).registerB == audioHeld &&
                                code[i].igFieldRef()?.definingClass == audioType
                        } ?: -1
                        val srcField = if (sourceAt >= 0) code[sourceAt].igFieldRef() else null
                        val srcHeld = if (sourceAt >= 0) (code[sourceAt] as TwoRegisterInstruction).registerA else -1
                        val addressAt = if (srcField != null) {
                            (sourceAt + 1..minOf(sourceAt + 8, code.lastIndex)).firstOrNull { j ->
                                (code[j].opcode == Opcode.INVOKE_VIRTUAL || code[j].opcode == Opcode.INVOKE_INTERFACE) &&
                                    code[j].igArgRegs() == listOf(srcHeld) &&
                                    code[j].igMethodRef()?.let { r ->
                                        r.definingClass == srcField.type && r.parameterTypes.isEmpty() && r.returnType == "Ljava/lang/String;"
                                    } == true
                            } ?: -1
                        } else -1

                        var step1Smali: String? = null
                        var step1Ref: MethodReference? = null
                        val treeIns = code[treeAt]
                        if (treeIns.opcode == Opcode.INVOKE_STATIC && !treeIns.isTreeHelper(mediaHeld)) {
                            step1Ref = treeIns.igMethodRef()
                            step1Smali = "invoke-static { v0 }, $step1Ref\nmove-result-object v0"
                        } else if (treeIns.isTreeVirtual(mediaHeld)) {
                            val args = treeIns.igArgRegs()
                            val schemaStr = (code.lastWriteReg(mediaAt, treeAt, args[1])?.igStringRef())
                            val typeIdLit = (code.lastWriteReg(mediaAt, treeAt, args[2]) as? NarrowLiteralInstruction)?.narrowLiteral
                            if (schemaStr != null && typeIdLit != null) {
                                step1Ref = treeIns.igMethodRef()
                                step1Smali = "const-string v1, \"$schemaStr\"\nconst v2, $typeIdLit\ninvoke-virtual { v0, v1, v2 }, $step1Ref\nmove-result-object v0"
                            }
                        } else if (treeIns.isTreeHelper(mediaHeld)) {
                            val hRef = treeIns.igMethodRef()!!
                            val helperM = classDefByOrNull(hRef.definingClass)?.methods?.singleOrNull {
                                it.name == hRef.name && it.parameterTypes.map(Any::toString) == hRef.parameterTypes.map(Any::toString) && it.returnType == hRef.returnType
                            }
                            val hBody = helperM?.implementation?.instructions?.toList()
                            if (helperM != null && hBody != null) {
                                val mReg = helperM.igParamVReg(0)
                                val tReg = helperM.igParamVReg(1)
                                val rIdx = hBody.indices.singleOrNull { hBody[it].isTreeVirtual(mReg) && hBody[it].igArgRegs().getOrNull(2) == tReg }
                                if (rIdx != null) {
                                    val schemaStr = hBody.lastWriteReg(-1, rIdx, hBody[rIdx].igArgRegs()[1])?.igStringRef()
                                    val typeIdLit = (code.lastWriteReg(mediaAt, treeAt, treeIns.igArgRegs()[1]) as? NarrowLiteralInstruction)?.narrowLiteral
                                    if (schemaStr != null && typeIdLit != null) {
                                        step1Ref = hBody[rIdx].igMethodRef()
                                        step1Smali = "const-string v1, \"$schemaStr\"\nconst v2, $typeIdLit\ninvoke-virtual { v0, v1, v2 }, $step1Ref\nmove-result-object v0"
                                    }
                                }
                            }
                        }

                        if (srcField != null && addressAt >= 0 && step1Smali != null) {
                            val addrRef = code[addressAt].igMethodRef()!!
                            val addrOp = if (code[addressAt].opcode == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"
                            val methodsPublic = igMakeMethodPublic(audioRef) && igMakeMethodPublic(addrRef) &&
                                (step1Ref == null || igMakeMethodPublic(step1Ref))
                            if (!methodsPublic) return@let
                            igMakeClassPublic(messageType)
                            igMakeFieldPublic(voiceField)
                            igMakeFieldPublic(mediaField)
                            igMakeFieldPublic(srcField)
                            igRewriteStaticStub(
                                MEDIA_CLASS, "extractVoiceAudioUrl", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", 3,
                                """
                                    instance-of v0, p0, $messageType
                                    if-eqz v0, :null_au
                                    check-cast p0, $messageType
                                    iget-object v0, p0, $voiceField
                                    if-eqz v0, :null_au
                                    iget-object v0, v0, $mediaField
                                    if-eqz v0, :null_au
                                    $step1Smali
                                    if-eqz v0, :null_au
                                    invoke-static { v0 }, $audioRef
                                    move-result-object v0
                                    if-eqz v0, :null_au
                                    iget-object v0, v0, $srcField
                                    if-eqz v0, :null_au
                                    $addrOp { v0 }, $addrRef
                                    move-result-object v0
                                    return-object v0
                                    :null_au
                                    const/4 v0, 0x0
                                    return-object v0
                                """,
                            )
                        }
                    }

                    // View mode of voice message ("view_mode" + "waveform_data")
                    var vmField: FieldReference? = null
                    classDefForEach { cls ->
                        if (vmField != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                        if (!cls.methods.any { it.igLoadsString("view_mode") } || !cls.methods.any { it.igLoadsString("waveform_data") }) {
                            return@classDefForEach
                        }
                        for (m in cls.methods) {
                            if (!m.igLoadsString("view_mode")) continue
                            val mc = m.implementation?.instructions?.toList() ?: continue
                            val hasNew = mc.any {
                                it.opcode == Opcode.NEW_INSTANCE && ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == voiceField.type
                            }
                            if (!hasNew) continue
                            val kIdx = mc.indices.firstOrNull { igStringLoadedAt(mc, it) == "view_mode" } ?: continue
                            val readAt = (kIdx + 1..minOf(kIdx + 8, mc.lastIndex)).firstOrNull { mc[it].opcode == Opcode.MOVE_RESULT_OBJECT } ?: continue
                            val valReg = (mc[readAt] as OneRegisterInstruction).registerA
                            vmField = mc.mapNotNull { ins ->
                                if (ins.opcode == Opcode.IPUT_OBJECT && (ins as TwoRegisterInstruction).registerA == valReg) {
                                    ins.igFieldRef()?.takeIf { it.definingClass == voiceField.type && it.type == "Ljava/lang/String;" }
                                } else null
                            }.singleOrNull()
                        }
                    }
                    vmField?.let { vmf ->
                        igMakeClassPublic(messageType)
                        igMakeFieldPublic(voiceField)
                        igMakeFieldPublic(vmf)
                        igRewriteStaticStub(
                            MEDIA_CLASS, "extractVoiceViewMode", listOf("Ljava/lang/Object;"), "Ljava/lang/String;", 1,
                            """
                                instance-of v0, p0, $messageType
                                if-eqz v0, :null_vm
                                check-cast p0, $messageType
                                iget-object v0, p0, $voiceField
                                if-eqz v0, :null_vm
                                iget-object v0, v0, $vmf
                                return-object v0
                                :null_vm
                                const/4 v0, 0x0
                                return-object v0
                            """,
                        )
                    }
                }
            }
        }

        // 4) Plain DM Media & Visual Media fields on messageType (via message parser "visual_media"/"media")
        val messageAncestors = generateSequence(messageType) { classDefByOrNull(it)?.superclass }.toSet()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!m.igLoadsString("visual_media") || !m.igLoadsString("message_item_dict") ||
                    !m.igLoadsString("raven_media") || !m.igLoadsString("media")
                ) continue
                val code = m.implementation?.instructions?.toList() ?: continue
                fun fieldAfterKey(k: String, expectedType: String? = null): FieldReference? {
                    val idx = code.indices.firstOrNull { igStringLoadedAt(code, it) == k } ?: return null
                    return (idx + 1 until code.size).firstNotNullOfOrNull { j ->
                        code[j].takeIf { it.opcode == Opcode.IPUT_OBJECT }?.igFieldRef()?.takeIf {
                            it.definingClass in messageAncestors && (expectedType == null || it.type == expectedType)
                        }
                    }
                }
                val plainF = fieldAfterKey("media", MEDIA_CLASS_IG)
                val visF = fieldAfterKey("visual_media")
                val itemF = fieldAfterKey("message_item_dict")
                if (plainF != null) {
                    igMakeClassPublic(messageType)
                    igMakeFieldPublic(plainF)
                    igRewriteStaticStub(
                        MEDIA_CLASS, "hasPlainDirectMedia", listOf("Ljava/lang/Object;"), "Z", 1,
                        """
                            instance-of v0, p0, $messageType
                            if-eqz v0, :no_pm
                            check-cast p0, $messageType
                            iget-object v0, p0, $plainF
                            if-eqz v0, :no_pm
                            const/4 v0, 0x1
                            return v0
                            :no_pm
                            const/4 v0, 0x0
                            return v0
                        """,
                    )
                }
                if (visF != null && itemF != null) {
                    igMakeClassPublic(messageType)
                    igMakeFieldPublic(visF)
                    igMakeFieldPublic(itemF)
                    igRewriteStaticStub(
                        MEDIA_CLASS, "extractDirectVisualMedia", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;", 1,
                        """
                            instance-of v0, p0, $messageType
                            if-eqz v0, :no_vm
                            check-cast p0, $messageType
                            iget-object v0, p0, $visF
                            if-nez v0, :ret_vm
                            iget-object v0, p0, $itemF
                            :ret_vm
                            return-object v0
                            :no_vm
                            const/4 v0, 0x0
                            return-object v0
                        """,
                    )
                }
            }
        }

        // 5) Hook DirectThreadMediaSaver entry to intercept voice message saves cleanly
        var saverCls: com.android.tools.smali.dexlib2.iface.ClassDef? = null
        classDefForEach { cls ->
            if (saverCls != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { it.igLoadsString("DirectThreadMediaSaver") } &&
                cls.methods.any { it.igLoadsString("Invalid message contentType: ") }
            ) {
                saverCls = cls
            }
        }
        saverCls?.let { sc ->
            val mutSc = mutableClassDefBy(sc)
            val actField = mutSc.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Landroid/app/Activity;" }
            val checker = mutSc.methods.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.igLoadsString("Invalid message contentType: ")
            }
            val entry = if (checker != null) {
                mutSc.methods.firstOrNull { m ->
                    m != checker && AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                        m.parameterTypes.map(Any::toString) == checker.parameterTypes.map(Any::toString) &&
                        m.implementation?.instructions?.any {
                            it.igMethodRef()?.let { r -> r.definingClass == mutSc.type && r.name == checker.name } == true
                        } == true
                }
            } else null
            if (actField != null && entry != null && entry.igLocalCount() >= 2 && !entry.igBranchesToEntry()) {
                val pTypes = entry.parameterTypes.map(Any::toString)
                val selfIdx = pTypes.indexOf(mutSc.type)
                val reqPair = pTypes.withIndex().firstNotNullOfOrNull { (idx, t) ->
                    val mf = classDefByOrNull(t)?.fields?.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == messageType }
                    if (mf != null) idx to mf else null
                }
                if (selfIdx >= 0 && reqPair != null) {
                    val selfP = entry.igParamPReg(selfIdx)
                    val reqP = entry.igParamPReg(reqPair.first)
                    igMakeFieldPublic(reqPair.second)
                    entry.addInstructionsWithLabels(
                        0,
                        """
                            move-object/from16 v0, p$selfP
                            if-eqz v0, :ig_orig_dm_save
                            iget-object v0, v0, $actField
                            move-object/from16 v1, p$reqP
                            if-eqz v1, :ig_orig_dm_save
                            iget-object v1, v1, ${reqPair.second}
                            invoke-static { v0, v1 }, $MEDIA_CLASS->saveDirectVoice(Landroid/app/Activity;Ljava/lang/Object;)Z
                            move-result v0
                            if-eqz v0, :ig_orig_dm_save
                            return-void
                        """.trimIndent(),
                        ExternalLabel("ig_orig_dm_save", entry.getInstruction(0)),
                    )
                }
            }
        }
    }
}

// ── 74. Strip Photo EXIF & GPS Metadata on Upload ────────────────────────────

@Suppress("unused")
val stripUploadExifGpsPatch = bytecodePatch(
    name = "Strip photo EXIF and GPS on upload",
    description = "Losslessly strips APP1 (EXIF, GPS coordinates, XMP), APP13 (IPTC), and COM segments from uploaded JPEG photos via the Bitmap.compress bridge. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STRIP_UPLOAD_EXIF_GPS)
        ensureBitmapCompressBridge()

        // 1) Hook bundled AndroidX ExifInterface.setAttribute(String, String) directly at entry to null out GPS & camera metadata
        mutableClassDefByOrNull("Landroidx/exifinterface/media/ExifInterface;")?.methods?.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.name == "setAttribute" && it.returnType == "V" &&
                it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                it.implementation != null
        }?.let { m ->
            if (!m.igBranchesToEntry() && m.igParamVReg(1) < 256) {
                m.addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p2 }, $MEDIA_CLASS->filterExifValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                        move-result-object p2
                    """.trimIndent(),
                )
            }
        }

        // 2) Bridge platform android.media.ExifInterface.setAttribute(String, String) calls across app DEX
        val platformExifSet = "Landroid/media/ExifInterface;->setAttribute(Ljava/lang/String;Ljava/lang/String;)V"
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ins.igMethodRef()?.toString() == platformExifSet
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                    if (ins.igMethodRef()?.toString() != platformExifSet) return@forEachIndexed
                    val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                    m.replaceInstruction(
                        idx,
                        "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $MEDIA_CLASS->setPlatformExifAttribute(Landroid/media/ExifInterface;Ljava/lang/String;Ljava/lang/String;)V",
                    )
                }
            }
        }
    }
}

// ── 75. Ask for VP9 Instead of AV1 (Wave 4) ──────────────────────────────────

private val IG_AV1_STATUS_KEYS = listOf("hw_av1_dec", "10bit_hw_av1_dec")
private val IG_JDK_MAP_TYPES = setOf(
    "Ljava/util/Map;",
    "Ljava/util/AbstractMap;",
    "Ljava/util/HashMap;",
    "Ljava/util/LinkedHashMap;",
    "Ljava/util/TreeMap;",
    "Ljava/util/SortedMap;",
    "Ljava/util/NavigableMap;",
    "Ljava/util/concurrent/ConcurrentMap;",
)
private val IG_MAP_PUT_OPCODES = setOf(
    Opcode.INVOKE_VIRTUAL,
    Opcode.INVOKE_VIRTUAL_RANGE,
    Opcode.INVOKE_INTERFACE,
    Opcode.INVOKE_INTERFACE_RANGE,
)

@Suppress("unused")
val preferVp9OverAv1Patch = bytecodePatch(
    name = "Ask for VP9 instead of AV1",
    description = "Reports no hardware AV1 decoder in Instagram's device_status map when enabled so video streams prefer widely compatible VP9. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.PREFER_VP9_OVER_AV1)

        fun isMapType(type: String): Boolean {
            val seen = hashSetOf<String>()
            val queue = ArrayDeque<String>()
            queue.add(type)
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                if (cur in IG_JDK_MAP_TYPES) return true
                if (!seen.add(cur) || seen.size > 32) continue
                val cd = classDefByOrNull(cur) ?: continue
                cd.superclass?.let(queue::add)
                queue.addAll(cd.interfaces)
            }
            return false
        }

        val builders = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation != null && IG_AV1_STATUS_KEYS.all { m.igLoadsString(it) }) {
                    builders += m
                }
            }
        }
        val found = builders.singleOrNull()
            ?: throw PatchException("Ask for VP9 instead of AV1: Expected 1 device_status builder loading $IG_AV1_STATUS_KEYS, found ${builders.size}.")
        val sig = found.parameterTypes.map(Any::toString)
        val mut = mutableClassDefBy(found.definingClass).methods.single {
            it.name == found.name && it.returnType == found.returnType && it.parameterTypes.map(Any::toString) == sig
        }
        if (!isMapType(mut.returnType)) {
            throw PatchException("Ask for VP9 instead of AV1: ${mut.definingClass}->${mut.name} returns ${mut.returnType}, not a Map.")
        }

        val code = mut.instructions.toList()
        val jumpTargets = mut.igJumpTargets()
        val liveness = RegisterLiveness.of(mut)
        val flow = ControlFlow.of(mut)
        val objType = "Ljava/lang/Object;"
        data class Av1PutSite(
            val putAt: Int,
            val mapReg: Int,
            val keyReg: Int,
            val valReg: Int,
            val isFiveReg: Boolean,
            val opcodeName: String,
            val callSig: String,
            val tempReg: Int?,
        )
        val puts = IG_AV1_STATUS_KEYS.map { key ->
            val loads = code.indices.filter { igStringLoadedAt(code, it) == key }
            val load = loads.singleOrNull()
                ?: throw PatchException("Ask for VP9 instead of AV1: Expected 1 load of \"$key\", found ${loads.size}.")
            val pooled = code[load].opcode != Opcode.CONST_STRING && code[load].opcode != Opcode.CONST_STRING_JUMBO
            val keyAt = if (pooled) load + 1 else load
            val keyLoad = code.getOrNull(keyAt)
            if (pooled && keyLoad?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Ask for VP9 instead of AV1: Pooled \"$key\" not followed by move-result-object.")
            }
            val keyReg = (keyLoad as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
            val putAt = keyAt + 1
            val putInsn = code.getOrNull(putAt)
            val call = putInsn?.igMethodRef()
            val regs = putInsn?.igArgRegs().orEmpty()
            if (putInsn == null || putInsn.opcode !in IG_MAP_PUT_OPCODES || call == null ||
                call.name != "put" || call.returnType != objType ||
                call.parameterTypes.map(Any::toString) != listOf(objType, objType) ||
                !isMapType(call.definingClass) ||
                regs.size != 3 || regs[1] != keyReg
            ) {
                throw PatchException("Ask for VP9 instead of AV1: \"$key\" not handed straight to Map.put(Object, Object).")
            }
            val mapReg = regs[0]
            val valReg = regs[2]
            if (valReg == keyReg || valReg == mapReg) {
                throw PatchException("Ask for VP9 instead of AV1: Value register aliases key or map for \"$key\".")
            }
            if (putAt in jumpTargets) {
                throw PatchException("Ask for VP9 instead of AV1: Branch jumps directly onto Map.put of \"$key\".")
            }
            val isFiveReg = putInsn is FiveRegisterInstruction
            val liveAtPut = liveness.liveInto(putAt)
            val liveAfterPut = if (putAt + 1 < code.size) liveness.liveInto(putAt + 1) else emptySet()
            val liveInExc = flow.exceptional[putAt].any { valReg in liveness.liveInto(it) }
            val tempReg = if (isFiveReg) {
                (0 until minOf(16, mut.igLocalCount())).firstOrNull { r ->
                    r != mapReg && r != keyReg && r != valReg && r !in liveAtPut && r !in liveAfterPut &&
                        flow.exceptional[putAt].none { r in liveness.liveInto(it) }
                }
            } else null
            if (tempReg == null && (valReg > 255 || valReg in liveAfterPut || liveInExc)) {
                throw PatchException("Ask for VP9 instead of AV1: Cannot safely filter value register v$valReg for \"$key\" (liveAfter=${valReg in liveAfterPut}, liveExc=$liveInExc).")
            }
            val opName = when (putInsn.opcode) {
                Opcode.INVOKE_INTERFACE -> "invoke-interface"
                Opcode.INVOKE_VIRTUAL -> "invoke-virtual"
                Opcode.INVOKE_INTERFACE_RANGE -> "invoke-interface/range"
                else -> "invoke-virtual/range"
            }
            Av1PutSite(putAt, mapReg, keyReg, valReg, isFiveReg, opName, call.toString(), tempReg)
        }

        for (site in puts.sortedByDescending { it.putAt }) {
            if (site.tempReg != null && site.isFiveReg) {
                // Non-destructive: store filtered Object in dead temp register and pass temp to Map.put (zero valReg mutation/widening!)
                mut.replaceInstruction(
                    site.putAt,
                    "${site.opcodeName} { v${site.mapReg}, v${site.keyReg}, v${site.tempReg} }, ${site.callSig}",
                )
                mut.addInstructions(
                    site.putAt,
                    """
                        invoke-static/range { v${site.valReg} .. v${site.valReg} }, $MEDIA_CLASS->filterHardwareAv1Support(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v${site.tempReg}
                    """.trimIndent(),
                )
            } else {
                mut.addInstructions(
                    site.putAt,
                    """
                        invoke-static/range { v${site.valReg} .. v${site.valReg} }, $MEDIA_CLASS->filterHardwareAv1Support(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v${site.valReg}
                    """.trimIndent(),
                )
            }
        }
    }
}
