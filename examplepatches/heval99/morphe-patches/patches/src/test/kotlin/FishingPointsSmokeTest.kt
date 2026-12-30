import app.template.patches.fishingpoints.misc.rating.RATE_ELIGIBLE
import app.template.patches.fishingpoints.misc.rating.REVIEW_FACTORY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile

private const val PKG = "com.gregacucnik.fishingpoints"
private const val APP_CLASS = "Lcom/gregacucnik/fishingpoints/AppClass;"
private const val WELCOME_ACTIVITY = "Lcom/gregacucnik/fishingpoints/onboarding/WelcomeActivity;"
private const val SIGNATURE_SHA1 = "0e6e3acf6b52462299401dd92c76e77043c0fe42"
private const val ADMOB_APP_ID = "ca-app-pub-5568998715422879~6879119544"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val ADJUST = "Lcom/adjust/sdk/Adjust;"

private fun Method.hasString(value: String) = instructions().any { it.stringRef() == value }
private fun FieldReference.sameAs(other: FieldReference) =
    definingClass == other.definingClass && name == other.name && type == other.type

/** The patched counterpart (same class, name, parameters and return type) of a stock method. */
private fun List<ClassDef>.patchedOf(stock: Method): Method =
    single { it.type == stock.definingClass }.methods.single {
        it.name == stock.name && it.returnType == stock.returnType && it.params() == stock.params()
    }

class FishingPointsSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Fishing Points unlocks premium, removes ads, disables telemetry, spoofs the signature and routes to MicroG RE`() {
        assertEquals(true, app.template.patches.fishingpoints.misc.rating.disableRatingPromptsPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/fishingpoints/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Every target is identified in the UNPATCHED app, the way the patches find it (patched
        // bodies no longer show the shapes), then asserted in the patched output.
        val stock: List<ClassDef> = ZipFile(apk).use { zip ->
            zip.entries().asSequence()
                .filter { Regex("classes\\d*\\.dex").matches(it.name) }
                .flatMap { entry ->
                    val bytes = zip.getInputStream(entry).use { it.readBytes() }
                    DexBackedDexFile(Opcodes.forApi(36), ByteBuffer.wrap(bytes)).classes.asSequence()
                }
                .toList()
        }
        val stockByType = stock.associateBy { it.type }
        val stockMethods = stock.asSequence().flatMap { it.methods.asSequence() }

        // Enable Premium: the AppClass aggregates that OR the subscription tiers.
        val original = stockByType.getValue(APP_CLASS)
        val aggregates = original.methods.filter { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.instructions().count { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                    (insn.opcode == Opcode.IGET_BOOLEAN && (ref as? FieldReference)?.definingClass == APP_CLASS) ||
                        (insn.opcode == Opcode.INVOKE_VIRTUAL && (ref as? MethodReference)?.let {
                            it.definingClass == APP_CLASS && it.returnType == "Z" && it.parameterTypes.isEmpty()
                        } == true)
                } >= 3
        }.map { it.name }
        // ad gate (fields OR getters), main premium gate (four tiers), paid-tier gate (three).
        assertTrue(aggregates.size >= 3, "expected >= 3 premium aggregates, found $aggregates")

        // Disable ads: the SDK-init coroutine holds the AdMob app ID; its outer instance is the ad
        // manager, whose SDK starter launches it after a 60 s postDelayed, and whose consent entry
        // calls the consent manager's (Activity, Function1)V that runs requestConsentInfoUpdate.
        val coroutine = stockMethods.single { it.name == "invokeSuspend" && it.hasString(ADMOB_APP_ID) }.definingClass
        val managerType = stockByType.getValue(coroutine).methods.filter { it.name == "<init>" }
            .flatMap { it.params() }.filter { it.startsWith("L") && it != "Lkotlin/coroutines/Continuation;" }
            .distinct().single()
        val manager = stockByType.getValue(managerType)
        val starter = manager.methods.single { method ->
            method.returnType == "V" && method.parameterTypes.isEmpty() &&
                method.instructions().any { it.methodRef()?.let { c -> c.definingClass == "Landroid/os/Handler;" && c.name == "postDelayed" } == true } &&
                method.instructions().any {
                    it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == coroutine
                }
        }
        val consentEntry = manager.methods.single { method ->
            method.returnType == "V" && method.params() == listOf(ACTIVITY) &&
                method.instructions().any { insn ->
                    val call = insn.methodRef() ?: return@any false
                    call.returnType == "V" && call.parameterTypes.map(CharSequence::toString) == listOf(ACTIVITY, FUNCTION1) &&
                        stockByType[call.definingClass]?.methods?.any { target ->
                            target.name == call.name && target.params() == listOf(ACTIVITY, FUNCTION1) &&
                                target.instructions().any { it.methodRef()?.name == "requestConsentInfoUpdate" }
                        } == true
                }
        }

        // Disable telemetry, Amplitude: the opt-out flag read after the logEvent's log line, and every
        // instance method (logEvent, upload) that reads it, with the stock read position and register.
        val amplitudeLogEvent = stockMethods.single { method ->
            method.returnType == "J" && method.instructions().any { it.stringRef()?.startsWith("Logged event to Amplitude") == true }
        }
        val logCode = amplitudeLogEvent.instructions()
        val logLine = logCode.indexOfFirst { it.stringRef()?.startsWith("Logged event to Amplitude") == true }
        val optOut = logCode.drop(logLine + 1).first { it.opcode == Opcode.IGET_BOOLEAN }.fieldRef()!!
        assertEquals(amplitudeLogEvent.definingClass, optOut.definingClass, "Amplitude opt-out flag is not on the client")
        val optOutReads = stockByType.getValue(optOut.definingClass).methods.filter { method ->
            !method.isStatic() && method.name != "<init>" &&
                method.instructions().any { it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef()?.sameAs(optOut) == true }
        }.associateWith { method ->
            method.instructions().withIndex()
                .filter { (_, insn) -> insn.opcode == Opcode.IGET_BOOLEAN && insn.fieldRef()?.sameAs(optOut) == true }
                .map { (index, insn) -> index to (insn as TwoRegisterInstruction).registerA }
        }
        assertTrue(optOutReads.size >= 2 && amplitudeLogEvent in optOutReads, "expected logEvent + upload to read $optOut, found ${optOutReads.keys.map { it.name }}")

        // Disable telemetry, Facebook: the auto-log decision, the advertiser-ID getter (by the field the
        // UserSettingsManager <clinit> stores for its key), the core logEvent and the install ping.
        val autoLogDecision = stockMethods.single { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.hasString("auto_log_app_events_enabled") && method.hasString("auto_log_app_events_default")
        }
        val settingsInit = stockMethods.single { method ->
            method.name == "<clinit>" && method.hasString("com.facebook.sdk.AutoLogAppEventsEnabled") &&
                method.hasString("com.facebook.sdk.AdvertiserIDCollectionEnabled")
        }
        val settingsCode = settingsInit.instructions()
        val advertiserField = settingsCode.drop(settingsCode.indexOfFirst { it.stringRef() == "com.facebook.sdk.AdvertiserIDCollectionEnabled" } + 1)
            .first { it.opcode == Opcode.SPUT_OBJECT }.fieldRef()!!
        val advertiserGetter = stockByType.getValue(settingsInit.definingClass).methods.single { method ->
            method.isStatic() && method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.instructions().any { it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.sameAs(advertiserField) == true }
        }
        val fbLogEvent = stockMethods.single { method ->
            !method.isStatic() && method.returnType == "V" && method.hasString("app_events_killswitch") &&
                method.params().take(5) == listOf("Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;")
        }
        val fbPublishInstall = stockMethods.single { method ->
            method.isStatic() && method.returnType == "V" && method.hasString("app_events_killswitch") &&
                method.params() == listOf("Landroid/content/Context;", "Ljava/lang/String;")
        }

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = PKG, version = "4.8.3",
            patchNames = setOf("Enable Premium", "Disable ads", "Disable telemetry", "Spoof signature", "GmsCore support", "Disable rating prompts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val patched = classes.single { it.type == APP_CLASS }
        for (name in aggregates) {
            assertForcedBoolean(patched.method(name, emptyList()), expected = true, label = "AppClass.$name()")
        }

        // Disable rating prompts: the check in front of both prompts, and the Play sheet the main screen opens itself.
        val check = classes.theMethod("rating check") { RATE_ELIGIBLE in it.strings() }
        assertInserted("rating check", check, mapOf(0 to listOf("return-void")))
        val playSheet = classes.theMethod("Play rating sheet") { m ->
            m.definingClass == check.definingClass && m.instructions().any { it.methodRef()?.definingClass == REVIEW_FACTORY }
        }
        assertInserted("Play rating sheet", playSheet, mapOf(0 to listOf("return-void")))
        // The star dialog is opened behind the check only.
        val dialog = classes.theMethod("star dialog") { m ->
            m.definingClass == check.definingClass && m.instructions().any { it.methodRef()?.let { ref -> ref.name == "show" && ref.params().firstOrNull() == check.params().first() } == true }
        }
        val callers = classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.methodRef()?.let { ref -> ref.definingClass == dialog.definingClass && ref.name == dialog.name && ref.params() == dialog.params() } == true } }
        assertEquals(listOf(check.name), callers.map { it.name }, "callers of the star dialog")

        // Disable ads: the consent entry and the SDK starter return at once, so the placements stay
        // on their "waiting for consent/SDK init" path; Audience Network's auto-init provider is off.
        assertReturnsEarlyVoid(classes.patchedOf(starter), "ad SDK starter ${starter.definingClass}->${starter.name}")
        assertReturnsEarlyVoid(classes.patchedOf(consentEntry), "ad consent entry ${consentEntry.definingClass}->${consentEntry.name}")
        assertForcedBoolean(
            classes.single { it.type == "Lcom/facebook/ads/AudienceNetworkContentProvider;" }.method("onCreate", emptyList()),
            expected = false, label = "AudienceNetworkContentProvider.onCreate",
        )

        // Disable telemetry, Firebase: Analytics deactivated (and ad ID off), Crashlytics arbiter,
        // Sessions and Performance overrides.
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = true)

        // Adjust never starts and trackEvent returns at once.
        val adjust = classes.single { it.type == ADJUST }
        assertReturnsEarlyVoid(adjust.method("initSdk", listOf("Lcom/adjust/sdk/AdjustConfig;")), "Adjust.initSdk")
        assertReturnsEarlyVoid(adjust.method("trackEvent", listOf("Lcom/adjust/sdk/AdjustEvent;")), "Adjust.trackEvent")

        // Amplitude: each opt-out read became const/16 <same register>, 0x1 in place; every other
        // instruction keeps its stock opcode, so no live register is clobbered and nothing moves.
        for ((stockMethod, reads) in optOutReads) {
            val method = classes.patchedOf(stockMethod)
            val label = "Amplitude ${stockMethod.definingClass}->${stockMethod.name}"
            val before = stockMethod.instructions()
            val after = method.instructions()
            assertEquals(before.size, after.size, "$label gained or lost instructions")
            for ((index, register) in reads) {
                val insn = after[index]
                assertTrue(
                    insn.opcode == Opcode.CONST_16 && (insn as OneRegisterInstruction).registerA == register &&
                        (insn as NarrowLiteralInstruction).narrowLiteral == 1,
                    "$label: opt-out read at $index is ${insn.opcode}, expected const/16 v$register, 0x1",
                )
            }
            val replaced = reads.map { it.first }.toSet()
            for (index in before.indices) {
                if (index !in replaced) {
                    assertEquals(before[index].opcode, after[index].opcode, "$label: instruction $index changed")
                }
            }
            assertTrue(after.none { it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef()?.sameAs(optOut) == true }, "$label still reads the opt-out flag")
        }

        // Facebook: auto-log and advertiser ID answer false; the core logEvent and the install ping
        // return at once.
        assertForcedBoolean(classes.patchedOf(autoLogDecision), expected = false, label = "Facebook auto-log decision")
        assertForcedBoolean(classes.patchedOf(advertiserGetter), expected = false, label = "Facebook advertiser-ID getter")
        assertReturnsEarlyVoid(classes.patchedOf(fbLogEvent), "Facebook App Events logEvent")
        assertReturnsEarlyVoid(classes.patchedOf(fbPublishInstall), "Facebook publishInstallAsync")

        // Spoof signature: the extension carries the package and the developer certificate, and
        // every PackageManager.getPackageInfo(String, ...) call (Firebase, Places) goes through it.
        assertSpoofSignature(classes, PKG, SIGNATURE_SHA1)

        // GmsCore support: the MicroG RE check runs first in the launcher WelcomeActivity.onCreate,
        // the GMS package/action/authority constants point at MicroG RE, and the manifest carries
        // the spoofing meta-data and keeps the original package.
        // expectCredentialRouting: stock onGetCredential tests isAvailableOnDevice(I)Z; those results
        // must read false so Google ID requests stay on the BeginSignIn flow.
        assertGmsCoreSupport(classes, workDir, PKG, WELCOME_ACTIVITY, SIGNATURE_SHA1, expectCredentialRouting = true)
    }
}
