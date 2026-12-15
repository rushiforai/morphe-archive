.class abstract Lveb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lveu;


# instance fields
.field private final a:Ljava/lang/String;

.field private final b:Ljava/lang/String;

.field private final c:Lachp;


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Lachp;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lveb;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Lveb;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lveb;->c:Lachp;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method protected abstract a(Ljava/lang/Object;)Ljava/lang/Object;
.end method

.method protected abstract b(Ljava/lang/String;)Ljava/lang/Object;
.end method

.method protected d()Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method protected abstract g(Landroid/content/Context;)Ljava/lang/Object;
.end method

.method public final get()Ljava/lang/Object;
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lveb;->g(Landroid/content/Context;)Ljava/lang/Object;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 7
    .line 8
    .line 9
    return-object p0
.end method

.method public final je(Landroid/content/Context;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p1}, Lveb;->g(Landroid/content/Context;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-static {p0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    return-object p0
.end method

.method protected final jf(Ljava/lang/String;)Ljava/lang/Object;
    .locals 2

    .line 1
    :try_start_0
    invoke-virtual {p0, p1}, Lveb;->b(Ljava/lang/String;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_1

    .line 6
    :catch_0
    move-exception p1

    .line 7
    goto :goto_0

    .line 8
    :catch_1
    move-exception p1

    .line 9
    :goto_0
    iget-object p0, p0, Lveb;->b:Ljava/lang/String;

    .line 10
    .line 11
    const-string v0, "FilePhenotypeFlags"

    .line 12
    .line 13
    const-string v1, "Invalid Phenotype flag value for flag "

    .line 14
    .line 15
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-static {v0, p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 20
    .line 21
    .line 22
    const/4 p0, 0x0

    .line 23
    :goto_1
    return-object p0
.end method

.method final jg(Lvee;Landroid/content/Context;)Ljava/lang/Object;
    .locals 11

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p2, :cond_0

    .line 3
    .line 4
    invoke-virtual {p2}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p2

    .line 8
    invoke-virtual {p2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 9
    .line 10
    .line 11
    invoke-static {p2}, Lvcz;->a(Landroid/content/Context;)Lvcz;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object p2, Lvcz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 17
    .line 18
    sput-boolean v0, Lvdb;->c:Z

    .line 19
    .line 20
    sget-object p2, Lvdb;->d:Lvda;

    .line 21
    .line 22
    if-nez p2, :cond_1

    .line 23
    .line 24
    new-instance p2, Lvda;

    .line 25
    .line 26
    invoke-direct {p2}, Lvda;-><init>()V

    .line 27
    .line 28
    .line 29
    sput-object p2, Lvdb;->d:Lvda;

    .line 30
    .line 31
    :cond_1
    sget-object p2, Lvcz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 32
    .line 33
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    check-cast p2, Landroid/content/Context;

    .line 38
    .line 39
    if-eqz p2, :cond_e

    .line 40
    .line 41
    invoke-static {p2}, Lvcz;->a(Landroid/content/Context;)Lvcz;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    :goto_0
    monitor-enter p1

    .line 46
    :try_start_0
    invoke-static {}, Lvcz;->d()V

    .line 47
    .line 48
    .line 49
    invoke-interface {p1}, Lvee;->c()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    const/4 v2, -0x1

    .line 54
    const/4 v3, 0x0

    .line 55
    if-eq v1, v2, :cond_2

    .line 56
    .line 57
    if-ltz v1, :cond_2

    .line 58
    .line 59
    move-object v2, v3

    .line 60
    goto :goto_1

    .line 61
    :cond_2
    if-eqz p2, :cond_d

    .line 62
    .line 63
    iget-object v1, p0, Lveb;->c:Lachp;

    .line 64
    .line 65
    invoke-virtual {v1, p2}, Lachp;->b(Lvcz;)Lvfa;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    iget-object v2, v1, Lvfa;->f:Lvff;

    .line 70
    .line 71
    invoke-interface {p1, v2}, Lvee;->j(Lvff;)V

    .line 72
    .line 73
    .line 74
    const/high16 v2, -0x80000000

    .line 75
    .line 76
    move v10, v2

    .line 77
    move-object v2, v1

    .line 78
    move v1, v10

    .line 79
    :goto_1
    invoke-interface {p1}, Lvee;->e()Lvff;

    .line 80
    .line 81
    .line 82
    move-result-object v4

    .line 83
    iget v4, v4, Lvff;->b:I

    .line 84
    .line 85
    if-ge v1, v4, :cond_c

    .line 86
    .line 87
    if-nez p2, :cond_3

    .line 88
    .line 89
    move-object p2, v3

    .line 90
    :cond_3
    if-eqz p2, :cond_b

    .line 91
    .line 92
    iget-object v1, p2, Lvcz;->c:Landroid/content/Context;

    .line 93
    .line 94
    invoke-static {v1}, Lvcu;->a(Landroid/content/Context;)Lwrk;

    .line 95
    .line 96
    .line 97
    move-result-object v5

    .line 98
    invoke-virtual {v5}, Lwrk;->f()Z

    .line 99
    .line 100
    .line 101
    move-result v6

    .line 102
    if-eqz v6, :cond_4

    .line 103
    .line 104
    invoke-virtual {v5}, Lwrk;->b()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v6

    .line 108
    iget-object v7, p0, Lveb;->a:Ljava/lang/String;

    .line 109
    .line 110
    invoke-static {v7}, Lvcw;->a(Ljava/lang/String;)Landroid/net/Uri;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    iget-object v8, p0, Lveb;->b:Ljava/lang/String;

    .line 115
    .line 116
    check-cast v6, Lcdy;

    .line 117
    .line 118
    invoke-virtual {v6, v7, v3, v8}, Lcdy;->N(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v6

    .line 122
    if-eqz v6, :cond_4

    .line 123
    .line 124
    invoke-virtual {p0, v6}, Lveb;->jf(Ljava/lang/String;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v6

    .line 128
    goto :goto_2

    .line 129
    :cond_4
    move-object v6, v3

    .line 130
    :goto_2
    if-nez v2, :cond_5

    .line 131
    .line 132
    iget-object v2, p0, Lveb;->c:Lachp;

    .line 133
    .line 134
    invoke-virtual {v2, p2}, Lachp;->b(Lvcz;)Lvfa;

    .line 135
    .line 136
    .line 137
    move-result-object v2

    .line 138
    :cond_5
    iget-object v7, v2, Lvfa;->c:Ljava/lang/String;

    .line 139
    .line 140
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object v8

    .line 144
    const-string v9, "com.android.vending"

    .line 145
    .line 146
    invoke-virtual {v8, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    move-result v8

    .line 150
    if-nez v8, :cond_6

    .line 151
    .line 152
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v1

    .line 156
    const-string v8, "com.google.android.wearable.app.cn"

    .line 157
    .line 158
    invoke-virtual {v1, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    move-result v1

    .line 162
    if-nez v1, :cond_6

    .line 163
    .line 164
    const-string v1, "com.google.android.gms.measurement#"

    .line 165
    .line 166
    invoke-virtual {v7, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 167
    .line 168
    .line 169
    move-result v1

    .line 170
    if-nez v1, :cond_6

    .line 171
    .line 172
    invoke-virtual {p2}, Lvcz;->b()Lycf;

    .line 173
    .line 174
    .line 175
    move-result-object v1

    .line 176
    new-instance v8, Lqiz;

    .line 177
    .line 178
    const/16 v9, 0xf

    .line 179
    .line 180
    invoke-direct {v8, p2, v7, v9}, Lqiz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 181
    .line 182
    .line 183
    invoke-interface {v1, v8}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 184
    .line 185
    .line 186
    move-result-object p2

    .line 187
    new-instance v1, Lqvl;

    .line 188
    .line 189
    const/16 v7, 0x12

    .line 190
    .line 191
    invoke-direct {v1, p2, v7}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 192
    .line 193
    .line 194
    sget-object v7, Lyav;->a:Lyav;

    .line 195
    .line 196
    invoke-interface {p2, v1, v7}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 197
    .line 198
    .line 199
    :cond_6
    iget-object p2, p0, Lveb;->b:Ljava/lang/String;

    .line 200
    .line 201
    invoke-virtual {v2}, Lvfa;->a()Lvft;

    .line 202
    .line 203
    .line 204
    move-result-object v1

    .line 205
    iget-object v1, v1, Lvft;->d:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast v1, Lwze;

    .line 208
    .line 209
    invoke-virtual {v1, p2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 213
    if-eqz p2, :cond_7

    .line 214
    .line 215
    :try_start_1
    invoke-virtual {p0, p2}, Lveb;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    move-result-object v3
    :try_end_1
    .catch Ljava/lang/ClassCastException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 219
    goto :goto_4

    .line 220
    :catch_0
    move-exception p2

    .line 221
    goto :goto_3

    .line 222
    :catch_1
    move-exception p2

    .line 223
    :goto_3
    :try_start_2
    const-string v1, "FilePhenotypeFlags"

    .line 224
    .line 225
    iget-object v2, p0, Lveb;->b:Ljava/lang/String;

    .line 226
    .line 227
    const-string v7, "Invalid Phenotype flag value for flag "

    .line 228
    .line 229
    invoke-virtual {v7, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v2

    .line 233
    invoke-static {v1, v2, p2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 234
    .line 235
    .line 236
    :cond_7
    :goto_4
    invoke-virtual {v5}, Lwrk;->f()Z

    .line 237
    .line 238
    .line 239
    move-result p2

    .line 240
    if-eq v0, p2, :cond_8

    .line 241
    .line 242
    move-object v6, v3

    .line 243
    :cond_8
    if-nez v6, :cond_9

    .line 244
    .line 245
    invoke-virtual {p0}, Lveb;->d()Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v6

    .line 249
    :cond_9
    if-eqz v6, :cond_a

    .line 250
    .line 251
    invoke-interface {p1, v6}, Lvee;->h(Ljava/lang/Object;)V

    .line 252
    .line 253
    .line 254
    invoke-interface {p1, v4}, Lvee;->i(I)V

    .line 255
    .line 256
    .line 257
    :cond_a
    monitor-exit p1

    .line 258
    goto :goto_5

    .line 259
    :cond_b
    throw v3

    .line 260
    :cond_c
    monitor-exit p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 261
    invoke-interface {p1}, Lvee;->f()Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object v6

    .line 265
    :goto_5
    return-object v6

    .line 266
    :cond_d
    :try_start_3
    throw v3

    .line 267
    :goto_6
    monitor-exit p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 268
    throw p0

    .line 269
    :catchall_0
    move-exception p0

    .line 270
    goto :goto_6

    .line 271
    :cond_e
    sget-object p0, Lvdb;->a:Ljava/lang/Object;

    .line 272
    .line 273
    monitor-enter p0

    .line 274
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 275
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 276
    .line 277
    const-string p1, "Must call PhenotypeContext.setContext() first"

    .line 278
    .line 279
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    throw p0

    .line 283
    :goto_7
    :try_start_5
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 284
    throw p1

    .line 285
    :catchall_1
    move-exception p1

    .line 286
    goto :goto_7
.end method
