.class final Landroidx/media3/exoplayer/audio/AudioTimestampPoller;
.super Ljava/lang/Object;
.source "AudioTimestampPoller.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;
    }
.end annotation


# static fields
.field private static final ERROR_POLL_INTERVAL_US:I = 0x7a120

.field private static final FAST_POLL_INTERVAL_US:I = 0x2710

.field private static final INITIALIZING_DURATION_US:I = 0x7a120

.field private static final MAX_AUDIO_TIMESTAMP_OFFSET_US:J = 0x4c4b40L

.field private static final MAX_DURATION_FOR_TIMESTAMP_RESET_US:J = 0x3938700L

.field private static final MAX_POSITION_DRIFT_ADVANCING_TIMESTAMP_US:J = 0x3e8L

.field private static final RESET_POLL_INTERVAL_US:I = 0x7530

.field private static final SLOW_POLL_INTERVAL_US:I = 0x989680

.field private static final STATE_ERROR:I = 0x4

.field private static final STATE_INITIALIZING:I = 0x0

.field private static final STATE_NO_TIMESTAMP:I = 0x3

.field private static final STATE_TIMESTAMP:I = 0x1

.field private static final STATE_TIMESTAMP_ADVANCING:I = 0x2

.field private static final WAIT_FOR_ADVANCE_DURATION_US:I = 0x1e8480


# instance fields
.field private final audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

.field private final clock:Landroidx/media3/common/util/Clock;

.field private final errorListener:Landroidx/media3/exoplayer/audio/AudioTrackPositionTracker$Listener;

.field private initialTimestampPositionFrames:J

.field private initialTimestampSystemTimeUs:J

.field private initializeSystemTimeUs:J

.field private lastResetPollSystemTimeUs:J

.field private lastTimestampSampleTimeUs:J

.field private remainingResetPollDurationUs:J

.field private sampleIntervalUs:J

.field private final sampleRate:I

.field private state:I


# direct methods
.method public constructor <init>(Landroid/media/AudioTrack;Landroidx/media3/exoplayer/audio/AudioTrackPositionTracker$Listener;Landroidx/media3/common/util/Clock;)V
    .registers 5

    .line 147
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 148
    new-instance v0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    invoke-direct {v0, p1}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;-><init>(Landroid/media/AudioTrack;)V

    iput-object v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    .line 149
    invoke-virtual {p1}, Landroid/media/AudioTrack;->getSampleRate()I

    move-result p1

    iput p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->sampleRate:I

    .line 150
    iput-object p2, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->errorListener:Landroidx/media3/exoplayer/audio/AudioTrackPositionTracker$Listener;

    .line 151
    iput-object p3, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->clock:Landroidx/media3/common/util/Clock;

    .line 152
    invoke-virtual {p0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->reset()V

    return-void
.end method

.method private checkTimestampIsPlausibleAndUpdateErrorState(JFJ)V
    .registers 16

    .line 390
    iget-object v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    invoke-virtual {v0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampSystemTimeUs()J

    move-result-wide v3

    .line 391
    invoke-direct/range {p0 .. p3}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->computeTimestampPositionUs(JF)J

    move-result-wide v0

    sub-long v5, v3, p1

    .line 392
    invoke-static {v5, v6}, Ljava/lang/Math;->abs(J)J

    move-result-wide v5

    const-wide/32 v7, 0x4c4b40

    cmp-long p3, v5, v7

    const/4 v9, 0x4

    if-lez p3, :cond_29

    .line 393
    iget-object v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->errorListener:Landroidx/media3/exoplayer/audio/AudioTrackPositionTracker$Listener;

    iget-object p3, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    .line 394
    invoke-virtual {p3}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampPositionFrames()J

    move-result-wide v1

    move-wide v5, p1

    move-wide v7, p4

    .line 393
    invoke-interface/range {v0 .. v8}, Landroidx/media3/exoplayer/audio/AudioTrackPositionTracker$Listener;->onSystemTimeUsMismatch(JJJJ)V

    .line 398
    invoke-direct {p0, v9}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->updateState(I)V

    goto :goto_4a

    :cond_29
    sub-long/2addr v0, p4

    .line 399
    invoke-static {v0, v1}, Ljava/lang/Math;->abs(J)J

    move-result-wide v0

    cmp-long p3, v0, v7

    if-lez p3, :cond_43

    .line 401
    iget-object v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->errorListener:Landroidx/media3/exoplayer/audio/AudioTrackPositionTracker$Listener;

    iget-object p3, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    .line 402
    invoke-virtual {p3}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampPositionFrames()J

    move-result-wide v1

    move-wide v5, p1

    move-wide v7, p4

    .line 401
    invoke-interface/range {v0 .. v8}, Landroidx/media3/exoplayer/audio/AudioTrackPositionTracker$Listener;->onPositionFramesMismatch(JJJJ)V

    .line 406
    invoke-direct {p0, v9}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->updateState(I)V

    goto :goto_4a

    .line 407
    :cond_43
    iget p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->state:I

    if-ne p1, v9, :cond_4a

    .line 408
    invoke-virtual {p0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->reset()V

    :cond_4a
    :goto_4a
    return-void
.end method

.method private computeTimestampPositionUs(JF)J
    .registers 12

    .line 369
    iget-object v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    .line 370
    invoke-virtual {v0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampPositionFrames()J

    move-result-wide v1

    iget-object v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    .line 371
    invoke-virtual {v0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampSystemTimeUs()J

    move-result-wide v3

    move-object v0, p0

    move-wide v5, p1

    move v7, p3

    .line 369
    invoke-direct/range {v0 .. v7}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->computeTimestampPositionUs(JJJF)J

    move-result-wide p0

    return-wide p0
.end method

.method private computeTimestampPositionUs(JJJF)J
    .registers 8

    .line 381
    iget p0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->sampleRate:I

    invoke-static {p1, p2, p0}, Landroidx/media3/common/util/Util;->sampleCountToDurationUs(JI)J

    move-result-wide p0

    sub-long/2addr p5, p3

    .line 384
    invoke-static {p5, p6, p7}, Landroidx/media3/common/util/Util;->getMediaDurationForPlayoutDuration(JF)J

    move-result-wide p2

    add-long/2addr p0, p2

    return-wide p0
.end method

.method private isTimestampAdvancingFromInitialTimestamp(JF)Z
    .registers 14

    .line 351
    iget-object v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    invoke-virtual {v0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampPositionFrames()J

    move-result-wide v0

    iget-wide v3, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initialTimestampPositionFrames:J

    cmp-long v0, v0, v3

    const/4 v1, 0x0

    if-lez v0, :cond_26

    .line 355
    iget-wide v5, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initialTimestampSystemTimeUs:J

    move-object v2, p0

    move-wide v7, p1

    move v9, p3

    .line 356
    invoke-direct/range {v2 .. v9}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->computeTimestampPositionUs(JJJF)J

    move-result-wide p0

    .line 362
    invoke-direct {v2, v7, v8, v9}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->computeTimestampPositionUs(JF)J

    move-result-wide p2

    sub-long/2addr p2, p0

    .line 364
    invoke-static {p2, p3}, Ljava/lang/Math;->abs(J)J

    move-result-wide p0

    const-wide/16 p2, 0x3e8

    cmp-long p0, p0, p2

    if-gez p0, :cond_26

    const/4 v1, 0x1

    :cond_26
    return v1
.end method

.method private shouldUseResetPollInterval()Z
    .registers 5

    .line 320
    iget-object v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    # invokes: Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->isExpectingTimestampFramePositionReset()Z
    invoke-static {v0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->access$000(Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;)Z

    move-result v0

    if-eqz v0, :cond_12

    iget-wide v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->remainingResetPollDurationUs:J

    const-wide/16 v2, 0x0

    cmp-long p0, v0, v2

    if-lez p0, :cond_12

    const/4 p0, 0x1

    goto :goto_13

    :cond_12
    const/4 p0, 0x0

    :goto_13
    return p0
.end method

.method private updateResetPollTimer(J)Z
    .registers 13

    .line 333
    invoke-direct {p0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->shouldUseResetPollInterval()Z

    move-result v0

    const/4 v1, 0x0

    const-wide v2, -0x7fffffffffffffffL    # -4.9E-324

    const-wide/16 v4, 0x0

    if-nez v0, :cond_13

    .line 334
    iput-wide v4, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->remainingResetPollDurationUs:J

    .line 335
    iput-wide v2, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->lastResetPollSystemTimeUs:J

    goto :goto_34

    .line 338
    :cond_13
    iget-wide v6, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->lastResetPollSystemTimeUs:J

    cmp-long v0, v6, v2

    if-eqz v0, :cond_28

    sub-long v6, p1, v6

    cmp-long v0, v6, v4

    if-lez v0, :cond_28

    .line 341
    iget-wide v8, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->remainingResetPollDurationUs:J

    sub-long/2addr v8, v6

    invoke-static {v4, v5, v8, v9}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v6

    iput-wide v6, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->remainingResetPollDurationUs:J

    .line 344
    :cond_28
    iget-wide v6, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->remainingResetPollDurationUs:J

    cmp-long v0, v6, v4

    if-lez v0, :cond_2f

    const/4 v1, 0x1

    :cond_2f
    if-nez v1, :cond_32

    move-wide p1, v2

    .line 345
    :cond_32
    iput-wide p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->lastResetPollSystemTimeUs:J

    :goto_34
    return v1
.end method

.method private updateState(I)V
    .registers 10

    .line 290
    iput p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->state:I

    const-wide/16 v0, 0x2710

    if-eqz p1, :cond_32

    const/4 v2, 0x1

    if-eq p1, v2, :cond_2f

    const/4 v0, 0x2

    const-wide/32 v1, 0x989680

    if-eq p1, v0, :cond_24

    const/4 v0, 0x3

    if-eq p1, v0, :cond_21

    const/4 v0, 0x4

    if-ne p1, v0, :cond_1b

    const-wide/32 v0, 0x7a120

    .line 312
    iput-wide v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->sampleIntervalUs:J

    goto :goto_50

    .line 315
    :cond_1b
    new-instance p0, Ljava/lang/IllegalStateException;

    invoke-direct {p0}, Ljava/lang/IllegalStateException;-><init>()V

    throw p0

    .line 309
    :cond_21
    iput-wide v1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->sampleIntervalUs:J

    goto :goto_50

    .line 306
    :cond_24
    invoke-direct {p0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->shouldUseResetPollInterval()Z

    move-result p1

    if-eqz p1, :cond_2c

    const-wide/16 v1, 0x7530

    :cond_2c
    iput-wide v1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->sampleIntervalUs:J

    goto :goto_50

    .line 302
    :cond_2f
    iput-wide v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->sampleIntervalUs:J

    goto :goto_50

    :cond_32
    const-wide/16 v2, 0x0

    .line 294
    iput-wide v2, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->lastTimestampSampleTimeUs:J

    const-wide/16 v2, -0x1

    .line 295
    iput-wide v2, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initialTimestampPositionFrames:J

    const-wide v2, -0x7fffffffffffffffL    # -4.9E-324

    .line 296
    iput-wide v2, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initialTimestampSystemTimeUs:J

    .line 297
    iget-object p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->clock:Landroidx/media3/common/util/Clock;

    invoke-interface {p1}, Landroidx/media3/common/util/Clock;->nanoTime()J

    move-result-wide v4

    const-wide/16 v6, 0x3e8

    div-long/2addr v4, v6

    iput-wide v4, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initializeSystemTimeUs:J

    .line 298
    iput-wide v2, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->lastResetPollSystemTimeUs:J

    .line 299
    iput-wide v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->sampleIntervalUs:J

    :goto_50
    return-void
.end method


# virtual methods
.method public expectTimestampFramePositionReset()V
    .registers 3

    .line 278
    iget-object v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    invoke-virtual {v0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->expectTimestampFramePositionReset()V

    const-wide/32 v0, 0x3938700

    .line 279
    iput-wide v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->remainingResetPollDurationUs:J

    const-wide v0, -0x7fffffffffffffffL    # -4.9E-324

    .line 280
    iput-wide v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->lastResetPollSystemTimeUs:J

    .line 281
    iget v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->state:I

    const/4 v1, 0x2

    if-ne v0, v1, :cond_1a

    const-wide/16 v0, 0x7530

    .line 285
    iput-wide v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->sampleIntervalUs:J

    :cond_1a
    return-void
.end method

.method public getTimestampPositionUs(JF)J
    .registers 4

    .line 270
    invoke-direct {p0, p1, p2, p3}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->computeTimestampPositionUs(JF)J

    move-result-wide p0

    return-wide p0
.end method

.method public hasAdvancingTimestamp()Z
    .registers 2

    .line 245
    iget p0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->state:I

    const/4 v0, 0x2

    if-ne p0, v0, :cond_7

    const/4 p0, 0x1

    goto :goto_8

    :cond_7
    const/4 p0, 0x0

    :goto_8
    return p0
.end method

.method public isWaitingForAdvancingTimestamp()Z
    .registers 2

    .line 254
    iget p0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->state:I

    const/4 v0, 0x1

    if-eqz p0, :cond_8

    if-eq p0, v0, :cond_8

    const/4 v0, 0x0

    :cond_8
    return v0
.end method

.method public maybePollTimestamp(JFJZ)V
    .registers 11

    if-nez p6, :cond_c

    .line 172
    iget-wide v0, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->lastTimestampSampleTimeUs:J

    sub-long v0, p1, v0

    iget-wide v2, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->sampleIntervalUs:J

    cmp-long p6, v0, v2

    if-ltz p6, :cond_a8

    .line 175
    :cond_c
    iput-wide p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->lastTimestampSampleTimeUs:J

    .line 176
    iget-object p6, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    invoke-virtual {p6}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->maybeUpdateTimestamp()Z

    move-result p6

    if-eqz p6, :cond_19

    .line 178
    invoke-direct/range {p0 .. p5}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->checkTimestampIsPlausibleAndUpdateErrorState(JFJ)V

    .line 181
    :cond_19
    iget p4, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->state:I

    const/4 p5, 0x1

    const/4 v0, 0x3

    if-eqz p4, :cond_79

    const/4 v1, 0x2

    if-eq p4, p5, :cond_4a

    if-eq p4, v1, :cond_35

    if-eq p4, v0, :cond_2f

    const/4 p0, 0x4

    if-eq p4, p0, :cond_a8

    .line 236
    new-instance p0, Ljava/lang/IllegalStateException;

    invoke-direct {p0}, Ljava/lang/IllegalStateException;-><init>()V

    throw p0

    :cond_2f
    if-eqz p6, :cond_a8

    .line 229
    invoke-virtual {p0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->reset()V

    goto :goto_a8

    :cond_35
    if-nez p6, :cond_3b

    .line 218
    invoke-virtual {p0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->reset()V

    goto :goto_a8

    .line 223
    :cond_3b
    invoke-direct {p0, p1, p2}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->updateResetPollTimer(J)Z

    move-result p1

    if-eqz p1, :cond_44

    const-wide/16 p1, 0x7530

    goto :goto_47

    :cond_44
    const-wide/32 p1, 0x989680

    :goto_47
    iput-wide p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->sampleIntervalUs:J

    goto :goto_a8

    :cond_4a
    if-eqz p6, :cond_75

    .line 200
    invoke-direct {p0, p1, p2, p3}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->isTimestampAdvancingFromInitialTimestamp(JF)Z

    move-result p3

    if-eqz p3, :cond_56

    .line 201
    invoke-direct {p0, v1}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->updateState(I)V

    goto :goto_a8

    .line 202
    :cond_56
    iget-wide p3, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initializeSystemTimeUs:J

    sub-long/2addr p1, p3

    const-wide/32 p3, 0x1e8480

    cmp-long p1, p1, p3

    if-lez p1, :cond_64

    .line 205
    invoke-direct {p0, v0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->updateState(I)V

    goto :goto_a8

    .line 208
    :cond_64
    iget-object p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    invoke-virtual {p1}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampPositionFrames()J

    move-result-wide p1

    iput-wide p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initialTimestampPositionFrames:J

    .line 209
    iget-object p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    invoke-virtual {p1}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampSystemTimeUs()J

    move-result-wide p1

    iput-wide p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initialTimestampSystemTimeUs:J

    goto :goto_a8

    .line 212
    :cond_75
    invoke-virtual {p0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->reset()V

    goto :goto_a8

    :cond_79
    if-eqz p6, :cond_9b

    .line 184
    iget-object p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    invoke-virtual {p1}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampSystemTimeUs()J

    move-result-wide p1

    iget-wide p3, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initializeSystemTimeUs:J

    cmp-long p1, p1, p3

    if-ltz p1, :cond_a8

    .line 186
    iget-object p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    invoke-virtual {p1}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampPositionFrames()J

    move-result-wide p1

    iput-wide p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initialTimestampPositionFrames:J

    .line 187
    iget-object p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->audioTimestamp:Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;

    invoke-virtual {p1}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller$AudioTimestampWrapper;->getTimestampSystemTimeUs()J

    move-result-wide p1

    iput-wide p1, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initialTimestampSystemTimeUs:J

    .line 188
    invoke-direct {p0, p5}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->updateState(I)V

    goto :goto_a8

    .line 190
    :cond_9b
    iget-wide p3, p0, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->initializeSystemTimeUs:J

    sub-long/2addr p1, p3

    const-wide/32 p3, 0x7a120

    cmp-long p1, p1, p3

    if-lez p1, :cond_a8

    .line 195
    invoke-direct {p0, v0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->updateState(I)V

    :cond_a8
    :goto_a8
    return-void
.end method

.method public reset()V
    .registers 2

    const/4 v0, 0x0

    .line 259
    invoke-direct {p0, v0}, Landroidx/media3/exoplayer/audio/AudioTimestampPoller;->updateState(I)V

    return-void
.end method
