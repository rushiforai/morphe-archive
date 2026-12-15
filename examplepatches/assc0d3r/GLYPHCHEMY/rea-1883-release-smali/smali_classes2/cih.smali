.class public final Lcih;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lahe;Lxg;Lacvx;I)V
    .locals 0

    .line 1
    iput p4, p0, Lcih;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lcih;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lcih;->b:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lcig;Lacxs;Lacvx;I)V
    .locals 0

    .line 12
    iput p4, p0, Lcih;->$cid:I

    iput-object p1, p0, Lcih;->b:Ljava/lang/Object;

    iput-object p2, p0, Lcih;->c:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lcig;Lacxs;Lacvx;I[B)V
    .locals 0

    .line 13
    iput p4, p0, Lcih;->$cid:I

    iput-object p1, p0, Lcih;->b:Ljava/lang/Object;

    iput-object p2, p0, Lcih;->c:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lgwo;Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;Lacvx;I)V
    .locals 0

    .line 14
    iput p4, p0, Lcih;->$cid:I

    iput-object p1, p0, Lcih;->b:Ljava/lang/Object;

    iput-object p2, p0, Lcih;->c:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ljcp;Lkxb;Lacvx;I)V
    .locals 0

    .line 15
    iput p4, p0, Lcih;->$cid:I

    iput-object p1, p0, Lcih;->b:Ljava/lang/Object;

    iput-object p2, p0, Lcih;->c:Ljava/lang/Object;

    const/4 p1, 0x1

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lcih;->$cid:I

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
    check-cast p1, Lacvx;

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    sget-object p1, Lactx;->a:Lactx;

    .line 21
    .line 22
    check-cast p0, Lcih;

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Lcih;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    check-cast p1, Lacvx;

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    sget-object p1, Lactx;->a:Lactx;

    .line 36
    .line 37
    check-cast p0, Lcih;

    .line 38
    .line 39
    invoke-virtual {p0, p1}, Lcih;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    check-cast p1, Lacvx;

    .line 45
    .line 46
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    sget-object p1, Lactx;->a:Lactx;

    .line 51
    .line 52
    check-cast p0, Lcih;

    .line 53
    .line 54
    invoke-virtual {p0, p1}, Lcih;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    goto :goto_0

    .line 59
    :cond_2
    check-cast p1, Lacvx;

    .line 60
    .line 61
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    sget-object p1, Lactx;->a:Lactx;

    .line 66
    .line 67
    check-cast p0, Lcih;

    .line 68
    .line 69
    invoke-virtual {p0, p1}, Lcih;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    goto :goto_0

    .line 74
    :cond_3
    check-cast p1, Lacvx;

    .line 75
    .line 76
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    sget-object p1, Lactx;->a:Lactx;

    .line 81
    .line 82
    check-cast p0, Lcih;

    .line 83
    .line 84
    invoke-virtual {p0, p1}, Lcih;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Lcih;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_8

    .line 5
    .line 6
    const/4 v2, 0x3

    .line 7
    if-eq v0, v1, :cond_5

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-eq v0, v3, :cond_4

    .line 11
    .line 12
    if-eq v0, v2, :cond_0

    .line 13
    .line 14
    sget-object v0, Lacwf;->a:Lacwf;

    .line 15
    .line 16
    iget v2, p0, Lcih;->a:I

    .line 17
    .line 18
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    if-nez v2, :cond_c

    .line 22
    .line 23
    iget-object p1, p0, Lcih;->b:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v2, p0, Lcih;->c:Ljava/lang/Object;

    .line 26
    .line 27
    iput v1, p0, Lcih;->a:I

    .line 28
    .line 29
    check-cast v2, Lkxb;

    .line 30
    .line 31
    check-cast p1, Ljcp;

    .line 32
    .line 33
    invoke-virtual {p1, v2, p0}, Ljcp;->a(Lkxb;Lacvx;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    if-ne p1, v0, :cond_c

    .line 38
    .line 39
    goto/16 :goto_2

    .line 40
    .line 41
    :cond_0
    sget-object v0, Lacwf;->a:Lacwf;

    .line 42
    .line 43
    iget v2, p0, Lcih;->a:I

    .line 44
    .line 45
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    if-eqz v2, :cond_1

    .line 49
    .line 50
    if-eq v2, v1, :cond_2

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    iget-object p1, p0, Lcih;->b:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p1, Lgwo;

    .line 56
    .line 57
    iget-object p1, p1, Lgwo;->a:Ljava/util/List;

    .line 58
    .line 59
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    if-nez v2, :cond_2

    .line 64
    .line 65
    iget-object v2, p0, Lcih;->c:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 68
    .line 69
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;->A()Lguw;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    iput v1, p0, Lcih;->a:I

    .line 74
    .line 75
    iget-object v4, v2, Lguw;->a:Lcig;

    .line 76
    .line 77
    new-instance v5, Ldnh;

    .line 78
    .line 79
    const/16 v6, 0xc

    .line 80
    .line 81
    invoke-direct {v5, v2, p1, v6}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    invoke-static {v4, v5, p0}, Lcii;->l(Lcig;Lacxs;Lacvx;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    if-eq p1, v0, :cond_a

    .line 89
    .line 90
    :cond_2
    iget-object p1, p0, Lcih;->b:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast p1, Lgwo;

    .line 93
    .line 94
    iget-object p1, p1, Lgwo;->b:Ljava/util/List;

    .line 95
    .line 96
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    if-nez v2, :cond_3

    .line 101
    .line 102
    iget-object v2, p0, Lcih;->c:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 105
    .line 106
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;->B()Lgvf;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    iput v3, p0, Lcih;->a:I

    .line 111
    .line 112
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 113
    .line 114
    .line 115
    iget-object v3, v2, Lgvf;->a:Ljava/lang/Object;

    .line 116
    .line 117
    new-instance v4, Ldnh;

    .line 118
    .line 119
    const/16 v5, 0xd

    .line 120
    .line 121
    invoke-direct {v4, v2, p1, v5}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 122
    .line 123
    .line 124
    check-cast v3, Lcig;

    .line 125
    .line 126
    const/4 p1, 0x0

    .line 127
    invoke-static {v3, p1, v1, v4, p0}, Lcii;->m(Lcig;ZZLacxs;Lacvx;)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    if-eq p0, v0, :cond_a

    .line 132
    .line 133
    :cond_3
    :goto_0
    sget-object p1, Lactx;->a:Lactx;

    .line 134
    .line 135
    return-object p1

    .line 136
    :cond_4
    sget-object v0, Lacwf;->a:Lacwf;

    .line 137
    .line 138
    iget v2, p0, Lcih;->a:I

    .line 139
    .line 140
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    if-nez v2, :cond_c

    .line 144
    .line 145
    iget-object p1, p0, Lcih;->b:Ljava/lang/Object;

    .line 146
    .line 147
    iget-object v5, p0, Lcih;->c:Ljava/lang/Object;

    .line 148
    .line 149
    new-instance v2, Lckb;

    .line 150
    .line 151
    move-object v3, p1

    .line 152
    check-cast v3, Lcig;

    .line 153
    .line 154
    const/4 v6, 0x1

    .line 155
    const/4 v7, 0x0

    .line 156
    const/4 v4, 0x0

    .line 157
    invoke-direct/range {v2 .. v7}, Lckb;-><init>(Lcig;Lacvx;Lacxs;I[B)V

    .line 158
    .line 159
    .line 160
    iput v1, p0, Lcih;->a:I

    .line 161
    .line 162
    invoke-virtual {v3, v2, p0}, Lcig;->y(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    if-ne p1, v0, :cond_c

    .line 167
    .line 168
    goto :goto_2

    .line 169
    :cond_5
    sget-object v0, Lacwf;->a:Lacwf;

    .line 170
    .line 171
    iget v3, p0, Lcih;->a:I

    .line 172
    .line 173
    const-string v4, "CXCP"

    .line 174
    .line 175
    if-eqz v3, :cond_6

    .line 176
    .line 177
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 178
    .line 179
    .line 180
    goto :goto_1

    .line 181
    :cond_6
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 182
    .line 183
    .line 184
    invoke-static {v4, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 185
    .line 186
    .line 187
    iget-object p1, p0, Lcih;->c:Ljava/lang/Object;

    .line 188
    .line 189
    if-eqz p1, :cond_7

    .line 190
    .line 191
    check-cast p1, Lahe;

    .line 192
    .line 193
    invoke-virtual {p1}, Lahe;->c()Ladco;

    .line 194
    .line 195
    .line 196
    move-result-object p1

    .line 197
    goto :goto_4

    .line 198
    :cond_7
    iget-object p1, p0, Lcih;->b:Ljava/lang/Object;

    .line 199
    .line 200
    :try_start_1
    check-cast p1, Lxg;

    .line 201
    .line 202
    iget-object p1, p1, Lxg;->d:Lsw;

    .line 203
    .line 204
    iput v1, p0, Lcih;->a:I

    .line 205
    .line 206
    invoke-virtual {p1, p0}, Lsw;->a(Lacvx;)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object p1

    .line 210
    if-eq p1, v0, :cond_a

    .line 211
    .line 212
    :goto_1
    check-cast p1, Ljava/lang/AutoCloseable;
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0

    .line 213
    .line 214
    :try_start_2
    move-object p0, p1

    .line 215
    check-cast p0, Lahe;

    .line 216
    .line 217
    invoke-virtual {p0}, Lahe;->c()Ladco;

    .line 218
    .line 219
    .line 220
    move-result-object p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 221
    const/4 v0, 0x0

    .line 222
    :try_start_3
    invoke-static {p1, v0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V
    :try_end_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_0

    .line 223
    .line 224
    .line 225
    move-object p1, p0

    .line 226
    goto :goto_4

    .line 227
    :catchall_0
    move-exception v0

    .line 228
    move-object p0, v0

    .line 229
    :try_start_4
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 230
    :catchall_1
    move-exception v0

    .line 231
    :try_start_5
    invoke-static {p1, p0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 232
    .line 233
    .line 234
    throw v0
    :try_end_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_5 .. :try_end_5} :catch_0

    .line 235
    :catch_0
    invoke-static {v4, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 236
    .line 237
    .line 238
    sget-object p1, Lxg;->j:Ladby;

    .line 239
    .line 240
    goto :goto_4

    .line 241
    :cond_8
    sget-object v0, Lacwf;->a:Lacwf;

    .line 242
    .line 243
    iget v2, p0, Lcih;->a:I

    .line 244
    .line 245
    if-eqz v2, :cond_9

    .line 246
    .line 247
    :try_start_6
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 248
    .line 249
    .line 250
    goto :goto_3

    .line 251
    :cond_9
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 252
    .line 253
    .line 254
    iget-object p1, p0, Lcih;->b:Ljava/lang/Object;

    .line 255
    .line 256
    check-cast p1, Lcig;

    .line 257
    .line 258
    invoke-virtual {p1}, Lcig;->o()V

    .line 259
    .line 260
    .line 261
    :try_start_7
    iget-object p1, p0, Lcih;->c:Ljava/lang/Object;

    .line 262
    .line 263
    iput v1, p0, Lcih;->a:I

    .line 264
    .line 265
    invoke-interface {p1, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object p1

    .line 269
    if-ne p1, v0, :cond_b

    .line 270
    .line 271
    :cond_a
    :goto_2
    move-object p1, v0

    .line 272
    goto :goto_4

    .line 273
    :cond_b
    :goto_3
    iget-object v0, p0, Lcih;->b:Ljava/lang/Object;

    .line 274
    .line 275
    check-cast v0, Lcig;

    .line 276
    .line 277
    invoke-virtual {v0}, Lcig;->s()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 278
    .line 279
    .line 280
    iget-object p0, p0, Lcih;->b:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast p0, Lcig;

    .line 283
    .line 284
    invoke-virtual {p0}, Lcig;->q()V

    .line 285
    .line 286
    .line 287
    :cond_c
    :goto_4
    return-object p1

    .line 288
    :catchall_2
    move-exception v0

    .line 289
    move-object p1, v0

    .line 290
    iget-object p0, p0, Lcih;->b:Ljava/lang/Object;

    .line 291
    .line 292
    check-cast p0, Lcig;

    .line 293
    .line 294
    invoke-virtual {p0}, Lcig;->q()V

    .line 295
    .line 296
    .line 297
    throw p1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 7

    .line 1
    iget v0, p0, Lcih;->$cid:I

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
    iget-object v1, p0, Lcih;->b:Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v2, 0x3

    .line 14
    if-eq v0, v2, :cond_0

    .line 15
    .line 16
    iget-object p0, p0, Lcih;->c:Ljava/lang/Object;

    .line 17
    .line 18
    new-instance v0, Lcih;

    .line 19
    .line 20
    check-cast p0, Lkxb;

    .line 21
    .line 22
    check-cast v1, Ljcp;

    .line 23
    .line 24
    const/4 v2, 0x4

    .line 25
    invoke-direct {v0, v1, p0, p1, v2}, Lcih;-><init>(Ljcp;Lkxb;Lacvx;I)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    iget-object p0, p0, Lcih;->c:Ljava/lang/Object;

    .line 30
    .line 31
    new-instance v0, Lcih;

    .line 32
    .line 33
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 34
    .line 35
    check-cast v1, Lgwo;

    .line 36
    .line 37
    invoke-direct {v0, v1, p0, p1, v2}, Lcih;-><init>(Lgwo;Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;Lacvx;I)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    iget-object v0, p0, Lcih;->b:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object v3, p0, Lcih;->c:Ljava/lang/Object;

    .line 44
    .line 45
    new-instance v1, Lcih;

    .line 46
    .line 47
    move-object v2, v0

    .line 48
    check-cast v2, Lcig;

    .line 49
    .line 50
    const/4 v5, 0x2

    .line 51
    const/4 v6, 0x0

    .line 52
    move-object v4, p1

    .line 53
    invoke-direct/range {v1 .. v6}, Lcih;-><init>(Lcig;Lacxs;Lacvx;I[B)V

    .line 54
    .line 55
    .line 56
    move-object v0, v1

    .line 57
    goto :goto_0

    .line 58
    :cond_2
    move-object v4, p1

    .line 59
    iget-object p1, p0, Lcih;->c:Ljava/lang/Object;

    .line 60
    .line 61
    iget-object p0, p0, Lcih;->b:Ljava/lang/Object;

    .line 62
    .line 63
    new-instance v0, Lcih;

    .line 64
    .line 65
    check-cast p0, Lxg;

    .line 66
    .line 67
    check-cast p1, Lahe;

    .line 68
    .line 69
    invoke-direct {v0, p1, p0, v4, v1}, Lcih;-><init>(Lahe;Lxg;Lacvx;I)V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_3
    move-object v4, p1

    .line 74
    iget-object p1, p0, Lcih;->b:Ljava/lang/Object;

    .line 75
    .line 76
    iget-object p0, p0, Lcih;->c:Ljava/lang/Object;

    .line 77
    .line 78
    new-instance v0, Lcih;

    .line 79
    .line 80
    check-cast p1, Lcig;

    .line 81
    .line 82
    const/4 v1, 0x0

    .line 83
    invoke-direct {v0, p1, p0, v4, v1}, Lcih;-><init>(Lcig;Lacxs;Lacvx;I)V

    .line 84
    .line 85
    .line 86
    :goto_0
    return-object v0
.end method
