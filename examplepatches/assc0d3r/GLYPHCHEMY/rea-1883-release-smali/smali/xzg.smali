.class public final Lxzg;
.super Lxzi;
.source "PG"


# direct methods
.method public constructor <init>(Lycb;Ljava/lang/Class;Lyah;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p3}, Lxzi;-><init>(Lycb;Ljava/lang/Class;Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final bridge synthetic d(Ljava/lang/Object;Ljava/lang/Throwable;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lyah;

    .line 2
    .line 3
    invoke-interface {p1, p2}, Lyah;->a(Ljava/lang/Object;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string p2, "AsyncFunction.apply returned null instead of a Future. Did you mean to return immediateFuture(null)? %s"

    .line 8
    .line 9
    invoke-static {p0, p2, p1}, Lwcs;->bC(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    return-object p0
.end method

.method public final synthetic e(Ljava/lang/Object;)V
    .locals 0

    .line 1
    check-cast p1, Lycb;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lxzq;->q(Lycb;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
