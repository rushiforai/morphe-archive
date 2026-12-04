.method private earlySample235()V
    .registers 10

    iget-wide v0, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->bitrateEstimate:J

    const-wide/32 v7, 0x16e360

    cmp-long v6, v0, v7

    if-gtz v6, :cond_0

    iget-wide v2, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->totalBytesTransferred:J

    const-wide/32 v7, 0x40000

    cmp-long v6, v2, v7

    if-ltz v6, :cond_0

    const-wide/32 v7, 0x80000

    cmp-long v6, v2, v7

    if-gez v6, :cond_0

    iget-wide v4, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->totalElapsedTimeMs:J

    const-wide/16 v7, 0x64

    cmp-long v6, v4, v7

    if-ltz v6, :cond_0

    const-wide/16 v7, 0x7d0

    cmp-long v6, v4, v7

    if-gez v6, :cond_0

    iget-object v6, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->slidingPercentile:Landroidx/media3/exoplayer/upstream/SlidingPercentile;

    const/high16 v7, 0x3f000000    # 0.5f

    invoke-virtual {v6, v7}, Landroidx/media3/exoplayer/upstream/SlidingPercentile;->getPercentile(F)F

    move-result v6

    invoke-static/range {v0 .. v6}, Le/e/a/FlatUi191;->estimate235(JJJF)J

    move-result-wide v2

    cmp-long v6, v2, v0

    if-eqz v6, :cond_0

    iput-wide v2, p0, Landroidx/media3/exoplayer/upstream/DefaultBandwidthMeter;->bitrateEstimate:J

    const-string v0, "nicoid-quality235"

    const-string v1, "early measured startup bandwidth"

    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    :cond_0
    return-void
.end method
