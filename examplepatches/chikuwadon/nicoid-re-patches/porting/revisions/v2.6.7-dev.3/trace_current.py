"""Trace the same current cumulative source plan and retained historical source.

The private canonical build verifies this signature projection against its
actual full public-parent app ABI and real compiled D8 donor. Here the source
compiler sees those exact required signatures without fetching/disassembling
an entire public MPP (or using any private compiled candidate). Historical
replaced source is still extracted once, separately under its original flags.
"""
import hashlib
import os
from pathlib import Path
import sys
from reproduce import ROOT, REV, HERE, need, run, source_files, module
import trace_abi

ANDROID_SHA = 'cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32'


def main(work, android, previous, cache, javac):
    work.mkdir(parents=True, exist_ok=False)
    with android.open('rb') as stream:
        need(hashlib.file_digest(stream, 'sha256').hexdigest() == ANDROID_SHA,
             'unverified Android trace dependency')

    # Retain the previous release's source verifier and compatibility tool.
    run(sys.executable, '-B', REV/'v2.6.6-dev.3/trace_current.py',
        work/'previous-tools', android, previous, cache, javac)

    # All current production inputs are the actual canonical one-pass source
    # inventory, not a parallel hard-coded version-selection list.
    files = source_files()
    supplements = source_files('compile-only')
    need(bool(files), 'missing current production Java')
    # dev.2 replaces this historical class, so don't compile the two class
    # definitions in the same javac invocation. Keep both paths extractable.
    historical = REV/'v2.6.7-dev.1/comment/java/e/e/a/CommentMotionRules.java'
    need(historical.is_file() and historical not in files, 'historical source ownership drift')

    abi_dir = work/'abi'
    trace_abi.stage(abi_dir)
    abi = work/'compiler-only.jar'
    run(sys.executable, '-B', trace_abi.BASE/'compile_abi.py',
        ROOT/'porting/tools/helper_compile_stubs.py', abi_dir, abi)

    def compile_to(folder, paths, classpath):
        folder.mkdir()
        run(javac, '-source', '8', '-target', '8', '-g:none', '-encoding', 'UTF-8',
            '-proc:none', '-cp', os.pathsep.join(map(str, classpath)),
            '-d', folder, *paths)

    cp = [abi, android]
    if supplements:
        out = work/'compile-supplemental'
        compile_to(out, supplements, cp)
        cp.insert(0, out)
    compile_to(work/'compiled', files, cp)
    # Historical CommentMotionRules referenced no application stub classes,
    # but the full parent ABI on its original classpath is represented by the
    # independently checked projection. A host compiler can prove class parity.
    compile_to(work/'historical', [historical], cp)
    # Build-only resource editing is real Java too. Use the canonical editor's
    # own verified public dependency acquisition, never a convenient substitute.
    tls = HERE/'tls'
    if tls.exists():
        editor = tls/'ResourceTool.java'
        change = tls/'change.py'
        need(tls.resolve()==tls and editor.is_file() and editor.resolve()==editor
             and change.is_file() and change.resolve()==change, 'missing resource editor source')
        tool = module('codeql_resource_editor', change)
        jar = tool.ensure_jar(cache)
        out = work/'resource-tool'
        out.mkdir()
        run(javac, '-source', '17', '-target', '17', '-proc:none',
            '-cp', jar, '-d', out, editor)

    print(f'Traced {len(files)} current, {len(supplements)} compiler-only, 1 historical Java source(s)')


if __name__ == '__main__':
    main(*map(Path, sys.argv[1:]))
