.class public final synthetic Lfun;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lfiu;Lpfg;Lpgo;I)V
    .locals 0

    .line 1
    iput p4, p0, Lfun;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfun;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfun;->a:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lfun;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p4, p0, Lfun;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfun;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfun;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfun;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p4, p0, Lfun;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfun;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfun;->c:Ljava/lang/Object;

    iput-object p3, p0, Lfun;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Lfun;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    :goto_0
    return-object p0

    .line 71
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Lfun;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Labpf;

    .line 10
    .line 11
    iget-object v0, p1, Labpf;->f:Labny;

    .line 12
    .line 13
    iget-object v1, p0, Lfun;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v1, Ljava/lang/Enum;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Labny;->compareTo(Ljava/lang/Enum;)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-ltz v0, :cond_c

    .line 22
    .line 23
    iget-object p0, p0, Lfun;->c:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Labpe;

    .line 26
    .line 27
    iget-object p0, p0, Labpe;->j:Ljava/util/function/Function;

    .line 28
    .line 29
    goto/16 :goto_a

    .line 30
    .line 31
    :pswitch_0
    check-cast p1, Labpf;

    .line 32
    .line 33
    iget-object v0, p1, Labpf;->f:Labny;

    .line 34
    .line 35
    iget-object v1, p0, Lfun;->b:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast v1, Ljava/lang/Enum;

    .line 38
    .line 39
    invoke-virtual {v0, v1}, Labny;->compareTo(Ljava/lang/Enum;)I

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-ltz v0, :cond_0

    .line 44
    .line 45
    iget-object p0, p0, Lfun;->c:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Labpe;

    .line 48
    .line 49
    iget-object p0, p0, Labpe;->i:Ljava/util/function/Function;

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    iget-object p0, p0, Lfun;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Labpd;

    .line 55
    .line 56
    iget-object p0, p0, Labpd;->i:Ljava/util/function/Function;

    .line 57
    .line 58
    :goto_0
    if-eqz p0, :cond_d

    .line 59
    .line 60
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    move-object v2, p0

    .line 65
    check-cast v2, Labph;

    .line 66
    .line 67
    return-object v2

    .line 68
    :pswitch_1
    check-cast p1, Labpf;

    .line 69
    .line 70
    iget-object v0, p1, Labpf;->f:Labny;

    .line 71
    .line 72
    iget-object v1, p0, Lfun;->b:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v1, Ljava/lang/Enum;

    .line 75
    .line 76
    invoke-virtual {v0, v1}, Labny;->compareTo(Ljava/lang/Enum;)I

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    if-ltz v0, :cond_1

    .line 81
    .line 82
    iget-object p0, p0, Lfun;->c:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast p0, Labpe;

    .line 85
    .line 86
    iget-object p0, p0, Labpe;->h:Ljava/util/function/Function;

    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_1
    iget-object p0, p0, Lfun;->a:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, Labpd;

    .line 92
    .line 93
    iget-object p0, p0, Labpd;->h:Ljava/util/function/Function;

    .line 94
    .line 95
    :goto_1
    if-eqz p0, :cond_d

    .line 96
    .line 97
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    move-object v2, p0

    .line 102
    check-cast v2, Labpb;

    .line 103
    .line 104
    return-object v2

    .line 105
    :pswitch_2
    check-cast p1, Labpf;

    .line 106
    .line 107
    iget-object v0, p1, Labpf;->f:Labny;

    .line 108
    .line 109
    iget-object v1, p0, Lfun;->b:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast v1, Ljava/lang/Enum;

    .line 112
    .line 113
    invoke-virtual {v0, v1}, Labny;->compareTo(Ljava/lang/Enum;)I

    .line 114
    .line 115
    .line 116
    move-result v0

    .line 117
    if-ltz v0, :cond_2

    .line 118
    .line 119
    iget-object p0, p0, Lfun;->c:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast p0, Labpe;

    .line 122
    .line 123
    iget-object p0, p0, Labpe;->g:Ljava/util/function/Function;

    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_2
    iget-object p0, p0, Lfun;->a:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast p0, Labpd;

    .line 129
    .line 130
    iget-object p0, p0, Labpd;->g:Ljava/util/function/Function;

    .line 131
    .line 132
    :goto_2
    if-eqz p0, :cond_d

    .line 133
    .line 134
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    move-object v2, p0

    .line 139
    check-cast v2, Labpe;

    .line 140
    .line 141
    return-object v2

    .line 142
    :pswitch_3
    check-cast p1, Labpf;

    .line 143
    .line 144
    iget-object v0, p1, Labpf;->f:Labny;

    .line 145
    .line 146
    iget-object v1, p0, Lfun;->b:Ljava/lang/Object;

    .line 147
    .line 148
    check-cast v1, Ljava/lang/Enum;

    .line 149
    .line 150
    invoke-virtual {v0, v1}, Labny;->compareTo(Ljava/lang/Enum;)I

    .line 151
    .line 152
    .line 153
    move-result v0

    .line 154
    if-ltz v0, :cond_3

    .line 155
    .line 156
    iget-object p0, p0, Lfun;->c:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast p0, Labpe;

    .line 159
    .line 160
    iget-object p0, p0, Labpe;->f:Ljava/util/function/Function;

    .line 161
    .line 162
    goto :goto_3

    .line 163
    :cond_3
    iget-object p0, p0, Lfun;->a:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast p0, Labpd;

    .line 166
    .line 167
    iget-object p0, p0, Labpd;->f:Ljava/util/function/Function;

    .line 168
    .line 169
    :goto_3
    if-eqz p0, :cond_d

    .line 170
    .line 171
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    move-object v2, p0

    .line 176
    check-cast v2, Labpe;

    .line 177
    .line 178
    return-object v2

    .line 179
    :pswitch_4
    check-cast p1, Labpf;

    .line 180
    .line 181
    iget-object v0, p1, Labpf;->f:Labny;

    .line 182
    .line 183
    iget-object v1, p0, Lfun;->b:Ljava/lang/Object;

    .line 184
    .line 185
    check-cast v1, Ljava/lang/Enum;

    .line 186
    .line 187
    invoke-virtual {v0, v1}, Labny;->compareTo(Ljava/lang/Enum;)I

    .line 188
    .line 189
    .line 190
    move-result v0

    .line 191
    if-ltz v0, :cond_4

    .line 192
    .line 193
    iget-object p0, p0, Lfun;->c:Ljava/lang/Object;

    .line 194
    .line 195
    check-cast p0, Labpe;

    .line 196
    .line 197
    iget-object p0, p0, Labpe;->e:Ljava/util/function/Function;

    .line 198
    .line 199
    goto :goto_4

    .line 200
    :cond_4
    iget-object p0, p0, Lfun;->a:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast p0, Labpd;

    .line 203
    .line 204
    iget-object p0, p0, Labpd;->e:Ljava/util/function/Function;

    .line 205
    .line 206
    :goto_4
    if-eqz p0, :cond_5

    .line 207
    .line 208
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    check-cast p0, Ljava/lang/Double;

    .line 213
    .line 214
    invoke-virtual {p0}, Ljava/lang/Double;->doubleValue()D

    .line 215
    .line 216
    .line 217
    move-result-wide p0

    .line 218
    goto :goto_5

    .line 219
    :cond_5
    const-wide/high16 p0, 0x3ff0000000000000L    # 1.0

    .line 220
    .line 221
    :goto_5
    invoke-static {p0, p1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    return-object v2

    .line 226
    :pswitch_5
    check-cast p1, Labpf;

    .line 227
    .line 228
    iget-object v0, p1, Labpf;->f:Labny;

    .line 229
    .line 230
    iget-object v1, p0, Lfun;->b:Ljava/lang/Object;

    .line 231
    .line 232
    check-cast v1, Ljava/lang/Enum;

    .line 233
    .line 234
    invoke-virtual {v0, v1}, Labny;->compareTo(Ljava/lang/Enum;)I

    .line 235
    .line 236
    .line 237
    move-result v0

    .line 238
    if-ltz v0, :cond_6

    .line 239
    .line 240
    iget-object p0, p0, Lfun;->c:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast p0, Labpe;

    .line 243
    .line 244
    iget-object p0, p0, Labpe;->c:Ljava/util/function/Function;

    .line 245
    .line 246
    goto :goto_6

    .line 247
    :cond_6
    iget-object p0, p0, Lfun;->a:Ljava/lang/Object;

    .line 248
    .line 249
    check-cast p0, Labpd;

    .line 250
    .line 251
    iget-object p0, p0, Labpd;->c:Ljava/util/function/Function;

    .line 252
    .line 253
    :goto_6
    if-eqz p0, :cond_d

    .line 254
    .line 255
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    move-object v2, p0

    .line 260
    check-cast v2, Ljava/lang/Double;

    .line 261
    .line 262
    return-object v2

    .line 263
    :pswitch_6
    check-cast p1, Labpf;

    .line 264
    .line 265
    iget-object v0, p1, Labpf;->f:Labny;

    .line 266
    .line 267
    iget-object v1, p0, Lfun;->b:Ljava/lang/Object;

    .line 268
    .line 269
    check-cast v1, Ljava/lang/Enum;

    .line 270
    .line 271
    invoke-virtual {v0, v1}, Labny;->compareTo(Ljava/lang/Enum;)I

    .line 272
    .line 273
    .line 274
    move-result v0

    .line 275
    if-ltz v0, :cond_7

    .line 276
    .line 277
    iget-object p0, p0, Lfun;->c:Ljava/lang/Object;

    .line 278
    .line 279
    check-cast p0, Labpe;

    .line 280
    .line 281
    iget-object p0, p0, Labpe;->b:Ljava/util/function/Function;

    .line 282
    .line 283
    goto :goto_7

    .line 284
    :cond_7
    iget-object p0, p0, Lfun;->a:Ljava/lang/Object;

    .line 285
    .line 286
    check-cast p0, Labpd;

    .line 287
    .line 288
    iget-object p0, p0, Labpd;->b:Ljava/util/function/Function;

    .line 289
    .line 290
    :goto_7
    if-eqz p0, :cond_d

    .line 291
    .line 292
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    move-object v2, p0

    .line 297
    check-cast v2, Labpm;

    .line 298
    .line 299
    return-object v2

    .line 300
    :pswitch_7
    check-cast p1, Ljava/lang/String;

    .line 301
    .line 302
    iget-object v0, p0, Lfun;->b:Ljava/lang/Object;

    .line 303
    .line 304
    sget-object v1, Losv;->a:Lxhg;

    .line 305
    .line 306
    invoke-static {}, Lovv;->a()Lovt;

    .line 307
    .line 308
    .line 309
    move-result-object v1

    .line 310
    invoke-virtual {v1, p1}, Lovt;->i(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    invoke-static {v0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 314
    .line 315
    .line 316
    move-result-object p1

    .line 317
    invoke-virtual {v1, p1}, Lovt;->k(Lj$/util/Optional;)V

    .line 318
    .line 319
    .line 320
    iget-object p1, p0, Lfun;->c:Ljava/lang/Object;

    .line 321
    .line 322
    check-cast p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 323
    .line 324
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 325
    .line 326
    .line 327
    move-result p1

    .line 328
    invoke-virtual {v1, p1}, Lovt;->d(I)V

    .line 329
    .line 330
    .line 331
    const-wide/16 v2, 0x0

    .line 332
    .line 333
    invoke-virtual {v1, v2, v3}, Lovt;->g(D)V

    .line 334
    .line 335
    .line 336
    const-string p1, "unknown"

    .line 337
    .line 338
    invoke-virtual {v1, p1}, Lovt;->h(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    sget-object p1, Lovr;->e:Lovr;

    .line 342
    .line 343
    invoke-virtual {v1, p1}, Lovt;->b(Lovr;)V

    .line 344
    .line 345
    .line 346
    iget-object p0, p0, Lfun;->a:Ljava/lang/Object;

    .line 347
    .line 348
    check-cast p0, Ljava/lang/String;

    .line 349
    .line 350
    invoke-virtual {v1, p0}, Lovt;->f(Ljava/lang/String;)V

    .line 351
    .line 352
    .line 353
    invoke-virtual {v1}, Lovt;->a()Lovv;

    .line 354
    .line 355
    .line 356
    move-result-object v2

    .line 357
    return-object v2

    .line 358
    :pswitch_8
    check-cast p1, Ljava/lang/String;

    .line 359
    .line 360
    sget-object v0, Lywv;->a:Lywv;

    .line 361
    .line 362
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    sget-object v3, Lywu;->a:Lywu;

    .line 367
    .line 368
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 369
    .line 370
    .line 371
    move-result-object v3

    .line 372
    invoke-virtual {v3}, Laawz;->O()V

    .line 373
    .line 374
    .line 375
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 376
    .line 377
    check-cast v4, Lywu;

    .line 378
    .line 379
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 380
    .line 381
    .line 382
    iget v5, v4, Lywu;->b:I

    .line 383
    .line 384
    or-int/lit8 v5, v5, 0x1

    .line 385
    .line 386
    iput v5, v4, Lywu;->b:I

    .line 387
    .line 388
    iput-object p1, v4, Lywu;->c:Ljava/lang/String;

    .line 389
    .line 390
    iget-object v4, p0, Lfun;->c:Ljava/lang/Object;

    .line 391
    .line 392
    move-object v5, v4

    .line 393
    check-cast v5, Ljava/util/Locale;

    .line 394
    .line 395
    invoke-virtual {v5}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 396
    .line 397
    .line 398
    move-result-object v5

    .line 399
    invoke-virtual {v3}, Laawz;->O()V

    .line 400
    .line 401
    .line 402
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 403
    .line 404
    check-cast v6, Lywu;

    .line 405
    .line 406
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    iget v7, v6, Lywu;->b:I

    .line 410
    .line 411
    or-int/lit8 v7, v7, 0x2

    .line 412
    .line 413
    iput v7, v6, Lywu;->b:I

    .line 414
    .line 415
    iput-object v5, v6, Lywu;->d:Ljava/lang/String;

    .line 416
    .line 417
    invoke-virtual {v0}, Laawz;->O()V

    .line 418
    .line 419
    .line 420
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 421
    .line 422
    check-cast v5, Lywv;

    .line 423
    .line 424
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 425
    .line 426
    .line 427
    move-result-object v3

    .line 428
    check-cast v3, Lywu;

    .line 429
    .line 430
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 431
    .line 432
    .line 433
    iput-object v3, v5, Lywv;->c:Lywu;

    .line 434
    .line 435
    iget v3, v5, Lywv;->b:I

    .line 436
    .line 437
    or-int/lit8 v3, v3, 0x1

    .line 438
    .line 439
    iput v3, v5, Lywv;->b:I

    .line 440
    .line 441
    sget-object v3, Lyws;->c:Lyws;

    .line 442
    .line 443
    invoke-virtual {v0, v3}, Laawz;->bB(Lyws;)V

    .line 444
    .line 445
    .line 446
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    check-cast v0, Lywv;

    .line 451
    .line 452
    sget-object v3, Lgmg;->a:Lomh;

    .line 453
    .line 454
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 455
    .line 456
    .line 457
    move-result-object v3

    .line 458
    check-cast v3, Ljava/lang/Boolean;

    .line 459
    .line 460
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 461
    .line 462
    .line 463
    move-result v3

    .line 464
    iget-object v5, p0, Lfun;->a:Ljava/lang/Object;

    .line 465
    .line 466
    if-eqz v3, :cond_8

    .line 467
    .line 468
    move-object v3, v5

    .line 469
    check-cast v3, Ljfs;

    .line 470
    .line 471
    iget-object v3, v3, Ljfs;->e:Lqnv;

    .line 472
    .line 473
    invoke-virtual {v3}, Lqnv;->a()Lorm;

    .line 474
    .line 475
    .line 476
    move-result-object v3

    .line 477
    goto :goto_8

    .line 478
    :cond_8
    sget-object v3, Lxei;->b:Lwze;

    .line 479
    .line 480
    invoke-static {v3}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 481
    .line 482
    .line 483
    move-result-object v3

    .line 484
    :goto_8
    iget-object p0, p0, Lfun;->b:Ljava/lang/Object;

    .line 485
    .line 486
    new-instance v6, Lizo;

    .line 487
    .line 488
    invoke-direct {v6, v0, p0, v1, v2}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 489
    .line 490
    .line 491
    move-object p0, v5

    .line 492
    check-cast p0, Ljfs;

    .line 493
    .line 494
    iget-object p0, p0, Ljfs;->g:Lycf;

    .line 495
    .line 496
    invoke-virtual {v3, v6, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 497
    .line 498
    .line 499
    move-result-object v0

    .line 500
    new-instance v1, Lfnx;

    .line 501
    .line 502
    const/16 v2, 0x11

    .line 503
    .line 504
    invoke-direct {v1, v5, v4, p1, v2}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 505
    .line 506
    .line 507
    invoke-virtual {v0, v1, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 508
    .line 509
    .line 510
    move-result-object v2

    .line 511
    return-object v2

    .line 512
    :pswitch_9
    check-cast p1, Lzeg;

    .line 513
    .line 514
    iget v0, p1, Lzeg;->d:I

    .line 515
    .line 516
    invoke-static {v0}, Lzdq;->b(I)Lzdq;

    .line 517
    .line 518
    .line 519
    move-result-object v0

    .line 520
    if-nez v0, :cond_9

    .line 521
    .line 522
    sget-object v0, Lzdq;->a:Lzdq;

    .line 523
    .line 524
    :cond_9
    iget v1, p1, Lzeg;->c:I

    .line 525
    .line 526
    and-int/lit16 v1, v1, 0x4000

    .line 527
    .line 528
    if-eqz v1, :cond_a

    .line 529
    .line 530
    iget-object v1, p1, Lzeg;->r:Ljava/lang/String;

    .line 531
    .line 532
    goto :goto_9

    .line 533
    :cond_a
    iget-object v1, p1, Lzeg;->e:Ljava/lang/String;

    .line 534
    .line 535
    :goto_9
    iget-object v2, p0, Lfun;->b:Ljava/lang/Object;

    .line 536
    .line 537
    iget-object v3, p0, Lfun;->a:Ljava/lang/Object;

    .line 538
    .line 539
    iget-object p0, p0, Lfun;->c:Ljava/lang/Object;

    .line 540
    .line 541
    check-cast v2, Lgje;

    .line 542
    .line 543
    iget-object v4, v2, Lgje;->d:Lhbr;

    .line 544
    .line 545
    invoke-virtual {v4, v0, v1}, Lhbr;->c(Lzdq;Ljava/lang/String;)Lxaf;

    .line 546
    .line 547
    .line 548
    move-result-object v0

    .line 549
    iget-object v1, v2, Lgje;->e:Ljava/util/Random;

    .line 550
    .line 551
    check-cast p0, Ljava/lang/String;

    .line 552
    .line 553
    invoke-virtual {v4, p0, v0, v1}, Lhbr;->b(Ljava/lang/String;Lxaf;Ljava/util/Random;)Lwyx;

    .line 554
    .line 555
    .line 556
    move-result-object p0

    .line 557
    check-cast v3, Lgju;

    .line 558
    .line 559
    invoke-virtual {v3}, Lgju;->b()I

    .line 560
    .line 561
    .line 562
    move-result v0

    .line 563
    invoke-virtual {v2, p1, p0, v0}, Lgje;->e(Lzeg;Lwyx;I)Lwyx;

    .line 564
    .line 565
    .line 566
    move-result-object p0

    .line 567
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 568
    .line 569
    .line 570
    move-result-object v2

    .line 571
    goto :goto_b

    .line 572
    :pswitch_a
    iget-object v0, p0, Lfun;->b:Ljava/lang/Object;

    .line 573
    .line 574
    check-cast v0, Lfiu;

    .line 575
    .line 576
    iget-object v0, v0, Lfiu;->e:Lhem;

    .line 577
    .line 578
    move-object v2, p1

    .line 579
    check-cast v2, Ljava/lang/String;

    .line 580
    .line 581
    if-eqz v0, :cond_b

    .line 582
    .line 583
    iget-object p1, p0, Lfun;->c:Ljava/lang/Object;

    .line 584
    .line 585
    new-instance v8, Lqhe;

    .line 586
    .line 587
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V

    .line 588
    .line 589
    .line 590
    check-cast p1, Lpgo;

    .line 591
    .line 592
    invoke-virtual {v8, p1}, Lqhe;->b(Lpgo;)V

    .line 593
    .line 594
    .line 595
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 596
    .line 597
    .line 598
    move-result v3

    .line 599
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 600
    .line 601
    .line 602
    move-result v4

    .line 603
    const/4 v6, 0x0

    .line 604
    const/4 v7, 0x0

    .line 605
    const/4 v5, 0x0

    .line 606
    invoke-static/range {v2 .. v7}, Lpgo;->h(Ljava/lang/CharSequence;IIIZZ)Lpgo;

    .line 607
    .line 608
    .line 609
    move-result-object p1

    .line 610
    iput-object p1, v8, Lqhe;->c:Ljava/lang/Object;

    .line 611
    .line 612
    iput v1, v8, Lqhe;->a:I

    .line 613
    .line 614
    invoke-virtual {v8}, Lqhe;->a()Lqhg;

    .line 615
    .line 616
    .line 617
    move-result-object p1

    .line 618
    invoke-interface {v0, p1}, Lhem;->u(Lqhg;)Lpfg;

    .line 619
    .line 620
    .line 621
    move-result-object v2

    .line 622
    if-nez v2, :cond_d

    .line 623
    .line 624
    :cond_b
    iget-object v2, p0, Lfun;->a:Ljava/lang/Object;

    .line 625
    .line 626
    goto :goto_b

    .line 627
    :pswitch_b
    check-cast p1, Lfqz;

    .line 628
    .line 629
    iget-object v0, p0, Lfun;->c:Ljava/lang/Object;

    .line 630
    .line 631
    check-cast v0, Lkbj;

    .line 632
    .line 633
    iget-object v0, v0, Lkbj;->a:Ljava/lang/String;

    .line 634
    .line 635
    iget-object v1, p0, Lfun;->b:Ljava/lang/Object;

    .line 636
    .line 637
    iget-object p0, p0, Lfun;->a:Ljava/lang/Object;

    .line 638
    .line 639
    check-cast v1, Landroid/view/ViewGroup;

    .line 640
    .line 641
    invoke-static {p1, p0, v1, v0}, Lfuo;->e(Lfqz;Lkbf;Landroid/view/ViewGroup;Ljava/lang/String;)Lkbi;

    .line 642
    .line 643
    .line 644
    move-result-object v2

    .line 645
    goto :goto_b

    .line 646
    :cond_c
    iget-object p0, p0, Lfun;->a:Ljava/lang/Object;

    .line 647
    .line 648
    check-cast p0, Labpd;

    .line 649
    .line 650
    iget-object p0, p0, Labpd;->j:Ljava/util/function/Function;

    .line 651
    .line 652
    :goto_a
    if-eqz p0, :cond_d

    .line 653
    .line 654
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    move-result-object p0

    .line 658
    move-object v2, p0

    .line 659
    check-cast v2, Ljava/lang/Double;

    .line 660
    .line 661
    :cond_d
    :goto_b
    return-object v2

    .line 662
    nop

    .line 663
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Lfun;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    :goto_0
    return-object p0

    .line 71
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
