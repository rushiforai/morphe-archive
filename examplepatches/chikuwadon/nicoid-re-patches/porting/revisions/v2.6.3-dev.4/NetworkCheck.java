import java.util.Arrays;
import okio.Buffer;
import okio.ByteString;
import okio.Throttler;
import okhttp3.Request;

public final class NetworkCheck {
    public static void main(String[] args) throws Exception {
        Request request = new Request.Builder().url("https://example.org/a b").build();
        if (!request.url().encodedPath().equals("/a%20b")) throw new AssertionError();
        try (Buffer b = new Buffer(); Buffer out = new Buffer()) {
            b.writeUtf8("動画 0123");
            ByteString original = b.snapshot();
            if (!original.equals(ByteString.decodeBase64(original.base64Url()))) throw new AssertionError();
            Throttler t = new Throttler();
            t.bytesPerSecond(0L);
            t.sink(out).write(b, b.size());
            if (!Arrays.equals(original.toByteArray(), out.readByteArray())) throw new AssertionError();
        }
        System.out.println("PASS OkHttp URL, Okio UTF-8, Base64 URL and Throttler");
    }
}
