"""Direct public-source build for the reviewed 2.7.1 stable promotion."""
import json,sys,tempfile
from pathlib import Path
from zipfile import ZipFile

HERE=Path(__file__).resolve().parent
DEV=HERE.parent/'v2.7.1-dev.10'
sys.path.insert(0,str(DEV))
# Load the exact reviewed inputs, leaving all historical source and locks unchanged.
import importlib.util
spec=importlib.util.spec_from_file_location('accepted2710',DEV/'reproduce.py')
approved=importlib.util.module_from_spec(spec);spec.loader.exec_module(approved)
need,sha,run=approved.need,approved.sha,approved.run
TYPE='Le/e/a/PatchVersion237;'
VERSION='2.7.1'
ACCEPTED='54b9ed80c8751812c018c572318fb6bc20b5d525b7891b46e9bdb51bb256d038'

def validate(owners,members):
    old=json.loads((DEV/'candidate.json').read_text())
    need(old['mpp']==ACCEPTED and members==old['members'],'reviewed dev contract changed')
    for key,pins in owners.items():
        want=old['owners'][key]
        need(pins.keys()==want.keys(),'promotion owner set changed')
        for owner,row in pins.items():
            if key=='helper' and owner==TYPE:
                need(row['before']==want[owner]['before'] and row['after']!=want[owner]['after'],'version owner mismatch')
            else:need(row==want[owner],'nonversion owner changed: '+owner)
    need(owners.keys()==old['owners'].keys(),'promotion owner partitions drift')

def build(parent,cache,out,*,source_ownership=None):
    lock=json.loads((HERE/'candidate.json').read_text())
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe output')
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        area=Path(d);raw=area/'source.raw.mpp'
        approved.base4.VERSION=VERSION
        owners,members=approved.raw(parent,cache,area,raw,source_ownership=source_ownership)
        validate(owners,members)
        need(lock['owners']==owners and lock['members']==members and sha(raw)==lock['raw'],'stable source drift')
        pack=approved.module('stable_pack271',approved.REV/'v2.6.4-dev.19/reproduce.py')
        pack.pack(approved.REV/'v2.6.4-dev.19',cache,raw,lock['raw'],out,
                  parent=parent,parent_sha=approved.BASE,output_sha=lock['mpp'])
        approved.verify_members(parent,out,members)
        with ZipFile(raw) as a,ZipFile(out) as b:
            need(a.namelist()==b.namelist() and all(a.read(n)==b.read(n) for n in a.namelist()),'stable compression drift')
        need(sha(out)==lock['mpp'] and out.stat().st_size==lock['bytes'],'stable package drift')
        print('PASS stable source reproduction',lock['mpp'],lock['bytes'])
