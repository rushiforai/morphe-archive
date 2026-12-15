.class final Lwz;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Lxg;

.field final synthetic d:Lwt;

.field final synthetic e:Ljava/util/List;


# direct methods
.method public constructor <init>(Lxg;Lwt;Ljava/util/List;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwz;->c:Lxg;

    .line 2
    .line 3
    iput-object p2, p0, Lwz;->d:Lwt;

    .line 4
    .line 5
    iput-object p3, p0, Lwz;->e:Ljava/util/List;

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lwz;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lwz;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, v0, Lwz;->b:I

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    iget-object v0, v0, Lwz;->a:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    move-object v1, v0

    .line 15
    goto/16 :goto_2

    .line 16
    .line 17
    :cond_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    iget-object v2, v0, Lwz;->d:Lwt;

    .line 21
    .line 22
    iget-object v3, v0, Lwz;->e:Ljava/util/List;

    .line 23
    .line 24
    const-string v4, "CXCP"

    .line 25
    .line 26
    const/4 v5, 0x3

    .line 27
    invoke-static {v4, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    if-eqz v4, :cond_1

    .line 32
    .line 33
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    :cond_1
    iget-object v4, v0, Lwz;->c:Lxg;

    .line 40
    .line 41
    iget-boolean v5, v4, Lxg;->h:Z

    .line 42
    .line 43
    const/4 v6, 0x0

    .line 44
    if-nez v5, :cond_a

    .line 45
    .line 46
    new-instance v5, Lacyx;

    .line 47
    .line 48
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 49
    .line 50
    .line 51
    new-instance v7, Lacyx;

    .line 52
    .line 53
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 54
    .line 55
    .line 56
    new-instance v8, Lacyx;

    .line 57
    .line 58
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V

    .line 59
    .line 60
    .line 61
    iget-object v9, v4, Lxg;->i:Ljava/util/Map;

    .line 62
    .line 63
    monitor-enter v9

    .line 64
    :try_start_0
    invoke-interface {v9, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v10

    .line 68
    if-nez v10, :cond_2

    .line 69
    .line 70
    new-instance v10, Lww;

    .line 71
    .line 72
    const/16 v11, 0xf

    .line 73
    .line 74
    invoke-direct {v10, v6, v11}, Lww;-><init>(Labh;I)V

    .line 75
    .line 76
    .line 77
    invoke-interface {v9, v2, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    :cond_2
    check-cast v10, Lww;

    .line 81
    .line 82
    new-instance v11, Lsx;

    .line 83
    .line 84
    invoke-direct {v11}, Lsx;-><init>()V

    .line 85
    .line 86
    .line 87
    iget-object v12, v10, Lww;->a:Lsx;

    .line 88
    .line 89
    iget-object v12, v12, Lsx;->a:Larz;

    .line 90
    .line 91
    invoke-virtual {v11, v12}, Lsx;->b(Laqz;)V

    .line 92
    .line 93
    .line 94
    const-string v12, "keys"

    .line 95
    .line 96
    invoke-static {v3, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 104
    .line 105
    .line 106
    move-result v12

    .line 107
    if-eqz v12, :cond_3

    .line 108
    .line 109
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v12

    .line 113
    check-cast v12, Landroid/hardware/camera2/CaptureRequest$Key;

    .line 114
    .line 115
    invoke-static {v12}, La;->bN(Landroid/hardware/camera2/CaptureRequest$Key;)Laqw;

    .line 116
    .line 117
    .line 118
    move-result-object v12

    .line 119
    iget-object v13, v11, Lsx;->a:Larz;

    .line 120
    .line 121
    invoke-virtual {v13, v12}, Larz;->e(Laqw;)V

    .line 122
    .line 123
    .line 124
    goto :goto_0

    .line 125
    :cond_3
    iget-object v3, v10, Lww;->b:Ljava/util/Map;

    .line 126
    .line 127
    invoke-static {v3}, Lzws;->ag(Ljava/util/Map;)Ljava/util/Map;

    .line 128
    .line 129
    .line 130
    move-result-object v3

    .line 131
    iget-object v12, v10, Lww;->c:Ljava/util/Set;

    .line 132
    .line 133
    invoke-static {v12}, Lzws;->bi(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 134
    .line 135
    .line 136
    move-result-object v12

    .line 137
    invoke-static {v10, v11, v3, v12}, Lww;->a(Lww;Lsx;Ljava/util/Map;Ljava/util/Set;)Lww;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    invoke-interface {v9, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    invoke-static {v9}, Lxg;->r(Ljava/util/Map;)Lww;

    .line 145
    .line 146
    .line 147
    move-result-object v2

    .line 148
    iget-object v3, v2, Lww;->a:Lsx;

    .line 149
    .line 150
    invoke-virtual {v3}, Lsx;->a()Lsy;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    invoke-static {v3}, La;->bO(Laqz;)Ljava/util/Map;

    .line 155
    .line 156
    .line 157
    move-result-object v3

    .line 158
    iput-object v3, v5, Lacyx;->a:Ljava/lang/Object;

    .line 159
    .line 160
    iget-object v3, v2, Lww;->d:Labh;

    .line 161
    .line 162
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 163
    .line 164
    .line 165
    iget v3, v3, Labh;->a:I

    .line 166
    .line 167
    const/4 v10, -0x1

    .line 168
    const/4 v11, 0x1

    .line 169
    if-eq v3, v10, :cond_4

    .line 170
    .line 171
    iget-object v3, v2, Lww;->d:Labh;

    .line 172
    .line 173
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    iget v3, v3, Labh;->a:I

    .line 177
    .line 178
    goto :goto_1

    .line 179
    :cond_4
    move v3, v11

    .line 180
    :goto_1
    invoke-virtual {v4}, Lxg;->a()Lti;

    .line 181
    .line 182
    .line 183
    move-result-object v10

    .line 184
    invoke-interface {v10, v3}, Lti;->b(I)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v4}, Lxg;->n()Lwb;

    .line 188
    .line 189
    .line 190
    move-result-object v10

    .line 191
    if-eqz v10, :cond_5

    .line 192
    .line 193
    invoke-virtual {v10}, Lwb;->e()I

    .line 194
    .line 195
    .line 196
    move-result v10

    .line 197
    if-eq v10, v3, :cond_6

    .line 198
    .line 199
    :cond_5
    new-instance v10, Ljava/lang/Integer;

    .line 200
    .line 201
    invoke-direct {v10, v3}, Ljava/lang/Integer;-><init>(I)V

    .line 202
    .line 203
    .line 204
    iput-object v10, v8, Lacyx;->a:Ljava/lang/Object;

    .line 205
    .line 206
    :cond_6
    invoke-virtual {v4}, Lxg;->o()Lxk;

    .line 207
    .line 208
    .line 209
    move-result-object v12

    .line 210
    iget-object v10, v5, Lacyx;->a:Ljava/lang/Object;

    .line 211
    .line 212
    move-object v13, v10

    .line 213
    check-cast v13, Ljava/util/Map;

    .line 214
    .line 215
    sget-object v10, Lwl;->a:Laka;

    .line 216
    .line 217
    invoke-static {v2}, Lxg;->s(Lww;)Latg;

    .line 218
    .line 219
    .line 220
    move-result-object v14

    .line 221
    new-instance v15, Lactk;

    .line 222
    .line 223
    invoke-direct {v15, v10, v14}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    invoke-static {v15}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 227
    .line 228
    .line 229
    move-result-object v14

    .line 230
    new-instance v10, Labh;

    .line 231
    .line 232
    invoke-direct {v10, v3}, Labh;-><init>(I)V

    .line 233
    .line 234
    .line 235
    iget-object v2, v2, Lww;->c:Ljava/util/Set;

    .line 236
    .line 237
    const/4 v15, 0x0

    .line 238
    const/16 v18, 0x0

    .line 239
    .line 240
    move-object/from16 v17, v2

    .line 241
    .line 242
    move-object/from16 v16, v10

    .line 243
    .line 244
    invoke-virtual/range {v12 .. v18}, Lxk;->c(Ljava/util/Map;Ljava/util/Map;Ljava/util/Set;Labh;Ljava/util/Set;Lahe;)Lactk;

    .line 245
    .line 246
    .line 247
    move-result-object v2

    .line 248
    iput-object v2, v7, Lacyx;->a:Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 249
    .line 250
    monitor-exit v9

    .line 251
    iget-object v2, v8, Lacyx;->a:Ljava/lang/Object;

    .line 252
    .line 253
    if-eqz v2, :cond_7

    .line 254
    .line 255
    invoke-virtual {v4}, Lxg;->n()Lwb;

    .line 256
    .line 257
    .line 258
    move-result-object v2

    .line 259
    if-eqz v2, :cond_7

    .line 260
    .line 261
    iget-object v3, v8, Lacyx;->a:Ljava/lang/Object;

    .line 262
    .line 263
    check-cast v3, Ljava/lang/Number;

    .line 264
    .line 265
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 266
    .line 267
    .line 268
    move-result v3

    .line 269
    invoke-virtual {v2, v3}, Lwb;->j(I)V

    .line 270
    .line 271
    .line 272
    :cond_7
    iget-object v2, v4, Lxg;->f:Lalb;

    .line 273
    .line 274
    invoke-static {v2}, Lyc;->a(Lalb;)Lyb;

    .line 275
    .line 276
    .line 277
    move-result-object v2

    .line 278
    if-eqz v2, :cond_8

    .line 279
    .line 280
    iget-object v3, v5, Lacyx;->a:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast v3, Ljava/util/Map;

    .line 283
    .line 284
    invoke-static {v3}, Lzws;->af(Ljava/util/Map;)Ljava/util/Map;

    .line 285
    .line 286
    .line 287
    move-result-object v3

    .line 288
    invoke-static {v2, v3}, Lyc;->b(Lyb;Ljava/util/Map;)V

    .line 289
    .line 290
    .line 291
    :cond_8
    iget-object v2, v7, Lacyx;->a:Ljava/lang/Object;

    .line 292
    .line 293
    check-cast v2, Lactk;

    .line 294
    .line 295
    iget-object v3, v2, Lactk;->a:Ljava/lang/Object;

    .line 296
    .line 297
    check-cast v3, Ladco;

    .line 298
    .line 299
    iget-object v2, v2, Lactk;->b:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast v2, Ljava/lang/Boolean;

    .line 302
    .line 303
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 304
    .line 305
    .line 306
    move-result v2

    .line 307
    if-eqz v2, :cond_9

    .line 308
    .line 309
    invoke-virtual {v4}, Lxg;->o()Lxk;

    .line 310
    .line 311
    .line 312
    move-result-object v2

    .line 313
    iput-object v3, v0, Lwz;->a:Ljava/lang/Object;

    .line 314
    .line 315
    iput v11, v0, Lwz;->b:I

    .line 316
    .line 317
    invoke-virtual {v2, v6, v0}, Lxk;->b(Lahe;Lacvx;)Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object v0

    .line 321
    if-eq v0, v1, :cond_b

    .line 322
    .line 323
    :cond_9
    move-object v1, v3

    .line 324
    goto :goto_2

    .line 325
    :catchall_0
    move-exception v0

    .line 326
    monitor-exit v9

    .line 327
    throw v0

    .line 328
    :cond_a
    move-object v1, v6

    .line 329
    :goto_2
    if-nez v1, :cond_b

    .line 330
    .line 331
    sget-object v1, Lxg;->l:Ladby;

    .line 332
    .line 333
    :cond_b
    return-object v1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lwz;

    .line 2
    .line 3
    iget-object v1, p0, Lwz;->c:Lxg;

    .line 4
    .line 5
    iget-object v2, p0, Lwz;->d:Lwt;

    .line 6
    .line 7
    iget-object p0, p0, Lwz;->e:Ljava/util/List;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p1}, Lwz;-><init>(Lxg;Lwt;Ljava/util/List;Lacvx;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method
