.class public final Lfkq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;

.field private static final i:Lj$/time/Duration;


# instance fields
.field public final b:Lvkh;

.field public final c:Lycf;

.field public final d:Landroid/content/Context;

.field public final e:Ljava/util/concurrent/atomic/AtomicReference;

.field public volatile f:Lacsc;

.field public g:Ltli;

.field public h:Lfjz;

.field private j:Ljava/util/concurrent/Future;

.field private k:Ljava/io/InputStream;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfkq;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x2

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfkq;->i:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfkq;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 10
    .line 11
    const-class v0, Lfkp;

    .line 12
    .line 13
    invoke-static {p1, v0}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lfkp;

    .line 18
    .line 19
    invoke-interface {v0}, Lfkp;->aJ()Lvkh;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iput-object v0, p0, Lfkq;->b:Lvkh;

    .line 24
    .line 25
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 30
    .line 31
    iput-object v0, p0, Lfkq;->c:Lycf;

    .line 32
    .line 33
    iput-object p1, p0, Lfkq;->d:Landroid/content/Context;

    .line 34
    .line 35
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()V
    .locals 11

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lfkq;->a:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    check-cast v1, Lxhd;

    .line 9
    .line 10
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    .line 11
    .line 12
    const-string v3, "stopListening"

    .line 13
    .line 14
    const-string v9, "JetsonLiteStreamingAsrAdapter.java"

    .line 15
    .line 16
    const/16 v4, 0x271

    .line 17
    .line 18
    invoke-interface {v1, v2, v3, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lxhd;

    .line 23
    .line 24
    const-string v2, "[Lite] stopListening() called!"

    .line 25
    .line 26
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iget-object v1, p0, Lfkq;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 30
    .line 31
    const/4 v2, 0x0

    .line 32
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    check-cast v1, Ljava/util/concurrent/Future;

    .line 37
    .line 38
    const/4 v3, 0x0

    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    invoke-interface {v1, v3}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 42
    .line 43
    .line 44
    :cond_0
    iget-object v1, p0, Lfkq;->f:Lacsc;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    :try_start_1
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    check-cast v0, Lxhd;

    .line 53
    .line 54
    const-string v4, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    .line 55
    .line 56
    const-string v5, "stopListening"

    .line 57
    .line 58
    const/16 v6, 0x279

    .line 59
    .line 60
    invoke-interface {v0, v4, v5, v6, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Lxhd;

    .line 65
    .line 66
    const-string v4, "[Lite] Calling onCompleted to finish session."

    .line 67
    .line 68
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    invoke-interface {v1}, Lacsc;->a()V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :catch_0
    move-exception v0

    .line 76
    move-object v10, v0

    .line 77
    :try_start_2
    sget-object v0, Lfkq;->a:Lxhg;

    .line 78
    .line 79
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object v4

    .line 83
    const-string v5, "Failed to close grpc observer"

    .line 84
    .line 85
    const-string v6, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    .line 86
    .line 87
    const-string v7, "stopListening"

    .line 88
    .line 89
    const/16 v8, 0x27c

    .line 90
    .line 91
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 92
    .line 93
    .line 94
    :goto_0
    iput-object v2, p0, Lfkq;->f:Lacsc;

    .line 95
    .line 96
    :cond_1
    iget-object v0, p0, Lfkq;->j:Ljava/util/concurrent/Future;

    .line 97
    .line 98
    if-eqz v0, :cond_2

    .line 99
    .line 100
    invoke-interface {v0, v3}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 101
    .line 102
    .line 103
    iput-object v2, p0, Lfkq;->j:Ljava/util/concurrent/Future;

    .line 104
    .line 105
    :cond_2
    iget-object v0, p0, Lfkq;->k:Ljava/io/InputStream;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 106
    .line 107
    if-eqz v0, :cond_3

    .line 108
    .line 109
    :try_start_3
    invoke-virtual {v0}, Ljava/io/InputStream;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :catch_1
    move-exception v0

    .line 114
    move-object v10, v0

    .line 115
    :try_start_4
    sget-object v0, Lfkq;->a:Lxhg;

    .line 116
    .line 117
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object v4

    .line 121
    const-string v5, "Failed to close input stream on stop"

    .line 122
    .line 123
    const-string v6, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    .line 124
    .line 125
    const-string v7, "stopListening"

    .line 126
    .line 127
    const/16 v8, 0x288

    .line 128
    .line 129
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 130
    .line 131
    .line 132
    :goto_1
    iput-object v2, p0, Lfkq;->k:Ljava/io/InputStream;

    .line 133
    .line 134
    :cond_3
    iput-object v2, p0, Lfkq;->h:Lfjz;

    .line 135
    .line 136
    iput-object v2, p0, Lfkq;->g:Ltli;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 137
    .line 138
    monitor-exit p0

    .line 139
    return-void

    .line 140
    :goto_2
    :try_start_5
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 141
    throw v0

    .line 142
    :catchall_0
    move-exception v0

    .line 143
    goto :goto_2
.end method

.method public final declared-synchronized b(Ljava/io/InputStream;Ljava/util/Locale;Lwyx;Labhq;IZILtli;Lfjz;)V
    .locals 24

    move-object/from16 v1, p0

    move-object/from16 v6, p2

    move-object/from16 v0, p3

    move-object/from16 v7, p4

    move/from16 v8, p5

    move/from16 v9, p6

    move/from16 v10, p7

    monitor-enter p0

    .line 1
    :try_start_0
    sget-object v11, Lfkq;->a:Lxhg;

    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    const-string v4, "startListening"

    const-string v12, "JetsonLiteStreamingAsrAdapter.java"

    const/16 v5, 0x93

    invoke-interface {v2, v3, v4, v5, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const/16 v3, 0x14

    if-ne v10, v3, :cond_0

    const v3, 0xbb80

    goto :goto_0

    :cond_0
    const/16 v3, 0x3e80

    :goto_0
    move v13, v3

    const-string v3, "[Lite] Starting listening: rate=%d, fromMic=%b, encoding=%d, faster=true ..."

    .line 2
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v4

    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v5

    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v14

    .line 3
    invoke-interface {v2, v3, v4, v5, v14}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 4
    invoke-virtual {v1}, Lfkq;->a()V

    if-eqz v9, :cond_1

    .line 5
    sget-object v2, Lndf;->N:Lomh;

    .line 6
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Long;

    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    move-result-wide v2

    .line 7
    invoke-static {v2, v3}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    move-result-object v2

    goto :goto_1

    .line 8
    :cond_1
    sget-object v2, Lfkq;->i:Lj$/time/Duration;

    :goto_1
    move-object v14, v2

    move-object/from16 v2, p9

    .line 9
    iput-object v2, v1, Lfkq;->h:Lfjz;

    move-object/from16 v15, p1

    iput-object v15, v1, Lfkq;->k:Ljava/io/InputStream;

    move-object/from16 v3, p8

    iput-object v3, v1, Lfkq;->g:Ltli;

    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    move-result-object v3

    .line 10
    check-cast v3, Lxhd;

    const-string v4, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    const-string v5, "startListening"

    const/16 v2, 0xa7

    invoke-interface {v3, v4, v5, v2, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const-string v3, "[Lite] locale: %s"

    invoke-interface {v2, v3, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    move-result-object v2

    .line 11
    check-cast v2, Lxhd;

    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    const-string v4, "startListening"

    const/16 v5, 0xa8

    invoke-interface {v2, v3, v4, v5, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const-string v3, "[Lite] additionalLocales: %s"

    invoke-interface {v2, v3, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 12
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    move-result v2

    const/4 v3, 0x4

    if-nez v2, :cond_2

    new-instance v2, Lwys;

    .line 13
    invoke-direct {v2, v3}, Lwym;-><init>(I)V

    .line 14
    invoke-virtual {v2, v6}, Lwys;->h(Ljava/lang/Object;)V

    invoke-virtual {v2, v0}, Lwys;->j(Ljava/lang/Iterable;)V

    invoke-virtual {v2}, Lwys;->g()Lwyx;

    move-result-object v0

    :cond_2
    move-object/from16 v16, v0

    .line 15
    new-instance v0, Ljava/io/ByteArrayOutputStream;

    invoke-direct {v0}, Ljava/io/ByteArrayOutputStream;-><init>()V

    new-instance v2, Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v4, 0x1

    .line 16
    invoke-direct {v2, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    new-instance v3, Leqe;

    const/16 v4, 0x12

    const/4 v5, 0x0

    .line 17
    invoke-direct {v3, v2, v0, v4, v5}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    new-instance v17, Ljava/util/concurrent/atomic/AtomicReference;

    .line 18
    invoke-direct/range {v17 .. v17}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    new-instance v4, Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v5, 0x0

    .line 19
    invoke-direct {v4, v5}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    move-object/from16 v18, v4

    new-instance v4, Ljava/util/concurrent/atomic/AtomicReference;

    .line 20
    invoke-direct {v4}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    new-instance v5, Ljava/util/concurrent/atomic/AtomicReference;

    .line 21
    invoke-direct {v5}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    move-object/from16 v20, v0

    new-instance v0, Lakz;

    move-object/from16 v21, v2

    const/16 v2, 0xe

    invoke-direct {v0, v5, v2}, Lakz;-><init>(Ljava/lang/Object;I)V

    .line 22
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    move-result-object v22

    new-instance v0, Lfkn;

    move-object/from16 v2, p9

    const/16 v19, 0x4

    .line 23
    invoke-direct/range {v0 .. v5}, Lfkn;-><init>(Lfkq;Lfjz;Ljava/lang/Runnable;Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/concurrent/atomic/AtomicReference;)V

    .line 24
    sget-object v2, Lvke;->a:Lvke;

    .line 25
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    check-cast v2, Laaxb;

    .line 26
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v5, v2, Laaxb;->b:Laaxe;

    .line 27
    check-cast v5, Lvke;

    iget v6, v5, Lvke;->b:I

    or-int/lit8 v6, v6, 0x2

    iput v6, v5, Lvke;->b:I

    const/4 v6, 0x0

    iput-boolean v6, v5, Lvke;->c:Z

    .line 28
    sget-object v5, Lvkw;->a:Lvkw;

    .line 29
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 30
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 31
    check-cast v6, Lvkw;

    move-object/from16 p3, v0

    const/4 v0, 0x1

    iput v0, v6, Lvkw;->b:I

    move/from16 v23, v0

    .line 32
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    iput-object v0, v6, Lvkw;->c:Ljava/lang/Object;

    .line 33
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Lvkw;

    .line 34
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v5, v2, Laaxb;->b:Laaxe;

    .line 35
    check-cast v5, Lvke;

    .line 36
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v5, Lvke;->e:Lvkw;

    iget v0, v5, Lvke;->b:I

    or-int/lit8 v0, v0, 0x10

    iput v0, v5, Lvke;->b:I

    .line 37
    sget-object v0, Lvjx;->a:Lvjx;

    .line 38
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    const/16 v5, 0xd

    if-ne v8, v5, :cond_3

    sget-object v5, Lvjw;->c:Lvjw;

    goto :goto_2

    .line 39
    :cond_3
    sget-object v5, Lvjw;->d:Lvjw;

    .line 40
    :goto_2
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 41
    check-cast v6, Lvjx;

    iget v5, v5, Lvjw;->e:I

    iput v5, v6, Lvjx;->c:I

    iget v5, v6, Lvjx;->b:I

    or-int/lit8 v5, v5, 0x1

    iput v5, v6, Lvjx;->b:I

    .line 42
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v5, v2, Laaxb;->b:Laaxe;

    .line 43
    check-cast v5, Lvke;

    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Lvjx;

    .line 44
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v5, Lvke;->j:Lvjx;

    iget v0, v5, Lvke;->b:I

    const/high16 v6, 0x10000

    or-int/2addr v0, v6

    iput v0, v5, Lvke;->b:I

    .line 45
    sget-object v0, Lvjy;->a:Lvjy;

    .line 46
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    .line 47
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 48
    check-cast v5, Lvjy;

    iget v6, v5, Lvjy;->b:I

    or-int/lit8 v6, v6, 0x1

    iput v6, v5, Lvjy;->b:I

    iput v13, v5, Lvjy;->c:I

    .line 49
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 50
    check-cast v5, Lvjy;

    iget v6, v5, Lvjy;->b:I

    or-int/lit8 v6, v6, 0x2

    iput v6, v5, Lvjy;->b:I

    move/from16 v6, v23

    iput v6, v5, Lvjy;->d:I

    .line 51
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 52
    check-cast v5, Lvjy;

    iget v6, v5, Lvjy;->b:I

    or-int/lit8 v6, v6, 0x4

    iput v6, v5, Lvjy;->b:I

    iput v10, v5, Lvjy;->e:I

    .line 53
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 54
    check-cast v5, Lvjy;

    iget v6, v5, Lvjy;->b:I

    or-int/lit8 v6, v6, 0x8

    iput v6, v5, Lvjy;->b:I

    iput-boolean v9, v5, Lvjy;->f:Z

    .line 55
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 56
    check-cast v5, Lvjy;

    iget v6, v5, Lvjy;->b:I

    or-int/lit8 v6, v6, 0x10

    iput v6, v5, Lvjy;->b:I

    const/4 v6, 0x1

    iput-boolean v6, v5, Lvjy;->g:Z

    .line 57
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v5, v2, Laaxb;->b:Laaxe;

    .line 58
    check-cast v5, Lvke;

    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Lvjy;

    .line 59
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v5, Lvke;->i:Lvjy;

    iget v0, v5, Lvke;->b:I

    or-int/lit16 v0, v0, 0x800

    iput v0, v5, Lvke;->b:I

    if-eqz v7, :cond_4

    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 60
    check-cast v0, Lxhd;

    const-string v5, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    const-string v6, "startListening"

    const/16 v9, 0x195

    invoke-interface {v0, v5, v6, v9, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v5, "[Lite] Setting CursorContextExtension in RecognitionContext"

    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 61
    sget-object v0, Labmb;->a:Labmb;

    .line 62
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    check-cast v0, Laaxb;

    .line 63
    sget-object v5, Lablm;->d:Laegx;

    sget-object v6, Lablm;->a:Lablm;

    .line 64
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    move-result-object v6

    .line 65
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 66
    check-cast v9, Lablm;

    .line 67
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v7, v9, Lablm;->c:Labhq;

    iget v7, v9, Lablm;->b:I

    const/16 v23, 0x1

    or-int/lit8 v7, v7, 0x1

    iput v7, v9, Lablm;->b:I

    .line 68
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    move-result-object v6

    check-cast v6, Lablm;

    .line 69
    invoke-virtual {v0, v5, v6}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 70
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Labmb;

    .line 71
    sget-object v5, Lvka;->a:Lvka;

    .line 72
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 73
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 74
    check-cast v6, Lvka;

    .line 75
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v6, Lvka;->c:Labmb;

    iget v0, v6, Lvka;->b:I

    const/16 v23, 0x1

    or-int/lit8 v0, v0, 0x1

    iput v0, v6, Lvka;->b:I

    .line 76
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v0, v2, Laaxb;->b:Laaxe;

    .line 77
    check-cast v0, Lvke;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Lvka;

    .line 78
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v0, Lvke;->k:Lvka;

    iget v5, v0, Lvke;->b:I

    const/high16 v6, 0x20000

    or-int/2addr v5, v6

    iput v5, v0, Lvke;->b:I

    .line 79
    :cond_4
    sget-object v0, Lvlc;->a:Lvlc;

    .line 80
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v0

    .line 81
    sget-object v5, Lvkz;->a:Lvkz;

    .line 82
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 83
    invoke-virtual/range {p2 .. p2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    move-result-object v6

    .line 84
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 85
    check-cast v7, Lvkz;

    .line 86
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v9, v7, Lvkz;->b:I

    or-int/lit8 v9, v9, 0x4

    iput v9, v7, Lvkz;->b:I

    iput-object v6, v7, Lvkz;->e:Ljava/lang/String;

    .line 87
    invoke-static/range {v16 .. v16}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    move-result-object v6

    new-instance v7, Lfoh;

    const/4 v9, 0x1

    invoke-direct {v7, v9}, Lfoh;-><init>(I)V

    .line 88
    invoke-interface {v6, v7}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    move-result-object v6

    .line 89
    sget-object v7, Lwwd;->a:Lj$/util/stream/Collector;

    .line 90
    invoke-interface {v6, v7}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/lang/Iterable;

    .line 91
    invoke-virtual {v5, v6}, Laawz;->bj(Ljava/lang/Iterable;)V

    .line 92
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 93
    check-cast v6, Lvkz;

    const/4 v9, 0x1

    iput v9, v6, Lvkz;->g:I

    iget v7, v6, Lvkz;->b:I

    or-int/lit8 v7, v7, 0x8

    iput v7, v6, Lvkz;->b:I

    .line 94
    sget-object v6, Lvkb;->a:Lvkb;

    .line 95
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    move-result-object v6

    iget-object v7, v1, Lfkq;->d:Landroid/content/Context;

    if-eqz v7, :cond_5

    .line 96
    invoke-virtual {v7}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v7

    goto :goto_3

    .line 97
    :cond_5
    const-string v7, "com.google.android.inputmethod.latin.dev"

    .line 98
    :goto_3
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 99
    check-cast v9, Lvkb;

    .line 100
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v10, v9, Lvkb;->b:I

    const/16 v23, 0x1

    or-int/lit8 v10, v10, 0x1

    iput v10, v9, Lvkb;->b:I

    iput-object v7, v9, Lvkb;->c:Ljava/lang/String;

    .line 101
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 102
    check-cast v7, Lvkz;

    invoke-virtual {v6}, Laawz;->J()Laaxe;

    move-result-object v6

    check-cast v6, Lvkb;

    .line 103
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v6, v7, Lvkz;->c:Lvkb;

    iget v6, v7, Lvkz;->b:I

    const/16 v23, 0x1

    or-int/lit8 v6, v6, 0x1

    iput v6, v7, Lvkz;->b:I

    .line 104
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 105
    check-cast v6, Lvkz;

    add-int/lit8 v7, v8, -0x1

    iput v7, v6, Lvkz;->d:I

    iget v7, v6, Lvkz;->b:I

    or-int/lit8 v7, v7, 0x2

    iput v7, v6, Lvkz;->b:I

    .line 106
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object v2

    check-cast v2, Lvke;

    .line 107
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 108
    check-cast v6, Lvkz;

    .line 109
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v2, v6, Lvkz;->h:Lvke;

    iget v2, v6, Lvkz;->b:I

    or-int/lit8 v2, v2, 0x10

    iput v2, v6, Lvkz;->b:I

    .line 110
    invoke-virtual {v0}, Laawz;->O()V

    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 111
    check-cast v2, Lvlc;

    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Lvkz;

    .line 112
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v2, Lvlc;->c:Ljava/lang/Object;

    const/4 v6, 0x1

    iput v6, v2, Lvlc;->b:I

    .line 113
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Lvlc;

    new-instance v2, Lfkf;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    const/4 v5, 0x2

    move-object/from16 p4, p3

    move-object/from16 p5, v0

    move-object/from16 p3, v1

    move-object/from16 p2, v2

    move/from16 p9, v5

    move-object/from16 p7, v17

    move-object/from16 p8, v18

    move-object/from16 p6, v20

    :try_start_1
    invoke-direct/range {p2 .. p9}, Lfkf;-><init>(Lfkq;Lfkn;Lvlc;Ljava/io/ByteArrayOutputStream;Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/concurrent/atomic/AtomicBoolean;I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    move-object/from16 v0, p4

    move-object/from16 v6, p7

    .line 114
    :try_start_2
    invoke-virtual {v4, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 115
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Runnable;

    invoke-interface {v2}, Ljava/lang/Runnable;->run()V

    move-object v7, v3

    new-instance v3, Lsnd;

    new-instance v2, Linq;

    const/4 v9, 0x1

    .line 116
    invoke-direct {v2, v1, v9}, Linq;-><init>(Ljava/lang/Object;I)V

    invoke-direct {v3, v2}, Lsnd;-><init>(Lsnc;)V

    iget-object v12, v1, Lfkq;->c:Lycf;

    move-object v11, v0

    new-instance v0, Lfkm;

    move-object v10, v14

    move-object v2, v15

    move-object/from16 v8, v18

    move-object/from16 v5, v20

    move-object/from16 v4, v21

    move-object/from16 v9, v22

    invoke-direct/range {v0 .. v11}, Lfkm;-><init>(Lfkq;Ljava/io/InputStream;Lsnd;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/io/ByteArrayOutputStream;Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Runnable;Ljava/util/concurrent/atomic/AtomicBoolean;Lycb;Lj$/time/Duration;Lfkn;)V

    .line 117
    invoke-interface {v12, v0}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    move-result-object v0

    iput-object v0, v1, Lfkq;->j:Ljava/util/concurrent/Future;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    monitor-exit p0

    return-void

    :catchall_0
    move-exception v0

    move-object/from16 v1, p3

    :goto_4
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    throw v0

    :catchall_1
    move-exception v0

    goto :goto_4
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lfkq;->a()V

    .line 2
    .line 3
    .line 4
    return-void
.end method
