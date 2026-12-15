.class public final Lnxh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnel;


# instance fields
.field final synthetic a:Lnxc;

.field final synthetic b:I

.field final synthetic c:Z

.field public final synthetic d:Lnxk;


# direct methods
.method public constructor <init>(Lnxk;Lnxc;IZ)V
    .locals 0

    .line 1
    iput-object p2, p0, Lnxh;->a:Lnxc;

    .line 2
    .line 3
    iput p3, p0, Lnxh;->b:I

    .line 4
    .line 5
    iput-boolean p4, p0, Lnxh;->c:Z

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lnxh;->d:Lnxk;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lnxh;->d:Lnxk;

    .line 2
    .line 3
    const/4 v0, 0x4

    .line 4
    invoke-virtual {p0, v0}, Lnxk;->M(I)V

    .line 5
    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    return p0
.end method

.method public final b(Lozf;I)V
    .locals 8

    .line 1
    const/4 v0, 0x1

    .line 2
    if-ne p2, v0, :cond_0

    .line 3
    .line 4
    iget-object p2, p0, Lnxh;->d:Lnxk;

    .line 5
    .line 6
    iget-object v1, p0, Lnxh;->a:Lnxc;

    .line 7
    .line 8
    iget v2, p0, Lnxh;->b:I

    .line 9
    .line 10
    new-instance v3, Lgpg;

    .line 11
    .line 12
    const/16 v4, 0xa

    .line 13
    .line 14
    invoke-direct {v3, p0, v1, v2, v4}, Lgpg;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 15
    .line 16
    .line 17
    iget-object p2, p2, Lnxk;->G:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 18
    .line 19
    invoke-virtual {p2, v3}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 20
    .line 21
    .line 22
    iget-object p1, p1, Lozf;->o:Ljava/lang/String;

    .line 23
    .line 24
    invoke-virtual {p2, p1}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    iget-boolean p1, p0, Lnxh;->c:Z

    .line 28
    .line 29
    if-eqz p1, :cond_4

    .line 30
    .line 31
    iget-object p0, p0, Lnxh;->d:Lnxk;

    .line 32
    .line 33
    iget-object p1, p0, Lnxk;->a:Landroid/view/View;

    .line 34
    .line 35
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    invoke-virtual {p1}, Landroid/view/View;->getLayoutDirection()I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    const/4 v3, 0x2

    .line 48
    div-int/2addr v2, v3

    .line 49
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    invoke-static {v2, v4}, Ljava/lang/Math;->min(II)I

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    if-lez v2, :cond_1

    .line 58
    .line 59
    iget v4, p0, Lnxk;->D:I

    .line 60
    .line 61
    invoke-static {v2, v4}, Ljava/lang/Math;->min(II)I

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    goto :goto_0

    .line 66
    :cond_1
    iget v2, p0, Lnxk;->D:I

    .line 67
    .line 68
    :goto_0
    iget-object v4, p0, Lnxk;->B:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 69
    .line 70
    invoke-static {v4, v2}, Lnxk;->J(Landroid/view/View;I)V

    .line 71
    .line 72
    .line 73
    iget-object v4, p0, Lnxk;->C:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 74
    .line 75
    invoke-static {v4, v2}, Lnxk;->J(Landroid/view/View;I)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 79
    .line 80
    .line 81
    move-result p1

    .line 82
    sub-int/2addr p1, v2

    .line 83
    div-int/2addr p1, v3

    .line 84
    invoke-virtual {p0}, Lnxk;->L()Z

    .line 85
    .line 86
    .line 87
    move-result v2

    .line 88
    const/4 v4, 0x0

    .line 89
    if-eqz v2, :cond_2

    .line 90
    .line 91
    iget v2, p0, Lnxk;->E:I

    .line 92
    .line 93
    if-ge p1, v2, :cond_2

    .line 94
    .line 95
    invoke-static {v4, p1}, Ljava/lang/Math;->max(II)I

    .line 96
    .line 97
    .line 98
    move-result p1

    .line 99
    goto :goto_1

    .line 100
    :cond_2
    iget p1, p0, Lnxk;->E:I

    .line 101
    .line 102
    :goto_1
    if-nez v1, :cond_3

    .line 103
    .line 104
    move v1, v0

    .line 105
    goto :goto_2

    .line 106
    :cond_3
    move v1, v4

    .line 107
    :goto_2
    new-array v2, v3, [F

    .line 108
    .line 109
    fill-array-data v2, :array_0

    .line 110
    .line 111
    .line 112
    invoke-static {v2}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    sget-object v5, Lnxk;->s:Lj$/time/Duration;

    .line 117
    .line 118
    invoke-virtual {v5}, Lj$/time/Duration;->toMillis()J

    .line 119
    .line 120
    .line 121
    move-result-wide v5

    .line 122
    invoke-virtual {v2, v5, v6}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 123
    .line 124
    .line 125
    const v5, 0x7f0d0012

    .line 126
    .line 127
    .line 128
    invoke-static {p2, v5}, Landroid/view/animation/AnimationUtils;->loadInterpolator(Landroid/content/Context;I)Landroid/view/animation/Interpolator;

    .line 129
    .line 130
    .line 131
    move-result-object v5

    .line 132
    invoke-virtual {v2, v5}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 133
    .line 134
    .line 135
    new-instance v5, Lnxf;

    .line 136
    .line 137
    invoke-direct {v5, p0, v4}, Lnxf;-><init>(Ljava/lang/Object;I)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v2, v5}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 141
    .line 142
    .line 143
    const v5, 0x7f0d000f

    .line 144
    .line 145
    .line 146
    invoke-static {p2, v5}, Landroid/view/animation/AnimationUtils;->loadInterpolator(Landroid/content/Context;I)Landroid/view/animation/Interpolator;

    .line 147
    .line 148
    .line 149
    move-result-object p2

    .line 150
    filled-new-array {v4, p1}, [I

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    invoke-static {p1}, Landroid/animation/ValueAnimator;->ofInt([I)Landroid/animation/ValueAnimator;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    sget-object v5, Lnxk;->u:Lj$/time/Duration;

    .line 159
    .line 160
    invoke-virtual {v5}, Lj$/time/Duration;->toMillis()J

    .line 161
    .line 162
    .line 163
    move-result-wide v5

    .line 164
    invoke-virtual {p1, v5, v6}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 165
    .line 166
    .line 167
    sget-object v5, Lnxk;->t:Lj$/time/Duration;

    .line 168
    .line 169
    invoke-virtual {v5}, Lj$/time/Duration;->toMillis()J

    .line 170
    .line 171
    .line 172
    move-result-wide v5

    .line 173
    invoke-virtual {p1, v5, v6}, Landroid/animation/ValueAnimator;->setStartDelay(J)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {p1, p2}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 177
    .line 178
    .line 179
    new-instance v5, Lnxg;

    .line 180
    .line 181
    invoke-direct {v5, p0, v1}, Lnxg;-><init>(Lnxk;Z)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {p1, v5}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 185
    .line 186
    .line 187
    new-instance v1, Lnxi;

    .line 188
    .line 189
    invoke-direct {v1, p0}, Lnxi;-><init>(Lnxk;)V

    .line 190
    .line 191
    .line 192
    invoke-virtual {p1, v1}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 193
    .line 194
    .line 195
    new-array v1, v3, [F

    .line 196
    .line 197
    fill-array-data v1, :array_1

    .line 198
    .line 199
    .line 200
    invoke-static {v1}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 201
    .line 202
    .line 203
    move-result-object v1

    .line 204
    sget-object v5, Lnxk;->w:Lj$/time/Duration;

    .line 205
    .line 206
    invoke-virtual {v5}, Lj$/time/Duration;->toMillis()J

    .line 207
    .line 208
    .line 209
    move-result-wide v5

    .line 210
    invoke-virtual {v1, v5, v6}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 211
    .line 212
    .line 213
    sget-object v5, Lnxk;->v:Lj$/time/Duration;

    .line 214
    .line 215
    invoke-virtual {v5}, Lj$/time/Duration;->toMillis()J

    .line 216
    .line 217
    .line 218
    move-result-wide v5

    .line 219
    invoke-virtual {v1, v5, v6}, Landroid/animation/ValueAnimator;->setStartDelay(J)V

    .line 220
    .line 221
    .line 222
    invoke-virtual {v1, p2}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 223
    .line 224
    .line 225
    new-instance v5, Lnxf;

    .line 226
    .line 227
    invoke-direct {v5, p0, v3}, Lnxf;-><init>(Ljava/lang/Object;I)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v1, v5}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 231
    .line 232
    .line 233
    new-instance v5, Lnxj;

    .line 234
    .line 235
    invoke-direct {v5, p0}, Lnxj;-><init>(Lnxk;)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {v1, v5}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 239
    .line 240
    .line 241
    new-array v5, v3, [F

    .line 242
    .line 243
    fill-array-data v5, :array_2

    .line 244
    .line 245
    .line 246
    invoke-static {v5}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 247
    .line 248
    .line 249
    move-result-object v5

    .line 250
    sget-object v6, Lnxk;->y:Lj$/time/Duration;

    .line 251
    .line 252
    invoke-virtual {v6}, Lj$/time/Duration;->toMillis()J

    .line 253
    .line 254
    .line 255
    move-result-wide v6

    .line 256
    invoke-virtual {v5, v6, v7}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 257
    .line 258
    .line 259
    sget-object v6, Lnxk;->x:Lj$/time/Duration;

    .line 260
    .line 261
    invoke-virtual {v6}, Lj$/time/Duration;->toMillis()J

    .line 262
    .line 263
    .line 264
    move-result-wide v6

    .line 265
    invoke-virtual {v5, v6, v7}, Landroid/animation/ValueAnimator;->setStartDelay(J)V

    .line 266
    .line 267
    .line 268
    invoke-virtual {v5, p2}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 269
    .line 270
    .line 271
    new-instance p2, Lnxf;

    .line 272
    .line 273
    const/4 v6, 0x3

    .line 274
    invoke-direct {p2, p0, v6}, Lnxf;-><init>(Ljava/lang/Object;I)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v5, p2}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 278
    .line 279
    .line 280
    new-instance p2, Landroid/animation/AnimatorSet;

    .line 281
    .line 282
    invoke-direct {p2}, Landroid/animation/AnimatorSet;-><init>()V

    .line 283
    .line 284
    .line 285
    iput-object p2, p0, Lnxk;->H:Landroid/animation/AnimatorSet;

    .line 286
    .line 287
    iget-object p2, p0, Lnxk;->H:Landroid/animation/AnimatorSet;

    .line 288
    .line 289
    const/4 v7, 0x4

    .line 290
    new-array v7, v7, [Landroid/animation/Animator;

    .line 291
    .line 292
    aput-object v2, v7, v4

    .line 293
    .line 294
    aput-object p1, v7, v0

    .line 295
    .line 296
    aput-object v1, v7, v3

    .line 297
    .line 298
    aput-object v5, v7, v6

    .line 299
    .line 300
    invoke-virtual {p2, v7}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 301
    .line 302
    .line 303
    iget-object p0, p0, Lnxk;->H:Landroid/animation/AnimatorSet;

    .line 304
    .line 305
    invoke-virtual {p0}, Landroid/animation/AnimatorSet;->start()V

    .line 306
    .line 307
    .line 308
    :cond_4
    return-void

    .line 309
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data

    .line 310
    .line 311
    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    .line 317
    :array_1
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data

    .line 318
    .line 319
    .line 320
    .line 321
    .line 322
    .line 323
    .line 324
    .line 325
    :array_2
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method
