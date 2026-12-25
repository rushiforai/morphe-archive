"""Apply the dev.5 selection layout and playlist storage changes to a dev.4 helper disassembly.
Usage: python apply.py <helpers-smali-root> <pinned-dev4-tools-dir>
Only the two product classes are compiled into the overlay; Signatures.java is never shipped.
"""
import hashlib, json, pathlib, shutil, subprocess, sys, tempfile
from pathlib import Path
here=Path(__file__).resolve().parent
tree,tools=[Path(x).resolve() for x in sys.argv[1:]]
ui=tree/'e/e/a'
def run(*args): subprocess.run([str(x) for x in args],check=True)
def one(s,old,new,count=1):
    if s.count(old)!=count: raise ValueError(('base mismatch',old,s.count(old),count))
    return s.replace(old,new)
def method(n,prefix,op):
    f=ui/(n+'.smali');s=f.read_text()
    start=s.index('.method '+prefix);end=s.index('.end method',start)
    f.write_text(s[:start]+op(s[start:end])+s[end:])
def inset(s):
    # If the common host drops out (e.g. live Glass OFF), use the same old-owner
    # cleanup as a missing screen, rather than returning with negative margins.
    s=one(s,'if-nez v3, :cond_10\n\n    return v2','if-nez v3, :cond_10\n\n    const/4 v0, 0x0')
    anchor='check-cast v0, Landroid/view/ViewGroup;'
    s=one(s,anchor,anchor+'''
    # Reject undersized/unmeasured windows BEFORE assigning bands or touching
    # margins. The previously owned list is restored by the usual path below.
    if-eqz v0, :eligibleD5
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getHeight()I
    move-result v1
    div-int/lit8 v1, v1, 0x2
    if-lt v2, v1, :eligibleD5
    move-object v0, v8
    :eligibleD5
    # p3 now holds the REAL spacer to return on successful / unchanged layout.
    # The original (configured/measured pixel) tab height is still in v2,
    # including for fallback, resize/fullscreen and exception exits.
    move/16 p3, v9
    invoke-static {v0}, Le/e/a/SelectionSurface263;->selected(Landroid/view/View;)Z
    move-result v1
    if-eqz v1, :normalTabsD5
    invoke-static {v0, v3}, Le/e/a/PlaylistGlassD4;->owned(Landroid/view/View;Landroid/view/View;)Z
    move-result v1
    if-nez v1, :normalTabsD5
    move/16 p3, v2
    const/4 v14, 0x0
    const/4 v15, 0x0
    :normalTabsD5''')
    return one(s,'return v9','return p3',2)
method('UiDialogs','public static glassTabInset33(',inset)
method('BulkSelection','static install(',lambda s:one(s,'invoke-virtual {v7, v6}, Landroid/view/ViewGroup;->removeView','invoke-static {v6}, Le/e/a/SelectionSurface263;->clear(Landroid/view/View;)V\n\n    invoke-virtual {v7, v6}, Landroid/view/ViewGroup;->removeView'))
method('LocalPlaylists','static synthetic lambda$10(',lambda s:one(s,'invoke-virtual {p3, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;','invoke-static {p3, v3, v4}, Le/e/a/PlaylistLength263;->put(Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONObject;'))
def bulk(s):
    a=s.index('    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty',s.index('->length263:'))
    b=s.index('    iget-wide v12, v11',a)
    return s[:a]+'''    const-string v13, "length"
    invoke-static {v4, v13, v12}, Le/e/a/PlaylistLength263;->put(Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONObject;

'''+s[b:]
method('PlaylistDates262','static bulk(',bulk)
method('LocalPlaylists$Page','render()V',lambda s:one(s,'invoke-static {v5, v6}, Le/e/a/PlaylistDates262;->recover','invoke-static {v1}, Le/e/a/PlaylistLength263;->queue(Le/e/a/LocalPlaylists$Page;)V\n\n    invoke-static {v5, v6}, Le/e/a/PlaylistDates262;->recover'))
with tempfile.TemporaryDirectory() as tmp:
    t=Path(tmp);c=t/'classes';dex=t/'dex';sm=t/'smali';c.mkdir();dex.mkdir()
    jar=tools/'deps/api28.jar';h=Path(shutil.which('java')).resolve().parents[1]
    run('java','-jar',tools/'deps/ecj.jar','-proc:none','-nowarn','-1.8','-classpath',jar,'-d',c,here/'Signatures.java',here/'SelectionSurface263.java',here/'PlaylistLength263.java')
    names=['SelectionSurface263','PlaylistLength263']
    run('java','-cp',tools/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--lib',jar,'--lib',h,'--output',dex,*[c/'e/e/a'/(x+'.class') for x in names])
    run('java','-cp',str(tools/'new/*'),'com.android.tools.smali.baksmali.Main','d','-a','28',dex/'classes.dex','-o',sm)
    result=sorted(x.stem for x in sm.rglob('*.smali'))
    if result!=sorted(names): raise ValueError(result)
    for n in names: shutil.copyfile(sm/'e/e/a'/(n+'.smali'),ui/(n+'.smali'))
print('Applied dev.5 UI/playlist; add Le/e/a/PlaylistLength263; to runtime inventory')
