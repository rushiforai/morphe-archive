package dev.jason.gboardpatches.extension.lanftp.runtime;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import dev.jason.gboardpatches.extension.lanftp.runtime.fs.FtpUser;

public final class LanFtpUserManager {
    public static final String ANONYMOUS_USERNAME =
            LanFtpCredentialPolicy.ANONYMOUS_USERNAME;

    public static final class AuthenticationFailedException extends IOException {
        private static final long serialVersionUID = 1L;

        public AuthenticationFailedException(String message) {
            super(message);
        }
    }

    private final String username;
    private final byte[] usernameBytes;
    private final byte[] passwordBytes;
    private final FtpUser user;
    private final boolean allowAnonymous;
    private final FtpUser anonymousUser;

    public LanFtpUserManager(String username, String password, boolean readOnly,
            int idleTimeoutSeconds, int maxSessions) {
        this(username, password, false, readOnly, idleTimeoutSeconds, maxSessions);
    }

    public LanFtpUserManager(String username, String password, boolean allowAnonymous,
            boolean readOnly, int idleTimeoutSeconds, int maxSessions) {
        this.username = requireText(username, "username");
        this.allowAnonymous = allowAnonymous;
        String safePassword = requireText(password, "password");
        usernameBytes = this.username.getBytes(StandardCharsets.UTF_8);
        passwordBytes = safePassword.getBytes(StandardCharsets.UTF_8);

        user = new LanFtpUser(this.username, readOnly, idleTimeoutSeconds, maxSessions);
        anonymousUser = new LanFtpUser(
                ANONYMOUS_USERNAME, readOnly, idleTimeoutSeconds, maxSessions);
    }

    public FtpUser getUserByName(String candidate) {
        if (usernamesMatch(candidate)) {
            return user;
        }
        return anonymousMatches(candidate) ? anonymousUser : null;
    }

    public String[] getAllUserNames() {
        return allowAnonymous
                ? new String[]{username, ANONYMOUS_USERNAME}
                : new String[]{username};
    }

    public boolean doesExist(String candidate) {
        return usernamesMatch(candidate) || anonymousMatches(candidate);
    }

    public FtpUser authenticateAnonymous() throws AuthenticationFailedException {
        if (allowAnonymous) {
            return anonymousUser;
        }
        throw new AuthenticationFailedException("Anonymous login is disabled");
    }

    public FtpUser authenticate(String candidateUsername, String candidatePassword)
            throws AuthenticationFailedException {
        byte[] usernameBytesCandidate = safeBytes(candidateUsername);
        byte[] passwordBytesCandidate = safeBytes(candidatePassword);
        if (allowAnonymous && MessageDigest.isEqual(
                safeBytes(ANONYMOUS_USERNAME), usernameBytesCandidate)) {
            return anonymousUser;
        }
        boolean accepted = MessageDigest.isEqual(usernameBytes, usernameBytesCandidate)
                & MessageDigest.isEqual(passwordBytes, passwordBytesCandidate);
        if (!accepted) {
            throw new AuthenticationFailedException("Invalid username or password");
        }
        return user;
    }

    private boolean usernamesMatch(String candidate) {
        return MessageDigest.isEqual(usernameBytes, safeBytes(candidate));
    }

    private boolean anonymousMatches(String candidate) {
        return allowAnonymous && MessageDigest.isEqual(
                safeBytes(ANONYMOUS_USERNAME), safeBytes(candidate));
    }

    private static byte[] safeBytes(String value) {
        return value == null ? new byte[0] : value.getBytes(StandardCharsets.UTF_8);
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is empty");
        }
        return value;
    }

    private static final class LanFtpUser implements FtpUser {
        private final String name;
        private final boolean readOnly;
        private final int maxIdleTime;
        private final int maxConcurrentLogins;

        private LanFtpUser(String name, boolean readOnly, int maxIdleTime,
                int maxConcurrentLogins) {
            this.name = name;
            this.readOnly = readOnly;
            this.maxIdleTime = maxIdleTime;
            this.maxConcurrentLogins = maxConcurrentLogins;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean isEnabled() {
            return true;
        }

        @Override
        public int getMaxIdleTime() {
            return maxIdleTime;
        }

        @Override
        public boolean canWrite() {
            return !readOnly;
        }

        @Override
        public int getMaxConcurrentLogins() {
            return maxConcurrentLogins;
        }
    }
}
