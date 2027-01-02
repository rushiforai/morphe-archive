/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.todaii

import app.fakh.patches.shared.disableFacebookAppEvents
import app.fakh.patches.shared.disableProviders
import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.fakh.patches.todaii.shared.Constants.COMPATIBILITY_TODAII
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Disables Adjust's lifecycle content provider and turns off Facebook App Events and advertiser ID collection.
 * FacebookInitProvider stays enabled because SpeakTextHelper uses FacebookSdk.getCacheDir() for temporary TTS audio.
 */
private val analyticsManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.disableProviders("com.adjust.sdk.SystemLifecycleContentProvider")

            manifest.disableFacebookAppEvents()
        }
    }
}

/** Points every constant string that starts with [prefix] in [methods] at [to]. Returns how many. */
private fun redirect(methods: List<MutableMethod>, prefix: String, to: String): Int {
    var changed = 0
    methods.forEach { method ->
        method.instructions.indices.filter { index ->
            val reference = (method.instructions[index] as? ReferenceInstruction)?.reference as? StringReference
            method.instructions[index].opcode == Opcode.CONST_STRING && reference?.string?.startsWith(prefix) == true
        }.forEach { index ->
            val register = (method.instructions[index] as OneRegisterInstruction).registerA
            method.replaceInstruction(index, "const-string v$register, \"$to\"")
            changed++
        }
    }
    return changed
}

/** The name of the method this instruction calls, if it calls one. */
private fun Instruction.calls() = ((this as? ReferenceInstruction)?.reference as? MethodReference)?.name

/**
 * The classes the compiler recorded [file] as the source of. R8 renames the classes, but the source file name stays,
 * so this finds a class by what it was called in the source.
 */
internal fun classesFrom(file: String) = buildList {
    classDefForEach { if (it.sourceFile == file) add(mutableClassDefBy(it.type)) }
}

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off analytics and tracking.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TODAII)
    category("Privacy")
    dependsOn(firebaseManifestPatch(), analyticsManifestPatch)

    execute {
        // TrackEventHelper logs events; AnalyticsApp now initializes FirebaseAnalytics directly.
        val trackMethods = classesFrom("TrackEventHelper.kt").flatMap { it.methods }
            .filter { it.name != "<clinit>" && it.name != "<init>" && it.returnType == "V" && it.parameterTypes.size <= 2 }
            .filter { it.implementation?.instructions.orEmpty().any { i -> i.calls() == "logEvent" } }
        if (trackMethods.size != 1) {
            throw PatchException("Todaii: expected 1 TrackEventHelper logEvent method, found ${trackMethods.size}")
        }
        trackMethods.forEach { it.addInstructions(0, "return-void") }

        // BaseActivity logs screen and action events to the activity's FirebaseAnalytics instance: three Strings, no result.
        val logEvent = classesFrom("BaseActivity.java").flatMap { it.methods }.singleOrNull {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == List(3) { "Ljava/lang/String;" } &&
                it.implementation?.instructions.orEmpty().any { i -> i.calls() == "logEvent" }
        } ?: throw PatchException("Todaii: BaseActivity.logEvent not found.")
        logEvent.addInstructions(0, "return-void")

        // Adjust initialization and event calls now live in several app classes.
        val adjustEntries = mutableClassDefBy("Lcom/adjust/sdk/Adjust;").methods.filter {
            it.name in setOf("initSdk", "trackEvent", "trackAdRevenue", "trackPlayStoreSubscription", "setPushToken") &&
                it.returnType == "V" && AccessFlags.STATIC.isSet(it.accessFlags)
        }
        if (adjustEntries.size != 5) throw PatchException("Todaii: expected 5 Adjust entry points, found ${adjustEntries.size}")
        adjustEntries.forEach { it.addInstructions(0, "return-void") }

        // The Facebook SDK now routes events through AppEventsLoggerImpl.
        val fbLogEvent = classesFrom("AppEventsLoggerImpl.kt").flatMap { it.methods }.singleOrNull {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;")
        } ?: throw PatchException("Todaii: Facebook event transport not found.")
        fbLogEvent.addInstructions(0, "return-void")

        val attribution = classesFrom("AttributionIdentifiers.kt")
        val lookups = attribution.flatMap { cls ->
            cls.methods.filter {
                AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) &&
                    attribution.any { type -> type.type == it.returnType } &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
            }
        }
        if (lookups.size != 1) throw PatchException("Todaii: expected 1 Facebook attribution lookup, found ${lookups.size}")
        lookups.single().addInstructions(0, """
            const/4 v0, 0x0
            return-object v0
        """)

        val graphConnection = classesFrom("GraphRequest.kt").flatMap { it.methods }.filter {
            it.returnType == "Ljava/net/HttpURLConnection;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/net/URL;")
        }
        if (graphConnection.size != 1) throw PatchException("Todaii: expected 1 Facebook Graph connection method, found ${graphConnection.size}")
        graphConnection.single().addInstructions(0, """
            new-instance v0, Ljava/io/IOException;
            invoke-direct { v0 }, Ljava/io/IOException;-><init>()V
            throw v0
        """)

        // The app's own reading log (UserTrackingRepository: the anonymous token, the reading events and the
        // impressions), the news view counter (NewsViewModel) and the country lookup by IP (CountryCodeResolver, in
        // plain HTTP) go to a closed local port, which fails at once and which the app already handles as offline.
        val closed = "http://127.0.0.1:9/"
        if (redirect(classesFrom("UserTrackingRepository.kt").flatMap { it.methods }, "https://tracking.easyjapanese.net/", closed) != 1) {
            throw PatchException("Todaii: UserTrackingRepository base URL not found.")
        }
        if (redirect(classesFrom("NewsViewModel.kt").flatMap { it.methods }, "https://api2.easyjapanese.net/api/news/view", closed) != 1) {
            throw PatchException("Todaii: news view counter URL not found.")
        }
        // The Beacon SDK (5.6.2 on) posts its events and the first-open attribution to beacon.eup.ai, whose base URL is
        // set in the generated environments (production and a second, identical copy).
        val beacon = classesFrom("GeneratedEnvironments.kt").flatMap { it.methods }
        if (beacon.isNotEmpty() && redirect(beacon, "https://beacon.eup.ai", closed) != 2) {
            throw PatchException("Todaii: Beacon base URLs not found.")
        }
        if (redirect(classesFrom("CountryCodeResolver.kt").flatMap { it.methods }, "http://ip-api.com/", closed) != 1) {
            throw PatchException("Todaii: country lookup URL not found.")
        }
    }
}
