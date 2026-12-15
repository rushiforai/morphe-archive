.class public final Laecs;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static a:Ljava/lang/String;

.field private static final b:Ljava/lang/Object;

.field private static c:Lzxb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Laecs;->b:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public static a(Landroid/content/Context;ZZ)Lzxb;
    .locals 18

    .line 1
    sget-object v1, Laecs;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v1

    .line 4
    :try_start_0
    sget-object v0, Laecs;->a:Ljava/lang/String;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_a

    .line 5
    .line 6
    const-string v2, "158.0.8127.36"

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    :try_start_1
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 17
    .line 18
    const-string v2, "getHttpFlags() called multiple times with different versions"

    .line 19
    .line 20
    invoke-direct {v0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw v0

    .line 24
    :cond_0
    sget-object v0, Laecs;->c:Lzxb;

    .line 25
    .line 26
    if-eqz v0, :cond_1

    .line 27
    .line 28
    monitor-exit v1

    .line 29
    return-object v0

    .line 30
    :cond_1
    sput-object v2, Laecs;->a:Ljava/lang/String;

    .line 31
    .line 32
    const-string v0, "HttpFlagsLoader#getHttpFlags loading flags"

    .line 33
    .line 34
    new-instance v2, Laecf;

    .line 35
    .line 36
    const/4 v3, 0x0

    .line 37
    invoke-direct {v2, v0, v3}, Laecf;-><init>(Ljava/lang/String;I)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_a

    .line 38
    .line 39
    .line 40
    :try_start_2
    invoke-static/range {p0 .. p0}, Laeea;->a(Landroid/content/Context;)Landroid/os/Bundle;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const-string v2, "android.net.http.ReadHttpFlags"

    .line 45
    .line 46
    const/4 v4, 0x1

    .line 47
    invoke-virtual {v0, v2, v4}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 48
    .line 49
    .line 50
    move-result v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_8

    .line 51
    const-string v2, "cn_HttpFlagsLoader"

    .line 52
    .line 53
    const/4 v5, 0x7

    .line 54
    if-eqz v0, :cond_f

    .line 55
    .line 56
    :try_start_3
    const-string v0, "HttpFlagsLoader#getProviderApplicationInfo"

    .line 57
    .line 58
    new-instance v7, Laecf;

    .line 59
    .line 60
    invoke-direct {v7, v0, v3}, Laecf;-><init>(Ljava/lang/String;I)V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_9
    .catchall {:try_start_3 .. :try_end_3} :catchall_8

    .line 61
    .line 62
    .line 63
    :try_start_4
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    new-instance v7, Landroid/content/Intent;

    .line 68
    .line 69
    const-string v8, "android.net.http.FLAGS_FILE_PROVIDER"

    .line 70
    .line 71
    invoke-direct {v7, v8}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    const/high16 v8, 0x100000

    .line 75
    .line 76
    invoke-virtual {v0, v7, v8}, Landroid/content/pm/PackageManager;->resolveService(Landroid/content/Intent;I)Landroid/content/pm/ResolveInfo;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    if-nez v0, :cond_2

    .line 81
    .line 82
    const-string v0, "Unable to resolve the HTTP flags file provider package. This is expected if the host system is not set up to provide HTTP flags."

    .line 83
    .line 84
    invoke-static {v2, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 85
    .line 86
    .line 87
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_9
    .catchall {:try_start_5 .. :try_end_5} :catchall_8

    .line 88
    .line 89
    .line 90
    const/4 v0, 0x0

    .line 91
    goto :goto_0

    .line 92
    :cond_2
    :try_start_6
    iget-object v0, v0, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 93
    .line 94
    iget-object v0, v0, Landroid/content/pm/ServiceInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 95
    .line 96
    :try_start_7
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 97
    .line 98
    .line 99
    :goto_0
    if-eqz v0, :cond_f

    .line 100
    .line 101
    iget-object v7, v0, Landroid/content/pm/ApplicationInfo;->packageName:Ljava/lang/String;

    .line 102
    .line 103
    new-instance v7, Ljava/io/File;

    .line 104
    .line 105
    new-instance v8, Ljava/io/File;

    .line 106
    .line 107
    new-instance v9, Ljava/io/File;

    .line 108
    .line 109
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/pm/ApplicationInfo;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    invoke-direct {v9, v0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    const-string v0, "app_httpflags"

    .line 117
    .line 118
    invoke-direct {v8, v9, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    const-string v0, "flags.binarypb"

    .line 122
    .line 123
    invoke-direct {v7, v8, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v7}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 127
    .line 128
    .line 129
    const-string v0, "HttpFlagsLoader#loadFlagsFile"

    .line 130
    .line 131
    new-instance v8, Laecf;

    .line 132
    .line 133
    invoke-direct {v8, v0, v3}, Laecf;-><init>(Ljava/lang/String;I)V
    :try_end_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_9
    .catchall {:try_start_7 .. :try_end_7} :catchall_8

    .line 134
    .line 135
    .line 136
    :try_start_8
    new-instance v8, Ljava/io/FileInputStream;

    .line 137
    .line 138
    invoke-direct {v8, v7}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_8
    .catch Ljava/io/FileNotFoundException; {:try_start_8 .. :try_end_8} :catch_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_7
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 139
    .line 140
    .line 141
    :try_start_9
    sget-object v0, Laecr;->DEFAULT_INSTANCE:Laecr;

    .line 142
    .line 143
    invoke-static {}, Laegd;->a()Laegd;

    .line 144
    .line 145
    .line 146
    move-result-object v9
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 147
    :try_start_a
    invoke-virtual {v8}, Ljava/io/InputStream;->read()I

    .line 148
    .line 149
    .line 150
    move-result v10

    .line 151
    const/4 v11, -0x1

    .line 152
    if-ne v10, v11, :cond_3

    .line 153
    .line 154
    const/4 v0, 0x0

    .line 155
    goto/16 :goto_3

    .line 156
    .line 157
    :cond_3
    sget v12, Laefx;->e:I

    .line 158
    .line 159
    and-int/lit16 v12, v10, 0x80

    .line 160
    .line 161
    if-eqz v12, :cond_8

    .line 162
    .line 163
    and-int/lit8 v10, v10, 0x7f

    .line 164
    .line 165
    move v12, v5

    .line 166
    :goto_1
    const/16 v13, 0x20

    .line 167
    .line 168
    if-ge v12, v13, :cond_5

    .line 169
    .line 170
    invoke-virtual {v8}, Ljava/io/InputStream;->read()I

    .line 171
    .line 172
    .line 173
    move-result v13

    .line 174
    if-eq v13, v11, :cond_4

    .line 175
    .line 176
    and-int/lit8 v14, v13, 0x7f

    .line 177
    .line 178
    shl-int/2addr v14, v12

    .line 179
    or-int/2addr v10, v14

    .line 180
    and-int/lit16 v13, v13, 0x80

    .line 181
    .line 182
    if-eqz v13, :cond_8

    .line 183
    .line 184
    add-int/lit8 v12, v12, 0x7

    .line 185
    .line 186
    goto :goto_1

    .line 187
    :cond_4
    new-instance v0, Laegs;

    .line 188
    .line 189
    const-string v9, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 190
    .line 191
    invoke-direct {v0, v9}, Laegs;-><init>(Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    throw v0

    .line 195
    :cond_5
    :goto_2
    const/16 v13, 0x40

    .line 196
    .line 197
    if-ge v12, v13, :cond_7

    .line 198
    .line 199
    invoke-virtual {v8}, Ljava/io/InputStream;->read()I

    .line 200
    .line 201
    .line 202
    move-result v13

    .line 203
    if-eq v13, v11, :cond_6

    .line 204
    .line 205
    and-int/lit16 v13, v13, 0x80

    .line 206
    .line 207
    if-eqz v13, :cond_8

    .line 208
    .line 209
    add-int/lit8 v12, v12, 0x7

    .line 210
    .line 211
    goto :goto_2

    .line 212
    :cond_6
    new-instance v0, Laegs;

    .line 213
    .line 214
    const-string v9, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 215
    .line 216
    invoke-direct {v0, v9}, Laegs;-><init>(Ljava/lang/String;)V

    .line 217
    .line 218
    .line 219
    throw v0

    .line 220
    :cond_7
    new-instance v0, Laegs;

    .line 221
    .line 222
    const-string v9, "CodedInputStream encountered a malformed varint."

    .line 223
    .line 224
    invoke-direct {v0, v9}, Laegs;-><init>(Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    throw v0
    :try_end_a
    .catch Laegs; {:try_start_a .. :try_end_a} :catch_6
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_5
    .catchall {:try_start_a .. :try_end_a} :catchall_0

    .line 228
    :cond_8
    :try_start_b
    new-instance v11, Laefi;

    .line 229
    .line 230
    invoke-direct {v11, v8, v10}, Laefi;-><init>(Ljava/io/InputStream;I)V

    .line 231
    .line 232
    .line 233
    new-instance v10, Laefw;

    .line 234
    .line 235
    invoke-direct {v10, v11}, Laefw;-><init>(Ljava/io/InputStream;)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {v0}, Laegl;->l()Laegl;

    .line 239
    .line 240
    .line 241
    move-result-object v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 242
    :try_start_c
    sget-object v11, Laehi;->a:Laehi;

    .line 243
    .line 244
    invoke-virtual {v11, v0}, Laehi;->b(Laegl;)Laehl;

    .line 245
    .line 246
    .line 247
    move-result-object v11

    .line 248
    iget-object v12, v10, Laefx;->d:Ljava/lang/Object;

    .line 249
    .line 250
    if-nez v12, :cond_9

    .line 251
    .line 252
    new-instance v12, Laefy;

    .line 253
    .line 254
    invoke-direct {v12, v10}, Laefy;-><init>(Laefx;)V

    .line 255
    .line 256
    .line 257
    :cond_9
    check-cast v12, Laefy;

    .line 258
    .line 259
    invoke-interface {v11, v0, v12, v9}, Laehl;->g(Ljava/lang/Object;Laefy;Laegd;)V

    .line 260
    .line 261
    .line 262
    invoke-interface {v11, v0}, Laehl;->e(Ljava/lang/Object;)V
    :try_end_c
    .catch Laegs; {:try_start_c .. :try_end_c} :catch_4
    .catch Laeht; {:try_start_c .. :try_end_c} :catch_3
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_c} :catch_1
    .catchall {:try_start_c .. :try_end_c} :catchall_0

    .line 263
    .line 264
    .line 265
    :try_start_d
    invoke-virtual {v10, v3}, Laefx;->w(I)V
    :try_end_d
    .catch Laegs; {:try_start_d .. :try_end_d} :catch_0
    .catchall {:try_start_d .. :try_end_d} :catchall_0

    .line 266
    .line 267
    .line 268
    :goto_3
    if-eqz v0, :cond_a

    .line 269
    .line 270
    :try_start_e
    invoke-static {v0}, Laegl;->t(Laegl;)Z

    .line 271
    .line 272
    .line 273
    move-result v9

    .line 274
    if-nez v9, :cond_a

    .line 275
    .line 276
    new-instance v0, Laeht;

    .line 277
    .line 278
    invoke-direct {v0}, Laeht;-><init>()V

    .line 279
    .line 280
    .line 281
    invoke-virtual {v0}, Laeht;->a()Laegs;

    .line 282
    .line 283
    .line 284
    move-result-object v0

    .line 285
    throw v0

    .line 286
    :cond_a
    check-cast v0, Laecr;
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_0

    .line 287
    .line 288
    :try_start_f
    invoke-virtual {v8}, Ljava/io/FileInputStream;->close()V
    :try_end_f
    .catch Ljava/io/FileNotFoundException; {:try_start_f .. :try_end_f} :catch_8
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_7
    .catchall {:try_start_f .. :try_end_f} :catchall_2

    .line 289
    .line 290
    .line 291
    :try_start_10
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_10
    .catch Ljava/lang/RuntimeException; {:try_start_10 .. :try_end_10} :catch_9
    .catchall {:try_start_10 .. :try_end_10} :catchall_8

    .line 292
    .line 293
    .line 294
    goto/16 :goto_5

    .line 295
    .line 296
    :catch_0
    move-exception v0

    .line 297
    :try_start_11
    throw v0

    .line 298
    :catch_1
    move-exception v0

    .line 299
    invoke-virtual {v0}, Ljava/lang/RuntimeException;->getCause()Ljava/lang/Throwable;

    .line 300
    .line 301
    .line 302
    move-result-object v9

    .line 303
    instance-of v9, v9, Laegs;

    .line 304
    .line 305
    if-eqz v9, :cond_b

    .line 306
    .line 307
    invoke-virtual {v0}, Ljava/lang/RuntimeException;->getCause()Ljava/lang/Throwable;

    .line 308
    .line 309
    .line 310
    move-result-object v0

    .line 311
    check-cast v0, Laegs;

    .line 312
    .line 313
    throw v0

    .line 314
    :cond_b
    throw v0

    .line 315
    :catch_2
    move-exception v0

    .line 316
    invoke-virtual {v0}, Ljava/io/IOException;->getCause()Ljava/lang/Throwable;

    .line 317
    .line 318
    .line 319
    move-result-object v9

    .line 320
    instance-of v9, v9, Laegs;

    .line 321
    .line 322
    if-eqz v9, :cond_c

    .line 323
    .line 324
    invoke-virtual {v0}, Ljava/io/IOException;->getCause()Ljava/lang/Throwable;

    .line 325
    .line 326
    .line 327
    move-result-object v0

    .line 328
    check-cast v0, Laegs;

    .line 329
    .line 330
    throw v0

    .line 331
    :cond_c
    new-instance v9, Laegs;

    .line 332
    .line 333
    invoke-direct {v9, v0}, Laegs;-><init>(Ljava/io/IOException;)V

    .line 334
    .line 335
    .line 336
    throw v9

    .line 337
    :catch_3
    move-exception v0

    .line 338
    invoke-virtual {v0}, Laeht;->a()Laegs;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    throw v0

    .line 343
    :catch_4
    move-exception v0

    .line 344
    iget-boolean v9, v0, Laegs;->a:Z

    .line 345
    .line 346
    if-eqz v9, :cond_d

    .line 347
    .line 348
    new-instance v9, Laegs;

    .line 349
    .line 350
    invoke-direct {v9, v0}, Laegs;-><init>(Ljava/io/IOException;)V

    .line 351
    .line 352
    .line 353
    throw v9

    .line 354
    :cond_d
    throw v0

    .line 355
    :catch_5
    move-exception v0

    .line 356
    new-instance v9, Laegs;

    .line 357
    .line 358
    invoke-direct {v9, v0}, Laegs;-><init>(Ljava/io/IOException;)V

    .line 359
    .line 360
    .line 361
    throw v9

    .line 362
    :catch_6
    move-exception v0

    .line 363
    iget-boolean v9, v0, Laegs;->a:Z

    .line 364
    .line 365
    if-eqz v9, :cond_e

    .line 366
    .line 367
    new-instance v9, Laegs;

    .line 368
    .line 369
    invoke-direct {v9, v0}, Laegs;-><init>(Ljava/io/IOException;)V

    .line 370
    .line 371
    .line 372
    throw v9

    .line 373
    :cond_e
    throw v0
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_0

    .line 374
    :catchall_0
    move-exception v0

    .line 375
    move-object v9, v0

    .line 376
    :try_start_12
    invoke-virtual {v8}, Ljava/io/FileInputStream;->close()V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_1

    .line 377
    .line 378
    .line 379
    goto :goto_4

    .line 380
    :catchall_1
    move-exception v0

    .line 381
    :try_start_13
    invoke-virtual {v9, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 382
    .line 383
    .line 384
    :goto_4
    throw v9
    :try_end_13
    .catch Ljava/io/FileNotFoundException; {:try_start_13 .. :try_end_13} :catch_8
    .catch Ljava/io/IOException; {:try_start_13 .. :try_end_13} :catch_7
    .catchall {:try_start_13 .. :try_end_13} :catchall_2

    .line 385
    :catch_7
    move-exception v0

    .line 386
    :try_start_14
    new-instance v7, Ljava/lang/RuntimeException;

    .line 387
    .line 388
    const-string v8, "Unable to read HTTP flags file"

    .line 389
    .line 390
    invoke-direct {v7, v8, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 391
    .line 392
    .line 393
    throw v7

    .line 394
    :catch_8
    const-string v0, "HTTP flags file `%s` is missing. This is expected if HTTP flags functionality is currently disabled in the host system."

    .line 395
    .line 396
    invoke-virtual {v7}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 397
    .line 398
    .line 399
    move-result-object v7

    .line 400
    new-array v8, v4, [Ljava/lang/Object;

    .line 401
    .line 402
    aput-object v7, v8, v3

    .line 403
    .line 404
    invoke-static {v0, v8}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 405
    .line 406
    .line 407
    move-result-object v0

    .line 408
    invoke-static {v2, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_2

    .line 409
    .line 410
    .line 411
    :try_start_15
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_15
    .catch Ljava/lang/RuntimeException; {:try_start_15 .. :try_end_15} :catch_9
    .catchall {:try_start_15 .. :try_end_15} :catchall_8

    .line 412
    .line 413
    .line 414
    const/4 v0, 0x0

    .line 415
    :goto_5
    if-nez v0, :cond_10

    .line 416
    .line 417
    goto :goto_8

    .line 418
    :catchall_2
    move-exception v0

    .line 419
    move-object v7, v0

    .line 420
    :try_start_16
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_3

    .line 421
    .line 422
    .line 423
    goto :goto_6

    .line 424
    :catchall_3
    move-exception v0

    .line 425
    :try_start_17
    invoke-virtual {v7, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 426
    .line 427
    .line 428
    :goto_6
    throw v7
    :try_end_17
    .catch Ljava/lang/RuntimeException; {:try_start_17 .. :try_end_17} :catch_9
    .catchall {:try_start_17 .. :try_end_17} :catchall_8

    .line 429
    :catchall_4
    move-exception v0

    .line 430
    move-object v7, v0

    .line 431
    :try_start_18
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_5

    .line 432
    .line 433
    .line 434
    goto :goto_7

    .line 435
    :catchall_5
    move-exception v0

    .line 436
    :try_start_19
    invoke-virtual {v7, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 437
    .line 438
    .line 439
    :goto_7
    throw v7
    :try_end_19
    .catch Ljava/lang/RuntimeException; {:try_start_19 .. :try_end_19} :catch_9
    .catchall {:try_start_19 .. :try_end_19} :catchall_8

    .line 440
    :catch_9
    move-exception v0

    .line 441
    :try_start_1a
    const-string v7, "Unable to load HTTP flags file"

    .line 442
    .line 443
    invoke-static {v2, v7, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 444
    .line 445
    .line 446
    :cond_f
    :goto_8
    const/4 v0, 0x0

    .line 447
    :cond_10
    if-nez v0, :cond_11

    .line 448
    .line 449
    sget-object v0, Laecr;->DEFAULT_INSTANCE:Laecr;

    .line 450
    .line 451
    invoke-virtual {v0}, Laegl;->h()Laegi;

    .line 452
    .line 453
    .line 454
    move-result-object v0

    .line 455
    invoke-virtual {v0}, Laegi;->c()Laegl;

    .line 456
    .line 457
    .line 458
    move-result-object v0

    .line 459
    check-cast v0, Laecr;

    .line 460
    .line 461
    :cond_11
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 462
    .line 463
    .line 464
    move-result-object v7

    .line 465
    const-string v8, "Cronet ResolvedFlags#resolve"

    .line 466
    .line 467
    const-string v9, "158.0.8127.36"

    .line 468
    .line 469
    new-instance v10, Laecf;

    .line 470
    .line 471
    invoke-direct {v10, v8, v3}, Laecf;-><init>(Ljava/lang/String;I)V
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_8

    .line 472
    .line 473
    .line 474
    :try_start_1b
    invoke-static {v9}, Lzxb;->D(Ljava/lang/String;)[I

    .line 475
    .line 476
    .line 477
    move-result-object v8

    .line 478
    new-instance v9, Ljava/util/HashMap;

    .line 479
    .line 480
    invoke-direct {v9}, Ljava/util/HashMap;-><init>()V

    .line 481
    .line 482
    .line 483
    iget-object v0, v0, Laecr;->flags_:Laegy;

    .line 484
    .line 485
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 486
    .line 487
    .line 488
    move-result-object v0

    .line 489
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 490
    .line 491
    .line 492
    move-result-object v0

    .line 493
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 494
    .line 495
    .line 496
    move-result-object v0

    .line 497
    :goto_9
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 498
    .line 499
    .line 500
    move-result v10

    .line 501
    const/4 v11, 0x2

    .line 502
    if-eqz v10, :cond_33

    .line 503
    .line 504
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 505
    .line 506
    .line 507
    move-result-object v10

    .line 508
    check-cast v10, Ljava/util/Map$Entry;
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_6

    .line 509
    .line 510
    :try_start_1c
    invoke-interface {v10}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 511
    .line 512
    .line 513
    move-result-object v12

    .line 514
    check-cast v12, Laecp;

    .line 515
    .line 516
    iget-object v12, v12, Laecp;->constrainedValues_:Laego;

    .line 517
    .line 518
    invoke-interface {v12}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 519
    .line 520
    .line 521
    move-result-object v12

    .line 522
    :goto_a
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 523
    .line 524
    .line 525
    move-result v13

    .line 526
    if-eqz v13, :cond_31

    .line 527
    .line 528
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 529
    .line 530
    .line 531
    move-result-object v13

    .line 532
    check-cast v13, Laeco;

    .line 533
    .line 534
    if-nez p2, :cond_12

    .line 535
    .line 536
    iget-boolean v14, v13, Laeco;->applyEvenIfCronetTelemetryDisabled_:Z

    .line 537
    .line 538
    if-eqz v14, :cond_13

    .line 539
    .line 540
    :cond_12
    iget v14, v13, Laeco;->bitField0_:I

    .line 541
    .line 542
    and-int/2addr v14, v4

    .line 543
    if-eqz v14, :cond_14

    .line 544
    .line 545
    iget-object v14, v13, Laeco;->appId_:Ljava/lang/String;

    .line 546
    .line 547
    invoke-virtual {v14, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 548
    .line 549
    .line 550
    move-result v15

    .line 551
    if-nez v15, :cond_14

    .line 552
    .line 553
    const-string v15, "."

    .line 554
    .line 555
    invoke-virtual {v14, v15}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 556
    .line 557
    .line 558
    move-result v15

    .line 559
    if-eqz v15, :cond_13

    .line 560
    .line 561
    invoke-virtual {v7, v14}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 562
    .line 563
    .line 564
    move-result v14

    .line 565
    if-nez v14, :cond_14

    .line 566
    .line 567
    :cond_13
    move/from16 v16, v3

    .line 568
    .line 569
    goto :goto_e

    .line 570
    :cond_14
    iget v14, v13, Laeco;->bitField0_:I

    .line 571
    .line 572
    and-int/2addr v14, v11

    .line 573
    if-eqz v14, :cond_18

    .line 574
    .line 575
    iget-object v14, v13, Laeco;->minVersion_:Ljava/lang/String;

    .line 576
    .line 577
    invoke-static {v14}, Lzxb;->D(Ljava/lang/String;)[I

    .line 578
    .line 579
    .line 580
    move-result-object v14

    .line 581
    move v15, v3

    .line 582
    move/from16 v16, v15

    .line 583
    .line 584
    :goto_b
    array-length v3, v8

    .line 585
    const/16 v17, 0x0

    .line 586
    .line 587
    array-length v6, v14

    .line 588
    invoke-static {v3, v6}, Ljava/lang/Math;->max(II)I

    .line 589
    .line 590
    .line 591
    move-result v11

    .line 592
    if-ge v15, v11, :cond_19

    .line 593
    .line 594
    if-ge v15, v3, :cond_15

    .line 595
    .line 596
    aget v3, v8, v15

    .line 597
    .line 598
    goto :goto_c

    .line 599
    :cond_15
    move/from16 v3, v16

    .line 600
    .line 601
    :goto_c
    if-ge v15, v6, :cond_16

    .line 602
    .line 603
    aget v6, v14, v15

    .line 604
    .line 605
    goto :goto_d

    .line 606
    :cond_16
    move/from16 v6, v16

    .line 607
    .line 608
    :goto_d
    if-gt v3, v6, :cond_19

    .line 609
    .line 610
    if-ge v3, v6, :cond_17

    .line 611
    .line 612
    :goto_e
    move/from16 v3, v16

    .line 613
    .line 614
    const/4 v11, 0x2

    .line 615
    goto :goto_a

    .line 616
    :cond_17
    add-int/lit8 v15, v15, 0x1

    .line 617
    .line 618
    goto :goto_b

    .line 619
    :cond_18
    move/from16 v16, v3

    .line 620
    .line 621
    const/16 v17, 0x0

    .line 622
    .line 623
    :cond_19
    iget v3, v13, Laeco;->valueCase_:I

    .line 624
    .line 625
    const/4 v6, 0x6

    .line 626
    const/4 v11, 0x5

    .line 627
    const/4 v12, 0x4

    .line 628
    const/4 v14, 0x3

    .line 629
    if-eqz v3, :cond_1f

    .line 630
    .line 631
    if-eq v3, v14, :cond_1e

    .line 632
    .line 633
    if-eq v3, v12, :cond_1d

    .line 634
    .line 635
    if-eq v3, v11, :cond_1c

    .line 636
    .line 637
    if-eq v3, v6, :cond_1b

    .line 638
    .line 639
    if-eq v3, v5, :cond_1a

    .line 640
    .line 641
    move/from16 v15, v16

    .line 642
    .line 643
    goto :goto_f

    .line 644
    :cond_1a
    move v15, v11

    .line 645
    goto :goto_f

    .line 646
    :cond_1b
    move v15, v12

    .line 647
    goto :goto_f

    .line 648
    :cond_1c
    move v15, v14

    .line 649
    goto :goto_f

    .line 650
    :cond_1d
    const/4 v15, 0x2

    .line 651
    goto :goto_f

    .line 652
    :cond_1e
    move v15, v4

    .line 653
    goto :goto_f

    .line 654
    :cond_1f
    move v15, v6

    .line 655
    :goto_f
    add-int/lit8 v6, v15, -0x1

    .line 656
    .line 657
    if-eqz v15, :cond_30

    .line 658
    .line 659
    if-eqz v6, :cond_2e

    .line 660
    .line 661
    if-eq v6, v4, :cond_2c

    .line 662
    .line 663
    const/4 v5, 0x2

    .line 664
    if-eq v6, v5, :cond_2a

    .line 665
    .line 666
    if-eq v6, v14, :cond_28

    .line 667
    .line 668
    if-eq v6, v12, :cond_26

    .line 669
    .line 670
    if-eq v6, v11, :cond_25

    .line 671
    .line 672
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 673
    .line 674
    if-eq v15, v4, :cond_24

    .line 675
    .line 676
    if-eq v15, v5, :cond_23

    .line 677
    .line 678
    if-eq v15, v14, :cond_22

    .line 679
    .line 680
    if-eq v15, v12, :cond_21

    .line 681
    .line 682
    if-eq v15, v11, :cond_20

    .line 683
    .line 684
    const-string v2, "VALUE_NOT_SET"

    .line 685
    .line 686
    goto :goto_10

    .line 687
    :cond_20
    const-string v2, "BYTES_VALUE"

    .line 688
    .line 689
    goto :goto_10

    .line 690
    :cond_21
    const-string v2, "STRING_VALUE"

    .line 691
    .line 692
    goto :goto_10

    .line 693
    :cond_22
    const-string v2, "FLOAT_VALUE"

    .line 694
    .line 695
    goto :goto_10

    .line 696
    :cond_23
    const-string v2, "INT_VALUE"

    .line 697
    .line 698
    goto :goto_10

    .line 699
    :cond_24
    const-string v2, "BOOL_VALUE"

    .line 700
    .line 701
    :goto_10
    const-string v3, "Flag value uses unknown value type "

    .line 702
    .line 703
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 704
    .line 705
    .line 706
    move-result-object v2

    .line 707
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 708
    .line 709
    .line 710
    throw v0

    .line 711
    :cond_25
    move-object/from16 v5, v17

    .line 712
    .line 713
    const/4 v6, 0x7

    .line 714
    goto/16 :goto_15

    .line 715
    .line 716
    :cond_26
    new-instance v5, Laect;

    .line 717
    .line 718
    const/4 v6, 0x7

    .line 719
    if-ne v3, v6, :cond_27

    .line 720
    .line 721
    iget-object v3, v13, Laeco;->value_:Ljava/lang/Object;

    .line 722
    .line 723
    check-cast v3, Laefu;

    .line 724
    .line 725
    goto :goto_11

    .line 726
    :cond_27
    sget-object v3, Laefu;->d:Laefu;

    .line 727
    .line 728
    :goto_11
    invoke-direct {v5, v3}, Laect;-><init>(Ljava/lang/Object;)V

    .line 729
    .line 730
    .line 731
    goto :goto_15

    .line 732
    :cond_28
    const/4 v6, 0x7

    .line 733
    new-instance v5, Laect;

    .line 734
    .line 735
    const-string v11, ""

    .line 736
    .line 737
    const/4 v12, 0x6

    .line 738
    if-ne v3, v12, :cond_29

    .line 739
    .line 740
    iget-object v3, v13, Laeco;->value_:Ljava/lang/Object;

    .line 741
    .line 742
    move-object v11, v3

    .line 743
    check-cast v11, Ljava/lang/String;

    .line 744
    .line 745
    :cond_29
    invoke-direct {v5, v11}, Laect;-><init>(Ljava/lang/Object;)V

    .line 746
    .line 747
    .line 748
    goto :goto_15

    .line 749
    :cond_2a
    const/4 v6, 0x7

    .line 750
    new-instance v5, Laect;

    .line 751
    .line 752
    if-ne v3, v11, :cond_2b

    .line 753
    .line 754
    iget-object v3, v13, Laeco;->value_:Ljava/lang/Object;

    .line 755
    .line 756
    check-cast v3, Ljava/lang/Float;

    .line 757
    .line 758
    invoke-virtual {v3}, Ljava/lang/Float;->floatValue()F

    .line 759
    .line 760
    .line 761
    move-result v3

    .line 762
    goto :goto_12

    .line 763
    :cond_2b
    const/4 v3, 0x0

    .line 764
    :goto_12
    invoke-direct {v5, v3}, Laect;-><init>(F)V

    .line 765
    .line 766
    .line 767
    goto :goto_15

    .line 768
    :cond_2c
    move v6, v5

    .line 769
    new-instance v5, Laect;

    .line 770
    .line 771
    if-ne v3, v12, :cond_2d

    .line 772
    .line 773
    iget-object v3, v13, Laeco;->value_:Ljava/lang/Object;

    .line 774
    .line 775
    check-cast v3, Ljava/lang/Long;

    .line 776
    .line 777
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 778
    .line 779
    .line 780
    move-result-wide v11

    .line 781
    goto :goto_13

    .line 782
    :cond_2d
    const-wide/16 v11, 0x0

    .line 783
    .line 784
    :goto_13
    invoke-direct {v5, v11, v12}, Laect;-><init>(J)V

    .line 785
    .line 786
    .line 787
    goto :goto_15

    .line 788
    :cond_2e
    move v6, v5

    .line 789
    new-instance v5, Laect;

    .line 790
    .line 791
    if-ne v3, v14, :cond_2f

    .line 792
    .line 793
    iget-object v3, v13, Laeco;->value_:Ljava/lang/Object;

    .line 794
    .line 795
    check-cast v3, Ljava/lang/Boolean;

    .line 796
    .line 797
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 798
    .line 799
    .line 800
    move-result v3

    .line 801
    goto :goto_14

    .line 802
    :cond_2f
    move/from16 v3, v16

    .line 803
    .line 804
    :goto_14
    invoke-direct {v5, v3}, Laect;-><init>(Z)V

    .line 805
    .line 806
    .line 807
    goto :goto_15

    .line 808
    :cond_30
    throw v17

    .line 809
    :cond_31
    move/from16 v16, v3

    .line 810
    .line 811
    move v6, v5

    .line 812
    const/16 v17, 0x0

    .line 813
    .line 814
    move-object/from16 v5, v17

    .line 815
    .line 816
    :goto_15
    if-eqz v5, :cond_32

    .line 817
    .line 818
    invoke-interface {v10}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 819
    .line 820
    .line 821
    move-result-object v3

    .line 822
    check-cast v3, Ljava/lang/String;

    .line 823
    .line 824
    invoke-interface {v9, v3, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1c
    .catch Ljava/lang/RuntimeException; {:try_start_1c .. :try_end_1c} :catch_a
    .catchall {:try_start_1c .. :try_end_1c} :catchall_6

    .line 825
    .line 826
    .line 827
    :cond_32
    move v5, v6

    .line 828
    move/from16 v3, v16

    .line 829
    .line 830
    goto/16 :goto_9

    .line 831
    .line 832
    :catch_a
    move-exception v0

    .line 833
    :try_start_1d
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 834
    .line 835
    invoke-interface {v10}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 836
    .line 837
    .line 838
    move-result-object v3

    .line 839
    check-cast v3, Ljava/lang/String;

    .line 840
    .line 841
    new-instance v4, Ljava/lang/StringBuilder;

    .line 842
    .line 843
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 844
    .line 845
    .line 846
    const-string v5, "Unable to resolve HTTP flag `"

    .line 847
    .line 848
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 849
    .line 850
    .line 851
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 852
    .line 853
    .line 854
    const/16 v3, 0x60

    .line 855
    .line 856
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 857
    .line 858
    .line 859
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 860
    .line 861
    .line 862
    move-result-object v3

    .line 863
    invoke-direct {v2, v3, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 864
    .line 865
    .line 866
    throw v2

    .line 867
    :cond_33
    move/from16 v16, v3

    .line 868
    .line 869
    new-instance v0, Lzxb;

    .line 870
    .line 871
    invoke-direct {v0, v9}, Lzxb;-><init>(Ljava/lang/Object;)V
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_6

    .line 872
    .line 873
    .line 874
    :try_start_1e
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 875
    .line 876
    .line 877
    sput-object v0, Laecs;->c:Lzxb;

    .line 878
    .line 879
    invoke-virtual {v0}, Lzxb;->C()Ljava/util/Map;

    .line 880
    .line 881
    .line 882
    move-result-object v0

    .line 883
    const-string v3, "Cronet_log_me"

    .line 884
    .line 885
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 886
    .line 887
    .line 888
    move-result-object v0

    .line 889
    check-cast v0, Laect;

    .line 890
    .line 891
    if-eqz v0, :cond_35

    .line 892
    .line 893
    const-string v3, "HTTP flags log line (%s): %s"

    .line 894
    .line 895
    if-eqz p1, :cond_34

    .line 896
    .line 897
    const-string v5, "API"

    .line 898
    .line 899
    goto :goto_16

    .line 900
    :cond_34
    const-string v5, "Impl"

    .line 901
    .line 902
    :goto_16
    invoke-virtual {v0}, Laect;->a()Ljava/lang/String;

    .line 903
    .line 904
    .line 905
    move-result-object v0

    .line 906
    const/4 v6, 0x2

    .line 907
    new-array v6, v6, [Ljava/lang/Object;

    .line 908
    .line 909
    aput-object v5, v6, v16

    .line 910
    .line 911
    aput-object v0, v6, v4

    .line 912
    .line 913
    invoke-static {v3, v6}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 914
    .line 915
    .line 916
    move-result-object v0

    .line 917
    invoke-static {v2, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 918
    .line 919
    .line 920
    :cond_35
    sget-object v0, Laecs;->c:Lzxb;
    :try_end_1e
    .catchall {:try_start_1e .. :try_end_1e} :catchall_8

    .line 921
    .line 922
    :try_start_1f
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 923
    .line 924
    .line 925
    monitor-exit v1
    :try_end_1f
    .catchall {:try_start_1f .. :try_end_1f} :catchall_a

    .line 926
    return-object v0

    .line 927
    :catchall_6
    move-exception v0

    .line 928
    move-object v2, v0

    .line 929
    :try_start_20
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_20
    .catchall {:try_start_20 .. :try_end_20} :catchall_7

    .line 930
    .line 931
    .line 932
    goto :goto_17

    .line 933
    :catchall_7
    move-exception v0

    .line 934
    :try_start_21
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 935
    .line 936
    .line 937
    :goto_17
    throw v2
    :try_end_21
    .catchall {:try_start_21 .. :try_end_21} :catchall_8

    .line 938
    :catchall_8
    move-exception v0

    .line 939
    move-object v2, v0

    .line 940
    :try_start_22
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_22
    .catchall {:try_start_22 .. :try_end_22} :catchall_9

    .line 941
    .line 942
    .line 943
    goto :goto_18

    .line 944
    :catchall_9
    move-exception v0

    .line 945
    :try_start_23
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 946
    .line 947
    .line 948
    :goto_18
    throw v2

    .line 949
    :goto_19
    monitor-exit v1
    :try_end_23
    .catchall {:try_start_23 .. :try_end_23} :catchall_a

    .line 950
    throw v0

    .line 951
    :catchall_a
    move-exception v0

    .line 952
    goto :goto_19
.end method
