package app.morphe.patches.instagram.layout.savedtab

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/instagram/patches/savedtab/InstagramSavedTabFilter;"

private const val INSTAGRAM_APPLICATION_CLASS =
    "Lcom/instagram/app/InstagramAppShell;"

private const val INSTAGRAM_MAIN_ACTIVITY_CLASS =
    "Lcom/instagram/mainactivity/InstagramMainActivity;"

private const val HUSHGRAM_TAB_BAR_CATEGORY_CLASS =
    "Lapp/hushgram/extension/instagram/settings/TabBarCategory;"

private const val HUSHGRAM_PREF_FRAGMENT_CLASS =
    "Lapp/hushgram/extension/instagram/settings/HushgramPreferenceFragment;"

private const val USER_SESSION_TYPE = "Lcom/instagram/common/session/UserSession;"
private const val FRAGMENT_TYPE = "Landroidx/fragment/app/Fragment;"
private const val FRAGMENT_ACTIVITY_TYPE = "Landroidx/fragment/app/FragmentActivity;"
private const val LIST_TYPE = "Ljava/util/List;"
private const val STRING_TYPE = "Ljava/lang/String;"

private const val SAVED_INITIAL_TAB_KEY = "SaveFragment.ARGUMENT_SAVED_HOME_INITIAL_TAB"
private const val CLIPS_FOLLOW_PROMPT_KEY = "clips_follow_prompt"
private const val FEED_TAG_KEY = "fragment_feed"

private val SAVED_TAB_DEFAULT_ENABLED_VALUES = mapOf(
    "Enabled (show on tab bar)" to "true",
    "Disabled (turn on in Settings)" to "false",
)

private val FEATURE_TOGGLE_VALUES = mapOf(
    "Enabled" to "true",
    "Disabled" to "false",
)

private val SAVED_TAB_POSITION_VALUES = mapOf(
    "Before Profile (default)" to "before_profile",
    "After Home" to "after_home",
    "After Search" to "after_search",
    "Middle" to "middle",
    "End (after Profile)" to "end",
    "Start (before Home)" to "start",
)

private val COMPATIBILITY_INSTAGRAM_ANY = Compatibility(
    name = "Instagram",
    packageName = "com.instagram.android",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xE1306C,
    signatures = setOf(
        // Instagram original signing certificate (v3.0, Android 7-12L).
        "5f3e50f435583c9ae626302a71f7340044087a7e2c60adacfc254205a993e305",
        // Meta rotated signing certificate (v3.1, Android 13+).
        "3a10c50c18ba937506c2875e9047be74f8fd8b86fae2ff9feaa50a81fcb4c014",
    ),
    targets = listOf(
        AppTarget(
            version = null,
            minSdk = 28,
        ),
    ),
)

// Extension configuration & bridge method fingerprints.
private object SavedTabDefaultEnabledFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "defaultEnabled",
    returnType = "Z",
    parameters = listOf(),
)

private object SavedTabDefaultPositionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "defaultPosition",
    returnType = STRING_TYPE,
    parameters = listOf(),
)

private object SwapProfileIconDefaultFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "defaultSwapProfileIcon",
    returnType = "Z",
    parameters = listOf(),
)

private object ReelsHandleOnTopDefaultFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "defaultReelsHandleOnTop",
    returnType = "Z",
    parameters = listOf(),
)

private object SavedTabbedClassNameFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "savedTabbedFragmentClass",
    returnType = STRING_TYPE,
    parameters = listOf(),
)

private object SavedGridClassNameFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "savedGridFragmentClass",
    returnType = STRING_TYPE,
    parameters = listOf(),
)

private object PushSavedOnTabStubFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "pushSavedOnTab",
    returnType = "Z",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
    ),
)

private object ListTabHostFragmentsStubFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "listTabHostFragments",
    returnType = LIST_TYPE,
    parameters = listOf("Ljava/lang/Object;"),
)

private object GetTabHostFragmentManagerStubFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getTabHostFragmentManager",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

// Optional HushGram Settings > Tab bar integration fingerprint.
private object HushgramTabBarCategoryAddFingerprint : Fingerprint(
    definingClass = HUSHGRAM_TAB_BAR_CATEGORY_CLASS,
    name = "add",
    returnType = "V",
    parameters = listOf(
        HUSHGRAM_PREF_FRAGMENT_CLASS,
        "Landroid/preference/PreferenceScreen;",
        "Landroid/content/Context;",
        "Ljava/util/Set;",
    ),
)

// Instagram native Saved fragment factory: static (UserSession, X) -> Fragment loading INITIAL_TAB.
private object SavedFragmentMakerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC),
    returnType = FRAGMENT_TYPE,
    filters = listOf(string(SAVED_INITIAL_TAB_KEY)),
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString() == USER_SESSION_TYPE
    },
)

// Instagram native FragmentNavigator usage (pushes a Fragment directly onto the current tab).
private object TabNavigatorUsageFingerprint : Fingerprint(
    filters = listOf(string(CLIPS_FOLLOW_PROMPT_KEY)),
)

// Instagram native tab-root check: static (FragmentManager) -> Z loading "fragment_feed".
private object TabRootCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC),
    returnType = "Z",
    filters = listOf(string(FEED_TAG_KEY)),
    custom = { method, _ ->
        method.parameterTypes.size == 1
    },
)

// Any method loading "fragment_feed" (used to discover both TabHost classes whose static
// decider methods call TabRootCheck, even when the decider itself does not load the string).
private object FeedTagLoaderFingerprint : Fingerprint(
    filters = listOf(string(FEED_TAG_KEY)),
)

@Suppress("unused")
val savedTabOnTabBarPatch = patch(
    name = "Saved tab on tab bar",
    description = "Adds a Saved bookmark tab to Instagram's bottom tab bar that opens Saved natively on the current tab (keeping Instagram's real tab bar and HushGram's real Glass/Liquid Glass bar persistent with zero bottom black bar), replaces the profile photo with a crisp vector profile icon, and moves the Reels creator @handle + Follow button all the way to the top of the screen.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM_ANY)
    extendWith("extensions/igsavedtab.mpe")

    val enabledByDefault by stringOption(
        key = "savedTabEnabledByDefault",
        default = "false",
        values = SAVED_TAB_DEFAULT_ENABLED_VALUES,
        title = "Show Saved tab by default",
        description = "Whether the Saved bookmark button starts enabled on the bottom tab bar. Can be toggled live anytime inside HushGram Settings > Tab bar or by long-pressing the Saved button.",
    ) {
        it == null || SAVED_TAB_DEFAULT_ENABLED_VALUES.containsValue(it)
    }

    val defaultTabPosition by stringOption(
        key = "savedTabPosition",
        default = "before_profile",
        values = SAVED_TAB_POSITION_VALUES,
        title = "Default Saved tab position",
        description = "Where the Saved bookmark button sits on Instagram's bottom tab bar by default. Can be changed live anytime inside HushGram Settings > Tab bar or by long-pressing the Saved button.",
    ) {
        it == null || SAVED_TAB_POSITION_VALUES.containsValue(it)
    }

    val swapProfilePhotoIcon by stringOption(
        key = "swapProfilePhotoIcon",
        default = "false",
        values = FEATURE_TOGGLE_VALUES,
        title = "Replace profile photo with icon",
        description = "Replaces your profile photo on Instagram's bottom tab bar with a clean vector profile icon matching the other tab icons. Can be toggled live inside HushGram Settings > Tab bar.",
    ) {
        it == null || FEATURE_TOGGLE_VALUES.containsValue(it)
    }

    val reelsHandleOnTop by stringOption(
        key = "reelsHandleOnTop",
        default = "false",
        values = FEATURE_TOGGLE_VALUES,
        title = "Move Reels handle to top",
        description = "Moves the creator's @handle and Follow button from the bottom of Reels all the way to the top of the screen while keeping taps and Follow working natively. Can be toggled live inside HushGram Settings > Tab bar.",
    ) {
        it == null || FEATURE_TOGGLE_VALUES.containsValue(it)
    }

    finalize {
        val initialEnabled = enabledByDefault == "true"
        val initialPosition = defaultTabPosition ?: "before_profile"
        val initialSwapProfile = swapProfilePhotoIcon == "true"
        val initialReelsHandleTop = reelsHandleOnTop == "true"

        SavedTabDefaultEnabledFingerprint.clearMatch()
        SavedTabDefaultEnabledFingerprint.method.returnEarly(initialEnabled)

        SavedTabDefaultPositionFingerprint.clearMatch()
        SavedTabDefaultPositionFingerprint.method.returnEarly(initialPosition)

        SwapProfileIconDefaultFingerprint.clearMatch()
        SwapProfileIconDefaultFingerprint.method.returnEarly(initialSwapProfile)

        ReelsHandleOnTopDefaultFingerprint.clearMatch()
        ReelsHandleOnTopDefaultFingerprint.method.returnEarly(initialReelsHandleTop)

        // Hook InstagramAppShell.onCreate() before every return-void so we never collide
        // with HushGram's index-0 Application context hook.
        val appOnCreateHooked = hookBeforeReturnVoidInHierarchy(
            startClassType = INSTAGRAM_APPLICATION_CLASS,
            methodName = "onCreate",
            parameters = listOf(),
            instruction = "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->install(Landroid/content/Context;)V",
        )

        // Also hook InstagramMainActivity.onCreate(Bundle) as a belt-and-suspenders entry point.
        val mainActivityHooked = hookBeforeReturnVoidInHierarchy(
            startClassType = INSTAGRAM_MAIN_ACTIVITY_CLASS,
            methodName = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            instruction = "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onActivityReady(Landroid/app/Activity;)V",
        )

        if (!appOnCreateHooked && !mainActivityHooked) {
            throw PatchException(
                "Saved tab on tab bar: could not find onCreate() in $INSTAGRAM_APPLICATION_CLASS or $INSTAGRAM_MAIN_ACTIVITY_CLASS"
            )
        }

        // Wire native in-tab Saved push + native persistent tab_bar retention inside InstagramMainActivity.
        // Fails gracefully if an unusual Instagram build lacks one of these anchors (runtime falls back
        // to SavedUrlHandlerActivity automatically).
        runCatching { wireNativeSavedOnTab() }

        // Optional build-time integration with HushGram Settings > Tab bar when both patches
        // are applied together in Morphe Manager. If HushGram is not present in the classpool
        // here, InstagramSavedTabFilter's FragmentLifecycleCallbacks still handles it at runtime.
        HushgramTabBarCategoryAddFingerprint.clearMatch()
        HushgramTabBarCategoryAddFingerprint.matchOrNull()?.let { match ->
            val method = match.method
            val impl = method.implementation
            val instructions = impl?.instructions?.toList().orEmpty()
            // Static (page, screen, context, build) -> p1 is registerCount - 3, p2 is registerCount - 2.
            val p1Reg = (impl?.registerCount ?: 0) - 3
            val p2Reg = (impl?.registerCount ?: 0) - 2
            val paramsUntouched = p1Reg >= 0 && instructions.none { insn ->
                insn.opcode.setsRegister() &&
                    (insn as? OneRegisterInstruction)?.let {
                        it.registerA == p1Reg || it.registerA == p2Reg
                    } == true
            }
            if (paramsUntouched) {
                for (i in instructions.indices.reversed()) {
                    if (instructions[i].opcode == Opcode.RETURN_VOID) {
                        method.replaceInstruction(
                            i,
                            "invoke-static/range { p1 .. p2 }, " +
                                "$EXTENSION_CLASS->onHushgramTabBarCategory(Landroid/preference/PreferenceScreen;Landroid/content/Context;)V",
                        )
                        method.addInstruction(i + 1, "return-void")
                    }
                }
            }
        }
    }
}

private data class SavedMakerInfo(
    val makerDescriptor: String,
    val makerClass: String,
    val tabbedType: String,
    val gridType: String?,
)

private data class NavigatorPushInfo(
    val navigatorType: String,
    val navigatorInit: MethodReference,
    val steps: List<MethodReference>,
)

private data class TabRootCheckInfo(
    val checkMethod: Method,
    val managerType: String,
    val storeField: FieldReference?,
    val fragmentsCall: MethodReference,
)

private fun wireNativeSavedOnTab() {
    val savedMaker = findSavedMakerInfo() ?: return
    val navPush = findNavigatorPushInfo() ?: return

    // Verify all referenced classes/methods are public so the extension stub can invoke them cleanly.
    if (!isMethodPublic(savedMaker.makerClass, savedMaker.makerDescriptor)) return
    if (!isMethodRefPublic(navPush.navigatorInit)) return
    if (navPush.steps.any { !isMethodRefPublic(it) }) return

    // Record exact Saved fragment class names for keepTabBarForSaved() & active-state tracking.
    SavedTabbedClassNameFingerprint.clearMatch()
    SavedTabbedClassNameFingerprint.method.returnEarly(smaliTypeToJavaName(savedMaker.tabbedType))

    if (savedMaker.gridType != null) {
        SavedGridClassNameFingerprint.clearMatch()
        SavedGridClassNameFingerprint.method.returnEarly(smaliTypeToJavaName(savedMaker.gridType))
    }

    // Write pushSavedOnTab(activity, session, scratchFrag, scratchNav) -> Z using Instagram's own
    // Saved fragment factory + FragmentNavigator (pushes Saved directly onto the active tab).
    PushSavedOnTabStubFingerprint.clearMatch()
    val pushStub = PushSavedOnTabStubFingerprint.method
    val replaySteps = navPush.steps.joinToString("\n") { step ->
        if (step.parameterTypes.isEmpty()) {
            "invoke-virtual { p3 }, ${step.descriptor()}"
        } else {
            "invoke-virtual { p3, p2 }, ${step.descriptor()}"
        }
    }
    pushStub.addInstructions(
        0,
        """
            check-cast p0, $FRAGMENT_ACTIVITY_TYPE
            check-cast p1, $USER_SESSION_TYPE
            const/4 p2, 0x0
            invoke-static { p1, p2 }, ${savedMaker.makerDescriptor}
            move-result-object p2
            new-instance p3, ${navPush.navigatorType}
            invoke-direct { p3, p0, p1 }, ${navPush.navigatorInit.descriptor()}
            $replaySteps
            const/4 p0, 0x1
            return p0
        """.trimIndent(),
    )

    // Hook Instagram's tab-root check on both TabHost deciders so the REAL native tab_bar
    // (and HushGram's REAL GlassTabBar) stays visible whenever Saved is on top of a tab.
    val rootCheck = findTabRootCheckInfo() ?: return
    if (!isMethodRefPublic(rootCheck.fragmentsCall)) return
    if (rootCheck.storeField != null && !isFieldRefPublic(rootCheck.storeField)) return

    FeedTagLoaderFingerprint.clearMatch()
    val feedClasses = runCatching { FeedTagLoaderFingerprint.matchAll() }
        .getOrElse { emptyList() }
        .map { it.originalClassDef }
        .distinctBy { it.type }

    var fragmentStubWritten = false
    for (owner in feedClasses) {
        val deciderSpecs = owner.methods.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(owner.type) &&
                m.implementation?.instructions?.any { it.callsMethod(rootCheck.checkMethod) } == true
        }
        for (spec in deciderSpecs) {
            val deciderFp = Fingerprint(
                definingClass = owner.type,
                name = spec.name,
                returnType = "V",
                parameters = listOf(owner.type),
            )
            val hostMatch = deciderFp.matchOrNull() ?: continue
            val method = hostMatch.method
            val impl = method.implementation ?: continue
            val code = impl.instructions.toList()
            val callIndices = code.indices.filter { code[it].callsMethod(rootCheck.checkMethod) }
            if (callIndices.size != 1) continue
            val callIdx = callIndices.single()
            val moveInsn = code.getOrNull(callIdx + 1) ?: continue
            if (moveInsn.opcode != Opcode.MOVE_RESULT) continue
            val hookAt = callIdx + 2
            if (hookAt in jumpTargetsOf(code)) continue

            val answerReg = (moveInsn as OneRegisterInstruction).registerA
            val hostReg = impl.registerCount - 1
            if (answerReg > 15 || hostReg > 15 || hostReg < 0) continue
            val hostWritten = (0 until hookAt).any { idx ->
                val insn = code[idx]
                insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == hostReg
            }
            if (hostWritten) continue

            val managerGetters = code.mapNotNull { it.methodRef() }
                .filter {
                    it.definingClass == FRAGMENT_TYPE &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType == rootCheck.managerType
                }
                .distinctBy { it.descriptor() }
            val managerGetter = managerGetters.singleOrNull() ?: continue
            if (!isMethodRefPublic(managerGetter)) continue

            if (!fragmentStubWritten) {
                ListTabHostFragmentsStubFingerprint.clearMatch()
                val listStub = ListTabHostFragmentsStubFingerprint.method
                val storeRead = rootCheck.storeField?.let { "iget-object p0, p0, ${it.descriptor()}" } ?: ""
                listStub.addInstructions(
                    0,
                    """
                        check-cast p0, $FRAGMENT_TYPE
                        invoke-virtual { p0 }, ${managerGetter.descriptor()}
                        move-result-object p0
                        $storeRead
                        invoke-virtual { p0 }, ${rootCheck.fragmentsCall.descriptor()}
                        move-result-object p0
                        return-object p0
                    """.trimIndent(),
                )
                GetTabHostFragmentManagerStubFingerprint.clearMatch()
                val managerStub = GetTabHostFragmentManagerStubFingerprint.method
                managerStub.addInstructions(
                    0,
                    """
                        check-cast p0, $FRAGMENT_TYPE
                        invoke-virtual { p0 }, ${managerGetter.descriptor()}
                        move-result-object p0
                        return-object p0
                    """.trimIndent(),
                )
                fragmentStubWritten = true
            }

            method.addInstructions(
                hookAt,
                """
                    invoke-static { v$answerReg, v$hostReg }, $EXTENSION_CLASS->keepTabBarForSaved(ILjava/lang/Object;)I
                    move-result v$answerReg
                """.trimIndent(),
            )
        }
    }
}

private fun findSavedMakerInfo(): SavedMakerInfo? {
    SavedFragmentMakerFingerprint.clearMatch()
    val matches = runCatching { SavedFragmentMakerFingerprint.matchAll() }.getOrElse { emptyList() }
    val match = matches.singleOrNull() ?: return null
    val method = match.originalMethod
    val code = method.implementation?.instructions?.toList().orEmpty()

    val built = code.filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
        .filter { it != "Landroid/os/Bundle;" }
    val factories = code.filter { it.isStaticInvoke() }
        .mapNotNull { it.methodRef() }
        .filter { it.parameterTypes.size == 1 && it.returnType == it.definingClass }
        .map { it.returnType }
    val tabbed = (built + factories).distinct().singleOrNull() ?: return null

    val grids = code.filter { it.isStaticInvoke() }
        .mapNotNull { it.methodRef() }
        .filter { call ->
            val params = call.parameterTypes.map(CharSequence::toString)
            params.size == 5 &&
                params[1] == STRING_TYPE &&
                params.drop(2).all { it == "Z" } &&
                call.returnType.startsWith("L") &&
                call.returnType != tabbed
        }
        .distinctBy { it.descriptor() }
    val gridType = grids.singleOrNull()?.returnType

    return SavedMakerInfo(
        makerDescriptor = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}",
        makerClass = method.definingClass,
        tabbedType = tabbed,
        gridType = gridType,
    )
}

private fun findNavigatorPushInfo(): NavigatorPushInfo? {
    TabNavigatorUsageFingerprint.clearMatch()
    val matches = runCatching { TabNavigatorUsageFingerprint.matchAll() }.getOrElse { emptyList() }
    for (match in matches) {
        val code = match.originalMethod.implementation?.instructions?.toList().orEmpty()
        for (i in 0 until code.size - 1) {
            if (code[i].opcode != Opcode.NEW_INSTANCE) continue
            val navType = ((code[i] as? ReferenceInstruction)?.reference as? TypeReference)?.type ?: continue
            var initIdx = -1
            var initCall: MethodReference? = null
            val maxInitIdx = minOf(i + 4, code.size - 1)
            for (j in (i + 1)..maxInitIdx) {
                if (code[j].opcode != Opcode.INVOKE_DIRECT) continue
                val cand = code[j].methodRef() ?: continue
                if (cand.name == "<init>" &&
                    cand.definingClass == navType &&
                    cand.parameterTypes.size == 2 &&
                    cand.parameterTypes[0].toString() == FRAGMENT_ACTIVITY_TYPE
                ) {
                    initIdx = j
                    initCall = cand
                    break
                }
            }
            if (initIdx < 0 || initCall == null) continue

            val steps = (initIdx + 1 until code.size).mapNotNull { at ->
                if (code[at].opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
                val ref = code[at].methodRef() ?: return@mapNotNull null
                if (ref.definingClass != navType) return@mapNotNull null
                ref
            }
            val fragSetters = steps.count {
                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(FRAGMENT_TYPE)
            }
            val allSimple = steps.isNotEmpty() && steps.all {
                it.parameterTypes.isEmpty() ||
                    it.parameterTypes.map(CharSequence::toString) == listOf(FRAGMENT_TYPE)
            }
            if (fragSetters == 1 && allSimple && steps.size >= 2) {
                return NavigatorPushInfo(navType, initCall, steps)
            }
        }
    }
    return null
}

private fun findTabRootCheckInfo(): TabRootCheckInfo? {
    TabRootCheckFingerprint.clearMatch()
    val matches = runCatching { TabRootCheckFingerprint.matchAll() }.getOrElse { emptyList() }
    val match = matches.singleOrNull() ?: return null
    val method = match.originalMethod
    val managerType = method.parameterTypes.single().toString()
    val code = method.implementation?.instructions?.toList().orEmpty()

    val listingIndices = code.indices.filter { idx ->
        val ref = code[idx].methodRef()
        ref != null && ref.parameterTypes.isEmpty() && ref.returnType == LIST_TYPE
    }
    val listingIdx = listingIndices.singleOrNull() ?: return null
    val fragmentsCall = code[listingIdx].methodRef() ?: return null

    if (fragmentsCall.definingClass == managerType) {
        return TabRootCheckInfo(method, managerType, null, fragmentsCall)
    }
    val prev = code.getOrNull(listingIdx - 1) ?: return null
    if (prev.opcode != Opcode.IGET_OBJECT) return null
    val store = ((prev as? ReferenceInstruction)?.reference as? FieldReference)
        ?.takeIf { it.definingClass == managerType && it.type == fragmentsCall.definingClass }
        ?: return null
    return TabRootCheckInfo(method, managerType, store, fragmentsCall)
}

private fun isMethodPublic(classType: String, descriptor: String): Boolean {
    val cls = runCatching { classDefBy(classType) }.getOrNull() ?: return false
    if (!AccessFlags.PUBLIC.isSet(cls.accessFlags)) return false
    val method = cls.methods.firstOrNull {
        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == descriptor
    } ?: return false
    return AccessFlags.PUBLIC.isSet(method.accessFlags)
}

private fun isMethodRefPublic(ref: MethodReference): Boolean {
    val cls = runCatching { classDefBy(ref.definingClass) }.getOrNull() ?: return true
    if (!AccessFlags.PUBLIC.isSet(cls.accessFlags)) return false
    val method = cls.methods.firstOrNull {
        it.name == ref.name &&
            it.returnType == ref.returnType &&
            it.parameterTypes.map(CharSequence::toString) == ref.parameterTypes.map(CharSequence::toString)
    } ?: return true
    return AccessFlags.PUBLIC.isSet(method.accessFlags)
}

private fun isFieldRefPublic(ref: FieldReference): Boolean {
    val cls = runCatching { classDefBy(ref.definingClass) }.getOrNull() ?: return false
    if (!AccessFlags.PUBLIC.isSet(cls.accessFlags)) return false
    val field = cls.fields.firstOrNull { it.name == ref.name && it.type == ref.type } ?: return false
    return AccessFlags.PUBLIC.isSet(field.accessFlags)
}

private fun smaliTypeToJavaName(smaliType: String): String =
    smaliType.removePrefix("L").removeSuffix(";").replace('/', '.')

private fun Instruction.methodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.isStaticInvoke(): Boolean =
    opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE

private fun Instruction.callsMethod(target: Method): Boolean {
    val ref = methodRef() ?: return false
    return ref.definingClass == target.definingClass &&
        ref.name == target.name &&
        ref.returnType == target.returnType &&
        ref.parameterTypes.map(CharSequence::toString) == target.parameterTypes.map(CharSequence::toString)
}

private fun MethodReference.descriptor(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun FieldReference.descriptor(): String =
    "$definingClass->$name:$type"

private fun jumpTargetsOf(code: List<Instruction>): Set<Int> {
    val address = IntArray(code.size + 1)
    code.forEachIndexed { idx, insn -> address[idx + 1] = address[idx] + insn.codeUnits }
    val indexByAddr = (0 until code.size).associateBy { address[it] }
    val targets = HashSet<Int>()
    code.forEachIndexed { idx, insn ->
        if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
            val payloadIdx = indexByAddr[address[idx] + (insn as OffsetInstruction).codeOffset]
            val payload = payloadIdx?.let { code[it] } as? SwitchPayload
            payload?.switchElements?.forEach { elem ->
                indexByAddr[address[idx] + elem.offset]?.let(targets::add)
            }
        } else if (insn is OffsetInstruction) {
            indexByAddr[address[idx] + insn.codeOffset]?.let(targets::add)
        }
    }
    return targets
}

private fun hookBeforeReturnVoidInHierarchy(
    startClassType: String,
    methodName: String,
    parameters: List<String>,
    instruction: String,
): Boolean {
    var currentType: String? = startClassType
    val visited = HashSet<String>()
    while (currentType != null && visited.add(currentType)) {
        val fp = Fingerprint(
            definingClass = currentType,
            name = methodName,
            returnType = "V",
            parameters = parameters,
        )
        val match = fp.matchOrNull()
        if (match != null) {
            val method = match.method
            val impl = method.implementation
            val instructions = impl?.instructions?.toList()
            if (instructions != null) {
                // Instance method: p0 is registerCount - (1 + parameters.size).
                val p0Reg = impl.registerCount - (1 + parameters.size)
                val p0Untouched = p0Reg >= 0 && instructions.none { insn ->
                    insn.opcode.setsRegister() &&
                        (insn as? OneRegisterInstruction)?.registerA == p0Reg
                }
                if (p0Untouched) {
                    var inserted = false
                    for (i in instructions.indices.reversed()) {
                        if (instructions[i].opcode == Opcode.RETURN_VOID) {
                            method.replaceInstruction(i, instruction)
                            method.addInstruction(i + 1, "return-void")
                            inserted = true
                        }
                    }
                    if (inserted) return true
                } else {
                    method.addInstruction(0, instruction)
                    return true
                }
            }
        }
        val classDef = runCatching { classDefBy(currentType) }.getOrNull() ?: break
        currentType = classDef.superclass
    }
    return false
}
