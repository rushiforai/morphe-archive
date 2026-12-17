package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpFile;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpFileSystemView;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpUser;
import dev.jason.gboardpatches.extension.lanftp.runtime.fs.LanFtpFile;

/** RFC 959/2428/3659 reviewed command table and pure-Java dispatcher. */
final class LanFtpCommandDispatcher {
    private static final int MAX_LOGIN_FAILURES = 3;
    private static final long LOGIN_FAILURE_DELAY_MILLIS = 500L;
    private static final long SIX_MONTHS_MILLIS = 15_552_000_000L;

    private static final DateTimeFormatter LIST_RECENT_FMT =
            DateTimeFormatter.ofPattern("MMM dd HH:mm", Locale.US).withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter LIST_OLD_FMT =
            DateTimeFormatter.ofPattern("MMM dd  yyyy", Locale.US).withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter COMPACT_UTC_FMT =
            DateTimeFormatter.ofPattern("uuuuMMddHHmmss", Locale.US)
                    .withResolverStyle(ResolverStyle.STRICT)
                    .withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter MLST_UTC_FMT =
            DateTimeFormatter.ofPattern("uuuuMMddHHmmss.SSS", Locale.US)
                    .withResolverStyle(ResolverStyle.STRICT)
                    .withZone(ZoneOffset.UTC);

    private static final Set<String> PRE_AUTH_COMMANDS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    "USER", "PASS", "QUIT", "NOOP", "FEAT", "SYST", "OPTS",
                    "PORT", "EPRT", "SITE", "APPE", "STOU")));

    private final Map<String, LanFtpCommand> commands;

    LanFtpCommandDispatcher(LanFtpTransferCoordinator transfers) {
        Map<String, LanFtpCommand> table = new HashMap<>();
        table.put("USER", this::handleUser);
        table.put("PASS", this::handlePass);
        table.put("QUIT", this::handleQuit);
        table.put("NOOP", this::handleNoop);
        table.put("SYST", this::handleSyst);
        table.put("FEAT", new LanFtpFeatCommand());
        table.put("OPTS", this::handleOpts);
        table.put("TYPE", new LanFtpTypeCommand());
        table.put("MODE", new LanFtpModeCommand());
        table.put("STRU", this::handleStru);

        table.put("PWD", this::handlePwd);
        table.put("XPWD", this::handlePwd);
        table.put("CWD", this::handleCwd);
        table.put("XCWD", this::handleCwd);
        table.put("CDUP", this::handleCdup);
        table.put("XCUP", this::handleCdup);

        table.put("PASV", new LanFtpPasvCommand());
        table.put("EPSV", this::handleEpsv);

        table.put("LIST", (s, a) -> handleList(s, a, ListingFormat.LIST));
        table.put("NLST", (s, a) -> handleList(s, a, ListingFormat.NLST));
        table.put("MLSD", (s, a) -> handleList(s, a, ListingFormat.MLSD));
        table.put("MLST", this::handleMlst);

        table.put("SIZE", this::handleSize);
        table.put("MDTM", this::handleMdtm);
        table.put("MFMT", this::handleMfmt);

        table.put("REST", this::handleRest);
        table.put("RETR", new LanFtpRetrCommand(transfers));
        table.put("STOR", new LanFtpStorCommand(transfers));
        table.put("ABOR", new LanFtpAborCommand(transfers));

        table.put("DELE", this::handleDele);
        table.put("MKD", this::handleMkd);
        table.put("XMKD", this::handleMkd);
        table.put("RMD", this::handleRmd);
        table.put("XRMD", this::handleRmd);
        table.put("RNFR", this::handleRnfr);
        table.put("RNTO", this::handleRnto);

        table.put("PORT", new LanFtpRejectedCommand("PORT"));
        table.put("EPRT", new LanFtpRejectedCommand("EPRT"));
        table.put("SITE", new LanFtpRejectedCommand("SITE"));
        table.put("APPE", new LanFtpRejectedCommand("APPE"));
        table.put("STOU", new LanFtpRejectedCommand("STOU"));

        this.commands = Collections.unmodifiableMap(table);
    }

    LanFtpCommand getCommand(String name) {
        return name == null ? null : commands.get(name.toUpperCase(Locale.ROOT));
    }

    void dispatch(LanFtpSession session, String rawLine) throws IOException {
        if (rawLine == null || rawLine.isEmpty() || rawLine.charAt(0) == ' ') {
            session.clearRenameState();
            session.writeReply(500, "Syntax error, command unrecognized.");
            return;
        }
        int space = rawLine.indexOf(' ');
        String name = (space < 0 ? rawLine : rawLine.substring(0, space))
                .toUpperCase(Locale.ROOT);
        String argument = space < 0 ? null : rawLine.substring(space + 1);
        if (name.isEmpty()) {
            session.clearRenameState();
            session.writeReply(500, "Syntax error, command unrecognized.");
            return;
        }
        if (!"RNTO".equals(name)) {
            session.clearRenameState();
        }
        LanFtpCommand command = commands.get(name);
        if (command == null) {
            session.writeReply(502, "Command " + sanitizeName(name) + " not implemented.");
            return;
        }
        if (!session.isLoggedIn() && !PRE_AUTH_COMMANDS.contains(name)) {
            session.writeReply(530, "Access denied.");
            return;
        }
        command.execute(session, argument);
    }

    private void handleUser(LanFtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "Syntax error in parameters or arguments.");
            return;
        }
        session.setPendingUsername(argument);
        session.writeReply(331, "User name okay, need password for " + argument + ".");
    }

    private void handlePass(LanFtpSession session, String argument) {
        String pending = session.getPendingUsername();
        if (pending == null) {
            session.writeReply(503, "Login with USER first.");
            return;
        }
        LanFtpLoginRateLimiter limiter = session.getLoginRateLimiter();
        String peer = session.getPeerHostAddress();
        if (limiter != null && !limiter.isAllowed(peer, System.currentTimeMillis())) {
            session.writeReply(421, "Too many failed FTP logins from this LAN; retry later.");
            session.requestDisconnect();
            return;
        }
        FtpUser authenticated;
        try {
            if (session.getConfig().allowAnonymous()
                    && LanFtpUserManager.ANONYMOUS_USERNAME.equals(pending)) {
                authenticated = session.getUserManager().authenticateAnonymous();
            } else {
                authenticated = session.getUserManager().authenticate(
                        pending, argument == null ? "" : argument);
            }
        } catch (LanFtpUserManager.AuthenticationFailedException rejected) {
            session.setPendingUsername(null);
            if (limiter != null) {
                limiter.recordFailure(peer, System.currentTimeMillis());
            }
            sleepQuietly(LOGIN_FAILURE_DELAY_MILLIS);
            int failures = session.incrementLoginFailures();
            session.writeReply(530, "Authentication failed.");
            if (failures >= MAX_LOGIN_FAILURES) {
                session.requestDisconnect();
            }
            return;
        }
        if (session.hasMaxLoggedInCapacity()) {
            session.writeReply(421, "Maximum concurrent FTP sessions reached.");
            session.requestDisconnect();
            return;
        }
        FtpFileSystemView view;
        try {
            view = session.getFileSystemFactory().createFileSystemView(authenticated);
        } catch (IOException exception) {
            session.writeReply(530, "Unable to open FTP home directory.");
            session.requestDisconnect();
            return;
        }
        if (view == null) {
            session.writeReply(530, "Unable to open FTP home directory.");
            session.requestDisconnect();
            return;
        }
        if (limiter != null) {
            limiter.recordSuccess(peer);
        }
        session.completeLogin(authenticated, view);
        session.writeReply(230, "User logged in, proceed.");
    }

    private void handleQuit(LanFtpSession session, String argument) {
        session.writeReply(221, "Goodbye.");
        session.requestDisconnect();
    }

    private void handleNoop(LanFtpSession session, String argument) {
        session.writeReply(200, "Command okay.");
    }

    private void handleSyst(LanFtpSession session, String argument) {
        session.writeReply(215, "UNIX Type: L8");
    }

    private void handleOpts(LanFtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "OPTS requires an option name.");
            return;
        }
        String trimmed = argument.trim();
        int space = trimmed.indexOf(' ');
        String option = (space < 0 ? trimmed : trimmed.substring(0, space))
                .toUpperCase(Locale.ROOT);
        String value = space < 0 ? "" : trimmed.substring(space + 1).trim();
        if ("UTF8".equals(option) || "UTF-8".equals(option)) {
            if (value.isEmpty() || "ON".equalsIgnoreCase(value)) {
                session.writeReply(200, "Command OPTS okay.");
            } else {
                session.writeReply(501, "UTF-8 mode cannot be disabled.");
            }
            return;
        }
        if ("MLST".equals(option)) {
            session.writeReply(200, "Command OPTS okay.");
            return;
        }
        session.writeReply(501, "Option not implemented.");
    }

    private void handleStru(LanFtpSession session, String argument) {
        if (argument != null && !argument.isBlank()
                && Character.toUpperCase(argument.trim().charAt(0)) == 'F') {
            session.writeReply(200, "Command STRU okay.");
            return;
        }
        session.writeReply(504, "Only STRU F is supported.");
    }

    private void handlePwd(LanFtpSession session, String argument) {
        String cwd = session.getFileSystemView().getWorkingDirectory().getAbsolutePath();
        session.writeReply(257, "\"" + escapeQuotedPath(cwd) + "\" is current directory.");
    }

    private void handleCwd(LanFtpSession session, String argument) {
        if (argument == null || argument.isEmpty()) {
            session.writeReply(501, "CWD requires a directory path.");
            return;
        }
        try {
            if (session.getFileSystemView().changeWorkingDirectory(argument)) {
                String cwd = session.getFileSystemView()
                        .getWorkingDirectory().getAbsolutePath();
                session.writeReply(250, "Directory changed to \""
                        + escapeQuotedPath(cwd) + "\"");
            } else {
                session.writeReply(550, "No such directory.");
            }
        } catch (IOException exception) {
            session.writeReply(550, "Invalid directory path.");
        }
    }

    private void handleCdup(LanFtpSession session, String argument) {
        try {
            if (session.getFileSystemView().changeWorkingDirectory("..")) {
                session.writeReply(250, "Directory changed to \""
                        + escapeQuotedPath(session.getFileSystemView()
                                .getWorkingDirectory().getAbsolutePath()) + "\"");
            } else {
                session.writeReply(550, "Cannot change to parent directory.");
            }
        } catch (IOException exception) {
            session.writeReply(550, "Cannot change above export root.");
        }
    }

    private void handleEpsv(LanFtpSession session, String argument) {
        if (argument != null && !argument.isBlank()) {
            String trimmed = argument.trim();
            if ("ALL".equalsIgnoreCase(trimmed)) {
                session.writeReply(200, "Command EPSV ALL okay.");
                return;
            }
            if ("1".equals(trimmed)) {
                if (!(session.getLocalAddress() instanceof Inet4Address)) {
                    session.writeReply(522, "Network protocol not supported, use (2).");
                    return;
                }
            } else if ("2".equals(trimmed)) {
                if (!(session.getLocalAddress() instanceof Inet6Address)) {
                    session.writeReply(522, "Network protocol not supported, use (1).");
                    return;
                }
            } else {
                session.writeReply(522, "Network protocol not supported, use (1,2).");
                return;
            }
        }
        try {
            int port = session.openPassiveSocket();
            session.writeReply(229, "Entering Extended Passive Mode (|||" + port + "|)");
        } catch (IOException exception) {
            session.closeDataConnection();
            session.writeReply(425, "Cannot open passive connection.");
        }
    }

    private void handleList(LanFtpSession session, String argument, ListingFormat format) {
        try {
            if (!LanFtpDataCommandSupport.hasPassiveEndpoint(session)) {
                session.writeReply(503, "PASV or EPSV must be issued before listing.");
                return;
            }
            FtpFile target;
            try {
                target = resolveListTarget(
                        session.getFileSystemView(), argument, format != ListingFormat.MLSD);
            } catch (IOException exception) {
                session.writeReply(550, "Invalid FTP listing path.");
                return;
            }
            if (target == null || !target.doesExist()) {
                session.writeReply(550, "No such file or directory.");
                return;
            }
            if (format == ListingFormat.MLSD && !target.isDirectory()) {
                session.writeReply(501, "MLSD requires a directory.");
                return;
            }
            if (target.isDirectory() && !target.isReadable()) {
                session.writeReply(550, "Directory is not readable.");
                return;
            }
            List<? extends FtpFile> entries = target.isDirectory()
                    ? target.listFiles()
                    : Collections.singletonList(target);
            if (entries == null) {
                session.writeReply(550, "Could not list directory.");
                return;
            }
            String listing = formatListing(entries, format);
            LanFtpDataConnection data = LanFtpDataCommandSupport.openPassiveConnection(
                    session, format.name());
            if (data == null) {
                return;
            }
            try {
                data.sendBytes(listing.getBytes(StandardCharsets.UTF_8));
                session.writeReply(226, "Transfer complete.");
            } catch (IOException exception) {
                session.writeReply(426, "Data connection closed during listing.");
            }
        } finally {
            LanFtpDataCommandSupport.finish(session);
        }
    }

    private void handleMlst(LanFtpSession session, String argument) {
        FtpFile target;
        try {
            target = (argument == null || argument.isBlank())
                    ? session.getFileSystemView().getWorkingDirectory()
                    : session.getFileSystemView().getFile(argument);
        } catch (IOException exception) {
            session.writeReply(550, "Invalid FTP path.");
            return;
        }
        if (target == null || !target.doesExist()) {
            session.writeReply(550, "File not found.");
            return;
        }
        String factLine = formatMlstEntry(target, target.getAbsolutePath());
        session.writeReply(250,
                "Listing " + target.getAbsolutePath() + "\n " + factLine + "\nEnd");
    }

    private void handleSize(LanFtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "SIZE requires a file path.");
            return;
        }
        FtpFile file;
        try {
            file = session.getFileSystemView().getFile(argument);
        } catch (IOException exception) {
            session.writeReply(550, "Invalid FTP path.");
            return;
        }
        if (file == null || !file.doesExist() || !file.isFile()) {
            session.writeReply(550, "Not a regular file.");
            return;
        }
        session.writeReply(213, Long.toString(file.getSize()));
    }

    private void handleMdtm(LanFtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "MDTM requires a file path.");
            return;
        }
        FtpFile file;
        try {
            file = session.getFileSystemView().getFile(argument);
        } catch (IOException exception) {
            session.writeReply(550, "Invalid FTP path.");
            return;
        }
        if (file == null || !file.doesExist()) {
            session.writeReply(550, "No such file or directory.");
            return;
        }
        long modified = Math.max(0L, file.getLastModified());
        session.writeReply(213, COMPACT_UTC_FMT.format(Instant.ofEpochMilli(modified)));
    }

    private void handleMfmt(LanFtpSession session, String argument) {
        if (session.getConfig().readOnly() || !session.getUser().canWrite()) {
            session.writeReply(550, "FTP export is read-only.");
            return;
        }
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "MFMT requires a timestamp and file path.");
            return;
        }
        String trimmed = argument.trim();
        int space = trimmed.indexOf(' ');
        if (space <= 0) {
            session.writeReply(501, "MFMT requires a timestamp and file path.");
            return;
        }
        String timeStr = trimmed.substring(0, space);
        String path = trimmed.substring(space + 1).trim();
        if (path.isEmpty() || timeStr.length() < 14) {
            session.writeReply(501, "Invalid MFMT arguments.");
            return;
        }
        String wholeSeconds = timeStr.substring(0, 14);
        if (timeStr.length() > 14 && timeStr.charAt(14) != '.') {
            session.writeReply(501, "Invalid MFMT timestamp.");
            return;
        }
        long millis;
        try {
            LocalDateTime parsed = LocalDateTime.parse(wholeSeconds, COMPACT_UTC_FMT);
            millis = parsed.toInstant(ZoneOffset.UTC).toEpochMilli();
        } catch (DateTimeParseException invalid) {
            session.writeReply(501, "Invalid MFMT timestamp.");
            return;
        }
        FtpFile file;
        try {
            file = session.getFileSystemView().getFile(path);
        } catch (IOException exception) {
            session.writeReply(550, "Invalid FTP path.");
            return;
        }
        if (file == null || !file.doesExist() || !file.isWritable()) {
            session.writeReply(550, "Target is not writable.");
            return;
        }
        if (file.setLastModified(millis)) {
            session.writeReply(213, "Modify=" + wholeSeconds + "; " + file.getAbsolutePath());
        } else {
            session.writeReply(550, "Could not update modification time.");
        }
    }

    private void handleRest(LanFtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "REST requires a non-negative offset.");
            return;
        }
        String token = argument.trim();
        if (!isUnsignedDecimalWithOptionalPlus(token)) {
            session.writeReply(501, "Invalid restart offset.");
            return;
        }
        long offset;
        try {
            offset = Long.parseLong(token);
        } catch (NumberFormatException overflow) {
            session.writeReply(501, "Restart offset out of range.");
            return;
        }
        if (offset < 0L) {
            session.writeReply(501, "Restart offset cannot be negative.");
            return;
        }
        session.setFileOffset(offset);
        session.writeReply(350, "Restarting at " + offset + ". Send STOR or RETR.");
    }

    private void handleDele(LanFtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "DELE requires a file path.");
            return;
        }
        if (session.getConfig().readOnly() || !session.getUser().canWrite()) {
            session.writeReply(550, "FTP export is read-only.");
            return;
        }
        FtpFile file;
        try {
            file = session.getFileSystemView().getFile(argument);
        } catch (IOException exception) {
            session.writeReply(550, "Invalid FTP path.");
            return;
        }
        if (file instanceof LanFtpFile lanFile && lanFile.isUploadIncomplete()) {
            session.writeReply(550, "Upload is still active.");
            return;
        }
        if (file == null || !file.doesExist() || !file.isFile() || !file.isRemovable()) {
            session.writeReply(550, "Cannot delete target file.");
            return;
        }
        if (file.delete()) {
            session.writeReply(250, "File deleted.");
        } else {
            session.writeReply(550, "Could not delete file.");
        }
    }

    private void handleMkd(LanFtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "MKD requires a directory path.");
            return;
        }
        if (session.getConfig().readOnly() || !session.getUser().canWrite()) {
            session.writeReply(550, "FTP export is read-only.");
            return;
        }
        FtpFile dir;
        try {
            dir = session.getFileSystemView().getFile(argument);
        } catch (IOException exception) {
            session.writeReply(550, "Invalid FTP path.");
            return;
        }
        if (dir == null || dir.doesExist() || !dir.isWritable()) {
            session.writeReply(550, "Cannot create directory.");
            return;
        }
        if (dir.mkdir()) {
            session.writeReply(257,
                    "\"" + escapeQuotedPath(dir.getAbsolutePath()) + "\" created.");
        } else {
            session.writeReply(550, "Could not create directory.");
        }
    }

    private void handleRmd(LanFtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "RMD requires a directory path.");
            return;
        }
        if (session.getConfig().readOnly() || !session.getUser().canWrite()) {
            session.writeReply(550, "FTP export is read-only.");
            return;
        }
        FtpFile dir;
        try {
            dir = session.getFileSystemView().getFile(argument);
        } catch (IOException exception) {
            session.writeReply(550, "Invalid FTP path.");
            return;
        }
        String cwd = session.getFileSystemView().getWorkingDirectory().getAbsolutePath();
        if (dir == null || !dir.doesExist() || !dir.isDirectory() || !dir.isRemovable()
                || "/".equals(dir.getAbsolutePath()) || cwd.equals(dir.getAbsolutePath())) {
            session.writeReply(550, "Cannot remove directory.");
            return;
        }
        if (dir.delete()) {
            session.writeReply(250, "Directory removed.");
        } else {
            session.writeReply(550, "Could not remove directory.");
        }
    }

    private void handleRnfr(LanFtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "RNFR requires a source path.");
            return;
        }
        if (session.getConfig().readOnly() || !session.getUser().canWrite()) {
            session.writeReply(550, "FTP export is read-only.");
            return;
        }
        FtpFile source;
        try {
            source = session.getFileSystemView().getFile(argument);
        } catch (IOException exception) {
            session.writeReply(550, "Invalid FTP path.");
            return;
        }
        if (source instanceof LanFtpFile lanFile && lanFile.isUploadIncomplete()) {
            session.writeReply(550, "Upload is still active.");
            return;
        }
        if (source == null || !source.doesExist() || "/".equals(source.getAbsolutePath())) {
            session.writeReply(550, "Source path does not exist.");
            return;
        }
        session.setRenameFrom(source);
        session.writeReply(350, "Requested file action pending further information.");
    }

    private void handleRnto(LanFtpSession session, String argument) {
        FtpFile source = session.consumeRenameFrom();
        if (source == null) {
            session.writeReply(503, "RNFR required before RNTO.");
            return;
        }
        if (argument == null || argument.isBlank()) {
            session.writeReply(501, "RNTO requires a target path.");
            return;
        }
        if (session.getConfig().readOnly() || !session.getUser().canWrite()) {
            session.writeReply(550, "FTP export is read-only.");
            return;
        }
        FtpFile destination;
        try {
            destination = session.getFileSystemView().getFile(argument);
        } catch (IOException exception) {
            session.writeReply(553, "Invalid destination path.");
            return;
        }
        if (destination == null || !destination.isWritable()) {
            session.writeReply(553, "Destination path is not writable.");
            return;
        }
        if (source.move(destination)) {
            session.writeReply(250, "Rename successful.");
        } else {
            session.writeReply(553, "Rename failed.");
        }
    }

    private static FtpFile resolveListTarget(FtpFileSystemView fsView, String argument,
            boolean stripFlags) throws IOException {
        if (argument == null || argument.isBlank()) {
            return fsView.getWorkingDirectory();
        }
        String trimmed = argument.trim();
        if (stripFlags && trimmed.startsWith("-")) {
            int space = trimmed.indexOf(' ');
            String first = space < 0 ? trimmed : trimmed.substring(0, space);
            if (isListFlagToken(first) && !existsSafely(fsView, trimmed)) {
                if (space < 0) {
                    return fsView.getWorkingDirectory();
                }
                String rest = trimmed.substring(space + 1).trim();
                return rest.isEmpty() ? fsView.getWorkingDirectory() : fsView.getFile(rest);
            }
        }
        return fsView.getFile(trimmed);
    }

    private static boolean existsSafely(FtpFileSystemView fsView, String path) {
        try {
            FtpFile file = fsView.getFile(path);
            return file != null && file.doesExist();
        } catch (IOException ignored) {
            return false;
        }
    }

    private static boolean isListFlagToken(String token) {
        if (token.length() < 2 || token.charAt(0) != '-') {
            return false;
        }
        for (int index = 1; index < token.length(); index++) {
            char ch = token.charAt(index);
            if (!((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')
                    || (ch >= '0' && ch <= '9'))) {
                return false;
            }
        }
        return true;
    }

    private static String formatListing(List<? extends FtpFile> entries, ListingFormat format) {
        long nowMillis = System.currentTimeMillis();
        StringBuilder out = new StringBuilder(entries.size() * 64);
        for (FtpFile entry : entries) {
            if (entry == null) {
                continue;
            }
            switch (format) {
                case NLST -> out.append(sanitizeName(entry.getName())).append("\r\n");
                case MLSD -> out.append(formatMlstEntry(entry, sanitizeName(entry.getName())))
                        .append("\r\n");
                case LIST -> out.append(formatUnixListLine(entry, nowMillis)).append("\r\n");
            }
        }
        return out.toString();
    }

    private static String formatUnixListLine(FtpFile entry, long nowMillis) {
        boolean dir = entry.isDirectory();
        String perms = (dir ? "d" : "-")
                + (entry.isReadable() ? "r" : "-")
                + (entry.isWritable() ? "w" : "-")
                + (dir ? "x" : "-")
                + (entry.isReadable() ? (dir ? "r-xr-x" : "r--r--") : "------");
        String owner = sanitizeToken(entry.getOwnerName(), "user");
        String group = sanitizeToken(entry.getGroupName(), "group");
        long modified = Math.max(0L, entry.getLastModified());
        DateTimeFormatter dateFmt = Math.abs(nowMillis - modified) < SIX_MONTHS_MILLIS
                ? LIST_RECENT_FMT
                : LIST_OLD_FMT;
        String timestamp = dateFmt.format(Instant.ofEpochMilli(modified));
        return perms + " "
                + String.format(Locale.US, "%3d", entry.getLinkCount()) + " "
                + owner + " "
                + group + " "
                + String.format(Locale.US, "%12d", entry.getSize()) + " "
                + timestamp + " "
                + sanitizeName(entry.getName());
    }

    private static String formatMlstEntry(FtpFile entry, String displayName) {
        boolean dir = entry.isDirectory();
        long modified = Math.max(0L, entry.getLastModified());
        StringBuilder perm = new StringBuilder(8);
        if (dir) {
            if (entry.isReadable()) {
                perm.append("el");
            }
            if (entry.isWritable()) {
                perm.append("cmp");
            }
            if (entry.isRemovable()) {
                perm.append("d");
            }
            if (entry.isWritable()) {
                perm.append("f");
            }
        } else {
            if (entry.isReadable()) {
                perm.append("r");
            }
            if (entry.isWritable()) {
                perm.append("wf");
            }
            if (entry.isRemovable()) {
                perm.append("d");
            }
        }
        return "Size=" + entry.getSize()
                + ";Modify=" + MLST_UTC_FMT.format(Instant.ofEpochMilli(modified))
                + ";Type=" + (dir ? "dir" : "file")
                + ";Perm=" + perm
                + "; " + sanitizeName(displayName);
    }

    private static boolean isUnsignedDecimalWithOptionalPlus(String token) {
        int start = token.startsWith("+") ? 1 : 0;
        if (start >= token.length()) {
            return false;
        }
        for (int index = start; index < token.length(); index++) {
            char ch = token.charAt(index);
            if (ch < '0' || ch > '9') {
                return false;
            }
        }
        return true;
    }

    private static String sanitizeToken(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim().replace(' ', '_').replace('\r', '_').replace('\n', '_');
    }

    private static String sanitizeName(String value) {
        if (value == null) {
            return "";
        }
        return value.replace('\r', ' ').replace('\n', ' ');
    }

    private static String escapeQuotedPath(String path) {
        return path.replace("\"", "\"\"");
    }

    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private enum ListingFormat {
        LIST,
        NLST,
        MLSD
    }
}
