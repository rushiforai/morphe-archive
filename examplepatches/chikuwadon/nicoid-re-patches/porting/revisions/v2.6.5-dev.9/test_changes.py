"""Bytecode checks after assembly, independent of offset labels."""
import re, struct
from change import method, OWNED
def payloads(s):
    return {a:tuple(int(x.strip().split()[0],0) for x in b.strip().splitlines()) for a,b in re.findall(r'(?ms)^    (:array_\w+)\n    \.array-data 4\n(.*?)^    \.end array-data\n',s)}
def commands(s):
    return re.findall(r'(?m)^    invoke-virtual \{[^}]+\}, Landroid/graphics/Path;->(\w+)\(',s)
def geometry(s):
    values={};out=[]
    for line in s.splitlines():
        m=re.match(r"\s*const(?:/high16|/16|/4)? (v\d+), (-?0x[0-9a-f]+)",line)
        if m:values[m[1]]=struct.unpack(">f",struct.pack(">I",int(m[2],16)&0xffffffff))[0]
        m=re.match(r"\s*invoke-virtual \{(v\d+), ([^}]+)\}, Landroid/graphics/Path;->(moveTo|lineTo|quadTo)\(",line)
        if m:out.append((m[3],tuple(values[r] for r in m[2].split(", "))))
    return out

def position(smali, labels, current):
    code=[x.strip() for x in smali.splitlines() if x.strip() and not x.strip().startswith(".")]
    jumps={x:i for i,x in enumerate(code) if x.startswith(":")}
    regs={"p0":labels,"p1":current};pc=0
    for _ in range(100):
        line=code[pc];pc+=1
        if line.startswith(":"):continue
        op, rest=line.split(" ",1);args=rest.split(", ")
        if op.startswith("const"):regs[args[0]]=int(args[1],0)
        elif op=="array-length":regs[args[0]]=len(regs[args[1]])
        elif op=="aget-object":regs[args[0]]=regs[args[1]][regs[args[2]]]
        elif op=="if-eqz":
            if not regs[args[0]]:pc=jumps[args[1]]
        elif op in ("if-ge","if-le"):
            a,b=(regs[x] for x in args[:2])
            if (a>=b if op=="if-ge" else a<=b):pc=jumps[args[2]]
        elif op=="and-int/lit8":regs[args[0]]=regs[args[1]]&int(args[2],0)
        elif op=="add-int/lit8":regs[args[0]]=regs[args[1]]+int(args[2],0)
        elif op.startswith("goto"):pc=jumps[args[0]]
        elif op=="return":return regs[args[0]]
        else:raise AssertionError(line)
    raise AssertionError("position did not return")

def verify(root,old):
    def get(n):return (root/(n+'.smali')).read_text()
    def before(n):return (old/(n+'.smali')).read_text()
    n=OWNED[0];a=method(before(n),'draw');b=method(get(n),'draw');c=method(get(n),'<clinit>')
    x=payloads(a);y=payloads(c)
    assert len(x)==len(y)==26
    assert [x[i] for i in re.findall(r'fill-array-data v1, (:array_\w+)',a)]==[y[i] for i in re.findall(r'fill-array-data v1, (:array_\w+)',c)]
    assert 'new-array' not in b and 'fill-array-data' not in b and b.count('->COORDS:[[F')==26 and b.count('aget-object')==26
    assert method(before(n),'line')==method(get(n),'line')
    assert 'aput' not in method(get(n),'line')
    n=OWNED[1];a=method(before(n),'onDraw');b=method(get(n),'onDraw');c=method(get(n),'geometry')
    assert 'Path;-><init>' not in b and b.count('->glyphPath:')==2
    assert commands(a).count('lineTo')==commands(c).count('lineTo')==7
    assert geometry(c)==[('moveTo',(3,8)),('lineTo',(10,8)),('lineTo',(12,11)),('lineTo',(25,11)),('lineTo',(25,23)),('lineTo',(3,23)),('moveTo',(11,11)),('lineTo',(19,15)),('lineTo',(11,19))]
    assert commands(c).count('close')==1 and commands(c).count('moveTo')==2
    n=OWNED[2];a=before(n);b=get(n)
    assert b.count('->profilePath()Landroid/graphics/Path;')==1
    assert commands(method(b,'profilePath'))==['moveTo','quadTo','quadTo']
    assert geometry(method(b,'profilePath'))==[('moveTo',(3,14)),('quadTo',(3,9,8,9)),('quadTo',(13,9,13,14))]
    n=OWNED[3];a=method(before(n),'aligned');b=method(get(n),'aligned')
    assert b.count('->isAttachedToWindow()Z')==a.count('->isAttachedToWindow()Z')+1
    assert b.count('->getRootView()Landroid/view/View;')==2
    assert b.count('->getWindowToken()')==a.count('->getWindowToken()')==2
    n=OWNED[4];assert method(get(n),'choose').count('->groupChoice(')==1
    n=OWNED[5];s=get(n);g=method(s,'groupChoice');f=method(s,'groupForeground')
    assert '->isUsingOriginalBackground()Z' in g and '->setShapeAppearanceModel(' in g and '->setForeground(' in g
    for mask in range(1,16):
        labels=[bool(mask&(1<<i)) for i in range(4)]
        visible=[i for i,x in enumerate(labels) if x]
        for i in visible:
            assert position(method(s,'groupPosition'),labels,i)==((1 if i==visible[0] else 0)|(2 if i==visible[-1] else 0))
    assert '->setBackground(' not in g and '->setTextColor(' not in g
    assert f.count('->addState(')==3 and '->getDefaultColor()I' in f and '->setCornerRadii([F)' in f
    assert '"2.6.5-dev.9"' in get(OWNED[6])
    print('PASS: 26 exact coordinate payloads, cached paths, root ownership, grouped Material/focus states, version')
