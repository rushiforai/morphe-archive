.class public final Ljds;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhd;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ladhd;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladhd;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ljds;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ljds;->a:Ladhd;

    .line 4
    .line 5
    iput-object p2, p0, Ljds;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final jS(Ladhe;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Ljds;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_f

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_e

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_d

    .line 10
    .line 11
    const-string v3, "call to \'resume\' before \'invoke\' with coroutine"

    .line 12
    .line 13
    const/4 v4, 0x3

    .line 14
    const/high16 v5, -0x80000000

    .line 15
    .line 16
    if-eq v0, v4, :cond_6

    .line 17
    .line 18
    const/4 v6, 0x4

    .line 19
    if-eq v0, v6, :cond_5

    .line 20
    .line 21
    const/4 v2, 0x5

    .line 22
    if-eq v0, v2, :cond_0

    .line 23
    .line 24
    new-instance v0, Lacyx;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    sget-object v1, Ladke;->a:Ladme;

    .line 30
    .line 31
    iput-object v1, v0, Lacyx;->a:Ljava/lang/Object;

    .line 32
    .line 33
    iget-object v1, p0, Ljds;->b:Ljava/lang/Object;

    .line 34
    .line 35
    new-instance v2, Lsth;

    .line 36
    .line 37
    invoke-direct {v2, v0, v1, p1, v4}, Lsth;-><init>(Lacyx;Lacxx;Ladhe;I)V

    .line 38
    .line 39
    .line 40
    iget-object p0, p0, Ljds;->a:Ladhd;

    .line 41
    .line 42
    invoke-interface {p0, v2, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    sget-object p1, Lacwf;->a:Lacwf;

    .line 47
    .line 48
    if-eq p0, p1, :cond_10

    .line 49
    .line 50
    sget-object p0, Lactx;->a:Lactx;

    .line 51
    .line 52
    return-object p0

    .line 53
    :cond_0
    instance-of v0, p2, Ladhw;

    .line 54
    .line 55
    if-eqz v0, :cond_1

    .line 56
    .line 57
    move-object v0, p2

    .line 58
    check-cast v0, Ladhw;

    .line 59
    .line 60
    iget v4, v0, Ladhw;->b:I

    .line 61
    .line 62
    and-int v6, v4, v5

    .line 63
    .line 64
    if-eqz v6, :cond_1

    .line 65
    .line 66
    sub-int/2addr v4, v5

    .line 67
    iput v4, v0, Ladhw;->b:I

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    new-instance v0, Ladhw;

    .line 71
    .line 72
    invoke-direct {v0, p0, p2}, Ladhw;-><init>(Ljds;Lacvx;)V

    .line 73
    .line 74
    .line 75
    :goto_0
    iget-object p2, v0, Ladhw;->a:Ljava/lang/Object;

    .line 76
    .line 77
    sget-object v4, Lacwf;->a:Lacwf;

    .line 78
    .line 79
    iget v5, v0, Ladhw;->b:I

    .line 80
    .line 81
    if-eqz v5, :cond_3

    .line 82
    .line 83
    if-ne v5, v1, :cond_2

    .line 84
    .line 85
    iget-object p0, v0, Ladhw;->d:Ljdr;

    .line 86
    .line 87
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ladji; {:try_start_0 .. :try_end_0} :catch_0

    .line 88
    .line 89
    .line 90
    goto :goto_2

    .line 91
    :catch_0
    move-exception p1

    .line 92
    goto :goto_1

    .line 93
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 94
    .line 95
    invoke-direct {p0, v3}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    throw p0

    .line 99
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    iget-object p2, p0, Ljds;->a:Ladhd;

    .line 103
    .line 104
    iget-object p0, p0, Ljds;->b:Ljava/lang/Object;

    .line 105
    .line 106
    new-instance v3, Ljdr;

    .line 107
    .line 108
    invoke-direct {v3, p0, p1, v2}, Ljdr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 109
    .line 110
    .line 111
    :try_start_1
    iput-object v3, v0, Ladhw;->d:Ljdr;

    .line 112
    .line 113
    iput v1, v0, Ladhw;->b:I

    .line 114
    .line 115
    invoke-interface {p2, v3, v0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p0
    :try_end_1
    .catch Ladji; {:try_start_1 .. :try_end_1} :catch_1

    .line 119
    if-ne p0, v4, :cond_4

    .line 120
    .line 121
    goto/16 :goto_6

    .line 122
    .line 123
    :catch_1
    move-exception p0

    .line 124
    move-object p1, p0

    .line 125
    move-object p0, v3

    .line 126
    :goto_1
    invoke-static {p1, p0}, Lacyz;->v(Ladji;Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    invoke-interface {v0}, Lacvx;->dm()Lacwc;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    invoke-static {p0}, Lacyz;->D(Lacwc;)V

    .line 134
    .line 135
    .line 136
    :cond_4
    :goto_2
    sget-object p0, Lactx;->a:Lactx;

    .line 137
    .line 138
    return-object p0

    .line 139
    :cond_5
    new-instance v0, Lacyu;

    .line 140
    .line 141
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 142
    .line 143
    .line 144
    iget-object v1, p0, Ljds;->b:Ljava/lang/Object;

    .line 145
    .line 146
    new-instance v3, Lsth;

    .line 147
    .line 148
    invoke-direct {v3, v0, p1, v1, v2}, Lsth;-><init>(Lacyu;Ladhe;Lacxw;I)V

    .line 149
    .line 150
    .line 151
    iget-object p0, p0, Ljds;->a:Ladhd;

    .line 152
    .line 153
    invoke-interface {p0, v3, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    sget-object p1, Lacwf;->a:Lacwf;

    .line 158
    .line 159
    if-eq p0, p1, :cond_10

    .line 160
    .line 161
    sget-object p0, Lactx;->a:Lactx;

    .line 162
    .line 163
    return-object p0

    .line 164
    :cond_6
    instance-of v0, p2, Ladhn;

    .line 165
    .line 166
    if-eqz v0, :cond_7

    .line 167
    .line 168
    move-object v0, p2

    .line 169
    check-cast v0, Ladhn;

    .line 170
    .line 171
    iget v4, v0, Ladhn;->b:I

    .line 172
    .line 173
    and-int v6, v4, v5

    .line 174
    .line 175
    if-eqz v6, :cond_7

    .line 176
    .line 177
    sub-int/2addr v4, v5

    .line 178
    iput v4, v0, Ladhn;->b:I

    .line 179
    .line 180
    goto :goto_3

    .line 181
    :cond_7
    new-instance v0, Ladhn;

    .line 182
    .line 183
    invoke-direct {v0, p0, p2}, Ladhn;-><init>(Ljds;Lacvx;)V

    .line 184
    .line 185
    .line 186
    :goto_3
    iget-object p2, v0, Ladhn;->a:Ljava/lang/Object;

    .line 187
    .line 188
    sget-object v4, Lacwf;->a:Lacwf;

    .line 189
    .line 190
    iget v5, v0, Ladhn;->b:I

    .line 191
    .line 192
    if-eqz v5, :cond_a

    .line 193
    .line 194
    if-eq v5, v1, :cond_9

    .line 195
    .line 196
    if-ne v5, v2, :cond_8

    .line 197
    .line 198
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 199
    .line 200
    .line 201
    goto :goto_5

    .line 202
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 203
    .line 204
    invoke-direct {p0, v3}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 205
    .line 206
    .line 207
    throw p0

    .line 208
    :cond_9
    iget-object p1, v0, Ladhn;->c:Ljava/lang/Object;

    .line 209
    .line 210
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 211
    .line 212
    .line 213
    goto :goto_4

    .line 214
    :cond_a
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    iget-object p2, p0, Ljds;->a:Ladhd;

    .line 218
    .line 219
    iput-object p1, v0, Ladhn;->c:Ljava/lang/Object;

    .line 220
    .line 221
    iput v1, v0, Ladhn;->b:I

    .line 222
    .line 223
    invoke-static {p2, p1, v0}, Lacyo;->aJ(Ladhd;Ladhe;Lacvx;)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object p2

    .line 227
    if-eq p2, v4, :cond_c

    .line 228
    .line 229
    :goto_4
    check-cast p2, Ljava/lang/Throwable;

    .line 230
    .line 231
    if-eqz p2, :cond_b

    .line 232
    .line 233
    iget-object p0, p0, Ljds;->b:Ljava/lang/Object;

    .line 234
    .line 235
    const/4 v1, 0x0

    .line 236
    iput-object v1, v0, Ladhn;->c:Ljava/lang/Object;

    .line 237
    .line 238
    iput v2, v0, Ladhn;->b:I

    .line 239
    .line 240
    invoke-interface {p0, p1, p2, v0}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    if-eq p0, v4, :cond_c

    .line 245
    .line 246
    :cond_b
    :goto_5
    sget-object p0, Lactx;->a:Lactx;

    .line 247
    .line 248
    goto :goto_7

    .line 249
    :cond_c
    :goto_6
    move-object p0, v4

    .line 250
    goto :goto_7

    .line 251
    :cond_d
    iget-object v0, p0, Ljds;->b:Ljava/lang/Object;

    .line 252
    .line 253
    new-instance v1, Ljdr;

    .line 254
    .line 255
    invoke-direct {v1, p1, v0, v2}, Ljdr;-><init>(Ladhe;Ljava/lang/Object;I)V

    .line 256
    .line 257
    .line 258
    iget-object p0, p0, Ljds;->a:Ladhd;

    .line 259
    .line 260
    invoke-interface {p0, v1, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    sget-object p1, Lacwf;->a:Lacwf;

    .line 265
    .line 266
    if-eq p0, p1, :cond_10

    .line 267
    .line 268
    sget-object p0, Lactx;->a:Lactx;

    .line 269
    .line 270
    goto :goto_7

    .line 271
    :cond_e
    iget-object v0, p0, Ljds;->b:Ljava/lang/Object;

    .line 272
    .line 273
    new-instance v2, Ljdr;

    .line 274
    .line 275
    invoke-direct {v2, p1, v0, v1}, Ljdr;-><init>(Ladhe;Ljava/lang/Object;I)V

    .line 276
    .line 277
    .line 278
    iget-object p0, p0, Ljds;->a:Ladhd;

    .line 279
    .line 280
    invoke-interface {p0, v2, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    sget-object p1, Lacwf;->a:Lacwf;

    .line 285
    .line 286
    if-eq p0, p1, :cond_10

    .line 287
    .line 288
    sget-object p0, Lactx;->a:Lactx;

    .line 289
    .line 290
    goto :goto_7

    .line 291
    :cond_f
    iget-object v0, p0, Ljds;->b:Ljava/lang/Object;

    .line 292
    .line 293
    new-instance v1, Ljdr;

    .line 294
    .line 295
    const/4 v2, 0x0

    .line 296
    invoke-direct {v1, p1, v0, v2}, Ljdr;-><init>(Ladhe;Ljava/lang/Object;I)V

    .line 297
    .line 298
    .line 299
    iget-object p0, p0, Ljds;->a:Ladhd;

    .line 300
    .line 301
    invoke-interface {p0, v1, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    sget-object p1, Lacwf;->a:Lacwf;

    .line 306
    .line 307
    if-eq p0, p1, :cond_10

    .line 308
    .line 309
    sget-object p0, Lactx;->a:Lactx;

    .line 310
    .line 311
    :cond_10
    :goto_7
    return-object p0
.end method
