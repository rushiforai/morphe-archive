.class public final Lknk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsmk;


# static fields
.field private static final c:Lxhg;


# instance fields
.field public volatile a:Z

.field public volatile b:Z

.field private final d:Lsmh;

.field private final e:Ljava/util/function/Consumer;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/ime/UniversalDictationHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lknk;->c:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lsmh;Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lknk;->d:Lsmh;

    .line 5
    .line 6
    iput-object p2, p0, Lknk;->e:Ljava/util/function/Consumer;

    .line 7
    .line 8
    return-void
.end method

.method private final k()V
    .locals 1

    .line 1
    iget-object v0, p0, Lknk;->d:Lsmh;

    .line 2
    .line 3
    invoke-interface {v0}, Lsmh;->fX()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Lknk;->a:Z

    .line 8
    .line 9
    iput-boolean v0, p0, Lknk;->b:Z

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lknk;->a:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Lknk;->k()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final c(Lsna;)V
    .locals 0

    .line 1
    iget-boolean p1, p0, Lknk;->a:Z

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Lknk;->k()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final d(Lqge;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final e(Z)V
    .locals 4

    .line 1
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lqey;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    const v2, 0x7fffffff

    .line 9
    .line 10
    .line 11
    const/16 v3, -0x27c5

    .line 12
    .line 13
    invoke-direct {v0, v3, v1, p1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    new-instance p1, Lojj;

    .line 17
    .line 18
    invoke-direct {p1}, Lojj;-><init>()V

    .line 19
    .line 20
    .line 21
    sget-object v1, Lqdz;->a:Lqdz;

    .line 22
    .line 23
    iput-object v1, p1, Lojj;->a:Lqdz;

    .line 24
    .line 25
    invoke-virtual {p1}, Lojj;->r()V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p1, v0}, Lojj;->o(Lqey;)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lknk;->e:Ljava/util/function/Consumer;

    .line 32
    .line 33
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    return-void
.end method

.method public final f(Lsmj;)V
    .locals 4

    .line 1
    new-instance v0, Lqey;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const v2, 0x7fffffff

    .line 5
    .line 6
    .line 7
    const/16 v3, -0x27c3

    .line 8
    .line 9
    invoke-direct {v0, v3, v1, p1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iget-object p0, p0, Lknk;->e:Ljava/util/function/Consumer;

    .line 17
    .line 18
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final g(Lojj;)Z
    .locals 13

    .line 1
    iget-object p1, p1, Lojj;->b:[Lqey;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    aget-object p1, p1, v0

    .line 5
    .line 6
    iget v1, p1, Lqey;->c:I

    .line 7
    .line 8
    const-string v2, "handle"

    .line 9
    .line 10
    const-string v3, "com/google/android/apps/inputmethod/libs/universaldictation/ime/UniversalDictationHandler"

    .line 11
    .line 12
    const/4 v4, 0x1

    .line 13
    const-string v5, "UniversalDictationHandler.java"

    .line 14
    .line 15
    packed-switch v1, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    :pswitch_0
    return v0

    .line 19
    :pswitch_1
    sget-object v0, Lknk;->c:Lxhg;

    .line 20
    .line 21
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lxhd;

    .line 26
    .line 27
    const/16 v1, 0x54

    .line 28
    .line 29
    invoke-interface {v0, v3, v2, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lxhd;

    .line 34
    .line 35
    const-string v1, "ON_VOICE_START [UD]"

    .line 36
    .line 37
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    iput-boolean v4, p0, Lknk;->a:Z

    .line 41
    .line 42
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 43
    .line 44
    instance-of v0, p1, Ljava/util/Map;

    .line 45
    .line 46
    if-eqz v0, :cond_6

    .line 47
    .line 48
    check-cast p1, Ljava/util/Map;

    .line 49
    .line 50
    const-string v0, "ime"

    .line 51
    .line 52
    invoke-interface {p1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    const-string v1, "reconversion_chips"

    .line 57
    .line 58
    invoke-interface {p1, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    instance-of v1, v0, Lzhb;

    .line 63
    .line 64
    if-eqz v1, :cond_6

    .line 65
    .line 66
    check-cast v0, Lzhb;

    .line 67
    .line 68
    instance-of v1, p1, Ljava/lang/Boolean;

    .line 69
    .line 70
    if-eqz v1, :cond_6

    .line 71
    .line 72
    check-cast p1, Ljava/lang/Boolean;

    .line 73
    .line 74
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    iput-boolean p1, p0, Lknk;->b:Z

    .line 79
    .line 80
    iget-object p0, p0, Lknk;->d:Lsmh;

    .line 81
    .line 82
    invoke-interface {p0, v0}, Lsmh;->f(Lzhb;)V

    .line 83
    .line 84
    .line 85
    goto/16 :goto_2

    .line 86
    .line 87
    :pswitch_2
    sget-object p1, Lknk;->c:Lxhg;

    .line 88
    .line 89
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    check-cast p1, Lxhd;

    .line 94
    .line 95
    const/16 v0, 0x61

    .line 96
    .line 97
    invoke-interface {p1, v3, v2, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    check-cast p1, Lxhd;

    .line 102
    .line 103
    const-string v0, "ON_LISTENING_STOP [UD]"

    .line 104
    .line 105
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    iget-object p0, p0, Lknk;->d:Lsmh;

    .line 109
    .line 110
    invoke-interface {p0}, Lsmh;->fW()V

    .line 111
    .line 112
    .line 113
    goto/16 :goto_2

    .line 114
    .line 115
    :pswitch_3
    sget-object p1, Lknk;->c:Lxhg;

    .line 116
    .line 117
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    check-cast p1, Lxhd;

    .line 122
    .line 123
    const/16 v0, 0x66

    .line 124
    .line 125
    invoke-interface {p1, v3, v2, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    check-cast p1, Lxhd;

    .line 130
    .line 131
    const-string v0, "ON_VOICE_PAUSE [UD]"

    .line 132
    .line 133
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    iget-object p0, p0, Lknk;->d:Lsmh;

    .line 137
    .line 138
    invoke-interface {p0}, Lsmh;->e()V

    .line 139
    .line 140
    .line 141
    goto/16 :goto_2

    .line 142
    .line 143
    :pswitch_4
    sget-object p1, Lknk;->c:Lxhg;

    .line 144
    .line 145
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    check-cast p1, Lxhd;

    .line 150
    .line 151
    const/16 v0, 0x6b

    .line 152
    .line 153
    invoke-interface {p1, v3, v2, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object p1

    .line 157
    check-cast p1, Lxhd;

    .line 158
    .line 159
    const-string v0, "ON_VOICE_STOP [UD]"

    .line 160
    .line 161
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    invoke-direct {p0}, Lknk;->k()V

    .line 165
    .line 166
    .line 167
    goto/16 :goto_2

    .line 168
    .line 169
    :pswitch_5
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 170
    .line 171
    instance-of v1, p1, Ljava/util/Map;

    .line 172
    .line 173
    if-eqz v1, :cond_7

    .line 174
    .line 175
    check-cast p1, Ljava/util/Map;

    .line 176
    .line 177
    const-string v1, "input_context"

    .line 178
    .line 179
    invoke-interface {p1, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    const-string v2, "mode"

    .line 184
    .line 185
    invoke-interface {p1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v2

    .line 189
    const-string v3, "asr_session_id"

    .line 190
    .line 191
    invoke-interface {p1, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object p1

    .line 195
    instance-of v3, v1, Labhx;

    .line 196
    .line 197
    if-eqz v3, :cond_7

    .line 198
    .line 199
    check-cast v1, Labhx;

    .line 200
    .line 201
    instance-of v3, v2, Lsmg;

    .line 202
    .line 203
    if-eqz v3, :cond_7

    .line 204
    .line 205
    check-cast v2, Lsmg;

    .line 206
    .line 207
    instance-of v3, p1, Ljava/lang/String;

    .line 208
    .line 209
    if-eqz v3, :cond_7

    .line 210
    .line 211
    check-cast p1, Ljava/lang/String;

    .line 212
    .line 213
    sget-object v0, Lkrs;->a:Lkrs;

    .line 214
    .line 215
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 216
    .line 217
    .line 218
    move-result-wide v5

    .line 219
    iget-wide v7, v0, Lkrs;->e:J

    .line 220
    .line 221
    const-wide/16 v9, 0x0

    .line 222
    .line 223
    cmp-long v3, v7, v9

    .line 224
    .line 225
    if-gtz v3, :cond_5

    .line 226
    .line 227
    iput-wide v5, v0, Lkrs;->e:J

    .line 228
    .line 229
    iget-wide v7, v0, Lkrs;->b:J

    .line 230
    .line 231
    cmp-long v3, v7, v9

    .line 232
    .line 233
    if-lez v3, :cond_2

    .line 234
    .line 235
    iget-wide v7, v0, Lkrs;->b:J

    .line 236
    .line 237
    sub-long v7, v5, v7

    .line 238
    .line 239
    iget-object v3, v0, Lkrs;->j:Lqhw;

    .line 240
    .line 241
    sget-object v11, Lkrh;->J:Lkrh;

    .line 242
    .line 243
    invoke-interface {v3, v11, v7, v8}, Lqhw;->p(Lqif;J)V

    .line 244
    .line 245
    .line 246
    sget-object v11, Lktg;->f:Lktg;

    .line 247
    .line 248
    iget-object v12, v0, Lkrs;->f:Lktg;

    .line 249
    .line 250
    invoke-virtual {v11, v12}, Lktg;->equals(Ljava/lang/Object;)Z

    .line 251
    .line 252
    .line 253
    move-result v11

    .line 254
    if-eqz v11, :cond_0

    .line 255
    .line 256
    sget-object v11, Lkrh;->k:Lkrh;

    .line 257
    .line 258
    invoke-interface {v3, v11, v7, v8}, Lqhw;->p(Lqif;J)V

    .line 259
    .line 260
    .line 261
    goto :goto_0

    .line 262
    :cond_0
    iget-object v11, v0, Lkrs;->f:Lktg;

    .line 263
    .line 264
    sget-object v12, Lktg;->b:Lktg;

    .line 265
    .line 266
    invoke-static {v11, v12}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 267
    .line 268
    .line 269
    move-result v11

    .line 270
    if-eqz v11, :cond_1

    .line 271
    .line 272
    sget-object v11, Lkrh;->u:Lkrh;

    .line 273
    .line 274
    invoke-interface {v3, v11, v7, v8}, Lqhw;->p(Lqif;J)V

    .line 275
    .line 276
    .line 277
    goto :goto_0

    .line 278
    :cond_1
    iget-object v11, v0, Lkrs;->f:Lktg;

    .line 279
    .line 280
    sget-object v12, Lktg;->d:Lktg;

    .line 281
    .line 282
    invoke-static {v11, v12}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 283
    .line 284
    .line 285
    move-result v11

    .line 286
    if-eqz v11, :cond_2

    .line 287
    .line 288
    sget-object v11, Lkrh;->H:Lkrh;

    .line 289
    .line 290
    invoke-interface {v3, v11, v7, v8}, Lqhw;->p(Lqif;J)V

    .line 291
    .line 292
    .line 293
    :cond_2
    :goto_0
    iget-wide v7, v0, Lkrs;->d:J

    .line 294
    .line 295
    cmp-long v3, v7, v9

    .line 296
    .line 297
    if-lez v3, :cond_5

    .line 298
    .line 299
    iget-wide v7, v0, Lkrs;->d:J

    .line 300
    .line 301
    sub-long/2addr v5, v7

    .line 302
    iget-object v3, v0, Lkrs;->j:Lqhw;

    .line 303
    .line 304
    sget-object v7, Lkrh;->K:Lkrh;

    .line 305
    .line 306
    invoke-interface {v3, v7, v5, v6}, Lqhw;->p(Lqif;J)V

    .line 307
    .line 308
    .line 309
    sget-object v7, Lktg;->f:Lktg;

    .line 310
    .line 311
    iget-object v8, v0, Lkrs;->f:Lktg;

    .line 312
    .line 313
    invoke-virtual {v7, v8}, Lktg;->equals(Ljava/lang/Object;)Z

    .line 314
    .line 315
    .line 316
    move-result v7

    .line 317
    if-eqz v7, :cond_3

    .line 318
    .line 319
    sget-object v0, Lkrh;->l:Lkrh;

    .line 320
    .line 321
    invoke-interface {v3, v0, v5, v6}, Lqhw;->p(Lqif;J)V

    .line 322
    .line 323
    .line 324
    goto :goto_1

    .line 325
    :cond_3
    iget-object v7, v0, Lkrs;->f:Lktg;

    .line 326
    .line 327
    sget-object v8, Lktg;->b:Lktg;

    .line 328
    .line 329
    invoke-static {v7, v8}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 330
    .line 331
    .line 332
    move-result v7

    .line 333
    if-eqz v7, :cond_4

    .line 334
    .line 335
    sget-object v0, Lkrh;->v:Lkrh;

    .line 336
    .line 337
    invoke-interface {v3, v0, v5, v6}, Lqhw;->p(Lqif;J)V

    .line 338
    .line 339
    .line 340
    goto :goto_1

    .line 341
    :cond_4
    iget-object v0, v0, Lkrs;->f:Lktg;

    .line 342
    .line 343
    sget-object v7, Lktg;->d:Lktg;

    .line 344
    .line 345
    invoke-static {v0, v7}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 346
    .line 347
    .line 348
    move-result v0

    .line 349
    if-eqz v0, :cond_5

    .line 350
    .line 351
    sget-object v0, Lkrh;->I:Lkrh;

    .line 352
    .line 353
    invoke-interface {v3, v0, v5, v6}, Lqhw;->p(Lqif;J)V

    .line 354
    .line 355
    .line 356
    :cond_5
    :goto_1
    iget-object p0, p0, Lknk;->d:Lsmh;

    .line 357
    .line 358
    invoke-interface {p0, v1, v2, p1}, Lsmh;->j(Labhx;Lsmg;Ljava/lang/String;)V

    .line 359
    .line 360
    .line 361
    :cond_6
    :goto_2
    move v0, v4

    .line 362
    :cond_7
    return v0

    .line 363
    :pswitch_data_0
    .packed-switch -0x27c2
        :pswitch_5
        :pswitch_0
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method

.method public final h()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lknk;->a:Z

    .line 2
    .line 3
    return p0
.end method

.method public final i(I)Z
    .locals 0

    .line 1
    const/16 p0, -0x27bd

    .line 2
    .line 3
    if-eq p1, p0, :cond_0

    .line 4
    .line 5
    const/16 p0, -0x27be

    .line 6
    .line 7
    if-eq p1, p0, :cond_0

    .line 8
    .line 9
    const/16 p0, -0x27bf

    .line 10
    .line 11
    if-eq p1, p0, :cond_0

    .line 12
    .line 13
    const/16 p0, -0x27c0

    .line 14
    .line 15
    if-eq p1, p0, :cond_0

    .line 16
    .line 17
    const/16 p0, -0x27c2

    .line 18
    .line 19
    if-eq p1, p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method

.method public final j()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lknk;->b:Z

    .line 2
    .line 3
    return p0
.end method

.method public final synthetic l()[B
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic m(Lsme;)[B
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
