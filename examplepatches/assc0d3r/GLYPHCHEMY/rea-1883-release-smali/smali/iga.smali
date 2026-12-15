.class public final Liga;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpvx;


# instance fields
.field final synthetic a:Lqhw;

.field public final synthetic b:Ligb;


# direct methods
.method public constructor <init>(Ligb;Lqhw;)V
    .locals 0

    .line 1
    iput-object p2, p0, Liga;->a:Lqhw;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liga;->b:Ligb;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final synthetic a(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic d(Lqgi;Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic e(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Lqgi;Landroid/view/View;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Liga;->b:Ligb;

    .line 2
    .line 3
    invoke-virtual {p0}, Ligb;->t()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Ligb;->g:Lj$/util/Optional;

    .line 7
    .line 8
    const/4 p1, 0x1

    .line 9
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    if-ne p1, p2, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lify;

    .line 20
    .line 21
    const/4 p1, 0x0

    .line 22
    invoke-virtual {p0, p1}, Lify;->a(Z)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final synthetic g(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic gw(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final gx(Lqge;Lqgi;Landroid/view/View;)V
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v6, v1, Liga;->b:Ligb;

    .line 4
    .line 5
    invoke-virtual {v6}, Lojv;->ag()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v2, Lqge;->b:Lqge;

    .line 10
    .line 11
    const-string v7, "onKeyboardViewShown"

    .line 12
    .line 13
    const-string v8, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguagePromptExtension$1"

    .line 14
    .line 15
    const-string v9, "NewLanguagePromptExtension.java"

    .line 16
    .line 17
    move-object/from16 v3, p1

    .line 18
    .line 19
    if-ne v3, v2, :cond_5

    .line 20
    .line 21
    if-eqz v0, :cond_5

    .line 22
    .line 23
    invoke-static {}, Lphn;->a()Lwyx;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    iget-object v0, v6, Ligb;->e:Lwyx;

    .line 28
    .line 29
    if-ne v0, v2, :cond_0

    .line 30
    .line 31
    sget-object v0, Ligb;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxhd;

    .line 38
    .line 39
    const/16 v1, 0x62

    .line 40
    .line 41
    invoke-interface {v0, v8, v7, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lxhd;

    .line 46
    .line 47
    const-string v1, "Not show new language banner: no change in enabled input method entries"

    .line 48
    .line 49
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :cond_0
    invoke-virtual {v6, v2}, Ligb;->e(Lwyx;)Lxaf;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-virtual {v3}, Lxaf;->size()I

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    const/4 v10, 0x2

    .line 62
    if-lt v0, v10, :cond_1

    .line 63
    .line 64
    iget-object v0, v6, Ligb;->b:Lphq;

    .line 65
    .line 66
    check-cast v0, Lpiq;

    .line 67
    .line 68
    iget-boolean v0, v0, Lpiq;->y:Z

    .line 69
    .line 70
    if-nez v0, :cond_1

    .line 71
    .line 72
    new-instance v0, Lazq;

    .line 73
    .line 74
    invoke-direct {v0, v3}, Lazq;-><init>(Ljava/util/Collection;)V

    .line 75
    .line 76
    .line 77
    iget-object v4, v6, Ligb;->f:Lxaf;

    .line 78
    .line 79
    invoke-virtual {v0, v4}, Lazq;->removeAll(Ljava/util/Collection;)Z

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0}, Lazq;->isEmpty()Z

    .line 83
    .line 84
    .line 85
    move-result v4

    .line 86
    if-nez v4, :cond_1

    .line 87
    .line 88
    invoke-static {v0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    goto :goto_0

    .line 93
    :cond_1
    sget-object v0, Lxej;->a:Lxej;

    .line 94
    .line 95
    :goto_0
    move-object v15, v0

    .line 96
    invoke-virtual {v15}, Lxaf;->isEmpty()Z

    .line 97
    .line 98
    .line 99
    move-result v0

    .line 100
    if-eqz v0, :cond_2

    .line 101
    .line 102
    sget-object v0, Ligb;->a:Lxhg;

    .line 103
    .line 104
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    check-cast v0, Lxhd;

    .line 109
    .line 110
    const/16 v1, 0x6d

    .line 111
    .line 112
    invoke-interface {v0, v8, v7, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    check-cast v0, Lxhd;

    .line 117
    .line 118
    const-string v1, "Not show new language banner: no new languages."

    .line 119
    .line 120
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    iput-object v2, v6, Ligb;->e:Lwyx;

    .line 124
    .line 125
    iput-object v3, v6, Ligb;->f:Lxaf;

    .line 126
    .line 127
    return-void

    .line 128
    :cond_2
    new-instance v11, Lify;

    .line 129
    .line 130
    invoke-virtual {v6}, Lojv;->af()Landroid/content/Context;

    .line 131
    .line 132
    .line 133
    move-result-object v12

    .line 134
    invoke-virtual {v6}, Lojv;->aj()Loki;

    .line 135
    .line 136
    .line 137
    move-result-object v13

    .line 138
    iget-object v14, v1, Liga;->a:Lqhw;

    .line 139
    .line 140
    new-instance v16, Lpjr;

    .line 141
    .line 142
    invoke-direct/range {v16 .. v16}, Lpjq;-><init>()V

    .line 143
    .line 144
    .line 145
    new-instance v0, Lhrg;

    .line 146
    .line 147
    const/4 v4, 0x6

    .line 148
    const/4 v5, 0x0

    .line 149
    invoke-direct/range {v0 .. v5}, Lhrg;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 150
    .line 151
    .line 152
    new-instance v2, Lhzy;

    .line 153
    .line 154
    const/16 v3, 0xc

    .line 155
    .line 156
    invoke-direct {v2, v1, v3}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 157
    .line 158
    .line 159
    move-object/from16 v17, v0

    .line 160
    .line 161
    move-object/from16 v18, v2

    .line 162
    .line 163
    invoke-direct/range {v11 .. v18}, Lify;-><init>(Landroid/content/Context;Loki;Lqhw;Lxaf;Lpjq;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 164
    .line 165
    .line 166
    iget-object v0, v11, Lify;->i:Loki;

    .line 167
    .line 168
    invoke-virtual {v0}, Loki;->j()Landroid/content/Context;

    .line 169
    .line 170
    .line 171
    move-result-object v1

    .line 172
    invoke-virtual {v0}, Loki;->l()Landroid/view/View;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    if-nez v0, :cond_3

    .line 177
    .line 178
    sget-object v0, Lify;->a:Lxhg;

    .line 179
    .line 180
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    check-cast v0, Lxhd;

    .line 185
    .line 186
    const/16 v1, 0x143

    .line 187
    .line 188
    const-string v2, "NewLanguageBanner.java"

    .line 189
    .line 190
    const-string v3, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguageBanner"

    .line 191
    .line 192
    const-string v4, "willBeOutOfScreen"

    .line 193
    .line 194
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    check-cast v0, Lxhd;

    .line 199
    .line 200
    const-string v1, "Keyboard holder not found."

    .line 201
    .line 202
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    goto :goto_1

    .line 206
    :cond_3
    new-instance v2, Landroid/widget/FrameLayout;

    .line 207
    .line 208
    invoke-direct {v2, v1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 209
    .line 210
    .line 211
    invoke-static {v1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 212
    .line 213
    .line 214
    move-result-object v1

    .line 215
    const v3, 0x7f0e0072

    .line 216
    .line 217
    .line 218
    const/4 v4, 0x0

    .line 219
    invoke-virtual {v1, v3, v2, v4}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    invoke-virtual {v11, v1}, Lify;->b(Landroid/view/View;)V

    .line 224
    .line 225
    .line 226
    invoke-static {}, Ltsh;->w()I

    .line 227
    .line 228
    .line 229
    move-result v2

    .line 230
    const/high16 v3, 0x40000000    # 2.0f

    .line 231
    .line 232
    invoke-static {v2, v3}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 233
    .line 234
    .line 235
    move-result v2

    .line 236
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 237
    .line 238
    .line 239
    move-result-object v3

    .line 240
    invoke-virtual {v3}, Ltsh;->r()I

    .line 241
    .line 242
    .line 243
    move-result v3

    .line 244
    const/high16 v4, -0x80000000

    .line 245
    .line 246
    invoke-static {v3, v4}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 247
    .line 248
    .line 249
    move-result v3

    .line 250
    invoke-virtual {v1, v2, v3}, Landroid/view/View;->measure(II)V

    .line 251
    .line 252
    .line 253
    new-array v2, v10, [I

    .line 254
    .line 255
    invoke-virtual {v0, v2}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredHeight()I

    .line 259
    .line 260
    .line 261
    move-result v0

    .line 262
    const/4 v1, 0x1

    .line 263
    aget v1, v2, v1

    .line 264
    .line 265
    if-gt v0, v1, :cond_4

    .line 266
    .line 267
    invoke-static {v11}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    iput-object v0, v6, Ligb;->g:Lj$/util/Optional;

    .line 272
    .line 273
    invoke-virtual {v6}, Ligb;->t()V

    .line 274
    .line 275
    .line 276
    iget-object v0, v6, Ligb;->c:Lycf;

    .line 277
    .line 278
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    new-instance v1, Lhzy;

    .line 282
    .line 283
    const/16 v2, 0xb

    .line 284
    .line 285
    invoke-direct {v1, v11, v2}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 286
    .line 287
    .line 288
    sget-object v2, Lifp;->g:Lomh;

    .line 289
    .line 290
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v2

    .line 294
    check-cast v2, Ljava/lang/Long;

    .line 295
    .line 296
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 297
    .line 298
    .line 299
    move-result-wide v2

    .line 300
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 301
    .line 302
    invoke-interface {v0, v1, v2, v3, v4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    iput-object v0, v6, Ligb;->h:Lycb;

    .line 307
    .line 308
    goto :goto_2

    .line 309
    :cond_4
    :goto_1
    sget-object v0, Ligb;->a:Lxhg;

    .line 310
    .line 311
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 312
    .line 313
    .line 314
    move-result-object v0

    .line 315
    check-cast v0, Lxhd;

    .line 316
    .line 317
    const/16 v1, 0x82

    .line 318
    .line 319
    invoke-interface {v0, v8, v7, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    check-cast v0, Lxhd;

    .line 324
    .line 325
    const-string v1, "Not show new language banner: will out of screen."

    .line 326
    .line 327
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 328
    .line 329
    .line 330
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 331
    .line 332
    .line 333
    move-result-object v0

    .line 334
    iput-object v0, v6, Ligb;->g:Lj$/util/Optional;

    .line 335
    .line 336
    goto :goto_2

    .line 337
    :cond_5
    sget-object v0, Ligb;->a:Lxhg;

    .line 338
    .line 339
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 340
    .line 341
    .line 342
    move-result-object v0

    .line 343
    check-cast v0, Lxhd;

    .line 344
    .line 345
    const/16 v1, 0x58

    .line 346
    .line 347
    invoke-interface {v0, v8, v7, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    check-cast v0, Lxhd;

    .line 352
    .line 353
    const-string v1, "Not show new language banner: not prime keyboard, or the extension not activated."

    .line 354
    .line 355
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    :goto_2
    return-void
.end method
