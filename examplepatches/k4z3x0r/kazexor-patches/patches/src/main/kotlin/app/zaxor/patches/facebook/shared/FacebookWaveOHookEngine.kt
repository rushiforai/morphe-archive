// patches/src/main/kotlin/app/zaxor/patches/facebook/shared/FacebookWaveOHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Shared idempotent Wave O zero-Redex hook engines for Facebook 589.0.0.103.55
// Adapted from SysAdminDoc/HushFacebook v0.27.0 (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.facebook.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.zaxor.patches.shared.isParamIntact
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.shared.FacebookConstants.BASE_MODEL_WITH_TREE_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.BROWSER_LITE_DI_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.BROWSER_LITE_ORIG_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.FRAGMENT_ACTIVITY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.GRAPHQL_STORY_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.IMMUTABLE_LIST_BUILDER_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.IMMUTABLE_LIST_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.NAVIGATION_CONFIG_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.TAB_TAG_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.VIDEO_PLAYER_PARAMS_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.WAVE_O_FEED_MEDIA_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.WAVE_O_PLAYER_NAV_HOOKS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// ==================== Generic Branch-Safe Bytecode Helpers ====================

internal fun fbSuperclassChain(startDesc: String): List<String> {
    val chain = mutableListOf<String>()
    var cur: String? = startDesc
    val visited = hashSetOf<String>()
    while (cur != null && visited.add(cur)) {
        chain += cur
        cur = classDefByOrNull(cur)?.superclass
    }
    return chain
}

internal fun fbExtendsOrImplements(classDesc: String, targetDesc: String): Boolean {
    val queue = ArrayDeque<String>()
    val visited = hashSetOf<String>()
    queue.add(classDesc)
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        if (!visited.add(cur)) continue
        if (cur == targetDesc) return true
        val cd = classDefByOrNull(cur) ?: continue
        cd.superclass?.let { queue.add(it) }
        cd.interfaces.forEach { queue.add(it) }
    }
    return false
}

/**
 * Branch-target-safe boolean return interceptor: replaces every `return vR` at `idx` with
 * `invoke-static/range { vR .. vR }, hookSig`, followed by `move-result vR` + `return vR`.
 */
internal fun fbHookBooleanReturns(method: MutableMethod, hookSig: String): Int {
    val key = "boolRet:${method.fbDescriptor()}:$hookSig"
    if (!currentFacebookState().hookedMethods.add(key)) return 0
    val insns = method.instructions.toList()
    val rets = insns.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN }
    for ((idx, insn) in rets.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $hookSig")
        method.addInstructions(
            idx + 1,
            """
                move-result v$reg
                return v$reg
            """.trimIndent(),
        )
    }
    return rets.size
}

/** Branch-target-safe int return interceptor `(I)I`. */
internal fun fbHookIntReturns(method: MutableMethod, hookSig: String): Int =
    fbHookBooleanReturns(method, hookSig)

/** Branch-target-safe float return interceptor `(F)F`. */
internal fun fbHookFloatReturns(method: MutableMethod, hookSig: String): Int =
    fbHookBooleanReturns(method, hookSig)

/** Branch-target-safe object return interceptor `(Object)Object` with optional check-cast. */
internal fun fbHookObjectReturns(method: MutableMethod, hookSig: String, castType: String? = null): Int {
    val key = "objRet:${method.fbDescriptor()}:$hookSig"
    if (!currentFacebookState().hookedMethods.add(key)) return 0
    val insns = method.instructions.toList()
    val rets = insns.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN_OBJECT }
    for ((idx, insn) in rets.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $hookSig")
        if (castType != null) {
            method.addInstructions(
                idx + 1,
                """
                    move-result-object v$reg
                    check-cast v$reg, $castType
                    return-object v$reg
                """.trimIndent(),
            )
        } else {
            method.addInstructions(
                idx + 1,
                """
                    move-result-object v$reg
                    return-object v$reg
                """.trimIndent(),
            )
        }
    }
    return rets.size
}

/** Prepends a deduplicated `()Z` early `return-void` gate to a void method. */
internal fun fbPrependVoidGate(method: MutableMethod, hookSig: String): Boolean {
    if (method.name == "<init>" || method.name == "<clinit>" || method.returnType != "V" || method.fbLocalRegisterCount() < 1) return false
    val key = "voidGate:${method.fbDescriptor()}:$hookSig"
    if (!currentFacebookState().hookedMethods.add(key)) return false
    val first = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $hookSig
            move-result v0
            if-eqz v0, :zaxor_allow_void
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_allow_void", first),
    )
    return true
}

/** Prepends a deduplicated `()Z` early `return false (0)` gate to a boolean method. */
internal fun fbPrependBooleanFalseGate(method: MutableMethod, hookSig: String): Boolean {
    if (method.returnType != "Z" || method.fbLocalRegisterCount() < 1) return false
    val key = "boolFalseGate:${method.fbDescriptor()}:$hookSig"
    if (!currentFacebookState().hookedMethods.add(key)) return false
    val first = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $hookSig
            move-result v0
            if-eqz v0, :zaxor_allow_bool
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("zaxor_allow_bool", first),
    )
    return true
}

/** Prepends a deduplicated `()Z` early `return null` gate to an object-returning method. */
internal fun fbPrependNullGate(method: MutableMethod, hookSig: String): Boolean {
    if (!method.returnType.startsWith("L") || method.fbLocalRegisterCount() < 1) return false
    val key = "nullGate:${method.fbDescriptor()}:$hookSig"
    if (!currentFacebookState().hookedMethods.add(key)) return false
    val first = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $hookSig
            move-result v0
            if-eqz v0, :zaxor_allow_obj
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
        ExternalLabel("zaxor_allow_obj", first),
    )
    return true
}

/** Finds schema-keyed `BaseModelWithTree.getCachedModel`/`getCachedModelList` accessor on a GraphQL model class. */
internal fun fbFindModelAccessor(
    ownerDesc: String,
    fieldName: String,
    typeName: String? = null,
    isList: Boolean = false,
): Method? {
    val owner = classDefByOrNull(ownerDesc) ?: return null
    val fieldKey = fbTreeFieldKey(fieldName)
    val typeTag = typeName?.let { fbTreeTypeTag(it) }
    val readerNames = if (isList) setOf("getCachedModelList", "getCachedTreeList") else setOf("getCachedModel", "getCachedTree")
    return owner.methods.filter { m ->
        AccessFlags.PUBLIC.isSet(m.accessFlags) &&
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.parameterTypes.isEmpty() &&
            m.returnType.startsWith("L") &&
            m.implementation != null &&
            run {
                val insns = m.implementation!!.instructions.toList()
                val callsReader = insns.any { i ->
                    val ref = i.fbMethodRef()
                    ref != null && (ref.definingClass == BASE_MODEL_WITH_TREE_DESC || ref.name in readerNames) &&
                        ref.name in readerNames
                }
                val hasKey = insns.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == fieldKey }
                val hasTag = typeTag == null || insns.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == typeTag }
                callsReader && hasKey && hasTag
            }
    }.singleOrNull()
}

// ==================== 1. Shared x86 Translated Start Hook ====================

internal fun ensureFacebookX86TranslatedStartHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.x86TranslatedStartHooked) return

    val delegateMatches = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.returnType == "V" && m.parameterTypes.isEmpty() && m.implementation != null &&
                methodContainsString(m, "CSE skip_app_inits: %s")
            ) {
                delegateMatches += m
            }
        }
    }
    val delegateMethod = delegateMatches.singleOrNull()
        ?: throw PatchException("Facebook x86 Translated Start: Expected 1 CSE skip_app_inits delegate, found ${delegateMatches.size}.")
    val mutDelegate = findMutableFbMethod(delegateMethod)
    val code = mutDelegate.instructions.toList()
    val logIdx = code.indexOfFirst { it.fbStringRef() == "CSE skip_app_inits: %s" }
    val stores = code.withIndex().filter { (idx, insn) ->
        idx > logIdx && insn.opcode == Opcode.SPUT_OBJECT &&
            ((insn as ReferenceInstruction).reference as? FieldReference)?.type == "Ljava/util/Set;"
    }
    if (stores.size != 1) {
        throw PatchException("Facebook x86 Translated Start: Expected 1 Set sput-object after CSE skip_app_inits log, found ${stores.size}.")
    }
    val storeEntry = stores.single()
    val storeIdx = storeEntry.index
    val storeReg = (storeEntry.value as OneRegisterInstruction).registerA
    val storeField = (storeEntry.value as ReferenceInstruction).reference as FieldReference
    mutDelegate.replaceInstruction(
        storeIdx,
        "invoke-static/range { v$storeReg .. v$storeReg }, $HOOKS_CLASS->skipAppInitsForTranslatedHost(Ljava/util/Set;)Ljava/util/Set;",
    )
    mutDelegate.addInstruction(storeIdx + 1, "move-result-object v$storeReg")
    mutDelegate.addInstruction(
        storeIdx + 2,
        "sput-object v$storeReg, ${storeField.definingClass}->${storeField.name}:${storeField.type}",
    )

    state.x86TranslatedStartHooked = true
}

// ==================== 2. Shared BrowserLite Hook (External Browser + Link Forensics) ====================

private fun collectTouchedRegsLocal(insns: List<Instruction>): Set<Int> {
    val used = hashSetOf<Int>()
    for (insn in insns) {
        when (insn) {
            is ThreeRegisterInstruction -> {
                used += insn.registerA; used += insn.registerA + 1
                used += insn.registerB; used += insn.registerB + 1
                used += insn.registerC; used += insn.registerC + 1
            }
            is TwoRegisterInstruction -> {
                used += insn.registerA; used += insn.registerA + 1
                used += insn.registerB; used += insn.registerB + 1
            }
            is OneRegisterInstruction -> {
                used += insn.registerA; used += insn.registerA + 1
            }
            is FiveRegisterInstruction -> {
                val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                for (r in regs.take(insn.registerCount)) used += r
            }
            is RegisterRangeInstruction -> {
                for (r in insn.startRegister until (insn.startRegister + insn.registerCount)) used += r
            }
        }
    }
    return used
}

private fun hookBrowserRedirectShared(method: MutableMethod, intentFromActivity: Boolean): Boolean {
    val insns = method.instructions.toList()
    val superIdx = insns.indexOfFirst { insn ->
        (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            insn.fbMethodRef()?.name == method.name
    }
    if (superIdx < 0) return false
    val locals = method.fbLocalRegisterCount()
    if (locals < 1) return false
    val injectIdx = superIdx + 1
    if (injectIdx >= insns.size) return false
    val touchedBefore = collectTouchedRegsLocal(insns.take(superIdx + 1))
    val freeReg = (0 until minOf(locals, 256)).firstOrNull { it !in touchedBefore }
        ?: if (insns[injectIdx].opcode == Opcode.RETURN_VOID) 0 else return false
    val firstAfter = method.getInstruction(injectIdx)
    if (intentFromActivity) {
        if (app.zaxor.patches.shared.isParamRegisterClobbered(method, 0)) return false
        method.addInstructionsWithLabels(
            injectIdx,
            """
                invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->redirectExternalBrowser(Landroid/app/Activity;)Z
                move-result v$freeReg
                if-eqz v$freeReg, :zaxor_browser_stay
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_browser_stay", firstAfter),
        )
    } else {
        if (app.zaxor.patches.shared.isParamRegisterClobbered(method, 0, 1)) return false
        method.addInstructionsWithLabels(
            injectIdx,
            """
                invoke-static/range { p0 .. p1 }, $HOOKS_CLASS->redirectExternalBrowser(Landroid/app/Activity;Landroid/content/Intent;)Z
                move-result v$freeReg
                if-eqz v$freeReg, :zaxor_browser_stay_new
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_browser_stay_new", firstAfter),
        )
    }
    return true
}

internal fun ensureFacebookBrowserLiteHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.browserLiteHooked) return

    val browserDescs = listOf(BROWSER_LITE_DI_DESC, BROWSER_LITE_ORIG_DESC)
    var hooked = 0
    for (desc in browserDescs) {
        val cd = classDefByOrNull(desc) ?: continue
        val mut = mutableClassDefBy(cd.type)
        val onCreate = mut.methods.singleOrNull {
            it.name == "onCreate" &&
                it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/os/Bundle;") &&
                it.implementation != null
        }
        if (onCreate != null && hookBrowserRedirectShared(onCreate, intentFromActivity = true)) hooked++
        val onNewIntent = mut.methods.singleOrNull {
            it.name == "onNewIntent" &&
                it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Intent;") &&
                it.implementation != null
        }
        if (onNewIntent != null && hookBrowserRedirectShared(onNewIntent, intentFromActivity = false)) hooked++
    }
    if (hooked == 0) {
        throw PatchException("Facebook BrowserLite Hook: No BrowserLite activity lifecycle methods were hooked.")
    }
    state.browserLiteHooked = true
}

// ==================== 3. Shared FbFragmentActivity.dispatchTouchEvent Hook ====================

internal fun ensureFacebookDispatchTouchHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.dispatchTouchHooked) return

    val dispatch = findLifecycleMethodInHierarchy(
        FRAGMENT_ACTIVITY_DESC,
        "dispatchTouchEvent",
        listOf("Landroid/view/MotionEvent;"),
        "Z",
    ) ?: throw PatchException("Facebook DispatchTouch Hook: $FRAGMENT_ACTIVITY_DESC->dispatchTouchEvent(MotionEvent)Z not found.")
    if (dispatch.fbLocalRegisterCount() < 1) {
        throw PatchException("Facebook DispatchTouch Hook: dispatchTouchEvent lacks 1 local register.")
    }
    val first = dispatch.getInstruction(0)
    dispatch.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p1 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->onDispatchTouchEvent(Landroid/app/Activity;Landroid/view/MotionEvent;)Z
            move-result v0
            if-eqz v0, :zaxor_touch_stock
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
        ExternalLabel("zaxor_touch_stock", first),
    )
    state.dispatchTouchHooked = true
}

// ==================== 4. Shared FbGrootPlayer Lifecycle Hook ====================

internal fun ensureFacebookGrootPlayerHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.grootPlayerHooked) return

    val plays = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.implementation != null &&
                methodContainsString(m, "FbGrootPlayer.play")
            ) {
                plays += m
            }
        }
    }
    val play = plays.singleOrNull()
        ?: throw PatchException("Facebook GrootPlayer Hook: Expected 1 FbGrootPlayer.play method, found ${plays.size}.")
    val playerClass = classDefByOrNull(play.definingClass)
        ?: throw PatchException("Facebook GrootPlayer Hook: Missing player class ${play.definingClass}.")
    val triggerType = play.parameterTypes[0].toString()

    // Hook play(trigger)V -> allowStart(player, trigger)Z
    val mutPlay = findMutableFbMethod(play)
    if (mutPlay.fbLocalRegisterCount() < 1) {
        throw PatchException("Facebook GrootPlayer Hook: FbGrootPlayer.play lacks 1 local register.")
    }
    val firstPlay = mutPlay.getInstruction(0)
    mutPlay.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p1 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->onGrootPlayerPlay(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-nez v0, :zaxor_groot_orig_play
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_groot_orig_play", firstPlay),
    )

    // Hook pause(trigger, ...)V -> allowPause(player, trigger)Z
    val pauses = playerClass.methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.parameterTypes.firstOrNull()?.toString() == triggerType &&
            m.implementation != null &&
            methodContainsString(m, "FbGrootPlayer.pause")
    }
    for (pause in pauses) {
        val mutPause = findMutableFbMethod(pause)
        if (mutPause.fbLocalRegisterCount() < 1) continue
        val firstPause = mutPause.getInstruction(0)
        mutPause.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p1 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->onGrootPlayerPause(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :zaxor_groot_orig_pause
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_groot_orig_pause", firstPause),
        )
    }

    // Hook releaseInternal -> notify player release
    playerClass.methods.firstOrNull { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.implementation != null &&
            methodContainsString(m, "FbGrootPlayer.releaseInternal")
    }?.let { rel ->
        findMutableFbMethod(rel).addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->onGrootPlayerRelease(Ljava/lang/Object;)V",
        )
    }

    // Hook bindVideoSources -> notify player rebind
    playerClass.methods.firstOrNull { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.implementation != null &&
            methodContainsString(m, "FbGrootPlayer.bindVideoSources")
    }?.let { bind ->
        findMutableFbMethod(bind).addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->onGrootPlayerBind(Ljava/lang/Object;)V",
        )
    }

    // Hook seekToWithSafeSeek -> track position for Resume Long Videos & Frame Step
    playerClass.methods.firstOrNull { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.parameterTypes.firstOrNull()?.toString() == "I" &&
            m.implementation != null &&
            methodContainsString(m, "FbGrootPlayer.seekToWithSafeSeek")
    }?.let { seek ->
        findMutableFbMethod(seek).addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->onGrootPlayerSeek(Ljava/lang/Object;I)V",
        )
    }

    state.grootPlayerHooked = true
}

// ==================== 5. Shared VideoPlayerParams Hook (Downloads, Resume, Loop) ====================

internal fun ensureFacebookVideoPlayerParamsHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.videoPlayerParamsHooked) return

    val paramsClass = classDefByOrNull(VIDEO_PLAYER_PARAMS_DESC)
        ?: throw PatchException("Facebook VideoPlayerParams Hook: $VIDEO_PLAYER_PARAMS_DESC not found.")
    val mutParams = mutableClassDefBy(paramsClass.type)
    var hooked = 0
    for (ctor in mutParams.methods.filter { it.name == "<init>" && it.implementation != null }) {
        hooked += app.zaxor.patches.shared.insertSafeReturnVoidHook(
            ctor,
            "invoke-static/range { p0 .. p0 }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->onVideoPlayerParamsCreated(Ljava/lang/Object;)V",
            "Facebook/VideoPlayerParamsCtor",
            0,
        )
    }
    if (hooked == 0) {
        throw PatchException("Facebook VideoPlayerParams Hook: No constructors found on $VIDEO_PLAYER_PARAMS_DESC.")
    }
    state.videoPlayerParamsHooked = true
}

// ==================== 6. Shared ReelPages Filter Hook ====================

internal fun ensureFacebookReelPagesHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.reelPagesHooked) return

    val collectionDesc = "Ljava/util/Collection;"
    val sfdMethods = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.returnType == "V" && m.implementation != null &&
                methodContainsString(m, "VideoHomeDataControllerSfdAdsUtil")
            ) {
                sfdMethods += m
            }
        }
    }
    val sfdMethod = sfdMethods.singleOrNull()
        ?: throw PatchException("Facebook ReelPages Hook: Expected 1 VideoHomeDataControllerSfdAdsUtil method, found ${sfdMethods.size}.")
    val adTaskClass = classDefByOrNull(sfdMethod.definingClass)
        ?: throw PatchException("Facebook ReelPages Hook: Missing SFD task class ${sfdMethod.definingClass}.")
    val ctor = adTaskClass.methods.singleOrNull { it.name == "<init>" }
        ?: throw PatchException("Facebook ReelPages Hook: Expected 1 <init> on ${adTaskClass.type}.")
    val paramTypes = ctor.parameterTypes.map { it.toString() }

    val adBase = paramTypes.filter { p ->
        classDefByOrNull(p)?.methods?.any { m ->
            m.returnType == GRAPHQL_STORY_DESC && m.parameterTypes.isEmpty()
        } == true
    }.singleOrNull() ?: throw PatchException("Facebook ReelPages Hook: Could not resolve adBase type among $paramTypes.")

    val collectionType = paramTypes.filter { p ->
        classDefByOrNull(p)?.methods?.any { m ->
            m.returnType == "Z" && m.parameterTypes.map { t -> t.toString() } == listOf(collectionDesc)
        } == true
    }.singleOrNull() ?: throw PatchException("Facebook ReelPages Hook: Could not resolve Reel item collection among $paramTypes.")

    val adBaseBinary = adBase.removePrefix("L").removeSuffix(";").replace('/', '.')
    setFacebookBuildDefault("reel_ad_base", adBaseBinary)

    val mutCollection = mutableClassDefBy(collectionType)
    val insertPage = mutCollection.methods.singleOrNull {
        it.returnType == "Z" && it.parameterTypes.map { t -> t.toString() } == listOf("I", collectionDesc) && it.implementation != null
    } ?: throw PatchException("Facebook ReelPages Hook: Missing (I, Collection)Z insertPage on $collectionType.")

    val pageParamReg = insertPage.fbParamRegisterName(1)
    insertPage.addInstructions(
        0,
        """
            invoke-static/range { $pageParamReg .. $pageParamReg }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterReelPage(Ljava/util/Collection;)Ljava/util/Collection;
            move-result-object $pageParamReg
        """.trimIndent(),
    )

    // Also filter static collection page-appends taking (collectionType, Collection, ...)
    for (m in mutCollection.methods) {
        if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
        val ps = m.parameterTypes.map { it.toString() }
        if (ps.size >= 2 && ps[0] == collectionType && ps[1] == collectionDesc) {
            val colReg = m.fbParamRegisterName(1)
            m.addInstructions(
                0,
                """
                    invoke-static/range { $colReg .. $colReg }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterReelPage(Ljava/util/Collection;)Ljava/util/Collection;
                    move-result-object $colReg
                """.trimIndent(),
            )
        }
    }

    state.reelPagesHooked = true
}

// ==================== 7. Shared Search Results Page Filter Hook ====================

internal fun ensureFacebookSearchResultsHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.searchResultsHooked) return

    val userSession = "Lcom/facebook/auth/usersession/FbUserSession;"
    val graphqlResult = "Lcom/facebook/graphql/executor/GraphQLResult;"
    val searchContext = "Lcom/facebook/search/results/model/SearchResultsMutableContext;"
    val expectedRoles = listOf("SEARCH_ADS", "TOP_POSITION_SEARCH_ADS", "MARKETPLACE_BOOSTED_LISTING_SEARCH_ADS")

    val roleEnums = mutableListOf<ClassDef>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd) || cd.superclass != "Ljava/lang/Enum;") return@classDefForEach
        val clinit = cd.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        if (expectedRoles.all { methodContainsString(clinit, it) }) {
            roleEnums += cd
        }
    }
    val roleEnum = roleEnums.singleOrNull()
        ?: throw PatchException("Facebook Search Results Hook: Expected 1 search role enum, found ${roleEnums.size}.")

    val builders = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.implementation == null) continue
            val params = m.parameterTypes.map { it.toString() }
            if (params.size >= 3 &&
                params[0] == userSession &&
                params[1] == graphqlResult &&
                params[2] == searchContext &&
                m.returnType.startsWith("L") &&
                !m.returnType.startsWith("Ljava/")
            ) {
                builders += m
            }
        }
    }
    val pageType = builders.map { it.returnType }.distinct().singleOrNull()
        ?: throw PatchException("Facebook Search Results Hook: Expected 1 search page class from ${builders.size} builders.")
    val mutPage = mutableClassDefBy(pageType)

    // Pick full constructor taking the most parameters with at least 3 ImmutableLists (modules, tabs, filters)
    val pageCtor = mutPage.methods
        .filter { m ->
            m.name == "<init>" && m.implementation != null &&
                m.parameterTypes.count { it.toString() == IMMUTABLE_LIST_DESC } >= 3
        }
        .maxByOrNull { it.parameterTypes.size }
        ?: throw PatchException("Facebook Search Results Hook: Missing full search page <init> on $pageType.")

    val firstListIdx = pageCtor.parameterTypes.indexOfFirst { it.toString() == IMMUTABLE_LIST_DESC }
    if (firstListIdx < 0) {
        throw PatchException("Facebook Search Results Hook: Search page <init> lacks ImmutableList param.")
    }
    val listReg = pageCtor.fbParamRegisterName(firstListIdx)
    val roleBinary = roleEnum.type.removePrefix("L").removeSuffix(";").replace('/', '.')
    setFacebookBuildDefault("search_role_enum", roleBinary)
    val origFirst = pageCtor.getInstruction(0)
    pageCtor.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { $listReg .. $listReg }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->filterSearchModules(Ljava/util/List;)Ljava/util/List;
            move-result-object $listReg
            if-eqz $listReg, :zaxor_search_copy_skip
            invoke-static/range { $listReg .. $listReg }, $IMMUTABLE_LIST_DESC->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST_DESC
            move-result-object $listReg
        """.trimIndent(),
        ExternalLabel("zaxor_search_copy_skip", origFirst),
    )

    state.searchResultsHooked = true
}

// ==================== 8. Shared Post Menu Hook (Downloads, See Who Shared, Menu Filter, Vault) ====================

internal fun ensureFacebookPostMenuHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.postMenuHooked) return

    val menuDesc = "Landroid/view/Menu;"
    val viewDesc = "Landroid/view/View;"
    val playerOriginDesc = "Lcom/facebook/video/common/playerorigin/PlayerOrigin;"

    val videoMenus = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.returnType == "V" && m.implementation != null && methodContainsString(m, "VideoFeedStoryMenuHelper")) {
                val ps = m.parameterTypes.map { it.toString() }
                if (ps.size >= 3 && ps[0] == menuDesc && ps[1] == viewDesc && ps.last() == playerOriginDesc) {
                    videoMenus += m
                }
            }
        }
    }
    val videoMenu = videoMenus.singleOrNull()
        ?: throw PatchException("Facebook Post Menu Hook: Expected 1 VideoFeedStoryMenuHelper menu filler, found ${videoMenus.size}.")
    val baseMenuType = classDefByOrNull(videoMenu.definingClass)?.superclass
        ?: throw PatchException("Facebook Post Menu Hook: ${videoMenu.definingClass} has no base menu class.")

    // Hook every concrete override on baseMenuType hierarchy that takes (Menu, View, Object, ...)V
    var hooked = 0
    val baseMethods = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.returnType != "V" || m.implementation == null) continue
            val code = m.implementation!!.instructions.toList()
            val fillIdx = code.indices.firstOrNull { idx ->
                val ref = code[idx].fbMethodRef() ?: return@firstOrNull false
                (code[idx].opcode == Opcode.INVOKE_VIRTUAL || code[idx].opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ref.definingClass == baseMenuType &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.size >= 3 &&
                    ref.parameterTypes[0].toString() == menuDesc &&
                    ref.parameterTypes[1].toString() == viewDesc
            } ?: continue
            baseMethods += m
            val regs = code[fillIdx].fbCallRegisters()
            if (regs.size >= 4) {
                val menuReg = regs[1]
                val viewReg = regs[2]
                val propsReg = regs[3]
                if (menuReg <= 15 && viewReg <= 15 && propsReg <= 15 && (fillIdx + 1) !in fbBranchTargets(code)) {
                    findMutableFbMethod(m).addInstruction(
                        fillIdx + 1,
                        "invoke-static { v$menuReg, v$viewReg, v$propsReg }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->onPostMenuFilled(Landroid/view/Menu;Landroid/view/View;Ljava/lang/Object;)V",
                    )
                    hooked++
                }
            }
        }
    }

    // Fallback: also hook VideoFeedStoryMenuHelper method itself before its return-void if caller shape changed
    if (hooked == 0) {
        val mutMenu = findMutableFbMethod(videoMenu)
        val rets = mutMenu.instructions.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN_VOID }
        val pMenu = mutMenu.fbParamRegisterName(0)
        val pView = mutMenu.fbParamRegisterName(1)
        val pProps = mutMenu.fbParamRegisterName(2)
        if (mutMenu.fbLocalRegisterCount() >= 3) {
            for ((idx, _) in rets.asReversed()) {
                mutMenu.addInstructions(
                    idx,
                    """
                        move-object/from16 v0, $pMenu
                        move-object/from16 v1, $pView
                        move-object/from16 v2, $pProps
                        invoke-static { v0, v1, v2 }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->onPostMenuFilled(Landroid/view/Menu;Landroid/view/View;Ljava/lang/Object;)V
                    """.trimIndent(),
                )
                hooked++
            }
        }
    }

    if (hooked == 0) {
        throw PatchException("Facebook Post Menu Hook: Could not hook post menu fill site.")
    }
    state.postMenuHooked = true
}

// ==================== 9. Shared Share Sheet Item List Hook ====================

internal fun ensureFacebookShareSheetHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.shareSheetHooked) return

    val shareTypes = listOf("SHARE_TO_THREADS", "OFF_PLATFORM_WHATSAPP", "COPY_LINK", "SHARE_NOW")
    val enums = mutableListOf<ClassDef>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd) || cd.superclass != "Ljava/lang/Enum;") return@classDefForEach
        val clinit = cd.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        if (shareTypes.all { methodContainsString(clinit, it) }) enums += cd
    }
    val shareEnum = enums.singleOrNull()
        ?: throw PatchException("Facebook Share Sheet Hook: Expected 1 share-target enum, found ${enums.size}.")
    val threadsField = fbEnumConstantRef(shareEnum, "SHARE_TO_THREADS")
        ?: throw PatchException("Facebook Share Sheet Hook: Missing SHARE_TO_THREADS constant on ${shareEnum.type}.")
    val threadsStr = threadsField.toString()

    val lists = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.returnType != IMMUTABLE_LIST_DESC || m.implementation == null) continue
            val code = m.implementation!!.instructions
            val readsThreads = code.any { insn ->
                insn.opcode == Opcode.SGET_OBJECT && (insn as ReferenceInstruction).reference.toString() == threadsStr
            }
            if (readsThreads && code.any { it.opcode == Opcode.RETURN_OBJECT }) {
                lists += m
            }
        }
    }
    val listMethod = lists.singleOrNull()
        ?: throw PatchException("Facebook Share Sheet Hook: Expected 1 share sheet item list method, found ${lists.size}.")
    val mut = findMutableFbMethod(listMethod)
    val rets = mut.instructions.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN_OBJECT }
    for ((idx, insn) in rets.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        mut.replaceInstruction(
            idx,
            "invoke-static/range { v$reg .. v$reg }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->filterShareSheetTargets(Ljava/util/List;)Ljava/util/List;",
        )
        mut.addInstructions(
            idx + 1,
            """
                move-result-object v$reg
                if-eqz v$reg, :zaxor_share_ret_$idx
                invoke-static/range { v$reg .. v$reg }, $IMMUTABLE_LIST_DESC->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST_DESC
                move-result-object v$reg
                :zaxor_share_ret_$idx
                return-object v$reg
            """.trimIndent(),
        )
    }
    state.shareSheetHooked = true
}

// ==================== 10. Shared NavigationConfig Tab Bar Filter Hook ====================

internal fun ensureFacebookTabBarFilterHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.tabBarFilterHooked) return

    val addSig = "$IMMUTABLE_LIST_BUILDER_DESC->add(Ljava/lang/Object;)$IMMUTABLE_LIST_BUILDER_DESC"
    val setContainsSig = "Ljava/util/Set;->contains(Ljava/lang/Object;)Z"
    val valOfLongSig = "Ljava/lang/String;->valueOf(J)Ljava/lang/String;"

    data class TabFilterMatch(val method: Method, val resultIdx: Int, val answer: Int, val tab: Int, val configured: Int, val hidden: Int)
    val matches = mutableListOf<TabFilterMatch>()

    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        if (cd.fields.none { it.type == NAVIGATION_CONFIG_DESC }) return@classDefForEach
        for (m in cd.methods) {
            if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") continue
            if (m.parameterTypes.map { it.toString() } != listOf(m.definingClass)) continue
            val code = m.implementation?.instructions?.toList() ?: continue

            val reads = code.withIndex().filter { (_, i) ->
                i.opcode == Opcode.IGET_OBJECT && ((i as ReferenceInstruction).reference as? FieldReference)?.let { f ->
                    f.definingClass == NAVIGATION_CONFIG_DESC && f.type == IMMUTABLE_LIST_DESC
                } == true
            }
            val casts = code.withIndex().filter { (_, i) ->
                i.opcode == Opcode.CHECK_CAST && ((i as ReferenceInstruction).reference as? TypeReference)?.type == TAB_TAG_DESC
            }
            val asks = code.withIndex().filter { (_, i) ->
                i.opcode == Opcode.INVOKE_INTERFACE && i.fbMethodRef()?.fbDescriptor() == setContainsSig
            }
            val adds = code.withIndex().filter { (_, i) ->
                i.fbMethodRef()?.fbDescriptor() == addSig
            }
            if (reads.size != 1 || casts.size != 1 || asks.size != 1 || adds.size != 1) continue
            val readIdx = reads.single().index
            val castIdx = casts.single().index
            val askIdx = asks.single().index
            val addIdx = adds.single().index
            if (!(readIdx < castIdx && castIdx < askIdx && askIdx + 3 == addIdx)) continue
            if (code.subList(castIdx, askIdx).none { it.fbMethodRef()?.fbDescriptor() == valOfLongSig }) continue

            val res = code[askIdx + 1]
            val branch = code[askIdx + 2]
            if (res.opcode != Opcode.MOVE_RESULT || branch.opcode != Opcode.IF_NEZ) continue
            val answer = (res as OneRegisterInstruction).registerA
            if ((branch as OneRegisterInstruction).registerA != answer) continue
            val tab = (code[castIdx] as OneRegisterInstruction).registerA
            val configured = (code[readIdx] as OneRegisterInstruction).registerA
            val hidden = code[askIdx].fbCallRegisters().firstOrNull() ?: continue
            if (answer in setOf(tab, configured, hidden)) continue
            if (listOf(answer, tab, configured, hidden).any { it > 15 }) continue
            if ((askIdx + 2) in fbBranchTargets(code)) continue
            matches += TabFilterMatch(m, askIdx + 1, answer, tab, configured, hidden)
        }
    }

    val match = matches.singleOrNull()
        ?: throw PatchException("Facebook Tab Bar Filter Hook: Expected 1 NavigationConfig shown-tab builder, found ${matches.size}.")
    val mut = findMutableFbMethod(match.method)
    mut.addInstructions(
        match.resultIdx + 1,
        """
            invoke-static { v${match.answer}, v${match.tab}, v${match.configured}, v${match.hidden} }, $WAVE_O_PLAYER_NAV_HOOKS_CLASS->shouldHideNavTab(ZLjava/lang/Object;Ljava/util/List;Ljava/util/Set;)Z
            move-result v${match.answer}
        """.trimIndent(),
    )
    state.tabBarFilterHooked = true
}

// ==================== 11. Shared Dark Mode Controller Hook ====================

internal fun ensureFacebookDarkModeHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.darkModeHooked) return

    val themePrefsState = "Lcom/facebook/prefs/theme/ThemePreferences\$State;"
    val matches = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            if (m.returnType == "Z" && m.parameterTypes.isEmpty() && m.implementation != null &&
                methodContainsString(m, "fb.e2e.enable_dark_mode") &&
                m.implementation!!.instructions.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type == themePrefsState
                }
            ) {
                matches += m
            }
        }
    }
    val darkModeMethod = matches.singleOrNull()
        ?: throw PatchException("Facebook Dark Mode Hook: Expected 1 fb.e2e.enable_dark_mode controller, found ${matches.size}.")
    val count = fbHookBooleanReturns(
        findMutableFbMethod(darkModeMethod),
        "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->overrideDarkMode(Z)Z",
    )
    if (count == 0) {
        throw PatchException("Facebook Dark Mode Hook: No boolean returns hooked on ${darkModeMethod.fbDescriptor()}.")
    }
    state.darkModeHooked = true
}

// ==================== 12. Shared Theme Color Resolvers Hook (Accent, Material You, Marks) ====================

internal fun ensureFacebookThemeResolversHooked() {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (state.themeResolversHooked) return

    var hooked = 0
    val contextDesc = "Landroid/content/Context;"
    val darkScheme = "Lcom/facebook/mig/scheme/schemes/DarkColorScheme;"
    val lightScheme = "Lcom/facebook/mig/scheme/schemes/LightColorScheme;"
    val fdsScheme = "Lcom/facebook/mig/scheme/schemes/fds/FdsColorScheme;"

    fun hookThemeColorReturns(mut: MutableMethod, tokenParamIndex: Int, hookSig: String): Int {
        val regCount = mut.implementation?.registerCount ?: return 0
        val locals = mut.fbLocalRegisterCount()
        val tokenReg = mut.fbParamRegisterName(tokenParamIndex)
        val rets = mut.instructions.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN }
        var count = 0
        for ((idx, insn) in rets.asReversed()) {
            val colorReg = (insn as OneRegisterInstruction).registerA
            if (colorReg <= 15 && regCount <= 16) {
                mut.replaceInstruction(idx, "invoke-static { v$colorReg, $tokenReg }, $hookSig")
                mut.addInstructions(
                    idx + 1,
                    """
                        move-result v$colorReg
                        return v$colorReg
                    """.trimIndent(),
                )
                count++
            } else if (locals >= 2) {
                mut.replaceInstruction(idx, "move/from16 v0, v$colorReg")
                mut.addInstructions(
                    idx + 1,
                    """
                        move-object/from16 v1, $tokenReg
                        invoke-static { v0, v1 }, $hookSig
                        move-result v0
                        return v0
                    """.trimIndent(),
                )
                count++
            }
        }
        return count
    }

    // 1. FDS static 3-arg (Context, token, palette)I resolver (588/589 shape)
    val fdsResolvers = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            val ps = m.parameterTypes.map { it.toString() }
            if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "I" &&
                ps.size == 3 &&
                ps[0] == contextDesc &&
                m.implementation != null &&
                m.implementation!!.instructions.any { insn ->
                    val call = insn.fbMethodRef()
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        call != null &&
                        call.returnType == "Ljava/lang/Integer;" &&
                        call.parameterTypes.map { it.toString() } == listOf(ps[1], "I", "Z")
                }
            ) {
                fdsResolvers += m
            }
        }
    }
    for (r in fdsResolvers) {
        hooked += hookThemeColorReturns(
            findMutableFbMethod(r),
            tokenParamIndex = 1,
            hookSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->resolveFdsThemeColor(ILjava/lang/Object;)I",
        )
    }

    // 2. Mig DarkColorScheme & LightColorScheme 1-arg (token)I resolvers
    for (schemeDesc in listOf(darkScheme, lightScheme)) {
        val cd = classDefByOrNull(schemeDesc) ?: continue
        val resolver = cd.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "I" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString().startsWith("L") &&
                m.implementation != null &&
                m.implementation!!.instructions.any { insn ->
                    insn.opcode == Opcode.INVOKE_INTERFACE &&
                        insn.fbMethodRef()?.definingClass == m.parameterTypes[0].toString() &&
                        insn.fbMethodRef()?.returnType == "I"
                }
        } ?: continue
        hooked += hookThemeColorReturns(
            findMutableFbMethod(resolver),
            tokenParamIndex = 0,
            hookSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->resolveMigThemeColor(ILjava/lang/Object;)I",
        )
    }

    // 3. FdsColorScheme wrapper delegating to view-code FDS resolver
    classDefByOrNull(fdsScheme)?.let { cd ->
        val wrapper = cd.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "I" &&
                m.parameterTypes.size == 1 &&
                m.implementation != null &&
                m.implementation!!.instructions.any { insn ->
                    insn.opcode == Opcode.IGET_OBJECT &&
                        ((insn as ReferenceInstruction).reference as? FieldReference)?.type == contextDesc
                }
        }
        if (wrapper != null) {
            hooked += hookThemeColorReturns(
                findMutableFbMethod(wrapper),
                tokenParamIndex = 0,
                hookSig = "$WAVE_O_PLAYER_NAV_HOOKS_CLASS->resolveFdsThemeColor(ILjava/lang/Object;)I",
            )
        }
    }

    if (hooked == 0) {
        throw PatchException("Facebook Theme Resolvers Hook: No FDS/Mig color resolvers matched.")
    }
    state.themeResolversHooked = true
}

// ==================== 13. Shared Plugin Socket Hook ====================

internal fun ensureFacebookPluginSocketHooked(
    socketName: String,
    primaryPlugin: String,
    extraPlugin: String? = null,
): Boolean {
    ensureFacebookLifecycleHooked()
    val state = currentFacebookState()
    if (socketName in state.hookedPluginSockets) return true

    fun switchKeys(m: Method): List<Set<Int>> =
        m.implementation?.instructions?.toList().orEmpty()
            .filterIsInstance<SwitchPayload>()
            .map { p -> p.switchElements.map { it.key }.toSet() }

    val tables = mutableListOf<Method>()
    val socketMethods = mutableListOf<Method>()
    classDefForEach { cd ->
        if (isClassDefFromZaxor(cd)) return@classDefForEach
        for (m in cd.methods) {
            val impl = m.implementation ?: continue
            if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "Ljava/lang/String;" &&
                m.parameterTypes.map { it.toString() } == listOf("I") &&
                methodContainsString(m, primaryPlugin) &&
                (extraPlugin == null || methodContainsString(m, extraPlugin))
            ) {
                val first = impl.instructions.firstOrNull()
                if (first != null &&
                    (first.opcode == Opcode.PACKED_SWITCH || first.opcode == Opcode.SPARSE_SWITCH) &&
                    (first as OneRegisterInstruction).registerA == impl.registerCount - 1
                ) {
                    tables += m
                }
            }
            if (methodContainsString(m, socketName)) {
                socketMethods += m
            }
        }
    }
    val table = tables.distinctBy { it.fbDescriptor() }.singleOrNull() ?: return false
    val tableDesc = table.fbDescriptor()
    val owner = classDefByOrNull(table.definingClass) ?: return false
    val keys = switchKeys(table).singleOrNull() ?: return false

    val callers = socketMethods.filter { sm ->
        sm.implementation?.instructions?.any { it.fbMethodRef()?.fbDescriptor() == tableDesc } == true
    }
    val calledOnOwner = callers.flatMap { sm ->
        sm.implementation?.instructions?.toList().orEmpty().mapNotNull { it.fbMethodRef() }
            .filter { it.definingClass == owner.type }
            .map { it.fbDescriptor() }
    }.toSet()

    val check = owner.methods.singleOrNull { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.returnType == "Z" &&
            m.parameterTypes.lastOrNull()?.toString() == "I" &&
            m.fbDescriptor() in calledOnOwner &&
            keys in switchKeys(m)
    } ?: return false

    val mut = findMutableFbMethod(check)
    if (mut.fbLocalRegisterCount() < 1) return false
    val numReg = mut.implementation!!.registerCount - 1
    val first = mut.getInstruction(0)
    mut.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { v$numReg .. v$numReg }, $tableDesc
            move-result-object v0
            invoke-static { v0 }, $WAVE_O_FEED_MEDIA_HOOKS_CLASS->shouldHidePlugin(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :zaxor_sock_keep
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("zaxor_sock_keep", first),
    )
    state.hookedPluginSockets.add(socketName)
    return true
}
