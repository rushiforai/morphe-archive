.class public final Lkch;
.super Lku;
.source "PG"


# static fields
.field public static final synthetic y:I


# instance fields
.field public final s:Z

.field public final t:Landroid/view/View;

.field public u:Z

.field public v:Lkbk;

.field public w:Lkbi;

.field public final x:Lkcn;


# direct methods
.method public constructor <init>(Landroid/view/ViewGroup;Ljava/util/function/Function;Ljava/util/function/Function;ILkcn;)V
    .locals 4

    .line 1
    invoke-static {p4}, Lkch;->G(I)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, 0x7f0b0419

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const-string v3, "layout_inflater"

    .line 16
    .line 17
    invoke-virtual {v0, v3}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    instance-of v3, v0, Landroid/view/LayoutInflater;

    .line 22
    .line 23
    if-eqz v3, :cond_1

    .line 24
    .line 25
    check-cast v0, Landroid/view/LayoutInflater;

    .line 26
    .line 27
    const p3, 0x7f0e0189

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0, p3, p1, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 31
    .line 32
    .line 33
    move-result-object p3

    .line 34
    invoke-virtual {p3, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Landroid/widget/FrameLayout;

    .line 39
    .line 40
    invoke-static {p2, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    check-cast p1, Landroid/view/View;

    .line 45
    .line 46
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 47
    .line 48
    .line 49
    move-result-object p2

    .line 50
    instance-of v3, p2, Landroid/view/ViewGroup;

    .line 51
    .line 52
    if-eqz v3, :cond_0

    .line 53
    .line 54
    check-cast p2, Landroid/view/ViewGroup;

    .line 55
    .line 56
    invoke-virtual {p2, p1}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 57
    .line 58
    .line 59
    :cond_0
    invoke-virtual {v0, p1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 60
    .line 61
    .line 62
    const/4 p2, 0x0

    .line 63
    invoke-virtual {p1, p2}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p3, v2}, Landroid/view/View;->setClipToOutline(Z)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    invoke-static {p3, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    move-object p3, p1

    .line 75
    check-cast p3, Lcom/google/android/libraries/inputmethod/widgets/positionable/PositionableFrameLayout;

    .line 76
    .line 77
    invoke-static {p2, p3}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    check-cast p1, Landroid/view/View;

    .line 82
    .line 83
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 84
    .line 85
    .line 86
    move-result-object p2

    .line 87
    instance-of v0, p2, Landroid/view/ViewGroup;

    .line 88
    .line 89
    if-eqz v0, :cond_2

    .line 90
    .line 91
    check-cast p2, Landroid/view/ViewGroup;

    .line 92
    .line 93
    invoke-virtual {p2, p1}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 94
    .line 95
    .line 96
    :cond_2
    invoke-virtual {p3, p1}, Lcom/google/android/libraries/inputmethod/widgets/positionable/PositionableFrameLayout;->addView(Landroid/view/View;)V

    .line 97
    .line 98
    .line 99
    :goto_0
    invoke-direct {p0, p3}, Lku;-><init>(Landroid/view/View;)V

    .line 100
    .line 101
    .line 102
    invoke-static {p4}, Lkch;->G(I)Z

    .line 103
    .line 104
    .line 105
    move-result p1

    .line 106
    iput-boolean p1, p0, Lkch;->s:Z

    .line 107
    .line 108
    iget-object p2, p0, Lkch;->a:Landroid/view/View;

    .line 109
    .line 110
    if-eqz p1, :cond_3

    .line 111
    .line 112
    invoke-virtual {p2, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    check-cast p1, Landroid/widget/FrameLayout;

    .line 117
    .line 118
    invoke-virtual {p1, v2}, Landroid/widget/FrameLayout;->getChildAt(I)Landroid/view/View;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    goto :goto_1

    .line 123
    :cond_3
    check-cast p2, Landroid/view/ViewGroup;

    .line 124
    .line 125
    invoke-virtual {p2, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    :goto_1
    iput-object p1, p0, Lkch;->t:Landroid/view/View;

    .line 130
    .line 131
    iput-object p5, p0, Lkch;->x:Lkcn;

    .line 132
    .line 133
    new-instance p1, Lkai;

    .line 134
    .line 135
    const/16 p2, 0x8

    .line 136
    .line 137
    invoke-direct {p1, p0, p2}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 138
    .line 139
    .line 140
    iput-object p1, p5, Lkcn;->b:Ljava/lang/Runnable;

    .line 141
    .line 142
    return-void
.end method

.method private static G(I)Z
    .locals 1

    .line 1
    const/high16 v0, 0x40000000    # 2.0f

    .line 2
    .line 3
    and-int/2addr p0, v0

    .line 4
    if-ne p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method


# virtual methods
.method public final F()V
    .locals 11

    .line 1
    iget-boolean v0, p0, Lkch;->u:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_6

    .line 5
    .line 6
    iget-object v0, p0, Lkch;->w:Lkbi;

    .line 7
    .line 8
    if-eqz v0, :cond_7

    .line 9
    .line 10
    const/4 v2, 0x1

    .line 11
    iput-boolean v2, p0, Lkch;->u:Z

    .line 12
    .line 13
    iget-object v3, p0, Lkch;->x:Lkcn;

    .line 14
    .line 15
    iget-object p0, p0, Lkch;->a:Landroid/view/View;

    .line 16
    .line 17
    iget-object v4, v3, Lkcn;->d:Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;

    .line 18
    .line 19
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->r:Ljava/lang/Runnable;

    .line 20
    .line 21
    if-eqz v5, :cond_0

    .line 22
    .line 23
    invoke-interface {v5}, Ljava/lang/Runnable;->run()V

    .line 24
    .line 25
    .line 26
    :cond_0
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->h:Landroid/widget/FrameLayout;

    .line 27
    .line 28
    if-nez v5, :cond_1

    .line 29
    .line 30
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->z:Lpnq;

    .line 31
    .line 32
    iget-object v6, v3, Lkcn;->c:Landroid/support/v7/widget/RecyclerView;

    .line 33
    .line 34
    invoke-interface {v5}, Lpnq;->E()Lqxf;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    invoke-virtual {v6}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 39
    .line 40
    .line 41
    move-result-object v6

    .line 42
    const v7, 0x7f0e00a4

    .line 43
    .line 44
    .line 45
    invoke-interface {v5, v6, v7}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 46
    .line 47
    .line 48
    move-result-object v5

    .line 49
    check-cast v5, Landroid/widget/FrameLayout;

    .line 50
    .line 51
    iput-object v5, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->h:Landroid/widget/FrameLayout;

    .line 52
    .line 53
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->h:Landroid/widget/FrameLayout;

    .line 54
    .line 55
    invoke-virtual {v5, v2}, Landroid/widget/FrameLayout;->setEnabled(Z)V

    .line 56
    .line 57
    .line 58
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->h:Landroid/widget/FrameLayout;

    .line 59
    .line 60
    invoke-virtual {v5, v2}, Landroid/widget/FrameLayout;->setClickable(Z)V

    .line 61
    .line 62
    .line 63
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->h:Landroid/widget/FrameLayout;

    .line 64
    .line 65
    invoke-static {v5, v1}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->R(Landroid/view/View;Z)V

    .line 66
    .line 67
    .line 68
    :cond_1
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->h:Landroid/widget/FrameLayout;

    .line 69
    .line 70
    iget-object v6, v3, Lkcn;->e:Ljz;

    .line 71
    .line 72
    if-nez v6, :cond_2

    .line 73
    .line 74
    new-instance v6, Lkcm;

    .line 75
    .line 76
    invoke-direct {v6, v3}, Lkcm;-><init>(Lkcn;)V

    .line 77
    .line 78
    .line 79
    iput-object v6, v3, Lkcn;->e:Ljz;

    .line 80
    .line 81
    :cond_2
    iget-object v6, v3, Lkcn;->c:Landroid/support/v7/widget/RecyclerView;

    .line 82
    .line 83
    iget-object v7, v3, Lkcn;->e:Ljz;

    .line 84
    .line 85
    invoke-virtual {v6, v7}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v5}, Landroid/widget/FrameLayout;->removeAllViews()V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v5, v1}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 92
    .line 93
    .line 94
    iget-object v0, v0, Lkbi;->a:Lkbk;

    .line 95
    .line 96
    invoke-interface {v0, v5}, Lkbk;->a(Landroid/view/ViewGroup;)Landroid/view/View;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    iput-object v0, v3, Lkcn;->a:Landroid/view/View;

    .line 101
    .line 102
    iget-object v0, v3, Lkcn;->a:Landroid/view/View;

    .line 103
    .line 104
    invoke-virtual {v5, v0}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 105
    .line 106
    .line 107
    const v0, 0x7f0b067c

    .line 108
    .line 109
    .line 110
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 111
    .line 112
    invoke-virtual {v5, v0, v6}, Landroid/widget/FrameLayout;->setTag(ILjava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    new-instance v0, Landroid/graphics/Rect;

    .line 116
    .line 117
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 118
    .line 119
    .line 120
    invoke-static {v0}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 121
    .line 122
    .line 123
    invoke-static {v5, v0}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    const/4 v6, 0x2

    .line 128
    new-array v6, v6, [I

    .line 129
    .line 130
    invoke-virtual {p0, v6}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 131
    .line 132
    .line 133
    aget v7, v6, v1

    .line 134
    .line 135
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 136
    .line 137
    .line 138
    move-result v8

    .line 139
    add-int/2addr v7, v8

    .line 140
    invoke-static {}, Ltsh;->w()I

    .line 141
    .line 142
    .line 143
    move-result v8

    .line 144
    invoke-static {}, Ltsh;->u()I

    .line 145
    .line 146
    .line 147
    move-result v9

    .line 148
    invoke-static {}, Lqyi;->v()Lqye;

    .line 149
    .line 150
    .line 151
    move-result-object v10

    .line 152
    invoke-virtual {v10, v5}, Lqye;->F(Landroid/view/View;)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v10, p0}, Lqye;->e(Landroid/view/View;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v10, v2}, Lqye;->z(Z)V

    .line 159
    .line 160
    .line 161
    invoke-virtual {v10, v2}, Lqye;->B(Z)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {v10, v2}, Lqye;->o(Z)V

    .line 165
    .line 166
    .line 167
    iget-object p0, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->p:Lqxg;

    .line 168
    .line 169
    iput-object p0, v10, Lqye;->h:Lqxg;

    .line 170
    .line 171
    invoke-virtual {v10, v2}, Lqye;->y(Z)V

    .line 172
    .line 173
    .line 174
    invoke-virtual {v0}, Landroid/util/Size;->getWidth()I

    .line 175
    .line 176
    .line 177
    move-result p0

    .line 178
    add-int/2addr v7, p0

    .line 179
    if-gt v7, v8, :cond_3

    .line 180
    .line 181
    move v1, v2

    .line 182
    :cond_3
    iput-boolean v1, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->s:Z

    .line 183
    .line 184
    if-eqz v1, :cond_4

    .line 185
    .line 186
    invoke-virtual {v10}, Lqye;->W()V

    .line 187
    .line 188
    .line 189
    goto :goto_0

    .line 190
    :cond_4
    invoke-virtual {v10}, Lqye;->V()V

    .line 191
    .line 192
    .line 193
    :goto_0
    aget p0, v6, v2

    .line 194
    .line 195
    invoke-virtual {v0}, Landroid/util/Size;->getHeight()I

    .line 196
    .line 197
    .line 198
    move-result v0

    .line 199
    add-int/2addr p0, v0

    .line 200
    if-gt p0, v9, :cond_5

    .line 201
    .line 202
    invoke-virtual {v10}, Lqye;->T()V

    .line 203
    .line 204
    .line 205
    goto :goto_1

    .line 206
    :cond_5
    invoke-virtual {v10}, Lqye;->O()V

    .line 207
    .line 208
    .line 209
    :goto_1
    iget-object p0, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->z:Lpnq;

    .line 210
    .line 211
    invoke-interface {p0}, Lpnq;->E()Lqxf;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    invoke-virtual {v10}, Lqye;->c()Lqyi;

    .line 216
    .line 217
    .line 218
    move-result-object v1

    .line 219
    invoke-interface {v0, v1}, Lqxf;->v(Lqyi;)V

    .line 220
    .line 221
    .line 222
    new-instance v0, Lkai;

    .line 223
    .line 224
    const/16 v1, 0x9

    .line 225
    .line 226
    invoke-direct {v0, v3, v1}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 227
    .line 228
    .line 229
    iput-object v0, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->r:Ljava/lang/Runnable;

    .line 230
    .line 231
    iget-object v0, v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->t:Lngt;

    .line 232
    .line 233
    invoke-interface {p0, v0}, Lpnq;->eh(Lngt;)V

    .line 234
    .line 235
    .line 236
    goto :goto_2

    .line 237
    :cond_6
    iput-boolean v1, p0, Lkch;->u:Z

    .line 238
    .line 239
    iget-object p0, p0, Lkch;->x:Lkcn;

    .line 240
    .line 241
    invoke-virtual {p0}, Lkcn;->a()V

    .line 242
    .line 243
    .line 244
    :cond_7
    :goto_2
    return-void
.end method
