package app.template.patches.opera.analytics

import app.template.patches.patchLog
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.getAllClassesWithStrings
import app.template.patches.opera.OPERA_BETA_COMPATIBILITY
import app.template.patches.opera.OPERA_COMPATIBILITY
import app.template.patches.opera.OPERA_DIRECT_COMPATIBILITY
import app.template.patches.opera.OPERA_GX_COMPATIBILITY
import app.template.patches.opera.OPERA_GX_DIRECT_COMPATIBILITY
import app.template.patches.opera.MINI_PERMISSIONS_AND_MEASUREMENT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue

/**
 * Redirect recognized measurement addresses to a reserved invalid host.
 * Only literal method constants and static string initializers are covered.
 * Dynamically built URLs and separate feature APKs require separate checks.
 */
@Suppress("unused")
val operaDisableAnalyticsPatch = analyticsPatch(mini = false)

@Suppress("unused")
val miniMeasurementPatch = analyticsPatch(mini = true)

private fun analyticsPatch(mini: Boolean) = patch(
    name = if (mini) "Limit Mini measurement endpoints" else "Disable analytics & tracking",
    description = if (mini) "Redirects recognized Google measurement, Opera statistics and crash reporting addresses. " +
        "Leaves Opera data savings, carrier and store endpoints alone." else "Redirects recognized ad and analytics endpoint constants to an invalid host. " +
        "Preserves unrelated URLs and cookie cleanup directives.",
    default = !mini,
) {
    if (mini) compatibleWith(MINI_PERMISSIONS_AND_MEASUREMENT) else compatibleWith(
        OPERA_COMPATIBILITY,
        OPERA_DIRECT_COMPATIBILITY,
        OPERA_BETA_COMPATIBILITY,
        OPERA_GX_COMPATIBILITY,
        OPERA_GX_DIRECT_COMPATIBILITY,
    )

    execute {
        val trackerEndpoints = listOf("osp.opera.software", "crashstats-collector.opera.com", "pps-log.op-mobile.opera.com", "t.adx.opera.com") + if (mini) listOf("app-measurement.com", "google-analytics.com") else listOf(
            // Firebase Analytics collector (present: stable, beta, GX)
            "app-measurement.com",
            // Google Ads / Doubleclick / IMA (present: stable, beta, GX)
            "googleadservices.com",
            "mobileads.google.com",
            "doubleclick.net",
            "pagead2.googlesyndication.com",
            "imasdk.googleapis.com",
            // Leanplum (present: stable, beta)
            "api.leanplum.com",
            // Legacy Google Analytics — bare domain covers www./ssl. and paths
            "google-analytics.com",
            "googletagmanager.com",
            // Pangle / ByteDance ad pipeline (present: stable, beta)
            "pangle.io",
            "tiktokpangle",
            "pglstatp",
            "analytics.tiktok.com",
            // Liftoff / Vungle ad pipeline (present: stable, beta)
            "ads.vungle.com",
            // AppsFlyer attribution incl. the Privacy-Sandbox trigger
            "appsflyer.com",
            "appsflyersdk.com",
            // Firebase crash telemetry (present: GX)
            "crashlytics.com",
            // Attribution trackers (kept for future builds)
            "adjust.com",
            "kochava.com",
        )

        val rewrittenPerEndpoint = mutableMapOf<String, Int>()
        // Avoid substring-index lookups. Manager on Android can return a
        // candidate with no corresponding live instruction, or miss a URL.
        // Scan immutable literals first so only real candidates become mutable.
        val hostPattern = Regex(trackerEndpoints.joinToString("|") { Regex.escape(it) })
        fun endpointIn(text: String): String? =
            if (text.length < 8 || '.' !in text) null else hostPattern.find(text)?.value

        for (candidate in getAllClassesWithStrings()) {
            val relevant = candidate.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        endpointIn(((insn as ReferenceInstruction).reference as StringReference).string) != null
                } == true
            }
            if (!relevant) continue
            for (method in mutableClassDefBy(candidate).methods) {
                val instructions = method.implementation?.instructions ?: continue
                for (index in instructions.indices.reversed()) {
                    val instruction = instructions[index]
                    val opcode = instruction.opcode
                    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) continue
                    val original = ((instruction as ReferenceInstruction).reference as StringReference).string
                    val endpoint = endpointIn(original) ?: continue
                    val updated = rewriteTrackerAddress(original, endpoint)
                    if (updated == original) continue
                    val register = (instruction as OneRegisterInstruction).registerA
                    val replacement = ImmutableStringReference(updated)
                    method.replaceInstruction(
                        index,
                        if (opcode == Opcode.CONST_STRING_JUMBO) {
                            BuilderInstruction31c(opcode, register, replacement)
                        } else {
                            BuilderInstruction21c(opcode, register, replacement)
                        },
                    )
                    rewrittenPerEndpoint[endpoint] = (rewrittenPerEndpoint[endpoint] ?: 0) + 1
                }
            }
        }

        // Second pass: tracker hosts that live in STATIC FIELD initial values
        // instead of code. Leanplum, for example, ships its endpoint as the
        // static final String Lcom/leanplum/internal/Constants;->API_HOST_NAME,
        // which no instruction fingerprint can see. The scan below iterates
        // immutable class definitions (cheap) and only materializes the few
        // classes whose static String fields hold a tracker host.
        var fieldHits = 0
        val rewrittenFields = mutableListOf<String>()
        classDefForEach { classDef ->
            val hasTrackerField = classDef.fields.any { field ->
                (field.initialValue as? StringEncodedValue)?.value?.let { value ->
                    trackerEndpoints.any { value.contains(it) }
                } == true
            }
            if (!hasTrackerField) return@classDefForEach

            val mutableClass = mutableClassDefBy(classDef)
            for (field in mutableClass.fields) {
                val initialValue = field.initialValue as? MutableStringEncodedValue ?: continue
                val original = initialValue.value
                var rewritten = original
                for (endpoint in trackerEndpoints) {
                    if (rewritten.contains(endpoint)) {
                        rewritten = rewriteTrackerAddress(rewritten, endpoint)
                    }
                }
                if (rewritten != original) {
                    initialValue.setValue(rewritten)
                    fieldHits++
                    rewrittenFields += "${classDef.type.substringBeforeLast(';')}->${field.name}"
                }
            }
        }

        val total = rewrittenPerEndpoint.values.sum() + fieldHits
        if (total == 0) {
            throw PatchException(
                "No analytics/tracker endpoint constants were found. " +
                    "Is this an unsupported Opera version?",
            )
        }

        patchLog.info(
            "Opera analytics: neutralized $total endpoint constant(s): " +
                rewrittenPerEndpoint.entries.joinToString(", ") { "${it.key} (x${it.value})" } +
                if (fieldHits > 0) " + field(s) " + rewrittenFields.joinToString(", ") else "",
        )
    }
}
