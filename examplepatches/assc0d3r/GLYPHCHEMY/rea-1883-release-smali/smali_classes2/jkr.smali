.class final Ljkr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loiq;


# instance fields
.field final synthetic a:I

.field final synthetic b:Ljkt;


# direct methods
.method public constructor <init>(Ljkt;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljkr;->a:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljkr;->b:Ljkt;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 4

    .line 1
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Ljkr;->b:Ljkt;

    .line 6
    .line 7
    iget-object v2, v1, Ljkt;->s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    invoke-interface {v0, v2, v3}, Lpxm;->d(Landroid/view/View;I)V

    .line 11
    .line 12
    .line 13
    iget-object v0, v1, Ljkt;->t:Ljks;

    .line 14
    .line 15
    iget p0, p0, Ljkr;->a:I

    .line 16
    .line 17
    invoke-interface {v0, p1, p0, v3}, Ljks;->a(Landroid/view/View;IZ)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final onHover(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final onLongClick(Landroid/view/View;)Z
    .locals 14

    .line 1
    iget-object p0, p0, Ljkr;->b:Ljkt;

    .line 2
    .line 3
    iget-object v1, p0, Ljkt;->s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 4
    .line 5
    iget-object v3, v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->b:Lwyx;

    .line 6
    .line 7
    invoke-virtual {v3}, Lwyx;->size()I

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    const/4 v0, 0x0

    .line 12
    const/4 v13, 0x1

    .line 13
    if-le p1, v13, :cond_2

    .line 14
    .line 15
    iget-object p1, p0, Ljkt;->z:Landroid/view/View;

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    const/high16 v2, 0x3f800000    # 1.0f

    .line 20
    .line 21
    iput v2, p0, Ljkt;->A:F

    .line 22
    .line 23
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    iget v2, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 28
    .line 29
    if-lez v2, :cond_0

    .line 30
    .line 31
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    int-to-float v2, v2

    .line 36
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    iget v4, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 41
    .line 42
    int-to-float v4, v4

    .line 43
    div-float/2addr v2, v4

    .line 44
    iput v2, p0, Ljkt;->A:F

    .line 45
    .line 46
    :cond_0
    iget-object v2, p0, Ljkt;->y:Lmrd;

    .line 47
    .line 48
    const v4, 0x7f140859

    .line 49
    .line 50
    .line 51
    invoke-interface {v2, v4}, Lmrd;->f(I)V

    .line 52
    .line 53
    .line 54
    iget-object v2, p0, Ljkt;->w:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 55
    .line 56
    invoke-virtual {v2, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 57
    .line 58
    .line 59
    iget-object v2, p0, Ljkt;->t:Ljks;

    .line 60
    .line 61
    check-cast v2, Ljlh;

    .line 62
    .line 63
    iput-object p0, v2, Ljlh;->m:Ljkt;

    .line 64
    .line 65
    move v2, v0

    .line 66
    iget-object v0, p0, Ljkt;->C:Logv;

    .line 67
    .line 68
    move-object v4, v0

    .line 69
    check-cast v4, Lhaf;

    .line 70
    .line 71
    invoke-virtual {v4}, Lhaf;->c()V

    .line 72
    .line 73
    .line 74
    const/4 v4, 0x2

    .line 75
    new-array v4, v4, [I

    .line 76
    .line 77
    if-eqz p1, :cond_1

    .line 78
    .line 79
    invoke-virtual {p1, v4}, Landroid/view/View;->getLocationInWindow([I)V

    .line 80
    .line 81
    .line 82
    aget v5, v4, v2

    .line 83
    .line 84
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    add-int/2addr v5, p1

    .line 89
    aput v5, v4, v13

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_1
    aput v2, v4, v2

    .line 93
    .line 94
    iget-object p1, p0, Ljkt;->u:Landroid/content/Context;

    .line 95
    .line 96
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    invoke-virtual {p1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    iget p1, p1, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 105
    .line 106
    aput p1, v4, v13

    .line 107
    .line 108
    :goto_0
    iget-object p1, p0, Ljkt;->u:Landroid/content/Context;

    .line 109
    .line 110
    iget-object v5, p0, Ljkt;->x:Ljava/util/function/Supplier;

    .line 111
    .line 112
    sget-object v6, Ljet;->a:Lomh;

    .line 113
    .line 114
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v6

    .line 118
    check-cast v6, Ljava/lang/Long;

    .line 119
    .line 120
    invoke-virtual {v6}, Ljava/lang/Long;->intValue()I

    .line 121
    .line 122
    .line 123
    move-result v6

    .line 124
    invoke-static {p1, v5, v6}, Lnrp;->n(Landroid/content/Context;Ljava/util/function/Supplier;I)F

    .line 125
    .line 126
    .line 127
    move-result v5

    .line 128
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 129
    .line 130
    .line 131
    move-result-object v6

    .line 132
    const v7, 0x7f070181

    .line 133
    .line 134
    .line 135
    invoke-virtual {v6, v7}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 136
    .line 137
    .line 138
    move-result v6

    .line 139
    int-to-float v6, v6

    .line 140
    mul-float/2addr v6, v5

    .line 141
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 142
    .line 143
    .line 144
    move-result v6

    .line 145
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    const v7, 0x7f07017e

    .line 150
    .line 151
    .line 152
    invoke-virtual {p1, v7}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 153
    .line 154
    .line 155
    move-result p1

    .line 156
    int-to-float p1, p1

    .line 157
    mul-float/2addr p1, v5

    .line 158
    move v5, v2

    .line 159
    iget-object v2, p0, Ljkt;->v:Landroid/support/v7/widget/RecyclerView;

    .line 160
    .line 161
    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    .line 162
    .line 163
    .line 164
    move-result v7

    .line 165
    move-object p1, v4

    .line 166
    new-instance v4, Ljkq;

    .line 167
    .line 168
    invoke-direct {v4, p0, v5}, Ljkq;-><init>(Ljava/lang/Object;I)V

    .line 169
    .line 170
    .line 171
    iget p0, p0, Ljkt;->A:F

    .line 172
    .line 173
    const/high16 v8, 0x3fc00000    # 1.5f

    .line 174
    .line 175
    mul-float/2addr p0, v8

    .line 176
    iget v8, v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->a:F

    .line 177
    .line 178
    aget v9, p1, v5

    .line 179
    .line 180
    aget v10, p1, v13

    .line 181
    .line 182
    iget-object v11, v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 183
    .line 184
    const/4 v12, 0x0

    .line 185
    move v5, p0

    .line 186
    invoke-virtual/range {v0 .. v12}, Logv;->f(Landroid/view/View;Landroid/view/View;Lwyx;Landroid/widget/PopupWindow$OnDismissListener;FIIFIILoip;Ljava/lang/CharSequence;)V

    .line 187
    .line 188
    .line 189
    move v0, v13

    .line 190
    :cond_2
    return v0
.end method

.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
