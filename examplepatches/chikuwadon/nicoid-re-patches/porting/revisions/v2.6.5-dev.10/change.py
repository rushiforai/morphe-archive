"""Exact dev.10 overlay. Never modify third-party definitions."""
import re
OWNED=('PlayerIcons$Icon','VideoExtras$Heart','VideoDetails$LikeIcon','Revision196$Back','ModernShorts$1','DrawerGlassD4','CreatorPage','VideoDetails$SeriesPage','PatchVersion237')
def once(s,a,b):
    assert s.count(a)==1,a
    return s.replace(a,b)
def method(s,name):
    return re.search(r'(?ms)^\.method (?:[^\n]* )?'+re.escape(name)+r'\([^\n]*\n.*?^\.end method\n',s).group()
def cache_path(s,n,dest,draw):
    """Extract a fixed path construction verbatim, then lazily cache by owner."""
    cls='Le/e/a/'+n+';'
    d=method(s,draw)
    start=d.index(f'    new-instance {dest}, Landroid/graphics/Path;')
    end=d.index('    iget-object ',start)
    block=d[start:end].rstrip()+'\n'
    assert '->moveTo' in block and '-><init>()V' in block and not re.search(r'\bp[0-9]+\b|\b(?:if-|goto |:cond_)',block)
    assert dest=='v0'
    helper=f'''.method private fixedPath()Landroid/graphics/Path;
    .registers 10
    iget-object v0, p0, {cls}->fixedPath:Landroid/graphics/Path;
    if-nez v0, :done
{block}
    iput-object v0, p0, {cls}->fixedPath:Landroid/graphics/Path;
    :done
    return-object v0
.end method

'''
    s=once(s,d,once(d,block,f'    invoke-direct {{p0}}, {cls}->fixedPath()Landroid/graphics/Path;\n    move-result-object v0\n'))
    s=once(s,'# instance fields','# instance fields\n.field private fixedPath:Landroid/graphics/Path;\n')
    return once(s,'# direct methods','# direct methods\n'+helper)
def scratch_helper(cls,field,name):
    return f'''.method private {name}()Landroid/graphics/Path;
    .registers 2
    iget-object v0, p0, {cls}->{field}:Landroid/graphics/Path;
    if-nez v0, :reuse
    new-instance v0, Landroid/graphics/Path;
    invoke-direct {{v0}}, Landroid/graphics/Path;-><init>()V
    iput-object v0, p0, {cls}->{field}:Landroid/graphics/Path;
    return-object v0
    :reuse
    invoke-virtual {{v0}}, Landroid/graphics/Path;->rewind()V
    return-object v0
.end method

'''
def change(root):
    def load(n):return (root/(n+'.smali')).read_text()
    def save(n,s):(root/(n+'.smali')).write_text(s)
    n=OWNED[0];s=load(n);cls='Le/e/a/'+n+';';d=method(s,'draw')
    payloads=dict(re.findall(r'(?ms)^    (:array_\w+)\n    \.array-data 4\n(.*?)^    \.end array-data\n',d))
    pat=r'    new-array (v\d+), v\d+, \[F\n\n    fill-array-data \1, (:array_\w+)'
    order=[m[1] for m in re.findall(pat,d)]
    assert len(order)==len(payloads)==23 and len(set(order))==23
    cl=['.method static constructor <clinit>()V','    .registers 3','    const/16 v0, 23','    new-array v0, v0, [[F']
    for i,l in enumerate(order):
        count=len(payloads[l].strip().splitlines())
        cl += [f'    const/16 v1, {count}','    new-array v1, v1, [F',f'    fill-array-data v1, {l}',f'    const/16 v2, {i}','    aput-object v1, v0, v2']
    cl += [f'    sput-object v0, {cls}->COORDS:[[F','    return-void']
    for l in order:cl += ['    '+l,'    .array-data 4',payloads[l].rstrip(),'    .end array-data']
    cl += ['.end method','']
    d2=re.sub(pat,lambda m:f'    const/16 {m[1]}, {order.index(m[2])}\n    invoke-static {{{m[1]}}}, {cls}->coords(I)[F\n    move-result-object {m[1]}',d)
    d2=re.sub(r'(?ms)^    :array_\w+\n    \.array-data 4\n.*?^    \.end array-data\n','',d2)
    d2=once(d2,'    new-array v4, v9, [F',f'    invoke-direct {{p0}}, {cls}->segmentCoords()[F\n    move-result-object v4')
    for r in ('v2','v12'):
        d2=once(d2,f'    new-instance {r}, Landroid/graphics/Path;\n\n    invoke-direct {{{r}}}, Landroid/graphics/Path;-><init>()V',f'    invoke-direct {{p0}}, {cls}->scratch()Landroid/graphics/Path;\n    move-result-object {r}')
    s=once(s,d,d2)
    line=method(s,'line')
    a=line.index('    iget-object v0, p0,');b=line.index('    const/4 v1, 0x0',a)
    s=once(s,line,line[:a]+f'    invoke-direct {{p0}}, {cls}->scratch()Landroid/graphics/Path;\n    move-result-object v0\n\n'+line[b:])
    s=once(s,'# instance fields','# static fields\n.field private static final COORDS:[[F\n\n# instance fields\n.field private dynamicCoords:[F\n')
    helpers=f'''.method private static coords(I)[F
    .registers 2
    sget-object v0, {cls}->COORDS:[[F
    aget-object v0, v0, p0
    return-object v0
.end method

.method private segmentCoords()[F
    .registers 3
    iget-object v0, p0, {cls}->dynamicCoords:[F
    if-nez v0, :done
    const/4 v1, 4
    new-array v0, v1, [F
    iput-object v0, p0, {cls}->dynamicCoords:[F
    :done
    return-object v0
.end method

'''
    s=once(s,'# direct methods','# direct methods\n'+'\n'.join(cl)+'\n'+helpers+scratch_helper(cls,'linePath268','scratch'));save(n,s)
    for n,draw in [(OWNED[1],'draw'),(OWNED[2],'onDraw'),(OWNED[3],'draw')]:
        save(n,cache_path(load(n),n,'v0',draw))
    n=OWNED[4];s=load(n);cls='Le/e/a/'+n+';';d=method(s,'draw')
    d2=once(d,'    new-instance v11, Landroid/graphics/Path;\n\n    invoke-direct {v11}, Landroid/graphics/Path;-><init>()V',f'    invoke-direct {{v0}}, {cls}->scratch()Landroid/graphics/Path;\n    move-result-object v11')
    s=once(s,d,d2);s=once(s,'# instance fields','# instance fields\n.field private scratchPath:Landroid/graphics/Path;\n')
    save(n,once(s,'# direct methods','# direct methods\n'+scratch_helper(cls,'scratchPath','scratch')))
    n=OWNED[5];s=load(n);d=method(s,'safe');a='    invoke-virtual {p1}, Landroid/view/View;->getRootView()Landroid/view/View;'
    d2=once(d,a,'''    invoke-virtual {p1}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;
    move-result-object v0
    if-eqz v0, :cond_3c
    iget-object v1, p0, Le/e/a/DrawerGlassD4;->pane:Landroid/view/View;
    invoke-virtual {v1}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;
    move-result-object v1
    if-ne v0, v1, :cond_3c

'''+a)
    save(n,once(s,d,d2))
    n=OWNED[6];s=load(n)
    for r in ('v11','v12'):
        s=once(s,f'    new-instance {r}, Landroid/widget/CheckBox;\n\n    invoke-direct {{{r}, v9}}, Landroid/widget/CheckBox;-><init>(Landroid/content/Context;)V',f'    invoke-static {{v9}}, Le/e/a/ExpressiveControl264;->check(Landroid/content/Context;)Landroid/widget/CheckBox;\n    move-result-object {r}')
    save(n,s)
    n=OWNED[7];s=load(n);a='''    new-instance p2, Landroid/widget/CheckBox;

    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-direct {p2, v1}, Landroid/widget/CheckBox;-><init>(Landroid/content/Context;)V'''
    assert s.count(a)==2
    save(n,s.replace(a,'''    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v1
    invoke-static {v1}, Le/e/a/ExpressiveControl264;->check(Landroid/content/Context;)Landroid/widget/CheckBox;
    move-result-object p2'''))
    n=OWNED[8];save(n,once(load(n),'"2.6.5-dev.9"','"2.6.5-dev.10"'))
