"""Check emitted DEX geometry and factory wiring against the accepted parent."""
import re
from change import OWNED,method
def payloads(s):
    return {a:tuple(int(x.strip().split()[0],0) for x in b.strip().splitlines()) for a,b in re.findall(r'(?ms)^    (:array_\w+)\n    \.array-data 4\n(.*?)^    \.end array-data\n',s)}
def ops(s):
    return [x.strip().split('    #')[0] for x in s.splitlines() if x.strip() and not x.strip().startswith(('.',':','#'))]
def verify(root,old):
    def read(n):return (root/(n+'.smali')).read_text()
    def base(n):return (old/(n+'.smali')).read_text()
    n=OWNED[0];a=method(base(n),'draw');b=method(read(n),'draw');cl=method(read(n),'<clinit>')
    x,y=payloads(a),payloads(cl)
    assert len(x)==len(y)==23
    assert [x[i] for i in re.findall(r'fill-array-data v\d+, (:array_\w+)',a)]==[y[i] for i in re.findall(r'fill-array-data v1, (:array_\w+)',cl)]
    assert 'new-array' not in b and 'fill-array-data' not in b and b.count('->coords(I)[F')==23
    assert b.count('->segmentCoords()[F')==1 and b.count('aput ') == a.count('aput ')==4
    assert b.count('->scratch()Landroid/graphics/Path;')==2 and 'Path;-><init>' not in b
    assert '->rewind()V' in method(read(n),'scratch')
    line0,line1=method(base(n),'line'),method(read(n),'line')
    assert 'aput' not in line0 and 'aput' not in line1
    def body(s):return ops(s[s.index('    const/4 v1, 0x0'):])
    # Branch offsets may change; keep instructions, targets normalized.
    normalize=lambda z:[re.sub(r':[a-z]+_[0-9a-f]+',':target',x) for x in z]
    assert normalize(body(line0))==normalize(body(line1))
    for n,draw in [(OWNED[1],'draw'),(OWNED[2],'onDraw'),(OWNED[3],'draw')]:
        a=method(base(n),draw);b=method(read(n),draw);c=method(read(n),'fixedPath')
        start=a.index('    new-instance v0, Landroid/graphics/Path;');end=a.index('    iget-object ',start)
        want=ops(a[start:end]);start=c.index('    new-instance v0, Landroid/graphics/Path;');end=c.index('    iput-object ',start)
        assert ops(c[start:end])==want
        assert 'Path;-><init>' not in b and b.count('->fixedPath()Landroid/graphics/Path;')==1
        assert 'if-nez' in c and '->fixedPath:Landroid/graphics/Path;' in c
    n=OWNED[4];a=method(base(n),'draw');b=method(read(n),'draw')
    assert 'Path;-><init>' not in b and b.count('->scratch()Landroid/graphics/Path;')==1
    assert '->rewind()V' in method(read(n),'scratch')
    assert re.findall(r'Path;->\w+\([^\n]*',a.replace('Path;-><init>()V',''))==re.findall(r'Path;->\w+\([^\n]*',b)
    n=OWNED[5];a=method(base(n),'safe');b=method(read(n),'safe')
    assert b.count('->getWindowToken()Landroid/os/IBinder;')==2 and b.count('->getRootView()')==a.count('->getRootView()')==2
    assert b.count('->allowed(')==a.count('->allowed(')==1
    for n in OWNED[6:8]:
        a,b=base(n),read(n)
        assert a.count('Landroid/widget/CheckBox;-><init>(Landroid/content/Context;)V')==2
        assert b.count('->check(Landroid/content/Context;)Landroid/widget/CheckBox;')==2
        assert b.count('Landroid/widget/CheckBox;-><init>(Landroid/content/Context;)V')==0
        for call in ('->setText(', '->setChecked(', '->setOnCheckedChangeListener(', '->getInt(', '->putInt('):
            assert a.count(call)==b.count(call),(n,call)
    assert read('ExpressiveControl264')==base('ExpressiveControl264')
    assert '"2.6.5-dev.10"' in read(OWNED[8])
    print('PASS: 23 exact player arrays, dynamic scratch reuse, fixed geometry, current-window guard, four shared checkbox factory calls and unchanged state wiring')
