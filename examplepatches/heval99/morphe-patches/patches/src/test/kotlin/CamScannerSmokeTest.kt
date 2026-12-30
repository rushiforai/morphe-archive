import app.template.patches.camscanner.misc.signature.resignedBuildPatch
import app.template.patches.camscanner.nags.NAG_DIALOGS
import app.template.patches.camscanner.nags.disableNagsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.intsig.camscanner"
private const val VERSION = "7.31.5.2612090000"
private const val VERSION_CODE = 73151

private val PATCHES = setOf(
    "Disable ads",
    "Enable Premium",
    "Remove PDF watermark",
    "Disable telemetry",
    "GmsCore support",
    "Fix cloud sync",
    "Spoof signature",
    "Spoof install source",
    "Disable nags",
)

// SHA-1 of the original IntSig signing certificate.
private const val SIGNATURE_SHA1 = "3573b53feb45b6bc34f56abcae5584c0071df854"

private const val MAIN_ACTIVITY = "Lcom/intsig/camscanner/mainmenu/mainactivity/MainActivity;"
private const val APPLICATION = "Lcom/intsig/camscanner/launch/CsApplication;"
private const val GMS_EXTENSION_CLASS = "Lapp/template/extension/gmscore/GmsCoreSupport;"
private const val SIGN_IN_START = "com.google.android.gms.auth.api.signin.service.START"
private const val GOOGLE_SIGN_IN = "com.google.android.gms.auth.GOOGLE_SIGN_IN"

private const val CONTEXT = "Landroid/content/Context;"
private const val OBJECT = "Ljava/lang/Object;"

class CamScannerSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `CamScanner ads, premium, watermark and telemetry are patched`() {
        val root = repoRoot()
        val apk = File(root, "apks/camscanner/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = VERSION,
            patchNames = PATCHES,
            allPatches = loadAllPatches(newestPatchBundle(root)),
            versionCode = VERSION_CODE,
        )
        val byType = classes.associateBy { it.type }
        val diagnostics = "emitted classes=${classes.size}"

        fun klass(type: String) = byType[type] ?: error("$type not found\n$diagnostics")
        fun method(type: String, name: String, params: List<String> = emptyList()) =
            klass(type).method(name, params)

        // Ads: every interceptor bridge returns true.
        for (type in listOf(
            "Lcom/intsig/advertisement/interfaces/interceptor/AppInterceptor;",
            "Lcom/intsig/advertisement/interfaces/interceptor/PositionInterceptor;",
            "Lcom/intsig/advertisement/interfaces/interceptor/ItemHolderInterceptor;",
            "Lcom/intsig/advertisement/interfaces/interceptor/SourceInterceptor;",
        )) {
            val bridge = klass(type).methods.firstOrNull {
                it.returnType == "Z" && it.parameterTypes == listOf(CONTEXT, OBJECT, OBJECT)
            } ?: error("$type ad bridge not found\n$diagnostics")
            assertForcedBoolean(bridge, expected = true, label = type, diagnostics = diagnostics)
        }

        // Premium: local vip boolean/status/expiry and VipUtil.
        val account = klass("Lcom/intsig/comm/account_data/AccountPreference;")
        assertForcedBoolean(
            methodWithString(account, "qp3sdjd30renew02sd", "Z", emptyList()),
            true,
            "AccountPreference.o8",
            diagnostics,
        )
        assertReturnsWide(
            methodWithString(account, "qp3sdjd79xhdas02sd", "J", emptyList()),
            1L,
            "AccountPreference.status",
            diagnostics,
        )
        assertReturnsWide(
            methodWithString(account, "tkreds3sdvv22ccsx3xd3", "J", emptyList()),
            9999999999L,
            "AccountPreference.expiry",
            diagnostics,
        )
        // The logged-in check (account_state) and KEY_SYNC stay stock: forcing them made a
        // signed-out app think it had a session and pop "login information has expired".
        for ((value, params) in listOf("account_state" to listOf(CONTEXT), "KEY_SYNC" to emptyList())) {
            val stock = methodWithString(account, value, "Z", params)
            val firstOpcode = stock.instructions().firstOrNull()?.opcode
            assertTrue(
                firstOpcode != Opcode.CONST_4 || stock.instructions().getOrNull(1)?.opcode != Opcode.RETURN,
                "AccountPreference \"$value\" getter must not be forced\n$diagnostics",
            )
        }
        assertForcedBoolean(
            methodWithString(
                klass("Lcom/intsig/camscanner/util/VipUtil;"),
                "5c65f9ecd002f4af",
                "Z",
                listOf(CONTEXT),
            ),
            true,
            "VipUtil",
            diagnostics,
        )

        // Watermark and the LogAgent Init overloads.
        assertForcedBoolean(
            methodWithString(
                klass("Lcom/intsig/camscanner/share/rights/ShareRightsUtil;"),
                "checkWatermarkHidden -> watermarkFreeSwitch = ",
                "Z",
                listOf("Lkotlin/jvm/functions/Function0;"),
            ),
            true,
            "ShareRightsUtil.checkWatermarkHidden",
            diagnostics,
        )
        // The "not genuine" check answers by itself now that the patches bring both spoofs: every method stays stock.
        val pirateMethods = klass("Lcom/intsig/camscanner/business/PirateAppControl;").methods.filter { it.implementation != null }
        assertTrue(pirateMethods.any { it.name == "O8" } && pirateMethods.any { it.name == "Oo08" }, "PirateAppControl has other methods\n$diagnostics")
        pirateMethods.forEach { assertUnchangedFromStock(it, "PirateAppControl.${it.name}") }

        val initMethods = klass("Lcom/intsig/logagent/LogAgent;").methods.filter {
            it.name == "Init" && it.returnType == "I"
        }
        assertEquals(3, initMethods.size, "expected three LogAgent.Init overloads\n$diagnostics")
        initMethods.forEachIndexed { index, method ->
            assertReturnsInt(method, 0, "LogAgent.Init#$index", diagnostics)
        }
        // Without an agent record() used to throw, which crashed the What's New dialog path (issue #204).
        assertReturnsEarlyVoid(
            method("Lcom/intsig/logagent/LogAgent;", "record", listOf("Lorg/json/JSONObject;")),
            "LogAgent.record",
            diagnostics,
        )

        // Fix cloud sync: the SyncThread signature guard (found by its salt, like the patch) starts
        // with const/4 v0, 0 + return v0, and the sync entry O00 still calls it unchanged.
        val syncThread = klass("Lcom/intsig/camscanner/tsapp/sync/SyncThread;")
        val guard = syncThread.methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.instructions().any { i -> i.stringRef() == "some_entrance_hide" }
        }
        assertForcedBoolean(guard, expected = false, label = "SyncThread signature guard", diagnostics = diagnostics)
        val stockSync = patchedApkClasses(apk).first { it.type == syncThread.type }
        val entryParams = listOf("I", "I", "I", "J", "Ljava/lang/String;")
        val stockEntry = stockSync.methods.firstOrNull {
            it.name == "O00" && it.parameterTypes.map(CharSequence::toString) == entryParams
        }
        val patchedEntry = syncThread.methods.firstOrNull {
            it.name == "O00" && it.parameterTypes.map(CharSequence::toString) == entryParams
        }
        // 7.30.5 may rename O00; the guard assertion above is the actual cloud-sync fix.
        if (stockEntry != null && patchedEntry != null) {
            assertEquals(
                stockEntry.instructions().map { it.opcode },
                patchedEntry.instructions().map { it.opcode },
                "SyncThread.O00 must stay stock\n$diagnostics",
            )
        }

        // GmsCore support (default, whole-app mode): the extension check starts the launcher's onCreate.
        assertTrue(GMS_EXTENSION_CLASS in byType, "gmscore extension not merged\n$diagnostics")
        val first = method(MAIN_ACTIVITY, "onCreate", listOf("Landroid/os/Bundle;")).instructions().first()
        val call = (first as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            first.opcode == Opcode.INVOKE_STATIC_RANGE && call?.definingClass == GMS_EXTENSION_CLASS &&
                call.name == "checkGmsCore",
            "MainActivity.onCreate does not start with checkGmsCore(p0); got ${first.opcode} $call\n$diagnostics",
        )
        // The sign-in client's start-service action and the sign-in screen's action name MicroG RE.
        val microG = { value: String -> value.replace("com.google", "app.morphe") }
        for (action in listOf(SIGN_IN_START, GOOGLE_SIGN_IN)) {
            val holders = classes.flatMap { c -> c.methods.filter { m -> m.instructions().any { it.stringRef() == microG(action) } } }
            assertTrue(holders.isNotEmpty(), "no method reads ${microG(action)}\n$diagnostics")
            val stale = classes.flatMap { c -> c.methods.filter { m -> m.instructions().any { it.stringRef() == action } } }
            assertTrue(stale.isEmpty(), "$action still names Google Play services in ${stale.map { it.name }}\n$diagnostics")
        }

        assertNagsLeftOut(classes)

        // Issue #228: signature and install-source spoofs.
        assertSpoofSignature(classes, PKG, SIGNATURE_SHA1, APPLICATION)
        assertInstallSourceSpoofed(classes, "com.android.vending")
    }

    /** Disable nags: the queue of start-up dialogs refuses exactly the listed ones, and the rating check answers no. */
    private fun assertNagsLeftOut(classes: List<ClassDef>) {
        assertTrue(disableNagsPatch.default, "Disable nags is selected by default")
        assertTrue(resignedBuildPatch in disableNagsPatch.dependencies, "Disable nags must bring both spoofs along (#287)")
        val dialogs = "Lcom/intsig/camscanner/mainmenu/common/newdialogs"
        val add = classes.single { it.type == "$dialogs/mainpage/MainDialogAction;" }.methods.single { m ->
            m.params() == listOf("$dialogs/AbsDialogControl;") && m.instructions().any { it.stringRef() == "Not In Main Home, Don't add " }
        }
        val stock = (StockMethods.find(add) ?: error("stock MainDialogAction not found")).instructions()
        val patched = add.instructions()
        val inserted = NAG_DIALOGS.size * 2 + 2
        assertEquals(stock.size + inserted, patched.size, "dialog queue size")
        assertEquals(stock.map { it.opcode }, patched.drop(inserted).map { it.opcode }, "the stock dialog queue changed")

        val starts = patched.runningFold(0) { offset, instruction -> offset + instruction.codeUnits }
        fun target(from: Int) = starts.indexOf(starts[from] + (patched[from] as OffsetInstruction).codeOffset)
        val dialog = add.implementation!!.registerCount - 1
        NAG_DIALOGS.forEachIndexed { index, type ->
            val test = patched[index * 2]
            assertEquals(Opcode.INSTANCE_OF to type, test.opcode to test.typeRef(), "dialog $index")
            assertEquals(0 to dialog, (test as TwoRegisterInstruction).let { it.registerA to it.registerB }, "$type registers")
            val branch = patched[index * 2 + 1]
            assertEquals(Opcode.IF_NEZ to 0, branch.opcode to (branch as OneRegisterInstruction).registerA, "$type branch")
            assertEquals(inserted - 1, target(index * 2 + 1), "$type is not left out")
        }
        assertEquals(inserted, target(inserted - 2), "other dialogs do not reach the stock queue")
        assertEquals(Opcode.RETURN_VOID, patched[inserted - 1].opcode, "a listed dialog is not left out")

        // What must never be on the list: consent, security, account, payment and permission dialogs, and paid gifts.
        val kept = listOf(
            "GoogleGdprControl", "CheckEUAuthControl", "CheckSecurityControl", "CheckAccountFreezeControl", "AndroidRPermissionErrorControl",
            "CheckNotificationPermissionControl", "SubscribeFailControl", "LoginGuideControl", "GpFirstPremiumGiftControl", "GpWebPurchaseGiftControl",
        ).map { "$dialogs/mainpage/dialogcontrols/$it;" }
        assertEquals(emptyList<String>(), kept.filter { it in NAG_DIALOGS }, "dialogs that must stay")
        assertEquals(emptyList<String>(), kept.filter { type -> classes.none { it.type == type } }, "renamed dialogs that must stay")

        val rating = classes.single { it.type == "Lcom/intsig/camscanner/guide/markguide/GpGuideMarkControl;" }
        assertForcedBoolean(
            methodWithString(rating, "checkShowGpGuideMarkDialog isIllegal app", "Z", emptyList()),
            expected = false,
            label = "rating dialog check",
        )
    }
}

internal fun assertInstallSourceSpoofed(classes: List<ClassDef>, installer: String) {
    fun MethodReference.isNameGetter(): Boolean {
        val params = parameterTypes.map { it.toString() }
        return (definingClass == "Landroid/content/pm/PackageManager;" &&
            name == "getInstallerPackageName" &&
            params == listOf("Ljava/lang/String;") &&
            returnType == "Ljava/lang/String;") ||
            (definingClass == "Landroid/content/pm/InstallSourceInfo;" &&
                name in setOf(
                    "getInitiatingPackageName",
                    "getInstallingPackageName",
                    "getOriginatingPackageName",
                    "getUpdateOwnerPackageName",
                ) &&
                params.isEmpty() &&
                returnType == "Ljava/lang/String;") ||
            (definingClass == "Landroid/content/pm/PackageInstaller\$SessionInfo;" &&
                name in setOf(
                    "getInstallerPackageName",
                    "getInstallInitiatingPackageName",
                    "getInstallOriginatingPackageName",
                ) &&
                params.isEmpty() &&
                returnType == "Ljava/lang/String;")
    }
    fun MethodReference.isPackageSourceGetter() =
        definingClass == "Landroid/content/pm/InstallSourceInfo;" &&
            name == "getPackageSource" &&
            parameterTypes.isEmpty() &&
            returnType == "I"

    var patched = 0
    for (cls in classes) {
        if (cls.type.startsWith("Lapp/template/extension/")) continue
        for (method in cls.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            insns.forEachIndexed { index, insn ->
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                    return@forEachIndexed
                }
                val call = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                val isInt = call.isPackageSourceGetter()
                if (!call.isNameGetter() && !isInt) return@forEachIndexed
                val next = insns.getOrNull(index + 1)
                if (isInt) {
                    assertTrue(
                        next?.opcode == Opcode.CONST_16 &&
                            (next as NarrowLiteralInstruction).narrowLiteral == 2,
                        "${cls.type}.${method.name}: ${call.name} result is not PACKAGE_SOURCE_STORE",
                    )
                } else {
                    val value = ((next as? ReferenceInstruction)?.reference as? StringReference)?.string
                    assertTrue(
                        next?.opcode == Opcode.CONST_STRING && value == installer,
                        "${cls.type}.${method.name}: installer getter did not return $installer; got ${next?.opcode} $value",
                    )
                }
                patched++
            }
        }
    }
    assertEquals(15, patched, "expected 15 present installer getter call sites patched, found $patched")
}

private fun assertReturnsWide(
    method: Method,
    expected: Long,
    label: String,
    diagnostics: String,
) {
    val instructions = method.instructions()
    val first = instructions.getOrNull(0) as? WideLiteralInstruction
    assertTrue(
        first != null && first.wideLiteral == expected,
        "$label was not forced to $expected; first instruction is ${instructions.getOrNull(0)?.opcode}\n$diagnostics",
    )
    assertTrue(
        instructions.getOrNull(1)?.opcode == Opcode.RETURN_WIDE,
        "$label does not return the wide constant; second instruction is ${instructions.getOrNull(1)?.opcode}\n$diagnostics",
    )
}

private fun methodWithString(
    klass: ClassDef,
    value: String,
    returnType: String,
    parameters: List<String>,
): Method = klass.methods
    .filter { it.returnType == returnType && it.parameterTypes == parameters }
    .firstOrNull { method ->
        method.instructions().any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? StringReference
            reference?.string == value
        }
    }
    ?: error("no $returnType ${klass.type} method with \"$value\"")
