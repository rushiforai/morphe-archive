from pathlib import Path
from collections import Counter
import argparse,json,re
def classes(directory):
    result={}
    for file in Path(directory).rglob('*.smali'):
        source=file.read_text(errors='surrogateescape')
        kind=source.splitlines()[0].split()[-1]
        assert kind not in result,kind
        supers=re.findall(r'(?m)^\.(?:super|implements) (L[^;]+;)$',source)
        members=set(re.findall(r'(?m)^\.method .* ([^\s]+)$',source))
        members.update(re.findall(r'(?m)^\.field .*? ([^\s:]+:[^\s]+)(?: .*)?$',source))
        result[kind]=(source,supers,members)
    return result
parser = argparse.ArgumentParser()
parser.add_argument("app_smali", type=Path)
parser.add_argument("sdk_smali", type=Path)
parser.add_argument("result", type=Path)
args = parser.parse_args()
old = classes(args.app_smali)
sdk = classes(args.sdk_smali)
def match(owner,member):
    pending=[owner]; seen=set()
    while pending:
        kind=pending.pop()
        if kind in seen or kind not in sdk: continue
        seen.add(kind)
        _, supers, members=sdk[kind]
        if member in members: return True
        if not member.startswith('<init>('): pending.extend(supers)
    return False
def gms(cls):
    return cls.startswith(('Le/d/b/b/','Lcom/google/android/gms/'))
calls=[]
for owner,(source,_,_) in sorted(old.items()):
    if gms(owner): continue
    for instr in re.findall(r'(?m)^\s*(?:(?:invoke|[is][gp]et|check-cast|new-instance|new-array|instance-of|const-class|filled-new-array)[^\n]*)$',source):
        for symbol,member in re.findall(r'(L[^\s,;]+;)->([^\s,]+)',instr):
            if not gms(symbol): continue
            status='linked' if match(symbol,member) else 'member_missing' if symbol in sdk else 'class_missing'
            calls.append({'caller':owner,'target':symbol+'->'+member,'match':status})
        for symbol in re.findall(r'(?:, |}, )\[*(L[^;]+;)$',instr):
            if gms(symbol):
                calls.append({'caller':owner,'target':symbol,'match':'linked' if symbol in sdk else 'class_missing'})
assert calls
summary={'direct_sites':len(calls),'callers':dict(Counter(c['caller'] for c in calls)),
         'old_gms_definitions':sum(gms(x) for x in old),'sdk_definitions':len(sdk),
         'same_name_classes':len(old.keys() & sdk.keys()),'instruction_compatibility':dict(Counter(c['match'] for c in calls)),
         'scope':'Direct application type/method/field instructions only; SDK D8 contains the six official modules, excluding additional transitives, manifest and resources.',
         'calls':calls}
args.result.write_text(json.dumps(summary,indent=2)+'\n')
print({k:v for k,v in summary.items() if k!='calls'})
