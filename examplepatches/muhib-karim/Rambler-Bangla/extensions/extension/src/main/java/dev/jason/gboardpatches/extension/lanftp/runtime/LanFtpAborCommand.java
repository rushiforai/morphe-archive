package dev.jason.gboardpatches.extension.lanftp.runtime;

/** ABOR actively closes the data socket and waits for descriptor cleanup before 226. */
final class LanFtpAborCommand implements LanFtpCommand {
    private static final long CANCEL_TIMEOUT_MILLIS = 5_000L;
    private final LanFtpTransferCoordinator transfers;

    LanFtpAborCommand(LanFtpTransferCoordinator transfers) {
        this.transfers = transfers;
    }

    @Override
    public void execute(LanFtpSession session, String argument) {
        boolean completed = transfers.cancelAndAwait(session, CANCEL_TIMEOUT_MILLIS);
        LanFtpDataCommandSupport.reply(
                session,
                completed ? 226 : 451,
                completed
                        ? "ABOR completed; data connection closed."
                        : "ABOR timed out while closing the data task.");
        LanFtpDataCommandSupport.finish(session);
    }
}
