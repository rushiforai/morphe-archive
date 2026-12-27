"""Reproduce the non-publishing dev.13 from the exact reviewed dev.12."""
import importlib.util,os,sys,tempfile
from pathlib import Path
from types import SimpleNamespace

HERE=Path(__file__).resolve().parent
BASE=HERE.parent/'v2.6.4-dev.10'
PREVIOUS=HERE.parent/'v2.6.4-dev.12'
VERSION='2.6.4-dev.13'
PARENT='2f3aab138c9d77179c8b984d13762150c5295ade2b9bf876eb2a7a2157fa463b'
def engine():
    spec=importlib.util.spec_from_file_location('candidate312',BASE/'reproduce.py')
    build=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(BASE))
    try:spec.loader.exec_module(build)
    finally:sys.path.pop(0)
    build.need(build.VERSION=='2.6.4-dev.10','wrong shared engine')
    build.prev=SimpleNamespace(VERSION='2.6.4-dev.12',prev=build.prev.prev)
    build.HERE=HERE;build.VERSION=VERSION;build.PARENT=PARENT
    build.LANES=('identity',)
    build.DIRS={(build.H,'replace'):('deltas','.json')}
    def parent(cache):
        cache.mkdir(parents=True,exist_ok=True)
        path=cache/'verified-2.6.4-dev.12.mpp'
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
