.class public final Lhom;
.super Ljx;
.source "PG"

# interfaces
.implements Ltod;


# instance fields
.field private final a:Ljava/util/List;

.field private final d:Lwsj;

.field private final e:Lwsj;

.field private final f:Lwsj;

.field private g:Lozm;

.field private final h:Ltol;

.field private final i:I

.field private final j:Landroid/content/Context;

.field private k:Landroid/support/v7/widget/RecyclerView;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ltol;Lwsj;Lwsj;Lwsj;I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljx;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhom;->a:Ljava/util/List;

    .line 10
    .line 11
    iput-object p1, p0, Lhom;->j:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lhom;->h:Ltol;

    .line 14
    .line 15
    iput-object p3, p0, Lhom;->d:Lwsj;

    .line 16
    .line 17
    iput-object p4, p0, Lhom;->e:Lwsj;

    .line 18
    .line 19
    iput-object p5, p0, Lhom;->f:Lwsj;

    .line 20
    .line 21
    iput p6, p0, Lhom;->i:I

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhom;->a:Ljava/util/List;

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

.method public final c()I
    .locals 1

    .line 1
    iget-object v0, p0, Lhom;->g:Lozm;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, -0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p0, p0, Lhom;->a:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    :goto_0
    return p0
.end method

.method public final synthetic d(Landroid/view/ViewGroup;I)Lku;
    .locals 1

    .line 1
    new-instance p1, Landroid/widget/LinearLayout;

    .line 2
    .line 3
    iget-object p2, p0, Lhom;->j:Landroid/content/Context;

    .line 4
    .line 5
    invoke-direct {p1, p2}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    new-instance p2, Landroid/view/ViewGroup$LayoutParams;

    .line 9
    .line 10
    const/4 v0, -0x2

    .line 11
    iget p0, p0, Lhom;->i:I

    .line 12
    .line 13
    invoke-direct {p2, v0, p0}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 17
    .line 18
    .line 19
    new-instance p0, Lku;

    .line 20
    .line 21
    invoke-direct {p0, p1}, Lku;-><init>(Landroid/view/View;)V

    .line 22
    .line 23
    .line 24
    return-object p0
.end method

.method public final synthetic e(I)Lozm;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final f(Lqey;)Lozm;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final g()Lozm;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final gJ()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhom;->a:Ljava/util/List;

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

.method public final gK()Lozm;
    .locals 0

    .line 1
    iget-object p0, p0, Lhom;->g:Lozm;

    .line 2
    .line 3
    return-object p0
.end method

.method public final gL([I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final gM(F)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final h()Lozm;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final i()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final bridge synthetic j(Ljava/util/List;)Ljava/util/List;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final k(Ljava/util/List;)V
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lhom;->a:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-interface {v0, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 16
    .line 17
    .line 18
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    invoke-virtual {p0, v1, p1}, Ljx;->gV(II)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final l()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhom;->a:Ljava/util/List;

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
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lhom;->g:Lozm;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    invoke-virtual {p0, v0, v1}, Ljx;->gW(II)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final m(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final o(Landroid/support/v7/widget/RecyclerView;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lhom;->k:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    return-void
.end method

.method public final bridge synthetic p(Lku;I)V
    .locals 9

    .line 1
    iget-object v0, p0, Lhom;->k:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v3, p0, Lhom;->h:Ltol;

    .line 6
    .line 7
    sget-object v1, Lxed;->a:Lwyx;

    .line 8
    .line 9
    sget-object v4, Lxyw;->a:Lxyw;

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    const/4 v2, 0x0

    .line 13
    move-object v0, p1

    .line 14
    invoke-virtual/range {v0 .. v5}, Lku;->E(Ljava/util/List;Lozm;Ltol;Lxyw;Z)V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :cond_0
    move-object v0, p1

    .line 19
    iget-object p1, p0, Lhom;->a:Ljava/util/List;

    .line 20
    .line 21
    invoke-interface {p1, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lozm;

    .line 26
    .line 27
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    iget-object v2, p0, Lhom;->g:Lozm;

    .line 32
    .line 33
    iget-object v3, p0, Lhom;->h:Ltol;

    .line 34
    .line 35
    invoke-interface {p1, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Lozm;

    .line 40
    .line 41
    if-nez p2, :cond_1

    .line 42
    .line 43
    iget-object v5, p0, Lhom;->d:Lwsj;

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    iget-object v5, p0, Lhom;->e:Lwsj;

    .line 47
    .line 48
    :goto_0
    invoke-interface {v5}, Lwsj;->get()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    check-cast v5, Ljava/lang/Integer;

    .line 53
    .line 54
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    iget v6, v4, Lozm;->l:I

    .line 59
    .line 60
    invoke-virtual {v3, v6, v4}, Ltol;->k(ILozm;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 61
    .line 62
    .line 63
    move-result-object v4

    .line 64
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->forceLayout()V

    .line 65
    .line 66
    .line 67
    const/4 v6, 0x0

    .line 68
    invoke-virtual {v4, v6, v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->measure(II)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getMeasuredWidth()I

    .line 72
    .line 73
    .line 74
    move-result v7

    .line 75
    invoke-virtual {v3, v4}, Ltol;->i(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 76
    .line 77
    .line 78
    iget-object v4, p0, Lhom;->k:Landroid/support/v7/widget/RecyclerView;

    .line 79
    .line 80
    const v8, 0x7fffffff

    .line 81
    .line 82
    .line 83
    if-eqz v4, :cond_2

    .line 84
    .line 85
    invoke-virtual {v4}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 86
    .line 87
    .line 88
    move-result v4

    .line 89
    if-lez v4, :cond_2

    .line 90
    .line 91
    iget-object v4, p0, Lhom;->k:Landroid/support/v7/widget/RecyclerView;

    .line 92
    .line 93
    invoke-virtual {v4}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 94
    .line 95
    .line 96
    move-result v8

    .line 97
    :cond_2
    iget-object p0, p0, Lhom;->f:Lwsj;

    .line 98
    .line 99
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    check-cast p0, Ljava/lang/Integer;

    .line 104
    .line 105
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 106
    .line 107
    .line 108
    move-result p0

    .line 109
    add-int/2addr v7, p0

    .line 110
    invoke-static {v5, v7}, Ljava/lang/Math;->max(II)I

    .line 111
    .line 112
    .line 113
    move-result p0

    .line 114
    const/4 v4, 0x1

    .line 115
    invoke-static {v4, p0}, Ljava/lang/Math;->max(II)I

    .line 116
    .line 117
    .line 118
    move-result p0

    .line 119
    invoke-static {v8, p0}, Ljava/lang/Math;->min(II)I

    .line 120
    .line 121
    .line 122
    move-result p0

    .line 123
    move v5, v4

    .line 124
    new-instance v4, Lxyw;

    .line 125
    .line 126
    filled-new-array {p0}, [I

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    invoke-direct {v4, p0}, Lxyw;-><init>([I)V

    .line 131
    .line 132
    .line 133
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 134
    .line 135
    .line 136
    move-result p0

    .line 137
    add-int/lit8 p0, p0, -0x1

    .line 138
    .line 139
    if-ne p2, p0, :cond_3

    .line 140
    .line 141
    move v5, v6

    .line 142
    :cond_3
    invoke-virtual/range {v0 .. v5}, Lku;->E(Ljava/util/List;Lozm;Ltol;Lxyw;Z)V

    .line 143
    .line 144
    .line 145
    return-void
.end method

.method public final r(Landroid/support/v7/widget/RecyclerView;)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-object p1, p0, Lhom;->k:Landroid/support/v7/widget/RecyclerView;

    .line 3
    .line 4
    return-void
.end method

.method public final s(Ltoc;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final bridge synthetic u(Lku;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhom;->h:Ltol;

    .line 2
    .line 3
    invoke-virtual {p1, p0}, Lku;->D(Ltol;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final v()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final w()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final x(Lozm;)Z
    .locals 2

    .line 1
    iput-object p1, p0, Lhom;->g:Lozm;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    iget-object v1, p0, Lhom;->a:Ljava/util/List;

    .line 7
    .line 8
    invoke-interface {v1, p1}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-ltz p1, :cond_1

    .line 13
    .line 14
    iget-object p0, p0, Lhom;->k:Landroid/support/v7/widget/RecyclerView;

    .line 15
    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 19
    .line 20
    instance-of v1, p0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 21
    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    check-cast p0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 25
    .line 26
    invoke-virtual {p0, p1, v0}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 27
    .line 28
    .line 29
    :cond_0
    const/4 v0, 0x1

    .line 30
    :cond_1
    return v0
.end method
