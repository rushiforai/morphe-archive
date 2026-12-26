#ifndef BC_QJS_HOST_H
#define BC_QJS_HOST_H

#include <stddef.h>

#ifdef __cplusplus
extern "C" {
#endif

#define BC_PHOENIX_VERSION "0.1.0-lab"
#define BC_LOG_RING_CAP    128
#define BC_LOG_LINE_MAX    256

/* Initializes the QuickJS-NG runtime and bc.* plugin API. Returns 0 on success. */
int bc_host_init(const char *files_dir, const char *app_version, const char *abi, int sdk_int);

/* Evaluates a plugin JS source string with per-plugin error isolation. Returns 0 on success. */
int bc_host_eval_plugin(const char *plugin_id, const char *source, char *err_buf, size_t err_cap);

/* Dispatches an event name + JSON payload to all registered bc.on(event, fn) listeners. */
int bc_host_dispatch_event(const char *event_name, const char *json_payload);

/* Invokes registered bc.hook(target, { before }) transformers on text/JSON. Returns 0 if transformed. */
int bc_host_run_hook_before(const char *target, const char *input, char *out_buf, size_t out_cap);

/* Runs a registered bc.commands.register(name, fn) command with JSON args. Returns 0 on success. */
int bc_host_run_command(const char *name, const char *args_json, char *out_buf, size_t out_cap);

/* Copies recent secret-redacted log lines into out_buf. Returns bytes written. */
size_t bc_host_dump_logs(char *out_buf, size_t out_cap);

/* Returns count of loaded plugins and failed plugin evaluations. */
void bc_host_stats(int *out_loaded, int *out_failed);

/* Shuts down the QuickJS-NG runtime cleanly. */
void bc_host_shutdown(void);

#ifdef __cplusplus
}
#endif

#endif /* BC_QJS_HOST_H */
