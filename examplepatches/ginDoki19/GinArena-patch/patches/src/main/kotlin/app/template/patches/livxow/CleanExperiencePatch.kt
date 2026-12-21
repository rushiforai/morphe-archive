package app.template.patches.livxow

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_LIVXOW
import app.template.patches.shared.patching.addOptionMarker
import app.template.patches.shared.patching.apkAlreadyPatched
import app.template.patches.shared.patching.checkOptionMarker
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable

private const val LIVXOW_DATA_HELPER_CLASS = "Lcom/livxow/tv/utils/DataHelper;"

@Suppress("unused")
val removeAdsTelemetryAndRestrictionsPatch = bytecodePatch(
    name = "Remove ads & restrictions",
    description = "Reduces ads and promo popups and offers optional restriction and debloat controls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LIVXOW)

    dependsOn(manifestAndNativeDebloatPatch)

    // Surface all user-configurable options on this single LivXow patch.
    val hidePromoMarquee by hidePromoMarqueeOption()
    val removePushNotifications by removePushNotificationsOption()
    val bypassUpdateGate by bypassUpdateGateOption()
    val bypassEnvironmentChecks by bypassEnvironmentChecksOption()
    val stripNativeAndTelemetryBloat by stripNativeAndTelemetryBloatOption()

    execute {
        // Re-running this patch on an APK it already cleaned up is a no-op, not a failure.
        // Re-patching an output to add a *different* patch is a supported workflow, and the bundle
        // re-enables every default patch each time, so this patch runs again. Without this guard the
        // anchor below no longer matches and the whole run aborts with a bare fingerprint error,
        // taking the patch the user actually asked for down with it.
        check(packageMetadata.packageName == "com.livxow.tv" && packageMetadata.versionName == "2.5" && packageMetadata.versionCode == "7")
        val alreadyCleaned = apkAlreadyPatched(LIVXOW_DATA_HELPER_CLASS)
        val optionMarkerToAdd = checkOptionMarker(
            LIVXOW_DATA_HELPER_CLASS, "ginLivXow25Options",
            listOf(hidePromoMarquee, removePushNotifications, bypassUpdateGate, bypassEnvironmentChecks, stripNativeAndTelemetryBloat),
            pristine = !alreadyCleaned && DataHelperClinitFingerprint.matchOrNull() != null,
        )
        if (alreadyCleaned) return@execute

        // ====================================================================
        // 1. Replace Native Signature-Locked `DataHelper.MyApp` in Pure Java
        // ====================================================================
        // Stock `libnative-lib.so` derives its AES-128-CBC key from the APK's X.509 signing
        // certificate (`9ff349c0...` -> key `ST00ZGt3UGlPdVJP`, IV `K9mX2qP7vL4nR8sT`, both
        // confirmed in this build's native decoder). Re-signing the APK causes native `MyApp`
        // to derive the wrong key and break every encrypted endpoint.
        //
        // Replacing `DataHelper.MyApp` in pure Java preserves exact decryption on re-signed
        // APKs while gracefully returning `new byte[0]` on any failure (matching the native
        // contract), and completely eliminates `System.loadLibrary("native-lib")`.
        run {
            val dataHelperClass = DataHelperClinitFingerprint.classDef

            // Remove `System.loadLibrary("native-lib")` from `DataHelper.<clinit>()V`.
            DataHelperClinitFingerprint.method.replaceWithCleanBody(
                owner = dataHelperClass,
                registerCount = 1,
                smaliBody = "return-void",
            )

            // Convert `public static native byte[] MyApp(Context, String)` into pure-Java bytecode.
            val nativeMyApp = dataHelperClass.methods.firstOrNull { method ->
                method.name == "MyApp" &&
                    method.returnType == "[B" &&
                    method.parameterTypes.size == 2 &&
                    method.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    method.parameterTypes[1].toString() == "Ljava/lang/String;"
            } ?: throw PatchException("Could not find DataHelper.MyApp(Context, String)[B")

            val javaMyApp = nativeMyApp.replaceWithCleanBody(
                owner = dataHelperClass,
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
                    :rev_loop
                    if-ge v2, v3, :rev_done
                    aget-byte v4, v0, v2
                    aget-byte v5, v0, v3
                    aput-byte v5, v0, v2
                    aput-byte v4, v0, v3
                    add-int/lit8 v2, v2, 0x1
                    add-int/lit8 v3, v3, -0x1
                    goto :rev_loop
                    :rev_done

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

                    const-string v2, "K9mX2qP7vL4nR8sT"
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

            // Match native `libnative-lib.so` contract: any decode/padding failure returns `new byte[0]`
            // without throwing, allowing the caller to fall through seamlessly to the dex AES path.
            val impl = javaMyApp.implementation!!
            val emptyOutIdx = impl.instructions.size - 3
            check(impl.instructions[emptyOutIdx].opcode == Opcode.CONST_4) {
                "Unexpected DataHelper.MyApp fallback label index ($emptyOutIdx)."
            }
            impl.addCatch(
                "Ljava/lang/Throwable;",
                impl.newLabelForIndex(0),
                impl.newLabelForIndex(emptyOutIdx),
                impl.newLabelForIndex(emptyOutIdx),
            )
        }

        // ====================================================================
        // 2. Complete Ad, Popunder, Banner Card & Support Gate Removal
        // ====================================================================

        // Resolve both sc.d methods before mutating the class.
        val vcbClass = ParseAppConfigFingerprint.classDef
        val parseConfig = ParseAppConfigFingerprint.method
        val launchExternalAd = LaunchExternalAdFingerprint.method

        // 2a. Sanitize parsed app configuration before sc.d.w returns.
        //   - Clear support ad, tutorial and event banner values.
        //   - Force `tv_external_ad_enabled = false`, `external_ad_enabled = false`,
        //     `external_ad_url = ""` in both the parsed config and SharedPreferences.
        run {
            val returnIdx = parseConfig.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIdx < 0) throw PatchException("Could not find return-object in sc.d.w")
            val retReg = (parseConfig.instructions[returnIdx] as OneRegisterInstruction).registerA
            check(retReg == 0) { "Expected mc.a return register v0 in sc.d.w, got v$retReg" }

            val sanitizeSmali = buildString {
                appendLine("""
                    const-string v1, "eventBanner"
                    const-string v2, ""
                    invoke-virtual {v0, v1, v2}, Lmc/a;->r(Ljava/lang/String;Ljava/lang/String;)V
                    const-string v1, "eventBannerAction"
                    invoke-virtual {v0, v1, v2}, Lmc/a;->r(Ljava/lang/String;Ljava/lang/String;)V
                    const-string v1, "supportAd"
                    invoke-virtual {v0, v1, v2}, Lmc/a;->r(Ljava/lang/String;Ljava/lang/String;)V
                    const-string v1, "supportAdTutorial"
                    invoke-virtual {v0, v1, v2}, Lmc/a;->r(Ljava/lang/String;Ljava/lang/String;)V
                    sget-object v1, Lcom/livxow/tv/app/App;->P:Lcom/livxow/tv/app/App;
                    iput-object v2, v1, Lcom/livxow/tv/app/App;->M:Ljava/lang/String;
                    invoke-static {v1}, Lsc/d;->k(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object v3
                    invoke-interface {v3}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v3
                    const/4 v4, 0x0
                    const-string v5, "tv_external_ad_enabled"
                    invoke-interface {v3, v5, v4}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    const-string v5, "external_ad_enabled"
                    invoke-interface {v3, v5, v4}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    const-string v5, "external_ad_url"
                    invoke-interface {v3, v5, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
                    invoke-interface {v3}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                """.trimIndent())
                if (hidePromoMarquee == true) appendLine("""
                    const/4 v3, 0x0
                    iput-object v3, v1, Lcom/livxow/tv/app/App;->H:Ljava/lang/String;
                    iput-object v2, v1, Lcom/livxow/tv/app/App;->I:Ljava/lang/String;
                    const-string v3, "message"
                    invoke-virtual {v0, v3, v2}, Lmc/a;->r(Ljava/lang/String;Ljava/lang/String;)V
                    const-string v3, "messageActionUrl"
                    invoke-virtual {v0, v3, v2}, Lmc/a;->r(Ljava/lang/String;Ljava/lang/String;)V
                """.trimIndent())
            }
            parseConfig.addInstructions(returnIdx, sanitizeSmali)
        }

        // 2b. Disable automatic external ad redirects (sc.d.B).
        launchExternalAd.replaceWithCleanBody(
            owner = vcbClass,
            registerCount = 18,
            smaliBody = "return-void",
        )

        // 2c. Disable `adpro*` banner cards (`ec.b.i()Z` -> `false`), preventing the injected
        // banner WebViews from loading.
        val matchAdapterClass = MatchAdapterBannerEnabledFingerprint.classDef
        MatchAdapterBannerEnabledFingerprint.method.replaceWithCleanBody(
            owner = matchAdapterClass,
            registerCount = 3,
            smaliBody = """
                const/4 v0, 0x0
                return v0
            """,
        )

        // 2d. Bypass the `SupportActivity` sponsor gate in `hc.l.U(...)` so streams open
        // directly in `PlayerActivity` or `FloatingPlayer`. The gate entry is the single
        // `if-eqz adEnabled, :cond_fa` that guards ALL ad logic; jumping to its own target
        // walks straight into the normal launch path.
        run {
            val openPlayer = OpenPlayerOrSupportGateFingerprint.method
            val gateIdx = 69
            check(openPlayer.instructions.size == 134 &&
                openPlayer.instructions[gateIdx].opcode == Opcode.IF_EQZ &&
                (openPlayer.instructions[gateIdx] as BuilderOffsetInstruction).target.location.index == 124) {
                "Unexpected SupportActivity gate shape in hc.l.U"
            }
            val impl = openPlayer.implementation!!
            openPlayer.replaceInstruction(
                gateIdx,
                BuilderInstruction30t(Opcode.GOTO_32, impl.newLabelForIndex(124)),
            )
        }

        // ====================================================================
        // 3. MainActivity: Startup Telegram Dialog & Push Prompt
        // ====================================================================
        run {
            val mainOnCreate = MainActivityOnCreateFingerprint.method
            val matches = MainActivityOnCreateFingerprint.instructionMatches
            val postNotifIfLtIdx = matches[0].index
            val tgHideConstIdx = matches[2].index
            val tgBranchIdx = matches[3].index
            val insns = mainOnCreate.instructions

            // 3a. Always suppress the startup "Join Telegram" modal (`dialog_telegram`).
            // The gate sits right after the `"tg_hide"` read: `if-eqz v0, :show_dialog`
            // followed by `goto/16 :skip`. Turning the branch into an unconditional jump to
            // the SAME skip target the stock goto uses leaves the dialog unreachable.
            check(tgBranchIdx == tgHideConstIdx + 3 &&
                insns[tgBranchIdx].opcode == Opcode.IF_EQZ &&
                insns[tgBranchIdx + 1].opcode == Opcode.GOTO_16) {
                "Unexpected startup Telegram dialog gate in MainActivity.onCreate"
            }
            val tgSkipTarget = (insns[tgBranchIdx + 1] as BuilderOffsetInstruction).target
            mainOnCreate.replaceInstruction(
                tgBranchIdx,
                BuilderInstruction30t(Opcode.GOTO_32, tgSkipTarget),
            )

            // 3b. Skip Android 13+ `POST_NOTIFICATIONS` runtime permission prompt.
            if (removePushNotifications == true) {
                check(insns[postNotifIfLtIdx].opcode == Opcode.IF_LT)
                val postNotifTarget = (insns[postNotifIfLtIdx] as BuilderOffsetInstruction).target
                mainOnCreate.replaceInstruction(
                    postNotifIfLtIdx,
                    BuilderInstruction30t(Opcode.GOTO_32, postNotifTarget),
                )
            }
        }

        // 3c. Promo announcement marquee (`hidePromoMarquee`): collapse the `message_card` bar
        // right after its null guard on the Events home setup (`jc.j.w`) and the Player screen
        // inflate (`PlayerActivity.onCreate`), before the marquee TextView is ever bound.
        if (hidePromoMarquee == true) {
            val eventsSetup = EventsFragmentSetupFingerprint.method
            val evInsns = eventsSetup.instructions
            val evMsgIdx = evInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.SGET &&
                    ((insn as ReferenceInstruction).reference as? FieldReference)?.name == "message_card"
            }
            if (evMsgIdx < 0) throw PatchException("Could not find message_card read in jc.j.w")
            check(evInsns[evMsgIdx + 1].opcode == Opcode.INVOKE_STATIC)
            check(evInsns[evMsgIdx + 2].opcode == Opcode.MOVE_RESULT_OBJECT)
            val evIfIdx = (evMsgIdx + 1 until (evMsgIdx + 7).coerceAtMost(evInsns.size))
                .firstOrNull { evInsns[it].opcode == Opcode.IF_EQZ }
                ?: throw PatchException("Could not find message_card null guard in jc.j.w")
            eventsSetup.addInstructions(evIfIdx + 1, """
                const/16 p1, 0x8
                invoke-virtual {p2, p1}, Landroid/view/View;->setVisibility(I)V
            """.trimIndent())

            val playerSetup = PlayerActivityOnCreateFingerprint.method
            val plInsns = playerSetup.instructions
            val plMsgIdx = plInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.SGET &&
                    ((insn as ReferenceInstruction).reference as? FieldReference)?.name == "message_card"
            }
            if (plMsgIdx < 0) throw PatchException("Could not find message_card read in PlayerActivity.onCreate")
            check(plInsns[plMsgIdx + 1].opcode == Opcode.INVOKE_STATIC)
            check(plInsns[plMsgIdx + 2].opcode == Opcode.MOVE_RESULT_OBJECT)
            val plIfIdx = (plMsgIdx + 1 until (plMsgIdx + 7).coerceAtMost(plInsns.size))
                .firstOrNull { plInsns[it].opcode == Opcode.IF_EQZ }
                ?: throw PatchException("Could not find message_card null guard in PlayerActivity.onCreate")
            playerSetup.addInstructions(plIfIdx + 1, """
                const/16 v2, 0x8
                invoke-virtual {v11, v2}, Landroid/view/View;->setVisibility(I)V
            """.trimIndent())
        }

        // Pre-resolve multi-method class fingerprints before mutating any of their classes.
        val splashOnCreate = SplashOnCreateFingerprint.method
        val splashPostNotifIfLtIdx = SplashOnCreateFingerprint.instructionMatches
            .first { splashOnCreate.instructions[it.index].opcode == Opcode.IF_LT }.index
        val splashUpdate = SplashUpdateCheckFingerprint.method
        val splashCmpIdx = SplashUpdateCheckFingerprint.instructionMatches[0].index

        val playerExit = PlayerActivityExitUpdateCheckFingerprint.method
        val playerCmpIdx = PlayerActivityExitUpdateCheckFingerprint.instructionMatches[0].index

        // ====================================================================
        // 4. Push Notification & Permission-Prompt Removal (`removePushNotifications`)
        // ====================================================================
        if (removePushNotifications == true) {
            val pushServiceClass = PushServiceMessageReceivedFingerprint.classDef
            val pushMsg = PushServiceMessageReceivedFingerprint.method
            val pushToken = PushServiceNewTokenFingerprint.method
            pushMsg.replaceWithCleanBody(
                owner = pushServiceClass,
                registerCount = 13,
                smaliBody = "return-void",
            )
            pushToken.replaceWithCleanBody(
                owner = pushServiceClass,
                registerCount = 6,
                smaliBody = "return-void",
            )

            // Skip `POST_NOTIFICATIONS` permission prompt in `SplashActivity.onCreate` and `TvActivity.onCreate`.
            val splashSkipTarget = (splashOnCreate.instructions[splashPostNotifIfLtIdx] as BuilderOffsetInstruction).target
            splashOnCreate.replaceInstruction(
                splashPostNotifIfLtIdx,
                BuilderInstruction30t(Opcode.GOTO_32, splashSkipTarget),
            )

            val tvOnCreate = TvActivityOnCreateFingerprint.method
            val tvIfLtIdx = TvActivityOnCreateFingerprint.instructionMatches
                .first { tvOnCreate.instructions[it.index].opcode == Opcode.IF_LT }.index
            val tvSkipTarget = (tvOnCreate.instructions[tvIfLtIdx] as BuilderOffsetInstruction).target
            tvOnCreate.replaceInstruction(tvIfLtIdx, BuilderInstruction30t(Opcode.GOTO_32, tvSkipTarget))
        }

        // ====================================================================
        // 5. Update & Force-Update Lockout Bypass (`bypassUpdateGate`)
        // ====================================================================
        if (bypassUpdateGate == true) {
            // `SplashActivity.z()V`: always jump to `MainActivity` / `TvActivity` launch.
            check(splashUpdate.instructions[splashCmpIdx].opcode == Opcode.IF_LE)
            val splashProceedTarget = (splashUpdate.instructions[splashCmpIdx] as BuilderOffsetInstruction).target
            splashUpdate.replaceInstruction(
                splashCmpIdx,
                BuilderInstruction30t(Opcode.GOTO_32, splashProceedTarget),
            )

            // `PlayerActivity.v()V`: always jump to `MainActivity` on deeplink exit instead of
            // the update dialog.
            check(playerExit.instructions[playerCmpIdx].opcode == Opcode.IF_LE)
            val playerProceedTarget = (playerExit.instructions[playerCmpIdx] as BuilderOffsetInstruction).target
            playerExit.replaceInstruction(
                playerCmpIdx,
                BuilderInstruction30t(Opcode.GOTO_32, playerProceedTarget),
            )
        }

        // ====================================================================
        // 6. Root, Anti-Frida / Sniffer & MITM Proxy Lockout Bypass (`bypassEnvironmentChecks`)
        // ====================================================================
        if (bypassEnvironmentChecks == true) {
            // 6a. Bypass RootBeer + shell `su`/`magisk` checks in `ca.b.j(...)` by jumping
            // straight to the non-root request dispatch. The root decision converges on the
            // `if-eqz v9, :non_root` immediately before the root lockout dialog
            // (`new-instance Lh/f;`); forcing that jump makes the dialog unreachable.
            val rootWrapper = RootCheckRequestWrapperFingerprint.method
            val dialogIdx = rootWrapper.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.NEW_INSTANCE &&
                    ((insn as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.TypeReference)
                        .type == "Lh/f;"
            }
            if (dialogIdx < 1) throw PatchException("Could not find root lockout dialog in ca.b.j")
            val rootBranchIdx = dialogIdx - 1
            check(rootWrapper.instructions[rootBranchIdx].opcode == Opcode.IF_EQZ) {
                "Unexpected root gate in ca.b.j"
            }
            val nonRootTarget = (rootWrapper.instructions[rootBranchIdx] as BuilderOffsetInstruction).target
            rootWrapper.replaceInstruction(
                rootBranchIdx,
                BuilderInstruction30t(Opcode.GOTO_32, nonRootTarget),
            )

            // 6b–6c. Resolve both oc.b methods before mutating `snifferClass`, then replace
            // `<clinit>` (keeping `oc.b.a = true` and `oc.b.b = true`) and `a(h.j)`.
            val snifferClass = SnifferDetectorClinitFingerprint.classDef
            val snifferClinit = SnifferDetectorClinitFingerprint.method
            val snifferScan = SnifferDetectorScanFingerprint.method

            snifferClinit.replaceWithCleanBody(
                owner = snifferClass,
                registerCount = 1,
                smaliBody = """
                    const/4 v0, 0x0
                    new-array v0, v0, [Ljava/lang/String;
                    sput-object v0, Loc/b;->c:[Ljava/lang/String;
                    const/4 v0, 0x1
                    sput-boolean v0, Loc/b;->a:Z
                    sput-boolean v0, Loc/b;->b:Z
                    return-void
                """,
            )

            snifferScan.replaceWithCleanBody(
                owner = snifferClass,
                registerCount = 6,
                smaliBody = """
                    sget-object v0, Lcom/livxow/tv/app/App;->P:Lcom/livxow/tv/app/App;
                    const/4 v1, 0x0
                    iput-object v1, v0, Lcom/livxow/tv/app/App;->K:Ljava/lang/String;
                    return-void
                """,
            )
            val playerSnifferClass = PlayerSnifferGateFingerprint.classDef
            PlayerSnifferGateFingerprint.method.replaceWithCleanBody(
                owner = playerSnifferClass,
                registerCount = 6,
                smaliBody = """
                    const/4 v0, 0x0
                    return v0
                """,
            )

            // 6d. Strip SubjectDN proxy-certificate inspection from `nc.b.checkClientTrusted` &
            // `checkServerTrusted`, delegating straight to the platform `X509TrustManager` (`this.a`).
            val checkClient = TrustManagerCheckClientFingerprint.method
            val checkServer = TrustManagerCheckServerFingerprint.method
            listOf(checkClient, checkServer).forEach { tmMethod ->
                val delegateIdx = tmMethod.instructions.indexOfFirst { insn ->
                    insn.opcode == Opcode.IGET_OBJECT &&
                        ((insn as ReferenceInstruction).reference as FieldReference).type ==
                        "Ljavax/net/ssl/X509TrustManager;"
                }
                if (delegateIdx < 0) throw PatchException("Could not find X509TrustManager delegate in ${tmMethod.name}")
                if (delegateIdx > 0) {
                    tmMethod.removeInstructions(0, delegateIdx)
                }
            }

            // 6e. Neutralize external-files-dir wipe (`s5.d.H`) and the
            // `"cHJvX2lzX3Bybw=="` permanent lockout inside `SplashActivity`'s `app.txt`
            // callback (`androidx.fragment.app.d.c`).
            val callbackMethod = SplashCallbackErrorTrapFingerprint.method
            val cbMatches = SplashCallbackErrorTrapFingerprint.instructionMatches
            val wipeCallIdx = cbMatches[1].index
            val proxyLockBranchIdx = cbMatches[3].index
            callbackMethod.replaceInstruction(proxyLockBranchIdx, BuilderInstruction10x(Opcode.NOP))
            callbackMethod.replaceInstruction(wipeCallIdx, BuilderInstruction10x(Opcode.NOP))
        }

        addOptionMarker(LIVXOW_DATA_HELPER_CLASS, optionMarkerToAdd)
    }
}
