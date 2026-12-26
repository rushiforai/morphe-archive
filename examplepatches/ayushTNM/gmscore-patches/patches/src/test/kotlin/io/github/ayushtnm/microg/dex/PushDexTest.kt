package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import io.github.ayushtnm.microg.dex.CodeSites as Release

/** Runs the added push methods from the written output DEX and checks the methods that call them. */
class PushDexTest {
    private class Request(
        val app: String?,
    ) {
        var appSignature: String? = null
        val extraParams = mutableMapOf("X-appid" to "id", "X-gmp_app_id" to "project", "X-scope" to "*")
    }

    private val youtube = "com.google.android.youtube"
    private val youtubeSignature = "24bb24c05e47e0aefa68a58a766179d9b613a600"
    private val music = "com.google.android.apps.youtube.music"
    private val musicSignature = "afb0fed5eeaebdd86f56a97742f4b6b33ef59875"
    private val clients = mapOf("yt" to youtube, "music" to music)
    private var registered = listOf("other", "gone", "yt", "music")

    private fun run(
        type: String,
        member: String,
        vararg arguments: Any?,
    ): Any? = interpret(type, member, arguments.toList(), create = { error(it) }, field = ::read, put = ::write) { call, v -> fake(call, v) }

    private fun read(
        field: FieldReference,
        holder: Any?,
    ): Any? = when (field.name) {
        "app" -> (holder as Request).app
        "extraParams" -> (holder as Request).extraParams
        "database" -> "database"
        "packageName" -> holder
        else -> error(field)
    }

    private fun write(
        field: FieldReference,
        holder: Any?,
        value: Any?,
    ) {
        assertEquals("appSignature", field.name)
        (holder as Request).appSignature = value as String
    }

    private fun fake(
        call: MethodReference,
        v: List<Any?>,
    ): Any? = when (call.name) {
        "trustedClient" -> clients[v[1]]
        "equals" -> v[0] == v[1]
        "remove" -> (v[0] as MutableMap<*, *>).remove(v[1])
        "getAppList" -> registered
        "iterator" -> (v[0] as List<*>).iterator()
        "hasNext" -> (v[0] as Iterator<*>).hasNext()
        "next" -> (v[0] as Iterator<*>).next()
        else -> error(call)
    }

    private fun prepared(app: String?) = Request(app).also { run(Release.PUSH_REQUEST, Release.AS_ORIGINAL_APP, "context", it) }

    @Test
    fun onlyTrustedClientsRegisterAsTheOriginalApp() {
        for ((app, signature) in listOf("yt" to youtubeSignature, "music" to musicSignature)) {
            val request = prepared(app)
            assertEquals(signature, request.appSignature)
            assertEquals(setOf("X-scope"), request.extraParams.keys)
            assertEquals(clients[app], run(Release.PUSH_REQUEST, Release.ORIGINAL_APP, request.appSignature, app))
        }
        for (app in listOf("other", null)) {
            val request = prepared(app)
            assertNull(request.appSignature)
            assertEquals(3, request.extraParams.size)
            for (signature in listOf(null, "real")) assertEquals(app, run(Release.PUSH_REQUEST, Release.ORIGINAL_APP, signature, app))
        }
    }

    @Test
    fun messagesReachTheInstalledClientWithItsOwnAction() {
        fun installed(name: String?) = run(Release.MCS, Release.INSTALLED_APP, "service", name)
        assertEquals("yt", installed(youtube))
        assertEquals("music", installed(music))
        for (name in listOf("other", "unknown", null)) assertEquals(name, installed(name))
        registered = listOf("other")
        assertEquals(youtube, installed(youtube))
        assertEquals("app.revanced.android.c2dm.intent.RECEIVE", run(Release.MCS, Release.RECEIVE_ACTION, "service", "yt"))
        assertEquals("com.google.android.c2dm.intent.RECEIVE", run(Release.MCS, Release.RECEIVE_ACTION, "service", "other"))
    }

    @Test
    fun onlyTheSentNameMovesToTheAddedField() {
        val before = DexHarness.input.getValue(Release.PUSH_REQUEST).second.fields.associate { it.name to it.annotations.map(::annotationTokens).toSet() }
        val after = DexHarness.output.classes.getValue(Release.PUSH_REQUEST).second.fields.associate { it.name to it.annotations.map(::annotationTokens).toSet() }
        assertEquals(before + mapOf("app" to emptySet(), "sentApp" to before.getValue("app")), after)
        assertEquals(2, before.getValue("app").size)
    }

    @Test
    fun callersChangeOnlyAtTheirPushSites() {
        val request = Release.PUSH_REQUEST
        val text = "Ljava/lang/String;"

        fun check(
            type: String,
            member: String,
            edit: Composer.(Body) -> Unit,
        ) {
            val body = Body.of(DexHarness.inputMethod(type, member))
            val actual = DexHarness.output.classes.getValue(type).second.methods.single { memberKey(it) == member }
            assertEquals(Composer(body).renamed(body, type, member).apply { edit(body) }.tokens().joinToString("\n"), methodTokens(actual).joinToString("\n"))
        }
        check(request, Release.PUSH_PREPARE) {
            insertBefore(
                0,
                "iget-object v0,v4 $request->appSignature:$text" to null,
                "iget-object v1,v4 $request->app:$text" to null,
                "invoke-static {v0,v1} $request->${Release.ORIGINAL_APP}" to null,
                "move-result-object v0" to null,
                "iput-object v0,v4 $request->sentApp:$text" to null,
            )
        }
        check(Release.PUSH_MANAGER, Release.PUSH_COMPLETE) { insertBefore(2, "invoke-static {v6,v9} $request->${Release.AS_ORIGINAL_APP}" to null) }
        check(Release.PUSH_MANAGER, Release.PUSH_RESPONSE) {
            for (index in listOf(56, 61)) {
                assertEquals("iget-object v7,v5 $request->app:$text", it.lines[index].first)
                replace(index, "iget-object v7,v5 $request->sentApp:$text")
            }
        }
        check(Release.PUSH_MANAGER, Release.PUSH_UNREGISTER) {
            assertEquals("invoke-virtual {v4,v3} $text->equals(Ljava/lang/Object;)Z", it.lines[28].first)
            insertBefore(28, "invoke-static {v5,v4} $request->${Release.ORIGINAL_APP}" to null, "move-result-object v6" to null)
            replace(28, "invoke-virtual {v6,v3} $text->equals(Ljava/lang/Object;)Z")
        }
        check(Release.MCS, Release.PUSH_DELIVER) {
            assertEquals("const-string v3 \"com.google.android.c2dm.intent.RECEIVE\"", it.lines[11].first)
            insertBefore(1, "invoke-static {v10,v0} ${Release.MCS}->${Release.INSTALLED_APP}" to null, "move-result-object v0" to null)
            replace(11, "invoke-static {v10,v0} ${Release.MCS}->${Release.RECEIVE_ACTION}")
            insertBefore(12, "move-result-object v3" to null)
        }
        check(Release.PUSH_SERVICE, Release.PUSH_BIND) {
            insertBefore(
                14,
                "const-string/jumbo v1 \"app.revanced.android.c2dm.intent.REGISTER\"" to null,
                "invoke-virtual {v1,v5} $text->equals(Ljava/lang/Object;)Z" to null,
                "move-result v1" to null,
            )
            insertBefore(16, "or-int/2addr v5,v1" to null)
        }
    }
}
