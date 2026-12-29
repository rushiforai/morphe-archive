"""Compile cumulative Java sources, separately for each real production ABI.
Inputs and QA classpath are verified once. Never reuse project classfiles.
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import importlib.util
import json
import os
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[2]
REV = ROOT / 'porting/revisions'
BASE = REV / 'v2.6.5-dev.12'
# These are inherited source inputs, not candidate/version routing.
ANCESTORS = tuple(REV / f'v2.6.5-dev.{n}' for n in range(13, 20))

def load(name, path):
    spec = importlib.util.spec_from_file_location(name, path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod

def java_sources(owner):
    expected = json.loads((owner/'candidate.json').read_text())['families']
    actual = sorted((owner/'java/e/e/a').glob('*.java'))
    if not actual or [f.stem for f in actual] != sorted(expected):
        raise ValueError(f'{owner.name}: production Java differs from contract')
    return actual

def qa_sources(owners):
    result = []
    names = set()
    for owner in owners:
        files = sorted((owner/'qa').glob('*.java'))
        if not files:
            raise ValueError(f'{owner.name}: missing QA input')
        for f in files:
            if f.name in names:
                raise ValueError(f'{f.name}: duplicate QA class, compile as separate batch')
            result.append(f)
            names.add(f.name)
    return result

def main(work, android, tools, javac, current):
    base = load('base_trace', ROOT/'.github/scripts/trace-dev265.py')
    # All release/tool QA groups below have the same actual classpath and
    # compiler flags. Compile them in the base's independently verified batch,
    # never project precompiled outputs on their classpath.
    sources = qa_sources(ANCESTORS)
    sources.append(REV/'v2.6.5-release/ReleaseParity265.java')
    base.trace(work, android, tools, [str(javac)], extra_qa_sources=sources)
    stage_seed = load('abi_seed', BASE/'codeql_seed.py').stage

    def compile_app(owner):
        folder = work / owner.name
        out = folder/'classes'
        out.mkdir(parents=True)
        stage_seed(owner/'codeql-abi.json', folder/'abi')
        abi = folder/'compiler-only.jar'
        # Legacy emitter temporarily owns sys.argv. Run in isolation so two
        # app ABIs cannot contaminate each other's process-wide compiler inputs.
        subprocess.run([sys.executable, '-B', BASE/'compile_abi.py', ROOT/'porting/tools/helper_compile_stubs.py',
                        folder/'abi', abi], check=True)
        cp = os.pathsep.join(map(str, (abi, android, work/'media3-common.jar')))
        subprocess.run([javac,'-source','8','-target','8','-proc:none','-encoding','UTF-8',
                        '-cp',cp,'-d',out,*java_sources(owner)],check=True)

    with ThreadPoolExecutor(max_workers=2) as pool:
        list(pool.map(compile_app, ANCESTORS))
    if current.parent != REV or current.is_symlink() or not current.is_dir():
        raise ValueError('invalid trace owner')
    script = current/'trace_current.py'
    if not script.is_file() or script.is_symlink():
        raise ValueError('missing current trace')
    subprocess.run([sys.executable,'-B',script,work/'current',android,work,tools,javac],check=True)
    print(f'Traced {len(ANCESTORS)} historical app source sets and {len(sources)} QA sources; current={current.name}')

if __name__ == '__main__':
    p = argparse.ArgumentParser()
    for name in ('work','android','tools','javac','current'):
        p.add_argument(name, type=Path)
    a = p.parse_args()
    main(a.work.resolve(),a.android.resolve(),a.tools.resolve(),a.javac.resolve(),a.current)
