package sofabaton.updates

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val X = "Lwww/romateck/com/x"
internal const val ACTIVITY = "$X/ui/activity"
internal const val SETTINGS = "$ACTIVITY/x2setting"
internal const val X2 = "$SETTINGS/X2SettingActivity;"
internal const val HUB = "$ACTIVITY/FirmwaresActivity;"
internal const val REMOTE = "$SETTINGS/remote/RemoteFirmwaresActivity;"
internal const val REPEATER = "$SETTINGS/repeater/RepeaterFirmwaresActivity;"
internal const val WALL = "$SETTINGS/wb/WbFirmwaresActivity;"
internal const val BEAN = "$X/bean/HubBean;"
internal const val FIRMWARE = "$X/bean/UpdataFirmare;"
internal const val ADAPTER = "$X/ui/adapter/FirmwareAdapter;"
internal const val ID = "$X/R\$id;"
internal const val VIEW = "Landroid/view/View;"
internal const val LISTENER = "Landroid/view/View\$OnClickListener;"
internal const val CLICK = "onClick($VIEW)V"
internal const val GET_ID = "$VIEW->getId()I"
internal const val SET_CLICK = "$VIEW->setOnClickListener($LISTENER)V"
internal const val URLS = "Lwww/thl/mvp/base/Urls;"
internal const val REQUEST = "Lcom/lzy/okgo/request/base/Request;"
internal const val EXECUTE = "$REQUEST->execute(Lcom/lzy/okgo/callback/Callback;)V"
internal const val RESPONSE = "(Lcom/lzy/okgo/model/Response;)V"

internal data class Screen(val owner: String, val result: String, val selection: String)

internal val screens = listOf(
    Screen(HUB, "Lbe;", "Lu2;"),
    Screen(REMOTE, "Loz;", "Lso;"),
    Screen(REPEATER, "Ltz;", "Lso;"),
    Screen(WALL, "Lij0;", "Li20;"),
)

internal fun <T> List<T>.one(target: String): T =
    singleOrNull() ?: throw PatchException("Updates: $target: expected one match, found $size")

internal fun method(owner: String, signature: String): MutableMethod =
    mutableClassDefBy(owner).methods.filter {
        it.name + it.parameterTypes.joinToString("", "(", ")") + it.returnType == signature
    }.one("$owner->$signature")

internal fun MutableMethod.anchor(condition: Boolean, expected: String) {
    if (!condition) throw PatchException("Updates: $this: expected $expected")
}

internal fun MutableMethod.field(op: Opcode, descriptor: String) = instructions.indices.filter {
    instructions[it].opcode == op && instructions[it].getReference<FieldReference>()?.toString() == descriptor
}.one("$this $op $descriptor")

internal fun MutableMethod.type(op: Opcode, descriptor: String) = instructions.indices.filter {
    instructions[it].opcode == op && instructions[it].getReference<TypeReference>()?.type == descriptor
}.one("$this $op $descriptor")

internal fun MutableMethod.call(op: Opcode, descriptor: String, scope: IntRange = instructions.indices) =
    scope.filter {
        instructions[it].opcode == op && instructions[it].getReference<MethodReference>()?.toString() == descriptor
    }.one("$this $op $descriptor")

internal fun MutableMethod.reg(index: Int) = (instructions.getOrNull(index) as? OneRegisterInstruction)?.registerA
    ?: throw PatchException("Updates: $this: missing register at instruction $index")

internal fun MutableMethod.target(index: Int) = (instructions[index] as BuilderOffsetInstruction).target.location.index

/** Return only the equality arm. In particular, the next settings row is never part of the edit. */
internal fun MutableMethod.clickArm(id: String): IntRange {
    val getId = call(Opcode.INVOKE_VIRTUAL, GET_ID)
    val load = field(Opcode.SGET, "$ID->$id:I")
    anchor(getId < load && instructions[getId + 1].opcode == Opcode.MOVE_RESULT, "getId result before $id")
    val branch = (load + 1 until instructions.size).firstOrNull {
        instructions[it].opcode !in setOf(Opcode.CONST_4, Opcode.CONST_16)
    } ?: throw PatchException("Updates: $this: missing comparison for $id")
    val comparison = instructions[branch] as? TwoRegisterInstruction
    anchor(
        instructions[branch].opcode == Opcode.IF_NE && comparison?.registerA == reg(getId + 1) &&
            comparison.registerB == reg(load) && target(branch) > branch + 1 &&
            (load + 1 until branch).none { reg(it) == comparison.registerA || reg(it) == comparison.registerB },
        "if-ne comparing getId and $id",
    )
    return branch + 1 until target(branch)
}

/** Require the endpoint, request builder and actual callback dispatch, not just the URL field. */
internal fun MutableMethod.post(endpoint: String, callback: String, scope: IntRange = instructions.indices): Int {
    val url = field(Opcode.SGET_OBJECT, "$URLS->$endpoint:Ljava/lang/String;")
    val post = call(Opcode.INVOKE_STATIC,
        "Lcom/lzy/okgo/OkGo;->post(Ljava/lang/String;)Lcom/lzy/okgo/request/PostRequest;", scope)
    val execute = call(Opcode.INVOKE_VIRTUAL, EXECUTE, scope)
    val alloc = type(Opcode.NEW_INSTANCE, callback)
    anchor(
        url in scope && url + 1 == post && reg(url) == (instructions[post] as FiveRegisterInstruction).registerC &&
            instructions[post + 1].opcode == Opcode.MOVE_RESULT_OBJECT && post < alloc && alloc < execute &&
            instructions[execute - 1].opcode == Opcode.INVOKE_DIRECT &&
            (instructions[execute - 1] as FiveRegisterInstruction).registerC == reg(alloc) &&
            (instructions[execute] as FiveRegisterInstruction).registerD == reg(alloc) &&
            instructions[execute - 1].getReference<MethodReference>()?.let {
                it.definingClass == callback && it.name == "<init>"
            } == true,
        "$endpoint → post → $callback → execute",
    )
    // Each fluent call can move its result to a different local, even a reused parameter.
    var request = reg(post + 1)
    for (i in post + 2 until execute) {
        val instruction = instructions[i]
        val ref = instruction.getReference<MethodReference>()
        if (ref?.definingClass == REQUEST && ref.returnType == REQUEST) {
            anchor(instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                (instruction as FiveRegisterInstruction).registerC == request &&
                instructions[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT, "$endpoint request builder chain")
            request = reg(i + 1)
        }
    }
    anchor((instructions[execute] as FiveRegisterInstruction).registerC == request, "$endpoint request receiver")
    return execute
}
