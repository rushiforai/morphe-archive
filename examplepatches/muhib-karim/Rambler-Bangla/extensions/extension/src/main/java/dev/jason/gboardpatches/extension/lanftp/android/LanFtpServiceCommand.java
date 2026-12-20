package dev.jason.gboardpatches.extension.lanftp.android;

import android.content.Context;
import android.content.Intent;

import java.util.Objects;

import dev.jason.gboardpatches.extension.lanftp.config.LanFtpPreferences;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpServerConfig;

final class LanFtpServiceCommand {
    static final String ACTION_START_OR_UPDATE = "dev.jason.gboardpatches.action.LAN_FTP_START_OR_UPDATE";
    static final String ACTION_STOP = "dev.jason.gboardpatches.action.LAN_FTP_STOP";
    private static final String EXTRA_CONTROL_PORT = "controlPort";
    private static final String EXTRA_PASSIVE_START = "passiveStart";
    private static final String EXTRA_PASSIVE_END = "passiveEnd";
    private static final String EXTRA_MAX_SESSIONS = "maxSessions";
    private static final String EXTRA_IDLE_TIMEOUT_MS = "idleTimeoutMs";
    private static final String EXTRA_READ_ONLY = "readOnly";
    private static final String EXTRA_ALLOW_ANONYMOUS = "allowAnonymous";
    private static final String EXTRA_USERNAME = "username";
    private static final String EXTRA_PASSWORD = "password";
    private static final String EXTRA_PASSWORD_REVISION = "passwordRevision";
    private static final String EXTRA_ROOT_TREE_URI = "rootTreeUri";

    private LanFtpServiceCommand() {}

    static Intent startIntent(Context context, LanFtpServerConfigSnapshot s, LanFtpPreferences.Snapshot priv) {
        if (priv == null || !s.password().equals(priv.password) || s.passwordRevision() != priv.passwordRevision) {
            throw new IllegalArgumentException("LAN FTP private credentials are unavailable");
        }
        return new Intent(context, LanFtpService.class).setAction(ACTION_START_OR_UPDATE)
                .putExtra(EXTRA_CONTROL_PORT, s.controlPort())
                .putExtra(EXTRA_PASSIVE_START, s.passivePortStart())
                .putExtra(EXTRA_PASSIVE_END, s.passivePortEnd())
                .putExtra(EXTRA_MAX_SESSIONS, s.maxSessions())
                .putExtra(EXTRA_IDLE_TIMEOUT_MS, s.idleTimeoutMs())
                .putExtra(EXTRA_READ_ONLY, s.readOnly())
                .putExtra(EXTRA_ALLOW_ANONYMOUS, s.allowAnonymous())
                .putExtra(EXTRA_USERNAME, s.username())
                .putExtra(EXTRA_PASSWORD, s.password())
                .putExtra(EXTRA_PASSWORD_REVISION, s.passwordRevision())
                .putExtra(EXTRA_ROOT_TREE_URI, s.rootTreeUri());
    }

    static Intent stopIntent(Context context) { return new Intent(context, LanFtpService.class).setAction(ACTION_STOP); }

    static Decoded decode(Intent intent) {
        if (intent == null || !ACTION_START_OR_UPDATE.equals(intent.getAction())) {
            throw new IllegalArgumentException("Intent is not a LAN FTP start snapshot");
        }
        long idleMs = intent.getLongExtra(EXTRA_IDLE_TIMEOUT_MS, LanFtpPreferences.DEFAULT_IDLE_TIMEOUT_MS);
        LanFtpServerConfig cfg = new LanFtpServerConfig(
                intent.getIntExtra(EXTRA_CONTROL_PORT, LanFtpPreferences.DEFAULT_CONTROL_PORT),
                intent.getIntExtra(EXTRA_PASSIVE_START, LanFtpPreferences.DEFAULT_PASSIVE_PORT_START),
                intent.getIntExtra(EXTRA_PASSIVE_END, LanFtpPreferences.DEFAULT_PASSIVE_PORT_END),
                intent.getIntExtra(EXTRA_MAX_SESSIONS, LanFtpPreferences.DEFAULT_MAX_SESSIONS),
                LanFtpPreferences.DEFAULT_CONTROL_SESSION_IDLE_TIMEOUT_SECONDS,
                intent.getBooleanExtra(EXTRA_READ_ONLY, LanFtpPreferences.DEFAULT_READ_ONLY),
                intent.getBooleanExtra(EXTRA_ALLOW_ANONYMOUS, LanFtpPreferences.DEFAULT_ALLOW_ANONYMOUS),
                intent.getStringExtra(EXTRA_USERNAME),
                intent.getStringExtra(EXTRA_PASSWORD),
                intent.getStringExtra(EXTRA_ROOT_TREE_URI));
        return new Decoded(cfg, Math.max(30_000L, idleMs), Math.max(0L, intent.getLongExtra(EXTRA_PASSWORD_REVISION, 0L)));
    }

    static final class Decoded {
        private final LanFtpServerConfig config;
        private final long idleTimeoutMs, passwordRevision;

        Decoded(LanFtpServerConfig config, long idleTimeoutMs, long passwordRevision) {
            this.config = config;
            this.idleTimeoutMs = idleTimeoutMs;
            this.passwordRevision = passwordRevision;
        }

        LanFtpServerConfig config() { return config; }
        long idleTimeoutMs() { return idleTimeoutMs; }
        long passwordRevision() { return passwordRevision; }

        @Override
        public boolean equals(Object o) {
            return this == o || (o instanceof Decoded d && idleTimeoutMs == d.idleTimeoutMs
                    && passwordRevision == d.passwordRevision && Objects.equals(config, d.config));
        }

        @Override public int hashCode() { return Objects.hash(config, idleTimeoutMs, passwordRevision); }

        @Override
        public String toString() {
            return "Decoded[config=" + config + ", idleTimeoutMs=" + idleTimeoutMs + ", passwordRevision=" + passwordRevision + "]";
        }
    }
}
