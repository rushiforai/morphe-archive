package app.template.extension.phaseai.accounts;

import java.util.Objects;
import java.util.regex.Pattern;

/** One locally saved sign-in snapshot. Payloads are host-specific and encrypted at rest. */
public final class AccountSession {
    private static final Pattern ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]{1,128}");
    private static final int MAX_LABEL_LENGTH = 80;

    private final String id;
    private final String label;
    private final String payload;

    public AccountSession(String id, String label, String payload) {
        if (!isValidId(id)) {
            throw new IllegalArgumentException("Invalid account id");
        }
        if (payload == null || payload.isEmpty()) {
            throw new IllegalArgumentException("Account snapshot is empty");
        }
        this.id = id;
        this.label = cleanLabel(label);
        this.payload = payload;
    }

    public static boolean isValidId(String id) {
        return id != null && ID_PATTERN.matcher(id).matches();
    }

    public static String cleanLabel(String label) {
        if (label == null) return "";
        StringBuilder cleaned = new StringBuilder();
        for (int index = 0; index < label.length() && cleaned.length() < MAX_LABEL_LENGTH; index++) {
            char value = label.charAt(index);
            cleaned.append(Character.isISOControl(value) ? ' ' : value);
        }
        return cleaned.toString().trim();
    }

    public String id() {
        return id;
    }

    public String label() {
        return label;
    }

    public String payload() {
        return payload;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof AccountSession)) return false;
        AccountSession session = (AccountSession) other;
        return id.equals(session.id)
                && label.equals(session.label)
                && payload.equals(session.payload);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, label, payload);
    }
}
