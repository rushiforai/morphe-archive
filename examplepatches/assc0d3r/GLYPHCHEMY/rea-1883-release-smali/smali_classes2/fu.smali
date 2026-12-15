.class public final Lfu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfu;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p2, p0, Lfu;->$cid:I

    iput-object p1, p0, Lfu;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I[B)V
    .locals 0

    .line 12
    iput p2, p0, Lfu;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfu;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onGlobalLayout()V
    .locals 5

    .line 1
    iget v0, p0, Lfu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lfu;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lwee;

    .line 10
    .line 11
    invoke-virtual {p0}, Lwee;->A()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :pswitch_0
    iget-object p0, p0, Lfu;->a:Ljava/lang/Object;

    .line 16
    .line 17
    move-object v0, p0

    .line 18
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 19
    .line 20
    iget-boolean v1, v0, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->e:Z

    .line 21
    .line 22
    if-eqz v1, :cond_b

    .line 23
    .line 24
    new-instance v1, Landroid/graphics/Rect;

    .line 25
    .line 26
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 27
    .line 28
    .line 29
    check-cast p0, Landroid/view/View;

    .line 30
    .line 31
    invoke-static {p0, v1}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 32
    .line 33
    .line 34
    iget-object p0, v0, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->f:Landroid/graphics/Rect;

    .line 35
    .line 36
    invoke-virtual {p0, v1}, Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    if-nez p0, :cond_b

    .line 41
    .line 42
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->g()V

    .line 43
    .line 44
    .line 45
    return-void

    .line 46
    :pswitch_1
    iget-object p0, p0, Lfu;->a:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast p0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;

    .line 49
    .line 50
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->c:Landroid/view/View;

    .line 51
    .line 52
    if-eqz v0, :cond_b

    .line 53
    .line 54
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-eqz v0, :cond_b

    .line 59
    .line 60
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->b:Landroid/graphics/Rect;

    .line 61
    .line 62
    new-instance v1, Landroid/graphics/Rect;

    .line 63
    .line 64
    invoke-direct {v1, v0}, Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V

    .line 65
    .line 66
    .line 67
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->c:Landroid/view/View;

    .line 68
    .line 69
    invoke-static {v2, v0}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v0, v1}, Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    move-result v2

    .line 76
    if-nez v2, :cond_b

    .line 77
    .line 78
    iget v2, p0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->e:I

    .line 79
    .line 80
    const/4 v3, 0x3

    .line 81
    if-eq v2, v3, :cond_3

    .line 82
    .line 83
    const/4 v3, 0x4

    .line 84
    if-eq v2, v3, :cond_3

    .line 85
    .line 86
    iget v2, v0, Landroid/graphics/Rect;->top:I

    .line 87
    .line 88
    iget v3, v1, Landroid/graphics/Rect;->top:I

    .line 89
    .line 90
    if-ne v2, v3, :cond_0

    .line 91
    .line 92
    iget v2, v0, Landroid/graphics/Rect;->bottom:I

    .line 93
    .line 94
    iget v3, v1, Landroid/graphics/Rect;->bottom:I

    .line 95
    .line 96
    if-eq v2, v3, :cond_1

    .line 97
    .line 98
    :cond_0
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->a:Landroid/graphics/Rect;

    .line 99
    .line 100
    invoke-virtual {p0, v0, v2}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->c(Landroid/graphics/Rect;Landroid/graphics/Rect;)V

    .line 101
    .line 102
    .line 103
    :cond_1
    iget v2, v0, Landroid/graphics/Rect;->left:I

    .line 104
    .line 105
    iget v3, v1, Landroid/graphics/Rect;->left:I

    .line 106
    .line 107
    if-ne v2, v3, :cond_2

    .line 108
    .line 109
    iget v2, v0, Landroid/graphics/Rect;->right:I

    .line 110
    .line 111
    iget v1, v1, Landroid/graphics/Rect;->right:I

    .line 112
    .line 113
    if-eq v2, v1, :cond_4

    .line 114
    .line 115
    :cond_2
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->d:Landroid/view/View;

    .line 116
    .line 117
    invoke-virtual {p0, v1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->a(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 118
    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_3
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->a:Landroid/graphics/Rect;

    .line 122
    .line 123
    invoke-virtual {p0, v0, v1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->b(Landroid/graphics/Rect;Landroid/graphics/Rect;)V

    .line 124
    .line 125
    .line 126
    :cond_4
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->requestLayout()V

    .line 127
    .line 128
    .line 129
    return-void

    .line 130
    :pswitch_2
    iget-object p0, p0, Lfu;->a:Ljava/lang/Object;

    .line 131
    .line 132
    move-object v0, p0

    .line 133
    check-cast v0, Lmtg;

    .line 134
    .line 135
    iget-object v2, v0, Lmtg;->h:Landroid/view/View;

    .line 136
    .line 137
    if-eqz v2, :cond_b

    .line 138
    .line 139
    invoke-static {v2}, Ltrw;->L(Landroid/view/View;)Z

    .line 140
    .line 141
    .line 142
    move-result v2

    .line 143
    if-nez v2, :cond_5

    .line 144
    .line 145
    iget-object p0, v0, Lmtg;->h:Landroid/view/View;

    .line 146
    .line 147
    invoke-virtual {p0}, Landroid/view/View;->getId()I

    .line 148
    .line 149
    .line 150
    move-result p0

    .line 151
    invoke-virtual {v0, p0}, Lmtg;->g(I)V

    .line 152
    .line 153
    .line 154
    return-void

    .line 155
    :cond_5
    iget-object v2, v0, Lmtg;->h:Landroid/view/View;

    .line 156
    .line 157
    iget-object v3, v0, Lmtg;->c:Landroid/graphics/Rect;

    .line 158
    .line 159
    invoke-virtual {v2, v3}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 160
    .line 161
    .line 162
    iget-object v2, v0, Lmtg;->e:Landroid/graphics/Rect;

    .line 163
    .line 164
    invoke-virtual {v2, v3}, Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z

    .line 165
    .line 166
    .line 167
    move-result v2

    .line 168
    if-nez v2, :cond_b

    .line 169
    .line 170
    iget-object v2, v0, Lmtg;->h:Landroid/view/View;

    .line 171
    .line 172
    invoke-virtual {v0, v2}, Lmtg;->f(Landroid/view/View;)V

    .line 173
    .line 174
    .line 175
    iget-object v2, v0, Lmtg;->n:Lycd;

    .line 176
    .line 177
    if-eqz v2, :cond_6

    .line 178
    .line 179
    invoke-interface {v2, v1}, Lycd;->cancel(Z)Z

    .line 180
    .line 181
    .line 182
    const/4 v1, 0x0

    .line 183
    iput-object v1, v0, Lmtg;->n:Lycd;

    .line 184
    .line 185
    :cond_6
    sget-object v1, Lnqi;->b:Lnqi;

    .line 186
    .line 187
    new-instance v2, Lmvn;

    .line 188
    .line 189
    const/4 v3, 0x1

    .line 190
    invoke-direct {v2, p0, v3}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 191
    .line 192
    .line 193
    const-wide/16 v3, 0x190

    .line 194
    .line 195
    sget-object p0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 196
    .line 197
    invoke-interface {v1, v2, v3, v4, p0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    iput-object p0, v0, Lmtg;->n:Lycd;

    .line 202
    .line 203
    return-void

    .line 204
    :pswitch_3
    iget-object p0, p0, Lfu;->a:Ljava/lang/Object;

    .line 205
    .line 206
    move-object v0, p0

    .line 207
    check-cast v0, Lhl;

    .line 208
    .line 209
    iget-object v1, v0, Lhl;->d:Lho;

    .line 210
    .line 211
    invoke-virtual {v1}, Landroid/view/View;->isAttachedToWindow()Z

    .line 212
    .line 213
    .line 214
    move-result v2

    .line 215
    if-eqz v2, :cond_7

    .line 216
    .line 217
    iget-object v2, v0, Lhl;->c:Landroid/graphics/Rect;

    .line 218
    .line 219
    invoke-virtual {v1, v2}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 220
    .line 221
    .line 222
    move-result v1

    .line 223
    if-eqz v1, :cond_7

    .line 224
    .line 225
    invoke-virtual {v0}, Lhl;->n()V

    .line 226
    .line 227
    .line 228
    invoke-static {v0}, Lhl;->m(Lhl;)V

    .line 229
    .line 230
    .line 231
    return-void

    .line 232
    :cond_7
    check-cast p0, Ljm;

    .line 233
    .line 234
    invoke-virtual {p0}, Ljm;->k()V

    .line 235
    .line 236
    .line 237
    return-void

    .line 238
    :pswitch_4
    iget-object v0, p0, Lfu;->a:Ljava/lang/Object;

    .line 239
    .line 240
    check-cast v0, Lho;

    .line 241
    .line 242
    iget-object v1, v0, Lho;->b:Lhn;

    .line 243
    .line 244
    invoke-interface {v1}, Lhn;->u()Z

    .line 245
    .line 246
    .line 247
    move-result v1

    .line 248
    if-nez v1, :cond_8

    .line 249
    .line 250
    invoke-virtual {v0}, Lho;->b()V

    .line 251
    .line 252
    .line 253
    :cond_8
    invoke-virtual {v0}, Lho;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    if-eqz v0, :cond_b

    .line 258
    .line 259
    invoke-virtual {v0, p0}, Landroid/view/ViewTreeObserver;->removeOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 260
    .line 261
    .line 262
    goto :goto_2

    .line 263
    :pswitch_5
    iget-object p0, p0, Lfu;->a:Ljava/lang/Object;

    .line 264
    .line 265
    check-cast p0, Ley;

    .line 266
    .line 267
    invoke-virtual {p0}, Ley;->u()Z

    .line 268
    .line 269
    .line 270
    move-result v0

    .line 271
    if-eqz v0, :cond_b

    .line 272
    .line 273
    iget-object v0, p0, Ley;->b:Ljava/util/List;

    .line 274
    .line 275
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 276
    .line 277
    .line 278
    move-result v2

    .line 279
    if-lez v2, :cond_b

    .line 280
    .line 281
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 282
    .line 283
    .line 284
    move-result-object v1

    .line 285
    check-cast v1, Lueq;

    .line 286
    .line 287
    iget-object v1, v1, Lueq;->c:Ljava/lang/Object;

    .line 288
    .line 289
    check-cast v1, Ljm;

    .line 290
    .line 291
    iget-boolean v1, v1, Ljm;->o:Z

    .line 292
    .line 293
    if-nez v1, :cond_b

    .line 294
    .line 295
    iget-object v1, p0, Ley;->d:Landroid/view/View;

    .line 296
    .line 297
    if-eqz v1, :cond_9

    .line 298
    .line 299
    invoke-virtual {v1}, Landroid/view/View;->isShown()Z

    .line 300
    .line 301
    .line 302
    move-result v1

    .line 303
    if-eqz v1, :cond_9

    .line 304
    .line 305
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 306
    .line 307
    .line 308
    move-result-object p0

    .line 309
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 310
    .line 311
    .line 312
    move-result v0

    .line 313
    if-eqz v0, :cond_b

    .line 314
    .line 315
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v0

    .line 319
    check-cast v0, Lueq;

    .line 320
    .line 321
    iget-object v0, v0, Lueq;->c:Ljava/lang/Object;

    .line 322
    .line 323
    check-cast v0, Ljm;

    .line 324
    .line 325
    invoke-virtual {v0}, Ljm;->s()V

    .line 326
    .line 327
    .line 328
    goto :goto_1

    .line 329
    :cond_9
    invoke-virtual {p0}, Ley;->k()V

    .line 330
    .line 331
    .line 332
    goto :goto_2

    .line 333
    :pswitch_6
    iget-object p0, p0, Lfu;->a:Ljava/lang/Object;

    .line 334
    .line 335
    check-cast p0, Lfv;

    .line 336
    .line 337
    invoke-virtual {p0}, Lfv;->u()Z

    .line 338
    .line 339
    .line 340
    move-result v0

    .line 341
    if-eqz v0, :cond_b

    .line 342
    .line 343
    iget-object v0, p0, Lfv;->a:Ljp;

    .line 344
    .line 345
    iget-boolean v1, v0, Ljm;->o:Z

    .line 346
    .line 347
    if-nez v1, :cond_b

    .line 348
    .line 349
    iget-object v1, p0, Lfv;->c:Landroid/view/View;

    .line 350
    .line 351
    if-eqz v1, :cond_a

    .line 352
    .line 353
    invoke-virtual {v1}, Landroid/view/View;->isShown()Z

    .line 354
    .line 355
    .line 356
    move-result v1

    .line 357
    if-eqz v1, :cond_a

    .line 358
    .line 359
    invoke-virtual {v0}, Ljm;->s()V

    .line 360
    .line 361
    .line 362
    goto :goto_2

    .line 363
    :cond_a
    invoke-virtual {p0}, Lfv;->k()V

    .line 364
    .line 365
    .line 366
    :cond_b
    :goto_2
    return-void

    .line 367
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
