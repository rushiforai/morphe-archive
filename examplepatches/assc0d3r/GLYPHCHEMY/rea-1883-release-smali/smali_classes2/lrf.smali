.class public final Llrf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final b:Lj$/time/Duration;


# instance fields
.field public final a:Ljava/util/concurrent/atomic/AtomicReference;

.field private final c:Lloe;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x1e

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Llrf;->b:Lj$/time/Duration;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    new-instance v0, Llof;

    .line 2
    .line 3
    const-string v1, "droidguard"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Llof;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Llov;

    .line 9
    .line 10
    invoke-direct {v1, p1, v0}, Llov;-><init>(Landroid/content/Context;Llof;)V

    .line 11
    .line 12
    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 17
    .line 18
    sget-object v0, Lj$/time/Instant;->MIN:Lj$/time/Instant;

    .line 19
    .line 20
    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    iput-object p1, p0, Llrf;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 24
    .line 25
    iput-object v1, p0, Llrf;->c:Lloe;

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method final declared-synchronized a(ILmgt;JJJ)V
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 5
    .line 6
    .line 7
    move-result-wide v2

    .line 8
    invoke-static {v2, v3}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object v2, v1, Llrf;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 13
    .line 14
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Lj$/time/Instant;

    .line 19
    .line 20
    sget-object v3, Llrf;->b:Lj$/time/Duration;

    .line 21
    .line 22
    invoke-virtual {v2, v3}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-virtual {v2, v0}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-nez v2, :cond_4

    .line 31
    .line 32
    invoke-virtual/range {p2 .. p2}, Lmgt;->g()Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    const/4 v3, 0x0

    .line 37
    if-eqz v2, :cond_0

    .line 38
    .line 39
    move-wide/from16 v4, p7

    .line 40
    .line 41
    move v6, v3

    .line 42
    move v7, v6

    .line 43
    goto :goto_2

    .line 44
    :cond_0
    move-object/from16 v2, p2

    .line 45
    .line 46
    check-cast v2, Lmgy;

    .line 47
    .line 48
    iget-boolean v2, v2, Lmgy;->c:Z

    .line 49
    .line 50
    const/4 v4, -0x1

    .line 51
    if-eqz v2, :cond_1

    .line 52
    .line 53
    const/16 v2, 0x64

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    invoke-virtual/range {p2 .. p2}, Lmgt;->d()Ljava/lang/Exception;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    instance-of v5, v2, Lljf;

    .line 61
    .line 62
    if-eqz v5, :cond_3

    .line 63
    .line 64
    check-cast v2, Lljf;

    .line 65
    .line 66
    iget-object v2, v2, Lljf;->a:Lcom/google/android/gms/common/api/Status;

    .line 67
    .line 68
    iget v5, v2, Lcom/google/android/gms/common/api/Status;->f:I

    .line 69
    .line 70
    iget-object v2, v2, Lcom/google/android/gms/common/api/Status;->i:Llhx;

    .line 71
    .line 72
    if-eqz v2, :cond_2

    .line 73
    .line 74
    iget v4, v2, Llhx;->c:I

    .line 75
    .line 76
    :cond_2
    move v7, v4

    .line 77
    move v6, v5

    .line 78
    goto :goto_1

    .line 79
    :cond_3
    const/16 v2, 0x65

    .line 80
    .line 81
    :goto_0
    move v6, v2

    .line 82
    move v7, v4

    .line 83
    :goto_1
    move-wide/from16 v4, p7

    .line 84
    .line 85
    :goto_2
    long-to-int v15, v4

    .line 86
    new-instance v4, Llnu;

    .line 87
    .line 88
    const/4 v13, 0x0

    .line 89
    const/4 v14, 0x0

    .line 90
    const/4 v12, 0x0

    .line 91
    move/from16 v5, p1

    .line 92
    .line 93
    move-wide/from16 v8, p3

    .line 94
    .line 95
    move-wide/from16 v10, p5

    .line 96
    .line 97
    invoke-direct/range {v4 .. v15}, Llnu;-><init>(IIIJJLjava/lang/String;Ljava/lang/String;II)V

    .line 98
    .line 99
    .line 100
    new-instance v2, Llod;

    .line 101
    .line 102
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    invoke-direct {v2, v3, v4}, Llod;-><init>(ILjava/util/List;)V

    .line 107
    .line 108
    .line 109
    iget-object v4, v1, Llrf;->c:Lloe;

    .line 110
    .line 111
    invoke-interface {v4, v2}, Lloe;->a(Llod;)Lmgt;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    new-instance v4, Llre;

    .line 116
    .line 117
    invoke-direct {v4, v1, v0, v3}, Llre;-><init>(Llrf;Lj$/time/Instant;I)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v2, v4}, Lmgt;->m(Lmgo;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 121
    .line 122
    .line 123
    monitor-exit p0

    .line 124
    goto :goto_3

    .line 125
    :cond_4
    monitor-exit p0

    .line 126
    :goto_3
    return-void

    .line 127
    :goto_4
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 128
    throw v0

    .line 129
    :catchall_0
    move-exception v0

    .line 130
    goto :goto_4
.end method
