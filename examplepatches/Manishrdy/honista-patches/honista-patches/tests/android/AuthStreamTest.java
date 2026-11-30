import X.LocalSponsoredFilter;
import dalvik.system.DexClassLoader;
import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

/** Synthetic data only; runs separately from the app and never attempts login. */
public final class AuthStreamTest {
    static final class Request { public URI url; Request(String path) { url = URI.create("https://i.instagram.com" + path); } }
    static final class Response { public Request A00; Response(String path) { A00 = new Request(path); } }
    static final class Untouched extends ByteArrayInputStream {
        int reads;
        Untouched(byte[] bytes) { super(bytes); }
        @Override public synchronized int read(byte[] b, int off, int len) { reads++; return super.read(b, off, len); }
        @Override public synchronized int read() { reads++; return super.read(); }
    }
    public static void main(String[] args) throws Exception {
        byte[] body = "synthetic non-JSON authentication response".getBytes(StandardCharsets.UTF_8);
        for (String path : new String[]{"/api/v1/accounts/login/", "/api/v1/bloks/apps/com.bloks.www.bloks.caa.login.async.send_login_request/", "/api/v1/attestation/create_android_keystore/"}) {
            Untouched source = new Untouched(body);
            InputStream result = LocalSponsoredFilter.stream(new Response(path), source);
            if (result != source || source.reads != 0 || source.available() != body.length)
                throw new AssertionError("Authentication stream was touched: " + path);
        }
        ByteArrayInputStream feed = new ByteArrayInputStream("{\"items\":[{\"id\":\"ordinary\"},{\"is_ad\":true}]}".getBytes(StandardCharsets.UTF_8));
        InputStream filtered = LocalSponsoredFilter.stream(new Response("/api/v1/feed/timeline/"), feed);
        ByteArrayOutputStream out = new ByteArrayOutputStream(); byte[] buf = new byte[256]; int n;
        while ((n=filtered.read(buf))!=-1) out.write(buf,0,n);
        if (new JSONObject(out.toString("UTF-8")).getJSONArray("items").length()!=1) throw new AssertionError("Feed filtering lost");
        ClassLoader module = new DexClassLoader(args[0], args[1], null, AuthStreamTest.class.getClassLoader());
        InputStream original = new ByteArrayInputStream(body);
        InputStream wrapper = (InputStream) module.loadClass("X.Y.e0").getConstructor(InputStream.class).newInstance(original);
        if (original.read()!=-1 || wrapper.read()==-1) throw new AssertionError("Unexpected frozen module behavior");
        System.out.println("PASS: authentication streams untouched; feed filtering retained; frozen wrapper consumes original stream");
    }
}
