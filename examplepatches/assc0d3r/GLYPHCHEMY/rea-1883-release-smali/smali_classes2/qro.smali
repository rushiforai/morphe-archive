.class public final Lqro;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lycf;

.field public final c:Lmph;

.field public final d:Lqrp;

.field public final e:Ljava/util/Map;

.field public final f:Lqrz;

.field private g:Lorm;

.field private final h:Lqua;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/ondevicescam/DelegatedPartitionLoader"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqro;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqrp;Lqua;Lqrz;Lmph;Lycf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p4, p0, Lqro;->c:Lmph;

    .line 5
    .line 6
    iput-object p5, p0, Lqro;->b:Lycf;

    .line 7
    .line 8
    iput-object p1, p0, Lqro;->d:Lqrp;

    .line 9
    .line 10
    iput-object p2, p0, Lqro;->h:Lqua;

    .line 11
    .line 12
    iput-object p3, p0, Lqro;->f:Lqrz;

    .line 13
    .line 14
    new-instance p1, Lskn;

    .line 15
    .line 16
    invoke-direct {p1}, Lskn;-><init>()V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p1}, Lskn;->b()V

    .line 20
    .line 21
    .line 22
    iget p2, p3, Lqrz;->c:I

    .line 23
    .line 24
    iput p2, p1, Lskn;->a:I

    .line 25
    .line 26
    invoke-virtual {p1}, Lskn;->c()V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p1}, Lskn;->a()Lsko;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-static {p1}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    iput-object p1, p0, Lqro;->e:Ljava/util/Map;

    .line 38
    .line 39
    return-void
.end method


# virtual methods
.method public final a(Lxaf;)Lorm;
    .locals 3

    .line 1
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-static {}, Lj$/util/function/Function$-CC;->identity()Ljava/util/function/Function;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Lmon;

    .line 10
    .line 11
    const/16 v2, 0x11

    .line 12
    .line 13
    invoke-direct {v1, p0, v2}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    invoke-static {v0, v1}, Lwwd;->a(Ljava/util/function/Function;Ljava/util/function/Function;)Lj$/util/stream/Collector;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-interface {p1, p0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Ljava/util/Map;

    .line 25
    .line 26
    invoke-static {p0}, Lorm;->p(Ljava/util/Map;)Lorm;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0
.end method

.method public final b(Lxaf;)Lorm;
    .locals 4

    .line 1
    new-instance v0, Lkpu;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p1}, Lxaf;->size()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    invoke-static {v1}, Lwze;->g(I)Lwza;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {p1}, Lxaf;->k()Lxfo;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    new-instance v3, Lyco;

    .line 31
    .line 32
    invoke-direct {v3}, Lyco;-><init>()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object p0, p0, Lqro;->b:Lycf;

    .line 40
    .line 41
    const/4 p1, 0x1

    .line 42
    invoke-virtual {v1, p1}, Lwza;->f(Z)Lwze;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    new-instance v1, Lorx;

    .line 47
    .line 48
    invoke-direct {v1, p1, v0, p0}, Lorx;-><init>(Lwze;Lyah;Ljava/util/concurrent/Executor;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v1}, Lorx;->run()V

    .line 52
    .line 53
    .line 54
    invoke-static {p1}, Lorm;->p(Ljava/util/Map;)Lorm;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    return-object p0
.end method

.method public final c(I)Lorm;
    .locals 2

    .line 1
    new-instance v0, Lhok;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lhok;-><init>(Ljava/lang/Object;II)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lqro;->b:Lycf;

    .line 8
    .line 9
    invoke-static {v0, p0}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final declared-synchronized close()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lqro;->a:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lxhd;

    .line 9
    .line 10
    const-string v1, "com/google/android/libraries/inputmethod/ondevicescam/DelegatedPartitionLoader"

    .line 11
    .line 12
    const-string v2, "close"

    .line 13
    .line 14
    const-string v3, "DelegatedPartitionLoader.java"

    .line 15
    .line 16
    const/16 v4, 0xf8

    .line 17
    .line 18
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    iget-object v1, p0, Lqro;->f:Lqrz;

    .line 25
    .line 26
    const-string v2, "%s: close"

    .line 27
    .line 28
    iget-object v1, v1, Lqrz;->a:Ljava/lang/String;

    .line 29
    .line 30
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lqro;->d:Lqrp;

    .line 34
    .line 35
    invoke-interface {v0}, Ljava/lang/AutoCloseable;->close()V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Lqro;->e:Ljava/util/Map;

    .line 39
    .line 40
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 41
    .line 42
    .line 43
    iget-object v0, p0, Lqro;->g:Lorm;

    .line 44
    .line 45
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 46
    .line 47
    .line 48
    const/4 v0, 0x0

    .line 49
    iput-object v0, p0, Lqro;->g:Lorm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    .line 51
    monitor-exit p0

    .line 52
    return-void

    .line 53
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    throw v0

    .line 55
    :catchall_0
    move-exception v0

    .line 56
    goto :goto_0
.end method

.method public final declared-synchronized d()Lorm;
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqro;->g:Lorm;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Lorm;->B()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lqro;->c:Lmph;

    .line 13
    .line 14
    iget-object v1, p0, Lqro;->d:Lqrp;

    .line 15
    .line 16
    invoke-interface {v0}, Lmph;->e()Lj$/time/Instant;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-interface {v1}, Lqrp;->b()Lorm;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    new-instance v2, Lnwe;

    .line 25
    .line 26
    const/16 v3, 0x10

    .line 27
    .line 28
    const/4 v4, 0x0

    .line 29
    invoke-direct {v2, p0, v0, v3, v4}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 30
    .line 31
    .line 32
    new-instance v0, Louh;

    .line 33
    .line 34
    const/16 v3, 0x8

    .line 35
    .line 36
    invoke-direct {v0, p0, v3}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    sget-object v3, Lyav;->a:Lyav;

    .line 40
    .line 41
    invoke-virtual {v1, v2, v0, v3}, Lorm;->G(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)V

    .line 42
    .line 43
    .line 44
    new-instance v0, Lkpu;

    .line 45
    .line 46
    const/16 v2, 0xf

    .line 47
    .line 48
    invoke-direct {v0, p0, v2}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    iget-object v2, p0, Lqro;->b:Lycf;

    .line 52
    .line 53
    invoke-virtual {v1, v0, v2}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    iput-object v0, p0, Lqro;->g:Lorm;

    .line 58
    .line 59
    :cond_1
    iget-object v0, p0, Lqro;->g:Lorm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 60
    .line 61
    monitor-exit p0

    .line 62
    return-object v0

    .line 63
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 64
    throw v0

    .line 65
    :catchall_0
    move-exception v0

    .line 66
    goto :goto_0
.end method

.method public final e(I)Ljava/lang/Object;
    .locals 12

    .line 1
    const/4 v0, 0x3

    .line 2
    const/4 v1, 0x2

    .line 3
    const/4 v2, 0x0

    .line 4
    const/4 v3, 0x1

    .line 5
    if-ltz p1, :cond_f

    .line 6
    .line 7
    iget-object v4, p0, Lqro;->d:Lqrp;

    .line 8
    .line 9
    invoke-interface {v4}, Lqrp;->a()I

    .line 10
    .line 11
    .line 12
    move-result v5

    .line 13
    if-ge p1, v5, :cond_f

    .line 14
    .line 15
    iget-object p0, p0, Lqro;->c:Lmph;

    .line 16
    .line 17
    invoke-interface {p0}, Lmph;->e()Lj$/time/Instant;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    invoke-interface {v4, p1}, Lqrp;->c(I)Lwyx;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    invoke-interface {p0}, Lmph;->e()Lj$/time/Instant;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    invoke-static {v5, v4}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    invoke-virtual {v4}, Lj$/time/Duration;->toMillis()J

    .line 34
    .line 35
    .line 36
    invoke-interface {p0}, Lmph;->e()Lj$/time/Instant;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 41
    .line 42
    .line 43
    move-result v5

    .line 44
    if-nez v5, :cond_e

    .line 45
    .line 46
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    check-cast v5, Labec;

    .line 51
    .line 52
    iget v5, v5, Labec;->c:I

    .line 53
    .line 54
    invoke-static {v5}, La;->az(I)I

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    if-nez v5, :cond_0

    .line 59
    .line 60
    move v5, v3

    .line 61
    :cond_0
    add-int/lit8 v5, v5, -0x1

    .line 62
    .line 63
    const/4 v6, 0x4

    .line 64
    if-eq v5, v3, :cond_8

    .line 65
    .line 66
    if-eq v5, v1, :cond_6

    .line 67
    .line 68
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 69
    .line 70
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 71
    .line 72
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    check-cast p1, Labec;

    .line 77
    .line 78
    iget p1, p1, Labec;->c:I

    .line 79
    .line 80
    invoke-static {p1}, La;->az(I)I

    .line 81
    .line 82
    .line 83
    move-result p1

    .line 84
    if-eqz p1, :cond_5

    .line 85
    .line 86
    if-eq p1, v3, :cond_5

    .line 87
    .line 88
    if-eq p1, v1, :cond_4

    .line 89
    .line 90
    if-eq p1, v0, :cond_3

    .line 91
    .line 92
    if-eq p1, v6, :cond_2

    .line 93
    .line 94
    const/4 v0, 0x5

    .line 95
    if-eq p1, v0, :cond_1

    .line 96
    .line 97
    const-string p1, "BINARY"

    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_1
    const-string p1, "STRING"

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_2
    const-string p1, "DOUBLE"

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_3
    const-string p1, "FLOAT"

    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_4
    const-string p1, "INT64"

    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_5
    const-string p1, "UNKNOWN"

    .line 113
    .line 114
    :goto_0
    new-array v0, v3, [Ljava/lang/Object;

    .line 115
    .line 116
    aput-object p1, v0, v2

    .line 117
    .line 118
    const-string p1, "Unsupported feature type: %s"

    .line 119
    .line 120
    invoke-static {v4, p1, v0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    throw p0

    .line 128
    :cond_6
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    check-cast v0, Labec;

    .line 133
    .line 134
    iget-object v0, v0, Labec;->e:Laaxk;

    .line 135
    .line 136
    invoke-interface {v0}, Laaxk;->size()I

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    new-instance v1, Lcom/google/research/scam/android/InMemoryFloatPartition;

    .line 141
    .line 142
    invoke-direct {v1, v0}, Lcom/google/research/scam/android/InMemoryFloatPartition;-><init>(I)V

    .line 143
    .line 144
    .line 145
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 146
    .line 147
    .line 148
    move-result v5

    .line 149
    int-to-long v7, v5

    .line 150
    invoke-virtual {v1, v7, v8}, Lcom/google/research/scam/android/InMemoryFloatPartition;->c(J)V

    .line 151
    .line 152
    .line 153
    new-array v5, v0, [F

    .line 154
    .line 155
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 156
    .line 157
    .line 158
    move-result-object v7

    .line 159
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 160
    .line 161
    .line 162
    move-result v8

    .line 163
    if-eqz v8, :cond_a

    .line 164
    .line 165
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v8

    .line 169
    check-cast v8, Labec;

    .line 170
    .line 171
    move v9, v2

    .line 172
    :goto_2
    if-ge v9, v0, :cond_7

    .line 173
    .line 174
    iget-object v10, v8, Labec;->e:Laaxk;

    .line 175
    .line 176
    invoke-interface {v10, v9}, Laaxk;->d(I)F

    .line 177
    .line 178
    .line 179
    move-result v10

    .line 180
    aput v10, v5, v9

    .line 181
    .line 182
    add-int/lit8 v9, v9, 0x1

    .line 183
    .line 184
    goto :goto_2

    .line 185
    :cond_7
    iget-object v8, v8, Labec;->d:Laawg;

    .line 186
    .line 187
    invoke-virtual {v8}, Laawg;->w()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v8

    .line 191
    iget-object v9, v1, Lcom/google/research/scam/android/InMemoryFloatPartition;->a:Ljava/util/ArrayList;

    .line 192
    .line 193
    invoke-virtual {v9, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    iget-wide v8, v1, Lcom/google/research/scam/android/InMemoryFloatPartition;->d:J

    .line 197
    .line 198
    invoke-virtual {v1, v8, v9, v5}, Lcom/google/research/scam/android/InMemoryFloatPartition;->addDatapointImpl(J[F)V

    .line 199
    .line 200
    .line 201
    goto :goto_1

    .line 202
    :cond_8
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    check-cast v0, Labec;

    .line 207
    .line 208
    iget-object v0, v0, Labec;->f:Laaxo;

    .line 209
    .line 210
    invoke-interface {v0}, Laaxo;->size()I

    .line 211
    .line 212
    .line 213
    move-result v0

    .line 214
    new-instance v1, Lcom/google/research/scam/android/InMemoryUint8Partition;

    .line 215
    .line 216
    invoke-direct {v1, v0}, Lcom/google/research/scam/android/InMemoryUint8Partition;-><init>(I)V

    .line 217
    .line 218
    .line 219
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 220
    .line 221
    .line 222
    move-result v5

    .line 223
    int-to-long v7, v5

    .line 224
    invoke-virtual {v1, v7, v8}, Lcom/google/research/scam/android/InMemoryUint8Partition;->c(J)V

    .line 225
    .line 226
    .line 227
    new-array v5, v0, [B

    .line 228
    .line 229
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 230
    .line 231
    .line 232
    move-result-object v7

    .line 233
    :goto_3
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 234
    .line 235
    .line 236
    move-result v8

    .line 237
    if-eqz v8, :cond_a

    .line 238
    .line 239
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v8

    .line 243
    check-cast v8, Labec;

    .line 244
    .line 245
    move v9, v2

    .line 246
    :goto_4
    if-ge v9, v0, :cond_9

    .line 247
    .line 248
    iget-object v10, v8, Labec;->f:Laaxo;

    .line 249
    .line 250
    invoke-interface {v10, v9}, Laaxo;->a(I)J

    .line 251
    .line 252
    .line 253
    move-result-wide v10

    .line 254
    long-to-int v10, v10

    .line 255
    int-to-byte v10, v10

    .line 256
    aput-byte v10, v5, v9

    .line 257
    .line 258
    add-int/lit8 v9, v9, 0x1

    .line 259
    .line 260
    goto :goto_4

    .line 261
    :cond_9
    iget-object v8, v8, Labec;->d:Laawg;

    .line 262
    .line 263
    invoke-virtual {v8}, Laawg;->w()Ljava/lang/String;

    .line 264
    .line 265
    .line 266
    move-result-object v8

    .line 267
    iget-object v9, v1, Lcom/google/research/scam/android/InMemoryUint8Partition;->a:Ljava/util/ArrayList;

    .line 268
    .line 269
    invoke-virtual {v9, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 270
    .line 271
    .line 272
    iget-wide v8, v1, Lcom/google/research/scam/android/InMemoryUint8Partition;->d:J

    .line 273
    .line 274
    invoke-virtual {v1, v8, v9, v5}, Lcom/google/research/scam/android/InMemoryUint8Partition;->addDatapointImpl(J[B)V

    .line 275
    .line 276
    .line 277
    goto :goto_3

    .line 278
    :cond_a
    new-instance v0, Lwza;

    .line 279
    .line 280
    invoke-direct {v0, v6}, Lwza;-><init>(I)V

    .line 281
    .line 282
    .line 283
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 284
    .line 285
    .line 286
    move-result-object p1

    .line 287
    :goto_5
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 288
    .line 289
    .line 290
    move-result v2

    .line 291
    if-eqz v2, :cond_d

    .line 292
    .line 293
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object v2

    .line 297
    check-cast v2, Labec;

    .line 298
    .line 299
    iget v5, v2, Labec;->b:I

    .line 300
    .line 301
    and-int/lit16 v5, v5, 0x80

    .line 302
    .line 303
    if-eqz v5, :cond_c

    .line 304
    .line 305
    iget-object v5, v2, Labec;->d:Laawg;

    .line 306
    .line 307
    invoke-virtual {v5}, Laawg;->w()Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v5

    .line 311
    iget-object v2, v2, Labec;->g:Labeb;

    .line 312
    .line 313
    if-nez v2, :cond_b

    .line 314
    .line 315
    sget-object v2, Labeb;->a:Labeb;

    .line 316
    .line 317
    :cond_b
    iget-wide v6, v2, Labeb;->b:J

    .line 318
    .line 319
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 320
    .line 321
    .line 322
    move-result-object v2

    .line 323
    invoke-virtual {v0, v5, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 324
    .line 325
    .line 326
    :cond_c
    goto :goto_5

    .line 327
    :cond_d
    new-instance p1, Lqrs;

    .line 328
    .line 329
    invoke-virtual {v0, v3}, Lwza;->f(Z)Lwze;

    .line 330
    .line 331
    .line 332
    move-result-object v0

    .line 333
    invoke-direct {p1, v1, v0}, Lqrs;-><init>(Labef;Lwze;)V

    .line 334
    .line 335
    .line 336
    invoke-interface {p0}, Lmph;->e()Lj$/time/Instant;

    .line 337
    .line 338
    .line 339
    move-result-object p0

    .line 340
    invoke-static {v4, p0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 341
    .line 342
    .line 343
    move-result-object p0

    .line 344
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 345
    .line 346
    .line 347
    return-object p1

    .line 348
    :cond_e
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 349
    .line 350
    const-string p1, "Data points cannot be empty."

    .line 351
    .line 352
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 353
    .line 354
    .line 355
    throw p0

    .line 356
    :cond_f
    iget-object v4, p0, Lqro;->f:Lqrz;

    .line 357
    .line 358
    iget-object v4, v4, Lqrz;->a:Ljava/lang/String;

    .line 359
    .line 360
    new-instance v5, Ljava/lang/IndexOutOfBoundsException;

    .line 361
    .line 362
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 363
    .line 364
    .line 365
    move-result-object p1

    .line 366
    new-array v0, v0, [Ljava/lang/Object;

    .line 367
    .line 368
    aput-object p1, v0, v3

    .line 369
    .line 370
    iget-object p0, p0, Lqro;->d:Lqrp;

    .line 371
    .line 372
    invoke-interface {p0}, Lqrp;->a()I

    .line 373
    .line 374
    .line 375
    move-result p0

    .line 376
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 377
    .line 378
    .line 379
    move-result-object p0

    .line 380
    aput-object v4, v0, v2

    .line 381
    .line 382
    aput-object p0, v0, v1

    .line 383
    .line 384
    const-string p0, "%s: partitionIndex is out of range: %d, total partition count: %d"

    .line 385
    .line 386
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 387
    .line 388
    .line 389
    move-result-object p0

    .line 390
    invoke-direct {v5, p0}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    throw v5
.end method

.method public final declared-synchronized f()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqro;->d:Lqrp;

    .line 3
    .line 4
    invoke-interface {v0}, Lqrp;->e()V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lqro;->e:Ljava/util/Map;

    .line 8
    .line 9
    invoke-interface {v0}, Ljava/util/Map;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    .line 11
    .line 12
    monitor-exit p0

    .line 13
    return-void

    .line 14
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    throw v0

    .line 16
    :catchall_0
    move-exception v0

    .line 17
    goto :goto_0
.end method
