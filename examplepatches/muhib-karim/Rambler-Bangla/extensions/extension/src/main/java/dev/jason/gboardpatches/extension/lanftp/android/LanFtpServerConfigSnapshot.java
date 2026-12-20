package dev.jason.gboardpatches.extension.lanftp.android;

import java.util.Objects;

/** Immutable configuration value crossing the LAN FTP controller seam. */
public final class LanFtpServerConfigSnapshot {
    public static final String SHARED_STORAGE_ROOT_URI = "file:///sdcard";

    private final boolean enabled, readOnly, allowAnonymous;
    private final int controlPort, passivePortStart, passivePortEnd, maxSessions;
    private final long passwordRevision, idleTimeoutMs;
    private final String rootTreeUri, username, password;

    public LanFtpServerConfigSnapshot(boolean enabled, int controlPort, String rootTreeUri,
            boolean readOnly, String username, String password, long passwordRevision,
            boolean allowAnonymous, int passivePortStart, int passivePortEnd, int maxSessions,
            long idleTimeoutMs) {
        this.enabled = enabled;
        this.controlPort = controlPort;
        this.rootTreeUri = rootTreeUri == null ? "" : rootTreeUri;
        this.readOnly = readOnly;
        this.username = username == null ? "" : username;
        this.password = password == null ? "" : password;
        this.passwordRevision = Math.max(0L, passwordRevision);
        this.allowAnonymous = allowAnonymous;
        this.passivePortStart = passivePortStart;
        this.passivePortEnd = passivePortEnd;
        this.maxSessions = maxSessions;
        this.idleTimeoutMs = idleTimeoutMs;
    }

    public boolean enabled() { return enabled; }
    public int controlPort() { return controlPort; }
    public String rootTreeUri() { return rootTreeUri; }
    public boolean readOnly() { return readOnly; }
    public String username() { return username; }
    public String password() { return password; }
    public long passwordRevision() { return passwordRevision; }
    public boolean allowAnonymous() { return allowAnonymous; }
    public int passivePortStart() { return passivePortStart; }
    public int passivePortEnd() { return passivePortEnd; }
    public int maxSessions() { return maxSessions; }
    public long idleTimeoutMs() { return idleTimeoutMs; }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof LanFtpServerConfigSnapshot that
                && enabled == that.enabled && controlPort == that.controlPort && readOnly == that.readOnly
                && passwordRevision == that.passwordRevision && allowAnonymous == that.allowAnonymous
                && passivePortStart == that.passivePortStart && passivePortEnd == that.passivePortEnd
                && maxSessions == that.maxSessions && idleTimeoutMs == that.idleTimeoutMs
                && Objects.equals(rootTreeUri, that.rootTreeUri) && Objects.equals(username, that.username)
                && Objects.equals(password, that.password));
    }

    @Override
    public int hashCode() {
        return Objects.hash(enabled, controlPort, rootTreeUri, readOnly, username, password,
                passwordRevision, allowAnonymous, passivePortStart, passivePortEnd, maxSessions, idleTimeoutMs);
    }

    @Override
    public String toString() {
        return "LanFtpServerConfigSnapshot[enabled=" + enabled + ", controlPort=" + controlPort
                + ", rootTreeUri=" + rootTreeUri + ", readOnly=" + readOnly + ", username=" + username
                + ", password=<redacted>, passwordRevision=" + passwordRevision + ", allowAnonymous=" + allowAnonymous
                + ", passivePortStart=" + passivePortStart + ", passivePortEnd=" + passivePortEnd
                + ", maxSessions=" + maxSessions + ", idleTimeoutMs=" + idleTimeoutMs + "]";
    }

    public LanFtpServerConfigSnapshot withEnabled(boolean v) { return copy(v, controlPort, rootTreeUri, readOnly, password, passwordRevision, allowAnonymous, passivePortStart, passivePortEnd); }
    public LanFtpServerConfigSnapshot withControlPort(int v) { return copy(enabled, v, rootTreeUri, readOnly, password, passwordRevision, allowAnonymous, passivePortStart, passivePortEnd); }
    public LanFtpServerConfigSnapshot withPassivePortRange(int s, int e) { return copy(enabled, controlPort, rootTreeUri, readOnly, password, passwordRevision, allowAnonymous, s, e); }
    public LanFtpServerConfigSnapshot withRootTreeUri(String v) { return copy(enabled, controlPort, v, readOnly, password, passwordRevision, allowAnonymous, passivePortStart, passivePortEnd); }
    public LanFtpServerConfigSnapshot withReadOnly(boolean v) { return copy(enabled, controlPort, rootTreeUri, v, password, passwordRevision, allowAnonymous, passivePortStart, passivePortEnd); }
    public LanFtpServerConfigSnapshot withAllowAnonymous(boolean v) { return copy(enabled, controlPort, rootTreeUri, readOnly, password, passwordRevision, v, passivePortStart, passivePortEnd); }
    public boolean isSharedStorageRoot() { return SHARED_STORAGE_ROOT_URI.equals(rootTreeUri); }
    LanFtpServerConfigSnapshot withPassword(String v, long rev) { return copy(enabled, controlPort, rootTreeUri, readOnly, v, rev, allowAnonymous, passivePortStart, passivePortEnd); }

    private LanFtpServerConfigSnapshot copy(boolean en, int port, String root, boolean ro, String pw,
            long rev, boolean anon, int ps, int pe) {
        return new LanFtpServerConfigSnapshot(en, port, root, ro, username, pw, rev, anon, ps, pe, maxSessions, idleTimeoutMs);
    }
}
