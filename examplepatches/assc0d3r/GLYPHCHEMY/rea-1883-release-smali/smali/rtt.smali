.class public final Lrtt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrux;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lrtt;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method private static b(Lrwr;)Z
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    iget p0, p0, Lrwr;->e:I

    .line 4
    .line 5
    invoke-static {p0}, Landroid/graphics/Color;->alpha(I)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x1

    .line 14
    :goto_0
    return p0
.end method

.method private static c(Landroid/util/SparseArray;)I
    .locals 7

    .line 1
    sget-object v0, Lrws;->C:Lrws;

    .line 2
    .line 3
    invoke-static {p0, v0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, 0x0

    .line 8
    if-eqz p0, :cond_3

    .line 9
    .line 10
    iget-object v1, p0, Lrwr;->f:Ljava/lang/String;

    .line 11
    .line 12
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-nez v2, :cond_3

    .line 17
    .line 18
    const/16 v2, 0x7c

    .line 19
    .line 20
    invoke-static {v2}, Lwsg;->b(C)Lwsg;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    iget-object p0, p0, Lrwr;->f:Ljava/lang/String;

    .line 25
    .line 26
    invoke-virtual {v2, p0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-eqz v2, :cond_3

    .line 39
    .line 40
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    check-cast v2, Ljava/lang/String;

    .line 45
    .line 46
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 47
    .line 48
    invoke-virtual {v2, v3}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    const v4, -0x4642c5d0

    .line 57
    .line 58
    .line 59
    if-eq v3, v4, :cond_1

    .line 60
    .line 61
    const v4, -0x3df94319

    .line 62
    .line 63
    .line 64
    if-eq v3, v4, :cond_0

    .line 65
    .line 66
    const v4, 0x2e3a85

    .line 67
    .line 68
    .line 69
    if-ne v3, v4, :cond_2

    .line 70
    .line 71
    const-string v3, "bold"

    .line 72
    .line 73
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move-result v2

    .line 77
    if-eqz v2, :cond_2

    .line 78
    .line 79
    or-int/lit8 v0, v0, 0x1

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_0
    const-string v3, "normal"

    .line 83
    .line 84
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result v2

    .line 88
    if-eqz v2, :cond_2

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_1
    const-string v3, "italic"

    .line 92
    .line 93
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    move-result v2

    .line 97
    if-eqz v2, :cond_2

    .line 98
    .line 99
    or-int/lit8 v0, v0, 0x2

    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_2
    sget-object v2, Lrun;->a:Lxhg;

    .line 103
    .line 104
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    check-cast v2, Lxhd;

    .line 109
    .line 110
    const/16 v3, 0xb6

    .line 111
    .line 112
    const-string v4, "PropertyUtil.java"

    .line 113
    .line 114
    const-string v5, "com/google/android/libraries/inputmethod/theme/inflater/property/PropertyUtil"

    .line 115
    .line 116
    const-string v6, "getTextStyle"

    .line 117
    .line 118
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object v2

    .line 122
    check-cast v2, Lxhd;

    .line 123
    .line 124
    const-string v3, "Unknown text style: %s"

    .line 125
    .line 126
    invoke-interface {v2, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    :goto_1
    goto :goto_0

    .line 130
    :cond_3
    return v0
.end method


# virtual methods
.method public final synthetic a(Landroid/util/SparseArray;)Lruw;
    .locals 9

    .line 1
    iget p0, p0, Lrtt;->$cid:I

    .line 2
    .line 3
    const-string v0, "PropertyUtil.java"

    .line 4
    .line 5
    const-string v1, "com/google/android/libraries/inputmethod/theme/inflater/property/PropertyUtil"

    .line 6
    .line 7
    const/4 v2, 0x4

    .line 8
    const/16 v3, 0x8

    .line 9
    .line 10
    const/4 v4, 0x2

    .line 11
    const/4 v5, 0x3

    .line 12
    const/4 v6, 0x1

    .line 13
    const/4 v7, 0x0

    .line 14
    const/4 v8, 0x0

    .line 15
    packed-switch p0, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    sget-object p0, Lrws;->Q:Lrws;

    .line 19
    .line 20
    invoke-static {p1, p0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    if-nez p0, :cond_b

    .line 25
    .line 26
    return-object v8

    .line 27
    :pswitch_0
    sget-object p0, Lrws;->B:Lrws;

    .line 28
    .line 29
    invoke-static {p1, p0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    if-eqz p0, :cond_1

    .line 34
    .line 35
    iget-object p0, p0, Lrwr;->f:Ljava/lang/String;

    .line 36
    .line 37
    invoke-static {p0, v7}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    new-instance v8, Lrum;

    .line 42
    .line 43
    if-nez p0, :cond_0

    .line 44
    .line 45
    sget-object p0, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;

    .line 46
    .line 47
    :cond_0
    invoke-static {p1}, Lrtt;->c(Landroid/util/SparseArray;)I

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    invoke-direct {v8, p0, p1}, Lrum;-><init>(Landroid/graphics/Typeface;I)V

    .line 52
    .line 53
    .line 54
    return-object v8

    .line 55
    :cond_1
    sget-object p0, Lrws;->D:Lrws;

    .line 56
    .line 57
    invoke-static {p1, p0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    if-eqz p0, :cond_11

    .line 62
    .line 63
    iget-object p0, p0, Lrwr;->f:Ljava/lang/String;

    .line 64
    .line 65
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 66
    .line 67
    .line 68
    move-result v2

    .line 69
    if-eqz v2, :cond_2

    .line 70
    .line 71
    sget-object p0, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;

    .line 72
    .line 73
    goto :goto_2

    .line 74
    :cond_2
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 75
    .line 76
    invoke-virtual {p0, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 81
    .line 82
    .line 83
    move-result v3

    .line 84
    sparse-switch v3, :sswitch_data_0

    .line 85
    .line 86
    .line 87
    goto :goto_0

    .line 88
    :sswitch_0
    const-string v3, "serif"

    .line 89
    .line 90
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    if-eqz v2, :cond_3

    .line 95
    .line 96
    sget-object p0, Landroid/graphics/Typeface;->SERIF:Landroid/graphics/Typeface;

    .line 97
    .line 98
    goto :goto_2

    .line 99
    :sswitch_1
    const-string v3, "sans"

    .line 100
    .line 101
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    move-result v2

    .line 105
    if-eqz v2, :cond_3

    .line 106
    .line 107
    sget-object p0, Landroid/graphics/Typeface;->SANS_SERIF:Landroid/graphics/Typeface;

    .line 108
    .line 109
    goto :goto_2

    .line 110
    :sswitch_2
    const-string v3, "normal"

    .line 111
    .line 112
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v2

    .line 116
    if-eqz v2, :cond_3

    .line 117
    .line 118
    goto :goto_1

    .line 119
    :sswitch_3
    const-string v3, "monospace"

    .line 120
    .line 121
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    move-result v2

    .line 125
    if-eqz v2, :cond_3

    .line 126
    .line 127
    sget-object p0, Landroid/graphics/Typeface;->MONOSPACE:Landroid/graphics/Typeface;

    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_3
    :goto_0
    sget-object v2, Lrun;->a:Lxhg;

    .line 131
    .line 132
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    check-cast v2, Lxhd;

    .line 137
    .line 138
    const-string v3, "getTypeface"

    .line 139
    .line 140
    const/16 v4, 0xc8

    .line 141
    .line 142
    invoke-interface {v2, v1, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    check-cast v0, Lxhd;

    .line 147
    .line 148
    const-string v1, "Unknown typeface: %s"

    .line 149
    .line 150
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 151
    .line 152
    .line 153
    :goto_1
    sget-object p0, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;

    .line 154
    .line 155
    :goto_2
    new-instance v8, Lrum;

    .line 156
    .line 157
    invoke-static {p1}, Lrtt;->c(Landroid/util/SparseArray;)I

    .line 158
    .line 159
    .line 160
    move-result p1

    .line 161
    invoke-direct {v8, p0, p1}, Lrum;-><init>(Landroid/graphics/Typeface;I)V

    .line 162
    .line 163
    .line 164
    return-object v8

    .line 165
    :pswitch_1
    const/16 p0, 0x42

    .line 166
    .line 167
    invoke-virtual {p1, p0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    check-cast p0, Lruk;

    .line 172
    .line 173
    if-eqz p0, :cond_11

    .line 174
    .line 175
    invoke-virtual {p0}, Lruk;->d()Lrwr;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    if-eqz p1, :cond_6

    .line 180
    .line 181
    const v0, 0x101009c

    .line 182
    .line 183
    .line 184
    invoke-virtual {p0, v0}, Lruk;->e(I)Lrwr;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    if-nez v0, :cond_6

    .line 189
    .line 190
    new-instance v0, Lwys;

    .line 191
    .line 192
    invoke-direct {v0, v2}, Lwym;-><init>(I)V

    .line 193
    .line 194
    .line 195
    const v1, 0x10100a7

    .line 196
    .line 197
    .line 198
    invoke-virtual {p0, v1}, Lruk;->e(I)Lrwr;

    .line 199
    .line 200
    .line 201
    move-result-object v1

    .line 202
    if-nez v1, :cond_4

    .line 203
    .line 204
    new-instance v1, Lrig;

    .line 205
    .line 206
    sget-object v2, Lruk;->a:[I

    .line 207
    .line 208
    invoke-direct {v1, p1, v2}, Lrig;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 212
    .line 213
    .line 214
    :cond_4
    const v1, 0x1010367

    .line 215
    .line 216
    .line 217
    invoke-virtual {p0, v1}, Lruk;->e(I)Lrwr;

    .line 218
    .line 219
    .line 220
    move-result-object v1

    .line 221
    if-nez v1, :cond_5

    .line 222
    .line 223
    new-instance v1, Lrig;

    .line 224
    .line 225
    sget-object v2, Lruk;->e:[I

    .line 226
    .line 227
    invoke-direct {v1, p1, v2}, Lrig;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 231
    .line 232
    .line 233
    :cond_5
    new-instance p1, Lrig;

    .line 234
    .line 235
    sget-object v1, Lrvl;->a:Lomh;

    .line 236
    .line 237
    sget-object v1, Lrwr;->c:Lrwr;

    .line 238
    .line 239
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 240
    .line 241
    .line 242
    move-result-object v1

    .line 243
    invoke-virtual {v1}, Laawz;->O()V

    .line 244
    .line 245
    .line 246
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 247
    .line 248
    check-cast v2, Lrwr;

    .line 249
    .line 250
    iget v3, v2, Lrwr;->d:I

    .line 251
    .line 252
    or-int/2addr v3, v6

    .line 253
    iput v3, v2, Lrwr;->d:I

    .line 254
    .line 255
    iput v7, v2, Lrwr;->e:I

    .line 256
    .line 257
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 258
    .line 259
    .line 260
    move-result-object v1

    .line 261
    check-cast v1, Lrwr;

    .line 262
    .line 263
    sget-object v2, Lruk;->f:[I

    .line 264
    .line 265
    invoke-direct {p1, v1, v2}, Lrig;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 266
    .line 267
    .line 268
    invoke-virtual {v0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 269
    .line 270
    .line 271
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 272
    .line 273
    .line 274
    move-result-object p1

    .line 275
    invoke-static {p0, p1}, Lruk;->b(Lruk;Ljava/util/List;)Lruk;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    :cond_6
    iget-object p1, p0, Lruk;->h:Ljava/util/List;

    .line 280
    .line 281
    invoke-virtual {p0}, Lruk;->d()Lrwr;

    .line 282
    .line 283
    .line 284
    move-result-object v0

    .line 285
    sget-object v1, Lruk;->a:[I

    .line 286
    .line 287
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 288
    .line 289
    .line 290
    move-result-object p1

    .line 291
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 292
    .line 293
    .line 294
    move-result v2

    .line 295
    if-eqz v2, :cond_8

    .line 296
    .line 297
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v2

    .line 301
    check-cast v2, Lrig;

    .line 302
    .line 303
    iget-object v3, v2, Lrig;->b:Ljava/lang/Object;

    .line 304
    .line 305
    check-cast v3, [I

    .line 306
    .line 307
    invoke-static {v3, v1}, Landroid/util/StateSet;->stateSetMatches([I[I)Z

    .line 308
    .line 309
    .line 310
    move-result v3

    .line 311
    if-eqz v3, :cond_7

    .line 312
    .line 313
    iget-object v8, v2, Lrig;->c:Ljava/lang/Object;

    .line 314
    .line 315
    goto :goto_4

    .line 316
    :cond_7
    goto :goto_3

    .line 317
    :cond_8
    :goto_4
    invoke-static {v0}, Lrtt;->b(Lrwr;)Z

    .line 318
    .line 319
    .line 320
    move-result p1

    .line 321
    if-eqz p1, :cond_9

    .line 322
    .line 323
    check-cast v8, Lrwr;

    .line 324
    .line 325
    invoke-static {v8}, Lrtt;->b(Lrwr;)Z

    .line 326
    .line 327
    .line 328
    move-result p1

    .line 329
    if-nez p1, :cond_9

    .line 330
    .line 331
    new-array p1, v7, [Ljava/lang/Object;

    .line 332
    .line 333
    const-string v0, "RIPPLE_COLOR should have non-transparent default color"

    .line 334
    .line 335
    invoke-static {v0, p1}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 336
    .line 337
    .line 338
    :cond_9
    new-instance v8, Lruj;

    .line 339
    .line 340
    sget-object p1, Lruk;->g:Landroid/content/res/ColorStateList;

    .line 341
    .line 342
    invoke-static {p0, p1}, Lruk;->a(Lruk;Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 343
    .line 344
    .line 345
    move-result-object p0

    .line 346
    invoke-direct {v8, p0}, Lruj;-><init>(Landroid/content/res/ColorStateList;)V

    .line 347
    .line 348
    .line 349
    return-object v8

    .line 350
    :pswitch_2
    sget-object p0, Lrws;->ao:Lrws;

    .line 351
    .line 352
    invoke-static {p1, p0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 353
    .line 354
    .line 355
    move-result-object p0

    .line 356
    if-eqz p0, :cond_11

    .line 357
    .line 358
    iget-object p0, p0, Lrwr;->f:Ljava/lang/String;

    .line 359
    .line 360
    const-string p1, "oval"

    .line 361
    .line 362
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 363
    .line 364
    .line 365
    move-result p0

    .line 366
    if-eqz p0, :cond_11

    .line 367
    .line 368
    new-instance v8, Lrug;

    .line 369
    .line 370
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V

    .line 371
    .line 372
    .line 373
    return-object v8

    .line 374
    :pswitch_3
    const/16 p0, 0x38

    .line 375
    .line 376
    invoke-virtual {p1, p0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    move-result-object p0

    .line 380
    check-cast p0, Lruk;

    .line 381
    .line 382
    if-eqz p0, :cond_11

    .line 383
    .line 384
    new-instance v8, Lrtx;

    .line 385
    .line 386
    sget-object p1, Lruk;->g:Landroid/content/res/ColorStateList;

    .line 387
    .line 388
    invoke-static {p0, p1}, Lruk;->a(Lruk;Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    invoke-direct {v8, p0, v5}, Lrtx;-><init>(Ljava/lang/Object;I)V

    .line 393
    .line 394
    .line 395
    return-object v8

    .line 396
    :pswitch_4
    const/16 p0, 0xa

    .line 397
    .line 398
    invoke-static {p1, v3, p0}, Lruk;->c(Landroid/util/SparseArray;II)Lruk;

    .line 399
    .line 400
    .line 401
    move-result-object p0

    .line 402
    if-eqz p0, :cond_11

    .line 403
    .line 404
    new-instance v8, Lrtx;

    .line 405
    .line 406
    sget-object p1, Lruk;->g:Landroid/content/res/ColorStateList;

    .line 407
    .line 408
    invoke-static {p0, p1}, Lruk;->a(Lruk;Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 409
    .line 410
    .line 411
    move-result-object p0

    .line 412
    invoke-direct {v8, p0, v4}, Lrtx;-><init>(Ljava/lang/Object;I)V

    .line 413
    .line 414
    .line 415
    return-object v8

    .line 416
    :pswitch_5
    const/16 p0, 0x9

    .line 417
    .line 418
    invoke-static {p1, v4, p0}, Lruk;->c(Landroid/util/SparseArray;II)Lruk;

    .line 419
    .line 420
    .line 421
    move-result-object p0

    .line 422
    if-eqz p0, :cond_11

    .line 423
    .line 424
    new-instance v8, Lrub;

    .line 425
    .line 426
    sget-object p1, Lruk;->g:Landroid/content/res/ColorStateList;

    .line 427
    .line 428
    invoke-static {p0, p1}, Lruk;->a(Lruk;Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 429
    .line 430
    .line 431
    move-result-object p0

    .line 432
    invoke-direct {v8, p0}, Lrub;-><init>(Landroid/content/res/ColorStateList;)V

    .line 433
    .line 434
    .line 435
    return-object v8

    .line 436
    :pswitch_6
    const/16 p0, 0x39

    .line 437
    .line 438
    invoke-virtual {p1, p0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 439
    .line 440
    .line 441
    move-result-object p0

    .line 442
    check-cast p0, Lruk;

    .line 443
    .line 444
    invoke-static {p0}, Lrun;->b(Lruk;)Lruk;

    .line 445
    .line 446
    .line 447
    move-result-object p0

    .line 448
    if-eqz p0, :cond_11

    .line 449
    .line 450
    new-instance v8, Lrtx;

    .line 451
    .line 452
    sget-object p1, Lruk;->g:Landroid/content/res/ColorStateList;

    .line 453
    .line 454
    invoke-static {p0, p1}, Lruk;->a(Lruk;Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 455
    .line 456
    .line 457
    move-result-object p0

    .line 458
    invoke-direct {v8, p0, v7}, Lrtx;-><init>(Ljava/lang/Object;I)V

    .line 459
    .line 460
    .line 461
    return-object v8

    .line 462
    :pswitch_7
    invoke-static {p1, v6, v5}, Lruk;->c(Landroid/util/SparseArray;II)Lruk;

    .line 463
    .line 464
    .line 465
    move-result-object p0

    .line 466
    invoke-static {p0}, Lrun;->b(Lruk;)Lruk;

    .line 467
    .line 468
    .line 469
    move-result-object p0

    .line 470
    if-eqz p0, :cond_11

    .line 471
    .line 472
    invoke-virtual {p0}, Lruk;->d()Lrwr;

    .line 473
    .line 474
    .line 475
    move-result-object p1

    .line 476
    if-nez p1, :cond_a

    .line 477
    .line 478
    const-string p1, "No default color found"

    .line 479
    .line 480
    new-array v0, v7, [Ljava/lang/Object;

    .line 481
    .line 482
    invoke-static {p1, v0}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 483
    .line 484
    .line 485
    :cond_a
    new-instance v8, Lrtp;

    .line 486
    .line 487
    sget-object p1, Lruk;->g:Landroid/content/res/ColorStateList;

    .line 488
    .line 489
    invoke-static {p0, p1}, Lruk;->a(Lruk;Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 490
    .line 491
    .line 492
    move-result-object p0

    .line 493
    invoke-direct {v8, p0}, Lrtp;-><init>(Landroid/content/res/ColorStateList;)V

    .line 494
    .line 495
    .line 496
    goto :goto_7

    .line 497
    :pswitch_8
    const/16 p0, 0x4b

    .line 498
    .line 499
    invoke-virtual {p1, p0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    move-result-object p0

    .line 503
    check-cast p0, Lruk;

    .line 504
    .line 505
    if-eqz p0, :cond_11

    .line 506
    .line 507
    new-instance v8, Lrtu;

    .line 508
    .line 509
    sget-object p1, Lruk;->g:Landroid/content/res/ColorStateList;

    .line 510
    .line 511
    invoke-static {p0, p1}, Lruk;->a(Lruk;Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 512
    .line 513
    .line 514
    move-result-object p0

    .line 515
    invoke-direct {v8, p0}, Lrtu;-><init>(Landroid/content/res/ColorStateList;)V

    .line 516
    .line 517
    .line 518
    goto :goto_7

    .line 519
    :cond_b
    new-instance v8, Lrup;

    .line 520
    .line 521
    iget-object p0, p0, Lrwr;->f:Ljava/lang/String;

    .line 522
    .line 523
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 524
    .line 525
    .line 526
    move-result p1

    .line 527
    if-nez p1, :cond_f

    .line 528
    .line 529
    sget-object p1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 530
    .line 531
    invoke-virtual {p0, p1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 532
    .line 533
    .line 534
    move-result-object p1

    .line 535
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 536
    .line 537
    .line 538
    move-result v4

    .line 539
    const v5, -0x715b4053

    .line 540
    .line 541
    .line 542
    if-eq v4, v5, :cond_d

    .line 543
    .line 544
    const v2, 0x30809f

    .line 545
    .line 546
    .line 547
    if-eq v4, v2, :cond_c

    .line 548
    .line 549
    const v2, 0x1bd1f072

    .line 550
    .line 551
    .line 552
    if-ne v4, v2, :cond_e

    .line 553
    .line 554
    const-string v2, "visible"

    .line 555
    .line 556
    invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 557
    .line 558
    .line 559
    move-result p1

    .line 560
    if-eqz p1, :cond_e

    .line 561
    .line 562
    goto :goto_5

    .line 563
    :cond_c
    const-string v2, "gone"

    .line 564
    .line 565
    invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 566
    .line 567
    .line 568
    move-result p1

    .line 569
    if-eqz p1, :cond_e

    .line 570
    .line 571
    move v2, v3

    .line 572
    goto :goto_6

    .line 573
    :cond_d
    const-string v3, "invisible"

    .line 574
    .line 575
    invoke-virtual {p1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 576
    .line 577
    .line 578
    move-result p1

    .line 579
    if-nez p1, :cond_10

    .line 580
    .line 581
    :cond_e
    sget-object p1, Lrun;->a:Lxhg;

    .line 582
    .line 583
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 584
    .line 585
    .line 586
    move-result-object p1

    .line 587
    check-cast p1, Lxhd;

    .line 588
    .line 589
    const-string v2, "getVisibility"

    .line 590
    .line 591
    const/16 v3, 0xd9

    .line 592
    .line 593
    invoke-interface {p1, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 594
    .line 595
    .line 596
    move-result-object p1

    .line 597
    check-cast p1, Lxhd;

    .line 598
    .line 599
    const-string v0, "Unknown visibility: %s"

    .line 600
    .line 601
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 602
    .line 603
    .line 604
    :cond_f
    :goto_5
    move v2, v7

    .line 605
    :cond_10
    :goto_6
    invoke-direct {v8, v2}, Lrup;-><init>(I)V

    .line 606
    .line 607
    .line 608
    :cond_11
    :goto_7
    return-object v8

    .line 609
    :pswitch_data_0
    .packed-switch 0x0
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

    .line 610
    .line 611
    .line 612
    .line 613
    .line 614
    .line 615
    .line 616
    .line 617
    .line 618
    .line 619
    .line 620
    .line 621
    .line 622
    .line 623
    .line 624
    .line 625
    .line 626
    .line 627
    .line 628
    .line 629
    .line 630
    .line 631
    :sswitch_data_0
    .sparse-switch
        -0x5559f3fd -> :sswitch_3
        -0x3df94319 -> :sswitch_2
        0x35c093 -> :sswitch_1
        0x684317d -> :sswitch_0
    .end sparse-switch
.end method
