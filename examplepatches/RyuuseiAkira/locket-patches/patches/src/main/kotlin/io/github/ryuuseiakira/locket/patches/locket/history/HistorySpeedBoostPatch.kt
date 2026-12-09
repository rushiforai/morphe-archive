// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/HistorySpeedBoostPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / History archive depth, parallel OkHttp CDN loading, 768 MiB Glide cache & App Check stall suppression
//
// Upstream concept & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (History cache/pagination, OkHttp concurrency & App Check refresh suppression)

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PERFORMANCE_BOOST_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.containsCallToMethod
import io.github.ryuuseiakira.locket.patches.shared.delegateOriginalBodyToSyntheticHelper
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hookBeforeAllReturns
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations
import io.github.ryuuseiakira.locket.patches.shared.smaliRegisterName

private const val GMS_TASK_TYPE = "Lcom/google/android/gms/tasks/Task;"
private const val GMS_TASKS_CLASS = "Lcom/google/android/gms/tasks/Tasks;"
private const val ATOMIC_REFERENCE_CLASS = "Ljava/util/concurrent/atomic/AtomicReference;"

private val okHttpDispatcherInitFingerprint = Fingerprint(
    definingClass = "Lokhttp3/Dispatcher;",
    name = "<init>",
    parameters = emptyList(),
    returnType = "V",
)

/**
 * Dynamically matches Glide's `InternalCacheDiskCacheFactory.<init>(Context)` by its unique
 * `"image_manager_disk_cache"` string constant (zero hardcoded R8 class names).
 */
private val glideDiskCacheFactoryInitFingerprint = Fingerprint(
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    strings = listOf("image_manager_disk_cache"),
)

private val appCheckRefreshEnabledFingerprint = Fingerprint(
    definingClass = "Lio/invertase/firebase/appcheck/ReactNativeFirebaseAppCheckModule;",
    name = "isAppCheckTokenRefreshEnabled",
    parameters = emptyList(),
    returnType = "Z",
)

private val appCheckSetAutoRefreshFingerprint = Fingerprint(
    definingClass = "Lio/invertase/firebase/appcheck/ReactNativeFirebaseAppCheckModule;",
    name = "setTokenAutoRefreshEnabled",
    parameters = listOf("Ljava/lang/String;", "Z"),
    returnType = "V",
)

private val rnfbAppCheckProviderGetTokenFingerprint = Fingerprint(
    parameters = emptyList(),
    returnType = GMS_TASK_TYPE,
    strings = listOf("RNFBAppCheck", "Provider::getToken - delegating to native provider"),
)

private val firebaseContextProviderInitFingerprint = Fingerprint(
    name = "<init>",
    strings = listOf("FirebaseContextProvider"),
)

private val firebaseContextProviderErrorFallbackFingerprint = Fingerprint(
    strings = listOf("Error getting App Check token. Error: "),
)

/**
 * Attachment:
 * - DEX: `okhttp3.Dispatcher.<init>()V`, dynamically matched Glide `InternalCacheDiskCacheFactory`
 *   (`"image_manager_disk_cache"`), `ReactNativeFirebaseAppCheckModule` auto-refresh methods,
 *   `RNFBAppCheck` `Provider::getToken()`, and `FirebaseContextProvider.getAppCheckToken(Z)`.
 * - HBC v96: `androidHistoryManagerV4PageSize`, `androidHistoryManagerMaxWindowSize`,
 *   `androidHistoryManagerV3SnapshotSize`, `androidHistoryManagerV4MinResults`,
 *   `androidGalleryInitialNum`, `androidGalleryWindowSize`, `androidFetchUsersBatchSize`,
 *   `androidHistoryCacheMaxWindowAgeMs`, `androidHistoryCacheIgnoreReachedEnd`,
 *   `androidFriendsCacheThresholdMs`, and `androidJournalingCachedMonths`.
 * Mechanism: Raises OkHttp parallel CDN downloads (`128` max requests / `24` per host), expands
 * Glide's disk cache to 768 MiB, fast-fails Play Integrity App Check token requests on non-root
 * builds to eliminate 600–900 ms per-RPC stalls and logcat spam, and widens History/Gallery/Friend/Journal caches.
 * Constraint: Restart required after toggling in Akira Patches Settings.
 */
@Suppress("unused")
val historySpeedBoostPatch = patch(
    name = "History speed & cache boost",
    description = "Speeds up History & Gallery loading with 128/24 parallel CDN downloads (OkHttp), 768 MiB Glide photo disk cache, 5000-moment / 90-day History archive, larger gallery & friend batch sizes, deeper offline journal archive, and zero-stall App Check fast-fail on re-signed builds. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val journalCachedMonths by intOption(
        key = "journalCachedMonths",
        default = 36,
        title = "History journal cache depth (months)",
        description = "Months of History journal calendar kept cached locally (12-60 months).",
        required = false,
    ) { value -> value == null || value in 12..60 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HISTORY_SPEED_BOOST)

        val resolvedMonths = (journalCachedMonths ?: 36).coerceIn(12, 60)
        applyPatchDefaultInMainApplication(PatchOptionId.JOURNAL_CACHED_MONTHS, resolvedMonths.toString())

        // 1. Hook okhttp3.Dispatcher.<init>()V before every return-void (preserving labels) to raise maxRequestsPerHost.
        val dispatcherInit = okHttpDispatcherInitFingerprint.method
        if (!dispatcherInit.containsCallToMethod(LOCKET_PERFORMANCE_BOOST_CLASS, "configureOkHttpDispatcher")) {
            dispatcherInit.hookBeforeAllReturns(Opcode.RETURN_VOID) { _, _ ->
                "invoke-static/range {p0 .. p0}, $LOCKET_PERFORMANCE_BOOST_CLASS->configureOkHttpDispatcher(Ljava/lang/Object;)V"
            }
        }

        // 2. Dynamically hook Glide InternalCacheDiskCacheFactory.<init>(Context) 250 MiB wide long constant (262144000L).
        val glideInit = glideDiskCacheFactoryInitFingerprint.method
        if (!glideInit.containsCallToMethod(LOCKET_PERFORMANCE_BOOST_CLASS, "resolveGlideDiskCacheBytes")) {
            val insns = glideInit.instructions
            var sizeConstIdx = -1
            var sizeReg = -1
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn is WideLiteralInstruction &&
                    insn.opcode.setsWideRegister() &&
                    insn.wideLiteral == 262_144_000L &&
                    insn is OneRegisterInstruction
                ) {
                    sizeConstIdx = i
                    sizeReg = insn.registerA
                    break
                }
            }
            if (sizeConstIdx < 0 || sizeReg < 0) {
                throw PatchException(
                    "Could not locate 250 MiB (262144000L) Glide disk cache constant in ${glideInit.definingClass}.<init>.",
                )
            }
            val loReg = glideInit.smaliRegisterName(sizeReg)
            val hiReg = glideInit.smaliRegisterName(sizeReg + 1)
            glideInit.addInstructions(
                sizeConstIdx + 1,
                """
                    invoke-static/range {$loReg .. $hiReg}, $LOCKET_PERFORMANCE_BOOST_CLASS->resolveGlideDiskCacheBytes(J)J
                    move-result-wide $loReg
                """.trimIndent(),
            )
        }

        // 3. Suppress Firebase App Check background token auto-refresh stalls on re-signed APKs.
        val rawRefreshEnabled = appCheckRefreshEnabledFingerprint.method
        if (!rawRefreshEnabled.containsCallToMethod(LOCKET_PERFORMANCE_BOOST_CLASS, "shouldSuppressAppCheckRefresh")) {
            val refreshEnabled = if (rawRefreshEnabled.localRegisterCount() < 1) {
                rawRefreshEnabled.delegateOriginalBodyToSyntheticHelper(1)
            } else {
                rawRefreshEnabled
            }
            refreshEnabled.addInstructions(
                0,
                """
                    invoke-static {}, $LOCKET_PERFORMANCE_BOOST_CLASS->shouldSuppressAppCheckRefresh()Z
                    move-result v0
                    if-eqz v0, :lp_appcheck_refresh_stock
                    const/4 v0, 0x0
                    return v0
                    :lp_appcheck_refresh_stock
                    nop
                """.trimIndent(),
            )
        }

        val setAutoRefresh = appCheckSetAutoRefreshFingerprint.method
        if (!setAutoRefresh.containsCallToMethod(LOCKET_PERFORMANCE_BOOST_CLASS, "resolveAppCheckAutoRefreshEnabled")) {
            // `setTokenAutoRefreshEnabled(String, boolean)` has 0 local registers in R8 builds
            // (`regs=3, ins=3, locals=0`: p0=this, p1=appName, p2=isTokenAutoRefreshEnabled).
            // Rewriting `p2` in place requires zero locals and actively passes `false` through
            // to `FirebaseAppCheck.setTokenAutoRefreshEnabled(false)` when boost is active.
            setAutoRefresh.addInstructions(
                0,
                """
                    invoke-static/range {p2 .. p2}, $LOCKET_PERFORMANCE_BOOST_CLASS->resolveAppCheckAutoRefreshEnabled(Z)Z
                    move-result p2
                """.trimIndent(),
            )
        }

        // 3b. Fast-fail RNFBAppCheck Provider::getToken() when App Check suppression is active.
        val rawProviderGetToken = rnfbAppCheckProviderGetTokenFingerprint.method
        if (!rawProviderGetToken.containsCallToMethod(LOCKET_PERFORMANCE_BOOST_CLASS, "shouldSuppressAppCheckRefresh")) {
            val providerGetToken = if (rawProviderGetToken.localRegisterCount() < 2) {
                rawProviderGetToken.delegateOriginalBodyToSyntheticHelper(2)
            } else {
                rawProviderGetToken
            }
            providerGetToken.addInstructions(
                0,
                """
                    invoke-static {}, $LOCKET_PERFORMANCE_BOOST_CLASS->shouldSuppressAppCheckRefresh()Z
                    move-result v0
                    if-eqz v0, :lp_appcheck_provider_stock
                    new-instance v0, Ljava/lang/IllegalStateException;
                    const-string v1, "App Check bypassed on patched build"
                    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V
                    invoke-static {v0}, $GMS_TASKS_CLASS->forException(Ljava/lang/Exception;)$GMS_TASK_TYPE
                    move-result-object v0
                    return-object v0
                    :lp_appcheck_provider_stock
                    nop
                """.trimIndent(),
            )
        }

        // 3c. Zero-alloc fast-path on FirebaseContextProvider.getAppCheckToken(Z) -> Tasks.forResult(null).
        fun findAppCheckTokenMethods(cls: MutableClass): List<MutableMethod> =
            cls.methods.filter { method ->
                method.implementation != null &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == "Z" &&
                    method.returnType == GMS_TASK_TYPE &&
                    method.callsMethod(ATOMIC_REFERENCE_CLASS, "get", emptyList(), "Ljava/lang/Object;") &&
                    method.callsMethod(GMS_TASKS_CLASS, "forResult", listOf("Ljava/lang/Object;"), GMS_TASK_TYPE)
            }

        val resolvedProviderTarget: Pair<MutableClass, MutableMethod> = run {
            val initClassDef = firebaseContextProviderInitFingerprint.classDefOrNull
            if (initClassDef != null) {
                val initClass = mutableClassDefBy(initClassDef.type)
                val candidates = findAppCheckTokenMethods(initClass)
                if (candidates.size == 1) {
                    return@run initClass to candidates.single()
                }
            }
            val fallbackClassDef = firebaseContextProviderErrorFallbackFingerprint.classDefOrNull
                ?: throw PatchException(
                    "Could not locate FirebaseContextProvider class via '<init>' or App Check error string.",
                )
            val fallbackClass = mutableClassDefBy(fallbackClassDef.type)
            val directMatches = findAppCheckTokenMethods(fallbackClass)
            if (directMatches.size == 1) {
                return@run fallbackClass to directMatches.single()
            }
            // If R8 extracted the continuation lambda onto a separate class, inspect its instance
            // field types (and enclosing outer class if inner) to locate FirebaseContextProvider.
            val candidateTypes = LinkedHashSet<String>()
            val dollarIdx = fallbackClass.type.indexOf('$')
            if (dollarIdx > 0) {
                candidateTypes.add(fallbackClass.type.substring(0, dollarIdx) + ";")
            }
            for (field in fallbackClass.fields) {
                if (AccessFlags.STATIC.isSet(field.accessFlags)) continue
                val ft = field.type
                if (ft.startsWith("L") &&
                    !ft.startsWith("Ljava/") &&
                    !ft.startsWith("Landroid/") &&
                    !ft.startsWith("Lcom/google/android/gms/")
                ) {
                    candidateTypes.add(ft)
                }
            }
            val resolvedMatches = candidateTypes.mapNotNull { candType ->
                val candClass = runCatching { mutableClassDefBy(candType) }.getOrNull() ?: return@mapNotNull null
                val hits = findAppCheckTokenMethods(candClass)
                if (hits.size == 1) candClass to hits.single() else null
            }
            resolvedMatches.singleOrNull() ?: throw PatchException(
                "Expected 1 FirebaseContextProvider.getAppCheckToken(Z)Task candidate from ${fallbackClass.type} " +
                    "(fieldTypes=$candidateTypes), found ${resolvedMatches.size}.",
            )
        }
        val rawGetAppCheckToken = resolvedProviderTarget.second
        if (!rawGetAppCheckToken.containsCallToMethod(LOCKET_PERFORMANCE_BOOST_CLASS, "shouldSuppressAppCheckRefresh")) {
            val getAppCheckToken = if (rawGetAppCheckToken.localRegisterCount() < 1) {
                rawGetAppCheckToken.delegateOriginalBodyToSyntheticHelper(1)
            } else {
                rawGetAppCheckToken
            }
            getAppCheckToken.addInstructions(
                0,
                """
                    invoke-static {}, $LOCKET_PERFORMANCE_BOOST_CLASS->shouldSuppressAppCheckRefresh()Z
                    move-result v0
                    if-eqz v0, :lp_ctx_appcheck_stock
                    const/4 v0, 0x0
                    invoke-static {v0}, $GMS_TASKS_CLASS->forResult(Ljava/lang/Object;)$GMS_TASK_TYPE
                    move-result-object v0
                    return-object v0
                    :lp_ctx_appcheck_stock
                    nop
                """.trimIndent(),
            )
        }

        // 4. HBC v96 Remote Config guards for History pagination, archive window, gallery, friends & journal depth.
        queueBundleMutations(
            "History speed & cache boost",
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerV4PageSize",
                configKey = "android_history_manager_v4_page_size",
                intValue = 72,
                requiredStrings = listOf("android_history_manager_v4_page_size"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerMaxWindowSize",
                configKey = "android_history_manager_v4_page_size",
                intValue = 5000,
                requiredStrings = listOf("android_history_manager_max_window_size"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerV3SnapshotSize",
                configKey = "android_history_manager_v4_page_size",
                intValue = 150,
                requiredStrings = listOf("android_history_manager_v3_snapshot_size"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerV4MinResults",
                configKey = "android_history_manager_v4_page_size",
                intValue = 120,
                requiredStrings = listOf("android_history_manager_v4_min_results"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidGalleryInitialNum",
                configKey = "android_history_manager_v4_page_size",
                intValue = 30,
                requiredStrings = listOf("android_gallery_initial_num"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidGalleryWindowSize",
                configKey = "android_history_manager_v4_page_size",
                intValue = 15,
                requiredStrings = listOf("android_gallery_window_size"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidFetchUsersBatchSize",
                configKey = "android_history_manager_v4_page_size",
                intValue = 100,
                requiredStrings = listOf("android_fetch_users_batch_size"),
            ),
            HermesMutation.GuardDoubleWithRNFBConfig(
                functionName = "androidHistoryCacheMaxWindowAgeMs",
                configKey = "android_history_manager_v4_page_size",
                doubleValue = 7_776_000_000.0, // 90 days
                requiredStrings = listOf("android_history_cache_max_window_age_ms"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidHistoryCacheIgnoreReachedEnd",
                configKey = "android_history_manager_v4_page_size",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                requiredStrings = listOf("android_history_cache_ignore_reached_end"),
            ),
            HermesMutation.GuardDoubleWithRNFBConfig(
                functionName = "androidFriendsCacheThresholdMs",
                configKey = "android_history_manager_v4_page_size",
                doubleValue = 604_800_000.0, // 7 days
                requiredStrings = listOf("android_friends_cache_threshold_ms"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidJournalingCachedMonths",
                configKey = "android_history_manager_v4_page_size",
                intValue = resolvedMonths,
                requiredStrings = listOf("android_journaling_cached_months"),
                valueKey = "android_journaling_cached_months",
            ),
        )
    }
}

private fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.callsMethod(
    definingClass: String,
    methodName: String,
    paramTypes: List<String>,
    returnType: String,
): Boolean = instructions.any { insn ->
    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
    ref != null &&
        ref.definingClass == definingClass &&
        ref.name == methodName &&
        ref.returnType == returnType &&
        ref.parameterTypes.size == paramTypes.size &&
        ref.parameterTypes.map { it.toString() } == paramTypes
}
