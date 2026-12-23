package app.x70ny0.extension.expresso;

import as.a0;
import as.b0;
import as.c0;
import as.e0;
import as.f0;
import as.w;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Adds an in-app OkHttp interceptor that keeps the synthetic Expresso subscriber session alive. */
@SuppressWarnings("unused")
public final class SessionInterceptor {
    private static final String ENTITLEMENTS =
        "\"entitlements\":{\"hasWeeklyAccess\":true,\"hasDailyAccess\":true,\"semanario\":true,\"diario\":true," +
        "\"expresso\":{\"hasWeeklyAccess\":true,\"hasDailyAccess\":true,\"semanario\":true,\"diario\":true}," +
        "\"expresso.pt\":{\"hasWeeklyAccess\":true,\"hasDailyAccess\":true,\"semanario\":true,\"diario\":true}}";
    private static final String USER =
        "{\"email\":\"subscriber@expresso.local\",\"uuid\":\"00000000-0000-0000-0000-000000000001\"," +
        "\"properties\":{}," + ENTITLEMENTS + "}";
    private static final String SESSION_JSON =
        "{\"token\":\"expresso-local-token\",\"expires\":4102444800000," + ENTITLEMENTS + ",\"user\":" + USER + "}";

    private SessionInterceptor() {}

    public static a0 wrap(a0 client) {
        try {
            return client.B().a(new InAppInterceptor()).c();
        } catch (Throwable t) {
            return client;
        }
    }

    private static final class InAppInterceptor implements w {
        @Override
        public e0 intercept(w.a chain) {
            c0 request = chain.c();
            try {
                String url = String.valueOf(request.l());
                String body = null;
                int status = 200;
                String reason = "OK";
                if (url.contains("/sso/v2/api/session")) {
                    body = SESSION_JSON;
                } else if (isTracking(url)) {
                    body = "";
                    status = 204;
                    reason = "No Content";
                }
                if (body != null) {
                    e0.a builder = new e0.a();
                    builder.r(request).p(b0.HTTP_1_1).g(status).m(reason)
                        .b(f0.a.c(body.getBytes(StandardCharsets.UTF_8), null))
                        .a("Content-Type", "application/json");
                    return builder.c();
                }
            } catch (Throwable ignored) {
            }
            return chain.b(request);
        }
    }

    private static boolean isTracking(String url) {
        String u = url.toLowerCase(Locale.ROOT);
        String[] needles = {
            "doubleclick.net", "googlesyndication.com", "googleadservices.com", "googletagservices.com",
            "googletagmanager.com", "google-analytics.com", "app-measurement.com",
            "firebaseinstallations.googleapis.com", "firebaselogging-pa.googleapis.com",
            "crashlytics.com", "crashlyticsreports", "firebase-settings.crashlytics.com",
            "appcenter.ms", "mobile.events.data.microsoft.com", "onesignal.com",
            "gemius.com", "gemius.pl", "hit.gemius.pl", "adocean.pl",
            "didomi.io", "privacy-center.org", "id5-sync.com",
            "connect.facebook.net", "graph.facebook.com", "an.facebook.com",
            "analytics.impresa.pt", "analytics-bundle", "/js/analytics/", "/api/consumption/events",
            "/analytics/", "/analytics?", "/tracking", "/telemetry", "/metrics"
        };
        for (String n : needles) {
            if (u.contains(n)) return true;
        }
        return false;
    }
}
