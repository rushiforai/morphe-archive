// patches/src/main/kotlin/app/zaxor/patches/instagram/dm/InstagramDmPrivacySupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Wave M DM, Privacy & Upsell Superset patches for Instagram X0R
// Adapted from SysAdminDoc/HushGram (GPL-3.0) with zero hardcoded obfuscated class names.

package app.zaxor.patches.instagram.dm

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_AI
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_DM
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.FRAGMENT_ACTIVITY
import app.zaxor.patches.instagram.shared.InstagramConstants.SUPERSET_HOOKS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// ==================== 1. Hide Instants ====================

@Suppress("unused")
val hideInstantsPatch = bytecodePatch(
    name = "Hide Instants",
    description = "Hides the Instants quick-photo stack inside Direct Messages by gating its MobileConfig eligibility check.",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val flag1 = 0x81056300001919L
        val flag2 = 0x810c3a00004587L
        val expectedParams = listOf(USER_SESSION, "Z")

        val gates = mutableListOf<Method>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Z" || m.implementation == null) continue
                if (m.parameterTypes.map(CharSequence::toString) != expectedParams) continue
                val wides = m.implementation!!.instructions.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }.toSet()
                if (flag1 in wides && flag2 in wides) gates += m
            }
        }
        val gate = gates.singleOrNull()
            ?: throw PatchException("Instagram Hide Instants: Expected 1 Instants gate, found ${gates.size}.")
        val mut = mutableClassDefBy(gate.definingClass).methods.single {
            it.name == gate.name && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == expectedParams
        }
        if (mut.igLocalCount() < 1) throw PatchException("Instagram Hide Instants: Gate lacks 1 local register.")
        val first = mut.getInstruction(0)
        mut.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->hideInstants()Z
                move-result v0
                if-eqz v0, :zaxor_instants_ask
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_instants_ask", first),
        )
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_INSTANTS)
    }
}

// ==================== 3. Primary and General Tabs ====================

@Suppress("unused")
val inboxTabsPatch = bytecodePatch(
    name = "Primary and General tabs",
    description = "Enables Primary and General inbox sorting tabs on personal accounts via MobileConfig flag override (restart required).",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val flag = 0x81064000001ec6L
        val loads = igFindFlagLoads("Primary and General tabs", flag, "Z")
        if (loads.isEmpty()) {
            throw PatchException("Instagram Primary and General Tabs: No reads found for flag ${flag.toString(16)}.")
        }
        val hook = "$SUPERSET_HOOKS_CLASS->enableInboxTabs(I)Z"
        igAnswerFlagLoads(loads.map { it to hook })
        markInstagramFeatureApplied(InstagramFeatureId.INBOX_TABS)
    }
}

// ==================== 4. Split the Notes Row ====================

@Suppress("unused")
val splitNotesRowPatch = bytecodePatch(
    name = "Split the notes row",
    description = "Splits the top Messages notes tray into separate Instants, Notes, and Stories stacks (restart required).",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val rowFlag = 0x81158300007669L
        val storiesOffFlag = 0x811583000e7676L
        val openerDesc = "Lkotlin/jvm/functions/Function0;"

        val rowLoads = igFindFlagLoads("Split the notes row", rowFlag, "Z")
            .filterNot { it.returnType == "V" && it.parameters.firstOrNull() == FRAGMENT_ACTIVITY && openerDesc in it.parameters }
        if (rowLoads.isEmpty()) {
            throw PatchException("Instagram Split Notes Row: No reads found for flag ${rowFlag.toString(16)}.")
        }
        val storiesLoads = igFindFlagLoads("Split the notes row", storiesOffFlag, "Z")

        val rowHook = "$SUPERSET_HOOKS_CLASS->splitNotesRow(I)Z"
        val storiesHook = "$SUPERSET_HOOKS_CLASS->splitNotesStoriesOff(I)Z"
        igAnswerFlagLoads(rowLoads.map { it to rowHook } + storiesLoads.map { it to storiesHook })
        markInstagramFeatureApplied(InstagramFeatureId.SPLIT_NOTES_ROW)
    }
}

// ==================== 5. Hide the Community Standards Reminder ====================

@Suppress("unused")
val hideKindnessReminderPatch = bytecodePatch(
    name = "Hide the Community Standards reminder",
    description = "Removes the respectful-community reminder banner from the bottom of direct 1-on-1 and public chats.",
    default = true,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val onePersonMarker = "direct_kindness_reminder"
        val publicMarker = "kindness_reminder_public_chat_shown"

        val onePersonHits = mutableListOf<Method>()
        val publicHits = mutableListOf<Method>()

        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null) continue
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                    m.igLoadsString(onePersonMarker)
                ) {
                    onePersonHits += m
                }
                if (m.name == "run" &&
                    m.returnType == "V" &&
                    m.parameterTypes.isEmpty() &&
                    m.igLoadsString(publicMarker)
                ) {
                    publicHits += m
                }
            }
        }

        val onePerson = onePersonHits.singleOrNull()
            ?: throw PatchException("Instagram Kindness Reminder: Expected 1 direct_kindness_reminder method, found ${onePersonHits.size}.")
        val mutOne = mutableClassDefBy(onePerson.definingClass).methods.single {
            it.name == onePerson.name && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
        }
        val flagReg = mutOne.implementation!!.registerCount - 1
        mutOne.addInstructions(
            0,
            """
                invoke-static/range { v$flagReg .. v$flagReg }, $SUPERSET_HOOKS_CLASS->filterKindnessMayShow(I)I
                move-result v$flagReg
            """.trimIndent(),
        )

        val pubRun = publicHits.singleOrNull()
            ?: throw PatchException("Instagram Kindness Reminder: Expected 1 public chat reminder run(), found ${publicHits.size}.")
        val mutPub = mutableClassDefBy(pubRun.definingClass).methods.single {
            it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        val code = mutPub.implementation!!.instructions.toList()
        val loadIdx = code.indices.firstOrNull { igStringLoadedAt(code, it) == publicMarker }
            ?: throw PatchException("Instagram Kindness Reminder: Missing $publicMarker load in run().")
        val readsIdx = if (code.getOrNull(loadIdx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) loadIdx + 2 else loadIdx + 1
        val moveRes = code.getOrNull(readsIdx + 1)
        val cmp = code.getOrNull(readsIdx + 2)
        if (moveRes?.opcode != Opcode.MOVE_RESULT || cmp?.opcode != Opcode.IF_GE) {
            throw PatchException("Instagram Kindness Reminder: Unexpected public chat count comparison shape.")
        }
        val countReg = (moveRes as OneRegisterInstruction).registerA
        mutPub.addInstructions(
            readsIdx + 2,
            """
                invoke-static/range { v$countReg .. v$countReg }, $SUPERSET_HOOKS_CLASS->filterKindnessTimesShown(I)I
                move-result v$countReg
            """.trimIndent(),
        )

        markInstagramFeatureApplied(InstagramFeatureId.HIDE_KINDNESS_REMINDER)
    }
}

// ==================== 6. Hide Instagram Plus Prompts ====================

@Suppress("unused")
val hidePlusUpsellPatch = bytecodePatch(
    name = "Hide Instagram Plus prompts",
    description = "Suppresses Instagram Plus subscription promotional offers across chats, stories, and settings menus.",
    default = true,
) {
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val decision = "eligibility_decision"
        val unavailable = "server_unavailable"
        val fetchQuery = "MetaSubsEntrypointExperienceBatchQuery"
        val snapshotDesc = "Lcom/meta/foa/subs/entrypointexperience/MetaSubsEntrypointExperienceSnapshot;"

        val checks = mutableListOf<Method>()
        val builders = mutableListOf<Method>()

        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            val hasFetch = cd.methods.any { it.implementation != null && it.igLoadsString(fetchQuery) }
            for (m in cd.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                if (m.returnType == "Z" &&
                    m.parameterTypes.firstOrNull()?.toString() == USER_SESSION &&
                    m.igLoadsString(decision) &&
                    m.igLoadsString(unavailable)
                ) {
                    checks += m
                }
                if (hasFetch &&
                    m.returnType.startsWith("L") &&
                    m.returnType != "Ljava/lang/Object;" &&
                    m.parameterTypes.any { it.toString() == snapshotDesc }
                ) {
                    builders += m
                }
            }
        }

        val check = checks.singleOrNull()
            ?: throw PatchException("Instagram Hide Plus Upsell: Expected 1 Plus eligibility check, found ${checks.size}.")
        val mutCheck = mutableClassDefBy(check.definingClass).methods.single {
            it.name == check.name && it.returnType == "Z" &&
                it.parameterTypes.map(Any::toString) == check.parameterTypes.map(Any::toString)
        }
        val checkCode = mutCheck.implementation!!.instructions.toList()
        val rets = checkCode.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN }
        if (rets.isEmpty()) throw PatchException("Instagram Hide Plus Upsell: Check has no boolean returns.")
        for ((idx, insn) in rets.asReversed()) {
            val reg = (insn as OneRegisterInstruction).registerA
            mutCheck.replaceInstruction(
                idx,
                "invoke-static/range { v$reg .. v$reg }, $SUPERSET_HOOKS_CLASS->filterPlusOffer(I)Z",
            )
            mutCheck.addInstructions(
                idx + 1,
                """
                    move-result v$reg
                    return v$reg
                """.trimIndent(),
            )
        }

        val builder = builders.singleOrNull()
            ?: throw PatchException("Instagram Hide Plus Upsell: Expected 1 Plus snapshot builder, found ${builders.size}.")
        val mutBuilder = mutableClassDefBy(builder.definingClass).methods.single {
            it.name == builder.name && it.returnType == builder.returnType &&
                it.parameterTypes.map(Any::toString) == builder.parameterTypes.map(Any::toString)
        }
        if (mutBuilder.igLocalCount() < 1) throw PatchException("Instagram Hide Plus Upsell: Builder lacks 1 local register.")
        val firstB = mutBuilder.getInstruction(0)
        mutBuilder.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->hidePlusOfferBuilder()Z
                move-result v0
                if-eqz v0, :zaxor_plus_build
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_plus_build", firstB),
        )

        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PLUS_UPSELL)
    }
}

// ==================== 7. Skip the Contacts and Location Popups ====================

@Suppress("unused")
val skipSetupPopupsPatch = bytecodePatch(
    name = "Skip the contacts and location popups",
    description = "Skips cold-start Bloks NDX onboarding prompts asking to sync contacts or enable location services while preserving all other Bloks screens.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val screenFetch = "BKDataFetcher.fetch"
        val screenConfig = "Lcom/instagram/bloks/hosting/IgBloksScreenConfig;"
        val openerCtorParams = listOf("Ljava/lang/String;", "Ljava/util/Map;", "Ljava/util/Map;")
        val openParams = listOf("Landroid/content/Context;", screenConfig)
        val objMoves = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

        fun Method.findArgField(argIndex: Int): FieldReference? {
            val code = implementation?.instructions?.toList() ?: return null
            val firstParam = implementation!!.registerCount - parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
            val source = firstParam + parameterTypes.take(argIndex).sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
            val self = firstParam - 1
            val origins = mutableMapOf(source to source, self to self)
            val fields = mutableListOf<FieldReference>()
            for (insn in code) {
                if (insn is OffsetInstruction || insn.opcode in setOf(Opcode.RETURN, Opcode.RETURN_OBJECT, Opcode.RETURN_WIDE, Opcode.RETURN_VOID, Opcode.THROW)) break
                val two = insn as? TwoRegisterInstruction
                if (insn.opcode == Opcode.IPUT_OBJECT && two != null && origins[two.registerA] == source && origins[two.registerB] == self) {
                    ((insn as ReferenceInstruction).reference as? FieldReference)
                        ?.takeIf { it.definingClass == definingClass && it.type == "Ljava/lang/String;" }
                        ?.let { fields += it }
                }
                if (insn.opcode in objMoves && two != null) {
                    val o = origins[two.registerB]
                    if (o == null) origins.remove(two.registerA) else origins[two.registerA] = o
                } else if (insn.opcode.setsRegister()) {
                    (insn as? OneRegisterInstruction)?.let { origins.remove(it.registerA) }
                }
            }
            return fields.singleOrNull()
        }

        // 1. Primary Bloks screen opener
        val openers = mutableListOf<String>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            if (cd.methods.any { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                        m.parameterTypes.map(Any::toString) == openParams &&
                        m.implementation != null && m.igLoadsString(screenFetch)
                }
            ) {
                openers += cd.type
            }
        }
        val openerType = openers.distinct().singleOrNull()
            ?: throw PatchException("Instagram Skip Setup Popups: Expected 1 Bloks opener with $screenFetch, found ${openers.size}.")
        val mutOpener = mutableClassDefBy(openerType)
        val openerCtor = mutOpener.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map(Any::toString) == openerCtorParams
        } ?: throw PatchException("Instagram Skip Setup Popups: Missing (String, Map, Map) constructor on $openerType.")
        val appIdField = openerCtor.findArgField(0)
            ?: throw PatchException("Instagram Skip Setup Popups: Could not resolve Bloks appId field on $openerType.")
        val openMethods = mutOpener.methods.filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                it.parameterTypes.map(Any::toString) == openParams && it.implementation != null
        }
        if (openMethods.isEmpty()) {
            throw PatchException("Instagram Skip Setup Popups: No open(Context, IgBloksScreenConfig)V methods on $openerType.")
        }
        for (m in openMethods) {
            if (m.igLocalCount() < 1) throw PatchException("Instagram Skip Setup Popups: ${m.name} lacks 1 local register.")
            val self = m.implementation!!.registerCount - 3
            val first = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, v$self
                    iget-object v0, v0, $appIdField
                    invoke-static { v0 }, $SUPERSET_HOOKS_CLASS->skipSetupPopup(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :zaxor_bloks_open
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_bloks_open", first),
            )
        }

        // 2. Direct CDS bottom-sheet presenter (also skip if NDX arrives via CDS action)
        val presenterMarkers = listOf("FragmentActivity is required to open CDS bottom sheet", "foa_bottom_sheet_config", "cds_bloks")
        val presenters = mutableListOf<Method>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                val p = m.parameterTypes.map(Any::toString)
                if (AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && m.implementation != null &&
                    p.size == 6 && p[0] == "Landroid/content/Context;" && p[2] == screenConfig && p[5] == "I" &&
                    listOf(1, 3, 4).all { p[it].startsWith("L") } &&
                    presenterMarkers.all { m.igLoadsString(it) }
                ) {
                    presenters += m
                }
            }
        }
        presenters.singleOrNull()?.let { pres ->
            val modelType = pres.parameterTypes[1].toString()
            val modelClass = classDefByOrNull(modelType)
            val modelCtor = modelClass?.methods?.singleOrNull { m ->
                val p = m.parameterTypes.map(Any::toString)
                m.name == "<init>" && m.returnType == "V" && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    p.size == 19 && p[0] == "Landroid/util/SparseArray;" && p[3] == "Ljava/lang/Object;" &&
                    p.subList(4, 8) == List(4) { "Ljava/lang/String;" } &&
                    p.subList(13, 19) == listOf("I", "I", "J", "J", "Z", "Z")
            }
            val cdsAppIdField = modelCtor?.findArgField(5)
            if (cdsAppIdField != null && pres.igLocalCount() >= 1) {
                // Ensure cross-class iget-object visibility is PUBLIC so ART never throws IllegalAccessError.
                if (pres.definingClass != modelType) {
                    mutableClassDefBy(modelType).fields.firstOrNull { it.name == cdsAppIdField.name }?.let { mf ->
                        val mask = (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()
                        mf.accessFlags = (mf.accessFlags and mask) or AccessFlags.PUBLIC.value
                    }
                }
                val mutPres = mutableClassDefBy(pres.definingClass).methods.single {
                    it.name == pres.name && it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == pres.parameterTypes.map(Any::toString)
                }
                val modelReg = mutPres.implementation!!.registerCount - 5
                val firstP = mutPres.getInstruction(0)
                mutPres.addInstructionsWithLabels(
                    0,
                    """
                        move-object/from16 v0, v$modelReg
                        if-eqz v0, :zaxor_cds_open
                        iget-object v0, v0, $cdsAppIdField
                        invoke-static { v0 }, $SUPERSET_HOOKS_CLASS->skipSetupPopup(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :zaxor_cds_open
                        return-void
                    """.trimIndent(),
                    ExternalLabel("zaxor_cds_open", firstP),
                )
            }
        }

        markInstagramFeatureApplied(InstagramFeatureId.SKIP_SETUP_POPUPS)
    }
}
