package app.template.extension.zalo.messages;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OfficialAccountsTest {
    @Test
    public void promoSendersMatchByName() {
        for (String title : new String[] {"zStyle", "ZStyle", "zBusiness", "Zalo Business", " z-Style "}) {
            assertTrue(title, OfficialAccounts.isPromoSender("chat_1_1", title));
            assertTrue(title, OfficialAccounts.isPromoSender("core_undefine", title));
        }
    }

    @Test
    public void otherSendersGroupsAndCallsAreKept() {
        for (String title : new String[] {null, "", "Zalo", "An zStyle", "Business", "Hội zStyle"}) {
            assertFalse(String.valueOf(title), OfficialAccounts.isPromoSender("chat_1_1", title));
        }
        assertFalse(OfficialAccounts.isPromoSender("chat_group", "zStyle"));
        assertFalse(OfficialAccounts.isPromoSender("incoming_call", "zBusiness"));
    }
}
