package io.github.sabopura.violatv.tools

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** React Native's fetch: every request the JavaScript side makes. p2 is the URL. */
private object AdRequestsProbeRnFetch : Fingerprint(
    definingClass = "Lcom/facebook/react/modules/network/NetworkingModule;",
    name = "sendRequest",
    returnType = "V",
)

/** The Android side's parser of a display ad response (banner under the video, left third). */
private object AdRequestsProbeDisplayAdParser : Fingerprint(
    returnType = "L",
    parameters = listOf("Lretrofit2/adapter/rxjava2/Result;", "Z"),
    filters = listOf(string("failed to parse display ad response: ")),
)

private const val AD_EDGE_API = "Ltv/twitch/android/shared/ad/edge/api/AdEdgeApi;"

/** The player's events whose creation marks an ad step on the Android side, by their toString's start. */
private val AD_EVENTS = listOf("OnMultiformatAdRequested(", "EligibilityCheckCompleted(shouldRequestAd=")

private fun Method.key() = definingClass + "->" + name + parameterTypes.joinToString("", "(", ")")

/** Room for two strings at the method's start: its registers less its parameters'. */
private fun Method.hasTwoFree(): Boolean {
    val params = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return (implementation?.registerCount ?: 0) - params >= 2
}

/**
 * Only in the gates' ad measurements (it never ships): logs, under the tag ViolaTVNet, the URL of every
 * request React Native's JavaScript makes, each display ad response the Android side parses, each
 * Android method that calls Twitch's ad server's API, and the player's ad events, so a measurement can
 * tell which side fetches ads.
 */
@Suppress("unused")
val adRequestsProbePatch = bytecodePatch(name = "ViolaTV gates: log ad requests", default = false) {
    execute {
        val fetch = AdRequestsProbeRnFetch.match().method
        // React Native's report of a failed request to JavaScript: (context, id, devtools id, message, error).
        val report = fetch.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .single { it.parameterTypes.size == 5 && it.parameterTypes[3] == "Ljava/lang/String;" && it.parameterTypes[4] == "Ljava/lang/Throwable;" }
        mutableClassDefBy(report.definingClass).methods.single {
            it.name == report.name && it.parameterTypes.map(CharSequence::toString) == report.parameterTypes.map(CharSequence::toString)
        }.addInstructions(
            0,
            """
                const-string v0, "ViolaTVNet"
                invoke-static {v0, p3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            """,
        )
        fetch.addInstructions(
            0,
            """
                const-string v0, "ViolaTVNet"
                invoke-static {v0, p2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            """,
        )
        // The Android side's calls to the ad server's API, and the player's ad events.
        val marks = mutableMapOf<String, String>()
        classDefForEach { c ->
            for (m in c.methods) {
                for (i in m.implementation?.instructions ?: continue) {
                    val ref = (i as? ReferenceInstruction)?.reference
                    if (ref is MethodReference && ref.definingClass == AD_EDGE_API) {
                        marks.putIfAbsent(m.key(), "android: ad server ${ref.name} in ${m.key()}")
                    }
                    if (ref is StringReference && m.name == "toString") {
                        AD_EVENTS.firstOrNull { ref.string.startsWith(it) }?.let { event ->
                            c.methods.filter { it.name == "<init>" }.forEach { marks.putIfAbsent(it.key(), "android: event $event") }
                        }
                    }
                }
            }
        }
        for ((key, text) in marks) {
            val type = key.substringBefore("->")
            val method = mutableClassDefBy(type).methods.single { it.key() == key }
            if (!method.hasTwoFree()) {
                println("ad requests probe: no room in $key")
                continue
            }
            method.addInstructions(
                0,
                """
                    const-string v0, "ViolaTVNet"
                    const-string v1, "${text.replace("\"", "'")}"
                    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                """,
            )
            println("ad requests probe: $text")
        }
        // Retrofit's failures, as its callbacks get them: the enqueue (the one method of Retrofit's call
        // class that takes one object and returns nothing) names the callback interface.
        val retrofitCall = classDefBy { c -> c.methods.any { m ->
            m.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Malformed URL. Base: " } == true
        } }
        val callback = retrofitCall.methods.single { it.returnType == "V" && it.parameterTypes.size == 1 && it.parameterTypes[0].startsWith("L") }
            .parameterTypes[0].toString()
        val failures = mutableListOf<String>()
        classDefForEach { c ->
            if (callback in c.interfaces) {
                c.methods.filter { it.returnType == "V" && it.parameterTypes.size == 2 && it.parameterTypes[1] == "Ljava/lang/Throwable;" }
                    .forEach { failures += it.key() }
            }
        }
        for (key in failures) {
            val method = mutableClassDefBy(key.substringBefore("->")).methods.single { it.key() == key }
            if (!method.hasTwoFree()) {
                println("ad requests probe: no room in $key")
                continue
            }
            val error = (method.implementation!!.registerCount - 1).let { "v$it" } // the last parameter (static or not)
            method.addInstructions(
                0,
                """
                    invoke-virtual {$error}, Ljava/lang/Throwable;->toString()Ljava/lang/String;
                    move-result-object v0
                    const-string v1, "ViolaTVNet"
                    invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                """,
            )
            println("ad requests probe: retrofit failure in $key")
        }
        // The display ad parser gets Retrofit's result: its error is "null" when the server answered.
        val parser = AdRequestsProbeDisplayAdParser.match().method
        val result = "v${parser.implementation!!.registerCount - 2}" // (Result, boolean) are the last two registers
        parser.addInstructions(
            0,
            """
                invoke-virtual {$result}, Lretrofit2/adapter/rxjava2/Result;->error()Ljava/lang/Throwable;
                move-result-object v1
                invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v1
                const-string v0, "ViolaTVNet"
                invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                const-string v1, "android: display ad response"
                invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            """,
        )
    }
}
