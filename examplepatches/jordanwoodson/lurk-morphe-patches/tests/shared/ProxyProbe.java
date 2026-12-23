import io.github.jordanwoodson.extension.shared.LurkHttp;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * The patched app's LurkHttp behind the proxies of proxy_server.py, on Android's own ProxySelector. Android gives a
 * process the network's HTTP proxy through the same system properties. It has no setting for a SOCKS proxy, so that
 * one only exists here, and for an app that sets the property itself.
 */
public final class ProxyProbe {
    private static final int TIMEOUT_MS = 1500;

    private static String get(String url) throws IOException {
        try (LurkHttp.Response response = LurkHttp.open(new LurkHttp.Request(url).timeouts(TIMEOUT_MS, TIMEOUT_MS))) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int n; (n = response.body.read(buffer)) > 0; ) out.write(buffer, 0, n);
            return response.status + " " + out;
        }
    }

    private static void proxy(String name, String port) {
        for (String type : new String[]{"http.proxy", "https.proxy", "socksProxy"}) {
            boolean mine = type.startsWith("socks") == name.startsWith("socks");
            if (mine) {
                System.setProperty(type + "Host", "127.0.0.1");
                System.setProperty(type + "Port", port);
            } else {
                System.clearProperty(type + "Host");
                System.clearProperty(type + "Port");
            }
        }
    }

    /** Arguments: name port, for each proxy; or live, a proxy's name and port, and a URL to ask through it. */
    public static void main(String[] args) {
        int failures = 0;
        if (args[0].equals("live")) {
            proxy(args[1], args[2]);
            try {
                String answer = get(args[3]);
                if (!answer.startsWith("200 ")) throw new IOException(answer.substring(0, Math.min(80, answer.length())));
                System.out.println("PASS " + args[1] + ": " + args[3] + ", " + answer.length() + " bytes over TLS");
            } catch (IOException e) {
                System.out.println("FAIL " + args[1] + ": " + args[3] + ": " + e);
                failures++;
            }
            System.exit(failures);
        }
        for (int i = 0; i + 1 < args.length; i += 2) {
            String name = args[i];
            proxy(name, args[i + 1]);
            // A host of its own each time, so no kept connection answers. Only the proxy knows the name.
            String host = name + ".lurk.invalid";
            boolean works = !name.contains("-");
            long start = System.nanoTime();
            String got;
            boolean ok;
            try {
                got = get("http://" + host + "/thing");
                ok = works && got.equals("200 through " + name);
            } catch (IOException e) {
                got = e.getClass().getSimpleName() + ": " + e.getMessage();
                // The message may end up in a bug report: no address of the device or of its proxy.
                ok = !works && !got.matches("(?s).*\\d+\\.\\d+\\.\\d+\\.\\d+.*");
            } catch (RuntimeException e) {
                got = "not an IOException: " + e;
                ok = false;
            }
            long took = (System.nanoTime() - start) / 1_000_000;
            // A connect and a read, each bounded by the timeout, and room for a slow emulator.
            if (took > 2 * TIMEOUT_MS + 1000) ok = false;
            if (!ok) failures++;
            System.out.println((ok ? "PASS " : "FAIL ") + name + ": " + got + " (" + took + " ms)");
        }
        System.exit(failures == 0 ? 0 : 1);
    }
}
