package semicoloncolonel.mobilestream.extension.tubi;

import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Locale;

/**
 * Serves the loaded subtitle file to Tubi's player over HTTP on 127.0.0.1.
 *
 * Tubi's player reads every subtitle file through its OkHttp data source,
 * which cannot open file:// or content:// addresses. The server answers one
 * path, a random token, with the file, and nothing else.
 */
final class LocalSubtitleServer {
    private static final String TAG = "MSP-TUBI-SUBTITLES";

    private static ServerSocket socket;
    private static String path;
    private static File served;

    private LocalSubtitleServer() {
    }

    /** The address of the file, starting the server if needed, or null when there is no file. */
    static synchronized String url(File file) {
        if (!file.isFile()) return null;
        served = file;
        try {
            if (socket == null || socket.isClosed()) {
                // Android refuses socket work on the main thread, where Tubi lists subtitles.
                Throwable[] error = new Throwable[1];
                Thread starter = new Thread(() -> {
                    try {
                        start();
                    } catch (Throwable t) {
                        error[0] = t;
                    }
                });
                starter.start();
                starter.join(2000);
                if (error[0] != null) throw error[0];
                if (socket == null) return null;
            }
            return "http://127.0.0.1:" + socket.getLocalPort() + path;
        } catch (Throwable t) {
            Log.w(TAG, "could not start the subtitle server", t);
            return null;
        }
    }

    private static void start() throws Exception {
        byte[] token = new byte[12];
        new SecureRandom().nextBytes(token);
        StringBuilder hex = new StringBuilder();
        for (byte b : token) hex.append(String.format(Locale.US, "%02x", b));
        path = "/" + hex + ".srt";
        socket = new ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"));
        Thread thread = new Thread(LocalSubtitleServer::serve, "msp-subtitle-server");
        thread.setDaemon(true);
        thread.start();
    }

    private static void serve() {
        while (true) {
            try (Socket client = socket.accept()) {
                client.setSoTimeout(5000);
                answer(client);
            } catch (Throwable t) {
                if (socket.isClosed()) return;
            }
        }
    }

    private static void answer(Socket client) throws Exception {
        BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.US_ASCII));
        String request = in.readLine();
        String line;
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            // Headers are not needed.
        }
        String[] parts = request == null ? new String[0] : request.split(" ");
        OutputStream out = client.getOutputStream();
        File file;
        synchronized (LocalSubtitleServer.class) {
            file = served;
        }
        boolean ok = parts.length >= 2 && (parts[0].equals("GET") || parts[0].equals("HEAD"))
            && parts[1].equals(path) && file != null && file.isFile();
        if (!ok) {
            out.write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n"
                .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            return;
        }
        out.write(("HTTP/1.1 200 OK\r\nContent-Type: application/x-subrip; charset=utf-8\r\n"
            + "Content-Length: " + file.length() + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
        if (parts[0].equals("GET")) {
            try (FileInputStream body = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int n;
                while ((n = body.read(buffer)) > 0) out.write(buffer, 0, n);
            }
        }
        out.flush();
    }
}
