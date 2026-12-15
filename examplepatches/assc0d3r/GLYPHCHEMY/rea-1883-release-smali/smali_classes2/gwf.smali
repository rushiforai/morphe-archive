.class public final Lgwf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final b:Lxhg;

.field private static final e:Lgqi;


# instance fields
.field public final a:Landroid/content/Context;

.field private final c:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

.field private final d:Lmbk;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lgqi;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lgwf;->e:Lgqi;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileBackupRestorer"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lgwf;->b:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;Lmbk;)V
    .locals 1

    .line 1
    const-string v0, "imageFileDatabase"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lgwf;->a:Landroid/content/Context;

    .line 10
    .line 11
    iput-object p2, p0, Lgwf;->c:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 12
    .line 13
    iput-object p3, p0, Lgwf;->d:Lmbk;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Lj$/nio/file/Path;Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    const-string v0, "Zip does not exist to restore: "

    .line 2
    .line 3
    instance-of v1, p2, Lgwd;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    move-object v1, p2

    .line 8
    check-cast v1, Lgwd;

    .line 9
    .line 10
    iget v2, v1, Lgwd;->c:I

    .line 11
    .line 12
    const/high16 v3, -0x80000000

    .line 13
    .line 14
    and-int v4, v2, v3

    .line 15
    .line 16
    if-eqz v4, :cond_0

    .line 17
    .line 18
    sub-int/2addr v2, v3

    .line 19
    iput v2, v1, Lgwd;->c:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v1, Lgwd;

    .line 23
    .line 24
    invoke-direct {v1, p0, p2}, Lgwd;-><init>(Lgwf;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    iget-object p2, v1, Lgwd;->a:Ljava/lang/Object;

    .line 28
    .line 29
    sget-object v2, Lacwf;->a:Lacwf;

    .line 30
    .line 31
    iget v3, v1, Lgwd;->c:I

    .line 32
    .line 33
    const/4 v4, 0x2

    .line 34
    const/4 v5, 0x1

    .line 35
    const-string v6, "unexpected interruption"

    .line 36
    .line 37
    const/4 v7, 0x0

    .line 38
    if-eqz v3, :cond_3

    .line 39
    .line 40
    if-eq v3, v5, :cond_2

    .line 41
    .line 42
    if-ne v3, v4, :cond_1

    .line 43
    .line 44
    iget-object p0, v1, Lgwd;->e:Lgwa;

    .line 45
    .line 46
    iget-object p1, v1, Lgwd;->d:Lgvt;

    .line 47
    .line 48
    iget-object v0, v1, Lgwd;->f:Lxnu;

    .line 49
    .line 50
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Lgvu; {:try_start_0 .. :try_end_0} :catch_c
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_b
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_a
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 51
    .line 52
    .line 53
    goto :goto_2

    .line 54
    :catch_0
    move-exception p0

    .line 55
    goto/16 :goto_4

    .line 56
    .line 57
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 58
    .line 59
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 60
    .line 61
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw p0

    .line 65
    :cond_2
    iget-object p1, v1, Lgwd;->d:Lgvt;

    .line 66
    .line 67
    iget-object v0, v1, Lgwd;->f:Lxnu;

    .line 68
    .line 69
    :try_start_1
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Lgvu; {:try_start_1 .. :try_end_1} :catch_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 70
    .line 71
    .line 72
    goto :goto_1

    .line 73
    :catch_1
    move-exception p0

    .line 74
    goto/16 :goto_6

    .line 75
    .line 76
    :catch_2
    move-exception p0

    .line 77
    goto/16 :goto_7

    .line 78
    .line 79
    :catch_3
    move-exception p0

    .line 80
    goto/16 :goto_8

    .line 81
    .line 82
    :catch_4
    move-exception p0

    .line 83
    goto/16 :goto_9

    .line 84
    .line 85
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    new-instance p2, Lxnu;

    .line 89
    .line 90
    invoke-direct {p2}, Lxnu;-><init>()V

    .line 91
    .line 92
    .line 93
    :try_start_2
    const-string v3, "restore cannot run on UI thread"

    .line 94
    .line 95
    invoke-static {v3}, Lpjh;->aB(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    new-array v3, v7, [Lj$/nio/file/LinkOption;

    .line 99
    .line 100
    invoke-static {v3, v7}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    check-cast v3, [Lj$/nio/file/LinkOption;

    .line 105
    .line 106
    invoke-static {p1, v3}, Lj$/nio/file/Files;->exists(Lj$/nio/file/Path;[Lj$/nio/file/LinkOption;)Z

    .line 107
    .line 108
    .line 109
    move-result v3

    .line 110
    if-eqz v3, :cond_6

    .line 111
    .line 112
    sget-object v0, Lgvv;->a:Lomh;

    .line 113
    .line 114
    sget-object v0, Lgvt;->d:Lgvt;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 115
    .line 116
    :try_start_3
    iput-object p2, v1, Lgwd;->f:Lxnu;

    .line 117
    .line 118
    iput-object v0, v1, Lgwd;->d:Lgvt;

    .line 119
    .line 120
    iput v5, v1, Lgwd;->c:I

    .line 121
    .line 122
    invoke-virtual {p0, p2, p1, v1}, Lgwf;->b(Lxnu;Lj$/nio/file/Path;Lacvx;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object p1
    :try_end_3
    .catch Lgvu; {:try_start_3 .. :try_end_3} :catch_10
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_f
    .catch Ljava/lang/InterruptedException; {:try_start_3 .. :try_end_3} :catch_e
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_d
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 126
    if-eq p1, v2, :cond_5

    .line 127
    .line 128
    move-object v0, p2

    .line 129
    move-object p2, p1

    .line 130
    :goto_1
    :try_start_4
    move-object p1, p2

    .line 131
    check-cast p1, Lgwa;

    .line 132
    .line 133
    sget-object p2, Lgvv;->a:Lomh;

    .line 134
    .line 135
    sget-object p2, Lgvt;->i:Lgvt;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 136
    .line 137
    :try_start_5
    iget-object p0, p0, Lgwf;->c:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 138
    .line 139
    iget-object v3, p1, Lgwa;->b:Lgwo;

    .line 140
    .line 141
    iput-object v0, v1, Lgwd;->f:Lxnu;

    .line 142
    .line 143
    iput-object p2, v1, Lgwd;->d:Lgvt;

    .line 144
    .line 145
    iput-object p1, v1, Lgwd;->e:Lgwa;

    .line 146
    .line 147
    iput v4, v1, Lgwd;->c:I

    .line 148
    .line 149
    invoke-virtual {p0, v3, v1}, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;->C(Lgwo;Lacvx;)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object p0
    :try_end_5
    .catch Lgvu; {:try_start_5 .. :try_end_5} :catch_c
    .catch Ljava/util/concurrent/CancellationException; {:try_start_5 .. :try_end_5} :catch_b
    .catch Ljava/lang/InterruptedException; {:try_start_5 .. :try_end_5} :catch_a
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_9
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 153
    if-eq p0, v2, :cond_5

    .line 154
    .line 155
    move-object p0, p1

    .line 156
    :goto_2
    :try_start_6
    sget-object p1, Lgvv;->a:Lomh;

    .line 157
    .line 158
    sget-object p1, Lgvt;->h:Lgvt;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 159
    .line 160
    :try_start_7
    iget-object p0, p0, Lgwa;->a:Lgwc;

    .line 161
    .line 162
    iget-object p0, p0, Lgwc;->b:Ljava/util/List;

    .line 163
    .line 164
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 169
    .line 170
    .line 171
    move-result p2

    .line 172
    if-eqz p2, :cond_4

    .line 173
    .line 174
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object p2

    .line 178
    check-cast p2, Lgwb;

    .line 179
    .line 180
    iget-object v1, p2, Lgwb;->a:Lj$/nio/file/Path;

    .line 181
    .line 182
    iget-object p2, p2, Lgwb;->b:Lj$/nio/file/Path;

    .line 183
    .line 184
    new-array v2, v7, [Lj$/nio/file/attribute/FileAttribute;

    .line 185
    .line 186
    invoke-static {p2, v2}, Lacxe;->d(Lj$/nio/file/Path;[Lj$/nio/file/attribute/FileAttribute;)V

    .line 187
    .line 188
    .line 189
    new-array v2, v7, [Lj$/nio/file/CopyOption;

    .line 190
    .line 191
    invoke-static {v2, v7}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v2

    .line 195
    check-cast v2, [Lj$/nio/file/CopyOption;

    .line 196
    .line 197
    invoke-static {v1, p2, v2}, Lj$/nio/file/Files;->move(Lj$/nio/file/Path;Lj$/nio/file/Path;[Lj$/nio/file/CopyOption;)Lj$/nio/file/Path;

    .line 198
    .line 199
    .line 200
    move-result-object p2

    .line 201
    const-string v1, "move(...)"

    .line 202
    .line 203
    invoke-static {p2, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V
    :try_end_7
    .catch Lgvu; {:try_start_7 .. :try_end_7} :catch_8
    .catch Ljava/util/concurrent/CancellationException; {:try_start_7 .. :try_end_7} :catch_7
    .catch Ljava/lang/InterruptedException; {:try_start_7 .. :try_end_7} :catch_6
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_5
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 204
    .line 205
    .line 206
    goto :goto_3

    .line 207
    :cond_4
    const/4 p0, 0x0

    .line 208
    invoke-static {v0, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 209
    .line 210
    .line 211
    sget-object v2, Lactx;->a:Lactx;

    .line 212
    .line 213
    goto :goto_5

    .line 214
    :catch_5
    move-exception p0

    .line 215
    :try_start_8
    new-instance p2, Lgvu;

    .line 216
    .line 217
    invoke-direct {p2, p1, p0}, Lgvu;-><init>(Lgvt;Ljava/lang/Throwable;)V

    .line 218
    .line 219
    .line 220
    throw p2

    .line 221
    :catch_6
    move-exception p0

    .line 222
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 223
    .line 224
    .line 225
    move-result-object p1

    .line 226
    invoke-virtual {p1}, Ljava/lang/Thread;->interrupt()V

    .line 227
    .line 228
    .line 229
    invoke-static {v6, p0}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 230
    .line 231
    .line 232
    move-result-object p0

    .line 233
    throw p0

    .line 234
    :catch_7
    move-exception p0

    .line 235
    throw p0

    .line 236
    :catch_8
    move-exception p0

    .line 237
    throw p0

    .line 238
    :catch_9
    move-exception p0

    .line 239
    move-object p1, p2

    .line 240
    :goto_4
    new-instance p2, Lgvu;

    .line 241
    .line 242
    invoke-direct {p2, p1, p0}, Lgvu;-><init>(Lgvt;Ljava/lang/Throwable;)V

    .line 243
    .line 244
    .line 245
    throw p2

    .line 246
    :catch_a
    move-exception p0

    .line 247
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 248
    .line 249
    .line 250
    move-result-object p1

    .line 251
    invoke-virtual {p1}, Ljava/lang/Thread;->interrupt()V

    .line 252
    .line 253
    .line 254
    invoke-static {v6, p0}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 255
    .line 256
    .line 257
    move-result-object p0

    .line 258
    throw p0

    .line 259
    :catch_b
    move-exception p0

    .line 260
    throw p0

    .line 261
    :catch_c
    move-exception p0

    .line 262
    throw p0

    .line 263
    :cond_5
    :goto_5
    return-object v2

    .line 264
    :catch_d
    move-exception p0

    .line 265
    move-object p1, v0

    .line 266
    move-object v0, p2

    .line 267
    :goto_6
    new-instance p2, Lgvu;

    .line 268
    .line 269
    invoke-direct {p2, p1, p0}, Lgvu;-><init>(Lgvt;Ljava/lang/Throwable;)V

    .line 270
    .line 271
    .line 272
    throw p2

    .line 273
    :catch_e
    move-exception p0

    .line 274
    move-object v0, p2

    .line 275
    :goto_7
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 276
    .line 277
    .line 278
    move-result-object p1

    .line 279
    invoke-virtual {p1}, Ljava/lang/Thread;->interrupt()V

    .line 280
    .line 281
    .line 282
    invoke-static {v6, p0}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    throw p0

    .line 287
    :catch_f
    move-exception p0

    .line 288
    move-object v0, p2

    .line 289
    :goto_8
    throw p0

    .line 290
    :catch_10
    move-exception p0

    .line 291
    move-object v0, p2

    .line 292
    :goto_9
    throw p0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 293
    :catchall_0
    move-exception p0

    .line 294
    goto :goto_a

    .line 295
    :cond_6
    :try_start_9
    new-instance p0, Lgvu;

    .line 296
    .line 297
    sget-object v1, Lgvt;->c:Lgvt;

    .line 298
    .line 299
    new-instance v2, Ljava/io/FileNotFoundException;

    .line 300
    .line 301
    new-instance v3, Ljava/lang/StringBuilder;

    .line 302
    .line 303
    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 307
    .line 308
    .line 309
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 310
    .line 311
    .line 312
    move-result-object p1

    .line 313
    invoke-direct {v2, p1}, Ljava/io/FileNotFoundException;-><init>(Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    invoke-direct {p0, v1, v2}, Lgvu;-><init>(Lgvt;Ljava/lang/Throwable;)V

    .line 317
    .line 318
    .line 319
    throw p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 320
    :catchall_1
    move-exception p0

    .line 321
    move-object v0, p2

    .line 322
    :goto_a
    :try_start_a
    throw p0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 323
    :catchall_2
    move-exception p1

    .line 324
    invoke-static {v0, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 325
    .line 326
    .line 327
    throw p1
.end method

.method public final b(Lxnu;Lj$/nio/file/Path;Lacvx;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    instance-of v3, v2, Lgwe;

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    move-object v3, v2

    .line 12
    check-cast v3, Lgwe;

    .line 13
    .line 14
    iget v4, v3, Lgwe;->c:I

    .line 15
    .line 16
    const/high16 v5, -0x80000000

    .line 17
    .line 18
    and-int v6, v4, v5

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    sub-int/2addr v4, v5

    .line 23
    iput v4, v3, Lgwe;->c:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v3, Lgwe;

    .line 27
    .line 28
    invoke-direct {v3, v0, v2}, Lgwe;-><init>(Lgwf;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    iget-object v2, v3, Lgwe;->a:Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v4, Lacwf;->a:Lacwf;

    .line 34
    .line 35
    iget v5, v3, Lgwe;->c:I

    .line 36
    .line 37
    const/4 v6, 0x1

    .line 38
    const-string v7, "unexpected interruption"

    .line 39
    .line 40
    if-eqz v5, :cond_2

    .line 41
    .line 42
    if-ne v5, v6, :cond_1

    .line 43
    .line 44
    iget-object v1, v3, Lgwe;->e:Lgvt;

    .line 45
    .line 46
    iget-object v0, v3, Lgwe;->d:Lgwc;

    .line 47
    .line 48
    :try_start_0
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Lgvu; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 49
    .line 50
    .line 51
    goto/16 :goto_5

    .line 52
    .line 53
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 54
    .line 55
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 56
    .line 57
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    throw v0

    .line 61
    :cond_2
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    iget-object v2, v0, Lgwf;->a:Landroid/content/Context;

    .line 65
    .line 66
    invoke-static {v2}, Lgqi;->n(Landroid/content/Context;)Lj$/nio/file/Path;

    .line 67
    .line 68
    .line 69
    move-result-object v5

    .line 70
    sget-object v8, Lgvv;->a:Lomh;

    .line 71
    .line 72
    sget-object v8, Lgvt;->l:Lgvt;

    .line 73
    .line 74
    :try_start_1
    invoke-static {v2}, Lgqi;->m(Landroid/content/Context;)Lj$/nio/file/Path;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    const/4 v9, 0x0

    .line 79
    new-array v10, v9, [Lj$/nio/file/attribute/FileAttribute;

    .line 80
    .line 81
    invoke-static {v2, v10}, Lacxe;->e(Lj$/nio/file/Path;[Lj$/nio/file/attribute/FileAttribute;)Lj$/nio/file/Path;

    .line 82
    .line 83
    .line 84
    move-result-object v2
    :try_end_1
    .catch Lgvu; {:try_start_1 .. :try_end_1} :catch_b
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_a
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_9
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_8

    .line 85
    new-instance v8, Lgvn;

    .line 86
    .line 87
    const/4 v10, 0x3

    .line 88
    invoke-direct {v8, v2, v10}, Lgvn;-><init>(Ljava/lang/Object;I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v1, v8}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 92
    .line 93
    .line 94
    new-instance v8, Ljava/util/zip/ZipInputStream;

    .line 95
    .line 96
    new-array v10, v9, [Lj$/nio/file/OpenOption;

    .line 97
    .line 98
    invoke-static {v10, v9}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v10

    .line 102
    check-cast v10, [Lj$/nio/file/OpenOption;

    .line 103
    .line 104
    move-object/from16 v11, p2

    .line 105
    .line 106
    invoke-static {v11, v10}, Lj$/nio/file/Files;->newInputStream(Lj$/nio/file/Path;[Lj$/nio/file/OpenOption;)Ljava/io/InputStream;

    .line 107
    .line 108
    .line 109
    move-result-object v10

    .line 110
    const-string v11, "newInputStream(...)"

    .line 111
    .line 112
    invoke-static {v10, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    instance-of v11, v10, Ljava/io/BufferedInputStream;

    .line 116
    .line 117
    const/16 v12, 0x2000

    .line 118
    .line 119
    if-eqz v11, :cond_3

    .line 120
    .line 121
    check-cast v10, Ljava/io/BufferedInputStream;

    .line 122
    .line 123
    goto :goto_1

    .line 124
    :cond_3
    new-instance v11, Ljava/io/BufferedInputStream;

    .line 125
    .line 126
    invoke-direct {v11, v10, v12}, Ljava/io/BufferedInputStream;-><init>(Ljava/io/InputStream;I)V

    .line 127
    .line 128
    .line 129
    move-object v10, v11

    .line 130
    :goto_1
    invoke-direct {v8, v10}, Ljava/util/zip/ZipInputStream;-><init>(Ljava/io/InputStream;)V

    .line 131
    .line 132
    .line 133
    :try_start_2
    new-instance v10, Ljava/util/ArrayList;

    .line 134
    .line 135
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 136
    .line 137
    .line 138
    new-instance v11, Lgvz;

    .line 139
    .line 140
    const/4 v13, 0x0

    .line 141
    invoke-direct {v11, v8, v13}, Lgvz;-><init>(Ljava/util/zip/ZipInputStream;Lacvx;)V

    .line 142
    .line 143
    .line 144
    new-instance v14, Lbpd;

    .line 145
    .line 146
    const/4 v15, 0x5

    .line 147
    invoke-direct {v14, v11, v15}, Lbpd;-><init>(Ljava/lang/Object;I)V

    .line 148
    .line 149
    .line 150
    invoke-interface {v14}, Ladah;->a()Ljava/util/Iterator;

    .line 151
    .line 152
    .line 153
    move-result-object v11

    .line 154
    :goto_2
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 155
    .line 156
    .line 157
    move-result v14
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 158
    const-string v6, "backup-image-file-database.db"

    .line 159
    .line 160
    const-string v15, "resolve(...)"

    .line 161
    .line 162
    if-eqz v14, :cond_8

    .line 163
    .line 164
    :try_start_3
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object v14

    .line 168
    check-cast v14, Ljava/util/zip/ZipEntry;

    .line 169
    .line 170
    invoke-virtual {v14}, Ljava/util/zip/ZipEntry;->isDirectory()Z

    .line 171
    .line 172
    .line 173
    move-result v16

    .line 174
    if-nez v16, :cond_6

    .line 175
    .line 176
    invoke-static {v14}, Lvki;->m(Ljava/util/zip/ZipEntry;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v14

    .line 180
    invoke-static {v14}, Lacyo;->c(Ljava/lang/Object;)V

    .line 181
    .line 182
    .line 183
    invoke-interface {v2, v14}, Lj$/nio/file/Path;->resolve(Ljava/lang/String;)Lj$/nio/file/Path;

    .line 184
    .line 185
    .line 186
    move-result-object v13

    .line 187
    invoke-static {v13, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    new-array v12, v9, [Lj$/nio/file/attribute/FileAttribute;

    .line 191
    .line 192
    invoke-static {v13, v12}, Lacxe;->d(Lj$/nio/file/Path;[Lj$/nio/file/attribute/FileAttribute;)V

    .line 193
    .line 194
    .line 195
    new-array v12, v9, [Lj$/nio/file/OpenOption;

    .line 196
    .line 197
    invoke-static {v12, v9}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v12

    .line 201
    check-cast v12, [Lj$/nio/file/OpenOption;

    .line 202
    .line 203
    invoke-static {v13, v12}, Lj$/nio/file/Files;->newOutputStream(Lj$/nio/file/Path;[Lj$/nio/file/OpenOption;)Ljava/io/OutputStream;

    .line 204
    .line 205
    .line 206
    move-result-object v12

    .line 207
    const-string v9, "newOutputStream(...)"

    .line 208
    .line 209
    invoke-static {v12, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    instance-of v9, v12, Ljava/io/BufferedOutputStream;

    .line 213
    .line 214
    if-eqz v9, :cond_4

    .line 215
    .line 216
    check-cast v12, Ljava/io/BufferedOutputStream;

    .line 217
    .line 218
    move-object/from16 v17, v11

    .line 219
    .line 220
    goto :goto_3

    .line 221
    :cond_4
    new-instance v9, Ljava/io/BufferedOutputStream;

    .line 222
    .line 223
    move-object/from16 v17, v11

    .line 224
    .line 225
    const/16 v11, 0x2000

    .line 226
    .line 227
    invoke-direct {v9, v12, v11}, Ljava/io/BufferedOutputStream;-><init>(Ljava/io/OutputStream;I)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 228
    .line 229
    .line 230
    move-object v12, v9

    .line 231
    :goto_3
    :try_start_4
    invoke-static {v8, v12}, Lzyn;->b(Ljava/io/InputStream;Ljava/io/OutputStream;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 232
    .line 233
    .line 234
    const/4 v9, 0x0

    .line 235
    :try_start_5
    invoke-static {v12, v9}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 236
    .line 237
    .line 238
    invoke-static {v14, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 239
    .line 240
    .line 241
    move-result v6

    .line 242
    if-nez v6, :cond_7

    .line 243
    .line 244
    invoke-interface {v5, v14}, Lj$/nio/file/Path;->resolve(Ljava/lang/String;)Lj$/nio/file/Path;

    .line 245
    .line 246
    .line 247
    move-result-object v6

    .line 248
    invoke-static {v6, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    const/4 v9, 0x0

    .line 252
    new-array v12, v9, [Lj$/nio/file/LinkOption;

    .line 253
    .line 254
    invoke-static {v12, v9}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v12

    .line 258
    check-cast v12, [Lj$/nio/file/LinkOption;

    .line 259
    .line 260
    invoke-static {v6, v12}, Lj$/nio/file/Files;->exists(Lj$/nio/file/Path;[Lj$/nio/file/LinkOption;)Z

    .line 261
    .line 262
    .line 263
    move-result v9

    .line 264
    if-nez v9, :cond_5

    .line 265
    .line 266
    new-instance v9, Lgwb;

    .line 267
    .line 268
    invoke-direct {v9, v13, v6}, Lgwb;-><init>(Lj$/nio/file/Path;Lj$/nio/file/Path;)V

    .line 269
    .line 270
    .line 271
    invoke-interface {v10, v9}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 272
    .line 273
    .line 274
    goto :goto_4

    .line 275
    :cond_5
    new-instance v0, Lgvu;

    .line 276
    .line 277
    sget-object v1, Lgvt;->j:Lgvt;

    .line 278
    .line 279
    new-instance v2, Lacxa;

    .line 280
    .line 281
    invoke-interface {v6}, Lj$/nio/file/Path;->toFile()Ljava/io/File;

    .line 282
    .line 283
    .line 284
    move-result-object v3

    .line 285
    const-string v4, "toFile(...)"

    .line 286
    .line 287
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    invoke-direct {v2, v3}, Lacxa;-><init>(Ljava/io/File;)V

    .line 291
    .line 292
    .line 293
    invoke-direct {v0, v1, v2}, Lgvu;-><init>(Lgvt;Ljava/lang/Throwable;)V

    .line 294
    .line 295
    .line 296
    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 297
    :catchall_0
    move-exception v0

    .line 298
    move-object v1, v0

    .line 299
    :try_start_6
    throw v1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 300
    :catchall_1
    move-exception v0

    .line 301
    :try_start_7
    invoke-static {v12, v1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 302
    .line 303
    .line 304
    throw v0

    .line 305
    :cond_6
    move-object/from16 v17, v11

    .line 306
    .line 307
    :cond_7
    :goto_4
    move-object/from16 v11, v17

    .line 308
    .line 309
    const/4 v9, 0x0

    .line 310
    goto/16 :goto_2

    .line 311
    .line 312
    :cond_8
    invoke-interface {v2, v6}, Lj$/nio/file/Path;->resolve(Ljava/lang/String;)Lj$/nio/file/Path;

    .line 313
    .line 314
    .line 315
    move-result-object v2

    .line 316
    invoke-static {v2, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    const/4 v9, 0x0

    .line 320
    new-array v5, v9, [Lj$/nio/file/LinkOption;

    .line 321
    .line 322
    invoke-static {v5, v9}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object v5

    .line 326
    check-cast v5, [Lj$/nio/file/LinkOption;

    .line 327
    .line 328
    invoke-static {v2, v5}, Lj$/nio/file/Files;->exists(Lj$/nio/file/Path;[Lj$/nio/file/LinkOption;)Z

    .line 329
    .line 330
    .line 331
    move-result v5

    .line 332
    if-eqz v5, :cond_e

    .line 333
    .line 334
    new-instance v5, Lgwc;

    .line 335
    .line 336
    invoke-static {v10}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 337
    .line 338
    .line 339
    move-result-object v6

    .line 340
    invoke-direct {v5, v2, v6}, Lgwc;-><init>(Lj$/nio/file/Path;Ljava/util/List;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 341
    .line 342
    .line 343
    const/4 v9, 0x0

    .line 344
    invoke-static {v8, v9}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 345
    .line 346
    .line 347
    sget-object v2, Lgvt;->f:Lgvt;

    .line 348
    .line 349
    :try_start_8
    iget-object v6, v0, Lgwf;->d:Lmbk;

    .line 350
    .line 351
    iget-object v8, v5, Lgwc;->a:Lj$/nio/file/Path;

    .line 352
    .line 353
    invoke-virtual {v6, v8}, Lmbk;->s(Lj$/nio/file/Path;)Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 354
    .line 355
    .line 356
    move-result-object v2
    :try_end_8
    .catch Lgvu; {:try_start_8 .. :try_end_8} :catch_7
    .catch Ljava/util/concurrent/CancellationException; {:try_start_8 .. :try_end_8} :catch_6
    .catch Ljava/lang/InterruptedException; {:try_start_8 .. :try_end_8} :catch_5
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_4

    .line 357
    new-instance v6, Lgvn;

    .line 358
    .line 359
    const/4 v8, 0x4

    .line 360
    invoke-direct {v6, v2, v8}, Lgvn;-><init>(Ljava/lang/Object;I)V

    .line 361
    .line 362
    .line 363
    invoke-virtual {v1, v6}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 364
    .line 365
    .line 366
    new-instance v6, Lgvn;

    .line 367
    .line 368
    const/4 v8, 0x5

    .line 369
    invoke-direct {v6, v0, v8}, Lgvn;-><init>(Ljava/lang/Object;I)V

    .line 370
    .line 371
    .line 372
    invoke-virtual {v1, v6}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 373
    .line 374
    .line 375
    sget-object v1, Lgvt;->k:Lgvt;

    .line 376
    .line 377
    :try_start_9
    iput-object v5, v3, Lgwe;->d:Lgwc;

    .line 378
    .line 379
    iput-object v1, v3, Lgwe;->e:Lgvt;

    .line 380
    .line 381
    const/4 v0, 0x1

    .line 382
    iput v0, v3, Lgwe;->c:I

    .line 383
    .line 384
    invoke-virtual {v2, v3}, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;->D(Lacvx;)Ljava/lang/Object;

    .line 385
    .line 386
    .line 387
    move-result-object v2
    :try_end_9
    .catch Lgvu; {:try_start_9 .. :try_end_9} :catch_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_9 .. :try_end_9} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_9 .. :try_end_9} :catch_1
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_0

    .line 388
    if-eq v2, v4, :cond_d

    .line 389
    .line 390
    move-object v0, v5

    .line 391
    :goto_5
    check-cast v2, Lgwo;

    .line 392
    .line 393
    new-instance v1, Ljava/util/ArrayList;

    .line 394
    .line 395
    iget-object v3, v0, Lgwc;->b:Ljava/util/List;

    .line 396
    .line 397
    const/16 v4, 0xa

    .line 398
    .line 399
    invoke-static {v3, v4}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 400
    .line 401
    .line 402
    move-result v4

    .line 403
    invoke-direct {v1, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 404
    .line 405
    .line 406
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 407
    .line 408
    .line 409
    move-result-object v3

    .line 410
    :goto_6
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 411
    .line 412
    .line 413
    move-result v4

    .line 414
    if-eqz v4, :cond_9

    .line 415
    .line 416
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v4

    .line 420
    check-cast v4, Lgwb;

    .line 421
    .line 422
    iget-object v4, v4, Lgwb;->b:Lj$/nio/file/Path;

    .line 423
    .line 424
    invoke-interface {v1, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 425
    .line 426
    .line 427
    goto :goto_6

    .line 428
    :cond_9
    invoke-static {v1}, Lzws;->bi(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 429
    .line 430
    .line 431
    move-result-object v1

    .line 432
    invoke-virtual {v2}, Lgwo;->a()Ladah;

    .line 433
    .line 434
    .line 435
    move-result-object v3

    .line 436
    invoke-interface {v3}, Ladah;->a()Ljava/util/Iterator;

    .line 437
    .line 438
    .line 439
    move-result-object v3

    .line 440
    :goto_7
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 441
    .line 442
    .line 443
    move-result v4

    .line 444
    if-eqz v4, :cond_b

    .line 445
    .line 446
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 447
    .line 448
    .line 449
    move-result-object v4

    .line 450
    check-cast v4, Lgvl;

    .line 451
    .line 452
    iget-object v4, v4, Lgvl;->c:Lj$/nio/file/Path;

    .line 453
    .line 454
    invoke-interface {v1, v4}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 455
    .line 456
    .line 457
    move-result v5

    .line 458
    if-eqz v5, :cond_a

    .line 459
    .line 460
    goto :goto_7

    .line 461
    :cond_a
    new-instance v0, Lgvu;

    .line 462
    .line 463
    sget-object v1, Lgvt;->g:Lgvt;

    .line 464
    .line 465
    new-instance v2, Ljava/io/FileNotFoundException;

    .line 466
    .line 467
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 468
    .line 469
    .line 470
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 471
    .line 472
    .line 473
    move-result-object v3

    .line 474
    const-string v4, "restore db references file missing from zip: "

    .line 475
    .line 476
    invoke-virtual {v4, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 477
    .line 478
    .line 479
    move-result-object v3

    .line 480
    invoke-direct {v2, v3}, Ljava/io/FileNotFoundException;-><init>(Ljava/lang/String;)V

    .line 481
    .line 482
    .line 483
    invoke-direct {v0, v1, v2}, Lgvu;-><init>(Lgvt;Ljava/lang/Throwable;)V

    .line 484
    .line 485
    .line 486
    throw v0

    .line 487
    :cond_b
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 488
    .line 489
    .line 490
    move-result v3

    .line 491
    if-nez v3, :cond_c

    .line 492
    .line 493
    sget-object v3, Lgwf;->b:Lxhg;

    .line 494
    .line 495
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 496
    .line 497
    .line 498
    move-result-object v3

    .line 499
    const/16 v4, 0xa3

    .line 500
    .line 501
    const-string v5, "ImageFileBackupRestorer.kt"

    .line 502
    .line 503
    const-string v6, "com/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileBackupRestorer"

    .line 504
    .line 505
    const-string v7, "verifyDatabaseAndZipFileContent"

    .line 506
    .line 507
    invoke-interface {v3, v6, v7, v4, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 508
    .line 509
    .line 510
    move-result-object v3

    .line 511
    check-cast v3, Lxhd;

    .line 512
    .line 513
    const-string v4, "restore zip contains images that are not used in the db: %s"

    .line 514
    .line 515
    invoke-interface {v3, v4, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 516
    .line 517
    .line 518
    :cond_c
    new-instance v4, Lgwa;

    .line 519
    .line 520
    invoke-direct {v4, v0, v2}, Lgwa;-><init>(Lgwc;Lgwo;)V

    .line 521
    .line 522
    .line 523
    :cond_d
    return-object v4

    .line 524
    :catch_0
    move-exception v0

    .line 525
    new-instance v2, Lgvu;

    .line 526
    .line 527
    invoke-direct {v2, v1, v0}, Lgvu;-><init>(Lgvt;Ljava/lang/Throwable;)V

    .line 528
    .line 529
    .line 530
    throw v2

    .line 531
    :catch_1
    move-exception v0

    .line 532
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 533
    .line 534
    .line 535
    move-result-object v1

    .line 536
    invoke-virtual {v1}, Ljava/lang/Thread;->interrupt()V

    .line 537
    .line 538
    .line 539
    invoke-static {v7, v0}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 540
    .line 541
    .line 542
    move-result-object v0

    .line 543
    throw v0

    .line 544
    :catch_2
    move-exception v0

    .line 545
    throw v0

    .line 546
    :catch_3
    move-exception v0

    .line 547
    throw v0

    .line 548
    :catch_4
    move-exception v0

    .line 549
    new-instance v1, Lgvu;

    .line 550
    .line 551
    invoke-direct {v1, v2, v0}, Lgvu;-><init>(Lgvt;Ljava/lang/Throwable;)V

    .line 552
    .line 553
    .line 554
    throw v1

    .line 555
    :catch_5
    move-exception v0

    .line 556
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 557
    .line 558
    .line 559
    move-result-object v1

    .line 560
    invoke-virtual {v1}, Ljava/lang/Thread;->interrupt()V

    .line 561
    .line 562
    .line 563
    invoke-static {v7, v0}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    throw v0

    .line 568
    :catch_6
    move-exception v0

    .line 569
    throw v0

    .line 570
    :catch_7
    move-exception v0

    .line 571
    throw v0

    .line 572
    :cond_e
    :try_start_a
    new-instance v0, Lgvu;

    .line 573
    .line 574
    sget-object v1, Lgvt;->e:Lgvt;

    .line 575
    .line 576
    new-instance v2, Ljava/io/FileNotFoundException;

    .line 577
    .line 578
    const-string v3, "Zip does not contain backup-image-file-database.db"

    .line 579
    .line 580
    invoke-direct {v2, v3}, Ljava/io/FileNotFoundException;-><init>(Ljava/lang/String;)V

    .line 581
    .line 582
    .line 583
    invoke-direct {v0, v1, v2}, Lgvu;-><init>(Lgvt;Ljava/lang/Throwable;)V

    .line 584
    .line 585
    .line 586
    throw v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 587
    :catchall_2
    move-exception v0

    .line 588
    move-object v1, v0

    .line 589
    :try_start_b
    throw v1
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 590
    :catchall_3
    move-exception v0

    .line 591
    invoke-static {v8, v1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 592
    .line 593
    .line 594
    throw v0

    .line 595
    :catch_8
    move-exception v0

    .line 596
    new-instance v1, Lgvu;

    .line 597
    .line 598
    invoke-direct {v1, v8, v0}, Lgvu;-><init>(Lgvt;Ljava/lang/Throwable;)V

    .line 599
    .line 600
    .line 601
    throw v1

    .line 602
    :catch_9
    move-exception v0

    .line 603
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 604
    .line 605
    .line 606
    move-result-object v1

    .line 607
    invoke-virtual {v1}, Ljava/lang/Thread;->interrupt()V

    .line 608
    .line 609
    .line 610
    invoke-static {v7, v0}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 611
    .line 612
    .line 613
    move-result-object v0

    .line 614
    throw v0

    .line 615
    :catch_a
    move-exception v0

    .line 616
    throw v0

    .line 617
    :catch_b
    move-exception v0

    .line 618
    throw v0
.end method
