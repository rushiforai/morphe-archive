.class public final synthetic Luhl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lukz;


# instance fields
.field public final synthetic a:Lulo;

.field public final synthetic b:Ljava/io/File;


# direct methods
.method public synthetic constructor <init>(Lulo;Ljava/io/File;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luhl;->a:Lulo;

    .line 5
    .line 6
    iput-object p2, p0, Luhl;->b:Ljava/io/File;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lujh;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget-object p1, p0, Luhl;->a:Lulo;

    .line 2
    .line 3
    iget-object p0, p0, Luhl;->b:Ljava/io/File;

    .line 4
    .line 5
    :try_start_0
    invoke-virtual {p1}, Lulo;->n()Lukc;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    const-string v0, "manifest_instance"

    .line 10
    .line 11
    invoke-virtual {p1, v0}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Luhz;
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    .line 17
    if-eqz p1, :cond_5

    .line 18
    .line 19
    new-instance v0, Lxnu;

    .line 20
    .line 21
    invoke-direct {v0}, Lxnu;-><init>()V

    .line 22
    .line 23
    .line 24
    :try_start_1
    new-instance v1, Ljava/io/FileOutputStream;

    .line 25
    .line 26
    invoke-direct {v1, p0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v1}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 30
    .line 31
    .line 32
    new-instance p0, Lxnu;

    .line 33
    .line 34
    invoke-direct {p0}, Lxnu;-><init>()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 35
    .line 36
    .line 37
    :try_start_2
    new-instance v2, Landroid/util/JsonWriter;

    .line 38
    .line 39
    new-instance v3, Ljava/io/OutputStreamWriter;

    .line 40
    .line 41
    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 42
    .line 43
    invoke-direct {v3, v1, v4}, Ljava/io/OutputStreamWriter;-><init>(Ljava/io/OutputStream;Ljava/nio/charset/Charset;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p0, v3}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 47
    .line 48
    .line 49
    invoke-direct {v2, v3}, Landroid/util/JsonWriter;-><init>(Ljava/io/Writer;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p0, v2}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 53
    .line 54
    .line 55
    const-string v1, "  "

    .line 56
    .line 57
    invoke-virtual {v2, v1}, Landroid/util/JsonWriter;->setIndent(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v2}, Landroid/util/JsonWriter;->beginObject()Landroid/util/JsonWriter;

    .line 61
    .line 62
    .line 63
    const-string v1, "packs"

    .line 64
    .line 65
    invoke-virtual {v2, v1}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v2}, Landroid/util/JsonWriter;->beginArray()Landroid/util/JsonWriter;

    .line 69
    .line 70
    .line 71
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    check-cast v1, Lwyx;

    .line 76
    .line 77
    const/4 v3, 0x0

    .line 78
    invoke-virtual {v1, v3}, Lwyx;->E(I)Lxfp;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 83
    .line 84
    .line 85
    move-result v4

    .line 86
    if-eqz v4, :cond_4

    .line 87
    .line 88
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    check-cast v4, Lulo;

    .line 93
    .line 94
    invoke-virtual {v2}, Landroid/util/JsonWriter;->beginObject()Landroid/util/JsonWriter;

    .line 95
    .line 96
    .line 97
    invoke-virtual {v4}, Lulo;->o()Lukd;

    .line 98
    .line 99
    .line 100
    move-result-object v5

    .line 101
    const-string v6, "namespace"

    .line 102
    .line 103
    invoke-virtual {v2, v6}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 104
    .line 105
    .line 106
    move-result-object v6

    .line 107
    move-object v7, v5

    .line 108
    check-cast v7, Luix;

    .line 109
    .line 110
    iget-object v7, v7, Luix;->a:Ljava/lang/String;

    .line 111
    .line 112
    invoke-virtual {v6, v7}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 113
    .line 114
    .line 115
    const-string v6, "name"

    .line 116
    .line 117
    invoke-virtual {v2, v6}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 118
    .line 119
    .line 120
    move-result-object v6

    .line 121
    check-cast v5, Luix;

    .line 122
    .line 123
    iget-object v5, v5, Luix;->b:Ljava/lang/String;

    .line 124
    .line 125
    invoke-virtual {v6, v5}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 126
    .line 127
    .line 128
    const-string v5, "compressed_size"

    .line 129
    .line 130
    invoke-virtual {v2, v5}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 131
    .line 132
    .line 133
    move-result-object v5

    .line 134
    invoke-virtual {v4}, Lulo;->c()J

    .line 135
    .line 136
    .line 137
    move-result-wide v6

    .line 138
    invoke-virtual {v5, v6, v7}, Landroid/util/JsonWriter;->value(J)Landroid/util/JsonWriter;

    .line 139
    .line 140
    .line 141
    const-string v5, "size"

    .line 142
    .line 143
    invoke-virtual {v2, v5}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 144
    .line 145
    .line 146
    move-result-object v5

    .line 147
    invoke-virtual {v4}, Lulo;->d()J

    .line 148
    .line 149
    .line 150
    move-result-wide v6

    .line 151
    invoke-virtual {v5, v6, v7}, Landroid/util/JsonWriter;->value(J)Landroid/util/JsonWriter;

    .line 152
    .line 153
    .line 154
    const-string v5, "verify_sizes"

    .line 155
    .line 156
    invoke-virtual {v2, v5}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 157
    .line 158
    .line 159
    move-result-object v5

    .line 160
    invoke-virtual {v4}, Lulo;->m()Z

    .line 161
    .line 162
    .line 163
    move-result v6

    .line 164
    invoke-virtual {v5, v6}, Landroid/util/JsonWriter;->value(Z)Landroid/util/JsonWriter;

    .line 165
    .line 166
    .line 167
    const-string v5, "download_priority"

    .line 168
    .line 169
    invoke-virtual {v2, v5}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 170
    .line 171
    .line 172
    move-result-object v5

    .line 173
    invoke-virtual {v4}, Lulo;->a()I

    .line 174
    .line 175
    .line 176
    move-result v6

    .line 177
    int-to-long v6, v6

    .line 178
    invoke-virtual {v5, v6, v7}, Landroid/util/JsonWriter;->value(J)Landroid/util/JsonWriter;

    .line 179
    .line 180
    .line 181
    invoke-virtual {v4}, Lulo;->l()Ljava/util/Date;

    .line 182
    .line 183
    .line 184
    move-result-object v5

    .line 185
    sget-object v6, Lulo;->p:Ljava/util/Date;

    .line 186
    .line 187
    invoke-virtual {v5, v6}, Ljava/util/Date;->equals(Ljava/lang/Object;)Z

    .line 188
    .line 189
    .line 190
    move-result v5

    .line 191
    if-nez v5, :cond_0

    .line 192
    .line 193
    new-instance v5, Ljava/text/SimpleDateFormat;

    .line 194
    .line 195
    const-string v6, "yyyy-MM-dd\'T\'HH:mm:ssX"

    .line 196
    .line 197
    sget-object v7, Luha;->a:Ljava/util/Locale;

    .line 198
    .line 199
    invoke-direct {v5, v6, v7}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 200
    .line 201
    .line 202
    const-string v6, "expiry_date"

    .line 203
    .line 204
    invoke-virtual {v2, v6}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 205
    .line 206
    .line 207
    move-result-object v6

    .line 208
    invoke-virtual {v4}, Lulo;->l()Ljava/util/Date;

    .line 209
    .line 210
    .line 211
    move-result-object v7

    .line 212
    invoke-virtual {v5, v7}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object v5

    .line 216
    invoke-virtual {v6, v5}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 217
    .line 218
    .line 219
    :cond_0
    const-string v5, "download_urls"

    .line 220
    .line 221
    invoke-virtual {v2, v5}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 222
    .line 223
    .line 224
    invoke-virtual {v2}, Landroid/util/JsonWriter;->beginArray()Landroid/util/JsonWriter;

    .line 225
    .line 226
    .line 227
    invoke-virtual {v4}, Lulo;->g()Lwyx;

    .line 228
    .line 229
    .line 230
    move-result-object v5

    .line 231
    move-object v6, v5

    .line 232
    check-cast v6, Lxed;

    .line 233
    .line 234
    iget v6, v6, Lxed;->d:I

    .line 235
    .line 236
    move v7, v3

    .line 237
    :goto_1
    if-ge v7, v6, :cond_1

    .line 238
    .line 239
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v8

    .line 243
    check-cast v8, Ljava/lang/String;

    .line 244
    .line 245
    invoke-virtual {v2, v8}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 246
    .line 247
    .line 248
    add-int/lit8 v7, v7, 0x1

    .line 249
    .line 250
    goto :goto_1

    .line 251
    :cond_1
    invoke-virtual {v2}, Landroid/util/JsonWriter;->endArray()Landroid/util/JsonWriter;

    .line 252
    .line 253
    .line 254
    invoke-virtual {v4}, Lulo;->k()Ljava/lang/String;

    .line 255
    .line 256
    .line 257
    move-result-object v5

    .line 258
    if-eqz v5, :cond_2

    .line 259
    .line 260
    const-string v6, "download_packing_scheme"

    .line 261
    .line 262
    invoke-virtual {v2, v6}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 263
    .line 264
    .line 265
    invoke-virtual {v2, v5}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 266
    .line 267
    .line 268
    :cond_2
    const-string v5, "validation_schemes"

    .line 269
    .line 270
    invoke-virtual {v2, v5}, Landroid/util/JsonWriter;->name(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 271
    .line 272
    .line 273
    invoke-virtual {v2}, Landroid/util/JsonWriter;->beginArray()Landroid/util/JsonWriter;

    .line 274
    .line 275
    .line 276
    invoke-virtual {v4}, Lulo;->h()Lwyx;

    .line 277
    .line 278
    .line 279
    move-result-object v5

    .line 280
    move-object v6, v5

    .line 281
    check-cast v6, Lxed;

    .line 282
    .line 283
    iget v6, v6, Lxed;->d:I

    .line 284
    .line 285
    move v7, v3

    .line 286
    :goto_2
    if-ge v7, v6, :cond_3

    .line 287
    .line 288
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object v8

    .line 292
    check-cast v8, Ljava/lang/String;

    .line 293
    .line 294
    invoke-virtual {v2, v8}, Landroid/util/JsonWriter;->value(Ljava/lang/String;)Landroid/util/JsonWriter;

    .line 295
    .line 296
    .line 297
    add-int/lit8 v7, v7, 0x1

    .line 298
    .line 299
    goto :goto_2

    .line 300
    :cond_3
    invoke-virtual {v2}, Landroid/util/JsonWriter;->endArray()Landroid/util/JsonWriter;

    .line 301
    .line 302
    .line 303
    invoke-virtual {v4}, Lulo;->n()Lukc;

    .line 304
    .line 305
    .line 306
    move-result-object v4

    .line 307
    invoke-static {v2, v4}, Lswv;->a(Landroid/util/JsonWriter;Lukc;)V

    .line 308
    .line 309
    .line 310
    invoke-virtual {v2}, Landroid/util/JsonWriter;->endObject()Landroid/util/JsonWriter;

    .line 311
    .line 312
    .line 313
    goto/16 :goto_0

    .line 314
    .line 315
    :cond_4
    invoke-virtual {v2}, Landroid/util/JsonWriter;->endArray()Landroid/util/JsonWriter;

    .line 316
    .line 317
    .line 318
    invoke-virtual {p1}, Luhz;->d()Lukc;

    .line 319
    .line 320
    .line 321
    move-result-object v1

    .line 322
    invoke-static {v2, v1}, Lswv;->a(Landroid/util/JsonWriter;Lukc;)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {v2}, Landroid/util/JsonWriter;->endObject()Landroid/util/JsonWriter;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 326
    .line 327
    .line 328
    :try_start_3
    invoke-virtual {p0}, Lxnu;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 329
    .line 330
    .line 331
    invoke-virtual {v0}, Lxnu;->close()V

    .line 332
    .line 333
    .line 334
    invoke-virtual {p1}, Luhz;->e()Luld;

    .line 335
    .line 336
    .line 337
    move-result-object p0

    .line 338
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object p0

    .line 346
    new-instance p1, Lulj;

    .line 347
    .line 348
    const-string v0, "manifest-instance://"

    .line 349
    .line 350
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    invoke-direct {p1, p0}, Lulj;-><init>(Ljava/lang/String;)V

    .line 355
    .line 356
    .line 357
    return-object p1

    .line 358
    :catchall_0
    move-exception p1

    .line 359
    :try_start_4
    invoke-virtual {p0, p1}, Lxnu;->a(Ljava/lang/Throwable;)Ljava/lang/RuntimeException;

    .line 360
    .line 361
    .line 362
    move-result-object p1

    .line 363
    throw p1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 364
    :catchall_1
    move-exception p1

    .line 365
    :try_start_5
    invoke-virtual {p0}, Lxnu;->close()V

    .line 366
    .line 367
    .line 368
    throw p1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 369
    :catchall_2
    move-exception p0

    .line 370
    :try_start_6
    const-class p1, Ljava/lang/IllegalArgumentException;

    .line 371
    .line 372
    invoke-virtual {v0, p0, p1}, Lxnu;->b(Ljava/lang/Throwable;Ljava/lang/Class;)Ljava/lang/RuntimeException;

    .line 373
    .line 374
    .line 375
    move-result-object p0

    .line 376
    throw p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 377
    :catchall_3
    move-exception p0

    .line 378
    invoke-virtual {v0}, Lxnu;->close()V

    .line 379
    .line 380
    .line 381
    throw p0

    .line 382
    :cond_5
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 383
    .line 384
    const-string p1, "Expected extra is not present: manifest_instance"

    .line 385
    .line 386
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 387
    .line 388
    .line 389
    throw p0

    .line 390
    :catch_0
    move-exception p0

    .line 391
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 392
    .line 393
    const-string v0, "Unexpected superpack manifest object type"

    .line 394
    .line 395
    invoke-direct {p1, v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 396
    .line 397
    .line 398
    throw p1
.end method
