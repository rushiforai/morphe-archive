.class public final Libd;
.super Ljx;
.source "PG"


# static fields
.field private static final n:Lxhg;


# instance fields
.field public final a:Landroid/support/v7/widget/RecyclerView;

.field public final d:Liba;

.field public final e:Landroid/content/Context;

.field public final f:I

.field public final g:J

.field public final h:I

.field public final i:I

.field public final j:Ljava/util/List;

.field public k:I

.field public l:Z

.field public m:I

.field private final o:Z

.field private final p:Ljava/lang/Runnable;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptResultAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Libd;->n:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/support/v7/widget/RecyclerView;Liba;Ljava/lang/Runnable;Z)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljx;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Loum;->x:Lomh;

    .line 5
    .line 6
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Ljava/lang/Long;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 13
    .line 14
    .line 15
    move-result-wide v0

    .line 16
    iput-wide v0, p0, Libd;->g:J

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Libd;->j:Ljava/util/List;

    .line 24
    .line 25
    const/4 v0, -0x1

    .line 26
    iput v0, p0, Libd;->k:I

    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    iput-boolean v0, p0, Libd;->l:Z

    .line 30
    .line 31
    iput v0, p0, Libd;->m:I

    .line 32
    .line 33
    iput-object p1, p0, Libd;->a:Landroid/support/v7/widget/RecyclerView;

    .line 34
    .line 35
    iput-object p2, p0, Libd;->d:Liba;

    .line 36
    .line 37
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    iput-object p2, p0, Libd;->e:Landroid/content/Context;

    .line 42
    .line 43
    iput-object p3, p0, Libd;->p:Ljava/lang/Runnable;

    .line 44
    .line 45
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 46
    .line 47
    .line 48
    move-result-object p3

    .line 49
    const v0, 0x7f0703a2

    .line 50
    .line 51
    .line 52
    invoke-virtual {p3, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 53
    .line 54
    .line 55
    move-result p3

    .line 56
    iput p3, p0, Libd;->f:I

    .line 57
    .line 58
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    const p3, 0x7f0703a3

    .line 63
    .line 64
    .line 65
    invoke-virtual {p2, p3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 66
    .line 67
    .line 68
    move-result p2

    .line 69
    iput p2, p0, Libd;->h:I

    .line 70
    .line 71
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getPaddingTop()I

    .line 72
    .line 73
    .line 74
    move-result p1

    .line 75
    iput p1, p0, Libd;->i:I

    .line 76
    .line 77
    iput-boolean p4, p0, Libd;->o:Z

    .line 78
    .line 79
    return-void
.end method


# virtual methods
.method public final A()V
    .locals 2

    .line 1
    iget-object v0, p0, Libd;->j:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 8
    .line 9
    .line 10
    const/4 v0, -0x1

    .line 11
    iput v0, p0, Libd;->k:I

    .line 12
    .line 13
    if-lez v1, :cond_0

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    invoke-virtual {p0, v0, v1}, Ljx;->gW(II)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final B(I)V
    .locals 1

    .line 1
    iget v0, p0, Libd;->k:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Libd;->k:I

    .line 6
    .line 7
    if-ltz p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Libd;->a:Landroid/support/v7/widget/RecyclerView;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final C(ILiay;)V
    .locals 4

    .line 1
    iget-object v0, p0, Libd;->j:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0, p1, p2}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1}, Ljx;->gP(I)V

    .line 7
    .line 8
    .line 9
    sget-object p0, Libd;->n:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxhd;

    .line 16
    .line 17
    const/16 v0, 0x10f

    .line 18
    .line 19
    const-string v1, "JarvisPromptResultAdapter.java"

    .line 20
    .line 21
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptResultAdapter"

    .line 22
    .line 23
    const-string v3, "updateResponse"

    .line 24
    .line 25
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const-string v0, "update response: %s on index: %d."

    .line 32
    .line 33
    invoke-virtual {p2}, Liay;->a()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    invoke-interface {p0, v0, p2, p1}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final d(Landroid/view/ViewGroup;I)Lku;
    .locals 5

    .line 1
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-static {p2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    iget-boolean v0, p0, Libd;->o:Z

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq v1, v0, :cond_0

    .line 13
    .line 14
    const v1, 0x7f0e01a7

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const v1, 0x7f0e01a8

    .line 19
    .line 20
    .line 21
    :goto_0
    const/4 v2, 0x0

    .line 22
    invoke-virtual {p2, v1, p1, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iget-object p2, p0, Libd;->p:Ljava/lang/Runnable;

    .line 27
    .line 28
    new-instance v1, Libc;

    .line 29
    .line 30
    invoke-direct {v1, p1, p2}, Libc;-><init>(Landroid/view/View;Ljava/lang/Runnable;)V

    .line 31
    .line 32
    .line 33
    iget-object p1, v1, Libc;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;

    .line 34
    .line 35
    iget-object p0, p0, Libd;->d:Liba;

    .line 36
    .line 37
    new-instance p2, Liah;

    .line 38
    .line 39
    move-object v2, p0

    .line 40
    check-cast v2, Liaq;

    .line 41
    .line 42
    const/4 v3, 0x2

    .line 43
    const/4 v4, 0x0

    .line 44
    invoke-direct {p2, v2, v3, v4}, Liah;-><init>(Liaq;I[B)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->addTextChangedListener(Landroid/text/TextWatcher;)V

    .line 48
    .line 49
    .line 50
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    new-instance p2, Lacjv;

    .line 54
    .line 55
    invoke-direct {p2, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    iput-object p2, p1, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->c:Lacjv;

    .line 59
    .line 60
    invoke-virtual {p1, v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->e(Z)V

    .line 61
    .line 62
    .line 63
    return-object v1
.end method

.method public final gJ()I
    .locals 0

    .line 1
    iget-object p0, p0, Libd;->j:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final p(Lku;I)V
    .locals 12

    .line 1
    iget-object v0, p0, Libd;->j:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Liay;

    .line 8
    .line 9
    instance-of v2, p1, Libc;

    .line 10
    .line 11
    if-eqz v2, :cond_9

    .line 12
    .line 13
    check-cast p1, Libc;

    .line 14
    .line 15
    iget-object v2, p1, Libc;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;

    .line 16
    .line 17
    iget-boolean v3, p0, Libd;->o:Z

    .line 18
    .line 19
    invoke-virtual {v2, v3}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->e(Z)V

    .line 20
    .line 21
    .line 22
    const/4 v4, 0x0

    .line 23
    invoke-virtual {v2, v4}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->d(Z)V

    .line 24
    .line 25
    .line 26
    iget-object v5, p1, Libc;->a:Landroid/view/View;

    .line 27
    .line 28
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 29
    .line 30
    .line 31
    move-result-object v6

    .line 32
    if-eqz v6, :cond_0

    .line 33
    .line 34
    iget-object v7, p0, Libd;->a:Landroid/support/v7/widget/RecyclerView;

    .line 35
    .line 36
    invoke-virtual {v7}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 37
    .line 38
    .line 39
    move-result v8

    .line 40
    if-lez v8, :cond_0

    .line 41
    .line 42
    invoke-virtual {v7}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 43
    .line 44
    .line 45
    move-result v8

    .line 46
    invoke-virtual {v7}, Landroid/support/v7/widget/RecyclerView;->getPaddingStart()I

    .line 47
    .line 48
    .line 49
    move-result v9

    .line 50
    sub-int/2addr v8, v9

    .line 51
    invoke-virtual {v7}, Landroid/support/v7/widget/RecyclerView;->getPaddingEnd()I

    .line 52
    .line 53
    .line 54
    move-result v7

    .line 55
    sub-int/2addr v8, v7

    .line 56
    iget v7, v6, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 57
    .line 58
    if-eq v7, v8, :cond_0

    .line 59
    .line 60
    iput v8, v6, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 61
    .line 62
    invoke-virtual {v5, v6}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 63
    .line 64
    .line 65
    :cond_0
    iget-object v6, p1, Libc;->s:Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;

    .line 66
    .line 67
    iget-boolean v7, v1, Liay;->e:Z

    .line 68
    .line 69
    if-eqz v7, :cond_1

    .line 70
    .line 71
    iget-object v8, p0, Libd;->e:Landroid/content/Context;

    .line 72
    .line 73
    const v9, 0x7f14056b

    .line 74
    .line 75
    .line 76
    invoke-virtual {v8, v9}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v8

    .line 80
    goto :goto_0

    .line 81
    :cond_1
    iget-object v8, v1, Liay;->c:Ljava/lang/CharSequence;

    .line 82
    .line 83
    :goto_0
    invoke-virtual {v6, v8}, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->setText(Ljava/lang/CharSequence;)V

    .line 84
    .line 85
    .line 86
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    const/4 v8, -0x1

    .line 91
    add-int/2addr v0, v8

    .line 92
    const/4 v9, 0x0

    .line 93
    const/4 v10, 0x1

    .line 94
    const/16 v11, 0x8

    .line 95
    .line 96
    if-ne p2, v0, :cond_5

    .line 97
    .line 98
    iget-boolean p2, p0, Libd;->l:Z

    .line 99
    .line 100
    if-eqz p2, :cond_5

    .line 101
    .line 102
    invoke-virtual {v2, v11}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->setVisibility(I)V

    .line 103
    .line 104
    .line 105
    iget-object p2, p1, Libc;->v:Landroid/view/View;

    .line 106
    .line 107
    invoke-virtual {p2, v4}, Landroid/view/View;->setVisibility(I)V

    .line 108
    .line 109
    .line 110
    iget-object p2, p1, Libc;->z:Limy;

    .line 111
    .line 112
    invoke-virtual {p2, v4, v9}, Limy;->a(ZLiay;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p1}, Libc;->F()V

    .line 116
    .line 117
    .line 118
    sget-object p2, Lhwk;->an:Lomh;

    .line 119
    .line 120
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object p2

    .line 124
    check-cast p2, Ljava/lang/Boolean;

    .line 125
    .line 126
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 127
    .line 128
    .line 129
    move-result p2

    .line 130
    if-eqz p2, :cond_2

    .line 131
    .line 132
    new-instance p2, Lhxw;

    .line 133
    .line 134
    new-instance v0, Libb;

    .line 135
    .line 136
    invoke-direct {v0, p1}, Libb;-><init>(Libc;)V

    .line 137
    .line 138
    .line 139
    invoke-direct {p2, v0}, Lhxw;-><init>(Lhxv;)V

    .line 140
    .line 141
    .line 142
    iput-object p2, p1, Libc;->w:Lhxw;

    .line 143
    .line 144
    iget-object v0, p1, Libc;->u:Landroid/view/View;

    .line 145
    .line 146
    invoke-virtual {v0, p2}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {v0, v4}, Landroid/view/View;->setVisibility(I)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {p2}, Lhxw;->c()V

    .line 153
    .line 154
    .line 155
    goto :goto_1

    .line 156
    :cond_2
    iget-object p2, p1, Libc;->y:Lhws;

    .line 157
    .line 158
    if-nez p2, :cond_3

    .line 159
    .line 160
    new-instance p2, Lhws;

    .line 161
    .line 162
    iget-object v0, p1, Libc;->u:Landroid/view/View;

    .line 163
    .line 164
    invoke-direct {p2, v0}, Lhws;-><init>(Landroid/view/View;)V

    .line 165
    .line 166
    .line 167
    iput-object p2, p1, Libc;->y:Lhws;

    .line 168
    .line 169
    :cond_3
    iget-object v0, p1, Libc;->u:Landroid/view/View;

    .line 170
    .line 171
    invoke-virtual {v0, p2}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 172
    .line 173
    .line 174
    invoke-virtual {v0, v4}, Landroid/view/View;->setVisibility(I)V

    .line 175
    .line 176
    .line 177
    iget-object v0, p2, Lhws;->e:Landroid/animation/ValueAnimator;

    .line 178
    .line 179
    const/4 v1, 0x0

    .line 180
    if-nez v0, :cond_4

    .line 181
    .line 182
    iget v0, p2, Lhws;->c:F

    .line 183
    .line 184
    const/4 v3, 0x2

    .line 185
    new-array v3, v3, [F

    .line 186
    .line 187
    aput v1, v3, v4

    .line 188
    .line 189
    aput v0, v3, v10

    .line 190
    .line 191
    invoke-static {v3}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 192
    .line 193
    .line 194
    move-result-object v3

    .line 195
    const v4, 0x44dac000    # 1750.0f

    .line 196
    .line 197
    .line 198
    mul-float/2addr v0, v4

    .line 199
    float-to-long v4, v0

    .line 200
    invoke-virtual {v3, v4, v5}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 201
    .line 202
    .line 203
    invoke-virtual {v3, v10}, Landroid/animation/ValueAnimator;->setRepeatMode(I)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {v3, v8}, Landroid/animation/ValueAnimator;->setRepeatCount(I)V

    .line 207
    .line 208
    .line 209
    new-instance v0, Landroid/view/animation/LinearInterpolator;

    .line 210
    .line 211
    invoke-direct {v0}, Landroid/view/animation/LinearInterpolator;-><init>()V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v3, v0}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 215
    .line 216
    .line 217
    new-instance v0, Lhth;

    .line 218
    .line 219
    const/4 v4, 0x4

    .line 220
    invoke-direct {v0, p2, v4}, Lhth;-><init>(Ljava/lang/Object;I)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v3, v0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 224
    .line 225
    .line 226
    iput-object v3, p2, Lhws;->e:Landroid/animation/ValueAnimator;

    .line 227
    .line 228
    :cond_4
    iget-object v0, p2, Lhws;->e:Landroid/animation/ValueAnimator;

    .line 229
    .line 230
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setCurrentFraction(F)V

    .line 231
    .line 232
    .line 233
    iget-object p2, p2, Lhws;->e:Landroid/animation/ValueAnimator;

    .line 234
    .line 235
    invoke-virtual {p2}, Landroid/animation/ValueAnimator;->start()V

    .line 236
    .line 237
    .line 238
    :goto_1
    const-string p2, ""

    .line 239
    .line 240
    invoke-virtual {v2, p2}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->setText(Ljava/lang/CharSequence;)V

    .line 241
    .line 242
    .line 243
    iget-object p1, p1, Libc;->x:Landroid/widget/TextView;

    .line 244
    .line 245
    invoke-virtual {p1, v11}, Landroid/widget/TextView;->setVisibility(I)V

    .line 246
    .line 247
    .line 248
    goto/16 :goto_4

    .line 249
    .line 250
    :cond_5
    invoke-virtual {p1}, Libc;->F()V

    .line 251
    .line 252
    .line 253
    iget-object p2, p1, Libc;->u:Landroid/view/View;

    .line 254
    .line 255
    invoke-virtual {p2, v11}, Landroid/view/View;->setVisibility(I)V

    .line 256
    .line 257
    .line 258
    iget-boolean p2, v1, Liay;->d:Z

    .line 259
    .line 260
    if-eqz p2, :cond_6

    .line 261
    .line 262
    invoke-virtual {v2, v4}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->setVisibility(I)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {v6, v4}, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->setVisibility(I)V

    .line 266
    .line 267
    .line 268
    iget-object v0, p1, Libc;->v:Landroid/view/View;

    .line 269
    .line 270
    invoke-virtual {v0, v4}, Landroid/view/View;->setVisibility(I)V

    .line 271
    .line 272
    .line 273
    iget-object v0, p1, Libc;->z:Limy;

    .line 274
    .line 275
    invoke-virtual {v0, v4, v9}, Limy;->a(ZLiay;)V

    .line 276
    .line 277
    .line 278
    goto :goto_2

    .line 279
    :cond_6
    invoke-virtual {v2, v11}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->setVisibility(I)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v6, v11}, Lcom/google/android/libraries/inputmethod/widgets/text/TransformationTextView;->setVisibility(I)V

    .line 283
    .line 284
    .line 285
    iget-object v0, p1, Libc;->v:Landroid/view/View;

    .line 286
    .line 287
    invoke-virtual {v0, v11}, Landroid/view/View;->setVisibility(I)V

    .line 288
    .line 289
    .line 290
    iget-object v0, p1, Libc;->z:Limy;

    .line 291
    .line 292
    invoke-virtual {v0, v10, v1}, Limy;->a(ZLiay;)V

    .line 293
    .line 294
    .line 295
    :goto_2
    iget-object v0, v1, Liay;->b:Ljava/lang/CharSequence;

    .line 296
    .line 297
    invoke-virtual {v2, v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->setText(Ljava/lang/CharSequence;)V

    .line 298
    .line 299
    .line 300
    iget-object v0, v1, Liay;->c:Ljava/lang/CharSequence;

    .line 301
    .line 302
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    iget-object v2, p0, Libd;->e:Landroid/content/Context;

    .line 307
    .line 308
    const v6, 0x7f14056a

    .line 309
    .line 310
    .line 311
    invoke-virtual {v2, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v2

    .line 315
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 316
    .line 317
    .line 318
    move-result v0

    .line 319
    if-eqz p2, :cond_7

    .line 320
    .line 321
    if-nez v7, :cond_7

    .line 322
    .line 323
    if-nez v0, :cond_7

    .line 324
    .line 325
    iget-boolean p2, v1, Liay;->h:Z

    .line 326
    .line 327
    if-eqz p2, :cond_7

    .line 328
    .line 329
    sget-object p2, Loum;->E:Lomh;

    .line 330
    .line 331
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object p2

    .line 335
    check-cast p2, Ljava/lang/Boolean;

    .line 336
    .line 337
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 338
    .line 339
    .line 340
    move-result p2

    .line 341
    if-eqz p2, :cond_7

    .line 342
    .line 343
    iget-object p2, p1, Libc;->x:Landroid/widget/TextView;

    .line 344
    .line 345
    invoke-virtual {p2, v4}, Landroid/widget/TextView;->setVisibility(I)V

    .line 346
    .line 347
    .line 348
    const v0, 0x7f140563

    .line 349
    .line 350
    .line 351
    invoke-virtual {p2, v0}, Landroid/widget/TextView;->setText(I)V

    .line 352
    .line 353
    .line 354
    goto :goto_3

    .line 355
    :cond_7
    iget-object p2, p1, Libc;->x:Landroid/widget/TextView;

    .line 356
    .line 357
    invoke-virtual {p2, v11}, Landroid/widget/TextView;->setVisibility(I)V

    .line 358
    .line 359
    .line 360
    :goto_3
    if-nez v3, :cond_8

    .line 361
    .line 362
    new-instance p2, Lhrg;

    .line 363
    .line 364
    const/4 v0, 0x5

    .line 365
    invoke-direct {p2, p0, p1, v1, v0}, Lhrg;-><init>(Libd;Libc;Liay;I)V

    .line 366
    .line 367
    .line 368
    invoke-virtual {v5, p2}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 369
    .line 370
    .line 371
    :cond_8
    :goto_4
    iget-object p1, p0, Libd;->a:Landroid/support/v7/widget/RecyclerView;

    .line 372
    .line 373
    invoke-virtual {p0}, Libd;->gJ()I

    .line 374
    .line 375
    .line 376
    move-result p0

    .line 377
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->ah(I)V

    .line 378
    .line 379
    .line 380
    :cond_9
    return-void
.end method

.method public final r(Landroid/support/v7/widget/RecyclerView;)V
    .locals 2

    .line 1
    const/4 p0, 0x0

    .line 2
    :goto_0
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getChildCount()I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-ge p0, v0, :cond_1

    .line 7
    .line 8
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->getChildAt(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->in(Landroid/view/View;)Lku;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    instance-of v1, v0, Libc;

    .line 17
    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    check-cast v0, Libc;

    .line 21
    .line 22
    invoke-virtual {v0}, Libc;->F()V

    .line 23
    .line 24
    .line 25
    :cond_0
    add-int/lit8 p0, p0, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    return-void
.end method

.method public final t(Lku;)V
    .locals 0

    .line 1
    instance-of p0, p1, Libc;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    check-cast p1, Libc;

    .line 6
    .line 7
    invoke-virtual {p1}, Libc;->F()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final u(Lku;)V
    .locals 0

    .line 1
    instance-of p0, p1, Libc;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    check-cast p1, Libc;

    .line 6
    .line 7
    invoke-virtual {p1}, Libc;->F()V

    .line 8
    .line 9
    .line 10
    iget-object p0, p1, Libc;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->d(Z)V

    .line 14
    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptDraftEditText;->c:Lacjv;

    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final y(Liay;)I
    .locals 5

    .line 1
    iget-object v0, p0, Libd;->j:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    add-int/lit8 v0, v0, -0x1

    .line 11
    .line 12
    invoke-virtual {p0, v0}, Ljx;->gR(I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, v0}, Libd;->B(I)V

    .line 16
    .line 17
    .line 18
    sget-object p0, Libd;->n:Lxhg;

    .line 19
    .line 20
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lxhd;

    .line 25
    .line 26
    const/16 v1, 0x108

    .line 27
    .line 28
    const-string v2, "JarvisPromptResultAdapter.java"

    .line 29
    .line 30
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptResultAdapter"

    .line 31
    .line 32
    const-string v4, "addResponse"

    .line 33
    .line 34
    invoke-interface {p0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Lxhd;

    .line 39
    .line 40
    const-string v1, "add response: %s."

    .line 41
    .line 42
    invoke-virtual {p1}, Liay;->a()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-interface {p0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    return v0
.end method

.method public final z()Libc;
    .locals 2

    .line 1
    iget v0, p0, Libd;->k:I

    .line 2
    .line 3
    if-ltz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Libd;->j:Ljava/util/List;

    .line 6
    .line 7
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-ge v0, v1, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Libd;->a:Landroid/support/v7/widget/RecyclerView;

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    instance-of v0, p0, Libc;

    .line 20
    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    check-cast p0, Libc;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 p0, 0x0

    .line 27
    :goto_0
    return-object p0
.end method
