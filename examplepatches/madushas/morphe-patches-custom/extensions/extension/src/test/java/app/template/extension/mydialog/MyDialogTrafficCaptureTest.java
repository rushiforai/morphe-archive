package app.template.extension.mydialog;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

/**
 * The reflection sink: an okhttp3.Response-shaped object (whatever okhttp build the
 * app bundles) must feed the log, and any failure must be swallowed silently.
 */
public class MyDialogTrafficCaptureTest {

    /** Minimal okhttp3 shape: request().url() + peekBody(long).string(). */
    static final class FakeUrl {
        @Override
        public String toString() {
            return "https://selfcare.dialog.lk/index.php?r=/scapp/balance";
        }
    }

    static final class FakeRequest {
        FakeRequest() {
        }

        public Object url() {
            return new FakeUrl();
        }
    }

    static final class FakeBody {
        FakeBody() {
        }

        public String string() {
            return "{\"account_balance\":\"247.50\",\"access_token\":\"eyJsecret\"}";
        }
    }

    static final class FakeResponse {
        FakeResponse() {
        }

        public Object request() {
            return new FakeRequest();
        }

        public Object peekBody(long bytes) {
            return new FakeBody();
        }
    }

    /** Wrong shape: the sink must not throw nor store. */
    static final class BrokenResponse {
        BrokenResponse() {
        }

        public Object request() {
            throw new IllegalStateException("boom");
        }
    }

    static final class WrongArityResponse {
        WrongArityResponse() {
        }

        public Object request() {
            return new FakeRequest();
        }

        public Object peekBody(String notALong) {
            return new FakeBody();
        }
    }

    @After
    public void tearDown() {
        MyDialogTrafficLog.clearForTest();
    }

    @Test
    public void recordsAServiceResponseAndRedactsSecrets() {
        MyDialogTrafficCapture.record(new FakeResponse());
        assertEquals(1, MyDialogTrafficLog.entries().size());
        String stored = MyDialogTrafficLog.entries().get(0).body;
        assertTrue(stored.contains("247.50"));
        assertTrue(!stored.contains("eyJsecret"));
    }

    @Test
    public void swallowingFailures() {
        MyDialogTrafficCapture.record(new BrokenResponse());
        MyDialogTrafficCapture.record(new WrongArityResponse());
        MyDialogTrafficCapture.record(null);
        MyDialogTrafficCapture.record("not a response");
        assertTrue(MyDialogTrafficLog.entries().isEmpty());
    }
}