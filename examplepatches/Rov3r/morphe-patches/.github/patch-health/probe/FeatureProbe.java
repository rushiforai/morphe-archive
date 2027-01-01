package com.rov3r.extension.vsco;

import android.app.Activity;
import android.app.Dialog;
import android.app.Instrumentation;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Test-only instrumentation. No host app, account, media content or network permission. */
public final class FeatureProbe extends Instrumentation {
    private Context context;
    private SharedPreferences prefs;
    private boolean selectionOnly;

    @Override
    public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        selectionOnly = arguments != null && "true".equals(arguments.getString("selectionOnly"));
        start();
    }

    @Override
    public void onStart() {
        Bundle results = new Bundle();
        runOnMainSync(() -> {
            context = new ContextThemeWrapper(getTargetContext(),
                android.R.style.Theme_Material_Light_NoActionBar);
            prefs = PatchSettings.preferences(context);
            if (selectionOnly) {
                probe(results, "selection-isolation", this::selectionIsolation);
                return;
            }
            probe(results, "filename-template", this::filenames);
            probe(results, "download-diagnostics", this::downloadDiagnostics);
            probe(results, "detail-actions", this::detailActions);
            probe(results, "feed-actions", this::feedActions);
            probe(results, "visibility-toggles", this::visibility);
            probe(results, "link-privacy", this::linkPrivacy);
            probe(results, "hls-playlist", this::hlsPlaylist);
        });
        finish(Activity.RESULT_OK, results);
    }

    private interface Check {
        void run() throws Exception;
    }

    private void probe(Bundle results, String name, Check check) {
        if (!prefs.edit().clear().commit()) {
            results.putString(name, "blocked");
            return;
        }
        try {
            check.run();
            results.putString(name, "passed");
        } catch (AssertionError | Exception error) {
            // Only the fixed test ID and outcome leave the probe. Never log input or exceptions.
            results.putString(name, "failed");
        } finally {
            prefs.edit().clear().commit();
        }
    }

    private static void expect(boolean condition) {
        if (!condition) throw new AssertionError();
    }

    private String filename(String id, String username, String type, String extension) {
        return DownloadPostsPatch.createFileName(context, id, username, type, extension);
    }

    private void filenames() {
        expect(filename("42", "sample", "image", ".jpg").matches("vsco_42_[0-9]+\\.jpg"));
        prefs.edit().putBoolean(PatchSettings.INCLUDE_TIMESTAMP, false).commit();
        expect(filename("42", "sample", "image", ".jpg").equals("vsco_42.jpg"));
        prefs.edit().putString(PatchSettings.FILE_NAME_TEMPLATE,
            "{username}_{type}_{id}_{timestamp}").commit();
        expect(filename("42", "a/b", "video", ".mp4").equals("a_b_video_42.mp4"));
        prefs.edit().putBoolean(PatchSettings.INCLUDE_TIMESTAMP, true).commit();
        expect(filename("42", "sample", "video", ".mp4")
            .matches("sample_video_42_[0-9]+\\.mp4"));
        prefs.edit().putBoolean(PatchSettings.INCLUDE_TIMESTAMP, false)
            .putString(PatchSettings.FILE_NAME_TEMPLATE, "../").commit();
        expect(filename("42", "sample", "image", ".jpg").equals("vsco_post.jpg"));
    }

    private void downloadDiagnostics() throws Exception {
        DownloadDiagnostics.clear(context);
        expect(DownloadDiagnostics.report(context).contains("No completed download attempts."));
        DownloadDiagnostics denied = new DownloadDiagnostics(
            DownloadDiagnostics.Source.POST, false, true
        );
        denied.stage(DownloadDiagnostics.Stage.USER_FOLDER);
        denied.failure(new SecurityException("private-account/path?token=secret"));
        denied.record(context, false);
        String report = DownloadDiagnostics.report(context);
        expect(report.contains("FAILED source=POST media=image usernameFolders=true stage=USER_FOLDER error=SECURITY"));
        expect(!report.contains("private-account") && !report.contains("secret"));
        DownloadDiagnostics.UrlFacts same = DownloadDiagnostics.UrlFacts.compare(
            "//example.invalid/private?sig=a%2Fb", "https://example.invalid/private?sig=a%2Fb");
        expect("SCHEME_ONLY".equals(same.normalization) && "PRESERVED".equals(same.query));
        DownloadDiagnostics.UrlFacts changed = DownloadDiagnostics.UrlFacts.compare(
            "https://example.invalid/private?sig=a%2Fb", "https://example.invalid/private?sig=a/b");
        expect("CHANGED".equals(changed.normalization) && "CHANGED".equals(changed.query));
        expect("REMOVED".equals(DownloadDiagnostics.UrlFacts.compare(
            "https://example.invalid/private?sig=secret", "https://example.invalid/private").query));
        expect("EXPIRED".equals(DownloadDiagnostics.classifyBody(
            "<Error><Code>ExpiredToken</Code><Message>private secret</Message></Error>")));
        expect("INVALID_SIGNATURE_OR_TOKEN".equals(DownloadDiagnostics.classifyBody(
            "{\"code\":\"SignatureDoesNotMatch\",\"message\":\"private secret\"}")));
        expect("UNKNOWN".equals(DownloadDiagnostics.classifyBody(
            "<Code>private</Code><Message>AccessDenied</Message>")));
        expect("INVALID_SIGNATURE_OR_TOKEN".equals(DownloadDiagnostics.classifyBody(
            "{\"error\":\"invalid_token\",\"error_description\":\"private secret\"}")));
        expect("ACCESS_DENIED".equals(DownloadDiagnostics.classifyBody(
            "{\"error\":\"insufficient_scope\"}")));
        expect("EXPIRED".equals(DownloadDiagnostics.classifyBody(
            "{\"code\":\"UnknownOuterCode\",\"error\":{\"code\":\"expired_token\"}}")));
        expect("UNKNOWN".equals(DownloadDiagnostics.classifyBody(
            "{\"error\":\"private_secret\",\"error_description\":\"invalid_token\"}")));
        denied.urlFacts(changed);
        denied.record(context, false);
        String networkReport = DownloadDiagnostics.report(context);
        expect(networkReport.contains("normalization=CHANGED query=CHANGED"));
        expect(!networkReport.contains("example.invalid") && !networkReport.contains("sig="));
        DownloadDiagnostics http = new DownloadDiagnostics(
            DownloadDiagnostics.Source.POST, true, false
        );
        http.failure(new HlsDownloader.HttpStatusException(403, true));
        http.record(context, false);
        expect(DownloadDiagnostics.report(context).contains("stage=HLS_PLAYLIST_HTTP error=HTTP_STATUS http=403"));
        DownloadDiagnostics saved = new DownloadDiagnostics(
            DownloadDiagnostics.Source.PROFILE, false, false
        );
        saved.stage(DownloadDiagnostics.Stage.CLOSE_DOCUMENT);
        saved.bytesWritten(42);
        expect(saved.hasBytes());
        saved.record(context, true);
        expect(DownloadDiagnostics.report(context).contains("SAVED source=PROFILE"));
        for (int i = 0; i < 20; i++) {
            saved.record(context, true);
        }
        report = DownloadDiagnostics.report(context);
        expect(report.split("\\n").length == 21);
        expect(!report.contains("USER_FOLDER") && !report.contains("HLS_PLAYLIST_HTTP"));
        DownloadDiagnostics.clear(context);
        expect(DownloadDiagnostics.report(context).contains("No completed download attempts."));
        repeatDownloadDiagnostics();
        edgeDownloadDiagnostics();
    }

    private void repeatDownloadDiagnostics() throws Exception {
        String request = "https://example.invalid/private?sig=original-secret";
        String firstTarget = "https://cdn.invalid/private?sig=redirect-secret";
        recordResponse(request, firstTarget, 403, "120", "<Code>ExpiredToken</Code>");
        String report = DownloadDiagnostics.report(context);
        expect(report.contains("finalHost=CHANGED cacheAge=POSITIVE errorBody=READ responseType=XML"));
        expect("HTML".equals(DownloadDiagnostics.classifyResponseType("text/html; charset=utf-8")));
        expect("JSON".equals(DownloadDiagnostics.classifyResponseType("application/problem+json")));
        expect("OTHER".equals(DownloadDiagnostics.classifyResponseType("private-secret")));
        expect(report.contains("previousProcess=UNKNOWN previousRequest=UNKNOWN previousFinal=UNKNOWN"));
        recordResponse(request, firstTarget, 403, "0", "");
        expect(lastDiagnostic().contains("previousProcess=SAME previousRequest=SAME previousFinal=SAME"));
        expect(lastDiagnostic().contains("cacheAge=ZERO errorBody=EMPTY"));
        // Simulate a process restart without a live app: retain the comparison
        // key and markers but replace only the synthetic previous process nonce.
        String stateKey = "download_diagnostics_comparison";
        String state = prefs.getString(stateKey, "");
        expect(state.split(":", -1).length == 3);
        prefs.edit().putString(stateKey, "previous-test-process" + state.substring(state.indexOf(':'))).commit();
        recordResponse(request, "https://cdn.invalid/private?sig=new-secret", 200, null, null);
        expect(lastDiagnostic().contains("previousProcess=CHANGED previousRequest=SAME previousFinal=CHANGED"));
        expect(lastDiagnostic().contains("cacheAge=ABSENT"));
        recordResponse("https://example.invalid/other", "https://example.invalid/other", 403, "bad", null);
        expect(lastDiagnostic().contains("finalHost=SAME cacheAge=UNKNOWN errorBody=NO_STREAM"));
        expect(lastDiagnostic().contains("previousProcess=SAME previousRequest=CHANGED previousFinal=CHANGED"));
        report = DownloadDiagnostics.report(context);
        expect(!report.contains("example.invalid") && !report.contains("cdn.invalid")
            && !report.contains("secret") && !report.contains(state.split(":", -1)[1]));
        DownloadDiagnostics.clear(context);
        expect(!prefs.contains(stateKey) && !prefs.contains("download_diagnostics_comparison_secret"));
        recordResponse(request, firstTarget, 403, null, null);
        expect(lastDiagnostic().contains("previousProcess=UNKNOWN previousRequest=UNKNOWN previousFinal=UNKNOWN"));
    }

    private String lastDiagnostic() {
        String report = DownloadDiagnostics.report(context);
        return report.substring(report.lastIndexOf('\n') + 1);
    }

    private void recordResponse(String request, String target, int status, String age, String body)
        throws Exception {
        HttpURLConnection response = new HttpURLConnection(new URL(target)) {
            @Override public void connect() {}
            @Override public void disconnect() {}
            @Override public boolean usingProxy() { return false; }
            @Override public String getHeaderField(String name) {
                if ("Age".equals(name)) return age;
                if ("Content-Type".equals(name)) return body == null ? null : "application/xml";
                return null;
            }
            @Override public InputStream getErrorStream() {
                return body == null ? null : new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8));
            }
        };
        DownloadDiagnostics trace = new DownloadDiagnostics(DownloadDiagnostics.Source.POST, false, true);
        trace.stage(DownloadDiagnostics.Stage.HTTP_RESPONSE);
        trace.httpStatus(status);
        trace.inspectHttpResponse(response, request, status);
        trace.record(context, status == 200);
    }

    private void edgeDownloadDiagnostics() throws Exception {
        expect("ACCESS_DENIED".equals(DownloadDiagnostics.classifyHtml("<html><title>403 Forbidden</title></html>")));
        expect("POSSIBLE_CHALLENGE".equals(DownloadDiagnostics.classifyHtml("<title>Just a moment...</title>")));
        expect("UNKNOWN".equals(DownloadDiagnostics.classifyHtml("<title>private-secret</title><p>Access denied</p>")));
        expect("HIT".equals(DownloadDiagnostics.classifyCacheResult(null, "Hit from cloudfront")));
        expect("OTHER".equals(DownloadDiagnostics.classifyCacheResult("private-secret", null)));
        String url = "https://example.invalid/private?sig=secret";
        // available() reports zero even though read() can return a delayed body.
        byte[] html = "<title>Access Denied</title><p>private-secret</p>".getBytes(StandardCharsets.UTF_8);
        InputStream delayed = new ByteArrayInputStream(html) {
            @Override public synchronized int available() { return 0; }
        };
        recordEdgeResponse(url, delayed);
        String report = lastDiagnostic();
        expect(report.contains("serverError=ACCESS_DENIED"));
        expect(report.contains("errorBody=READ responseType=HTML cdnHint=CLOUDFLARE_HINT"));
        expect(report.contains("challengeHint=EXPLICIT cacheResult=MISS retryAfter=PRESENT"));
        expect(!report.contains("private-secret") && !report.contains("example.invalid"));

        byte[] oversized = new byte[8192];
        java.util.Arrays.fill(oversized, (byte) 'x');
        ByteArrayInputStream large = new ByteArrayInputStream(oversized);
        recordEdgeResponse(url, large);
        expect(lastDiagnostic().contains("errorBody=LIMIT"));
        expect(large.available() == 4096);

        InputStream blocked = new InputStream() {
            @Override public int read() throws java.io.IOException {
                try {
                    Thread.sleep(10000);
                    return -1;
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new java.io.IOException("private-secret");
                }
            }
        };
        long started = System.nanoTime();
        recordEdgeResponse(url, blocked);
        expect(lastDiagnostic().contains("errorBody=TIMEOUT"));
        expect((System.nanoTime() - started) / 1000000L < 3000);
        DownloadDiagnostics.clear(context);
    }

    private void recordEdgeResponse(String url, InputStream input) throws Exception {
        HttpURLConnection response = new HttpURLConnection(new URL(url)) {
            @Override public void connect() {}
            @Override public void disconnect() {}
            @Override public boolean usingProxy() { return false; }
            @Override public String getHeaderField(String name) {
                switch (name) {
                    case "Content-Type": return "text/html; charset=utf-8";
                    case "CF-Ray": return "private-secret";
                    case "cf-mitigated": return "challenge";
                    case "CF-Cache-Status": return "MISS";
                    case "Retry-After": return "60";
                    default: return null;
                }
            }
            @Override public InputStream getErrorStream() { return input; }
        };
        DownloadDiagnostics trace = new DownloadDiagnostics(DownloadDiagnostics.Source.POST, false, true);
        trace.stage(DownloadDiagnostics.Stage.HTTP_RESPONSE);
        trace.httpStatus(403);
        trace.inspectHttpResponse(response, url, 403);
        trace.record(context, false);
    }

    private int id(String name) {
        int result = context.getResources().getIdentifier(name, "id", context.getPackageName());
        expect(result != 0);
        return result;
    }

    private ImageButton button(String name) {
        ImageButton view = new ImageButton(context);
        view.setId(id(name));
        return view;
    }

    private void detailActions() {
        showNativeActions();
        LinearLayout row = new LinearLayout(context);
        ImageButton favorite = button("detail_view_favorite_button");
        row.addView(favorite, new LinearLayout.LayoutParams(48, 48));
        row.addView(button("detail_view_forward_button"), new LinearLayout.LayoutParams(48, 48));
        ImageButton download = button("morphe_vsco_detail_download_button");
        row.addView(download, new LinearLayout.LayoutParams(48, 48));
        DownloadPostsPatch.attachDownloadButton(row);
        DownloadPostsPatch.attachDownloadButton(row);
        expect(row.getChildCount() == 5);
        expect(row.findViewById(download.getId()) == download);
        View copy = row.findViewWithTag("rov3r_morphe_vsco_copy_button");
        View share = row.findViewWithTag("rov3r_morphe_vsco_share_button");
        expect(copy != null && share != null && download.hasOnClickListeners());
        expect(download.getVisibility() == View.VISIBLE);
        expect(copy.getVisibility() == View.GONE && share.getVisibility() == View.GONE);
        prefs.edit().putBoolean(PatchSettings.COPY_LINK_BUTTON, true)
            .putBoolean(PatchSettings.SHARE_LINK_BUTTON, true).commit();
        DownloadPostsPatch.applyButtonPreferences(row);
        expect(copy.getVisibility() == View.GONE && share.getVisibility() == View.GONE);
        prefs.edit().putBoolean(PatchSettings.HIDE_ACTION_FAVORITE, true).commit();
        PatchSettings.applyBeforeDraw(context, row);
        expect(favorite.getVisibility() == View.GONE);
        expect(copy.getVisibility() == View.VISIBLE && share.getVisibility() == View.GONE);
        prefs.edit().putBoolean(PatchSettings.HIDE_ACTION_MESSAGE, true).commit();
        PatchSettings.applyBeforeDraw(context, row);
        expect(share.getVisibility() == View.VISIBLE);
        prefs.edit().putBoolean(PatchSettings.DOWNLOAD_TOOLS, false).commit();
        DownloadPostsPatch.applyButtonPreferences(row);
        expect(download.getVisibility() == View.GONE && copy.getVisibility() == View.VISIBLE
            && share.getVisibility() == View.VISIBLE);
        prefs.edit().clear().commit();
        showNativeActions();
        PatchSettings.applyBeforeDraw(context, row);
        expect(favorite.getVisibility() == View.VISIBLE && download.getVisibility() == View.VISIBLE
            && copy.getVisibility() == View.GONE && share.getVisibility() == View.GONE);
    }

    private void showNativeActions() {
        prefs.edit().putBoolean(PatchSettings.HIDE_ACTION_FAVORITE, false)
            .putBoolean(PatchSettings.HIDE_ACTION_REPOST, false)
            .putBoolean(PatchSettings.HIDE_ACTION_MESSAGE, false).commit();
    }

    private void feedActions() {
        for (String favoriteName : new String[] {"image_item_favorite_button", "video_item_favorite_button"}) {
            RelativeLayout card = new RelativeLayout(context);
            ImageButton favorite = button(favoriteName);
            card.addView(favorite, new RelativeLayout.LayoutParams(48, 48));
            DownloadPostsPatch.attachFeedButtons(card);
            DownloadPostsPatch.attachFeedButtons(card);
            expect(card.getChildCount() == 2);
            View added = card.findViewWithTag("rov3r_morphe_vsco_feed_download_button");
            expect(added != null && added.hasOnClickListeners());
            expect(added.getVisibility() == View.VISIBLE);
            prefs.edit().putBoolean(PatchSettings.DOWNLOAD_TOOLS, false).commit();
            DownloadPostsPatch.applyButtonPreferences(card);
            expect(added.getVisibility() == View.GONE && favorite.getVisibility() == View.VISIBLE);
            prefs.edit().clear().commit();
            DownloadPostsPatch.applyButtonPreferences(card);
            expect(added.getVisibility() == View.VISIBLE);
        }
        RelativeLayout inflated = new RelativeLayout(context);
        inflated.addView(button("image_item_favorite_button"), new RelativeLayout.LayoutParams(48, 48));
        ImageButton download = button("morphe_vsco_feed_image_download_button");
        inflated.addView(download, new RelativeLayout.LayoutParams(48, 48));
        DownloadPostsPatch.bindInflatedDownloadButton(download);
        DownloadPostsPatch.attachFeedButtons(inflated);
        expect(inflated.getChildCount() == 2 && download.hasOnClickListeners());
    }

    private void visibility() {
        String[][] checks = {
            {"user_profile_follow_button", PatchSettings.HIDE_PROFILE_FOLLOW},
            {"user_profile_message_button", PatchSettings.HIDE_PROFILE_MESSAGE},
            {"message_bullet_divider", PatchSettings.HIDE_PROFILE_MESSAGE},
            {"membership_badge", PatchSettings.HIDE_MEMBER_BADGE},
            {"suggested_users", PatchSettings.HIDE_SUGGESTED_USERS},
            {"global_menu_vsco_one_card", PatchSettings.HIDE_MEMBERSHIP_PROMOTIONS},
            {"edit_upsell_banner", PatchSettings.HIDE_PROMOTIONAL_CARDS},
        };
        LinearLayout root = new LinearLayout(context);
        for (String[] check : checks) {
            prefs.edit().putBoolean(check[1], false).commit();
        }
        for (String[] check : checks) {
            View view = new View(context);
            view.setId(id(check[0]));
            view.setVisibility(View.INVISIBLE);
            root.addView(view);
            PatchSettings.applyBeforeDraw(context, root);
            expect(view.getVisibility() == View.INVISIBLE);
            prefs.edit().putBoolean(check[1], true).commit();
            PatchSettings.applyBeforeDraw(context, root);
            PatchSettings.applyBeforeDraw(context, root);
            expect(view.getVisibility() == View.GONE);
            prefs.edit().putBoolean(check[1], false).commit();
            PatchSettings.applyBeforeDraw(context, root);
            expect(view.getVisibility() == View.INVISIBLE);
        }
    }

    private void selectionIsolation() throws Exception {
        // Simulate a user who previously had all features, then repatched with
        // only Copy media link and Hide Favorite action.
        expect(PatchSettings.available(context, PatchSettings.COPY_LINK_BUTTON));
        expect(PatchSettings.enabled(context, PatchSettings.HIDE_ACTION_FAVORITE, false));
        for (String key : new String[] {
            PatchSettings.DOWNLOAD_TOOLS, PatchSettings.SHARE_LINK_BUTTON,
            PatchSettings.HIDE_ACTION_MESSAGE, PatchSettings.HIDE_PROFILE_FOLLOW,
            PatchSettings.PROFILE_PHOTO_VIEWER, PatchSettings.DISABLE_VIDEO_AUTOPLAY,
            PatchSettings.ALWAYS_UNMUTE_VIDEO, PatchSettings.BLOCK_USAGE_ANALYTICS,
            PatchSettings.BLOCK_MARKETING_ATTRIBUTION
        }) {
            prefs.edit().putBoolean(key, true).commit();
            expect(!PatchSettings.available(context, key));
            expect(!PatchSettings.enabled(context, key, true));
        }

        LinearLayout row = new LinearLayout(context);
        ImageButton favorite = button("detail_view_favorite_button");
        ImageButton forward = button("detail_view_forward_button");
        row.addView(favorite, new LinearLayout.LayoutParams(48, 48));
        row.addView(forward, new LinearLayout.LayoutParams(48, 48));
        DownloadPostsPatch.attachDownloadButton(row);
        DownloadPostsPatch.attachDownloadButton(row);
        expect(row.getChildCount() == 3);
        expect(row.findViewWithTag("rov3r_morphe_vsco_download_button") == null);
        expect(row.findViewWithTag("rov3r_morphe_vsco_share_button") == null);
        View copy = row.findViewWithTag("rov3r_morphe_vsco_copy_button");
        expect(copy != null && copy.hasOnClickListeners() && copy.getVisibility() == View.GONE);
        prefs.edit().putBoolean(PatchSettings.COPY_LINK_BUTTON, true).commit();
        PatchSettings.applyBeforeDraw(context, row);
        expect(favorite.getVisibility() == View.GONE && forward.getVisibility() == View.VISIBLE);
        expect(copy.getVisibility() == View.VISIBLE);
        prefs.edit().putBoolean(PatchSettings.HIDE_ACTION_FAVORITE, false).commit();
        PatchSettings.applyBeforeDraw(context, row);
        expect(favorite.getVisibility() == View.VISIBLE && copy.getVisibility() == View.GONE);

        RelativeLayout feed = new RelativeLayout(context);
        feed.addView(button("image_item_favorite_button"), new RelativeLayout.LayoutParams(48, 48));
        DownloadPostsPatch.attachFeedButtons(feed);
        expect(feed.getChildCount() == 1);

        LinearLayout menu = new LinearLayout(context);
        Class<?>[] signature = {LinearLayout.class, Dialog.class, String.class, String.class, boolean.class};
        invoke(DownloadPostsPatch.class, "addOverflowAction", signature, menu,
            null, "copy", "Copy", true);
        invoke(DownloadPostsPatch.class, "addOverflowAction", signature, menu,
            null, "share", "Share", false);
        expect(menu.getChildCount() == 1 && menu.findViewWithTag("copy") != null);
    }

    private static Object invoke(Class<?> type, String name, Class<?>[] parameterTypes,
                                 Object... values) throws Exception {
        Method method = type.getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method.invoke(null, values);
    }

    private void linkPrivacy() throws Exception {
        String clean = (String) invoke(DownloadPostsPatch.class, "removeTrackingParameters",
            new Class<?>[] {String.class}, "https://example.invalid/p?utm_source=test&fbclid=x&keep=1&keep=2#part");
        Uri uri = Uri.parse(clean);
        expect(uri.getQueryParameter("utm_source") == null && uri.getQueryParameter("fbclid") == null);
        expect(uri.getQueryParameters("keep").size() == 2 && "part".equals(uri.getFragment()));
        expect("https://example.invalid/p".equals(DownloadPostsPatch.fullQualityUrl("//example.invalid/p", false)));
    }

    private static Object field(Object instance, String name) throws Exception {
        Field field = instance.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(instance);
    }

    private void hlsPlaylist() throws Exception {
        expect(HlsDownloader.isHls("https://example.invalid/a.M3U8?x=1"));
        expect(!HlsDownloader.isHls("https://example.invalid/a.mp4?x=.m3u8"));
        String base = "https://example.invalid/master.m3u8";
        String master = "#EXTM3U\n#EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID=\"a\",DEFAULT=YES,URI=\"audio.m3u8\"\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=100\nlow.m3u8\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=200,AUDIO=\"a\"\nhigh.m3u8\n";
        String[] selected = (String[]) invoke(HlsDownloader.class, "chooseVariant",
            new Class<?>[] {String.class, String.class}, master, base);
        expect(selected != null && selected[0].equals("https://example.invalid/high.m3u8")
            && selected[1].equals("https://example.invalid/audio.m3u8"));
        String media = "#EXTM3U\n#EXT-X-MAP:URI=\"init.mp4\",BYTERANGE=\"5@0\"\n"
            + "#EXT-X-BYTERANGE:10@20\npart.mp4\n#EXT-X-BYTERANGE:15\npart.mp4\n";
        Object parsed = invoke(HlsDownloader.class, "parseMedia",
            new Class<?>[] {String.class, String.class}, media, base);
        List<?> segments = (List<?>) field(parsed, "segments");
        expect(segments.size() == 2 && (Long) field(segments.get(0), "offset") == 20L
            && (Long) field(segments.get(1), "offset") == 30L
            && (Long) field(segments.get(1), "length") == 15L);
        expect((Long) field(field(parsed, "init"), "length") == 5L);
        expect(invoke(HlsDownloader.class, "parseMedia", new Class<?>[] {String.class, String.class},
            "#EXTM3U\n#EXT-X-KEY:METHOD=AES-128,URI=\"key\"\npart.ts\n", base) == null);
    }
}
