.method private static startupThreshold235(JJIIILandroidx/media3/exoplayer/trackselection/AdaptiveTrackSelection;J)J
    .registers 16

    const/4 v0, 0x1

    if-ne p6, v0, :cond_0

    const-wide v0, -0x7fffffffffffffffL    # -4.9E-324

    cmp-long v0, p8, v0

    if-nez v0, :cond_0

    invoke-virtual {p7, p4}, Landroidx/media3/exoplayer/trackselection/AdaptiveTrackSelection;->getFormat(I)Landroidx/media3/common/Format;

    move-result-object v0

    invoke-virtual {p7, p5}, Landroidx/media3/exoplayer/trackselection/AdaptiveTrackSelection;->getFormat(I)Landroidx/media3/common/Format;

    move-result-object v1

    iget-object v2, v0, Landroidx/media3/common/Format;->sampleMimeType:Ljava/lang/String;

    invoke-static {v2}, Landroidx/media3/common/MimeTypes;->isVideo(Ljava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_0

    iget-object v2, v1, Landroidx/media3/common/Format;->sampleMimeType:Ljava/lang/String;

    invoke-static {v2}, Landroidx/media3/common/MimeTypes;->isVideo(Ljava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_0

    iget v0, v0, Landroidx/media3/common/Format;->height:I

    iget v2, v1, Landroidx/media3/common/Format;->bitrate:I

    iget v1, v1, Landroidx/media3/common/Format;->height:I

    move-wide v3, p2

    iget v5, p7, Landroidx/media3/exoplayer/trackselection/AdaptiveTrackSelection;->playbackSpeed:F

    invoke-static/range {v0 .. v5}, Le/e/a/FlatUi191;->headroom235(IIIJF)Z

    move-result v0

    if-eqz v0, :cond_0

    const-wide/32 v0, 0x1e8480

    invoke-static {p0, p1, v0, v1}, Ljava/lang/Math;->min(JJ)J

    move-result-wide p0

    :cond_0
    return-wide p0
.end method
