package dev.jason.gboardpatches.extension.lanftp.runtime;

/** Honest feature advertisement without Apache defaults such as AUTH TLS or MODE Z. */
final class LanFtpFeatCommand implements LanFtpCommand {
    @Override
    public void execute(LanFtpSession session, String argument) {
        session.resetState();
        session.writeReply(211,
                "Extensions supported\n"
                        + " SIZE\n"
                        + " MDTM\n"
                        + " MFMT\n"
                        + " REST STREAM\n"
                        + " MLST Size;Modify;Type;Perm\n"
                        + " UTF8\n"
                        + " TVFS\n"
                        + "End");
    }
}
