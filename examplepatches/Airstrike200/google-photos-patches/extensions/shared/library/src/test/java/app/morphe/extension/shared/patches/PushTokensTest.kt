package app.morphe.extension.shared.patches

import org.junit.Assert.assertEquals
import org.junit.Test

class PushTokensTest {
    @Test
    fun `only the tokens in Firebase's store are dropped`() {
        val keys =
            setOf(
                "|T|496232013492|*",
                "abc|T|496232013492|*",
                "abc|S|id",
                "abc|S||P|",
                "topic_operation_queue",
            )
        assertEquals(
            listOf("|T|496232013492|*", "abc|T|496232013492|*"),
            PushTokens.tokenKeys(keys),
        )
    }

    @Test
    fun `the app code asks for the new MicroG and its accounts`() {
        assertEquals("app.morphe", GmsCoreSupportPatch.accountType())
        assertEquals("app.morphe.android.gms", GmsCoreSupportPatch.gmsCorePackage())
    }
}
