.class public final Lncb;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacxs;Lrnh;Lacvx;I)V
    .locals 0

    .line 1
    iput p4, p0, Lncb;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lncb;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lncb;->d:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ladgs;Ljava/lang/Object;Lacvx;I)V
    .locals 0

    .line 12
    iput p4, p0, Lncb;->$cid:I

    iput-object p1, p0, Lncb;->c:Ljava/lang/Object;

    iput-object p2, p0, Lncb;->d:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lapd;Lacyu;Lacvx;I)V
    .locals 0

    .line 13
    iput p4, p0, Lncb;->$cid:I

    iput-object p1, p0, Lncb;->d:Ljava/lang/Object;

    iput-object p2, p0, Lncb;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ljava/lang/Iterable;Lacxw;Lacvx;I)V
    .locals 0

    .line 14
    iput p4, p0, Lncb;->$cid:I

    iput-object p1, p0, Lncb;->d:Ljava/lang/Object;

    iput-object p2, p0, Lncb;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lncc;Lacvx;I)V
    .locals 0

    .line 15
    iput p4, p0, Lncb;->$cid:I

    iput-object p1, p0, Lncb;->c:Ljava/lang/Object;

    iput-object p2, p0, Lncb;->d:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lncb;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    check-cast p1, Ladci;

    .line 15
    .line 16
    check-cast p2, Lacvx;

    .line 17
    .line 18
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    sget-object p1, Lactx;->a:Lactx;

    .line 23
    .line 24
    check-cast p0, Lncb;

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lncb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    check-cast p1, Ladci;

    .line 32
    .line 33
    check-cast p2, Lacvx;

    .line 34
    .line 35
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    sget-object p1, Lactx;->a:Lactx;

    .line 40
    .line 41
    check-cast p0, Lncb;

    .line 42
    .line 43
    invoke-virtual {p0, p1}, Lncb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    check-cast p1, Ladci;

    .line 49
    .line 50
    check-cast p2, Lacvx;

    .line 51
    .line 52
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    sget-object p1, Lactx;->a:Lactx;

    .line 57
    .line 58
    check-cast p0, Lncb;

    .line 59
    .line 60
    invoke-virtual {p0, p1}, Lncb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    goto :goto_0

    .line 65
    :cond_2
    check-cast p1, Ljava/util/List;

    .line 66
    .line 67
    check-cast p2, Lacvx;

    .line 68
    .line 69
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    sget-object p1, Lactx;->a:Lactx;

    .line 74
    .line 75
    check-cast p0, Lncb;

    .line 76
    .line 77
    invoke-virtual {p0, p1}, Lncb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    goto :goto_0

    .line 82
    :cond_3
    check-cast p1, Llfc;

    .line 83
    .line 84
    check-cast p2, Lacvx;

    .line 85
    .line 86
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    sget-object p1, Lactx;->a:Lactx;

    .line 91
    .line 92
    check-cast p0, Lncb;

    .line 93
    .line 94
    invoke-virtual {p0, p1}, Lncb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    iget v0, p0, Lncb;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_e

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x0

    .line 9
    if-eq v0, v2, :cond_a

    .line 10
    .line 11
    const/4 v5, 0x3

    .line 12
    if-eq v0, v1, :cond_6

    .line 13
    .line 14
    if-eq v0, v5, :cond_2

    .line 15
    .line 16
    sget-object v0, Lacwf;->a:Lacwf;

    .line 17
    .line 18
    iget v1, p0, Lncb;->a:I

    .line 19
    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    iget-object p1, p0, Lncb;->b:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p1, Ladci;

    .line 32
    .line 33
    iget-object p1, p0, Lncb;->c:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object v1, p0, Lncb;->d:Ljava/lang/Object;

    .line 36
    .line 37
    :try_start_1
    iput v2, p0, Lncb;->a:I

    .line 38
    .line 39
    invoke-interface {p1, v1, p0}, Ladgs;->h(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    if-eq p0, v0, :cond_10

    .line 44
    .line 45
    :goto_0
    sget-object p0, Lactx;->a:Lactx;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 46
    .line 47
    goto :goto_1

    .line 48
    :catchall_0
    move-exception v0

    .line 49
    move-object p0, v0

    .line 50
    invoke-static {p0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    :goto_1
    invoke-static {p0}, Lactm;->b(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    if-eqz p1, :cond_1

    .line 59
    .line 60
    sget-object p0, Lactx;->a:Lactx;

    .line 61
    .line 62
    goto :goto_2

    .line 63
    :cond_1
    invoke-static {p0}, Lactm;->a(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    new-instance p1, Ladgh;

    .line 68
    .line 69
    invoke-direct {p1, p0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 70
    .line 71
    .line 72
    move-object p0, p1

    .line 73
    :goto_2
    new-instance v0, Ladgj;

    .line 74
    .line 75
    invoke-direct {v0, p0}, Ladgj;-><init>(Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    return-object v0

    .line 79
    :cond_2
    sget-object v0, Lacwf;->a:Lacwf;

    .line 80
    .line 81
    iget v1, p0, Lncb;->a:I

    .line 82
    .line 83
    if-eqz v1, :cond_3

    .line 84
    .line 85
    iget-object v0, p0, Lncb;->b:Ljava/lang/Object;

    .line 86
    .line 87
    move-object v1, v0

    .line 88
    check-cast v1, Ladci;

    .line 89
    .line 90
    :try_start_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 91
    .line 92
    .line 93
    goto :goto_3

    .line 94
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    iget-object p1, p0, Lncb;->b:Ljava/lang/Object;

    .line 98
    .line 99
    move-object v1, p1

    .line 100
    check-cast v1, Ladci;

    .line 101
    .line 102
    :try_start_3
    iget-object p1, p0, Lncb;->c:Ljava/lang/Object;

    .line 103
    .line 104
    iput-object v1, p0, Lncb;->b:Ljava/lang/Object;

    .line 105
    .line 106
    iput v2, p0, Lncb;->a:I

    .line 107
    .line 108
    invoke-interface {p1, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 112
    if-eq p1, v0, :cond_10

    .line 113
    .line 114
    :goto_3
    invoke-interface {v1}, Ladci;->jF()Lacwc;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    sget-object v0, Ladds;->d:Lcin;

    .line 119
    .line 120
    invoke-interface {p1, v0}, Lacwc;->get(Lacwb;)Lacwa;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    check-cast p1, Ladds;

    .line 125
    .line 126
    iget-object p0, p0, Lncb;->d:Ljava/lang/Object;

    .line 127
    .line 128
    monitor-enter p0

    .line 129
    :try_start_4
    move-object v0, p0

    .line 130
    check-cast v0, Lrnh;

    .line 131
    .line 132
    invoke-virtual {v0}, Lrnh;->f()Ladds;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    if-ne v0, p1, :cond_4

    .line 137
    .line 138
    move-object p1, p0

    .line 139
    check-cast p1, Lrnh;

    .line 140
    .line 141
    iput-object v4, p1, Lrnh;->b:Ladds;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 142
    .line 143
    :cond_4
    monitor-exit p0

    .line 144
    sget-object v0, Lactx;->a:Lactx;

    .line 145
    .line 146
    return-object v0

    .line 147
    :catchall_1
    move-exception v0

    .line 148
    move-object p1, v0

    .line 149
    invoke-interface {v1}, Ladci;->jF()Lacwc;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    sget-object v1, Ladds;->d:Lcin;

    .line 154
    .line 155
    invoke-interface {v0, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    check-cast v0, Ladds;

    .line 160
    .line 161
    iget-object p0, p0, Lncb;->d:Ljava/lang/Object;

    .line 162
    .line 163
    monitor-enter p0

    .line 164
    :try_start_5
    move-object v1, p0

    .line 165
    check-cast v1, Lrnh;

    .line 166
    .line 167
    invoke-virtual {v1}, Lrnh;->f()Ladds;

    .line 168
    .line 169
    .line 170
    move-result-object v1

    .line 171
    if-ne v1, v0, :cond_5

    .line 172
    .line 173
    move-object v0, p0

    .line 174
    check-cast v0, Lrnh;

    .line 175
    .line 176
    iput-object v4, v0, Lrnh;->b:Ladds;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 177
    .line 178
    goto :goto_4

    .line 179
    :catchall_2
    move-exception v0

    .line 180
    move-object p1, v0

    .line 181
    :cond_5
    :goto_4
    monitor-exit p0

    .line 182
    throw p1

    .line 183
    :cond_6
    sget-object v0, Lacwf;->a:Lacwf;

    .line 184
    .line 185
    iget v6, p0, Lncb;->a:I

    .line 186
    .line 187
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 188
    .line 189
    .line 190
    if-eqz v6, :cond_7

    .line 191
    .line 192
    if-ne v6, v2, :cond_9

    .line 193
    .line 194
    move-object v0, p1

    .line 195
    check-cast v0, Ljava/util/List;

    .line 196
    .line 197
    return-object v0

    .line 198
    :cond_7
    iget-object p1, p0, Lncb;->b:Ljava/lang/Object;

    .line 199
    .line 200
    check-cast p1, Ladci;

    .line 201
    .line 202
    iget-object v2, p0, Lncb;->d:Ljava/lang/Object;

    .line 203
    .line 204
    iget-object v6, p0, Lncb;->c:Ljava/lang/Object;

    .line 205
    .line 206
    new-instance v7, Ljava/util/ArrayList;

    .line 207
    .line 208
    const/16 v8, 0xa

    .line 209
    .line 210
    invoke-static {v2, v8}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 211
    .line 212
    .line 213
    move-result v8

    .line 214
    invoke-direct {v7, v8}, Ljava/util/ArrayList;-><init>(I)V

    .line 215
    .line 216
    .line 217
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 218
    .line 219
    .line 220
    move-result-object v2

    .line 221
    :goto_5
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 222
    .line 223
    .line 224
    move-result v8

    .line 225
    if-eqz v8, :cond_8

    .line 226
    .line 227
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 228
    .line 229
    .line 230
    move-result-object v8

    .line 231
    new-instance v9, Lwi;

    .line 232
    .line 233
    const/16 v10, 0x14

    .line 234
    .line 235
    invoke-direct {v9, v6, v8, v4, v10}, Lwi;-><init>(Lacxw;Ljava/lang/Object;Lacvx;I)V

    .line 236
    .line 237
    .line 238
    invoke-static {p1, v4, v3, v9, v5}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 239
    .line 240
    .line 241
    move-result-object v8

    .line 242
    invoke-interface {v7, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 243
    .line 244
    .line 245
    goto :goto_5

    .line 246
    :cond_8
    iput v1, p0, Lncb;->a:I

    .line 247
    .line 248
    invoke-static {v7, p0}, Lzyt;->d(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    move-result-object p1

    .line 252
    if-eq p1, v0, :cond_10

    .line 253
    .line 254
    :cond_9
    move-object v0, p1

    .line 255
    check-cast v0, Ljava/util/List;

    .line 256
    .line 257
    return-object v0

    .line 258
    :cond_a
    iget-object v0, p0, Lncb;->b:Ljava/lang/Object;

    .line 259
    .line 260
    move-object v5, v0

    .line 261
    check-cast v5, Ljava/util/List;

    .line 262
    .line 263
    sget-object v0, Lacwf;->a:Lacwf;

    .line 264
    .line 265
    iget v1, p0, Lncb;->a:I

    .line 266
    .line 267
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 268
    .line 269
    .line 270
    if-nez v1, :cond_b

    .line 271
    .line 272
    const/4 v9, 0x0

    .line 273
    const/16 v10, 0x3f

    .line 274
    .line 275
    const/4 v6, 0x0

    .line 276
    const/4 v7, 0x0

    .line 277
    const/4 v8, 0x0

    .line 278
    invoke-static/range {v5 .. v10}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    iget-object p1, p0, Lncb;->d:Ljava/lang/Object;

    .line 282
    .line 283
    check-cast p1, Lapd;

    .line 284
    .line 285
    iget-object v1, p1, Lapd;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 286
    .line 287
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 288
    .line 289
    .line 290
    move-result v1

    .line 291
    if-eqz v1, :cond_d

    .line 292
    .line 293
    iget-object v1, p0, Lncb;->c:Ljava/lang/Object;

    .line 294
    .line 295
    check-cast v1, Lacyu;

    .line 296
    .line 297
    iget-boolean v1, v1, Lacyu;->a:Z

    .line 298
    .line 299
    if-eqz v1, :cond_c

    .line 300
    .line 301
    const-string v1, "PipePresenceSrc"

    .line 302
    .line 303
    const-string v5, "Handling first camera set, triggering fresh query."

    .line 304
    .line 305
    invoke-static {v1, v5}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 306
    .line 307
    .line 308
    invoke-virtual {p1}, Lapd;->c()Lycb;

    .line 309
    .line 310
    .line 311
    move-result-object p1

    .line 312
    iput-object v4, p0, Lncb;->b:Ljava/lang/Object;

    .line 313
    .line 314
    iput v2, p0, Lncb;->a:I

    .line 315
    .line 316
    invoke-static {p1, p0}, Lbbc;->k(Lycb;Lacvx;)Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    move-result-object p1

    .line 320
    if-eq p1, v0, :cond_10

    .line 321
    .line 322
    :cond_b
    iget-object p0, p0, Lncb;->c:Ljava/lang/Object;

    .line 323
    .line 324
    check-cast p0, Lacyu;

    .line 325
    .line 326
    iput-boolean v3, p0, Lacyu;->a:Z

    .line 327
    .line 328
    goto :goto_6

    .line 329
    :cond_c
    invoke-virtual {p1, v5, v4}, Lapd;->a(Ljava/util/List;Ljava/lang/Throwable;)V

    .line 330
    .line 331
    .line 332
    goto :goto_6

    .line 333
    :cond_d
    new-instance p0, Ljava/lang/Integer;

    .line 334
    .line 335
    invoke-direct {p0, v3}, Ljava/lang/Integer;-><init>(I)V

    .line 336
    .line 337
    .line 338
    :goto_6
    sget-object v0, Lactx;->a:Lactx;

    .line 339
    .line 340
    goto :goto_7

    .line 341
    :cond_e
    sget-object v0, Lacwf;->a:Lacwf;

    .line 342
    .line 343
    iget v3, p0, Lncb;->a:I

    .line 344
    .line 345
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 346
    .line 347
    .line 348
    if-nez v3, :cond_f

    .line 349
    .line 350
    iget-object p1, p0, Lncb;->b:Ljava/lang/Object;

    .line 351
    .line 352
    check-cast p1, Llfc;

    .line 353
    .line 354
    if-eqz p1, :cond_13

    .line 355
    .line 356
    iget-object v3, p0, Lncb;->c:Ljava/lang/Object;

    .line 357
    .line 358
    invoke-static {v3}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 359
    .line 360
    .line 361
    move-result-object v3

    .line 362
    if-eqz v3, :cond_12

    .line 363
    .line 364
    new-instance v4, Llfe;

    .line 365
    .line 366
    invoke-direct {v4, p1, v3}, Llfe;-><init>(Llfc;Ljava/util/List;)V

    .line 367
    .line 368
    .line 369
    iget-object p1, p0, Lncb;->d:Ljava/lang/Object;

    .line 370
    .line 371
    check-cast p1, Lncc;

    .line 372
    .line 373
    iget-object p1, p1, Lncc;->b:Llfd;

    .line 374
    .line 375
    invoke-interface {p1, v4}, Llfd;->c(Llfe;)Lmgt;

    .line 376
    .line 377
    .line 378
    move-result-object p1

    .line 379
    iput v2, p0, Lncb;->a:I

    .line 380
    .line 381
    invoke-static {p1, p0}, Laeib;->j(Lmgt;Lacvx;)Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object p1

    .line 385
    if-eq p1, v0, :cond_10

    .line 386
    .line 387
    :cond_f
    move-object v0, p1

    .line 388
    check-cast v0, Ljava/lang/Integer;

    .line 389
    .line 390
    if-eqz v0, :cond_11

    .line 391
    .line 392
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 393
    .line 394
    .line 395
    move-result p0

    .line 396
    if-eq p0, v2, :cond_10

    .line 397
    .line 398
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 399
    .line 400
    .line 401
    move-result p0

    .line 402
    if-ne p0, v1, :cond_11

    .line 403
    .line 404
    :cond_10
    :goto_7
    return-object v0

    .line 405
    :cond_11
    new-instance p0, Lncj;

    .line 406
    .line 407
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 408
    .line 409
    .line 410
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 411
    .line 412
    .line 413
    move-result p1

    .line 414
    invoke-direct {p0, p1}, Lncj;-><init>(I)V

    .line 415
    .line 416
    .line 417
    throw p0

    .line 418
    :cond_12
    new-instance p0, Ljava/lang/NullPointerException;

    .line 419
    .line 420
    const-string p1, "Null capabilities"

    .line 421
    .line 422
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 423
    .line 424
    .line 425
    throw p0

    .line 426
    :cond_13
    new-instance p0, Ljava/lang/NullPointerException;

    .line 427
    .line 428
    const-string p1, "Null account"

    .line 429
    .line 430
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 431
    .line 432
    .line 433
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    iget v0, p0, Lncb;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    new-instance v0, Lncb;

    .line 15
    .line 16
    iget-object v1, p0, Lncb;->c:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object p0, p0, Lncb;->d:Ljava/lang/Object;

    .line 19
    .line 20
    const/4 v2, 0x4

    .line 21
    invoke-direct {v0, v1, p0, p2, v2}, Lncb;-><init>(Ladgs;Ljava/lang/Object;Lacvx;I)V

    .line 22
    .line 23
    .line 24
    iput-object p1, v0, Lncb;->b:Ljava/lang/Object;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance v0, Lncb;

    .line 28
    .line 29
    iget-object v2, p0, Lncb;->c:Ljava/lang/Object;

    .line 30
    .line 31
    iget-object p0, p0, Lncb;->d:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lrnh;

    .line 34
    .line 35
    invoke-direct {v0, v2, p0, p2, v1}, Lncb;-><init>(Lacxs;Lrnh;Lacvx;I)V

    .line 36
    .line 37
    .line 38
    iput-object p1, v0, Lncb;->b:Ljava/lang/Object;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    new-instance v0, Lncb;

    .line 42
    .line 43
    iget-object v2, p0, Lncb;->d:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object p0, p0, Lncb;->c:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-direct {v0, v2, p0, p2, v1}, Lncb;-><init>(Ljava/lang/Iterable;Lacxw;Lacvx;I)V

    .line 48
    .line 49
    .line 50
    iput-object p1, v0, Lncb;->b:Ljava/lang/Object;

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_2
    iget-object v0, p0, Lncb;->d:Ljava/lang/Object;

    .line 54
    .line 55
    iget-object p0, p0, Lncb;->c:Ljava/lang/Object;

    .line 56
    .line 57
    new-instance v2, Lncb;

    .line 58
    .line 59
    check-cast p0, Lacyu;

    .line 60
    .line 61
    check-cast v0, Lapd;

    .line 62
    .line 63
    invoke-direct {v2, v0, p0, p2, v1}, Lncb;-><init>(Lapd;Lacyu;Lacvx;I)V

    .line 64
    .line 65
    .line 66
    iput-object p1, v2, Lncb;->b:Ljava/lang/Object;

    .line 67
    .line 68
    move-object v0, v2

    .line 69
    goto :goto_0

    .line 70
    :cond_3
    iget-object v0, p0, Lncb;->c:Ljava/lang/Object;

    .line 71
    .line 72
    iget-object p0, p0, Lncb;->d:Ljava/lang/Object;

    .line 73
    .line 74
    new-instance v1, Lncb;

    .line 75
    .line 76
    check-cast p0, Lncc;

    .line 77
    .line 78
    check-cast v0, Ljava/lang/String;

    .line 79
    .line 80
    const/4 v2, 0x0

    .line 81
    invoke-direct {v1, v0, p0, p2, v2}, Lncb;-><init>(Ljava/lang/String;Lncc;Lacvx;I)V

    .line 82
    .line 83
    .line 84
    iput-object p1, v1, Lncb;->b:Ljava/lang/Object;

    .line 85
    .line 86
    move-object v0, v1

    .line 87
    :goto_0
    return-object v0
.end method
