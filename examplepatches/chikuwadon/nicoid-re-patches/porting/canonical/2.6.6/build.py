"""Merge the two reviewed deltas and stable literal in one source pass (no private parent)."""
from pathlib import Path
import json
import sys
import tempfile
from staged_entries import compose_raw
ROOT=Path(__file__).resolve().parents[3]
REV=ROOT/'porting/revisions'
owner=(Path(__file__).resolve().parent/'source-owner.txt').read_text().strip()
sys.path.insert(0,str(REV/('v'+owner)))
import reproduce as delta

def main(base,cache,out):
    contract=json.loads((ROOT/'porting/current-build.json').read_text())
    version=contract['version']
    delta.need(contract['source_owner']==delta.VERSION,'source/trace owner differs from the recipe')
    stable=REV/('v'+version+'-release')
    expected=(stable/'stable.sha256').read_text().split()[0]
    delta.need(expected==contract['sha256'],'release contract mismatch')
    # raw() composes the reviewed v2.6.6 cache fix and Cast fix. Apply the
    # final display literal at the original donor stage (not a second DEX overlay).
    delta.prior.VERSION=version
    with tempfile.TemporaryDirectory(dir=out.parent) as tmp:
        work=Path(tmp); raw=work/'integrated.mpp'
        compose_raw(delta,cache,base,work,raw)
        rawpin=(stable/'raw.sha256').read_text().split()[0]
        delta.need(delta.sha(raw)==rawpin,'raw source output differs from historical promotion')
        pack=REV/'v2.6.4-dev.19'
        delta.module('package',pack/'reproduce.py').pack(pack,cache,raw,rawpin,out,
            parent=base,parent_sha=contract['public_parent']['sha256'],output_sha=expected)
if __name__=='__main__': main(*map(Path,sys.argv[1:]))
