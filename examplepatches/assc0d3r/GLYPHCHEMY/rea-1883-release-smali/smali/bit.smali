.class public final Lbit;
.super Landroid/view/ViewGroup$MarginLayoutParams;
.source "PG"


# instance fields
.field public A:I

.field public B:I

.field public C:I

.field public D:I

.field E:Z

.field F:Z

.field public G:F

.field public H:F

.field public I:Ljava/lang/String;

.field J:F

.field K:I

.field public L:F

.field public M:F

.field public N:I

.field public O:I

.field public P:I

.field public Q:I

.field public R:I

.field public S:I

.field public T:I

.field public U:I

.field public V:F

.field public W:F

.field public X:I

.field public Y:I

.field public Z:I

.field public a:I

.field public aa:Z

.field public ab:Z

.field public ac:Ljava/lang/String;

.field public ad:I

.field public ae:Z

.field public af:Z

.field public ag:Z

.field public ah:Z

.field public ai:Z

.field public aj:Z

.field public ak:Z

.field public al:I

.field public am:I

.field public an:I

.field public ao:I

.field public ap:I

.field public aq:I

.field public ar:F

.field public as:I

.field public at:I

.field public au:F

.field public av:Lbev;

.field public aw:Z

.field public b:I

.field public c:F

.field public d:Z

.field public e:I

.field public f:I

.field public g:I

.field public h:I

.field public i:I

.field public j:I

.field public k:I

.field public l:I

.field public m:I

.field public n:I

.field public o:I

.field public p:I

.field public q:I

.field public r:F

.field public s:I

.field public t:I

.field public u:I

.field public v:I

.field public w:I

.field public x:I

.field public y:I

.field public z:I


# direct methods
.method public constructor <init>()V
    .locals 8

    const/4 v0, -0x2

    .line 943
    invoke-direct {p0, v0, v0}, Landroid/view/ViewGroup$MarginLayoutParams;-><init>(II)V

    const/4 v0, -0x1

    iput v0, p0, Lbit;->a:I

    iput v0, p0, Lbit;->b:I

    const/high16 v1, -0x40800000    # -1.0f

    iput v1, p0, Lbit;->c:F

    const/4 v2, 0x1

    iput-boolean v2, p0, Lbit;->d:Z

    iput v0, p0, Lbit;->e:I

    iput v0, p0, Lbit;->f:I

    iput v0, p0, Lbit;->g:I

    iput v0, p0, Lbit;->h:I

    iput v0, p0, Lbit;->i:I

    iput v0, p0, Lbit;->j:I

    iput v0, p0, Lbit;->k:I

    iput v0, p0, Lbit;->l:I

    iput v0, p0, Lbit;->m:I

    iput v0, p0, Lbit;->n:I

    iput v0, p0, Lbit;->o:I

    iput v0, p0, Lbit;->p:I

    const/4 v3, 0x0

    iput v3, p0, Lbit;->q:I

    const/4 v4, 0x0

    iput v4, p0, Lbit;->r:F

    iput v0, p0, Lbit;->s:I

    iput v0, p0, Lbit;->t:I

    iput v0, p0, Lbit;->u:I

    iput v0, p0, Lbit;->v:I

    const/high16 v5, -0x80000000

    iput v5, p0, Lbit;->w:I

    iput v5, p0, Lbit;->x:I

    iput v5, p0, Lbit;->y:I

    iput v5, p0, Lbit;->z:I

    iput v5, p0, Lbit;->A:I

    iput v5, p0, Lbit;->B:I

    iput v5, p0, Lbit;->C:I

    iput v3, p0, Lbit;->D:I

    iput-boolean v2, p0, Lbit;->E:Z

    iput-boolean v2, p0, Lbit;->F:Z

    const/high16 v6, 0x3f000000    # 0.5f

    iput v6, p0, Lbit;->G:F

    iput v6, p0, Lbit;->H:F

    const/4 v7, 0x0

    iput-object v7, p0, Lbit;->I:Ljava/lang/String;

    iput v4, p0, Lbit;->J:F

    iput v2, p0, Lbit;->K:I

    iput v1, p0, Lbit;->L:F

    iput v1, p0, Lbit;->M:F

    iput v3, p0, Lbit;->N:I

    iput v3, p0, Lbit;->O:I

    iput v3, p0, Lbit;->P:I

    iput v3, p0, Lbit;->Q:I

    iput v3, p0, Lbit;->R:I

    iput v3, p0, Lbit;->S:I

    iput v3, p0, Lbit;->T:I

    iput v3, p0, Lbit;->U:I

    const/high16 v1, 0x3f800000    # 1.0f

    iput v1, p0, Lbit;->V:F

    iput v1, p0, Lbit;->W:F

    iput v0, p0, Lbit;->X:I

    iput v0, p0, Lbit;->Y:I

    iput v0, p0, Lbit;->Z:I

    iput-boolean v3, p0, Lbit;->aa:Z

    iput-boolean v3, p0, Lbit;->ab:Z

    iput-object v7, p0, Lbit;->ac:Ljava/lang/String;

    iput v3, p0, Lbit;->ad:I

    iput-boolean v2, p0, Lbit;->ae:Z

    iput-boolean v2, p0, Lbit;->af:Z

    iput-boolean v3, p0, Lbit;->ag:Z

    iput-boolean v3, p0, Lbit;->ah:Z

    iput-boolean v3, p0, Lbit;->ai:Z

    iput-boolean v3, p0, Lbit;->aj:Z

    iput-boolean v3, p0, Lbit;->ak:Z

    iput v0, p0, Lbit;->al:I

    iput v0, p0, Lbit;->am:I

    iput v0, p0, Lbit;->an:I

    iput v0, p0, Lbit;->ao:I

    iput v5, p0, Lbit;->ap:I

    iput v5, p0, Lbit;->aq:I

    iput v6, p0, Lbit;->ar:F

    new-instance v0, Lbev;

    .line 944
    invoke-direct {v0}, Lbev;-><init>()V

    iput-object v0, p0, Lbit;->av:Lbev;

    iput-boolean v3, p0, Lbit;->aw:Z

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 10

    .line 1
    invoke-direct {p0, p1, p2}, Landroid/view/ViewGroup$MarginLayoutParams;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lbit;->a:I

    .line 6
    .line 7
    iput v0, p0, Lbit;->b:I

    .line 8
    .line 9
    const/high16 v1, -0x40800000    # -1.0f

    .line 10
    .line 11
    iput v1, p0, Lbit;->c:F

    .line 12
    .line 13
    const/4 v2, 0x1

    .line 14
    iput-boolean v2, p0, Lbit;->d:Z

    .line 15
    .line 16
    iput v0, p0, Lbit;->e:I

    .line 17
    .line 18
    iput v0, p0, Lbit;->f:I

    .line 19
    .line 20
    iput v0, p0, Lbit;->g:I

    .line 21
    .line 22
    iput v0, p0, Lbit;->h:I

    .line 23
    .line 24
    iput v0, p0, Lbit;->i:I

    .line 25
    .line 26
    iput v0, p0, Lbit;->j:I

    .line 27
    .line 28
    iput v0, p0, Lbit;->k:I

    .line 29
    .line 30
    iput v0, p0, Lbit;->l:I

    .line 31
    .line 32
    iput v0, p0, Lbit;->m:I

    .line 33
    .line 34
    iput v0, p0, Lbit;->n:I

    .line 35
    .line 36
    iput v0, p0, Lbit;->o:I

    .line 37
    .line 38
    iput v0, p0, Lbit;->p:I

    .line 39
    .line 40
    const/4 v3, 0x0

    .line 41
    iput v3, p0, Lbit;->q:I

    .line 42
    .line 43
    const/4 v4, 0x0

    .line 44
    iput v4, p0, Lbit;->r:F

    .line 45
    .line 46
    iput v0, p0, Lbit;->s:I

    .line 47
    .line 48
    iput v0, p0, Lbit;->t:I

    .line 49
    .line 50
    iput v0, p0, Lbit;->u:I

    .line 51
    .line 52
    iput v0, p0, Lbit;->v:I

    .line 53
    .line 54
    const/high16 v5, -0x80000000

    .line 55
    .line 56
    iput v5, p0, Lbit;->w:I

    .line 57
    .line 58
    iput v5, p0, Lbit;->x:I

    .line 59
    .line 60
    iput v5, p0, Lbit;->y:I

    .line 61
    .line 62
    iput v5, p0, Lbit;->z:I

    .line 63
    .line 64
    iput v5, p0, Lbit;->A:I

    .line 65
    .line 66
    iput v5, p0, Lbit;->B:I

    .line 67
    .line 68
    iput v5, p0, Lbit;->C:I

    .line 69
    .line 70
    iput v3, p0, Lbit;->D:I

    .line 71
    .line 72
    iput-boolean v2, p0, Lbit;->E:Z

    .line 73
    .line 74
    iput-boolean v2, p0, Lbit;->F:Z

    .line 75
    .line 76
    const/high16 v6, 0x3f000000    # 0.5f

    .line 77
    .line 78
    iput v6, p0, Lbit;->G:F

    .line 79
    .line 80
    iput v6, p0, Lbit;->H:F

    .line 81
    .line 82
    const/4 v7, 0x0

    .line 83
    iput-object v7, p0, Lbit;->I:Ljava/lang/String;

    .line 84
    .line 85
    iput v4, p0, Lbit;->J:F

    .line 86
    .line 87
    iput v2, p0, Lbit;->K:I

    .line 88
    .line 89
    iput v1, p0, Lbit;->L:F

    .line 90
    .line 91
    iput v1, p0, Lbit;->M:F

    .line 92
    .line 93
    iput v3, p0, Lbit;->N:I

    .line 94
    .line 95
    iput v3, p0, Lbit;->O:I

    .line 96
    .line 97
    iput v3, p0, Lbit;->P:I

    .line 98
    .line 99
    iput v3, p0, Lbit;->Q:I

    .line 100
    .line 101
    iput v3, p0, Lbit;->R:I

    .line 102
    .line 103
    iput v3, p0, Lbit;->S:I

    .line 104
    .line 105
    iput v3, p0, Lbit;->T:I

    .line 106
    .line 107
    iput v3, p0, Lbit;->U:I

    .line 108
    .line 109
    const/high16 v1, 0x3f800000    # 1.0f

    .line 110
    .line 111
    iput v1, p0, Lbit;->V:F

    .line 112
    .line 113
    iput v1, p0, Lbit;->W:F

    .line 114
    .line 115
    iput v0, p0, Lbit;->X:I

    .line 116
    .line 117
    iput v0, p0, Lbit;->Y:I

    .line 118
    .line 119
    iput v0, p0, Lbit;->Z:I

    .line 120
    .line 121
    iput-boolean v3, p0, Lbit;->aa:Z

    .line 122
    .line 123
    iput-boolean v3, p0, Lbit;->ab:Z

    .line 124
    .line 125
    iput-object v7, p0, Lbit;->ac:Ljava/lang/String;

    .line 126
    .line 127
    iput v3, p0, Lbit;->ad:I

    .line 128
    .line 129
    iput-boolean v2, p0, Lbit;->ae:Z

    .line 130
    .line 131
    iput-boolean v2, p0, Lbit;->af:Z

    .line 132
    .line 133
    iput-boolean v3, p0, Lbit;->ag:Z

    .line 134
    .line 135
    iput-boolean v3, p0, Lbit;->ah:Z

    .line 136
    .line 137
    iput-boolean v3, p0, Lbit;->ai:Z

    .line 138
    .line 139
    iput-boolean v3, p0, Lbit;->aj:Z

    .line 140
    .line 141
    iput-boolean v3, p0, Lbit;->ak:Z

    .line 142
    .line 143
    iput v0, p0, Lbit;->al:I

    .line 144
    .line 145
    iput v0, p0, Lbit;->am:I

    .line 146
    .line 147
    iput v0, p0, Lbit;->an:I

    .line 148
    .line 149
    iput v0, p0, Lbit;->ao:I

    .line 150
    .line 151
    iput v5, p0, Lbit;->ap:I

    .line 152
    .line 153
    iput v5, p0, Lbit;->aq:I

    .line 154
    .line 155
    iput v6, p0, Lbit;->ar:F

    .line 156
    .line 157
    new-instance v1, Lbev;

    .line 158
    .line 159
    invoke-direct {v1}, Lbev;-><init>()V

    .line 160
    .line 161
    .line 162
    iput-object v1, p0, Lbit;->av:Lbev;

    .line 163
    .line 164
    iput-boolean v3, p0, Lbit;->aw:Z

    .line 165
    .line 166
    sget-object v1, Lbjh;->b:[I

    .line 167
    .line 168
    invoke-virtual {p1, p2, v1}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->getIndexCount()I

    .line 173
    .line 174
    .line 175
    move-result p2

    .line 176
    move v1, v3

    .line 177
    :goto_0
    if-ge v1, p2, :cond_1

    .line 178
    .line 179
    invoke-virtual {p1, v1}, Landroid/content/res/TypedArray;->getIndex(I)I

    .line 180
    .line 181
    .line 182
    move-result v5

    .line 183
    sget-object v6, Lbis;->a:Landroid/util/SparseIntArray;

    .line 184
    .line 185
    invoke-virtual {v6, v5}, Landroid/util/SparseIntArray;->get(I)I

    .line 186
    .line 187
    .line 188
    move-result v6

    .line 189
    const-string v7, "ConstraintLayout"

    .line 190
    .line 191
    const/4 v8, 0x2

    .line 192
    const/4 v9, -0x2

    .line 193
    packed-switch v6, :pswitch_data_0

    .line 194
    .line 195
    .line 196
    packed-switch v6, :pswitch_data_1

    .line 197
    .line 198
    .line 199
    packed-switch v6, :pswitch_data_2

    .line 200
    .line 201
    .line 202
    goto/16 :goto_1

    .line 203
    .line 204
    :pswitch_0
    iget-boolean v6, p0, Lbit;->d:Z

    .line 205
    .line 206
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 207
    .line 208
    .line 209
    move-result v5

    .line 210
    iput-boolean v5, p0, Lbit;->d:Z

    .line 211
    .line 212
    goto/16 :goto_1

    .line 213
    .line 214
    :pswitch_1
    iget v6, p0, Lbit;->ad:I

    .line 215
    .line 216
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 217
    .line 218
    .line 219
    move-result v5

    .line 220
    iput v5, p0, Lbit;->ad:I

    .line 221
    .line 222
    goto/16 :goto_1

    .line 223
    .line 224
    :pswitch_2
    invoke-static {p0, p1, v5, v2}, Lbjd;->n(Ljava/lang/Object;Landroid/content/res/TypedArray;II)V

    .line 225
    .line 226
    .line 227
    iput-boolean v2, p0, Lbit;->F:Z

    .line 228
    .line 229
    goto/16 :goto_1

    .line 230
    .line 231
    :pswitch_3
    invoke-static {p0, p1, v5, v3}, Lbjd;->n(Ljava/lang/Object;Landroid/content/res/TypedArray;II)V

    .line 232
    .line 233
    .line 234
    iput-boolean v2, p0, Lbit;->E:Z

    .line 235
    .line 236
    goto/16 :goto_1

    .line 237
    .line 238
    :pswitch_4
    iget v6, p0, Lbit;->C:I

    .line 239
    .line 240
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 241
    .line 242
    .line 243
    move-result v5

    .line 244
    iput v5, p0, Lbit;->C:I

    .line 245
    .line 246
    goto/16 :goto_1

    .line 247
    .line 248
    :pswitch_5
    iget v6, p0, Lbit;->D:I

    .line 249
    .line 250
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 251
    .line 252
    .line 253
    move-result v5

    .line 254
    iput v5, p0, Lbit;->D:I

    .line 255
    .line 256
    goto/16 :goto_1

    .line 257
    .line 258
    :pswitch_6
    iget v6, p0, Lbit;->o:I

    .line 259
    .line 260
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 261
    .line 262
    .line 263
    move-result v6

    .line 264
    iput v6, p0, Lbit;->o:I

    .line 265
    .line 266
    if-ne v6, v0, :cond_0

    .line 267
    .line 268
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 269
    .line 270
    .line 271
    move-result v5

    .line 272
    iput v5, p0, Lbit;->o:I

    .line 273
    .line 274
    goto/16 :goto_1

    .line 275
    .line 276
    :pswitch_7
    iget v6, p0, Lbit;->n:I

    .line 277
    .line 278
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 279
    .line 280
    .line 281
    move-result v6

    .line 282
    iput v6, p0, Lbit;->n:I

    .line 283
    .line 284
    if-ne v6, v0, :cond_0

    .line 285
    .line 286
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 287
    .line 288
    .line 289
    move-result v5

    .line 290
    iput v5, p0, Lbit;->n:I

    .line 291
    .line 292
    goto/16 :goto_1

    .line 293
    .line 294
    :pswitch_8
    invoke-virtual {p1, v5}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 295
    .line 296
    .line 297
    move-result-object v5

    .line 298
    iput-object v5, p0, Lbit;->ac:Ljava/lang/String;

    .line 299
    .line 300
    goto/16 :goto_1

    .line 301
    .line 302
    :pswitch_9
    iget v6, p0, Lbit;->Y:I

    .line 303
    .line 304
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelOffset(II)I

    .line 305
    .line 306
    .line 307
    move-result v5

    .line 308
    iput v5, p0, Lbit;->Y:I

    .line 309
    .line 310
    goto/16 :goto_1

    .line 311
    .line 312
    :pswitch_a
    iget v6, p0, Lbit;->X:I

    .line 313
    .line 314
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelOffset(II)I

    .line 315
    .line 316
    .line 317
    move-result v5

    .line 318
    iput v5, p0, Lbit;->X:I

    .line 319
    .line 320
    goto/16 :goto_1

    .line 321
    .line 322
    :pswitch_b
    invoke-virtual {p1, v5, v3}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 323
    .line 324
    .line 325
    move-result v5

    .line 326
    iput v5, p0, Lbit;->O:I

    .line 327
    .line 328
    goto/16 :goto_1

    .line 329
    .line 330
    :pswitch_c
    invoke-virtual {p1, v5, v3}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 331
    .line 332
    .line 333
    move-result v5

    .line 334
    iput v5, p0, Lbit;->N:I

    .line 335
    .line 336
    goto/16 :goto_1

    .line 337
    .line 338
    :pswitch_d
    iget v6, p0, Lbit;->M:F

    .line 339
    .line 340
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 341
    .line 342
    .line 343
    move-result v5

    .line 344
    iput v5, p0, Lbit;->M:F

    .line 345
    .line 346
    goto/16 :goto_1

    .line 347
    .line 348
    :pswitch_e
    iget v6, p0, Lbit;->L:F

    .line 349
    .line 350
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 351
    .line 352
    .line 353
    move-result v5

    .line 354
    iput v5, p0, Lbit;->L:F

    .line 355
    .line 356
    goto/16 :goto_1

    .line 357
    .line 358
    :pswitch_f
    invoke-virtual {p1, v5}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object v5

    .line 362
    invoke-static {p0, v5}, Lbjd;->o(Lbit;Ljava/lang/String;)V

    .line 363
    .line 364
    .line 365
    goto/16 :goto_1

    .line 366
    .line 367
    :pswitch_10
    iget v6, p0, Lbit;->W:F

    .line 368
    .line 369
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 370
    .line 371
    .line 372
    move-result v5

    .line 373
    invoke-static {v4, v5}, Ljava/lang/Math;->max(FF)F

    .line 374
    .line 375
    .line 376
    move-result v5

    .line 377
    iput v5, p0, Lbit;->W:F

    .line 378
    .line 379
    iput v8, p0, Lbit;->Q:I

    .line 380
    .line 381
    goto/16 :goto_1

    .line 382
    .line 383
    :pswitch_11
    :try_start_0
    iget v6, p0, Lbit;->U:I

    .line 384
    .line 385
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 386
    .line 387
    .line 388
    move-result v6

    .line 389
    iput v6, p0, Lbit;->U:I
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 390
    .line 391
    goto/16 :goto_1

    .line 392
    .line 393
    :catch_0
    iget v6, p0, Lbit;->U:I

    .line 394
    .line 395
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 396
    .line 397
    .line 398
    move-result v5

    .line 399
    if-ne v5, v9, :cond_0

    .line 400
    .line 401
    iput v9, p0, Lbit;->U:I

    .line 402
    .line 403
    goto/16 :goto_1

    .line 404
    .line 405
    :pswitch_12
    :try_start_1
    iget v6, p0, Lbit;->S:I

    .line 406
    .line 407
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 408
    .line 409
    .line 410
    move-result v6

    .line 411
    iput v6, p0, Lbit;->S:I
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 412
    .line 413
    goto/16 :goto_1

    .line 414
    .line 415
    :catch_1
    iget v6, p0, Lbit;->S:I

    .line 416
    .line 417
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 418
    .line 419
    .line 420
    move-result v5

    .line 421
    if-ne v5, v9, :cond_0

    .line 422
    .line 423
    iput v9, p0, Lbit;->S:I

    .line 424
    .line 425
    goto/16 :goto_1

    .line 426
    .line 427
    :pswitch_13
    iget v6, p0, Lbit;->V:F

    .line 428
    .line 429
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 430
    .line 431
    .line 432
    move-result v5

    .line 433
    invoke-static {v4, v5}, Ljava/lang/Math;->max(FF)F

    .line 434
    .line 435
    .line 436
    move-result v5

    .line 437
    iput v5, p0, Lbit;->V:F

    .line 438
    .line 439
    iput v8, p0, Lbit;->P:I

    .line 440
    .line 441
    goto/16 :goto_1

    .line 442
    .line 443
    :pswitch_14
    :try_start_2
    iget v6, p0, Lbit;->T:I

    .line 444
    .line 445
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 446
    .line 447
    .line 448
    move-result v6

    .line 449
    iput v6, p0, Lbit;->T:I
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_2

    .line 450
    .line 451
    goto/16 :goto_1

    .line 452
    .line 453
    :catch_2
    iget v6, p0, Lbit;->T:I

    .line 454
    .line 455
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 456
    .line 457
    .line 458
    move-result v5

    .line 459
    if-ne v5, v9, :cond_0

    .line 460
    .line 461
    iput v9, p0, Lbit;->T:I

    .line 462
    .line 463
    goto/16 :goto_1

    .line 464
    .line 465
    :pswitch_15
    :try_start_3
    iget v6, p0, Lbit;->R:I

    .line 466
    .line 467
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 468
    .line 469
    .line 470
    move-result v6

    .line 471
    iput v6, p0, Lbit;->R:I
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_3

    .line 472
    .line 473
    goto/16 :goto_1

    .line 474
    .line 475
    :catch_3
    iget v6, p0, Lbit;->R:I

    .line 476
    .line 477
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 478
    .line 479
    .line 480
    move-result v5

    .line 481
    if-ne v5, v9, :cond_0

    .line 482
    .line 483
    iput v9, p0, Lbit;->R:I

    .line 484
    .line 485
    goto/16 :goto_1

    .line 486
    .line 487
    :pswitch_16
    invoke-virtual {p1, v5, v3}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 488
    .line 489
    .line 490
    move-result v5

    .line 491
    iput v5, p0, Lbit;->Q:I

    .line 492
    .line 493
    if-ne v5, v2, :cond_0

    .line 494
    .line 495
    const-string v5, "layout_constraintHeight_default=\"wrap\" is deprecated.\nUse layout_height=\"WRAP_CONTENT\" and layout_constrainedHeight=\"true\" instead."

    .line 496
    .line 497
    invoke-static {v7, v5}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 498
    .line 499
    .line 500
    goto/16 :goto_1

    .line 501
    .line 502
    :pswitch_17
    invoke-virtual {p1, v5, v3}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 503
    .line 504
    .line 505
    move-result v5

    .line 506
    iput v5, p0, Lbit;->P:I

    .line 507
    .line 508
    if-ne v5, v2, :cond_0

    .line 509
    .line 510
    const-string v5, "layout_constraintWidth_default=\"wrap\" is deprecated.\nUse layout_width=\"WRAP_CONTENT\" and layout_constrainedWidth=\"true\" instead."

    .line 511
    .line 512
    invoke-static {v7, v5}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 513
    .line 514
    .line 515
    goto/16 :goto_1

    .line 516
    .line 517
    :pswitch_18
    iget v6, p0, Lbit;->H:F

    .line 518
    .line 519
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 520
    .line 521
    .line 522
    move-result v5

    .line 523
    iput v5, p0, Lbit;->H:F

    .line 524
    .line 525
    goto/16 :goto_1

    .line 526
    .line 527
    :pswitch_19
    iget v6, p0, Lbit;->G:F

    .line 528
    .line 529
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 530
    .line 531
    .line 532
    move-result v5

    .line 533
    iput v5, p0, Lbit;->G:F

    .line 534
    .line 535
    goto/16 :goto_1

    .line 536
    .line 537
    :pswitch_1a
    iget-boolean v6, p0, Lbit;->ab:Z

    .line 538
    .line 539
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 540
    .line 541
    .line 542
    move-result v5

    .line 543
    iput-boolean v5, p0, Lbit;->ab:Z

    .line 544
    .line 545
    goto/16 :goto_1

    .line 546
    .line 547
    :pswitch_1b
    iget-boolean v6, p0, Lbit;->aa:Z

    .line 548
    .line 549
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 550
    .line 551
    .line 552
    move-result v5

    .line 553
    iput-boolean v5, p0, Lbit;->aa:Z

    .line 554
    .line 555
    goto/16 :goto_1

    .line 556
    .line 557
    :pswitch_1c
    iget v6, p0, Lbit;->B:I

    .line 558
    .line 559
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 560
    .line 561
    .line 562
    move-result v5

    .line 563
    iput v5, p0, Lbit;->B:I

    .line 564
    .line 565
    goto/16 :goto_1

    .line 566
    .line 567
    :pswitch_1d
    iget v6, p0, Lbit;->A:I

    .line 568
    .line 569
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 570
    .line 571
    .line 572
    move-result v5

    .line 573
    iput v5, p0, Lbit;->A:I

    .line 574
    .line 575
    goto/16 :goto_1

    .line 576
    .line 577
    :pswitch_1e
    iget v6, p0, Lbit;->z:I

    .line 578
    .line 579
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 580
    .line 581
    .line 582
    move-result v5

    .line 583
    iput v5, p0, Lbit;->z:I

    .line 584
    .line 585
    goto/16 :goto_1

    .line 586
    .line 587
    :pswitch_1f
    iget v6, p0, Lbit;->y:I

    .line 588
    .line 589
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 590
    .line 591
    .line 592
    move-result v5

    .line 593
    iput v5, p0, Lbit;->y:I

    .line 594
    .line 595
    goto/16 :goto_1

    .line 596
    .line 597
    :pswitch_20
    iget v6, p0, Lbit;->x:I

    .line 598
    .line 599
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 600
    .line 601
    .line 602
    move-result v5

    .line 603
    iput v5, p0, Lbit;->x:I

    .line 604
    .line 605
    goto/16 :goto_1

    .line 606
    .line 607
    :pswitch_21
    iget v6, p0, Lbit;->w:I

    .line 608
    .line 609
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 610
    .line 611
    .line 612
    move-result v5

    .line 613
    iput v5, p0, Lbit;->w:I

    .line 614
    .line 615
    goto/16 :goto_1

    .line 616
    .line 617
    :pswitch_22
    iget v6, p0, Lbit;->v:I

    .line 618
    .line 619
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 620
    .line 621
    .line 622
    move-result v6

    .line 623
    iput v6, p0, Lbit;->v:I

    .line 624
    .line 625
    if-ne v6, v0, :cond_0

    .line 626
    .line 627
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 628
    .line 629
    .line 630
    move-result v5

    .line 631
    iput v5, p0, Lbit;->v:I

    .line 632
    .line 633
    goto/16 :goto_1

    .line 634
    .line 635
    :pswitch_23
    iget v6, p0, Lbit;->u:I

    .line 636
    .line 637
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 638
    .line 639
    .line 640
    move-result v6

    .line 641
    iput v6, p0, Lbit;->u:I

    .line 642
    .line 643
    if-ne v6, v0, :cond_0

    .line 644
    .line 645
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 646
    .line 647
    .line 648
    move-result v5

    .line 649
    iput v5, p0, Lbit;->u:I

    .line 650
    .line 651
    goto/16 :goto_1

    .line 652
    .line 653
    :pswitch_24
    iget v6, p0, Lbit;->t:I

    .line 654
    .line 655
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 656
    .line 657
    .line 658
    move-result v6

    .line 659
    iput v6, p0, Lbit;->t:I

    .line 660
    .line 661
    if-ne v6, v0, :cond_0

    .line 662
    .line 663
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 664
    .line 665
    .line 666
    move-result v5

    .line 667
    iput v5, p0, Lbit;->t:I

    .line 668
    .line 669
    goto/16 :goto_1

    .line 670
    .line 671
    :pswitch_25
    iget v6, p0, Lbit;->s:I

    .line 672
    .line 673
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 674
    .line 675
    .line 676
    move-result v6

    .line 677
    iput v6, p0, Lbit;->s:I

    .line 678
    .line 679
    if-ne v6, v0, :cond_0

    .line 680
    .line 681
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 682
    .line 683
    .line 684
    move-result v5

    .line 685
    iput v5, p0, Lbit;->s:I

    .line 686
    .line 687
    goto/16 :goto_1

    .line 688
    .line 689
    :pswitch_26
    iget v6, p0, Lbit;->m:I

    .line 690
    .line 691
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 692
    .line 693
    .line 694
    move-result v6

    .line 695
    iput v6, p0, Lbit;->m:I

    .line 696
    .line 697
    if-ne v6, v0, :cond_0

    .line 698
    .line 699
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 700
    .line 701
    .line 702
    move-result v5

    .line 703
    iput v5, p0, Lbit;->m:I

    .line 704
    .line 705
    goto/16 :goto_1

    .line 706
    .line 707
    :pswitch_27
    iget v6, p0, Lbit;->l:I

    .line 708
    .line 709
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 710
    .line 711
    .line 712
    move-result v6

    .line 713
    iput v6, p0, Lbit;->l:I

    .line 714
    .line 715
    if-ne v6, v0, :cond_0

    .line 716
    .line 717
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 718
    .line 719
    .line 720
    move-result v5

    .line 721
    iput v5, p0, Lbit;->l:I

    .line 722
    .line 723
    goto/16 :goto_1

    .line 724
    .line 725
    :pswitch_28
    iget v6, p0, Lbit;->k:I

    .line 726
    .line 727
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 728
    .line 729
    .line 730
    move-result v6

    .line 731
    iput v6, p0, Lbit;->k:I

    .line 732
    .line 733
    if-ne v6, v0, :cond_0

    .line 734
    .line 735
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 736
    .line 737
    .line 738
    move-result v5

    .line 739
    iput v5, p0, Lbit;->k:I

    .line 740
    .line 741
    goto/16 :goto_1

    .line 742
    .line 743
    :pswitch_29
    iget v6, p0, Lbit;->j:I

    .line 744
    .line 745
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 746
    .line 747
    .line 748
    move-result v6

    .line 749
    iput v6, p0, Lbit;->j:I

    .line 750
    .line 751
    if-ne v6, v0, :cond_0

    .line 752
    .line 753
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 754
    .line 755
    .line 756
    move-result v5

    .line 757
    iput v5, p0, Lbit;->j:I

    .line 758
    .line 759
    goto/16 :goto_1

    .line 760
    .line 761
    :pswitch_2a
    iget v6, p0, Lbit;->i:I

    .line 762
    .line 763
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 764
    .line 765
    .line 766
    move-result v6

    .line 767
    iput v6, p0, Lbit;->i:I

    .line 768
    .line 769
    if-ne v6, v0, :cond_0

    .line 770
    .line 771
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 772
    .line 773
    .line 774
    move-result v5

    .line 775
    iput v5, p0, Lbit;->i:I

    .line 776
    .line 777
    goto/16 :goto_1

    .line 778
    .line 779
    :pswitch_2b
    iget v6, p0, Lbit;->h:I

    .line 780
    .line 781
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 782
    .line 783
    .line 784
    move-result v6

    .line 785
    iput v6, p0, Lbit;->h:I

    .line 786
    .line 787
    if-ne v6, v0, :cond_0

    .line 788
    .line 789
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 790
    .line 791
    .line 792
    move-result v5

    .line 793
    iput v5, p0, Lbit;->h:I

    .line 794
    .line 795
    goto/16 :goto_1

    .line 796
    .line 797
    :pswitch_2c
    iget v6, p0, Lbit;->g:I

    .line 798
    .line 799
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 800
    .line 801
    .line 802
    move-result v6

    .line 803
    iput v6, p0, Lbit;->g:I

    .line 804
    .line 805
    if-ne v6, v0, :cond_0

    .line 806
    .line 807
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 808
    .line 809
    .line 810
    move-result v5

    .line 811
    iput v5, p0, Lbit;->g:I

    .line 812
    .line 813
    goto/16 :goto_1

    .line 814
    .line 815
    :pswitch_2d
    iget v6, p0, Lbit;->f:I

    .line 816
    .line 817
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 818
    .line 819
    .line 820
    move-result v6

    .line 821
    iput v6, p0, Lbit;->f:I

    .line 822
    .line 823
    if-ne v6, v0, :cond_0

    .line 824
    .line 825
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 826
    .line 827
    .line 828
    move-result v5

    .line 829
    iput v5, p0, Lbit;->f:I

    .line 830
    .line 831
    goto :goto_1

    .line 832
    :pswitch_2e
    iget v6, p0, Lbit;->e:I

    .line 833
    .line 834
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 835
    .line 836
    .line 837
    move-result v6

    .line 838
    iput v6, p0, Lbit;->e:I

    .line 839
    .line 840
    if-ne v6, v0, :cond_0

    .line 841
    .line 842
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 843
    .line 844
    .line 845
    move-result v5

    .line 846
    iput v5, p0, Lbit;->e:I

    .line 847
    .line 848
    goto :goto_1

    .line 849
    :pswitch_2f
    iget v6, p0, Lbit;->c:F

    .line 850
    .line 851
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 852
    .line 853
    .line 854
    move-result v5

    .line 855
    iput v5, p0, Lbit;->c:F

    .line 856
    .line 857
    goto :goto_1

    .line 858
    :pswitch_30
    iget v6, p0, Lbit;->b:I

    .line 859
    .line 860
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelOffset(II)I

    .line 861
    .line 862
    .line 863
    move-result v5

    .line 864
    iput v5, p0, Lbit;->b:I

    .line 865
    .line 866
    goto :goto_1

    .line 867
    :pswitch_31
    iget v6, p0, Lbit;->a:I

    .line 868
    .line 869
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelOffset(II)I

    .line 870
    .line 871
    .line 872
    move-result v5

    .line 873
    iput v5, p0, Lbit;->a:I

    .line 874
    .line 875
    goto :goto_1

    .line 876
    :pswitch_32
    iget v6, p0, Lbit;->r:F

    .line 877
    .line 878
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 879
    .line 880
    .line 881
    move-result v5

    .line 882
    const/high16 v6, 0x43b40000    # 360.0f

    .line 883
    .line 884
    rem-float/2addr v5, v6

    .line 885
    iput v5, p0, Lbit;->r:F

    .line 886
    .line 887
    cmpg-float v7, v5, v4

    .line 888
    .line 889
    if-gez v7, :cond_0

    .line 890
    .line 891
    sub-float v5, v6, v5

    .line 892
    .line 893
    rem-float/2addr v5, v6

    .line 894
    iput v5, p0, Lbit;->r:F

    .line 895
    .line 896
    goto :goto_1

    .line 897
    :pswitch_33
    iget v6, p0, Lbit;->q:I

    .line 898
    .line 899
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 900
    .line 901
    .line 902
    move-result v5

    .line 903
    iput v5, p0, Lbit;->q:I

    .line 904
    .line 905
    goto :goto_1

    .line 906
    :pswitch_34
    iget v6, p0, Lbit;->p:I

    .line 907
    .line 908
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 909
    .line 910
    .line 911
    move-result v6

    .line 912
    iput v6, p0, Lbit;->p:I

    .line 913
    .line 914
    if-ne v6, v0, :cond_0

    .line 915
    .line 916
    invoke-virtual {p1, v5, v0}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 917
    .line 918
    .line 919
    move-result v5

    .line 920
    iput v5, p0, Lbit;->p:I

    .line 921
    .line 922
    goto :goto_1

    .line 923
    :pswitch_35
    iget v6, p0, Lbit;->Z:I

    .line 924
    .line 925
    invoke-virtual {p1, v5, v6}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 926
    .line 927
    .line 928
    move-result v5

    .line 929
    iput v5, p0, Lbit;->Z:I

    .line 930
    .line 931
    :cond_0
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 932
    .line 933
    goto/16 :goto_0

    .line 934
    .line 935
    :cond_1
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 936
    .line 937
    .line 938
    invoke-virtual {p0}, Lbit;->a()V

    .line 939
    .line 940
    .line 941
    return-void

    .line 942
    nop

    .line 943
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_35
        :pswitch_34
        :pswitch_33
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
    .end packed-switch

    .line 944
    .line 945
    .line 946
    .line 947
    .line 948
    .line 949
    .line 950
    .line 951
    .line 952
    .line 953
    .line 954
    .line 955
    .line 956
    .line 957
    .line 958
    .line 959
    .line 960
    .line 961
    .line 962
    .line 963
    .line 964
    .line 965
    .line 966
    .line 967
    .line 968
    .line 969
    .line 970
    .line 971
    .line 972
    .line 973
    .line 974
    .line 975
    .line 976
    .line 977
    .line 978
    .line 979
    .line 980
    .line 981
    .line 982
    .line 983
    .line 984
    .line 985
    .line 986
    .line 987
    .line 988
    .line 989
    .line 990
    .line 991
    .line 992
    .line 993
    .line 994
    .line 995
    .line 996
    .line 997
    .line 998
    .line 999
    .line 1000
    .line 1001
    .line 1002
    .line 1003
    .line 1004
    .line 1005
    .line 1006
    .line 1007
    .line 1008
    .line 1009
    .line 1010
    .line 1011
    .line 1012
    .line 1013
    .line 1014
    .line 1015
    .line 1016
    .line 1017
    .line 1018
    .line 1019
    .line 1020
    .line 1021
    .line 1022
    .line 1023
    :pswitch_data_1
    .packed-switch 0x2c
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
    .end packed-switch

    .line 1024
    .line 1025
    .line 1026
    .line 1027
    .line 1028
    .line 1029
    .line 1030
    .line 1031
    .line 1032
    .line 1033
    .line 1034
    .line 1035
    .line 1036
    .line 1037
    .line 1038
    .line 1039
    .line 1040
    .line 1041
    .line 1042
    .line 1043
    .line 1044
    .line 1045
    .line 1046
    .line 1047
    .line 1048
    .line 1049
    .line 1050
    .line 1051
    :pswitch_data_2
    .packed-switch 0x40
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public constructor <init>(Landroid/view/ViewGroup$LayoutParams;)V
    .locals 8

    .line 945
    invoke-direct {p0, p1}, Landroid/view/ViewGroup$MarginLayoutParams;-><init>(Landroid/view/ViewGroup$LayoutParams;)V

    const/4 v0, -0x1

    iput v0, p0, Lbit;->a:I

    iput v0, p0, Lbit;->b:I

    const/high16 v1, -0x40800000    # -1.0f

    iput v1, p0, Lbit;->c:F

    const/4 v2, 0x1

    iput-boolean v2, p0, Lbit;->d:Z

    iput v0, p0, Lbit;->e:I

    iput v0, p0, Lbit;->f:I

    iput v0, p0, Lbit;->g:I

    iput v0, p0, Lbit;->h:I

    iput v0, p0, Lbit;->i:I

    iput v0, p0, Lbit;->j:I

    iput v0, p0, Lbit;->k:I

    iput v0, p0, Lbit;->l:I

    iput v0, p0, Lbit;->m:I

    iput v0, p0, Lbit;->n:I

    iput v0, p0, Lbit;->o:I

    iput v0, p0, Lbit;->p:I

    const/4 v3, 0x0

    iput v3, p0, Lbit;->q:I

    const/4 v4, 0x0

    iput v4, p0, Lbit;->r:F

    iput v0, p0, Lbit;->s:I

    iput v0, p0, Lbit;->t:I

    iput v0, p0, Lbit;->u:I

    iput v0, p0, Lbit;->v:I

    const/high16 v5, -0x80000000

    iput v5, p0, Lbit;->w:I

    iput v5, p0, Lbit;->x:I

    iput v5, p0, Lbit;->y:I

    iput v5, p0, Lbit;->z:I

    iput v5, p0, Lbit;->A:I

    iput v5, p0, Lbit;->B:I

    iput v5, p0, Lbit;->C:I

    iput v3, p0, Lbit;->D:I

    iput-boolean v2, p0, Lbit;->E:Z

    iput-boolean v2, p0, Lbit;->F:Z

    const/high16 v6, 0x3f000000    # 0.5f

    iput v6, p0, Lbit;->G:F

    iput v6, p0, Lbit;->H:F

    const/4 v7, 0x0

    iput-object v7, p0, Lbit;->I:Ljava/lang/String;

    iput v4, p0, Lbit;->J:F

    iput v2, p0, Lbit;->K:I

    iput v1, p0, Lbit;->L:F

    iput v1, p0, Lbit;->M:F

    iput v3, p0, Lbit;->N:I

    iput v3, p0, Lbit;->O:I

    iput v3, p0, Lbit;->P:I

    iput v3, p0, Lbit;->Q:I

    iput v3, p0, Lbit;->R:I

    iput v3, p0, Lbit;->S:I

    iput v3, p0, Lbit;->T:I

    iput v3, p0, Lbit;->U:I

    const/high16 v1, 0x3f800000    # 1.0f

    iput v1, p0, Lbit;->V:F

    iput v1, p0, Lbit;->W:F

    iput v0, p0, Lbit;->X:I

    iput v0, p0, Lbit;->Y:I

    iput v0, p0, Lbit;->Z:I

    iput-boolean v3, p0, Lbit;->aa:Z

    iput-boolean v3, p0, Lbit;->ab:Z

    iput-object v7, p0, Lbit;->ac:Ljava/lang/String;

    iput v3, p0, Lbit;->ad:I

    iput-boolean v2, p0, Lbit;->ae:Z

    iput-boolean v2, p0, Lbit;->af:Z

    iput-boolean v3, p0, Lbit;->ag:Z

    iput-boolean v3, p0, Lbit;->ah:Z

    iput-boolean v3, p0, Lbit;->ai:Z

    iput-boolean v3, p0, Lbit;->aj:Z

    iput-boolean v3, p0, Lbit;->ak:Z

    iput v0, p0, Lbit;->al:I

    iput v0, p0, Lbit;->am:I

    iput v0, p0, Lbit;->an:I

    iput v0, p0, Lbit;->ao:I

    iput v5, p0, Lbit;->ap:I

    iput v5, p0, Lbit;->aq:I

    iput v6, p0, Lbit;->ar:F

    new-instance v0, Lbev;

    .line 946
    invoke-direct {v0}, Lbev;-><init>()V

    iput-object v0, p0, Lbit;->av:Lbev;

    iput-boolean v3, p0, Lbit;->aw:Z

    .line 947
    instance-of v0, p1, Landroid/view/ViewGroup$MarginLayoutParams;

    if-eqz v0, :cond_0

    .line 948
    move-object v0, p1

    check-cast v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 949
    iget v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    iput v1, p0, Lbit;->leftMargin:I

    .line 950
    iget v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    iput v1, p0, Lbit;->rightMargin:I

    .line 951
    iget v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    iput v1, p0, Lbit;->topMargin:I

    .line 952
    iget v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    iput v1, p0, Lbit;->bottomMargin:I

    .line 953
    invoke-virtual {v0}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginStart()I

    move-result v1

    invoke-virtual {p0, v1}, Lbit;->setMarginStart(I)V

    .line 954
    invoke-virtual {v0}, Landroid/view/ViewGroup$MarginLayoutParams;->getMarginEnd()I

    move-result v0

    invoke-virtual {p0, v0}, Lbit;->setMarginEnd(I)V

    :cond_0
    instance-of v0, p1, Lbit;

    if-eqz v0, :cond_1

    .line 955
    check-cast p1, Lbit;

    .line 956
    iget v0, p1, Lbit;->a:I

    iput v0, p0, Lbit;->a:I

    .line 957
    iget v0, p1, Lbit;->b:I

    iput v0, p0, Lbit;->b:I

    .line 958
    iget v0, p1, Lbit;->c:F

    iput v0, p0, Lbit;->c:F

    .line 959
    iget-boolean v0, p1, Lbit;->d:Z

    iput-boolean v0, p0, Lbit;->d:Z

    .line 960
    iget v0, p1, Lbit;->e:I

    iput v0, p0, Lbit;->e:I

    .line 961
    iget v0, p1, Lbit;->f:I

    iput v0, p0, Lbit;->f:I

    .line 962
    iget v0, p1, Lbit;->g:I

    iput v0, p0, Lbit;->g:I

    .line 963
    iget v0, p1, Lbit;->h:I

    iput v0, p0, Lbit;->h:I

    .line 964
    iget v0, p1, Lbit;->i:I

    iput v0, p0, Lbit;->i:I

    .line 965
    iget v0, p1, Lbit;->j:I

    iput v0, p0, Lbit;->j:I

    .line 966
    iget v0, p1, Lbit;->k:I

    iput v0, p0, Lbit;->k:I

    .line 967
    iget v0, p1, Lbit;->l:I

    iput v0, p0, Lbit;->l:I

    .line 968
    iget v0, p1, Lbit;->m:I

    iput v0, p0, Lbit;->m:I

    .line 969
    iget v0, p1, Lbit;->n:I

    iput v0, p0, Lbit;->n:I

    .line 970
    iget v0, p1, Lbit;->o:I

    iput v0, p0, Lbit;->o:I

    .line 971
    iget v0, p1, Lbit;->p:I

    iput v0, p0, Lbit;->p:I

    .line 972
    iget v0, p1, Lbit;->q:I

    iput v0, p0, Lbit;->q:I

    .line 973
    iget v0, p1, Lbit;->r:F

    iput v0, p0, Lbit;->r:F

    .line 974
    iget v0, p1, Lbit;->s:I

    iput v0, p0, Lbit;->s:I

    .line 975
    iget v0, p1, Lbit;->t:I

    iput v0, p0, Lbit;->t:I

    .line 976
    iget v0, p1, Lbit;->u:I

    iput v0, p0, Lbit;->u:I

    .line 977
    iget v0, p1, Lbit;->v:I

    iput v0, p0, Lbit;->v:I

    .line 978
    iget v0, p1, Lbit;->w:I

    iput v0, p0, Lbit;->w:I

    .line 979
    iget v0, p1, Lbit;->x:I

    iput v0, p0, Lbit;->x:I

    .line 980
    iget v0, p1, Lbit;->y:I

    iput v0, p0, Lbit;->y:I

    .line 981
    iget v0, p1, Lbit;->z:I

    iput v0, p0, Lbit;->z:I

    .line 982
    iget v0, p1, Lbit;->A:I

    iput v0, p0, Lbit;->A:I

    .line 983
    iget v0, p1, Lbit;->B:I

    iput v0, p0, Lbit;->B:I

    .line 984
    iget v0, p1, Lbit;->C:I

    iput v0, p0, Lbit;->C:I

    .line 985
    iget v0, p1, Lbit;->D:I

    iput v0, p0, Lbit;->D:I

    .line 986
    iget v0, p1, Lbit;->G:F

    iput v0, p0, Lbit;->G:F

    .line 987
    iget v0, p1, Lbit;->H:F

    iput v0, p0, Lbit;->H:F

    .line 988
    iget-object v0, p1, Lbit;->I:Ljava/lang/String;

    iput-object v0, p0, Lbit;->I:Ljava/lang/String;

    .line 989
    iget v0, p1, Lbit;->J:F

    iput v0, p0, Lbit;->J:F

    .line 990
    iget v0, p1, Lbit;->K:I

    iput v0, p0, Lbit;->K:I

    .line 991
    iget v0, p1, Lbit;->L:F

    iput v0, p0, Lbit;->L:F

    .line 992
    iget v0, p1, Lbit;->M:F

    iput v0, p0, Lbit;->M:F

    .line 993
    iget v0, p1, Lbit;->N:I

    iput v0, p0, Lbit;->N:I

    .line 994
    iget v0, p1, Lbit;->O:I

    iput v0, p0, Lbit;->O:I

    .line 995
    iget-boolean v0, p1, Lbit;->aa:Z

    iput-boolean v0, p0, Lbit;->aa:Z

    .line 996
    iget-boolean v0, p1, Lbit;->ab:Z

    iput-boolean v0, p0, Lbit;->ab:Z

    .line 997
    iget v0, p1, Lbit;->P:I

    iput v0, p0, Lbit;->P:I

    .line 998
    iget v0, p1, Lbit;->Q:I

    iput v0, p0, Lbit;->Q:I

    .line 999
    iget v0, p1, Lbit;->R:I

    iput v0, p0, Lbit;->R:I

    .line 1000
    iget v0, p1, Lbit;->T:I

    iput v0, p0, Lbit;->T:I

    .line 1001
    iget v0, p1, Lbit;->S:I

    iput v0, p0, Lbit;->S:I

    .line 1002
    iget v0, p1, Lbit;->U:I

    iput v0, p0, Lbit;->U:I

    .line 1003
    iget v0, p1, Lbit;->V:F

    iput v0, p0, Lbit;->V:F

    .line 1004
    iget v0, p1, Lbit;->W:F

    iput v0, p0, Lbit;->W:F

    .line 1005
    iget v0, p1, Lbit;->X:I

    iput v0, p0, Lbit;->X:I

    .line 1006
    iget v0, p1, Lbit;->Y:I

    iput v0, p0, Lbit;->Y:I

    .line 1007
    iget v0, p1, Lbit;->Z:I

    iput v0, p0, Lbit;->Z:I

    .line 1008
    iget-boolean v0, p1, Lbit;->ae:Z

    iput-boolean v0, p0, Lbit;->ae:Z

    .line 1009
    iget-boolean v0, p1, Lbit;->af:Z

    iput-boolean v0, p0, Lbit;->af:Z

    .line 1010
    iget-boolean v0, p1, Lbit;->ag:Z

    iput-boolean v0, p0, Lbit;->ag:Z

    .line 1011
    iget-boolean v0, p1, Lbit;->ah:Z

    iput-boolean v0, p0, Lbit;->ah:Z

    .line 1012
    iget v0, p1, Lbit;->al:I

    iput v0, p0, Lbit;->al:I

    .line 1013
    iget v0, p1, Lbit;->am:I

    iput v0, p0, Lbit;->am:I

    .line 1014
    iget v0, p1, Lbit;->an:I

    iput v0, p0, Lbit;->an:I

    .line 1015
    iget v0, p1, Lbit;->ao:I

    iput v0, p0, Lbit;->ao:I

    .line 1016
    iget v0, p1, Lbit;->ap:I

    iput v0, p0, Lbit;->ap:I

    .line 1017
    iget v0, p1, Lbit;->aq:I

    iput v0, p0, Lbit;->aq:I

    .line 1018
    iget v0, p1, Lbit;->ar:F

    iput v0, p0, Lbit;->ar:F

    .line 1019
    iget-object v0, p1, Lbit;->ac:Ljava/lang/String;

    iput-object v0, p0, Lbit;->ac:Ljava/lang/String;

    .line 1020
    iget v0, p1, Lbit;->ad:I

    iput v0, p0, Lbit;->ad:I

    .line 1021
    iget-object v0, p1, Lbit;->av:Lbev;

    iput-object v0, p0, Lbit;->av:Lbev;

    .line 1022
    iget-boolean v0, p1, Lbit;->E:Z

    iput-boolean v0, p0, Lbit;->E:Z

    .line 1023
    iget-boolean p1, p1, Lbit;->F:Z

    iput-boolean p1, p0, Lbit;->F:Z

    :cond_1
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lbit;->ah:Z

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    iput-boolean v1, p0, Lbit;->ae:Z

    .line 6
    .line 7
    iput-boolean v1, p0, Lbit;->af:Z

    .line 8
    .line 9
    iget v2, p0, Lbit;->width:I

    .line 10
    .line 11
    const/4 v3, -0x2

    .line 12
    if-ne v2, v3, :cond_0

    .line 13
    .line 14
    iget-boolean v2, p0, Lbit;->aa:Z

    .line 15
    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    iput-boolean v0, p0, Lbit;->ae:Z

    .line 19
    .line 20
    iget v2, p0, Lbit;->P:I

    .line 21
    .line 22
    if-nez v2, :cond_0

    .line 23
    .line 24
    iput v1, p0, Lbit;->P:I

    .line 25
    .line 26
    :cond_0
    iget v2, p0, Lbit;->height:I

    .line 27
    .line 28
    if-ne v2, v3, :cond_1

    .line 29
    .line 30
    iget-boolean v2, p0, Lbit;->ab:Z

    .line 31
    .line 32
    if-eqz v2, :cond_1

    .line 33
    .line 34
    iput-boolean v0, p0, Lbit;->af:Z

    .line 35
    .line 36
    iget v2, p0, Lbit;->Q:I

    .line 37
    .line 38
    if-nez v2, :cond_1

    .line 39
    .line 40
    iput v1, p0, Lbit;->Q:I

    .line 41
    .line 42
    :cond_1
    iget v2, p0, Lbit;->width:I

    .line 43
    .line 44
    const/4 v4, -0x1

    .line 45
    if-eqz v2, :cond_2

    .line 46
    .line 47
    iget v2, p0, Lbit;->width:I

    .line 48
    .line 49
    if-ne v2, v4, :cond_3

    .line 50
    .line 51
    :cond_2
    iput-boolean v0, p0, Lbit;->ae:Z

    .line 52
    .line 53
    iget v2, p0, Lbit;->width:I

    .line 54
    .line 55
    if-nez v2, :cond_3

    .line 56
    .line 57
    iget v2, p0, Lbit;->P:I

    .line 58
    .line 59
    if-ne v2, v1, :cond_3

    .line 60
    .line 61
    iput v3, p0, Lbit;->width:I

    .line 62
    .line 63
    iput-boolean v1, p0, Lbit;->aa:Z

    .line 64
    .line 65
    :cond_3
    iget v2, p0, Lbit;->height:I

    .line 66
    .line 67
    if-eqz v2, :cond_4

    .line 68
    .line 69
    iget v2, p0, Lbit;->height:I

    .line 70
    .line 71
    if-ne v2, v4, :cond_5

    .line 72
    .line 73
    :cond_4
    iput-boolean v0, p0, Lbit;->af:Z

    .line 74
    .line 75
    iget v0, p0, Lbit;->height:I

    .line 76
    .line 77
    if-nez v0, :cond_5

    .line 78
    .line 79
    iget v0, p0, Lbit;->Q:I

    .line 80
    .line 81
    if-ne v0, v1, :cond_5

    .line 82
    .line 83
    iput v3, p0, Lbit;->height:I

    .line 84
    .line 85
    iput-boolean v1, p0, Lbit;->ab:Z

    .line 86
    .line 87
    :cond_5
    iget v0, p0, Lbit;->c:F

    .line 88
    .line 89
    const/high16 v2, -0x40800000    # -1.0f

    .line 90
    .line 91
    cmpl-float v0, v0, v2

    .line 92
    .line 93
    if-nez v0, :cond_6

    .line 94
    .line 95
    iget v0, p0, Lbit;->a:I

    .line 96
    .line 97
    if-ne v0, v4, :cond_6

    .line 98
    .line 99
    iget v0, p0, Lbit;->b:I

    .line 100
    .line 101
    if-eq v0, v4, :cond_8

    .line 102
    .line 103
    :cond_6
    iput-boolean v1, p0, Lbit;->ah:Z

    .line 104
    .line 105
    iput-boolean v1, p0, Lbit;->ae:Z

    .line 106
    .line 107
    iput-boolean v1, p0, Lbit;->af:Z

    .line 108
    .line 109
    iget-object v0, p0, Lbit;->av:Lbev;

    .line 110
    .line 111
    instance-of v0, v0, Lbey;

    .line 112
    .line 113
    if-nez v0, :cond_7

    .line 114
    .line 115
    new-instance v0, Lbey;

    .line 116
    .line 117
    invoke-direct {v0}, Lbey;-><init>()V

    .line 118
    .line 119
    .line 120
    iput-object v0, p0, Lbit;->av:Lbev;

    .line 121
    .line 122
    :cond_7
    iget-object v0, p0, Lbit;->av:Lbev;

    .line 123
    .line 124
    check-cast v0, Lbey;

    .line 125
    .line 126
    iget p0, p0, Lbit;->Z:I

    .line 127
    .line 128
    invoke-virtual {v0, p0}, Lbey;->d(I)V

    .line 129
    .line 130
    .line 131
    :cond_8
    return-void
.end method

.method public final resolveLayoutDirection(I)V
    .locals 13

    .line 1
    iget v0, p0, Lbit;->leftMargin:I

    .line 2
    .line 3
    iget v1, p0, Lbit;->rightMargin:I

    .line 4
    .line 5
    invoke-super {p0, p1}, Landroid/view/ViewGroup$MarginLayoutParams;->resolveLayoutDirection(I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lbit;->getLayoutDirection()I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    const/4 v2, -0x1

    .line 13
    iput v2, p0, Lbit;->an:I

    .line 14
    .line 15
    iput v2, p0, Lbit;->ao:I

    .line 16
    .line 17
    iput v2, p0, Lbit;->al:I

    .line 18
    .line 19
    iput v2, p0, Lbit;->am:I

    .line 20
    .line 21
    iget v3, p0, Lbit;->w:I

    .line 22
    .line 23
    iput v3, p0, Lbit;->ap:I

    .line 24
    .line 25
    iget v3, p0, Lbit;->y:I

    .line 26
    .line 27
    iput v3, p0, Lbit;->aq:I

    .line 28
    .line 29
    iget v3, p0, Lbit;->G:F

    .line 30
    .line 31
    iput v3, p0, Lbit;->ar:F

    .line 32
    .line 33
    iget v4, p0, Lbit;->a:I

    .line 34
    .line 35
    iput v4, p0, Lbit;->as:I

    .line 36
    .line 37
    iget v5, p0, Lbit;->b:I

    .line 38
    .line 39
    iput v5, p0, Lbit;->at:I

    .line 40
    .line 41
    iget v6, p0, Lbit;->c:F

    .line 42
    .line 43
    iput v6, p0, Lbit;->au:F

    .line 44
    .line 45
    iget v7, p0, Lbit;->s:I

    .line 46
    .line 47
    const/high16 v8, -0x80000000

    .line 48
    .line 49
    const/4 v9, 0x1

    .line 50
    if-ne p1, v9, :cond_9

    .line 51
    .line 52
    if-eq v7, v2, :cond_0

    .line 53
    .line 54
    iput v7, p0, Lbit;->an:I

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_0
    iget p1, p0, Lbit;->t:I

    .line 58
    .line 59
    if-eq p1, v2, :cond_1

    .line 60
    .line 61
    iput p1, p0, Lbit;->ao:I

    .line 62
    .line 63
    :goto_0
    move p1, v9

    .line 64
    goto :goto_1

    .line 65
    :cond_1
    const/4 p1, 0x0

    .line 66
    :goto_1
    iget v10, p0, Lbit;->u:I

    .line 67
    .line 68
    if-eq v10, v2, :cond_2

    .line 69
    .line 70
    iput v10, p0, Lbit;->am:I

    .line 71
    .line 72
    move p1, v9

    .line 73
    :cond_2
    iget v11, p0, Lbit;->v:I

    .line 74
    .line 75
    if-eq v11, v2, :cond_3

    .line 76
    .line 77
    iput v11, p0, Lbit;->al:I

    .line 78
    .line 79
    move p1, v9

    .line 80
    :cond_3
    iget v12, p0, Lbit;->A:I

    .line 81
    .line 82
    if-eq v12, v8, :cond_4

    .line 83
    .line 84
    iput v12, p0, Lbit;->aq:I

    .line 85
    .line 86
    :cond_4
    iget v12, p0, Lbit;->B:I

    .line 87
    .line 88
    if-eq v12, v8, :cond_5

    .line 89
    .line 90
    iput v12, p0, Lbit;->ap:I

    .line 91
    .line 92
    :cond_5
    const/high16 v8, 0x3f800000    # 1.0f

    .line 93
    .line 94
    if-eqz p1, :cond_6

    .line 95
    .line 96
    sub-float p1, v8, v3

    .line 97
    .line 98
    iput p1, p0, Lbit;->ar:F

    .line 99
    .line 100
    :cond_6
    iget-boolean p1, p0, Lbit;->ah:Z

    .line 101
    .line 102
    if-eqz p1, :cond_f

    .line 103
    .line 104
    iget p1, p0, Lbit;->Z:I

    .line 105
    .line 106
    if-ne p1, v9, :cond_f

    .line 107
    .line 108
    iget-boolean p1, p0, Lbit;->d:Z

    .line 109
    .line 110
    if-eqz p1, :cond_f

    .line 111
    .line 112
    const/high16 p1, -0x40800000    # -1.0f

    .line 113
    .line 114
    cmpl-float v3, v6, p1

    .line 115
    .line 116
    if-eqz v3, :cond_7

    .line 117
    .line 118
    sub-float/2addr v8, v6

    .line 119
    iput v8, p0, Lbit;->au:F

    .line 120
    .line 121
    iput v2, p0, Lbit;->as:I

    .line 122
    .line 123
    iput v2, p0, Lbit;->at:I

    .line 124
    .line 125
    goto :goto_3

    .line 126
    :cond_7
    if-eq v4, v2, :cond_8

    .line 127
    .line 128
    iput v4, p0, Lbit;->at:I

    .line 129
    .line 130
    iput v2, p0, Lbit;->as:I

    .line 131
    .line 132
    goto :goto_2

    .line 133
    :cond_8
    if-eq v5, v2, :cond_f

    .line 134
    .line 135
    iput v5, p0, Lbit;->as:I

    .line 136
    .line 137
    iput v2, p0, Lbit;->at:I

    .line 138
    .line 139
    :goto_2
    iput p1, p0, Lbit;->au:F

    .line 140
    .line 141
    goto :goto_3

    .line 142
    :cond_9
    if-eq v7, v2, :cond_a

    .line 143
    .line 144
    iput v7, p0, Lbit;->am:I

    .line 145
    .line 146
    :cond_a
    iget p1, p0, Lbit;->t:I

    .line 147
    .line 148
    if-eq p1, v2, :cond_b

    .line 149
    .line 150
    iput p1, p0, Lbit;->al:I

    .line 151
    .line 152
    :cond_b
    iget v10, p0, Lbit;->u:I

    .line 153
    .line 154
    if-eq v10, v2, :cond_c

    .line 155
    .line 156
    iput v10, p0, Lbit;->an:I

    .line 157
    .line 158
    :cond_c
    iget v11, p0, Lbit;->v:I

    .line 159
    .line 160
    if-eq v11, v2, :cond_d

    .line 161
    .line 162
    iput v11, p0, Lbit;->ao:I

    .line 163
    .line 164
    :cond_d
    iget p1, p0, Lbit;->A:I

    .line 165
    .line 166
    if-eq p1, v8, :cond_e

    .line 167
    .line 168
    iput p1, p0, Lbit;->ap:I

    .line 169
    .line 170
    :cond_e
    iget p1, p0, Lbit;->B:I

    .line 171
    .line 172
    if-eq p1, v8, :cond_f

    .line 173
    .line 174
    iput p1, p0, Lbit;->aq:I

    .line 175
    .line 176
    :cond_f
    :goto_3
    if-ne v10, v2, :cond_13

    .line 177
    .line 178
    if-ne v11, v2, :cond_13

    .line 179
    .line 180
    iget p1, p0, Lbit;->t:I

    .line 181
    .line 182
    if-ne p1, v2, :cond_13

    .line 183
    .line 184
    if-ne v7, v2, :cond_13

    .line 185
    .line 186
    iget p1, p0, Lbit;->g:I

    .line 187
    .line 188
    if-eq p1, v2, :cond_10

    .line 189
    .line 190
    iput p1, p0, Lbit;->an:I

    .line 191
    .line 192
    iget p1, p0, Lbit;->rightMargin:I

    .line 193
    .line 194
    if-gtz p1, :cond_11

    .line 195
    .line 196
    if-lez v1, :cond_11

    .line 197
    .line 198
    iput v1, p0, Lbit;->rightMargin:I

    .line 199
    .line 200
    goto :goto_4

    .line 201
    :cond_10
    iget p1, p0, Lbit;->h:I

    .line 202
    .line 203
    if-eq p1, v2, :cond_11

    .line 204
    .line 205
    iput p1, p0, Lbit;->ao:I

    .line 206
    .line 207
    iget p1, p0, Lbit;->rightMargin:I

    .line 208
    .line 209
    if-gtz p1, :cond_11

    .line 210
    .line 211
    if-lez v1, :cond_11

    .line 212
    .line 213
    iput v1, p0, Lbit;->rightMargin:I

    .line 214
    .line 215
    :cond_11
    :goto_4
    iget p1, p0, Lbit;->e:I

    .line 216
    .line 217
    if-eq p1, v2, :cond_12

    .line 218
    .line 219
    iput p1, p0, Lbit;->al:I

    .line 220
    .line 221
    iget p1, p0, Lbit;->leftMargin:I

    .line 222
    .line 223
    if-gtz p1, :cond_13

    .line 224
    .line 225
    if-lez v0, :cond_13

    .line 226
    .line 227
    iput v0, p0, Lbit;->leftMargin:I

    .line 228
    .line 229
    goto :goto_5

    .line 230
    :cond_12
    iget p1, p0, Lbit;->f:I

    .line 231
    .line 232
    if-eq p1, v2, :cond_13

    .line 233
    .line 234
    iput p1, p0, Lbit;->am:I

    .line 235
    .line 236
    iget p1, p0, Lbit;->leftMargin:I

    .line 237
    .line 238
    if-gtz p1, :cond_13

    .line 239
    .line 240
    if-lez v0, :cond_13

    .line 241
    .line 242
    iput v0, p0, Lbit;->leftMargin:I

    .line 243
    .line 244
    :cond_13
    :goto_5
    return-void
.end method
