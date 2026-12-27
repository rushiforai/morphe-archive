package app.template.patches.daylio

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_DAYLIO
import app.template.patches.shared.patching.addOptionMarker
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import org.w3c.dom.Element

private const val MICROG_PACKAGE = "app.morphe.android.gms"
private const val MICROG_VENDOR = "app.morphe"
private const val DAYLIO_ORIGINAL_PACKAGE = "net.daylio"
private const val DAYLIO_ORIGINAL_SIGNER_SHA1 = "f3eac16eba4dd6048574cb20a6c275b2275ebfb8"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val BYTECODE_OWNER = "Lqt3;"
private const val BYTECODE_MARKER_PREFIX = "ginDaylioMicroGre174Options"
private const val MANIFEST_MARKER = "app.ginarena.daylio.MICROGRE_OPTIONS"
private const val CONFIGURATION = "v2"

/**
 * Daylio's embedded Play-services-auth library has its own sign-in hub. That
 * hub forwards the concrete sign-in action to Play services; GoogleAuthUtil's
 * token helper also addresses the auth component by package name and uses the
 * `com.google` Account type. These are the exact routes observed in Daylio
 * 1.74.0's DEX, not a wholesale rewrite of every GMS string in the app.
 */
private val daylioGmsRoutes = mapOf(
    "com.google" to MICROG_VENDOR,
    "com.google.android.gms" to MICROG_PACKAGE,
    "com.google.android.gms.auth.GOOGLE_SIGN_IN" to "$MICROG_VENDOR.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.api.signin.service.START" to
        "$MICROG_VENDOR.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.account.authapi.START" to
        "$MICROG_VENDOR.android.gms.auth.account.authapi.START",
)

private val requiredStockRoutes = daylioGmsRoutes.keys

private val spoofMetadata = mapOf(
    "$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME" to DAYLIO_ORIGINAL_PACKAGE,
    "$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE" to DAYLIO_ORIGINAL_SIGNER_SHA1,
    "app.revanced.MICROG_PACKAGE_NAME" to MICROG_PACKAGE,
)

private fun Element.android(name: String): String = getAttributeNS(ANDROID_NS, name)
private fun Element.setAndroid(name: String, value: String) = setAttributeNS(ANDROID_NS, "android:$name", value)

/** Manifest metadata and package visibility needed by the opt-in bytecode route. */
private val daylioMicroGreManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement ?: throw PatchException("Daylio MicroG-RE: manifest is missing")
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Daylio MicroG-RE: application element is missing")

            val markers = (0 until application.childNodes.length).mapNotNull { index ->
                val element = application.childNodes.item(index) as? Element ?: return@mapNotNull null
                element.takeIf { it.tagName == "meta-data" && it.android("name") == MANIFEST_MARKER }
            }
            if (markers.isNotEmpty()) {
                if (markers.size != 1 || markers.single().android("value") != CONFIGURATION) {
                    throw PatchException("Daylio MicroG-RE manifest marker conflicts with this patch; use the verified stock APK.")
                }
            } else {
                val gmsValuesAlreadyRouted = (0 until doc.getElementsByTagName("*").length).any { index ->
                    val element = doc.getElementsByTagName("*").item(index) as? Element ?: return@any false
                    val attrs = element.attributes ?: return@any false
                    (0 until attrs.length).any { attrs.item(it).nodeValue?.contains(MICROG_VENDOR) == true }
                }
                if (gmsValuesAlreadyRouted) {
                    throw PatchException("Daylio MicroG-RE manifest already contains an unrecognized route; use the verified stock APK.")
                }
                val marker = doc.createElement("meta-data")
                marker.setAndroid("name", MANIFEST_MARKER)
                marker.setAndroid("value", CONFIGURATION)
                application.appendChild(marker)
            }

            spoofMetadata.forEach { (name, value) ->
                val matching = (0 until application.childNodes.length).mapNotNull { index ->
                    val element = application.childNodes.item(index) as? Element ?: return@mapNotNull null
                    element.takeIf { it.tagName == "meta-data" && it.android("name") == name }
                }
                if (matching.size > 1 || (matching.isNotEmpty() && matching.single().android("value") != value)) {
                    throw PatchException("Daylio MicroG-RE metadata $name is conflicting; use the verified stock APK.")
                }
                if (matching.isEmpty()) {
                    val entry = doc.createElement("meta-data")
                    entry.setAndroid("name", name)
                    entry.setAndroid("value", value)
                    application.appendChild(entry)
                }
            }

            val queries = (0 until manifest.childNodes.length).mapNotNull { index ->
                val element = manifest.childNodes.item(index) as? Element ?: return@mapNotNull null
                element.takeIf { it.tagName == "queries" }
            }
            if (queries.size > 1) throw PatchException("Daylio MicroG-RE: multiple <queries> elements found")
            val query = queries.singleOrNull() ?: doc.createElement("queries").also {
                manifest.insertBefore(it, application)
            }
            val packageAlreadyListed = (0 until query.childNodes.length).any { index ->
                val element = query.childNodes.item(index) as? Element
                element?.tagName == "package" && element.android("name") == MICROG_PACKAGE
            }
            if (!packageAlreadyListed) {
                val entry = doc.createElement("package")
                entry.setAndroid("name", MICROG_PACKAGE)
                query.appendChild(entry)
            }
        }
    }
}

private fun Method.safeInstructions(): List<Instruction> = try {
    implementation?.instructions?.toList().orEmpty()
} catch (_: Throwable) {
    emptyList()
}

private fun Instruction.stringConstant(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    return ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
}

/** Replace a method body without accumulating unreachable instructions on repatch. */
private fun BytecodePatchContext.replaceBody(method: Method, registerCount: Int, smali: String) {
    val owner = mutableClassDefBy(method.definingClass)
    @Suppress("UNCHECKED_CAST")
    val methods = owner.methods as MutableSet<MutableMethod>
    val current = methods.singleOrNull { methodDescriptor(it) == methodDescriptor(method) }
        ?: throw PatchException("Daylio MicroG-RE: method ${method.definingClass}->${methodDescriptor(method)} is not unique")
    val replacement = ImmutableMethod(
        current.definingClass,
        current.name,
        current.parameters,
        current.returnType,
        current.accessFlags,
        current.annotations,
        current.hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            listOf(ImmutableInstruction10x(Opcode.NOP)),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()
    replacement.addInstructions(0, smali)
    replacement.removeInstruction(replacement.instructions.lastIndex)
    check(methods.remove(current)) { "Daylio MicroG-RE: could not replace ${current.definingClass}->${current.name}" }
    check(methods.add(replacement)) { "Daylio MicroG-RE: could not install replacement for ${current.definingClass}->${current.name}" }
}

private fun BytecodePatchContext.mutableClassDefBy(owner: String): ClassDef =
    classDefByOrNull(owner) ?: throw PatchException("Daylio MicroG-RE: required class $owner is missing")

private fun methodDescriptor(method: Method): String =
    method.name + "(" + method.parameterTypes.joinToString("") + ")" + method.returnType

private fun BytecodePatchContext.stockAvailabilityMethod(): Method {
    val cls = mutableClassDefBy(BYTECODE_OWNER)
    val matches = cls.methods.filter {
        methodDescriptor(it) == "b(ILandroid/content/Context;)I"
    }.toList()
    if (matches.size != 1) {
        throw PatchException("Daylio MicroG-RE: expected one bundled Play-services availability method in $BYTECODE_OWNER")
    }
    return matches.single()
}

/** Optional MicroG-RE support for the Daylio Drive backup/restore sign-in flow. */
@Suppress("unused")
val daylioMicroGreSupportPatch = bytecodePatch(
    name = "Google Drive backup through MicroG-RE",
    description = "Enables Daylio Google Drive sign-in and backup through Morphe MicroG RE 8+. Off by default; requires a Google account in MicroG RE.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DAYLIO)
    dependsOn(daylioMicroGreManifestPatch)

    execute {
        check(
            packageMetadata.packageName == DAYLIO_ORIGINAL_PACKAGE &&
                packageMetadata.versionName == "1.74.0" && packageMetadata.versionCode == "297",
        ) {
            "Daylio MicroG-RE supports only net.daylio 1.74.0 (297); got " +
                "${packageMetadata.packageName} ${packageMetadata.versionName} (${packageMetadata.versionCode})."
        }

        val owner = mutableClassDefBy(BYTECODE_OWNER)
        val existingMarkers = owner.methods.filter { it.name.startsWith(BYTECODE_MARKER_PREFIX) }
            .map { it.name }.toList()
        val expectedMarker = BYTECODE_MARKER_PREFIX + CONFIGURATION
        val availability = stockAvailabilityMethod()
        val instructions = availability.safeInstructions()
        val alreadyConfigured = existingMarkers == listOf(expectedMarker)

        if (existingMarkers.isNotEmpty() && !alreadyConfigured) {
            throw PatchException("Daylio MicroG-RE bytecode marker conflicts with this patch configuration.")
        }

        if (!alreadyConfigured) {
            if (instructions.isEmpty() || instructions.none { it.stringConstant() == "com.google.android.gms" } ||
                instructions.none { it.stringConstant()?.contains("signature is invalid") == true }) {
                throw PatchException("Daylio's Play-services availability check is not the verified 1.74.0 stock method.")
            }

            val seen = mutableSetOf<String>()
            val touched = mutableListOf<ClassDef>()
            classDefForEach { classDef ->
                if (classDef.methods.any { method ->
                        method.safeInstructions().any { instruction ->
                            val text = instruction.stringConstant()
                            if (text != null && text in requiredStockRoutes) seen.add(text)
                            text != null && text in daylioGmsRoutes
                        }
                    }) {
                    touched += classDef
                }
            }
            val missing = requiredStockRoutes - seen
            if (missing.isNotEmpty()) {
                throw PatchException("Daylio MicroG-RE could not locate expected auth routes: ${missing.joinToString()}")
            }

            var rewritten = 0
            for (classDef in touched) {
                val mutableClass = mutableClassDefBy(classDef.type)
                mutableClass.methods.toList().forEach { method ->
                    val methodInstructions = method.safeInstructions()
                    if (methodInstructions.isEmpty()) return@forEach
                    methodInstructions.forEachIndexed { index, instruction ->
                        val value = instruction.stringConstant() ?: return@forEachIndexed
                        val replacement = daylioGmsRoutes[value] ?: return@forEachIndexed
                        val register = (instruction as OneRegisterInstruction).registerA
                        val opcode = if (instruction.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                        method.replaceInstruction(index, "$opcode v$register, \"$replacement\"")
                        rewritten++
                    }
                }
            }
            if (rewritten < requiredStockRoutes.size) {
                throw PatchException("Daylio MicroG-RE rewrote only $rewritten strings; refusing a partial route.")
            }

            // The bundled checker validates Google's package signature. MicroG-RE
            // is intentionally a different package/signature, so the optional
            // MicroG mode treats the availability result as successful and lets
            // the subsequent GMS auth calls route to MicroG-RE.
            replaceBody(
                availability,
                registerCount = availability.implementation?.registerCount ?: 4,
                smali = "const/4 v0, 0x0\nreturn v0",
            )
            addOptionMarker(BYTECODE_OWNER, expectedMarker)
            println("Daylio MicroG-RE: rewrote $rewritten verified GMS strings and bypassed the bundled package/signature availability gate.")
        } else {
            println("Daylio MicroG-RE: matching bytecode marker found; route and availability edits are already present.")
        }
    }
}
