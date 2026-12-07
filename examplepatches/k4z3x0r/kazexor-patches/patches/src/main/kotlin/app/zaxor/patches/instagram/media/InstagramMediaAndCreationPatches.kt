// patches/src/main/kotlin/app/zaxor/patches/instagram/media/InstagramMediaAndCreationPatches.kt
// Kotlin / Morphe Patcher 2.7 / 9 Media Download, Instants & Creation patches for Instagram X0R

package app.zaxor.patches.instagram.media

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureBitmapCompressBridge
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igBranchTarget
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igHookReturnedObject
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamPReg
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igRedexOriginalName
import app.zaxor.patches.instagram.shared.igRegisterList
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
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

        // 1) Resolve carousel_media getter on Media by Pando hashCode
        val carouselGetterName = Fingerprint(
            definingClass = MEDIA_CLASS_IG,
            returnType = "Ljava/util/List;",
            parameters = emptyList(),
            custom = { m, _ ->
                m.implementation?.instructions?.any {
                    (it as? NarrowLiteralInstruction)?.narrowLiteral == "carousel_media".hashCode()
                } == true
            },
        ).methodOrNull?.name
        if (carouselGetterName != null) {
            mutableClassDefByOrNull(MEDIA_CLASS)?.methods?.singleOrNull { it.name == "carouselGetter" }?.addInstructions(
                0,
                "const-string v0, \"$carouselGetterName\"\nreturn-object v0",
            )
        }

        // 2) Allow DOWNLOAD option through non-owner post whitelist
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

        // 3) Feed post overflow click handler (MediaOptionsOverflowHelper)
        val feedClickMatch = Fingerprint(
            returnType = "V",
            parameters = listOf(MEDIA_OPTION),
            custom = { m, cls ->
                !AccessFlags.STATIC.isSet(m.accessFlags) && cls.igRedexOriginalName() == "MediaOptionsOverflowHelper"
            },
        ).matchOrNull()
        if (feedClickMatch != null) {
            val helper = feedClickMatch.classDef
            val actField = helper.fields.singleOrNull { it.type == FRAGMENT_ACTIVITY }
            val mediaGetter = helper.methods.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == MEDIA_CLASS_IG &&
                    it.parameterTypes.map(Any::toString) == listOf(helper.type)
            }
            val m = feedClickMatch.method
            if (actField != null && mediaGetter != null && m.igLocalCount() >= 4) {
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
                        const/4 v3, -0x1
                        move-object/from16 v0, p1
                        invoke-static { v0, v1, v2, v3 }, $MEDIA_CLASS->feedClick(Ljava/lang/Object;Landroid/content/Context;Ljava/lang/Object;I)V
                        return-void
                    """.trimIndent(),
                    ExternalLabel("ig_orig_feed_click", m.getInstruction(0)),
                )
            }
        }

        // 4) Stories & Highlights overflow menu (ReelOptionsOverflowHelper)
        var storyCls: com.android.tools.smali.dexlib2.iface.ClassDef? = null
        classDefForEach { cls ->
            if (storyCls == null && cls.igRedexOriginalName() == "ReelOptionsOverflowHelper") {
                storyCls = cls
            }
        }
        storyCls?.let { sc ->
            val storyType = sc.type
            mutableClassDefBy(sc).methods.forEach { method ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.implementation == null) return@forEach
                val params = method.parameterTypes.map(Any::toString)
                when {
                    method.returnType == "[Ljava/lang/CharSequence;" && params == listOf(storyType) -> {
                        method.igHookReturnedObject("$MEDIA_CLASS->addStoryItem([Ljava/lang/CharSequence;)[Ljava/lang/CharSequence;")
                    }
                    method.returnType == "V" && params.lastOrNull() == "Ljava/lang/CharSequence;" &&
                        storyType in params && method.igLocalCount() >= 2 -> {
                        val helperP = method.igParamPReg(params.indexOf(storyType))
                        val labelP = method.igParamPReg(params.size - 1)
                        method.addInstructionsWithLabels(
                            0,
                            """
                                move-object/from16 v0, p$helperP
                                move-object/from16 v1, p$labelP
                                invoke-static { v0, v1 }, $MEDIA_CLASS->storyClick(Ljava/lang/Object;Ljava/lang/CharSequence;)Z
                                move-result v0
                                if-eqz v0, :ig_orig_story_click
                                return-void
                            """.trimIndent(),
                            ExternalLabel("ig_orig_story_click", method.getInstruction(0)),
                        )
                    }
                }
            }
        }

        // 5) Reels viewer overflow option handler (verified IG 457: "ClipsEditingToolsQuery" + direct Media field or static (helper)Media getter)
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
            val mutCls = mutableClassDefBy(found.definingClass)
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
        }

        // 6) Reels reduced overflow menu ("ReducedOptionsOverflowBottomSheet" -> append MediaOption$Option.DOWNLOAD)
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
                        mut.replaceInstruction(idx, "sget-object v$scratch, $MEDIA_OPTION->DOWNLOAD:$MEDIA_OPTION")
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

        // 7) Reels third-party download eligibility gate ("clips/item/check_third_party_downloads_eligibility/")
        var eligCls: com.android.tools.smali.dexlib2.iface.ClassDef? = null
        var eligRef: MethodReference? = null
        classDefForEach { cls ->
            if (eligRef != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!m.igLoadsString("clips/item/check_third_party_downloads_eligibility/")) continue
                val check = m.implementation?.instructions?.mapNotNull { it.igMethodRef() }?.firstOrNull { r ->
                    r.definingClass == cls.type && r.returnType == "Z" && r.parameterTypes.size == 2 &&
                        USER_SESSION in r.parameterTypes.map(Any::toString)
                }
                if (check != null) {
                    eligCls = cls
                    eligRef = check
                    break
                }
            }
        }
        if (eligCls != null && eligRef != null) {
            val mut = mutableClassDefBy(eligCls!!).methods.singleOrNull {
                it.name == eligRef!!.name && it.returnType == "Z" &&
                    it.parameterTypes.map(Any::toString) == eligRef!!.parameterTypes.map(Any::toString)
            }
            if (mut != null) {
                val code = mut.instructions.toList()
                for (idx in code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed()) {
                    val reg = (code[idx] as OneRegisterInstruction).registerA
                    mut.replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $MEDIA_CLASS->shouldAllowClipsDownload(Z)Z")
                    mut.addInstructions(idx + 1, "move-result v$reg\nreturn v$reg")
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

        val bindFp = Fingerprint(
            strings = listOf("null cannot be cast to non-null type com.instagram.user.userlist.adapter.FollowRowState"),
        ).methodOrNull
        if (bindFp != null) {
            val insns = bindFp.instructions.toList()
            val strIdx = insns.indices.firstOrNull {
                igStringLoadedAt(insns, it) == "null cannot be cast to non-null type com.instagram.user.userlist.adapter.FollowRowState"
            } ?: -1
            val castIdx = if (strIdx >= 0) {
                (strIdx + 1 until minOf(strIdx + 8, insns.size)).firstOrNull { insns[it].opcode == Opcode.CHECK_CAST } ?: -1
            } else -1
            if (castIdx >= 0) {
                val reg = (insns[castIdx] as OneRegisterInstruction).registerA
                bindFp.addInstructions(
                    castIdx + 1,
                    "invoke-static/range { v$reg .. v$reg }, $MEDIA_CLASS->onFollowRowBound(Ljava/lang/Object;)V",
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
                        val treeIns = code[treeAt]
                        if (treeIns.opcode == Opcode.INVOKE_STATIC && !treeIns.isTreeHelper(mediaHeld)) {
                            step1Smali = "invoke-static { v0 }, ${treeIns.igMethodRef()}\nmove-result-object v0"
                        } else if (treeIns.isTreeVirtual(mediaHeld)) {
                            val args = treeIns.igArgRegs()
                            val schemaStr = (code.lastWriteReg(mediaAt, treeAt, args[1])?.igStringRef())
                            val typeIdLit = (code.lastWriteReg(mediaAt, treeAt, args[2]) as? NarrowLiteralInstruction)?.narrowLiteral
                            if (schemaStr != null && typeIdLit != null) {
                                step1Smali = "const-string v1, \"$schemaStr\"\nconst v2, $typeIdLit\ninvoke-virtual { v0, v1, v2 }, ${treeIns.igMethodRef()}\nmove-result-object v0"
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
                                        step1Smali = "const-string v1, \"$schemaStr\"\nconst v2, $typeIdLit\ninvoke-virtual { v0, v1, v2 }, ${hBody[rIdx].igMethodRef()}\nmove-result-object v0"
                                    }
                                }
                            }
                        }

                        if (srcField != null && addressAt >= 0 && step1Smali != null) {
                            val addrRef = code[addressAt].igMethodRef()!!
                            val addrOp = if (code[addressAt].opcode == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"
                            igMakeClassPublic(messageType)
                            igMakeFieldPublic(voiceField)
                            igMakeFieldPublic(mediaField)
                            igMakeMethodPublic(audioRef)
                            igMakeFieldPublic(srcField)
                            igMakeMethodPublic(addrRef)
                            treeIns.igMethodRef()?.let(::igMakeMethodPublic)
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
