"""Run exact current production source fixtures and actual donor route gates once per reconstruction."""
from pathlib import Path
import sys,subprocess
HERE=Path(__file__).resolve().parent
work,cache=map(Path,sys.argv[1:]);ecj=cache/'deps/ecj.jar';src=HERE/'java/e/e/a'
prior=HERE.parent/'v2.6.5-dev.16/java/e/e/a'
def run(*args):subprocess.run([str(x) for x in args],check=True)
run(sys.executable,'-B',HERE/'tests/test_cache_ticket.py',ecj,src/'CacheResult265.java',src/'ResultMotion265.java',prior/'MenuOutcome265.java')
run(sys.executable,'-B',HERE/'tests/test_existing_results.py',ecj,src/'ResultMotion265.java')
run(sys.executable,'-B',HERE/'tests/quality_label.py',work/'compiled',ecj)
run(sys.executable,'-B',HERE/'tests/quality_paths.py',work/'helper-donor',work/'tls-donor')

run(sys.executable,'-B',HERE/'tests/cache_null_range.py',work/'helper-donor')
