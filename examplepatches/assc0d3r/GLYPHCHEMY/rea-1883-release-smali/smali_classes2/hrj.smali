.class public final Lhrj;
.super Lku;
.source "PG"


# static fields
.field public static final synthetic A:I


# instance fields
.field private final B:Landroid/widget/TextView;

.field private final C:Landroid/widget/TextView;

.field private final D:Landroid/content/Context;

.field public final s:Landroid/view/View;

.field public final t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

.field public final u:Lhxx;

.field public final v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

.field public final w:I

.field public final x:I

.field public y:Z

.field public final synthetic z:Lhrk;


# direct methods
.method public constructor <init>(Lhrk;Landroid/view/View;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhrj;->z:Lhrk;

    .line 5
    .line 6
    invoke-direct {p0, p2}, Lku;-><init>(Landroid/view/View;)V

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Lhrj;->a:Landroid/view/View;

    .line 10
    .line 11
    const v0, 0x7f0b2a93

    .line 12
    .line 13
    .line 14
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    iput-object p1, p0, Lhrj;->s:Landroid/view/View;

    .line 19
    .line 20
    const p1, 0x7f0b078e

    .line 21
    .line 22
    .line 23
    invoke-virtual {p2, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 28
    .line 29
    iput-object p1, p0, Lhrj;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 30
    .line 31
    const p1, 0x7f0b042e

    .line 32
    .line 33
    .line 34
    invoke-virtual {p2, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lhxx;

    .line 39
    .line 40
    iput-object p1, p0, Lhrj;->u:Lhxx;

    .line 41
    .line 42
    const p1, 0x7f0b043c

    .line 43
    .line 44
    .line 45
    invoke-virtual {p2, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Landroid/widget/TextView;

    .line 50
    .line 51
    iput-object p1, p0, Lhrj;->B:Landroid/widget/TextView;

    .line 52
    .line 53
    const p1, 0x7f0b043b

    .line 54
    .line 55
    .line 56
    invoke-virtual {p2, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    check-cast p1, Landroid/widget/TextView;

    .line 61
    .line 62
    iput-object p1, p0, Lhrj;->C:Landroid/widget/TextView;

    .line 63
    .line 64
    const p1, 0x7f0b2a92

    .line 65
    .line 66
    .line 67
    invoke-virtual {p2, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    check-cast p1, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 72
    .line 73
    iput-object p1, p0, Lhrj;->v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 74
    .line 75
    const p1, 0x7f0b042f

    .line 76
    .line 77
    .line 78
    invoke-virtual {p2, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Landroid/widget/TextView;

    .line 83
    .line 84
    iget-object p2, p0, Lhrj;->a:Landroid/view/View;

    .line 85
    .line 86
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    iput-object p2, p0, Lhrj;->D:Landroid/content/Context;

    .line 91
    .line 92
    invoke-virtual {p1}, Landroid/widget/TextView;->getCurrentHintTextColor()I

    .line 93
    .line 94
    .line 95
    move-result p2

    .line 96
    iput p2, p0, Lhrj;->w:I

    .line 97
    .line 98
    invoke-virtual {p1}, Landroid/widget/TextView;->getCurrentTextColor()I

    .line 99
    .line 100
    .line 101
    move-result p1

    .line 102
    iput p1, p0, Lhrj;->x:I

    .line 103
    .line 104
    const/4 p1, 0x0

    .line 105
    invoke-virtual {p0, p1}, Lhrj;->H(Z)V

    .line 106
    .line 107
    .line 108
    return-void
.end method


# virtual methods
.method public final F(Lhpq;I)V
    .locals 13

    .line 1
    iget-object v0, p0, Lhrj;->s:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-static {v0, v2}, Lhpo;->d(Landroid/view/View;I)V

    .line 9
    .line 10
    .line 11
    iget-object v3, p0, Lhrj;->z:Lhrk;

    .line 12
    .line 13
    iget-object v5, v3, Lhrk;->o:Lhsn;

    .line 14
    .line 15
    const/16 v4, 0x8

    .line 16
    .line 17
    invoke-virtual {v5, v4}, Lhsn;->B(I)V

    .line 18
    .line 19
    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    iget-object v1, p0, Lhrj;->u:Lhxx;

    .line 23
    .line 24
    instance-of v6, v1, Landroid/view/View;

    .line 25
    .line 26
    if-eqz v6, :cond_0

    .line 27
    .line 28
    move-object v6, v1

    .line 29
    check-cast v6, Landroid/view/View;

    .line 30
    .line 31
    invoke-interface {v1}, Lhxx;->getText()Ljava/lang/CharSequence;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-nez v1, :cond_0

    .line 40
    .line 41
    const/16 v1, 0x800

    .line 42
    .line 43
    invoke-virtual {v6, v1}, Landroid/view/View;->sendAccessibilityEvent(I)V

    .line 44
    .line 45
    .line 46
    :cond_0
    iget-object v1, p0, Lhrj;->u:Lhxx;

    .line 47
    .line 48
    invoke-interface {v1}, Lhxx;->getText()Ljava/lang/CharSequence;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    invoke-static {v0, v1}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 53
    .line 54
    .line 55
    sget-object v0, Loum;->F:Lomh;

    .line 56
    .line 57
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Ljava/lang/Boolean;

    .line 62
    .line 63
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    const/4 v1, 0x1

    .line 68
    if-eqz v0, :cond_5

    .line 69
    .line 70
    iget-object v0, p0, Lhrj;->B:Landroid/widget/TextView;

    .line 71
    .line 72
    if-eqz v0, :cond_5

    .line 73
    .line 74
    iget-object v6, p1, Lhpq;->h:Lovr;

    .line 75
    .line 76
    sget-object v7, Lovr;->d:Lovr;

    .line 77
    .line 78
    if-eq v6, v7, :cond_1

    .line 79
    .line 80
    sget-object v7, Lovr;->e:Lovr;

    .line 81
    .line 82
    if-eq v6, v7, :cond_1

    .line 83
    .line 84
    move v6, v2

    .line 85
    goto :goto_0

    .line 86
    :cond_1
    move v6, v1

    .line 87
    :goto_0
    if-eq v1, v6, :cond_2

    .line 88
    .line 89
    move v7, v4

    .line 90
    goto :goto_1

    .line 91
    :cond_2
    move v7, v2

    .line 92
    :goto_1
    invoke-virtual {v0, v7}, Landroid/widget/TextView;->setVisibility(I)V

    .line 93
    .line 94
    .line 95
    if-eqz v6, :cond_5

    .line 96
    .line 97
    iget-object v6, p1, Lhpq;->g:Lovu;

    .line 98
    .line 99
    sget-object v7, Lovu;->c:Lovu;

    .line 100
    .line 101
    if-ne v6, v7, :cond_3

    .line 102
    .line 103
    const v6, 0x7f140548

    .line 104
    .line 105
    .line 106
    invoke-virtual {v0, v6}, Landroid/widget/TextView;->setText(I)V

    .line 107
    .line 108
    .line 109
    goto :goto_2

    .line 110
    :cond_3
    sget-object v7, Lovu;->d:Lovu;

    .line 111
    .line 112
    if-ne v6, v7, :cond_4

    .line 113
    .line 114
    const v6, 0x7f140549

    .line 115
    .line 116
    .line 117
    invoke-virtual {v0, v6}, Landroid/widget/TextView;->setText(I)V

    .line 118
    .line 119
    .line 120
    goto :goto_2

    .line 121
    :cond_4
    const v6, 0x7f14054a

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0, v6}, Landroid/widget/TextView;->setText(I)V

    .line 125
    .line 126
    .line 127
    :cond_5
    :goto_2
    iget-object v0, p0, Lhrj;->C:Landroid/widget/TextView;

    .line 128
    .line 129
    if-eqz v0, :cond_7

    .line 130
    .line 131
    iget-boolean v6, p1, Lhpq;->j:Z

    .line 132
    .line 133
    if-eqz v6, :cond_6

    .line 134
    .line 135
    sget-object v6, Loum;->E:Lomh;

    .line 136
    .line 137
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    check-cast v6, Ljava/lang/Boolean;

    .line 142
    .line 143
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 144
    .line 145
    .line 146
    move-result v6

    .line 147
    if-eqz v6, :cond_6

    .line 148
    .line 149
    move v6, v2

    .line 150
    goto :goto_3

    .line 151
    :cond_6
    move v6, v4

    .line 152
    :goto_3
    invoke-virtual {v0, v6}, Landroid/widget/TextView;->setVisibility(I)V

    .line 153
    .line 154
    .line 155
    const v6, 0x7f140563

    .line 156
    .line 157
    .line 158
    invoke-virtual {v0, v6}, Landroid/widget/TextView;->setText(I)V

    .line 159
    .line 160
    .line 161
    :cond_7
    invoke-virtual {p0}, Lhrj;->G()V

    .line 162
    .line 163
    .line 164
    iget-object v0, p1, Lhpq;->g:Lovu;

    .line 165
    .line 166
    sget-object v6, Lovu;->l:Lovu;

    .line 167
    .line 168
    invoke-virtual {v0, v6}, Lovu;->equals(Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    if-eqz v0, :cond_8

    .line 173
    .line 174
    iget-object v0, p1, Lhpq;->d:Lj$/util/Optional;

    .line 175
    .line 176
    goto :goto_4

    .line 177
    :cond_8
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    :goto_4
    iget-object v6, p0, Lhrj;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 182
    .line 183
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 184
    .line 185
    .line 186
    move-result v7

    .line 187
    if-eq v1, v7, :cond_9

    .line 188
    .line 189
    move v7, v2

    .line 190
    goto :goto_5

    .line 191
    :cond_9
    move v7, v4

    .line 192
    :goto_5
    invoke-static {v6, v7}, Lhpo;->d(Landroid/view/View;I)V

    .line 193
    .line 194
    .line 195
    iget-object v6, p0, Lhrj;->v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 196
    .line 197
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 198
    .line 199
    .line 200
    move-result v7

    .line 201
    if-eq v1, v7, :cond_a

    .line 202
    .line 203
    move v7, v4

    .line 204
    goto :goto_6

    .line 205
    :cond_a
    move v7, v2

    .line 206
    :goto_6
    invoke-static {v6, v7}, Lhpo;->d(Landroid/view/View;I)V

    .line 207
    .line 208
    .line 209
    new-instance v6, Lgpw;

    .line 210
    .line 211
    const/16 v7, 0xb

    .line 212
    .line 213
    invoke-direct {v6, p0, v7}, Lgpw;-><init>(Ljava/lang/Object;I)V

    .line 214
    .line 215
    .line 216
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 217
    .line 218
    .line 219
    move-result v7

    .line 220
    if-ne v1, v7, :cond_b

    .line 221
    .line 222
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    iget-object v6, v6, Lgpw;->a:Ljava/lang/Object;

    .line 227
    .line 228
    new-instance v7, Lhri;

    .line 229
    .line 230
    invoke-direct {v7, v2}, Lhri;-><init>(I)V

    .line 231
    .line 232
    .line 233
    check-cast v6, Lhrj;

    .line 234
    .line 235
    iget-object v6, v6, Lhrj;->v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 236
    .line 237
    check-cast v0, Lozf;

    .line 238
    .line 239
    invoke-static {v6, v0, v7}, Lppj;->s(Lnem;Lozf;Lnel;)V

    .line 240
    .line 241
    .line 242
    :cond_b
    iget-object v6, p0, Lhrj;->D:Landroid/content/Context;

    .line 243
    .line 244
    sget-object v0, Lhwk;->C:Lomh;

    .line 245
    .line 246
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    check-cast v0, Ljava/lang/Boolean;

    .line 251
    .line 252
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 253
    .line 254
    .line 255
    move-result v0

    .line 256
    const/4 v7, 0x4

    .line 257
    if-eqz v0, :cond_11

    .line 258
    .line 259
    iget-object v0, v5, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 260
    .line 261
    if-eqz v0, :cond_12

    .line 262
    .line 263
    iget-object v8, v5, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 264
    .line 265
    if-eqz v8, :cond_12

    .line 266
    .line 267
    iget-boolean v9, v0, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 268
    .line 269
    if-eqz v9, :cond_c

    .line 270
    .line 271
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 272
    .line 273
    .line 274
    :cond_c
    iget-object v9, v5, Lhsn;->G:Lhrk;

    .line 275
    .line 276
    if-eqz v9, :cond_d

    .line 277
    .line 278
    iget-object v9, v9, Lhrk;->g:Lhpc;

    .line 279
    .line 280
    iget-boolean v9, v9, Lhpc;->h:Z

    .line 281
    .line 282
    if-eqz v9, :cond_d

    .line 283
    .line 284
    move v9, v1

    .line 285
    goto :goto_7

    .line 286
    :cond_d
    move v9, v2

    .line 287
    :goto_7
    iget-boolean v10, v5, Lhsn;->T:Z

    .line 288
    .line 289
    if-eqz v10, :cond_f

    .line 290
    .line 291
    iget-object v10, v5, Lhsn;->l:Lhsm;

    .line 292
    .line 293
    sget-object v11, Lhsm;->a:Lhsm;

    .line 294
    .line 295
    if-eq v10, v11, :cond_e

    .line 296
    .line 297
    sget-object v11, Lhsm;->b:Lhsm;

    .line 298
    .line 299
    if-eq v10, v11, :cond_e

    .line 300
    .line 301
    if-eqz v9, :cond_f

    .line 302
    .line 303
    :cond_e
    move v9, v7

    .line 304
    goto :goto_8

    .line 305
    :cond_f
    move v9, v2

    .line 306
    :goto_8
    invoke-virtual {v0, v9}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 307
    .line 308
    .line 309
    iget-boolean v10, v8, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 310
    .line 311
    if-eqz v10, :cond_10

    .line 312
    .line 313
    invoke-virtual {v8, v2}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 314
    .line 315
    .line 316
    :cond_10
    invoke-virtual {v8, v9}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 317
    .line 318
    .line 319
    const v9, 0x7f080602

    .line 320
    .line 321
    .line 322
    invoke-virtual {v6, v9}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 323
    .line 324
    .line 325
    move-result-object v9

    .line 326
    invoke-virtual {v8, v9}, Lgz;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 327
    .line 328
    .line 329
    const v9, 0x7f1411dd

    .line 330
    .line 331
    .line 332
    invoke-virtual {v6, v9}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 333
    .line 334
    .line 335
    move-result-object v9

    .line 336
    invoke-static {v8, v9}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 337
    .line 338
    .line 339
    new-instance v9, Lhrb;

    .line 340
    .line 341
    const/4 v10, 0x5

    .line 342
    const/4 v11, 0x0

    .line 343
    invoke-direct {v9, v5, v8, v10, v11}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 344
    .line 345
    .line 346
    invoke-virtual {v0, v9}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 347
    .line 348
    .line 349
    new-instance v0, Lgzg;

    .line 350
    .line 351
    const/16 v9, 0x12

    .line 352
    .line 353
    invoke-direct {v0, v5, v9}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 354
    .line 355
    .line 356
    invoke-virtual {v8, v0}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 357
    .line 358
    .line 359
    goto :goto_9

    .line 360
    :cond_11
    iget-object v0, v5, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 361
    .line 362
    invoke-static {v0, v4}, Lhpo;->d(Landroid/view/View;I)V

    .line 363
    .line 364
    .line 365
    iget-object v0, v5, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 366
    .line 367
    invoke-static {v0, v4}, Lhpo;->d(Landroid/view/View;I)V

    .line 368
    .line 369
    .line 370
    :cond_12
    :goto_9
    iget-object v0, p1, Lhpq;->i:Lhpp;

    .line 371
    .line 372
    sget-object v8, Lhsn;->a:Lxhg;

    .line 373
    .line 374
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 375
    .line 376
    .line 377
    move-result-object v8

    .line 378
    check-cast v8, Lxhd;

    .line 379
    .line 380
    const/16 v9, 0x790

    .line 381
    .line 382
    const-string v10, "WritingToolsPanelInnerControllerV2.java"

    .line 383
    .line 384
    const-string v11, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsPanelInnerControllerV2"

    .line 385
    .line 386
    const-string v12, "updateReplaceButtonContent"

    .line 387
    .line 388
    invoke-interface {v8, v11, v12, v9, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 389
    .line 390
    .line 391
    move-result-object v8

    .line 392
    check-cast v8, Lxhd;

    .line 393
    .line 394
    invoke-interface {v8, v0}, Lxhd;->s(Ljava/lang/Object;)V

    .line 395
    .line 396
    .line 397
    iget-object v8, v5, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 398
    .line 399
    const/4 v9, 0x2

    .line 400
    if-eqz v8, :cond_16

    .line 401
    .line 402
    invoke-virtual {v0}, Lhpp;->ordinal()I

    .line 403
    .line 404
    .line 405
    move-result v8

    .line 406
    if-eqz v8, :cond_15

    .line 407
    .line 408
    if-eq v8, v1, :cond_14

    .line 409
    .line 410
    if-eq v8, v9, :cond_13

    .line 411
    .line 412
    goto :goto_a

    .line 413
    :cond_13
    iget-object v8, v5, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 414
    .line 415
    const v10, 0x7f141705

    .line 416
    .line 417
    .line 418
    invoke-static {v8, v10}, Ltrw;->A(Landroid/widget/TextView;I)V

    .line 419
    .line 420
    .line 421
    goto :goto_a

    .line 422
    :cond_14
    iget-object v8, v5, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 423
    .line 424
    const v10, 0x7f141707

    .line 425
    .line 426
    .line 427
    invoke-static {v8, v10}, Ltrw;->A(Landroid/widget/TextView;I)V

    .line 428
    .line 429
    .line 430
    goto :goto_a

    .line 431
    :cond_15
    iget-object v8, v5, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 432
    .line 433
    const v10, 0x7f141704

    .line 434
    .line 435
    .line 436
    invoke-static {v8, v10}, Ltrw;->A(Landroid/widget/TextView;I)V

    .line 437
    .line 438
    .line 439
    :cond_16
    :goto_a
    move v8, v7

    .line 440
    iget-object v7, v3, Lhrk;->i:Ljava/lang/String;

    .line 441
    .line 442
    iget-boolean v10, p0, Lhrj;->y:Z

    .line 443
    .line 444
    iget-object v3, v3, Lhrk;->g:Lhpc;

    .line 445
    .line 446
    iget-boolean v3, v3, Lhpc;->c:Z

    .line 447
    .line 448
    iget-object v11, v5, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 449
    .line 450
    if-eqz v11, :cond_1b

    .line 451
    .line 452
    invoke-virtual {v0}, Lhpp;->ordinal()I

    .line 453
    .line 454
    .line 455
    move-result v0

    .line 456
    if-eqz v0, :cond_18

    .line 457
    .line 458
    if-eq v0, v1, :cond_17

    .line 459
    .line 460
    if-eq v0, v9, :cond_18

    .line 461
    .line 462
    goto :goto_c

    .line 463
    :cond_17
    invoke-virtual {v11, v2}, Landroid/view/View;->setVisibility(I)V

    .line 464
    .line 465
    .line 466
    new-instance v4, Lfdn;

    .line 467
    .line 468
    const/16 v9, 0xb

    .line 469
    .line 470
    move-object v8, p1

    .line 471
    invoke-direct/range {v4 .. v9}, Lfdn;-><init>(Lhsn;Landroid/content/Context;Ljava/lang/String;Lhpq;I)V

    .line 472
    .line 473
    .line 474
    invoke-virtual {v11, v4}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 475
    .line 476
    .line 477
    goto :goto_c

    .line 478
    :cond_18
    move-object v7, p1

    .line 479
    sget-object p1, Lhwk;->w:Lomh;

    .line 480
    .line 481
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 482
    .line 483
    .line 484
    move-result-object p1

    .line 485
    check-cast p1, Ljava/lang/Boolean;

    .line 486
    .line 487
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 488
    .line 489
    .line 490
    move-result p1

    .line 491
    if-eqz p1, :cond_1a

    .line 492
    .line 493
    if-eqz v10, :cond_19

    .line 494
    .line 495
    if-nez v3, :cond_19

    .line 496
    .line 497
    iget-boolean p1, v5, Lhsn;->S:Z

    .line 498
    .line 499
    if-eqz p1, :cond_19

    .line 500
    .line 501
    invoke-virtual {v11, v8}, Landroid/view/View;->setVisibility(I)V

    .line 502
    .line 503
    .line 504
    goto :goto_b

    .line 505
    :cond_19
    invoke-virtual {v5, p2}, Lhsn;->k(I)V

    .line 506
    .line 507
    .line 508
    goto :goto_b

    .line 509
    :cond_1a
    invoke-virtual {v11, v4}, Landroid/view/View;->setVisibility(I)V

    .line 510
    .line 511
    .line 512
    :goto_b
    new-instance v4, Lfqt;

    .line 513
    .line 514
    const/16 v8, 0xe

    .line 515
    .line 516
    const/4 v9, 0x0

    .line 517
    move-object v6, p0

    .line 518
    invoke-direct/range {v4 .. v9}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 519
    .line 520
    .line 521
    invoke-virtual {v11, v4}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 522
    .line 523
    .line 524
    :goto_c
    invoke-virtual {v5}, Lhsn;->A()V

    .line 525
    .line 526
    .line 527
    :cond_1b
    return-void
.end method

.method public final G()V
    .locals 0

    .line 1
    iget-object p0, p0, Lhrj;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->x()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final H(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhrj;->a:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/view/View;->setSelected(Z)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1}, Landroid/view/View;->setActivated(Z)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final I(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhrj;->z:Lhrk;

    .line 2
    .line 3
    iget-object p0, p0, Lhrk;->o:Lhsn;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lhsn;->D(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
