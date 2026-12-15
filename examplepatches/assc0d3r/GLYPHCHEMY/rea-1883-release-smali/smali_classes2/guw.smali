.class public final Lguw;
.super Lgug;
.source "PG"


# instance fields
.field public final a:Lcig;

.field public final b:Lchl;

.field public final c:Lchl;

.field public final d:Lchm;

.field public final e:Lchm;

.field private f:Lgui;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 55
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Lcig;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lgug;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lguw;->a:Lcig;

    .line 5
    .line 6
    new-instance p1, Lgux;

    .line 7
    .line 8
    invoke-direct {p1, p0}, Lgux;-><init>(Lguw;)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lguw;->b:Lchl;

    .line 12
    .line 13
    new-instance p1, Lguy;

    .line 14
    .line 15
    invoke-direct {p1, p0}, Lguy;-><init>(Lguw;)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lguw;->c:Lchl;

    .line 19
    .line 20
    new-instance p1, Lchm;

    .line 21
    .line 22
    new-instance v0, Lguz;

    .line 23
    .line 24
    invoke-direct {v0, p0}, Lguz;-><init>(Lguw;)V

    .line 25
    .line 26
    .line 27
    new-instance v1, Lgva;

    .line 28
    .line 29
    invoke-direct {v1, p0}, Lgva;-><init>(Lguw;)V

    .line 30
    .line 31
    .line 32
    invoke-direct {p1, v0, v1}, Lchm;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    iput-object p1, p0, Lguw;->d:Lchm;

    .line 36
    .line 37
    new-instance p1, Lchm;

    .line 38
    .line 39
    new-instance v0, Lgvb;

    .line 40
    .line 41
    invoke-direct {v0, p0}, Lgvb;-><init>(Lguw;)V

    .line 42
    .line 43
    .line 44
    new-instance v1, Lgvc;

    .line 45
    .line 46
    invoke-direct {v1, p0}, Lgvc;-><init>(Lguw;)V

    .line 47
    .line 48
    .line 49
    invoke-direct {p1, v0, v1}, Lchm;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    iput-object p1, p0, Lguw;->e:Lchm;

    .line 53
    .line 54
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
    const-string v1, "DELETE FROM external_image_metadata WHERE uri in ("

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
    new-instance v1, Lwv;

    .line 28
    .line 29
    const/4 v2, 0x5

    .line 30
    invoke-direct {v1, p0, v0, p1, v2}, Lwv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Lguw;->a:Lcig;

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
    const/16 v1, 0x11

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lewh;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lguw;->a:Lcig;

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
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lewh;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lguw;->a:Lcig;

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
    iget-object v0, p0, Lguw;->f:Lgui;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lguw;->a:Lcig;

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
    iput-object v0, p0, Lguw;->f:Lgui;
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
    .locals 19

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
    const/4 v5, 0x0

    .line 22
    if-le v3, v4, :cond_0

    .line 23
    .line 24
    new-instance v2, Ldnh;

    .line 25
    .line 26
    const/16 v3, 0xb

    .line 27
    .line 28
    move-object/from16 v4, p0

    .line 29
    .line 30
    invoke-direct {v2, v4, v0, v3, v5}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 31
    .line 32
    .line 33
    invoke-static {v1, v2}, Lbow;->h(Ljava/util/HashMap;Lacxs;)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :cond_0
    move-object/from16 v4, p0

    .line 38
    .line 39
    new-instance v3, Ljava/lang/StringBuilder;

    .line 40
    .line 41
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 42
    .line 43
    .line 44
    const-string v6, "SELECT `id`,`createdAt`,`path`,`contentUri`,`mimeType`,`width`,`height`,`backup`,`parentCustomSticker`,`parentExternalImage` FROM `image_files` WHERE `parentExternalImage` IN ("

    .line 45
    .line 46
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-interface {v2}, Ljava/util/Set;->size()I

    .line 50
    .line 51
    .line 52
    move-result v6

    .line 53
    invoke-static {v3, v6}, Lbow;->g(Ljava/lang/StringBuilder;I)V

    .line 54
    .line 55
    .line 56
    const/16 v6, 0x29

    .line 57
    .line 58
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    invoke-virtual {v0, v3}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    const/4 v2, 0x1

    .line 74
    move v6, v2

    .line 75
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 76
    .line 77
    .line 78
    move-result v7

    .line 79
    if-eqz v7, :cond_1

    .line 80
    .line 81
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v7

    .line 85
    check-cast v7, Ljava/lang/String;

    .line 86
    .line 87
    invoke-interface {v3, v6, v7}, Lckx;->j(ILjava/lang/String;)V

    .line 88
    .line 89
    .line 90
    add-int/2addr v6, v2

    .line 91
    goto :goto_0

    .line 92
    :cond_1
    :try_start_0
    const-string v0, "parentExternalImage"

    .line 93
    .line 94
    invoke-static {v3, v0}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    const/4 v6, -0x1

    .line 99
    if-eq v0, v6, :cond_d

    .line 100
    .line 101
    :goto_1
    invoke-interface {v3}, Lckx;->m()Z

    .line 102
    .line 103
    .line 104
    move-result v6

    .line 105
    if-eqz v6, :cond_d

    .line 106
    .line 107
    invoke-interface {v3, v0}, Lckx;->l(I)Z

    .line 108
    .line 109
    .line 110
    move-result v6

    .line 111
    if-eqz v6, :cond_2

    .line 112
    .line 113
    move-object v6, v5

    .line 114
    goto :goto_2

    .line 115
    :cond_2
    invoke-interface {v3, v0}, Lckx;->e(I)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v6

    .line 119
    :goto_2
    if-eqz v6, :cond_c

    .line 120
    .line 121
    invoke-virtual {v1, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v6

    .line 125
    check-cast v6, Ljava/util/ArrayList;

    .line 126
    .line 127
    if-eqz v6, :cond_c

    .line 128
    .line 129
    const/4 v7, 0x0

    .line 130
    invoke-interface {v3, v7}, Lckx;->c(I)J

    .line 131
    .line 132
    .line 133
    move-result-wide v8

    .line 134
    long-to-int v9, v8

    .line 135
    invoke-interface {v3, v2}, Lckx;->l(I)Z

    .line 136
    .line 137
    .line 138
    move-result v8

    .line 139
    if-eqz v8, :cond_3

    .line 140
    .line 141
    move-object v8, v5

    .line 142
    goto :goto_3

    .line 143
    :cond_3
    invoke-interface {v3, v2}, Lckx;->c(I)J

    .line 144
    .line 145
    .line 146
    move-result-wide v10

    .line 147
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 148
    .line 149
    .line 150
    move-result-object v8

    .line 151
    :goto_3
    invoke-virtual {v4}, Lguw;->i()Lgui;

    .line 152
    .line 153
    .line 154
    move-result-object v10

    .line 155
    invoke-virtual {v10, v8}, Lgui;->d(Ljava/lang/Long;)Lj$/time/Instant;

    .line 156
    .line 157
    .line 158
    move-result-object v10

    .line 159
    if-eqz v10, :cond_b

    .line 160
    .line 161
    const/4 v8, 0x2

    .line 162
    invoke-interface {v3, v8}, Lckx;->l(I)Z

    .line 163
    .line 164
    .line 165
    move-result v11

    .line 166
    if-eqz v11, :cond_4

    .line 167
    .line 168
    move-object v8, v5

    .line 169
    goto :goto_4

    .line 170
    :cond_4
    invoke-interface {v3, v8}, Lckx;->e(I)Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v8

    .line 174
    :goto_4
    invoke-virtual {v4}, Lguw;->i()Lgui;

    .line 175
    .line 176
    .line 177
    move-result-object v11

    .line 178
    invoke-virtual {v11, v8}, Lgui;->c(Ljava/lang/String;)Lj$/nio/file/Path;

    .line 179
    .line 180
    .line 181
    move-result-object v11

    .line 182
    if-eqz v11, :cond_a

    .line 183
    .line 184
    const/4 v8, 0x3

    .line 185
    invoke-interface {v3, v8}, Lckx;->l(I)Z

    .line 186
    .line 187
    .line 188
    move-result v12

    .line 189
    if-eqz v12, :cond_5

    .line 190
    .line 191
    move-object v8, v5

    .line 192
    goto :goto_5

    .line 193
    :cond_5
    invoke-interface {v3, v8}, Lckx;->e(I)Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object v8

    .line 197
    :goto_5
    invoke-virtual {v4}, Lguw;->i()Lgui;

    .line 198
    .line 199
    .line 200
    move-result-object v12

    .line 201
    invoke-virtual {v12, v8}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 202
    .line 203
    .line 204
    move-result-object v12

    .line 205
    if-eqz v12, :cond_9

    .line 206
    .line 207
    const/4 v8, 0x4

    .line 208
    invoke-interface {v3, v8}, Lckx;->e(I)Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object v13

    .line 212
    const/4 v8, 0x5

    .line 213
    invoke-interface {v3, v8}, Lckx;->c(I)J

    .line 214
    .line 215
    .line 216
    move-result-wide v14

    .line 217
    long-to-int v14, v14

    .line 218
    const/4 v8, 0x6

    .line 219
    invoke-interface {v3, v8}, Lckx;->c(I)J

    .line 220
    .line 221
    .line 222
    move-result-wide v7

    .line 223
    long-to-int v15, v7

    .line 224
    const/4 v7, 0x7

    .line 225
    invoke-interface {v3, v7}, Lckx;->c(I)J

    .line 226
    .line 227
    .line 228
    move-result-wide v7

    .line 229
    long-to-int v7, v7

    .line 230
    if-eqz v7, :cond_6

    .line 231
    .line 232
    move/from16 v16, v2

    .line 233
    .line 234
    goto :goto_6

    .line 235
    :cond_6
    const/16 v16, 0x0

    .line 236
    .line 237
    :goto_6
    const/16 v7, 0x8

    .line 238
    .line 239
    invoke-interface {v3, v7}, Lckx;->l(I)Z

    .line 240
    .line 241
    .line 242
    move-result v8

    .line 243
    if-eqz v8, :cond_7

    .line 244
    .line 245
    move-object/from16 v17, v5

    .line 246
    .line 247
    goto :goto_7

    .line 248
    :cond_7
    invoke-interface {v3, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 249
    .line 250
    .line 251
    move-result-object v7

    .line 252
    move-object/from16 v17, v7

    .line 253
    .line 254
    :goto_7
    const/16 v7, 0x9

    .line 255
    .line 256
    invoke-interface {v3, v7}, Lckx;->l(I)Z

    .line 257
    .line 258
    .line 259
    move-result v8

    .line 260
    if-eqz v8, :cond_8

    .line 261
    .line 262
    move-object v7, v5

    .line 263
    goto :goto_8

    .line 264
    :cond_8
    invoke-interface {v3, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object v7

    .line 268
    :goto_8
    invoke-virtual {v4}, Lguw;->i()Lgui;

    .line 269
    .line 270
    .line 271
    move-result-object v8

    .line 272
    invoke-virtual {v8, v7}, Lgui;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 273
    .line 274
    .line 275
    move-result-object v18

    .line 276
    new-instance v8, Lgvl;

    .line 277
    .line 278
    invoke-direct/range {v8 .. v18}, Lgvl;-><init>(ILj$/time/Instant;Lj$/nio/file/Path;Landroid/net/Uri;Ljava/lang/String;IIZLjava/lang/String;Landroid/net/Uri;)V

    .line 279
    .line 280
    .line 281
    invoke-virtual {v6, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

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
    goto/16 :goto_1

    .line 310
    .line 311
    :cond_d
    invoke-interface {v3}, Lckx;->close()V

    .line 312
    .line 313
    .line 314
    :cond_e
    return-void

    .line 315
    :catchall_0
    move-exception v0

    .line 316
    invoke-interface {v3}, Lckx;->close()V

    .line 317
    .line 318
    .line 319
    throw v0
.end method
