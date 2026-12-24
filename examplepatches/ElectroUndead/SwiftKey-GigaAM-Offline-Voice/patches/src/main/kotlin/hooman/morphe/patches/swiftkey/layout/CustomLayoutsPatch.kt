package hooman.morphe.patches.swiftkey.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import org.w3c.dom.Element
import java.io.File
import java.util.zip.ZipInputStream

private const val RUNTIME_CLASS = "Lapp/morphe/extension/swiftkey/CustomLayoutsRuntime;"

private val CUSTOM_LAYOUT_TITLES = linkedMapOf(
    "custom_layout_ru_jazzuri" to "Jazzuri",
    "custom_layout_ru_chyk" to "Kureichyk (9 keys)",
    "custom_layout_ru_llerik" to "Llerik (8 keys, 4 rows)",
    "custom_layout_ru_4row" to "4-row (RU)",
    "custom_layout_ru_kirhe_ruen" to "Kirhe (RU+EN)",
    "custom_layout_ru_kirhe" to "Kirhe (RU)",
    "custom_layout_ru_srow" to "Symbols row (RU)",
    "custom_layout_ru_fullpc" to "PC layout (RU)",
    "custom_layout_ru_win_arr" to "Russian (arrows)",
    "custom_layout_ru_lim_arr" to "Russian compact (arrows)",
    "custom_layout_ru_kirhe_ruen_arr" to "Kirhe RU+EN (arrows)",
    "custom_layout_ru_kirhe_arr" to "Kirhe RU (arrows)",
    "custom_layout_ru_jazzuri_arr" to "Jazzuri (arrows)",
    "custom_layout_ru_chyk_arr" to "Kureichyk 9 keys (arrows)",
    "custom_layout_ru_llerik_arr" to "Llerik 8 keys (arrows)",
    "custom_layout_ru_4row_arr" to "4-row RU (arrows)",
    "custom_layout_ru_srow_arr" to "Symbols row RU (arrows)",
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
    description = "Adds 29 custom layouts from the Tanh / 4PDA mod (including Kirhe in five variants: RU, EN, RU+EN, EN+RU and arrow variants with < > next to the space bar).",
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
        val ruStrings = get("res/values-ru/strings.xml")
        if (ruStrings.exists()) {
            val ruTitles = linkedMapOf(
                "custom_layout_ru_jazzuri" to "Jazzuri",
                "custom_layout_ru_chyk" to "Курейчик (9 клавиш)",
                "custom_layout_ru_llerik" to "Llerik (8 клавиш, 4 ряда)",
                "custom_layout_ru_4row" to "4-рядная (RU)",
                "custom_layout_ru_kirhe_ruen" to "Kirhe (RU+EN)",
                "custom_layout_ru_kirhe" to "Kirhe (RU)",
                "custom_layout_ru_srow" to "Символьный ряд (RU)",
                "custom_layout_ru_fullpc" to "ПК-раскладка (RU)",
                "custom_layout_ru_win_arr" to "Русская (стрелки)",
                "custom_layout_ru_lim_arr" to "Русская компакт (стрелки)",
                "custom_layout_ru_kirhe_ruen_arr" to "Kirhe RU+EN (стрелки)",
                "custom_layout_ru_kirhe_arr" to "Kirhe RU (стрелки)",
                "custom_layout_ru_jazzuri_arr" to "Jazzuri (стрелки)",
                "custom_layout_ru_chyk_arr" to "Курейчик 9 кл. (стрелки)",
                "custom_layout_ru_llerik_arr" to "Llerik 8 кл. (стрелки)",
                "custom_layout_ru_4row_arr" to "4-рядная RU (стрелки)",
                "custom_layout_ru_srow_arr" to "Символьный ряд RU (стрелки)",
                "custom_layout_en_chyk" to "Курейчик (EN)",
                "custom_layout_en_llerik" to "Llerik (EN)",
                "custom_layout_en_kirhe_enru" to "Kirhe (EN+RU)",
                "custom_layout_en_kirhe" to "Kirhe (EN)",
                "custom_layout_en_srow" to "Символьный ряд (EN)",
                "custom_layout_en_fullpc" to "Полная ПК (EN)",
                "custom_layout_en_qwerty_arr" to "QWERTY (стрелки)",
                "custom_layout_en_kirhe_enru_arr" to "Kirhe EN+RU (стрелки)",
                "custom_layout_en_kirhe_arr" to "Kirhe EN (стрелки)",
                "custom_layout_en_chyk_arr" to "Курейчик EN (стрелки)",
                "custom_layout_en_llerik_arr" to "Llerik EN (стрелки)",
                "custom_layout_en_srow_arr" to "Символьный ряд EN (стрелки)",
            )
            document("res/values-ru/strings.xml").use { doc ->
                val root = doc.documentElement
                for ((name, value) in ruTitles) {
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
}

@Suppress("unused")
val customLayoutsPatch = bytecodePatch(
    name = "Custom layouts (Tanh / Kirhe / space arrows)",
    description = "Author: ElectroUndead · source: https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice\n\nAdds 29 custom layouts from the Tanh and 4PDA mod (17 Russian + 12 English: Kirhe RU, Kirhe (RU+EN), Kirhe EN, Kirhe (EN+RU) and variants with cursor arrows < > next to the space bar, Jazzuri, Kureichyk 9 keys, Llerik 8 keys, 4-row, symbols row, PC, as well as arrow versions, including stock Russian and QWERTY) as separate items in the SwiftKey layouts list, without replacing the stock ones.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(customLayoutsResourcesPatch, punctuationSpacingResourcesPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        mutableClassDefBy(RUNTIME_CLASS)
            .methods.singleOrNull { it.name == "isPatchEnabled" }
            ?.replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
            ?: throw PatchException("Could not find CustomLayoutsRuntime.isPatchEnabled()")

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

        // 4. Wire Kirhe "En" / "Ru" language toggle keys (keyType 0x09 / LayoutSwitchingKey)
        // to SwiftKey's native LANGUAGE_NEXT (-3) switch action, and scale down single-digit
        // labels (0-9) so top number rows look balanced next to letter rows.
        hookKirheLangSwitchAndDigitScale()

        // 5. Hook SwiftKey's raw layout stream wrapper (Lbd0/e;.<init>(I, Resources)V) so
        // user-imported layout JSON files from Mod settings override bundled resources at runtime.
        hookLayoutResourceLoader()

        // 6. Register SwiftKey's in-memory keyboard layout cache (Ll50/c; inside Lb1/a;)
        // and native layout reloader (Lob0/f0;->t()V) so Layout Studio can swap or apply
        // layouts instantly without restarting the process.
        hookLayoutCacheAndReloader()
    }
}

private fun app.morphe.patcher.patch.BytecodePatchContext.hookLayoutResourceLoader() {
    var targetClassType: String? = null
    var targetCtorSig: String? = null
    var intFieldRef: String? = null
    var longFieldRef: String? = null

    classDefForEach { cls ->
        if (targetClassType != null) return@classDefForEach
        if (!cls.interfaces.contains("Ljava/io/Closeable;")) return@classDefForEach
        val fields = cls.instanceFields.toList()
        if (fields.size != 3) return@classDefForEach
        val intF = fields.singleOrNull { it.type == "I" } ?: return@classDefForEach
        val longF = fields.singleOrNull { it.type == "J" } ?: return@classDefForEach
        if (fields.none { it.type == "Ljava/io/InputStream;" }) return@classDefForEach

        val ctor = cls.methods.singleOrNull { m ->
            m.name == "<init>" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/content/res/Resources;") &&
                m.implementation != null
        } ?: return@classDefForEach

        val insns = ctor.implementation!!.instructions.toList()
        val hasOpenFd = insns.any {
            (it as? ReferenceInstruction)?.reference?.toString() ==
                "Landroid/content/res/Resources;->openRawResourceFd(I)Landroid/content/res/AssetFileDescriptor;"
        }
        val hasOpenStream = insns.any {
            (it as? ReferenceInstruction)?.reference?.toString() ==
                "Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;"
        }
        if (hasOpenFd && hasOpenStream) {
            targetClassType = cls.type
            targetCtorSig = ctor.toString()
            intFieldRef = "${cls.type}->${intF.name}:I"
            longFieldRef = "${cls.type}->${longF.name}:J"
        }
    }

    val clsType = targetClassType
        ?: throw PatchException("Could not locate SwiftKey layout resource loader class")
    val ctor = mutableClassDefBy(clsType).methods.single { it.toString() == targetCtorSig }
    val insns = ctor.instructions.toList()

    val openIdx = insns.indexOfLast {
        (it as? ReferenceInstruction)?.reference?.toString() ==
            "Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;"
    }
    if (openIdx < 0) {
        throw PatchException("Could not find openRawResource call in $ctor")
    }
    val openInsn = insns[openIdx] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
    val resReg = openInsn.registerC
    val idReg = openInsn.registerD

    // Replace Resources.openRawResource(resId) with CustomLayoutsRuntime.openLayoutResource(res, resId)
    ctor.replaceInstruction(
        openIdx,
        "invoke-static {v$resReg, v$idReg}, $RUNTIME_CLASS->openLayoutResource(Landroid/content/res/Resources;I)Ljava/io/InputStream;",
    )

    // Before return-void, override the cache key field (long) if a user-imported layout is active,
    // so SwiftKey's layout caches immediately pick up newly imported or reset layouts.
    val updatedInsns = ctor.instructions.toList()
    val retIdx = updatedInsns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (retIdx < 0) {
        throw PatchException("Could not find return-void in $ctor")
    }
    ctor.addInstructions(
        retIdx,
        """
            iget v0, p0, $intFieldRef
            iget-wide v2, p0, $longFieldRef
            invoke-static {p2, v0, v2, v3}, $RUNTIME_CLASS->resolveLayoutCacheKey(Landroid/content/res/Resources;IJ)J
            move-result-wide v0
            iput-wide v0, p0, $longFieldRef
        """.trimIndent(),
    )
}

private fun app.morphe.patcher.patch.BytecodePatchContext.hookLayoutCacheAndReloader() {
    // 1. Find keyboard layout cache holder (Lb1/a;.<init>(Lob0/d1;)V in 9.13.21.4):
    //    unique class with a K(...) method that builds Lob0/w0; and calls LinkedHashMap.get().
    var cacheHolderType: String? = null
    var cacheFieldRef: String? = null
    var cacheCtorSig: String? = null
    var layoutBuilderParamType: String? = null

    classDefForEach { cls ->
        if (cacheHolderType != null) return@classDefForEach
        val fields = cls.instanceFields.toList()
        if (fields.size != 2 || fields.any { it.type != "Ljava/lang/Object;" }) return@classDefForEach
        val kMethod = cls.methods.firstOrNull { m ->
            m.parameterTypes.size >= 15 &&
                m.implementation?.instructions?.any { insn ->
                    (insn as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;") == true
                } == true &&
                m.implementation?.instructions?.any { insn ->
                    (insn as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("getLocaleForBehaviour") == true
                } == true
        } ?: return@classDefForEach

        val cacheCtor = cls.methods.firstOrNull { m ->
            m.name == "<init>" && m.parameterTypes.size == 1 &&
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.NEW_INSTANCE &&
                        (insn as? ReferenceInstruction)?.reference?.toString()?.let { ref ->
                            m.implementation!!.instructions.any { i2 ->
                                i2.opcode == Opcode.INVOKE_DIRECT &&
                                    (i2 as? ReferenceInstruction)?.reference?.toString()
                                        ?.startsWith("$ref-><init>(IIZ)V") == true
                            }
                        } == true
                } == true
        } ?: return@classDefForEach

        // Determine which Object field receives the cache instance (the second field put in cacheCtor).
        val putInsns = cacheCtor.implementation!!.instructions.filter { it.opcode == Opcode.IPUT_OBJECT }
        val cachePut = putInsns.lastOrNull() as? ReferenceInstruction ?: return@classDefForEach
        val fieldRef = (cachePut.reference as FieldReference)
        cacheHolderType = cls.type
        cacheFieldRef = "${cls.type}->${fieldRef.name}:${fieldRef.type}"
        cacheCtorSig = cacheCtor.toString()
        layoutBuilderParamType = cacheCtor.parameterTypes[0].toString()
        // suppress unused warning
        kMethod.name
    }

    if (cacheHolderType != null && cacheFieldRef != null && cacheCtorSig != null) {
        val ctor = mutableClassDefBy(cacheHolderType!!).methods.single { it.toString() == cacheCtorSig }
        val retIdx = ctor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (retIdx >= 0) {
            ctor.addInstructions(
                retIdx,
                """
                    iget-object v0, p0, $cacheFieldRef
                    invoke-static {v0}, $RUNTIME_CLASS->registerLayoutCache(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }
    }

    // 2. Find native layout reloader (Lob0/f0; in 9.13.21.4):
    //    class implementing onSharedPreferenceChanged with string "pref_last_cross_profile_synced_timestamp",
    //    exactly 1 instance field, and a zero-arg void method that triggers keyboard reload (h0.i + r1.w).
    var reloaderType: String? = null
    var reloaderCtorSig: String? = null
    var reloadMethodName: String? = null

    classDefForEach { cls ->
        if (reloaderType != null) return@classDefForEach
        if (cls.instanceFields.toList().size != 1) return@classDefForEach
        val hasPref = cls.methods.any { m ->
            m.name == "onSharedPreferenceChanged" &&
                m.implementation?.instructions?.any { insn ->
                    insn is ReferenceInstruction && insn.reference is StringReference &&
                        (insn.reference as StringReference).string == "pref_last_cross_profile_synced_timestamp"
                } == true
        }
        if (!hasPref) return@classDefForEach

        val ctor = cls.methods.firstOrNull { m ->
            m.name == "<init>" && m.parameterTypes.size == 1 && m.implementation != null
        } ?: return@classDefForEach

        val reloadM = cls.methods.firstOrNull { m ->
            m.parameterTypes.isEmpty() && m.returnType == "V" && m.name != "<init>" && m.name != "<clinit>" &&
                m.implementation?.instructions?.let { seq ->
                    val list = seq.toList()
                    list.size in 8..20 && list.any {
                        it.opcode == Opcode.NEW_INSTANCE
                    } && list.count {
                        it.opcode == Opcode.INVOKE_VIRTUAL
                    } >= 3
                } == true
        } ?: return@classDefForEach

        reloaderType = cls.type
        reloaderCtorSig = ctor.toString()
        reloadMethodName = reloadM.name
    }

    if (reloaderType != null && reloaderCtorSig != null && reloadMethodName != null) {
        val ctor = mutableClassDefBy(reloaderType!!).methods.single { it.toString() == reloaderCtorSig }
        val retIdx = ctor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (retIdx >= 0) {
            ctor.addInstructions(
                retIdx,
                """
                    const-string p1, "$reloadMethodName"
                    invoke-static {p0, p1}, $RUNTIME_CLASS->registerLayoutReloader(Ljava/lang/Object;Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
    }
    // Silence unused var
    layoutBuilderParamType?.length
}

private fun app.morphe.patcher.patch.BytecodePatchContext.hookKirheLangSwitchAndDigitScale() {
    // Locate the key-builder dispatcher (Lob0/d1;->a in 9.13.21.4): unique method with a
    // large packed-switch (>= 40 entries) plus strings "icon" and "unreachable".
    var case9Ref: MethodReference? = null
    var case12Ref: MethodReference? = null
    classDefForEach { cls ->
        if (case9Ref != null) return@classDefForEach
        for (m in cls.methods) {
            val impl = m.implementation ?: continue
            val insns = impl.instructions.toList()
            if (insns.size < 500) continue
            var hasIcon = false
            var hasUnreachable = false
            var switchIdx = -1
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode == Opcode.PACKED_SWITCH && switchIdx < 0) {
                    switchIdx = i
                } else if (insn is ReferenceInstruction && insn.reference is StringReference) {
                    val s = (insn.reference as StringReference).string
                    if (s == "icon") hasIcon = true
                    else if (s == "unreachable") hasUnreachable = true
                }
            }
            if (!hasIcon || !hasUnreachable || switchIdx < 0) continue

            val offs = IntArray(insns.size)
            var pos = 0
            for (i in insns.indices) {
                offs[i] = pos
                pos += insns[i].codeUnits
            }
            val swOff = offs[switchIdx]
            val payloadOff = swOff + (insns[switchIdx] as OffsetInstruction).codeOffset
            val payloadIdx = offs.indexOfFirst { it == payloadOff }
            if (payloadIdx < 0) continue
            val payload = insns[payloadIdx] as? SwitchPayload ?: continue
            if (payload.switchElements.size < 40) continue

            fun firstVirtualCall(caseKey: Int): MethodReference? {
                val el = payload.switchElements.firstOrNull { it.key == caseKey } ?: return null
                val targetOff = swOff + el.offset
                val targetIdx = offs.indexOfFirst { it == targetOff }
                if (targetIdx < 0) return null
                for (k in targetIdx until minOf(insns.size, targetIdx + 12)) {
                    val op = insns[k].opcode
                    if (op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE) {
                        val ref = (insns[k] as? ReferenceInstruction)?.reference as? MethodReference
                        if (ref != null && ref.parameterTypes.size == 2) return ref
                    }
                }
                return null
            }
            val c9 = firstVirtualCall(9)
            val c12 = firstVirtualCall(12)
            if (c9 != null && c12 != null && c9.definingClass == c12.definingClass) {
                case9Ref = c9
                case12Ref = c12
                break
            }
        }
    }

    val c9 = case9Ref ?: throw PatchException("Could not locate keyType 0x09 builder (case 9)")
    val c12 = case12Ref ?: throw PatchException("Could not locate keyType 0x0c builder (case 12)")

    val factoryClass = mutableClassDefBy(c9.definingClass)
    val case9Method = factoryClass.methods.single { it.toString() == c9.toString() }
    val case12Method = factoryClass.methods.single { it.toString() == c12.toString() }

    val c9Insns = case9Method.implementation!!.instructions.toList()
    val c12Insns = case12Method.implementation!!.instructions.toList()

    val w0Type = c9.parameterTypes[0].toString()
    val e1Type = c9.parameterTypes[1].toString()
    val v1Type = c9.returnType

    val p1Ctor = c9Insns.firstOrNull {
        it.opcode == Opcode.INVOKE_DIRECT &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                mr.name == "<init>" && mr.parameterTypes.size == 1
            } == true
    }?.let { (it as ReferenceInstruction).reference as MethodReference }
        ?: throw PatchException("Could not find p1 constructor in $c9")
    val p1Type = p1Ctor.definingClass

    val fieldD = c9Insns.firstOrNull {
        it.opcode == Opcode.IGET_OBJECT &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == factoryClass.type
    }?.let { (it as ReferenceInstruction).reference as FieldReference }
        ?: throw PatchException("Could not find d field in $c9")

    val styleDefault = c9Insns.firstOrNull { it.opcode == Opcode.SGET_OBJECT }
        ?.let { (it as ReferenceInstruction).reference as FieldReference }
        ?: throw PatchException("Could not find default style field in $c9")
    val styleType = styleDefault.type

    val styleField = c9Insns.firstOrNull {
        it.opcode == Opcode.IGET_OBJECT &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { fr ->
                fr.definingClass == e1Type && fr.type == styleType
            } == true
    }?.let { (it as ReferenceInstruction).reference as FieldReference }
        ?: throw PatchException("Could not find style field on $e1Type in $c9")

    val labelMethod = c9Insns.firstOrNull {
        (it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                mr.definingClass == factoryClass.type && mr.parameterTypes.size == 6
            } == true
    }?.let { (it as ReferenceInstruction).reference as MethodReference }
        ?: throw PatchException("Could not find label builder method in $c9")
    val labelType = labelMethod.returnType

    val a11yCtor = c9Insns.lastOrNull {
        it.opcode == Opcode.INVOKE_DIRECT &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                mr.name == "<init>" && mr.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;")
            } == true
    }?.let { (it as ReferenceInstruction).reference as MethodReference }
        ?: throw PatchException("Could not find accessibility description ctor in $c9")
    val a11yType = a11yCtor.definingClass

    val bottomLabelMethod = c9Insns.lastOrNull {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                mr.definingClass == e1Type && mr.parameterTypes.isEmpty() && mr.returnType == "Ljava/lang/String;"
            } == true
    }?.let { (it as ReferenceInstruction).reference as MethodReference }
        ?: throw PatchException("Could not find bottom label getter on $e1Type in $c9")

    val fieldK = c12Insns.firstOrNull {
        it.opcode == Opcode.IGET_OBJECT &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { fr ->
                fr.definingClass == factoryClass.type && fr.name != fieldD.name
            } == true
    }?.let { (it as ReferenceInstruction).reference as FieldReference }
        ?: throw PatchException("Could not find action builder field in $c12")

    val actionBuilderMethod = c12Insns.firstOrNull {
        it.opcode == Opcode.INVOKE_VIRTUAL &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                mr.definingClass == fieldK.type &&
                    mr.parameterTypes.map(CharSequence::toString) == listOf(p1Type, w0Type, "I", "Z")
            } == true
    }?.let { (it as ReferenceInstruction).reference as MethodReference }
        ?: throw PatchException("Could not find action builder method in $c12")

    val buildKeyMethod = c12Insns.firstOrNull {
        (it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                mr.definingClass == factoryClass.type && mr.returnType == v1Type && mr.parameterTypes.size == 6
            } == true
    }?.let { (it as ReferenceInstruction).reference as MethodReference }
        ?: throw PatchException("Could not find buildKey method in $c12")

    if (case9Method.implementation!!.registerCount < 14) {
        throw PatchException("Unexpected register count in $c9: ${case9Method.implementation!!.registerCount}")
    }

    val firstCase9Insn = c9Insns.first()
    case9Method.addInstructionsWithLabels(
        0,
        """
            invoke-virtual {p2}, $bottomLabelMethod
            move-result-object v0
            invoke-static {v0}, $RUNTIME_CLASS->isKirheLangSwitchLabel(Ljava/lang/String;)Z
            move-result v1
            if-eqz v1, :stock_lang_switch_key
            new-instance v2, $p1Type
            iget-object v1, p0, $fieldD
            invoke-direct {v2, v1}, $p1Ctor
            iget-object v3, p2, $styleField
            if-nez v3, :kirhe_has_style
            sget-object v3, $styleDefault
            :kirhe_has_style
            move-object v5, p0
            move-object v6, p2
            const/4 v7, 0x0
            const/4 v8, 0x0
            const/4 v9, 0x0
            const/16 v10, 0x18
            invoke-static/range {v5 .. v10}, $labelMethod
            move-result-object v4
            iget-object v5, p0, $fieldK
            const/4 v6, -0x3
            const/4 v7, 0x1
            invoke-virtual {v5, v2, p1, v6, v7}, $actionBuilderMethod
            move-result-object v5
            new-instance v6, $a11yType
            invoke-direct {v6, v0}, $a11yCtor
            move-object v0, p0
            move-object v1, p1
            invoke-virtual/range {v0 .. v6}, $buildKeyMethod
            move-result-object v0
            return-object v0
        """.trimIndent(),
        ExternalLabel("stock_lang_switch_key", firstCase9Insn),
    )

    // Hook labelMethod (Loc0/b1;->l) AFTER Ls70/x;->t(...) creates the grouped main label
    // so digits 0-9 stay inside the same Lsd0/h font-sizing group as "-".
    // Wrapping the resulting drawable with Lvc0/k;->g(scale, label) scales down only 0-9
    // without blowing up "-" to fill its key width.
    val lMethod = factoryClass.methods.single { it.toString() == labelMethod.toString() }
    val lInsns = lMethod.implementation!!.instructions.toList()
    val tCallIndices = lInsns.indices.filter { idx ->
        val ref = (lInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
        ref.parameterTypes.size == 6 &&
            ref.parameterTypes[0].toString() == "F" &&
            ref.parameterTypes[1].toString() == "Ljava/lang/String;" &&
            ref.parameterTypes[2].toString() == "Ljava/lang/String;" &&
            ref.parameterTypes[3].toString() == "Ljava/util/Locale;" &&
            ref.parameterTypes[5].toString() == "Z"
    }
    if (tCallIndices.isEmpty()) {
        throw PatchException("Could not find grouped label builder calls in $labelMethod")
    }
    val labelDrawableType = ((lInsns[tCallIndices.first()] as ReferenceInstruction).reference as MethodReference).returnType
    val scaleWrapMethod = lInsns.mapNotNull { insn ->
        if (insn.opcode != Opcode.INVOKE_STATIC) return@mapNotNull null
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
        if (ref.parameterTypes.size == 2 &&
            ref.parameterTypes[0].toString() == "F" &&
            ref.parameterTypes[1].toString() == labelDrawableType &&
            ref.returnType == labelDrawableType
        ) ref else null
    }.distinctBy { it.toString() }.singleOrNull()
        ?: throw PatchException("Could not find drawable scale wrapper in $labelMethod")

    // Collect insertion points in reverse order so earlier indices remain valid.
    val hooks = tCallIndices.map { tIdx ->
        val moveResIdx = tIdx + 1
        val moveRes = lInsns[moveResIdx] as? OneRegisterInstruction
            ?: throw PatchException("Expected move-result-object after $labelMethod[$tIdx]")
        var targetReg = moveRes.registerA
        var insertIdx = moveResIdx + 1
        val nextInsn = lInsns.getOrNull(insertIdx)
        if (nextInsn != null && (
                nextInsn.opcode == Opcode.MOVE_OBJECT ||
                    nextInsn.opcode == Opcode.MOVE_OBJECT_FROM16 ||
                    nextInsn.opcode == Opcode.MOVE_OBJECT_16
                )
        ) {
            val twoReg = nextInsn as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
            if (twoReg.registerB == targetReg) {
                targetReg = twoReg.registerA
                insertIdx += 1
            }
        }
        Triple(tIdx, insertIdx, targetReg)
    }.sortedByDescending { it.second }

    for ((tIdx, insertIdx, targetReg) in hooks) {
        val anchor = lMethod.implementation!!.instructions[insertIdx]
        val skipLabel = "skip_digit_scale_$tIdx"
        val targetRef = if (targetReg < 16) "v$targetReg" else "v$targetReg"
        lMethod.addInstructionsWithLabels(
            insertIdx,
            """
                move-object/from16 v7, p1
                invoke-virtual {v7}, $bottomLabelMethod
                move-result-object v7
                invoke-static {v7}, $RUNTIME_CLASS->digitScaleFactor(Ljava/lang/String;)F
                move-result v7
                const/high16 v8, 0x3f800000
                cmpl-float v8, v7, v8
                if-eqz v8, :$skipLabel
                move-object/from16 v8, $targetRef
                invoke-static {v7, v8}, $scaleWrapMethod
                move-result-object v8
                move-object/from16 $targetRef, v8
            """.trimIndent(),
            ExternalLabel(skipLabel, anchor),
        )
    }
}
