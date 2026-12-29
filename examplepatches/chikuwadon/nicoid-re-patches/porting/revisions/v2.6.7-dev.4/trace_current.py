"""Keep all accepted sources and trace the actual successor resource editor."""
from pathlib import Path
import os
import sys
from reproduce import r, HERE, PREV, need, run
work,android,previous,cache,javac=map(Path,sys.argv[1:])
work.mkdir(parents=True,exist_ok=False)
run(sys.executable,'-B',PREV/'trace_current.py',work/'accepted',android,previous,cache,javac)
editor=HERE/'tls/BroadTlsConfig.java'
change=HERE/'tls/change.py'
need(editor.is_file() and editor.resolve()==editor and change.is_file() and change.resolve()==change,'current TLS editor owner missing')
tool=r.module('codeql_resource_editor2674',change)
jar=tool.ensure_jar(cache)
# The accepted source trace compiled the reused ResourceTool itself. Reuse
# that exact job-local compiler result when tracing its new Java caller.
prior=work/'accepted/resource-tool'
need((prior/'ResourceTool.class').is_file(),'missing reused actual resource editor class')
out=work/'current-resource-tool';out.mkdir()
run(javac,'-source','17','-target','17','-proc:none','-cp',os.pathsep.join((str(prior),str(jar))),'-d',out,editor)
print('PASS additional actual successor TLS resource editor trace',flush=True)
