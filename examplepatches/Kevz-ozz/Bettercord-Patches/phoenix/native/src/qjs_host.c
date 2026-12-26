#include "qjs_host.h"

#include "quickjs.h"

#include <ctype.h>
#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>

#ifdef __ANDROID__
#include <android/log.h>
#define ALOG(prio, fmt, ...) __android_log_print((prio), "BettercordPhoenix", fmt, ##__VA_ARGS__)
#else
#define ALOG(prio, fmt, ...) ((void)0)
#endif

static pthread_mutex_t g_lock = PTHREAD_MUTEX_INITIALIZER;
static JSRuntime *g_rt = NULL;
static JSContext *g_ctx = NULL;
static char g_files_dir[512];
static char g_storage_path[640];
static char g_abi[64] = "unknown";
static char g_app_version[64] = "unknown";
static int g_sdk_int = 0;
static int g_loaded_plugins = 0;
static int g_failed_plugins = 0;

static char g_logs[BC_LOG_RING_CAP][BC_LOG_LINE_MAX];
static int g_log_head = 0;
static int g_log_count = 0;

/* Redacts Discord-like JWT tokens (aaa.bbb.ccc with long base64 segments) before storing logs. */
static void redact_tokens(const char *src, char *dst, size_t cap) {
    if (!cap) return;
    size_t i = 0, o = 0;
    while (src && src[i] && o + 1 < cap) {
        if (isalnum((unsigned char)src[i]) || src[i] == '_' || src[i] == '-') {
            size_t start = i;
            int dots = 0;
            size_t seg_len[3] = {0, 0, 0};
            while (src[i] && (isalnum((unsigned char)src[i]) || src[i] == '_' || src[i] == '-' || src[i] == '.')) {
                if (src[i] == '.') {
                    dots++;
                    if (dots > 2) break;
                } else {
                    seg_len[dots]++;
                }
                i++;
            }
            if (dots == 2 && seg_len[0] >= 16 && seg_len[1] >= 4 && seg_len[2] >= 16) {
                const char *rep = "[redacted]";
                size_t rlen = strlen(rep);
                if (o + rlen >= cap) break;
                memcpy(dst + o, rep, rlen);
                o += rlen;
            } else {
                size_t len = i - start;
                if (o + len >= cap) len = cap - 1 - o;
                memcpy(dst + o, src + start, len);
                o += len;
            }
        } else {
            char ch = src[i++];
            dst[o++] = (ch == '\n' || ch == '\r') ? ' ' : ch;
        }
    }
    dst[o] = '\0';
}

static void push_log(const char *level, const char *tag, const char *msg) {
    char safe[BC_LOG_LINE_MAX];
    redact_tokens(msg ? msg : "", safe, sizeof(safe));
    snprintf(g_logs[g_log_head], BC_LOG_LINE_MAX, "[%s][%s] %s",
             level ? level : "I", tag ? tag : "bc", safe);
    ALOG(4, "%s", g_logs[g_log_head]);
    g_log_head = (g_log_head + 1) % BC_LOG_RING_CAP;
    if (g_log_count < BC_LOG_RING_CAP) g_log_count++;
}

static char *read_file_text(const char *path) {
    FILE *f = fopen(path, "rb");
    if (!f) return NULL;
    fseek(f, 0, SEEK_END);
    long sz = ftell(f);
    fseek(f, 0, SEEK_SET);
    if (sz < 0 || sz > 1024 * 1024) {
        fclose(f);
        return NULL;
    }
    char *buf = (char *)malloc((size_t)sz + 1);
    if (!buf) {
        fclose(f);
        return NULL;
    }
    size_t n = fread(buf, 1, (size_t)sz, f);
    fclose(f);
    buf[n] = '\0';
    return buf;
}

static int write_file_text(const char *path, const char *text) {
    FILE *f = fopen(path, "wb");
    if (!f) return -1;
    size_t len = text ? strlen(text) : 0;
    size_t written = fwrite(text ? text : "", 1, len, f);
    fclose(f);
    return written == len ? 0 : -1;
}

static JSValue js_bc_log(JSContext *ctx, JSValueConst this_val, int argc, JSValueConst *argv) {
    (void)this_val;
    const char *level = argc > 0 ? JS_ToCString(ctx, argv[0]) : NULL;
    const char *tag   = argc > 1 ? JS_ToCString(ctx, argv[1]) : NULL;
    const char *msg   = argc > 2 ? JS_ToCString(ctx, argv[2]) : NULL;
    push_log(level ? level : "I", tag ? tag : "plugin", msg ? msg : "");
    if (level) JS_FreeCString(ctx, level);
    if (tag)   JS_FreeCString(ctx, tag);
    if (msg)   JS_FreeCString(ctx, msg);
    return JS_UNDEFINED;
}

static JSValue js_bc_storage_load_all(JSContext *ctx, JSValueConst this_val, int argc, JSValueConst *argv) {
    (void)this_val; (void)argc; (void)argv;
    char *raw = g_storage_path[0] ? read_file_text(g_storage_path) : NULL;
    if (!raw || !raw[0]) {
        free(raw);
        return JS_NewString(ctx, "{}");
    }
    JSValue val = JS_NewString(ctx, raw);
    free(raw);
    return val;
}

static JSValue js_bc_storage_save_all(JSContext *ctx, JSValueConst this_val, int argc, JSValueConst *argv) {
    (void)this_val;
    if (argc < 1 || !g_storage_path[0]) return JS_NewBool(ctx, 0);
    const char *raw = JS_ToCString(ctx, argv[0]);
    if (!raw) return JS_NewBool(ctx, 0);
    int rc = write_file_text(g_storage_path, raw);
    JS_FreeCString(ctx, raw);
    return JS_NewBool(ctx, rc == 0);
}

static const char *BC_BOOTSTRAP_JS =
    "(function(g){"
    "  var listeners = Object.create(null);"
    "  var hooks = Object.create(null);"
    "  var commands = Object.create(null);"
    "  var cache = null;"
    "  function loadCache(){"
    "    if (cache) return cache;"
    "    try { cache = JSON.parse(g.__bcLoadStorage() || '{}') || {}; }"
    "    catch (_) { cache = {}; }"
    "    return cache;"
    "  }"
    "  function saveCache(){"
    "    try { return !!g.__bcSaveStorage(JSON.stringify(cache || {})); }"
    "    catch (_) { return false; }"
    "  }"
    "  g.bc = {"
    "    version: g.__bcVersion,"
    "    abi: g.__bcAbi,"
    "    appVersion: g.__bcAppVersion,"
    "    sdkInt: g.__bcSdkInt,"
    "    runtime: 'quickjs-ng',"
    "    log: function(level, tag, msg){ g.__bcLog(String(level||'I'), String(tag||'plugin'), String(msg||'')); },"
    "    storage: {"
    "      get: function(key, fallback){ var c = loadCache(); return Object.prototype.hasOwnProperty.call(c, key) ? c[key] : fallback; },"
    "      set: function(key, val){ var c = loadCache(); c[String(key)] = val; return saveCache(); }"
    "    },"
    "    on: function(ev, fn){"
    "      if (typeof fn !== 'function') return function(){};"
    "      var k = String(ev);"
    "      if (!listeners[k]) listeners[k] = [];"
    "      listeners[k].push(fn);"
    "      return function(){ listeners[k] = (listeners[k]||[]).filter(function(f){ return f !== fn; }); };"
    "    },"
    "    hook: function(target, spec){"
    "      if (!spec || typeof spec !== 'object') return function(){};"
    "      var k = String(target);"
    "      if (!hooks[k]) hooks[k] = [];"
    "      hooks[k].push(spec);"
    "      return function(){ hooks[k] = (hooks[k]||[]).filter(function(s){ return s !== spec; }); };"
    "    },"
    "    commands: {"
    "      register: function(name, handler){ if (typeof handler === 'function') commands[String(name)] = handler; },"
    "      list: function(){ return Object.keys(commands); },"
    "      run: function(name, args){ var fn = commands[String(name)]; return fn ? fn(args) : null; }"
    "    },"
    "    _emit: function(ev, payloadJson){"
    "      var list = listeners[String(ev)]; if (!list || !list.length) return 0;"
    "      var data = null; try { data = payloadJson ? JSON.parse(payloadJson) : null; } catch (_) { data = payloadJson; }"
    "      var ran = 0;"
    "      for (var i = 0; i < list.length; i++) {"
    "        try { list[i](data); ran++; } catch (e) { g.__bcLog('E', 'event:' + ev, String(e)); }"
    "      }"
    "      return ran;"
    "    },"
    "    _runBefore: function(target, input){"
    "      var list = hooks[String(target)]; if (!list || !list.length) return String(input);"
    "      var cur = String(input);"
    "      for (var i = 0; i < list.length; i++) {"
    "        var fn = list[i] && list[i].before;"
    "        if (typeof fn !== 'function') continue;"
    "        try { var out = fn(cur); if (typeof out === 'string') cur = out; }"
    "        catch (e) { g.__bcLog('E', 'hook:' + target, String(e)); }"
    "      }"
    "      return cur;"
    "    }"
    "  };"
    "})(globalThis);";

int bc_host_init(const char *files_dir, const char *app_version, const char *abi, int sdk_int) {
    pthread_mutex_lock(&g_lock);
    if (g_rt && g_ctx) {
        pthread_mutex_unlock(&g_lock);
        return 0;
    }

    snprintf(g_files_dir, sizeof(g_files_dir), "%s", files_dir ? files_dir : "");
    snprintf(g_app_version, sizeof(g_app_version), "%s", app_version ? app_version : "unknown");
    snprintf(g_abi, sizeof(g_abi), "%s", abi ? abi : "unknown");
    g_sdk_int = sdk_int;
    g_loaded_plugins = 0;
    g_failed_plugins = 0;

    if (g_files_dir[0]) {
        mkdir(g_files_dir, 0700);
        snprintf(g_storage_path, sizeof(g_storage_path), "%s/storage.json", g_files_dir);
    } else {
        g_storage_path[0] = '\0';
    }

    g_rt = JS_NewRuntime();
    if (!g_rt) {
        pthread_mutex_unlock(&g_lock);
        return -1;
    }
    JS_SetMemoryLimit(g_rt, 24 * 1024 * 1024); /* 24 MB cap for plugins */
    JS_SetMaxStackSize(g_rt, 512 * 1024);

    g_ctx = JS_NewContext(g_rt);
    if (!g_ctx) {
        JS_FreeRuntime(g_rt);
        g_rt = NULL;
        pthread_mutex_unlock(&g_lock);
        return -2;
    }

    JSValue global = JS_GetGlobalObject(g_ctx);
    JS_SetPropertyStr(g_ctx, global, "__bcVersion", JS_NewString(g_ctx, BC_PHOENIX_VERSION));
    JS_SetPropertyStr(g_ctx, global, "__bcAbi", JS_NewString(g_ctx, g_abi));
    JS_SetPropertyStr(g_ctx, global, "__bcAppVersion", JS_NewString(g_ctx, g_app_version));
    JS_SetPropertyStr(g_ctx, global, "__bcSdkInt", JS_NewInt32(g_ctx, g_sdk_int));
    JS_SetPropertyStr(g_ctx, global, "__bcLog", JS_NewCFunction(g_ctx, js_bc_log, "__bcLog", 3));
    JS_SetPropertyStr(g_ctx, global, "__bcLoadStorage", JS_NewCFunction(g_ctx, js_bc_storage_load_all, "__bcLoadStorage", 0));
    JS_SetPropertyStr(g_ctx, global, "__bcSaveStorage", JS_NewCFunction(g_ctx, js_bc_storage_save_all, "__bcSaveStorage", 1));
    JS_FreeValue(g_ctx, global);

    JSValue res = JS_Eval(g_ctx, BC_BOOTSTRAP_JS, strlen(BC_BOOTSTRAP_JS), "<bc-bootstrap>", JS_EVAL_TYPE_GLOBAL);
    int rc = 0;
    if (JS_IsException(res)) {
        push_log("E", "boot", "failed to bootstrap bc.* API");
        rc = -3;
    } else {
        push_log("I", "boot", "QuickJS-NG runtime ready");
    }
    JS_FreeValue(g_ctx, res);
    pthread_mutex_unlock(&g_lock);
    return rc;
}

int bc_host_eval_plugin(const char *plugin_id, const char *source, char *err_buf, size_t err_cap) {
    if (err_buf && err_cap) err_buf[0] = '\0';
    if (!plugin_id || !source) return -1;

    pthread_mutex_lock(&g_lock);
    if (!g_ctx) {
        pthread_mutex_unlock(&g_lock);
        return -2;
    }

    JSValue res = JS_Eval(g_ctx, source, strlen(source), plugin_id, JS_EVAL_TYPE_GLOBAL);
    int rc = 0;
    if (JS_IsException(res)) {
        JSValue exc = JS_GetException(g_ctx);
        const char *msg = JS_ToCString(g_ctx, exc);
        if (msg) {
            push_log("E", plugin_id, msg);
            if (err_buf && err_cap) snprintf(err_buf, err_cap, "%s", msg);
            JS_FreeCString(g_ctx, msg);
        }
        JS_FreeValue(g_ctx, exc);
        g_failed_plugins++;
        rc = -3;
    } else {
        g_loaded_plugins++;
        push_log("I", plugin_id, "plugin loaded");
    }
    JS_FreeValue(g_ctx, res);
    pthread_mutex_unlock(&g_lock);
    return rc;
}

int bc_host_dispatch_event(const char *event_name, const char *json_payload) {
    if (!event_name) return -1;
    pthread_mutex_lock(&g_lock);
    if (!g_ctx) { pthread_mutex_unlock(&g_lock); return -2; }

    JSValue global = JS_GetGlobalObject(g_ctx);
    JSValue bc = JS_GetPropertyStr(g_ctx, global, "bc");
    JSValue emit = JS_GetPropertyStr(g_ctx, bc, "_emit");
    JSValue argv[2] = {
        JS_NewString(g_ctx, event_name),
        JS_NewString(g_ctx, json_payload ? json_payload : "null")
    };
    JSValue res = JS_Call(g_ctx, emit, bc, 2, argv);
    int count = 0;
    if (!JS_IsException(res)) JS_ToInt32(g_ctx, &count, res);
    JS_FreeValue(g_ctx, res);
    JS_FreeValue(g_ctx, argv[0]);
    JS_FreeValue(g_ctx, argv[1]);
    JS_FreeValue(g_ctx, emit);
    JS_FreeValue(g_ctx, bc);
    JS_FreeValue(g_ctx, global);
    pthread_mutex_unlock(&g_lock);
    return count;
}

int bc_host_run_hook_before(const char *target, const char *input, char *out_buf, size_t out_cap) {
    if (!target || !input || !out_buf || !out_cap) return -1;
    snprintf(out_buf, out_cap, "%s", input);

    pthread_mutex_lock(&g_lock);
    if (!g_ctx) { pthread_mutex_unlock(&g_lock); return -2; }

    JSValue global = JS_GetGlobalObject(g_ctx);
    JSValue bc = JS_GetPropertyStr(g_ctx, global, "bc");
    JSValue fn = JS_GetPropertyStr(g_ctx, bc, "_runBefore");
    JSValue argv[2] = { JS_NewString(g_ctx, target), JS_NewString(g_ctx, input) };
    JSValue res = JS_Call(g_ctx, fn, bc, 2, argv);
    int rc = -3;
    if (!JS_IsException(res) && JS_IsString(res)) {
        const char *str = JS_ToCString(g_ctx, res);
        if (str) {
            snprintf(out_buf, out_cap, "%s", str);
            JS_FreeCString(g_ctx, str);
            rc = 0;
        }
    }
    JS_FreeValue(g_ctx, res);
    JS_FreeValue(g_ctx, argv[0]);
    JS_FreeValue(g_ctx, argv[1]);
    JS_FreeValue(g_ctx, fn);
    JS_FreeValue(g_ctx, bc);
    JS_FreeValue(g_ctx, global);
    pthread_mutex_unlock(&g_lock);
    return rc;
}

int bc_host_run_command(const char *name, const char *args_json, char *out_buf, size_t out_cap) {
    if (!out_buf || !out_cap) return -1;
    out_buf[0] = '\0';
    if (!name || !name[0]) return -1;

    pthread_mutex_lock(&g_lock);
    if (!g_ctx) { pthread_mutex_unlock(&g_lock); return -2; }

    JSValue global = JS_GetGlobalObject(g_ctx);
    JSValue bc = JS_GetPropertyStr(g_ctx, global, "bc");
    JSValue cmds = JS_GetPropertyStr(g_ctx, bc, "commands");
    JSValue run = JS_GetPropertyStr(g_ctx, cmds, "run");
    JSValue parsed = JS_ParseJSON(g_ctx, args_json ? args_json : "{}", strlen(args_json ? args_json : "{}"), "<cmd-args>");
    if (JS_IsException(parsed)) {
        JS_FreeValue(g_ctx, parsed);
        parsed = JS_NewObject(g_ctx);
    }
    JSValue argv[2] = { JS_NewString(g_ctx, name), parsed };
    JSValue res = JS_Call(g_ctx, run, cmds, 2, argv);
    int rc = -3;
    if (!JS_IsException(res) && !JS_IsNull(res) && !JS_IsUndefined(res)) {
        const char *str = JS_ToCString(g_ctx, res);
        if (str) {
            snprintf(out_buf, out_cap, "%s", str);
            JS_FreeCString(g_ctx, str);
            rc = 0;
        }
    } else if (JS_IsException(res)) {
        JSValue exc = JS_GetException(g_ctx);
        const char *emsg = JS_ToCString(g_ctx, exc);
        if (emsg) {
            push_log("E", name, emsg);
            JS_FreeCString(g_ctx, emsg);
        }
        JS_FreeValue(g_ctx, exc);
    }
    JS_FreeValue(g_ctx, res);
    JS_FreeValue(g_ctx, argv[0]);
    JS_FreeValue(g_ctx, argv[1]);
    JS_FreeValue(g_ctx, run);
    JS_FreeValue(g_ctx, cmds);
    JS_FreeValue(g_ctx, bc);
    JS_FreeValue(g_ctx, global);
    pthread_mutex_unlock(&g_lock);
    return rc;
}

size_t bc_host_dump_logs(char *out_buf, size_t out_cap) {
    if (!out_buf || !out_cap) return 0;
    pthread_mutex_lock(&g_lock);
    size_t pos = 0;
    int start = (g_log_head - g_log_count + BC_LOG_RING_CAP) % BC_LOG_RING_CAP;
    for (int i = 0; i < g_log_count && pos + 2 < out_cap; i++) {
        int idx = (start + i) % BC_LOG_RING_CAP;
        int n = snprintf(out_buf + pos, out_cap - pos, "%s\n", g_logs[idx]);
        if (n <= 0 || (size_t)n >= out_cap - pos) break;
        pos += (size_t)n;
    }
    out_buf[pos] = '\0';
    pthread_mutex_unlock(&g_lock);
    return pos;
}

void bc_host_stats(int *out_loaded, int *out_failed) {
    pthread_mutex_lock(&g_lock);
    if (out_loaded) *out_loaded = g_loaded_plugins;
    if (out_failed) *out_failed = g_failed_plugins;
    pthread_mutex_unlock(&g_lock);
}

void bc_host_shutdown(void) {
    pthread_mutex_lock(&g_lock);
    if (g_ctx) {
        JS_FreeContext(g_ctx);
        g_ctx = NULL;
    }
    if (g_rt) {
        JS_FreeRuntime(g_rt);
        g_rt = NULL;
    }
    pthread_mutex_unlock(&g_lock);
}
