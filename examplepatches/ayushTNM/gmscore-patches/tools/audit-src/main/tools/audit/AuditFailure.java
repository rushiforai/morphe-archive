package tools.audit;

/**
 * A G1 assertion that does not hold. The check id names the stage and the rule, such as {@code xml/node}; the
 * detail says what was expected and what was observed. Every failure ends the audit with exit status 1.
 */
public final class AuditFailure extends RuntimeException {
    private final String check;

    public AuditFailure(String check, String detail) {
        super(check + ": " + detail);
        this.check = check;
    }

    public String check() {
        return check;
    }

    /** Fails with {@code check} unless {@code condition} holds. */
    static void require(boolean condition, String check, String detail) {
        if (!condition) throw new AuditFailure(check, detail);
    }
}
