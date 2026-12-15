.class public final Lmio;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmhe;


# static fields
.field private static final f:Lueq;


# instance fields
.field public final a:Lmhn;

.field public final b:Ljava/lang/Object;

.field public c:Z

.field private final d:Lmia;

.field private final e:Lmid;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lueq;

    .line 2
    .line 3
    const-string v1, "TrustedTimeClientAdapter"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lueq;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lmio;->f:Lueq;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lmia;Lmhn;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lmio;->b:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lmia;

    .line 16
    .line 17
    iput-object v0, p0, Lmio;->d:Lmia;

    .line 18
    .line 19
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p2

    .line 23
    check-cast p2, Lmhn;

    .line 24
    .line 25
    iput-object p2, p0, Lmio;->a:Lmhn;

    .line 26
    .line 27
    new-instance p2, Lmif;

    .line 28
    .line 29
    const/4 v0, 0x2

    .line 30
    invoke-direct {p2, p0, v0}, Lmif;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    iput-object p2, p0, Lmio;->e:Lmid;

    .line 34
    .line 35
    invoke-interface {p1, p2}, Lmia;->d(Lmid;)V

    .line 36
    .line 37
    .line 38
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Long;
    .locals 14

    .line 1
    iget-object v1, p0, Lmio;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v1

    .line 4
    :try_start_0
    iget-boolean v0, p0, Lmio;->c:Z

    .line 5
    .line 6
    if-nez v0, :cond_8

    .line 7
    .line 8
    iget-object p0, p0, Lmio;->a:Lmhn;

    .line 9
    .line 10
    invoke-virtual {p0}, Lmic;->c()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    move-object v3, p0

    .line 15
    check-cast v3, Lmik;

    .line 16
    .line 17
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    const/4 p0, 0x0

    .line 19
    if-eqz v3, :cond_6

    .line 20
    .line 21
    iget-object v0, v3, Lmik;->a:Lmhz;

    .line 22
    .line 23
    iget-object v1, v0, Lmhz;->c:Lmhd;

    .line 24
    .line 25
    iget-object v2, v1, Lmhd;->a:Lmhy;

    .line 26
    .line 27
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 28
    .line 29
    .line 30
    move-result-wide v4

    .line 31
    new-instance v7, Lmhd;

    .line 32
    .line 33
    invoke-direct {v7, v2, v4, v5}, Lmhd;-><init>(Lmhy;J)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v2, v1, v7}, Lmhy;->b(Lmhd;Lmhd;)J

    .line 37
    .line 38
    .line 39
    move-result-wide v4

    .line 40
    iget-object v6, v0, Lmhz;->b:Lmhg;

    .line 41
    .line 42
    iget-wide v8, v6, Lmhg;->a:J

    .line 43
    .line 44
    iget v6, v6, Lmhg;->b:I

    .line 45
    .line 46
    const v10, 0xf4240

    .line 47
    .line 48
    .line 49
    div-int/2addr v6, v10

    .line 50
    const-wide/16 v10, 0x0

    .line 51
    .line 52
    cmp-long v12, v8, v10

    .line 53
    .line 54
    if-gez v12, :cond_0

    .line 55
    .line 56
    if-lez v6, :cond_0

    .line 57
    .line 58
    const-wide/16 v12, 0x1

    .line 59
    .line 60
    add-long/2addr v8, v12

    .line 61
    add-int/lit16 v6, v6, -0x3e8

    .line 62
    .line 63
    :cond_0
    const-wide/16 v12, 0x3e8

    .line 64
    .line 65
    invoke-static {v8, v9, v12, v13}, Lkwf;->o(JJ)J

    .line 66
    .line 67
    .line 68
    move-result-wide v8

    .line 69
    int-to-long v12, v6

    .line 70
    add-long/2addr v8, v12

    .line 71
    invoke-static {v8, v9, v4, v5}, La;->D(JJ)J

    .line 72
    .line 73
    .line 74
    move-result-wide v8

    .line 75
    cmp-long v6, v4, v10

    .line 76
    .line 77
    const/4 v12, 0x1

    .line 78
    const/4 v13, 0x0

    .line 79
    if-lez v6, :cond_1

    .line 80
    .line 81
    iget-object v6, v0, Lmhz;->d:Lwyx;

    .line 82
    .line 83
    invoke-static {v6, v4, v5}, Lmik;->a(Ljava/util/List;J)[J

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    goto :goto_0

    .line 88
    :cond_1
    if-gez v6, :cond_2

    .line 89
    .line 90
    iget-object v6, v0, Lmhz;->e:Lwyx;

    .line 91
    .line 92
    invoke-static {v6, v4, v5}, Lmik;->a(Ljava/util/List;J)[J

    .line 93
    .line 94
    .line 95
    move-result-object v4

    .line 96
    goto :goto_0

    .line 97
    :cond_2
    const/4 v4, 0x2

    .line 98
    new-array v4, v4, [J

    .line 99
    .line 100
    aput-wide v10, v4, v13

    .line 101
    .line 102
    aput-wide v10, v4, v12

    .line 103
    .line 104
    :goto_0
    aget-wide v5, v4, v13

    .line 105
    .line 106
    aget-wide v10, v4, v12

    .line 107
    .line 108
    invoke-static {v8, v9, v5, v6}, La;->D(JJ)J

    .line 109
    .line 110
    .line 111
    move-result-wide v4

    .line 112
    iget-object v6, v7, Lmhd;->a:Lmhy;

    .line 113
    .line 114
    if-ne v2, v6, :cond_7

    .line 115
    .line 116
    iget-object v6, v2, Lmhy;->a:Ljava/lang/Long;

    .line 117
    .line 118
    if-eqz v6, :cond_3

    .line 119
    .line 120
    invoke-virtual {v2, v1, v7}, Lmhy;->b(Lmhd;Lmhd;)J

    .line 121
    .line 122
    .line 123
    move-result-wide v8

    .line 124
    invoke-static {v8, v9}, Ljava/lang/Math;->abs(J)J

    .line 125
    .line 126
    .line 127
    move-result-wide v8

    .line 128
    iget v1, v2, Lmhy;->b:I

    .line 129
    .line 130
    if-nez v1, :cond_4

    .line 131
    .line 132
    const-wide/32 v1, 0x5265c00

    .line 133
    .line 134
    .line 135
    cmp-long v1, v8, v1

    .line 136
    .line 137
    if-lez v1, :cond_4

    .line 138
    .line 139
    :cond_3
    move-object v1, p0

    .line 140
    goto :goto_1

    .line 141
    :cond_4
    invoke-virtual {v6}, Ljava/lang/Long;->longValue()J

    .line 142
    .line 143
    .line 144
    move-result-wide v1

    .line 145
    invoke-static {v1, v2, v8, v9}, Lkvl;->h(JJ)J

    .line 146
    .line 147
    .line 148
    move-result-wide v1

    .line 149
    const-wide/32 v8, 0xf4240

    .line 150
    .line 151
    .line 152
    div-long/2addr v1, v8

    .line 153
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    :goto_1
    if-eqz v1, :cond_5

    .line 158
    .line 159
    iget-object p0, v0, Lmhz;->a:Lmhf;

    .line 160
    .line 161
    invoke-virtual {p0}, Lmhf;->a()J

    .line 162
    .line 163
    .line 164
    move-result-wide v8

    .line 165
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 166
    .line 167
    .line 168
    move-result-wide v0

    .line 169
    invoke-static {v0, v1, v8, v9}, La;->D(JJ)J

    .line 170
    .line 171
    .line 172
    move-result-wide v0

    .line 173
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 178
    .line 179
    .line 180
    invoke-static {v0, v1, v10, v11}, La;->D(JJ)J

    .line 181
    .line 182
    .line 183
    move-result-wide v0

    .line 184
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    :cond_5
    move-object v6, p0

    .line 189
    new-instance v2, Lmhh;

    .line 190
    .line 191
    invoke-direct/range {v2 .. v7}, Lmhh;-><init>(Lmik;JLjava/lang/Long;Lmhd;)V

    .line 192
    .line 193
    .line 194
    iget-wide v0, v2, Lmhh;->a:J

    .line 195
    .line 196
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    :cond_6
    return-object p0

    .line 201
    :cond_7
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 202
    .line 203
    const-string v0, "Ticks must be from the same origin"

    .line 204
    .line 205
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    throw p0

    .line 209
    :cond_8
    :try_start_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 210
    .line 211
    const-string v0, "dispose() has been called"

    .line 212
    .line 213
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    throw p0

    .line 217
    :goto_2
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 218
    throw p0

    .line 219
    :catchall_0
    move-exception v0

    .line 220
    move-object p0, v0

    .line 221
    goto :goto_2
.end method

.method protected final finalize()V
    .locals 4

    .line 1
    iget-object v0, p0, Lmio;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Lmio;->c:Z

    .line 5
    .line 6
    if-nez v1, :cond_1

    .line 7
    .line 8
    sget-object v1, Lmio;->f:Lueq;

    .line 9
    .line 10
    const-string v2, "finalize() causing dispose()"

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    new-array v3, v3, [Ljava/lang/Object;

    .line 14
    .line 15
    invoke-virtual {v1, v2, v3}, Lueq;->b(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 19
    :try_start_1
    iget-boolean v1, p0, Lmio;->c:Z

    .line 20
    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    invoke-static {v1}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 25
    .line 26
    .line 27
    monitor-exit v0

    .line 28
    goto :goto_1

    .line 29
    :cond_0
    iget-object v1, p0, Lmio;->a:Lmhn;

    .line 30
    .line 31
    invoke-virtual {v1}, Lmic;->e()V

    .line 32
    .line 33
    .line 34
    const/4 v1, 0x1

    .line 35
    iput-boolean v1, p0, Lmio;->c:Z

    .line 36
    .line 37
    iget-object v1, p0, Lmio;->d:Lmia;

    .line 38
    .line 39
    invoke-interface {v1}, Lmia;->a()Lmgt;

    .line 40
    .line 41
    .line 42
    monitor-exit v0

    .line 43
    goto :goto_1

    .line 44
    :goto_0
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 45
    :try_start_2
    throw p0

    .line 46
    :catchall_0
    move-exception p0

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    :goto_1
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 49
    invoke-super {p0}, Ljava/lang/Object;->finalize()V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :goto_2
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 54
    throw p0

    .line 55
    :catchall_1
    move-exception p0

    .line 56
    goto :goto_2
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    const-string v0, "TrustedTimeClientAdapter{internalTimeSignalSupplier="

    .line 2
    .line 3
    iget-object v1, p0, Lmio;->b:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    iget-object v2, p0, Lmio;->d:Lmia;

    .line 7
    .line 8
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    iget-object v3, p0, Lmio;->a:Lmhn;

    .line 13
    .line 14
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    iget-boolean p0, p0, Lmio;->c:Z

    .line 19
    .line 20
    new-instance v4, Ljava/lang/StringBuilder;

    .line 21
    .line 22
    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    const-string v0, ", apiListenersManager="

    .line 29
    .line 30
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    const-string v0, ", disposed="

    .line 37
    .line 38
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    const/16 p0, 0x7d

    .line 45
    .line 46
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    monitor-exit v1

    .line 54
    return-object p0

    .line 55
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 56
    throw p0

    .line 57
    :catchall_0
    move-exception p0

    .line 58
    goto :goto_0
.end method
