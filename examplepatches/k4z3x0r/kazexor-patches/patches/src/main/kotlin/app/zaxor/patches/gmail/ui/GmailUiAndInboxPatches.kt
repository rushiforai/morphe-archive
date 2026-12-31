/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/gmail/ui/GmailUiAndInboxPatches.kt
// Kotlin / Morphe Patcher 2.7 / Gmail Hide AI, Hide Upsells, Black Theme, Extra Compact List, Mark as Read & App Name
// Portions derived from https://github.com/bearinmindcat/morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.gmail.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.gmail.settings.gmailSettingsMenuPatch
import app.zaxor.patches.gmail.shared.GmailConstants.AVATARS_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_INBOX
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_SYSTEM
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_UI
import app.zaxor.patches.gmail.shared.GmailConstants.COMPATIBILITY_GMAIL
import app.zaxor.patches.gmail.shared.GmailConstants.EXTENSION_MPE
import app.zaxor.patches.gmail.shared.GmailConstants.HOOKS_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.MARK_READ_CLASS
import app.zaxor.patches.gmail.shared.GmailFeatureId
import app.zaxor.patches.gmail.shared.addGmailInstructionsAtLabel
import app.zaxor.patches.gmail.shared.gmailClassLogging
import app.zaxor.patches.gmail.shared.gmailClassesLogging
import app.zaxor.patches.gmail.shared.gmailLocalRegisterCount
import app.zaxor.patches.gmail.shared.gmailMethodsUsing
import app.zaxor.patches.gmail.shared.gmailMutable
import app.zaxor.patches.gmail.shared.gmailSignature
import app.zaxor.patches.gmail.shared.gmailSingle
import app.zaxor.patches.gmail.shared.gmailStringOrNull
import app.zaxor.patches.gmail.shared.hookGmailEarlyReturnBool
import app.zaxor.patches.gmail.shared.hookGmailEarlyReturnNull
import app.zaxor.patches.gmail.shared.hookGmailEarlyReturnVoid
import app.zaxor.patches.gmail.shared.isOwnGmailExtension
import app.zaxor.patches.gmail.shared.markGmailFeatureApplied
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element
import java.io.File

// ---------------------------------------------------------------------------
// 1. Hide AI (Gemini, Help me write, Polish, Summaries, AI Inbox, Meet Gemini)
// ---------------------------------------------------------------------------
private const val ELIGIBILITY_FIELDS =
    "userTypeForFeedback;aiInboxLifecycleState;aiSearchOverviewLifecycleState;adHocSchedulingV2Eligibility;" +
        "addToCalendarEligibility;aiInboxEligibility;aiSearchOverviewEligibility;contextualSmartReplyEligibility;" +
        "helpMeWriteEligibility;proofreadEligibility;schedulingIntentDetectionEligibility;sidekickEligibility;" +
        "summarizationEligibility;voiceHmwEligibility;voiceLiveEligibility"

private val AI_FEATURES = listOf(
    "aiInboxEligibility", "aiSearchOverviewEligibility", "contextualSmartReplyEligibility", "helpMeWriteEligibility",
    "proofreadEligibility", "sidekickEligibility", "summarizationEligibility", "voiceHmwEligibility", "voiceLiveEligibility",
)

private const val SIDEKICK_CHECKER = "com/google/android/apps/gmail/features/sidekick/impl/SidekickEligibilityCheckerImpl"
private const val SEARCH_ENTRY_POINTS = "Action view for open_search_sidekick_entry_point should not be null"
private const val CONVERSATION_FRAGMENT = "com/android/mail/ui/AbstractConversationViewFragment"
private const val ACTION_BAR_CONTROLLER = "com/android/mail/ui/ActionBarController"
private const val MEET_GEMINI_BUTTON = "sidekick_entry_button_clicked"
private const val GMAIL_ACCOUNT = "Lcom/google/android/apps/gmail/libraries/accounts/android/GmailAndroidAccount;"
private const val LISTENABLE_FUTURE = "Lcom/google/common/util/concurrent/ListenableFuture;"
private const val MENU_ITEM = "Landroid/view/MenuItem;"

@Suppress("unused")
val gmailHideAiPatch = bytecodePatch(
    name = "Hide AI",
    description = "Hides Gemini, Help me write, Polish, summaries, AI inbox, search/toolbar/Meet Gemini buttons while keeping scheduling & calendar detection (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_INBOX)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.HIDE_AI)
        val anchors = gmailMethodsUsing(setOf(ELIGIBILITY_FIELDS, SEARCH_ENTRY_POINTS, MEET_GEMINI_BUTTON))

        // 1. GenAiEligibilityInfo constructor
        val info = anchors.gmailSingle(ELIGIBILITY_FIELDS, "GenAI eligibility info").classDef
        val names = ELIGIBILITY_FIELDS.split(';')
        val constructor = info.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == names.size }
            ?: throw PatchException("Gmail Hide AI: GenAI eligibility info no longer has a ${names.size}-value constructor")
        val eligibility = constructor.parameterTypes[names.indexOf("helpMeWriteEligibility")].toString()
        val ineligible = classDefBy(eligibility).fields.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.type == eligibility
        }.singleOrNull() ?: throw PatchException("Gmail Hide AI: $eligibility no longer has one static ineligible value")
        mutableClassDefBy(info.type).methods.single { it.name == "<init>" && it.parameterTypes.size == names.size }.apply {
            val smali = AI_FEATURES.joinToString("\n") { name ->
                val index = names.indexOf(name)
                if (parameterTypes[index].toString() != eligibility) {
                    throw PatchException("Gmail Hide AI: $name is no longer a feature eligibility")
                }
                "sget-object p${index + 1}, $eligibility->${ineligible.name}:$eligibility"
            }
            if (gmailLocalRegisterCount() >= 1) {
                val orig = implementation!!.instructions.first()
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isHideAiActive()Z
                        move-result v0
                        if-eqz v0, :zaxor_gmail_ai_orig
                        $smali
                    """.trimIndent(),
                    ExternalLabel("zaxor_gmail_ai_orig", orig),
                )
            } else {
                addInstructions(0, smali)
            }
        }

        // 2. SidekickEligibilityCheckerImpl
        val checker = gmailClassLogging(SIDEKICK_CHECKER)
        val sidekickFuture = checker.methods.singleOrNull {
            AccessFlags.PRIVATE.isSet(it.accessFlags) && it.returnType == LISTENABLE_FUTURE &&
                it.parameterTypes.map(CharSequence::toString) == listOf(GMAIL_ACCOUNT)
        } ?: throw PatchException("Gmail Hide AI: side panel check no longer has its per-account future")
        mutableClassDefBy(checker.type).methods.single {
            it.name == sidekickFuture.name && it.returnType == LISTENABLE_FUTURE
        }.apply {
            val instructions = implementation!!.instructions.toList()
            val isGoogle = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as ReferenceInstruction).reference as MethodReference).gmailSignature() == "(${GMAIL_ACCOUNT}Z)Z"
            }
            val move = instructions.getOrNull(isGoogle + 1)
            val branch = instructions.getOrNull(isGoogle + 2)
            if (isGoogle < 0 || move?.opcode != Opcode.MOVE_RESULT || branch?.opcode != Opcode.IF_NEZ) {
                throw PatchException("Gmail Hide AI: side panel check no longer starts with Google account test")
            }
            val reg = (move as OneRegisterInstruction).registerA
            addInstructions(
                isGoogle + 2,
                """
                    invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->filterHideAiBool(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // 3. Search bar Gemini button state test
        val entryPoints = anchors[SEARCH_ENTRY_POINTS].orEmpty()
            .ifEmpty { throw PatchException("Gmail Hide AI: search bar entry points not found") }
        val stateTypes = entryPoints.flatMap { found ->
            found.method.implementation!!.instructions.mapNotNull { insn ->
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                    ?.takeIf { insn.opcode == Opcode.IGET_BOOLEAN }?.definingClass
            }
        }.toSet().filter { type ->
            classDefByOrNull(type)?.methods?.any {
                it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z", "Z", "Z")
            } == true
        }
        val state = stateTypes.singleOrNull()
            ?: throw PatchException("Gmail Hide AI: search bar Gemini state not found: $stateTypes")
        val tests = mutableSetOf<String>()
        classDefForEach { c ->
            if (isOwnGmailExtension(c.type)) return@classDefForEach
            for (m in c.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if (code.none { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)
                            ?.let { it.definingClass == state && it.name == "<init>" } == true
                    }
                ) continue
                for (insn in code) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL && ref.returnType == "Z" &&
                        ref.parameterTypes.size == 2 && ref.parameterTypes[1].toString() == "Z"
                    ) {
                        tests += "${ref.definingClass}->${ref.name}${ref.gmailSignature()}"
                    }
                }
            }
        }
        val test = tests.singleOrNull() ?: throw PatchException("Gmail Hide AI: search bar test not found: $tests")
        val (testClass, testRest) = test.split("->")
        mutableClassDefBy(testClass).methods.single {
            "${it.name}${it.parameterTypes.joinToString("", "(", ")")}${it.returnType}" == testRest
        }.apply {
            if (implementation!!.registerCount < 4) throw PatchException("Gmail Hide AI: search test has no free register")
            if (!hookGmailEarlyReturnBool(this, "isHideAiActive", false)) {
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }
        }

        // 4. Open conversation toolbar Gemini button
        val fragment = gmailClassLogging(CONVERSATION_FRAGMENT)
        val toolbarTest = fragment.methods.filter {
            it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }.singleOrNull() ?: throw PatchException("Gmail Hide AI: conversation Gemini (Z)Z test not found")
        mutableClassDefBy(fragment.type).methods.single {
            it.name == toolbarTest.name && it.returnType == "Z" && it.parameterTypes.size == 1
        }.apply {
            if (implementation!!.registerCount < 3) throw PatchException("Gmail Hide AI: conversation test has no free register")
            if (!hookGmailEarlyReturnBool(this, "isHideAiActive", false)) {
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }
        }
        val controller = gmailClassLogging(ACTION_BAR_CONTROLLER)
        fun Method.callsMenuItem(name: String) = implementation?.instructions?.any { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)
                ?.let { it.definingClass == MENU_ITEM && it.name == name } == true
        } == true
        val show = controller.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                it.callsMenuItem("setVisible") && it.callsMenuItem("setEnabled")
        }.singleOrNull() ?: throw PatchException("Gmail Hide AI: action bar Gemini switch not found")
        mutableClassDefBy(controller.type).methods.single {
            it.name == show.name && it.parameterTypes.size == 1 && it.returnType == "V"
        }.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->filterHideAiBool(Z)Z
                move-result p1
            """.trimIndent(),
        )

        // 5. Meet Ask Gemini button
        val meetButton = anchors.gmailSingle(MEET_GEMINI_BUTTON, "Meet's Ask Gemini button").classDef
        val bind = meetButton.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        }.singleOrNull() ?: throw PatchException("Gmail Hide AI: Meet Ask Gemini (ZZ)V bind not found")
        mutableClassDefBy(meetButton.type).methods.single {
            it.name == bind.name && it.parameterTypes.size == 2 && it.returnType == "V"
        }.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->filterHideAiBool(Z)Z
                move-result p1
                invoke-static/range { p2 .. p2 }, $HOOKS_CLASS->filterHideAiBool(Z)Z
                move-result p2
            """.trimIndent(),
        )
    }
}

// ---------------------------------------------------------------------------
// 2. Hide Upsells (Dismissible storage banners, Google One, Gemini & Workspace offers)
// ---------------------------------------------------------------------------
private const val DISMISSIBLE_STORAGE_BANNER =
    "Lcom/google/android/apps/gmail/libraries/storagealerts/impl/StorageAlertsDismissibleBannerImpl;"
private const val GEMINI_UPSELL =
    "com/google/android/apps/gmail/featurelibraries/gemnovaupsell/impl/GemnovaUpsellImpl"
private const val WORKSPACE_OFFERS = "Failed to get recommendation manager"

@Suppress("unused")
val gmailHideUpsellsPatch = bytecodePatch(
    name = "Hide upsells",
    description = "Hides dismissible storage nags, Google One storage cards, Gemini AI Pro promos, and Workspace offers while preserving critical storage-full alerts (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_INBOX)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.HIDE_UPSELLS)

        // 1. Dismissible storage banner (non-dismissible full storage alert stays intact)
        mutableClassDefBy(DISMISSIBLE_STORAGE_BANNER).methods.filter {
            it.returnType == "V" && it.parameterTypes.size == 2 &&
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.name != "<init>"
        }.let { binds ->
            val bind = binds.singleOrNull()
                ?: throw PatchException("Gmail Hide upsells: expected one storage banner bind, found ${binds.size}")
            val state = bind.parameterTypes[0].toString()
            val instructions = bind.implementation!!.instructions.toList()
            val parameter = bind.gmailLocalRegisterCount() + 1
            val read = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.IGET_OBJECT && (insn as TwoRegisterInstruction).registerB == parameter &&
                    ((insn as ReferenceInstruction).reference as FieldReference).definingClass == state
            }
            if (read < 0) throw PatchException("Gmail Hide upsells: storage banner bind no longer reads state first")
            val register = (instructions[read] as TwoRegisterInstruction).registerA
            if (register > 15) throw PatchException("Gmail Hide upsells: storage banner register v$register out of range")
            val nextInsn = instructions.getOrNull(read + 1)
            val freeLocal = if (bind.gmailLocalRegisterCount() >= 1) {
                (0 until bind.gmailLocalRegisterCount()).firstOrNull { it != register && it <= 15 }
            } else null
            if (nextInsn != null && freeLocal != null) {
                bind.addInstructionsWithLabels(
                    read + 1,
                    """
                        invoke-static {}, $HOOKS_CLASS->isHideUpsellsActive()Z
                        move-result v$freeLocal
                        if-eqz v$freeLocal, :zaxor_keep_storage_banner
                        const/4 v$register, 0x0
                    """.trimIndent(),
                    ExternalLabel("zaxor_keep_storage_banner", nextInsn),
                )
            } else {
                bind.addInstruction(read + 1, "const/4 v$register, 0x0")
            }
        }

        // 2. Account menu storage card
        val cardTitle = resourceId(ResourceType.STRING, "og_bento_storage_card_title").toInt()
        val cards = mutableListOf<Pair<String, String>>()
        classDefForEach { c ->
            if (isOwnGmailExtension(c.type)) return@classDefForEach
            for (m in c.methods) {
                if (m.parameterTypes.isNotEmpty() || !m.returnType.startsWith("L")) continue
                if (m.implementation?.instructions?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == cardTitle } == true) {
                    cards += c.type to m.name
                }
            }
        }
        val (cardClass, cardMethod) = cards.singleOrNull()
            ?: throw PatchException("Gmail Hide upsells: account menu storage card builder count=${cards.size}")
        mutableClassDefBy(cardClass).methods.single { it.name == cardMethod && it.parameterTypes.isEmpty() }.apply {
            if (implementation!!.registerCount < 2) throw PatchException("Gmail Hide upsells: storage card builder has no free register")
            if (!hookGmailEarlyReturnNull(this, "isHideUpsellsActive")) {
                addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
            }
        }

        // 3. Google AI Pro (Gemini) upsell banner & card
        val upsell = gmailClassesLogging(GEMINI_UPSELL).singleOrNull()
            ?: throw PatchException("Gmail Hide upsells: Gemini upsell class not found")
        val banner = upsell.methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/ViewStub;", GMAIL_ACCOUNT)
        }
        val card = upsell.methods.filter {
            it.returnType == "V" && it.parameterTypes.size == 5 && it.parameterTypes[0].toString() == GMAIL_ACCOUNT
        }
        if (banner.size != 1 || card.size != 1) {
            throw PatchException("Gmail Hide upsells: Gemini upsell banner=${banner.size}, card=${card.size}")
        }
        mutableClassDefBy(upsell.type).methods
            .filter {
                (it.name == banner.single().name && it.parameterTypes == banner.single().parameterTypes) ||
                    (it.name == card.single().name && it.parameterTypes == card.single().parameterTypes)
            }
            .also { if (it.size != 2) throw PatchException("Gmail Hide upsells: Gemini upsell methods changed") }
            .forEach { method ->
                if (!hookGmailEarlyReturnVoid(method, "isHideUpsellsActive")) {
                    method.addInstructions(0, "return-void")
                }
            }

        // 4. Account menu Workspace offers
        val anchors = gmailMethodsUsing(setOf(WORKSPACE_OFFERS))
        val offers = anchors[WORKSPACE_OFFERS].orEmpty().filter {
            it.method.parameterTypes.size == 2 && it.method.parameterTypes[0].toString() == "Landroid/accounts/Account;"
        }.singleOrNull() ?: throw PatchException("Gmail Hide upsells: Workspace offers builder not found")
        val code = offers.method.implementation!!.instructions.toList()
        val failure = code.indexOfFirst { it.gmailStringOrNull() == WORKSPACE_OFFERS }
        val listType = code.drop(failure).firstNotNullOfOrNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                insn.opcode == Opcode.INVOKE_DIRECT && it.name == "<init>" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
            }?.definingClass
        } ?: throw PatchException("Gmail Hide upsells: Workspace offers empty list ctor not found")
        if (code.drop(failure).none { (it as? ReferenceInstruction)?.reference.let { r -> r is TypeReference && r.type == listType } }) {
            throw PatchException("Gmail Hide upsells: Workspace offers empty list allocation missing")
        }
        gmailMutable(offers).apply {
            if (implementation!!.registerCount < 4) {
                throw PatchException("Gmail Hide upsells: Workspace offers has no free registers")
            }
            val orig = implementation!!.instructions.first()
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->isHideUpsellsActive()Z
                    move-result v0
                    if-eqz v0, :zaxor_gmail_ws_orig
                    new-instance v0, $listType
                    sget-object v1, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;
                    invoke-direct { v0, v1 }, $listType-><init>(Ljava/util/List;)V
                    return-object v0
                """.trimIndent(),
                ExternalLabel("zaxor_gmail_ws_orig", orig),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Pure Black AMOLED Theme
// ---------------------------------------------------------------------------
private val BLACK_ROLES = linkedMapOf(
    "background" to "000000",
    "surface" to "000000",
    "surface_dim" to "000000",
    "surface_container_lowest" to "000000",
    "surface_container_low" to "000000",
    "surface_container" to "000000",
    "surface_container_high" to "1a1a1a",
    "surface_container_highest" to "222222",
    "surface_bright" to "2a2a2a",
)
private val DARK_FAMILIES = listOf(
    "gm3_sys_color_dark_", "gm3_sys_color_dynamic_dark_",
    "m3_sys_color_dark_", "m3_sys_color_dynamic_dark_", "gm_sys_color_dark_",
)
private val DARK_OTHERS = mapOf(
    "design_dark_default_color_background" to "000000",
    "design_dark_default_color_surface" to "000000",
    "gm3_legacy_sys_color_dark_background" to "000000",
    "sud_system_background_dark" to "000000",
    "sud_system_surface_dark" to "000000",
    "sud_system_surface_dim_dark" to "000000",
    "sud_system_surface_container_lowest_dark" to "000000",
)
private val DARK_NIGHT_ONLY = mapOf(
    "ag_white" to "000000",
    "material_grey_white_1000" to "000000",
    "survey_surface_color" to "000000",
    "tasks_taskBackground" to "000000",
)
private val BLACK_CSS_FILES = listOf("assets/conv.css", "assets/compose.css")
private const val DARK_CSS_BLOCK = "@media (prefers-color-scheme:dark){:root{"

private fun resolveBlackRole(name: String, night: Boolean): String? {
    if (night) DARK_NIGHT_ONLY[name]?.let { return it }
    DARK_OTHERS[name]?.let { return it }
    for (family in DARK_FAMILIES) {
        if (name.startsWith(family)) return BLACK_ROLES[name.removePrefix(family)]
    }
    return null
}

private val gmailBlackThemeResourcePatch: ResourcePatch = resourcePatch {
    execute {
        decode("res/values*/colors.xml")
        var colours = 0
        val res = this["res"]
        for (dir in res.listFiles()!!.filter { it.isDirectory && it.name.startsWith("values") }) {
            if (!File(dir, "colors.xml").isFile) continue
            document("res/${dir.name}/colors.xml").use { xml ->
                val list = xml.getElementsByTagName("color")
                for (i in 0 until list.length) {
                    val colour = list.item(i) as Element
                    val value = resolveBlackRole(colour.getAttribute("name"), "night" in dir.name) ?: continue
                    colour.textContent = "#ff$value"
                    colours++
                }
            }
        }

        var sheets = 0
        for (path in BLACK_CSS_FILES) {
            val file = get(path)
            if (!file.exists()) throw PatchException("Gmail Black theme: $path not found")
            val css = file.readText()
            val start = css.indexOf(DARK_CSS_BLOCK)
            if (start < 0) throw PatchException("Gmail Black theme: $path has no dark block")
            val end = css.indexOf('}', start + DARK_CSS_BLOCK.length)
            var block = css.substring(start, end)
            for ((role, value) in BLACK_ROLES) {
                block = block.replace(
                    Regex("(--md-sys-color-${role.replace('_', '-')}:)#[0-9a-fA-F]+(?=[;}]|$)"),
                    "$1#$value",
                )
            }
            if (block == css.substring(start, end)) throw PatchException("Gmail Black theme: $path had no dark surface rules")
            file.writeText(css.substring(0, start) + block + css.substring(end))
            sheets++
        }

        if (colours < 50 || sheets != BLACK_CSS_FILES.size) {
            throw PatchException("Gmail Black theme: only $colours colours and $sheets stylesheets blackened")
        }
    }
}

@Suppress("unused")
val gmailBlackThemePatch = bytecodePatch(
    name = "Black theme",
    description = "Pure #000000 AMOLED dark mode for Gmail Material 3 surfaces and message WebView stylesheets (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_UI)
    dependsOn(gmailSettingsMenuPatch, gmailBlackThemeResourcePatch)

    execute {
        markGmailFeatureApplied(GmailFeatureId.BLACK_THEME)
    }
}

// ---------------------------------------------------------------------------
// 4. Extra Compact List & Live-Toggleable Square Sender Avatars
// ---------------------------------------------------------------------------
private const val PICTURE_ROW = "res/layout/conversation_item_view.xml"
private const val COMPACT_ROW = "res/layout/conversation_item_view_compact.xml"
private const val DIMENS = "res/values/dimens.xml"
private const val LINE_GAP = "conv_list_item_details_padding_top"
private const val CANVAS_TYPE = "Landroid/graphics/Canvas;"

private val COMPACT_SPACING = mapOf(
    PICTURE_ROW to mapOf(
        null to mapOf("android:paddingBottom" to "6.0dip", "android:minHeight" to "48.0dip"),
        "contact_image" to mapOf(
            "android:layout_width" to "64.0dip", "android:layout_height" to "48.0dip",
            "android:paddingTop" to "6.0dip", "android:paddingBottom" to "6.0dip", "android:paddingEnd" to "12.0dip",
        ),
        "senders" to mapOf("android:layout_marginTop" to "6.0dip"),
        "attachment_chips" to mapOf("android:paddingTop" to "4.0dip"),
    ),
    COMPACT_ROW to mapOf(
        null to mapOf("android:paddingBottom" to "3.0dip", "android:minHeight" to "44.0dip"),
        "compact_checkbox" to mapOf("android:layout_height" to "40.0dip", "android:paddingTop" to "4.0dip"),
        "senders" to mapOf("android:layout_marginTop" to "4.0dip"),
        "subject" to mapOf("android:layout_marginTop" to "2.0dip"),
        "star" to mapOf("android:layout_height" to "20.0dip"),
    ),
)

private val gmailCompactRowResourcePatch: ResourcePatch = resourcePatch {
    execute {
        decode(PICTURE_ROW, COMPACT_ROW, DIMENS)
        for ((file, views) in COMPACT_SPACING) {
            document(file).use { xml ->
                val root = xml.documentElement
                val all = xml.getElementsByTagName("*").let { list -> (0 until list.length).map { list.item(it) as Element } }
                fun view(id: String) = all.singleOrNull { it.getAttribute("android:id").substringAfter('/') == id }
                    ?: throw PatchException("Gmail Extra compact: $file missing id $id")
                for ((id, attributes) in views) {
                    val element = if (id == null) root else view(id)
                    for ((name, value) in attributes) {
                        if (!element.hasAttribute(name)) throw PatchException("Gmail Extra compact: $file missing $name on ${id ?: "root"}")
                        element.setAttribute(name, value)
                    }
                }
                if (file == COMPACT_ROW) {
                    val star = view("star")
                    val below = (0 until star.attributes.length).map { star.attributes.item(it).nodeName }
                        .singleOrNull { it.endsWith(":layout_constraintTop_toBottomOf") }
                        ?: throw PatchException("Gmail Extra compact: $file star constraint changed")
                    val appNs = below.substringBefore(':')
                    star.removeAttribute(below)
                    star.setAttribute("$appNs:layout_constraintTop_toTopOf", "@id/subject")
                    star.setAttribute("$appNs:layout_constraintBottom_toBottomOf", "@id/subject")
                }
            }
        }
        document(DIMENS).use { xml ->
            val dimens = xml.getElementsByTagName("dimen").let { list -> (0 until list.length).map { list.item(it) as Element } }
            val gap = dimens.singleOrNull { it.getAttribute("name") == LINE_GAP }
                ?: throw PatchException("Gmail Extra compact: $DIMENS missing $LINE_GAP")
            gap.textContent = "1.0dip"
        }
    }
}

private fun isCanvasDrawCircle(insn: Instruction): Boolean {
    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: return false
    return ref.definingClass == CANVAS_TYPE && ref.name == "drawCircle" &&
        ref.parameterTypes.map(CharSequence::toString) == listOf("F", "F", "F", "Landroid/graphics/Paint;")
}

private val gmailSquareAvatarsBytecodePatch: BytecodePatch = bytecodePatch {
    extendWith(EXTENSION_MPE)

    execute {
        if (gmailExtraCompactListPatch.options["squareAvatars"]?.value != true) return@execute
        markGmailFeatureApplied(GmailFeatureId.SQUARE_AVATARS)
        val candidates = mutableListOf<String>()
        classDefForEach { c ->
            if (c.superclass != "Landroid/graphics/drawable/Drawable;" || !AccessFlags.ABSTRACT.isSet(c.accessFlags)) return@classDefForEach
            val helper = c.methods.any { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf(CANVAS_TYPE, "Landroid/graphics/Rect;", "Landroid/graphics/Paint;") &&
                    m.implementation?.instructions?.any { isCanvasDrawCircle(it) } == true
            }
            val shader = c.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.NEW_INSTANCE &&
                        (insn as ReferenceInstruction).reference.toString() == "Landroid/graphics/BitmapShader;"
                } == true
            }
            if (helper && shader) candidates += c.type
        }
        val type = candidates.singleOrNull()
            ?: throw PatchException("Gmail Square avatars: expected 1 sender drawable, found ${candidates.size}")
        var replaced = 0
        for (method in mutableClassDefBy(type).methods) {
            val code = method.implementation?.instructions?.toList() ?: continue
            for ((index, insn) in code.withIndex()) {
                if (!isCanvasDrawCircle(insn)) continue
                val target = "$AVATARS_CLASS->drawCircle(${CANVAS_TYPE}FFFLandroid/graphics/Paint;)V"
                val smali = if (insn is RegisterRangeInstruction) {
                    "invoke-static/range { v${insn.startRegister} .. v${insn.startRegister + 4} }, $target"
                } else {
                    val call = insn as Instruction35c
                    "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}, v${call.registerG} }, $target"
                }
                method.replaceInstruction(index, smali)
                replaced++
            }
        }
        if (replaced != 2) throw PatchException("Gmail Square avatars: expected 2 circles, found $replaced")
    }
}

@Suppress("unused")
val gmailExtraCompactListPatch: BytecodePatch = bytecodePatch(
    name = "Extra compact list",
    description = "Tightens the conversation list across all densities so more mail fits on screen, with optional live-toggleable square avatars (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_UI)
    dependsOn(gmailSettingsMenuPatch, gmailCompactRowResourcePatch, gmailSquareAvatarsBytecodePatch)

    booleanOption(
        key = "squareAvatars",
        default = false,
        title = "Square sender pictures",
        description = "Sender pictures in the conversation list as classic rounded squares (live-toggleable in Aurora Hub).",
    )

    execute {
        markGmailFeatureApplied(GmailFeatureId.EXTRA_COMPACT_LIST)
    }
}

// ---------------------------------------------------------------------------
// 5. Mark as Read in Notifications (Exchange, IMAP & POP3)
// ---------------------------------------------------------------------------
private const val NOTIFICATIONS_HANDLER = "com/android/mail/utils/NonGoogleAccountNotificationsHandler"
private const val NOTIFICATION_ACTION = "Lcom/android/mail/utils/NonGoogleAccountNotificationActionUtils\$NotificationAction;"
private const val LEGACY_ACCOUNT = "Lcom/google/android/apps/gmail/libraries/accounts/legacy/Account;"
private const val CONVERSATION = "Lcom/android/mail/providers/Conversation;"
private const val FOLDER = "Lcom/android/mail/providers/Folder;"
private const val UNDO_TIMEOUT = "com.android.mail.action.notification.UNDO_TIMEOUT"
private const val MARK_READ_ACTION = "com.android.mail.action.MARK_READ_RESEND_NOTIFICATIONS"
private const val MAIL_SERVICE = "Lcom/google/android/apps/gmail/libraries/intent/GmailIntentService;"

@Suppress("unused")
val gmailMarkAsReadNotificationPatch = bytecodePatch(
    name = "Mark as read in notifications",
    description = "Live-toggleably adds a native Mark as read button to new-mail notifications for Exchange, IMAP, and POP3 accounts (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_INBOX)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.MARK_AS_READ_NOTIFICATION)
        val handlers = gmailMethodsUsing(setOf(MARK_READ_ACTION))[MARK_READ_ACTION].orEmpty().map { it.type }.toSet()
        val chain = generateSequence(MAIL_SERVICE) { classDefByOrNull(it)?.superclass }.toList()
        if (chain.none { it in handlers }) {
            throw PatchException("Gmail Mark as read: $MAIL_SERVICE no longer handles $MARK_READ_ACTION")
        }

        val undo = gmailMethodsUsing(setOf(UNDO_TIMEOUT))[UNDO_TIMEOUT].orEmpty()
            .filter { it.method.returnType == "Landroid/app/PendingIntent;" }
            .singleOrNull() ?: throw PatchException("Gmail Mark as read: undo-timeout PendingIntent builder not found")
        val uriField = undo.method.implementation!!.instructions.mapNotNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                insn.opcode == Opcode.IGET_OBJECT && it.definingClass == CONVERSATION && it.type == "Landroid/net/Uri;"
            }
        }.distinct().singleOrNull()
            ?: throw PatchException("Gmail Mark as read: conversation Uri field not found")

        val action = mutableClassDefBy(NOTIFICATION_ACTION)
        val constructor = action.methods.singleOrNull { m ->
            m.name == "<init>" && m.parameterTypes.map(CharSequence::toString).let { p ->
                p.size == 8 && p[1] == LEGACY_ACCOUNT && p[2] == CONVERSATION &&
                    p[4] == FOLDER && p.subList(5, 8) == listOf("J", "I", "I")
            }
        } ?: throw PatchException("Gmail Mark as read: NotificationAction constructor shape changed")
        val accountField = constructor.implementation!!.instructions.mapNotNull { insn ->
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf {
                insn.opcode == Opcode.IPUT_OBJECT && it.definingClass == NOTIFICATION_ACTION && it.type == LEGACY_ACCOUNT
            }
        }.singleOrNull() ?: throw PatchException("Gmail Mark as read: NotificationAction account field not found")

        if (constructor.implementation!!.registerCount != 10) {
            throw PatchException("Gmail Mark as read: NotificationAction registerCount changed")
        }
        // Verify p0 (this), p3 (conversation), p5 (folder), and p9 (notification id = param index 8) are never clobbered
        if (isParamRegisterClobbered(constructor, 0, 3, 5, 8)) {
            throw PatchException("Gmail Mark as read: NotificationAction clobbered required parameter registers")
        }
        val returns = constructor.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
        if (returns.size != 1) {
            throw PatchException("Gmail Mark as read: expected 1 return in NotificationAction.<init>, found ${returns.size}")
        }
        constructor.addGmailInstructionsAtLabel(
            returns.single(),
            """
                iget-object p1, p0, $NOTIFICATION_ACTION->${accountField.name}:$LEGACY_ACCOUNT
                iget-object p2, p3, $CONVERSATION->${uriField.name}:Landroid/net/Uri;
                invoke-static { p9, p1, p5, p2 }, $MARK_READ_CLASS->remember(ILandroid/os/Parcelable;Landroid/os/Parcelable;Landroid/net/Uri;)V
            """.trimIndent(),
        )

        val handler = gmailClassesLogging(NOTIFICATIONS_HANDLER).singleOrNull()
            ?: throw PatchException("Gmail Mark as read: handler $NOTIFICATIONS_HANDLER not found")
        val post = mutableClassDefBy(handler.type).methods.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.implementation != null &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I", "Landroid/app/Notification;")
        } ?: throw PatchException("Gmail Mark as read: static notification post(Context, int, Notification) not found")
        if (post.gmailLocalRegisterCount() < 2 || post.implementation!!.registerCount > 16) {
            throw PatchException("Gmail Mark as read: notification post register shape changed")
        }
        val icon = resourceId(ResourceType.DRAWABLE, "ic_mark_read_wht_24dp").toInt()
        val label = resourceId(ResourceType.STRING, "bt_action_mark_as_read").toInt()
        post.addInstructions(
            0,
            """
                const v0, $icon
                const v1, $label
                invoke-static { p0, p1, p2, v0, v1 }, $MARK_READ_CLASS->add(Landroid/content/Context;ILandroid/app/Notification;II)V
            """.trimIndent(),
        )
    }
}

// ---------------------------------------------------------------------------
// 6. Change App Name
// ---------------------------------------------------------------------------
private const val STOCK_LABEL = "@string/ag_app_name"
internal const val GMAIL_CUSTOM_APP_NAME_RES = "zaxor_gmail_app_name"

private fun escapeAndroidStringResource(name: String): String {
    val escaped = name.replace("\\", "\\\\").replace("\"", "\\\"").replace("'", "\\'")
    return if (escaped.startsWith("@") || escaped.startsWith("?")) "\\$escaped" else escaped
}

private val gmailChangeAppNameResourcePatch: ResourcePatch = resourcePatch {
    execute {
        val chosen = (gmailChangeAppNamePatch.options["appName"]?.value as? String)?.trim()
            .takeUnless { it.isNullOrEmpty() } ?: "Mail"
        var relabeled = 0
        document("AndroidManifest.xml").use { manifest ->
            val elements = manifest.getElementsByTagName("*")
            for (i in 0 until elements.length) {
                val element = elements.item(i) as Element
                if (element.getAttribute("android:label") in setOf(STOCK_LABEL, "@string/$GMAIL_CUSTOM_APP_NAME_RES")) {
                    element.setAttribute("android:label", "@string/$GMAIL_CUSTOM_APP_NAME_RES")
                    relabeled++
                }
            }
        }
        if (relabeled == 0) throw PatchException("Gmail Change app name: no manifest labels reference $STOCK_LABEL")

        document("res/values/strings.xml").use { strings ->
            val list = strings.getElementsByTagName("string")
            val existing = (0 until list.length).map { list.item(it) as Element }
                .firstOrNull { it.getAttribute("name") == GMAIL_CUSTOM_APP_NAME_RES }
            (existing ?: strings.createElement("string").also {
                it.setAttribute("name", GMAIL_CUSTOM_APP_NAME_RES)
                strings.documentElement.appendChild(it)
            }).textContent = escapeAndroidStringResource(chosen)
        }
    }
}

@Suppress("unused")
val gmailChangeAppNamePatch: BytecodePatch = bytecodePatch(
    name = "Change app name",
    description = "Renames Gmail cleanly on the home screen and app switcher without disturbing localized in-app text (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_SYSTEM)
    dependsOn(gmailSettingsMenuPatch, gmailChangeAppNameResourcePatch)

    stringOption(
        key = "appName",
        default = "Mail",
        title = "App name",
        description = "Shown on the home screen and in the app switcher.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        markGmailFeatureApplied(GmailFeatureId.CHANGE_APP_NAME)
    }
}
