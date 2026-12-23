import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

/**
 * A Roku for Rumble to cast to, run on the emulator itself by bin/fake-roku. It answers Rumble's search (SSDP) and the
 * four requests Rumble makes of a Roku (its External Control Protocol): the device's name, what the player does,
 * starting a video and the Play and Back keys. Every video is 30 minutes long and starts one minute in. The commands
 * are printed.
 */
public final class FakeRoku {
    private static final String CHANNEL = "278623";
    private static final int PORT = 8060;
    private static String state = "close";
    private static long position = 60_000;
    private static long since;

    public static void main(String[] args) throws Exception {
        String ip = args[0];
        Thread search = new Thread(() -> answerSearches(ip));
        search.setDaemon(true);
        search.start();
        ServerSocket server = new ServerSocket(PORT, 50, InetAddress.getByName(ip));
        say("Fake Roku at " + ip + ":" + PORT);
        while (true) {
            Socket socket = server.accept();
            new Thread(() -> {
                try (Socket s = socket) {
                    answer(s);
                } catch (IOException e) {
                    say("" + e);
                }
            }).start();
        }
    }

    private static void answerSearches(String ip) {
        try (MulticastSocket socket = new MulticastSocket(1900)) {
            InetSocketAddress group = new InetSocketAddress("239.255.255.250", 1900);
            for (NetworkInterface network : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                try {
                    socket.joinGroup(group, network);
                } catch (IOException ignored) {
                    // A network without multicast.
                }
            }
            byte[] buffer = new byte[4096];
            byte[] reply = ("HTTP/1.1 200 OK\r\nST: roku:ecp\r\nLocation: http://" + ip + ":" + PORT
                    + "/\r\nUSN: uuid:roku:ecp:FAKE0001\r\n\r\n").getBytes(StandardCharsets.UTF_8);
            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                if (new String(buffer, 0, packet.getLength(), StandardCharsets.UTF_8).contains("roku:ecp")) {
                    socket.send(new DatagramPacket(reply, reply.length, packet.getSocketAddress()));
                }
            }
        } catch (IOException e) {
            say("no longer answers searches: " + e);
        }
    }

    private static void answer(Socket socket) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        String request = in.readLine();
        if (request == null) return;
        for (String header = in.readLine(); header != null && !header.isEmpty(); ) header = in.readLine();
        byte[] body = respond(request, request.split(" ")[1]).getBytes(StandardCharsets.UTF_8);
        OutputStream out = socket.getOutputStream();
        out.write(("HTTP/1.1 200 OK\r\nContent-Type: text/xml\r\nContent-Length: " + body.length
                + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(body);
        out.flush();
    }

    private static synchronized String respond(String request, String path) {
        long now = System.currentTimeMillis();
        if (state.equals("play")) position += now - since;
        since = now;
        if (path.startsWith("/query/device-info")) {
            return "<device-info><user-device-name>Fake Roku</user-device-name></device-info>";
        }
        if (path.startsWith("/query/media-player")) {
            if (state.equals("close")) return "<player error=\"false\" state=\"close\"/>";
            return "<player error=\"false\" state=\"" + state + "\"><plugin id=\"" + CHANNEL + "\" name=\"Rumble\"/><position>"
                    + position + " ms</position><duration>1800000 ms</duration><is_live>false</is_live></player>";
        }
        if (path.startsWith("/launch/") || path.startsWith("/input")) state = "play";
        else if (path.equals("/keypress/Play")) state = state.equals("play") ? "pause" : "play";
        else if (path.equals("/keypress/Back")) state = "close";
        say(request.replace(" HTTP/1.1", "") + ": " + state);
        return "";
    }

    private static void say(String line) {
        System.out.println(line);
        System.out.flush();
    }
}
