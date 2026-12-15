.class public final Lxu;
.super Laki;
.source "PG"


# instance fields
.field final synthetic a:Lxv;


# direct methods
.method public constructor <init>(Lxv;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lxu;->a:Lxv;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-direct {p0, p1}, Laki;-><init>([B)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a(ILapp;)V
    .locals 3

    .line 1
    iget-object p0, p0, Lxu;->a:Lxv;

    .line 2
    .line 3
    iget-object p1, p0, Lxv;->e:Lacxs;

    .line 4
    .line 5
    invoke-interface {p1, p2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lxv;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-nez p1, :cond_0

    .line 22
    .line 23
    iget-object p1, p0, Lxv;->g:Laalt;

    .line 24
    .line 25
    new-instance v0, Lvq;

    .line 26
    .line 27
    const/4 v1, 0x3

    .line 28
    const/4 v2, 0x0

    .line 29
    invoke-direct {v0, p0, p2, v1, v2}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 30
    .line 31
    .line 32
    iget-object p0, p1, Laalt;->e:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 35
    .line 36
    .line 37
    :cond_0
    return-void
.end method
