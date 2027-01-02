package me.toidicakhia.patches.t2s

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Billing/Pro entitlement state getter in 13.2.5 (Ll/jd4;->getState()).
 * Every Pro gate, upsell panel and ad layout observes the LiveData<gd4>
 * returned here: gd4$c = Pro purchased, gd4$b = pending/checking,
 * gd4$a = not purchased. Stock getState() delegates to e(), whose first read
 * lazily builds the LiveData and launches a billing query coroutine.
 */
internal object T2sProStateGetStateFingerprint : Fingerprint(
    definingClass = "Ll/jd4;",
    name = "getState",
    parameters = emptyList(),
    returnType = "Ll/si3;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Billing connection observer registration (Ll/jd4;->a()V). With the Pro
 * LiveData already holding gd4$c, this would start Google Play billing
 * queries and later overwrite the entitlement, so the Pro patch no-ops it.
 */
internal object T2sProConnectBillingFingerprint : Fingerprint(
    definingClass = "Ll/jd4;",
    name = "a",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Marks the entitlement as purchased after a verified purchase
 * (Ll/jd4;->b(Z)V); no-oped by the Pro patch so billing callbacks cannot
 * overwrite the forced purchased state.
 */
internal object T2sProSetPurchasedFingerprint : Fingerprint(
    definingClass = "Ll/jd4;",
    name = "b",
    parameters = listOf("Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Sets the entitlement to pending (Ll/jd4;->c()V); no-oped by the Pro patch.
 */
internal object T2sProSetPendingFingerprint : Fingerprint(
    definingClass = "Ll/jd4;",
    name = "c",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Sets the entitlement to not purchased (Ll/jd4;->d()V); no-oped by the Pro patch.
 */
internal object T2sProSetNotPurchasedFingerprint : Fingerprint(
    definingClass = "Ll/jd4;",
    name = "d",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * File/text banner ad host in 13.2.5 (Ll/cp). Lhesoft/T2S/file/module/ADFragment
 * overrides only i1()/k1() with the ad unit ca-app-pub-9064681363242992/9024478060;
 * g1(ZZ) builds the AdView fragment (Ll/u) whenever the banner should be shown.
 */
internal object T2sFileBannerAdShowFingerprint : Fingerprint(
    definingClass = "Ll/cp;",
    name = "g1",
    parameters = listOf("Z", "Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Dialog/EA banner ad host in 13.2.5 (Ll/cq). Lhesoft/T2S/typespeak/ADFragment
 * (ca-app-pub-9064681363242992/1834177662) and Ll/e (ca-app-pub-9064681363242992/1845835668,
 * attached by TtsEaDialog) override only i1()/k1(); cq's g1(ZZ) attaches the
 * "IADF" ad fragment.
 */
internal object T2sDialogBannerAdShowFingerprint : Fingerprint(
    definingClass = "Ll/cq;",
    name = "g1",
    parameters = listOf("Z", "Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Analytics event logger (Ll/gu1;->B(String)V): logs the selected TTS engine.
 */
internal object T2sAnalyticsTtsEngineFingerprint : Fingerprint(
    definingClass = "Ll/gu1;",
    name = "B",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Analytics event logger (Ll/gu1;->e(String,F)V): logs a TTS preference.
 */
internal object T2sAnalyticsPreferenceFingerprint : Fingerprint(
    definingClass = "Ll/gu1;",
    name = "e",
    parameters = listOf("Ljava/lang/String;", "F"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Analytics screen tracker (Ll/gu1;->r(Ll/n32;String;)V): forwards screens to
 * FirebaseAnalytics.setCurrentScreen.
 */
internal object T2sAnalyticsScreenFingerprint : Fingerprint(
    definingClass = "Ll/gu1;",
    name = "r",
    parameters = listOf("Ll/n32;", "Ljava/lang/String;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Analytics named event logger (Ll/gu1;->x(String,String,String;)V): logs
 * purchase actions and other named events.
 */
internal object T2sAnalyticsNamedEventFingerprint : Fingerprint(
    definingClass = "Ll/gu1;",
    name = "x",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Analytics event dispatcher (Ll/gu1;->z(Ll/im1;)V): sends the event built by f().
 */
internal object T2sAnalyticsDispatchEventFingerprint : Fingerprint(
    definingClass = "Ll/gu1;",
    name = "z",
    parameters = listOf("Ll/im1;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Analytics event-count observer (Ll/gu1$b;->k(Object)V). Once any event has
 * been recorded it calls setMeasurementEnabled(true), re-enabling collection
 * even though the manifest switches default it off.
 */
internal object T2sAnalyticsEnableObserverFingerprint : Fingerprint(
    definingClass = "Ll/gu1\$b;",
    name = "k",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Crashlytics/logger wrapper (Ll/iu1, implementing Ll/ew0). The constructor
 * installs an uncaught-exception handler that queues a "crashing" report and
 * flips the Crashlytics collection flag on, so the analytics patch stubs it.
 */
internal object T2sCrashlyticsInitFingerprint : Fingerprint(
    definingClass = "Ll/iu1;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object T2sCrashlyticsReportThrowableFingerprint : Fingerprint(
    definingClass = "Ll/iu1;",
    name = "b",
    parameters = listOf("Ljava/lang/Throwable;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object T2sCrashlyticsReportThrowableInternalFingerprint : Fingerprint(
    definingClass = "Ll/iu1;",
    name = "i",
    parameters = listOf("Ljava/lang/Throwable;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object T2sCrashlyticsLogFingerprint : Fingerprint(
    definingClass = "Ll/iu1;",
    name = "q",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object T2sCrashlyticsKeyValueFingerprint : Fingerprint(
    definingClass = "Ll/iu1;",
    name = "v",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object T2sCrashlyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Ll/iu1;",
    name = "w",
    parameters = listOf("Z"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Update-available drawer row observer (Ll/hl3;->M(Object)Object). Compares
 * the remote latest version code with the hardcoded build code (0x52e == 1326)
 * and inflates the "update available" row into the navigation drawer.
 */
internal object T2sUpdateBannerObserverFingerprint : Fingerprint(
    definingClass = "Ll/hl3;",
    name = "M",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Ll/hv2;" && reference.name == "a"
            } == true
        } == true
    },
)

/**
 * Remote latest-version check (Ll/o72;->a(Ll/lt0;)Ljava/lang/Object; suspend).
 * Fetches latest_version from the developer's GitHub Pages site, caches it for
 * 7 days in noBackupFilesDir/latest_version.json and parses it into Ll/hv2.
 */
internal object T2sUpdateCheckFingerprint : Fingerprint(
    definingClass = "Ll/o72;",
    name = "a",
    parameters = listOf("Ll/lt0;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        val methods = method.implementation?.instructions?.toList().orEmpty().mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? MethodReference
        }
        methods.any { it.definingClass == "Ll/m70;" } &&
            methods.any { it.definingClass == "Ll/yz3;" && it.name == "a" }
    },
)

/**
 * Firebase Installations HTTP request builder (Ll/pu1;->c(String,URL)HttpURLConnection).
 * Computes the package signing certificate's SHA-1 hex digest and sends it as
 * the X-Android-Cert header alongside X-Android-Package and X-Goog-Api-Key.
 * Pinned by both the header and digest algorithm literals.
 */
internal object T2sFirebaseCertHeaderFingerprint : Fingerprint(
    definingClass = "Ll/pu1;",
    name = "c",
    parameters = listOf("Ljava/lang/String;", "Ljava/net/URL;"),
    returnType = "Ljava/net/HttpURLConnection;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        val strings = method.implementation?.instructions?.toList().orEmpty().mapNotNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        }.toSet()
        "X-Android-Cert" in strings && "SHA1" in strings
    },
)

/**
 * Speaking text process activity (TextProcessSettingsActivity.onCreate):
 * installs the shared rule-search context before the Compose fragment is
 * created.
 */
internal object T2sTextProcessSettingsCreateFingerprint : Fingerprint(
    definingClass = "Lhesoft/T2S/tts/settings/textprocess/TextProcessSettingsActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Speaking text process Compose content (Ll/uv5;->f(Ll/uv5;Ll/fn0;I)V).
 * Builds the pre-made/custom rule LazyColumn content lambda (Ll/rw5).
 */
internal object T2sRuleScreenContentFingerprint : Fingerprint(
    definingClass = "Ll/uv5;",
    name = "f",
    parameters = listOf("Ll/uv5;", "Ll/fn0;", "I"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Rule list content lambda (Ll/rw5;->M(Object)Object): emits the pre-made
 * header, pre-made rows, custom header, empty state and custom rows.
 */
internal object T2sRuleListFingerprint : Fingerprint(
    definingClass = "Ll/rw5;",
    name = "M",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Custom rules section header trailing content (Ll/uv5;->e(Ll/uv5;Ll/xo4;Ll/fn0;I)V):
 * renders the overflow menu (3-dot) button at the end of the "Custom rules"
 * header row; patched to render the search field right before the button,
 * between the "Custom rules" title and the 3-dot menu.
 */
internal object T2sRuleCustomHeaderTrailingFingerprint : Fingerprint(
    definingClass = "Ll/uv5;",
    name = "e",
    parameters = listOf("Ll/uv5;", "Ll/xo4;", "Ll/fn0;", "I"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Custom rule row lambda (Ll/qw5;->S(Object,Object,Object,Object)Object):
 * renders each row and reads the custom rule list size twice for the
 * last-row divider.
 */
internal object T2sCustomRowLambdaFingerprint : Fingerprint(
    definingClass = "Ll/qw5;",
    name = "S",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Pre-made rule row lambda (Ll/ow5;->S(Object,Object,Object,Object)Object):
 * renders each pre-made row and reads the pre-made list size twice for the
 * last-row divider.
 */
internal object T2sPremadeRowLambdaFingerprint : Fingerprint(
    definingClass = "Ll/ow5;",
    name = "S",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Pre-made rule row content lambda (Ll/gw5;->i0(Object,Object)Object):
 * resolves the title/summary strings and emits the toggle row.
 */
internal object T2sPremadeRowContentFingerprint : Fingerprint(
    definingClass = "Ll/gw5;",
    name = "i0",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Shared rule row composable (Ll/ta;->a(String,String,o52,o52,fn0,I)V):
 * builds the HTML text lambda for custom rule rows (Ll/xw5) and the
 * edit/remove icon buttons.
 */
internal object T2sRuleRowComposableFingerprint : Fingerprint(
    definingClass = "Ll/ta;",
    name = "a",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ll/o52;", "Ll/o52;", "Ll/fn0;", "I"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Rule-container dispatcher (Ll/sx5;->l(Ll/ja4;)V). The base class of the
 * custom-rule container (Ll/hg6) and the two built-in containers (Ll/dn2,
 * Ll/o84); patched to route custom rules through T2sRuleEngine.
 */
internal object T2sRuleContainerDispatchFingerprint : Fingerprint(
    definingClass = "Ll/sx5;",
    name = "l",
    parameters = listOf("Ll/ja4;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Rule test action (TextProcessEditVMImpl.J1(String)). Called by the Test
 * button in the rule edit screen; patched to write a full rule-set preview
 * report into the test output LiveData before speaking the test text.
 */
internal object T2sRuleEditTestFingerprint : Fingerprint(
    definingClass = "Lhesoft/T2S/tts/settings/textprocess/TextProcessEditVMImpl;",
    name = "J1",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * TTS engine init listener constructor (Ll/gh5$a;-><init>(Ll/gh5;Ll/dh5$a;)V).
 * Receives the engine wrapper and the init-result callback; patched to store
 * the callback on Ll/gh5 so the timeout watchdog can fail and tear down an
 * engine stuck in initialization.
 */
internal object T2sTtsInitListenerFingerprint : Fingerprint(
    definingClass = "Ll/gh5\$a;",
    name = "<init>",
    parameters = listOf("Ll/gh5;", "Ll/dh5\$a;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

/**
 * Speech engine init watchdog callback (Ll/gj5$a;->M(Object)Object). Runs
 * after the 5-second init timeout and invokes Ll/gj5;->o() to notify timeout
 * listeners; patched to route through T2sTtsInit.onEngineInitTimeout.
 */
internal object T2sTtsInitTimeoutFingerprint : Fingerprint(
    definingClass = "Ll/gj5\$a;",
    name = "M",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Ll/gj5;" && reference.name == "o"
        } == true
    },
)

