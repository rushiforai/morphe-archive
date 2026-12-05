package app.template.patches.playz

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_PLAYZ_TV
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.patching.removeByAndroidName
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import org.w3c.dom.Element

/** DEX access-flag bit for `native`; a method given a Java body must not keep it. */
private const val NATIVE_ACCESS_FLAG = 0x0100

/** The application class whose `message`/`message_url` fields drive the scrolling banner. */
private const val APP_APPLICATION = "Lcom/playz/tv/app/ProApplication;"

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/** The app's own FCM listener; the Firebase base class is removed from the manifest. */
private const val PUSH_SERVICE = "com.playz.tv.firebase.PushService"

/**
 * Whether to strip push notifications. Mirrors the key the sibling TV apps already use, so a
 * user who learned the setting on one app finds it in the same place here.
 *
 * PlayZ ships a real FCM service (`com.playz.tv.firebase.PushService`) that the patch left
 * running: only POST_NOTIFICATIONS was ever absent from a device, and a manager posting a
 * notification is subject to that permission only on Android 13+. On 12 and below nothing
 * gated it at all. Delivery is therefore removed at the source, and the prompt that asks for
 * the permission is skipped in the same pass.
 */
internal val removePushNotificationsOption = booleanOption(
    key = "removePushNotifications",
    default = true,
    title = "Remove push notifications",
    description = "Disables FCM push notifications and skips the notification permission prompt.",
)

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
    compatibleWith(COMPATIBILITY_PLAYZ_TV)

    execute {
        val removePush = removePushNotificationsOption.value == true
        if (!removePush) return@execute

        document("AndroidManifest.xml").use { manifest ->
            // The permission merely gates the prompt; without it the app cannot ask, and
            // without the components below there is nothing to ask for.
            manifest.removeByAndroidName(
                "uses-permission",
                setOf(
                    "android.permission.POST_NOTIFICATIONS",
                    "com.google.android.c2dm.permission.RECEIVE",
                ),
            )

            // Registration, in the same order the sibling apps remove it:
            //  - our own listener, so no message is delivered into the app;
            //  - the Firebase receiver that routes a message to a service;
            //  - the FirebaseMessagingService declaration itself.
            //
            // `com.google.firebase.components.ComponentDiscoveryService` and the RemoteConfig
            // registrars stay: RemoteConfig is how the app fetches its config, and cutting the
            // component loader takes that down with it. Removing only the messaging registrar
            // is precise enough - Firebase simply has no Messaging component to build.
            manifest.removeByAndroidName(
                "service",
                setOf(PUSH_SERVICE, "com.google.firebase.messaging.FirebaseMessagingService"),
            )
            manifest.removeByAndroidName(
                "receiver",
                setOf("com.google.firebase.iid.FirebaseInstanceIdReceiver"),
            )
            manifest.removeByAndroidName(
                "meta-data",
                setOf(
                    "com.google.firebase.components:com.google.firebase.messaging.FirebaseMessagingRegistrar",
                    "com.google.firebase.components:com.google.firebase.messaging.FirebaseMessagingKtxRegistrar",
                ),
            )
        }
    }
}

@Suppress("unused")
val playzRemoveAdsAndPopupsPatch = bytecodePatch(
    name = "Remove ads & restrictions",
    description = "Removes ads, promo popups and push notifications, and keeps channels working after patching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLAYZ_TV)

    dependsOn(playzPushAndManifestPatch)

    // Surfaced here so the user sees it on the patch they already ticked.
    val removePushNotifications by removePushNotificationsOption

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
        val dataHelperClass = PlayZParseAppConfigFingerprint.classDef
        val parseConfig = PlayZParseAppConfigFingerprint.method
        val launchExternalAd = PlayZLaunchExternalAdFingerprint.method
        val telegramDialogClass = PlayZTelegramDialogFingerprint.classDef
        val telegramDialog = PlayZTelegramDialogFingerprint.method

        // 0. Anti-tamper neutralization + pure-Java Px.app reimplementation.
        //    Px has no JNI_OnLoad; the fatal signer self-test only runs when Java code
        //    calls Px.check. Make the whole Java bridge pure-Java and never load native-lib here.
        //    - <clinit>: skip System.loadLibrary("native-lib").
        //    - check(Context): return immediately. The native flag must be cleared.
        //    - app(Context,String): full pure-Java port of the native decoder, using the same
        //      transform and decryption parameters as the stock build so encrypted server
        //      payloads decode exactly like stock under any signing certificate. The
        //      parameters are fixed constants for this exact stock build (they cannot be
        //      derived at runtime once the APK is re-signed). Any failure returns an empty
        //      byte array (never throws), matching the native contract so q4.a0.j can still
        //      use its fallbacks.
        //    rc.b.a() is intentionally NOT stubbed: q1.c.t() calls it and then null-checks/uses
        //    rc.b.f (SSLSocketFactory) and rc.b.e (trust manager). No-op'ing a() would break TLS.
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

          // 1. Sanitize the parsed `app.txt` config at the single choke point (`ed.f.v`).
          //    Stock writes all remote ad fields/preferences first; immediately before
          //    `return-object v0`, force the app's own disabled values:
          //    banner/start = "no", supportAd/supportOpenTutorial = "", external prefs off/empty.
          //    Existing installs are cleaned on the next successful config parse.
          run {
                // yc.a.w is the server-supplied app_version. Its two readers are the update-banner
                // compares in SplashActivity.A and PlayerActivity.v ("if serverVersion > installed,
                // show banner"). Zeroing it disables that compare - but it is NOT what produced the
                // scrolling marquee a device showed us: that one is ProApplication.J, the server's
                // "message" string, drawn by PlayerActivity.onCreate whenever it is non-null, with
                // no version consulted at all. Zeroing w alone therefore changed nothing visible,
                // which is exactly what the first device test reported.

                // Stock assigns J and K here, two instructions before use, from the very registers
                // the `iput` then reads. Zeroing those registers in place makes both writes store
                // null: the instance register is never touched (so p1's lifetime is irrelevant) and
                // no scratch register has to be found or proven dead. Doing this at the return
                // instead would be a VerifyError, because p1 is dead by instruction 71 - v6 is a
                // String from then on. That mistake already cost one release.
                run {
                    val all = parseConfig.instructions.toList()
                    val appWrites = all.withIndex().filter { (_, insn) ->
                        insn.opcode == Opcode.IPUT_OBJECT &&
                            (insn as ReferenceInstruction).reference is FieldReference &&
                            (insn.reference as FieldReference).definingClass == APP_APPLICATION
                    }
                    check(appWrites.size == 2) {
                        "Expected exactly 2 ProApplication field writes in ed.f.v, found ${appWrites.size}."
                    }
                    check(appWrites.last().index == appWrites.first().index + 1) {
                        "The ProApplication J/K writes are not adjacent; refusing to edit between them."
                    }
                    val writeJ = all[appWrites.first().index] as TwoRegisterInstruction
                    val writeK = all[appWrites.last().index] as TwoRegisterInstruction
                    check(writeJ.registerB == writeK.registerB) {
                        "The two writes target different instances; refusing to assume they are the app."
                    }
                    // Placing a block where a move-result is expected orphans the result and throws
                    // a VerifyError naming the class, never this patch.
                    check(!all[appWrites.first().index].opcode.name.startsWith("MOVE_RESULT"))
                    parseConfig.addInstructions(
                        appWrites.first().index,
                        """
                            const/4 v${writeJ.registerA}, 0x0
                            const/4 v${writeK.registerA}, 0x0
                        """,
                    )
                }

              // Recompute: everything below indexes into the list this insertion just shifted.
              val returnIdx = parseConfig.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
              if (returnIdx < 0) throw PatchException("Could not find return-object in ed.f.v")
            val retReg = (parseConfig.instructions[returnIdx] as OneRegisterInstruction).registerA
            check(retReg == 0) { "Expected yc.a return register v0 in ed.f.v, got v$retReg" }

              // Registers used below are ones the stock frame already declares. ed.f.v has 8
              // registers with 3 incoming, so its locals are v0..v4, and v3 is already a zero int
              // in this method. The prefs editor goes through p1, the method's own Context.
              //
              // Both details are load-bearing. 2.3.1 carried the ProApplication singleton in a field
              // named S; 2.5 moved that singleton to T and reused S for a focused View, so the
              // inherited sget-object threw NoSuchFieldError the first time the app parsed its
              // config - an instant crash inside the splash. It is the field's TYPE that matters,
              // not its name; asserting the type is what stops this recurring.
              run {
                  val singleton = classDefByOrNull(PLAYZ_APPLICATION_CLASS)
                      ?.fields?.firstOrNull { f -> f.type == PLAYZ_APPLICATION_CLASS }
                      ?: throw PatchException(
                          "No $PLAYZ_APPLICATION_CLASS-typed static on ProApplication: the singleton " +
                              "moved and the injected smali must not hardcode a field name."
                      )
                  check(singleton.name == "T" || singleton.name == "S") {
                      "ProApplication singleton is now `${singleton.name}`; re-check the injection."
                  }
              }
              // Two injections, in two places, because of where the Context is still valid.
              //
              // ed.f.v takes (Context, ProApplication, JSONObject) in v5, v6, v7. The stock body
              // reuses both of those registers for other things: by the `return-object v0` at the
              // end, v6 holds a String and v5 holds a SharedPreferences.Editor. The verifier tracks
              // that, so asking for a Context at the return is rejected outright:
              //
              //   [0x15C] register v6 has type Precise Reference: java.lang.String
              //           but expected Reference: android.content.Context
              //
              // So the prefs part runs at method ENTRY, where p0 is the Context parameter and
              // nothing has been overwritten yet. It needs no return object: those keys are the
              // app's own disabled defaults, and writing them before the parse is equivalent to
              // writing them after it.
              parseConfig.addInstructions(
                  0,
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
                  """,
              )

              // The field sanitising stays at the return, where v0 holds the freshly built yc.a.
              // The index is recomputed here because the entry injection above shifted every
              // instruction by 15: reusing the earlier value drops this block into the middle of an
              // invoke/move-result pair, which produces an orphaned move-result and a VerifyError.
              val returnIdx2 = parseConfig.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
              check(returnIdx2 > returnIdx) {
                  "Return index did not shift after the entry injection; refusing to inject."
              }
              // The block must land immediately before the return, never between an invoke and
              // its move-result. A stale index does exactly that and produces a VerifyError that
              // names the class, not this patch - it cost a release cycle to find once.
              run {
                  val all = parseConfig.instructions.toList()
                  check(returnIdx2 == all.lastIndex && all[returnIdx2].opcode == Opcode.RETURN_OBJECT) {
                      "The config parser no longer ends with the return-object this patch targets."
                  }
                  val before = parseConfig.instructions.toList()[returnIdx2 - 1]
                  check(!before.opcode.name.startsWith("MOVE_RESULT")) {
                      "Config sanitizer would be inserted between an invoke and its move-result."
                  }
              }
              parseConfig.addInstructions(
                  returnIdx2,
                  """
                        const-string v1, "no"
                        iput-object v1, v0, Lyc/a;->h:Ljava/lang/String;
                        iput-object v1, v0, Lyc/a;->i:Ljava/lang/String;
                        iput-object v1, v0, Lyc/a;->j:Ljava/lang/String;
                        iput-object v1, v0, Lyc/a;->k:Ljava/lang/String;
                        const-string v2, ""
                        iput-object v2, v0, Lyc/a;->p:Ljava/lang/String;
                        iput-object v2, v0, Lyc/a;->q:Ljava/lang/String;
                        const/4 v3, 0x0
                        iput v3, v0, Lyc/a;->w:I
                    """,
              )
        }

        // 2. Disable the timed external/support browser popunder (`ed.f.z(Context)V`).
        //    Player start paths can still call it; it now returns before reading preferences
        //    or starting Support/CustomBrowser activities.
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

        // 4. Push notifications (`removePushNotifications`).
        //
        //    The receive path is a real FCM override at `com.playz.tv.firebase.PushService`,
        //    not an SDK default: stock `c(RemoteMessage)V` reads title/body/imgUrl out of the
        //    data payload and posts the result with NotificationManager.notify. Nothing in the
        //    patch touched it, so a patched build still delivered.
        //
        //    Two halves, both needed:
        //      - the manifest half (in `playzPushAndManifestPatch`) unregisters the listener
        //        and the Firebase Messaging component, which is what stops a message arriving;
        //      - this body replaces the handler with `return-void` so a message that somehow
        //        still arrives cannot post.
        //
        //    Removing the component without this would crash onCreate: ProApplication asks for
        //    the messaging instance at startup. That call lives in a different method and is
        //    neutralised in this same step, below.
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

                // Silence the Android 13+ permission prompt in SplashActivity.onCreate.
                //
                // Stock shape (2.5):
                //   sget SDK_INT
                //   const/16 33
                //   if-lt SDK_INT, 33, :request      <- the fingerprint match
                //   const-string "android.permission.POST_NOTIFICATIONS"
                //   ... checkSelfPermission / rationale / launcher.launch ...
                // :request  continue with the rest of onCreate
                //
                // Turning the if-lt into a branch to its own target skips the whole request
                // block and resumes exactly where stock resumes on Android 12 and below -
                // the state a device without the permission is already in. This is the same
                // edit the sibling TV apps make, and it is why `permissionChecked` is not
                // touched: nothing later in PlayZ's splash waits on it.
                val splash = PlayZSplashOnCreateFingerprint.method
                val splashIfLtIdx = PlayZSplashOnCreateFingerprint.instructionMatches
                    .first { splash.instructions[it.index].opcode == Opcode.IF_LT }.index
                val target = (splash.instructions[splashIfLtIdx] as BuilderOffsetInstruction).target
                splash.replaceInstruction(
                    splashIfLtIdx,
                    BuilderInstruction30t(Opcode.GOTO_32, target),
                )
            }
        }

    }
}
