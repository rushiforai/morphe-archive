package app.template.patches.playz

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_PLAYZ_TV_26
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import app.template.patches.shared.patching.receiverRegisterOf
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.patching.removeByAndroidName
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/** DEX access-flag bit for `native`; a method given a Java body must not keep it. */
private const val NATIVE_ACCESS_FLAG = 0x0100

/** The two config-response handlers that invoke the DEX config parser from Java. */
private const val PLAYER_ACTIVITY_CLASS = "Lcom/playz/tv/activities/PlayerActivity;"
private const val SPLASH_ACTIVITY_CLASS = "Lcom/playz/tv/activities/SplashActivity;"

/**
 * Whether to strip push notifications. Mirrors the key the sibling TV apps already use, so a
 * user who learned the setting on one app finds it in the same place here.
 *
 * PlayZ ships a real FCM service (`com.playz.tv.firebase.PushService`) that the patch left
 * running: only POST_NOTIFICATIONS was ever absent from a device, and a manager posting a
 * notification is subject to that permission only on Android 13+. On 12 and below nothing
 * gated it at all. Delivery is therefore removed at the app callback and manifest layers. The
 * activities still contain permission-request code; its behavior after removing the declaration
 * requires API-level/device verification and is not claimed to be suppressed here.
 */
internal val removePushNotificationsOption = booleanOption(
    key = "removePushNotifications",
    default = true,
    title = "Remove push notifications",
    description = "Disables the app's FCM notification/token callbacks and removes its push permissions.",
)

/**
 * Adds a package-visible static helper method to this class, unless a method with that name
 * is already present. Same shape as the TvRemote patch's `addStatic`: an immutable method is
 * built with the given frame size, materialised as mutable, filled with [smali], and registered.
 */
private fun MutableClass.addPlayZConfigHelper(
    name: String,
    parameters: List<String>,
    regs: Int,
    smali: String,
) {
    check(methods.none { it.name == name }) { "Unexpected existing config helper $name" }
    val p = parameters.map { ImmutableMethodParameter(it, emptySet(), null) }
    val m = ImmutableMethod(
        type, name, p, "V", 0x9, emptySet(), emptySet(),
        MutableMethodImplementation(regs),
    ).toMutable()
    m.addInstructions(0, smali.trimIndent())
    check(methods.add(m)) { "Could not add config helper $name" }
}

// ============================================================================
// Manifest half of push removal.
//
// Kept as a separate resource patch because the resource transformer and the
// bytecode transformer are different passes: `AndroidManifest.xml` can only be
// edited where a Document is exposed. It carries no user option of its own -
// it follows the same `removePushNotifications` key that the visible patch
// surfaces, read from the option store the patcher shares across a run.
// ============================================================================

internal val playzPushAndManifestPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_PLAYZ_TV_26)

    execute {
        val removePush = removePushNotificationsOption.value == true
        if (!removePush) return@execute

        document("AndroidManifest.xml").use { manifest ->
            // Remove the app's notification permission and FCM receive permission. Leave
            // Firebase service components/registrars intact because Remote Config shares them.
            manifest.removeByAndroidName(
                "uses-permission",
                setOf(
                    "android.permission.POST_NOTIFICATIONS",
                    "com.google.android.c2dm.permission.RECEIVE",
                ),
            )

            // Keep Firebase's shared services, ComponentDiscoveryService, and registrars intact:
            // SplashActivity uses Firebase Remote Config during startup. App-level PushService
            // callbacks are no-op in the bytecode patch. This removes the app's permission
            // declarations, but does not prove the remaining permission-request launchers are
            // harmless or that FCM delivery itself is disabled; those paths need device testing.
        }
    }
}

@Suppress("unused")
val playzRemoveAdsAndPopupsPatch = bytecodePatch(
    name = "Remove ads and restrictions",
    description = "Removes ad prompts, blocking checks, and push notifications while preserving playback and config fetching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLAYZ_TV_26)

    dependsOn(playzPushAndManifestPatch)

    // Surfaced here so the user sees it on the patch they already ticked. The `()` invoke is
    // load-bearing: it registers the shared top-level Option on THIS user-facing patch (same
    // pattern as livxow/playfy/cricfy). Without it the option object exists but never joins
    // the patch's option set, so no boolean shows on the card in any build, CI included.
    val removePushNotifications by removePushNotificationsOption()

    execute {
        // Re-running this patch on an APK it already cleaned up is a no-op, not a failure.
        // Re-patching an output to add a *different* patch is a supported workflow, and the bundle
        // re-enables every default patch each time, so this patch runs again. Without this guard the
        // anchor below no longer matches and the whole run aborts with a bare fingerprint error,
        // taking the patch the user actually asked for down with it.
        //
        // Read-only guard, checked before any Fingerprint is resolved.
        //
        // The class carrying the anti-tamper check is Px, NOT the config parser. Stock Px.<clinit> is
        // `const-string "native-lib"; System.loadLibrary(...)`, and this patch replaces the body with
        // `return-void`, so a one-instruction body is the positive evidence the work is already done.
        //
        // The old guard asked the shared apkAlreadyPatched() helper about PLAYZ_DATA_HELPER_CLASS
        // (then wc.d in 2.3.1), which is the JSON parser and never loads a native library. That helper reads "no
        // loadLibrary present" as "already patched" - true of stock - so it skipped the anti-tamper
        // work on the very first run and the patched APK crashed on launch.
        val pxClinitHere = classDefByOrNull(PLAYZ_PX_CLASS)
            ?.methods
            ?.firstOrNull { it.name == "<clinit>" && it.parameterTypes.isEmpty() }
            ?.implementation?.instructions?.toList()
        if (pxClinitHere != null &&
            pxClinitHere.size == 1 && pxClinitHere[0].opcode == Opcode.RETURN_VOID
        ) {
            println("PlayZ: anti-tamper already neutralised on this APK - nothing to do.")
            return@execute
        }
        // Resolve every target before mutating any class. Several Px methods live in one class,
        // so obtain all method objects first, then replace bodies one by one.
        val pxClass = PlayZPxClinitFingerprint.classDef
        val pxClinit = PlayZPxClinitFingerprint.method
        val pxCheck = PlayZPxCheckFingerprint.method
        val pxApp = PlayZPxAppFingerprint.method
        // ed.f hosts the popunder stub and the three helpers added below. Resolve it through
        // the popunder fingerprint: in 2.6 the parser `ed.f.v` is native and can no longer be
        // fingerprinted at all.
        val dataHelperClass = PlayZLaunchExternalAdFingerprint.classDef
        val launchExternalAd = PlayZLaunchExternalAdFingerprint.method
        val telegramDialogClass = PlayZTelegramDialogFingerprint.classDef
        val telegramDialog = PlayZTelegramDialogFingerprint.method
        val rootGateClass = PlayZRootRestrictionFingerprint.classDef
        val rootGate = PlayZRootRestrictionFingerprint.method
        val companionGateClass = PlayZCompanionRestrictionFingerprint.classDef
        val companionGate = PlayZCompanionRestrictionFingerprint.method

        // 0. Remove the exact-certificate gate and retain the config decoder in Java.
        //    The supplied native library pins Px.app to this APK's signing-certificate SHA-256;
        //    its Px.check self-test aborts during ProApplication.onCreate after a re-sign. This
        //    patch deliberately skips System.loadLibrary/Px.check, then ports the byte transform
        //    and AES parameters used by Px.app so non-JSON config can still be decoded after
        //    re-signing. The embedded native self-test vector has been checked against this
        //    decoder. For the captured production app.txt, disassembly-driven comparison shows
        //    both native Px.app and this Java decoder return byte[0]: native's second Base64 pass
        //    yields 42 bytes (not AES-block-aligned), while Android Base64 rejects the transformed
        //    input and this method's catch returns empty. The untouched Lzc/l.b fallback then
        //    decrypts the valid config via its separate direct-Base64/AES branch. This is static
        //    fixture equivalence, not execution of the JNI function or runtime fetch verification.
        //    Px.app's native package/certificate-validation behavior is intentionally not ported.
        //    Decode failures return an empty byte array for Lzc/l.b's existing fallback path.
        //    TLS setup (rc.b.a(), including the SSLSocketFactory/trust manager initialization)
        //    is separate and remains untouched.
        pxClinit.replaceWithCleanBody(
            owner = pxClass,
            registerCount = 1,
            smaliBody = "return-void",
        )
        pxCheck.replaceWithCleanBody(
            owner = pxClass,
            registerCount = 2,
            clearFlags = NATIVE_ACCESS_FLAG,
            smaliBody = "return-void",
        )
        val javaPxApp = pxApp.replaceWithCleanBody(
            owner = pxClass,
            registerCount = 11,
            clearFlags = NATIVE_ACCESS_FLAG,
            smaliBody = """
                if-eqz p1, :empty_out
                const/4 v0, 0x0
                invoke-static {p1, v0}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
                move-result-object v0
                if-eqz v0, :empty_out
                array-length v1, v0
                if-lez v1, :empty_out
                const/4 v2, 0x0
                :swap_loop
                add-int/lit8 v3, v2, 0x1
                if-ge v3, v1, :swap_done
                aget-byte v4, v0, v2
                aget-byte v5, v0, v3
                aput-byte v5, v0, v2
                aput-byte v4, v0, v3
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
                const-string v2, "cz14RStkN01PVE5w"
                invoke-virtual {v2, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B
                move-result-object v2
                new-instance v3, Ljavax/crypto/spec/SecretKeySpec;
                const-string v4, "AES"
                invoke-direct {v3, v2, v4}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V
                const-string v2, "WTlEvckd2UR41sdk"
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
        // Catch-all: any decode/AES/verifier-visible failure returns byte[0], exactly like the
        // native implementation (it returns an empty array on every error path, never throws).
        run {
            val impl = javaPxApp.implementation!!
            val emptyOutIdx = impl.instructions.size - 3
            check(impl.instructions[emptyOutIdx].opcode == Opcode.CONST_4) {
                "Unexpected Px.app fallback label index ($emptyOutIdx)."
            }
            impl.addCatch(
                "Ljava/lang/Throwable;",
                impl.newLabelForIndex(0),
                impl.newLabelForIndex(emptyOutIdx),
                impl.newLabelForIndex(emptyOutIdx),
            )
        }

        // 1. Config sanitisation. In this supplied 2.6 APK `Led/f.v` is DEX code and is
        //    called by the two Java response handlers, `nc/n.b` and `ac/g.b`. Keep parsing and
        //    required fields intact; after each parse, clear only ad/support/banner values and
        //    force the external-ad preferences off. Bootstrap/API and Firebase Remote Config
        //    paths remain untouched.
        run {
            // Helpers live on ed.f, next to the prefs reader they call (`k(Context)`).
            dataHelperClass.addPlayZConfigHelper(
                "ginConfigDefaults",
                listOf("Landroid/content/Context;"),
                5,
                """
                    invoke-static {p0}, Led/f;->k(Landroid/content/Context;)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    const/4 v3, 0x0
                    const-string v2, ""
                    const-string v1, "tv_external_ad_enabled"
                    invoke-interface {v4, v1, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    const-string v1, "external_ad_enabled"
                    invoke-interface {v4, v1, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    const-string v1, "external_ad_url"
                    invoke-interface {v4, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    const-string v1, "external_ad_repeat_after"
                    const v3, 0x7fffffff
                    invoke-interface {v4, v1, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v4
                    invoke-interface {v4}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                    return-void
                """,
            )
            dataHelperClass.addPlayZConfigHelper(
                "ginSanitize",
                listOf(PLAYZ_CONFIG_CLASS),
                2,
                """
                    const-string v0, "no"
                    iput-object v0, p0, Lyc/a;->h:Ljava/lang/String;
                    iput-object v0, p0, Lyc/a;->i:Ljava/lang/String;
                    iput-object v0, p0, Lyc/a;->j:Ljava/lang/String;
                    iput-object v0, p0, Lyc/a;->k:Ljava/lang/String;
                    const-string v0, ""
                    iput-object v0, p0, Lyc/a;->p:Ljava/lang/String;
                    iput-object v0, p0, Lyc/a;->q:Ljava/lang/String;
                    return-void
                """,
            )
            dataHelperClass.addPlayZConfigHelper(
                "ginKillBanner",
                listOf(PLAYZ_APPLICATION_CLASS),
                2,
                """
                    const/4 v0, 0x0
                    iput-object v0, p0, Lcom/playz/tv/app/ProApplication;->J:Ljava/lang/String;
                    iput-object v0, p0, Lcom/playz/tv/app/ProApplication;->K:Ljava/lang/String;
                    return-void
                """,
            )
            // The DEX parser requires message/message_url via getString and writes them both
            // to ProApplication.J/K and the config object. Blank (do not remove) these keys
            // before parse, then null the application banner pair after the parse.
            dataHelperClass.addPlayZConfigHelper(
                "ginScrubJson",
                listOf("Lorg/json/JSONObject;"),
                3,
                """
                    const-string v0, ""
                    const-string v1, "message"
                    invoke-virtual {p0, v1, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                    const-string v1, "message_url"
                    invoke-virtual {p0, v1, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                    return-void
                """,
            )
        }

        // The two call-site injections. Registers are derived from the matched instructions
        // rather than assumed: the parse invoke's first argument is the Context, its
        // move-result is the fresh yc.a, and the store's receiver is that same activity.
        run {
            fun indexOfParseInvoke(all: List<Instruction>): Int = all.indexOfFirst { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == PLAYZ_DATA_HELPER_CLASS && ref.name == "v"
            }

            fun parseInvokeOf(method: MutableMethod): Pair<Int, ReferenceInstruction> {
                val all = method.instructions.toList()
                val idx = indexOfParseInvoke(all)
                check(idx >= 0) { "No ed.f.v call found in ${method.definingClass}.${method.name}" }
                return idx to (all[idx] as ReferenceInstruction)
            }

            // Blank the server's message keys inside the JSONObject handed to ed.f.v
            // (3rd argument), so no parse can produce a marquee message - the native
            // parser stores it into ProApplication.J/K itself, and MainActivity.onCreate
            // can re-derive it later; killing the key at the source covers both.
            fun scrubJsonBeforeParse(method: MutableMethod) {
                val (idx, invoke) = parseInvokeOf(method)
                val jsonReg = when (invoke) {
                    is RegisterRangeInstruction -> invoke.startRegister + 2
                    // dexlib2's five-register invoke exposes C,D,E,F,G = arguments 0..4,
                    // so the 3rd argument (the JSONObject) lives in registerE.
                    is FiveRegisterInstruction -> {
                        if (invoke.registerCount < 3) throw PatchException(
                            "${method.definingClass}.${method.name}: ed.f.v invoke has fewer than 3 arguments.",
                        )
                        invoke.registerE
                    }
                    else -> throw PatchException(
                        "${method.definingClass}.${method.name}: cannot read ed.f.v argument registers.",
                    )
                }
                method.addInstructions(
                    idx,
                    "invoke-static {v$jsonReg}, Led/f;->ginScrubJson(Lorg/json/JSONObject;)V",
                )
            }

            fun iputIndexOf(
                all: List<Instruction>,
                from: Int,
                definingClass: String,
                fieldName: String,
            ): Int {
                val rel = all.drop(from).indexOfFirst { insn ->
                    if (insn.opcode != Opcode.IPUT_OBJECT) return@indexOfFirst false
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    ref != null && ref.definingClass == definingClass && ref.name == fieldName
                }
                return if (rel < 0) rel else rel + from
            }

            // --- nc/n.b: PlayerActivity's config response ---
            run {
                val nc = PlayZNcConfigResponseFingerprint.method
                val (_, invRef) = parseInvokeOf(nc)
                val ctxReg = receiverRegisterOf(invRef)
                    ?: throw PatchException("nc/n.b: ed.f.v call has no register arguments.")
                scrubJsonBeforeParse(nc)
                var all = nc.instructions.toList()
                val resIdx = indexOfParseInvoke(all) + 1
                check(all[resIdx].opcode == Opcode.MOVE_RESULT_OBJECT) {
                    "nc/n.b: parse call is not followed by move-result-object."
                }
                val resReg = (all[resIdx] as OneRegisterInstruction).registerA
                nc.addInstructions(
                    resIdx + 1,
                    "invoke-static {v$ctxReg}, Led/f;->ginConfigDefaults(Landroid/content/Context;)V",
                )
                all = nc.instructions.toList()
                val g0Idx = iputIndexOf(all, resIdx + 2, PLAYER_ACTIVITY_CLASS, "G0")
                check(g0Idx >= 0) { "nc/n.b: PlayerActivity.G0 store not found after the parse." }
                check((all[g0Idx] as TwoRegisterInstruction).registerB == ctxReg) {
                    "nc/n.b: config is no longer stored on the activity instance it is called on."
                }
                // Stock writes yc.a.j = "no" a few instructions later; land after it so the
                // sanitiser has the final word, exactly like the old return-site injection.
                val jIdx = iputIndexOf(all, g0Idx + 1, PLAYZ_CONFIG_CLASS, "j")
                check(jIdx >= 0) { "nc/n.b: stock yc.a.j write not found after the store." }
                val playerU = classDefByOrNull(PLAYER_ACTIVITY_CLASS)
                    ?.fields
                    ?.firstOrNull { it.type == PLAYZ_APPLICATION_CLASS }
                    ?: throw PatchException(
                        "No $PLAYZ_APPLICATION_CLASS-typed field on PlayerActivity; the banner " +
                            "singleton moved and the injected smali must not hardcode a field name.",
                    )
                nc.addInstructions(
                    jIdx + 1,
                    """
                    invoke-static {v$resReg}, Led/f;->ginSanitize(Lyc/a;)V
                    iget-object v$resReg, v$ctxReg, ${PLAYER_ACTIVITY_CLASS}->${playerU.name}:Lcom/playz/tv/app/ProApplication;
                    invoke-static {v$resReg}, Led/f;->ginKillBanner(Lcom/playz/tv/app/ProApplication;)V
                    """.trimIndent(),
                )
            }

            // --- ac/g.b: SplashActivity's config response ---
            run {
                val splash = PlayZSplashConfigResponseFingerprint.method
                val (_, invRef) = parseInvokeOf(splash)
                val ctxReg = receiverRegisterOf(invRef)
                    ?: throw PatchException("ac/g.b: ed.f.v call has no register arguments.")
                scrubJsonBeforeParse(splash)
                var all = splash.instructions.toList()
                val resIdx = indexOfParseInvoke(all) + 1
                check(all[resIdx].opcode == Opcode.MOVE_RESULT_OBJECT) {
                    "ac/g.b: parse call is not followed by move-result-object."
                }
                val resReg = (all[resIdx] as OneRegisterInstruction).registerA
                splash.addInstructions(
                    resIdx + 1,
                    "invoke-static {v$ctxReg}, Led/f;->ginConfigDefaults(Landroid/content/Context;)V",
                )
                all = splash.instructions.toList()
                val h0Idx = iputIndexOf(all, resIdx + 2, SPLASH_ACTIVITY_CLASS, "h0")
                check(h0Idx >= 0) { "ac/g.b: SplashActivity.h0 store not found after the parse." }
                check((all[h0Idx] as TwoRegisterInstruction).registerB == ctxReg) {
                    "ac/g.b: config is no longer stored on the activity instance it is called on."
                }
                splash.addInstructions(
                    h0Idx + 1,
                    "invoke-static {v$resReg}, Led/f;->ginSanitize(Lyc/a;)V",
                )
                // Stock re-fetches the app singleton right after the store; null the banner
                // fields on that read so every following stock instruction stays untouched.
                val all2 = splash.instructions.toList()
                var uIdx = -1
                var uReg = -1
                for (i in (h0Idx + 1) until all2.size) {
                    val insn = all2[i]
                    if (insn.opcode != Opcode.IGET_OBJECT) continue
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (ref.definingClass == SPLASH_ACTIVITY_CLASS && ref.type == PLAYZ_APPLICATION_CLASS) {
                        uIdx = i
                        uReg = (insn as TwoRegisterInstruction).registerA
                        break
                    }
                }
                check(uIdx >= 0) { "ac/g.b: SplashActivity app-singleton read not found after the store." }
                splash.addInstructions(
                    uIdx + 1,
                    "invoke-static {v$uReg}, Led/f;->ginKillBanner(Lcom/playz/tv/app/ProApplication;)V",
                )
            }
        }

        // 2. Disable the timed external-ad browser launch (`ed.f.z(Context)V`). The separate
        //    stream-launch method stays intact; sanitized config makes it fall through to
        //    PlayerActivity/FloatingPlayer instead of opening an ad/support browser.
        launchExternalAd.replaceWithCleanBody(
            owner = dataHelperClass,
            registerCount = 2,
            smaliBody = "return-void",
        )

        // 3. Suppress only the automatic Telegram promo dialog (`sc.m.a(Context, String)V`).
        //    Explicit Telegram buttons/cards elsewhere are left untouched.
        telegramDialog.replaceWithCleanBody(
            owner = telegramDialogClass,
            registerCount = 3,
            smaliBody = "return-void",
        )

        // 4. Remove only the two verified restriction gates; preserve the normal request path.
        //    RootBeer is consulted only by Lzc/l.d before it dispatches the fetch, and false
        //    falls through to the existing callback/network code. Ll5/a.P is the companion-app
        //    blocker: false lets its callers continue rather than showing the modal and aborting.
        rootGate.replaceWithCleanBody(
            owner = rootGateClass,
            registerCount = 1,
            smaliBody = """
                const/4 v0, 0x0
                return v0
            """,
        )
        companionGate.replaceWithCleanBody(
            owner = companionGateClass,
            registerCount = 2,
            smaliBody = """
                const/4 v0, 0x0
                return v0
            """,
        )

        // 5. Push notifications (`removePushNotifications`).
        //
        //    The receive path is a real FCM override at `com.playz.tv.firebase.PushService`,
        //    not an SDK default: stock `c(RemoteMessage)V` reads title/body/imgUrl out of the
        //    data payload and posts the result with NotificationManager.notify. Nothing in the
        //    patch touched it, so a patched build still delivered.
        //
        //    The manifest half removes notification/runtime receive permissions, while these
        //    exact framework overrides become no-ops as defense in depth. Keep Firebase's
        //    shared components/registrars because the app fetches config through Remote Config.
        run {
            val pushClass = PlayZPushMessageFingerprint.classDef!!
            val pushMessage = PlayZPushMessageFingerprint.method
            val pushToken = PlayZPushTokenFingerprint.method
            if (removePushNotifications == true) {
                pushMessage.replaceWithCleanBody(
                    owner = pushClass,
                    registerCount = 2,
                    smaliBody = "return-void",
                )

                // `PushService.d()` overrides `FirebaseMessagingService.d()` (`onNewToken`) and
                // asks Firebase for the registration token. With the service and the messaging
                // component gone from the manifest nothing can start it, so this is dead code in
                // a patched build - but blanking it costs one method body and means the dex half
                // stands on its own if the manifest half is ever switched off. CrexiFy's
                // equivalent needs this; PlayZ's does not call it from onCreate, so the two apps
                // differ only in where the call lives.
                pushToken.replaceWithCleanBody(
                    owner = pushClass,
                    registerCount = 1,
                    smaliBody = "return-void",
                )

                // SplashActivity, MainActivity, and TvActivity still contain notification
                // permission request launchers. Their behavior when the permission is absent
                // from the manifest is unresolved statically; verify across supported API levels
                // before claiming the prompt is suppressed or startup is unaffected.
            }
        }

    }
}
