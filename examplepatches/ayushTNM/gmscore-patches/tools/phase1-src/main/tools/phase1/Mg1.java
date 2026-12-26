package tools.phase1;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * An expected rejection: the single ASCII line {@code MG1 stage=<stage> reason=<reason> expected=<n> observed=<n>}.
 * Anything else that goes wrong is an infrastructure failure, never an expected negative.
 */
final class Mg1 extends Exception {
    private static final long serialVersionUID = 1L;

    static final Pattern LINE = Pattern.compile("MG1 stage=[a-z][a-z0-9-]* reason=[a-z][a-z0-9-]* expected=(0|[1-9][0-9]*) observed=(0|[1-9][0-9]*)");

    private final String line;
    private boolean inDependency;

    Mg1(String stage, String reason, int expected, int observed) {
        this("MG1 stage=" + stage + " reason=" + reason + " expected=" + expected + " observed=" + observed);
    }

    private Mg1(String line) {
        super(line, null, false, false);
        if (!LINE.matcher(line).matches()) throw new IllegalArgumentException("Not an MG1 line");
        this.line = line;
    }

    /** The rejection a whole MG1 line stands for; anything else is not one. */
    static Mg1 parse(String line) {
        return new Mg1(line);
    }

    String line() {
        return line;
    }

    /** Whether the selected patch failed because one of its dependencies raised this rejection. */
    boolean inDependency() {
        return inDependency;
    }

    Mg1 inDependency(boolean value) {
        inDependency = value;
        return this;
    }

    /** Fails with 1/0 unless {@code passed}. */
    static void require(boolean passed, String stage, String reason) throws Mg1 {
        if (!passed) throw new Mg1(stage, reason, 1, 0);
    }

    /**
     * The MG1 line of the first exception in the cause chain whose whole message is one. A message that only
     * contains such a line does not count.
     */
    static Optional<String> fromCauseChain(Throwable throwable) {
        for (Throwable cause = throwable; cause != null; cause = cause.getCause()) {
            String message = cause.getMessage();
            if (message != null && LINE.matcher(message).matches()) return Optional.of(message);
            if (cause.getCause() == cause) break;
        }
        return Optional.empty();
    }
}
