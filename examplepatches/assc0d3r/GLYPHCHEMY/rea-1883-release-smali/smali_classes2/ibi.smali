.class public final Libi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:J

.field public final c:J

.field public final d:D


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptRetryHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Libi;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Loum;->e:Lomh;

    .line 5
    .line 6
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Ljava/lang/Long;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 13
    .line 14
    .line 15
    move-result-wide v0

    .line 16
    iput-wide v0, p0, Libi;->b:J

    .line 17
    .line 18
    sget-object v0, Loum;->f:Lomh;

    .line 19
    .line 20
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Ljava/lang/Long;

    .line 25
    .line 26
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 27
    .line 28
    .line 29
    move-result-wide v0

    .line 30
    iput-wide v0, p0, Libi;->c:J

    .line 31
    .line 32
    sget-object v0, Loum;->g:Lomh;

    .line 33
    .line 34
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Ljava/lang/Double;

    .line 39
    .line 40
    invoke-virtual {v0}, Ljava/lang/Double;->doubleValue()D

    .line 41
    .line 42
    .line 43
    move-result-wide v0

    .line 44
    iput-wide v0, p0, Libi;->d:D

    .line 45
    .line 46
    return-void
.end method

.method public static a(Ljava/util/function/Supplier;Ljava/util/concurrent/ScheduledExecutorService;Ljava/util/concurrent/Executor;Lbdi;Ljava/util/concurrent/atomic/AtomicBoolean;IJJD)V
    .locals 14

    .line 1
    move-object/from16 v9, p2

    .line 2
    .line 3
    invoke-virtual/range {p4 .. p4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    :try_start_0
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    move-object v13, v0

    .line 14
    check-cast v13, Lycb;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    new-instance v0, Lhzy;

    .line 17
    .line 18
    const/4 v1, 0x7

    .line 19
    invoke-direct {v0, v13, v1}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    move-object/from16 v4, p3

    .line 23
    .line 24
    invoke-virtual {v4, v0, v9}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 25
    .line 26
    .line 27
    new-instance v0, Libh;

    .line 28
    .line 29
    move-object v7, p0

    .line 30
    move-object v8, p1

    .line 31
    move-object/from16 v1, p4

    .line 32
    .line 33
    move/from16 v2, p5

    .line 34
    .line 35
    move-wide/from16 v5, p8

    .line 36
    .line 37
    move-wide/from16 v11, p10

    .line 38
    .line 39
    move-object v10, v4

    .line 40
    move-wide/from16 v3, p6

    .line 41
    .line 42
    invoke-direct/range {v0 .. v12}, Libh;-><init>(Ljava/util/concurrent/atomic/AtomicBoolean;IJJLjava/util/function/Supplier;Ljava/util/concurrent/ScheduledExecutorService;Ljava/util/concurrent/Executor;Lbdi;D)V

    .line 43
    .line 44
    .line 45
    invoke-static {v13, v0, v9}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :catchall_0
    move-exception v0

    .line 50
    move-object v1, p0

    .line 51
    move-object v2, p1

    .line 52
    move-object/from16 v4, p3

    .line 53
    .line 54
    move-object/from16 v5, p4

    .line 55
    .line 56
    move/from16 v7, p5

    .line 57
    .line 58
    move-wide/from16 v10, p8

    .line 59
    .line 60
    move-wide/from16 v12, p10

    .line 61
    .line 62
    move-object v6, v0

    .line 63
    move-object v3, v9

    .line 64
    move-wide/from16 v8, p6

    .line 65
    .line 66
    invoke-static/range {v1 .. v13}, Libi;->b(Ljava/util/function/Supplier;Ljava/util/concurrent/ScheduledExecutorService;Ljava/util/concurrent/Executor;Lbdi;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/lang/Throwable;IJJD)V

    .line 67
    .line 68
    .line 69
    :cond_0
    :goto_0
    return-void
.end method

.method public static b(Ljava/util/function/Supplier;Ljava/util/concurrent/ScheduledExecutorService;Ljava/util/concurrent/Executor;Lbdi;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/lang/Throwable;IJJD)V
    .locals 14

    .line 1
    move-object/from16 v0, p5

    .line 2
    .line 3
    move/from16 v1, p6

    .line 4
    .line 5
    instance-of v2, v0, Ljava/util/concurrent/CancellationException;

    .line 6
    .line 7
    if-nez v2, :cond_0

    .line 8
    .line 9
    int-to-long v2, v1

    .line 10
    cmp-long v2, v2, p7

    .line 11
    .line 12
    if-gtz v2, :cond_0

    .line 13
    .line 14
    sget-object v2, Libi;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Lxhd;

    .line 21
    .line 22
    invoke-interface {v2, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const/16 v2, 0xab

    .line 29
    .line 30
    const-string v3, "JarvisPromptRetryHelper.java"

    .line 31
    .line 32
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptRetryHelper"

    .line 33
    .line 34
    const-string v5, "handleFailure"

    .line 35
    .line 36
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    check-cast v0, Lxhd;

    .line 41
    .line 42
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    invoke-static/range {p7 .. p8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    invoke-static/range {p9 .. p10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    const-string v5, "GenAI request failed. Retrying attempt %d/%d after %d ms."

    .line 55
    .line 56
    invoke-interface {v0, v5, v2, v3, v4}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    add-int/lit8 v5, v1, 0x1

    .line 60
    .line 61
    move-wide/from16 v12, p9

    .line 62
    .line 63
    long-to-double v0, v12

    .line 64
    mul-double v0, v0, p11

    .line 65
    .line 66
    double-to-long v8, v0

    .line 67
    move-object v0, p0

    .line 68
    move-object v1, p1

    .line 69
    move-object/from16 v2, p2

    .line 70
    .line 71
    move-object/from16 v3, p3

    .line 72
    .line 73
    move-object/from16 v4, p4

    .line 74
    .line 75
    move-wide/from16 v6, p7

    .line 76
    .line 77
    move-wide/from16 v10, p11

    .line 78
    .line 79
    invoke-static/range {v0 .. v13}, Libi;->c(Ljava/util/function/Supplier;Ljava/util/concurrent/ScheduledExecutorService;Ljava/util/concurrent/Executor;Lbdi;Ljava/util/concurrent/atomic/AtomicBoolean;IJJDJ)V

    .line 80
    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_0
    move-object/from16 v3, p3

    .line 84
    .line 85
    invoke-virtual {v3, v0}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 86
    .line 87
    .line 88
    :goto_0
    return-void
.end method

.method public static c(Ljava/util/function/Supplier;Ljava/util/concurrent/ScheduledExecutorService;Ljava/util/concurrent/Executor;Lbdi;Ljava/util/concurrent/atomic/AtomicBoolean;IJJDJ)V
    .locals 13

    .line 1
    new-instance v0, Libe;

    .line 2
    .line 3
    move-object v2, p0

    .line 4
    move-object v3, p1

    .line 5
    move-object v1, p2

    .line 6
    move-object/from16 v4, p3

    .line 7
    .line 8
    move-object/from16 v5, p4

    .line 9
    .line 10
    move/from16 v6, p5

    .line 11
    .line 12
    move-wide/from16 v7, p6

    .line 13
    .line 14
    move-wide/from16 v9, p8

    .line 15
    .line 16
    move-wide/from16 v11, p10

    .line 17
    .line 18
    invoke-direct/range {v0 .. v12}, Libe;-><init>(Ljava/util/concurrent/Executor;Ljava/util/function/Supplier;Ljava/util/concurrent/ScheduledExecutorService;Lbdi;Ljava/util/concurrent/atomic/AtomicBoolean;IJJD)V

    .line 19
    .line 20
    .line 21
    sget-object p0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 22
    .line 23
    check-cast p1, Lnpy;

    .line 24
    .line 25
    move-wide/from16 v1, p12

    .line 26
    .line 27
    invoke-virtual {p1, v0, v1, v2, p0}, Lnpy;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 28
    .line 29
    .line 30
    return-void
.end method
