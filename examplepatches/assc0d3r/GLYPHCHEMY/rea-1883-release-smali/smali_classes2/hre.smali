.class public final Lhre;
.super Lku;
.source "PG"


# static fields
.field public static final synthetic G:I


# instance fields
.field public final A:I

.field public final B:I

.field public final C:Landroid/content/Context;

.field public D:Z

.field public final synthetic E:Lhrf;

.field public final F:Lhsl;

.field private final H:Landroid/widget/TextView;

.field private final I:Landroid/widget/TextView;

.field private final J:Landroid/view/View;

.field private K:Z

.field public final s:Landroid/view/View;

.field public final t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

.field public final u:Lhxx;

.field public final v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

.field public final w:Lcom/google/android/material/button/MaterialButton;

.field public final x:Landroid/view/View;

.field public final y:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

.field public final z:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;


# direct methods
.method public constructor <init>(Lhrf;Landroid/view/View;)V
    .locals 6

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhre;->E:Lhrf;

    .line 5
    .line 6
    invoke-direct {p0, p2}, Lku;-><init>(Landroid/view/View;)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lhre;->a:Landroid/view/View;

    .line 10
    .line 11
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 12
    .line 13
    const v2, 0x7f0b0697

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v2, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lhre;->a:Landroid/view/View;

    .line 20
    .line 21
    const v3, 0x7f0b0699

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, v3, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Lhre;->a:Landroid/view/View;

    .line 28
    .line 29
    const v4, 0x7f0b2a93

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    iput-object v0, p0, Lhre;->s:Landroid/view/View;

    .line 37
    .line 38
    invoke-virtual {v0, v2, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v0, v3, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    const v0, 0x7f0b078e

    .line 45
    .line 46
    .line 47
    invoke-virtual {p2, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 52
    .line 53
    iput-object v0, p0, Lhre;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 54
    .line 55
    const v4, 0x7f0b042e

    .line 56
    .line 57
    .line 58
    invoke-virtual {p2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    check-cast v4, Lhxx;

    .line 63
    .line 64
    iput-object v4, p0, Lhre;->u:Lhxx;

    .line 65
    .line 66
    const v4, 0x7f0b043c

    .line 67
    .line 68
    .line 69
    invoke-virtual {p2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    check-cast v4, Landroid/widget/TextView;

    .line 74
    .line 75
    iput-object v4, p0, Lhre;->H:Landroid/widget/TextView;

    .line 76
    .line 77
    const v4, 0x7f0b043b

    .line 78
    .line 79
    .line 80
    invoke-virtual {p2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    check-cast v4, Landroid/widget/TextView;

    .line 85
    .line 86
    iput-object v4, p0, Lhre;->I:Landroid/widget/TextView;

    .line 87
    .line 88
    const v4, 0x7f0b2a92

    .line 89
    .line 90
    .line 91
    invoke-virtual {p2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    check-cast v4, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 96
    .line 97
    iput-object v4, p0, Lhre;->v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 98
    .line 99
    const v4, 0x7f0b0461

    .line 100
    .line 101
    .line 102
    invoke-virtual {p2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    check-cast v4, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 107
    .line 108
    iput-object v4, p0, Lhre;->y:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 109
    .line 110
    const v4, 0x7f0b0460

    .line 111
    .line 112
    .line 113
    invoke-virtual {p2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    check-cast v4, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 118
    .line 119
    iput-object v4, p0, Lhre;->z:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 120
    .line 121
    new-instance v4, Lhsl;

    .line 122
    .line 123
    invoke-direct {v4, p1, p2}, Lhsl;-><init>(Lhrf;Landroid/view/View;)V

    .line 124
    .line 125
    .line 126
    iput-object v4, p0, Lhre;->F:Lhsl;

    .line 127
    .line 128
    const v4, 0x7f0b2a8d

    .line 129
    .line 130
    .line 131
    invoke-virtual {p2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 132
    .line 133
    .line 134
    move-result-object v4

    .line 135
    iput-object v4, p0, Lhre;->J:Landroid/view/View;

    .line 136
    .line 137
    invoke-virtual {v4, v2, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v4, v3, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    const v1, 0x7f0b07da

    .line 144
    .line 145
    .line 146
    invoke-virtual {p2, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 147
    .line 148
    .line 149
    move-result-object v1

    .line 150
    iput-object v1, p0, Lhre;->x:Landroid/view/View;

    .line 151
    .line 152
    const v1, 0x7f0b0458

    .line 153
    .line 154
    .line 155
    invoke-virtual {p2, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    check-cast v1, Lcom/google/android/material/button/MaterialButton;

    .line 160
    .line 161
    iput-object v1, p0, Lhre;->w:Lcom/google/android/material/button/MaterialButton;

    .line 162
    .line 163
    const v1, 0x7f0b042f

    .line 164
    .line 165
    .line 166
    invoke-virtual {p2, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    check-cast v1, Landroid/widget/TextView;

    .line 171
    .line 172
    iget-object v2, p0, Lhre;->a:Landroid/view/View;

    .line 173
    .line 174
    invoke-virtual {v2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 175
    .line 176
    .line 177
    move-result-object v2

    .line 178
    iput-object v2, p0, Lhre;->C:Landroid/content/Context;

    .line 179
    .line 180
    iget-boolean v2, p1, Lhrf;->e:Z

    .line 181
    .line 182
    if-eqz v2, :cond_0

    .line 183
    .line 184
    const v2, 0x7f0b2a6f

    .line 185
    .line 186
    .line 187
    invoke-virtual {p2, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 188
    .line 189
    .line 190
    move-result-object v2

    .line 191
    check-cast v2, Landroid/widget/TextView;

    .line 192
    .line 193
    invoke-virtual {v2}, Landroid/widget/TextView;->getCurrentHintTextColor()I

    .line 194
    .line 195
    .line 196
    move-result v2

    .line 197
    iput v2, p0, Lhre;->A:I

    .line 198
    .line 199
    goto :goto_0

    .line 200
    :cond_0
    invoke-virtual {v1}, Landroid/widget/TextView;->getCurrentHintTextColor()I

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    iput v2, p0, Lhre;->A:I

    .line 205
    .line 206
    :goto_0
    iget-boolean v3, p1, Lhrf;->r:Z

    .line 207
    .line 208
    const/4 v4, 0x0

    .line 209
    if-eqz v3, :cond_1

    .line 210
    .line 211
    invoke-virtual {v0, v4}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->setVerticalScrollBarEnabled(Z)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v0, v4}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->setScrollBarSize(I)V

    .line 215
    .line 216
    .line 217
    invoke-virtual {v0, v4}, Landroidx/core/widget/NestedScrollView;->setNestedScrollingEnabled(Z)V

    .line 218
    .line 219
    .line 220
    new-instance v3, Ldtb;

    .line 221
    .line 222
    const/4 v5, 0x6

    .line 223
    invoke-direct {v3, v5}, Ldtb;-><init>(I)V

    .line 224
    .line 225
    .line 226
    invoke-virtual {v0, v3}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 227
    .line 228
    .line 229
    new-instance v3, Lhra;

    .line 230
    .line 231
    invoke-direct {v3, p1}, Lhra;-><init>(Lhrf;)V

    .line 232
    .line 233
    .line 234
    invoke-virtual {v0, v3}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->setOnGenericMotionListener(Landroid/view/View$OnGenericMotionListener;)V

    .line 235
    .line 236
    .line 237
    :cond_1
    invoke-virtual {v1}, Landroid/widget/TextView;->getCurrentTextColor()I

    .line 238
    .line 239
    .line 240
    move-result p1

    .line 241
    iput p1, p0, Lhre;->B:I

    .line 242
    .line 243
    invoke-static {p2}, Lhre;->N(Landroid/view/View;)Landroid/graphics/drawable/GradientDrawable;

    .line 244
    .line 245
    .line 246
    move-result-object p1

    .line 247
    invoke-virtual {p1, v2}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    .line 248
    .line 249
    .line 250
    invoke-virtual {p0, v4}, Lhre;->K(Z)V

    .line 251
    .line 252
    .line 253
    return-void
.end method

.method private static N(Landroid/view/View;)Landroid/graphics/drawable/GradientDrawable;
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Landroid/graphics/drawable/RippleDrawable;

    .line 6
    .line 7
    const/high16 v0, 0x1020000

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Landroid/graphics/drawable/RippleDrawable;->findDrawableByLayerId(I)Landroid/graphics/drawable/Drawable;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Landroid/graphics/drawable/GradientDrawable;

    .line 14
    .line 15
    return-object p0
.end method

.method private final O(Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Lhre;->x:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    const v1, 0x7f0b07dc

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    check-cast v1, Landroid/widget/TextView;

    .line 13
    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    const v2, 0x7f14170a

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const v2, 0x7f14170b

    .line 23
    .line 24
    .line 25
    :goto_0
    invoke-static {v1, v2}, Ltrw;->A(Landroid/widget/TextView;I)V

    .line 26
    .line 27
    .line 28
    :cond_1
    const v1, 0x7f0b07db

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Landroid/widget/ImageView;

    .line 36
    .line 37
    const/4 v1, 0x1

    .line 38
    if-eqz v0, :cond_3

    .line 39
    .line 40
    if-eq v1, p1, :cond_2

    .line 41
    .line 42
    const p1, 0x7f08047b

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_2
    const p1, 0x7f08047f

    .line 47
    .line 48
    .line 49
    :goto_1
    invoke-virtual {v0, p1}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 50
    .line 51
    .line 52
    :cond_3
    iget-object p1, p0, Lhre;->a:Landroid/view/View;

    .line 53
    .line 54
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    if-eqz v0, :cond_6

    .line 59
    .line 60
    iget-boolean v2, p0, Lhre;->K:Z

    .line 61
    .line 62
    if-eqz v2, :cond_4

    .line 63
    .line 64
    const/4 p0, -0x2

    .line 65
    goto :goto_2

    .line 66
    :cond_4
    iget-object v2, p0, Lhre;->E:Lhrf;

    .line 67
    .line 68
    invoke-virtual {v2}, Lhrf;->gJ()I

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-le v2, v1, :cond_5

    .line 73
    .line 74
    iget-object p0, p0, Lhre;->C:Landroid/content/Context;

    .line 75
    .line 76
    const v1, 0x7f040342

    .line 77
    .line 78
    .line 79
    const/4 v2, 0x0

    .line 80
    invoke-static {p0, v1, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 81
    .line 82
    .line 83
    move-result p0

    .line 84
    goto :goto_2

    .line 85
    :cond_5
    const/4 p0, -0x1

    .line 86
    :goto_2
    iput p0, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 87
    .line 88
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 89
    .line 90
    .line 91
    :cond_6
    return-void
.end method


# virtual methods
.method public final F(I)V
    .locals 7

    .line 1
    iget-object v0, p0, Lhre;->E:Lhrf;

    .line 2
    .line 3
    iget-boolean v4, v0, Lhrf;->q:Z

    .line 4
    .line 5
    iget-object v1, v0, Lhrf;->u:Lhsa;

    .line 6
    .line 7
    iget-object v5, v1, Lhsa;->z:Lhxt;

    .line 8
    .line 9
    new-instance v6, Lhrc;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-direct {v6, p0, v1}, Lhrc;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    iget-object v1, v0, Lhrf;->j:Lhyc;

    .line 16
    .line 17
    iget-object v2, p0, Lhre;->w:Lcom/google/android/material/button/MaterialButton;

    .line 18
    .line 19
    move v3, p1

    .line 20
    invoke-virtual/range {v1 .. v6}, Lhyc;->b(Landroid/view/View;IZLhxt;Ljava/lang/Runnable;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final G(Lhpq;I)V
    .locals 12

    .line 1
    iget-object v0, p0, Lhre;->s:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-static {v0, v2}, Lhpo;->d(Landroid/view/View;I)V

    .line 9
    .line 10
    .line 11
    iget-object v3, p0, Lhre;->F:Lhsl;

    .line 12
    .line 13
    iget-object v3, v3, Lhsl;->a:Landroid/view/View;

    .line 14
    .line 15
    const/16 v4, 0x8

    .line 16
    .line 17
    invoke-static {v3, v4}, Lhpo;->d(Landroid/view/View;I)V

    .line 18
    .line 19
    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    iget-object v1, p0, Lhre;->u:Lhxx;

    .line 23
    .line 24
    instance-of v3, v1, Landroid/view/View;

    .line 25
    .line 26
    if-eqz v3, :cond_0

    .line 27
    .line 28
    move-object v3, v1

    .line 29
    check-cast v3, Landroid/view/View;

    .line 30
    .line 31
    invoke-interface {v1}, Lhxx;->getText()Ljava/lang/CharSequence;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-nez v1, :cond_0

    .line 40
    .line 41
    const/16 v1, 0x800

    .line 42
    .line 43
    invoke-virtual {v3, v1}, Landroid/view/View;->sendAccessibilityEvent(I)V

    .line 44
    .line 45
    .line 46
    :cond_0
    iget-object v1, p0, Lhre;->u:Lhxx;

    .line 47
    .line 48
    invoke-interface {v1}, Lhxx;->getText()Ljava/lang/CharSequence;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    invoke-static {v0, v3}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 53
    .line 54
    .line 55
    iget-object v3, p1, Lhpq;->i:Lhpp;

    .line 56
    .line 57
    sget-object v5, Lhpp;->b:Lhpp;

    .line 58
    .line 59
    const/4 v6, 0x0

    .line 60
    const/4 v7, 0x1

    .line 61
    if-ne v3, v5, :cond_1

    .line 62
    .line 63
    move-object v5, v6

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    new-instance v5, Lhrb;

    .line 66
    .line 67
    invoke-direct {v5, p0, p1, v7}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 68
    .line 69
    .line 70
    :goto_0
    iput-boolean v2, p0, Lhre;->K:Z

    .line 71
    .line 72
    invoke-virtual {v0, v5}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 73
    .line 74
    .line 75
    invoke-interface {v1, v5}, Lhxx;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 76
    .line 77
    .line 78
    if-nez v5, :cond_2

    .line 79
    .line 80
    invoke-virtual {v0, v2}, Landroid/view/View;->setClickable(Z)V

    .line 81
    .line 82
    .line 83
    instance-of v0, v1, Landroid/view/View;

    .line 84
    .line 85
    if-eqz v0, :cond_2

    .line 86
    .line 87
    move-object v0, v1

    .line 88
    check-cast v0, Landroid/view/View;

    .line 89
    .line 90
    invoke-virtual {v0, v2}, Landroid/view/View;->setClickable(Z)V

    .line 91
    .line 92
    .line 93
    :cond_2
    invoke-virtual {p0, v2}, Lhre;->M(Z)V

    .line 94
    .line 95
    .line 96
    sget-object v0, Loum;->F:Lomh;

    .line 97
    .line 98
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Ljava/lang/Boolean;

    .line 103
    .line 104
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-eqz v0, :cond_7

    .line 109
    .line 110
    iget-object v0, p0, Lhre;->H:Landroid/widget/TextView;

    .line 111
    .line 112
    if-eqz v0, :cond_7

    .line 113
    .line 114
    iget-object v5, p1, Lhpq;->h:Lovr;

    .line 115
    .line 116
    sget-object v8, Lovr;->d:Lovr;

    .line 117
    .line 118
    if-eq v5, v8, :cond_3

    .line 119
    .line 120
    sget-object v8, Lovr;->e:Lovr;

    .line 121
    .line 122
    if-eq v5, v8, :cond_3

    .line 123
    .line 124
    move v5, v2

    .line 125
    goto :goto_1

    .line 126
    :cond_3
    move v5, v7

    .line 127
    :goto_1
    if-eq v7, v5, :cond_4

    .line 128
    .line 129
    move v8, v4

    .line 130
    goto :goto_2

    .line 131
    :cond_4
    move v8, v2

    .line 132
    :goto_2
    invoke-virtual {v0, v8}, Landroid/widget/TextView;->setVisibility(I)V

    .line 133
    .line 134
    .line 135
    if-eqz v5, :cond_7

    .line 136
    .line 137
    iget-object v5, p1, Lhpq;->g:Lovu;

    .line 138
    .line 139
    sget-object v8, Lovu;->c:Lovu;

    .line 140
    .line 141
    if-ne v5, v8, :cond_5

    .line 142
    .line 143
    const v5, 0x7f140548

    .line 144
    .line 145
    .line 146
    invoke-virtual {v0, v5}, Landroid/widget/TextView;->setText(I)V

    .line 147
    .line 148
    .line 149
    goto :goto_3

    .line 150
    :cond_5
    sget-object v8, Lovu;->d:Lovu;

    .line 151
    .line 152
    if-ne v5, v8, :cond_6

    .line 153
    .line 154
    const v5, 0x7f140549

    .line 155
    .line 156
    .line 157
    invoke-virtual {v0, v5}, Landroid/widget/TextView;->setText(I)V

    .line 158
    .line 159
    .line 160
    goto :goto_3

    .line 161
    :cond_6
    const v5, 0x7f14054a

    .line 162
    .line 163
    .line 164
    invoke-virtual {v0, v5}, Landroid/widget/TextView;->setText(I)V

    .line 165
    .line 166
    .line 167
    :cond_7
    :goto_3
    iget-object v0, p0, Lhre;->I:Landroid/widget/TextView;

    .line 168
    .line 169
    if-eqz v0, :cond_9

    .line 170
    .line 171
    iget-boolean v5, p1, Lhpq;->j:Z

    .line 172
    .line 173
    if-eqz v5, :cond_8

    .line 174
    .line 175
    sget-object v5, Loum;->E:Lomh;

    .line 176
    .line 177
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v5

    .line 181
    check-cast v5, Ljava/lang/Boolean;

    .line 182
    .line 183
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 184
    .line 185
    .line 186
    move-result v5

    .line 187
    if-eqz v5, :cond_8

    .line 188
    .line 189
    move v5, v2

    .line 190
    goto :goto_4

    .line 191
    :cond_8
    move v5, v4

    .line 192
    :goto_4
    invoke-virtual {v0, v5}, Landroid/widget/TextView;->setVisibility(I)V

    .line 193
    .line 194
    .line 195
    const v5, 0x7f140563

    .line 196
    .line 197
    .line 198
    invoke-virtual {v0, v5}, Landroid/widget/TextView;->setText(I)V

    .line 199
    .line 200
    .line 201
    :cond_9
    const/4 v0, 0x2

    .line 202
    if-nez p2, :cond_c

    .line 203
    .line 204
    iget-object p2, p0, Lhre;->E:Lhrf;

    .line 205
    .line 206
    iget-object v5, p2, Lhrf;->o:Landroid/support/v7/widget/RecyclerView;

    .line 207
    .line 208
    invoke-virtual {v5}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 209
    .line 210
    .line 211
    move-result v8

    .line 212
    if-lez v8, :cond_b

    .line 213
    .line 214
    invoke-virtual {v5}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 215
    .line 216
    .line 217
    move-result v8

    .line 218
    iget-object v9, p0, Lhre;->w:Lcom/google/android/material/button/MaterialButton;

    .line 219
    .line 220
    invoke-virtual {v9}, Lcom/google/android/material/button/MaterialButton;->getHeight()I

    .line 221
    .line 222
    .line 223
    move-result v9

    .line 224
    shl-int/2addr v9, v0

    .line 225
    if-lt v8, v9, :cond_a

    .line 226
    .line 227
    invoke-virtual {v5}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 228
    .line 229
    .line 230
    move-result v5

    .line 231
    invoke-interface {v1}, Lhxx;->getLineHeight()I

    .line 232
    .line 233
    .line 234
    move-result v1

    .line 235
    mul-int/lit8 v1, v1, 0x5

    .line 236
    .line 237
    if-ge v5, v1, :cond_b

    .line 238
    .line 239
    :cond_a
    move v1, v7

    .line 240
    goto :goto_5

    .line 241
    :cond_b
    move v1, v2

    .line 242
    :goto_5
    iput-boolean v1, p2, Lhrf;->s:Z

    .line 243
    .line 244
    move p2, v2

    .line 245
    :cond_c
    iget-object v1, p0, Lhre;->E:Lhrf;

    .line 246
    .line 247
    iget-boolean v5, v1, Lhrf;->s:Z

    .line 248
    .line 249
    iget-object v8, p0, Lhre;->J:Landroid/view/View;

    .line 250
    .line 251
    if-eqz v5, :cond_d

    .line 252
    .line 253
    invoke-static {v8, v4}, Lhpo;->d(Landroid/view/View;I)V

    .line 254
    .line 255
    .line 256
    iget-object p1, p0, Lhre;->C:Landroid/content/Context;

    .line 257
    .line 258
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 259
    .line 260
    .line 261
    move-result-object p1

    .line 262
    const p2, 0x7f070a3a

    .line 263
    .line 264
    .line 265
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 266
    .line 267
    .line 268
    move-result p1

    .line 269
    invoke-virtual {p0, p1}, Lhre;->J(I)V

    .line 270
    .line 271
    .line 272
    return-void

    .line 273
    :cond_d
    invoke-static {v8, v2}, Lhpo;->d(Landroid/view/View;I)V

    .line 274
    .line 275
    .line 276
    invoke-virtual {p0}, Lhre;->I()V

    .line 277
    .line 278
    .line 279
    iget-object v5, p1, Lhpq;->g:Lovu;

    .line 280
    .line 281
    sget-object v8, Lovu;->l:Lovu;

    .line 282
    .line 283
    invoke-virtual {v5, v8}, Lovu;->equals(Ljava/lang/Object;)Z

    .line 284
    .line 285
    .line 286
    move-result v5

    .line 287
    if-eqz v5, :cond_e

    .line 288
    .line 289
    iget-object v5, p1, Lhpq;->d:Lj$/util/Optional;

    .line 290
    .line 291
    goto :goto_6

    .line 292
    :cond_e
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 293
    .line 294
    .line 295
    move-result-object v5

    .line 296
    :goto_6
    iget-object v8, p0, Lhre;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 297
    .line 298
    invoke-virtual {v5}, Lj$/util/Optional;->isPresent()Z

    .line 299
    .line 300
    .line 301
    move-result v9

    .line 302
    if-eq v7, v9, :cond_f

    .line 303
    .line 304
    move v9, v2

    .line 305
    goto :goto_7

    .line 306
    :cond_f
    move v9, v4

    .line 307
    :goto_7
    invoke-static {v8, v9}, Lhpo;->d(Landroid/view/View;I)V

    .line 308
    .line 309
    .line 310
    iget-object v8, p0, Lhre;->v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 311
    .line 312
    invoke-virtual {v5}, Lj$/util/Optional;->isPresent()Z

    .line 313
    .line 314
    .line 315
    move-result v9

    .line 316
    if-eq v7, v9, :cond_10

    .line 317
    .line 318
    move v9, v4

    .line 319
    goto :goto_8

    .line 320
    :cond_10
    move v9, v2

    .line 321
    :goto_8
    invoke-static {v8, v9}, Lhpo;->d(Landroid/view/View;I)V

    .line 322
    .line 323
    .line 324
    new-instance v8, Lgpw;

    .line 325
    .line 326
    const/16 v9, 0xa

    .line 327
    .line 328
    invoke-direct {v8, p0, v9}, Lgpw;-><init>(Ljava/lang/Object;I)V

    .line 329
    .line 330
    .line 331
    invoke-virtual {v5}, Lj$/util/Optional;->isPresent()Z

    .line 332
    .line 333
    .line 334
    move-result v10

    .line 335
    if-ne v7, v10, :cond_11

    .line 336
    .line 337
    invoke-virtual {v5}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object v5

    .line 341
    iget-object v8, v8, Lgpw;->a:Ljava/lang/Object;

    .line 342
    .line 343
    new-instance v10, Lhri;

    .line 344
    .line 345
    invoke-direct {v10, v7}, Lhri;-><init>(I)V

    .line 346
    .line 347
    .line 348
    check-cast v8, Lhre;

    .line 349
    .line 350
    iget-object v8, v8, Lhre;->v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 351
    .line 352
    check-cast v5, Lozf;

    .line 353
    .line 354
    invoke-static {v8, v5, v10}, Lppj;->s(Lnem;Lozf;Lnel;)V

    .line 355
    .line 356
    .line 357
    :cond_11
    sget-object v5, Lhwk;->C:Lomh;

    .line 358
    .line 359
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    move-result-object v5

    .line 363
    check-cast v5, Ljava/lang/Boolean;

    .line 364
    .line 365
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 366
    .line 367
    .line 368
    move-result v5

    .line 369
    iget-object v8, p0, Lhre;->y:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 370
    .line 371
    if-eqz v5, :cond_14

    .line 372
    .line 373
    iget-boolean v5, v8, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 374
    .line 375
    if-eqz v5, :cond_12

    .line 376
    .line 377
    invoke-virtual {v8, v2}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 378
    .line 379
    .line 380
    :cond_12
    invoke-virtual {v8, v2}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 381
    .line 382
    .line 383
    iget-object v5, p0, Lhre;->z:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 384
    .line 385
    iget-boolean v10, v5, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 386
    .line 387
    if-eqz v10, :cond_13

    .line 388
    .line 389
    invoke-virtual {v5, v2}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 390
    .line 391
    .line 392
    :cond_13
    invoke-virtual {v5, v2}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 393
    .line 394
    .line 395
    iget-object v10, p0, Lhre;->C:Landroid/content/Context;

    .line 396
    .line 397
    const v11, 0x7f080602

    .line 398
    .line 399
    .line 400
    invoke-virtual {v10, v11}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 401
    .line 402
    .line 403
    move-result-object v11

    .line 404
    invoke-virtual {v5, v11}, Lgz;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 405
    .line 406
    .line 407
    const v11, 0x7f1411dd

    .line 408
    .line 409
    .line 410
    invoke-virtual {v10, v11}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 411
    .line 412
    .line 413
    move-result-object v10

    .line 414
    invoke-static {v5, v10}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 415
    .line 416
    .line 417
    new-instance v10, Lgzg;

    .line 418
    .line 419
    invoke-direct {v10, p0, v9}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 420
    .line 421
    .line 422
    invoke-virtual {v8, v10}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 423
    .line 424
    .line 425
    new-instance v8, Lgzg;

    .line 426
    .line 427
    const/16 v9, 0xb

    .line 428
    .line 429
    invoke-direct {v8, p0, v9}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 430
    .line 431
    .line 432
    invoke-virtual {v5, v8}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 433
    .line 434
    .line 435
    goto :goto_9

    .line 436
    :cond_14
    invoke-virtual {v8, v4}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 437
    .line 438
    .line 439
    iget-object v5, p0, Lhre;->z:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 440
    .line 441
    invoke-virtual {v5, v4}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 442
    .line 443
    .line 444
    :goto_9
    sget-object v5, Lhrf;->a:Lxhg;

    .line 445
    .line 446
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 447
    .line 448
    .line 449
    move-result-object v5

    .line 450
    check-cast v5, Lxhd;

    .line 451
    .line 452
    const/16 v8, 0x423

    .line 453
    .line 454
    const-string v9, "WritingToolsItemAdapter.java"

    .line 455
    .line 456
    const-string v10, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsItemAdapter$ItemViewHolder"

    .line 457
    .line 458
    const-string v11, "updateReplaceButtonContent"

    .line 459
    .line 460
    invoke-interface {v5, v10, v11, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 461
    .line 462
    .line 463
    move-result-object v5

    .line 464
    check-cast v5, Lxhd;

    .line 465
    .line 466
    invoke-interface {v5, v3}, Lxhd;->s(Ljava/lang/Object;)V

    .line 467
    .line 468
    .line 469
    iget-object v5, p0, Lhre;->w:Lcom/google/android/material/button/MaterialButton;

    .line 470
    .line 471
    if-eqz v5, :cond_17

    .line 472
    .line 473
    invoke-virtual {v3}, Lhpp;->ordinal()I

    .line 474
    .line 475
    .line 476
    move-result v8

    .line 477
    if-eqz v8, :cond_16

    .line 478
    .line 479
    if-eq v8, v7, :cond_15

    .line 480
    .line 481
    if-ne v8, v0, :cond_17

    .line 482
    .line 483
    invoke-virtual {v5, v2}, Lcom/google/android/material/button/MaterialButton;->p(I)V

    .line 484
    .line 485
    .line 486
    const v8, 0x7f141705

    .line 487
    .line 488
    .line 489
    invoke-static {v5, v8}, Ltrw;->A(Landroid/widget/TextView;I)V

    .line 490
    .line 491
    .line 492
    goto :goto_a

    .line 493
    :cond_15
    const v8, 0x7f080464

    .line 494
    .line 495
    .line 496
    invoke-virtual {v5, v8}, Lcom/google/android/material/button/MaterialButton;->p(I)V

    .line 497
    .line 498
    .line 499
    const v8, 0x7f141707

    .line 500
    .line 501
    .line 502
    invoke-static {v5, v8}, Ltrw;->A(Landroid/widget/TextView;I)V

    .line 503
    .line 504
    .line 505
    goto :goto_a

    .line 506
    :cond_16
    const v8, 0x7f080422

    .line 507
    .line 508
    .line 509
    invoke-virtual {v5, v8}, Lcom/google/android/material/button/MaterialButton;->p(I)V

    .line 510
    .line 511
    .line 512
    const v8, 0x7f141704

    .line 513
    .line 514
    .line 515
    invoke-static {v5, v8}, Ltrw;->A(Landroid/widget/TextView;I)V

    .line 516
    .line 517
    .line 518
    :cond_17
    :goto_a
    invoke-virtual {v3}, Lhpp;->ordinal()I

    .line 519
    .line 520
    .line 521
    move-result v3

    .line 522
    if-eqz v3, :cond_19

    .line 523
    .line 524
    if-eq v3, v7, :cond_18

    .line 525
    .line 526
    if-eq v3, v0, :cond_19

    .line 527
    .line 528
    goto :goto_c

    .line 529
    :cond_18
    invoke-virtual {v5, v2}, Lcom/google/android/material/button/MaterialButton;->setVisibility(I)V

    .line 530
    .line 531
    .line 532
    new-instance p2, Lhrb;

    .line 533
    .line 534
    const/4 v0, 0x3

    .line 535
    invoke-direct {p2, p0, p1, v0}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 536
    .line 537
    .line 538
    invoke-virtual {v5, p2}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 539
    .line 540
    .line 541
    iget-object p0, p0, Lhre;->a:Landroid/view/View;

    .line 542
    .line 543
    invoke-virtual {p0, v6}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 544
    .line 545
    .line 546
    invoke-virtual {p0, v2}, Landroid/view/View;->setClickable(Z)V

    .line 547
    .line 548
    .line 549
    goto :goto_c

    .line 550
    :cond_19
    sget-object v3, Lhwk;->w:Lomh;

    .line 551
    .line 552
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 553
    .line 554
    .line 555
    move-result-object v3

    .line 556
    check-cast v3, Ljava/lang/Boolean;

    .line 557
    .line 558
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 559
    .line 560
    .line 561
    move-result v3

    .line 562
    if-eqz v3, :cond_1b

    .line 563
    .line 564
    iget-boolean v3, p0, Lhre;->D:Z

    .line 565
    .line 566
    if-eqz v3, :cond_1a

    .line 567
    .line 568
    iget-object v3, v1, Lhrf;->i:Lhoz;

    .line 569
    .line 570
    iget-boolean v3, v3, Lhoz;->f:Z

    .line 571
    .line 572
    if-nez v3, :cond_1a

    .line 573
    .line 574
    iget-boolean v1, v1, Lhrf;->q:Z

    .line 575
    .line 576
    if-eqz v1, :cond_1a

    .line 577
    .line 578
    const/4 p2, 0x4

    .line 579
    invoke-virtual {v5, p2}, Lcom/google/android/material/button/MaterialButton;->setVisibility(I)V

    .line 580
    .line 581
    .line 582
    goto :goto_b

    .line 583
    :cond_1a
    invoke-virtual {p0, p2}, Lhre;->F(I)V

    .line 584
    .line 585
    .line 586
    goto :goto_b

    .line 587
    :cond_1b
    invoke-virtual {v5, v4}, Lcom/google/android/material/button/MaterialButton;->setVisibility(I)V

    .line 588
    .line 589
    .line 590
    :goto_b
    new-instance p2, Lhrb;

    .line 591
    .line 592
    invoke-direct {p2, p0, p1, v2}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 593
    .line 594
    .line 595
    invoke-virtual {v5, p2}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 596
    .line 597
    .line 598
    iget-object p2, p0, Lhre;->a:Landroid/view/View;

    .line 599
    .line 600
    new-instance v1, Lhrb;

    .line 601
    .line 602
    invoke-direct {v1, p0, p1, v0}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 603
    .line 604
    .line 605
    invoke-virtual {p2, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 606
    .line 607
    .line 608
    :goto_c
    return-void
.end method

.method public final H()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lhre;->K:Z

    .line 2
    .line 3
    xor-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput-boolean v0, p0, Lhre;->K:Z

    .line 6
    .line 7
    invoke-direct {p0, v0}, Lhre;->O(Z)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final I()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhre;->E:Lhrf;

    .line 2
    .line 3
    iget-boolean v0, v0, Lhrf;->s:Z

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lhre;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 8
    .line 9
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->x()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final J(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhre;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->y(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final K(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhre;->a:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/view/View;->setSelected(Z)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p1}, Landroid/view/View;->setActivated(Z)V

    .line 7
    .line 8
    .line 9
    invoke-static {v0}, Lhre;->N(Landroid/view/View;)Landroid/graphics/drawable/GradientDrawable;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    iget p0, p0, Lhre;->B:I

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget p0, p0, Lhre;->A:I

    .line 19
    .line 20
    :goto_0
    const/4 p1, 0x3

    .line 21
    invoke-virtual {v0, p1, p0}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final L(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhre;->w:Lcom/google/android/material/button/MaterialButton;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lhpo;->d(Landroid/view/View;I)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lhwk;->C:Lomh;

    .line 7
    .line 8
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iget-object v0, p0, Lhre;->y:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 21
    .line 22
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Lhre;->z:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 28
    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final M(Z)V
    .locals 10

    .line 1
    iget-object v0, p0, Lhre;->x:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_7

    .line 4
    .line 5
    iget-object v1, p0, Lhre;->E:Lhrf;

    .line 6
    .line 7
    iget-boolean v2, v1, Lhrf;->r:Z

    .line 8
    .line 9
    if-eqz v2, :cond_7

    .line 10
    .line 11
    iget-object v2, p0, Lhre;->u:Lhxx;

    .line 12
    .line 13
    check-cast v2, Landroid/widget/TextView;

    .line 14
    .line 15
    invoke-virtual {v2}, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    const/4 v4, 0x0

    .line 20
    if-eqz v3, :cond_0

    .line 21
    .line 22
    invoke-virtual {v2}, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    invoke-virtual {v3}, Landroid/text/Layout;->getHeight()I

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    move v3, v4

    .line 32
    :goto_0
    if-gtz v3, :cond_1

    .line 33
    .line 34
    new-instance p1, Lhrc;

    .line 35
    .line 36
    invoke-direct {p1, p0, v4}, Lhrc;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v2, p1}, Landroid/widget/TextView;->post(Ljava/lang/Runnable;)Z

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :cond_1
    iget-object v2, v1, Lhrf;->o:Landroid/support/v7/widget/RecyclerView;

    .line 44
    .line 45
    iget-object v5, p0, Lhre;->C:Landroid/content/Context;

    .line 46
    .line 47
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    invoke-virtual {v1}, Lhrf;->gJ()I

    .line 52
    .line 53
    .line 54
    move-result v6

    .line 55
    const/4 v7, 0x1

    .line 56
    if-le v6, v7, :cond_2

    .line 57
    .line 58
    const v6, 0x7f040342

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_2
    const v6, 0x7f04034c

    .line 63
    .line 64
    .line 65
    :goto_1
    invoke-static {v5, v6, v4}, Lslw;->g(Landroid/content/Context;II)I

    .line 66
    .line 67
    .line 68
    move-result v6

    .line 69
    invoke-static {v2, v6}, Ljava/lang/Math;->min(II)I

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    iget-boolean v6, v1, Lhrf;->s:Z

    .line 74
    .line 75
    if-eqz v6, :cond_3

    .line 76
    .line 77
    move v6, v4

    .line 78
    goto :goto_2

    .line 79
    :cond_3
    const v6, 0x7f040334

    .line 80
    .line 81
    .line 82
    invoke-static {v5, v6, v4}, Lslw;->g(Landroid/content/Context;II)I

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    :goto_2
    sub-int/2addr v2, v6

    .line 87
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 88
    .line 89
    .line 90
    move-result-object v6

    .line 91
    const v8, 0x7f070a33

    .line 92
    .line 93
    .line 94
    invoke-virtual {v6, v8}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 95
    .line 96
    .line 97
    move-result v6

    .line 98
    sub-int/2addr v2, v6

    .line 99
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 100
    .line 101
    .line 102
    move-result-object v6

    .line 103
    const v9, 0x7f070a66

    .line 104
    .line 105
    .line 106
    invoke-virtual {v6, v9}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 107
    .line 108
    .line 109
    move-result v6

    .line 110
    sub-int/2addr v2, v6

    .line 111
    if-lt v3, v2, :cond_5

    .line 112
    .line 113
    if-nez p1, :cond_5

    .line 114
    .line 115
    invoke-virtual {v0, v4}, Landroid/view/View;->setVisibility(I)V

    .line 116
    .line 117
    .line 118
    iget-object p1, p0, Lhre;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 119
    .line 120
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    iget-boolean v1, v1, Lhrf;->s:Z

    .line 125
    .line 126
    if-eq v7, v1, :cond_4

    .line 127
    .line 128
    const v1, 0x7f070a34

    .line 129
    .line 130
    .line 131
    goto :goto_3

    .line 132
    :cond_4
    const v1, 0x7f070a3b

    .line 133
    .line 134
    .line 135
    :goto_3
    invoke-virtual {v2, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 136
    .line 137
    .line 138
    move-result v1

    .line 139
    invoke-virtual {p1, v1}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->y(I)V

    .line 140
    .line 141
    .line 142
    iget-boolean p1, p0, Lhre;->K:Z

    .line 143
    .line 144
    invoke-direct {p0, p1}, Lhre;->O(Z)V

    .line 145
    .line 146
    .line 147
    new-instance p1, Lgzg;

    .line 148
    .line 149
    const/16 v1, 0xc

    .line 150
    .line 151
    invoke-direct {p1, p0, v1}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {v0, p1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 155
    .line 156
    .line 157
    iget-object p1, p0, Lhre;->J:Landroid/view/View;

    .line 158
    .line 159
    new-instance v0, Lgzg;

    .line 160
    .line 161
    const/16 v1, 0xd

    .line 162
    .line 163
    invoke-direct {v0, p0, v1}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 164
    .line 165
    .line 166
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 167
    .line 168
    .line 169
    goto :goto_4

    .line 170
    :cond_5
    const/16 p1, 0x8

    .line 171
    .line 172
    invoke-virtual {v0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 173
    .line 174
    .line 175
    iget-object p1, p0, Lhre;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 176
    .line 177
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    iget-boolean v1, v1, Lhrf;->s:Z

    .line 182
    .line 183
    if-ne v7, v1, :cond_6

    .line 184
    .line 185
    const v8, 0x7f070a3a

    .line 186
    .line 187
    .line 188
    :cond_6
    invoke-virtual {v0, v8}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 189
    .line 190
    .line 191
    move-result v0

    .line 192
    invoke-virtual {p1, v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->y(I)V

    .line 193
    .line 194
    .line 195
    iget-object p1, p0, Lhre;->J:Landroid/view/View;

    .line 196
    .line 197
    new-instance v0, Lgzg;

    .line 198
    .line 199
    const/16 v1, 0xe

    .line 200
    .line 201
    invoke-direct {v0, p0, v1}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 202
    .line 203
    .line 204
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 205
    .line 206
    .line 207
    :cond_7
    :goto_4
    return-void
.end method
