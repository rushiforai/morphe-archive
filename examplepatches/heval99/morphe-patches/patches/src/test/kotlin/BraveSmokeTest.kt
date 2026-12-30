import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.brave.browser"
private const val PREFS = "Lorg/chromium/chrome/browser/settings/BraveOriginPreferences;"
private const val PREF_SERVICE = "Lorg/chromium/components/prefs/PrefService;"
private const val LOCAL_STATE_PREFS = "Lorg/chromium/chrome/browser/prefs/LocalStatePrefs;"
private const val BRAVE_REFERRER = "Lorg/chromium/chrome/browser/referrer/BraveReferrer;"
private const val NTP_BRIDGE = "Lorg/chromium/chrome/browser/ntp_background_images/NTPBackgroundImagesBridge;"
private const val WALLPAPER = "Lorg/chromium/chrome/browser/ntp_background_images/model/Wallpaper;"
private const val ADS_SIGNUP_DIALOG = "Lorg/chromium/chrome/browser/dialogs/BraveAdsSignupDialog;"
private const val RETENTION_PUBLISHER =
    "Lorg/chromium/chrome/browser/notifications/retention/RetentionNotificationPublisher;"
private const val MAIN_PREFERENCES = "Lorg/chromium/chrome/browser/settings/BraveMainPreferencesBase;"
private const val PREFS_MANAGER = "Lorg/chromium/base/shared_preferences/SharedPreferencesManager;"
private const val PROFILE = "Lorg/chromium/chrome/browser/profiles/Profile;"

// The switch keys braveOriginResourcePatch turns on by default; all are required.
private val ORIGIN_SWITCHES = setOf(
    "rewards_switch",
    "privacy_preserving_analytics_switch",
    "email_aliases_switch",
    "leo_ai_switch",
    "news_switch",
    "statistics_reporting_switch",
    "vpn_switch",
    "wallet_switch",
    "web_discovery_project_switch",
)
private const val CRASH_CONSENT = "Chrome.Privacy.UsageAndCrashReportingPermittedByUser"

class BraveSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.referencesString(value: String): Boolean {
        val ref = (this as? ReferenceInstruction)?.reference
        return ref is StringReference && ref.string == value
    }

    private fun Instruction.referencesMethod(owner: String, name: String): Boolean {
        val ref = (this as? ReferenceInstruction)?.reference as? MethodReference
        return ref?.definingClass == owner && ref.name == name
    }

    @Test
    fun `Brave Origin and the experimental Brave patches rewrite their gates`() {
        val root = repoRoot()
        // MORPHE_BRAVE_APK: run against another 1.101.66 build too (the Play/Mono build is a separate R8 run).
        val apk = System.getenv("MORPHE_BRAVE_APK")?.takeIf { it.isNotBlank() }?.let(::File) ?: File(root, "apks/brave/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: Brave APK not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "1.101.68",
            patchNames = setOf(
                "Brave Origin",
                "Disable telemetry",
                "Disable ads",
                "Hide promotional prompts",
                DNS_FILTER,
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        val allMethods: List<Method> = classes.flatMap { it.methods }

        fun methodWithString(value: String): Method = allMethods.firstOrNull { method ->
            method.implementation?.instructions?.any { it.referencesString(value) } == true
        } ?: error("no method references string '$value'")

        fun methodWithStringPrefix(prefix: String): Method = allMethods.firstOrNull { method ->
            method.instructions().any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference
                ref is StringReference && ref.string.startsWith(prefix)
            }
        } ?: error("no method references a string starting with '$prefix'")

        // The credentials/subscription predicates are forced true.
        assertForcedBoolean(
            methodWithStringPrefix("getIsSubscriptionActive"),
            expected = true,
            label = "isSubscriptionActive(Profile)",
        )
        // Found by shape like the patch: the order-credentials callback (ql2.a(wth) in 1.97.56)
        // also reads the order id pref and stays unpatched. Since morphe-patcher 2.0.0 the
        // modified classes sit in a dex after the originals, so a first match by string alone
        // lands on that callback.
        assertForcedBoolean(
            allMethods.firstOrNull { method ->
                method.returnType == "Z" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf(PROFILE) &&
                    method.instructions().any { it.referencesString("brave.origin.order_id_android") }
            } ?: error("no (Profile)Z method references 'brave.origin.order_id_android'"),
            expected = true,
            label = "hasValidSubscriptionTokens(Profile)",
        )
        // By shape too: the same callback and a Runnable also write this pref.
        assertForcedBoolean(
            allMethods.firstOrNull { method ->
                method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                    method.instructions().any { it.referencesString("brave_origin_credential_summary_cached") }
            } ?: error("no ()Z method references 'brave_origin_credential_summary_cached'"),
            expected = true,
            label = "credential summary cached",
        )

        // The credential summary request answers TRUE before reaching the SKUs service.
        val summaryRequest = methodWithString("SkusService is null, cannot request credential summary")
        val summaryHead = summaryRequest.instructions().take(3)
        assertTrue(
            summaryHead.map { it.opcode } ==
                listOf(Opcode.SGET_OBJECT, Opcode.INVOKE_INTERFACE, Opcode.RETURN_VOID) &&
                ((summaryHead[0] as ReferenceInstruction).reference as FieldReference).name == "TRUE" &&
                summaryHead[1].referencesMethod("Lorg/chromium/base/Callback;", "onResult"),
            "requestCredentialSummary does not fire Boolean.TRUE immediately; head is " +
                summaryHead.map { it.opcode },
        )

        // The package/product writer is a no-op. Found by its (String, Profile)V shape like the
        // patch, as other methods read the same prefs.
        val writer = allMethods.firstOrNull { method ->
            if (method.returnType != "V" ||
                method.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;", PROFILE)
            ) return@firstOrNull false
            val strings = method.instructions()
                .filter { it.referencesString("brave.origin.package_name_android") }
            strings.isNotEmpty() &&
                method.instructions().any { it.referencesString("brave.origin.product_id_android") }
        } ?: error("package/product writer not found")
        assertReturnsEarlyVoid(writer, label = "Origin package/product writer")

        // The restart prompt launcher is a no-op.
        val launcher = classes.firstOrNull {
            it.type == "Lorg/chromium/chrome/browser/brave_origin/BraveOriginSettingsLauncherHelper;"
        } ?: error("BraveOriginSettingsLauncherHelper not found")
        assertReturnsEarlyVoid(
            launcher.method("showOriginSettingsForRestart"),
            label = "showOriginSettingsForRestart()",
        )

        // Gatekeepers now read SharedPreferences instead of the native policy service. The
        // patch replaces the whole body, so the old policy string is gone; find the rewritten
        // method by the pref key it now uses.
        val rewardsGate = allMethods.firstOrNull { method ->
            method.instructions().any { it.referencesString("brave_origin_off_BraveRewardsDisabled") }
        } ?: error("rewards gatekeeper with pref key not found")
        assertTrue(
            rewardsGate.instructions().any {
                it.referencesMethod("Landroid/preference/PreferenceManager;", "getDefaultSharedPreferences")
            },
            "rewards gatekeeper was not rewritten to read SharedPreferences",
        )

        // Preference listener: the managed switch binder stores state and returns.
        val prefs = classes.firstOrNull { it.type == PREFS }
            ?: error("BraveOriginPreferences not found")
        val binder = prefs.methods.firstOrNull { method ->
            method.returnType == "Z" &&
                method.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroidx/preference/Preference;", "Ljava/lang/Object;") &&
                method.instructions().any {
                    it.referencesMethod("Landroid/preference/PreferenceManager;", "getDefaultSharedPreferences")
                }
        }
        assertTrue(binder != null, "BraveOriginPreferences listener was not rewritten")

        // Switch binder (#263): after the stock listener store it sets the switch from the
        // listener's key (checked = not turned off) and returns before the native read. Stock
        // registers: the switch is the listener store's object register, the key is the register
        // the stock policy-key lookup (left behind the return) reads.
        val switchBinder = prefs.methods.singleOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                method.instructions().any {
                    it.referencesMethod("Landroid/preference/PreferenceManager;", "getDefaultSharedPreferences")
                }
        } ?: error("Origin switch binder was not rewritten")
        val sb = switchBinder.instructions()
        val listenerStore = sb.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT }
        val switchReg = (sb[listenerStore] as TwoRegisterInstruction).registerB
        val policyKeyCalls = sb.indices.filter { i ->
            val ref = (sb[i] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == PREFS && ref.returnType == "Ljava/lang/String;" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }
        val hookReturn = sb.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
        val setCheckedCall = (listenerStore until hookReturn).singleOrNull { i ->
            val ref = (sb[i] as? ReferenceInstruction)?.reference as? MethodReference
            sb[i].opcode == Opcode.INVOKE_VIRTUAL && ref?.returnType == "V" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Z")
        }
        val getBoolean = (listenerStore until hookReturn).singleOrNull { i ->
            sb[i].referencesMethod("Landroid/content/SharedPreferences;", "getBoolean")
        }
        assertTrue(
            policyKeyCalls.size == 2 && policyKeyCalls[0] == listenerStore + 1 && policyKeyCalls[1] > hookReturn &&
                (sb[policyKeyCalls[0]] as FiveRegisterInstruction).registerC ==
                (sb[policyKeyCalls[1]] as FiveRegisterInstruction).registerC &&
                (sb[policyKeyCalls[0]] as FiveRegisterInstruction).registerC != switchReg &&
                sb.subList(listenerStore + 1, hookReturn).none { insn ->
                    insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == switchReg
                } &&
                (listenerStore until hookReturn).any { sb[it].referencesString("brave_origin_off_") } &&
                getBoolean != null && setCheckedCall != null && getBoolean < setCheckedCall &&
                sb[getBoolean + 2].opcode == Opcode.XOR_INT_LIT8 &&
                (sb[setCheckedCall] as FiveRegisterInstruction).registerC == switchReg &&
                (sb[setCheckedCall] as FiveRegisterInstruction).registerD ==
                (sb[getBoolean + 2] as TwoRegisterInstruction).registerA,
            "Origin switch binder does not set the switch from brave_origin_off_<key> before returning: " +
                sb.take(hookReturn + 1).map { it.opcode },
        )
        // The called (Z)V is TwoStatePreference.setChecked: it compares and then stores its
        // argument into the same own boolean field.
        val setCheckedRef = (sb[setCheckedCall!!] as ReferenceInstruction).reference as MethodReference
        val setCheckedBody = classes.first { it.type == setCheckedRef.definingClass }
            .method(setCheckedRef.name, listOf("Z")).instructions()
        val checkedField = ((setCheckedBody.first() as ReferenceInstruction).reference as FieldReference)
        assertTrue(
            setCheckedBody.first().opcode == Opcode.IGET_BOOLEAN &&
                setCheckedBody.any { insn ->
                    insn.opcode == Opcode.IPUT_BOOLEAN &&
                        ((insn as ReferenceInstruction).reference as FieldReference).name == checkedField.name
                },
            "$setCheckedRef is not TwoStatePreference.setChecked",
        )

        // The listener also drives the native P3A / usage ping prefs (no Java gatekeeper) and
        // the Web Discovery switch's profile-scoped native pref, written through the same
        // (BrowserContextHandle)PrefService helper and Profile field that the Search engines
        // screen's own "send_web_discovery" switch uses.
        assertTrue(
            binder!!.instructions().any { it.referencesString("brave.p3a.enabled") } &&
                binder.instructions().any { it.referencesString("brave.stats.reporting_enabled") } &&
                binder.instructions().any { it.referencesString("brave.web_discovery_enabled") } &&
                binder.instructions().any { it.isPrefSetBoolean() },
            "Origin listener does not write the native P3A / usage ping / web discovery prefs",
        )
        assertTrue(
            binder.instructions().any { insn ->
                val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
                call?.returnType == PREF_SERVICE &&
                    call.parameterTypes.map(CharSequence::toString) ==
                    listOf("Lorg/chromium/content_public/browser/BrowserContextHandle;")
            },
            "Origin listener does not reach the profile PrefService for the web discovery pref",
        )
        assertTrue(
            binder.instructions().any { insn ->
                insn.opcode == Opcode.IGET_OBJECT &&
                    ((insn as ReferenceInstruction).reference as? FieldReference)?.type ==
                    "Lorg/chromium/chrome/browser/profiles/Profile;"
            },
            "Origin listener does not load the fragment's Profile for the web discovery pref",
        )

        // PrefService's value reader, told apart from its same-shaped "is it managed" reader by what the
        // Search engines screen shows for "search.suggest_enabled".
        val shownRead = allMethods.filter { m -> m.instructions().any { it.referencesString("send_web_discovery") } }
            .flatMap { m ->
                val insns = m.instructions()
                insns.indices.filter { insns[it].referencesString("search.suggest_enabled") }
                    .mapNotNull { (insns[it + 1] as? ReferenceInstruction)?.reference as? MethodReference }
            }
            .filter { it.definingClass == PREF_SERVICE && it.returnType == "Z" }.map { it.name }.distinct().single()
        fun Instruction.isPrefGetBoolean() = referencesMethod(PREF_SERVICE, shownRead) &&
            ((this as ReferenceInstruction).reference as MethodReference).parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        fun List<Instruction>.targetOf(branch: Int): Int {
            val units = runningFold(0) { offset, insn -> offset + insn.codeUnits }
            return units.indexOf(units[branch] + (this[branch] as OffsetInstruction).codeOffset)
        }

        // The listener reads the pref back after its one write and returns false when it did not take the value.
        val li = binder.instructions()
        val write = li.indices.single { li[it].isPrefSetBoolean() }
        val written = li[write] as FiveRegisterInstruction
        val readBack = li[write + 1] as FiveRegisterInstruction
        val compare = li[write + 3] as TwoRegisterInstruction
        assertTrue(
            li[write + 1].isPrefGetBoolean() &&
                readBack.registerC == written.registerC && readBack.registerD == written.registerD &&
                li[write + 2].opcode == Opcode.MOVE_RESULT && li[write + 3].opcode == Opcode.IF_EQ &&
                setOf(compare.registerA, compare.registerB) ==
                setOf((li[write + 2] as OneRegisterInstruction).registerA, written.registerE) &&
                (li[write + 4] as? NarrowLiteralInstruction)?.narrowLiteral == 0 && li[write + 5].opcode == Opcode.RETURN &&
                (li[write + 5] as OneRegisterInstruction).registerA == (li[write + 4] as OneRegisterInstruction).registerA &&
                li.targetOf(write + 3) == write + 6,
            "Origin listener does not refuse a value the pref did not take: ${li.drop(write).map { it.opcode }}",
        )

        // The binder shows the native pref for the three switches that have one: each policy key leads to its
        // pref, one read serves them all, and its result goes to the same setChecked as the stored state.
        val nativeRead = (listenerStore until hookReturn).single { sb[it].isPrefGetBoolean() }
        val nativeResult = (sb[nativeRead + 1] as OneRegisterInstruction).registerA
        assertTrue(
            sb[nativeRead + 1].opcode == Opcode.MOVE_RESULT && nativeResult == (sb[setCheckedCall] as FiveRegisterInstruction).registerD &&
                sb[nativeRead + 2].opcode == Opcode.GOTO && sb.targetOf(nativeRead + 2) == setCheckedCall,
            "Origin switch binder does not show the native pref: ${sb.take(hookReturn + 1).map { it.opcode }}",
        )
        mapOf(
            "BraveP3AEnabled" to "brave.p3a.enabled",
            "BraveStatsPingEnabled" to "brave.stats.reporting_enabled",
            "BraveWebDiscoveryEnabled" to "brave.web_discovery_enabled",
        ).forEach { (policyKey, pref) ->
            val keyAt = (listenerStore until hookReturn).single { sb[it].referencesString(policyKey) }
            val prefAt = (keyAt until hookReturn).first { i ->
                ((sb[i] as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith("brave.") == true
            }
            assertTrue(
                sb[keyAt + 3].opcode == Opcode.IF_EQZ && sb.targetOf(keyAt + 3) > prefAt && sb[prefAt].referencesString(pref) &&
                    (sb[prefAt] as OneRegisterInstruction).registerA == (sb[nativeRead] as FiveRegisterInstruction).registerD,
                "Origin switch binder: $policyKey does not lead to $pref",
            )
        }
        val fragment = switchBinder.implementation!!.registerCount - 2
        assertTrue(
            (listenerStore until hookReturn).count { i ->
                sb[i].opcode == Opcode.IGET_OBJECT && (sb[i] as TwoRegisterInstruction).registerB == fragment &&
                    ((sb[i] as ReferenceInstruction).reference as FieldReference).type == PROFILE
            } == 1,
            "Origin switch binder does not read the fragment's Profile for the Web Discovery pref",
        )

        // The listener ends with the restart snackbar, called with the same arguments as in the
        // policy-write callback: p5()V up to 1.97, R4(II)V (two string ids) since 1.98.
        fun Instruction.isOriginVoidCall(): Boolean {
            val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
            return ref.definingClass == PREFS && ref.returnType == "V"
        }
        fun List<Instruction>.literalArguments(callIndex: Int): List<Int?> {
            val call = this[callIndex] as FiveRegisterInstruction
            val args = listOf(call.registerD, call.registerE, call.registerF).take(call.registerCount - 1)
            return args.map { register ->
                take(callIndex).lastOrNull { insn ->
                    insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == register
                }.let { (it as? NarrowLiteralInstruction)?.narrowLiteral }
            }
        }
        val callbackInsns = methodWithString("Failed to set policy value for ").instructions()
        val callbackCall = callbackInsns.indices.single { callbackInsns[it].isOriginVoidCall() }
        val restartPrompt = (callbackInsns[callbackCall] as ReferenceInstruction).reference as MethodReference
        val expectedIds = callbackInsns.literalArguments(callbackCall)
        val binderInsns = binder.instructions()
        val binderCall = binderInsns.indices.singleOrNull { i ->
            val ref = (binderInsns[i] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == restartPrompt.definingClass && ref.name == restartPrompt.name &&
                ref.parameterTypes.map(CharSequence::toString) ==
                restartPrompt.parameterTypes.map(CharSequence::toString)
        }
        assertTrue(
            binderCall != null && expectedIds.none { it == null } &&
                expectedIds.size == restartPrompt.parameterTypes.size &&
                binderInsns.literalArguments(binderCall) == expectedIds &&
                binderInsns.none { it.opcode == Opcode.NOP },
            "Origin listener does not call $restartPrompt with the callback's ids $expectedIds",
        )

        // Brave Origin Resource Defaults: every Origin switch in the preferences XML defaults
        // to on. morphe-patcher 2.0.0 decodes resources on request, so this also proves the
        // patch decoded res/xml before scanning it. The patcher keeps its decoded, patched
        // working copy under <temporary files>/apk. Like the patch, exactly one file may hold
        // the rewards switch key, and each required switch must appear in it once.
        val originXmls = File(workDir, "out/apk").walkTopDown()
            .filter { it.isFile && it.extension == "xml" && it.parentFile.name == "xml" && it.parentFile.parentFile.name == "res" }
            .filter { Regex("""\bkey="rewards_switch"""").containsMatchIn(it.readText()) }
            .toList()
        val originXml = originXmls.singleOrNull()
            ?: error("expected one decoded res/xml file with key=\"rewards_switch\", found ${originXmls.map { it.name }}")
        val switchTags = Regex("""<[^>]*\bandroid:key="(\w+)"[^>]*>""").findAll(originXml.readText())
            .groupBy { it.groupValues[1] }
        ORIGIN_SWITCHES.forEach { key ->
            val tag = switchTags[key]?.singleOrNull()
                ?: error("${originXml.name}: expected one element with key \"$key\", found ${switchTags[key]?.size ?: 0}")
            assertTrue(
                """android:defaultValue="true"""" in tag.value,
                "$key in ${originXml.name} does not default to true: ${tag.value}",
            )
        }

        // ── Disable telemetry (experimental) ─────────────────────────────────────────────
        val localState = classes.firstOrNull { it.type == LOCAL_STATE_PREFS }
            ?: error("LocalStatePrefs not found")
        val helper = localState.methods.firstOrNull { it.name == "morpheDisableTelemetry" }
            ?: error("telemetry helper was not added to LocalStatePrefs")
        // Each of the two prefs must be written with a register that was last set to 0.
        val helperInsns = helper.instructions()
        assertTrue(
            listOf("brave.p3a.enabled", "brave.stats.reporting_enabled").all { key ->
                val keyIndex = helperInsns.indexOfFirst { it.referencesString(key) }
                val call = helperInsns.drop(keyIndex + 1).firstOrNull { it.isPrefSetBoolean() }
                    as? FiveRegisterInstruction
                val valueRegister = call?.registerE
                val lastWrite = helperInsns.take(keyIndex).lastOrNull { insn ->
                    insn is NarrowLiteralInstruction &&
                        (insn as OneRegisterInstruction).registerA == valueRegister
                } as? NarrowLiteralInstruction
                keyIndex >= 0 && call != null && lastWrite?.narrowLiteral == 0
            },
            "telemetry helper does not write P3A / usage ping as false",
        )
        assertTrue(
            localState.method("setNativePrefsLoaded").instructions()
                .any { it.referencesMethod(LOCAL_STATE_PREFS, "morpheDisableTelemetry") },
            "setNativePrefsLoaded does not call the telemetry helper",
        )

        // Every later write of the two prefs goes through the filter, which answers false for their keys and the
        // caller's value for every other key.
        val prefService = classes.single { it.type == PREF_SERVICE }
        val setBoolean = prefService.methods.single { m ->
            m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")
        }
        val setHead = setBoolean.instructions()
        val setKeyRegister = setBoolean.implementation!!.registerCount - 2
        assertTrue(
            setHead[0].referencesMethod(PREF_SERVICE, "morpheKeepReportsOff") &&
                (setHead[0] as RegisterRangeInstruction).startRegister == setKeyRegister &&
                (setHead[0] as RegisterRangeInstruction).registerCount == 2 &&
                setHead[1].opcode == Opcode.MOVE_RESULT && (setHead[1] as OneRegisterInstruction).registerA == setKeyRegister + 1,
            "PrefService.setBoolean does not filter its value first: ${setHead.take(2).map { it.opcode }}",
        )
        val filterInsns = prefService.method("morpheKeepReportsOff", listOf("Ljava/lang/String;", "Z")).instructions()
        assertTrue(
            // The dex writer may turn a const-string into its jumbo form.
            filterInsns.map { if (it.opcode == Opcode.CONST_STRING_JUMBO) Opcode.CONST_STRING else it.opcode } == listOf(
                Opcode.CONST_STRING, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_NEZ,
                Opcode.CONST_STRING, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_NEZ,
                Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN,
            ) && filterInsns[0].referencesString("brave.p3a.enabled") && filterInsns[4].referencesString("brave.stats.reporting_enabled") &&
                filterInsns.targetOf(3) == 9 && filterInsns.targetOf(7) == 9 &&
                (filterInsns[8] as OneRegisterInstruction).registerA == 2 && (filterInsns[9] as NarrowLiteralInstruction).narrowLiteral == 0,
            "report pref filter: ${filterInsns.map { it.opcode }}",
        )

        val crashConsentRead = allMethods.firstOrNull { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.instructions().any { it.referencesString(CRASH_CONSENT) }
        } ?: error("crash upload consent getter not found")
        assertForcedBoolean(crashConsentRead, expected = false, label = "crash upload consent")

        val crashConsentWrite = allMethods.firstOrNull { method ->
            method.parameterTypes.map(CharSequence::toString) == listOf("I", "Z") &&
                method.instructions().any { it.referencesString(CRASH_CONSENT) }
        } ?: error("crash upload consent writer not found")
        // const/4 0 must target p1 (the Z param), the last register of this static (IZ)V method.
        val consentHead = crashConsentWrite.instructions().first()
        val consentParamRegister = crashConsentWrite.implementation!!.registerCount - 1
        assertTrue(
            consentHead is NarrowLiteralInstruction && consentHead.opcode == Opcode.CONST_4 &&
                consentHead.narrowLiteral == 0 &&
                (consentHead as OneRegisterInstruction).registerA == consentParamRegister,
            "crash consent writer does not force p1 to false; first instruction is ${consentHead.opcode}",
        )

        // Find the promo-code mapper by shape, like the patch: the patched body no longer
        // contains its "urpc" / "gclid" strings.
        val referrer = classes.firstOrNull { it.type == BRAVE_REFERRER }
            ?: error("BraveReferrer not found")
        assertReturnsNull(
            referrer.methods.single { m ->
                m.returnType == "Ljava/lang/String;" &&
                    m.parameterTypes.map(CharSequence::toString) ==
                    listOf("Landroid/net/Uri;", "Ljava/lang/String;")
            },
            "BraveReferrer promo code",
        )

        // ── Disable ads (experimental) ───────────────────────────────────────────────────
        // createBrandedWallpaper up to 1.97, createNewTabTakeoverWallpaper since 1.98: find it
        // by shape like the patch, the bridge's only method returning a Wallpaper.
        val ntpBridge = classes.firstOrNull { it.type == NTP_BRIDGE }
            ?: error("NTPBackgroundImagesBridge not found")
        assertReturnsNull(
            ntpBridge.methods.single { it.returnType == WALLPAPER },
            "sponsored wallpaper factory",
        )

        val adsSignup = classes.firstOrNull { it.type == ADS_SIGNUP_DIALOG }
            ?: error("BraveAdsSignupDialog not found")
        assertForcedBoolean(
            adsSignup.methods.first { m ->
                m.returnType == "Z" && m.parameterTypes.isEmpty() &&
                    m.instructions().any { it.referencesString("should_show_onboarding_dialog_view_counter") }
            },
            expected = false,
            label = "Rewards ads signup dialog gate",
        )

        // ── Hide promotional prompts (experimental) ──────────────────────────────────────
        assertForcedBoolean(
            methodWithString("qa_force_rate_dialog"),
            expected = false,
            label = "rate dialog gate",
        )

        val retention = classes.firstOrNull { it.type == RETENTION_PUBLISHER }
            ?: error("RetentionNotificationPublisher not found")
        assertReturnsEarlyVoid(
            retention.methods.single { m ->
                m.name != "onReceive" && m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) ==
                    listOf("Landroid/content/Context;", "Landroid/content/Intent;") &&
                    m.instructions().any { it.referencesString("notification_type") }
            },
            label = "retention notification poster",
        )

        assertPrefReadForced(
            allMethods.first { m ->
                m.instructions().any { it.referencesString("brave_default_app_open_counter") }
            },
            prefKey = "brave_default_timer_day",
            expected = -1,
            label = "default browser nag timer",
        )
        assertPrefReadForced(
            allMethods.first { m ->
                val insns = m.instructions()
                insns.withIndex().any { (i, insn) ->
                    insn.referencesString("should_show_search_widget_promo") &&
                        insns.drop(i + 1).take(5).any { it.referencesMethod(PREFS_MANAGER, "readBoolean") }
                }
            },
            prefKey = "should_show_search_widget_promo",
            expected = 0,
            label = "search widget promo",
        )
        assertPrefReadForced(
            classes.first { it.type == MAIN_PREFERENCES }.methods.first { m ->
                m.instructions().any { it.referencesString("brave_vpn_callout") }
            },
            prefKey = "brave_vpn_callout",
            expected = 0,
            label = "VPN callout card",
        )

        // ── DNS filter ───────────────────────────────────────────────────────────────────
        // Default options: secure mode with the default resolver; then automatic (fallback)
        // mode with another resolver.
        assertDohPoliciesInjected(classes, "secure", DEFAULT_DOH_URL)
        assertDohPoliciesInjected(applyDnsFilterFallback(apk, workDir, PKG, "1.101.68"), "automatic", OTHER_DOH_URL)
    }

    /**
     * PolicyProvider.notifySettingsAvailable(Bundle), found like the patch (shape + log prefix),
     * starts with: copy the bundle to v0, skip to the original code when it is null, then
     * putString DnsOverHttpsMode = [mode] and DnsOverHttpsTemplates = [url] on it.
     */
    private fun assertDohPoliciesInjected(classes: List<ClassDef>, mode: String, url: String) {
        val notify = classes.flatMap { it.methods }.singleOrNull { method ->
            method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") &&
                method.instructions().any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                    ref is StringReference && ref.string.startsWith("#notifySettingsAvailable()")
                }
        } ?: error("expected one PolicyProvider.notifySettingsAvailable(Bundle)")
        val insns = notify.instructions()
        val head = insns.take(8)
        assertTrue(
            head.map { it.opcode } == listOf(
                Opcode.MOVE_OBJECT_FROM16, Opcode.IF_EQZ,
                Opcode.CONST_STRING, Opcode.CONST_STRING, Opcode.INVOKE_VIRTUAL,
                Opcode.CONST_STRING, Opcode.CONST_STRING, Opcode.INVOKE_VIRTUAL,
            ),
            "notifySettingsAvailable does not start with the DoH policy injection: ${head.map { it.opcode }}",
        )
        val bundle = (head[0] as OneRegisterInstruction).registerA
        assertTrue(
            (head[0] as TwoRegisterInstruction).registerB ==
                notify.implementation!!.registerCount - 1,
            "notifySettingsAvailable does not copy its Bundle parameter",
        )
        // The null check jumps over the injection, straight to the original first instruction.
        val skip = (head[1] as OffsetInstruction).codeOffset
        val units = insns.runningFold(0) { offset, insn -> offset + insn.codeUnits }
        assertTrue(
            (head[1] as OneRegisterInstruction).registerA == bundle && units[1] + skip == units[8],
            "notifySettingsAvailable's null check does not skip exactly the injected code",
        )
        for ((callIndex, expected) in listOf(4 to ("DnsOverHttpsMode" to mode), 7 to ("DnsOverHttpsTemplates" to url))) {
            val call = head[callIndex] as FiveRegisterInstruction
            val ref = (head[callIndex] as ReferenceInstruction).reference as MethodReference
            assertTrue(
                ref.definingClass == "Landroid/os/BaseBundle;" && ref.name == "putString" && call.registerC == bundle &&
                    head[callIndex - 2].referencesString(expected.first) && head[callIndex - 1].referencesString(expected.second) &&
                    (head[callIndex - 2] as OneRegisterInstruction).registerA == call.registerD &&
                    (head[callIndex - 1] as OneRegisterInstruction).registerA == call.registerE,
                "notifySettingsAvailable does not put ${expected.first} = ${expected.second}",
            )
        }
    }

    private fun Instruction.isPrefSetBoolean(): Boolean {
        val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
        return ref.definingClass == PREF_SERVICE && ref.returnType == "V" &&
            ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")
    }

    private fun assertReturnsNull(method: Method, label: String) {
        val insns = method.instructions()
        val first = insns.getOrNull(0)
        val second = insns.getOrNull(1)
        assertTrue(
            first is NarrowLiteralInstruction && first.opcode == Opcode.CONST_4 &&
                first.narrowLiteral == 0 && second?.opcode == Opcode.RETURN_OBJECT,
            "$label does not return null immediately; head is ${insns.take(2).map { it.opcode }}",
        )
    }

    // After `const-string prefKey` the next SharedPreferences read's move-result is followed
    // by a const that overwrites the same register with the forced value.
    private fun assertPrefReadForced(method: Method, prefKey: String, expected: Int, label: String) {
        val insns = method.instructions()
        val keyIndex = insns.indexOfFirst { it.referencesString(prefKey) }
        assertTrue(keyIndex >= 0, "$label: '$prefKey' not found")
        val moveResult = insns.drop(keyIndex).firstOrNull { it.opcode == Opcode.MOVE_RESULT }
            as? OneRegisterInstruction ?: error("$label: no move-result after '$prefKey'")
        val moveIndex = insns.indexOf(moveResult as Instruction)
        // The value comes from the pref read itself (stock register), not from some later call.
        val read = insns[moveIndex - 1]
        assertTrue(
            read.referencesMethod(PREFS_MANAGER, "readInt") || read.referencesMethod(PREFS_MANAGER, "readBoolean"),
            "$label: the move-result after '$prefKey' does not belong to the SharedPreferencesManager read",
        )
        val forced = insns.getOrNull(moveIndex + 1)
        assertTrue(
            forced is NarrowLiteralInstruction && forced.narrowLiteral == expected &&
                (forced as OneRegisterInstruction).registerA == moveResult.registerA,
            "$label: read of '$prefKey' is not forced to $expected; next is ${forced?.opcode}",
        )
    }
}
