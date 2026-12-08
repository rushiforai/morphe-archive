// patches/src/main/kotlin/app/zaxor/patches/facebook/media/FacebookMediaNavSupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 8 Wave M Media, Display & Navigation Superset patches for Facebook X0R
// Adapted from SysAdminDoc/HushFacebook (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_MEDIA_NAV
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.SUPERSET_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookJewelCountHooked
import app.zaxor.patches.facebook.shared.fbBranchTargets
import app.zaxor.patches.facebook.shared.fbFindFreeLocalAt
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.fbMethodRef
import app.zaxor.patches.facebook.shared.fbStringRef
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

// ==================== 1. Upload Stories in HD ====================

@Suppress("unused")
val facebookUploadStoriesHdPatch = patch(
    name = "Upload Stories in HD",
    description = "Requests high video upload quality instead of standard when publishing videos to your Facebook Story.",
    default = false,
) {
    category(CATEGORY_MEDIA_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val qualityKey = "video_upload_quality"
        val uploadOpDesc = "Lcom/facebook/photos/upload/operation/UploadOperation;"
        val publishParamsDesc = "Lcom/facebook/composer/publish/api/model/PublishPostParams;"
        val storyDestDesc = "Lcom/facebook/composer/publish/api/model/StoryDestinationParams;"
        val putStringSig = "Landroid/os/BaseBundle;->putString(Ljava/lang/String;Ljava/lang/String;)V"

        val candidates = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name.startsWith("getUploadOperationForCreate") &&
                    m.returnType == uploadOpDesc &&
                    m.parameterTypes.lastOrNull()?.toString() == publishParamsDesc &&
                    m.implementation != null &&
                    methodContainsString(m, qualityKey)
                ) {
                    candidates += m
                }
            }
        }
        val target = candidates.singleOrNull()
            ?: throw PatchException("Facebook Upload Stories HD: Expected 1 getUploadOperationForCreate, found ${candidates.size}.")
        val code = target.implementation!!.instructions.toList()
        if (code.none { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type == storyDestDesc }) {
            throw PatchException("Facebook Upload Stories HD: ${target.definingClass}->${target.name} lacks StoryDestinationParams reference.")
        }

        val putSites = code.indices.mapNotNull { at ->
            if (code[at].fbStringRef() != qualityKey) return@mapNotNull null
            val keyReg = (code[at] as OneRegisterInstruction).registerA
            val putIdx = (at + 1..minOf(at + 4, code.size - 1)).firstOrNull { idx ->
                val call = code[idx]
                call.opcode == Opcode.INVOKE_VIRTUAL &&
                    (call as ReferenceInstruction).reference.toString() == putStringSig &&
                    (call as FiveRegisterInstruction).registerD == keyReg
            } ?: return@mapNotNull null
            if ((at + 1 until putIdx).any { code[it] is OffsetInstruction }) return@mapNotNull null
            putIdx
        }
        val putIdx = putSites.singleOrNull()
            ?: throw PatchException("Facebook Upload Stories HD: Expected 1 putString('$qualityKey'), found ${putSites.size}.")
        val valReg = (code[putIdx] as FiveRegisterInstruction).registerE
        if (putIdx in fbBranchTargets(code)) {
            throw PatchException("Facebook Upload Stories HD: putString site is a branch target.")
        }

        val mut = findMutableFbMethod(target)
        mut.addInstructions(
            putIdx,
            """
                invoke-static/range { v$valReg .. v$valReg }, $SUPERSET_HOOKS_CLASS->storyUploadQuality(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$valReg
            """.trimIndent(),
        )

        markFacebookFeatureApplied(FacebookFeatureId.UPLOAD_STORIES_HD)
    }
}

// ==================== 2. Longer Music on Photo Stories ====================

@Suppress("unused")
val facebookLongerStoryMusicPatch = patch(
    name = "Longer music on photo stories",
    description = "Extends music clips added to photo Stories from 15 seconds up to 30 seconds.",
    default = false,
) {
    category(CATEGORY_MEDIA_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val sessionDesc = "Lcom/facebook/auth/usersession/FbUserSession;"
        val feedAttachDesc = "Lcom/facebook/ipc/inspiration/config/FeedAttachmentConfig;"

        val methods = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "I" || m.implementation == null) continue
                if (m.parameterTypes.size != 2 || m.parameterTypes[0].toString() != sessionDesc) continue
                val code = m.implementation!!.instructions.toList()
                val hasConfig = code.any { it.fbMethodRef()?.returnType == feedAttachDesc }
                val has15s = code.any { it.opcode == Opcode.CONST_16 && (it as NarrowLiteralInstruction).narrowLiteral == 15000 }
                val has30s = code.any { it.opcode == Opcode.CONST_16 && (it as NarrowLiteralInstruction).narrowLiteral == 30000 }
                if (hasConfig && has15s && has30s) methods += m
            }
        }
        val target = methods.singleOrNull()
            ?: throw PatchException("Facebook Longer Story Music: Expected 1 photo story clip-length method, found ${methods.size}.")

        val code = target.implementation!!.instructions.toList()
        val fifteenRet = code.indices.filter { at ->
            code[at].opcode == Opcode.CONST_16 &&
                (code[at] as NarrowLiteralInstruction).narrowLiteral == 15000 &&
                code.getOrNull(at + 1)?.opcode == Opcode.RETURN &&
                (code[at + 1] as OneRegisterInstruction).registerA == (code[at] as OneRegisterInstruction).registerA
        }.singleOrNull()?.plus(1)
            ?: throw PatchException("Facebook Longer Story Music: Expected 1 return of 15000ms.")

        val configRet = code.indices.mapNotNull { at ->
            if (code[at].opcode != Opcode.DOUBLE_TO_INT || at < 2) return@mapNotNull null
            if (code[at - 1].opcode != Opcode.MOVE_RESULT_WIDE) return@mapNotNull null
            val call = code[at - 2].fbMethodRef() ?: return@mapNotNull null
            if (call.returnType != "D") return@mapNotNull null
            val reg = (code[at] as TwoRegisterInstruction).registerA
            (at + 1..minOf(at + 2, code.size - 1)).firstOrNull { idx ->
                code[idx].opcode == Opcode.RETURN && (code[idx] as OneRegisterInstruction).registerA == reg
            }
        }.singleOrNull()
            ?: throw PatchException("Facebook Longer Story Music: Expected 1 MobileConfig double->int return.")

        val mut = findMutableFbMethod(target)
        for (retIdx in listOf(fifteenRet, configRet).sortedDescending()) {
            val reg = (mut.getInstruction(retIdx) as OneRegisterInstruction).registerA
            // Replace the RETURN instruction cleanly so incoming jumps targeting retIdx execute our hook first!
            mut.replaceInstruction(
                retIdx,
                "invoke-static/range { v$reg .. v$reg }, $SUPERSET_HOOKS_CLASS->photoStoryMusicLengthMs(I)I",
            )
            mut.addInstructions(
                retIdx + 1,
                """
                    move-result v$reg
                    return v$reg
                """.trimIndent(),
            )
        }

        markFacebookFeatureApplied(FacebookFeatureId.LONGER_STORY_MUSIC)
    }
}

// ==================== 3. Save Files to Downloads ====================

@Suppress("unused")
val facebookSaveFilesToDownloadsPatch = patch(
    name = "Save files to Downloads",
    description = "Routes PDFs and documents downloaded from posts into Android's public Downloads folder instead of Facebook's hidden private directory.",
    default = true,
) {
    category(CATEGORY_MEDIA_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val marker = "Tried to download a non http[s] file. Aborting..."
        val reqInit = "Landroid/app/DownloadManager\$Request;-><init>(Landroid/net/Uri;)V"

        val matches = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation != null && methodContainsString(m, marker)) matches += m
            }
        }
        val target = matches.singleOrNull()
            ?: throw PatchException("Facebook Save Files to Downloads: Expected 1 download handler, found ${matches.size}.")

        val code = target.implementation!!.instructions.toList()
        val initIdx = code.indices.filter { idx ->
            (code[idx].opcode == Opcode.INVOKE_DIRECT || code[idx].opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                (code[idx] as ReferenceInstruction).reference.toString() == reqInit
        }.singleOrNull()
            ?: throw PatchException("Facebook Save Files to Downloads: Expected 1 DownloadManager.Request.<init>(Uri).")

        val (reqReg, uriReg) = when (val call = code[initIdx]) {
            is FiveRegisterInstruction -> call.registerC to call.registerD
            is RegisterRangeInstruction -> call.startRegister to call.startRegister + 1
            else -> throw PatchException("Facebook Save Files to Downloads: Unsupported Request.<init> instruction form.")
        }
        if ((reqReg > 15 || uriReg > 15) && uriReg != reqReg + 1) {
            throw PatchException("Facebook Save Files to Downloads: Registers v$reqReg/v$uriReg unreachable.")
        }
        if (initIdx + 1 in fbBranchTargets(code)) {
            throw PatchException("Facebook Save Files to Downloads: Post-init index is a branch target.")
        }

        val invoke = if (reqReg <= 15 && uriReg <= 15) {
            "invoke-static { v$reqReg, v$uriReg }, $SUPERSET_HOOKS_CLASS->routeFileToDownloads(Landroid/app/DownloadManager\$Request;Landroid/net/Uri;)V"
        } else {
            "invoke-static/range { v$reqReg .. v$uriReg }, $SUPERSET_HOOKS_CLASS->routeFileToDownloads(Landroid/app/DownloadManager\$Request;Landroid/net/Uri;)V"
        }
        findMutableFbMethod(target).addInstruction(initIdx + 1, invoke)

        markFacebookFeatureApplied(FacebookFeatureId.SAVE_FILES_TO_DOWNLOADS)
    }
}

// ==================== 4. Tag Suggestions Only After @ ====================

@Suppress("unused")
val facebookTagSuggestionsOnlyAtPatch = patch(
    name = "Tag suggestions only after @",
    description = "Suppresses implicit friend-tag popups while typing ordinary words in posts and comments while keeping explicit @mentions intact.",
    default = false,
) {
    category(CATEGORY_MEDIA_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val marker = "ImplicitMentionsCommonWordsFilter: JSON Parsing Exception"
        val atSign = 0x40

        val candidates = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.name == "performFiltering" &&
                    m.returnType == "V" &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;", "I") &&
                    m.implementation != null &&
                    methodContainsString(m, marker)
                ) {
                    candidates += m
                }
            }
        }
        val target = candidates.singleOrNull()
            ?: throw PatchException("Facebook Tag Suggestions Only @: Expected 1 performFiltering method, found ${candidates.size}.")

        val code = target.implementation!!.instructions.toList()
        val landings = fbBranchTargets(code)
        data class Gate(val flagReadIdx: Int, val flagReg: Int, val behaviourReg: Int, val flagField: FieldReference)
        val gates = code.indices.mapNotNull { at ->
            if (at + 6 >= code.size) return@mapNotNull null
            val call = code[at].fbMethodRef() ?: return@mapNotNull null
            if (code[at].opcode != Opcode.INVOKE_VIRTUAL || call.name != "charAt" ||
                call.returnType != "C" || call.parameterTypes.map { it.toString() } != listOf("I")
            ) return@mapNotNull null
            val move = code[at + 1]
            if (move.opcode != Opcode.MOVE_RESULT) return@mapNotNull null
            val chReg = (move as OneRegisterInstruction).registerA
            val lit = code[at + 2]
            if (lit.opcode !in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) ||
                (lit as NarrowLiteralInstruction).narrowLiteral != atSign
            ) return@mapNotNull null
            val atReg = (lit as OneRegisterInstruction).registerA
            val cmp = code[at + 3]
            if (cmp.opcode != Opcode.IF_EQ) return@mapNotNull null
            if (setOf((cmp as TwoRegisterInstruction).registerA, cmp.registerB) != setOf(chReg, atReg)) return@mapNotNull null
            val read = code[at + 4]
            if (read.opcode != Opcode.IGET_BOOLEAN) return@mapNotNull null
            val flagReg = (read as TwoRegisterInstruction).registerA
            val behaviourReg = read.registerB
            val field = (read as ReferenceInstruction).reference as FieldReference
            val skip = code[at + 5]
            if (skip.opcode != Opcode.IF_EQZ || (skip as OneRegisterInstruction).registerA != flagReg) return@mapNotNull null
            if (code[at + 6].opcode != Opcode.RETURN_VOID) return@mapNotNull null
            if ((at + 5) in landings) return@mapNotNull null
            Gate(at + 4, flagReg, behaviourReg, field)
        }
        val gate = gates.singleOrNull()
            ?: throw PatchException("Facebook Tag Suggestions Only @: Expected 1 implicit-mention @-gate, found ${gates.size}.")

        val behaviourClass = classDefByOrNull(gate.flagField.definingClass)
            ?: throw PatchException("Facebook Tag Suggestions Only @: Missing behaviour class ${gate.flagField.definingClass}.")
        val boxField = behaviourClass.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == target.definingClass }
            ?: throw PatchException("Facebook Tag Suggestions Only @: Missing box field on ${behaviourClass.type}.")
        if (behaviourClass.type != target.definingClass) {
            mutableClassDefBy(behaviourClass.type).fields.firstOrNull { it.name == boxField.name }?.let { mf ->
                val visMask = (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()
                mf.accessFlags = (mf.accessFlags and visMask) or AccessFlags.PUBLIC.value
            }
        }

        val mut = findMutableFbMethod(target)
        val injectAt = gate.flagReadIdx + 1
        val freeReg = mut.fbFindFreeLocalAt(injectAt, highest = 15)
            ?: throw PatchException("Facebook Tag Suggestions Only @: No free local register <= v15 at $injectAt.")
        mut.addInstructions(
            injectAt,
            """
                iget-object v$freeReg, v${gate.behaviourReg}, ${boxField.definingClass}->${boxField.name}:${boxField.type}
                invoke-static { v${gate.flagReg}, v$freeReg }, $SUPERSET_HOOKS_CLASS->skipImplicitTagSuggestion(ZLjava/lang/Object;)Z
                move-result v${gate.flagReg}
            """.trimIndent(),
        )

        markFacebookFeatureApplied(FacebookFeatureId.TAG_SUGGESTIONS_ONLY_AT)
    }
}

// ==================== 5. Hide Reels Tab Dot ====================

@Suppress("unused")
val facebookHideReelsTabDotPatch = patch(
    name = "Hide the Reels tab dot",
    description = "Clears the unread red dot and counter badge on the Reels/Video navigation tab while leaving other tabs untouched.",
    default = true,
) {
    category(CATEGORY_MEDIA_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookJewelCountHooked()
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_REELS_TAB_DOT)
    }
}

// ==================== 6. Hide Tab Badges ====================

@Suppress("unused")
val facebookHideTabBadgesPatch = patch(
    name = "Hide tab badges",
    description = "Clears red dots and numeric counters across Facebook tabs, the launcher app icon badge, and the profile switcher badge (opt-in).",
    default = false,
) {
    category(CATEGORY_MEDIA_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookJewelCountHooked()

        val sessionDesc = "Lcom/facebook/auth/usersession/FbUserSession;"
        val triStateDesc = "Lcom/facebook/common/util/TriState;"
        val genericBadger = "GenericLauncherBadgesInterface"

        fun isBadgeWrite(m: Method): Boolean =
            m.returnType == triStateDesc && m.parameterTypes.map { it.toString() } == listOf(sessionDesc, "I")

        // 1. Discover launcher badge writer interface via GenericLauncherBadgesInterface
        val genericClasses = mutableListOf<ClassDef>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { it.name == "getAnalyticsName" && methodContainsString(it, genericBadger) }) {
                genericClasses += cd
            }
        }
        val genericWriter = genericClasses.singleOrNull()
            ?: throw PatchException("Facebook Hide Tab Badges: Expected 1 $genericBadger class, found ${genericClasses.size}.")
        val contractDesc = genericWriter.interfaces.singleOrNull()
            ?: throw PatchException("Facebook Hide Tab Badges: ${genericWriter.type} implements ${genericWriter.interfaces.size} interfaces.")

        val writers = mutableListOf<Method>()
        classDefForEach { cd ->
            if (!isClassDefFromZaxor(cd) && contractDesc in cd.interfaces) {
                cd.methods.singleOrNull { isBadgeWrite(it) && it.implementation != null }?.let { writers += it }
            }
        }
        if (writers.isEmpty()) {
            throw PatchException("Facebook Hide Tab Badges: No launcher badge writers found implementing $contractDesc.")
        }
        for (writer in writers) {
            findMutableFbMethod(writer).addInstructions(
                0,
                """
                    invoke-static/range { p2 .. p2 }, $SUPERSET_HOOKS_CLASS->filterLauncherIconBadgeCount(I)I
                    move-result p2
                """.trimIndent(),
            )
        }

        // 2. ProfileSwitcherComponent numeric badge (graceful if refactored)
        val switchers = mutableListOf<ClassDef>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            if (cd.methods.any { it.name == "render" && methodContainsString(it, "ProfileSwitcherComponent") && methodContainsString(it, "9+") }) {
                switchers += cd
            }
        }
        switchers.distinctBy { it.type }.singleOrNull()?.let { sw ->
            val ctor = sw.methods.singleOrNull { m ->
                m.name == "<init>" && m.implementation != null && m.parameterTypes.count { it.toString() == "I" } == 1
            }
            if (ctor != null) {
                var reg = 1
                for (pt in ctor.parameterTypes.map { it.toString() }) {
                    if (pt == "I") break
                    reg += if (pt == "J" || pt == "D") 2 else 1
                }
                findMutableFbMethod(ctor).addInstructions(
                    0,
                    """
                        invoke-static/range { p$reg .. p$reg }, $SUPERSET_HOOKS_CLASS->filterProfileSwitcherCount(I)I
                        move-result p$reg
                    """.trimIndent(),
                )
            }
        }

        markFacebookFeatureApplied(FacebookFeatureId.HIDE_TAB_BADGES)
    }
}

// ==================== 7. Show View Profile on Marketplace Sellers ====================

@Suppress("unused")
val facebookSellerViewProfilePatch = patch(
    name = "Show View profile on Marketplace sellers",
    description = "Forces the contextual_view_header_enabled MobileConfig flag true so every Marketplace seller page shows the View profile button.",
    default = true,
) {
    category(CATEGORY_MEDIA_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val configModuleDesc = "Lcom/facebook/catalyst/modules/mobileconfignative/MobileConfigNativeModule;"
        val namedReads = setOf("getBool", "getBoolWithoutLogging")
        val byIdReads = setOf(
            "getBoolForStableSpec",
            "getBoolWithoutLoggingForStableSpec",
            "getBoolWithContextualId",
            "getBoolWithoutLoggingWithContextualId",
        )

        val moduleClass = classDefByOrNull(configModuleDesc)
            ?: throw PatchException("Facebook Seller View Profile: $configModuleDesc not found.")
        val mutModule = mutableClassDefBy(moduleClass.type)

        val named = mutModule.methods.filter { m ->
            m.name in namedReads &&
                m.returnType == "Z" &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                m.implementation != null
        }
        if (named.map { it.name }.toSet() != namedReads || named.size != namedReads.size) {
            throw PatchException("Facebook Seller View Profile: Expected $namedReads on $configModuleDesc, found ${named.map { it.name }}.")
        }

        val byId = mutModule.methods.filter { m ->
            if (m.name !in byIdReads || m.returnType != "Z" || AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) {
                return@filter false
            }
            val expected = if (m.name.endsWith("WithContextualId")) listOf("D", "D", "Ljava/lang/String;") else listOf("D", "D")
            m.parameterTypes.map { it.toString() } == expected
        }
        if (byId.map { it.name }.toSet() != byIdReads || byId.size != byIdReads.size) {
            throw PatchException("Facebook Seller View Profile: Expected $byIdReads on $configModuleDesc, found ${byId.map { it.name }}.")
        }

        for (m in named) {
            val locals = m.fbLocalRegisterCount()
            if (locals < 1) {
                wrapSellerBoolMethod(mutModule, m, isById = false)
            } else {
                val first = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $SUPERSET_HOOKS_CLASS->answerSellerViewProfileByName(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :zaxor_seller_orig
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_seller_orig", first),
                )
            }
        }

        for (m in byId) {
            if (m.fbLocalRegisterCount() < 1) {
                wrapSellerBoolMethod(mutModule, m, isById = true)
            } else {
                val first = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p4 }, $SUPERSET_HOOKS_CLASS->answerSellerViewProfileBySpec(DD)Z
                        move-result v0
                        if-eqz v0, :zaxor_seller_orig
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_seller_orig", first),
                )
            }
        }

        markFacebookFeatureApplied(FacebookFeatureId.SELLER_VIEW_PROFILE)
    }
}

private fun wrapSellerBoolMethod(owner: MutableClass, original: MutableMethod, isById: Boolean) {
    val delegateName = "zaxorOrig_${original.name}"
    val params = original.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) }
    val paramSig = original.parameterTypes.joinToString("") { it.toString() }
    val paramWords = 1 + original.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }

    // Clone original method body into a private delegate without duplicating @ReactMethod annotations
    val delegate = ImmutableMethod(
        original.definingClass,
        delegateName,
        params,
        original.returnType,
        AccessFlags.PRIVATE.value,
        emptySet(),
        original.hiddenApiRestrictions,
        original.implementation,
    ).toMutable()

    val wrapperImpl = MutableMethodImplementation(paramWords + 1)
    val wrapper = ImmutableMethod(
        original.definingClass,
        original.name,
        params,
        original.returnType,
        original.accessFlags,
        original.annotations,
        original.hiddenApiRestrictions,
        wrapperImpl,
    ).toMutable()

    val lastParam = paramWords - 1
    val hookCall = if (isById) {
        "invoke-static/range { p1 .. p4 }, $SUPERSET_HOOKS_CLASS->answerSellerViewProfileBySpec(DD)Z"
    } else {
        "invoke-static/range { p1 .. p1 }, $SUPERSET_HOOKS_CLASS->answerSellerViewProfileByName(Ljava/lang/String;)Z"
    }
    wrapper.addInstructions(
        0,
        """
            $hookCall
            move-result v0
            if-eqz v0, :zaxor_seller_delegate
            return v0
            :zaxor_seller_delegate
            invoke-direct/range { p0 .. p$lastParam }, ${original.definingClass}->$delegateName($paramSig)Z
            move-result v0
            return v0
        """.trimIndent(),
    )

    owner.methods.remove(original)
    owner.methods.add(delegate)
    owner.methods.add(wrapper)
}

// ==================== 8. Hide the Get Messenger Card ====================

@Suppress("unused")
val facebookHideGetMessengerCardPatch = patch(
    name = "Hide the Get Messenger card",
    description = "Hides the 'Get the Messenger app' upsell banner card at the top of in-app Facebook Chats.",
    default = true,
) {
    category(CATEGORY_MEDIA_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val topBannerTag = "mib-native-dismissible-top-banner"
        val threadListParams = "Lcom/facebook/messaginginblue/inbox/model/params/threadlist/ThreadListParams;"
        val contextDesc = "Landroid/content/Context;"
        val sessionDesc = "Lcom/facebook/auth/usersession/FbUserSession;"

        val questions = mutableListOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            val builderCount = cd.methods.count { m ->
                m.implementation != null &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    !AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                    m.returnType.startsWith("L") &&
                    m.parameterTypes.any { it.toString() == threadListParams } &&
                    methodContainsString(m, topBannerTag)
            }
            if (builderCount != 1) return@classDefForEach
            val showQ = cd.methods.singleOrNull { m ->
                val params = m.parameterTypes.map { it.toString() }
                m.implementation != null &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    !AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    params.size == 6 &&
                    params[0] == contextDesc &&
                    params[1] == sessionDesc &&
                    params[4] == threadListParams
            }
            if (showQ != null) questions += showQ
        }

        val question = questions.singleOrNull()
            ?: throw PatchException("Facebook Hide Get Messenger Card: Expected 1 banner show question, found ${questions.size}.")
        val mut = findMutableFbMethod(question)
        if (mut.fbLocalRegisterCount() < 1) {
            throw PatchException("Facebook Hide Get Messenger Card: ${mut.definingClass}->${mut.name} lacks 1 local register.")
        }
        val first = mut.getInstruction(0)
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->hideGetMessengerCard()Z
                move-result v0
                if-eqz v0, :zaxor_msg_card_show
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_msg_card_show", first),
        )

        markFacebookFeatureApplied(FacebookFeatureId.HIDE_GET_MESSENGER_CARD)
    }
}
