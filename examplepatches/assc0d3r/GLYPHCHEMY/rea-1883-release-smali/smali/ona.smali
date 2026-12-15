.class public final Lona;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomh;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lomy;

.field public final c:Laayi;

.field private final d:Ljava/util/concurrent/atomic/AtomicReference;

.field private final e:Lrff;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/flag/ProtoBytesFlag"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lona;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lomy;Laayi;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lona;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    .line 12
    new-instance v1, Lrff;

    .line 13
    .line 14
    const/4 v2, 0x1

    .line 15
    invoke-direct {v1, v0, v2}, Lrff;-><init>(Ljava/util/concurrent/atomic/AtomicReference;I)V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lona;->e:Lrff;

    .line 19
    .line 20
    iput-object p1, p0, Lona;->b:Lomy;

    .line 21
    .line 22
    iput-object p2, p0, Lona;->c:Laayi;

    .line 23
    .line 24
    sget-object p0, Lyav;->a:Lyav;

    .line 25
    .line 26
    invoke-interface {p1, v1, p0}, Lomy;->j(Lomf;Ljava/util/concurrent/Executor;)V

    .line 27
    .line 28
    .line 29
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lona;->b:Lomy;

    .line 2
    .line 3
    invoke-interface {p0}, Lomy;->a()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final b()Lonq;
    .locals 0

    .line 1
    iget-object p0, p0, Lona;->b:Lomy;

    .line 2
    .line 3
    invoke-interface {p0}, Lomy;->b()Lonq;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c()Ljava/lang/Class;
    .locals 0

    .line 1
    const-class p0, [B

    .line 2
    .line 3
    return-object p0
.end method

.method public final bridge synthetic d()Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final bridge synthetic e()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lona;->b:Lomy;

    .line 2
    .line 3
    invoke-interface {p0}, Lomy;->e()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, [B

    .line 8
    .line 9
    return-object p0
.end method

.method public final bridge synthetic f(Lonp;Z)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lona;->b:Lomy;

    .line 2
    .line 3
    const/4 p2, 0x0

    .line 4
    invoke-interface {p0, p1, p2}, Lomy;->f(Lonp;Z)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, [B

    .line 9
    .line 10
    return-object p0
.end method

.method public final bridge synthetic g()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lona;->b:Lomy;

    .line 2
    .line 3
    invoke-interface {p0}, Lomy;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, [B

    .line 8
    .line 9
    return-object p0
.end method

.method public final h()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lona;->b:Lomy;

    .line 2
    .line 3
    invoke-interface {p0}, Lomy;->h()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final i(Lomf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lona;->b:Lomy;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lomy;->i(Lomf;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final j(Lomf;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lona;->b:Lomy;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Lomy;->j(Lomf;Ljava/util/concurrent/Executor;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final k(Lomf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lona;->b:Lomy;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lomy;->k(Lomf;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final l()Laayi;
    .locals 2

    .line 1
    new-instance v0, Lsyg;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lsyg;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lona;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 8
    .line 9
    invoke-static {p0, v0}, Lj$/util/concurrent/atomic/DesugarAtomicReference;->updateAndGet(Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/function/UnaryOperator;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lrig;

    .line 14
    .line 15
    iget-object p0, p0, Lrig;->b:Ljava/lang/Object;

    .line 16
    .line 17
    return-object p0
.end method

.method public final r()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final bridge synthetic s(Ljava/lang/Object;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lona;->b:Lomy;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
