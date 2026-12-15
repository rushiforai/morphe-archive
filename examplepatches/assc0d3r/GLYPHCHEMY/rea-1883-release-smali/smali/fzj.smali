.class final Lfzj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field final synthetic a:Ljava/lang/String;

.field final synthetic b:I

.field final synthetic c:Lukh;

.field final synthetic d:Lfzq;


# direct methods
.method public constructor <init>(Lfzq;Ljava/lang/String;ILukh;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lfzj;->a:Ljava/lang/String;

    .line 2
    .line 3
    iput p3, p0, Lfzj;->b:I

    .line 4
    .line 5
    iput-object p4, p0, Lfzj;->c:Lukh;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lfzj;->d:Lfzq;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Lycb;
    .locals 5

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p1, p0, Lfzj;->d:Lfzq;

    .line 4
    .line 5
    iget-object v0, p1, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Luin;

    .line 12
    .line 13
    iget v1, p0, Lfzj;->b:I

    .line 14
    .line 15
    int-to-long v2, v1

    .line 16
    const-string v4, "version"

    .line 17
    .line 18
    invoke-static {v4, v2, v3}, Lulc;->n(Ljava/lang/String;J)V

    .line 19
    .line 20
    .line 21
    new-instance v2, Lujd;

    .line 22
    .line 23
    iget-object v3, p0, Lfzj;->a:Ljava/lang/String;

    .line 24
    .line 25
    invoke-direct {v2, v3, v1}, Lujd;-><init>(Ljava/lang/String;I)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lfzj;->c:Lukh;

    .line 29
    .line 30
    invoke-virtual {v0, v2, v1}, Luin;->e(Luld;Lukh;)Lycb;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    new-instance v1, Lfzc;

    .line 35
    .line 36
    const/4 v2, 0x2

    .line 37
    invoke-direct {v1, p0, v3, v2}, Lfzc;-><init>(Lfzj;Ljava/lang/String;I)V

    .line 38
    .line 39
    .line 40
    new-instance p0, Lybp;

    .line 41
    .line 42
    invoke-direct {p0, v0, v1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 43
    .line 44
    .line 45
    iget-object p1, p1, Lfzq;->i:Lyce;

    .line 46
    .line 47
    invoke-interface {v0, p0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 48
    .line 49
    .line 50
    return-object v0
.end method
