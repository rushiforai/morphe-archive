package app.voidhack.extension.applemusic.shared;

public final class LibraryDiagnostics {
    private LibraryDiagnostics() {}
    public static String causeName(Throwable error) {
        if (error == null) return "UnknownError";
        String first = error.getClass().getSimpleName();
        Throwable root = error;
        int depth = 0;
        while (root.getCause() != null && root.getCause() != root && depth++ < 8) root = root.getCause();
        String leaf = root.getClass().getSimpleName();
        return first.equals(leaf) ? first : first + " <- " + leaf;
    }
    public static String diagnostic(String stage, int completed, int total, Throwable error) {
        StringBuilder out = new StringBuilder();
        out.append("stage=").append(stage == null || stage.isEmpty() ? "unknown" : stage);
        if (total > 0) out.append(" (").append(completed).append('/').append(total).append(')');
        out.append(" | ");
        if (error instanceof LibraryDaap.Failure) {
            LibraryDaap.Failure failure = (LibraryDaap.Failure) error;
            out.append(failure.kind);
            if (failure.status != 0) out.append(" (").append(failure.status).append(')');
            if (!failure.detail.isEmpty()) out.append(" [").append(failure.detail).append(']');
        } else if (error instanceof DaapCodec.FormatException) {
            out.append(error.getMessage());
        } else {
            out.append(causeName(error));
        }
        return out.toString();
    }
    public static String stackSummary(Throwable error) {
        if (error == null) return "";
        StringBuilder out = new StringBuilder();
        Throwable current = error;
        int depth = 0;
        while (current != null && depth++ < 4) {
            if (out.length() > 0) out.append(" | caused by ");
            out.append(current.getClass().getName());
            StackTraceElement[] frames = current.getStackTrace();
            int shown = 0;
            for (StackTraceElement frame : frames) {
                if (shown >= 6) break;
                out.append("\n  at ").append(frame.getClassName()).append('.').append(frame.getMethodName())
                        .append('(').append(frame.getFileName() == null ? "unknown" : frame.getFileName())
                        .append(':').append(frame.getLineNumber()).append(')');
                shown++;
            }
            Throwable next = current.getCause();
            current = next == current ? null : next;
        }
        return out.toString();
    }
}
