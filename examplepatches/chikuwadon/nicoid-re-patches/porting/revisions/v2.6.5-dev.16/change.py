"""Copy the exact activated owners before changing only reviewed methods."""
from pathlib import Path
import shutil,importlib.util,json,re
HERE=Path(__file__).resolve().parent
def apply(old,working):
    name='e/e/a/PatchVersion237.smali';src=old['helper']/name;dst=working['helper']/name
    s=src.read_text();a='    const-string v0, "2.6.5-dev.15"'
    if s.count(a)!=1:raise ValueError('unexpected version method')
    dst.parent.mkdir(parents=True,exist_ok=True);dst.write_text(s.replace(a,a.replace('dev.15','dev.16')))
    # Freeze the explicitly reviewed source owner inventory. Lanes are applied
    # in order, and overlapping owners must have disjoint method/field deltas.
    # Every copy and transform is limited to its declared active extension.
    config=json.loads((HERE/'transforms.json').read_text())
    seen={}
    def snapshot(text):
        methods={}
        pattern=r"(?m)^\.method ([^\n]+)\n[\s\S]*?^\.end method$"
        def strip(m):
            sig=m.group(1).split()[-1]
            if sig in methods:raise ValueError('duplicate method signature '+sig)
            methods[sig]=m.group(0);return ''
        rest=re.sub(pattern,strip,text)
        return {**methods,'<class declarations>':rest}
    for lane in config:
        mod=lane['module'];path=HERE/(mod+'.py')
        spec=importlib.util.spec_from_file_location(mod,path);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
        parts=lane['owners']
        if set(m.OWNED)!=set(parts):raise ValueError('unexpected '+mod+' owner inventory')
        area=working['helper'].parent/(mod+'-owners');area.mkdir()
        before={};files={};rels={}
        layout=lane.get('layout','flat')
        if layout not in ('flat','tree'):raise ValueError('unknown transform layout '+mod)
        for owner,part in parts.items():
            if part not in ('helper','tls','native'):raise ValueError('unexpected owner partition '+owner)
            rel=(owner if '/' in owner else 'e/e/a/'+owner)+'.smali';rels[owner]=rel
            staged=working[part]/rel;source=staged if staged.exists() else old[part]/rel
            if not source.is_file():raise ValueError('missing actual owner '+owner)
            file=area/(rel if layout=='tree' else Path(rel).name)
            if file in files.values():raise ValueError('ambiguous transform owner path '+owner)
            files[owner]=file;file.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(source,file);before[owner]=file.read_text()
        getattr(m,lane['entrypoint'])(area)
        if set(area.rglob('*.smali'))!=set(files.values()):raise ValueError('unexpected emitted owner '+mod)
        for owner,part in parts.items():
            file=files[owner];after=file.read_text()
            if before[owner]==after:raise ValueError('declared owner not changed '+owner)
            a,b=map(snapshot,(before[owner],after));delta={k for k in set(a)|set(b) if a.get(k)!=b.get(k)}
            # Existing stock fields and class declarations must be unchanged, as the original
            # patcher's delta reader replaces the complete field table for those owners.
            if part=='native' and '<class declarations>' in delta:
                raise ValueError('unreviewed stock class declaration/field change '+owner)
            prior=seen.setdefault(rels[owner],set())
            if prior & delta:raise ValueError('same method declared by two lanes '+owner+':'+str(sorted(prior & delta)))
            prior.update(delta)
            dst=working[part]/rels[owner];dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(file,dst)
