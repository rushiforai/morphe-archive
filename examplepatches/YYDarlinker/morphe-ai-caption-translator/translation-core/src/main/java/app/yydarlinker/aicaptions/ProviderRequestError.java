package app.yydarlinker.aicaptions;

import app.yydarlinker.aicaptions.EndpointCapabilities.BudgetField;
import app.yydarlinker.aicaptions.EndpointCapabilities.ResponseFormat;
import app.yydarlinker.aicaptions.EndpointCapabilities.ThinkingPolicy;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Classifies a 400/422 before changing any of the fields in the request. */
final class ProviderRequestError {
    private static final Pattern INSPECTION = Pattern.compile(
            "data_inspection_failed|content[_ -]filter|content_policy_violation|content[_ -]moderation"
                    + "|content_blocked|responsibleaipolicyviolation|inappropriate content|safety policy");
    private static final Pattern AUTH = Pattern.compile(
            "invalid_api_key|api_key_invalid|authentication|unauthori[sz]ed|invalid (?:api[ -]?)?key"
                    + "|permission_denied|invalid (?:access )?token|access denied|forbidden");
    private static final Pattern QUOTA = Pattern.compile(
            "insufficient_quota|rate[_ -]limit|quota|insufficient (?:balance|credits)|billing");
    private static final Pattern MODEL = Pattern.compile(
            "model_not_found|unknown[_ -]model|invalid[_ -]model(?:[_ -]id|[_ -]name)?\\b|no such model"
                    + "|(?:model|deployment)\\b.{0,140}(?:not found|does not exist|not exist)"
                    + "|deployment[_ -]?not[_ -]?found");
    private static final Pattern FORMAT = Pattern.compile(
            "json_prompt_required|json.{0,160}(?:messages|prompt)|(?:messages|prompt).{0,160}json"
                    + "|(?:malformed|invalid)[_ -]json|json[_ -](?:decode|parse)|invalid[_ -](?:request[_ -])?body"
                    + "|(?:invalid|malformed) (?:format|schema)|format (?:error|invalid)|type[_ -]error"
                    + "|messages?\\.(?:\\d|content)|schema[_ -]validation");
    private static final Pattern REJECT = Pattern.compile(
            "unsupported|not support|does not accept|not (?:allowed|permitted|recognized|valid)"
                    + "|invalid|unknown|unrecognized|unexpected|extra_forbidden|not permitted"
                    + "|must|expected|only|allowed values|not available|cannot|can't|incompatible|deprecated"
                    + "|too (?:large|small)|out of range");
    private static final Pattern UNKNOWN_FIELD = Pattern.compile(
            "(?:unknown|unrecognized|unexpected|unsupported|extra)[_ -](?:request[_ -])?(?:parameter|field|argument|key)"
                    + "|extra inputs|extra_forbidden|not permitted|not recognized|does not accept"
                    + "|unsupported_parameter");
    private static final Pattern FIELD_REFUSAL = Pattern.compile(
            "unsupported|not support|not allowed|deprecated|unknown|unrecognized|unexpected");
    private static final Pattern VALUE = Pattern.compile(
            "unsupported[_ -]value|invalid[_ -]value|value_error|literal_error|enum"
                    + "|supported values|allowed values|valid values|one of|must be|expected"
                    + "|only (?:supports?|accepts?)|does not support.{0,60}\\bvalue\\b"
                    + "|(?:above|below)[_ -](?:maximum|minimum)|too (?:large|small)|out of range"
                    + "|greater_than|less_than|integer_parsing");
    private static final Pattern ALLOWED_MINIMAL = Pattern.compile(
            "(?:supported values|allowed values|valid values|one of|only supports?|only accepts?"
                    + "|(?:available|supported|allowed|valid) (?:options|efforts))[^.!?\\n]*\\bminimal\\b");
    private static final Pattern MINIMAL_HINT = word("minimal");

    private final List<Detail> details = new ArrayList<>();
    private final String text;

    private record Detail(String param, String metadata, String message) {}

    ProviderRequestError(String body) {
        JSONObject root = null;
        try {
            root = new JSONObject(body);
        } catch (JSONException invalid) {
            // Several compatible endpoints return plain text for request validation.
        }
        if (root != null) read(root);
        if (details.isEmpty()) read(body);
        StringBuilder all = new StringBuilder();
        for (Detail detail : details)
            all.append(detail.param).append(' ').append(detail.metadata).append(' ')
                    .append(detail.message).append('\n');
        text = all.toString();
    }

    private void read(Object value) {
        if (value instanceof JSONObject object) {
            String param = field(object, "param") + " " + field(object, "loc");
            String metadata = field(object, "code") + " " + field(object, "type");
            String message = field(object, "message") + " " + field(object, "msg");
            if (!(param + metadata + message).trim().isEmpty()) details.add(new Detail(param, metadata, message));
            read(object.opt("error"));
            read(object.opt("errors"));
            read(object.opt("detail"));
        } else if (value instanceof JSONArray array) {
            for (int i = 0; i < array.length(); i++) read(array.opt(i));
        } else if (value instanceof String string) {
            details.add(new Detail("", "", lower(string)));
        }
    }

    private static String lower(String text) {
        return text.toLowerCase(Locale.ROOT);
    }

    private static String field(JSONObject object, String key) {
        return object.isNull(key) ? "" : lower(object.optString(key));
    }

    private static boolean matches(Pattern pattern, String text) {
        return pattern.matcher(text).find();
    }

    boolean inspected() {
        return matches(INSPECTION, text);
    }

    String terminalReason() {
        if (inspected()) return "content_filter";
        if (matches(AUTH, text)) return "authentication_rejected";
        if (matches(QUOTA, text)) return "quota_rejected";
        if (matches(MODEL, text)) return "model_rejected";
        return "";
    }

    private enum Rejection { NONE, UNSPECIFIED, FIELD, VALUE }

    private Rejection rejection(JSONObject sent, String field) {
        if (field.isEmpty() || !sent.has(field)) return Rejection.NONE;
        Pattern name = word(field);
        Rejection result = Rejection.NONE;
        for (Detail detail : details) {
            boolean named = matches(name, detail.param);
            String message = relevantMessage(detail.message, name, named);
            String metadata = named || detail.param.trim().isEmpty() ? detail.metadata : "";
            String evidence = metadata + " " + message;
            if (!named && (!matches(name, evidence) || !matches(REJECT, evidence))) continue;

            // Structured codes take priority over wording such as "unsupported parameter value."
            if (matches(VALUE, metadata)) return Rejection.VALUE;
            if (matches(UNKNOWN_FIELD, metadata)) result = Rejection.FIELD;
            else if (matches(VALUE, message)) return Rejection.VALUE;
            else if (matches(UNKNOWN_FIELD, message)) result = Rejection.FIELD;
            else if (matches(REJECT, message)) {
                Object value = sent.opt(field);
                if (value instanceof JSONObject object) value = object.opt("type");
                if (value instanceof String string && !string.isEmpty() && !string.equals(field)
                        && matches(word(string), message)) return Rejection.VALUE;
                if (matches(FIELD_REFUSAL, message)) result = Rejection.FIELD;
                else if (result == Rejection.NONE) result = Rejection.UNSPECIFIED;
            } else if (named && result == Rejection.NONE) {
                result = Rejection.UNSPECIFIED;
            }
        }
        return result;
    }

    private static String relevantMessage(String message, Pattern field, boolean named) {
        if (!matches(field, message)) return named ? message : "";
        StringBuilder relevant = new StringBuilder();
        for (String clause : message.split("[;\\n]+|[.!?]\\s+"))
            if (matches(field, clause)) relevant.append(clause).append(' ');
        return relevant.toString();
    }

    private static Pattern word(String value) {
        return Pattern.compile("(?<![a-z0-9_])" + Pattern.quote(value) + "(?![a-z0-9_])");
    }

    record Decision(EndpointCapabilities next, boolean retry, String reason) {}

    Decision negotiate(JSONObject sent, ProviderRequestPolicy policy, EndpointCapabilities current,
                       boolean speculativeFirstPost) {
        String terminal = terminalReason();
        if (!terminal.isEmpty()) return new Decision(current, false, terminal);

        ResponseFormat format = current.responseFormat();
        BudgetField budget = current.budgetField();
        ThinkingPolicy thinking = current.thinkingPolicy();
        Rejection formatError = rejection(sent, "response_format");
        // Some providers name only the response_format type in their validation error.
        JSONObject sentFormat = sent.optJSONObject("response_format");
        if (formatError == Rejection.NONE && sentFormat != null && matches(REJECT, text)
                && text.contains(sentFormat.optString("type"))) formatError = Rejection.VALUE;
        Rejection budgetError = rejection(sent, budget.field);
        Rejection thinkingError = rejection(sent, thinking.action().field);
        boolean penalty = rejection(sent, "presence_penalty") != Rejection.NONE;
        boolean streaming = sent.optBoolean("stream");
        boolean streamError = streaming && (rejection(sent, "stream") != Rejection.NONE
                || rejection(sent, "stream_options") != Rejection.NONE);
        boolean parameterError = formatError != Rejection.NONE || budgetError != Rejection.NONE
                || thinkingError != Rejection.NONE || penalty;
        boolean formatFailure = matches(FORMAT, text);
        boolean generic = !parameterError && !streamError && !formatFailure
                && details.stream().noneMatch(detail -> !detail.param.trim().isEmpty())
                && !matches(UNKNOWN_FIELD, text);
        if (formatError != Rejection.NONE)
            format = format == ResponseFormat.JSON_SCHEMA ? ResponseFormat.JSON_OBJECT : ResponseFormat.OMIT;
        if (budgetError == Rejection.FIELD && !current.budgetSwitched()) budget = budget.other();
        boolean speculative = policy.speculative(thinking);
        if (thinkingError != Rejection.NONE || generic && speculativeFirstPost && speculative) {
            boolean allowsMinimal = matches(ALLOWED_MINIMAL, text)
                    || speculative && matches(MINIMAL_HINT, text);
            thinking = policy.fallback(thinking, thinkingError != Rejection.VALUE, allowsMinimal);
        }
        boolean dropStream = streamError || streaming && !parameterError && thinking.equals(current.thinkingPolicy());
        EndpointCapabilities next = current.negotiated(format, thinking, budget, penalty, dropStream);
        String reason = formatError != Rejection.NONE ? "response_format_unsupported"
                : thinkingError != Rejection.NONE ? "thinking_unsupported"
                : budgetError != Rejection.NONE ? "output_budget_rejected"
                : penalty ? "presence_penalty_unsupported"
                : dropStream ? "stream_unsupported"
                : formatFailure ? "json_prompt_required" : "invalid_request";
        return new Decision(next, !next.equals(current), reason);
    }
}
