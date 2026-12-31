// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import java.io.*;
import java.net.*;
import java.util.Arrays;
import javax.net.ssl.HttpsURLConnection;

/** One call, one provider. Neither redirects nor other destinations are network inputs. */
final class Upload {
    interface Connect { HttpsURLConnection open(URL url) throws IOException; }
    private final Connect transport;
    private volatile HttpsURLConnection active;
    private volatile boolean cancelled;

    Upload() { this(url -> (HttpsURLConnection) url.openConnection()); }
    Upload(Connect transport) { this.transport = transport; }

    void cancel() {
        cancelled = true;
        HttpsURLConnection request = active;
        if (request != null) request.disconnect();
    }
    void check() throws InterruptedIOException {
        if (cancelled || Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
    }

    String send(Choice engine, byte[] jpeg) throws Exception {
        check();
        Providers adapter = Providers.forChoice(engine);
        if (CookieHandler.getDefault() != null) throw new IOException("Cookie store active");
        byte[] bytes = adapter.body(jpeg);
        try {
            check();
            HttpsURLConnection c = transport.open(new URL(adapter.endpoint));
            active = c;
            check();
            c.setConnectTimeout(10000);
            c.setReadTimeout(15000);
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setDoOutput(true);
            c.setRequestMethod("POST");
            c.setFixedLengthStreamingMode(bytes.length);
            c.setRequestProperty("Content-Type", adapter.contentType());
            c.setRequestProperty("User-Agent", "LensEnhanced/0.1");
            c.setRequestProperty("Cache-Control", "no-store");
            check();
            try (OutputStream out = c.getOutputStream()) {
                for (int i = 0; i < bytes.length; i += 8192) {
                    check();
                    out.write(bytes, i, Math.min(bytes.length - i, 8192));
                }
            }
            check();
            int status = c.getResponseCode();
            if (status == 401 || status == 403 || status == 429) throw new Denied();
            String redirect = c.getHeaderField("Location");
            byte[] response = new byte[0];
            if (status == 200 && engine == Choice.YANDEX) {
                try (InputStream input = c.getInputStream()) {
                    response = readBounded(input, 65536);
                }
            }
            check();
            return adapter.result(status, redirect, response);
        } finally {
            if (bytes != jpeg) Arrays.fill(bytes, (byte) 0);
            HttpsURLConnection request = active;
            active = null;
            if (request != null) request.disconnect();
        }
    }

    static byte[] readBounded(InputStream input, int limit) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] block = new byte[8192];
        int n;
        while ((n = input.read(block)) != -1) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            if (n > limit - output.size()) throw new IOException("Input too large");
            output.write(block, 0, n);
        }
        return output.toByteArray();
    }
    static final class Denied extends IOException {}
}
