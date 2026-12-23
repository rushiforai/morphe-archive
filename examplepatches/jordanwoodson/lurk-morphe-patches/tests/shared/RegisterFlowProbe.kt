package io.github.jordanwoodson.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels as morpheAddInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.jordanwoodson.patches.shared.compose.AppCode

/*
 * The register checks of RegisterFlow.kt on small methods, one per rule that a wrong answer would break: a patch
 * would then overwrite a value the app still uses. Run by tests/shared/test_register_flow.py.
 */

private val APP = AppCode(
    Compatibility(name = "Test", packageName = "app.test", apkFileType = ApkFileType.APK, appIconColor = 0, targets = listOf(AppTarget("1"))),
)

/** `static void m(Object, long)` with [locals] locals and [code]; its parameters are the registers after them. */
private fun method(locals: Int, code: String): MutableMethod = ImmutableMethod(
    "Lapp/Test;", "m",
    listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null), ImmutableMethodParameter("J", null, null)),
    "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
    MutableMethodImplementation(locals + 3).apply { addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID)) },
).toMutable().apply {
    morpheAddInstructionsWithLabels(0, code)
    implementation!!.removeInstruction(implementation!!.instructions.size - 1)
}

/** Adds a catch-all from instruction [from] up to [to] (not included) with its handler at [handler]. */
private fun MutableMethod.catching(from: Int, to: Int, handler: Int) = apply {
    val body = implementation!!
    body.addCatch(body.newLabelForIndex(from), body.newLabelForIndex(to), body.newLabelForIndex(handler))
}

private fun MutableMethod.indexOf(opcode: Opcode) = implementation!!.instructions.indexOfFirst { it.opcode == opcode }

private var checks = 0
private fun check(what: String, expected: Boolean, actual: () -> Boolean) {
    checks++
    val got = actual()
    if (got != expected) throw AssertionError("$what: expected $expected, got $got")
}
private fun refuses(what: String, block: () -> Unit) = check(what, true) {
    try { block(); false } catch (e: PatchException) { true }
}

fun main() {
    // A field read that ends the path by writing v0 can throw; its handler then returns the old v0.
    val handled = method(2, """
        iget-object v0, p0, Lapp/Test;->f:Ljava/lang/Object;
        return-void
        invoke-static { v0 }, Lapp/Test;->use(Ljava/lang/Object;)V
        return-void
    """)
    check("free without a handler", true) { handled.isFreeRegister(0, 0) }
    check("overwritten next without a handler", true) { handled.overwrittenNext(APP, 0) == 0 }
    handled.catching(0, 1, 2)
    check("a handler reads the old value", false) { handled.isFreeRegister(0, 0) }
    refuses("overwritten next with a handler that reads it") { handled.overwrittenNext(APP, 0) }
    // The same with a handler that doesn't read it.
    val harmless = method(2, "iget-object v0, p0, Lapp/Test;->f:Ljava/lang/Object;\nreturn-void\nconst/4 v0, 0x0\nreturn-void")
        .catching(0, 1, 2)
    check("a handler that writes it first", true) { harmless.isFreeRegister(0, 0) && harmless.overwrittenNext(APP, 0) == 0 }
    // const/4 can't throw, so a handler around it never runs for it.
    val constant = method(2, "const/4 v0, 0x0\nreturn-void\ninvoke-static { v0 }, Lapp/Test;->use(Ljava/lang/Object;)V\nreturn-void")
        .catching(0, 1, 2)
    check("an instruction that can't throw", true) { constant.isFreeRegister(0, 0) }

    // A switch case that lands between the write and the use.
    val switched = method(3, """
        packed-switch v1, :table
        const/4 v0, 0x1
        :case
        const/4 v2, 0x0
        invoke-static { v0 }, Lapp/Test;->use(I)V
        return-void
        nop
        :table
        .packed-switch 0x0
            :case
        .end packed-switch
    """)
    val use = switched.indexOf(Opcode.INVOKE_STATIC)
    refuses("a switch case jumps past the write") { switched.requireKept(APP, 1, use, 0, "value") }
    val straight = method(3, "const/4 v0, 0x1\nconst/4 v2, 0x0\ninvoke-static { v0 }, Lapp/Test;->use(I)V\nreturn-void")
    straight.requireKept(APP, 0, 2, 0, "value")
    refuses("overwritten in between") { straight.requireKept(APP, 0, 2, 2, "value") }

    // long-to-int v1, v0 reads v0 and v1; int-to-long v0, v2 writes both and reads neither.
    refuses("a conversion reads the high half it writes over") { method(3, "long-to-int v1, v0\nreturn-void").overwrittenNext(APP, 0) }
    refuses("a comparison reads the high half") { method(4, "cmp-long v1, v0, v2\nreturn-void").overwrittenNext(APP, 0) }
    refuses("the high half of the second source") { method(4, "add-long v3, v0, v2\nreturn-void").overwrittenNext(APP, 0) }
    check("a shift distance is one register", true) { method(5, "shl-long v3, v0, v2\nreturn-void").overwrittenNext(APP, 0) == 3 }
    check("int-to-long has a narrow source", true) { method(4, "int-to-long v1, v0\nreturn-void").overwrittenNext(APP, 0) == 1 }

    // Only instructions that really write a pair count as overwriting the second register.
    val dereference = { instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL
    }
    check("long-to-int doesn't write the next register", false) {
        method(4, "long-to-int v0, v2\ninvoke-virtual { v1 }, Ljava/lang/Object;->hashCode()I\nreturn-void").neverDereferenced(1, dereference)
    }
    check("const-wide does", true) {
        method(4, "const-wide/16 v0, 0x0\ninvoke-virtual { v1 }, Ljava/lang/Object;->hashCode()I\nreturn-void").neverDereferenced(1, dereference)
    }
    refuses("a register nothing sets") { method(2, "nop\ninvoke-static { v0 }, Lapp/Test;->use(I)V\nreturn-void").sourceOf(APP, 0, 1) }
    // A line the smali compiler rejects fails the patch with one line that names the method and quotes the smali.
    val high = "invoke-static { v17 }, Lapp/Test;->use(Ljava/lang/Object;)V"
    for ((what, insert) in listOf<Pair<String, (MutableMethod) -> Unit>>(
        "addInstruction" to { it.addInstruction(0, high) },
        "addInstructions" to { it.addInstructions(0, "nop\n$high") },
        "addInstructionsWithLabels" to { it.addInstructionsWithLabels(0, "if-eqz v16, :end\n$high\n:end\nnop") },
        "replaceInstruction" to { it.replaceInstruction(0, high) },
    )) check("$what with a register above v15", true) {
        val target = method(17, "nop\nreturn-void")
        val message = try { insert(target); "" } catch (e: PatchException) { e.message.orEmpty() }
        "Lapp/Test;->m" in message && high in message && "\n" !in message && target.implementation!!.instructions.size == 2
    }
    println("PASS: $checks register checks")
}
