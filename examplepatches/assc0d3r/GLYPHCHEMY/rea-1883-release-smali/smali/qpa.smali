.class public final Lqpa;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Landroid/content/Context;

.field public c:Lqzm;

.field public final d:Lqhw;

.field public e:Lj$/time/Duration;

.field public f:F

.field public g:Z

.field private final h:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/nonlinearscale/banner/FontSizePromoExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqpa;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lrom;->l:Lpjh;

    .line 5
    .line 6
    invoke-virtual {v0, p1}, Lpjh;->bO(Landroid/content/Context;)Lrom;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iget-object p1, p1, Lrom;->i:Lacth;

    .line 11
    .line 12
    invoke-interface {p1}, Lacth;->a()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    check-cast p1, Lomh;

    .line 17
    .line 18
    iput-object p1, p0, Lqpa;->h:Lomh;

    .line 19
    .line 20
    iput-object p2, p0, Lqpa;->d:Lqhw;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final e()I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lqpa;->u()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lqpa;->t()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    const/4 v1, 0x1

    .line 10
    if-eq v1, v0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x2

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x3

    .line 15
    :goto_0
    if-eqz p0, :cond_1

    .line 16
    .line 17
    move v1, v0

    .line 18
    :cond_1
    return v1
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 5

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lqpa;->b:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    iput-object p1, p0, Lqpa;->c:Lqzm;

    .line 15
    .line 16
    iget-object p1, p0, Lqpa;->b:Landroid/content/Context;

    .line 17
    .line 18
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iget p1, p1, Landroid/content/res/Configuration;->fontScale:F

    .line 27
    .line 28
    iget-object p2, p0, Lqpa;->h:Lomh;

    .line 29
    .line 30
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p2

    .line 34
    check-cast p2, Ljava/lang/Double;

    .line 35
    .line 36
    invoke-virtual {p2}, Ljava/lang/Double;->floatValue()F

    .line 37
    .line 38
    .line 39
    move-result p2

    .line 40
    invoke-static {p1, p2}, Ljava/lang/Float;->compare(FF)I

    .line 41
    .line 42
    .line 43
    move-result p3

    .line 44
    iget-object p4, p0, Lqpa;->c:Lqzm;

    .line 45
    .line 46
    const-string p5, "font_size_banner_last_checking_font_scale"

    .line 47
    .line 48
    const/4 v0, 0x1

    .line 49
    if-nez p3, :cond_0

    .line 50
    .line 51
    invoke-virtual {p4, p5, p2}, Lqzm;->W(Ljava/lang/String;F)V

    .line 52
    .line 53
    .line 54
    return v0

    .line 55
    :cond_0
    const/4 p2, 0x0

    .line 56
    invoke-virtual {p4, p5, p2}, Lcgm;->a(Ljava/lang/String;F)F

    .line 57
    .line 58
    .line 59
    move-result p2

    .line 60
    invoke-static {p2, p1}, Ljava/lang/Float;->compare(FF)I

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-eqz p1, :cond_8

    .line 65
    .line 66
    invoke-virtual {p0}, Lqpa;->u()Z

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    invoke-virtual {p0}, Lqpa;->t()Z

    .line 71
    .line 72
    .line 73
    move-result p2

    .line 74
    if-nez p1, :cond_1

    .line 75
    .line 76
    if-eqz p2, :cond_8

    .line 77
    .line 78
    :cond_1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    invoke-virtual {p1}, Lj$/time/Instant;->toEpochMilli()J

    .line 83
    .line 84
    .line 85
    move-result-wide p1

    .line 86
    invoke-static {p1, p2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    iget-object p2, p0, Lqpa;->c:Lqzm;

    .line 91
    .line 92
    const-string p3, "font_size_banner_last_shown_time"

    .line 93
    .line 94
    const-wide/16 p4, 0x0

    .line 95
    .line 96
    invoke-virtual {p2, p3, p4, p5}, Lcgm;->c(Ljava/lang/String;J)J

    .line 97
    .line 98
    .line 99
    move-result-wide p2

    .line 100
    invoke-virtual {p1, p2, p3}, Lj$/time/Duration;->minusMinutes(J)Lj$/time/Duration;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    sget-object p2, Lqpb;->a:Lomh;

    .line 105
    .line 106
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object p2

    .line 110
    check-cast p2, Ljava/lang/Long;

    .line 111
    .line 112
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 113
    .line 114
    .line 115
    move-result-wide p2

    .line 116
    invoke-static {p2, p3}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 117
    .line 118
    .line 119
    move-result-object p2

    .line 120
    invoke-virtual {p1, p2}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 121
    .line 122
    .line 123
    move-result p1

    .line 124
    if-ltz p1, :cond_8

    .line 125
    .line 126
    iput-boolean v0, p0, Lqpa;->g:Z

    .line 127
    .line 128
    iget-object p1, p0, Lqpa;->b:Landroid/content/Context;

    .line 129
    .line 130
    invoke-virtual {p0}, Lqpa;->u()Z

    .line 131
    .line 132
    .line 133
    move-result p2

    .line 134
    invoke-virtual {p0}, Lqpa;->t()Z

    .line 135
    .line 136
    .line 137
    move-result p3

    .line 138
    const-string p4, "Should not fall to this when showing font size banner"

    .line 139
    .line 140
    const-string p5, "FontSizePromoExtension.java"

    .line 141
    .line 142
    const-string v1, "com/google/android/libraries/inputmethod/nonlinearscale/banner/FontSizePromoExtension"

    .line 143
    .line 144
    if-eqz p2, :cond_3

    .line 145
    .line 146
    iget-object p2, p0, Lqpa;->b:Landroid/content/Context;

    .line 147
    .line 148
    if-eqz p3, :cond_2

    .line 149
    .line 150
    const p3, 0x7f1403f8

    .line 151
    .line 152
    .line 153
    invoke-virtual {p2, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object p2

    .line 157
    goto :goto_0

    .line 158
    :cond_2
    const p3, 0x7f1403f7

    .line 159
    .line 160
    .line 161
    invoke-virtual {p2, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object p2

    .line 165
    goto :goto_0

    .line 166
    :cond_3
    if-eqz p3, :cond_4

    .line 167
    .line 168
    iget-object p2, p0, Lqpa;->b:Landroid/content/Context;

    .line 169
    .line 170
    const p3, 0x7f1403f6

    .line 171
    .line 172
    .line 173
    invoke-virtual {p2, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    move-result-object p2

    .line 177
    goto :goto_0

    .line 178
    :cond_4
    sget-object p2, Lqpa;->a:Lxhg;

    .line 179
    .line 180
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object p2

    .line 184
    check-cast p2, Lxhd;

    .line 185
    .line 186
    const-string p3, "getBannerText"

    .line 187
    .line 188
    const/16 v2, 0xad

    .line 189
    .line 190
    invoke-interface {p2, v1, p3, v2, p5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 191
    .line 192
    .line 193
    move-result-object p2

    .line 194
    check-cast p2, Lxhd;

    .line 195
    .line 196
    invoke-interface {p2, p4}, Lxhd;->t(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    iget-object p2, p0, Lqpa;->b:Landroid/content/Context;

    .line 200
    .line 201
    const p3, 0x7f1403f5

    .line 202
    .line 203
    .line 204
    invoke-virtual {p2, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object p2

    .line 208
    :goto_0
    invoke-virtual {p0}, Lqpa;->u()Z

    .line 209
    .line 210
    .line 211
    move-result p3

    .line 212
    invoke-virtual {p0}, Lqpa;->t()Z

    .line 213
    .line 214
    .line 215
    move-result v2

    .line 216
    if-eqz p3, :cond_6

    .line 217
    .line 218
    iget-object p3, p0, Lqpa;->b:Landroid/content/Context;

    .line 219
    .line 220
    if-eqz v2, :cond_5

    .line 221
    .line 222
    const p4, 0x7f1403f4

    .line 223
    .line 224
    .line 225
    invoke-virtual {p3, p4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object p3

    .line 229
    goto :goto_1

    .line 230
    :cond_5
    const p4, 0x7f1403f3

    .line 231
    .line 232
    .line 233
    invoke-virtual {p3, p4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object p3

    .line 237
    goto :goto_1

    .line 238
    :cond_6
    if-eqz v2, :cond_7

    .line 239
    .line 240
    iget-object p3, p0, Lqpa;->b:Landroid/content/Context;

    .line 241
    .line 242
    const p4, 0x7f1403f2

    .line 243
    .line 244
    .line 245
    invoke-virtual {p3, p4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object p3

    .line 249
    goto :goto_1

    .line 250
    :cond_7
    sget-object p3, Lqpa;->a:Lxhg;

    .line 251
    .line 252
    invoke-virtual {p3}, Lxgw;->d()Lxhu;

    .line 253
    .line 254
    .line 255
    move-result-object p3

    .line 256
    check-cast p3, Lxhd;

    .line 257
    .line 258
    const-string v2, "getBannerContentDescription"

    .line 259
    .line 260
    const/16 v3, 0xc0

    .line 261
    .line 262
    invoke-interface {p3, v1, v2, v3, p5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 263
    .line 264
    .line 265
    move-result-object p3

    .line 266
    check-cast p3, Lxhd;

    .line 267
    .line 268
    invoke-interface {p3, p4}, Lxhd;->t(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    iget-object p3, p0, Lqpa;->b:Landroid/content/Context;

    .line 272
    .line 273
    const p4, 0x7f1403f1

    .line 274
    .line 275
    .line 276
    invoke-virtual {p3, p4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object p3

    .line 280
    :goto_1
    new-instance p4, Lpyg;

    .line 281
    .line 282
    const/16 p5, 0x14

    .line 283
    .line 284
    invoke-direct {p4, p0, p5}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 285
    .line 286
    .line 287
    move-object p5, p3

    .line 288
    move-object p3, p4

    .line 289
    iget-object p4, p0, Lqpa;->d:Lqhw;

    .line 290
    .line 291
    move-object v1, p5

    .line 292
    invoke-virtual {p0}, Lqpa;->e()I

    .line 293
    .line 294
    .line 295
    move-result p5

    .line 296
    new-instance v2, Lqsb;

    .line 297
    .line 298
    invoke-direct {v2, p0, v0}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 299
    .line 300
    .line 301
    new-instance v3, Louh;

    .line 302
    .line 303
    const/4 v4, 0x6

    .line 304
    invoke-direct {v3, p0, v4}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 305
    .line 306
    .line 307
    invoke-static {}, Lnrp;->I()Loyq;

    .line 308
    .line 309
    .line 310
    move-result-object v4

    .line 311
    const-string p0, "font_size_banner"

    .line 312
    .line 313
    invoke-virtual {v4, p0}, Loyq;->s(Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v4, v1}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 317
    .line 318
    .line 319
    const/4 v1, 0x0

    .line 320
    invoke-virtual {v4, v1}, Loyq;->l(Z)V

    .line 321
    .line 322
    .line 323
    invoke-virtual {v4, v1}, Loyq;->m(Z)V

    .line 324
    .line 325
    .line 326
    iput-object v2, v4, Loyq;->k:Ljava/lang/Runnable;

    .line 327
    .line 328
    iput-object v3, v4, Loyq;->j:Ljava/util/function/Consumer;

    .line 329
    .line 330
    new-instance p0, Lqox;

    .line 331
    .line 332
    invoke-direct/range {p0 .. p5}, Lqox;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/Runnable;Lqhw;I)V

    .line 333
    .line 334
    .line 335
    iput-object p0, v4, Loyq;->b:Loyy;

    .line 336
    .line 337
    sget-object p0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 338
    .line 339
    invoke-virtual {v4, p0}, Loyq;->u(Lj$/time/Duration;)V

    .line 340
    .line 341
    .line 342
    new-instance p0, Lqoy;

    .line 343
    .line 344
    invoke-direct {p0, v1}, Lqoy;-><init>(I)V

    .line 345
    .line 346
    .line 347
    iput-object p0, v4, Loyq;->m:Loyt;

    .line 348
    .line 349
    invoke-virtual {v4}, Loyq;->a()Loyz;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 354
    .line 355
    .line 356
    :cond_8
    return v0
.end method

.method public final hp()V
    .locals 3

    .line 1
    invoke-super {p0}, Lojv;->hp()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lqpa;->g:Z

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const-string v0, "font_size_banner"

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    invoke-static {v0, v2, v1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 13
    .line 14
    .line 15
    :cond_0
    iput-boolean v1, p0, Lqpa;->g:Z

    .line 16
    .line 17
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lqpa;->c:Lqzm;

    .line 2
    .line 3
    const v0, 0x7f1409d2

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lqzm;->ak(I)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    if-nez p0, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return p0
.end method

.method public final u()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lqpa;->c:Lqzm;

    .line 2
    .line 3
    const v0, 0x7f1409d3

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lqzm;->ak(I)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    if-nez p0, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return p0
.end method
