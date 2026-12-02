package app.badfella.patches.tvbrowser

import app.badfella.patches.util.commitAll
import app.badfella.patches.util.loadDexHandles
import app.badfella.patches.util.resolveUniqueClass
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.immutable.instruction.*
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.security.MessageDigest
import org.w3c.dom.Element

private val browser = Compatibility(
    name = "Browser", packageName = "com.internet.tvbrowser",
    description = "Android TV and mobile; reviewed on 2.18.3 build 523. Preserves ARMv7 and ARM64 native libraries.",
    apkFileType = ApkFileType.APKM,
)

private fun id(method: Method) = "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"

// Resolve references in a one-method DEX so pool renumbering and line-table changes are tolerated.
private fun fingerprint(method: Method): String {
    val body = checkNotNull(method.implementation)
    val copy = ImmutableMethod(method.definingClass, method.name, method.parameters, method.returnType,
        method.accessFlags, method.annotations, method.hiddenApiRestrictions,
        ImmutableMethodImplementation(body.registerCount, body.instructions, body.tryBlocks, emptyList()))
    val cls = ImmutableClassDef(method.definingClass, 1, "Ljava/lang/Object;", emptyList(), null,
        emptyList(), emptyList(), listOf(copy))
    val store = MemoryDataStore()
    DexPool.writeTo(store, ImmutableDexFile(Opcodes.getDefault(), listOf(cls)))
    return MessageDigest.getInstance("SHA-256").digest(store.data)
        .joinToString("") { "%02x".format(it) }
}

private fun replacement(method: Method, mode: String): Method {
    val original = checkNotNull(method.implementation)
    val instructions: List<Instruction> = when (mode) {
        "pro-read" -> original.instructions.toMutableList().also { code ->
            val calls = code.indices.filter { index ->
                (code[index] as? ReferenceInstruction)?.reference.toString() ==
                    "Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z"
            }
            check(calls.size == 1)
            val index = calls.single() + 1
            check(code[index].opcode == Opcode.MOVE_RESULT)
            code[index] = ImmutableInstruction11n(Opcode.CONST_4,
                (code[index] as OneRegisterInstruction).registerA, 1)
        }
        "pro-write" -> original.instructions.toMutableList().also { code ->
            check(code.first().opcode == Opcode.SGET_OBJECT && original.registerCount == 7)
            // Replace the unused two-unit context read with an equal-size write to the Boolean argument.
            code[0] = ImmutableInstruction21s(Opcode.CONST_16, 6, 1)
        }
        "void" -> listOf(ImmutableInstruction10x(Opcode.RETURN_VOID))
        "false", "null" -> listOf(ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
            ImmutableInstruction11x(if (mode == "false") Opcode.RETURN else Opcode.RETURN_OBJECT, 0))
        "unit", "boxed-false" -> listOf(
            ImmutableInstruction21c(Opcode.SGET_OBJECT, 0,
                if (mode == "unit") ImmutableFieldReference("Lcf8;", "a", "Lcf8;")
                else ImmutableFieldReference("Ljava/lang/Boolean;", "FALSE", "Ljava/lang/Boolean;")),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0))
        else -> error("Unknown Browser method contract: $mode")
    }
    return ImmutableMethod(method.definingClass, method.name, method.parameters, method.returnType,
        method.accessFlags, method.annotations, method.hiddenApiRestrictions,
        ImmutableMethodImplementation(original.registerCount, instructions,
            if (mode.startsWith("pro-")) original.tryBlocks else emptyList(),
            if (mode.startsWith("pro-")) original.debugItems else emptyList()))
}

private fun ResourcePatchContext.editBrowser(group: String) {
    val contracts = checkNotNull(object {}.javaClass.getResourceAsStream("/tvbrowser-methods.txt"))
        .bufferedReader().use { it.readLines() }.filter { it.startsWith("$group\t") }
        .map { it.split('\t') }
    check(contracts.isNotEmpty())
    val dexes = loadDexHandles(this)
    for ((descriptor, entries) in contracts.groupBy { it[1].substringBefore("->") }) {
        val (handle, cls) = dexes.resolveUniqueClass(descriptor)
        val expected = entries.associateBy { it[1] }
        val seen = mutableSetOf<String>()
        val methods = cls.methods.map { method ->
            val contract = expected[id(method)] ?: return@map method
            check(seen.add(id(method)) && fingerprint(method) == contract[3]) {
                "Browser method changed: ${id(method)}; this APK needs review (reviewed on 2.18.3 build 523)"
            }
            replacement(method, contract[2])
        }
        check(seen == expected.keys) { "Missing Browser methods in $descriptor; this APK needs review" }
        handle.replaceClass(cls, ImmutableClassDef(cls.type, cls.accessFlags, cls.superclass, cls.interfaces,
            cls.sourceFile, cls.annotations, cls.fields, methods))
    }
    dexes.commitAll()
}

@Suppress("unused")
val tvBrowserPremiumPatch = resourcePatch(
    name = "Browser TV local premium",
    description = "Enables the local premium state on startup and billing refresh. Does not grant remote subscriptions or VPN access.",
) {
    compatibleWith(browser)
    execute { editBrowser("premium") }
}

@Suppress("unused")
val tvBrowserAdsPatch = resourcePatch(
    name = "Browser TV remove ads",
    description = "Disables custom-ad requests, home-banner loading and Whale video-ad eligibility. Reviewed on 2.18.3 build 523. Website ads are controlled by the browser's own ad blocker.",
) {
    compatibleWith(browser)
    execute { editBrowser("ads") }
}

@Suppress("unused")
val tvBrowserTrackingPatch = resourcePatch(
    name = "Browser TV disable tracking",
    description = "Disables first-party usage uploads, Firebase Analytics, and Crashlytics reporting while keeping core browser services.",
) {
    compatibleWith(browser)
    execute {
        editBrowser("tracking")
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as Element
            val flags = mapOf(
                "firebase_analytics_collection_deactivated" to "true",
                "firebase_analytics_collection_enabled" to "false",
                "google_analytics_adid_collection_enabled" to "false",
                "firebase_crashlytics_collection_enabled" to "false",
                "firebase_performance_collection_deactivated" to "true",
                "firebase_data_collection_default_enabled" to "false",
            )
            for ((name, value) in flags) {
                val nodes = app.getElementsByTagName("meta-data")
                val matches = (0 until nodes.length).map { nodes.item(it) as Element }
                    .filter { it.parentNode == app && it.getAttribute("android:name") == name }
                check(matches.size <= 1) { "Duplicate Browser metadata: $name" }
                val node = matches.singleOrNull() ?: (doc.createElement("meta-data").also { app.appendChild(it) })
                node.setAttribute("android:name", name)
                node.setAttribute("android:value", value)
            }
            val components = setOf(
                "com.google.android.gms.measurement.AppMeasurementReceiver",
                "com.google.android.gms.measurement.AppMeasurementService",
                "com.google.android.gms.measurement.AppMeasurementJobService",
                "com.google.firebase.sessions.SessionLifecycleService",
                "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
                "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
                "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
            )
            val found = mutableSetOf<String>()
            for (tag in listOf("service", "receiver")) {
                val nodes = app.getElementsByTagName(tag)
                for (index in 0 until nodes.length) {
                    val node = nodes.item(index) as Element
                    val name = node.getAttribute("android:name")
                    if (name in components) {
                        check(found.add(name)) { "Duplicate Browser component: $name" }
                        node.setAttribute("android:enabled", "false")
                    }
                }
            }
            check(found == components) { "Browser telemetry components changed; this APK needs review" }
            val permissions = doc.getElementsByTagName("uses-permission")
            for (index in permissions.length - 1 downTo 0) {
                val node = permissions.item(index) as Element
                if (node.getAttribute("android:name") in setOf("com.google.android.gms.permission.AD_ID",
                        "android.permission.ACCESS_ADSERVICES_ATTRIBUTION", "android.permission.ACCESS_ADSERVICES_AD_ID",
                        "android.permission.AD_SERVICES_CONFIG")) node.parentNode.removeChild(node)
            }
        }
    }
}
