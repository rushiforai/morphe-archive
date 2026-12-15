.class public final Ljkt;
.super Lrek;
.source "PG"


# static fields
.field public static final synthetic D:I


# instance fields
.field public A:F

.field public B:I

.field public final C:Logv;

.field private final E:Landroid/widget/ImageView;

.field private final F:Ljko;

.field public final s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

.field public final t:Ljks;

.field public final u:Landroid/content/Context;

.field public final v:Landroid/support/v7/widget/RecyclerView;

.field public final w:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final x:Ljava/util/function/Supplier;

.field public final y:Lmrd;

.field public final z:Landroid/view/View;


# direct methods
.method public constructor <init>(Landroid/view/View;Ljks;Ljko;Landroid/support/v7/widget/RecyclerView;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/util/function/Supplier;Lpnq;)V
    .locals 10

    .line 1
    move-object/from16 v0, p6

    .line 2
    .line 3
    invoke-direct/range {p0 .. p1}, Lrek;-><init>(Landroid/view/View;)V

    .line 4
    .line 5
    .line 6
    const/high16 v1, 0x3f800000    # 1.0f

    .line 7
    .line 8
    iput v1, p0, Ljkt;->A:F

    .line 9
    .line 10
    const v1, 0x7f0b05e9

    .line 11
    .line 12
    .line 13
    invoke-static {p1, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 18
    .line 19
    iput-object v1, p0, Ljkt;->s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 20
    .line 21
    const v2, 0x7f0b2a1c

    .line 22
    .line 23
    .line 24
    invoke-static {p1, v2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, Landroid/widget/ImageView;

    .line 29
    .line 30
    iput-object v2, p0, Ljkt;->E:Landroid/widget/ImageView;

    .line 31
    .line 32
    new-instance v3, Landroid/view/ContextThemeWrapper;

    .line 33
    .line 34
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    const v4, 0x7f1502c8

    .line 39
    .line 40
    .line 41
    invoke-direct {v3, p1, v4}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 42
    .line 43
    .line 44
    iput-object v3, p0, Ljkt;->u:Landroid/content/Context;

    .line 45
    .line 46
    iput-object v0, p0, Ljkt;->x:Ljava/util/function/Supplier;

    .line 47
    .line 48
    invoke-interface/range {p7 .. p7}, Lpnq;->dB()Lmrd;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    iput-object p1, p0, Ljkt;->y:Lmrd;

    .line 53
    .line 54
    sget-object p1, Ljet;->a:Lomh;

    .line 55
    .line 56
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    check-cast p1, Ljava/lang/Long;

    .line 61
    .line 62
    invoke-virtual {p1}, Ljava/lang/Long;->intValue()I

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    invoke-static {v3, v0, p1}, Lnrp;->n(Landroid/content/Context;Ljava/util/function/Supplier;I)F

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getPaddingLeft()I

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    int-to-float v0, v0

    .line 75
    div-float/2addr v0, p1

    .line 76
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getPaddingTop()I

    .line 77
    .line 78
    .line 79
    move-result v4

    .line 80
    int-to-float v4, v4

    .line 81
    div-float/2addr v4, p1

    .line 82
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getPaddingRight()I

    .line 83
    .line 84
    .line 85
    move-result v5

    .line 86
    int-to-float v5, v5

    .line 87
    div-float/2addr v5, p1

    .line 88
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getPaddingBottom()I

    .line 89
    .line 90
    .line 91
    move-result v6

    .line 92
    int-to-float v6, v6

    .line 93
    div-float/2addr v6, p1

    .line 94
    float-to-int v0, v0

    .line 95
    float-to-int v4, v4

    .line 96
    float-to-int v5, v5

    .line 97
    float-to-int v6, v6

    .line 98
    invoke-virtual {v1, v0, v4, v5, v6}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setPadding(IIII)V

    .line 99
    .line 100
    .line 101
    iget v0, v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->a:F

    .line 102
    .line 103
    mul-float/2addr v0, p1

    .line 104
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->d(F)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v2}, Landroid/widget/ImageView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    instance-of v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 112
    .line 113
    if-eqz v1, :cond_0

    .line 114
    .line 115
    move-object v1, v0

    .line 116
    check-cast v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 117
    .line 118
    iget v4, v1, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 119
    .line 120
    int-to-float v4, v4

    .line 121
    div-float/2addr v4, p1

    .line 122
    iget v5, v1, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 123
    .line 124
    int-to-float v5, v5

    .line 125
    div-float/2addr v5, p1

    .line 126
    iget v6, v1, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 127
    .line 128
    int-to-float v6, v6

    .line 129
    div-float/2addr v6, p1

    .line 130
    iget v7, v1, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 131
    .line 132
    int-to-float v7, v7

    .line 133
    div-float/2addr v7, p1

    .line 134
    float-to-int p1, v4

    .line 135
    float-to-int v4, v5

    .line 136
    float-to-int v5, v6

    .line 137
    float-to-int v6, v7

    .line 138
    invoke-virtual {v1, p1, v4, v5, v6}, Landroid/view/ViewGroup$MarginLayoutParams;->setMargins(IIII)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v2, v0}, Landroid/widget/ImageView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 142
    .line 143
    .line 144
    :cond_0
    iput-object p2, p0, Ljkt;->t:Ljks;

    .line 145
    .line 146
    iput-object p3, p0, Ljkt;->F:Ljko;

    .line 147
    .line 148
    iput-object p4, p0, Ljkt;->v:Landroid/support/v7/widget/RecyclerView;

    .line 149
    .line 150
    iput-object p5, p0, Ljkt;->w:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 151
    .line 152
    new-instance v4, Lfqt;

    .line 153
    .line 154
    const/16 v8, 0x11

    .line 155
    .line 156
    const/4 v9, 0x0

    .line 157
    move-object v5, p0

    .line 158
    move-object v6, p2

    .line 159
    move-object v7, p3

    .line 160
    invoke-direct/range {v4 .. v9}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 161
    .line 162
    .line 163
    new-instance p1, Lhaf;

    .line 164
    .line 165
    move-object/from16 p2, p7

    .line 166
    .line 167
    invoke-direct {p1, v3, p2}, Lhaf;-><init>(Landroid/content/Context;Lpnq;)V

    .line 168
    .line 169
    .line 170
    iput-object p1, p0, Ljkt;->C:Logv;

    .line 171
    .line 172
    const/4 p2, 0x1

    .line 173
    iput-boolean p2, p1, Logv;->d:Z

    .line 174
    .line 175
    iput-object v4, p1, Logv;->c:Landroid/view/View$OnClickListener;

    .line 176
    .line 177
    const/4 p1, 0x0

    .line 178
    if-eqz p4, :cond_2

    .line 179
    .line 180
    invoke-virtual {p4}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 181
    .line 182
    .line 183
    move-result-object p2

    .line 184
    :goto_0
    if-eqz p2, :cond_2

    .line 185
    .line 186
    instance-of p3, p2, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 187
    .line 188
    if-eqz p3, :cond_1

    .line 189
    .line 190
    move-object p1, p2

    .line 191
    check-cast p1, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 192
    .line 193
    goto :goto_1

    .line 194
    :cond_1
    invoke-interface {p2}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 195
    .line 196
    .line 197
    move-result-object p2

    .line 198
    goto :goto_0

    .line 199
    :cond_2
    :goto_1
    iput-object p1, p0, Ljkt;->z:Landroid/view/View;

    .line 200
    .line 201
    return-void
.end method


# virtual methods
.method public final synthetic G(Ljava/lang/Object;I)V
    .locals 3

    .line 1
    check-cast p1, Ljld;

    .line 2
    .line 3
    invoke-static {}, Loip;->a()Loio;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p1}, Ljld;->b()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget-object v2, p0, Ljkt;->F:Ljko;

    .line 12
    .line 13
    invoke-virtual {v2, v1}, Ljko;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-virtual {v0, v1}, Loio;->d(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, p2}, Loio;->h(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Loio;->a()Loip;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iget-object v1, p0, Ljkt;->s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 28
    .line 29
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->e(Loip;)V

    .line 30
    .line 31
    .line 32
    iput p2, p0, Ljkt;->B:I

    .line 33
    .line 34
    invoke-virtual {p1}, Ljld;->b()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iget-object v0, v2, Ljko;->h:Loia;

    .line 39
    .line 40
    iget-object v0, v2, Ljko;->e:Lhac;

    .line 41
    .line 42
    invoke-virtual {v0}, Lhac;->d()Loee;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-virtual {v0, p1}, Loee;->h(Ljava/lang/String;)Lwyx;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    iget-object v0, v2, Ljko;->g:Lohs;

    .line 51
    .line 52
    invoke-static {p1, v0}, Loia;->c(Lwyx;Lohs;)Lwyx;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    move-object v0, p1

    .line 57
    check-cast v0, Lxed;

    .line 58
    .line 59
    iget v0, v0, Lxed;->d:I

    .line 60
    .line 61
    const/4 v2, 0x1

    .line 62
    if-le v0, v2, :cond_0

    .line 63
    .line 64
    iput-object p1, v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->b:Lwyx;

    .line 65
    .line 66
    iget-object p1, p0, Ljkt;->E:Landroid/widget/ImageView;

    .line 67
    .line 68
    iget-object v0, p0, Ljkt;->u:Landroid/content/Context;

    .line 69
    .line 70
    const v2, 0x7f0400ec

    .line 71
    .line 72
    .line 73
    invoke-static {v0, v2}, Lslw;->k(Landroid/content/Context;I)I

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    invoke-virtual {p1, v0}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 78
    .line 79
    .line 80
    const/4 v0, 0x0

    .line 81
    invoke-virtual {p1, v0}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 82
    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_0
    sget-object p1, Lxed;->a:Lwyx;

    .line 86
    .line 87
    iput-object p1, v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->b:Lwyx;

    .line 88
    .line 89
    iget-object p1, p0, Ljkt;->E:Landroid/widget/ImageView;

    .line 90
    .line 91
    const/4 v0, 0x0

    .line 92
    invoke-virtual {p1, v0}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 93
    .line 94
    .line 95
    const/16 v0, 0x8

    .line 96
    .line 97
    invoke-virtual {p1, v0}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 98
    .line 99
    .line 100
    :goto_0
    new-instance p1, Ljkr;

    .line 101
    .line 102
    invoke-direct {p1, p0, p2}, Ljkr;-><init>(Ljkt;I)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v1, p1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->f(Loiq;)V

    .line 106
    .line 107
    .line 108
    return-void
.end method

.method public final H()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljkt;->y:Lmrd;

    .line 2
    .line 3
    const v1, 0x7f1401ae

    .line 4
    .line 5
    .line 6
    invoke-interface {v0, v1}, Lmrd;->f(I)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Ljkt;->w:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Ljkt;->t:Ljks;

    .line 16
    .line 17
    check-cast p0, Ljlh;

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput-object v0, p0, Ljlh;->m:Ljkt;

    .line 21
    .line 22
    return-void
.end method

.method public final I()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljkt;->C:Logv;

    .line 2
    .line 3
    check-cast v0, Lhaf;

    .line 4
    .line 5
    invoke-virtual {v0}, Lhaf;->c()V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ljkt;->s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->f(Loiq;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
