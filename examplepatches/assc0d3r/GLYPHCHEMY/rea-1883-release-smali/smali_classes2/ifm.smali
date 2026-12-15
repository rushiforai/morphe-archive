.class public final Lifm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqxj;


# static fields
.field private static final b:Lxhg;


# instance fields
.field public final a:Z

.field private final c:Lqxf;

.field private final d:Lpjq;

.field private final e:Landroid/view/View;

.field private final f:Lqzm;

.field private final g:Lwyx;

.field private final h:Z

.field private final i:Lpgl;

.field private j:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

.field private k:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/languagepromo/GlobeKeyMotion"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lifm;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqzm;Lqxf;Landroid/view/View;Lpjq;ZZ)V
    .locals 9

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f0b05ae

    .line 5
    .line 6
    .line 7
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const v1, 0x7f0b0509

    .line 12
    .line 13
    .line 14
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    const v2, 0x7f0b0515

    .line 19
    .line 20
    .line 21
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    const v3, 0x7f0b05a8

    .line 26
    .line 27
    .line 28
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    const v4, 0x7f0b04f6

    .line 33
    .line 34
    .line 35
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    const v5, 0x7f0b058d

    .line 40
    .line 41
    .line 42
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    const v6, 0x7f0b0005

    .line 47
    .line 48
    .line 49
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 50
    .line 51
    .line 52
    move-result-object v6

    .line 53
    const v7, 0x7f0b004e

    .line 54
    .line 55
    .line 56
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 57
    .line 58
    .line 59
    move-result-object v7

    .line 60
    const v8, 0x7f0b0050

    .line 61
    .line 62
    .line 63
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 64
    .line 65
    .line 66
    move-result-object v8

    .line 67
    invoke-static/range {v0 .. v8}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    iput-object v0, p0, Lifm;->g:Lwyx;

    .line 72
    .line 73
    new-instance v0, Lifl;

    .line 74
    .line 75
    invoke-direct {v0, p0}, Lifl;-><init>(Lifm;)V

    .line 76
    .line 77
    .line 78
    iput-object v0, p0, Lifm;->i:Lpgl;

    .line 79
    .line 80
    iput-object p2, p0, Lifm;->c:Lqxf;

    .line 81
    .line 82
    iput-object p3, p0, Lifm;->e:Landroid/view/View;

    .line 83
    .line 84
    iput-object p1, p0, Lifm;->f:Lqzm;

    .line 85
    .line 86
    iput-object p4, p0, Lifm;->d:Lpjq;

    .line 87
    .line 88
    iput-boolean p5, p0, Lifm;->h:Z

    .line 89
    .line 90
    iput-boolean p6, p0, Lifm;->a:Z

    .line 91
    .line 92
    return-void
.end method


# virtual methods
.method public final a()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lifm;->j:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b()Landroid/view/View;
    .locals 1

    .line 1
    iget-object p0, p0, Lifm;->e:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    :cond_0
    return-object p0
.end method

.method public final synthetic d(Landroid/view/View;)Z
    .locals 0

    .line 1
    invoke-static {p1}, Lrfl;->k(Landroid/view/View;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final e()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lifm;->k:Z

    .line 3
    .line 4
    iget-object v1, p0, Lifm;->j:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 5
    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0}, Lifm;->g()Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Lifm;->c:Lqxf;

    .line 15
    .line 16
    iget-object v2, p0, Lifm;->j:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    invoke-interface {v1, v2, v3, v0}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 20
    .line 21
    .line 22
    :cond_0
    iget-object v0, p0, Lifm;->c:Lqxf;

    .line 23
    .line 24
    invoke-interface {v0, p0}, Lqxf;->w(Lqxj;)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Lifm;->i:Lpgl;

    .line 28
    .line 29
    invoke-virtual {p0}, Lpgl;->j()V

    .line 30
    .line 31
    .line 32
    :cond_1
    return-void
.end method

.method public final f(Landroid/content/Context;)V
    .locals 9

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lifm;->k:Z

    .line 3
    .line 4
    iget-boolean v1, p0, Lifm;->h:Z

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x0

    .line 8
    if-eqz v1, :cond_2

    .line 9
    .line 10
    iget-object v1, p0, Lifm;->f:Lqzm;

    .line 11
    .line 12
    const v4, 0x7f140a82

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1, v4, v0}, Lcgm;->x(IZ)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_2

    .line 20
    .line 21
    iget-object v1, p0, Lifm;->d:Lpjq;

    .line 22
    .line 23
    invoke-virtual {v1}, Lpjq;->e()Landroid/view/Window;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    if-nez v1, :cond_0

    .line 28
    .line 29
    move-object v1, v3

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-virtual {v1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    :goto_0
    instance-of v4, v1, Landroid/view/ViewGroup;

    .line 36
    .line 37
    if-eqz v4, :cond_1

    .line 38
    .line 39
    check-cast v1, Landroid/view/ViewGroup;

    .line 40
    .line 41
    const-string v4, "id"

    .line 42
    .line 43
    const-string v5, "android"

    .line 44
    .line 45
    const-string v6, "input_method_nav_ime_switcher"

    .line 46
    .line 47
    invoke-static {p1, v6, v4, v5, v2}, Lslj;->a(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)I

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    invoke-virtual {v1, p1}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    goto :goto_1

    .line 56
    :cond_1
    move-object p1, v3

    .line 57
    :goto_1
    move v1, v0

    .line 58
    goto :goto_2

    .line 59
    :cond_2
    move v1, v2

    .line 60
    move-object p1, v3

    .line 61
    :goto_2
    if-nez p1, :cond_7

    .line 62
    .line 63
    iget-object p1, p0, Lifm;->g:Lwyx;

    .line 64
    .line 65
    move v1, v2

    .line 66
    :goto_3
    move-object v4, p1

    .line 67
    check-cast v4, Lxed;

    .line 68
    .line 69
    iget v4, v4, Lxed;->d:I

    .line 70
    .line 71
    if-ge v1, v4, :cond_6

    .line 72
    .line 73
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v4

    .line 77
    check-cast v4, Ljava/lang/Integer;

    .line 78
    .line 79
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 80
    .line 81
    .line 82
    move-result v4

    .line 83
    iget-object v5, p0, Lifm;->e:Landroid/view/View;

    .line 84
    .line 85
    invoke-virtual {v5, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 86
    .line 87
    .line 88
    move-result-object v4

    .line 89
    instance-of v5, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 90
    .line 91
    if-eqz v5, :cond_3

    .line 92
    .line 93
    move-object v5, v4

    .line 94
    check-cast v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 95
    .line 96
    iget-object v6, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 97
    .line 98
    if-eqz v6, :cond_3

    .line 99
    .line 100
    iget-object v6, v6, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 101
    .line 102
    if-eqz v6, :cond_3

    .line 103
    .line 104
    sget-object v6, Lqdz;->a:Lqdz;

    .line 105
    .line 106
    invoke-virtual {v5, v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    if-eqz v5, :cond_3

    .line 111
    .line 112
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 113
    .line 114
    .line 115
    move-result-object v5

    .line 116
    iget v5, v5, Lqey;->c:I

    .line 117
    .line 118
    const/16 v6, -0x271b

    .line 119
    .line 120
    if-eq v5, v6, :cond_4

    .line 121
    .line 122
    :cond_3
    move-object v4, v3

    .line 123
    :cond_4
    add-int/lit8 v1, v1, 0x1

    .line 124
    .line 125
    if-eqz v4, :cond_5

    .line 126
    .line 127
    const p1, 0x7f0b03c6

    .line 128
    .line 129
    .line 130
    invoke-virtual {v4, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 131
    .line 132
    .line 133
    move-result-object v3

    .line 134
    goto :goto_4

    .line 135
    :cond_5
    goto :goto_3

    .line 136
    :cond_6
    :goto_4
    move v1, v2

    .line 137
    move-object p1, v3

    .line 138
    :cond_7
    const-string v3, "show"

    .line 139
    .line 140
    const-string v4, "com/google/android/apps/inputmethod/libs/languagepromo/GlobeKeyMotion"

    .line 141
    .line 142
    const-string v5, "GlobeKeyMotion.java"

    .line 143
    .line 144
    if-nez p1, :cond_8

    .line 145
    .line 146
    sget-object p0, Lifm;->b:Lxhg;

    .line 147
    .line 148
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    check-cast p0, Lxhd;

    .line 153
    .line 154
    const/16 p1, 0x7f

    .line 155
    .line 156
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    check-cast p0, Lxhd;

    .line 161
    .line 162
    const-string p1, "Not show globe key motion: globe key icon view not found."

    .line 163
    .line 164
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    return-void

    .line 168
    :cond_8
    iget-object v6, p0, Lifm;->c:Lqxf;

    .line 169
    .line 170
    const v7, 0x7f0e0167

    .line 171
    .line 172
    .line 173
    invoke-interface {v6, v7}, Lqxf;->c(I)Landroid/view/View;

    .line 174
    .line 175
    .line 176
    move-result-object v7

    .line 177
    check-cast v7, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 178
    .line 179
    iput-object v7, p0, Lifm;->j:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 180
    .line 181
    if-nez v7, :cond_9

    .line 182
    .line 183
    sget-object p0, Lifm;->b:Lxhg;

    .line 184
    .line 185
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    check-cast p0, Lxhd;

    .line 190
    .line 191
    const/16 p1, 0x85

    .line 192
    .line 193
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    check-cast p0, Lxhd;

    .line 198
    .line 199
    const-string p1, "Not show globe key motion: animation view not found."

    .line 200
    .line 201
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    goto :goto_5

    .line 205
    :cond_9
    if-nez v1, :cond_b

    .line 206
    .line 207
    const/4 v3, 0x2

    .line 208
    new-array v4, v3, [I

    .line 209
    .line 210
    new-array v3, v3, [I

    .line 211
    .line 212
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 213
    .line 214
    .line 215
    move-result v5

    .line 216
    invoke-virtual {p1, v4}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 217
    .line 218
    .line 219
    iget-object v8, p0, Lifm;->e:Landroid/view/View;

    .line 220
    .line 221
    invoke-virtual {v8, v3}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 222
    .line 223
    .line 224
    aget v3, v3, v0

    .line 225
    .line 226
    invoke-virtual {v8}, Landroid/view/View;->getHeight()I

    .line 227
    .line 228
    .line 229
    move-result v8

    .line 230
    add-int/2addr v3, v8

    .line 231
    aget v4, v4, v0

    .line 232
    .line 233
    div-int/lit8 v8, v5, 0x2

    .line 234
    .line 235
    add-int/2addr v4, v8

    .line 236
    sub-int/2addr v3, v4

    .line 237
    shl-int/lit8 v4, v3, 0x1

    .line 238
    .line 239
    if-gt v4, v5, :cond_a

    .line 240
    .line 241
    const/4 v3, -0x1

    .line 242
    :cond_a
    shl-int/2addr v3, v0

    .line 243
    if-lez v3, :cond_b

    .line 244
    .line 245
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->b()I

    .line 246
    .line 247
    .line 248
    move-result v4

    .line 249
    if-ge v3, v4, :cond_b

    .line 250
    .line 251
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->c()I

    .line 252
    .line 253
    .line 254
    move-result v4

    .line 255
    mul-int/2addr v4, v3

    .line 256
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->b()I

    .line 257
    .line 258
    .line 259
    move-result v5

    .line 260
    div-int/2addr v4, v5

    .line 261
    invoke-virtual {v7, v4, v3}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->d(II)V

    .line 262
    .line 263
    .line 264
    :cond_b
    invoke-static {}, Lqyi;->v()Lqye;

    .line 265
    .line 266
    .line 267
    move-result-object v3

    .line 268
    invoke-virtual {v3, v7}, Lqye;->F(Landroid/view/View;)V

    .line 269
    .line 270
    .line 271
    invoke-virtual {v3, p1}, Lqye;->e(Landroid/view/View;)V

    .line 272
    .line 273
    .line 274
    const p1, 0x8b33

    .line 275
    .line 276
    .line 277
    invoke-virtual {v3, p1}, Lqye;->w(I)V

    .line 278
    .line 279
    .line 280
    invoke-virtual {v3, v1}, Lqye;->D(Z)V

    .line 281
    .line 282
    .line 283
    invoke-virtual {v3}, Lqye;->c()Lqyi;

    .line 284
    .line 285
    .line 286
    move-result-object p1

    .line 287
    invoke-interface {v6, p1}, Lqxf;->v(Lqyi;)V

    .line 288
    .line 289
    .line 290
    invoke-interface {v6, p0}, Lqxf;->p(Lqxj;)V

    .line 291
    .line 292
    .line 293
    iget-object p1, p0, Lifm;->i:Lpgl;

    .line 294
    .line 295
    sget-object v1, Lyav;->a:Lyav;

    .line 296
    .line 297
    invoke-virtual {p1, v1}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 298
    .line 299
    .line 300
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->f()V

    .line 301
    .line 302
    .line 303
    iget-object p0, p0, Lifm;->f:Lqzm;

    .line 304
    .line 305
    const-string p1, "globe_key_motion_shown"

    .line 306
    .line 307
    invoke-virtual {p0, p1, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 308
    .line 309
    .line 310
    move-result v1

    .line 311
    if-nez v1, :cond_c

    .line 312
    .line 313
    invoke-virtual {p0, p1, v0}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 314
    .line 315
    .line 316
    :cond_c
    :goto_5
    return-void
.end method

.method final g()Z
    .locals 3

    .line 1
    iget-object v0, p0, Lifm;->j:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lifm;->c:Lqxf;

    .line 7
    .line 8
    invoke-interface {v2, v0}, Lqxf;->A(Landroid/view/View;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object p0, p0, Lifm;->j:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 15
    .line 16
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->getVisibility()I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    if-nez p0, :cond_0

    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    :cond_0
    return v1
.end method

.method public final ie(ZLandroid/view/View;)V
    .locals 3

    .line 1
    iget-boolean p2, p0, Lifm;->k:Z

    .line 2
    .line 3
    if-eqz p2, :cond_1

    .line 4
    .line 5
    iget-object p2, p0, Lifm;->j:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 6
    .line 7
    if-eqz p2, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0}, Lifm;->g()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    const-string v0, "onPopupObscured"

    .line 14
    .line 15
    const-string v1, "com/google/android/apps/inputmethod/libs/languagepromo/GlobeKeyMotion"

    .line 16
    .line 17
    const-string v2, "GlobeKeyMotion.java"

    .line 18
    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    sget-object p0, Lifm;->b:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const/16 p1, 0x117

    .line 32
    .line 33
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const-string p1, "Hide the globe motion because it\'s obscured by other popup views."

    .line 40
    .line 41
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    const/4 p0, 0x4

    .line 45
    invoke-virtual {p2, p0}, Landroid/view/View;->setVisibility(I)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    if-nez p0, :cond_1

    .line 50
    .line 51
    sget-object p0, Lifm;->b:Lxhg;

    .line 52
    .line 53
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lxhd;

    .line 58
    .line 59
    const/16 p1, 0x11a

    .line 60
    .line 61
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    check-cast p0, Lxhd;

    .line 66
    .line 67
    const-string p1, "Reshow the globe motion because it\'s not obscured now."

    .line 68
    .line 69
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    const/4 p0, 0x0

    .line 73
    invoke-virtual {p2, p0}, Landroid/view/View;->setVisibility(I)V

    .line 74
    .line 75
    .line 76
    :cond_1
    :goto_0
    return-void
.end method
