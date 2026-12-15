.class public final synthetic Lfqt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;Landroid/content/Context;I)V
    .locals 0

    .line 1
    iput p4, p0, Lfqt;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfqt;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfqt;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lfqt;->a:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p4, p0, Lfqt;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfqt;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfqt;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfqt;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p4, p0, Lfqt;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfqt;->c:Ljava/lang/Object;

    iput-object p2, p0, Lfqt;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfqt;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 15
    iput p4, p0, Lfqt;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfqt;->c:Ljava/lang/Object;

    iput-object p2, p0, Lfqt;->a:Ljava/lang/Object;

    iput-object p3, p0, Lfqt;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[I)V
    .locals 0

    .line 16
    iput p4, p0, Lfqt;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfqt;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfqt;->c:Ljava/lang/Object;

    iput-object p3, p0, Lfqt;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 17
    iput p4, p0, Lfqt;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfqt;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfqt;->a:Ljava/lang/Object;

    iput-object p3, p0, Lfqt;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 12

    .line 1
    iget v0, p0, Lfqt;->$cid:I

    .line 2
    .line 3
    const v1, 0x7f140043

    .line 4
    .line 5
    .line 6
    const-string v2, ""

    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    const/4 v4, 0x1

    .line 10
    const/4 v5, 0x0

    .line 11
    packed-switch v0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    iget-object p1, p0, Lfqt;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p1, Landroid/view/View;

    .line 17
    .line 18
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-static {p1}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iget-object v0, p0, Lfqt;->c:Ljava/lang/Object;

    .line 27
    .line 28
    iget-object p0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v0, [Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {p1, p0, v0}, Lqte;->m(Lqtc;[Ljava/lang/String;)Z

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :pswitch_0
    iget-object p1, p0, Lfqt;->c:Ljava/lang/Object;

    .line 37
    .line 38
    move-object v0, p1

    .line 39
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;

    .line 40
    .line 41
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->d:Ljava/util/function/Consumer;

    .line 42
    .line 43
    if-eqz v1, :cond_0

    .line 44
    .line 45
    iget-object v2, p0, Lfqt;->b:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-static {v1, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    :cond_0
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->r:Ljava/lang/Runnable;

    .line 51
    .line 52
    if-eqz v1, :cond_1

    .line 53
    .line 54
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 55
    .line 56
    .line 57
    iput-object v3, v0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->r:Ljava/lang/Runnable;

    .line 58
    .line 59
    :cond_1
    iget-object p0, p0, Lfqt;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 62
    .line 63
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;->O()Loki;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    invoke-virtual {p1}, Loki;->E()Lqxf;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    check-cast p0, Landroid/view/View;

    .line 72
    .line 73
    invoke-interface {p1, p0, v3, v5}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 74
    .line 75
    .line 76
    return-void

    .line 77
    :pswitch_1
    sget-object p1, Ljyd;->b:Ljyd;

    .line 78
    .line 79
    iget-object v0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast v0, Ljxm;

    .line 82
    .line 83
    invoke-virtual {v0}, Ljxm;->y()Lxaf;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    const/4 v2, 0x2

    .line 88
    new-array v2, v2, [Ljava/lang/Object;

    .line 89
    .line 90
    sget-object v6, Lxve;->e:Lxve;

    .line 91
    .line 92
    aput-object v6, v2, v5

    .line 93
    .line 94
    aput-object v1, v2, v4

    .line 95
    .line 96
    iget-object v1, p0, Lfqt;->c:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;

    .line 99
    .line 100
    iget-object v4, v1, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->p:Lqhw;

    .line 101
    .line 102
    invoke-interface {v4, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    iget-object p1, v1, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->o:Ljxi;

    .line 106
    .line 107
    new-instance v2, Ljxg;

    .line 108
    .line 109
    const-string v4, "sharing_link"

    .line 110
    .line 111
    invoke-direct {v2, p1, v0, v4, v3}, Ljxg;-><init>(Ljxi;Ljxm;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)V

    .line 112
    .line 113
    .line 114
    invoke-interface {v2}, Ljava/lang/Runnable;->run()V

    .line 115
    .line 116
    .line 117
    iget-object p0, p0, Lfqt;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast p0, Landroid/app/Dialog;

    .line 120
    .line 121
    invoke-virtual {p0}, Landroid/app/Dialog;->dismiss()V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->finish()V

    .line 125
    .line 126
    .line 127
    return-void

    .line 128
    :pswitch_2
    iget-object v0, p0, Lfqt;->c:Ljava/lang/Object;

    .line 129
    .line 130
    check-cast v0, Ljkt;

    .line 131
    .line 132
    iget v1, v0, Ljkt;->B:I

    .line 133
    .line 134
    iget-object v2, p0, Lfqt;->b:Ljava/lang/Object;

    .line 135
    .line 136
    invoke-interface {v2, p1, v1, v4}, Ljks;->a(Landroid/view/View;IZ)V

    .line 137
    .line 138
    .line 139
    check-cast p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 140
    .line 141
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 142
    .line 143
    iget-object v1, p1, Loip;->b:Ljava/lang/String;

    .line 144
    .line 145
    iget-object p0, p0, Lfqt;->a:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast p0, Ljko;

    .line 148
    .line 149
    iget-object p0, p0, Ljko;->e:Lhac;

    .line 150
    .line 151
    invoke-virtual {p0, v1}, Lhac;->i(Ljava/lang/String;)Z

    .line 152
    .line 153
    .line 154
    move-result p0

    .line 155
    if-eqz p0, :cond_10

    .line 156
    .line 157
    iget-object p0, v0, Ljkt;->s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 158
    .line 159
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->e(Loip;)V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :pswitch_3
    iget-object v3, p0, Lfqt;->c:Ljava/lang/Object;

    .line 164
    .line 165
    iget-object v2, p0, Lfqt;->a:Ljava/lang/Object;

    .line 166
    .line 167
    new-instance v0, Lhrg;

    .line 168
    .line 169
    iget-object v1, p0, Lfqt;->b:Ljava/lang/Object;

    .line 170
    .line 171
    const/4 v4, 0x7

    .line 172
    const/4 v5, 0x0

    .line 173
    invoke-direct/range {v0 .. v5}, Lhrg;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 174
    .line 175
    .line 176
    const-wide/16 v1, 0xc8

    .line 177
    .line 178
    invoke-virtual {p1, v0, v1, v2}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 179
    .line 180
    .line 181
    return-void

    .line 182
    :pswitch_4
    iget-object p1, p0, Lfqt;->c:Ljava/lang/Object;

    .line 183
    .line 184
    check-cast p1, Liaq;

    .line 185
    .line 186
    iget-boolean v0, p1, Liaq;->N:Z

    .line 187
    .line 188
    if-eqz v0, :cond_2

    .line 189
    .line 190
    iget-object v0, p0, Lfqt;->a:Ljava/lang/Object;

    .line 191
    .line 192
    instance-of v0, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;

    .line 193
    .line 194
    if-nez v0, :cond_2

    .line 195
    .line 196
    invoke-virtual {p1}, Liaq;->v()V

    .line 197
    .line 198
    .line 199
    :cond_2
    iget-object p0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 200
    .line 201
    if-eqz p0, :cond_10

    .line 202
    .line 203
    iget-boolean v0, p1, Liaq;->P:Z

    .line 204
    .line 205
    if-eqz v0, :cond_3

    .line 206
    .line 207
    iget-object p0, p1, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 208
    .line 209
    invoke-virtual {p0, v5}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->G(Z)V

    .line 210
    .line 211
    .line 212
    return-void

    .line 213
    :cond_3
    check-cast p0, Ltrb;

    .line 214
    .line 215
    invoke-virtual {p0}, Ltrb;->f()V

    .line 216
    .line 217
    .line 218
    return-void

    .line 219
    :pswitch_5
    iget-object v0, p0, Lfqt;->c:Ljava/lang/Object;

    .line 220
    .line 221
    check-cast v0, Lhsn;

    .line 222
    .line 223
    iget-object v1, v0, Lhsn;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 224
    .line 225
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 226
    .line 227
    .line 228
    move-result v1

    .line 229
    invoke-static {p1}, Lfhf;->bD(Landroid/view/View;)V

    .line 230
    .line 231
    .line 232
    iget-object p1, v0, Lhsn;->G:Lhrk;

    .line 233
    .line 234
    if-eqz p1, :cond_5

    .line 235
    .line 236
    invoke-virtual {p1, v1}, Lhrk;->y(I)Lhpq;

    .line 237
    .line 238
    .line 239
    move-result-object p1

    .line 240
    if-eqz p1, :cond_5

    .line 241
    .line 242
    iget-object p0, v0, Lhsn;->w:Landroid/support/v7/widget/RecyclerView;

    .line 243
    .line 244
    if-eqz p0, :cond_4

    .line 245
    .line 246
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    move-object v3, p0

    .line 251
    check-cast v3, Lhrj;

    .line 252
    .line 253
    :cond_4
    invoke-virtual {v0, v3, p1}, Lhsn;->v(Lhrj;Lhpq;)V

    .line 254
    .line 255
    .line 256
    invoke-virtual {v0}, Lhsn;->O()V

    .line 257
    .line 258
    .line 259
    return-void

    .line 260
    :cond_5
    iget-object p1, p0, Lfqt;->a:Ljava/lang/Object;

    .line 261
    .line 262
    iget-object p0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast p0, Lhrj;

    .line 265
    .line 266
    check-cast p1, Lhpq;

    .line 267
    .line 268
    invoke-virtual {v0, p0, p1}, Lhsn;->v(Lhrj;Lhpq;)V

    .line 269
    .line 270
    .line 271
    invoke-virtual {v0}, Lhsn;->O()V

    .line 272
    .line 273
    .line 274
    return-void

    .line 275
    :pswitch_6
    iget-object p1, p0, Lfqt;->c:Ljava/lang/Object;

    .line 276
    .line 277
    check-cast p1, Lcgm;

    .line 278
    .line 279
    const v0, 0x7f140aba

    .line 280
    .line 281
    .line 282
    invoke-virtual {p1, v0, v4}, Lcgm;->q(IZ)V

    .line 283
    .line 284
    .line 285
    iget-object p1, p0, Lfqt;->a:Ljava/lang/Object;

    .line 286
    .line 287
    check-cast p1, Lhrw;

    .line 288
    .line 289
    invoke-virtual {p1, v5}, Lhrw;->a(Z)V

    .line 290
    .line 291
    .line 292
    iget-object p0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast p0, Lhsa;

    .line 295
    .line 296
    invoke-virtual {p0}, Lhsa;->n()V

    .line 297
    .line 298
    .line 299
    invoke-virtual {p0}, Lhsa;->q()Z

    .line 300
    .line 301
    .line 302
    return-void

    .line 303
    :pswitch_7
    move-object v2, p1

    .line 304
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 305
    .line 306
    iget-boolean v0, v2, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 307
    .line 308
    iget-object v3, p0, Lfqt;->c:Ljava/lang/Object;

    .line 309
    .line 310
    iget-object v1, p0, Lfqt;->a:Ljava/lang/Object;

    .line 311
    .line 312
    if-eqz v0, :cond_6

    .line 313
    .line 314
    check-cast v1, Lhps;

    .line 315
    .line 316
    check-cast v3, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 317
    .line 318
    invoke-virtual {v1, v2, v3}, Lhps;->z(Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;)V

    .line 319
    .line 320
    .line 321
    return-void

    .line 322
    :cond_6
    iget-object p0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 323
    .line 324
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 325
    .line 326
    .line 327
    move-result-object p1

    .line 328
    new-instance v0, Lfeu;

    .line 329
    .line 330
    const/16 v4, 0x11

    .line 331
    .line 332
    const/4 v5, 0x0

    .line 333
    invoke-direct/range {v0 .. v5}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 334
    .line 335
    .line 336
    check-cast p0, Lpqu;

    .line 337
    .line 338
    invoke-virtual {p0, p1, v0}, Lpqu;->x(Landroid/content/Context;Ljava/lang/Runnable;)V

    .line 339
    .line 340
    .line 341
    return-void

    .line 342
    :pswitch_8
    move-object v2, p1

    .line 343
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 344
    .line 345
    iget-boolean v0, v2, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 346
    .line 347
    iget-object v3, p0, Lfqt;->c:Ljava/lang/Object;

    .line 348
    .line 349
    iget-object v1, p0, Lfqt;->a:Ljava/lang/Object;

    .line 350
    .line 351
    if-eqz v0, :cond_7

    .line 352
    .line 353
    check-cast v1, Lhps;

    .line 354
    .line 355
    check-cast v3, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 356
    .line 357
    invoke-virtual {v1, v2, v3}, Lhps;->A(Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;)V

    .line 358
    .line 359
    .line 360
    return-void

    .line 361
    :cond_7
    iget-object p0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 362
    .line 363
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 364
    .line 365
    .line 366
    move-result-object p1

    .line 367
    new-instance v0, Lfeu;

    .line 368
    .line 369
    const/16 v4, 0x12

    .line 370
    .line 371
    const/4 v5, 0x0

    .line 372
    invoke-direct/range {v0 .. v5}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 373
    .line 374
    .line 375
    check-cast p0, Lpqu;

    .line 376
    .line 377
    invoke-virtual {p0, p1, v0}, Lpqu;->x(Landroid/content/Context;Ljava/lang/Runnable;)V

    .line 378
    .line 379
    .line 380
    return-void

    .line 381
    :pswitch_9
    iget-object p1, p0, Lfqt;->a:Ljava/lang/Object;

    .line 382
    .line 383
    iget-object v0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 384
    .line 385
    iget-object p0, p0, Lfqt;->c:Ljava/lang/Object;

    .line 386
    .line 387
    check-cast p0, Lhps;

    .line 388
    .line 389
    check-cast v0, Lhpr;

    .line 390
    .line 391
    check-cast p1, Lhpq;

    .line 392
    .line 393
    invoke-virtual {p0, v0, p1}, Lhps;->C(Lhpr;Lhpq;)V

    .line 394
    .line 395
    .line 396
    return-void

    .line 397
    :pswitch_a
    iget-object p1, p0, Lfqt;->b:Ljava/lang/Object;

    .line 398
    .line 399
    check-cast p1, Lozm;

    .line 400
    .line 401
    iget-object p1, p1, Lozm;->m:Ljava/lang/Object;

    .line 402
    .line 403
    instance-of v0, p1, Likt;

    .line 404
    .line 405
    if-eqz v0, :cond_10

    .line 406
    .line 407
    iget-object v0, p0, Lfqt;->c:Ljava/lang/Object;

    .line 408
    .line 409
    iget-object p0, p0, Lfqt;->a:Ljava/lang/Object;

    .line 410
    .line 411
    check-cast p1, Likt;

    .line 412
    .line 413
    iget-object p1, p1, Likt;->a:Lmkn;

    .line 414
    .line 415
    iget p1, p1, Lmkn;->d:I

    .line 416
    .line 417
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 418
    .line 419
    .line 420
    move-result-object p1

    .line 421
    const v1, -0xea64

    .line 422
    .line 423
    .line 424
    invoke-static {v1, p1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 425
    .line 426
    .line 427
    move-result-object p1

    .line 428
    check-cast p0, Lonl;

    .line 429
    .line 430
    iget-object p0, p0, Lonl;->u:Ljava/lang/Object;

    .line 431
    .line 432
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 433
    .line 434
    .line 435
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 436
    .line 437
    .line 438
    return-void

    .line 439
    :pswitch_b
    iget-object p1, p0, Lfqt;->b:Ljava/lang/Object;

    .line 440
    .line 441
    sget-object v0, Lojr;->a:Lojr;

    .line 442
    .line 443
    move-object v1, p1

    .line 444
    check-cast v1, Lojs;

    .line 445
    .line 446
    iget-object v1, v1, Lojs;->e:Lojr;

    .line 447
    .line 448
    iget-object v2, p0, Lfqt;->a:Ljava/lang/Object;

    .line 449
    .line 450
    if-ne v1, v0, :cond_8

    .line 451
    .line 452
    check-cast v2, Lgzl;

    .line 453
    .line 454
    iget-object p0, v2, Lgzl;->h:Ljava/util/function/Consumer;

    .line 455
    .line 456
    if-eqz p0, :cond_10

    .line 457
    .line 458
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 459
    .line 460
    .line 461
    return-void

    .line 462
    :cond_8
    iget-object p0, p0, Lfqt;->c:Ljava/lang/Object;

    .line 463
    .line 464
    check-cast v2, Lgzl;

    .line 465
    .line 466
    iget-object p1, v2, Lgzl;->d:Landroid/content/Context;

    .line 467
    .line 468
    new-array v0, v4, [Ljava/lang/Object;

    .line 469
    .line 470
    aput-object p0, v0, v5

    .line 471
    .line 472
    const p0, 0x7f140262

    .line 473
    .line 474
    .line 475
    invoke-static {p1, v5, p0, v0}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 476
    .line 477
    .line 478
    return-void

    .line 479
    :pswitch_c
    iget-object v0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 480
    .line 481
    sget-object v1, Lfym;->b:Lfym;

    .line 482
    .line 483
    new-array v2, v5, [Ljava/lang/Object;

    .line 484
    .line 485
    check-cast v0, Lfyj;

    .line 486
    .line 487
    iget-object v3, v0, Lfyj;->b:Lfyk;

    .line 488
    .line 489
    iget-object v3, v3, Lfyk;->b:Lqhw;

    .line 490
    .line 491
    invoke-interface {v3, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 492
    .line 493
    .line 494
    iget-object v1, p0, Lfqt;->c:Ljava/lang/Object;

    .line 495
    .line 496
    iget-object p0, p0, Lfqt;->a:Ljava/lang/Object;

    .line 497
    .line 498
    new-instance v2, Landroid/content/Intent;

    .line 499
    .line 500
    check-cast p0, Landroid/content/Context;

    .line 501
    .line 502
    check-cast v1, Lskw;

    .line 503
    .line 504
    invoke-virtual {v0, p0, v1}, Lfyj;->d(Landroid/content/Context;Lskw;)Ljava/lang/String;

    .line 505
    .line 506
    .line 507
    move-result-object p0

    .line 508
    invoke-static {p0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 509
    .line 510
    .line 511
    move-result-object p0

    .line 512
    const-string v0, "android.intent.action.VIEW"

    .line 513
    .line 514
    invoke-direct {v2, v0, p0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 515
    .line 516
    .line 517
    const/high16 p0, 0x10000000

    .line 518
    .line 519
    invoke-virtual {v2, p0}, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;

    .line 520
    .line 521
    .line 522
    :try_start_0
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 523
    .line 524
    .line 525
    move-result-object p0

    .line 526
    invoke-virtual {p0, v2}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 527
    .line 528
    .line 529
    return-void

    .line 530
    :catch_0
    move-exception v0

    .line 531
    move-object p0, v0

    .line 532
    move-object v11, p0

    .line 533
    sget-object p0, Lfyk;->a:Lxhg;

    .line 534
    .line 535
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 536
    .line 537
    .line 538
    move-result-object v6

    .line 539
    const/16 v9, 0xeb

    .line 540
    .line 541
    const-string v10, "CrowdsourceExtension.java"

    .line 542
    .line 543
    const-string v7, "com/google/android/apps/inputmethod/libs/crowdsource/CrowdsourceExtension$1"

    .line 544
    .line 545
    const-string v8, "getDialogView"

    .line 546
    .line 547
    invoke-static/range {v6 .. v11}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 548
    .line 549
    .line 550
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 551
    .line 552
    .line 553
    move-result-object p0

    .line 554
    const p1, 0x7f14026c

    .line 555
    .line 556
    .line 557
    new-array v0, v5, [Ljava/lang/Object;

    .line 558
    .line 559
    invoke-static {p0, v5, p1, v0}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 560
    .line 561
    .line 562
    return-void

    .line 563
    :pswitch_d
    iget-object v0, p0, Lfqt;->c:Ljava/lang/Object;

    .line 564
    .line 565
    invoke-interface {v0}, Lkbf;->E()Lpnq;

    .line 566
    .line 567
    .line 568
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 569
    .line 570
    .line 571
    move-result-object p1

    .line 572
    const-class v1, Lsgi;

    .line 573
    .line 574
    invoke-static {p1, v1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 575
    .line 576
    .line 577
    move-result-object p1

    .line 578
    check-cast p1, Lsgi;

    .line 579
    .line 580
    invoke-interface {p1}, Lsgi;->bh()Lsgf;

    .line 581
    .line 582
    .line 583
    move-result-object p1

    .line 584
    const-string v1, "super_insert_quick_paste_used"

    .line 585
    .line 586
    invoke-virtual {p1, v1}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 587
    .line 588
    .line 589
    iget-object p1, p0, Lfqt;->a:Ljava/lang/Object;

    .line 590
    .line 591
    new-instance v6, Lfqu;

    .line 592
    .line 593
    const/4 v1, 0x5

    .line 594
    invoke-direct {v6, v0, p1, v1}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 595
    .line 596
    .line 597
    iget-object p0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 598
    .line 599
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 600
    .line 601
    .line 602
    move-result-object v8

    .line 603
    check-cast p0, Lfqz;

    .line 604
    .line 605
    invoke-virtual {p0}, Lfqz;->j()Ljava/lang/String;

    .line 606
    .line 607
    .line 608
    move-result-object v1

    .line 609
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 610
    .line 611
    .line 612
    move-result-object v1

    .line 613
    move-object v9, v1

    .line 614
    check-cast v9, Ljava/lang/String;

    .line 615
    .line 616
    iget-object v10, p0, Lfqz;->e:Lj$/time/Instant;

    .line 617
    .line 618
    invoke-interface {v0}, Lkbf;->E()Lpnq;

    .line 619
    .line 620
    .line 621
    move-result-object p0

    .line 622
    invoke-interface {p0}, Lpnq;->D()Lqhw;

    .line 623
    .line 624
    .line 625
    move-result-object v11

    .line 626
    move-object v7, p1

    .line 627
    check-cast v7, Landroid/content/Context;

    .line 628
    .line 629
    invoke-static/range {v6 .. v11}, Lftd;->i(Ljava/util/function/Function;Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lj$/time/Instant;Lqhw;)Z

    .line 630
    .line 631
    .line 632
    invoke-interface {v0, v5}, Lkbf;->g(Z)V

    .line 633
    .line 634
    .line 635
    return-void

    .line 636
    :pswitch_e
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 637
    .line 638
    .line 639
    iget-object p1, p0, Lfqt;->c:Ljava/lang/Object;

    .line 640
    .line 641
    check-cast p1, Lgx;

    .line 642
    .line 643
    invoke-virtual {p1}, Lgx;->getText()Landroid/text/Editable;

    .line 644
    .line 645
    .line 646
    move-result-object p1

    .line 647
    if-eqz p1, :cond_9

    .line 648
    .line 649
    move-object v2, p1

    .line 650
    :cond_9
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 651
    .line 652
    .line 653
    move-result p1

    .line 654
    if-eqz p1, :cond_a

    .line 655
    .line 656
    iget-object p0, p0, Lfqt;->a:Ljava/lang/Object;

    .line 657
    .line 658
    new-array p1, v5, [Ljava/lang/Object;

    .line 659
    .line 660
    check-cast p0, Landroid/content/Context;

    .line 661
    .line 662
    invoke-static {p0, v5, v1, p1}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 663
    .line 664
    .line 665
    return-void

    .line 666
    :cond_a
    iget-object p0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 667
    .line 668
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

    .line 669
    .line 670
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;->b:Lfsd;

    .line 671
    .line 672
    if-eqz p1, :cond_b

    .line 673
    .line 674
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;->y:Landroid/content/Context;

    .line 675
    .line 676
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;->c:Lfqz;

    .line 677
    .line 678
    invoke-interface {p1, v0, v1, v2}, Lfsd;->e(Landroid/content/Context;Lfqz;Ljava/lang/CharSequence;)V

    .line 679
    .line 680
    .line 681
    :cond_b
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;->k()V

    .line 682
    .line 683
    .line 684
    return-void

    .line 685
    :pswitch_f
    iget-object p1, p0, Lfqt;->b:Ljava/lang/Object;

    .line 686
    .line 687
    move-object v0, p1

    .line 688
    check-cast v0, Lfsa;

    .line 689
    .line 690
    iget-object v1, v0, Lfsa;->y:Landroid/widget/CheckBox;

    .line 691
    .line 692
    invoke-virtual {v1}, Landroid/widget/CheckBox;->isChecked()Z

    .line 693
    .line 694
    .line 695
    move-result v1

    .line 696
    iget-object v2, p0, Lfqt;->a:Ljava/lang/Object;

    .line 697
    .line 698
    iget-object p0, p0, Lfqt;->c:Ljava/lang/Object;

    .line 699
    .line 700
    if-eqz v1, :cond_c

    .line 701
    .line 702
    move-object v1, p0

    .line 703
    check-cast v1, Lfsc;

    .line 704
    .line 705
    iget-object v3, v1, Lfsc;->g:Landroid/util/SparseArray;

    .line 706
    .line 707
    check-cast p1, Lku;

    .line 708
    .line 709
    invoke-virtual {p1}, Lku;->b()I

    .line 710
    .line 711
    .line 712
    move-result p1

    .line 713
    invoke-virtual {v3, p1, v2}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 714
    .line 715
    .line 716
    iget p1, v1, Lfsc;->h:I

    .line 717
    .line 718
    check-cast v2, Lfqz;

    .line 719
    .line 720
    invoke-virtual {v2}, Lfqz;->n()Z

    .line 721
    .line 722
    .line 723
    move-result v2

    .line 724
    add-int/2addr p1, v2

    .line 725
    iput p1, v1, Lfsc;->h:I

    .line 726
    .line 727
    invoke-static {v0, v4}, Lfsc;->K(Lfsa;Z)V

    .line 728
    .line 729
    .line 730
    goto :goto_0

    .line 731
    :cond_c
    move-object v1, p0

    .line 732
    check-cast v1, Lfsc;

    .line 733
    .line 734
    iget-object v3, v1, Lfsc;->g:Landroid/util/SparseArray;

    .line 735
    .line 736
    check-cast p1, Lku;

    .line 737
    .line 738
    invoke-virtual {p1}, Lku;->b()I

    .line 739
    .line 740
    .line 741
    move-result p1

    .line 742
    invoke-virtual {v3, p1}, Landroid/util/SparseArray;->remove(I)V

    .line 743
    .line 744
    .line 745
    iget p1, v1, Lfsc;->h:I

    .line 746
    .line 747
    check-cast v2, Lfqz;

    .line 748
    .line 749
    invoke-virtual {v2}, Lfqz;->n()Z

    .line 750
    .line 751
    .line 752
    move-result v2

    .line 753
    sub-int/2addr p1, v2

    .line 754
    iput p1, v1, Lfsc;->h:I

    .line 755
    .line 756
    invoke-static {v0, v5}, Lfsc;->K(Lfsa;Z)V

    .line 757
    .line 758
    .line 759
    :goto_0
    check-cast p0, Lfsc;

    .line 760
    .line 761
    iget-object p0, p0, Lfsc;->w:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 762
    .line 763
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->M()V

    .line 764
    .line 765
    .line 766
    goto :goto_1

    .line 767
    :pswitch_10
    iget-object v0, p0, Lfqt;->a:Ljava/lang/Object;

    .line 768
    .line 769
    check-cast v0, Lfqz;

    .line 770
    .line 771
    invoke-virtual {v0}, Lfqz;->o()Z

    .line 772
    .line 773
    .line 774
    move-result v1

    .line 775
    if-eqz v1, :cond_d

    .line 776
    .line 777
    iget-object v1, p0, Lfqt;->b:Ljava/lang/Object;

    .line 778
    .line 779
    check-cast v1, Lfsa;

    .line 780
    .line 781
    iget-object v1, v1, Lfsa;->t:Landroid/widget/TextView;

    .line 782
    .line 783
    invoke-virtual {v1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 784
    .line 785
    .line 786
    move-result-object v1

    .line 787
    iput-object v1, v0, Lfqz;->f:Ljava/lang/CharSequence;

    .line 788
    .line 789
    :cond_d
    iget-object p0, p0, Lfqt;->c:Ljava/lang/Object;

    .line 790
    .line 791
    check-cast p0, Lfsc;

    .line 792
    .line 793
    iget-object p0, p0, Lfsc;->w:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 794
    .line 795
    invoke-virtual {p0, v0, v4}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->D(Lfqz;Z)V

    .line 796
    .line 797
    .line 798
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 799
    .line 800
    .line 801
    goto :goto_1

    .line 802
    :pswitch_11
    invoke-static {p1}, Lftd;->g(Landroid/view/View;)V

    .line 803
    .line 804
    .line 805
    iget-object p1, p0, Lfqt;->c:Ljava/lang/Object;

    .line 806
    .line 807
    check-cast p1, Lgx;

    .line 808
    .line 809
    invoke-virtual {p1}, Lgx;->getText()Landroid/text/Editable;

    .line 810
    .line 811
    .line 812
    move-result-object p1

    .line 813
    if-eqz p1, :cond_e

    .line 814
    .line 815
    move-object v2, p1

    .line 816
    :cond_e
    iget-object p1, p0, Lfqt;->a:Ljava/lang/Object;

    .line 817
    .line 818
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 819
    .line 820
    .line 821
    move-result v0

    .line 822
    if-eqz v0, :cond_f

    .line 823
    .line 824
    new-array p0, v5, [Ljava/lang/Object;

    .line 825
    .line 826
    check-cast p1, Landroid/content/Context;

    .line 827
    .line 828
    invoke-static {p1, v5, v1, p0}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 829
    .line 830
    .line 831
    goto :goto_1

    .line 832
    :cond_f
    iget-object p0, p0, Lfqt;->b:Ljava/lang/Object;

    .line 833
    .line 834
    check-cast p0, Lfrj;

    .line 835
    .line 836
    iget-object v0, p0, Lfrj;->c:Lfqz;

    .line 837
    .line 838
    iget-object v1, p0, Lfrj;->b:Lfri;

    .line 839
    .line 840
    check-cast p1, Landroid/content/Context;

    .line 841
    .line 842
    invoke-interface {v1, p1, v0, v2}, Lfri;->e(Landroid/content/Context;Lfqz;Ljava/lang/CharSequence;)V

    .line 843
    .line 844
    .line 845
    invoke-virtual {p0}, Lfrj;->d()V

    .line 846
    .line 847
    .line 848
    goto :goto_1

    .line 849
    :pswitch_12
    iget-object p1, p0, Lfqt;->c:Ljava/lang/Object;

    .line 850
    .line 851
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 852
    .line 853
    .line 854
    iget-object p1, p0, Lfqt;->b:Ljava/lang/Object;

    .line 855
    .line 856
    iget-object p0, p0, Lfqt;->a:Ljava/lang/Object;

    .line 857
    .line 858
    check-cast p0, Landroid/view/View;

    .line 859
    .line 860
    invoke-interface {p1, p0, v3, v5}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 861
    .line 862
    .line 863
    goto :goto_1

    .line 864
    :pswitch_13
    iget-object v0, p0, Lfqt;->c:Ljava/lang/Object;

    .line 865
    .line 866
    check-cast v0, Lqgi;

    .line 867
    .line 868
    invoke-static {v0}, Lfqx;->a(Lqgi;)Lrbh;

    .line 869
    .line 870
    .line 871
    move-result-object v0

    .line 872
    iget-object v1, p0, Lfqt;->b:Ljava/lang/Object;

    .line 873
    .line 874
    iget-object p0, p0, Lfqt;->a:Ljava/lang/Object;

    .line 875
    .line 876
    check-cast p0, Lfqx;

    .line 877
    .line 878
    check-cast v1, Lfqz;

    .line 879
    .line 880
    invoke-virtual {p0, p1, v1, v0}, Lfqx;->f(Landroid/view/View;Lfqz;Lrbh;)V

    .line 881
    .line 882
    .line 883
    :cond_10
    :goto_1
    return-void

    .line 884
    nop

    .line 885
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
