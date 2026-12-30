import os,re,sys
root=sys.argv[1]; files={}; need={}
ni=re.compile(r'^\s*new-instance (\w+), (L[^;]+;)'); iv=re.compile(r'^(\s*invoke-direct(?:/range)? \{(\w+)[^}]*\}, )(L[^;]+;)(-><init>\((.*)\)V)\s*$')
for b,_,fs in os.walk(root):
    if '/smali' not in b: continue
    for f in fs:
        if not f.endswith('.smali'): continue
        p=os.path.join(b,f); L=open(p,encoding='utf8').read().split('\n'); ch=False; m={}
        files[L[0].split()[-1]]=p
        for i,l in enumerate(L):
            if l.startswith('.method'): m={}; continue
            a=ni.match(l)
            if a: m[a[1]]=a[2]; continue
            a=iv.match(l)
            if a and a[2] in m:
                t=m.pop(a[2])
                if t!=a[3]: need.setdefault(t,set()).add((a[3],a[5])); L[i]=a[1]+t+a[4]; ch=True
        if ch: open(p,'w',encoding='utf8').write('\n'.join(L))
def regs(s):
    out=[];i=0;r=1
    while i<len(s):
        j=i
        while s[j]=='[': j+=1
        j=s.index(';',j) if s[j]=='L' else j
        t=s[i:j+1]; w=2 if t in 'JD' else 1; out.append((t,r)); r+=w; i=j+1
    return r
for t,cs in need.items():
    p=files.get(t)
    if not p: print('missing',t); continue
    s=open(p,encoding='utf8').read(); add=''
    for sup,args in cs:
        if f'constructor <init>({args})V' in s: print('clash',t,args); continue
        n=regs(args); add+=f'\n.method public constructor <init>({args})V\n    .locals 0\n    invoke-direct/range {{p0 .. p{n-1}}}, {sup}-><init>({args})V\n    return-void\n.end method\n'
    open(p,'a',encoding='utf8').write(add)
print(len(need),'classes given a constructor')
