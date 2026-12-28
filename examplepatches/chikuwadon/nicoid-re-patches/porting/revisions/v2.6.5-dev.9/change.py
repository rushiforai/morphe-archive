"""Exact anchored, private cumulative dev.9 overlay."""
import re
from pathlib import Path
OWNED=('PlaylistVisualD2$Glyph','AccountPage$MenuIcon','TabSymbols213','InfoSplitGlass265$State','InfoSplitGlass265','ExpressiveControl264','PatchVersion237')
def once(s,a,b):
    assert s.count(a)==1, a
    return s.replace(a,b)
def method(s,name):
    return re.search(r'(?ms)^\.method (?:[^\n]* )?'+re.escape(name)+r'\([^\n]*\n.*?^\.end method\n',s).group()
def change(root):
    def load(n):return (root/(n+'.smali')).read_text()
    def save(n,s):(root/(n+'.smali')).write_text(s)
    n=OWNED[0];s=load(n);d=method(s,'draw')
    payloads=dict(re.findall(r'(?ms)^    (:array_\w+)\n    \.array-data 4\n(.*?)^    \.end array-data\n',d))
    pat=r'    new-array v1, v\d+, \[F\n\n    fill-array-data v1, (:array_\w+)'
    order=re.findall(pat,d);assert len(order)==len(payloads)==26 and len(set(order))==26
    cl=['.method static constructor <clinit>()V','    .registers 3','    const/16 v0, 26','    new-array v0, v0, [[F']
    for i,l in enumerate(order):
        count=len(payloads[l].strip().splitlines())
        cl+= [f'    const/16 v1, {count}','    new-array v1, v1, [F',f'    fill-array-data v1, {l}',f'    const/16 v2, {i}','    aput-object v1, v0, v2']
    cl += ['    sput-object v0, Le/e/a/PlaylistVisualD2$Glyph;->COORDS:[[F','    return-void']
    for l in order:cl += ['    '+l,'    .array-data 4',payloads[l].rstrip(),'    .end array-data']
    cl += ['.end method','']
    d2=re.sub(pat,lambda m:f'    sget-object v1, Le/e/a/PlaylistVisualD2$Glyph;->COORDS:[[F\n    const/16 v0, {order.index(m[1])}\n    aget-object v1, v1, v0',d)
    # v0 is live across the drawing switch (Paint/coordinates); use separate new local instead.
    # Increasing register count keeps p aliases stable, but draw uses physical v registers only through v9.
    d2=d2.replace('.registers 12','.registers 13') # replace only inserted index instructions
    d2=re.sub(r'(->COORDS:\[\[F\n    const/16 )v0(, \d+\n    aget-object v1, v1, )v0',r'\g<1>v10\g<2>v10',d2)
    d2=re.sub(r'(?ms)^    :array_\w+\n    \.array-data 4\n.*?^    \.end array-data\n','',d2)
    s=once(s,d,d2);s=once(s,'# instance fields','# static fields\n.field private static final COORDS:[[F\n\n# instance fields')
    s=once(s,'# direct methods','# direct methods\n'+'\n'.join(cl));save(n,s)
    n=OWNED[1];s=load(n);d=method(s,'onDraw')
    blocks=re.findall(r'(?ms)^    new-instance v0, Landroid/graphics/Path;\n.*?(?=    :goto_89|    goto :goto_89)',d);assert len(blocks)==2
    d2=d
    for b in blocks:d2=once(d2,b,'    iget-object v0, p0, Le/e/a/AccountPage$MenuIcon;->glyphPath:Landroid/graphics/Path;\n\n')
    d2=once(d2,'    invoke-virtual {v0}, Landroid/graphics/Path;->close()V\n\n','')
    s=once(s,d,d2);s=once(s,'# instance fields','# instance fields\n.field private final glyphPath:Landroid/graphics/Path;\n')
    a='    iput p2, p0, Le/e/a/AccountPage$MenuIcon;->kind:I'
    s=once(s,a,a+'\n    invoke-static {p2}, Le/e/a/AccountPage$MenuIcon;->geometry(I)Landroid/graphics/Path;\n    move-result-object v0\n    iput-object v0, p0, Le/e/a/AccountPage$MenuIcon;->glyphPath:Landroid/graphics/Path;')
    import struct
    def pathcmd(points):
        out=[]
        for i,(x,y) in enumerate(points):
            for reg,val in ((1,x),(2,y)):
                out.append(f'    const v{reg}, 0x{struct.unpack(">I",struct.pack(">f",val))[0]:08x}')
            out.append(f'    invoke-virtual {{v0, v1, v2}}, Landroid/graphics/Path;->{"moveTo" if i==0 else "lineTo"}(FF)V')
        return '\n'.join(out)
    geom=''' .method private static geometry(I)Landroid/graphics/Path;
    .registers 4
    const/4 v1, 1
    if-eq p0, v1, :folder
    const/4 v1, 3
    if-eq p0, v1, :triangle
    const/4 v0, 0
    return-object v0
    :folder
    new-instance v0, Landroid/graphics/Path;
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V
'''.lstrip()+pathcmd([(3,8),(10,8),(12,11),(25,11),(25,23),(3,23)])+'''
    goto :finish
    :triangle
    new-instance v0, Landroid/graphics/Path;
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V
'''+pathcmd([(11,11),(19,15),(11,19)])+'''
    :finish
    invoke-virtual {v0}, Landroid/graphics/Path;->close()V
    return-object v0
.end method

'''
    s=once(s,'# virtual methods',geom+'# virtual methods');save(n,s)
    n=OWNED[2];s=load(n)
    b=re.search(r'(?ms)^    new-instance v0, Landroid/graphics/Path;\n.*?(?=    invoke-virtual \{v1, v0, v6\}, Landroid/graphics/Canvas;->drawPath)',s).group()
    s=once(s,b,'    invoke-static {}, Le/e/a/TabSymbols213;->profilePath()Landroid/graphics/Path;\n    move-result-object v0\n\n')
    a='    sput-object v0, Le/e/a/TabSymbols213;->DRAW_PAINT:Ljava/lang/ThreadLocal;'
    s=once(s,a,a+'\n    new-instance v0, Ljava/lang/ThreadLocal;\n    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V\n    sput-object v0, Le/e/a/TabSymbols213;->PROFILE_PATH:Ljava/lang/ThreadLocal;')
    s=once(s,'# static fields','# static fields\n.field private static final PROFILE_PATH:Ljava/lang/ThreadLocal;\n')
    helper='''.method private static profilePath()Landroid/graphics/Path;
    .registers 6
    sget-object v1, Le/e/a/TabSymbols213;->PROFILE_PATH:Ljava/lang/ThreadLocal;
    invoke-virtual {v1}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/graphics/Path;
    if-nez v0, :done
'''+b+'''    invoke-virtual {v1, v0}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V
    :done
    return-object v0
.end method

'''
    s=once(s,'# direct methods','# direct methods\n'+helper);save(n,s)
    n=OWNED[3];s=load(n);d=method(s,'aligned');a='    .line 225'
    d2=once(d,a,'''    iget-object v1, p0, Le/e/a/InfoSplitGlass265$State;->box:Landroid/view/ViewGroup;
    invoke-virtual {v1}, Landroid/view/ViewGroup;->isAttachedToWindow()Z
    move-result v1
    if-eqz v1, :cond_82
    iget-object v1, p0, Le/e/a/InfoSplitGlass265$State;->box:Landroid/view/ViewGroup;
    invoke-virtual {v1}, Landroid/view/ViewGroup;->getRootView()Landroid/view/View;
    move-result-object v1
    invoke-virtual {p1}, Landroid/view/View;->getRootView()Landroid/view/View;
    move-result-object v2
    if-ne v1, v2, :cond_82

'''+a);save(n,once(s,d,d2))
    n=OWNED[4];s=load(n);a='    invoke-static {v6, v12, v9}, Le/e/a/ExpressiveControl264;->choice(Landroid/content/Context;Ljava/lang/String;I)Landroid/widget/TextView;\n\n    move-result-object v9'
    save(n,once(s,a,a+'\n    invoke-static {v9, v0, v10}, Le/e/a/ExpressiveControl264;->groupChoice(Landroid/widget/TextView;[Ljava/lang/CharSequence;I)V'))
    n=OWNED[5];s=load(n);save(n,once(s,'# direct methods','# direct methods\n'+Path(__file__).with_name('group.smali').read_text()+'\n'))
    n=OWNED[6];save(n,once(load(n),'"2.6.5-dev.8"','"2.6.5-dev.9"'))
