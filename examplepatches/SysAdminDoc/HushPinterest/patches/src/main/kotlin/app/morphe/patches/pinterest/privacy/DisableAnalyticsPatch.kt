/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireLocals
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.DualReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.CallSiteReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodProtoReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val PATCH = "Disable analytics"
internal const val ANALYTICS = "$EXTENSION_PACKAGE/privacy/Analytics;"
internal const val FIREBASE_DEACTIVATED = "firebase_analytics_collection_deactivated"
private const val NETWORK_RESPONSE = "Lcom/pinterest/api/adapter/coroutine/NetworkResponse;"
private const val URL_CALL = "Ljava/net/URL;->openConnection()Ljava/net/URLConnection;"
internal const val ENGAGE_BIND = "com.google.android.engage.BIND_APP_ENGAGE_SERVICE"
private const val ENGAGE_UNAVAILABLE = "Lcom/google/android/engage/service/AppEngageException;"
private const val GMS_TASK = "Lcom/google/android/gms/tasks/Task;"

/** Whitelist from the API annotations in the declared original APK. */
internal val TELEMETRY_PATHS = setOf(
    "v3/callback/event/", "v3/callback/ping/", "v3/callback/post_install/",
    "v3/callback/track_funnel/{event}/", "v3/register/track_action/{event}/",
    "v4/log/mobile_perf/", "callback/client_network_error/", "log/", "track/",
)

internal fun Method.telemetryPath(): String? = annotations.asSequence().flatMap { it.elements.asSequence() }
    .mapNotNull { (it.value as? StringEncodedValue)?.value }.firstOrNull { it in TELEMETRY_PATHS }

/**
 * The documented application metadata switches the manifest edit writes, with the value each gets.
 * Firebase reads them before application.onCreate, so they also cover initialization. Firebase
 * Messaging, Installations and sign-in metadata are never in this list.
 */
internal val ANALYTICS_MANIFEST_FLAGS: Map<String, String> = linkedMapOf(
    FIREBASE_DEACTIVATED to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
)

/**
 * Adds each flag in [ANALYTICS_MANIFEST_FLAGS], or sets an existing one in place: it keeps its other
 * attributes and children, loses android:resource and gets the value. A repeated flag refuses
 * before anything is changed.
 */
internal fun deactivateFirebaseAnalytics(document: Document) {
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("AndroidManifest.xml has no application element")
    val metadata = application.childNodes.let { nodes -> (0 until nodes.length).mapNotNull { nodes.item(it) as? Element } }
        .filter { it.tagName == "meta-data" }
    val existing = ANALYTICS_MANIFEST_FLAGS.keys.associateWith { name -> metadata.filter { it.getAttribute("android:name") == name } }
    existing.entries.firstOrNull { it.value.size > 1 }?.let {
        throw PatchException("AndroidManifest.xml has repeated ${it.key} metadata")
    }
    for ((name, value) in ANALYTICS_MANIFEST_FLAGS) {
        val entry = existing.getValue(name).singleOrNull() ?: document.createElement("meta-data").also { application.appendChild(it) }
        entry.setAttribute("android:name", name)
        entry.removeAttribute("android:resource")
        entry.setAttribute("android:value", value)
    }
}

/** A dependency failure prevents the irreversible manifest edit from running. */
internal val analyticsPreflightPatch = bytecodePatch {
    dependsOn(settingsPatch, pinterestExtensionPatch)
    execute { analyticsPlan() }
}

internal val disableFirebaseAnalyticsManifestPatch = resourcePatch {
    dependsOn(analyticsPreflightPatch)
    execute { document("AndroidManifest.xml").use(::deactivateFirebaseAnalytics) }
}

@Suppress("unused")
val disableAnalyticsPatch = bytecodePatch(
    name = PATCH,
    description = "Stops Pinterest from sending usage reports, crash reports and ad-tracking data to outside " +
        "companies, and turns off Google's analytics inside the app. Good if you'd rather share less. On " +
        "by default. Turn it off in HushPinterest settings > Privacy.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch, pinterestExtensionPatch, disableFirebaseAnalyticsManifestPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        val plan = analyticsPlan()
        val owner = mutableClassDefBy(ANALYTICS)
        plan.wrappers.forEach { owner.methods.add(it.toMutable()) }
        plan.edits.forEach { it.apply(this) }
        enableCapability("analyticsUploads")
        enableCapability("analyticsTasks")
        enableStatus("disableAnalytics")
    }
}

private data class AnalyticsPlan(val wrappers: List<ImmutableMethod>, val edits: List<PrivacyMethodEdit>)

/** All discovery and instruction assembly occurs on immutable input or detached method copies. */
private fun BytecodePatchContext.analyticsPlan(): AnalyticsPlan {
    val status = classDefBy(SETTINGS_STATUS)
    for (name in listOf("disableAnalytics", "analyticsTasks", "analyticsUploads")) {
        val method = status.methods.singleOrNull { it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
        if (!AccessFlags.PUBLIC.isSet(status.accessFlags) || method == null ||
            !AccessFlags.PUBLIC.isSet(method.accessFlags) || !AccessFlags.STATIC.isSet(method.accessFlags) ||
            AccessFlags.ABSTRACT.isSet(method.accessFlags) || AccessFlags.NATIVE.isSet(method.accessFlags) ||
            (method.implementation?.registerCount ?: 0) < 1 || method.implementation?.instructions?.any() != true) {
            throw PatchException("$PATCH: SettingsStatus.$name() is not a callable public static boolean build flag")
        }
    }
    val extension = classDefBy(ANALYTICS)
    for ((name, parameters, response) in listOf(
        Triple("blockUpload", emptyList(), "Z"),
        Triple("blockTask", listOf("Ljava/lang/Object;"), "Z"),
        Triple("openConnection", listOf("Ljava/net/URL;"), "Ljava/net/URLConnection;"),
        Triple("engageService", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;"),
    )) {
        val hook = extension.methods.singleOrNull {
            it.name == name && it.parameterTypes.map { p -> p.toString() } == parameters && it.returnType == response }
        if (!AccessFlags.PUBLIC.isSet(extension.accessFlags) || AccessFlags.INTERFACE.isSet(extension.accessFlags) || hook == null ||
            !AccessFlags.PUBLIC.isSet(hook.accessFlags) || !AccessFlags.STATIC.isSet(hook.accessFlags) ||
            AccessFlags.ABSTRACT.isSet(hook.accessFlags) || AccessFlags.NATIVE.isSet(hook.accessFlags) ||
            (hook.implementation?.registerCount ?: 0) < maxOf(1, parameters.sumOf { p -> if (p == "J" || p == "D") 2 else 1 }) ||
            hook.implementation?.instructions?.any() != true) throw PatchException("$PATCH: no callable Analytics.$name runtime hook")
        hook.requireAnalyticsHookBody()
    }
    val services = mutableListOf<Method>()
    classDefForEach { owner ->
        if (AccessFlags.INTERFACE.isSet(owner.accessFlags)) {
            val endpoints = owner.methods.filter { it.telemetryPath() != null }
            if (endpoints.isNotEmpty() && !AccessFlags.PUBLIC.isSet(owner.accessFlags)) {
                throw PatchException("$PATCH: telemetry interface ${owner.type} is not public")
            }
            services += endpoints
        }
    }
    if (services.isEmpty()) throw PatchException("$PATCH: no annotated Pinterest telemetry service was found")
    if (services.any { AccessFlags.STATIC.isSet(it.accessFlags) || !AccessFlags.PUBLIC.isSet(it.accessFlags) }) {
        throw PatchException("$PATCH: telemetry services must be public instance methods")
    }
    val completed = completedResponseFactories(services)
    val wrappers = services.mapIndexed { index, method ->
        uploadWrapper(method, "hushUpload$index", completed.getValue(method.identity()))
    }
    if (wrappers.any { wrapper -> extension.methods.any { it.identity() == wrapper.identity() } }) {
        throw PatchException("$PATCH: an analytics upload wrapper already exists")
    }
    val uploads = planPrivacyCalls(services.zip(wrappers).associate { (service, wrapper) -> service.identity() to wrapper.identity() })
    val missing = TELEMETRY_PATHS.filter { path ->
        services.none { it.telemetryPath() == path && uploads.counts.getOrDefault(it.identity(), 0) > 0 }
    }
    if (missing.isNotEmpty()) throw PatchException("$PATCH: no callable telemetry endpoints for ${missing.joinToString()}")
    // AppsFlyer and Bugsnag keep their packages in the declared APK. Only their own URL calls are changed.
    val transport = mapOf(URL_CALL to "$ANALYTICS->openConnection(Ljava/net/URL;)Ljava/net/URLConnection;")
    val sdk = planPrivacyCalls(transport) { it.startsWith("Lcom/appsflyer/") }
    if (sdk.counts.values.sum() == 0) throw PatchException("$PATCH: AppsFlyer's URL transport wasn't found")
    val crashes = planPrivacyCalls(transport) { it.startsWith("Lcom/bugsnag/") }
    if (crashes.counts.values.sum() == 0) throw PatchException("$PATCH: Bugsnag's URL transport wasn't found")
    val edits = uploads.edits + sdk.edits + crashes.edits + analyticsTaskEdit() + engageGatewayEdit()
    if (edits.map { it.original }.distinct().size != edits.size) {
        throw PatchException("$PATCH: analytics hooks overlap in one method")
    }
    return AnalyticsPlan(wrappers.toList(), edits.toList())
}

/** Check the runtime hooks before any wrapper or class-pool mutation is retained. */
private fun Method.requireAnalyticsHookBody() {
    val body = implementation!!
    val frame = body.registerCount
    val expectedReturn = if (returnType.startsWith('L') || returnType.startsWith('[')) Opcode.RETURN_OBJECT else Opcode.RETURN
    var returns = false
    fun reject(index: Int, reason: String): Nothing = throw PatchException("$PATCH: Analytics.$name at $index $reason")
    for ((index, instruction) in body.instructions.withIndex()) {
        val opcode = instruction.opcode
        if (opcode.odexOnly()) reject(index, "contains an optimized-only instruction")
        if (opcode in setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_OBJECT, Opcode.RETURN_WIDE)) {
            if (opcode != expectedReturn) reject(index, "has an incompatible return opcode")
            returns = true
        }
        val registers = when (instruction) {
            is RegisterRangeInstruction -> {
                val count = instruction.registerCount
                val start = instruction.startRegister
                if (count !in 0..255 || start < 0 || (count > 0 && start.toLong() + count > frame)) {
                    reject(index, "has an out-of-frame register range")
                }
                (start until start + count).toMutableList()
            }
            is FiveRegisterInstruction -> {
                if (instruction.registerCount !in 0..5) reject(index, "has an invalid register word count")
                listOf(instruction.registerC, instruction.registerD, instruction.registerE,
                    instruction.registerF, instruction.registerG).take(instruction.registerCount).toMutableList()
            }
            is ThreeRegisterInstruction -> mutableListOf(instruction.registerA, instruction.registerB, instruction.registerC)
            is TwoRegisterInstruction -> mutableListOf(instruction.registerA, instruction.registerB)
            is OneRegisterInstruction -> mutableListOf(instruction.registerA)
            else -> mutableListOf()
        }
        val operation = opcode.name.lowercase().replace('_', '-').replace("-2addr", "/2addr")
        if (operation.startsWith("invoke-")) {
            val reference = (instruction as? ReferenceInstruction)?.reference
            val parameters = when (opcode) {
                Opcode.INVOKE_CUSTOM, Opcode.INVOKE_CUSTOM_RANGE -> (reference as? CallSiteReference)?.methodProto?.parameterTypes
                Opcode.INVOKE_POLYMORPHIC, Opcode.INVOKE_POLYMORPHIC_RANGE ->
                    ((instruction as? DualReferenceInstruction)?.reference2 as? MethodProtoReference)?.parameterTypes
                else -> (reference as? MethodReference)?.parameterTypes
            } ?: reject(index, "has no callable invocation signature")
            val static = opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE, Opcode.INVOKE_CUSTOM, Opcode.INVOKE_CUSTOM_RANGE)
            val widths = (if (static) emptyList() else listOf(1)) + parameters.map { if (it.toString() in setOf("J", "D")) 2 else 1 }
            if (registers.size != widths.sum()) reject(index, "has an invocation argument word-count mismatch")
            var word = 0
            for (width in widths) {
                if (width == 2 && registers[word + 1] != registers[word] + 1) reject(index, "has a broken wide invocation pair")
                word += width
            }
        }
        if (opcode.setsWideRegister() && instruction is OneRegisterInstruction) registers += instruction.registerA + 1
        if (opcode in setOf(Opcode.RETURN_WIDE, Opcode.SPUT_WIDE, Opcode.IPUT_WIDE, Opcode.APUT_WIDE) && instruction is OneRegisterInstruction) {
            registers += instruction.registerA + 1
        }
        if (instruction is TwoRegisterInstruction && (opcode in setOf(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16) ||
                Regex("(neg|not)-(long|double)|(long|double)-to-.*").matches(operation))) registers += instruction.registerB + 1
        if (Regex("(add|sub|mul|div|rem|and|or|xor)-(long|double)(/2addr)?|cmp(l|g)?-(long|double)").matches(operation)) {
            if (instruction is TwoRegisterInstruction) registers += instruction.registerB + 1
            if (instruction is ThreeRegisterInstruction) registers += instruction.registerC + 1
        }
        if (Regex("(shl|shr|ushr)-long").matches(operation) && instruction is ThreeRegisterInstruction) registers += instruction.registerB + 1
        if (registers.any { it !in 0 until frame }) reject(index, "uses an out-of-frame register operand")
    }
    if (!returns) reject(0, "has no matching return instruction")
}

/** Creates completed values with the vendor's own response types, so subscribers can clean up. */
internal fun BytecodePatchContext.completedResponseFactories(services: List<Method>): Map<String, String> {
    val factories = mutableMapOf<String, String>()
    val bodies = mutableMapOf<String, String>()
    for (service in services) {
        val response = service.returnType
        if (!response.startsWith('L') || !response.endsWith(';')) {
            throw PatchException("$PATCH: ${service.identity()} has no object response type")
        }
        val signature = if (response == "Ljava/lang/Object;" || service.telemetryPath() == "log/") {
            try {
                TelemetrySignatureParser(service.genericSignature()).method().also {
                    require(it.parameters.map { p -> p.type } == service.parameterTypes.map { p -> p.toString() })
                    require(it.result.type == response)
                }
            } catch (_: IllegalArgumentException) {
                throw PatchException("$PATCH: ${service.identity()} has an invalid generic method signature")
            }
        } else null
        val json = if (response != "Ljava/lang/Object;" && service.telemetryPath() == "log/") {
            val payload = signature!!.result.arguments.singleOrNull()
            if (payload == null || payload.variance != null || !payload.type.startsWith('L') || payload.arguments.isNotEmpty()) {
                throw PatchException("$PATCH: ${service.identity()} has no concrete JSON response type")
            }
            payload.type.also { requireConstructor(it, emptyList()) }
        } else null
        // Validate each erased signature before reusing a body, including a cached Object result.
        if (response == "Ljava/lang/Object;") {
            val continuation = signature!!.parameters.lastOrNull()
            val payload = continuation?.arguments?.singleOrNull()
            val unit = payload?.arguments?.singleOrNull()
            if (signature.result.arguments.isNotEmpty() || payload == null || payload.type != NETWORK_RESPONSE || payload.variance == '+' ||
                unit == null || unit.type != "Lkotlin/Unit;" || unit.variance != null || unit.arguments.isNotEmpty()) {
                throw PatchException("$PATCH: ${service.identity()} isn't a coroutine returning NetworkResponse<Unit>")
            }
        }
        val key = response + (json ?: "")
        val reused = bodies[key]
        if (reused != null) {
            factories[service.identity()] = reused
            continue
        }
        val body = when {
            response == "Ljava/lang/Object;" -> {
                val success = mutableListOf<ClassDef>()
                classDefForEach { owner ->
                    if (owner.superclass == NETWORK_RESPONSE && owner.methods.any { method ->
                            method.name == "toString" && method.strings().contains("Success(value=")
                        }) success += owner
                }
                val type = success.singleOrNull()?.type ?: throw PatchException("$PATCH: no unique successful NetworkResponse")
                requireConstructor(type, listOf("Ljava/lang/Object;"))
                val unit = classDefBy("Lkotlin/Unit;").fields.singleOrNull {
                    AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Lkotlin/Unit;"
                } ?: throw PatchException("$PATCH: Kotlin's Unit singleton wasn't found")
                """
                    new-instance v0, $type
                    sget-object v1, Lkotlin/Unit;->${unit.name}:Lkotlin/Unit;
                    invoke-direct { v0, v1 }, $type-><init>(Ljava/lang/Object;)V
                """
            }
            service.telemetryPath() == "log/" -> {
                val factory = classDefBy(response).methods.singleOrNull { method ->
                    AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") &&
                        classDefByOrNull(method.returnType)?.superclass == response
                } ?: throw PatchException("$PATCH: no unique Single.just factory in $response")
                """
                    new-instance v0, $json
                    invoke-direct { v0 }, $json-><init>()V
                    invoke-static { v0 }, ${factory.identity()}
                    move-result-object v0
                """
            }
            else -> {
                val candidates = mutableListOf<Pair<ClassDef, Field>>()
                classDefForEach { owner ->
                    if (owner.superclass == response) owner.completedSingletons().mapTo(candidates) { owner to it }
                }
                val (owner, field) = candidates.singleOrNull() ?: throw PatchException("$PATCH: no unique completed Completable in $response")
                "sget-object v0, ${owner.type}->${field.name}:${field.type}"
            }
        }
        val completed = body.trimIndent() + "\nreturn-object v0"
        bodies[key] = completed
        factories[service.identity()] = completed
    }
    return factories
}

/**
 * The singletons of this class that complete at once: its static fields of its own type whose
 * object has a method calling only a void `complete` on its way out. Through 14.45.0 that was
 * Completable.complete()'s own class, one singleton and no instance fields. 14.46.0 merged it with
 * Completable.never() behind a synthetic byte tag (`tna`: `b` is built with tag 0 and `c` with 1,
 * and `j` switches on the tag to `complete` for 0 and to a never-ending subscribe otherwise), so
 * each singleton's path through the switch is followed with its own tag.
 */
private fun ClassDef.completedSingletons(): List<Field> {
    val singletons = fields.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == type }
    val instance = instanceFields.toList()
    val tag = when {
        instance.isEmpty() -> null
        instance.size == 1 && AccessFlags.SYNTHETIC.isSet(instance.single().accessFlags) && instance.single().type in listOf("B", "I") ->
            instance.single()
        else -> return emptyList()
    }
    if (tag == null && singletons.size != 1) return emptyList()
    val tags = if (tag == null) emptyMap() else singletonTags()
    val bodies = methods.filter { it.implementation != null && it.name != "<init>" && it.name != "<clinit>" }
    return singletons.filter { singleton ->
        bodies.any { method ->
            val calls = if (tag == null) method.implementation!!.instructions.mapNotNull { it.callReference() }
            else tags[singleton.name]?.let { method.callsWhenTagged(tag, it) }
            calls != null && calls.size == 1 && calls.single().name == "complete" && calls.single().returnType == "V"
        }
    }
}

/** Each static field of this class's own type that `<clinit>` fills from a one-argument constructor, by name, with the constant it passed. */
private fun ClassDef.singletonTags(): Map<String, Int> {
    val body = methods.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions ?: return emptyMap()
    val constants = mutableMapOf<Int, Int>()
    val built = mutableMapOf<Int, Int>()
    val tags = mutableMapOf<String, Int>()
    for (instruction in body) {
        val reference = (instruction as? ReferenceInstruction)?.reference
        when (instruction.opcode) {
            Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> constants[(instruction as OneRegisterInstruction).registerA] =
                (instruction as NarrowLiteralInstruction).narrowLiteral
            Opcode.INVOKE_DIRECT -> {
                val call = instruction as FiveRegisterInstruction
                val constructor = reference as MethodReference
                if (constructor.definingClass == type && constructor.name == "<init>" && call.registerCount == 2) {
                    constants[call.registerD]?.let { built[call.registerC] = it }
                }
            }
            Opcode.SPUT_OBJECT -> {
                val field = reference as FieldReference
                val value = (instruction as OneRegisterInstruction).registerA
                if (field.definingClass == type && field.type == type) built[value]?.let { tags[field.name] = it }
            }
            else -> if (instruction.opcode.setsRegister()) (instruction as? OneRegisterInstruction)?.registerA?.let {
                constants.remove(it)
                built.remove(it)
            }
        }
    }
    return tags
}

/**
 * The calls this instance method makes on its way to a return when its object's [tag] holds
 * [value]: the tag read from `this`, then switches, `if-eqz` and `if-nez` on it, and `goto`, are
 * followed. Null when the path turns on anything else, throws, or doesn't end.
 */
private fun Method.callsWhenTagged(tag: Field, value: Int): List<MethodReference>? {
    val code = implementation ?: return null
    val body = code.instructions.toList()
    val addresses = body.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    val indexAt = addresses.withIndex().associate { (index, address) -> address to index }
    val self = code.registerCount - parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } - 1
    val calls = mutableListOf<MethodReference>()
    var held: Int? = null
    var at = 0
    repeat(body.size) {
        val instruction = body.getOrNull(at) ?: return null
        fun target(offset: Int) = indexAt[addresses[at] + offset]
        var next: Int? = at + 1
        when (instruction.opcode) {
            Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_OBJECT, Opcode.RETURN_WIDE -> return calls
            Opcode.IGET_BYTE, Opcode.IGET -> {
                val read = (instruction as ReferenceInstruction).reference as FieldReference
                val registers = instruction as TwoRegisterInstruction
                held = if (registers.registerB == self && read.definingClass == tag.definingClass && read.name == tag.name &&
                    read.type == tag.type) registers.registerA else held.takeIf { it != registers.registerA }
            }
            Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH -> {
                if ((instruction as OneRegisterInstruction).registerA != held) return null
                val payload = target((instruction as OffsetInstruction).codeOffset)?.let { body[it] } as? SwitchPayload ?: return null
                payload.switchElements.firstOrNull { it.key == value }?.let { next = target(it.offset) }
            }
            Opcode.IF_EQZ, Opcode.IF_NEZ -> {
                if ((instruction as OneRegisterInstruction).registerA != held) return null
                if ((value == 0) == (instruction.opcode == Opcode.IF_EQZ)) next = target((instruction as OffsetInstruction).codeOffset)
            }
            Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32 -> next = target((instruction as OffsetInstruction).codeOffset)
            else -> {
                if (instruction is OffsetInstruction || instruction.opcode == Opcode.THROW) return null
                instruction.callReference()?.let { calls += it }
                if (instruction.opcode.setsRegister() && (instruction as? OneRegisterInstruction)?.registerA == held) held = null
            }
        }
        at = next ?: return null
    }
    return null
}

private fun Method.genericSignature(): String = annotations.firstOrNull { it.type == "Ldalvik/annotation/Signature;" }
    ?.elements?.firstOrNull { it.name == "value" }?.value.let { value ->
        (value as? ArrayEncodedValue)?.value?.joinToString("") { (it as? StringEncodedValue)?.value.orEmpty() }.orEmpty()
    }

private data class SignatureType(val type: String, val arguments: List<SignatureType> = emptyList(), val variance: Char? = null)
private data class TelemetrySignature(val parameters: List<SignatureType>, val result: SignatureType)

/** JVMS 4.7.9.1: bounds are parsed separately from the method's actual parameters and result. */
private class TelemetrySignatureParser(private val text: String) {
    private var at = 0
    private fun peek() = text.getOrNull(at) ?: '\u0000'
    private fun take(value: Char) { require(peek() == value); at++ }
    private fun name(stops: String): String {
        val start = at
        while (at < text.length && peek() !in stops) {
            require(peek() !in "()[]^:+-*>"); at++
        }
        return text.substring(start, at).also { require(it.isNotEmpty() && it.split('/').none(String::isEmpty)) }
    }

    fun method(): TelemetrySignature {
        if (peek() == '<') {
            take('<')
            do {
                name(":"); take(':')
                if (peek() != ':') type(referenceOnly = true)
                while (peek() == ':') { take(':'); type(referenceOnly = true) }
            } while (peek() != '>')
            take('>')
        }
        take('(')
        val parameters = mutableListOf<SignatureType>()
        while (peek() != ')') parameters += type()
        take(')')
        val result = type(allowVoid = true)
        while (peek() == '^') {
            take('^')
            require(type(referenceOnly = true).type.first() in "LT")
        }
        require(at == text.length)
        return TelemetrySignature(parameters, result)
    }

    private fun type(referenceOnly: Boolean = false, allowVoid: Boolean = false, depth: Int = 0): SignatureType {
        require(depth < 64)
        return when (val kind = peek()) {
            'L' -> {
                take('L')
                var owner = name("<;.")
                val arguments = mutableListOf<SignatureType>()
                fun readArguments() {
                    if (peek() != '<') return
                    take('<')
                    do {
                        val variance = peek().takeIf { it == '+' || it == '-' || it == '*' }
                        if (variance != null) at++
                        arguments += if (variance == '*') SignatureType("*", variance = '*')
                            else type(referenceOnly = true, depth = depth + 1).copy(variance = variance)
                    } while (peek() != '>')
                    take('>')
                }
                readArguments()
                while (peek() == '.') { take('.'); owner += "$" + name("<;."); readArguments() }
                take(';')
                SignatureType("L$owner;", arguments)
            }
            'T' -> { take('T'); val variable = name(";"); take(';'); SignatureType("T$variable;") }
            '[' -> { take('['); SignatureType("[" + type(depth = depth + 1).type) }
            else -> {
                require(!referenceOnly && (kind in "BCDFIJSZ" || allowVoid && kind == 'V'))
                at++
                SignatureType(kind.toString())
            }
        }
    }
}

private fun Method.strings(): List<String> = implementation?.instructions?.mapNotNull {
    ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as?
        com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
}.orEmpty()

private fun BytecodePatchContext.requireConstructor(type: String, parameters: List<String>) {
    if (classDefBy(type).methods.none { method -> method.name == "<init>" &&
            AccessFlags.PUBLIC.isSet(method.accessFlags) && method.parameterTypes.map { it.toString() } == parameters }) {
        throw PatchException("$PATCH: $type has no public constructor for $parameters")
    }
}

/** A new static method takes the original receiver and parameters without changing their values. */
private fun uploadWrapper(original: MethodReference, name: String, blocked: String): ImmutableMethod {
    val parameters = listOf(original.definingClass) + original.parameterTypes.map { it.toString() }
    val width = parameters.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val wrapper = ImmutableMethod(
        ANALYTICS, name, parameters.map { ImmutableMethodParameter(it, null, null) }, original.returnType,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(width + 2),
    ).toMutable().apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ANALYTICS->blockUpload()Z
                move-result v0
                if-eqz v0, :original
                $blocked
                :original
                invoke-interface/range { p0 .. p${width - 1} }, ${original.identity()}
                move-result-object v0
                return-object v0
            """,
        )
    }
    return ImmutableMethod.of(wrapper)
}

/** The scheduler owns a Runnable and the enum whose un-obfuscated labels identify startup tasks. */
private fun BytecodePatchContext.analyticsTaskEdit(): PrivacyMethodEdit {
    val enums = mutableListOf<String>()
    classDefForEach { owner ->
        if (owner.superclass == "Ljava/lang/Enum;" && owner.fields.any { it.name == "TAG_APPSFLYER_INIT" } &&
            owner.fields.any { it.name == "TAG_FIREBASE_ANALYTICS_INIT" }) enums += owner.type
    }
    val tagType = enums.singleOrNull() ?: throw PatchException("$PATCH: no unique analytics task enum")
    val schedulers = mutableListOf<Pair<String, String>>()
    classDefForEach { owner ->
        if (owner.fields.none { it.type == "Ljava/lang/Runnable;" }) return@classDefForEach
        val tag = owner.instanceFields.singleOrNull { it.type == tagType } ?: return@classDefForEach
        for (method in owner.methods) {
            if (method.returnType != "V" || method.parameterTypes.isNotEmpty() || method.name.startsWith('<') ||
                AccessFlags.STATIC.isSet(method.accessFlags)) continue
            if (method.implementation?.instructions?.mapNotNull { it.callReference() }?.any {
                    it.definingClass == "Ljava/util/Map;" && it.name == "put"
                } == true) schedulers += method.identity() to tag.name
        }
    }
    val (identity, tag) = schedulers.singleOrNull() ?: throw PatchException("$PATCH: no unique tagged startup scheduler")
    val owner = identity.substringBefore("->")
    val name = identity.substringAfter("->").substringBefore('(')
    val method = ImmutableMethod.of(classDefBy(owner).methods.single { it.name == name && it.parameterTypes.isEmpty() }).toMutable()
    method.requireLocals(PATCH, 1)
    method.addInstructionsWithLabels(
        0,
        """
            iget-object v0, p0, $owner->$tag:$tagType
            invoke-static { v0 }, $ANALYTICS->blockTask(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :hush_original_task
            return-void
        """,
        ExternalLabel("hush_original_task", method.getInstruction(0)),
    )
    return PrivacyMethodEdit(identity, ImmutableMethod.of(method))
}

private data class EngageServiceCheck(val test: Int, val register: Int, val type: String)

/**
 * Every Engage call goes through one client method that reads the bound service and refuses with
 * Engage's own exception when it is missing. The hook sits between that read and its null test.
 */
private fun BytecodePatchContext.engageGatewayEdit(): PrivacyMethodEdit {
    val clients = mutableListOf<ClassDef>()
    classDefForEach { owner ->
        if (owner.methods.any { it.name == "<clinit>" && ENGAGE_BIND in it.strings() }) clients += owner
    }
    val client = clients.singleOrNull() ?: throw PatchException("$PATCH: no unique Google Engage service client")
    // The gateway answers a Play services Task: the class itself through 14.45.0, R8's subclass of
    // it (`i5v0`) on 14.46.0.
    fun isTask(type: String) = type == GMS_TASK || classDefByOrNull(type)?.superclass == GMS_TASK
    val gateways = client.methods.mapNotNull { method -> method.engageServiceCheck(::isTask)?.let { method to it } }
    val (gateway, check) = gateways.singleOrNull() ?: throw PatchException("$PATCH: no unique Google Engage service gateway")
    val method = ImmutableMethod.of(gateway).toMutable()
    method.addInstructions(
        check.test,
        """
            invoke-static { v${check.register} }, $ANALYTICS->engageService(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v${check.register}
            check-cast v${check.register}, ${check.type}
        """,
    )
    return PrivacyMethodEdit(gateway.identity(), ImmutableMethod.of(method))
}

/** An instance read of the service field, its null test, then Engage's unavailable exception. */
private fun Method.engageServiceCheck(isTask: (String) -> Boolean): EngageServiceCheck? {
    if (!isTask(returnType) || AccessFlags.STATIC.isSet(accessFlags)) return null
    val body = implementation ?: return null
    val receiver = body.registerCount - parameterTypes.sumOf { if (it.toString() in setOf("J", "D")) 2 else 1 } - 1
    val instructions = body.instructions.toList()
    val reads = instructions.indices.filter { at ->
        val read = instructions[at]
        val test = instructions.getOrNull(at + 1)
        val refusal = instructions.getOrNull(at + 2)
        read.opcode == Opcode.IGET_OBJECT && (read as TwoRegisterInstruction).registerB == receiver &&
            test?.opcode == Opcode.IF_NEZ && (test as OneRegisterInstruction).registerA == read.registerA &&
            refusal?.opcode == Opcode.NEW_INSTANCE && (refusal as ReferenceInstruction).reference.toString() == ENGAGE_UNAVAILABLE
    }
    val at = reads.singleOrNull() ?: return null
    val register = (instructions[at] as TwoRegisterInstruction).registerA
    val field = (instructions[at] as ReferenceInstruction).reference as FieldReference
    // The hook call uses the four-bit register form.
    if (register > 15 || !field.type.startsWith('L')) return null
    return EngageServiceCheck(at + 1, register, field.type)
}
