package xyz.urro.amazon

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.AMAZON_IN_COMPATIBILITY
import app.template.patches.shared.Constants.AMAZON_SHOPPING_COMPATIBILITY
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val SIGN_IN = "Lxyz/urro/amazon/SignIn;"
private const val MAP = "Lcom/amazon/identity/"
private const val CONTEXT = "Landroid/content/Context;"
private const val JSON = "Lorg/json/JSONObject;"
private const val STRING = "Ljava/lang/String;"

/** Must stay in step with SignIn.APP_NAME_FIELDS. */
private val APP_NAME_FIELDS = setOf(
    "app_name", "package", "ApplicationName", "appIdentifier", "platformIdentifier",
    "token_app_id", "calling_package_name", "appType",
)

/** Requests a sign-in cannot do without, each recognised by names that Amazon's servers define. */
private val REQUIRED_REQUESTS = mapOf(
    "sign-in page metadata" to setOf("package", "app_sms_hash", "map_version"),
    "device registration" to setOf("app_name", "registration_data"),
    "device details" to setOf("ApplicationName", "ApplicationVersion"),
)
private const val FORM_FIELD_WARNING = "' has <null> value, will not append parameter to query string."
private const val SMS_HASH_WARNING = "Unable to calculate hash."

private const val PROVIDER_PREFIX = "com.amazon.identity.auth.device.MapInfoProvider."
private const val ANDROID = "http://schemas.android.com/apk/res/android"
private val PERMISSION_REFERENCES = listOf("permission", "readPermission", "writePermission")

private val Instruction.reference get() = (this as? ReferenceInstruction)?.reference
private val Method.strings
    get() = implementation?.instructions?.mapNotNull { (it.reference as? StringReference)?.string }?.toSet().orEmpty()

/** The same call on the extension, with the receiver as its first argument. */
private fun Instruction.redirected(call: MethodReference, receiver: String): String {
    val parameters = call.parameterTypes.joinToString("")
    val target = "$SIGN_IN->${call.name}($receiver$parameters)${call.returnType}"
    return when (this) {
        is RegisterRangeInstruction ->
            "invoke-static/range {v$startRegister .. v${startRegister + registerCount - 1}}, $target"
        is FiveRegisterInstruction ->
            listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
                .joinToString(", ", "invoke-static {", "}, $target") { "v$it" }
        else -> error("Unexpected call format for ${call.name}")
    }
}

private fun MethodReference.isJsonPut() =
    (name == "put" || name == "putOpt") && returnType == JSON &&
        parameterTypes.map { it.toString() } == listOf(STRING, "Ljava/lang/Object;")

private fun MethodReference.isGuardedBroadcast() =
    definingClass == CONTEXT && returnType == "V" && when (name) {
        "sendBroadcast" -> parameterTypes.size == 2
        "sendBroadcastAsUser" -> parameterTypes.size == 3
        "sendOrderedBroadcast" -> parameterTypes.size == 7
        "sendOrderedBroadcastAsUser" -> parameterTypes.size == 8
        else -> false
    }

/**
 * Renaming an app rewrites the permissions it declares and its provider names, but not what refers to them.
 * This runs in a finalizer of the first patch in name order, so it sees the manifest after any renaming.
 */
private val signInManifestPatch = resourcePatch {
    execute { }

    finalize {
        document("AndroidManifest.xml").use { repairRenamedManifest(it, packageMetadata.packageName) }
    }
}

internal fun repairRenamedManifest(document: Document, originalPackage: String) {
    val nodes = document.getElementsByTagName("*")
    val elements = (0 until nodes.length).map { nodes.item(it) as Element }
    fun Element.android(name: String) = getAttributeNS(ANDROID, name).ifEmpty { getAttribute("android:$name") }
    fun Element.android(name: String, value: String) = setAttributeNS(ANDROID, "android:$name", value)

    // Amazon's account library recognises its own provider by this prefix alone.
    val installedPackage = document.documentElement.getAttribute("package")
    elements.filter { it.tagName == "provider" }.forEach { provider ->
        val authorities = provider.android("authorities").split(';')
        val repaired = authorities.map {
            if (PROVIDER_PREFIX !in it || it.startsWith(PROVIDER_PREFIX)) it
            else "$PROVIDER_PREFIX$installedPackage.${it.substringAfter(PROVIDER_PREFIX)}"
        }
        if (repaired != authorities) provider.android("authorities", repaired.joinToString(";"))
    }

    // Exported components, one of which serves account tokens, would otherwise be guarded by a permission
    // that nothing declares, and that any other app could therefore declare and grant itself.
    val declared = elements.filter { it.tagName == "permission" }.map { it.android("name") }.toSet()
    fun renamed(permission: String): String? {
        if (permission.isEmpty() || permission in declared) return null
        val moved = if (permission.startsWith("$originalPackage.")) installedPackage + permission.removePrefix(originalPackage) else null
        return declared.singleOrNull { it == moved || it.endsWith("_$permission") || it.endsWith(".$permission") }
    }
    elements.forEach { element ->
        PERMISSION_REFERENCES.forEach { attribute ->
            renamed(element.android(attribute))?.let { element.android(attribute, it) }
        }
        if (element.tagName.startsWith("uses-permission")) renamed(element.android("name"))?.let { element.android("name", it) }
    }
}

// Patches run in name order and finalize in reverse, so this name has to sort before any that renames the app.
@Suppress("unused")
val amazonSignInPatch = bytecodePatch(
    name = "Amazon sign-in",
    description = "Lets you sign in to a copy of the app installed under another package name. " +
        "Use it together with a signature spoofing patch. Has no effect if the package name is unchanged.",
    default = true,
) {
    compatibleWith(AMAZON_SHOPPING_COMPATIBILITY, AMAZON_IN_COMPATIBILITY)
    dependsOn(signInManifestPatch)
    extendWith("extensions/amazon.mpe")

    execute {
        val requests = mutableListOf<Pair<String, String>>()
        val broadcasts = mutableListOf<Pair<String, String>>()
        val formFields = mutableListOf<Pair<String, String>>()
        val smsHashes = mutableListOf<Pair<String, String>>()
        val missing = REQUIRED_REQUESTS.keys.toMutableSet()

        classDefForEach { owner ->
            if (!owner.type.startsWith(MAP)) return@classDefForEach
            for (method in owner.methods) {
                val strings = method.strings
                val calls = method.implementation?.instructions?.mapNotNull { it.reference as? MethodReference } ?: continue
                val target = owner.type to method.toString()
                if (strings.any { it in APP_NAME_FIELDS } && calls.any { it.isJsonPut() }) {
                    requests += target
                    missing.removeAll { strings.containsAll(REQUIRED_REQUESTS.getValue(it)) }
                }
                if (calls.any { it.isGuardedBroadcast() }) broadcasts += target
                if (FORM_FIELD_WARNING in strings && method.parameterTypes.map { it.toString() } == listOf(STRING, STRING)) formFields += target
                if (SMS_HASH_WARNING in strings) smsHashes += target
            }
        }
        if (broadcasts.isEmpty()) missing += "account broadcasts"
        if (formFields.size != 1) missing += "cookie request"
        check(missing.isEmpty()) {
            "This version of the app signs in differently, so the sign-in fix can't be applied (not found: ${missing.joinToString()})."
        }

        fun mutable(target: Pair<String, String>) =
            mutableClassDefBy(target.first).methods.single { it.toString() == target.second }

        for (target in requests + broadcasts) {
            val method = mutable(target)
            method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
                val call = instruction.reference as? MethodReference ?: return@forEachIndexed
                val receiver = if (call.isJsonPut()) JSON else if (call.isGuardedBroadcast()) CONTEXT else return@forEachIndexed
                method.replaceInstruction(index, instruction.redirected(call, receiver))
            }
        }

        mutable(formFields.single()).addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $SIGN_IN->field($STRING$STRING)$STRING
                move-result-object p2
            """,
        )

        // This hash combines the name with the certificate, so it has to describe the same app as they do.
        for (target in smsHashes) {
            val method = mutable(target)
            method.implementation!!.instructions.toList().withIndex().reversed().forEach { (index, instruction) ->
                val field = instruction.reference as? FieldReference ?: return@forEach
                if (field.definingClass != "Landroid/content/pm/PackageInfo;" || field.name != "packageName") return@forEach
                val register = method.getInstruction<TwoRegisterInstruction>(index).registerA
                method.addInstructions(
                    index + 1,
                    """
                        invoke-static { v$register }, $SIGN_IN->reportedName($STRING)$STRING
                        move-result-object v$register
                    """,
                )
            }
        }

        mutableClassDefBy(SIGN_IN).methods.single { it.name == "originalPackageName" }.addInstructions(
            0,
            """
                const-string v0, "${packageMetadata.packageName}"
                return-object v0
            """,
        )
    }
}
