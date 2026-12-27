"""Edit only pinned dev.3 helper class definitions (baksmali 3.0.10 API 28)."""
from pathlib import Path
import hashlib, sys
HERE=Path(__file__).resolve().parent
PINS={
'AmbientSettings$Editor':'18052f26cba5cff8b5206a05d9f91ddfb17d6d98580425d3452a3578ac3b2a0a',
'InfoSplitGlass265':'96d68845825f6a241531e0676bfceb7be64ac78178f709370184ee74a658691c',
'PlaylistVisualD2':'9ab409b4f7713e0272e7fb79206e83b99496bd1248fd47c7daae1e70019fdbe2',
'SelectionD4':'e01cfee76cd76c18537a6ad4d1e4bd1b0dc1c4800f81c7e05209ff502505913a',
'SelectionD4$Header':'2dc03746647ea9d5ac58e733c2b4c6b5e61e009f6b42731a43d125663c8d3a68'}
NEW=('ExpressiveControl264','MorphCommand264')
def apply(root):
    folder=Path(root)/'e/e/a'
    result={}
    if any((folder/(n+'.smali')).exists() for n in NEW): raise ValueError('addition already present')
    for name,pin in PINS.items():
        path=folder/(name+'.smali')
        data=path.read_bytes()
        if hashlib.sha256(data).hexdigest()!=pin: raise ValueError(name+': input differs')
        s=data.decode()
        def rep(old,new,n=1):
            nonlocal s
            if s.count(old)!=n: raise ValueError(name+': wrong anchor count '+old)
            s=s.replace(old,new)
        if name=='AmbientSettings$Editor':
            rep('    new-instance v0, Landroid/widget/CheckBox;\n\n','')
            rep('invoke-direct {v0, v1}, Landroid/widget/CheckBox;-><init>(Landroid/content/Context;)V',
                'invoke-static {v1}, Le/e/a/ExpressiveControl264;->check(Landroid/content/Context;)Landroid/widget/CheckBox;\n\n    move-result-object v0')
            # Use the factory's enabled/disabled/checked tint and icon state list, not a single accent.
            rep('    .line 261\n    iget-object p0, p0, Le/e/a/AmbientSettings$Editor;->tint:Landroid/content/res/ColorStateList;\n\n    invoke-virtual {v0, p0}, Landroid/widget/CheckBox;->setButtonTintList(Landroid/content/res/ColorStateList;)V\n\n','')
        elif name=='InfoSplitGlass265':
            rep('Le/e/a/PanelUi;->text(Landroid/content/Context;Ljava/lang/String;I)Landroid/widget/TextView;',
                'Le/e/a/ExpressiveControl264;->choice(Landroid/content/Context;Ljava/lang/String;I)Landroid/widget/TextView;')
            rep('    const/16 v12, 0x10\n\n    invoke-virtual {v9, v12}, Landroid/widget/TextView;->setGravity(I)V',
                '    const v12, 0x800013    # START | CENTER_VERTICAL\n\n    invoke-virtual {v9, v12}, Landroid/widget/TextView;->setGravity(I)V')
            start=s.index('    :goto_1b2\n')+len('    :goto_1b2\n')
            stop=s.index('    const/4 v5, 0x1\n',start)
            if 'InfoSplitGlass265;->ripple(Z)' not in s[start:stop]: raise ValueError('choice background changed')
            s=s[:start]+s[stop:]
        else:
            rep('Le/e/a/PlaylistVisualD2;->ripple(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;',
                'Le/e/a/ExpressiveControl264;->action(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;',2 if name.endswith('$Header') else 1)
        result[path]=s
    for n in NEW: result[folder/(n+'.smali')]=(HERE/(n+'.smali')).read_text()
    for path,body in result.items(): path.write_text(body)
if __name__=='__main__': apply(sys.argv[1])
