package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import io.github.ayushtnm.microg.dex.CodeSites as Release

/** Runs the added methods from the written output DEX against a fake package manager, without Android. */
class ClientTrustDexTest {
    private class App(val key: String, val metadata: Map<String, String>?)

    private class Denied : RuntimeException()

    private val own = "app.revanced.android.gms"
    private val name = "app.revanced.android.gms.SPOOFED_PACKAGE_NAME"
    private val youtube = "com.google.android.youtube"
    private val music = "com.google.android.apps.youtube.music"
    private val apps =
        mapOf(
            own to App("mine", emptyMap()),
            "yt" to App("mine", mapOf(name to youtube)),
            "music" to App("mine", mapOf(name to music)),
            "foreign.yt" to App("other", mapOf(name to youtube)),
            "foreign.music" to App("other", mapOf(name to music)),
            "same.key.none" to App("mine", null),
            "same.key.empty" to App("mine", emptyMap()),
            "same.key.maps" to App("mine", mapOf(name to "com.google.android.apps.maps")),
            "same.key.gms" to App("mine", mapOf(name to "com.google.android.gms")),
            "same.key.signature.only" to App("mine", mapOf("app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE" to "24bb24c05e47e0aefa68a58a766179d9b613a600")),
            youtube to App("google", null),
        )
    private val rejected = apps.keys - setOf("yt", "music") + "missing"
    private var caller = ""
    private var vanished = false
    private var output = DexHarness.output

    private fun run(
        member: String,
        vararg arguments: Any?,
    ): Any? = interpret(
        Release.AUTH_MANAGER,
        member,
        arguments.toList(),
        output = output,
        create = { HashMap<String, String>() },
        field = { field, holder ->
            when (field.name) {
                "context" -> "context"
                "metaData" -> (holder as App).metadata
                else -> error(field)
            }
        },
    ) { call, v ->
        when (call.name) {
            "getPackageManager" -> "packages"
            "getPackageName" -> own
            "getCallingPackage" -> caller
            "checkSignatures" -> {
                val pair = v.drop(1).map { apps[it]?.key }
                when {
                    null in pair -> -4
                    pair[0] == pair[1] -> 0
                    else -> -3
                }
            }
            "getApplicationInfo" -> {
                assertEquals(128, v[2])
                if (vanished) throw Thrown("Landroid/content/pm/PackageManager\$NameNotFoundException;")
                apps.getValue(v[1] as String)
            }
            "getString" -> (v[0] as Map<*, *>)[v[1]]
            "equals" -> v[0] == v[1]
            "app" -> "${v[1]} ${v[2]}"
            "assertGooglePackagePermission" -> throw Denied()
            "<init>" -> null
            "putString" -> {
                @Suppress("UNCHECKED_CAST")
                (v[0] as MutableMap<String, String>).put(v[1] as String, v[2] as String)
            }
            else -> run(memberKeyOf(call), *v.toTypedArray())
        }
    }

    private fun memberKeyOf(call: MethodReference): String {
        assertEquals(Release.AUTH_MANAGER, call.definingClass)
        return "${call.name}(${call.parameterTypes.joinToString("")})${call.returnType}"
    }

    private fun trusted(packageName: String?) = run(Release.TRUSTED_CLIENT, "context", packageName)

    @Test
    fun onlyYoutubeAndMusicWithTheSameKeyAreTrusted() {
        assertEquals(youtube, trusted("yt"))
        assertEquals(music, trusted("music"))
        rejected.forEach { assertNull(it, trusted(it)) }
        assertNull(trusted(null))
        vanished = true
        assertNull(trusted("yt"))
    }

    @Test
    fun withoutTheAccountsPatchNobodyMayUseThemButPushStillKnowsBothApps() {
        for (app in apps.keys) assertEquals(app, trusted(app), run(Release.ACCOUNT_CLIENT, "context", app))
        output = DexHarness.withoutAccounts
        assertEquals(youtube, trusted("yt"))
        for (app in apps.keys) {
            caller = app
            assertNull(app, run(Release.ACCOUNT_CLIENT, "context", app))
            assertEquals("$app real", run(Release.CLIENT_REQUEST, "request", "manager", app, "real"))
            assertThrows(app, Denied::class.java) { run(Release.ASSERT_ACCESS, "context", "ACCOUNT") }
            assertNull(app, run(Release.ACCESS_RESULT, "context"))
        }
    }

    /** The accounts patch changes this one method and nothing else. */
    @Test
    fun accountsAreOneMethodBody() {
        fun methods(output: DexHarness.Output) = output.classes.values.flatMap { (_, type) ->
            type.methods.map { "${type.type}->${memberKey(it)} ${it.accessFlags}" to it.implementation?.let { _ -> fingerprint(it) } }
        }.toMap()
        val without = methods(DexHarness.withoutAccounts)
        val with = methods(DexHarness.output)
        assertEquals(without.keys, with.keys)
        val changed = with.keys.filter { with[it] != without[it] }
        assertEquals(listOf("${Release.AUTH_MANAGER}->${Release.ACCOUNT_CLIENT}"), changed.map { it.substringBeforeLast(' ') })
    }

    @Test
    fun tokenRequestsNameTheOriginalAppOnlyForTrustedClients() {
        fun request(packageName: String) = run(Release.CLIENT_REQUEST, "request", "manager", packageName, "real")
        assertEquals("$youtube 24bb24c05e47e0aefa68a58a766179d9b613a600", request("yt"))
        assertEquals("$music afb0fed5eeaebdd86f56a97742f4b6b33ef59875", request("music"))
        rejected.forEach { assertEquals("$it real", request(it)) }
    }

    @Test
    fun everyoneElseKeepsTheOriginalPermissionCheckAndNoResult() {
        for (allowed in listOf("yt", "music")) {
            caller = allowed
            assertEquals(Unit, run(Release.ASSERT_ACCESS, "context", "ACCOUNT"))
            assertEquals(mapOf("Error" to "Ok"), run(Release.ACCESS_RESULT, "context"))
        }
        rejected.forEach {
            caller = it
            assertThrows(it, Denied::class.java) { run(Release.ASSERT_ACCESS, "context", "ACCOUNT") }
            assertNull(it, run(Release.ACCESS_RESULT, "context"))
        }
    }
}
