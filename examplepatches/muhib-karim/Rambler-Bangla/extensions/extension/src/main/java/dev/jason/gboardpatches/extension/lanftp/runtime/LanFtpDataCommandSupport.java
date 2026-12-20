package dev.jason.gboardpatches.extension.lanftp.runtime;

final class LanFtpDataCommandSupport {
    private LanFtpDataCommandSupport() {}

    static boolean hasPassiveEndpoint(LanFtpSession session) { return session.hasPassiveEndpoint(); }

    static LanFtpDataConnection openPassiveConnection(LanFtpSession session, String command) {
        session.writeReply(150, "Opening passive data connection for " + command + ".");
        try { return session.openDataConnection(); }
        catch (Exception e) { reply(session, 425, "Could not open the passive data connection."); return null; }
    }

    static void reply(LanFtpSession session, int code, String message) { session.writeReply(code, message); }

    static String safeReason(Throwable throwable) {
        String msg = throwable.getMessage();
        return msg == null || msg.trim().isEmpty() ? throwable.getClass().getSimpleName()
                : msg.replace('\r', ' ').replace('\n', ' ');
    }

    static void finish(LanFtpSession session) {
        try {
            session.resetState();
        } catch (Throwable ignored) {
        } finally {
            try { session.closeDataConnection(); } catch (Throwable ignored) {}
        }
    }
}
