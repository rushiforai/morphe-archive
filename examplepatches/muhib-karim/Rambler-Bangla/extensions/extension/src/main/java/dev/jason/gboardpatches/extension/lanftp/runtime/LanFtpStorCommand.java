package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.IOException;
import java.io.OutputStream;
import java.net.SocketException;

import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpTransferCoordinator.TransferReply;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpFile;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.LanFtpFile;

/** STOR implementation that promotes a closed staging file before emitting reply 226. */
final class LanFtpStorCommand implements LanFtpCommand {
    private static final long ABOR_AFTER_DATA_CLOSE_GRACE_MILLIS = 500L;
    private final LanFtpTransferCoordinator transfers;

    LanFtpStorCommand(LanFtpTransferCoordinator transfers) {
        this.transfers = transfers;
    }

    @Override
    public void execute(LanFtpSession session, String requestedPath) {
        long offset = session.getFileOffset();
        boolean handedOff = false;
        try {
            if (requestedPath == null || requestedPath.isBlank()) {
                LanFtpDataCommandSupport.reply(session, 501, "STOR requires a file path.");
                return;
            }
            if (offset != 0L) {
                LanFtpDataCommandSupport.reply(session, 550,
                        "Upload resume is disabled; restart the upload from byte 0.");
                return;
            }
            if (!LanFtpDataCommandSupport.hasPassiveEndpoint(session)) {
                LanFtpDataCommandSupport.reply(
                        session, 503, "PASV or EPSV must be issued before STOR.");
                return;
            }
            if (session.getConfig().readOnly() || !session.getUser().canWrite()) {
                LanFtpDataCommandSupport.reply(
                        session, 550, "FTP export is read-only.");
                return;
            }

            FtpFile file;
            try {
                file = session.getFileSystemView().getFile(requestedPath);
            } catch (Exception exception) {
                LanFtpDataCommandSupport.reply(session, 550, "Invalid FTP upload path.");
                return;
            }
            if (file == null || !file.isWritable() || file.isDirectory()) {
                LanFtpDataCommandSupport.reply(
                        session, 550, "FTP upload target is not writable.");
                return;
            }

            LanFtpDataConnection dataConnection =
                    LanFtpDataCommandSupport.openPassiveConnection(session, "STOR");
            if (dataConnection == null) {
                return;
            }
            if (!transfers.submit(session, "STOR", requestedPath, "upload", -1L,
                    () -> transfer(session, file, dataConnection, offset))) {
                dataConnection.close();
                LanFtpDataCommandSupport.reply(
                        session, 450, "Too many active LAN FTP transfers; retry later.");
                return;
            }
            handedOff = true;
        } finally {
            if (!handedOff) {
                LanFtpDataCommandSupport.finish(session);
            }
        }
    }

    private TransferReply transfer(LanFtpSession session, FtpFile file,
            LanFtpDataConnection dataConnection, long offset) {
        try {
            long transferred;
            try (OutputStream output = LanFtpTransferProgress.output(
                    session, file.createOutputStream(offset))) {
                transferred = dataConnection.transferFromClient(output);
            }
            if (transfers.awaitCancellationRequest(
                    session, ABOR_AFTER_DATA_CLOSE_GRACE_MILLIS)) {
                boolean discarded = abort(file);
                return new TransferReply(discarded ? 426 : 451, discarded
                        ? "Upload cancelled; incomplete data was discarded."
                        : "Upload cancelled; incomplete data cleanup failed.");
            }
            try {
                complete(file);
            } catch (IOException exception) {
                boolean discarded = abort(file);
                return new TransferReply(discarded ? 551 : 451,
                        "Upload received but could not be safely promoted"
                                + (discarded ? "; incomplete data was discarded: "
                                        : "; incomplete data cleanup failed: ")
                                + LanFtpDataCommandSupport.safeReason(exception));
            }
            session.publishTransferredBytes(transferred);
            return new TransferReply(226, "Transfer complete (" + transferred + " bytes).");
        } catch (SocketException exception) {
            boolean discarded = abort(file);
            return new TransferReply(discarded ? 426 : 451, discarded
                    ? "Data connection closed; incomplete data was discarded."
                    : "Data connection closed; incomplete data cleanup failed.");
        } catch (IOException exception) {
            boolean discarded = abort(file);
            int code = !discarded ? 451
                    : transfers.isCancellationRequested(session) ? 426 : 551;
            return new TransferReply(code, "Upload failed; incomplete data "
                    + (discarded ? "was discarded: " : "cleanup failed: ")
                    + LanFtpDataCommandSupport.safeReason(exception));
        } catch (Throwable throwable) {
            boolean discarded = abort(file);
            return new TransferReply(451, discarded
                    ? "Upload failed; incomplete data was discarded."
                    : "Upload failed; incomplete data cleanup failed.");
        }
    }

    private static void complete(FtpFile file) throws IOException {
        if (file instanceof LanFtpFile lanFile) {
            lanFile.completeUpload();
        }
    }

    private static boolean abort(FtpFile file) {
        if (file instanceof LanFtpFile lanFile) {
            return lanFile.abortUpload();
        }
        return true;
    }
}
