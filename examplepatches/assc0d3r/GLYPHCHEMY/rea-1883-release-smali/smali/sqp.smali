.class public final Lsqp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsqp;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lsqp;->b:Labug;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Lsqo;
    .locals 3

    .line 1
    iget-object v0, p0, Lsqp;->a:Labug;

    .line 2
    .line 3
    invoke-interface {v0}, Labug;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Llhc;

    .line 8
    .line 9
    iget-object p0, p0, Lsqp;->b:Labug;

    .line 10
    .line 11
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lluk;

    .line 16
    .line 17
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    iget-object v1, v1, Lnqa;->b:Lycf;

    .line 22
    .line 23
    new-instance v2, Lsqo;

    .line 24
    .line 25
    invoke-direct {v2, v0, p0, v1}, Lsqo;-><init>(Llhc;Lluk;Ljava/util/concurrent/Executor;)V

    .line 26
    .line 27
    .line 28
    return-object v2
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lsqp;->a()Lsqo;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
