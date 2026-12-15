.class public final Ladhm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhd;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ladhd;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacxw;Ladhd;I)V
    .locals 0

    .line 1
    iput p3, p0, Ladhm;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ladhm;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Ladhm;->a:Ladhd;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Ladhd;Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p3, p0, Ladhm;->$cid:I

    iput-object p1, p0, Ladhm;->a:Ladhd;

    iput-object p2, p0, Ladhm;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final jS(Ladhe;Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Ladhm;->$cid:I

    .line 2
    .line 3
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x2

    .line 7
    const/high16 v4, -0x80000000

    .line 8
    .line 9
    const/4 v5, 0x1

    .line 10
    if-eqz v0, :cond_6

    .line 11
    .line 12
    if-eq v0, v5, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Ladhm;->b:Ljava/lang/Object;

    .line 15
    .line 16
    new-instance v1, Ladij;

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    invoke-direct {v1, p1, v0, v2}, Ladij;-><init>(Ladhe;Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Ladhm;->a:Ladhd;

    .line 23
    .line 24
    invoke-interface {p0, v1, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    sget-object p1, Lacwf;->a:Lacwf;

    .line 29
    .line 30
    if-eq p0, p1, :cond_c

    .line 31
    .line 32
    sget-object p0, Lactx;->a:Lactx;

    .line 33
    .line 34
    return-object p0

    .line 35
    :cond_0
    instance-of v0, p2, Ladhk;

    .line 36
    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    move-object v0, p2

    .line 40
    check-cast v0, Ladhk;

    .line 41
    .line 42
    iget v6, v0, Ladhk;->b:I

    .line 43
    .line 44
    and-int v7, v6, v4

    .line 45
    .line 46
    if-eqz v7, :cond_1

    .line 47
    .line 48
    sub-int/2addr v6, v4

    .line 49
    iput v6, v0, Ladhk;->b:I

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    new-instance v0, Ladhk;

    .line 53
    .line 54
    invoke-direct {v0, p0, p2}, Ladhk;-><init>(Ladhm;Lacvx;)V

    .line 55
    .line 56
    .line 57
    :goto_0
    iget-object p2, v0, Ladhk;->a:Ljava/lang/Object;

    .line 58
    .line 59
    sget-object v4, Lacwf;->a:Lacwf;

    .line 60
    .line 61
    iget v6, v0, Ladhk;->b:I

    .line 62
    .line 63
    const/4 v7, 0x3

    .line 64
    if-eqz v6, :cond_5

    .line 65
    .line 66
    if-eq v6, v5, :cond_4

    .line 67
    .line 68
    if-eq v6, v3, :cond_3

    .line 69
    .line 70
    if-ne v6, v7, :cond_2

    .line 71
    .line 72
    iget-object p0, v0, Ladhk;->c:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, Ladkf;

    .line 75
    .line 76
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 77
    .line 78
    .line 79
    goto :goto_2

    .line 80
    :catchall_0
    move-exception p1

    .line 81
    goto :goto_3

    .line 82
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 83
    .line 84
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    throw p0

    .line 88
    :cond_3
    iget-object p0, v0, Ladhk;->c:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast p0, Ljava/lang/Throwable;

    .line 91
    .line 92
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    goto :goto_4

    .line 96
    :cond_4
    iget-object p1, v0, Ladhk;->c:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast p1, Ladhe;

    .line 99
    .line 100
    :try_start_1
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 101
    .line 102
    .line 103
    goto :goto_1

    .line 104
    :cond_5
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    :try_start_2
    iget-object p2, p0, Ladhm;->a:Ladhd;

    .line 108
    .line 109
    iput-object p1, v0, Ladhk;->c:Ljava/lang/Object;

    .line 110
    .line 111
    iput v5, v0, Ladhk;->b:I

    .line 112
    .line 113
    invoke-interface {p2, p1, v0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object p2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 117
    if-eq p2, v4, :cond_b

    .line 118
    .line 119
    :goto_1
    new-instance p2, Ladkf;

    .line 120
    .line 121
    invoke-interface {v0}, Lacvx;->dm()Lacwc;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    invoke-direct {p2, p1, v1}, Ladkf;-><init>(Ladhe;Lacwc;)V

    .line 126
    .line 127
    .line 128
    :try_start_3
    iget-object p0, p0, Ladhm;->b:Ljava/lang/Object;

    .line 129
    .line 130
    iput-object p2, v0, Ladhk;->c:Ljava/lang/Object;

    .line 131
    .line 132
    iput v7, v0, Ladhk;->b:I

    .line 133
    .line 134
    invoke-interface {p0, p2, v2, v0}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 138
    if-eq p0, v4, :cond_b

    .line 139
    .line 140
    move-object p0, p2

    .line 141
    :goto_2
    invoke-virtual {p0}, Ladkf;->e()V

    .line 142
    .line 143
    .line 144
    sget-object p0, Lactx;->a:Lactx;

    .line 145
    .line 146
    return-object p0

    .line 147
    :catchall_1
    move-exception p0

    .line 148
    move-object p1, p0

    .line 149
    move-object p0, p2

    .line 150
    :goto_3
    invoke-virtual {p0}, Ladkf;->e()V

    .line 151
    .line 152
    .line 153
    throw p1

    .line 154
    :catchall_2
    move-exception p1

    .line 155
    new-instance p2, Ladjh;

    .line 156
    .line 157
    invoke-direct {p2, p1}, Ladjh;-><init>(Ljava/lang/Throwable;)V

    .line 158
    .line 159
    .line 160
    iget-object p0, p0, Ladhm;->b:Ljava/lang/Object;

    .line 161
    .line 162
    iput-object p1, v0, Ladhk;->c:Ljava/lang/Object;

    .line 163
    .line 164
    iput v3, v0, Ladhk;->b:I

    .line 165
    .line 166
    invoke-static {p2, p0, p1, v0}, Lacyo;->aK(Ladhe;Lacxx;Ljava/lang/Throwable;Lacvx;)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    if-eq p0, v4, :cond_b

    .line 171
    .line 172
    move-object p0, p1

    .line 173
    :goto_4
    throw p0

    .line 174
    :cond_6
    instance-of v0, p2, Ladhl;

    .line 175
    .line 176
    if-eqz v0, :cond_7

    .line 177
    .line 178
    move-object v0, p2

    .line 179
    check-cast v0, Ladhl;

    .line 180
    .line 181
    iget v6, v0, Ladhl;->b:I

    .line 182
    .line 183
    and-int v7, v6, v4

    .line 184
    .line 185
    if-eqz v7, :cond_7

    .line 186
    .line 187
    sub-int/2addr v6, v4

    .line 188
    iput v6, v0, Ladhl;->b:I

    .line 189
    .line 190
    goto :goto_5

    .line 191
    :cond_7
    new-instance v0, Ladhl;

    .line 192
    .line 193
    invoke-direct {v0, p0, p2}, Ladhl;-><init>(Ladhm;Lacvx;)V

    .line 194
    .line 195
    .line 196
    :goto_5
    iget-object p2, v0, Ladhl;->a:Ljava/lang/Object;

    .line 197
    .line 198
    sget-object v4, Lacwf;->a:Lacwf;

    .line 199
    .line 200
    iget v6, v0, Ladhl;->b:I

    .line 201
    .line 202
    if-eqz v6, :cond_a

    .line 203
    .line 204
    if-eq v6, v5, :cond_9

    .line 205
    .line 206
    if-ne v6, v3, :cond_8

    .line 207
    .line 208
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 209
    .line 210
    .line 211
    goto :goto_7

    .line 212
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 213
    .line 214
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    throw p0

    .line 218
    :cond_9
    iget-object p1, v0, Ladhl;->e:Ladkf;

    .line 219
    .line 220
    iget-object v1, v0, Ladhl;->d:Ljava/lang/Object;

    .line 221
    .line 222
    :try_start_4
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 223
    .line 224
    .line 225
    goto :goto_6

    .line 226
    :catchall_3
    move-exception p0

    .line 227
    goto :goto_9

    .line 228
    :cond_a
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    new-instance p2, Ladkf;

    .line 232
    .line 233
    invoke-interface {v0}, Lacvx;->dm()Lacwc;

    .line 234
    .line 235
    .line 236
    move-result-object v1

    .line 237
    invoke-direct {p2, p1, v1}, Ladkf;-><init>(Ladhe;Lacwc;)V

    .line 238
    .line 239
    .line 240
    :try_start_5
    iget-object v1, p0, Ladhm;->b:Ljava/lang/Object;

    .line 241
    .line 242
    iput-object p1, v0, Ladhl;->d:Ljava/lang/Object;

    .line 243
    .line 244
    iput-object p2, v0, Ladhl;->e:Ladkf;

    .line 245
    .line 246
    iput v5, v0, Ladhl;->b:I

    .line 247
    .line 248
    invoke-interface {v1, p2, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    move-result-object v1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 252
    if-eq v1, v4, :cond_b

    .line 253
    .line 254
    move-object v1, p1

    .line 255
    move-object p1, p2

    .line 256
    :goto_6
    invoke-virtual {p1}, Ladkf;->e()V

    .line 257
    .line 258
    .line 259
    iget-object p0, p0, Ladhm;->a:Ladhd;

    .line 260
    .line 261
    iput-object v2, v0, Ladhl;->d:Ljava/lang/Object;

    .line 262
    .line 263
    iput-object v2, v0, Ladhl;->e:Ladkf;

    .line 264
    .line 265
    iput v3, v0, Ladhl;->b:I

    .line 266
    .line 267
    invoke-interface {p0, v1, v0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    if-eq p0, v4, :cond_b

    .line 272
    .line 273
    :goto_7
    sget-object p0, Lactx;->a:Lactx;

    .line 274
    .line 275
    goto :goto_8

    .line 276
    :cond_b
    move-object p0, v4

    .line 277
    :cond_c
    :goto_8
    return-object p0

    .line 278
    :catchall_4
    move-exception p0

    .line 279
    move-object p1, p2

    .line 280
    :goto_9
    invoke-virtual {p1}, Ladkf;->e()V

    .line 281
    .line 282
    .line 283
    throw p0
.end method
