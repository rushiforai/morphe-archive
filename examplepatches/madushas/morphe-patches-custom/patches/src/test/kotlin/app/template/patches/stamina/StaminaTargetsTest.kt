package app.template.patches.stamina

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.Constants.STAMINA_COMPATIBILITY
import app.template.patches.stamina.trackers.STAMINA_POSTHOG_HOST_ANCHOR
import app.template.patches.stamina.trackers.STAMINA_POSTHOG_HOST_REPLACEMENT
import app.template.patches.stamina.trackers.STAMINA_POSTHOG_REPLAY_NO_OPS
import app.template.patches.stamina.trackers.applyStaminaPostHogHost
import app.template.patches.stamina.trackers.promiseNoOpInstructions
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StaminaTargetsTest {

    @Test
    fun `compatibility pins Stamina 1_24_2 as APKS with the Play signer`() {
        assertEquals("com.shuowang.stamina", STAMINA_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, STAMINA_COMPATIBILITY.apkFileType)
        assertTrue(
            "Stamina signature pin missing",
            STAMINA_COMPATIBILITY.signatures.orEmpty().contains(
                "59b07a8a60f81864b3992f4d30d5c6aa581f8b8c7e96708cee159802e41d7a31",
            ),
        )
        val target = STAMINA_COMPATIBILITY.targets.firstOrNull { it.version == "1.24.2" }
        assertNotNull("1.24.2 missing from Stamina targets", target)
        assertTrue(
            "41 missing from Stamina target version codes",
            target!!.versionCodes.orEmpty().values.contains(41),
        )
        assertEquals(29, target.minSdk)
    }

    @Test
    fun `posthog host override replaces the single app config anchor`() {
        val source = "{\"extra\":{\"posthogApiKey\":\"phc_x\",$STAMINA_POSTHOG_HOST_ANCHOR}}"
        val result = applyStaminaPostHogHost(source)
        assertTrue(result.contains(STAMINA_POSTHOG_HOST_REPLACEMENT))
        assertTrue(!result.contains(STAMINA_POSTHOG_HOST_ANCHOR))
        assertEquals(
            source.length - STAMINA_POSTHOG_HOST_ANCHOR.length + STAMINA_POSTHOG_HOST_REPLACEMENT.length,
            result.length,
        )
    }

    @Test(expected = PatchException::class)
    fun `posthog host override fails closed when the anchor is missing`() {
        applyStaminaPostHogHost("{\"extra\":{\"posthogApiKey\":\"phc_x\"}}")
    }

    @Test(expected = PatchException::class)
    fun `posthog host override fails closed when the anchor is duplicated`() {
        applyStaminaPostHogHost("$STAMINA_POSTHOG_HOST_ANCHOR,$STAMINA_POSTHOG_HOST_ANCHOR")
    }

    @Test
    fun `patched app config stays valid JSON and keeps the api key`() {
        val source =
            "{\"name\":\"Stamina\",\"extra\":{\"posthogApiKey\":\"phc_x\",\"posthogHost\":\"https://eu.i.posthog.com\"}}"
        val extra = JsonParser.parseString(applyStaminaPostHogHost(source))
            .asJsonObject.getAsJsonObject("extra")
        assertEquals("http://127.0.0.1:9", extra.get("posthogHost").asString)
        assertEquals("phc_x", extra.get("posthogApiKey").asString)
    }

    @Test
    fun `posthog replay no-ops pin every native promise method and its register`() {
        val expected = mapOf(
            "endSession" to 1,
            "identify" to 3,
            "isEnabled" to 1,
            "start" to 5,
            "startRecording" to 2,
            "startSession" to 2,
            "stopRecording" to 1,
        )
        assertEquals(
            expected,
            STAMINA_POSTHOG_REPLAY_NO_OPS.associate { it.name to it.promiseRegister },
        )
        assertTrue(STAMINA_POSTHOG_REPLAY_NO_OPS.single { it.name == "isEnabled" }.resolvesFalse)
        STAMINA_POSTHOG_REPLAY_NO_OPS.forEach { spec ->
            assertEquals(
                "promise must be the last parameter of ${spec.name}",
                "Lcom/facebook/react/bridge/Promise;",
                spec.params.last(),
            )
        }
    }

    @Test
    fun `promise no-op resolves null or false and always returns`() {
        val nullBody = promiseNoOpInstructions(2, resolvesFalse = false)
        assertTrue(nullBody.startsWith("const/4 v0, 0x0"))
        assertTrue(
            nullBody.contains(
                "invoke-virtual {p2, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V",
            ),
        )
        assertTrue(nullBody.endsWith("return-void"))

        val falseBody = promiseNoOpInstructions(1, resolvesFalse = true)
        assertTrue(falseBody.contains("sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"))
        assertTrue(falseBody.contains("invoke-virtual {p1, v0}"))
    }
}
