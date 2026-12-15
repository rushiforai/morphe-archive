.class public final Lgai;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lfza;
.implements Lobz;


# static fields
.field public static final c:Lomh;


# instance fields
.field private final d:Lj$/util/concurrent/ConcurrentHashMap;

.field private final e:Lqbo;

.field private final f:Lyce;

.field private final g:Landroid/app/Application;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "use_mdd_for_superpack"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lgai;->c:Lomh;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqbo;Lyce;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lgai;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 10
    .line 11
    iput-object p2, p0, Lgai;->e:Lqbo;

    .line 12
    .line 13
    iput-object p3, p0, Lgai;->f:Lyce;

    .line 14
    .line 15
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Landroid/app/Application;

    .line 20
    .line 21
    iput-object p1, p0, Lgai;->g:Landroid/app/Application;

    .line 22
    .line 23
    sget-object p1, Lobw;->b:Lobw;

    .line 24
    .line 25
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public static s(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    new-array v1, v1, [Ljava/lang/Object;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    aput-object p0, v1, v2

    .line 8
    .line 9
    const-string p0, "superpack %s is not registered"

    .line 10
    .line 11
    invoke-static {p0, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method


# virtual methods
.method public final a()Lfyq;
    .locals 0

    .line 1
    new-instance p0, Lgah;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final b(Ljava/lang/String;)Lfyv;
    .locals 2

    .line 1
    :try_start_0
    invoke-virtual {p0, p1}, Lgai;->f(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object p1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 6
    .line 7
    const-wide/16 v0, 0x5

    .line 8
    .line 9
    invoke-interface {p0, v0, v1, p1}, Lycb;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lfyv;
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :catch_0
    sget-object p0, Lfyv;->a:Lfyv;

    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method public final c(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lfoh;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfoh;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lfgf;

    .line 9
    .line 10
    const/16 v2, 0xc

    .line 11
    .line 12
    invoke-direct {v1, p1, v2}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p1, v0, v1}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lycb;

    .line 20
    .line 21
    return-object p0
.end method

.method public final d(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lfoh;

    .line 2
    .line 3
    const/16 v1, 0xc

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfoh;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lfgf;

    .line 9
    .line 10
    const/16 v2, 0xd

    .line 11
    .line 12
    invoke-direct {v1, p1, v2}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p1, v0, v1}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lycb;

    .line 20
    .line 21
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 12

    .line 1
    iget-object p0, p0, Lgai;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->values()Ljava/util/Collection;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result p2

    .line 15
    if-eqz p2, :cond_7

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    check-cast p2, Lgaf;

    .line 22
    .line 23
    iget-object v0, p2, Lgaf;->c:Lfzt;

    .line 24
    .line 25
    iget-object v0, v0, Lfzt;->a:Ljava/lang/String;

    .line 26
    .line 27
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p2, Lgaf;->o:Lybv;

    .line 31
    .line 32
    invoke-virtual {v0}, Lxzq;->isDone()Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-eqz v1, :cond_0

    .line 37
    .line 38
    :try_start_0
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    const-string v0, "DONE"
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 42
    .line 43
    goto :goto_1

    .line 44
    :catch_0
    const-string v0, "FAILED"

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_0
    const-string v0, "PENDING"

    .line 48
    .line 49
    :goto_1
    move-object v1, v0

    .line 50
    monitor-enter p2

    .line 51
    :try_start_1
    iget v0, p2, Lgaf;->j:I

    .line 52
    .line 53
    monitor-exit p2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 54
    const-string v6, "MddSuperpacks.java"

    .line 55
    .line 56
    const/4 v8, -0x1

    .line 57
    if-ne v0, v8, :cond_1

    .line 58
    .line 59
    :try_start_2
    invoke-virtual {p2}, Lgaf;->i()Lycb;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 64
    .line 65
    check-cast v0, Lxzq;

    .line 66
    .line 67
    const-wide/16 v3, 0xc8

    .line 68
    .line 69
    invoke-virtual {v0, v3, v4, v2}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Ljava/lang/Integer;

    .line 74
    .line 75
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 76
    .line 77
    .line 78
    move-result v0
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1

    .line 79
    goto :goto_2

    .line 80
    :catch_1
    move-exception v0

    .line 81
    move-object v7, v0

    .line 82
    sget-object v0, Lgaf;->a:Lxhg;

    .line 83
    .line 84
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    const-string v3, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 89
    .line 90
    const-string v4, "dump"

    .line 91
    .line 92
    const/16 v5, 0x363

    .line 93
    .line 94
    invoke-static/range {v2 .. v7}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 95
    .line 96
    .line 97
    move v0, v8

    .line 98
    :cond_1
    :goto_2
    sget-object v2, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 99
    .line 100
    iget v3, p2, Lgaf;->m:I

    .line 101
    .line 102
    const/4 v4, 0x4

    .line 103
    const/4 v5, 0x3

    .line 104
    const/4 v7, 0x2

    .line 105
    const/4 v8, 0x1

    .line 106
    if-eq v3, v8, :cond_5

    .line 107
    .line 108
    if-eq v3, v7, :cond_4

    .line 109
    .line 110
    if-eq v3, v5, :cond_3

    .line 111
    .line 112
    if-eq v3, v4, :cond_2

    .line 113
    .line 114
    const-string v3, "null"

    .line 115
    .line 116
    goto :goto_3

    .line 117
    :cond_2
    const-string v3, "SYNCED"

    .line 118
    .line 119
    goto :goto_3

    .line 120
    :cond_3
    const-string v3, "MANIFEST_DOWNLOADED"

    .line 121
    .line 122
    goto :goto_3

    .line 123
    :cond_4
    const-string v3, "REGISTERED"

    .line 124
    .line 125
    goto :goto_3

    .line 126
    :cond_5
    const-string v3, "INITIALIZED"

    .line 127
    .line 128
    :goto_3
    iget-object v9, p2, Lgaf;->f:Lqzm;

    .line 129
    .line 130
    iget-object v10, p2, Lgaf;->c:Lfzt;

    .line 131
    .line 132
    iget-object v10, v10, Lfzt;->a:Ljava/lang/String;

    .line 133
    .line 134
    const/4 v11, 0x0

    .line 135
    invoke-virtual {v9, v10, v11, v11}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 136
    .line 137
    .line 138
    move-result v9

    .line 139
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 140
    .line 141
    .line 142
    move-result-object v9

    .line 143
    new-array v4, v4, [Ljava/lang/Object;

    .line 144
    .line 145
    aput-object v9, v4, v8

    .line 146
    .line 147
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    aput-object v3, v4, v11

    .line 152
    .line 153
    aput-object v1, v4, v7

    .line 154
    .line 155
    aput-object v0, v4, v5

    .line 156
    .line 157
    const-string v0, "  status: %s, migrated: %b (%s), registered version: %d"

    .line 158
    .line 159
    invoke-static {v2, v0, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    iget-object v0, p2, Lgaf;->i:Luhw;

    .line 167
    .line 168
    if-eqz v0, :cond_6

    .line 169
    .line 170
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    const-string v1, "  requested slices: "

    .line 175
    .line 176
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    :cond_6
    monitor-enter p2

    .line 184
    :try_start_3
    iget-object v0, p2, Lgaf;->k:Ljava/util/Set;

    .line 185
    .line 186
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    new-instance v1, Ljava/lang/StringBuilder;

    .line 191
    .line 192
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 193
    .line 194
    .line 195
    const-string v2, "  synced packs: "

    .line 196
    .line 197
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 198
    .line 199
    .line 200
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 201
    .line 202
    .line 203
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    monitor-exit p2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 211
    :try_start_4
    iget-object v0, p2, Lgaf;->d:Lqbo;

    .line 212
    .line 213
    iget-object v1, p2, Lgaf;->h:Ljava/lang/String;

    .line 214
    .line 215
    invoke-virtual {v0, v1}, Lqbo;->g(Ljava/lang/String;)Lycb;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    new-instance v1, Lgad;

    .line 220
    .line 221
    invoke-direct {v1, p2, p1}, Lgad;-><init>(Lgaf;Landroid/util/Printer;)V

    .line 222
    .line 223
    .line 224
    sget-object v2, Lyav;->a:Lyav;

    .line 225
    .line 226
    invoke-static {v0, v1, v2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 231
    .line 232
    check-cast v0, Lxzq;

    .line 233
    .line 234
    const-wide/16 v2, 0x1f4

    .line 235
    .line 236
    invoke-virtual {v0, v2, v3, v1}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_2

    .line 237
    .line 238
    .line 239
    goto :goto_4

    .line 240
    :catch_2
    move-exception v0

    .line 241
    sget-object v1, Lgaf;->a:Lxhg;

    .line 242
    .line 243
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 244
    .line 245
    .line 246
    move-result-object v1

    .line 247
    check-cast v1, Lxhd;

    .line 248
    .line 249
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 250
    .line 251
    .line 252
    move-result-object v0

    .line 253
    check-cast v0, Lxhd;

    .line 254
    .line 255
    const-string v1, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 256
    .line 257
    const-string v2, "dump"

    .line 258
    .line 259
    const/16 v3, 0x383

    .line 260
    .line 261
    invoke-interface {v0, v1, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 262
    .line 263
    .line 264
    move-result-object v0

    .line 265
    check-cast v0, Lxhd;

    .line 266
    .line 267
    iget-object p2, p2, Lgaf;->h:Ljava/lang/String;

    .line 268
    .line 269
    const-string v1, "error dumping %s"

    .line 270
    .line 271
    invoke-interface {v0, v1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 272
    .line 273
    .line 274
    :goto_4
    const-string p2, ""

    .line 275
    .line 276
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    goto/16 :goto_0

    .line 280
    .line 281
    :goto_5
    :try_start_5
    monitor-exit p2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 282
    throw p0

    .line 283
    :catchall_0
    move-exception v0

    .line 284
    move-object p0, v0

    .line 285
    goto :goto_5

    .line 286
    :goto_6
    :try_start_6
    monitor-exit p2
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 287
    throw p0

    .line 288
    :catchall_1
    move-exception v0

    .line 289
    move-object p0, v0

    .line 290
    goto :goto_6

    .line 291
    :cond_7
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 292
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e(Ljava/lang/String;Ljava/util/Collection;)Lycb;
    .locals 2

    .line 1
    new-instance p2, Lfoh;

    .line 2
    .line 3
    const/16 v0, 0xf

    .line 4
    .line 5
    invoke-direct {p2, v0}, Lfoh;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v0, Lfgf;

    .line 9
    .line 10
    const/16 v1, 0x10

    .line 11
    .line 12
    invoke-direct {v0, p1, v1}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p1, p2, v0}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lycb;

    .line 20
    .line 21
    return-object p0
.end method

.method public final f(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lfoh;

    .line 2
    .line 3
    const/16 v1, 0xe

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfoh;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v2, Lfgf;

    .line 9
    .line 10
    invoke-direct {v2, p1, v1}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, p1, v0, v2}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lycb;

    .line 18
    .line 19
    return-object p0
.end method

.method public final g(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lfoh;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfoh;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v2, Lfgf;

    .line 9
    .line 10
    invoke-direct {v2, p1, v1}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, p1, v0, v2}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lycb;

    .line 18
    .line 19
    return-object p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "MDDSuperpacks"

    .line 2
    .line 3
    return-object p0
.end method

.method public final h(Ljava/lang/String;I)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lgcd;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p2, v1}, Lgcd;-><init>(II)V

    .line 5
    .line 6
    .line 7
    new-instance p2, Lfgf;

    .line 8
    .line 9
    const/16 v1, 0xa

    .line 10
    .line 11
    invoke-direct {p2, p1, v1}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, p1, v0, p2}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lycb;

    .line 19
    .line 20
    return-object p0
.end method

.method public final i(Ljava/lang/String;ILukh;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lhrp;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p2, p3, v1}, Lhrp;-><init>(ILukh;I)V

    .line 5
    .line 6
    .line 7
    new-instance p2, Lfgf;

    .line 8
    .line 9
    const/16 p3, 0x9

    .line 10
    .line 11
    invoke-direct {p2, p1, p3}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, p1, v0, p2}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lycb;

    .line 19
    .line 20
    return-object p0
.end method

.method public final j(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lfoh;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfoh;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lfgf;

    .line 9
    .line 10
    const/16 v2, 0x8

    .line 11
    .line 12
    invoke-direct {v1, p1, v2}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p1, v0, v1}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lycb;

    .line 20
    .line 21
    return-object p0
.end method

.method public final k(Ljava/lang/String;Lukc;)Lycb;
    .locals 1

    .line 1
    const-string p1, "dynamic_art"

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, p1, v0, p2}, Lgai;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final l(Ljava/lang/String;Luhx;Lukc;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lfqu;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-direct {v0, p2, p3, v1, v2}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 6
    .line 7
    .line 8
    new-instance p2, Lfgf;

    .line 9
    .line 10
    const/16 p3, 0xf

    .line 11
    .line 12
    invoke-direct {p2, p1, p3}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p1, v0, p2}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lycb;

    .line 20
    .line 21
    return-object p0
.end method

.method public final m()Lycb;
    .locals 0

    .line 1
    sget-object p0, Lybx;->a:Lycb;

    .line 2
    .line 3
    return-object p0
.end method

.method public final n(Lfzt;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lgai;->g:Landroid/app/Application;

    .line 2
    .line 3
    new-instance v1, Lgaf;

    .line 4
    .line 5
    invoke-static {}, Lqht;->b()Lqhw;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    iget-object v4, p0, Lgai;->e:Lqbo;

    .line 10
    .line 11
    iget-object v5, p0, Lgai;->f:Lyce;

    .line 12
    .line 13
    const-string v3, "-mdd-superpack"

    .line 14
    .line 15
    invoke-static {v0, v3}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 16
    .line 17
    .line 18
    move-result-object v6

    .line 19
    invoke-static {v0}, Lfzq;->s(Landroid/content/Context;)Lfzq;

    .line 20
    .line 21
    .line 22
    move-result-object v7

    .line 23
    move-object v3, p1

    .line 24
    invoke-direct/range {v1 .. v7}, Lgaf;-><init>(Lqhw;Lfzt;Lqbo;Lyce;Lqzm;Lfzq;)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Lgai;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 28
    .line 29
    iget-object p1, v3, Lfzt;->a:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {p0, p1, v1}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final o()V
    .locals 0

    .line 1
    return-void
.end method

.method public final p()V
    .locals 0

    .line 1
    return-void
.end method

.method public final q(Ljava/lang/String;)Lkso;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final r(Ljava/util/List;Ljava/lang/String;ILuhx;Lfzt;)Lycb;
    .locals 9

    .line 1
    iget-object v0, p0, Lgai;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    iget-object v1, p5, Lfzt;->a:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lj$/util/concurrent/ConcurrentHashMap;->containsKey(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-nez v2, :cond_0

    .line 10
    .line 11
    iget-object v5, p0, Lgai;->e:Lqbo;

    .line 12
    .line 13
    iget-object v6, p0, Lgai;->f:Lyce;

    .line 14
    .line 15
    iget-object v2, p0, Lgai;->g:Landroid/app/Application;

    .line 16
    .line 17
    move-object v3, v2

    .line 18
    new-instance v2, Lgaf;

    .line 19
    .line 20
    move-object v4, v3

    .line 21
    invoke-static {}, Lqht;->b()Lqhw;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    const-string v7, "-mdd-superpack"

    .line 26
    .line 27
    invoke-static {v4, v7}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 28
    .line 29
    .line 30
    move-result-object v7

    .line 31
    invoke-static {v4}, Lfzq;->s(Landroid/content/Context;)Lfzq;

    .line 32
    .line 33
    .line 34
    move-result-object v8

    .line 35
    move-object v4, p5

    .line 36
    invoke-direct/range {v2 .. v8}, Lgaf;-><init>(Lqhw;Lfzt;Lqbo;Lyce;Lqzm;Lfzq;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0, v1, v2}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    :cond_0
    new-instance p5, Lgjd;

    .line 43
    .line 44
    const/4 v0, 0x1

    .line 45
    invoke-direct {p5, p1, p3, p4, v0}, Lgjd;-><init>(Ljava/lang/Object;ILjava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    new-instance p1, Lfgf;

    .line 49
    .line 50
    const/4 p3, 0x7

    .line 51
    invoke-direct {p1, p2, p3}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0, v1, p5, p1}, Lgai;->u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lycb;

    .line 59
    .line 60
    return-object p0
.end method

.method public final supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t(Landroid/net/Uri;)Ljava/io/File;
    .locals 0

    .line 1
    iget-object p0, p0, Lgai;->e:Lqbo;

    .line 2
    .line 3
    iget-object p0, p0, Lqbo;->e:Lvml;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lvoc;->d(Landroid/net/Uri;)Ljava/io/File;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final u(Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/Supplier;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lgai;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lgaf;

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    invoke-static {p3}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {p2, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    return-object p0
.end method
