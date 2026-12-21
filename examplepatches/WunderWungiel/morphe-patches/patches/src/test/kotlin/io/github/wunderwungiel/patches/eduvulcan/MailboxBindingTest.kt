package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.eduvulcan.runtime.MailboxBinding
import kotlin.test.*

class MailboxBindingTest {
    private fun payload(box: String? = "box-1", pupil: String = "17", state: Int = 0) =
        "{\"state\":$state,\"pupil__id\":$pupil,\"message_box\":${if (box == null) "null" else "\"{\\\"GlobalKey\\\":\\\"$box\\\"}\""}}"

    private fun account(id: String = "a", payload: String = payload(), version: Int = 1, tenant: String = "city",
                        domain: String = "HebeCE", url: String = "https://mobile.vulcan.net.pl/city/api") =
        MailboxBinding.parse(id, payload, version, tenant, domain, url)

    @Test
    fun `bind a request to the single active account that owns the mailbox`() {
        val accounts = listOf(account(), account("b", payload("box-2", "18")))
        val bound = assertNotNull(MailboxBinding.find(accounts, "box-2", "18"))
        assertEquals("b", bound.account)
        assertEquals("city", bound.tenant)
        assertEquals("box-2", bound.box)
        assertNotNull(MailboxBinding.find(accounts, "box-2", null))
    }

    @Test
    fun `refuse unknown ambiguous empty and mismatched requests`() {
        val accounts = listOfNotNull(account(), account("b"), account("c", payload("box-3", state = 1)), account("d", payload("box-4")))
        assertNull(MailboxBinding.find(accounts, "box-1", null))
        assertNull(MailboxBinding.find(accounts, "box-3", null))
        assertNull(MailboxBinding.find(accounts, "box-9", null))
        assertNull(MailboxBinding.find(accounts, "", null))
        assertNull(MailboxBinding.find(accounts, null, null))
        assertNull(MailboxBinding.find(accounts, "box-4", "99"))
    }

    @Test
    fun `ignore accounts from other systems and unexpected hosts`() {
        for (other in listOf(
            account(domain = "Other"), account(version = -1), account(tenant = "../x"), account(payload = payload(box = null)),
            account(url = "http://mobile.vulcan.net.pl/city/api"), account(url = "https://evil.test/city/api"),
            account(url = "https://mobile.vulcan.net.pl/other/api"), account(payload = "broken"),
        )) assertNull(other)
    }

    @Test
    fun `the binding changes with every part of the identity`() {
        val original = assertNotNull(account())
        assertEquals(original, account())
        for (changed in listOf(account("b"), account(payload = payload("box-2")), account(payload = payload(pupil = "18")),
            account(tenant = "town", url = "https://mobile.vulcan.net.pl/town/api"))) assertNotEquals(original, changed)
    }

    @Test
    fun `require exactly one web mailbox with the expected key`() {
        assertTrue(MailboxBinding.matches("fixture-box", listOf("other-box", "fixture-box")))
        assertFalse(MailboxBinding.matches("fixture-box", listOf("other-box")))
        assertFalse(MailboxBinding.matches("fixture-box", listOf("fixture-box", "fixture-box")))
        assertFalse(MailboxBinding.matches("", listOf("")))
    }
}
