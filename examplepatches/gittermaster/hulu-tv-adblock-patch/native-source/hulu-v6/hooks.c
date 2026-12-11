#include <stdlib.h>
#include <jni.h>
#include <android/log.h>
#include <zlib.h>
#include <stdatomic.h>
#include <errno.h>
#include <string.h>
#include "shadowhook.h"

#define TAG "HuluDiagnostic"
#define LOG(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)

static int (*original_inflate)(z_streamp, int) = NULL;
static _Atomic unsigned int calls = 0;
static void *hook_stub = NULL;


static int contains_marker(
    const unsigned char *data,
    size_t length,
    const char *marker
) {
    size_t n = strlen(marker);
    if (!data || length < n) return 0;

    for (size_t i = 0; i <= length - n; i++) {
        if (memcmp(data + i, marker, n) == 0)
            return 1;
    }

    return 0;
}

static int diagnostic_inflate(z_streamp stream, int flush) {
    unsigned int before = stream ? stream->avail_out : 0;

    unsigned char *output = stream ? stream->next_out : NULL;
    int result = original_inflate(stream, flush);
    int saved_errno = errno;

    unsigned int after = stream ? stream->avail_out : 0;
    unsigned int produced = before >= after ? before - after : 0;

    unsigned int count = atomic_fetch_add(&calls, 1) + 1;

    if (count <= 20 || count % 100 == 0) {
        LOG("inflate call=%u produced=%u result=%d",
            count, produced, result);
    }

    if (output && produced > 0 &&
        (result == Z_OK || result == Z_STREAM_END)) {

        int start = contains_marker(output, produced, "<MPD");
        int end = contains_marker(output, produced, "</MPD>");
        int period = contains_marker(output, produced, "<Period");
        int type = contains_marker(output, produced, "period-type");

        
        int ad_id = contains_marker(output, produced, "ad-id:2018");
        int bumper_id = contains_marker(output, produced, "bumper-id:2018");
        int asset_id = contains_marker(output, produced, "asset-id:2018");
        int ad_prefix = contains_marker(output, produced, "ad-");
        int content_prefix = contains_marker(output, produced, "content-");

        if (start || end || period || type ||
            ad_id || bumper_id || asset_id) {

            LOG("V3_MARKERS call=%u ad_id=%d bumper_id=%d asset_id=%d ad_prefix=%d content_prefix=%d",
                count, ad_id, bumper_id, asset_id,
                ad_prefix, content_prefix);
        }

        if (start || end || period || type) {

            LOG("MANIFEST call=%u bytes=%u total=%lu result=%d start=%d end=%d period=%d type=%d",
                count, produced, (unsigned long)stream->total_out,
                result, start, end, period, type);
        }
    }

    errno = saved_errno;
    return result;
}


extern void inspect_manifest(const char *, unsigned int);

extern char *rewrite_manifest(const char *, unsigned int, unsigned int *);

static void *parser_stub = NULL;

static int (*original_parse)(
    void *, const char *, unsigned int,
    long long, const void *, int
) = NULL;

static int diagnostic_parse(
    void *self,
    const char *data,
    unsigned int length,
    long long timestamp,
    const void *url,
    int flags
) {
    int incoming_errno = errno;

    if (data && length > 0 && length <= 4194304) {
        const unsigned char *buf =
            (const unsigned char *)data;

        int start = contains_marker(buf, length, "<MPD");
        int end = contains_marker(buf, length, "</MPD>");

        LOG("V4_PARSE bytes=%u start=%d end=%d",
            length, start, end);

        if (start && end)
            inspect_manifest(data, length);
    }

    unsigned int rewritten_length = length;

    char *rewritten = rewrite_manifest(
        data, length, &rewritten_length
    );

    errno = incoming_errno;

    int result = original_parse(
        self,
        rewritten ? rewritten : data,
        rewritten ? rewritten_length : length,
        timestamp, url, flags
    );

    int saved_errno = errno;

    free(rewritten);
    LOG("V4_PARSE_RETURN result=%d", result);
    errno = saved_errno;

    return result;
}

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM *vm, void *reserved) {
    LOG("Custom experimental V6 library loaded");

    int result = shadowhook_init(SHADOWHOOK_MODE_UNIQUE, false);
    LOG("ShadowHook init=%d", result);

    if (result != 0) {
        return JNI_VERSION_1_6;
    }

    hook_stub = shadowhook_hook_sym_name(
        "libwkf_support.so",
        "inflate",
        (void *)diagnostic_inflate,
        (void **)&original_inflate
    );

    int error = shadowhook_get_errno();

    LOG("Hook registered=%d status=%d message=%s",
        hook_stub != NULL,
        error,
        shadowhook_to_errmsg(error));

    
    parser_stub = shadowhook_hook_sym_name(
        "libwkf_support.so",
        "_ZN18MEDIAdashMPDParser4Impl5ParseEPKcjxRKNSt6__ndk112basic_stringIcNS3_11char_traitsIcEE17MEDIAstlAllocatorIcEEEi",
        (void *)diagnostic_parse,
        (void **)&original_parse
    );

    LOG("V4_PARSER registered=%d status=%d",
        parser_stub != NULL, shadowhook_get_errno());

return JNI_VERSION_1_6;
}
