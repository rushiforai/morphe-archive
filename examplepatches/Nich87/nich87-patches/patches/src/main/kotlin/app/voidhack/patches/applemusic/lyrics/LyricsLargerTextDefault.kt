package app.voidhack.patches.applemusic.lyrics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.voidhack.patches.applemusic.nowplaying.addHelper
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BAG_CONFIG = "Lcom/apple/android/music/storeapi/model/BagConfig;"
private const val DEFAULT_EDIT = "Lapp/voidhack/extension/applemusic/lyrics/LargerTextDefault;"

private object StoreLyricsDefaults : Fingerprint(
    parameters = listOf(BAG_CONFIG, "Lkotlin/coroutines/Continuation;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(definingClass = BAG_CONFIG, name = "getLyricsLargerTextDefaultSetting"),
        methodCall(name = "valueOf", parameters = listOf("Ljava/lang/String;")),
    ),
)

internal fun BytecodePatchContext.preserveLargerTextPreference() {
    val collector = StoreLyricsDefaults.method
    val valueOfIndex = StoreLyricsDefaults.instructionMatches.last().index
    val optionType = ((collector.instructions[valueOfIndex] as ReferenceInstruction).reference as MethodReference).returnType
    val (setterIndex, setterCall) = collector.instructions.withIndex().drop(valueOfIndex + 1).single { (_, insn) ->
        val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
        insn.opcode == Opcode.INVOKE_STATIC && call?.parameterTypes == listOf(optionType) && call.returnType == "V"
    }
    val optionRegister = (setterCall as FiveRegisterInstruction).registerC
    val setter = (setterCall as ReferenceInstruction).reference as MethodReference
    val setterBody = classDefBy(setter.definingClass).methods.single { it == setter }.implementation!!.instructions
    val cache = setterBody.filter { it.opcode == Opcode.SPUT_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }.single { it.type == optionType }
    val key = setterBody.filter { it.opcode == Opcode.SGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }.single { it.definingClass == setter.definingClass }
    val managerGetter = setterBody.filter { it.opcode == Opcode.INVOKE_STATIC }
        .map { (it as ReferenceInstruction).reference as MethodReference }.single { it.definingClass == setter.definingClass }
    val manager = classDefBy(managerGetter.returnType)
    val edit = manager.methods.single { it.name == "b" && it.parameterTypes.size == 1 && it.returnType == "V" }
    // Follow the non-null preference write to the native suspend lambda and its mutable map.
    val writeParameters = listOf(key.type, "Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;")
    val nativeLambda = manager.methods.filter { it.parameterTypes == writeParameters }
        .flatMap { it.implementation!!.instructions.mapNotNull { insn ->
            (insn as? ReferenceInstruction)?.reference as? MethodReference
        } }.single { it.name == "<init>" && it.parameterTypes == writeParameters }
    val lambda = classDefBy(nativeLambda.definingClass)
    val write = lambda.methods.single { it.name == "invokeSuspend" }.implementation!!.instructions.mapNotNull {
        (it as? ReferenceInstruction)?.reference as? MethodReference
    }.single { it.parameterTypes == listOf(key.type, "Ljava/lang/Object;") && it.returnType == "V" }
    val contains = classDefBy(write.definingClass).methods.single { it.parameterTypes == listOf(key.type) && it.returnType == "Z" }

    val callback = mutableClassDefBy(DEFAULT_EDIT)
    callback.interfaces.add(edit.parameterTypes.single().toString())
    val suspendLambda = checkNotNull(lambda.superclass)
    callback.setSuperClass(suspendLambda)
    val constructor = callback.methods.single { it.name == "<init>" }
    val superCall = constructor.instructions.indexOfFirst {
        (it as? ReferenceInstruction)?.reference.toString() == "Ljava/lang/Object;-><init>()V"
    }
    check(superCall >= 0 && checkNotNull(constructor.implementation).registerCount > 2)
    constructor.replaceInstruction(superCall, "invoke-direct {p0, v0}, $suspendLambda-><init>(I)V")
    constructor.addInstruction(superCall, "const/4 v0, 0x2")
    callback.addHelper(
        name = "invoke",
        parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
        returnType = "Ljava/lang/Object;",
        registers = 4,
        accessFlags = AccessFlags.PUBLIC.value,
        body = """
            check-cast p1, ${write.definingClass}
            sget-object p2, $key
            invoke-virtual {p1, p2}, $contains
            move-result v0
            if-nez v0, :done
            iget-object v0, p0, $DEFAULT_EDIT->ordinal:Ljava/lang/Integer;
            invoke-virtual {p1, p2, v0}, $write
            iget-object v0, p0, $DEFAULT_EDIT->option:Ljava/lang/Enum;
            check-cast v0, $optionType
            sput-object v0, $cache
            :done
            sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
            return-object v0
        """,
    )
    val schedule = callback.addHelper(
        name = "applyIfMissing",
        parameters = listOf("Ljava/lang/Enum;"),
        returnType = "V",
        registers = 2,
        accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        body = """
            new-instance v0, $DEFAULT_EDIT
            invoke-direct {v0, p0}, $DEFAULT_EDIT-><init>(Ljava/lang/Enum;)V
            invoke-static {}, $managerGetter
            move-result-object p0
            invoke-virtual {p0, v0}, $edit
            return-void
        """,
    )
    collector.replaceInstruction(setterIndex, "invoke-static {v$optionRegister}, $schedule")
}
