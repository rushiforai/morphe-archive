// patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramFeedSupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 8 Wave M Feed, Profile & Comments Superset patches for Instagram X0R
// Adapted from SysAdminDoc/HushGram (GPL-3.0) with zero hardcoded obfuscated class names.

package app.zaxor.patches.instagram.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.SUPERSET_HOOKS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igFindFreeLocalsAt
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.threads.util.ControlFlow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// ==================== 1. Hide Activity Bubbles ====================

@Suppress("unused")
val hideActivityBubblesPatch = bytecodePatch(
    name = "Hide activity bubbles",
    description = "Hides friend like/comment/reshare avatar bubbles overlaid on feed posts and Reels for all accounts.",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val marker = "clips_viewer_self_reposts_grid"
        val checks = mutableListOf<Method>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    m.implementation != null &&
                    m.parameterTypes.any { it.toString() == USER_SESSION } &&
                    m.igLoadsString(marker)
                ) {
                    checks += m
                }
            }
        }
        val check = checks.singleOrNull()
            ?: throw PatchException("Instagram Hide Activity Bubbles: Expected 1 check loading $marker, found ${checks.size}.")
        val holderType = check.definingClass
        val code = check.implementation!!.instructions.toList()
        val ownReads = code.indices.filter {
            code[it].opcode == Opcode.IGET_BOOLEAN && code[it].igFieldRef()?.definingClass == holderType
        }
        if (ownReads.size != 2) {
            throw PatchException("Instagram Hide Activity Bubbles: Expected 2 own boolean reads, found ${ownReads.size}.")
        }
        val (gateIdx, hideIdx) = ownReads
        val hideField = code[hideIdx].igFieldRef()!!
        val gateReg = (code[gateIdx] as TwoRegisterInstruction).registerA

        data class ReadSite(val method: Method, val idx: Int, val reg: Int)
        val sites = mutableListOf(ReadSite(check, gateIdx, gateReg))
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                val mCode = m.implementation?.instructions?.toList() ?: continue
                for (i in mCode.indices) {
                    val f = mCode[i].igFieldRef()
                    if (mCode[i].opcode == Opcode.IGET_BOOLEAN && f?.definingClass == holderType && f.name == hideField.name) {
                        sites += ReadSite(m, i, (mCode[i] as TwoRegisterInstruction).registerA)
                    }
                }
            }
        }

        val hook = "$SUPERSET_HOOKS_CLASS->hideActivityBubbles(I)Z"
        for ((_, inMethod) in sites.groupBy { "${it.method.definingClass}->${it.method.name}(${it.method.parameterTypes.joinToString("")})${it.method.returnType}" }) {
            val sample = inMethod.first().method
            val mut = mutableClassDefBy(sample.definingClass).methods.single {
                it.name == sample.name && it.returnType == sample.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == sample.parameterTypes.map(CharSequence::toString)
            }
            for (site in inMethod.sortedByDescending { it.idx }) {
                mut.addInstructions(
                    site.idx + 1,
                    """
                        invoke-static/range { v${site.reg} .. v${site.reg} }, $hook
                        move-result v${site.reg}
                    """.trimIndent(),
                )
            }
        }

        markInstagramFeatureApplied(InstagramFeatureId.HIDE_ACTIVITY_BUBBLES)
    }
}

// ==================== 2. Hide Notes on Profile Pictures ====================

@Suppress("unused")
val hideProfileNotesPatch = bytecodePatch(
    name = "Hide Notes on profile pictures",
    description = "Removes floating Notes bubbles from profile avatars while keeping Notes in Messages untouched.",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val consumptionOffFlag = 0x8114c9000173f1L
        val creationOffFlag = 0x8114c9000073f0L
        val consumptionLoads = igFindFlagLoads("Hide Notes on profile pictures", consumptionOffFlag, "Z")
        val creationLoads = igFindFlagLoads("Hide Notes on profile pictures", creationOffFlag, "Z")
        if (consumptionLoads.isEmpty()) {
            throw PatchException("Instagram Hide Profile Notes: No reads found for ${consumptionOffFlag.toString(16)}.")
        }
        val hook = "$SUPERSET_HOOKS_CLASS->disableProfileNotes(I)Z"
        igAnswerFlagLoads((consumptionLoads + creationLoads).map { it to hook })
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PROFILE_NOTES)
    }
}

// ==================== 3. Stop Swiping Between Tabs ====================

@Suppress("unused")
val stopTabSwipingPatch = bytecodePatch(
    name = "Stop swiping between tabs",
    description = "Disables accidental horizontal swipes between Home, Reels, and main tabs while keeping tab bar taps and carousels working.",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val pagerMissing = "initViewPagerIfNeeded: ViewPager view not found in layout for id="
        val pagerBinder = "SwipeableTabsPagerBinder"
        val viewPager2Desc = "Landroidx/viewpager2/widget/ViewPager2;"
        val recyclerDesc = "Landroidx/recyclerview/widget/RecyclerView;"
        val motionEventDesc = "Landroid/view/MotionEvent;"

        val setups = mutableListOf<Method>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation != null && m.igLoadsString(pagerMissing) && m.igLoadsString(pagerBinder)) {
                    setups += m
                }
            }
        }
        val setup = setups.singleOrNull()
            ?: throw PatchException("Instagram Stop Tab Swiping: Expected 1 SwipeableTabsPagerBinder setup, found ${setups.size}.")
        val sCode = setup.implementation!!.instructions.toList()
        val storeIdx = sCode.indices.filter { at ->
            sCode[at].opcode == Opcode.IPUT_OBJECT &&
                sCode[at].igFieldRef()?.let { it.type == viewPager2Desc && it.definingClass == setup.definingClass } == true
        }.singleOrNull()
            ?: throw PatchException("Instagram Stop Tab Swiping: Expected 1 ViewPager2 field store in ${setup.definingClass}->${setup.name}.")
        val pagerReg = (sCode[storeIdx] as TwoRegisterInstruction).registerA

        val vpClass = classDefByOrNull(viewPager2Desc)
            ?: throw PatchException("Instagram Stop Tab Swiping: $viewPager2Desc not found.")
        val setter = vpClass.methods.singleOrNull {
            it.name == "setUserInputEnabled" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
        } ?: throw PatchException("Instagram Stop Tab Swiping: ViewPager2.setUserInputEnabled not found.")
        val inputFlag = setter.implementation!!.instructions.filter { it.opcode == Opcode.IPUT_BOOLEAN }
            .mapNotNull { it.igFieldRef() }
            .filter { it.definingClass == viewPager2Desc }
            .singleOrNull()
            ?: throw PatchException("Instagram Stop Tab Swiping: ViewPager2 userInputEnabled field not found.")

        val innerListType = vpClass.methods.flatMap { m ->
            m.implementation?.instructions?.toList().orEmpty()
                .filter { it.opcode == Opcode.NEW_INSTANCE }
                .map { ((it as ReferenceInstruction).reference as TypeReference).type }
        }.distinct().mapNotNull { classDefByOrNull(it) }.singleOrNull { made ->
            made.superclass == recyclerDesc && made.fields.any { it.type == viewPager2Desc && !AccessFlags.STATIC.isSet(it.accessFlags) }
        }?.type ?: throw PatchException("Instagram Stop Tab Swiping: ViewPager2 inner RecyclerView subclass not found.")

        val mutList = mutableClassDefBy(innerListType)
        for (touchName in listOf("onInterceptTouchEvent", "onTouchEvent")) {
            val tm = mutList.methods.singleOrNull {
                it.name == touchName && it.returnType == "Z" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(motionEventDesc)
            } ?: throw PatchException("Instagram Stop Tab Swiping: Missing $touchName on $innerListType.")
            val tCode = tm.implementation!!.instructions.toList()
            val readIdx = tCode.indexOfFirst { insn ->
                insn.opcode == Opcode.IGET_BOOLEAN &&
                    insn.igFieldRef()?.let { it.definingClass == inputFlag.definingClass && it.name == inputFlag.name } == true
            }
            if (readIdx < 0) throw PatchException("Instagram Stop Tab Swiping: $touchName never reads ${inputFlag.name}.")
            val ansReg = (tCode[readIdx] as TwoRegisterInstruction).registerA
            tm.addInstructions(
                readIdx + 1,
                """
                    invoke-static { p0, v$ansReg }, $SUPERSET_HOOKS_CLASS->allowTabPagerInput(Landroid/view/View;I)Z
                    move-result v$ansReg
                """.trimIndent(),
            )
        }

        val mutSetup = mutableClassDefBy(setup.definingClass).methods.single {
            it.name == setup.name && it.returnType == setup.returnType &&
                it.parameterTypes.map(CharSequence::toString) == setup.parameterTypes.map(CharSequence::toString)
        }
        mutSetup.addInstructions(
            storeIdx + 1,
            "invoke-static/range { v$pagerReg .. v$pagerReg }, $SUPERSET_HOOKS_CLASS->rememberMainTabPager(Landroid/view/View;)V",
        )

        markInstagramFeatureApplied(InstagramFeatureId.STOP_TAB_SWIPING)
    }
}

// ==================== 4. Open Comments Without Keyboard ====================

@Suppress("unused")
val openCommentsNoKeyboardPatch = bytecodePatch(
    name = "Open comments without the keyboard",
    description = "Opens comment sheets with the keyboard collapsed until you explicitly tap the text field or Reply.",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val marker = "KEYBOARD_AUTO_SHOW"
        val gotos = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

        val enumConsts = mutableListOf<FieldReference>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            val clinit = cd.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            val code = clinit.implementation?.instructions?.toList() ?: return@classDefForEach
            val at = code.indices.singleOrNull { igStringLoadedAt(code, it) == marker } ?: return@classDefForEach
            val sput = (at + 1 until minOf(code.size, at + 7)).firstOrNull { code[it].opcode == Opcode.SPUT_OBJECT }
                ?: return@classDefForEach
            code[sput].igFieldRef()?.takeIf { it.definingClass == cd.type && it.type == cd.type }?.let { enumConsts += it }
        }
        val constant = enumConsts.singleOrNull()
            ?: throw PatchException("Instagram Open Comments No Keyboard: Expected 1 $marker enum constant, found ${enumConsts.size}.")

        val reads = mutableListOf<Pair<Method, Int>>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                for (i in code.indices) {
                    if (code[i].opcode == Opcode.SGET_OBJECT &&
                        code[i].igFieldRef()?.let { it.definingClass == constant.definingClass && it.name == constant.name } == true
                    ) {
                        reads += m to i
                    }
                }
            }
        }
        val (target, readIdx) = reads.singleOrNull()
            ?: throw PatchException("Instagram Open Comments No Keyboard: Expected 1 read of $constant, found ${reads.size}.")

        val code = target.implementation!!.instructions.toList()
        if (code.getOrNull(readIdx + 1)?.opcode != Opcode.IPUT_OBJECT || code.getOrNull(readIdx + 2)?.opcode !in gotos) {
            throw PatchException("Instagram Open Comments No Keyboard: Unexpected block shape around $constant.")
        }
        val flow = ControlFlow.of(target)
        val skipIdx = flow.normal[readIdx + 2].single()
        val startIdx = target.igJumpTargets().filter { it <= readIdx }.maxOrNull()
            ?: throw PatchException("Instagram Open Comments No Keyboard: Block entry jump target not found.")
        val freeReg = igFindFreeLocalsAt(target, startIdx, 1, highest = 255)?.single()
            ?: throw PatchException("Instagram Open Comments No Keyboard: No free local register at $startIdx.")

        val mut = mutableClassDefBy(target.definingClass).methods.single {
            it.name == target.name && it.returnType == target.returnType &&
                it.parameterTypes.map(CharSequence::toString) == target.parameterTypes.map(CharSequence::toString)
        }
        mut.igAddInstructionsAtControlFlowLabel(
            startIdx,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->keepCommentKeyboardDown()Z
                move-result v$freeReg
                if-nez v$freeReg, :zaxor_kbd_down
            """.trimIndent(),
            ExternalLabel("zaxor_kbd_down", mut.getInstruction(skipIdx)),
        )

        markInstagramFeatureApplied(InstagramFeatureId.OPEN_COMMENTS_NO_KEYBOARD)
    }
}

// ==================== 5. Keep Home's Top Bar ====================

@Suppress("unused")
val keepHomeTopBarPatch = bytecodePatch(
    name = "Keep Home's top bar",
    description = "Keeps the Instagram logo and header buttons pinned at the top of Home while scrolling the feed.",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val navbarMarker = "was_previous_homecoming_tab_navbar_hidden"
        val listDesc = "Ljava/util/List;"

        fun Instruction.isControllerSetup(): Boolean {
            if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
            val ref = igMethodRef() ?: return false
            val p = ref.parameterTypes.map(CharSequence::toString)
            return ref.returnType == "V" && p.size == 4 && p[0].startsWith("L") &&
                p[1] == listDesc && p[2] == "F" && p[3] == "Z"
        }

        val calls = mutableListOf<Pair<Method, Int>>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                if (code.indices.none { igStringLoadedAt(code, it) == navbarMarker }) continue
                for (i in code.indices) {
                    if (code[i].isControllerSetup()) calls += m to i
                }
            }
        }
        val (handOffMethod, callIdx) = calls.singleOrNull()
            ?: throw PatchException("Instagram Keep Home Top Bar: Expected 1 scroll controller setup call, found ${calls.size}.")
        val hCode = handOffMethod.implementation!!.instructions.toList()
        val listReg = when (val callInsn = hCode[callIdx]) {
            is FiveRegisterInstruction -> callInsn.registerE
            is RegisterRangeInstruction -> callInsn.startRegister + 2
            else -> throw PatchException("Instagram Keep Home Top Bar: Unsupported setup call format.")
        }
        val setupRef = hCode[callIdx].igMethodRef()!!

        // Find the slide step method on the scroll controller
        val ctrlType = setupRef.definingClass
        val ctrlClass = classDefByOrNull(ctrlType)
            ?: throw PatchException("Instagram Keep Home Top Bar: Scroll controller $ctrlType not found.")
        val setupParams = setupRef.parameterTypes.map(CharSequence::toString)
        val setupMethod = ctrlClass.methods.singleOrNull {
            it.name == setupRef.name && it.returnType == setupRef.returnType &&
                it.parameterTypes.map(CharSequence::toString) == setupParams
        } ?: throw PatchException("Instagram Keep Home Top Bar: Setup method not found on $ctrlType.")
        val listParamReg = setupMethod.implementation!!.registerCount - (1 + setupParams.size) + 2
        val listField = setupMethod.implementation!!.instructions.filter { insn ->
            insn.opcode == Opcode.IPUT_OBJECT &&
                (insn as TwoRegisterInstruction).registerA == listParamReg &&
                insn.igFieldRef()?.let { it.definingClass == ctrlType && it.type == listDesc } == true
        }.mapNotNull { it.igFieldRef() }.singleOrNull()
            ?: throw PatchException("Instagram Keep Home Top Bar: Could not resolve header list field on $ctrlType.")

        val slideStep = ctrlClass.methods.singleOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(ctrlType, "F") &&
                m.implementation?.instructions?.any {
                    it.opcode == Opcode.IGET_OBJECT && it.igFieldRef()?.toString() == listField.toString()
                } == true
        } ?: throw PatchException("Instagram Keep Home Top Bar: Slide step method not found on $ctrlType.")

        val mutHandOff = mutableClassDefBy(handOffMethod.definingClass).methods.single {
            it.name == handOffMethod.name && it.returnType == handOffMethod.returnType &&
                it.parameterTypes.map(CharSequence::toString) == handOffMethod.parameterTypes.map(CharSequence::toString)
        }
        mutHandOff.addInstructions(
            callIdx,
            """
                invoke-static/range { v$listReg .. v$listReg }, $SUPERSET_HOOKS_CLASS->filterHomeSlidingViews($listDesc)$listDesc
                move-result-object v$listReg
            """.trimIndent(),
        )

        val mutStep = mutableClassDefBy(ctrlType).methods.single {
            it.name == slideStep.name && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(ctrlType, "F")
        }
        if (mutStep.igLocalCount() < 2) {
            throw PatchException("Instagram Keep Home Top Bar: slideStep needs >= 2 local registers, found ${mutStep.igLocalCount()}.")
        }
        mutStep.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, $listField
                move/from16 v1, p1
                invoke-static { v0, v1 }, $SUPERSET_HOOKS_CLASS->filterHomeSlideBy(${listDesc}F)F
                move-result p1
            """.trimIndent(),
        )

        markInstagramFeatureApplied(InstagramFeatureId.KEEP_HOME_TOP_BAR)
    }
}

// ==================== 6. Back Leaves Home ====================

@Suppress("unused")
val backLeavesHomePatch = bytecodePatch(
    name = "Back leaves Home",
    description = "Lets pressing Back on Home exit Instagram immediately instead of scrolling to the top and reloading the feed.",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val scrollTitle = "MainFeedFragment.scrollToTopWithReason."
        val holders = mutableListOf<ClassDef>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            if (cd.methods.any { it.implementation != null && it.igLoadsString(scrollTitle) }) holders += cd
        }
        val home = holders.singleOrNull()
            ?: throw PatchException("Instagram Back Leaves Home: Expected 1 class loading $scrollTitle, found ${holders.size}.")

        val scroll = home.methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                classDefByOrNull(m.parameterTypes.single().toString())?.superclass == "Ljava/lang/Enum;" &&
                m.implementation != null &&
                m.igLoadsString(scrollTitle)
        } ?: throw PatchException("Instagram Back Leaves Home: scrollToTopWithReason method not found on ${home.type}.")

        fun MethodReference.matches(target: Method): Boolean =
            definingClass == target.definingClass && name == target.name && returnType == target.returnType &&
                parameterTypes.map(CharSequence::toString) == target.parameterTypes.map(CharSequence::toString)

        val onBack = home.methods.singleOrNull {
            it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "Z" && !AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException("Instagram Back Leaves Home: onBackPressed()Z not found on ${home.type}.")
        val bCode = onBack.implementation!!.instructions.toList()
        val scrollCallIdx = bCode.indices.singleOrNull { bCode[it].igMethodRef()?.matches(scroll) == true }
            ?: throw PatchException("Instagram Back Leaves Home: Expected 1 scroll call in onBackPressed.")
        val backFree = igFindFreeLocalsAt(onBack, scrollCallIdx, 1, highest = 15)?.single()
            ?: throw PatchException("Instagram Back Leaves Home: No free local at $scrollCallIdx in onBackPressed.")

        val rootMethod = home.methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Z" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                m.implementation?.instructions?.any { it.igMethodRef()?.matches(scroll) == true } == true
        } ?: throw PatchException("Instagram Back Leaves Home: Back-at-top (Z)Z method not found on ${home.type}.")
        val rootFree = igFindFreeLocalsAt(rootMethod, 0, 1, highest = 15)?.single()
            ?: throw PatchException("Instagram Back Leaves Home: No free local in back-at-top method.")

        val mutHome = mutableClassDefBy(home.type)
        val mutRoot = mutHome.methods.single {
            it.name == rootMethod.name && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
        }
        val firstRoot = mutRoot.getInstruction(0)
        mutRoot.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->backLeavesHome()I
                move-result v$rootFree
                if-eqz v$rootFree, :zaxor_back_root
                const/4 v$rootFree, 0x0
                return v$rootFree
            """.trimIndent(),
            ExternalLabel("zaxor_back_root", firstRoot),
        )

        val mutBack = mutHome.methods.single {
            it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        val scrollInsn = mutBack.getInstruction(scrollCallIdx)
        mutBack.addInstructionsWithLabels(
            scrollCallIdx,
            """
                invoke-static { }, $SUPERSET_HOOKS_CLASS->backLeavesHome()I
                move-result v$backFree
                if-eqz v$backFree, :zaxor_back_scroll
                const/4 v$backFree, 0x0
                return v$backFree
            """.trimIndent(),
            ExternalLabel("zaxor_back_scroll", scrollInsn),
        )

        markInstagramFeatureApplied(InstagramFeatureId.BACK_LEAVES_HOME)
    }
}

// ==================== 7. Hide the Audio Icon on Posts ====================

@Suppress("unused")
val hideFeedAudioIconPatch = bytecodePatch(
    name = "Hide the audio icon on posts",
    description = "Hides the corner speaker badge and tagged-people badge on feed posts while tapping videos still toggles sound.",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val labelMarker = ", hidesAudioIcon="
        val sbDesc = "Ljava/lang/StringBuilder;"

        val states = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            val ts = cd.methods.singleOrNull { it.name == "toString" && it.implementation != null && it.igLoadsString(labelMarker) }
            if (ts != null) states += cd to ts
        }
        val (stateClass, toString) = states.singleOrNull()
            ?: throw PatchException("Instagram Hide Audio Icon: Expected 1 class printing '$labelMarker', found ${states.size}.")

        val tsCode = toString.implementation!!.instructions.toList()
        val labelIdx = tsCode.indices.firstOrNull { igStringLoadedAt(tsCode, it) == labelMarker }
            ?: throw PatchException("Instagram Hide Audio Icon: '$labelMarker' load not found in toString.")
        val appends = (labelIdx + 1 until tsCode.size).filter { i ->
            tsCode[i].opcode == Opcode.INVOKE_VIRTUAL &&
                tsCode[i].igMethodRef()?.let { it.definingClass == sbDesc && it.name == "append" } == true
        }.take(2)
        if (appends.size != 2 || tsCode[appends[1]].igMethodRef()?.parameterTypes?.map(Any::toString) != listOf("Z")) {
            throw PatchException("Instagram Hide Audio Icon: Unexpected StringBuilder.append(Z) sequence.")
        }
        val valReg = (tsCode[appends[1]] as FiveRegisterInstruction).registerD
        val fieldReadIdx = (appends[1] - 1 downTo 0).firstOrNull { i ->
            tsCode[i] is TwoRegisterInstruction &&
                (tsCode[i] as TwoRegisterInstruction).registerA == valReg &&
                tsCode[i].opcode == Opcode.IGET_BOOLEAN
        } ?: throw PatchException("Instagram Hide Audio Icon: Could not trace hidesAudioIcon boolean field.")
        val audioField = tsCode[fieldReadIdx].igFieldRef()!!

        val ctorMatch = stateClass.methods.filter { it.name == "<init>" && it.implementation != null }.mapNotNull { ctor ->
            val cCode = ctor.implementation!!.instructions.toList()
            val at = cCode.indices.firstOrNull { i ->
                cCode[i].opcode == Opcode.IPUT_BOOLEAN && cCode[i].igFieldRef()?.name == audioField.name
            } ?: return@mapNotNull null
            Triple(ctor, at, (cCode[at] as TwoRegisterInstruction).registerA)
        }.singleOrNull()
            ?: throw PatchException("Instagram Hide Audio Icon: Expected 1 constructor writing ${audioField.name}.")

        val (ctor, storeIdx, reg) = ctorMatch
        val mutCtor = mutableClassDefBy(stateClass.type).methods.single {
            it.name == "<init>" && it.parameterTypes.map(Any::toString) == ctor.parameterTypes.map(Any::toString)
        }
        mutCtor.igAddInstructionsAtControlFlowLabel(
            storeIdx,
            """
                invoke-static/range { v$reg .. v$reg }, $SUPERSET_HOOKS_CLASS->hideFeedAudioIcon(I)Z
                move-result v$reg
            """.trimIndent(),
        )

        // Also hook people tag indicator bind (graceful if refactored)
        val kindEnums = mutableListOf<ClassDef>()
        classDefForEach { cd ->
            if (cd.superclass == "Ljava/lang/Enum;" && cd.methods.any { m ->
                    m.name == "<clinit>" && m.implementation != null &&
                        m.igLoadsString("OPEN_CAROUSEL_THANK") && m.igLoadsString("PEOPLE") && m.igLoadsString("FB_USER")
                }
            ) {
                kindEnums += cd
            }
        }
        kindEnums.singleOrNull()?.let { kindEnum ->
            val clickListener = "Landroid/view/View\$OnClickListener;"
            data class TagBind(val m: Method, val stateParam: Int, val stateType: String, val kindField: String)
            val binds = mutableListOf<TagBind>()
            classDefForEach { cd ->
                if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
                for (m in cd.methods) {
                    if (m.returnType != "V" || m.implementation == null) continue
                    val params = m.parameterTypes.map(Any::toString)
                    if (clickListener !in params) continue
                    val mCode = m.implementation!!.instructions.toList()
                    for (idx in params.indices) {
                        val st = params[idx]
                        if (!st.startsWith("L") || st == kindEnum.type) continue
                        val pReg = m.igParamVReg(idx)
                        val nullChecked = mCode.take(12).any { insn ->
                            (insn.opcode == Opcode.IF_EQZ || insn.opcode == Opcode.IF_NEZ) &&
                                (insn as OneRegisterInstruction).registerA == pReg
                        }
                        if (!nullChecked) continue
                        val kf = mCode.firstNotNullOfOrNull { insn ->
                            if (insn.opcode != Opcode.IGET_OBJECT || (insn as TwoRegisterInstruction).registerB != pReg) null
                            else insn.igFieldRef()?.takeIf { it.definingClass == st && it.type == kindEnum.type }?.name
                        } ?: continue
                        binds += TagBind(m, idx, st, kf)
                    }
                }
            }
            binds.singleOrNull()?.let { tb ->
                val mutBind = mutableClassDefBy(tb.m.definingClass).methods.single {
                    it.name == tb.m.name && it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == tb.m.parameterTypes.map(Any::toString)
                }
                if (mutBind.igLocalCount() >= 2) {
                    val stateVReg = mutBind.igParamVReg(tb.stateParam)
                    val first = mutBind.getInstruction(0)
                    mutBind.addInstructionsWithLabels(
                        0,
                        """
                            move-object/from16 v0, v$stateVReg
                            if-eqz v0, :zaxor_tag_keep
                            iget-object v1, v0, ${tb.stateType}->${tb.kindField}:${kindEnum.type}
                            invoke-static { v0, v1 }, $SUPERSET_HOOKS_CLASS->filterFeedTagIndicator(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v0
                            check-cast v0, ${tb.stateType}
                            move-object/from16 v$stateVReg, v0
                        """.trimIndent(),
                        ExternalLabel("zaxor_tag_keep", first),
                    )
                }
            }
        }

        markInstagramFeatureApplied(InstagramFeatureId.HIDE_FEED_AUDIO_ICON)
    }
}

// ==================== 8. Hide the Comment Emoji Row ====================

@Suppress("unused")
val hideCommentEmojiRowPatch = bytecodePatch(
    name = "Hide the comment emoji row",
    description = "Removes the quick-reaction emoji strip above the comment box while keeping the text box intact.",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val replyBar = "replying_to_bar"
        val groupBanner = "group_mention_banner"
        val isEmptySig = "Ljava/util/List;->isEmpty()Z"
        val listDesc = "Ljava/util/List;"

        val methods = mutableListOf<Method>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation != null && m.igLoadsString(replyBar) && m.igLoadsString(groupBanner)) {
                    methods += m
                }
            }
        }
        val target = methods.singleOrNull()
            ?: throw PatchException("Instagram Hide Comment Emoji Row: Expected 1 comment composer method, found ${methods.size}.")

        val code = target.implementation!!.instructions.toList()
        fun handsListToComponent(from: Int, listReg: Int?): Boolean {
            if (listReg == null) return false
            val end = minOf(code.size, from + 24)
            for (at in from until end) {
                if (code[at].opcode != Opcode.NEW_INSTANCE) continue
                val comps = mutableSetOf((code[at] as OneRegisterInstruction).registerA)
                val lists = mutableSetOf(listReg)
                for (k in at + 1 until end) {
                    val step = code[k]
                    if (step.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)) {
                        val (dst, src) = (step as TwoRegisterInstruction).registerA to step.registerB
                        comps.remove(dst); lists.remove(dst)
                        if (src in comps) comps += dst
                        if (src in lists) lists += dst
                    } else if (step.opcode == Opcode.IPUT_OBJECT) {
                        val two = step as TwoRegisterInstruction
                        if (step.igFieldRef()?.type == listDesc && two.registerA in lists && two.registerB in comps) return true
                    } else if (step.opcode == Opcode.INVOKE_DIRECT || step.opcode == Opcode.INVOKE_DIRECT_RANGE) {
                        val ref = step.igMethodRef()
                        if (ref?.name == "<init>") {
                            val regs = step.igArgRegs()
                            if (regs.firstOrNull() in comps) {
                                var slot = 1
                                for (pt in ref.parameterTypes.map(CharSequence::toString)) {
                                    if (pt == listDesc && regs.getOrNull(slot) in lists) return true
                                    slot += if (pt == "J" || pt == "D") 2 else 1
                                }
                            }
                        }
                    }
                }
            }
            return false
        }

        val checkIdx = code.indices.filter { at ->
            code[at].igMethodRef()?.toString() == isEmptySig &&
                code.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT &&
                code.getOrNull(at + 2)?.opcode == Opcode.IF_NEZ &&
                (code[at + 2] as OneRegisterInstruction).registerA == (code[at + 1] as OneRegisterInstruction).registerA &&
                handsListToComponent(at + 3, code[at].igArgRegs().singleOrNull())
        }.singleOrNull()
            ?: throw PatchException("Instagram Hide Comment Emoji Row: Expected 1 emoji list isEmpty() check.")

        val ansReg = (code[checkIdx + 1] as OneRegisterInstruction).registerA
        val mut = mutableClassDefBy(target.definingClass).methods.single {
            it.name == target.name && it.returnType == target.returnType &&
                it.parameterTypes.map(CharSequence::toString) == target.parameterTypes.map(CharSequence::toString)
        }
        mut.addInstructions(
            checkIdx + 2,
            """
                invoke-static/range { v$ansReg .. v$ansReg }, $SUPERSET_HOOKS_CLASS->hideCommentEmojiRow(I)Z
                move-result v$ansReg
            """.trimIndent(),
        )

        markInstagramFeatureApplied(InstagramFeatureId.HIDE_COMMENT_EMOJI_ROW)
    }
}
