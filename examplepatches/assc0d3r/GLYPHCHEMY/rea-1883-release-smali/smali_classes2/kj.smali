.class public final Lkj;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/ArrayList;

.field public b:Ljava/util/ArrayList;

.field public final c:Ljava/util/ArrayList;

.field public final d:Ljava/util/List;

.field public e:I

.field f:I

.field public final synthetic g:Landroid/support/v7/widget/RecyclerView;

.field public h:Lywd;


# direct methods
.method public constructor <init>(Landroid/support/v7/widget/RecyclerView;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance p1, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lkj;->a:Ljava/util/ArrayList;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-object v0, p0, Lkj;->b:Ljava/util/ArrayList;

    .line 15
    .line 16
    new-instance v0, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 19
    .line 20
    .line 21
    iput-object v0, p0, Lkj;->c:Ljava/util/ArrayList;

    .line 22
    .line 23
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    iput-object p1, p0, Lkj;->d:Ljava/util/List;

    .line 28
    .line 29
    const/4 p1, 0x2

    .line 30
    iput p1, p0, Lkj;->e:I

    .line 31
    .line 32
    iput p1, p0, Lkj;->f:I

    .line 33
    .line 34
    return-void
.end method


# virtual methods
.method public final a(I)I
    .locals 3

    .line 1
    if-ltz p1, :cond_1

    .line 2
    .line 3
    iget-object v0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 4
    .line 5
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 6
    .line 7
    invoke-virtual {v1}, Lkr;->a()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-ge p1, v2, :cond_1

    .line 12
    .line 13
    iget-boolean p0, v1, Lkr;->g:Z

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    iget-object p0, v0, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    invoke-virtual {p0, p1, v0}, Laeh;->c(II)I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    :cond_0
    return p1

    .line 25
    :cond_1
    new-instance v0, Ljava/lang/IndexOutOfBoundsException;

    .line 26
    .line 27
    new-instance v1, Ljava/lang/StringBuilder;

    .line 28
    .line 29
    const-string v2, "invalid position "

    .line 30
    .line 31
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    const-string p1, ". State item count is "

    .line 38
    .line 39
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    iget-object p0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 43
    .line 44
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 45
    .line 46
    invoke-virtual {p1}, Lkr;->a()I

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-direct {v0, p0}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    throw v0
.end method

.method final b(Lku;Z)V
    .locals 6

    .line 1
    invoke-static {p1}, Landroid/support/v7/widget/RecyclerView;->iu(Lku;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 5
    .line 6
    iget-object v1, p1, Lku;->a:Landroid/view/View;

    .line 7
    .line 8
    iget-object v2, v0, Landroid/support/v7/widget/RecyclerView;->P:Lkw;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    if-eqz v2, :cond_1

    .line 12
    .line 13
    invoke-virtual {v2}, Lkw;->j()Lbnb;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    instance-of v4, v2, Lkv;

    .line 18
    .line 19
    if-eqz v4, :cond_0

    .line 20
    .line 21
    check-cast v2, Lkv;

    .line 22
    .line 23
    iget-object v2, v2, Lkv;->b:Ljava/util/Map;

    .line 24
    .line 25
    invoke-interface {v2, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    check-cast v2, Lbnb;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    move-object v2, v3

    .line 33
    :goto_0
    invoke-static {v1, v2}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 34
    .line 35
    .line 36
    :cond_1
    if-eqz p2, :cond_4

    .line 37
    .line 38
    iget-object p2, v0, Landroid/support/v7/widget/RecyclerView;->m:Ljava/util/List;

    .line 39
    .line 40
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    const/4 v4, 0x0

    .line 45
    :goto_1
    if-ge v4, v2, :cond_2

    .line 46
    .line 47
    invoke-interface {p2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    check-cast v5, Lkk;

    .line 52
    .line 53
    invoke-interface {v5}, Lkk;->a()V

    .line 54
    .line 55
    .line 56
    add-int/lit8 v4, v4, 0x1

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_2
    iget-object p2, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 60
    .line 61
    if-eqz p2, :cond_3

    .line 62
    .line 63
    invoke-virtual {p2, p1}, Ljx;->u(Lku;)V

    .line 64
    .line 65
    .line 66
    :cond_3
    iget-object p2, v0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 67
    .line 68
    if-eqz p2, :cond_4

    .line 69
    .line 70
    iget-object p2, v0, Landroid/support/v7/widget/RecyclerView;->V:Lapc;

    .line 71
    .line 72
    invoke-virtual {p2, p1}, Lapc;->j(Lku;)V

    .line 73
    .line 74
    .line 75
    :cond_4
    iput-object v3, p1, Lku;->r:Ljx;

    .line 76
    .line 77
    iput-object v3, p1, Lku;->q:Landroid/support/v7/widget/RecyclerView;

    .line 78
    .line 79
    invoke-virtual {p0}, Lkj;->p()Lywd;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    iget p2, p1, Lku;->f:I

    .line 84
    .line 85
    invoke-virtual {p0, p2}, Lywd;->j(I)Lki;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    iget-object v0, v0, Lki;->a:Ljava/util/ArrayList;

    .line 90
    .line 91
    iget-object p0, p0, Lywd;->a:Ljava/lang/Object;

    .line 92
    .line 93
    check-cast p0, Landroid/util/SparseArray;

    .line 94
    .line 95
    invoke-virtual {p0, p2}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    check-cast p0, Lki;

    .line 100
    .line 101
    iget p0, p0, Lki;->b:I

    .line 102
    .line 103
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 104
    .line 105
    .line 106
    move-result p2

    .line 107
    if-gt p0, p2, :cond_5

    .line 108
    .line 109
    invoke-static {v1}, Lbop;->e(Landroid/view/View;)V

    .line 110
    .line 111
    .line 112
    goto :goto_2

    .line 113
    :cond_5
    invoke-virtual {p1}, Lku;->l()V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    :goto_2
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Lkj;->a:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lkj;->g()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkj;->h:Lywd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 6
    .line 7
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-boolean p0, p0, Landroid/support/v7/widget/RecyclerView;->o:Z

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    iget-object p0, v0, Lywd;->c:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-interface {p0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final e(Ljx;Z)V
    .locals 3

    .line 1
    iget-object p0, p0, Lkj;->h:Lywd;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lywd;->c:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {v0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    invoke-interface {v0}, Ljava/util/Set;->size()I

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    if-nez p1, :cond_1

    .line 15
    .line 16
    if-nez p2, :cond_1

    .line 17
    .line 18
    const/4 p1, 0x0

    .line 19
    move p2, p1

    .line 20
    :goto_0
    iget-object v0, p0, Lywd;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v0, Landroid/util/SparseArray;

    .line 23
    .line 24
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-ge p2, v1, :cond_1

    .line 29
    .line 30
    invoke-virtual {v0, p2}, Landroid/util/SparseArray;->keyAt(I)I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    invoke-virtual {v0, v1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lki;

    .line 39
    .line 40
    iget-object v0, v0, Lki;->a:Ljava/util/ArrayList;

    .line 41
    .line 42
    move v1, p1

    .line 43
    :goto_1
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    if-ge v1, v2, :cond_0

    .line 48
    .line 49
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    check-cast v2, Lku;

    .line 54
    .line 55
    iget-object v2, v2, Lku;->a:Landroid/view/View;

    .line 56
    .line 57
    invoke-static {v2}, Lbop;->e(Landroid/view/View;)V

    .line 58
    .line 59
    .line 60
    add-int/lit8 v1, v1, 0x1

    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_0
    add-int/lit8 p2, p2, 0x1

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    return-void
.end method

.method final f(Landroid/view/View;)V
    .locals 1

    .line 1
    invoke-static {p1}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 v0, 0x0

    .line 6
    iput-object v0, p1, Lku;->m:Lkj;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p1, Lku;->n:Z

    .line 10
    .line 11
    invoke-virtual {p1}, Lku;->i()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, p1}, Lkj;->j(Lku;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final g()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkj;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    add-int/lit8 v1, v1, -0x1

    .line 8
    .line 9
    :goto_0
    if-ltz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, v1}, Lkj;->h(I)V

    .line 12
    .line 13
    .line 14
    add-int/lit8 v1, v1, -0x1

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 21
    .line 22
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->K:Liy;

    .line 23
    .line 24
    invoke-virtual {p0}, Liy;->b()V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final h(I)V
    .locals 3

    .line 1
    sget v0, Landroid/support/v7/widget/RecyclerView;->aa:I

    .line 2
    .line 3
    iget-object v0, p0, Lkj;->c:Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Lku;

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    invoke-virtual {p0, v1, v2}, Lkj;->b(Lku;Z)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final i(Landroid/view/View;)V
    .locals 3

    .line 1
    invoke-static {p1}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lku;->x()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-virtual {v1, p1, v2}, Landroid/support/v7/widget/RecyclerView;->removeDetachedView(Landroid/view/View;Z)V

    .line 15
    .line 16
    .line 17
    :cond_0
    invoke-virtual {v0}, Lku;->w()Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    invoke-virtual {v0}, Lku;->p()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    invoke-virtual {v0}, Lku;->B()Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-eqz p1, :cond_2

    .line 32
    .line 33
    invoke-virtual {v0}, Lku;->i()V

    .line 34
    .line 35
    .line 36
    :cond_2
    :goto_0
    invoke-virtual {p0, v0}, Lkj;->j(Lku;)V

    .line 37
    .line 38
    .line 39
    iget-object p0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 40
    .line 41
    iget-object p1, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 42
    .line 43
    if-eqz p1, :cond_3

    .line 44
    .line 45
    invoke-virtual {v0}, Lku;->u()Z

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    if-nez p1, :cond_3

    .line 50
    .line 51
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 52
    .line 53
    invoke-virtual {p0, v0}, Lka;->c(Lku;)V

    .line 54
    .line 55
    .line 56
    :cond_3
    return-void
.end method

.method final j(Lku;)V
    .locals 9

    .line 1
    invoke-virtual {p1}, Lku;->w()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    if-nez v0, :cond_a

    .line 8
    .line 9
    iget-object v0, p1, Lku;->a:Landroid/view/View;

    .line 10
    .line 11
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    if-nez v3, :cond_a

    .line 16
    .line 17
    invoke-virtual {p1}, Lku;->x()Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-nez v3, :cond_9

    .line 22
    .line 23
    invoke-virtual {p1}, Lku;->A()Z

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    if-nez v3, :cond_8

    .line 28
    .line 29
    iget v3, p1, Lku;->j:I

    .line 30
    .line 31
    and-int/lit8 v3, v3, 0x10

    .line 32
    .line 33
    if-nez v3, :cond_0

    .line 34
    .line 35
    sget-object v3, Lboz;->a:[I

    .line 36
    .line 37
    invoke-virtual {v0}, Landroid/view/View;->hasTransientState()Z

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    if-eqz v3, :cond_0

    .line 42
    .line 43
    move v3, v1

    .line 44
    goto :goto_0

    .line 45
    :cond_0
    move v3, v2

    .line 46
    :goto_0
    iget-object v4, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 47
    .line 48
    invoke-virtual {p1}, Lku;->u()Z

    .line 49
    .line 50
    .line 51
    move-result v5

    .line 52
    if-eqz v5, :cond_6

    .line 53
    .line 54
    iget v5, p0, Lkj;->f:I

    .line 55
    .line 56
    if-lez v5, :cond_4

    .line 57
    .line 58
    const/16 v5, 0x20e

    .line 59
    .line 60
    invoke-virtual {p1, v5}, Lku;->q(I)Z

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    if-nez v5, :cond_4

    .line 65
    .line 66
    iget-object v5, p0, Lkj;->c:Ljava/util/ArrayList;

    .line 67
    .line 68
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 69
    .line 70
    .line 71
    move-result v6

    .line 72
    iget v7, p0, Lkj;->f:I

    .line 73
    .line 74
    if-lt v6, v7, :cond_1

    .line 75
    .line 76
    if-lez v6, :cond_1

    .line 77
    .line 78
    invoke-virtual {p0, v2}, Lkj;->h(I)V

    .line 79
    .line 80
    .line 81
    add-int/lit8 v6, v6, -0x1

    .line 82
    .line 83
    :cond_1
    if-lez v6, :cond_3

    .line 84
    .line 85
    iget-object v7, v4, Landroid/support/v7/widget/RecyclerView;->K:Liy;

    .line 86
    .line 87
    iget v8, p1, Lku;->c:I

    .line 88
    .line 89
    invoke-virtual {v7, v8}, Liy;->d(I)Z

    .line 90
    .line 91
    .line 92
    move-result v7

    .line 93
    if-nez v7, :cond_3

    .line 94
    .line 95
    goto :goto_2

    .line 96
    :goto_1
    if-ltz v6, :cond_2

    .line 97
    .line 98
    invoke-virtual {v5, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v7

    .line 102
    check-cast v7, Lku;

    .line 103
    .line 104
    iget v7, v7, Lku;->c:I

    .line 105
    .line 106
    iget-object v8, v4, Landroid/support/v7/widget/RecyclerView;->K:Liy;

    .line 107
    .line 108
    invoke-virtual {v8, v7}, Liy;->d(I)Z

    .line 109
    .line 110
    .line 111
    move-result v7

    .line 112
    if-eqz v7, :cond_2

    .line 113
    .line 114
    :goto_2
    add-int/lit8 v6, v6, -0x1

    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_2
    add-int/2addr v6, v1

    .line 118
    :cond_3
    invoke-virtual {v5, v6, p1}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    move v5, v1

    .line 122
    goto :goto_3

    .line 123
    :cond_4
    move v5, v2

    .line 124
    :goto_3
    if-nez v5, :cond_5

    .line 125
    .line 126
    invoke-virtual {p0, p1, v1}, Lkj;->b(Lku;Z)V

    .line 127
    .line 128
    .line 129
    goto :goto_4

    .line 130
    :cond_5
    move v1, v2

    .line 131
    :goto_4
    move v2, v5

    .line 132
    goto :goto_5

    .line 133
    :cond_6
    move v1, v2

    .line 134
    :goto_5
    iget-object p0, v4, Landroid/support/v7/widget/RecyclerView;->V:Lapc;

    .line 135
    .line 136
    invoke-virtual {p0, p1}, Lapc;->j(Lku;)V

    .line 137
    .line 138
    .line 139
    if-nez v2, :cond_7

    .line 140
    .line 141
    if-nez v1, :cond_7

    .line 142
    .line 143
    if-eqz v3, :cond_7

    .line 144
    .line 145
    invoke-static {v0}, Lbop;->e(Landroid/view/View;)V

    .line 146
    .line 147
    .line 148
    const/4 p0, 0x0

    .line 149
    iput-object p0, p1, Lku;->r:Ljx;

    .line 150
    .line 151
    iput-object p0, p1, Lku;->q:Landroid/support/v7/widget/RecyclerView;

    .line 152
    .line 153
    :cond_7
    return-void

    .line 154
    :cond_8
    iget-object p0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 155
    .line 156
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 157
    .line 158
    const-string v0, "Trying to recycle an ignored view holder. You should first call stopIgnoringView(view) before calling recycle."

    .line 159
    .line 160
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    throw p1

    .line 172
    :cond_9
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 173
    .line 174
    new-instance v1, Ljava/lang/StringBuilder;

    .line 175
    .line 176
    const-string v2, "Tmp detached view should be removed from RecyclerView before it can be recycled: "

    .line 177
    .line 178
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 182
    .line 183
    .line 184
    iget-object p0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 185
    .line 186
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 191
    .line 192
    .line 193
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    throw v0

    .line 201
    :cond_a
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 202
    .line 203
    new-instance v3, Ljava/lang/StringBuilder;

    .line 204
    .line 205
    const-string v4, "Scrapped or attached views may not be recycled. isScrap:"

    .line 206
    .line 207
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    invoke-virtual {p1}, Lku;->w()Z

    .line 211
    .line 212
    .line 213
    move-result v4

    .line 214
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 215
    .line 216
    .line 217
    const-string v4, " isAttached:"

    .line 218
    .line 219
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 220
    .line 221
    .line 222
    iget-object p1, p1, Lku;->a:Landroid/view/View;

    .line 223
    .line 224
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 225
    .line 226
    .line 227
    move-result-object p1

    .line 228
    if-nez p1, :cond_b

    .line 229
    .line 230
    move v1, v2

    .line 231
    :cond_b
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 232
    .line 233
    .line 234
    iget-object p0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 235
    .line 236
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 241
    .line 242
    .line 243
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    throw v0
.end method

.method final k(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-static {p1}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/16 v0, 0xc

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Lku;->q(I)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    invoke-virtual {p1}, Lku;->y()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    iget-object v0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 20
    .line 21
    iget-object v0, v0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-virtual {p1}, Lku;->d()Ljava/util/List;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-virtual {v0, p1, v1}, Lka;->g(Lku;Ljava/util/List;)Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-nez v0, :cond_1

    .line 34
    .line 35
    iget-object v0, p0, Lkj;->b:Ljava/util/ArrayList;

    .line 36
    .line 37
    if-nez v0, :cond_0

    .line 38
    .line 39
    new-instance v0, Ljava/util/ArrayList;

    .line 40
    .line 41
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 42
    .line 43
    .line 44
    iput-object v0, p0, Lkj;->b:Ljava/util/ArrayList;

    .line 45
    .line 46
    :cond_0
    const/4 v0, 0x1

    .line 47
    invoke-virtual {p1, p0, v0}, Lku;->o(Lkj;Z)V

    .line 48
    .line 49
    .line 50
    iget-object p0, p0, Lkj;->b:Ljava/util/ArrayList;

    .line 51
    .line 52
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    invoke-virtual {p1}, Lku;->t()Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-eqz v0, :cond_2

    .line 61
    .line 62
    invoke-virtual {p1}, Lku;->v()Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-nez v0, :cond_2

    .line 67
    .line 68
    iget-object v0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 69
    .line 70
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 71
    .line 72
    iget-boolean v1, v1, Ljx;->b:Z

    .line 73
    .line 74
    if-nez v1, :cond_2

    .line 75
    .line 76
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 77
    .line 78
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    const-string v0, "Called scrap view with an invalid view. Invalid views cannot be reused from scrap, they should rebound from recycler pool."

    .line 83
    .line 84
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    throw p0

    .line 92
    :cond_2
    const/4 v0, 0x0

    .line 93
    invoke-virtual {p1, p0, v0}, Lku;->o(Lkj;Z)V

    .line 94
    .line 95
    .line 96
    iget-object p0, p0, Lkj;->a:Ljava/util/ArrayList;

    .line 97
    .line 98
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    :goto_0
    return-void
.end method

.method public final l(Lku;)V
    .locals 1

    .line 1
    iget-boolean v0, p1, Lku;->n:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lkj;->b:Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object p0, p0, Lkj;->a:Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    :goto_0
    const/4 p0, 0x0

    .line 17
    iput-object p0, p1, Lku;->m:Lkj;

    .line 18
    .line 19
    const/4 p0, 0x0

    .line 20
    iput-boolean p0, p1, Lku;->n:Z

    .line 21
    .line 22
    invoke-virtual {p1}, Lku;->i()V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final m()V
    .locals 4

    .line 1
    iget-object v0, p0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    iget-object v0, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v0, v0, Lkd;->A:I

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v0, 0x0

    .line 11
    :goto_0
    iget v1, p0, Lkj;->e:I

    .line 12
    .line 13
    add-int/2addr v1, v0

    .line 14
    iput v1, p0, Lkj;->f:I

    .line 15
    .line 16
    iget-object v0, p0, Lkj;->c:Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    add-int/lit8 v1, v1, -0x1

    .line 23
    .line 24
    :goto_1
    if-ltz v1, :cond_1

    .line 25
    .line 26
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    iget v3, p0, Lkj;->f:I

    .line 31
    .line 32
    if-le v2, v3, :cond_1

    .line 33
    .line 34
    invoke-virtual {p0, v1}, Lkj;->h(I)V

    .line 35
    .line 36
    .line 37
    add-int/lit8 v1, v1, -0x1

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    return-void
.end method

.method public final n(I)Landroid/view/View;
    .locals 2

    .line 1
    const-wide v0, 0x7fffffffffffffffL

    .line 2
    .line 3
    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1, v0, v1}, Lkj;->o(IJ)Lku;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    iget-object p0, p0, Lku;->a:Landroid/view/View;

    .line 11
    .line 12
    return-object p0
.end method

.method final o(IJ)Lku;
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    if-ltz v1, :cond_42

    .line 6
    .line 7
    iget-object v2, v0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 8
    .line 9
    iget-object v3, v2, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 10
    .line 11
    invoke-virtual {v3}, Lkr;->a()I

    .line 12
    .line 13
    .line 14
    move-result v4

    .line 15
    if-ge v1, v4, :cond_42

    .line 16
    .line 17
    iget-boolean v4, v3, Lkr;->g:Z

    .line 18
    .line 19
    const/16 v5, 0x20

    .line 20
    .line 21
    const/4 v8, 0x0

    .line 22
    if-eqz v4, :cond_5

    .line 23
    .line 24
    iget-object v4, v0, Lkj;->b:Ljava/util/ArrayList;

    .line 25
    .line 26
    if-eqz v4, :cond_3

    .line 27
    .line 28
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    if-eqz v4, :cond_3

    .line 33
    .line 34
    move v9, v8

    .line 35
    :goto_0
    if-ge v9, v4, :cond_1

    .line 36
    .line 37
    iget-object v10, v0, Lkj;->b:Ljava/util/ArrayList;

    .line 38
    .line 39
    invoke-virtual {v10, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v10

    .line 43
    check-cast v10, Lku;

    .line 44
    .line 45
    invoke-virtual {v10}, Lku;->B()Z

    .line 46
    .line 47
    .line 48
    move-result v11

    .line 49
    if-nez v11, :cond_0

    .line 50
    .line 51
    invoke-virtual {v10}, Lku;->c()I

    .line 52
    .line 53
    .line 54
    move-result v11

    .line 55
    if-ne v11, v1, :cond_0

    .line 56
    .line 57
    invoke-virtual {v10, v5}, Lku;->f(I)V

    .line 58
    .line 59
    .line 60
    goto :goto_2

    .line 61
    :cond_0
    add-int/lit8 v9, v9, 0x1

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    iget-object v9, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 65
    .line 66
    iget-boolean v9, v9, Ljx;->b:Z

    .line 67
    .line 68
    if-eqz v9, :cond_3

    .line 69
    .line 70
    iget-object v9, v2, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 71
    .line 72
    invoke-virtual {v9, v1, v8}, Laeh;->c(II)I

    .line 73
    .line 74
    .line 75
    move-result v9

    .line 76
    if-lez v9, :cond_3

    .line 77
    .line 78
    iget-object v10, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 79
    .line 80
    invoke-virtual {v10}, Ljx;->gJ()I

    .line 81
    .line 82
    .line 83
    move-result v10

    .line 84
    if-ge v9, v10, :cond_3

    .line 85
    .line 86
    iget-object v10, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 87
    .line 88
    invoke-virtual {v10, v9}, Ljx;->gN(I)J

    .line 89
    .line 90
    .line 91
    move-result-wide v9

    .line 92
    move v11, v8

    .line 93
    :goto_1
    if-ge v11, v4, :cond_3

    .line 94
    .line 95
    iget-object v12, v0, Lkj;->b:Ljava/util/ArrayList;

    .line 96
    .line 97
    invoke-virtual {v12, v11}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v12

    .line 101
    check-cast v12, Lku;

    .line 102
    .line 103
    invoke-virtual {v12}, Lku;->B()Z

    .line 104
    .line 105
    .line 106
    move-result v13

    .line 107
    if-nez v13, :cond_2

    .line 108
    .line 109
    iget-wide v13, v12, Lku;->e:J

    .line 110
    .line 111
    cmp-long v13, v13, v9

    .line 112
    .line 113
    if-nez v13, :cond_2

    .line 114
    .line 115
    invoke-virtual {v12, v5}, Lku;->f(I)V

    .line 116
    .line 117
    .line 118
    move-object v10, v12

    .line 119
    goto :goto_2

    .line 120
    :cond_2
    add-int/lit8 v11, v11, 0x1

    .line 121
    .line 122
    goto :goto_1

    .line 123
    :cond_3
    const/4 v10, 0x0

    .line 124
    :goto_2
    if-eqz v10, :cond_4

    .line 125
    .line 126
    const/4 v4, 0x1

    .line 127
    goto :goto_3

    .line 128
    :cond_4
    move v4, v8

    .line 129
    goto :goto_3

    .line 130
    :cond_5
    move v4, v8

    .line 131
    const/4 v10, 0x0

    .line 132
    :goto_3
    const/4 v9, -0x1

    .line 133
    if-nez v10, :cond_19

    .line 134
    .line 135
    iget-object v10, v0, Lkj;->a:Ljava/util/ArrayList;

    .line 136
    .line 137
    invoke-virtual {v10}, Ljava/util/ArrayList;->size()I

    .line 138
    .line 139
    .line 140
    move-result v11

    .line 141
    move v12, v8

    .line 142
    :goto_4
    if-ge v12, v11, :cond_8

    .line 143
    .line 144
    invoke-virtual {v10, v12}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v13

    .line 148
    check-cast v13, Lku;

    .line 149
    .line 150
    invoke-virtual {v13}, Lku;->B()Z

    .line 151
    .line 152
    .line 153
    move-result v14

    .line 154
    if-nez v14, :cond_7

    .line 155
    .line 156
    invoke-virtual {v13}, Lku;->c()I

    .line 157
    .line 158
    .line 159
    move-result v14

    .line 160
    if-ne v14, v1, :cond_7

    .line 161
    .line 162
    invoke-virtual {v13}, Lku;->t()Z

    .line 163
    .line 164
    .line 165
    move-result v14

    .line 166
    if-nez v14, :cond_7

    .line 167
    .line 168
    iget-boolean v14, v3, Lkr;->g:Z

    .line 169
    .line 170
    if-nez v14, :cond_6

    .line 171
    .line 172
    invoke-virtual {v13}, Lku;->v()Z

    .line 173
    .line 174
    .line 175
    move-result v14

    .line 176
    if-nez v14, :cond_7

    .line 177
    .line 178
    :cond_6
    invoke-virtual {v13, v5}, Lku;->f(I)V

    .line 179
    .line 180
    .line 181
    move-object v10, v13

    .line 182
    goto/16 :goto_7

    .line 183
    .line 184
    :cond_7
    add-int/lit8 v12, v12, 0x1

    .line 185
    .line 186
    goto :goto_4

    .line 187
    :cond_8
    iget-object v10, v2, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 188
    .line 189
    iget-object v11, v10, Lid;->b:Ljava/util/List;

    .line 190
    .line 191
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 192
    .line 193
    .line 194
    move-result v12

    .line 195
    move v13, v8

    .line 196
    :goto_5
    if-ge v13, v12, :cond_a

    .line 197
    .line 198
    invoke-interface {v11, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v14

    .line 202
    check-cast v14, Landroid/view/View;

    .line 203
    .line 204
    iget-object v15, v10, Lid;->e:Lacjv;

    .line 205
    .line 206
    invoke-static {v14}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 207
    .line 208
    .line 209
    move-result-object v15

    .line 210
    invoke-virtual {v15}, Lku;->c()I

    .line 211
    .line 212
    .line 213
    move-result v6

    .line 214
    if-ne v6, v1, :cond_9

    .line 215
    .line 216
    invoke-virtual {v15}, Lku;->t()Z

    .line 217
    .line 218
    .line 219
    move-result v6

    .line 220
    if-nez v6, :cond_9

    .line 221
    .line 222
    invoke-virtual {v15}, Lku;->v()Z

    .line 223
    .line 224
    .line 225
    move-result v6

    .line 226
    if-eqz v6, :cond_b

    .line 227
    .line 228
    :cond_9
    add-int/lit8 v13, v13, 0x1

    .line 229
    .line 230
    goto :goto_5

    .line 231
    :cond_a
    const/4 v14, 0x0

    .line 232
    :cond_b
    if-eqz v14, :cond_f

    .line 233
    .line 234
    invoke-static {v14}, Landroid/support/v7/widget/RecyclerView;->io(Landroid/view/View;)Lku;

    .line 235
    .line 236
    .line 237
    move-result-object v6

    .line 238
    iget-object v10, v2, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 239
    .line 240
    iget-object v11, v10, Lid;->e:Lacjv;

    .line 241
    .line 242
    invoke-virtual {v11, v14}, Lacjv;->az(Landroid/view/View;)I

    .line 243
    .line 244
    .line 245
    move-result v11

    .line 246
    if-ltz v11, :cond_e

    .line 247
    .line 248
    iget-object v12, v10, Lid;->a:Lic;

    .line 249
    .line 250
    invoke-virtual {v12, v11}, Lic;->f(I)Z

    .line 251
    .line 252
    .line 253
    move-result v13

    .line 254
    if-eqz v13, :cond_d

    .line 255
    .line 256
    invoke-virtual {v12, v11}, Lic;->b(I)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {v10, v14}, Lid;->l(Landroid/view/View;)V

    .line 260
    .line 261
    .line 262
    iget-object v10, v2, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 263
    .line 264
    invoke-virtual {v10, v14}, Lid;->c(Landroid/view/View;)I

    .line 265
    .line 266
    .line 267
    move-result v10

    .line 268
    if-eq v10, v9, :cond_c

    .line 269
    .line 270
    iget-object v11, v2, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 271
    .line 272
    invoke-virtual {v11, v10}, Lid;->h(I)V

    .line 273
    .line 274
    .line 275
    invoke-virtual {v0, v14}, Lkj;->k(Landroid/view/View;)V

    .line 276
    .line 277
    .line 278
    const/16 v10, 0x2020

    .line 279
    .line 280
    invoke-virtual {v6, v10}, Lku;->f(I)V

    .line 281
    .line 282
    .line 283
    move-object v10, v6

    .line 284
    goto :goto_7

    .line 285
    :cond_c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 286
    .line 287
    new-instance v1, Ljava/lang/StringBuilder;

    .line 288
    .line 289
    const-string v3, "layout index should not be -1 after unhiding a view:"

    .line 290
    .line 291
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 292
    .line 293
    .line 294
    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 295
    .line 296
    .line 297
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 298
    .line 299
    .line 300
    move-result-object v2

    .line 301
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 302
    .line 303
    .line 304
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 305
    .line 306
    .line 307
    move-result-object v1

    .line 308
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 309
    .line 310
    .line 311
    throw v0

    .line 312
    :cond_d
    new-instance v0, Ljava/lang/RuntimeException;

    .line 313
    .line 314
    invoke-static {v14}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 315
    .line 316
    .line 317
    invoke-virtual {v14}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v1

    .line 321
    const-string v2, "trying to unhide a view that was not hidden"

    .line 322
    .line 323
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 324
    .line 325
    .line 326
    move-result-object v1

    .line 327
    invoke-direct {v0, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 328
    .line 329
    .line 330
    throw v0

    .line 331
    :cond_e
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 332
    .line 333
    invoke-static {v14}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    invoke-virtual {v14}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    move-result-object v1

    .line 340
    const-string v2, "view is not a child, cannot hide "

    .line 341
    .line 342
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object v1

    .line 346
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    throw v0

    .line 350
    :cond_f
    iget-object v6, v0, Lkj;->c:Ljava/util/ArrayList;

    .line 351
    .line 352
    invoke-virtual {v6}, Ljava/util/ArrayList;->size()I

    .line 353
    .line 354
    .line 355
    move-result v10

    .line 356
    move v11, v8

    .line 357
    :goto_6
    if-ge v11, v10, :cond_11

    .line 358
    .line 359
    invoke-virtual {v6, v11}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    move-result-object v12

    .line 363
    check-cast v12, Lku;

    .line 364
    .line 365
    invoke-virtual {v12}, Lku;->t()Z

    .line 366
    .line 367
    .line 368
    move-result v13

    .line 369
    if-nez v13, :cond_10

    .line 370
    .line 371
    invoke-virtual {v12}, Lku;->c()I

    .line 372
    .line 373
    .line 374
    move-result v13

    .line 375
    if-ne v13, v1, :cond_10

    .line 376
    .line 377
    invoke-virtual {v12}, Lku;->r()Z

    .line 378
    .line 379
    .line 380
    move-result v13

    .line 381
    if-nez v13, :cond_10

    .line 382
    .line 383
    invoke-virtual {v6, v11}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 384
    .line 385
    .line 386
    move-object v10, v12

    .line 387
    goto :goto_7

    .line 388
    :cond_10
    add-int/lit8 v11, v11, 0x1

    .line 389
    .line 390
    goto :goto_6

    .line 391
    :cond_11
    const/4 v10, 0x0

    .line 392
    :goto_7
    if-eqz v10, :cond_19

    .line 393
    .line 394
    invoke-virtual {v10}, Lku;->v()Z

    .line 395
    .line 396
    .line 397
    move-result v6

    .line 398
    if-eqz v6, :cond_12

    .line 399
    .line 400
    iget-boolean v6, v3, Lkr;->g:Z

    .line 401
    .line 402
    if-nez v6, :cond_17

    .line 403
    .line 404
    goto :goto_8

    .line 405
    :cond_12
    iget v6, v10, Lku;->c:I

    .line 406
    .line 407
    if-ltz v6, :cond_18

    .line 408
    .line 409
    iget-object v11, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 410
    .line 411
    invoke-virtual {v11}, Ljx;->gJ()I

    .line 412
    .line 413
    .line 414
    move-result v11

    .line 415
    if-ge v6, v11, :cond_18

    .line 416
    .line 417
    iget-boolean v6, v3, Lkr;->g:Z

    .line 418
    .line 419
    if-nez v6, :cond_13

    .line 420
    .line 421
    iget-object v6, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 422
    .line 423
    iget v11, v10, Lku;->c:I

    .line 424
    .line 425
    invoke-virtual {v6, v11}, Ljx;->b(I)I

    .line 426
    .line 427
    .line 428
    move-result v6

    .line 429
    iget v11, v10, Lku;->f:I

    .line 430
    .line 431
    if-ne v6, v11, :cond_14

    .line 432
    .line 433
    :cond_13
    iget-object v6, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 434
    .line 435
    iget-boolean v11, v6, Ljx;->b:Z

    .line 436
    .line 437
    if-eqz v11, :cond_17

    .line 438
    .line 439
    iget-wide v11, v10, Lku;->e:J

    .line 440
    .line 441
    iget v13, v10, Lku;->c:I

    .line 442
    .line 443
    invoke-virtual {v6, v13}, Ljx;->gN(I)J

    .line 444
    .line 445
    .line 446
    move-result-wide v13

    .line 447
    cmp-long v6, v11, v13

    .line 448
    .line 449
    if-eqz v6, :cond_17

    .line 450
    .line 451
    :cond_14
    :goto_8
    const/4 v6, 0x4

    .line 452
    invoke-virtual {v10, v6}, Lku;->f(I)V

    .line 453
    .line 454
    .line 455
    invoke-virtual {v10}, Lku;->w()Z

    .line 456
    .line 457
    .line 458
    move-result v6

    .line 459
    if-eqz v6, :cond_15

    .line 460
    .line 461
    iget-object v6, v10, Lku;->a:Landroid/view/View;

    .line 462
    .line 463
    invoke-virtual {v2, v6, v8}, Landroid/support/v7/widget/RecyclerView;->removeDetachedView(Landroid/view/View;Z)V

    .line 464
    .line 465
    .line 466
    invoke-virtual {v10}, Lku;->p()V

    .line 467
    .line 468
    .line 469
    goto :goto_9

    .line 470
    :cond_15
    invoke-virtual {v10}, Lku;->B()Z

    .line 471
    .line 472
    .line 473
    move-result v6

    .line 474
    if-eqz v6, :cond_16

    .line 475
    .line 476
    invoke-virtual {v10}, Lku;->i()V

    .line 477
    .line 478
    .line 479
    :cond_16
    :goto_9
    invoke-virtual {v0, v10}, Lkj;->j(Lku;)V

    .line 480
    .line 481
    .line 482
    const/4 v10, 0x0

    .line 483
    goto :goto_a

    .line 484
    :cond_17
    const/4 v4, 0x1

    .line 485
    goto :goto_a

    .line 486
    :cond_18
    new-instance v0, Ljava/lang/IndexOutOfBoundsException;

    .line 487
    .line 488
    new-instance v1, Ljava/lang/StringBuilder;

    .line 489
    .line 490
    const-string v3, "Inconsistency detected. Invalid view holder adapter position"

    .line 491
    .line 492
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 493
    .line 494
    .line 495
    invoke-virtual {v1, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 496
    .line 497
    .line 498
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 499
    .line 500
    .line 501
    move-result-object v2

    .line 502
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 503
    .line 504
    .line 505
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 506
    .line 507
    .line 508
    move-result-object v1

    .line 509
    invoke-direct {v0, v1}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 510
    .line 511
    .line 512
    throw v0

    .line 513
    :cond_19
    :goto_a
    if-nez v10, :cond_2c

    .line 514
    .line 515
    iget-object v6, v2, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 516
    .line 517
    invoke-virtual {v6, v1, v8}, Laeh;->c(II)I

    .line 518
    .line 519
    .line 520
    move-result v6

    .line 521
    if-ltz v6, :cond_2b

    .line 522
    .line 523
    iget-object v15, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 524
    .line 525
    invoke-virtual {v15}, Ljx;->gJ()I

    .line 526
    .line 527
    .line 528
    move-result v15

    .line 529
    if-ge v6, v15, :cond_2b

    .line 530
    .line 531
    iget-object v15, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 532
    .line 533
    invoke-virtual {v15, v6}, Ljx;->b(I)I

    .line 534
    .line 535
    .line 536
    move-result v15

    .line 537
    move/from16 v16, v9

    .line 538
    .line 539
    iget-object v9, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 540
    .line 541
    const-wide/16 v17, 0x0

    .line 542
    .line 543
    iget-boolean v11, v9, Ljx;->b:Z

    .line 544
    .line 545
    if-eqz v11, :cond_21

    .line 546
    .line 547
    invoke-virtual {v9, v6}, Ljx;->gN(I)J

    .line 548
    .line 549
    .line 550
    move-result-wide v9

    .line 551
    iget-object v11, v0, Lkj;->a:Ljava/util/ArrayList;

    .line 552
    .line 553
    invoke-virtual {v11}, Ljava/util/ArrayList;->size()I

    .line 554
    .line 555
    .line 556
    move-result v12

    .line 557
    add-int/lit8 v12, v12, -0x1

    .line 558
    .line 559
    :goto_b
    if-ltz v12, :cond_1d

    .line 560
    .line 561
    invoke-virtual {v11, v12}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 562
    .line 563
    .line 564
    move-result-object v19

    .line 565
    const-wide v20, 0x7fffffffffffffffL

    .line 566
    .line 567
    .line 568
    .line 569
    .line 570
    move-object/from16 v13, v19

    .line 571
    .line 572
    check-cast v13, Lku;

    .line 573
    .line 574
    iget-wide v7, v13, Lku;->e:J

    .line 575
    .line 576
    cmp-long v7, v7, v9

    .line 577
    .line 578
    if-nez v7, :cond_1c

    .line 579
    .line 580
    invoke-virtual {v13}, Lku;->B()Z

    .line 581
    .line 582
    .line 583
    move-result v7

    .line 584
    if-nez v7, :cond_1c

    .line 585
    .line 586
    iget v7, v13, Lku;->f:I

    .line 587
    .line 588
    if-ne v15, v7, :cond_1b

    .line 589
    .line 590
    invoke-virtual {v13, v5}, Lku;->f(I)V

    .line 591
    .line 592
    .line 593
    invoke-virtual {v13}, Lku;->v()Z

    .line 594
    .line 595
    .line 596
    move-result v5

    .line 597
    if-eqz v5, :cond_1a

    .line 598
    .line 599
    iget-boolean v3, v3, Lkr;->g:Z

    .line 600
    .line 601
    if-nez v3, :cond_1a

    .line 602
    .line 603
    const/4 v3, 0x2

    .line 604
    const/16 v5, 0xe

    .line 605
    .line 606
    invoke-virtual {v13, v3, v5}, Lku;->m(II)V

    .line 607
    .line 608
    .line 609
    :cond_1a
    move-object v10, v13

    .line 610
    goto :goto_e

    .line 611
    :cond_1b
    invoke-virtual {v11, v12}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 612
    .line 613
    .line 614
    iget-object v7, v13, Lku;->a:Landroid/view/View;

    .line 615
    .line 616
    const/4 v8, 0x0

    .line 617
    invoke-virtual {v2, v7, v8}, Landroid/support/v7/widget/RecyclerView;->removeDetachedView(Landroid/view/View;Z)V

    .line 618
    .line 619
    .line 620
    invoke-virtual {v0, v7}, Lkj;->f(Landroid/view/View;)V

    .line 621
    .line 622
    .line 623
    :cond_1c
    add-int/lit8 v12, v12, -0x1

    .line 624
    .line 625
    goto :goto_b

    .line 626
    :cond_1d
    const-wide v20, 0x7fffffffffffffffL

    .line 627
    .line 628
    .line 629
    .line 630
    .line 631
    iget-object v3, v0, Lkj;->c:Ljava/util/ArrayList;

    .line 632
    .line 633
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 634
    .line 635
    .line 636
    move-result v5

    .line 637
    add-int/lit8 v5, v5, -0x1

    .line 638
    .line 639
    :goto_c
    if-ltz v5, :cond_20

    .line 640
    .line 641
    invoke-virtual {v3, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 642
    .line 643
    .line 644
    move-result-object v7

    .line 645
    check-cast v7, Lku;

    .line 646
    .line 647
    iget-wide v11, v7, Lku;->e:J

    .line 648
    .line 649
    cmp-long v8, v11, v9

    .line 650
    .line 651
    if-nez v8, :cond_1f

    .line 652
    .line 653
    invoke-virtual {v7}, Lku;->r()Z

    .line 654
    .line 655
    .line 656
    move-result v8

    .line 657
    if-nez v8, :cond_1f

    .line 658
    .line 659
    iget v8, v7, Lku;->f:I

    .line 660
    .line 661
    if-ne v15, v8, :cond_1e

    .line 662
    .line 663
    invoke-virtual {v3, v5}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 664
    .line 665
    .line 666
    move-object v10, v7

    .line 667
    goto :goto_e

    .line 668
    :cond_1e
    invoke-virtual {v0, v5}, Lkj;->h(I)V

    .line 669
    .line 670
    .line 671
    goto :goto_d

    .line 672
    :cond_1f
    add-int/lit8 v5, v5, -0x1

    .line 673
    .line 674
    goto :goto_c

    .line 675
    :cond_20
    :goto_d
    const/4 v10, 0x0

    .line 676
    :goto_e
    if-eqz v10, :cond_22

    .line 677
    .line 678
    iput v6, v10, Lku;->c:I

    .line 679
    .line 680
    const/4 v4, 0x1

    .line 681
    goto :goto_f

    .line 682
    :cond_21
    const-wide v20, 0x7fffffffffffffffL

    .line 683
    .line 684
    .line 685
    .line 686
    .line 687
    :cond_22
    :goto_f
    if-nez v10, :cond_26

    .line 688
    .line 689
    invoke-virtual {v0}, Lkj;->p()Lywd;

    .line 690
    .line 691
    .line 692
    move-result-object v3

    .line 693
    iget-object v3, v3, Lywd;->a:Ljava/lang/Object;

    .line 694
    .line 695
    check-cast v3, Landroid/util/SparseArray;

    .line 696
    .line 697
    invoke-virtual {v3, v15}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 698
    .line 699
    .line 700
    move-result-object v3

    .line 701
    check-cast v3, Lki;

    .line 702
    .line 703
    if-eqz v3, :cond_24

    .line 704
    .line 705
    iget-object v3, v3, Lki;->a:Ljava/util/ArrayList;

    .line 706
    .line 707
    invoke-virtual {v3}, Ljava/util/ArrayList;->isEmpty()Z

    .line 708
    .line 709
    .line 710
    move-result v5

    .line 711
    if-nez v5, :cond_24

    .line 712
    .line 713
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 714
    .line 715
    .line 716
    move-result v5

    .line 717
    add-int/lit8 v5, v5, -0x1

    .line 718
    .line 719
    :goto_10
    if-ltz v5, :cond_24

    .line 720
    .line 721
    invoke-virtual {v3, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 722
    .line 723
    .line 724
    move-result-object v6

    .line 725
    check-cast v6, Lku;

    .line 726
    .line 727
    invoke-virtual {v6}, Lku;->r()Z

    .line 728
    .line 729
    .line 730
    move-result v6

    .line 731
    if-nez v6, :cond_23

    .line 732
    .line 733
    invoke-virtual {v3, v5}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 734
    .line 735
    .line 736
    move-result-object v3

    .line 737
    check-cast v3, Lku;

    .line 738
    .line 739
    goto :goto_11

    .line 740
    :cond_23
    add-int/lit8 v5, v5, -0x1

    .line 741
    .line 742
    goto :goto_10

    .line 743
    :cond_24
    const/4 v3, 0x0

    .line 744
    :goto_11
    if-eqz v3, :cond_25

    .line 745
    .line 746
    invoke-virtual {v3}, Lku;->l()V

    .line 747
    .line 748
    .line 749
    :cond_25
    move-object v10, v3

    .line 750
    :cond_26
    if-nez v10, :cond_2d

    .line 751
    .line 752
    cmp-long v3, p2, v20

    .line 753
    .line 754
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 755
    .line 756
    .line 757
    move-result-wide v5

    .line 758
    if-eqz v3, :cond_27

    .line 759
    .line 760
    iget-object v3, v0, Lkj;->h:Lywd;

    .line 761
    .line 762
    invoke-virtual {v3, v15}, Lywd;->j(I)Lki;

    .line 763
    .line 764
    .line 765
    move-result-object v3

    .line 766
    iget-wide v7, v3, Lki;->c:J

    .line 767
    .line 768
    cmp-long v3, v7, v17

    .line 769
    .line 770
    if-eqz v3, :cond_27

    .line 771
    .line 772
    add-long/2addr v7, v5

    .line 773
    cmp-long v3, v7, p2

    .line 774
    .line 775
    if-ltz v3, :cond_27

    .line 776
    .line 777
    const/4 v6, 0x0

    .line 778
    return-object v6

    .line 779
    :cond_27
    iget-object v3, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 780
    .line 781
    :try_start_0
    invoke-static {}, Lblw;->c()Z

    .line 782
    .line 783
    .line 784
    move-result v7

    .line 785
    if-eqz v7, :cond_28

    .line 786
    .line 787
    const-string v7, "RV onCreateViewHolder type=0x%X"

    .line 788
    .line 789
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 790
    .line 791
    .line 792
    move-result-object v8

    .line 793
    const/4 v14, 0x1

    .line 794
    new-array v9, v14, [Ljava/lang/Object;

    .line 795
    .line 796
    const/16 v19, 0x0

    .line 797
    .line 798
    aput-object v8, v9, v19

    .line 799
    .line 800
    invoke-static {v7, v9}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 801
    .line 802
    .line 803
    move-result-object v7

    .line 804
    invoke-static {v7}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 805
    .line 806
    .line 807
    :cond_28
    invoke-virtual {v3, v2, v15}, Ljx;->d(Landroid/view/ViewGroup;I)Lku;

    .line 808
    .line 809
    .line 810
    move-result-object v10

    .line 811
    iget-object v2, v10, Lku;->a:Landroid/view/View;

    .line 812
    .line 813
    invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 814
    .line 815
    .line 816
    move-result-object v2

    .line 817
    if-nez v2, :cond_2a

    .line 818
    .line 819
    iput v15, v10, Lku;->f:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 820
    .line 821
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 822
    .line 823
    .line 824
    iget-object v2, v10, Lku;->a:Landroid/view/View;

    .line 825
    .line 826
    invoke-static {v2}, Landroid/support/v7/widget/RecyclerView;->ip(Landroid/view/View;)Landroid/support/v7/widget/RecyclerView;

    .line 827
    .line 828
    .line 829
    move-result-object v2

    .line 830
    if-eqz v2, :cond_29

    .line 831
    .line 832
    new-instance v3, Ljava/lang/ref/WeakReference;

    .line 833
    .line 834
    invoke-direct {v3, v2}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 835
    .line 836
    .line 837
    iput-object v3, v10, Lku;->b:Ljava/lang/ref/WeakReference;

    .line 838
    .line 839
    :cond_29
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 840
    .line 841
    .line 842
    move-result-wide v2

    .line 843
    iget-object v7, v0, Lkj;->h:Lywd;

    .line 844
    .line 845
    sub-long/2addr v2, v5

    .line 846
    invoke-virtual {v7, v15}, Lywd;->j(I)Lki;

    .line 847
    .line 848
    .line 849
    move-result-object v5

    .line 850
    iget-wide v6, v5, Lki;->c:J

    .line 851
    .line 852
    invoke-static {v6, v7, v2, v3}, Lywd;->o(JJ)J

    .line 853
    .line 854
    .line 855
    move-result-wide v2

    .line 856
    iput-wide v2, v5, Lki;->c:J

    .line 857
    .line 858
    goto :goto_12

    .line 859
    :cond_2a
    :try_start_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 860
    .line 861
    const-string v1, "ViewHolder views must not be attached when created. Ensure that you are not passing \'true\' to the attachToRoot parameter of LayoutInflater.inflate(..., boolean attachToRoot)"

    .line 862
    .line 863
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 864
    .line 865
    .line 866
    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 867
    :catchall_0
    move-exception v0

    .line 868
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 869
    .line 870
    .line 871
    throw v0

    .line 872
    :cond_2b
    new-instance v0, Ljava/lang/IndexOutOfBoundsException;

    .line 873
    .line 874
    new-instance v4, Ljava/lang/StringBuilder;

    .line 875
    .line 876
    const-string v5, "Inconsistency detected. Invalid item position "

    .line 877
    .line 878
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 879
    .line 880
    .line 881
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 882
    .line 883
    .line 884
    const-string v1, "(offset:"

    .line 885
    .line 886
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 887
    .line 888
    .line 889
    invoke-virtual {v4, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 890
    .line 891
    .line 892
    const-string v1, ").state:"

    .line 893
    .line 894
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 895
    .line 896
    .line 897
    invoke-virtual {v3}, Lkr;->a()I

    .line 898
    .line 899
    .line 900
    move-result v1

    .line 901
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 902
    .line 903
    .line 904
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 905
    .line 906
    .line 907
    move-result-object v1

    .line 908
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 909
    .line 910
    .line 911
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 912
    .line 913
    .line 914
    move-result-object v1

    .line 915
    invoke-direct {v0, v1}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 916
    .line 917
    .line 918
    throw v0

    .line 919
    :cond_2c
    const-wide/16 v17, 0x0

    .line 920
    .line 921
    const-wide v20, 0x7fffffffffffffffL

    .line 922
    .line 923
    .line 924
    .line 925
    .line 926
    :cond_2d
    :goto_12
    if-eqz v4, :cond_2e

    .line 927
    .line 928
    iget-object v2, v0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 929
    .line 930
    iget-object v3, v2, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 931
    .line 932
    iget-boolean v5, v3, Lkr;->g:Z

    .line 933
    .line 934
    if-nez v5, :cond_2e

    .line 935
    .line 936
    const/16 v5, 0x2000

    .line 937
    .line 938
    invoke-virtual {v10, v5}, Lku;->q(I)Z

    .line 939
    .line 940
    .line 941
    move-result v6

    .line 942
    if-eqz v6, :cond_2e

    .line 943
    .line 944
    const/4 v8, 0x0

    .line 945
    invoke-virtual {v10, v8, v5}, Lku;->m(II)V

    .line 946
    .line 947
    .line 948
    iget-boolean v3, v3, Lkr;->j:Z

    .line 949
    .line 950
    if-eqz v3, :cond_2e

    .line 951
    .line 952
    invoke-static {v10}, Lka;->i(Lku;)V

    .line 953
    .line 954
    .line 955
    invoke-virtual {v10}, Lku;->d()Ljava/util/List;

    .line 956
    .line 957
    .line 958
    invoke-static {v10}, Lka;->o(Lku;)Lcsb;

    .line 959
    .line 960
    .line 961
    move-result-object v3

    .line 962
    invoke-virtual {v2, v10, v3}, Landroid/support/v7/widget/RecyclerView;->aJ(Lku;Lcsb;)V

    .line 963
    .line 964
    .line 965
    :cond_2e
    iget-object v2, v0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 966
    .line 967
    iget-object v3, v2, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 968
    .line 969
    iget-boolean v5, v3, Lkr;->g:Z

    .line 970
    .line 971
    if-eqz v5, :cond_2f

    .line 972
    .line 973
    invoke-virtual {v10}, Lku;->s()Z

    .line 974
    .line 975
    .line 976
    move-result v5

    .line 977
    if-eqz v5, :cond_2f

    .line 978
    .line 979
    iput v1, v10, Lku;->g:I

    .line 980
    .line 981
    goto :goto_13

    .line 982
    :cond_2f
    invoke-virtual {v10}, Lku;->s()Z

    .line 983
    .line 984
    .line 985
    move-result v5

    .line 986
    if-eqz v5, :cond_30

    .line 987
    .line 988
    invoke-virtual {v10}, Lku;->z()Z

    .line 989
    .line 990
    .line 991
    move-result v5

    .line 992
    if-nez v5, :cond_30

    .line 993
    .line 994
    invoke-virtual {v10}, Lku;->t()Z

    .line 995
    .line 996
    .line 997
    move-result v5

    .line 998
    if-eqz v5, :cond_31

    .line 999
    .line 1000
    :cond_30
    iget-object v5, v2, Landroid/support/v7/widget/RecyclerView;->U:Laeh;

    .line 1001
    .line 1002
    const/4 v8, 0x0

    .line 1003
    invoke-virtual {v5, v1, v8}, Laeh;->c(II)I

    .line 1004
    .line 1005
    .line 1006
    move-result v5

    .line 1007
    const/4 v6, 0x0

    .line 1008
    iput-object v6, v10, Lku;->r:Ljx;

    .line 1009
    .line 1010
    iput-object v2, v10, Lku;->q:Landroid/support/v7/widget/RecyclerView;

    .line 1011
    .line 1012
    iget v6, v10, Lku;->f:I

    .line 1013
    .line 1014
    cmp-long v7, p2, v20

    .line 1015
    .line 1016
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 1017
    .line 1018
    .line 1019
    move-result-wide v8

    .line 1020
    if-eqz v7, :cond_32

    .line 1021
    .line 1022
    iget-object v7, v0, Lkj;->h:Lywd;

    .line 1023
    .line 1024
    invoke-virtual {v7, v6}, Lywd;->j(I)Lki;

    .line 1025
    .line 1026
    .line 1027
    move-result-object v6

    .line 1028
    iget-wide v6, v6, Lki;->d:J

    .line 1029
    .line 1030
    cmp-long v11, v6, v17

    .line 1031
    .line 1032
    if-eqz v11, :cond_32

    .line 1033
    .line 1034
    add-long/2addr v6, v8

    .line 1035
    cmp-long v6, v6, p2

    .line 1036
    .line 1037
    if-ltz v6, :cond_32

    .line 1038
    .line 1039
    :cond_31
    :goto_13
    const/4 v8, 0x0

    .line 1040
    const/4 v14, 0x1

    .line 1041
    const/16 v19, 0x0

    .line 1042
    .line 1043
    goto/16 :goto_18

    .line 1044
    .line 1045
    :cond_32
    invoke-virtual {v10}, Lku;->x()Z

    .line 1046
    .line 1047
    .line 1048
    move-result v6

    .line 1049
    if-eqz v6, :cond_33

    .line 1050
    .line 1051
    iget-object v6, v10, Lku;->a:Landroid/view/View;

    .line 1052
    .line 1053
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->getChildCount()I

    .line 1054
    .line 1055
    .line 1056
    move-result v7

    .line 1057
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 1058
    .line 1059
    .line 1060
    move-result-object v11

    .line 1061
    invoke-static {v2, v6, v7, v11}, Landroid/support/v7/widget/RecyclerView;->q(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V

    .line 1062
    .line 1063
    .line 1064
    const/4 v6, 0x1

    .line 1065
    goto :goto_14

    .line 1066
    :cond_33
    const/4 v6, 0x0

    .line 1067
    :goto_14
    iget-object v7, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 1068
    .line 1069
    iget-object v11, v10, Lku;->r:Ljx;

    .line 1070
    .line 1071
    if-nez v11, :cond_34

    .line 1072
    .line 1073
    const/4 v11, 0x1

    .line 1074
    goto :goto_15

    .line 1075
    :cond_34
    const/4 v11, 0x0

    .line 1076
    :goto_15
    if-eqz v11, :cond_36

    .line 1077
    .line 1078
    iput v5, v10, Lku;->c:I

    .line 1079
    .line 1080
    iget-boolean v12, v7, Ljx;->b:Z

    .line 1081
    .line 1082
    if-eqz v12, :cond_35

    .line 1083
    .line 1084
    invoke-virtual {v7, v5}, Ljx;->gN(I)J

    .line 1085
    .line 1086
    .line 1087
    move-result-wide v12

    .line 1088
    iput-wide v12, v10, Lku;->e:J

    .line 1089
    .line 1090
    :cond_35
    const/16 v12, 0x207

    .line 1091
    .line 1092
    const/4 v14, 0x1

    .line 1093
    invoke-virtual {v10, v14, v12}, Lku;->m(II)V

    .line 1094
    .line 1095
    .line 1096
    invoke-static {}, Lblw;->c()Z

    .line 1097
    .line 1098
    .line 1099
    move-result v12

    .line 1100
    if-eqz v12, :cond_36

    .line 1101
    .line 1102
    iget v12, v10, Lku;->f:I

    .line 1103
    .line 1104
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1105
    .line 1106
    .line 1107
    move-result-object v12

    .line 1108
    new-array v13, v14, [Ljava/lang/Object;

    .line 1109
    .line 1110
    const/16 v19, 0x0

    .line 1111
    .line 1112
    aput-object v12, v13, v19

    .line 1113
    .line 1114
    const-string v12, "RV onBindViewHolder type=0x%X"

    .line 1115
    .line 1116
    invoke-static {v12, v13}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1117
    .line 1118
    .line 1119
    move-result-object v12

    .line 1120
    invoke-static {v12}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 1121
    .line 1122
    .line 1123
    goto :goto_16

    .line 1124
    :cond_36
    const/16 v19, 0x0

    .line 1125
    .line 1126
    :goto_16
    iput-object v7, v10, Lku;->r:Ljx;

    .line 1127
    .line 1128
    invoke-virtual {v10}, Lku;->d()Ljava/util/List;

    .line 1129
    .line 1130
    .line 1131
    move-result-object v12

    .line 1132
    invoke-virtual {v7, v10, v5, v12}, Ljx;->q(Lku;ILjava/util/List;)V

    .line 1133
    .line 1134
    .line 1135
    if-eqz v11, :cond_38

    .line 1136
    .line 1137
    invoke-virtual {v10}, Lku;->h()V

    .line 1138
    .line 1139
    .line 1140
    iget-object v5, v10, Lku;->a:Landroid/view/View;

    .line 1141
    .line 1142
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 1143
    .line 1144
    .line 1145
    move-result-object v5

    .line 1146
    instance-of v7, v5, Lke;

    .line 1147
    .line 1148
    if-eqz v7, :cond_37

    .line 1149
    .line 1150
    check-cast v5, Lke;

    .line 1151
    .line 1152
    const/4 v14, 0x1

    .line 1153
    iput-boolean v14, v5, Lke;->e:Z

    .line 1154
    .line 1155
    :cond_37
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1156
    .line 1157
    .line 1158
    :cond_38
    if-eqz v6, :cond_39

    .line 1159
    .line 1160
    iget-object v5, v10, Lku;->a:Landroid/view/View;

    .line 1161
    .line 1162
    invoke-static {v2, v5}, Landroid/support/v7/widget/RecyclerView;->hd(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;)V

    .line 1163
    .line 1164
    .line 1165
    :cond_39
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 1166
    .line 1167
    .line 1168
    move-result-wide v5

    .line 1169
    iget-object v0, v0, Lkj;->h:Lywd;

    .line 1170
    .line 1171
    iget v7, v10, Lku;->f:I

    .line 1172
    .line 1173
    sub-long/2addr v5, v8

    .line 1174
    invoke-virtual {v0, v7}, Lywd;->j(I)Lki;

    .line 1175
    .line 1176
    .line 1177
    move-result-object v0

    .line 1178
    iget-wide v7, v0, Lki;->d:J

    .line 1179
    .line 1180
    invoke-static {v7, v8, v5, v6}, Lywd;->o(JJ)J

    .line 1181
    .line 1182
    .line 1183
    move-result-wide v5

    .line 1184
    iput-wide v5, v0, Lki;->d:J

    .line 1185
    .line 1186
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->at()Z

    .line 1187
    .line 1188
    .line 1189
    move-result v0

    .line 1190
    if-eqz v0, :cond_3c

    .line 1191
    .line 1192
    iget-object v0, v10, Lku;->a:Landroid/view/View;

    .line 1193
    .line 1194
    invoke-virtual {v0}, Landroid/view/View;->getImportantForAccessibility()I

    .line 1195
    .line 1196
    .line 1197
    move-result v5

    .line 1198
    const/4 v14, 0x1

    .line 1199
    if-nez v5, :cond_3a

    .line 1200
    .line 1201
    invoke-virtual {v0, v14}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 1202
    .line 1203
    .line 1204
    :cond_3a
    iget-object v5, v2, Landroid/support/v7/widget/RecyclerView;->P:Lkw;

    .line 1205
    .line 1206
    if-eqz v5, :cond_3d

    .line 1207
    .line 1208
    invoke-virtual {v5}, Lkw;->j()Lbnb;

    .line 1209
    .line 1210
    .line 1211
    move-result-object v5

    .line 1212
    instance-of v6, v5, Lkv;

    .line 1213
    .line 1214
    if-eqz v6, :cond_3b

    .line 1215
    .line 1216
    move-object v6, v5

    .line 1217
    check-cast v6, Lkv;

    .line 1218
    .line 1219
    invoke-static {v0}, Lboz;->c(Landroid/view/View;)Lbnb;

    .line 1220
    .line 1221
    .line 1222
    move-result-object v7

    .line 1223
    if-eqz v7, :cond_3b

    .line 1224
    .line 1225
    if-eq v7, v6, :cond_3b

    .line 1226
    .line 1227
    iget-object v6, v6, Lkv;->b:Ljava/util/Map;

    .line 1228
    .line 1229
    invoke-interface {v6, v0, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1230
    .line 1231
    .line 1232
    :cond_3b
    invoke-static {v0, v5}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 1233
    .line 1234
    .line 1235
    goto :goto_17

    .line 1236
    :cond_3c
    const/4 v14, 0x1

    .line 1237
    :cond_3d
    :goto_17
    iget-boolean v0, v3, Lkr;->g:Z

    .line 1238
    .line 1239
    if-eqz v0, :cond_3e

    .line 1240
    .line 1241
    iput v1, v10, Lku;->g:I

    .line 1242
    .line 1243
    :cond_3e
    move v8, v14

    .line 1244
    :goto_18
    iget-object v0, v10, Lku;->a:Landroid/view/View;

    .line 1245
    .line 1246
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 1247
    .line 1248
    .line 1249
    move-result-object v1

    .line 1250
    if-nez v1, :cond_3f

    .line 1251
    .line 1252
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->generateDefaultLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 1253
    .line 1254
    .line 1255
    move-result-object v1

    .line 1256
    invoke-virtual {v0, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 1257
    .line 1258
    .line 1259
    goto :goto_19

    .line 1260
    :cond_3f
    invoke-virtual {v2, v1}, Landroid/support/v7/widget/RecyclerView;->checkLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Z

    .line 1261
    .line 1262
    .line 1263
    move-result v3

    .line 1264
    if-nez v3, :cond_40

    .line 1265
    .line 1266
    invoke-virtual {v2, v1}, Landroid/support/v7/widget/RecyclerView;->generateLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Landroid/view/ViewGroup$LayoutParams;

    .line 1267
    .line 1268
    .line 1269
    move-result-object v1

    .line 1270
    invoke-virtual {v0, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 1271
    .line 1272
    .line 1273
    goto :goto_19

    .line 1274
    :cond_40
    check-cast v1, Lke;

    .line 1275
    .line 1276
    :goto_19
    check-cast v1, Lke;

    .line 1277
    .line 1278
    iput-object v10, v1, Lke;->c:Lku;

    .line 1279
    .line 1280
    if-eqz v4, :cond_41

    .line 1281
    .line 1282
    if-eqz v8, :cond_41

    .line 1283
    .line 1284
    move v7, v14

    .line 1285
    goto :goto_1a

    .line 1286
    :cond_41
    move/from16 v7, v19

    .line 1287
    .line 1288
    :goto_1a
    iput-boolean v7, v1, Lke;->f:Z

    .line 1289
    .line 1290
    move-object v6, v10

    .line 1291
    return-object v6

    .line 1292
    :cond_42
    new-instance v2, Ljava/lang/IndexOutOfBoundsException;

    .line 1293
    .line 1294
    new-instance v3, Ljava/lang/StringBuilder;

    .line 1295
    .line 1296
    const-string v4, "Invalid item position "

    .line 1297
    .line 1298
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 1299
    .line 1300
    .line 1301
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 1302
    .line 1303
    .line 1304
    const/16 v4, 0x28

    .line 1305
    .line 1306
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 1307
    .line 1308
    .line 1309
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 1310
    .line 1311
    .line 1312
    const-string v1, "). Item count:"

    .line 1313
    .line 1314
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1315
    .line 1316
    .line 1317
    iget-object v0, v0, Lkj;->g:Landroid/support/v7/widget/RecyclerView;

    .line 1318
    .line 1319
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 1320
    .line 1321
    invoke-virtual {v1}, Lkr;->a()I

    .line 1322
    .line 1323
    .line 1324
    move-result v1

    .line 1325
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 1326
    .line 1327
    .line 1328
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->hb()Ljava/lang/String;

    .line 1329
    .line 1330
    .line 1331
    move-result-object v0

    .line 1332
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1333
    .line 1334
    .line 1335
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1336
    .line 1337
    .line 1338
    move-result-object v0

    .line 1339
    invoke-direct {v2, v0}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 1340
    .line 1341
    .line 1342
    throw v2
.end method

.method public final p()Lywd;
    .locals 1

    .line 1
    iget-object v0, p0, Lkj;->h:Lywd;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lywd;

    .line 6
    .line 7
    invoke-direct {v0}, Lywd;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lkj;->h:Lywd;

    .line 11
    .line 12
    invoke-virtual {p0}, Lkj;->d()V

    .line 13
    .line 14
    .line 15
    :cond_0
    iget-object p0, p0, Lkj;->h:Lywd;

    .line 16
    .line 17
    return-object p0
.end method
