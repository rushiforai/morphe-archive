package me.toidicakhia.patches.locket.fixes

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.hexToByteArray

/** Bundled `android_auth_config` default in the untouched 1.247.3 bundle. */
private const val ANDROID_AUTH_CONFIG_STRING_ID = 1066

/**
 * Hermes bytecode of `androidAuthConfig()` in Locket 1.247.3:
 *
 *   GetEnvironment r0
 *   LoadFromEnvironment r0, r0, 2
 *   GetByIdShort r1, r0, 1, "default"
 *   LoadConstUndefined r0
 *   Call1 r2, r1, r0
 *   GetById r1, r2, 2, "getString"
 *   LoadConstString r0, "android_auth_config"
 *   Call2 r0, r1, r2, r0
 *   Ret r0
 *
 * The getter feeds `parseAuthConfig()`, which decides which auth methods the
 * login screen offers. Locket's bundled default is email-first, but Remote
 * Config can replace it with a phone-only layout after install, which removes
 * the "Use email instead" button. The patched getter returns the bundled
 * default instead, so email sign-in and sign-up stay available.
 */
private val ANDROID_AUTH_CONFIG_GETTER =
    "2900002e000002360100015c760051020100370102028894730060b853000102005c00".hexToByteArray()

internal val locketEmailLoginCodePatch = resourcePatch(
    description = "Pins Locket's auth layout to its bundled email-first config."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    // Runs in finalize so the Gold badge patch still sees the untouched bundle.
    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val defaultConfig = bytecode.hermesStringValue(ANDROID_AUTH_CONFIG_STRING_ID)
        if (!defaultConfig.contains("\"create_account_auth_type_config\": \"email\"") ||
            !defaultConfig.contains("\"sign_in_auth_type_config\": \"email_primary_phone_secondary\"")
        ) {
            throw PatchException(
                "The bundled android_auth_config does not offer email login in $HERMES_BUNDLE_PATH."
            )
        }

        val getter = HermesBytecodeBuilder().apply {
            loadConstString(0, ANDROID_AUTH_CONFIG_STRING_ID)
            ret(0)
        }.build()
        bytecode.replaceHermesFunctionBody(
            pattern = ANDROID_AUTH_CONFIG_GETTER,
            replacement = getter,
            label = "androidAuthConfig()"
        )

        bundle.writeBytes(bytecode)
    }
}

/**
 * Keeps email sign-in and sign-up visible even when Locket's Remote Config
 * selects a phone-only auth layout.
 */
@Suppress("unused")
val locketEmailLoginPatch = resourcePatch(
    name = "Show email login",
    description = "Keeps the email sign-in and sign-up options visible even when Locket's " +
        "Remote Config selects a phone-only login screen. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FIXES)
    dependsOn(locketEmailLoginCodePatch)
}
