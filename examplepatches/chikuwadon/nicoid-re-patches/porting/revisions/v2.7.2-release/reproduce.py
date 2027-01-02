"""Stable version-only promotion directly from verified public v2.7.1."""
from pathlib import Path
import importlib.util,sys
HERE=Path(__file__).resolve().parent
DEV=HERE.parent/'v2.7.2-dev.1'
def load(name,path):
    spec=importlib.util.spec_from_file_location(name,path)
    obj=importlib.util.module_from_spec(spec);spec.loader.exec_module(obj);return obj
def build(parent,cache,out):
    load('tools267',HERE.parent/'v2.6.7-dev.1/reproduce.py').ensure(cache,full=False)
    load('backup272',DEV/'reproduce.py').build(parent,cache,out,version='2.7.2',
        expected="b617940948c72e23ea14cc536ff1400ea914a8967e928397958d550eac236c90",
        dex_sha="6da30b83b2080df4b95645f2068b7ade81b221b5186211e297f65cb2dfbc84e4",version_patch=HERE/'patches/PatchVersion237.patch')
if __name__=='__main__':build(*map(Path,sys.argv[1:]))
