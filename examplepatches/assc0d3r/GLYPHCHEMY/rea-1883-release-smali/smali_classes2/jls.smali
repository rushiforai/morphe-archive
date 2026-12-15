.class public final Ljls;
.super Ljz;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Lorh;

.field public c:Ljlq;

.field public d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field public e:Landroid/view/ViewGroup;

.field private f:Lorn;

.field private g:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/gif/GifInfiniteScrollFetcher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljls;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljz;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final aj(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    if-eqz p3, :cond_1

    .line 4
    .line 5
    :cond_0
    invoke-virtual {p0, p1}, Ljls;->h(Landroid/support/v7/widget/RecyclerView;)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0}, Ljls;->f()V

    .line 12
    .line 13
    .line 14
    :cond_1
    return-void
.end method

.method public final d(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Landroid/view/ViewGroup;Lorn;Ljlq;)V
    .locals 1

    .line 1
    iget-object v0, p0, Ljls;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Ljls;->e()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iput-object p1, p0, Ljls;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 9
    .line 10
    iput-object p2, p0, Ljls;->e:Landroid/view/ViewGroup;

    .line 11
    .line 12
    iput-object p3, p0, Ljls;->f:Lorn;

    .line 13
    .line 14
    iput-object p4, p0, Ljls;->c:Ljlq;

    .line 15
    .line 16
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0}, Ljls;->f()V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljls;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0, p0}, Landroid/support/v7/widget/RecyclerView;->aD(Ljz;)V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Ljls;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 10
    .line 11
    :cond_0
    iput-object v1, p0, Ljls;->e:Landroid/view/ViewGroup;

    .line 12
    .line 13
    iput-object v1, p0, Ljls;->c:Ljlq;

    .line 14
    .line 15
    iput-object v1, p0, Ljls;->f:Lorn;

    .line 16
    .line 17
    iget-object v0, p0, Ljls;->b:Lorh;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    invoke-interface {v0}, Lorh;->close()V

    .line 22
    .line 23
    .line 24
    iput-object v1, p0, Ljls;->b:Lorh;

    .line 25
    .line 26
    :cond_1
    iget-object v0, p0, Ljls;->g:Lycb;

    .line 27
    .line 28
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 29
    .line 30
    .line 31
    iput-object v1, p0, Ljls;->g:Lycb;

    .line 32
    .line 33
    return-void
.end method

.method public final f()V
    .locals 3

    .line 1
    iget-object v0, p0, Ljls;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Ljls;->e:Landroid/view/ViewGroup;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v2, p0, Ljls;->c:Ljlq;

    .line 10
    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    invoke-interface {v2, v0, v1}, Ljlq;->b(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Landroid/view/ViewGroup;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    new-instance v0, Lorv;

    .line 17
    .line 18
    invoke-direct {v0}, Lorv;-><init>()V

    .line 19
    .line 20
    .line 21
    new-instance v1, Ljht;

    .line 22
    .line 23
    const/16 v2, 0x9

    .line 24
    .line 25
    invoke-direct {v1, p0, v2}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 29
    .line 30
    .line 31
    new-instance v1, Ljht;

    .line 32
    .line 33
    const/16 v2, 0xa

    .line 34
    .line 35
    invoke-direct {v1, p0, v2}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0, v1}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 39
    .line 40
    .line 41
    new-instance v1, Ljht;

    .line 42
    .line 43
    invoke-direct {v1, p0, v2}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0, v1}, Lorv;->b(Ljava/util/function/Consumer;)V

    .line 47
    .line 48
    .line 49
    sget-object v1, Lnqi;->b:Lnqi;

    .line 50
    .line 51
    iput-object v1, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 52
    .line 53
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    iput-object v0, p0, Ljls;->b:Lorh;

    .line 58
    .line 59
    iget-object v1, p0, Ljls;->f:Lorn;

    .line 60
    .line 61
    invoke-static {v1}, Lpjh;->z(Lorn;)Lorm;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    invoke-virtual {v1, v0}, Lorm;->E(Lorh;)V

    .line 66
    .line 67
    .line 68
    iput-object v1, p0, Ljls;->g:Lycb;

    .line 69
    .line 70
    return-void
.end method

.method public final g(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object v0, Ljls;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0xa6

    .line 8
    .line 9
    const-string v5, "GifInfiniteScrollFetcher.java"

    .line 10
    .line 11
    const-string v1, "Failed to fetch images"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/search/gif/GifInfiniteScrollFetcher"

    .line 14
    .line 15
    const-string v3, "onFailure"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    const/4 p1, 0x0

    .line 22
    iput-object p1, p0, Ljls;->b:Lorh;

    .line 23
    .line 24
    iget-object p1, p0, Ljls;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 25
    .line 26
    if-eqz p1, :cond_5

    .line 27
    .line 28
    iget-object v0, p0, Ljls;->e:Landroid/view/ViewGroup;

    .line 29
    .line 30
    if-eqz v0, :cond_5

    .line 31
    .line 32
    iget-object p0, p0, Ljls;->c:Ljlq;

    .line 33
    .line 34
    if-eqz p0, :cond_5

    .line 35
    .line 36
    instance-of v1, v6, Ljava/util/NoSuchElementException;

    .line 37
    .line 38
    if-eqz v1, :cond_0

    .line 39
    .line 40
    sget-object v1, Ljlr;->d:Ljlr;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    instance-of v1, v6, Ljava/util/concurrent/TimeoutException;

    .line 44
    .line 45
    if-nez v1, :cond_4

    .line 46
    .line 47
    instance-of v1, v6, Ljava/lang/InterruptedException;

    .line 48
    .line 49
    if-nez v1, :cond_4

    .line 50
    .line 51
    instance-of v1, v6, Ljava/util/concurrent/CancellationException;

    .line 52
    .line 53
    if-nez v1, :cond_4

    .line 54
    .line 55
    instance-of v1, v6, Lqnl;

    .line 56
    .line 57
    if-eqz v1, :cond_3

    .line 58
    .line 59
    move-object v1, v6

    .line 60
    check-cast v1, Lqnl;

    .line 61
    .line 62
    iget-object v1, v1, Lqnl;->a:Lqnk;

    .line 63
    .line 64
    invoke-interface {v1}, Lqnk;->a()Lqnx;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    invoke-virtual {v1}, Lqnx;->r()I

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    add-int/lit8 v1, v1, -0x1

    .line 73
    .line 74
    if-eqz v1, :cond_2

    .line 75
    .line 76
    const/4 v2, 0x1

    .line 77
    if-eq v1, v2, :cond_1

    .line 78
    .line 79
    const/4 v2, 0x2

    .line 80
    if-eq v1, v2, :cond_1

    .line 81
    .line 82
    const/4 v2, 0x3

    .line 83
    if-eq v1, v2, :cond_1

    .line 84
    .line 85
    const/4 v2, 0x4

    .line 86
    if-eq v1, v2, :cond_1

    .line 87
    .line 88
    sget-object v1, Ljlr;->c:Ljlr;

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_1
    sget-object v1, Ljlr;->b:Ljlr;

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_2
    sget-object v1, Ljlr;->a:Ljlr;

    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_3
    sget-object v1, Ljlr;->d:Ljlr;

    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_4
    sget-object v1, Ljlr;->c:Ljlr;

    .line 101
    .line 102
    :goto_0
    invoke-interface {p0, p1, v0, v1}, Ljlq;->a(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Landroid/view/ViewGroup;Ljlr;)V

    .line 103
    .line 104
    .line 105
    :cond_5
    return-void
.end method

.method public final h(Landroid/support/v7/widget/RecyclerView;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Ljls;->g:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->d(Ljava/util/concurrent/Future;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Ljls;->b:Lorh;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Ljls;->f:Lorn;

    .line 14
    .line 15
    invoke-static {p0}, Lpjh;->D(Lorn;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    iget-object p0, p1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 22
    .line 23
    invoke-static {p0}, Lrev;->b(Lkd;)Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-eqz p0, :cond_0

    .line 28
    .line 29
    const/4 p0, 0x1

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 p0, 0x0

    .line 32
    :goto_0
    return p0
.end method
