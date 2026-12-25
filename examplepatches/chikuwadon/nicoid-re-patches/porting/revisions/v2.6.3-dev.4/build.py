"""Private incremental candidate. Arguments: dev.3 MPP, pinned inputs directory, output MPP."""
import copy, hashlib, json, pathlib, re, shutil, struct, subprocess, sys, tempfile, zipfile
P = pathlib.Path
here = P(__file__).resolve().parent
base, tools, out = [P(x).resolve() for x in sys.argv[1:]]
sha = lambda b: hashlib.sha256(b).hexdigest()
# The original private dev.3 and the source replay differ only in DEX item layout.
# Both inputs reproduce the same byte-pinned dev.4 MPP.
assert sha(base.read_bytes()) in {
    '02298fa4348e7ea55a16bd778394ed6527fbcf6e240a1f4802ece2593fa2cbd5',
    'cd9c8e8758cbab713288fc44290adfc80133c9ff072dbeacc27c5c5a783c8949',
}
pins = json.loads((here/'inputs.json').read_text())
for name, pin in pins.items():
    assert sha((tools/name).read_bytes()) == pin['sha256'], name
cp = ':'.join(str(tools/n) for n in pins if n.startswith('new/'))
def run(*args):
    subprocess.run(list(map(str,args)),check=True)
def dex(tool,*args):
    run('java','-Xmx1500m','-cp',cp,'com.android.tools.smali.'+tool+'.Main',*args)
def edit(name, a, b):
    f = ui/(name+'.smali')
    s = f.read_text()
    assert s.count(a)==1,(name,a)
    f.write_text(s.replace(a,b))
def before(name,needle,addition):
    edit(name,needle,addition+'\n\n    '+needle)
def after(name,needle,addition):
    edit(name,needle,needle+'\n\n    '+addition)
def layout():
    edit('PatchVersion237','"2.6.2"','"2.6.3-dev.4"')
    # A playing video has no info-page button. Keep the real spacer for
    # top layouts, going through normal previous-list cleanup (cond_ea).
    before('UiDialogs','invoke-static {v0}, Le/e/a/PlaybackTabGlass316;->visible(Landroid/view/View;)Landroid/view/ViewGroup;',
           '''invoke-static {v1}, Le/e/a/MultiTabPlacement;->tabAtBottom(I)Z
    move-result v11
    if-eqz v11, :cond_ea''')
    edit('UiDialogs',':goto_cf\n    invoke-static {v0, v8}, Le/e/a/UiDialogs;->glassSetView24', ''':goto_cf
    invoke-static {v0, v8}, Le/e/a/SelectionSurface263;->wrap(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
    move-result-object v8
    invoke-static {v0, v8}, Le/e/a/UiDialogs;->glassSetView24''')
    before('UiDialogs','invoke-static {v0, v3}, Le/e/a/PlaylistGlassD4;->extra(Landroid/view/ViewGroup;Landroid/view/View;)I',"""if-eq v10, v0, :keepOwner263
    invoke-static {v10}, Le/e/a/SelectionSurface263;->restore(Landroid/view/View;)V
    :keepOwner263""")
    after('UiDialogs','invoke-static {v0, v3}, Le/e/a/PlaylistGlassD4;->extra(Landroid/view/ViewGroup;Landroid/view/View;)I\n\n    move-result v1\n\n    add-int/2addr v15, v1','''invoke-static {v0, v9}, Le/e/a/SelectionSurface263;->reserve(Landroid/view/View;Z)I
    move-result v1
    add-int/2addr v14, v1
    const/4 v1, 0x1
    invoke-static {v0, v1}, Le/e/a/SelectionSurface263;->reserve(Landroid/view/View;Z)I
    move-result v1
    add-int/2addr v15, v1''')
    after('BulkSelection','invoke-virtual {v3, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V','''invoke-virtual {v4, v5}, Landroid/widget/LinearLayout;->indexOfChild(Landroid/view/View;)I
    move-result v2
    add-int/lit8 v2, v2, 0x1
    invoke-virtual {v4, v2}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;
    move-result-object v2
    if-eqz v2, :skipBind263
    invoke-static {v2, v5, v1}, Le/e/a/SelectionSurface263;->bind(Landroid/view/View;Landroid/view/View;Landroid/view/View;)V
    :skipBind263''')
    before('BulkSelection','invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V\n\n    :cond_5f','invoke-static {v0}, Le/e/a/SelectionSurface263;->clear(Landroid/view/View;)V')
def durations():
    after('BulkVideoActions215$Video','.field posted262:J','.field length263:Ljava/lang/String;')
    before('BulkVideoActions215','invoke-static {v2, v9}, Le/e/a/PlaylistDates262;->row(Ljava/lang/Object;Z)J','''const-string v0, "length"
    invoke-static {v2, v0}, Le/e/a/ListActions;->value(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    iput-object v0, v3, Le/e/a/BulkVideoActions215$Video;->length263:Ljava/lang/String;''')
    # Same folder/id already checked. Preserve known duration on duplicates.
    before('PlaylistDates262','iget-wide v12, v11, Le/e/a/BulkVideoActions215$Video;->posted262:J\n\n    const-wide/16 v14, 0x0','''iget-object v12, v11, Le/e/a/BulkVideoActions215$Video;->length263:Ljava/lang/String;
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
    move-result v5
    if-nez v5, :lengthDone263
    const-string v13, "length"
    invoke-virtual {v4, v13}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v14
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
    move-result v5
    if-eqz v5, :lengthDone263
    invoke-virtual {v4, v13, v12}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    :lengthDone263''')

def compile_surface(t):
    # Declaration-only signatures. Never pass these stubs to D8.
    stubs=t/'Signatures.java'
    stubs.write_text('''package e.e.a;
class PageGlass257 { static native void band(android.view.View v,android.graphics.Canvas c,android.graphics.RectF r,float f,int i); }
abstract class SelectionFooter288 extends android.widget.LinearLayout {
    SelectionFooter288(android.content.Context c) {super(c);}
}
''')
    jar=tools/'deps/api28.jar'
    run('java','-jar',tools/'deps/ecj.jar','-proc:none','-1.8','-classpath',jar,'-d',t,stubs,here/'SelectionSurface263.java')
    run('java','-cp',tools/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--lib',jar,'--lib',P(shutil.which('java')).resolve().parents[1],'--output',t,t/'e/e/a/SelectionSurface263.class')
    dex('baksmali','d','-a','26',t/'classes.dex','-o',t/'compiled')
    shutil.copy(t/'compiled/e/e/a/SelectionSurface263.smali',ui)

def network(t):
    # Preserve the apk's isolated namespace. Replace the complete Okio subset.
    run('java','-cp',tools/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','28','--output',t,tools/'deps/3.19.0.jar')
    dex('baksmali','d','-a','28',t/'classes.dex','-o',t/'lib')
    root=tree/'nicoid/network238'
    new=t/'lib/okio'
    paths=lambda d: {p.relative_to(d) for p in d.rglob('*.smali')}
    old=paths(root/'okio')
    assert paths(new)-old=={P('Throttler$1.smali')} and old<=paths(new)
    for p in paths(new):
        s=(new/p).read_text()
        s=re.sub(r'L(okio|kotlin)/',r'Lnicoid/network238/\1/',s)
        # Kotlin's new private nanoTime method reference needs reflection
        # classes removed by the original shrinker. Keep its exact invoke()
        # and bridge, implement Function0 directly, without reflection.
        if p.name == 'Throttler$1.smali':
            assert '->nanoTime()J' in s and 'FunctionReferenceImpl;' in s
            s=s.replace('.super Lnicoid/network238/kotlin/jvm/internal/FunctionReferenceImpl;', '.super Ljava/lang/Object;')
            s=s[:s.index('# annotations')]+s[s.index('# static fields'):]
            a=s.index('.method constructor <init>()V')
            s=s[:a]+""".method constructor <init>()V
    .registers 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
"""+s[s.index('.end method',a):]
        (root/'okio'/p).write_text(s)
    refs=set()
    for f in (root/'okio').rglob('*.smali'):
        for line in f.read_text().splitlines():
            if line.strip().startswith(('invoke-', 'new-instance ', 'sget', 'iget','check-cast')):
                refs.update(re.findall(r'Lnicoid/network238/([^;]+);',line))
    missing=[c for c in refs if not (root/(c+'.smali')).exists()]
    assert not missing,missing
    print('Okio',len(old),'->',len(paths(new)), 'classes')

def inventory(t,z):
    names=['Le/e/a/SelectionSurface263;', 'Lnicoid/network238/okio/Throttler$1;']
    cls='app/nicoid/patches/LegacyOkHttpPrune262.class'
    orig=(here.parent/'v2.6.2-release/Inventory262.java').read_text()
    # Reuse the reviewed initializer editor with this exact pair only.
    code=orig.replace('0x2e3','0x344').replace('Le/e/a/PlayerPanel311;', 'Le/e/a/TabQueueD7;')
    code=code.replace('!s.startsWith("Le/e/a/")', '!List.of("'+ '","'.join(names)+'").contains(s)')
    (t/'Inventory262.java').write_text(code)
    (t/'old.class').write_bytes(z.read(cls))
    (t/'names').write_text('\n'.join(names)+'\n')
    opts=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
    run('java','-jar',tools/'deps/ecj.jar','-17','-nowarn',*opts,'-d',t,t/'Inventory262.java')
    run('java',*opts,'-cp',t,'Inventory262',t/'old.class',t/'new.class',t/'names')
    slab=t/'root.dex'
    slab.write_bytes(z.read('classes.dex'))
    dex('baksmali','d','-a','26',slab,'-o',t/'manager')
    f=t/'manager'/(cls[:-6]+'.smali')
    s=f.read_text()
    a='const/16 v1, 0x344\n\n    new-array v2, v1, [Ljava/lang/String;'
    b='const-string v3, "Le/e/a/TabQueueD7;"\n\n    const/16 v25, 0x343\n\n    aput-object v3, v2, v25'
    assert s.count(a)==s.count(b)==1
    f.write_text(s.replace(a,a.replace('0x344','0x346')).replace(b,b+''.join(
        f'\n    const-string v3, "{n}"\n    const/16 v25, {hex(0x344+i)}\n    aput-object v3, v2, v25\n' for i,n in enumerate(names))))
    dex('smali','a','-a','26','-j','1',t/'manager','-o',slab)
    result={cls:(t/'new.class').read_bytes(), 'classes.dex':slab.read_bytes()}
    assert all(n.encode() in data for data in result.values() for n in names)
    return result

with tempfile.TemporaryDirectory() as tmp,zipfile.ZipFile(base) as z:
    t=P(tmp)
    tree=t/'src'
    ui=tree/'e/e/a'
    h=t/'helpers.dex'
    h.write_bytes(z.read('nicoid/helpers.mpe'))
    dex('baksmali','d','-a','28','-j','4',h,'-o',tree)
    layout()
    durations()
    compile_surface(t)
    network(t)
    dex('smali','a','-a','28','-j','4',tree,'-o',h)
    data=h.read_bytes()
    refs=struct.unpack_from('<I',data,88)[0]
    print('Method refs',refs)
    assert refs <= 65536-8192 and data[:8]==b'dex\n039\0'
    notice='nicoid/licenses/network238/NOTICE.txt'
    mf='META-INF/MANIFEST.MF'
    changes={'nicoid/helpers.mpe':data, notice:z.read(notice).replace(b'Okio JVM 3.18.2',b'Okio JVM 3.19.0'),
             mf:z.read(mf).replace(b'Version: 2.6.3-dev.3\r\n',b'Version: 2.6.3-dev.4\r\n')}
    changes.update(inventory(t,z))
    with zipfile.ZipFile(out,'w') as w:
        for i in z.infolist():
            w.writestr(copy.copy(i),changes.get(i.filename,z.read(i)),compresslevel=9)
    with zipfile.ZipFile(out) as w:
        assert w.testzip() is None and w.namelist()==z.namelist()
        assert {n for n in z.namelist() if z.read(n)!=w.read(n)}==set(changes)
        assert w.read('classes.dex')[:8]==b'dex\n038\0'
    print(out.name,sha(out.read_bytes()))
