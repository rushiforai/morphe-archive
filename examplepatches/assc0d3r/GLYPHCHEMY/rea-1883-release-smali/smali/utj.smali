.class public final synthetic Lutj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lutk;

.field public final synthetic b:Luti;


# direct methods
.method public synthetic constructor <init>(Lutk;Luti;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lutj;->a:Lutk;

    .line 5
    .line 6
    iput-object p2, p0, Lutj;->b:Luti;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    iget-object v0, p0, Lutj;->a:Lutk;

    .line 2
    .line 3
    iget-object v1, v0, Lutk;->d:Laawz;

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    sget-object v1, Lutd;->a:Lutd;

    .line 10
    .line 11
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-static {}, Landroid/os/Process;->myPid()I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    int-to-long v4, v4

    .line 20
    invoke-virtual {v1}, Laawz;->O()V

    .line 21
    .line 22
    .line 23
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 24
    .line 25
    check-cast v6, Lutd;

    .line 26
    .line 27
    iget v7, v6, Lutd;->b:I

    .line 28
    .line 29
    or-int/2addr v7, v3

    .line 30
    iput v7, v6, Lutd;->b:I

    .line 31
    .line 32
    iput-wide v4, v6, Lutd;->c:J

    .line 33
    .line 34
    iget-object v4, v0, Lutk;->c:Lmph;

    .line 35
    .line 36
    invoke-interface {v4}, Lmph;->e()Lj$/time/Instant;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 41
    .line 42
    .line 43
    move-result-wide v4

    .line 44
    invoke-static {v4, v5}, Labak;->b(J)Laazg;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    invoke-virtual {v1}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast v5, Lutd;

    .line 54
    .line 55
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    iput-object v4, v5, Lutd;->d:Laazg;

    .line 59
    .line 60
    iget v4, v5, Lutd;->b:I

    .line 61
    .line 62
    or-int/2addr v4, v2

    .line 63
    iput v4, v5, Lutd;->b:I

    .line 64
    .line 65
    iput-object v1, v0, Lutk;->d:Laawz;

    .line 66
    .line 67
    :cond_0
    iget-object p0, p0, Lutj;->b:Luti;

    .line 68
    .line 69
    iget-object v1, v0, Lutk;->d:Laawz;

    .line 70
    .line 71
    invoke-interface {p0, v1}, Luti;->a(Laawz;)Z

    .line 72
    .line 73
    .line 74
    move-result p0

    .line 75
    if-eqz p0, :cond_a

    .line 76
    .line 77
    iget-object p0, v0, Lutk;->e:Lvbf;

    .line 78
    .line 79
    iget-object v0, v0, Lutk;->d:Laawz;

    .line 80
    .line 81
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    check-cast v0, Lutd;

    .line 86
    .line 87
    iget v1, v0, Lutd;->b:I

    .line 88
    .line 89
    and-int/lit8 v4, v1, 0x1

    .line 90
    .line 91
    const-string v5, "write"

    .line 92
    .line 93
    const-string v6, "com/google/android/libraries/performance/primes/flightrecorder/FlightRecordWriterImpl"

    .line 94
    .line 95
    const-string v12, "FlightRecordWriterImpl.java"

    .line 96
    .line 97
    if-eqz v4, :cond_8

    .line 98
    .line 99
    and-int/2addr v1, v2

    .line 100
    if-eqz v1, :cond_8

    .line 101
    .line 102
    iget-wide v7, v0, Lutd;->c:J

    .line 103
    .line 104
    const-wide/16 v9, 0x0

    .line 105
    .line 106
    cmp-long v1, v7, v9

    .line 107
    .line 108
    if-ltz v1, :cond_8

    .line 109
    .line 110
    iget-object v1, v0, Lutd;->d:Laazg;

    .line 111
    .line 112
    if-nez v1, :cond_1

    .line 113
    .line 114
    sget-object v1, Laazg;->a:Laazg;

    .line 115
    .line 116
    :cond_1
    iget-wide v7, v1, Laazg;->b:J

    .line 117
    .line 118
    cmp-long v1, v7, v9

    .line 119
    .line 120
    if-ltz v1, :cond_8

    .line 121
    .line 122
    iget-object v1, p0, Lvbf;->a:Landroid/content/Context;

    .line 123
    .line 124
    new-instance v4, Ljava/io/File;

    .line 125
    .line 126
    invoke-virtual {v1}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 127
    .line 128
    .line 129
    move-result-object v1

    .line 130
    const-string v7, "flight_records"

    .line 131
    .line 132
    invoke-direct {v4, v1, v7}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    iget-object v1, p0, Lvbf;->b:Lmph;

    .line 136
    .line 137
    invoke-interface {v1}, Lmph;->e()Lj$/time/Instant;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    invoke-virtual {v1}, Lj$/time/Instant;->getEpochSecond()J

    .line 142
    .line 143
    .line 144
    move-result-wide v7

    .line 145
    invoke-static {v4, v7, v8}, Lvbf;->a(Ljava/io/File;J)V

    .line 146
    .line 147
    .line 148
    iget-object v1, v0, Lutd;->d:Laazg;

    .line 149
    .line 150
    if-nez v1, :cond_2

    .line 151
    .line 152
    sget-object v1, Laazg;->a:Laazg;

    .line 153
    .line 154
    :cond_2
    const-wide/32 v9, -0x2a300

    .line 155
    .line 156
    .line 157
    add-long/2addr v7, v9

    .line 158
    iget-wide v9, v1, Laazg;->b:J

    .line 159
    .line 160
    cmp-long v1, v9, v7

    .line 161
    .line 162
    if-ltz v1, :cond_9

    .line 163
    .line 164
    invoke-virtual {v4}, Ljava/io/File;->exists()Z

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    if-nez v1, :cond_3

    .line 169
    .line 170
    invoke-virtual {v4}, Ljava/io/File;->mkdirs()Z

    .line 171
    .line 172
    .line 173
    move-result v1

    .line 174
    if-nez v1, :cond_3

    .line 175
    .line 176
    sget-object p0, Lusp;->a:Lxhg;

    .line 177
    .line 178
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    check-cast p0, Lxhd;

    .line 183
    .line 184
    const/16 v0, 0x3a

    .line 185
    .line 186
    invoke-interface {p0, v6, v5, v0, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    check-cast p0, Lxhd;

    .line 191
    .line 192
    const-string v0, "Failed to create flight records directory"

    .line 193
    .line 194
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    goto/16 :goto_1

    .line 198
    .line 199
    :cond_3
    new-instance v1, Ljava/io/File;

    .line 200
    .line 201
    sget-object v7, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 202
    .line 203
    iget-wide v8, v0, Lutd;->c:J

    .line 204
    .line 205
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 206
    .line 207
    .line 208
    move-result-object v8

    .line 209
    iget-object v9, v0, Lutd;->d:Laazg;

    .line 210
    .line 211
    if-nez v9, :cond_4

    .line 212
    .line 213
    sget-object v9, Laazg;->a:Laazg;

    .line 214
    .line 215
    :cond_4
    iget-wide v9, v9, Laazg;->b:J

    .line 216
    .line 217
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 218
    .line 219
    .line 220
    move-result-object v9

    .line 221
    new-array v2, v2, [Ljava/lang/Object;

    .line 222
    .line 223
    const/4 v10, 0x0

    .line 224
    aput-object v8, v2, v10

    .line 225
    .line 226
    aput-object v9, v2, v3

    .line 227
    .line 228
    const-string v3, "%d_%s"

    .line 229
    .line 230
    invoke-static {v7, v3, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v2

    .line 234
    invoke-direct {v1, v4, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 235
    .line 236
    .line 237
    :try_start_0
    iget-object p0, p0, Lvbf;->c:Ljava/lang/Object;

    .line 238
    .line 239
    invoke-interface {p0, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 240
    .line 241
    .line 242
    move-result v2

    .line 243
    if-nez v2, :cond_6

    .line 244
    .line 245
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 246
    .line 247
    .line 248
    move-result v2

    .line 249
    if-eqz v2, :cond_6

    .line 250
    .line 251
    sget-object v2, Lusp;->a:Lxhg;

    .line 252
    .line 253
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 254
    .line 255
    .line 256
    move-result-object v2

    .line 257
    check-cast v2, Lxhd;

    .line 258
    .line 259
    const/16 v3, 0x43

    .line 260
    .line 261
    invoke-interface {v2, v6, v5, v3, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 262
    .line 263
    .line 264
    move-result-object v2

    .line 265
    check-cast v2, Lxhd;

    .line 266
    .line 267
    const-string v3, "File with pid %s and start time %s already exists, overwriting the previous record"

    .line 268
    .line 269
    iget-wide v4, v0, Lutd;->c:J

    .line 270
    .line 271
    new-instance v6, Luug;

    .line 272
    .line 273
    invoke-direct {v6, v4, v5}, Luug;-><init>(J)V

    .line 274
    .line 275
    .line 276
    iget-object v4, v0, Lutd;->d:Laazg;

    .line 277
    .line 278
    if-nez v4, :cond_5

    .line 279
    .line 280
    sget-object v4, Laazg;->a:Laazg;

    .line 281
    .line 282
    :cond_5
    iget-wide v4, v4, Laazg;->b:J

    .line 283
    .line 284
    new-instance v7, Luug;

    .line 285
    .line 286
    invoke-direct {v7, v4, v5}, Luug;-><init>(J)V

    .line 287
    .line 288
    .line 289
    invoke-interface {v2, v3, v6, v7}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    :cond_6
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 293
    .line 294
    .line 295
    move-result v2

    .line 296
    if-nez v2, :cond_7

    .line 297
    .line 298
    invoke-virtual {v1}, Ljava/io/File;->createNewFile()Z

    .line 299
    .line 300
    .line 301
    invoke-interface {p0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 302
    .line 303
    .line 304
    :cond_7
    new-instance p0, Ljava/io/FileOutputStream;

    .line 305
    .line 306
    invoke-direct {p0, v1}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 307
    .line 308
    .line 309
    :try_start_1
    invoke-virtual {v0, p0}, Laavp;->i(Ljava/io/OutputStream;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 310
    .line 311
    .line 312
    :try_start_2
    invoke-virtual {p0}, Ljava/io/FileOutputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 313
    .line 314
    .line 315
    goto :goto_2

    .line 316
    :catchall_0
    move-exception v0

    .line 317
    move-object v1, v0

    .line 318
    :try_start_3
    invoke-virtual {p0}, Ljava/io/FileOutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 319
    .line 320
    .line 321
    goto :goto_0

    .line 322
    :catchall_1
    move-exception v0

    .line 323
    move-object p0, v0

    .line 324
    :try_start_4
    invoke-virtual {v1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 325
    .line 326
    .line 327
    :goto_0
    throw v1
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 328
    :catch_0
    move-exception v0

    .line 329
    move-object p0, v0

    .line 330
    move-object v13, p0

    .line 331
    sget-object p0, Lusp;->a:Lxhg;

    .line 332
    .line 333
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 334
    .line 335
    .line 336
    move-result-object v7

    .line 337
    const-string v10, "write"

    .line 338
    .line 339
    const/16 v11, 0x56

    .line 340
    .line 341
    const-string v8, "Failed to write FlightRecord to file"

    .line 342
    .line 343
    const-string v9, "com/google/android/libraries/performance/primes/flightrecorder/FlightRecordWriterImpl"

    .line 344
    .line 345
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 346
    .line 347
    .line 348
    goto :goto_1

    .line 349
    :cond_8
    sget-object p0, Lusp;->a:Lxhg;

    .line 350
    .line 351
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 352
    .line 353
    .line 354
    move-result-object p0

    .line 355
    check-cast p0, Lxhd;

    .line 356
    .line 357
    const/16 v0, 0x2d

    .line 358
    .line 359
    invoke-interface {p0, v6, v5, v0, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    check-cast p0, Lxhd;

    .line 364
    .line 365
    const-string v0, "Invalid FlightRecord"

    .line 366
    .line 367
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    :cond_9
    :goto_1
    sget-object p0, Lusp;->a:Lxhg;

    .line 371
    .line 372
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 373
    .line 374
    .line 375
    move-result-object p0

    .line 376
    check-cast p0, Lxhd;

    .line 377
    .line 378
    const/16 v0, 0x56

    .line 379
    .line 380
    const-string v1, "FlightRecorderImpl.java"

    .line 381
    .line 382
    const-string v2, "com/google/android/libraries/performance/primes/flightrecorder/FlightRecorderImpl"

    .line 383
    .line 384
    const-string v3, "submitMutation"

    .line 385
    .line 386
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 387
    .line 388
    .line 389
    move-result-object p0

    .line 390
    check-cast p0, Lxhd;

    .line 391
    .line 392
    const-string v0, "Failed to write flight record to disk"

    .line 393
    .line 394
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 395
    .line 396
    .line 397
    :cond_a
    :goto_2
    return-void
.end method
