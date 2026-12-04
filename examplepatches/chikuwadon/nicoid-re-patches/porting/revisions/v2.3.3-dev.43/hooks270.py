"""Fail-closed exact smali hooks, only for the pinned dev.42 MPP."""
import re
P="Le/e/a/Playback214;"
Q="Le/e/a/Quality195;"
C="Le/e/a/CastControls218;"
V="Le/e/a/Media3VideoPlayer;"
def once(body,old,new):
    if body.count(old)!=1:raise ValueError("Unexpected hook: "+old)
    return body.replace(old,new,1)
def outputs(body):
    anchor="    invoke-virtual {v0, p3}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z"
    ctor="    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V"
    first=re.search(re.escape(ctor)+r"\n(?:\n|    \.line [0-9]+\n)*"+re.escape(anchor),body)
    matches=re.findall(r"(?m)^    if-nez p0, (:[a-zA-Z0-9_]+)$",body)
    if not first or body.count(anchor)!=2 or body.count(ctor)!=1 or len(matches)!=1 or body.count("->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;")!=1 or body.count(C+"->outputs(")!=1:
        raise ValueError("Unexpected HLS variant inventory")
    # The second identical add is inside the available-variant loop.
    # Guard only the first add, while p0 still holds the original model.
    return body[:first.end()]+"\n\n    invoke-static {p0}, "+P+"->auto270(Ljava/lang/Object;)Z\n\n    move-result v1\n\n    if-eqz v1, "+matches[0]+body[first.end():]
def select(body):
    anchor="    invoke-static {p0}, "+P+"->manual(Ljava/lang/Object;)V"
    return once(body,anchor,"    invoke-static {p1}, "+P+"->auto270(Ljava/lang/Object;)Z\n\n    move-result v0\n\n    if-eqz v0, :fixed270\n\n    const/4 v0, 0x0\n\n    sput-object v0, Le/e/a/ModernControls;->selectedVideo:Ljava/lang/String;\n\n    return v0\n\n    :fixed270\n"+anchor)
def change(body):
    m=re.search(r"(?m)^    if-nez p2, :[a-zA-Z0-9_]+\n(?:\n|    \.line [0-9]+\n)*    const/4 p2, 0x0\n(?:\n|    \.line [0-9]+\n)*    goto(?:/16)? (:[a-zA-Z0-9_]+)",body)
    if not m or body.count("->select(Ljava/lang/Object;Ljava/lang/Object;)Z")!=1:raise ValueError("Unexpected legacy quality choice mapping")
    end=re.search(r"(?m)^    "+re.escape(m.group(1))+r"\s*$",body[m.end():])
    if not end:raise ValueError("Missing mapping destination")
    segment=body[m.start():m.end()+end.start()]
    if "const/4 p2, 0x3" not in segment or "const/4 p2, 0x4" not in segment:raise ValueError("Unexpected old menu values")
    # Original mapping has only local branches and no catch boundaries.
    if ":try_" in segment or ".catch" in segment:raise ValueError("Mapping crosses catch boundary")
    # The old join is referenced only by the removed menu branches.
    # Remove its declaration as well, but reject any surviving reference.
    join=m.group(1)
    split=m.end()+end.start()
    decl=re.match(r"    "+re.escape(join)+r"[ \t]*\n",body[split:])
    if not decl:raise ValueError("Missing exact mapping join declaration")
    prefix,suffix=body[:m.start()],body[split+decl.end():]
    token=r"(?<![\w$])"+re.escape(join)+r"(?![\w$])"
    if re.search(token,prefix+suffix):raise ValueError("Menu join has an external reference")
    return prefix+"    invoke-static {p2}, "+P+"->menuMode270(I)I\n\n    move-result p2\n\n"+suffix
def pick(body):
    if body.count(C+"->fixed(")!=1 or body.count(P+"->pickVideo(")!=1 or body.count(P+"->choose(")!=1:raise ValueError("Unexpected Cast selection")
    return """.method public static pickVideo(Ljava/lang/Object;Lorg/json/JSONArray;I)Ljava/lang/String;
    .registers 4
    invoke-static {p0}, Le/e/a/CastControls218;->fixed(Ljava/lang/Object;)I
    move-result v0
    if-lez v0, :local270
    invoke-static {p1, v0}, Le/e/a/Playback214;->choose(Lorg/json/JSONArray;I)Ljava/lang/String;
    move-result-object v0
    return-object v0
    :local270
    invoke-static {p0, p1, p2}, Le/e/a/Playback214;->pick270(Ljava/lang/Object;Lorg/json/JSONArray;I)Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method"""
def dialog(body,popup):
    # Exact dev.42 DEX invoke operands: popup 0x2750 (v0,v5,v7,v2),
    # normal 0x1970 (v0,v7,v9,v1). Each method has one choice call.
    labels="v5" if popup else "v7"
    index="v7" if popup else "v9"
    listener="v2" if popup else "v1"
    anchor="    invoke-virtual {v0, "+labels+", "+index+", "+listener+"}, Landroid/app/AlertDialog$Builder;->setSingleChoiceItems([Ljava/lang/CharSequence;ILandroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;"
    helper="popupIndex270" if popup else "normalIndex270"
    if body.count("->setSingleChoiceItems(")!=1 or (".registers 14" if popup else ".registers 16") not in body:
        raise ValueError("Unexpected quality dialog ABI")
    return once(body,anchor,"    if-nez p1, :nonquality270\n\n    invoke-static {"+labels+"}, "+P+"->labels270([Ljava/lang/String;)[Ljava/lang/String;\n\n    move-result-object "+labels+"\n\n    invoke-static {p0, "+index+"}, "+P+"->"+helper+"(Ljava/lang/Object;I)I\n\n    move-result "+index+"\n\n    :nonquality270\n"+anchor)
def settings(body):
    return once(body,"    return-void","    invoke-static {p0}, "+P+"->installAuto270(Landroid/preference/PreferenceActivity;)V\n\n    return-void")
def player(body):
    m=re.search(r"(?m)^    invoke-interface \{v0, (?:p1|v5)\}, Landroidx/media3/exoplayer/ExoPlayer;->setMediaSource\(Landroidx/media3/exoplayer/source/MediaSource;\)V$",body)
    if not m or body.count("->prepare()V")!=1:raise ValueError("Unexpected player source ABI")
    return body[:m.end()]+"\n\n    invoke-static {v0}, "+V+"->resetVideo270(Landroidx/media3/exoplayer/ExoPlayer;)V"+body[m.end():]
RESET="""
.method private static resetVideo270(Landroidx/media3/exoplayer/ExoPlayer;)V
    .registers 3
    invoke-interface {p0}, Landroidx/media3/exoplayer/ExoPlayer;->getTrackSelectionParameters()Landroidx/media3/common/TrackSelectionParameters;
    move-result-object v0
    invoke-virtual {v0}, Landroidx/media3/common/TrackSelectionParameters;->buildUpon()Landroidx/media3/common/TrackSelectionParameters$Builder;
    move-result-object v0
    const/4 v1, 0x2
    invoke-virtual {v0, v1}, Landroidx/media3/common/TrackSelectionParameters$Builder;->clearOverridesOfType(I)Landroidx/media3/common/TrackSelectionParameters$Builder;
    move-result-object v0
    invoke-virtual {v0}, Landroidx/media3/common/TrackSelectionParameters$Builder;->build()Landroidx/media3/common/TrackSelectionParameters;
    move-result-object v0
    invoke-interface {p0, v0}, Landroidx/media3/exoplayer/ExoPlayer;->setTrackSelectionParameters(Landroidx/media3/common/TrackSelectionParameters;)V
    return-void
.end method
"""
def restore_cache(body):
    if ".registers 8" not in body or body.count("->findRow246(")!=1 or body.count("->selectionMatches257(")!=1:raise ValueError("Unexpected cache restore ABI")
    anchor="    const/4 v0, 0x0"
    guard="""    if-eqz p2, :snapshot270
    array-length v0, p2
    const/4 v1, 0x3
    if-ne v0, v1, :snapshot270
    const/4 v1, 0x0
    aget-object v2, p2, v1
    if-eqz v2, :index270
    instance-of v2, v2, Ljava/lang/String;
    if-eqz v2, :invalid270
    :index270
    const/4 v1, 0x1
    aget-object v2, p2, v1
    instance-of v2, v2, Ljava/lang/Integer;
    if-eqz v2, :invalid270
    const/4 v1, 0x2
    aget-object v2, p2, v1
    instance-of v2, v2, Ljava/lang/Integer;
    if-nez v2, :snapshot270
    :invalid270
    const/4 v0, 0x0
    return v0
    :snapshot270
"""
    return once(body,anchor,guard+anchor)
def test():
    add="    invoke-virtual {v0, p3}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z"
    ctor="    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V"
    sample=ctor+"\n\n"+add+"\n    if-nez p0, :done\n    invoke-virtual {p0, p1}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;\n"+add+"\n    invoke-static {p0, p1, p2, p3}, "+C+"->outputs(Ljava/lang/Object;Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONArray;"
    out=outputs(sample)
    assert out.count(add)==2 and out.count("->auto270(")==1
    assert out.index("if-eqz v1, :done")<out.rindex(add)
    for bad in (sample.replace("if-nez p0","if-eqz p0"), sample.replace(ctor,""), sample+"\n"+add):
        try:outputs(bad)
        except ValueError:pass
        else:raise AssertionError("Accepted unexpected HLS path")
    choice="    if-nez p2, :cond_3c\n\n    const/4 p2, 0x0\n\n    goto :goto_41\n    :cond_3c\n    const/4 p2, 0x3\n    const/4 p2, 0x4\n    :goto_41\n    invoke-static {v9, v2}, "+Q+"->select(Ljava/lang/Object;Ljava/lang/Object;)Z"
    out=change(choice)
    assert "menuMode270(I)I" in out and "const/4 p2, 0x4" not in out
    assert ":goto_41" not in out
    try:change("    goto :goto_41\n"+choice)
    except ValueError:pass
    else:raise AssertionError("Accepted external reference to removed join")
    # Preserve the following instruction and all remaining catch boundaries.
    catch_choice="    :try_start\n"+choice+"\n    :try_end\n    .catch Ljava/lang/Exception; {:try_start .. :try_end} :handler\n    :handler\n    return-void"
    patched=change(catch_choice)
    assert patched.startswith("    :try_start\n") and patched.endswith(catch_choice[catch_choice.index("\n    :try_end"):])

    assert "clearOverridesOfType(I)" in RESET and "const/4 v1, 0x2" in RESET
    for popup,regs,operands,labels,index in ((True,14,"v0, v5, v7, v2","v5","v7"),(False,16,"v0, v7, v9, v1","v7","v9")):
        original=".registers "+str(regs)+"\n    invoke-virtual {"+operands+"}, Landroid/app/AlertDialog$Builder;->setSingleChoiceItems([Ljava/lang/CharSequence;ILandroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;"
        patched=dialog(original,popup)
        assert "invoke-static {"+labels+"}, "+P+"->labels270" in patched
        assert "move-result-object "+labels in patched and "move-result "+index in patched
        assert "if-nez p1, :nonquality270" in patched
        assert original.splitlines()[1] in patched
        try:dialog(original,not popup)
        except ValueError:pass
        else:raise AssertionError("Accepted swapped dialog ABI")
    print("PASS quality hook positive and negative controls")
if __name__=="__main__":test()
