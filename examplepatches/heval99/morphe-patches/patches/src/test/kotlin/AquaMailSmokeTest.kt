import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.io.File

private const val PKG = "org.kman.AquaMail"
private const val LICENSE_MANAGER = "Lorg/kman/AquaMail/data/LicenseManager;"
private const val LICENSE_DATA = "Lorg/kman/AquaMail/licensing/LicenseData;"
private const val FEATURE = "Lorg/kman/AquaMail/coredefs/Feature;"
private const val LINK_CLEANER = "Lapp/template/extension/aquamail/LinkCleaner;"
private const val URI = "Landroid/net/Uri;"

class AquaMailSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Aqua Mail patches unlock premium, turn off telemetry and ads and clean opened links`() {
        assertEquals(false, app.template.patches.aquamail.attachments.warnAboutForgottenAttachmentsPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/aquamail/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "2.8.4",
            patchNames = setOf("Enable Premium", "Disable telemetry", "Disable ads", "Clean tracking links", "Warn about forgotten attachments"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        assertTelemetryDisabled(classes)
        assertAdsDisabled(classes)
        assertLinksCleaned(classes)
        assertMenuTextCleaned(classes)
        assertAttachmentReminder(classes)

        val licenseManager = classes.firstOrNull { it.type == LICENSE_MANAGER }
            ?: error("LicenseManager not found in emitted dexes")

        // The UI consumes the numeric level directly.
        assertReturnsInt(licenseManager.method("getLicenseLevel"), expected = 40, label = "LicenseManager.getLicenseLevel()")
        assertReturnsMethodCall(
            licenseManager.method("getLicenseType"),
            targetClass = LICENSE_MANAGER,
            targetName = "getLicenseTypeInApp",
            label = "LicenseManager.getLicenseType()",
        )

        // Issue #16: on a free install getLicenseData() returned null, and the account
        // list, the prefs license line and the account-limit logic gate on a non-null
        // snapshot before consulting any forced getter. The patched method must return a
        // licensed snapshot: new-instance LicenseData, state = 1, confirm deadline +
        // expiry = far future, returned before the original (now dead) body runs.
        assertLicensedSnapshot(licenseManager.method("getLicenseData"))

        assertForcedBoolean(licenseManager.method("isPro"), expected = true, label = "LicenseManager.isPro()")
        assertForcedBoolean(licenseManager.method("isPremium"), expected = true, label = "LicenseManager.isPremium()")
        assertForcedBoolean(licenseManager.method("isLicensedVersion"), expected = true, label = "LicenseManager.isLicensedVersion()")
        assertForcedBoolean(licenseManager.method("isFree"), expected = false, label = "LicenseManager.isFree()")
        assertForcedBoolean(
            licenseManager.method("isFeatureLockedForLicense", listOf(FEATURE)),
            expected = false, label = "LicenseManager.isFeatureLockedForLicense(Feature)",
        )

        val lockFeatures = classes.firstOrNull { it.type == "Lorg/kman/AquaMail/data/LockFeatures;" }
            ?: error("LockFeatures not found in emitted dexes")
        assertForcedBoolean(
            lockFeatures.method("isFeatureLocked", listOf(FEATURE)),
            expected = false, label = "LockFeatures.isFeatureLocked(Feature)",
        )
    }

    private fun Method.insns(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    private fun Method.hasString(value: String) = insns().any { it.stringRef() == value }

    private fun Method.calls(definingClass: String, name: String) =
        insns().any { insn -> insn.methodRef()?.let { it.definingClass == definingClass && it.name == name } == true }

    private fun List<ClassDef>.methodsWhere(predicate: (ClassDef, Method) -> Boolean): List<Method> =
        flatMap { classDef -> classDef.methods.filter { predicate(classDef, it) } }

    private fun Method.label() = "$definingClass->$name"

    // Opcode plus first register of each instruction: enough to show that nothing but the
    // inserted constants differs from the stock method.
    private fun List<Instruction>.shape() = map { insn ->
        "${insn.opcode}:${(insn as? OneRegisterInstruction)?.registerA}"
    }

    private fun assertTelemetryDisabled(classes: List<ClassDef>) {
        // 1. Firebase manifest switches (Analytics, Crashlytics, Sessions; no Performance).
        assertFirebaseSwitchesForced(classes, analytics = true, crashlytics = true, sessions = true, performance = false)

        // 2. TrackersHelper: every getBoolean of both privacy prefs is overwritten with false in
        // the move-result register, and nothing else in the method changed.
        val trackers = classes.methodsWhere { _, method ->
            method.hasString("TrackersHelper") && method.hasString("prefsAnalyticsEnable") &&
                method.hasString("prefsCrashReportsEnable")
        }
        assertTrue(trackers.size >= 3, "expected TrackersHelper init, pref-change and auto-init methods, found ${trackers.map { it.label() }}")
        assertTrue(trackers.any { it.hasString("Initializing trackers") }, "TrackersHelper init method not among ${trackers.map { it.label() }}")
        for (method in trackers) {
            val insns = method.insns()
            val forced = mutableListOf<Int>()
            for ((index, insn) in insns.withIndex()) {
                val call = insn.methodRef() ?: continue
                if (call.definingClass != "Landroid/content/SharedPreferences;" || call.name != "getBoolean") continue
                val keyRegister = (insn as FiveRegisterInstruction).registerD
                val key = insns.subList(0, index).lastOrNull {
                    it.opcode == Opcode.CONST_STRING && (it as OneRegisterInstruction).registerA == keyRegister
                }?.stringRef()
                if (key != "prefsAnalyticsEnable" && key != "prefsCrashReportsEnable") continue
                val moveResult = insns.getOrNull(index + 1)
                val override = insns.getOrNull(index + 2)
                assertTrue(moveResult?.opcode == Opcode.MOVE_RESULT, "${method.label()}: \"$key\" read has no move-result")
                assertTrue(
                    override?.opcode == Opcode.CONST_4 && (override as NarrowLiteralInstruction).narrowLiteral == 0 &&
                        (override as OneRegisterInstruction).registerA == (moveResult as OneRegisterInstruction).registerA,
                    "${method.label()}: \"$key\" read is not overwritten with false in its result register " +
                        "(next instruction ${override?.opcode})",
                )
                forced += index + 2
            }
            assertTrue(forced.size == 2, "${method.label()}: expected both privacy prefs forced off, forced ${forced.size}")
            val stock = StockMethods.find(method)
            if (StockMethods.available) {
                assertTrue(stock != null, "${method.label()}: no stock method to compare")
                assertTrue(
                    insns.filterIndexed { index, _ -> index !in forced }.shape() == stock!!.insns().shape(),
                    "${method.label()}: the patch changed more than the two pref results",
                )
            }
        }

        // 3. AppsFlyer is never initialised or started.
        val appsFlyerStart = classes.methodsWhere { _, method ->
            method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/app/Application;") &&
                method.calls("Lcom/appsflyer/AppsFlyerLib;", "start") &&
                method.insns().any { it.stringRef()?.startsWith("AppsFlyer will NOT be initialized") == true }
        }
        assertTrue(appsFlyerStart.size == 1, "expected one AppsFlyer start method, found ${appsFlyerStart.map { it.label() }}")
        assertReturnsEarlyVoid(appsFlyerStart.single(), "AppsFlyer init/start")

        // 4. Adjust is never created.
        val adjustCreate = classes.methodsWhere { _, method ->
            method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/app/Application;") &&
                method.hasString("sandbox") && method.hasString("production") &&
                method.calls("Lcom/adjust/sdk/Adjust;", "onCreate")
        }
        assertTrue(adjustCreate.size == 1, "expected one Adjust.onCreate wrapper, found ${adjustCreate.map { it.label() }}")
        assertReturnsEarlyVoid(adjustCreate.single(), "Adjust.onCreate wrapper")
    }

    private fun assertAdsDisabled(classes: List<ClassDef>) {
        val promoManager = "Lorg/kman/AquaMail/promo/PromoManager_Market;"

        // 1. PromoManager_Market's ads-allowed check (static (Context)Z reading one debug flag and
        // calling the free-user check) answers false; the free-user check itself is unchanged.
        val freeUserCheck = classes.methodsWhere { _, method ->
            method.returnType == "Z" && method.hasString("org.kman.AquaMail.UnlockerMarket") &&
                method.hasString("org.kman.AquaMail.UnlockerPayPro")
        }.singleOrNull() ?: error("free-user check (unlocker package names) not found")
        assertTrue(
            freeUserCheck.insns().firstOrNull()?.opcode == Opcode.CONST_STRING,
            "the free-user check must stay stock; first instruction is ${freeUserCheck.insns().firstOrNull()?.opcode}",
        )
        val adsAllowed = classes.methodsWhere { classDef, method ->
            classDef.type == promoManager && AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
                method.calls(freeUserCheck.definingClass, freeUserCheck.name) &&
                method.insns().count { insn ->
                    insn.opcode == Opcode.SGET_BOOLEAN &&
                        ((insn as ReferenceInstruction).reference as FieldReference).definingClass == promoManager
                } == 1
        }
        assertTrue(adsAllowed.size == 1, "expected one ads-allowed check in PromoManager_Market, found ${adsAllowed.map { it.label() }}")
        assertForcedBoolean(adsAllowed.single(), expected = false, label = "PromoManager_Market ads-allowed check")

        // 2. The exit ad's show check answers false.
        val exitAd = classes.methodsWhere { classDef, method ->
            classDef.type.startsWith("Lorg/kman/AquaMail/promo/AppExitAdActivity\$") && method.returnType == "Z" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/app/Activity;") &&
                method.calls(LICENSE_MANAGER, "isLicensedVersion")
        }
        assertTrue(exitAd.size == 1, "expected one exit ad show check, found ${exitAd.map { it.label() }}")
        assertForcedBoolean(exitAd.single(), expected = false, label = "AppExitAdActivity exit ad show check")
    }

    private fun assertLinksCleaned(classes: List<ClassDef>) {
        // 1. The extension is merged with its public static Uri clean(Uri).
        val cleaner = classes.firstOrNull { it.type == LINK_CLEANER } ?: error("$LINK_CLEANER was not merged")
        val clean = cleaner.methods.singleOrNull {
            it.name == "clean" && it.parameterTypes.map(CharSequence::toString) == listOf(URI)
        } ?: error("$LINK_CLEANER has no single clean(Uri)")
        assertTrue(
            AccessFlags.STATIC.isSet(clean.accessFlags) && AccessFlags.PUBLIC.isSet(clean.accessFlags) &&
                clean.parameterTypes.map(CharSequence::toString) == listOf(URI) && clean.returnType == URI,
            "$LINK_CLEANER->clean is not public static Uri(Uri)",
        )

        // 2. The static link dispatcher, found like the patch: (String, Activity, MailAccount, Uri)V
        // with the browser extras, the not-found log and a call into the chrometabs package.
        val dispatchers = classes.methodsWhere { _, method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "Landroid/app/Activity;", "Lorg/kman/AquaMail/mail/MailAccount;", URI) &&
                method.hasString("com.android.browser.application_id") && method.hasString("create_new_tab") &&
                method.hasString("Activity for %s not found: %s") &&
                method.insns().any { it.methodRef()?.definingClass?.startsWith("Lorg/kman/AquaMail/chrometabs/") == true }
        }
        assertTrue(dispatchers.size == 1, "expected one link dispatcher, found ${dispatchers.map { it.label() }}")
        val dispatcher = dispatchers.single()
        val insns = dispatcher.insns()
        val p3 = dispatcher.implementation!!.registerCount - 1

        // 3. It starts with p3 = LinkCleaner.clean(p3).
        val hook = insns.getOrNull(0)
        val call = hook?.methodRef()
        assertTrue(
            hook?.opcode == Opcode.INVOKE_STATIC_RANGE && call?.definingClass == LINK_CLEANER && call.name == "clean" &&
                (hook as RegisterRangeInstruction).startRegister == p3 && hook.registerCount == 1,
            "${dispatcher.label()}: first instruction is not invoke-static/range {p3 (v$p3)} LinkCleaner.clean; " +
                "found ${hook?.opcode} ${call?.definingClass}->${call?.name}",
        )
        val result = insns.getOrNull(1)
        assertTrue(
            result?.opcode == Opcode.MOVE_RESULT_OBJECT && (result as OneRegisterInstruction).registerA == p3,
            "${dispatcher.label()}: the cleaned link is not written back to p3 (v$p3); found ${result?.opcode}",
        )

        // 4. The stock body follows unchanged and still reads the link from p3 first (getScheme).
        val first = insns.getOrNull(2)
        assertTrue(
            first?.opcode == Opcode.INVOKE_VIRTUAL && first.methodRef()?.name == "getScheme" &&
                (first as FiveRegisterInstruction).registerC == p3,
            "${dispatcher.label()}: the stock body does not start with p3.getScheme(); found ${first?.opcode}",
        )
        val stock = StockMethods.find(dispatcher)
        if (StockMethods.available) {
            assertTrue(stock != null, "${dispatcher.label()}: no stock method to compare")
            assertTrue(
                insns.drop(2).shape() == stock!!.insns().shape() && insns.size == stock.insns().size + 2,
                "${dispatcher.label()}: the patch changed more than the two hook instructions",
            )
        }
    }

    /** The message's long-press menu: Copy and Share clean their text between loading it and passing it on. */
    private fun assertMenuTextCleaned(classes: List<ClassDef>) {
        val clean = "$LINK_CLEANER->cleanText(Ljava/lang/String;)Ljava/lang/String;"
        val cleaner = classes.single { it.type == LINK_CLEANER }.method("cleanText", listOf("Ljava/lang/String;"))
        assertTrue(AccessFlags.STATIC.isSet(cleaner.accessFlags) && AccessFlags.PUBLIC.isSet(cleaner.accessFlags), "cleanText is not public static")

        fun Method.call(owner: String, name: String) =
            insns().withIndex().filter { (_, insn) -> insn.methodRef()?.let { it.definingClass == owner && it.name == name } == true }.map { it.index }
        val items = classes.flatMap { it.methods }.filter { it.name == "onMenuItemClick" && it.implementation != null }
        val copy = items.single { it.call("Lorg/kman/Compat/core/ClipboardCompat;", "putText").isNotEmpty() }
        val share = items.single { item ->
            item.insns().any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "webview_context_menu_send" }
        }
        for ((label, item, call) in listOf(
            Triple("copy", copy, "Lorg/kman/Compat/core/ClipboardCompat;" to "putText"),
            Triple("share", share, "Landroid/content/Intent;" to "putExtra"),
        )) {
            val stock = stockOf(item)
            val at = stock.call(call.first, call.second).single()
            val load = stock.insns()[at - 1]
            assertTrue(load.opcode == Opcode.IGET_OBJECT && load.fieldRef()?.type == "Ljava/lang/String;", "$label: the text is not loaded right before it is used")
            val text = load.registerOf()
            // The last argument of the call is that text.
            val use = stock.insns()[at] as FiveRegisterInstruction
            assertTrue(use.registerCount == 3 && use.registerE == text, "$label: v$text is not what ${call.second} takes")
            assertInserted(label, item, mapOf(at to listOf("invoke-static/range v$text..+1 $clean", "move-result-object v$text")), takesJumps = false)
        }
    }

    private fun fieldRefAt(method: Method, index: Int): FieldReference? =
        (method.insns().getOrNull(index) as? ReferenceInstruction)?.reference as? FieldReference

    private fun assertLicensedSnapshot(method: Method) {
        val insns = method.insns()
        val prefix = "LicenseManager.getLicenseData() licensed snapshot"
        assertTrue(
            insns.getOrNull(0)?.opcode == Opcode.NEW_INSTANCE &&
                (insns[0] as? ReferenceInstruction)?.reference.let { ref ->
                    (ref as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)?.type == LICENSE_DATA
                },
            "$prefix does not start with new-instance $LICENSE_DATA; " +
                "first instruction is ${insns.getOrNull(0)?.opcode}"
        )
        assertTrue(
            insns.getOrNull(1)?.opcode == Opcode.INVOKE_DIRECT,
            "$prefix does not construct LicenseData; second instruction is ${insns.getOrNull(1)?.opcode}"
        )
        val stateWrite = insns.getOrNull(3)
        assertTrue(
            stateWrite?.opcode == Opcode.IPUT &&
                (stateWrite as? ReferenceInstruction)?.reference.let { ref ->
                    ref is FieldReference && ref.definingClass == LICENSE_DATA && ref.type == "I"
                },
            "$prefix does not write the licensed state (int) field; fourth instruction is ${stateWrite?.opcode}"
        )
        val deadlineWrites = listOf(5, 6).mapNotNull { i ->
            insns.getOrNull(i)?.takeIf { it.opcode == Opcode.IPUT_WIDE }?.let { insn ->
                (insn as? ReferenceInstruction)?.reference as? FieldReference
            }
        }
        assertTrue(
            deadlineWrites.size == 2 &&
                deadlineWrites.all { it.definingClass == LICENSE_DATA && it.type == "J" } &&
                deadlineWrites[0].name != deadlineWrites[1].name,
            "$prefix does not write two distinct long (deadline/expiry) fields; " +
                "found ${deadlineWrites.mapNotNull { it?.name }}"
        )
        assertTrue(
            insns.getOrNull(7)?.opcode == Opcode.RETURN_OBJECT,
            "$prefix does not return the snapshot; eighth instruction is ${insns.getOrNull(7)?.opcode}"
        )
    }
}
