.class public final synthetic Lbrj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbnw;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroidx/coordinatorlayout/widget/CoordinatorLayout;I)V
    .locals 0

    .line 13
    iput p2, p0, Lbrj;->$cid:I

    iput-object p1, p0, Lbrj;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Lbrn;I)V
    .locals 0

    .line 12
    iput p2, p0, Lbrj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lbrj;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lcom/google/android/material/appbar/AppBarLayout;I)V
    .locals 0

    .line 1
    iput p2, p0, Lbrj;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lbrj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lvvu;I)V
    .locals 0

    .line 14
    iput p2, p0, Lbrj;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lbrj;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;Lbqj;)Lbqj;
    .locals 3

    .line 1
    iget p1, p0, Lbrj;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_9

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_3

    .line 7
    .line 8
    iget-object p0, p0, Lbrj;->a:Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    if-eq p1, v1, :cond_1

    .line 12
    .line 13
    check-cast p0, Lvvu;

    .line 14
    .line 15
    iget-object p1, p0, Lvvu;->f:Lvvt;

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    iget-object v0, p0, Lvvu;->a:Lcom/google/android/material/bottomsheet/BottomSheetBehavior;

    .line 20
    .line 21
    invoke-virtual {v0, p1}, Lcom/google/android/material/bottomsheet/BottomSheetBehavior;->S(Lvvn;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    new-instance p1, Lvvt;

    .line 25
    .line 26
    iget-object v0, p0, Lvvu;->b:Landroid/widget/FrameLayout;

    .line 27
    .line 28
    invoke-direct {p1, v0, p2}, Lvvt;-><init>(Landroid/view/View;Lbqj;)V

    .line 29
    .line 30
    .line 31
    iput-object p1, p0, Lvvu;->f:Lvvt;

    .line 32
    .line 33
    iget-object p1, p0, Lvvu;->f:Lvvt;

    .line 34
    .line 35
    invoke-virtual {p0}, Lvvu;->getWindow()Landroid/view/Window;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-virtual {p1, v0}, Lvvt;->d(Landroid/view/Window;)V

    .line 40
    .line 41
    .line 42
    iget-object p1, p0, Lvvu;->a:Lcom/google/android/material/bottomsheet/BottomSheetBehavior;

    .line 43
    .line 44
    iget-object p0, p0, Lvvu;->f:Lvvt;

    .line 45
    .line 46
    invoke-virtual {p1, p0}, Lcom/google/android/material/bottomsheet/BottomSheetBehavior;->N(Lvvn;)V

    .line 47
    .line 48
    .line 49
    return-object p2

    .line 50
    :cond_1
    check-cast p0, Lcom/google/android/material/appbar/AppBarLayout;

    .line 51
    .line 52
    invoke-virtual {p0}, Lcom/google/android/material/appbar/AppBarLayout;->getFitsSystemWindows()Z

    .line 53
    .line 54
    .line 55
    move-result p1

    .line 56
    if-eq v0, p1, :cond_2

    .line 57
    .line 58
    const/4 p1, 0x0

    .line 59
    goto :goto_0

    .line 60
    :cond_2
    move-object p1, p2

    .line 61
    :goto_0
    iget-object v0, p0, Lcom/google/android/material/appbar/AppBarLayout;->c:Lbqj;

    .line 62
    .line 63
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    if-nez v0, :cond_b

    .line 68
    .line 69
    iput-object p1, p0, Lcom/google/android/material/appbar/AppBarLayout;->c:Lbqj;

    .line 70
    .line 71
    invoke-virtual {p0}, Lcom/google/android/material/appbar/AppBarLayout;->m()V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p0}, Lcom/google/android/material/appbar/AppBarLayout;->requestLayout()V

    .line 75
    .line 76
    .line 77
    return-object p2

    .line 78
    :cond_3
    iget-object p0, p0, Lbrj;->a:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast p0, Landroidx/coordinatorlayout/widget/CoordinatorLayout;

    .line 81
    .line 82
    iget-object p1, p0, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->e:Lbqj;

    .line 83
    .line 84
    invoke-static {p1, p2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    if-nez p1, :cond_b

    .line 89
    .line 90
    iput-object p2, p0, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->e:Lbqj;

    .line 91
    .line 92
    invoke-virtual {p2}, Lbqj;->d()I

    .line 93
    .line 94
    .line 95
    move-result p1

    .line 96
    const/4 v1, 0x0

    .line 97
    if-lez p1, :cond_4

    .line 98
    .line 99
    move p1, v0

    .line 100
    goto :goto_1

    .line 101
    :cond_4
    move p1, v1

    .line 102
    :goto_1
    iput-boolean p1, p0, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->f:Z

    .line 103
    .line 104
    if-nez p1, :cond_5

    .line 105
    .line 106
    invoke-virtual {p0}, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    if-eqz p1, :cond_6

    .line 111
    .line 112
    :cond_5
    move v0, v1

    .line 113
    :cond_6
    invoke-virtual {p0, v0}, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->setWillNotDraw(Z)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {p2}, Lbqj;->t()Z

    .line 117
    .line 118
    .line 119
    move-result p1

    .line 120
    if-nez p1, :cond_8

    .line 121
    .line 122
    invoke-virtual {p0}, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->getChildCount()I

    .line 123
    .line 124
    .line 125
    move-result p1

    .line 126
    :goto_2
    if-ge v1, p1, :cond_8

    .line 127
    .line 128
    invoke-virtual {p0, v1}, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->getChildAt(I)Landroid/view/View;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    sget-object v2, Lboz;->a:[I

    .line 133
    .line 134
    invoke-virtual {v0}, Landroid/view/View;->getFitsSystemWindows()Z

    .line 135
    .line 136
    .line 137
    move-result v2

    .line 138
    if-eqz v2, :cond_7

    .line 139
    .line 140
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    check-cast v0, Lbjn;

    .line 145
    .line 146
    iget-object v0, v0, Lbjn;->a:Lbjl;

    .line 147
    .line 148
    if-eqz v0, :cond_7

    .line 149
    .line 150
    invoke-virtual {p2}, Lbqj;->t()Z

    .line 151
    .line 152
    .line 153
    move-result v0

    .line 154
    if-nez v0, :cond_8

    .line 155
    .line 156
    :cond_7
    add-int/lit8 v1, v1, 0x1

    .line 157
    .line 158
    goto :goto_2

    .line 159
    :cond_8
    invoke-virtual {p0}, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->requestLayout()V

    .line 160
    .line 161
    .line 162
    goto :goto_4

    .line 163
    :cond_9
    invoke-static {p2}, Lbrn;->a(Lbqj;)Lbkz;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    const/16 v0, 0x207

    .line 168
    .line 169
    invoke-virtual {p2, v0}, Lbqj;->g(I)Lbkz;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    const/16 v1, 0x40

    .line 174
    .line 175
    invoke-virtual {p2, v1}, Lbqj;->g(I)Lbkz;

    .line 176
    .line 177
    .line 178
    move-result-object v1

    .line 179
    invoke-static {v0, v1}, Lbkz;->c(Lbkz;Lbkz;)Lbkz;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    iget-object p0, p0, Lbrj;->a:Ljava/lang/Object;

    .line 184
    .line 185
    check-cast p0, Lbrn;

    .line 186
    .line 187
    iget-object v1, p0, Lbrn;->c:Lbkz;

    .line 188
    .line 189
    invoke-virtual {p1, v1}, Lbkz;->equals(Ljava/lang/Object;)Z

    .line 190
    .line 191
    .line 192
    move-result v1

    .line 193
    if-eqz v1, :cond_a

    .line 194
    .line 195
    iget-object v1, p0, Lbrn;->d:Lbkz;

    .line 196
    .line 197
    invoke-virtual {v0, v1}, Lbkz;->equals(Ljava/lang/Object;)Z

    .line 198
    .line 199
    .line 200
    move-result v1

    .line 201
    if-nez v1, :cond_b

    .line 202
    .line 203
    :cond_a
    iput-object p1, p0, Lbrn;->c:Lbkz;

    .line 204
    .line 205
    iput-object v0, p0, Lbrn;->d:Lbkz;

    .line 206
    .line 207
    iget-object p0, p0, Lbrn;->b:Ljava/util/ArrayList;

    .line 208
    .line 209
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 210
    .line 211
    .line 212
    move-result p1

    .line 213
    add-int/lit8 p1, p1, -0x1

    .line 214
    .line 215
    :goto_3
    if-ltz p1, :cond_b

    .line 216
    .line 217
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    check-cast v0, Lbri;

    .line 222
    .line 223
    invoke-virtual {v0}, Lbri;->b()V

    .line 224
    .line 225
    .line 226
    add-int/lit8 p1, p1, -0x1

    .line 227
    .line 228
    goto :goto_3

    .line 229
    :cond_b
    :goto_4
    return-object p2
.end method
