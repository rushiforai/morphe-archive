/*
 * Copyright © 2026 hxreborn
 * Copyright © 2026 HaiGH-Space
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches (extensions/shared/.../gms/GmsCoreSignIn.java).
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package com.nth.patches.extension.microg

import android.accounts.Account
import android.accounts.AccountManager
import android.accounts.AccountManagerCallback
import android.accounts.AccountManagerFuture
import android.accounts.OperationCanceledException
import android.app.Activity
import android.app.Fragment
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Toast
import org.json.JSONObject
import java.lang.reflect.Constructor
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executor
import java.util.regex.Pattern

@Suppress("unused")
object GmsCoreSignIn {
    private const val TAG = "GmsCoreSignIn"
    private const val MARKER = '\u0001'
    private val MARKED_FIELD = Pattern.compile("(\\w+)=$MARKER(\\d+)$MARKER")
    private const val TYPE_GOOGLE_ID_TOKEN_CREDENTIAL =
        "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"
    private const val KEY_SERVER_CLIENT_ID =
        "com.google.android.libraries.identity.googleid.BUNDLE_KEY_SERVER_CLIENT_ID"
    private const val KEY_SIWG_SERVER_CLIENT_ID =
        "com.google.android.libraries.identity.googleid.siwg.BUNDLE_KEY_SERVER_CLIENT_ID"
    private const val KEY_ID = "com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID"
    private const val KEY_ID_TOKEN = "com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID_TOKEN"
    private const val KEY_DISPLAY_NAME = "com.google.android.libraries.identity.googleid.BUNDLE_KEY_DISPLAY_NAME"
    private const val KEY_GIVEN_NAME = "com.google.android.libraries.identity.googleid.BUNDLE_KEY_GIVEN_NAME"
    private const val KEY_FAMILY_NAME = "com.google.android.libraries.identity.googleid.BUNDLE_KEY_FAMILY_NAME"
    private const val KEY_PROFILE_PICTURE_URI =
        "com.google.android.libraries.identity.googleid.BUNDLE_KEY_PROFILE_PICTURE_URI"

    /**
     * Handles androidx.credentials Google ID requests directly via MicroG's
     * AccountManager token flow, bypassing IdentityCredentialApi and HiddenActivity.
     *
     * Returns true if the request contained a Google ID serverClientId and was handled.
     */
    @JvmStatic
    fun tryGetGoogleIdCredential(
        context: Context,
        request: Any,
        executor: Executor,
        callback: Any,
    ): Boolean {
        val serverClientId = extractServerClientId(request) ?: return false
        val activity = findActivity(context) ?: return false

        if (!MicroG.isInstalled(activity)) {
            Toast.makeText(activity, MicroG.signInRequirement(), Toast.LENGTH_LONG).show()
            deliverCredentialError(executor, callback, false, "${MicroG.label()} is not installed")
            return true
        }

        val accountType = MicroG.accountType()
        val authTokenType = "audience:server:client_id:$serverClientId"
        val accountManager = AccountManager.get(activity)
        val visibleAccounts = try {
            accountManager.getAccountsByType(accountType)
        } catch (_: Throwable) {
            emptyArray()
        }

        if (visibleAccounts.size == 1) {
            accountManager.getAuthToken(
                visibleAccounts[0],
                authTokenType,
                null,
                true,
                CredentialTokenCallback(activity, executor, callback),
                null,
            )
        } else {
            launchAccountPicker(activity, accountType, authTokenType, executor, callback)
        }
        return true
    }

    private const val PICKER_TAG = "microg_account_picker"
    private const val PICKER_REQUEST_CODE = 0x4D47

    private fun launchAccountPicker(
        activity: Activity,
        accountType: String,
        authTokenType: String,
        executor: Executor,
        callback: Any,
    ) {
        activity.runOnUiThread {
            try {
                @Suppress("DEPRECATION")
                val fm = activity.fragmentManager
                val existing = fm.findFragmentByTag(PICKER_TAG)
                val tx = fm.beginTransaction()
                if (existing != null) tx.remove(existing)
                val picker = AccountPickerFragment().apply {
                    this.pendingAccountType = accountType
                    this.pendingAuthTokenType = authTokenType
                    this.pendingExecutor = executor
                    this.pendingCallback = callback
                }
                tx.add(picker, PICKER_TAG).commitAllowingStateLoss()
            } catch (t: Throwable) {
                Log.e(TAG, "Failed to launch account picker", t)
                deliverCredentialError(executor, callback, false, t.message ?: "Failed to open account picker")
            }
        }
    }

    @Suppress("DEPRECATION")
    class AccountPickerFragment : Fragment() {
        var pendingAccountType: String? = null
        var pendingAuthTokenType: String? = null
        var pendingExecutor: Executor? = null
        var pendingCallback: Any? = null
        private var launched = false

        override fun onAttach(context: Context) {
            super.onAttach(context)
            maybeStartPicker()
        }

        override fun onStart() {
            super.onStart()
            maybeStartPicker()
        }

        private fun maybeStartPicker() {
            if (launched) return
            val accountType = pendingAccountType ?: return
            if (!isAdded) return
            launched = true
            try {
                val microGPackage = MicroG.packageName()
                val microGPicker = Intent("$microGPackage.common.account.CHOOSE_ACCOUNT").apply {
                    `package` = microGPackage
                    putExtra("allowableAccountTypes", arrayOf(accountType))
                }
                val intent = if (microGPicker.resolveActivity(activity.packageManager) != null) {
                    microGPicker
                } else {
                    AccountManager.newChooseAccountIntent(
                        null,
                        null,
                        arrayOf(accountType),
                        null,
                        null,
                        null,
                        null,
                    )
                }
                startActivityForResult(intent, PICKER_REQUEST_CODE)
            } catch (t: Throwable) {
                val executor = pendingExecutor
                val callback = pendingCallback
                detachSelf()
                if (executor != null && callback != null) {
                    deliverCredentialError(executor, callback, false, t.message ?: "Failed to open account picker")
                }
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
            if (requestCode != PICKER_REQUEST_CODE) {
                super.onActivityResult(requestCode, resultCode, data)
                return
            }
            val hostActivity = activity
            val authTokenType = pendingAuthTokenType
            val executor = pendingExecutor
            val callback = pendingCallback
            detachSelf()

            if (executor == null || callback == null) return

            if (resultCode != Activity.RESULT_OK || data == null || hostActivity == null || authTokenType == null) {
                deliverCredentialError(executor, callback, true, "Sign-in canceled")
                return
            }

            val accountName = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
            val accountType = data.getStringExtra(AccountManager.KEY_ACCOUNT_TYPE)
            if (accountName.isNullOrEmpty() || accountType.isNullOrEmpty()) {
                deliverCredentialError(executor, callback, true, "No account selected")
                return
            }

            AccountManager.get(hostActivity).getAuthToken(
                Account(accountName, accountType),
                authTokenType,
                null,
                true,
                CredentialTokenCallback(hostActivity, executor, callback),
                null,
            )
        }

        private fun detachSelf() {
            pendingAccountType = null
            pendingAuthTokenType = null
            pendingExecutor = null
            pendingCallback = null
            try {
                fragmentManager?.beginTransaction()?.remove(this)?.commitAllowingStateLoss()
            } catch (_: Throwable) {
            }
        }
    }

    private fun findActivity(context: Context): Activity? {
        var current: Context? = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }

    private fun extractServerClientId(request: Any): String? {
        val listField = request.javaClass.declaredFields.firstOrNull { field ->
            List::class.java.isAssignableFrom(field.type)
        } ?: return null
        listField.isAccessible = true
        val options = listField.get(request) as? List<*> ?: return null
        for (option in options) {
            if (option == null) continue
            val serverClientId = extractServerClientIdFromOption(option)
            if (!serverClientId.isNullOrEmpty()) return serverClientId
        }
        return null
    }

    private fun extractServerClientIdFromOption(option: Any): String? {
        var cls: Class<*>? = option.javaClass
        while (cls != null && cls !== Any::class.java) {
            for (field in cls.declaredFields) {
                if (Bundle::class.java.isAssignableFrom(field.type)) {
                    field.isAccessible = true
                    val bundle = field.get(option) as? Bundle ?: continue
                    val primary = bundle.getString(KEY_SERVER_CLIENT_ID)
                    if (!primary.isNullOrEmpty()) return primary
                    val siwg = bundle.getString(KEY_SIWG_SERVER_CLIENT_ID)
                    if (!siwg.isNullOrEmpty()) return siwg
                }
            }
            cls = cls.superclass
        }
        return null
    }

    private fun customCredentialClass(): Class<*> = Class.forName("<custom-credential-class>")
    private fun credentialResponseClass(): Class<*> = Class.forName("<credential-response-class>")
    private fun cancelExceptionClass(): Class<*> = Class.forName("<cancel-exception-class>")

    private fun deliverCredentialSuccess(
        executor: Executor,
        callback: Any,
        idToken: String,
        accountName: String?,
    ) {
        try {
            val claims = decodeClaims(idToken)
            val email = claims.optStringOrNull("email") ?: accountName ?: ""
            val bundle = Bundle().apply {
                putString(KEY_ID, email)
                putString(KEY_ID_TOKEN, idToken)
                claims.optStringOrNull("name")?.let { putString(KEY_DISPLAY_NAME, it) }
                claims.optStringOrNull("given_name")?.let { putString(KEY_GIVEN_NAME, it) }
                claims.optStringOrNull("family_name")?.let { putString(KEY_FAMILY_NAME, it) }
                claims.optStringOrNull("picture")?.let { putParcelable(KEY_PROFILE_PICTURE_URI, Uri.parse(it)) }
            }

            val credential = newCustomCredential(bundle, TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
            val response = singleArgumentConstructor(credentialResponseClass()).newInstance(credential)
            val onResult = callback.javaClass.getMethod("onResult", Any::class.java)
            executor.execute {
                try {
                    onResult.invoke(callback, response)
                } catch (t: Throwable) {
                    Log.e(TAG, "Failed invoking onResult", t)
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Could not build Google ID credential response", t)
            deliverCredentialError(executor, callback, false, t.message ?: "Failed to read credential")
        }
    }

    private fun newCustomCredential(bundle: Bundle, type: String): Any {
        val cls = customCredentialClass()
        for (ctor in cls.constructors) {
            val params = ctor.parameterTypes
            if (params.size == 2 && params[0] === Bundle::class.java && params[1] === String::class.java) {
                return ctor.newInstance(bundle, type)
            }
            if (params.size == 2 && params[0] === String::class.java && params[1] === Bundle::class.java) {
                return ctor.newInstance(type, bundle)
            }
        }
        throw NoSuchMethodException("${cls.name} has no (Bundle, String) constructor")
    }

    private fun deliverCredentialError(
        executor: Executor,
        callback: Any,
        canceled: Boolean,
        message: String,
    ) {
        val errorObj: Any = try {
            val ctor = cancelExceptionClass().getConstructor(CharSequence::class.java)
            if (canceled) ctor.newInstance(message) else Exception(message)
        } catch (_: Throwable) {
            Exception(message)
        }

        val onError = callback.javaClass.methods.firstOrNull { m ->
            m.name != "onResult" &&
                m.name != "onComplete" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0] === Any::class.java
        } ?: return

        executor.execute {
            try {
                onError.invoke(callback, errorObj)
            } catch (t: Throwable) {
                Log.e(TAG, "Failed invoking credential error callback", t)
            }
        }
    }

    private class CredentialTokenCallback(
        private val activity: Activity,
        private val executor: Executor,
        private val callback: Any,
    ) : AccountManagerCallback<Bundle> {
        override fun run(future: AccountManagerFuture<Bundle>) {
            try {
                val result = future.result
                val idToken = result.getString(AccountManager.KEY_AUTHTOKEN)
                if (idToken.isNullOrEmpty()) {
                    if (result.containsKey(AccountManager.KEY_INTENT)) {
                        activity.runOnUiThread {
                            Toast.makeText(
                                activity,
                                "Please approve sign-in permission in the notification, then try again.",
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                        deliverCredentialError(
                            executor,
                            callback,
                            false,
                            "Permission approval required in notification",
                        )
                        return
                    }
                    deliverCredentialError(executor, callback, false, "MicroG returned no ID token")
                    return
                }
                deliverCredentialSuccess(
                    executor,
                    callback,
                    idToken,
                    result.getString(AccountManager.KEY_ACCOUNT_NAME),
                )
            } catch (e: OperationCanceledException) {
                deliverCredentialError(executor, callback, true, e.message ?: "Sign-in canceled")
            } catch (t: Throwable) {
                deliverCredentialError(executor, callback, false, t.message ?: "Sign-in failed")
            }
        }
    }

    @JvmStatic
    fun getCredential(activity: Activity?, serverClientId: String?, callback: Any) {
        if (activity == null) {
            fail(callback, "NO_ACTIVITY", "No activity available")
            return
        }
        if (serverClientId.isNullOrEmpty()) {
            fail(callback, "MISSING_SERVER_CLIENT_ID", "CredentialManager requires a serverClientId.")
            return
        }
        if (!MicroG.isInstalled(activity)) {
            Toast.makeText(activity, MicroG.signInRequirement(), Toast.LENGTH_LONG).show()
            fail(callback, "UNKNOWN", "${MicroG.label()} is not installed")
            return
        }

        AccountManager.get(activity).getAuthTokenByFeatures(
            MicroG.accountType(),
            "audience:server:client_id:$serverClientId",
            null,
            activity,
            null,
            null,
            TokenCallback(callback),
            null,
        )
    }

    private fun successClass(): Class<*> = Class.forName("<success-class>")
    private fun failureClass(): Class<*> = Class.forName("<failure-class>")
    private fun resultClass(): Class<*> = Class.forName("<result-class>")

    private fun succeed(callback: Any, idToken: String, accountName: String?) {
        try {
            val claims = decodeClaims(idToken)
            val email = claims.optStringOrNull("email") ?: accountName ?: ""
            val fields = mapOf<String, String?>(
                "displayName" to claims.optStringOrNull("name"),
                "givenName" to claims.optStringOrNull("given_name"),
                "familyName" to claims.optStringOrNull("family_name"),
                "email" to email,
                "id" to email,
                "uniqueId" to (claims.optStringOrNull("sub") ?: email),
                "idToken" to idToken,
                "profilePictureUri" to claims.optStringOrNull("picture"),
            )

            val successConstructor = singleArgumentConstructor(successClass())
            val credential = newCredential(successConstructor.parameterTypes[0], fields)
            complete(callback, successConstructor.newInstance(credential))
        } catch (throwable: Throwable) {
            Log.e(TAG, "Could not deliver the credential", throwable)
            fail(callback, "UNKNOWN", throwable.message.toString())
        }
    }

    private fun newCredential(credentialClass: Class<*>, fields: Map<String, String?>): Any {
        val constructor = stringConstructor(credentialClass)
        val parameterCount = constructor.parameterTypes.size
        val markers = Array<Any>(parameterCount) { i -> "$MARKER$i$MARKER" }
        val arguments = arrayOfNulls<Any>(parameterCount)
        val matcher = MARKED_FIELD.matcher(constructor.newInstance(*markers).toString())
        while (matcher.find()) {
            val fieldName = matcher.group(1) ?: continue
            val index = matcher.group(2)?.toIntOrNull() ?: continue
            arguments[index] = fields[fieldName]
        }
        return constructor.newInstance(*arguments)
    }

    private fun stringConstructor(type: Class<*>): Constructor<*> {
        for (constructor in type.constructors) {
            val params = constructor.parameterTypes
            if (params.isNotEmpty() && params.all { it === String::class.java }) {
                return constructor
            }
        }
        throw NoSuchMethodException("${type.name} has no String constructor")
    }

    private fun singleArgumentConstructor(type: Class<*>): Constructor<*> {
        for (constructor in type.constructors) {
            if (constructor.parameterTypes.size == 1) {
                return constructor
            }
        }
        throw NoSuchMethodException("${type.name} has no single-argument constructor")
    }

    private fun fail(callback: Any, type: String, message: String) {
        try {
            val failureConstructor = failureClass().constructors.firstOrNull { constructor ->
                val params = constructor.parameterTypes
                params.size == 3 && params[0].isEnum
            } ?: throw NoSuchMethodException("No failure constructor")

            val failureType = enumValue(failureConstructor.parameterTypes[0], type)
            complete(callback, failureConstructor.newInstance(failureType, message, null))
        } catch (throwable: Throwable) {
            Log.e(TAG, "Could not deliver the failure", throwable)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun enumValue(typeClass: Class<*>, name: String): Any =
        java.lang.Enum.valueOf(typeClass as Class<out Enum<*>>, name)

    private fun complete(callback: Any, value: Any) {
        val resultConstructor = resultClass().getDeclaredConstructor(Any::class.java)
        resultConstructor.isAccessible = true
        val invoke = callback.javaClass.getMethod("invoke", Any::class.java)
        invoke.isAccessible = true
        invoke.invoke(callback, resultConstructor.newInstance(value))
    }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (has(key) && !isNull(key)) optString(key) else null

    private fun decodeClaims(idToken: String): JSONObject = try {
        val parts = idToken.split('.')
        if (parts.size < 2) {
            JSONObject()
        } else {
            val payload = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            JSONObject(String(payload, StandardCharsets.UTF_8))
        }
    } catch (_: Throwable) {
        JSONObject()
    }

    private class TokenCallback(private val callback: Any) : AccountManagerCallback<Bundle> {
        override fun run(future: AccountManagerFuture<Bundle>) {
            try {
                val result = future.result
                val idToken = result.getString(AccountManager.KEY_AUTHTOKEN)
                if (idToken == null) {
                    fail(callback, "NO_CREDENTIAL", "GmsCore returned no token")
                    return
                }
                succeed(callback, idToken, result.getString(AccountManager.KEY_ACCOUNT_NAME))
            } catch (throwable: Throwable) {
                fail(callback, "UNKNOWN", throwable.message.toString())
            }
        }
    }
}
