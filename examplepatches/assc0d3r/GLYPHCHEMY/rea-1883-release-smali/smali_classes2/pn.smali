.class public final Lpn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Larx;

.field public final c:Lcdr;

.field public d:Laqe;

.field public e:Lakv;

.field public f:Z

.field public g:Lahd;

.field public h:Lahd;

.field private final i:Ljava/util/Map;

.field private final j:Lapc;


# direct methods
.method public constructor <init>(Lapc;)V
    .locals 1

    .line 1
    const-string v0, "sessionLifecycleAdapter"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lpn;->j:Lapc;

    .line 10
    .line 11
    new-instance p1, Ljava/lang/Object;

    .line 12
    .line 13
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lpn;->a:Ljava/lang/Object;

    .line 17
    .line 18
    new-instance p1, Larx;

    .line 19
    .line 20
    invoke-direct {p1}, Larx;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object p1, p0, Lpn;->b:Larx;

    .line 24
    .line 25
    new-instance p1, Lcdr;

    .line 26
    .line 27
    invoke-direct {p1}, Lcdo;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object p1, p0, Lpn;->c:Lcdr;

    .line 31
    .line 32
    sget-object p1, Laqe;->c:Laqe;

    .line 33
    .line 34
    iput-object p1, p0, Lpn;->d:Laqe;

    .line 35
    .line 36
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 37
    .line 38
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Lpn;->i:Ljava/util/Map;

    .line 42
    .line 43
    const/4 v0, 0x0

    .line 44
    invoke-virtual {p0, p1, v0}, Lpn;->a(Laqe;Lakv;)V

    .line 45
    .line 46
    .line 47
    return-void
.end method


# virtual methods
.method public final a(Laqe;Lakv;)V
    .locals 5

    .line 1
    new-instance v0, Larw;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Larw;-><init>(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lpn;->b:Larx;

    .line 7
    .line 8
    iget-object v1, v1, Larx;->a:Lcdr;

    .line 9
    .line 10
    invoke-virtual {v1, v0}, Lcdr;->k(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    const-string v0, "<this>"

    .line 14
    .line 15
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p1}, Laqe;->ordinal()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    const/4 v1, 0x5

    .line 23
    const/4 v2, 0x2

    .line 24
    if-eq v0, v2, :cond_4

    .line 25
    .line 26
    const/4 v3, 0x3

    .line 27
    if-eq v0, v3, :cond_3

    .line 28
    .line 29
    const/4 v4, 0x4

    .line 30
    if-eq v0, v4, :cond_2

    .line 31
    .line 32
    if-eq v0, v1, :cond_1

    .line 33
    .line 34
    const/4 v1, 0x6

    .line 35
    if-ne v0, v1, :cond_0

    .line 36
    .line 37
    move v1, v3

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 40
    .line 41
    const-string p2, "Unexpected CameraInternal state: "

    .line 42
    .line 43
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw p0

    .line 58
    :cond_1
    move v1, v2

    .line 59
    goto :goto_0

    .line 60
    :cond_2
    move v1, v4

    .line 61
    goto :goto_0

    .line 62
    :cond_3
    const/4 v1, 0x1

    .line 63
    :cond_4
    :goto_0
    new-instance p1, Lakw;

    .line 64
    .line 65
    invoke-direct {p1, v1, p2}, Lakw;-><init>(ILakv;)V

    .line 66
    .line 67
    .line 68
    iget-object p2, p0, Lpn;->c:Lcdr;

    .line 69
    .line 70
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    if-eqz v0, :cond_5

    .line 83
    .line 84
    invoke-virtual {p2, p1}, Lcdr;->i(Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_5
    invoke-virtual {p2, p1}, Lcdr;->k(Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    :goto_1
    iget-object p2, p0, Lpn;->a:Ljava/lang/Object;

    .line 92
    .line 93
    monitor-enter p2

    .line 94
    :try_start_0
    iget-object p0, p0, Lpn;->i:Ljava/util/Map;

    .line 95
    .line 96
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    invoke-static {p0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 101
    .line 102
    .line 103
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 104
    monitor-exit p2

    .line 105
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 110
    .line 111
    .line 112
    move-result p2

    .line 113
    if-eqz p2, :cond_6

    .line 114
    .line 115
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p2

    .line 119
    check-cast p2, Ljava/util/Map$Entry;

    .line 120
    .line 121
    invoke-interface {p2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    check-cast v0, Lbmr;

    .line 126
    .line 127
    invoke-interface {p2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object p2

    .line 131
    check-cast p2, Ljava/util/concurrent/Executor;

    .line 132
    .line 133
    new-instance v1, Ls;

    .line 134
    .line 135
    const/16 v2, 0xe

    .line 136
    .line 137
    invoke-direct {v1, v0, p1, v2}, Ls;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 138
    .line 139
    .line 140
    invoke-interface {p2, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 141
    .line 142
    .line 143
    goto :goto_2

    .line 144
    :cond_6
    return-void

    .line 145
    :catchall_0
    move-exception p0

    .line 146
    monitor-exit p2

    .line 147
    throw p0
.end method

.method public final b(Lahd;Laak;)V
    .locals 12

    .line 1
    const-string v0, "Impermissible state transition: current camera internal state: "

    .line 2
    .line 3
    const-string v1, "cameraGraph"

    .line 4
    .line 5
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lpn;->a:Ljava/lang/Object;

    .line 9
    .line 10
    monitor-enter v1

    .line 11
    :try_start_0
    iget-boolean v2, p0, Lpn;->f:Z

    .line 12
    .line 13
    const/4 v3, 0x5

    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    const-string p0, "CXCP"

    .line 17
    .line 18
    invoke-static {p0, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-eqz p0, :cond_21

    .line 23
    .line 24
    const-string p0, "CXCP"

    .line 25
    .line 26
    const-string p1, "Ignoring graph state update "

    .line 27
    .line 28
    const-string v0, " on removed camera."

    .line 29
    .line 30
    invoke-static {p2, p1, v0}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 35
    .line 36
    .line 37
    goto/16 :goto_5

    .line 38
    .line 39
    :cond_0
    const-string v2, "CXCP"

    .line 40
    .line 41
    const/4 v4, 0x3

    .line 42
    invoke-static {v2, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    if-eqz v2, :cond_1

    .line 47
    .line 48
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    :cond_1
    iget-object v2, p0, Lpn;->g:Lahd;

    .line 55
    .line 56
    invoke-static {p1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    const/4 v5, 0x2

    .line 61
    const/4 v6, 0x0

    .line 62
    const/4 v7, 0x0

    .line 63
    if-nez v2, :cond_2

    .line 64
    .line 65
    const-string v0, "CXCP"

    .line 66
    .line 67
    invoke-static {v0, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    if-eqz v0, :cond_1a

    .line 72
    .line 73
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    goto/16 :goto_2

    .line 80
    .line 81
    :cond_2
    iget-object v2, p0, Lpn;->g:Lahd;

    .line 82
    .line 83
    if-eqz v2, :cond_3

    .line 84
    .line 85
    iget-object v8, p0, Lpn;->h:Lahd;

    .line 86
    .line 87
    invoke-static {v2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    if-nez v2, :cond_3

    .line 92
    .line 93
    const/4 v2, 0x1

    .line 94
    goto :goto_0

    .line 95
    :cond_3
    move v2, v6

    .line 96
    :goto_0
    iget-object v8, p0, Lpn;->d:Laqe;

    .line 97
    .line 98
    iget-object v9, p0, Lpn;->e:Lakv;

    .line 99
    .line 100
    const-string v10, "currentState"

    .line 101
    .line 102
    invoke-static {v8, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    if-nez v2, :cond_4

    .line 106
    .line 107
    instance-of v10, p2, Laaf;

    .line 108
    .line 109
    if-eqz v10, :cond_4

    .line 110
    .line 111
    move-object v10, p2

    .line 112
    check-cast v10, Laaf;

    .line 113
    .line 114
    iget v10, v10, Laaf;->a:I

    .line 115
    .line 116
    const/16 v11, 0xd

    .line 117
    .line 118
    invoke-static {v10, v11}, Lrfl;->T(II)Z

    .line 119
    .line 120
    .line 121
    move-result v10

    .line 122
    if-eqz v10, :cond_4

    .line 123
    .line 124
    new-instance v2, Lpm;

    .line 125
    .line 126
    invoke-direct {v2, v8, v9}, Lpm;-><init>(Laqe;Lakv;)V

    .line 127
    .line 128
    .line 129
    goto/16 :goto_1

    .line 130
    .line 131
    :cond_4
    invoke-virtual {v8}, Laqe;->ordinal()I

    .line 132
    .line 133
    .line 134
    move-result v8

    .line 135
    if-eq v8, v5, :cond_13

    .line 136
    .line 137
    if-eq v8, v4, :cond_e

    .line 138
    .line 139
    const/4 v10, 0x4

    .line 140
    if-eq v8, v10, :cond_a

    .line 141
    .line 142
    if-eq v8, v3, :cond_6

    .line 143
    .line 144
    const/4 v10, 0x6

    .line 145
    if-ne v8, v10, :cond_15

    .line 146
    .line 147
    sget-object v8, Laaj;->a:Laaj;

    .line 148
    .line 149
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 150
    .line 151
    .line 152
    move-result v8

    .line 153
    if-nez v8, :cond_5

    .line 154
    .line 155
    sget-object v8, Laai;->a:Laai;

    .line 156
    .line 157
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 158
    .line 159
    .line 160
    move-result v8

    .line 161
    if-nez v8, :cond_5

    .line 162
    .line 163
    instance-of v2, p2, Laaf;

    .line 164
    .line 165
    if-eqz v2, :cond_15

    .line 166
    .line 167
    move-object v2, p2

    .line 168
    check-cast v2, Laaf;

    .line 169
    .line 170
    sget-object v8, Laqe;->f:Laqe;

    .line 171
    .line 172
    invoke-static {v2, v8}, Lkz;->s(Laaf;Laqe;)Lpm;

    .line 173
    .line 174
    .line 175
    move-result-object v2

    .line 176
    goto/16 :goto_1

    .line 177
    .line 178
    :cond_5
    invoke-static {p2, v2, v9}, Lkz;->p(Laak;ZLakv;)Lpm;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    goto/16 :goto_1

    .line 183
    .line 184
    :cond_6
    sget-object v8, Laag;->a:Laag;

    .line 185
    .line 186
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 187
    .line 188
    .line 189
    move-result v8

    .line 190
    if-eqz v8, :cond_7

    .line 191
    .line 192
    new-instance v2, Lpm;

    .line 193
    .line 194
    sget-object v8, Laqe;->g:Laqe;

    .line 195
    .line 196
    invoke-direct {v2, v8, v7}, Lpm;-><init>(Laqe;Lakv;)V

    .line 197
    .line 198
    .line 199
    goto/16 :goto_1

    .line 200
    .line 201
    :cond_7
    instance-of v8, p2, Laaf;

    .line 202
    .line 203
    if-eqz v8, :cond_8

    .line 204
    .line 205
    move-object v2, p2

    .line 206
    check-cast v2, Laaf;

    .line 207
    .line 208
    sget-object v8, Laqe;->f:Laqe;

    .line 209
    .line 210
    invoke-static {v2, v8}, Lkz;->s(Laaf;Laqe;)Lpm;

    .line 211
    .line 212
    .line 213
    move-result-object v2

    .line 214
    goto/16 :goto_1

    .line 215
    .line 216
    :cond_8
    sget-object v8, Laaj;->a:Laaj;

    .line 217
    .line 218
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 219
    .line 220
    .line 221
    move-result v8

    .line 222
    if-nez v8, :cond_9

    .line 223
    .line 224
    sget-object v8, Laai;->a:Laai;

    .line 225
    .line 226
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 227
    .line 228
    .line 229
    move-result v8

    .line 230
    if-eqz v8, :cond_15

    .line 231
    .line 232
    :cond_9
    invoke-static {p2, v2, v9}, Lkz;->p(Laak;ZLakv;)Lpm;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    goto/16 :goto_1

    .line 237
    .line 238
    :cond_a
    sget-object v8, Laai;->a:Laai;

    .line 239
    .line 240
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    move-result v8

    .line 244
    if-eqz v8, :cond_b

    .line 245
    .line 246
    invoke-static {p2, v2, v9}, Lkz;->p(Laak;ZLakv;)Lpm;

    .line 247
    .line 248
    .line 249
    move-result-object v2

    .line 250
    goto/16 :goto_1

    .line 251
    .line 252
    :cond_b
    sget-object v8, Laah;->a:Laah;

    .line 253
    .line 254
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 255
    .line 256
    .line 257
    move-result v8

    .line 258
    if-eqz v8, :cond_c

    .line 259
    .line 260
    new-instance v2, Lpm;

    .line 261
    .line 262
    sget-object v8, Laqe;->f:Laqe;

    .line 263
    .line 264
    invoke-direct {v2, v8, v7}, Lpm;-><init>(Laqe;Lakv;)V

    .line 265
    .line 266
    .line 267
    goto/16 :goto_1

    .line 268
    .line 269
    :cond_c
    instance-of v8, p2, Laaf;

    .line 270
    .line 271
    if-eqz v8, :cond_15

    .line 272
    .line 273
    if-eqz v2, :cond_d

    .line 274
    .line 275
    move-object v2, p2

    .line 276
    check-cast v2, Laaf;

    .line 277
    .line 278
    iget-boolean v8, v2, Laaf;->b:Z

    .line 279
    .line 280
    if-eqz v8, :cond_d

    .line 281
    .line 282
    sget-object v8, Laqe;->f:Laqe;

    .line 283
    .line 284
    invoke-static {v2, v8}, Lkz;->s(Laaf;Laqe;)Lpm;

    .line 285
    .line 286
    .line 287
    move-result-object v2

    .line 288
    goto/16 :goto_1

    .line 289
    .line 290
    :cond_d
    new-instance v2, Lpm;

    .line 291
    .line 292
    sget-object v8, Laqe;->e:Laqe;

    .line 293
    .line 294
    move-object v9, p2

    .line 295
    check-cast v9, Laaf;

    .line 296
    .line 297
    iget v9, v9, Laaf;->a:I

    .line 298
    .line 299
    invoke-static {v9}, Lkz;->r(I)Lakv;

    .line 300
    .line 301
    .line 302
    move-result-object v9

    .line 303
    invoke-direct {v2, v8, v9}, Lpm;-><init>(Laqe;Lakv;)V

    .line 304
    .line 305
    .line 306
    goto/16 :goto_1

    .line 307
    .line 308
    :cond_e
    sget-object v8, Laah;->a:Laah;

    .line 309
    .line 310
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 311
    .line 312
    .line 313
    move-result v8

    .line 314
    if-eqz v8, :cond_f

    .line 315
    .line 316
    new-instance v2, Lpm;

    .line 317
    .line 318
    sget-object v8, Laqe;->f:Laqe;

    .line 319
    .line 320
    invoke-direct {v2, v8, v7}, Lpm;-><init>(Laqe;Lakv;)V

    .line 321
    .line 322
    .line 323
    goto :goto_1

    .line 324
    :cond_f
    sget-object v8, Laag;->a:Laag;

    .line 325
    .line 326
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 327
    .line 328
    .line 329
    move-result v8

    .line 330
    if-eqz v8, :cond_10

    .line 331
    .line 332
    new-instance v2, Lpm;

    .line 333
    .line 334
    sget-object v8, Laqe;->g:Laqe;

    .line 335
    .line 336
    invoke-direct {v2, v8, v7}, Lpm;-><init>(Laqe;Lakv;)V

    .line 337
    .line 338
    .line 339
    goto :goto_1

    .line 340
    :cond_10
    instance-of v8, p2, Laaf;

    .line 341
    .line 342
    if-eqz v8, :cond_11

    .line 343
    .line 344
    move-object v2, p2

    .line 345
    check-cast v2, Laaf;

    .line 346
    .line 347
    sget-object v8, Laqe;->f:Laqe;

    .line 348
    .line 349
    invoke-static {v2, v8}, Lkz;->s(Laaf;Laqe;)Lpm;

    .line 350
    .line 351
    .line 352
    move-result-object v2

    .line 353
    iget-object v2, v2, Lpm;->b:Lakv;

    .line 354
    .line 355
    new-instance v8, Lpm;

    .line 356
    .line 357
    sget-object v9, Laqe;->d:Laqe;

    .line 358
    .line 359
    invoke-direct {v8, v9, v2}, Lpm;-><init>(Laqe;Lakv;)V

    .line 360
    .line 361
    .line 362
    move-object v2, v8

    .line 363
    goto :goto_1

    .line 364
    :cond_11
    sget-object v8, Laaj;->a:Laaj;

    .line 365
    .line 366
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 367
    .line 368
    .line 369
    move-result v8

    .line 370
    if-nez v8, :cond_12

    .line 371
    .line 372
    sget-object v8, Laai;->a:Laai;

    .line 373
    .line 374
    invoke-static {p2, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 375
    .line 376
    .line 377
    move-result v8

    .line 378
    if-eqz v8, :cond_15

    .line 379
    .line 380
    :cond_12
    invoke-static {p2, v2, v9}, Lkz;->p(Laak;ZLakv;)Lpm;

    .line 381
    .line 382
    .line 383
    move-result-object v2

    .line 384
    goto :goto_1

    .line 385
    :cond_13
    sget-object v2, Laah;->a:Laah;

    .line 386
    .line 387
    invoke-static {p2, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 388
    .line 389
    .line 390
    move-result v2

    .line 391
    if-eqz v2, :cond_14

    .line 392
    .line 393
    new-instance v2, Lpm;

    .line 394
    .line 395
    sget-object v8, Laqe;->f:Laqe;

    .line 396
    .line 397
    invoke-direct {v2, v8, v7}, Lpm;-><init>(Laqe;Lakv;)V

    .line 398
    .line 399
    .line 400
    goto :goto_1

    .line 401
    :cond_14
    sget-object v2, Laag;->a:Laag;

    .line 402
    .line 403
    invoke-static {p2, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 404
    .line 405
    .line 406
    move-result v2

    .line 407
    if-eqz v2, :cond_15

    .line 408
    .line 409
    new-instance v2, Lpm;

    .line 410
    .line 411
    sget-object v8, Laqe;->g:Laqe;

    .line 412
    .line 413
    invoke-direct {v2, v8, v7}, Lpm;-><init>(Laqe;Lakv;)V

    .line 414
    .line 415
    .line 416
    goto :goto_1

    .line 417
    :cond_15
    move-object v2, v7

    .line 418
    :goto_1
    if-nez v2, :cond_16

    .line 419
    .line 420
    const-string v2, "CXCP"

    .line 421
    .line 422
    invoke-static {v2, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 423
    .line 424
    .line 425
    move-result v2

    .line 426
    if-eqz v2, :cond_1a

    .line 427
    .line 428
    const-string v2, "CXCP"

    .line 429
    .line 430
    iget-object v3, p0, Lpn;->d:Laqe;

    .line 431
    .line 432
    new-instance v8, Ljava/lang/StringBuilder;

    .line 433
    .line 434
    invoke-direct {v8, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 435
    .line 436
    .line 437
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 438
    .line 439
    .line 440
    const-string v0, ", received graph state: "

    .line 441
    .line 442
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 443
    .line 444
    .line 445
    invoke-virtual {v8, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 446
    .line 447
    .line 448
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 449
    .line 450
    .line 451
    move-result-object v0

    .line 452
    invoke-static {v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 453
    .line 454
    .line 455
    goto :goto_2

    .line 456
    :cond_16
    iget-object v0, v2, Lpm;->a:Laqe;

    .line 457
    .line 458
    sget-object v3, Laqe;->g:Laqe;

    .line 459
    .line 460
    if-ne v0, v3, :cond_18

    .line 461
    .line 462
    iget-object v3, p0, Lpn;->d:Laqe;

    .line 463
    .line 464
    sget-object v8, Laqe;->c:Laqe;

    .line 465
    .line 466
    if-eq v3, v8, :cond_17

    .line 467
    .line 468
    sget-object v8, Laqe;->d:Laqe;

    .line 469
    .line 470
    if-ne v3, v8, :cond_18

    .line 471
    .line 472
    :cond_17
    sget-object v3, Laqe;->f:Laqe;

    .line 473
    .line 474
    invoke-virtual {p0, v3, v7}, Lpn;->a(Laqe;Lakv;)V

    .line 475
    .line 476
    .line 477
    :cond_18
    iput-object v0, p0, Lpn;->d:Laqe;

    .line 478
    .line 479
    iget-object v0, v2, Lpm;->b:Lakv;

    .line 480
    .line 481
    iput-object v0, p0, Lpn;->e:Lakv;

    .line 482
    .line 483
    const-string v0, "CXCP"

    .line 484
    .line 485
    invoke-static {v0, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 486
    .line 487
    .line 488
    move-result v0

    .line 489
    if-eqz v0, :cond_19

    .line 490
    .line 491
    iget-object v0, p0, Lpn;->d:Laqe;

    .line 492
    .line 493
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 494
    .line 495
    .line 496
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 497
    .line 498
    .line 499
    :cond_19
    iget-object v0, p0, Lpn;->d:Laqe;

    .line 500
    .line 501
    iget-object v2, p0, Lpn;->e:Lakv;

    .line 502
    .line 503
    invoke-virtual {p0, v0, v2}, Lpn;->a(Laqe;Lakv;)V

    .line 504
    .line 505
    .line 506
    :cond_1a
    :goto_2
    iget-object v0, p0, Lpn;->g:Lahd;

    .line 507
    .line 508
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 509
    .line 510
    .line 511
    move-result v0

    .line 512
    if-eqz v0, :cond_1e

    .line 513
    .line 514
    iget-object v0, p0, Lpn;->j:Lapc;

    .line 515
    .line 516
    iget-object v2, v0, Lapc;->a:Ljava/lang/Object;

    .line 517
    .line 518
    monitor-enter v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 519
    :try_start_1
    iget-object v0, v0, Lapc;->b:Ljava/lang/Object;

    .line 520
    .line 521
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 522
    .line 523
    .line 524
    move-result v3

    .line 525
    if-eqz v3, :cond_1b

    .line 526
    .line 527
    move-object v0, v7

    .line 528
    goto :goto_3

    .line 529
    :cond_1b
    invoke-static {v0}, Lzws;->af(Ljava/util/Map;)Ljava/util/Map;

    .line 530
    .line 531
    .line 532
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 533
    :goto_3
    :try_start_2
    monitor-exit v2

    .line 534
    if-eqz v0, :cond_1e

    .line 535
    .line 536
    sget-object v2, Laag;->a:Laag;

    .line 537
    .line 538
    invoke-static {p2, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 539
    .line 540
    .line 541
    move-result v2

    .line 542
    if-eqz v2, :cond_1c

    .line 543
    .line 544
    new-instance v2, Lpl;

    .line 545
    .line 546
    invoke-direct {v2, v6}, Lpl;-><init>(I)V

    .line 547
    .line 548
    .line 549
    invoke-static {v0, v2}, Lapc;->a(Ljava/util/Map;Lacxs;)V

    .line 550
    .line 551
    .line 552
    goto :goto_4

    .line 553
    :cond_1c
    sget-object v2, Laai;->a:Laai;

    .line 554
    .line 555
    invoke-static {p2, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 556
    .line 557
    .line 558
    move-result v2

    .line 559
    if-eqz v2, :cond_1d

    .line 560
    .line 561
    new-instance v2, Lpl;

    .line 562
    .line 563
    invoke-direct {v2, v5}, Lpl;-><init>(I)V

    .line 564
    .line 565
    .line 566
    invoke-static {v0, v2}, Lapc;->a(Ljava/util/Map;Lacxs;)V

    .line 567
    .line 568
    .line 569
    goto :goto_4

    .line 570
    :cond_1d
    instance-of v2, p2, Laaf;

    .line 571
    .line 572
    if-eqz v2, :cond_1e

    .line 573
    .line 574
    new-instance v2, Lpl;

    .line 575
    .line 576
    invoke-direct {v2, v4}, Lpl;-><init>(I)V

    .line 577
    .line 578
    .line 579
    invoke-static {v0, v2}, Lapc;->a(Ljava/util/Map;Lacxs;)V

    .line 580
    .line 581
    .line 582
    goto :goto_4

    .line 583
    :catchall_0
    move-exception p0

    .line 584
    monitor-exit v2

    .line 585
    throw p0

    .line 586
    :cond_1e
    :goto_4
    sget-object v0, Laai;->a:Laai;

    .line 587
    .line 588
    invoke-static {p2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 589
    .line 590
    .line 591
    move-result p2

    .line 592
    if-eqz p2, :cond_21

    .line 593
    .line 594
    iget-object p2, p0, Lpn;->h:Lahd;

    .line 595
    .line 596
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 597
    .line 598
    .line 599
    move-result p2

    .line 600
    if-eqz p2, :cond_21

    .line 601
    .line 602
    const-string p2, "CXCP"

    .line 603
    .line 604
    invoke-static {p2, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 605
    .line 606
    .line 607
    move-result p2

    .line 608
    if-eqz p2, :cond_1f

    .line 609
    .line 610
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 611
    .line 612
    .line 613
    :cond_1f
    iget-object p2, p0, Lpn;->g:Lahd;

    .line 614
    .line 615
    invoke-static {p2, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 616
    .line 617
    .line 618
    move-result p1

    .line 619
    if-eqz p1, :cond_20

    .line 620
    .line 621
    iput-object v7, p0, Lpn;->g:Lahd;

    .line 622
    .line 623
    :cond_20
    iput-object v7, p0, Lpn;->h:Lahd;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 624
    .line 625
    :cond_21
    :goto_5
    monitor-exit v1

    .line 626
    return-void

    .line 627
    :catchall_1
    move-exception p0

    .line 628
    monitor-exit v1

    .line 629
    throw p0
.end method
