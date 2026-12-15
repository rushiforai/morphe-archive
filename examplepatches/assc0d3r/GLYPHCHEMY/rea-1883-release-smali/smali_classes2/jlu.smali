.class public abstract Ljlu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpqk;


# instance fields
.field public final synthetic a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

.field private final b:I

.field private c:Z


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;I)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljlu;->a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput p2, p0, Ljlu;->b:I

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
    iget-object p0, p0, Ljlu;->a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 9
    .line 10
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->l:Lazo;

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
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->q:Lnyp;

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
    const/4 v0, 0x0

    .line 38
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->A()V

    .line 45
    .line 46
    .line 47
    const p0, 0x7f0b07aa

    .line 48
    .line 49
    .line 50
    invoke-static {p1, p0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Landroid/view/ViewGroup;

    .line 55
    .line 56
    invoke-virtual {p0}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 57
    .line 58
    .line 59
    const/16 p1, 0x8

    .line 60
    .line 61
    invoke-virtual {p0, p1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 62
    .line 63
    .line 64
    return-void
.end method

.method public final b(Landroid/view/View;I)V
    .locals 7

    .line 1
    if-ltz p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Ljlu;->d()I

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
    const/16 v0, 0xb

    .line 12
    .line 13
    invoke-direct {v1, p0, v0}, Ljfm;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    new-instance v2, Lgoq;

    .line 17
    .line 18
    invoke-direct {v2, p0, v0}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    iget-object v6, p0, Ljlu;->a:Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;

    .line 22
    .line 23
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    new-instance v3, Lgoq;

    .line 27
    .line 28
    const/16 v0, 0xc

    .line 29
    .line 30
    invoke-direct {v3, v6, v0}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    new-instance v4, Lgoq;

    .line 34
    .line 35
    const/16 v0, 0xd

    .line 36
    .line 37
    invoke-direct {v4, p0, v0}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    iget-object v5, v6, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->q:Lnyp;

    .line 41
    .line 42
    const v0, 0x7f0e015c

    .line 43
    .line 44
    .line 45
    invoke-static/range {v0 .. v5}, Lkvl;->ah(ILwsj;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Lnyp;)Lrfc;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    const v1, 0x7f0b010b

    .line 50
    .line 51
    .line 52
    invoke-static {p1, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    check-cast v1, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 57
    .line 58
    new-instance v2, Lwza;

    .line 59
    .line 60
    const/4 v3, 0x4

    .line 61
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    .line 62
    .line 63
    .line 64
    const-class v3, Lozf;

    .line 65
    .line 66
    invoke-virtual {v2, v3, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    iget-object v0, v6, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->y:Landroid/content/Context;

    .line 70
    .line 71
    const/4 v3, 0x0

    .line 72
    invoke-static {v2, v0, v3}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 77
    .line 78
    .line 79
    new-instance v3, Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 80
    .line 81
    const v4, 0x7f040162

    .line 82
    .line 83
    .line 84
    invoke-static {v0, v4}, Lslw;->i(Landroid/content/Context;I)I

    .line 85
    .line 86
    .line 87
    move-result v0

    .line 88
    invoke-direct {v3, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;-><init>(I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v1, v3}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 92
    .line 93
    .line 94
    new-instance v0, Lnes;

    .line 95
    .line 96
    invoke-direct {v0, v2}, Lnes;-><init>(Lreh;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v5, p1, v0}, Lnyp;->e(Ljava/lang/Object;Lnes;)V

    .line 100
    .line 101
    .line 102
    const v0, 0x7f0b07aa

    .line 103
    .line 104
    .line 105
    invoke-static {p1, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    check-cast p1, Landroid/view/ViewGroup;

    .line 110
    .line 111
    iget v0, p0, Ljlu;->b:I

    .line 112
    .line 113
    if-ne p2, v0, :cond_1

    .line 114
    .line 115
    iget-boolean v0, p0, Ljlu;->c:Z

    .line 116
    .line 117
    if-nez v0, :cond_1

    .line 118
    .line 119
    invoke-virtual {v6, v1, p1, p2}, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->I(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Landroid/view/ViewGroup;I)V

    .line 120
    .line 121
    .line 122
    const/4 p1, 0x1

    .line 123
    iput-boolean p1, p0, Ljlu;->c:Z

    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_0
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2;->a:Lxhg;

    .line 127
    .line 128
    sget-object v0, Lood;->a:Lood;

    .line 129
    .line 130
    invoke-virtual {p1, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    const/16 v0, 0x461

    .line 135
    .line 136
    const-string v1, "GifKeyboardM2.java"

    .line 137
    .line 138
    const-string v2, "com/google/android/apps/inputmethod/libs/search/gif/GifKeyboardM2$BasePageOwner"

    .line 139
    .line 140
    const-string v3, "fillPage"

    .line 141
    .line 142
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    check-cast p1, Lxhd;

    .line 147
    .line 148
    invoke-virtual {p0}, Ljlu;->d()I

    .line 149
    .line 150
    .line 151
    move-result p0

    .line 152
    const-string v0, "fillPage(): index %d out of range %d"

    .line 153
    .line 154
    invoke-interface {p1, v0, p2, p0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 155
    .line 156
    .line 157
    :cond_1
    :goto_0
    return-void
.end method

.method public final c()I
    .locals 0

    .line 1
    const p0, 0x7f0e015d

    .line 2
    .line 3
    .line 4
    return p0
.end method
