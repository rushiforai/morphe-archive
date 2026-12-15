.class public final Lgvv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;
.implements Lnhn;


# static fields
.field public static final a:Lomh;

.field public static final d:Lgqi;

.field private static final e:Lxhg;


# instance fields
.field public final b:Lgvq;

.field public final c:Lgwf;

.field private final f:Landroid/content/Context;

.field private final g:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lgqi;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lgvv;->d:Lgqi;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileBackupDataProvider"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lgvv;->e:Lxhg;

    .line 15
    .line 16
    sget v0, Ladba;->b:I

    .line 17
    .line 18
    const/4 v0, 0x5

    .line 19
    sget-object v1, Ladbc;->d:Ladbc;

    .line 20
    .line 21
    invoke-static {v0, v1}, Lacyo;->M(ILadbc;)J

    .line 22
    .line 23
    .line 24
    move-result-wide v0

    .line 25
    invoke-static {v0, v1}, Ladba;->d(J)J

    .line 26
    .line 27
    .line 28
    move-result-wide v0

    .line 29
    const-string v2, "image_file_backup_timeout_millis"

    .line 30
    .line 31
    invoke-static {v2, v0, v1}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Lgvv;->a:Lomh;

    .line 36
    .line 37
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lgvq;Lgwf;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgvv;->f:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lgvv;->b:Lgvq;

    .line 7
    .line 8
    iput-object p3, p0, Lgvv;->c:Lgwf;

    .line 9
    .line 10
    iput-object p4, p0, Lgvv;->g:Lqhw;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "expression_history"

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "image-file-backup"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c(ZZ)Z
    .locals 0

    .line 1
    invoke-static {p1, p2}, Lnrp;->h(ZZ)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final d(Lnhi;)V
    .locals 12

    .line 1
    sget-object v0, Lgvv;->e:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/16 v2, 0x38

    .line 8
    .line 9
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileBackupDataProvider"

    .line 10
    .line 11
    const-string v4, "backupFiles"

    .line 12
    .line 13
    const-string v5, "ImageFileBackupDataProvider.kt"

    .line 14
    .line 15
    invoke-interface {v1, v3, v4, v2, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Lxhd;

    .line 20
    .line 21
    const-string v2, "starting image file back up"

    .line 22
    .line 23
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    iget-object v1, p0, Lgvv;->f:Landroid/content/Context;

    .line 27
    .line 28
    invoke-static {v1}, Lgqi;->n(Landroid/content/Context;)Lj$/nio/file/Path;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    const-string v2, "backup-image-file-database.db.zip"

    .line 33
    .line 34
    invoke-interface {v1, v2}, Lj$/nio/file/Path;->resolve(Ljava/lang/String;)Lj$/nio/file/Path;

    .line 35
    .line 36
    .line 37
    move-result-object v8

    .line 38
    const-string v1, "resolve(...)"

    .line 39
    .line 40
    invoke-static {v8, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    const/4 v1, 0x0

    .line 44
    const/4 v2, 0x1

    .line 45
    :try_start_0
    new-instance v6, Lwi;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_2

    .line 46
    .line 47
    const/4 v10, 0x7

    .line 48
    const/4 v11, 0x0

    .line 49
    const/4 v9, 0x0

    .line 50
    move-object v7, p0

    .line 51
    :try_start_1
    invoke-direct/range {v6 .. v11}, Lwi;-><init>(Lgvv;Lj$/nio/file/Path;Lacvx;I[B)V

    .line 52
    .line 53
    .line 54
    invoke-static {v6}, Lacyz;->i(Lacxw;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Ljava/lang/Boolean;

    .line 59
    .line 60
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 61
    .line 62
    .line 63
    move-result p0
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 64
    if-nez p0, :cond_0

    .line 65
    .line 66
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    const/16 p1, 0x58

    .line 71
    .line 72
    invoke-interface {p0, v3, v4, p1, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lxhd;

    .line 77
    .line 78
    const-string p1, "no image files to back up"

    .line 79
    .line 80
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    return-void

    .line 84
    :cond_0
    iget-object p0, v7, Lgvv;->g:Lqhw;

    .line 85
    .line 86
    sget-object v6, Lgyq;->k:Lgyq;

    .line 87
    .line 88
    invoke-static {v8}, Lj$/nio/file/Files;->size(Lj$/nio/file/Path;)J

    .line 89
    .line 90
    .line 91
    move-result-wide v9

    .line 92
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 93
    .line 94
    .line 95
    move-result-object v9

    .line 96
    new-array v10, v2, [Ljava/lang/Object;

    .line 97
    .line 98
    aput-object v9, v10, v1

    .line 99
    .line 100
    invoke-interface {p0, v6, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    :try_start_2
    const-string p0, "image-file-backup"

    .line 104
    .line 105
    const-string v6, "image-file-zip"

    .line 106
    .line 107
    invoke-interface {v8}, Lj$/nio/file/Path;->toFile()Ljava/io/File;

    .line 108
    .line 109
    .line 110
    move-result-object v9

    .line 111
    invoke-virtual {p1, p0, v6, v9}, Lnhi;->a(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Z

    .line 112
    .line 113
    .line 114
    move-result p0
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 115
    invoke-static {v8}, Lj$/nio/file/Files;->deleteIfExists(Lj$/nio/file/Path;)Z

    .line 116
    .line 117
    .line 118
    if-eqz p0, :cond_1

    .line 119
    .line 120
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    const/16 p1, 0x70

    .line 125
    .line 126
    invoke-interface {p0, v3, v4, p1, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    check-cast p0, Lxhd;

    .line 131
    .line 132
    const-string p1, "successfully backed up image files"

    .line 133
    .line 134
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    iget-object p0, v7, Lgvv;->g:Lqhw;

    .line 138
    .line 139
    sget-object p1, Lgyq;->i:Lgyq;

    .line 140
    .line 141
    new-array v0, v1, [Ljava/lang/Object;

    .line 142
    .line 143
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    return-void

    .line 147
    :cond_1
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    const/16 p1, 0x73

    .line 152
    .line 153
    invoke-interface {p0, v3, v4, p1, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    check-cast p0, Lxhd;

    .line 158
    .line 159
    const-string p1, "not enough quota to back up image files"

    .line 160
    .line 161
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    iget-object p0, v7, Lgvv;->g:Lqhw;

    .line 165
    .line 166
    sget-object p1, Lgyq;->j:Lgyq;

    .line 167
    .line 168
    new-array v0, v2, [Ljava/lang/Object;

    .line 169
    .line 170
    sget-object v2, Lgvr;->d:Lgvr;

    .line 171
    .line 172
    aput-object v2, v0, v1

    .line 173
    .line 174
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 175
    .line 176
    .line 177
    return-void

    .line 178
    :catch_0
    move-exception v0

    .line 179
    move-object p0, v0

    .line 180
    :try_start_3
    iget-object p1, v7, Lgvv;->g:Lqhw;

    .line 181
    .line 182
    sget-object v0, Lgyq;->j:Lgyq;

    .line 183
    .line 184
    new-array v2, v2, [Ljava/lang/Object;

    .line 185
    .line 186
    sget-object v3, Lgvr;->c:Lgvr;

    .line 187
    .line 188
    aput-object v3, v2, v1

    .line 189
    .line 190
    invoke-interface {p1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 191
    .line 192
    .line 193
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 194
    :catchall_0
    move-exception v0

    .line 195
    move-object p0, v0

    .line 196
    invoke-static {v8}, Lj$/nio/file/Files;->deleteIfExists(Lj$/nio/file/Path;)Z

    .line 197
    .line 198
    .line 199
    throw p0

    .line 200
    :catch_1
    move-exception v0

    .line 201
    goto :goto_0

    .line 202
    :catch_2
    move-exception v0

    .line 203
    move-object v7, p0

    .line 204
    :goto_0
    move-object p0, v0

    .line 205
    sget-object p1, Lgvv;->e:Lxhg;

    .line 206
    .line 207
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 208
    .line 209
    .line 210
    move-result-object p1

    .line 211
    check-cast p1, Lxhd;

    .line 212
    .line 213
    invoke-interface {p1, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object p1

    .line 217
    const/16 v0, 0x42

    .line 218
    .line 219
    invoke-interface {p1, v3, v4, v0, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object p1

    .line 223
    check-cast p1, Lxhd;

    .line 224
    .line 225
    const-string v0, "failed to backup to zip"

    .line 226
    .line 227
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 228
    .line 229
    .line 230
    instance-of p1, p0, Lgvs;

    .line 231
    .line 232
    if-eqz p1, :cond_d

    .line 233
    .line 234
    check-cast p0, Lgvs;

    .line 235
    .line 236
    iget-object p1, p0, Lgvs;->a:Lgvr;

    .line 237
    .line 238
    sget-object v0, Lgvr;->e:Lgvr;

    .line 239
    .line 240
    if-ne p1, v0, :cond_10

    .line 241
    .line 242
    invoke-virtual {p0}, Lgvs;->getCause()Ljava/lang/Throwable;

    .line 243
    .line 244
    .line 245
    move-result-object p0

    .line 246
    if-eqz p0, :cond_10

    .line 247
    .line 248
    instance-of v0, p0, Lguh;

    .line 249
    .line 250
    if-eqz v0, :cond_6

    .line 251
    .line 252
    check-cast p0, Lguh;

    .line 253
    .line 254
    iget p0, p0, Lguh;->a:I

    .line 255
    .line 256
    if-eqz p0, :cond_5

    .line 257
    .line 258
    add-int/lit8 p0, p0, -0x1

    .line 259
    .line 260
    if-eqz p0, :cond_4

    .line 261
    .line 262
    if-eq p0, v2, :cond_3

    .line 263
    .line 264
    const/4 p1, 0x2

    .line 265
    if-ne p0, p1, :cond_2

    .line 266
    .line 267
    sget-object p1, Lgvr;->m:Lgvr;

    .line 268
    .line 269
    goto :goto_1

    .line 270
    :cond_2
    new-instance p0, Lacti;

    .line 271
    .line 272
    invoke-direct {p0}, Lacti;-><init>()V

    .line 273
    .line 274
    .line 275
    throw p0

    .line 276
    :cond_3
    sget-object p1, Lgvr;->l:Lgvr;

    .line 277
    .line 278
    goto :goto_1

    .line 279
    :cond_4
    sget-object p1, Lgvr;->k:Lgvr;

    .line 280
    .line 281
    goto :goto_1

    .line 282
    :cond_5
    const/4 p0, 0x0

    .line 283
    throw p0

    .line 284
    :cond_6
    instance-of v0, p0, Landroid/database/sqlite/SQLiteDiskIOException;

    .line 285
    .line 286
    if-eqz v0, :cond_7

    .line 287
    .line 288
    sget-object p1, Lgvr;->o:Lgvr;

    .line 289
    .line 290
    goto :goto_1

    .line 291
    :cond_7
    instance-of v0, p0, Landroid/database/sqlite/SQLiteDatabaseCorruptException;

    .line 292
    .line 293
    if-eqz v0, :cond_8

    .line 294
    .line 295
    sget-object p1, Lgvr;->p:Lgvr;

    .line 296
    .line 297
    goto :goto_1

    .line 298
    :cond_8
    instance-of v0, p0, Landroid/database/sqlite/SQLiteDatabaseLockedException;

    .line 299
    .line 300
    if-eqz v0, :cond_9

    .line 301
    .line 302
    sget-object p1, Lgvr;->q:Lgvr;

    .line 303
    .line 304
    goto :goto_1

    .line 305
    :cond_9
    instance-of v0, p0, Landroid/database/sqlite/SQLiteCantOpenDatabaseException;

    .line 306
    .line 307
    if-eqz v0, :cond_a

    .line 308
    .line 309
    sget-object p1, Lgvr;->r:Lgvr;

    .line 310
    .line 311
    goto :goto_1

    .line 312
    :cond_a
    instance-of v0, p0, Landroid/database/sqlite/SQLiteConstraintException;

    .line 313
    .line 314
    if-eqz v0, :cond_b

    .line 315
    .line 316
    sget-object p1, Lgvr;->s:Lgvr;

    .line 317
    .line 318
    goto :goto_1

    .line 319
    :cond_b
    instance-of v0, p0, Landroid/database/sqlite/SQLiteException;

    .line 320
    .line 321
    if-eqz v0, :cond_c

    .line 322
    .line 323
    sget-object p1, Lgvr;->n:Lgvr;

    .line 324
    .line 325
    goto :goto_1

    .line 326
    :cond_c
    instance-of p0, p0, Ljava/io/IOException;

    .line 327
    .line 328
    if-eqz p0, :cond_10

    .line 329
    .line 330
    sget-object p1, Lgvr;->t:Lgvr;

    .line 331
    .line 332
    goto :goto_1

    .line 333
    :cond_d
    instance-of p1, p0, Ladfe;

    .line 334
    .line 335
    if-eqz p1, :cond_e

    .line 336
    .line 337
    sget-object p1, Lgvr;->b:Lgvr;

    .line 338
    .line 339
    goto :goto_1

    .line 340
    :cond_e
    instance-of p0, p0, Ljava/util/concurrent/CancellationException;

    .line 341
    .line 342
    if-eqz p0, :cond_f

    .line 343
    .line 344
    sget-object p1, Lgvr;->j:Lgvr;

    .line 345
    .line 346
    goto :goto_1

    .line 347
    :cond_f
    sget-object p1, Lgvr;->a:Lgvr;

    .line 348
    .line 349
    :cond_10
    :goto_1
    iget-object p0, v7, Lgvv;->g:Lqhw;

    .line 350
    .line 351
    sget-object v0, Lgyq;->j:Lgyq;

    .line 352
    .line 353
    new-array v2, v2, [Ljava/lang/Object;

    .line 354
    .line 355
    aput-object p1, v2, v1

    .line 356
    .line 357
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 358
    .line 359
    .line 360
    invoke-static {v8}, Lj$/nio/file/Files;->deleteIfExists(Lj$/nio/file/Path;)Z

    .line 361
    .line 362
    .line 363
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final e(Ljava/util/Map;)Ljava/util/Collection;
    .locals 11

    .line 1
    const-string v0, "image-file-zip"

    .line 2
    .line 3
    const-string v1, "restoreFiles"

    .line 4
    .line 5
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileBackupDataProvider"

    .line 6
    .line 7
    const-string v3, "filesToRestore"

    .line 8
    .line 9
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v3, "ImageFileBackupDataProvider.kt"

    .line 13
    .line 14
    const/4 v4, 0x0

    .line 15
    :try_start_0
    invoke-interface {p1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Ljava/io/File;

    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    invoke-static {p1}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 24
    .line 25
    .line 26
    move-result-object v7

    .line 27
    if-eqz v7, :cond_0

    .line 28
    .line 29
    sget-object p1, Lgvv;->e:Lxhg;

    .line 30
    .line 31
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    const/16 v6, 0x98

    .line 36
    .line 37
    invoke-interface {v5, v2, v1, v6, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    check-cast v5, Lxhd;

    .line 42
    .line 43
    const-string v6, "starting image file restore"

    .line 44
    .line 45
    invoke-interface {v5, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    new-instance v5, Lwi;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1

    .line 49
    .line 50
    const/16 v9, 0x9

    .line 51
    .line 52
    const/4 v10, 0x0

    .line 53
    const/4 v8, 0x0

    .line 54
    move-object v6, p0

    .line 55
    :try_start_1
    invoke-direct/range {v5 .. v10}, Lwi;-><init>(Lgvv;Lj$/nio/file/Path;Lacvx;I[S)V

    .line 56
    .line 57
    .line 58
    invoke-static {v5}, Lacyz;->i(Lacxw;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    const/16 p1, 0x9e

    .line 66
    .line 67
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    check-cast p0, Lxhd;

    .line 72
    .line 73
    const-string p1, "finished image file restore"

    .line 74
    .line 75
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    iget-object p0, v6, Lgvv;->g:Lqhw;

    .line 79
    .line 80
    sget-object p1, Lgyq;->l:Lgyq;

    .line 81
    .line 82
    new-array v5, v4, [Ljava/lang/Object;

    .line 83
    .line 84
    invoke-interface {p0, p1, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    goto :goto_2

    .line 92
    :cond_0
    move-object v6, p0

    .line 93
    sget-object p0, Lacuo;->a:Lacuo;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 94
    .line 95
    goto :goto_2

    .line 96
    :catch_0
    move-exception v0

    .line 97
    goto :goto_0

    .line 98
    :catch_1
    move-exception v0

    .line 99
    move-object v6, p0

    .line 100
    :goto_0
    move-object p0, v0

    .line 101
    instance-of p1, p0, Lgvu;

    .line 102
    .line 103
    if-eqz p1, :cond_1

    .line 104
    .line 105
    move-object p1, p0

    .line 106
    check-cast p1, Lgvu;

    .line 107
    .line 108
    iget-object p1, p1, Lgvu;->a:Lgvt;

    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_1
    instance-of p1, p0, Ladfe;

    .line 112
    .line 113
    if-eqz p1, :cond_2

    .line 114
    .line 115
    sget-object p1, Lgvt;->b:Lgvt;

    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_2
    instance-of p1, p0, Ljava/util/concurrent/CancellationException;

    .line 119
    .line 120
    if-eqz p1, :cond_3

    .line 121
    .line 122
    sget-object p1, Lgvt;->m:Lgvt;

    .line 123
    .line 124
    goto :goto_1

    .line 125
    :cond_3
    sget-object p1, Lgvt;->a:Lgvt;

    .line 126
    .line 127
    :goto_1
    sget-object v0, Lgvv;->e:Lxhg;

    .line 128
    .line 129
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    check-cast v0, Lxhd;

    .line 134
    .line 135
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    const/16 v0, 0xa9

    .line 140
    .line 141
    invoke-interface {p0, v2, v1, v0, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    check-cast p0, Lxhd;

    .line 146
    .line 147
    const-string v0, "failed to restore image files"

    .line 148
    .line 149
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    iget-object p0, v6, Lgvv;->g:Lqhw;

    .line 153
    .line 154
    sget-object v0, Lgyq;->m:Lgyq;

    .line 155
    .line 156
    const/4 v1, 0x1

    .line 157
    new-array v1, v1, [Ljava/lang/Object;

    .line 158
    .line 159
    aput-object p1, v1, v4

    .line 160
    .line 161
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    sget-object p0, Lacuo;->a:Lacuo;

    .line 165
    .line 166
    :goto_2
    return-object p0
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "ImageFileBackupDataProvider.onCreate"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "applicationContext"

    .line 7
    .line 8
    :try_start_0
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string p0, "def"

    .line 12
    .line 13
    invoke-static {p2, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 22
    .line 23
    .line 24
    throw p0
.end method

.method public final gc()V
    .locals 0

    .line 1
    const-string p0, "ImageFileBackupDataProvider.onDestroy"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
