"""Exact dev.43 quality hooks; no broad bytecode matching."""
import re
P="Le/e/a/Playback214;"
Q="Le/e/a/Quality195;"
D="Landroidx/media3/exoplayer/trackselection/DefaultTrackSelector;"
T="Landroidx/media3/common/TrackSelectionParameters;"
SIG="selectVideoTrack(Landroidx/media3/exoplayer/trackselection/MappingTrackSelector$MappedTrackInfo;[[[I[ILandroidx/media3/exoplayer/trackselection/DefaultTrackSelector$Parameters;Ljava/lang/String;)Landroid/util/Pair;"
def once(body,a,b):
    if body.count(a)!=1:raise ValueError("Unexpected hook "+a)
    return body.replace(a,b,1)
def outputs(body):
    pattern=r"(?m)^    invoke-static \{p0\}, "+re.escape(P)+r"->auto270\(Ljava/lang/Object;\)Z\n\s*\n?    move-result v1\n\s*\n?    if-eqz v1, (:[a-zA-Z0-9_]+)\n"
    hits=list(re.finditer(pattern,body))
    if len(hits)!=1:raise ValueError("Unexpected dev.43 variant guard")
    h=hits[0];label=h.group(1)
    if body.count("->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;")!=1 or not re.search(r"(?m)^    if-nez p0, "+re.escape(label)+r"$",body[h.end():]):
        raise ValueError("Cache exclusion changed")
    return body[:h.start()]+body[h.end():]
def selection(body):
    if body.count(P+"->auto270(")!=1 or body.count(P+"->manual(")!=1:raise ValueError("Unexpected quality selection")
    return """.method public static select(Ljava/lang/Object;Ljava/lang/Object;)Z
    .registers 3
    invoke-static {p0, p1}, Le/e/a/Playback214;->select271(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v0
    return v0
.end method"""
def normal(body):
    return once(body,"    invoke-virtual {v1, v2}, Landroid/preference/ListPreference;->setEntries([Ljava/lang/CharSequence;)V","    invoke-static {v1, v2}, "+P+"->normalEntries271(Landroid/preference/ListPreference;[Ljava/lang/CharSequence;)V")
def settings(body):
    return once(body,P+"->installAuto270(Landroid/preference/PreferenceActivity;)V",P+"->installAuto271(Landroid/preference/PreferenceActivity;)V")
def initial(body):
    header=".method public static initial(Ljava/lang/Object;Ljava/lang/Object;)V"
    if not body.startswith(header) or P+"->selector(" not in body:raise ValueError("Unexpected initial")
    legacy=once(body,header,".method public static initialLegacy271(Ljava/lang/Object;Ljava/lang/Object;)V")
    wrapper=header+"""
    .registers 2
    invoke-static {p0, p1}, Le/e/a/Playback214;->initial271(Ljava/lang/Object;Ljava/lang/Object;)V
    return-void
.end method"""
    return legacy+"\n\n"+wrapper
def video(body):
    header=".method protected "+SIG
    if not body.startswith(header) or body.count("->selectTracksForType(")!=1 or ".registers 9" not in body:raise ValueError("Unexpected selector ABI")
    original=once(body,header,".method protected "+SIG.replace("selectVideoTrack(","selectVideoTrackBase271(",1))
    wrapper=header+"""
    .registers 7
    invoke-virtual/range {p0 .. p5}, """+D+"->"+SIG.replace("selectVideoTrack(","selectVideoTrackBase271(",1)+"""
    move-result-object v0
    invoke-static {v0, p4}, """+P+"->fixedDefinition271(Landroid/util/Pair;"+T+""")Landroid/util/Pair;
    move-result-object v0
    return-object v0
.end method"""
    return original+"\n\n"+wrapper
def test():
    fixture="    invoke-static {p0}, "+P+"->auto270(Ljava/lang/Object;)Z\n\n    move-result v1\n\n    if-eqz v1, :cond_58\n\n    if-nez p0, :cond_58\n    invoke-virtual {p3, v2}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;\n"
    assert "->auto270(" not in outputs(fixture) and "if-nez p0, :cond_58" in outputs(fixture)
    for bad in (fixture.replace("if-nez p0","if-nez v1"),fixture+fixture):
        try:outputs(bad)
        except ValueError:pass
        else:raise AssertionError("unexpected guard accepted")
    assert "normalEntries271" in normal("    invoke-virtual {v1, v2}, Landroid/preference/ListPreference;->setEntries([Ljava/lang/CharSequence;)V")
    print("PASS exact quality hooks")
if __name__=="__main__":test()
