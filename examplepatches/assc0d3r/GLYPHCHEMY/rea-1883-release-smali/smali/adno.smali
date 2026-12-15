.class public final Ladno;
.super Ladns;
.source "PG"


# instance fields
.field public final a:Ladbg;


# direct methods
.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ladns;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ladnp;->a:Ladme;

    .line 5
    .line 6
    sget-object v1, Ladbh;->a:Ladbh;

    .line 7
    .line 8
    new-instance v2, Ladbg;

    .line 9
    .line 10
    invoke-direct {v2, v0, v1}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 11
    .line 12
    .line 13
    iput-object v2, p0, Ladno;->a:Ladbg;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a()Z
    .locals 1

    .line 1
    iget-object p0, p0, Ladns;->d:Ladbe;

    .line 2
    .line 3
    iget p0, p0, Ladbe;->b:I

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-static {p0, v0}, Ljava/lang/Math;->max(II)I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    if-nez p0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    :cond_0
    return v0
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Ladno;->c()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    sget-object v0, Lactx;->a:Lactx;

    .line 10
    .line 11
    return-object v0

    .line 12
    :cond_0
    invoke-static/range {p1 .. p1}, Lzws;->D(Lacvx;)Lacvx;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-static {v1}, Ladcl;->s(Lacvx;)Ladbs;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    :try_start_0
    new-instance v2, Ladnn;

    .line 21
    .line 22
    invoke-direct {v2, v0, v1}, Ladnn;-><init>(Ladno;Ladbs;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object v3, v0, Ladns;->d:Ladbe;

    .line 26
    .line 27
    sget-object v4, Ladbe;->a:Ljava/util/concurrent/atomic/AtomicIntegerFieldUpdater;

    .line 28
    .line 29
    invoke-virtual {v4, v3}, Ljava/util/concurrent/atomic/AtomicIntegerFieldUpdater;->getAndDecrement(Ljava/lang/Object;)I

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    const/4 v4, 0x1

    .line 34
    if-gt v3, v4, :cond_d

    .line 35
    .line 36
    if-lez v3, :cond_1

    .line 37
    .line 38
    sget-object v3, Lactx;->a:Lactx;

    .line 39
    .line 40
    iget-object v0, v0, Ladns;->e:Lacxx;

    .line 41
    .line 42
    invoke-interface {v2, v3, v0}, Ladbr;->h(Ljava/lang/Object;Lacxx;)V

    .line 43
    .line 44
    .line 45
    goto/16 :goto_3

    .line 46
    .line 47
    :cond_1
    iget-object v3, v0, Ladns;->b:Ladbg;

    .line 48
    .line 49
    iget-object v5, v3, Ladbg;->a:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast v5, Ladnu;

    .line 52
    .line 53
    iget-object v6, v0, Ladns;->c:Ladbf;

    .line 54
    .line 55
    invoke-virtual {v6}, Ladbf;->b()J

    .line 56
    .line 57
    .line 58
    move-result-wide v6

    .line 59
    sget-object v8, Ladnq;->a:Ladnq;

    .line 60
    .line 61
    sget v9, Ladnt;->f:I

    .line 62
    .line 63
    int-to-long v9, v9

    .line 64
    div-long v11, v6, v9

    .line 65
    .line 66
    :goto_1
    invoke-static {v5, v11, v12, v8}, Ladkz;->a(Ladla;JLacxw;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v13

    .line 70
    sget-object v14, Ladkz;->a:Ladme;

    .line 71
    .line 72
    if-eq v13, v14, :cond_3

    .line 73
    .line 74
    invoke-static {v13}, Ladmc;->b(Ljava/lang/Object;)Ladla;

    .line 75
    .line 76
    .line 77
    move-result-object v14

    .line 78
    :goto_2
    iget-object v15, v3, Ladbg;->a:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast v15, Ladla;

    .line 81
    .line 82
    move-object/from16 v16, v5

    .line 83
    .line 84
    iget-wide v4, v15, Ladla;->b:J

    .line 85
    .line 86
    move-wide/from16 v17, v4

    .line 87
    .line 88
    iget-wide v4, v14, Ladla;->b:J

    .line 89
    .line 90
    cmp-long v4, v17, v4

    .line 91
    .line 92
    if-gez v4, :cond_3

    .line 93
    .line 94
    invoke-virtual {v14}, Ladla;->u()Z

    .line 95
    .line 96
    .line 97
    move-result v4

    .line 98
    if-nez v4, :cond_2

    .line 99
    .line 100
    move-object/from16 v5, v16

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_2
    invoke-virtual {v3, v15, v14}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v4

    .line 107
    if-eqz v4, :cond_b

    .line 108
    .line 109
    invoke-virtual {v15}, Ladla;->s()Z

    .line 110
    .line 111
    .line 112
    move-result v3

    .line 113
    if-eqz v3, :cond_3

    .line 114
    .line 115
    invoke-virtual {v15}, Ladla;->p()V

    .line 116
    .line 117
    .line 118
    :cond_3
    invoke-static {v13}, Ladmc;->b(Ljava/lang/Object;)Ladla;

    .line 119
    .line 120
    .line 121
    move-result-object v3

    .line 122
    check-cast v3, Ladnu;

    .line 123
    .line 124
    rem-long/2addr v6, v9

    .line 125
    long-to-int v4, v6

    .line 126
    iget-object v5, v3, Ladnu;->c:Lzxb;

    .line 127
    .line 128
    invoke-virtual {v5, v4}, Lzxb;->z(I)Ladbg;

    .line 129
    .line 130
    .line 131
    move-result-object v6

    .line 132
    const/4 v7, 0x0

    .line 133
    invoke-virtual {v6, v7, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result v6

    .line 137
    if-eqz v6, :cond_4

    .line 138
    .line 139
    iget-object v0, v2, Ladnn;->a:Ladbs;

    .line 140
    .line 141
    invoke-virtual {v0, v3, v4}, Ladbs;->F(Ladla;I)V

    .line 142
    .line 143
    .line 144
    goto :goto_3

    .line 145
    :cond_4
    sget-object v3, Ladnt;->b:Ladme;

    .line 146
    .line 147
    sget-object v6, Ladnt;->c:Ladme;

    .line 148
    .line 149
    invoke-virtual {v5, v4}, Lzxb;->z(I)Ladbg;

    .line 150
    .line 151
    .line 152
    move-result-object v4

    .line 153
    invoke-virtual {v4, v3, v6}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 154
    .line 155
    .line 156
    move-result v3

    .line 157
    if-eqz v3, :cond_a

    .line 158
    .line 159
    invoke-static {v2}, Laeib;->k(Ljava/lang/Object;)I

    .line 160
    .line 161
    .line 162
    move-result v3

    .line 163
    if-eqz v3, :cond_6

    .line 164
    .line 165
    const/4 v4, 0x1

    .line 166
    if-ne v3, v4, :cond_5

    .line 167
    .line 168
    check-cast v2, Ladnk;

    .line 169
    .line 170
    sget-object v0, Lactx;->a:Lactx;

    .line 171
    .line 172
    iput-object v0, v2, Ladnk;->e:Ljava/lang/Object;

    .line 173
    .line 174
    goto :goto_3

    .line 175
    :cond_5
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 176
    .line 177
    const-string v3, "unexpected: "

    .line 178
    .line 179
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v2

    .line 186
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v2

    .line 190
    invoke-direct {v0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    throw v0

    .line 194
    :cond_6
    sget-object v3, Lactx;->a:Lactx;

    .line 195
    .line 196
    iget-object v0, v0, Ladns;->e:Lacxx;

    .line 197
    .line 198
    invoke-interface {v2, v3, v0}, Ladbr;->h(Ljava/lang/Object;Lacxx;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 199
    .line 200
    .line 201
    :goto_3
    invoke-virtual {v1}, Ladbs;->n()Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    sget-object v1, Lacwf;->a:Lacwf;

    .line 206
    .line 207
    if-ne v0, v1, :cond_7

    .line 208
    .line 209
    if-nez p1, :cond_7

    .line 210
    .line 211
    const-string v2, "frame"

    .line 212
    .line 213
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    :cond_7
    if-eq v0, v1, :cond_8

    .line 217
    .line 218
    sget-object v0, Lactx;->a:Lactx;

    .line 219
    .line 220
    :cond_8
    if-eq v0, v1, :cond_9

    .line 221
    .line 222
    sget-object v0, Lactx;->a:Lactx;

    .line 223
    .line 224
    :cond_9
    return-object v0

    .line 225
    :cond_a
    :try_start_1
    sget-boolean v3, Ladck;->a:Z

    .line 226
    .line 227
    goto :goto_4

    .line 228
    :cond_b
    invoke-virtual {v14}, Ladla;->s()Z

    .line 229
    .line 230
    .line 231
    move-result v5

    .line 232
    if-eqz v5, :cond_c

    .line 233
    .line 234
    invoke-virtual {v14}, Ladla;->p()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 235
    .line 236
    .line 237
    :cond_c
    move-object/from16 v5, v16

    .line 238
    .line 239
    goto/16 :goto_2

    .line 240
    .line 241
    :cond_d
    :goto_4
    goto/16 :goto_0

    .line 242
    .line 243
    :catchall_0
    move-exception v0

    .line 244
    invoke-virtual {v1}, Ladbs;->C()V

    .line 245
    .line 246
    .line 247
    throw v0
.end method

.method public final c()Z
    .locals 4

    .line 1
    :goto_0
    iget-object v0, p0, Ladns;->d:Ladbe;

    .line 2
    .line 3
    iget v1, v0, Ladbe;->b:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-le v1, v2, :cond_0

    .line 7
    .line 8
    invoke-super {p0}, Ladns;->e()V

    .line 9
    .line 10
    .line 11
    goto :goto_2

    .line 12
    :cond_0
    const/4 v3, 0x0

    .line 13
    if-gtz v1, :cond_1

    .line 14
    .line 15
    move v2, v3

    .line 16
    goto :goto_1

    .line 17
    :cond_1
    invoke-virtual {v0, v2, v3}, Ladbe;->d(II)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_2

    .line 22
    .line 23
    sget-boolean v0, Ladck;->a:Z

    .line 24
    .line 25
    iget-object p0, p0, Ladno;->a:Ladbg;

    .line 26
    .line 27
    const/4 v0, 0x0

    .line 28
    invoke-virtual {p0, v0}, Ladbg;->c(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    :goto_1
    return v2

    .line 32
    :cond_2
    :goto_2
    goto :goto_0
.end method

.method public final d()V
    .locals 3

    .line 1
    :goto_0
    invoke-virtual {p0}, Ladno;->a()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Ladno;->a:Ladbg;

    .line 8
    .line 9
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 10
    .line 11
    sget-object v2, Ladnp;->a:Ladme;

    .line 12
    .line 13
    if-eq v1, v2, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0}, Ladns;->f()V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :cond_0
    goto :goto_0

    .line 26
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 27
    .line 28
    const-string v0, "This mutex is not locked"

    .line 29
    .line 30
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    invoke-static {p0}, Ladcl;->b(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Ladno;->a()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iget-object p0, p0, Ladno;->a:Ladbg;

    .line 10
    .line 11
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 12
    .line 13
    new-instance v2, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    const-string v3, "Mutex@"

    .line 16
    .line 17
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v0, "[isLocked="

    .line 24
    .line 25
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    const-string v0, ",owner="

    .line 32
    .line 33
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    const/16 p0, 0x5d

    .line 40
    .line 41
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    return-object p0
.end method
