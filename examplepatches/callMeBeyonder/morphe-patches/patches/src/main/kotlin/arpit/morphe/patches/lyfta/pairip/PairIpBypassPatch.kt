package arpit.morphe.patches.lyfta.pairip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import java.util.Base64

/*
 * =============================================================================
 * PAIRIP NEUTRALIZATION — RE-SIGNED SIDELOAD ONLY
 * =============================================================================
 *
 * Lyfta 1.628 ships with Google Play PairIP (Variant C, full DEX VM): signature
 * and Play licence checks plus a native VM that materializes relocated string
 * literals in 32 "holder" classes and owns 20 virtualized lifecycle methods.
 * A re-signed sideload has no Play-provisioned keystore key and fails every
 * check (throwing `SignatureCheck$SignatureTamperedException` or crashing in
 * `libpairipcore`), so the VM has to be disabled and everything it would have
 * produced restored from the capture:
 *
 * - 1,339 static `String` fields across 32 holder classes, captured from the
 *   genuine Play-signed 1.628 build (`resources/lyfta/depairip_strings.tsv`,
 *   holder list `analysis/lyfta/notes/holder_classes.json`), restored via
 *   synthetic `<clinit>`s on the holders.
 * - 20 virtualized lifecycle methods across 18 activity/service/receiver
 *   classes, replaced with the in-DEX `$<suffix>` super-call thunks PairIP left
 *   behind (they survive as static synthetics) or a safe default return where
 *   no thunk exists.
 * - `VMRunner.<clinit>` / `VMRunner.invoke` / `StartupLauncher.launch`
 *   disabled so `libpairipcore` is never loaded and the 22 VM call sites
 *   become no-ops.
 * - `SignatureCheck.verifyIntegrity` and `LicenseClient.checkLicense`
 *   neutralized.
 *
 * NEVER apply this under root + mount: there the genuine Play-signed install
 * stays underneath, the VM runs and must keep running. The mount path uses the
 * separate "Unlock Premium (Root)" patch, which has no PairIP dependency.
 */

private const val VM_RUNNER = "Lcom/pairip/VMRunner;"
private const val STARTUP_LAUNCHER = "Lcom/pairip/StartupLauncher;"

private const val CONTEXT = "Landroid/content/Context;"
private const val INTENT = "Landroid/content/Intent;"
private const val BUNDLE = "Landroid/os/Bundle;"

/**
 * Escapes a value for a smali string literal.
 */
private fun escapeSmali(value: String): String = buildString {
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (ch.code < 0x20) append("\\u%04x".format(ch.code)) else append(ch)
        }
    }
}

/**
 * Restores the string literals PairIP's VM would have written into holder fields.
 *
 * The TSV is `class<TAB>field<TAB>base64(value)`, captured from the genuine
 * Play-signed 1.628 build (all 1,339 values across 32 holder classes). Each holder
 * gets a synthetic `<clinit>` that seeds its static String fields, so consumers see
 * the real values with the VM disabled.
 */
internal fun BytecodePatchContext.restorePairIpStrings(resource: String) {
    val stream = object {}.javaClass.getResourceAsStream(resource)
        ?: error("Missing resource $resource")

    val entries = stream.bufferedReader(Charsets.UTF_8).use { it.readLines() }
        .filter { it.isNotBlank() }
        .map { line ->
            val parts = line.split('\t')
            check(parts.size == 3) { "Malformed depairip row: $line" }
            Triple(parts[0], parts[1], parts[2])
        }
        .groupBy { it.first }

    for ((type, rows) in entries) {
        val holder = mutableClassDefByOrNull(type) ?: error("PairIP holder $type not found")
        check(holder.methods.none { it.name == "<clinit>" }) {
            "$type already has a <clinit>; cannot seed PairIP strings."
        }

        val body = buildString {
            for ((_, field, encoded) in rows) {
                check(holder.fields.any { it.name == field }) { "Missing field $type->$field" }
                val value = String(Base64.getDecoder().decode(encoded), Charsets.UTF_8)
                append("const-string v0, \"")
                append(escapeSmali(value))
                append("\"\n")
                append("sput-object v0, $type->$field:Ljava/lang/String;\n")
            }
            append("return-void")
        }

        val clinit = ImmutableMethod(
            type,
            "<clinit>",
            emptyList(),
            "V",
            AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
            null,
            null,
            ImmutableMethodImplementation(1, emptyList(), null, null),
        ).toMutable()

        holder.methods.add(clinit)
        clinit.addInstructions(0, body)
    }
}

/**
 * Replaces the 20 VM-virtualized method stubs with their in-DEX equivalents.
 *
 * PairIP left every virtualized lifecycle override as a body that invokes its
 * static `$<suffix>` helper on the same class (which pairs the activity/service
 * with its super call). With the VM dead those helpers still resolve in the DEX,
 * so calling them restores the original lifecycle chain; where no helper exists
 * (`onBind`, `onStartCommand`, receiver callbacks) a safe default return is used.
 *
 * Four stubs need more than the bare super thunk: `Lle0.onCreate`/`onDestroy`
 * re-inline the authentic bodies the VM virtualized (DataBinding inflation,
 * content view, predictive-back registration/cleanup, analytics/referrer
 * helpers), and `MainActivity`/`HomeActivity.onCreate` first run the AndroidX
 * SplashScreen impl (`Lgzb.<init>` + `A()`), which swaps the manifest splash
 * theme for `postSplashScreenTheme` via `setTheme` before `super.onCreate` —
 * without it AppCompat crashes on the splash theme in `onPostCreate`.
 *
 * Every stub keeps its original unreachable code after the injected return.
 */
private fun BytecodePatchContext.devirtualizePairIpMethods() {
    data class Stub(
        val type: String,
        val name: String,
        val returnType: String,
        val params: List<String>,
        val body: String,
    )

    val stubs = listOf(
        // Lle0 (base activity): super thunk plus the authentic onCreate/onDestroy
        // bodies (verified against smali): inflate the DataBinding for abstract
        // p(), set the content view, run the v()/z() helpers, wire predictive-back
        // callbacks, and screen the launch intent through analytics b.g()
        // (which null-guards its Intent argument).
        Stub(
            "Lle0;", "onCreate", "V", listOf(BUNDLE),
            """
            invoke-static {p0, p1}, Lle0;->onCreate${'$'}GaGRLmnh(Landroidx/fragment/app/w;Landroid/os/Bundle;)V
            invoke-virtual {p0}, Lle0;->p()I
            move-result v0
            invoke-virtual {p0}, Landroid/app/Activity;->getLayoutInflater()Landroid/view/LayoutInflater;
            move-result-object v1
            const/4 v2, 0x0
            const/4 v3, 0x0
            invoke-static {v1, v0, v2, v3}, Lr13;->b(Landroid/view/LayoutInflater;ILandroid/view/ViewGroup;Z)Lbkd;
            move-result-object v0
            iput-object v0, p0, Lle0;->binding:Lbkd;
            invoke-virtual {v0}, Lbkd;->h()Landroid/view/View;
            move-result-object v0
            invoke-virtual {p0, v0}, Lgw;->setContentView(Landroid/view/View;)V
            invoke-static {p0}, Lle0;->v(Lle0;)V
            invoke-static {p0}, Lle0;->z(Lle0;)V
            invoke-virtual {p0}, Landroidx/fragment/app/w;->h()Lkc5;
            move-result-object v0
            check-cast v0, Landroidx/fragment/app/c0;
            iget-object v1, p0, Lle0;->predictiveBackCallbacks:Lle0${'$'}c;
            const/4 v2, 0x1
            invoke-static {v0, v1, v2}, Lle0;->b0${'$'}FjfkYRyN(Landroidx/fragment/app/c0;Lfc5;Z)V
            invoke-virtual {p0}, Landroidx/fragment/app/w;->h()Lkc5;
            move-result-object v0
            check-cast v0, Landroidx/fragment/app/c0;
            iget-object v0, v0, Landroidx/fragment/app/c0;->o:Ljava/util/ArrayList;
            iget-object v1, p0, Lle0;->predictiveBackStackListener:Lhc5;
            invoke-static {v0, v1}, Lle0;->add${'$'}8ATyjnQg(Ljava/util/ArrayList;Ljava/lang/Object;)Z
            invoke-static {p0}, Lle0;->getOnBackPressedDispatcher${'$'}Dwn7zOe6(Lo82;)Lzy8;
            move-result-object v0
            iget-object v1, p0, Lle0;->onBackPressedCallback:Lle0${'$'}b;
            invoke-static {v0, p0, v1}, Lle0;->a${'$'}ENhJJnu9(Lzy8;Landroidx/lifecycle/LifecycleOwner;Lty8;)V
            invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
            move-result-object v0
            invoke-static {v0}, Lcom/lyfta/app/core/analytics/b;->g(Landroid/content/Intent;)V
            return-void
            """.trimIndent(),
        ),
        Stub(
            "Lle0;", "onDestroy", "V", emptyList(),
            """
            invoke-virtual {p0}, Landroidx/fragment/app/w;->h()Lkc5;
            move-result-object v0
            check-cast v0, Landroidx/fragment/app/c0;
            iget-object v1, p0, Lle0;->predictiveBackCallbacks:Lle0${'$'}c;
            invoke-static {v0, v1}, Lle0;->q0${'$'}RJTSQqsG(Landroidx/fragment/app/c0;Lfc5;)V
            invoke-virtual {p0}, Landroidx/fragment/app/w;->h()Lkc5;
            move-result-object v0
            check-cast v0, Landroidx/fragment/app/c0;
            iget-object v0, v0, Landroidx/fragment/app/c0;->o:Ljava/util/ArrayList;
            iget-object v1, p0, Lle0;->predictiveBackStackListener:Lhc5;
            invoke-static {v0, v1}, Lle0;->remove${'$'}o6AkugSP(Ljava/util/ArrayList;Ljava/lang/Object;)Z
            iget-object v0, p0, Lle0;->referrerClient:Lcom/android/installreferrer/api/InstallReferrerClient;
            if-eqz v0, :cond_cmp_skip_unregister
            invoke-static {v0}, Lle0;->a${'$'}u3pJdytj(Lcom/android/installreferrer/api/InstallReferrerClient;)V
            :cond_cmp_skip_unregister
            invoke-static {p0}, Lle0;->onDestroy${'$'}ZYubDNLl(Lgw;)V
            return-void
            """.trimIndent(),
        ),
        // ProfileInstallReceiver: receiver callback, no helper thunk.
        Stub(
            "Landroidx/profileinstaller/ProfileInstallReceiver;", "onReceive", "V",
            listOf(CONTEXT, INTENT), "return-void",
        ),
        // HomeActivity lifecycle overrides. onCreate first installs the
        // SplashScreen theme (before the super thunk reaches Lle0.onCreate),
        // then registers the bottom-bar fragment callbacks + back-stack
        // listener (both removed again in the surviving onDestroy body).
        // onStart re-inlines the one-shot returnFeedToTop feed scroll; onStop
        // stays a bare super thunk. The authentic API-34 screen-capture
        // registration (Lt46 analytics logging) is deliberately omitted: on
        // the HOME→PiP path onStop does not fire between two onStarts, so the
        // cached callback double-registers and crashes onStart.
        Stub(
            "Lcom/lyfta/HomeActivity;", "onCreate", "V", listOf(BUNDLE),
            """
            new-instance v0, Lgzb;
            invoke-direct {v0, p0}, Lgzb;-><init>(Lle0;)V
            invoke-virtual {v0}, Lgzb;->A()V
            invoke-static {p0, p1}, Lcom/lyfta/HomeActivity;->onCreate${'$'}lypHLcPR(Lle0;Landroid/os/Bundle;)V
            invoke-virtual {p0}, Landroidx/fragment/app/w;->h()Lkc5;
            move-result-object v0
            check-cast v0, Landroidx/fragment/app/c0;
            iget-object v1, p0, Lcom/lyfta/HomeActivity;->bottomBarLifecycleCallbacks:Lcom/lyfta/HomeActivity${'$'}c;
            const/4 v2, 0x0
            invoke-virtual {v0, v1, v2}, Landroidx/fragment/app/c0;->b0(Lfc5;Z)V
            invoke-virtual {p0}, Landroidx/fragment/app/w;->h()Lkc5;
            move-result-object v0
            check-cast v0, Landroidx/fragment/app/c0;
            iget-object v0, v0, Landroidx/fragment/app/c0;->o:Ljava/util/ArrayList;
            iget-object v1, p0, Lcom/lyfta/HomeActivity;->backStackChangeListener:Lhc5;
            invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            return-void
            """.trimIndent(),
        ),
        Stub(
            "Lcom/lyfta/HomeActivity;", "onStart", "V", emptyList(),
            """
            invoke-static {p0}, Lcom/lyfta/HomeActivity;->onStart${'$'}mlfqW8Q0(Lgw;)V
            iget-boolean v0, p0, Lcom/lyfta/HomeActivity;->returnFeedToTop:Z
            if-eqz v0, :feed_done
            const/4 v0, 0x0
            iput-boolean v0, p0, Lcom/lyfta/HomeActivity;->returnFeedToTop:Z
            invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
            move-result-object v0
            invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
            move-result-object v0
            new-instance v1, Ls46;
            const/4 v2, 0x1
            invoke-direct {v1, p0, v2}, Ls46;-><init>(Lcom/lyfta/HomeActivity;B)V
            invoke-virtual {v0, v1}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z
            :feed_done
            return-void
            """.trimIndent(),
        ),
        Stub(
            "Lcom/lyfta/HomeActivity;", "onStop", "V", emptyList(),
            "invoke-static {p0}, Lcom/lyfta/HomeActivity;->" +
                "onStop\$FmRm9BXW(Lgw;)V\nreturn-void",
        ),
        // MainActivity: SplashScreen install before the super thunk (see
        // HomeActivity), then the routing logic q(getIntent()) that
        // onNewIntent already runs after super + setIntent.
        Stub(
            "Lcom/lyfta/MainActivity;", "onCreate", "V", listOf(BUNDLE),
            """
            new-instance v0, Lgzb;
            invoke-direct {v0, p0}, Lgzb;-><init>(Lle0;)V
            invoke-virtual {v0}, Lgzb;->A()V
            invoke-static {p0, p1}, Lcom/lyfta/MainActivity;->onCreate${'$'}WwBATwXu(Lle0;Landroid/os/Bundle;)V
            invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
            move-result-object v0
            invoke-virtual {p0, v0}, Lcom/lyfta/MainActivity;->q(Landroid/content/Intent;)V
            return-void
            """.trimIndent(),
        ),
        // MyApplication: super thunk, SessionManager init, lifecycle callbacks,
        // then the two applicationScope launches the VM used to dispatch from
        // onCreate (their coroutine classes are orphans in smali): Lnn8 billing
        // init, Lln8 auth-token warm-up. Lln8 must launch after Lvdb$a.b(p0)
        // above — it reaches Lvdb$a.a(), which throws while the SessionManager
        // is unset; applicationScope is SupervisorJob + IO, so launch order and
        // async dispatch both keep it safe.
        Stub(
            "Lcom/lyfta/MyApplication;", "onCreate", "V", emptyList(),
            """
            invoke-static {p0}, Lcom/lyfta/MyApplication;->onCreate${'$'}JP9J3bBt(Landroid/app/Application;)V
            sget-object v0, Lvdb;->Companion:Lvdb${'$'}a;
            invoke-virtual {v0, p0}, Lvdb${'$'}a;->b(Landroid/content/Context;)V
            new-instance v0, Lih7;
            invoke-direct {v0}, Lih7;-><init>()V
            invoke-virtual {p0, v0}, Landroid/app/Application;->registerActivityLifecycleCallbacks(Landroid/app/Application${'$'}ActivityLifecycleCallbacks;)V
            iget-object v0, p0, Lcom/lyfta/MyApplication;->applicationScope:Lkotlinx/coroutines/CoroutineScope;
            new-instance v3, Lnn8;
            const/4 v4, 0x0
            invoke-direct {v3, p0, v4}, Lnn8;-><init>(Lcom/lyfta/MyApplication;Lmm2;)V
            sget-object v1, Lcu3;->a:Lcu3;
            sget-object v2, Lkotlinx/coroutines/CoroutineStart;->DEFAULT:Lkotlinx/coroutines/CoroutineStart;
            invoke-static {v0, v1, v2, v3}, Lkotlinx/coroutines/BuildersKt;->launch(Lkotlinx/coroutines/CoroutineScope;Lls2;Lkotlinx/coroutines/CoroutineStart;Lym5;)Lkotlinx/coroutines/Job;
            iget-object v0, p0, Lcom/lyfta/MyApplication;->applicationScope:Lkotlinx/coroutines/CoroutineScope;
            new-instance v3, Lln8;
            const/4 v4, 0x0
            invoke-direct {v3, p0, v4}, Lln8;-><init>(Lcom/lyfta/MyApplication;Lmm2;)V
            sget-object v1, Lcu3;->a:Lcu3;
            sget-object v2, Lkotlinx/coroutines/CoroutineStart;->DEFAULT:Lkotlinx/coroutines/CoroutineStart;
            invoke-static {v0, v1, v2, v3}, Lkotlinx/coroutines/BuildersKt;->launch(Lkotlinx/coroutines/CoroutineScope;Lls2;Lkotlinx/coroutines/CoroutineStart;Lym5;)Lkotlinx/coroutines/Job;
            return-void
            """.trimIndent(),
        ),
        // SyncWorkoutService: helper returns the START_* result code.
        Stub(
            "Lcom/lyfta/services/SyncWorkoutService;", "onStartCommand", "I",
            listOf(INTENT, "I", "I"),
            "invoke-static/range {p0 .. p3}, Lcom/lyfta/services/SyncWorkoutService;->" +
                "onStartCommand\$vgUAdOZH(Landroidx/lifecycle/LifecycleService;" +
                "Landroid/content/Intent;II)I\nmove-result v0\nreturn v0",
        ),
        // LiveWorkoutNotificationService: START_NOT_STICKY.
        Stub(
            "Lcom/lyfta/services/LiveWorkoutNotificationService;", "onStartCommand", "I",
            listOf(INTENT, "I", "I"),
            "const/4 v0, 0x2\nreturn v0",
        ),
        // Lzw receiver.
        Stub(
            "Lzw;", "onReceive", "V", listOf(CONTEXT, INTENT), "return-void",
        ),
        // Play Billing proxy activities.
        Stub(
            "Lcom/android/billingclient/api/ProxyBillingActivity;", "onCreate", "V",
            listOf(BUNDLE),
            "invoke-static {p0, p1}, Lcom/android/billingclient/api/ProxyBillingActivity;->" +
                "onCreate\$2VfWW0ql(Landroid/app/Activity;Landroid/os/Bundle;)V\nreturn-void",
        ),
        Stub(
            "Lcom/android/billingclient/api/ProxyBillingActivityV2;", "onCreate", "V",
            listOf(BUNDLE),
            "invoke-static {p0, p1}, Lcom/android/billingclient/api/ProxyBillingActivityV2;->" +
                "onCreate\$u9753Mje(Lo82;Landroid/os/Bundle;)V\nreturn-void",
        ),
        // Billing receiver.
        Stub(
            "Lcom/android/billingclient/api/zzy;", "onReceive", "V",
            listOf(CONTEXT, INTENT), "return-void",
        ),
        // GMS sign-in hub activity.
        Stub(
            "Lcom/google/android/gms/auth/api/signin/internal/SignInHubActivity;",
            "onCreate", "V", listOf(BUNDLE),
            "invoke-static {p0, p1}, " +
                "Lcom/google/android/gms/auth/api/signin/internal/SignInHubActivity;->" +
                "onCreate\$hJR9Hl0e(Landroidx/fragment/app/w;Landroid/os/Bundle;)V\nreturn-void",
        ),
        // WearableListenerService: unbound, return null binder.
        Stub(
            "Lcom/google/android/gms/wearable/WearableListenerService;", "onBind",
            "Landroid/os/IBinder;", listOf(INTENT),
            "const/4 v0, 0x0\nreturn-object v0",
        ),
        // Remaining receiver callbacks.
        Stub(
            "Lcna;", "onReceive", "V", listOf(CONTEXT, INTENT), "return-void",
        ),
        Stub(
            "Llh5\$b;", "onReceive", "V", listOf(CONTEXT, INTENT), "return-void",
        ),
        Stub(
            "Lui0\$e;", "onReceive", "V", listOf(CONTEXT, INTENT), "return-void",
        ),
        Stub(
            "Lui0\$f;", "onReceive", "V", listOf(CONTEXT, INTENT), "return-void",
        ),
    )

    check(stubs.size == 20) { "Expected 20 PairIP method stubs, got ${stubs.size}." }

    for (stub in stubs) {
        val holder = mutableClassDefByOrNull(stub.type)
            ?: error("Missing PairIP method consumer ${stub.type}")
        val method = holder.methods.firstOrNull {
            it.name == stub.name &&
                it.returnType == stub.returnType &&
                it.parameterTypes.map(CharSequence::toString) == stub.params
        } ?: error(
            "Missing PairIP stub ${stub.type}->${stub.name}(" +
                "${stub.params.joinToString("")})${stub.returnType}"
        )

        // WithLabels so the branch label inside Lle0.onDestroy resolves.
        method.addInstructionsWithLabels(0, stub.body)
    }
}

/**
 * Disables PairIP for a re-signed sideload and restores what the VM would have produced.
 *
 * Called from "Unlock Premium (Sideload)" only. Must not run for the root + mount
 * patch: there PairIP's VM works and has to keep running.
 */
internal fun BytecodePatchContext.pairIpSideloadBypass() {
    // 1. Never load libpairipcore.
    val vmRunner = mutableClassDefByOrNull(VM_RUNNER)
        ?: error("PairIP VMRunner class not found.")
    val vmClinit = vmRunner.methods.firstOrNull {
        it.name == "<clinit>" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: error("PairIP VMRunner.<clinit>()V not found.")
    vmClinit.returnEarly()

    // 2. VM entry point returns null; every call site discards it or handles null.
    val vmInvoke = vmRunner.methods.firstOrNull {
        it.name == "invoke" &&
            it.returnType == "Ljava/lang/Object;" &&
            it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "[Ljava/lang/Object;")
    } ?: error("PairIP VMRunner.invoke(String, Object[]) not found.")
    vmInvoke.returnEarly(null as Void?)

    // 3. Startup VM program (redundant after invoke no-op, makes intent explicit).
    val startupLauncher = mutableClassDefByOrNull(STARTUP_LAUNCHER)
        ?: error("PairIP StartupLauncher class not found.")
    val launch = startupLauncher.methods.firstOrNull {
        it.name == "launch" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: error("PairIP StartupLauncher.launch()V not found.")
    launch.returnEarly()

    // 4. Signature / licence gates.
    SignatureCheckVerifyIntegrityFingerprint.method.returnEarly()
    LicenseClientCheckLicenseFingerprint.method.returnEarly()

    // 5. Restore the VM-relocated string literals captured from the genuine build.
    restorePairIpStrings("/lyfta/depairip_strings.tsv")

    // 6. Replace the VM-virtualized lifecycle stubs with in-DEX helper thunks/defaults.
    devirtualizePairIpMethods()
}
