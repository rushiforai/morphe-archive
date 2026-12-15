.class public final Laeeb;
.super Lorg/chromium/net/RequestFinishedInfo$Metrics;
.source "PG"


# annotations
.annotation runtime Linternal/org/jni_zero/JNINamespace;
    value = "cronet"
.end annotation


# instance fields
.field private final a:J

.field private final b:J

.field private final c:J

.field private final d:J

.field private final e:J

.field private final f:J

.field private final g:J

.field private final h:J

.field private final i:J

.field private final j:J

.field private final k:J

.field private final l:Z

.field private final m:Ljava/lang/Long;

.field private final n:Ljava/lang/Long;

.field private final o:Ljava/lang/Long;

.field private final p:Ljava/lang/Long;


# direct methods
.method public constructor <init>(JJJJJJJJJJJZJJ)V
    .locals 7

    move-wide/from16 v0, p19

    move-wide/from16 v2, p21

    .line 1
    invoke-direct {p0}, Lorg/chromium/net/RequestFinishedInfo$Metrics;-><init>()V

    iput-wide p1, p0, Laeeb;->a:J

    iput-wide p3, p0, Laeeb;->b:J

    iput-wide p5, p0, Laeeb;->c:J

    iput-wide p7, p0, Laeeb;->d:J

    move-wide/from16 p3, p9

    iput-wide p3, p0, Laeeb;->e:J

    move-wide/from16 p3, p11

    iput-wide p3, p0, Laeeb;->f:J

    move-wide/from16 p3, p13

    iput-wide p3, p0, Laeeb;->g:J

    move-wide/from16 p3, p15

    iput-wide p3, p0, Laeeb;->h:J

    move-wide/from16 p3, p17

    iput-wide p3, p0, Laeeb;->i:J

    iput-wide v0, p0, Laeeb;->j:J

    iput-wide v2, p0, Laeeb;->k:J

    move/from16 p3, p23

    iput-boolean p3, p0, Laeeb;->l:Z

    invoke-static/range {p24 .. p25}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object p3

    iput-object p3, p0, Laeeb;->o:Ljava/lang/Long;

    .line 2
    invoke-static/range {p26 .. p27}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object p3

    iput-object p3, p0, Laeeb;->p:Ljava/lang/Long;

    const-wide/16 p3, -0x1

    cmp-long v4, p1, p3

    const/4 v5, 0x0

    if-eqz v4, :cond_0

    cmp-long v6, v0, p3

    if-eqz v6, :cond_0

    sub-long/2addr v0, p1

    .line 3
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v0

    iput-object v0, p0, Laeeb;->m:Ljava/lang/Long;

    goto :goto_0

    .line 4
    :cond_0
    iput-object v5, p0, Laeeb;->m:Ljava/lang/Long;

    :goto_0
    if-eqz v4, :cond_1

    cmp-long p3, v2, p3

    if-eqz p3, :cond_1

    sub-long p1, v2, p1

    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object p1

    iput-object p1, p0, Laeeb;->n:Ljava/lang/Long;

    goto :goto_1

    :cond_1
    iput-object v5, p0, Laeeb;->n:Ljava/lang/Long;

    :goto_1
    return-void
.end method

.method private static a(J)Ljava/util/Date;
    .locals 3

    .line 1
    const-wide/16 v0, -0x1

    .line 2
    .line 3
    cmp-long v0, p0, v0

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Ljava/util/Date;

    .line 8
    .line 9
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MICROSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 10
    .line 11
    const-wide/16 v1, 0x3e8

    .line 12
    .line 13
    div-long/2addr p0, v1

    .line 14
    invoke-direct {v0, p0, p1}, Ljava/util/Date;-><init>(J)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 v0, 0x0

    .line 19
    :goto_0
    return-object v0
.end method


# virtual methods
.method public final getConnectEnd()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->e:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getConnectStart()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->d:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getDnsEnd()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->c:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getDnsStart()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->b:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getPushEnd()Ljava/util/Date;
    .locals 2

    .line 1
    const-wide/16 v0, -0x1

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getPushStart()Ljava/util/Date;
    .locals 2

    .line 1
    const-wide/16 v0, -0x1

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getReceivedByteCount()Ljava/lang/Long;
    .locals 0

    .line 1
    iget-object p0, p0, Laeeb;->p:Ljava/lang/Long;

    .line 2
    .line 3
    return-object p0
.end method

.method public final getRequestEnd()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->k:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getRequestStart()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->a:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getResponseStart()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->j:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getSendingEnd()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->i:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getSendingStart()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->h:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getSentByteCount()Ljava/lang/Long;
    .locals 0

    .line 1
    iget-object p0, p0, Laeeb;->o:Ljava/lang/Long;

    .line 2
    .line 3
    return-object p0
.end method

.method public final getSocketReused()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Laeeb;->l:Z

    .line 2
    .line 3
    return p0
.end method

.method public final getSslEnd()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->g:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getSslStart()Ljava/util/Date;
    .locals 2

    .line 1
    iget-wide v0, p0, Laeeb;->f:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Laeeb;->a(J)Ljava/util/Date;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getTotalTimeMs()Ljava/lang/Long;
    .locals 4

    .line 1
    iget-object p0, p0, Laeeb;->n:Ljava/lang/Long;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MICROSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    const-wide/16 v2, 0x3e8

    .line 14
    .line 15
    div-long/2addr v0, v2

    .line 16
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    return-object p0
.end method

.method public final getTtfbMs()Ljava/lang/Long;
    .locals 4

    .line 1
    iget-object p0, p0, Laeeb;->m:Ljava/lang/Long;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MICROSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    const-wide/16 v2, 0x3e8

    .line 14
    .line 15
    div-long/2addr v0, v2

    .line 16
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    return-object p0
.end method
