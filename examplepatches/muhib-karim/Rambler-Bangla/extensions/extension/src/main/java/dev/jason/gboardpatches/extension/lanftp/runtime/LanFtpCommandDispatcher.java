package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.*;
import java.util.*;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpTransferCoordinator.TransferReply;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.*;

final class LanFtpCommandDispatcher {
    private static final int MAX_LOGIN_FAILURES = 3;
    private static final long LOGIN_FAILURE_DELAY_MILLIS = 500L, ABOR_GRACE_MILLIS = 500L, CANCEL_TIMEOUT_MILLIS = 5_000L, SIX_MONTHS_MILLIS = 15_552_000_000L;
    private static final DateTimeFormatter LIST_RECENT = DateTimeFormatter.ofPattern("MMM dd HH:mm", Locale.US).withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter LIST_OLD = DateTimeFormatter.ofPattern("MMM dd  yyyy", Locale.US).withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter COMPACT_UTC = DateTimeFormatter.ofPattern("uuuuMMddHHmmss", Locale.US).withResolverStyle(ResolverStyle.STRICT).withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter MLST_UTC = DateTimeFormatter.ofPattern("uuuuMMddHHmmss.SSS", Locale.US).withResolverStyle(ResolverStyle.STRICT).withZone(ZoneOffset.UTC);
    private static final Set<String> PRE_AUTH = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "USER", "PASS", "QUIT", "NOOP", "FEAT", "SYST", "OPTS", "PORT", "EPRT", "SITE", "APPE", "STOU")));

    private final Map<String, LanFtpCommand> commands = new HashMap<>();
    private final LanFtpTransferCoordinator transfers;

    LanFtpCommandDispatcher(LanFtpTransferCoordinator transfers) {
        this.transfers = transfers;
        commands.put("USER", this::handleUser); commands.put("PASS", this::handlePass);
        commands.put("QUIT", (s, a) -> { s.writeReply(221, "Goodbye."); s.requestDisconnect(); });
        commands.put("NOOP", (s, a) -> s.writeReply(200, "Command okay."));
        commands.put("SYST", (s, a) -> s.writeReply(215, "UNIX Type: L8"));
        commands.put("FEAT", (s, a) -> { s.resetState(); s.writeReply(211, "Extensions supported\n SIZE\n MDTM\n MFMT\n REST STREAM\n MLST Size;Modify;Type;Perm\n UTF8\n TVFS\nEnd"); });
        commands.put("OPTS", this::handleOpts); commands.put("TYPE", this::handleType);
        commands.put("MODE", (s, a) -> s.writeReply(!isBlank(a) && Character.toUpperCase(a.trim().charAt(0)) == 'S' ? 200 : 504, !isBlank(a) && Character.toUpperCase(a.trim().charAt(0)) == 'S' ? "MODE S enabled." : "Only MODE S is supported."));
        commands.put("STRU", (s, a) -> s.writeReply(!isBlank(a) && Character.toUpperCase(a.trim().charAt(0)) == 'F' ? 200 : 504, !isBlank(a) && Character.toUpperCase(a.trim().charAt(0)) == 'F' ? "Command STRU okay." : "Only STRU F is supported."));
        commands.put("PWD", this::handlePwd); commands.put("XPWD", this::handlePwd);
        commands.put("CWD", this::handleCwd); commands.put("XCWD", this::handleCwd);
        commands.put("CDUP", (s, a) -> changeDir(s, "..", "Cannot change above export root."));
        commands.put("XCUP", (s, a) -> changeDir(s, "..", "Cannot change above export root."));
        commands.put("PASV", this::handlePasv); commands.put("EPSV", this::handleEpsv);
        commands.put("LIST", (s, a) -> handleList(s, a, ListingFormat.LIST));
        commands.put("NLST", (s, a) -> handleList(s, a, ListingFormat.NLST));
        commands.put("MLSD", (s, a) -> handleList(s, a, ListingFormat.MLSD));
        commands.put("MLST", this::handleMlst); commands.put("SIZE", this::handleSize);
        commands.put("MDTM", this::handleMdtm); commands.put("MFMT", this::handleMfmt);
        commands.put("REST", this::handleRest); commands.put("RETR", this::handleRetr);
        commands.put("STOR", this::handleStor); commands.put("ABOR", this::handleAbor);
        commands.put("DELE", this::handleDele); commands.put("MKD", this::handleMkd); commands.put("XMKD", this::handleMkd);
        commands.put("RMD", this::handleRmd); commands.put("XRMD", this::handleRmd);
        commands.put("RNFR", this::handleRnfr); commands.put("RNTO", this::handleRnto);
        for (String rej : new String[]{"PORT", "EPRT", "SITE", "APPE", "STOU"}) commands.put(rej, new LanFtpRejectedCommand(rej));
    }

    LanFtpCommand getCommand(String name) { return name == null ? null : commands.get(name.toUpperCase(Locale.ROOT)); }

    void dispatch(LanFtpSession session, String rawLine) throws IOException {
        if (rawLine == null || rawLine.isEmpty() || rawLine.charAt(0) == ' ') {
            session.clearRenameState(); session.writeReply(500, "Syntax error, command unrecognized."); return;
        }
        int sp = rawLine.indexOf(' ');
        String name = (sp < 0 ? rawLine : rawLine.substring(0, sp)).toUpperCase(Locale.ROOT), arg = sp < 0 ? null : rawLine.substring(sp + 1);
        if (name.isEmpty()) { session.clearRenameState(); session.writeReply(500, "Syntax error, command unrecognized."); return; }
        if (!"RNTO".equals(name)) session.clearRenameState();
        LanFtpCommand cmd = commands.get(name);
        if (cmd == null) { session.writeReply(502, "Command " + sanitizeName(name) + " not implemented."); return; }
        if (!session.isLoggedIn() && !PRE_AUTH.contains(name)) { session.writeReply(530, "Access denied."); return; }
        cmd.execute(session, arg);
    }

    private void handleUser(LanFtpSession s, String arg) {
        if (isBlank(arg)) { s.writeReply(501, "Syntax error in parameters or arguments."); return; }
        s.setPendingUsername(arg); s.writeReply(331, "User name okay, need password for " + arg + ".");
    }

    private void handlePass(LanFtpSession s, String arg) {
        String pending = s.getPendingUsername();
        if (pending == null) { s.writeReply(503, "Login with USER first."); return; }
        LanFtpLoginRateLimiter limiter = s.getLoginRateLimiter();
        String peer = s.getPeerHostAddress();
        if (limiter != null && !limiter.isAllowed(peer, System.currentTimeMillis())) {
            s.writeReply(421, "Too many failed FTP logins from this LAN; retry later."); s.requestDisconnect(); return;
        }
        FtpUser auth;
        try {
            auth = s.getConfig().allowAnonymous() && LanFtpUserManager.ANONYMOUS_USERNAME.equals(pending)
                    ? s.getUserManager().authenticateAnonymous() : s.getUserManager().authenticate(pending, arg == null ? "" : arg);
        } catch (LanFtpUserManager.AuthenticationFailedException rej) {
            s.setPendingUsername(null);
            if (limiter != null) limiter.recordFailure(peer, System.currentTimeMillis());
            try { Thread.sleep(LOGIN_FAILURE_DELAY_MILLIS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            s.writeReply(530, "Authentication failed.");
            if (s.incrementLoginFailures() >= MAX_LOGIN_FAILURES) s.requestDisconnect();
            return;
        }
        if (s.hasMaxLoggedInCapacity()) { s.writeReply(421, "Maximum concurrent FTP sessions reached."); s.requestDisconnect(); return; }
        FtpFileSystemView view = null;
        try { view = s.getFileSystemFactory().createFileSystemView(auth); } catch (IOException ignored) {}
        if (view == null) { s.writeReply(530, "Unable to open FTP home directory."); s.requestDisconnect(); return; }
        if (limiter != null) limiter.recordSuccess(peer);
        s.completeLogin(auth, view);
        s.writeReply(230, "User logged in, proceed.");
    }

    private void handleOpts(LanFtpSession s, String arg) {
        if (isBlank(arg)) { s.writeReply(501, "OPTS requires an option name."); return; }
        String t = arg.trim(); int sp = t.indexOf(' ');
        String opt = (sp < 0 ? t : t.substring(0, sp)).toUpperCase(Locale.ROOT), val = sp < 0 ? "" : t.substring(sp + 1).trim();
        if ("UTF8".equals(opt) || "UTF-8".equals(opt)) s.writeReply(val.isEmpty() || "ON".equalsIgnoreCase(val) ? 200 : 501, val.isEmpty() || "ON".equalsIgnoreCase(val) ? "Command OPTS okay." : "UTF-8 mode cannot be disabled.");
        else s.writeReply("MLST".equals(opt) ? 200 : 501, "MLST".equals(opt) ? "Command OPTS okay." : "Option not implemented.");
    }

    private void handleType(LanFtpSession s, String arg) {
        if (isBlank(arg)) { s.writeReply(501, "TYPE requires A or I."); return; }
        char type = Character.toUpperCase(arg.trim().charAt(0));
        s.writeReply(type == 'A' || type == 'I' ? 200 : 504, type == 'A' || type == 'I' ? "TYPE " + type + " accepted; file payloads remain binary." : "Only TYPE A and TYPE I are supported.");
    }

    private void handlePwd(LanFtpSession s, String a) { s.writeReply(257, "\"" + s.getFileSystemView().getWorkingDirectory().getAbsolutePath().replace("\"", "\"\"") + "\" is current directory."); }

    private void handleCwd(LanFtpSession s, String arg) {
        if (arg == null || arg.isEmpty()) s.writeReply(501, "CWD requires a directory path.");
        else changeDir(s, arg, "Invalid directory path.");
    }

    private void changeDir(LanFtpSession s, String target, String errMsg) {
        try {
            if (s.getFileSystemView().changeWorkingDirectory(target)) {
                s.writeReply(250, "Directory changed to \"" + s.getFileSystemView().getWorkingDirectory().getAbsolutePath().replace("\"", "\"\"") + "\"");
            } else s.writeReply(550, "..".equals(target) ? "Cannot change to parent directory." : "No such directory.");
        } catch (IOException e) { s.writeReply(550, errMsg); }
    }

    private void handlePasv(LanFtpSession s, String a) {
        InetAddress local = s.getLocalAddress(), remote = s.getRemoteAddress();
        if (local instanceof Inet6Address || remote instanceof Inet6Address || !(local instanceof Inet4Address)) {
            try { s.writeReply(522, "Network protocol not supported by PASV; use EPSV."); } finally { s.resetState(); s.closeDataConnection(); }
            return;
        }
        try {
            int p = s.openPassiveSocket(); byte[] b = local.getAddress();
            s.writeReply(227, "Entering Passive Mode (" + (b[0] & 0xFF) + "," + (b[1] & 0xFF) + "," + (b[2] & 0xFF) + "," + (b[3] & 0xFF) + "," + ((p >> 8) & 0xFF) + "," + (p & 0xFF) + ")");
        } catch (IOException e) { s.closeDataConnection(); s.writeReply(425, "Cannot open passive connection."); }
    }

    private void handleEpsv(LanFtpSession s, String arg) {
        if (!isBlank(arg)) {
            String t = arg.trim();
            if ("ALL".equalsIgnoreCase(t)) { s.writeReply(200, "Command EPSV ALL okay."); return; }
            if ("1".equals(t) && !(s.getLocalAddress() instanceof Inet4Address)) { s.writeReply(522, "Network protocol not supported, use (2)."); return; }
            if ("2".equals(t) && !(s.getLocalAddress() instanceof Inet6Address)) { s.writeReply(522, "Network protocol not supported, use (1)."); return; }
            if (!"1".equals(t) && !"2".equals(t)) { s.writeReply(522, "Network protocol not supported, use (1,2)."); return; }
        }
        try { s.writeReply(229, "Entering Extended Passive Mode (|||" + s.openPassiveSocket() + "|)"); }
        catch (IOException e) { s.closeDataConnection(); s.writeReply(425, "Cannot open passive connection."); }
    }

    private void handleList(LanFtpSession s, String arg, ListingFormat format) {
        try {
            if (!LanFtpDataCommandSupport.hasPassiveEndpoint(s)) { s.writeReply(503, "PASV or EPSV must be issued before listing."); return; }
            FtpFile target;
            try { target = resolveListTarget(s.getFileSystemView(), arg, format != ListingFormat.MLSD); }
            catch (IOException e) { s.writeReply(550, "Invalid FTP listing path."); return; }
            if (target == null || !target.doesExist()) { s.writeReply(550, "No such file or directory."); return; }
            if (format == ListingFormat.MLSD && !target.isDirectory()) { s.writeReply(501, "MLSD requires a directory."); return; }
            if (target.isDirectory() && !target.isReadable()) { s.writeReply(550, "Directory is not readable."); return; }
            List<? extends FtpFile> entries = target.isDirectory() ? target.listFiles() : Collections.singletonList(target);
            if (entries == null) { s.writeReply(550, "Could not list directory."); return; }
            LanFtpDataConnection data = LanFtpDataCommandSupport.openPassiveConnection(s, format.name());
            if (data == null) return;
            try { data.sendBytes(formatListing(entries, format).getBytes(StandardCharsets.UTF_8)); s.writeReply(226, "Transfer complete."); }
            catch (IOException e) { s.writeReply(426, "Data connection closed during listing."); }
        } finally { LanFtpDataCommandSupport.finish(s); }
    }

    private void handleMlst(LanFtpSession s, String arg) {
        FtpFile t;
        try { t = isBlank(arg) ? s.getFileSystemView().getWorkingDirectory() : s.getFileSystemView().getFile(arg); }
        catch (IOException e) { s.writeReply(550, "Invalid FTP path."); return; }
        if (t == null || !t.doesExist()) { s.writeReply(550, "File not found."); return; }
        s.writeReply(250, "Listing " + t.getAbsolutePath() + "\n " + formatMlstEntry(t, t.getAbsolutePath()) + "\nEnd");
    }

    private void handleSize(LanFtpSession s, String arg) {
        if (isBlank(arg)) { s.writeReply(501, "SIZE requires a file path."); return; }
        FtpFile f = resolveFile(s, arg, 550, "Invalid FTP path.");
        if (f != null) s.writeReply(f.doesExist() && f.isFile() ? 213 : 550, f.doesExist() && f.isFile() ? Long.toString(f.getSize()) : "Not a regular file.");
    }

    private void handleMdtm(LanFtpSession s, String arg) {
        if (isBlank(arg)) { s.writeReply(501, "MDTM requires a file path."); return; }
        FtpFile f = resolveFile(s, arg, 550, "Invalid FTP path.");
        if (f != null) s.writeReply(f.doesExist() ? 213 : 550, f.doesExist() ? COMPACT_UTC.format(Instant.ofEpochMilli(Math.max(0L, f.getLastModified()))) : "No such file or directory.");
    }

    private void handleMfmt(LanFtpSession s, String arg) {
        if (!requireWritable(s)) return;
        String t = isBlank(arg) ? "" : arg.trim(); int sp = t.indexOf(' ');
        if (sp <= 0) { s.writeReply(501, "MFMT requires a timestamp and file path."); return; }
        String ts = t.substring(0, sp), path = t.substring(sp + 1).trim();
        if (path.isEmpty() || ts.length() < 14 || (ts.length() > 14 && ts.charAt(14) != '.')) { s.writeReply(501, "Invalid MFMT arguments."); return; }
        long millis;
        try { millis = LocalDateTime.parse(ts.substring(0, 14), COMPACT_UTC).toInstant(ZoneOffset.UTC).toEpochMilli(); }
        catch (DateTimeParseException e) { s.writeReply(501, "Invalid MFMT timestamp."); return; }
        FtpFile f = resolveFile(s, path, 550, "Invalid FTP path.");
        if (f == null) return;
        if (!f.doesExist() || !f.isWritable()) { s.writeReply(550, "Target is not writable."); return; }
        boolean ok = f.setLastModified(millis);
        s.writeReply(ok ? 213 : 550, ok ? "Modify=" + ts.substring(0, 14) + "; " + f.getAbsolutePath() : "Could not update modification time.");
    }

    private void handleRest(LanFtpSession s, String arg) {
        if (isBlank(arg)) { s.writeReply(501, "REST requires a non-negative offset."); return; }
        String token = arg.trim();
        int st = token.startsWith("+") ? 1 : 0;
        if (st >= token.length()) { s.writeReply(501, "Invalid restart offset."); return; }
        for (int i = st; i < token.length(); i++) if (token.charAt(i) < '0' || token.charAt(i) > '9') { s.writeReply(501, "Invalid restart offset."); return; }
        long off;
        try { off = Long.parseLong(token); } catch (NumberFormatException e) { s.writeReply(501, "Restart offset out of range."); return; }
        if (off < 0L) { s.writeReply(501, "Restart offset cannot be negative."); return; }
        s.setFileOffset(off); s.writeReply(350, "Restarting at " + off + ". Send STOR or RETR.");
    }

    private void handleRetr(LanFtpSession s, String path) { submitFileTransfer(s, "RETR", path, s.getFileOffset(), false); }
    private void handleStor(LanFtpSession s, String path) { submitFileTransfer(s, "STOR", path, s.getFileOffset(), true); }

    private void submitFileTransfer(LanFtpSession s, String cmd, String path, long off, boolean upload) {
        boolean handedOff = false;
        try {
            if (isBlank(path)) { LanFtpDataCommandSupport.reply(s, 501, cmd + " requires a file path."); return; }
            if (upload && off != 0L) { LanFtpDataCommandSupport.reply(s, 550, "Upload resume is disabled; restart the upload from byte 0."); return; }
            if (!LanFtpDataCommandSupport.hasPassiveEndpoint(s)) { LanFtpDataCommandSupport.reply(s, 503, "PASV or EPSV must be issued before " + cmd + "."); return; }
            if (upload && !requireWritable(s)) return;
            FtpFile file = resolveFile(s, path, 550, upload ? "Invalid FTP upload path." : "Invalid FTP download path.");
            if (file == null) return;
            if (!upload) {
                if (file instanceof LanFtpFile lf && lf.isUploadIncomplete()) { LanFtpDataCommandSupport.reply(s, 550, "FTP upload is still active; retry after it finishes."); return; }
                if (!file.doesExist() || !file.isFile() || !file.isReadable()) { LanFtpDataCommandSupport.reply(s, 550, "FTP download target is not a readable file."); return; }
                if (off < 0L || off > file.getSize()) { LanFtpDataCommandSupport.reply(s, 551, "FTP restart offset exceeds file size."); return; }
            } else if (!file.isWritable() || file.isDirectory()) {
                LanFtpDataCommandSupport.reply(s, 550, "FTP upload target is not writable."); return;
            }
            LanFtpDataConnection conn = LanFtpDataCommandSupport.openPassiveConnection(s, cmd);
            if (conn == null) return;
            long total = upload ? -1L : file.getSize() - off;
            if (!transfers.submit(s, cmd, path, upload ? "upload" : "download", total, () -> upload ? runStor(s, file, conn, off) : runRetr(s, file, conn, off))) {
                conn.close(); LanFtpDataCommandSupport.reply(s, 450, "Too many active LAN FTP transfers; retry later."); return;
            }
            handedOff = true;
        } finally { if (!handedOff) LanFtpDataCommandSupport.finish(s); }
    }

    private TransferReply runRetr(LanFtpSession s, FtpFile f, LanFtpDataConnection c, long off) {
        try {
            long n; try (InputStream in = LanFtpTransferProgress.input(s, f.createInputStream(off))) { n = c.transferToClient(in); }
            s.publishTransferredBytes(n); return new TransferReply(226, "Transfer complete (" + n + " bytes).");
        } catch (SocketException e) { return new TransferReply(426, "Data connection closed during download."); }
        catch (IOException e) { return new TransferReply(transfers.isCancellationRequested(s) ? 426 : 551, "Download failed: " + LanFtpDataCommandSupport.safeReason(e)); }
        catch (Throwable t) { return new TransferReply(451, "Download failed safely."); }
    }

    private TransferReply runStor(LanFtpSession s, FtpFile f, LanFtpDataConnection c, long off) {
        try {
            long n; try (OutputStream out = LanFtpTransferProgress.output(s, f.createOutputStream(off))) { n = c.transferFromClient(out); }
            if (transfers.awaitCancellationRequest(s, ABOR_GRACE_MILLIS)) {
                return abortUploadReply(f, 426, "Upload cancelled; incomplete data was discarded.", "Upload cancelled; incomplete data cleanup failed.");
            }
            try { if (f instanceof LanFtpFile lf) lf.completeUpload(); }
            catch (IOException e) {
                String why = LanFtpDataCommandSupport.safeReason(e);
                return abortUploadReply(f, 551, "Upload received but could not be safely promoted; incomplete data was discarded: " + why,
                        "Upload received but could not be safely promoted; incomplete data cleanup failed: " + why);
            }
            s.publishTransferredBytes(n); return new TransferReply(226, "Transfer complete (" + n + " bytes).");
        } catch (SocketException e) {
            return abortUploadReply(f, 426, "Data connection closed; incomplete data was discarded.", "Data connection closed; incomplete data cleanup failed.");
        } catch (IOException e) {
            String why = LanFtpDataCommandSupport.safeReason(e);
            return abortUploadReply(f, transfers.isCancellationRequested(s) ? 426 : 551, "Upload failed; incomplete data was discarded: " + why,
                    "Upload failed; incomplete data cleanup failed: " + why);
        } catch (Throwable t) {
            return abortUploadReply(f, 451, "Upload failed; incomplete data was discarded.", "Upload failed; incomplete data cleanup failed.");
        }
    }

    private static TransferReply abortUploadReply(FtpFile f, int discardedCode, String discardedMsg, String cleanupFailedMsg) {
        boolean disc = !(f instanceof LanFtpFile lf) || lf.abortUpload();
        return new TransferReply(disc ? discardedCode : 451, disc ? discardedMsg : cleanupFailedMsg);
    }

    private void handleAbor(LanFtpSession s, String a) {
        boolean done = transfers.cancelAndAwait(s, CANCEL_TIMEOUT_MILLIS);
        LanFtpDataCommandSupport.reply(s, done ? 226 : 451, done ? "ABOR completed; data connection closed." : "ABOR timed out while closing the data task.");
        LanFtpDataCommandSupport.finish(s);
    }

    private void handleDele(LanFtpSession s, String arg) {
        FtpFile f = resolveWritableTarget(s, arg, "DELE requires a file path.");
        if (f == null) return;
        if (f instanceof LanFtpFile lf && lf.isUploadIncomplete()) { s.writeReply(550, "Upload is still active."); return; }
        if (!f.doesExist() || !f.isFile() || !f.isRemovable()) { s.writeReply(550, "Cannot delete target file."); return; }
        boolean deleted = f.delete();
        s.writeReply(deleted ? 250 : 550, deleted ? "File deleted." : "Could not delete file.");
    }

    private void handleMkd(LanFtpSession s, String arg) {
        FtpFile d = resolveWritableTarget(s, arg, "MKD requires a directory path.");
        if (d == null) return;
        if (d.doesExist() || !d.isWritable()) { s.writeReply(550, "Cannot create directory."); return; }
        boolean created = d.mkdir();
        s.writeReply(created ? 257 : 550, created ? "\"" + d.getAbsolutePath().replace("\"", "\"\"") + "\" created." : "Could not create directory.");
    }

    private void handleRmd(LanFtpSession s, String arg) {
        FtpFile d = resolveWritableTarget(s, arg, "RMD requires a directory path.");
        if (d == null) return;
        String cwd = s.getFileSystemView().getWorkingDirectory().getAbsolutePath();
        if (!d.doesExist() || !d.isDirectory() || !d.isRemovable() || "/".equals(d.getAbsolutePath()) || cwd.equals(d.getAbsolutePath())) {
            s.writeReply(550, "Cannot remove directory."); return;
        }
        boolean removed = d.delete();
        s.writeReply(removed ? 250 : 550, removed ? "Directory removed." : "Could not remove directory.");
    }

    private void handleRnfr(LanFtpSession s, String arg) {
        FtpFile f = resolveWritableTarget(s, arg, "RNFR requires a source path.");
        if (f == null) return;
        if (f instanceof LanFtpFile lf && lf.isUploadIncomplete()) { s.writeReply(550, "Upload is still active."); return; }
        if (!f.doesExist() || "/".equals(f.getAbsolutePath())) { s.writeReply(550, "Source path does not exist."); return; }
        s.setRenameFrom(f); s.writeReply(350, "Requested file action pending further information.");
    }

    private void handleRnto(LanFtpSession s, String arg) {
        FtpFile src = s.consumeRenameFrom();
        if (src == null) { s.writeReply(503, "RNFR required before RNTO."); return; }
        if (isBlank(arg)) { s.writeReply(501, "RNTO requires a target path."); return; }
        if (!requireWritable(s)) return;
        FtpFile dst = resolveFile(s, arg, 553, "Invalid destination path.");
        if (dst == null) return;
        if (!dst.isWritable()) { s.writeReply(553, "Destination path is not writable."); return; }
        boolean moved = src.move(dst);
        s.writeReply(moved ? 250 : 553, moved ? "Rename successful." : "Rename failed.");
    }

    private static boolean requireWritable(LanFtpSession s) {
        if (!s.getConfig().readOnly() && s.getUser().canWrite()) return true;
        s.writeReply(550, "FTP export is read-only."); return false;
    }

    private static FtpFile resolveWritableTarget(LanFtpSession s, String arg, String reqMsg) {
        if (isBlank(arg)) { s.writeReply(501, reqMsg); return null; }
        return requireWritable(s) ? resolveFile(s, arg, 550, "Invalid FTP path.") : null;
    }

    private static FtpFile resolveFile(LanFtpSession s, String arg, int code, String errMsg) {
        try { FtpFile f = s.getFileSystemView().getFile(arg); if (f == null) s.writeReply(code, errMsg); return f; }
        catch (Exception e) { s.writeReply(code, errMsg); return null; }
    }

    private static FtpFile resolveListTarget(FtpFileSystemView v, String arg, boolean stripFlags) throws IOException {
        if (isBlank(arg)) return v.getWorkingDirectory();
        String t = arg.trim();
        if (stripFlags && t.startsWith("-")) {
            int sp = t.indexOf(' ');
            String first = sp < 0 ? t : t.substring(0, sp);
            if (isListFlagToken(first)) {
                try { FtpFile f = v.getFile(t); if (f != null && f.doesExist()) return f; } catch (IOException ignored) {}
                String rest = sp < 0 ? "" : t.substring(sp + 1).trim();
                return rest.isEmpty() ? v.getWorkingDirectory() : v.getFile(rest);
            }
        }
        return v.getFile(t);
    }

    private static boolean isListFlagToken(String t) {
        if (t.length() < 2 || t.charAt(0) != '-') return false;
        for (int i = 1; i < t.length(); i++) {
            char c = t.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) return false;
        }
        return true;
    }

    private static String formatListing(List<? extends FtpFile> entries, ListingFormat fmt) {
        long now = System.currentTimeMillis();
        StringBuilder out = new StringBuilder(entries.size() * 64);
        for (FtpFile e : entries) {
            if (e == null) continue;
            switch (fmt) {
                case NLST -> out.append(sanitizeName(e.getName())).append("\r\n");
                case MLSD -> out.append(formatMlstEntry(e, sanitizeName(e.getName()))).append("\r\n");
                case LIST -> out.append(formatUnixListLine(e, now)).append("\r\n");
            }
        }
        return out.toString();
    }

    private static String formatUnixListLine(FtpFile e, long now) {
        boolean dir = e.isDirectory();
        String perms = (dir ? "d" : "-") + (e.isReadable() ? "r" : "-") + (e.isWritable() ? "w" : "-") + (dir ? "x" : "-")
                + (e.isReadable() ? (dir ? "r-xr-x" : "r--r--") : "------");
        long mod = Math.max(0L, e.getLastModified());
        String ts = (Math.abs(now - mod) < SIX_MONTHS_MILLIS ? LIST_RECENT : LIST_OLD).format(Instant.ofEpochMilli(mod));
        return perms + " " + String.format(Locale.US, "%3d", e.getLinkCount()) + " " + sanitizeToken(e.getOwnerName(), "user")
                + " " + sanitizeToken(e.getGroupName(), "group") + " " + String.format(Locale.US, "%12d", e.getSize()) + " " + ts + " " + sanitizeName(e.getName());
    }

    private static String formatMlstEntry(FtpFile e, String name) {
        boolean dir = e.isDirectory();
        StringBuilder perm = new StringBuilder(8);
        if (dir) { if (e.isReadable()) perm.append("el"); if (e.isWritable()) perm.append("cmp"); if (e.isRemovable()) perm.append("d"); if (e.isWritable()) perm.append("f"); }
        else { if (e.isReadable()) perm.append("r"); if (e.isWritable()) perm.append("wf"); if (e.isRemovable()) perm.append("d"); }
        return "Size=" + e.getSize() + ";Modify=" + MLST_UTC.format(Instant.ofEpochMilli(Math.max(0L, e.getLastModified())))
                + ";Type=" + (dir ? "dir" : "file") + ";Perm=" + perm + "; " + sanitizeName(name);
    }

    private static String sanitizeToken(String v, String fb) { return isBlank(v) ? fb : v.trim().replace(' ', '_').replace('\r', '_').replace('\n', '_'); }
    private static String sanitizeName(String v) { return v == null ? "" : v.replace('\r', ' ').replace('\n', ' '); }
    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private enum ListingFormat { LIST, NLST, MLSD }
}
