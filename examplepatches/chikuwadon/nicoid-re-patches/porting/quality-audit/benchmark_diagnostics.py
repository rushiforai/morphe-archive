#!/usr/bin/env python3
"""Local, bounded diagnostic benchmark. Defaults are a smoke test; matrix is opt-in."""
import argparse
import hashlib
import json
from pathlib import Path
import platform
import statistics
import subprocess
import sys
import tempfile
import time


def fixture(path, size, kind):
    with path.open('wb') as stream:
        remaining = size
        if kind == 'giant':
            stream.write(b'warning ')
            remaining -= 8
        i = 0
        while remaining:
            if kind == 'giant':
                blob = b'x' * min(65536, remaining)
            else:
                message = 'repeat' if kind == 'repeat' else f'message-{i}'
                head = f'12-12 01:00:00.001 21 35 W Test: warning {message} '.encode()
                blob = (head + b'x' * (2047-len(head)) + b'\n')[:remaining]
            stream.write(blob)
            remaining -= len(blob)
            i += 1


def worker(path, source, mode):
    import resource
    import tracemalloc
    sys.path.insert(0, str(source))
    trace = mode.endswith("trace")
    from compact_log import summarize
    from diagnostic_cache import DiagnosticCache
    def timed(fn):
        start = time.perf_counter_ns()
        result = fn()
        return result, (time.perf_counter_ns()-start)/1e6
    metric_mode = mode.startswith('metrics')
    if metric_mode:
        from device_metrics import patch_metrics
    if trace:
        tracemalloc.start()
    if metric_mode:
        report, ms = timed(lambda: patch_metrics([path], diagnostics=False))
    else:
        report, ms = timed(lambda: summarize(path))
    peak = tracemalloc.get_traced_memory()[1] if trace else None
    if trace:
        tracemalloc.stop()
    rss = resource.getrusage(resource.RUSAGE_SELF).ru_maxrss
    if metric_mode:
        with path.open('rb') as stream:
            sha=hashlib.file_digest(stream,'sha256').hexdigest()
        return dict(sha256=sha, output_bytes=len(json.dumps(report).encode()),
                    metrics_sha256=hashlib.sha256(json.dumps(report['metrics'],sort_keys=True).encode()).hexdigest(),
                    python_bytes=peak,time_ms=ms,rss_bytes=rss if sys.platform=='darwin' else rss*1024)
    cache = DiagnosticCache()
    (a, hit1), first = timed(lambda: cache.report(path, 'a'*40))
    (b, hit2), repeat = timed(lambda: cache.report(path, 'a'*40))
    if hit1 or not hit2 or a != b or a != report:
        raise ValueError("cache invariant failed")
    return dict(sha256=report['sha256'], lines=report['lines'], matched=report['matched_lines'],
                output_bytes=len(json.dumps(report).encode()), time_ms=ms,
                python_bytes=peak, rss_bytes=rss if sys.platform=='darwin' else rss*1024,
                cache_miss_ms=first, cache_hit_ms=repeat)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--matrix', action='store_true')
    parser.add_argument('--metrics', action='store_true',help='opt-in streaming patch metric runs (1 and 10 MB) instead of diagnostic cases')
    parser.add_argument('--baseline-tools', type=Path, help='trusted, already-reviewed baseline source directory')
    parser.add_argument('--runs', type=int, default=3)
    parser.add_argument('--anonymized-log', type=Path, help='local ONLY, already anonymized; outputs only totals and SHA')
    parser.add_argument('--worker', nargs=3, help=argparse.SUPPRESS)
    args = parser.parse_args()
    if args.worker:
        path, source, trace = args.worker
        print(json.dumps(worker(Path(path), Path(source), trace)))
        return
    if args.runs < 2:
        parser.error('at least two timed samples per arm')
    here = Path(__file__).resolve().parent
    tools = {'candidate': here}
    if args.baseline_tools:
        tools = {'baseline': args.baseline_tools.resolve(), **tools}
    def one(path, name, tracing):
        return json.loads(subprocess.check_output([sys.executable, '-B', __file__, '--worker',
                str(path), str(tools[name]), ('metrics-' if args.metrics else '') + ('trace' if tracing else 'time')]))
    def run_case(path, label):
        with path.open('rb') as stream:
            sha = hashlib.file_digest(stream, 'sha256').hexdigest()
        out = dict(case=label, input_bytes=path.stat().st_size, sha256=sha, trials=args.runs, arms={})
        arms = list(tools)
        for name in arms:
            one(path, name, False)  # untimed warm-up, independent worker processes
        runs = {name: [] for name in arms}
        for i in range(args.runs):
            for name in (arms if i%2==0 else reversed(arms)):
                row = one(path, name, False)
                if row['sha256'] != sha:
                    raise ValueError('input changed')
                runs[name].append(row)
        for name in arms:
            row = one(path, name, True)
            if row['sha256'] != sha:
                raise ValueError('input changed')
            fixed = ('output_bytes','metrics_sha256','python_bytes') if args.metrics else ('output_bytes','lines','matched','python_bytes')
            arm = {k:row[k] for k in fixed}
            for k in (('time_ms','rss_bytes') if args.metrics else ('time_ms','rss_bytes','cache_miss_ms','cache_hit_ms')):
                vals=[x[k] for x in runs[name]]
                arm[k]={'median':statistics.median(vals),'range':[min(vals),max(vals)],'samples':vals}
            out['arms'][name]=arm
        if args.metrics and len({a['metrics_sha256'] for a in out['arms'].values()})!=1:
            raise ValueError('Streaming changed metric results')
        return out
    with tempfile.TemporaryDirectory() as directory:
        path = Path(directory) / 'synthetic.log'
        cases=[]
        if args.metrics:
            markers=b'Source: version="test"\\n(patch=1.25s compile=2.5s\\nPatching succeeded: elapsed=3750ms\\nHeap after patching: max=256MB\\n'
            for size in [1,10]:
                fixture(path, size*1_000_000-len(markers)-1, 'repeat')
                with path.open('ab') as stream:
                    stream.write(b'\\n'+markers)
                cases.append(run_case(path,f'patch-metrics-{size}MB'))
        else:
            for size in ([1,10,100] if args.matrix else [1]):
                for kind in (['repeat','diverse','giant'] if args.matrix else ['repeat']):
                    fixture(path, size*1_000_000, kind)
                    cases.append(run_case(path,f'{kind}-{size}MB'))
            if args.anonymized_log:
                cases.append(run_case(args.anonymized_log,'anonymized-real'))
        print(json.dumps({'python':sys.version, 'platform':platform.platform(), 'clock':'perf_counter_ns',
            'rss':'fresh worker peak through summary/patch metrics; includes interpreter, excludes later cache calls',
            'python_bytes':'single separate tracemalloc observation per arm, excluded from timed samples',
            'sha256_tools':{k:{f:hashlib.sha256((p/f).read_bytes()).hexdigest() for f in
                ('compact_log.py','diagnostic_cache.py','device_metrics.py')} for k,p in tools.items()}, 'cases':cases},indent=2))


if __name__=='__main__':
    main()
