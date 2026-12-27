package io.github.ayushtnm.microg.login

import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.ayushtnm.microg.dex.CodeObservation
import io.github.ayushtnm.microg.dex.addStatic
import io.github.ayushtnm.microg.dex.assemble
import io.github.ayushtnm.microg.dex.instructions
import io.github.ayushtnm.microg.dex.invoke
import io.github.ayushtnm.microg.dex.method
import io.github.ayushtnm.microg.dex.observeCode
import io.github.ayushtnm.microg.dex.text

internal const val ASK = "askDarkPage"
private const val TEXT = "Ljava/lang/String;"

/** Asks Google for its own dark page, for phones on which darkening the light one doesn't work well. */
internal fun askGoogle() = askPlan(observeCode())()

/** Tells Google that the sign-in screen is dark. */
internal fun askPlan(view: CodeObservation): () -> Unit {
    // The companion already compared the whole method with the official one.
    val prepare = (instructions(view.method(LOGIN, CREATE)!!)[17] as ReferenceInstruction).reference as MethodReference
    require(prepare.definingClass == LOGIN && prepare.name == PREPARE.substringBefore('(')) { "Unexpected browser name" }
    require(view.classDef(LOGIN)!!.methods.none { it.name == ASK })
    return {
        // Right after microG set its own browser name (settings v1, context v4).
        method(LOGIN, CREATE).implementation!!
            .addInstruction(18, invoke(Opcode.INVOKE_STATIC, LOGIN, ASK, listOf(CONTEXT, SETTINGS), "V", 4, 1))
        mutableClassDefBy(LOGIN).addStatic(ASK, listOf(CONTEXT, SETTINGS), "V", askDarkPage())
    }
}

/**
 * (context v3, settings v4): in dark mode the browser name says so, in the form Google's own sign-in uses. Google decides
 * whether it sends a dark page.
 */
private fun askDarkPage() = assemble(5) {
    night(0, 3).forEach { +it }
    jump("end") { BuilderInstruction21t(Opcode.IF_EQZ, 0, it) }
    +sdk(0)
    +invoke(Opcode.INVOKE_VIRTUAL, SETTINGS, "getUserAgentString", listOf(), TEXT, 4)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +text(2, " OcIdWebView ({\"os\":\"Android\",\"osVersion\":")
    +concat(1, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +invoke(Opcode.INVOKE_STATIC, TEXT, "valueOf", listOf("I"), TEXT, 0)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2)
    +concat(1, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +text(2, ",\"app\":\"com.google.android.gms\",\"callingAppId\":\"\",\"isDarkTheme\":true})")
    +concat(1, 2)
    +BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1)
    +invoke(Opcode.INVOKE_VIRTUAL, SETTINGS, "setUserAgentString", listOf(TEXT), "V", 4, 1)
    label("end")
    +BuilderInstruction10x(Opcode.RETURN_VOID)
}

private fun concat(
    a: Int,
    b: Int,
) = invoke(Opcode.INVOKE_VIRTUAL, TEXT, "concat", listOf(TEXT), TEXT, a, b)
