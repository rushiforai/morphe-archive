"""Build the private 2.6.3-dev.2 MPP from release 2.6.2 with pinned smali 2.5.2."""
import copy, hashlib, json, pathlib, struct, subprocess, sys, tempfile, zipfile
P=pathlib.Path
version='2.6.3-dev.2'
base,jars,out=map(lambda s:P(s).resolve(),sys.argv[1:])
assert hashlib.sha256(base.read_bytes()).hexdigest()=='18094909059a124aa9300ac52cf8079b94f8024337b7fbb8c1b59f5f7baa5cfd'
pins=json.loads((P(__file__).parent/'inputs.json').read_text())
assert sorted(hashlib.sha256(p.read_bytes()).hexdigest() for p in jars.glob('*.jar'))==sorted(i['sha256'] for i in pins if i['path'].startswith('smali/'))
def dex(tool,*args):
    subprocess.run(['java','-Xmx1300m','-cp',str(jars/'*'),'org.jf.'+tool+'.Main',*map(str,args)],check=True)
def replace(s,a,b):
    assert s.count(a)==1,a
    return s.replace(a,b)
def edit(tree,name,fn):
    f=tree/'e/e/a'/(name+'.smali')
    f.write_text(fn(f.read_text()))
def bulk(s):
    # Defer creation until the queue is installed after the stock menu rebuild.
    s=replace(s,'MENU_ENTER:I = 0x1','MENU_ENTER:I = 0x6a63')
    a=s.index('    :cond_5d',s.index('.method public static menu('))
    b=s.index('    :cond_7b',a)
    original=s[a:b]
    s=s[:a]+'    :cond_5d\n    return-void\n\n'+s[b:]
    add=original[original.index('    const-string'):original.index('    .line 138')]
    add=replace(add,'const/4 v1, 0x1','const/16 v1, 0x6a63')
    add=replace(add,'{p1, v3, v1, v3, v0}','{p1, v3, v1, p2, v0}')
    s+="""
.method static afterQueue263(Landroid/app/Activity;Landroid/view/Menu;I)V
    .registers 7
    const/16 v0, 0x6a63
    invoke-interface {p1, v0}, Landroid/view/Menu;->removeItem(I)V
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v0
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;
    move-result-object v0
    const-string v1, "NicoidVideoListActivity"
    invoke-virtual {v0, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :done
    invoke-static {p0}, Le/e/a/BulkVideoActions215;->fragment(Landroid/app/Activity;)Ljava/lang/Object;
    move-result-object v0
    if-eqz v0, :done
    invoke-static {v0}, Le/e/a/BulkVideoActions215;->selecting(Ljava/lang/Object;)Z
    move-result v1
    if-nez v1, :done
    invoke-static {v0}, Le/e/a/BulkVideoActions215;->kind(Ljava/lang/Object;)I
    move-result v1
    invoke-static {v0}, Le/e/a/BulkVideoActions215;->type(Ljava/lang/Object;)I
    move-result v2
    invoke-static {v1, v2}, Le/e/a/BulkVideoActions215;->discovery(II)Z
    move-result v1
    if-eqz v1, :done
    const/4 v3, 0x0
"""+add+"""
    :done
    return-void
.end method
"""
    # The command is enter-only. Never turn selection off on a second delivery.
    a=s.index('    invoke-static {p0}, Le/e/a/BulkVideoActions215;->toggleNative',s.index('.method static synthetic lambda$menu$6('))
    b=s.index('    const/4 p0, 0x1',a)
    return s[:a]+"""    invoke-static {p0}, Le/e/a/BulkVideoActions215;->fragment(Landroid/app/Activity;)Ljava/lang/Object;
    move-result-object v0
    if-eqz v0, :done263
    invoke-static {v0}, Le/e/a/BulkVideoActions215;->selecting(Ljava/lang/Object;)Z
    move-result p1
    if-nez p1, :done263
    invoke-static {v0}, Le/e/a/BulkVideoActions215;->kind(Ljava/lang/Object;)I
    move-result p1
    invoke-static {v0}, Le/e/a/BulkVideoActions215;->type(Ljava/lang/Object;)I
    move-result v0
    invoke-static {p1, v0}, Le/e/a/BulkVideoActions215;->discovery(II)Z
    move-result p1
    if-eqz p1, :done263
    invoke-static {p0}, Le/e/a/BulkVideoActions215;->toggleNative(Landroid/app/Activity;)V
    :done263
"""+s[b:]
def queue(s):
    a=s.index('.method public static menu(')
    b=s.index('.end method',a)
    m=replace(s[a:b],'.registers 6','.registers 7')
    m=replace(m,'    move-result-object p1\n','    move-result-object v4\n')
    m=replace(m,'{p1, v0}, Landroid/view/MenuItem;','{v4, v0}, Landroid/view/MenuItem;')
    m=replace(m,'    move-result-object p0','    move-result-object v4')
    m=replace(m,'{p0, v3}, Landroid/view/MenuItem;','{v4, v3}, Landroid/view/MenuItem;')
    # Preserve queue order before v0 becomes its listener.
    m=replace(m,'    new-instance v0,','    move v1, v0\n    new-instance v0,')
    m=replace(m,'    return-void','    invoke-static {p0, p1, v1}, Le/e/a/BulkVideoActions215;->afterQueue263(Landroid/app/Activity;Landroid/view/Menu;I)V\n    return-void')
    return s[:a]+m+s[b:]
def selection(s):
    a=s.index('.method static menuStart(')
    b=s.index('.end method',a)
    return s[:a]+replace(s[a:b],'const/4 p0, 0x1','const/4 p0, 0x0')+s[b:]
def controller(s):
    return s+"""
.method static selection263(Landroid/app/Activity;)V
    .registers 3
    sget-object v0, Le/e/a/AppBarPlacement202;->CONTROLLERS:Ljava/util/WeakHashMap;
    monitor-enter v0
    :try_start
    invoke-virtual {v0, p0}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v1
    monitor-exit v0
    :try_end
    .catchall {:try_start .. :try_end} :unlock
    if-eqz v1, :done
    check-cast v1, Le/e/a/AppBarPlacement202$Controller;
    invoke-virtual {v1}, Le/e/a/AppBarPlacement202$Controller;->apply()V
    :done
    return-void
    :unlock
    move-exception v1
    monitor-exit v0
    throw v1
.end method
"""
def inline(s):
    # Do not finish a standalone Activity on mere acceptance of an async request.
    # Returning false tells Dev113 to dispatch its original related item.
    a=s.index('.method static relatedFromStandalone279(')
    b=s.index('.end method',a)
    s=s[:s.index('\n',a)]+"""
    .registers 3
    const/4 p0, 0x0
    return p0
"""+s[b:]
    return s+"""
.method static activeList263(Landroid/app/Activity;)Ljava/lang/Object;
    .registers 4
    const/4 v0, 0x0
    invoke-static {p0}, Le/e/a/VideoTabInlineController248;->videoChromeActive(Landroid/app/Activity;)Z
    move-result v1
    if-eqz v1, :none
    invoke-static {p0, v0}, Le/e/a/VideoTabInlineController248;->of(Landroid/app/Activity;Z)Le/e/a/VideoTabInlineController248;
    move-result-object v1
    if-eqz v1, :none
    iget-boolean v2, v1, Le/e/a/VideoTabInlineController248;->switching:Z
    if-nez v2, :none
    iget-object v1, v1, Le/e/a/VideoTabInlineController248;->fragment:Ljava/lang/Object;
    instance-of v2, v1, Lcom/sauzask/nicoid/NicoidVideoListFragment;
    if-eqz v2, :none
    return-object v1
    :none
    return-object v0
.end method
"""
def active(s):
    s=bulk(s)
    a=s.index('.method static fragment(')
    b=s.index('    :try_start_0',a)
    return s[:b]+"""    invoke-static {p0}, Le/e/a/VideoTabInlineController248;->videoChromeActive(Landroid/app/Activity;)Z
    move-result v0
    if-eqz v0, :native263
    invoke-static {p0}, Le/e/a/VideoTabInlineController248;->activeList263(Landroid/app/Activity;)Ljava/lang/Object;
    move-result-object v0
    return-object v0
    :native263
"""+s[b:]
def mode(s):
    a=s.index('.method public static menu(')
    b=s.index('.end method',a)
    sub=s[a:b]
    i=sub.index('    const-string v1, "F"')
    j=sub.index('    move-result-object v0',i)
    sub=sub[:i]+"""    invoke-static {p0}, Le/e/a/BulkVideoActions215;->fragment(Landroid/app/Activity;)Ljava/lang/Object;
"""+sub[j:]
    s=s[:a]+sub+s[b:]
    a=s.index('.method public static modeChanged(')
    b=s.index('.end method',a)
    return s[:a]+replace(s[a:b],'    goto :goto_7e',"""    invoke-static {p0}, Le/e/a/BulkSelection;->activity(Ljava/lang/Object;)Landroid/app/Activity;
    move-result-object v0
    if-eqz v0, :goto_7e
    invoke-static {v0}, Le/e/a/AppBarPlacement202;->selection263(Landroid/app/Activity;)V
    goto :goto_7e""")+s[b:]
def glass(s):
    a=s.index('    :cond_45',s.index('.method public static apply('))
    b=s.index('    :try_end_105',a)
    return s[:a]+"""    :cond_45
    check-cast v0, Landroid/app/Activity;
    const/4 v1, 0x0
    invoke-static {v0, v1, p0}, Le/e/a/UiDialogs;->glassBars27(Landroid/app/Activity;Landroid/view/View;Landroid/view/View;)V
"""+s[b:]
def playlist(s):
    return replace(s,'    invoke-virtual {v0, v3}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V','    invoke-static {v0, v3}, Le/e/a/TabRoutes228;->playlistInfo263(Landroid/app/Activity;Landroid/content/Intent;)V')
def routes(s):
    s=replace(s,'# static fields',"""# static fields
.field private static pendingInfo263:Ljava/lang/String;
.field private static pendingToken263:Ljava/lang/String;
.field private static pendingTitle263:Ljava/lang/String;
.field private static received263:Ljava/lang/ref/WeakReference;
.field private static sent263:J
""")
    a=s.index('.method public static newIntent(')
    b=s.index('    invoke-static',a)
    s=s[:b]+"""    invoke-static {p0, p1}, Le/e/a/TabRoutes228;->receive263(Landroid/app/Activity;Landroid/content/Intent;)Z
    move-result v0
    if-eqz v0, :other263
    return-void
    :other263
"""+s[b:]
    a=s.index('.method static resumedPopupInfo253(')
    b=s.index('\n',s.index('.registers',a))
    s=s[:b]+"""
    invoke-static {p0}, Le/e/a/TabRoutes228;->deliver263(Landroid/app/Activity;)V
"""+s[b:]
    return s+"""
.method static playlistInfo263(Landroid/app/Activity;Landroid/content/Intent;)V
    .registers 8
    invoke-static {}, Le/e/a/MultiTabs227;->enabled()Z
    move-result v0
    if-eqz v0, :fallback
    invoke-static {p0}, Le/e/a/VideoTabLinkSettings248;->read(Landroid/content/Context;)Ljava/lang/String;
    move-result-object v0
    const-string v1, "legacy"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :fallback
    invoke-virtual {p1}, Landroid/content/Intent;->getDataString()Ljava/lang/String;
    move-result-object v0
    if-eqz v0, :fallback
    invoke-static {v0}, Le/e/a/HistoryRules;->id(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    invoke-static {v0}, Le/e/a/VideoTabHistory248;->isVideoId(Ljava/lang/String;)Z
    move-result v1
    if-eqz v1, :fallback
    const-string v1, "title"
    invoke-virtual {p1, v1}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v1
    invoke-static {p0}, Le/e/a/TabRoutes228;->listPopupInfo253(Landroid/app/Activity;)Z
    move-result v2
    if-eqz v2, :transfer
    const/4 v2, 0x1
    invoke-static {p0, v0, v1, v2}, Le/e/a/VideoTabInlineController248;->open(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;I)Z
    move-result v2
    if-eqz v2, :fallback
    return-void
    :transfer
    invoke-static {p0}, Le/e/a/TabRoutes228;->hostIntentPopupInfo253(Landroid/content/Context;)Landroid/content/Intent;
    move-result-object v2
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;
    move-result-object v3
    invoke-virtual {v3}, Ljava/util/UUID;->toString()Ljava/lang/String;
    move-result-object v3
    const-string v4, "nicoid_playlist_info_263"
    invoke-virtual {v2, v4, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
    const/high16 v4, 0x20020000
    invoke-virtual {v2, v4}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
    sput-object v0, Le/e/a/TabRoutes228;->pendingInfo263:Ljava/lang/String;
    sput-object v1, Le/e/a/TabRoutes228;->pendingTitle263:Ljava/lang/String;
    sput-object v3, Le/e/a/TabRoutes228;->pendingToken263:Ljava/lang/String;
    const/4 v1, 0x0
    sput-object v1, Le/e/a/TabRoutes228;->received263:Ljava/lang/ref/WeakReference;
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v4
    sput-wide v4, Le/e/a/TabRoutes228;->sent263:J
    :try_start
    invoke-virtual {p0, v2}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :try_end
    .catch Landroid/content/ActivityNotFoundException; {:try_start .. :try_end} :failed
    return-void
    :failed
    move-exception v0
    invoke-static {}, Le/e/a/TabRoutes228;->clear263()V
    :fallback
    invoke-virtual {p0, p1}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    return-void
.end method
.method private static clear263()V
    .registers 1
    const/4 v0, 0x0
    sput-object v0, Le/e/a/TabRoutes228;->pendingInfo263:Ljava/lang/String;
    sput-object v0, Le/e/a/TabRoutes228;->pendingTitle263:Ljava/lang/String;
    sput-object v0, Le/e/a/TabRoutes228;->pendingToken263:Ljava/lang/String;
    sput-object v0, Le/e/a/TabRoutes228;->received263:Ljava/lang/ref/WeakReference;
    return-void
.end method
.method private static receive263(Landroid/app/Activity;Landroid/content/Intent;)Z
    .registers 5
    sget-object v0, Le/e/a/TabRoutes228;->pendingToken263:Ljava/lang/String;
    if-eqz v0, :miss
    if-eqz p1, :miss
    invoke-static {p0}, Le/e/a/TabRoutes228;->listPopupInfo253(Landroid/app/Activity;)Z
    move-result v1
    if-eqz v1, :miss
    const-string v1, "nicoid_playlist_info_263"
    invoke-virtual {p1, v1}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v2
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :miss
    invoke-virtual {p1, v1}, Landroid/content/Intent;->removeExtra(Ljava/lang/String;)V
    new-instance v1, Ljava/lang/ref/WeakReference;
    invoke-direct {v1, p0}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
    sput-object v1, Le/e/a/TabRoutes228;->received263:Ljava/lang/ref/WeakReference;
    const/4 v0, 0x1
    return v0
    :miss
    const/4 v0, 0x0
    return v0
.end method
.method private static deliver263(Landroid/app/Activity;)V
    .registers 7
    sget-object v0, Le/e/a/TabRoutes228;->pendingInfo263:Ljava/lang/String;
    if-eqz v0, :end
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v1
    sget-wide v3, Le/e/a/TabRoutes228;->sent263:J
    sub-long/2addr v1, v3
    const-wide/16 v3, 0x1194
    cmp-long v1, v1, v3
    if-ltz v1, :fresh
    invoke-static {}, Le/e/a/TabRoutes228;->clear263()V
    return-void
    :fresh
    sget-object v1, Le/e/a/TabRoutes228;->received263:Ljava/lang/ref/WeakReference;
    if-nez v1, :received
    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
    move-result-object v1
    invoke-static {p0, v1}, Le/e/a/TabRoutes228;->receive263(Landroid/app/Activity;Landroid/content/Intent;)Z
    move-result v1
    if-eqz v1, :end
    goto :open
    :received
    invoke-virtual {v1}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v1
    if-ne v1, p0, :end
    :open
    sget-object v1, Le/e/a/TabRoutes228;->pendingTitle263:Ljava/lang/String;
    invoke-static {}, Le/e/a/TabRoutes228;->clear263()V
    const/4 v2, 0x1
    invoke-static {p0, v0, v1, v2}, Le/e/a/VideoTabInlineController248;->open(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;I)Z
    move-result v2
    if-nez v2, :end
    invoke-static {p0}, Le/e/a/TabRoutes228;->noticePopupInfo253(Landroid/content/Context;)V
    :end
    return-void
.end method
"""

def media(tree):
    path=tree/'androidx/media3'
    for f in path.rglob('*.smali'):
        if f.stem in ('MediaLibraryInfo','ExoPlayerImpl','MediaMetricsListener','Util') and '1.11.1' in f.read_text():
            f.write_text(f.read_text().replace('1.11.1','1.11.2').replace('0x3c42a7d4','0x3c42abbc'))
        if f.stem in ('AudioTrackPositionTracker','AudioTimestampPoller','AudioTimestampPoller$AudioTimestampWrapper'):
            import shutil
            shutil.copyfile(P(__file__).parent/'audio'/f.name,f)
plans={'nicoid/helpers.mpe':{'BulkVideoActions215':active,'MenuOptions119':queue,'SelectionD4':selection,'AppBarPlacement202':controller,'BulkSelection':mode,'VideoTabInlineController248':inline,'PlaylistQueueD6':playlist,'TabRoutes228':routes},'nicoid/material-slider.mpe':{'SelectionGlass291':glass},'nicoid/helpers-media3.mpe':dict.fromkeys(['MediaLibraryInfo','ExoPlayerImpl','MediaMetricsListener','Util','AudioTrackPositionTracker','AudioTimestampPoller','AudioTimestampPoller$AudioTimestampWrapper'])}
with tempfile.TemporaryDirectory() as td,zipfile.ZipFile(base) as z:
    t=P(td)
    manifest='META-INF/MANIFEST.MF'
    repl={manifest:replace(z.read(manifest),b'\r\nVersion: 2.6.2\r\n',b'\r\nVersion: '+version.encode()+b'\r\n')}
    for entry,edits in plans.items():
        slab=t/P(entry).name
        tree=t/slab.stem
        slab.write_bytes(z.read(entry))
        dex('baksmali','d','-a','28','-j','4',slab,'-o',tree)
        if 'media3' in entry:media(tree)
        else:
            for name,fn in edits.items():edit(tree,name,fn)
        dex('smali','a','-a','28','-j','1',tree,'-o',slab)
        data=repl[entry]=slab.read_bytes()
        refs=struct.unpack_from('<I',data,88)[0]
        assert 65536-refs>=8192
        print(entry,refs,'refs',65536-refs,'free')
        check=t/(tree.name+'check')
        dex('baksmali','d','-a','28','-j','4',slab,'-o',check)
        files=lambda root:{f.relative_to(root) for f in root.rglob('*.smali')}
        assert files(tree)==files(check)
        for f in files(tree):
            if f.stem not in edits:assert (tree/f).read_bytes()==(check/f).read_bytes(),f
        if 'MenuOptions119' in edits:
            ui=check/'e/e/a'
            assert '->afterQueue263' in (ui/'MenuOptions119.smali').read_text()
            assert '->selection263' in (ui/'BulkSelection.smali').read_text()
    # Both Morphe loaders authenticate the embedded Material extension.
    mat='nicoid/material-slider.mpe'
    old=hashlib.sha256(z.read(mat)).hexdigest()
    new=hashlib.sha256(repl[mat]).hexdigest()
    assert len(repl[mat])<=len(z.read(mat))==885052
    cls='app/nicoid/patches/MaterialPilotExtension.class'
    repl[cls]=replace(z.read(cls),old.encode(),new.encode())
    root=t/'root.dex'
    root.write_bytes(z.read('classes.dex'))
    dex('baksmali','d','-a','26',root,'-o',t/'root')
    file=t/'root'/(cls[:-6]+'.smali')
    assert file.read_text().count(old)==2
    file.write_text(file.read_text().replace(old,new))
    dex('smali','a','-a','26','-j','1',t/'root','-o',root)
    repl['classes.dex']=root.read_bytes()
    assert new.encode() in repl['classes.dex'] and old.encode() not in repl['classes.dex']
    print('Material SHA-256',new)
    with zipfile.ZipFile(out,'w') as w:
        for info in z.infolist():w.writestr(copy.copy(info),repl.get(info.filename,z.read(info.filename)),compresslevel=9)
    with zipfile.ZipFile(out) as w:
        assert w.testzip() is None and w.namelist()==z.namelist()
        assert {n for n in z.namelist() if w.read(n)!=z.read(n)}==set(repl)
    print(out.name,hashlib.sha256(out.read_bytes()).hexdigest())
