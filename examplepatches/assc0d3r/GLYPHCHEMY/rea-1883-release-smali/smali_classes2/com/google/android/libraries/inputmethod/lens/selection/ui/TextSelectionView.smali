.class public final Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;
.super Landroid/widget/FrameLayout;
.source "PG"


# instance fields
.field public final a:F

.field public final b:Landroid/widget/FrameLayout;

.field final c:Landroid/widget/FrameLayout;

.field public final d:Landroid/widget/FrameLayout;

.field public final e:I

.field public f:Z

.field public g:Lpzo;

.field public h:Lpzo;

.field public final i:Lpzk;

.field public j:Z

.field public k:Z

.field public final l:Ljava/util/Map;

.field public m:Lpzr;

.field public n:I

.field public o:I

.field private p:Lpzs;

.field private final q:Lpzo;

.field private final r:Lpzo;

.field private final s:Lpzo;

.field private final t:Lpzo;

.field private final u:Lpzo;

.field private final v:Lpzo;

.field private final w:Lni;

.field private final x:Lni;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 254
    invoke-direct {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const/4 v0, 0x0

    .line 252
    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 1

    const/4 v0, 0x0

    .line 253
    invoke-direct {p0, p1, p2, p3, v0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V
    .locals 10

    .line 1
    invoke-direct {p0, p1, p2, p3, p4}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V

    .line 2
    .line 3
    .line 4
    const/4 p2, 0x2

    .line 5
    iput p2, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->n:I

    .line 6
    .line 7
    iput p2, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->o:I

    .line 8
    .line 9
    new-instance p2, Lazo;

    .line 10
    .line 11
    invoke-direct {p2}, Lazo;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->l:Ljava/util/Map;

    .line 15
    .line 16
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    const p3, 0x7f06060c

    .line 21
    .line 22
    .line 23
    invoke-virtual {p2, p3}, Landroid/content/res/Resources;->getColor(I)I

    .line 24
    .line 25
    .line 26
    move-result p3

    .line 27
    iput p3, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->e:I

    .line 28
    .line 29
    new-instance p3, Landroid/widget/FrameLayout$LayoutParams;

    .line 30
    .line 31
    const/4 p4, -0x1

    .line 32
    invoke-direct {p3, p4, p4}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 33
    .line 34
    .line 35
    new-instance p4, Landroid/widget/FrameLayout;

    .line 36
    .line 37
    invoke-direct {p4, p1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 38
    .line 39
    .line 40
    iput-object p4, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->b:Landroid/widget/FrameLayout;

    .line 41
    .line 42
    invoke-virtual {p4, p3}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 43
    .line 44
    .line 45
    const v0, 0x3ebd70a4    # 0.37f

    .line 46
    .line 47
    .line 48
    invoke-virtual {p4, v0}, Landroid/widget/FrameLayout;->setAlpha(F)V

    .line 49
    .line 50
    .line 51
    new-instance v3, Landroid/widget/FrameLayout;

    .line 52
    .line 53
    invoke-direct {v3, p1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 54
    .line 55
    .line 56
    iput-object v3, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->c:Landroid/widget/FrameLayout;

    .line 57
    .line 58
    invoke-virtual {v3, p3}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 59
    .line 60
    .line 61
    const/4 v7, 0x0

    .line 62
    invoke-virtual {v3, v7}, Landroid/widget/FrameLayout;->setClipChildren(Z)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v3, v7}, Landroid/widget/FrameLayout;->setClipToPadding(Z)V

    .line 66
    .line 67
    .line 68
    new-instance v8, Landroid/widget/FrameLayout;

    .line 69
    .line 70
    invoke-direct {v8, p1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 71
    .line 72
    .line 73
    iput-object v8, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->d:Landroid/widget/FrameLayout;

    .line 74
    .line 75
    invoke-virtual {v8, p3}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v8, v7}, Landroid/widget/FrameLayout;->setClipChildren(Z)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v8, v7}, Landroid/widget/FrameLayout;->setClipToPadding(Z)V

    .line 82
    .line 83
    .line 84
    const/16 v0, 0x8

    .line 85
    .line 86
    invoke-virtual {v8, v0}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {p0, p4}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->addView(Landroid/view/View;)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {p0, v3}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->addView(Landroid/view/View;)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {p0, v8}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->addView(Landroid/view/View;)V

    .line 96
    .line 97
    .line 98
    new-instance p4, Landroid/util/TypedValue;

    .line 99
    .line 100
    invoke-direct {p4}, Landroid/util/TypedValue;-><init>()V

    .line 101
    .line 102
    .line 103
    const/4 v0, 0x1

    .line 104
    const v1, 0x7f07040e

    .line 105
    .line 106
    .line 107
    invoke-virtual {p2, v1, p4, v0}, Landroid/content/res/Resources;->getValue(ILandroid/util/TypedValue;Z)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {p4}, Landroid/util/TypedValue;->getFloat()F

    .line 111
    .line 112
    .line 113
    move-result p4

    .line 114
    iput p4, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->a:F

    .line 115
    .line 116
    const-string p4, "layout_inflater"

    .line 117
    .line 118
    invoke-virtual {p1, p4}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object p4

    .line 122
    move-object v2, p4

    .line 123
    check-cast v2, Landroid/view/LayoutInflater;

    .line 124
    .line 125
    new-instance v4, Lni;

    .line 126
    .line 127
    const p4, 0x7f070415

    .line 128
    .line 129
    .line 130
    invoke-virtual {p2, p4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 131
    .line 132
    .line 133
    move-result p4

    .line 134
    const v0, 0x7f070414

    .line 135
    .line 136
    .line 137
    invoke-virtual {p2, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 138
    .line 139
    .line 140
    move-result v0

    .line 141
    invoke-direct {v4, p4, v0, p0}, Lni;-><init>(IILjava/lang/Object;)V

    .line 142
    .line 143
    .line 144
    iput-object v4, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->w:Lni;

    .line 145
    .line 146
    new-instance v5, Lni;

    .line 147
    .line 148
    const p4, 0x7f070411

    .line 149
    .line 150
    .line 151
    invoke-virtual {p2, p4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 152
    .line 153
    .line 154
    move-result p4

    .line 155
    const v0, 0x7f070410

    .line 156
    .line 157
    .line 158
    invoke-virtual {p2, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 159
    .line 160
    .line 161
    move-result p2

    .line 162
    invoke-direct {v5, p4, p2, p0}, Lni;-><init>(IILjava/lang/Object;)V

    .line 163
    .line 164
    .line 165
    iput-object v5, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->x:Lni;

    .line 166
    .line 167
    sget-object p2, Lpzq;->a:Lwyx;

    .line 168
    .line 169
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->getContext()Landroid/content/Context;

    .line 170
    .line 171
    .line 172
    move-result-object v1

    .line 173
    sget-object v6, Lpzq;->e:Lpzn;

    .line 174
    .line 175
    new-instance v0, Lpzo;

    .line 176
    .line 177
    invoke-direct/range {v0 .. v6}, Lpzo;-><init>(Landroid/content/Context;Landroid/view/LayoutInflater;Landroid/widget/FrameLayout;Lni;Lni;Lpzn;)V

    .line 178
    .line 179
    .line 180
    move-object p4, v0

    .line 181
    move-object p2, v6

    .line 182
    iput-object p4, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->q:Lpzo;

    .line 183
    .line 184
    sget-object v6, Lpzq;->g:Lpzn;

    .line 185
    .line 186
    new-instance v0, Lpzo;

    .line 187
    .line 188
    invoke-direct/range {v0 .. v6}, Lpzo;-><init>(Landroid/content/Context;Landroid/view/LayoutInflater;Landroid/widget/FrameLayout;Lni;Lni;Lpzn;)V

    .line 189
    .line 190
    .line 191
    move-object v9, v0

    .line 192
    iput-object v9, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->r:Lpzo;

    .line 193
    .line 194
    new-instance v0, Lpzo;

    .line 195
    .line 196
    invoke-direct/range {v0 .. v6}, Lpzo;-><init>(Landroid/content/Context;Landroid/view/LayoutInflater;Landroid/widget/FrameLayout;Lni;Lni;Lpzn;)V

    .line 197
    .line 198
    .line 199
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->s:Lpzo;

    .line 200
    .line 201
    new-instance v0, Lpzo;

    .line 202
    .line 203
    move-object v6, p2

    .line 204
    invoke-direct/range {v0 .. v6}, Lpzo;-><init>(Landroid/content/Context;Landroid/view/LayoutInflater;Landroid/widget/FrameLayout;Lni;Lni;Lpzn;)V

    .line 205
    .line 206
    .line 207
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->t:Lpzo;

    .line 208
    .line 209
    sget-object v6, Lpzq;->h:Lpzn;

    .line 210
    .line 211
    new-instance v0, Lpzo;

    .line 212
    .line 213
    invoke-direct/range {v0 .. v6}, Lpzo;-><init>(Landroid/content/Context;Landroid/view/LayoutInflater;Landroid/widget/FrameLayout;Lni;Lni;Lpzn;)V

    .line 214
    .line 215
    .line 216
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->u:Lpzo;

    .line 217
    .line 218
    sget-object v6, Lpzq;->f:Lpzn;

    .line 219
    .line 220
    new-instance v0, Lpzo;

    .line 221
    .line 222
    invoke-direct/range {v0 .. v6}, Lpzo;-><init>(Landroid/content/Context;Landroid/view/LayoutInflater;Landroid/widget/FrameLayout;Lni;Lni;Lpzn;)V

    .line 223
    .line 224
    .line 225
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->v:Lpzo;

    .line 226
    .line 227
    iput-object p4, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 228
    .line 229
    iput-object v9, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 230
    .line 231
    new-instance p2, Lpzk;

    .line 232
    .line 233
    invoke-direct {p2, p1}, Lpzk;-><init>(Landroid/content/Context;)V

    .line 234
    .line 235
    .line 236
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->i:Lpzk;

    .line 237
    .line 238
    iput-object v4, p2, Lpzk;->b:Lni;

    .line 239
    .line 240
    iput-object v5, p2, Lpzk;->c:Lni;

    .line 241
    .line 242
    invoke-virtual {p2, p3}, Lpzk;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {v8, p2}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 246
    .line 247
    .line 248
    invoke-virtual {p0, v7}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->setLayoutDirection(I)V

    .line 249
    .line 250
    .line 251
    return-void
.end method


# virtual methods
.method public final a()Lpzs;
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->p:Lpzs;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lpzs;

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->getContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-direct {v0, p0, p0, v1}, Lpzs;-><init>(Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->p:Lpzs;

    .line 15
    .line 16
    :cond_0
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    return-object v0
.end method

.method public final b()Lwyx;
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->r:Lpzo;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->t:Lpzo;

    .line 4
    .line 5
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->v:Lpzo;

    .line 6
    .line 7
    invoke-static {v0, v1, p0}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final c()Lwyx;
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->q:Lpzo;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->s:Lpzo;

    .line 4
    .line 5
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->u:Lpzo;

    .line 6
    .line 7
    invoke-static {v0, v1, p0}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final d()V
    .locals 6

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->n:I

    .line 2
    .line 3
    add-int/lit8 v1, v0, -0x2

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v0, :cond_7

    .line 7
    .line 8
    const/4 v0, -0x1

    .line 9
    if-eq v1, v0, :cond_0

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    new-instance p0, Ljava/lang/RuntimeException;

    .line 14
    .line 15
    invoke-direct {p0, v2, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 16
    .line 17
    .line 18
    throw p0

    .line 19
    :cond_0
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->q:Lpzo;

    .line 20
    .line 21
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 22
    .line 23
    iget v1, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->o:I

    .line 24
    .line 25
    add-int/lit8 v3, v1, -0x2

    .line 26
    .line 27
    if-eqz v1, :cond_6

    .line 28
    .line 29
    if-eq v3, v0, :cond_1

    .line 30
    .line 31
    if-eqz v3, :cond_1

    .line 32
    .line 33
    new-instance p0, Ljava/lang/RuntimeException;

    .line 34
    .line 35
    invoke-direct {p0, v2, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 36
    .line 37
    .line 38
    throw p0

    .line 39
    :cond_1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->r:Lpzo;

    .line 40
    .line 41
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 42
    .line 43
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->c()Lwyx;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    move-object v1, v0

    .line 48
    check-cast v1, Lxed;

    .line 49
    .line 50
    iget v1, v1, Lxed;->d:I

    .line 51
    .line 52
    const/4 v2, 0x0

    .line 53
    move v3, v2

    .line 54
    :goto_0
    if-ge v3, v1, :cond_3

    .line 55
    .line 56
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    check-cast v4, Lpzo;

    .line 61
    .line 62
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 63
    .line 64
    if-eq v4, v5, :cond_2

    .line 65
    .line 66
    invoke-virtual {v4, v2}, Lpzo;->f(Z)V

    .line 67
    .line 68
    .line 69
    :cond_2
    add-int/lit8 v3, v3, 0x1

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_3
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->b()Lwyx;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    move-object v1, v0

    .line 77
    check-cast v1, Lxed;

    .line 78
    .line 79
    iget v1, v1, Lxed;->d:I

    .line 80
    .line 81
    move v3, v2

    .line 82
    :goto_1
    if-ge v3, v1, :cond_5

    .line 83
    .line 84
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    check-cast v4, Lpzo;

    .line 89
    .line 90
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 91
    .line 92
    if-eq v4, v5, :cond_4

    .line 93
    .line 94
    invoke-virtual {v4, v2}, Lpzo;->f(Z)V

    .line 95
    .line 96
    .line 97
    :cond_4
    add-int/lit8 v3, v3, 0x1

    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_5
    return-void

    .line 101
    :cond_6
    throw v2

    .line 102
    :cond_7
    throw v2
.end method

.method public final e()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->a()Lpzs;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lpzs;->b()Z

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->b:Landroid/widget/FrameLayout;

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->removeAllViews()V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->l:Ljava/util/Map;

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    invoke-virtual {v0, v1}, Lpzo;->f(Z)V

    .line 22
    .line 23
    .line 24
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lpzo;->f(Z)V

    .line 27
    .line 28
    .line 29
    const/4 v0, 0x2

    .line 30
    iput v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->n:I

    .line 31
    .line 32
    iput v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->o:I

    .line 33
    .line 34
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->d()V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->f()V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final f()V
    .locals 4

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1d

    .line 4
    .line 5
    if-lt v0, v1, :cond_2

    .line 6
    .line 7
    new-instance v0, Lwys;

    .line 8
    .line 9
    const/4 v1, 0x4

    .line 10
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 14
    .line 15
    invoke-virtual {v1}, Lpzo;->b()Lwrk;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 20
    .line 21
    invoke-virtual {v2}, Lpzo;->b()Lwrk;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-eqz v3, :cond_0

    .line 30
    .line 31
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-eqz v1, :cond_1

    .line 43
    .line 44
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    :cond_1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->c:Landroid/widget/FrameLayout;

    .line 52
    .line 53
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    invoke-static {p0, v0}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/widget/FrameLayout;Ljava/util/List;)V

    .line 58
    .line 59
    .line 60
    :cond_2
    return-void
.end method

.method public final g(I)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->k:Z

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    if-eqz p1, :cond_1

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    const/16 v0, 0x9

    .line 11
    .line 12
    if-eq p1, v0, :cond_0

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 v0, 0x3

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    const/4 v0, 0x2

    .line 19
    :goto_0
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-interface {v1, p0, v0}, Lpxm;->d(Landroid/view/View;I)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->c:Landroid/widget/FrameLayout;

    .line 27
    .line 28
    invoke-virtual {p0, p1}, Landroid/widget/FrameLayout;->performHapticFeedback(I)Z

    .line 29
    .line 30
    .line 31
    :cond_2
    return-void
.end method
