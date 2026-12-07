// Redirects the app's reMarkable cloud traffic to a user configured server, such as rmfakecloud.
//
// Hooks two Qt functions that all HTTP and WebSocket requests of the app go through and rewrites
// scheme, host and port of requests addressed to reMarkable hosts. The approach follows
// RMHook-Android (https://github.com/NohamR/RMHook-Android, MIT) and xovi-rmfakecloud.
//
// The few Qt types used are declared by hand against Qt 6 arm64, so building needs no Qt SDK.

#include <android/log.h>
#include <dlfcn.h>
#include <jni.h>
#include <stdlib.h>

#include <string>

#include "shadowhook.h"

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "rmcloud", __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "rmcloud", __VA_ARGS__)

namespace {

// ---- Minimal Qt ABI ----

struct QByteArrayView {
    long long size;
    const char *data;
};

// QArrayDataPointer<char16_t>: { QArrayData *d; char16_t *ptr; qsizetype size; }
// The reference count is the first member of QArrayData.
struct QString {
    int *d = nullptr;
    char16_t *ptr = nullptr;
    long long size = 0;
    QString() = default;
    QString(const QString &) = delete;
    ~QString();
};

struct QUrl {
    void *d;
    QUrl(const QUrl &other);
    ~QUrl();
};

struct QNetworkRequest {
    void *d;
    QNetworkRequest(const QNetworkRequest &other);
    ~QNetworkRequest();
};

struct QtApi {
    void (*arrayDeallocate)(void *, long long, long long);
    QString (*stringFromUtf8)(QByteArrayView);
    void (*urlCopy)(QUrl *, const QUrl &);
    void (*urlDestroy)(QUrl *);
    QString (*urlHost)(const QUrl *, int);
    QString (*urlScheme)(const QUrl *);
    void (*urlSetScheme)(QUrl *, const QString &);
    void (*urlSetHost)(QUrl *, const QString &, int);
    void (*urlSetPort)(QUrl *, int);
    void (*requestCopy)(QNetworkRequest *, const QNetworkRequest &);
    void (*requestDestroy)(QNetworkRequest *);
    QUrl (*requestUrl)(const QNetworkRequest *);
    void (*requestSetUrl)(QNetworkRequest *, const QUrl &);
} qt;

QString::~QString() {
    if (d && __atomic_sub_fetch(d, 1, __ATOMIC_ACQ_REL) == 0) {
        qt.arrayDeallocate(d, sizeof(char16_t), 16);
    }
}

QUrl::QUrl(const QUrl &other) { qt.urlCopy(this, other); }
QUrl::~QUrl() { qt.urlDestroy(this); }
QNetworkRequest::QNetworkRequest(const QNetworkRequest &other) { qt.requestCopy(this, other); }
QNetworkRequest::~QNetworkRequest() { qt.requestDestroy(this); }

constexpr int kPrettyDecoded = 0;  // QUrl::ComponentFormattingOption
constexpr int kDecodedMode = 2;    // QUrl::ParsingMode

QString fromUtf8(const std::string &value) {
    return qt.stringFromUtf8({static_cast<long long>(value.size()), value.data()});
}

// Host names and schemes of interest are ASCII; anything else never matches.
std::string toAscii(const QString &value) {
    std::string out;
    out.reserve(value.size);
    for (long long i = 0; i < value.size; ++i) {
        char16_t c = value.ptr[i];
        if (c > 127) return {};
        out.push_back(c >= 'A' && c <= 'Z' ? static_cast<char>(c + 32) : static_cast<char>(c));
    }
    return out;
}

// ---- Redirection ----

// Written once before the hooks are installed, read only afterwards.
std::string serverHost;
int serverPort = 0;
bool serverHttps = true;

bool endsWith(const std::string &value, const char *suffix) {
    const std::string s(suffix);
    return value.size() > s.size() && value.compare(value.size() - s.size(), s.size(), s) == 0;
}

bool isCloudHost(const std::string &host) {
    static const char *const exact[] = {
        "hwr-production-dot-remarkable-production.appspot.com",
        "service-manager-production-dot-remarkable-production.appspot.com",
        "local.appspot.com",
        "my.remarkable.com",
        "ping.remarkable.com",
        "dev.ping.remarkable.com",
        "internal.cloud.remarkable.com",
    };
    // Regional hosts are built at runtime from the account token.
    static const char *const suffixes[] = {
        ".cloud.remarkable.com",
        ".cloud.remarkable.engineering",
        ".tectonic.remarkable.com",
    };
    for (const char *candidate : exact) {
        if (host == candidate) return true;
    }
    for (const char *suffix : suffixes) {
        if (endsWith(host, suffix)) return true;
    }
    return false;
}

// Rewrites the request in place and returns true when it targets a reMarkable host.
bool redirect(QNetworkRequest &request) {
    QUrl url = qt.requestUrl(&request);
    const std::string host = toAscii(qt.urlHost(&url, kPrettyDecoded));
    if (!isCloudHost(host)) return false;

    const std::string scheme = toAscii(qt.urlScheme(&url));
    const bool webSocket = scheme == "ws" || scheme == "wss";
    const char *target = webSocket ? (serverHttps ? "wss" : "ws") : (serverHttps ? "https" : "http");

    qt.urlSetScheme(&url, fromUtf8(target));
    qt.urlSetHost(&url, fromUtf8(serverHost), kDecodedMode);
    qt.urlSetPort(&url, serverPort);
    qt.requestSetUrl(&request, url);
    // Only the host: paths and queries can carry tokens.
    LOGI("Redirected a request for %s", host.c_str());
    return true;
}

using CreateRequest = void *(*)(void *, int, const QNetworkRequest &, void *);
using SocketOpen = void (*)(void *, const QNetworkRequest &);
CreateRequest originalCreateRequest = nullptr;
SocketOpen originalSocketOpen = nullptr;

void *hookedCreateRequest(void *self, int operation, const QNetworkRequest &request, void *body) {
    QNetworkRequest copy(request);
    redirect(copy);
    return originalCreateRequest(self, operation, copy, body);
}

void hookedSocketOpen(void *self, const QNetworkRequest &request) {
    QNetworkRequest copy(request);
    redirect(copy);
    originalSocketOpen(self, copy);
}

// ---- Setup ----

void *symbol(const char *library, const char *name) {
    // The handle is deliberately kept: the library stays loaded for the app anyway.
    void *handle = dlopen(library, RTLD_NOW);
    if (!handle) {
        LOGE("Cannot load %s: %s", library, dlerror());
        return nullptr;
    }
    void *address = dlsym(handle, name);
    if (!address) LOGE("Missing symbol %s in %s", name, library);
    return address;
}

template <typename T>
bool resolve(T &target, const char *library, const char *name) {
    target = reinterpret_cast<T>(symbol(library, name));
    return target != nullptr;
}

constexpr const char *kCore = "libQt6Core_arm64-v8a.so";
constexpr const char *kNetwork = "libQt6Network_arm64-v8a.so";
constexpr const char *kWebSockets = "libQt6WebSockets_arm64-v8a.so";

bool resolveQt() {
    return resolve(qt.arrayDeallocate, kCore, "_ZN10QArrayData10deallocateEPS_xx") &&
           resolve(qt.stringFromUtf8, kCore, "_ZN7QString8fromUtf8E14QByteArrayView") &&
           resolve(qt.urlCopy, kCore, "_ZN4QUrlC1ERKS_") &&
           resolve(qt.urlDestroy, kCore, "_ZN4QUrlD1Ev") &&
           resolve(qt.urlHost, kCore, "_ZNK4QUrl4hostE6QFlagsINS_25ComponentFormattingOptionEE") &&
           resolve(qt.urlScheme, kCore, "_ZNK4QUrl6schemeEv") &&
           resolve(qt.urlSetScheme, kCore, "_ZN4QUrl9setSchemeERK7QString") &&
           resolve(qt.urlSetHost, kCore, "_ZN4QUrl7setHostERK7QStringNS_11ParsingModeE") &&
           resolve(qt.urlSetPort, kCore, "_ZN4QUrl7setPortEi") &&
           resolve(qt.requestCopy, kNetwork, "_ZN15QNetworkRequestC1ERKS_") &&
           resolve(qt.requestDestroy, kNetwork, "_ZN15QNetworkRequestD1Ev") &&
           resolve(qt.requestUrl, kNetwork, "_ZNK15QNetworkRequest3urlEv") &&
           resolve(qt.requestSetUrl, kNetwork, "_ZN15QNetworkRequest6setUrlERK4QUrl");
}

bool hook(const char *library, const char *name, void *replacement, void **original) {
    void *address = symbol(library, name);
    if (!address) return false;
    if (!shadowhook_hook_sym_addr(address, replacement, original)) {
        LOGE("Cannot hook %s: %s", name, shadowhook_to_errmsg(shadowhook_get_errno()));
        return false;
    }
    return true;
}

bool install() {
    if (!resolveQt()) return false;
    const int error = shadowhook_init(SHADOWHOOK_MODE_UNIQUE, false);
    if (error != 0) {
        LOGE("ShadowHook init failed: %s", shadowhook_to_errmsg(error));
        return false;
    }
    return hook(kNetwork,
                "_ZN21QNetworkAccessManager13createRequestENS_9OperationERK15QNetworkRequestP9QIODevice",
                reinterpret_cast<void *>(hookedCreateRequest),
                reinterpret_cast<void **>(&originalCreateRequest)) &&
           hook(kWebSockets, "_ZN10QWebSocket4openERK15QNetworkRequest",
                reinterpret_cast<void *>(hookedSocketOpen),
                reinterpret_cast<void **>(&originalSocketOpen));
}

}  // namespace

// Without this, Android's lookup finds the JNI_OnLoad of the libshadowhook.so dependency, which
// fails because ShadowHook's Java classes are not part of the app.
extern "C" JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM *, void *) { return JNI_VERSION_1_6; }

// Called once, on the main thread, before Qt starts.
extern "C" JNIEXPORT jboolean JNICALL
Java_fr_jakubiak_extension_cloud_CloudRedirect_nativeInstall(JNIEnv *env, jclass, jstring host,
                                                             jint port, jboolean https) {
    const char *chars = env->GetStringUTFChars(host, nullptr);
    if (!chars) return JNI_FALSE;
    serverHost = chars;
    env->ReleaseStringUTFChars(host, chars);
    serverPort = port;
    serverHttps = https;

    // The app also ships a libcurl HTTP backend that these hooks do not see. Release builds use
    // the Qt backend unless a local setting says otherwise; this variable overrides the setting.
    setenv("ENABLE_CURL_HTTP_BACKEND", "0", 1);

    if (!install()) return JNI_FALSE;
    LOGI("Redirecting cloud traffic to %s://%s:%d", https ? "https" : "http", serverHost.c_str(), port);
    return JNI_TRUE;
}
