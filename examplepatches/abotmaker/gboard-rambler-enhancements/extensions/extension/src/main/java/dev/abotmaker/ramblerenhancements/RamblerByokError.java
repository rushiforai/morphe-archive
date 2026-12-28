package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import java.util.Locale;

/**
 * Turns a failed BYOK call into a short reason the user can act on. Messages stay short because
 * Android cuts toasts off after two lines.
 */
final class RamblerByokError {
    enum Kind {
        OFFLINE(true),
        TIMEOUT(true),
        BAD_KEY(false),
        RATE_LIMIT(true),
        BAD_MODEL(false),
        TOO_LONG(false),
        SERVER(true),
        EMPTY(true),
        OTHER(true);

        /** False when sending the same request again can only fail the same way. */
        final boolean canRetry;

        Kind(boolean canRetry) {
            this.canRetry = canRetry;
        }
    }

    private RamblerByokError() {
    }

    static Kind classify(RamblerWritingToolsByokClient.CallResult result) {
        if (result == null) {
            return Kind.OTHER;
        }
        if (result.success) {
            return Kind.EMPTY;
        }
        String summary = result.errorSummary == null
                ? ""
                : result.errorSummary.toLowerCase(Locale.US);
        int code = result.httpCode;
        if (code >= 200 && code < 300) {
            return summary.contains("empty") ? Kind.EMPTY : Kind.OTHER;
        }
        if (code == 0) {
            return classifyException(summary);
        }
        if (code == 401 || code == 403) {
            return Kind.BAD_KEY;
        }
        if (code == 429) {
            return Kind.RATE_LIMIT;
        }
        if (code == 404) {
            return Kind.BAD_MODEL;
        }
        if (code == 408 || code == 504) {
            return Kind.TIMEOUT;
        }
        if (code == 413 || summary.contains("context length") || summary.contains("too long")) {
            return Kind.TOO_LONG;
        }
        if (code >= 500) {
            return Kind.SERVER;
        }
        // Gemini reports a wrong key, and Groq a retired model, as a plain 400.
        if (summary.contains("api key") || summary.contains("api_key")) {
            return Kind.BAD_KEY;
        }
        if (summary.contains("model") && (summary.contains("not found")
                || summary.contains("does not exist")
                || summary.contains("decommissioned")
                || summary.contains("not supported"))) {
            return Kind.BAD_MODEL;
        }
        return Kind.OTHER;
    }

    /** Failures with no HTTP status start with the exception's class name. */
    private static Kind classifyException(String summary) {
        // A connect timeout means the server was never reached, so it is not a slow model.
        if (summary.contains("failed to connect")
                || summary.startsWith("unknownhostexception")
                || summary.startsWith("connectexception")
                || summary.startsWith("noroutetohostexception")
                || summary.startsWith("socketexception")
                || summary.startsWith("ssl")) {
            return Kind.OFFLINE;
        }
        if (summary.startsWith("sockettimeoutexception")
                || summary.startsWith("interruptedioexception")) {
            return Kind.TIMEOUT;
        }
        if (summary.startsWith("malformedurlexception")) {
            return Kind.BAD_MODEL;
        }
        if (summary.startsWith("empty response") || summary.startsWith("model returned empty")) {
            return Kind.EMPTY;
        }
        return Kind.OTHER;
    }

    static String message(
            Context context,
            RamblerWritingToolsByokClient.CallResult result,
            RamblerWritingToolsByokClient.Config config) {
        String service = config.serviceName();
        int code = result == null ? 0 : result.httpCode;
        switch (classify(result)) {
            case OFFLINE:
                return RamblerText.format(context, R.string.rambler_err_offline, service);
            case TIMEOUT:
                return RamblerText.format(context, R.string.rambler_err_timeout, service);
            case BAD_KEY:
                return RamblerText.format(context, R.string.rambler_err_key, service);
            case RATE_LIMIT:
                return RamblerText.format(context, R.string.rambler_err_rate, service);
            case BAD_MODEL:
                return RamblerText.format(context, R.string.rambler_err_model, service);
            case TOO_LONG:
                return RamblerText.format(context, R.string.rambler_err_too_long, service);
            case SERVER:
                return RamblerText.format(context, R.string.rambler_err_server, service, code);
            case EMPTY:
                return RamblerText.format(context, R.string.rambler_err_empty, service);
            default:
                return code >= 300
                        ? RamblerText.format(context, R.string.rambler_err_other_http, service, code)
                        : RamblerText.format(context, R.string.rambler_err_other, service);
        }
    }
}
