.class public final Laedd;
.super Laeew;
.source "PG"


# static fields
.field private static final b:Ljava/lang/String;

.field private static c:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-class v0, Laeew;

    .line 2
    .line 3
    const-string v0, "aeew"

    .line 4
    .line 5
    sput-object v0, Laedd;->b:Ljava/lang/String;

    .line 6
    .line 7
    return-void
.end method

.method static a(Laecz;Ljava/lang/String;Ljava/util/Collection;Laefb;ILorg/chromium/net/UrlResponseInfo;Lorg/chromium/net/CronetException;Landroid/net/http/FinishedRequestTimings;Lj$/time/Duration;)V
    .locals 33

    move-object/from16 v0, p8

    .line 1
    new-instance v1, Laedd;

    if-nez p7, :cond_0

    new-instance v2, Laeeb;

    const-wide/16 v26, 0x0

    const-wide/16 v28, 0x0

    const-wide/16 v3, -0x1

    const/16 v25, 0x0

    move-wide v5, v3

    move-wide v7, v3

    move-wide v9, v3

    move-wide v11, v3

    move-wide v13, v3

    move-wide v15, v3

    move-wide/from16 v17, v3

    move-wide/from16 v19, v3

    move-wide/from16 v21, v3

    move-wide/from16 v23, v3

    invoke-direct/range {v2 .. v29}, Laeeb;-><init>(JJJJJJJJJJJZJJ)V

    move-object v3, v2

    move/from16 v4, p4

    move-object/from16 v5, p5

    move-object/from16 v6, p6

    move-object v0, v1

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    goto/16 :goto_1

    .line 2
    :cond_0
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;

    move-result-object v2

    invoke-static {v2}, Lj$/time/TimeConversions;->convert(Ljava/time/Instant;)Lj$/time/Instant;

    move-result-object v2

    .line 3
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m$8(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;

    move-result-object v3

    invoke-static {v3}, Lj$/time/TimeConversions;->convert(Ljava/time/Instant;)Lj$/time/Instant;

    move-result-object v3

    .line 4
    invoke-static {v3}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v3

    .line 5
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m$9(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;

    move-result-object v5

    invoke-static {v5}, Lj$/time/TimeConversions;->convert(Ljava/time/Instant;)Lj$/time/Instant;

    move-result-object v5

    .line 6
    invoke-static {v5}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v5

    const-wide/16 v7, -0x1

    if-eqz v2, :cond_1

    if-eqz v0, :cond_1

    .line 7
    invoke-virtual {v2, v0}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    move-result-object v0

    invoke-static {v0}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v9

    goto :goto_0

    :cond_1
    move-wide v9, v7

    :goto_0
    cmp-long v0, v9, v7

    if-eqz v0, :cond_3

    cmp-long v0, v5, v7

    if-eqz v0, :cond_3

    cmp-long v0, v3, v7

    if-eqz v0, :cond_2

    .line 8
    invoke-static {v9, v10, v3, v4}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v9

    .line 9
    :cond_2
    invoke-static {v9, v10, v5, v6}, Ljava/lang/Math;->min(JJ)J

    move-result-wide v7

    :cond_3
    move-wide/from16 v18, v3

    move-wide/from16 v22, v7

    new-instance v3, Laeeb;

    .line 10
    invoke-static {v2}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v7

    .line 11
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;

    move-result-object v0

    invoke-static {v0}, Lj$/time/TimeConversions;->convert(Ljava/time/Instant;)Lj$/time/Instant;

    move-result-object v0

    .line 12
    invoke-static {v0}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v9

    .line 13
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;

    move-result-object v0

    invoke-static {v0}, Lj$/time/TimeConversions;->convert(Ljava/time/Instant;)Lj$/time/Instant;

    move-result-object v0

    .line 14
    invoke-static {v0}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v11

    .line 15
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;

    move-result-object v0

    invoke-static {v0}, Lj$/time/TimeConversions;->convert(Ljava/time/Instant;)Lj$/time/Instant;

    move-result-object v0

    .line 16
    invoke-static {v0}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v13

    .line 17
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m$4(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;

    move-result-object v0

    invoke-static {v0}, Lj$/time/TimeConversions;->convert(Ljava/time/Instant;)Lj$/time/Instant;

    move-result-object v0

    .line 18
    invoke-static {v0}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v15

    .line 19
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m$5(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;

    move-result-object v0

    invoke-static {v0}, Lj$/time/TimeConversions;->convert(Ljava/time/Instant;)Lj$/time/Instant;

    move-result-object v0

    .line 20
    invoke-static {v0}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v20

    .line 21
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m$6(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;

    move-result-object v0

    invoke-static {v0}, Lj$/time/TimeConversions;->convert(Ljava/time/Instant;)Lj$/time/Instant;

    move-result-object v0

    .line 22
    invoke-static {v0}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v24

    .line 23
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m$7(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;

    move-result-object v0

    invoke-static {v0}, Lj$/time/TimeConversions;->convert(Ljava/time/Instant;)Lj$/time/Instant;

    move-result-object v0

    .line 24
    invoke-static {v0}, Laedd;->c(Lj$/time/Instant;)J

    move-result-wide v26

    move-wide/from16 v31, v24

    move-wide/from16 v24, v5

    move-wide v4, v7

    move-wide v6, v9

    move-wide v8, v11

    move-wide v10, v13

    move-wide v12, v15

    move-wide/from16 v14, v20

    move-wide/from16 v16, v31

    move-wide/from16 v20, v26

    .line 25
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/net/http/FinishedRequestTimings;)Z

    move-result v26

    .line 26
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/net/http/FinishedRequestTimings;)J

    move-result-wide v27

    .line 27
    invoke-static/range {p7 .. p7}, Lvj$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/net/http/FinishedRequestTimings;)J

    move-result-wide v29

    invoke-direct/range {v3 .. v30}, Laeeb;-><init>(JJJJJJJJJJJZJJ)V

    move-object/from16 v2, p2

    move/from16 v4, p4

    move-object/from16 v5, p5

    move-object/from16 v6, p6

    move-object v0, v1

    move-object/from16 v1, p1

    .line 28
    :goto_1
    invoke-direct/range {v0 .. v6}, Laeew;-><init>(Ljava/lang/String;Ljava/util/Collection;Lorg/chromium/net/RequestFinishedInfo$Metrics;ILorg/chromium/net/UrlResponseInfo;Lorg/chromium/net/CronetException;)V

    move-object/from16 v1, p3

    move-object v2, v0

    move-object/from16 v0, p0

    .line 29
    invoke-virtual {v0, v2, v1}, Laecz;->a(Lorg/chromium/net/RequestFinishedInfo;Laefb;)V

    return-void
.end method

.method public static b()Z
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    const/16 v0, 0x1f

    .line 8
    .line 9
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline0;->m(I)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/16 v1, 0x17

    .line 14
    .line 15
    if-lt v0, v1, :cond_0

    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 v0, 0x0

    .line 20
    :goto_0
    return v0
.end method

.method private static c(Lj$/time/Instant;)J
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-wide/16 v0, -0x1

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    sget-object v0, Lj$/time/temporal/ChronoUnit;->MICROS:Lj$/time/temporal/ChronoUnit;

    .line 7
    .line 8
    sget-object v1, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 9
    .line 10
    invoke-virtual {v0, v1, p0}, Lj$/time/temporal/ChronoUnit;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)J

    .line 11
    .line 12
    .line 13
    move-result-wide v0

    .line 14
    :goto_0
    return-wide v0
.end method


# virtual methods
.method public final getMetrics()Lorg/chromium/net/RequestFinishedInfo$Metrics;
    .locals 2

    .line 1
    invoke-static {}, Laedd;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-boolean v0, Laedd;->c:Z

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Laedd;->b:Ljava/lang/String;

    .line 12
    .line 13
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const-string v1, "cn_"

    .line 18
    .line 19
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    const-string v1, "RequestFinishedInfo.getMetrics() is unsupported when HttpEngineNativeProvider is used. The Metrics object will return null values."

    .line 24
    .line 25
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 26
    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    sput-boolean v0, Laedd;->c:Z

    .line 30
    .line 31
    :cond_0
    iget-object p0, p0, Laeew;->a:Lorg/chromium/net/RequestFinishedInfo$Metrics;

    .line 32
    .line 33
    return-object p0
.end method
