package hooman.morphe.patches.swiftkey.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import org.w3c.dom.Element
import java.io.File
import java.util.zip.ZipInputStream

private const val RUNTIME_CLASS = "Lapp/morphe/extension/swiftkey/CustomLayoutsRuntime;"

private val CUSTOM_LAYOUT_TITLES = linkedMapOf(
    "custom_layout_ru_jazzuri" to "Jazzuri",
    "custom_layout_ru_chyk" to "Kureichyk (9 кл.)",
    "custom_layout_ru_llerik" to "Llerik (8 кл., 4 ряда)",
    "custom_layout_ru_4row" to "4-рядная (RU)",
    "custom_layout_ru_kirhe_ruen" to "Kirhe (RU+EN)",
    "custom_layout_ru_kirhe" to "Kirhe (RU)",
    "custom_layout_ru_srow" to "С рядом символов (RU)",
    "custom_layout_ru_fullpc" to "Компьютерная (PC RU)",
    "custom_layout_ru_win_arr" to "Русская (стрелки)",
    "custom_layout_ru_lim_arr" to "Русская компактная (стрелки)",
    "custom_layout_ru_kirhe_ruen_arr" to "Kirhe RU+EN (стрелки)",
    "custom_layout_ru_kirhe_arr" to "Kirhe RU (стрелки)",
    "custom_layout_ru_jazzuri_arr" to "Jazzuri (стрелки)",
    "custom_layout_ru_chyk_arr" to "Kureichyk 9 кл. (стрелки)",
    "custom_layout_ru_llerik_arr" to "Llerik 8 кл. (стрелки)",
    "custom_layout_ru_4row_arr" to "4-рядная RU (стрелки)",
    "custom_layout_ru_srow_arr" to "С рядом символов RU (стрелки)",
    "custom_layout_en_chyk" to "Kureichyk (EN)",
    "custom_layout_en_llerik" to "Llerik (EN)",
    "custom_layout_en_kirhe_enru" to "Kirhe (EN+RU)",
    "custom_layout_en_kirhe" to "Kirhe (EN)",
    "custom_layout_en_srow" to "Symbols Row (EN)",
    "custom_layout_en_fullpc" to "Full PC (EN)",
    "custom_layout_en_qwerty_arr" to "QWERTY (arrows)",
    "custom_layout_en_kirhe_enru_arr" to "Kirhe EN+RU (arrows)",
    "custom_layout_en_kirhe_arr" to "Kirhe EN (arrows)",
    "custom_layout_en_chyk_arr" to "Kureichyk EN (arrows)",
    "custom_layout_en_llerik_arr" to "Llerik EN (arrows)",
    "custom_layout_en_srow_arr" to "Symbols Row EN (arrows)",
)

private val layoutEnumFingerprint = Fingerprint(
    name = "<clinit>",
    strings = listOf("ARABIC_3_WESTERN", "RUSSIAN_WIN", "QWERTY"),
)

private val customLayoutsResourcesPatch = resourcePatch(
    description = "Добавляет 29 кастомных раскладок из мода Tanh / 4PDA (включая Kirhe и варианты со стрелками < > у пробела).",
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        val cl = object {}.javaClass.classLoader
        val stream = cl.getResourceAsStream("swiftkey/custom-layouts.zip")
            ?: error("Missing bundled custom layouts archive: swiftkey/custom-layouts.zip")
        ZipInputStream(stream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                if (!entry.isDirectory) {
                    val outFile: File = get(name)
                    outFile.parentFile?.mkdirs()
                    outFile.outputStream().use { out -> zip.copyTo(out) }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        document("res/values/strings.xml").use { doc ->
            val root = doc.documentElement
            for ((name, value) in CUSTOM_LAYOUT_TITLES) {
                val existing = (0 until root.childNodes.length).asSequence()
                    .mapNotNull { root.childNodes.item(it) as? Element }
                    .firstOrNull { it.getAttribute("name") == name }
                if (existing != null) {
                    existing.textContent = value
                } else {
                    root.appendChild(
                        doc.createElement("string").apply {
                            setAttribute("name", name)
                            textContent = value
                        },
                    )
                }
            }
        }
    }
}

@Suppress("unused")
val customLayoutsPatch = bytecodePatch(
    name = "Кастомные раскладки (Tanh / Kirhe / стрелки у пробела)",
    description = "Добавляет 29 кастомных раскладок из мода Tanh и 4PDA (17 русских + 12 английских: Kirhe RU/EN/RU+EN, Jazzuri, Kureichyk 9 кл., Llerik 8 кл., 4-рядная, с рядом символов, PC, а также версии со стрелками курсора < > по бокам пробела, включая штатные Русскую и QWERTY) отдельными пунктами в списке раскладок SwiftKey, не заменяя штатные.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(customLayoutsResourcesPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        val clinitMethod = layoutEnumFingerprint.method
        val enumType = clinitMethod.definingClass
        val arrayType = "[$enumType"

        // 1. Hook layout enum <clinit> right before storing $VALUES array.
        val clinitInsns = clinitMethod.instructions.toList()
        val valuesSputIndex = clinitInsns.indexOfLast { insn ->
            insn.opcode == Opcode.SPUT_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type == arrayType
        }
        if (valuesSputIndex < 0) {
            throw PatchException("Could not find $arrayType sput-object in $enumType.<clinit>")
        }
        val valuesReg = (clinitInsns[valuesSputIndex] as OneRegisterInstruction).registerA
        clinitMethod.addInstructions(
            valuesSputIndex,
            """
                invoke-static {v$valuesReg}, $RUNTIME_CLASS->extendLayouts([Ljava/lang/Object;)[Ljava/lang/Object;
                move-result-object v$valuesReg
                check-cast v$valuesReg, $arrayType
            """.trimIndent(),
        )

        // 2. Hook KeyboardService.onCreate() so resource IDs resolve early on IME startup.
        val kbClass = mutableClassDefBy("Lcom/touchtype/KeyboardService;")
        val onCreate = kbClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        if (onCreate != null) {
            onCreate.addInstructions(
                0,
                "invoke-static {}, $RUNTIME_CLASS->ensureResolved()V",
            )
        }

        // 3. Hook the layout chooser method (same structural shape as RestoreArabic123LegacyPatch).
        data class Chooser(val type: String, val signature: String, val unmodifiableIndex: Int)
        val choosers = mutableListOf<Chooser>()
        classDefForEach { cls ->
            cls.methods.filter {
                it.name == "a" &&
                    AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                    AccessFlags.FINAL.isSet(it.accessFlags) &&
                    it.returnType == "Ljava/util/List;" &&
                    it.parameterTypes.isEmpty() &&
                    it.implementation != null
            }.forEach { candidate ->
                val insns = candidate.implementation!!.instructions.toList()
                val unmodifiableIndex = insns.indexOfFirst {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "Ljava/util/Collections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;"
                }
                val hasSort = insns.any {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V"
                }
                val hasEnumField = insns.any {
                    ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type == enumType
                }
                if (unmodifiableIndex > 0 && hasSort && hasEnumField) {
                    choosers += Chooser(cls.type, candidate.toString(), unmodifiableIndex)
                }
            }
        }
        val chooser = choosers.singleOrNull()
            ?: throw PatchException("SwiftKey layout chooser was not unique (${choosers.size} found)")
        val chooserMethod = mutableClassDefBy(chooser.type).methods.single { it.toString() == chooser.signature }
        chooserMethod.addInstructions(
            chooser.unmodifiableIndex,
            "invoke-static {v0}, $RUNTIME_CLASS->appendCustomLayouts(Ljava/util/ArrayList;)V",
        )
    }
}
