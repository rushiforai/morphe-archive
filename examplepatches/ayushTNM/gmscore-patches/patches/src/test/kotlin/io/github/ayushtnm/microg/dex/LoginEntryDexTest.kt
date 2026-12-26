package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import io.github.ayushtnm.microg.dex.CodeSites as Release

/** Runs the login entrance from the written output DEX: who gets a login intent, and which launches are admitted. */
class LoginEntryDexTest {
    private class Intent(
        var action: String? = null,
    ) {
        var component: String? = null
        var target: String? = null
        val extras = HashMap<String, Any?>()
    }

    /** Equal by key, like PendingIntent across processes. */
    private data class Ticket(
        val action: String?,
        val target: String?,
        val flags: Int,
    )

    private val own = "app.revanced.android.gms"
    private val alias = "org.microg.gms.auth.login.ClientLoginActivity"
    private val direct = "org.microg.gms.auth.login.LoginActivity"
    private val ticketAction = "app.revanced.android.gms.auth.login.TICKET"
    private val settings = "app.revanced.android.gms.settings.ADD_ACCOUNT"
    private val admitted = "app.revanced.android.gms.auth.login.ADMITTED"
    private val packages = mapOf(10_100 to listOf("yt"), 1_010_100 to listOf("helper", "yt"), 10_200 to listOf("other", "helper"), 1000 to listOf("android"))
    private var issued: Ticket? = null
    private var current: Intent? = null

    private fun run(
        member: String,
        vararg arguments: Any?,
    ): Any? = interpret(Release.LOGIN, member, arguments.toList(), create = { Intent() }, field = { field, _ -> error(field) }) { call, v -> fake(call, v) }

    @Suppress("UNCHECKED_CAST")
    private fun fake(
        call: MethodReference,
        v: List<Any?>,
    ): Any? = when (call.name) {
        "getInt" -> (v[0] as Map<String, Any?>).getOrDefault(v[1] as String, v[2])
        "putInt", "putString", "putParcelable" -> (v[0] as MutableMap<String, Any?>).put(v[1] as String, v[2])
        "getPackageManager" -> "packages"
        "getPackageName" -> own
        "getPackagesForUid" -> packages[v[1]]
        "accountClient" -> {
            assertEquals(Release.AUTH_MANAGER, call.definingClass)
            "com.google.android.youtube".takeIf { v[1] == "yt" }
        }
        "<init>" -> (v[0] as Intent).also { it.action = v.getOrNull(1) as String? }
        "setClassName" -> (v[0] as Intent).also {
            assertEquals(own, v[1])
            it.component = v[2] as String
        }
        "setPackage" -> (v[0] as Intent).also { it.target = v[1] as String }
        "putExtra" -> (v[0] as Intent).also { it.extras[v[1] as String] = v[2] }
        "getParcelableExtra" -> (v[0] as Intent).extras[v[1]]
        "hasExtra" -> v[1] in (v[0] as Intent).extras
        "setAction" -> (v[0] as Intent).also { it.action = v[1] as String }
        "getAction" -> (v[0] as Intent).action
        "getComponent" -> (v[0] as Intent).component
        "getClassName" -> v[0]
        "equals" -> v[0] == v[1]
        "getIntent" -> current
        "setIntent" -> (v[1] as Intent).also { current = it }
        "getBroadcast" -> {
            val intent = v[2] as Intent
            val flags = v[3] as Int
            val key = Ticket(intent.action, intent.target, flags and NO_CREATE.inv())
            if (flags and NO_CREATE == 0) issued = key
            key.takeIf { it == issued }
        }
        "cancel" -> null.also { issued = null }
        else -> run("${call.name}(${call.parameterTypes.joinToString("")})${call.returnType}", *v.toTypedArray())
    }

    private fun offer(
        options: Map<String, Any?>?,
        account: String? = null,
    ) = HashMap<String, Any?>().also { run(Release.OFFER_LOGIN, "context", options, "response", account, it) }

    private fun admits(intent: Intent): Boolean {
        current = intent
        return run(Release.ADMIT, "activity") == 1
    }

    @Test
    fun onlyAndroidAndTrustedClientsGetTheLoginScreen() {
        for (uid in listOf(1000, 1_001_000, 10_100, 1_010_100)) {
            val intent = offer(mapOf("callerUid" to uid)).also { assertEquals(setOf("intent"), it.keys) }["intent"] as Intent
            assertEquals(alias, intent.component)
            assertEquals(Ticket(ticketAction, own, IMMUTABLE), intent.extras[ticketAction])
            assertEquals(mapOf("accountAuthenticatorResponse" to "response", ticketAction to issued), intent.extras)
        }
        assertEquals("me", (offer(mapOf("callerUid" to 10_100), "me")["intent"] as Intent).extras["re_auth_account"])
        issued = null
        for (options in listOf(null, emptyMap(), mapOf("callerUid" to 0), mapOf("callerUid" to 10_200), mapOf("callerUid" to 10_999), mapOf("callerUid" to 11_000))) {
            assertEquals(mapOf("errorCode" to 4, "errorMessage" to "Canceled"), offer(options))
        }
        assertNull(issued)
    }

    @Test
    fun aTicketAdmitsOnceAndOnlyTheResponseAndAccountPass() {
        for (account in listOf(null, "me")) {
            val intent = offer(mapOf("callerUid" to 10_100), account)["intent"] as Intent
            intent.action = "added"
            intent.extras += mapOf("masterToken" to "planted", "email" to "planted", "tmpl" to "planted")
            assertEquals(true, admits(intent))
            assertNull(issued)
            assertEquals(admitted to direct, current!!.action to current!!.component)
            assertEquals(mapOf("accountAuthenticatorResponse" to "response") + (account?.let { mapOf("re_auth_account" to it) } ?: emptyMap()), current!!.extras)
            // Android recreates the activity with the new intent, for example when dark mode changes.
            val replaced = current!!
            val extras = replaced.extras.toMap()
            assertEquals(true, admits(replaced))
            assertEquals(extras, current!!.extras)
            assertEquals(false, admits(intent))
            intent.action = admitted
            assertEquals(false, admits(intent))
        }
    }

    @Test
    fun theClientEntranceNeedsTheRealTicket() {
        fun forged(ticket: Any?) = Intent(settings).apply {
            component = alias
            extras += mapOf("re_auth_account" to "me", ticketAction to ticket)
        }
        assertEquals(false, admits(forged(null)))
        assertEquals(false, admits(forged(Ticket(ticketAction, own, IMMUTABLE))))
        offer(mapOf("callerUid" to 10_100))
        for (ticket in listOf(null, "text", Ticket(ticketAction, "other", IMMUTABLE))) assertEquals(false, admits(forged(ticket)))
        assertNotNull(issued)
        assertEquals(false, admits(Intent()))
    }

    @Test
    fun thisAppMayAddAnAccountFromSettingsOrSignInAgain() {
        fun launch(
            action: String?,
            vararg extras: Pair<String, Any?>,
        ) = Intent(action).also {
            it.component = direct
            it.extras += extras
        }
        assertEquals(true, admits(launch(settings, "masterToken" to "planted")))
        assertEquals(emptyMap<String, Any?>(), current!!.extras)
        assertEquals(true, admits(launch(null, "re_auth_account" to "me", "masterToken" to "planted", "accountAuthenticatorResponse" to "response")))
        assertEquals(mapOf("re_auth_account" to "me"), current!!.extras)
        assertEquals(false, admits(launch(null)))
        assertEquals(false, admits(launch("other", "masterToken" to "planted", "accountAuthenticatorResponse" to "response")))
    }

    private companion object {
        const val IMMUTABLE = 0x04000000
        const val NO_CREATE = 0x20000000
    }
}
