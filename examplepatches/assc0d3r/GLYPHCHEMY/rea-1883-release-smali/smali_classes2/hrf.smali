.class public final Lhrf;
.super Ljx;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final d:Landroid/content/Context;

.field public final e:Z

.field public final f:Ljava/util/List;

.field public final g:Lhrn;

.field public final h:Lhye;

.field public final i:Lhoz;

.field public final j:Lhyc;

.field public k:Z

.field public l:Ljava/lang/String;

.field public m:Ljava/lang/String;

.field public n:Lhre;

.field public final o:Landroid/support/v7/widget/RecyclerView;

.field public p:Lhre;

.field public q:Z

.field public final r:Z

.field public s:Z

.field public final t:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final u:Lhsa;

.field private v:Lhre;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsItemAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhrf;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lhsa;ZLandroid/support/v7/widget/RecyclerView;Z)V
    .locals 4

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
    iput-object v0, p0, Lhrf;->f:Ljava/util/List;

    .line 10
    .line 11
    new-instance v1, Lhrn;

    .line 12
    .line 13
    new-instance v2, Lhnr;

    .line 14
    .line 15
    const/16 v3, 0x13

    .line 16
    .line 17
    invoke-direct {v2, p0, v3}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    invoke-direct {v1, v2}, Lhrn;-><init>(Ljava/lang/Runnable;)V

    .line 21
    .line 22
    .line 23
    iput-object v1, p0, Lhrf;->g:Lhrn;

    .line 24
    .line 25
    new-instance v2, Lhyc;

    .line 26
    .line 27
    invoke-direct {v2}, Lhyc;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v2, p0, Lhrf;->j:Lhyc;

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    iput-boolean v2, p0, Lhrf;->s:Z

    .line 34
    .line 35
    new-instance v3, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 36
    .line 37
    invoke-direct {v3, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 38
    .line 39
    .line 40
    iput-object v3, p0, Lhrf;->t:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 41
    .line 42
    iput-boolean p5, p0, Lhrf;->r:Z

    .line 43
    .line 44
    iput-object p1, p0, Lhrf;->d:Landroid/content/Context;

    .line 45
    .line 46
    iput-object p2, p0, Lhrf;->u:Lhsa;

    .line 47
    .line 48
    iput-boolean p3, p0, Lhrf;->e:Z

    .line 49
    .line 50
    iput-object p4, p0, Lhrf;->o:Landroid/support/v7/widget/RecyclerView;

    .line 51
    .line 52
    new-instance p2, Lhye;

    .line 53
    .line 54
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-direct {p2, p4, p1}, Lhye;-><init>(Landroid/support/v7/widget/RecyclerView;Lqzm;)V

    .line 59
    .line 60
    .line 61
    iput-object p2, p0, Lhrf;->h:Lhye;

    .line 62
    .line 63
    new-instance p1, Lhoz;

    .line 64
    .line 65
    invoke-direct {p1, p4, v1, v0}, Lhoz;-><init>(Landroid/support/v7/widget/RecyclerView;Lhrn;Ljava/util/List;)V

    .line 66
    .line 67
    .line 68
    iput-object p1, p0, Lhrf;->i:Lhoz;

    .line 69
    .line 70
    return-void
.end method

.method public static final I(Lku;)V
    .locals 1

    .line 1
    instance-of v0, p0, Lhre;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lhre;

    .line 6
    .line 7
    sget v0, Lhre;->G:I

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-virtual {p0, v0}, Lhre;->M(Z)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method private final J(Lhre;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhrf;->C()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    invoke-virtual {p1, v0}, Lhre;->K(Z)V

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lhrf;->n:Lhre;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final A()V
    .locals 4

    .line 1
    iget-object v0, p0, Lhrf;->v:Lhre;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v1, p0, Lhrf;->r:Z

    .line 6
    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lhrf;->d:Landroid/content/Context;

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {v0, v1}, Lhre;->M(Z)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lhrf;->v:Lhre;

    .line 18
    .line 19
    iget-object v0, v0, Lhre;->a:Landroid/view/View;

    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    if-eqz v2, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0}, Lhrf;->gJ()I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    const/4 v3, 0x1

    .line 32
    if-le p0, v3, :cond_0

    .line 33
    .line 34
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    const v3, 0x7f040342

    .line 39
    .line 40
    .line 41
    invoke-static {p0, v3, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    goto :goto_0

    .line 46
    :cond_0
    const/4 p0, -0x1

    .line 47
    :goto_0
    iput p0, v2, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 48
    .line 49
    invoke-virtual {v0, v2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 50
    .line 51
    .line 52
    :cond_1
    return-void
.end method

.method public final B()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhrf;->p:Lhre;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    iput-boolean v1, p0, Lhrf;->q:Z

    .line 7
    .line 8
    iget-boolean v1, v0, Lhre;->D:Z

    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    iget-object v1, v0, Lhre;->u:Lhxx;

    .line 13
    .line 14
    invoke-interface {v1}, Lhxx;->m()V

    .line 15
    .line 16
    .line 17
    :cond_0
    invoke-virtual {v0}, Lhre;->I()V

    .line 18
    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput-object v0, p0, Lhrf;->p:Lhre;

    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final C()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhrf;->n:Lhre;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Lhre;->K(Z)V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lhrf;->n:Lhre;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final D(Lhre;Lhpq;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lhrf;->J(Lhre;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lhrf;->u:Lhsa;

    .line 5
    .line 6
    invoke-virtual {p0, p2}, Lhsa;->g(Lhpq;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method final E(Lhpp;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lhrf;->f:Ljava/util/List;

    .line 4
    .line 5
    new-instance v2, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {v2, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 8
    .line 9
    .line 10
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v3

    .line 14
    if-nez v3, :cond_2

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    move v4, v3

    .line 18
    :goto_0
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 19
    .line 20
    .line 21
    move-result v5

    .line 22
    if-ge v4, v5, :cond_1

    .line 23
    .line 24
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v5

    .line 28
    instance-of v6, v5, Lhpq;

    .line 29
    .line 30
    if-eqz v6, :cond_0

    .line 31
    .line 32
    check-cast v5, Lhpq;

    .line 33
    .line 34
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 35
    .line 36
    .line 37
    iget-object v6, v5, Lhpq;->a:Ljava/lang/String;

    .line 38
    .line 39
    iget-object v7, v5, Lhpq;->b:Lj$/time/Instant;

    .line 40
    .line 41
    iget-object v8, v5, Lhpq;->c:Ljava/lang/String;

    .line 42
    .line 43
    iget-object v9, v5, Lhpq;->d:Lj$/util/Optional;

    .line 44
    .line 45
    iget-object v10, v5, Lhpq;->e:Ljava/lang/CharSequence;

    .line 46
    .line 47
    iget v11, v5, Lhpq;->f:I

    .line 48
    .line 49
    iget-object v12, v5, Lhpq;->g:Lovu;

    .line 50
    .line 51
    iget-object v13, v5, Lhpq;->h:Lovr;

    .line 52
    .line 53
    iget-object v14, v5, Lhpq;->i:Lhpp;

    .line 54
    .line 55
    iget-boolean v15, v5, Lhpq;->j:Z

    .line 56
    .line 57
    move-object/from16 v14, p1

    .line 58
    .line 59
    invoke-static/range {v6 .. v15}, Lfhf;->bQ(Ljava/lang/String;Lj$/time/Instant;Ljava/lang/String;Lj$/util/Optional;Ljava/lang/CharSequence;ILovu;Lovr;Lhpp;Z)Lhpq;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    invoke-interface {v2, v4, v5}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_1
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 70
    .line 71
    .line 72
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 73
    .line 74
    .line 75
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 76
    .line 77
    .line 78
    move-result v1

    .line 79
    invoke-virtual {v0, v3, v1}, Ljx;->gT(II)V

    .line 80
    .line 81
    .line 82
    :cond_2
    return-void
.end method

.method final F(Lhrz;Lovw;Lovu;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lhrf;->B()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lhrf;->f:Ljava/util/List;

    .line 5
    .line 6
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 11
    .line 12
    .line 13
    new-instance v2, Lhqy;

    .line 14
    .line 15
    invoke-direct {v2, p1, p2, p3}, Lhqy;-><init>(Lhrz;Lovw;Lovu;)V

    .line 16
    .line 17
    .line 18
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    const/4 p2, 0x0

    .line 22
    if-nez v1, :cond_0

    .line 23
    .line 24
    invoke-virtual {p0, p2}, Ljx;->gR(I)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-virtual {p0, p2}, Ljx;->gP(I)V

    .line 29
    .line 30
    .line 31
    const/4 p2, 0x1

    .line 32
    if-le v1, p2, :cond_1

    .line 33
    .line 34
    add-int/lit8 v1, v1, -0x1

    .line 35
    .line 36
    invoke-virtual {p0, p2, v1}, Ljx;->gW(II)V

    .line 37
    .line 38
    .line 39
    :cond_1
    :goto_0
    sget-object p2, Lhrz;->a:Lhrz;

    .line 40
    .line 41
    if-ne p1, p2, :cond_2

    .line 42
    .line 43
    iget-object p0, p0, Lhrf;->o:Landroid/support/v7/widget/RecyclerView;

    .line 44
    .line 45
    const/4 p1, 0x4

    .line 46
    invoke-static {p0, p1}, Lhpo;->d(Landroid/view/View;I)V

    .line 47
    .line 48
    .line 49
    :cond_2
    return-void
.end method

.method public final G(Lhqy;Lhre;)V
    .locals 12

    .line 1
    sget v0, Lhre;->G:I

    .line 2
    .line 3
    iget-object v0, p2, Lhre;->F:Lhsl;

    .line 4
    .line 5
    iget-object v1, p1, Lhqy;->b:Lovw;

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    sget-object v1, Lovw;->a:Lovw;

    .line 10
    .line 11
    :cond_0
    iget-object v2, p1, Lhqy;->a:Lhrz;

    .line 12
    .line 13
    invoke-virtual {v2}, Lhrz;->ordinal()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    const/4 v4, 0x0

    .line 18
    const/4 v5, 0x2

    .line 19
    const/16 v6, 0x8

    .line 20
    .line 21
    const/4 v7, 0x0

    .line 22
    if-eqz v3, :cond_3

    .line 23
    .line 24
    const/4 v8, 0x3

    .line 25
    if-ne v3, v8, :cond_3

    .line 26
    .line 27
    iget-object p1, p1, Lhqy;->c:Lovu;

    .line 28
    .line 29
    invoke-static {v1, p1}, Lhqd;->d(Lovw;Lovu;)I

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    invoke-virtual {v1}, Lovw;->ordinal()I

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    if-eq v3, v5, :cond_2

    .line 38
    .line 39
    if-eq v3, v6, :cond_2

    .line 40
    .line 41
    const/16 v8, 0x13

    .line 42
    .line 43
    if-eq v3, v8, :cond_1

    .line 44
    .line 45
    const v3, 0x7f0b03ee

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    const v3, 0x7f0b03c5

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_2
    const v3, 0x7f0b0180

    .line 54
    .line 55
    .line 56
    :goto_0
    sget-object v8, Lovw;->e:Lovw;

    .line 57
    .line 58
    invoke-virtual {v1, v8}, Lovw;->equals(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v8

    .line 62
    sget-object v9, Lovw;->y:Lovw;

    .line 63
    .line 64
    invoke-virtual {v1, v9}, Lovw;->equals(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-eqz v1, :cond_4

    .line 69
    .line 70
    iget-object v1, v0, Lhsl;->e:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast v1, Lhrf;

    .line 73
    .line 74
    iget-object v1, v1, Lhrf;->d:Landroid/content/Context;

    .line 75
    .line 76
    const v9, 0x7f140495

    .line 77
    .line 78
    .line 79
    const/4 v10, -0x1

    .line 80
    const-string v11, "jarvis_error_toast"

    .line 81
    .line 82
    invoke-static {v1, v11, v9, v10, v4}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 83
    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_3
    move p1, v7

    .line 87
    move v3, p1

    .line 88
    move v8, v3

    .line 89
    :cond_4
    :goto_1
    if-nez p1, :cond_6

    .line 90
    .line 91
    if-nez v3, :cond_5

    .line 92
    .line 93
    iget-object p1, v0, Lhsl;->a:Landroid/view/View;

    .line 94
    .line 95
    invoke-virtual {p1, v6}, Landroid/view/View;->setVisibility(I)V

    .line 96
    .line 97
    .line 98
    move p1, v7

    .line 99
    goto :goto_2

    .line 100
    :cond_5
    move p1, v7

    .line 101
    :cond_6
    iget-object v1, v0, Lhsl;->a:Landroid/view/View;

    .line 102
    .line 103
    invoke-virtual {v1, v7}, Landroid/view/View;->setVisibility(I)V

    .line 104
    .line 105
    .line 106
    :goto_2
    if-nez p1, :cond_7

    .line 107
    .line 108
    iget-object p1, v0, Lhsl;->b:Landroid/widget/TextView;

    .line 109
    .line 110
    invoke-virtual {p1, v6}, Landroid/widget/TextView;->setVisibility(I)V

    .line 111
    .line 112
    .line 113
    goto :goto_3

    .line 114
    :cond_7
    iget-object v1, v0, Lhsl;->b:Landroid/widget/TextView;

    .line 115
    .line 116
    invoke-virtual {v1, p1}, Landroid/widget/TextView;->setText(I)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {v1, v5}, Landroid/widget/TextView;->setImportantForAccessibility(I)V

    .line 120
    .line 121
    .line 122
    iget-object p1, v0, Lhsl;->a:Landroid/view/View;

    .line 123
    .line 124
    invoke-virtual {v1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 125
    .line 126
    .line 127
    move-result-object v5

    .line 128
    invoke-static {p1, v5}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v1, v7}, Landroid/widget/TextView;->setVisibility(I)V

    .line 132
    .line 133
    .line 134
    :goto_3
    if-nez v3, :cond_8

    .line 135
    .line 136
    iget-object p1, v0, Lhsl;->c:Landroid/view/ViewGroup;

    .line 137
    .line 138
    invoke-virtual {p1, v6}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 139
    .line 140
    .line 141
    goto :goto_6

    .line 142
    :cond_8
    iget-object p1, v0, Lhsl;->c:Landroid/view/ViewGroup;

    .line 143
    .line 144
    invoke-virtual {p1, v7}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 145
    .line 146
    .line 147
    move v1, v7

    .line 148
    :goto_4
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 149
    .line 150
    .line 151
    move-result v5

    .line 152
    if-ge v1, v5, :cond_a

    .line 153
    .line 154
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 155
    .line 156
    .line 157
    move-result-object v5

    .line 158
    invoke-virtual {v5}, Landroid/view/View;->getId()I

    .line 159
    .line 160
    .line 161
    move-result v9

    .line 162
    if-ne v9, v3, :cond_9

    .line 163
    .line 164
    invoke-virtual {v5, v7}, Landroid/view/View;->setVisibility(I)V

    .line 165
    .line 166
    .line 167
    goto :goto_5

    .line 168
    :cond_9
    invoke-virtual {v5, v6}, Landroid/view/View;->setVisibility(I)V

    .line 169
    .line 170
    .line 171
    :goto_5
    add-int/lit8 v1, v1, 0x1

    .line 172
    .line 173
    goto :goto_4

    .line 174
    :cond_a
    :goto_6
    iget-object p1, v0, Lhsl;->d:Landroid/view/ViewGroup;

    .line 175
    .line 176
    if-eqz p1, :cond_d

    .line 177
    .line 178
    if-eqz v8, :cond_c

    .line 179
    .line 180
    invoke-virtual {p1}, Landroid/view/ViewGroup;->hasOnClickListeners()Z

    .line 181
    .line 182
    .line 183
    move-result v1

    .line 184
    if-nez v1, :cond_b

    .line 185
    .line 186
    new-instance v1, Lgzg;

    .line 187
    .line 188
    const/16 v3, 0x9

    .line 189
    .line 190
    invoke-direct {v1, v0, v3}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 191
    .line 192
    .line 193
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 194
    .line 195
    .line 196
    :cond_b
    invoke-virtual {p1, v7}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 197
    .line 198
    .line 199
    goto :goto_7

    .line 200
    :cond_c
    invoke-virtual {p1, v6}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 201
    .line 202
    .line 203
    :cond_d
    :goto_7
    sget-object p1, Lhrz;->b:Lhrz;

    .line 204
    .line 205
    if-ne v2, p1, :cond_e

    .line 206
    .line 207
    move-object v4, p2

    .line 208
    :cond_e
    iput-object v4, p0, Lhrf;->p:Lhre;

    .line 209
    .line 210
    sget-object p0, Lhrz;->c:Lhrz;

    .line 211
    .line 212
    if-eq v2, p0, :cond_f

    .line 213
    .line 214
    sget-object p0, Lhrz;->e:Lhrz;

    .line 215
    .line 216
    if-eq v2, p0, :cond_f

    .line 217
    .line 218
    const/4 v7, 0x1

    .line 219
    :cond_f
    invoke-virtual {p2, v7}, Lhre;->M(Z)V

    .line 220
    .line 221
    .line 222
    return-void
.end method

.method public final H(Lku;)Z
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lhrf;->f:Ljava/util/List;

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-interface {v2, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    instance-of v4, v1, Lhre;

    .line 13
    .line 14
    if-eqz v4, :cond_8

    .line 15
    .line 16
    move-object v8, v1

    .line 17
    check-cast v8, Lhre;

    .line 18
    .line 19
    if-eqz v2, :cond_8

    .line 20
    .line 21
    iget-object v1, v1, Lku;->a:Landroid/view/View;

    .line 22
    .line 23
    const v4, 0x7f0b2a93

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 27
    .line 28
    .line 29
    move-result-object v9

    .line 30
    const v4, 0x7f0b0433

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 34
    .line 35
    .line 36
    move-result-object v10

    .line 37
    instance-of v1, v2, Lhqy;

    .line 38
    .line 39
    if-eqz v1, :cond_5

    .line 40
    .line 41
    move-object v4, v2

    .line 42
    check-cast v4, Lhqy;

    .line 43
    .line 44
    iget-object v4, v4, Lhqy;->a:Lhrz;

    .line 45
    .line 46
    sget-object v5, Lhrz;->b:Lhrz;

    .line 47
    .line 48
    if-ne v4, v5, :cond_5

    .line 49
    .line 50
    iget-object v1, v8, Lhre;->x:Landroid/view/View;

    .line 51
    .line 52
    const/16 v4, 0x8

    .line 53
    .line 54
    if-eqz v1, :cond_0

    .line 55
    .line 56
    invoke-virtual {v1, v4}, Landroid/view/View;->setVisibility(I)V

    .line 57
    .line 58
    .line 59
    :cond_0
    iget-object v7, v8, Lhre;->a:Landroid/view/View;

    .line 60
    .line 61
    invoke-virtual {v7}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    if-eqz v1, :cond_1

    .line 66
    .line 67
    const/4 v5, -0x1

    .line 68
    iput v5, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 69
    .line 70
    invoke-virtual {v7, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 71
    .line 72
    .line 73
    :cond_1
    iget-object v5, v0, Lhrf;->i:Lhoz;

    .line 74
    .line 75
    new-instance v11, Lhrg;

    .line 76
    .line 77
    const/4 v1, 0x1

    .line 78
    invoke-direct {v11, v0, v2, v8, v1}, Lhrg;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    iget-boolean v2, v5, Lhoz;->e:Z

    .line 82
    .line 83
    if-eqz v2, :cond_4

    .line 84
    .line 85
    sget-object v2, Lhwk;->aj:Lomh;

    .line 86
    .line 87
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    check-cast v2, Ljava/lang/Boolean;

    .line 92
    .line 93
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 94
    .line 95
    .line 96
    move-result v2

    .line 97
    if-eqz v2, :cond_4

    .line 98
    .line 99
    invoke-virtual {v5}, Lhoz;->a()V

    .line 100
    .line 101
    .line 102
    invoke-static {v9, v4}, Lhpo;->d(Landroid/view/View;I)V

    .line 103
    .line 104
    .line 105
    invoke-static {v10, v4}, Lhpo;->d(Landroid/view/View;I)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v7}, Landroid/view/View;->getMeasuredWidth()I

    .line 109
    .line 110
    .line 111
    move-result v2

    .line 112
    invoke-virtual {v7}, Landroid/view/View;->getMeasuredHeight()I

    .line 113
    .line 114
    .line 115
    move-result v4

    .line 116
    invoke-virtual {v7}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 117
    .line 118
    .line 119
    move-result-object v6

    .line 120
    if-nez v6, :cond_2

    .line 121
    .line 122
    const/4 v6, 0x0

    .line 123
    goto :goto_0

    .line 124
    :cond_2
    new-instance v6, Landroid/view/ViewGroup$LayoutParams;

    .line 125
    .line 126
    invoke-virtual {v7}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 127
    .line 128
    .line 129
    move-result-object v12

    .line 130
    invoke-direct {v6, v12}, Landroid/view/ViewGroup$LayoutParams;-><init>(Landroid/view/ViewGroup$LayoutParams;)V

    .line 131
    .line 132
    .line 133
    :goto_0
    invoke-static {v7, v3, v3}, Lhoz;->c(Landroid/view/View;II)V

    .line 134
    .line 135
    .line 136
    new-instance v3, Lbwe;

    .line 137
    .line 138
    sget-object v12, Lhoz;->a:Lbwb;

    .line 139
    .line 140
    invoke-direct {v3, v7, v12}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;)V

    .line 141
    .line 142
    .line 143
    iput-object v3, v5, Lhoz;->g:Lbwe;

    .line 144
    .line 145
    iget-object v3, v5, Lhoz;->g:Lbwe;

    .line 146
    .line 147
    int-to-float v12, v2

    .line 148
    new-instance v13, Lbwf;

    .line 149
    .line 150
    invoke-direct {v13, v12}, Lbwf;-><init>(F)V

    .line 151
    .line 152
    .line 153
    const/high16 v14, 0x42c80000    # 100.0f

    .line 154
    .line 155
    invoke-virtual {v13, v14}, Lbwf;->e(F)V

    .line 156
    .line 157
    .line 158
    const v15, 0x3f333333    # 0.7f

    .line 159
    .line 160
    .line 161
    invoke-virtual {v13, v15}, Lbwf;->c(F)V

    .line 162
    .line 163
    .line 164
    iput-object v13, v3, Lbwe;->t:Lbwf;

    .line 165
    .line 166
    iget-object v3, v5, Lhoz;->g:Lbwe;

    .line 167
    .line 168
    const/4 v13, 0x0

    .line 169
    invoke-virtual {v3, v13}, Lbvz;->o(F)V

    .line 170
    .line 171
    .line 172
    new-instance v3, Lbwe;

    .line 173
    .line 174
    sget-object v1, Lhoz;->b:Lbwb;

    .line 175
    .line 176
    invoke-direct {v3, v7, v1}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;)V

    .line 177
    .line 178
    .line 179
    iput-object v3, v5, Lhoz;->h:Lbwe;

    .line 180
    .line 181
    iget-object v1, v5, Lhoz;->h:Lbwe;

    .line 182
    .line 183
    int-to-float v3, v4

    .line 184
    new-instance v4, Lbwf;

    .line 185
    .line 186
    invoke-direct {v4, v3}, Lbwf;-><init>(F)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v4, v14}, Lbwf;->e(F)V

    .line 190
    .line 191
    .line 192
    invoke-virtual {v4, v15}, Lbwf;->c(F)V

    .line 193
    .line 194
    .line 195
    iput-object v4, v1, Lbwe;->t:Lbwf;

    .line 196
    .line 197
    iget-object v1, v5, Lhoz;->h:Lbwe;

    .line 198
    .line 199
    invoke-virtual {v1, v13}, Lbvz;->o(F)V

    .line 200
    .line 201
    .line 202
    new-instance v1, Lbwe;

    .line 203
    .line 204
    sget-object v4, Lbvz;->a:Lbvy;

    .line 205
    .line 206
    invoke-direct {v1, v7, v4}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;)V

    .line 207
    .line 208
    .line 209
    iput-object v1, v5, Lhoz;->i:Lbwe;

    .line 210
    .line 211
    iget-object v1, v5, Lhoz;->i:Lbwe;

    .line 212
    .line 213
    new-instance v4, Lbwf;

    .line 214
    .line 215
    invoke-direct {v4, v13}, Lbwf;-><init>(F)V

    .line 216
    .line 217
    .line 218
    invoke-virtual {v4, v14}, Lbwf;->e(F)V

    .line 219
    .line 220
    .line 221
    invoke-virtual {v4, v15}, Lbwf;->c(F)V

    .line 222
    .line 223
    .line 224
    iput-object v4, v1, Lbwe;->t:Lbwf;

    .line 225
    .line 226
    iget-object v1, v5, Lhoz;->i:Lbwe;

    .line 227
    .line 228
    const/high16 v4, 0x40000000    # 2.0f

    .line 229
    .line 230
    div-float v4, v12, v4

    .line 231
    .line 232
    invoke-virtual {v1, v4}, Lbvz;->o(F)V

    .line 233
    .line 234
    .line 235
    iget-boolean v1, v8, Lhre;->D:Z

    .line 236
    .line 237
    if-eqz v1, :cond_3

    .line 238
    .line 239
    iget-object v1, v8, Lhre;->u:Lhxx;

    .line 240
    .line 241
    invoke-interface {v1}, Lhxx;->l()V

    .line 242
    .line 243
    .line 244
    :cond_3
    iget-object v1, v5, Lhoz;->g:Lbwe;

    .line 245
    .line 246
    new-instance v4, Lhov;

    .line 247
    .line 248
    invoke-direct/range {v4 .. v11}, Lhov;-><init>(Lhoz;Landroid/view/ViewGroup$LayoutParams;Landroid/view/View;Lhre;Landroid/view/View;Landroid/view/View;Ljava/lang/Runnable;)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v1, v4}, Lbvz;->l(Lbvw;)V

    .line 252
    .line 253
    .line 254
    iget-object v1, v5, Lhoz;->g:Lbwe;

    .line 255
    .line 256
    new-instance v4, Lhow;

    .line 257
    .line 258
    invoke-direct {v4, v5, v2}, Lhow;-><init>(Lhoz;I)V

    .line 259
    .line 260
    .line 261
    invoke-virtual {v1, v4}, Lbvz;->m(Lbvx;)V

    .line 262
    .line 263
    .line 264
    iget-object v1, v5, Lhoz;->i:Lbwe;

    .line 265
    .line 266
    invoke-virtual {v1, v13}, Lbwe;->p(F)V

    .line 267
    .line 268
    .line 269
    iget-object v1, v5, Lhoz;->g:Lbwe;

    .line 270
    .line 271
    invoke-virtual {v1, v12}, Lbwe;->p(F)V

    .line 272
    .line 273
    .line 274
    iget-object v1, v5, Lhoz;->h:Lbwe;

    .line 275
    .line 276
    invoke-virtual {v1, v3}, Lbwe;->p(F)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {v5}, Lhoz;->g()V

    .line 280
    .line 281
    .line 282
    const/4 v3, 0x1

    .line 283
    goto :goto_1

    .line 284
    :cond_4
    invoke-virtual {v5, v8, v9, v10, v11}, Lhoz;->b(Lhre;Landroid/view/View;Landroid/view/View;Ljava/lang/Runnable;)V

    .line 285
    .line 286
    .line 287
    :goto_1
    iget-boolean v1, v8, Lhre;->D:Z

    .line 288
    .line 289
    if-eqz v1, :cond_8

    .line 290
    .line 291
    iput-object v8, v0, Lhrf;->p:Lhre;

    .line 292
    .line 293
    goto :goto_2

    .line 294
    :cond_5
    iget-object v4, v0, Lhrf;->t:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 295
    .line 296
    invoke-virtual {v4, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 297
    .line 298
    .line 299
    iget-object v4, v0, Lhrf;->i:Lhoz;

    .line 300
    .line 301
    new-instance v5, Lfeu;

    .line 302
    .line 303
    const/16 v6, 0x14

    .line 304
    .line 305
    invoke-direct {v5, v0, v2, v8, v6}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v4, v8, v9, v10, v5}, Lhoz;->b(Lhre;Landroid/view/View;Landroid/view/View;Ljava/lang/Runnable;)V

    .line 309
    .line 310
    .line 311
    if-nez v1, :cond_8

    .line 312
    .line 313
    iget-object v1, v0, Lhrf;->g:Lhrn;

    .line 314
    .line 315
    iget-object v2, v1, Lhrn;->c:Landroid/animation/ValueAnimator;

    .line 316
    .line 317
    if-eqz v2, :cond_6

    .line 318
    .line 319
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->isRunning()Z

    .line 320
    .line 321
    .line 322
    move-result v2

    .line 323
    if-nez v2, :cond_8

    .line 324
    .line 325
    :cond_6
    iget-object v1, v1, Lhrn;->b:Landroid/animation/ValueAnimator;

    .line 326
    .line 327
    if-eqz v1, :cond_7

    .line 328
    .line 329
    invoke-virtual {v1}, Landroid/animation/ValueAnimator;->isRunning()Z

    .line 330
    .line 331
    .line 332
    move-result v1

    .line 333
    if-nez v1, :cond_8

    .line 334
    .line 335
    :cond_7
    invoke-virtual {v0}, Lhrf;->A()V

    .line 336
    .line 337
    .line 338
    :cond_8
    :goto_2
    return v3
.end method

.method public final b(I)I
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    const/4 p0, 0x0

    .line 6
    :goto_0
    return p0
.end method

.method public final d(Landroid/view/ViewGroup;I)Lku;
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x1

    .line 3
    if-ne p2, v1, :cond_0

    .line 4
    .line 5
    move v2, v1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    move v2, v0

    .line 8
    :goto_0
    if-eqz v2, :cond_2

    .line 9
    .line 10
    iget-object v3, p0, Lhrf;->v:Lhre;

    .line 11
    .line 12
    if-eqz v3, :cond_2

    .line 13
    .line 14
    iget-boolean v2, v3, Lhre;->D:Z

    .line 15
    .line 16
    if-eq v2, v1, :cond_1

    .line 17
    .line 18
    move v2, v1

    .line 19
    goto :goto_1

    .line 20
    :cond_1
    iget-object p0, p0, Lhrf;->i:Lhoz;

    .line 21
    .line 22
    iput-boolean v0, p0, Lhoz;->f:Z

    .line 23
    .line 24
    goto :goto_3

    .line 25
    :cond_2
    :goto_1
    if-eqz v2, :cond_3

    .line 26
    .line 27
    const v3, 0x7f0e084a

    .line 28
    .line 29
    .line 30
    goto :goto_2

    .line 31
    :cond_3
    invoke-virtual {p0}, Lhrf;->gJ()I

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    const v4, 0x7f0e0846

    .line 36
    .line 37
    .line 38
    if-le v3, v1, :cond_4

    .line 39
    .line 40
    iget-boolean v3, p0, Lhrf;->r:Z

    .line 41
    .line 42
    if-eqz v3, :cond_4

    .line 43
    .line 44
    const v3, 0x7f0e0848

    .line 45
    .line 46
    .line 47
    goto :goto_2

    .line 48
    :cond_4
    move v3, v4

    .line 49
    :goto_2
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    invoke-static {v4}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    invoke-virtual {v4, v3, p1, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    iget-boolean v3, p0, Lhrf;->r:Z

    .line 62
    .line 63
    if-eqz v3, :cond_5

    .line 64
    .line 65
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    if-eqz v3, :cond_5

    .line 70
    .line 71
    const/4 v4, -0x1

    .line 72
    iput v4, v3, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 73
    .line 74
    invoke-virtual {p1, v3}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 75
    .line 76
    .line 77
    :cond_5
    new-instance v3, Lhre;

    .line 78
    .line 79
    invoke-direct {v3, p0, p1}, Lhre;-><init>(Lhrf;Landroid/view/View;)V

    .line 80
    .line 81
    .line 82
    iput-boolean v2, v3, Lhre;->D:Z

    .line 83
    .line 84
    if-ne p2, v1, :cond_6

    .line 85
    .line 86
    iget-object p1, p0, Lhrf;->i:Lhoz;

    .line 87
    .line 88
    iput-boolean v0, p1, Lhoz;->f:Z

    .line 89
    .line 90
    iput-object v3, p0, Lhrf;->v:Lhre;

    .line 91
    .line 92
    :cond_6
    :goto_3
    return-object v3
.end method

.method public final gJ()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhrf;->f:Ljava/util/List;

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

.method public final gX(Lku;)V
    .locals 8

    .line 1
    sget-object v0, Lhwk;->ab:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lhrf;->h:Lhye;

    .line 17
    .line 18
    iget-object v2, v0, Lhye;->b:Lqzm;

    .line 19
    .line 20
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    const-wide v4, 0x7fffffffffffffffL

    .line 25
    .line 26
    .line 27
    .line 28
    .line 29
    const-string v6, "writing_tools_scroll_hint_last_shown_timestamp"

    .line 30
    .line 31
    invoke-virtual {v2, v6, v4, v5}, Lcgm;->c(Ljava/lang/String;J)J

    .line 32
    .line 33
    .line 34
    move-result-wide v4

    .line 35
    invoke-virtual {v3, v4, v5}, Lj$/time/Instant;->minusMillis(J)Lj$/time/Instant;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 40
    .line 41
    .line 42
    move-result-wide v3

    .line 43
    sget-object v5, Ljava/util/concurrent/TimeUnit;->DAYS:Ljava/util/concurrent/TimeUnit;

    .line 44
    .line 45
    iget-boolean v5, v0, Lhye;->e:Z

    .line 46
    .line 47
    if-nez v5, :cond_1

    .line 48
    .line 49
    const-string v5, "has_user_swiped_writing_tools_suggestions"

    .line 50
    .line 51
    invoke-virtual {v2, v5, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 52
    .line 53
    .line 54
    move-result v5

    .line 55
    if-nez v5, :cond_1

    .line 56
    .line 57
    const-string v5, "writing_tools_scroll_hint_anim_shown_times"

    .line 58
    .line 59
    invoke-virtual {v2, v5, v1}, Lcgm;->b(Ljava/lang/String;I)I

    .line 60
    .line 61
    .line 62
    move-result v6

    .line 63
    const/4 v7, 0x4

    .line 64
    if-ge v6, v7, :cond_1

    .line 65
    .line 66
    invoke-virtual {v2, v5, v1}, Lcgm;->b(Ljava/lang/String;I)I

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    const/4 v5, 0x3

    .line 71
    if-ne v2, v5, :cond_0

    .line 72
    .line 73
    const-wide/32 v5, 0x240c8400

    .line 74
    .line 75
    .line 76
    cmp-long v2, v3, v5

    .line 77
    .line 78
    if-lez v2, :cond_1

    .line 79
    .line 80
    :cond_0
    invoke-virtual {p1}, Lku;->b()I

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    const/4 v3, 0x1

    .line 85
    if-ne v2, v3, :cond_1

    .line 86
    .line 87
    iput v1, v0, Lhye;->d:I

    .line 88
    .line 89
    const/16 v2, 0x1388

    .line 90
    .line 91
    invoke-virtual {v0, v2}, Lhye;->b(I)V

    .line 92
    .line 93
    .line 94
    :cond_1
    instance-of v0, p1, Lhre;

    .line 95
    .line 96
    if-eqz v0, :cond_3

    .line 97
    .line 98
    iget-object v0, p0, Lhrf;->f:Ljava/util/List;

    .line 99
    .line 100
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    instance-of v1, v0, Lhpq;

    .line 105
    .line 106
    if-eqz v1, :cond_2

    .line 107
    .line 108
    iget-object p0, p0, Lhrf;->i:Lhoz;

    .line 109
    .line 110
    invoke-virtual {p0}, Lhoz;->g()V

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_2
    instance-of v1, v0, Lhqy;

    .line 115
    .line 116
    if-eqz v1, :cond_3

    .line 117
    .line 118
    check-cast v0, Lhqy;

    .line 119
    .line 120
    iget-object v0, v0, Lhqy;->a:Lhrz;

    .line 121
    .line 122
    sget-object v1, Lhrz;->d:Lhrz;

    .line 123
    .line 124
    if-ne v0, v1, :cond_3

    .line 125
    .line 126
    invoke-virtual {p0, p1}, Lhrf;->H(Lku;)Z

    .line 127
    .line 128
    .line 129
    :cond_3
    :goto_0
    return-void
.end method

.method public final p(Lku;I)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v0, Lhrf;->f:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v4

    .line 13
    instance-of v5, v1, Lhre;

    .line 14
    .line 15
    if-eqz v5, :cond_9

    .line 16
    .line 17
    check-cast v1, Lhre;

    .line 18
    .line 19
    if-eqz v4, :cond_9

    .line 20
    .line 21
    iget-object v5, v1, Lhre;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 22
    .line 23
    const/4 v6, 0x0

    .line 24
    iput-object v6, v5, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->h:Ljava/lang/Runnable;

    .line 25
    .line 26
    instance-of v6, v4, Lhpq;

    .line 27
    .line 28
    if-eqz v6, :cond_3

    .line 29
    .line 30
    check-cast v4, Lhpq;

    .line 31
    .line 32
    iget-object v15, v4, Lhpq;->g:Lovu;

    .line 33
    .line 34
    sget-object v6, Lovu;->e:Lovu;

    .line 35
    .line 36
    invoke-virtual {v15, v6}, Lovu;->equals(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v6

    .line 40
    if-eqz v6, :cond_1

    .line 41
    .line 42
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 43
    .line 44
    .line 45
    iget-object v9, v4, Lhpq;->a:Ljava/lang/String;

    .line 46
    .line 47
    iget-object v10, v4, Lhpq;->b:Lj$/time/Instant;

    .line 48
    .line 49
    iget-object v11, v4, Lhpq;->c:Ljava/lang/String;

    .line 50
    .line 51
    iget-object v12, v4, Lhpq;->d:Lj$/util/Optional;

    .line 52
    .line 53
    iget v14, v4, Lhpq;->f:I

    .line 54
    .line 55
    iget-object v6, v4, Lhpq;->h:Lovr;

    .line 56
    .line 57
    iget-object v13, v4, Lhpq;->i:Lhpp;

    .line 58
    .line 59
    iget-boolean v7, v4, Lhpq;->j:Z

    .line 60
    .line 61
    iget v8, v1, Lhre;->B:I

    .line 62
    .line 63
    move-object/from16 v16, v6

    .line 64
    .line 65
    iget-object v6, v0, Lhrf;->l:Ljava/lang/String;

    .line 66
    .line 67
    move/from16 v18, v7

    .line 68
    .line 69
    if-eqz v6, :cond_0

    .line 70
    .line 71
    iget-object v7, v0, Lhrf;->u:Lhsa;

    .line 72
    .line 73
    iget-object v7, v7, Lhsa;->b:Lhwf;

    .line 74
    .line 75
    if-eqz v7, :cond_0

    .line 76
    .line 77
    invoke-interface {v7, v6, v11, v8}, Lhwf;->u(Ljava/lang/CharSequence;Ljava/lang/CharSequence;I)Landroid/text/Spannable;

    .line 78
    .line 79
    .line 80
    move-result-object v6

    .line 81
    move-object/from16 v17, v13

    .line 82
    .line 83
    move-object v13, v6

    .line 84
    goto :goto_0

    .line 85
    :cond_0
    move-object/from16 v17, v13

    .line 86
    .line 87
    move-object v13, v11

    .line 88
    :goto_0
    invoke-static/range {v9 .. v18}, Lfhf;->bQ(Ljava/lang/String;Lj$/time/Instant;Ljava/lang/String;Lj$/util/Optional;Ljava/lang/CharSequence;ILovu;Lovr;Lhpp;Z)Lhpq;

    .line 89
    .line 90
    .line 91
    move-result-object v6

    .line 92
    invoke-interface {v3, v2, v6}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    iget-object v3, v1, Lhre;->u:Lhxx;

    .line 96
    .line 97
    iget-object v7, v6, Lhpq;->e:Ljava/lang/CharSequence;

    .line 98
    .line 99
    invoke-interface {v3, v7}, Lhxx;->n(Ljava/lang/CharSequence;)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v1, v6, v2}, Lhre;->G(Lhpq;I)V

    .line 103
    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_1
    iget-object v3, v1, Lhre;->u:Lhxx;

    .line 107
    .line 108
    iget-object v6, v4, Lhpq;->c:Ljava/lang/String;

    .line 109
    .line 110
    invoke-interface {v3, v6}, Lhxx;->n(Ljava/lang/CharSequence;)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v1, v4, v2}, Lhre;->G(Lhpq;I)V

    .line 114
    .line 115
    .line 116
    :goto_1
    iget-object v3, v4, Lhpq;->c:Ljava/lang/String;

    .line 117
    .line 118
    iget-object v4, v0, Lhrf;->m:Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 121
    .line 122
    .line 123
    move-result v3

    .line 124
    if-eqz v3, :cond_2

    .line 125
    .line 126
    invoke-direct {v0, v1}, Lhrf;->J(Lhre;)V

    .line 127
    .line 128
    .line 129
    :cond_2
    const/4 v3, 0x0

    .line 130
    invoke-virtual {v5, v3, v3}, Landroidx/core/widget/NestedScrollView;->scrollTo(II)V

    .line 131
    .line 132
    .line 133
    new-instance v4, Lhnr;

    .line 134
    .line 135
    const/16 v6, 0x14

    .line 136
    .line 137
    invoke-direct {v4, v1, v6}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 138
    .line 139
    .line 140
    iput-object v4, v5, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->h:Ljava/lang/Runnable;

    .line 141
    .line 142
    if-nez v2, :cond_4

    .line 143
    .line 144
    iget-boolean v2, v0, Lhrf;->k:Z

    .line 145
    .line 146
    if-nez v2, :cond_5

    .line 147
    .line 148
    invoke-virtual {v0, v3}, Lhrf;->z(I)V

    .line 149
    .line 150
    .line 151
    const/4 v2, 0x1

    .line 152
    iput-boolean v2, v0, Lhrf;->k:Z

    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_3
    const/4 v3, 0x0

    .line 156
    invoke-static {v5, v3}, Lhpo;->d(Landroid/view/View;I)V

    .line 157
    .line 158
    .line 159
    iget-object v3, v1, Lhre;->v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 160
    .line 161
    const/16 v4, 0x8

    .line 162
    .line 163
    invoke-static {v3, v4}, Lhpo;->d(Landroid/view/View;I)V

    .line 164
    .line 165
    .line 166
    :cond_4
    move v3, v2

    .line 167
    :cond_5
    :goto_2
    iget-boolean v2, v0, Lhrf;->r:Z

    .line 168
    .line 169
    if-nez v2, :cond_7

    .line 170
    .line 171
    iget-object v4, v1, Lhre;->a:Landroid/view/View;

    .line 172
    .line 173
    iget-object v5, v0, Lhrf;->o:Landroid/support/v7/widget/RecyclerView;

    .line 174
    .line 175
    invoke-virtual {v5}, Landroid/support/v7/widget/RecyclerView;->getMeasuredWidth()I

    .line 176
    .line 177
    .line 178
    move-result v5

    .line 179
    invoke-virtual {v4}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 180
    .line 181
    .line 182
    move-result-object v6

    .line 183
    const v7, 0x7f04033a

    .line 184
    .line 185
    .line 186
    const/4 v8, 0x0

    .line 187
    invoke-static {v6, v7, v8}, Lslw;->g(Landroid/content/Context;II)I

    .line 188
    .line 189
    .line 190
    move-result v6

    .line 191
    invoke-virtual {v4}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 192
    .line 193
    .line 194
    move-result-object v7

    .line 195
    const v9, 0x7f040357

    .line 196
    .line 197
    .line 198
    invoke-static {v7, v9, v8}, Lslw;->g(Landroid/content/Context;II)I

    .line 199
    .line 200
    .line 201
    move-result v7

    .line 202
    invoke-virtual {v4}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 203
    .line 204
    .line 205
    move-result-object v8

    .line 206
    if-eqz v8, :cond_6

    .line 207
    .line 208
    shl-int/lit8 v9, v7, 0x1

    .line 209
    .line 210
    sub-int/2addr v5, v9

    .line 211
    iput v5, v8, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 212
    .line 213
    invoke-virtual {v4, v8}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 214
    .line 215
    .line 216
    :cond_6
    invoke-static {v4, v3, v6, v7}, Lhpo;->f(Landroid/view/View;III)V

    .line 217
    .line 218
    .line 219
    invoke-virtual {v0}, Lhrf;->gJ()I

    .line 220
    .line 221
    .line 222
    move-result v5

    .line 223
    invoke-static {v4, v3, v5, v7}, Lhpo;->e(Landroid/view/View;III)V

    .line 224
    .line 225
    .line 226
    :cond_7
    invoke-virtual {v0}, Lhrf;->gJ()I

    .line 227
    .line 228
    .line 229
    move-result v3

    .line 230
    const/4 v4, 0x1

    .line 231
    if-gt v3, v4, :cond_9

    .line 232
    .line 233
    iget-object v0, v0, Lhrf;->v:Lhre;

    .line 234
    .line 235
    if-eqz v0, :cond_9

    .line 236
    .line 237
    if-eqz v2, :cond_9

    .line 238
    .line 239
    iget-object v0, v0, Lhre;->a:Landroid/view/View;

    .line 240
    .line 241
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 242
    .line 243
    .line 244
    move-result-object v2

    .line 245
    if-eqz v2, :cond_8

    .line 246
    .line 247
    const/4 v3, -0x1

    .line 248
    iput v3, v2, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 249
    .line 250
    invoke-virtual {v0, v2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 251
    .line 252
    .line 253
    :cond_8
    const/4 v3, 0x0

    .line 254
    invoke-virtual {v1, v3}, Lhre;->M(Z)V

    .line 255
    .line 256
    .line 257
    :cond_9
    return-void
.end method

.method public final r(Landroid/support/v7/widget/RecyclerView;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhrf;->h:Lhye;

    .line 2
    .line 3
    invoke-virtual {v0}, Lhye;->a()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lhrf;->g:Lhrn;

    .line 7
    .line 8
    invoke-virtual {v0, p1}, Lhrn;->b(Landroid/view/View;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lhrn;->a(Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    iput-boolean p1, p0, Lhrf;->s:Z

    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    iput-object p1, p0, Lhrf;->v:Lhre;

    .line 19
    .line 20
    iput-object p1, p0, Lhrf;->p:Lhre;

    .line 21
    .line 22
    return-void
.end method

.method public final u(Lku;)V
    .locals 1

    .line 1
    instance-of p0, p1, Lhre;

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    check-cast p1, Lhre;

    .line 6
    .line 7
    iget-object p0, p1, Lhre;->s:Landroid/view/View;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p1, Lhre;->u:Lhxx;

    .line 14
    .line 15
    invoke-interface {p0, v0}, Lhxx;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p1, Lhre;->v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 19
    .line 20
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;->c()V

    .line 21
    .line 22
    .line 23
    iget-object p0, p1, Lhre;->w:Lcom/google/android/material/button/MaterialButton;

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p1, Lhre;->y:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 29
    .line 30
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p1, Lhre;->z:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 34
    .line 35
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 36
    .line 37
    .line 38
    iget-object p0, p1, Lhre;->x:Landroid/view/View;

    .line 39
    .line 40
    if-eqz p0, :cond_0

    .line 41
    .line 42
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    iget-object p0, p1, Lhre;->F:Lhsl;

    .line 46
    .line 47
    iget-object p0, p0, Lhsl;->d:Landroid/view/ViewGroup;

    .line 48
    .line 49
    if-eqz p0, :cond_1

    .line 50
    .line 51
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 52
    .line 53
    .line 54
    :cond_1
    iget-object p0, p1, Lhre;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 55
    .line 56
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;->h:Ljava/lang/Runnable;

    .line 57
    .line 58
    :cond_2
    return-void
.end method

.method public final y(I)Lhpq;
    .locals 1

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lhrf;->f:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-ge p1, v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    instance-of p1, p0, Lhpq;

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    check-cast p0, Lhpq;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x0

    .line 23
    :goto_0
    return-object p0
.end method

.method public final z(I)V
    .locals 5

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lhrf;->f:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-le v1, p1, :cond_0

    .line 10
    .line 11
    invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    instance-of v1, v0, Lhpq;

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    check-cast v0, Lhpq;

    .line 20
    .line 21
    iget-object p0, p0, Lhrf;->u:Lhsa;

    .line 22
    .line 23
    iget-object v1, v0, Lhpq;->g:Lovu;

    .line 24
    .line 25
    iget-object p0, p0, Lhsa;->p:Lqhw;

    .line 26
    .line 27
    sget-object v2, Lhxj;->k:Lhxj;

    .line 28
    .line 29
    iget v0, v0, Lhpq;->f:I

    .line 30
    .line 31
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    const/4 v3, 0x3

    .line 36
    new-array v3, v3, [Ljava/lang/Object;

    .line 37
    .line 38
    const/4 v4, 0x1

    .line 39
    aput-object v0, v3, v4

    .line 40
    .line 41
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    const/4 v0, 0x0

    .line 46
    aput-object v1, v3, v0

    .line 47
    .line 48
    const/4 v0, 0x2

    .line 49
    aput-object p1, v3, v0

    .line 50
    .line 51
    invoke-interface {p0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    sget-object p0, Lhrf;->a:Lxhg;

    .line 56
    .line 57
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const/16 v0, 0xd4

    .line 64
    .line 65
    const-string v1, "WritingToolsItemAdapter.java"

    .line 66
    .line 67
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsItemAdapter"

    .line 68
    .line 69
    const-string v3, "logItemDisplayed"

    .line 70
    .line 71
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    check-cast p0, Lxhd;

    .line 76
    .line 77
    const-string v0, "Failed to log item: %d"

    .line 78
    .line 79
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 80
    .line 81
    .line 82
    :goto_0
    return-void
.end method
