"""Reproduce the exact device-approved private MPP from the immediate public parent."""
from pathlib import Path
import importlib.util,sys
ROOT=Path(__file__).resolve().parents[3]
REV=ROOT/'porting/revisions'
def load(name,path):
    spec=importlib.util.spec_from_file_location(name,path)
    obj=importlib.util.module_from_spec(spec);spec.loader.exec_module(obj);return obj
def main(parent,cache,out):
    prior=load('tools267',REV/'v2.6.7-dev.1/reproduce.py')
    prior.ensure(cache,full=False)
    load('backup272',REV/'v2.7.2-dev.1/reproduce.py').build(parent,cache,out)
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
