.class public abstract Lnqt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqta;


# static fields
.field public static final d:Lxhg;


# instance fields
.field private final a:Landroid/net/Uri;

.field private final b:Z

.field private final c:Landroid/database/ContentObserver;

.field public final e:Landroid/app/Application;

.field protected final f:Lqzm;

.field protected final g:Lqte;

.field protected final h:Landroid/os/Handler;

.field public final i:Ljava/util/List;

.field public final j:Ljava/util/Set;

.field public k:Z

.field public l:I

.field public volatile m:Z

.field public volatile n:Z

.field public o:Lnqr;

.field private final p:Lqzl;

.field private q:Z

.field private final r:Ljava/lang/Runnable;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/contentdata/AbstractContentDataManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnqt;->d:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method protected constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/os/Handler;

    .line 5
    .line 6
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lnqt;->h:Landroid/os/Handler;

    .line 14
    .line 15
    new-instance v1, Ljava/util/ArrayList;

    .line 16
    .line 17
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Lnqt;->i:Ljava/util/List;

    .line 21
    .line 22
    new-instance v1, Ljava/util/LinkedHashSet;

    .line 23
    .line 24
    invoke-direct {v1}, Ljava/util/LinkedHashSet;-><init>()V

    .line 25
    .line 26
    .line 27
    iput-object v1, p0, Lnqt;->j:Ljava/util/Set;

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    iput-boolean v1, p0, Lnqt;->k:Z

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    iput v1, p0, Lnqt;->l:I

    .line 34
    .line 35
    new-instance v1, Lnqp;

    .line 36
    .line 37
    invoke-direct {v1, p0, v0}, Lnqp;-><init>(Lnqt;Landroid/os/Handler;)V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Lnqt;->c:Landroid/database/ContentObserver;

    .line 41
    .line 42
    new-instance v0, Lfhm;

    .line 43
    .line 44
    const/16 v1, 0xa

    .line 45
    .line 46
    invoke-direct {v0, p0, v1}, Lfhm;-><init>(Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    iput-object v0, p0, Lnqt;->p:Lqzl;

    .line 50
    .line 51
    new-instance v0, Lmvu;

    .line 52
    .line 53
    const/16 v1, 0x12

    .line 54
    .line 55
    invoke-direct {v0, p0, v1}, Lmvu;-><init>(Lnqt;I)V

    .line 56
    .line 57
    .line 58
    iput-object v0, p0, Lnqt;->r:Ljava/lang/Runnable;

    .line 59
    .line 60
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Landroid/app/Application;

    .line 65
    .line 66
    iput-object v0, p0, Lnqt;->e:Landroid/app/Application;

    .line 67
    .line 68
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    iput-object v0, p0, Lnqt;->f:Lqzm;

    .line 73
    .line 74
    invoke-static {p1}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    iput-object p1, p0, Lnqt;->g:Lqte;

    .line 79
    .line 80
    invoke-virtual {p0}, Lnqt;->d()Landroid/net/Uri;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    iput-object p1, p0, Lnqt;->a:Landroid/net/Uri;

    .line 85
    .line 86
    invoke-virtual {p0}, Lnqt;->u()Z

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    iput-boolean p1, p0, Lnqt;->b:Z

    .line 91
    .line 92
    return-void
.end method


# virtual methods
.method public final declared-synchronized a(Ljava/lang/String;Z)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lnqt;->f:Lqzm;

    .line 3
    .line 4
    invoke-virtual {p0}, Lnqt;->c()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    invoke-virtual {v0, p1, v1}, Lqzm;->ar(Ljava/lang/String;I)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0, p2}, Lnqt;->t(Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    :cond_0
    monitor-exit p0

    .line 18
    return-void

    .line 19
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    throw p1

    .line 21
    :catchall_0
    move-exception p1

    .line 22
    goto :goto_0
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public abstract c()I
.end method

.method protected abstract d()Landroid/net/Uri;
.end method

.method public abstract e()Lqic;
.end method

.method public abstract f()Lqif;
.end method

.method protected abstract g()V
.end method

.method protected declared-synchronized h(II)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    monitor-exit p0

    .line 3
    return-void
.end method

.method protected abstract i(Z)V
.end method

.method protected declared-synchronized j(Landroid/database/Cursor;)Z
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    monitor-exit p0

    .line 3
    const/4 p0, 0x1

    .line 4
    return p0
.end method

.method protected abstract k()[Ljava/lang/String;
.end method

.method public l(Landroid/content/Context;Ljava/util/List;Lnpo;)Lnqs;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p3

    .line 4
    .line 5
    const-string v2, "importRecords"

    .line 6
    .line 7
    const-string v3, "com/google/android/libraries/inputmethod/contentdata/AbstractContentDataManager"

    .line 8
    .line 9
    invoke-virtual {v0}, Lnqt;->k()[Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v6

    .line 13
    const-string v10, "AbstractContentDataManager.java"

    .line 14
    .line 15
    const/4 v11, 0x2

    .line 16
    const/4 v12, 0x0

    .line 17
    const/4 v13, 0x0

    .line 18
    :try_start_0
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    invoke-virtual {v0}, Lnqt;->d()Landroid/net/Uri;

    .line 23
    .line 24
    .line 25
    move-result-object v5

    .line 26
    const/4 v8, 0x0

    .line 27
    const/4 v9, 0x0

    .line 28
    const/4 v7, 0x0

    .line 29
    invoke-virtual/range {v4 .. v9}, Landroid/content/ContentResolver;->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 30
    .line 31
    .line 32
    move-result-object v4
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_2
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 33
    const/4 v5, 0x1

    .line 34
    if-eqz v4, :cond_c

    .line 35
    .line 36
    :try_start_1
    invoke-interface {v4}, Landroid/database/Cursor;->getCount()I

    .line 37
    .line 38
    .line 39
    move-result v7

    .line 40
    if-lez v7, :cond_0

    .line 41
    .line 42
    invoke-interface {v4}, Landroid/database/Cursor;->moveToFirst()Z

    .line 43
    .line 44
    .line 45
    move-result v7

    .line 46
    if-eqz v7, :cond_c

    .line 47
    .line 48
    :cond_0
    iget-boolean v7, v0, Lnqt;->n:Z

    .line 49
    .line 50
    if-nez v7, :cond_1

    .line 51
    .line 52
    invoke-virtual {v0, v4}, Lnqt;->j(Landroid/database/Cursor;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-nez v0, :cond_1

    .line 57
    .line 58
    sget-object v0, Lnqt;->d:Lxhg;

    .line 59
    .line 60
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Lxhd;

    .line 65
    .line 66
    const/16 v1, 0x180

    .line 67
    .line 68
    invoke-interface {v0, v3, v2, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    check-cast v0, Lxhd;

    .line 73
    .line 74
    const-string v1, "importRecords() : Canceled"

    .line 75
    .line 76
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    new-instance v0, Lnqs;

    .line 80
    .line 81
    invoke-direct {v0, v13, v13}, Lnqs;-><init>(II)V

    .line 82
    .line 83
    .line 84
    goto/16 :goto_6

    .line 85
    .line 86
    :cond_1
    invoke-interface {v4}, Landroid/database/Cursor;->getCount()I

    .line 87
    .line 88
    .line 89
    move-result v7
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 90
    if-lez v7, :cond_b

    .line 91
    .line 92
    :try_start_2
    array-length v0, v6

    .line 93
    new-array v6, v0, [Ljava/lang/Object;

    .line 94
    .line 95
    :goto_0
    invoke-interface {v4}, Landroid/database/Cursor;->isAfterLast()Z

    .line 96
    .line 97
    .line 98
    move-result v8

    .line 99
    if-nez v8, :cond_a

    .line 100
    .line 101
    iget-boolean v8, v1, Lnpo;->d:Z

    .line 102
    .line 103
    if-nez v8, :cond_8

    .line 104
    .line 105
    move v8, v13

    .line 106
    :goto_1
    if-ge v8, v0, :cond_6

    .line 107
    .line 108
    invoke-interface {v4, v8}, Landroid/database/Cursor;->getType(I)I

    .line 109
    .line 110
    .line 111
    move-result v9

    .line 112
    if-eq v9, v5, :cond_5

    .line 113
    .line 114
    if-eq v9, v11, :cond_4

    .line 115
    .line 116
    const/4 v14, 0x3

    .line 117
    if-eq v9, v14, :cond_3

    .line 118
    .line 119
    const/4 v14, 0x4

    .line 120
    if-eq v9, v14, :cond_2

    .line 121
    .line 122
    aput-object v12, v6, v8

    .line 123
    .line 124
    goto :goto_2

    .line 125
    :cond_2
    invoke-interface {v4, v8}, Landroid/database/Cursor;->getBlob(I)[B

    .line 126
    .line 127
    .line 128
    move-result-object v9

    .line 129
    aput-object v9, v6, v8

    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_3
    invoke-interface {v4, v8}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object v9

    .line 136
    aput-object v9, v6, v8

    .line 137
    .line 138
    goto :goto_2

    .line 139
    :cond_4
    invoke-interface {v4, v8}, Landroid/database/Cursor;->getFloat(I)F

    .line 140
    .line 141
    .line 142
    move-result v9

    .line 143
    invoke-static {v9}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 144
    .line 145
    .line 146
    move-result-object v9

    .line 147
    aput-object v9, v6, v8

    .line 148
    .line 149
    goto :goto_2

    .line 150
    :cond_5
    invoke-interface {v4, v8}, Landroid/database/Cursor;->getLong(I)J

    .line 151
    .line 152
    .line 153
    move-result-wide v14

    .line 154
    invoke-static {v14, v15}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 155
    .line 156
    .line 157
    move-result-object v9

    .line 158
    aput-object v9, v6, v8

    .line 159
    .line 160
    :goto_2
    add-int/lit8 v8, v8, 0x1

    .line 161
    .line 162
    goto :goto_1

    .line 163
    :cond_6
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 164
    .line 165
    .line 166
    move-result-object v8

    .line 167
    :goto_3
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 168
    .line 169
    .line 170
    move-result v9

    .line 171
    if-eqz v9, :cond_7

    .line 172
    .line 173
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v9

    .line 177
    check-cast v9, Lnqq;

    .line 178
    .line 179
    invoke-interface {v9, v6}, Lnqq;->d([Ljava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    goto :goto_3

    .line 183
    :cond_7
    iget-boolean v8, v1, Lnpo;->d:Z

    .line 184
    .line 185
    if-eqz v8, :cond_9

    .line 186
    .line 187
    :cond_8
    move v0, v13

    .line 188
    goto :goto_4

    .line 189
    :cond_9
    invoke-interface {v4}, Landroid/database/Cursor;->moveToNext()Z
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 190
    .line 191
    .line 192
    goto :goto_0

    .line 193
    :cond_a
    move v0, v5

    .line 194
    :goto_4
    xor-int/2addr v0, v5

    .line 195
    goto :goto_5

    .line 196
    :catch_0
    move-exception v0

    .line 197
    move-object v12, v4

    .line 198
    goto :goto_8

    .line 199
    :cond_b
    move v0, v13

    .line 200
    :goto_5
    invoke-interface {v4}, Landroid/database/Cursor;->close()V

    .line 201
    .line 202
    .line 203
    goto :goto_9

    .line 204
    :cond_c
    :try_start_3
    sget-object v0, Lnqt;->d:Lxhg;

    .line 205
    .line 206
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    check-cast v0, Lxhd;

    .line 211
    .line 212
    const/16 v1, 0x17b

    .line 213
    .line 214
    invoke-interface {v0, v3, v2, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    check-cast v0, Lxhd;

    .line 219
    .line 220
    const-string v1, "importRecords() : Failed to open cursor"

    .line 221
    .line 222
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    new-instance v0, Lnqs;

    .line 226
    .line 227
    invoke-direct {v0, v5, v13}, Lnqs;-><init>(II)V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 228
    .line 229
    .line 230
    if-eqz v4, :cond_f

    .line 231
    .line 232
    :goto_6
    invoke-interface {v4}, Landroid/database/Cursor;->close()V

    .line 233
    .line 234
    .line 235
    goto :goto_a

    .line 236
    :catchall_0
    move-exception v0

    .line 237
    move-object v12, v4

    .line 238
    goto :goto_b

    .line 239
    :catch_1
    move-exception v0

    .line 240
    move-object v12, v4

    .line 241
    goto :goto_7

    .line 242
    :catch_2
    move-exception v0

    .line 243
    :goto_7
    move v7, v13

    .line 244
    :goto_8
    :try_start_4
    sget-object v1, Lnqt;->d:Lxhg;

    .line 245
    .line 246
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 247
    .line 248
    .line 249
    move-result-object v1

    .line 250
    check-cast v1, Lxhd;

    .line 251
    .line 252
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 253
    .line 254
    .line 255
    move-result-object v0

    .line 256
    check-cast v0, Lxhd;

    .line 257
    .line 258
    const/16 v1, 0x18c

    .line 259
    .line 260
    invoke-interface {v0, v3, v2, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 261
    .line 262
    .line 263
    move-result-object v0

    .line 264
    check-cast v0, Lxhd;

    .line 265
    .line 266
    const-string v1, "importRecords() : Failed to import"

    .line 267
    .line 268
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 269
    .line 270
    .line 271
    if-eqz v12, :cond_d

    .line 272
    .line 273
    invoke-interface {v12}, Landroid/database/Cursor;->close()V

    .line 274
    .line 275
    .line 276
    :cond_d
    move v0, v13

    .line 277
    :goto_9
    sget-object v1, Lnqt;->d:Lxhg;

    .line 278
    .line 279
    if-nez v0, :cond_e

    .line 280
    .line 281
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 282
    .line 283
    .line 284
    move-result-object v0

    .line 285
    check-cast v0, Lxhd;

    .line 286
    .line 287
    const/16 v1, 0x193

    .line 288
    .line 289
    invoke-interface {v0, v3, v2, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    check-cast v0, Lxhd;

    .line 294
    .line 295
    const-string v1, "importRecords() : Success : Count = %d"

    .line 296
    .line 297
    invoke-interface {v0, v1, v7}, Lxhd;->u(Ljava/lang/String;I)V

    .line 298
    .line 299
    .line 300
    new-instance v0, Lnqs;

    .line 301
    .line 302
    invoke-direct {v0, v11, v7}, Lnqs;-><init>(II)V

    .line 303
    .line 304
    .line 305
    goto :goto_a

    .line 306
    :cond_e
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 307
    .line 308
    .line 309
    move-result-object v0

    .line 310
    check-cast v0, Lxhd;

    .line 311
    .line 312
    const/16 v1, 0x196

    .line 313
    .line 314
    invoke-interface {v0, v3, v2, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    check-cast v0, Lxhd;

    .line 319
    .line 320
    const-string v1, "importRecords() : Canceled : Count = %d"

    .line 321
    .line 322
    invoke-interface {v0, v1, v7}, Lxhd;->u(Ljava/lang/String;I)V

    .line 323
    .line 324
    .line 325
    new-instance v0, Lnqs;

    .line 326
    .line 327
    invoke-direct {v0, v13, v7}, Lnqs;-><init>(II)V

    .line 328
    .line 329
    .line 330
    :cond_f
    :goto_a
    return-object v0

    .line 331
    :catchall_1
    move-exception v0

    .line 332
    :goto_b
    if-eqz v12, :cond_10

    .line 333
    .line 334
    invoke-interface {v12}, Landroid/database/Cursor;->close()V

    .line 335
    .line 336
    .line 337
    :cond_10
    throw v0
.end method

.method public final m()V
    .locals 4

    .line 1
    iget-object v0, p0, Lnqt;->g:Lqte;

    .line 2
    .line 3
    iget-object v1, v0, Lqte;->c:Lqzm;

    .line 4
    .line 5
    invoke-virtual {p0}, Lnqt;->c()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    invoke-virtual {v1, v2}, Lqzm;->n(I)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iget-object v3, v0, Lqte;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 14
    .line 15
    invoke-virtual {v3, v1}, Lj$/util/concurrent/ConcurrentHashMap;->containsKey(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-virtual {v0, v2}, Lqte;->p(I)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    iput-boolean v1, p0, Lnqt;->m:Z

    .line 26
    .line 27
    invoke-virtual {v0, v2, p0}, Lqte;->i(ILqta;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object v0, p0, Lnqt;->f:Lqzm;

    .line 32
    .line 33
    const/4 v1, 0x0

    .line 34
    invoke-virtual {v0, v2, v1}, Lcgm;->x(IZ)Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    iput-boolean v1, p0, Lnqt;->m:Z

    .line 39
    .line 40
    iget-object v1, p0, Lnqt;->p:Lqzl;

    .line 41
    .line 42
    invoke-virtual {v0, v1, v2}, Lqzm;->Z(Lqzl;I)V

    .line 43
    .line 44
    .line 45
    :goto_0
    invoke-virtual {p0}, Lnqt;->s()V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method protected final declared-synchronized n()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x1

    .line 3
    :try_start_0
    iput-boolean v0, p0, Lnqt;->k:Z

    .line 4
    .line 5
    iget v1, p0, Lnqt;->l:I

    .line 6
    .line 7
    add-int/2addr v1, v0

    .line 8
    iput v1, p0, Lnqt;->l:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    return-void

    .line 12
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    throw v0

    .line 14
    :catchall_0
    move-exception v0

    .line 15
    goto :goto_0
.end method

.method public declared-synchronized o()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lnqt;->d:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lxhd;

    .line 9
    .line 10
    const-string v1, "com/google/android/libraries/inputmethod/contentdata/AbstractContentDataManager"

    .line 11
    .line 12
    const-string v2, "onImportAborted"

    .line 13
    .line 14
    const-string v3, "AbstractContentDataManager.java"

    .line 15
    .line 16
    const/16 v4, 0x1d0

    .line 17
    .line 18
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const-string v1, "onImportAborted()"

    .line 25
    .line 26
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    .line 28
    .line 29
    monitor-exit p0

    .line 30
    return-void

    .line 31
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 32
    throw v0

    .line 33
    :catchall_0
    move-exception v0

    .line 34
    goto :goto_0
.end method

.method public final declared-synchronized p(Lnqq;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    :try_start_0
    iget-object v0, p0, Lnqt;->i:Ljava/util/List;

    .line 5
    .line 6
    invoke-interface {v0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    iput-boolean v1, p0, Lnqt;->n:Z

    .line 14
    .line 15
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lnqt;->j:Ljava/util/Set;

    .line 19
    .line 20
    invoke-interface {v0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Lnqt;->g()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
    monitor-exit p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    :try_start_1
    invoke-virtual {p0}, Lnqt;->w()Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_1

    .line 33
    .line 34
    invoke-virtual {p0}, Lnqt;->n()V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lnqt;->g()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 38
    .line 39
    .line 40
    monitor-exit p0

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    monitor-exit p0

    .line 43
    :goto_0
    return-void

    .line 44
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 45
    throw p1

    .line 46
    :catchall_0
    move-exception p1

    .line 47
    goto :goto_1
.end method

.method public final q()V
    .locals 5

    .line 1
    sget-object v0, Lnqt;->d:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x11d

    .line 10
    .line 11
    const-string v2, "AbstractContentDataManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/contentdata/AbstractContentDataManager"

    .line 14
    .line 15
    const-string v4, "startImportContentTask"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "startImportContentTask()"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lnqi;->b:Lnqi;

    .line 29
    .line 30
    iget-object p0, p0, Lnqt;->r:Ljava/lang/Runnable;

    .line 31
    .line 32
    invoke-interface {v0, p0}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public final declared-synchronized r(Lnqq;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lnqt;->i:Ljava/util/List;

    .line 3
    .line 4
    invoke-interface {v0, p1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lnqt;->j:Ljava/util/Set;

    .line 8
    .line 9
    invoke-interface {v0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    .line 11
    .line 12
    monitor-exit p0

    .line 13
    return-void

    .line 14
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    throw p1

    .line 16
    :catchall_0
    move-exception p1

    .line 17
    goto :goto_0
.end method

.method protected final s()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lnqt;->m:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lnqt;->q:Z

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lnqt;->e:Landroid/app/Application;

    .line 10
    .line 11
    iget-object v1, p0, Lnqt;->a:Landroid/net/Uri;

    .line 12
    .line 13
    iget-boolean v2, p0, Lnqt;->b:Z

    .line 14
    .line 15
    iget-object v3, p0, Lnqt;->c:Landroid/database/ContentObserver;

    .line 16
    .line 17
    invoke-static {v0, v1, v2, v3}, Lslw;->A(Landroid/content/Context;Landroid/net/Uri;ZLandroid/database/ContentObserver;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    const/4 v0, 0x1

    .line 24
    iput-boolean v0, p0, Lnqt;->q:Z

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object v0, p0, Lnqt;->e:Landroid/app/Application;

    .line 28
    .line 29
    iget-object v1, p0, Lnqt;->c:Landroid/database/ContentObserver;

    .line 30
    .line 31
    invoke-static {v0, v1}, Lslw;->B(Landroid/content/Context;Landroid/database/ContentObserver;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    iput-boolean v0, p0, Lnqt;->q:Z

    .line 39
    .line 40
    :cond_1
    :goto_0
    return-void
.end method

.method public final t(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lnqt;->m:Z

    .line 2
    .line 3
    if-eq p1, v0, :cond_1

    .line 4
    .line 5
    iput-boolean p1, p0, Lnqt;->m:Z

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lnqt;->n()V

    .line 10
    .line 11
    .line 12
    :cond_0
    invoke-virtual {p0}, Lnqt;->s()V

    .line 13
    .line 14
    .line 15
    iget-boolean p1, p0, Lnqt;->m:Z

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lnqt;->i(Z)V

    .line 18
    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method protected u()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected final declared-synchronized v()Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lnqt;->k:Z

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lnqt;->j:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 9
    .line 10
    .line 11
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    monitor-exit p0

    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    monitor-exit p0

    .line 18
    const/4 p0, 0x1

    .line 19
    :goto_0
    return p0

    .line 20
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    throw v0

    .line 22
    :catchall_0
    move-exception v0

    .line 23
    goto :goto_1
.end method

.method protected declared-synchronized w()Z
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    monitor-exit p0

    .line 3
    const/4 p0, 0x0

    .line 4
    return p0
.end method
