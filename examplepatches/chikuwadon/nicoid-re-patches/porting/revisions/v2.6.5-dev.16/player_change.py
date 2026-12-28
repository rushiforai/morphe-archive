"""Dev16 playback UI helper-only native Smali deltas. Each verified anchor is exact once."""
from pathlib import Path
import re
OWNED=("PlayerIcons", "PlayerIcons$Icon","PlayerMotion308","AmbientLight$Toggle",
       "PopupControls193","VideoMiniPlayer","PopupReturnIcon223","CastControls218")
def once(text,old,new):
    if text.count(old)!=1: raise ValueError(f"expected unique anchor {text.count(old)}: {old[:140]}")
    return text.replace(old,new)
def method(text,header,fn):
    pat=r"(?ms)^\.method "+re.escape(header)+r"\n.*?^\.end method$"
    found=list(re.finditer(pat,text))
    if len(found)!=1:raise ValueError(f"{header}: {len(found)} matches")
    f=found[0];return text[:f.start()]+fn(f.group())+text[f.end():]
def pause_play(s):
    s=once(s,'    .line 60\n    const-string v2, "cast"','    invoke-static {p1, p0}, Le/e/a/PlayerOverlayMotion265;->drawSpecial(Landroid/graphics/Canvas;Le/e/a/PlayerIcons$Icon;)Z\n\n    move-result v2\n\n    if-eqz v2, :motion265_regular\n\n    goto/16 :goto_496\n\n    :motion265_regular\n    invoke-static {p1, p0}, Le/e/a/PlayerOverlayMotion265;->beginIcon(Landroid/graphics/Canvas;Le/e/a/PlayerIcons$Icon;)V\n\n    .line 60\n    const-string v2, "cast"')
    replacement='''    invoke-direct {p0}, Le/e/a/PlayerIcons$Icon;->scratch()Landroid/graphics/Path;

    move-result-object v2

    invoke-static {p0, p1, v2}, Le/e/a/PlaybackIconShadow265;->endpoint(Le/e/a/PlayerIcons$Icon;Landroid/graphics/Canvas;Landroid/graphics/Path;)V

    goto/16 :goto_496'''
    # Symbol dispatch names prove these are the actual pause+play cases.
    for symbol,line in [('pause',66),('play',65)]:
        # labels are normalized by exact unchanged baksmali owner; anchors are semantic.
        start=s.index(f', "{symbol}"',s.index('sparse-switch'))
        a=s.index(f'    .line {line}\n',start)+len(f'    .line {line}\n')
        b=s.index('    goto/16 :goto_496',a)+len('    goto/16 :goto_496')
        prior=s[a:b]
        if '0.42f' not in prior or '-0x56000000' not in prior:raise ValueError('unexpected shadow old branch')
        s=s[:a]+replacement+s[b:]
    return s
def morph(s):
    a=s.index('    :cond_9a\n')+len('    :cond_9a\n')
    b=s.index('    .line 83\n',a)
    if '0.42f' not in s[a:b]: raise ValueError("morph anchor")
    return s[:a]+'''    iget-object v4, v0, Le/e/a/PlayerMotion308;->path:Landroid/graphics/Path;

    iget-object v5, v0, Le/e/a/PlayerMotion308;->target:Landroid/graphics/drawable/Drawable;

    move/from16 v6, p3

    invoke-static/range {v1 .. v6}, Le/e/a/PlaybackIconShadow265;->motion(Landroid/graphics/Canvas;Landroid/graphics/Paint;ILandroid/graphics/Path;Landroid/graphics/drawable/Drawable;I)V

'''+s[b:]
def change_native(root):
    root=Path(root)
    base=root/'e/e/a' if (root/'e/e/a').is_dir() else root
    out={}
    for name in OWNED:
        p=base/(name+'.smali')
        s=p.read_text()
        if name=='PlayerIcons':
            s=method(s,'private static apply(Landroid/view/View;Ljava/lang/String;)V',lambda x:once(once(x,'    invoke-static/range {p0 .. p1}, Le/e/a/FlatUi191;->iconState235(Landroid/view/View;Ljava/lang/String;)V','    invoke-static/range {p0 .. p1}, Le/e/a/PlayerOverlayMotion265;->legacyFeedback(Landroid/view/View;Ljava/lang/String;)V'),'    iput-object v2, v1, Le/e/a/PlayerIcons$Icon;->owner:Ljava/lang/ref/WeakReference;','    iput-object v2, v1, Le/e/a/PlayerIcons$Icon;->owner:Ljava/lang/ref/WeakReference;\n\n    invoke-static {p0, p1}, Le/e/a/PlayerOverlayMotion265;->sync(Landroid/view/View;Ljava/lang/String;)V'))
        elif name=='PlayerIcons$Icon':
            s=method(s,'public draw(Landroid/graphics/Canvas;)V',pause_play)
            if '.method public isStateful()Z' in s or '.method protected onStateChange([I)Z' in s:raise ValueError('duplicate state')
            s+='''

.method public isStateful()Z
    .registers 2
    invoke-static {p0}, Le/e/a/PlayerOverlayMotion265;->hasRole(Le/e/a/PlayerIcons$Icon;)Z
    move-result v0
    return v0
.end method

.method protected onStateChange([I)Z
    .registers 3
    invoke-static {p0, p1}, Le/e/a/PlayerOverlayMotion265;->drawableState(Le/e/a/PlayerIcons$Icon;[I)Z
    move-result v0
    return v0
.end method
'''
        elif name=='PlayerMotion308':
            s=method(s,'glyphFrame(Landroid/graphics/Canvas;Landroid/graphics/Paint;II)Z',morph)
        elif name=='AmbientLight$Toggle':
            s=method(s,'showState(Z)V',lambda x:once(x,'    invoke-virtual {p0, p1}, Le/e/a/AmbientLight$Toggle;->setSelected(Z)V','    invoke-virtual {p0, p1}, Le/e/a/AmbientLight$Toggle;->setSelected(Z)V\n\n    invoke-static {p0, p1}, Le/e/a/PlayerOverlayMotion265;->ambientState(Landroid/view/View;Z)V'))
            s=method(s,'protected onDraw(Landroid/graphics/Canvas;)V',lambda x:once(once(x,'    .registers 7','    .registers 9'),'    invoke-static {v0, v1, v2, v3, v4}, Le/e/a/AmbientGlyph221;->draw(Landroid/graphics/Canvas;Landroid/graphics/Paint;III)V','    move-object v5, p0\n\n    iget v6, p0, Le/e/a/AmbientLight$Toggle;->accent:I\n\n    invoke-static/range {v0 .. v6}, Le/e/a/PlayerOverlayMotion265;->ambientDraw(Landroid/graphics/Canvas;Landroid/graphics/Paint;IIILandroid/view/View;I)V'))
            s=method(s,'protected onDetachedFromWindow()V',lambda x:once(x,'    invoke-super {p0}, Landroid/widget/ImageButton;->onDetachedFromWindow()V','    invoke-static {p0}, Le/e/a/PlayerOverlayMotion265;->closeView(Landroid/view/View;)V\n\n    invoke-super {p0}, Landroid/widget/ImageButton;->onDetachedFromWindow()V'))
            if '.method protected drawableStateChanged()V' in s:raise ValueError('duplicate drawable state')
            s+='''

.method protected drawableStateChanged()V
    .registers 1
    invoke-super {p0}, Landroid/widget/ImageButton;->drawableStateChanged()V
    invoke-static {p0}, Le/e/a/PlayerOverlayMotion265;->ambientPressed(Landroid/view/View;)V
    return-void
.end method
'''
        elif name=='PopupControls193':
            s=method(s,'update()V',lambda x:once(x,'    invoke-direct {v3, v0, v1}, Le/e/a/PlayerIcons$Icon;-><init>(Ljava/lang/String;Z)V','    invoke-direct {v3, v0, v1}, Le/e/a/PlayerIcons$Icon;-><init>(Ljava/lang/String;Z)V\n\n    invoke-static {v2, v0, v3}, Le/e/a/PlayerOverlayMotion265;->popupGlyph(Landroid/view/View;Ljava/lang/String;Le/e/a/PlayerIcons$Icon;)V'))
        elif name=='VideoMiniPlayer':
            s=method(s,'private static configureGlyph(Landroid/widget/Button;Landroid/graphics/drawable/Drawable;)V',lambda x:once(x,'    .line 157\n    :cond_3\n','    .line 157\n    :cond_3\n    invoke-static {p0, p1}, Le/e/a/PlayerOverlayMotion265;->miniGlyph(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;\n\n    move-result-object p1\n\n'))
        elif name=='PopupReturnIcon223':
            s=method(s,'public static apply(Landroid/widget/Button;)V',lambda x:once(x,'    invoke-direct {v3}, Le/e/a/PopupReturnIcon223;-><init>()V','    invoke-direct {v3}, Le/e/a/PopupReturnIcon223;-><init>()V\n\n    invoke-static {p0, v3}, Le/e/a/PlayerOverlayMotion265;->popupReturn(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;\n\n    move-result-object v3'))
        elif name=='CastControls218':
            def cast(x):
                x=once(x,'    invoke-static {p0}, Le/e/a/CastControls218;->current(Ljava/lang/Object;)Z\n\n    move-result v4','    invoke-static {p0}, Le/e/a/CastControls218;->current(Ljava/lang/Object;)Z\n\n    move-result v4\n\n    invoke-static {v1, v4}, Le/e/a/PlayerOverlayMotion265;->castState(Landroid/view/View;Z)V')
                return once(x,'    invoke-direct {v0, v7}, Le/e/a/CastControls218$Disconnect;-><init>(I)V','    invoke-direct {v0, v7}, Le/e/a/CastControls218$Disconnect;-><init>(I)V\n\n    invoke-static {v3, v0}, Le/e/a/PlayerOverlayMotion265;->castDisconnect(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;\n\n    move-result-object v0')
            s=method(s,'public static update(Ljava/lang/Object;)V',cast)
        out[p]=s
    for p,s in out.items():p.write_text(s)
apply=change_native
