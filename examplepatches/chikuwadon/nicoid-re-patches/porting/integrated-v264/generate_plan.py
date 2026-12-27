"""Regenerate source-only deltas from a local SHA-verified reference; never publish input MPPs."""
import argparse
from concurrent.futures import ThreadPoolExecutor
import difflib
import io
import json
import os
from pathlib import Path
import tempfile
from zipfile import ZipFile

from reproduce import BASE, HERE, REV, check, java, old, sha, need
from scope import reviewed_types


def payload(archive, name):
    if '!' in name:
        outer, inner = name.split('!')
        with ZipFile(io.BytesIO(archive.read(outer))) as nested:
            return nested.read(inner)
    return archive.read(name)


def generate(base_path, target_path, cache, output):
    check(base_path.read_bytes(),BASE,'official source')
    check(target_path.read_bytes(),(REV/'v2.6.4-dev.19/candidate.sha256').read_text().split()[0],'independent reference')
    need(not output.exists(),'fresh output directory required')
    pins = json.loads((REV/'v2.6.3-dev.4/inputs.json').read_text())
    pins = {k:v for k,v in pins.items() if k.startswith('new/')}
    with ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(old.fetch,[(cache/k,v) for k,v in pins.items()]))
    cp = os.pathsep.join(str(cache/k) for k in pins)
    output.mkdir()
    plan = {}
    with tempfile.TemporaryDirectory() as temp, ZipFile(base_path) as base, ZipFile(target_path) as final:
        for n,(name,types) in enumerate(sorted(reviewed_types().items())):
            work = Path(temp)/str(n)
            work.mkdir()
            before,after = payload(base,name),payload(final,name)
            api = '26' if name=='classes.dex' else '28'
            for label,data,selected in [('base',before,[t for t,k in types.items() if k=='replace']),
                                        ('final',after,list(types))]:
                path = work/(label+'.dex')
                path.write_bytes(data)
                java(600,'-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a',api,'-j','1',
                     '--classes',','.join(sorted(selected)),path,'-o',work/label)
            rows = []
            for typ,kind in sorted(types.items()):
                path = typ[1:-1]+'.smali'
                new = (work/'final'/path).read_bytes()
                prior = (work/'base'/path).read_bytes() if kind=='replace' else b''
                if new==prior:
                    continue
                a,b = prior.decode().splitlines(keepends=True),new.decode().splitlines(keepends=True)
                edits = [[i,j,b[l:m]] for op,i,j,l,m in difflib.SequenceMatcher(None,a,b,autojunk=False).get_opcodes()
                         if op!='equal']
                f = output/'delta'/str(n)/(typ[1:-1]+'.json')
                f.parent.mkdir(parents=True,exist_ok=True)
                f.write_text(json.dumps(edits,ensure_ascii=True,separators=(',',':'))+'\n')
                rows.append(dict(type=typ,kind=kind,path=str(f.relative_to(output)),sha256=sha(f.read_bytes()),
                                 parent_sha256=sha(prior),definition_sha256=sha(new)))
            plan[name] = dict(parent_sha256=sha(before),result_sha256=sha(after),types=rows)
    (output/'plan.json').write_text(json.dumps(plan,indent=2)+'\n')


if __name__=='__main__':
    p = argparse.ArgumentParser(description=__doc__)
    for name in ('base','reference','cache','output'):
        p.add_argument('--'+name,type=Path,required=True)
    a = p.parse_args()
    generate(a.base,a.reference,a.cache,a.output)
