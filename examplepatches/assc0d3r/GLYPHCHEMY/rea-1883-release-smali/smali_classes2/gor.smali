.class public final Lgor;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final d:Lxhg;


# instance fields
.field public final a:Ljava/util/function/BiConsumer;

.field public final b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

.field public c:I

.field private final e:Landroid/content/Context;

.field private final f:Landroid/view/LayoutInflater;

.field private final g:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field private final h:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;

.field private final i:Lgop;

.field private j:Lreh;

.field private k:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgor;->d:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;Ljava/util/function/BiConsumer;Lgop;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lgor;->c:I

    .line 6
    .line 7
    sget-object v0, Lxed;->a:Lwyx;

    .line 8
    .line 9
    iput-object v0, p0, Lgor;->k:Lwyx;

    .line 10
    .line 11
    iput-object p1, p0, Lgor;->e:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p4, p0, Lgor;->i:Lgop;

    .line 14
    .line 15
    iget p4, p4, Lgop;->c:I

    .line 16
    .line 17
    if-eqz p4, :cond_0

    .line 18
    .line 19
    new-instance v0, Landroid/view/ContextThemeWrapper;

    .line 20
    .line 21
    invoke-direct {v0, p1, p4}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 22
    .line 23
    .line 24
    move-object p1, v0

    .line 25
    :cond_0
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    iput-object p1, p0, Lgor;->f:Landroid/view/LayoutInflater;

    .line 30
    .line 31
    iput-object p2, p0, Lgor;->b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 32
    .line 33
    iget-object p4, p2, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->k:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 34
    .line 35
    iput-object p4, p0, Lgor;->g:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 36
    .line 37
    iget-object p2, p2, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->j:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;

    .line 38
    .line 39
    iput-object p2, p0, Lgor;->h:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;

    .line 40
    .line 41
    iput-object p1, p2, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;->a:Landroid/view/LayoutInflater;

    .line 42
    .line 43
    iput-object p3, p0, Lgor;->a:Ljava/util/function/BiConsumer;

    .line 44
    .line 45
    return-void
.end method

.method private final h()Lreh;
    .locals 7

    .line 1
    iget-object v0, p0, Lgor;->j:Lreh;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lgor;->e:Landroid/content/Context;

    .line 6
    .line 7
    new-instance v1, Lwza;

    .line 8
    .line 9
    const/4 v2, 0x4

    .line 10
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 11
    .line 12
    .line 13
    new-instance v2, Lfgf;

    .line 14
    .line 15
    const/16 v3, 0x11

    .line 16
    .line 17
    invoke-direct {v2, p0, v3}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    new-instance v3, Lgoq;

    .line 21
    .line 22
    const/4 v4, 0x0

    .line 23
    invoke-direct {v3, p0, v4}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    new-instance v4, Lpqu;

    .line 27
    .line 28
    invoke-direct {v4}, Lpqu;-><init>()V

    .line 29
    .line 30
    .line 31
    sget-object v5, Lgoy;->a:Lgoy;

    .line 32
    .line 33
    invoke-static {v5}, Lgqi;->b(Lgoy;)I

    .line 34
    .line 35
    .line 36
    move-result v5

    .line 37
    new-instance v6, Lgpa;

    .line 38
    .line 39
    invoke-direct {v6, v2, v3}, Lgpa;-><init>(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v4, v5, v6}, Lpqu;->f(ILwqz;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v4}, Lpqu;->b()Lrfc;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    const-class v3, Lgox;

    .line 50
    .line 51
    invoke-virtual {v1, v3, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    new-instance v2, Lfgf;

    .line 55
    .line 56
    const/16 v3, 0x12

    .line 57
    .line 58
    invoke-direct {v2, p0, v3}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    new-instance v3, Lgoq;

    .line 62
    .line 63
    const/4 v4, 0x2

    .line 64
    invoke-direct {v3, p0, v4}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    invoke-static {v2, v3}, Lgqi;->g(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;)Lrfc;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    const-class v3, Lgow;

    .line 72
    .line 73
    invoke-virtual {v1, v3, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    new-instance v2, Lfgf;

    .line 77
    .line 78
    const/16 v3, 0x13

    .line 79
    .line 80
    invoke-direct {v2, p0, v3}, Lfgf;-><init>(Ljava/lang/Object;I)V

    .line 81
    .line 82
    .line 83
    new-instance v3, Lgoq;

    .line 84
    .line 85
    const/4 v4, 0x3

    .line 86
    invoke-direct {v3, p0, v4}, Lgoq;-><init>(Ljava/lang/Object;I)V

    .line 87
    .line 88
    .line 89
    invoke-static {v2, v3}, Lgqi;->g(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;)Lrfc;

    .line 90
    .line 91
    .line 92
    move-result-object v2

    .line 93
    const-class v3, Lgou;

    .line 94
    .line 95
    invoke-virtual {v1, v3, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    const/4 v2, 0x0

    .line 99
    invoke-static {v1, v0, v2}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    iput-object v0, p0, Lgor;->j:Lreh;

    .line 104
    .line 105
    :cond_0
    return-object v0
.end method


# virtual methods
.method public final a()V
    .locals 6

    .line 1
    new-instance v0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lgor;->g:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->ii()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    sget-object v0, Lgor;->d:Lxhg;

    .line 19
    .line 20
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lxhd;

    .line 25
    .line 26
    const/16 v2, 0x49

    .line 27
    .line 28
    const-string v3, "ExpandableHeaderController.java"

    .line 29
    .line 30
    const-string v4, "com/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderController"

    .line 31
    .line 32
    const-string v5, "init"

    .line 33
    .line 34
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lxhd;

    .line 39
    .line 40
    const-string v2, "Item decoration count is not zero"

    .line 41
    .line 42
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-static {v1}, Lrev;->a(Landroid/support/v7/widget/RecyclerView;)V

    .line 46
    .line 47
    .line 48
    :cond_0
    iget-object v0, p0, Lgor;->i:Lgop;

    .line 49
    .line 50
    iget-boolean v2, v0, Lgop;->d:Z

    .line 51
    .line 52
    if-eqz v2, :cond_1

    .line 53
    .line 54
    iget-object v2, p0, Lgor;->e:Landroid/content/Context;

    .line 55
    .line 56
    new-instance v3, Lgos;

    .line 57
    .line 58
    invoke-direct {v3, v2}, Lgos;-><init>(Landroid/content/Context;)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v1, v3}, Landroid/support/v7/widget/RecyclerView;->aG(Ljz;)V

    .line 62
    .line 63
    .line 64
    :cond_1
    iget-object p0, p0, Lgor;->b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 65
    .line 66
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->c(Lgop;)V

    .line 67
    .line 68
    .line 69
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lgor;->c()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lgor;->b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 5
    .line 6
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->e()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lgor;->g:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 13
    .line 14
    .line 15
    invoke-static {p0}, Lrev;->a(Landroid/support/v7/widget/RecyclerView;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method final c()V
    .locals 2

    .line 1
    sget-object v0, Lxed;->a:Lwyx;

    .line 2
    .line 3
    iput-object v0, p0, Lgor;->k:Lwyx;

    .line 4
    .line 5
    iget-object v0, p0, Lgor;->j:Lreh;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Lreh;->J()V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lgor;->g:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lgor;->h:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;

    .line 19
    .line 20
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;->e()V

    .line 21
    .line 22
    .line 23
    const/4 v0, -0x1

    .line 24
    iput v0, p0, Lgor;->c:I

    .line 25
    .line 26
    return-void
.end method

.method public final d(Lnev;Ljava/lang/Runnable;)V
    .locals 3

    .line 1
    iget-object p0, p0, Lgor;->b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 2
    .line 3
    sget-object v0, Lnev;->b:Lnev;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-ne p1, v0, :cond_3

    .line 7
    .line 8
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->m:Landroid/view/View;

    .line 9
    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    const p1, 0x7f0b0762

    .line 13
    .line 14
    .line 15
    invoke-static {p0, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Landroid/view/ViewStub;

    .line 20
    .line 21
    invoke-virtual {p1}, Landroid/view/ViewStub;->inflate()Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->m:Landroid/view/View;

    .line 26
    .line 27
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->m:Landroid/view/View;

    .line 28
    .line 29
    const v0, 0x7f0b0760

    .line 30
    .line 31
    .line 32
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->n:Landroid/view/View;

    .line 37
    .line 38
    :cond_0
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->n:Landroid/view/View;

    .line 39
    .line 40
    if-eqz p1, :cond_1

    .line 41
    .line 42
    new-instance v0, Lghs;

    .line 43
    .line 44
    const/4 v2, 0x7

    .line 45
    invoke-direct {v0, p2, v2}, Lghs;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 49
    .line 50
    .line 51
    :cond_1
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->d:Lgpk;

    .line 52
    .line 53
    sget-object p2, Lgpk;->d:Lgpk;

    .line 54
    .line 55
    if-eq p1, p2, :cond_2

    .line 56
    .line 57
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->e:Lgpk;

    .line 58
    .line 59
    :cond_2
    invoke-virtual {p0, p2, v1}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->h(Lgpk;Z)V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_3
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->d:Lgpk;

    .line 64
    .line 65
    sget-object p2, Lgpk;->d:Lgpk;

    .line 66
    .line 67
    if-ne p1, p2, :cond_4

    .line 68
    .line 69
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->e:Lgpk;

    .line 70
    .line 71
    invoke-virtual {p0, p1, v1}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->h(Lgpk;Z)V

    .line 72
    .line 73
    .line 74
    :cond_4
    :goto_0
    return-void
.end method

.method public final e(I)V
    .locals 5

    .line 1
    if-ltz p1, :cond_1

    .line 2
    .line 3
    iget-object v0, p0, Lgor;->k:Lwyx;

    .line 4
    .line 5
    check-cast v0, Lxed;

    .line 6
    .line 7
    iget v0, v0, Lxed;->d:I

    .line 8
    .line 9
    if-ge p1, v0, :cond_1

    .line 10
    .line 11
    iget v0, p0, Lgor;->c:I

    .line 12
    .line 13
    if-eq v0, p1, :cond_2

    .line 14
    .line 15
    const/4 v1, -0x1

    .line 16
    if-eq v0, v1, :cond_0

    .line 17
    .line 18
    invoke-direct {p0}, Lgor;->h()Lreh;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iget v1, p0, Lgor;->c:I

    .line 23
    .line 24
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 25
    .line 26
    invoke-virtual {v0, v1, v2}, Lreh;->L(ILjava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    invoke-direct {p0}, Lgor;->h()Lreh;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 34
    .line 35
    invoke-virtual {v0, p1, v1}, Lreh;->L(ILjava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Lgor;->g:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 39
    .line 40
    invoke-virtual {v0, p1}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 41
    .line 42
    .line 43
    iget-object v0, p0, Lgor;->k:Lwyx;

    .line 44
    .line 45
    invoke-virtual {v0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lgoz;

    .line 50
    .line 51
    iget-object v1, p0, Lgor;->h:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;

    .line 52
    .line 53
    invoke-virtual {v1, v0}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/StandaloneCategoryView;->a(Lgoz;)V

    .line 54
    .line 55
    .line 56
    iput p1, p0, Lgor;->c:I

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    sget-object v0, Lgor;->d:Lxhg;

    .line 60
    .line 61
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Lxhd;

    .line 66
    .line 67
    const/16 v1, 0xa2

    .line 68
    .line 69
    const-string v2, "ExpandableHeaderController.java"

    .line 70
    .line 71
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderController"

    .line 72
    .line 73
    const-string v4, "setSelectedPosition"

    .line 74
    .line 75
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    check-cast v0, Lxhd;

    .line 80
    .line 81
    iget-object p0, p0, Lgor;->k:Lwyx;

    .line 82
    .line 83
    check-cast p0, Lxed;

    .line 84
    .line 85
    iget p0, p0, Lxed;->d:I

    .line 86
    .line 87
    const-string v1, "Selected invalid position %s (size: %s)"

    .line 88
    .line 89
    invoke-interface {v0, v1, p1, p0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 90
    .line 91
    .line 92
    :cond_2
    :goto_0
    return-void
.end method

.method public final f(Lwyx;ILj$/util/Optional;Lgpk;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lgor;->g:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    invoke-direct {p0}, Lgor;->h()Lreh;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iput-object p1, p0, Lgor;->k:Lwyx;

    .line 15
    .line 16
    invoke-direct {p0}, Lgor;->h()Lreh;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-virtual {v0, p1}, Lreh;->S(Ljava/lang/Iterable;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, p2}, Lgor;->e(I)V

    .line 24
    .line 25
    .line 26
    new-instance p1, Lgpw;

    .line 27
    .line 28
    const/4 p2, 0x1

    .line 29
    invoke-direct {p1, p0, p2}, Lgpw;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p3}, Lj$/util/Optional;->isPresent()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-ne p2, v0, :cond_1

    .line 37
    .line 38
    invoke-virtual {p3}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p3

    .line 42
    iget-object p1, p1, Lgpw;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p1, Lgor;

    .line 45
    .line 46
    iget-object p1, p1, Lgor;->b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 47
    .line 48
    check-cast p3, Lgpn;

    .line 49
    .line 50
    invoke-virtual {p1, p3}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->g(Lgpn;)V

    .line 51
    .line 52
    .line 53
    :cond_1
    invoke-virtual {p4}, Lgpk;->ordinal()I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    if-eqz p1, :cond_3

    .line 58
    .line 59
    if-eq p1, p2, :cond_2

    .line 60
    .line 61
    sget-object p0, Lgor;->d:Lxhg;

    .line 62
    .line 63
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    check-cast p0, Lxhd;

    .line 68
    .line 69
    const/16 p1, 0x8b

    .line 70
    .line 71
    const-string p2, "ExpandableHeaderController.java"

    .line 72
    .line 73
    const-string p3, "com/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderController"

    .line 74
    .line 75
    const-string p4, "showBrowseState"

    .line 76
    .line 77
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lxhd;

    .line 82
    .line 83
    const-string p1, "Invalid expandable state for browse state"

    .line 84
    .line 85
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_2
    iget-object p0, p0, Lgor;->b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 90
    .line 91
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->d()V

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_3
    iget-object p0, p0, Lgor;->b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 96
    .line 97
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->b()V

    .line 98
    .line 99
    .line 100
    :goto_0
    return-void
.end method

.method public final g(Lgpo;)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lgor;->c()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lgor;->b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->f:Lgoo;

    .line 7
    .line 8
    sget-object v1, Lgoo;->b:Lgoo;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    if-ne v0, v1, :cond_0

    .line 12
    .line 13
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Lxhd;

    .line 20
    .line 21
    const/16 v0, 0x14f

    .line 22
    .line 23
    const-string v1, "ExpandableHeaderView.java"

    .line 24
    .line 25
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView"

    .line 26
    .line 27
    const-string v4, "setSearchResultConfig"

    .line 28
    .line 29
    invoke-interface {p1, v3, v4, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Lxhd;

    .line 34
    .line 35
    const-string v0, "setSearchResultConfig() called when search is disabled"

    .line 36
    .line 37
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_0
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->i:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpressionSearchBar;

    .line 42
    .line 43
    invoke-virtual {v0, p1}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpressionSearchBar;->b(Lgpp;)V

    .line 44
    .line 45
    .line 46
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->l:Landroid/widget/ImageView;

    .line 47
    .line 48
    const/4 v1, 0x1

    .line 49
    iget-boolean v3, p1, Lgpo;->c:Z

    .line 50
    .line 51
    if-eq v1, v3, :cond_1

    .line 52
    .line 53
    const/16 v1, 0x8

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    move v1, v2

    .line 57
    :goto_0
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 58
    .line 59
    .line 60
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->l:Landroid/widget/ImageView;

    .line 61
    .line 62
    new-instance v1, Lghs;

    .line 63
    .line 64
    const/4 v3, 0x6

    .line 65
    invoke-direct {v1, p1, v3}, Lghs;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 69
    .line 70
    .line 71
    :goto_1
    sget-object p1, Lgpk;->c:Lgpk;

    .line 72
    .line 73
    invoke-virtual {p0, p1, v2}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->h(Lgpk;Z)V

    .line 74
    .line 75
    .line 76
    return-void
.end method
