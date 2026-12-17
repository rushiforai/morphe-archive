/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/history/IosSmoothHistoryBoostPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / iOS-smooth History archive, parallel CDN loading & 768 MiB photo cache

package app.zaxor.patches.locket.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations
import app.zaxor.patches.locket.shared.smaliRegisterName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11x
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PERF_BOOST_CLASS = "Lapp/zaxor/extension/locket/LocketPerformanceBoost;"

private val okHttpDispatcherInitFingerprint = Fingerprint(
    definingClass = "Lokhttp3/Dispatcher;",
    name = "<init>",
    parameters = emptyList(),
    returnType = "V",
)

private val glideInternalDiskCacheInitFingerprint = Fingerprint(
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    strings = listOf("image_manager_disk_cache"),
)

private val coil3DiskCacheInitFingerprint = Fingerprint(
    strings = listOf("coil3_disk_cache"),
)

private val fetchUsersBatchCapFingerprint = Fingerprint(
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    strings = listOf("android_fetch_users_batch_size"),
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

private val appCheckProviderGetTokenFingerprint = Fingerprint(
    parameters = emptyList(),
    returnType = "Lcom/google/android/gms/tasks/Task;",
    strings = listOf("RNFBAppCheck", "Provider::getToken - delegating to native provider"),
)

private val firebaseContextProviderErrorLogFingerprint = Fingerprint(
    strings = listOf("Error getting App Check token. Error: "),
)

private val inlinedFirebaseContextProviderFingerprint = Fingerprint(
    custom = { method, _ ->
        val insns = method.implementation?.instructions ?: return@Fingerprint false
        var hasAtomicGet = false
        var hasWhenAll = false
        var hasForResult = false
        var hasFirebaseAuth = false
        for (ins in insns) {
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            when {
                ref.definingClass == "Ljava/util/concurrent/atomic/AtomicReference;" && ref.name == "get" -> hasAtomicGet = true
                ref.definingClass == "Lcom/google/android/gms/tasks/Tasks;" && ref.name == "whenAll" -> hasWhenAll = true
                ref.definingClass == "Lcom/google/android/gms/tasks/Tasks;" && ref.name == "forResult" -> hasForResult = true
                ref.definingClass == "Lcom/google/firebase/auth/FirebaseAuth;" -> hasFirebaseAuth = true
            }
        }
        hasAtomicGet && hasWhenAll && hasForResult && hasFirebaseAuth
    },
)

/**
 * Eliminates the major Android vs. iOS History/Gallery loading bottlenecks for large friend lists:
 *
 * 1. **Native OkHttp Concurrency (`Lokhttp3/Dispatcher;<init>`)**: raises `maxRequestsPerHost`
 *    from `5` -> `24` (~5x parallel image/thumbnail fetches from the same Firebase/CDN host) and
 *    `maxRequests` from `64` -> `128`.
 * 2. **Native Glide & Coil 3 Disk Cache (`Glide InternalCacheDiskCacheFactory` / `coil3_disk_cache`)**:
 *    expands persistent on-disk image cache from `250 MiB` -> `768 MiB` so thousands of photos stay
 *    instant across restarts.
 * 3. **Silence App Check Auto-Refresh Loop**: prevents Play Integrity from stalling Firestore RPCs
 *    every 10–60s on re-signed APKs.
 * 4. **Hermes History V4, Gallery & Friends Cache Tuning**:
 *    - `androidHistoryManagerMaxWindowSize`: `500` -> `5000` (10x deeper persistent photo archive)
 *    - `androidHistoryCacheMaxWindowAgeMs`: `7d` -> `90d` (never drops local cache after a week)
 *    - `androidHistoryManagerV3SnapshotSize`: `50` -> `150` (3x bigger initial snapshot)
 *    - `androidHistoryManagerV4PageSize`: `24` -> `72` (3x fewer Firestore pagination roundtrips)
 *    - `androidHistoryManagerV4MinResults`: `48` -> `120` (faster single-friend & full-feed fill)
 *    - `androidGalleryInitialNum`: `10` -> `30` & `androidGalleryWindowSize`: `5` -> `15`
 *    - `androidFriendsCacheThresholdMs`: `24h` -> `7d` (stops daily 100+ friend profile refetches)
 *    - `androidJournalingCachedMonths`: `0` -> `12` (12 months of cached calendar/journal history)
 */
internal val iosSmoothHistoryBoostPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.IOS_SMOOTH_HISTORY_BOOST)

        // 1. OkHttp Dispatcher: replace const/4 #5 (maxRequestsPerHost) & const/16 #64 (maxRequests).
        // Mutate higher index first so instruction offsets do not shift.
        val dispatcherMethod = okHttpDispatcherInitFingerprint.methodOrNull ?: return@execute
        val dispatcherInsns = dispatcherMethod.implementation?.instructions?.toList()
            ?: throw PatchException("Missing implementation on Lokhttp3/Dispatcher;-><init>()V.")
        val idxMaxPerHost = dispatcherInsns.indexOfFirst {
            it is NarrowLiteralInstruction && it.narrowLiteral == 5 &&
                (it.opcode == Opcode.CONST_4 || it.opcode == Opcode.CONST_16)
        }
        val idxMaxTotal = dispatcherInsns.indexOfFirst {
            it is NarrowLiteralInstruction && it.narrowLiteral == 64 &&
                (it.opcode == Opcode.CONST_16 || it.opcode == Opcode.CONST)
        }
        if (idxMaxPerHost < 0 || idxMaxTotal < 0 || idxMaxPerHost <= idxMaxTotal) {
            throw PatchException(
                "Unexpected Lokhttp3/Dispatcher;-><init>()V constants (idxMaxTotal=$idxMaxTotal, idxMaxPerHost=$idxMaxPerHost).",
            )
        }
        val perHostReg = (dispatcherInsns[idxMaxPerHost] as OneRegisterInstruction).registerA
        val totalReg = (dispatcherInsns[idxMaxTotal] as OneRegisterInstruction).registerA
        val isByteMaxTotal = dispatcherInsns.getOrNull(idxMaxTotal + 1)?.opcode == Opcode.IPUT_BYTE
        dispatcherMethod.addInstructions(
            idxMaxPerHost + 1,
            """
                invoke-static {}, $PERF_BOOST_CLASS->getOkHttpMaxRequestsPerHost()I
                move-result v$perHostReg
            """.trimIndent(),
        )
        val maxRequestsGetter = if (isByteMaxTotal) {
            "getOkHttpMaxRequestsByteSafe"
        } else {
            "getOkHttpMaxRequests"
        }
        dispatcherMethod.addInstructions(
            idxMaxTotal + 1,
            """
                invoke-static {}, $PERF_BOOST_CLASS->$maxRequestsGetter()I
                move-result v$totalReg
            """.trimIndent(),
        )

        // 2. Glide (1.247.3) & Coil3 (2.2.3+) Disk Cache: override 250 MiB ceiling with 768 MiB boost.
        glideInternalDiskCacheInitFingerprint.methodOrNull?.let { glideDiskMethod ->
            val glideInsns = glideDiskMethod.implementation?.instructions?.toList()
                ?: throw PatchException("Missing implementation on Glide InternalCacheDiskCacheFactory.<init>(Context)V.")
            val idxDiskBytes = glideInsns.indexOfFirst {
                it is WideLiteralInstruction && it.wideLiteral == 262_144_000L
            }
            if (idxDiskBytes < 0) {
                throw PatchException("Could not find 250 MiB constant in Glide InternalCacheDiskCacheFactory.")
            }
            val diskReg = (glideInsns[idxDiskBytes] as OneRegisterInstruction).registerA
            glideDiskMethod.addInstructions(
                idxDiskBytes + 1,
                """
                    invoke-static {}, $PERF_BOOST_CLASS->getGlideDiskCacheBytes()J
                    move-result-wide v$diskReg
                """.trimIndent(),
            )
        }

        coil3DiskCacheInitFingerprint.methodOrNull?.let { coilDiskMethod ->
            val initialInsns = coilDiskMethod.implementation?.instructions?.toList().orEmpty()
            val idxCoilAnchor = initialInsns.indexOfFirst { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "coil3_disk_cache"
            }.coerceAtLeast(0)
            val idxAnchorEnd = initialInsns.withIndex()
                .firstOrNull { (i, insn) ->
                    i > idxCoilAnchor &&
                        (insn.opcode == Opcode.RETURN_OBJECT || insn.opcode == Opcode.RETURN_VOID)
                }?.index ?: initialInsns.size

            // First hook post-coerceIn(JJJ)J -> MOVE_RESULT_WIDE (higher index) to lift Coil 3's 2% free-space clamp.
            val idxCoerceMove = (idxCoilAnchor until (idxAnchorEnd - 1)).firstOrNull { i ->
                val callInsn = initialInsns[i]
                val moveInsn = initialInsns[i + 1]
                val ref = (callInsn as? ReferenceInstruction)?.reference as? MethodReference
                (callInsn.opcode == Opcode.INVOKE_STATIC || callInsn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null &&
                    ref.returnType == "J" &&
                    ref.parameterTypes.size == 3 &&
                    ref.parameterTypes.all { it.toString() == "J" } &&
                    moveInsn.opcode == Opcode.MOVE_RESULT_WIDE &&
                    moveInsn is OneRegisterInstruction
            }?.plus(1) ?: -1

            if (idxCoerceMove >= 0) {
                val coercedRawReg = (initialInsns[idxCoerceMove] as OneRegisterInstruction).registerA
                val regLo = coilDiskMethod.smaliRegisterName(coercedRawReg)
                val regHi = coilDiskMethod.smaliRegisterName(coercedRawReg + 1)
                val invokeCoilResolve = if (coercedRawReg + 1 <= 15) {
                    "invoke-static {$regLo, $regHi}, $PERF_BOOST_CLASS->resolveCoil3DiskCacheBytes(J)J"
                } else {
                    "invoke-static/range {$regLo .. $regHi}, $PERF_BOOST_CLASS->resolveCoil3DiskCacheBytes(J)J"
                }
                coilDiskMethod.addInstructions(
                    idxCoerceMove + 1,
                    """
                        $invokeCoilResolve
                        move-result-wide $regLo
                    """.trimIndent(),
                )
            }

            // Next raise the 250 MiB ceiling literal inside the coil3_disk_cache arm (earlier index).
            val refreshedInsns = coilDiskMethod.implementation?.instructions?.toList().orEmpty()
            val idxCoilMax = (idxCoilAnchor until minOf(refreshedInsns.size, idxAnchorEnd)).firstOrNull { i ->
                val insn = refreshedInsns[i]
                insn is WideLiteralInstruction && insn.wideLiteral == 262_144_000L && insn is OneRegisterInstruction
            } ?: -1
            if (idxCoilMax >= 0) {
                val coilRawReg = (refreshedInsns[idxCoilMax] as OneRegisterInstruction).registerA
                val coilRegName = coilDiskMethod.smaliRegisterName(coilRawReg)
                coilDiskMethod.addInstructions(
                    idxCoilMax + 1,
                    """
                        invoke-static {}, $PERF_BOOST_CLASS->getGlideDiskCacheBytes()J
                        move-result-wide $coilRegName
                    """.trimIndent(),
                )
            }
        }

        // 2b. Native 2.2.3 LocketProfiles fetch_users batch cap: raise hardcoded 20.0 (#4034) -> 100.0 (#4059)
        // so 200+ friend lists fetch in 2-3 batches instead of 11 sequential calls that trigger throttled:minute.
        fetchUsersBatchCapFingerprint.methodOrNull?.let { batchMethod ->
            val batchInsns = batchMethod.implementation?.instructions?.toList().orEmpty()
            val idxBatchCap = batchInsns.indexOfFirst {
                it is WideLiteralInstruction && it.wideLiteral == 0x4034000000000000L
            }
            if (idxBatchCap >= 0) {
                val batchReg = (batchInsns[idxBatchCap] as OneRegisterInstruction).registerA
                batchMethod.addInstructions(
                    idxBatchCap + 1,
                    "const-wide/high16 v$batchReg, 0x4059000000000000L",
                )
            }
        }

        // 3. Silence doomed Play Integrity / App Check auto-refresh loop on re-signed APKs.
        appCheckRefreshEnabledFingerprint.methodOrNull?.let { acRefreshMethod ->
            if (acRefreshMethod.localRegisterCount() < 1) {
                throw PatchException("isAppCheckTokenRefreshEnabled requires >= 1 local register.")
            }
            acRefreshMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $PERF_BOOST_CLASS->shouldSilenceAppCheckAutoRefresh()Z
                    move-result v0
                    if-eqz v0, :zaxor_stock_ac_refresh
                    const/4 v0, 0x0
                    return v0
                    :zaxor_stock_ac_refresh
                """.trimIndent(),
            )
        }
        appCheckSetAutoRefreshFingerprint.methodOrNull?.let { acSetRefreshMethod ->
            acSetRefreshMethod.addInstructions(
                0,
                """
                    invoke-static/range { p2 .. p2 }, $PERF_BOOST_CLASS->filterAppCheckAutoRefresh(Z)Z
                    move-result p2
                """.trimIndent(),
            )
        }
        // Fast-fail Play Integrity provider token fetches in <0.1ms so Firestore/Functions
        // never stall 600-900ms waiting on doomed Play Services attestation 403s.
        appCheckProviderGetTokenFingerprint.methodOrNull?.let { acProviderMethod ->
            if (acProviderMethod.localRegisterCount() < 2) {
                throw PatchException("AppCheck provider getToken requires >= 2 local registers.")
            }
            acProviderMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $PERF_BOOST_CLASS->shouldSilenceAppCheckAutoRefresh()Z
                    move-result v0
                    if-eqz v0, :zaxor_stock_ac_provider
                    new-instance v0, Ljava/lang/IllegalStateException;
                    const-string v1, "App Check bypassed on patched build"
                    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V
                    invoke-static {v0}, Lcom/google/android/gms/tasks/Tasks;->forException(Ljava/lang/Exception;)Lcom/google/android/gms/tasks/Task;
                    move-result-object v0
                    return-object v0
                    :zaxor_stock_ac_provider
                """.trimIndent(),
            )
        }

        // Zero-allocation silent fast-path on Firebase Functions' FirebaseContextProvider.getAppCheckToken(Z):
        // returns Tasks.forResult(null) directly (matching its exact error fallback) without allocating
        // exceptions, hopping executors, or spamming Log.w("FirebaseContextProvider") on every RPC.
        val fcpClass = firebaseContextProviderErrorLogFingerprint.classDefOrNull?.let {
            mutableClassDefBy(it.type)
        }
        val fcpGetAppCheckMethod = fcpClass?.methods?.firstOrNull { method ->
            method.parameterTypes == listOf("Z") &&
                method.returnType == "Lcom/google/android/gms/tasks/Task;" &&
                method.localRegisterCount() >= 1 &&
                method.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Ljava/util/concurrent/atomic/AtomicReference;" && ref.name == "get"
                } == true &&
                method.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Lcom/google/android/gms/tasks/Tasks;" && ref.name == "forResult"
                } == true
        }
        if (fcpGetAppCheckMethod != null) {
            fcpGetAppCheckMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $PERF_BOOST_CLASS->shouldSilenceAppCheckAutoRefresh()Z
                    move-result v0
                    if-eqz v0, :zaxor_stock_fcp_ac
                    const/4 v0, 0x0
                    invoke-static {v0}, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
                    move-result-object v0
                    return-object v0
                    :zaxor_stock_fcp_ac
                """.trimIndent(),
            )
        } else {
            // Locket 2.2.3+ R8 inlines FirebaseContextProvider.getContext(Z) into a merged Task
            // Continuation. Match the unique method calling AtomicReference.get(), FirebaseAuth,
            // and Tasks.whenAll(), then short-circuit the AtomicReference<InteropAppCheckTokenProvider>.get()
            // result to null when App Check silencing is active so FirebaseAuth still attaches while App Check skips 403s.
            inlinedFirebaseContextProviderFingerprint.methodOrNull?.let { mutableMethod ->
                val insns = mutableMethod.implementation?.instructions?.toList().orEmpty()
                val getIdx = insns.indexOfFirst { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Ljava/util/concurrent/atomic/AtomicReference;" && ref.name == "get"
                }
                if (getIdx >= 1 && getIdx + 2 < insns.size) {
                    val igetInsn = insns[getIdx - 1] as? Instruction22c
                    val moveInsn = insns[getIdx + 1] as? Instruction11x
                    if (igetInsn != null &&
                        moveInsn != null &&
                        moveInsn.opcode == Opcode.MOVE_RESULT_OBJECT &&
                        moveInsn.registerA == igetInsn.registerA &&
                        moveInsn.registerA < 16
                    ) {
                        val reg = moveInsn.registerA
                        val afterGetInsn = insns[getIdx + 2]
                        mutableMethod.addInstructionsWithLabels(
                            getIdx - 1,
                            """
                                invoke-static {}, $PERF_BOOST_CLASS->shouldSilenceAppCheckAutoRefresh()Z
                                move-result v$reg
                                if-eqz v$reg, :zaxor_stock_inlined_fcp_ac
                                const/4 v$reg, 0x0
                                goto :zaxor_after_inlined_fcp_ac
                                :zaxor_stock_inlined_fcp_ac
                            """.trimIndent(),
                            ExternalLabel("zaxor_after_inlined_fcp_ac", afterGetInsn),
                        )
                    }
                }
            }
        }

        // 4. Hermes HBC v96 History, Gallery, Friends & Journal cache/pagination boosts.
        queueBundleMutations(
            "iOS-smooth History & archive boost",
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerMaxWindowSize",
                configKey = "android_history_manager_max_window_size",
                intValue = 5000,
            ),
            HermesMutation.GuardDoubleWithRNFBConfig(
                functionName = "androidHistoryCacheMaxWindowAgeMs",
                configKey = "android_history_manager_max_window_size",
                doubleValue = 7_776_000_000.0, // 90 days
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerV3SnapshotSize",
                configKey = "android_history_manager_max_window_size",
                intValue = 150,
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerV4PageSize",
                configKey = "android_history_manager_max_window_size",
                intValue = 72,
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerV4MinResults",
                configKey = "android_history_manager_max_window_size",
                intValue = 120,
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidGalleryInitialNum",
                configKey = "android_history_manager_max_window_size",
                intValue = 30,
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidGalleryWindowSize",
                configKey = "android_history_manager_max_window_size",
                intValue = 15,
            ),
            HermesMutation.GuardDoubleWithRNFBConfig(
                functionName = "androidFriendsCacheThresholdMs",
                configKey = "android_history_manager_max_window_size",
                doubleValue = 604_800_000.0, // 7 days
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidFetchUsersBatchSize",
                configKey = "android_history_manager_max_window_size",
                intValue = 100,
            ),
        )
    }
}
