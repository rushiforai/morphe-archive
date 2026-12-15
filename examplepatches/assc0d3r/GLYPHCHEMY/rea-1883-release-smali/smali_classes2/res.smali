.class public final Lres;
.super Ljz;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Lorn;

.field public c:Lycb;

.field public d:Lorh;

.field public e:Lrer;

.field public f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/recyclerview/RecyclerViewInfiniteScrollFetcher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lres;->a:Lxhg;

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
    invoke-virtual {p0, p1}, Lres;->g(Landroid/support/v7/widget/RecyclerView;)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0}, Lres;->f()V

    .line 12
    .line 13
    .line 14
    :cond_1
    return-void
.end method

.method public final d(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Lorn;Lrer;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lres;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lres;->e()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iput-object p1, p0, Lres;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 9
    .line 10
    iput-object p2, p0, Lres;->b:Lorn;

    .line 11
    .line 12
    iput-object p3, p0, Lres;->e:Lrer;

    .line 13
    .line 14
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0}, Lres;->f()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-object v0, p0, Lres;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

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
    iput-object v1, p0, Lres;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 10
    .line 11
    :cond_0
    iput-object v1, p0, Lres;->e:Lrer;

    .line 12
    .line 13
    iput-object v1, p0, Lres;->b:Lorn;

    .line 14
    .line 15
    iget-object v0, p0, Lres;->d:Lorh;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-interface {v0}, Lorh;->close()V

    .line 20
    .line 21
    .line 22
    iput-object v1, p0, Lres;->d:Lorh;

    .line 23
    .line 24
    :cond_1
    iget-object v0, p0, Lres;->c:Lycb;

    .line 25
    .line 26
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 27
    .line 28
    .line 29
    iput-object v1, p0, Lres;->c:Lycb;

    .line 30
    .line 31
    return-void
.end method

.method public final f()V
    .locals 3

    .line 1
    iget-object v0, p0, Lres;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lres;->e:Lrer;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v1, v0}, Lrer;->a(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    new-instance v0, Lorv;

    .line 13
    .line 14
    invoke-direct {v0}, Lorv;-><init>()V

    .line 15
    .line 16
    .line 17
    new-instance v1, Louh;

    .line 18
    .line 19
    const/16 v2, 0x12

    .line 20
    .line 21
    invoke-direct {v1, p0, v2}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, v1}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 25
    .line 26
    .line 27
    new-instance v1, Louh;

    .line 28
    .line 29
    const/16 v2, 0x13

    .line 30
    .line 31
    invoke-direct {v1, p0, v2}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0, v1}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 35
    .line 36
    .line 37
    new-instance v1, Louh;

    .line 38
    .line 39
    invoke-direct {v1, p0, v2}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v0, v1}, Lorv;->b(Ljava/util/function/Consumer;)V

    .line 43
    .line 44
    .line 45
    sget-object v1, Lnqi;->b:Lnqi;

    .line 46
    .line 47
    iput-object v1, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 48
    .line 49
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    iput-object v0, p0, Lres;->d:Lorh;

    .line 54
    .line 55
    iget-object v1, p0, Lres;->b:Lorn;

    .line 56
    .line 57
    invoke-static {v1}, Lpjh;->z(Lorn;)Lorm;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    invoke-virtual {v1, v0}, Lorm;->E(Lorh;)V

    .line 62
    .line 63
    .line 64
    iput-object v1, p0, Lres;->c:Lycb;

    .line 65
    .line 66
    return-void
.end method

.method public final g(Landroid/support/v7/widget/RecyclerView;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lres;->c:Lycb;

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
    iget-object v0, p0, Lres;->d:Lorh;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lres;->b:Lorn;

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
