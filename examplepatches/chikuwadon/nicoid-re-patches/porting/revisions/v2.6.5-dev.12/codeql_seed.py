"""Signature-only ABI seed for CodeQL's independent javac trace of dev.12.
The canonical ECJ/D8 path always compiles against all actual parent definitions.
This seed is re-derived from that same post-hook ABI and actual compiled donor
on every canonical build; no MPP, DEX, classfile or implementation is committed.
"""
from collections import defaultdict
import json,re,sys
from pathlib import Path
HERE=Path(__file__).resolve().parent
SEED=HERE/'codeql-abi.json'

def read(path):return path.read_text(encoding='utf-8')
def signatures(s):
    for line in s.splitlines():
        if line.startswith(('.class ','.super ','.implements ')):yield line
        elif line.startswith('.field '):yield line.split(' = ',1)[0]
        elif line.startswith('.method ') and ' <clinit>(' not in line:yield line

def member(s):
    if s.startswith('.field '):return 'field',s.rsplit(' ',1)[1].split(':',1)[0]
    if s.startswith('.method '):return 'method',s.rsplit(' ',1)[1].split('(',1)[0]
    return None

def derive(abi,donor):
    refs=defaultdict(set);names=set()
    for path in sorted(donor.rglob('*.smali')):
        s=read(path)
        names.update(re.findall(r'L([\w$/]+);',s))
        for owner,member_name,kind in re.findall(r'L([\w$/]+);->([\w$<>]+)([:(])',s):
            refs[owner].add(('field' if kind==':' else 'method',member_name))
    def file(n):return abi/(n+'.smali')
    names={n for n in names if file(n).is_file()}
    sources={}
    # Preserve exact enclosing/parent types and inherited candidate overloads.
    # No bodies and no field values are retained, including private ones.
    while True:
        old=set(names);old_refs=sum(len(x) for x in refs.values())
        for n in sorted(old):
            lines=sources.setdefault(n,list(signatures(read(file(n)))))
            parents=[m for line in lines if line.startswith(('.super ','.implements '))
                     for m in re.findall(r'L([\w$/]+);',line) if file(m).is_file()]
            for parent in parents:
                refs[parent].update(refs[n]);names.add(parent)
            if '$' in n and file(n.rsplit('$',1)[0]).is_file():names.add(n.rsplit('$',1)[0])
        if names==old and old_refs==sum(len(x) for x in refs.values()):break
    result={n:[line for line in sources[n] if member(line) is None or member(line) in refs[n]] for n in sorted(names)}
    if not result or any(not lines[0].startswith('.class ') for lines in result.values()):raise ValueError('invalid CodeQL ABI projection')
    return result

def verify(abi,donor):
    expected=json.loads(read(SEED));actual=derive(abi,donor)
    if actual!=expected:raise ValueError('CodeQL signature projection does not match effective compiled donor ABI')
    print('PASS CodeQL ABI seed',len(expected),'owners,',sum(len(x) for x in expected.values()),'signature declarations')

def stage(seed,root):
    data=json.loads(read(seed));root.mkdir(parents=True,exist_ok=False)
    for name,lines in data.items():
        if not re.fullmatch(r'(?:[\w$]+/)+[\w$]+',name) or not lines or any(not x.startswith(('.class ','.super ','.implements ','.field ','.method ')) or '\n' in x or '\r' in x for x in lines):raise ValueError('invalid ABI signature seed')
        f=root/(name+'.smali');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('\n'.join(lines)+'\n',encoding='utf-8')

if __name__=='__main__':
    if len(sys.argv)!=4:raise SystemExit('usage: codeql_seed.py (generate|verify) effective-abi-tree compiled-donor-tree')
    command=sys.argv[1];abi,donor=map(Path,sys.argv[2:])
    if command=='generate':print(json.dumps(derive(abi,donor),ensure_ascii=False,indent=2))
    elif command=='verify':verify(abi,donor)
    else:raise SystemExit('unknown command')
