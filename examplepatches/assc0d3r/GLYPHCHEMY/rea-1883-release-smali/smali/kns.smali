.class public final Lkns;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lkou;

.field public b:Z

.field public c:Ljava/lang/Runnable;

.field public d:Z

.field public e:Landroid/view/View;

.field public f:Lbnb;

.field private g:Lkon;

.field private h:I


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Leux;

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    invoke-direct {v0, v1}, Leux;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lkns;->c:Ljava/lang/Runnable;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Lkns;->d:Z

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method final a(IZ)V
    .locals 2

    .line 1
    sget-object v0, Lsex;->a:Ljava/util/EnumSet;

    .line 2
    .line 3
    sget-object v0, Lsew;->d:Lsew;

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    invoke-static {v0, v1}, Lqev;->M(Lsew;Z)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Lkns;->c()V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lkns;->a:Lkou;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    if-eqz p2, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lkns;->h()Z

    .line 19
    .line 20
    .line 21
    move-result p2

    .line 22
    if-eqz p2, :cond_0

    .line 23
    .line 24
    new-instance p2, Lagi;

    .line 25
    .line 26
    const/16 v1, 0x10

    .line 27
    .line 28
    invoke-direct {p2, p0, p1, v1}, Lagi;-><init>(Ljava/lang/Object;II)V

    .line 29
    .line 30
    .line 31
    invoke-interface {v0, p2}, Lkou;->c(Ljava/lang/Runnable;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    if-eqz v0, :cond_1

    .line 36
    .line 37
    invoke-interface {v0}, Lkou;->b()V

    .line 38
    .line 39
    .line 40
    :cond_1
    invoke-virtual {p0, p1}, Lkns;->b(I)V

    .line 41
    .line 42
    .line 43
    :goto_0
    return-void
.end method

.method public final b(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lkns;->a:Lkou;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lkou;->d()V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string v0, "mic_animation"

    .line 9
    .line 10
    invoke-static {p1, v0}, Lmvr;->a(ILjava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const/4 p1, 0x0

    .line 14
    iput-boolean p1, p0, Lkns;->d:Z

    .line 15
    .line 16
    sget-object p0, Lsex;->a:Ljava/util/EnumSet;

    .line 17
    .line 18
    sget-object p0, Lsew;->d:Lsew;

    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    invoke-static {p0, p1}, Lqev;->M(Lsew;Z)V

    .line 22
    .line 23
    .line 24
    sget-object p0, Lsmx;->b:Lqpc;

    .line 25
    .line 26
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method final c()V
    .locals 2

    .line 1
    new-instance v0, Ljuo;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljuo;-><init>(I)V

    .line 6
    .line 7
    .line 8
    iput-object v0, p0, Lkns;->c:Ljava/lang/Runnable;

    .line 9
    .line 10
    iget-object v0, p0, Lkns;->a:Lkou;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Lkns;->g:Lkon;

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-interface {v0}, Lkou;->a()Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-interface {v1, v0}, Lkon;->c(Landroid/view/View;)V

    .line 23
    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    iput-object v0, p0, Lkns;->g:Lkon;

    .line 27
    .line 28
    :cond_0
    return-void
.end method

.method final d(Landroid/content/Context;Lqxf;ZLjava/lang/String;Z)V
    .locals 8

    .line 1
    iget-boolean v0, p0, Lkns;->d:Z

    .line 2
    .line 3
    if-eqz v0, :cond_a

    .line 4
    .line 5
    iget-object v0, p0, Lkns;->a:Lkou;

    .line 6
    .line 7
    if-eqz v0, :cond_a

    .line 8
    .line 9
    invoke-interface {v0}, Lkou;->a()Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_9

    .line 14
    .line 15
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_9

    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_9

    .line 26
    .line 27
    new-instance v1, Ljuo;

    .line 28
    .line 29
    const/4 v2, 0x7

    .line 30
    invoke-direct {v1, v2}, Ljuo;-><init>(I)V

    .line 31
    .line 32
    .line 33
    iput-object v1, p0, Lkns;->c:Ljava/lang/Runnable;

    .line 34
    .line 35
    iget-object v1, p0, Lkns;->g:Lkon;

    .line 36
    .line 37
    const/4 v2, 0x1

    .line 38
    const/4 v3, 0x0

    .line 39
    if-nez v1, :cond_6

    .line 40
    .line 41
    const-string v1, "LanguageIndicator is null [SDG] [UD]"

    .line 42
    .line 43
    if-eqz p3, :cond_4

    .line 44
    .line 45
    sget-object p3, Lkol;->a:Lxhg;

    .line 46
    .line 47
    const p3, 0x7f0e0045

    .line 48
    .line 49
    .line 50
    invoke-interface {p2, p1, p3}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    const-string p3, "createAnimatedController"

    .line 55
    .line 56
    const-string v4, "com/google/android/apps/inputmethod/libs/universaldictation/ui/languageindicator/AnimatedLanguageIndicatorController"

    .line 57
    .line 58
    const-string v5, "AnimatedLanguageIndicatorController.java"

    .line 59
    .line 60
    if-nez p1, :cond_0

    .line 61
    .line 62
    sget-object p1, Lkol;->a:Lxhg;

    .line 63
    .line 64
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    check-cast p1, Lxhd;

    .line 69
    .line 70
    const/16 p2, 0x73

    .line 71
    .line 72
    invoke-interface {p1, v4, p3, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    check-cast p1, Lxhd;

    .line 77
    .line 78
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    sget-object p1, Lkon;->d:Lkon;

    .line 82
    .line 83
    goto/16 :goto_1

    .line 84
    .line 85
    :cond_0
    const v1, 0x7f0b05fb

    .line 86
    .line 87
    .line 88
    invoke-virtual {p1, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    check-cast v1, Lcom/airbnb/lottie/LottieAnimationView;

    .line 93
    .line 94
    if-nez v1, :cond_1

    .line 95
    .line 96
    sget-object p1, Lkol;->a:Lxhg;

    .line 97
    .line 98
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    check-cast p1, Lxhd;

    .line 103
    .line 104
    const/16 p2, 0x79

    .line 105
    .line 106
    invoke-interface {p1, v4, p3, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    check-cast p1, Lxhd;

    .line 111
    .line 112
    const-string p2, "Lottie animation view is null [SDG] [UD]"

    .line 113
    .line 114
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    sget-object p1, Lkon;->d:Lkon;

    .line 118
    .line 119
    goto/16 :goto_1

    .line 120
    .line 121
    :cond_1
    const p3, 0x7f0b05fd

    .line 122
    .line 123
    .line 124
    invoke-virtual {p1, p3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    check-cast v4, Landroid/widget/TextView;

    .line 129
    .line 130
    const v5, 0x7f130069

    .line 131
    .line 132
    .line 133
    invoke-virtual {v1, v5}, Lcom/airbnb/lottie/LottieAnimationView;->h(I)V

    .line 134
    .line 135
    .line 136
    new-instance v5, Lacjv;

    .line 137
    .line 138
    const/4 v6, 0x0

    .line 139
    invoke-direct {v5, v4, v6}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 140
    .line 141
    .line 142
    iget-object v4, v1, Lcom/airbnb/lottie/LottieAnimationView;->c:Lden;

    .line 143
    .line 144
    iput-object v5, v4, Lden;->u:Lacjv;

    .line 145
    .line 146
    iget-object v4, v4, Lden;->h:Ldgq;

    .line 147
    .line 148
    if-eqz v4, :cond_2

    .line 149
    .line 150
    iput-object v5, v4, Ldgq;->f:Lacjv;

    .line 151
    .line 152
    :cond_2
    invoke-static {p1, p3}, Lkol;->a(Landroid/view/View;I)I

    .line 153
    .line 154
    .line 155
    move-result p3

    .line 156
    const v4, 0x7f0b05fc

    .line 157
    .line 158
    .line 159
    invoke-static {p1, v4}, Lkol;->a(Landroid/view/View;I)I

    .line 160
    .line 161
    .line 162
    move-result v4

    .line 163
    const-string v5, "Chip"

    .line 164
    .line 165
    invoke-static {v1, v5, v4}, Lkol;->b(Lcom/airbnb/lottie/LottieAnimationView;Ljava/lang/String;I)V

    .line 166
    .line 167
    .line 168
    sget-object v4, Lkol;->b:Lwyx;

    .line 169
    .line 170
    move-object v5, v4

    .line 171
    check-cast v5, Lxed;

    .line 172
    .line 173
    iget v5, v5, Lxed;->d:I

    .line 174
    .line 175
    move v6, v3

    .line 176
    :goto_0
    if-ge v6, v5, :cond_3

    .line 177
    .line 178
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object v7

    .line 182
    check-cast v7, Ljava/lang/String;

    .line 183
    .line 184
    invoke-static {v1, v7, p3}, Lkol;->b(Lcom/airbnb/lottie/LottieAnimationView;Ljava/lang/String;I)V

    .line 185
    .line 186
    .line 187
    add-int/lit8 v6, v6, 0x1

    .line 188
    .line 189
    goto :goto_0

    .line 190
    :cond_3
    new-instance v4, Ldgw;

    .line 191
    .line 192
    const-string v5, "**"

    .line 193
    .line 194
    filled-new-array {v5}, [Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v5

    .line 198
    invoke-direct {v4, v5}, Ldgw;-><init>([Ljava/lang/String;)V

    .line 199
    .line 200
    .line 201
    sget-object v5, Ldes;->a:Ljava/lang/Integer;

    .line 202
    .line 203
    new-instance v6, Lkoj;

    .line 204
    .line 205
    invoke-direct {v6, p3, v2}, Lkoj;-><init>(II)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {v1, v4, v5, v6}, Lcom/airbnb/lottie/LottieAnimationView;->c(Ldgw;Ljava/lang/Object;Ldks;)V

    .line 209
    .line 210
    .line 211
    new-instance p3, Lkol;

    .line 212
    .line 213
    invoke-direct {p3, p2, p1, v1}, Lkol;-><init>(Lqxf;Landroid/view/View;Lcom/airbnb/lottie/LottieAnimationView;)V

    .line 214
    .line 215
    .line 216
    goto :goto_2

    .line 217
    :cond_4
    const p3, 0x7f0e06dd

    .line 218
    .line 219
    .line 220
    invoke-interface {p2, p1, p3}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 221
    .line 222
    .line 223
    move-result-object p1

    .line 224
    if-nez p1, :cond_5

    .line 225
    .line 226
    sget-object p1, Lkoo;->a:Lxhg;

    .line 227
    .line 228
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 229
    .line 230
    .line 231
    move-result-object p1

    .line 232
    check-cast p1, Lxhd;

    .line 233
    .line 234
    const/16 p2, 0x17

    .line 235
    .line 236
    const-string p3, "SimpleLanguageIndicatorController.java"

    .line 237
    .line 238
    const-string v4, "com/google/android/apps/inputmethod/libs/universaldictation/ui/languageindicator/SimpleLanguageIndicatorController"

    .line 239
    .line 240
    const-string v5, "createSimpleController"

    .line 241
    .line 242
    invoke-interface {p1, v4, v5, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 243
    .line 244
    .line 245
    move-result-object p1

    .line 246
    check-cast p1, Lxhd;

    .line 247
    .line 248
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    sget-object p1, Lkon;->d:Lkon;

    .line 252
    .line 253
    :goto_1
    move-object v1, p1

    .line 254
    goto :goto_3

    .line 255
    :cond_5
    new-instance p3, Lkoo;

    .line 256
    .line 257
    invoke-direct {p3, p2, p1}, Lkoo;-><init>(Lqxf;Landroid/view/View;)V

    .line 258
    .line 259
    .line 260
    :goto_2
    move-object v1, p3

    .line 261
    :goto_3
    iput-object v1, p0, Lkns;->g:Lkon;

    .line 262
    .line 263
    :cond_6
    iget-boolean p1, p0, Lkns;->b:Z

    .line 264
    .line 265
    if-eqz p1, :cond_7

    .line 266
    .line 267
    invoke-virtual {p0}, Lkns;->h()Z

    .line 268
    .line 269
    .line 270
    move-result p0

    .line 271
    if-nez p0, :cond_8

    .line 272
    .line 273
    :cond_7
    move v2, v3

    .line 274
    :cond_8
    invoke-interface {v1, v0, p4, p5, v2}, Lkon;->g(Landroid/view/View;Ljava/lang/String;ZZ)V

    .line 275
    .line 276
    .line 277
    goto :goto_4

    .line 278
    :cond_9
    new-instance v0, Lknq;

    .line 279
    .line 280
    move-object v1, p0

    .line 281
    move-object v2, p1

    .line 282
    move-object v3, p2

    .line 283
    move v4, p3

    .line 284
    move-object v5, p4

    .line 285
    move v6, p5

    .line 286
    invoke-direct/range {v0 .. v6}, Lknq;-><init>(Lkns;Landroid/content/Context;Lqxf;ZLjava/lang/String;Z)V

    .line 287
    .line 288
    .line 289
    iput-object v0, v1, Lkns;->c:Ljava/lang/Runnable;

    .line 290
    .line 291
    :cond_a
    :goto_4
    return-void
.end method

.method final e(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkns;->a:Lkou;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lkou;->g(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method final f(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkns;->a:Lkou;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lkou;->e(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method final g(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkns;->a:Lkou;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lkou;->h(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final h()Z
    .locals 1

    .line 1
    iget p0, p0, Lkns;->h:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    :cond_0
    return v0
.end method

.method final i(Landroid/content/Context;III)V
    .locals 4

    .line 1
    iget v0, p0, Lkns;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-ne p2, v2, :cond_0

    .line 6
    .line 7
    move v3, v2

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    move v3, v1

    .line 10
    :goto_0
    if-ne v0, p2, :cond_1

    .line 11
    .line 12
    iget-object v0, p0, Lkns;->a:Lkou;

    .line 13
    .line 14
    if-nez v0, :cond_3

    .line 15
    .line 16
    :cond_1
    if-eqz v3, :cond_2

    .line 17
    .line 18
    new-instance v0, Lkoy;

    .line 19
    .line 20
    invoke-direct {v0}, Lkoy;-><init>()V

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_2
    new-instance v0, Lkov;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    :goto_1
    iput-object v0, p0, Lkns;->a:Lkou;

    .line 30
    .line 31
    iput p2, p0, Lkns;->h:I

    .line 32
    .line 33
    :cond_3
    iput-boolean v2, p0, Lkns;->d:Z

    .line 34
    .line 35
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    invoke-static {p2, v3}, Lvki;->aJ(Lmuy;Z)V

    .line 40
    .line 41
    .line 42
    invoke-static {p2}, Lvki;->aK(Lmuy;)V

    .line 43
    .line 44
    .line 45
    const-string v0, "mic_animation"

    .line 46
    .line 47
    invoke-virtual {p2, v0}, Lmuy;->l(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    const v0, 0x7f0805bf

    .line 51
    .line 52
    .line 53
    invoke-virtual {p2, v0}, Lmuy;->i(I)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p2}, Lmuy;->m()V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p2, p4}, Lmuy;->h(I)V

    .line 60
    .line 61
    .line 62
    new-instance p4, Lknr;

    .line 63
    .line 64
    invoke-direct {p4, p0, p1, v1}, Lknr;-><init>(Lkns;Landroid/content/Context;I)V

    .line 65
    .line 66
    .line 67
    iput-object p4, p2, Lmuy;->i:Lmvc;

    .line 68
    .line 69
    const p1, 0x7f0e071a

    .line 70
    .line 71
    .line 72
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    const-string p4, "layout"

    .line 77
    .line 78
    invoke-virtual {p2, p4, p1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    new-instance p1, Lgnx;

    .line 82
    .line 83
    const/4 p4, 0x3

    .line 84
    invoke-direct {p1, p0, p4}, Lgnx;-><init>(Ljava/lang/Object;I)V

    .line 85
    .line 86
    .line 87
    iput-object p1, p2, Lmuy;->g:Lmvb;

    .line 88
    .line 89
    new-instance p1, Lgny;

    .line 90
    .line 91
    invoke-direct {p1, p0, p4}, Lgny;-><init>(Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    iput-object p1, p2, Lmuy;->h:Lmva;

    .line 95
    .line 96
    invoke-virtual {p2}, Lmuy;->a()Lmvd;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    invoke-static {p3, p0}, Lmvp;->a(ILmvd;)V

    .line 101
    .line 102
    .line 103
    sget-object p0, Lsex;->a:Ljava/util/EnumSet;

    .line 104
    .line 105
    sget-object p0, Lsew;->d:Lsew;

    .line 106
    .line 107
    invoke-static {p0}, Lqev;->N(Lsew;)V

    .line 108
    .line 109
    .line 110
    sget-object p0, Lsmx;->b:Lqpc;

    .line 111
    .line 112
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 113
    .line 114
    .line 115
    return-void
.end method
