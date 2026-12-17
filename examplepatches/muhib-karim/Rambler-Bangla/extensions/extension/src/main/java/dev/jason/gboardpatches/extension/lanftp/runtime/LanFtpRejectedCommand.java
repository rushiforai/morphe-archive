package dev.jason.gboardpatches.extension.lanftp.runtime;

/** Explicit fail-closed replacement for commands excluded by the product contract. */
final class LanFtpRejectedCommand implements LanFtpCommand {
    private final String command;

    LanFtpRejectedCommand(String command) {
        this.command = command;
    }

    @Override
    public void execute(LanFtpSession session, String argument) {
        try {
            session.writeReply(502, command + " is not supported by LAN FTP Server.");
        } finally {
            LanFtpDataCommandSupport.finish(session);
        }
    }
}
