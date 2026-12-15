.class public abstract Ljmc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpqk;


# instance fields
.field public final synthetic a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

.field private final b:I

.field private c:Z


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;I)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljmc;->a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput p2, p0, Ljmc;->b:I

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->v(Landroid/view/View;)Ljava/lang/Integer;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ljmc;->a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 9
    .line 10
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->j:Lazo;

    .line 11
    .line 12
    invoke-virtual {v1, v0}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Ljls;

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-virtual {v0}, Ljls;->e()V

    .line 21
    .line 22
    .line 23
    :cond_0
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->p:Lnyp;

    .line 24
    .line 25
    invoke-virtual {p0, p1}, Lnyp;->c(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    const p0, 0x7f0b010b

    .line 29
    .line 30
    .line 31
    invoke-static {p1, p0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 36
    .line 37
    invoke-static {p0}, Lrev;->a(Landroid/support/v7/widget/RecyclerView;)V

    .line 38
    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->A()V

    .line 48
    .line 49
    .line 50
    const p0, 0x7f0b07aa

    .line 51
    .line 52
    .line 53
    invoke-static {p1, p0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Landroid/view/ViewGroup;

    .line 58
    .line 59
    invoke-virtual {p0}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 60
    .line 61
    .line 62
    const/16 p1, 0x8

    .line 63
    .line 64
    invoke-virtual {p0, p1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 65
    .line 66
    .line 67
    return-void
.end method

.method public final b(Landroid/view/View;I)V
    .locals 10

    .line 1
    if-ltz p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Ljmc;->d()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-ge p2, v0, :cond_0

    .line 8
    .line 9
    new-instance v1, Ljfm;

    .line 10
    .line 11
    const/16 v0, 0xe

    .line 12
    .line 13
    invoke-direct {v1, p0, v0}, Ljfm;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    new-instance v2, Lgoq;

    .line 17
    .line 18
    const/16 v0, 0xf

    .line 19
    .line 20
    invoke-direct {v2, p0, v0}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    iget-object v6, p0, Ljmc;->a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;

    .line 24
    .line 25
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    new-instance v3, Lgoq;

    .line 29
    .line 30
    const/16 v0, 0x10

    .line 31
    .line 32
    invoke-direct {v3, v6, v0}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    new-instance v4, Lgoq;

    .line 36
    .line 37
    const/16 v0, 0x11

    .line 38
    .line 39
    invoke-direct {v4, p0, v0}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    iget-object v5, v6, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->p:Lnyp;

    .line 43
    .line 44
    const v0, 0x7f0e0160

    .line 45
    .line 46
    .line 47
    invoke-static/range {v0 .. v5}, Lkvl;->ah(ILwsj;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Lnyp;)Lrfc;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const v1, 0x7f0b010b

    .line 52
    .line 53
    .line 54
    invoke-static {p1, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    check-cast v1, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 59
    .line 60
    const v2, 0x7f0b07aa

    .line 61
    .line 62
    .line 63
    invoke-static {p1, v2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    check-cast v2, Landroid/view/ViewGroup;

    .line 68
    .line 69
    iget-object v3, v6, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->y:Landroid/content/Context;

    .line 70
    .line 71
    new-instance v4, Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 72
    .line 73
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 74
    .line 75
    .line 76
    move-result-object v7

    .line 77
    const v8, 0x7f0c0001

    .line 78
    .line 79
    .line 80
    invoke-virtual {v7, v8}, Landroid/content/res/Resources;->getInteger(I)I

    .line 81
    .line 82
    .line 83
    move-result v7

    .line 84
    invoke-direct {v4, v7}, Landroid/support/v7/widget/StaggeredGridLayoutManager;-><init>(I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v1, v4}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 88
    .line 89
    .line 90
    invoke-static {v1}, Lrev;->a(Landroid/support/v7/widget/RecyclerView;)V

    .line 91
    .line 92
    .line 93
    new-instance v4, Ljmz;

    .line 94
    .line 95
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 96
    .line 97
    .line 98
    move-result-object v7

    .line 99
    const/high16 v9, 0x7f0c0000

    .line 100
    .line 101
    invoke-virtual {v7, v9}, Landroid/content/res/Resources;->getInteger(I)I

    .line 102
    .line 103
    .line 104
    move-result v7

    .line 105
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 106
    .line 107
    .line 108
    move-result-object v9

    .line 109
    invoke-virtual {v9, v8}, Landroid/content/res/Resources;->getInteger(I)I

    .line 110
    .line 111
    .line 112
    move-result v8

    .line 113
    invoke-direct {v4, v7, v8}, Ljmz;-><init>(II)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v1, v4}, Landroid/support/v7/widget/RecyclerView;->aG(Ljz;)V

    .line 117
    .line 118
    .line 119
    new-instance v4, Lwza;

    .line 120
    .line 121
    const/4 v7, 0x4

    .line 122
    invoke-direct {v4, v7}, Lwza;-><init>(I)V

    .line 123
    .line 124
    .line 125
    const-class v7, Lozf;

    .line 126
    .line 127
    invoke-virtual {v4, v7, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    const/4 v0, 0x0

    .line 131
    invoke-static {v4, v3, v0}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 136
    .line 137
    .line 138
    new-instance v3, Lnes;

    .line 139
    .line 140
    invoke-direct {v3, v0}, Lnes;-><init>(Lreh;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v5, p1, v3}, Lnyp;->e(Ljava/lang/Object;Lnes;)V

    .line 144
    .line 145
    .line 146
    iget p1, p0, Ljmc;->b:I

    .line 147
    .line 148
    if-ne p2, p1, :cond_1

    .line 149
    .line 150
    iget-boolean p1, p0, Ljmc;->c:Z

    .line 151
    .line 152
    if-nez p1, :cond_1

    .line 153
    .line 154
    invoke-virtual {v6, v1, v2, p2}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->G(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Landroid/view/ViewGroup;I)V

    .line 155
    .line 156
    .line 157
    const/4 p1, 0x1

    .line 158
    iput-boolean p1, p0, Ljmc;->c:Z

    .line 159
    .line 160
    goto :goto_0

    .line 161
    :cond_0
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet;->a:Lxhg;

    .line 162
    .line 163
    sget-object v0, Lood;->a:Lood;

    .line 164
    .line 165
    invoke-virtual {p1, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 166
    .line 167
    .line 168
    move-result-object p1

    .line 169
    const/16 v0, 0x3f7

    .line 170
    .line 171
    const-string v1, "GifKeyboardTablet.java"

    .line 172
    .line 173
    const-string v2, "com/google/android/apps/inputmethod/libs/search/gif/GifKeyboardTablet$BasePageOwner"

    .line 174
    .line 175
    const-string v3, "fillPage"

    .line 176
    .line 177
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object p1

    .line 181
    check-cast p1, Lxhd;

    .line 182
    .line 183
    invoke-virtual {p0}, Ljmc;->d()I

    .line 184
    .line 185
    .line 186
    move-result p0

    .line 187
    const-string v0, "fillPage(): index %d out of range %d"

    .line 188
    .line 189
    invoke-interface {p1, v0, p2, p0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 190
    .line 191
    .line 192
    :cond_1
    :goto_0
    return-void
.end method

.method public final c()I
    .locals 0

    .line 1
    const p0, 0x7f0e015e

    .line 2
    .line 3
    .line 4
    return p0
.end method
