.class public final Lsuo;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lswa;

.field private static final b:Lxhg;


# instance fields
.field private final c:Lssy;

.field private final d:Ltka;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lswa;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsuo;->a:Lswa;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/nlu/hardcoded/HardcodedFulfillment"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lsuo;->b:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Lssy;Ltka;)V
    .locals 1

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lsuo;->c:Lssy;

    .line 10
    .line 11
    iput-object p2, p0, Lsuo;->d:Ltka;

    .line 12
    .line 13
    return-void
.end method

.method private final b()Z
    .locals 2

    .line 1
    iget-object p0, p0, Lsuo;->c:Lssy;

    .line 2
    .line 3
    const-string v0, "<this>"

    .line 4
    .line 5
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-static {p0}, Lswf;->a(Lssy;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_3

    .line 13
    .line 14
    iget-object p0, p0, Lssy;->a:Letd;

    .line 15
    .line 16
    iget-object v0, p0, Letd;->f:Letj;

    .line 17
    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    sget-object v0, Letj;->a:Letj;

    .line 21
    .line 22
    :cond_0
    iget v0, v0, Letj;->b:I

    .line 23
    .line 24
    invoke-static {v0}, La;->aA(I)I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_3

    .line 29
    .line 30
    const/4 v1, 0x3

    .line 31
    if-ne v0, v1, :cond_3

    .line 32
    .line 33
    iget-object v0, p0, Letd;->c:Lesx;

    .line 34
    .line 35
    if-nez v0, :cond_1

    .line 36
    .line 37
    sget-object v0, Lesx;->a:Lesx;

    .line 38
    .line 39
    :cond_1
    iget-object v0, v0, Lesx;->h:Ljava/lang/String;

    .line 40
    .line 41
    const-string v1, "com.google.android.gm"

    .line 42
    .line 43
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-eqz v0, :cond_3

    .line 48
    .line 49
    iget-object p0, p0, Letd;->c:Lesx;

    .line 50
    .line 51
    if-nez p0, :cond_2

    .line 52
    .line 53
    sget-object p0, Lesx;->a:Lesx;

    .line 54
    .line 55
    :cond_2
    iget p0, p0, Lesx;->g:I

    .line 56
    .line 57
    invoke-static {p0}, Lvki;->ba(I)Z

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    if-eqz p0, :cond_3

    .line 62
    .line 63
    const/4 p0, 0x1

    .line 64
    goto :goto_0

    .line 65
    :cond_3
    const/4 p0, 0x0

    .line 66
    :goto_0
    return p0
.end method

.method private final c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lsuo;->d:Ltka;

    .line 2
    .line 3
    invoke-virtual {p0}, Ltka;->d()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method private static final d(Lswa;)Ljava/util/List;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget v0, Lacyy;->a:I

    .line 6
    .line 7
    new-instance v0, Lacyj;

    .line 8
    .line 9
    invoke-direct {v0, p0}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 10
    .line 11
    .line 12
    invoke-interface {v0}, Laczr;->c()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    sget-object p0, Lacuo;->a:Lacuo;

    .line 16
    .line 17
    return-object p0
.end method


# virtual methods
.method public final a(Lswa;Lacvx;)Ljava/lang/Object;
    .locals 11

    .line 1
    instance-of v0, p2, Lsun;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lsun;

    .line 7
    .line 8
    iget v1, v0, Lsun;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsun;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsun;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lsun;-><init>(Lsuo;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lsun;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsun;->d:I

    .line 30
    .line 31
    const/4 v3, 0x4

    .line 32
    const/4 v4, 0x3

    .line 33
    const-string v5, "HardcodedFulfillment.kt"

    .line 34
    .line 35
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/fulfillment/nlu/hardcoded/HardcodedFulfillment"

    .line 36
    .line 37
    const/4 v7, 0x2

    .line 38
    const/4 v8, 0x1

    .line 39
    if-eqz v2, :cond_5

    .line 40
    .line 41
    if-eq v2, v8, :cond_4

    .line 42
    .line 43
    if-eq v2, v7, :cond_3

    .line 44
    .line 45
    if-eq v2, v4, :cond_2

    .line 46
    .line 47
    if-ne v2, v3, :cond_1

    .line 48
    .line 49
    iget-object p1, v0, Lsun;->a:Ljava/lang/Object;

    .line 50
    .line 51
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    goto/16 :goto_9

    .line 55
    .line 56
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 57
    .line 58
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 59
    .line 60
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    throw p0

    .line 64
    :cond_2
    iget-object p1, v0, Lsun;->a:Ljava/lang/Object;

    .line 65
    .line 66
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    goto/16 :goto_7

    .line 70
    .line 71
    :cond_3
    iget-object p1, v0, Lsun;->a:Ljava/lang/Object;

    .line 72
    .line 73
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    goto/16 :goto_6

    .line 77
    .line 78
    :cond_4
    iget-object p1, v0, Lsun;->a:Ljava/lang/Object;

    .line 79
    .line 80
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    goto/16 :goto_5

    .line 84
    .line 85
    :cond_5
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    sget-object p2, Lsvk;->a:Lsvk;

    .line 89
    .line 90
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    move-result p2

    .line 94
    const-string v2, "text.REMOVE_LAST_SENTENCE"

    .line 95
    .line 96
    if-eqz p2, :cond_6

    .line 97
    .line 98
    invoke-static {v2}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    goto/16 :goto_a

    .line 107
    .line 108
    :cond_6
    sget-object p2, Lsvl;->a:Lsvl;

    .line 109
    .line 110
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result p2

    .line 114
    const-string v9, "text.REMOVE_SELECTED_TEXT"

    .line 115
    .line 116
    if-eqz p2, :cond_9

    .line 117
    .line 118
    iget-object p2, p0, Lsuo;->c:Lssy;

    .line 119
    .line 120
    invoke-static {p2}, Lswf;->a(Lssy;)Z

    .line 121
    .line 122
    .line 123
    move-result p2

    .line 124
    if-eqz p2, :cond_7

    .line 125
    .line 126
    invoke-static {v9}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    const-string p2, "createRemoveSelectedTextOp(...)"

    .line 131
    .line 132
    invoke-static {p0, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    goto :goto_1

    .line 136
    :cond_7
    invoke-direct {p0}, Lsuo;->b()Z

    .line 137
    .line 138
    .line 139
    move-result p0

    .line 140
    if-eqz p0, :cond_8

    .line 141
    .line 142
    invoke-static {}, Lswj;->g()Lwoh;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    const-string p2, "createTextActionOp(...)"

    .line 147
    .line 148
    invoke-static {p0, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    goto :goto_1

    .line 152
    :cond_8
    const-string p0, "text.REMOVE_LAST_WORD_OR_PUNCTUATION"

    .line 153
    .line 154
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    const-string p2, "createRemoveLastWordOrPunctuationOp(...)"

    .line 159
    .line 160
    invoke-static {p0, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    :goto_1
    invoke-static {p0}, Lzws;->am(Ljava/lang/Object;)Ljava/util/List;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    goto/16 :goto_a

    .line 168
    .line 169
    :cond_9
    sget-object p2, Lsue;->a:Lsue;

    .line 170
    .line 171
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 172
    .line 173
    .line 174
    move-result p2

    .line 175
    const-string v10, "text.REMOVE_ALL_TEXT"

    .line 176
    .line 177
    if-eqz p2, :cond_e

    .line 178
    .line 179
    iget-object p2, p0, Lsuo;->c:Lssy;

    .line 180
    .line 181
    iget-object v0, p2, Lssy;->b:Lszb;

    .line 182
    .line 183
    invoke-virtual {v0}, Lszb;->ordinal()I

    .line 184
    .line 185
    .line 186
    move-result v0

    .line 187
    if-eqz v0, :cond_d

    .line 188
    .line 189
    if-ne v0, v8, :cond_c

    .line 190
    .line 191
    invoke-static {p2}, Lswf;->a(Lssy;)Z

    .line 192
    .line 193
    .line 194
    move-result p2

    .line 195
    if-eqz p2, :cond_a

    .line 196
    .line 197
    invoke-static {v9}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    goto :goto_2

    .line 202
    :cond_a
    invoke-direct {p0}, Lsuo;->b()Z

    .line 203
    .line 204
    .line 205
    move-result p0

    .line 206
    if-eqz p0, :cond_b

    .line 207
    .line 208
    invoke-static {}, Lswj;->g()Lwoh;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    goto :goto_2

    .line 213
    :cond_b
    invoke-static {v2}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    :goto_2
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 218
    .line 219
    .line 220
    goto :goto_3

    .line 221
    :cond_c
    new-instance p0, Lacti;

    .line 222
    .line 223
    invoke-direct {p0}, Lacti;-><init>()V

    .line 224
    .line 225
    .line 226
    throw p0

    .line 227
    :cond_d
    invoke-static {v10}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 228
    .line 229
    .line 230
    move-result-object p0

    .line 231
    const-string p2, "createRemoveAllTextOp(...)"

    .line 232
    .line 233
    invoke-static {p0, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    :goto_3
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    goto/16 :goto_a

    .line 241
    .line 242
    :cond_e
    sget-object p2, Lsui;->a:Lsui;

    .line 243
    .line 244
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 245
    .line 246
    .line 247
    move-result p2

    .line 248
    if-eqz p2, :cond_f

    .line 249
    .line 250
    invoke-static {v10}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 255
    .line 256
    .line 257
    move-result-object p0

    .line 258
    goto/16 :goto_a

    .line 259
    .line 260
    :cond_f
    sget-object p2, Lsvp;->a:Lsvp;

    .line 261
    .line 262
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 263
    .line 264
    .line 265
    move-result p2

    .line 266
    if-eqz p2, :cond_10

    .line 267
    .line 268
    const-string p0, "text.SEND"

    .line 269
    .line 270
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    goto/16 :goto_a

    .line 279
    .line 280
    :cond_10
    sget-object p2, Lsvs;->a:Lsvs;

    .line 281
    .line 282
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 283
    .line 284
    .line 285
    move-result p2

    .line 286
    if-eqz p2, :cond_11

    .line 287
    .line 288
    const-string p0, "text.END_DICTATION"

    .line 289
    .line 290
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    goto/16 :goto_a

    .line 299
    .line 300
    :cond_11
    sget-object p2, Lsvn;->a:Lsvn;

    .line 301
    .line 302
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 303
    .line 304
    .line 305
    move-result p2

    .line 306
    if-eqz p2, :cond_12

    .line 307
    .line 308
    const-string p0, "text.SEARCH"

    .line 309
    .line 310
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 311
    .line 312
    .line 313
    move-result-object p0

    .line 314
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 315
    .line 316
    .line 317
    move-result-object p0

    .line 318
    goto/16 :goto_a

    .line 319
    .line 320
    :cond_12
    sget-object p2, Lsug;->a:Lsug;

    .line 321
    .line 322
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 323
    .line 324
    .line 325
    move-result p2

    .line 326
    const/4 v2, 0x0

    .line 327
    if-eqz p2, :cond_14

    .line 328
    .line 329
    iput-object p1, v0, Lsun;->a:Ljava/lang/Object;

    .line 330
    .line 331
    iput v8, v0, Lsun;->d:I

    .line 332
    .line 333
    sget-object p0, Lsnk;->j:Lomh;

    .line 334
    .line 335
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object p0

    .line 339
    check-cast p0, Ljava/lang/Boolean;

    .line 340
    .line 341
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 342
    .line 343
    .line 344
    move-result p0

    .line 345
    if-eqz p0, :cond_13

    .line 346
    .line 347
    const-string p0, "text.SMART_EDIT_APPLY"

    .line 348
    .line 349
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    move-object p2, p0

    .line 354
    goto :goto_4

    .line 355
    :cond_13
    sget-object p0, Lsuo;->b:Lxhg;

    .line 356
    .line 357
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 358
    .line 359
    .line 360
    move-result-object p0

    .line 361
    const-string p2, "fulfillApply"

    .line 362
    .line 363
    const/16 v0, 0x9a

    .line 364
    .line 365
    invoke-interface {p0, v6, p2, v0, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 366
    .line 367
    .line 368
    move-result-object p0

    .line 369
    check-cast p0, Lxhd;

    .line 370
    .line 371
    const-string p2, "Smart Edit Apply fulfillment disabled [SD]"

    .line 372
    .line 373
    invoke-interface {p0, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    move-object p2, v2

    .line 377
    :goto_4
    if-eq p2, v1, :cond_34

    .line 378
    .line 379
    :goto_5
    invoke-static {p2}, Lzws;->am(Ljava/lang/Object;)Ljava/util/List;

    .line 380
    .line 381
    .line 382
    move-result-object p0

    .line 383
    goto/16 :goto_a

    .line 384
    .line 385
    :cond_14
    sget-object p2, Lsvy;->a:Lsvy;

    .line 386
    .line 387
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 388
    .line 389
    .line 390
    move-result p2

    .line 391
    if-eqz p2, :cond_15

    .line 392
    .line 393
    iput-object p1, v0, Lsun;->a:Ljava/lang/Object;

    .line 394
    .line 395
    iput v7, v0, Lsun;->d:I

    .line 396
    .line 397
    const-string p0, "text.WRITING_TOOLS_USE_THIS"

    .line 398
    .line 399
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 400
    .line 401
    .line 402
    move-result-object p2

    .line 403
    if-eq p2, v1, :cond_34

    .line 404
    .line 405
    :goto_6
    invoke-static {p2}, Lzws;->am(Ljava/lang/Object;)Ljava/util/List;

    .line 406
    .line 407
    .line 408
    move-result-object p0

    .line 409
    goto/16 :goto_a

    .line 410
    .line 411
    :cond_15
    sget-object p2, Lsvz;->a:Lsvz;

    .line 412
    .line 413
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 414
    .line 415
    .line 416
    move-result p2

    .line 417
    if-eqz p2, :cond_16

    .line 418
    .line 419
    iput-object p1, v0, Lsun;->a:Ljava/lang/Object;

    .line 420
    .line 421
    iput v4, v0, Lsun;->d:I

    .line 422
    .line 423
    const-string p0, "text.WRITING_TOOLS_STYLE_REPHRASE"

    .line 424
    .line 425
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 426
    .line 427
    .line 428
    move-result-object p2

    .line 429
    if-eq p2, v1, :cond_34

    .line 430
    .line 431
    :goto_7
    invoke-static {p2}, Lzws;->am(Ljava/lang/Object;)Ljava/util/List;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    goto/16 :goto_a

    .line 436
    .line 437
    :cond_16
    sget-object p2, Lsvr;->a:Lsvr;

    .line 438
    .line 439
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 440
    .line 441
    .line 442
    move-result p2

    .line 443
    if-eqz p2, :cond_18

    .line 444
    .line 445
    iput-object p1, v0, Lsun;->a:Ljava/lang/Object;

    .line 446
    .line 447
    iput v3, v0, Lsun;->d:I

    .line 448
    .line 449
    sget-object p0, Lsnk;->j:Lomh;

    .line 450
    .line 451
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 452
    .line 453
    .line 454
    move-result-object p0

    .line 455
    check-cast p0, Ljava/lang/Boolean;

    .line 456
    .line 457
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 458
    .line 459
    .line 460
    move-result p0

    .line 461
    if-eqz p0, :cond_17

    .line 462
    .line 463
    const-string p0, "text.SMART_EDIT_OPEN_LEARNING_CENTER"

    .line 464
    .line 465
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 466
    .line 467
    .line 468
    move-result-object p0

    .line 469
    move-object p2, p0

    .line 470
    goto :goto_8

    .line 471
    :cond_17
    sget-object p0, Lsuo;->b:Lxhg;

    .line 472
    .line 473
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 474
    .line 475
    .line 476
    move-result-object p0

    .line 477
    const-string p2, "fulfillSmartEditOpenLearningCenter"

    .line 478
    .line 479
    const/16 v0, 0xa2

    .line 480
    .line 481
    invoke-interface {p0, v6, p2, v0, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 482
    .line 483
    .line 484
    move-result-object p0

    .line 485
    check-cast p0, Lxhd;

    .line 486
    .line 487
    const-string p2, "Smart Edit Open Learning Center disabled [SD]"

    .line 488
    .line 489
    invoke-interface {p0, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 490
    .line 491
    .line 492
    move-object p2, v2

    .line 493
    :goto_8
    if-eq p2, v1, :cond_34

    .line 494
    .line 495
    :goto_9
    invoke-static {p2}, Lzws;->am(Ljava/lang/Object;)Ljava/util/List;

    .line 496
    .line 497
    .line 498
    move-result-object p0

    .line 499
    goto/16 :goto_a

    .line 500
    .line 501
    :cond_18
    sget-object p2, Lsvm;->a:Lsvm;

    .line 502
    .line 503
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 504
    .line 505
    .line 506
    move-result p2

    .line 507
    if-eqz p2, :cond_19

    .line 508
    .line 509
    sget-object p0, Lacuo;->a:Lacuo;

    .line 510
    .line 511
    goto/16 :goto_a

    .line 512
    .line 513
    :cond_19
    sget-object p2, Lsum;->a:Lsum;

    .line 514
    .line 515
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 516
    .line 517
    .line 518
    move-result p2

    .line 519
    if-nez p2, :cond_1a

    .line 520
    .line 521
    instance-of p2, p1, Lsvu;

    .line 522
    .line 523
    if-eqz p2, :cond_1b

    .line 524
    .line 525
    :cond_1a
    sget-object p0, Lacuo;->a:Lacuo;

    .line 526
    .line 527
    goto/16 :goto_a

    .line 528
    .line 529
    :cond_1b
    sget-object p2, Lsvc;->a:Lsvc;

    .line 530
    .line 531
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 532
    .line 533
    .line 534
    move-result p2

    .line 535
    if-eqz p2, :cond_1c

    .line 536
    .line 537
    const-string p0, "text.NEXT_FIELD"

    .line 538
    .line 539
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 540
    .line 541
    .line 542
    move-result-object p0

    .line 543
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 544
    .line 545
    .line 546
    move-result-object p0

    .line 547
    goto/16 :goto_a

    .line 548
    .line 549
    :cond_1c
    sget-object p2, Lsvd;->a:Lsvd;

    .line 550
    .line 551
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 552
    .line 553
    .line 554
    move-result p2

    .line 555
    if-eqz p2, :cond_1d

    .line 556
    .line 557
    const-string p0, "text.PREVIOUS_FIELD"

    .line 558
    .line 559
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 560
    .line 561
    .line 562
    move-result-object p0

    .line 563
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 564
    .line 565
    .line 566
    move-result-object p0

    .line 567
    goto/16 :goto_a

    .line 568
    .line 569
    :cond_1d
    instance-of p2, p1, Lsvo;

    .line 570
    .line 571
    if-eqz p2, :cond_20

    .line 572
    .line 573
    invoke-direct {p0}, Lsuo;->c()Z

    .line 574
    .line 575
    .line 576
    move-result p2

    .line 577
    if-eqz p2, :cond_1f

    .line 578
    .line 579
    iget-object p0, p0, Lsuo;->c:Lssy;

    .line 580
    .line 581
    iget-object p0, p0, Lssy;->d:Lkyi;

    .line 582
    .line 583
    iget p0, p0, Lkyi;->b:I

    .line 584
    .line 585
    invoke-static {p0}, Lkyh;->b(I)Lkyh;

    .line 586
    .line 587
    .line 588
    move-result-object p0

    .line 589
    if-nez p0, :cond_1e

    .line 590
    .line 591
    sget-object p0, Lkyh;->j:Lkyh;

    .line 592
    .line 593
    :cond_1e
    sget-object p2, Lkyh;->f:Lkyh;

    .line 594
    .line 595
    if-ne p0, p2, :cond_1f

    .line 596
    .line 597
    move-object p0, p1

    .line 598
    check-cast p0, Lsvo;

    .line 599
    .line 600
    iget p0, p0, Lsvo;->a:I

    .line 601
    .line 602
    sget-object p2, Labal;->a:Labal;

    .line 603
    .line 604
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 605
    .line 606
    .line 607
    move-result-object p2

    .line 608
    invoke-virtual {p2}, Laawz;->O()V

    .line 609
    .line 610
    .line 611
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 612
    .line 613
    check-cast v0, Labal;

    .line 614
    .line 615
    iput p0, v0, Labal;->b:I

    .line 616
    .line 617
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 618
    .line 619
    .line 620
    move-result-object p0

    .line 621
    check-cast p0, Labal;

    .line 622
    .line 623
    sget-object p2, Lwoj;->a:Lwoj;

    .line 624
    .line 625
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 626
    .line 627
    .line 628
    move-result-object p2

    .line 629
    invoke-virtual {p2}, Laawz;->O()V

    .line 630
    .line 631
    .line 632
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 633
    .line 634
    check-cast v0, Lwoj;

    .line 635
    .line 636
    const-string v1, "assistant.api.client_op.JarvisDraftSelectArgs"

    .line 637
    .line 638
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 639
    .line 640
    .line 641
    iget v2, v0, Lwoj;->b:I

    .line 642
    .line 643
    or-int/2addr v2, v8

    .line 644
    iput v2, v0, Lwoj;->b:I

    .line 645
    .line 646
    iput-object v1, v0, Lwoj;->c:Ljava/lang/String;

    .line 647
    .line 648
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 649
    .line 650
    .line 651
    move-result-object p0

    .line 652
    invoke-virtual {p2}, Laawz;->O()V

    .line 653
    .line 654
    .line 655
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 656
    .line 657
    check-cast v0, Lwoj;

    .line 658
    .line 659
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 660
    .line 661
    .line 662
    iget v1, v0, Lwoj;->b:I

    .line 663
    .line 664
    or-int/2addr v1, v7

    .line 665
    iput v1, v0, Lwoj;->b:I

    .line 666
    .line 667
    iput-object p0, v0, Lwoj;->d:Laawg;

    .line 668
    .line 669
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 670
    .line 671
    .line 672
    move-result-object p0

    .line 673
    check-cast p0, Lwoj;

    .line 674
    .line 675
    const-string p2, "JARVIS_DRAFT_SELECT_ACTION"

    .line 676
    .line 677
    const-string v0, "jarvis_draft_select_args"

    .line 678
    .line 679
    invoke-static {p2, v0, p0}, Lswj;->d(Ljava/lang/String;Ljava/lang/String;Lwoj;)Lwoh;

    .line 680
    .line 681
    .line 682
    move-result-object p0

    .line 683
    invoke-static {p0}, Lzws;->am(Ljava/lang/Object;)Ljava/util/List;

    .line 684
    .line 685
    .line 686
    move-result-object p0

    .line 687
    goto/16 :goto_a

    .line 688
    .line 689
    :cond_1f
    sget-object p0, Lacuo;->a:Lacuo;

    .line 690
    .line 691
    goto/16 :goto_a

    .line 692
    .line 693
    :cond_20
    instance-of p2, p1, Lsvb;

    .line 694
    .line 695
    if-eqz p2, :cond_21

    .line 696
    .line 697
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 698
    .line 699
    .line 700
    move-result-object p0

    .line 701
    goto/16 :goto_a

    .line 702
    .line 703
    :cond_21
    instance-of p2, p1, Lsuj;

    .line 704
    .line 705
    if-eqz p2, :cond_22

    .line 706
    .line 707
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 708
    .line 709
    .line 710
    move-result-object p0

    .line 711
    goto/16 :goto_a

    .line 712
    .line 713
    :cond_22
    instance-of p2, p1, Lsvq;

    .line 714
    .line 715
    if-eqz p2, :cond_23

    .line 716
    .line 717
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 718
    .line 719
    .line 720
    move-result-object p0

    .line 721
    goto/16 :goto_a

    .line 722
    .line 723
    :cond_23
    instance-of p2, p1, Lsuf;

    .line 724
    .line 725
    if-eqz p2, :cond_24

    .line 726
    .line 727
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 728
    .line 729
    .line 730
    move-result-object p0

    .line 731
    goto/16 :goto_a

    .line 732
    .line 733
    :cond_24
    instance-of p2, p1, Lsvi;

    .line 734
    .line 735
    if-eqz p2, :cond_25

    .line 736
    .line 737
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 738
    .line 739
    .line 740
    move-result-object p0

    .line 741
    goto/16 :goto_a

    .line 742
    .line 743
    :cond_25
    instance-of p2, p1, Lsuw;

    .line 744
    .line 745
    if-eqz p2, :cond_26

    .line 746
    .line 747
    move-object p0, p1

    .line 748
    check-cast p0, Lsuw;

    .line 749
    .line 750
    iget-object p0, p0, Lsuw;->a:Ljava/lang/String;

    .line 751
    .line 752
    sget-object p2, Laban;->a:Laban;

    .line 753
    .line 754
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 755
    .line 756
    .line 757
    move-result-object p2

    .line 758
    invoke-virtual {p2}, Laawz;->O()V

    .line 759
    .line 760
    .line 761
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 762
    .line 763
    check-cast v0, Laban;

    .line 764
    .line 765
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 766
    .line 767
    .line 768
    iput-object p0, v0, Laban;->b:Ljava/lang/String;

    .line 769
    .line 770
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 771
    .line 772
    .line 773
    move-result-object p0

    .line 774
    check-cast p0, Laban;

    .line 775
    .line 776
    sget-object p2, Lwoj;->a:Lwoj;

    .line 777
    .line 778
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 779
    .line 780
    .line 781
    move-result-object p2

    .line 782
    invoke-virtual {p2}, Laawz;->O()V

    .line 783
    .line 784
    .line 785
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 786
    .line 787
    check-cast v0, Lwoj;

    .line 788
    .line 789
    const-string v1, "assistant.api.client_op.text.DictateArgs"

    .line 790
    .line 791
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 792
    .line 793
    .line 794
    iget v2, v0, Lwoj;->b:I

    .line 795
    .line 796
    or-int/2addr v2, v8

    .line 797
    iput v2, v0, Lwoj;->b:I

    .line 798
    .line 799
    iput-object v1, v0, Lwoj;->c:Ljava/lang/String;

    .line 800
    .line 801
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 802
    .line 803
    .line 804
    move-result-object p0

    .line 805
    invoke-virtual {p2}, Laawz;->O()V

    .line 806
    .line 807
    .line 808
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 809
    .line 810
    check-cast v0, Lwoj;

    .line 811
    .line 812
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 813
    .line 814
    .line 815
    iget v1, v0, Lwoj;->b:I

    .line 816
    .line 817
    or-int/2addr v1, v7

    .line 818
    iput v1, v0, Lwoj;->b:I

    .line 819
    .line 820
    iput-object p0, v0, Lwoj;->d:Laawg;

    .line 821
    .line 822
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 823
    .line 824
    .line 825
    move-result-object p0

    .line 826
    check-cast p0, Lwoj;

    .line 827
    .line 828
    const-string p2, "text.DICTATE"

    .line 829
    .line 830
    const-string v0, "dictate_args"

    .line 831
    .line 832
    invoke-static {p2, v0, p0}, Lswj;->d(Ljava/lang/String;Ljava/lang/String;Lwoj;)Lwoh;

    .line 833
    .line 834
    .line 835
    move-result-object p0

    .line 836
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 837
    .line 838
    .line 839
    move-result-object p0

    .line 840
    goto/16 :goto_a

    .line 841
    .line 842
    :cond_26
    instance-of p2, p1, Lsud;

    .line 843
    .line 844
    if-eqz p2, :cond_27

    .line 845
    .line 846
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 847
    .line 848
    .line 849
    move-result-object p0

    .line 850
    goto/16 :goto_a

    .line 851
    .line 852
    :cond_27
    instance-of p2, p1, Lsuh;

    .line 853
    .line 854
    if-eqz p2, :cond_28

    .line 855
    .line 856
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 857
    .line 858
    .line 859
    move-result-object p0

    .line 860
    goto/16 :goto_a

    .line 861
    .line 862
    :cond_28
    instance-of p2, p1, Lsvj;

    .line 863
    .line 864
    if-eqz p2, :cond_29

    .line 865
    .line 866
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 867
    .line 868
    .line 869
    move-result-object p0

    .line 870
    goto/16 :goto_a

    .line 871
    .line 872
    :cond_29
    instance-of p2, p1, Lsul;

    .line 873
    .line 874
    if-eqz p2, :cond_2a

    .line 875
    .line 876
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 877
    .line 878
    .line 879
    move-result-object p0

    .line 880
    goto/16 :goto_a

    .line 881
    .line 882
    :cond_2a
    instance-of p2, p1, Lsvw;

    .line 883
    .line 884
    if-eqz p2, :cond_2b

    .line 885
    .line 886
    const-string p0, "text.UNDO"

    .line 887
    .line 888
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 889
    .line 890
    .line 891
    move-result-object p0

    .line 892
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 893
    .line 894
    .line 895
    move-result-object p0

    .line 896
    goto :goto_a

    .line 897
    :cond_2b
    instance-of p2, p1, Lsvh;

    .line 898
    .line 899
    if-eqz p2, :cond_2c

    .line 900
    .line 901
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 902
    .line 903
    .line 904
    move-result-object p0

    .line 905
    goto :goto_a

    .line 906
    :cond_2c
    instance-of p2, p1, Lsvg;

    .line 907
    .line 908
    if-eqz p2, :cond_2d

    .line 909
    .line 910
    sget-object p0, Lacuo;->a:Lacuo;

    .line 911
    .line 912
    goto :goto_a

    .line 913
    :cond_2d
    instance-of p2, p1, Lsve;

    .line 914
    .line 915
    if-eqz p2, :cond_2f

    .line 916
    .line 917
    invoke-direct {p0}, Lsuo;->c()Z

    .line 918
    .line 919
    .line 920
    move-result p0

    .line 921
    if-eqz p0, :cond_2e

    .line 922
    .line 923
    const-string p0, "text.PROOFREAD"

    .line 924
    .line 925
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 926
    .line 927
    .line 928
    move-result-object p0

    .line 929
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 930
    .line 931
    .line 932
    move-result-object p0

    .line 933
    goto :goto_a

    .line 934
    :cond_2e
    sget-object p0, Lacuo;->a:Lacuo;

    .line 935
    .line 936
    goto :goto_a

    .line 937
    :cond_2f
    instance-of p2, p1, Lsvf;

    .line 938
    .line 939
    if-eqz p2, :cond_30

    .line 940
    .line 941
    iget-object p0, p0, Lsuo;->d:Ltka;

    .line 942
    .line 943
    invoke-virtual {p0}, Ltka;->d()Z

    .line 944
    .line 945
    .line 946
    move-result p0

    .line 947
    if-eqz p0, :cond_31

    .line 948
    .line 949
    const-string p0, "text.PROOFREAD_MORE_RESULTS"

    .line 950
    .line 951
    invoke-static {p0}, Lswj;->c(Ljava/lang/String;)Lwoh;

    .line 952
    .line 953
    .line 954
    move-result-object p0

    .line 955
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 956
    .line 957
    .line 958
    move-result-object p0

    .line 959
    goto :goto_a

    .line 960
    :cond_30
    instance-of p0, p1, Lsuy;

    .line 961
    .line 962
    if-nez p0, :cond_31

    .line 963
    .line 964
    instance-of p0, p1, Lsuz;

    .line 965
    .line 966
    if-eqz p0, :cond_32

    .line 967
    .line 968
    :cond_31
    sget-object p0, Lacuo;->a:Lacuo;

    .line 969
    .line 970
    goto :goto_a

    .line 971
    :cond_32
    instance-of p0, p1, Lsuk;

    .line 972
    .line 973
    if-eqz p0, :cond_33

    .line 974
    .line 975
    invoke-static {p1}, Lsuo;->d(Lswa;)Ljava/util/List;

    .line 976
    .line 977
    .line 978
    move-result-object p0

    .line 979
    goto :goto_a

    .line 980
    :cond_33
    instance-of p0, p1, Lsva;

    .line 981
    .line 982
    if-eqz p0, :cond_35

    .line 983
    .line 984
    sget-object p0, Lacuo;->a:Lacuo;

    .line 985
    .line 986
    :goto_a
    move-object v1, p0

    .line 987
    sget-object p0, Lsuo;->b:Lxhg;

    .line 988
    .line 989
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 990
    .line 991
    .line 992
    move-result-object p0

    .line 993
    const-string p2, "fulfill$<anonymous>"

    .line 994
    .line 995
    const/16 v0, 0x68

    .line 996
    .line 997
    invoke-interface {p0, v6, p2, v0, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 998
    .line 999
    .line 1000
    move-result-object p0

    .line 1001
    check-cast p0, Lxhd;

    .line 1002
    .line 1003
    check-cast p1, Lswa;

    .line 1004
    .line 1005
    invoke-virtual {p1}, Lswa;->toString()Ljava/lang/String;

    .line 1006
    .line 1007
    .line 1008
    move-result-object p1

    .line 1009
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 1010
    .line 1011
    .line 1012
    move-result-object p2

    .line 1013
    const-string v0, "Fulfilling %s as %s [SD]"

    .line 1014
    .line 1015
    invoke-interface {p0, v0, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1016
    .line 1017
    .line 1018
    :cond_34
    return-object v1

    .line 1019
    :cond_35
    new-instance p0, Lacti;

    .line 1020
    .line 1021
    invoke-direct {p0}, Lacti;-><init>()V

    .line 1022
    .line 1023
    .line 1024
    throw p0
.end method
