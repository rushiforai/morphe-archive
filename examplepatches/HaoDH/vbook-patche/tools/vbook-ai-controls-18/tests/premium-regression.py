from pathlib import Path
import re, sys
root=Path(sys.argv[1])
for cls in ('r0m','t2m'):
    text=(root/'smali'/f'{cls}.smali').read_text(encoding='utf-8')
    method=re.search(r'\.method public constructor <init>.*?\.end method',text,re.S)[0]
    code=[x.strip() for x in method.splitlines() if x.strip() and not x.strip().startswith(('.', '#'))]
    for value in (0,1):
        registers={'p6':value}
        assigned=None
        for line in code:
            m=re.fullmatch(r'const/4 (\w+), (0x[0-9a-f]+)',line)
            if m: registers[m[1]]=int(m[2],16)
            m=re.fullmatch(r'iput-boolean (\w+), p0, L'+cls+r';->f:Z',line)
            if m: assigned=registers[m[1]]
        assert assigned==1, f'{cls}: Premium false for input {value}'
text=next(root.glob('smali*/agf.smali')).read_text(encoding='utf-8')
method=text[text.index('.method public final invokeSuspend'):]
assert method.count('new-instance p1, Ldne;')==1, 'Keep account/store tuple path'
assert 'const/4 p1, 0x0' not in method, 'Logged-out/store-unavailable fallback still disables Premium'
assert method.count('const/4 p1, 0x1')==2
print('PASS local state constructors for both Boolean inputs; logged-out fallback; account/store tuple retained')
