.class public final Lqyj;
.super Lqxa;
.source "PG"


# instance fields
.field private final g:Ljava/util/LinkedHashMap;

.field private final h:[I


# direct methods
.method public constructor <init>(Lqxp;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lqxa;-><init>(Lqxp;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Ljava/util/LinkedHashMap;

    .line 5
    .line 6
    invoke-direct {p1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lqyj;->g:Ljava/util/LinkedHashMap;

    .line 10
    .line 11
    const/4 p1, 0x2

    .line 12
    new-array p1, p1, [I

    .line 13
    .line 14
    iput-object p1, p0, Lqyj;->h:[I

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final A(Landroid/view/View;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lqyj;->g:Ljava/util/LinkedHashMap;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Landroid/widget/PopupWindow;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Landroid/widget/PopupWindow;->isShowing()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-super {p0, p1}, Lqxa;->A(Landroid/view/View;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method public final I()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lqyj;->g:Ljava/util/LinkedHashMap;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/LinkedHashMap;->keySet()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method protected final K(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lqyj;->g:Ljava/util/LinkedHashMap;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Landroid/widget/PopupWindow;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Landroid/widget/PopupWindow;->dismiss()V

    .line 12
    .line 13
    .line 14
    invoke-static {p1}, Lqyj;->L(Landroid/view/View;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, p1}, Ljava/util/LinkedHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method protected final O()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected final S(Landroid/view/View;[FLqyi;Z)V
    .locals 6

    .line 1
    iget-object p4, p0, Lqxa;->e:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p4, :cond_6

    .line 4
    .line 5
    iget-object v0, p0, Lqyj;->g:Ljava/util/LinkedHashMap;

    .line 6
    .line 7
    invoke-virtual {v0, p1}, Ljava/util/LinkedHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Landroid/widget/PopupWindow;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    iget-object v1, p0, Lqyj;->d:Lqxp;

    .line 17
    .line 18
    new-instance v3, Landroid/widget/FrameLayout;

    .line 19
    .line 20
    invoke-interface {v1}, Lqxp;->T()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-direct {v3, v1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 25
    .line 26
    .line 27
    invoke-static {v3}, Lqyj;->R(Landroid/widget/FrameLayout;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v3, p1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v3, v2}, Landroid/widget/FrameLayout;->setLayoutDirection(I)V

    .line 34
    .line 35
    .line 36
    new-instance v1, Landroid/widget/PopupWindow;

    .line 37
    .line 38
    const/4 v4, -0x2

    .line 39
    invoke-direct {v1, v3, v4, v4, v2}, Landroid/widget/PopupWindow;-><init>(Landroid/view/View;IIZ)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p1}, Landroid/view/View;->isEnabled()Z

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    invoke-virtual {v1, v3}, Landroid/widget/PopupWindow;->setTouchable(Z)V

    .line 47
    .line 48
    .line 49
    :cond_0
    invoke-virtual {v0, p1, v1}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    invoke-virtual {v1, v2}, Landroid/widget/PopupWindow;->setClippingEnabled(Z)V

    .line 53
    .line 54
    .line 55
    iget-object v0, p3, Lqyi;->y:Lqxh;

    .line 56
    .line 57
    const/4 v3, 0x1

    .line 58
    if-eqz v0, :cond_1

    .line 59
    .line 60
    invoke-virtual {v1, v3}, Landroid/widget/PopupWindow;->setOutsideTouchable(Z)V

    .line 61
    .line 62
    .line 63
    new-instance v4, Landroid/graphics/drawable/ColorDrawable;

    .line 64
    .line 65
    invoke-direct {v4, v2}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v1, v4}, Landroid/widget/PopupWindow;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 69
    .line 70
    .line 71
    new-instance v4, Leyp;

    .line 72
    .line 73
    const/16 v5, 0xf

    .line 74
    .line 75
    invoke-direct {v4, v0, v5}, Leyp;-><init>(Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v1, v4}, Landroid/widget/PopupWindow;->setTouchInterceptor(Landroid/view/View$OnTouchListener;)V

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_1
    invoke-virtual {v1, v2}, Landroid/widget/PopupWindow;->setOutsideTouchable(Z)V

    .line 83
    .line 84
    .line 85
    const/4 v0, 0x0

    .line 86
    invoke-virtual {v1, v0}, Landroid/widget/PopupWindow;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {v1, v0}, Landroid/widget/PopupWindow;->setTouchInterceptor(Landroid/view/View$OnTouchListener;)V

    .line 90
    .line 91
    .line 92
    :goto_0
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    check-cast p1, Landroid/widget/FrameLayout$LayoutParams;

    .line 97
    .line 98
    const v0, 0x800033

    .line 99
    .line 100
    .line 101
    iput v0, p1, Landroid/widget/FrameLayout$LayoutParams;->gravity:I

    .line 102
    .line 103
    iget-boolean p3, p3, Lqyi;->J:Z

    .line 104
    .line 105
    if-eqz p3, :cond_2

    .line 106
    .line 107
    iget p3, p1, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 108
    .line 109
    invoke-virtual {v1, p3}, Landroid/widget/PopupWindow;->setWidth(I)V

    .line 110
    .line 111
    .line 112
    iget p1, p1, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 113
    .line 114
    invoke-virtual {v1, p1}, Landroid/widget/PopupWindow;->setHeight(I)V

    .line 115
    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_2
    iget p3, p1, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 119
    .line 120
    const/4 v0, -0x1

    .line 121
    if-ne p3, v0, :cond_3

    .line 122
    .line 123
    invoke-virtual {v1, v0}, Landroid/widget/PopupWindow;->setWidth(I)V

    .line 124
    .line 125
    .line 126
    :cond_3
    iget p1, p1, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 127
    .line 128
    if-ne p1, v0, :cond_4

    .line 129
    .line 130
    invoke-virtual {v1, v0}, Landroid/widget/PopupWindow;->setHeight(I)V

    .line 131
    .line 132
    .line 133
    :cond_4
    :goto_1
    iget-object p0, p0, Lqyj;->h:[I

    .line 134
    .line 135
    invoke-static {p4, p0}, Ltrw;->v(Landroid/view/View;[I)V

    .line 136
    .line 137
    .line 138
    aget p1, p2, v2

    .line 139
    .line 140
    aget p3, p0, v2

    .line 141
    .line 142
    int-to-float p3, p3

    .line 143
    sub-float/2addr p1, p3

    .line 144
    aput p1, p2, v2

    .line 145
    .line 146
    aget p1, p2, v3

    .line 147
    .line 148
    aget p0, p0, v3

    .line 149
    .line 150
    int-to-float p0, p0

    .line 151
    sub-float/2addr p1, p0

    .line 152
    aput p1, p2, v3

    .line 153
    .line 154
    invoke-virtual {v1}, Landroid/widget/PopupWindow;->isShowing()Z

    .line 155
    .line 156
    .line 157
    move-result p0

    .line 158
    if-nez p0, :cond_5

    .line 159
    .line 160
    aget p0, p2, v2

    .line 161
    .line 162
    float-to-int p0, p0

    .line 163
    aget p1, p2, v3

    .line 164
    .line 165
    float-to-int p1, p1

    .line 166
    invoke-virtual {v1, p4, v2, p0, p1}, Landroid/widget/PopupWindow;->showAtLocation(Landroid/view/View;III)V

    .line 167
    .line 168
    .line 169
    goto :goto_2

    .line 170
    :cond_5
    aget p0, p2, v2

    .line 171
    .line 172
    float-to-int p0, p0

    .line 173
    aget p1, p2, v3

    .line 174
    .line 175
    float-to-int p1, p1

    .line 176
    invoke-virtual {v1}, Landroid/widget/PopupWindow;->getWidth()I

    .line 177
    .line 178
    .line 179
    move-result p2

    .line 180
    invoke-virtual {v1}, Landroid/widget/PopupWindow;->getHeight()I

    .line 181
    .line 182
    .line 183
    move-result p3

    .line 184
    invoke-virtual {v1, p0, p1, p2, p3}, Landroid/widget/PopupWindow;->update(IIII)V

    .line 185
    .line 186
    .line 187
    :cond_6
    :goto_2
    return-void
.end method

.method public final a()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lqxa;->e:Landroid/view/View;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lrfl;->j()Landroid/view/View;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final g()V
    .locals 4

    .line 1
    iget-object v0, p0, Lqyj;->g:Ljava/util/LinkedHashMap;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/LinkedHashMap;->entrySet()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Ljava/util/Map$Entry;

    .line 22
    .line 23
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast v3, Landroid/widget/PopupWindow;

    .line 28
    .line 29
    invoke-virtual {v3}, Landroid/widget/PopupWindow;->dismiss()V

    .line 30
    .line 31
    .line 32
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    check-cast v2, Landroid/view/View;

    .line 37
    .line 38
    invoke-static {v2}, Lqyj;->L(Landroid/view/View;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-virtual {v0}, Ljava/util/LinkedHashMap;->clear()V

    .line 43
    .line 44
    .line 45
    invoke-super {p0}, Lqxa;->g()V

    .line 46
    .line 47
    .line 48
    return-void
.end method

.method public final bridge synthetic onAnimationCancel(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final bridge synthetic onAnimationRepeat(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final bridge synthetic onAnimationStart(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final y(Landroid/view/View;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqyj;->g:Ljava/util/LinkedHashMap;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method
