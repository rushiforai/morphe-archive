"""Reproduce private dev.15 from fixed dev.14 without publishing."""
import importlib.util, os, sys, tempfile
from pathlib import Path
from types import SimpleNamespace
HERE=Path(__file__).resolve().parent
BASE=HERE.parent/'v2.6.4-dev.10'
PREVIOUS=HERE.parent/'v2.6.4-dev.14'
VERSION='2.6.4-dev.15'
PARENT='8e9213f5b40a15ec24f7309e529d6acbc5f021f86692cec5d0f283b7ba7363aa'
def engine():
    spec=importlib.util.spec_from_file_location('candidate315',BASE/'reproduce.py')
    build=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(BASE))
    try:spec.loader.exec_module(build)
    finally:sys.path.pop(0)
    build.need(build.VERSION=='2.6.4-dev.10','wrong shared engine')
    build.prev=SimpleNamespace(VERSION='2.6.4-dev.14',prev=build.prev.prev)
    build.HERE=HERE;build.VERSION=VERSION;build.PARENT=PARENT
    spec=importlib.util.spec_from_file_location('registry315',HERE/'registry315.py')
    registry=importlib.util.module_from_spec(spec);spec.loader.exec_module(registry)
    build.build_registry=registry.build_registry
    build.LANES=('repair',)
    build.DIRS={(build.H,'replace'):('deltas','.json')}
    old_plan=build.overlay_plan
    def overlay_plan():
        plan=old_plan()
        build.need(len(plan)==1 and plan[0]['type']=='Le/e/a/PlaybackRequest217;','unreviewed repair scope')
        return plan
    build.overlay_plan=overlay_plan
    def parent(cache):
        cache.mkdir(parents=True,exist_ok=True)
        path=cache/'verified-2.6.4-dev.14.mpp'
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
