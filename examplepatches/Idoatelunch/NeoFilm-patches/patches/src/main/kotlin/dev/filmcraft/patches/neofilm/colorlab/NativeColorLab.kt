package dev.filmcraft.patches.neofilm.colorlab

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.filmcraft.patches.neofilm.preferences.CameraViewModelInitFingerprint

private const val FILM = "Lcom/zerodev/neofilm/data/film/"
private const val STOCK = "${FILM}FilmStockItem;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val CATALOG = "Ldev/filmcraft/extension/neofilm/ColorLabCatalog;"
private const val SELECTION = "Ldev/filmcraft/extension/neofilm/ColorLabSelection;"

private object DarkroomSelect : Fingerprint(
    isStatic = false, returnType = "V", parameters = listOf(STOCK),
    custom = { method, _ ->
        val refs = method.implementation?.instructions?.toList().orEmpty().filterIsInstance<ReferenceInstruction>()
            .map { it.reference.toString() }.toList()
        refs.any { "CropAspectRatio;" in it } && refs.any { "FilmFrameBorder;" in it }
    }
)

private fun MutableMethod.overrideLookup(helper: String, resultType: String) {
    val scratch = getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
    addInstructionsWithLabels(0, """
        invoke-static/range {p1 .. p1}, $CATALOG->$helper
        move-result-object v$scratch
        if-eqz v$scratch, :stock_lookup
        check-cast v$scratch, $resultType
        return-object v$scratch
    """, ExternalLabel("stock_lookup", getInstruction(0)))
}

private fun bindModel(selection: MutableMethod, label: String) {
    val model = mutableClassDefBy(selection.definingClass)
    val superType = model.superclass
    var sites = 0
    for (ctor in model.methods.filter { it.name == "<init>" }) {
        val code = ctor.implementation!!.instructions.toList()
        val index = code.indexOfFirst {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) &&
                ref?.name == "<init>" && ref.definingClass == superType
        }
        if (index < 0) continue
        val registers = ctor.getFreeRegisterProvider(index + 1, 2)
        val receiver = registers.getFreeRegister4Bit()
        val name = registers.getFreeRegister4Bit()
        ctor.addInstructions(index + 1, """
            move-object/from16 v$receiver, p0
            const-string v$name, "${selection.name}"
            invoke-static {v$receiver, v$name}, $SELECTION->bind$label(Ljava/lang/Object;Ljava/lang/String;)V
        """)
        sites++
    }
    if (sites == 0) throw PatchException("Missing $label view model constructor")
    selection.addInstructions(0,
        "invoke-static/range {p1 .. p1}, $SELECTION->${label.lowercase()}Selected(Ljava/lang/Object;)V")
}

internal fun installNativeColorLab() {
    installMood()
    val stockFile = mutableClassDefBy(STOCK).methods.single {
        it.name == "getLutFileName" && it.parameterTypes.isEmpty() && it.returnType == STRING
    }
    val fileReg = stockFile.getFreeRegisterProvider(0, 1).getFreeRegister4Bit()
    stockFile.addInstructionsWithLabels(0, """
        invoke-virtual/range {p0 .. p0}, $STOCK->getId()Ljava/lang/String;
        move-result-object v$fileReg
        invoke-static/range {v$fileReg .. v$fileReg}, $CATALOG->lut($STRING)$STRING
        move-result-object v$fileReg
        if-eqz v$fileReg, :native_file
        return-object v$fileReg
    """, ExternalLabel("native_file", stockFile.getInstruction(0)))
    val presets = mutableClassDefBy("${FILM}FilmPresets;")
    for (name in listOf("getALL_PRESETS", "getALL_PRESETS_WITH_ORIGINAL")) {
        val getter = presets.methods.single { it.name == name && it.returnType == LIST && it.parameterTypes.isEmpty() }
        val code = getter.implementation!!.instructions.toList()
        for (index in code.indices.reversed().filter { code[it].opcode == Opcode.RETURN_OBJECT }) {
            val reg = (code[index] as OneRegisterInstruction).registerA
            getter.addInstructionsAtControlFlowLabel(index, """
                invoke-static/range {v$reg .. v$reg}, $CATALOG->append($LIST)$LIST
                move-result-object v$reg
            """)
        }
    }
    presets.methods.single { it.name == "findPresetByIdOrName" && it.parameterTypes == listOf(STRING, LIST) }
        .overrideLookup("find($STRING)Ljava/lang/Object;", STOCK)
    mutableClassDefBy("${FILM}lut3d/Lut3DCatalog;").methods.single {
        it.name == "lutFileName" && it.parameterTypes == listOf(STRING) && it.returnType == STRING
    }.overrideLookup("lut($STRING)$STRING", STRING)
    for (method in listOf(
        dev.filmcraft.patches.neofilm.freeonly.FilmMoodFilterStocksFingerprint.method,
        dev.filmcraft.patches.neofilm.freeonly.FilmMoodAvailableMoodsFingerprint.method
    )) {
        // Replace p1 in place. Both mood methods receive the raw picker list here.
        method.addInstructions(0, """
            invoke-static/range {p1 .. p1}, $CATALOG->pickerStocks($LIST)$LIST
            move-result-object p1
        """)
    }
    val camera = mutableClassDefBy(CameraViewModelInitFingerprint.method.definingClass).methods.single {
        it.parameterTypes == listOf(STOCK) && it.returnType == "V"
    }
    bindModel(camera, "Camera")
    bindModel(DarkroomSelect.method, "Darkroom")
}

private const val MOOD = "${FILM}FilmMood;"

private object MoodChip : Fingerprint(
    isStatic = true, returnType = "V",
    filters = listOf(app.morphe.patcher.methodCall(definingClass = MOOD, name = "getLabelRes", returnType = "I"))
)

private fun installMood() {
    val enum = mutableClassDefBy(MOOD)
    enum.fields.add(MutableField(enum.fields.single { it.name == "RECIPES" }).apply { setName("FILMCRAFT") })
    val init = enum.methods.single { it.name == "<clinit>" }
    val initCode = init.implementation!!.instructions.toList()
    val store = initCode.indices.single {
        val ref = (initCode[it] as? ReferenceInstruction)?.reference as? FieldReference
        initCode[it].opcode == Opcode.SPUT_OBJECT && ref?.name == "\$VALUES" && ref.definingClass == MOOD
    }
    val valuesReg = (initCode[store] as OneRegisterInstruction).registerA
    val last = init.getFreeRegisterProvider(store + 1, 1, valuesReg).getFreeRegister4Bit()
    init.addInstructions(store + 1, """
        array-length v$last, v$valuesReg
        add-int/lit8 v$last, v$last, -1
        aget-object v$last, v$valuesReg, v$last
        sput-object v$last, $MOOD->FILMCRAFT:$MOOD
    """)
    val ctor = enum.methods.single { it.name == "<init>" && it.parameterTypes == listOf(STRING, "I", "I") }
    val values = enum.methods.single { it.name == "\$values" && it.returnType == "[$MOOD" }
    val code = values.implementation!!.instructions.toList()
    val ret = code.indices.single { code[it].opcode == Opcode.RETURN_OBJECT }
    val array = (code[ret] as OneRegisterInstruction).registerA
    val regs = values.getFreeRegisterProvider(ret, 4, array)
    val item = regs.getFreeRegister4Bit()
    val name = regs.getFreeRegister4Bit()
    val ordinal = regs.getFreeRegister4Bit()
    val label = regs.getFreeRegister4Bit()
    values.addInstructionsAtControlFlowLabel(ret, """
        new-instance v$item, $MOOD
        const-string v$name, "FILMCRAFT"
        array-length v$ordinal, v$array
        const/4 v$label, 0
        invoke-direct {v$item, v$name, v$ordinal, v$label}, $MOOD->${ctor.name}(Ljava/lang/String;II)V
        invoke-static {v$array, v$item}, $CATALOG->registerMood([Ljava/lang/Object;Ljava/lang/Object;)[Ljava/lang/Object;
        move-result-object v$array
        check-cast v$array, [$MOOD
    """)

    val mapping = mutableClassDefBy("${FILM}FilmMood\$Companion;").methods.single {
        it.name == "moodForStock" && it.parameterTypes == listOf(STOCK) && it.returnType == MOOD
    }
    mapping.overrideLookup("moodFor(Ljava/lang/Object;)Ljava/lang/Object;", MOOD)
    val available = dev.filmcraft.patches.neofilm.freeonly.FilmMoodAvailableMoodsFingerprint.method
    val insns = available.implementation!!.instructions.toList()
    for (idx in insns.indices.reversed().filter { insns[it].opcode == Opcode.RETURN_OBJECT }) {
        val r = (insns[idx] as OneRegisterInstruction).registerA
        available.addInstructionsAtControlFlowLabel(idx, """
            invoke-static/range {v$r .. v$r}, $CATALOG->availableMoods($LIST)$LIST
            move-result-object v$r
        """)
    }

    val chip = MoodChip.method
    val labelCall = MoodChip.instructionMatches.single().index
    val id = chip.getInstruction<OneRegisterInstruction>(labelCall + 1).registerA
    val resolve = chip.getInstruction<ReferenceInstruction>(labelCall + 2).reference as MethodReference
    val text = chip.getInstruction<OneRegisterInstruction>(labelCall + 3).registerA
    if (resolve.returnType != STRING || resolve.parameterTypes.size != 2 || resolve.parameterTypes[0] != "I" ||
        chip.getInstruction(labelCall + 1).opcode != Opcode.MOVE_RESULT ||
        chip.getInstruction(labelCall + 2).opcode !in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) ||
        chip.getInstruction(labelCall + 3).opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Unexpected film mood label lookup")
    }
    chip.addInstructionsWithLabels(labelCall + 2, """
        if-nez v$id, :native_label
        const-string v$text, "FilmCraft"
        goto :label_ready
    """, ExternalLabel("native_label", chip.getInstruction(labelCall + 2)),
        ExternalLabel("label_ready", chip.getInstruction(labelCall + 4)))
}
