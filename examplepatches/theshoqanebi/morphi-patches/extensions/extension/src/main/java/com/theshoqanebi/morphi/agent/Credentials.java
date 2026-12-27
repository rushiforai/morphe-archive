package com.theshoqanebi.morphi.agent;

import android.content.Context;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/** The identity Data Explorer gave this app, kept out of backups. */
final class Credentials {
    /** What Data Explorer was told about this agent when it registered. */
    private final String agent;

    private final File directory;
    private final File file;
    private String clientId;
    private String secret;
    private boolean confirmed;

    /** Credentials that were given to a different [agent] are not used. */
    Credentials(Context context, String agent) {
        this.agent = agent;
        directory = Directories.ownDirectory(context);
        file = new File(directory, "credentials");
    }

    File directory() {
        return directory;
    }

    String clientId() {
        return clientId;
    }

    String secret() {
        return secret;
    }

    /** Whether the user compared the pairing codes. */
    boolean confirmed() {
        return confirmed;
    }

    /** Forgets the copy in memory and reads the file again. */
    boolean reload() {
        clientId = null;
        secret = null;
        confirmed = false;
        return load();
    }

    boolean load() {
        if (secret != null) return true;
        Properties values = new Properties();
        try (FileInputStream in = new FileInputStream(file)) {
            values.load(in);
        } catch (IOException | IllegalArgumentException e) {
            return false;
        }
        clientId = values.getProperty("clientId");
        secret = values.getProperty("secret");
        confirmed = "true".equals(values.getProperty("confirmed"));
        // Registering again tells Data Explorer what the new agent can do.
        boolean same = agent.equals(values.getProperty("agent"));
        if (clientId == null || secret == null || !same) forget();
        return secret != null;
    }

    void save(String clientId, String secret, boolean confirmed) throws IOException {
        if (!clientId.matches("[A-Za-z0-9_-]{1,128}") || secret.length() < 32) {
            throw new IOException("Unusable credentials");
        }
        Properties values = new Properties();
        values.setProperty("clientId", clientId);
        values.setProperty("secret", secret);
        values.setProperty("agent", agent);
        values.setProperty("confirmed", Boolean.toString(confirmed));
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Cannot create " + directory.getName());
        }
        File temporary = new File(directory, "credentials.tmp");
        try (FileOutputStream out = new FileOutputStream(temporary)) {
            values.store(out, null);
        }
        if (!temporary.renameTo(file)) throw new IOException("Cannot save credentials");
        this.clientId = clientId;
        this.secret = secret;
        this.confirmed = confirmed;
    }

    void forget() {
        clientId = null;
        secret = null;
        confirmed = false;
        file.delete();
    }
}
