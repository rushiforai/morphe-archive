.class public Landroid/support/v7/widget/StaggeredGridLayoutManager;
.super Lkd;
.source "PG"

# interfaces
.implements Lkp;


# instance fields
.field private final I:Llc;

.field private J:Z

.field private final K:Z

.field private L:[I

.field private final M:Ljava/lang/Runnable;

.field public a:I

.field public b:[Llg;

.field public c:Ljs;

.field d:Ljs;

.field public e:Z

.field f:Z

.field public g:I

.field public h:I

.field public i:I

.field public j:Llf;

.field public k:Lnu;

.field private l:I

.field private m:I

.field private final n:Ljd;

.field private o:Ljava/util/BitSet;

.field private p:Z

.field private q:Z

.field private r:I

.field private final s:Landroid/graphics/Rect;


# direct methods
.method public constructor <init>(I)V
    .locals 4

    .line 87
    invoke-direct {p0}, Lkd;-><init>()V

    const/4 v0, -0x1

    iput v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    const/4 v1, 0x0

    iput-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    iput-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    iput v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    const/high16 v0, -0x80000000

    iput v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->h:I

    new-instance v0, Lnu;

    const/4 v2, 0x0

    invoke-direct {v0, v2}, Lnu;-><init>([B)V

    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    const/4 v0, 0x2

    iput v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->i:I

    new-instance v0, Landroid/graphics/Rect;

    .line 88
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->s:Landroid/graphics/Rect;

    new-instance v0, Llc;

    .line 89
    invoke-direct {v0, p0}, Llc;-><init>(Landroid/support/v7/widget/StaggeredGridLayoutManager;)V

    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->I:Llc;

    iput-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J:Z

    const/4 v0, 0x1

    iput-boolean v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->K:Z

    new-instance v1, Lan;

    const/16 v3, 0x10

    invoke-direct {v1, p0, v3, v2}, Lan;-><init>(Ljava/lang/Object;I[B)V

    iput-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->M:Ljava/lang/Runnable;

    iput v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 90
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->O(I)V

    new-instance p1, Ljd;

    invoke-direct {p1}, Ljd;-><init>()V

    iput-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 91
    invoke-direct {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->am()V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V
    .locals 3

    .line 1
    invoke-direct {p0}, Lkd;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    .line 9
    .line 10
    iput-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 11
    .line 12
    iput v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 13
    .line 14
    const/high16 v0, -0x80000000

    .line 15
    .line 16
    iput v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->h:I

    .line 17
    .line 18
    new-instance v0, Lnu;

    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    invoke-direct {v0, v2}, Lnu;-><init>([B)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 25
    .line 26
    const/4 v0, 0x2

    .line 27
    iput v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->i:I

    .line 28
    .line 29
    new-instance v0, Landroid/graphics/Rect;

    .line 30
    .line 31
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->s:Landroid/graphics/Rect;

    .line 35
    .line 36
    new-instance v0, Llc;

    .line 37
    .line 38
    invoke-direct {v0, p0}, Llc;-><init>(Landroid/support/v7/widget/StaggeredGridLayoutManager;)V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->I:Llc;

    .line 42
    .line 43
    iput-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J:Z

    .line 44
    .line 45
    const/4 v0, 0x1

    .line 46
    iput-boolean v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->K:Z

    .line 47
    .line 48
    new-instance v0, Lan;

    .line 49
    .line 50
    const/16 v1, 0x10

    .line 51
    .line 52
    invoke-direct {v0, p0, v1, v2}, Lan;-><init>(Ljava/lang/Object;I[B)V

    .line 53
    .line 54
    .line 55
    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->M:Ljava/lang/Runnable;

    .line 56
    .line 57
    invoke-static {p1, p2, p3, p4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aN(Landroid/content/Context;Landroid/util/AttributeSet;II)Lkc;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    iget p2, p1, Lkc;->a:I

    .line 62
    .line 63
    invoke-virtual {p0, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->M(I)V

    .line 64
    .line 65
    .line 66
    iget p2, p1, Lkc;->b:I

    .line 67
    .line 68
    invoke-virtual {p0, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->O(I)V

    .line 69
    .line 70
    .line 71
    iget-boolean p1, p1, Lkc;->c:Z

    .line 72
    .line 73
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->N(Z)V

    .line 74
    .line 75
    .line 76
    new-instance p1, Ljd;

    .line 77
    .line 78
    invoke-direct {p1}, Ljd;-><init>()V

    .line 79
    .line 80
    .line 81
    iput-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 82
    .line 83
    invoke-direct {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->am()V

    .line 84
    .line 85
    .line 86
    return-void
.end method

.method private final X(I)I
    .locals 3

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, -0x1

    .line 6
    const/4 v2, 0x1

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-boolean p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 10
    .line 11
    if-eqz p0, :cond_2

    .line 12
    .line 13
    goto :goto_1

    .line 14
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-lt p1, v0, :cond_1

    .line 19
    .line 20
    const/4 p1, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    move p1, v2

    .line 23
    :goto_0
    iget-boolean p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 24
    .line 25
    if-ne p1, p0, :cond_2

    .line 26
    .line 27
    :goto_1
    move v1, v2

    .line 28
    :cond_2
    return v1
.end method

.method private final Y(Lkr;)I
    .locals 6

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 10
    .line 11
    iget-boolean v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->K:Z

    .line 12
    .line 13
    xor-int/lit8 v0, v5, 0x1

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->A(Z)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->q(Z)Landroid/view/View;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    move-object v4, p0

    .line 24
    move-object v0, p1

    .line 25
    invoke-static/range {v0 .. v5}, Lkz;->c(Lkr;Ljs;Landroid/view/View;Landroid/view/View;Lkd;Z)I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    :goto_0
    return p0
.end method

.method private final aa(Lkr;)I
    .locals 7

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 10
    .line 11
    iget-boolean v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->K:Z

    .line 12
    .line 13
    xor-int/lit8 v0, v5, 0x1

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->A(Z)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->q(Z)Landroid/view/View;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    iget-boolean v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 24
    .line 25
    move-object v4, p0

    .line 26
    move-object v0, p1

    .line 27
    invoke-static/range {v0 .. v6}, Lkz;->d(Lkr;Ljs;Landroid/view/View;Landroid/view/View;Lkd;ZZ)I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    :goto_0
    return p0
.end method

.method private final ac(Lkr;)I
    .locals 6

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 10
    .line 11
    iget-boolean v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->K:Z

    .line 12
    .line 13
    xor-int/lit8 v0, v5, 0x1

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->A(Z)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->q(Z)Landroid/view/View;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    move-object v4, p0

    .line 24
    move-object v0, p1

    .line 25
    invoke-static/range {v0 .. v5}, Lkz;->e(Lkr;Ljs;Landroid/view/View;Landroid/view/View;Lkd;Z)I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    :goto_0
    return p0
.end method

.method private final ad(I)I
    .locals 5

    .line 1
    const/4 v0, -0x1

    .line 2
    const/4 v1, 0x1

    .line 3
    if-eq p1, v1, :cond_5

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    if-eq p1, v2, :cond_4

    .line 7
    .line 8
    const/16 v2, 0x11

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    const/high16 v4, -0x80000000

    .line 12
    .line 13
    if-eq p1, v2, :cond_1

    .line 14
    .line 15
    const/16 v2, 0x21

    .line 16
    .line 17
    if-eq p1, v2, :cond_2

    .line 18
    .line 19
    const/16 v0, 0x42

    .line 20
    .line 21
    if-eq p1, v0, :cond_0

    .line 22
    .line 23
    const/16 v0, 0x82

    .line 24
    .line 25
    if-ne p1, v0, :cond_3

    .line 26
    .line 27
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 28
    .line 29
    if-ne p0, v1, :cond_3

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    move v0, v1

    .line 33
    :cond_1
    move v1, v3

    .line 34
    :cond_2
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 35
    .line 36
    if-eq p0, v1, :cond_7

    .line 37
    .line 38
    :cond_3
    move v0, v4

    .line 39
    goto :goto_1

    .line 40
    :cond_4
    iget p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 41
    .line 42
    if-eq p1, v1, :cond_6

    .line 43
    .line 44
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->R()Z

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    if-eqz p0, :cond_6

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_5
    iget p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 52
    .line 53
    if-eq p1, v1, :cond_7

    .line 54
    .line 55
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->R()Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-eqz p0, :cond_7

    .line 60
    .line 61
    :cond_6
    :goto_0
    move v0, v1

    .line 62
    :cond_7
    :goto_1
    return v0
.end method

.method private final ag(Lkj;Ljd;Lkr;)I
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->o:Ljava/util/BitSet;

    .line 8
    .line 9
    iget v4, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 10
    .line 11
    const/4 v5, 0x0

    .line 12
    const/4 v6, 0x1

    .line 13
    invoke-virtual {v3, v5, v4, v6}, Ljava/util/BitSet;->set(IIZ)V

    .line 14
    .line 15
    .line 16
    iget-object v3, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 17
    .line 18
    iget-boolean v4, v3, Ljd;->i:Z

    .line 19
    .line 20
    if-eqz v4, :cond_1

    .line 21
    .line 22
    iget v4, v2, Ljd;->e:I

    .line 23
    .line 24
    if-ne v4, v6, :cond_0

    .line 25
    .line 26
    const v4, 0x7fffffff

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/high16 v4, -0x80000000

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    iget v4, v2, Ljd;->e:I

    .line 34
    .line 35
    if-ne v4, v6, :cond_2

    .line 36
    .line 37
    iget v4, v2, Ljd;->g:I

    .line 38
    .line 39
    iget v9, v2, Ljd;->b:I

    .line 40
    .line 41
    add-int/2addr v4, v9

    .line 42
    goto :goto_0

    .line 43
    :cond_2
    iget v4, v2, Ljd;->f:I

    .line 44
    .line 45
    iget v9, v2, Ljd;->b:I

    .line 46
    .line 47
    sub-int/2addr v4, v9

    .line 48
    :goto_0
    iget v9, v2, Ljd;->e:I

    .line 49
    .line 50
    invoke-direct {v0, v9, v4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bR(II)V

    .line 51
    .line 52
    .line 53
    iget-boolean v9, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 54
    .line 55
    iget-object v10, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 56
    .line 57
    if-eqz v9, :cond_3

    .line 58
    .line 59
    invoke-virtual {v10}, Ljs;->f()I

    .line 60
    .line 61
    .line 62
    move-result v9

    .line 63
    goto :goto_1

    .line 64
    :cond_3
    invoke-virtual {v10}, Ljs;->j()I

    .line 65
    .line 66
    .line 67
    move-result v9

    .line 68
    :goto_1
    move v10, v5

    .line 69
    :goto_2
    invoke-virtual/range {p2 .. p3}, Ljd;->a(Lkr;)Z

    .line 70
    .line 71
    .line 72
    move-result v11

    .line 73
    const/4 v12, -0x1

    .line 74
    if-eqz v11, :cond_2b

    .line 75
    .line 76
    iget-boolean v11, v3, Ljd;->i:Z

    .line 77
    .line 78
    if-nez v11, :cond_4

    .line 79
    .line 80
    iget-object v11, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->o:Ljava/util/BitSet;

    .line 81
    .line 82
    invoke-virtual {v11}, Ljava/util/BitSet;->isEmpty()Z

    .line 83
    .line 84
    .line 85
    move-result v11

    .line 86
    if-nez v11, :cond_2b

    .line 87
    .line 88
    :cond_4
    iget v10, v2, Ljd;->c:I

    .line 89
    .line 90
    invoke-virtual {v1, v10}, Lkj;->n(I)Landroid/view/View;

    .line 91
    .line 92
    .line 93
    move-result-object v10

    .line 94
    iget v11, v2, Ljd;->c:I

    .line 95
    .line 96
    iget v13, v2, Ljd;->d:I

    .line 97
    .line 98
    add-int/2addr v11, v13

    .line 99
    iput v11, v2, Ljd;->c:I

    .line 100
    .line 101
    invoke-virtual {v10}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 102
    .line 103
    .line 104
    move-result-object v11

    .line 105
    check-cast v11, Lld;

    .line 106
    .line 107
    invoke-virtual {v11}, Lke;->a()I

    .line 108
    .line 109
    .line 110
    move-result v13

    .line 111
    iget-object v14, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 112
    .line 113
    iget-object v14, v14, Lnu;->a:Ljava/lang/Object;

    .line 114
    .line 115
    if-eqz v14, :cond_5

    .line 116
    .line 117
    check-cast v14, [I

    .line 118
    .line 119
    array-length v15, v14

    .line 120
    if-ge v13, v15, :cond_5

    .line 121
    .line 122
    aget v14, v14, v13

    .line 123
    .line 124
    goto :goto_3

    .line 125
    :cond_5
    move v14, v12

    .line 126
    :goto_3
    if-ne v14, v12, :cond_6

    .line 127
    .line 128
    move v15, v6

    .line 129
    goto :goto_4

    .line 130
    :cond_6
    move v15, v5

    .line 131
    :goto_4
    if-eqz v15, :cond_d

    .line 132
    .line 133
    iget-boolean v14, v11, Lld;->b:Z

    .line 134
    .line 135
    if-eqz v14, :cond_7

    .line 136
    .line 137
    iget-object v14, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 138
    .line 139
    aget-object v14, v14, v5

    .line 140
    .line 141
    goto :goto_8

    .line 142
    :cond_7
    iget v14, v2, Ljd;->e:I

    .line 143
    .line 144
    invoke-direct {v0, v14}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bU(I)Z

    .line 145
    .line 146
    .line 147
    move-result v14

    .line 148
    iget v7, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 149
    .line 150
    if-eqz v14, :cond_8

    .line 151
    .line 152
    add-int/lit8 v7, v7, -0x1

    .line 153
    .line 154
    move v14, v12

    .line 155
    move/from16 v16, v14

    .line 156
    .line 157
    goto :goto_5

    .line 158
    :cond_8
    move/from16 v16, v6

    .line 159
    .line 160
    move v14, v7

    .line 161
    move v7, v5

    .line 162
    :goto_5
    iget v8, v2, Ljd;->e:I

    .line 163
    .line 164
    iget-object v5, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 165
    .line 166
    const/16 v18, 0x0

    .line 167
    .line 168
    if-ne v8, v6, :cond_a

    .line 169
    .line 170
    invoke-virtual {v5}, Ljs;->j()I

    .line 171
    .line 172
    .line 173
    move-result v5

    .line 174
    const v8, 0x7fffffff

    .line 175
    .line 176
    .line 177
    :goto_6
    if-eq v7, v14, :cond_c

    .line 178
    .line 179
    iget-object v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 180
    .line 181
    aget-object v12, v12, v7

    .line 182
    .line 183
    invoke-virtual {v12, v5}, Llg;->e(I)I

    .line 184
    .line 185
    .line 186
    move-result v6

    .line 187
    if-ge v6, v8, :cond_9

    .line 188
    .line 189
    move v8, v6

    .line 190
    move-object/from16 v18, v12

    .line 191
    .line 192
    :cond_9
    add-int v7, v7, v16

    .line 193
    .line 194
    goto :goto_6

    .line 195
    :cond_a
    invoke-virtual {v5}, Ljs;->f()I

    .line 196
    .line 197
    .line 198
    move-result v5

    .line 199
    const/high16 v6, -0x80000000

    .line 200
    .line 201
    :goto_7
    if-eq v7, v14, :cond_c

    .line 202
    .line 203
    iget-object v8, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 204
    .line 205
    aget-object v8, v8, v7

    .line 206
    .line 207
    invoke-virtual {v8, v5}, Llg;->g(I)I

    .line 208
    .line 209
    .line 210
    move-result v12

    .line 211
    if-le v12, v6, :cond_b

    .line 212
    .line 213
    move-object/from16 v18, v8

    .line 214
    .line 215
    move v6, v12

    .line 216
    :cond_b
    add-int v7, v7, v16

    .line 217
    .line 218
    goto :goto_7

    .line 219
    :cond_c
    move-object/from16 v14, v18

    .line 220
    .line 221
    :goto_8
    iget-object v5, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 222
    .line 223
    invoke-virtual {v5, v13}, Lnu;->d(I)V

    .line 224
    .line 225
    .line 226
    iget-object v5, v5, Lnu;->a:Ljava/lang/Object;

    .line 227
    .line 228
    iget v6, v14, Llg;->e:I

    .line 229
    .line 230
    check-cast v5, [I

    .line 231
    .line 232
    aput v6, v5, v13

    .line 233
    .line 234
    goto :goto_9

    .line 235
    :cond_d
    iget-object v5, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 236
    .line 237
    aget-object v14, v5, v14

    .line 238
    .line 239
    :goto_9
    iput-object v14, v11, Lld;->a:Llg;

    .line 240
    .line 241
    iget v5, v2, Ljd;->e:I

    .line 242
    .line 243
    const/4 v6, 0x1

    .line 244
    if-ne v5, v6, :cond_e

    .line 245
    .line 246
    const/4 v5, -0x1

    .line 247
    const/4 v7, 0x0

    .line 248
    invoke-super {v0, v10, v5, v7}, Lkd;->aR(Landroid/view/View;IZ)V

    .line 249
    .line 250
    .line 251
    goto :goto_a

    .line 252
    :cond_e
    const/4 v7, 0x0

    .line 253
    invoke-super {v0, v10, v7, v7}, Lkd;->aR(Landroid/view/View;IZ)V

    .line 254
    .line 255
    .line 256
    :goto_a
    iget-boolean v5, v11, Lld;->b:Z

    .line 257
    .line 258
    iget v7, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 259
    .line 260
    if-eqz v5, :cond_10

    .line 261
    .line 262
    if-ne v7, v6, :cond_f

    .line 263
    .line 264
    iget v5, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->r:I

    .line 265
    .line 266
    invoke-virtual {v0}, Lkd;->aC()I

    .line 267
    .line 268
    .line 269
    move-result v7

    .line 270
    iget v8, v0, Lkd;->D:I

    .line 271
    .line 272
    invoke-virtual {v0}, Lkd;->aM()I

    .line 273
    .line 274
    .line 275
    move-result v12

    .line 276
    invoke-virtual {v0}, Lkd;->aH()I

    .line 277
    .line 278
    .line 279
    move-result v16

    .line 280
    add-int v12, v12, v16

    .line 281
    .line 282
    move/from16 v16, v15

    .line 283
    .line 284
    iget v15, v11, Lld;->height:I

    .line 285
    .line 286
    invoke-static {v7, v8, v12, v15, v6}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aB(IIIIZ)I

    .line 287
    .line 288
    .line 289
    move-result v7

    .line 290
    invoke-direct {v0, v10, v5, v7}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bV(Landroid/view/View;II)V

    .line 291
    .line 292
    .line 293
    goto :goto_b

    .line 294
    :cond_f
    move/from16 v16, v15

    .line 295
    .line 296
    iget v5, v0, Lkd;->E:I

    .line 297
    .line 298
    iget v7, v0, Lkd;->C:I

    .line 299
    .line 300
    invoke-virtual {v0}, Lkd;->aJ()I

    .line 301
    .line 302
    .line 303
    move-result v8

    .line 304
    invoke-virtual {v0}, Lkd;->aK()I

    .line 305
    .line 306
    .line 307
    move-result v12

    .line 308
    add-int/2addr v8, v12

    .line 309
    iget v12, v11, Lld;->width:I

    .line 310
    .line 311
    invoke-static {v5, v7, v8, v12, v6}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aB(IIIIZ)I

    .line 312
    .line 313
    .line 314
    move-result v5

    .line 315
    iget v7, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->r:I

    .line 316
    .line 317
    invoke-direct {v0, v10, v5, v7}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bV(Landroid/view/View;II)V

    .line 318
    .line 319
    .line 320
    goto :goto_b

    .line 321
    :cond_10
    move/from16 v16, v15

    .line 322
    .line 323
    if-ne v7, v6, :cond_11

    .line 324
    .line 325
    iget v5, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 326
    .line 327
    iget v7, v0, Lkd;->C:I

    .line 328
    .line 329
    iget v8, v11, Lld;->width:I

    .line 330
    .line 331
    const/4 v12, 0x0

    .line 332
    invoke-static {v5, v7, v12, v8, v12}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aB(IIIIZ)I

    .line 333
    .line 334
    .line 335
    move-result v5

    .line 336
    invoke-virtual {v0}, Lkd;->aC()I

    .line 337
    .line 338
    .line 339
    move-result v7

    .line 340
    iget v8, v0, Lkd;->D:I

    .line 341
    .line 342
    invoke-virtual {v0}, Lkd;->aM()I

    .line 343
    .line 344
    .line 345
    move-result v12

    .line 346
    invoke-virtual {v0}, Lkd;->aH()I

    .line 347
    .line 348
    .line 349
    move-result v15

    .line 350
    add-int/2addr v12, v15

    .line 351
    iget v15, v11, Lld;->height:I

    .line 352
    .line 353
    invoke-static {v7, v8, v12, v15, v6}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aB(IIIIZ)I

    .line 354
    .line 355
    .line 356
    move-result v7

    .line 357
    invoke-direct {v0, v10, v5, v7}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bV(Landroid/view/View;II)V

    .line 358
    .line 359
    .line 360
    goto :goto_b

    .line 361
    :cond_11
    iget v5, v0, Lkd;->E:I

    .line 362
    .line 363
    iget v7, v0, Lkd;->C:I

    .line 364
    .line 365
    invoke-virtual {v0}, Lkd;->aJ()I

    .line 366
    .line 367
    .line 368
    move-result v8

    .line 369
    invoke-virtual {v0}, Lkd;->aK()I

    .line 370
    .line 371
    .line 372
    move-result v12

    .line 373
    add-int/2addr v8, v12

    .line 374
    iget v12, v11, Lld;->width:I

    .line 375
    .line 376
    invoke-static {v5, v7, v8, v12, v6}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aB(IIIIZ)I

    .line 377
    .line 378
    .line 379
    move-result v5

    .line 380
    iget v7, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 381
    .line 382
    iget v8, v0, Lkd;->D:I

    .line 383
    .line 384
    iget v12, v11, Lld;->height:I

    .line 385
    .line 386
    const/4 v15, 0x0

    .line 387
    invoke-static {v7, v8, v15, v12, v15}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aB(IIIIZ)I

    .line 388
    .line 389
    .line 390
    move-result v7

    .line 391
    invoke-direct {v0, v10, v5, v7}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bV(Landroid/view/View;II)V

    .line 392
    .line 393
    .line 394
    :goto_b
    iget v5, v2, Ljd;->e:I

    .line 395
    .line 396
    if-ne v5, v6, :cond_14

    .line 397
    .line 398
    iget-boolean v5, v11, Lld;->b:Z

    .line 399
    .line 400
    if-eqz v5, :cond_12

    .line 401
    .line 402
    invoke-direct {v0, v9}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ai(I)I

    .line 403
    .line 404
    .line 405
    move-result v5

    .line 406
    goto :goto_c

    .line 407
    :cond_12
    invoke-virtual {v14, v9}, Llg;->e(I)I

    .line 408
    .line 409
    .line 410
    move-result v5

    .line 411
    :goto_c
    iget-object v6, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 412
    .line 413
    invoke-virtual {v6, v10}, Ljs;->b(Landroid/view/View;)I

    .line 414
    .line 415
    .line 416
    move-result v6

    .line 417
    add-int/2addr v6, v5

    .line 418
    if-eqz v16, :cond_17

    .line 419
    .line 420
    iget-boolean v7, v11, Lld;->b:Z

    .line 421
    .line 422
    if-eqz v7, :cond_17

    .line 423
    .line 424
    new-instance v7, Lle;

    .line 425
    .line 426
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 427
    .line 428
    .line 429
    iget v8, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 430
    .line 431
    new-array v8, v8, [I

    .line 432
    .line 433
    iput-object v8, v7, Lle;->c:[I

    .line 434
    .line 435
    const/4 v8, 0x0

    .line 436
    :goto_d
    iget v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 437
    .line 438
    if-ge v8, v12, :cond_13

    .line 439
    .line 440
    iget-object v12, v7, Lle;->c:[I

    .line 441
    .line 442
    iget-object v15, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 443
    .line 444
    aget-object v15, v15, v8

    .line 445
    .line 446
    invoke-virtual {v15, v5}, Llg;->e(I)I

    .line 447
    .line 448
    .line 449
    move-result v15

    .line 450
    sub-int v15, v5, v15

    .line 451
    .line 452
    aput v15, v12, v8

    .line 453
    .line 454
    add-int/lit8 v8, v8, 0x1

    .line 455
    .line 456
    goto :goto_d

    .line 457
    :cond_13
    const/4 v8, -0x1

    .line 458
    iput v8, v7, Lle;->b:I

    .line 459
    .line 460
    iput v13, v7, Lle;->a:I

    .line 461
    .line 462
    iget-object v8, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 463
    .line 464
    invoke-virtual {v8, v7}, Lnu;->b(Lle;)V

    .line 465
    .line 466
    .line 467
    goto :goto_10

    .line 468
    :cond_14
    iget-boolean v5, v11, Lld;->b:Z

    .line 469
    .line 470
    if-eqz v5, :cond_15

    .line 471
    .line 472
    invoke-direct {v0, v9}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ak(I)I

    .line 473
    .line 474
    .line 475
    move-result v5

    .line 476
    goto :goto_e

    .line 477
    :cond_15
    invoke-virtual {v14, v9}, Llg;->g(I)I

    .line 478
    .line 479
    .line 480
    move-result v5

    .line 481
    :goto_e
    move v6, v5

    .line 482
    iget-object v5, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 483
    .line 484
    invoke-virtual {v5, v10}, Ljs;->b(Landroid/view/View;)I

    .line 485
    .line 486
    .line 487
    move-result v5

    .line 488
    sub-int v5, v6, v5

    .line 489
    .line 490
    if-eqz v16, :cond_17

    .line 491
    .line 492
    iget-boolean v7, v11, Lld;->b:Z

    .line 493
    .line 494
    if-eqz v7, :cond_17

    .line 495
    .line 496
    new-instance v7, Lle;

    .line 497
    .line 498
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 499
    .line 500
    .line 501
    iget v8, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 502
    .line 503
    new-array v8, v8, [I

    .line 504
    .line 505
    iput-object v8, v7, Lle;->c:[I

    .line 506
    .line 507
    const/4 v8, 0x0

    .line 508
    :goto_f
    iget v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 509
    .line 510
    if-ge v8, v12, :cond_16

    .line 511
    .line 512
    iget-object v12, v7, Lle;->c:[I

    .line 513
    .line 514
    iget-object v15, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 515
    .line 516
    aget-object v15, v15, v8

    .line 517
    .line 518
    invoke-virtual {v15, v6}, Llg;->g(I)I

    .line 519
    .line 520
    .line 521
    move-result v15

    .line 522
    sub-int/2addr v15, v6

    .line 523
    aput v15, v12, v8

    .line 524
    .line 525
    add-int/lit8 v8, v8, 0x1

    .line 526
    .line 527
    goto :goto_f

    .line 528
    :cond_16
    const/4 v8, 0x1

    .line 529
    iput v8, v7, Lle;->b:I

    .line 530
    .line 531
    iput v13, v7, Lle;->a:I

    .line 532
    .line 533
    iget-object v8, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 534
    .line 535
    invoke-virtual {v8, v7}, Lnu;->b(Lle;)V

    .line 536
    .line 537
    .line 538
    :cond_17
    :goto_10
    iget-boolean v7, v11, Lld;->b:Z

    .line 539
    .line 540
    if-eqz v7, :cond_1e

    .line 541
    .line 542
    iget v7, v2, Ljd;->d:I

    .line 543
    .line 544
    const/4 v8, -0x1

    .line 545
    if-ne v7, v8, :cond_1e

    .line 546
    .line 547
    const/4 v8, 0x1

    .line 548
    if-eqz v16, :cond_18

    .line 549
    .line 550
    iput-boolean v8, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J:Z

    .line 551
    .line 552
    move v7, v8

    .line 553
    goto :goto_14

    .line 554
    :cond_18
    iget v7, v2, Ljd;->e:I

    .line 555
    .line 556
    iget-object v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 557
    .line 558
    if-ne v7, v8, :cond_19

    .line 559
    .line 560
    const/16 v17, 0x0

    .line 561
    .line 562
    aget-object v7, v12, v17

    .line 563
    .line 564
    const/high16 v8, -0x80000000

    .line 565
    .line 566
    invoke-virtual {v7, v8}, Llg;->e(I)I

    .line 567
    .line 568
    .line 569
    move-result v7

    .line 570
    const/4 v12, 0x1

    .line 571
    :goto_11
    iget v15, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 572
    .line 573
    if-ge v12, v15, :cond_1c

    .line 574
    .line 575
    iget-object v15, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 576
    .line 577
    aget-object v15, v15, v12

    .line 578
    .line 579
    invoke-virtual {v15, v8}, Llg;->e(I)I

    .line 580
    .line 581
    .line 582
    move-result v15

    .line 583
    if-ne v15, v7, :cond_1a

    .line 584
    .line 585
    add-int/lit8 v12, v12, 0x1

    .line 586
    .line 587
    goto :goto_11

    .line 588
    :cond_19
    const/high16 v8, -0x80000000

    .line 589
    .line 590
    const/16 v17, 0x0

    .line 591
    .line 592
    aget-object v7, v12, v17

    .line 593
    .line 594
    invoke-virtual {v7, v8}, Llg;->g(I)I

    .line 595
    .line 596
    .line 597
    move-result v7

    .line 598
    const/4 v12, 0x1

    .line 599
    :goto_12
    iget v15, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 600
    .line 601
    if-ge v12, v15, :cond_1c

    .line 602
    .line 603
    iget-object v15, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 604
    .line 605
    aget-object v15, v15, v12

    .line 606
    .line 607
    invoke-virtual {v15, v8}, Llg;->g(I)I

    .line 608
    .line 609
    .line 610
    move-result v15

    .line 611
    if-eq v15, v7, :cond_1b

    .line 612
    .line 613
    :cond_1a
    const/16 v20, 0x0

    .line 614
    .line 615
    goto :goto_13

    .line 616
    :cond_1b
    add-int/lit8 v12, v12, 0x1

    .line 617
    .line 618
    goto :goto_12

    .line 619
    :cond_1c
    const/16 v20, 0x1

    .line 620
    .line 621
    :goto_13
    const/4 v7, 0x1

    .line 622
    xor-int/lit8 v12, v20, 0x1

    .line 623
    .line 624
    if-eqz v12, :cond_1f

    .line 625
    .line 626
    iget-object v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 627
    .line 628
    invoke-virtual {v12, v13}, Lnu;->a(I)Lle;

    .line 629
    .line 630
    .line 631
    move-result-object v12

    .line 632
    if-eqz v12, :cond_1d

    .line 633
    .line 634
    iput-boolean v7, v12, Lle;->d:Z

    .line 635
    .line 636
    :cond_1d
    iput-boolean v7, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J:Z

    .line 637
    .line 638
    goto :goto_14

    .line 639
    :cond_1e
    const/4 v7, 0x1

    .line 640
    :cond_1f
    :goto_14
    iget v12, v2, Ljd;->e:I

    .line 641
    .line 642
    if-ne v12, v7, :cond_21

    .line 643
    .line 644
    iget-boolean v7, v11, Lld;->b:Z

    .line 645
    .line 646
    if-eqz v7, :cond_20

    .line 647
    .line 648
    iget v7, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 649
    .line 650
    const/16 v19, -0x1

    .line 651
    .line 652
    add-int/lit8 v7, v7, -0x1

    .line 653
    .line 654
    :goto_15
    if-ltz v7, :cond_23

    .line 655
    .line 656
    iget-object v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 657
    .line 658
    aget-object v12, v12, v7

    .line 659
    .line 660
    invoke-virtual {v12, v10}, Llg;->i(Landroid/view/View;)V

    .line 661
    .line 662
    .line 663
    add-int/lit8 v7, v7, -0x1

    .line 664
    .line 665
    goto :goto_15

    .line 666
    :cond_20
    iget-object v7, v11, Lld;->a:Llg;

    .line 667
    .line 668
    invoke-virtual {v7, v10}, Llg;->i(Landroid/view/View;)V

    .line 669
    .line 670
    .line 671
    goto :goto_17

    .line 672
    :cond_21
    iget-boolean v7, v11, Lld;->b:Z

    .line 673
    .line 674
    if-eqz v7, :cond_22

    .line 675
    .line 676
    iget v7, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 677
    .line 678
    const/16 v19, -0x1

    .line 679
    .line 680
    add-int/lit8 v7, v7, -0x1

    .line 681
    .line 682
    :goto_16
    if-ltz v7, :cond_23

    .line 683
    .line 684
    iget-object v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 685
    .line 686
    aget-object v12, v12, v7

    .line 687
    .line 688
    invoke-virtual {v12, v10}, Llg;->q(Landroid/view/View;)V

    .line 689
    .line 690
    .line 691
    add-int/lit8 v7, v7, -0x1

    .line 692
    .line 693
    goto :goto_16

    .line 694
    :cond_22
    iget-object v7, v11, Lld;->a:Llg;

    .line 695
    .line 696
    invoke-virtual {v7, v10}, Llg;->q(Landroid/view/View;)V

    .line 697
    .line 698
    .line 699
    :cond_23
    :goto_17
    invoke-virtual {v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->R()Z

    .line 700
    .line 701
    .line 702
    move-result v7

    .line 703
    if-eqz v7, :cond_25

    .line 704
    .line 705
    iget v7, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 706
    .line 707
    const/4 v12, 0x1

    .line 708
    if-ne v7, v12, :cond_25

    .line 709
    .line 710
    iget-boolean v7, v11, Lld;->b:Z

    .line 711
    .line 712
    iget-object v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 713
    .line 714
    if-eqz v7, :cond_24

    .line 715
    .line 716
    invoke-virtual {v12}, Ljs;->f()I

    .line 717
    .line 718
    .line 719
    move-result v7

    .line 720
    goto :goto_18

    .line 721
    :cond_24
    invoke-virtual {v12}, Ljs;->f()I

    .line 722
    .line 723
    .line 724
    move-result v7

    .line 725
    iget v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 726
    .line 727
    const/16 v19, -0x1

    .line 728
    .line 729
    add-int/lit8 v12, v12, -0x1

    .line 730
    .line 731
    iget v13, v14, Llg;->e:I

    .line 732
    .line 733
    sub-int/2addr v12, v13

    .line 734
    iget v13, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 735
    .line 736
    mul-int/2addr v12, v13

    .line 737
    sub-int/2addr v7, v12

    .line 738
    :goto_18
    iget-object v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 739
    .line 740
    invoke-virtual {v12, v10}, Ljs;->b(Landroid/view/View;)I

    .line 741
    .line 742
    .line 743
    move-result v12

    .line 744
    sub-int v12, v7, v12

    .line 745
    .line 746
    goto :goto_1a

    .line 747
    :cond_25
    iget-boolean v7, v11, Lld;->b:Z

    .line 748
    .line 749
    if-eqz v7, :cond_26

    .line 750
    .line 751
    iget-object v7, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 752
    .line 753
    invoke-virtual {v7}, Ljs;->j()I

    .line 754
    .line 755
    .line 756
    move-result v7

    .line 757
    goto :goto_19

    .line 758
    :cond_26
    iget v7, v14, Llg;->e:I

    .line 759
    .line 760
    iget v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 761
    .line 762
    mul-int/2addr v7, v12

    .line 763
    iget-object v12, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 764
    .line 765
    invoke-virtual {v12}, Ljs;->j()I

    .line 766
    .line 767
    .line 768
    move-result v12

    .line 769
    add-int/2addr v7, v12

    .line 770
    :goto_19
    move v12, v7

    .line 771
    iget-object v7, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 772
    .line 773
    invoke-virtual {v7, v10}, Ljs;->b(Landroid/view/View;)I

    .line 774
    .line 775
    .line 776
    move-result v7

    .line 777
    add-int/2addr v7, v12

    .line 778
    :goto_1a
    iget v13, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 779
    .line 780
    const/4 v15, 0x1

    .line 781
    if-ne v13, v15, :cond_27

    .line 782
    .line 783
    invoke-static {v10, v12, v5, v7, v6}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bE(Landroid/view/View;IIII)V

    .line 784
    .line 785
    .line 786
    goto :goto_1b

    .line 787
    :cond_27
    invoke-static {v10, v5, v12, v6, v7}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bE(Landroid/view/View;IIII)V

    .line 788
    .line 789
    .line 790
    :goto_1b
    iget-boolean v5, v11, Lld;->b:Z

    .line 791
    .line 792
    if-eqz v5, :cond_28

    .line 793
    .line 794
    iget v5, v3, Ljd;->e:I

    .line 795
    .line 796
    invoke-direct {v0, v5, v4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bR(II)V

    .line 797
    .line 798
    .line 799
    goto :goto_1c

    .line 800
    :cond_28
    iget v5, v3, Ljd;->e:I

    .line 801
    .line 802
    invoke-direct {v0, v14, v5, v4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bT(Llg;II)V

    .line 803
    .line 804
    .line 805
    :goto_1c
    invoke-direct {v0, v1, v3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aw(Lkj;Ljd;)V

    .line 806
    .line 807
    .line 808
    iget-boolean v5, v3, Ljd;->h:Z

    .line 809
    .line 810
    if-eqz v5, :cond_2a

    .line 811
    .line 812
    invoke-virtual {v10}, Landroid/view/View;->hasFocusable()Z

    .line 813
    .line 814
    .line 815
    move-result v5

    .line 816
    if-eqz v5, :cond_2a

    .line 817
    .line 818
    iget-boolean v5, v11, Lld;->b:Z

    .line 819
    .line 820
    iget-object v6, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->o:Ljava/util/BitSet;

    .line 821
    .line 822
    if-eqz v5, :cond_29

    .line 823
    .line 824
    invoke-virtual {v6}, Ljava/util/BitSet;->clear()V

    .line 825
    .line 826
    .line 827
    goto :goto_1d

    .line 828
    :cond_29
    iget v5, v14, Llg;->e:I

    .line 829
    .line 830
    const/4 v12, 0x0

    .line 831
    invoke-virtual {v6, v5, v12}, Ljava/util/BitSet;->set(IZ)V

    .line 832
    .line 833
    .line 834
    goto :goto_1e

    .line 835
    :cond_2a
    :goto_1d
    const/4 v12, 0x0

    .line 836
    :goto_1e
    move v5, v12

    .line 837
    move v6, v15

    .line 838
    move v10, v6

    .line 839
    goto/16 :goto_2

    .line 840
    .line 841
    :cond_2b
    move v12, v5

    .line 842
    if-nez v10, :cond_2c

    .line 843
    .line 844
    invoke-direct {v0, v1, v3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aw(Lkj;Ljd;)V

    .line 845
    .line 846
    .line 847
    :cond_2c
    iget v1, v3, Ljd;->e:I

    .line 848
    .line 849
    iget-object v3, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 850
    .line 851
    const/4 v8, -0x1

    .line 852
    if-ne v1, v8, :cond_2d

    .line 853
    .line 854
    invoke-virtual {v3}, Ljs;->j()I

    .line 855
    .line 856
    .line 857
    move-result v1

    .line 858
    invoke-direct {v0, v1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ak(I)I

    .line 859
    .line 860
    .line 861
    move-result v1

    .line 862
    iget-object v0, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 863
    .line 864
    invoke-virtual {v0}, Ljs;->j()I

    .line 865
    .line 866
    .line 867
    move-result v0

    .line 868
    sub-int/2addr v0, v1

    .line 869
    goto :goto_1f

    .line 870
    :cond_2d
    invoke-virtual {v3}, Ljs;->f()I

    .line 871
    .line 872
    .line 873
    move-result v1

    .line 874
    invoke-direct {v0, v1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ai(I)I

    .line 875
    .line 876
    .line 877
    move-result v1

    .line 878
    iget-object v0, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 879
    .line 880
    invoke-virtual {v0}, Ljs;->f()I

    .line 881
    .line 882
    .line 883
    move-result v0

    .line 884
    sub-int v0, v1, v0

    .line 885
    .line 886
    :goto_1f
    if-lez v0, :cond_2e

    .line 887
    .line 888
    iget v1, v2, Ljd;->b:I

    .line 889
    .line 890
    invoke-static {v1, v0}, Ljava/lang/Math;->min(II)I

    .line 891
    .line 892
    .line 893
    move-result v5

    .line 894
    goto :goto_20

    .line 895
    :cond_2e
    move v5, v12

    .line 896
    :goto_20
    return v5
.end method

.method private final ai(I)I
    .locals 3

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    invoke-virtual {v0, p1}, Llg;->e(I)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x1

    .line 11
    :goto_0
    iget v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 12
    .line 13
    if-ge v1, v2, :cond_1

    .line 14
    .line 15
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 16
    .line 17
    aget-object v2, v2, v1

    .line 18
    .line 19
    invoke-virtual {v2, p1}, Llg;->e(I)I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-le v2, v0, :cond_0

    .line 24
    .line 25
    move v0, v2

    .line 26
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    return v0
.end method

.method private final ak(I)I
    .locals 3

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    invoke-virtual {v0, p1}, Llg;->g(I)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x1

    .line 11
    :goto_0
    iget v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 12
    .line 13
    if-ge v1, v2, :cond_1

    .line 14
    .line 15
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 16
    .line 17
    aget-object v2, v2, v1

    .line 18
    .line 19
    invoke-virtual {v2, p1}, Llg;->g(I)I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-ge v2, v0, :cond_0

    .line 24
    .line 25
    move v0, v2

    .line 26
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    return v0
.end method

.method private final al(Landroid/view/View;ILkj;Lkr;)Landroid/view/View;
    .locals 9

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bP()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ad(I)I

    .line 5
    .line 6
    .line 7
    move-result p2

    .line 8
    const/high16 v0, -0x80000000

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    if-eq p2, v0, :cond_14

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Lld;

    .line 21
    .line 22
    iget-boolean v3, v2, Lld;->b:Z

    .line 23
    .line 24
    iget-object v2, v2, Lld;->a:Llg;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    move v3, v0

    .line 28
    move-object v2, v1

    .line 29
    :goto_0
    const/4 v4, 0x1

    .line 30
    if-ne p2, v4, :cond_1

    .line 31
    .line 32
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m()I

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    goto :goto_1

    .line 37
    :cond_1
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g()I

    .line 38
    .line 39
    .line 40
    move-result v5

    .line 41
    :goto_1
    invoke-direct {p0, v5, p4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bS(ILkr;)V

    .line 42
    .line 43
    .line 44
    invoke-direct {p0, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bQ(I)V

    .line 45
    .line 46
    .line 47
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 48
    .line 49
    iget v7, v6, Ljd;->d:I

    .line 50
    .line 51
    add-int/2addr v7, v5

    .line 52
    iput v7, v6, Ljd;->c:I

    .line 53
    .line 54
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 55
    .line 56
    invoke-virtual {v7}, Ljs;->k()I

    .line 57
    .line 58
    .line 59
    move-result v7

    .line 60
    int-to-float v7, v7

    .line 61
    const v8, 0x3eaaaaab

    .line 62
    .line 63
    .line 64
    mul-float/2addr v7, v8

    .line 65
    float-to-int v7, v7

    .line 66
    iput v7, v6, Ljd;->b:I

    .line 67
    .line 68
    iput-boolean v4, v6, Ljd;->h:Z

    .line 69
    .line 70
    iput-boolean v0, v6, Ljd;->a:Z

    .line 71
    .line 72
    invoke-direct {p0, p3, v6, p4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ag(Lkj;Ljd;Lkr;)I

    .line 73
    .line 74
    .line 75
    iget-boolean p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 76
    .line 77
    iput-boolean p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p:Z

    .line 78
    .line 79
    if-eqz p1, :cond_2

    .line 80
    .line 81
    if-nez v3, :cond_2

    .line 82
    .line 83
    invoke-virtual {v2, v5, p2}, Llg;->h(II)Landroid/view/View;

    .line 84
    .line 85
    .line 86
    move-result-object p3

    .line 87
    if-eqz p3, :cond_2

    .line 88
    .line 89
    if-ne p3, p1, :cond_e

    .line 90
    .line 91
    :cond_2
    invoke-direct {p0, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bU(I)Z

    .line 92
    .line 93
    .line 94
    move-result p3

    .line 95
    const/4 p4, -0x1

    .line 96
    if-eqz p3, :cond_4

    .line 97
    .line 98
    iget p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 99
    .line 100
    add-int/2addr p3, p4

    .line 101
    :goto_2
    if-ltz p3, :cond_7

    .line 102
    .line 103
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 104
    .line 105
    aget-object v6, v6, p3

    .line 106
    .line 107
    invoke-virtual {v6, v5, p2}, Llg;->h(II)Landroid/view/View;

    .line 108
    .line 109
    .line 110
    move-result-object v6

    .line 111
    if-eqz v6, :cond_3

    .line 112
    .line 113
    if-ne v6, p1, :cond_5

    .line 114
    .line 115
    :cond_3
    add-int/lit8 p3, p3, -0x1

    .line 116
    .line 117
    goto :goto_2

    .line 118
    :cond_4
    move p3, v0

    .line 119
    :goto_3
    iget v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 120
    .line 121
    if-ge p3, v6, :cond_7

    .line 122
    .line 123
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 124
    .line 125
    aget-object v6, v6, p3

    .line 126
    .line 127
    invoke-virtual {v6, v5, p2}, Llg;->h(II)Landroid/view/View;

    .line 128
    .line 129
    .line 130
    move-result-object v6

    .line 131
    if-eqz v6, :cond_6

    .line 132
    .line 133
    if-eq v6, p1, :cond_6

    .line 134
    .line 135
    :cond_5
    move-object v1, v6

    .line 136
    goto :goto_a

    .line 137
    :cond_6
    add-int/lit8 p3, p3, 0x1

    .line 138
    .line 139
    goto :goto_3

    .line 140
    :cond_7
    iget-boolean p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    .line 141
    .line 142
    xor-int/2addr p3, v4

    .line 143
    if-eq p2, p4, :cond_8

    .line 144
    .line 145
    move v5, v0

    .line 146
    goto :goto_4

    .line 147
    :cond_8
    move v5, v4

    .line 148
    :goto_4
    if-eq p3, v5, :cond_9

    .line 149
    .line 150
    move v4, v0

    .line 151
    :cond_9
    if-eqz p1, :cond_b

    .line 152
    .line 153
    if-nez v3, :cond_b

    .line 154
    .line 155
    if-eqz v4, :cond_a

    .line 156
    .line 157
    invoke-virtual {v2}, Llg;->a()I

    .line 158
    .line 159
    .line 160
    move-result p3

    .line 161
    goto :goto_5

    .line 162
    :cond_a
    invoke-virtual {v2}, Llg;->b()I

    .line 163
    .line 164
    .line 165
    move-result p3

    .line 166
    :goto_5
    invoke-virtual {p0, p3}, Lkd;->Z(I)Landroid/view/View;

    .line 167
    .line 168
    .line 169
    move-result-object p3

    .line 170
    if-eqz p3, :cond_b

    .line 171
    .line 172
    if-ne p3, p1, :cond_e

    .line 173
    .line 174
    :cond_b
    invoke-direct {p0, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bU(I)Z

    .line 175
    .line 176
    .line 177
    move-result p2

    .line 178
    if-eqz p2, :cond_10

    .line 179
    .line 180
    iget p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 181
    .line 182
    add-int/2addr p2, p4

    .line 183
    :goto_6
    if-ltz p2, :cond_14

    .line 184
    .line 185
    if-eqz p1, :cond_c

    .line 186
    .line 187
    iget p3, v2, Llg;->e:I

    .line 188
    .line 189
    if-eq p2, p3, :cond_f

    .line 190
    .line 191
    :cond_c
    iget-object p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 192
    .line 193
    if-eqz v4, :cond_d

    .line 194
    .line 195
    aget-object p3, p3, p2

    .line 196
    .line 197
    invoke-virtual {p3}, Llg;->a()I

    .line 198
    .line 199
    .line 200
    move-result p3

    .line 201
    goto :goto_7

    .line 202
    :cond_d
    aget-object p3, p3, p2

    .line 203
    .line 204
    invoke-virtual {p3}, Llg;->b()I

    .line 205
    .line 206
    .line 207
    move-result p3

    .line 208
    :goto_7
    invoke-virtual {p0, p3}, Lkd;->Z(I)Landroid/view/View;

    .line 209
    .line 210
    .line 211
    move-result-object p3

    .line 212
    if-eqz p3, :cond_f

    .line 213
    .line 214
    if-eq p3, p1, :cond_f

    .line 215
    .line 216
    :cond_e
    move-object v1, p3

    .line 217
    goto :goto_a

    .line 218
    :cond_f
    add-int/lit8 p2, p2, -0x1

    .line 219
    .line 220
    goto :goto_6

    .line 221
    :cond_10
    :goto_8
    iget p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 222
    .line 223
    if-ge v0, p2, :cond_14

    .line 224
    .line 225
    if-eqz p1, :cond_11

    .line 226
    .line 227
    iget p2, v2, Llg;->e:I

    .line 228
    .line 229
    if-eq v0, p2, :cond_13

    .line 230
    .line 231
    :cond_11
    iget-object p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 232
    .line 233
    if-eqz v4, :cond_12

    .line 234
    .line 235
    aget-object p2, p2, v0

    .line 236
    .line 237
    invoke-virtual {p2}, Llg;->a()I

    .line 238
    .line 239
    .line 240
    move-result p2

    .line 241
    goto :goto_9

    .line 242
    :cond_12
    aget-object p2, p2, v0

    .line 243
    .line 244
    invoke-virtual {p2}, Llg;->b()I

    .line 245
    .line 246
    .line 247
    move-result p2

    .line 248
    :goto_9
    invoke-virtual {p0, p2}, Lkd;->Z(I)Landroid/view/View;

    .line 249
    .line 250
    .line 251
    move-result-object p2

    .line 252
    if-eqz p2, :cond_13

    .line 253
    .line 254
    if-eq p2, p1, :cond_13

    .line 255
    .line 256
    move-object v1, p2

    .line 257
    goto :goto_a

    .line 258
    :cond_13
    add-int/lit8 v0, v0, 0x1

    .line 259
    .line 260
    goto :goto_8

    .line 261
    :cond_14
    :goto_a
    return-object v1
.end method

.method private final am()V
    .locals 1

    .line 1
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 2
    .line 3
    invoke-static {p0, v0}, Ljs;->p(Lkd;I)Ljs;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 8
    .line 9
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 10
    .line 11
    rsub-int/lit8 v0, v0, 0x1

    .line 12
    .line 13
    invoke-static {p0, v0}, Ljs;->p(Lkd;I)Ljs;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 18
    .line 19
    return-void
.end method

.method private final aq(Lkj;Lkr;Z)V
    .locals 2

    .line 1
    const/high16 v0, -0x80000000

    .line 2
    .line 3
    invoke-direct {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ai(I)I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eq v1, v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljs;->f()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    sub-int/2addr v0, v1

    .line 16
    if-lez v0, :cond_0

    .line 17
    .line 18
    neg-int v1, v0

    .line 19
    invoke-virtual {p0, v1, p1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p(ILkj;Lkr;)I

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    neg-int p1, p1

    .line 24
    if-eqz p3, :cond_0

    .line 25
    .line 26
    sub-int/2addr v0, p1

    .line 27
    if-lez v0, :cond_0

    .line 28
    .line 29
    iget-object p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 30
    .line 31
    invoke-virtual {p0, v0}, Ljs;->n(I)V

    .line 32
    .line 33
    .line 34
    :cond_0
    return-void
.end method

.method private final as(Lkj;Lkr;Z)V
    .locals 2

    .line 1
    const v0, 0x7fffffff

    .line 2
    .line 3
    .line 4
    invoke-direct {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ak(I)I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-eq v1, v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljs;->j()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    sub-int/2addr v1, v0

    .line 17
    if-lez v1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0, v1, p1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p(ILkj;Lkr;)I

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    sub-int/2addr v1, p1

    .line 24
    if-eqz p3, :cond_0

    .line 25
    .line 26
    if-lez v1, :cond_0

    .line 27
    .line 28
    iget-object p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 29
    .line 30
    neg-int p1, v1

    .line 31
    invoke-virtual {p0, p1}, Ljs;->n(I)V

    .line 32
    .line 33
    .line 34
    :cond_0
    return-void
.end method

.method private final aw(Lkj;Ljd;)V
    .locals 4

    .line 1
    iget-boolean v0, p2, Ljd;->a:Z

    .line 2
    .line 3
    if-eqz v0, :cond_9

    .line 4
    .line 5
    iget-boolean v0, p2, Ljd;->i:Z

    .line 6
    .line 7
    if-nez v0, :cond_9

    .line 8
    .line 9
    iget v0, p2, Ljd;->b:I

    .line 10
    .line 11
    const/4 v1, -0x1

    .line 12
    if-nez v0, :cond_1

    .line 13
    .line 14
    iget v0, p2, Ljd;->e:I

    .line 15
    .line 16
    if-ne v0, v1, :cond_0

    .line 17
    .line 18
    iget p2, p2, Ljd;->g:I

    .line 19
    .line 20
    invoke-direct {p0, p1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ax(Lkj;I)V

    .line 21
    .line 22
    .line 23
    goto :goto_4

    .line 24
    :cond_0
    iget p2, p2, Ljd;->f:I

    .line 25
    .line 26
    invoke-direct {p0, p1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bO(Lkj;I)V

    .line 27
    .line 28
    .line 29
    goto :goto_4

    .line 30
    :cond_1
    iget v0, p2, Ljd;->e:I

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    const/4 v3, 0x1

    .line 34
    if-ne v0, v1, :cond_5

    .line 35
    .line 36
    iget v0, p2, Ljd;->f:I

    .line 37
    .line 38
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 39
    .line 40
    aget-object v1, v1, v2

    .line 41
    .line 42
    invoke-virtual {v1, v0}, Llg;->g(I)I

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    :goto_0
    iget v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 47
    .line 48
    if-ge v3, v2, :cond_3

    .line 49
    .line 50
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 51
    .line 52
    aget-object v2, v2, v3

    .line 53
    .line 54
    invoke-virtual {v2, v0}, Llg;->g(I)I

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    if-le v2, v1, :cond_2

    .line 59
    .line 60
    move v1, v2

    .line 61
    :cond_2
    add-int/lit8 v3, v3, 0x1

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_3
    sub-int/2addr v0, v1

    .line 65
    if-gez v0, :cond_4

    .line 66
    .line 67
    iget p2, p2, Ljd;->g:I

    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_4
    iget v1, p2, Ljd;->g:I

    .line 71
    .line 72
    iget p2, p2, Ljd;->b:I

    .line 73
    .line 74
    invoke-static {v0, p2}, Ljava/lang/Math;->min(II)I

    .line 75
    .line 76
    .line 77
    move-result p2

    .line 78
    sub-int p2, v1, p2

    .line 79
    .line 80
    :goto_1
    invoke-direct {p0, p1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ax(Lkj;I)V

    .line 81
    .line 82
    .line 83
    goto :goto_4

    .line 84
    :cond_5
    iget v0, p2, Ljd;->g:I

    .line 85
    .line 86
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 87
    .line 88
    aget-object v1, v1, v2

    .line 89
    .line 90
    invoke-virtual {v1, v0}, Llg;->e(I)I

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    :goto_2
    iget v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 95
    .line 96
    if-ge v3, v2, :cond_7

    .line 97
    .line 98
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 99
    .line 100
    aget-object v2, v2, v3

    .line 101
    .line 102
    invoke-virtual {v2, v0}, Llg;->e(I)I

    .line 103
    .line 104
    .line 105
    move-result v2

    .line 106
    if-ge v2, v1, :cond_6

    .line 107
    .line 108
    move v1, v2

    .line 109
    :cond_6
    add-int/lit8 v3, v3, 0x1

    .line 110
    .line 111
    goto :goto_2

    .line 112
    :cond_7
    iget v0, p2, Ljd;->g:I

    .line 113
    .line 114
    sub-int/2addr v1, v0

    .line 115
    if-gez v1, :cond_8

    .line 116
    .line 117
    iget p2, p2, Ljd;->f:I

    .line 118
    .line 119
    goto :goto_3

    .line 120
    :cond_8
    iget v0, p2, Ljd;->f:I

    .line 121
    .line 122
    iget p2, p2, Ljd;->b:I

    .line 123
    .line 124
    invoke-static {v1, p2}, Ljava/lang/Math;->min(II)I

    .line 125
    .line 126
    .line 127
    move-result p2

    .line 128
    add-int/2addr p2, v0

    .line 129
    :goto_3
    invoke-direct {p0, p1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bO(Lkj;I)V

    .line 130
    .line 131
    .line 132
    :cond_9
    :goto_4
    return-void
.end method

.method private final ax(Lkj;I)V
    .locals 6

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    :goto_0
    if-ltz v0, :cond_3

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lkd;->aP(I)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 14
    .line 15
    invoke-virtual {v2, v1}, Ljs;->d(Landroid/view/View;)I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-lt v2, p2, :cond_3

    .line 20
    .line 21
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 22
    .line 23
    invoke-virtual {v2, v1}, Ljs;->m(Landroid/view/View;)I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-lt v2, p2, :cond_3

    .line 28
    .line 29
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Lld;

    .line 34
    .line 35
    iget-boolean v3, v2, Lld;->b:Z

    .line 36
    .line 37
    const/4 v4, 0x1

    .line 38
    if-eqz v3, :cond_1

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    move v3, v2

    .line 42
    :goto_1
    iget v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 43
    .line 44
    if-ge v3, v5, :cond_0

    .line 45
    .line 46
    iget-object v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 47
    .line 48
    aget-object v5, v5, v3

    .line 49
    .line 50
    iget-object v5, v5, Llg;->a:Ljava/util/ArrayList;

    .line 51
    .line 52
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 53
    .line 54
    .line 55
    move-result v5

    .line 56
    if-eq v5, v4, :cond_3

    .line 57
    .line 58
    add-int/lit8 v3, v3, 0x1

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_0
    :goto_2
    iget v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 62
    .line 63
    if-ge v2, v3, :cond_2

    .line 64
    .line 65
    iget-object v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 66
    .line 67
    aget-object v3, v3, v2

    .line 68
    .line 69
    invoke-virtual {v3}, Llg;->o()V

    .line 70
    .line 71
    .line 72
    add-int/lit8 v2, v2, 0x1

    .line 73
    .line 74
    goto :goto_2

    .line 75
    :cond_1
    iget-object v3, v2, Lld;->a:Llg;

    .line 76
    .line 77
    iget-object v3, v3, Llg;->a:Ljava/util/ArrayList;

    .line 78
    .line 79
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 80
    .line 81
    .line 82
    move-result v3

    .line 83
    if-eq v3, v4, :cond_3

    .line 84
    .line 85
    iget-object v2, v2, Lld;->a:Llg;

    .line 86
    .line 87
    invoke-virtual {v2}, Llg;->o()V

    .line 88
    .line 89
    .line 90
    :cond_2
    invoke-virtual {p0, v1, p1}, Lkd;->bh(Landroid/view/View;Lkj;)V

    .line 91
    .line 92
    .line 93
    add-int/lit8 v0, v0, -0x1

    .line 94
    .line 95
    goto :goto_0

    .line 96
    :cond_3
    return-void
.end method

.method private final bO(Lkj;I)V
    .locals 5

    .line 1
    :goto_0
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-lez v0, :cond_3

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, v0}, Lkd;->aP(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 13
    .line 14
    invoke-virtual {v2, v1}, Ljs;->a(Landroid/view/View;)I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-gt v2, p2, :cond_3

    .line 19
    .line 20
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 21
    .line 22
    invoke-virtual {v2, v1}, Ljs;->l(Landroid/view/View;)I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-gt v2, p2, :cond_3

    .line 27
    .line 28
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    check-cast v2, Lld;

    .line 33
    .line 34
    iget-boolean v3, v2, Lld;->b:Z

    .line 35
    .line 36
    const/4 v4, 0x1

    .line 37
    if-eqz v3, :cond_1

    .line 38
    .line 39
    move v2, v0

    .line 40
    :goto_1
    iget v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 41
    .line 42
    if-ge v2, v3, :cond_0

    .line 43
    .line 44
    iget-object v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 45
    .line 46
    aget-object v3, v3, v2

    .line 47
    .line 48
    iget-object v3, v3, Llg;->a:Ljava/util/ArrayList;

    .line 49
    .line 50
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    if-eq v3, v4, :cond_3

    .line 55
    .line 56
    add-int/lit8 v2, v2, 0x1

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_0
    :goto_2
    iget v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 60
    .line 61
    if-ge v0, v2, :cond_2

    .line 62
    .line 63
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 64
    .line 65
    aget-object v2, v2, v0

    .line 66
    .line 67
    invoke-virtual {v2}, Llg;->p()V

    .line 68
    .line 69
    .line 70
    add-int/lit8 v0, v0, 0x1

    .line 71
    .line 72
    goto :goto_2

    .line 73
    :cond_1
    iget-object v0, v2, Lld;->a:Llg;

    .line 74
    .line 75
    iget-object v0, v0, Llg;->a:Ljava/util/ArrayList;

    .line 76
    .line 77
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eq v0, v4, :cond_3

    .line 82
    .line 83
    iget-object v0, v2, Lld;->a:Llg;

    .line 84
    .line 85
    invoke-virtual {v0}, Llg;->p()V

    .line 86
    .line 87
    .line 88
    :cond_2
    invoke-virtual {p0, v1, p1}, Lkd;->bh(Landroid/view/View;Lkj;)V

    .line 89
    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_3
    return-void
.end method

.method private final bP()V
    .locals 2

    .line 1
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->R()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-boolean v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    .line 13
    .line 14
    xor-int/2addr v0, v1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-boolean v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    .line 17
    .line 18
    :goto_0
    iput-boolean v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 19
    .line 20
    return-void
.end method

.method private final bQ(I)V
    .locals 3

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 2
    .line 3
    iput p1, v0, Ljd;->e:I

    .line 4
    .line 5
    iget-boolean p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    const/4 v2, -0x1

    .line 9
    if-eq p1, v2, :cond_0

    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move p1, v1

    .line 14
    :goto_0
    if-eq p0, p1, :cond_1

    .line 15
    .line 16
    move v1, v2

    .line 17
    :cond_1
    iput v1, v0, Ljd;->d:I

    .line 18
    .line 19
    return-void
.end method

.method private final bR(II)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 3
    .line 4
    if-ge v0, v1, :cond_1

    .line 5
    .line 6
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 7
    .line 8
    aget-object v1, v1, v0

    .line 9
    .line 10
    iget-object v1, v1, Llg;->a:Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-virtual {v1}, Ljava/util/ArrayList;->isEmpty()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 19
    .line 20
    aget-object v1, v1, v0

    .line 21
    .line 22
    invoke-direct {p0, v1, p1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bT(Llg;II)V

    .line 23
    .line 24
    .line 25
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    return-void
.end method

.method private final bS(ILkr;)V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    iput v1, v0, Ljd;->b:I

    .line 5
    .line 6
    iput p1, v0, Ljd;->c:I

    .line 7
    .line 8
    invoke-virtual {p0}, Lkd;->bs()Z

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    const/4 v3, 0x1

    .line 13
    if-eqz v2, :cond_2

    .line 14
    .line 15
    iget p2, p2, Lkr;->a:I

    .line 16
    .line 17
    const/4 v2, -0x1

    .line 18
    if-eq p2, v2, :cond_2

    .line 19
    .line 20
    iget-boolean v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 21
    .line 22
    if-lt p2, p1, :cond_0

    .line 23
    .line 24
    move p1, v1

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    move p1, v3

    .line 27
    :goto_0
    iget-object p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 28
    .line 29
    if-ne v2, p1, :cond_1

    .line 30
    .line 31
    invoke-virtual {p2}, Ljs;->k()I

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    move p2, v1

    .line 36
    goto :goto_1

    .line 37
    :cond_1
    invoke-virtual {p2}, Ljs;->k()I

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    move p2, p1

    .line 42
    move p1, v1

    .line 43
    goto :goto_1

    .line 44
    :cond_2
    move p1, v1

    .line 45
    move p2, p1

    .line 46
    :goto_1
    iget-object v2, p0, Lkd;->u:Landroid/support/v7/widget/RecyclerView;

    .line 47
    .line 48
    if-eqz v2, :cond_3

    .line 49
    .line 50
    iget-boolean v2, v2, Landroid/support/v7/widget/RecyclerView;->h:Z

    .line 51
    .line 52
    if-eqz v2, :cond_3

    .line 53
    .line 54
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 55
    .line 56
    invoke-virtual {v2}, Ljs;->j()I

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    sub-int/2addr v2, p2

    .line 61
    iput v2, v0, Ljd;->f:I

    .line 62
    .line 63
    iget-object p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 64
    .line 65
    invoke-virtual {p2}, Ljs;->f()I

    .line 66
    .line 67
    .line 68
    move-result p2

    .line 69
    add-int/2addr p2, p1

    .line 70
    iput p2, v0, Ljd;->g:I

    .line 71
    .line 72
    goto :goto_2

    .line 73
    :cond_3
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 74
    .line 75
    invoke-virtual {v2}, Ljs;->e()I

    .line 76
    .line 77
    .line 78
    move-result v2

    .line 79
    add-int/2addr v2, p1

    .line 80
    iput v2, v0, Ljd;->g:I

    .line 81
    .line 82
    neg-int p1, p2

    .line 83
    iput p1, v0, Ljd;->f:I

    .line 84
    .line 85
    :goto_2
    iput-boolean v1, v0, Ljd;->h:Z

    .line 86
    .line 87
    iput-boolean v3, v0, Ljd;->a:Z

    .line 88
    .line 89
    iget-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 90
    .line 91
    invoke-virtual {p1}, Ljs;->h()I

    .line 92
    .line 93
    .line 94
    move-result p1

    .line 95
    if-nez p1, :cond_4

    .line 96
    .line 97
    iget-object p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 98
    .line 99
    invoke-virtual {p0}, Ljs;->e()I

    .line 100
    .line 101
    .line 102
    move-result p0

    .line 103
    if-nez p0, :cond_4

    .line 104
    .line 105
    move v1, v3

    .line 106
    :cond_4
    iput-boolean v1, v0, Ljd;->i:Z

    .line 107
    .line 108
    return-void
.end method

.method private final bT(Llg;II)V
    .locals 3

    .line 1
    iget v0, p1, Llg;->d:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-ne p2, v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Llg;->f()I

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    add-int/2addr p2, v0

    .line 12
    if-gt p2, p3, :cond_1

    .line 13
    .line 14
    iget-object p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->o:Ljava/util/BitSet;

    .line 15
    .line 16
    iget p1, p1, Llg;->e:I

    .line 17
    .line 18
    invoke-virtual {p0, p1, v2}, Ljava/util/BitSet;->set(IZ)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-virtual {p1}, Llg;->d()I

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    sub-int/2addr p2, v0

    .line 27
    if-lt p2, p3, :cond_1

    .line 28
    .line 29
    iget-object p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->o:Ljava/util/BitSet;

    .line 30
    .line 31
    iget p1, p1, Llg;->e:I

    .line 32
    .line 33
    invoke-virtual {p0, p1, v2}, Ljava/util/BitSet;->set(IZ)V

    .line 34
    .line 35
    .line 36
    :cond_1
    :goto_0
    return-void
.end method

.method private final bU(I)Z
    .locals 4

    .line 1
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eq p1, v1, :cond_0

    .line 7
    .line 8
    move p1, v2

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    move p1, v3

    .line 11
    :goto_0
    iget-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 12
    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    if-eq p1, v1, :cond_3

    .line 16
    .line 17
    goto :goto_2

    .line 18
    :cond_1
    if-eq p1, v1, :cond_2

    .line 19
    .line 20
    move p1, v2

    .line 21
    goto :goto_1

    .line 22
    :cond_2
    move p1, v3

    .line 23
    :goto_1
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->R()Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-ne p1, p0, :cond_3

    .line 28
    .line 29
    :goto_2
    move v2, v3

    .line 30
    :cond_3
    return v2
.end method

.method private final bV(Landroid/view/View;II)V
    .locals 5

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->s:Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-virtual {p0, p1, v0}, Lkd;->aS(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    check-cast v1, Lld;

    .line 11
    .line 12
    iget v2, v1, Lld;->leftMargin:I

    .line 13
    .line 14
    iget v3, v0, Landroid/graphics/Rect;->left:I

    .line 15
    .line 16
    add-int/2addr v2, v3

    .line 17
    iget v3, v1, Lld;->rightMargin:I

    .line 18
    .line 19
    iget v4, v0, Landroid/graphics/Rect;->right:I

    .line 20
    .line 21
    add-int/2addr v3, v4

    .line 22
    invoke-static {p2, v2, v3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bW(III)I

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    iget v2, v1, Lld;->topMargin:I

    .line 27
    .line 28
    iget v3, v0, Landroid/graphics/Rect;->top:I

    .line 29
    .line 30
    add-int/2addr v2, v3

    .line 31
    iget v3, v1, Lld;->bottomMargin:I

    .line 32
    .line 33
    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    .line 34
    .line 35
    add-int/2addr v3, v0

    .line 36
    invoke-static {p3, v2, v3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bW(III)I

    .line 37
    .line 38
    .line 39
    move-result p3

    .line 40
    invoke-virtual {p0, p1, p2, p3, v1}, Lkd;->bu(Landroid/view/View;IILke;)Z

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    if-eqz p0, :cond_0

    .line 45
    .line 46
    invoke-virtual {p1, p2, p3}, Landroid/view/View;->measure(II)V

    .line 47
    .line 48
    .line 49
    :cond_0
    return-void
.end method

.method private static final bW(III)I
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p1, :cond_0

    .line 3
    .line 4
    if-eqz p2, :cond_2

    .line 5
    .line 6
    move p1, v0

    .line 7
    :cond_0
    invoke-static {p0}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/high16 v2, -0x80000000

    .line 12
    .line 13
    if-eq v1, v2, :cond_1

    .line 14
    .line 15
    const/high16 v2, 0x40000000    # 2.0f

    .line 16
    .line 17
    if-ne v1, v2, :cond_2

    .line 18
    .line 19
    move v1, v2

    .line 20
    :cond_1
    invoke-static {p0}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    sub-int/2addr p0, p1

    .line 25
    sub-int/2addr p0, p2

    .line 26
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    invoke-static {p0, v1}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    :cond_2
    return p0
.end method


# virtual methods
.method final A(Z)Landroid/view/View;
    .locals 8

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljs;->j()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 8
    .line 9
    invoke-virtual {v1}, Ljs;->f()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    invoke-virtual {p0}, Lkd;->aA()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/4 v3, 0x0

    .line 18
    const/4 v4, 0x0

    .line 19
    :goto_0
    if-ge v3, v2, :cond_2

    .line 20
    .line 21
    invoke-virtual {p0, v3}, Lkd;->aP(I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 26
    .line 27
    invoke-virtual {v6, v5}, Ljs;->d(Landroid/view/View;)I

    .line 28
    .line 29
    .line 30
    move-result v6

    .line 31
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 32
    .line 33
    invoke-virtual {v7, v5}, Ljs;->a(Landroid/view/View;)I

    .line 34
    .line 35
    .line 36
    move-result v7

    .line 37
    if-le v7, v0, :cond_1

    .line 38
    .line 39
    if-ge v6, v1, :cond_1

    .line 40
    .line 41
    if-ge v6, v0, :cond_0

    .line 42
    .line 43
    if-eqz p1, :cond_0

    .line 44
    .line 45
    if-nez v4, :cond_1

    .line 46
    .line 47
    move-object v4, v5

    .line 48
    goto :goto_1

    .line 49
    :cond_0
    move-object v4, v5

    .line 50
    goto :goto_2

    .line 51
    :cond_1
    :goto_1
    add-int/lit8 v3, v3, 0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_2
    :goto_2
    return-object v4
.end method

.method final B()Landroid/view/View;
    .locals 12

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v1, v0, -0x1

    .line 6
    .line 7
    new-instance v2, Ljava/util/BitSet;

    .line 8
    .line 9
    iget v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 10
    .line 11
    invoke-direct {v2, v3}, Ljava/util/BitSet;-><init>(I)V

    .line 12
    .line 13
    .line 14
    iget v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    const/4 v5, 0x1

    .line 18
    invoke-virtual {v2, v4, v3, v5}, Ljava/util/BitSet;->set(IIZ)V

    .line 19
    .line 20
    .line 21
    iget v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 22
    .line 23
    const/4 v6, -0x1

    .line 24
    if-ne v3, v5, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->R()Z

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-eqz v3, :cond_0

    .line 31
    .line 32
    move v3, v5

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    move v3, v6

    .line 35
    :goto_0
    iget-boolean v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 36
    .line 37
    if-eqz v7, :cond_1

    .line 38
    .line 39
    move v0, v6

    .line 40
    goto :goto_1

    .line 41
    :cond_1
    move v1, v4

    .line 42
    :goto_1
    if-lt v1, v0, :cond_2

    .line 43
    .line 44
    move v5, v6

    .line 45
    :cond_2
    :goto_2
    if-eq v1, v0, :cond_8

    .line 46
    .line 47
    invoke-virtual {p0, v1}, Lkd;->aP(I)Landroid/view/View;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    invoke-virtual {v7}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 52
    .line 53
    .line 54
    move-result-object v8

    .line 55
    check-cast v8, Lld;

    .line 56
    .line 57
    iget-object v9, v8, Lld;->a:Llg;

    .line 58
    .line 59
    iget v9, v9, Llg;->e:I

    .line 60
    .line 61
    invoke-virtual {v2, v9}, Ljava/util/BitSet;->get(I)Z

    .line 62
    .line 63
    .line 64
    move-result v9

    .line 65
    if-eqz v9, :cond_5

    .line 66
    .line 67
    iget-object v9, v8, Lld;->a:Llg;

    .line 68
    .line 69
    iget-boolean v10, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 70
    .line 71
    if-eqz v10, :cond_3

    .line 72
    .line 73
    invoke-virtual {v9}, Llg;->d()I

    .line 74
    .line 75
    .line 76
    move-result v10

    .line 77
    iget-object v11, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 78
    .line 79
    invoke-virtual {v11}, Ljs;->f()I

    .line 80
    .line 81
    .line 82
    move-result v11

    .line 83
    if-ge v10, v11, :cond_4

    .line 84
    .line 85
    iget-object v9, v9, Llg;->a:Ljava/util/ArrayList;

    .line 86
    .line 87
    invoke-virtual {v9}, Ljava/util/ArrayList;->size()I

    .line 88
    .line 89
    .line 90
    move-result v10

    .line 91
    add-int/2addr v10, v6

    .line 92
    invoke-virtual {v9, v10}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v9

    .line 96
    check-cast v9, Landroid/view/View;

    .line 97
    .line 98
    invoke-static {v9}, Llg;->s(Landroid/view/View;)Lld;

    .line 99
    .line 100
    .line 101
    move-result-object v9

    .line 102
    iget-boolean v9, v9, Lld;->b:Z

    .line 103
    .line 104
    if-nez v9, :cond_4

    .line 105
    .line 106
    goto :goto_4

    .line 107
    :cond_3
    invoke-virtual {v9}, Llg;->f()I

    .line 108
    .line 109
    .line 110
    move-result v10

    .line 111
    iget-object v11, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 112
    .line 113
    invoke-virtual {v11}, Ljs;->j()I

    .line 114
    .line 115
    .line 116
    move-result v11

    .line 117
    if-le v10, v11, :cond_4

    .line 118
    .line 119
    iget-object v9, v9, Llg;->a:Ljava/util/ArrayList;

    .line 120
    .line 121
    invoke-virtual {v9, v4}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v9

    .line 125
    check-cast v9, Landroid/view/View;

    .line 126
    .line 127
    invoke-static {v9}, Llg;->s(Landroid/view/View;)Lld;

    .line 128
    .line 129
    .line 130
    move-result-object v9

    .line 131
    iget-boolean v9, v9, Lld;->b:Z

    .line 132
    .line 133
    if-eqz v9, :cond_9

    .line 134
    .line 135
    :cond_4
    iget-object v9, v8, Lld;->a:Llg;

    .line 136
    .line 137
    iget v9, v9, Llg;->e:I

    .line 138
    .line 139
    invoke-virtual {v2, v9}, Ljava/util/BitSet;->clear(I)V

    .line 140
    .line 141
    .line 142
    :cond_5
    add-int/2addr v1, v5

    .line 143
    iget-boolean v9, v8, Lld;->b:Z

    .line 144
    .line 145
    if-nez v9, :cond_7

    .line 146
    .line 147
    if-eq v1, v0, :cond_7

    .line 148
    .line 149
    invoke-virtual {p0, v1}, Lkd;->aP(I)Landroid/view/View;

    .line 150
    .line 151
    .line 152
    move-result-object v9

    .line 153
    iget-boolean v10, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 154
    .line 155
    iget-object v11, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 156
    .line 157
    if-eqz v10, :cond_6

    .line 158
    .line 159
    invoke-virtual {v11, v7}, Ljs;->a(Landroid/view/View;)I

    .line 160
    .line 161
    .line 162
    move-result v10

    .line 163
    iget-object v11, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 164
    .line 165
    invoke-virtual {v11, v9}, Ljs;->a(Landroid/view/View;)I

    .line 166
    .line 167
    .line 168
    move-result v11

    .line 169
    if-lt v10, v11, :cond_9

    .line 170
    .line 171
    if-ne v10, v11, :cond_7

    .line 172
    .line 173
    goto :goto_3

    .line 174
    :cond_6
    invoke-virtual {v11, v7}, Ljs;->d(Landroid/view/View;)I

    .line 175
    .line 176
    .line 177
    move-result v10

    .line 178
    iget-object v11, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 179
    .line 180
    invoke-virtual {v11, v9}, Ljs;->d(Landroid/view/View;)I

    .line 181
    .line 182
    .line 183
    move-result v11

    .line 184
    if-gt v10, v11, :cond_9

    .line 185
    .line 186
    if-ne v10, v11, :cond_7

    .line 187
    .line 188
    :goto_3
    invoke-virtual {v9}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 189
    .line 190
    .line 191
    move-result-object v9

    .line 192
    check-cast v9, Lld;

    .line 193
    .line 194
    iget-object v8, v8, Lld;->a:Llg;

    .line 195
    .line 196
    iget v8, v8, Llg;->e:I

    .line 197
    .line 198
    iget-object v9, v9, Lld;->a:Llg;

    .line 199
    .line 200
    iget v9, v9, Llg;->e:I

    .line 201
    .line 202
    sub-int/2addr v8, v9

    .line 203
    ushr-int/lit8 v8, v8, 0x1f

    .line 204
    .line 205
    ushr-int/lit8 v9, v3, 0x1f

    .line 206
    .line 207
    if-ne v8, v9, :cond_9

    .line 208
    .line 209
    :cond_7
    goto/16 :goto_2

    .line 210
    .line 211
    :cond_8
    const/4 v7, 0x0

    .line 212
    :cond_9
    :goto_4
    return-object v7
.end method

.method public final C(Lke;)Z
    .locals 0

    .line 1
    instance-of p0, p1, Lld;

    .line 2
    .line 3
    return p0
.end method

.method public E()Z
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final F(III)V
    .locals 6

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    :goto_0
    const/16 v1, 0x8

    .line 15
    .line 16
    if-ne p3, v1, :cond_2

    .line 17
    .line 18
    if-ge p1, p2, :cond_1

    .line 19
    .line 20
    add-int/lit8 v2, p2, 0x1

    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_1
    add-int/lit8 v2, p1, 0x1

    .line 24
    .line 25
    move v3, p2

    .line 26
    goto :goto_2

    .line 27
    :cond_2
    add-int v2, p1, p2

    .line 28
    .line 29
    :goto_1
    move v3, p1

    .line 30
    :goto_2
    iget-object v4, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 31
    .line 32
    invoke-virtual {v4, v3}, Lnu;->i(I)V

    .line 33
    .line 34
    .line 35
    const/4 v4, 0x1

    .line 36
    if-eq p3, v4, :cond_4

    .line 37
    .line 38
    const/4 v5, 0x2

    .line 39
    if-eq p3, v5, :cond_3

    .line 40
    .line 41
    if-ne p3, v1, :cond_5

    .line 42
    .line 43
    iget-object p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 44
    .line 45
    invoke-virtual {p3, p1, v4}, Lnu;->f(II)V

    .line 46
    .line 47
    .line 48
    iget-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 49
    .line 50
    invoke-virtual {p1, p2, v4}, Lnu;->e(II)V

    .line 51
    .line 52
    .line 53
    goto :goto_3

    .line 54
    :cond_3
    iget-object p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 55
    .line 56
    invoke-virtual {p3, p1, p2}, Lnu;->f(II)V

    .line 57
    .line 58
    .line 59
    goto :goto_3

    .line 60
    :cond_4
    iget-object p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 61
    .line 62
    invoke-virtual {p3, p1, p2}, Lnu;->e(II)V

    .line 63
    .line 64
    .line 65
    :cond_5
    :goto_3
    if-le v2, v0, :cond_7

    .line 66
    .line 67
    iget-boolean p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 68
    .line 69
    if-eqz p1, :cond_6

    .line 70
    .line 71
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g()I

    .line 72
    .line 73
    .line 74
    move-result p1

    .line 75
    goto :goto_4

    .line 76
    :cond_6
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m()I

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    :goto_4
    if-gt v3, p1, :cond_7

    .line 81
    .line 82
    invoke-virtual {p0}, Lkd;->bk()V

    .line 83
    .line 84
    .line 85
    :cond_7
    return-void
.end method

.method public G(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    const/16 p1, 0x8

    .line 2
    .line 3
    invoke-virtual {p0, p2, p3, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public H()V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 2
    .line 3
    invoke-virtual {v0}, Lnu;->c()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lkd;->bk()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final I(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->Y(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final J(Lkj;Lkr;Z)V
    .locals 11

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->I:Llc;

    .line 2
    .line 3
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 4
    .line 5
    const/4 v2, -0x1

    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 9
    .line 10
    if-eq v1, v2, :cond_1

    .line 11
    .line 12
    :cond_0
    invoke-virtual {p2}, Lkr;->a()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-nez v1, :cond_1

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lkd;->bf(Lkj;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0}, Llc;->a()V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :cond_1
    iget-boolean v1, v0, Llc;->e:Z

    .line 26
    .line 27
    const/4 v3, 0x1

    .line 28
    const/4 v4, 0x0

    .line 29
    if-eqz v1, :cond_2

    .line 30
    .line 31
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 32
    .line 33
    if-ne v1, v2, :cond_2

    .line 34
    .line 35
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 36
    .line 37
    if-nez v1, :cond_2

    .line 38
    .line 39
    move v1, v4

    .line 40
    goto :goto_0

    .line 41
    :cond_2
    move v1, v3

    .line 42
    :goto_0
    const/high16 v5, -0x80000000

    .line 43
    .line 44
    if-eqz v1, :cond_1e

    .line 45
    .line 46
    invoke-virtual {v0}, Llc;->a()V

    .line 47
    .line 48
    .line 49
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 50
    .line 51
    if-eqz v6, :cond_8

    .line 52
    .line 53
    iget v7, v6, Llf;->c:I

    .line 54
    .line 55
    if-lez v7, :cond_6

    .line 56
    .line 57
    iget v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 58
    .line 59
    if-ne v7, v8, :cond_5

    .line 60
    .line 61
    move v6, v4

    .line 62
    :goto_1
    iget v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 63
    .line 64
    if-ge v6, v7, :cond_6

    .line 65
    .line 66
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 67
    .line 68
    aget-object v7, v7, v6

    .line 69
    .line 70
    invoke-virtual {v7}, Llg;->l()V

    .line 71
    .line 72
    .line 73
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 74
    .line 75
    iget-object v8, v7, Llf;->d:[I

    .line 76
    .line 77
    aget v8, v8, v6

    .line 78
    .line 79
    if-eq v8, v5, :cond_4

    .line 80
    .line 81
    iget-boolean v7, v7, Llf;->i:Z

    .line 82
    .line 83
    iget-object v9, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 84
    .line 85
    if-eqz v7, :cond_3

    .line 86
    .line 87
    invoke-virtual {v9}, Ljs;->f()I

    .line 88
    .line 89
    .line 90
    move-result v7

    .line 91
    goto :goto_2

    .line 92
    :cond_3
    invoke-virtual {v9}, Ljs;->j()I

    .line 93
    .line 94
    .line 95
    move-result v7

    .line 96
    :goto_2
    add-int/2addr v8, v7

    .line 97
    :cond_4
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 98
    .line 99
    aget-object v7, v7, v6

    .line 100
    .line 101
    invoke-virtual {v7, v8}, Llg;->r(I)V

    .line 102
    .line 103
    .line 104
    add-int/lit8 v6, v6, 0x1

    .line 105
    .line 106
    goto :goto_1

    .line 107
    :cond_5
    invoke-virtual {v6}, Llf;->b()V

    .line 108
    .line 109
    .line 110
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 111
    .line 112
    iget v7, v6, Llf;->b:I

    .line 113
    .line 114
    iput v7, v6, Llf;->a:I

    .line 115
    .line 116
    :cond_6
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 117
    .line 118
    iget-boolean v7, v6, Llf;->j:Z

    .line 119
    .line 120
    iput-boolean v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->q:Z

    .line 121
    .line 122
    iget-boolean v6, v6, Llf;->h:Z

    .line 123
    .line 124
    invoke-virtual {p0, v6}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->N(Z)V

    .line 125
    .line 126
    .line 127
    invoke-direct {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bP()V

    .line 128
    .line 129
    .line 130
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 131
    .line 132
    iget v7, v6, Llf;->a:I

    .line 133
    .line 134
    if-eq v7, v2, :cond_7

    .line 135
    .line 136
    iput v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 137
    .line 138
    iget-boolean v7, v6, Llf;->i:Z

    .line 139
    .line 140
    iput-boolean v7, v0, Llc;->c:Z

    .line 141
    .line 142
    goto :goto_3

    .line 143
    :cond_7
    iget-boolean v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 144
    .line 145
    iput-boolean v7, v0, Llc;->c:Z

    .line 146
    .line 147
    :goto_3
    iget v7, v6, Llf;->e:I

    .line 148
    .line 149
    if-le v7, v3, :cond_9

    .line 150
    .line 151
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 152
    .line 153
    iget-object v8, v6, Llf;->f:[I

    .line 154
    .line 155
    iput-object v8, v7, Lnu;->a:Ljava/lang/Object;

    .line 156
    .line 157
    iget-object v6, v6, Llf;->g:Ljava/util/List;

    .line 158
    .line 159
    iput-object v6, v7, Lnu;->b:Ljava/lang/Object;

    .line 160
    .line 161
    goto :goto_4

    .line 162
    :cond_8
    invoke-direct {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bP()V

    .line 163
    .line 164
    .line 165
    iget-boolean v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 166
    .line 167
    iput-boolean v6, v0, Llc;->c:Z

    .line 168
    .line 169
    :cond_9
    :goto_4
    iget-boolean v6, p2, Lkr;->g:Z

    .line 170
    .line 171
    if-nez v6, :cond_18

    .line 172
    .line 173
    iget v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 174
    .line 175
    if-eq v6, v2, :cond_18

    .line 176
    .line 177
    if-ltz v6, :cond_17

    .line 178
    .line 179
    invoke-virtual {p2}, Lkr;->a()I

    .line 180
    .line 181
    .line 182
    move-result v7

    .line 183
    if-ge v6, v7, :cond_17

    .line 184
    .line 185
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 186
    .line 187
    if-eqz v6, :cond_a

    .line 188
    .line 189
    iget v7, v6, Llf;->a:I

    .line 190
    .line 191
    if-eq v7, v2, :cond_a

    .line 192
    .line 193
    iget v6, v6, Llf;->c:I

    .line 194
    .line 195
    if-lez v6, :cond_a

    .line 196
    .line 197
    iput v5, v0, Llc;->b:I

    .line 198
    .line 199
    iget v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 200
    .line 201
    iput v6, v0, Llc;->a:I

    .line 202
    .line 203
    goto/16 :goto_d

    .line 204
    .line 205
    :cond_a
    iget v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 206
    .line 207
    invoke-virtual {p0, v6}, Lkd;->Z(I)Landroid/view/View;

    .line 208
    .line 209
    .line 210
    move-result-object v6

    .line 211
    if-eqz v6, :cond_12

    .line 212
    .line 213
    iget-boolean v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 214
    .line 215
    if-eqz v7, :cond_b

    .line 216
    .line 217
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m()I

    .line 218
    .line 219
    .line 220
    move-result v7

    .line 221
    goto :goto_5

    .line 222
    :cond_b
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g()I

    .line 223
    .line 224
    .line 225
    move-result v7

    .line 226
    :goto_5
    iput v7, v0, Llc;->a:I

    .line 227
    .line 228
    iget v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->h:I

    .line 229
    .line 230
    if-eq v7, v5, :cond_d

    .line 231
    .line 232
    iget-boolean v7, v0, Llc;->c:Z

    .line 233
    .line 234
    iget-object v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 235
    .line 236
    if-eqz v7, :cond_c

    .line 237
    .line 238
    invoke-virtual {v8}, Ljs;->f()I

    .line 239
    .line 240
    .line 241
    move-result v7

    .line 242
    iget v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->h:I

    .line 243
    .line 244
    sub-int/2addr v7, v8

    .line 245
    iget-object v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 246
    .line 247
    invoke-virtual {v8, v6}, Ljs;->a(Landroid/view/View;)I

    .line 248
    .line 249
    .line 250
    move-result v6

    .line 251
    sub-int/2addr v7, v6

    .line 252
    iput v7, v0, Llc;->b:I

    .line 253
    .line 254
    goto/16 :goto_d

    .line 255
    .line 256
    :cond_c
    invoke-virtual {v8}, Ljs;->j()I

    .line 257
    .line 258
    .line 259
    move-result v7

    .line 260
    iget v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->h:I

    .line 261
    .line 262
    add-int/2addr v7, v8

    .line 263
    iget-object v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 264
    .line 265
    invoke-virtual {v8, v6}, Ljs;->d(Landroid/view/View;)I

    .line 266
    .line 267
    .line 268
    move-result v6

    .line 269
    sub-int/2addr v7, v6

    .line 270
    iput v7, v0, Llc;->b:I

    .line 271
    .line 272
    goto/16 :goto_d

    .line 273
    .line 274
    :cond_d
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 275
    .line 276
    invoke-virtual {v7, v6}, Ljs;->b(Landroid/view/View;)I

    .line 277
    .line 278
    .line 279
    move-result v7

    .line 280
    iget-object v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 281
    .line 282
    invoke-virtual {v8}, Ljs;->k()I

    .line 283
    .line 284
    .line 285
    move-result v8

    .line 286
    if-le v7, v8, :cond_f

    .line 287
    .line 288
    iget-boolean v6, v0, Llc;->c:Z

    .line 289
    .line 290
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 291
    .line 292
    if-eqz v6, :cond_e

    .line 293
    .line 294
    invoke-virtual {v7}, Ljs;->f()I

    .line 295
    .line 296
    .line 297
    move-result v6

    .line 298
    goto :goto_6

    .line 299
    :cond_e
    invoke-virtual {v7}, Ljs;->j()I

    .line 300
    .line 301
    .line 302
    move-result v6

    .line 303
    :goto_6
    iput v6, v0, Llc;->b:I

    .line 304
    .line 305
    goto/16 :goto_d

    .line 306
    .line 307
    :cond_f
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 308
    .line 309
    invoke-virtual {v7, v6}, Ljs;->d(Landroid/view/View;)I

    .line 310
    .line 311
    .line 312
    move-result v7

    .line 313
    iget-object v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 314
    .line 315
    invoke-virtual {v8}, Ljs;->j()I

    .line 316
    .line 317
    .line 318
    move-result v8

    .line 319
    sub-int/2addr v7, v8

    .line 320
    if-gez v7, :cond_10

    .line 321
    .line 322
    neg-int v6, v7

    .line 323
    iput v6, v0, Llc;->b:I

    .line 324
    .line 325
    goto/16 :goto_d

    .line 326
    .line 327
    :cond_10
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 328
    .line 329
    invoke-virtual {v7}, Ljs;->f()I

    .line 330
    .line 331
    .line 332
    move-result v7

    .line 333
    iget-object v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 334
    .line 335
    invoke-virtual {v8, v6}, Ljs;->a(Landroid/view/View;)I

    .line 336
    .line 337
    .line 338
    move-result v6

    .line 339
    sub-int/2addr v7, v6

    .line 340
    if-gez v7, :cond_11

    .line 341
    .line 342
    iput v7, v0, Llc;->b:I

    .line 343
    .line 344
    goto/16 :goto_d

    .line 345
    .line 346
    :cond_11
    iput v5, v0, Llc;->b:I

    .line 347
    .line 348
    goto/16 :goto_d

    .line 349
    .line 350
    :cond_12
    iget v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 351
    .line 352
    iput v6, v0, Llc;->a:I

    .line 353
    .line 354
    iget v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->h:I

    .line 355
    .line 356
    if-ne v7, v5, :cond_15

    .line 357
    .line 358
    invoke-direct {p0, v6}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->X(I)I

    .line 359
    .line 360
    .line 361
    move-result v6

    .line 362
    if-ne v6, v3, :cond_13

    .line 363
    .line 364
    move v6, v3

    .line 365
    goto :goto_7

    .line 366
    :cond_13
    move v6, v4

    .line 367
    :goto_7
    iput-boolean v6, v0, Llc;->c:Z

    .line 368
    .line 369
    if-eqz v6, :cond_14

    .line 370
    .line 371
    iget-object v6, v0, Llc;->g:Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 372
    .line 373
    iget-object v6, v6, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 374
    .line 375
    invoke-virtual {v6}, Ljs;->f()I

    .line 376
    .line 377
    .line 378
    move-result v6

    .line 379
    goto :goto_8

    .line 380
    :cond_14
    iget-object v6, v0, Llc;->g:Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 381
    .line 382
    iget-object v6, v6, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 383
    .line 384
    invoke-virtual {v6}, Ljs;->j()I

    .line 385
    .line 386
    .line 387
    move-result v6

    .line 388
    :goto_8
    iput v6, v0, Llc;->b:I

    .line 389
    .line 390
    goto :goto_9

    .line 391
    :cond_15
    iget-boolean v6, v0, Llc;->c:Z

    .line 392
    .line 393
    if-eqz v6, :cond_16

    .line 394
    .line 395
    iget-object v6, v0, Llc;->g:Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 396
    .line 397
    iget-object v6, v6, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 398
    .line 399
    invoke-virtual {v6}, Ljs;->f()I

    .line 400
    .line 401
    .line 402
    move-result v6

    .line 403
    sub-int/2addr v6, v7

    .line 404
    iput v6, v0, Llc;->b:I

    .line 405
    .line 406
    goto :goto_9

    .line 407
    :cond_16
    iget-object v6, v0, Llc;->g:Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 408
    .line 409
    iget-object v6, v6, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 410
    .line 411
    invoke-virtual {v6}, Ljs;->j()I

    .line 412
    .line 413
    .line 414
    move-result v6

    .line 415
    add-int/2addr v6, v7

    .line 416
    iput v6, v0, Llc;->b:I

    .line 417
    .line 418
    :goto_9
    iput-boolean v3, v0, Llc;->d:Z

    .line 419
    .line 420
    goto :goto_d

    .line 421
    :cond_17
    iput v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 422
    .line 423
    iput v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->h:I

    .line 424
    .line 425
    :cond_18
    iget-boolean v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p:Z

    .line 426
    .line 427
    if-eqz v6, :cond_1a

    .line 428
    .line 429
    invoke-virtual {p2}, Lkr;->a()I

    .line 430
    .line 431
    .line 432
    move-result v6

    .line 433
    invoke-virtual {p0}, Lkd;->aA()I

    .line 434
    .line 435
    .line 436
    move-result v7

    .line 437
    add-int/2addr v7, v2

    .line 438
    :goto_a
    if-ltz v7, :cond_1c

    .line 439
    .line 440
    invoke-virtual {p0, v7}, Lkd;->aP(I)Landroid/view/View;

    .line 441
    .line 442
    .line 443
    move-result-object v8

    .line 444
    invoke-static {v8}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bz(Landroid/view/View;)I

    .line 445
    .line 446
    .line 447
    move-result v8

    .line 448
    if-ltz v8, :cond_19

    .line 449
    .line 450
    if-lt v8, v6, :cond_1d

    .line 451
    .line 452
    :cond_19
    add-int/lit8 v7, v7, -0x1

    .line 453
    .line 454
    goto :goto_a

    .line 455
    :cond_1a
    invoke-virtual {p2}, Lkr;->a()I

    .line 456
    .line 457
    .line 458
    move-result v6

    .line 459
    invoke-virtual {p0}, Lkd;->aA()I

    .line 460
    .line 461
    .line 462
    move-result v7

    .line 463
    move v8, v4

    .line 464
    :goto_b
    if-ge v8, v7, :cond_1c

    .line 465
    .line 466
    invoke-virtual {p0, v8}, Lkd;->aP(I)Landroid/view/View;

    .line 467
    .line 468
    .line 469
    move-result-object v9

    .line 470
    invoke-static {v9}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bz(Landroid/view/View;)I

    .line 471
    .line 472
    .line 473
    move-result v9

    .line 474
    if-ltz v9, :cond_1b

    .line 475
    .line 476
    if-ge v9, v6, :cond_1b

    .line 477
    .line 478
    move v8, v9

    .line 479
    goto :goto_c

    .line 480
    :cond_1b
    add-int/lit8 v8, v8, 0x1

    .line 481
    .line 482
    goto :goto_b

    .line 483
    :cond_1c
    move v8, v4

    .line 484
    :cond_1d
    :goto_c
    iput v8, v0, Llc;->a:I

    .line 485
    .line 486
    iput v5, v0, Llc;->b:I

    .line 487
    .line 488
    :goto_d
    iput-boolean v3, v0, Llc;->e:Z

    .line 489
    .line 490
    :cond_1e
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 491
    .line 492
    if-nez v6, :cond_20

    .line 493
    .line 494
    iget v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 495
    .line 496
    if-ne v6, v2, :cond_20

    .line 497
    .line 498
    iget-boolean v6, v0, Llc;->c:Z

    .line 499
    .line 500
    iget-boolean v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p:Z

    .line 501
    .line 502
    if-ne v6, v7, :cond_1f

    .line 503
    .line 504
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->R()Z

    .line 505
    .line 506
    .line 507
    move-result v6

    .line 508
    iget-boolean v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->q:Z

    .line 509
    .line 510
    if-eq v6, v7, :cond_20

    .line 511
    .line 512
    :cond_1f
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 513
    .line 514
    invoke-virtual {v6}, Lnu;->c()V

    .line 515
    .line 516
    .line 517
    iput-boolean v3, v0, Llc;->d:Z

    .line 518
    .line 519
    :cond_20
    invoke-virtual {p0}, Lkd;->aA()I

    .line 520
    .line 521
    .line 522
    move-result v6

    .line 523
    if-lez v6, :cond_2c

    .line 524
    .line 525
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 526
    .line 527
    if-eqz v6, :cond_21

    .line 528
    .line 529
    iget v6, v6, Llf;->c:I

    .line 530
    .line 531
    if-gtz v6, :cond_2c

    .line 532
    .line 533
    :cond_21
    iget-boolean v6, v0, Llc;->d:Z

    .line 534
    .line 535
    if-eqz v6, :cond_23

    .line 536
    .line 537
    move v1, v4

    .line 538
    :goto_e
    iget v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 539
    .line 540
    if-ge v1, v6, :cond_2c

    .line 541
    .line 542
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 543
    .line 544
    aget-object v6, v6, v1

    .line 545
    .line 546
    invoke-virtual {v6}, Llg;->l()V

    .line 547
    .line 548
    .line 549
    iget v6, v0, Llc;->b:I

    .line 550
    .line 551
    if-eq v6, v5, :cond_22

    .line 552
    .line 553
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 554
    .line 555
    aget-object v7, v7, v1

    .line 556
    .line 557
    invoke-virtual {v7, v6}, Llg;->r(I)V

    .line 558
    .line 559
    .line 560
    :cond_22
    add-int/lit8 v1, v1, 0x1

    .line 561
    .line 562
    goto :goto_e

    .line 563
    :cond_23
    if-nez v1, :cond_24

    .line 564
    .line 565
    iget-object v1, v0, Llc;->f:[I

    .line 566
    .line 567
    if-eqz v1, :cond_24

    .line 568
    .line 569
    move v1, v4

    .line 570
    :goto_f
    iget v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 571
    .line 572
    if-ge v1, v6, :cond_2c

    .line 573
    .line 574
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 575
    .line 576
    aget-object v6, v6, v1

    .line 577
    .line 578
    invoke-virtual {v6}, Llg;->l()V

    .line 579
    .line 580
    .line 581
    iget-object v7, v0, Llc;->f:[I

    .line 582
    .line 583
    aget v7, v7, v1

    .line 584
    .line 585
    invoke-virtual {v6, v7}, Llg;->r(I)V

    .line 586
    .line 587
    .line 588
    add-int/lit8 v1, v1, 0x1

    .line 589
    .line 590
    goto :goto_f

    .line 591
    :cond_24
    move v1, v4

    .line 592
    :goto_10
    iget v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 593
    .line 594
    iget-object v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 595
    .line 596
    if-ge v1, v6, :cond_29

    .line 597
    .line 598
    aget-object v6, v7, v1

    .line 599
    .line 600
    iget-boolean v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 601
    .line 602
    iget v8, v0, Llc;->b:I

    .line 603
    .line 604
    if-eqz v7, :cond_25

    .line 605
    .line 606
    invoke-virtual {v6, v5}, Llg;->e(I)I

    .line 607
    .line 608
    .line 609
    move-result v9

    .line 610
    goto :goto_11

    .line 611
    :cond_25
    invoke-virtual {v6, v5}, Llg;->g(I)I

    .line 612
    .line 613
    .line 614
    move-result v9

    .line 615
    :goto_11
    invoke-virtual {v6}, Llg;->l()V

    .line 616
    .line 617
    .line 618
    if-eq v9, v5, :cond_28

    .line 619
    .line 620
    if-eqz v7, :cond_26

    .line 621
    .line 622
    iget-object v7, v6, Llg;->f:Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 623
    .line 624
    iget-object v7, v7, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 625
    .line 626
    invoke-virtual {v7}, Ljs;->f()I

    .line 627
    .line 628
    .line 629
    move-result v7

    .line 630
    if-lt v9, v7, :cond_28

    .line 631
    .line 632
    goto :goto_12

    .line 633
    :cond_26
    iget-object v7, v6, Llg;->f:Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 634
    .line 635
    iget-object v7, v7, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 636
    .line 637
    invoke-virtual {v7}, Ljs;->j()I

    .line 638
    .line 639
    .line 640
    move-result v7

    .line 641
    if-gt v9, v7, :cond_28

    .line 642
    .line 643
    :goto_12
    if-eq v8, v5, :cond_27

    .line 644
    .line 645
    add-int/2addr v9, v8

    .line 646
    :cond_27
    iput v9, v6, Llg;->c:I

    .line 647
    .line 648
    iput v9, v6, Llg;->b:I

    .line 649
    .line 650
    :cond_28
    add-int/lit8 v1, v1, 0x1

    .line 651
    .line 652
    goto :goto_10

    .line 653
    :cond_29
    array-length v1, v7

    .line 654
    iget-object v6, v0, Llc;->f:[I

    .line 655
    .line 656
    if-eqz v6, :cond_2a

    .line 657
    .line 658
    array-length v6, v6

    .line 659
    if-ge v6, v1, :cond_2b

    .line 660
    .line 661
    :cond_2a
    iget-object v6, v0, Llc;->g:Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 662
    .line 663
    iget-object v6, v6, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 664
    .line 665
    array-length v6, v6

    .line 666
    new-array v6, v6, [I

    .line 667
    .line 668
    iput-object v6, v0, Llc;->f:[I

    .line 669
    .line 670
    :cond_2b
    move v6, v4

    .line 671
    :goto_13
    if-ge v6, v1, :cond_2c

    .line 672
    .line 673
    iget-object v8, v0, Llc;->f:[I

    .line 674
    .line 675
    aget-object v9, v7, v6

    .line 676
    .line 677
    invoke-virtual {v9, v5}, Llg;->g(I)I

    .line 678
    .line 679
    .line 680
    move-result v9

    .line 681
    aput v9, v8, v6

    .line 682
    .line 683
    add-int/lit8 v6, v6, 0x1

    .line 684
    .line 685
    goto :goto_13

    .line 686
    :cond_2c
    invoke-virtual {p0, p1}, Lkd;->aT(Lkj;)V

    .line 687
    .line 688
    .line 689
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 690
    .line 691
    iput-boolean v4, v1, Ljd;->a:Z

    .line 692
    .line 693
    iput-boolean v4, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J:Z

    .line 694
    .line 695
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 696
    .line 697
    invoke-virtual {v6}, Ljs;->k()I

    .line 698
    .line 699
    .line 700
    move-result v6

    .line 701
    invoke-virtual {p0, v6}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->P(I)V

    .line 702
    .line 703
    .line 704
    iget v6, v0, Llc;->a:I

    .line 705
    .line 706
    invoke-direct {p0, v6, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bS(ILkr;)V

    .line 707
    .line 708
    .line 709
    iget-boolean v6, v0, Llc;->c:Z

    .line 710
    .line 711
    if-eqz v6, :cond_2d

    .line 712
    .line 713
    invoke-direct {p0, v2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bQ(I)V

    .line 714
    .line 715
    .line 716
    invoke-direct {p0, p1, v1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ag(Lkj;Ljd;Lkr;)I

    .line 717
    .line 718
    .line 719
    invoke-direct {p0, v3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bQ(I)V

    .line 720
    .line 721
    .line 722
    iget v6, v0, Llc;->a:I

    .line 723
    .line 724
    iget v7, v1, Ljd;->d:I

    .line 725
    .line 726
    add-int/2addr v6, v7

    .line 727
    iput v6, v1, Ljd;->c:I

    .line 728
    .line 729
    invoke-direct {p0, p1, v1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ag(Lkj;Ljd;Lkr;)I

    .line 730
    .line 731
    .line 732
    goto :goto_14

    .line 733
    :cond_2d
    invoke-direct {p0, v3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bQ(I)V

    .line 734
    .line 735
    .line 736
    invoke-direct {p0, p1, v1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ag(Lkj;Ljd;Lkr;)I

    .line 737
    .line 738
    .line 739
    invoke-direct {p0, v2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bQ(I)V

    .line 740
    .line 741
    .line 742
    iget v6, v0, Llc;->a:I

    .line 743
    .line 744
    iget v7, v1, Ljd;->d:I

    .line 745
    .line 746
    add-int/2addr v6, v7

    .line 747
    iput v6, v1, Ljd;->c:I

    .line 748
    .line 749
    invoke-direct {p0, p1, v1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ag(Lkj;Ljd;Lkr;)I

    .line 750
    .line 751
    .line 752
    :goto_14
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 753
    .line 754
    invoke-virtual {v1}, Ljs;->h()I

    .line 755
    .line 756
    .line 757
    move-result v1

    .line 758
    const/high16 v6, 0x40000000    # 2.0f

    .line 759
    .line 760
    if-eq v1, v6, :cond_35

    .line 761
    .line 762
    invoke-virtual {p0}, Lkd;->aA()I

    .line 763
    .line 764
    .line 765
    move-result v1

    .line 766
    const/4 v6, 0x0

    .line 767
    move v7, v4

    .line 768
    :goto_15
    if-ge v7, v1, :cond_30

    .line 769
    .line 770
    invoke-virtual {p0, v7}, Lkd;->aP(I)Landroid/view/View;

    .line 771
    .line 772
    .line 773
    move-result-object v8

    .line 774
    iget-object v9, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 775
    .line 776
    invoke-virtual {v9, v8}, Ljs;->b(Landroid/view/View;)I

    .line 777
    .line 778
    .line 779
    move-result v9

    .line 780
    int-to-float v9, v9

    .line 781
    cmpg-float v10, v9, v6

    .line 782
    .line 783
    if-ltz v10, :cond_2f

    .line 784
    .line 785
    invoke-virtual {v8}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 786
    .line 787
    .line 788
    move-result-object v8

    .line 789
    check-cast v8, Lld;

    .line 790
    .line 791
    iget-boolean v8, v8, Lld;->b:Z

    .line 792
    .line 793
    if-eqz v8, :cond_2e

    .line 794
    .line 795
    iget v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 796
    .line 797
    int-to-float v8, v8

    .line 798
    div-float/2addr v9, v8

    .line 799
    :cond_2e
    invoke-static {v6, v9}, Ljava/lang/Math;->max(FF)F

    .line 800
    .line 801
    .line 802
    move-result v6

    .line 803
    :cond_2f
    add-int/lit8 v7, v7, 0x1

    .line 804
    .line 805
    goto :goto_15

    .line 806
    :cond_30
    iget v7, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 807
    .line 808
    iget v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 809
    .line 810
    int-to-float v8, v8

    .line 811
    mul-float/2addr v6, v8

    .line 812
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 813
    .line 814
    .line 815
    move-result v6

    .line 816
    iget-object v8, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 817
    .line 818
    invoke-virtual {v8}, Ljs;->h()I

    .line 819
    .line 820
    .line 821
    move-result v8

    .line 822
    if-ne v8, v5, :cond_31

    .line 823
    .line 824
    iget-object v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 825
    .line 826
    invoke-virtual {v5}, Ljs;->k()I

    .line 827
    .line 828
    .line 829
    move-result v5

    .line 830
    invoke-static {v6, v5}, Ljava/lang/Math;->min(II)I

    .line 831
    .line 832
    .line 833
    move-result v6

    .line 834
    :cond_31
    invoke-virtual {p0, v6}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->P(I)V

    .line 835
    .line 836
    .line 837
    iget v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 838
    .line 839
    if-eq v5, v7, :cond_35

    .line 840
    .line 841
    move v5, v4

    .line 842
    :goto_16
    if-ge v5, v1, :cond_35

    .line 843
    .line 844
    invoke-virtual {p0, v5}, Lkd;->aP(I)Landroid/view/View;

    .line 845
    .line 846
    .line 847
    move-result-object v6

    .line 848
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 849
    .line 850
    .line 851
    move-result-object v8

    .line 852
    check-cast v8, Lld;

    .line 853
    .line 854
    iget-boolean v9, v8, Lld;->b:Z

    .line 855
    .line 856
    if-nez v9, :cond_34

    .line 857
    .line 858
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->R()Z

    .line 859
    .line 860
    .line 861
    move-result v9

    .line 862
    if-eqz v9, :cond_32

    .line 863
    .line 864
    iget v9, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 865
    .line 866
    if-ne v9, v3, :cond_32

    .line 867
    .line 868
    iget v9, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 869
    .line 870
    add-int/2addr v9, v2

    .line 871
    iget-object v8, v8, Lld;->a:Llg;

    .line 872
    .line 873
    iget v8, v8, Llg;->e:I

    .line 874
    .line 875
    sub-int/2addr v9, v8

    .line 876
    neg-int v8, v9

    .line 877
    iget v9, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 878
    .line 879
    mul-int/2addr v9, v8

    .line 880
    mul-int/2addr v8, v7

    .line 881
    sub-int/2addr v9, v8

    .line 882
    invoke-virtual {v6, v9}, Landroid/view/View;->offsetLeftAndRight(I)V

    .line 883
    .line 884
    .line 885
    goto :goto_17

    .line 886
    :cond_32
    iget-object v8, v8, Lld;->a:Llg;

    .line 887
    .line 888
    iget v8, v8, Llg;->e:I

    .line 889
    .line 890
    iget v9, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 891
    .line 892
    mul-int/2addr v9, v8

    .line 893
    mul-int/2addr v8, v7

    .line 894
    iget v10, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 895
    .line 896
    sub-int/2addr v9, v8

    .line 897
    if-ne v10, v3, :cond_33

    .line 898
    .line 899
    invoke-virtual {v6, v9}, Landroid/view/View;->offsetLeftAndRight(I)V

    .line 900
    .line 901
    .line 902
    goto :goto_17

    .line 903
    :cond_33
    invoke-virtual {v6, v9}, Landroid/view/View;->offsetTopAndBottom(I)V

    .line 904
    .line 905
    .line 906
    :cond_34
    :goto_17
    add-int/lit8 v5, v5, 0x1

    .line 907
    .line 908
    goto :goto_16

    .line 909
    :cond_35
    invoke-virtual {p0}, Lkd;->aA()I

    .line 910
    .line 911
    .line 912
    move-result v1

    .line 913
    if-lez v1, :cond_37

    .line 914
    .line 915
    iget-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 916
    .line 917
    if-eqz v1, :cond_36

    .line 918
    .line 919
    invoke-direct {p0, p1, p2, v3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aq(Lkj;Lkr;Z)V

    .line 920
    .line 921
    .line 922
    invoke-direct {p0, p1, p2, v4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->as(Lkj;Lkr;Z)V

    .line 923
    .line 924
    .line 925
    goto :goto_18

    .line 926
    :cond_36
    invoke-direct {p0, p1, p2, v3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->as(Lkj;Lkr;Z)V

    .line 927
    .line 928
    .line 929
    invoke-direct {p0, p1, p2, v4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aq(Lkj;Lkr;Z)V

    .line 930
    .line 931
    .line 932
    :cond_37
    :goto_18
    if-eqz p3, :cond_39

    .line 933
    .line 934
    iget-boolean p3, p2, Lkr;->g:Z

    .line 935
    .line 936
    if-nez p3, :cond_39

    .line 937
    .line 938
    iget p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->i:I

    .line 939
    .line 940
    if-eqz p3, :cond_39

    .line 941
    .line 942
    invoke-virtual {p0}, Lkd;->aA()I

    .line 943
    .line 944
    .line 945
    move-result p3

    .line 946
    if-lez p3, :cond_39

    .line 947
    .line 948
    iget-boolean p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J:Z

    .line 949
    .line 950
    if-nez p3, :cond_38

    .line 951
    .line 952
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->B()Landroid/view/View;

    .line 953
    .line 954
    .line 955
    move-result-object p3

    .line 956
    if-eqz p3, :cond_39

    .line 957
    .line 958
    :cond_38
    iget-object p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->M:Ljava/lang/Runnable;

    .line 959
    .line 960
    invoke-virtual {p0, p3}, Lkd;->bI(Ljava/lang/Runnable;)V

    .line 961
    .line 962
    .line 963
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->Q()Z

    .line 964
    .line 965
    .line 966
    move-result p3

    .line 967
    if-nez p3, :cond_3a

    .line 968
    .line 969
    :cond_39
    move v3, v4

    .line 970
    :cond_3a
    iget-boolean p3, p2, Lkr;->g:Z

    .line 971
    .line 972
    if-eqz p3, :cond_3b

    .line 973
    .line 974
    invoke-virtual {v0}, Llc;->a()V

    .line 975
    .line 976
    .line 977
    :cond_3b
    iget-boolean p3, v0, Llc;->c:Z

    .line 978
    .line 979
    iput-boolean p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p:Z

    .line 980
    .line 981
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->R()Z

    .line 982
    .line 983
    .line 984
    move-result p3

    .line 985
    iput-boolean p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->q:Z

    .line 986
    .line 987
    if-eqz v3, :cond_3c

    .line 988
    .line 989
    invoke-virtual {v0}, Llc;->a()V

    .line 990
    .line 991
    .line 992
    invoke-virtual {p0, p1, p2, v4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J(Lkj;Lkr;Z)V

    .line 993
    .line 994
    .line 995
    :cond_3c
    return-void
.end method

.method final K(ILkr;)V
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-lez p1, :cond_0

    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    move v2, v0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/4 v2, -0x1

    .line 15
    :goto_0
    iget-object v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 16
    .line 17
    iput-boolean v0, v3, Ljd;->a:Z

    .line 18
    .line 19
    invoke-direct {p0, v1, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bS(ILkr;)V

    .line 20
    .line 21
    .line 22
    invoke-direct {p0, v2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bQ(I)V

    .line 23
    .line 24
    .line 25
    iget p0, v3, Ljd;->d:I

    .line 26
    .line 27
    add-int/2addr v1, p0

    .line 28
    iput v1, v3, Ljd;->c:I

    .line 29
    .line 30
    invoke-static {p1}, Ljava/lang/Math;->abs(I)I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    iput p0, v3, Ljd;->b:I

    .line 35
    .line 36
    return-void
.end method

.method public final L(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->Y(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public M(I)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p1, v0, :cond_0

    .line 5
    .line 6
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 7
    .line 8
    const-string p1, "invalid orientation."

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0

    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    invoke-virtual {p0, v0}, Lkd;->ab(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 19
    .line 20
    if-eq p1, v0, :cond_1

    .line 21
    .line 22
    iput p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 23
    .line 24
    iget-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 25
    .line 26
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 27
    .line 28
    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 29
    .line 30
    iput-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 31
    .line 32
    invoke-virtual {p0}, Lkd;->bk()V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void
.end method

.method public final N(Z)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lkd;->ab(Ljava/lang/String;)V

    .line 3
    .line 4
    .line 5
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-boolean v1, v0, Llf;->h:Z

    .line 10
    .line 11
    if-eq v1, p1, :cond_0

    .line 12
    .line 13
    iput-boolean p1, v0, Llf;->h:Z

    .line 14
    .line 15
    :cond_0
    iput-boolean p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    .line 16
    .line 17
    invoke-virtual {p0}, Lkd;->bk()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final O(I)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lkd;->ab(Ljava/lang/String;)V

    .line 3
    .line 4
    .line 5
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 6
    .line 7
    if-eq p1, v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->H()V

    .line 10
    .line 11
    .line 12
    iput p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 13
    .line 14
    new-instance v0, Ljava/util/BitSet;

    .line 15
    .line 16
    invoke-direct {v0, p1}, Ljava/util/BitSet;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->o:Ljava/util/BitSet;

    .line 20
    .line 21
    iget p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 22
    .line 23
    new-array p1, p1, [Llg;

    .line 24
    .line 25
    iput-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 26
    .line 27
    const/4 p1, 0x0

    .line 28
    :goto_0
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 29
    .line 30
    if-ge p1, v0, :cond_0

    .line 31
    .line 32
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 33
    .line 34
    new-instance v1, Llg;

    .line 35
    .line 36
    invoke-direct {v1, p0, p1}, Llg;-><init>(Landroid/support/v7/widget/StaggeredGridLayoutManager;I)V

    .line 37
    .line 38
    .line 39
    aput-object v1, v0, p1

    .line 40
    .line 41
    add-int/lit8 p1, p1, 0x1

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    invoke-virtual {p0}, Lkd;->bk()V

    .line 45
    .line 46
    .line 47
    :cond_1
    return-void
.end method

.method final P(I)V
    .locals 1

    .line 1
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 2
    .line 3
    div-int v0, p1, v0

    .line 4
    .line 5
    iput v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 6
    .line 7
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->d:Ljs;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljs;->h()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    invoke-static {p1, v0}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    iput p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->r:I

    .line 18
    .line 19
    return-void
.end method

.method public final Q()Z
    .locals 6

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_6

    .line 7
    .line 8
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->i:I

    .line 9
    .line 10
    if-eqz v0, :cond_6

    .line 11
    .line 12
    iget-boolean v0, p0, Lkd;->x:Z

    .line 13
    .line 14
    if-eqz v0, :cond_6

    .line 15
    .line 16
    iget-boolean v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g()I

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    :goto_0
    const/4 v3, 0x1

    .line 38
    if-nez v0, :cond_2

    .line 39
    .line 40
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->B()Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    if-nez v0, :cond_1

    .line 45
    .line 46
    move v0, v1

    .line 47
    goto :goto_1

    .line 48
    :cond_1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 49
    .line 50
    invoke-virtual {v0}, Lnu;->c()V

    .line 51
    .line 52
    .line 53
    invoke-virtual {p0}, Lkd;->bl()V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0}, Lkd;->bk()V

    .line 57
    .line 58
    .line 59
    goto :goto_4

    .line 60
    :cond_2
    :goto_1
    iget-boolean v4, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J:Z

    .line 61
    .line 62
    if-eqz v4, :cond_6

    .line 63
    .line 64
    iget-boolean v4, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 65
    .line 66
    if-eq v3, v4, :cond_3

    .line 67
    .line 68
    move v4, v3

    .line 69
    goto :goto_2

    .line 70
    :cond_3
    const/4 v4, -0x1

    .line 71
    :goto_2
    iget-object v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 72
    .line 73
    add-int/2addr v2, v3

    .line 74
    invoke-virtual {v5, v0, v2, v4}, Lnu;->h(III)Lle;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    if-nez v5, :cond_4

    .line 79
    .line 80
    iput-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J:Z

    .line 81
    .line 82
    iget-object p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 83
    .line 84
    invoke-virtual {p0, v2}, Lnu;->g(I)V

    .line 85
    .line 86
    .line 87
    goto :goto_5

    .line 88
    :cond_4
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 89
    .line 90
    neg-int v2, v4

    .line 91
    iget v4, v5, Lle;->a:I

    .line 92
    .line 93
    invoke-virtual {v1, v0, v4, v2}, Lnu;->h(III)Lle;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 98
    .line 99
    if-nez v0, :cond_5

    .line 100
    .line 101
    iget v0, v5, Lle;->a:I

    .line 102
    .line 103
    invoke-virtual {v1, v0}, Lnu;->g(I)V

    .line 104
    .line 105
    .line 106
    goto :goto_3

    .line 107
    :cond_5
    iget v0, v0, Lle;->a:I

    .line 108
    .line 109
    add-int/2addr v0, v3

    .line 110
    invoke-virtual {v1, v0}, Lnu;->g(I)V

    .line 111
    .line 112
    .line 113
    :goto_3
    invoke-virtual {p0}, Lkd;->bl()V

    .line 114
    .line 115
    .line 116
    invoke-virtual {p0}, Lkd;->bk()V

    .line 117
    .line 118
    .line 119
    :goto_4
    move v1, v3

    .line 120
    :cond_6
    :goto_5
    return v1
.end method

.method public final R()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lkd;->aE()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    :cond_0
    return v0
.end method

.method public final S([I)[I
    .locals 7

    .line 1
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    new-array p1, v0, [I

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    array-length v1, p1

    .line 9
    if-lt v1, v0, :cond_3

    .line 10
    .line 11
    :goto_0
    const/4 v0, 0x0

    .line 12
    :goto_1
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 13
    .line 14
    if-ge v0, v1, :cond_2

    .line 15
    .line 16
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 17
    .line 18
    aget-object v1, v1, v0

    .line 19
    .line 20
    iget-object v2, v1, Llg;->f:Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 21
    .line 22
    iget-boolean v2, v2, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    .line 23
    .line 24
    if-eqz v2, :cond_1

    .line 25
    .line 26
    iget-object v2, v1, Llg;->a:Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    add-int/lit8 v2, v2, -0x1

    .line 33
    .line 34
    const/4 v5, 0x1

    .line 35
    const/4 v6, 0x0

    .line 36
    const/4 v3, -0x1

    .line 37
    const/4 v4, 0x1

    .line 38
    invoke-virtual/range {v1 .. v6}, Llg;->c(IIZZZ)I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    goto :goto_2

    .line 43
    :cond_1
    iget-object v2, v1, Llg;->a:Ljava/util/ArrayList;

    .line 44
    .line 45
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    const/4 v5, 0x1

    .line 50
    const/4 v6, 0x0

    .line 51
    const/4 v2, 0x0

    .line 52
    const/4 v4, 0x1

    .line 53
    invoke-virtual/range {v1 .. v6}, Llg;->c(IIZZZ)I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    :goto_2
    aput v1, p1, v0

    .line 58
    .line 59
    add-int/lit8 v0, v0, 0x1

    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_2
    return-object p1

    .line 63
    :cond_3
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 64
    .line 65
    new-instance v0, Ljava/lang/StringBuilder;

    .line 66
    .line 67
    const-string v2, "Provided int[]\'s size must be more than or equal to span count. Expected:"

    .line 68
    .line 69
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 73
    .line 74
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    const-string p0, ", array size:"

    .line 78
    .line 79
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p1
.end method

.method public final T(I)Landroid/graphics/PointF;
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->X(I)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    new-instance v0, Landroid/graphics/PointF;

    .line 6
    .line 7
    invoke-direct {v0}, Landroid/graphics/PointF;-><init>()V

    .line 8
    .line 9
    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 15
    .line 16
    int-to-float p1, p1

    .line 17
    const/4 v1, 0x0

    .line 18
    if-nez p0, :cond_1

    .line 19
    .line 20
    iput p1, v0, Landroid/graphics/PointF;->x:F

    .line 21
    .line 22
    iput v1, v0, Landroid/graphics/PointF;->y:F

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    iput v1, v0, Landroid/graphics/PointF;->x:F

    .line 26
    .line 27
    iput p1, v0, Landroid/graphics/PointF;->y:F

    .line 28
    .line 29
    :goto_0
    return-object v0
.end method

.method public final U()Landroid/os/Parcelable;
    .locals 5

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance p0, Llf;

    .line 6
    .line 7
    invoke-direct {p0, v0}, Llf;-><init>(Llf;)V

    .line 8
    .line 9
    .line 10
    return-object p0

    .line 11
    :cond_0
    new-instance v0, Llf;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iget-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    .line 17
    .line 18
    iput-boolean v1, v0, Llf;->h:Z

    .line 19
    .line 20
    iget-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p:Z

    .line 21
    .line 22
    iput-boolean v1, v0, Llf;->i:Z

    .line 23
    .line 24
    iget-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->q:Z

    .line 25
    .line 26
    iput-boolean v1, v0, Llf;->j:Z

    .line 27
    .line 28
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    if-eqz v1, :cond_1

    .line 32
    .line 33
    iget-object v3, v1, Lnu;->a:Ljava/lang/Object;

    .line 34
    .line 35
    if-eqz v3, :cond_1

    .line 36
    .line 37
    check-cast v3, [I

    .line 38
    .line 39
    iput-object v3, v0, Llf;->f:[I

    .line 40
    .line 41
    iget-object v3, v0, Llf;->f:[I

    .line 42
    .line 43
    array-length v3, v3

    .line 44
    iput v3, v0, Llf;->e:I

    .line 45
    .line 46
    iget-object v1, v1, Lnu;->b:Ljava/lang/Object;

    .line 47
    .line 48
    iput-object v1, v0, Llf;->g:Ljava/util/List;

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    iput v2, v0, Llf;->e:I

    .line 52
    .line 53
    :goto_0
    invoke-virtual {p0}, Lkd;->aA()I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    const/4 v3, -0x1

    .line 58
    if-lez v1, :cond_7

    .line 59
    .line 60
    iget-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p:Z

    .line 61
    .line 62
    if-eqz v1, :cond_2

    .line 63
    .line 64
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m()I

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    goto :goto_1

    .line 69
    :cond_2
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g()I

    .line 70
    .line 71
    .line 72
    move-result v1

    .line 73
    :goto_1
    iput v1, v0, Llf;->a:I

    .line 74
    .line 75
    iget-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 76
    .line 77
    const/4 v4, 0x1

    .line 78
    if-eqz v1, :cond_3

    .line 79
    .line 80
    invoke-virtual {p0, v4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->q(Z)Landroid/view/View;

    .line 81
    .line 82
    .line 83
    move-result-object v1

    .line 84
    goto :goto_2

    .line 85
    :cond_3
    invoke-virtual {p0, v4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->A(Z)Landroid/view/View;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    :goto_2
    if-eqz v1, :cond_4

    .line 90
    .line 91
    invoke-static {v1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bz(Landroid/view/View;)I

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    :cond_4
    iput v3, v0, Llf;->b:I

    .line 96
    .line 97
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 98
    .line 99
    iput v1, v0, Llf;->c:I

    .line 100
    .line 101
    new-array v1, v1, [I

    .line 102
    .line 103
    iput-object v1, v0, Llf;->d:[I

    .line 104
    .line 105
    :goto_3
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 106
    .line 107
    if-ge v2, v1, :cond_8

    .line 108
    .line 109
    iget-boolean v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p:Z

    .line 110
    .line 111
    iget-object v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 112
    .line 113
    const/high16 v4, -0x80000000

    .line 114
    .line 115
    if-eqz v1, :cond_5

    .line 116
    .line 117
    aget-object v1, v3, v2

    .line 118
    .line 119
    invoke-virtual {v1, v4}, Llg;->e(I)I

    .line 120
    .line 121
    .line 122
    move-result v1

    .line 123
    if-eq v1, v4, :cond_6

    .line 124
    .line 125
    iget-object v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 126
    .line 127
    invoke-virtual {v3}, Ljs;->f()I

    .line 128
    .line 129
    .line 130
    move-result v3

    .line 131
    goto :goto_4

    .line 132
    :cond_5
    aget-object v1, v3, v2

    .line 133
    .line 134
    invoke-virtual {v1, v4}, Llg;->g(I)I

    .line 135
    .line 136
    .line 137
    move-result v1

    .line 138
    if-eq v1, v4, :cond_6

    .line 139
    .line 140
    iget-object v3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 141
    .line 142
    invoke-virtual {v3}, Ljs;->j()I

    .line 143
    .line 144
    .line 145
    move-result v3

    .line 146
    :goto_4
    sub-int/2addr v1, v3

    .line 147
    :cond_6
    iget-object v3, v0, Llf;->d:[I

    .line 148
    .line 149
    aput v1, v3, v2

    .line 150
    .line 151
    add-int/lit8 v2, v2, 0x1

    .line 152
    .line 153
    goto :goto_3

    .line 154
    :cond_7
    iput v3, v0, Llf;->a:I

    .line 155
    .line 156
    iput v3, v0, Llf;->b:I

    .line 157
    .line 158
    iput v2, v0, Llf;->c:I

    .line 159
    .line 160
    :cond_8
    move-object p0, v0

    .line 161
    return-object p0
.end method

.method public final V([I)[I
    .locals 7

    .line 1
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    new-array p1, v0, [I

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    array-length v1, p1

    .line 9
    if-lt v1, v0, :cond_3

    .line 10
    .line 11
    :goto_0
    const/4 v0, 0x0

    .line 12
    :goto_1
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 13
    .line 14
    if-ge v0, v1, :cond_2

    .line 15
    .line 16
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 17
    .line 18
    aget-object v1, v1, v0

    .line 19
    .line 20
    iget-object v2, v1, Llg;->f:Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 21
    .line 22
    iget-boolean v2, v2, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    .line 23
    .line 24
    if-eqz v2, :cond_1

    .line 25
    .line 26
    iget-object v2, v1, Llg;->a:Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    add-int/lit8 v2, v2, -0x1

    .line 33
    .line 34
    const/4 v5, 0x1

    .line 35
    const/4 v6, 0x0

    .line 36
    const/4 v3, -0x1

    .line 37
    const/4 v4, 0x0

    .line 38
    invoke-virtual/range {v1 .. v6}, Llg;->c(IIZZZ)I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    goto :goto_2

    .line 43
    :cond_1
    iget-object v2, v1, Llg;->a:Ljava/util/ArrayList;

    .line 44
    .line 45
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    const/4 v5, 0x1

    .line 50
    const/4 v6, 0x0

    .line 51
    const/4 v2, 0x0

    .line 52
    const/4 v4, 0x0

    .line 53
    invoke-virtual/range {v1 .. v6}, Llg;->c(IIZZZ)I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    :goto_2
    aput v1, p1, v0

    .line 58
    .line 59
    add-int/lit8 v0, v0, 0x1

    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_2
    return-object p1

    .line 63
    :cond_3
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 64
    .line 65
    new-instance v0, Ljava/lang/StringBuilder;

    .line 66
    .line 67
    const-string v2, "Provided int[]\'s size must be more than or equal to span count. Expected:"

    .line 68
    .line 69
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 73
    .line 74
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    const-string p0, ", array size:"

    .line 78
    .line 79
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p1
.end method

.method public final W([I)[I
    .locals 7

    .line 1
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    new-array p1, v0, [I

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    array-length v1, p1

    .line 9
    if-lt v1, v0, :cond_3

    .line 10
    .line 11
    :goto_0
    const/4 v0, 0x0

    .line 12
    :goto_1
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 13
    .line 14
    if-ge v0, v1, :cond_2

    .line 15
    .line 16
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 17
    .line 18
    aget-object v1, v1, v0

    .line 19
    .line 20
    iget-object v2, v1, Llg;->f:Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 21
    .line 22
    iget-boolean v2, v2, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    .line 23
    .line 24
    if-eqz v2, :cond_1

    .line 25
    .line 26
    iget-object v2, v1, Llg;->a:Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    const/4 v5, 0x1

    .line 33
    const/4 v6, 0x0

    .line 34
    const/4 v2, 0x0

    .line 35
    const/4 v4, 0x0

    .line 36
    invoke-virtual/range {v1 .. v6}, Llg;->c(IIZZZ)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    goto :goto_2

    .line 41
    :cond_1
    iget-object v2, v1, Llg;->a:Ljava/util/ArrayList;

    .line 42
    .line 43
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    add-int/lit8 v2, v2, -0x1

    .line 48
    .line 49
    const/4 v5, 0x1

    .line 50
    const/4 v6, 0x0

    .line 51
    const/4 v3, -0x1

    .line 52
    const/4 v4, 0x0

    .line 53
    invoke-virtual/range {v1 .. v6}, Llg;->c(IIZZZ)I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    :goto_2
    aput v1, p1, v0

    .line 58
    .line 59
    add-int/lit8 v0, v0, 0x1

    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_2
    return-object p1

    .line 63
    :cond_3
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 64
    .line 65
    new-instance v0, Ljava/lang/StringBuilder;

    .line 66
    .line 67
    const-string v2, "Provided int[]\'s size must be more than or equal to span count. Expected:"

    .line 68
    .line 69
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 73
    .line 74
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    const-string p0, ", array size:"

    .line 78
    .line 79
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p1
.end method

.method public final a(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aa(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final aX(I)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lkd;->aX(I)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    :goto_0
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 6
    .line 7
    if-ge v0, v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 10
    .line 11
    aget-object v1, v1, v0

    .line 12
    .line 13
    invoke-virtual {v1, p1}, Llg;->n(I)V

    .line 14
    .line 15
    .line 16
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    return-void
.end method

.method public final aY(I)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lkd;->aY(I)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    :goto_0
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 6
    .line 7
    if-ge v0, v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 10
    .line 11
    aget-object v1, v1, v0

    .line 12
    .line 13
    invoke-virtual {v1, p1}, Llg;->n(I)V

    .line 14
    .line 15
    .line 16
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    return-void
.end method

.method public aZ(Ljx;Ljx;)V
    .locals 0

    .line 1
    iget-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 2
    .line 3
    invoke-virtual {p1}, Lnu;->c()V

    .line 4
    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    :goto_0
    iget p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 8
    .line 9
    if-ge p1, p2, :cond_0

    .line 10
    .line 11
    iget-object p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 12
    .line 13
    aget-object p2, p2, p1

    .line 14
    .line 15
    invoke-virtual {p2}, Llg;->l()V

    .line 16
    .line 17
    .line 18
    add-int/lit8 p1, p1, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    return-void
.end method

.method public final ab(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0, p1}, Lkd;->ab(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final ae(Landroid/support/v7/widget/RecyclerView;Lkj;)V
    .locals 1

    .line 1
    iget-object p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->M:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-virtual {p0, p2}, Lkd;->bI(Ljava/lang/Runnable;)V

    .line 4
    .line 5
    .line 6
    const/4 p2, 0x0

    .line 7
    :goto_0
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 8
    .line 9
    if-ge p2, v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 12
    .line 13
    aget-object v0, v0, p2

    .line 14
    .line 15
    invoke-virtual {v0}, Llg;->l()V

    .line 16
    .line 17
    .line 18
    add-int/lit8 p2, p2, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final af(Landroid/view/accessibility/AccessibilityEvent;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lkd;->af(Landroid/view/accessibility/AccessibilityEvent;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lkd;->aA()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-lez v0, :cond_1

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->A(Z)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->q(Z)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    invoke-static {v1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bz(Landroid/view/View;)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    invoke-static {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bz(Landroid/view/View;)I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    if-ge v0, p0, :cond_0

    .line 32
    .line 33
    invoke-virtual {p1, v0}, Landroid/view/accessibility/AccessibilityEvent;->setFromIndex(I)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p1, p0}, Landroid/view/accessibility/AccessibilityEvent;->setToIndex(I)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    invoke-virtual {p1, p0}, Landroid/view/accessibility/AccessibilityEvent;->setFromIndex(I)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1, v0}, Landroid/view/accessibility/AccessibilityEvent;->setToIndex(I)V

    .line 44
    .line 45
    .line 46
    :cond_1
    :goto_0
    return-void
.end method

.method public final ah(Landroid/os/Parcelable;)V
    .locals 2

    .line 1
    instance-of v0, p1, Llf;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    check-cast p1, Llf;

    .line 6
    .line 7
    iput-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 8
    .line 9
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 10
    .line 11
    const/4 v1, -0x1

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p1}, Llf;->a()V

    .line 15
    .line 16
    .line 17
    iget-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 18
    .line 19
    invoke-virtual {p1}, Llf;->b()V

    .line 20
    .line 21
    .line 22
    :cond_0
    invoke-virtual {p0}, Lkd;->bk()V

    .line 23
    .line 24
    .line 25
    :cond_1
    return-void
.end method

.method public aj(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget v1, v0, Llf;->a:I

    .line 6
    .line 7
    if-eq v1, p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Llf;->a()V

    .line 10
    .line 11
    .line 12
    :cond_0
    iput p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 13
    .line 14
    const/high16 p1, -0x80000000

    .line 15
    .line 16
    iput p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->h:I

    .line 17
    .line 18
    invoke-virtual {p0}, Lkd;->bk()V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final an()Z
    .locals 0

    .line 1
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final ao()Z
    .locals 1

    .line 1
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    :cond_0
    return v0
.end method

.method public final ap()Z
    .locals 0

    .line 1
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->i:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final ar()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->e:Z

    .line 2
    .line 3
    return p0
.end method

.method public final au(IILkr;Liy;)V
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 3
    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    move p1, p2

    .line 7
    :cond_0
    invoke-virtual {p0}, Lkd;->aA()I

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    if-eqz p2, :cond_6

    .line 12
    .line 13
    if-eqz p1, :cond_6

    .line 14
    .line 15
    invoke-virtual {p0, p1, p3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->K(ILkr;)V

    .line 16
    .line 17
    .line 18
    iget-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->L:[I

    .line 19
    .line 20
    const/4 p2, 0x0

    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 24
    .line 25
    array-length p1, p1

    .line 26
    if-ge p1, v0, :cond_2

    .line 27
    .line 28
    :cond_1
    iget p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 29
    .line 30
    new-array p1, p1, [I

    .line 31
    .line 32
    iput-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->L:[I

    .line 33
    .line 34
    :cond_2
    move p1, p2

    .line 35
    move v0, p1

    .line 36
    :goto_0
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 37
    .line 38
    if-ge p1, v1, :cond_5

    .line 39
    .line 40
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 41
    .line 42
    iget v2, v1, Ljd;->d:I

    .line 43
    .line 44
    const/4 v3, -0x1

    .line 45
    if-ne v2, v3, :cond_3

    .line 46
    .line 47
    iget v1, v1, Ljd;->f:I

    .line 48
    .line 49
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 50
    .line 51
    aget-object v2, v2, p1

    .line 52
    .line 53
    invoke-virtual {v2, v1}, Llg;->g(I)I

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    sub-int/2addr v1, v2

    .line 58
    goto :goto_1

    .line 59
    :cond_3
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->b:[Llg;

    .line 60
    .line 61
    aget-object v2, v2, p1

    .line 62
    .line 63
    iget v3, v1, Ljd;->g:I

    .line 64
    .line 65
    invoke-virtual {v2, v3}, Llg;->e(I)I

    .line 66
    .line 67
    .line 68
    move-result v2

    .line 69
    iget v1, v1, Ljd;->g:I

    .line 70
    .line 71
    sub-int v1, v2, v1

    .line 72
    .line 73
    :goto_1
    if-ltz v1, :cond_4

    .line 74
    .line 75
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->L:[I

    .line 76
    .line 77
    aput v1, v2, v0

    .line 78
    .line 79
    add-int/lit8 v0, v0, 0x1

    .line 80
    .line 81
    :cond_4
    add-int/lit8 p1, p1, 0x1

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_5
    iget-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->L:[I

    .line 85
    .line 86
    invoke-static {p1, p2, v0}, Ljava/util/Arrays;->sort([III)V

    .line 87
    .line 88
    .line 89
    :goto_2
    if-ge p2, v0, :cond_6

    .line 90
    .line 91
    iget-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 92
    .line 93
    invoke-virtual {p1, p3}, Ljd;->a(Lkr;)Z

    .line 94
    .line 95
    .line 96
    move-result v1

    .line 97
    if-eqz v1, :cond_6

    .line 98
    .line 99
    iget v1, p1, Ljd;->c:I

    .line 100
    .line 101
    iget-object v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->L:[I

    .line 102
    .line 103
    aget v2, v2, p2

    .line 104
    .line 105
    invoke-virtual {p4, v1, v2}, Liy;->a(II)V

    .line 106
    .line 107
    .line 108
    iget v1, p1, Ljd;->c:I

    .line 109
    .line 110
    iget v2, p1, Ljd;->d:I

    .line 111
    .line 112
    add-int/2addr v1, v2

    .line 113
    iput v1, p1, Ljd;->c:I

    .line 114
    .line 115
    add-int/lit8 p2, p2, 0x1

    .line 116
    .line 117
    goto :goto_2

    .line 118
    :cond_6
    return-void
.end method

.method public final ay(Landroid/support/v7/widget/RecyclerView;I)V
    .locals 1

    .line 1
    new-instance v0, Lkq;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-direct {v0, p1}, Lkq;-><init>(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    iput p2, v0, Lkq;->b:I

    .line 11
    .line 12
    invoke-virtual {p0, v0}, Lkd;->br(Lkq;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final b(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ac(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final bd(I)V
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->Q()Z

    .line 4
    .line 5
    .line 6
    :cond_0
    return-void
.end method

.method public final c(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aa(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final ce(Lkj;Lkr;)I
    .locals 1

    .line 1
    iget p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-ne p1, v0, :cond_0

    .line 5
    .line 6
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 7
    .line 8
    invoke-virtual {p2}, Lkr;->a()I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    invoke-static {p0, p1}, Ljava/lang/Math;->min(II)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, -0x1

    .line 18
    :goto_0
    return p0
.end method

.method public final cf(Lkj;Lkr;)I
    .locals 0

    .line 1
    iget p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 6
    .line 7
    invoke-virtual {p2}, Lkr;->a()I

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    invoke-static {p0, p1}, Ljava/lang/Math;->min(II)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, -0x1

    .line 17
    :goto_0
    return p0
.end method

.method public final cg(Landroid/view/ViewGroup$LayoutParams;)Lke;
    .locals 0

    .line 1
    instance-of p0, p1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lld;

    .line 6
    .line 7
    check-cast p1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 8
    .line 9
    invoke-direct {p0, p1}, Lke;-><init>(Landroid/view/ViewGroup$MarginLayoutParams;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    new-instance p0, Lld;

    .line 14
    .line 15
    invoke-direct {p0, p1}, Lke;-><init>(Landroid/view/ViewGroup$LayoutParams;)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method public final ch(ILkj;Lkr;)Landroid/view/View;
    .locals 7

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bP()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lkd;->aA()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_b

    .line 10
    .line 11
    invoke-direct {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ad(I)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/high16 v2, -0x80000000

    .line 16
    .line 17
    if-eq v0, v2, :cond_b

    .line 18
    .line 19
    const/4 v2, 0x1

    .line 20
    const/4 v3, 0x0

    .line 21
    const/4 v4, -0x1

    .line 22
    if-ne v0, v4, :cond_0

    .line 23
    .line 24
    move v5, v2

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    move v5, v3

    .line 27
    :goto_0
    iget-boolean v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 28
    .line 29
    xor-int/2addr v5, v6

    .line 30
    if-eqz v5, :cond_1

    .line 31
    .line 32
    invoke-virtual {p3}, Lkr;->a()I

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    add-int/2addr v5, v4

    .line 37
    goto :goto_1

    .line 38
    :cond_1
    move v5, v3

    .line 39
    :goto_1
    invoke-virtual {p0, v5}, Lkd;->Z(I)Landroid/view/View;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    if-eqz v6, :cond_2

    .line 44
    .line 45
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->u:Landroid/support/v7/widget/RecyclerView;

    .line 46
    .line 47
    invoke-virtual {p0, v6, v5}, Lkd;->ay(Landroid/support/v7/widget/RecyclerView;I)V

    .line 48
    .line 49
    .line 50
    goto :goto_2

    .line 51
    :cond_2
    iput v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 52
    .line 53
    invoke-virtual {p0, p2, p3}, Lkd;->x(Lkj;Lkr;)V

    .line 54
    .line 55
    .line 56
    :goto_2
    iget-boolean v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 57
    .line 58
    if-ne v0, v4, :cond_5

    .line 59
    .line 60
    if-eqz v5, :cond_3

    .line 61
    .line 62
    invoke-virtual {p0}, Lkd;->aA()I

    .line 63
    .line 64
    .line 65
    move-result v4

    .line 66
    goto :goto_3

    .line 67
    :cond_3
    invoke-virtual {p0}, Lkd;->aA()I

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    add-int/lit8 v3, v0, -0x1

    .line 72
    .line 73
    move v2, v4

    .line 74
    :goto_3
    if-eq v3, v4, :cond_8

    .line 75
    .line 76
    invoke-virtual {p0, v3}, Lkd;->aP(I)Landroid/view/View;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    if-eqz v0, :cond_4

    .line 81
    .line 82
    invoke-virtual {v0}, Landroid/view/View;->hasFocusable()Z

    .line 83
    .line 84
    .line 85
    move-result v5

    .line 86
    if-nez v5, :cond_9

    .line 87
    .line 88
    :cond_4
    add-int/2addr v3, v2

    .line 89
    goto :goto_3

    .line 90
    :cond_5
    if-eqz v5, :cond_6

    .line 91
    .line 92
    invoke-virtual {p0}, Lkd;->aA()I

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    add-int/lit8 v3, v0, -0x1

    .line 97
    .line 98
    move v2, v4

    .line 99
    goto :goto_4

    .line 100
    :cond_6
    invoke-virtual {p0}, Lkd;->aA()I

    .line 101
    .line 102
    .line 103
    move-result v4

    .line 104
    :goto_4
    if-eq v3, v4, :cond_8

    .line 105
    .line 106
    invoke-virtual {p0, v3}, Lkd;->aP(I)Landroid/view/View;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    if-eqz v0, :cond_7

    .line 111
    .line 112
    invoke-virtual {v0}, Landroid/view/View;->hasFocusable()Z

    .line 113
    .line 114
    .line 115
    move-result v5

    .line 116
    if-nez v5, :cond_9

    .line 117
    .line 118
    :cond_7
    add-int/2addr v3, v2

    .line 119
    goto :goto_4

    .line 120
    :cond_8
    move-object v0, v1

    .line 121
    :cond_9
    if-eqz v0, :cond_a

    .line 122
    .line 123
    invoke-virtual {v0}, Landroid/view/View;->hasFocusable()Z

    .line 124
    .line 125
    .line 126
    move-result v2

    .line 127
    if-eqz v2, :cond_a

    .line 128
    .line 129
    move-object v1, v0

    .line 130
    goto :goto_5

    .line 131
    :cond_a
    invoke-direct {p0, v1, p1, p2, p3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->al(Landroid/view/View;ILkj;Lkr;)Landroid/view/View;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    :cond_b
    :goto_5
    return-object v1
.end method

.method public final ci(Landroid/view/View;ILkj;Lkr;)Landroid/view/View;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lkd;->aO(Landroid/view/View;)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    invoke-direct {p0, p1, p2, p3, p4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->al(Landroid/view/View;ILkj;Lkr;)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return-object p0
.end method

.method public final cj(Lkj;Lkr;Lbqr;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Lkd;->cj(Lkj;Lkr;Lbqr;)V

    .line 2
    .line 3
    .line 4
    const-string p0, "android.support.v7.widget.StaggeredGridLayoutManager"

    .line 5
    .line 6
    invoke-virtual {p3, p0}, Lbqr;->q(Ljava/lang/CharSequence;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final ck(Lkj;Lkr;Landroid/view/View;Lbqr;)V
    .locals 2

    .line 1
    invoke-virtual {p3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    instance-of p2, p1, Lld;

    .line 6
    .line 7
    if-nez p2, :cond_0

    .line 8
    .line 9
    invoke-super {p0, p3, p4}, Lkd;->bb(Landroid/view/View;Lbqr;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    check-cast p1, Lld;

    .line 14
    .line 15
    iget p2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 16
    .line 17
    const/4 p3, 0x0

    .line 18
    const/4 v0, 0x1

    .line 19
    const/4 v1, -0x1

    .line 20
    if-nez p2, :cond_2

    .line 21
    .line 22
    invoke-virtual {p1}, Lld;->e()I

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    iget-boolean p1, p1, Lld;->b:Z

    .line 27
    .line 28
    if-eqz p1, :cond_1

    .line 29
    .line 30
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 31
    .line 32
    :cond_1
    invoke-static {p2, v0, v1, v1, p3}, Lcdy;->s(IIIIZ)Lcdy;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-virtual {p4, p0}, Lbqr;->t(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_2
    invoke-virtual {p1}, Lld;->e()I

    .line 41
    .line 42
    .line 43
    move-result p2

    .line 44
    iget-boolean p1, p1, Lld;->b:Z

    .line 45
    .line 46
    if-eqz p1, :cond_3

    .line 47
    .line 48
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 49
    .line 50
    :cond_3
    invoke-static {v1, v1, p2, v0, p3}, Lcdy;->s(IIIIZ)Lcdy;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-virtual {p4, p0}, Lbqr;->t(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    :goto_0
    return-void
.end method

.method public cl(Landroid/support/v7/widget/RecyclerView;)V
    .locals 0

    .line 1
    iget-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->k:Lnu;

    .line 2
    .line 3
    invoke-virtual {p1}, Lnu;->c()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lkd;->bk()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final cm(Landroid/graphics/Rect;II)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lkd;->aJ()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lkd;->aK()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    add-int/2addr v0, v1

    .line 10
    invoke-virtual {p0}, Lkd;->aM()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    invoke-virtual {p0}, Lkd;->aH()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    add-int/2addr v1, v2

    .line 19
    iget v2, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    if-ne v2, v3, :cond_0

    .line 23
    .line 24
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    add-int/2addr p1, v1

    .line 29
    invoke-virtual {p0}, Lkd;->aF()I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    invoke-static {p3, p1, v1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->az(III)I

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    iget p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 38
    .line 39
    iget v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 40
    .line 41
    mul-int/2addr p3, v1

    .line 42
    add-int/2addr p3, v0

    .line 43
    invoke-virtual {p0}, Lkd;->aG()I

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    invoke-static {p2, p3, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->az(III)I

    .line 48
    .line 49
    .line 50
    move-result p2

    .line 51
    goto :goto_0

    .line 52
    :cond_0
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 53
    .line 54
    .line 55
    move-result p1

    .line 56
    add-int/2addr p1, v0

    .line 57
    invoke-virtual {p0}, Lkd;->aG()I

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    invoke-static {p2, p1, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->az(III)I

    .line 62
    .line 63
    .line 64
    move-result p2

    .line 65
    iget p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->m:I

    .line 66
    .line 67
    iget v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 68
    .line 69
    mul-int/2addr p1, v0

    .line 70
    add-int/2addr p1, v1

    .line 71
    invoke-virtual {p0}, Lkd;->aF()I

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    invoke-static {p3, p1, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->az(III)I

    .line 76
    .line 77
    .line 78
    move-result p1

    .line 79
    :goto_0
    invoke-virtual {p0, p2, p1}, Lkd;->bo(II)V

    .line 80
    .line 81
    .line 82
    return-void
.end method

.method public final d(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ac(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method final g()I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0, v1}, Lkd;->aP(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-static {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bz(Landroid/view/View;)I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    :cond_0
    return v1
.end method

.method public final h(ILkj;Lkr;)I
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p(ILkj;Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final i(ILkj;Lkr;)I
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p(ILkj;Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final j()Lke;
    .locals 2

    .line 1
    iget p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->l:I

    .line 2
    .line 3
    const/4 v0, -0x2

    .line 4
    const/4 v1, -0x1

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    new-instance p0, Lld;

    .line 8
    .line 9
    invoke-direct {p0, v0, v1}, Lke;-><init>(II)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    new-instance p0, Lld;

    .line 14
    .line 15
    invoke-direct {p0, v1, v0}, Lke;-><init>(II)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method public final l(Landroid/content/Context;Landroid/util/AttributeSet;)Lke;
    .locals 0

    .line 1
    new-instance p0, Lld;

    .line 2
    .line 3
    invoke-direct {p0, p1, p2}, Lke;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method final m()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    add-int/lit8 v0, v0, -0x1

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lkd;->aP(I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-static {p0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->bz(Landroid/view/View;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0
.end method

.method final p(ILkj;Lkr;)I
    .locals 3

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    if-eqz p1, :cond_2

    .line 9
    .line 10
    invoke-virtual {p0, p1, p3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->K(ILkr;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->n:Ljd;

    .line 14
    .line 15
    invoke-direct {p0, p2, v0, p3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->ag(Lkj;Ljd;Lkr;)I

    .line 16
    .line 17
    .line 18
    move-result p3

    .line 19
    iget v2, v0, Ljd;->b:I

    .line 20
    .line 21
    if-lt v2, p3, :cond_1

    .line 22
    .line 23
    if-gez p1, :cond_0

    .line 24
    .line 25
    neg-int p1, p3

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    move p1, p3

    .line 28
    :cond_1
    :goto_0
    iget-object p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 29
    .line 30
    neg-int v2, p1

    .line 31
    invoke-virtual {p3, v2}, Ljs;->n(I)V

    .line 32
    .line 33
    .line 34
    iget-boolean p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->f:Z

    .line 35
    .line 36
    iput-boolean p3, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->p:Z

    .line 37
    .line 38
    iput v1, v0, Ljd;->b:I

    .line 39
    .line 40
    invoke-direct {p0, p2, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->aw(Lkj;Ljd;)V

    .line 41
    .line 42
    .line 43
    move v1, p1

    .line 44
    :cond_2
    return v1
.end method

.method final q(Z)Landroid/view/View;
    .locals 7

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljs;->j()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 8
    .line 9
    invoke-virtual {v1}, Ljs;->f()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    invoke-virtual {p0}, Lkd;->aA()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    add-int/lit8 v2, v2, -0x1

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    :goto_0
    if-ltz v2, :cond_2

    .line 21
    .line 22
    invoke-virtual {p0, v2}, Lkd;->aP(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    iget-object v5, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 27
    .line 28
    invoke-virtual {v5, v4}, Ljs;->d(Landroid/view/View;)I

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    iget-object v6, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->c:Ljs;

    .line 33
    .line 34
    invoke-virtual {v6, v4}, Ljs;->a(Landroid/view/View;)I

    .line 35
    .line 36
    .line 37
    move-result v6

    .line 38
    if-le v6, v0, :cond_1

    .line 39
    .line 40
    if-ge v5, v1, :cond_1

    .line 41
    .line 42
    if-le v6, v1, :cond_0

    .line 43
    .line 44
    if-eqz p1, :cond_0

    .line 45
    .line 46
    if-nez v3, :cond_1

    .line 47
    .line 48
    move-object v3, v4

    .line 49
    goto :goto_1

    .line 50
    :cond_0
    move-object v3, v4

    .line 51
    goto :goto_2

    .line 52
    :cond_1
    :goto_1
    add-int/lit8 v2, v2, -0x1

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    :goto_2
    return-object v3
.end method

.method public t(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    const/4 p1, 0x1

    .line 2
    invoke-virtual {p0, p2, p3, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public v(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    const/4 p1, 0x2

    .line 2
    invoke-virtual {p0, p2, p3, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public w(Landroid/support/v7/widget/RecyclerView;IILjava/lang/Object;)V
    .locals 0

    .line 1
    const/4 p1, 0x4

    .line 2
    invoke-virtual {p0, p2, p3, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public x(Lkj;Lkr;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, p1, p2, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J(Lkj;Lkr;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public y(Lkr;)V
    .locals 0

    .line 1
    const/4 p1, -0x1

    .line 2
    iput p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->g:I

    .line 3
    .line 4
    const/high16 p1, -0x80000000

    .line 5
    .line 6
    iput p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->h:I

    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    iput-object p1, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->j:Llf;

    .line 10
    .line 11
    iget-object p0, p0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->I:Llc;

    .line 12
    .line 13
    invoke-virtual {p0}, Llc;->a()V

    .line 14
    .line 15
    .line 16
    return-void
.end method
