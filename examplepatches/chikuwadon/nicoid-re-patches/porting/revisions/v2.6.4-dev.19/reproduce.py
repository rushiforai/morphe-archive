"""Reproduce private dev.19 from fixed dev.18 without publishing."""
import importlib.util, os, sys, tempfile
from pathlib import Path
from types import SimpleNamespace
HERE=Path(__file__).resolve().parent
BASE=HERE.parent/'v2.6.4-dev.10'
PREVIOUS=HERE.parent/'v2.6.4-dev.18'
VERSION='2.6.4-dev.19'
PARENT='dbad3b7f135ae666c597022e312b0b7141863d66ebf0482e6e3c719bc23cf342'
def pack(here,cache,source,source_sha,output,*,parent=None,parent_sha=None,output_sha=None):
    import subprocess
    folder=here/'compression'
    # Import the pinned extension only from a new private temporary directory.
    # -I excludes ambient PYTHONPATH and the caller's user site packages.
    with tempfile.TemporaryDirectory(dir=output.parent) as t:
        subprocess.run([sys.executable,'-I','-B',str(folder/'prepare_compressor.py'),
                        '--cache',str(cache/'compressor'), '--extract',t],check=True)
        launcher="import sys,runpy;sys.path.insert(0,sys.argv.pop(1));runpy.run_path(sys.argv.pop(1),run_name='__main__')"
        if (parent is not None and parent_sha is not None and output_sha is not None
                and os.environ.get('NICOID_REFERENCE_COMPRESSION') != '1'):
            subprocess.run([sys.executable,'-I','-B','-c',launcher,t,str(folder/'test_repack_cached.py')],check=True)
            subprocess.run([sys.executable,'-I','-B','-c',launcher,t,str(folder/'repack_cached.py'),
                            str(source),str(output),str(parent),'--expected-source-sha',source_sha,
                            '--expected-parent-sha',parent_sha,'--expected-output-sha',output_sha],check=True)
        else:
            subprocess.run([sys.executable,'-I','-B','-c',launcher,t,str(folder/'repack_zopfli.py'),
                            str(source),str(output),'--expected-source-sha',source_sha],check=True)
def engine():
    spec=importlib.util.spec_from_file_location('candidate319',BASE/'reproduce.py')
    build=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(BASE))
    try:spec.loader.exec_module(build)
    finally:sys.path.pop(0)
    build.need(build.VERSION=='2.6.4-dev.10','wrong shared engine')
    build.prev=SimpleNamespace(VERSION='2.6.4-dev.18',prev=build.prev.prev)
    build.HERE=HERE;build.VERSION=VERSION;build.PARENT=PARENT
    def registry(src,material,additions,*unused):
        build.need(not additions and material==src.read(build.M),'unexpected registry mutation')
        return {}
    build.build_registry=registry
    # The only application change is the displayed patch version. The shared
    # engine verifies both the input and the exactly one replaced literal.
    build.overlay_plan=lambda: []
    original_assemble=build.assemble
    def staged(base,cache,tmp,out):
        original=tmp/'pre-compression.mpp'
        original_assemble(base,cache,tmp,original)
        pin=(HERE/'uncompressed-source.sha256').read_text().split()[0]
        build.need(build.sha(original)==pin,'unreviewed version-only intermediate')
        pack(HERE,cache,original,pin,out)
    build.assemble=staged
    def parent(cache):
        cache.mkdir(parents=True,exist_ok=True)
        path=cache/'verified-2.6.4-dev.18.mpp'
        if not path.is_file() or build.sha(path)!=PARENT:
            with tempfile.TemporaryDirectory(dir=cache) as tmp:
                out=Path(tmp)/'parent.mpp'
                build.run(sys.executable,'-B',PREVIOUS/'reproduce.py','--cache',cache,'--output',out)
                build.need(build.sha(out)==PARENT,'wrong parent digest')
                os.replace(out,path)
        return path
    build.verified_parent=parent
    return build
if __name__=='__main__':engine().main()
