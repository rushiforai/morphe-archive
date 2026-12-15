.class public final synthetic Lfdn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;Lqzm;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;I)V
    .locals 0

    .line 1
    iput p5, p0, Lfdn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfdn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfdn;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lfdn;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lfdn;->d:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lfdx;Landroid/widget/EditText;Landroid/widget/TextView;Landroid/app/Dialog;I)V
    .locals 0

    .line 15
    iput p5, p0, Lfdn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfdn;->d:Ljava/lang/Object;

    iput-object p2, p0, Lfdn;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfdn;->c:Ljava/lang/Object;

    iput-object p4, p0, Lfdn;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lgvf;Landroid/view/View;Landroid/view/View;Landroid/view/View;I)V
    .locals 0

    .line 16
    iput p5, p0, Lfdn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfdn;->d:Ljava/lang/Object;

    iput-object p2, p0, Lfdn;->a:Ljava/lang/Object;

    iput-object p3, p0, Lfdn;->b:Ljava/lang/Object;

    iput-object p4, p0, Lfdn;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lhsn;Landroid/content/Context;Ljava/lang/String;Lhpq;I)V
    .locals 0

    .line 17
    iput p5, p0, Lfdn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfdn;->c:Ljava/lang/Object;

    iput-object p2, p0, Lfdn;->a:Ljava/lang/Object;

    iput-object p3, p0, Lfdn;->d:Ljava/lang/Object;

    iput-object p4, p0, Lfdn;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Lhpf;Landroid/content/Context;Lrco;I)V
    .locals 0

    .line 18
    iput p5, p0, Lfdn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfdn;->c:Ljava/lang/Object;

    iput-object p2, p0, Lfdn;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfdn;->a:Ljava/lang/Object;

    iput-object p4, p0, Lfdn;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 19
    iput p5, p0, Lfdn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfdn;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfdn;->c:Ljava/lang/Object;

    iput-object p3, p0, Lfdn;->d:Ljava/lang/Object;

    iput-object p4, p0, Lfdn;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;Lkbf;Landroid/content/Context;Lfqz;I)V
    .locals 0

    .line 20
    iput p5, p0, Lfdn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfdn;->d:Ljava/lang/Object;

    iput-object p2, p0, Lfdn;->c:Ljava/lang/Object;

    iput-object p3, p0, Lfdn;->a:Ljava/lang/Object;

    iput-object p4, p0, Lfdn;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 13

    .line 1
    iget v0, p0, Lfdn;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object v5, p0, Lfdn;->c:Ljava/lang/Object;

    .line 11
    .line 12
    move-object p1, v5

    .line 13
    check-cast p1, Lhsn;

    .line 14
    .line 15
    invoke-virtual {p1, v2}, Lhsn;->M(I)V

    .line 16
    .line 17
    .line 18
    iget-object v6, p0, Lfdn;->a:Ljava/lang/Object;

    .line 19
    .line 20
    move-object v0, v6

    .line 21
    check-cast v0, Landroid/content/Context;

    .line 22
    .line 23
    const-string v1, "com.google.android.inputmethod.latin.WRITING_HELPER"

    .line 24
    .line 25
    invoke-static {v0, v3, v1}, Lkwf;->x(Landroid/content/Context;ZLjava/lang/String;)Llsl;

    .line 26
    .line 27
    .line 28
    move-result-object v7

    .line 29
    const-string v1, "writing_helper_thumb_down"

    .line 30
    .line 31
    iput-object v1, v7, Llsl;->d:Ljava/lang/String;

    .line 32
    .line 33
    iget-object v1, p0, Lfdn;->b:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object p0, p0, Lfdn;->d:Ljava/lang/Object;

    .line 36
    .line 37
    new-instance v2, Lhsh;

    .line 38
    .line 39
    check-cast p0, Ljava/lang/String;

    .line 40
    .line 41
    check-cast v1, Lhpq;

    .line 42
    .line 43
    invoke-direct {v2, p1, p0, v1}, Lhsh;-><init>(Lhsn;Ljava/lang/String;Lhpq;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v7, v2}, Llsl;->b(Lppj;)V

    .line 47
    .line 48
    .line 49
    new-instance v4, Lhrg;

    .line 50
    .line 51
    const/4 v8, 0x3

    .line 52
    const/4 v9, 0x0

    .line 53
    invoke-direct/range {v4 .. v9}, Lhrg;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 54
    .line 55
    .line 56
    iget-object p0, p1, Lhsn;->ac:Lpqu;

    .line 57
    .line 58
    invoke-virtual {p0, v0, v4}, Lpqu;->x(Landroid/content/Context;Ljava/lang/Runnable;)V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :pswitch_0
    iget-object v2, p0, Lfdn;->b:Ljava/lang/Object;

    .line 63
    .line 64
    iget-object v1, p0, Lfdn;->c:Ljava/lang/Object;

    .line 65
    .line 66
    move-object v6, v1

    .line 67
    check-cast v6, Lhqq;

    .line 68
    .line 69
    iget-object v0, v6, Lhqq;->a:Lhqh;

    .line 70
    .line 71
    move-object v3, v2

    .line 72
    check-cast v3, Lhpf;

    .line 73
    .line 74
    invoke-virtual {v0, v3}, Lhqh;->l(Lhpf;)V

    .line 75
    .line 76
    .line 77
    invoke-static {p1}, Lfhf;->bD(Landroid/view/View;)V

    .line 78
    .line 79
    .line 80
    iget-object v3, p0, Lfdn;->d:Ljava/lang/Object;

    .line 81
    .line 82
    new-instance v0, Lfeu;

    .line 83
    .line 84
    const/16 v4, 0x13

    .line 85
    .line 86
    const/4 v5, 0x0

    .line 87
    invoke-direct/range {v0 .. v5}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 88
    .line 89
    .line 90
    iget-object p1, v6, Lhqq;->b:Lhwf;

    .line 91
    .line 92
    iget-object p0, p0, Lfdn;->a:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast p0, Landroid/content/Context;

    .line 95
    .line 96
    invoke-interface {p1, p0, v0}, Lhwf;->N(Landroid/content/Context;Ljava/lang/Runnable;)V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :pswitch_1
    iget-object v0, p0, Lfdn;->c:Ljava/lang/Object;

    .line 101
    .line 102
    move-object v1, v0

    .line 103
    check-cast v1, Lhpg;

    .line 104
    .line 105
    iget-object v0, v1, Lhpg;->c:Lhqh;

    .line 106
    .line 107
    iget-object v2, p0, Lfdn;->b:Ljava/lang/Object;

    .line 108
    .line 109
    move-object v3, v2

    .line 110
    check-cast v3, Lhpf;

    .line 111
    .line 112
    invoke-virtual {v0, v3}, Lhqh;->l(Lhpf;)V

    .line 113
    .line 114
    .line 115
    invoke-static {p1}, Lfhf;->bD(Landroid/view/View;)V

    .line 116
    .line 117
    .line 118
    iget-object v0, p0, Lfdn;->d:Ljava/lang/Object;

    .line 119
    .line 120
    move-object v2, v0

    .line 121
    new-instance v0, Lhpa;

    .line 122
    .line 123
    move-object v4, v2

    .line 124
    check-cast v4, Lrco;

    .line 125
    .line 126
    const/4 v5, 0x3

    .line 127
    move-object v2, p1

    .line 128
    invoke-direct/range {v0 .. v5}, Lhpa;-><init>(Lhpg;Landroid/view/View;Lhpf;Lrco;I)V

    .line 129
    .line 130
    .line 131
    iget-object p1, v1, Lhpg;->b:Lhwf;

    .line 132
    .line 133
    iget-object p0, p0, Lfdn;->a:Ljava/lang/Object;

    .line 134
    .line 135
    check-cast p0, Landroid/content/Context;

    .line 136
    .line 137
    invoke-interface {p1, p0, v0}, Lhwf;->N(Landroid/content/Context;Ljava/lang/Runnable;)V

    .line 138
    .line 139
    .line 140
    return-void

    .line 141
    :pswitch_2
    move-object v2, p1

    .line 142
    iget-object p1, p0, Lfdn;->c:Ljava/lang/Object;

    .line 143
    .line 144
    invoke-interface {p1}, Lkbf;->E()Lpnq;

    .line 145
    .line 146
    .line 147
    invoke-virtual {v2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    const-class v1, Lsgi;

    .line 152
    .line 153
    invoke-static {v0, v1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    check-cast v0, Lsgi;

    .line 158
    .line 159
    invoke-interface {v0}, Lsgi;->bh()Lsgf;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    const-string v1, "super_insert_quick_paste_used"

    .line 164
    .line 165
    invoke-virtual {v0, v1}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 166
    .line 167
    .line 168
    iget-object v0, p0, Lfdn;->a:Ljava/lang/Object;

    .line 169
    .line 170
    new-instance v4, Lfqu;

    .line 171
    .line 172
    const/4 v1, 0x4

    .line 173
    invoke-direct {v4, p1, v0, v1}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 174
    .line 175
    .line 176
    iget-object v1, p0, Lfdn;->b:Ljava/lang/Object;

    .line 177
    .line 178
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 179
    .line 180
    .line 181
    move-result-object v6

    .line 182
    check-cast v1, Lfqz;

    .line 183
    .line 184
    iget-object v8, v1, Lfqz;->e:Lj$/time/Instant;

    .line 185
    .line 186
    invoke-interface {p1}, Lkbf;->E()Lpnq;

    .line 187
    .line 188
    .line 189
    move-result-object v1

    .line 190
    invoke-interface {v1}, Lpnq;->D()Lqhw;

    .line 191
    .line 192
    .line 193
    move-result-object v9

    .line 194
    iget-object p0, p0, Lfdn;->d:Ljava/lang/Object;

    .line 195
    .line 196
    move-object v7, p0

    .line 197
    check-cast v7, Ljava/lang/String;

    .line 198
    .line 199
    move-object v5, v0

    .line 200
    check-cast v5, Landroid/content/Context;

    .line 201
    .line 202
    invoke-static/range {v4 .. v9}, Lftd;->i(Ljava/util/function/Function;Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lj$/time/Instant;Lqhw;)Z

    .line 203
    .line 204
    .line 205
    invoke-interface {p1, v3}, Lkbf;->g(Z)V

    .line 206
    .line 207
    .line 208
    return-void

    .line 209
    :pswitch_3
    iget-object p1, p0, Lfdn;->c:Ljava/lang/Object;

    .line 210
    .line 211
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 212
    .line 213
    invoke-virtual {p1, v2}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 214
    .line 215
    .line 216
    iget-object v0, p0, Lfdn;->d:Ljava/lang/Object;

    .line 217
    .line 218
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 219
    .line 220
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setClickable(Z)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setFocusable(Z)V

    .line 224
    .line 225
    .line 226
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setClickable(Z)V

    .line 227
    .line 228
    .line 229
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setFocusable(Z)V

    .line 230
    .line 231
    .line 232
    iget-object p1, p0, Lfdn;->a:Ljava/lang/Object;

    .line 233
    .line 234
    check-cast p1, Landroid/view/View;

    .line 235
    .line 236
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 237
    .line 238
    .line 239
    move-result-object p1

    .line 240
    invoke-static {p1}, Lfid;->a(Landroid/content/Context;)V

    .line 241
    .line 242
    .line 243
    iget-object p0, p0, Lfdn;->b:Ljava/lang/Object;

    .line 244
    .line 245
    sget-object p1, Lfkv;->S:Lfkv;

    .line 246
    .line 247
    new-array v0, v3, [Ljava/lang/Object;

    .line 248
    .line 249
    check-cast p0, Lfnc;

    .line 250
    .line 251
    iget-object p0, p0, Lfnc;->c:Lqhw;

    .line 252
    .line 253
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 254
    .line 255
    .line 256
    return-void

    .line 257
    :pswitch_4
    iget-object p1, p0, Lfdn;->c:Ljava/lang/Object;

    .line 258
    .line 259
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 260
    .line 261
    invoke-virtual {p1, v2}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setClickable(Z)V

    .line 265
    .line 266
    .line 267
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setFocusable(Z)V

    .line 268
    .line 269
    .line 270
    iget-object p1, p0, Lfdn;->d:Ljava/lang/Object;

    .line 271
    .line 272
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 273
    .line 274
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setClickable(Z)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setFocusable(Z)V

    .line 278
    .line 279
    .line 280
    iget-object p1, p0, Lfdn;->a:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast p1, Landroid/view/View;

    .line 283
    .line 284
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 285
    .line 286
    .line 287
    move-result-object p1

    .line 288
    const v0, 0x7f14006f

    .line 289
    .line 290
    .line 291
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 292
    .line 293
    .line 294
    move-result-object p1

    .line 295
    invoke-static {p1, v3}, Lrxi;->a(Ljava/lang/CharSequence;Z)Loyq;

    .line 296
    .line 297
    .line 298
    move-result-object p1

    .line 299
    invoke-virtual {p1}, Loyq;->a()Loyz;

    .line 300
    .line 301
    .line 302
    move-result-object p1

    .line 303
    invoke-static {p1}, Loyi;->a(Loyz;)V

    .line 304
    .line 305
    .line 306
    iget-object p0, p0, Lfdn;->b:Ljava/lang/Object;

    .line 307
    .line 308
    sget-object p1, Lfkv;->R:Lfkv;

    .line 309
    .line 310
    new-array v0, v3, [Ljava/lang/Object;

    .line 311
    .line 312
    check-cast p0, Lfnc;

    .line 313
    .line 314
    iget-object p0, p0, Lfnc;->c:Lqhw;

    .line 315
    .line 316
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 317
    .line 318
    .line 319
    return-void

    .line 320
    :pswitch_5
    iget-object p1, p0, Lfdn;->a:Ljava/lang/Object;

    .line 321
    .line 322
    if-eqz p1, :cond_0

    .line 323
    .line 324
    check-cast p1, Landroid/view/View;

    .line 325
    .line 326
    invoke-virtual {p1, v1}, Landroid/view/View;->setVisibility(I)V

    .line 327
    .line 328
    .line 329
    :cond_0
    iget-object p1, p0, Lfdn;->b:Ljava/lang/Object;

    .line 330
    .line 331
    if-eqz p1, :cond_1

    .line 332
    .line 333
    check-cast p1, Landroid/view/View;

    .line 334
    .line 335
    invoke-virtual {p1, v3}, Landroid/view/View;->setVisibility(I)V

    .line 336
    .line 337
    .line 338
    :cond_1
    iget-object p1, p0, Lfdn;->c:Ljava/lang/Object;

    .line 339
    .line 340
    iget-object p0, p0, Lfdn;->d:Ljava/lang/Object;

    .line 341
    .line 342
    check-cast p0, Lgvf;

    .line 343
    .line 344
    check-cast p1, Landroid/view/View;

    .line 345
    .line 346
    invoke-virtual {p0, p1}, Lgvf;->f(Landroid/view/View;)V

    .line 347
    .line 348
    .line 349
    return-void

    .line 350
    :pswitch_6
    iget-object p1, p0, Lfdn;->a:Ljava/lang/Object;

    .line 351
    .line 352
    if-eqz p1, :cond_2

    .line 353
    .line 354
    check-cast p1, Landroid/view/View;

    .line 355
    .line 356
    invoke-virtual {p1, v1}, Landroid/view/View;->setVisibility(I)V

    .line 357
    .line 358
    .line 359
    :cond_2
    iget-object p1, p0, Lfdn;->b:Ljava/lang/Object;

    .line 360
    .line 361
    if-eqz p1, :cond_3

    .line 362
    .line 363
    check-cast p1, Landroid/view/View;

    .line 364
    .line 365
    invoke-virtual {p1, v3}, Landroid/view/View;->setVisibility(I)V

    .line 366
    .line 367
    .line 368
    :cond_3
    iget-object p1, p0, Lfdn;->c:Ljava/lang/Object;

    .line 369
    .line 370
    iget-object p0, p0, Lfdn;->d:Ljava/lang/Object;

    .line 371
    .line 372
    check-cast p0, Lgvf;

    .line 373
    .line 374
    check-cast p1, Landroid/view/View;

    .line 375
    .line 376
    invoke-virtual {p0, p1}, Lgvf;->f(Landroid/view/View;)V

    .line 377
    .line 378
    .line 379
    return-void

    .line 380
    :pswitch_7
    iget-object p1, p0, Lfdn;->b:Ljava/lang/Object;

    .line 381
    .line 382
    check-cast p1, [Z

    .line 383
    .line 384
    aget-boolean p1, p1, v3

    .line 385
    .line 386
    iget-object v0, p0, Lfdn;->a:Ljava/lang/Object;

    .line 387
    .line 388
    if-nez p1, :cond_8

    .line 389
    .line 390
    iget-object p1, p0, Lfdn;->c:Ljava/lang/Object;

    .line 391
    .line 392
    check-cast p1, [Z

    .line 393
    .line 394
    aget-boolean p1, p1, v3

    .line 395
    .line 396
    if-eqz p1, :cond_8

    .line 397
    .line 398
    iget-object p0, p0, Lfdn;->d:Ljava/lang/Object;

    .line 399
    .line 400
    check-cast p0, [Z

    .line 401
    .line 402
    aget-boolean p0, p0, v3

    .line 403
    .line 404
    if-eqz p0, :cond_8

    .line 405
    .line 406
    :try_start_0
    move-object p0, v0

    .line 407
    check-cast p0, Landroid/media/MediaPlayer;

    .line 408
    .line 409
    invoke-virtual {p0}, Landroid/media/MediaPlayer;->isPlaying()Z

    .line 410
    .line 411
    .line 412
    move-result p0

    .line 413
    if-eqz p0, :cond_4

    .line 414
    .line 415
    check-cast v0, Landroid/media/MediaPlayer;

    .line 416
    .line 417
    invoke-virtual {v0}, Landroid/media/MediaPlayer;->pause()V

    .line 418
    .line 419
    .line 420
    return-void

    .line 421
    :cond_4
    check-cast v0, Landroid/media/MediaPlayer;

    .line 422
    .line 423
    invoke-virtual {v0}, Landroid/media/MediaPlayer;->start()V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 424
    .line 425
    .line 426
    return-void

    .line 427
    :catch_0
    move-exception v0

    .line 428
    move-object p0, v0

    .line 429
    move-object v6, p0

    .line 430
    sget-object p0, Lffh;->a:Lxhg;

    .line 431
    .line 432
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 433
    .line 434
    .line 435
    move-result-object v0

    .line 436
    const/16 v4, 0x124

    .line 437
    .line 438
    const-string v5, "SignboardDownloadDialog.java"

    .line 439
    .line 440
    const-string v1, "MediaPlayer in invalid state"

    .line 441
    .line 442
    const-string v2, "com/google/android/apps/inputmethod/latin/signboard/SignboardDownloadDialog"

    .line 443
    .line 444
    const-string v3, "maybeShow"

    .line 445
    .line 446
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 447
    .line 448
    .line 449
    return-void

    .line 450
    :pswitch_8
    iget-object p1, p0, Lfdn;->b:Ljava/lang/Object;

    .line 451
    .line 452
    check-cast p1, Landroid/widget/EditText;

    .line 453
    .line 454
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 455
    .line 456
    .line 457
    move-result-object v0

    .line 458
    iget-object v1, p0, Lfdn;->c:Ljava/lang/Object;

    .line 459
    .line 460
    check-cast v1, Landroid/widget/TextView;

    .line 461
    .line 462
    invoke-virtual {v1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 463
    .line 464
    .line 465
    move-result-object v1

    .line 466
    invoke-static {v0, v1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 467
    .line 468
    .line 469
    move-result v0

    .line 470
    iget-object v1, p0, Lfdn;->a:Ljava/lang/Object;

    .line 471
    .line 472
    const-string v4, ""

    .line 473
    .line 474
    if-eqz v0, :cond_7

    .line 475
    .line 476
    iget-object p0, p0, Lfdn;->d:Ljava/lang/Object;

    .line 477
    .line 478
    check-cast p0, Lfdx;

    .line 479
    .line 480
    iget-object p0, p0, Lfdx;->a:Lfdz;

    .line 481
    .line 482
    iget-object p1, p0, Lfdz;->e:Landroidx/preference/Preference;

    .line 483
    .line 484
    invoke-virtual {p1, v3}, Landroidx/preference/Preference;->L(Z)V

    .line 485
    .line 486
    .line 487
    iput-boolean v2, p0, Lfdz;->f:Z

    .line 488
    .line 489
    iget-object p1, p0, Lfdz;->c:Landroid/content/Context;

    .line 490
    .line 491
    const v0, 0x7f140b63

    .line 492
    .line 493
    .line 494
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 495
    .line 496
    .line 497
    move-result-object p1

    .line 498
    iput-object p1, p0, Lfdz;->g:Ljava/lang/String;

    .line 499
    .line 500
    invoke-virtual {p0}, Lfdz;->d()V

    .line 501
    .line 502
    .line 503
    iget-object p1, p0, Lfdz;->i:Lsgs;

    .line 504
    .line 505
    if-nez p1, :cond_5

    .line 506
    .line 507
    new-instance p1, Lkps;

    .line 508
    .line 509
    iget-object v0, p0, Lfdz;->c:Landroid/content/Context;

    .line 510
    .line 511
    invoke-direct {p1, v0}, Lkps;-><init>(Landroid/content/Context;)V

    .line 512
    .line 513
    .line 514
    iput-object p1, p0, Lfdz;->i:Lsgs;

    .line 515
    .line 516
    :cond_5
    iget-object p1, p0, Lfdz;->i:Lsgs;

    .line 517
    .line 518
    invoke-interface {p1}, Lsgs;->a()Lycb;

    .line 519
    .line 520
    .line 521
    move-result-object p1

    .line 522
    iget-object v0, p0, Lfdz;->c:Landroid/content/Context;

    .line 523
    .line 524
    invoke-static {v0}, Lttq;->c(Landroid/content/Context;)Z

    .line 525
    .line 526
    .line 527
    move-result v0

    .line 528
    if-eqz v0, :cond_6

    .line 529
    .line 530
    iget-object v0, p0, Lfdz;->c:Landroid/content/Context;

    .line 531
    .line 532
    invoke-static {v0}, Lttq;->k(Landroid/content/Context;)Lya;

    .line 533
    .line 534
    .line 535
    move-result-object v0

    .line 536
    invoke-virtual {v0}, Lya;->w()Lya;

    .line 537
    .line 538
    .line 539
    move-result-object v0

    .line 540
    sget-object v5, Ltsv;->a:Ltsv;

    .line 541
    .line 542
    const-class v5, Llcs;

    .line 543
    .line 544
    new-instance v10, Landroid/os/Bundle;

    .line 545
    .line 546
    invoke-virtual {v5}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 547
    .line 548
    .line 549
    move-result-object v5

    .line 550
    invoke-direct {v10, v5}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 551
    .line 552
    .line 553
    sget-object v5, Ltsv;->b:Llcs;

    .line 554
    .line 555
    const-string v6, "java.lang.Boolean"

    .line 556
    .line 557
    invoke-static {v6}, Llct;->a(Ljava/lang/String;)Llct;

    .line 558
    .line 559
    .line 560
    move-result-object v6

    .line 561
    new-instance v11, Llce;

    .line 562
    .line 563
    invoke-direct {v11, v5, v6}, Llce;-><init>(Llcs;Llct;)V

    .line 564
    .line 565
    .line 566
    iget-object v0, v0, Lya;->a:Ljava/lang/Object;

    .line 567
    .line 568
    iget-object v12, v11, Llce;->c:Lyco;

    .line 569
    .line 570
    check-cast v0, Llbv;

    .line 571
    .line 572
    invoke-virtual {v0}, Llbv;->a()Llcd;

    .line 573
    .line 574
    .line 575
    move-result-object v6

    .line 576
    const-wide v7, 0x22a4074086092da0L    # 8.21214771559004E-142

    .line 577
    .line 578
    .line 579
    .line 580
    .line 581
    const/4 v9, 0x0

    .line 582
    invoke-virtual/range {v6 .. v12}, Llcd;->p(JILandroid/os/Bundle;Llce;Ljava/lang/Object;)V

    .line 583
    .line 584
    .line 585
    sget-object v0, Lttt;->a:Lttt;

    .line 586
    .line 587
    invoke-static {v12, v0, v4}, Ltts;->e(Lycb;Lttt;Ljava/lang/String;)V

    .line 588
    .line 589
    .line 590
    new-instance v0, Lfli;

    .line 591
    .line 592
    invoke-direct {v0, p0, v2}, Lfli;-><init>(Lfdz;I)V

    .line 593
    .line 594
    .line 595
    sget-object v2, Lnqi;->b:Lnqi;

    .line 596
    .line 597
    invoke-static {v12, v0, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 598
    .line 599
    .line 600
    :cond_6
    new-instance v0, Lfdy;

    .line 601
    .line 602
    invoke-direct {v0, p0, v3}, Lfdy;-><init>(Lfdz;I)V

    .line 603
    .line 604
    .line 605
    sget-object v2, Lnqi;->b:Lnqi;

    .line 606
    .line 607
    invoke-static {p1, v0, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 608
    .line 609
    .line 610
    invoke-static {}, Lfdz;->a()I

    .line 611
    .line 612
    .line 613
    move-result p1

    .line 614
    iput p1, p0, Lfdz;->d:I

    .line 615
    .line 616
    check-cast v1, Landroid/app/Dialog;

    .line 617
    .line 618
    invoke-virtual {v1}, Landroid/app/Dialog;->dismiss()V

    .line 619
    .line 620
    .line 621
    goto :goto_0

    .line 622
    :cond_7
    invoke-virtual {p1, v4}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 623
    .line 624
    .line 625
    check-cast v1, Landroid/app/Dialog;

    .line 626
    .line 627
    invoke-virtual {v1}, Landroid/app/Dialog;->getContext()Landroid/content/Context;

    .line 628
    .line 629
    .line 630
    move-result-object p0

    .line 631
    const p1, 0x7f140514

    .line 632
    .line 633
    .line 634
    new-array v0, v3, [Ljava/lang/Object;

    .line 635
    .line 636
    invoke-static {p0, v3, p1, v0}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 637
    .line 638
    .line 639
    goto :goto_0

    .line 640
    :pswitch_9
    iget-object p1, p0, Lfdn;->d:Ljava/lang/Object;

    .line 641
    .line 642
    iget-object v0, p0, Lfdn;->c:Ljava/lang/Object;

    .line 643
    .line 644
    iget-object v1, p0, Lfdn;->b:Ljava/lang/Object;

    .line 645
    .line 646
    check-cast v1, Lqzm;

    .line 647
    .line 648
    check-cast v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;

    .line 649
    .line 650
    check-cast p1, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;

    .line 651
    .line 652
    invoke-static {v2, v1, v0, p1}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aF(ZLqzm;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;)V

    .line 653
    .line 654
    .line 655
    new-instance p1, Lcom/google/android/apps/inputmethod/latin/preference/JetsonVoiceSettingsFragment;

    .line 656
    .line 657
    invoke-direct {p1}, Lcom/google/android/apps/inputmethod/latin/preference/JetsonVoiceSettingsFragment;-><init>()V

    .line 658
    .line 659
    .line 660
    iget-object p0, p0, Lfdn;->a:Ljava/lang/Object;

    .line 661
    .line 662
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;

    .line 663
    .line 664
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aZ()Lney;

    .line 665
    .line 666
    .line 667
    move-result-object p0

    .line 668
    invoke-interface {p0, p1}, Lney;->I(Lac;)V

    .line 669
    .line 670
    .line 671
    goto :goto_0

    .line 672
    :pswitch_a
    iget-object p1, p0, Lfdn;->d:Ljava/lang/Object;

    .line 673
    .line 674
    iget-object v0, p0, Lfdn;->c:Ljava/lang/Object;

    .line 675
    .line 676
    iget-object v1, p0, Lfdn;->b:Ljava/lang/Object;

    .line 677
    .line 678
    check-cast v1, Lqzm;

    .line 679
    .line 680
    check-cast v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;

    .line 681
    .line 682
    check-cast p1, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;

    .line 683
    .line 684
    invoke-static {v3, v1, v0, p1}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aF(ZLqzm;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;)V

    .line 685
    .line 686
    .line 687
    new-instance p1, Lcom/google/android/apps/inputmethod/latin/preference/TraditionalVoiceSettingsFragment;

    .line 688
    .line 689
    invoke-direct {p1}, Lcom/google/android/apps/inputmethod/latin/preference/TraditionalVoiceSettingsFragment;-><init>()V

    .line 690
    .line 691
    .line 692
    iget-object p0, p0, Lfdn;->a:Ljava/lang/Object;

    .line 693
    .line 694
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;

    .line 695
    .line 696
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aZ()Lney;

    .line 697
    .line 698
    .line 699
    move-result-object p0

    .line 700
    invoke-interface {p0, p1}, Lney;->I(Lac;)V

    .line 701
    .line 702
    .line 703
    :cond_8
    :goto_0
    return-void

    .line 704
    nop

    .line 705
    :pswitch_data_0
    .packed-switch 0x0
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
