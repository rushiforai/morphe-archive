.class public final Lwpg;
.super Lxzq;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final a:Lycc;


# direct methods
.method public constructor <init>(Lwph;Lycc;Ldxz;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lxzq;-><init>()V

    .line 5
    .line 6
    .line 7
    iput-object p2, p0, Lwpg;->a:Lycc;

    .line 8
    .line 9
    sget-object p1, Lyav;->a:Lyav;

    .line 10
    .line 11
    invoke-virtual {p2, p3, p1}, Lycc;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 12
    .line 13
    .line 14
    new-instance p3, Lwpf;

    .line 15
    .line 16
    invoke-direct {p3, p0}, Lwpf;-><init>(Lwpg;)V

    .line 17
    .line 18
    .line 19
    invoke-static {p2, p3, p1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 0

    .line 1
    iget-object p0, p0, Lwpg;->a:Lycc;

    .line 2
    .line 3
    invoke-virtual {p0}, Lycc;->run()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
