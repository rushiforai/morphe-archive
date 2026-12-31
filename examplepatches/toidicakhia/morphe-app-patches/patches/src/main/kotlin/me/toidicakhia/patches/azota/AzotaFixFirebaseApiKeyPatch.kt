package me.toidicakhia.patches.azota

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches Azota Student 9.7.3 shipping the redacted Firebase API key placeholder
 * `***REMOVED***` in `google_api_key` and in the Dart snapshot. Firebase Auth's request
 * URL builder concatenates `?key=` with the key from FirebaseOptions; substituting the
 * real project key there restores Google Sign-In (`verifyAssertion` HTTP 200 instead of
 * `API_KEY_INVALID`). When the app already embeds a real key (9.7.2) the placeholder
 * check never matches and the method is untouched.
 */
@Suppress("unused")
val azotaFixFirebaseApiKeyPatch = patch(
    name = "Fix Firebase API key",
    description = "Restores Google Sign-In on Azota Student 9.7.3, whose published APK ships the redacted placeholder \"***REMOVED***\" instead of the Firebase API key: replaces that placeholder with the real project key when Firebase Auth builds its ?key= request URL.",
    default = true,
) {
    compatibleWith(AzotaConstants.COMPATIBILITY)
    dependsOn(azotaPairIpBypassPatch)

    val firebaseApiKey by stringOption(
        key = "firebaseApiKey",
        default = AzotaConstants.FIREBASE_PROJECT_API_KEY,
        title = "Firebase API key",
        description = "Firebase project API key used only when the app ships the redacted \"***REMOVED***\" placeholder. " +
            "Defaults to the key embedded in Azota Student 9.7.2 (same Firebase project).",
        required = true,
        validator = { isValidFirebaseApiKey(it) },
    )

    execute {
        val apiKey = firebaseApiKey?.trim().orEmpty()
        if (!isValidFirebaseApiKey(apiKey)) {
            throw PatchException("The Firebase API key must contain only letters, digits, '-' and '_' (20+ characters).")
        }
        val method = FirebaseAuthKeyUrlBuilderFingerprint.match().method
        injectFirebaseApiKeyOverride(method, AzotaConstants.REDACTED_FIREBASE_API_KEY, apiKey)
    }
}

internal val FIREBASE_API_KEY_REGEX = Regex("^[A-Za-z0-9_-]{20,}$")

internal fun isValidFirebaseApiKey(value: String?): Boolean =
    value == null || FIREBASE_API_KEY_REGEX.matches(value.trim())

/**
 * Prepends a placeholder check to [method] (the Firebase Auth URL builder taking
 * `(path, apiKey)`). When the `apiKey` argument equals [placeholder], it is replaced
 * with [apiKey] before the original body builds `<base><path>?key=<apiKey>`.
 */
internal fun injectFirebaseApiKeyOverride(
    method: MutableMethod,
    placeholder: String,
    apiKey: String,
) {
    val implementation = method.implementation
        ?: throw PatchException("${method.definingClass}->${method.name} has no implementation.")
    if (method.parameterTypes.size != 2 ||
        method.parameterTypes[0] != "Ljava/lang/String;" ||
        method.parameterTypes[1] != "Ljava/lang/String;" ||
        method.returnType != "Ljava/lang/String;" ||
        AccessFlags.STATIC.isSet(method.accessFlags)
    ) {
        throw PatchException(
            "Expected an instance (String, String) -> String Firebase URL builder, found " +
                "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}.",
        )
    }
    val parameterRegisters = 1 + method.parameterTypes.size
    val localRegisters = implementation.registerCount - parameterRegisters
    if (localRegisters < 1) {
        throw PatchException(
            "Firebase URL builder ${method.definingClass}->${method.name} has no local register for the API key check " +
                "(registerCount=${implementation.registerCount}).",
        )
    }
    method.addInstructions(
        0,
        """
            const-string v0, "$placeholder"
            invoke-static {p2, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
            move-result v0
            if-eqz v0, :azota_firebase_api_key_ok
            const-string p2, "$apiKey"
            :azota_firebase_api_key_ok
            nop
        """.trimIndent(),
    )
}
