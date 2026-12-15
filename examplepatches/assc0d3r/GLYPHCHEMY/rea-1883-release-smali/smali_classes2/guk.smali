.class public final Lguk;
.super Lgug;
.source "PG"


# instance fields
.field public final a:Lcig;

.field private b:Lgui;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 37
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Lcig;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lgug;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lguk;->a:Lcig;

    .line 5
    .line 6
    new-instance p1, Lgul;

    .line 7
    .line 8
    invoke-direct {p1, p0}, Lgul;-><init>(Lguk;)V

    .line 9
    .line 10
    .line 11
    new-instance p1, Lgum;

    .line 12
    .line 13
    invoke-direct {p1, p0}, Lgum;-><init>(Lguk;)V

    .line 14
    .line 15
    .line 16
    new-instance p1, Lgun;

    .line 17
    .line 18
    invoke-direct {p1, p0}, Lgun;-><init>(Lguk;)V

    .line 19
    .line 20
    .line 21
    new-instance p1, Lguo;

    .line 22
    .line 23
    invoke-direct {p1, p0}, Lguo;-><init>(Lguk;)V

    .line 24
    .line 25
    .line 26
    new-instance p1, Lgup;

    .line 27
    .line 28
    invoke-direct {p1, p0}, Lgup;-><init>(Lguk;)V

    .line 29
    .line 30
    .line 31
    new-instance p1, Lguq;

    .line 32
    .line 33
    invoke-direct {p1, p0}, Lguq;-><init>(Lguk;)V

    .line 34
    .line 35
    .line 36
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/List;Lacvx;)Ljava/lang/Object;
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, "DELETE FROM custom_sticker_metadata WHERE id in ("

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 9
    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-static {v0, v1}, Lbow;->g(Ljava/lang/StringBuilder;I)V

    .line 16
    .line 17
    .line 18
    const/16 v1, 0x29

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    new-instance v1, Ldnh;

    .line 28
    .line 29
    const/4 v2, 0x3

    .line 30
    invoke-direct {v1, v0, p1, v2}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Lguk;->a:Lcig;

    .line 34
    .line 35
    const/4 p1, 0x0

    .line 36
    const/4 v0, 0x1

    .line 37
    invoke-static {p0, p1, v0, v1, p2}, Lcii;->m(Lcig;ZZLacxs;Lacvx;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    return-object p0
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 2

    .line 1
    new-instance v0, Lewh;

    .line 2
    .line 3
    const/16 v1, 0xe

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lewh;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lguk;->a:Lcig;

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    invoke-static {p0, v1, v1, v0, p1}, Lcii;->m(Lcig;ZZLacxs;Lacvx;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final c(Lacvx;)Ljava/lang/Object;
    .locals 2

    .line 1
    new-instance v0, Lewh;

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lewh;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lguk;->a:Lcig;

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    invoke-static {p0, v1, v1, v0, p1}, Lcii;->m(Lcig;ZZLacxs;Lacvx;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final declared-synchronized i()Lgui;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lguk;->b:Lgui;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lguk;->a:Lcig;

    .line 7
    .line 8
    const-class v1, Lgui;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lcig;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lgui;

    .line 15
    .line 16
    iput-object v0, p0, Lguk;->b:Lgui;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    :cond_0
    monitor-exit p0

    .line 19
    return-object v0

    .line 20
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    throw v0

    .line 22
    :catchall_0
    move-exception v0

    .line 23
    goto :goto_0
.end method

.method public final j(Lclq;Ljava/util/HashMap;)V
    .locals 20

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-interface {v2}, Ljava/util/Set;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    if-nez v3, :cond_e

    .line 14
    .line 15
    invoke-virtual {v1}, Ljava/util/HashMap;->size()I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    const/16 v4, 0x3e7

    .line 20
    .line 21
    const/4 v5, 0x4

    .line 22
    const/4 v6, 0x0

    .line 23
    if-le v3, v4, :cond_0

    .line 24
    .line 25
    new-instance v2, Ldnh;

    .line 26
    .line 27
    move-object/from16 v3, p0

    .line 28
    .line 29
    invoke-direct {v2, v3, v0, v5, v6}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 30
    .line 31
    .line 32
    invoke-static {v1, v2}, Lbow;->h(Ljava/util/HashMap;Lacxs;)V

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :cond_0
    move-object/from16 v3, p0

    .line 37
    .line 38
    new-instance v4, Ljava/lang/StringBuilder;

    .line 39
    .line 40
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 41
    .line 42
    .line 43
    const-string v7, "SELECT `id`,`createdAt`,`path`,`contentUri`,`mimeType`,`width`,`height`,`backup`,`parentCustomSticker`,`parentExternalImage` FROM `image_files` WHERE `parentCustomSticker` IN ("

    .line 44
    .line 45
    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-interface {v2}, Ljava/util/Set;->size()I

    .line 49
    .line 50
    .line 51
    move-result v7

    .line 52
    invoke-static {v4, v7}, Lbow;->g(Ljava/lang/StringBuilder;I)V

    .line 53
    .line 54
    .line 55
    const/16 v7, 0x29

    .line 56
    .line 57
    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v4

    .line 64
    invoke-virtual {v0, v4}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    const/4 v2, 0x1

    .line 73
    move v7, v2

    .line 74
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 75
    .line 76
    .line 77
    move-result v8

    .line 78
    if-eqz v8, :cond_1

    .line 79
    .line 80
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v8

    .line 84
    check-cast v8, Ljava/lang/String;

    .line 85
    .line 86
    invoke-interface {v4, v7, v8}, Lckx;->j(ILjava/lang/String;)V

    .line 87
    .line 88
    .line 89
    add-int/2addr v7, v2

    .line 90
    goto :goto_0

    .line 91
    :cond_1
    :try_start_0
    const-string v0, "parentCustomSticker"

    .line 92
    .line 93
    invoke-static {v4, v0}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 94
    .line 95
    .line 96
    move-result v0

    .line 97
    const/4 v7, -0x1

    .line 98
    if-eq v0, v7, :cond_d

    .line 99
    .line 100
    :goto_1
    invoke-interface {v4}, Lckx;->m()Z

    .line 101
    .line 102
    .line 103
    move-result v7

    .line 104
    if-eqz v7, :cond_d

    .line 105
    .line 106
    invoke-interface {v4, v0}, Lckx;->l(I)Z

    .line 107
    .line 108
    .line 109
    move-result v7

    .line 110
    if-eqz v7, :cond_2

    .line 111
    .line 112
    move-object v7, v6

    .line 113
    goto :goto_2

    .line 114
    :cond_2
    invoke-interface {v4, v0}, Lckx;->e(I)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object v7

    .line 118
    :goto_2
    if-eqz v7, :cond_c

    .line 119
    .line 120
    invoke-virtual {v1, v7}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v7

    .line 124
    check-cast v7, Ljava/util/ArrayList;

    .line 125
    .line 126
    if-eqz v7, :cond_c

    .line 127
    .line 128
    const/4 v8, 0x0

    .line 129
    invoke-interface {v4, v8}, Lckx;->c(I)J

    .line 130
    .line 131
    .line 132
    move-result-wide v9

    .line 133
    long-to-int v10, v9

    .line 134
    invoke-interface {v4, v2}, Lckx;->l(I)Z

    .line 135
    .line 136
    .line 137
    move-result v9

    .line 138
    if-eqz v9, :cond_3

    .line 139
    .line 140
    move-object v9, v6

    .line 141
    goto :goto_3

    .line 142
    :cond_3
    invoke-interface {v4, v2}, Lckx;->c(I)J

    .line 143
    .line 144
    .line 145
    move-result-wide v11

    .line 146
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 147
    .line 148
    .line 149
    move-result-object v9

    .line 150
    :goto_3
    invoke-virtual {v3}, Lguk;->i()Lgui;

    .line 151
    .line 152
    .line 153
    move-result-object v11

    .line 154
    invoke-virtual {v11, v9}, Lgui;->d(Ljava/lang/Long;)Lj$/time/Instant;

    .line 155
    .line 156
    .line 157
    move-result-object v11

    .line 158
    if-eqz v11, :cond_b

    .line 159
    .line 160
    const/4 v9, 0x2

    .line 161
    invoke-interface {v4, v9}, Lckx;->l(I)Z

    .line 162
    .line 163
    .line 164
    move-result v12

    .line 165
    if-eqz v12, :cond_4

    .line 166
    .line 167
    move-object v9, v6

    .line 168
    goto :goto_4

    .line 169
    :cond_4
    invoke-interface {v4, v9}, Lckx;->e(I)Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object v9

    .line 173
    :goto_4
    invoke-virtual {v3}, Lguk;->i()Lgui;

    .line 174
    .line 175
    .line 176
    move-result-object v12

    .line 177
    invoke-virtual {v12, v9}, Lgui;->c(Ljava/lang/String;)Lj$/nio/file/Path;

    .line 178
    .line 179
    .line 180
    move-result-object v12

    .line 181
    if-eqz v12, :cond_a

    .line 182
    .line 183
    const/4 v9, 0x3

    .line 184
    invoke-interface {v4, v9}, Lckx;->l(I)Z

    .line 185
    .line 186
    .line 187
    move-result v13

    .line 188
    if-eqz v13, :cond_5

    .line 189
    .line 190
    move-object v9, v6

    .line 191
    goto :goto_5

    .line 192
    :cond_5
    invoke-interface {v4, v9}, Lckx;->e(I)Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v9

    .line 196
    :goto_5
    invoke-virtual {v3}, Lguk;->i()Lgui;

    .line 197
    .line 198
    .line 199
    move-result-object v13

    .line 200
    invoke-virtual {v13, v9}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 201
    .line 202
    .line 203
    move-result-object v13

    .line 204
    if-eqz v13, :cond_9

    .line 205
    .line 206
    invoke-interface {v4, v5}, Lckx;->e(I)Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object v14

    .line 210
    const/4 v9, 0x5

    .line 211
    invoke-interface {v4, v9}, Lckx;->c(I)J

    .line 212
    .line 213
    .line 214
    move-result-wide v2

    .line 215
    long-to-int v15, v2

    .line 216
    const/4 v2, 0x6

    .line 217
    invoke-interface {v4, v2}, Lckx;->c(I)J

    .line 218
    .line 219
    .line 220
    move-result-wide v2

    .line 221
    long-to-int v2, v2

    .line 222
    const/4 v3, 0x7

    .line 223
    invoke-interface {v4, v3}, Lckx;->c(I)J

    .line 224
    .line 225
    .line 226
    move-result-wide v5

    .line 227
    long-to-int v3, v5

    .line 228
    if-eqz v3, :cond_6

    .line 229
    .line 230
    const/16 v17, 0x1

    .line 231
    .line 232
    goto :goto_6

    .line 233
    :cond_6
    move/from16 v17, v8

    .line 234
    .line 235
    :goto_6
    const/16 v3, 0x8

    .line 236
    .line 237
    invoke-interface {v4, v3}, Lckx;->l(I)Z

    .line 238
    .line 239
    .line 240
    move-result v5

    .line 241
    if-eqz v5, :cond_7

    .line 242
    .line 243
    const/16 v18, 0x0

    .line 244
    .line 245
    goto :goto_7

    .line 246
    :cond_7
    invoke-interface {v4, v3}, Lckx;->e(I)Ljava/lang/String;

    .line 247
    .line 248
    .line 249
    move-result-object v3

    .line 250
    move-object/from16 v18, v3

    .line 251
    .line 252
    :goto_7
    const/16 v3, 0x9

    .line 253
    .line 254
    invoke-interface {v4, v3}, Lckx;->l(I)Z

    .line 255
    .line 256
    .line 257
    move-result v5

    .line 258
    if-eqz v5, :cond_8

    .line 259
    .line 260
    const/4 v3, 0x0

    .line 261
    goto :goto_8

    .line 262
    :cond_8
    invoke-interface {v4, v3}, Lckx;->e(I)Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object v3

    .line 266
    :goto_8
    invoke-virtual/range {p0 .. p0}, Lguk;->i()Lgui;

    .line 267
    .line 268
    .line 269
    move-result-object v5

    .line 270
    invoke-virtual {v5, v3}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 271
    .line 272
    .line 273
    move-result-object v19

    .line 274
    new-instance v9, Lgvl;

    .line 275
    .line 276
    move/from16 v16, v2

    .line 277
    .line 278
    invoke-direct/range {v9 .. v19}, Lgvl;-><init>(ILj$/time/Instant;Lj$/nio/file/Path;Landroid/net/Uri;Ljava/lang/String;IIZLjava/lang/String;Landroid/net/Uri;)V

    .line 279
    .line 280
    .line 281
    invoke-virtual {v7, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 282
    .line 283
    .line 284
    goto :goto_9

    .line 285
    :cond_9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 286
    .line 287
    const-string v1, "Expected NON-NULL \'android.net.Uri\', but it was NULL."

    .line 288
    .line 289
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 290
    .line 291
    .line 292
    throw v0

    .line 293
    :cond_a
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 294
    .line 295
    const-string v1, "Expected NON-NULL \'java.nio.file.Path\', but it was NULL."

    .line 296
    .line 297
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    throw v0

    .line 301
    :cond_b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 302
    .line 303
    const-string v1, "Expected NON-NULL \'java.time.Instant\', but it was NULL."

    .line 304
    .line 305
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    throw v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 309
    :cond_c
    :goto_9
    const/4 v2, 0x1

    .line 310
    const/4 v5, 0x4

    .line 311
    const/4 v6, 0x0

    .line 312
    move-object/from16 v3, p0

    .line 313
    .line 314
    goto/16 :goto_1

    .line 315
    .line 316
    :cond_d
    invoke-interface {v4}, Lckx;->close()V

    .line 317
    .line 318
    .line 319
    :cond_e
    return-void

    .line 320
    :catchall_0
    move-exception v0

    .line 321
    invoke-interface {v4}, Lckx;->close()V

    .line 322
    .line 323
    .line 324
    throw v0
.end method
