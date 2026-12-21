package app.template.patches.ak47

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_AK47
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

@Suppress("unused")
val removeAdsAndRestrictionsPatch = bytecodePatch(
    name = "Remove ads & restrictions",
    description = "Reduces ads and promo popups and offers optional restriction and debloat controls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AK47)

    dependsOn(manifestAndNativeDebloatPatch)

    // Surface all user-configurable options on this single AK47 patch.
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
        check(packageMetadata.packageName == "app.aksports.live" && packageMetadata.versionName == "1.7" && packageMetadata.versionCode == "8")
        val optionMarker = "ginAk47Options" + listOf(hidePromoMarquee, removePushNotifications, bypassUpdateGate, bypassEnvironmentChecks, stripNativeAndTelemetryBloat).joinToString("") { if (it == true) "1" else "0" }
        // Positive-evidence idempotency: the marker method only exists if this patch added it.
        // (The shared `apkAlreadyPatched` helper keys off a removed `native-lib` load and would
        // misfire on stock `c6/d`, which never had one — the exact trap documented in Idempotency.kt.)
        val c6dClass = ParseAppConfigFingerprint.classDef
        val existingMarkers = c6dClass.methods.filter { it.name.startsWith("ginAk47Options") }.map { it.name }.toList()
        if (existingMarkers.isNotEmpty()) {
            check(existingMarkers == listOf(optionMarker)) { "Existing ads patch has different or incomplete options; patch the stock APK instead." }
            return@execute
        }

        // ====================================================================
        // 1. Native Signature-Locked Decryption (`Dash.dashStr` -> pure Java)
        // ====================================================================
        // `uc/n.l` decrypts events (Tier-1) through the native `Dash.dashStr`:
        // TracerPid/frida/ports/maps scans, then the PackageManager cert SHA-256 must
        // equal the embedded stock hash, then AES-128-CBC with a key derived from the
        // signing cert. A re-signed APK fails the cert check, native returns null, and
        // the Java Tier-2 fallback (`x8/e.c`, fixed key/IV) cannot decrypt Tier-1
        // payloads — the Events tab stays empty server text and all.
        //
        // Port the decrypt to pure Java with the STOCK signer's derived constants
        // (any failure returns null, matching the native contract that `uc/n.l` relies
        // on for its Tier-2 fallback), and drop the `System.loadLibrary` so the
        // optional native-strip cannot break class init. Derivation of the baked key
        // from the stock CERT.RSA (X.509 DER), solved against the live events payload:
        //   key = base64(swapPairs(reverse(base64(SHA-256(der)))))[0..16]
        //   iv  = "dz00QVhsNmZZU0Fw"   (fixed, from libnative-lib.so .rodata)
        run {
            val dashClass = DashClinitFingerprint.classDef
            val dashClinit = DashClinitFingerprint.method
            dashClinit.replaceWithCleanBody(
                owner = dashClass,
                registerCount = dashClinit.implementation!!.registerCount,
                smaliBody = "return-void",
            )

            val javaDashStr = DashDecryptFingerprint.method.replaceWithCleanBody(
                owner = dashClass,
                registerCount = 8,
                clearFlags = AccessFlags.NATIVE.value,
                smaliBody = dashStrSmali(),
            )
            // Any failure anywhere in the port returns null, exactly like the native
            // decoder (`uc/n.l` wraps the call in try/catch -> "" -> Tier-2 fallback).
            run {
                val impl = javaDashStr.implementation!!
                val failIdx = impl.instructions.size - 2
                check(impl.instructions[failIdx].opcode == Opcode.CONST_4) {
                    "Unexpected dashStr fallback label index ($failIdx)."
                }
                impl.addCatch(
                    "Ljava/lang/Throwable;",
                    impl.newLabelForIndex(0),
                    impl.newLabelForIndex(failIdx),
                    impl.newLabelForIndex(failIdx),
                )
            }
        }

        // ====================================================================
        // 2. Complete Ad, Popunder, Banner Server & Watermark Removal
        // ====================================================================

        // Resolve both methods before mutating their classes.
        val vcbClass = ParseAppConfigFingerprint.classDef
        val parseConfig = ParseAppConfigFingerprint.method
        val launchExternalAd = LaunchExternalAdFingerprint.method

        // 2a. Sanitize parsed app configuration before c6/d.s returns.
        //   - Clear `banner_ad` / `banner_ad_action` / `supportAd` on the returned `w5/a` POJO.
        //   - Force `tv_external_ad_enabled = false`, `external_ad_enabled = false`,
        //     `external_ad_url = ""`, `external_ad_url2 = ""` in prefs.
        //   - Optionally clear the announcement text (`message`) and action (`message_url`).
        run {
            val returnIdx = parseConfig.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIdx < 0) throw PatchException("Could not find return-object in c6/d.s")
            val retReg = (parseConfig.instructions[returnIdx] as OneRegisterInstruction).registerA
            check(retReg == 0) { "Expected w5/a return register v0 in c6/d.s, got v$retReg" }

            val sanitizeSmali = buildString {
                appendLine("""
                    const-string v1, "banner_ad"
                    const-string v2, ""
                    iput-object v2, v0, Lw5/a;->i:Ljava/lang/String;
                    const-string v1, "banner_ad_action"
                    iput-object v2, v0, Lw5/a;->j:Ljava/lang/String;
                    const-string v1, "supportAd"
                    iput-object v2, v0, Lw5/a;->n:Ljava/lang/String;
                    sget-object v1, Lapp/aksports/live/app/ProApplication;->q:Lapp/aksports/live/app/ProApplication;
                    invoke-static {v1}, Lc6/d;->h(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object v4
                    invoke-interface {v4}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    const/4 v3, 0x0
                    const-string v5, "tv_external_ad_enabled"
                    invoke-interface {v4, v5, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    const-string v5, "external_ad_enabled"
                    invoke-interface {v4, v5, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    const-string v5, "external_ad_url"
                    invoke-interface {v4, v5, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
                    const-string v5, "external_ad_url2"
                    invoke-interface {v4, v5, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
                    invoke-interface {v4}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                """.trimIndent())
                if (hidePromoMarquee == true) appendLine("""
                    const-string v1, "message"
                    iput-object v2, v0, Lw5/a;->e:Ljava/lang/String;
                    const-string v1, "message_url"
                    iput-object v2, v0, Lw5/a;->f:Ljava/lang/String;
                """.trimIndent())
            }
            parseConfig.addInstructions(returnIdx, sanitizeSmali)
        }

        // 2b. Disable automatic external ad redirects (`SupportActivity.A()Z` -> `false`).
        launchExternalAd.replaceWithCleanBody(
            owner = LaunchExternalAdFingerprint.classDef,
            registerCount = launchExternalAd.implementation!!.registerCount,
            smaliBody = """
                const/4 v0, 0x0
                return v0
            """,
        )

        // 2c. Disable feed `\"adpro*\"` banner cards (`p5/i.g()Z` -> `false`).
        val matchAdapterClass = MatchAdapterBannerEnabledFingerprint.classDef
        MatchAdapterBannerEnabledFingerprint.method.replaceWithCleanBody(
            owner = matchAdapterClass,
            registerCount = MatchAdapterBannerEnabledFingerprint.method.implementation!!.registerCount,
            smaliBody = """
                const/4 v0, 0x0
                return v0
            """,
        )

        // 2d. Bypass the `SupportActivity` sponsor countdown gate:
        //   - `SupportActivity.G()V`: zero the initial `Handler.postDelayed` delay so the
        //     sponsor-done runnable fires immediately.
        //   - `SupportActivity.<clinit>`: zero `R` (the fixed 12-second deadline used by the
        //     runnable's reschedule loop `max(0, N - elapsed)`), so the loop exits at once.
        run {
            val sponsorGate = SponsorDelayFingerprint.method
            val gateInsns = sponsorGate.instructions
            val toMillisIdx = gateInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    (insn as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/util/concurrent/TimeUnit;->toMillis(J)J"
            }
            check(toMillisIdx >= 0) { "Could not find TimeUnit.toMillis in SupportActivity.G" }
            val moveIdx = (toMillisIdx + 1 until gateInsns.size).firstOrNull {
                gateInsns[it].opcode == Opcode.MOVE_RESULT_WIDE
            } ?: throw PatchException("Could not find move-result-wide after toMillis in SupportActivity.G")
            check(moveIdx - toMillisIdx <= 2) { "Unexpected gap between toMillis and move-result-wide in SupportActivity.G" }
            val delayReg = (gateInsns[moveIdx] as OneRegisterInstruction).registerA
            sponsorGate.addInstructions(
                moveIdx + 1,
                """
                    const-wide/16 v$delayReg, 0x0
                """.trimIndent(),
            )

            val clinit = SponsorDelayFingerprint.classDef.methods.firstOrNull { it.name == "<clinit>" }
                ?: throw PatchException("SupportActivity.<clinit> not found")
            val clinitInsns = clinit.instructions
            val sputRIdx = clinitInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.SPUT_WIDE &&
                    (insn as? ReferenceInstruction)?.reference?.let {
                        (it as FieldReference).name == "R" && it.definingClass == "Lapp/aksports/live/activities/SupportActivity;"
                    } == true
            }
            check(sputRIdx >= 0) { "Could not find SupportActivity.R sput in <clinit>" }
            var constIdx = sputRIdx - 1
            while (constIdx >= 0 && clinitInsns[constIdx].opcode != Opcode.CONST_WIDE_16) constIdx--
            check(constIdx >= 0 && sputRIdx - constIdx <= 8) { "Could not find the 12-second const feeding SupportActivity.R" }
            val constReg = (clinitInsns[constIdx] as OneRegisterInstruction).registerA
            clinit.replaceInstruction(
                constIdx,
                BuilderInstruction21s(Opcode.CONST_WIDE_16, constReg, 0),
            )
        }

        // ====================================================================
        // 3. MainActivity: Anti-Tamper & Push Prompt
        // ====================================================================
        run {
            val mainOnCreate = MainActivityOnCreateFingerprint.method
            val insns = mainOnCreate.instructions

            // 3a. Skip the Android 13+ POST_NOTIFICATIONS permission prompt: turn the SDK
            // `if-lt` in front of the permission string into an unconditional jump to its
            // (skip) target.
            val postIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as ReferenceInstruction).reference as StringReference).string ==
                    "android.permission.POST_NOTIFICATIONS"
            }
            check(postIdx > 0) { "POST_NOTIFICATIONS string not found in MainActivity.onCreate" }
            var ifLtIdx = postIdx - 1
            while (ifLtIdx >= 0 && insns[ifLtIdx].opcode != Opcode.IF_LT) ifLtIdx--
            check(ifLtIdx >= 0 && postIdx - ifLtIdx <= 4) { "if-lt before POST_NOTIFICATIONS not found in MainActivity.onCreate" }
            val postSkipTarget = (insns[ifLtIdx] as BuilderOffsetInstruction).target
            mainOnCreate.replaceInstruction(
                ifLtIdx,
                BuilderInstruction30t(Opcode.GOTO_32, postSkipTarget),
            )

            // 3b. Anti-tamper crash-bomb gate: the `is_tv` `if-eqz` is immediately followed by
            // `goto/16`; NOP-ing the branch makes that goto unconditional and skips the whole
            // check block (mirrors the proven CricZ/LivXow surgery).
            val isTvIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as ReferenceInstruction).reference as StringReference).string == "is_tv"
            }
            check(isTvIdx >= 0) { "is_tv string not found in MainActivity.onCreate" }
            var ifEqzIdx = isTvIdx + 1
            while (ifEqzIdx < insns.size && insns[ifEqzIdx].opcode != Opcode.IF_EQZ) ifEqzIdx++
            check(ifEqzIdx < insns.size && ifEqzIdx - isTvIdx <= 5) { "if-eqz after is_tv not found in MainActivity.onCreate" }
            check(ifEqzIdx + 1 < insns.size && insns[ifEqzIdx + 1].opcode == Opcode.GOTO_16) {
                "Expected goto/16 after the is_tv if-eqz in MainActivity.onCreate"
            }
            mainOnCreate.replaceInstruction(ifEqzIdx, BuilderInstruction10x(Opcode.NOP))

            // (No startup Telegram dialog exists in AK47's MainActivity — the `tg_hide` /
            // `dialog_telegram` markers live only in Support/Push/config code — so the
            // CricZ telegram-modal skip has no anchor here and is intentionally omitted.)
        }

        // ====================================================================
        // 4. Promo Announcement Marquee Bar (`hidePromoMarquee`)
        // ====================================================================
        if (hidePromoMarquee == true) {
            // Collapse the promo card (`message_card` -> MaterialCardView) at both binder sites.
            // The ids are code-declared (no layout XML references them under AndResGuard's flat
            // res/ paths), so visibility is forced to GONE right after each null-check instead.
            collapseMessageCard(
                method = PlayerOnCreateFingerprint.method,
                cardRegAfterCast = 12,
                scratchReg = 6,
                useMove = false,
            )
            collapseMessageCard(
                method = HomeFeedOnCreateViewFingerprint.method,
                cardRegAfterCast = 16,
                scratchReg = 1,
                useMove = true,
            )
        }

        // ====================================================================
        // 5. Push Notification & Permission-Prompt Removal (`removePushNotifications`)
        // ====================================================================
        if (removePushNotifications == true) {
            val pushClass = PushServiceMessageReceivedFingerprint.classDef
            PushServiceMessageReceivedFingerprint.method.replaceWithCleanBody(
                owner = pushClass,
                registerCount = PushServiceMessageReceivedFingerprint.method.implementation!!.registerCount,
                smaliBody = "return-void",
            )
            PushServiceNewTokenFingerprint.method.replaceWithCleanBody(
                owner = pushClass,
                registerCount = PushServiceNewTokenFingerprint.method.implementation!!.registerCount,
                smaliBody = "return-void",
            )

            // Skip the Splash Android 13+ POST_NOTIFICATIONS prompt (same surgery as 3a).
            val splashOnCreate = SplashOnCreateFingerprint.method
            val splashInsns = splashOnCreate.instructions
            val splashPostIdx = splashInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as ReferenceInstruction).reference as StringReference).string ==
                    "android.permission.POST_NOTIFICATIONS"
            }
            check(splashPostIdx > 0) { "POST_NOTIFICATIONS string not found in SplashActivity.onCreate" }
            var splashIfLtIdx = splashPostIdx - 1
            while (splashIfLtIdx >= 0 && splashInsns[splashIfLtIdx].opcode != Opcode.IF_LT) splashIfLtIdx--
            check(splashIfLtIdx >= 0 && splashPostIdx - splashIfLtIdx <= 4) { "if-lt before POST_NOTIFICATIONS not found in SplashActivity.onCreate" }
            val splashSkipTarget = (splashInsns[splashIfLtIdx] as BuilderOffsetInstruction).target
            splashOnCreate.replaceInstruction(
                splashIfLtIdx,
                BuilderInstruction30t(Opcode.GOTO_32, splashSkipTarget),
            )

            // Kill the startup "Join Our Telegram" dialog: `t5/k.a` is the single
            // show path (MainActivity calls it twice, o5/d once), so a no-op here
            // removes the nag everywhere while SupportActivity's own telegram
            // link keeps working.
            TelegramDialogFingerprint.method.replaceWithCleanBody(
                owner = TelegramDialogFingerprint.classDef,
                registerCount = TelegramDialogFingerprint.method.implementation!!.registerCount,
                smaliBody = "return-void",
            )
        }

        // ====================================================================
        // 6. Update & Force-Update Lockout Bypass (`bypassUpdateGate`)
        // ====================================================================
        if (bypassUpdateGate == true) {
            // `SplashActivity.A()V`: `if-le serverVersion, localVersion -> proceed`; turn it into
            // an unconditional jump so a newer server version can never divert startup to the
            // update flow.
            val splashUpdate = SplashUpdateGateFingerprint.method
            val splashCmpIdx = findCompareAfterConfigVersion(splashUpdate)
            val splashProceedTarget = (splashUpdate.instructions[splashCmpIdx] as BuilderOffsetInstruction).target
            splashUpdate.replaceInstruction(
                splashCmpIdx,
                BuilderInstruction30t(Opcode.GOTO_32, splashProceedTarget),
            )

            // `PlayerActivity.w()V`: same compare on deeplink exit; always jump past the
            // update-overlay branch.
            val playerExit = PlayerExitUpdateCheckFingerprint.method
            val playerCmpIdx = findCompareAfterConfigVersion(playerExit)
            val playerProceedTarget = (playerExit.instructions[playerCmpIdx] as BuilderOffsetInstruction).target
            playerExit.replaceInstruction(
                playerCmpIdx,
                BuilderInstruction30t(Opcode.GOTO_32, playerProceedTarget),
            )
        }

        // ====================================================================
        // 7. Root, Sniffer & MITM Proxy Lockout Bypass (`bypassEnvironmentChecks`)
        // ====================================================================
        if (bypassEnvironmentChecks == true) {
            // 7a. `x8/e.g(...)`: the request wrapper runs RootBeer (`a7.e.f()`) and, on a hit,
            // falls through to the lockout action `x8/e.A(Context)`. `if-eqz p4, :cond_20`
            // jumps to the real dispatch when clean — replacing it with an unconditional goto
            // makes every request take the dispatch path, root or not.
            val rootGate = RootMitmGateFingerprint.method
            val rootInsns = rootGate.instructions
            val rootCallIdx = rootInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    (insn as? ReferenceInstruction)?.reference?.toString() == "La7/e;->f()Z"
            }
            check(rootCallIdx >= 0) { "a7.e.f() call not found in x8/e.g" }
            var rootBranchIdx = rootCallIdx + 1
            while (rootBranchIdx < rootInsns.size &&
                rootInsns[rootBranchIdx].opcode != Opcode.IF_EQZ &&
                rootInsns[rootBranchIdx].opcode != Opcode.IF_NEZ
            ) rootBranchIdx++
            check(rootBranchIdx < rootInsns.size && rootBranchIdx - rootCallIdx <= 3) {
                "Root branch after a7.e.f() not found in x8/e.g"
            }
            val rootProceedTarget = (rootInsns[rootBranchIdx] as BuilderOffsetInstruction).target
            rootGate.replaceInstruction(
                rootBranchIdx,
                BuilderInstruction30t(Opcode.GOTO_32, rootProceedTarget),
            )

            // 7b. Kill the sniffer-package scan: `y5/b.a(h/k)V` walks a hardcoded 15-entry
            // decrypted signature list (`y5/b.c[]`) and stores the detected app label into
            // `ProApplication.n` — the playback lockout trigger (its only writer besides two
            // null-clears). Replacing the body with `return-void` means `n` is never set, so
            // every `n`-based gate downstream stays silent. The detection list itself cannot
            // simply be emptied: the loop bound is a literal `0xf`, which would AIOOBE.
            val snifferClass = SnifferScanFingerprint.classDef
            SnifferScanFingerprint.method.replaceWithCleanBody(
                owner = snifferClass,
                registerCount = SnifferScanFingerprint.method.implementation!!.registerCount,
                smaliBody = "return-void",
            )

            // 7c. Strip SubjectDN proxy-certificate inspection from `x5/b.checkClientTrusted` &
            // `checkServerTrusted`, delegating straight to the platform `X509TrustManager`
            // (`this.a`).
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

            // 7d. The `c6/c.g(String, boolean)` `app.txt` error callback still contains the
            // `"cHJvX2lzX3Bybw=="` permanent-lockout throw, but it only fires when the config
            // fetch itself fails (rare) and its state-machine shape differs from CricZ's
            // `androidx.fragment.app.e.c` — left intact for v1; revisit if a device trips it.
        }

        // ====================================================================
        // Idempotency marker: records the exact option set this run applied.
        // ====================================================================
        val marker = ImmutableMethod(
            c6dClass.type,
            optionMarker,
            emptyList(),
            "V",
            0x9,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(0),
        ).toMutable()
        marker.addInstructions(0, "return-void")
        check(c6dClass.methods.add(marker))
    }
}

/**
 * Finds the `if-le` comparing `w5/a.r` (server version) against the local version within the
 * first few instructions after the `iget` of `w5/a;->r:I`.
 */
private fun findCompareAfterConfigVersion(method: MutableMethod): Int {
    val insns = method.instructions
    val igetIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.IGET &&
            (insn as ReferenceInstruction).reference.let {
                (it as FieldReference).name == "r" && it.definingClass == "Lw5/a;"
            }
    }
    check(igetIdx >= 0) { "w5/a.r iget not found in ${method.name}" }
    var cmpIdx = igetIdx + 1
    while (cmpIdx < insns.size && insns[cmpIdx].opcode != Opcode.IF_LE) cmpIdx++
    check(cmpIdx < insns.size && cmpIdx - igetIdx <= 4) { "if-le after w5/a.r not found in ${method.name}" }
    return cmpIdx
}

/**
 * Forces the `message_card` MaterialCardView to `View.GONE` immediately after its null-check.
 *
 * @param cardRegAfterCast the register the MaterialCardView check-cast leaves the card in.
 * @param scratchReg a register that is dead at the insertion point (verified per call site).
 * @param useMove when the card lives in a register >= 16, move it into [scratchReg] first
 *   because non-range invokes can only address v0–v15.
 */
private fun collapseMessageCard(
    method: MutableMethod,
    cardRegAfterCast: Int,
    scratchReg: Int,
    useMove: Boolean,
) {
    val insns = method.instructions
    val sgetIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.SGET &&
            (insn as ReferenceInstruction).reference.let {
                (it as FieldReference).name == "message_card"
            }
    }
    check(sgetIdx >= 0) { "message_card sget not found in ${method.name}" }
    var castIdx = sgetIdx + 1
    while (castIdx < insns.size) {
        val insn = insns[castIdx]
        if (insn.opcode == Opcode.CHECK_CAST &&
            (insn as ReferenceInstruction).reference.toString() == "Lcom/google/android/material/card/MaterialCardView;"
        ) break
        castIdx++
    }
    check(castIdx < insns.size) { "MaterialCardView check-cast not found in ${method.name}" }
    val cardReg = (insns[castIdx] as OneRegisterInstruction).registerA
    check(cardReg == cardRegAfterCast) { "Unexpected message_card register v$cardReg in ${method.name}" }
    var ifEqzIdx = castIdx + 1
    while (ifEqzIdx < insns.size && insns[ifEqzIdx].opcode != Opcode.IF_EQZ) ifEqzIdx++
    check(ifEqzIdx < insns.size && ifEqzIdx - castIdx <= 3) { "if-eqz after check-cast not found in ${method.name}" }

    val body = if (useMove) {
        """
            move-object v$scratchReg, v$cardReg
            const/16 v${scratchReg - 1}, 0x8
            invoke-virtual {v$scratchReg, v${scratchReg - 1}}, Lcom/google/android/material/card/MaterialCardView;->setVisibility(I)V
        """.trimIndent()
    } else {
        """
            const/16 v$scratchReg, 0x8
            invoke-virtual {v$cardReg, v$scratchReg}, Lcom/google/android/material/card/MaterialCardView;->setVisibility(I)V
        """.trimIndent()
    }
    method.addInstructions(ifEqzIdx + 1, body)
}

/**
 * Pure-Java port of the native `Dash.dashStr` Tier-1 decryptor.
 *
 * Reproduces `libnative-lib.so` exactly for a STOCK-signed input. The native input
 * pipeline (traced from `0x15ea4` / `0x1609c`) is NOT a single base64 decode:
 *
 *   1. base64-decode the response body,
 *   2. pair-swap adjacent bytes of the decoded data,
 *   3. reverse the whole byte string,
 *   4. base64-decode the result again (the ciphertext),
 *   5. AES-128-CBC decrypt with the stock signer's derived key and the fixed IV.
 *
 * `registerCount = 8`: locals v0–v5, `p0` = v6 (Context), `p1` = v7 (payload).
 * Any failure returns null (the trailing `:fail` block the catch-all jumps to),
 * matching the native contract `uc/n.l` relies on for its Tier-2 fallback.
 */
private fun dashStrSmali(): String = """
    if-eqz p1, :fail
    const/4 v0, 0x0
    invoke-static {p1, v0}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
    move-result-object v0
    if-eqz v0, :fail
    const/4 v1, 0x0
    :swap
    add-int/lit8 v2, v1, 0x1
    array-length v3, v0
    if-ge v2, v3, :swap_done
    aget-byte v3, v0, v1
    aget-byte v4, v0, v2
    aput-byte v4, v0, v1
    aput-byte v3, v0, v2
    add-int/lit8 v1, v1, 0x2
    goto :swap
    :swap_done
    const/4 v1, 0x0
    array-length v2, v0
    add-int/lit8 v2, v2, -0x1
    :rev
    if-ge v1, v2, :rev_done
    aget-byte v3, v0, v1
    aget-byte v4, v0, v2
    aput-byte v4, v0, v1
    aput-byte v3, v0, v2
    add-int/lit8 v1, v1, 0x1
    add-int/lit8 v2, v2, -0x1
    goto :rev
    :rev_done
    new-instance v1, Ljava/lang/String;
    sget-object v2, Ljava/nio/charset/StandardCharsets;->ISO_8859_1:Ljava/nio/charset/Charset;
    invoke-direct {v1, v0, v2}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V
    const/4 v0, 0x0
    invoke-static {v1, v0}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
    move-result-object v0
    if-eqz v0, :fail
    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;
    const-string v2, "az1sUE8zNnNUVXpN"
    invoke-virtual {v2, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B
    move-result-object v2
    new-instance v3, Ljavax/crypto/spec/SecretKeySpec;
    const-string v4, "AES"
    invoke-direct {v3, v2, v4}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V
    const-string v2, "dz00QVhsNmZZU0Fw"
    invoke-virtual {v2, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B
    move-result-object v1
    new-instance v2, Ljavax/crypto/spec/IvParameterSpec;
    invoke-direct {v2, v1}, Ljavax/crypto/spec/IvParameterSpec;-><init>([B)V
    const-string v1, "AES/CBC/PKCS5Padding"
    invoke-static {v1}, Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;)Ljavax/crypto/Cipher;
    move-result-object v1
    const/4 v4, 0x2
    invoke-virtual {v1, v4, v3, v2}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;Ljava/security/spec/AlgorithmParameterSpec;)V
    invoke-virtual {v1, v0}, Ljavax/crypto/Cipher;->doFinal([B)[B
    move-result-object v0
    if-eqz v0, :fail
    return-object v0
    :fail
    const/4 v0, 0x0
    return-object v0
"""
