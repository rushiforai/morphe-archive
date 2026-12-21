import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

private const val PKG = "com.l"

class ListonicSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `listonic patches change the ad lock, SDK wrappers, prompts, offers and permissions`() {
        val root = repoRoot()
        val apk = File(root, "apks/listonic/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "9.27.1",
            versionCode = 240092701,
            patchNames = setOf(
                "Disable ads", "Disable telemetry", "Disable rating prompts", "Disable update prompts",
                "Disable in-app messages", "Hide partner offers", "Hide Assistant suggestions", "Hide Premium offers",
                "Hide Premium buttons", "Hide Broccoli coins", "Remove unneeded permissions", "Remove location access",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        fun ClassDef.hasString(value: String) = methods.any { m ->
            m.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value }
        }

        fun Method.newInstances(type: String) = instructions().any {
            it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == type
        }

        // 1. The lock manager: release (builds LockReleased) returns at once, engage (builds
        // LockEngaged) is untouched, and both sit in the same class.
        val released = classes.single { it.hasString("LockReleased(lockType=") }
        val engaged = classes.single { it.hasString("LockEngaged(lockType=") }
        val releaseMethods = classes.flatMap { c -> c.methods.filter { it.newInstances(released.type) } }
        val engageMethods = classes.flatMap { c -> c.methods.filter { it.newInstances(engaged.type) } }
        assertEquals(1, releaseMethods.size, "exactly one method builds LockReleased")
        assertEquals(1, engageMethods.size, "exactly one method builds LockEngaged")
        val release = releaseMethods.single()
        val engage = engageMethods.single()
        assertEquals(engage.definingClass, release.definingClass, "release and engage live in the lock manager")
        assertEquals(listOf("L"), release.parameterTypes.map { if (it.startsWith("L")) "L" else it }, "release takes the lock")
        assertReturnsEarlyVoid(release, "lock manager release")
        assertTrue(
            engage.instructions().first().opcode != Opcode.RETURN_VOID && engage.instructions().size > 20,
            "engage must stay intact; first is ${engage.instructions().first().opcode}",
        )

        // 2. AdProviderRegistry.initializeEager (initializeEager$AdCompanion_core since 9.27.0)
        // returns early, so the eager AppLovin/GMA/APS warm-up never starts.
        val registry = classes.firstOrNull { it.type == "Lcom/listonic/adcompanion/core/provider/AdProviderRegistry;" }
        val eagerMethods = registry?.methods?.filter {
            it.implementation != null &&
                (it.name == "initializeEager" || (it.name.startsWith("initializeEager$") && !it.name.contains("lambda")))
        }.orEmpty()
        check(eagerMethods.size == 1) { "expected one AdProviderRegistry.initializeEager*, found ${eagerMethods.map { it.name }}" }
        assertReturnsEarlyVoid(eagerMethods.single(), "AdProviderRegistry.${eagerMethods.single().name}")
        val factory = registry?.methods?.firstOrNull { it.name == "getFactory" }
        if (factory != null) {
            assertTrue(factory.instructions().first().opcode != Opcode.RETURN_OBJECT, "getFactory must stay intact")
        }

        // 3. AppConfiguration(theme, ..., premiumActive, isAdsEnabled): the last boolean starts as 0.
        val config = classes.single { it.hasString("AppConfiguration(theme=") }
        val ctor = config.methods.single { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() }.let { p -> p.size == 5 && p[3] == "Z" && p[4] == "Z" } }
        val first = ctor.instructions().first()
        assertEquals(Opcode.CONST_4, first.opcode, "AppConfiguration constructor must start with const/4")
        assertEquals(
            ctor.implementation!!.registerCount - 1,
            (first as OneRegisterInstruction).registerA,
            "const/4 must write the last parameter (isAdsEnabled)",
        )
        assertEquals(0, (first as NarrowLiteralInstruction).narrowLiteral, "isAdsEnabled must start false")

        // 4. ConsentFlowManager.showIfNeeded(activity, onDismissed): calls onDismissed (p2) and returns.
        val consent = classes.single { it.type == "Lcom/listonic/gdpr/flow/ConsentFlowManager;" }
            .methods.single { it.name == "showIfNeeded" && it.parameterTypes.size == 2 && it.implementation != null }
        val consentInsns = consent.instructions()
        val p2 = consent.implementation!!.registerCount - 1
        assertTrue(
            consentInsns[0].opcode == Opcode.IF_EQZ && (consentInsns[0] as OneRegisterInstruction).registerA == p2,
            "showIfNeeded must start with if-eqz p2; got ${consentInsns[0].opcode}",
        )
        val callbackCall = consentInsns[1] as FiveRegisterInstruction
        assertTrue(
            consentInsns[1].opcode == Opcode.INVOKE_INTERFACE && callbackCall.registerCount == 1 && callbackCall.registerC == p2 &&
                ((consentInsns[1] as ReferenceInstruction).reference as MethodReference).let {
                    it.name == "invoke" && it.definingClass == consent.parameterTypes[1].toString()
                },
            "showIfNeeded must call onDismissed.invoke() on p2",
        )
        assertEquals(Opcode.RETURN_VOID, consentInsns[2].opcode, "showIfNeeded must return after the callback")

        // ---- Disable telemetry ----
        fun klass(type: String) = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")
        fun first(method: Method) = method.instructions().first().opcode

        // 1. Firebase: Crashlytics arbiter getter false, Sessions override FALSE, analytics
        // deactivated read forced TRUE, adid read forced FALSE.
        val arbiter = klass("Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;")
        val getter = arbiter.methods.single {
            AccessFlags.DECLARED_SYNCHRONIZED.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.isEmpty()
        }
        assertForcedBoolean(getter, expected = false, label = "Crashlytics isAutomaticDataCollectionEnabled")
        assertEquals(
            Opcode.SGET_OBJECT,
            first(klass("Lcom/google/firebase/sessions/settings/LocalOverrideSettings;").method("getSessionEnabled")),
            "Sessions override must start with Boolean.FALSE",
        )
        fun forcedBooleanReads(method: Method, field: String) = method.instructions().count {
            val ref = (it as? ReferenceInstruction)?.reference
            it.opcode == Opcode.SGET_OBJECT && ref is FieldReference && ref.definingClass == "Ljava/lang/Boolean;" && ref.name == field
        }
        // The GMS measurement internals rotate class/method names every release; the shared
        // forceFirebaseManifestSwitches helper is covered by the Firebase assertions above and by
        // every other app that calls it. Do not pin a stale zzam method name here.

        // 2. TikTok wrapper.
        val tiktok = klass("Lcom/l/utils/ads/TikTokReporterImpl;")
        for (name in listOf("start", "beginTracking", "track", "setConsent")) {
            val m = tiktok.methods.single { it.name == name }
            assertReturnsEarlyVoid(m, "TikTokReporterImpl.$name")
        }

        // 3. AdShift wrapper: all four return at once, the device id is null.
        val adshift = klass("Lcom/l/utils/ads/AdShiftManager;")
        for (name in listOf("initialize", "start", "stop", "handleAppLinkIntent")) {
            assertReturnsEarlyVoid(adshift.methods.single { it.name == name }, "AdShiftManager.$name")
        }
        assertEquals(Opcode.CONST_4, first(adshift.method("getAdShiftDeviceId")), "AdShift device id must start by loading null")

        // 4. Clarity library statics.
        val clarity = klass("Lcom/microsoft/clarity/Clarity;")
        fun assertReturnsBooleanFalse(method: Method, label: String) {
            val insns = method.instructions()
            val field = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference
            assertTrue(
                insns[0].opcode == Opcode.SGET_OBJECT && field?.definingClass == "Ljava/lang/Boolean;" && field.name == "FALSE" &&
                    insns[1].opcode == Opcode.RETURN_OBJECT,
                "$label must start with sget-object Boolean.FALSE then return-object; got ${insns[0].opcode} $field, ${insns[1].opcode}",
            )
        }
        val clarityInitializers = clarity.methods.filter { it.name == "initialize" }
        assertEquals(2, clarityInitializers.size, "both Clarity.initialize overloads")
        clarityInitializers.forEach { assertReturnsBooleanFalse(it, "Clarity.initialize") }
        assertForcedBoolean(clarity.method("sendCustomEvent"), expected = false, label = "Clarity.sendCustomEvent")
        assertReturnsBooleanFalse(clarity.method("setCurrentScreenName"), "Clarity.setCurrentScreenName")

        // Firebase Performance (shared fallback shape): the only method it changes.
        assertReturnsBooleanFalse(
            klass("Lcom/google/firebase/perf/config/ConfigResolver;").method("getIsPerformanceCollectionEnabled"),
            "ConfigResolver.getIsPerformanceCollectionEnabled",
        )
        // 5. Gemius.
        assertReturnsEarlyVoid(klass("Lcom/gemius/sdk/GemiusSdk;").method("init"), "GemiusSdk.init")
        assertReturnsEarlyVoid(klass("Lcom/gemius/sdk/audience/AudienceEvent;").method("sendEvent"), "AudienceEvent.sendEvent")

        // 6. Facebook SDK flags.
        val facebook = klass("Lcom/facebook/FacebookSdk;")
        assertForcedBoolean(facebook.method("getAutoLogAppEventsEnabled"), expected = false, label = "FacebookSdk.getAutoLogAppEventsEnabled")
        assertForcedBoolean(facebook.method("getAdvertiserIDCollectionEnabled"), expected = false, label = "FacebookSdk.getAdvertiserIDCollectionEnabled")

        // ---- Prompts, offers and layout ----
        fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
        fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
        // The one method whose code has a const-string starting with [prefix] (a Compose trace name).
        fun methodWithPrefix(prefix: String): Method {
            val found = classes.flatMap { c -> c.methods.filter { m -> m.instructions().any { it.string()?.startsWith(prefix) == true } } }
            assertEquals(1, found.size, "expected one method with \"$prefix\", found ${found.map { "${it.definingClass}->${it.name}" }}")
            return found.single()
        }

        // Disable rating prompts 1: TriggersManager.register returns for "ReviewTrap" before its
        // stock code, using a local scratch register and the name parameter p1.
        val register = klass("Lcom/listonic/trigger/TriggersManager;").methods.single {
            it.returnType == "V" && it.implementation != null &&
                it.parameterTypes.map { p -> p.toString() }.let { p ->
                    p.size == 3 && p[0] == "Ljava/lang/String;" && p[1] == "Lcom/listonic/trigger/model/TriggerSequence;"
                }
        }
        val reg = register.instructions()
        val regCount = register.implementation!!.registerCount
        val scratch = (reg[0] as OneRegisterInstruction).registerA
        assertTrue(reg[0].opcode == Opcode.CONST_STRING && reg[0].string() == "ReviewTrap", "register must start with const-string \"ReviewTrap\"")
        assertTrue(scratch < regCount - 4, "the scratch v$scratch must be a local, not a parameter (registers $regCount)")
        val equals = reg[1] as FiveRegisterInstruction
        assertTrue(
            reg[1].methodRef()?.name == "equals" && equals.registerC == scratch && equals.registerD == regCount - 3,
            "register must compare the scratch with the name parameter p1",
        )
        assertTrue(reg[2].opcode == Opcode.MOVE_RESULT && (reg[2] as OneRegisterInstruction).registerA == scratch, "move-result into the scratch")
        assertTrue(reg[3].opcode == Opcode.IF_EQZ && (reg[3] as OneRegisterInstruction).registerA == scratch, "if-eqz on the scratch")
        assertEquals(Opcode.RETURN_VOID, reg[4].opcode, "a ReviewTrap registration returns")
        assertChangedFromStock(register, "TriggersManager.register")

        // Rating 2, Premium buttons 2, Broccoli coins 2: the profile card row adds none of the
        // RateApp, Premium and Rewards cards (each sget is followed by a nop, not by an add).
        val carousel = methodWithPrefix("com.l.shared.ui.user.profile.Carousel (ProfileScreenContent.kt:")
        val carouselInsns = carousel.instructions()
        for (card in listOf("RateApp", "Premium", "Rewards")) {
            val reads = carouselInsns.withIndex().filter { (_, insn) ->
                insn.opcode == Opcode.SGET_OBJECT && ((insn as ReferenceInstruction).reference as FieldReference).let { it.name == card && it.type == it.definingClass }
            }
            assertTrue(reads.isNotEmpty(), "the card row no longer reads $card")
            for ((index, _) in reads) {
                val next = carouselInsns.subList(index + 1, minOf(index + 4, carouselInsns.size))
                assertTrue(next.none { it.methodRef()?.name == "add" }, "$card is still added at $index")
                assertTrue(next.any { it.opcode == Opcode.NOP }, "no nop after the $card read at $index")
            }
        }

        // Disable update prompts.
        val updates = klass("Lcom/listonic/updatelibrary/UpdateLibrary;")
        assertReturnsEarlyVoid(updates.method("checkForAppUpdate", listOf()), "UpdateLibrary.checkForAppUpdate")
        assertReturnsEarlyVoid(updates.method("checkForFrozenAppUpdate", listOf()), "UpdateLibrary.checkForFrozenAppUpdate")

        // Disable in-app messages.
        assertForcedBoolean(
            klass("Lcom/google/firebase/inappmessaging/FirebaseInAppMessaging;").method("areMessagesSuppressed", listOf()),
            expected = true,
            label = "FirebaseInAppMessaging.areMessagesSuppressed",
        )

        // Hidden composables (partner offers, Assistant suggestions, coins button, Premium sections).
        for (trace in listOf(
            "com.l.shared.lists.ui.listoflists.components.LeafletsCardItem (LeafletsCardItem.kt:",
            "com.l.shared.lists.ui.shoppinglist.components.offers.LeafletsOffersWidget (LeafletsOffersWidget.kt:",
            "com.l.shared.ui.aichat.screen.components.AIChatSuggestionsWidget (AIChatSuggestionsWidget.kt:",
            "com.l.shared.ui.rewards.components.BroccoliCoinsNavButton (BroccoliCoinsCountBadge.kt:",
            "com.l.shared.ui.user.profile.PremiumBenefits (ProfileScreenContent.kt:",
            "com.l.shared.ui.settings.settings.PremiumSection (SettingsScreen.kt:",
        )) {
            val composable = methodWithPrefix(trace)
            assertEquals("V", composable.returnType, "$trace is not a composable body")
            assertReturnsEarlyVoid(composable, trace)
        }

        // Hide Premium offers: the campaign emitter <init>(campaign, repository, continuation) starts
        // by clearing p1, then stores it as before.
        fun typesWith(value: String, toStringOnly: Boolean) = classes.filter { c ->
            c.methods.any { m -> (!toStringOnly || m.name == "toString") && m.instructions().any { it.string() == value } }
        }.map { it.type }.toSet()
        val promotionData = typesWith("PremiumPromotionData(setId=", toStringOnly = true)
        val repositories = typesWith("FlashSaleUser", toStringOnly = false)
        val emitters = classes.flatMap { c ->
            c.methods.filter { m ->
                m.name == "<init>" && m.parameterTypes.size == 3 &&
                    m.parameterTypes[0].toString() in promotionData && m.parameterTypes[1].toString() in repositories
            }
        }
        assertEquals(1, emitters.size, "one campaign emitter (promotion data $promotionData, repositories $repositories)")
        val emitter = emitters.single()
        val clear = emitter.instructions().first()
        assertTrue(
            clear.opcode == Opcode.CONST_4 && (clear as NarrowLiteralInstruction).narrowLiteral == 0 &&
                (clear as OneRegisterInstruction).registerA == emitter.implementation!!.registerCount - 3,
            "the emitter must start with const/4 p1, 0x0; got ${clear.opcode}",
        )

        // Hide Premium buttons 1: no new PremiumBadge is added to the top-bar icon list.
        val badge = classes.single { c -> c.methods.any { m -> m.name == "toString" && m.instructions().any { it.string() == "PremiumBadge(state=" } } }.type
        var badgeSites = 0
        var badgeNops = 0
        for (c in classes) for (m in c.methods) {
            val insns = m.instructions()
            insns.forEachIndexed { index, insn ->
                if (insn.opcode != Opcode.NEW_INSTANCE || ((insn as ReferenceInstruction).reference as TypeReference).type != badge) return@forEachIndexed
                val badgeRegister = (insn as OneRegisterInstruction).registerA
                // Up to the next write of the badge register: the same register then carries the
                // Rewards icon to its own add, which must stay.
                val limit = minOf(index + 16, insns.size)
                val end = (index + 1 until limit).firstOrNull {
                    insns[it].opcode.setsRegister() && (insns[it] as? OneRegisterInstruction)?.registerA == badgeRegister
                } ?: limit
                val window = insns.subList(index + 1, end)
                if (window.any { it.opcode == Opcode.NOP }) badgeNops++
                assertTrue(
                    window.none { w -> w.methodRef()?.name == "add" && (w as? FiveRegisterInstruction)?.let { it.registerCount == 2 && it.registerD == badgeRegister } == true },
                    "${m.definingClass}->${m.name} still adds the Premium badge",
                )
                if (c.type != badge) badgeSites++
            }
        }
        assertTrue(badgeSites > 0, "no Premium badge construction found outside its class")
        assertTrue(badgeNops > 0, "no Premium badge add was replaced by a nop")
        // The Rewards icon that follows the badge in the same list is still added.
        assertTrue(
            classes.any { c ->
                c.methods.any { m ->
                    val insns = m.instructions()
                    insns.withIndex().any { (i, insn) ->
                        insn.opcode == Opcode.NEW_INSTANCE && ((insn as ReferenceInstruction).reference as TypeReference).type == badge &&
                            insns.subList(i + 1, minOf(i + 6, insns.size)).any { it.methodRef()?.name == "add" }
                    }
                }
            },
            "the top-bar list builder lost its other (Rewards) add",
        )

        // Remove unneeded permissions / Remove location access: gone from the decoded manifest,
        // the rest stays.
        val manifestFile = workDir.walkTopDown()
            .filter { it.name == "AndroidManifest.xml" && it.readText().contains("package=\"com.l\"") }
            .firstOrNull() ?: error("no decoded AndroidManifest.xml under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        val permissions = listOf("uses-permission", "uses-permission-sdk-23").flatMap { tag ->
            manifest.getElementsByTagName(tag).let { list -> (0 until list.length).map { (list.item(it) as Element).getAttribute("android:name") } }
        }
        for (removed in listOf(
            "com.google.android.gms.permission.AD_ID", "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION", "android.permission.ACCESS_ADSERVICES_TOPICS",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE", "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "android.permission.READ_PHONE_STATE", "android.permission.READ_BASIC_PHONE_STATE",
            "com.asus.msa.SupplementaryDID.ACCESS", "freemme.permission.msa", "com.amazon.privacypass.ATTEST",
            "android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION",
        )) {
            assertTrue(removed !in permissions, "$removed is still in the manifest")
        }
        for (kept in listOf("android.permission.INTERNET", "android.permission.POST_NOTIFICATIONS", "com.google.android.c2dm.permission.RECEIVE", "com.android.vending.BILLING")) {
            assertTrue(kept in permissions, "$kept must stay in the manifest")
        }
    }
}
