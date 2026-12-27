import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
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
import java.io.File

private const val EXTENSION = "Lapp/antigravitypatch/"
private const val COMPAT = "${EXTENSION}Api33Compat;"
private const val GUARD = "handleSetLineHeightBelow34"
private val fieldNames = mapOf(
    "actionScrollInDirection" to "ACTION_SCROLL_IN_DIRECTION",
    "controlAvailableSettingsOverrides" to "CONTROL_AVAILABLE_SETTINGS_OVERRIDES",
    "requestAvailableColorSpaceProfiles" to "REQUEST_AVAILABLE_COLOR_SPACE_PROFILES",
    "controlSettingsOverride" to "CONTROL_SETTINGS_OVERRIDE",
    "extensionStrength" to "EXTENSION_STRENGTH"
)

// 実装の対応表とは独立に、各範囲の先頭から順に期待するパレットの末尾 1 バイトを並べる。
private val systemColors = buildMap<Int, Int> {
    fun palette(first: Int, vararg colors: Int) {
        colors.forEachIndexed { i, color -> put(first + i, 0x01060000 + color) }
    }
    palette(0x0106005e,
        0x3a, 0x42, 0x3f, 0x37, 0x47, 0x4f, 0x4c, 0x44, 0x54, 0x5c, 0x59, 0x51,
        0x1e, 0x28, 0x1e, 0x28, 0x1e, 0x1d, 0x1f, 0x20, 0x20, 0x1e, 0x20, 0x2d, 0x33, 0x31)
    put(0x01060078, 0xffb3261e.toInt())
    put(0x01060079, 0xffffffff.toInt())
    put(0x0106007a, 0xfff9dedc.toInt())
    put(0x0106007b, 0xff410e0b.toInt())
    palette(0x01060089,
        0x40, 0x3a, 0x3b, 0x41, 0x4d, 0x47, 0x48, 0x4e, 0x5a, 0x54, 0x55, 0x5b,
        0x28, 0x20, 0x28, 0x20, 0x28, 0x29, 0x28, 0x27, 0x26, 0x26, 0x28, 0x33, 0x2e, 0x30)
    put(0x010600a3, 0xfff2b8b5.toInt())
    put(0x010600a4, 0xff601410.toInt())
    put(0x010600a5, 0xff8c1d18.toInt())
    put(0x010600a6, 0xfff9dedc.toInt())
    palette(0x010600b4, 0x3a, 0x3b, 0x42, 0x40, 0x47, 0x48, 0x4f, 0x4d, 0x54, 0x55, 0x5c, 0x5a, 0x2e, 0x33)
}

private fun dumpResources(apk: String): List<String> {
    val sdk = checkNotNull(System.getenv("ANDROID_HOME")) { "ANDROID_HOME を設定してください" }
    val process = ProcessBuilder("$sdk/build-tools/36.0.0/aapt2", "dump", "resources", apk)
        .redirectError(ProcessBuilder.Redirect.INHERIT).start()
    val lines = process.inputStream.bufferedReader().use { it.readLines() }
    check(process.waitFor() == 0) { "リソースの読み取りに失敗しました: $apk" }
    return lines
}

// 参照先だけでなく、エラー色が参照から ARGB 値に変わったことも実際の APK 同士で比較する。
private fun testResourceColors() {
    val original = dumpResources("build/merged.apk")
    val patched = dumpResources("build/unsigned.apk")
    check(original.size == patched.size)
    val reference = Regex("@0x(010600(?:5[ef]|[6-9ab][0-9a-f]|c[01]))\\b")
    val seen = mutableSetOf<Int>()
    var count = 0
    for (i in original.indices) {
        check(!reference.containsMatchIn(patched[i])) { "未置換の参照: ${patched[i]}" }
        val expected = reference.replace(original[i]) { match ->
            val id = match.groupValues[1].toInt(16)
            val color = systemColors.getValue(id)
            seen.add(id)
            count++
            if (color < 0) "#%08x".format(color) else "@0x%08x".format(color)
        }
        if (original[i] != expected) check(patched[i] == expected) { "期待値: $expected 実際: ${patched[i]}" }
    }
    check(seen == systemColors.keys && seen.size == 74)
    println("システム色の検査完了（${seen.size} 色、参照 $count 件、未置換 0 件）")
}

private fun methods(apk: String): Sequence<Method> {
    val container = DexFileFactory.loadDexContainer(File(apk), Opcodes.forApi(33))
    return container.dexEntryNames.asSequence().flatMap { entry ->
        container.getEntry(entry)!!.dexFile.classes.asSequence().flatMap { it.methods }
    }
}

private val Instruction.callee get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.reg get() = (this as OneRegisterInstruction).registerA

// D8 の出力で SDK_INT < 34 がフィールドを読まずに null を返すことを確認する。
private fun guardedField(helper: Method): FieldReference {
    val code = helper.implementation!!.instructions.toList()
    check(code.map { it.opcode } == listOf(Opcode.SGET, Opcode.CONST_16, Opcode.IF_LT,
        Opcode.SGET_OBJECT, Opcode.GOTO, Opcode.CONST_4, Opcode.RETURN_OBJECT)) { helper }
    check((code[0] as ReferenceInstruction).reference.toString() == "Landroid/os/Build\$VERSION;->SDK_INT:I")
    check((code[1] as NarrowLiteralInstruction).narrowLiteral == 34 && code[0].reg != code[1].reg)
    val branch = code[2] as TwoRegisterInstruction
    check(branch.registerA == code[0].reg && branch.registerB == code[1].reg)
    check((code[2] as OffsetInstruction).codeOffset == code.subList(2, 5).sumOf { it.codeUnits })
    check((code[4] as OffsetInstruction).codeOffset == code[4].codeUnits + code[5].codeUnits)
    check((code[5] as NarrowLiteralInstruction).narrowLiteral == 0)
    check(code[3].reg == code[6].reg && code[5].reg == code[6].reg)
    val field = (code[3] as ReferenceInstruction).reference as FieldReference
    check(field.name == fieldNames.getValue(helper.name) && field.type == helper.returnType &&
        helper.parameterTypes.isEmpty()) { helper }
    return field
}

private data class FieldRead(val caller: String, val getter: String, val register: Int)

private fun checkCameraFallback(code: List<Instruction>, index: Int, getter: String) {
    val offsets = code.runningFold(0) { offset, insn -> offset + insn.codeUnits }
    fun destination(i: Int) = offsets[i] + (code[i] as OffsetInstruction).codeOffset
    val guard = index + 2
    if (code[guard].opcode != Opcode.IF_EQZ) {
        // Map.put 側は先行する利用可否の分岐でブロック全体を飛ばす。
        val available = code.indexOfFirst { it.callee?.name == "controlAvailableSettingsOverrides" }
        check(getter == "controlSettingsOverride" && available in 0 until index &&
            code[guard + 2].callee?.name == "put" && destination(available + 2) == offsets[guard + 3])
        return
    }
    check(code[guard].reg == code[index + 1].reg)
    if (getter == "controlSettingsOverride") {
        check(code[guard + 2].callee?.name == "add" && destination(guard) == offsets[guard + 3])
    } else {
        val absent = (guard + 1 until code.size).first { code[it].opcode == Opcode.IF_EQZ }
        check(destination(guard) == destination(absent))
    }
}

// パッチ側の対応表を使わず、拡張が実際に委譲する Android メソッドから置換前の呼び出しを復元する。
private fun delegate(helper: Method): MethodReference {
    val body = checkNotNull(helper.implementation)
    val candidates = body.instructions.mapNotNull { instruction ->
        val ref = instruction.callee ?: return@mapNotNull null
        if (!ref.definingClass.startsWith("Landroid/") || ref.returnType != helper.returnType) return@mapNotNull null
        val params = when (instruction.opcode) {
            Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> listOf(ref.definingClass) + ref.parameterTypes
            Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE -> ref.parameterTypes
            else -> return@mapNotNull null
        }
        ref.takeIf { params == helper.parameterTypes }
    }
    // 手書き入力とタッチのしきい値は引数型と戻り値型が同じ。
    return candidates.singleOrNull { it.name == helper.name } ?: candidates.single()
}

private data class Call(val caller: String, val target: String, val range: Boolean, val registers: List<Int>)

private fun Instruction.call(caller: Method, target: MethodReference): Call {
    val registers = when (this) {
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        else -> error("呼び出し命令ではありません: $opcode")
    }
    return Call(caller.toString(), target.toString(), this is RegisterRangeInstruction, registers)
}

fun main() {
    testResourceColors()
    val patched = methods("build/unsigned.apk")
    val helpers = patched.filter { it.definingClass == COMPAT }.toList()
    val guard = helpers.single { it.name == GUARD }
    val getters = helpers.filter { it.name in fieldNames }.associateBy(::guardedField)
    check(getters.values.map { it.name }.toSet() == fieldNames.keys)
    val delegates = helpers.filter { it != guard && it.name !in fieldNames }.associate { delegate(it) to it }
    check(delegates.size + getters.size == helpers.size - 1)
    val colorHelpers = helpers.filter { it.name == "getColor" || it.name == "getColorStateList" }
    check(colorHelpers.size == 4)
    for (helper in colorHelpers) {
        val calls = helper.implementation!!.instructions.mapNotNull { it.callee?.toString() }
        check("${EXTENSION}SystemColorsKt;->systemColorForSdk(II)I" in calls)
        check("${EXTENSION}SystemColorsKt;->isLiteralColor(II)Z" in calls)
        if (helper.name == "getColorStateList") {
            check("Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;" in calls)
        }
    }
    val owners = delegates.keys.map { it.definingClass }.toSet()
    val expected = mutableListOf<Call>()
    val actual = mutableListOf<Call>()
    val expectedReads = mutableListOf<FieldRead>()
    val actualReads = mutableListOf<FieldRead>()
    val overrides = mutableSetOf<String>()
    val guarded = mutableSetOf<String>()
    val dexColors = mutableSetOf<Int>()

    for (method in methods("build/merged.apk")) {
        if (method.definingClass.startsWith(EXTENSION)) continue
        for (instruction in method.implementation?.instructions ?: continue) {
            if (instruction.opcode == Opcode.SGET_OBJECT) {
                val getter = getters[(instruction as ReferenceInstruction).reference as FieldReference] ?: continue
                expectedReads.add(FieldRead(method.toString(), getter.name, instruction.reg))
                continue
            }
            if (instruction is NarrowLiteralInstruction && instruction.narrowLiteral in 0x0106005e..0x010600c1) {
                dexColors.add(instruction.narrowLiteral)
            }
            val ref = instruction.callee ?: continue
            if (ref.definingClass !in owners) continue
            val helper = delegates[ref] ?: continue
            if (instruction.opcode == Opcode.INVOKE_SUPER || instruction.opcode == Opcode.INVOKE_SUPER_RANGE) {
                check(helper.name == "setLineHeight")
                overrides.add(method.toString())
            } else expected.add(instruction.call(method, helper))
        }
    }

    check(dexColors == systemColors.filterValues { it > 0 }.keys && dexColors.size == 66) {
        "DEX のシステム色が想定と異なります"
    }
    for (method in patched) {
        if (method.definingClass.startsWith(EXTENSION)) continue
        val body = method.implementation ?: continue
        for ((index, instruction) in body.instructions.withIndex()) {
            if (instruction.opcode == Opcode.SGET_OBJECT) {
                val field = (instruction as ReferenceInstruction).reference as FieldReference
                check(field !in getters) { "未置換のフィールド: $method -> $field" }
                continue
            }
            val ref = instruction.callee ?: continue
            check(delegates[ref] !in colorHelpers) { "未置換の色取得: $method -> $ref" }
            if (ref.definingClass != COMPAT) continue
            check(instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE)
            if (ref.name in fieldNames) {
                check(getters.values.any { it == ref } && instruction.opcode == Opcode.INVOKE_STATIC &&
                    (instruction as FiveRegisterInstruction).registerCount == 0) { method }
                val code = body.instructions.toList()
                val result = code[index + 1]
                check(result.opcode == Opcode.MOVE_RESULT_OBJECT) { method }
                if (ref.name != "actionScrollInDirection") checkCameraFallback(code, index, ref.name)
                actualReads.add(FieldRead(method.toString(), ref.name, result.reg))
                continue
            }
            if (ref != guard) {
                actual.add(instruction.call(method, ref))
                continue
            }
            val code = body.instructions.toList()
            check(code.first().callee == guard && body.registerCount >= 4)
            check(instruction.call(method, ref).registers == (body.registerCount - 3 until body.registerCount).toList())
            check(code[1].opcode == Opcode.MOVE_RESULT && code[2].opcode == Opcode.IF_EQZ &&
                code[3].opcode == Opcode.RETURN_VOID && (code[2] as OffsetInstruction).codeOffset == 3)
            check(code.any { (it.opcode == Opcode.INVOKE_SUPER || it.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                it.callee.toString() == "Landroid/widget/TextView;->setLineHeight(IF)V" })
            guarded.add(method.toString())
        }
    }
    check(expected.any { it.target.contains("->forNamespace(") })
    check(expected.any { it.target.contains("->getColor(") })
    check(expectedReads.map { it.getter }.toSet() == fieldNames.keys)
    check(expectedReads.any { it.getter == "actionScrollInDirection" && it.caller.endsWith("-><clinit>()V") })
    check(actualReads.groupingBy { it }.eachCount() == expectedReads.groupingBy { it }.eachCount()) {
        "フィールドの読み取り先が異なります: $expectedReads / $actualReads"
    }
    println("静的フィールドの検査完了（${getters.size} 種類、置換 ${actualReads.size} 件、未置換 0 件）")
    check(actual.groupingBy { it }.eachCount() == expected.groupingBy { it }.eachCount()) { "呼び出しの差異があります" }
    check(guarded == overrides && guarded.isNotEmpty())
    println("Android 13 互換処理の検査完了（置換 ${actual.size} 件、行高の分岐 ${guarded.size} 件）")
}
