.class public final synthetic Ltle;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Z

.field public final synthetic b:Ltli;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(ZLtli;Ljava/lang/String;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Ltle;->a:Z

    .line 5
    .line 6
    iput-object p2, p0, Ltle;->b:Ltli;

    .line 7
    .line 8
    iput-object p3, p0, Ltle;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Ltle;->d:Ljava/lang/String;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    const-string v0, "dictation_debug_"

    .line 2
    .line 3
    const-string v1, "."

    .line 4
    .line 5
    iget-object v2, p0, Ltle;->b:Ltli;

    .line 6
    .line 7
    iget-boolean v3, p0, Ltle;->a:Z

    .line 8
    .line 9
    const-string v4, "startIfEnabled$<anonymous>"

    .line 10
    .line 11
    const-string v5, "com/google/android/libraries/inputmethod/voice/utils/DictationDebugAudioDumper"

    .line 12
    .line 13
    const-string v6, "DictationDebugAudioDumper.kt"

    .line 14
    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    sget-object v3, Ltli;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    const/16 v7, 0xa8

    .line 24
    .line 25
    invoke-interface {v3, v5, v4, v7, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Lxhd;

    .line 30
    .line 31
    const-string v7, "First dictation in session, deleting old debug audio files."

    .line 32
    .line 33
    invoke-interface {v3, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iget-object v3, v2, Ltli;->i:Landroid/content/Context;

    .line 37
    .line 38
    invoke-static {v3}, Lswn;->f(Landroid/content/Context;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    iget-object v3, p0, Ltle;->d:Ljava/lang/String;

    .line 42
    .line 43
    iget-object p0, p0, Ltle;->c:Ljava/lang/String;

    .line 44
    .line 45
    sget-object v7, Ltli;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 46
    .line 47
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 48
    .line 49
    .line 50
    move-result v7

    .line 51
    sget-object v8, Ltli;->a:Lxhg;

    .line 52
    .line 53
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v9

    .line 57
    const/16 v10, 0xac

    .line 58
    .line 59
    invoke-interface {v9, v5, v4, v10, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v9

    .line 63
    check-cast v9, Lxhd;

    .line 64
    .line 65
    const-string v10, "Starting audio dumper with mime-type: %s"

    .line 66
    .line 67
    invoke-interface {v9, v10, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    if-eqz v3, :cond_1

    .line 71
    .line 72
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 73
    .line 74
    .line 75
    move-result v9

    .line 76
    if-eqz v9, :cond_1

    .line 77
    .line 78
    sput-object v3, Ltli;->f:Ljava/lang/String;

    .line 79
    .line 80
    sget-object v9, Ltli;->g:Ljava/lang/String;

    .line 81
    .line 82
    if-nez v9, :cond_1

    .line 83
    .line 84
    sput-object v3, Ltli;->g:Ljava/lang/String;

    .line 85
    .line 86
    :cond_1
    const/4 v3, 0x0

    .line 87
    :try_start_0
    new-instance v9, Ljava/io/File;

    .line 88
    .line 89
    iget-object v10, v2, Ltli;->i:Landroid/content/Context;

    .line 90
    .line 91
    invoke-virtual {v10}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 92
    .line 93
    .line 94
    move-result-object v10

    .line 95
    const-string v11, "dictation-debug"

    .line 96
    .line 97
    invoke-direct {v9, v10, v11}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v9}, Ljava/io/File;->exists()Z

    .line 101
    .line 102
    .line 103
    move-result v10

    .line 104
    if-nez v10, :cond_2

    .line 105
    .line 106
    invoke-virtual {v9}, Ljava/io/File;->mkdirs()Z

    .line 107
    .line 108
    .line 109
    :cond_2
    invoke-virtual {v9}, Ljava/io/File;->getUsableSpace()J

    .line 110
    .line 111
    .line 112
    move-result-wide v10

    .line 113
    const-wide/32 v12, 0x500000

    .line 114
    .line 115
    .line 116
    cmp-long v10, v10, v12

    .line 117
    .line 118
    if-gez v10, :cond_3

    .line 119
    .line 120
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    const/16 v0, 0xba

    .line 125
    .line 126
    invoke-interface {p0, v5, v4, v0, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    check-cast p0, Lxhd;

    .line 131
    .line 132
    const-string v0, "Insufficient disk space."

    .line 133
    .line 134
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    sget-object p0, Lnqi;->b:Lnqi;

    .line 138
    .line 139
    new-instance v0, Ltfh;

    .line 140
    .line 141
    const/16 v1, 0xb

    .line 142
    .line 143
    invoke-direct {v0, v2, v1}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 144
    .line 145
    .line 146
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 147
    .line 148
    .line 149
    return-void

    .line 150
    :cond_3
    invoke-static {p0}, Lsld;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    const-string v10, "getFileExtension(...)"

    .line 155
    .line 156
    invoke-static {p0, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 160
    .line 161
    .line 162
    move-result v10
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 163
    const-string v11, ".wav"

    .line 164
    .line 165
    if-nez v10, :cond_4

    .line 166
    .line 167
    move-object p0, v11

    .line 168
    goto :goto_0

    .line 169
    :cond_4
    :try_start_1
    new-instance v10, Ljava/lang/StringBuilder;

    .line 170
    .line 171
    invoke-direct {v10, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    invoke-virtual {v10, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 175
    .line 176
    .line 177
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    :goto_0
    new-instance v1, Ljava/io/File;

    .line 182
    .line 183
    new-instance v10, Ljava/lang/StringBuilder;

    .line 184
    .line 185
    invoke-direct {v10, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v10, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 189
    .line 190
    .line 191
    invoke-virtual {v10, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 192
    .line 193
    .line 194
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v10

    .line 198
    invoke-direct {v1, v9, v10}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 199
    .line 200
    .line 201
    iput-object v1, v2, Ltli;->l:Ljava/io/File;

    .line 202
    .line 203
    new-instance v10, Ljava/io/BufferedOutputStream;

    .line 204
    .line 205
    new-instance v12, Ljava/io/FileOutputStream;

    .line 206
    .line 207
    invoke-direct {v12, v1}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 208
    .line 209
    .line 210
    invoke-direct {v10, v12}, Ljava/io/BufferedOutputStream;-><init>(Ljava/io/OutputStream;)V

    .line 211
    .line 212
    .line 213
    iput-object v10, v2, Ltli;->j:Ljava/io/OutputStream;

    .line 214
    .line 215
    const-wide/16 v12, 0x0

    .line 216
    .line 217
    iput-wide v12, v2, Ltli;->n:J

    .line 218
    .line 219
    iget-object v10, v2, Ltli;->o:Ljava/util/List;

    .line 220
    .line 221
    invoke-interface {v10}, Ljava/util/List;->clear()V

    .line 222
    .line 223
    .line 224
    iget-object v10, v2, Ltli;->p:Ljava/util/List;

    .line 225
    .line 226
    invoke-interface {v10}, Ljava/util/List;->clear()V

    .line 227
    .line 228
    .line 229
    iget-object v10, v2, Ltli;->q:Ljava/util/List;

    .line 230
    .line 231
    invoke-interface {v10}, Ljava/util/List;->clear()V

    .line 232
    .line 233
    .line 234
    iget-object v10, v2, Ltli;->r:Ljava/util/List;

    .line 235
    .line 236
    invoke-interface {v10}, Ljava/util/List;->clear()V

    .line 237
    .line 238
    .line 239
    new-instance v10, Ltlg;

    .line 240
    .line 241
    const/4 v12, 0x0

    .line 242
    invoke-direct {v10, v3, v12}, Ltlg;-><init>(Lpgo;Z)V

    .line 243
    .line 244
    .line 245
    iput-object v10, v2, Ltli;->s:Ltlg;

    .line 246
    .line 247
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 248
    .line 249
    .line 250
    move-result-object v10

    .line 251
    iput-object v10, v2, Ltli;->t:Lj$/time/Instant;

    .line 252
    .line 253
    invoke-static {p0, v11}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 254
    .line 255
    .line 256
    move-result p0

    .line 257
    if-eqz p0, :cond_5

    .line 258
    .line 259
    const/16 p0, 0x2c

    .line 260
    .line 261
    new-array p0, p0, [B

    .line 262
    .line 263
    iget-object v10, v2, Ltli;->j:Ljava/io/OutputStream;

    .line 264
    .line 265
    if-eqz v10, :cond_5

    .line 266
    .line 267
    invoke-virtual {v10, p0}, Ljava/io/OutputStream;->write([B)V

    .line 268
    .line 269
    .line 270
    :cond_5
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    const/16 v10, 0xd6

    .line 275
    .line 276
    invoke-interface {p0, v5, v4, v10, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    check-cast p0, Lxhd;

    .line 281
    .line 282
    const-string v10, "Audio dumper started, file created: %s"

    .line 283
    .line 284
    invoke-virtual {v1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 285
    .line 286
    .line 287
    move-result-object v1

    .line 288
    invoke-interface {p0, v10, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 289
    .line 290
    .line 291
    new-instance p0, Ljava/io/File;

    .line 292
    .line 293
    const-string v1, ".json"

    .line 294
    .line 295
    invoke-static {v7, v0, v1}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 296
    .line 297
    .line 298
    move-result-object v0

    .line 299
    invoke-direct {p0, v9, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    iput-object p0, v2, Ltli;->m:Ljava/io/File;

    .line 303
    .line 304
    new-instance v0, Ljava/io/BufferedOutputStream;

    .line 305
    .line 306
    new-instance v1, Ljava/io/FileOutputStream;

    .line 307
    .line 308
    invoke-direct {v1, p0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    .line 309
    .line 310
    .line 311
    invoke-direct {v0, v1}, Ljava/io/BufferedOutputStream;-><init>(Ljava/io/OutputStream;)V

    .line 312
    .line 313
    .line 314
    iput-object v0, v2, Ltli;->k:Ljava/io/OutputStream;

    .line 315
    .line 316
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    const/16 v1, 0xde

    .line 321
    .line 322
    invoke-interface {v0, v5, v4, v1, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 323
    .line 324
    .line 325
    move-result-object v0

    .line 326
    check-cast v0, Lxhd;

    .line 327
    .line 328
    const-string v1, "Transcription dumper started, file created: %s"

    .line 329
    .line 330
    invoke-virtual {p0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 335
    .line 336
    .line 337
    goto :goto_1

    .line 338
    :catch_0
    move-exception p0

    .line 339
    sget-object v0, Ltli;->a:Lxhg;

    .line 340
    .line 341
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 342
    .line 343
    .line 344
    move-result-object v0

    .line 345
    check-cast v0, Lxhd;

    .line 346
    .line 347
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 348
    .line 349
    .line 350
    move-result-object p0

    .line 351
    const/16 v0, 0xe0

    .line 352
    .line 353
    invoke-interface {p0, v5, v4, v0, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 354
    .line 355
    .line 356
    move-result-object p0

    .line 357
    check-cast p0, Lxhd;

    .line 358
    .line 359
    const-string v0, "Failed to start audio dumper."

    .line 360
    .line 361
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 362
    .line 363
    .line 364
    iput-object v3, v2, Ltli;->j:Ljava/io/OutputStream;

    .line 365
    .line 366
    iput-object v3, v2, Ltli;->k:Ljava/io/OutputStream;

    .line 367
    .line 368
    iget-object p0, v2, Ltli;->i:Landroid/content/Context;

    .line 369
    .line 370
    invoke-static {p0}, Lswn;->e(Landroid/content/Context;)V

    .line 371
    .line 372
    .line 373
    :goto_1
    return-void
.end method
