.class public final Lgzy;
.super Lrei;
.source "PG"


# annotations
.annotation runtime Ljava/lang/Deprecated;
.end annotation


# instance fields
.field public final a:Ljava/lang/Class;

.field public b:Lorn;

.field public c:Landroid/support/v7/widget/RecyclerView;

.field private d:Lycb;


# direct methods
.method public constructor <init>(Ljava/lang/Class;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lrei;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgzy;->a:Ljava/lang/Class;

    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    iput-object p1, p0, Lgzy;->b:Lorn;

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final aj(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    if-eqz p3, :cond_1

    .line 4
    .line 5
    :cond_0
    iget-object p2, p0, Lgzy;->d:Lycb;

    .line 6
    .line 7
    invoke-static {p2}, Lory;->d(Ljava/util/concurrent/Future;)Z

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    if-nez p2, :cond_1

    .line 12
    .line 13
    iget-object p2, p0, Lgzy;->b:Lorn;

    .line 14
    .line 15
    invoke-static {p2}, Lpjh;->D(Lorn;)Z

    .line 16
    .line 17
    .line 18
    move-result p2

    .line 19
    if-eqz p2, :cond_1

    .line 20
    .line 21
    iget-object p1, p1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 22
    .line 23
    invoke-static {p1}, Lrev;->b(Lkd;)Z

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    if-eqz p1, :cond_1

    .line 28
    .line 29
    iget-object p1, p0, Lgzy;->b:Lorn;

    .line 30
    .line 31
    invoke-static {p1}, Lpjh;->z(Lorn;)Lorm;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    new-instance p2, Lorv;

    .line 36
    .line 37
    invoke-direct {p2}, Lorv;-><init>()V

    .line 38
    .line 39
    .line 40
    new-instance p3, Lfts;

    .line 41
    .line 42
    const/16 v0, 0xf

    .line 43
    .line 44
    invoke-direct {p3, p0, v0}, Lfts;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p2, p3}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 48
    .line 49
    .line 50
    sget-object p3, Lnqi;->b:Lnqi;

    .line 51
    .line 52
    iput-object p3, p2, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 53
    .line 54
    invoke-virtual {p2}, Lorv;->a()Lorh;

    .line 55
    .line 56
    .line 57
    move-result-object p2

    .line 58
    invoke-virtual {p1, p2}, Lorm;->E(Lorh;)V

    .line 59
    .line 60
    .line 61
    iput-object p1, p0, Lgzy;->d:Lycb;

    .line 62
    .line 63
    :cond_1
    return-void
.end method

.method public final d(Landroid/support/v7/widget/RecyclerView;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lgzy;->c:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iput-object p1, p0, Lgzy;->c:Landroid/support/v7/widget/RecyclerView;

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 9
    .line 10
    const-string p1, "InfiniteScrollFetcher is already attached to a recycler view"

    .line 11
    .line 12
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    throw p0
.end method

.method public final e()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lgzy;->c:Landroid/support/v7/widget/RecyclerView;

    .line 3
    .line 4
    iget-object v1, p0, Lgzy;->d:Lycb;

    .line 5
    .line 6
    invoke-static {v1}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lgzy;->d:Lycb;

    .line 10
    .line 11
    return-void
.end method
