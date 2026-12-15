.class public final synthetic Lgit;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/libs/trainingcache/replaycache/precomputedfeature/speech/examplestoreservice/SpeechPrecomputedFeatureExampleStoreService;Ljava/io/File;Ljava/lang/String;Labnf;I)V
    .locals 0

    .line 1
    iput p5, p0, Lgit;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgit;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lgit;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lgit;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lgit;->b:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lfni;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;Landroid/graphics/Rect;I)V
    .locals 0

    .line 15
    iput p5, p0, Lgit;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgit;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgit;->d:Ljava/lang/Object;

    iput-object p3, p0, Lgit;->c:Ljava/lang/Object;

    iput-object p4, p0, Lgit;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljao;Lorm;Lorm;Ljal;I)V
    .locals 0

    .line 16
    iput p5, p0, Lgit;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgit;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgit;->c:Ljava/lang/Object;

    iput-object p3, p0, Lgit;->d:Ljava/lang/Object;

    iput-object p4, p0, Lgit;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 17
    iput p5, p0, Lgit;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgit;->a:Ljava/lang/Object;

    iput-object p2, p0, Lgit;->d:Ljava/lang/Object;

    iput-object p3, p0, Lgit;->b:Ljava/lang/Object;

    iput-object p4, p0, Lgit;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Lycb;Lycb;Lycb;I)V
    .locals 0

    .line 18
    iput p5, p0, Lgit;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgit;->a:Ljava/lang/Object;

    iput-object p2, p0, Lgit;->b:Ljava/lang/Object;

    iput-object p3, p0, Lgit;->c:Ljava/lang/Object;

    iput-object p4, p0, Lgit;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljen;Ljava/util/Locale;Ljava/lang/String;Ljqu;I)V
    .locals 0

    .line 19
    iput p5, p0, Lgit;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgit;->a:Ljava/lang/Object;

    iput-object p2, p0, Lgit;->d:Ljava/lang/Object;

    iput-object p3, p0, Lgit;->c:Ljava/lang/Object;

    iput-object p4, p0, Lgit;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Lgit;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x4

    .line 6
    const/4 v4, 0x0

    .line 7
    const/4 v5, 0x1

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    sget-object v0, Lvcf;->a:Lvcf;

    .line 12
    .line 13
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-virtual {v0}, Laawz;->O()V

    .line 18
    .line 19
    .line 20
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 21
    .line 22
    check-cast v1, Lvcf;

    .line 23
    .line 24
    iget-object v2, p0, Lgit;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v2, Lvcg;

    .line 27
    .line 28
    iget-object v4, v2, Lvcg;->d:Ljava/lang/String;

    .line 29
    .line 30
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    iget v6, v1, Lvcf;->b:I

    .line 34
    .line 35
    or-int/2addr v6, v5

    .line 36
    iput v6, v1, Lvcf;->b:I

    .line 37
    .line 38
    iput-object v4, v1, Lvcf;->c:Ljava/lang/String;

    .line 39
    .line 40
    iget-object v1, v2, Lvcg;->a:Ljava/lang/String;

    .line 41
    .line 42
    invoke-virtual {v0, v1}, Laawz;->bg(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object v1, v2, Lvcg;->b:Ljava/lang/String;

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Laawz;->bg(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    iget-object v1, v2, Lvcg;->c:Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {v0, v1}, Laawz;->bg(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v0}, Laawz;->O()V

    .line 56
    .line 57
    .line 58
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 59
    .line 60
    check-cast v1, Lvcf;

    .line 61
    .line 62
    iget v4, v1, Lvcf;->b:I

    .line 63
    .line 64
    or-int/lit8 v4, v4, 0x2

    .line 65
    .line 66
    iput v4, v1, Lvcf;->b:I

    .line 67
    .line 68
    iget-boolean v4, v2, Lvcg;->e:Z

    .line 69
    .line 70
    iput-boolean v4, v1, Lvcf;->d:Z

    .line 71
    .line 72
    invoke-virtual {v0}, Laawz;->O()V

    .line 73
    .line 74
    .line 75
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 76
    .line 77
    check-cast v1, Lvcf;

    .line 78
    .line 79
    iget v4, v1, Lvcf;->b:I

    .line 80
    .line 81
    or-int/lit8 v4, v4, 0x10

    .line 82
    .line 83
    iput v4, v1, Lvcf;->b:I

    .line 84
    .line 85
    iget-boolean v2, v2, Lvcg;->f:Z

    .line 86
    .line 87
    iput-boolean v2, v1, Lvcf;->h:Z

    .line 88
    .line 89
    iget-object v1, p0, Lgit;->b:Ljava/lang/Object;

    .line 90
    .line 91
    iget-object v2, p0, Lgit;->c:Ljava/lang/Object;

    .line 92
    .line 93
    iget-object p0, p0, Lgit;->d:Ljava/lang/Object;

    .line 94
    .line 95
    goto/16 :goto_f

    .line 96
    .line 97
    :pswitch_0
    iget-object v0, p0, Lgit;->d:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 100
    .line 101
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 102
    .line 103
    .line 104
    move-result v1

    .line 105
    if-lez v1, :cond_0

    .line 106
    .line 107
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 108
    .line 109
    .line 110
    :cond_0
    iget-object v1, p0, Lgit;->a:Ljava/lang/Object;

    .line 111
    .line 112
    iget-object v0, p0, Lgit;->b:Ljava/lang/Object;

    .line 113
    .line 114
    move-object v3, v1

    .line 115
    check-cast v3, Lucv;

    .line 116
    .line 117
    iget-object v6, v3, Lucv;->g:Ljava/lang/Object;

    .line 118
    .line 119
    iget-object v7, v3, Lucv;->f:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast v7, Lwrk;

    .line 122
    .line 123
    check-cast v6, Landroid/content/Context;

    .line 124
    .line 125
    invoke-static {v6, v7}, Lvki;->ae(Landroid/content/Context;Lwrk;)Landroid/net/Uri;

    .line 126
    .line 127
    .line 128
    move-result-object v6

    .line 129
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 130
    .line 131
    .line 132
    move-result-object v7

    .line 133
    :goto_0
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    if-eqz v0, :cond_1

    .line 138
    .line 139
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    check-cast v0, Landroid/net/Uri;

    .line 144
    .line 145
    :try_start_0
    move-object v8, v1

    .line 146
    check-cast v8, Lucv;

    .line 147
    .line 148
    iget-object v8, v8, Lucv;->a:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast v8, Lysr;

    .line 151
    .line 152
    invoke-virtual {v8, v0}, Lysr;->l(Landroid/net/Uri;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 153
    .line 154
    .line 155
    goto :goto_1

    .line 156
    :catch_0
    move-exception v0

    .line 157
    new-array v8, v5, [Ljava/lang/Object;

    .line 158
    .line 159
    const-string v9, "ExpirationHandler"

    .line 160
    .line 161
    aput-object v9, v8, v4

    .line 162
    .line 163
    const-string v9, "%s: Failed to release unaccounted file!"

    .line 164
    .line 165
    invoke-static {v0, v9, v8}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    :goto_1
    goto :goto_0

    .line 169
    :cond_1
    iget-object p0, p0, Lgit;->c:Ljava/lang/Object;

    .line 170
    .line 171
    sget v0, Lucy;->a:I

    .line 172
    .line 173
    invoke-virtual {v3, v6, p0}, Lucv;->e(Landroid/net/Uri;Ljava/util/List;)I

    .line 174
    .line 175
    .line 176
    return-object v2

    .line 177
    :pswitch_1
    new-instance v2, Ljava/util/ArrayList;

    .line 178
    .line 179
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 180
    .line 181
    .line 182
    iget-object v0, p0, Lgit;->d:Ljava/lang/Object;

    .line 183
    .line 184
    iget-object v3, p0, Lgit;->c:Ljava/lang/Object;

    .line 185
    .line 186
    :try_start_1
    new-instance v6, Lkjf;

    .line 187
    .line 188
    check-cast v0, Ljava/lang/String;

    .line 189
    .line 190
    invoke-direct {v6, v0, v4}, Lkjf;-><init>(Ljava/lang/String;I)V

    .line 191
    .line 192
    .line 193
    check-cast v3, Ljava/io/File;

    .line 194
    .line 195
    invoke-virtual {v3, v6}, Ljava/io/File;->listFiles(Ljava/io/FilenameFilter;)[Ljava/io/File;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    if-eqz v0, :cond_1c

    .line 200
    .line 201
    new-instance v3, Ljava/util/ArrayList;

    .line 202
    .line 203
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 204
    .line 205
    .line 206
    array-length v6, v0

    .line 207
    move v7, v4

    .line 208
    :goto_2
    if-ge v7, v6, :cond_3

    .line 209
    .line 210
    aget-object v8, v0, v7

    .line 211
    .line 212
    invoke-virtual {v8}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object v9

    .line 216
    invoke-static {v9}, Lcom/google/android/apps/inputmethod/libs/trainingcache/replaycache/precomputedfeature/speech/examplestoreservice/SpeechPrecomputedFeatureExampleStoreService;->b(Ljava/lang/String;)Labnf;

    .line 217
    .line 218
    .line 219
    move-result-object v9

    .line 220
    if-eqz v9, :cond_2

    .line 221
    .line 222
    new-instance v10, Lnyp;

    .line 223
    .line 224
    invoke-direct {v10, v9, v8}, Lnyp;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    invoke-interface {v3, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 228
    .line 229
    .line 230
    :cond_2
    add-int/lit8 v7, v7, 0x1

    .line 231
    .line 232
    goto :goto_2

    .line 233
    :cond_3
    iget-object p0, p0, Lgit;->b:Ljava/lang/Object;

    .line 234
    .line 235
    const/16 v0, 0x11

    .line 236
    .line 237
    if-eqz p0, :cond_4

    .line 238
    .line 239
    :try_start_2
    new-instance v1, Lkdb;

    .line 240
    .line 241
    invoke-direct {v1, v0}, Lkdb;-><init>(I)V

    .line 242
    .line 243
    .line 244
    new-instance v0, Lica;

    .line 245
    .line 246
    const/4 v6, 0x6

    .line 247
    invoke-direct {v0, v6}, Lica;-><init>(I)V

    .line 248
    .line 249
    .line 250
    invoke-static {v1, v0}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    invoke-static {v3, v0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 255
    .line 256
    .line 257
    goto :goto_3

    .line 258
    :cond_4
    new-instance v6, Lkdb;

    .line 259
    .line 260
    invoke-direct {v6, v0}, Lkdb;-><init>(I)V

    .line 261
    .line 262
    .line 263
    new-instance v0, Lica;

    .line 264
    .line 265
    invoke-direct {v0, v1}, Lica;-><init>(I)V

    .line 266
    .line 267
    .line 268
    invoke-static {v6, v0}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 269
    .line 270
    .line 271
    move-result-object v0

    .line 272
    invoke-static {v3, v0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 273
    .line 274
    .line 275
    :goto_3
    new-instance v0, Ljava/util/ArrayList;

    .line 276
    .line 277
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 278
    .line 279
    .line 280
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 281
    .line 282
    .line 283
    move-result-object v1

    .line 284
    :goto_4
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 285
    .line 286
    .line 287
    move-result v3

    .line 288
    if-eqz v3, :cond_9

    .line 289
    .line 290
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v3

    .line 294
    check-cast v3, Lnyp;

    .line 295
    .line 296
    iget-object v6, v3, Lnyp;->a:Ljava/lang/Object;

    .line 297
    .line 298
    if-nez p0, :cond_5

    .line 299
    .line 300
    sget-object v6, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 301
    .line 302
    goto :goto_6

    .line 303
    :cond_5
    move-object v7, v6

    .line 304
    check-cast v7, Labnf;

    .line 305
    .line 306
    iget-wide v7, v7, Labnf;->b:J

    .line 307
    .line 308
    move-object v9, p0

    .line 309
    check-cast v9, Labnf;

    .line 310
    .line 311
    iget-wide v9, v9, Labnf;->b:J

    .line 312
    .line 313
    cmp-long v7, v7, v9

    .line 314
    .line 315
    if-nez v7, :cond_7

    .line 316
    .line 317
    check-cast v6, Labnf;

    .line 318
    .line 319
    iget v6, v6, Labnf;->c:I

    .line 320
    .line 321
    move-object v7, p0

    .line 322
    check-cast v7, Labnf;

    .line 323
    .line 324
    iget v7, v7, Labnf;->c:I

    .line 325
    .line 326
    if-gt v6, v7, :cond_6

    .line 327
    .line 328
    move v6, v5

    .line 329
    goto :goto_5

    .line 330
    :cond_6
    move v6, v4

    .line 331
    :goto_5
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 332
    .line 333
    .line 334
    move-result-object v6

    .line 335
    goto :goto_6

    .line 336
    :cond_7
    ushr-int/lit8 v7, v7, 0x1f

    .line 337
    .line 338
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 339
    .line 340
    .line 341
    move-result-object v6

    .line 342
    :goto_6
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 343
    .line 344
    .line 345
    move-result v6

    .line 346
    if-nez v6, :cond_8

    .line 347
    .line 348
    iget-object v3, v3, Lnyp;->b:Ljava/lang/Object;

    .line 349
    .line 350
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 351
    .line 352
    .line 353
    :cond_8
    goto :goto_4

    .line 354
    :cond_9
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    :goto_7
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 359
    .line 360
    .line 361
    move-result v0

    .line 362
    if-eqz v0, :cond_1c

    .line 363
    .line 364
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 365
    .line 366
    .line 367
    move-result-object v0

    .line 368
    check-cast v0, Ljava/io/File;

    .line 369
    .line 370
    new-instance v1, Ljava/io/FileInputStream;

    .line 371
    .line 372
    invoke-direct {v1, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1

    .line 373
    .line 374
    .line 375
    :try_start_3
    invoke-static {}, Laawt;->a()Laawt;

    .line 376
    .line 377
    .line 378
    move-result-object v0

    .line 379
    sget-object v3, Laejg;->a:Laejg;

    .line 380
    .line 381
    invoke-static {v3, v1, v0}, Laaxe;->w(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    .line 382
    .line 383
    .line 384
    move-result-object v0

    .line 385
    check-cast v0, Laejg;

    .line 386
    .line 387
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 388
    .line 389
    .line 390
    :try_start_4
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1

    .line 391
    .line 392
    .line 393
    goto :goto_7

    .line 394
    :catchall_0
    move-exception v0

    .line 395
    move-object p0, v0

    .line 396
    :try_start_5
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 397
    .line 398
    .line 399
    goto :goto_8

    .line 400
    :catchall_1
    move-exception v0

    .line 401
    :try_start_6
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 402
    .line 403
    .line 404
    :goto_8
    throw p0
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_1

    .line 405
    :catch_1
    move-exception v0

    .line 406
    move-object p0, v0

    .line 407
    move-object v9, p0

    .line 408
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/trainingcache/replaycache/precomputedfeature/speech/examplestoreservice/SpeechPrecomputedFeatureExampleStoreService;->a:Lxhg;

    .line 409
    .line 410
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 411
    .line 412
    .line 413
    move-result-object v3

    .line 414
    const/16 v7, 0xee

    .line 415
    .line 416
    const-string v8, "SpeechPrecomputedFeatureExampleStoreService.java"

    .line 417
    .line 418
    const-string v4, "getSpeechPrecomputedFeatureExamples() : Failed reading pre-computed features."

    .line 419
    .line 420
    const-string v5, "com/google/android/apps/inputmethod/libs/trainingcache/replaycache/precomputedfeature/speech/examplestoreservice/SpeechPrecomputedFeatureExampleStoreService"

    .line 421
    .line 422
    const-string v6, "getSpeechPrecomputedFeatureExamples"

    .line 423
    .line 424
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 425
    .line 426
    .line 427
    return-object v2

    .line 428
    :pswitch_2
    iget-object v0, p0, Lgit;->a:Ljava/lang/Object;

    .line 429
    .line 430
    move-object v1, v0

    .line 431
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;

    .line 432
    .line 433
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->c:Ljava/lang/String;

    .line 434
    .line 435
    iget-object v3, p0, Lgit;->d:Ljava/lang/Object;

    .line 436
    .line 437
    check-cast v3, Ljava/lang/String;

    .line 438
    .line 439
    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 440
    .line 441
    .line 442
    move-result v0

    .line 443
    iget-object v3, p0, Lgit;->b:Ljava/lang/Object;

    .line 444
    .line 445
    if-eqz v0, :cond_c

    .line 446
    .line 447
    :try_start_7
    invoke-static {v3}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 448
    .line 449
    .line 450
    move-result-object v0

    .line 451
    check-cast v0, Lwyx;

    .line 452
    .line 453
    if-nez v0, :cond_b

    .line 454
    .line 455
    sget-object v0, Lxed;->a:Lwyx;
    :try_end_7
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_7 .. :try_end_7} :catch_2

    .line 456
    .line 457
    goto :goto_9

    .line 458
    :catch_2
    move-exception v0

    .line 459
    invoke-virtual {v0}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    instance-of v3, v0, Ljey;

    .line 464
    .line 465
    if-eqz v3, :cond_a

    .line 466
    .line 467
    check-cast v0, Ljey;

    .line 468
    .line 469
    invoke-static {v0}, Lkvl;->as(Ljey;)Z

    .line 470
    .line 471
    .line 472
    move-result v3

    .line 473
    if-eqz v3, :cond_a

    .line 474
    .line 475
    invoke-virtual {v1, v0}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->l(Ljey;)V

    .line 476
    .line 477
    .line 478
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 479
    .line 480
    goto :goto_a

    .line 481
    :cond_a
    sget-object v0, Lxed;->a:Lwyx;

    .line 482
    .line 483
    :cond_b
    :goto_9
    iget-object p0, p0, Lgit;->c:Ljava/lang/Object;

    .line 484
    .line 485
    sget-object v3, Lxej;->a:Lxej;

    .line 486
    .line 487
    check-cast p0, Lorm;

    .line 488
    .line 489
    invoke-virtual {p0, v3}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    move-result-object p0

    .line 493
    check-cast p0, Lxaf;

    .line 494
    .line 495
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 496
    .line 497
    .line 498
    move-result-object v0

    .line 499
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    new-instance v3, Lima;

    .line 503
    .line 504
    const/16 v4, 0x13

    .line 505
    .line 506
    invoke-direct {v3, p0, v4}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 507
    .line 508
    .line 509
    invoke-interface {v0, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 510
    .line 511
    .line 512
    move-result-object p0

    .line 513
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 514
    .line 515
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 516
    .line 517
    .line 518
    move-result-object p0

    .line 519
    check-cast p0, Lwyx;

    .line 520
    .line 521
    invoke-virtual {v1, p0}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->k(Lwyx;)V

    .line 522
    .line 523
    .line 524
    iput-object v2, v1, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->b:Lycb;

    .line 525
    .line 526
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 527
    .line 528
    :goto_a
    move-object v2, p0

    .line 529
    return-object v2

    .line 530
    :cond_c
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard;->a:Lxhg;

    .line 531
    .line 532
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 533
    .line 534
    .line 535
    move-result-object p0

    .line 536
    check-cast p0, Lxhd;

    .line 537
    .line 538
    const/16 v0, 0x2c4

    .line 539
    .line 540
    const-string v1, "EmojiKitchenBrowseSearchKeyboard.java"

    .line 541
    .line 542
    const-string v2, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseSearchKeyboard"

    .line 543
    .line 544
    const-string v3, "updateEmojiSearchResultsForQuery"

    .line 545
    .line 546
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 547
    .line 548
    .line 549
    move-result-object p0

    .line 550
    check-cast p0, Lxhd;

    .line 551
    .line 552
    const-string v0, "Search query has changed during search. Ignoring search results."

    .line 553
    .line 554
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 555
    .line 556
    .line 557
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 558
    .line 559
    return-object v2

    .line 560
    :pswitch_3
    iget-object v0, p0, Lgit;->b:Ljava/lang/Object;

    .line 561
    .line 562
    sget-object v1, Ljqu;->d:Ljqu;

    .line 563
    .line 564
    invoke-static {v0, v1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 565
    .line 566
    .line 567
    move-result-object v0

    .line 568
    iget-object v1, p0, Lgit;->a:Ljava/lang/Object;

    .line 569
    .line 570
    iget-object v2, p0, Lgit;->d:Ljava/lang/Object;

    .line 571
    .line 572
    check-cast v2, Ljava/util/Locale;

    .line 573
    .line 574
    check-cast v1, Ljen;

    .line 575
    .line 576
    invoke-virtual {v1, v2, v0}, Ljen;->a(Ljava/util/Locale;Lxaf;)Lwyx;

    .line 577
    .line 578
    .line 579
    move-result-object v0

    .line 580
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 581
    .line 582
    .line 583
    move-result v1

    .line 584
    if-eqz v1, :cond_d

    .line 585
    .line 586
    sget-object v2, Lxej;->a:Lxej;

    .line 587
    .line 588
    return-object v2

    .line 589
    :cond_d
    new-instance v1, Lxad;

    .line 590
    .line 591
    invoke-direct {v1}, Lxad;-><init>()V

    .line 592
    .line 593
    .line 594
    move-object v2, v0

    .line 595
    check-cast v2, Lxed;

    .line 596
    .line 597
    iget v2, v2, Lxed;->d:I

    .line 598
    .line 599
    move v5, v4

    .line 600
    :goto_b
    if-ge v5, v2, :cond_14

    .line 601
    .line 602
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 603
    .line 604
    .line 605
    move-result-object v6

    .line 606
    check-cast v6, Ljem;

    .line 607
    .line 608
    iget-object v7, v6, Ljem;->c:Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;

    .line 609
    .line 610
    if-eqz v7, :cond_13

    .line 611
    .line 612
    iget-object v8, p0, Lgit;->c:Ljava/lang/Object;

    .line 613
    .line 614
    move-object v9, v8

    .line 615
    check-cast v9, Ljava/lang/String;

    .line 616
    .line 617
    invoke-virtual {v9}, Ljava/lang/String;->isEmpty()Z

    .line 618
    .line 619
    .line 620
    move-result v9

    .line 621
    if-eqz v9, :cond_e

    .line 622
    .line 623
    sget-object v7, Lxed;->a:Lwyx;

    .line 624
    .line 625
    goto :goto_d

    .line 626
    :cond_e
    iget-object v9, v7, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;->a:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 627
    .line 628
    invoke-virtual {v9}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 629
    .line 630
    .line 631
    move-result-object v10

    .line 632
    invoke-virtual {v10}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->lock()V

    .line 633
    .line 634
    .line 635
    :try_start_8
    iget-object v10, v7, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;->b:Lnjw;

    .line 636
    .line 637
    invoke-virtual {v10}, Lnjw;->d()Z

    .line 638
    .line 639
    .line 640
    move-result v11

    .line 641
    if-eqz v11, :cond_f

    .line 642
    .line 643
    sget-object v7, Lxed;->a:Lwyx;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 644
    .line 645
    invoke-virtual {v9}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 646
    .line 647
    .line 648
    move-result-object v8

    .line 649
    invoke-virtual {v8}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 650
    .line 651
    .line 652
    goto :goto_d

    .line 653
    :cond_f
    :try_start_9
    invoke-virtual {v10}, Lnjw;->a()J

    .line 654
    .line 655
    .line 656
    move-result-wide v10

    .line 657
    check-cast v8, Ljava/lang/String;

    .line 658
    .line 659
    invoke-static {v10, v11, v8}, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;->nativeGetViolatedLabels(JLjava/lang/String;)[I

    .line 660
    .line 661
    .line 662
    move-result-object v7
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 663
    invoke-virtual {v9}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 664
    .line 665
    .line 666
    move-result-object v8

    .line 667
    invoke-virtual {v8}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 668
    .line 669
    .line 670
    new-instance v8, Lwys;

    .line 671
    .line 672
    invoke-direct {v8, v3}, Lwym;-><init>(I)V

    .line 673
    .line 674
    .line 675
    array-length v9, v7

    .line 676
    move v10, v4

    .line 677
    :goto_c
    if-ge v10, v9, :cond_11

    .line 678
    .line 679
    aget v11, v7, v10

    .line 680
    .line 681
    invoke-static {v11}, Lywt;->b(I)Lywt;

    .line 682
    .line 683
    .line 684
    move-result-object v11

    .line 685
    if-eqz v11, :cond_10

    .line 686
    .line 687
    invoke-virtual {v8, v11}, Lwys;->h(Ljava/lang/Object;)V

    .line 688
    .line 689
    .line 690
    :cond_10
    add-int/lit8 v10, v10, 0x1

    .line 691
    .line 692
    goto :goto_c

    .line 693
    :cond_11
    invoke-virtual {v8}, Lwys;->g()Lwyx;

    .line 694
    .line 695
    .line 696
    move-result-object v7

    .line 697
    :goto_d
    move v8, v4

    .line 698
    :goto_e
    move-object v9, v7

    .line 699
    check-cast v9, Lxed;

    .line 700
    .line 701
    iget v9, v9, Lxed;->d:I

    .line 702
    .line 703
    if-ge v8, v9, :cond_13

    .line 704
    .line 705
    invoke-interface {v7, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 706
    .line 707
    .line 708
    move-result-object v9

    .line 709
    check-cast v9, Lywt;

    .line 710
    .line 711
    if-eqz v9, :cond_12

    .line 712
    .line 713
    iget-object v10, v6, Ljem;->d:Lwze;

    .line 714
    .line 715
    invoke-virtual {v10, v9}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 716
    .line 717
    .line 718
    move-result-object v9

    .line 719
    check-cast v9, Lxaf;

    .line 720
    .line 721
    if-eqz v9, :cond_12

    .line 722
    .line 723
    invoke-virtual {v1, v9}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 724
    .line 725
    .line 726
    :cond_12
    add-int/lit8 v8, v8, 0x1

    .line 727
    .line 728
    goto :goto_e

    .line 729
    :cond_13
    add-int/lit8 v5, v5, 0x1

    .line 730
    .line 731
    goto/16 :goto_b

    .line 732
    .line 733
    :catchall_2
    move-exception v0

    .line 734
    move-object p0, v0

    .line 735
    iget-object v0, v7, Lcom/google/android/apps/inputmethod/libs/search/emoji/blocklist/SafetyViolationCheckerJni;->a:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 736
    .line 737
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 738
    .line 739
    .line 740
    move-result-object v0

    .line 741
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 742
    .line 743
    .line 744
    throw p0

    .line 745
    :cond_14
    invoke-virtual {v1}, Lxad;->g()Lxaf;

    .line 746
    .line 747
    .line 748
    move-result-object v2

    .line 749
    return-object v2

    .line 750
    :pswitch_4
    iget-object v0, p0, Lgit;->c:Ljava/lang/Object;

    .line 751
    .line 752
    sget-object v2, Lwpr;->a:Lwpr;

    .line 753
    .line 754
    check-cast v0, Lorm;

    .line 755
    .line 756
    invoke-virtual {v0, v2}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 757
    .line 758
    .line 759
    move-result-object v0

    .line 760
    check-cast v0, Lwrk;

    .line 761
    .line 762
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 763
    .line 764
    .line 765
    move-result v2

    .line 766
    if-nez v2, :cond_15

    .line 767
    .line 768
    sget-object v2, Lxed;->a:Lwyx;

    .line 769
    .line 770
    return-object v2

    .line 771
    :cond_15
    iget-object v2, p0, Lgit;->a:Ljava/lang/Object;

    .line 772
    .line 773
    iget-object v4, p0, Lgit;->d:Ljava/lang/Object;

    .line 774
    .line 775
    iget-object p0, p0, Lgit;->b:Ljava/lang/Object;

    .line 776
    .line 777
    sget-object v5, Lxed;->a:Lwyx;

    .line 778
    .line 779
    check-cast v4, Lorm;

    .line 780
    .line 781
    invoke-virtual {v4, v5}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 782
    .line 783
    .line 784
    move-result-object v4

    .line 785
    check-cast v4, Lwyx;

    .line 786
    .line 787
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 788
    .line 789
    .line 790
    move-result-object v4

    .line 791
    check-cast p0, Ljao;

    .line 792
    .line 793
    iget-object p0, p0, Ljao;->b:Loee;

    .line 794
    .line 795
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 796
    .line 797
    .line 798
    new-instance v5, Livj;

    .line 799
    .line 800
    const/4 v6, 0x7

    .line 801
    invoke-direct {v5, p0, v6}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 802
    .line 803
    .line 804
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 805
    .line 806
    .line 807
    move-result-object p0

    .line 808
    invoke-interface {p0}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 809
    .line 810
    .line 811
    move-result-object p0

    .line 812
    new-instance v4, Lima;

    .line 813
    .line 814
    const/16 v5, 0xc

    .line 815
    .line 816
    invoke-direct {v4, v0, v5}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 817
    .line 818
    .line 819
    invoke-interface {p0, v4}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 820
    .line 821
    .line 822
    move-result-object p0

    .line 823
    check-cast v2, Ljal;

    .line 824
    .line 825
    iget v0, v2, Ljal;->c:I

    .line 826
    .line 827
    int-to-long v4, v0

    .line 828
    invoke-interface {p0, v4, v5}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 829
    .line 830
    .line 831
    move-result-object p0

    .line 832
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 833
    .line 834
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 835
    .line 836
    .line 837
    move-result-object p0

    .line 838
    check-cast p0, Lwyx;

    .line 839
    .line 840
    new-instance v2, Lwys;

    .line 841
    .line 842
    invoke-direct {v2, v3}, Lwym;-><init>(I)V

    .line 843
    .line 844
    .line 845
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 846
    .line 847
    .line 848
    move-result-object p0

    .line 849
    new-instance v3, Ljae;

    .line 850
    .line 851
    invoke-direct {v3, v1}, Ljae;-><init>(I)V

    .line 852
    .line 853
    .line 854
    invoke-interface {p0, v3}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 855
    .line 856
    .line 857
    move-result-object p0

    .line 858
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 859
    .line 860
    .line 861
    move-result-object p0

    .line 862
    check-cast p0, Ljava/lang/Iterable;

    .line 863
    .line 864
    invoke-virtual {v2, p0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 865
    .line 866
    .line 867
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 868
    .line 869
    .line 870
    move-result-object v2

    .line 871
    return-object v2

    .line 872
    :pswitch_5
    iget-object v0, p0, Lgit;->b:Ljava/lang/Object;

    .line 873
    .line 874
    check-cast v0, Lfni;

    .line 875
    .line 876
    iput-object v2, v0, Lfni;->n:Lycb;

    .line 877
    .line 878
    iget-object v1, v0, Lfni;->f:Lfmg;

    .line 879
    .line 880
    sget-object v3, Lfmg;->a:Lfmg;

    .line 881
    .line 882
    const-string v4, "postToWaitForCursorPositionChange"

    .line 883
    .line 884
    const-string v5, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerUiAlToolbarController"

    .line 885
    .line 886
    const-string v6, "RamblerUiAlToolbarController.java"

    .line 887
    .line 888
    if-ne v1, v3, :cond_17

    .line 889
    .line 890
    iget-object v1, p0, Lgit;->c:Ljava/lang/Object;

    .line 891
    .line 892
    iget-object v3, p0, Lgit;->d:Ljava/lang/Object;

    .line 893
    .line 894
    sget-object v7, Lmsb;->q:Lomh;

    .line 895
    .line 896
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 897
    .line 898
    .line 899
    move-result-object v7

    .line 900
    check-cast v7, Ljava/lang/Boolean;

    .line 901
    .line 902
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 903
    .line 904
    .line 905
    move-result v7

    .line 906
    if-eqz v7, :cond_16

    .line 907
    .line 908
    move-object v7, v3

    .line 909
    check-cast v7, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;

    .line 910
    .line 911
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;->c()Z

    .line 912
    .line 913
    .line 914
    move-result v7

    .line 915
    if-eqz v7, :cond_16

    .line 916
    .line 917
    sget-object p0, Lfni;->j:Lxhg;

    .line 918
    .line 919
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 920
    .line 921
    .line 922
    move-result-object p0

    .line 923
    check-cast p0, Lxhd;

    .line 924
    .line 925
    const/16 v0, 0x24b

    .line 926
    .line 927
    invoke-interface {p0, v5, v4, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 928
    .line 929
    .line 930
    move-result-object p0

    .line 931
    check-cast p0, Lxhd;

    .line 932
    .line 933
    const-string v0, "End rambler mode on idling state"

    .line 934
    .line 935
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 936
    .line 937
    .line 938
    check-cast v1, Landroid/view/View;

    .line 939
    .line 940
    invoke-static {v1}, Lfni;->aj(Landroid/view/View;)V

    .line 941
    .line 942
    .line 943
    return-object v2

    .line 944
    :cond_16
    iget-object p0, p0, Lgit;->a:Ljava/lang/Object;

    .line 945
    .line 946
    check-cast v3, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;

    .line 947
    .line 948
    move-object v4, v1

    .line 949
    check-cast v4, Landroid/view/View;

    .line 950
    .line 951
    invoke-virtual {v0, v4, v3}, Lfni;->an(Landroid/view/View;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;)V

    .line 952
    .line 953
    .line 954
    check-cast v1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;

    .line 955
    .line 956
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;->f:Landroid/graphics/Rect;

    .line 957
    .line 958
    check-cast p0, Landroid/graphics/Rect;

    .line 959
    .line 960
    invoke-virtual {v0, v3, p0, v1}, Lfni;->am(Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;Landroid/graphics/Rect;Landroid/graphics/Rect;)V

    .line 961
    .line 962
    .line 963
    return-object v2

    .line 964
    :cond_17
    sget-object p0, Lfni;->j:Lxhg;

    .line 965
    .line 966
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 967
    .line 968
    .line 969
    move-result-object p0

    .line 970
    check-cast p0, Lxhd;

    .line 971
    .line 972
    const/16 v0, 0x254

    .line 973
    .line 974
    invoke-interface {p0, v5, v4, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 975
    .line 976
    .line 977
    move-result-object p0

    .line 978
    check-cast p0, Lxhd;

    .line 979
    .line 980
    const-string v0, "Current state is not idling on the post task end"

    .line 981
    .line 982
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 983
    .line 984
    .line 985
    return-object v2

    .line 986
    :pswitch_6
    sget-object v0, Lgil;->a:Lgil;

    .line 987
    .line 988
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 989
    .line 990
    .line 991
    move-result-object v0

    .line 992
    iget-object v1, p0, Lgit;->a:Ljava/lang/Object;

    .line 993
    .line 994
    sget-object v2, Lgii;->a:Lgii;

    .line 995
    .line 996
    check-cast v1, Lorm;

    .line 997
    .line 998
    invoke-virtual {v1, v2}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 999
    .line 1000
    .line 1001
    move-result-object v1

    .line 1002
    check-cast v1, Lgii;

    .line 1003
    .line 1004
    invoke-virtual {v0}, Laawz;->O()V

    .line 1005
    .line 1006
    .line 1007
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 1008
    .line 1009
    check-cast v2, Lgil;

    .line 1010
    .line 1011
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1012
    .line 1013
    .line 1014
    iput-object v1, v2, Lgil;->d:Lgii;

    .line 1015
    .line 1016
    iget v1, v2, Lgil;->b:I

    .line 1017
    .line 1018
    or-int/lit8 v1, v1, 0x2

    .line 1019
    .line 1020
    iput v1, v2, Lgil;->b:I

    .line 1021
    .line 1022
    iget-object v1, p0, Lgit;->b:Ljava/lang/Object;

    .line 1023
    .line 1024
    sget-object v2, Lgik;->a:Lgik;

    .line 1025
    .line 1026
    check-cast v1, Lorm;

    .line 1027
    .line 1028
    invoke-virtual {v1, v2}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1029
    .line 1030
    .line 1031
    move-result-object v1

    .line 1032
    check-cast v1, Lgik;

    .line 1033
    .line 1034
    invoke-virtual {v0}, Laawz;->O()V

    .line 1035
    .line 1036
    .line 1037
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 1038
    .line 1039
    check-cast v2, Lgil;

    .line 1040
    .line 1041
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1042
    .line 1043
    .line 1044
    iput-object v1, v2, Lgil;->e:Lgik;

    .line 1045
    .line 1046
    iget v1, v2, Lgil;->b:I

    .line 1047
    .line 1048
    or-int/2addr v1, v3

    .line 1049
    iput v1, v2, Lgil;->b:I

    .line 1050
    .line 1051
    iget-object v1, p0, Lgit;->c:Ljava/lang/Object;

    .line 1052
    .line 1053
    sget-object v2, Lgim;->a:Lgim;

    .line 1054
    .line 1055
    check-cast v1, Lorm;

    .line 1056
    .line 1057
    invoke-virtual {v1, v2}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1058
    .line 1059
    .line 1060
    move-result-object v1

    .line 1061
    check-cast v1, Lgim;

    .line 1062
    .line 1063
    invoke-virtual {v0}, Laawz;->O()V

    .line 1064
    .line 1065
    .line 1066
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 1067
    .line 1068
    check-cast v2, Lgil;

    .line 1069
    .line 1070
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1071
    .line 1072
    .line 1073
    iput-object v1, v2, Lgil;->c:Lgim;

    .line 1074
    .line 1075
    iget v1, v2, Lgil;->b:I

    .line 1076
    .line 1077
    or-int/2addr v1, v5

    .line 1078
    iput v1, v2, Lgil;->b:I

    .line 1079
    .line 1080
    new-instance v1, Ljava/util/ArrayList;

    .line 1081
    .line 1082
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 1083
    .line 1084
    .line 1085
    iget-object p0, p0, Lgit;->d:Ljava/lang/Object;

    .line 1086
    .line 1087
    check-cast p0, Lorm;

    .line 1088
    .line 1089
    invoke-virtual {p0, v1}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1090
    .line 1091
    .line 1092
    move-result-object p0

    .line 1093
    check-cast p0, Ljava/lang/Iterable;

    .line 1094
    .line 1095
    invoke-virtual {v0}, Laawz;->O()V

    .line 1096
    .line 1097
    .line 1098
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 1099
    .line 1100
    check-cast v1, Lgil;

    .line 1101
    .line 1102
    iget-object v2, v1, Lgil;->f:Laaxu;

    .line 1103
    .line 1104
    invoke-interface {v2}, Laaxu;->c()Z

    .line 1105
    .line 1106
    .line 1107
    move-result v3

    .line 1108
    if-nez v3, :cond_18

    .line 1109
    .line 1110
    invoke-static {v2}, Laaxe;->E(Laaxu;)Laaxu;

    .line 1111
    .line 1112
    .line 1113
    move-result-object v2

    .line 1114
    iput-object v2, v1, Lgil;->f:Laaxu;

    .line 1115
    .line 1116
    :cond_18
    iget-object v1, v1, Lgil;->f:Laaxu;

    .line 1117
    .line 1118
    invoke-static {p0, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1119
    .line 1120
    .line 1121
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1122
    .line 1123
    .line 1124
    move-result-object p0

    .line 1125
    move-object v2, p0

    .line 1126
    check-cast v2, Lgil;

    .line 1127
    .line 1128
    return-object v2

    .line 1129
    :goto_f
    :try_start_a
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 1130
    .line 1131
    .line 1132
    move-result-object v1

    .line 1133
    check-cast v1, Lwrk;

    .line 1134
    .line 1135
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 1136
    .line 1137
    .line 1138
    move-result v4

    .line 1139
    if-eqz v4, :cond_19

    .line 1140
    .line 1141
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 1142
    .line 1143
    .line 1144
    move-result-object v1

    .line 1145
    check-cast v1, Ljava/lang/String;

    .line 1146
    .line 1147
    invoke-virtual {v0}, Laawz;->O()V

    .line 1148
    .line 1149
    .line 1150
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 1151
    .line 1152
    check-cast v4, Lvcf;

    .line 1153
    .line 1154
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1155
    .line 1156
    .line 1157
    iget v5, v4, Lvcf;->b:I

    .line 1158
    .line 1159
    or-int/lit8 v5, v5, 0x8

    .line 1160
    .line 1161
    iput v5, v4, Lvcf;->b:I

    .line 1162
    .line 1163
    iput-object v1, v4, Lvcf;->f:Ljava/lang/String;
    :try_end_a
    .catch Ljava/lang/Exception; {:try_start_a .. :try_end_a} :catch_3

    .line 1164
    .line 1165
    :catch_3
    :cond_19
    :try_start_b
    invoke-static {v2}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 1166
    .line 1167
    .line 1168
    move-result-object v1

    .line 1169
    check-cast v1, Ljava/util/List;

    .line 1170
    .line 1171
    invoke-virtual {v0}, Laawz;->O()V

    .line 1172
    .line 1173
    .line 1174
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 1175
    .line 1176
    check-cast v2, Lvcf;

    .line 1177
    .line 1178
    iget-object v4, v2, Lvcf;->g:Laaxl;

    .line 1179
    .line 1180
    invoke-interface {v4}, Laaxl;->c()Z

    .line 1181
    .line 1182
    .line 1183
    move-result v5

    .line 1184
    if-nez v5, :cond_1a

    .line 1185
    .line 1186
    invoke-static {v4}, Laaxe;->C(Laaxl;)Laaxl;

    .line 1187
    .line 1188
    .line 1189
    move-result-object v4

    .line 1190
    iput-object v4, v2, Lvcf;->g:Laaxl;

    .line 1191
    .line 1192
    :cond_1a
    iget-object v2, v2, Lvcf;->g:Laaxl;

    .line 1193
    .line 1194
    invoke-static {v1, v2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V
    :try_end_b
    .catch Ljava/lang/Exception; {:try_start_b .. :try_end_b} :catch_4

    .line 1195
    .line 1196
    .line 1197
    :catch_4
    :try_start_c
    invoke-static {p0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 1198
    .line 1199
    .line 1200
    move-result-object p0

    .line 1201
    check-cast p0, Lwrk;

    .line 1202
    .line 1203
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 1204
    .line 1205
    .line 1206
    move-result v1

    .line 1207
    if-eqz v1, :cond_1b

    .line 1208
    .line 1209
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 1210
    .line 1211
    .line 1212
    move-result-object p0

    .line 1213
    check-cast p0, Ljava/lang/String;

    .line 1214
    .line 1215
    invoke-virtual {v0}, Laawz;->O()V

    .line 1216
    .line 1217
    .line 1218
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 1219
    .line 1220
    check-cast v1, Lvcf;

    .line 1221
    .line 1222
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1223
    .line 1224
    .line 1225
    iget v2, v1, Lvcf;->b:I

    .line 1226
    .line 1227
    or-int/2addr v2, v3

    .line 1228
    iput v2, v1, Lvcf;->b:I

    .line 1229
    .line 1230
    iput-object p0, v1, Lvcf;->e:Ljava/lang/String;
    :try_end_c
    .catch Ljava/lang/Exception; {:try_start_c .. :try_end_c} :catch_5

    .line 1231
    .line 1232
    :catch_5
    :cond_1b
    sget-object p0, Lvbz;->a:Lvbz;

    .line 1233
    .line 1234
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 1235
    .line 1236
    .line 1237
    move-result-object p0

    .line 1238
    check-cast p0, Laaxb;

    .line 1239
    .line 1240
    sget-object v1, Lvcf;->j:Laegx;

    .line 1241
    .line 1242
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1243
    .line 1244
    .line 1245
    move-result-object v0

    .line 1246
    check-cast v0, Lvcf;

    .line 1247
    .line 1248
    invoke-virtual {p0, v1, v0}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 1249
    .line 1250
    .line 1251
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 1252
    .line 1253
    .line 1254
    move-result-object p0

    .line 1255
    move-object v2, p0

    .line 1256
    check-cast v2, Lvbz;

    .line 1257
    .line 1258
    :cond_1c
    return-object v2

    .line 1259
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
