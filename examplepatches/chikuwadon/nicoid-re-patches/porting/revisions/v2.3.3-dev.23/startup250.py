"""Pinned cumulative hooks; reject any unexpected ABI."""
import re
METER="Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;"
ADAPT="Landroidx/media3/exoplayer/trackselection/AdaptiveTrackSelection;"
OWNER="Le/e/a/TabMotion241;"
PENDING="Le/e/a/SmoothTabRestore204$Pending;"
INIT="<init>(Landroid/content/Context;Ljava/util/Map;ILandroidx/media3/common/util/Clock;ZLandroidx/media3/exoplayer/upstream/DefaultBandwidthMeter$InitialBitrateSupplier;)V"
NETWORK="onNetworkTypeChanged(I)V"
TRANSFER="onTransferEnd(Landroidx/media3/datasource/DataSource;Landroidx/media3/datasource/DataSpec;Z)V"
THRESHOLD="startupThreshold235(JJIIILandroidx/media3/exoplayer/trackselection/AdaptiveTrackSelection;J)J"
def once(body,old,new):
    if body.count(old)!=1:raise ValueError("Unexpected startup anchor "+old)
    return body.replace(old,new,1)
def initial(body):
    return once(body,METER+"->getInitialBitrateEstimateForNetworkType(I)J",METER+"->cachedInitial250(I)J")
def transfer(body):
    anchor="    invoke-direct/range {v4 .. v9}, "+METER+"->maybeNotifyBandwidthSample(IJJ)V"
    if ".registers 14\n" not in body:raise ValueError("Unexpected transfer ABI")
    return once(body,anchor,"    invoke-direct {p0, v5}, "+METER+"->recordSample250(I)V\n\n"+anchor)
def threshold(body):
    body=once(body,"Le/e/a/FlatUi191;->headroom235(IIIJF)Z",OWNER+"->headroom250(IIIJF)Z")
    return once(body,"0x1e8480","0x7a120")
def retry(body):
    if ".registers 9\n" not in body or body.count("->page249(")!=1:raise ValueError("Unexpected pending ABI")
    return once(body,"    const-wide/16 v1, 0x4b","    iget-object v1, p0, "+PENDING+"->target:Ljava/lang/ref/WeakReference;\n\n    invoke-static {v1}, "+OWNER+"->retry250(Ljava/lang/ref/WeakReference;)J\n\n    move-result-wide v1")
def meter_methods():
    return """
.method private cachedInitial250(I)J
    .registers 7

    invoke-direct {p0, p1}, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->getInitialBitrateEstimateForNetworkType(I)J

    move-result-wide v2

    iget-object v0, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->initialBitrateSupplier:Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter$InitialBitrateSupplier;

    if-nez v0, :done250

    iget-object v0, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->context:Landroid/content/Context;

    move v1, p1

    invoke-static {v0, v1, v2, v3}, Le/e/a/TabMotion241;->cached250(Landroid/content/Context;IJ)J

    move-result-wide v2

    :done250
    return-wide v2
.end method

.method private recordSample250(I)V
    .registers 9

    iget-object v0, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->context:Landroid/content/Context;

    iget v1, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->networkType:I

    iget-wide v2, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->sampleBytesTransferred:J

    move v4, p1

    iget-wide v5, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->bitrateEstimate:J

    invoke-static/range {v0 .. v6}, Le/e/a/TabMotion241;->record250(Landroid/content/Context;IJIJ)V

    return-void
.end method
"""

def normalized_switch_labels(body):
    """Packed-switch rows are references, not label declarations."""
    label=re.compile(r"^[ \t]*(:[A-Za-z_][A-Za-z0-9_$]*)[ \t]*$")
    declared=[]
    references=[]
    packed=False
    for line in body.splitlines():
        stripped=line.strip()
        if stripped.startswith(".packed-switch "):
            if packed:raise ValueError("Nested packed switch")
            packed=True
            continue
        if stripped==".end packed-switch":
            if not packed:raise ValueError("Unexpected packed switch end")
            packed=False
            continue
        match=label.fullmatch(line)
        if match:
            (references if packed else declared).append(match[1])
        elif packed and stripped and not stripped.startswith("#"):
            raise ValueError("Unexpected packed switch entry "+stripped)
    if packed:raise ValueError("Unterminated packed switch")
    if len(declared)!=len(set(declared)):raise ValueError("Duplicate label declaration")
    if not set(references)<=set(declared):raise ValueError("Undeclared packed switch target")
    mapping={name:":stable_label_"+str(i) for i,name in enumerate(declared)}
    token=re.compile(r'"(?:\\.|[^"\\])*"|#[^\n]*|(?<![\w$])(?::[A-Za-z_][A-Za-z0-9_$]*)')
    return token.sub(lambda m:mapping.get(m[0],m[0]),body)

def compare_meter(want,actual,name,relocations,methods,debug_positions,compare_class):
    # The full strict comparator still checks every instruction, switch row,
    # branch relationship, field, method and literal after canonicalization.
    for sig,body in methods(want).items():
        want=want.replace(body,debug_positions(normalized_switch_labels(body)),1)
    for sig,body in methods(actual).items():
        actual=actual.replace(body,debug_positions(normalized_switch_labels(body)),1)
    compare_class(want,actual,name,relocations)
