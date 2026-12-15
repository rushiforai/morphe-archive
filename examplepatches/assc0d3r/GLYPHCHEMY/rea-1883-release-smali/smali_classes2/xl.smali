.class public final Lxl;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final A:Ljava/util/Set;

.field private final B:Lacxs;

.field private final C:Ljava/util/Set;

.field private final D:Lpd;

.field private volatile E:Lsq;

.field public final a:Lqu;

.field public final b:Lalb;

.field public final c:Lqr;

.field public final d:Ljava/lang/Object;

.field public e:Lasv;

.field public final f:Ljava/util/Set;

.field public final g:Ljava/util/Set;

.field public h:Z

.field public i:Z

.field public j:Z

.field public k:Z

.field public l:Ljava/util/Set;

.field public m:Laqz;

.field public final n:Lvu;

.field public final o:Ljava/util/List;

.field public p:Ladby;

.field public final q:Lzq;

.field private final r:Lactd;

.field private final s:Lvp;

.field private final t:Ljava/util/Set;

.field private final u:Lxz;

.field private final v:Lpn;

.field private final w:Lactd;

.field private final x:Lactd;

.field private final y:Lth;

.field private final z:Ltb;


# direct methods
.method public constructor <init>(Lzq;Lpd;Lactd;Lqu;Lvp;Ljava/util/Set;Lxz;Lpn;Lactd;Lactd;Lare;Lth;Lalb;Ltb;Lqr;Lva;)V
    .locals 6

    move-object v0, p8

    move-object/from16 v1, p12

    move-object/from16 v2, p14

    move-object/from16 v3, p15

    const-string v4, "zslControl"

    invoke-static {p4, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v4, "lowLightBoostControl"

    invoke-static {p5, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v4, "controls"

    invoke-static {p6, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v4, "camera2CameraControl"

    invoke-static {p7, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v4, "cameraStateAdapter"

    invoke-static {p8, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v4, "encoderProfilesProvider"

    move-object/from16 v5, p11

    invoke-static {v5, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v4, "cameraProperties"

    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v4, "cameraGraphConfigProvider"

    invoke-static {v2, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v4, "supportedSurfaceCombination"

    invoke-static {v3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lxl;->q:Lzq;

    iput-object p2, p0, Lxl;->D:Lpd;

    iput-object p3, p0, Lxl;->r:Lactd;

    iput-object p4, p0, Lxl;->a:Lqu;

    iput-object p5, p0, Lxl;->s:Lvp;

    iput-object p6, p0, Lxl;->t:Ljava/util/Set;

    iput-object p7, p0, Lxl;->u:Lxz;

    iput-object v0, p0, Lxl;->v:Lpn;

    move-object p1, p9

    iput-object p1, p0, Lxl;->w:Lactd;

    move-object/from16 p1, p10

    iput-object p1, p0, Lxl;->x:Lactd;

    iput-object v1, p0, Lxl;->y:Lth;

    move-object/from16 p1, p13

    iput-object p1, p0, Lxl;->b:Lalb;

    iput-object v2, p0, Lxl;->z:Ltb;

    iput-object v3, p0, Lxl;->c:Lqr;

    new-instance p1, Ljava/lang/Object;

    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lxl;->d:Ljava/lang/Object;

    new-instance p1, Ljava/util/LinkedHashSet;

    invoke-direct {p1}, Ljava/util/LinkedHashSet;-><init>()V

    iput-object p1, p0, Lxl;->f:Ljava/util/Set;

    new-instance p1, Ljava/util/LinkedHashSet;

    .line 2
    invoke-direct {p1}, Ljava/util/LinkedHashSet;-><init>()V

    iput-object p1, p0, Lxl;->g:Ljava/util/Set;

    const/4 p1, 0x1

    iput-boolean p1, p0, Lxl;->i:Z

    iput-boolean p1, p0, Lxl;->j:Z

    new-instance p1, Ljava/util/LinkedHashSet;

    .line 3
    invoke-direct {p1}, Ljava/util/LinkedHashSet;-><init>()V

    iput-object p1, p0, Lxl;->A:Ljava/util/Set;

    new-instance p1, Lvs;

    move-object/from16 p2, p16

    .line 4
    invoke-direct {p1, v1, p2}, Lvs;-><init>(Lth;Lva;)V

    invoke-virtual {p1}, Lvs;->a()Lvu;

    move-result-object p1

    iput-object p1, p0, Lxl;->n:Lvu;

    new-instance p1, Ltc;

    const/16 p2, 0xd

    invoke-direct {p1, p0, p2}, Ltc;-><init>(Ljava/lang/Object;I)V

    iput-object p1, p0, Lxl;->B:Lacxs;

    new-instance p1, Ljava/util/ArrayList;

    .line 5
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    iput-object p1, p0, Lxl;->o:Ljava/util/List;

    .line 6
    invoke-static {p6}, Lzws;->bi(Ljava/lang/Iterable;)Ljava/util/Set;

    move-result-object p1

    invoke-interface {p1, p7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    iput-object p1, p0, Lxl;->C:Ljava/util/Set;

    return-void
.end method

.method static synthetic k(Lxl;Ljava/util/Collection;)Z
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-static/range {p1 .. p1}, Lxl;->v(Ljava/util/Collection;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0}, Lxl;->m()V

    .line 8
    .line 9
    .line 10
    new-instance v2, Lpw;

    .line 11
    .line 12
    const/4 v3, 0x4

    .line 13
    move-object/from16 v4, p1

    .line 14
    .line 15
    invoke-direct {v2, v0, v4, v3}, Lpw;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    const-string v3, "streams"

    .line 19
    .line 20
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iget-object v3, v0, Lxl;->c:Lqr;

    .line 24
    .line 25
    const-string v4, "supportedSurfaceCombination"

    .line 26
    .line 27
    invoke-static {v3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, v0, Lxl;->n:Lvu;

    .line 31
    .line 32
    monitor-enter v3

    .line 33
    :try_start_0
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    const/4 v5, 0x1

    .line 38
    const/4 v6, 0x0

    .line 39
    const/4 v7, 0x0

    .line 40
    if-nez v4, :cond_9

    .line 41
    .line 42
    invoke-static {v1, v3}, Lvu;->h(Ljava/util/List;Lqr;)Ljava/util/List;

    .line 43
    .line 44
    .line 45
    move-result-object v4

    .line 46
    invoke-virtual {v0, v4}, Lvu;->a(Ljava/util/List;)Lalf;

    .line 47
    .line 48
    .line 49
    move-result-object v8

    .line 50
    if-eqz v8, :cond_9

    .line 51
    .line 52
    iget v9, v8, Lalf;->j:I

    .line 53
    .line 54
    const/16 v10, 0xa

    .line 55
    .line 56
    if-eq v9, v10, :cond_1

    .line 57
    .line 58
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 59
    .line 60
    .line 61
    move-result v9

    .line 62
    const/16 v11, 0x8

    .line 63
    .line 64
    if-nez v9, :cond_0

    .line 65
    .line 66
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 67
    .line 68
    .line 69
    move-result-object v9

    .line 70
    :goto_0
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 71
    .line 72
    .line 73
    move-result v12

    .line 74
    if-eqz v12, :cond_0

    .line 75
    .line 76
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v12

    .line 80
    check-cast v12, Lapi;

    .line 81
    .line 82
    iget-object v12, v12, Lapi;->d:Lalf;

    .line 83
    .line 84
    iget v12, v12, Lalf;->j:I

    .line 85
    .line 86
    if-eq v12, v10, :cond_1

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_0
    move v12, v11

    .line 90
    goto :goto_1

    .line 91
    :cond_1
    move v12, v10

    .line 92
    :goto_1
    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    .line 93
    .line 94
    .line 95
    move-result v9

    .line 96
    if-nez v9, :cond_3

    .line 97
    .line 98
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 103
    .line 104
    .line 105
    move-result v9

    .line 106
    if-eqz v9, :cond_3

    .line 107
    .line 108
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v9

    .line 112
    check-cast v9, Lapi;

    .line 113
    .line 114
    iget-object v9, v9, Lapi;->e:Ljava/util/List;

    .line 115
    .line 116
    sget-object v11, Latm;->d:Latm;

    .line 117
    .line 118
    invoke-interface {v9, v11}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    move-result v9

    .line 122
    if-eqz v9, :cond_2

    .line 123
    .line 124
    move v13, v5

    .line 125
    goto :goto_3

    .line 126
    :cond_2
    goto :goto_2

    .line 127
    :cond_3
    move v13, v7

    .line 128
    :goto_3
    new-instance v4, Ljava/util/ArrayList;

    .line 129
    .line 130
    invoke-static {v1, v10}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 131
    .line 132
    .line 133
    move-result v9

    .line 134
    invoke-direct {v4, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 135
    .line 136
    .line 137
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 138
    .line 139
    .line 140
    move-result-object v9

    .line 141
    :goto_4
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 142
    .line 143
    .line 144
    move-result v10

    .line 145
    if-eqz v10, :cond_4

    .line 146
    .line 147
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object v10

    .line 151
    check-cast v10, Lasl;

    .line 152
    .line 153
    iget-object v10, v10, Lasl;->a:Latk;

    .line 154
    .line 155
    invoke-interface {v4, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    goto :goto_4

    .line 159
    :cond_4
    new-instance v9, Lpl;

    .line 160
    .line 161
    const/16 v10, 0xc

    .line 162
    .line 163
    invoke-direct {v9, v10}, Lpl;-><init>(I)V

    .line 164
    .line 165
    .line 166
    invoke-static {v4, v9}, Laus;->e(Ljava/util/Collection;Lacxs;)I

    .line 167
    .line 168
    .line 169
    move-result v9

    .line 170
    new-instance v10, Lpl;

    .line 171
    .line 172
    const/16 v11, 0xd

    .line 173
    .line 174
    invoke-direct {v10, v11}, Lpl;-><init>(I)V

    .line 175
    .line 176
    .line 177
    invoke-static {v4, v10}, Laus;->f(Ljava/util/Collection;Lacxs;)I

    .line 178
    .line 179
    .line 180
    move-result v4

    .line 181
    invoke-static {v9, v4}, Lauh;->g(II)Latp;

    .line 182
    .line 183
    .line 184
    move-result-object v14

    .line 185
    instance-of v4, v1, Ljava/util/Collection;

    .line 186
    .line 187
    if-eqz v4, :cond_5

    .line 188
    .line 189
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 190
    .line 191
    .line 192
    move-result v4

    .line 193
    if-nez v4, :cond_7

    .line 194
    .line 195
    :cond_5
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 196
    .line 197
    .line 198
    move-result-object v1

    .line 199
    :goto_5
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 200
    .line 201
    .line 202
    move-result v4

    .line 203
    if-eqz v4, :cond_7

    .line 204
    .line 205
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object v4

    .line 209
    check-cast v4, Lasl;

    .line 210
    .line 211
    iget-object v4, v4, Lasl;->a:Latk;

    .line 212
    .line 213
    instance-of v9, v4, Larn;

    .line 214
    .line 215
    if-eqz v9, :cond_6

    .line 216
    .line 217
    invoke-interface {v4}, Latk;->b()I

    .line 218
    .line 219
    .line 220
    move-result v4

    .line 221
    const/16 v9, 0x1005

    .line 222
    .line 223
    if-ne v4, v9, :cond_6

    .line 224
    .line 225
    move v15, v5

    .line 226
    goto :goto_6

    .line 227
    :cond_6
    goto :goto_5

    .line 228
    :cond_7
    move v15, v7

    .line 229
    :goto_6
    new-instance v11, Lqp;

    .line 230
    .line 231
    sget-object v1, Lasz;->a:Landroid/util/Range;

    .line 232
    .line 233
    const-string v4, "FRAME_RATE_RANGE_UNSPECIFIED"

    .line 234
    .line 235
    invoke-static {v1, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    const/16 v20, 0x0

    .line 239
    .line 240
    const/16 v16, 0x0

    .line 241
    .line 242
    const/16 v17, 0x0

    .line 243
    .line 244
    const/16 v18, 0x0

    .line 245
    .line 246
    move-object/from16 v19, v1

    .line 247
    .line 248
    invoke-direct/range {v11 .. v20}, Lqp;-><init>(IZLatp;ZZZZLandroid/util/Range;Z)V

    .line 249
    .line 250
    .line 251
    invoke-interface {v2, v11}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    move-result-object v1

    .line 255
    invoke-virtual {v0}, Lans;->w()I

    .line 256
    .line 257
    .line 258
    move-result v2

    .line 259
    iget-object v4, v0, Lvu;->a:Landroid/util/Size;

    .line 260
    .line 261
    iget-object v9, v0, Lans;->j:Latk;

    .line 262
    .line 263
    invoke-interface {v9}, Latk;->k()Lata;

    .line 264
    .line 265
    .line 266
    move-result-object v9

    .line 267
    const-string v10, "getStreamUseCase(...)"

    .line 268
    .line 269
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    invoke-virtual {v3, v2, v4, v9, v11}, Lqr;->k(ILandroid/util/Size;Lata;Lqp;)Latd;

    .line 273
    .line 274
    .line 275
    move-result-object v2

    .line 276
    new-instance v9, Ljava/util/ArrayList;

    .line 277
    .line 278
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 279
    .line 280
    .line 281
    invoke-interface {v9, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 282
    .line 283
    .line 284
    invoke-interface {v9, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 285
    .line 286
    .line 287
    invoke-static {v3, v11, v9}, Lqr;->e(Lqr;Lqp;Ljava/util/List;)Z

    .line 288
    .line 289
    .line 290
    move-result v2

    .line 291
    const-string v9, "CXCP"

    .line 292
    .line 293
    const/4 v10, 0x3

    .line 294
    invoke-static {v9, v10}, Lamq;->f(Ljava/lang/String;I)Z

    .line 295
    .line 296
    .line 297
    move-result v9

    .line 298
    if-eqz v9, :cond_8

    .line 299
    .line 300
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 301
    .line 302
    .line 303
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 304
    .line 305
    .line 306
    :cond_8
    if-eqz v2, :cond_9

    .line 307
    .line 308
    new-instance v6, Lasl;

    .line 309
    .line 310
    iget-object v0, v0, Lans;->j:Latk;

    .line 311
    .line 312
    const-string v1, "getCurrentConfig(...)"

    .line 313
    .line 314
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    invoke-static {v4}, Lasz;->a(Landroid/util/Size;)Laaqb;

    .line 318
    .line 319
    .line 320
    move-result-object v1

    .line 321
    iput-object v8, v1, Laaqb;->f:Ljava/lang/Object;

    .line 322
    .line 323
    invoke-virtual {v1}, Laaqb;->b()Lasz;

    .line 324
    .line 325
    .line 326
    move-result-object v1

    .line 327
    invoke-direct {v6, v0, v1}, Lasl;-><init>(Latk;Lasz;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 328
    .line 329
    .line 330
    :cond_9
    monitor-exit v3

    .line 331
    if-nez v6, :cond_a

    .line 332
    .line 333
    move v5, v7

    .line 334
    :cond_a
    return v5

    .line 335
    :catchall_0
    move-exception v0

    .line 336
    monitor-exit v3

    .line 337
    throw v0
.end method

.method public static final l(Ljava/util/Collection;)Z
    .locals 5

    .line 1
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_5

    .line 7
    .line 8
    new-instance v0, Last;

    .line 9
    .line 10
    invoke-direct {v0}, Last;-><init>()V

    .line 11
    .line 12
    .line 13
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Lans;

    .line 28
    .line 29
    iget-object v2, v2, Lans;->q:Lasu;

    .line 30
    .line 31
    invoke-virtual {v0, v2}, Last;->q(Lasu;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {v0}, Lasn;->a()Lasu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    iget-object v0, p0, Lasu;->g:Laqv;

    .line 40
    .line 41
    invoke-virtual {v0}, Laqv;->d()Ljava/util/List;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    const-string v2, "getSurfaces(...)"

    .line 46
    .line 47
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {p0}, Lasu;->g()Ljava/util/List;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-static {p0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-nez v2, :cond_5

    .line 62
    .line 63
    instance-of v2, p0, Ljava/util/Collection;

    .line 64
    .line 65
    const/4 v3, 0x1

    .line 66
    if-eqz v2, :cond_1

    .line 67
    .line 68
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-nez v2, :cond_3

    .line 73
    .line 74
    :cond_1
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    if-eqz v2, :cond_3

    .line 83
    .line 84
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    check-cast v2, Lard;

    .line 89
    .line 90
    iget-object v2, v2, Lard;->n:Ljava/lang/Class;

    .line 91
    .line 92
    const-class v4, Landroid/media/MediaCodec;

    .line 93
    .line 94
    invoke-static {v2, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    if-nez v2, :cond_2

    .line 99
    .line 100
    move p0, v1

    .line 101
    goto :goto_2

    .line 102
    :cond_2
    goto :goto_1

    .line 103
    :cond_3
    move p0, v3

    .line 104
    :goto_2
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-nez p0, :cond_4

    .line 109
    .line 110
    if-eqz v0, :cond_5

    .line 111
    .line 112
    :cond_4
    move v1, v3

    .line 113
    :cond_5
    return v1
.end method

.method private final o(Ljava/util/Collection;)Lalf;
    .locals 2

    .line 1
    invoke-static {p1}, Lxl;->v(Ljava/util/Collection;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p0}, Lxl;->m()V

    .line 6
    .line 7
    .line 8
    const-string v0, "streams"

    .line 9
    .line 10
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lxl;->c:Lqr;

    .line 14
    .line 15
    const-string v1, "supportedSurfaceCombination"

    .line 16
    .line 17
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lxl;->n:Lvu;

    .line 21
    .line 22
    monitor-enter v0

    .line 23
    :try_start_0
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    const/4 p0, 0x0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-static {p1, v0}, Lvu;->h(Ljava/util/List;Lqr;)Ljava/util/List;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-virtual {p0, p1}, Lvu;->a(Ljava/util/List;)Lalf;

    .line 36
    .line 37
    .line 38
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    :goto_0
    monitor-exit v0

    .line 40
    return-object p0

    .line 41
    :catchall_0
    move-exception p0

    .line 42
    monitor-exit v0

    .line 43
    throw p0
.end method

.method private final p(Z)V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lxl;->p:Ladby;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x1

    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    iget-object v3, p0, Lxl;->f:Ljava/util/Set;

    .line 9
    .line 10
    invoke-interface {v3}, Ljava/util/Set;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v3

    .line 14
    if-nez v3, :cond_0

    .line 15
    .line 16
    move v3, v1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    move v3, v2

    .line 19
    :goto_0
    iput-boolean v3, p0, Lxl;->k:Z

    .line 20
    .line 21
    iget-object v4, p0, Lxl;->a:Lqu;

    .line 22
    .line 23
    invoke-interface {v4, v3}, Lqu;->d(Z)V

    .line 24
    .line 25
    .line 26
    invoke-interface {v4}, Lqu;->b()V

    .line 27
    .line 28
    .line 29
    if-nez p1, :cond_1

    .line 30
    .line 31
    iget-object p1, p0, Lxl;->f:Ljava/util/Set;

    .line 32
    .line 33
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    if-nez p1, :cond_1

    .line 38
    .line 39
    invoke-interface {v4}, Lqu;->c()V

    .line 40
    .line 41
    .line 42
    :cond_1
    invoke-virtual {p0}, Lxl;->j()Lwr;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    iput-object v0, p0, Lxl;->E:Lsq;

    .line 47
    .line 48
    iget-object v3, p0, Lxl;->D:Lpd;

    .line 49
    .line 50
    iget-object v4, p0, Lxl;->x:Lactd;

    .line 51
    .line 52
    invoke-interface {v4}, Lactd;->get()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    check-cast v4, Laks;

    .line 57
    .line 58
    const-string v5, "cameraInfo"

    .line 59
    .line 60
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    iget-object v3, v3, Lpd;->a:Ljava/lang/Object;

    .line 64
    .line 65
    monitor-enter v3

    .line 66
    monitor-exit v3

    .line 67
    if-eqz p1, :cond_3

    .line 68
    .line 69
    iget-object v3, p1, Lwr;->g:Ladbd;

    .line 70
    .line 71
    invoke-virtual {v3}, Ladbd;->b()Z

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    const/4 v4, 0x5

    .line 76
    if-eqz v3, :cond_2

    .line 77
    .line 78
    iget-object v3, p1, Lwr;->a:Lsw;

    .line 79
    .line 80
    iput-boolean v2, v3, Lsw;->e:Z

    .line 81
    .line 82
    iget-object v2, p1, Lwr;->c:Lwu;

    .line 83
    .line 84
    invoke-interface {v2}, Lwu;->i()V

    .line 85
    .line 86
    .line 87
    iget-object v2, p1, Lwr;->i:Laalt;

    .line 88
    .line 89
    iget-object v2, v2, Laalt;->b:Ljava/lang/Object;

    .line 90
    .line 91
    new-instance v3, Lpi;

    .line 92
    .line 93
    invoke-direct {v3, v0, p1, v4}, Lpi;-><init>(Lacvx;Lwr;I)V

    .line 94
    .line 95
    .line 96
    const/4 p1, 0x3

    .line 97
    invoke-static {v2, v0, v1, v3, p1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    goto :goto_1

    .line 102
    :cond_2
    sget-object p1, Lactx;->a:Lactx;

    .line 103
    .line 104
    invoke-static {p1}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    :goto_1
    iget-object v0, p0, Lxl;->o:Ljava/util/List;

    .line 109
    .line 110
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    new-instance v0, Lpw;

    .line 114
    .line 115
    invoke-direct {v0, p0, p1, v4}, Lpw;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    invoke-interface {p1, v0}, Ladds;->z(Lacxs;)V

    .line 119
    .line 120
    .line 121
    :cond_3
    invoke-virtual {p0}, Lxl;->a()Lasv;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    if-eqz p0, :cond_4

    .line 126
    .line 127
    invoke-interface {p0}, Lasv;->d()V

    .line 128
    .line 129
    .line 130
    :cond_4
    return-void
.end method

.method private final q()V
    .locals 2

    .line 1
    iget-object v0, p0, Lxl;->g:Ljava/util/Set;

    .line 2
    .line 3
    iget-object v1, p0, Lxl;->n:Lvu;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    invoke-static {v1}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {p0, v0}, Lxl;->f(Ljava/util/List;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lxl;->w:Lactd;

    .line 16
    .line 17
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Laqf;

    .line 22
    .line 23
    invoke-virtual {v1, p0}, Lans;->O(Laqf;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method private final r()V
    .locals 3

    .line 1
    iget-object v0, p0, Lxl;->f:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v1, :cond_1

    .line 9
    .line 10
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Lans;

    .line 25
    .line 26
    iget-object v1, v1, Lans;->j:Latk;

    .line 27
    .line 28
    invoke-interface {v1}, Latk;->E()Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-eqz v1, :cond_0

    .line 33
    .line 34
    const/4 v2, 0x1

    .line 35
    goto :goto_1

    .line 36
    :cond_0
    goto :goto_0

    .line 37
    :cond_1
    :goto_1
    iget-object p0, p0, Lxl;->a:Lqu;

    .line 38
    .line 39
    invoke-interface {p0, v2}, Lqu;->f(Z)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method private final s(Ljava/util/Set;)Z
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lxl;->i(Ljava/util/Set;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lxl;->d()V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-direct {p0, p1}, Lxl;->u(Ljava/util/Set;)Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    invoke-direct {p0}, Lxl;->q()V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const/4 v1, 0x0

    .line 23
    :goto_0
    return v1
.end method

.method private final t(Ljava/util/Set;)Z
    .locals 6

    .line 1
    iget-object v0, p0, Lxl;->b:Lalb;

    .line 2
    .line 3
    invoke-virtual {v0}, Lalb;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_3

    .line 9
    .line 10
    iget-object v0, p0, Lxl;->f:Ljava/util/Set;

    .line 11
    .line 12
    new-instance v2, Ljava/util/ArrayList;

    .line 13
    .line 14
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 15
    .line 16
    .line 17
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-eqz v3, :cond_1

    .line 26
    .line 27
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    move-object v4, v3

    .line 32
    check-cast v4, Lans;

    .line 33
    .line 34
    iget-object v5, p0, Lxl;->n:Lvu;

    .line 35
    .line 36
    invoke-static {v4, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    if-nez v4, :cond_0

    .line 41
    .line 42
    invoke-interface {v2, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    :cond_0
    goto :goto_0

    .line 46
    :cond_1
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-nez v0, :cond_3

    .line 51
    .line 52
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-nez v0, :cond_3

    .line 57
    .line 58
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-eqz v0, :cond_3

    .line 67
    .line 68
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    check-cast v0, Lans;

    .line 73
    .line 74
    iget-object v3, p0, Lxl;->n:Lvu;

    .line 75
    .line 76
    invoke-static {v0, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    move-result v3

    .line 80
    if-nez v3, :cond_2

    .line 81
    .line 82
    iget-object v0, v0, Lans;->q:Lasu;

    .line 83
    .line 84
    invoke-virtual {v0}, Lasu;->g()Ljava/util/List;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    const-string v3, "getSurfaces(...)"

    .line 89
    .line 90
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 94
    .line 95
    .line 96
    move-result v0

    .line 97
    if-nez v0, :cond_2

    .line 98
    .line 99
    invoke-static {v2}, Lxl;->l(Ljava/util/Collection;)Z

    .line 100
    .line 101
    .line 102
    move-result p1

    .line 103
    if-eqz p1, :cond_3

    .line 104
    .line 105
    invoke-static {p0, v2}, Lxl;->k(Lxl;Ljava/util/Collection;)Z

    .line 106
    .line 107
    .line 108
    move-result p0

    .line 109
    if-eqz p0, :cond_3

    .line 110
    .line 111
    const/4 v1, 0x1

    .line 112
    goto :goto_2

    .line 113
    :cond_2
    goto :goto_1

    .line 114
    :cond_3
    :goto_2
    return v1
.end method

.method private final u(Ljava/util/Set;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lxl;->f:Ljava/util/Set;

    .line 2
    .line 3
    iget-object v1, p0, Lxl;->n:Lvu;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v2, 0x0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lxl;->g:Ljava/util/Set;

    .line 13
    .line 14
    invoke-interface {v0, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-direct {p0, p1}, Lxl;->t(Ljava/util/Set;)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    if-nez p0, :cond_0

    .line 25
    .line 26
    const/4 v2, 0x1

    .line 27
    :cond_0
    return v2
.end method

.method private static final v(Ljava/util/Collection;)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Lacvd;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lacvd;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_2

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lans;

    .line 23
    .line 24
    invoke-virtual {v1}, Lans;->A()Landroid/util/Size;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    iget-object v3, v1, Lans;->k:Lasz;

    .line 29
    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    if-eqz v3, :cond_0

    .line 33
    .line 34
    new-instance v4, Lasl;

    .line 35
    .line 36
    iget-object v1, v1, Lans;->j:Latk;

    .line 37
    .line 38
    const-string v5, "getCurrentConfig(...)"

    .line 39
    .line 40
    invoke-static {v1, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    new-instance v5, Laaqb;

    .line 44
    .line 45
    invoke-direct {v5, v3}, Laaqb;-><init>(Lasz;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v5, v2}, Laaqb;->e(Landroid/util/Size;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v5}, Laaqb;->b()Lasz;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    invoke-direct {v4, v1, v2}, Lasl;-><init>(Latk;Lasz;)V

    .line 56
    .line 57
    .line 58
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    const/4 p0, 0x5

    .line 63
    const-string v0, "CXCP"

    .line 64
    .line 65
    invoke-static {v0, p0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    if-eqz p0, :cond_1

    .line 70
    .line 71
    const-string p0, "Invalid surface resolution or stream spec is found."

    .line 72
    .line 73
    invoke-static {v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 74
    .line 75
    .line 76
    :cond_1
    sget-object p0, Lacuo;->a:Lacuo;

    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_2
    invoke-virtual {v0}, Lacvd;->f()Ljava/util/List;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    :goto_1
    return-object p0
.end method


# virtual methods
.method public final a()Lasv;
    .locals 1

    .line 1
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lxl;->e:Lasv;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return-object p0

    .line 8
    :catchall_0
    move-exception p0

    .line 9
    monitor-exit v0

    .line 10
    throw p0
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    invoke-direct {p0, v1}, Lxl;->p(Z)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lxl;->z:Ltb;

    .line 9
    .line 10
    invoke-virtual {v1}, Ltb;->a()V

    .line 11
    .line 12
    .line 13
    iget-object v1, p0, Lxl;->n:Lvu;

    .line 14
    .line 15
    invoke-virtual {v1}, Lans;->e()V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lxl;->o:Ljava/util/List;

    .line 19
    .line 20
    invoke-static {p0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 21
    .line 22
    .line 23
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    monitor-exit v0

    .line 25
    invoke-static {p0, p1}, Lzyt;->e(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    sget-object p1, Lacwf;->a:Lacwf;

    .line 30
    .line 31
    if-eq p0, p1, :cond_0

    .line 32
    .line 33
    sget-object p0, Lactx;->a:Lactx;

    .line 34
    .line 35
    :cond_0
    return-object p0

    .line 36
    :catchall_0
    move-exception p0

    .line 37
    monitor-exit v0

    .line 38
    throw p0
.end method

.method public final c()Ljava/util/Set;
    .locals 1

    .line 1
    iget-object v0, p0, Lxl;->f:Ljava/util/Set;

    .line 2
    .line 3
    iget-object p0, p0, Lxl;->g:Ljava/util/Set;

    .line 4
    .line 5
    invoke-static {v0, p0}, Lzws;->bh(Ljava/lang/Iterable;Ljava/lang/Iterable;)Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final d()V
    .locals 5

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lxl;->f:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_1

    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    move-object v3, v2

    .line 23
    check-cast v3, Lans;

    .line 24
    .line 25
    iget-object v4, p0, Lxl;->n:Lvu;

    .line 26
    .line 27
    invoke-static {v3, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-nez v3, :cond_0

    .line 32
    .line 33
    invoke-interface {v0, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    :cond_0
    goto :goto_0

    .line 37
    :cond_1
    invoke-direct {p0, v0}, Lxl;->o(Ljava/util/Collection;)Lalf;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    if-nez v0, :cond_2

    .line 42
    .line 43
    sget-object v0, Lalf;->b:Lalf;

    .line 44
    .line 45
    :cond_2
    iget-object v1, p0, Lxl;->n:Lvu;

    .line 46
    .line 47
    iget-object v2, p0, Lxl;->w:Lactd;

    .line 48
    .line 49
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    check-cast v2, Laqf;

    .line 54
    .line 55
    const/4 v3, 0x0

    .line 56
    invoke-virtual {v1, v2, v3, v3, v3}, Lans;->I(Laqf;Laqf;Latk;Latk;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v1, v0}, Lvu;->f(Lalf;)V

    .line 60
    .line 61
    .line 62
    iget-object v0, p0, Lxl;->g:Ljava/util/Set;

    .line 63
    .line 64
    invoke-interface {v0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    invoke-static {v1}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    invoke-virtual {p0, v0}, Lxl;->e(Ljava/util/List;)V

    .line 72
    .line 73
    .line 74
    return-void
.end method

.method public final e(Ljava/util/List;)V
    .locals 6

    .line 1
    const-string v0, "useCases"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v0

    .line 9
    :try_start_0
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    const-string p1, "CXCP"

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    invoke-static {p1, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-eqz p1, :cond_7

    .line 23
    .line 24
    const-string p1, "CXCP"

    .line 25
    .line 26
    const-string v1, "Attach [] from "

    .line 27
    .line 28
    const-string v2, " (Ignored)"

    .line 29
    .line 30
    invoke-static {p0, v1, v2}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-static {p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 35
    .line 36
    .line 37
    goto/16 :goto_3

    .line 38
    .line 39
    :cond_0
    const-string v1, "CXCP"

    .line 40
    .line 41
    const/4 v2, 0x3

    .line 42
    invoke-static {v1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    :cond_1
    new-instance v1, Ljava/util/ArrayList;

    .line 55
    .line 56
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 57
    .line 58
    .line 59
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 64
    .line 65
    .line 66
    move-result v3

    .line 67
    if-eqz v3, :cond_3

    .line 68
    .line 69
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    move-object v4, v3

    .line 74
    check-cast v4, Lans;

    .line 75
    .line 76
    iget-object v5, p0, Lxl;->f:Ljava/util/Set;

    .line 77
    .line 78
    invoke-interface {v5, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result v4

    .line 82
    if-nez v4, :cond_2

    .line 83
    .line 84
    invoke-interface {v1, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    :cond_2
    goto :goto_0

    .line 88
    :cond_3
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 93
    .line 94
    .line 95
    move-result v3

    .line 96
    if-eqz v3, :cond_4

    .line 97
    .line 98
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    check-cast v3, Lans;

    .line 103
    .line 104
    invoke-virtual {v3}, Lans;->M()V

    .line 105
    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_4
    iget-object v2, p0, Lxl;->f:Ljava/util/Set;

    .line 109
    .line 110
    invoke-interface {v2, p1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    if-eqz p1, :cond_5

    .line 115
    .line 116
    invoke-virtual {p0}, Lxl;->c()Ljava/util/Set;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    invoke-direct {p0, p1}, Lxl;->s(Ljava/util/Set;)Z

    .line 121
    .line 122
    .line 123
    move-result p1

    .line 124
    if-nez p1, :cond_5

    .line 125
    .line 126
    invoke-direct {p0}, Lxl;->r()V

    .line 127
    .line 128
    .line 129
    iget-object p1, p0, Lxl;->s:Lvp;

    .line 130
    .line 131
    invoke-static {v2}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 132
    .line 133
    .line 134
    move-result-object v3

    .line 135
    invoke-virtual {p1, v3}, Lvp;->d(Ljava/util/List;)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {p0, v2}, Lxl;->g(Ljava/util/Set;)V

    .line 139
    .line 140
    .line 141
    :cond_5
    iget-boolean p1, p0, Lxl;->i:Z

    .line 142
    .line 143
    if-nez p1, :cond_6

    .line 144
    .line 145
    iget-object p0, p0, Lxl;->A:Ljava/util/Set;

    .line 146
    .line 147
    invoke-interface {p0, v1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 148
    .line 149
    .line 150
    goto :goto_3

    .line 151
    :cond_6
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 156
    .line 157
    .line 158
    move-result p1

    .line 159
    if-eqz p1, :cond_7

    .line 160
    .line 161
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    check-cast p1, Lans;

    .line 166
    .line 167
    invoke-virtual {p1}, Lans;->o()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 168
    .line 169
    .line 170
    goto :goto_2

    .line 171
    :cond_7
    :goto_3
    monitor-exit v0

    .line 172
    return-void

    .line 173
    :catchall_0
    move-exception p0

    .line 174
    monitor-exit v0

    .line 175
    throw p0
.end method

.method public final f(Ljava/util/List;)V
    .locals 4

    .line 1
    const-string v0, "useCases"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v0

    .line 9
    :try_start_0
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    const-string p1, "CXCP"

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    invoke-static {p1, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-eqz p1, :cond_7

    .line 23
    .line 24
    const-string p1, "CXCP"

    .line 25
    .line 26
    const-string v1, "Detaching [] from "

    .line 27
    .line 28
    const-string v2, " (Ignored)"

    .line 29
    .line 30
    invoke-static {p0, v1, v2}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-static {p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 35
    .line 36
    .line 37
    goto/16 :goto_2

    .line 38
    .line 39
    :cond_0
    const-string v1, "CXCP"

    .line 40
    .line 41
    const/4 v2, 0x3

    .line 42
    invoke-static {v1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    :cond_1
    iget-object v1, p0, Lxl;->g:Ljava/util/Set;

    .line 55
    .line 56
    invoke-interface {v1, p1}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 57
    .line 58
    .line 59
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    if-eqz v2, :cond_3

    .line 68
    .line 69
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    check-cast v2, Lans;

    .line 74
    .line 75
    iget-object v3, p0, Lxl;->f:Ljava/util/Set;

    .line 76
    .line 77
    invoke-interface {v3, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v3

    .line 81
    if-eqz v3, :cond_2

    .line 82
    .line 83
    invoke-virtual {v2}, Lans;->p()V

    .line 84
    .line 85
    .line 86
    :cond_2
    goto :goto_0

    .line 87
    :cond_3
    iget-object v1, p0, Lxl;->f:Ljava/util/Set;

    .line 88
    .line 89
    invoke-interface {v1, p1}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 90
    .line 91
    .line 92
    move-result v2

    .line 93
    if-eqz v2, :cond_6

    .line 94
    .line 95
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 96
    .line 97
    .line 98
    move-result v2

    .line 99
    if-eqz v2, :cond_4

    .line 100
    .line 101
    const/4 v2, 0x0

    .line 102
    iput-object v2, p0, Lxl;->m:Laqz;

    .line 103
    .line 104
    :cond_4
    invoke-virtual {p0}, Lxl;->c()Ljava/util/Set;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    invoke-direct {p0, v2}, Lxl;->s(Ljava/util/Set;)Z

    .line 109
    .line 110
    .line 111
    move-result v2

    .line 112
    if-nez v2, :cond_7

    .line 113
    .line 114
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 115
    .line 116
    .line 117
    move-result v2

    .line 118
    if-eqz v2, :cond_5

    .line 119
    .line 120
    iget-object v2, p0, Lxl;->a:Lqu;

    .line 121
    .line 122
    const/4 v3, 0x0

    .line 123
    invoke-interface {v2, v3}, Lqu;->f(Z)V

    .line 124
    .line 125
    .line 126
    iget-object v2, p0, Lxl;->s:Lvp;

    .line 127
    .line 128
    sget-object v3, Lacuo;->a:Lacuo;

    .line 129
    .line 130
    invoke-virtual {v2, v3}, Lvp;->d(Ljava/util/List;)V

    .line 131
    .line 132
    .line 133
    goto :goto_1

    .line 134
    :cond_5
    invoke-direct {p0}, Lxl;->r()V

    .line 135
    .line 136
    .line 137
    iget-object v2, p0, Lxl;->s:Lvp;

    .line 138
    .line 139
    invoke-static {v1}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 140
    .line 141
    .line 142
    move-result-object v3

    .line 143
    invoke-virtual {v2, v3}, Lvp;->d(Ljava/util/List;)V

    .line 144
    .line 145
    .line 146
    :goto_1
    invoke-virtual {p0, v1}, Lxl;->g(Ljava/util/Set;)V

    .line 147
    .line 148
    .line 149
    :cond_6
    iget-object p0, p0, Lxl;->A:Ljava/util/Set;

    .line 150
    .line 151
    invoke-interface {p0, p1}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 152
    .line 153
    .line 154
    :cond_7
    :goto_2
    monitor-exit v0

    .line 155
    return-void

    .line 156
    :catchall_0
    move-exception p0

    .line 157
    monitor-exit v0

    .line 158
    throw p0
.end method

.method public final g(Ljava/util/Set;)V
    .locals 14

    .line 1
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    xor-int/2addr v0, v1

    .line 7
    invoke-direct {p0, v0}, Lxl;->p(Z)V

    .line 8
    .line 9
    .line 10
    invoke-static {p1}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    iget-object v3, p0, Lxl;->z:Ltb;

    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-virtual {v3}, Ltb;->a()V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Lxl;->C:Ljava/util/Set;

    .line 27
    .line 28
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-eqz p1, :cond_d

    .line 37
    .line 38
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Lwo;

    .line 43
    .line 44
    invoke-interface {p1, v4}, Lwo;->dr(Lwu;)V

    .line 45
    .line 46
    .line 47
    invoke-interface {p1}, Lwo;->dq()V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iget-object v2, v3, Ltb;->a:Ljava/lang/Object;

    .line 52
    .line 53
    monitor-enter v2

    .line 54
    :try_start_0
    iput-boolean v1, v3, Ltb;->b:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 55
    .line 56
    monitor-exit v2

    .line 57
    iget-boolean v2, p0, Lxl;->i:Z

    .line 58
    .line 59
    if-nez v2, :cond_1

    .line 60
    .line 61
    iget-object v2, p0, Lxl;->C:Ljava/util/Set;

    .line 62
    .line 63
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 68
    .line 69
    .line 70
    move-result v3

    .line 71
    if-eqz v3, :cond_1

    .line 72
    .line 73
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    check-cast v3, Lwo;

    .line 78
    .line 79
    invoke-interface {v3, v4}, Lwo;->dr(Lwu;)V

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_1
    iget-object v2, p0, Lxl;->n:Lvu;

    .line 84
    .line 85
    invoke-interface {p1, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v3

    .line 89
    if-eqz v3, :cond_5

    .line 90
    .line 91
    new-instance v3, Ljava/util/ArrayList;

    .line 92
    .line 93
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 94
    .line 95
    .line 96
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 101
    .line 102
    .line 103
    move-result v5

    .line 104
    if-eqz v5, :cond_3

    .line 105
    .line 106
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    move-object v6, v5

    .line 111
    check-cast v6, Lans;

    .line 112
    .line 113
    invoke-static {v6, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v6

    .line 117
    if-nez v6, :cond_2

    .line 118
    .line 119
    invoke-interface {v3, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 120
    .line 121
    .line 122
    :cond_2
    goto :goto_2

    .line 123
    :cond_3
    invoke-direct {p0, v3}, Lxl;->o(Ljava/util/Collection;)Lalf;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    if-eqz p1, :cond_5

    .line 128
    .line 129
    iget-object v3, v2, Lans;->k:Lasz;

    .line 130
    .line 131
    if-eqz v3, :cond_4

    .line 132
    .line 133
    iget-object v3, v3, Lasz;->d:Lalf;

    .line 134
    .line 135
    goto :goto_3

    .line 136
    :cond_4
    move-object v3, v4

    .line 137
    :goto_3
    invoke-static {v3, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 138
    .line 139
    .line 140
    move-result v3

    .line 141
    if-nez v3, :cond_5

    .line 142
    .line 143
    invoke-virtual {v2, p1}, Lvu;->f(Lalf;)V

    .line 144
    .line 145
    .line 146
    :cond_5
    invoke-virtual {p0}, Lxl;->a()Lasv;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    if-eqz p1, :cond_6

    .line 151
    .line 152
    invoke-interface {p1}, Lasv;->a()Landroid/util/Pair;

    .line 153
    .line 154
    .line 155
    move-result-object p1

    .line 156
    if-eqz p1, :cond_6

    .line 157
    .line 158
    iget-object v2, p1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 159
    .line 160
    check-cast v2, Ljava/lang/Integer;

    .line 161
    .line 162
    if-eqz v2, :cond_6

    .line 163
    .line 164
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 165
    .line 166
    .line 167
    move-result v2

    .line 168
    if-ne v2, v1, :cond_6

    .line 169
    .line 170
    iget-object p1, p1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast p1, Ljava/lang/Integer;

    .line 173
    .line 174
    move-object v7, p1

    .line 175
    goto :goto_4

    .line 176
    :cond_6
    move-object v7, v4

    .line 177
    :goto_4
    const/4 p1, 0x3

    .line 178
    if-eqz v7, :cond_7

    .line 179
    .line 180
    const-string v1, "CXCP"

    .line 181
    .line 182
    invoke-static {v1, p1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 183
    .line 184
    .line 185
    invoke-virtual {p0}, Lxl;->a()Lasv;

    .line 186
    .line 187
    .line 188
    move-result-object v1

    .line 189
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 190
    .line 191
    .line 192
    iget-object v2, p0, Lxl;->x:Lactd;

    .line 193
    .line 194
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v2

    .line 198
    check-cast v2, Laks;

    .line 199
    .line 200
    invoke-interface {v1}, Lasv;->f()V

    .line 201
    .line 202
    .line 203
    :cond_7
    new-instance v6, Lql;

    .line 204
    .line 205
    iget-boolean v1, p0, Lxl;->j:Z

    .line 206
    .line 207
    iget-object v2, p0, Lxl;->m:Laqz;

    .line 208
    .line 209
    const/4 v3, 0x0

    .line 210
    invoke-direct {v6, v0, v1, v2, v3}, Lql;-><init>(Ljava/util/Collection;ZLaqz;Z)V

    .line 211
    .line 212
    .line 213
    iget-object v8, p0, Lxl;->z:Ltb;

    .line 214
    .line 215
    iget-object v0, p0, Lxl;->B:Lacxs;

    .line 216
    .line 217
    iget-object v1, p0, Lxl;->v:Lpn;

    .line 218
    .line 219
    invoke-virtual {p0}, Lxl;->a()Lasv;

    .line 220
    .line 221
    .line 222
    move-result-object v12

    .line 223
    const-string v2, "cameraGraphConfigProvider"

    .line 224
    .line 225
    invoke-static {v8, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    const-string v2, "cameraGraphFactory"

    .line 229
    .line 230
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    const-string v2, "cameraStateAdapter"

    .line 234
    .line 235
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    new-instance v9, Lbfo;

    .line 239
    .line 240
    invoke-direct {v9, v1}, Lbfo;-><init>(Lpn;)V

    .line 241
    .line 242
    .line 243
    new-instance v5, Lss;

    .line 244
    .line 245
    const/4 v10, 0x0

    .line 246
    invoke-direct/range {v5 .. v10}, Lss;-><init>(Lql;Ljava/lang/Integer;Ltb;Lbfo;I)V

    .line 247
    .line 248
    .line 249
    new-instance v13, Lacto;

    .line 250
    .line 251
    invoke-direct {v13, v5}, Lacto;-><init>(Lacxh;)V

    .line 252
    .line 253
    .line 254
    new-instance v8, Lst;

    .line 255
    .line 256
    move-object v11, v6

    .line 257
    move-object v10, v9

    .line 258
    move-object v9, v0

    .line 259
    invoke-direct/range {v8 .. v13}, Lst;-><init>(Lacxs;Lbfo;Lql;Lasv;Lacth;)V

    .line 260
    .line 261
    .line 262
    iget-boolean v0, p0, Lxl;->i:Z

    .line 263
    .line 264
    if-eqz v0, :cond_c

    .line 265
    .line 266
    iget-object v0, p0, Lxl;->r:Lactd;

    .line 267
    .line 268
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    move-result-object v0

    .line 272
    check-cast v0, Lvlw;

    .line 273
    .line 274
    iput-object v8, v0, Lvlw;->c:Ljava/lang/Object;

    .line 275
    .line 276
    iget-object v1, v0, Lvlw;->c:Ljava/lang/Object;

    .line 277
    .line 278
    const-class v2, Lst;

    .line 279
    .line 280
    invoke-static {v1, v2}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 281
    .line 282
    .line 283
    iget-object v1, v0, Lvlw;->b:Ljava/lang/Object;

    .line 284
    .line 285
    iget-object v2, v0, Lvlw;->a:Ljava/lang/Object;

    .line 286
    .line 287
    new-instance v5, Lsq;

    .line 288
    .line 289
    iget-object v0, v0, Lvlw;->c:Ljava/lang/Object;

    .line 290
    .line 291
    check-cast v0, Lst;

    .line 292
    .line 293
    check-cast v2, Lso;

    .line 294
    .line 295
    check-cast v1, Laxn;

    .line 296
    .line 297
    invoke-direct {v5, v1, v2, v0}, Lsq;-><init>(Laxn;Lso;Lst;)V

    .line 298
    .line 299
    .line 300
    iput-object v5, p0, Lxl;->E:Lsq;

    .line 301
    .line 302
    invoke-virtual {p0}, Lxl;->j()Lwr;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    if-eqz v0, :cond_b

    .line 307
    .line 308
    iget-object v1, v0, Lwr;->i:Laalt;

    .line 309
    .line 310
    iget-object v1, v1, Laalt;->b:Ljava/lang/Object;

    .line 311
    .line 312
    new-instance v2, Lwp;

    .line 313
    .line 314
    invoke-direct {v2, v4, v0}, Lwp;-><init>(Lacvx;Lwr;)V

    .line 315
    .line 316
    .line 317
    invoke-static {v1, v4, v3, v2, p1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 318
    .line 319
    .line 320
    iget-object v1, p0, Lxl;->C:Ljava/util/Set;

    .line 321
    .line 322
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 323
    .line 324
    .line 325
    move-result-object v1

    .line 326
    :goto_5
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 327
    .line 328
    .line 329
    move-result v2

    .line 330
    if-eqz v2, :cond_8

    .line 331
    .line 332
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object v2

    .line 336
    check-cast v2, Lwo;

    .line 337
    .line 338
    iget-object v3, v0, Lwr;->c:Lwu;

    .line 339
    .line 340
    invoke-interface {v2, v3}, Lwo;->dr(Lwu;)V

    .line 341
    .line 342
    .line 343
    goto :goto_5

    .line 344
    :cond_8
    iget-boolean v1, p0, Lxl;->h:Z

    .line 345
    .line 346
    invoke-virtual {v0, v1}, Lwr;->c(Z)V

    .line 347
    .line 348
    .line 349
    invoke-virtual {p0}, Lxl;->c()Ljava/util/Set;

    .line 350
    .line 351
    .line 352
    move-result-object v0

    .line 353
    invoke-virtual {p0, v0}, Lxl;->n(Ljava/util/Set;)V

    .line 354
    .line 355
    .line 356
    const-string v0, "CXCP"

    .line 357
    .line 358
    invoke-static {v0, p1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 359
    .line 360
    .line 361
    move-result p1

    .line 362
    if-eqz p1, :cond_9

    .line 363
    .line 364
    iget-object p1, p0, Lxl;->A:Ljava/util/Set;

    .line 365
    .line 366
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 367
    .line 368
    .line 369
    :cond_9
    iget-object p0, p0, Lxl;->A:Ljava/util/Set;

    .line 370
    .line 371
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 372
    .line 373
    .line 374
    move-result-object p1

    .line 375
    :goto_6
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 376
    .line 377
    .line 378
    move-result v0

    .line 379
    if-eqz v0, :cond_a

    .line 380
    .line 381
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    check-cast v0, Lans;

    .line 386
    .line 387
    invoke-virtual {v0}, Lans;->o()V

    .line 388
    .line 389
    .line 390
    goto :goto_6

    .line 391
    :cond_a
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 392
    .line 393
    .line 394
    goto :goto_7

    .line 395
    :cond_b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 396
    .line 397
    const-string p1, "Required value was null."

    .line 398
    .line 399
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 400
    .line 401
    .line 402
    throw p0

    .line 403
    :cond_c
    iget-object p1, p0, Lxl;->D:Lpd;

    .line 404
    .line 405
    iget-object p0, p0, Lxl;->x:Lactd;

    .line 406
    .line 407
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 408
    .line 409
    .line 410
    move-result-object p0

    .line 411
    check-cast p0, Laks;

    .line 412
    .line 413
    const-string v0, "cameraInfo"

    .line 414
    .line 415
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 416
    .line 417
    .line 418
    iget-object p0, p1, Lpd;->a:Ljava/lang/Object;

    .line 419
    .line 420
    monitor-enter p0

    .line 421
    monitor-exit p0

    .line 422
    :cond_d
    :goto_7
    return-void

    .line 423
    :catchall_0
    move-exception v0

    .line 424
    move-object p0, v0

    .line 425
    monitor-exit v2

    .line 426
    throw p0
.end method

.method public final h()V
    .locals 2

    .line 1
    iget-object v0, p0, Lxl;->f:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0}, Lxl;->c()Ljava/util/Set;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {p0, v0}, Lxl;->i(Ljava/util/Set;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Lxl;->d()V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-direct {p0, v0}, Lxl;->u(Ljava/util/Set;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_1

    .line 28
    .line 29
    invoke-direct {p0}, Lxl;->q()V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    invoke-virtual {p0, v0}, Lxl;->n(Ljava/util/Set;)V

    .line 34
    .line 35
    .line 36
    :cond_2
    :goto_0
    return-void
.end method

.method public final i(Ljava/util/Set;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lxl;->b:Lalb;

    .line 2
    .line 3
    invoke-virtual {v0}, Lalb;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lxl;->f:Ljava/util/Set;

    .line 11
    .line 12
    iget-object v2, p0, Lxl;->n:Lvu;

    .line 13
    .line 14
    invoke-interface {v0, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    invoke-direct {p0, p1}, Lxl;->t(Ljava/util/Set;)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    if-eqz p0, :cond_0

    .line 25
    .line 26
    const/4 v1, 0x1

    .line 27
    :cond_0
    return v1
.end method

.method public final j()Lwr;
    .locals 0

    .line 1
    iget-object p0, p0, Lxl;->E:Lsq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lsq;->m:Labug;

    .line 6
    .line 7
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lwr;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return-object p0
.end method

.method public final m()V
    .locals 1

    .line 1
    iget-object v0, p0, Lxl;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lxl;->D:Lpd;

    .line 5
    .line 6
    invoke-virtual {p0}, Lpd;->b()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    .line 9
    monitor-exit v0

    .line 10
    return-void

    .line 11
    :catchall_0
    move-exception p0

    .line 12
    monitor-exit v0

    .line 13
    throw p0
.end method

.method public final n(Ljava/util/Set;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lxl;->j()Lwr;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    iget-boolean v1, p0, Lxl;->j:Z

    .line 8
    .line 9
    iget-object v0, v0, Lwr;->c:Lwu;

    .line 10
    .line 11
    invoke-interface {v0, v1, p1}, Lwu;->h(ZLjava/util/Collection;)Ladco;

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lxl;->C:Ljava/util/Set;

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lwo;

    .line 31
    .line 32
    instance-of v1, v0, Lvl;

    .line 33
    .line 34
    if-eqz v1, :cond_1

    .line 35
    .line 36
    check-cast v0, Lvl;

    .line 37
    .line 38
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    check-cast v1, Lans;

    .line 53
    .line 54
    instance-of v2, v1, Lamx;

    .line 55
    .line 56
    if-eqz v2, :cond_0

    .line 57
    .line 58
    check-cast v1, Lamx;

    .line 59
    .line 60
    invoke-virtual {v1}, Lans;->A()Landroid/util/Size;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    if-eqz v1, :cond_0

    .line 65
    .line 66
    new-instance v2, Landroid/util/Rational;

    .line 67
    .line 68
    invoke-virtual {v1}, Landroid/util/Size;->getWidth()I

    .line 69
    .line 70
    .line 71
    move-result v3

    .line 72
    invoke-virtual {v1}, Landroid/util/Size;->getHeight()I

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    invoke-direct {v2, v3, v1}, Landroid/util/Rational;-><init>(II)V

    .line 77
    .line 78
    .line 79
    :cond_0
    goto :goto_1

    .line 80
    :cond_1
    goto :goto_0

    .line 81
    :cond_2
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "UseCaseManager<"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lxl;->z:Ltb;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const/16 p0, 0x3e

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method
