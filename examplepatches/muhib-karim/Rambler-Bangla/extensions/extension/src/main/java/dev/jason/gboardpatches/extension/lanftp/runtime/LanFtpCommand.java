package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.IOException;

/** Pure-Java FTP control-channel command handler. */
@FunctionalInterface
interface LanFtpCommand {
    void execute(LanFtpSession session, String argument) throws IOException;
}
