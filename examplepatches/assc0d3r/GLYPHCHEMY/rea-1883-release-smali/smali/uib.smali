.class public final synthetic Luib;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lnlz;Lmsa;Lmsa;ZI)V
    .locals 0

    .line 1
    iput p5, p0, Luib;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luib;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Luib;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Luib;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-boolean p4, p0, Luib;->a:Z

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Luin;Ljava/util/List;Ljava/lang/String;ZI)V
    .locals 0

    .line 15
    iput p5, p0, Luib;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luib;->b:Ljava/lang/Object;

    iput-object p2, p0, Luib;->c:Ljava/lang/Object;

    iput-object p3, p0, Luib;->d:Ljava/lang/Object;

    iput-boolean p4, p0, Luib;->a:Z

    return-void
.end method

.method public synthetic constructor <init>(Lupv;ZLukl;Ljava/lang/Object;I)V
    .locals 0

    .line 16
    iput p5, p0, Luib;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luib;->d:Ljava/lang/Object;

    iput-boolean p2, p0, Luib;->a:Z

    iput-object p3, p0, Luib;->b:Ljava/lang/Object;

    iput-object p4, p0, Luib;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Luib;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    if-eq v0, v3, :cond_1

    .line 9
    .line 10
    iget-boolean v0, p0, Luib;->a:Z

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Luib;->c:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v1, p0, Luib;->b:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object p0, p0, Luib;->d:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lupv;

    .line 21
    .line 22
    check-cast v1, Lukl;

    .line 23
    .line 24
    invoke-virtual {p0, v1, v0}, Lupv;->a(Lukl;Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    sget-object v1, Lybx;->a:Lycb;

    .line 28
    .line 29
    return-object v1

    .line 30
    :cond_1
    iget-object v0, p0, Luib;->c:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v0, Lnlz;

    .line 33
    .line 34
    iget-object v4, v0, Lnlz;->r:Lsqe;

    .line 35
    .line 36
    invoke-virtual {v4}, Lsqe;->m()Landroid/view/View;

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    if-eqz v5, :cond_2

    .line 41
    .line 42
    iget-boolean v2, p0, Luib;->a:Z

    .line 43
    .line 44
    iget-object v3, p0, Luib;->d:Ljava/lang/Object;

    .line 45
    .line 46
    iget-object p0, p0, Luib;->b:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast p0, Lmsa;

    .line 49
    .line 50
    check-cast v3, Lmsa;

    .line 51
    .line 52
    invoke-virtual {v0, v5, p0, v3, v2}, Lnlz;->i(Landroid/view/View;Lmsa;Lmsa;Z)V

    .line 53
    .line 54
    .line 55
    return-object v1

    .line 56
    :cond_2
    sget-object p0, Lnlz;->a:Lxhg;

    .line 57
    .line 58
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    check-cast p0, Lxhd;

    .line 63
    .line 64
    const/16 v5, 0x26a

    .line 65
    .line 66
    const-string v6, "WidgetViewShowingController.java"

    .line 67
    .line 68
    const-string v7, "com/google/android/libraries/inputmethod/companionwidget/WidgetViewShowingController"

    .line 69
    .line 70
    const-string v8, "showWidgetKeyboard"

    .line 71
    .line 72
    invoke-interface {p0, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lxhd;

    .line 77
    .line 78
    const-string v5, "The anchor view is still null after request show self"

    .line 79
    .line 80
    invoke-interface {p0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    iput-boolean v2, v0, Lnlz;->m:Z

    .line 84
    .line 85
    invoke-virtual {v4, v3}, Lsqe;->q(Z)V

    .line 86
    .line 87
    .line 88
    return-object v1

    .line 89
    :cond_3
    iget-object v0, p0, Luib;->b:Ljava/lang/Object;

    .line 90
    .line 91
    iget-object v4, p0, Luib;->c:Ljava/lang/Object;

    .line 92
    .line 93
    iget-object v5, p0, Luib;->d:Ljava/lang/Object;

    .line 94
    .line 95
    iget-boolean p0, p0, Luib;->a:Z

    .line 96
    .line 97
    :try_start_0
    const-string v6, "Cancellation request for pack \'%s\' failed"

    .line 98
    .line 99
    new-array v7, v3, [Ljava/lang/Object;

    .line 100
    .line 101
    aput-object v5, v7, v2

    .line 102
    .line 103
    invoke-static {v4, v6, v7}, Luje;->b(Ljava/util/Collection;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 107
    .line 108
    .line 109
    move-result-object v4

    .line 110
    move v6, v2

    .line 111
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 112
    .line 113
    .line 114
    move-result v7

    .line 115
    if-eqz v7, :cond_4

    .line 116
    .line 117
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v7

    .line 121
    check-cast v7, Lycb;

    .line 122
    .line 123
    invoke-static {v7}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v7

    .line 127
    check-cast v7, Ljava/lang/Boolean;

    .line 128
    .line 129
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 130
    .line 131
    .line 132
    move-result v7

    .line 133
    or-int/2addr v6, v7

    .line 134
    goto :goto_0

    .line 135
    :cond_4
    if-eqz v6, :cond_5

    .line 136
    .line 137
    move-object v4, v0

    .line 138
    check-cast v4, Luin;

    .line 139
    .line 140
    iget-object v4, v4, Luin;->o:Lucg;

    .line 141
    .line 142
    new-instance v6, Luia;

    .line 143
    .line 144
    move-object v7, v5

    .line 145
    check-cast v7, Ljava/lang/String;

    .line 146
    .line 147
    invoke-direct {v6, v7}, Luia;-><init>(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v4, v6}, Lucg;->r(Luen;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 151
    .line 152
    .line 153
    :cond_5
    if-eqz p0, :cond_8

    .line 154
    .line 155
    :try_start_1
    move-object p0, v5

    .line 156
    check-cast p0, Ljava/lang/String;

    .line 157
    .line 158
    move-object v4, v0

    .line 159
    check-cast v4, Luin;

    .line 160
    .line 161
    invoke-virtual {v4, p0}, Luin;->h(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    move-object p0, v0

    .line 165
    check-cast p0, Luin;

    .line 166
    .line 167
    iget-object p0, p0, Luin;->l:Lugt;

    .line 168
    .line 169
    sget-object v4, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 170
    .line 171
    move-object v6, v5

    .line 172
    check-cast v6, Ljava/lang/String;

    .line 173
    .line 174
    invoke-virtual {p0, v6, v4, v2}, Lugt;->b(Ljava/lang/String;Ljava/util/Set;I)V

    .line 175
    .line 176
    .line 177
    move-object v2, v0

    .line 178
    check-cast v2, Luin;

    .line 179
    .line 180
    iget-object v2, v2, Luin;->i:Lume;

    .line 181
    .line 182
    move-object v4, v5

    .line 183
    check-cast v4, Ljava/lang/String;

    .line 184
    .line 185
    invoke-interface {v2, v4}, Lume;->c(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    iget-object p0, p0, Lugt;->a:Luhk;

    .line 189
    .line 190
    move-object v2, v5

    .line 191
    check-cast v2, Ljava/lang/String;

    .line 192
    .line 193
    invoke-virtual {p0, v2}, Luhk;->b(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    move-object p0, v0

    .line 197
    check-cast p0, Luin;

    .line 198
    .line 199
    iget-object p0, p0, Luin;->f:Lunb;

    .line 200
    .line 201
    sget-object v2, Lupn;->e:Lupn;

    .line 202
    .line 203
    sget-object v4, Lujt;->a:Lxin;

    .line 204
    .line 205
    move-object v4, v5

    .line 206
    check-cast v4, Ljava/lang/String;

    .line 207
    .line 208
    invoke-virtual {p0, v4}, Lunb;->h(Ljava/lang/String;)Ljava/io/File;

    .line 209
    .line 210
    .line 211
    move-result-object v4

    .line 212
    invoke-virtual {v4}, Ljava/io/File;->exists()Z

    .line 213
    .line 214
    .line 215
    move-result v6

    .line 216
    if-eqz v6, :cond_7

    .line 217
    .line 218
    iget-object v6, p0, Lunb;->g:Lujl;

    .line 219
    .line 220
    invoke-static {v4, v1}, Lujl;->d(Ljava/io/File;Ljava/io/FilenameFilter;)Ljava/util/List;

    .line 221
    .line 222
    .line 223
    move-result-object v6

    .line 224
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 225
    .line 226
    .line 227
    move-result-object v6

    .line 228
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 229
    .line 230
    .line 231
    move-result v7

    .line 232
    if-eqz v7, :cond_6

    .line 233
    .line 234
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v7

    .line 238
    check-cast v7, Ljava/io/File;

    .line 239
    .line 240
    invoke-virtual {v7}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v7

    .line 244
    sget v8, Lukd;->c:I

    .line 245
    .line 246
    new-instance v8, Luix;

    .line 247
    .line 248
    move-object v9, v5

    .line 249
    check-cast v9, Ljava/lang/String;

    .line 250
    .line 251
    invoke-direct {v8, v9, v7}, Luix;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 252
    .line 253
    .line 254
    invoke-virtual {p0, v8, v2, v3}, Lunb;->r(Lukd;Lupn;Z)Z

    .line 255
    .line 256
    .line 257
    goto :goto_1

    .line 258
    :cond_6
    iget-object v6, p0, Lunb;->e:Lumc;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 259
    .line 260
    :try_start_2
    move-object v7, v6

    .line 261
    check-cast v7, Lumr;

    .line 262
    .line 263
    iget-object v7, v7, Lumr;->b:Luly;

    .line 264
    .line 265
    invoke-interface {v7}, Luly;->getWritableDatabase()Landroid/database/sqlite/SQLiteDatabase;

    .line 266
    .line 267
    .line 268
    move-result-object v7

    .line 269
    const-string v8, "file_metadata"

    .line 270
    .line 271
    const-string v9, "namespace=?"

    .line 272
    .line 273
    move-object v10, v5

    .line 274
    check-cast v10, Ljava/lang/String;

    .line 275
    .line 276
    filled-new-array {v10}, [Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object v10

    .line 280
    invoke-virtual {v7, v8, v9, v10}, Landroid/database/sqlite/SQLiteDatabase;->delete(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I
    :try_end_2
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 281
    .line 282
    .line 283
    :try_start_3
    iget-object p0, p0, Lunb;->g:Lujl;

    .line 284
    .line 285
    move-object v6, v5

    .line 286
    check-cast v6, Ljava/lang/String;

    .line 287
    .line 288
    invoke-virtual {p0, v6, v4, v2}, Lujl;->b(Ljava/lang/String;Ljava/io/File;Lupn;)Z

    .line 289
    .line 290
    .line 291
    :cond_7
    move-object p0, v0

    .line 292
    check-cast p0, Luin;

    .line 293
    .line 294
    iget-object p0, p0, Luin;->o:Lucg;

    .line 295
    .line 296
    new-instance v2, Lugs;

    .line 297
    .line 298
    const/4 v4, 0x5

    .line 299
    invoke-direct {v2, v5, v4}, Lugs;-><init>(Ljava/lang/Object;I)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {p0, v2}, Lucg;->r(Luen;)V

    .line 303
    .line 304
    .line 305
    goto :goto_2

    .line 306
    :catch_0
    move-exception p0

    .line 307
    check-cast v6, Lumr;

    .line 308
    .line 309
    iget-object v1, v6, Lumr;->b:Luly;

    .line 310
    .line 311
    new-instance v2, Ljava/io/IOException;

    .line 312
    .line 313
    const-string v4, "SqliteFileMetadataTable#removeNamespace, SQL delete failed, namespace: "

    .line 314
    .line 315
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 316
    .line 317
    .line 318
    move-result-object v6

    .line 319
    invoke-virtual {v4, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 320
    .line 321
    .line 322
    move-result-object v4

    .line 323
    invoke-direct {v2, v4, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 324
    .line 325
    .line 326
    invoke-interface {v1, v2}, Luly;->a(Ljava/io/IOException;)V

    .line 327
    .line 328
    .line 329
    throw v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 330
    :catchall_0
    move-exception p0

    .line 331
    move v1, v3

    .line 332
    goto :goto_3

    .line 333
    :cond_8
    :goto_2
    return-object v1

    .line 334
    :catchall_1
    move-exception v1

    .line 335
    move-object v11, v1

    .line 336
    move v1, p0

    .line 337
    move-object p0, v11

    .line 338
    :goto_3
    check-cast v0, Luin;

    .line 339
    .line 340
    iget-object v0, v0, Luin;->o:Lucg;

    .line 341
    .line 342
    new-instance v2, Lugu;

    .line 343
    .line 344
    const/4 v4, 0x3

    .line 345
    invoke-direct {v2, v5, p0, v4}, Lugu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 346
    .line 347
    .line 348
    invoke-virtual {v0, v2}, Lucg;->r(Luen;)V

    .line 349
    .line 350
    .line 351
    if-eqz v1, :cond_9

    .line 352
    .line 353
    new-instance v1, Luqq;

    .line 354
    .line 355
    invoke-direct {v1, v5, p0, v3}, Luqq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 356
    .line 357
    .line 358
    invoke-virtual {v0, v1}, Lucg;->r(Luen;)V

    .line 359
    .line 360
    .line 361
    :cond_9
    throw p0
.end method
