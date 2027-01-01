package app.pilascat.patches.x.wetter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import app.pilascat.patches.shared.Constants.COMPATIBILITY_WETTER

internal object AccessCheckPurchaseFingerprint : Fingerprint(
    definingClass = "Lde/wetteronline/wetterapp/shared/access/d;",
    name = "g",
    returnType = "Ljava/io/Serializable;",
    parameters = listOf("Z", "Ljt2;")
)

// Sourcepoint CMP: single convergence point for every loadMessage overload.
internal object SourcepointLoadMessageFingerprint : Fingerprint(
    definingClass = "Lcom/sourcepoint/cmplibrary/SpConsentLibMobileCore;",
    name = "loadMessage",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/json/JSONObject;", "Ljava/lang/Integer;")
)

// AdSlotGate implementation: decides whether an ad placement is allowed.
internal object AdSlotGateFingerprint : Fingerprint(
    definingClass = "Lde/wetteronline/wetterapp/shared/ads/a;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Lde/wetteronline/wetterapp/shared/ads/Placement;")
)

// FusedAccessProvider impl: d(jt2) resolves the access state (t6 enum).
internal object AccessStateQueryFingerprint : Fingerprint(
    definingClass = "Ldi5;",
    name = "d",
    returnType = "Ljava/lang/Enum;",
    parameters = listOf("Ljt2;")
)

// FusedAccessProvider impl: b() resolves the subscription expiry millis.
// Disambiguated from a(Ljt2;) via instruction index (iget-wide field d).
internal object AccessExpiryFingerprint : Fingerprint(
    definingClass = "Ldi5;",
    name = "b",
    returnType = "J",
    filters = listOf(opcode(Opcode.IGET_WIDE))
)

// Stored purchase record: b() returns the (hash-validated) expiry millis.
internal object StoredPurchaseExpiryFingerprint : Fingerprint(
    definingClass = "Ll4d;",
    name = "b",
    returnType = "J",
    filters = listOf(methodCall("Ll4d;", "c", returnType = "J"))
)

// di5.f combined-flow lambda (subscription | membership | login -> isPro).
internal object FusedAccessLambdaFingerprint : Fingerprint(
    definingClass = "Lzh5;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;"
)

// g9d.p(): legacy-View "is night mode" check (reads configuration.uiMode).
internal object G9dNightModeFingerprint : Fingerprint(
    definingClass = "Lg9d;",
    name = "p",
    returnType = "Z",
    parameters = emptyList()
)

// ood.a: WetterTheme wrapper — collects AppThemeConfig StateFlow, the 5th
// getValue reads q60.e (appearance) right before the range call to ood.b.
internal object OodThemeCollectFingerprint : Fingerprint(
    definingClass = "Lood;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lkotlin/jvm/functions/Function2;", "Landroidx/compose/runtime/Composer;", "I"),
    filters = listOf(opcode(Opcode.IGET_OBJECT))
)

// fs9.invoke: lambda calling ood.b with captured appearance (field d);
// the trailing getClass() is an unused pure null-check, safe to recycle.
internal object Fs9AppearanceLambdaFingerprint : Fingerprint(
    definingClass = "Lfs9;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    filters = listOf(methodCall("Lood;", "b", returnType = "V"))
)

// j.C: reads LocalAppearance (ood.g) into v17 for the Li state object;
// the move-object/from16 right after the getValue is the anchor.
internal object JCThemeStateFingerprint : Fingerprint(
    definingClass = "Lj;",
    name = "C",
    returnType = "Li;",
    filters = listOf(opcode(Opcode.CHECK_CAST))
)

// AppsFlyer SDK entry points: start() boots the tracking SDK, log* push
// events/locations to AppsFlyer servers.
internal object AppsFlyerStartFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "start",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object AppsFlyerStartKeyFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "start",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;")
)

internal object AppsFlyerStartListenerFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "start",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lcom/appsflyer/attribution/AppsFlyerRequestListener;"
    )
)

internal object AppsFlyerLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;")
)

internal object AppsFlyerLogEventListenerFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Lcom/appsflyer/attribution/AppsFlyerRequestListener;"
    )
)

internal object AppsFlyerLogSessionFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "logSession",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object AppsFlyerLogLocationFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "logLocation",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "D", "D")
)

// Firebase / Google Mobile Ads auto-initialization providers.
internal object FirebaseInitProviderFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/provider/FirebaseInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = emptyList()
)

internal object MobileAdsInitProviderFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = emptyList()
)

@Suppress("unused")
val wetterUnlockPatch = patch(
    name = "Unlock premium",
    description = "Forces the local purchase check to always succeed, unlocking " +
        "premium radar, stream customization and other subscriber features.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WETTER)

    execute {
        val method = AccessCheckPurchaseFingerprint.method

        // insn[124] if-lez v2, +02ah — long-distance branch that skips the
        // z2 decision when no purchase record exists; disable it.
        method.replaceInstruction(124, "nop")

        // Every "purchase invalid" path assigned false; make them all true
        // (v10 holds the constant 1, v6 the constant 0).
        method.replaceInstruction(133, "move v2, v10")
        method.replaceInstruction(145, "move v0, v10")
        method.replaceInstruction(150, "move v0, v10")

        // di5.d(): force the stored-purchase flag to true so the access
        // state always resolves to t6.b (SUBSCRIPTION) — this is the gate
        // consumed app-wide (stream config, premium cards, account UI).
        AccessStateQueryFingerprint.method.replaceInstruction(38, "const/4 v10, 0x1")

        // di5.b(): same forcing on the expiry branch (insn 11 only decides
        // which expiry source to read; both are forced below anyway).
        AccessExpiryFingerprint.method.replaceInstruction(11, "nop")

        // StoredPurchaseExpiry.b(): the inline smali compiler rejects
        // const-wide/high16 (literal-width mismatch), so use the 3-unit
        // const-wide form which spans insn[2] + insn[3] exactly, then make
        // insn[4] (the old return-wide) unreachable by returning right away.
        val expiryMethod = StoredPurchaseExpiryFingerprint.method
        expiryMethod.replaceInstructions(
            2,
            """
                const-wide v0, 0x17d2d0c0000L
                return-wide v0
            """
        )

        // di5.b(): the future-expiry return path. Keep the invoke chain
        // (13-16) intact for the verifier, override only the loaded value.
        AccessExpiryFingerprint.method.replaceInstruction(16, "const-wide v0, 0x17d2d0c0000L")

        // zh5.invokeSuspend(): the di5.f combined flow lambda; v0 = debug
        // unlock flag, v1 = membership, v2 = purchase. Force v0 true so the
        // if-nez at insn 6 takes the "return Boolean.TRUE" path — stream
        // customization UI sees the user as pro.
        FusedAccessLambdaFingerprint.method.replaceInstruction(0, "const/4 v0, 0x1")
    }
}

@Suppress("unused")
val wetterBypassConsentPatch = patch(
    name = "Bypass consent manager",
    description = "Neutralizes the Sourcepoint consent flow so no cookie/privacy " +
        "popup or blocking message is shown.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WETTER)

    execute {
        SourcepointLoadMessageFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

@Suppress("unused")
val wetterForceDarkThemePatch = patch(
    name = "Force dark theme",
    description = "Forces the Compose UI (and legacy night resources) to always " +
        "use the Dark appearance, regardless of system or saved setting.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WETTER)

    execute {
        // Lr70 has no named static for the Dark constant (only c =
        // SystemDefault); Dark lives in the $VALUES array at index 2, so
        // every site loads it with sget d + const 2 + aget.

        // ood.a: replace the q60.e read ([58]-[60]) with the DARK load.
        // v9 = $VALUES array (q60 dead after here), v7 = index (dead until
        // insn 61 re-sets it), v4 = appearance arg of the range call.
        val oodMethod = OodThemeCollectFingerprint.method
        oodMethod.replaceInstruction(58, "sget-object v9, Lr70;->d:[Lr70;")
        oodMethod.replaceInstruction(59, "const/4 v7, 0x2")
        oodMethod.replaceInstruction(60, "aget-object v4, v9, v7")

        // fs9.invoke (case 0): v0 dead after the packed-switch, v1 dead in
        // this branch, and insn 12 is an unused getClass() null-check.
        val fs9Method = Fs9AppearanceLambdaFingerprint.method
        fs9Method.replaceInstruction(5, "sget-object v0, Lr70;->d:[Lr70;")
        fs9Method.replaceInstruction(6, "const/4 v1, 0x2")
        fs9Method.replaceInstruction(12, "aget-object v8, v0, v1")

        // j.C: read LocalAppearance into v17; v4 is scratch and v7 is free
        // until insn 54. aget has no wide form, so land in v7 then move.
        val jMethod = JCThemeStateFingerprint.method
        jMethod.replaceInstruction(40, "sget-object v4, Lr70;->d:[Lr70;")
        jMethod.replaceInstruction(41, "const/4 v7, 0x2")
        jMethod.replaceInstruction(42, "aget-object v7, v4, v7")
        jMethod.replaceInstruction(43, "move-object/from16 v17, v7")

        // g9d.p(): legacy night-mode check -> always true.
        G9dNightModeFingerprint.method.replaceInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
    }
}

@Suppress("unused")
val wetterRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Blocks every gated ad placement (banner, stream, interstitial, " +
        "ticker, radar slots) at the ad slot gate.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WETTER)

    execute {
        AdSlotGateFingerprint.method.replaceInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Kill the ad SDK auto-init so no ad ID / config fetch happens either.
        MobileAdsInitProviderFingerprint.method.replaceInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}

@Suppress("unused")
val wetterBlockTrackingPatch = patch(
    name = "Block data collection",
    description = "Stops AppsFlyer from starting or uploading events/sessions/locations " +
        // FirebaseInitProvider returns true (reports success) without doing any
        // work: no network data is sent, but FirebaseApp stays uninitialized and
        // the SDK falls back to manual init instead of crashing.
        "and disables Firebase auto-initialization, so no analytics data leaves the device.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WETTER)

    execute {
        // SDK boot + every event/upload entry point becomes a no-op.
        for (fingerprint in listOf(
            AppsFlyerStartFingerprint,
            AppsFlyerStartKeyFingerprint,
            AppsFlyerStartListenerFingerprint,
            AppsFlyerLogEventFingerprint,
            AppsFlyerLogEventListenerFingerprint,
            AppsFlyerLogSessionFingerprint,
            AppsFlyerLogLocationFingerprint
        )) {
            fingerprint.method.addInstructions(0, "return-void")
        }

        // Firebase initialization provider: keep FirebaseApp initialized (the app
        // calls FirebaseApp.getInstance() and crashes without it) but skip all
        // the rest of the provider work — no analytics lifecycle callbacks are
        // registered, so no automatic events are collected or uploaded.
        // Must return TRUE: a false result aborts provider install.
        FirebaseInitProviderFingerprint.method.replaceInstructions(
            0,
            """
                check-cast p0, Landroid/content/ContentProvider;
                invoke-virtual { p0 }, Landroid/content/ContentProvider;->getContext()Landroid/content/Context;
                move-result-object v0
                invoke-static { v0 }, Lwv4;->g(Landroid/content/Context;)V
                const/4 v1, 0x1
                return v1
            """
        )
    }
}