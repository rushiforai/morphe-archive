.class public final Lcix;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;

.field private synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lbua;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Lcix;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lcix;->b:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lcjd;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Lcix;->$cid:I

    iput-object p1, p0, Lcix;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lcjd;Lacvx;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lcix;->$cid:I

    iput-object p1, p0, Lcix;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lczl;Lacvx;I)V
    .locals 0

    .line 12
    iput p3, p0, Lcix;->$cid:I

    iput-object p1, p0, Lcix;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lncc;Lacvx;I)V
    .locals 0

    .line 13
    iput p3, p0, Lcix;->$cid:I

    iput-object p1, p0, Lcix;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lncc;Lacvx;I[B)V
    .locals 0

    .line 14
    iput p3, p0, Lcix;->$cid:I

    iput-object p1, p0, Lcix;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lcix;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    check-cast p1, Lnbs;

    .line 18
    .line 19
    check-cast p2, Lacvx;

    .line 20
    .line 21
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    sget-object p1, Lactx;->a:Lactx;

    .line 26
    .line 27
    check-cast p0, Lcix;

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lcix;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    check-cast p1, Lnbs;

    .line 35
    .line 36
    check-cast p2, Lacvx;

    .line 37
    .line 38
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    sget-object p1, Lactx;->a:Lactx;

    .line 43
    .line 44
    check-cast p0, Lcix;

    .line 45
    .line 46
    invoke-virtual {p0, p1}, Lcix;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :cond_1
    check-cast p1, Ladgp;

    .line 52
    .line 53
    check-cast p2, Lacvx;

    .line 54
    .line 55
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    sget-object p1, Lactx;->a:Lactx;

    .line 60
    .line 61
    check-cast p0, Lcix;

    .line 62
    .line 63
    invoke-virtual {p0, p1}, Lcix;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    goto :goto_0

    .line 68
    :cond_2
    check-cast p1, Lcjn;

    .line 69
    .line 70
    check-cast p2, Lacvx;

    .line 71
    .line 72
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    sget-object p1, Lactx;->a:Lactx;

    .line 77
    .line 78
    check-cast p0, Lcix;

    .line 79
    .line 80
    invoke-virtual {p0, p1}, Lcix;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    goto :goto_0

    .line 85
    :cond_3
    check-cast p1, Lvet;

    .line 86
    .line 87
    check-cast p2, Lacvx;

    .line 88
    .line 89
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    sget-object p1, Lactx;->a:Lactx;

    .line 94
    .line 95
    check-cast p0, Lcix;

    .line 96
    .line 97
    invoke-virtual {p0, p1}, Lcix;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    goto :goto_0

    .line 102
    :cond_4
    check-cast p1, Lcji;

    .line 103
    .line 104
    check-cast p2, Lacvx;

    .line 105
    .line 106
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    sget-object p1, Lactx;->a:Lactx;

    .line 111
    .line 112
    check-cast p0, Lcix;

    .line 113
    .line 114
    invoke-virtual {p0, p1}, Lcix;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Lcix;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_10

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eq v0, v1, :cond_d

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    const/4 v4, 0x0

    .line 11
    if-eq v0, v3, :cond_9

    .line 12
    .line 13
    const/4 v3, 0x3

    .line 14
    if-eq v0, v3, :cond_5

    .line 15
    .line 16
    const/4 v2, 0x4

    .line 17
    if-eq v0, v2, :cond_2

    .line 18
    .line 19
    sget-object v0, Lacwf;->a:Lacwf;

    .line 20
    .line 21
    iget v2, p0, Lcix;->a:I

    .line 22
    .line 23
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    if-nez v2, :cond_0

    .line 27
    .line 28
    iget-object p1, p0, Lcix;->c:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p1, Lnbs;

    .line 31
    .line 32
    invoke-virtual {p1}, Lnbs;->b()Ljava/lang/Boolean;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 37
    .line 38
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    if-nez v2, :cond_1

    .line 43
    .line 44
    iget-object v2, p0, Lcix;->b:Ljava/lang/Object;

    .line 45
    .line 46
    iget-object p1, p1, Lnbs;->a:Ljava/util/List;

    .line 47
    .line 48
    sget-object v3, Lyzb;->a:Lyyz;

    .line 49
    .line 50
    iget-object v3, v3, Lyyz;->a:Ljava/lang/String;

    .line 51
    .line 52
    iput v1, p0, Lcix;->a:I

    .line 53
    .line 54
    check-cast v2, Lncc;

    .line 55
    .line 56
    invoke-virtual {v2, p1, v3, p0}, Lncc;->e(Ljava/util/List;Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    if-eq p1, v0, :cond_11

    .line 61
    .line 62
    :cond_0
    check-cast p1, Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 65
    .line 66
    .line 67
    move-result v4

    .line 68
    :cond_1
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    return-object p1

    .line 73
    :cond_2
    sget-object v0, Lacwf;->a:Lacwf;

    .line 74
    .line 75
    iget v2, p0, Lcix;->a:I

    .line 76
    .line 77
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    if-nez v2, :cond_3

    .line 81
    .line 82
    iget-object p1, p0, Lcix;->c:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast p1, Lnbs;

    .line 85
    .line 86
    invoke-virtual {p1}, Lnbs;->b()Ljava/lang/Boolean;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 91
    .line 92
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result v2

    .line 96
    if-nez v2, :cond_4

    .line 97
    .line 98
    iget-object v2, p0, Lcix;->b:Ljava/lang/Object;

    .line 99
    .line 100
    iget-object p1, p1, Lnbs;->a:Ljava/util/List;

    .line 101
    .line 102
    sget-object v3, Lyza;->a:Lyyz;

    .line 103
    .line 104
    iget-object v3, v3, Lyyz;->a:Ljava/lang/String;

    .line 105
    .line 106
    iput v1, p0, Lcix;->a:I

    .line 107
    .line 108
    check-cast v2, Lncc;

    .line 109
    .line 110
    invoke-virtual {v2, p1, v3, p0}, Lncc;->e(Ljava/util/List;Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    if-eq p1, v0, :cond_11

    .line 115
    .line 116
    :cond_3
    check-cast p1, Ljava/lang/Boolean;

    .line 117
    .line 118
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 119
    .line 120
    .line 121
    move-result v4

    .line 122
    :cond_4
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    return-object p1

    .line 127
    :cond_5
    iget-object v0, p0, Lcix;->c:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast v0, Ladgp;

    .line 130
    .line 131
    sget-object v3, Lacwf;->a:Lacwf;

    .line 132
    .line 133
    iget v5, p0, Lcix;->a:I

    .line 134
    .line 135
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    if-nez v5, :cond_8

    .line 139
    .line 140
    iget-object p1, p0, Lcix;->b:Ljava/lang/Object;

    .line 141
    .line 142
    new-instance v5, Lihy;

    .line 143
    .line 144
    check-cast p1, Lczl;

    .line 145
    .line 146
    invoke-direct {v5, p1, v0}, Lihy;-><init>(Lczl;Ladgp;)V

    .line 147
    .line 148
    .line 149
    iget-object p1, p1, Lczl;->a:Ldab;

    .line 150
    .line 151
    iget-object v6, p1, Ldab;->b:Ljava/lang/Object;

    .line 152
    .line 153
    monitor-enter v6

    .line 154
    :try_start_0
    iget-object v7, p1, Ldab;->c:Ljava/util/LinkedHashSet;

    .line 155
    .line 156
    invoke-virtual {v7, v5}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 157
    .line 158
    .line 159
    move-result v8

    .line 160
    if-eqz v8, :cond_7

    .line 161
    .line 162
    invoke-virtual {v7}, Ljava/util/LinkedHashSet;->size()I

    .line 163
    .line 164
    .line 165
    move-result v7

    .line 166
    if-ne v7, v1, :cond_6

    .line 167
    .line 168
    invoke-virtual {p1}, Ldab;->b()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v7

    .line 172
    iput-object v7, p1, Ldab;->d:Ljava/lang/Object;

    .line 173
    .line 174
    invoke-static {}, Lcvy;->b()V

    .line 175
    .line 176
    .line 177
    sget v7, Ldac;->a:I

    .line 178
    .line 179
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 180
    .line 181
    .line 182
    move-result-object v7

    .line 183
    invoke-virtual {v7}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 184
    .line 185
    .line 186
    iget-object v7, p1, Ldab;->d:Ljava/lang/Object;

    .line 187
    .line 188
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    invoke-virtual {p1}, Ldab;->d()V

    .line 192
    .line 193
    .line 194
    :cond_6
    iget-object p1, p1, Ldab;->d:Ljava/lang/Object;

    .line 195
    .line 196
    invoke-virtual {v5, p1}, Lihy;->b(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 197
    .line 198
    .line 199
    :cond_7
    monitor-exit v6

    .line 200
    iget-object p1, p0, Lcix;->b:Ljava/lang/Object;

    .line 201
    .line 202
    new-instance v6, Lczk;

    .line 203
    .line 204
    invoke-direct {v6, p1, v5, v4}, Lczk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 205
    .line 206
    .line 207
    iput-object v2, p0, Lcix;->c:Ljava/lang/Object;

    .line 208
    .line 209
    iput v1, p0, Lcix;->a:I

    .line 210
    .line 211
    invoke-static {v0, v6, p0}, Ladzx;->A(Ladgp;Lacxh;Lacvx;)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    if-eq p0, v3, :cond_e

    .line 216
    .line 217
    :cond_8
    sget-object p1, Lactx;->a:Lactx;

    .line 218
    .line 219
    return-object p1

    .line 220
    :catchall_0
    move-exception p0

    .line 221
    monitor-exit v6

    .line 222
    throw p0

    .line 223
    :cond_9
    sget-object v0, Lacwf;->a:Lacwf;

    .line 224
    .line 225
    iget v5, p0, Lcix;->a:I

    .line 226
    .line 227
    if-eqz v5, :cond_b

    .line 228
    .line 229
    if-eq v5, v1, :cond_a

    .line 230
    .line 231
    :try_start_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Landroid/database/SQLException; {:try_start_1 .. :try_end_1} :catch_0

    .line 232
    .line 233
    .line 234
    goto :goto_1

    .line 235
    :cond_a
    iget-object v1, p0, Lcix;->c:Ljava/lang/Object;

    .line 236
    .line 237
    check-cast v1, Lcjn;

    .line 238
    .line 239
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 240
    .line 241
    .line 242
    goto :goto_0

    .line 243
    :cond_b
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 244
    .line 245
    .line 246
    iget-object p1, p0, Lcix;->c:Ljava/lang/Object;

    .line 247
    .line 248
    check-cast p1, Lcjn;

    .line 249
    .line 250
    iput-object p1, p0, Lcix;->c:Ljava/lang/Object;

    .line 251
    .line 252
    iput v1, p0, Lcix;->a:I

    .line 253
    .line 254
    invoke-virtual {p1}, Lcjn;->e()Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v1

    .line 258
    if-eq v1, v0, :cond_11

    .line 259
    .line 260
    move-object v9, v1

    .line 261
    move-object v1, p1

    .line 262
    move-object p1, v9

    .line 263
    :goto_0
    check-cast p1, Ljava/lang/Boolean;

    .line 264
    .line 265
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 266
    .line 267
    .line 268
    move-result p1

    .line 269
    if-eqz p1, :cond_c

    .line 270
    .line 271
    sget-object p1, Lacuq;->a:Lacuq;

    .line 272
    .line 273
    goto :goto_2

    .line 274
    :cond_c
    :try_start_2
    sget-object p1, Lciq;->b:Lciq;

    .line 275
    .line 276
    new-instance v5, Lcix;

    .line 277
    .line 278
    iget-object v6, p0, Lcix;->b:Ljava/lang/Object;

    .line 279
    .line 280
    check-cast v6, Lcjd;

    .line 281
    .line 282
    invoke-direct {v5, v6, v2, v4}, Lcix;-><init>(Lcjd;Lacvx;I)V

    .line 283
    .line 284
    .line 285
    iput-object v2, p0, Lcix;->c:Ljava/lang/Object;

    .line 286
    .line 287
    iput v3, p0, Lcix;->a:I

    .line 288
    .line 289
    invoke-virtual {v1, p1, v5, p0}, Lcjn;->d(Lciq;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 290
    .line 291
    .line 292
    move-result-object p1

    .line 293
    if-eq p1, v0, :cond_11

    .line 294
    .line 295
    :goto_1
    check-cast p1, Ljava/util/Set;
    :try_end_2
    .catch Landroid/database/SQLException; {:try_start_2 .. :try_end_2} :catch_0

    .line 296
    .line 297
    goto :goto_2

    .line 298
    :catch_0
    sget-object p1, Lacuq;->a:Lacuq;

    .line 299
    .line 300
    goto :goto_2

    .line 301
    :cond_d
    iget-object v0, p0, Lcix;->c:Ljava/lang/Object;

    .line 302
    .line 303
    check-cast v0, Lvet;

    .line 304
    .line 305
    sget-object v3, Lacwf;->a:Lacwf;

    .line 306
    .line 307
    iget v4, p0, Lcix;->a:I

    .line 308
    .line 309
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 310
    .line 311
    .line 312
    if-nez v4, :cond_f

    .line 313
    .line 314
    iget-object p1, p0, Lcix;->b:Ljava/lang/Object;

    .line 315
    .line 316
    iput-object v2, p0, Lcix;->c:Ljava/lang/Object;

    .line 317
    .line 318
    iput v1, p0, Lcix;->a:I

    .line 319
    .line 320
    check-cast p1, Lbua;

    .line 321
    .line 322
    invoke-virtual {p1, v0, p0}, Lbua;->n(Lvet;Lacvx;)Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object p0

    .line 326
    if-ne p0, v3, :cond_f

    .line 327
    .line 328
    :cond_e
    move-object p1, v3

    .line 329
    goto :goto_2

    .line 330
    :cond_f
    sget-object p1, Lactx;->a:Lactx;

    .line 331
    .line 332
    goto :goto_2

    .line 333
    :cond_10
    sget-object v0, Lacwf;->a:Lacwf;

    .line 334
    .line 335
    iget v2, p0, Lcix;->a:I

    .line 336
    .line 337
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 338
    .line 339
    .line 340
    if-nez v2, :cond_12

    .line 341
    .line 342
    iget-object p1, p0, Lcix;->c:Ljava/lang/Object;

    .line 343
    .line 344
    check-cast p1, Lcji;

    .line 345
    .line 346
    iget-object v2, p0, Lcix;->b:Ljava/lang/Object;

    .line 347
    .line 348
    iput v1, p0, Lcix;->a:I

    .line 349
    .line 350
    check-cast v2, Lcjd;

    .line 351
    .line 352
    invoke-virtual {v2, p1, p0}, Lcjd;->a(Lchx;Lacvx;)Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    move-result-object p1

    .line 356
    if-ne p1, v0, :cond_12

    .line 357
    .line 358
    :cond_11
    move-object p1, v0

    .line 359
    :cond_12
    :goto_2
    return-object p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    iget v0, p0, Lcix;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    const/4 v2, 0x2

    .line 10
    if-eq v0, v2, :cond_2

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    if-eq v0, v2, :cond_1

    .line 14
    .line 15
    iget-object p0, p0, Lcix;->b:Ljava/lang/Object;

    .line 16
    .line 17
    const/4 v2, 0x4

    .line 18
    if-eq v0, v2, :cond_0

    .line 19
    .line 20
    new-instance v0, Lcix;

    .line 21
    .line 22
    check-cast p0, Lncc;

    .line 23
    .line 24
    const/4 v2, 0x5

    .line 25
    invoke-direct {v0, p0, p2, v2, v1}, Lcix;-><init>(Lncc;Lacvx;I[B)V

    .line 26
    .line 27
    .line 28
    iput-object p1, v0, Lcix;->c:Ljava/lang/Object;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    new-instance v0, Lcix;

    .line 32
    .line 33
    check-cast p0, Lncc;

    .line 34
    .line 35
    invoke-direct {v0, p0, p2, v2}, Lcix;-><init>(Lncc;Lacvx;I)V

    .line 36
    .line 37
    .line 38
    iput-object p1, v0, Lcix;->c:Ljava/lang/Object;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    iget-object p0, p0, Lcix;->b:Ljava/lang/Object;

    .line 42
    .line 43
    new-instance v0, Lcix;

    .line 44
    .line 45
    check-cast p0, Lczl;

    .line 46
    .line 47
    invoke-direct {v0, p0, p2, v2}, Lcix;-><init>(Lczl;Lacvx;I)V

    .line 48
    .line 49
    .line 50
    iput-object p1, v0, Lcix;->c:Ljava/lang/Object;

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_2
    iget-object p0, p0, Lcix;->b:Ljava/lang/Object;

    .line 54
    .line 55
    new-instance v0, Lcix;

    .line 56
    .line 57
    check-cast p0, Lcjd;

    .line 58
    .line 59
    invoke-direct {v0, p0, p2, v2, v1}, Lcix;-><init>(Lcjd;Lacvx;I[B)V

    .line 60
    .line 61
    .line 62
    iput-object p1, v0, Lcix;->c:Ljava/lang/Object;

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_3
    iget-object p0, p0, Lcix;->b:Ljava/lang/Object;

    .line 66
    .line 67
    new-instance v0, Lcix;

    .line 68
    .line 69
    check-cast p0, Lbua;

    .line 70
    .line 71
    invoke-direct {v0, p0, p2, v1}, Lcix;-><init>(Lbua;Lacvx;I)V

    .line 72
    .line 73
    .line 74
    iput-object p1, v0, Lcix;->c:Ljava/lang/Object;

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_4
    iget-object p0, p0, Lcix;->b:Ljava/lang/Object;

    .line 78
    .line 79
    new-instance v0, Lcix;

    .line 80
    .line 81
    check-cast p0, Lcjd;

    .line 82
    .line 83
    const/4 v1, 0x0

    .line 84
    invoke-direct {v0, p0, p2, v1}, Lcix;-><init>(Lcjd;Lacvx;I)V

    .line 85
    .line 86
    .line 87
    iput-object p1, v0, Lcix;->c:Ljava/lang/Object;

    .line 88
    .line 89
    :goto_0
    return-object v0
.end method
