import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "bitpit.launcher"
private const val ANALYTICS_DEACTIVATED_KEY = "firebase_analytics_collection_deactivated"
private const val CRASHLYTICS_USER_ID_KEY = "bitpit.launcher.key.CRASHLYTICS_USER_ID"

private val TELEMETRY_WORKERS = listOf(
    "Lbitpit/launcher/analytics/consent/GdprConsentSyncWorker;",
    "Lbitpit/launcher/analytics/RetentionEventsWorker;",
    "Lbitpit/launcher/analytics/singular/SingularFirstSessionReportWorker;",
    "Lbitpit/launcher/analytics/singular/SingularSessionReportWorker;",
    "Lbitpit/launcher/analytics/singular/SingularEventReportWorker;",
    "Lbitpit/launcher/usage/report/UsageReportUploadWorker;",
)

class NiagaraSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.strings(): List<String> = instructions().mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }

    /** The one class whose toString holds [text] (R8-renamed library classes, found like the patch). */
    private fun List<ClassDef>.byToString(text: String): ClassDef {
        val found = filter { cls -> cls.methods.any { it.name == "toString" && text in it.strings() } }
        assertEquals(1, found.size, "classes with a \"$text\" toString: ${found.map { it.type }}")
        return found.single()
    }

    @Test
    fun `Niagara patches stop telemetry, report Pro and hide the diagnostic tile`() {
        val root = repoRoot()
        val apk = File(root, "apks/niagara/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "1.16.40",
            patchNames = setOf("Disable telemetry", "Enable Premium", "Fix home screen numbers tile", "Raise widget stack limit"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"
        val byType = classes.associateBy { it.type }

        // 1. Every telemetry worker's renamed doWork starts with Result.success(): the call to
        // Result's only static no-arg method returning Success, whose result is returned.
        val success = classes.byToString("Success {mOutputData=")
        val result = byType.getValue(success.superclass!!)
        val factories = result.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == success.type
        }
        assertEquals(1, factories.size, "${result.type} success() factories: ${factories.map { it.name }}")
        val factory = factories.single()
        for (worker in TELEMETRY_WORKERS) {
            val doWorks = byType.getValue(worker).methods.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.name != "<init>" &&
                    it.parameterTypes.size == 1 && it.returnType == "Ljava/lang/Object;" &&
                    it.implementation != null
            }
            assertEquals(1, doWorks.size, "$worker doWork candidates: ${doWorks.map { it.name }}")
            val doWork = doWorks.single()
            val label = "$worker->${doWork.name}"
            assertReturnsMethodCall(doWork, result.type, factory.name, label, diagnostics)
            val call = (doWork.instructions().first() as ReferenceInstruction).reference as MethodReference
            assertTrue(
                call.parameterTypes.isEmpty() && call.returnType == success.type,
                "$label calls $call, not ${result.type}->${factory.name}()${success.type}"
            )
        }

        // 2. The Singular request sender (the only method with the "attribution" path) returns the
        // R8-renamed kotlin.Unit INSTANCE first.
        val unit = classes.byToString("kotlin.Unit")
        val senders = classes.flatMap { it.methods }.filter { "attribution" in it.strings() }
        assertEquals(1, senders.size, "\"attribution\" methods: ${senders.map { "${it.definingClass}->${it.name}" }}")
        val sender = senders.single()
        val senderLabel = "${sender.definingClass}->${sender.name}"
        assertEquals(
            listOf("Ljava/lang/String;", "Lkotlinx/serialization/KSerializer;"),
            sender.parameterTypes.map(CharSequence::toString).let { listOf(it[0], it[2]) },
            "$senderLabel parameters"
        )
        val senderInsns = sender.instructions()
        val unitRead = senderInsns[0]
        val unitField = (unitRead as? ReferenceInstruction)?.reference as? FieldReference
        assertTrue(
            unitRead.opcode == Opcode.SGET_OBJECT && unitField?.definingClass == unit.type && unitField.type == unit.type &&
                senderInsns[1].opcode == Opcode.RETURN_OBJECT &&
                (senderInsns[1] as OneRegisterInstruction).registerA == (unitRead as OneRegisterInstruction).registerA,
            "$senderLabel does not return ${unit.type} first; got ${senderInsns.take(2).map { it.opcode }} $unitField\n$diagnostics"
        )

        // 3. Crashlytics: in the class whose constructor throws "FirebaseCrashlytics component is
        // not present.", the ()V enable method (putString of the user id key) returns at once and
        // the disable twin (remove) keeps its code.
        val switches = classes.filter { cls ->
            cls.methods.any { it.name == "<init>" && "FirebaseCrashlytics component is not present." in it.strings() }
        }
        assertEquals(1, switches.size, "Crashlytics switch classes: ${switches.map { it.type }}")
        val keyed = switches.single().methods.filter {
            it.returnType == "V" && it.parameterTypes.isEmpty() && CRASHLYTICS_USER_ID_KEY in it.strings()
        }
        fun Method.callsEditor(name: String) = instructions().any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/content/SharedPreferences\$Editor;" && ref.name == name
        }
        val enables = keyed.filter { it.callsEditor("putString") }
        val disables = keyed.filter { it.callsEditor("remove") }
        assertEquals(1, enables.size, "Crashlytics enable methods: ${enables.map { it.name }}")
        assertEquals(1, disables.size, "Crashlytics disable methods: ${disables.map { it.name }}")
        assertReturnsEarlyVoid(enables.single(), "Crashlytics enable ${enables.single().name}", diagnostics)
        assertTrue(
            disables.single().instructions().first().opcode != Opcode.RETURN_VOID,
            "the Crashlytics disable method was changed"
        )

        // 4. The single "firebase_analytics_collection_deactivated" read is overwritten with
        // Boolean.TRUE after its move-result.
        val readers = classes.flatMap { it.methods }.filter { ANALYTICS_DEACTIVATED_KEY in it.strings() }
        assertEquals(1, readers.size, "$ANALYTICS_DEACTIVATED_KEY readers: ${readers.map { "${it.definingClass}->${it.name}" }}")
        val reader = readers.single()
        val readLabel = "${reader.definingClass}->${reader.name} ($ANALYTICS_DEACTIVATED_KEY)"
        val readInsns = reader.instructions()
        val keyIndex = readInsns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == ANALYTICS_DEACTIVATED_KEY
        }
        val keyRegister = (readInsns[keyIndex] as OneRegisterInstruction).registerA
        val read = readInsns[keyIndex + 1]
        val readRef = (read as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            read is FiveRegisterInstruction && read.registerCount == 2 && read.registerD == keyRegister &&
                readRef?.returnType == "Ljava/lang/Boolean;" &&
                readRef.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;"),
            "$readLabel: the key is not read through a Boolean get(String); got ${read.opcode} $readRef"
        )
        val move = readInsns[keyIndex + 2]
        val forced = readInsns[keyIndex + 3]
        val forcedField = (forced as? ReferenceInstruction)?.reference as? FieldReference
        assertTrue(
            move.opcode == Opcode.MOVE_RESULT_OBJECT && forced.opcode == Opcode.SGET_OBJECT &&
                forcedField?.definingClass == "Ljava/lang/Boolean;" && forcedField.name == "TRUE" &&
                (forced as OneRegisterInstruction).registerA == (move as OneRegisterInstruction).registerA,
            "$readLabel: the read is not overwritten with Boolean.TRUE; got ${readInsns.drop(keyIndex).take(4).map { it.opcode }}"
        )

        // 5. The account-state (Z,Z,Z) constructor (the flags class of the account record)
        // starts by setting its first two flags true; the stock body follows.
        // Found like the patch: the static JWT parse method (claims "pro", "flg", "eml", "sid"),
        // whose invoke-direct <init>(Z,Z,Z)V names the flags class.
        val parsers = classes.flatMap { it.methods }.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size == 2 &&
                method.parameterTypes[0] == "Ljava/lang/String;" && method.implementation != null &&
                listOf("pro", "flg", "eml", "sid").all { it in method.strings() }
        }
        assertEquals(1, parsers.size, "JWT parse methods: ${parsers.map { "${it.definingClass}->${it.name}" }}")
        val flagsTypes = parsers.single().instructions().mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.filter {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z", "Z")
        }.map { it.definingClass }.distinct()
        assertEquals(1, flagsTypes.size, "flags classes built by the JWT parse: $flagsTypes")
        val flagsType = flagsTypes.single()
        val flags = byType.getValue(flagsType)
        val flagFields = flags.fields.toList()
        assertEquals(3, flagFields.size, "$flagsType fields: ${flagFields.map { it.name }}")
        assertTrue(flagFields.all { it.type == "Z" }, "$flagsType has non-boolean fields")

        fun Instruction.trueConstInto(register: Int) = this is NarrowLiteralInstruction &&
            opcode == Opcode.CONST_4 && narrowLiteral.toInt() == 1 &&
            (this as OneRegisterInstruction).registerA == register

        val proCtor = flags.method("<init>", listOf("Z", "Z", "Z"))
        val proInsns = proCtor.instructions()
        val p1 = proCtor.implementation!!.registerCount - 3
        assertTrue(
            proInsns.size >= 3 && proInsns[0].trueConstInto(p1) && proInsns[1].trueConstInto(p1 + 1),
            "$flagsType.<init>(Z,Z,Z) does not set p1/p2 true first; got ${proInsns.take(2).map { it.opcode }}"
        )
        val stockCtor = patchedApkClasses(apk).first { it.type == flagsType }.method("<init>", listOf("Z", "Z", "Z"))
        assertEquals(
            stockCtor.instructions().map { it.opcode },
            proInsns.drop(2).map { it.opcode },
            "$flagsType.<init>(Z,Z,Z) changed beyond the two forced flags"
        )

        // 6. The Channels diagnostic tip: the manager class (the one holding both the hashCode
        // fingerprint builder and its constant-true Tip handler) now has a handler whose body is
        // const/4 0; return, so the giant numbers tile is never accepted.
        val tipManagers = classes.filter { cls ->
            cls.methods.any { builder ->
                builder.buildsHashCodeFingerprint() &&
                    cls.methods.any { handler ->
                        handler.returnType == "Z" &&
                            handler.parameterTypes.singleOrNull() == builder.parameterTypes.firstOrNull()
                    }
            }
        }
        assertEquals(1, tipManagers.size, "Channels tip managers: ${tipManagers.map { it.type }}")
        val tipManager = tipManagers.single()
        val tipBuilders = tipManager.methods.filter { it.buildsHashCodeFingerprint() }
        assertEquals(1, tipBuilders.size, "${tipManager.type} fingerprint builders: ${tipBuilders.map { it.name }}")
        val tipHandlers = tipManager.methods.filter {
            it.returnType == "Z" &&
                it.parameterTypes.singleOrNull() == tipBuilders.single().parameterTypes.firstOrNull()
        }
        assertEquals(1, tipHandlers.size, "${tipManager.type} Tip handlers: ${tipHandlers.map { it.name }}")
        val stockHandler = patchedApkClasses(apk).first { it.type == tipManager.type }.methods.single {
            it.name == tipHandlers.single().name &&
                it.parameterTypes.map(CharSequence::toString) == tipHandlers.single().parameterTypes.map(CharSequence::toString)
        }
        assertTrue(
            stockHandler.isConstantTrueReturn(),
            "the stock ${tipManager.type}->${stockHandler.name} is not a constant-true handler; " +
                "the patch may have hit an unrelated method\n$diagnostics"
        )
        assertForcedBoolean(
            tipHandlers.single(),
            false,
            "Channels diagnostic tip handler ${tipManager.type}->${tipHandlers.single().name}",
            diagnostics,
        )

        // 7. Raise widget stack limit. Add method (the only one with "Widget stack at "): the
        // iget-boolean/if-eqz pair is now followed by const/16 0x14, not const/4 4.
        fun Instruction.literalInto(opcode: Opcode, value: Int, register: Int? = null) =
            this.opcode == opcode && (this as NarrowLiteralInstruction).narrowLiteral == value &&
                (register == null || (this as OneRegisterInstruction).registerA == register)

        val addMethods = classes.flatMap { it.methods }.filter {
            it.returnType == "Ljava/lang/Object;" && "Widget stack at " in it.strings()
        }
        assertEquals(1, addMethods.size, "\"Widget stack at \" methods: ${addMethods.map { "${it.definingClass}->${it.name}" }}")
        val addInsns = addMethods.single().instructions()
        val proFlag = addInsns.indices.filter { i ->
            val ref = (addInsns[i] as? ReferenceInstruction)?.reference as? FieldReference
            addInsns[i].opcode == Opcode.IGET_BOOLEAN && ref?.type == "Z" &&
                addInsns.getOrNull(i + 1)?.opcode == Opcode.IF_EQZ &&
                addInsns.getOrNull(i + 2)?.literalInto(Opcode.CONST_16, 0x14) == true
        }
        assertEquals(1, proFlag.size, "Pro-flag/limit sequences with const/16 0x14 in ${addMethods.single().name}\n$diagnostics")
        val stockAdd = patchedApkClasses(apk).flatMap { it.methods }.single {
            it.definingClass == addMethods.single().definingClass && it.name == addMethods.single().name &&
                it.parameterTypes.map(CharSequence::toString) == addMethods.single().parameterTypes.map(CharSequence::toString)
        }.instructions()
        val stockLimit = stockAdd[proFlag.single() + 2]
        assertTrue(
            stockLimit.literalInto(Opcode.CONST_4, 4, (addInsns[proFlag.single() + 2] as OneRegisterInstruction).registerA),
            "the stock add method does not hold const/4 4 after the Pro flag test; got ${stockLimit.opcode}"
        )

        // Stack-full pre-check: size(), move-result, const/4 4 (kept), ..., add-int/lit8 size,size,-16 right before the if-lt.
        val fullMethods = classes.flatMap { it.methods }.filter { m ->
            val params = m.parameterTypes.map(CharSequence::toString)
            m.returnType == "Ljava/lang/Object;" && params.size == 3 && params[0] == "Ljava/util/List;" &&
                params[1] == "Z" && params[2].startsWith("L") && m.implementation != null &&
                m.instructions().any {
                    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Ljava/util/List;" && ref.name == "size"
                }
        }
        val checks = fullMethods.mapNotNull { m ->
            val insns = m.instructions()
            val i = insns.indices.firstOrNull { k ->
                val ref = (insns[k] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.name == "size" && ref.definingClass == "Ljava/util/List;" &&
                    insns.getOrNull(k + 1)?.opcode == Opcode.MOVE_RESULT &&
                    insns.getOrNull(k + 2)?.literalInto(Opcode.CONST_4, 4) == true &&
                    insns.subList(k + 3, minOf(insns.size, k + 7)).any { it.opcode == Opcode.ADD_INT_LIT8 }
            }
            if (i == null) null else m to i
        }
        assertEquals(1, checks.size, "stack-full pre-checks with an add-int/lit8 before the compare: ${checks.map { it.first.name }}\n$diagnostics")
        val (fullMethod, sizeAt) = checks.single()
        assertEquals(
            addMethods.single().definingClass, fullMethod.definingClass,
            "the stack-full pre-check must sit in the add method's class",
        )
        val fullInsns = fullMethod.instructions()
        val sizeReg = (fullInsns[sizeAt + 1] as OneRegisterInstruction).registerA
        val limitReg = (fullInsns[sizeAt + 2] as OneRegisterInstruction).registerA
        val adjustAt = (sizeAt + 3 until fullInsns.size).first { fullInsns[it].opcode == Opcode.ADD_INT_LIT8 }
        val adjust = fullInsns[adjustAt]
        assertTrue(
            adjust is TwoRegisterInstruction && adjust.registerA == sizeReg && adjust.registerB == sizeReg &&
                (adjust as NarrowLiteralInstruction).narrowLiteral == -16,
            "the size adjustment is not add-int/lit8 v$sizeReg, v$sizeReg, -16; got $adjust"
        )
        val compare = fullInsns[adjustAt + 1]
        assertTrue(
            compare.opcode == Opcode.IF_LT && (compare as TwoRegisterInstruction).registerA == sizeReg &&
                compare.registerB == limitReg,
            "the adjustment is not right before if-lt v$sizeReg, v$limitReg; got ${compare.opcode}"
        )
    }
}

/** The diagnostic message builder: empty StringBuilder, >=2 append(int), >=2 Math.abs(int). */
private fun Method.buildsHashCodeFingerprint(): Boolean {
    if (implementation == null) return false
    var emptyBuilders = 0
    var intAppends = 0
    var absCalls = 0
    for (instruction in implementation!!.instructions) {
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        when {
            reference.definingClass == "Ljava/lang/StringBuilder;" && reference.name == "<init>" &&
                reference.parameterTypes.isEmpty() -> emptyBuilders++

            reference.definingClass == "Ljava/lang/StringBuilder;" && reference.name == "append" &&
                reference.parameterTypes.singleOrNull() == "I" -> intAppends++

            reference.definingClass == "Ljava/lang/Math;" && reference.name == "abs" &&
                reference.parameterTypes.singleOrNull() == "I" -> absCalls++
        }
    }
    return emptyBuilders >= 1 && intAppends >= 2 && absCalls >= 2
}

/** A Boolean method whose whole body is `const/4 v0, 1; return v0`. */
private fun Method.isConstantTrueReturn(): Boolean {
    if (returnType != "Z") return false
    val instructions = implementation?.instructions?.toList() ?: return false
    if (instructions.size != 2) return false
    if (instructions[0].opcode != Opcode.CONST_4 || instructions[1].opcode != Opcode.RETURN) return false
    return (instructions[0] as NarrowLiteralInstruction).narrowLiteral == 1
}
