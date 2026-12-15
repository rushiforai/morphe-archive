.class public final synthetic Lirf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lirf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lirf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget v0, p0, Lirf;->$cid:I

    .line 2
    .line 3
    const-string v1, "p0"

    .line 4
    .line 5
    const-string v2, "<this>"

    .line 6
    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Lojj;

    .line 11
    .line 12
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :pswitch_0
    check-cast p1, Lojj;

    .line 25
    .line 26
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :pswitch_1
    check-cast p1, Lojj;

    .line 39
    .line 40
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 41
    .line 42
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :pswitch_2
    check-cast p1, Lojj;

    .line 53
    .line 54
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :pswitch_3
    check-cast p1, Ljava/lang/Float;

    .line 61
    .line 62
    sget-object v0, Lizu;->a:Lj$/time/Duration;

    .line 63
    .line 64
    invoke-virtual {p1}, Ljava/lang/Float;->intValue()I

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    int-to-float p1, p1

    .line 69
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast p0, Landroid/view/View;

    .line 72
    .line 73
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationX(F)V

    .line 74
    .line 75
    .line 76
    return-void

    .line 77
    :pswitch_4
    check-cast p1, Ljava/lang/Float;

    .line 78
    .line 79
    sget-object v0, Lizu;->a:Lj$/time/Duration;

    .line 80
    .line 81
    invoke-virtual {p1}, Ljava/lang/Float;->intValue()I

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    int-to-float p1, p1

    .line 86
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast p0, Landroid/view/View;

    .line 89
    .line 90
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationY(F)V

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :pswitch_5
    check-cast p1, Ljava/lang/Float;

    .line 95
    .line 96
    sget-object v0, Lizu;->a:Lj$/time/Duration;

    .line 97
    .line 98
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 99
    .line 100
    if-eqz p0, :cond_3

    .line 101
    .line 102
    invoke-virtual {p1}, Ljava/lang/Float;->intValue()I

    .line 103
    .line 104
    .line 105
    move-result p1

    .line 106
    int-to-float p1, p1

    .line 107
    check-cast p0, Landroid/view/View;

    .line 108
    .line 109
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationX(F)V

    .line 110
    .line 111
    .line 112
    return-void

    .line 113
    :pswitch_6
    check-cast p1, Ljava/lang/Float;

    .line 114
    .line 115
    sget-object v0, Lizu;->a:Lj$/time/Duration;

    .line 116
    .line 117
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 118
    .line 119
    if-eqz p0, :cond_3

    .line 120
    .line 121
    invoke-virtual {p1}, Ljava/lang/Float;->intValue()I

    .line 122
    .line 123
    .line 124
    move-result p1

    .line 125
    int-to-float p1, p1

    .line 126
    check-cast p0, Landroid/view/View;

    .line 127
    .line 128
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationX(F)V

    .line 129
    .line 130
    .line 131
    return-void

    .line 132
    :pswitch_7
    check-cast p1, Ljava/lang/Float;

    .line 133
    .line 134
    sget-object v0, Lizu;->a:Lj$/time/Duration;

    .line 135
    .line 136
    invoke-virtual {p1}, Ljava/lang/Float;->intValue()I

    .line 137
    .line 138
    .line 139
    move-result p1

    .line 140
    int-to-float p1, p1

    .line 141
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 142
    .line 143
    check-cast p0, Landroid/view/View;

    .line 144
    .line 145
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationX(F)V

    .line 146
    .line 147
    .line 148
    return-void

    .line 149
    :pswitch_8
    check-cast p1, Ljava/lang/Float;

    .line 150
    .line 151
    sget-object v0, Lizu;->a:Lj$/time/Duration;

    .line 152
    .line 153
    invoke-virtual {p1}, Ljava/lang/Float;->intValue()I

    .line 154
    .line 155
    .line 156
    move-result p1

    .line 157
    int-to-float p1, p1

    .line 158
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 159
    .line 160
    check-cast p0, Landroid/view/View;

    .line 161
    .line 162
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationX(F)V

    .line 163
    .line 164
    .line 165
    return-void

    .line 166
    :pswitch_9
    check-cast p1, Ljava/lang/Float;

    .line 167
    .line 168
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 169
    .line 170
    .line 171
    move-result p1

    .line 172
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast p0, Landroid/view/View;

    .line 175
    .line 176
    invoke-virtual {p0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 177
    .line 178
    .line 179
    return-void

    .line 180
    :pswitch_a
    check-cast p1, Lwyx;

    .line 181
    .line 182
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 183
    .line 184
    check-cast p0, Lizj;

    .line 185
    .line 186
    iget-object v0, p0, Lizj;->e:Lpnp;

    .line 187
    .line 188
    if-nez v0, :cond_0

    .line 189
    .line 190
    sget-object p0, Lizj;->l:Lxhg;

    .line 191
    .line 192
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    check-cast p0, Lxhd;

    .line 197
    .line 198
    const/16 p1, 0x17e

    .line 199
    .line 200
    const-string v0, "AbstractSearchExtension.java"

    .line 201
    .line 202
    const-string v1, "com/google/android/apps/inputmethod/libs/search/AbstractSearchExtension"

    .line 203
    .line 204
    const-string v2, "onAutoCompletionResults"

    .line 205
    .line 206
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    check-cast p0, Lxhd;

    .line 211
    .line 212
    const-string p1, "keyboard is null"

    .line 213
    .line 214
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    return-void

    .line 218
    :cond_0
    const/4 v1, 0x1

    .line 219
    invoke-static {p1, v1}, Lizj;->al(Ljava/util/List;I)Ljava/util/List;

    .line 220
    .line 221
    .line 222
    move-result-object p1

    .line 223
    invoke-virtual {p0}, Lizj;->an()Ljava/util/List;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    invoke-interface {p1, p0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 228
    .line 229
    .line 230
    invoke-interface {v0}, Lpnp;->Z()Lpni;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    if-eqz p0, :cond_3

    .line 235
    .line 236
    const/4 v0, 0x0

    .line 237
    const/4 v1, 0x0

    .line 238
    invoke-interface {p0, p1, v0, v1}, Lpni;->c(Ljava/util/List;Lozm;Z)V

    .line 239
    .line 240
    .line 241
    return-void

    .line 242
    :pswitch_b
    check-cast p1, Ljava/lang/Integer;

    .line 243
    .line 244
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 245
    .line 246
    .line 247
    move-result p1

    .line 248
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast p0, Liur;

    .line 251
    .line 252
    iget-object v0, p0, Liur;->g:Livf;

    .line 253
    .line 254
    invoke-virtual {v0}, Livf;->f()V

    .line 255
    .line 256
    .line 257
    const/16 v0, 0x28

    .line 258
    .line 259
    if-ne p1, v0, :cond_3

    .line 260
    .line 261
    iget-object p1, p0, Liur;->c:Liuw;

    .line 262
    .line 263
    iget-object p1, p1, Liuw;->a:Livu;

    .line 264
    .line 265
    if-eqz p1, :cond_1

    .line 266
    .line 267
    invoke-virtual {p1}, Livu;->b()V

    .line 268
    .line 269
    .line 270
    :cond_1
    invoke-virtual {p0}, Liur;->p()V

    .line 271
    .line 272
    .line 273
    goto :goto_0

    .line 274
    :pswitch_c
    check-cast p1, Lojj;

    .line 275
    .line 276
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 277
    .line 278
    check-cast p0, Loki;

    .line 279
    .line 280
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 281
    .line 282
    .line 283
    goto :goto_0

    .line 284
    :pswitch_d
    check-cast p1, Lkzf;

    .line 285
    .line 286
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 287
    .line 288
    check-cast p0, Lwys;

    .line 289
    .line 290
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 291
    .line 292
    .line 293
    goto :goto_0

    .line 294
    :pswitch_e
    check-cast p1, Lkzg;

    .line 295
    .line 296
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 297
    .line 298
    check-cast p0, Laawz;

    .line 299
    .line 300
    invoke-virtual {p0}, Laawz;->O()V

    .line 301
    .line 302
    .line 303
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 304
    .line 305
    check-cast p0, Lkze;

    .line 306
    .line 307
    sget-object v0, Lkze;->a:Lkze;

    .line 308
    .line 309
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    iget-object v0, p0, Lkze;->b:Laaxu;

    .line 313
    .line 314
    invoke-interface {v0}, Laaxu;->c()Z

    .line 315
    .line 316
    .line 317
    move-result v1

    .line 318
    if-nez v1, :cond_2

    .line 319
    .line 320
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 321
    .line 322
    .line 323
    move-result-object v0

    .line 324
    iput-object v0, p0, Lkze;->b:Laaxu;

    .line 325
    .line 326
    :cond_2
    iget-object p0, p0, Lkze;->b:Laaxu;

    .line 327
    .line 328
    invoke-interface {p0, p1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 329
    .line 330
    .line 331
    goto :goto_0

    .line 332
    :pswitch_f
    check-cast p1, Landroid/content/Context;

    .line 333
    .line 334
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 335
    .line 336
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 337
    .line 338
    .line 339
    goto :goto_0

    .line 340
    :pswitch_10
    check-cast p1, Landroid/content/Context;

    .line 341
    .line 342
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 343
    .line 344
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 345
    .line 346
    .line 347
    goto :goto_0

    .line 348
    :pswitch_11
    check-cast p1, Lojj;

    .line 349
    .line 350
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 351
    .line 352
    invoke-interface {p0, p1}, Lsmi;->f(Lojj;)V

    .line 353
    .line 354
    .line 355
    goto :goto_0

    .line 356
    :pswitch_12
    check-cast p1, Lojj;

    .line 357
    .line 358
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 359
    .line 360
    check-cast p0, Loki;

    .line 361
    .line 362
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 363
    .line 364
    .line 365
    goto :goto_0

    .line 366
    :pswitch_13
    check-cast p1, Lojj;

    .line 367
    .line 368
    iget-object p0, p0, Lirf;->a:Ljava/lang/Object;

    .line 369
    .line 370
    invoke-interface {p0, p1}, Lsmi;->f(Lojj;)V

    .line 371
    .line 372
    .line 373
    :cond_3
    :goto_0
    return-void

    .line 374
    nop

    .line 375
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lirf;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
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
