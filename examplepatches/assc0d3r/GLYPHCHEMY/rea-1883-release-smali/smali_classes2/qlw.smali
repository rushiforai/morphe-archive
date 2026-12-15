.class public final Lqlw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lj$/time/Duration;


# instance fields
.field public final b:Lqlv;

.field public c:Landroid/animation/AnimatorSet;

.field public d:F

.field public e:F

.field public f:I

.field public g:I

.field public h:Landroid/graphics/Typeface;

.field public i:Landroid/graphics/Typeface;

.field public j:F

.field public k:F

.field public l:F

.field public m:F

.field public n:F

.field public o:F

.field public p:F


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x12c

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqlw;->a:Lj$/time/Duration;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqlv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqlw;->b:Lqlv;

    .line 5
    .line 6
    return-void
.end method

.method public static b(Landroid/widget/TextView;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/widget/TextView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Landroid/widget/FrameLayout$LayoutParams;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    iget p0, p0, Landroid/widget/FrameLayout$LayoutParams;->gravity:I

    .line 10
    .line 11
    and-int/lit8 p0, p0, 0x7

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    if-eq p0, v0, :cond_1

    .line 15
    .line 16
    :cond_0
    const/4 v0, 0x0

    .line 17
    :cond_1
    return v0
.end method


# virtual methods
.method public final a()V
    .locals 11

    .line 1
    iget-object v0, p0, Lqlw;->c:Landroid/animation/AnimatorSet;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/animation/AnimatorSet;->end()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lqlw;->c:Landroid/animation/AnimatorSet;

    .line 10
    .line 11
    iget-object v1, p0, Lqlw;->b:Lqlv;

    .line 12
    .line 13
    check-cast v1, Lqmf;

    .line 14
    .line 15
    iget-object v1, v1, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 16
    .line 17
    if-eqz v1, :cond_2

    .line 18
    .line 19
    invoke-virtual {v1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    const v3, 0x7f0b05e9

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    check-cast v3, Landroid/widget/TextView;

    .line 31
    .line 32
    const v4, 0x7f0b05f0

    .line 33
    .line 34
    .line 35
    invoke-virtual {v1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Landroid/widget/TextView;

    .line 40
    .line 41
    if-eqz v3, :cond_1

    .line 42
    .line 43
    if-eqz v4, :cond_1

    .line 44
    .line 45
    invoke-static {v4}, Lqlw;->b(Landroid/widget/TextView;)Z

    .line 46
    .line 47
    .line 48
    move-result v5

    .line 49
    const/4 v6, 0x3

    .line 50
    const v7, 0x7f020051

    .line 51
    .line 52
    .line 53
    const/4 v8, 0x2

    .line 54
    const/4 v9, 0x1

    .line 55
    const/4 v10, 0x0

    .line 56
    if-eqz v5, :cond_0

    .line 57
    .line 58
    invoke-static {v2, v7}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-virtual {v0, v3}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    new-instance v1, Landroid/animation/AnimatorSet;

    .line 66
    .line 67
    invoke-direct {v1}, Landroid/animation/AnimatorSet;-><init>()V

    .line 68
    .line 69
    .line 70
    const/4 v2, 0x6

    .line 71
    new-array v2, v2, [Landroid/animation/Animator;

    .line 72
    .line 73
    aput-object v0, v2, v10

    .line 74
    .line 75
    iget v0, p0, Lqlw;->f:I

    .line 76
    .line 77
    iget v3, p0, Lqlw;->g:I

    .line 78
    .line 79
    filled-new-array {v0, v3}, [I

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    const-string v3, "textColor"

    .line 84
    .line 85
    invoke-static {v4, v3, v0}, Landroid/animation/ObjectAnimator;->ofArgb(Ljava/lang/Object;Ljava/lang/String;[I)Landroid/animation/ObjectAnimator;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    aput-object v0, v2, v9

    .line 90
    .line 91
    iget v0, p0, Lqlw;->l:F

    .line 92
    .line 93
    iget v3, p0, Lqlw;->j:F

    .line 94
    .line 95
    new-array v5, v8, [F

    .line 96
    .line 97
    aput v0, v5, v10

    .line 98
    .line 99
    aput v3, v5, v9

    .line 100
    .line 101
    const-string v0, "scaleX"

    .line 102
    .line 103
    invoke-static {v4, v0, v5}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    aput-object v0, v2, v8

    .line 108
    .line 109
    iget v0, p0, Lqlw;->m:F

    .line 110
    .line 111
    iget v3, p0, Lqlw;->k:F

    .line 112
    .line 113
    new-array v5, v8, [F

    .line 114
    .line 115
    aput v0, v5, v10

    .line 116
    .line 117
    aput v3, v5, v9

    .line 118
    .line 119
    const-string v0, "scaleY"

    .line 120
    .line 121
    invoke-static {v4, v0, v5}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    aput-object v0, v2, v6

    .line 126
    .line 127
    iget v0, p0, Lqlw;->n:F

    .line 128
    .line 129
    new-array v3, v8, [F

    .line 130
    .line 131
    aput v0, v3, v10

    .line 132
    .line 133
    const/4 v0, 0x0

    .line 134
    aput v0, v3, v9

    .line 135
    .line 136
    const-string v5, "translationX"

    .line 137
    .line 138
    invoke-static {v4, v5, v3}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 139
    .line 140
    .line 141
    move-result-object v3

    .line 142
    const/4 v5, 0x4

    .line 143
    aput-object v3, v2, v5

    .line 144
    .line 145
    iget v3, p0, Lqlw;->o:F

    .line 146
    .line 147
    new-array v5, v8, [F

    .line 148
    .line 149
    aput v3, v5, v10

    .line 150
    .line 151
    aput v0, v5, v9

    .line 152
    .line 153
    const-string v0, "translationY"

    .line 154
    .line 155
    invoke-static {v4, v0, v5}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    const/4 v3, 0x5

    .line 160
    aput-object v0, v2, v3

    .line 161
    .line 162
    invoke-virtual {v1, v2}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 163
    .line 164
    .line 165
    sget-object v0, Lqlw;->a:Lj$/time/Duration;

    .line 166
    .line 167
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 168
    .line 169
    .line 170
    move-result-wide v2

    .line 171
    invoke-virtual {v1, v2, v3}, Landroid/animation/AnimatorSet;->setDuration(J)Landroid/animation/AnimatorSet;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    invoke-static {}, La;->af()Landroid/animation/TimeInterpolator;

    .line 176
    .line 177
    .line 178
    move-result-object v2

    .line 179
    invoke-virtual {v0, v2}, Landroid/animation/AnimatorSet;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 180
    .line 181
    .line 182
    new-instance v0, Lqlu;

    .line 183
    .line 184
    invoke-direct {v0, p0, v4}, Lqlu;-><init>(Lqlw;Landroid/widget/TextView;)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v1, v0}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 188
    .line 189
    .line 190
    move-object v0, v1

    .line 191
    goto :goto_0

    .line 192
    :cond_0
    const v5, 0x7f0b05f7

    .line 193
    .line 194
    .line 195
    invoke-virtual {v1, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 196
    .line 197
    .line 198
    move-result-object v1

    .line 199
    check-cast v1, Landroid/widget/TextView;

    .line 200
    .line 201
    if-eqz v1, :cond_1

    .line 202
    .line 203
    invoke-static {v2, v7}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    invoke-virtual {v0, v3}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 208
    .line 209
    .line 210
    new-array v3, v6, [Landroid/animation/Animator;

    .line 211
    .line 212
    aput-object v0, v3, v10

    .line 213
    .line 214
    const v0, 0x7f020015

    .line 215
    .line 216
    .line 217
    invoke-static {v2, v0}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    invoke-virtual {v0, v4}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 222
    .line 223
    .line 224
    aput-object v0, v3, v9

    .line 225
    .line 226
    const v0, 0x7f02005c

    .line 227
    .line 228
    .line 229
    invoke-static {v2, v0}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    invoke-virtual {v0, v1}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 234
    .line 235
    .line 236
    aput-object v0, v3, v8

    .line 237
    .line 238
    new-instance v0, Landroid/animation/AnimatorSet;

    .line 239
    .line 240
    invoke-direct {v0}, Landroid/animation/AnimatorSet;-><init>()V

    .line 241
    .line 242
    .line 243
    invoke-virtual {v0, v3}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 244
    .line 245
    .line 246
    sget-object v1, Lqlw;->a:Lj$/time/Duration;

    .line 247
    .line 248
    invoke-virtual {v1}, Lj$/time/Duration;->toMillis()J

    .line 249
    .line 250
    .line 251
    move-result-wide v1

    .line 252
    invoke-virtual {v0, v1, v2}, Landroid/animation/AnimatorSet;->setDuration(J)Landroid/animation/AnimatorSet;

    .line 253
    .line 254
    .line 255
    :cond_1
    :goto_0
    if-eqz v0, :cond_2

    .line 256
    .line 257
    invoke-virtual {v0}, Landroid/animation/AnimatorSet;->start()V

    .line 258
    .line 259
    .line 260
    const/high16 v1, 0x3f800000    # 1.0f

    .line 261
    .line 262
    iget p0, p0, Lqlw;->p:F

    .line 263
    .line 264
    sub-float/2addr v1, p0

    .line 265
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/animation/AnimatorSet;)J

    .line 266
    .line 267
    .line 268
    move-result-wide v2

    .line 269
    long-to-float p0, v2

    .line 270
    mul-float/2addr v1, p0

    .line 271
    float-to-long v1, v1

    .line 272
    invoke-static {v0, v1, v2}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/animation/AnimatorSet;J)V

    .line 273
    .line 274
    .line 275
    :cond_2
    return-void
.end method

.method public final c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqlw;->c:Landroid/animation/AnimatorSet;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/animation/AnimatorSet;->isRunning()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method
