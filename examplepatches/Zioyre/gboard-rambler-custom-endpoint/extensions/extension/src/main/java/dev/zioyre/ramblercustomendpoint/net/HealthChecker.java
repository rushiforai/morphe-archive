package dev.zioyre.ramblercustomendpoint.net;

import dev.zioyre.ramblercustomendpoint.EndpointUrl;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** {@code GET /v1/rambler/health} (Protocol v1, section 1). Blocking; call off the main thread. */
public final class HealthChecker {
    public static final int SUPPORTED_PROTOCOL_VERSION = 1;

    public static final class Result {
        public final boolean ok;
        public final int httpStatus;
        public final String status;
        public final int protocolVersion;
        public final String activeMode;
        public final List<String> availableModes;
        public final String sttBackend;
        public final String llmBackend;
        public final String voxtralBackend;
        public final long latencyMs;
        public final String error;

        Result(boolean ok, int httpStatus, String status, int protocolVersion, String activeMode,
                List<String> availableModes, String sttBackend, String llmBackend,
                String voxtralBackend, long latencyMs, String error) {
            this.ok = ok;
            this.httpStatus = httpStatus;
            this.status = status;
            this.protocolVersion = protocolVersion;
            this.activeMode = activeMode;
            this.availableModes = availableModes;
            this.sttBackend = sttBackend;
            this.llmBackend = llmBackend;
            this.voxtralBackend = voxtralBackend;
            this.latencyMs = latencyMs;
            this.error = error;
        }

        static Result failure(int httpStatus, long latencyMs, String error) {
            return new Result(false, httpStatus, null, 0, null,
                    Collections.<String>emptyList(), null, null, null, latencyMs, error);
        }

        /** Multi-line human readable summary for the settings screen. */
        public String describe() {
            if (!ok) {
                return "✗ " + error + (latencyMs >= 0 ? " (" + latencyMs + " ms)" : "");
            }
            StringBuilder sb = new StringBuilder();
            sb.append("✓ ").append(status).append(" · protocol v").append(protocolVersion)
                    .append(" · ").append(latencyMs).append(" ms");
            sb.append("\nActive mode: ").append(activeMode == null ? "?" : activeMode);
            if (!availableModes.isEmpty()) {
                sb.append("\nAvailable modes: ").append(join(availableModes));
            }
            sb.append("\nSTT: ").append(orDash(sttBackend))
                    .append(" · LLM: ").append(orDash(llmBackend))
                    .append(" · Voxtral: ").append(orDash(voxtralBackend));
            return sb.toString();
        }
    }

    private HealthChecker() {
    }

    public static Result check(EndpointUrl endpoint, String token, int timeoutMs) {
        long start = System.nanoTime();
        try {
            Map<String, String> headers = new LinkedHashMap<>();
            if (token != null && !token.isEmpty()) {
                headers.put("Authorization", "Bearer " + token);
            }
            HttpGet.Response response = HttpGet.get(
                    endpoint.host, endpoint.port, endpoint.secure, endpoint.hostHeader(),
                    endpoint.healthPath(), headers, timeoutMs, timeoutMs);
            long latency = (System.nanoTime() - start) / 1_000_000L;
            return parse(response.status, response.body, latency);
        } catch (Throwable t) {
            long latency = (System.nanoTime() - start) / 1_000_000L;
            String msg = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
            return Result.failure(-1, latency, "Connection failed: " + msg);
        }
    }

    public static Result parse(int httpStatus, String body, long latencyMs) {
        if (httpStatus == 401 || httpStatus == 403) {
            return Result.failure(httpStatus, latencyMs, "Unauthorized (HTTP " + httpStatus + ") — check the Bearer token");
        }
        if (httpStatus != 200) {
            return Result.failure(httpStatus, latencyMs, "HTTP " + httpStatus);
        }
        try {
            JSONObject json = new JSONObject(body);
            String status = json.optString("status", "");
            int version = json.optInt("protocol_version", 0);
            List<String> modes = new ArrayList<>();
            JSONArray arr = json.optJSONArray("available_modes");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    modes.add(arr.optString(i));
                }
            }
            boolean ok = "ok".equalsIgnoreCase(status) && version == SUPPORTED_PROTOCOL_VERSION;
            String err = null;
            if (!"ok".equalsIgnoreCase(status)) {
                err = "Gateway status: " + (status.isEmpty() ? "unknown" : status);
            } else if (version != SUPPORTED_PROTOCOL_VERSION) {
                err = "Unsupported protocol_version " + version + " (client speaks v1)";
            }
            return new Result(ok, httpStatus, status, version,
                    optNullable(json, "active_mode"), Collections.unmodifiableList(modes),
                    optNullable(json, "stt_backend"), optNullable(json, "llm_backend"),
                    optNullable(json, "voxtral_backend"), latencyMs, err);
        } catch (Exception e) {
            return Result.failure(httpStatus, latencyMs, "Invalid health JSON: " + e.getMessage());
        }
    }

    private static String optNullable(JSONObject json, String key) {
        if (!json.has(key) || json.isNull(key)) {
            return null;
        }
        return json.optString(key, null);
    }

    private static String join(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String s : items) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(s);
        }
        return sb.toString();
    }

    private static String orDash(String s) {
        return s == null || s.isEmpty() ? "—" : s;
    }
}
