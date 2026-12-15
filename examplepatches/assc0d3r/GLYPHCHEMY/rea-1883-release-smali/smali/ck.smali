.class public Lck;
.super Laf;
.source "PG"


# instance fields
.field private o:Lcm;


# direct methods
.method public constructor <init>()V
    .locals 4

    .line 1
    invoke-direct {p0}, Laf;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lmr;->R()Lckq;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    new-instance v1, Lci;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-direct {v1, p0, v2}, Lci;-><init>(Lck;I)V

    .line 12
    .line 13
    .line 14
    const-string v3, "androidx:appcompat"

    .line 15
    .line 16
    invoke-virtual {v0, v3, v1}, Lckq;->b(Ljava/lang/String;Lcko;)V

    .line 17
    .line 18
    .line 19
    new-instance v0, Lcj;

    .line 20
    .line 21
    invoke-direct {v0, p0, v2}, Lcj;-><init>(Lck;I)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, v0}, Lmr;->jh(Lnj;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final addContentView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lmr;->jj()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-virtual {p0, p1, p2}, Lcm;->d(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method protected attachBaseContext(Landroid/content/Context;)V
    .locals 11

    .line 1
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    move-object v1, v0

    .line 6
    check-cast v1, Lda;

    .line 7
    .line 8
    const/4 v7, 0x1

    .line 9
    iput-boolean v7, v1, Lda;->D:Z

    .line 10
    .line 11
    invoke-virtual {v1}, Lda;->q()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    invoke-virtual {v1, p1, v0}, Lda;->r(Landroid/content/Context;I)I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    invoke-static {p1}, Lda;->n(Landroid/content/Context;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    const/4 v8, 0x0

    .line 24
    if-eqz v0, :cond_8

    .line 25
    .line 26
    invoke-static {p1}, Lcm;->n(Landroid/content/Context;)Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_8

    .line 31
    .line 32
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 33
    .line 34
    const/16 v2, 0x21

    .line 35
    .line 36
    if-lt v0, v2, :cond_0

    .line 37
    .line 38
    sget-boolean v0, Lcm;->e:Z

    .line 39
    .line 40
    if-nez v0, :cond_8

    .line 41
    .line 42
    sget-object v0, Lcm;->a:Lcl;

    .line 43
    .line 44
    new-instance v2, Lan;

    .line 45
    .line 46
    const/4 v4, 0x2

    .line 47
    invoke-direct {v2, p1, v4}, Lan;-><init>(Ljava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v0, v2}, Lcl;->execute(Ljava/lang/Runnable;)V

    .line 51
    .line 52
    .line 53
    goto/16 :goto_4

    .line 54
    .line 55
    :cond_0
    sget-object v2, Lcm;->h:Ljava/lang/Object;

    .line 56
    .line 57
    monitor-enter v2

    .line 58
    :try_start_0
    sget-object v0, Lcm;->c:Lblt;

    .line 59
    .line 60
    if-nez v0, :cond_3

    .line 61
    .line 62
    sget-object v0, Lcm;->d:Lblt;

    .line 63
    .line 64
    if-nez v0, :cond_1

    .line 65
    .line 66
    invoke-static {p1}, Lbju;->a(Landroid/content/Context;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    invoke-static {v0}, Lblt;->c(Ljava/lang/String;)Lblt;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    sput-object v0, Lcm;->d:Lblt;

    .line 75
    .line 76
    :cond_1
    sget-object v0, Lcm;->d:Lblt;

    .line 77
    .line 78
    invoke-virtual {v0}, Lblt;->h()Z

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    if-eqz v0, :cond_2

    .line 83
    .line 84
    monitor-exit v2

    .line 85
    goto/16 :goto_4

    .line 86
    .line 87
    :cond_2
    sget-object v0, Lcm;->d:Lblt;

    .line 88
    .line 89
    sput-object v0, Lcm;->c:Lblt;

    .line 90
    .line 91
    goto/16 :goto_2

    .line 92
    .line 93
    :cond_3
    sget-object v4, Lcm;->d:Lblt;

    .line 94
    .line 95
    invoke-virtual {v0, v4}, Lblt;->equals(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    if-nez v0, :cond_7

    .line 100
    .line 101
    sget-object v0, Lcm;->c:Lblt;

    .line 102
    .line 103
    sput-object v0, Lcm;->d:Lblt;

    .line 104
    .line 105
    invoke-virtual {v0}, Lblt;->f()Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    sget-object v4, Lbju;->a:Ljava/lang/Object;

    .line 110
    .line 111
    monitor-enter v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 112
    :try_start_1
    const-string v5, ""

    .line 113
    .line 114
    invoke-virtual {v0, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v5

    .line 118
    if-eqz v5, :cond_4

    .line 119
    .line 120
    const-string v0, "android.support.v7.app.AppCompatDelegate.application_locales_record_file"

    .line 121
    .line 122
    invoke-virtual {p1, v0}, Landroid/content/Context;->deleteFile(Ljava/lang/String;)Z

    .line 123
    .line 124
    .line 125
    monitor-exit v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 126
    goto :goto_2

    .line 127
    :cond_4
    const/4 v5, 0x0

    .line 128
    :try_start_2
    const-string v6, "android.support.v7.app.AppCompatDelegate.application_locales_record_file"

    .line 129
    .line 130
    invoke-virtual {p1, v6, v5}, Landroid/content/Context;->openFileOutput(Ljava/lang/String;I)Ljava/io/FileOutputStream;

    .line 131
    .line 132
    .line 133
    move-result-object v5
    :try_end_2
    .catch Ljava/io/FileNotFoundException; {:try_start_2 .. :try_end_2} :catch_3
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 134
    :try_start_3
    invoke-static {}, Landroid/util/Xml;->newSerializer()Lorg/xmlpull/v1/XmlSerializer;

    .line 135
    .line 136
    .line 137
    move-result-object v6
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 138
    :try_start_4
    invoke-interface {v6, v5, v8}, Lorg/xmlpull/v1/XmlSerializer;->setOutput(Ljava/io/OutputStream;Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    const-string v9, "UTF-8"

    .line 142
    .line 143
    sget-object v10, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 144
    .line 145
    invoke-interface {v6, v9, v10}, Lorg/xmlpull/v1/XmlSerializer;->startDocument(Ljava/lang/String;Ljava/lang/Boolean;)V

    .line 146
    .line 147
    .line 148
    const-string v9, "locales"

    .line 149
    .line 150
    invoke-interface {v6, v8, v9}, Lorg/xmlpull/v1/XmlSerializer;->startTag(Ljava/lang/String;Ljava/lang/String;)Lorg/xmlpull/v1/XmlSerializer;

    .line 151
    .line 152
    .line 153
    const-string v9, "application_locales"

    .line 154
    .line 155
    invoke-interface {v6, v8, v9, v0}, Lorg/xmlpull/v1/XmlSerializer;->attribute(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lorg/xmlpull/v1/XmlSerializer;

    .line 156
    .line 157
    .line 158
    const-string v0, "locales"

    .line 159
    .line 160
    invoke-interface {v6, v8, v0}, Lorg/xmlpull/v1/XmlSerializer;->endTag(Ljava/lang/String;Ljava/lang/String;)Lorg/xmlpull/v1/XmlSerializer;

    .line 161
    .line 162
    .line 163
    invoke-interface {v6}, Lorg/xmlpull/v1/XmlSerializer;->endDocument()V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 164
    .line 165
    .line 166
    if-eqz v5, :cond_5

    .line 167
    .line 168
    goto :goto_0

    .line 169
    :catch_0
    move-exception v0

    .line 170
    :try_start_5
    const-string v6, "AppLocalesStorageHelper"

    .line 171
    .line 172
    const-string v9, "Storing App Locales : Failed to persist app-locales in storage "

    .line 173
    .line 174
    invoke-static {v6, v9, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 175
    .line 176
    .line 177
    if-eqz v5, :cond_5

    .line 178
    .line 179
    :goto_0
    :try_start_6
    invoke-virtual {v5}, Ljava/io/FileOutputStream;->close()V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_1
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 180
    .line 181
    .line 182
    :catch_1
    :cond_5
    :try_start_7
    monitor-exit v4
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 183
    goto :goto_2

    .line 184
    :catchall_0
    move-exception v0

    .line 185
    move-object p0, v0

    .line 186
    if-eqz v5, :cond_6

    .line 187
    .line 188
    :try_start_8
    invoke-virtual {v5}, Ljava/io/FileOutputStream;->close()V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_2
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 189
    .line 190
    .line 191
    :catch_2
    :cond_6
    :try_start_9
    throw p0

    .line 192
    :catch_3
    const-string v0, "AppLocalesStorageHelper"

    .line 193
    .line 194
    const-string v6, "Storing App Locales : FileNotFoundException: Cannot open file %s for writing "

    .line 195
    .line 196
    new-array v9, v7, [Ljava/lang/Object;

    .line 197
    .line 198
    const-string v10, "android.support.v7.app.AppCompatDelegate.application_locales_record_file"

    .line 199
    .line 200
    aput-object v10, v9, v5

    .line 201
    .line 202
    invoke-static {v6, v9}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v5

    .line 206
    invoke-static {v0, v5}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 207
    .line 208
    .line 209
    monitor-exit v4

    .line 210
    goto :goto_2

    .line 211
    :goto_1
    monitor-exit v4
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 212
    :try_start_a
    throw p0

    .line 213
    :catchall_1
    move-exception v0

    .line 214
    move-object p0, v0

    .line 215
    goto :goto_1

    .line 216
    :cond_7
    :goto_2
    monitor-exit v2

    .line 217
    goto :goto_4

    .line 218
    :goto_3
    monitor-exit v2
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 219
    throw p0

    .line 220
    :catchall_2
    move-exception v0

    .line 221
    move-object p0, v0

    .line 222
    goto :goto_3

    .line 223
    :cond_8
    :goto_4
    invoke-virtual {v1, p1}, Lda;->w(Landroid/content/Context;)Lblt;

    .line 224
    .line 225
    .line 226
    move-result-object v4

    .line 227
    instance-of v0, p1, Landroid/view/ContextThemeWrapper;

    .line 228
    .line 229
    if-eqz v0, :cond_9

    .line 230
    .line 231
    const/4 v5, 0x0

    .line 232
    const/4 v6, 0x0

    .line 233
    move-object v2, p1

    .line 234
    invoke-virtual/range {v1 .. v6}, Lda;->t(Landroid/content/Context;ILblt;Landroid/content/res/Configuration;Z)Landroid/content/res/Configuration;

    .line 235
    .line 236
    .line 237
    move-result-object p1

    .line 238
    :try_start_b
    move-object v0, v2

    .line 239
    check-cast v0, Landroid/view/ContextThemeWrapper;

    .line 240
    .line 241
    invoke-virtual {v0, p1}, Landroid/view/ContextThemeWrapper;->applyOverrideConfiguration(Landroid/content/res/Configuration;)V
    :try_end_b
    .catch Ljava/lang/IllegalStateException; {:try_start_b .. :try_end_b} :catch_4

    .line 242
    .line 243
    .line 244
    goto/16 :goto_b

    .line 245
    .line 246
    :cond_9
    move-object v2, p1

    .line 247
    :catch_4
    nop

    .line 248
    instance-of p1, v2, Lof;

    .line 249
    .line 250
    if-eqz p1, :cond_a

    .line 251
    .line 252
    const/4 v5, 0x0

    .line 253
    const/4 v6, 0x0

    .line 254
    invoke-virtual/range {v1 .. v6}, Lda;->t(Landroid/content/Context;ILblt;Landroid/content/res/Configuration;Z)Landroid/content/res/Configuration;

    .line 255
    .line 256
    .line 257
    move-result-object p1

    .line 258
    :try_start_c
    move-object v0, v2

    .line 259
    check-cast v0, Lof;

    .line 260
    .line 261
    invoke-virtual {v0, p1}, Lof;->a(Landroid/content/res/Configuration;)V
    :try_end_c
    .catch Ljava/lang/IllegalStateException; {:try_start_c .. :try_end_c} :catch_5

    .line 262
    .line 263
    .line 264
    goto/16 :goto_b

    .line 265
    .line 266
    :catch_5
    :cond_a
    sget-boolean p1, Lda;->i:Z

    .line 267
    .line 268
    if-eqz p1, :cond_26

    .line 269
    .line 270
    new-instance p1, Landroid/content/res/Configuration;

    .line 271
    .line 272
    invoke-direct {p1}, Landroid/content/res/Configuration;-><init>()V

    .line 273
    .line 274
    .line 275
    const/4 v0, -0x1

    .line 276
    iput v0, p1, Landroid/content/res/Configuration;->uiMode:I

    .line 277
    .line 278
    const/4 v0, 0x0

    .line 279
    iput v0, p1, Landroid/content/res/Configuration;->fontScale:F

    .line 280
    .line 281
    invoke-virtual {v2, p1}, Landroid/content/Context;->createConfigurationContext(Landroid/content/res/Configuration;)Landroid/content/Context;

    .line 282
    .line 283
    .line 284
    move-result-object p1

    .line 285
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 286
    .line 287
    .line 288
    move-result-object p1

    .line 289
    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 290
    .line 291
    .line 292
    move-result-object p1

    .line 293
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 294
    .line 295
    .line 296
    move-result-object v5

    .line 297
    invoke-virtual {v5}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 298
    .line 299
    .line 300
    move-result-object v5

    .line 301
    iget v6, v5, Landroid/content/res/Configuration;->uiMode:I

    .line 302
    .line 303
    iput v6, p1, Landroid/content/res/Configuration;->uiMode:I

    .line 304
    .line 305
    invoke-virtual {p1, v5}, Landroid/content/res/Configuration;->equals(Landroid/content/res/Configuration;)Z

    .line 306
    .line 307
    .line 308
    move-result v6

    .line 309
    if-nez v6, :cond_21

    .line 310
    .line 311
    new-instance v6, Landroid/content/res/Configuration;

    .line 312
    .line 313
    invoke-direct {v6}, Landroid/content/res/Configuration;-><init>()V

    .line 314
    .line 315
    .line 316
    iput v0, v6, Landroid/content/res/Configuration;->fontScale:F

    .line 317
    .line 318
    if-eqz v5, :cond_20

    .line 319
    .line 320
    invoke-virtual {p1, v5}, Landroid/content/res/Configuration;->diff(Landroid/content/res/Configuration;)I

    .line 321
    .line 322
    .line 323
    move-result v0

    .line 324
    if-eqz v0, :cond_20

    .line 325
    .line 326
    iget v0, p1, Landroid/content/res/Configuration;->fontScale:F

    .line 327
    .line 328
    iget v9, v5, Landroid/content/res/Configuration;->fontScale:F

    .line 329
    .line 330
    cmpl-float v0, v0, v9

    .line 331
    .line 332
    if-eqz v0, :cond_b

    .line 333
    .line 334
    iget v0, v5, Landroid/content/res/Configuration;->fontScale:F

    .line 335
    .line 336
    iput v0, v6, Landroid/content/res/Configuration;->fontScale:F

    .line 337
    .line 338
    :cond_b
    iget v0, p1, Landroid/content/res/Configuration;->mcc:I

    .line 339
    .line 340
    iget v9, v5, Landroid/content/res/Configuration;->mcc:I

    .line 341
    .line 342
    if-eq v0, v9, :cond_c

    .line 343
    .line 344
    iget v0, v5, Landroid/content/res/Configuration;->mcc:I

    .line 345
    .line 346
    iput v0, v6, Landroid/content/res/Configuration;->mcc:I

    .line 347
    .line 348
    :cond_c
    iget v0, p1, Landroid/content/res/Configuration;->mnc:I

    .line 349
    .line 350
    iget v9, v5, Landroid/content/res/Configuration;->mnc:I

    .line 351
    .line 352
    if-eq v0, v9, :cond_d

    .line 353
    .line 354
    iget v0, v5, Landroid/content/res/Configuration;->mnc:I

    .line 355
    .line 356
    iput v0, v6, Landroid/content/res/Configuration;->mnc:I

    .line 357
    .line 358
    :cond_d
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    invoke-static {v5}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 363
    .line 364
    .line 365
    move-result-object v9

    .line 366
    invoke-static {v0, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;Ljava/lang/Object;)Z

    .line 367
    .line 368
    .line 369
    move-result v0

    .line 370
    if-nez v0, :cond_e

    .line 371
    .line 372
    invoke-static {v6, v9}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;Landroid/os/LocaleList;)V

    .line 373
    .line 374
    .line 375
    iget-object v0, v5, Landroid/content/res/Configuration;->locale:Ljava/util/Locale;

    .line 376
    .line 377
    iput-object v0, v6, Landroid/content/res/Configuration;->locale:Ljava/util/Locale;

    .line 378
    .line 379
    :cond_e
    iget v0, p1, Landroid/content/res/Configuration;->touchscreen:I

    .line 380
    .line 381
    iget v9, v5, Landroid/content/res/Configuration;->touchscreen:I

    .line 382
    .line 383
    if-eq v0, v9, :cond_f

    .line 384
    .line 385
    iget v0, v5, Landroid/content/res/Configuration;->touchscreen:I

    .line 386
    .line 387
    iput v0, v6, Landroid/content/res/Configuration;->touchscreen:I

    .line 388
    .line 389
    :cond_f
    iget v0, p1, Landroid/content/res/Configuration;->keyboard:I

    .line 390
    .line 391
    iget v9, v5, Landroid/content/res/Configuration;->keyboard:I

    .line 392
    .line 393
    if-eq v0, v9, :cond_10

    .line 394
    .line 395
    iget v0, v5, Landroid/content/res/Configuration;->keyboard:I

    .line 396
    .line 397
    iput v0, v6, Landroid/content/res/Configuration;->keyboard:I

    .line 398
    .line 399
    :cond_10
    iget v0, p1, Landroid/content/res/Configuration;->keyboardHidden:I

    .line 400
    .line 401
    iget v9, v5, Landroid/content/res/Configuration;->keyboardHidden:I

    .line 402
    .line 403
    if-eq v0, v9, :cond_11

    .line 404
    .line 405
    iget v0, v5, Landroid/content/res/Configuration;->keyboardHidden:I

    .line 406
    .line 407
    iput v0, v6, Landroid/content/res/Configuration;->keyboardHidden:I

    .line 408
    .line 409
    :cond_11
    iget v0, p1, Landroid/content/res/Configuration;->navigation:I

    .line 410
    .line 411
    iget v9, v5, Landroid/content/res/Configuration;->navigation:I

    .line 412
    .line 413
    if-eq v0, v9, :cond_12

    .line 414
    .line 415
    iget v0, v5, Landroid/content/res/Configuration;->navigation:I

    .line 416
    .line 417
    iput v0, v6, Landroid/content/res/Configuration;->navigation:I

    .line 418
    .line 419
    :cond_12
    iget v0, p1, Landroid/content/res/Configuration;->navigationHidden:I

    .line 420
    .line 421
    iget v9, v5, Landroid/content/res/Configuration;->navigationHidden:I

    .line 422
    .line 423
    if-eq v0, v9, :cond_13

    .line 424
    .line 425
    iget v0, v5, Landroid/content/res/Configuration;->navigationHidden:I

    .line 426
    .line 427
    iput v0, v6, Landroid/content/res/Configuration;->navigationHidden:I

    .line 428
    .line 429
    :cond_13
    iget v0, p1, Landroid/content/res/Configuration;->orientation:I

    .line 430
    .line 431
    iget v9, v5, Landroid/content/res/Configuration;->orientation:I

    .line 432
    .line 433
    if-eq v0, v9, :cond_14

    .line 434
    .line 435
    iget v0, v5, Landroid/content/res/Configuration;->orientation:I

    .line 436
    .line 437
    iput v0, v6, Landroid/content/res/Configuration;->orientation:I

    .line 438
    .line 439
    :cond_14
    iget v0, p1, Landroid/content/res/Configuration;->screenLayout:I

    .line 440
    .line 441
    and-int/lit8 v0, v0, 0xf

    .line 442
    .line 443
    iget v9, v5, Landroid/content/res/Configuration;->screenLayout:I

    .line 444
    .line 445
    and-int/lit8 v9, v9, 0xf

    .line 446
    .line 447
    if-eq v0, v9, :cond_15

    .line 448
    .line 449
    iget v0, v6, Landroid/content/res/Configuration;->screenLayout:I

    .line 450
    .line 451
    iget v9, v5, Landroid/content/res/Configuration;->screenLayout:I

    .line 452
    .line 453
    and-int/lit8 v9, v9, 0xf

    .line 454
    .line 455
    or-int/2addr v0, v9

    .line 456
    iput v0, v6, Landroid/content/res/Configuration;->screenLayout:I

    .line 457
    .line 458
    :cond_15
    iget v0, p1, Landroid/content/res/Configuration;->screenLayout:I

    .line 459
    .line 460
    and-int/lit16 v0, v0, 0xc0

    .line 461
    .line 462
    iget v9, v5, Landroid/content/res/Configuration;->screenLayout:I

    .line 463
    .line 464
    and-int/lit16 v9, v9, 0xc0

    .line 465
    .line 466
    if-eq v0, v9, :cond_16

    .line 467
    .line 468
    iget v0, v6, Landroid/content/res/Configuration;->screenLayout:I

    .line 469
    .line 470
    iget v9, v5, Landroid/content/res/Configuration;->screenLayout:I

    .line 471
    .line 472
    and-int/lit16 v9, v9, 0xc0

    .line 473
    .line 474
    or-int/2addr v0, v9

    .line 475
    iput v0, v6, Landroid/content/res/Configuration;->screenLayout:I

    .line 476
    .line 477
    :cond_16
    iget v0, p1, Landroid/content/res/Configuration;->screenLayout:I

    .line 478
    .line 479
    and-int/lit8 v0, v0, 0x30

    .line 480
    .line 481
    iget v9, v5, Landroid/content/res/Configuration;->screenLayout:I

    .line 482
    .line 483
    and-int/lit8 v9, v9, 0x30

    .line 484
    .line 485
    if-eq v0, v9, :cond_17

    .line 486
    .line 487
    iget v0, v6, Landroid/content/res/Configuration;->screenLayout:I

    .line 488
    .line 489
    iget v9, v5, Landroid/content/res/Configuration;->screenLayout:I

    .line 490
    .line 491
    and-int/lit8 v9, v9, 0x30

    .line 492
    .line 493
    or-int/2addr v0, v9

    .line 494
    iput v0, v6, Landroid/content/res/Configuration;->screenLayout:I

    .line 495
    .line 496
    :cond_17
    iget v0, p1, Landroid/content/res/Configuration;->screenLayout:I

    .line 497
    .line 498
    and-int/lit16 v0, v0, 0x300

    .line 499
    .line 500
    iget v9, v5, Landroid/content/res/Configuration;->screenLayout:I

    .line 501
    .line 502
    and-int/lit16 v9, v9, 0x300

    .line 503
    .line 504
    if-eq v0, v9, :cond_18

    .line 505
    .line 506
    iget v0, v6, Landroid/content/res/Configuration;->screenLayout:I

    .line 507
    .line 508
    iget v9, v5, Landroid/content/res/Configuration;->screenLayout:I

    .line 509
    .line 510
    and-int/lit16 v9, v9, 0x300

    .line 511
    .line 512
    or-int/2addr v0, v9

    .line 513
    iput v0, v6, Landroid/content/res/Configuration;->screenLayout:I

    .line 514
    .line 515
    :cond_18
    invoke-static {p1}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)I

    .line 516
    .line 517
    .line 518
    move-result v0

    .line 519
    and-int/lit8 v0, v0, 0x3

    .line 520
    .line 521
    invoke-static {v5}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)I

    .line 522
    .line 523
    .line 524
    move-result v9

    .line 525
    and-int/lit8 v9, v9, 0x3

    .line 526
    .line 527
    if-eq v0, v9, :cond_19

    .line 528
    .line 529
    invoke-static {v6}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)I

    .line 530
    .line 531
    .line 532
    move-result v0

    .line 533
    invoke-static {v5}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)I

    .line 534
    .line 535
    .line 536
    move-result v9

    .line 537
    and-int/lit8 v9, v9, 0x3

    .line 538
    .line 539
    or-int/2addr v0, v9

    .line 540
    invoke-static {v6, v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;I)V

    .line 541
    .line 542
    .line 543
    :cond_19
    invoke-static {p1}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)I

    .line 544
    .line 545
    .line 546
    move-result v0

    .line 547
    and-int/lit8 v0, v0, 0xc

    .line 548
    .line 549
    invoke-static {v5}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)I

    .line 550
    .line 551
    .line 552
    move-result v9

    .line 553
    and-int/lit8 v9, v9, 0xc

    .line 554
    .line 555
    if-eq v0, v9, :cond_1a

    .line 556
    .line 557
    invoke-static {v6}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)I

    .line 558
    .line 559
    .line 560
    move-result v0

    .line 561
    invoke-static {v5}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)I

    .line 562
    .line 563
    .line 564
    move-result v9

    .line 565
    and-int/lit8 v9, v9, 0xc

    .line 566
    .line 567
    or-int/2addr v0, v9

    .line 568
    invoke-static {v6, v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;I)V

    .line 569
    .line 570
    .line 571
    :cond_1a
    iget v0, p1, Landroid/content/res/Configuration;->uiMode:I

    .line 572
    .line 573
    and-int/lit8 v0, v0, 0xf

    .line 574
    .line 575
    iget v9, v5, Landroid/content/res/Configuration;->uiMode:I

    .line 576
    .line 577
    and-int/lit8 v9, v9, 0xf

    .line 578
    .line 579
    if-eq v0, v9, :cond_1b

    .line 580
    .line 581
    iget v0, v6, Landroid/content/res/Configuration;->uiMode:I

    .line 582
    .line 583
    iget v9, v5, Landroid/content/res/Configuration;->uiMode:I

    .line 584
    .line 585
    and-int/lit8 v9, v9, 0xf

    .line 586
    .line 587
    or-int/2addr v0, v9

    .line 588
    iput v0, v6, Landroid/content/res/Configuration;->uiMode:I

    .line 589
    .line 590
    :cond_1b
    iget v0, p1, Landroid/content/res/Configuration;->uiMode:I

    .line 591
    .line 592
    and-int/lit8 v0, v0, 0x30

    .line 593
    .line 594
    iget v9, v5, Landroid/content/res/Configuration;->uiMode:I

    .line 595
    .line 596
    and-int/lit8 v9, v9, 0x30

    .line 597
    .line 598
    if-eq v0, v9, :cond_1c

    .line 599
    .line 600
    iget v0, v6, Landroid/content/res/Configuration;->uiMode:I

    .line 601
    .line 602
    iget v9, v5, Landroid/content/res/Configuration;->uiMode:I

    .line 603
    .line 604
    and-int/lit8 v9, v9, 0x30

    .line 605
    .line 606
    or-int/2addr v0, v9

    .line 607
    iput v0, v6, Landroid/content/res/Configuration;->uiMode:I

    .line 608
    .line 609
    :cond_1c
    iget v0, p1, Landroid/content/res/Configuration;->screenWidthDp:I

    .line 610
    .line 611
    iget v9, v5, Landroid/content/res/Configuration;->screenWidthDp:I

    .line 612
    .line 613
    if-eq v0, v9, :cond_1d

    .line 614
    .line 615
    iget v0, v5, Landroid/content/res/Configuration;->screenWidthDp:I

    .line 616
    .line 617
    iput v0, v6, Landroid/content/res/Configuration;->screenWidthDp:I

    .line 618
    .line 619
    :cond_1d
    iget v0, p1, Landroid/content/res/Configuration;->screenHeightDp:I

    .line 620
    .line 621
    iget v9, v5, Landroid/content/res/Configuration;->screenHeightDp:I

    .line 622
    .line 623
    if-eq v0, v9, :cond_1e

    .line 624
    .line 625
    iget v0, v5, Landroid/content/res/Configuration;->screenHeightDp:I

    .line 626
    .line 627
    iput v0, v6, Landroid/content/res/Configuration;->screenHeightDp:I

    .line 628
    .line 629
    :cond_1e
    iget v0, p1, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 630
    .line 631
    iget v9, v5, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 632
    .line 633
    if-eq v0, v9, :cond_1f

    .line 634
    .line 635
    iget v0, v5, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 636
    .line 637
    iput v0, v6, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 638
    .line 639
    :cond_1f
    iget p1, p1, Landroid/content/res/Configuration;->densityDpi:I

    .line 640
    .line 641
    iget v0, v5, Landroid/content/res/Configuration;->densityDpi:I

    .line 642
    .line 643
    if-eq p1, v0, :cond_20

    .line 644
    .line 645
    iget p1, v5, Landroid/content/res/Configuration;->densityDpi:I

    .line 646
    .line 647
    iput p1, v6, Landroid/content/res/Configuration;->densityDpi:I

    .line 648
    .line 649
    :cond_20
    move-object v5, v6

    .line 650
    goto :goto_5

    .line 651
    :cond_21
    move-object v5, v8

    .line 652
    :goto_5
    const/4 v6, 0x1

    .line 653
    invoke-virtual/range {v1 .. v6}, Lda;->t(Landroid/content/Context;ILblt;Landroid/content/res/Configuration;Z)Landroid/content/res/Configuration;

    .line 654
    .line 655
    .line 656
    move-result-object p1

    .line 657
    new-instance v1, Lof;

    .line 658
    .line 659
    const v0, 0x7f1509d8

    .line 660
    .line 661
    .line 662
    invoke-direct {v1, v2, v0}, Lof;-><init>(Landroid/content/Context;I)V

    .line 663
    .line 664
    .line 665
    invoke-virtual {v1, p1}, Lof;->a(Landroid/content/res/Configuration;)V

    .line 666
    .line 667
    .line 668
    :try_start_d
    invoke-virtual {v2}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 669
    .line 670
    .line 671
    move-result-object p1
    :try_end_d
    .catch Ljava/lang/NullPointerException; {:try_start_d .. :try_end_d} :catch_9

    .line 672
    if-eqz p1, :cond_25

    .line 673
    .line 674
    invoke-virtual {v1}, Lof;->getTheme()Landroid/content/res/Resources$Theme;

    .line 675
    .line 676
    .line 677
    move-result-object p1

    .line 678
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 679
    .line 680
    const/16 v2, 0x1d

    .line 681
    .line 682
    if-lt v0, v2, :cond_22

    .line 683
    .line 684
    invoke-static {p1}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/res/Resources$Theme;)V

    .line 685
    .line 686
    .line 687
    goto :goto_a

    .line 688
    :cond_22
    sget-object v2, Lbkv;->a:Ljava/lang/Object;

    .line 689
    .line 690
    monitor-enter v2

    .line 691
    :try_start_e
    sget-boolean v0, Lbkv;->c:Z
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 692
    .line 693
    if-nez v0, :cond_23

    .line 694
    .line 695
    :try_start_f
    const-class v0, Landroid/content/res/Resources$Theme;

    .line 696
    .line 697
    const-string v3, "rebase"

    .line 698
    .line 699
    invoke-virtual {v0, v3, v8}, Ljava/lang/Class;->getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 700
    .line 701
    .line 702
    move-result-object v0

    .line 703
    sput-object v0, Lbkv;->b:Ljava/lang/reflect/Method;

    .line 704
    .line 705
    sget-object v0, Lbkv;->b:Ljava/lang/reflect/Method;

    .line 706
    .line 707
    invoke-virtual {v0, v7}, Ljava/lang/reflect/Method;->setAccessible(Z)V
    :try_end_f
    .catch Ljava/lang/NoSuchMethodException; {:try_start_f .. :try_end_f} :catch_6
    .catchall {:try_start_f .. :try_end_f} :catchall_3

    .line 708
    .line 709
    .line 710
    goto :goto_6

    .line 711
    :catch_6
    move-exception v0

    .line 712
    :try_start_10
    const-string v3, "ResourcesCompat"

    .line 713
    .line 714
    const-string v4, "Failed to retrieve rebase() method"

    .line 715
    .line 716
    invoke-static {v3, v4, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 717
    .line 718
    .line 719
    :goto_6
    sput-boolean v7, Lbkv;->c:Z

    .line 720
    .line 721
    :cond_23
    sget-object v0, Lbkv;->b:Ljava/lang/reflect/Method;
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_3

    .line 722
    .line 723
    if-eqz v0, :cond_24

    .line 724
    .line 725
    :try_start_11
    invoke-virtual {v0, p1, v8}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_11
    .catch Ljava/lang/IllegalAccessException; {:try_start_11 .. :try_end_11} :catch_8
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_11 .. :try_end_11} :catch_7
    .catchall {:try_start_11 .. :try_end_11} :catchall_3

    .line 726
    .line 727
    .line 728
    goto :goto_8

    .line 729
    :catch_7
    move-exception v0

    .line 730
    goto :goto_7

    .line 731
    :catch_8
    move-exception v0

    .line 732
    :goto_7
    move-object p1, v0

    .line 733
    :try_start_12
    const-string v0, "ResourcesCompat"

    .line 734
    .line 735
    const-string v3, "Failed to invoke rebase() method via reflection"

    .line 736
    .line 737
    invoke-static {v0, v3, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 738
    .line 739
    .line 740
    sput-object v8, Lbkv;->b:Ljava/lang/reflect/Method;

    .line 741
    .line 742
    :cond_24
    :goto_8
    monitor-exit v2

    .line 743
    goto :goto_a

    .line 744
    :goto_9
    monitor-exit v2
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_3

    .line 745
    throw p0

    .line 746
    :catchall_3
    move-exception v0

    .line 747
    move-object p0, v0

    .line 748
    goto :goto_9

    .line 749
    :catch_9
    :cond_25
    :goto_a
    move-object p1, v1

    .line 750
    goto :goto_c

    .line 751
    :cond_26
    :goto_b
    move-object p1, v2

    .line 752
    :goto_c
    invoke-super {p0, p1}, Laf;->attachBaseContext(Landroid/content/Context;)V

    .line 753
    .line 754
    .line 755
    return-void
.end method

.method public final closeOptionsMenu()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lck;->h()Lbz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lck;->getWindow()Landroid/view/Window;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-virtual {v1, v2}, Landroid/view/Window;->hasFeature(I)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-virtual {v0}, Lbz;->k()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    :cond_0
    invoke-super {p0}, Laf;->closeOptionsMenu()V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method public final dispatchKeyEvent(Landroid/view/KeyEvent;)Z
    .locals 3

    .line 1
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lck;->h()Lbz;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/16 v2, 0x52

    .line 10
    .line 11
    if-ne v0, v2, :cond_0

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {v1, p1}, Lbz;->o(Landroid/view/KeyEvent;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-super {p0, p1}, Laf;->dispatchKeyEvent(Landroid/view/KeyEvent;)Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    :goto_0
    return p0
.end method

.method public final findViewById(I)Landroid/view/View;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Lcm;->c(I)Landroid/view/View;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final getMenuInflater()Landroid/view/MenuInflater;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Lda;

    .line 6
    .line 7
    iget-object v0, p0, Lda;->o:Landroid/view/MenuInflater;

    .line 8
    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0}, Lda;->E()V

    .line 12
    .line 13
    .line 14
    new-instance v0, Len;

    .line 15
    .line 16
    iget-object v1, p0, Lda;->n:Lbz;

    .line 17
    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    invoke-virtual {v1}, Lbz;->b()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object v1, p0, Lda;->k:Landroid/content/Context;

    .line 26
    .line 27
    :goto_0
    invoke-direct {v0, v1}, Len;-><init>(Landroid/content/Context;)V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lda;->o:Landroid/view/MenuInflater;

    .line 31
    .line 32
    :cond_1
    iget-object p0, p0, Lda;->o:Landroid/view/MenuInflater;

    .line 33
    .line 34
    return-object p0
.end method

.method public final h()Lbz;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lcm;->b()Lbz;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final i()Lcm;
    .locals 2

    .line 1
    iget-object v0, p0, Lck;->o:Lcm;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget v0, Lcm;->b:I

    .line 6
    .line 7
    new-instance v0, Lda;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-direct {v0, p0, v1, p0}, Lda;-><init>(Landroid/content/Context;Landroid/view/Window;Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lck;->o:Lcm;

    .line 14
    .line 15
    :cond_0
    iget-object p0, p0, Lck;->o:Lcm;

    .line 16
    .line 17
    return-object p0
.end method

.method public final invalidateOptionsMenu()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lcm;->f()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public j(Landroid/support/v7/widget/Toolbar;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Lda;

    .line 6
    .line 7
    iget-object v0, p0, Lda;->j:Ljava/lang/Object;

    .line 8
    .line 9
    instance-of v0, v0, Landroid/app/Activity;

    .line 10
    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    invoke-virtual {p0}, Lda;->b()Lbz;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    instance-of v1, v0, Ldn;

    .line 18
    .line 19
    if-nez v1, :cond_4

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    iput-object v1, p0, Lda;->o:Landroid/view/MenuInflater;

    .line 23
    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    invoke-virtual {v0}, Lbz;->e()V

    .line 27
    .line 28
    .line 29
    :cond_0
    iput-object v1, p0, Lda;->n:Lbz;

    .line 30
    .line 31
    if-eqz p1, :cond_1

    .line 32
    .line 33
    new-instance v0, Ldh;

    .line 34
    .line 35
    invoke-virtual {p0}, Lda;->x()Ljava/lang/CharSequence;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    iget-object v2, p0, Lda;->m:Lcs;

    .line 40
    .line 41
    invoke-direct {v0, p1, v1, v2}, Ldh;-><init>(Landroid/support/v7/widget/Toolbar;Ljava/lang/CharSequence;Landroid/view/Window$Callback;)V

    .line 42
    .line 43
    .line 44
    iput-object v0, p0, Lda;->n:Lbz;

    .line 45
    .line 46
    iget-object v1, p0, Lda;->m:Lcs;

    .line 47
    .line 48
    iget-object v0, v0, Ldh;->d:Lacjv;

    .line 49
    .line 50
    iput-object v0, v1, Lcs;->d:Lacjv;

    .line 51
    .line 52
    iget-boolean v0, p1, Landroid/support/v7/widget/Toolbar;->B:Z

    .line 53
    .line 54
    const/4 v1, 0x1

    .line 55
    if-eq v0, v1, :cond_2

    .line 56
    .line 57
    iput-boolean v1, p1, Landroid/support/v7/widget/Toolbar;->B:Z

    .line 58
    .line 59
    invoke-virtual {p1}, Landroid/support/v7/widget/Toolbar;->u()V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    iget-object p1, p0, Lda;->m:Lcs;

    .line 64
    .line 65
    iput-object v1, p1, Lcs;->d:Lacjv;

    .line 66
    .line 67
    :cond_2
    :goto_0
    invoke-virtual {p0}, Lda;->f()V

    .line 68
    .line 69
    .line 70
    :cond_3
    return-void

    .line 71
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 72
    .line 73
    const-string p1, "This Activity already has an action bar supplied by the window decor. Do not request Window.FEATURE_SUPPORT_ACTION_BAR and set windowActionBar to false in your theme to use a Toolbar instead."

    .line 74
    .line 75
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    throw p0
.end method

.method public final k()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x1

    .line 6
    invoke-virtual {p0, v0}, Lcm;->p(I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Laf;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lda;

    .line 9
    .line 10
    iget-boolean p1, p0, Lda;->x:Z

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    iget-boolean p1, p0, Lda;->v:Z

    .line 15
    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lda;->b()Lbz;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    if-eqz p1, :cond_0

    .line 23
    .line 24
    invoke-virtual {p1}, Lbz;->q()V

    .line 25
    .line 26
    .line 27
    :cond_0
    iget-object p1, p0, Lda;->k:Landroid/content/Context;

    .line 28
    .line 29
    invoke-static {}, Lgv;->d()Lgv;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {v0, p1}, Lgv;->e(Landroid/content/Context;)V

    .line 34
    .line 35
    .line 36
    new-instance v0, Landroid/content/res/Configuration;

    .line 37
    .line 38
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-direct {v0, p1}, Landroid/content/res/Configuration;-><init>(Landroid/content/res/Configuration;)V

    .line 47
    .line 48
    .line 49
    iput-object v0, p0, Lda;->F:Landroid/content/res/Configuration;

    .line 50
    .line 51
    const/4 p1, 0x0

    .line 52
    invoke-virtual {p0, p1, p1}, Lda;->M(ZZ)V

    .line 53
    .line 54
    .line 55
    return-void
.end method

.method public final onContentChanged()V
    .locals 0

    .line 1
    return-void
.end method

.method protected onDestroy()V
    .locals 0

    .line 1
    invoke-super {p0}, Laf;->onDestroy()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-virtual {p0}, Lcm;->g()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final onMenuItemSelected(ILandroid/view/MenuItem;)Z
    .locals 6

    .line 1
    invoke-super {p0, p1, p2}, Laf;->onMenuItemSelected(ILandroid/view/MenuItem;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 v0, 0x1

    .line 6
    if-nez p1, :cond_7

    .line 7
    .line 8
    invoke-virtual {p0}, Lck;->h()Lbz;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-interface {p2}, Landroid/view/MenuItem;->getItemId()I

    .line 13
    .line 14
    .line 15
    move-result p2

    .line 16
    const v1, 0x102002c

    .line 17
    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    if-ne p2, v1, :cond_6

    .line 21
    .line 22
    if-eqz p1, :cond_6

    .line 23
    .line 24
    invoke-virtual {p1}, Lbz;->a()I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    and-int/lit8 p1, p1, 0x4

    .line 29
    .line 30
    if-eqz p1, :cond_6

    .line 31
    .line 32
    invoke-static {p0}, Lbbx;->n(Landroid/app/Activity;)Landroid/content/Intent;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    if-eqz p1, :cond_6

    .line 37
    .line 38
    invoke-virtual {p0, p1}, Landroid/app/Activity;->shouldUpRecreateTask(Landroid/content/Intent;)Z

    .line 39
    .line 40
    .line 41
    move-result p2

    .line 42
    if-eqz p2, :cond_5

    .line 43
    .line 44
    new-instance p1, Lbki;

    .line 45
    .line 46
    invoke-direct {p1, p0}, Lbki;-><init>(Landroid/content/Context;)V

    .line 47
    .line 48
    .line 49
    invoke-static {p0}, Lbbx;->n(Landroid/app/Activity;)Landroid/content/Intent;

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    if-nez p2, :cond_0

    .line 54
    .line 55
    invoke-static {p0}, Lbbx;->n(Landroid/app/Activity;)Landroid/content/Intent;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    :cond_0
    if-eqz p2, :cond_3

    .line 60
    .line 61
    invoke-virtual {p2}, Landroid/content/Intent;->getComponent()Landroid/content/ComponentName;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    if-nez v1, :cond_1

    .line 66
    .line 67
    iget-object v1, p1, Lbki;->b:Landroid/content/Context;

    .line 68
    .line 69
    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    invoke-virtual {p2, v1}, Landroid/content/Intent;->resolveActivity(Landroid/content/pm/PackageManager;)Landroid/content/ComponentName;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    :cond_1
    iget-object v3, p1, Lbki;->a:Ljava/util/ArrayList;

    .line 78
    .line 79
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 80
    .line 81
    .line 82
    move-result v4

    .line 83
    :try_start_0
    iget-object v5, p1, Lbki;->b:Landroid/content/Context;

    .line 84
    .line 85
    invoke-static {v5, v1}, Lbbx;->o(Landroid/content/Context;Landroid/content/ComponentName;)Landroid/content/Intent;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    :goto_0
    if-eqz v1, :cond_2

    .line 90
    .line 91
    invoke-virtual {v3, v4, v1}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v1}, Landroid/content/Intent;->getComponent()Landroid/content/ComponentName;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    invoke-static {v5, v1}, Lbbx;->o(Landroid/content/Context;Landroid/content/ComponentName;)Landroid/content/Intent;

    .line 99
    .line 100
    .line 101
    move-result-object v1
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 102
    goto :goto_0

    .line 103
    :cond_2
    invoke-virtual {v3, p2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    goto :goto_1

    .line 107
    :catch_0
    move-exception p0

    .line 108
    const-string p1, "TaskStackBuilder"

    .line 109
    .line 110
    const-string p2, "Bad ComponentName while traversing activity parent metadata"

    .line 111
    .line 112
    invoke-static {p1, p2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 113
    .line 114
    .line 115
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 116
    .line 117
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/Throwable;)V

    .line 118
    .line 119
    .line 120
    throw p1

    .line 121
    :cond_3
    :goto_1
    iget-object p2, p1, Lbki;->a:Ljava/util/ArrayList;

    .line 122
    .line 123
    invoke-virtual {p2}, Ljava/util/ArrayList;->isEmpty()Z

    .line 124
    .line 125
    .line 126
    move-result v1

    .line 127
    if-nez v1, :cond_4

    .line 128
    .line 129
    new-array v1, v2, [Landroid/content/Intent;

    .line 130
    .line 131
    invoke-virtual {p2, v1}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p2

    .line 135
    check-cast p2, [Landroid/content/Intent;

    .line 136
    .line 137
    new-instance v1, Landroid/content/Intent;

    .line 138
    .line 139
    aget-object v3, p2, v2

    .line 140
    .line 141
    invoke-direct {v1, v3}, Landroid/content/Intent;-><init>(Landroid/content/Intent;)V

    .line 142
    .line 143
    .line 144
    const v3, 0x1000c000

    .line 145
    .line 146
    .line 147
    invoke-virtual {v1, v3}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 148
    .line 149
    .line 150
    move-result-object v1

    .line 151
    aput-object v1, p2, v2

    .line 152
    .line 153
    iget-object p1, p1, Lbki;->b:Landroid/content/Context;

    .line 154
    .line 155
    const/4 v1, 0x0

    .line 156
    invoke-virtual {p1, p2, v1}, Landroid/content/Context;->startActivities([Landroid/content/Intent;Landroid/os/Bundle;)V

    .line 157
    .line 158
    .line 159
    :try_start_1
    invoke-virtual {p0}, Landroid/app/Activity;->finishAffinity()V
    :try_end_1
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_1

    .line 160
    .line 161
    .line 162
    goto :goto_2

    .line 163
    :catch_1
    invoke-virtual {p0}, Lck;->finish()V

    .line 164
    .line 165
    .line 166
    goto :goto_2

    .line 167
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 168
    .line 169
    const-string p1, "No intents added to TaskStackBuilder; cannot startActivities"

    .line 170
    .line 171
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    throw p0

    .line 175
    :cond_5
    invoke-virtual {p0, p1}, Landroid/app/Activity;->navigateUpTo(Landroid/content/Intent;)Z

    .line 176
    .line 177
    .line 178
    goto :goto_2

    .line 179
    :cond_6
    move v0, v2

    .line 180
    :cond_7
    :goto_2
    return v0
.end method

.method protected final onPostCreate(Landroid/os/Bundle;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Laf;->onPostCreate(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lda;

    .line 9
    .line 10
    invoke-virtual {p0}, Lda;->D()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method protected final onPostResume()V
    .locals 1

    .line 1
    invoke-super {p0}, Laf;->onPostResume()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lda;

    .line 9
    .line 10
    invoke-virtual {p0}, Lda;->b()Lbz;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    if-eqz p0, :cond_0

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    invoke-virtual {p0, v0}, Lbz;->h(Z)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method protected onStart()V
    .locals 2

    .line 1
    invoke-super {p0}, Laf;->onStart()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lda;

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {p0, v0, v1}, Lda;->M(ZZ)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method protected onStop()V
    .locals 0

    .line 1
    invoke-super {p0}, Laf;->onStop()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-virtual {p0}, Lcm;->h()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method protected final onTitleChanged(Ljava/lang/CharSequence;I)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Laf;->onTitleChanged(Ljava/lang/CharSequence;I)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-virtual {p0, p1}, Lcm;->m(Ljava/lang/CharSequence;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final openOptionsMenu()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lck;->h()Lbz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lck;->getWindow()Landroid/view/Window;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-virtual {v1, v2}, Landroid/view/Window;->hasFeature(I)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-virtual {v0}, Lbz;->p()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    :cond_0
    invoke-super {p0}, Laf;->openOptionsMenu()V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method public setContentView(I)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lmr;->jj()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-virtual {p0, p1}, Lcm;->j(I)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final setContentView(Landroid/view/View;)V
    .locals 0

    .line 12
    invoke-virtual {p0}, Lmr;->jj()V

    .line 13
    invoke-virtual {p0}, Lck;->i()Lcm;

    move-result-object p0

    invoke-virtual {p0, p1}, Lcm;->k(Landroid/view/View;)V

    return-void
.end method

.method public final setContentView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
    .locals 0

    .line 14
    invoke-virtual {p0}, Lmr;->jj()V

    .line 15
    invoke-virtual {p0}, Lck;->i()Lcm;

    move-result-object p0

    invoke-virtual {p0, p1, p2}, Lcm;->l(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method public final setTheme(I)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Laf;->setTheme(I)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lck;->i()Lcm;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lda;

    .line 9
    .line 10
    iput p1, p0, Lda;->G:I

    .line 11
    .line 12
    return-void
.end method
