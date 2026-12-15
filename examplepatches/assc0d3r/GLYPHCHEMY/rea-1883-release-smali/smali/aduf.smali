.class public final Laduf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Laduf;

.field private static final e:Ljava/util/logging/Logger;


# instance fields
.field public final b:Ljava/util/logging/Logger;

.field public c:I

.field public final d:Lzxb;

.field private f:I

.field private g:Z

.field private h:J

.field private i:I

.field private final j:Ljava/util/List;

.field private final k:Ljava/util/List;

.field private final l:Ljava/lang/Runnable;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-class v0, Laduf;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/util/logging/Logger;->getLogger(Ljava/lang/String;)Ljava/util/logging/Logger;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v1, "getLogger(...)"

    .line 12
    .line 13
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Laduf;->e:Ljava/util/logging/Logger;

    .line 17
    .line 18
    new-instance v1, Laduf;

    .line 19
    .line 20
    new-instance v2, Lzxb;

    .line 21
    .line 22
    sget-object v3, Ladtq;->b:Ljava/lang/String;

    .line 23
    .line 24
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    new-instance v4, Ladtp;

    .line 29
    .line 30
    const-string v5, " TaskRunner"

    .line 31
    .line 32
    invoke-virtual {v3, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    const/4 v5, 0x1

    .line 37
    invoke-direct {v4, v3, v5}, Ladtp;-><init>(Ljava/lang/String;Z)V

    .line 38
    .line 39
    .line 40
    invoke-direct {v2, v4}, Lzxb;-><init>(Ljava/util/concurrent/ThreadFactory;)V

    .line 41
    .line 42
    .line 43
    invoke-direct {v1, v2, v0}, Laduf;-><init>(Lzxb;Ljava/util/logging/Logger;)V

    .line 44
    .line 45
    .line 46
    sput-object v1, Laduf;->a:Laduf;

    .line 47
    .line 48
    return-void
.end method

.method public constructor <init>(Lzxb;Ljava/util/logging/Logger;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "logger"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Laduf;->d:Lzxb;

    .line 12
    .line 13
    iput-object p2, p0, Laduf;->b:Ljava/util/logging/Logger;

    .line 14
    .line 15
    const/16 p1, 0x2710

    .line 16
    .line 17
    iput p1, p0, Laduf;->f:I

    .line 18
    .line 19
    new-instance p1, Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Laduf;->j:Ljava/util/List;

    .line 25
    .line 26
    new-instance p1, Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object p1, p0, Laduf;->k:Ljava/util/List;

    .line 32
    .line 33
    new-instance p1, Lybo;

    .line 34
    .line 35
    const/16 p2, 0x12

    .line 36
    .line 37
    invoke-direct {p1, p0, p2}, Lybo;-><init>(Laduf;I)V

    .line 38
    .line 39
    .line 40
    iput-object p1, p0, Laduf;->l:Ljava/lang/Runnable;

    .line 41
    .line 42
    return-void
.end method

.method private final e()V
    .locals 2

    .line 1
    sget-object v0, Ladtq;->a:Ljava/util/TimeZone;

    .line 2
    .line 3
    iget v0, p0, Laduf;->i:I

    .line 4
    .line 5
    iget v1, p0, Laduf;->c:I

    .line 6
    .line 7
    if-gt v0, v1, :cond_1

    .line 8
    .line 9
    add-int/lit8 v0, v0, 0x1

    .line 10
    .line 11
    iput v0, p0, Laduf;->i:I

    .line 12
    .line 13
    iget-object v0, p0, Laduf;->d:Lzxb;

    .line 14
    .line 15
    iget-object p0, p0, Laduf;->l:Ljava/lang/Runnable;

    .line 16
    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    const-string v1, "runnable"

    .line 20
    .line 21
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    iget-object v0, v0, Lzxb;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Ljava/util/concurrent/ThreadPoolExecutor;

    .line 27
    .line 28
    invoke-virtual {v0, p0}, Ljava/util/concurrent/ThreadPoolExecutor;->execute(Ljava/lang/Runnable;)V

    .line 29
    .line 30
    .line 31
    :cond_1
    return-void
.end method


# virtual methods
.method public final a()Laduc;
    .locals 15

    .line 1
    sget-object v0, Ladtq;->a:Ljava/util/TimeZone;

    .line 2
    .line 3
    :goto_0
    iget-object v0, p0, Laduf;->k:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x0

    .line 10
    if-nez v1, :cond_c

    .line 11
    .line 12
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 13
    .line 14
    .line 15
    move-result-wide v3

    .line 16
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    const-wide v5, 0x7fffffffffffffffL

    .line 21
    .line 22
    .line 23
    .line 24
    .line 25
    move-object v1, v2

    .line 26
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v7

    .line 30
    const/4 v8, 0x1

    .line 31
    const-wide/16 v9, 0x0

    .line 32
    .line 33
    const/4 v11, 0x0

    .line 34
    if-eqz v7, :cond_2

    .line 35
    .line 36
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v7

    .line 40
    check-cast v7, Ladue;

    .line 41
    .line 42
    iget-object v7, v7, Ladue;->e:Ljava/util/List;

    .line 43
    .line 44
    invoke-interface {v7, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v7

    .line 48
    check-cast v7, Laduc;

    .line 49
    .line 50
    iget-wide v12, v7, Laduc;->e:J

    .line 51
    .line 52
    sub-long/2addr v12, v3

    .line 53
    invoke-static {v9, v10, v12, v13}, Ljava/lang/Math;->max(JJ)J

    .line 54
    .line 55
    .line 56
    move-result-wide v12

    .line 57
    cmp-long v14, v12, v9

    .line 58
    .line 59
    if-lez v14, :cond_0

    .line 60
    .line 61
    invoke-static {v12, v13, v5, v6}, Ljava/lang/Math;->min(JJ)J

    .line 62
    .line 63
    .line 64
    move-result-wide v5

    .line 65
    goto :goto_2

    .line 66
    :cond_0
    if-eqz v1, :cond_1

    .line 67
    .line 68
    move v0, v8

    .line 69
    goto :goto_3

    .line 70
    :cond_1
    move-object v1, v7

    .line 71
    :goto_2
    goto :goto_1

    .line 72
    :cond_2
    move v0, v11

    .line 73
    :goto_3
    if-eqz v1, :cond_6

    .line 74
    .line 75
    const-wide/16 v2, -0x1

    .line 76
    .line 77
    iput-wide v2, v1, Laduc;->e:J

    .line 78
    .line 79
    iget-object v2, v1, Laduc;->d:Ladue;

    .line 80
    .line 81
    if-nez v2, :cond_3

    .line 82
    .line 83
    invoke-static {}, Lacyo;->g()V

    .line 84
    .line 85
    .line 86
    :cond_3
    iget-object v3, v2, Ladue;->e:Ljava/util/List;

    .line 87
    .line 88
    invoke-interface {v3, v1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    iget-object v3, p0, Laduf;->k:Ljava/util/List;

    .line 92
    .line 93
    invoke-interface {v3, v2}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    iput-object v1, v2, Ladue;->d:Laduc;

    .line 97
    .line 98
    iget-object v4, p0, Laduf;->j:Ljava/util/List;

    .line 99
    .line 100
    invoke-interface {v4, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    if-nez v0, :cond_4

    .line 104
    .line 105
    iget-boolean v0, p0, Laduf;->g:Z

    .line 106
    .line 107
    if-nez v0, :cond_5

    .line 108
    .line 109
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    .line 110
    .line 111
    .line 112
    move-result v0

    .line 113
    if-nez v0, :cond_5

    .line 114
    .line 115
    :cond_4
    invoke-direct {p0}, Laduf;->e()V

    .line 116
    .line 117
    .line 118
    :cond_5
    move-object v2, v1

    .line 119
    goto :goto_9

    .line 120
    :cond_6
    iget-boolean v0, p0, Laduf;->g:Z

    .line 121
    .line 122
    if-eqz v0, :cond_7

    .line 123
    .line 124
    iget-wide v0, p0, Laduf;->h:J

    .line 125
    .line 126
    sub-long/2addr v0, v3

    .line 127
    cmp-long v0, v5, v0

    .line 128
    .line 129
    if-gez v0, :cond_c

    .line 130
    .line 131
    invoke-virtual {p0}, Ljava/lang/Object;->notify()V

    .line 132
    .line 133
    .line 134
    goto :goto_9

    .line 135
    :cond_7
    iput-boolean v8, p0, Laduf;->g:Z

    .line 136
    .line 137
    add-long/2addr v3, v5

    .line 138
    iput-wide v3, p0, Laduf;->h:J

    .line 139
    .line 140
    cmp-long v0, v5, v9

    .line 141
    .line 142
    if-lez v0, :cond_b

    .line 143
    .line 144
    const-wide/32 v0, 0xf4240

    .line 145
    .line 146
    .line 147
    :try_start_0
    div-long v2, v5, v0
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 148
    .line 149
    invoke-static {v2, v3}, Ljava/lang/Long;->signum(J)I

    .line 150
    .line 151
    .line 152
    mul-long/2addr v0, v2

    .line 153
    sub-long/2addr v5, v0

    .line 154
    long-to-int v0, v5

    .line 155
    :try_start_1
    invoke-virtual {p0, v2, v3, v0}, Ljava/lang/Object;->wait(JI)V
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 156
    .line 157
    .line 158
    goto :goto_7

    .line 159
    :catch_0
    :try_start_2
    iget-object v0, p0, Laduf;->j:Ljava/util/List;

    .line 160
    .line 161
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 162
    .line 163
    .line 164
    move-result v1

    .line 165
    goto :goto_5

    .line 166
    :goto_4
    if-ltz v1, :cond_8

    .line 167
    .line 168
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v2

    .line 172
    check-cast v2, Ladue;

    .line 173
    .line 174
    invoke-virtual {v2}, Ladue;->c()Z

    .line 175
    .line 176
    .line 177
    :goto_5
    add-int/lit8 v1, v1, -0x1

    .line 178
    .line 179
    goto :goto_4

    .line 180
    :cond_8
    iget-object v0, p0, Laduf;->k:Ljava/util/List;

    .line 181
    .line 182
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 183
    .line 184
    .line 185
    move-result v1

    .line 186
    add-int/lit8 v1, v1, -0x1

    .line 187
    .line 188
    :goto_6
    if-ltz v1, :cond_a

    .line 189
    .line 190
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v2

    .line 194
    check-cast v2, Ladue;

    .line 195
    .line 196
    invoke-virtual {v2}, Ladue;->c()Z

    .line 197
    .line 198
    .line 199
    iget-object v2, v2, Ladue;->e:Ljava/util/List;

    .line 200
    .line 201
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 202
    .line 203
    .line 204
    move-result v2

    .line 205
    if-eqz v2, :cond_9

    .line 206
    .line 207
    invoke-interface {v0, v1}, Ljava/util/List;->remove(I)Ljava/lang/Object;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 208
    .line 209
    .line 210
    :cond_9
    add-int/lit8 v1, v1, -0x1

    .line 211
    .line 212
    goto :goto_6

    .line 213
    :cond_a
    iput-boolean v11, p0, Laduf;->g:Z

    .line 214
    .line 215
    goto :goto_8

    .line 216
    :catchall_0
    move-exception v0

    .line 217
    iput-boolean v11, p0, Laduf;->g:Z

    .line 218
    .line 219
    throw v0

    .line 220
    :cond_b
    :goto_7
    iput-boolean v11, p0, Laduf;->g:Z

    .line 221
    .line 222
    :goto_8
    goto/16 :goto_0

    .line 223
    .line 224
    :cond_c
    :goto_9
    return-object v2
.end method

.method public final b()Ladue;
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Laduf;->f:I

    .line 3
    .line 4
    add-int/lit8 v1, v0, 0x1

    .line 5
    .line 6
    iput v1, p0, Laduf;->f:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    monitor-exit p0

    .line 9
    new-instance v1, Ladue;

    .line 10
    .line 11
    new-instance v2, Ljava/lang/StringBuilder;

    .line 12
    .line 13
    const-string v3, "Q"

    .line 14
    .line 15
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 19
    .line 20
    .line 21
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-direct {v1, p0, v0}, Ladue;-><init>(Laduf;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    return-object v1

    .line 29
    :catchall_0
    move-exception v0

    .line 30
    monitor-exit p0

    .line 31
    throw v0
.end method

.method public final c(Laduc;JZ)V
    .locals 4

    .line 1
    sget-object v0, Ladtq;->a:Ljava/util/TimeZone;

    .line 2
    .line 3
    iget-object v0, p1, Laduc;->d:Ladue;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lacyo;->g()V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v1, v0, Ladue;->d:Laduc;

    .line 11
    .line 12
    if-ne v1, p1, :cond_3

    .line 13
    .line 14
    iget-boolean v1, v0, Ladue;->f:Z

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    iput-boolean v2, v0, Ladue;->f:Z

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    iput-object v2, v0, Ladue;->d:Laduc;

    .line 21
    .line 22
    iget-object v2, p0, Laduf;->j:Ljava/util/List;

    .line 23
    .line 24
    invoke-interface {v2, v0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    const-wide/16 v2, -0x1

    .line 28
    .line 29
    cmp-long v2, p2, v2

    .line 30
    .line 31
    if-eqz v2, :cond_1

    .line 32
    .line 33
    if-nez v1, :cond_1

    .line 34
    .line 35
    iget-boolean v1, v0, Ladue;->c:Z

    .line 36
    .line 37
    if-nez v1, :cond_1

    .line 38
    .line 39
    const/4 v1, 0x1

    .line 40
    invoke-virtual {v0, p1, p2, p3, v1}, Ladue;->d(Laduc;JZ)Z

    .line 41
    .line 42
    .line 43
    :cond_1
    iget-object p1, v0, Ladue;->e:Ljava/util/List;

    .line 44
    .line 45
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    if-nez p1, :cond_2

    .line 50
    .line 51
    iget-object p1, p0, Laduf;->k:Ljava/util/List;

    .line 52
    .line 53
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    if-nez p4, :cond_2

    .line 57
    .line 58
    invoke-direct {p0}, Laduf;->e()V

    .line 59
    .line 60
    .line 61
    :cond_2
    return-void

    .line 62
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 63
    .line 64
    const-string p1, "Check failed."

    .line 65
    .line 66
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    throw p0
.end method

.method public final d(Ladue;)V
    .locals 2

    .line 1
    sget-object v0, Ladtq;->a:Ljava/util/TimeZone;

    .line 2
    .line 3
    iget-object v0, p1, Ladue;->d:Laduc;

    .line 4
    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p1, Ladue;->e:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iget-object v1, p0, Laduf;->k:Ljava/util/List;

    .line 14
    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    sget v0, Ladto;->a:I

    .line 18
    .line 19
    invoke-interface {v1, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-nez v0, :cond_1

    .line 24
    .line 25
    invoke-interface {v1, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-interface {v1, p1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    :cond_1
    :goto_0
    iget-boolean p1, p0, Laduf;->g:Z

    .line 33
    .line 34
    if-eqz p1, :cond_2

    .line 35
    .line 36
    invoke-virtual {p0}, Ljava/lang/Object;->notify()V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_2
    invoke-direct {p0}, Laduf;->e()V

    .line 41
    .line 42
    .line 43
    :goto_1
    return-void
.end method
