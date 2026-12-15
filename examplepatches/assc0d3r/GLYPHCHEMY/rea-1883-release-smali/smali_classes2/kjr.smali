.class public final synthetic Lkjr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lkjs;

.field public final synthetic b:Z

.field public final synthetic c:Llue;


# direct methods
.method public synthetic constructor <init>(Lkjs;ZLlue;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkjr;->a:Lkjs;

    .line 5
    .line 6
    iput-boolean p2, p0, Lkjr;->b:Z

    .line 7
    .line 8
    iput-object p3, p0, Lkjr;->c:Llue;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 13

    .line 1
    iget-boolean v0, p0, Lkjr;->b:Z

    .line 2
    .line 3
    if-eqz v0, :cond_b

    .line 4
    .line 5
    iget-object v0, p0, Lkjr;->c:Llue;

    .line 6
    .line 7
    iget-object p0, p0, Lkjr;->a:Lkjs;

    .line 8
    .line 9
    sget-object v1, Lkjs;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    check-cast v2, Lxhd;

    .line 16
    .line 17
    const/16 v3, 0x4d

    .line 18
    .line 19
    const-string v4, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/NebulaeConversationLcResultHandler"

    .line 20
    .line 21
    const-string v5, "handleResult"

    .line 22
    .line 23
    const-string v6, "NebulaeConversationLcResultHandler.java"

    .line 24
    .line 25
    invoke-interface {v2, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    check-cast v2, Lxhd;

    .line 30
    .line 31
    const-string v3, "[ConversationLc] handleResult: task finished successfully."

    .line 32
    .line 33
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iget-object v0, v0, Llue;->j:Landroid/net/Uri;

    .line 37
    .line 38
    const-string v2, "parseTfCheckpoint"

    .line 39
    .line 40
    const/4 v3, 0x0

    .line 41
    if-nez v0, :cond_0

    .line 42
    .line 43
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Lxhd;

    .line 48
    .line 49
    const/16 v1, 0xbe

    .line 50
    .line 51
    invoke-interface {v0, v4, v2, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Lxhd;

    .line 56
    .line 57
    const-string v1, "[ConversationLc] Output directory uri is null."

    .line 58
    .line 59
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    goto/16 :goto_0

    .line 63
    .line 64
    :cond_0
    iget-object v7, p0, Lkjs;->b:Landroid/content/Context;

    .line 65
    .line 66
    invoke-static {v7, v0}, Lnrp;->ah(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/File;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    new-instance v7, Ljava/io/File;

    .line 71
    .line 72
    const-string v8, "nebulae_conversation.ckpt"

    .line 73
    .line 74
    invoke-direct {v7, v0, v8}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-nez v0, :cond_1

    .line 82
    .line 83
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    check-cast v0, Lxhd;

    .line 88
    .line 89
    const/16 v1, 0xc4

    .line 90
    .line 91
    invoke-interface {v0, v4, v2, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    check-cast v0, Lxhd;

    .line 96
    .line 97
    const-string v1, "[ConversationLc] Checkpoint file not found."

    .line 98
    .line 99
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_1
    invoke-static {v7}, Lskp;->n(Ljava/io/File;)[B

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    if-nez v0, :cond_2

    .line 108
    .line 109
    sget-object v0, Lkjs;->a:Lxhg;

    .line 110
    .line 111
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    check-cast v0, Lxhd;

    .line 116
    .line 117
    const/16 v1, 0xcb

    .line 118
    .line 119
    invoke-interface {v0, v4, v2, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    check-cast v0, Lxhd;

    .line 124
    .line 125
    const-string v1, "[ConversationLc] Failed to read serialized bytes."

    .line 126
    .line 127
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    goto :goto_0

    .line 131
    :cond_2
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 132
    .line 133
    .line 134
    move-result-object v7

    .line 135
    sget-object v8, Lzpb;->a:Lzpb;

    .line 136
    .line 137
    invoke-static {v8, v0, v7}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    check-cast v0, Lzpb;

    .line 142
    .line 143
    if-nez v0, :cond_3

    .line 144
    .line 145
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Lxhd;

    .line 150
    .line 151
    const/16 v1, 0xd3

    .line 152
    .line 153
    invoke-interface {v0, v4, v2, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    check-cast v0, Lxhd;

    .line 158
    .line 159
    const-string v1, "[ConversationLc] Failed to parse serialized bytes."

    .line 160
    .line 161
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 162
    .line 163
    .line 164
    goto :goto_0

    .line 165
    :catch_0
    move-exception v0

    .line 166
    sget-object v1, Lkjs;->a:Lxhg;

    .line 167
    .line 168
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 169
    .line 170
    .line 171
    move-result-object v1

    .line 172
    check-cast v1, Lxhd;

    .line 173
    .line 174
    const/16 v7, 0xd7

    .line 175
    .line 176
    invoke-interface {v1, v4, v2, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 177
    .line 178
    .line 179
    move-result-object v1

    .line 180
    check-cast v1, Lxhd;

    .line 181
    .line 182
    const-string v2, "[ConversationLc] Failed to parse serialized bytes: %s"

    .line 183
    .line 184
    invoke-virtual {v0}, Laaya;->getMessage()Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    :goto_0
    move-object v0, v3

    .line 192
    :cond_3
    if-nez v0, :cond_4

    .line 193
    .line 194
    sget-object p0, Lkjs;->a:Lxhg;

    .line 195
    .line 196
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    check-cast p0, Lxhd;

    .line 201
    .line 202
    const/16 v0, 0x51

    .line 203
    .line 204
    invoke-interface {p0, v4, v5, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    check-cast p0, Lxhd;

    .line 209
    .line 210
    const-string v0, "[ConversationLc] Failed to parse checkpoint."

    .line 211
    .line 212
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    sget-object p0, Lcom/google/android/gms/common/api/Status;->c:Lcom/google/android/gms/common/api/Status;

    .line 216
    .line 217
    return-object p0

    .line 218
    :cond_4
    sget-object v1, Lkjs;->a:Lxhg;

    .line 219
    .line 220
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object v2

    .line 224
    check-cast v2, Lxhd;

    .line 225
    .line 226
    const/16 v7, 0x54

    .line 227
    .line 228
    invoke-interface {v2, v4, v5, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 229
    .line 230
    .line 231
    move-result-object v2

    .line 232
    check-cast v2, Lxhd;

    .line 233
    .line 234
    const-string v7, "[ConversationLc] Checkpoint parsed successfully."

    .line 235
    .line 236
    invoke-interface {v2, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 237
    .line 238
    .line 239
    const-string v2, "conversation_ids"

    .line 240
    .line 241
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    iget-object v7, v0, Lzpb;->b:Laayf;

    .line 245
    .line 246
    invoke-interface {v7, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v7

    .line 250
    check-cast v7, Laejg;

    .line 251
    .line 252
    if-eqz v7, :cond_5

    .line 253
    .line 254
    move-object v3, v7

    .line 255
    :cond_5
    if-nez v3, :cond_6

    .line 256
    .line 257
    sget-object p0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 258
    .line 259
    return-object p0

    .line 260
    :cond_6
    invoke-static {v0, v2}, Lkvl;->E(Lzpb;Ljava/lang/String;)Ljava/util/List;

    .line 261
    .line 262
    .line 263
    move-result-object v8

    .line 264
    const-string v2, "user_profile"

    .line 265
    .line 266
    invoke-static {v0, v2}, Lkvl;->E(Lzpb;Ljava/lang/String;)Ljava/util/List;

    .line 267
    .line 268
    .line 269
    move-result-object v9

    .line 270
    const-string v2, "language_description"

    .line 271
    .line 272
    invoke-static {v0, v2}, Lkvl;->E(Lzpb;Ljava/lang/String;)Ljava/util/List;

    .line 273
    .line 274
    .line 275
    move-result-object v10

    .line 276
    const-string v2, "user_slangs"

    .line 277
    .line 278
    invoke-static {v0, v2}, Lkvl;->E(Lzpb;Ljava/lang/String;)Ljava/util/List;

    .line 279
    .line 280
    .line 281
    move-result-object v11

    .line 282
    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z

    .line 283
    .line 284
    .line 285
    move-result v0

    .line 286
    if-nez v0, :cond_7

    .line 287
    .line 288
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 289
    .line 290
    .line 291
    move-result v0

    .line 292
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 293
    .line 294
    .line 295
    move-result v2

    .line 296
    if-eq v0, v2, :cond_7

    .line 297
    .line 298
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 299
    .line 300
    const-string v0, "[ConversationLc] conversation_ids and user_profile have different sizes."

    .line 301
    .line 302
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    throw p0

    .line 306
    :cond_7
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    .line 307
    .line 308
    .line 309
    move-result v0

    .line 310
    if-nez v0, :cond_8

    .line 311
    .line 312
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 313
    .line 314
    .line 315
    move-result v0

    .line 316
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 317
    .line 318
    .line 319
    move-result v2

    .line 320
    if-eq v0, v2, :cond_8

    .line 321
    .line 322
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 323
    .line 324
    const-string v0, "[ConversationLc] conversation_ids and language_description have different sizes."

    .line 325
    .line 326
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 327
    .line 328
    .line 329
    throw p0

    .line 330
    :cond_8
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    .line 331
    .line 332
    .line 333
    move-result v0

    .line 334
    if-nez v0, :cond_9

    .line 335
    .line 336
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 337
    .line 338
    .line 339
    move-result v0

    .line 340
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 341
    .line 342
    .line 343
    move-result v2

    .line 344
    if-eq v0, v2, :cond_9

    .line 345
    .line 346
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 347
    .line 348
    const-string v0, "[ConversationLc] conversation_ids and user_slangs have different sizes."

    .line 349
    .line 350
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 351
    .line 352
    .line 353
    throw p0

    .line 354
    :cond_9
    iget-object p0, p0, Lkjs;->b:Landroid/content/Context;

    .line 355
    .line 356
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 357
    .line 358
    .line 359
    move-result-object p0

    .line 360
    const-class v0, Lsjz;

    .line 361
    .line 362
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 363
    .line 364
    .line 365
    move-result-object p0

    .line 366
    check-cast p0, Lsjz;

    .line 367
    .line 368
    if-eqz p0, :cond_a

    .line 369
    .line 370
    sget-object v0, Lsji;->t:Lsji;

    .line 371
    .line 372
    new-instance v7, Ljan;

    .line 373
    .line 374
    const/4 v12, 0x2

    .line 375
    invoke-direct/range {v7 .. v12}, Ljan;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 376
    .line 377
    .line 378
    const-class v2, Lsgx;

    .line 379
    .line 380
    invoke-interface {p0, v0, v2, v7}, Lsjz;->t(Lsji;Ljava/lang/Class;Lwqz;)V

    .line 381
    .line 382
    .line 383
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 384
    .line 385
    .line 386
    move-result-object p0

    .line 387
    check-cast p0, Lxhd;

    .line 388
    .line 389
    const/16 v0, 0xaf

    .line 390
    .line 391
    invoke-interface {p0, v4, v5, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 392
    .line 393
    .line 394
    move-result-object p0

    .line 395
    check-cast p0, Lxhd;

    .line 396
    .line 397
    const-string v0, "[ConversationLc] Conversation context updated."

    .line 398
    .line 399
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 400
    .line 401
    .line 402
    sget-object p0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 403
    .line 404
    return-object p0

    .line 405
    :cond_a
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 406
    .line 407
    const-string v0, "[ConversationLc] Conversation context is not written, user feature cache is not ready."

    .line 408
    .line 409
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    throw p0

    .line 413
    :cond_b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 414
    .line 415
    const-string v0, "[ConversationLc] The task is not finished successfully."

    .line 416
    .line 417
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    throw p0
.end method
