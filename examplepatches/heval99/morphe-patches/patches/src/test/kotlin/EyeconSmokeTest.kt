import app.template.patches.shared.misc.ads.GMA_LOAD_HOOKS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer
import java.util.zip.ZipFile

private const val PKG = "com.eyecon.global"
private const val GMA = "Lcom/google/android/gms/ads/"
private const val FB = "Lcom/facebook/ads/"
private const val HOUSE_AD_ACTIVITY = "Lcom/instabridge/houseads/HouseAdInterstitialActivity;"

class EyeconSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings() =
        instructions().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }

    private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

    private fun Method.params() = parameterTypes.map(CharSequence::toString)

    @Test
    fun `Enable Premium and Disable ads change the real code`() {
        val root = repoRoot()
        val apk = File(root, "apks/eyecon/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is absent.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Locate the targets in the unpatched dex the same way the patches do (strings and shapes).
        val originalClasses: List<ClassDef> = ZipFile(apk).use { zip ->
            zip.entries().asSequence()
                .filter { Regex("classes\\d*\\.dex").matches(it.name) }
                .flatMap { entry ->
                    val bytes = zip.getInputStream(entry).use { it.readBytes() }
                    DexBackedDexFile(Opcodes.forApi(36), ByteBuffer.wrap(bytes)).classes.asSequence()
                }
                .toList()
        }
        fun find(label: String, predicate: (ClassDef, Method) -> Boolean): Pair<ClassDef, Method> {
            val hits = originalClasses.flatMap { cls -> cls.methods.filter { predicate(cls, it) }.map { cls to it } }
            check(hits.size == 1) { "expected one $label, found ${hits.map { (c, m) -> "${c.type}.${m.name}" }}" }
            return hits.single()
        }

        val (cachedClass, cached) = find("cached premium getter") { _, m ->
            m.returnType == "Ljava/lang/Boolean;" && m.params() == listOf("Ljava/lang/Boolean;") &&
                "isPremiumFromCache_ false, local cache not valid" in m.strings()
        }
        val freeClass = originalClasses.single { cls ->
            cls.methods.any { it.name == "<clinit>" && "SP_KEY_LAST_DATE_FOR_FREE_PREMIUM" in it.strings() }
        }
        val freeActive = freeClass.methods.single { m ->
            m.isStatic() && m.returnType == "Z" && m.parameterTypes.isEmpty() && m.implementation != null &&
                m.instructions().any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == "Ljava/lang/System;" && call.name == "currentTimeMillis"
                }
        }
        val (purchaseClass, purchase) = find("feature purchase check") { _, m ->
            m.isStatic() && m.returnType == "Z" && m.params() == listOf("I") && "Did purchase " in m.strings()
        }
        val (adFreeClass, adFree) = find("ad-free phase gate") { _, m ->
            m.isStatic() && m.returnType == "Z" && m.parameterTypes.isEmpty() && "duration_without_ads_v2" in m.strings()
        }
        val (popupClass, popup) = find("popup ad gate") { _, m ->
            m.isStatic() && m.returnType == "Z" && m.parameterTypes.isEmpty() &&
                "duration_without_popup_and_aftercall" in m.strings()
        }
        val (loaderInitClass, loaderInit) = find("Instabridge loader init") { _, m ->
            m.returnType == "V" && m.params() == listOf("Landroid/content/Context;") &&
                m.strings().toSet().containsAll(listOf("ensureIsInitialized", "use_IB_ad_loading"))
        }
        val (loaderLoadClass, loaderLoad) = find("Instabridge loader load") { _, m ->
            m.returnType == "V" && m.params() == listOf("Ljava/lang/String;") && "ad_load_nativemed" in m.strings()
        }
        val (popupAdClass, popupAd) = find("in-call popup ad entry") { _, m ->
            m.returnType == "V" && m.params() == listOf("I") &&
                "showAdIfNeeded canceled, not IN_CALL_SCENE" in m.strings()
        }

        // Disable telemetry / Disable nags targets, found by string and shape.
        fun findAll(predicate: (ClassDef, Method) -> Boolean) =
            originalClasses.flatMap { cls -> cls.methods.filter { predicate(cls, it) }.map { cls to it } }
        val deactivatedReaders = findAll { _, m -> "firebase_analytics_collection_deactivated" in m.strings() }
        check(deactivatedReaders.isNotEmpty()) { "no firebase_analytics_collection_deactivated reader" }
        val (crashClass, crashGetter) = find("Crashlytics data collection getter") { _, m ->
            AccessFlags.DECLARED_SYNCHRONIZED.isSet(m.accessFlags) && !m.isStatic() && m.returnType == "Z" &&
                m.parameterTypes.isEmpty() && "FirebaseCrashlytics" in m.strings() && m.instructions().any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Landroid/util/Log;" && call.name == "isLoggable"
            }
        }
        val (amplitudeClass, amplitudeEnabled) = find("Amplitude enable check") { _, m ->
            m.isStatic() && m.returnType == "Z" && m.strings().any { it.startsWith("calculateEnable result = true, countryCode") }
        }
        val (replayClass, replayStart) = find("Amplitude session replay start") { _, m ->
            m.returnType == "V" && m.params() == listOf("Ljava/lang/String;") && m.strings().any { it.startsWith("startSessionReplay:") }
        }
        val (workerClass, scheduler) = find("analytics worker scheduler") { _, m ->
            m.returnType == "V" && m.params() == listOf("Z") && "scheduleTask canceled, disabled by remote" in m.strings()
        }
        val doWork = workerClass.methods.single { it.name == "doWork" && it.implementation != null }
        val (rateClass, rateDialog) = find("rate us dialog") { _, m ->
            m.isStatic() && m.returnType == "Z" && m.parameterTypes.isEmpty() && "showRateUs" in m.strings()
        }
        val (popupEntryClass, popupEntry) = find("rate popup entry") { _, m ->
            m.isStatic() && m.returnType == "V" && m.params() == listOf("[Ljava/lang/String;") &&
                "showPopup canceled, isRateUsDone true, for " in m.strings()
        }
        val rateDoneRef = popupEntry.instructions().firstNotNullOf { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { insn.opcode == Opcode.INVOKE_STATIC }
        }
        // The check the patch forces must be the "eia_done" rate-us state read.
        val stockRateDone = originalClasses.single { it.type == rateDoneRef.definingClass }.methods
            .single { it.name == rateDoneRef.name && it.returnType == "Z" && it.parameterTypes.isEmpty() }
        assertTrue("eia_done" in stockRateDone.strings(), "isRateUsDone check does not read \"eia_done\"")
        val (reviewClass, reviewComplete) = find("Google review listener") { _, m ->
            m.name == "onComplete" && m.returnType == "V" && "loadGoogleReviewPopup, success" in m.strings()
        }
        val (smsClass, smsPromo) = find("SMS promo refresh") { _, m ->
            m.returnType == "V" && m.params() == listOf("Z") && "default_sms_promo_card_enabled" in m.strings()
        }

        // Disable contact upload / Hide AI chat button / Disable update prompts targets.
        val (uploadClass, uploadGate) = find("contact upload gate") { _, m ->
            m.isStatic() && m.returnType == "Z" && m.params() == listOf("Ljava/lang/String;") &&
                "shouldUploadContactsListToServer[%s]: not Google Play - RC ignored, allow upload" in m.strings()
        }
        val (aiClass, aiButton) = find("AI chat button method") { cls, m ->
            cls.type == "Lcom/eyecon/global/MainScreen/MainFragment;" && m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.implementation != null && m.instructions().let { insns ->
                val names = insns.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name }
                val focused = names.indexOf("isFocused")
                focused >= 0 && names.drop(focused).contains("setVisibility")
            }
        }
        // Disable contact upload, step 2 (2026-12-15): DBContacts' server sync, and in it the static
        // (executor, int, Runnable)V dispatch of the Runnable built over the removed list (p3), before the gate.
        val (syncClass, sync) = find("contacts server sync") { cls, m ->
            cls.type == "Lcom/eyecon/global/Contacts/Database/DBContacts;" && m.returnType == "V" &&
                m.params() == listOf("Ljava/lang/String;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Z") &&
                "DBContacts.updateServer:" in m.strings()
        }
        fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
        fun Instruction.args() = (this as? FiveRegisterInstruction)?.let {
            listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
        }.orEmpty()
        fun isRunnableDispatch(insn: Instruction) = insn.opcode == Opcode.INVOKE_STATIC && insn.methodRef()?.returnType == "V" &&
            insn.methodRef()!!.parameterTypes.map(CharSequence::toString).takeLast(2) == listOf("I", "Ljava/lang/Runnable;")
        val stockSync = sync.instructions()
        val syncRegisters = sync.implementation!!.registerCount
        val removedReg = syncRegisters - 6 + 3 // p0 = this, p1 tag, p2 added, p3 removed, p4 updated, p5 flag
        val stockSyncGateAt = stockSync.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "DBContacts.updateServer:" }
        val stockDispatchAt = stockSync.indices.single { at ->
            at in 2 until stockSyncGateAt && isRunnableDispatch(stockSync[at]) && stockSync[at - 1].let { ctor ->
                ctor.opcode == Opcode.INVOKE_DIRECT && ctor.methodRef()?.name == "<init>" &&
                    stockSync[at].args().last() == ctor.args().first() && stockSync[at - 2].let { copy ->
                    copy.opcode == Opcode.MOVE_OBJECT_FROM16 && (copy as TwoRegisterInstruction).registerB == removedReg &&
                        copy.registerA in ctor.args().drop(1)
                }
            }
        }
        // Stock facts the patch relies on: the dispatch result is not read, and the removed list is only read
        // (isEmpty and the copy) - nothing in the method writes p3.
        check(stockSync[stockDispatchAt + 1].opcode != Opcode.MOVE_RESULT && stockSync[stockDispatchAt + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
            "stock removed-contacts dispatch has a result"
        }
        check(stockSync.none { insn ->
            val a = (insn as? OneRegisterInstruction)?.registerA
            insn.opcode.setsRegister() && (a == removedReg || (insn.opcode.setsWideRegister() && a == removedReg - 1))
        }) {
            "stock server sync writes the removed list register v$removedReg"
        }
        val (consentClass, consentCheck) = find("consent prompt check") { cls, m ->
            cls.type == "Lcom/eyecon/global/Registration/RegistrationActivity;" && m.returnType == "Z" && m.parameterTypes.isEmpty() &&
                "SP_KEY_DID_EYECON_CONSENT_APPROVED" in m.strings()
        }
        // Its callers show the prompt only on true: each call is followed by move-result vX, if-eqz vX (go on).
        val consentCallers = consentClass.methods.filter { m ->
            m.implementation != null && m.instructions().any { it.methodRef()?.let { r -> r.definingClass == consentClass.type && r.name == consentCheck.name && r.returnType == "Z" && r.parameterTypes.isEmpty() } == true }
        }
        check(consentCallers.size == 3) { "expected three consent check callers, found ${consentCallers.map { it.name }}" }
        for (caller in consentCallers) {
            val insns = caller.instructions()
            val at = insns.indexOfFirst { it.methodRef()?.name == consentCheck.name && it.methodRef()?.definingClass == consentClass.type }
            val result = insns[at + 1] as? OneRegisterInstruction
            val branch = insns[at + 2]
            check(insns[at + 1].opcode == Opcode.MOVE_RESULT && branch.opcode == Opcode.IF_EQZ && (branch as OneRegisterInstruction).registerA == result!!.registerA) {
                "${caller.name}: the consent check result does not feed if-eqz (false = go on with setup)"
            }
        }
        val (updateClass, updateQuery) = find("update query") { _, m ->
            !m.isStatic() && m.returnType == "V" && m.parameterTypes.size == 1 &&
                "queryForUpdate canceled, disabled by remote" in m.strings()
        }
        // The static ()Z check the AI button method reads first, and the register its result lands in.
        fun aiCheckIndex(insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>): Int {
            val focused = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "isFocused" }
            val at = insns.indexOfFirst {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                it.opcode == Opcode.INVOKE_STATIC && ref != null && ref.returnType == "Z" && ref.parameterTypes.isEmpty()
            }
            check(at in 0 until focused && insns[at + 1].opcode == Opcode.MOVE_RESULT) { "stock AI button method changed shape" }
            return at
        }
        val stockAiInsns = aiButton.instructions()
        val stockAiAt = aiCheckIndex(stockAiInsns)
        val stockAiRegister = (stockAiInsns[stockAiAt + 1] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        // 4.2026.12.14.1611 puts a const of another register (the hidden-state value) between the move-result
        // and the branch; it must never write the check's register, or the forced 0 below would be dead.
        val stockAiNext = stockAiInsns[stockAiAt + 2]
        val stockSkip = if (stockAiNext.opcode == Opcode.CONST_4 || stockAiNext.opcode == Opcode.CONST_16) {
            check((stockAiNext as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA != stockAiRegister) {
                "stock AI button already writes the check register after the check"
            }
            1
        } else 0

        var patchedApkFile: File? = null
        val patched = applyPatches(
            apk = apk, workDir = workDir, pkg = PKG, version = "4.2026.12.14.1611",
            patchNames = setOf(
                "Enable Premium", "Disable ads", "Disable telemetry", "Disable nags",
                "Disable contact upload", "Hide AI chat button", "Disable update prompts", "Skip contacts consent prompt",
                "Hide SMS tab", "Hide ID+ tab", "Hide Spam tab", "Hide Premium tab", "Hide Rewards tab", "AMOLED black",
                "Hide caller ID notifications",
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            onPatchedApk = { patchedApkFile = it },
        )
        val byType = patched.associateBy { it.type }
        fun patchedMethod(owner: ClassDef, method: Method) =
            (byType[owner.type] ?: error("${owner.type} not found")).method(method.name, method.params())

        // Disable contact upload: the gate returns false first (assertForcedBoolean also checks it changed).
        assertForcedBoolean(patchedMethod(uploadClass, uploadGate), expected = false, label = "${uploadClass.type}.${uploadGate.name}(String) (contact upload gate)")

        // Hide AI chat button: const 0 right after the first static ()Z check's move-result, with the
        // isFocused / setVisibility calls still there.
        val aiInsns = patchedMethod(aiClass, aiButton).instructions()
        val aiAt = aiCheckIndex(aiInsns)
        val forcedAi = aiInsns[aiAt + 2]
        check(
            aiInsns.size == stockAiInsns.size + 1 && aiAt == stockAiAt &&
                (forcedAi.opcode == Opcode.CONST_4 || forcedAi.opcode == Opcode.CONST_16) &&
                (forcedAi as NarrowLiteralInstruction).narrowLiteral == 0 &&
                (forcedAi as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == stockAiRegister
        ) { "${aiClass.type}.${aiButton.name} does not force the AI check result to 0" }
        val aiNames = aiInsns.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name }
        check("isFocused" in aiNames && "setVisibility" in aiNames) { "AI button method lost isFocused/setVisibility" }
        // The forced result feeds the stock branch on the same register (the patch refuses anything else).
        val aiBranch = aiInsns[aiAt + 3 + stockSkip]
        if (stockSkip == 1) {
            val kept = aiInsns[aiAt + 3]
            check(kept.opcode == stockAiNext.opcode && (kept as NarrowLiteralInstruction).narrowLiteral == (stockAiNext as NarrowLiteralInstruction).narrowLiteral &&
                (kept as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA ==
                (stockAiNext as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA) { "stock const after the AI check changed" }
        }
        check(
            (aiBranch.opcode == Opcode.IF_EQZ || aiBranch.opcode == Opcode.IF_NEZ) &&
                (aiBranch as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == stockAiRegister
        ) { "${aiClass.type}.${aiButton.name}: the forced AI check does not feed a branch on its register" }

        // Hide Premium tab (2026-12-02): MainActivity's keypad-position method (found by its two strings) gets
        // findViewById(id/EIB_premium).setVisibility(8) in front of each of its return-void instructions.
        val (premiumClass, premiumMethod) = find("keypad-position method") { cls, m ->
            cls.type == "Lcom/eyecon/global/MainScreen/MainActivity;" && m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.strings().containsAll(listOf("home_screen_keypad_btn_location", "above_bottom_bar"))
        }
        val stockPremium = premiumMethod.instructions()
        val patchedPremium = patchedMethod(premiumClass, premiumMethod).instructions()
        val stockReturns = stockPremium.count { it.opcode == Opcode.RETURN_VOID }
        // + 5 per return-void for each of Hide Premium tab and Hide Spam tab + 1 forced flag (Hide Rewards tab, same
        // method, asserted below).
        check(stockReturns >= 1 && patchedPremium.size == stockPremium.size + 10 * stockReturns + 1) { "keypad-position method has the wrong size after Hide Premium / Spam / Rewards tab" }
        check(!premiumMethod.isStatic()) { "the keypad-position method must be an instance method" }
        // The expected id comes from the stock resource table by NAME (aapt2 dump), not from the method's literals.
        val aapt2 = listOfNotNull(System.getenv("ANDROID_HOME"), System.getenv("ANDROID_SDK_ROOT")).map(::File)
            .flatMap { it.resolve("build-tools").listFiles().orEmpty().sortedByDescending { d -> d.name } }
            .map { it.resolve(if (System.getProperty("os.name").startsWith("Windows")) "aapt2.exe" else "aapt2") }
            .firstOrNull { it.exists() } ?: error("aapt2 not found under ANDROID_HOME/build-tools")
        val dump = ProcessBuilder(aapt2.path, "dump", "resources", apk.path).redirectErrorStream(true).start()
            .let { p -> p.inputStream.bufferedReader().readLines().also { p.waitFor() } }
        fun idLiteral(name: String) = dump.mapNotNull { Regex("^\\s*resource 0x([0-9a-f]{8}) id/$name$").find(it)?.groupValues?.get(1) }
            .single().toLong(16).toInt()
        val premiumIdLiteral = idLiteral("EIB_premium")
        val spamIdLiteral = idLiteral("EIB_spam")
        check(stockPremium.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == premiumIdLiteral }) { "stock method does not load id/EIB_premium" }
        // Hide Spam tab (2026-12-14): the same method sets EIB_spam VISIBLE whenever the Rewards flag is off, so the
        // layout edit alone does not stick; it gets the same GONE step in front of every return-void.
        check(stockPremium.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == spamIdLiteral }) { "stock method does not load id/EIB_spam" }
        val self = patchedMethod(premiumClass, premiumMethod).implementation!!.registerCount - 1 // p0 = this (no parameters)
        // With both patches, each return-void is preceded by two 5-instruction GONE steps (Premium and Spam, in
        // either order: it depends on which patch runs first). They write only v0/v1-style locals below p0, which are
        // dead at a return-void.
        fun hideStepId(block: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, i: Int): Int {
            val idConst = block[0] as? NarrowLiteralInstruction
            val find = block[1] as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
            val result = block[2] as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
            val eight = block[3] as? NarrowLiteralInstruction
            val set = block[4] as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
            check(
                idConst != null &&
                    ((block[1] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "findViewById" &&
                    block[2].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    eight?.narrowLiteral == 8 &&
                    ((block[4] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setVisibility"
            ) { "return-void #$i in the keypad-position method is not preceded by a GONE step" }
            val idReg = (block[0] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
            val eightReg = (block[3] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
            check(find != null && find.registerCount == 2 && find.registerC == self && find.registerD == idReg) {
                "return-void #$i: findViewById is not called on this with the id register v$idReg"
            }
            check(set != null && set.registerCount == 2 && set.registerC == result!!.registerA && set.registerD == eightReg) {
                "return-void #$i: setVisibility is not called on the findViewById result with the 8 register v$eightReg"
            }
            check(listOf(idReg, result.registerA, eightReg).all { it < self }) { "return-void #$i: a GONE step writes p0" }
            return idConst!!.narrowLiteral
        }
        val injected = mutableSetOf<Int>()
        patchedPremium.forEachIndexed { i, insn ->
            if (insn.opcode != Opcode.RETURN_VOID) return@forEachIndexed
            val ids = listOf(hideStepId(patchedPremium.subList(i - 10, i - 5), i), hideStepId(patchedPremium.subList(i - 5, i), i))
            check(ids.toSet() == setOf(premiumIdLiteral, spamIdLiteral)) {
                "return-void #$i is not preceded by both the Premium and the Spam GONE steps: ${ids.map { "0x%08x".format(it) }}"
            }
            injected += (i - 10 until i)
        }

        // Hide Rewards tab (2026-12-14): in the method that reads "rewards_tab_enabled" (the keypad-position method
        // again), the flag's move-result register gets const 0 right after the read; the stock code after it is
        // unchanged and still branches on that register (Rewards GONE, Spam VISIBLE, keypad position from its own setting).
        val (rewardsClass, rewardsMethod) = find("rewards tab method") { cls, m ->
            cls.type == "Lcom/eyecon/global/MainScreen/MainActivity;" && m.returnType == "V" && m.parameterTypes.isEmpty() &&
                "rewards_tab_enabled" in m.strings()
        }
        check(rewardsClass.type == premiumClass.type && rewardsMethod.name == premiumMethod.name) { "the rewards flag moved out of the keypad-position method" }
        val rewardsAt = stockPremium.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "rewards_tab_enabled" }
        val rewardsCall = (stockPremium[rewardsAt + 1] as? ReferenceInstruction)?.reference as? MethodReference
        check(
            stockPremium[rewardsAt + 1].opcode == Opcode.INVOKE_STATIC && rewardsCall?.returnType == "Z" &&
                rewardsCall?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/lang/String;") && stockPremium[rewardsAt + 2].opcode == Opcode.MOVE_RESULT
        ) { "stock rewards flag read changed shape" }
        val flagRegister = (stockPremium[rewardsAt + 2] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        val stockNext = stockPremium[rewardsAt + 3]
        val stockBranch = stockPremium[rewardsAt + 4]
        check(
            (stockBranch.opcode == Opcode.IF_NEZ || stockBranch.opcode == Opcode.IF_EQZ) &&
                (stockBranch as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == flagRegister
        ) { "stock rewards flag does not feed a branch on v$flagRegister" }
        val readsFlag = stockPremium.count {
            (it.opcode == Opcode.IF_EQZ || it.opcode == Opcode.IF_NEZ) &&
                (it as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == flagRegister
        }
        check(readsFlag >= 3) { "stock method branches on the rewards flag $readsFlag times, expected the keypad + Rewards + Spam branches" }
        check(
            patchedPremium[rewardsAt].let { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string } == "rewards_tab_enabled" &&
                patchedPremium[rewardsAt + 2].opcode == Opcode.MOVE_RESULT &&
                (patchedPremium[rewardsAt + 2] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == flagRegister
        ) { "patched rewards flag read moved" }
        val forcedFlag = patchedPremium[rewardsAt + 3]
        check(
            (forcedFlag.opcode == Opcode.CONST_4 || forcedFlag.opcode == Opcode.CONST_16) &&
                (forcedFlag as NarrowLiteralInstruction).narrowLiteral == 0 &&
                (forcedFlag as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == flagRegister
        ) { "rewards flag v$flagRegister is not forced to 0 right after its read" }
        // The stock instruction after the read (a const into another register) and the branch follow unchanged.
        val patchedNext = patchedPremium[rewardsAt + 4]
        check(
            patchedNext.opcode == stockNext.opcode &&
                (patchedNext as? NarrowLiteralInstruction)?.narrowLiteral == (stockNext as? NarrowLiteralInstruction)?.narrowLiteral &&
                (patchedNext as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA ==
                (stockNext as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA &&
                (stockNext as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA != flagRegister
        ) { "the stock instruction after the rewards flag read changed or overwrites v$flagRegister" }
        check(
            patchedPremium[rewardsAt + 5].opcode == stockBranch.opcode &&
                (patchedPremium[rewardsAt + 5] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA == flagRegister
        ) { "the forced rewards flag no longer feeds the stock branch" }

        // Every other instruction of the keypad-position method is the stock one (opcode, registers, literal,
        // reference; branch offsets aside): drop the GONE steps and the forced flag and compare with stock.
        fun insnKey(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction): String = buildList {
            add(insn.opcode.name)
            (insn as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.let { add("a${it.registerA}") }
            (insn as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction)?.let { add("b${it.registerB}") }
            (insn as? com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction)?.let { add("c${it.registerC}") }
            (insn as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction)?.let {
                add("r${listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)}")
            }
            (insn as? com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction)?.let { add("range${it.startRegister}+${it.registerCount}") }
            (insn as? com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction)?.let { add("lit${it.wideLiteral}") }
            (insn as? ReferenceInstruction)?.let { add("ref${it.reference}") }
        }.joinToString(" ")
        val remaining = patchedPremium.filterIndexed { i, _ -> i !in injected && i != rewardsAt + 3 }
        check(rewardsAt + 3 !in injected && remaining.map(::insnKey) == stockPremium.map(::insnKey)) {
            "the keypad-position method changed outside the GONE steps and the forced rewards flag"
        }

        // Disable update prompts: the query returns at once.
        assertReturnsEarlyVoid(patchedMethod(updateClass, updateQuery), "${updateClass.type}.${updateQuery.name} (update query)")

        // Disable contact upload, step 2 (2026-12-15): the server sync is the stock method minus the one
        // removed-contacts dispatch call: same register count, every other instruction identical (opcode,
        // registers, literal, reference) and every branch still lands on the same stock instruction.
        val patchedSyncMethod = patchedMethod(syncClass, sync)
        val patchedSync = patchedSyncMethod.instructions()
        check(patchedSyncMethod.implementation!!.registerCount == syncRegisters) { "server sync register count changed" }
        val expectedSync = stockSync.filterIndexed { i, _ -> i != stockDispatchAt }
        check(patchedSync.map(::insnKey) == expectedSync.map(::insnKey)) {
            "server sync changed beyond removing the removed-contacts dispatch at stock index $stockDispatchAt"
        }
        fun branchTargets(insns: List<Instruction>): List<Int?> {
            val offsets = insns.runningFold(0) { acc, insn -> acc + insn.codeUnits }
            return insns.mapIndexed { i, insn ->
                (insn as? OffsetInstruction)?.let { b -> offsets.indexOf(offsets[i] + b.codeOffset).also { check(it in insns.indices) { "branch $i lands mid-instruction" } } }
            }
        }
        val stockTargets = branchTargets(stockSync).filterIndexed { i, _ -> i != stockDispatchAt }.map { t ->
            t?.let { check(it != stockDispatchAt) { "a stock branch lands on the removed dispatch" }; if (it > stockDispatchAt) it - 1 else it }
        }
        check(branchTargets(patchedSync) == stockTargets) { "a server sync branch no longer lands on its stock instruction" }
        // The Runnable is still built from the copy of p3, but no dispatch hands anything over before the gate,
        // and the gate (forced false above) is still asked with the log tag.
        val patchedSyncGateAt = patchedSync.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "DBContacts.updateServer:" }
        check(patchedSyncGateAt == stockSyncGateAt - 1 && patchedSync.take(patchedSyncGateAt).none(::isRunnableDispatch)) {
            "server sync still dispatches a Runnable before the upload gate"
        }
        check(patchedSync.drop(patchedSyncGateAt).any { it.methodRef()?.let { r -> r.definingClass == uploadClass.type && r.name == uploadGate.name } == true }) {
            "server sync no longer asks the upload gate"
        }

        assertCallerIdNotificationsHidden(originalClasses, patched)

        // Skip contacts consent prompt (2026-12-15): the check answers false, so all three callers take their
        // stock if-eqz branch on with setup (asserted on the stock callers above).
        assertForcedBoolean(patchedMethod(consentClass, consentCheck), expected = false, label = "${consentClass.type}.${consentCheck.name}() (consent prompt check)")

        // Enable Premium: the cached getter returns Boolean.TRUE, the other two checks return true.
        val cachedInsns = patchedMethod(cachedClass, cached).instructions()
        val trueField = (cachedInsns.getOrNull(0) as? ReferenceInstruction)?.reference?.toString().orEmpty()
        check(
            cachedInsns.size >= 2 && cachedInsns[0].opcode == Opcode.SGET_OBJECT &&
                trueField.startsWith("Ljava/lang/Boolean;->TRUE") && cachedInsns[1].opcode == Opcode.RETURN_OBJECT
        ) { "${cachedClass.type}.${cached.name} (cached premium) does not return Boolean.TRUE first: ${cachedInsns.take(2).map { it.opcode }}" }
        assertForcedBoolean(patchedMethod(freeClass, freeActive), expected = true, label = "${freeClass.type}.${freeActive.name}() (free premium)")
        assertForcedBoolean(patchedMethod(purchaseClass, purchase), expected = true, label = "${purchaseClass.type}.${purchase.name}(I) (feature purchase)")

        // Disable ads: both gates answer true.
        assertForcedBoolean(patchedMethod(adFreeClass, adFree), expected = true, label = "${adFreeClass.type}.${adFree.name}() (ad-free phase)")
        assertForcedBoolean(patchedMethod(popupClass, popup), expected = true, label = "${popupClass.type}.${popup.name}() (popup ad gate)")

        // Google and Meta loads.
        for ((type, names) in GMA_LOAD_HOOKS) assertAllReturnEarly(patched, type, *names.toTypedArray())
        for (type in listOf("${FB}AdView;", "${FB}InterstitialAd;", "${FB}RewardedVideoAd;", "${FB}NativeAdBase;")) {
            assertAllReturnEarly(patched, type, "loadAd")
        }

        // Preloaders: every concrete start(...)Z returns false.
        for (type in listOf(
            "${GMA}interstitial/InterstitialAdPreloader;", "${GMA}appopen/AppOpenAdPreloader;", "${GMA}rewarded/RewardedAdPreloader;",
        )) {
            val owner = byType[type] ?: error("$type not found")
            val starts = owner.methods.filter { it.name == "start" && it.returnType == "Z" && it.implementation != null }
            check(starts.isNotEmpty()) { "$type has no concrete start(...)Z" }
            for (start in starts) assertForcedBoolean(start, expected = false, label = "$type.start(${start.params()})")
        }

        // Instabridge loader and in-call popup entry return at once.
        assertReturnsEarlyVoid(patchedMethod(loaderInitClass, loaderInit), "${loaderInitClass.type}.${loaderInit.name}(Context) (IB loader init)")
        assertReturnsEarlyVoid(patchedMethod(loaderLoadClass, loaderLoad), "${loaderLoadClass.type}.${loaderLoad.name}(String) (IB native load)")
        assertReturnsEarlyVoid(patchedMethod(popupAdClass, popupAd), "${popupAdClass.type}.${popupAd.name}(I) (in-call popup ad)")

        // House ad activity: finish() then return-void right after super.onCreate.
        val onCreate = (byType[HOUSE_AD_ACTIVITY] ?: error("$HOUSE_AD_ACTIVITY not found"))
            .method("onCreate", listOf("Landroid/os/Bundle;")).instructions()
        val superAt = onCreate.indexOfFirst {
            (it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                ((it as ReferenceInstruction).reference as MethodReference).name == "onCreate"
        }
        check(superAt >= 0) { "HouseAdInterstitialActivity.onCreate lost its super call" }
        val finish = (onCreate.getOrNull(superAt + 1) as? ReferenceInstruction)?.reference as? MethodReference
        check(finish?.name == "finish" && onCreate.getOrNull(superAt + 2)?.opcode == Opcode.RETURN_VOID) {
            "HouseAdInterstitialActivity.onCreate does not finish() right after super.onCreate"
        }

        // Disable telemetry: the analytics deactivated flag reads TRUE in every reader.
        for ((cls, m) in deactivatedReaders) {
            check(patchedMethod(cls, m).instructions().any {
                it.opcode == Opcode.SGET_OBJECT && (it as ReferenceInstruction).reference.toString().startsWith("Ljava/lang/Boolean;->TRUE")
            }) { "${cls.type}.${m.name} does not force Boolean.TRUE for the analytics deactivated flag" }
        }
        assertForcedBoolean(patchedMethod(crashClass, crashGetter), expected = false, label = "${crashClass.type}.${crashGetter.name}() (Crashlytics collection)")
        assertForcedBoolean(patchedMethod(amplitudeClass, amplitudeEnabled), expected = false, label = "${amplitudeClass.type}.${amplitudeEnabled.name} (Amplitude enabled)")
        assertReturnsEarlyVoid(patchedMethod(replayClass, replayStart), "${replayClass.type}.${replayStart.name}(String) (session replay)")
        assertReturnsEarlyVoid(patchedMethod(workerClass, scheduler), "${workerClass.type}.${scheduler.name}(Z) (analytics scheduler)")
        val workInsns = patchedMethod(workerClass, doWork).instructions()
        val success = (workInsns.getOrNull(0) as? ReferenceInstruction)?.reference as? MethodReference
        check(workInsns[0].opcode == Opcode.INVOKE_STATIC && success?.name == "success" && workInsns[2].opcode == Opcode.RETURN_OBJECT) {
            "EyeconAnalyticsWorker.doWork does not return Result.success() first"
        }
        // Singular: every concrete init/event/revenue Z returns false, the void hooks return at once.
        val singular = byType["Lcom/singular/sdk/Singular;"] ?: error("Singular not found")
        for (name in listOf("init", "event", "eventJSON", "revenue", "customRevenue")) {
            val methods = singular.methods.filter { it.name == name && it.returnType == "Z" && it.implementation != null }
            check(methods.isNotEmpty()) { "Singular.$name(...)Z missing" }
            for (m in methods) assertForcedBoolean(m, expected = false, label = "Singular.$name(${m.params()})")
        }
        check(singular.methods.count { it.name == "init" && it.returnType == "Z" } >= 2) { "Singular has fewer than two init overloads" }
        for (name in listOf(
            "adRevenue", "setFCMDeviceToken", "setGCMDeviceToken", "setCustomUserId", "setDeviceCustomUserId",
            "onActivityResumed", "onActivityPaused",
        )) {
            val methods = singular.methods.filter { it.name == name && it.returnType == "V" && it.implementation != null }
            check(methods.isNotEmpty()) { "Singular.$name(...)V missing" }
            for (m in methods) assertReturnsEarlyVoid(m, "Singular.$name(${m.params()})")
        }

        // Disable nags.
        assertForcedBoolean(patchedMethod(rateClass, rateDialog), expected = false, label = "${rateClass.type}.${rateDialog.name}() (rate us dialog)")
        val rateDoneClass = originalClasses.single { it.type == rateDoneRef.definingClass }
        val rateDone = rateDoneClass.methods.single { it.name == rateDoneRef.name && it.params().isEmpty() && it.returnType == "Z" }
        assertForcedBoolean(patchedMethod(rateDoneClass, rateDone), expected = true, label = "${rateDoneClass.type}.${rateDone.name}() (isRateUsDone)")
        check(popupEntryClass.type == rateDoneClass.type) { "popup entry and isRateUsDone moved apart" }
        assertReturnsEarlyVoid(patchedMethod(reviewClass, reviewComplete), "${reviewClass.type}.onComplete (Google review)")
        val smsInsns = patchedMethod(smsClass, smsPromo).instructions()
        for (key in listOf("default_sms_promo_card_enabled", "default_sms_promo_fullscreen_enabled")) {
            val at = smsInsns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == key }
            check(at >= 0 && smsInsns[at + 2].opcode == Opcode.MOVE_RESULT) { "SMS promo: $key read changed shape" }
            val forced = smsInsns[at + 3]
            check((forced.opcode == Opcode.CONST_4 || forced.opcode == Opcode.CONST_16) && (forced as NarrowLiteralInstruction).narrowLiteral == 0) {
                "SMS promo: $key is not forced to false"
            }
        }

        assertBottomTabsHidden()
        assertAmoledBlack(apk, patchedApkFile ?: error("no patched APK"))
    }

    private fun decodedXml(parent: String, name: String): org.w3c.dom.Document {
        val file = workDir.walkTopDown().singleOrNull { it.name == name && it.parentFile.name == parent }
            ?: error("res/$parent/$name was not decoded under $workDir")
        return javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
    }

    /**
     * Hide SMS / ID+ / Spam tab (2026-12-01): the three buttons carry android:visibility="gone" and stay in
     * the bottom bar (the app still looks them up by id); Home, the keypad and the hidden Premium entry
     * are untouched. The stock layout has no visibility on any of the three (apktool decode).
     */
    /**
     * Hide caller ID notifications (#206): Eyecon's startForeground wrapper is called only by the two
     * caller ID services; right after its stock startForeground {service, id, notification} it now
     * calls service.stopForeground(STOP_FOREGROUND_REMOVE = 1) with the dead id register, then returns.
     * Everything before is unchanged, and no notification channel id in the services changed.
     */
    private fun assertCallerIdNotificationsHidden(stock: List<ClassDef>, patched: List<ClassDef>) {
        val services = setOf("Lcom/eyecon/global/Call/CallService;", "Lcom/eyecon/global/Others/Tasks/ForegroundLauncherService;")
        val log = "startForeground with notification permission denied (notification stays hidden by the OS) - channel id = %s"
        val (wrapperClass, wrapper) = stock.flatMap { c -> c.methods.map { c to it } }.single { (_, m) ->
            m.params() == listOf("Landroid/app/Service;", "I", "Landroid/app/Notification;") && log in m.strings()
        }
        val callers = stock.filter { c -> c.methods.any { m -> m.instructions().any { insn ->
            (insn as? ReferenceInstruction)?.reference.let { it is MethodReference && it.definingClass == wrapperClass.type && it.name == wrapper.name }
        } } }.map { it.type }.toSet()
        assertEquals(services, callers, "callers of the startForeground wrapper")

        val before = wrapper.instructions()
        val after = patched.single { it.type == wrapperClass.type }.method(wrapper.name, wrapper.params()).instructions()
        val at = before.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "startForeground" }
        check(at >= 0 && before[at + 1].opcode == Opcode.RETURN_VOID) { "stock wrapper changed shape" }
        val call = before[at] as FiveRegisterInstruction
        assertEquals(before.take(at + 1).map { it.opcode }, after.take(at + 1).map { it.opcode }, "wrapper up to startForeground")
        val const = after[at + 1]
        val stop = after[at + 2]
        val stopRef = (stop as ReferenceInstruction).reference as MethodReference
        check(
            const.opcode == Opcode.CONST_4 && (const as OneRegisterInstruction).registerA == call.registerD &&
                (const as NarrowLiteralInstruction).narrowLiteral == 1 &&
                stop.opcode == Opcode.INVOKE_VIRTUAL && stopRef.definingClass == "Landroid/app/Service;" && stopRef.name == "stopForeground" &&
                stopRef.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                (stop as FiveRegisterInstruction).registerCount == 2 && stop.registerC == call.registerC && stop.registerD == call.registerD && call.registerCount == 3 &&
                after[at + 3].opcode == Opcode.RETURN_VOID && after.size == before.size + 2
        ) { "wrapper does not call service.stopForeground(1) right after startForeground" }

        for (type in services) {
            val stockClass = stock.single { it.type == type }
            val patchedClass = patched.single { it.type == type }
            for (m in stockClass.methods) {
                if (m.implementation == null) continue
                assertEquals(m.strings(), patchedClass.method(m.name, m.params()).strings(), "$type.${m.name} strings")
            }
        }
    }

    private fun assertBottomTabsHidden() {
        val doc = decodedXml("layout", "activity_main_new.xml")
        val all = doc.getElementsByTagName("*")
        val views = (0 until all.length).map { all.item(it) as org.w3c.dom.Element }
        fun view(id: String) = views.single { it.getAttribute("android:id").substringAfter('/') == id }
        val bar = view("LL_bottom_navigation")
        val children = (0 until bar.childNodes.length).mapNotNull { bar.childNodes.item(it) as? org.w3c.dom.Element }
        check(children.map { it.getAttribute("android:id").substringAfter('/') } ==
            listOf("EIB_home", "EIB_sms", "EB_keypad", "EIB_id", "EIB_spam", "EIB_rewards", "EIB_premium")) { "the bottom bar lost a button" }
        for (id in listOf("EIB_sms", "EIB_id", "EIB_spam")) {
            check(view(id).getAttribute("android:visibility") == "gone") { "$id is not gone" }
        }
        for (id in listOf("EIB_home", "EB_keypad")) {
            check(!view(id).hasAttribute("android:visibility")) { "$id must stay visible" }
        }
        check(view("EIB_premium").getAttribute("android:visibility") == "gone") { "EIB_premium changed" }
        // Rewards (new in 4.2026.12.10.1545) ships gone in the stock layout and the layout is left so: the
        // keypad-position method shows it from the remote flag, which Hide Rewards tab forces off (asserted above).
        check(view("EIB_rewards").getAttribute("android:visibility") == "gone") { "EIB_rewards changed" }
        // The bar is a horizontal LinearLayout of weight-1 buttons, so a GONE button leaves no gap.
        check(bar.tagName == "LinearLayout" && bar.getAttribute("android:orientation") == "horizontal") { "the bottom bar is no longer a horizontal LinearLayout" }
        for (id in listOf("EIB_home", "EIB_sms", "EIB_id", "EIB_spam", "EIB_rewards", "EIB_premium")) {
            check(view(id).getAttribute("android:layout_weight") == "1.0" && view(id).getAttribute("android:layout_width") == "0.0dp") { "$id is no longer a weight-1 bar button" }
        }
    }


    /**
     * AMOLED black (2026-12-01): compares the EFFECTIVE value (resolved through the parent chain) of the
     * eight background attributes for every style of the stock and the patched resource table (aapt2
     * dump, default configuration; the config-qualified v26/v27 variants are not compared). Only
     * EyeconAppDarkTheme (theme_id 2) and EyeconAppDarkTheme.TransparentBackground may change, to black;
     * the Dark green, wallpaper and light styles and everything else must be identical.
     */
    private fun assertAmoledBlack(stock: File, patchedApk: File) {
        val sdk = listOfNotNull(System.getenv("ANDROID_HOME"), System.getenv("ANDROID_SDK_ROOT")).map(::File)
        val aapt2 = sdk.flatMap { it.resolve("build-tools").listFiles().orEmpty().sortedByDescending { d -> d.name } }
            .map { it.resolve(if (System.getProperty("os.name").startsWith("Windows")) "aapt2.exe" else "aapt2") }
            .firstOrNull { it.exists() } ?: error("aapt2 not found under ANDROID_HOME/build-tools")
        class Style(val parent: String?, val items: Map<String, String>)
        fun table(apk: File): Map<String, Style> {
            val proc = ProcessBuilder(aapt2.path, "dump", "resources", apk.path).redirectErrorStream(true).start()
            val lines = proc.inputStream.bufferedReader().readLines()
            proc.waitFor()
            val styles = HashMap<String, Style>()
            var name: String? = null
            var parent: String? = null
            var items = HashMap<String, String>()
            var inDefault = false
            fun flush() { if (name != null && inDefault) styles[name!!] = Style(parent, items) }
            for (line in lines) {
                val t = line.trim()
                if (t.startsWith("resource ")) {
                    flush(); inDefault = false; items = HashMap(); parent = null
                    name = t.split(" ").getOrNull(2)?.takeIf { it.startsWith("style/") }?.removePrefix("style/")
                } else if (name != null && t.contains("(style)") && t.startsWith("(")) {
                    flush(); items = HashMap(); inDefault = t.startsWith("() ")
                    parent = Regex("parent=style/(\\S+)").find(t)?.groupValues?.get(1)
                } else if (name != null && inDefault) {
                    Regex("^(\\w+)\\(0x[0-9a-f]+\\)=(.*)$").find(t)?.let { items[it.groupValues[1]] = it.groupValues[2] }
                }
            }
            flush()
            return styles
        }
        val before = table(stock)
        val after = table(patchedApk)
        check(before.size > 300 && before.keys == after.keys) { "style tables differ: ${before.size} vs ${after.size}" }
        fun effective(t: Map<String, Style>, style: String, attr: String): String? {
            var cur: String? = style
            while (cur != null) {
                val s = t[cur] ?: return null
                s.items[attr]?.let { return it }
                cur = s.parent
            }
            return null
        }
        val keys = listOf("bg_00", "b00", "bg_05", "b02", "activitys_bg", "bg_01", "bg_04", "dialer_bg")
        val darkStyles = setOf("EyeconAppDarkTheme", "EyeconAppDarkTheme.TransparentBackground")
        val changed = mutableSetOf<String>()
        for (style in before.keys) for (key in keys) {
            val was = effective(before, style, key)
            val now = effective(after, style, key)
            if (was != now) {
                changed += style
                assertTrue(style in darkStyles && now == "#ff000000", "AMOLED black: $style $key changed from $was to $now")
            }
        }
        assertEquals(darkStyles, changed, "AMOLED black: the styles whose effective backgrounds changed")
        // The transparent variant keeps its transparent activity background.
        assertEquals(effective(before, "EyeconAppDarkTheme.TransparentBackground", "activitys_bg"),
            effective(after, "EyeconAppDarkTheme.TransparentBackground", "activitys_bg"))
        for (key in keys - "activitys_bg") assertEquals("#ff000000", effective(after, "EyeconAppDarkTheme", key), key)
        // Dark green (both variants) and the base theme keep their stock effective values.
        for (style in listOf("EyeconDarkGreenTheme", "EyeconDarkGreenTheme.TransparentBackground", "EyeconBaseDarkTheme")) {
            assertTrue(style in before, "$style is not in the table")
        }
    }
}
