"""Reproduce private dev.18 from fixed dev.17 without publishing."""
import importlib.util, os, sys, tempfile
from pathlib import Path
from types import SimpleNamespace
HERE=Path(__file__).resolve().parent
BASE=HERE.parent/'v2.6.4-dev.10'
PREVIOUS=HERE.parent/'v2.6.4-dev.17'
VERSION='2.6.4-dev.18'
PARENT='1cdfc8d46ccbd6f10668bb1eb595ebd29a995f66a07682419015dc6595a4a8ba'
def engine():
    spec=importlib.util.spec_from_file_location('candidate318',BASE/'reproduce.py')
    build=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(BASE))
    try:spec.loader.exec_module(build)
    finally:sys.path.pop(0)
    build.need(build.VERSION=='2.6.4-dev.10','wrong shared engine')
    build.prev=SimpleNamespace(VERSION='2.6.4-dev.17',prev=build.prev.prev)
    build.HERE=HERE;build.VERSION=VERSION;build.PARENT=PARENT
    def registry(src,material,additions,*unused):
        build.need(not additions and material==src.read(build.M),'unexpected registry mutation')
        return {}
    build.build_registry=registry
    build.LANES=('core',)
    build.DIRS={(build.H,'replace'):('deltas','.json')}
    old_plan=build.overlay_plan
    def overlay_plan():
        plan=old_plan()
        build.need(len(plan)==2 and {entry['type'] for entry in plan}=={'Le/e/a/PageCache;','Le/e/a/PredictiveBack264;'},'unreviewed method scope')
        return plan
    build.overlay_plan=overlay_plan
    def parent(cache):
        cache.mkdir(parents=True,exist_ok=True)
        path=cache/'verified-2.6.4-dev.17.mpp'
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
