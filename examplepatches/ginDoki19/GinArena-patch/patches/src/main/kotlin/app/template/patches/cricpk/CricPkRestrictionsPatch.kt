package app.template.patches.cricpk

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.string
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_CRICPK_BUILD8
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val DATA_HELPER = "Lcom/pro/cricpk/utils/DataHelper;"
private const val FETCH_WRAPPER = "Lcom/bumptech/glide/f;"
private const val MAIN_ACTIVITY = "Lcom/pro/cricpk/activites/MainActivity;"
private const val SPLASH_ACTIVITY = "Lcom/pro/cricpk/activites/SplashActivity;"
private const val PLAYER_ACTIVITY = "Lcom/pro/cricpk/activites/PlayerActivity;"
private const val PATCH_MARKER_PREFIX = "ginCricPk25Options"
private const val CRICPK_STALE_DEFAULT_HOST = "https://snndndndsd.click/"
private const val CRICPK_LIVE_CONFIG_HOST = "https://lelednmsam.space/"

private object DataHelperClinitFingerprint : Fingerprint(
    definingClass = DATA_HELPER,
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("native-lib")),
)

private object DataHelperMyAppFingerprint : Fingerprint(
    definingClass = DATA_HELPER,
    name = "MyApp",
    returnType = "[B",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

private object FetchWrapperFingerprint : Fingerprint(
    definingClass = FETCH_WRAPPER,
    name = "l",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;", "Ljava/lang/String;", "Lff/q;", "Lqc/k;", "Z",
    ),
)

private object ProxyTrustClientFingerprint : Fingerprint(
    definingClass = "Lqc/b;",
    name = "checkClientTrusted",
    returnType = "V",
    parameters = listOf("[Ljava/security/cert/X509Certificate;", "Ljava/lang/String;"),
    filters = listOf(string("cHJvX2lzX3Bybw==")),
)

private object ProxyTrustServerFingerprint : Fingerprint(
    definingClass = "Lqc/b;",
    name = "checkServerTrusted",
    returnType = "V",
    parameters = listOf("[Ljava/security/cert/X509Certificate;", "Ljava/lang/String;"),
    filters = listOf(string("cHJvX2lzX3Bybw==")),
)

private object SplashCallbackLockoutFingerprint : Fingerprint(
    definingClass = "Landroidx/fragment/app/e;",
    name = "j",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z"),
    filters = listOf(string("cHJvX2lzX3Bybw=="), opcode(Opcode.IF_NEZ)),
)

private object SplashUpdateFingerprint : Fingerprint(
    definingClass = SPLASH_ACTIVITY,
    name = "C",
    returnType = "V",
    parameters = emptyList(),
)

private object PlayerUpdateFingerprint : Fingerprint(
    definingClass = PLAYER_ACTIVITY,
    name = "w",
    returnType = "V",
    parameters = emptyList(),
)

private object PlayerExternalAdFingerprint : Fingerprint(
    definingClass = PLAYER_ACTIVITY,
    name = "y",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
)

private object MainCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object TelegramPromptFingerprint : Fingerprint(
    definingClass = "Lmc/p;",
    name = "a",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

private object AppConfigParserFingerprint : Fingerprint(
    definingClass = "Lha/b;",
    name = "n",
    returnType = "Lpc/a;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/pro/cricpk/app/ProApplication;",
        "Lorg/json/JSONObject;",
    ),
    filters = listOf(string("banner_ad"), string("external_ad_url")),
)

private object SplashCreateFingerprint : Fingerprint(
    definingClass = SPLASH_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object SplashBootstrapHostFingerprint : Fingerprint(
    definingClass = SPLASH_ACTIVITY,
    name = "x",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("api_host"), string("https://error_pro.com")),
)

private object RemoteConfigCompleteFingerprint : Fingerprint(
    definingClass = "Landroidx/fragment/app/e;",
    name = "l",
    returnType = "V",
    parameters = listOf("Lp8/q;"),
    filters = listOf(string("api_url"), string("api_host")),
)

/**
 * Build-8-only restriction bypass for CricPK. The shared fetch dispatcher and the native response
 * decoder are deliberately preserved functionally: the dispatcher still issues the same request,
 * while MyApp is ported to the already-verified AES-CBC response transform so the re-signed APK
 * does not depend on the stock signer or execute its JNI anti-instrumentation checks.
 */
@Suppress("unused")
val cricPkBuild8RestrictionsPatch = bytecodePatch(
    name = "Remove ads & restrictions",
    description = "Suppresses in-app banners/startup promos and playback-launched external ads, removes the automatic Telegram join prompt, and provides push, update, environment and native/telemetry controls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRICPK_BUILD8)
    dependsOn(cricPkOptionsResourcePatch)

    val hidePromoMarquee by cricPkHidePromoMarqueeOption()
    val removePushNotifications by cricPkRemovePushNotificationsOption()
    val bypassUpdateGate by cricPkBypassUpdateGateOption()
    val bypassEnvironmentChecks by cricPkBypassEnvironmentChecksOption()
    val stripNativeAndTelemetryBloat by cricPkStripNativeAndTelemetryBloatOption()

    execute {
        check(
            packageMetadata.packageName == "com.pro.cricpk" &&
                packageMetadata.versionName == "2.5" &&
                packageMetadata.versionCode == "8",
        ) { "This patch only supports CricPK 2.5 (build 8)." }

        val optionMarker = PATCH_MARKER_PREFIX + listOf(
            hidePromoMarquee,
            removePushNotifications,
            bypassUpdateGate,
            bypassEnvironmentChecks,
            stripNativeAndTelemetryBloat,
        ).joinToString("") { if (it == true) "1" else "0" }
        val existingMarkers = classDefByOrNull(DATA_HELPER)?.methods
            ?.filter { it.name.startsWith(PATCH_MARKER_PREFIX) }
            ?.map { it.name }
            ?.toList()
            .orEmpty()
        if (existingMarkers.isNotEmpty()) {
            check(existingMarkers == listOf(optionMarker)) {
                "CricPK build 8 already has the restrictions patch with different options; start from the stock APK."
            }
            return@execute
        }
        val dataHelper = DataHelperClinitFingerprint.classDef

        // Replace the signer-pinned native decoder with its verified Java equivalent. The
        // CricPK certificate SHA-256 is the same as the CricZ/SK Tech/LivXow sibling signer.
        val clinit = DataHelperClinitFingerprint.method
        check(clinit.implementation?.instructions?.any { insn ->
            val reference = (insn as? ReferenceInstruction)?.reference as? StringReference
            reference?.string == "native-lib"
        } == true) {
            "DataHelper.<clinit> no longer matches the audited build-8 library loader"
        }
        clinit.replaceWithCleanBody(
            owner = dataHelper,
            registerCount = 1,
            smaliBody = "return-void",
        )

        val nativeDecoder = DataHelperMyAppFingerprint.method
        val decoder = nativeDecoder.replaceWithCleanBody(
            owner = dataHelper,
            registerCount = 8,
            clearFlags = AccessFlags.NATIVE.value,
            smaliBody = """
                if-eqz p1, :empty_out

                const/4 v0, 0x0
                invoke-static {p1, v0}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
                move-result-object v0
                if-eqz v0, :empty_out
                array-length v1, v0
                if-lez v1, :empty_out

                # Native transform: swap each adjacent byte pair, then reverse the byte sequence.
                const/4 v2, 0x1
                :swap_loop
                if-ge v2, v1, :swap_done
                add-int/lit8 v3, v2, -0x1
                aget-byte v4, v0, v3
                aget-byte v5, v0, v2
                aput-byte v5, v0, v3
                aput-byte v4, v0, v2
                add-int/lit8 v2, v2, 0x2
                goto :swap_loop
                :swap_done

                const/4 v2, 0x0
                add-int/lit8 v3, v1, -0x1
                :reverse_loop
                if-ge v2, v3, :reverse_done
                aget-byte v4, v0, v2
                aget-byte v5, v0, v3
                aput-byte v5, v0, v2
                aput-byte v4, v0, v3
                add-int/lit8 v2, v2, 0x1
                add-int/lit8 v3, v3, -0x1
                goto :reverse_loop
                :reverse_done

                const/4 v1, 0x0
                invoke-static {v0, v1}, Landroid/util/Base64;->decode([BI)[B
                move-result-object v0
                if-eqz v0, :empty_out
                array-length v1, v0
                if-lez v1, :empty_out

                sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;
                const-string v2, "ST00ZGt3UGlPdVJP"
                invoke-virtual {v2, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B
                move-result-object v2
                new-instance v3, Ljavax/crypto/spec/SecretKeySpec;
                const-string v4, "AES"
                invoke-direct {v3, v2, v4}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

                const-string v2, "lR4ckd2WT1sdkEvU"
                invoke-virtual {v2, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B
                move-result-object v2
                new-instance v4, Ljavax/crypto/spec/IvParameterSpec;
                invoke-direct {v4, v2}, Ljavax/crypto/spec/IvParameterSpec;-><init>([B)V

                const-string v2, "AES/CBC/PKCS5Padding"
                invoke-static {v2}, Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;)Ljavax/crypto/Cipher;
                move-result-object v2
                const/4 v5, 0x2
                invoke-virtual {v2, v5, v3, v4}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;Ljava/security/spec/AlgorithmParameterSpec;)V
                invoke-virtual {v2, v0}, Ljavax/crypto/Cipher;->doFinal([B)[B
                move-result-object v0
                if-eqz v0, :empty_out
                return-object v0

                :empty_out
                const/4 v0, 0x0
                new-array v0, v0, [B
                return-object v0
            """,
        )
        val decoderImpl = decoder.implementation!!
        val emptyOutIndex = decoderImpl.instructions.size - 3
        check(decoderImpl.instructions[emptyOutIndex].opcode == Opcode.CONST_4) {
            "Unexpected DataHelper decoder fallback layout"
        }
        decoderImpl.addCatch(
            "Ljava/lang/Throwable;",
            decoderImpl.newLabelForIndex(0),
            decoderImpl.newLabelForIndex(emptyOutIndex),
            decoderImpl.newLabelForIndex(emptyOutIndex),
        )

        // The stock Remote Config defaults bundle contains a dead api_url (`snndndndsd.click`).
        // Splash caches that value as api_host, then the next launch skips Remote Config entirely
        // and goes straight to the dead host. Replace that known stale cache with the currently
        // verified live host. Also guard the Remote Config completion path, so a failed fetch that
        // leaves the stale/empty default cannot strand startup on the generic connection screen.
        val splashBootstrap = SplashBootstrapHostFingerprint.method
        val cachedFetchCalls = splashBootstrap.instructions.withIndex().filter { (_, insn) ->
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@filter false
            val method = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
            method.definingClass == SPLASH_ACTIVITY && method.name == "w" &&
                method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;")
        }
        check(cachedFetchCalls.size == 1) { "Could not uniquely locate SplashActivity cached api_host dispatch" }
        val cachedFetchIndex = cachedFetchCalls.single().index
        // The previous build only repaired the stock's one known dead default. The device can have
        // any older api_host cached, so make the cached branch use the currently verified endpoint
        // unconditionally. Replace the invocation with a literal load at the same branch target,
        // then reinsert the original call immediately afterward.
        splashBootstrap.replaceInstruction(
            cachedFetchIndex,
            BuilderInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(CRICPK_LIVE_CONFIG_HOST)),
        )
        splashBootstrap.addInstructions(
            cachedFetchIndex + 1,
            "invoke-virtual {p0, v1}, $SPLASH_ACTIVITY->w(Ljava/lang/String;)V",
        )

        val remoteConfigComplete = RemoteConfigCompleteFingerprint.method
        val apiUrlConstIndex = remoteConfigComplete.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.CONST_STRING &&
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "api_url"
        }
        check(apiUrlConstIndex >= 0) { "Could not find api_url read in Firebase Remote Config completion" }
        val apiUrlGetterIndex = (apiUrlConstIndex + 1 until remoteConfigComplete.instructions.size).firstOrNull { index ->
            val insn = remoteConfigComplete.instructions[index]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
            val method = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
            method.definingClass == "Lxb/b;" && method.name == "a" &&
                method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                method.returnType == "Ljava/lang/String;"
        } ?: throw PatchException("Could not find Firebase Remote Config api_url getter")
        val apiUrlResultIndex = apiUrlGetterIndex + 1
        check(remoteConfigComplete.instructions.getOrNull(apiUrlResultIndex)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Firebase Remote Config api_url getter has no object result"
        }
        remoteConfigComplete.addInstructions(apiUrlResultIndex + 1, """
            const-string v2, "$CRICPK_STALE_DEFAULT_HOST"
            invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v2
            if-nez v2, :cricpk_use_live_config_host
            const-string v2, "https://error_pro.com"
            invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v2
            if-nez v2, :cricpk_use_live_config_host
            invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
            move-result v2
            if-eqz v2, :cricpk_remote_host_ready
            :cricpk_use_live_config_host
            const-string p1, "$CRICPK_LIVE_CONFIG_HOST"
            :cricpk_remote_host_ready
        """.trimIndent())

        // This build's own ad surfaces are server-fed, not supplied by AdMob:
        // - banner_ad/banner_ad_action populate the injected event-list card;
        // - start_ad/start_ad_action show the startup promo fragment;
        // - PlayerActivity launches external_ad_url in Chrome while opening streams.
        // Blank the four app-config fields before they reach either home adapter, and
        // branch around the player-side external URL launcher regardless of cached prefs.
        val appConfigParser = AppConfigParserFingerprint.method
        listOf("D", "E", "F", "G").forEach { fieldName ->
            val writes = appConfigParser.instructions.withIndex().filter { (_, insn) ->
                if (insn.opcode != Opcode.IPUT_OBJECT) return@filter false
                val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    ?: return@filter false
                field.definingClass == "Lpc/a;" && field.name == fieldName &&
                    field.type == "Ljava/lang/String;"
            }
            check(writes.size == 1) {
                "Expected one app-config ad field write for Lpc/a;->$fieldName, found ${writes.size}"
            }
            appConfigParser.addInstructions(writes.single().index + 1, """
                const-string v3, ""
                iput-object v3, v0, Lpc/a;->$fieldName:Ljava/lang/String;
            """.trimIndent())
        }

        val playerAdMethod = PlayerExternalAdFingerprint.method
        val externalAdKeyIndex = playerAdMethod.instructions.indexOfLast { insn ->
            (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "external_ad_enabled"
        }
        check(externalAdKeyIndex >= 0) { "Could not find PlayerActivity external_ad_enabled preference gate" }
        val externalAdBranch = (externalAdKeyIndex + 1 until playerAdMethod.instructions.size).firstOrNull { index ->
            playerAdMethod.instructions[index].opcode == Opcode.IF_EQZ &&
                playerAdMethod.instructions[index] is BuilderOffsetInstruction
        } ?: throw PatchException("Could not find the PlayerActivity external-ad dispatch branch")
        val skipExternalAdTarget = (playerAdMethod.instructions[externalAdBranch] as BuilderOffsetInstruction).target
        playerAdMethod.replaceInstruction(
            externalAdBranch,
            BuilderInstruction30t(Opcode.GOTO_32, skipExternalAdTarget),
        )

        // All prompt entry points funnel through mc/p.a(Context, telegramUrl); make the
        // dialog launcher inert so startup, back navigation, and activity callbacks cannot
        // show the join card or hand its Telegram URI to Android.
        val telegramPrompt = TelegramPromptFingerprint.method
        telegramPrompt.replaceWithCleanBody(
            owner = TelegramPromptFingerprint.classDef,
            registerCount = 2,
            smaliBody = "return-void",
        )

        if (bypassEnvironmentChecks == true) {
            // Keep the stock f.l -> f.A request/callback path byte-for-byte in place. CricZ and
            // LivXow bypass the guard by redirecting only the root decision to the existing normal
            // request block; do the same here, and neutralize only the subsequent installed-proxy
            // warning result. This avoids replacing the shared fetch wrapper wholesale.
            val fetch = FetchWrapperFingerprint.method
            val rootBranchMatches = fetch.instructions.withIndex().filter { (_, insn) ->
                insn.opcode == Opcode.IF_EQZ
            }
            check(rootBranchMatches.isNotEmpty()) { "Could not find f.l root-guard branch" }
            val rootBranch = rootBranchMatches.first()
            val normalFetchTarget = (rootBranch.value as? BuilderOffsetInstruction)?.target
                ?: throw PatchException("f.l root guard has no normal-fetch target")
            fetch.replaceInstruction(rootBranch.index, BuilderInstruction30t(Opcode.GOTO_32, normalFetchTarget))

            val proxyCalls = fetch.instructions.withIndex().filter { (_, insn) ->
                if (insn.opcode != Opcode.INVOKE_STATIC) return@filter false
                val method = ((insn as? ReferenceInstruction)?.reference as? MethodReference)
                    ?: return@filter false
                method.definingClass == "Lcom/google/android/gms/internal/measurement/l4;" &&
                    method.name == "s" && method.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;")
            }
            check(proxyCalls.size == 2) { "Unexpected f.l proxy-warning call count: ${proxyCalls.size}" }
            val proxyCall = proxyCalls.last()
            val moveResultIndex = proxyCall.index + 1
            val moveResult = fetch.instructions.getOrNull(moveResultIndex)
            check(moveResult?.opcode == Opcode.MOVE_RESULT) { "f.l warning check has no move-result" }
            val warningRegister = (moveResult as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("f.l warning check result register is missing")
            fetch.replaceInstruction(
                proxyCall.index,
                BuilderInstruction11n(Opcode.CONST_4, warningRegister, 0),
            )
            fetch.replaceInstruction(moveResultIndex, BuilderInstruction10x(Opcode.NOP))

            // Mirror the sibling patches' narrow TLS restriction bypass: skip only CricPK's
            // SubjectDN-based proxy/capture-app rejection, then delegate to Android's normal trust
            // manager so ordinary certificate-chain validation remains enabled.
            listOf(ProxyTrustClientFingerprint.method, ProxyTrustServerFingerprint.method).forEach { trustMethod ->
                trustMethod.replaceWithCleanBody(
                    owner = ProxyTrustClientFingerprint.classDef,
                    registerCount = 5,
                    smaliBody = """
                        iget-object v0, p0, Lqc/b;->a:Ljavax/net/ssl/X509TrustManager;
                        invoke-interface {v0, p1, p2}, Ljavax/net/ssl/X509TrustManager;->${trustMethod.name}([Ljava/security/cert/X509Certificate;Ljava/lang/String;)V
                        return-void
                    """,
                )
            }

            // The app.txt callback has a second permanent proxy-lockout branch keyed by the same
            // marker. Let the standard retry/error UI handle it instead of setting the latched block.
            val splashCallback = SplashCallbackLockoutFingerprint.method
            val lockoutBranches = splashCallback.instructions.withIndex().filter { (index, insn) ->
                if (insn.opcode != Opcode.IF_NEZ || index < 3) return@filter false
                val markerInsn = splashCallback.instructions[index - 3] as? ReferenceInstruction
                val markerRef = markerInsn?.reference as? StringReference
                markerRef?.string == "cHJvX2lzX3Bybw==" &&
                    splashCallback.instructions[index - 1].opcode == Opcode.MOVE_RESULT
            }
            check(lockoutBranches.size == 1) { "Could not uniquely identify SplashActivity proxy lockout" }
            splashCallback.replaceInstruction(lockoutBranches.single().index, BuilderInstruction10x(Opcode.NOP))

        }

        if (removePushNotifications == true) {
            // Android 13+ notification permission prompts are present in Splash and Main startup.
            listOf(MainCreateFingerprint.method, SplashCreateFingerprint.method).forEach { activityCreate ->
                val permissionConst = activityCreate.instructions.indexOfFirst { insn ->
                    val reference = (insn as? ReferenceInstruction)?.reference as? StringReference
                    reference?.string == "android.permission.POST_NOTIFICATIONS"
                }
                check(permissionConst > 0 && activityCreate.instructions[permissionConst - 1].opcode == Opcode.IF_LT) {
                    "Could not identify POST_NOTIFICATIONS SDK gate in ${activityCreate.name}"
                }
                val sdkGate = permissionConst - 1
                val skipTarget = (activityCreate.instructions[sdkGate] as? BuilderOffsetInstruction)?.target
                    ?: throw PatchException("Notification SDK gate has no continuation target")
                activityCreate.replaceInstruction(sdkGate, BuilderInstruction30t(Opcode.GOTO_32, skipTarget))
            }
        }

        if (bypassUpdateGate == true) {
            // Configured Splash update gate: take the original equality-success path, keeping config
            // parsing and activity initialization intact.
            val splashGate = SplashUpdateFingerprint.method
            val splashBranches = splashGate.instructions.withIndex().filter { it.value.opcode == Opcode.IF_EQ }
            check(splashBranches.size == 1) { "Unexpected SplashActivity.C()V version-compare layout" }
            val splashBranch = splashBranches.single()
            val splashTarget = (splashBranch.value as? BuilderOffsetInstruction)?.target
                ?: throw PatchException("Splash update branch has no target")
            splashGate.replaceInstruction(splashBranch.index, BuilderInstruction30t(Opcode.GOTO_32, splashTarget))

            // PlayerActivity has a separate configured update container; force the normal continuation
            // after the local/remote version comparison instead of disabling player setup.
            val playerGate = PlayerUpdateFingerprint.method
            val playerBranches = playerGate.instructions.withIndex().filter { it.value.opcode == Opcode.IF_EQ }
            check(playerBranches.size == 1) { "Unexpected PlayerActivity.w()V version-compare layout" }
            val playerBranch = playerBranches.single()
            val playerTarget = (playerBranch.value as? BuilderOffsetInstruction)?.target
                ?: throw PatchException("Player update branch has no target")
            playerGate.replaceInstruction(playerBranch.index, BuilderInstruction30t(Opcode.GOTO_32, playerTarget))

        }

        if (bypassEnvironmentChecks == true) {
            // MainActivity's consolidated anti-tamper conjunction (`rc.b.a & rc.b.b`) branches to a
            // fail-fast block when false. NOP only that conditional; proceed through normal startup.
            val mainCreate = MainCreateFingerprint.method
            val mainInsns = mainCreate.instructions
            val tamperBranchMatches = mainInsns.indices.filter { index ->
                val insn = mainInsns[index]
                if (insn.opcode != Opcode.IF_EQZ || index < 3) return@filter false
                val and = mainInsns[index - 1]
                val second = mainInsns[index - 2] as? ReferenceInstruction
                val first = mainInsns[index - 3] as? ReferenceInstruction
                val secondField = second?.reference as? FieldReference
                val firstField = first?.reference as? FieldReference
                and.opcode == Opcode.AND_INT_2ADDR &&
                    secondField?.definingClass == "Lrc/b;" && secondField.name == "b" &&
                    firstField?.definingClass == "Lrc/b;" && firstField.name == "a"
            }
            check(tamperBranchMatches.size == 1) { "Could not uniquely identify MainActivity's rc.b tamper gate" }
            mainCreate.replaceInstruction(tamperBranchMatches.single(), BuilderInstruction10x(Opcode.NOP))

        }

        val marker = ImmutableMethod(
            dataHelper.type,
            optionMarker,
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(0),
        ).toMutable()
        marker.addInstructions(0, "return-void")
        check(dataHelper.methods.add(marker)) { "Could not add CricPK build-8 patch marker" }
    }
}
