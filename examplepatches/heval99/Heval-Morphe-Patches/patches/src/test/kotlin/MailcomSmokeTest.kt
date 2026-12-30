import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.mail.mobile.android.mail"
private const val STRING = "Ljava/lang/String;"
private const val SENTRY_ANDROID = "Lio/sentry/android/core/SentryAndroid;"

private val IGETS = setOf(
    Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN,
    Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
)

private val AD_SWITCHES = listOf(
    "isAdEnabled",
    "isGoogleInboxAdEnabled",
    "isGoogleBannerEnabled",
    "isHtmlBannerEnabled",
    "isEndlessIbaEnabled",
    "isMetaNativeIBAsEnabled",
    "isMetaNativeBannerEnabled",
    "isAdsInCustomFoldersEnabled",
    "isId5Enabled",
)

class MailcomSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.calls(predicate: (MethodReference) -> Boolean): Boolean =
        instructions().any { insn -> insn.methodRef()?.let(predicate) == true }

    private fun List<ClassDef>.methods(): List<Pair<ClassDef, Method>> =
        flatMap { classDef -> classDef.methods.map { classDef to it } }

    /** The class whose no-arg toString() starts with [prefix] (as the patches find them). */
    private fun List<ClassDef>.byToString(prefix: String): ClassDef {
        val found = filter { classDef ->
            classDef.methods.any { method ->
                method.name == "toString" && method.parameterTypes.isEmpty() &&
                    method.returnType == STRING && method.strings().any { it.startsWith(prefix) }
            }
        }
        return found.singleOrNull() ?: error("expected one class with toString \"$prefix\", found ${found.map { it.type }}")
    }

    /** The single concrete no-arg boolean getter [name] of this class. */
    private fun ClassDef.getter(name: String): Method {
        val found = methods.filter {
            it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
        }
        return found.singleOrNull() ?: error("$type: expected one concrete $name()Z, found ${found.size}")
    }

    /** The single concrete [name]()Z whose body calls the no-arg [callee] (as the patches find them). */
    private fun List<Pair<ClassDef, Method>>.byCall(
        name: String,
        callee: String,
        calleeReturns: String = "Z",
    ): Pair<ClassDef, Method> {
        val found = filter { (_, method) ->
            method.name == name && method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.implementation != null &&
                method.calls { it.name == callee && it.returnType == calleeReturns && it.parameterTypes.isEmpty() }
        }
        return found.singleOrNull() ?: error("expected one $name()Z calling $callee, found ${found.map { it.first.type }}")
    }

    /**
     * The field behind data-class property [name]: by name, or (fields renamed since 9.23.4) the
     * [position]-th own field the class's toString() reads, as the patches resolve it.
     */
    private fun ClassDef.dataField(name: String, position: Int): String {
        if (fields.any { it.name == name }) return name
        val toString = methods.single { it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == STRING }
        val reads = toString.instructions().mapNotNull { insn ->
            insn.fieldRef()?.takeIf { insn.opcode in IGETS && it.definingClass == type }?.name
        }
        assertEquals(reads.size, reads.toSet().size, "$type toString() reads a field twice: $reads")
        return reads.getOrNull(position) ?: error("$type toString() reads only ${reads.size} fields, need $name at $position")
    }

    /** Everything after the [injected] prologue instructions is the stock method, registers included. */
    private fun assertStockAfter(method: Method, injected: Int, label: String) {
        val stock = StockMethods.find(method) ?: error("$label: no stock method to compare with")
        fun Method.shape() = instructions().map { insn ->
            listOf(
                insn.opcode,
                (insn as? OneRegisterInstruction)?.registerA,
                (insn as? TwoRegisterInstruction)?.registerB,
                (insn as? ReferenceInstruction)?.reference?.toString(),
            )
        }
        assertEquals(stock.shape(), method.shape().drop(injected), "$label changed beyond its $injected-instruction prologue")
        assertEquals(stock.implementation!!.registerCount, method.implementation!!.registerCount, "$label register count changed")
    }

    private fun Method.isForcedFalse(): Boolean {
        val insns = instructions()
        val first = insns.getOrNull(0)
        return first is NarrowLiteralInstruction && first.opcode == Opcode.CONST_4 &&
            first.narrowLiteral == 0 && insns.getOrNull(1)?.opcode == Opcode.RETURN
    }

    @Test
    fun `Disable ads, Disable telemetry, Disable rating prompts and Hide upsells force their gates off`() {
        assertEquals(false, app.template.patches.mailcom.files.hideFilesPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/mailcom/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "9.23.4",
            patchNames = setOf("Disable ads", "Disable telemetry", "Disable rating prompts", "Hide upsells", "Hide Files"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val allMethods = classes.methods()

        // Disable ads 1: every ad switch of AdvertisingIdentityConfig answers false; the inverted
        // isUnifiedInboxAdsEnabled keeps its field read.
        val adConfig = classes.byToString("AdvertisingIdentityConfig(isId5Enabled=")
        for (name in AD_SWITCHES) {
            assertForcedBoolean(adConfig.getter(name), expected = false, label = "AdvertisingIdentityConfig.$name")
        }
        val unified = adConfig.getter("isUnifiedInboxAdsEnabled")
        assertEquals(
            Opcode.IGET_BOOLEAN, unified.instructions().firstOrNull()?.opcode,
            "AdvertisingIdentityConfig.isUnifiedInboxAdsEnabled must stay untouched",
        )

        // Disable ads 2: interstitials.
        assertForcedBoolean(
            classes.byToString("InterstitialAdConfig(isEnabled=").getter("isEnabled"),
            expected = false, label = "InterstitialAdConfig.isEnabled",
        )

        // Disable ads 3: the ad pixel sender (CommonTracker.trackCustomUrl since 9.21.2, a suspend
        // method returning Unit) returns Unit.INSTANCE at once (its body is still there behind it).
        val adTrackerSends = allMethods.filter { (_, method) ->
            val strings = method.strings()
            method.returnType == "Ljava/lang/Object;" && method.parameterTypes.size == 2 &&
                method.parameterTypes[0].toString() == STRING &&
                strings.any { it.startsWith("AdTracker: url is null or invalid") } &&
                strings.any { it.startsWith("AdTracker failed") }
        }
        val (_, adTrackerSend) = adTrackerSends.singleOrNull()
            ?: error("expected one AdTracker sender, found ${adTrackerSends.map { it.first.type }}")
        val adTrackerHead = adTrackerSend.instructions().take(2).toList()
        assertEquals(Opcode.SGET_OBJECT, adTrackerHead[0].opcode, "AdTracker sender must start with sget-object")
        // The injected Unit is the singleton the stock sender itself returns (R8 renamed kotlin.Unit
        // in 9.23.4), and that class exists in the patched app.
        val stockSender = StockMethods.find(adTrackerSend) ?: error("AdTracker sender: no stock method to compare with")
        val stockUnits = stockSender.implementation!!.instructions.toList().zipWithNext()
            .filter { (load, next) -> load.opcode == Opcode.SGET_OBJECT && next.opcode == Opcode.RETURN_OBJECT }
            .map { (load, _) -> (load as ReferenceInstruction).reference as FieldReference }
            .filter { it.type == it.definingClass }
            .map { "${it.definingClass}->${it.name}:${it.type}" }
            .distinct()
        assertEquals(1, stockUnits.size, "stock AdTracker sender must return one Unit singleton, found $stockUnits")
        val injectedUnit = ((adTrackerHead[0] as ReferenceInstruction).reference as FieldReference)
        assertEquals(
            stockUnits.single(),
            "${injectedUnit.definingClass}->${injectedUnit.name}:${injectedUnit.type}",
            "AdTracker sender must load the Unit singleton the stock method returns",
        )
        assertTrue(classes.any { it.type == injectedUnit.definingClass }, "the injected Unit class ${injectedUnit.definingClass} must exist")
        assertEquals(Opcode.RETURN_OBJECT, adTrackerHead[1].opcode, "AdTracker sender must return it at once")

        // Disable telemetry 1 and 3: Tracking2 and app monitoring.
        assertForcedBoolean(
            classes.byToString("Tracking2Config(batchSize=").getter("isTracking2Enabled"),
            expected = false, label = "Tracking2Config.isTracking2Enabled",
        )
        assertForcedBoolean(
            classes.byToString("AppMonConfig(isAppMonEnabled=").getter("isAppMonEnabled"),
            expected = false, label = "AppMonConfig.isAppMonEnabled",
        )

        // Disable telemetry 2: TrackingPermissions(ZZZZZ) zeroes exactly the registers that the
        // Brain, Reach and Trop iput-booleans store; Toast and advertisement keep their arguments.
        val permissions = classes.byToString("TrackingPermissions(isBrainTrackingAllowed=")
        val constructor = permissions.methods.single {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == List(5) { "Z" }
        }
        val insns = constructor.instructions()
        fun storeRegister(field: String): Int = insns.single {
            it.opcode == Opcode.IPUT_BOOLEAN &&
                it.fieldRef()?.let { ref -> ref.definingClass == permissions.type && ref.name == field } == true
        }.let { (it as TwoRegisterInstruction).registerA }
        // Since 9.23.4 the fields are renamed: each is taken by its declaration position, as the patch does.
        val trackers = listOf(
            "isBrainTrackingAllowed", "isReachTrackingAllowed", "isTropTrackingAllowed",
            "isToastTrackingAllowed", "isAdvertisementAllowed",
        ).mapIndexed { position, name -> permissions.dataField(name, position) }
        assertEquals(5, trackers.toSet().size, "TrackingPermissions fields are not five distinct ones: $trackers")
        val denied = trackers.take(3).map(::storeRegister)
        val keptFlags = trackers.drop(3).map(::storeRegister)
        val prologue = insns.take(3)
        assertTrue(
            prologue.all {
                it is NarrowLiteralInstruction && it.narrowLiteral == 0 &&
                    (it.opcode == Opcode.CONST_4 || it.opcode == Opcode.CONST_16)
            },
            "TrackingPermissions.<init> does not start with three zero constants: ${prologue.map { it.opcode }}",
        )
        assertEquals(
            denied.toSet(), prologue.map { (it as OneRegisterInstruction).registerA }.toSet(),
            "TrackingPermissions.<init> zeroes the wrong registers (Brain/Reach/Trop are stored from $denied)",
        )
        assertTrue(keptFlags.none { it in denied }, "Toast/advertisement share a register with a forced flag")
        val p0 = constructor.implementation!!.registerCount - 6
        assertEquals(listOf(p0 + 1, p0 + 2, p0 + 3), denied, "Brain/Reach/Trop are no longer p1..p3")
        assertStockAfter(constructor, injected = 3, label = "TrackingPermissions.<init>")

        // Disable telemetry 4: Sentry is never started: CrashTrackingConfig's constructor zeroes
        // the register that the isCrashTrackingAllowedByUser iput-boolean stores (the first property).
        val crashConfig = classes.byToString("CrashTrackingConfig(isCrashTrackingAllowedByUser=")
        val crashField = crashConfig.dataField("isCrashTrackingAllowedByUser", 0)
        val crashConstructor = crashConfig.methods.single { method ->
            method.name == "<init>" && method.instructions().any {
                it.opcode == Opcode.IPUT_BOOLEAN &&
                    it.fieldRef()?.let { ref -> ref.definingClass == crashConfig.type && ref.name == crashField } == true
            }
        }
        val crashInsns = crashConstructor.instructions()
        val crashStore = crashInsns.single {
            it.opcode == Opcode.IPUT_BOOLEAN &&
                it.fieldRef()?.let { ref -> ref.definingClass == crashConfig.type && ref.name == crashField } == true
        }.let { (it as TwoRegisterInstruction).registerA }
        val crashP0 = crashConstructor.implementation!!.registerCount - (crashConstructor.parameterTypes.size + 1)
        assertTrue(crashStore - crashP0 == 1, "isCrashTrackingAllowedByUser is no longer stored from p1 (v$crashStore, p0 = v$crashP0)")
        assertStockAfter(crashConstructor, injected = 1, label = "CrashTrackingConfig.<init>")
        val crashHead = crashInsns.first()
        assertTrue(
            crashHead is NarrowLiteralInstruction && crashHead.narrowLiteral == 0 &&
                (crashHead.opcode == Opcode.CONST_4 || crashHead.opcode == Opcode.CONST_16) &&
                (crashHead as OneRegisterInstruction).registerA == crashStore,
            "CrashTrackingConfig.<init> does not start by zeroing the isCrashTrackingAllowedByUser register v$crashStore: ${crashHead.opcode}",
        )

        // Disable rating prompts: the review gate (MailListModuleAdapterImpl.shouldStartInAppFlow,
        // name-obfuscated since 9.23.4) answers false. Found as the patch finds it: a concrete no-arg
        // boolean with iget-wide, the 30000 ms literal, System.currentTimeMillis and iput-wide in order
        // (the stock body stays behind the early return).
        val reviewGates = allMethods.filter { (_, method) ->
            if (method.returnType != "Z" || method.parameterTypes.isNotEmpty() || method.implementation == null) {
                return@filter false
            }
            val body = method.instructions().toList()
            val read = body.indexOfFirst { it.opcode == Opcode.IGET_WIDE }
            val window = body.indexOfFirst {
                it is WideLiteralInstruction && it.wideLiteral == 30_000L &&
                    it.opcode in setOf(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE)
            }
            val now = body.indexOfFirst {
                it.methodRef()?.let { ref -> ref.definingClass == "Ljava/lang/System;" && ref.name == "currentTimeMillis" } == true
            }
            val store = body.indexOfLast { it.opcode == Opcode.IPUT_WIDE }
            read >= 0 && read < window && window < now && now < store
        }
        val (reviewGateClass, shouldStartReview) = reviewGates.singleOrNull()
            ?: error("expected one 30 s review gate ()Z, found ${reviewGates.map { "${it.first.type}->${it.second.name}" }}")
        assertForcedBoolean(shouldStartReview, expected = false, label = "MailListModuleAdapterImpl.shouldStartInAppFlow")
        assertStockAfter(shouldStartReview, injected = 2, label = "MailListModuleAdapterImpl.shouldStartInAppFlow")
        // It is the gate MailListFragment reads on a MailSentEvent right before "launchInAppReviewFlow":
        // that caller invokes the same ()Z through an interface the gate's class implements.
        val reviewLaunchers = allMethods.filter { (_, method) -> method.strings().contains("launchInAppReviewFlow") }
        assertEquals(1, reviewLaunchers.size, "expected one launchInAppReviewFlow caller, found ${reviewLaunchers.map { it.first.type }}")
        val launcherBody = reviewLaunchers.single().second.instructions().toList()
        val launchLog = launcherBody.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "launchInAppReviewFlow"
        }
        val gateCall = launcherBody.subList(0, launchLog).indexOfLast { insn ->
            insn.opcode == Opcode.INVOKE_INTERFACE && insn.methodRef()?.let { ref ->
                ref.name == shouldStartReview.name && ref.returnType == "Z" && ref.parameterTypes.isEmpty() &&
                    ref.definingClass in reviewGateClass.interfaces
            } == true
        }
        assertTrue(
            gateCall >= 0 && launchLog - gateCall <= 8,
            "launchInAppReviewFlow is no longer guarded by ${reviewGateClass.type}->${shouldStartReview.name}()Z (call at $gateCall, log at $launchLog)",
        )
        // Hide upsells: the swipe-to-upsell toggle (Swipe2UpsellFeature.isEnabledByConfig, renamed
        // since 9.23.4) answers false and keeps its stock body behind the early return; the IAP
        // upselling switch (Settings "Upgrade", drawer Premium) is untouched. Its per-account check
        // UpsellFeatureImpl.isIapUpsellEnabled is renamed since 9.23.4, so the kept remote-config
        // getter UpsellConfig.isIapUpsellEnabled()Z it reads is checked against stock instead.
        val swipe2Upsells = allMethods.filter { (_, method) ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.implementation != null && method.strings().contains("feature.swipe2upsell.enabled")
        }
        val (_, swipe2Upsell) = swipe2Upsells.singleOrNull()
            ?: error("expected one Swipe2UpsellFeature.isEnabledByConfig, found ${swipe2Upsells.map { it.first.type }}")
        assertForcedBoolean(swipe2Upsell, expected = false, label = "Swipe2UpsellFeature.isEnabledByConfig")
        assertStockAfter(swipe2Upsell, injected = 2, label = "Swipe2UpsellFeature.isEnabledByConfig")
        val iapUpsell = classes.byToString("UpsellConfig(isIapUpsellEnabled=").getter("isIapUpsellEnabled")
        assertStockAfter(iapUpsell, injected = 0, label = "UpsellConfig.isIapUpsellEnabled")

        // Hide upsells: a server card tagged mailUpsell is not stored; every other tag goes on with the stock code.
        val response = "Lcom/unitedinternet/android/pcl/model/Response;"
        val storeCard = classes.theMethod("the server card") { method ->
            method.parameterTypes.map(CharSequence::toString) == listOf(response) &&
                "Could not build PCL Message from response" in method.strings()
        }
        val card = storeCard.implementation!!.registerCount - 1
        assertInserted(
            "the server card", storeCard,
            mapOf(
                0 to listOf(
                    "invoke-virtual[$card] $response->getTag()$STRING", "move-result-object v0", "const-string v1 mailUpsell",
                    "invoke-virtual[1, 0] $STRING->equalsIgnoreCase($STRING)Z", "move-result v0", "if-eqz v0", "return-void",
                ),
            ),
        )
        assertEquals(7, branchTargetOf(storeCard.instructions(), 5), "another card goes on with the stock code")

        // Hide upsells: the campaign service's upgrade card gets no message; a null campaign (resume) is stock.
        val upsellCard = classes.byToString("UpsellPcl(corePcl=")
        val createCard = classes.theMethod("the campaign card") { method ->
            method.parameterTypes.size == 2 && method.strings().any { it.startsWith("Failed to create PCL message for UCL: ") }
        }
        val campaign = createCard.implementation!!.registerCount - 2
        val campaignType = createCard.parameterTypes[0].toString()
        val pcl = createCard.instructions()[1].fieldRef()!!
        assertEquals(campaignType, pcl.definingClass, "the campaign's card")
        assertTrue(pcl.type in upsellCard.interfaces, "${upsellCard.type} is no ${pcl.type}")
        assertInserted(
            "the campaign card", createCard,
            mapOf(
                0 to listOf(
                    "if-eqz v$campaign", "iget-object v0 v$campaign $pcl", "instance-of v0 v0 ${upsellCard.type}", "if-eqz v0",
                    "const/4 v0 #0", "return-object v0",
                ),
            ),
        )
        assertEquals(listOf(6, 6), listOf(0, 3).map { branchTargetOf(createCard.instructions(), it) }, "another campaign card goes on with the stock code")

        // Hide Files: the main screen counts as having one module, so it shows no bottom bar.
        val host = classes.single { it.type == "Lcom/unitedinternet/portal/ui/HostActivity;" }
        val hasBar = host.methods.single { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.calls { it.definingClass == "Ljava/util/ArrayList;" && it.name == "size" }
        }
        assertAnswersFalse("HostActivity's bottom bar", hasBar)

        // Hide Files: where Back would close the app, it selects the E-Mail tab if another one is open. The names come
        // from the method that opens an intent's module.
        val openModule = host.methods.single { it.implementation != null && "No module found to handle intent: " in it.strings() }
        val calls = openModule.instructions().mapNotNull { it.methodRef() }
        val current = calls.single { it.definingClass == host.type && it.returnType == "I" && it.parameterTypes.isEmpty() }
        val tabOf = calls.single { it.definingClass == host.type && it.returnType == "I" && it.parameterTypes.size == 1 }
        val module = tabOf.params().single()
        val selection = calls.single { it.name == "<init>" && it.params() == listOf("I", "I") }
        val select = calls[calls.indexOf(selection) + 1]
        val viewModel = host.fields.single { it.type == select.definingClass }
        assertEquals("V", select.returnType, "the tab selection")
        val selectionClass = classes.single { it.type == selection.definingClass }
        assertTrue(select.params().single() in selectionClass.interfaces, "$select does not take a tab selection")
        // The constructor keeps its arguments in order, and toString() names them selected, then previous.
        val shown = selectionClass.methods.single { it.name == "toString" }
        assertTrue(shown.strings().containsAll(listOf("SelectItem(selectedIndex=", ", previousIndex=")), "the tab selection says ${shown.strings()}")
        val kept = selectionClass.methods.single { it.name == "<init>" }.instructions().filter { it.opcode == Opcode.IPUT }.sortedBy { it.registerOf() }
        assertEquals(
            kept.map { it.fieldRef().toString() }, shown.instructions().filter { it.opcode == Opcode.IGET }.map { it.fieldRef().toString() },
            "the tab selection's fields",
        )
        assertTrue("MAIL" in classes.single { it.type == module }.methods.single { it.name == "<clinit>" }.strings(), "$module has no MAIL")
        // The callback is in another class.
        val isPublic = { flags: Int -> AccessFlags.PUBLIC.isSet(flags) }
        assertTrue(isPublic(viewModel.accessFlags), "$viewModel is not public")
        for (ref in listOf(current, tabOf, selection, select)) {
            val owner = classes.single { it.type == ref.definingClass }
            val target = owner.methods.single { it.name == ref.name && it.params() == ref.params() && it.returnType == ref.returnType }
            assertTrue(isPublic(owner.accessFlags) && isPublic(target.accessFlags), "$ref is not public")
        }

        val back = classes.theMethod("Back on the main screen") { method ->
            method.strings().any { it.startsWith("Blocking back due to ppp-force mode layer loading") }
        }
        val stockBack = stockOf(back).instructions()
        val blocked = stockBack.indices.single { stockBack[it].stringRef()?.startsWith("Blocking back due to ppp-force") == true }
        val leave = (blocked until stockBack.size).first { stockBack[it].methodRef()?.name == "finishAfterTransition" }
        val activity = (stockBack[leave] as FiveRegisterInstruction).registerC
        assertInserted(
            "Back on the main screen", back,
            mapOf(
                leave to listOf(
                    "invoke-virtual[$activity] $current", "move-result v0", "const-string v1 MAIL",
                    "invoke-static[1] $module->valueOf($STRING)$module", "move-result-object v1",
                    "invoke-virtual[$activity, 1] $tabOf", "move-result v1", "if-eq v0 v1", "if-ltz v1",
                    "iget-object v2 v$activity $viewModel", "if-eqz v2", "new-instance v3 ${selection.definingClass}",
                    "invoke-direct[3, 1, 0] $selection", "invoke-virtual[2, 3] $select", "return-void",
                ),
            ),
            takesJumps = false,
        )
        assertEquals(List(3) { leave + 15 }, listOf(7, 8, 10).map { branchTargetOf(back.instructions(), leave + it) }, "in E-Mail, Back closes the app as in stock")
    }
}
