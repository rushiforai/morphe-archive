package dev.jason.gboardpatches.extension.lanftp.runtime;

/** Accepts common TYPE commands while keeping all file payloads byte-exact binary. */
final class LanFtpTypeCommand implements LanFtpCommand {
    @Override
    public void execute(LanFtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "TYPE requires A or I.");
            return;
        }
        char type = Character.toUpperCase(argument.trim().charAt(0));
        if (type != 'A' && type != 'I') {
            session.writeReply(504, "Only TYPE A and TYPE I are supported.");
            return;
        }
        session.writeReply(200, "TYPE " + type + " accepted; file payloads remain binary.");
    }
}
