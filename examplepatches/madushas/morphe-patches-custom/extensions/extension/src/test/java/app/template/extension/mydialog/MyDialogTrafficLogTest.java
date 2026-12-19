package app.template.extension.mydialog;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

/**
 * The data-viewer feed: bounded ring buffer of the app's own account/service API
 * payloads, captured from the RN networking layer, with secret-bearing fields
 * redacted and non-service payloads dropped at ingress.
 */
public class MyDialogTrafficLogTest {

    private static String balance(String amount) {
        return "{\"account_balance\":\"" + amount + "\",\"balance_before\":\"" + amount
                + "\",\"balance_after\":\"0.00\"}";
    }

    @Test
    public void keepsServicePayloads() {
        assertTrue(MyDialogTrafficLog.isServicePayload(
                "https://selfcare.dialog.lk/scapp_6_0_1/index.php?r=/scapp/balance", balance("247.50")));
        assertTrue(MyDialogTrafficLog.isServicePayload(
                "https://selfcare.dialog.lk/index.php?r=/scapp/usage", "{\"current_usage\":\"12GB\"}"));
        assertTrue(MyDialogTrafficLog.isServicePayload(
                "https://selfcare.dialog.lk/index.php?r=/scapp/plans", "{\"basePlan\":\"Smart 499\"}"));
        assertTrue(MyDialogTrafficLog.isServicePayload(
                "https://selfcare.dialog.lk/index.php?r=/scapp/tier", "{\"tierPoints\":1234}"));
        assertTrue(MyDialogTrafficLog.isServicePayload(
                "https://selfcare.dialog.lk/index.php?r=/scapp/quota", "{\"dayTimeQuota\":\"5GB\"}"));
        assertTrue(MyDialogTrafficLog.isServicePayload(
                "https://selfcare.dialog.lk/index.php?r=/scapp/devices", "{\"deviceModel\":\"SM-A146\"}"));
    }

    @Test
    public void dropsNonServicePayloads() {
        assertFalse(MyDialogTrafficLog.isServicePayload(
                "https://api2.appsflyer.com/inappevent/", "{\"event\":\"login\"}"));
        assertFalse(MyDialogTrafficLog.isServicePayload(
                "https://selfcare.dialog.lk/index.php?r=/scapp/login", "{\"access_token\":\"x\"}"));
        assertFalse(MyDialogTrafficLog.isServicePayload(
                "https://fcm.googleapis.com/fcm/send", "{\"to\":\"device\"}"));
        assertFalse(MyDialogTrafficLog.isServicePayload(
                "https://selfcare.dialog.lk/index.php?r=/scapp/appConfig", "{\"localConfig\":{}}"));
        assertFalse(MyDialogTrafficLog.isServicePayload(
                "https://selfcare.dialog.lk/index.php?r=/scapp/usage", "<html>error page</html>"));
    }

    @Test
    public void redactsSecretBearingFieldsWhateverTheCasing() {
        String redacted = MyDialogTrafficLog.redact(
                "{\"access_token\":\"eyJhbGciOi\",\"Password\":\"hunter2\",\"otp\":\"99112\","
                        + "\"refreshToken\":\"r1\",\"session_id\":\"s1\",\"balance\":\"247.50\"}");
        assertFalse(redacted.contains("eyJhbGciOi"));
        assertFalse(redacted.contains("hunter2"));
        assertFalse(redacted.contains("99112"));
        assertFalse(redacted.contains("\"r1\""));
        assertFalse(redacted.contains("\"s1\""));
        assertTrue(redacted.contains("247.50"));
    }

    @Test
    public void redactionReplacesTheValueNotTheKey() {
        String redacted = MyDialogTrafficLog.redact("{\"access_token\":\"abc\"}");
        assertTrue(redacted.contains("access_token"));
        assertTrue(redacted.contains(MyDialogTrafficLog.REDACTED));
    }

    @Test
    public void entryCarriesUrlBodyAndTimestamp() {
        long before = System.currentTimeMillis();
        MyDialogTrafficLog.Entry entry = MyDialogTrafficLog.newEntry(
                "https://selfcare.dialog.lk/index.php?r=/scapp/balance", balance("10.00"));
        assertTrue(entry.timestampMillis >= before);
        assertTrue(entry.url.contains("/scapp/balance"));
        assertTrue(entry.body.contains("247.50") || entry.body.contains("10.00"));
    }

    @Test
    public void entriesAreBounded() {
        MyDialogTrafficLog.clearForTest();
        for (int i = 0; i < MyDialogTrafficLog.MAX_ENTRIES + 5; i++) {
            MyDialogTrafficLog.record(
                    "https://selfcare.dialog.lk/index.php?r=/scapp/balance",
                    balance(String.valueOf(i) + ".00"));
        }
        List<MyDialogTrafficLog.Entry> entries = MyDialogTrafficLog.entries();
        assertEquals(MyDialogTrafficLog.MAX_ENTRIES, entries.size());
        // oldest evicted, newest last
        assertTrue(entries.get(MyDialogTrafficLog.MAX_ENTRIES - 1).body.contains(
                (MyDialogTrafficLog.MAX_ENTRIES + 4) + ".00"));
        MyDialogTrafficLog.clearForTest();
    }

    @Test
    public void recordDropsIrrelevantPayloads() {
        MyDialogTrafficLog.clearForTest();
        MyDialogTrafficLog.record("https://api2.appsflyer.com/inappevent/", "{\"event\":\"login\"}");
        assertTrue(MyDialogTrafficLog.entries().isEmpty());
        MyDialogTrafficLog.record(
                "https://selfcare.dialog.lk/index.php?r=/scapp/balance", balance("5.00"));
        assertEquals(1, MyDialogTrafficLog.entries().size());
        MyDialogTrafficLog.clearForTest();
    }

    @Test
    public void bodiesAreSizeCapped() {
        StringBuilder huge = new StringBuilder("{\"account_balance\":\"");
        for (int i = 0; i < 20_000; i++) huge.append('x');
        huge.append("\"}");
        String stored = MyDialogTrafficLog.newEntry(
                "https://selfcare.dialog.lk/index.php?r=/scapp/balance", huge.toString()).body;
        assertTrue(stored.length() < MyDialogTrafficLog.MAX_BODY_CHARS + 32); // truncation marker only
    }
}