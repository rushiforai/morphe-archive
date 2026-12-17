package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;

/** Keeps legacy PASV on IPv4 and requires EPSV for IPv6 control sessions. */
final class LanFtpPasvCommand implements LanFtpCommand {
    @Override
    public void execute(LanFtpSession session, String argument) {
        InetAddress local = session.getLocalAddress();
        InetAddress remote = session.getRemoteAddress();
        if (local instanceof Inet6Address || remote instanceof Inet6Address
                || !(local instanceof Inet4Address)) {
            try {
                session.writeReply(522, "Network protocol not supported by PASV; use EPSV.");
            } finally {
                session.resetState();
                session.closeDataConnection();
            }
            return;
        }
        try {
            int port = session.openPassiveSocket();
            byte[] octets = local.getAddress();
            int b1 = octets[0] & 0xFF;
            int b2 = octets[1] & 0xFF;
            int b3 = octets[2] & 0xFF;
            int b4 = octets[3] & 0xFF;
            int p1 = (port >> 8) & 0xFF;
            int p2 = port & 0xFF;
            session.writeReply(227,
                    "Entering Passive Mode (" + b1 + "," + b2 + "," + b3 + "," + b4
                            + "," + p1 + "," + p2 + ")");
        } catch (IOException exception) {
            session.closeDataConnection();
            session.writeReply(425, "Cannot open passive connection.");
        }
    }
}
