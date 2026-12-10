# /// script
# requires-python = ">=3.9"
# dependencies = []
# ///
"""Run offline request-parsing regressions with a JDK, without Android or Gradle.

Usage: uv run test/test_request_parsing.py [--java-home /path/to/jdk]

The okhttp, org.json, androidx and Morphe stubs below exist only in a temporary test
directory and are never packaged into an extension. None of the methods under test touch
them, so every stub method throws: a stub that is reached is a test that is wrong about
what it is measuring, and it fails rather than passing quietly.
"""

import argparse
import os
from pathlib import Path
import shutil
import subprocess
import tempfile


STUBS = {
    "androidx/annotation/NonNull.java": """
package androidx.annotation;
public @interface NonNull {}
""",
    "androidx/annotation/Nullable.java": """
package androidx.annotation;
public @interface Nullable {}
""",
    "app/morphe/extension/shared/Logger.java": """
package app.morphe.extension.shared;
public class Logger {
    public interface LogMessage { String buildMessageString(); }
    public static void printDebug(LogMessage message) {}
    public static void printInfo(LogMessage message) {}
    public static void printInfo(LogMessage message, Throwable ex) {}
    public static void printException(LogMessage message, Throwable ex) {}
}
""",
    "org/json/JSONException.java": """
package org.json;
public class JSONException extends Exception {
    public JSONException(String message) { super(message); }
}
""",
    "org/json/JSONObject.java": """
package org.json;
public class JSONObject {
    public static final Object NULL = new Object();
    public JSONObject() {}
    public JSONObject(String source) throws JSONException { throw new AssertionError(); }
    public JSONObject put(String key, Object value) throws JSONException { throw new AssertionError(); }
    public JSONObject put(String key, int value) throws JSONException { throw new AssertionError(); }
    public Object opt(String key) { throw new AssertionError(); }
    public JSONObject optJSONObject(String key) { throw new AssertionError(); }
    public JSONArray optJSONArray(String key) { throw new AssertionError(); }
    public String optString(String key) { throw new AssertionError(); }
    public String optString(String key, String fallback) { throw new AssertionError(); }
    public java.util.Iterator<String> keys() { throw new AssertionError(); }
}
""",
    "org/json/JSONArray.java": """
package org.json;
public class JSONArray {
    public JSONArray() {}
    public JSONArray(String source) throws JSONException { throw new AssertionError(); }
    public JSONArray(java.util.Collection<?> values) { throw new AssertionError(); }
    public int length() { throw new AssertionError(); }
    public JSONArray put(Object value) { throw new AssertionError(); }
    public Object get(int index) throws JSONException { throw new AssertionError(); }
    public JSONObject optJSONObject(int index) { throw new AssertionError(); }
    public Object opt(int index) { throw new AssertionError(); }
}
""",
    "android/content/Context.java": """
package android.content;
public abstract class Context {}
""",
    "android/view/View.java": """
package android.view;
public class View {
    public android.content.Context getContext() { throw new AssertionError(); }
}
""",
    "app/morphe/extension/syncforreddit/settings/SyncUpSettings.java": """
package app.morphe.extension.syncforreddit.settings;
public class SyncUpSettings {
    /** What a test has set, standing in for the reader's settings. */
    public static final java.util.Map<String, Boolean> SET = new java.util.HashMap<>();
    public static boolean flag(String key, boolean fallback) {
        Boolean set = SET.get(key);
        return set == null ? fallback : set;
    }
}
""",
    "y7/b.java": """
package y7;
public class b {
    public static boolean b(android.content.Context context, String url) {
        throw new AssertionError();
    }
}
""",
    "android/util/Base64.java": """
package android.util;
public class Base64 {
    public static final int DEFAULT = 0;
    public static byte[] decode(String text, int flags) {
        // The platform throws IllegalArgumentException for text that is not base64, which is
        // what the code under test catches, and so is what this has to do too.
        return java.util.Base64.getMimeDecoder().decode(text);
    }
}
""",
    "okhttp3/OkHttpClient.java": """
package okhttp3;
public class OkHttpClient {
    public Call newCall(Request request) { throw new AssertionError(); }
    public static class Builder {
        public Builder sslSocketFactory(javax.net.ssl.SSLSocketFactory factory,
                                        javax.net.ssl.X509TrustManager trusting) {
            return this;
        }
        public Builder connectTimeout(long time, java.util.concurrent.TimeUnit unit) { return this; }
        public Builder readTimeout(long time, java.util.concurrent.TimeUnit unit) { return this; }
        public OkHttpClient build() { throw new AssertionError(); }
    }
}
""",
    "okhttp3/Call.java": """
package okhttp3;
public interface Call {
    Response execute() throws java.io.IOException;
}
""",
    "okhttp3/Interceptor.java": """
package okhttp3;
public interface Interceptor {
    Response intercept(Chain chain) throws java.io.IOException;
    interface Chain {
        Request request();
        Response proceed(Request request) throws java.io.IOException;
    }
}
""",
    "okhttp3/HttpUrl.java": """
package okhttp3;
public final class HttpUrl {
    public String host() { throw new AssertionError(); }
    public String encodedPath() { throw new AssertionError(); }
    public String queryParameter(String name) { throw new AssertionError(); }
    public static final class Builder {
        public Builder scheme(String scheme) { throw new AssertionError(); }
        public Builder host(String host) { throw new AssertionError(); }
        public Builder addPathSegment(String segment) { throw new AssertionError(); }
        public Builder addQueryParameter(String name, String value) { throw new AssertionError(); }
        public HttpUrl build() { throw new AssertionError(); }
    }
}
""",
    "okhttp3/MediaType.java": """
package okhttp3;
public final class MediaType {
    public static MediaType get(String type) { throw new AssertionError(); }
    public String type() { throw new AssertionError(); }
    public String subtype() { throw new AssertionError(); }
}
""",
    "okhttp3/Protocol.java": """
package okhttp3;
public enum Protocol { HTTP_1_1 }
""",
    "okhttp3/RequestBody.java": """
package okhttp3;
public abstract class RequestBody {}
""",
    "okhttp3/Request.java": """
package okhttp3;
public final class Request {
    public HttpUrl url() { throw new AssertionError(); }
    public RequestBody body() { throw new AssertionError(); }
    public Builder newBuilder() { throw new AssertionError(); }
    public static final class Builder {
        public Builder url(HttpUrl url) { throw new AssertionError(); }
        public Builder get() { throw new AssertionError(); }
        public Request build() { throw new AssertionError(); }
    }
}
""",
    "okhttp3/ResponseBody.java": """
package okhttp3;
public abstract class ResponseBody {
    public static ResponseBody create(String content, MediaType type) { throw new AssertionError(); }
    public String string() throws java.io.IOException { throw new AssertionError(); }
    public MediaType contentType() { throw new AssertionError(); }
}
""",
    "okhttp3/Response.java": """
package okhttp3;
public final class Response implements java.io.Closeable {
    public boolean isSuccessful() { throw new AssertionError(); }
    public int code() { throw new AssertionError(); }
    public ResponseBody body() { throw new AssertionError(); }
    public void close() { throw new AssertionError(); }
    public Builder newBuilder() { throw new AssertionError(); }
    public static final class Builder {
        public Builder message(String message) { throw new AssertionError(); }
        public Builder code(int code) { throw new AssertionError(); }
        public Builder request(Request request) { throw new AssertionError(); }
        public Builder protocol(Protocol protocol) { throw new AssertionError(); }
        public Builder header(String name, String value) { throw new AssertionError(); }
        public Builder removeHeader(String name) { throw new AssertionError(); }
        public Builder body(ResponseBody body) { throw new AssertionError(); }
        public Response build() { throw new AssertionError(); }
    }
}
""",
}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--java-home", default=os.environ.get("JAVA_HOME"))
    args = parser.parse_args()

    def tool(name):
        executable = name + (".exe" if os.name == "nt" else "")
        found = str(Path(args.java_home) / "bin" / executable) if args.java_home else shutil.which(executable)
        if not found or not Path(found).is_file():
            raise SystemExit("Could not find " + name + "; pass --java-home or set JAVA_HOME.")
        return found

    project = Path(__file__).resolve().parent.parent
    shared = project / "extensions/shared/library/src/main/java"
    sync = project / "extensions/syncforreddit/src/main/java"
    tests = project / "test/java/app/morphe/extension/syncforreddit/http"

    sources = [
        shared / "app/morphe/extension/shared/requests/PatchedditInterceptor.java",
        sync / "app/morphe/extension/syncforreddit/http/posts/FixPostLookupPatch.java",
        sync / "app/morphe/extension/syncforreddit/http/comments/FixMoreCommentsPatch.java",
        sync / "app/morphe/extension/syncforreddit/http/imgur/ImgurIds.java",
        sync / "app/morphe/extension/syncforreddit/redirects/imgur/ImgurRoutes.java",
        sync / "app/morphe/extension/syncforreddit/redirects/ClientCertificate.java",
        sync / "app/morphe/extension/syncforreddit/http/instagram/InstagramReasons.java",
        sync / "app/morphe/extension/syncforreddit/http/instagram/InstagramCaptions.java",
        sync / "app/morphe/extension/syncforreddit/http/x/XStatus.java",
        sync / "app/morphe/extension/syncforreddit/http/posts/TappableLinksPatch.java",
        sync / "app/morphe/extension/syncforreddit/http/posts/SuperscriptBracketsPatch.java",
        sync / "app/morphe/extension/syncforreddit/settings/S3Signer.java",
        sync / "app/morphe/extension/syncforreddit/settings/S3Crypt.java",
        sync / "app/morphe/extension/syncforreddit/help/HelpDocument.java",
        sync / "app/morphe/extension/syncforreddit/ui/feedback/record/Scrub.java",
        sync / "app/morphe/extension/syncforreddit/ui/feedback/record/ReportSettings.java",
        sync / "app/morphe/extension/syncforreddit/ui/search/SearchLinks.java",
        tests / "RequestParsingTest.java",
        tests / "ImgurIdsTest.java",
        tests / "ImgurRoutesTest.java",
        tests / "ClientCertificateTest.java",
        tests / "instagram/InstagramReasonsTest.java",
        tests / "instagram/InstagramCaptionsTest.java",
        tests / "x/XStatusTest.java",
        tests / "posts/TappableLinksTest.java",
        tests / "posts/SuperscriptBracketsTest.java",
        tests / "S3BackupTest.java",
        tests / "HelpDocumentTest.java",
        tests / "ReportScrubTest.java",
        tests / "SearchLinksTest.java",
    ]
    for source in sources:
        if not source.is_file():
            raise SystemExit("Missing source: " + str(source))

    with tempfile.TemporaryDirectory(prefix="sync-up-request-tests-") as directory:
        temporary = Path(directory)
        classes = temporary / "classes"
        classes.mkdir()
        for name, contents in STUBS.items():
            path = temporary / "stubs" / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(contents, encoding="utf-8")
            sources.append(path)
        subprocess.run([tool("javac"), "--release", "11", "-nowarn",
                        "-d", str(classes), *map(str, sources)], check=True)
        subprocess.run([tool("java"), "-cp", str(classes),
                        "app.morphe.extension.syncforreddit.http.HelpDocumentTest",
                        str(project / "docs/help")], check=True)
        for name in ("RequestParsingTest", "ImgurIdsTest", "ImgurRoutesTest",
                     "ClientCertificateTest", "instagram.InstagramReasonsTest",
                     "instagram.InstagramCaptionsTest",
                     "x.XStatusTest", "posts.TappableLinksTest",
                     "posts.SuperscriptBracketsTest", "S3BackupTest", "ReportScrubTest",
                     "SearchLinksTest"):
            subprocess.run([tool("java"), "-cp", str(classes),
                            "app.morphe.extension.syncforreddit.http." + name], check=True)


if __name__ == "__main__":
    main()
