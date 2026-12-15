.class public final synthetic Lhtx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field public final synthetic a:Lhtz;

.field public final synthetic b:Z


# direct methods
.method public synthetic constructor <init>(Lhtz;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhtx;->a:Lhtz;

    .line 5
    .line 6
    iput-boolean p2, p0, Lhtx;->b:Z

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Landroid/view/View;

    .line 6
    .line 7
    const v2, 0x7f0b0084

    .line 8
    .line 9
    .line 10
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    if-eqz v2, :cond_f

    .line 15
    .line 16
    iget-boolean v3, v0, Lhtx;->b:Z

    .line 17
    .line 18
    sget-object v4, Lhwk;->ad:Lomh;

    .line 19
    .line 20
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    check-cast v4, Ljava/lang/Boolean;

    .line 25
    .line 26
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    const/4 v5, 0x1

    .line 31
    if-eqz v4, :cond_0

    .line 32
    .line 33
    if-eqz v3, :cond_f

    .line 34
    .line 35
    move v3, v5

    .line 36
    :cond_0
    sget-object v4, Lhvc;->a:Lj$/time/Duration;

    .line 37
    .line 38
    invoke-virtual {v2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    invoke-static {v4}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    const-string v7, "on_device_proofread_access_point_tooltip_shown"

    .line 47
    .line 48
    const/4 v8, 0x0

    .line 49
    invoke-virtual {v6, v7, v8, v8}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 50
    .line 51
    .line 52
    move-result v7

    .line 53
    const/4 v9, 0x2

    .line 54
    const-wide/16 v10, 0x0

    .line 55
    .line 56
    const-string v12, "jarvis_access_point_tooltip_show_timestamp"

    .line 57
    .line 58
    if-nez v7, :cond_1

    .line 59
    .line 60
    if-nez v3, :cond_2

    .line 61
    .line 62
    :cond_1
    const-string v7, "times_jarvis_access_point_tooltip_shown"

    .line 63
    .line 64
    invoke-virtual {v6, v7, v8}, Lcgm;->b(Ljava/lang/String;I)I

    .line 65
    .line 66
    .line 67
    move-result v7

    .line 68
    if-ge v7, v9, :cond_3

    .line 69
    .line 70
    invoke-virtual {v6, v12}, Lqzm;->al(Ljava/lang/String;)Z

    .line 71
    .line 72
    .line 73
    move-result v7

    .line 74
    if-eqz v7, :cond_2

    .line 75
    .line 76
    invoke-virtual {v6, v12, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 77
    .line 78
    .line 79
    move-result-wide v13

    .line 80
    invoke-static {v6, v12, v13, v14}, Lhvc;->c(Lqzm;Ljava/lang/String;J)Z

    .line 81
    .line 82
    .line 83
    move-result v7

    .line 84
    if-eqz v7, :cond_2

    .line 85
    .line 86
    sget-object v7, Lhvc;->b:Lj$/time/Duration;

    .line 87
    .line 88
    invoke-static {v13, v14, v7}, Lhvc;->a(JLj$/time/Duration;)I

    .line 89
    .line 90
    .line 91
    move-result v7

    .line 92
    if-ltz v7, :cond_3

    .line 93
    .line 94
    :cond_2
    move v7, v5

    .line 95
    goto :goto_0

    .line 96
    :cond_3
    move v7, v8

    .line 97
    :goto_0
    sget-object v13, Lhwk;->t:Lomh;

    .line 98
    .line 99
    invoke-interface {v13}, Lomh;->g()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v14

    .line 103
    check-cast v14, Ljava/lang/Boolean;

    .line 104
    .line 105
    invoke-virtual {v14}, Ljava/lang/Boolean;->booleanValue()Z

    .line 106
    .line 107
    .line 108
    move-result v14

    .line 109
    if-eqz v14, :cond_6

    .line 110
    .line 111
    const-string v14, "times_writing_tools_reminder_tooltip_shown"

    .line 112
    .line 113
    invoke-virtual {v6, v14, v8}, Lcgm;->b(Ljava/lang/String;I)I

    .line 114
    .line 115
    .line 116
    move-result v14

    .line 117
    if-ge v14, v9, :cond_6

    .line 118
    .line 119
    const-string v9, "jarvis_jarvis_writing_tools_last_used_timestamp"

    .line 120
    .line 121
    invoke-virtual {v6, v9, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 122
    .line 123
    .line 124
    move-result-wide v14

    .line 125
    cmp-long v9, v14, v10

    .line 126
    .line 127
    const-wide/16 v16, 0x7

    .line 128
    .line 129
    if-nez v9, :cond_4

    .line 130
    .line 131
    invoke-virtual {v6, v12, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 132
    .line 133
    .line 134
    move-result-wide v9

    .line 135
    invoke-static {v6, v12, v9, v10}, Lhvc;->c(Lqzm;Ljava/lang/String;J)Z

    .line 136
    .line 137
    .line 138
    move-result v11

    .line 139
    if-eqz v11, :cond_6

    .line 140
    .line 141
    invoke-static/range {v16 .. v17}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 142
    .line 143
    .line 144
    move-result-object v11

    .line 145
    invoke-static {v9, v10, v11}, Lhvc;->a(JLj$/time/Duration;)I

    .line 146
    .line 147
    .line 148
    move-result v9

    .line 149
    if-ltz v9, :cond_6

    .line 150
    .line 151
    goto :goto_1

    .line 152
    :cond_4
    invoke-static/range {v16 .. v17}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 153
    .line 154
    .line 155
    move-result-object v9

    .line 156
    invoke-static {v14, v15, v9}, Lhvc;->a(JLj$/time/Duration;)I

    .line 157
    .line 158
    .line 159
    move-result v9

    .line 160
    if-ltz v9, :cond_6

    .line 161
    .line 162
    const-string v9, "writing_tools_reminder_tooltip_show_timestamp"

    .line 163
    .line 164
    invoke-virtual {v6, v9, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 165
    .line 166
    .line 167
    move-result-wide v10

    .line 168
    invoke-static {v6, v9, v10, v11}, Lhvc;->c(Lqzm;Ljava/lang/String;J)Z

    .line 169
    .line 170
    .line 171
    move-result v9

    .line 172
    if-eqz v9, :cond_5

    .line 173
    .line 174
    sget-object v9, Lhvc;->b:Lj$/time/Duration;

    .line 175
    .line 176
    invoke-static {v10, v11, v9}, Lhvc;->a(JLj$/time/Duration;)I

    .line 177
    .line 178
    .line 179
    move-result v9

    .line 180
    if-ltz v9, :cond_6

    .line 181
    .line 182
    :cond_5
    :goto_1
    move v8, v5

    .line 183
    :cond_6
    if-nez v7, :cond_7

    .line 184
    .line 185
    if-eqz v8, :cond_f

    .line 186
    .line 187
    :cond_7
    invoke-virtual {v2}, Landroid/view/View;->isShown()Z

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    if-eqz v8, :cond_f

    .line 192
    .line 193
    invoke-virtual {v2}, Landroid/view/View;->getMeasuredWidth()I

    .line 194
    .line 195
    .line 196
    move-result v8

    .line 197
    if-eqz v8, :cond_f

    .line 198
    .line 199
    invoke-static {}, Loyz;->a()Loyq;

    .line 200
    .line 201
    .line 202
    move-result-object v8

    .line 203
    const-string v9, "JARVIS_ACCESS_POINT_TOOLTIP"

    .line 204
    .line 205
    invoke-virtual {v8, v9}, Loyq;->s(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    sget-object v9, Loyw;->a:Loyw;

    .line 209
    .line 210
    iput-object v9, v8, Loyq;->a:Loyw;

    .line 211
    .line 212
    iput-object v2, v8, Loyq;->d:Landroid/view/View;

    .line 213
    .line 214
    if-eqz v7, :cond_a

    .line 215
    .line 216
    invoke-static {}, Losq;->c()Losq;

    .line 217
    .line 218
    .line 219
    move-result-object v9

    .line 220
    invoke-virtual {v9}, Losq;->l()I

    .line 221
    .line 222
    .line 223
    move-result v9

    .line 224
    if-ne v9, v5, :cond_8

    .line 225
    .line 226
    const v9, 0x7f0e0193

    .line 227
    .line 228
    .line 229
    goto :goto_2

    .line 230
    :cond_8
    invoke-interface {v13}, Lomh;->g()Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    move-result-object v9

    .line 234
    check-cast v9, Ljava/lang/Boolean;

    .line 235
    .line 236
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 237
    .line 238
    .line 239
    move-result v9

    .line 240
    if-eqz v9, :cond_9

    .line 241
    .line 242
    const v9, 0x7f0e0195

    .line 243
    .line 244
    .line 245
    goto :goto_2

    .line 246
    :cond_9
    const v9, 0x7f0e0194

    .line 247
    .line 248
    .line 249
    goto :goto_2

    .line 250
    :cond_a
    const v9, 0x7f0e0196

    .line 251
    .line 252
    .line 253
    :goto_2
    invoke-virtual {v8, v9}, Loyq;->A(I)V

    .line 254
    .line 255
    .line 256
    new-instance v9, Lffj;

    .line 257
    .line 258
    const/16 v10, 0xc

    .line 259
    .line 260
    invoke-direct {v9, v2, v10}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 261
    .line 262
    .line 263
    iput-object v9, v8, Loyq;->b:Loyy;

    .line 264
    .line 265
    invoke-virtual {v8, v5}, Loyq;->r(Z)V

    .line 266
    .line 267
    .line 268
    if-eqz v7, :cond_d

    .line 269
    .line 270
    invoke-static {}, Losq;->c()Losq;

    .line 271
    .line 272
    .line 273
    move-result-object v2

    .line 274
    invoke-virtual {v2}, Losq;->l()I

    .line 275
    .line 276
    .line 277
    move-result v2

    .line 278
    if-ne v2, v5, :cond_b

    .line 279
    .line 280
    const v2, 0x7f140531

    .line 281
    .line 282
    .line 283
    goto :goto_3

    .line 284
    :cond_b
    invoke-interface {v13}, Lomh;->g()Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    move-result-object v2

    .line 288
    check-cast v2, Ljava/lang/Boolean;

    .line 289
    .line 290
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 291
    .line 292
    .line 293
    move-result v2

    .line 294
    if-eqz v2, :cond_c

    .line 295
    .line 296
    const v2, 0x7f140547

    .line 297
    .line 298
    .line 299
    goto :goto_3

    .line 300
    :cond_c
    const v2, 0x7f140546

    .line 301
    .line 302
    .line 303
    :goto_3
    invoke-virtual {v4, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 304
    .line 305
    .line 306
    move-result-object v2

    .line 307
    goto :goto_4

    .line 308
    :cond_d
    const v2, 0x7f14056f

    .line 309
    .line 310
    .line 311
    invoke-virtual {v4, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v2

    .line 315
    :goto_4
    invoke-virtual {v8, v2}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 316
    .line 317
    .line 318
    sget-object v2, Loyx;->c:Loyx;

    .line 319
    .line 320
    iput-object v2, v8, Loyq;->h:Loyx;

    .line 321
    .line 322
    invoke-interface {v13}, Lomh;->g()Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object v2

    .line 326
    check-cast v2, Ljava/lang/Boolean;

    .line 327
    .line 328
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 329
    .line 330
    .line 331
    move-result v2

    .line 332
    if-eqz v2, :cond_e

    .line 333
    .line 334
    sget-object v2, Lhwk;->A:Lomh;

    .line 335
    .line 336
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object v2

    .line 340
    check-cast v2, Ljava/lang/Long;

    .line 341
    .line 342
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 343
    .line 344
    .line 345
    move-result-wide v9

    .line 346
    invoke-static {v9, v10}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 347
    .line 348
    .line 349
    move-result-object v2

    .line 350
    goto :goto_5

    .line 351
    :cond_e
    sget-object v2, Lhvc;->a:Lj$/time/Duration;

    .line 352
    .line 353
    :goto_5
    invoke-virtual {v8, v2}, Loyq;->p(Lj$/time/Duration;)V

    .line 354
    .line 355
    .line 356
    new-instance v2, Lggy;

    .line 357
    .line 358
    const/4 v9, 0x4

    .line 359
    invoke-direct {v2, v9}, Lggy;-><init>(I)V

    .line 360
    .line 361
    .line 362
    iput-object v2, v8, Loyq;->e:Loyv;

    .line 363
    .line 364
    new-instance v2, Lhvb;

    .line 365
    .line 366
    invoke-direct {v2, v7, v4, v6, v3}, Lhvb;-><init>(ZLandroid/content/Context;Lqzm;Z)V

    .line 367
    .line 368
    .line 369
    iput-object v2, v8, Loyq;->k:Ljava/lang/Runnable;

    .line 370
    .line 371
    new-instance v2, Lnwp;

    .line 372
    .line 373
    invoke-direct {v2, v7, v6, v5}, Lnwp;-><init>(ZLqzm;I)V

    .line 374
    .line 375
    .line 376
    iput-object v2, v8, Loyq;->j:Ljava/util/function/Consumer;

    .line 377
    .line 378
    invoke-virtual {v8}, Loyq;->a()Loyz;

    .line 379
    .line 380
    .line 381
    move-result-object v2

    .line 382
    invoke-static {v2}, Loyi;->a(Loyz;)V

    .line 383
    .line 384
    .line 385
    :cond_f
    iget-object v0, v0, Lhtx;->a:Lhtz;

    .line 386
    .line 387
    invoke-virtual {v0, v1}, Lhtz;->d(Landroid/view/View;)V

    .line 388
    .line 389
    .line 390
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
