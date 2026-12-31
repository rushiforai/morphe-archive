package app.ayham.extension.music.addons;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import org.junit.Test;

/** A short answer nobody needs is read to its end, so its connection can be used again; no other is. */
public class HttpDrainTest {
    private static final class Fake extends HttpURLConnection {
        final long length;
        final int status;
        final InputStream body;
        boolean asked;

        Fake(int status, long length, InputStream body) throws IOException {
            super(new URL("https://h.example/x"));
            this.status = status;
            this.length = length;
            this.body = body;
        }

        @Override
        public long getContentLengthLong() {
            return length;
        }

        @Override
        public int getResponseCode() {
            return status;
        }

        @Override
        public InputStream getInputStream() throws IOException {
            asked = true;
            if (status >= 400) throw new IOException("HTTP " + status);
            return body;
        }

        @Override
        public InputStream getErrorStream() {
            asked = true;
            return status >= 400 ? body : null;
        }

        @Override
        public void connect() {
        }

        @Override
        public void disconnect() {
        }

        @Override
        public boolean usingProxy() {
            return false;
        }
    }

    /** Bytes of the body left unread. */
    private static int left(int status, long length, int size) throws IOException {
        ByteArrayInputStream body = new ByteArrayInputStream(new byte[size]);
        HttpTransport.drain(new Fake(status, length, body));
        return body.available();
    }

    @Test
    public void shortAnswersAreReadToTheirEnd() throws IOException {
        assertEquals(0, left(206, 1, 1));
        assertEquals(0, left(302, 4096, 4096));
        assertEquals(0, left(404, 2000, 2000));
    }

    @Test
    public void longOnesAndUnknownLengthsAreLeft() throws IOException {
        for (long length : new long[]{-1, 0, 4097, 40_000_000}) {
            Fake c = new Fake(200, length, new ByteArrayInputStream(new byte[5000]));
            HttpTransport.drain(c);
            assertEquals("length " + length, false, c.asked);
        }
    }

    @Test
    public void aFailedOrMissingBodyIsNoFailure() throws IOException {
        HttpTransport.drain(new Fake(404, 10, null));
        HttpTransport.drain(new Fake(200, 10, new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("reset");
            }
        }));
    }
}
