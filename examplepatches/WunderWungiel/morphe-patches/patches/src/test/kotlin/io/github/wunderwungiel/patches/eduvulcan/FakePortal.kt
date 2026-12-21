package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.eduvulcan.runtime.PortalLogin
import io.github.wunderwungiel.patches.eduvulcan.runtime.SendReconciliation
import io.github.wunderwungiel.patches.eduvulcan.runtime.WebSession
import java.io.IOException
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** A synthetic portal: one login cookie, one Messages cookie per session and a replaceable API. */
internal class FakePortal : WebSession.Transport {
    val logins = AtomicInteger()
    val sent = java.util.Collections.synchronizedList(mutableListOf<String>())
    val headers = ConcurrentHashMap<String, Map<String, String>>()
    @Volatile var session = 0
    @Volatile var offline = false
    @Volatile var mailboxes = """[{"globalKey":"box-1"},{"globalKey":"box-other"}]"""
    @Volatile var loginAnswer: () -> WebSession.Response = { redirect("/dostep-do-dziennika", "portal=${logins.get()}; path=/") }
    @Volatile var api: (String) -> WebSession.Response = { json("[]") }
    /** Every write as "METHOD path body", and its answer. */
    val writes = java.util.Collections.synchronizedList(mutableListOf<String>())
    @Volatile var write: (String) -> WebSession.Response = { WebSession.Response(200, null, null, emptyList(), "") }

    private var expired = 0

    fun expire() { session = 0; expired = logins.get() }

    override fun send(method: String, uri: URI, headers: Map<String, String>, body: ByteArray?): WebSession.Response {
        if (offline) throw IOException("offline")
        val cookies = headers["Cookie"].orEmpty().split("; ")
        sent += "$method ${uri.host}${uri.path}"
        this.headers["$method ${uri.path}"] = headers
        return when {
            uri.path == "/logowanie" && method == "GET" -> page(LOGIN)
            uri.path == "/Account/QueryUserInfo" -> json("""{"success":true,"data":{"ShowCaptcha":false}}""")
            uri.path == "/logowanie" -> {
                check("Password=pa%26ss" in String(body!!)) { "credentials missing" }
                logins.incrementAndGet()
                loginAnswer()
            }
            uri.path == "/fs/ls" -> if (logins.get() > expired && "portal=${logins.get()}" in cookies) page(ticket(logins.get())) else page(LOGIN)
            uri.host != "wiadomosci.eduvulcan.pl" -> error("unexpected ${uri.host}")
            session != 0 && "messages=$session" in cookies -> when {
                uri.path.endsWith("/App") -> page(APP)
                uri.path.endsWith("/api/Skrzynki") -> json(mailboxes)
                method != "GET" -> {
                    val entry = "$method ${uri.path.substringAfter("/api/")} ${String(body!!)}"
                    writes += entry
                    write(entry)
                }
                else -> api(uri.path.substringAfter("/api/") + (uri.rawQuery?.let { "?$it" } ?: ""))
            }
            uri.path.endsWith("/App") && method == "POST" -> {
                check("wresult=ticket-${logins.get()}" in String(body!!)) { "wrong ticket" }
                session = logins.get()
                redirect("/city/App", "messages=$session; path=/city")
            }
            uri.path.endsWith("/App") -> redirect("https://eduvulcan.pl/fs/ls")
            else -> WebSession.Response(401, null, null, emptyList(), "")
        }
    }

    class Login(var user: String? = "user") : WebSession.Login {
        val outcomes = mutableListOf<PortalLogin.Outcome>()
        var attempts = 0
        var cookies: String? = null
        override fun load() = user?.let { arrayOf(it, "pa&ss") }
        override fun beforeAttempt() { attempts++ }
        override fun afterAttempt(outcome: PortalLogin.Outcome) {
            outcomes += outcome
            if (outcome.needsOwner) user = null
        }
        override fun saveCookies(json: String) { cookies = json }
    }

    class Journal : SendReconciliation.Store {
        val entries = mutableMapOf<String, String>()
        override fun load(key: String) = entries[key]
        override fun save(key: String, value: String) { entries[key] = value }
        override fun remove(key: String) { entries.remove(key) }
    }

    companion object {
        const val LOGIN = """<form><input name="UserName"><input name="Password"><input name="__RequestVerificationToken" value="t"></form>"""
        const val REJECTED = LOGIN + """<div id="message-overlay"><div class="message-snackbar-error"><span class="message-snackbar-content">Zła nazwa użytkownika lub hasło.</span></div></div>"""
        const val APP = "<script>var VParam = { antiForgeryToken: 'test-token', appGuid: 'test-guid' };</script>"
        private fun ticket(id: Int) = """<form name="hiddenform" method="post" action="https://wiadomosci.eduvulcan.pl/city/App">
            <input type="hidden" name="wa" value="wsignin1.0"><input type="hidden" name="wresult" value="ticket-$id"><input type="hidden" name="wctx" value="c"></form>"""
        fun page(html: String) = WebSession.Response(200, null, "text/html; charset=utf-8", emptyList(), html)
        fun json(text: String) = WebSession.Response(200, null, "application/json; charset=utf-8", emptyList(), text)
        fun redirect(to: String, vararg cookies: String) = WebSession.Response(302, to, null, cookies.toList(), "")
    }
}
