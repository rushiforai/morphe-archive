package io.github.michalzembron.patches.googlenews

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.getAllClassesWithStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Attr
import org.w3c.dom.Element
import org.w3c.dom.NodeList

/*
 * Based on sabopura/sabopura-morphe-patches v1.20.0, a rewrite of "GmsCore support" from
 * docbt/patched-up 1.10.0 (both GPLv3), aligned with Morphe's shared GmsCore support.
 *
 * The app gets its own package name, so it installs next to the stock app, and talks to Morphe
 * MicroG 8.0 or newer (app.morphe.android.gms) instead of Google Play services. MicroG 7 and older
 * (app.revanced.android.gms) is a separate app that the patched app does not use.
 */

private const val MICROG_VENDOR = "app.morphe"
private const val MICROG_PACKAGE = "$MICROG_VENDOR.android.gms"

// Fixed instead of a "packageName" option: Morphe Manager marks an app as a clone when the user
// selects a patch with that option, though this rename is only what MicroG support needs.
private const val PATCHED_PACKAGE = "$GOOGLE_NEWS_PACKAGE.morphe"

private const val PATCHED_UP_SIGNATURE = "24bb24c05e47e0aefa68a58a766179d9b613a600"
private const val GOOGLE_NEWS_SIGNATURE = "38918a453d07199354f8b19af05ec6562ced5788"
private const val ANDROID_ID_ERROR = "Failed to get android ID."
private const val STRING_TYPE = "Ljava/lang/String;"
private const val GET_PACKAGE_NAME = "Landroid/content/Context;->getPackageName()Ljava/lang/String;"

private val SHA1_PATTERN = Regex("^[0-9a-f]{40}$")

private object GooglePlayUtilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("L", "I"),
    strings = listOf("This should never happen.", "MetadataValueReader", "com.google.android.gms"),
)

private object ServiceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available"),
)

@Suppress("unused")
val googleNewsGmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Renames the app and routes Google sign-in through Morphe MicroG 8.0 or newer " +
        "instead of Google Play Services, so the patched app installs next to the stock app.",
) {
    compatibleWith(GOOGLE_NEWS)

    val spoofedSignature by stringOption(
        key = "spoofedSignature",
        default = PATCHED_UP_SIGNATURE,
        values = mapOf(
            "docbt/patched-up value (reported working)" to PATCHED_UP_SIGNATURE,
            "Google News signing certificate" to GOOGLE_NEWS_SIGNATURE,
        ),
        title = "Spoofed signature",
        description = "Certificate SHA-1 that MicroG reports for this app. Try the Google News " +
            "certificate if sign-in fails on a fresh install.",
        required = true,
    ) { it != null && SHA1_PATTERN.matches(it) }

    execute {
        renameManifest(spoofedSignature!!)
        renameContentAuthority()
        disablePlayServicesChecks()
        reportStockPackageToGnp()
        rewriteGmsStrings()
    }
}

/**
 * Renames the package with its provider authorities and app-defined permissions (the stock names
 * make installation next to the stock app fail with DUPLICATE_PERMISSION), moves c2dm names to
 * MicroG, makes MicroG visible on Android 11+ and tells MicroG which app to spoof.
 */
private fun renameManifest(spoofedSignature: String) = document("AndroidManifest.xml").use { manifest ->
    val root = manifest.documentElement
    if (root.getAttribute("package") != GOOGLE_NEWS_PACKAGE) {
        throw PatchException("Manifest package is not $GOOGLE_NEWS_PACKAGE; is another package rename applied?")
    }
    root.setAttribute("package", PATCHED_PACKAGE)

    manifest.getElementsByTagName("*").elements().flatMap { it.attributeList() }.forEach { attribute ->
        val renamed = renamedManifestValue(attribute.name, attribute.value)
        if (renamed != attribute.value) attribute.value = renamed
    }

    val queries = manifest.getElementsByTagName("queries").elements().firstOrNull()
        ?: throw PatchException("Manifest has no <queries>")
    queries.appendChild(manifest.createElement("package").apply { setAttribute("android:name", MICROG_PACKAGE) })

    val application = manifest.getElementsByTagName("application").elements().single()
    mapOf(
        "$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME" to GOOGLE_NEWS_PACKAGE,
        "$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE" to spoofedSignature,
    ).forEach { (name, value) ->
        application.appendChild(
            manifest.createElement("meta-data").apply {
                setAttribute("android:name", name)
                setAttribute("android:value", value)
            },
        )
    }
}

private fun renamedManifestValue(attribute: String, value: String): String {
    val isAppDefinedPermission = value.startsWith("$GOOGLE_NEWS_PACKAGE.permission.") ||
        value == "$GOOGLE_NEWS_PACKAGE.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
    val isAuthority = attribute == "android:authorities" &&
        (value == GOOGLE_NEWS_PACKAGE || value.startsWith("$GOOGLE_NEWS_PACKAGE."))
    val renamed = if (isAppDefinedPermission || isAuthority) PATCHED_PACKAGE + value.removePrefix(GOOGLE_NEWS_PACKAGE) else value
    return renamed.replace("com.google.android.c2dm", "$MICROG_VENDOR.android.c2dm")
}

/** The content provider matches URIs against this string, not against the manifest. */
private fun renameContentAuthority() = document("res/values/strings.xml").use { strings ->
    val contentAuthority = strings.getElementsByTagName("string").elements()
        .singleOrNull { it.getAttribute("name") == "content_authority" }
        ?: throw PatchException("String resource content_authority not found")
    if (contentAuthority.textContent.trim() != GOOGLE_NEWS_PACKAGE) {
        throw PatchException("Unexpected content_authority: ${contentAuthority.textContent}")
    }
    contentAuthority.textContent = PATCHED_PACKAGE
}

/** Reports "no Play services" (version 0) and never throws for a missing Play services install. */
private fun disablePlayServicesChecks() {
    GooglePlayUtilityFingerprint.method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """,
    )
    ServiceCheckFingerprint.method.addInstruction(0, "return-void")
}

/**
 * GnpSdk (Google Notifications Platform) puts Context.getPackageName() into the messages it sends
 * to Google's servers, which must name the stock app, as MicroG does for push messages. Its
 * obfuscated request builders are the classes that also read the Android ID, inline or through the
 * class that logs "Failed to get android ID.".
 */
private fun reportStockPackageToGnp() {
    val androidIdReaders = classDefByStrings(ANDROID_ID_ERROR).map { it.type }.toSet()
    if (androidIdReaders.isEmpty()) throw PatchException("GnpSdk Android ID reader not found")

    val builders = buildList {
        classDefForEach { classDef ->
            val methods = classDef.methods
            if (methods.any { it.readsAndroidId(androidIdReaders) } && methods.any { it.packageNameFields().isNotEmpty() }) {
                add(classDef)
            }
        }
    }
    if (builders.isEmpty()) throw PatchException("GnpSdk request builders not found")

    val replaced = builders.sumOf { classDef ->
        mutableClassDefBy(classDef).methods.sumOf { method ->
            method.packageNameFields().onEach { method.replaceWithString(it, GOOGLE_NEWS_PACKAGE) }.size
        }
    }
    logger.info("GmsCore: GnpSdk reports $GOOGLE_NEWS_PACKAGE in $replaced fields of ${builders.joinToString { it.type }}")
}

/** Whether the method logs the Android ID error itself or calls a method of a class that does. */
private fun Method.readsAndroidId(androidIdReaders: Set<String>) =
    implementation?.instructions?.any { instruction ->
        when (val reference = (instruction as? ReferenceInstruction)?.reference) {
            is StringReference -> reference.string == ANDROID_ID_ERROR
            is MethodReference -> reference.definingClass in androidIdReaders
            else -> false
        }
    } == true

/**
 * Indices of the move-result-object instructions that receive Context.getPackageName() and pass it,
 * after a null check, to a setter that takes a String: a message field rather than local use.
 */
private fun Method.packageNameFields(): List<Int> {
    val instructions = implementation?.instructions?.toList() ?: return emptyList()
    return (1 until instructions.size - 2).filter {
        instructions[it - 1].isGetPackageName() &&
            instructions[it].opcode == Opcode.MOVE_RESULT_OBJECT &&
            instructions[it + 1].methodReference()?.name == "getClass" &&
            instructions[it + 2].methodReference()?.parameterTypes?.firstOrNull() == STRING_TYPE
    }
}

private fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.isGetPackageName() =
    opcode == Opcode.INVOKE_VIRTUAL && methodReference()?.toString() == GET_PACKAGE_NAME

/** Points GMS permissions, actions, authorities and content URIs in the bytecode at MicroG. */
private fun rewriteGmsStrings() {
    val replaced = getAllClassesWithStrings()
        // mutableClassDefBy() is expensive, so only classes that need changes are copied.
        .filter { classDef -> classDef.methods.any { it.gmsStrings().isNotEmpty() } }
        .sumOf { classDef ->
            mutableClassDefBy(classDef).methods.sumOf { method ->
                method.gmsStrings().onEach { (index, rewritten) -> method.replaceWithString(index, rewritten) }.size
            }
        }
    if (replaced == 0) throw PatchException("No GMS identifiers found to rewrite")
    logger.info("GmsCore: rewrote $replaced GMS strings")
}

/** Replaces the instruction at [index] with a const-string that loads [value] into the same register. */
private fun MutableMethod.replaceWithString(index: Int, value: String) {
    val register = getInstruction<OneRegisterInstruction>(index).registerA
    replaceInstruction(index, BuilderInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(value)))
}

/** Index and MicroG counterpart of every GMS identifier string the method loads. */
private fun Method.gmsStrings(): List<Pair<Int, String>> =
    implementation?.instructions?.mapIndexedNotNull { index, instruction ->
        val string = ((instruction as? Instruction21c)?.reference as? StringReference)?.string
        string?.let(::rewrittenGmsString)?.let { index to it }
    }.orEmpty()

/** The MicroG counterpart of a GMS identifier, or null when [value] is not one. */
private fun rewrittenGmsString(value: String): String? = when {
    value == "com.google" || value == "com.google.android.gms" ||
        value in PERMISSIONS || value in ACTIONS || value in AUTHORITIES ->
        value.replace("com.google", MICROG_VENDOR)

    value == "subscribedfeeds" -> "$MICROG_VENDOR.subscribedfeeds"

    value.startsWith("content://subscribedfeeds") ->
        value.replace("content://subscribedfeeds", "content://$MICROG_VENDOR.subscribedfeeds")

    value.startsWith("content://") -> AUTHORITIES
        .firstOrNull { value.startsWith("content://$it") }
        ?.let { value.replaceFirst("content://$it", "content://${it.replace("com.google", MICROG_VENDOR)}") }

    else -> null
}

private fun NodeList.elements(): List<Element> = (0 until length).map { item(it) as Element }

private fun Element.attributeList(): List<Attr> = (0 until attributes.length).map { attributes.item(it) as Attr }
