.class public final synthetic Lext;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lext;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    iget p0, p0, Lext;->$cid:I

    .line 2
    .line 3
    const-string v0, "keyboardContext"

    .line 4
    .line 5
    const-wide/16 v1, 0x0

    .line 6
    .line 7
    const-wide/16 v3, 0x12c

    .line 8
    .line 9
    const/4 v5, 0x0

    .line 10
    const-string v6, "$this$copy"

    .line 11
    .line 12
    const-string v7, "$this$item"

    .line 13
    .line 14
    const-string v8, "$this$transition"

    .line 15
    .line 16
    const-string v9, "it"

    .line 17
    .line 18
    const/4 v10, 0x1

    .line 19
    packed-switch p0, :pswitch_data_0

    .line 20
    .line 21
    .line 22
    check-cast p1, Ljava/util/List;

    .line 23
    .line 24
    const-string p0, "rowIds"

    .line 25
    .line 26
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    xor-int/2addr p0, v10

    .line 34
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0

    .line 39
    :pswitch_0
    check-cast p1, Lweu;

    .line 40
    .line 41
    const-string p0, "<this>"

    .line 42
    .line 43
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    sget-object p0, Lactx;->a:Lactx;

    .line 47
    .line 48
    return-object p0

    .line 49
    :pswitch_1
    check-cast p1, Lqgi;

    .line 50
    .line 51
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    new-instance p0, Ljava/util/EnumMap;

    .line 55
    .line 56
    const-class p1, Lrbl;

    .line 57
    .line 58
    invoke-direct {p0, p1}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 59
    .line 60
    .line 61
    return-object p0

    .line 62
    :pswitch_2
    check-cast p1, Lrmc;

    .line 63
    .line 64
    sget-object p0, Liax;->a:Lxhg;

    .line 65
    .line 66
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    iget-object p0, p1, Lrmc;->a:Ljava/util/List;

    .line 70
    .line 71
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 72
    .line 73
    .line 74
    move-result p0

    .line 75
    xor-int/2addr p0, v10

    .line 76
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    return-object p0

    .line 81
    :pswitch_3
    check-cast p1, Ljava/util/concurrent/TimeoutException;

    .line 82
    .line 83
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    const/4 p0, 0x0

    .line 87
    return-object p0

    .line 88
    :pswitch_4
    check-cast p1, Landroid/content/Context;

    .line 89
    .line 90
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    const p0, 0x7f1404a7

    .line 94
    .line 95
    .line 96
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 101
    .line 102
    invoke-static {p0, p1}, Lhvd;->b(Ljava/lang/String;Ljava/lang/Boolean;)Lmuy;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    return-object p0

    .line 107
    :pswitch_5
    check-cast p1, Landroid/content/Context;

    .line 108
    .line 109
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    sget-object p0, Lhwk;->t:Lomh;

    .line 113
    .line 114
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    check-cast p0, Ljava/lang/Boolean;

    .line 119
    .line 120
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 121
    .line 122
    .line 123
    move-result p0

    .line 124
    if-eq v10, p0, :cond_0

    .line 125
    .line 126
    const p0, 0x7f140657

    .line 127
    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_0
    const p0, 0x7f140542

    .line 131
    .line 132
    .line 133
    :goto_0
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    const-string p1, "getString(...)"

    .line 138
    .line 139
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    return-object p0

    .line 143
    :pswitch_6
    check-cast p1, Lwkl;

    .line 144
    .line 145
    invoke-static {p1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    iput-wide v1, p1, Lwkj;->b:J

    .line 149
    .line 150
    iput-wide v3, p1, Lwkj;->a:J

    .line 151
    .line 152
    sget-object p0, Lactx;->a:Lactx;

    .line 153
    .line 154
    return-object p0

    .line 155
    :pswitch_7
    check-cast p1, Lwkl;

    .line 156
    .line 157
    invoke-static {p1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    const-wide/16 v0, 0x3a2

    .line 161
    .line 162
    iput-wide v0, p1, Lwkj;->a:J

    .line 163
    .line 164
    sget-object p0, Lactx;->a:Lactx;

    .line 165
    .line 166
    return-object p0

    .line 167
    :pswitch_8
    check-cast p1, Lwkl;

    .line 168
    .line 169
    invoke-static {p1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    iput-wide v1, p1, Lwkj;->a:J

    .line 173
    .line 174
    sget-object p0, Lactx;->a:Lactx;

    .line 175
    .line 176
    return-object p0

    .line 177
    :pswitch_9
    check-cast p1, Lwkl;

    .line 178
    .line 179
    invoke-static {p1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    iput-wide v3, p1, Lwkj;->a:J

    .line 183
    .line 184
    sget-object p0, Lactx;->a:Lactx;

    .line 185
    .line 186
    return-object p0

    .line 187
    :pswitch_a
    check-cast p1, Lwkv;

    .line 188
    .line 189
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    iput v5, p1, Lwkv;->a:F

    .line 193
    .line 194
    sget-object p0, Lactx;->a:Lactx;

    .line 195
    .line 196
    return-object p0

    .line 197
    :pswitch_b
    check-cast p1, Lwkm;

    .line 198
    .line 199
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    iput v5, p1, Lwkm;->j:F

    .line 203
    .line 204
    sget-object p0, Lactx;->a:Lactx;

    .line 205
    .line 206
    return-object p0

    .line 207
    :pswitch_c
    check-cast p1, Lcib;

    .line 208
    .line 209
    const-string p0, "$this$createDiskDatabase"

    .line 210
    .line 211
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {p1}, Lcib;->c()V

    .line 215
    .line 216
    .line 217
    sget-object p0, Lactx;->a:Lactx;

    .line 218
    .line 219
    return-object p0

    .line 220
    :pswitch_d
    check-cast p1, Ladas;

    .line 221
    .line 222
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    invoke-interface {p1}, Ladas;->c()Laczp;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    iget p0, p0, Laczn;->b:I

    .line 230
    .line 231
    add-int/2addr p0, v10

    .line 232
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    return-object p0

    .line 237
    :pswitch_e
    check-cast p1, Ljava/lang/String;

    .line 238
    .line 239
    sget-object p0, Lfvw;->a:Lj$/time/Duration;

    .line 240
    .line 241
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    new-instance p0, Ljava/lang/StringBuilder;

    .line 245
    .line 246
    const-string p1, "display_name LIKE ?"

    .line 247
    .line 248
    invoke-direct {p0, p1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    :goto_1
    const/16 p1, 0xb

    .line 252
    .line 253
    if-ge v10, p1, :cond_1

    .line 254
    .line 255
    new-instance p1, Ljava/lang/StringBuilder;

    .line 256
    .line 257
    const-string v0, " OR data"

    .line 258
    .line 259
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {p1, v10}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 263
    .line 264
    .line 265
    const-string v0, " LIKE ?"

    .line 266
    .line 267
    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 268
    .line 269
    .line 270
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object p1

    .line 274
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 275
    .line 276
    .line 277
    add-int/lit8 v10, v10, 0x1

    .line 278
    .line 279
    goto :goto_1

    .line 280
    :cond_1
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    goto :goto_2

    .line 285
    :pswitch_f
    check-cast p1, Ljava/lang/Long;

    .line 286
    .line 287
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 288
    .line 289
    .line 290
    const-string p0, "?"

    .line 291
    .line 292
    goto :goto_2

    .line 293
    :pswitch_10
    check-cast p1, Lexx;

    .line 294
    .line 295
    if-nez p1, :cond_2

    .line 296
    .line 297
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    :cond_2
    const p0, 0x7f1700df

    .line 301
    .line 302
    .line 303
    const v0, 0x7f1700e0

    .line 304
    .line 305
    .line 306
    filled-new-array {p0, v0}, [I

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    invoke-virtual {p1, p0}, Lexx;->b([I)V

    .line 311
    .line 312
    .line 313
    sget-object p0, Lactx;->a:Lactx;

    .line 314
    .line 315
    goto :goto_2

    .line 316
    :pswitch_11
    check-cast p1, Lexx;

    .line 317
    .line 318
    if-nez p1, :cond_3

    .line 319
    .line 320
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 321
    .line 322
    .line 323
    :cond_3
    const p0, 0x7f1700d8

    .line 324
    .line 325
    .line 326
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 327
    .line 328
    .line 329
    sget-object p0, Lactx;->a:Lactx;

    .line 330
    .line 331
    goto :goto_2

    .line 332
    :pswitch_12
    check-cast p1, Lexx;

    .line 333
    .line 334
    if-nez p1, :cond_4

    .line 335
    .line 336
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 337
    .line 338
    .line 339
    :cond_4
    const p0, 0x7f1703cd

    .line 340
    .line 341
    .line 342
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 343
    .line 344
    .line 345
    sget-object p0, Lactx;->a:Lactx;

    .line 346
    .line 347
    goto :goto_2

    .line 348
    :pswitch_13
    check-cast p1, Lexx;

    .line 349
    .line 350
    if-nez p1, :cond_5

    .line 351
    .line 352
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 353
    .line 354
    .line 355
    :cond_5
    const p0, 0x7f1700ca

    .line 356
    .line 357
    .line 358
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 359
    .line 360
    .line 361
    const p0, 0x7f1700cc

    .line 362
    .line 363
    .line 364
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 365
    .line 366
    .line 367
    sget-object p0, Lactx;->a:Lactx;

    .line 368
    .line 369
    :goto_2
    return-object p0

    .line 370
    nop

    .line 371
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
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
