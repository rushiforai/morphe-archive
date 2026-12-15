.class public final synthetic Ldan;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 14
    iput p3, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p2, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p3, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p2, p0, Ldan;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p2, "SELECT work_spec_id FROM dependency WHERE prerequisite_id=?"

    .line 7
    .line 8
    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[B)V
    .locals 0

    .line 15
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "SELECT long_value FROM Preference where `key`=?"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[C)V
    .locals 0

    .line 16
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "DELETE FROM SystemIdInfo where work_spec_id=?"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[F)V
    .locals 0

    .line 17
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "UPDATE workspec SET run_attempt_count=0 WHERE id=?"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[I)V
    .locals 0

    .line 18
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "DELETE FROM workspec WHERE id=?"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[S)V
    .locals 0

    .line 19
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "DELETE from WorkProgress where work_spec_id=?"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[Z)V
    .locals 0

    .line 20
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "SELECT id, state FROM workspec WHERE id IN (SELECT work_spec_id FROM workname WHERE name=?)"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[[B)V
    .locals 0

    .line 21
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "UPDATE workspec SET stop_reason = CASE WHEN state=1 THEN 1 ELSE -256 END, state=5 WHERE id=?"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[[C)V
    .locals 0

    .line 22
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "UPDATE workspec SET run_attempt_count=run_attempt_count+1 WHERE id=?"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[[I)V
    .locals 0

    .line 23
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "DELETE FROM worktag WHERE work_spec_id=?"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[[S)V
    .locals 0

    .line 24
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "SELECT state FROM workspec WHERE id=?"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;I[[Z)V
    .locals 0

    .line 25
    iput p2, p0, Ldan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "SELECT DISTINCT tag FROM worktag WHERE work_spec_id=?"

    iput-object p2, p0, Ldan;->a:Ljava/lang/Object;

    iput-object p1, p0, Ldan;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 36

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ldan;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    const-string v3, "_connection"

    .line 7
    .line 8
    const/4 v5, 0x1

    .line 9
    packed-switch v1, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    move-object/from16 v1, p1

    .line 13
    .line 14
    check-cast v1, Lbsg;

    .line 15
    .line 16
    sget-object v2, Lnzx;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lxhd;

    .line 23
    .line 24
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Lxhd;

    .line 29
    .line 30
    const/16 v2, 0x1d5

    .line 31
    .line 32
    const-string v3, "GuavaDataStoreManager.java"

    .line 33
    .line 34
    const-string v4, "com/google/android/libraries/inputmethod/datastore/GuavaDataStoreManager$Builder"

    .line 35
    .line 36
    const-string v5, "createNewEntry"

    .line 37
    .line 38
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    check-cast v1, Lxhd;

    .line 43
    .line 44
    const-string v2, "DataStore file corrupted at %s; resetting to default instance."

    .line 45
    .line 46
    iget-object v3, v0, Ldan;->b:Ljava/lang/Object;

    .line 47
    .line 48
    invoke-interface {v1, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v0, Lnzv;

    .line 54
    .line 55
    iget-object v0, v0, Lnzv;->b:Laayi;

    .line 56
    .line 57
    return-object v0

    .line 58
    :pswitch_0
    move-object/from16 v1, p1

    .line 59
    .line 60
    check-cast v1, Lclq;

    .line 61
    .line 62
    const-string v3, "SELECT * FROM emoji_kitchen_images WHERE (emoji_1 = ? AND emoji_2 = ?) OR (emoji_1 = ? AND emoji_2 = ?) ORDER BY popularity DESC, rowid ASC"

    .line 63
    .line 64
    invoke-virtual {v1, v3}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    iget-object v3, v0, Ldan;->a:Ljava/lang/Object;

    .line 69
    .line 70
    if-nez v3, :cond_0

    .line 71
    .line 72
    :try_start_0
    invoke-interface {v1, v5}, Lckx;->i(I)V

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_0
    move-object v7, v3

    .line 77
    check-cast v7, Ljava/lang/String;

    .line 78
    .line 79
    invoke-interface {v1, v5, v7}, Lckx;->j(ILjava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 80
    .line 81
    .line 82
    :goto_0
    iget-object v0, v0, Ldan;->b:Ljava/lang/Object;

    .line 83
    .line 84
    const/4 v7, 0x2

    .line 85
    if-nez v0, :cond_1

    .line 86
    .line 87
    :try_start_1
    invoke-interface {v1, v7}, Lckx;->i(I)V

    .line 88
    .line 89
    .line 90
    invoke-interface {v1, v2}, Lckx;->i(I)V

    .line 91
    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_1
    move-object v8, v0

    .line 95
    check-cast v8, Ljava/lang/String;

    .line 96
    .line 97
    invoke-interface {v1, v7, v8}, Lckx;->j(ILjava/lang/String;)V

    .line 98
    .line 99
    .line 100
    check-cast v0, Ljava/lang/String;

    .line 101
    .line 102
    invoke-interface {v1, v2, v0}, Lckx;->j(ILjava/lang/String;)V

    .line 103
    .line 104
    .line 105
    :goto_1
    const/4 v0, 0x4

    .line 106
    if-nez v3, :cond_2

    .line 107
    .line 108
    invoke-interface {v1, v0}, Lckx;->i(I)V

    .line 109
    .line 110
    .line 111
    goto :goto_2

    .line 112
    :cond_2
    check-cast v3, Ljava/lang/String;

    .line 113
    .line 114
    invoke-interface {v1, v0, v3}, Lckx;->j(ILjava/lang/String;)V

    .line 115
    .line 116
    .line 117
    :goto_2
    const-string v2, "emoji_1"

    .line 118
    .line 119
    invoke-static {v1, v2}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 120
    .line 121
    .line 122
    move-result v2

    .line 123
    const-string v3, "emoji_2"

    .line 124
    .line 125
    invoke-static {v1, v3}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 126
    .line 127
    .line 128
    move-result v3

    .line 129
    const-string v7, "url"

    .line 130
    .line 131
    invoke-static {v1, v7}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 132
    .line 133
    .line 134
    move-result v7

    .line 135
    const-string v8, "width"

    .line 136
    .line 137
    invoke-static {v1, v8}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 138
    .line 139
    .line 140
    move-result v8

    .line 141
    const-string v9, "height"

    .line 142
    .line 143
    invoke-static {v1, v9}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 144
    .line 145
    .line 146
    move-result v9

    .line 147
    const-string v10, "size"

    .line 148
    .line 149
    invoke-static {v1, v10}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 150
    .line 151
    .line 152
    move-result v10

    .line 153
    const-string v11, "is_home_feed"

    .line 154
    .line 155
    invoke-static {v1, v11}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 156
    .line 157
    .line 158
    move-result v11

    .line 159
    const-string v12, "is_primary_for_emoji_1"

    .line 160
    .line 161
    invoke-static {v1, v12}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 162
    .line 163
    .line 164
    move-result v12

    .line 165
    const-string v13, "is_primary_for_emoji_2"

    .line 166
    .line 167
    invoke-static {v1, v13}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 168
    .line 169
    .line 170
    move-result v13

    .line 171
    const-string v14, "is_curated"

    .line 172
    .line 173
    invoke-static {v1, v14}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 174
    .line 175
    .line 176
    move-result v14

    .line 177
    const-string v15, "popularity"

    .line 178
    .line 179
    invoke-static {v1, v15}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 180
    .line 181
    .line 182
    move-result v15

    .line 183
    const-string v4, "emotion_count"

    .line 184
    .line 185
    invoke-static {v1, v4}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 186
    .line 187
    .line 188
    move-result v4

    .line 189
    const-string v5, "animal_count"

    .line 190
    .line 191
    invoke-static {v1, v5}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 192
    .line 193
    .line 194
    move-result v5

    .line 195
    const-string v6, "object_count"

    .line 196
    .line 197
    invoke-static {v1, v6}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 198
    .line 199
    .line 200
    move-result v6

    .line 201
    const-string v0, "visual_appeal"

    .line 202
    .line 203
    invoke-static {v1, v0}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 204
    .line 205
    .line 206
    move-result v0

    .line 207
    move/from16 p1, v0

    .line 208
    .line 209
    const-string v0, "inappropriate_score"

    .line 210
    .line 211
    invoke-static {v1, v0}, Lccz;->q(Lckx;Ljava/lang/String;)I

    .line 212
    .line 213
    .line 214
    move-result v0

    .line 215
    move/from16 v16, v0

    .line 216
    .line 217
    new-instance v0, Lwys;

    .line 218
    .line 219
    move/from16 v17, v6

    .line 220
    .line 221
    const/4 v6, 0x4

    .line 222
    invoke-direct {v0, v6}, Lwym;-><init>(I)V

    .line 223
    .line 224
    .line 225
    :goto_3
    invoke-interface {v1}, Lckx;->m()Z

    .line 226
    .line 227
    .line 228
    move-result v6

    .line 229
    if-eqz v6, :cond_a

    .line 230
    .line 231
    invoke-interface {v1, v2}, Lckx;->l(I)Z

    .line 232
    .line 233
    .line 234
    move-result v6

    .line 235
    if-eqz v6, :cond_3

    .line 236
    .line 237
    const/16 v19, 0x0

    .line 238
    .line 239
    goto :goto_4

    .line 240
    :cond_3
    invoke-interface {v1, v2}, Lckx;->e(I)Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v6

    .line 244
    move-object/from16 v19, v6

    .line 245
    .line 246
    :goto_4
    invoke-interface {v1, v3}, Lckx;->l(I)Z

    .line 247
    .line 248
    .line 249
    move-result v6

    .line 250
    if-eqz v6, :cond_4

    .line 251
    .line 252
    const/16 v20, 0x0

    .line 253
    .line 254
    goto :goto_5

    .line 255
    :cond_4
    invoke-interface {v1, v3}, Lckx;->e(I)Ljava/lang/String;

    .line 256
    .line 257
    .line 258
    move-result-object v6

    .line 259
    move-object/from16 v20, v6

    .line 260
    .line 261
    :goto_5
    invoke-interface {v1, v7}, Lckx;->l(I)Z

    .line 262
    .line 263
    .line 264
    move-result v6

    .line 265
    if-eqz v6, :cond_5

    .line 266
    .line 267
    const/16 v21, 0x0

    .line 268
    .line 269
    goto :goto_6

    .line 270
    :cond_5
    invoke-interface {v1, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object v6

    .line 274
    move-object/from16 v21, v6

    .line 275
    .line 276
    :goto_6
    move/from16 p0, v2

    .line 277
    .line 278
    move v6, v3

    .line 279
    invoke-interface {v1, v8}, Lckx;->c(I)J

    .line 280
    .line 281
    .line 282
    move-result-wide v2

    .line 283
    long-to-int v2, v2

    .line 284
    move/from16 v22, v2

    .line 285
    .line 286
    invoke-interface {v1, v9}, Lckx;->c(I)J

    .line 287
    .line 288
    .line 289
    move-result-wide v2

    .line 290
    long-to-int v2, v2

    .line 291
    move/from16 v23, v2

    .line 292
    .line 293
    invoke-interface {v1, v10}, Lckx;->c(I)J

    .line 294
    .line 295
    .line 296
    move-result-wide v2

    .line 297
    long-to-int v2, v2

    .line 298
    move/from16 v24, v2

    .line 299
    .line 300
    invoke-interface {v1, v11}, Lckx;->c(I)J

    .line 301
    .line 302
    .line 303
    move-result-wide v2

    .line 304
    long-to-int v2, v2

    .line 305
    if-eqz v2, :cond_6

    .line 306
    .line 307
    const/16 v25, 0x1

    .line 308
    .line 309
    goto :goto_7

    .line 310
    :cond_6
    const/16 v25, 0x0

    .line 311
    .line 312
    :goto_7
    invoke-interface {v1, v12}, Lckx;->c(I)J

    .line 313
    .line 314
    .line 315
    move-result-wide v2

    .line 316
    long-to-int v2, v2

    .line 317
    if-eqz v2, :cond_7

    .line 318
    .line 319
    const/16 v26, 0x1

    .line 320
    .line 321
    goto :goto_8

    .line 322
    :cond_7
    const/16 v26, 0x0

    .line 323
    .line 324
    :goto_8
    invoke-interface {v1, v13}, Lckx;->c(I)J

    .line 325
    .line 326
    .line 327
    move-result-wide v2

    .line 328
    long-to-int v2, v2

    .line 329
    if-eqz v2, :cond_8

    .line 330
    .line 331
    const/16 v27, 0x1

    .line 332
    .line 333
    goto :goto_9

    .line 334
    :cond_8
    const/16 v27, 0x0

    .line 335
    .line 336
    :goto_9
    invoke-interface {v1, v14}, Lckx;->c(I)J

    .line 337
    .line 338
    .line 339
    move-result-wide v2

    .line 340
    long-to-int v2, v2

    .line 341
    if-eqz v2, :cond_9

    .line 342
    .line 343
    const/16 v28, 0x1

    .line 344
    .line 345
    goto :goto_a

    .line 346
    :cond_9
    const/16 v28, 0x0

    .line 347
    .line 348
    :goto_a
    invoke-interface {v1, v15}, Lckx;->a(I)D

    .line 349
    .line 350
    .line 351
    move-result-wide v2

    .line 352
    double-to-float v2, v2

    .line 353
    move/from16 v29, v2

    .line 354
    .line 355
    invoke-interface {v1, v4}, Lckx;->c(I)J

    .line 356
    .line 357
    .line 358
    move-result-wide v2

    .line 359
    long-to-int v2, v2

    .line 360
    move/from16 v30, v2

    .line 361
    .line 362
    invoke-interface {v1, v5}, Lckx;->c(I)J

    .line 363
    .line 364
    .line 365
    move-result-wide v2

    .line 366
    long-to-int v2, v2

    .line 367
    move/from16 v35, v5

    .line 368
    .line 369
    move/from16 v3, v17

    .line 370
    .line 371
    move/from16 v17, v4

    .line 372
    .line 373
    invoke-interface {v1, v3}, Lckx;->c(I)J

    .line 374
    .line 375
    .line 376
    move-result-wide v4

    .line 377
    long-to-int v4, v4

    .line 378
    move/from16 v5, p1

    .line 379
    .line 380
    move/from16 v31, v2

    .line 381
    .line 382
    move/from16 p1, v3

    .line 383
    .line 384
    invoke-interface {v1, v5}, Lckx;->a(I)D

    .line 385
    .line 386
    .line 387
    move-result-wide v2

    .line 388
    double-to-float v2, v2

    .line 389
    move/from16 v32, v4

    .line 390
    .line 391
    move/from16 v3, v16

    .line 392
    .line 393
    move/from16 v16, v5

    .line 394
    .line 395
    invoke-interface {v1, v3}, Lckx;->a(I)D

    .line 396
    .line 397
    .line 398
    move-result-wide v4

    .line 399
    double-to-float v4, v4

    .line 400
    new-instance v18, Lnur;

    .line 401
    .line 402
    move/from16 v33, v2

    .line 403
    .line 404
    move/from16 v34, v4

    .line 405
    .line 406
    invoke-direct/range {v18 .. v34}, Lnur;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIIZZZZFIIIFF)V

    .line 407
    .line 408
    .line 409
    move-object/from16 v2, v18

    .line 410
    .line 411
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 412
    .line 413
    .line 414
    move/from16 v2, p0

    .line 415
    .line 416
    move/from16 v4, v17

    .line 417
    .line 418
    move/from16 v5, v35

    .line 419
    .line 420
    move/from16 v17, p1

    .line 421
    .line 422
    move/from16 p1, v16

    .line 423
    .line 424
    move/from16 v16, v3

    .line 425
    .line 426
    move v3, v6

    .line 427
    goto/16 :goto_3

    .line 428
    .line 429
    :cond_a
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 430
    .line 431
    .line 432
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 433
    invoke-interface {v1}, Lckx;->close()V

    .line 434
    .line 435
    .line 436
    return-object v0

    .line 437
    :catchall_0
    move-exception v0

    .line 438
    invoke-interface {v1}, Lckx;->close()V

    .line 439
    .line 440
    .line 441
    throw v0

    .line 442
    :pswitch_1
    move-object/from16 v1, p1

    .line 443
    .line 444
    check-cast v1, Lqgi;

    .line 445
    .line 446
    if-nez v1, :cond_b

    .line 447
    .line 448
    const-string v1, "it"

    .line 449
    .line 450
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    :cond_b
    iget-object v1, v0, Ldan;->b:Ljava/lang/Object;

    .line 454
    .line 455
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 456
    .line 457
    new-instance v3, Liyx;

    .line 458
    .line 459
    new-instance v7, Liza;

    .line 460
    .line 461
    const/4 v4, 0x0

    .line 462
    invoke-direct {v7, v1, v4}, Liza;-><init>(Ljava/lang/Object;I)V

    .line 463
    .line 464
    .line 465
    new-instance v8, Lexv;

    .line 466
    .line 467
    invoke-direct {v8, v2}, Lexv;-><init>(I)V

    .line 468
    .line 469
    .line 470
    check-cast v0, Lizc;

    .line 471
    .line 472
    iget-object v5, v0, Lizc;->j:Loki;

    .line 473
    .line 474
    iget-object v4, v0, Lizc;->b:Landroid/content/Context;

    .line 475
    .line 476
    move-object v6, v1

    .line 477
    check-cast v6, Lqgi;

    .line 478
    .line 479
    invoke-direct/range {v3 .. v8}, Liyx;-><init>(Landroid/content/Context;Loki;Lqgi;Lacxh;Lacxs;)V

    .line 480
    .line 481
    .line 482
    move-object v0, v3

    .line 483
    return-object v0

    .line 484
    :pswitch_2
    move-object/from16 v1, p1

    .line 485
    .line 486
    check-cast v1, Lclq;

    .line 487
    .line 488
    if-nez v1, :cond_c

    .line 489
    .line 490
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 491
    .line 492
    .line 493
    :cond_c
    iget-object v2, v0, Ldan;->a:Ljava/lang/Object;

    .line 494
    .line 495
    iget-object v0, v0, Ldan;->b:Ljava/lang/Object;

    .line 496
    .line 497
    check-cast v0, Ldbv;

    .line 498
    .line 499
    iget-object v0, v0, Ldbv;->b:Lchl;

    .line 500
    .line 501
    invoke-virtual {v0, v1, v2}, Lchl;->d(Lclq;Ljava/lang/Object;)V

    .line 502
    .line 503
    .line 504
    sget-object v0, Lactx;->a:Lactx;

    .line 505
    .line 506
    return-object v0

    .line 507
    :pswitch_3
    move-object/from16 v1, p1

    .line 508
    .line 509
    check-cast v1, Lclq;

    .line 510
    .line 511
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 512
    .line 513
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 514
    .line 515
    check-cast v0, Ljava/lang/String;

    .line 516
    .line 517
    check-cast v2, Ljava/lang/String;

    .line 518
    .line 519
    invoke-static {v0, v2, v1}, Lgna;->F(Ljava/lang/String;Ljava/lang/String;Lclq;)Ljava/util/List;

    .line 520
    .line 521
    .line 522
    move-result-object v0

    .line 523
    return-object v0

    .line 524
    :pswitch_4
    move-object/from16 v1, p1

    .line 525
    .line 526
    check-cast v1, Lclq;

    .line 527
    .line 528
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 529
    .line 530
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 531
    .line 532
    check-cast v0, Ljava/lang/String;

    .line 533
    .line 534
    check-cast v2, Ljava/lang/String;

    .line 535
    .line 536
    invoke-static {v0, v2, v1}, Lgna;->G(Ljava/lang/String;Ljava/lang/String;Lclq;)Lactx;

    .line 537
    .line 538
    .line 539
    move-result-object v0

    .line 540
    return-object v0

    .line 541
    :pswitch_5
    move-object/from16 v1, p1

    .line 542
    .line 543
    check-cast v1, Lclq;

    .line 544
    .line 545
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 546
    .line 547
    if-nez v1, :cond_d

    .line 548
    .line 549
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 550
    .line 551
    .line 552
    :cond_d
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 553
    .line 554
    check-cast v0, Ljava/lang/String;

    .line 555
    .line 556
    invoke-virtual {v1, v0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 557
    .line 558
    .line 559
    move-result-object v1

    .line 560
    :try_start_2
    check-cast v2, Ljava/lang/String;

    .line 561
    .line 562
    const/4 v0, 0x1

    .line 563
    invoke-interface {v1, v0, v2}, Lckx;->j(ILjava/lang/String;)V

    .line 564
    .line 565
    .line 566
    invoke-interface {v1}, Lckx;->m()Z

    .line 567
    .line 568
    .line 569
    move-result v0

    .line 570
    if-eqz v0, :cond_f

    .line 571
    .line 572
    const/4 v4, 0x0

    .line 573
    invoke-interface {v1, v4}, Lckx;->l(I)Z

    .line 574
    .line 575
    .line 576
    move-result v0

    .line 577
    if-eqz v0, :cond_e

    .line 578
    .line 579
    const/4 v0, 0x0

    .line 580
    goto :goto_b

    .line 581
    :cond_e
    invoke-interface {v1, v4}, Lckx;->c(I)J

    .line 582
    .line 583
    .line 584
    move-result-wide v2

    .line 585
    long-to-int v0, v2

    .line 586
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 587
    .line 588
    .line 589
    move-result-object v0

    .line 590
    :goto_b
    if-eqz v0, :cond_f

    .line 591
    .line 592
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 593
    .line 594
    .line 595
    move-result v0

    .line 596
    invoke-static {v0}, Lbou;->H(I)Lcwi;

    .line 597
    .line 598
    .line 599
    move-result-object v4
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 600
    goto :goto_c

    .line 601
    :cond_f
    const/4 v4, 0x0

    .line 602
    :goto_c
    invoke-interface {v1}, Lckx;->close()V

    .line 603
    .line 604
    .line 605
    goto/16 :goto_f

    .line 606
    .line 607
    :catchall_1
    move-exception v0

    .line 608
    invoke-interface {v1}, Lckx;->close()V

    .line 609
    .line 610
    .line 611
    throw v0

    .line 612
    :pswitch_6
    move-object/from16 v1, p1

    .line 613
    .line 614
    check-cast v1, Lclq;

    .line 615
    .line 616
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 617
    .line 618
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 619
    .line 620
    check-cast v0, Ljava/lang/String;

    .line 621
    .line 622
    check-cast v2, Ljava/lang/String;

    .line 623
    .line 624
    invoke-static {v0, v2, v1}, Lgna;->H(Ljava/lang/String;Ljava/lang/String;Lclq;)I

    .line 625
    .line 626
    .line 627
    move-result v0

    .line 628
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 629
    .line 630
    .line 631
    move-result-object v0

    .line 632
    return-object v0

    .line 633
    :pswitch_7
    move-object/from16 v1, p1

    .line 634
    .line 635
    check-cast v1, Lclq;

    .line 636
    .line 637
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 638
    .line 639
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 640
    .line 641
    check-cast v0, Ljava/lang/String;

    .line 642
    .line 643
    check-cast v2, Ljava/lang/String;

    .line 644
    .line 645
    invoke-static {v0, v2, v1}, Lgna;->H(Ljava/lang/String;Ljava/lang/String;Lclq;)I

    .line 646
    .line 647
    .line 648
    move-result v0

    .line 649
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 650
    .line 651
    .line 652
    move-result-object v0

    .line 653
    return-object v0

    .line 654
    :pswitch_8
    move-object/from16 v1, p1

    .line 655
    .line 656
    check-cast v1, Lclq;

    .line 657
    .line 658
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 659
    .line 660
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 661
    .line 662
    check-cast v0, Ljava/lang/String;

    .line 663
    .line 664
    check-cast v2, Ljava/lang/String;

    .line 665
    .line 666
    invoke-static {v0, v2, v1}, Lgna;->H(Ljava/lang/String;Ljava/lang/String;Lclq;)I

    .line 667
    .line 668
    .line 669
    move-result v0

    .line 670
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 671
    .line 672
    .line 673
    move-result-object v0

    .line 674
    return-object v0

    .line 675
    :pswitch_9
    move-object/from16 v1, p1

    .line 676
    .line 677
    check-cast v1, Lclq;

    .line 678
    .line 679
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 680
    .line 681
    if-nez v1, :cond_10

    .line 682
    .line 683
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 684
    .line 685
    .line 686
    :cond_10
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 687
    .line 688
    check-cast v0, Ljava/lang/String;

    .line 689
    .line 690
    invoke-virtual {v1, v0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 691
    .line 692
    .line 693
    move-result-object v1

    .line 694
    :try_start_3
    check-cast v2, Ljava/lang/String;

    .line 695
    .line 696
    const/4 v0, 0x1

    .line 697
    invoke-interface {v1, v0, v2}, Lckx;->j(ILjava/lang/String;)V

    .line 698
    .line 699
    .line 700
    new-instance v0, Ljava/util/ArrayList;

    .line 701
    .line 702
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 703
    .line 704
    .line 705
    :goto_d
    invoke-interface {v1}, Lckx;->m()Z

    .line 706
    .line 707
    .line 708
    move-result v2

    .line 709
    if-eqz v2, :cond_11

    .line 710
    .line 711
    const/4 v4, 0x0

    .line 712
    invoke-interface {v1, v4}, Lckx;->e(I)Ljava/lang/String;

    .line 713
    .line 714
    .line 715
    move-result-object v2

    .line 716
    const/4 v3, 0x1

    .line 717
    invoke-interface {v1, v3}, Lckx;->c(I)J

    .line 718
    .line 719
    .line 720
    move-result-wide v4

    .line 721
    long-to-int v3, v4

    .line 722
    invoke-static {v3}, Lbou;->H(I)Lcwi;

    .line 723
    .line 724
    .line 725
    move-result-object v3

    .line 726
    new-instance v4, Ldbf;

    .line 727
    .line 728
    invoke-direct {v4, v2, v3}, Ldbf;-><init>(Ljava/lang/String;Lcwi;)V

    .line 729
    .line 730
    .line 731
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 732
    .line 733
    .line 734
    goto :goto_d

    .line 735
    :cond_11
    invoke-interface {v1}, Lckx;->close()V

    .line 736
    .line 737
    .line 738
    return-object v0

    .line 739
    :catchall_2
    move-exception v0

    .line 740
    invoke-interface {v1}, Lckx;->close()V

    .line 741
    .line 742
    .line 743
    throw v0

    .line 744
    :pswitch_a
    move-object/from16 v1, p1

    .line 745
    .line 746
    check-cast v1, Lclq;

    .line 747
    .line 748
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 749
    .line 750
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 751
    .line 752
    check-cast v0, Ljava/lang/String;

    .line 753
    .line 754
    check-cast v2, Ljava/lang/String;

    .line 755
    .line 756
    invoke-static {v0, v2, v1}, Lgna;->G(Ljava/lang/String;Ljava/lang/String;Lclq;)Lactx;

    .line 757
    .line 758
    .line 759
    move-result-object v0

    .line 760
    return-object v0

    .line 761
    :pswitch_b
    move-object/from16 v1, p1

    .line 762
    .line 763
    check-cast v1, Lclq;

    .line 764
    .line 765
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 766
    .line 767
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 768
    .line 769
    check-cast v0, Ljava/lang/String;

    .line 770
    .line 771
    check-cast v2, Ljava/lang/String;

    .line 772
    .line 773
    invoke-static {v0, v2, v1}, Lgna;->G(Ljava/lang/String;Ljava/lang/String;Lclq;)Lactx;

    .line 774
    .line 775
    .line 776
    move-result-object v0

    .line 777
    return-object v0

    .line 778
    :pswitch_c
    move-object/from16 v1, p1

    .line 779
    .line 780
    check-cast v1, Lclq;

    .line 781
    .line 782
    if-nez v1, :cond_12

    .line 783
    .line 784
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 785
    .line 786
    .line 787
    :cond_12
    iget-object v2, v0, Ldan;->a:Ljava/lang/Object;

    .line 788
    .line 789
    iget-object v0, v0, Ldan;->b:Ljava/lang/Object;

    .line 790
    .line 791
    check-cast v0, Ldbc;

    .line 792
    .line 793
    iget-object v0, v0, Ldbc;->a:Lchl;

    .line 794
    .line 795
    invoke-virtual {v0, v1, v2}, Lchl;->d(Lclq;Ljava/lang/Object;)V

    .line 796
    .line 797
    .line 798
    sget-object v0, Lactx;->a:Lactx;

    .line 799
    .line 800
    return-object v0

    .line 801
    :pswitch_d
    move-object/from16 v1, p1

    .line 802
    .line 803
    check-cast v1, Lclq;

    .line 804
    .line 805
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 806
    .line 807
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 808
    .line 809
    check-cast v0, Ljava/lang/String;

    .line 810
    .line 811
    check-cast v2, Ljava/lang/String;

    .line 812
    .line 813
    invoke-static {v0, v2, v1}, Lgna;->G(Ljava/lang/String;Ljava/lang/String;Lclq;)Lactx;

    .line 814
    .line 815
    .line 816
    move-result-object v0

    .line 817
    return-object v0

    .line 818
    :pswitch_e
    move-object/from16 v1, p1

    .line 819
    .line 820
    check-cast v1, Lclq;

    .line 821
    .line 822
    if-nez v1, :cond_13

    .line 823
    .line 824
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 825
    .line 826
    .line 827
    :cond_13
    iget-object v2, v0, Ldan;->a:Ljava/lang/Object;

    .line 828
    .line 829
    iget-object v0, v0, Ldan;->b:Ljava/lang/Object;

    .line 830
    .line 831
    check-cast v0, Lday;

    .line 832
    .line 833
    iget-object v0, v0, Lday;->b:Lchl;

    .line 834
    .line 835
    invoke-virtual {v0, v1, v2}, Lchl;->d(Lclq;Ljava/lang/Object;)V

    .line 836
    .line 837
    .line 838
    sget-object v0, Lactx;->a:Lactx;

    .line 839
    .line 840
    goto :goto_10

    .line 841
    :pswitch_f
    move-object/from16 v1, p1

    .line 842
    .line 843
    check-cast v1, Lclq;

    .line 844
    .line 845
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 846
    .line 847
    if-nez v1, :cond_14

    .line 848
    .line 849
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 850
    .line 851
    .line 852
    :cond_14
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 853
    .line 854
    check-cast v0, Ljava/lang/String;

    .line 855
    .line 856
    invoke-virtual {v1, v0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 857
    .line 858
    .line 859
    move-result-object v1

    .line 860
    :try_start_4
    check-cast v2, Ljava/lang/String;

    .line 861
    .line 862
    const/4 v0, 0x1

    .line 863
    invoke-interface {v1, v0, v2}, Lckx;->j(ILjava/lang/String;)V

    .line 864
    .line 865
    .line 866
    invoke-interface {v1}, Lckx;->m()Z

    .line 867
    .line 868
    .line 869
    move-result v0

    .line 870
    if-eqz v0, :cond_15

    .line 871
    .line 872
    const/4 v4, 0x0

    .line 873
    invoke-interface {v1, v4}, Lckx;->l(I)Z

    .line 874
    .line 875
    .line 876
    move-result v0

    .line 877
    if-nez v0, :cond_15

    .line 878
    .line 879
    invoke-interface {v1, v4}, Lckx;->c(I)J

    .line 880
    .line 881
    .line 882
    move-result-wide v2

    .line 883
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 884
    .line 885
    .line 886
    move-result-object v4
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 887
    goto :goto_e

    .line 888
    :cond_15
    const/4 v4, 0x0

    .line 889
    :goto_e
    invoke-interface {v1}, Lckx;->close()V

    .line 890
    .line 891
    .line 892
    :goto_f
    move-object v0, v4

    .line 893
    goto :goto_10

    .line 894
    :catchall_3
    move-exception v0

    .line 895
    invoke-interface {v1}, Lckx;->close()V

    .line 896
    .line 897
    .line 898
    throw v0

    .line 899
    :pswitch_10
    move-object/from16 v1, p1

    .line 900
    .line 901
    check-cast v1, Lclq;

    .line 902
    .line 903
    if-nez v1, :cond_16

    .line 904
    .line 905
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 906
    .line 907
    .line 908
    :cond_16
    iget-object v2, v0, Ldan;->a:Ljava/lang/Object;

    .line 909
    .line 910
    iget-object v0, v0, Ldan;->b:Ljava/lang/Object;

    .line 911
    .line 912
    check-cast v0, Ldat;

    .line 913
    .line 914
    iget-object v0, v0, Ldat;->a:Lchl;

    .line 915
    .line 916
    invoke-virtual {v0, v1, v2}, Lchl;->d(Lclq;Ljava/lang/Object;)V

    .line 917
    .line 918
    .line 919
    sget-object v0, Lactx;->a:Lactx;

    .line 920
    .line 921
    goto :goto_10

    .line 922
    :pswitch_11
    move-object/from16 v1, p1

    .line 923
    .line 924
    check-cast v1, Lbou;

    .line 925
    .line 926
    iget-object v2, v0, Ldan;->a:Ljava/lang/Object;

    .line 927
    .line 928
    const/4 v3, 0x0

    .line 929
    invoke-interface {v2, v3}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 930
    .line 931
    .line 932
    iget-object v0, v0, Ldan;->b:Ljava/lang/Object;

    .line 933
    .line 934
    check-cast v0, Ladgg;

    .line 935
    .line 936
    invoke-virtual {v0, v1}, Ladgg;->j(Ljava/lang/Object;)Ljava/lang/Object;

    .line 937
    .line 938
    .line 939
    sget-object v0, Lactx;->a:Lactx;

    .line 940
    .line 941
    goto :goto_10

    .line 942
    :pswitch_12
    move-object/from16 v1, p1

    .line 943
    .line 944
    check-cast v1, Lclq;

    .line 945
    .line 946
    iget-object v2, v0, Ldan;->b:Ljava/lang/Object;

    .line 947
    .line 948
    iget-object v0, v0, Ldan;->a:Ljava/lang/Object;

    .line 949
    .line 950
    check-cast v0, Ljava/lang/String;

    .line 951
    .line 952
    check-cast v2, Ljava/lang/String;

    .line 953
    .line 954
    invoke-static {v0, v2, v1}, Lgna;->F(Ljava/lang/String;Ljava/lang/String;Lclq;)Ljava/util/List;

    .line 955
    .line 956
    .line 957
    move-result-object v0

    .line 958
    :goto_10
    return-object v0

    .line 959
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
