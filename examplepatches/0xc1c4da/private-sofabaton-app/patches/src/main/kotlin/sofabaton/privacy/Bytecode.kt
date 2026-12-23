package sofabaton.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*

internal const val APP = "Lwww/romateck/com/"
internal const val X = "${APP}x/"
internal const val UI = "${X}ui/activity/"
internal const val U1 = "${APP}u1/"
internal const val VIEW = "(Landroid/view/View;)V"
internal const val CLICK = "onClick$VIEW"
internal const val BIND = "bindUI$VIEW"
internal const val INIT = "initData(Landroid/os/Bundle;)V"
internal const val RESPONSE = "(Lcom/lzy/okgo/model/Response;)V"
internal const val STRING = "Ljava/lang/String;"
internal const val URLS = "Lwww/thl/mvp/base/Urls;"
internal const val EXECUTE = "Lcom/lzy/okgo/request/base/Request;->execute(Lcom/lzy/okgo/callback/Callback;)V"
private const val OKGO = "Lcom/lzy/okgo/OkGo;"
private const val POST = "$OKGO->post($STRING)Lcom/lzy/okgo/request/PostRequest;"

internal fun <T> List<T>.unique(target: String): T =
    singleOrNull() ?: throw PatchException("Privacy: $target expected 1 match, found $size")

internal val Instruction.ref get() = (this as? ReferenceInstruction)?.reference
internal val Instruction.call get() = (ref as? MethodReference)?.toString()
internal val Instruction.field get() = (ref as? FieldReference)?.toString()
internal val Instruction.type get() = (ref as? TypeReference)?.type
internal val Instruction.string get() = (ref as? StringReference)?.string
internal val Instruction.a get() = (this as OneRegisterInstruction).registerA

internal fun method(owner: String, signature: String): MutableMethod {
    val target = "$owner->$signature"
    return mutableClassDefBy(owner).methods.filter { it.toString() == target }.unique(target)
}

internal fun edit(owner: String, signature: String, changes: Body.() -> Unit) {
    Body(method(owner, signature)).apply(changes).commit()
}

/**
 * Plan a method against one snapshot. Apply in reverse so the dex builder can carry labels
 * (including switch entries) forward to the surviving join, without stale numeric offsets.
 */
internal class Body(private val method: MutableMethod) {
    private val impl = checkNotNull(method.implementation) { "Privacy: missing code in $method" }
    val code = impl.instructions.toList()
    val all = code.indices
    val receiver get() = impl.registerCount - method.numberOfParameterRegisters
    private val changes = mutableMapOf<Int, BuilderInstruction?>()

    fun expect(condition: Boolean, detail: String) {
        if (!condition) throw PatchException("Privacy: $method: $detail")
    }

    fun one(label: String, range: IntRange = all, predicate: (Instruction) -> Boolean): Int =
        range.filter { predicate(code[it]) }.unique("$method: $label")

    fun invoke(target: String, range: IntRange = all) = one(target, range) { it.call == target }
    fun id(name: String, range: IntRange = all) = resource("id", name, range)
    fun resource(kind: String, name: String, range: IntRange = all) =
        one("$kind/$name", range) { it.opcode == Opcode.SGET && it.field == "${X}R\$$kind;->$name:I" }

    fun branch(index: Int): Int = (code[index] as? BuilderOffsetInstruction)?.target?.location?.index
        ?: throw PatchException("Privacy: $method: missing branch at $index")

    /** Include the default arm. Shared switch targets are kept as one boundary. */
    fun arm(anchor: Int): IntRange {
        val switch = one("packed switch") { it.opcode == Opcode.PACKED_SWITCH }
        val payload = code[branch(switch)] as BuilderSwitchPayload
        val starts = payload.switchElements.map { it.target.location.index } + (switch + 1)
        val start = starts.filter { it <= anchor }.maxOrNull()
            ?: throw PatchException("Privacy: $method: anchor outside switch")
        expect(starts.count { it == start } == 1, "shared switch case at $start")
        val end = starts.filter { it > anchor }.minOrNull() ?: branch(switch)
        return start until end
    }

    /** Only accept a typed URL load actually feeding this OkGo builder, up to its own dispatch. */
    fun request(name: String, range: IntRange = all): IntRange {
        val start = one("Urls.$name", range) {
            it.opcode == Opcode.SGET_OBJECT && it.field == "$URLS->$name:$STRING"
        }
        expect(start + 2 in range, "$name has no builder")
        val post = code[start + 1]
        expect(post.call == POST && post is FiveRegisterInstruction && post.registerC == code[start].a &&
            code[start + 2].opcode == Opcode.MOVE_RESULT_OBJECT, "$name does not feed post")
        val chain = (start + 2..range.last).takeWhile { (code[it].ref as? MethodReference)?.definingClass != OKGO }
        val end = chain.filter { code[it].call == EXECUTE }.unique("$method: $name execute")
        var receiver = code[start + 2].a
        for (index in start + 3..end) {
            val op = code[index]
            val target = op.ref as? MethodReference ?: continue
            if (target.definingClass != "Lcom/lzy/okgo/request/base/Request;") continue
            expect(op is FiveRegisterInstruction && op.registerC == receiver, "unrelated $name request at $index")
            if (index != end) {
                expect(target.name in listOf("params", "tag", "retryCount") && code[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT,
                    "unexpected $name builder operation at $index")
                receiver = code[index + 1].a
            }
        }
        return start..end
    }

    fun replace(index: Int, replacement: BuilderInstruction) {
        expect(index !in changes, "overlapping edits at $index")
        changes[index] = replacement
    }

    fun remove(range: IntRange, keep: Set<Int> = emptySet()) {
        expect(!range.isEmpty() && range.first in all && range.last in all, "invalid block $range")
        expect(code.getOrNull(range.last + 1)?.opcode !in setOf(
            Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE
        ), "split invoke/result at $range")
        // A branch to the first instruction is intentional; never silently merge a sibling case.
        for ((index, op) in code.withIndex()) {
            if (index in range) continue
            if (op is BuilderOffsetInstruction) {
                val target = branch(index)
                expect(target !in range || target == range.first, "external branch into $range at $target")
            }
            if (op is BuilderSwitchPayload) {
                for (entry in op.switchElements) {
                    val target = entry.target.location.index
                    expect(target !in range || target == range.first, "shared switch entry inside $range")
                }
            }
        }
        for (index in range) {
            if (index in keep) continue
            expect(index !in changes && code[index].opcode != Opcode.MOVE_EXCEPTION, "unsafe edit at $index")
            changes[index] = null
        }
    }

    /** Whole-method replacement is reserved for single-purpose callbacks and dead screens. */
    fun inert() {
        expect(method.returnType == "V" && impl.tryBlocks.isEmpty(), "unexpected callback shape")
        replace(0, BuilderInstruction10x(Opcode.RETURN_VOID))
        if (code.size > 1) for (index in 1..all.last) changes[index] = null
    }

    fun commit() {
        for (index in changes.keys.sortedDescending()) {
            val replacement = changes[index]
            if (replacement == null) impl.removeInstruction(index) else impl.replaceInstruction(index, replacement)
        }
    }
}
