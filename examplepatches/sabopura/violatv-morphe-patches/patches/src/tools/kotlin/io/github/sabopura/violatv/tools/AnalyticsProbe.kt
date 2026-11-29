package io.github.sabopura.violatv.tools

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string

/** The Android side's Spade dispatcher: (event name, properties, completion, flag). */
private object AnalyticsProbeSpadeEvent : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/LinkedHashMap;", "L", "Z"),
    filters = listOf(string("x_untrusted_minute-watched_spade")),
)

/** Spade's batch upload of queued events. */
private object AnalyticsProbeSpadeBatch : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(string("graphQL"), string("both")),
)

/** React Native's fetch past its entry: (method, URL, id, headers, body, ...). */
private object AnalyticsProbeRnFetch : Fingerprint(
    definingClass = "Lcom/facebook/react/modules/network/NetworkingModule;",
    name = "sendRequestInternalReal",
    returnType = "V",
)

/**
 * Only in the gates' analytics measurements (it never ships): logs, under the tag ViolaTVSpade, each
 * event the Android side's Spade dispatcher gets and the size of each batch it uploads, so a measurement
 * can tell which events go out and which of them watch time needs.
 */
@Suppress("unused")
val analyticsProbePatch = bytecodePatch(name = "ViolaTV gates: log analytics", default = false) {
    execute {
        val event = AnalyticsProbeSpadeEvent.match().method
        println("analytics probe: dispatcher ${event.definingClass}->${event.name}, ${event.implementation!!.registerCount} registers")
        // The dispatcher has more than 16 registers: its parameters are out of reach of a plain invoke.
        event.addInstructions(
            0,
            """
                move-object/from16 v1, p1
                const-string v0, "ViolaTVSpade event"
                invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            """,
        )
        // React Native's own Spade reports go to GraphQL as the sendSpadeEvents mutation: logs those bodies.
        AnalyticsProbeRnFetch.match().method.addInstructions(
            0,
            """
                move-object/from16 v0, p5
                if-eqz v0, :violatv_probe_done
                invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;
                move-result-object v0
                const-string v1, "endSpadeEvents"
                invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                move-result v1
                if-eqz v1, :violatv_probe_done
                const-string v1, "ViolaTVSpade rn"
                invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                :violatv_probe_done
                nop
            """,
        )
        // ViolaTV's C1 gzips only the events it keeps in a React Native batch: logs them.
        mutableClassDefByOrNull("Lio/github/sabopura/violatv/privacy/UsageReports;")?.methods
            ?.singleOrNull { it.name == "gzip" }
            ?.addInstructions(
                0,
                """
                    const-string v0, "ViolaTVSpade kept"
                    invoke-static {v0, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                """,
            )
        AnalyticsProbeSpadeBatch.match().method.addInstructions(
            0,
            """
                invoke-virtual {p1}, Ljava/util/ArrayList;->toString()Ljava/lang/String;
                move-result-object v1
                const-string v0, "ViolaTVSpade"
                invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            """,
        )
    }
}
