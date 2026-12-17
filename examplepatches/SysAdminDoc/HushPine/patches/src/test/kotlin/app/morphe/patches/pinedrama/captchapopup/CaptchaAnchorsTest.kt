/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.captchapopup

import app.morphe.Fixtures
import app.morphe.patcher.Fingerprint
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.ReferenceType
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.DexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MultiDexContainer
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Holds every anchor of Hide CAPTCHA popups, Hide the risk control CAPTCHA and the request
 * recorder they share to each declared PineDrama build (48.2.4): one method per fingerprint,
 * room for the scratch registers each hook writes, and every member the hooks call or the gate
 * reads by name present on the class the hook will hand it.
 */
class CaptchaAnchorsTest {
    private var container: MultiDexContainer<out DexFile>? = null
    private val resolved = HashMap<String, ClassDef?>()

    private fun onEachDeclared(check: () -> Unit) = Fixtures.forEachDeclared { apk ->
        container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        resolved.clear()
        try {
            check()
        } finally {
            container = null
            resolved.clear()
        }
    }

    // Streaming passes: holding every class of the APK at once runs the heap out.
    private fun classes(): Sequence<ClassDef> = checkNotNull(container).let { dex ->
        dex.dexEntryNames.asSequence().flatMap { dex.getEntry(it)!!.dexFile.classes.asSequence() }
    }

    private fun resolve(type: String): ClassDef? =
        resolved.getOrPut(type) { classes().firstOrNull { it.type == type } }

    private fun Method.locals(): Int {
        val ins = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2L else 1L }.toInt() +
            if (accessFlags and AccessFlags.STATIC.value == 0) 1 else 0
        return implementation!!.registerCount - ins
    }

    private fun Method.calls(): List<MethodReference> = implementation!!.instructions
        .filter { it.opcode.referenceType == ReferenceType.METHOD }
        .map { (it as ReferenceInstruction).reference as MethodReference }

    private fun Method.strings(): List<String> = implementation?.instructions?.toList().orEmpty()
        .filter { it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO }
        .map { ((it as ReferenceInstruction).reference as StringReference).string }

    private data class Taken(val method: Method, val owner: ClassDef)

    private fun takeEach(anchors: List<Fingerprint>): Map<Fingerprint, List<Taken>> {
        val taken = anchors.associateWith { mutableListOf<Taken>() }
        classes().forEach { classDef ->
            classDef.methods.forEach { method ->
                anchors.forEach { anchor -> if (anchor.takes(method, classDef)) taken.getValue(anchor) += Taken(method, classDef) }
            }
        }
        return taken
    }

    @Test
    fun `each declared build has one method for every CAPTCHA anchor, with room for its hook`() {
        onEachDeclared {
            val anchors = hideCaptchaPopupsAnchors + RiskControlServiceExecuteFingerprint
            val taken = takeEach(anchors)
            for ((anchor, methods) in taken) {
                assertEquals(
                    "${anchor.javaClass.simpleName}: ${methods.map { "${it.method.definingClass}->${it.method.name}" }}",
                    1,
                    methods.size,
                )
            }
            // The scratch registers each hook writes, which must not be parameters.
            val room = mapOf(
                hideCaptchaPopupsAnchors[0] to 1,
                hideCaptchaPopupsAnchors[1] to 1,
                hideCaptchaPopupsAnchors[2] to 2,
                hideCaptchaPopupsAnchors[3] to 2,
                RiskControlServiceExecuteFingerprint to 3,
            )
            for ((anchor, wanted) in room) {
                val method = taken.getValue(anchor).single().method
                assertTrue(
                    "${anchor.javaClass.simpleName}: ${method.locals()} locals, the hook writes $wanted",
                    method.locals() >= wanted,
                )
            }
        }
    }

    /**
     * Both SEC entry points hand their callback the same dismiss: `LIZJ()V` on the class the
     * fingerprint's third parameter names, the notice the puzzle's own event handler sends when
     * the puzzle page fails to load ("load_webview" with a non-zero result).
     */
    @Test
    fun `the SEC callback declares the dismiss the puzzle sends when it can't load`() {
        onEachDeclared {
            val taken = takeEach(hideCaptchaPopupsAnchors.take(2))
            val callbacks = taken.values.map { it.single().method.parameterTypes[2].toString() }.toSet()
            assertEquals("both SEC entry points take one callback type: $callbacks", 1, callbacks.size)
            val callback = callbacks.single()

            assertEquals(
                // A plain class on 48.2.4, so a virtual call.
                "invoke-virtual/range {p3 .. p3}, $callback->$SEC_DISMISS()V",
                captchaDismissCall(callback, SEC_DISMISS, ::resolve),
            )

            val senders = classes().flatMap { it.methods.asSequence() }
                .filter { it.implementation != null }
                .filter { method -> method.calls().any { it.definingClass == callback && it.name == SEC_DISMISS && it.parameterTypes.isEmpty() } }
                .toList()
            assertEquals("senders of $callback->$SEC_DISMISS: ${senders.map { it.definingClass }}", 1, senders.size)
            assertTrue(
                "${senders.single().definingClass}->${senders.single().name} doesn't read load_webview",
                "load_webview" in senders.single().strings(),
            )
        }
    }

    /**
     * The oecverify request both oecverify hooks hand the gate is one type, and it has the
     * `LJIIJ()` String CaptchaGate reads as the check's name: the value the SDK's own event
     * logger files under "mode".
     */
    @Test
    fun `the oecverify request has the name CaptchaGate reads off it`() {
        onEachDeclared {
            val taken = takeEach(hideCaptchaPopupsAnchors.drop(2))
            val requests = setOf(
                taken.getValue(hideCaptchaPopupsAnchors[2]).single().method.parameterTypes[0].toString(),
                taken.getValue(hideCaptchaPopupsAnchors[3]).single().method.parameterTypes[1].toString(),
            )
            assertEquals("the two oecverify hooks take one request type: $requests", 1, requests.size)
            val request = requests.single()
            val owner = checkNotNull(resolve(request)) { "$request is not in this build" }
            assertTrue(
                "$request has no public LJIIJ()Ljava/lang/String;",
                owner.hasInstanceMethodInHierarchy(::resolve, "LJIIJ", "Ljava/lang/String;", emptyList()),
            )

            val filedAsMode = classes().flatMap { it.methods.asSequence() }
                .filter { it.implementation != null }
                .any { method ->
                    val instructions = method.implementation!!.instructions.toList()
                    instructions.zipWithNext().any { (load, call) ->
                        load.opcode == Opcode.CONST_STRING &&
                            ((load as ReferenceInstruction).reference as StringReference).string == "mode" &&
                            call.opcode.referenceType == ReferenceType.METHOD &&
                            ((call as ReferenceInstruction).reference as MethodReference).let {
                                it.definingClass == request && it.name == "LJIIJ"
                            }
                    }
                }
            assertTrue("nothing files $request->LJIIJ() under \"mode\"", filedAsMode)
        }
    }

    @Test
    fun `the risk control service's request and callback carry what the hook calls`() {
        onEachDeclared {
            val execute = takeEach(listOf(RiskControlServiceExecuteFingerprint)).values.single().single().method
            val request = execute.parameterTypes[0].toString()
            val callback = execute.parameterTypes[1].toString()
            // Throws with the missing member's name when one is gone.
            requireRiskControlMembers(request, callback, ::resolve)
            // The method the hook refuses with is the one execute itself refuses with when a
            // dialog is already up, so a rename can't point the hook at onSuccess's neighbor.
            val failName = checkNotNull(checkNotNull(resolve(callback)).riskControlFailName(::resolve))
            val refusals = execute.implementation!!.instructions.mapNotNull {
                (it as? ReferenceInstruction)?.reference as? MethodReference
            }.filter { ref ->
                ref.definingClass == callback && ref.name == failName &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("I")
            }
            assertTrue("execute never calls $callback->$failName(I)V", refusals.isNotEmpty())
            val requestClass = checkNotNull(resolve(request))
            assertEquals(
                "$request is called with invoke-virtual",
                "invoke-virtual",
                requestClass.instanceInvokeKind(),
            )
        }
    }

    @Test
    fun `the request recorder's lancet reads the original request`() {
        onEachDeclared {
            val interceptor = checkNotNull(resolve(CALL_SERVER_INTERCEPTOR_DESCRIPTOR)) {
                "$CALL_SERVER_INTERCEPTOR_DESCRIPTOR is not in this build"
            }
            val lancet = interceptor.methods.filter { it.name == NETWORK_EXECUTE_CALL_METHOD && it.implementation != null }
            assertEquals("$NETWORK_EXECUTE_CALL_METHOD on the interceptor", 1, lancet.size)
            val reads = lancet.single().implementation!!.instructions.count {
                it.opcode == Opcode.IGET_OBJECT &&
                    ((it as ReferenceInstruction).reference as FieldReference).name == "mOriginalRequest"
            }
            assertTrue("the lancet never reads mOriginalRequest", reads >= 1)
        }
    }
}
