.class public final Ldbz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# static fields
.field private static final a:Ljava/lang/String;

.field private static final b:J


# instance fields
.field private final c:Landroid/content/Context;

.field private final d:Lcyd;

.field private e:I

.field private final f:Llut;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "ForceStopRunnable"

    .line 2
    .line 3
    invoke-static {v0}, Lcvy;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ldbz;->a:Ljava/lang/String;

    .line 8
    .line 9
    sget-object v0, Ljava/util/concurrent/TimeUnit;->DAYS:Ljava/util/concurrent/TimeUnit;

    .line 10
    .line 11
    const-wide v0, 0x496cebb800L

    .line 12
    .line 13
    .line 14
    .line 15
    .line 16
    sput-wide v0, Ldbz;->b:J

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcyd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Ldbz;->c:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p2, p0, Ldbz;->d:Lcyd;

    .line 11
    .line 12
    iget-object p1, p2, Lcyd;->k:Llut;

    .line 13
    .line 14
    iput-object p1, p0, Ldbz;->f:Llut;

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    iput p1, p0, Ldbz;->e:I

    .line 18
    .line 19
    return-void
.end method

.method static a(Landroid/content/Context;)Landroid/content/Intent;
    .locals 3

    .line 1
    new-instance v0, Landroid/content/Intent;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    .line 4
    .line 5
    .line 6
    const-class v1, Landroidx/work/impl/utils/ForceStopRunnable$BroadcastReceiver;

    .line 7
    .line 8
    new-instance v2, Landroid/content/ComponentName;

    .line 9
    .line 10
    invoke-direct {v2, p0, v1}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, v2}, Landroid/content/Intent;->setComponent(Landroid/content/ComponentName;)Landroid/content/Intent;

    .line 14
    .line 15
    .line 16
    const-string p0, "ACTION_FORCE_STOP_RESCHEDULE"

    .line 17
    .line 18
    invoke-virtual {v0, p0}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 19
    .line 20
    .line 21
    return-object v0
.end method

.method public static b(Landroid/content/Context;)V
    .locals 5

    .line 1
    const-string v0, "alarm"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Landroid/app/AlarmManager;

    .line 8
    .line 9
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 10
    .line 11
    invoke-static {p0}, Ldbz;->a(Landroid/content/Context;)Landroid/content/Intent;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    const/16 v3, 0x1f

    .line 16
    .line 17
    if-lt v1, v3, :cond_0

    .line 18
    .line 19
    const/high16 v1, 0xa000000

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/high16 v1, 0x8000000

    .line 23
    .line 24
    :goto_0
    const/4 v3, -0x1

    .line 25
    invoke-static {p0, v3, v2, v1}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 30
    .line 31
    .line 32
    move-result-wide v1

    .line 33
    sget-wide v3, Ldbz;->b:J

    .line 34
    .line 35
    add-long/2addr v1, v3

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    const/4 v3, 0x0

    .line 39
    invoke-virtual {v0, v3, v1, v2, p0}, Landroid/app/AlarmManager;->setExact(IJLandroid/app/PendingIntent;)V

    .line 40
    .line 41
    .line 42
    :cond_1
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v2, "last_force_stop_ms"

    .line 4
    .line 5
    const-string v3, "reschedule_needed"

    .line 6
    .line 7
    :try_start_0
    iget-object v4, v1, Ldbz;->d:Lcyd;

    .line 8
    .line 9
    iget-object v0, v4, Lcyd;->c:Lcvf;

    .line 10
    .line 11
    iget-object v5, v0, Lcvf;->i:Ljava/lang/String;

    .line 12
    .line 13
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 14
    .line 15
    .line 16
    move-result v5

    .line 17
    if-eqz v5, :cond_0

    .line 18
    .line 19
    invoke-static {}, Lcvy;->b()V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget-object v5, v1, Ldbz;->c:Landroid/content/Context;

    .line 24
    .line 25
    invoke-static {v5, v0}, Ldcf;->a(Landroid/content/Context;Lcvf;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    invoke-static {}, Lcvy;->b()V

    .line 30
    .line 31
    .line 32
    if-eqz v0, :cond_22

    .line 33
    .line 34
    :goto_0
    iget-object v5, v1, Ldbz;->c:Landroid/content/Context;

    .line 35
    .line 36
    const-class v0, Landroid/os/UserManager;

    .line 37
    .line 38
    invoke-virtual {v5, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Landroid/os/UserManager;

    .line 43
    .line 44
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/UserManager;)Z

    .line 45
    .line 46
    .line 47
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 48
    if-eqz v0, :cond_21

    .line 49
    .line 50
    :goto_1
    const-string v0, "context"

    .line 51
    .line 52
    if-nez v5, :cond_1

    .line 53
    .line 54
    :try_start_1
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    :cond_1
    invoke-static {v5}, Lbou;->U(Landroid/content/Context;)Ljava/io/File;

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    invoke-virtual {v6}, Ljava/io/File;->exists()Z

    .line 62
    .line 63
    .line 64
    move-result v6

    .line 65
    const/4 v7, 0x3

    .line 66
    const/4 v8, 0x0

    .line 67
    if-eqz v6, :cond_9

    .line 68
    .line 69
    invoke-static {}, Lcvy;->b()V

    .line 70
    .line 71
    .line 72
    sget-object v6, Lcxr;->a:Ljava/lang/String;

    .line 73
    .line 74
    if-nez v5, :cond_2

    .line 75
    .line 76
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    :cond_2
    invoke-static {v5}, Lbou;->U(Landroid/content/Context;)Ljava/io/File;

    .line 80
    .line 81
    .line 82
    move-result-object v9

    .line 83
    if-nez v5, :cond_3

    .line 84
    .line 85
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    :cond_3
    new-instance v0, Ljava/io/File;

    .line 89
    .line 90
    invoke-virtual {v5}, Landroid/content/Context;->getNoBackupFilesDir()Ljava/io/File;

    .line 91
    .line 92
    .line 93
    move-result-object v10

    .line 94
    const-string v11, "androidx.work.workdb"

    .line 95
    .line 96
    invoke-direct {v0, v10, v11}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sget-object v10, Lcxr;->b:[Ljava/lang/String;

    .line 100
    .line 101
    array-length v11, v10

    .line 102
    invoke-static {v7}, Lzws;->Y(I)I

    .line 103
    .line 104
    .line 105
    move-result v11

    .line 106
    const/16 v12, 0x10

    .line 107
    .line 108
    if-ge v11, v12, :cond_4

    .line 109
    .line 110
    move v11, v12

    .line 111
    :cond_4
    new-instance v12, Ljava/util/LinkedHashMap;

    .line 112
    .line 113
    invoke-direct {v12, v11}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 114
    .line 115
    .line 116
    move v11, v8

    .line 117
    :goto_2
    if-ge v11, v7, :cond_5

    .line 118
    .line 119
    aget-object v13, v10, v11

    .line 120
    .line 121
    new-instance v14, Ljava/io/File;

    .line 122
    .line 123
    invoke-virtual {v9}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v15

    .line 127
    invoke-static {v15}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v15

    .line 131
    invoke-static {v13}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object v7

    .line 135
    invoke-virtual {v15, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v7

    .line 139
    invoke-direct {v14, v7}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    new-instance v7, Ljava/io/File;

    .line 143
    .line 144
    invoke-virtual {v0}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object v15

    .line 148
    invoke-static {v15}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v15

    .line 152
    invoke-static {v13}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v13

    .line 156
    invoke-virtual {v15, v13}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v13

    .line 160
    invoke-direct {v7, v13}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    new-instance v13, Lactk;

    .line 164
    .line 165
    invoke-direct {v13, v14, v7}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    iget-object v7, v13, Lactk;->a:Ljava/lang/Object;

    .line 169
    .line 170
    iget-object v13, v13, Lactk;->b:Ljava/lang/Object;

    .line 171
    .line 172
    invoke-interface {v12, v7, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    add-int/lit8 v11, v11, 0x1

    .line 176
    .line 177
    const/4 v7, 0x3

    .line 178
    goto :goto_2

    .line 179
    :cond_5
    new-instance v7, Lactk;

    .line 180
    .line 181
    invoke-direct {v7, v9, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 182
    .line 183
    .line 184
    invoke-static {v12, v7}, Lzws;->ad(Ljava/util/Map;Lactk;)Ljava/util/Map;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 197
    .line 198
    .line 199
    move-result v7

    .line 200
    if-eqz v7, :cond_9

    .line 201
    .line 202
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v7

    .line 206
    check-cast v7, Ljava/util/Map$Entry;

    .line 207
    .line 208
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    move-result-object v9

    .line 212
    check-cast v9, Ljava/io/File;

    .line 213
    .line 214
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    move-result-object v7

    .line 218
    check-cast v7, Ljava/io/File;

    .line 219
    .line 220
    invoke-virtual {v9}, Ljava/io/File;->exists()Z

    .line 221
    .line 222
    .line 223
    move-result v10

    .line 224
    if-eqz v10, :cond_8

    .line 225
    .line 226
    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    .line 227
    .line 228
    .line 229
    move-result v10

    .line 230
    if-eqz v10, :cond_6

    .line 231
    .line 232
    invoke-static {}, Lcvy;->b()V

    .line 233
    .line 234
    .line 235
    const-string v10, "Over-writing contents of "

    .line 236
    .line 237
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v11

    .line 244
    invoke-virtual {v10, v11}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    move-result-object v10

    .line 248
    invoke-static {v6, v10}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 249
    .line 250
    .line 251
    :cond_6
    invoke-virtual {v9, v7}, Ljava/io/File;->renameTo(Ljava/io/File;)Z

    .line 252
    .line 253
    .line 254
    move-result v10

    .line 255
    if-eqz v10, :cond_7

    .line 256
    .line 257
    invoke-static {v9}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 258
    .line 259
    .line 260
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 261
    .line 262
    .line 263
    goto :goto_4

    .line 264
    :cond_7
    invoke-static {v9}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    :goto_4
    invoke-static {}, Lcvy;->b()V
    :try_end_1
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_1 .. :try_end_1} :catch_5
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 271
    .line 272
    .line 273
    :cond_8
    goto :goto_3

    .line 274
    :cond_9
    :try_start_2
    invoke-static {}, Lcvy;->b()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 275
    .line 276
    .line 277
    :try_start_3
    iget-object v7, v4, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 278
    .line 279
    sget-object v0, Lcyx;->a:Ljava/lang/String;

    .line 280
    .line 281
    invoke-static {v5}, Lcyv;->a(Landroid/content/Context;)Landroid/app/job/JobScheduler;

    .line 282
    .line 283
    .line 284
    move-result-object v0

    .line 285
    invoke-static {v5, v0}, Lcyx;->f(Landroid/content/Context;Landroid/app/job/JobScheduler;)Ljava/util/List;

    .line 286
    .line 287
    .line 288
    move-result-object v9

    .line 289
    invoke-virtual {v7}, Landroidx/work/impl/WorkDatabase;->B()Ldaw;

    .line 290
    .line 291
    .line 292
    move-result-object v10

    .line 293
    invoke-interface {v10}, Ldaw;->b()Ljava/util/List;

    .line 294
    .line 295
    .line 296
    move-result-object v10

    .line 297
    new-instance v11, Ljava/util/HashSet;

    .line 298
    .line 299
    invoke-direct {v11, v10}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 300
    .line 301
    .line 302
    if-eqz v9, :cond_a

    .line 303
    .line 304
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 305
    .line 306
    .line 307
    move-result v12

    .line 308
    goto :goto_5

    .line 309
    :cond_a
    move v12, v8

    .line 310
    :goto_5
    new-instance v13, Ljava/util/HashSet;

    .line 311
    .line 312
    invoke-direct {v13, v12}, Ljava/util/HashSet;-><init>(I)V

    .line 313
    .line 314
    .line 315
    if-eqz v9, :cond_c

    .line 316
    .line 317
    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z

    .line 318
    .line 319
    .line 320
    move-result v12

    .line 321
    if-nez v12, :cond_c

    .line 322
    .line 323
    invoke-static {v5}, Lcvf;->a(Landroid/content/Context;)V

    .line 324
    .line 325
    .line 326
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 327
    .line 328
    .line 329
    move-result-object v9

    .line 330
    :goto_6
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 331
    .line 332
    .line 333
    move-result v12

    .line 334
    if-eqz v12, :cond_c

    .line 335
    .line 336
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object v12

    .line 340
    check-cast v12, Landroid/app/job/JobInfo;

    .line 341
    .line 342
    invoke-static {v12}, Lcyx;->e(Landroid/app/job/JobInfo;)Ldaz;

    .line 343
    .line 344
    .line 345
    move-result-object v14

    .line 346
    invoke-static {v12}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/job/JobInfo;)[Landroid/app/job/JobInfo$TriggerContentUri;

    .line 347
    .line 348
    .line 349
    if-eqz v14, :cond_b

    .line 350
    .line 351
    iget-object v14, v14, Ldaz;->a:Ljava/lang/String;

    .line 352
    .line 353
    invoke-interface {v11, v14}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 354
    .line 355
    .line 356
    move-result v15

    .line 357
    if-eqz v15, :cond_b

    .line 358
    .line 359
    invoke-virtual {v12}, Landroid/app/job/JobInfo;->isPersisted()Z

    .line 360
    .line 361
    .line 362
    move-result v15

    .line 363
    if-nez v15, :cond_b

    .line 364
    .line 365
    invoke-interface {v13, v14}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 366
    .line 367
    .line 368
    goto :goto_7

    .line 369
    :cond_b
    invoke-virtual {v12}, Landroid/app/job/JobInfo;->getId()I

    .line 370
    .line 371
    .line 372
    move-result v12

    .line 373
    invoke-static {v0, v12}, Lcyx;->g(Landroid/app/job/JobScheduler;I)V

    .line 374
    .line 375
    .line 376
    :goto_7
    goto :goto_6

    .line 377
    :cond_c
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 382
    .line 383
    .line 384
    move-result v9

    .line 385
    if-eqz v9, :cond_e

    .line 386
    .line 387
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 388
    .line 389
    .line 390
    move-result-object v9

    .line 391
    check-cast v9, Ljava/lang/String;

    .line 392
    .line 393
    invoke-interface {v13, v9}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 394
    .line 395
    .line 396
    move-result v9

    .line 397
    if-nez v9, :cond_d

    .line 398
    .line 399
    invoke-static {}, Lcvy;->b()V

    .line 400
    .line 401
    .line 402
    const/4 v0, 0x1

    .line 403
    goto :goto_9

    .line 404
    :cond_d
    goto :goto_8

    .line 405
    :cond_e
    move v0, v8

    .line 406
    :goto_9
    const-wide/16 v11, -0x1

    .line 407
    .line 408
    if-eqz v0, :cond_10

    .line 409
    .line 410
    invoke-virtual {v7}, Lcig;->o()V
    :try_end_3
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_3 .. :try_end_3} :catch_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 411
    .line 412
    .line 413
    :try_start_4
    invoke-virtual {v7}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 414
    .line 415
    .line 416
    move-result-object v9

    .line 417
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 418
    .line 419
    .line 420
    move-result-object v10

    .line 421
    :goto_a
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 422
    .line 423
    .line 424
    move-result v13

    .line 425
    if-eqz v13, :cond_f

    .line 426
    .line 427
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 428
    .line 429
    .line 430
    move-result-object v13

    .line 431
    check-cast v13, Ljava/lang/String;

    .line 432
    .line 433
    invoke-interface {v9, v13, v11, v12}, Ldbh;->x(Ljava/lang/String;J)V

    .line 434
    .line 435
    .line 436
    goto :goto_a

    .line 437
    :cond_f
    invoke-virtual {v7}, Lcig;->s()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 438
    .line 439
    .line 440
    :try_start_5
    invoke-virtual {v7}, Lcig;->q()V

    .line 441
    .line 442
    .line 443
    goto :goto_b

    .line 444
    :catchall_0
    move-exception v0

    .line 445
    invoke-virtual {v7}, Lcig;->q()V

    .line 446
    .line 447
    .line 448
    throw v0

    .line 449
    :cond_10
    :goto_b
    iget-object v7, v4, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 450
    .line 451
    invoke-virtual {v7}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 452
    .line 453
    .line 454
    move-result-object v9

    .line 455
    invoke-virtual {v7}, Landroidx/work/impl/WorkDatabase;->D()Ldbd;

    .line 456
    .line 457
    .line 458
    move-result-object v10

    .line 459
    invoke-virtual {v7}, Lcig;->o()V
    :try_end_5
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_5 .. :try_end_5} :catch_3
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 460
    .line 461
    .line 462
    :try_start_6
    invoke-interface {v9}, Ldbh;->g()Ljava/util/List;

    .line 463
    .line 464
    .line 465
    move-result-object v13

    .line 466
    if-eqz v13, :cond_11

    .line 467
    .line 468
    invoke-interface {v13}, Ljava/util/List;->isEmpty()Z

    .line 469
    .line 470
    .line 471
    move-result v14

    .line 472
    if-nez v14, :cond_11

    .line 473
    .line 474
    const/4 v14, 0x1

    .line 475
    goto :goto_c

    .line 476
    :cond_11
    move v14, v8

    .line 477
    :goto_c
    if-eqz v14, :cond_12

    .line 478
    .line 479
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 480
    .line 481
    .line 482
    move-result-object v13

    .line 483
    :goto_d
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 484
    .line 485
    .line 486
    move-result v15

    .line 487
    if-eqz v15, :cond_12

    .line 488
    .line 489
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    move-result-object v15

    .line 493
    check-cast v15, Ldbg;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 494
    .line 495
    const/16 v16, 0x1

    .line 496
    .line 497
    :try_start_7
    sget-object v6, Lcwi;->a:Lcwi;

    .line 498
    .line 499
    iget-object v15, v15, Ldbg;->b:Ljava/lang/String;

    .line 500
    .line 501
    invoke-interface {v9, v6, v15}, Ldbh;->B(Lcwi;Ljava/lang/String;)V

    .line 502
    .line 503
    .line 504
    const/16 v6, -0x200

    .line 505
    .line 506
    invoke-interface {v9, v15, v6}, Ldbh;->r(Ljava/lang/String;I)V

    .line 507
    .line 508
    .line 509
    invoke-interface {v9, v15, v11, v12}, Ldbh;->x(Ljava/lang/String;J)V

    .line 510
    .line 511
    .line 512
    goto :goto_d

    .line 513
    :cond_12
    const/16 v16, 0x1

    .line 514
    .line 515
    invoke-interface {v10}, Ldbd;->b()V

    .line 516
    .line 517
    .line 518
    invoke-virtual {v7}, Lcig;->s()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 519
    .line 520
    .line 521
    :try_start_8
    invoke-virtual {v7}, Lcig;->q()V

    .line 522
    .line 523
    .line 524
    if-nez v14, :cond_13

    .line 525
    .line 526
    if-nez v0, :cond_13

    .line 527
    .line 528
    move v0, v8

    .line 529
    goto :goto_e

    .line 530
    :cond_13
    move/from16 v0, v16

    .line 531
    .line 532
    :goto_e
    iget-object v6, v1, Ldbz;->d:Lcyd;

    .line 533
    .line 534
    iget-object v7, v6, Lcyd;->k:Llut;

    .line 535
    .line 536
    iget-object v7, v7, Llut;->a:Ljava/lang/Object;

    .line 537
    .line 538
    check-cast v7, Landroidx/work/impl/WorkDatabase;

    .line 539
    .line 540
    invoke-virtual {v7}, Landroidx/work/impl/WorkDatabase;->A()Ldar;

    .line 541
    .line 542
    .line 543
    move-result-object v7

    .line 544
    invoke-interface {v7, v3}, Ldar;->a(Ljava/lang/String;)Ljava/lang/Long;

    .line 545
    .line 546
    .line 547
    move-result-object v7

    .line 548
    const-wide/16 v9, 0x0

    .line 549
    .line 550
    if-eqz v7, :cond_14

    .line 551
    .line 552
    invoke-virtual {v7}, Ljava/lang/Long;->longValue()J

    .line 553
    .line 554
    .line 555
    move-result-wide v11

    .line 556
    const-wide/16 v13, 0x1

    .line 557
    .line 558
    cmp-long v7, v11, v13

    .line 559
    .line 560
    if-nez v7, :cond_14

    .line 561
    .line 562
    invoke-static {}, Lcvy;->b()V

    .line 563
    .line 564
    .line 565
    invoke-virtual {v6}, Lcyd;->g()V

    .line 566
    .line 567
    .line 568
    iget-object v0, v6, Lcyd;->k:Llut;

    .line 569
    .line 570
    new-instance v6, Ldaq;

    .line 571
    .line 572
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 573
    .line 574
    .line 575
    move-result-object v7

    .line 576
    invoke-direct {v6, v3, v7}, Ldaq;-><init>(Ljava/lang/String;Ljava/lang/Long;)V

    .line 577
    .line 578
    .line 579
    iget-object v0, v0, Llut;->a:Ljava/lang/Object;

    .line 580
    .line 581
    check-cast v0, Landroidx/work/impl/WorkDatabase;

    .line 582
    .line 583
    invoke-virtual {v0}, Landroidx/work/impl/WorkDatabase;->A()Ldar;

    .line 584
    .line 585
    .line 586
    move-result-object v0

    .line 587
    invoke-interface {v0, v6}, Ldar;->b(Ldaq;)V
    :try_end_8
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_8 .. :try_end_8} :catch_2
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 588
    .line 589
    .line 590
    goto/16 :goto_15

    .line 591
    .line 592
    :cond_14
    :try_start_9
    sget v7, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 593
    .line 594
    const/16 v11, 0x1f

    .line 595
    .line 596
    if-lt v7, v11, :cond_15

    .line 597
    .line 598
    const/high16 v7, 0x22000000

    .line 599
    .line 600
    goto :goto_f

    .line 601
    :cond_15
    const/high16 v7, 0x20000000

    .line 602
    .line 603
    :goto_f
    iget-object v11, v1, Ldbz;->c:Landroid/content/Context;

    .line 604
    .line 605
    invoke-static {v11}, Ldbz;->a(Landroid/content/Context;)Landroid/content/Intent;

    .line 606
    .line 607
    .line 608
    move-result-object v12

    .line 609
    const/4 v13, -0x1

    .line 610
    invoke-static {v11, v13, v12, v7}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    .line 611
    .line 612
    .line 613
    move-result-object v7

    .line 614
    sget v12, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 615
    .line 616
    const/16 v13, 0x1e

    .line 617
    .line 618
    if-lt v12, v13, :cond_19

    .line 619
    .line 620
    if-eqz v7, :cond_16

    .line 621
    .line 622
    invoke-virtual {v7}, Landroid/app/PendingIntent;->cancel()V

    .line 623
    .line 624
    .line 625
    :cond_16
    const-string v7, "activity"

    .line 626
    .line 627
    invoke-virtual {v11, v7}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 628
    .line 629
    .line 630
    move-result-object v7

    .line 631
    check-cast v7, Landroid/app/ActivityManager;

    .line 632
    .line 633
    const/4 v11, 0x0

    .line 634
    invoke-static {v7, v11, v8, v8}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ActivityManager;Ljava/lang/String;II)Ljava/util/List;

    .line 635
    .line 636
    .line 637
    move-result-object v7

    .line 638
    if-eqz v7, :cond_1a

    .line 639
    .line 640
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 641
    .line 642
    .line 643
    move-result v11

    .line 644
    if-nez v11, :cond_1a

    .line 645
    .line 646
    iget-object v11, v1, Ldbz;->f:Llut;

    .line 647
    .line 648
    iget-object v11, v11, Llut;->a:Ljava/lang/Object;

    .line 649
    .line 650
    check-cast v11, Landroidx/work/impl/WorkDatabase;

    .line 651
    .line 652
    invoke-virtual {v11}, Landroidx/work/impl/WorkDatabase;->A()Ldar;

    .line 653
    .line 654
    .line 655
    move-result-object v11

    .line 656
    invoke-interface {v11, v2}, Ldar;->a(Ljava/lang/String;)Ljava/lang/Long;

    .line 657
    .line 658
    .line 659
    move-result-object v11

    .line 660
    if-eqz v11, :cond_17

    .line 661
    .line 662
    invoke-virtual {v11}, Ljava/lang/Long;->longValue()J

    .line 663
    .line 664
    .line 665
    move-result-wide v9

    .line 666
    :cond_17
    :goto_10
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 667
    .line 668
    .line 669
    move-result v11

    .line 670
    if-ge v8, v11, :cond_1a

    .line 671
    .line 672
    invoke-interface {v7, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 673
    .line 674
    .line 675
    move-result-object v11

    .line 676
    invoke-static {v11}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/app/ApplicationExitInfo;

    .line 677
    .line 678
    .line 679
    move-result-object v11

    .line 680
    invoke-static {v11}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)I

    .line 681
    .line 682
    .line 683
    move-result v12

    .line 684
    const/16 v13, 0xa

    .line 685
    .line 686
    if-ne v12, v13, :cond_18

    .line 687
    .line 688
    invoke-static {v11}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)J

    .line 689
    .line 690
    .line 691
    move-result-wide v11

    .line 692
    cmp-long v11, v11, v9

    .line 693
    .line 694
    if-gez v11, :cond_1b

    .line 695
    .line 696
    :cond_18
    add-int/lit8 v8, v8, 0x1

    .line 697
    .line 698
    goto :goto_10

    .line 699
    :cond_19
    if-nez v7, :cond_1a

    .line 700
    .line 701
    invoke-static {v11}, Ldbz;->b(Landroid/content/Context;)V
    :try_end_9
    .catch Ljava/lang/SecurityException; {:try_start_9 .. :try_end_9} :catch_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_9 .. :try_end_9} :catch_0
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_9 .. :try_end_9} :catch_2
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 702
    .line 703
    .line 704
    goto :goto_12

    .line 705
    :cond_1a
    if-eqz v0, :cond_1f

    .line 706
    .line 707
    :try_start_a
    invoke-static {}, Lcvy;->b()V

    .line 708
    .line 709
    .line 710
    iget-object v0, v6, Lcyd;->c:Lcvf;

    .line 711
    .line 712
    iget-object v7, v6, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 713
    .line 714
    iget-object v6, v6, Lcyd;->e:Ljava/util/List;

    .line 715
    .line 716
    invoke-static {v0, v7, v6}, Lcxh;->a(Lcvf;Landroidx/work/impl/WorkDatabase;Ljava/util/List;)V

    .line 717
    .line 718
    .line 719
    goto/16 :goto_15

    .line 720
    .line 721
    :catch_0
    move-exception v0

    .line 722
    goto :goto_11

    .line 723
    :catch_1
    move-exception v0

    .line 724
    :goto_11
    invoke-static {}, Lcvy;->b()V

    .line 725
    .line 726
    .line 727
    sget-object v6, Ldbz;->a:Ljava/lang/String;

    .line 728
    .line 729
    const-string v7, "Ignoring exception"

    .line 730
    .line 731
    invoke-static {v6, v7, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 732
    .line 733
    .line 734
    :cond_1b
    :goto_12
    invoke-static {}, Lcvy;->b()V

    .line 735
    .line 736
    .line 737
    iget-object v0, v1, Ldbz;->d:Lcyd;

    .line 738
    .line 739
    invoke-virtual {v0}, Lcyd;->g()V

    .line 740
    .line 741
    .line 742
    iget-object v6, v1, Ldbz;->f:Llut;

    .line 743
    .line 744
    iget-object v0, v0, Lcyd;->c:Lcvf;

    .line 745
    .line 746
    iget-object v0, v0, Lcvf;->q:Lbou;

    .line 747
    .line 748
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 749
    .line 750
    .line 751
    move-result-wide v7

    .line 752
    new-instance v0, Ldaq;

    .line 753
    .line 754
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 755
    .line 756
    .line 757
    move-result-object v7

    .line 758
    invoke-direct {v0, v2, v7}, Ldaq;-><init>(Ljava/lang/String;Ljava/lang/Long;)V

    .line 759
    .line 760
    .line 761
    iget-object v6, v6, Llut;->a:Ljava/lang/Object;

    .line 762
    .line 763
    check-cast v6, Landroidx/work/impl/WorkDatabase;

    .line 764
    .line 765
    invoke-virtual {v6}, Landroidx/work/impl/WorkDatabase;->A()Ldar;

    .line 766
    .line 767
    .line 768
    move-result-object v6

    .line 769
    invoke-interface {v6, v0}, Ldar;->b(Ldaq;)V

    .line 770
    .line 771
    .line 772
    goto/16 :goto_15

    .line 773
    .line 774
    :catchall_1
    move-exception v0

    .line 775
    goto :goto_13

    .line 776
    :catchall_2
    move-exception v0

    .line 777
    const/16 v16, 0x1

    .line 778
    .line 779
    :goto_13
    invoke-virtual {v7}, Lcig;->q()V

    .line 780
    .line 781
    .line 782
    throw v0
    :try_end_a
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_a .. :try_end_a} :catch_2
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 783
    :catch_2
    move-exception v0

    .line 784
    goto :goto_14

    .line 785
    :catch_3
    move-exception v0

    .line 786
    const/16 v16, 0x1

    .line 787
    .line 788
    :goto_14
    :try_start_b
    iget v6, v1, Ldbz;->e:I

    .line 789
    .line 790
    add-int/lit8 v6, v6, 0x1

    .line 791
    .line 792
    iput v6, v1, Ldbz;->e:I

    .line 793
    .line 794
    const/4 v7, 0x3

    .line 795
    if-lt v6, v7, :cond_1e

    .line 796
    .line 797
    instance-of v2, v0, Landroid/database/sqlite/SQLiteAccessPermException;

    .line 798
    .line 799
    if-nez v2, :cond_1c

    .line 800
    .line 801
    instance-of v2, v0, Landroid/database/sqlite/SQLiteCantOpenDatabaseException;

    .line 802
    .line 803
    if-nez v2, :cond_1c

    .line 804
    .line 805
    instance-of v2, v0, Landroid/database/sqlite/SQLiteConstraintException;

    .line 806
    .line 807
    if-nez v2, :cond_1c

    .line 808
    .line 809
    instance-of v2, v0, Landroid/database/sqlite/SQLiteDatabaseCorruptException;

    .line 810
    .line 811
    if-nez v2, :cond_1c

    .line 812
    .line 813
    instance-of v2, v0, Landroid/database/sqlite/SQLiteDatabaseLockedException;

    .line 814
    .line 815
    if-nez v2, :cond_1c

    .line 816
    .line 817
    instance-of v2, v0, Landroid/database/sqlite/SQLiteDiskIOException;

    .line 818
    .line 819
    if-nez v2, :cond_1c

    .line 820
    .line 821
    instance-of v2, v0, Landroid/database/sqlite/SQLiteFullException;

    .line 822
    .line 823
    if-nez v2, :cond_1c

    .line 824
    .line 825
    instance-of v2, v0, Landroid/database/sqlite/SQLiteTableLockedException;

    .line 826
    .line 827
    if-nez v2, :cond_1c

    .line 828
    .line 829
    throw v0

    .line 830
    :cond_1c
    const-string v2, "The file system on the device is in a bad state. WorkManager cannot access the app\'s internal data store."

    .line 831
    .line 832
    invoke-static {}, Lcvy;->b()V

    .line 833
    .line 834
    .line 835
    sget-object v3, Ldbz;->a:Ljava/lang/String;

    .line 836
    .line 837
    invoke-static {v3, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 838
    .line 839
    .line 840
    new-instance v3, Ljava/lang/IllegalStateException;

    .line 841
    .line 842
    invoke-direct {v3, v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 843
    .line 844
    .line 845
    iget-object v0, v1, Ldbz;->d:Lcyd;

    .line 846
    .line 847
    iget-object v0, v0, Lcyd;->c:Lcvf;

    .line 848
    .line 849
    iget-object v0, v0, Lcvf;->f:Lbmr;

    .line 850
    .line 851
    if-eqz v0, :cond_1d

    .line 852
    .line 853
    invoke-static {}, Lcvy;->b()V

    .line 854
    .line 855
    .line 856
    invoke-interface {v0, v3}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 857
    .line 858
    .line 859
    goto :goto_15

    .line 860
    :cond_1d
    throw v3

    .line 861
    :cond_1e
    invoke-static {}, Lcvy;->b()V

    .line 862
    .line 863
    .line 864
    iget v0, v1, Ldbz;->e:I
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 865
    .line 866
    int-to-long v6, v0

    .line 867
    const-wide/16 v8, 0x12c

    .line 868
    .line 869
    mul-long/2addr v6, v8

    .line 870
    :try_start_c
    invoke-static {v6, v7}, Ljava/lang/Thread;->sleep(J)V
    :try_end_c
    .catch Ljava/lang/InterruptedException; {:try_start_c .. :try_end_c} :catch_4
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 871
    .line 872
    .line 873
    :catch_4
    goto/16 :goto_1

    .line 874
    .line 875
    :catch_5
    move-exception v0

    .line 876
    :try_start_d
    const-string v2, "Unexpected SQLite exception during migrations"

    .line 877
    .line 878
    invoke-static {}, Lcvy;->b()V

    .line 879
    .line 880
    .line 881
    sget-object v3, Ldbz;->a:Ljava/lang/String;

    .line 882
    .line 883
    invoke-static {v3, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 884
    .line 885
    .line 886
    new-instance v3, Ljava/lang/IllegalStateException;

    .line 887
    .line 888
    invoke-direct {v3, v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 889
    .line 890
    .line 891
    iget-object v0, v1, Ldbz;->d:Lcyd;

    .line 892
    .line 893
    iget-object v0, v0, Lcyd;->c:Lcvf;

    .line 894
    .line 895
    iget-object v0, v0, Lcvf;->f:Lbmr;

    .line 896
    .line 897
    if-eqz v0, :cond_20

    .line 898
    .line 899
    invoke-interface {v0, v3}, Lbmr;->accept(Ljava/lang/Object;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_3

    .line 900
    .line 901
    .line 902
    :cond_1f
    :goto_15
    iget-object v0, v1, Ldbz;->d:Lcyd;

    .line 903
    .line 904
    invoke-virtual {v0}, Lcyd;->f()V

    .line 905
    .line 906
    .line 907
    goto :goto_16

    .line 908
    :cond_20
    :try_start_e
    throw v3

    .line 909
    :cond_21
    const-string v0, "WorkManager can\'t be accessed from direct boot, because credential encrypted storage isn\'t accessible.\nDon\'t access or initialize WorkManager from directBootAware components. See https://developer.android.com/training/articles/direct-boot"

    .line 910
    .line 911
    invoke-static {}, Lcvy;->b()V

    .line 912
    .line 913
    .line 914
    sget-object v2, Ldbz;->a:Ljava/lang/String;

    .line 915
    .line 916
    invoke-static {v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 917
    .line 918
    .line 919
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 920
    .line 921
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 922
    .line 923
    .line 924
    iget-object v0, v4, Lcyd;->c:Lcvf;

    .line 925
    .line 926
    iget-object v0, v0, Lcvf;->f:Lbmr;

    .line 927
    .line 928
    if-eqz v0, :cond_23

    .line 929
    .line 930
    invoke-interface {v0, v2}, Lbmr;->accept(Ljava/lang/Object;)V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 931
    .line 932
    .line 933
    :cond_22
    invoke-virtual {v4}, Lcyd;->f()V

    .line 934
    .line 935
    .line 936
    :goto_16
    return-void

    .line 937
    :cond_23
    :try_start_f
    throw v2
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_3

    .line 938
    :catchall_3
    move-exception v0

    .line 939
    iget-object v1, v1, Ldbz;->d:Lcyd;

    .line 940
    .line 941
    invoke-virtual {v1}, Lcyd;->f()V

    .line 942
    .line 943
    .line 944
    throw v0
.end method
