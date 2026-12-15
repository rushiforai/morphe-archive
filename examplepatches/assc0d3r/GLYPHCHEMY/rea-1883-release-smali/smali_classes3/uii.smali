.class public final synthetic Luii;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Luin;

.field public final synthetic b:Ljava/io/PrintWriter;

.field public final synthetic c:Z


# direct methods
.method public synthetic constructor <init>(Luin;Ljava/io/PrintWriter;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luii;->a:Luin;

    .line 5
    .line 6
    iput-object p2, p0, Luii;->b:Ljava/io/PrintWriter;

    .line 7
    .line 8
    iput-boolean p3, p0, Luii;->c:Z

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 12

    .line 1
    iget-object v0, p0, Luii;->a:Luin;

    .line 2
    .line 3
    invoke-virtual {v0}, Luin;->i()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Luii;->b:Ljava/io/PrintWriter;

    .line 7
    .line 8
    const-string v2, "# Superpacks status report"

    .line 9
    .line 10
    invoke-virtual {v1, v2}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 14
    .line 15
    iget v3, v0, Luin;->j:I

    .line 16
    .line 17
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    const/4 v4, 0x1

    .line 22
    new-array v5, v4, [Ljava/lang/Object;

    .line 23
    .line 24
    const/4 v6, 0x0

    .line 25
    aput-object v3, v5, v6

    .line 26
    .line 27
    const-string v3, "- manifest keep count: %d\n"

    .line 28
    .line 29
    invoke-virtual {v1, v2, v3, v5}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 30
    .line 31
    .line 32
    iget-object v2, v0, Luin;->h:Luly;

    .line 33
    .line 34
    invoke-interface {v2}, Luly;->getReadableDatabase()Landroid/database/sqlite/SQLiteDatabase;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    if-eqz v2, :cond_0

    .line 39
    .line 40
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 41
    .line 42
    invoke-virtual {v2}, Landroid/database/sqlite/SQLiteDatabase;->getVersion()I

    .line 43
    .line 44
    .line 45
    move-result v5

    .line 46
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    new-array v7, v4, [Ljava/lang/Object;

    .line 51
    .line 52
    aput-object v5, v7, v6

    .line 53
    .line 54
    const-string v5, "- db version: %d\n"

    .line 55
    .line 56
    invoke-virtual {v1, v3, v5, v7}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 57
    .line 58
    .line 59
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 60
    .line 61
    invoke-virtual {v2}, Landroid/database/sqlite/SQLiteDatabase;->getPath()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    new-array v5, v4, [Ljava/lang/Object;

    .line 66
    .line 67
    aput-object v2, v5, v6

    .line 68
    .line 69
    const-string v2, "- db path: %s\n"

    .line 70
    .line 71
    invoke-virtual {v1, v3, v2, v5}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_0
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 76
    .line 77
    new-array v3, v6, [Ljava/lang/Object;

    .line 78
    .line 79
    const-string v5, "<no database>\n"

    .line 80
    .line 81
    invoke-virtual {v1, v2, v5, v3}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 82
    .line 83
    .line 84
    :goto_0
    :try_start_0
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 85
    .line 86
    const-string v3, "- all known superpacks: %s\n"

    .line 87
    .line 88
    new-instance v5, Ljava/util/HashSet;

    .line 89
    .line 90
    invoke-direct {v5}, Ljava/util/HashSet;-><init>()V

    .line 91
    .line 92
    .line 93
    iget-object v7, v0, Luin;->c:Lumn;

    .line 94
    .line 95
    invoke-interface {v7}, Lumn;->a()Ljava/util/Collection;

    .line 96
    .line 97
    .line 98
    move-result-object v7

    .line 99
    invoke-interface {v7}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 100
    .line 101
    .line 102
    move-result-object v7

    .line 103
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 104
    .line 105
    .line 106
    move-result v8

    .line 107
    if-eqz v8, :cond_1

    .line 108
    .line 109
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v8

    .line 113
    check-cast v8, Ljava/lang/String;

    .line 114
    .line 115
    const-string v9, "-manifest"

    .line 116
    .line 117
    const-string v10, ""

    .line 118
    .line 119
    invoke-virtual {v8, v9, v10}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v8

    .line 123
    invoke-interface {v5, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    goto :goto_1

    .line 127
    :cond_1
    iget-object v7, v0, Luin;->b:Lump;

    .line 128
    .line 129
    invoke-interface {v7}, Lump;->b()Ljava/util/Collection;

    .line 130
    .line 131
    .line 132
    move-result-object v7

    .line 133
    invoke-interface {v5, v7}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 134
    .line 135
    .line 136
    iget-object v7, v0, Luin;->l:Lugt;

    .line 137
    .line 138
    new-instance v8, Ljava/util/HashSet;

    .line 139
    .line 140
    invoke-direct {v8}, Ljava/util/HashSet;-><init>()V

    .line 141
    .line 142
    .line 143
    new-instance v9, Lugs;

    .line 144
    .line 145
    invoke-direct {v9, v8, v4}, Lugs;-><init>(Ljava/lang/Object;I)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {v7, v9}, Lugt;->c(Luen;)V

    .line 149
    .line 150
    .line 151
    invoke-interface {v5, v8}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 152
    .line 153
    .line 154
    iget-object v7, v0, Luin;->i:Lume;

    .line 155
    .line 156
    invoke-interface {v7}, Lume;->b()Ljava/util/Collection;

    .line 157
    .line 158
    .line 159
    move-result-object v7

    .line 160
    invoke-interface {v7}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 161
    .line 162
    .line 163
    move-result-object v7

    .line 164
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 165
    .line 166
    .line 167
    move-result v8

    .line 168
    if-eqz v8, :cond_2

    .line 169
    .line 170
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v8

    .line 174
    check-cast v8, Luld;

    .line 175
    .line 176
    invoke-virtual {v8}, Luld;->b()Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v8

    .line 180
    invoke-interface {v5, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 181
    .line 182
    .line 183
    goto :goto_2

    .line 184
    :cond_2
    new-array v7, v4, [Ljava/lang/Object;

    .line 185
    .line 186
    aput-object v5, v7, v6

    .line 187
    .line 188
    invoke-virtual {v1, v2, v3, v7}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 189
    .line 190
    .line 191
    goto :goto_3

    .line 192
    :catch_0
    move-exception v2

    .line 193
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 194
    .line 195
    new-array v5, v4, [Ljava/lang/Object;

    .line 196
    .line 197
    aput-object v2, v5, v6

    .line 198
    .line 199
    const-string v2, "Failed to get all known superpacks: %s\n"

    .line 200
    .line 201
    invoke-virtual {v1, v3, v2, v5}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 202
    .line 203
    .line 204
    :goto_3
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 205
    .line 206
    iget-object v3, v0, Luin;->a:Landroid/content/Context;

    .line 207
    .line 208
    sget-object v5, Lulc;->a:Ljava/util/Set;

    .line 209
    .line 210
    const-string v5, "connectivity"

    .line 211
    .line 212
    invoke-virtual {v3, v5}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v5

    .line 216
    check-cast v5, Landroid/net/ConnectivityManager;

    .line 217
    .line 218
    invoke-virtual {v5}, Landroid/net/ConnectivityManager;->getActiveNetworkInfo()Landroid/net/NetworkInfo;

    .line 219
    .line 220
    .line 221
    move-result-object v7

    .line 222
    if-nez v7, :cond_3

    .line 223
    .line 224
    const-string v5, "No active network available"

    .line 225
    .line 226
    goto :goto_4

    .line 227
    :cond_3
    invoke-virtual {v7}, Landroid/net/NetworkInfo;->getTypeName()Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object v8

    .line 231
    invoke-virtual {v7}, Landroid/net/NetworkInfo;->getState()Landroid/net/NetworkInfo$State;

    .line 232
    .line 233
    .line 234
    move-result-object v9

    .line 235
    invoke-static {v9}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 236
    .line 237
    .line 238
    move-result-object v9

    .line 239
    invoke-virtual {v7}, Landroid/net/NetworkInfo;->isConnected()Z

    .line 240
    .line 241
    .line 242
    move-result v7

    .line 243
    invoke-virtual {v5}, Landroid/net/ConnectivityManager;->isActiveNetworkMetered()Z

    .line 244
    .line 245
    .line 246
    move-result v5

    .line 247
    new-instance v10, Ljava/lang/StringBuilder;

    .line 248
    .line 249
    const-string v11, "{"

    .line 250
    .line 251
    invoke-direct {v10, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 252
    .line 253
    .line 254
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 255
    .line 256
    .line 257
    const-string v8, ", state: "

    .line 258
    .line 259
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 260
    .line 261
    .line 262
    invoke-virtual {v10, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 263
    .line 264
    .line 265
    const-string v8, ", connected: "

    .line 266
    .line 267
    invoke-virtual {v10, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 268
    .line 269
    .line 270
    invoke-virtual {v10, v7}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 271
    .line 272
    .line 273
    const-string v7, ", metered: "

    .line 274
    .line 275
    invoke-virtual {v10, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 276
    .line 277
    .line 278
    invoke-virtual {v10, v5}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 279
    .line 280
    .line 281
    const/16 v5, 0x7d

    .line 282
    .line 283
    invoke-virtual {v10, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 284
    .line 285
    .line 286
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object v5

    .line 290
    :goto_4
    new-array v7, v4, [Ljava/lang/Object;

    .line 291
    .line 292
    aput-object v5, v7, v6

    .line 293
    .line 294
    const-string v5, "- network: %s\n"

    .line 295
    .line 296
    invoke-virtual {v1, v2, v5, v7}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 297
    .line 298
    .line 299
    const-string v2, "power"

    .line 300
    .line 301
    invoke-virtual {v3, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 302
    .line 303
    .line 304
    move-result-object v2

    .line 305
    check-cast v2, Landroid/os/PowerManager;

    .line 306
    .line 307
    if-eqz v2, :cond_4

    .line 308
    .line 309
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 310
    .line 311
    invoke-virtual {v2}, Landroid/os/PowerManager;->isPowerSaveMode()Z

    .line 312
    .line 313
    .line 314
    move-result v2

    .line 315
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 316
    .line 317
    .line 318
    move-result-object v2

    .line 319
    new-array v4, v4, [Ljava/lang/Object;

    .line 320
    .line 321
    aput-object v2, v4, v6

    .line 322
    .line 323
    const-string v2, "- power save mode: %b\n"

    .line 324
    .line 325
    invoke-virtual {v1, v3, v2, v4}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 326
    .line 327
    .line 328
    :cond_4
    iget-boolean p0, p0, Luii;->c:Z

    .line 329
    .line 330
    invoke-virtual {v1}, Ljava/io/PrintWriter;->println()V

    .line 331
    .line 332
    .line 333
    iget-object v2, v0, Luin;->f:Lunb;

    .line 334
    .line 335
    invoke-virtual {v2, v1, p0}, Lunb;->e(Ljava/io/PrintWriter;Z)V

    .line 336
    .line 337
    .line 338
    invoke-virtual {v1}, Ljava/io/PrintWriter;->println()V

    .line 339
    .line 340
    .line 341
    iget-object v2, v0, Luin;->e:Lupa;

    .line 342
    .line 343
    invoke-virtual {v2, v1, p0}, Lupa;->e(Ljava/io/PrintWriter;Z)V

    .line 344
    .line 345
    .line 346
    invoke-virtual {v1}, Ljava/io/PrintWriter;->println()V

    .line 347
    .line 348
    .line 349
    iget-object v2, v0, Luin;->k:Lukn;

    .line 350
    .line 351
    invoke-interface {v2, v1, p0}, Lukn;->e(Ljava/io/PrintWriter;Z)V

    .line 352
    .line 353
    .line 354
    iget-object v2, v0, Luin;->l:Lugt;

    .line 355
    .line 356
    invoke-virtual {v2, v1, p0}, Lugt;->e(Ljava/io/PrintWriter;Z)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {v1}, Ljava/io/PrintWriter;->println()V

    .line 360
    .line 361
    .line 362
    iget-object v2, v0, Luin;->i:Lume;

    .line 363
    .line 364
    check-cast v2, Lulw;

    .line 365
    .line 366
    iget-object v2, v2, Lulw;->a:Lumk;

    .line 367
    .line 368
    invoke-interface {v2, v1, p0}, Lukn;->e(Ljava/io/PrintWriter;Z)V

    .line 369
    .line 370
    .line 371
    invoke-virtual {v1}, Ljava/io/PrintWriter;->println()V

    .line 372
    .line 373
    .line 374
    iget-object v0, v0, Luin;->b:Lump;

    .line 375
    .line 376
    check-cast v0, Lumu;

    .line 377
    .line 378
    iget-object v0, v0, Lumu;->b:Lukn;

    .line 379
    .line 380
    invoke-interface {v0, v1, p0}, Lukn;->e(Ljava/io/PrintWriter;Z)V

    .line 381
    .line 382
    .line 383
    invoke-virtual {v1}, Ljava/io/PrintWriter;->println()V

    .line 384
    .line 385
    .line 386
    sget-object v0, Luqw;->d:Lukn;

    .line 387
    .line 388
    invoke-interface {v0, v1, p0}, Lukn;->e(Ljava/io/PrintWriter;Z)V

    .line 389
    .line 390
    .line 391
    invoke-virtual {v1}, Ljava/io/PrintWriter;->println()V

    .line 392
    .line 393
    .line 394
    sget-object v0, Lujr;->a:Lujr;

    .line 395
    .line 396
    invoke-virtual {v0, v1, p0}, Lujr;->e(Ljava/io/PrintWriter;Z)V

    .line 397
    .line 398
    .line 399
    const/4 p0, 0x0

    .line 400
    return-object p0
.end method
