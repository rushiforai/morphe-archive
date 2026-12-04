"""Exact dev.4 bytecode insertion anchors. No changes to original branch targets."""
import re
METER="Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;"
ADAPT="Landroidx/media3/exoplayer/trackselection/AdaptiveTrackSelection;"
OWNER="Le/e/a/FlatUi191;"
METER_SIG="onTransferEnd(Landroidx/media3/datasource/DataSource;Landroidx/media3/datasource/DataSpec;Z)V"
ADAPT_SIG="updateSelectedTrack(JJJLjava/util/List;[Landroidx/media3/exoplayer/source/chunk/MediaChunkIterator;)V"
SAMPLE="    invoke-virtual {p3, v2, p1}, Landroidx/media3/exoplayer/upstream/SlidingPercentile;->addSample(IF)V"
COMPARE="    cmp-long p1, p3, p1\n\n    if-ltz p1, :cond_6"
THRESHOLD="startupThreshold235(JJIIILandroidx/media3/exoplayer/trackselection/AdaptiveTrackSelection;J)J"
def replace_once(raw,before,after):
    if raw.count(before)!=1:raise ValueError("Missing or ambiguous hook: "+before)
    return raw.replace(before,after,1)
def meter_body(body):
    if ".registers 14\n" not in body:raise ValueError("Unexpected meter registers")
    return replace_once(body,SAMPLE,SAMPLE+"\n\n    invoke-direct {p0}, "+METER+"->earlySample235()V")
def adaptive_body(body):
    if ".registers 16\n" not in body:raise ValueError("Unexpected ABR registers")
    # p0 is physical v7. At the existing startup-buffer comparison, v0/v1
    # (next chunk duration) and v5/v6 (temporary booleans) are dead.
    # Preserve v2/v3 (allocated), v4 (last queued format), p3..p8 and receiver.
    # Pack exact arguments into v0..p2 without adding registers or labels.
    before=body.index(COMPARE)
    if "->minDurationForQualityIncreaseUs(JJ)J" not in body[:before] or "->maxDurationForQualityDecreaseUs:J" not in body[before:]:
        raise ValueError("Unexpected ABR control flow")
    call=("    move-wide v0, p1\n\n    move v5, p7\n\n    move v6, p8\n\n"
          "    move-wide p1, p5\n\n    invoke-static/range {v0 .. v9}, "+ADAPT+"->"+THRESHOLD+
          "\n\n    move-result-wide p1\n\n"+COMPARE)
    return replace_once(body,COMPARE,call)
def icon_body(body):
    reg=re.search(r"(?m)^    \.registers \d+$",body)
    if not reg or body.count("Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V")!=2:
        raise ValueError("Unexpected player icon ABI")
    return body[:reg.end()]+"\n\n    invoke-static/range {p0 .. p1}, "+OWNER+"->iconState235(Landroid/view/View;Ljava/lang/String;)V"+body[reg.end():]
