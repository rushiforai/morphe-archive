@file:JvmName("AangBridge")

package app.antigravitypatch

import android.accounts.Account
import android.accounts.AccountManager
import android.accounts.AuthenticatorException
import android.accounts.OperationCanceledException
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.SharedPreferences
import android.os.Bundle
import android.os.IBinder
import android.os.Parcel
import android.os.Process
import android.os.RemoteException
import java.io.IOException
import java.lang.AutoCloseable
import java.lang.Exception
import java.lang.reflect.Method
import java.util.ArrayList
import java.util.Collections
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.ThreadFactory
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

private const val AUTH_INTERFACE = "com.google.android.auth.IAuthManagerService"
private const val CLEAR_TOKEN = 2
private const val GET_TOKEN_WITH_ACCOUNT = 5
private const val ACCOUNT_ID_SCOPE = "^^_account_id_^^"
private val accountIds = HashMap<String, String>()
private val recoveryRequest = AtomicInteger()
private val workers = Executors.newFixedThreadPool(4, ThreadFactory { runnable ->
    val thread = Thread(runnable, "AntigravityAuth")
    thread.isDaemon = true
    thread
})

/** タスクを作れない場合だけ null を返し、本体の元の経路に戻す。 */
private fun async(operation: Callable<Any?>): Any? {
    try {
        val type = Class.forName(taskClass())
        val task = type.getConstructor().newInstance()
        val success = type.getMethod(taskSuccessMethod(), Any::class.java)
        val failure = type.getMethod(taskFailureMethod(), Exception::class.java)
        workers.execute(Runnable {
            var complete: Method = success
            val result = try {
                operation.call()
            } catch (error: Exception) {
                complete = failure
                error
            }
            try {
                complete.invoke(task, result)
            } catch (_: ReflectiveOperationException) {
                // 完了通知中に本体のリスナーが失敗しても、同じタスクを再度完了させない。
            }
        })
        return task
    } catch (_: ReflectiveOperationException) {
        return null
    } catch (_: LinkageError) {
        return null
    }
}

private fun field(instance: Any?, name: String): Any? {
    if (instance == null) throw NullPointerException()
    return instance.javaClass.getField(name).get(instance)
}

private fun authError(code: Int, message: String?, recovery: PendingIntent?): Exception {
    val statusType = Class.forName(statusClass())
    val status = statusType.getConstructor(
        Integer.TYPE, String::class.java, PendingIntent::class.java, Class.forName(statusDetailClass())
    ).newInstance(code, message, recovery, null)
    // 本体は復旧可能な例外を受け取ると PendingIntent を直ちに参照する。
    val exceptionType = if (recovery != null) recoverableExceptionClass() else authExceptionClass()
    return Exception::class.java.cast(Class.forName(exceptionType).getConstructor(statusType).newInstance(status))
        ?: throw NullPointerException()
}

fun fetchAppRestriction(context: Context?, request: Any?): Any? = async(Callable {
    throw authError(8, "Account restriction state unavailable", null)
})

// 権限が限定されたサービスは呼ばず、本体の既定の判定に委ねる。
fun hasCapabilities(context: Context?, request: Any?): Any? = async(Callable { -1 })

// サービスが使えなくても、呼び出し元で Android 側のキャッシュを無効化する。
private fun clearServiceToken(context: Context, token: String) {
    try {
        transact(context, CLEAR_TOKEN, null, token, callerExtras(context))
    } catch (_: IOException) {
        return
    } catch (_: RuntimeException) {
        return
    }
}

fun clearToken(context: Context?, token: String?): Any? = async(Callable {
    if (context != null && token != null && token.length != 0) {
        clearServiceToken(context, token)
        try {
            AccountManager.get(context).invalidateAuthToken(microgAccountType(), token)
        } catch (_: RuntimeException) {
            // アカウントが削除された場合なども完了扱いにする。
        }
    }
    null
})

fun getAccounts(context: Context?, request: Any?): Any? = async(Callable {
    val includeRestricted = field(request, includeRestrictedField()) as Boolean? ?: throw NullPointerException()
    val type = field(request, accountTypeField()) as String?
    val accounts = ArrayList<Any>()
    if (context == null) throw NullPointerException()
    if (available(context) && (microgAccountType().equals(type) || "com.google".equals(type))) {
        val googleAccount = Class.forName(googleAccountClass())
            .getConstructor(String::class.java, String::class.java, String::class.java)
        for (entry in lookupAccountIds(context, null).entries) {
            accounts.add(googleAccount.newInstance(entry.value, entry.key.type, entry.key.name))
        }
    }
    Class.forName(accountsResponseClass()).getConstructor(List::class.java, List::class.java)
        .newInstance(accounts, if (includeRestricted) Collections.emptyList<Any>() else null)
})

private fun visibleAccounts(context: Context): Map<String, Account> {
    val accounts = LinkedHashMap<String, Account>()
    val type = microgAccountType()
    val prefix = "$type:"
    // プロバイダーへの問い合わせで Android 側の可視性が変わるため、先に呼ぶ。
    try {
        val client = context.contentResolver.acquireUnstableContentProviderClient(microgServicePackage() + ".auth.accounts")
        if (client != null) {
            try {
                val result = client.call("get_accounts", type, null)
                val provided = result?.getParcelableArray("accounts", Account::class.java)
                if (provided != null) {
                    for (account in provided) {
                        if (account != null && type.equals(account.type)) accounts[prefix + account.name] = account
                    }
                }
            } finally {
                client.close()
            }
        }
    } catch (_: RemoteException) {
        // 接続が切れても AccountManager から見える分を取得する。
    } catch (_: RuntimeException) {
        // プロバイダーを呼び出す権限がない場合も続行する。
    }
    try {
        for (account in AccountManager.get(context).getAccountsByType(type)) {
            accounts.putIfAbsent(prefix + account.name, account)
        }
    } catch (_: RuntimeException) {
        // プロバイダーから取得済みの一覧を保持する。
    }
    return accounts
}

/** 一覧取得と ID 指定の検索を直列化し、重複取得や削除済みの名前の再登録を防ぐ。 */
@Synchronized
private fun lookupAccountIds(context: Context, targetId: String?): Map<Account, String> {
    val visible = visibleAccounts(context)
    // 一覧と両キャッシュのキーは同じ「種別:名前」。旧形式・他の種別・削除済みの名前は残さない。
    val removed = accountIds.keys.retainAll(visible.keys)
    var changes: SharedPreferences.Editor? = null
    var changed = false
    // 全件がメモリに残っていれば再読込は不要。初回は一覧が空でも保存済みの名前を掃除する。
    if (removed || accountIds.isEmpty() || accountIds.size != visible.size) {
        try {
            val preferences = context.getSharedPreferences("antigravity_patch_accounts", Context.MODE_PRIVATE)
            changes = preferences.edit()
            for (entry in preferences.all.entries) {
                val key = entry.key
                val value = entry.value
                if (!visible.containsKey(key) || value !is String || value.length == 0) {
                    changes.remove(key)
                    changed = true
                } else {
                    accountIds.putIfAbsent(key, value)
                }
            }
        } catch (_: IllegalStateException) {
            // 端末のロック解除前など、保存領域を利用できない場合も取得は続ける。
        }
    }

    val result = LinkedHashMap<Account, String>()
    // 最初の未取得分でのみ接続し、同じ一覧の残りの要求にも使う。
    val connection = `AangBridge$AuthConnection`(context)
    try {
        for (entry in visible.entries) {
            val key = entry.key
            val account = entry.value
            var id = accountIds[key]
            if (id == null) {
                id = requestAccountId(context, connection, account) ?: continue
                accountIds[key] = id
                if (changes != null) {
                    changes.putString(key, id)
                    changed = true
                }
            }
            if (targetId != null && !targetId.equals(id)) continue
            result[account] = id
            if (targetId != null) break
        }
    } finally {
        connection.close()
    }
    if (changes != null && changed) changes.apply()
    return result
}

private fun requestAccountId(context: Context, connection: `AangBridge$AuthConnection`, account: Account): String? {
    var id: String? = null
    try {
        val result = connection.transact(GET_TOKEN_WITH_ACCOUNT, account, ACCOUNT_ID_SCOPE, callerExtras(context))
        id = result?.getString(AccountManager.KEY_AUTHTOKEN)
    } catch (_: IOException) {
        // 直接取得できない場合は Android の認証機能に委ねる。
    } catch (_: RuntimeException) {
        // サービスが例外を返した場合も Android の認証機能に委ねる。
    }
    if (id == null || id.length == 0) {
        try {
            id = AccountManager.get(context).blockingGetAuthToken(account, ACCOUNT_ID_SCOPE, false)
        } catch (_: AuthenticatorException) {
            return null
        } catch (_: OperationCanceledException) {
            return null
        } catch (_: IOException) {
            return null
        } catch (_: RuntimeException) {
            return null
        }
    }
    return if (id == null || id.length == 0) null else id
}

private fun resolveAccount(context: Context?, request: Any?): Account? {
    val account = field(request, tokenAccountField())
    if (account != null) {
        val name = field(account, accountNameField()) as String?
        return if (name == null || name.length == 0) null else Account(name, microgAccountType())
    }
    val id = field(request, accountIdField()) as String?
    if (id != null && id.length != 0) {
        if (context == null) throw NullPointerException()
        if (available(context)) {
            for (match in lookupAccountIds(context, id).keys) return match
        }
    }
    return null
}

private fun formatScope(prefix: String, values: List<String?>): String {
    // Java の trim と同じく U+0020 以下の文字だけなら接頭辞も送信しない。
    for (value in values) {
        if (value == null) return ""
        var index = 0
        while (index < value.length && value[index] <= ' ') index++
        if (index == value.length) return ""
    }
    return prefix + java.lang.String.join(" ", values)
}

@Suppress("UNCHECKED_CAST")
private fun scope(request: Any?): String {
    val oauth = field(request, oauthScopesField()) as List<String?>?
    if (oauth != null && !oauth.isEmpty()) return formatScope("oauth2:", oauth)
    val tokenIds = field(request, tokenIdsField()) as List<String?>?
    if (tokenIds != null && !tokenIds.isEmpty()) {
        return formatScope("audience:server:client_id:", tokenIds.subList(0, 1))
    }
    val urls = field(request, webLoginUrlsField()) as List<String?>?
    if (urls != null && !urls.isEmpty()) return formatScope("weblogin:", urls)
    val client = field(request, clientScopesField()) as List<String?>?
    return if (client == null) "" else formatScope("", client)
}

fun getToken(context: Context?, request: Any?): Any? = async(Callable {
    val scope = scope(request)
    if (scope.length == 0) throw authError(49502, "Invalid scope", null)
    val account = resolveAccount(context, request) ?: throw authError(49509, "Account not found", null)
    if (context == null) throw NullPointerException()

    val extras = callerExtras(context)
    val notify = field(request, handleNotificationField()) as Boolean? ?: throw NullPointerException()
    extras.putBoolean("handle_notification", notify)
    val delegationType = field(request, delegationTypeField()) as Int? ?: throw NullPointerException()
    if (delegationType != 0) {
        extras.putInt("delegation_type", delegationType)
        extras.putString("delegatee_user_id", field(request, delegateeIdField()) as String?)
    }
    val result = try {
        transact(context, GET_TOKEN_WITH_ACCOUNT, account, scope, extras)
    } catch (_: RuntimeException) {
        throw authError(49508, "Auth service error", null)
    } ?: throw authError(49508, "Missing auth response", null)
    val token = result.getString(AccountManager.KEY_AUTHTOKEN)
    if (token != null && token.length != 0) return@Callable tokenResponse(context, token, result)

    val error = result.getString("Error")
    var recovery = result.getParcelable("userRecoveryPendingIntent", PendingIntent::class.java)
    if (recovery == null) {
        val intent = result.getParcelable("userRecoveryIntent", Intent::class.java)
        if (intent != null) {
            recovery = PendingIntent.getActivity(
                context, recoveryRequest.incrementAndGet(), intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT
            )
        }
    }
    if (recovery != null) throw authError(49503, error, recovery)
    if ("NeedPermission".equals(error)) throw authError(49503, error, null)
    if ("NetworkError".equals(error) || "ServiceUnavailable".equals(error)) throw IOException(error)
    throw authError(49508, error, null)
})

@Suppress("DEPRECATION")
private fun tokenResponse(context: Context, token: String, result: Bundle): Any {
    var expiration: Long? = null
    var scopes: List<*>? = null
    try {
        val details = result.getBundle("tokenDetails")
        if (details != null) {
            details.classLoader = context.classLoader
            val data = details.getParcelable<android.os.Parcelable>("TokenData")
            if (data != null) {
                expiration = field(data, expirationField()) as Long?
                scopes = field(data, grantedScopesField()) as List<*>?
            }
        }
    } catch (_: ReflectiveOperationException) {
        // 付加情報を復元できない場合も、取得済みのトークンは利用できる。
    } catch (_: RuntimeException) {
        // 付加情報の形式が想定と異なる場合も同様に続行する。
    }
    val metadata = Class.forName(tokenMetadataClass())
    val details = metadata.getConstructor(Long::class.javaObjectType, List::class.java).newInstance(expiration, scopes)
    return Class.forName(tokenResponseClass()).getConstructor(String::class.java, metadata).newInstance(token, details)
}

private fun callerExtras(context: Context): Bundle {
    val extras = Bundle()
    extras.putString("androidPackageName", context.packageName)
    extras.putInt("callerUid", Process.myUid())
    extras.putInt("callerPid", Process.myPid())
    return extras
}

/** トークンの取得と無効化は従来どおり要求ごとに接続する。 */
private fun transact(context: Context, code: Int, account: Account?, value: String, extras: Bundle): Bundle? {
    val connection = `AangBridge$AuthConnection`(context)
    try {
        return connection.transact(code, account, value, extras)
    } finally {
        connection.close()
    }
}

private class `AangBridge$AuthConnection`(private val context: Context) : ServiceConnection, AutoCloseable {
    private val ready = CountDownLatch(1)
    @Volatile private var service: IBinder? = null
    private var requested = false

    fun transact(code: Int, account: Account?, value: String, extras: Bundle): Bundle? {
        val binder = awaitService()
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            data.writeInterfaceToken(AUTH_INTERFACE)
            if (code == GET_TOKEN_WITH_ACCOUNT) {
                data.writeInt(1)
                if (account == null) throw NullPointerException()
                account.writeToParcel(data, 0)
            }
            data.writeString(value)
            data.writeInt(1)
            extras.writeToParcel(data, 0)
            if (!binder.transact(code, data, reply, 0)) throw IOException("Auth transaction unavailable")
            reply.readException()
            if (code == CLEAR_TOKEN || reply.readInt() == 0) return null
            val result = Bundle.CREATOR.createFromParcel(reply)
            result.classLoader = context.classLoader
            return result
        } catch (_: RemoteException) {
            throw IOException("Auth service disconnected")
        } finally {
            reply.recycle()
            data.recycle()
        }
    }

    override fun close() {
        if (!requested) return
        try {
            context.unbindService(this)
        } catch (_: IllegalArgumentException) {
            // 接続要求が拒否され、登録自体が行われなかった場合。
        }
    }

    override fun onServiceConnected(name: ComponentName, binder: IBinder) {
        service = binder
        ready.countDown()
    }

    override fun onServiceDisconnected(name: ComponentName) {
        service = null
        ready.countDown()
    }

    override fun onNullBinding(name: ComponentName) = onServiceDisconnected(name)
    override fun onBindingDied(name: ComponentName) = onServiceDisconnected(name)

    private fun awaitService(): IBinder {
        if (!requested) {
            requested = true
            val component = ComponentName(microgServicePackage(), "com.google.android.gms.auth.GetToken")
            if (!context.bindService(Intent().setComponent(component), this, Context.BIND_AUTO_CREATE)) {
                throw IOException("Auth service unavailable")
            }
            try {
                if (!ready.await(10, TimeUnit.SECONDS)) throw IOException("Auth service timeout")
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                throw IOException("Auth connection interrupted")
            }
        }
        return service ?: throw IOException("Auth service unavailable")
    }
}
