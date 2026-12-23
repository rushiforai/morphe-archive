package sofabaton.catalogues

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import com.android.tools.smali.dexlib2.immutable.ImmutableField

internal const val X = "Lwww/romateck/com/x/"
internal const val ADD = "${X}ui/activity/device/add/"
internal const val IR = "${ADD}ir/"
internal const val BT = "${ADD}bt/"
internal const val LEARN = "${ADD}learn/"
internal const val TEC = "${ADD}remotetec/"
internal const val EDIT = "${X}ui/activity/device/edit/key/"
internal const val ACTIVITY = "Landroid/app/Activity;"
internal const val CTX = "Landroid/content/Context;"
internal const val STRING = "Ljava/lang/String;"
internal const val OBJ = "Ljava/lang/Object;"
internal const val INIT = "initData(Landroid/os/Bundle;)V"
internal const val CLICK = "onClick(Landroid/view/View;)V"
internal const val BASE = "Lwww/thl/mvp/mvp/XActivity;"
internal const val CAT = "Lorg/local/x2/Catalogue;"
internal const val POLICY = "Lorg/local/x2/FeaturePolicy;"
internal const val REMOTE = "Lwww/thl/mvp/remotetec/RemoteTec;"
internal const val TEC_CB = "Lwww/thl/mvp/remotetec/TecCallback;"
internal const val KK = "Lcom/hzy/tvmao/KookongSDK;"
internal const val MATCH = "Lcom/hzy/tvmao/KKSingleMatchManager;"
internal const val RESULT = "Lcom/hzy/tvmao/interf/ISingleMatchResult;"
internal const val IDS = "$KK->getAllRemoteIds(II${STRING}Lcom/hzy/tvmao/interf/IRequestResult;)V"
internal const val KEY_SCREEN = "${IR}IrTestKeyActivity;"
internal const val TIP_SCREEN = "${IR}IrTestTipActivity;"
internal const val LOADING = "Lwww/thl/mvp/base/LoadingDialog;"
internal const val NAV = "Ls00;->OooO0OO($ACTIVITY)Ls00;"

internal fun <T> List<T>.unique(target: String): T = singleOrNull()
    ?: throw PatchException("Catalogues: $target expected 1, found $size")

internal fun method(owner: String, signature: String): MutableMethod =
    mutableClassDefBy(owner).methods.filter { it.toString() == "$owner->$signature" }
        .unique("$owner->$signature")

internal fun addField(owner: String, name: String, type: String, static: Boolean = false): String {
    val cls = mutableClassDefBy(owner)
    check(cls.fields.none { it.name == name }) { "Catalogues: $owner already defines $name" }
    val flags = AccessFlags.PUBLIC.value or if (static) AccessFlags.STATIC.value else 0
    val field = MutableField(ImmutableField(owner, name, type, flags, null, null, null))
    cls.fields.add(field)
    (if (static) cls.staticFields else cls.instanceFields).add(field)
    return "$owner->$name:$type"
}

internal val MutableMethod.code get() = implementation!!.instructions
internal val Instruction.ref get() = (this as? ReferenceInstruction)?.reference
internal val Instruction.a get() = (this as OneRegisterInstruction).registerA
internal val Instruction.b get() = (this as TwoRegisterInstruction).registerB
internal val Instruction.args get() = registersUsed

internal fun MutableMethod.sites(descriptor: String) = code.indices.filter {
    val reference = code[it].ref
    reference != null && reference !is StringReference && reference.toString() == descriptor
}

internal fun MutableMethod.site(descriptor: String) = sites(descriptor).unique("$this: $descriptor")

internal fun MutableMethod.destination(type: String) =
    code.indices.filter { code[it].opcode == Opcode.CONST_CLASS && code[it].ref?.toString() == type }
        .unique("$this: destination $type")

internal fun MutableMethod.literal(value: String) =
    code.indices.filter { (code[it].ref as? StringReference)?.string == value }.unique("$this: $value")

internal fun MutableMethod.previous(end: Int, descriptor: String) =
    sites(descriptor).lastOrNull { it < end } ?: throw PatchException("Catalogues: $this missing $descriptor before $end")

// Incoming conditional branches and packed-switch cases must land on the gate, not after it.
// Do not move labels created by the snippet itself (including the allowed fall-through).
internal fun MutableMethod.before(index: Int, smali: String) {
    val labels = code[index].location.labels.toList()
    addInstructions(index, smali)
    val first = code[index].location
    labels.forEach { label ->
        label.location.labels.remove(label)
        first.labels.add(label)
    }
}

internal fun MutableMethod.gate(index: Int, feature: String, context: String, active: Boolean = false) {
    val call = if (active) "$CAT->active($ACTIVITY$STRING)Z" else "$POLICY->allow($CTX$STRING)Z"
    before(index, """
        const-string t0, "$feature"
        invoke-static {$context, t0}, $call
        move-result t0
        if-nez t0, :allowed
        return-void
        :allowed
    """)
}

internal fun MutableMethod.active(feature: String) {
    val start = sites("$BASE->$INIT")
    val index = if (start.isEmpty()) 0 else start.unique("$this: superclass initData") + 1
    gate(index, feature, "p0", active = true)
}

internal fun MutableMethod.guardNavigation(destination: String, feature: String) {
    val target = destination(destination)
    val builder = previous(target, NAV)
    check(code[builder + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
        code[target + 1].ref?.toString() == "Ls00;->OooO0OO:Ljava/lang/Class;" &&
        code[target + 1].a == code[target].a && code[target + 1].b == code[builder + 1].a
    ) { "Catalogues: $this unexpected navigation to $destination" }
    gate(builder, feature, "v${code[builder].args.single()}")
}
