#include "qjs_host.h"

#include <assert.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

int main(void) {
    const char *dir = "/tmp/bc_phoenix_host_test";
    assert(bc_host_init(dir, "359.20", "x86_64-host", 35) == 0);

    char err[256];
    /* 1. Valid plugin with storage + event + hook + command */
    const char *ok_plugin =
        "bc.storage.set('greeting', 'hi-phoenix');"
        "bc.log('I', 'smoke', 'token=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U');"
        "bc.on('message', function(m){ bc.storage.set('lastMsg', m && m.text || ''); });"
        "bc.hook('message.send', { before: function(s){ return s.replace(/\\?utm_source=\\S+/g, ''); } });"
        "bc.commands.register('ping', function(){ return 'pong'; });";
    assert(bc_host_eval_plugin("smoke-ok", ok_plugin, err, sizeof(err)) == 0);

    /* 2. Throwing plugin must NOT crash host */
    assert(bc_host_eval_plugin("smoke-throw", "throw new Error('boom');", err, sizeof(err)) != 0);
    assert(strstr(err, "boom") != NULL);

    /* 3. Event dispatch works after throwing plugin */
    assert(bc_host_dispatch_event("message", "{\"text\":\"hello\"}") == 1);

    /* 4. Hook before transforms outgoing text */
    char out[256];
    assert(bc_host_run_hook_before("message.send", "https://example.com?utm_source=test", out, sizeof(out)) == 0);
    assert(strcmp(out, "https://example.com") == 0);

    /* 4b. Command execution works */
    assert(bc_host_run_command("ping", "{}", out, sizeof(out)) == 0);
    assert(strcmp(out, "pong") == 0);

    /* 5. Log redaction scrubs JWT-like token */
    char logs[4096];
    bc_host_dump_logs(logs, sizeof(logs));
    assert(strstr(logs, "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9") == NULL);
    assert(strstr(logs, "[redacted]") != NULL);

    int loaded = 0, failed = 0;
    bc_host_stats(&loaded, &failed);
    assert(loaded == 1);
    assert(failed == 1);

    bc_host_shutdown();
    printf("bc_phoenix_tests: ALL PASSED (loaded=%d, failed=%d)\n", loaded, failed);
    return 0;
}
