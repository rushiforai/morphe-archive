.class public final Lvrk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:J


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Ljava/util/concurrent/TimeUnit;->DAYS:Ljava/util/concurrent/TimeUnit;

    .line 2
    .line 3
    const-wide/32 v0, 0x5265c00

    .line 4
    .line 5
    .line 6
    sput-wide v0, Lvrk;->a:J

    .line 7
    .line 8
    return-void
.end method

.method static a()I
    .locals 3

    .line 1
    invoke-static {}, Lvrk;->g()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "."

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Ljava/lang/String;->lastIndexOf(Ljava/lang/String;)I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    add-int/lit8 v1, v1, 0x1

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    :cond_0
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    return v0
.end method

.method public static b(Labft;)Landroid/os/Bundle;
    .locals 5

    .line 1
    iget-object p0, p0, Labft;->c:Labfs;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Labfs;->a:Labfs;

    .line 6
    .line 7
    :cond_0
    iget-object p0, p0, Labfs;->b:Laaxu;

    .line 8
    .line 9
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    new-instance v1, Landroid/os/Bundle;

    .line 14
    .line 15
    invoke-direct {v1, v0}, Landroid/os/Bundle;-><init>(I)V

    .line 16
    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    :goto_0
    if-ge v2, v0, :cond_1

    .line 20
    .line 21
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    check-cast v3, Labfr;

    .line 26
    .line 27
    iget-object v4, v3, Labfr;->b:Ljava/lang/String;

    .line 28
    .line 29
    iget-object v3, v3, Labfr;->c:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v1, v4, v3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    add-int/lit8 v2, v2, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    return-object v1
.end method

.method public static c(Laayi;[B)Laayi;
    .locals 1

    .line 1
    :try_start_0
    invoke-interface {p0}, Laayi;->G()Laayh;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {}, Laawt;->a()Laawt;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-interface {p0, p1, v0}, Laayh;->B([BLaawt;)Laayh;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0}, Laayh;->L()Laayi;

    .line 14
    .line 15
    .line 16
    move-result-object p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    return-object p0

    .line 18
    :catch_0
    move-exception p0

    .line 19
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 20
    .line 21
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/Throwable;)V

    .line 22
    .line 23
    .line 24
    throw p1
.end method

.method public static d(Landroid/content/Context;)Labeu;
    .locals 6

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "Unknown"

    .line 6
    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    const/4 v3, 0x0

    .line 14
    invoke-virtual {v0, v2, v3}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    if-eqz v2, :cond_2

    .line 19
    .line 20
    iget-object v3, v2, Landroid/content/pm/PackageInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 21
    .line 22
    invoke-virtual {v0, v3}, Landroid/content/pm/PackageManager;->getApplicationLabel(Landroid/content/pm/ApplicationInfo;)Ljava/lang/CharSequence;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-nez v3, :cond_0

    .line 31
    .line 32
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_1

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    move-object v0, v1

    .line 38
    :goto_0
    :try_start_1
    iget-object v3, v2, Landroid/content/pm/PackageInfo;->versionName:Ljava/lang/String;

    .line 39
    .line 40
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    if-nez v3, :cond_1

    .line 45
    .line 46
    iget-object v2, v2, Landroid/content/pm/PackageInfo;->versionName:Ljava/lang/String;

    .line 47
    .line 48
    goto :goto_2

    .line 49
    :cond_1
    iget v2, v2, Landroid/content/pm/PackageInfo;->versionCode:I

    .line 50
    .line 51
    invoke-static {v2}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v2
    :try_end_1
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_1 .. :try_end_1} :catch_0

    .line 55
    goto :goto_2

    .line 56
    :catch_0
    move-exception v2

    .line 57
    goto :goto_1

    .line 58
    :catch_1
    move-exception v0

    .line 59
    move-object v2, v0

    .line 60
    move-object v0, v1

    .line 61
    :goto_1
    const-string v3, "SurveyUtils"

    .line 62
    .line 63
    const-string v4, "Exception while retrieving application information."

    .line 64
    .line 65
    invoke-static {v3, v4, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 66
    .line 67
    .line 68
    move-object v2, v1

    .line 69
    goto :goto_2

    .line 70
    :cond_2
    move-object v0, v1

    .line 71
    move-object v2, v0

    .line 72
    :goto_2
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 77
    .line 78
    .line 79
    move-result v3

    .line 80
    if-nez v3, :cond_3

    .line 81
    .line 82
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    :cond_3
    sget-object p0, Laber;->a:Laber;

    .line 87
    .line 88
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    invoke-virtual {p0}, Laawz;->O()V

    .line 93
    .line 94
    .line 95
    iget-object v3, p0, Laawz;->b:Laaxe;

    .line 96
    .line 97
    check-cast v3, Laber;

    .line 98
    .line 99
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    iput-object v1, v3, Laber;->g:Ljava/lang/String;

    .line 103
    .line 104
    invoke-virtual {p0}, Laawz;->O()V

    .line 105
    .line 106
    .line 107
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 108
    .line 109
    check-cast v1, Laber;

    .line 110
    .line 111
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    iput-object v0, v1, Laber;->f:Ljava/lang/String;

    .line 115
    .line 116
    invoke-virtual {p0}, Laawz;->O()V

    .line 117
    .line 118
    .line 119
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 120
    .line 121
    check-cast v0, Laber;

    .line 122
    .line 123
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    iput-object v2, v0, Laber;->h:Ljava/lang/String;

    .line 127
    .line 128
    sget-object v0, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 129
    .line 130
    invoke-virtual {p0}, Laawz;->O()V

    .line 131
    .line 132
    .line 133
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 134
    .line 135
    check-cast v1, Laber;

    .line 136
    .line 137
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    iput-object v0, v1, Laber;->b:Ljava/lang/String;

    .line 141
    .line 142
    sget-object v0, Landroid/os/Build$VERSION;->RELEASE:Ljava/lang/String;

    .line 143
    .line 144
    invoke-virtual {p0}, Laawz;->O()V

    .line 145
    .line 146
    .line 147
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 148
    .line 149
    check-cast v1, Laber;

    .line 150
    .line 151
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    iput-object v0, v1, Laber;->e:Ljava/lang/String;

    .line 155
    .line 156
    invoke-virtual {p0}, Laawz;->O()V

    .line 157
    .line 158
    .line 159
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 160
    .line 161
    check-cast v0, Laber;

    .line 162
    .line 163
    const/4 v1, 0x3

    .line 164
    invoke-static {v1}, La;->ap(I)I

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    iput v1, v0, Laber;->d:I

    .line 169
    .line 170
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    check-cast p0, Laber;

    .line 175
    .line 176
    invoke-static {}, Ljava/util/TimeZone;->getDefault()Ljava/util/TimeZone;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    invoke-virtual {v0}, Ljava/util/TimeZone;->getID()Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 185
    .line 186
    invoke-static {v0}, Lj$/util/DesugarTimeZone;->getTimeZone(Ljava/lang/String;)Ljava/util/TimeZone;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    invoke-virtual {v0}, Ljava/util/TimeZone;->getRawOffset()I

    .line 191
    .line 192
    .line 193
    move-result v0

    .line 194
    int-to-long v0, v0

    .line 195
    const-wide/16 v2, 0x3e8

    .line 196
    .line 197
    div-long/2addr v0, v2

    .line 198
    sget-object v2, Laawq;->a:Laawq;

    .line 199
    .line 200
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 201
    .line 202
    .line 203
    move-result-object v2

    .line 204
    invoke-virtual {v2}, Laawz;->O()V

    .line 205
    .line 206
    .line 207
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 208
    .line 209
    check-cast v3, Laawq;

    .line 210
    .line 211
    iput-wide v0, v3, Laawq;->b:J

    .line 212
    .line 213
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    check-cast v0, Laawq;

    .line 218
    .line 219
    sget-object v1, Labes;->a:Labes;

    .line 220
    .line 221
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    invoke-virtual {v1}, Laawz;->O()V

    .line 226
    .line 227
    .line 228
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 229
    .line 230
    check-cast v2, Labes;

    .line 231
    .line 232
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    iput-object p0, v2, Labes;->d:Laber;

    .line 236
    .line 237
    iget p0, v2, Labes;->b:I

    .line 238
    .line 239
    or-int/lit8 p0, p0, 0x2

    .line 240
    .line 241
    iput p0, v2, Labes;->b:I

    .line 242
    .line 243
    invoke-virtual {v1}, Laawz;->O()V

    .line 244
    .line 245
    .line 246
    iget-object p0, v1, Laawz;->b:Laaxe;

    .line 247
    .line 248
    check-cast p0, Labes;

    .line 249
    .line 250
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    iput-object v0, p0, Labes;->e:Laawq;

    .line 254
    .line 255
    iget v0, p0, Labes;->b:I

    .line 256
    .line 257
    const/4 v2, 0x4

    .line 258
    or-int/2addr v0, v2

    .line 259
    iput v0, p0, Labes;->b:I

    .line 260
    .line 261
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    check-cast p0, Labes;

    .line 266
    .line 267
    sget-object v0, Labet;->a:Labet;

    .line 268
    .line 269
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    invoke-static {}, Lvrk;->g()Ljava/lang/String;

    .line 274
    .line 275
    .line 276
    move-result-object v1

    .line 277
    invoke-virtual {v0}, Laawz;->O()V

    .line 278
    .line 279
    .line 280
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 281
    .line 282
    check-cast v3, Labet;

    .line 283
    .line 284
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    iput-object v1, v3, Labet;->c:Ljava/lang/String;

    .line 288
    .line 289
    invoke-static {}, Lvrk;->a()I

    .line 290
    .line 291
    .line 292
    move-result v1

    .line 293
    invoke-virtual {v0}, Laawz;->O()V

    .line 294
    .line 295
    .line 296
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 297
    .line 298
    check-cast v3, Labet;

    .line 299
    .line 300
    iput v1, v3, Labet;->e:I

    .line 301
    .line 302
    sget-object v1, Labep;->b:Labep;

    .line 303
    .line 304
    invoke-virtual {v0}, Laawz;->O()V

    .line 305
    .line 306
    .line 307
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 308
    .line 309
    check-cast v3, Labet;

    .line 310
    .line 311
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    iget-object v4, v3, Labet;->d:Laaxl;

    .line 315
    .line 316
    invoke-interface {v4}, Laaxl;->c()Z

    .line 317
    .line 318
    .line 319
    move-result v5

    .line 320
    if-nez v5, :cond_4

    .line 321
    .line 322
    invoke-static {v4}, Laaxe;->C(Laaxl;)Laaxl;

    .line 323
    .line 324
    .line 325
    move-result-object v4

    .line 326
    iput-object v4, v3, Labet;->d:Laaxl;

    .line 327
    .line 328
    :cond_4
    iget-object v3, v3, Labet;->d:Laaxl;

    .line 329
    .line 330
    invoke-virtual {v1}, Labep;->a()I

    .line 331
    .line 332
    .line 333
    move-result v1

    .line 334
    invoke-interface {v3, v1}, Laaxl;->g(I)V

    .line 335
    .line 336
    .line 337
    invoke-virtual {v0}, Laawz;->O()V

    .line 338
    .line 339
    .line 340
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 341
    .line 342
    check-cast v1, Labet;

    .line 343
    .line 344
    invoke-static {v2}, La;->am(I)I

    .line 345
    .line 346
    .line 347
    move-result v2

    .line 348
    iput v2, v1, Labet;->b:I

    .line 349
    .line 350
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    check-cast v0, Labet;

    .line 355
    .line 356
    sget-object v1, Labeu;->a:Labeu;

    .line 357
    .line 358
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 359
    .line 360
    .line 361
    move-result-object v1

    .line 362
    invoke-virtual {v1}, Laawz;->O()V

    .line 363
    .line 364
    .line 365
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 366
    .line 367
    check-cast v2, Labeu;

    .line 368
    .line 369
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    iput-object p0, v2, Labeu;->c:Labes;

    .line 373
    .line 374
    iget p0, v2, Labeu;->b:I

    .line 375
    .line 376
    or-int/lit8 p0, p0, 0x1

    .line 377
    .line 378
    iput p0, v2, Labeu;->b:I

    .line 379
    .line 380
    invoke-virtual {v1}, Laawz;->O()V

    .line 381
    .line 382
    .line 383
    iget-object p0, v1, Laawz;->b:Laaxe;

    .line 384
    .line 385
    check-cast p0, Labeu;

    .line 386
    .line 387
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 388
    .line 389
    .line 390
    iput-object v0, p0, Labeu;->d:Labet;

    .line 391
    .line 392
    iget v0, p0, Labeu;->b:I

    .line 393
    .line 394
    or-int/lit8 v0, v0, 0x2

    .line 395
    .line 396
    iput v0, p0, Labeu;->b:I

    .line 397
    .line 398
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 399
    .line 400
    .line 401
    move-result-object p0

    .line 402
    check-cast p0, Labeu;

    .line 403
    .line 404
    return-object p0
.end method

.method public static e(Landroid/content/pm/PackageInfo;)Ljava/lang/String;
    .locals 8

    .line 1
    iget-object v0, p0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object v0, p0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 7
    .line 8
    array-length v0, v0

    .line 9
    if-lez v0, :cond_1

    .line 10
    .line 11
    :try_start_0
    const-string v0, "SHA1"

    .line 12
    .line 13
    invoke-static {v0}, Ljava/security/MessageDigest;->getInstance(Ljava/lang/String;)Ljava/security/MessageDigest;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iget-object p0, p0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    aget-object p0, p0, v2

    .line 21
    .line 22
    invoke-virtual {p0}, Landroid/content/pm/Signature;->toByteArray()[B

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-virtual {v0, p0}, Ljava/security/MessageDigest;->digest([B)[B

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    if-eqz p0, :cond_1

    .line 31
    .line 32
    new-instance v0, Ljava/lang/StringBuilder;

    .line 33
    .line 34
    array-length v3, p0

    .line 35
    shl-int/lit8 v4, v3, 0x1

    .line 36
    .line 37
    invoke-direct {v0, v4}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 38
    .line 39
    .line 40
    move v4, v2

    .line 41
    :goto_0
    if-ge v4, v3, :cond_0

    .line 42
    .line 43
    aget-byte v5, p0, v4

    .line 44
    .line 45
    const-string v6, "%02x"

    .line 46
    .line 47
    invoke-static {v5}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    const/4 v7, 0x1

    .line 52
    new-array v7, v7, [Ljava/lang/Object;

    .line 53
    .line 54
    aput-object v5, v7, v2

    .line 55
    .line 56
    invoke-static {v6, v7}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    add-int/lit8 v4, v4, 0x1

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v1
    :try_end_0
    .catch Ljava/security/NoSuchAlgorithmException; {:try_start_0 .. :try_end_0} :catch_0

    .line 70
    goto :goto_1

    .line 71
    :catch_0
    move-exception p0

    .line 72
    const-string v0, "SurveyUtils"

    .line 73
    .line 74
    const-string v2, "Can\'t find SHA1."

    .line 75
    .line 76
    invoke-static {v0, v2, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 77
    .line 78
    .line 79
    :cond_1
    :goto_1
    return-object v1
.end method

.method public static f(Ljava/lang/String;)Ljava/lang/String;
    .locals 9

    .line 1
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const-string v1, ""

    .line 6
    .line 7
    const-string v2, "SurveyUtils"

    .line 8
    .line 9
    if-nez v0, :cond_4

    .line 10
    .line 11
    sget-object v0, Landroid/util/Patterns;->WEB_URL:Ljava/util/regex/Pattern;

    .line 12
    .line 13
    invoke-static {p0}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-virtual {v0, v3}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-virtual {v0}, Ljava/util/regex/Matcher;->matches()Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_4

    .line 26
    .line 27
    invoke-static {p0}, Landroid/webkit/URLUtil;->isHttpUrl(Ljava/lang/String;)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-nez v0, :cond_0

    .line 32
    .line 33
    invoke-static {p0}, Landroid/webkit/URLUtil;->isHttpsUrl(Ljava/lang/String;)Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_3

    .line 38
    .line 39
    :cond_0
    invoke-static {p0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    :try_start_0
    sget-object v0, Lvri;->c:Lswj;

    .line 44
    .line 45
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 46
    .line 47
    sget-object v3, Labyn;->a:Labyn;

    .line 48
    .line 49
    iget-object v3, v3, Labyn;->b:Labyo;

    .line 50
    .line 51
    sget-object v3, Labyo;->a:Lveg;

    .line 52
    .line 53
    invoke-virtual {v3, v0}, Lveg;->k(Landroid/content/Context;)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    if-nez v0, :cond_2

    .line 62
    .line 63
    invoke-virtual {p0}, Landroid/net/Uri;->getQuery()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    if-eqz v0, :cond_1

    .line 68
    .line 69
    invoke-virtual {p0}, Landroid/net/Uri;->getQuery()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    sget-object v3, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 74
    .line 75
    invoke-static {v0, v3}, Lj$/net/URLEncoder;->encode(Ljava/lang/String;Ljava/nio/charset/Charset;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    goto :goto_0

    .line 80
    :cond_1
    move-object v0, v1

    .line 81
    :goto_0
    new-instance v3, Ljava/net/URI;

    .line 82
    .line 83
    invoke-virtual {p0}, Landroid/net/Uri;->getScheme()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    invoke-virtual {p0}, Landroid/net/Uri;->getAuthority()Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v5

    .line 91
    invoke-virtual {p0}, Landroid/net/Uri;->getPath()Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    invoke-direct {v3, v4, v5, p0, v0}, Ljava/net/URI;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v3}, Ljava/net/URI;->toString()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    goto :goto_1

    .line 103
    :cond_2
    new-instance v3, Ljava/net/URI;

    .line 104
    .line 105
    invoke-virtual {p0}, Landroid/net/Uri;->getScheme()Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v4

    .line 109
    invoke-virtual {p0}, Landroid/net/Uri;->getAuthority()Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v5

    .line 113
    invoke-virtual {p0}, Landroid/net/Uri;->getPath()Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v6

    .line 117
    invoke-virtual {p0}, Landroid/net/Uri;->getQuery()Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v7

    .line 121
    const/4 v8, 0x0

    .line 122
    invoke-direct/range {v3 .. v8}, Ljava/net/URI;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v3}, Ljava/net/URI;->toString()Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v1
    :try_end_0
    .catch Ljava/net/URISyntaxException; {:try_start_0 .. :try_end_0} :catch_0

    .line 129
    goto :goto_1

    .line 130
    :catch_0
    move-exception v0

    .line 131
    move-object p0, v0

    .line 132
    invoke-virtual {p0}, Ljava/net/URISyntaxException;->getMessage()Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    invoke-static {v2, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 137
    .line 138
    .line 139
    :cond_3
    const-string p0, "Follow up URL is not http or https."

    .line 140
    .line 141
    invoke-static {v2, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 142
    .line 143
    .line 144
    goto :goto_1

    .line 145
    :cond_4
    const-string p0, "Follow up URL was empty or invalid."

    .line 146
    .line 147
    invoke-static {v2, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 148
    .line 149
    .line 150
    :goto_1
    return-object v1
.end method

.method static g()Ljava/lang/String;
    .locals 2

    .line 1
    sget-object v0, Lvri;->c:Lswj;

    .line 2
    .line 3
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 4
    .line 5
    sget-object v1, Labxl;->a:Labxl;

    .line 6
    .line 7
    iget-object v1, v1, Labxl;->b:Labxm;

    .line 8
    .line 9
    sget-object v1, Labxm;->a:Lveu;

    .line 10
    .line 11
    invoke-interface {v1, v0}, Lveu;->je(Landroid/content/Context;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Ljava/lang/String;

    .line 16
    .line 17
    const-string v1, "1"

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    sget-object v0, Lvri;->c:Lswj;

    .line 26
    .line 27
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 28
    .line 29
    sget-object v1, Labxm;->b:Lveu;

    .line 30
    .line 31
    invoke-interface {v1, v0}, Lveu;->je(Landroid/content/Context;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Ljava/lang/String;

    .line 36
    .line 37
    :cond_0
    return-object v0
.end method

.method public static h(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "input_method"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Landroid/view/inputmethod/InputMethodManager;

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-virtual {v0, p0, v1}, Landroid/view/inputmethod/InputMethodManager;->hideSoftInputFromWindow(Landroid/os/IBinder;I)Z

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public static i(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "input_method"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Landroid/view/inputmethod/InputMethodManager;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {v0, p0, v1}, Landroid/view/inputmethod/InputMethodManager;->showSoftInput(Landroid/view/View;I)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public static j(Landroid/content/Context;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const-string v0, "com.google.desktop.gms"

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public static k(Landroid/content/Context;)Z
    .locals 1

    .line 1
    const-string v0, "accessibility"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Landroid/view/accessibility/AccessibilityManager;

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityManager;->isEnabled()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public static l(Labfp;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Labfp;->f:Labfq;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Labfq;->a:Labfq;

    .line 6
    .line 7
    :cond_0
    iget-boolean p0, p0, Labfq;->b:Z

    .line 8
    .line 9
    return p0
.end method

.method public static m(Landroid/content/Context;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget p0, p0, Landroid/content/res/Configuration;->uiMode:I

    .line 10
    .line 11
    and-int/lit8 p0, p0, 0xf

    .line 12
    .line 13
    const/4 v0, 0x6

    .line 14
    if-ne p0, v0, :cond_0

    .line 15
    .line 16
    const/4 p0, 0x1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return p0
.end method

.method public static n(Labfp;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Labfp;->g:Laaxu;

    .line 2
    .line 3
    invoke-interface {v0}, Laaxu;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-gt v0, v1, :cond_5

    .line 9
    .line 10
    iget-object p0, p0, Labfp;->g:Laaxu;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    invoke-interface {p0, v0}, Laaxu;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Labfv;

    .line 18
    .line 19
    iget v2, p0, Labfv;->i:I

    .line 20
    .line 21
    invoke-static {v2}, La;->aD(I)I

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-eqz v3, :cond_3

    .line 26
    .line 27
    const/4 v4, 0x3

    .line 28
    if-ne v3, v4, :cond_3

    .line 29
    .line 30
    iget v2, p0, Labfv;->c:I

    .line 31
    .line 32
    const/4 v3, 0x4

    .line 33
    if-ne v2, v3, :cond_0

    .line 34
    .line 35
    iget-object p0, p0, Labfv;->d:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Labgf;

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    sget-object p0, Labgf;->a:Labgf;

    .line 41
    .line 42
    :goto_0
    iget-object p0, p0, Labgf;->c:Laben;

    .line 43
    .line 44
    if-nez p0, :cond_1

    .line 45
    .line 46
    sget-object p0, Laben;->a:Laben;

    .line 47
    .line 48
    :cond_1
    iget-object p0, p0, Laben;->b:Laaxu;

    .line 49
    .line 50
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    if-eqz v2, :cond_4

    .line 59
    .line 60
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    check-cast v2, Labem;

    .line 65
    .line 66
    iget v2, v2, Labem;->c:I

    .line 67
    .line 68
    invoke-static {v2}, La;->aw(I)I

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-nez v2, :cond_2

    .line 73
    .line 74
    move v2, v1

    .line 75
    :cond_2
    if-eq v2, v3, :cond_5

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_3
    invoke-static {v2}, La;->aD(I)I

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    if-eqz p0, :cond_5

    .line 83
    .line 84
    const/4 v2, 0x5

    .line 85
    if-ne p0, v2, :cond_5

    .line 86
    .line 87
    :cond_4
    move v1, v0

    .line 88
    :cond_5
    return v1
.end method
