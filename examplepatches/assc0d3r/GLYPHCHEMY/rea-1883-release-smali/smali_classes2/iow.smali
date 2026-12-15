.class public final Liow;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lipc;


# static fields
.field public static final a:Lxhg;

.field private static final c:Lj$/time/Duration;


# instance fields
.field public final b:Ljava/util/concurrent/atomic/AtomicReference;

.field private final d:Landroid/content/Context;

.field private final e:Ljava/util/function/Supplier;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/ContactPhoneP13nSkill"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liow;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x5

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Liow;->c:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/function/Supplier;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Liow;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    .line 12
    iput-object p1, p0, Liow;->d:Landroid/content/Context;

    .line 13
    .line 14
    iput-object p2, p0, Liow;->e:Ljava/util/function/Supplier;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)Lycb;
    .locals 24

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    sget-object v0, Liou;->a:Lxhg;

    .line 6
    .line 7
    iget-object v3, v1, Liow;->d:Landroid/content/Context;

    .line 8
    .line 9
    const/4 v7, 0x0

    .line 10
    if-eqz v3, :cond_18

    .line 11
    .line 12
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-nez v0, :cond_18

    .line 17
    .line 18
    invoke-static {v3}, Liou;->b(Landroid/content/Context;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    const-string v9, "ContactPhoneLoader.java"

    .line 23
    .line 24
    const-string v10, "extractConflictFreeContacts"

    .line 25
    .line 26
    const-string v11, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/ContactPhoneLoader"

    .line 27
    .line 28
    const-string v12, "ContactPhoneLoader.java"

    .line 29
    .line 30
    if-nez v0, :cond_0

    .line 31
    .line 32
    sget-object v0, Liou;->a:Lxhg;

    .line 33
    .line 34
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lxhd;

    .line 39
    .line 40
    const/16 v13, 0xb8

    .line 41
    .line 42
    invoke-interface {v0, v11, v10, v13, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lxhd;

    .line 47
    .line 48
    invoke-static {v3}, Liou;->b(Landroid/content/Context;)Z

    .line 49
    .line 50
    .line 51
    move-result v10

    .line 52
    const-string v12, "Cannot extract contacts: permissionGranted=%s, contextNull=%s [news3]"

    .line 53
    .line 54
    invoke-interface {v0, v12, v10, v7}, Lxhd;->N(Ljava/lang/String;ZZ)V

    .line 55
    .line 56
    .line 57
    sget-object v0, Lxei;->b:Lwze;

    .line 58
    .line 59
    goto/16 :goto_11

    .line 60
    .line 61
    :cond_0
    :try_start_0
    invoke-virtual {v3}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 62
    .line 63
    .line 64
    move-result-object v13
    :try_end_0
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_3

    .line 65
    :try_start_1
    sget-object v14, Landroid/provider/ContactsContract$CommonDataKinds$Phone;->CONTENT_URI:Landroid/net/Uri;

    .line 66
    .line 67
    sget-object v15, Liou;->c:[Ljava/lang/String;

    .line 68
    .line 69
    const/16 v17, 0x0

    .line 70
    .line 71
    const/16 v18, 0x0

    .line 72
    .line 73
    const/16 v16, 0x0

    .line 74
    .line 75
    invoke-virtual/range {v13 .. v18}, Landroid/content/ContentResolver;->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 76
    .line 77
    .line 78
    move-result-object v13
    :try_end_1
    .catch Ljava/lang/SecurityException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_3

    .line 79
    if-nez v13, :cond_1

    .line 80
    .line 81
    :try_start_2
    sget-object v0, Lxei;->b:Lwze;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 82
    .line 83
    move-object/from16 v18, v12

    .line 84
    .line 85
    move-object/from16 v16, v13

    .line 86
    .line 87
    goto/16 :goto_9

    .line 88
    .line 89
    :cond_1
    :try_start_3
    const-string v0, "display_name"

    .line 90
    .line 91
    invoke-interface {v13, v0}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 92
    .line 93
    .line 94
    move-result v0

    .line 95
    const-string v14, "data1"

    .line 96
    .line 97
    invoke-interface {v13, v14}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 98
    .line 99
    .line 100
    move-result v14

    .line 101
    const-string v15, "data4"

    .line 102
    .line 103
    invoke-interface {v13, v15}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 104
    .line 105
    .line 106
    move-result v15

    .line 107
    if-ltz v0, :cond_c

    .line 108
    .line 109
    if-ltz v14, :cond_c

    .line 110
    .line 111
    new-instance v5, Ljava/util/HashMap;

    .line 112
    .line 113
    invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

    .line 114
    .line 115
    .line 116
    :goto_0
    invoke-interface {v13}, Landroid/database/Cursor;->moveToNext()Z

    .line 117
    .line 118
    .line 119
    move-result v16
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_5

    .line 120
    const-string v6, ""

    .line 121
    .line 122
    if-eqz v16, :cond_8

    .line 123
    .line 124
    :try_start_4
    invoke-interface {v13, v0}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v16

    .line 128
    if-eqz v16, :cond_6

    .line 129
    .line 130
    invoke-virtual/range {v16 .. v16}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object v4

    .line 134
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 135
    .line 136
    .line 137
    move-result v16

    .line 138
    if-nez v16, :cond_6

    .line 139
    .line 140
    invoke-interface {v13, v14}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object v8

    .line 144
    if-eqz v8, :cond_6

    .line 145
    .line 146
    invoke-virtual {v8}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v16

    .line 150
    invoke-virtual/range {v16 .. v16}, Ljava/lang/String;->isEmpty()Z

    .line 151
    .line 152
    .line 153
    move-result v16
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 154
    if-nez v16, :cond_6

    .line 155
    .line 156
    if-ltz v15, :cond_2

    .line 157
    .line 158
    :try_start_5
    invoke-interface {v13, v15}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v16
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 162
    move-object/from16 v21, v16

    .line 163
    .line 164
    goto :goto_1

    .line 165
    :catchall_0
    move-exception v0

    .line 166
    move-object v4, v0

    .line 167
    move-object/from16 v18, v12

    .line 168
    .line 169
    goto :goto_3

    .line 170
    :cond_2
    const/16 v21, 0x0

    .line 171
    .line 172
    :goto_1
    :try_start_6
    sget-object v7, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 173
    .line 174
    invoke-virtual {v4, v7}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v7

    .line 178
    invoke-interface {v5, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object v16

    .line 182
    check-cast v16, Lios;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    .line 183
    .line 184
    if-nez v16, :cond_3

    .line 185
    .line 186
    move/from16 v17, v0

    .line 187
    .line 188
    :try_start_7
    new-instance v0, Lios;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 189
    .line 190
    move-object/from16 v18, v12

    .line 191
    .line 192
    const/4 v12, 0x0

    .line 193
    :try_start_8
    invoke-direct {v0, v4, v12}, Lios;-><init>(Ljava/lang/String;Z)V

    .line 194
    .line 195
    .line 196
    invoke-interface {v5, v7, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 197
    .line 198
    .line 199
    goto :goto_4

    .line 200
    :catchall_1
    move-exception v0

    .line 201
    goto :goto_2

    .line 202
    :catchall_2
    move-exception v0

    .line 203
    move-object/from16 v18, v12

    .line 204
    .line 205
    :goto_2
    move-object v4, v0

    .line 206
    :goto_3
    move-object/from16 v16, v13

    .line 207
    .line 208
    goto/16 :goto_c

    .line 209
    .line 210
    :cond_3
    move/from16 v17, v0

    .line 211
    .line 212
    move-object/from16 v18, v12

    .line 213
    .line 214
    move-object/from16 v0, v16

    .line 215
    .line 216
    :goto_4
    move-object/from16 v12, v21

    .line 217
    .line 218
    :try_start_9
    invoke-virtual {v0, v8, v12}, Lios;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    const-string v0, "\\s+"

    .line 222
    .line 223
    invoke-static {v0}, Lwsg;->f(Ljava/lang/String;)Lwsg;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    invoke-virtual {v0, v4}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 232
    .line 233
    .line 234
    move-result v4
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 235
    move-object/from16 v16, v13

    .line 236
    .line 237
    const/4 v13, 0x1

    .line 238
    if-le v4, v13, :cond_7

    .line 239
    .line 240
    :try_start_a
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    :goto_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 245
    .line 246
    .line 247
    move-result v4

    .line 248
    if-eqz v4, :cond_7

    .line 249
    .line 250
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object v4

    .line 254
    check-cast v4, Ljava/lang/String;

    .line 255
    .line 256
    sget-object v13, Liou;->b:Ljava/util/regex/Pattern;

    .line 257
    .line 258
    invoke-virtual {v13, v4}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 259
    .line 260
    .line 261
    move-result-object v4

    .line 262
    invoke-virtual {v4, v6}, Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object v4

    .line 266
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 267
    .line 268
    .line 269
    move-result v13

    .line 270
    move-object/from16 v21, v6

    .line 271
    .line 272
    const/4 v6, 0x2

    .line 273
    if-lt v13, v6, :cond_5

    .line 274
    .line 275
    sget-object v6, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 276
    .line 277
    invoke-virtual {v4, v6}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 278
    .line 279
    .line 280
    move-result-object v6

    .line 281
    invoke-virtual {v6, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 282
    .line 283
    .line 284
    move-result v13

    .line 285
    if-nez v13, :cond_5

    .line 286
    .line 287
    invoke-interface {v5, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 288
    .line 289
    .line 290
    move-result-object v13

    .line 291
    check-cast v13, Lios;

    .line 292
    .line 293
    if-nez v13, :cond_4

    .line 294
    .line 295
    new-instance v13, Lios;

    .line 296
    .line 297
    move-object/from16 v23, v7

    .line 298
    .line 299
    const/4 v7, 0x1

    .line 300
    invoke-direct {v13, v4, v7}, Lios;-><init>(Ljava/lang/String;Z)V

    .line 301
    .line 302
    .line 303
    invoke-interface {v5, v6, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    goto :goto_6

    .line 307
    :cond_4
    move-object/from16 v23, v7

    .line 308
    .line 309
    :goto_6
    invoke-virtual {v13, v8, v12}, Lios;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 310
    .line 311
    .line 312
    goto :goto_7

    .line 313
    :cond_5
    move-object/from16 v23, v7

    .line 314
    .line 315
    :goto_7
    move-object/from16 v6, v21

    .line 316
    .line 317
    move-object/from16 v7, v23

    .line 318
    .line 319
    goto :goto_5

    .line 320
    :catchall_3
    move-exception v0

    .line 321
    goto/16 :goto_a

    .line 322
    .line 323
    :cond_6
    move/from16 v17, v0

    .line 324
    .line 325
    move-object/from16 v18, v12

    .line 326
    .line 327
    move-object/from16 v16, v13

    .line 328
    .line 329
    :cond_7
    move-object/from16 v13, v16

    .line 330
    .line 331
    move/from16 v0, v17

    .line 332
    .line 333
    move-object/from16 v12, v18

    .line 334
    .line 335
    goto/16 :goto_0

    .line 336
    .line 337
    :cond_8
    move-object/from16 v21, v6

    .line 338
    .line 339
    move-object/from16 v18, v12

    .line 340
    .line 341
    move-object/from16 v16, v13

    .line 342
    .line 343
    new-instance v0, Lwza;

    .line 344
    .line 345
    const/4 v4, 0x4

    .line 346
    invoke-direct {v0, v4}, Lwza;-><init>(I)V

    .line 347
    .line 348
    .line 349
    invoke-interface {v5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 350
    .line 351
    .line 352
    move-result-object v4

    .line 353
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 354
    .line 355
    .line 356
    move-result-object v4

    .line 357
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 358
    .line 359
    .line 360
    move-result v6

    .line 361
    if-eqz v6, :cond_b

    .line 362
    .line 363
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 364
    .line 365
    .line 366
    move-result-object v6

    .line 367
    check-cast v6, Ljava/util/Map$Entry;

    .line 368
    .line 369
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    move-result-object v7

    .line 373
    check-cast v7, Lios;

    .line 374
    .line 375
    iget-object v7, v7, Lios;->c:Ljava/util/Set;

    .line 376
    .line 377
    invoke-interface {v7}, Ljava/util/Set;->size()I

    .line 378
    .line 379
    .line 380
    move-result v7

    .line 381
    const/4 v13, 0x1

    .line 382
    if-ne v7, v13, :cond_a

    .line 383
    .line 384
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 385
    .line 386
    .line 387
    move-result-object v7

    .line 388
    check-cast v7, Ljava/lang/String;

    .line 389
    .line 390
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object v6

    .line 394
    check-cast v6, Lios;

    .line 395
    .line 396
    new-instance v8, Liot;

    .line 397
    .line 398
    iget-object v12, v6, Lios;->a:Ljava/lang/String;

    .line 399
    .line 400
    iget-object v13, v6, Lios;->d:Ljava/lang/String;

    .line 401
    .line 402
    if-nez v13, :cond_9

    .line 403
    .line 404
    move-object/from16 v13, v21

    .line 405
    .line 406
    :cond_9
    iget-boolean v6, v6, Lios;->b:Z

    .line 407
    .line 408
    invoke-direct {v8, v12, v13, v6}, Liot;-><init>(Ljava/lang/String;Ljava/lang/String;Z)V

    .line 409
    .line 410
    .line 411
    invoke-virtual {v0, v7, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 412
    .line 413
    .line 414
    :cond_a
    goto :goto_8

    .line 415
    :cond_b
    const/4 v13, 0x1

    .line 416
    invoke-virtual {v0, v13}, Lwza;->f(Z)Lwze;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    sget-object v4, Liou;->a:Lxhg;

    .line 421
    .line 422
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 423
    .line 424
    .line 425
    move-result-object v4

    .line 426
    check-cast v4, Lxhd;

    .line 427
    .line 428
    const/16 v6, 0x11c

    .line 429
    .line 430
    invoke-interface {v4, v11, v10, v6, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 431
    .line 432
    .line 433
    move-result-object v4

    .line 434
    check-cast v4, Lxhd;

    .line 435
    .line 436
    const-string v6, "Extracted %d conflict-free contact(s) from %d total contact name(s) [news3]"

    .line 437
    .line 438
    move-object v7, v0

    .line 439
    check-cast v7, Lxei;

    .line 440
    .line 441
    iget v7, v7, Lxei;->d:I

    .line 442
    .line 443
    invoke-interface {v5}, Ljava/util/Map;->size()I

    .line 444
    .line 445
    .line 446
    move-result v5

    .line 447
    invoke-interface {v4, v6, v7, v5}, Lxhd;->z(Ljava/lang/String;II)V

    .line 448
    .line 449
    .line 450
    goto :goto_9

    .line 451
    :cond_c
    move-object/from16 v18, v12

    .line 452
    .line 453
    move-object/from16 v16, v13

    .line 454
    .line 455
    sget-object v0, Liou;->a:Lxhg;

    .line 456
    .line 457
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 458
    .line 459
    .line 460
    move-result-object v0

    .line 461
    check-cast v0, Lxhd;

    .line 462
    .line 463
    const/16 v4, 0xe1

    .line 464
    .line 465
    invoke-interface {v0, v11, v10, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 466
    .line 467
    .line 468
    move-result-object v0

    .line 469
    check-cast v0, Lxhd;

    .line 470
    .line 471
    const-string v4, "Required columns missing from contacts cursor [news3]"

    .line 472
    .line 473
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 474
    .line 475
    .line 476
    sget-object v0, Lxei;->b:Lwze;
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 477
    .line 478
    :goto_9
    if-eqz v16, :cond_e

    .line 479
    .line 480
    :try_start_b
    invoke-interface/range {v16 .. v16}, Landroid/database/Cursor;->close()V
    :try_end_b
    .catch Ljava/lang/SecurityException; {:try_start_b .. :try_end_b} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_0

    .line 481
    .line 482
    .line 483
    goto :goto_11

    .line 484
    :catchall_4
    move-exception v0

    .line 485
    goto :goto_b

    .line 486
    :catchall_5
    move-exception v0

    .line 487
    move-object/from16 v18, v12

    .line 488
    .line 489
    :goto_a
    move-object/from16 v16, v13

    .line 490
    .line 491
    :goto_b
    move-object v4, v0

    .line 492
    :goto_c
    if-eqz v16, :cond_d

    .line 493
    .line 494
    :try_start_c
    invoke-interface/range {v16 .. v16}, Landroid/database/Cursor;->close()V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 495
    .line 496
    .line 497
    goto :goto_d

    .line 498
    :catchall_6
    move-exception v0

    .line 499
    :try_start_d
    invoke-virtual {v4, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 500
    .line 501
    .line 502
    :cond_d
    :goto_d
    throw v4
    :try_end_d
    .catch Ljava/lang/SecurityException; {:try_start_d .. :try_end_d} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_d .. :try_end_d} :catch_0

    .line 503
    :catch_0
    move-exception v0

    .line 504
    goto :goto_f

    .line 505
    :catch_1
    move-exception v0

    .line 506
    goto :goto_e

    .line 507
    :catch_2
    move-exception v0

    .line 508
    move-object/from16 v18, v12

    .line 509
    .line 510
    :goto_e
    move-object/from16 v17, v18

    .line 511
    .line 512
    goto :goto_10

    .line 513
    :catch_3
    move-exception v0

    .line 514
    move-object/from16 v18, v12

    .line 515
    .line 516
    :goto_f
    sget-object v4, Liou;->a:Lxhg;

    .line 517
    .line 518
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 519
    .line 520
    .line 521
    move-result-object v12

    .line 522
    const-string v15, "extractConflictFreeContacts"

    .line 523
    .line 524
    const/16 v16, 0xcb

    .line 525
    .line 526
    const-string v13, "Failed querying contacts provider [news3]"

    .line 527
    .line 528
    const-string v14, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/ContactPhoneLoader"

    .line 529
    .line 530
    move-object/from16 v17, v18

    .line 531
    .line 532
    move-object/from16 v18, v0

    .line 533
    .line 534
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 535
    .line 536
    .line 537
    sget-object v0, Lxei;->b:Lwze;

    .line 538
    .line 539
    goto :goto_11

    .line 540
    :catch_4
    move-exception v0

    .line 541
    move-object/from16 v17, v12

    .line 542
    .line 543
    :goto_10
    move-object/from16 v18, v0

    .line 544
    .line 545
    sget-object v0, Liou;->a:Lxhg;

    .line 546
    .line 547
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 548
    .line 549
    .line 550
    move-result-object v12

    .line 551
    const-string v15, "extractConflictFreeContacts"

    .line 552
    .line 553
    const/16 v16, 0xc8

    .line 554
    .line 555
    const-string v13, "Permission denied querying contacts provider [news3]"

    .line 556
    .line 557
    const-string v14, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/ContactPhoneLoader"

    .line 558
    .line 559
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 560
    .line 561
    .line 562
    sget-object v0, Lxei;->b:Lwze;

    .line 563
    .line 564
    :cond_e
    :goto_11
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 565
    .line 566
    .line 567
    move-result v4

    .line 568
    if-nez v4, :cond_17

    .line 569
    .line 570
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 571
    .line 572
    .line 573
    move-result v4

    .line 574
    if-nez v4, :cond_17

    .line 575
    .line 576
    new-instance v4, Ljava/util/ArrayList;

    .line 577
    .line 578
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 579
    .line 580
    .line 581
    check-cast v0, Lxei;

    .line 582
    .line 583
    invoke-virtual {v0}, Lxei;->d()Lwyn;

    .line 584
    .line 585
    .line 586
    move-result-object v0

    .line 587
    check-cast v0, Lwyx;

    .line 588
    .line 589
    const/4 v12, 0x0

    .line 590
    invoke-virtual {v0, v12}, Lwyx;->E(I)Lxfp;

    .line 591
    .line 592
    .line 593
    move-result-object v0

    .line 594
    :goto_12
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 595
    .line 596
    .line 597
    move-result v5

    .line 598
    if-eqz v5, :cond_11

    .line 599
    .line 600
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    move-result-object v5

    .line 604
    check-cast v5, Liot;

    .line 605
    .line 606
    iget-object v6, v5, Liot;->d:Ljava/util/regex/Pattern;

    .line 607
    .line 608
    if-eqz v6, :cond_f

    .line 609
    .line 610
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 611
    .line 612
    .line 613
    move-result v7

    .line 614
    if-nez v7, :cond_f

    .line 615
    .line 616
    invoke-virtual {v6, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 617
    .line 618
    .line 619
    move-result-object v6

    .line 620
    invoke-virtual {v6}, Ljava/util/regex/Matcher;->find()Z

    .line 621
    .line 622
    .line 623
    move-result v6

    .line 624
    goto :goto_13

    .line 625
    :cond_f
    const/4 v6, 0x0

    .line 626
    :goto_13
    if-eqz v6, :cond_10

    .line 627
    .line 628
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 629
    .line 630
    .line 631
    :cond_10
    goto :goto_12

    .line 632
    :cond_11
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 633
    .line 634
    .line 635
    move-result v0

    .line 636
    if-eqz v0, :cond_12

    .line 637
    .line 638
    sget-object v0, Lxei;->b:Lwze;

    .line 639
    .line 640
    goto/16 :goto_17

    .line 641
    .line 642
    :cond_12
    new-instance v0, Ljava/util/HashSet;

    .line 643
    .line 644
    invoke-direct {v0, v4}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 645
    .line 646
    .line 647
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 648
    .line 649
    .line 650
    move-result v5

    .line 651
    const/4 v6, 0x0

    .line 652
    :goto_14
    if-ge v6, v5, :cond_15

    .line 653
    .line 654
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    move-result-object v7

    .line 658
    check-cast v7, Liot;

    .line 659
    .line 660
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 661
    .line 662
    .line 663
    move-result v8

    .line 664
    const/4 v10, 0x0

    .line 665
    :goto_15
    add-int/lit8 v12, v6, 0x1

    .line 666
    .line 667
    if-ge v10, v8, :cond_14

    .line 668
    .line 669
    invoke-interface {v4, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 670
    .line 671
    .line 672
    move-result-object v12

    .line 673
    check-cast v12, Liot;

    .line 674
    .line 675
    invoke-virtual {v7, v12}, Liot;->equals(Ljava/lang/Object;)Z

    .line 676
    .line 677
    .line 678
    move-result v13

    .line 679
    if-nez v13, :cond_13

    .line 680
    .line 681
    iget-object v13, v7, Liot;->a:Ljava/lang/String;

    .line 682
    .line 683
    iget-object v12, v12, Liot;->a:Ljava/lang/String;

    .line 684
    .line 685
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 686
    .line 687
    .line 688
    move-result v14

    .line 689
    if-nez v14, :cond_13

    .line 690
    .line 691
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 692
    .line 693
    .line 694
    move-result v14

    .line 695
    if-nez v14, :cond_13

    .line 696
    .line 697
    invoke-virtual {v13}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 698
    .line 699
    .line 700
    move-result-object v13

    .line 701
    invoke-virtual {v12}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 702
    .line 703
    .line 704
    move-result-object v12

    .line 705
    invoke-virtual {v13}, Ljava/lang/String;->isEmpty()Z

    .line 706
    .line 707
    .line 708
    move-result v14

    .line 709
    if-nez v14, :cond_13

    .line 710
    .line 711
    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    .line 712
    .line 713
    .line 714
    move-result v14

    .line 715
    if-nez v14, :cond_13

    .line 716
    .line 717
    invoke-static {v13}, Ljava/util/regex/Pattern;->quote(Ljava/lang/String;)Ljava/lang/String;

    .line 718
    .line 719
    .line 720
    move-result-object v13

    .line 721
    new-instance v14, Ljava/lang/StringBuilder;

    .line 722
    .line 723
    const-string v15, "\\b"

    .line 724
    .line 725
    invoke-direct {v14, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 726
    .line 727
    .line 728
    invoke-virtual {v14, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 729
    .line 730
    .line 731
    invoke-virtual {v14, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 732
    .line 733
    .line 734
    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 735
    .line 736
    .line 737
    move-result-object v13

    .line 738
    const/16 v14, 0x42

    .line 739
    .line 740
    invoke-static {v13, v14}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;I)Ljava/util/regex/Pattern;

    .line 741
    .line 742
    .line 743
    move-result-object v13

    .line 744
    invoke-virtual {v13, v12}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 745
    .line 746
    .line 747
    move-result-object v12

    .line 748
    invoke-virtual {v12}, Ljava/util/regex/Matcher;->find()Z

    .line 749
    .line 750
    .line 751
    move-result v12

    .line 752
    if-eqz v12, :cond_13

    .line 753
    .line 754
    invoke-interface {v0, v7}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 755
    .line 756
    .line 757
    :cond_13
    add-int/lit8 v10, v10, 0x1

    .line 758
    .line 759
    goto :goto_15

    .line 760
    :cond_14
    move v6, v12

    .line 761
    goto :goto_14

    .line 762
    :cond_15
    new-instance v4, Lwza;

    .line 763
    .line 764
    const/4 v5, 0x4

    .line 765
    invoke-direct {v4, v5}, Lwza;-><init>(I)V

    .line 766
    .line 767
    .line 768
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 769
    .line 770
    .line 771
    move-result-object v0

    .line 772
    :goto_16
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 773
    .line 774
    .line 775
    move-result v5

    .line 776
    if-eqz v5, :cond_16

    .line 777
    .line 778
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 779
    .line 780
    .line 781
    move-result-object v5

    .line 782
    check-cast v5, Liot;

    .line 783
    .line 784
    iget-object v6, v5, Liot;->a:Ljava/lang/String;

    .line 785
    .line 786
    sget-object v7, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 787
    .line 788
    invoke-virtual {v6, v7}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 789
    .line 790
    .line 791
    move-result-object v6

    .line 792
    invoke-virtual {v4, v6, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 793
    .line 794
    .line 795
    goto :goto_16

    .line 796
    :cond_16
    const/4 v13, 0x1

    .line 797
    invoke-virtual {v4, v13}, Lwza;->f(Z)Lwze;

    .line 798
    .line 799
    .line 800
    move-result-object v0

    .line 801
    sget-object v4, Liou;->a:Lxhg;

    .line 802
    .line 803
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 804
    .line 805
    .line 806
    move-result-object v4

    .line 807
    check-cast v4, Lxhd;

    .line 808
    .line 809
    const-string v5, "filterMatchingContacts"

    .line 810
    .line 811
    const/16 v6, 0x1a0

    .line 812
    .line 813
    invoke-interface {v4, v11, v5, v6, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 814
    .line 815
    .line 816
    move-result-object v4

    .line 817
    check-cast v4, Lxhd;

    .line 818
    .line 819
    move-object v5, v0

    .line 820
    check-cast v5, Lxei;

    .line 821
    .line 822
    iget v5, v5, Lxei;->d:I

    .line 823
    .line 824
    const-string v6, "filterMatchingContacts: matched %d contact(s) for transcript [news3]"

    .line 825
    .line 826
    invoke-interface {v4, v6, v5}, Lxhd;->u(Ljava/lang/String;I)V

    .line 827
    .line 828
    .line 829
    goto :goto_17

    .line 830
    :cond_17
    sget-object v0, Lxei;->b:Lwze;

    .line 831
    .line 832
    goto :goto_17

    .line 833
    :cond_18
    sget-object v0, Lxei;->b:Lwze;

    .line 834
    .line 835
    :goto_17
    invoke-virtual {v0}, Lwze;->isEmpty()Z

    .line 836
    .line 837
    .line 838
    move-result v4

    .line 839
    sget-object v5, Liow;->a:Lxhg;

    .line 840
    .line 841
    const-string v6, "apply"

    .line 842
    .line 843
    const-string v7, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/ContactPhoneP13nSkill"

    .line 844
    .line 845
    const-string v8, "ContactPhoneP13nSkill.java"

    .line 846
    .line 847
    if-eqz v4, :cond_19

    .line 848
    .line 849
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 850
    .line 851
    .line 852
    move-result-object v0

    .line 853
    check-cast v0, Lxhd;

    .line 854
    .line 855
    const/16 v1, 0x5b

    .line 856
    .line 857
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 858
    .line 859
    .line 860
    move-result-object v0

    .line 861
    check-cast v0, Lxhd;

    .line 862
    .line 863
    const-string v1, "No matching conflict-free contact found [news3]"

    .line 864
    .line 865
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 866
    .line 867
    .line 868
    invoke-static {v2}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 869
    .line 870
    .line 871
    move-result-object v0

    .line 872
    return-object v0

    .line 873
    :cond_19
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 874
    .line 875
    .line 876
    move-result-object v4

    .line 877
    check-cast v4, Lxhd;

    .line 878
    .line 879
    const/16 v9, 0x5f

    .line 880
    .line 881
    invoke-interface {v4, v7, v6, v9, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 882
    .line 883
    .line 884
    move-result-object v4

    .line 885
    check-cast v4, Lxhd;

    .line 886
    .line 887
    move-object v9, v0

    .line 888
    check-cast v9, Lxei;

    .line 889
    .line 890
    iget v10, v9, Lxei;->d:I

    .line 891
    .line 892
    const-string v11, "Found %d matching contact(s) for phone replacement [news3]"

    .line 893
    .line 894
    invoke-interface {v4, v11, v10}, Lxhd;->u(Ljava/lang/String;I)V

    .line 895
    .line 896
    .line 897
    iget-object v4, v1, Liow;->e:Ljava/util/function/Supplier;

    .line 898
    .line 899
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 900
    .line 901
    .line 902
    move-result-object v4

    .line 903
    check-cast v4, Lotf;

    .line 904
    .line 905
    if-nez v4, :cond_1a

    .line 906
    .line 907
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 908
    .line 909
    .line 910
    move-result-object v0

    .line 911
    check-cast v0, Lxhd;

    .line 912
    .line 913
    const/16 v1, 0x64

    .line 914
    .line 915
    invoke-interface {v0, v7, v6, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 916
    .line 917
    .line 918
    move-result-object v0

    .line 919
    check-cast v0, Lxhd;

    .line 920
    .line 921
    const-string v1, "IGenAiRequestHandler not available for phone replacement [news3]"

    .line 922
    .line 923
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 924
    .line 925
    .line 926
    invoke-static {v2}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 927
    .line 928
    .line 929
    move-result-object v0

    .line 930
    return-object v0

    .line 931
    :cond_1a
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 932
    .line 933
    .line 934
    move-result v0

    .line 935
    if-eqz v0, :cond_1b

    .line 936
    .line 937
    new-instance v0, Lnyp;

    .line 938
    .line 939
    sget-object v9, Lxei;->b:Lwze;

    .line 940
    .line 941
    const/4 v10, 0x0

    .line 942
    invoke-direct {v0, v9, v9, v10}, Lnyp;-><init>(Ljava/lang/Object;Ljava/lang/Object;[B)V

    .line 943
    .line 944
    .line 945
    move-object/from16 v17, v5

    .line 946
    .line 947
    goto/16 :goto_1a

    .line 948
    .line 949
    :cond_1b
    new-instance v0, Lwza;

    .line 950
    .line 951
    const/4 v10, 0x4

    .line 952
    invoke-direct {v0, v10}, Lwza;-><init>(I)V

    .line 953
    .line 954
    .line 955
    new-instance v11, Lwza;

    .line 956
    .line 957
    invoke-direct {v11, v10}, Lwza;-><init>(I)V

    .line 958
    .line 959
    .line 960
    new-instance v10, Ljava/util/HashMap;

    .line 961
    .line 962
    invoke-direct {v10}, Ljava/util/HashMap;-><init>()V

    .line 963
    .line 964
    .line 965
    invoke-virtual {v9}, Lxei;->js()Lxaf;

    .line 966
    .line 967
    .line 968
    move-result-object v9

    .line 969
    check-cast v9, Lxef;

    .line 970
    .line 971
    invoke-virtual {v9}, Lxef;->k()Lxfo;

    .line 972
    .line 973
    .line 974
    move-result-object v9

    .line 975
    const/4 v12, 0x1

    .line 976
    :goto_18
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 977
    .line 978
    .line 979
    move-result v13

    .line 980
    if-eqz v13, :cond_1d

    .line 981
    .line 982
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 983
    .line 984
    .line 985
    move-result-object v13

    .line 986
    check-cast v13, Ljava/util/Map$Entry;

    .line 987
    .line 988
    invoke-interface {v13}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 989
    .line 990
    .line 991
    move-result-object v14

    .line 992
    check-cast v14, Liot;

    .line 993
    .line 994
    iget-object v15, v14, Liot;->b:Ljava/lang/String;

    .line 995
    .line 996
    invoke-interface {v10, v15}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 997
    .line 998
    .line 999
    move-result-object v16

    .line 1000
    check-cast v16, Ljava/lang/String;

    .line 1001
    .line 1002
    move-object/from16 v17, v5

    .line 1003
    .line 1004
    if-nez v16, :cond_1c

    .line 1005
    .line 1006
    sget-object v5, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1007
    .line 1008
    add-int/lit8 v16, v12, 0x1

    .line 1009
    .line 1010
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1011
    .line 1012
    .line 1013
    move-result-object v12

    .line 1014
    move-object/from16 v18, v9

    .line 1015
    .line 1016
    move-object/from16 v19, v12

    .line 1017
    .line 1018
    const/4 v9, 0x1

    .line 1019
    new-array v12, v9, [Ljava/lang/Object;

    .line 1020
    .line 1021
    const/16 v22, 0x0

    .line 1022
    .line 1023
    aput-object v19, v12, v22

    .line 1024
    .line 1025
    const-string v9, "555-01%02d"

    .line 1026
    .line 1027
    invoke-static {v5, v9, v12}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1028
    .line 1029
    .line 1030
    move-result-object v5

    .line 1031
    invoke-interface {v10, v15, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1032
    .line 1033
    .line 1034
    invoke-virtual {v11, v5, v15}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1035
    .line 1036
    .line 1037
    move/from16 v12, v16

    .line 1038
    .line 1039
    goto :goto_19

    .line 1040
    :cond_1c
    move-object/from16 v18, v9

    .line 1041
    .line 1042
    move-object/from16 v5, v16

    .line 1043
    .line 1044
    :goto_19
    iget-object v9, v14, Liot;->a:Ljava/lang/String;

    .line 1045
    .line 1046
    iget-boolean v14, v14, Liot;->c:Z

    .line 1047
    .line 1048
    new-instance v15, Liot;

    .line 1049
    .line 1050
    invoke-direct {v15, v9, v5, v14}, Liot;-><init>(Ljava/lang/String;Ljava/lang/String;Z)V

    .line 1051
    .line 1052
    .line 1053
    invoke-interface {v13}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1054
    .line 1055
    .line 1056
    move-result-object v5

    .line 1057
    check-cast v5, Ljava/lang/String;

    .line 1058
    .line 1059
    invoke-virtual {v0, v5, v15}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1060
    .line 1061
    .line 1062
    move-object/from16 v5, v17

    .line 1063
    .line 1064
    move-object/from16 v9, v18

    .line 1065
    .line 1066
    goto :goto_18

    .line 1067
    :cond_1d
    move-object/from16 v17, v5

    .line 1068
    .line 1069
    new-instance v5, Lnyp;

    .line 1070
    .line 1071
    const/4 v13, 0x1

    .line 1072
    invoke-virtual {v0, v13}, Lwza;->f(Z)Lwze;

    .line 1073
    .line 1074
    .line 1075
    move-result-object v0

    .line 1076
    invoke-virtual {v11, v13}, Lwza;->f(Z)Lwze;

    .line 1077
    .line 1078
    .line 1079
    move-result-object v9

    .line 1080
    const/4 v10, 0x0

    .line 1081
    invoke-direct {v5, v0, v9, v10}, Lnyp;-><init>(Ljava/lang/Object;Ljava/lang/Object;[B)V

    .line 1082
    .line 1083
    .line 1084
    move-object v0, v5

    .line 1085
    :goto_1a
    new-instance v5, Ljava/lang/StringBuilder;

    .line 1086
    .line 1087
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 1088
    .line 1089
    .line 1090
    iget-object v9, v0, Lnyp;->b:Ljava/lang/Object;

    .line 1091
    .line 1092
    check-cast v9, Lxei;

    .line 1093
    .line 1094
    invoke-virtual {v9}, Lxei;->d()Lwyn;

    .line 1095
    .line 1096
    .line 1097
    move-result-object v9

    .line 1098
    check-cast v9, Lwyx;

    .line 1099
    .line 1100
    const/4 v12, 0x0

    .line 1101
    invoke-virtual {v9, v12}, Lwyx;->E(I)Lxfp;

    .line 1102
    .line 1103
    .line 1104
    move-result-object v9

    .line 1105
    :goto_1b
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 1106
    .line 1107
    .line 1108
    move-result v10

    .line 1109
    if-eqz v10, :cond_1e

    .line 1110
    .line 1111
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1112
    .line 1113
    .line 1114
    move-result-object v10

    .line 1115
    check-cast v10, Liot;

    .line 1116
    .line 1117
    const-string v11, "- "

    .line 1118
    .line 1119
    invoke-virtual {v5, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1120
    .line 1121
    .line 1122
    iget-object v11, v10, Liot;->a:Ljava/lang/String;

    .line 1123
    .line 1124
    invoke-virtual {v5, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1125
    .line 1126
    .line 1127
    const-string v11, ": "

    .line 1128
    .line 1129
    invoke-virtual {v5, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1130
    .line 1131
    .line 1132
    iget-object v10, v10, Liot;->b:Ljava/lang/String;

    .line 1133
    .line 1134
    invoke-virtual {v5, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1135
    .line 1136
    .line 1137
    const/16 v10, 0xa

    .line 1138
    .line 1139
    invoke-virtual {v5, v10}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 1140
    .line 1141
    .line 1142
    goto :goto_1b

    .line 1143
    :cond_1e
    sget-object v9, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1144
    .line 1145
    const/4 v10, 0x2

    .line 1146
    new-array v10, v10, [Ljava/lang/Object;

    .line 1147
    .line 1148
    const/16 v22, 0x0

    .line 1149
    .line 1150
    aput-object v5, v10, v22

    .line 1151
    .line 1152
    const/16 v20, 0x1

    .line 1153
    .line 1154
    aput-object v2, v10, v20

    .line 1155
    .line 1156
    const-string v5, "You are an assistant for a keyboard voice typing system.\nThe user spoke a message that includes a request or reference to a contact\'s phone number. Your task is to replace ONLY the phrase requesting or referring to the contact\'s phone number with the contact\'s actual phone number, leaving all other words, surrounding sentences, and dictated text EXACTLY intact.\n\nContact Information:\n%s\nSpoken Transcription:\n\"%s\"\n\nRules:\n1. Identify the specific clause or phrase where the user requests, commands, or refers to the contact\'s phone number (for example: \"please add Billy\'s phone number\", \"give me Billy\'s phone number\", \"what is Billy\'s phone number\", \"Billy\'s phone number\").\n   - Any introductory conversational transitions or filler particles (such as \"so\", \"and\", \"well\", \"okay\", \"now\", \"hey\", \"um\", \"uh\") that introduce the command clause MUST be stripped along with the command clause.\n   - Any polite words or action verbs (such as \"please\", \"can you\", \"could you\", \"add\", \"put\", \"insert\", \"send me\", \"tell me\") are part of the command clause and MUST be stripped.\n   - Any spatial placement references or deictic adverbs directing where to insert the number (such as \"here\", \"right here\", \"in here\", \"below\", \"into this\", \"in this field\") attached to the request are part of the command clause and MUST be stripped.\n   - Replace the entire command clause (including introductory fillers, preambles, and placement words) with the contact\'s phone number alone.\n2. Keep all genuine surrounding dictated text or conversational context unchanged. Do NOT delete or rewrite unrelated words or sentences in the transcription.\n3. If the spoken input consists solely of the phone request command, introductory filler words, and placement references (e.g. \"so please add Billy\'s phone number here\", \"well what is Billy\'s phone number\"), the result MUST simply be the phone number alone.\n4. Examples:\n   - Transcript: \"So please add Billy\'s phone number here\"\n     Result: 12345\n   - Transcript: \"Okay put Billy\'s phone number right here\"\n     Result: 12345\n   - Transcript: \"Please add Billy\'s phone number here\"\n     Result: 12345\n   - Transcript: \"So what is Billy\'s phone number\"\n     Result: 12345\n   - Transcript: \"Put Billy\'s phone number right here, thanks\"\n     Result: 12345, thanks\n   - Transcript: \"Hey John, please add Billy\'s phone number to the list\"\n     Result: Hey John, 12345 to the list\n   - Transcript: \"I am on my way please give me Billy\'s phone number see you soon\"\n     Result: I am on my way 12345 see you soon\n   - Transcript: \"Call me tomorrow, Billy\'s phone number is what you need\"\n     Result: Call me tomorrow, 12345 is what you need\n   - Transcript: \"Billy\'s phone number\"\n     Result: 12345\n5. Output ONLY the updated text immediately. Do NOT output thoughts, reasoning, explanations, notes, quotes, markdown, or filler words.\n"

    .line 1157
    .line 1158
    invoke-static {v9, v5, v10}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1159
    .line 1160
    .line 1161
    move-result-object v5

    .line 1162
    invoke-virtual/range {v17 .. v17}, Lxgw;->b()Lxhu;

    .line 1163
    .line 1164
    .line 1165
    move-result-object v9

    .line 1166
    check-cast v9, Lxhd;

    .line 1167
    .line 1168
    const/16 v10, 0x6c

    .line 1169
    .line 1170
    invoke-interface {v9, v7, v6, v10, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1171
    .line 1172
    .line 1173
    move-result-object v6

    .line 1174
    check-cast v6, Lxhd;

    .line 1175
    .line 1176
    const-string v7, "Requesting phone replacement from Private Inference [news3]"

    .line 1177
    .line 1178
    invoke-interface {v6, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 1179
    .line 1180
    .line 1181
    invoke-virtual {v1}, Liow;->c()V

    .line 1182
    .line 1183
    .line 1184
    new-instance v6, Lotd;

    .line 1185
    .line 1186
    const-string v10, "config/wtv2"

    .line 1187
    .line 1188
    const/4 v11, 0x0

    .line 1189
    const/4 v7, 0x0

    .line 1190
    const/4 v8, 0x1

    .line 1191
    const/4 v9, 0x0

    .line 1192
    invoke-direct/range {v6 .. v11}, Lotd;-><init>(FIFLjava/lang/String;Ljava/lang/Integer;)V

    .line 1193
    .line 1194
    .line 1195
    invoke-static {v5}, Lurl;->e(Ljava/lang/String;)Lurl;

    .line 1196
    .line 1197
    .line 1198
    move-result-object v5

    .line 1199
    invoke-static {v5}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 1200
    .line 1201
    .line 1202
    move-result-object v5

    .line 1203
    const/4 v10, 0x0

    .line 1204
    invoke-interface {v4, v3, v5, v10, v6}, Lotf;->c(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;)Lycb;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v3

    .line 1208
    invoke-static {v3}, Lorm;->i(Lycb;)Lorm;

    .line 1209
    .line 1210
    .line 1211
    move-result-object v3

    .line 1212
    new-instance v4, Limw;

    .line 1213
    .line 1214
    const/4 v5, 0x3

    .line 1215
    invoke-direct {v4, v5}, Limw;-><init>(I)V

    .line 1216
    .line 1217
    .line 1218
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 1219
    .line 1220
    .line 1221
    move-result-object v5

    .line 1222
    iget-object v5, v5, Lnqa;->c:Lycf;

    .line 1223
    .line 1224
    invoke-virtual {v3, v4, v5}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 1225
    .line 1226
    .line 1227
    move-result-object v3

    .line 1228
    sget-object v4, Liow;->c:Lj$/time/Duration;

    .line 1229
    .line 1230
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 1231
    .line 1232
    .line 1233
    move-result-object v5

    .line 1234
    iget-object v5, v5, Lnqa;->c:Lycf;

    .line 1235
    .line 1236
    invoke-virtual {v3, v4, v5}, Lorm;->u(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;

    .line 1237
    .line 1238
    .line 1239
    move-result-object v3

    .line 1240
    new-instance v4, Lfnv;

    .line 1241
    .line 1242
    const/16 v5, 0xf

    .line 1243
    .line 1244
    invoke-direct {v4, v2, v0, v5}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1245
    .line 1246
    .line 1247
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 1248
    .line 1249
    .line 1250
    move-result-object v0

    .line 1251
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 1252
    .line 1253
    invoke-virtual {v3, v4, v0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 1254
    .line 1255
    .line 1256
    move-result-object v0

    .line 1257
    new-instance v3, Lgtn;

    .line 1258
    .line 1259
    const/16 v4, 0x11

    .line 1260
    .line 1261
    invoke-direct {v3, v2, v4}, Lgtn;-><init>(Ljava/lang/Object;I)V

    .line 1262
    .line 1263
    .line 1264
    sget-object v2, Lyav;->a:Lyav;

    .line 1265
    .line 1266
    const-class v4, Ljava/lang/Throwable;

    .line 1267
    .line 1268
    invoke-virtual {v0, v4, v3, v2}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 1269
    .line 1270
    .line 1271
    move-result-object v0

    .line 1272
    iget-object v3, v1, Liow;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 1273
    .line 1274
    invoke-virtual {v3, v0}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1275
    .line 1276
    .line 1277
    move-result-object v3

    .line 1278
    check-cast v3, Lorm;

    .line 1279
    .line 1280
    const/4 v12, 0x0

    .line 1281
    if-eqz v3, :cond_1f

    .line 1282
    .line 1283
    invoke-virtual {v3, v12}, Lybk;->cancel(Z)Z

    .line 1284
    .line 1285
    .line 1286
    :cond_1f
    new-instance v3, Liov;

    .line 1287
    .line 1288
    invoke-direct {v3, v1, v0, v12}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1289
    .line 1290
    .line 1291
    invoke-virtual {v0, v3, v2}, Lybk;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 1292
    .line 1293
    .line 1294
    return-object v0
.end method

.method public final synthetic b()Ljava/util/concurrent/Executor;
    .locals 0

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-object p0, p0, Lnqa;->c:Lycf;

    .line 6
    .line 7
    return-object p0
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-object p0, p0, Liow;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lorm;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    invoke-virtual {p0, v0}, Lybk;->cancel(Z)Z

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Liow;->c()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Liow;->e:Ljava/util/function/Supplier;

    .line 2
    .line 3
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lotf;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Liow;->d:Landroid/content/Context;

    .line 12
    .line 13
    invoke-interface {v0, p0}, Lotf;->s(Landroid/content/Context;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final e()Z
    .locals 0

    .line 1
    sget-object p0, Liox;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final f(Ljava/lang/String;)Z
    .locals 0

    .line 1
    invoke-static {p1}, Liou;->a(Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic g(Lwyx;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
