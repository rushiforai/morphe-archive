import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

private const val PKG = "com.fyxtech.muslim"
private const val ATHAN_ENCRYPTION = "Lcom/common/support/encryption/AthanEncryption;"
private const val AUTHORITY_TYPE = "Lcom/fyxtech/muslim/protobuf/MembershipConfigProto\$AuthorityType;"
private const val WALLET_EXPORT = "Lcom/fyxtech/muslim/bizcore/router/export/IWalletExport;"
private const val OPEN_PAGE_MODEL = "Lcom/fyxtech/muslim/bizcore/resource/LocResourceOpenPageUiModel;"
private const val VIP_CARD_VIEW = "Lcom/fyxtech/muslim/about/module/main/VipCardView;"
private const val INFO_STREAM_UNIT = "Lcom/fyxtech/muslim/protobuf/InfoStreamProto\$InfoStreamUnit;"
private const val GMA = "Lcom/google/android/gms/ads/"

class WeMuslimSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.referencesString(value: String) = instructions().any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    }

    // Steps 1-2 of the NO_ADS guard: sget-object AUTHORITY_TYPE_NO_ADS, if-ne p1 against it.
    private fun assertNoAdsGuard(method: Method, label: String) {
        val insns = method.instructions()
        val field = (insns.getOrNull(0) as? ReferenceInstruction)?.reference as? FieldReference
        assertTrue(
            insns.getOrNull(0)?.opcode == Opcode.SGET_OBJECT &&
                field?.definingClass == AUTHORITY_TYPE && field.name == "AUTHORITY_TYPE_NO_ADS",
            "$label does not start by loading AUTHORITY_TYPE_NO_ADS; first instruction is ${insns.getOrNull(0)?.opcode} $field",
        )
        assertTrue(insns.getOrNull(1)?.opcode == Opcode.IF_NE, "$label does not compare p1 with NO_ADS; second is ${insns.getOrNull(1)?.opcode}")
    }

    @Test
    fun `WeMuslim ads, telemetry and premium banners are patched`() {
        val root = repoRoot()
        val apk = File(root, "apks/wemuslim/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "3.6.0",
            patchNames = setOf(
                "Disable ads",
                "Disable telemetry",
                "Hide premium banners",
                "Hide feed clutter",
                "Hide activity banners",
                "Hide Ummah tab",
                "Hide shortcut promotions",
                "Hide Messages tab",
                "Hide Me tab extras",
                "Hide Me tab rows",
                "Hide Ad-Free button",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        fun cls(type: String): ClassDef = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")
        fun Method.label() = "$definingClass->$name(${params().joinToString()})"

        // The app's own check of its signature stays as it is: no patch here works around it.
        fun checkCode(all: List<ClassDef>) = all.single { it.type == ATHAN_ENCRYPTION }.methods.associate { "${it.name}${it.params()}" to it.instructions().map { i -> "${i.opcode} ${(i as? ReferenceInstruction)?.reference}" } }
        fun checkCalls(all: List<ClassDef>) = all.sumOf { c -> c.methods.sumOf { m -> m.instructions().count { it.methodRef()?.definingClass == ATHAN_ENCRYPTION } } }
        val stock = StockApk.read(apk)
        assertEquals(checkCode(stock), checkCode(classes), "$ATHAN_ENCRYPTION was changed")
        assertTrue(checkCalls(stock) > 0 && checkCalls(stock) == checkCalls(classes), "calls of $ATHAN_ENCRYPTION were changed")

        // Disable ads, step 1: the single IWalletExport implementation answers NO_ADS itself, in
        // both forms. Found like the patch: by the kept interface, then by method shape.
        val wallet = classes.filter { WALLET_EXPORT in it.interfaces && !AccessFlags.INTERFACE.isSet(it.accessFlags) }
            .singleOrNull() ?: error("no single $WALLET_EXPORT implementation")
        val hasAuthority = wallet.methods.single {
            it.returnType == "Z" && it.params() == listOf(AUTHORITY_TYPE) && it.implementation != null
        }
        assertNoAdsGuard(hasAuthority, hasAuthority.label())
        hasAuthority.instructions().let { insns ->
            val literal = insns.getOrNull(2) as? NarrowLiteralInstruction
            assertTrue(
                literal?.opcode == Opcode.CONST_4 && literal.narrowLiteral == 1 && insns.getOrNull(3)?.opcode == Opcode.RETURN,
                "${hasAuthority.label()} does not return true for NO_ADS",
            )
            // Every other privilege still reaches the stock check (in 3.5.4 through the clone that
            // gave the method a free register).
            assertTrue(
                insns.drop(4).any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    it.opcode == Opcode.INVOKE_STATIC && call?.returnType == "Z" &&
                        call.parameterTypes.map(CharSequence::toString) == listOf(AUTHORITY_TYPE)
                },
                "${hasAuthority.label()} lost its stock (AuthorityType)Z check",
            )
        }
        // Of the two suspend forms only the StateFlow<Boolean> one is guarded; the privilege details
        // (3.6.0's ad-free hours) stay stock.
        val suspendForms = wallet.methods.filter {
            it.returnType == "Ljava/lang/Object;" && it.implementation != null &&
                it.params().size == 2 && it.params().first() == AUTHORITY_TYPE
        }
        val (guarded, stockForms) = suspendForms.partition { form ->
            val first = (form.instructions().firstOrNull() as? ReferenceInstruction)?.reference as? FieldReference
            first?.name == "AUTHORITY_TYPE_NO_ADS"
        }
        assertTrue(guarded.size == 1 && stockForms.size == 1, "suspend forms guarded ${guarded.map { it.label() }}, stock ${stockForms.map { it.label() }}")
        val authorityFlow = guarded.single()
        assertNoAdsGuard(authorityFlow, authorityFlow.label())
        authorityFlow.instructions().let { insns ->
            val boxed = (insns.getOrNull(2) as? ReferenceInstruction)?.reference as? FieldReference
            val flow = (insns.getOrNull(3) as? ReferenceInstruction)?.reference as? MethodReference
            assertTrue(
                boxed?.definingClass == "Ljava/lang/Boolean;" && boxed.name == "TRUE" &&
                    insns.getOrNull(3)?.opcode == Opcode.INVOKE_STATIC &&
                    flow?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
                    insns.getOrNull(4)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                    insns.getOrNull(5)?.opcode == Opcode.RETURN_OBJECT,
                "${authorityFlow.label()} does not return MutableStateFlow(TRUE) for NO_ADS; got $boxed / $flow",
            )
            // The new flow really is what every caller casts the answer to (StateFlow, SharedFlow or Flow).
            val byType = classes.associateBy { it.type }
            fun superTypes(type: String): Set<String> = byType[type]?.let { c ->
                (c.interfaces + listOfNotNull(c.superclass)).flatMap { superTypes(it) }.toSet()
            }.orEmpty() + type
            val flowTypes = superTypes(flow!!.returnType)
            val casts = classes.flatMap { it.methods }.flatMap { caller ->
                val body = caller.instructions()
                body.indices.filter {
                    val call = (body[it] as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == WALLET_EXPORT && call.name == authorityFlow.name &&
                        call.parameterTypes.map(CharSequence::toString) == authorityFlow.params()
                }.mapNotNull { at ->
                    body.drop(at).firstOrNull { it.opcode == Opcode.CHECK_CAST }
                        ?.let { ((it as ReferenceInstruction).reference as TypeReference).type }
                }
            }
            assertTrue(casts.size >= 10, "only ${casts.size} callers of ${authorityFlow.label()} found")
            assertTrue(casts.all { it in flowTypes }, "callers cast the flow to ${casts.toSet() - flowTypes}, which ${flow.returnType} is not")
        }

        // Disable ads, step 2: the open-page ad gate answers false. Found like the patch: the
        // instance (LocResourceOpenPageUiModel)Z that reads the new-user grace period, inline
        // (3.5.0) or through its static ()Z helper (3.5.4).
        val allMethods = classes.flatMap { it.methods }
        val graceChecks = allMethods.filter {
            it.returnType == "Z" && it.params().isEmpty() && it.implementation != null &&
                it.referencesString("ad_new_user_first_show_days")
        }.map { it.label() }.toSet()
        val openPageGates = allMethods.filter {
            it.returnType == "Z" && it.params() == listOf(OPEN_PAGE_MODEL) && it.implementation != null &&
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.instructions().any { insn ->
                    when (val reference = (insn as? ReferenceInstruction)?.reference) {
                        is StringReference -> reference.string == "ad_new_user_first_show_days"
                        is MethodReference ->
                            "${reference.definingClass}->${reference.name}(${reference.parameterTypes.joinToString()})" in graceChecks
                        else -> false
                    }
                }
        }
        assertTrue(openPageGates.size == 1, "expected one open-page ad gate, found ${openPageGates.map { it.label() }}")
        assertForcedBoolean(openPageGates.single(), expected = false, label = openPageGates.single().label())

        // Disable ads, step 3: every non-rewarded GMA load overload is a no-op.
        for ((owner, names) in mapOf(
            "${GMA}BaseAdView;" to setOf("loadAd"),
            "${GMA}AdLoader;" to setOf("loadAd", "loadAds"),
            "${GMA}interstitial/InterstitialAd;" to setOf("load"),
            "${GMA}appopen/AppOpenAd;" to setOf("load"),
        )) {
            for (name in names) {
                val targets = cls(owner).methods.filter { it.name == name && it.returnType == "V" && it.implementation != null }
                assertTrue(targets.isNotEmpty(), "$owner has no concrete void $name")
                targets.forEach { assertReturnsEarlyVoid(it, it.label()) }
            }
        }
        // Rewarded ads stay usable (make-up prayers, golds, point rewards), so the SDK still
        // initializes and RewardedAd.load still runs.
        for ((owner, name) in listOf("${GMA}MobileAds;" to "initialize", "${GMA}rewarded/RewardedAd;" to "load")) {
            cls(owner).methods.filter { it.name == name && it.implementation != null }.forEach {
                assertFalse(it.instructions().firstOrNull()?.opcode == Opcode.RETURN_VOID, "${it.label()} must stay intact")
            }
        }

        // Disable telemetry: the (String, Bundle) logEvent of FirebaseAnalytics' measurement client
        // (found by its field type), the AppMeasurementSdk logs, the AppsFlyer implementation and
        // Adjust.
        val client = cls("Lcom/google/firebase/analytics/FirebaseAnalytics;").fields
            .filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type.startsWith("Lcom/google/android/gms/internal/measurement/") }
            .map { it.type }.distinct().singleOrNull() ?: error("FirebaseAnalytics has no single measurement client field")
        val analyticsLog = cls(client).methods.singleOrNull {
            it.returnType == "V" && it.implementation != null && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.params() == listOf("Ljava/lang/String;", "Landroid/os/Bundle;")
        } ?: error("$client has no single (String, Bundle) logEvent")
        assertReturnsEarlyVoid(analyticsLog, analyticsLog.label())

        val measurement = cls("Lcom/google/android/gms/measurement/api/AppMeasurementSdk;")
        for (name in listOf("logEvent", "logEventNoInterceptor", "setUserProperty")) {
            measurement.methods.filter { it.name == name && it.implementation != null }
                .ifEmpty { error("AppMeasurementSdk has no $name") }
                .forEach { assertReturnsEarlyVoid(it, it.label()) }
        }

        val appsFlyer = classes.filter {
            it.superclass == "Lcom/appsflyer/AppsFlyerLib;" && !AccessFlags.ABSTRACT.isSet(it.accessFlags)
        }
        assertTrue(appsFlyer.isNotEmpty(), "no concrete AppsFlyerLib subclass")
        for (impl in appsFlyer) {
            for (name in listOf("start", "logEvent", "logSession", "logAdRevenue")) {
                impl.methods.filter { it.name == name && it.implementation != null }
                    .ifEmpty { error("${impl.type} has no $name") }
                    .forEach { assertReturnsEarlyVoid(it, it.label()) }
            }
            // Gone from the AppsFlyer SDK in 3.5.4; still patched where it exists.
            impl.methods.filter { it.name == "setCustomerIdAndLogSession" && it.implementation != null }
                .forEach { assertReturnsEarlyVoid(it, it.label()) }
            impl.methods.filter { it.name == "init" && it.implementation != null }.ifEmpty { error("${impl.type} has no init") }.forEach {
                assertTrue(it.instructions().firstOrNull()?.opcode == Opcode.RETURN_OBJECT, "${it.label()} does not return this at once")
            }
        }

        val adjust = cls("Lcom/adjust/sdk/Adjust;")
        for (name in listOf("initSdk", "trackEvent", "trackAdRevenue")) {
            assertReturnsEarlyVoid(adjust.methods.single { it.name == name }, "Adjust.$name")
        }

        val manifestFile = workDir.walkTopDown()
            .filter { it.name == "AndroidManifest.xml" && it.readText().contains("firebase_analytics_collection_deactivated") }
            .firstOrNull() ?: error("no decoded AndroidManifest.xml with the telemetry meta-data under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        val application = manifest.children("application").single()
        val metaData = application.children("meta-data")
            .filter { it.parentNode == application }
            .groupBy({ it.getAttribute("android:name") }, { it.getAttribute("android:value") })
        for ((name, value) in mapOf(
            "firebase_analytics_collection_deactivated" to "true",
            "google_analytics_adid_collection_enabled" to "false",
            "firebase_crashlytics_collection_enabled" to "false",
        )) {
            check(metaData[name] == listOf(value)) { "meta-data $name is ${metaData[name]}, expected [$value]" }
        }

        // Hide premium banners, step 1: the feed's membership unit is never recognised.
        assertForcedBoolean(
            cls("Lcom/fyxtech/muslim/protobuf/InfoStreamProto\$InfoStreamUnit;").method("hasMembershipInfo", listOf()),
            expected = false,
            label = "InfoStreamUnit.hasMembershipInfo()",
        )

        // Step 0: the membership discount pop-up list is always empty.
        val popupInfos = cls("Lcom/fyxtech/muslim/protobuf/LocationResourceProto\$GetMembershipDiscountPopupRes;")
            .method("getInfosList", listOf()).instructions()
        val emptyList = (popupInfos[0] as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            emptyList?.definingClass == "Ljava/util/Collections;" && emptyList.name == "emptyList" &&
                popupInfos[1].opcode == Opcode.MOVE_RESULT_OBJECT && popupInfos[2].opcode == Opcode.RETURN_OBJECT,
            "GetMembershipDiscountPopupRes.getInfosList() does not return an empty list",
        )

        // Step 2: VipCardView forces GONE in setVisibility and hides itself in every constructor.
        val vipCard = cls(VIP_CARD_VIEW)
        val setVisibility = vipCard.method("setVisibility", listOf("I"))
        val gone = setVisibility.instructions().firstOrNull() as? NarrowLiteralInstruction
        assertTrue(gone != null && gone.narrowLiteral == 8, "VipCardView.setVisibility does not force GONE first")
        val constructors = vipCard.methods.filter { it.name == "<init>" && it.implementation != null }
        assertTrue(constructors.isNotEmpty(), "VipCardView has no constructor")
        for (constructor in constructors) {
            val insns = constructor.instructions()
            val returns = insns.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            assertTrue(returns.isNotEmpty(), "${constructor.label()} has no return-void")
            for ((index, _) in returns) {
                val call = (insns.getOrNull(index - 1) as? ReferenceInstruction)?.reference as? MethodReference
                val literal = insns.getOrNull(index - 2) as? NarrowLiteralInstruction
                assertTrue(
                    call?.definingClass == VIP_CARD_VIEW && call.name == "setVisibility" && literal?.narrowLiteral == 8,
                    "${constructor.label()} does not hide the card before returning (found $call)",
                )
            }
        }

        // Hide feed clutter: each unit accessor answers false, so the stream builder drops it.
        val unit = cls("Lcom/fyxtech/muslim/protobuf/InfoStreamProto\$InfoStreamUnit;")
        for (name in listOf(
            "hasLoginGuide",
            "hasNearby",
            "hasPostInfo",
            "hasStore",
            "hasFirstRecharge",
            "hasWatchAdWinRewards",
            "hasAdTower",
            "hasActivityBanner",
        )) {
            val accessor = unit.methods.singleOrNull {
                it.name == name && it.returnType == "Z" && it.params().isEmpty()
            } ?: error("$INFO_STREAM_UNIT->$name()Z not found")
            assertForcedBoolean(accessor, expected = false, label = "${unit.type}->$name()")
        }

        // Hide activity banners (#135, 2026-11-11): no server resource is selected for the home
        // pop-up (e.g. "SMASH & WIN") or the floating sticky icon (Smash / GIFTS).
        val conf = cls("Lcom/fyxtech/muslim/protobuf/LocationResourceProto\$LocationConf;")
        for (name in listOf("hasHomePopupConf", "hasNewHomePopupConf", "hasHomeStickyConf", "hasNewHomeStickyConf")) {
            val accessor = conf.methods.singleOrNull {
                it.name == name && it.returnType == "Z" && it.params().isEmpty()
            } ?: error("${conf.type}->$name()Z not found")
            assertForcedBoolean(accessor, expected = false, label = "${conf.type}->$name()")
        }

        // Hide Ummah tab: the AvailableModule constructor (found by its toString text) starts with
        // const/4 p1, 0x0, so hasUmmah is always stored false.
        val module = classes.singleOrNull { c ->
            c.methods.any { it.name == "toString" && it.referencesString("AvailableModule(hasUmmah=") }
        } ?: error("AvailableModule class not found by its toString text")
        val ctor = module.methods.singleOrNull { it.name == "<init>" && it.params() == listOf("Z", "Z") }
            ?: error("${module.type}-><init>(ZZ)V not found")
        val first = ctor.instructions().first()
        val pRegister = ctor.implementation!!.registerCount - 2 // p1: (ZZ) has 3 ins incl. this, p0 = registers - 3
        assertTrue(
            first.opcode == Opcode.CONST_4 &&
                (first as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == pRegister &&
                (first as NarrowLiteralInstruction).narrowLiteral == 0,
            "${ctor.label()} does not start with const/4 p1, 0x0; first is ${first.opcode}",
        )

        // Hide shortcut promotions (#135): setDiscoverData first passes its list (p1) through the
        // extension's filter and stores the result back into p1; the extension is merged.
        val filter = "Lapp/template/extension/wemuslim/ShortcutFilter;"
        assertTrue(classes.any { it.type == filter }, "$filter was not merged into the dex")
        assertTrue(
            classes.any { it.type == "Lapp/template/extension/wemuslim/ShortcutLinks;" },
            "ShortcutLinks was not merged into the dex",
        )
        val setDiscoverData = cls("Lcom/fyxtech/muslim/worship/home/view/HomeStreamListView;")
            .method("setDiscoverData", listOf("Ljava/util/List;"))
        val discoverInsns = setDiscoverData.instructions()
        val p1 = setDiscoverData.implementation!!.registerCount - 1 // (List) has 2 ins incl. this
        val filterCall = discoverInsns[0]
        val filterRef = (filterCall as? ReferenceInstruction)?.reference as? MethodReference
        val filterArgs = when (filterCall) {
            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction ->
                (filterCall.startRegister until filterCall.startRegister + filterCall.registerCount).toList()
            is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction ->
                listOf(filterCall.registerC).take(filterCall.registerCount)
            else -> emptyList()
        }
        assertTrue(
            filterCall.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                filterRef?.definingClass == filter && filterRef.name == "filterDiscover" &&
                filterRef.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") &&
                filterRef.returnType == "Ljava/util/List;" && filterArgs == listOf(p1),
            "setDiscoverData does not start with $filter->filterDiscover(p1); first is ${filterCall.opcode} $filterRef $filterArgs",
        )
        val moveResult = discoverInsns[1]
        assertTrue(
            moveResult.opcode == Opcode.MOVE_RESULT_OBJECT &&
                (moveResult as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == p1,
            "setDiscoverData does not move the filtered list back into p1; second is ${moveResult.opcode}",
        )

        // Hide Messages tab (#135, 2026-11-26), step 1: the tab model (found by its type method that
        // returns the five tab names) stores visible = false for type 3. Stock <init>(I)V has no
        // add-int/lit8 at all; the patched one has add-int/lit8 p1, p1, -3; if-nez p1; iput-boolean p1.
        val tabNames = listOf("home", "worship", "ummah", "message", "me")
        val tabModel = classes.singleOrNull { c ->
            c.methods.any { m ->
                m.returnType == "Ljava/lang/String;" && m.params().isEmpty() && tabNames.all { m.referencesString(it) }
            }
        } ?: error("tab model class (type method with home/worship/ummah/message/me) not found")
        // 3.6.0 has a second model, a subclass for the Ramadan look of the bar with its own fields.
        val tabModels = listOf(tabModel) + classes.filter { it.superclass == tabModel.type }
        assertEquals(2, tabModels.size, "tab models ${tabModels.map { it.type }}")
        for (model in tabModels) {
            val tabCtor = model.methods.single { it.name == "<init>" && it.params() == listOf("I") }
            val tabInsns = tabCtor.instructions()
            val tabAdd = tabInsns.indexOfFirst { it.opcode == Opcode.ADD_INT_LIT8 }
            assertTrue(tabAdd >= 0, "${tabCtor.label()} has no add-int/lit8 (Hide Messages tab step 1 missing)")
            val tabP1 = tabCtor.implementation!!.registerCount - 1
            val addInsn = tabInsns[tabAdd] as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
            assertTrue(
                (tabInsns[tabAdd] as NarrowLiteralInstruction).narrowLiteral == -3 &&
                    addInsn.registerA == tabP1 && addInsn.registerB == tabP1 &&
                    tabInsns[tabAdd - 1].opcode == Opcode.IGET &&
                    tabInsns[tabAdd + 1].opcode == Opcode.IF_NEZ &&
                    tabInsns[tabAdd + 2].opcode == Opcode.IPUT_BOOLEAN &&
                    tabInsns.last().opcode == Opcode.RETURN_VOID,
                "${tabCtor.label()} does not store false for type 3 before returning",
            )
            val tabStore = (tabInsns[tabAdd + 2] as ReferenceInstruction).reference as FieldReference
            val tabLoad = (tabInsns[tabAdd - 1] as ReferenceInstruction).reference as FieldReference
            assertTrue(
                tabStore.definingClass == model.type && tabStore.type == "Z" && tabLoad.type == "I" &&
                    tabLoad.definingClass == model.type,
                "${tabCtor.label()} reads/stores the wrong fields: $tabLoad / $tabStore",
            )
        }
        // The type method keeps mapping 3 to "message" (checked statically on 3.6.0: const/4 3 then
        // if-eq to the const-string "message" block); the constant 3 above relies on it.

        // Step 2: MainActivity's pager builder (found by the string "messageTab") no longer adds the
        // message page: the null check that jumps to the "messageTab" error is not followed by an
        // ArrayList.add any more, while those of the other four pages still are.
        val pagerBuilder = allMethods.singleOrNull {
            it.implementation != null && it.returnType == "V" && it.referencesString("messageTab")
        } ?: error("pager builder (string messageTab) not found or not unique")
        val pagerInsns = pagerBuilder.instructions()
        fun Int.isArrayListAdd() = (pagerInsns[this] as? ReferenceInstruction)?.reference.let {
            it is MethodReference && it.definingClass == "Ljava/util/ArrayList;" && it.name == "add"
        }
        fun stringIndex(value: String) = pagerInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
        }
        val pagerOffsets = pagerInsns.runningFold(0) { offset, insn -> offset + insn.codeUnits }
        fun pageIsAdded(page: String): Boolean {
            val error = pagerOffsets[stringIndex(page).also { assertTrue(it >= 0, "pager builder has no \"$page\"") }]
            val check = pagerInsns.indices.single {
                val branch = pagerInsns[it] as? com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
                branch?.opcode == Opcode.IF_EQZ && pagerOffsets[it] + branch.codeOffset == error
            }
            return (check + 1).isArrayListAdd()
        }
        assertEquals(
            listOf("homeTab", "prayerTab", "ummahTab", "meTab"),
            listOf("homeTab", "prayerTab", "ummahTab", "messageTab", "meTab").filter(::pageIsAdded),
            "pages the pager builder adds",
        )
        assertTrue(
            pagerInsns.indices.count { it.isArrayListAdd() } == 4,
            "pager builder should still add four pages, adds ${pagerInsns.indices.count { it.isArrayListAdd() }}",
        )

        // Step 3: the unread dot. The count setter (layout class, (int, boolean)V, reads
        // msgMainTabRedDotView) starts by hiding it and returning; the binding step hides it too.
        fun Method.readsRedDot() = instructions().any {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "msgMainTabRedDotView"
        }
        val navLayout = cls("Lcom/fyxtech/muslim/widget/mainnavigation/MainBottomNavigationLayout;")
        fun Method.hidesRedDot(label: String) {
            val body = instructions()
            val call = body.indexOfFirst {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                it.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Landroid/view/View;" && ref.name == "setVisibility"
            }
            assertTrue(call >= 0, "$label never calls View.setVisibility")
            val gone = body.subList(0, call).lastOrNull { it.opcode == Opcode.CONST_16 } as? NarrowLiteralInstruction
            assertTrue(gone?.narrowLiteral == 8, "$label does not load GONE before setVisibility")
            assertTrue(body.getOrNull(call + 1)?.opcode.let { it == Opcode.RETURN_VOID }, "$label does not return after hiding the dot")
        }
        val dotSetter = navLayout.methods.single {
            it.implementation != null && it.returnType == "V" && it.params() == listOf("I", "Z") && it.readsRedDot()
        }
        dotSetter.hidesRedDot("unread setter ${dotSetter.label()}")
        val dotBind = navLayout.methods.single {
            it.implementation != null && it.returnType == "V" && it.readsRedDot() &&
                it.params() == listOf("Lcom/fyxtech/muslim/databinding/MainLayoutBottomNavigationBinding;")
        }
        // The binding step hides the dot through ViewHider.gone right after reading it into p1.
        val viewHider = "Lapp/template/extension/wemuslim/ViewHider;"
        assertTrue(classes.any { it.type == viewHider }, "$viewHider was not merged into the dex")
        val bindInsns = dotBind.instructions()
        val bindRead = bindInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "msgMainTabRedDotView"
        }
        val hideCall = (bindInsns.getOrNull(bindRead + 1) as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            bindRead >= 0 && bindInsns[bindRead + 1].opcode == Opcode.INVOKE_STATIC &&
                hideCall?.definingClass == viewHider && hideCall.name == "gone",
            "${dotBind.label()} does not hide the dot with ViewHider.gone right after reading it",
        )

        // Hide Me tab rows, step 1: the Me menu view model constructor (found by its three router paths,
        // not by name) keeps exactly one ArrayList.add, the one after "me/setting" (stock has eight).
        val menuRows = allMethods.singleOrNull {
            it.name == "<init>" && it.implementation != null && it.params().isEmpty() &&
                listOf("me/setting", "miniapp/list", "wallet/donation").all { route -> it.referencesString(route) }
        } ?: error("Me menu view model constructor (me/setting + miniapp/list + wallet/donation) not found or not unique")
        val menuInsns = menuRows.instructions()
        val menuAdds = menuInsns.indices.filter { index ->
            (menuInsns[index] as? ReferenceInstruction)?.reference.let {
                it is MethodReference && it.definingClass == "Ljava/util/ArrayList;" && it.name == "add"
            }
        }
        val settingsRoute = menuInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "me/setting"
        }
        assertTrue(
            menuAdds.size == 1 && settingsRoute in 0 until menuAdds.single(),
            "${menuRows.label()} must keep only the ArrayList.add after \"me/setting\"; adds at $menuAdds, route at $settingsRoute",
        )
        // The dropped rows' titles are still constructed but never listed; the Settings title stays.
        assertTrue(menuRows.referencesString("me/setting"), "${menuRows.label()} lost the Settings row")

        // Step 3: the "Log in" prompt card is removed from its parent as the binding is built: the
        // MeFragmentMainBinding constructor starts with ViewHider.remove(<its one CardView parameter>).
        val meBinding = cls("Lcom/fyxtech/muslim/bizme/databinding/MeFragmentMainBinding;")
        val bindingCtor = meBinding.methods.single {
            it.name == "<init>" && it.implementation != null && it.params().count { p -> p == "Landroidx/cardview/widget/CardView;" } == 1
        }
        val bindingFirst = bindingCtor.instructions().first()
        val removeRef = (bindingFirst as? ReferenceInstruction)?.reference as? MethodReference
        val cardParam = bindingCtor.params().indexOf("Landroidx/cardview/widget/CardView;")
        val cardRegister = bindingCtor.implementation!!.registerCount - bindingCtor.params().size + cardParam
        val rangeStart = (bindingFirst as? com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction)?.startRegister
        assertTrue(
            bindingFirst.opcode == Opcode.INVOKE_STATIC_RANGE &&
                removeRef?.definingClass == "Lapp/template/extension/wemuslim/ViewHider;" && removeRef.name == "remove" &&
                rangeStart == cardRegister,
            "${bindingCtor.label()} does not start with ViewHider.remove(cvLoginPrompt); first is ${bindingFirst.opcode} $removeRef $rangeStart/$cardRegister",
        )

        // Hide Me tab extras: each of the three views forces GONE in setVisibility and hides itself in
        // every constructor (the same shape as the VipCardView check above; stock has no setVisibility).
        for (type in listOf(
            "Lcom/fyxtech/muslim/about/module/main/FriendsNumberView;",
            "Lcom/fyxtech/muslim/about/point/card/MeMainBadgeCardView;",
            "Lcom/fyxtech/muslim/about/module/main/ImportantFuncView;",
            // Hide Me tab rows: the login / profile header container (userLoginContainer).
            "Lcom/fyxtech/muslim/about/widget/CollapsingMeasureHeightConstraintLayout;",
            // Hide Ad-Free button: the same shape on the Home/Prayer top-bar pill.
            "Lcom/fyxtech/muslim/worship/dailygolds/DailyGoldsView;",
        )) {
            val view = cls(type)
            val visibility = view.method("setVisibility", listOf("I"))
            val first = visibility.instructions().firstOrNull() as? NarrowLiteralInstruction
            assertTrue(first != null && first.narrowLiteral == 8, "$type.setVisibility does not force GONE first")
            val viewConstructors = view.methods.filter { it.name == "<init>" && it.implementation != null }
            assertTrue(viewConstructors.isNotEmpty(), "$type has no constructor")
            for (constructor in viewConstructors) {
                val insns = constructor.instructions()
                val thisRegister = constructor.implementation!!.registerCount - constructor.params().size - 1
                // A constructor that reuses p0 (MeMainBadgeCardView) hides the view through
                // ViewHider.gone(p0) right after its <init> call instead.
                val reusesThis = insns.any {
                    (it as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA == thisRegister &&
                        (it.opcode.setsRegister() || it.opcode.setsWideRegister())
                }
                if (reusesThis) {
                    val initIndex = insns.indexOfFirst {
                        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                        it.opcode == Opcode.INVOKE_DIRECT && ref?.name == "<init>" &&
                            (ref.definingClass == view.superclass || ref.definingClass == type) &&
                            (it as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction)?.registerC == thisRegister
                    }
                    val gone = (insns.getOrNull(initIndex + 1) as? ReferenceInstruction)?.reference as? MethodReference
                    assertTrue(
                        initIndex >= 0 && insns[initIndex + 1].opcode == Opcode.INVOKE_STATIC &&
                            gone?.definingClass == "Lapp/template/extension/wemuslim/ViewHider;" && gone.name == "gone",
                        "${constructor.label()} reuses p0 but does not call ViewHider.gone right after <init>",
                    )
                    continue
                }
                val exits = insns.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
                assertTrue(exits.isNotEmpty(), "${constructor.label()} has no return-void")
                for ((index, _) in exits) {
                    val call = (insns.getOrNull(index - 1) as? ReferenceInstruction)?.reference as? MethodReference
                    val literal = insns.getOrNull(index - 2) as? NarrowLiteralInstruction
                    assertTrue(
                        call?.definingClass == type && call.name == "setVisibility" && literal?.narrowLiteral == 8,
                        "${constructor.label()} does not hide the view before returning (found $call)",
                    )
                }
            }
        }
    }
}
