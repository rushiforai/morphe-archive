.class final Lkty;
.super Lrjn;
.source "PG"


# instance fields
.field final synthetic a:Lkuc;


# direct methods
.method public constructor <init>(Lkuc;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkty;->a:Lkuc;

    .line 5
    .line 6
    invoke-direct {p0}, Lrjn;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 3

    .line 1
    new-instance v0, Lkak;

    .line 2
    .line 3
    iget-object p0, p0, Lkty;->a:Lkuc;

    .line 4
    .line 5
    const/16 v1, 0x14

    .line 6
    .line 7
    invoke-direct {v0, p0, v1}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lkuc;->c:Lkrl;

    .line 11
    .line 12
    invoke-virtual {v1, v0}, Lkrl;->h(Ljava/util/function/Consumer;)V

    .line 13
    .line 14
    .line 15
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    new-instance v0, Lgjt;

    .line 19
    .line 20
    const/16 v2, 0x10

    .line 21
    .line 22
    invoke-direct {v0, v1, v2}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Lkuc;->g:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method
