package dev.jason.gboardpatches.extension.lanftp.runtime;

/** Allows stream mode only; MODE Z compression is deliberately unavailable. */
final class LanFtpModeCommand implements LanFtpCommand {
    @Override
    public void execute(LanFtpSession session, String argument) {
        if (argument != null && !argument.isBlank()
                && Character.toUpperCase(argument.trim().charAt(0)) == 'S') {
            session.writeReply(200, "MODE S enabled.");
            return;
        }
        session.writeReply(504, "Only MODE S is supported.");
    }
}
