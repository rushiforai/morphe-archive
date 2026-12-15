.class public final Lhfp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lhfq;


# direct methods
.method public constructor <init>(Lhfq;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhfp;->a:Lhfq;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object p0, Lhfq;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    sget-object p0, Lhfq;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/16 v4, 0x99

    .line 14
    .line 15
    const-string v5, "ManualEditDetector.java"

    .line 16
    .line 17
    const-string v1, "Failed to download vocabulary file"

    .line 18
    .line 19
    const-string v2, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/ManualEditDetector$1"

    .line 20
    .line 21
    const-string v3, "onFailure"

    .line 22
    .line 23
    move-object v6, p1

    .line 24
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 19

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    check-cast v1, Ljava/io/File;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_8

    .line 7
    .line 8
    move-object/from16 v0, p0

    .line 9
    .line 10
    iget-object v3, v0, Lhfp;->a:Lhfq;

    .line 11
    .line 12
    new-instance v4, Ljava/util/HashSet;

    .line 13
    .line 14
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 15
    .line 16
    .line 17
    new-instance v5, Ljava/util/HashSet;

    .line 18
    .line 19
    invoke-direct {v5}, Ljava/util/HashSet;-><init>()V

    .line 20
    .line 21
    .line 22
    const-string v11, "ManualEditDetector.java"

    .line 23
    .line 24
    const-string v13, "ManualEditDetector.java"

    .line 25
    .line 26
    :try_start_0
    new-instance v6, Ljava/io/InputStreamReader;

    .line 27
    .line 28
    iget-object v0, v3, Lhfq;->h:Landroid/content/Context;

    .line 29
    .line 30
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    const v7, 0x7f130048

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0, v7}, Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sget-object v7, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 42
    .line 43
    invoke-direct {v6, v0, v7}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/nio/charset/Charset;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 44
    .line 45
    .line 46
    :try_start_1
    new-instance v7, Ljava/io/BufferedReader;

    .line 47
    .line 48
    invoke-direct {v7, v6}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 49
    .line 50
    .line 51
    :goto_0
    :try_start_2
    invoke-virtual {v7}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    if-eqz v0, :cond_0

    .line 56
    .line 57
    sget-object v8, Lhfq;->d:Ljava/util/regex/Pattern;

    .line 58
    .line 59
    invoke-virtual {v8, v0}, Ljava/util/regex/Pattern;->split(Ljava/lang/CharSequence;)[Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-static {v0}, Lj$/util/DesugarArrays;->stream([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    new-instance v8, Labs;

    .line 68
    .line 69
    const/16 v9, 0xb

    .line 70
    .line 71
    invoke-direct {v8, v3, v9}, Labs;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    invoke-interface {v0, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    new-instance v8, Lgts;

    .line 79
    .line 80
    const/4 v9, 0x5

    .line 81
    invoke-direct {v8, v9}, Lgts;-><init>(I)V

    .line 82
    .line 83
    .line 84
    invoke-interface {v0, v8}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    sget-object v8, Lwwd;->a:Lj$/util/stream/Collector;

    .line 89
    .line 90
    invoke-interface {v0, v8}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    check-cast v0, Ljava/util/Collection;

    .line 95
    .line 96
    invoke-interface {v5, v0}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 97
    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_0
    :try_start_3
    invoke-virtual {v7}, Ljava/io/BufferedReader;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 101
    .line 102
    .line 103
    :try_start_4
    invoke-virtual {v6}, Ljava/io/InputStreamReader;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 104
    .line 105
    .line 106
    goto :goto_3

    .line 107
    :catchall_0
    move-exception v0

    .line 108
    move-object v8, v0

    .line 109
    :try_start_5
    invoke-virtual {v7}, Ljava/io/BufferedReader;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :catchall_1
    move-exception v0

    .line 114
    :try_start_6
    invoke-virtual {v8, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 115
    .line 116
    .line 117
    :goto_1
    throw v8
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 118
    :catchall_2
    move-exception v0

    .line 119
    move-object v7, v0

    .line 120
    :try_start_7
    invoke-virtual {v6}, Ljava/io/InputStreamReader;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 121
    .line 122
    .line 123
    goto :goto_2

    .line 124
    :catchall_3
    move-exception v0

    .line 125
    :try_start_8
    invoke-virtual {v7, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 126
    .line 127
    .line 128
    :goto_2
    throw v7
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_0

    .line 129
    :catch_0
    move-exception v0

    .line 130
    move-object v12, v0

    .line 131
    sget-object v0, Lhfq;->a:Lxhg;

    .line 132
    .line 133
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 134
    .line 135
    .line 136
    move-result-object v6

    .line 137
    const-string v9, "getHomophones"

    .line 138
    .line 139
    const/16 v10, 0x10e

    .line 140
    .line 141
    const-string v7, "Failed to read homophone lookup file"

    .line 142
    .line 143
    const-string v8, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/ManualEditDetector"

    .line 144
    .line 145
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 146
    .line 147
    .line 148
    :goto_3
    sget-object v0, Lhfq;->a:Lxhg;

    .line 149
    .line 150
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    check-cast v0, Lxhd;

    .line 155
    .line 156
    const-string v6, "getHomophones"

    .line 157
    .line 158
    const/16 v7, 0x110

    .line 159
    .line 160
    const-string v8, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/ManualEditDetector"

    .line 161
    .line 162
    invoke-interface {v0, v8, v6, v7, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    check-cast v0, Lxhd;

    .line 167
    .line 168
    invoke-interface {v5}, Ljava/util/Set;->size()I

    .line 169
    .line 170
    .line 171
    move-result v6

    .line 172
    const-string v7, "Loaded %d homophones"

    .line 173
    .line 174
    invoke-interface {v0, v7, v6}, Lxhd;->u(Ljava/lang/String;I)V

    .line 175
    .line 176
    .line 177
    :try_start_9
    invoke-static {v1}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 182
    .line 183
    invoke-static {v0, v1}, Lj$/nio/file/Files;->newBufferedReader(Lj$/nio/file/Path;Ljava/nio/charset/Charset;)Ljava/io/BufferedReader;

    .line 184
    .line 185
    .line 186
    move-result-object v1
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_1

    .line 187
    :goto_4
    :try_start_a
    invoke-interface {v4}, Ljava/util/Set;->size()I

    .line 188
    .line 189
    .line 190
    move-result v0

    .line 191
    const/16 v6, 0x2710

    .line 192
    .line 193
    if-ge v0, v6, :cond_5

    .line 194
    .line 195
    invoke-virtual {v1}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    if-eqz v0, :cond_5

    .line 200
    .line 201
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    iget-object v6, v3, Lhfq;->j:Ljava/util/Locale;

    .line 206
    .line 207
    invoke-virtual {v0, v6}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 212
    .line 213
    .line 214
    move-result v6

    .line 215
    if-eqz v6, :cond_4

    .line 216
    .line 217
    move v7, v2

    .line 218
    :goto_5
    if-ge v7, v6, :cond_3

    .line 219
    .line 220
    invoke-virtual {v0, v7}, Ljava/lang/String;->charAt(I)C

    .line 221
    .line 222
    .line 223
    move-result v9

    .line 224
    const/16 v10, 0x61

    .line 225
    .line 226
    if-lt v9, v10, :cond_1

    .line 227
    .line 228
    const/16 v10, 0x7a

    .line 229
    .line 230
    if-le v9, v10, :cond_2

    .line 231
    .line 232
    :cond_1
    const/16 v10, 0x41

    .line 233
    .line 234
    if-lt v9, v10, :cond_4

    .line 235
    .line 236
    const/16 v10, 0x5a

    .line 237
    .line 238
    if-gt v9, v10, :cond_4

    .line 239
    .line 240
    :cond_2
    add-int/lit8 v7, v7, 0x1

    .line 241
    .line 242
    goto :goto_5

    .line 243
    :cond_3
    invoke-interface {v5, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 244
    .line 245
    .line 246
    move-result v6

    .line 247
    if-nez v6, :cond_4

    .line 248
    .line 249
    invoke-interface {v4, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 250
    .line 251
    .line 252
    :cond_4
    goto :goto_4

    .line 253
    :cond_5
    if-eqz v1, :cond_6

    .line 254
    .line 255
    :try_start_b
    invoke-virtual {v1}, Ljava/io/BufferedReader;->close()V
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_1

    .line 256
    .line 257
    .line 258
    :cond_6
    sget-object v0, Lhfq;->a:Lxhg;

    .line 259
    .line 260
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 261
    .line 262
    .line 263
    move-result-object v0

    .line 264
    check-cast v0, Lxhd;

    .line 265
    .line 266
    const-string v1, "updateCommonWordsNoHomophones"

    .line 267
    .line 268
    const/16 v3, 0xe6

    .line 269
    .line 270
    invoke-interface {v0, v8, v1, v3, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 271
    .line 272
    .line 273
    move-result-object v0

    .line 274
    check-cast v0, Lxhd;

    .line 275
    .line 276
    invoke-interface {v4}, Ljava/util/Set;->size()I

    .line 277
    .line 278
    .line 279
    move-result v1

    .line 280
    const-string v3, "Loaded %d common words"

    .line 281
    .line 282
    invoke-interface {v0, v3, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 283
    .line 284
    .line 285
    sget-object v0, Lhfq;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 286
    .line 287
    invoke-static {v4}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 288
    .line 289
    .line 290
    move-result-object v1

    .line 291
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 292
    .line 293
    .line 294
    sget-object v0, Lhfq;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 295
    .line 296
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 297
    .line 298
    .line 299
    goto :goto_7

    .line 300
    :catchall_4
    move-exception v0

    .line 301
    move-object v3, v0

    .line 302
    if-eqz v1, :cond_7

    .line 303
    .line 304
    :try_start_c
    invoke-virtual {v1}, Ljava/io/BufferedReader;->close()V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 305
    .line 306
    .line 307
    goto :goto_6

    .line 308
    :catchall_5
    move-exception v0

    .line 309
    :try_start_d
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 310
    .line 311
    .line 312
    :cond_7
    :goto_6
    throw v3
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_1

    .line 313
    :catch_1
    move-exception v0

    .line 314
    move-object/from16 v18, v0

    .line 315
    .line 316
    sget-object v0, Lhfq;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 317
    .line 318
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 319
    .line 320
    .line 321
    sget-object v0, Lhfq;->a:Lxhg;

    .line 322
    .line 323
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 324
    .line 325
    .line 326
    move-result-object v12

    .line 327
    const-string v15, "updateCommonWordsNoHomophones"

    .line 328
    .line 329
    const/16 v16, 0xe3

    .line 330
    .line 331
    move-object/from16 v17, v13

    .line 332
    .line 333
    const-string v13, "Failed to read vocabulary file"

    .line 334
    .line 335
    const-string v14, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/ManualEditDetector"

    .line 336
    .line 337
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 338
    .line 339
    .line 340
    goto :goto_7

    .line 341
    :cond_8
    sget-object v0, Lhfq;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 342
    .line 343
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 344
    .line 345
    .line 346
    sget-object v0, Lhfq;->a:Lxhg;

    .line 347
    .line 348
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    check-cast v0, Lxhd;

    .line 353
    .line 354
    const/16 v1, 0x92

    .line 355
    .line 356
    const-string v2, "ManualEditDetector.java"

    .line 357
    .line 358
    const-string v3, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/ManualEditDetector$1"

    .line 359
    .line 360
    const-string v4, "onSuccess"

    .line 361
    .line 362
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    check-cast v0, Lxhd;

    .line 367
    .line 368
    const-string v1, "Failed to download vocabulary file"

    .line 369
    .line 370
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 371
    .line 372
    .line 373
    :goto_7
    return-void
.end method
